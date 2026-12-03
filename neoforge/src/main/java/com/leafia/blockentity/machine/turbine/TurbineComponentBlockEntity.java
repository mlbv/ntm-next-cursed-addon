/*
 * SPDX-FileCopyrightText: 2026 Leafia
 * SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
 * SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0
 *
 * Copyright (C) 2026 movblock. All rights reserved.
 * Copyright (C) 2026 Leafia. All rights reserved.
 *
 * Licensed under the PolyForm Shield License 1.0.0.
 * You may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://polyformproject.org/licenses/shield/1.0.0/
 *
 * or in the LICENSE file in this repository.
 *
 * Required Notice: Copyright 2026 Leafia (https://github.com/ntmleafia)
 * Required Notice: Copyright 2026 movblock <admin@movblock.mov> (https://github.com/mlbv)
 */

package com.leafia.blockentity.machine.turbine;

import com.hbm.blockentity.BlockEntityTicks;
import com.hbm.blockentity.GraphResident;
import com.hbm.blockentity.Synced;
import com.hbm.blockentity.TransitionWatch;
import com.hbm.blocks.multiblock.MultiblockCoreBlock;
import com.hbm.capability.ContractLink;
import com.hbm.client.ClientSyncRecovery;
import com.hbm.packet.BeSyncTable;
import com.hbm.packet.BlobSynced;
import com.hbm.packet.ChunkTrackerIndex;
import com.hbm.packet.PacketWire;
import com.hbm.packet.SyncAudience;
import com.hbm.packet.SyncBindings;
import com.hbm.packet.SyncSource;
import com.hbm.packet.SyncUnitFrame;
import com.hbm.packet.SyncUnitSchema;
import com.hbm.packet.SyncUnitState;
import com.hbm.packet.SyncWire;
import com.hbm.packet.WireReplayServer;
import com.hbm.util.ChunkUtil;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.blocks.machine.turbine.TurbineComponentBlock;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.DecoderException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.VarLong;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

public class TurbineComponentBlockEntity extends BlockEntity
        implements BlockEntityTicks, Synced, SyncUnitSchema, GraphResident {
    private @Nullable TurbineCoreBlockEntity controller;
    private TurbineCoreBlockEntity.@Nullable Slot slot;
    private final TransitionWatch.Watcher slotWatch =
            (_, _) -> unlink();
    private @Nullable BlockPos clientControllerPosition;
    private final ContractLink<TurbineCoreBlockEntity> coreLink =
            new ContractLink<>(
                    (level, pos) ->
                            ChunkUtil.blockEntityIfLoaded(level, pos)
                                            instanceof TurbineCoreBlockEntity core
                                    ? core
                                    : null);
    private @Nullable BlockPos controllerPosition;
    private int shaftIndex = -1, stageIndex = -1;
    @Nullable TurbineStage stage;
    private volatile TurbineComponentFrame frame = TurbineComponentFrame.EMPTY;
    private BlockState frontNeighbor, backNeighbor;
    private boolean neighborsKnown, clientGeometryDirty = true;
    private double bladeDiameter;
    private final ContractLink<TurbineComponentBlockEntity> forwardBlade =
            new ContractLink<>(TurbineComponentBlockEntity::bladeAt);
    private final ContractLink<TurbineComponentBlockEntity> backwardBlade =
            new ContractLink<>(TurbineComponentBlockEntity::bladeAt);
    private TurbineComponentBlockEntity lastForwardBlade, lastBackwardBlade;
    private BlockState clientBlockState;

    private static @Nullable TurbineComponentBlockEntity bladeAt(Level level, BlockPos pos) {
        var state = ChunkUtil.blockStateIfLoaded(level, pos);
        if (state == null) return null;
        var component = TurbineComponentBlock.resolve(level, pos, state);
        return component != null && component.part().role() == TurbinePart.Role.BLADES
                ? component
                : null;
    }

    public TurbineComponentBlockEntity(BlockPos position, BlockState state) {
        this(CursedBlockEntities.MODULAR_TURBINE_COMPONENT.get(), position, state);
    }

    protected TurbineComponentBlockEntity(
            BlockEntityType<?> type, BlockPos position, BlockState state) {
        super(type, position, state);
        bladeDiameter = part().size();
        frame = new TurbineComponentFrame(0, 0, bladeDiameter, false);
    }

    public TurbinePart part() {
        return ((TurbineComponentBlock) getBlockState().getBlock()).part();
    }

    public Direction direction() {
        return getBlockState().getValue(MultiblockCoreBlock.FACING).getOpposite();
    }

    public int shaftIndex() {
        return shaftIndex;
    }

    public TurbineComponentFrame frame() {
        return frame;
    }

    public @Nullable TurbineCoreBlockEntity controller() {
        if (!level.isClientSide()) return controller;
        if (controllerPosition == null) return null;
        if (!controllerPosition.equals(clientControllerPosition)) {
            clientControllerPosition = controllerPosition;
            coreLink.refresh(level, controllerPosition);
        }
        return coreLink.get(level, controllerPosition);
    }

    @Nullable BlockPos controllerPosition() {
        return controllerPosition;
    }

    void link(TurbineCoreBlockEntity core, TurbineCoreBlockEntity.Slot slot) {
        if (controller != null && controller != core) controller.disassemble();
        BlockPos next = core.getBlockPos();
        boolean changed = !next.equals(controllerPosition) || shaftIndex != slot.shaft;
        controller = core;
        this.slot = slot;
        slot.member = this;
        stage = slot.stage;
        controllerPosition = next;
        shaftIndex = slot.shaft;
        var transitions =
                ((com.hbm.interfaces.injected.ServerLevelExtension) (((ServerLevel) level)))
                        .hbm$transitions();
        transitions.watch(worldPosition.asLong(), slotWatch);
        transitions.watch(next.asLong(), slotWatch);
        neighborsKnown = false;
        refreshGeometryEdge();
        if (changed) {
            markChanged();
            syncUnitsChanged(-1, 1L);
        }
    }

    @Nullable TurbineStage stageData() {
        if (stage != null) return stage;
        var core = controller();
        return core != null && stageIndex >= 0 && stageIndex < core.stages.size()
                ? core.stages.get(stageIndex)
                : null;
    }

    void publishStage() {
        var core = controller();
        int next = core == null || stage == null ? -1 : core.stages.indexOf(stage);
        if (stageIndex != next) {
            stageIndex = next;
            markChanged();
            syncUnitsChanged(-1, 1L);
        }
    }

    private void unlink() {
        var transitions =
                ((com.hbm.interfaces.injected.ServerLevelExtension) (((ServerLevel) level)))
                        .hbm$transitions();
        transitions.unwatch(worldPosition.asLong(), slotWatch);
        transitions.unwatch(controller.getBlockPos().asLong(), slotWatch);
        slot.member = null;
        slot = null;
        controller = null;
        stage = null;
        if (this instanceof TurbineFluidPortBlockEntity port) port.retireForUnload();
    }

    void detach() {
        unlink();
        controllerPosition = null;
        shaftIndex = stageIndex = -1;
        if (this instanceof TurbineFluidPortBlockEntity port) port.publishView();
        markChanged();
        syncUnitsChanged(-1, 1L);
    }

    public void structureChanged() {
        var core = controller();
        if (core != null) core.disassemble();
    }

    public void refreshGeometryEdge() {
        var part = part();
        Direction facing = getBlockState().getValue(MultiblockCoreBlock.FACING);
        BlockPos shaft = worldPosition.above(part.shaftHeight());
        BlockState front =
                ChunkUtil.blockStateIfLoaded(
                        level, shaft.relative(facing, part.dimensions()[2] + 1));
        BlockState back =
                ChunkUtil.blockStateIfLoaded(
                        level, shaft.relative(facing, -part.dimensions()[3] - 1));
        boolean changed = neighborsKnown && (front != frontNeighbor || back != backNeighbor);
        frontNeighbor = front;
        backNeighbor = back;
        neighborsKnown = true;
        clientGeometryDirty = true;
        if (changed && !level.isClientSide()) structureChanged();
    }

    @Override
    public void tickServer() {
        networkPackNTTracking();
    }

    @Override
    public void tickClient() {
        var core = controller();
        TurbineFrame source = core == null ? TurbineFrame.EMPTY : core.frame();
        if (part().role() == TurbinePart.Role.BLADES) {
            BlockPos shaft = worldPosition.above(part().shaftHeight());
            Direction forward = direction();
            if (clientBlockState != getBlockState()) {
                clientBlockState = getBlockState();
                forwardBlade.refresh(level, shaft.relative(forward));
                backwardBlade.refresh(level, shaft.relative(forward.getOpposite()));
                clientGeometryDirty = true;
            }
            var next = forwardBlade.get(level, shaft.relative(forward));
            var previous = backwardBlade.get(level, shaft.relative(forward.getOpposite()));
            if (next != lastForwardBlade || previous != lastBackwardBlade) {
                lastForwardBlade = next;
                lastBackwardBlade = previous;
                clientGeometryDirty = true;
            }
            if (clientGeometryDirty) rebuildBladeTrain();
        }
        frame =
                new TurbineComponentFrame(
                        source.previousAngle(), source.angle(), bladeDiameter, core != null);
    }

    private void rebuildBladeTrain() {
        Direction positive =
                direction().getAxis() == Direction.Axis.X ? Direction.EAST : Direction.SOUTH;
        BlockPos first = worldPosition.above(part().shaftHeight());
        while (true) {
            var previous = bladeAt(level, first.relative(positive, -1));
            if (previous == null || previous.direction().getAxis() != positive.getAxis()) break;
            first = first.relative(positive, -1);
        }
        var train = new ArrayList<TurbineComponentBlockEntity>();
        BlockPos at = first;
        while (true) {
            var blade = bladeAt(level, at);
            if (blade == null || blade.direction().getAxis() != positive.getAxis()) break;
            train.add(blade);
            at = at.relative(positive);
        }
        for (int i = 0; i < train.size(); i++) {
            var blade = train.get(i);
            int following = blade.direction() == positive ? train.size() - i - 1 : i;
            double diameter = blade.part().size();
            for (int n = 0; n < following; n++) diameter *= .9D;
            blade.bladeDiameter = diameter;
            blade.clientGeometryDirty = false;
        }
    }

    @Override
    public void onGraphLoad(ServerLevel server) {
        refreshGeometryEdge();
        if (controllerPosition == null) return;
        var chunk =
                MultiblockCoreBlock.readableChunk(
                        server, controllerPosition.getX(), controllerPosition.getZ());
        if (chunk != null
                && chunk.getBlockEntity(controllerPosition) instanceof TurbineCoreBlockEntity core)
            core.componentLoaded(this);
    }

    @Override
    public void onGraphDetach(ServerLevel server) {
        structureChanged();
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        structureChanged();
        super.preRemoveSideEffects(pos, state);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        coreLink.release();
        forwardBlade.release();
        backwardBlade.release();

        com$hbm$blockentity$Synced$setRemoved();
    }

    @Override
    protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        if (controllerPosition != null) {
            out.putLong("controller", controllerPosition.asLong());
            out.putInt("shaft", shaftIndex);
        }
    }

    @Override
    protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        var packed = in.getLong("controller");
        controllerPosition = packed.isPresent() ? BlockPos.of(packed.get()) : null;
        shaftIndex = in.getIntOr("shaft", -1);
    }

    @Override
    public long syncUnitMask() {
        return 1L;
    }

    @Override
    public void writeSyncUnit(int unit, ByteBuf out) {
        if (unit != 0) throw new IllegalArgumentException("Unknown turbine component unit " + unit);
        out.writeBoolean(controllerPosition != null);
        if (controllerPosition != null) out.writeLong(controllerPosition.asLong());
        out.writeShort(shaftIndex).writeShort(stageIndex);
    }

    @Override
    public void readSyncUnit(int unit, ByteBuf in) {
        if (unit != 0) throw new IllegalArgumentException("Unknown turbine component unit " + unit);
        controllerPosition = in.readBoolean() ? BlockPos.of(in.readLong()) : null;
        shaftIndex = in.readShort();
        stageIndex = in.readShort();
    }

    private int hbm$syncDirty = 3;

    private int hbm$syncVersion;

    private int hbm$syncSentVersion;

    private boolean hbm$syncBound;

    private boolean hbm$syncWatched = true;

    private boolean hbm$syncedOnce;

    private CompoundTag hbm$syncInitial;

    private int hbm$syncInitialVersion;

    private long hbm$syncUnits;

    private long hbm$syncClientUnitRevision;

    private SyncUnitState hbm$syncUnitState;

    private SyncUnitState.Snapshot hbm$syncPublishedUnits;

    public final boolean syncBound() {
        return hbm$syncBound;
    }

    public final void syncChanged(int mask) {
        hbm$syncDirty |= mask;
        if ((mask & 1) != 0 && (Object) this instanceof SyncUnitSchema schema)
            hbm$syncUnits |= schema.syncUnitMask();
    }

    public final void syncUnitsChanged(int mask, long units) {
        if ((mask & 1) != 0 && (Object) this instanceof SyncUnitSchema schema) {
            hbm$syncUnits |= units & schema.syncUnitMask();
        }
        hbm$syncDirty |= mask;
    }

    public final void markSyncEvent() {
        hbm$syncDirty |= 7;
    }

    public final void bindSync(SyncSource owner, int mask) {
        throw new IllegalStateException("A block entity cannot be another snapshot's child");
    }

    public final void unbindSync(SyncSource owner) {
        throw new IllegalStateException("A block entity cannot be another snapshot's child");
    }

    private void hbm$syncBind() {
        if (hbm$syncBound) return;
        SyncBindings.bindFields(this);
        hbm$syncBound = true;
    }

    public void networkPackNT(int range) {
        if (!hbm$syncWatched || (hbm$syncDirty & 1) == 0 && hbm$syncSentVersion == hbm$syncVersion)
            return;
        Level level = getLevel();
        if (level == null || level.isClientSide()) return;
        ServerLevel server = (ServerLevel) level;
        SyncUnitState.Snapshot publication = hbm$syncGated(server);
        if (publication == null) return;
        hbm$syncedOnce = true;
        BeSyncTable.refresh(
                publication,
                (BlockEntity) this,
                server,
                getBlockPos(),
                BuiltInRegistries.BLOCK_ENTITY_TYPE.getId(getType()),
                range,
                (Object) this instanceof SyncAudience audience ? audience : null);
    }

    public void networkPackNTTracking() {
        if (!hbm$syncWatched || (hbm$syncDirty & 1) == 0 && hbm$syncSentVersion == hbm$syncVersion)
            return;
        Level level = getLevel();
        if (level == null || level.isClientSide()) return;
        ServerLevel server = (ServerLevel) level;
        SyncUnitState.Snapshot publication = hbm$syncGated(server);
        if (publication != null) {
            PacketWire.sendSyncTracking(
                    publication,
                    server,
                    getBlockPos(),
                    BuiltInRegistries.BLOCK_ENTITY_TYPE.getId(getType()));
        }
    }

    public final void syncToTracking() {
        Level level = getLevel();
        if (level == null || level.isClientSide()) return;
        ServerLevel server = (ServerLevel) level;
        SyncUnitState.Snapshot publication = hbm$syncGated(server, true);
        if (publication != null)
            PacketWire.sendSyncTracking(
                    publication,
                    server,
                    getBlockPos(),
                    BuiltInRegistries.BLOCK_ENTITY_TYPE.getId(getType()));
    }

    public void markChanged() {
        ChunkUtil.markUnsaved(this);
    }

    private SyncUnitState.Snapshot hbm$syncUnitSnapshot(SyncUnitSchema schema) {
        hbm$syncBind();
        if (!hbm$syncRelays()) {
            if ((hbm$syncDirty & 1) == 0 && hbm$syncPublishedUnits != null)
                return hbm$syncPublishedUnits;
            if (hbm$syncUnitState == null) {
                hbm$syncUnitState = new SyncUnitState(schema);
            }
            hbm$syncUnitState.publish(hbm$syncUnits, (hbm$syncDirty & 4) != 0);
        }
        hbm$syncUnits = 0;
        hbm$syncDirty &= ~5;
        SyncUnitState.Snapshot current = hbm$syncUnitState.snapshot();
        if (hbm$syncPublishedUnits == current) return current;
        if (hbm$syncPublishedUnits == null) SyncWire.retain(this);
        hbm$syncPublishedUnits = current;
        hbm$syncVersion++;
        return current;
    }

    private SyncUnitState hbm$syncCapture(SyncUnitSchema schema) {
        if (!SyncWire.replayCompat()) return null;
        Level level = getLevel();
        if (level == null
                || !level.isClientSide() && !(level.getServer() instanceof WireReplayServer))
            return null;
        if (hbm$syncUnitState == null) hbm$syncUnitState = new SyncUnitState(schema);
        return hbm$syncUnitState;
    }

    private boolean hbm$syncRelays() {
        return SyncWire.replayCompat()
                && hbm$syncUnitState != null
                && hbm$syncUnitState.captured()
                && !getLevel().isClientSide();
    }

    private SyncUnitState.Snapshot hbm$syncGated(ServerLevel server) {
        return hbm$syncGated(server, false);
    }

    private SyncUnitState.Snapshot hbm$syncGated(ServerLevel server, boolean includePublished) {
        if (!((Object) this instanceof SyncUnitSchema schema)) return null;
        if (!PacketWire.hasPlayersTracking(server, getBlockPos())) {
            syncWatching(false);
            if (hbm$syncedOnce) {
                hbm$syncedOnce = false;
                BeSyncTable.evict(server, getBlockPos(), (BlockEntity) this);
            }
            return null;
        }
        SyncUnitState.Snapshot publication = hbm$syncUnitSnapshot(schema);
        if (!includePublished && hbm$syncSentVersion == hbm$syncVersion) return null;
        hbm$syncSentVersion = hbm$syncVersion;
        return publication;
    }

    private void hbm$syncRemove() {
        releaseSync();
        syncWatching(false);
    }

    public final void releaseSync() {
        if ((Object) this instanceof BlobSynced source) source.syncBlob().release();
        hbm$syncClientUnitRevision = 0;
        if (getLevel() instanceof ServerLevel server) {
            PacketWire.dropSyncPosition(server, getBlockPos(), (BlockEntity) this);
        }
        if (getLevel() instanceof ServerLevel server) {
            hbm$syncedOnce = false;
            BeSyncTable.evict(server, getBlockPos(), (BlockEntity) this);
        }
        if (hbm$syncPublishedUnits != null) {
            hbm$syncPublishedUnits = null;
            SyncWire.release(this);
        }
        if (hbm$syncUnitState != null) hbm$syncUnitState.release();
        hbm$syncUnitState = null;
        hbm$syncUnits = 0;
        hbm$syncInitial = null;
        hbm$syncDirty = 3;
        hbm$syncWatched = true;
        if (hbm$syncBound) {
            SyncBindings.unbindFields(this);
            hbm$syncBound = false;
        }
    }

    public final void syncWatching(boolean watched) {
        hbm$syncWatched = watched;
        if ((Object) this instanceof BlobSynced source) source.syncBlob().watching(watched);
    }

    private void hbm$syncLoad(ValueInput input) {
        Optional<ByteBuffer> stored = input.read(SyncWire.KEY, Codec.BYTE_BUFFER);
        if (stored.isPresent()) {
            ByteBuf bytes = Unpooled.wrappedBuffer(stored.get());
            try {
                long revision = VarLong.read(bytes);
                SyncUnitSchema schema = (SyncUnitSchema) (Object) this;
                SyncUnitState capture = hbm$syncCapture(schema);
                if (capture == null) SyncUnitFrame.readUnits(schema, bytes, true);
                else
                    SyncUnitFrame.readUnits(
                            schema,
                            bytes,
                            true,
                            capture,
                            level.isClientSide() ? revision : SyncWire.nextRevision());
                schema.readInitialExtras(bytes);
                if (capture == null || level.isClientSide()) schema.afterInitialSyncUnits();
                else schema.afterRelayedSyncUnits(schema.syncUnitMask(), true);
                if (bytes.isReadable())
                    throw new DecoderException("Trailing machine sync unit data");
                hbm$syncClientUnitRevision =
                        schema.initialMatchesSyncUnits() ? revision : -revision;
            } finally {
                bytes.release();
            }
            if (level != null && level.isClientSide()) {
                int parts = (Object) this instanceof BlobSynced ? 3 : 1;
                ClientSyncRecovery.received(getBlockPos(), parts);
            }
        }
    }

    private boolean hbm$syncRecorded(ValueInput input) {
        if (!(getLevel() instanceof ServerLevel server)
                || !(server.getServer() instanceof WireReplayServer replay)) {
            return false;
        }
        Optional<ByteBuffer> frame = input.read(SyncWire.FRAME_KEY, Codec.BYTE_BUFFER);
        Optional<ByteBuffer> blob = input.read(SyncWire.BLOB_KEY, Codec.BYTE_BUFFER);
        if (frame.isEmpty() && blob.isEmpty()) return false;
        if (frame.isPresent()) {
            if (!((Object) this instanceof SyncUnitSchema schema)) {
                throw new DecoderException("Recorded unit state without a schema");
            }
            if (hbm$syncUnitState == null) hbm$syncUnitState = new SyncUnitState(schema);
            if (hbm$syncUnitState.snapshot() == null)
                hbm$syncUnitState.publish(schema.syncUnitMask());
            ByteBuf bytes = Unpooled.wrappedBuffer(frame.get());
            try {
                boolean full = bytes.readBoolean();
                long units =
                        SyncUnitFrame.readUnits(
                                schema, bytes, full, hbm$syncUnitState, SyncWire.nextRevision());
                if (bytes.isReadable())
                    throw new DecoderException("Trailing machine sync unit data");
                if (schema.afterRelayedSyncUnits(units, false) && replay.skipsViewerTicks()) {
                    replay.resendWhenCaughtUp(this);
                }
            } finally {
                bytes.release();
            }
        }
        if (blob.isPresent()) {
            if (!((Object) this instanceof BlobSynced source)) {
                throw new DecoderException("Recorded blob without a carrier");
            }
            ByteBuf bytes = Unpooled.wrappedBuffer(blob.get());
            try {
                source.syncBlob().ingest(bytes);
            } finally {
                bytes.release();
            }
            source.flushSyncBlob();
        }
        return true;
    }

    public void loadWithComponents(ValueInput input) {
        if (SyncWire.replayCompat() && hbm$syncRecorded(input)) return;
        super.loadWithComponents(input);
        hbm$syncLoad(input);
    }

    public void loadCustomOnly(ValueInput input) {
        super.loadCustomOnly(input);
        hbm$syncLoad(input);
    }

    public final boolean applyUnitSync(long revision, long base, ByteBuf body) {
        if (!((Object) this instanceof SyncUnitSchema schema)) return false;
        if (revision <= Math.abs(hbm$syncClientUnitRevision)) return true;
        if (base != 0 && base != hbm$syncClientUnitRevision) return false;
        SyncUnitState capture = hbm$syncCapture(schema);
        if (capture == null) {
            if (base == 0) SyncUnitFrame.readInitial(schema, body);
            else SyncUnitFrame.read(schema, body);
        } else if (base == 0) {
            SyncUnitFrame.readUnits(schema, body, true, capture, revision);
            schema.afterInitialSyncUnits();
        } else {
            schema.afterSyncUnits(SyncUnitFrame.readUnits(schema, body, false, capture, revision));
        }
        if (body.isReadable()) throw new DecoderException("Trailing machine sync unit data");
        hbm$syncClientUnitRevision = revision;
        return true;
    }

    public final void syncTo(ServerPlayer player) {
        if (!((Object) this instanceof SyncUnitSchema schema)) return;
        if ((SyncWire.initialLayout(getClass()) & SyncWire.INITIAL_EXTRAS) != 0
                && schema.initialMatchesSyncUnits()) {
            ChunkTrackerIndex.beginInitial(player);
            try {
                player.connection.send(ClientboundBlockEntityDataPacket.create(this));
            } finally {
                ChunkTrackerIndex.endInitial();
            }
            return;
        }
        SyncUnitState.Snapshot publication = hbm$syncUnitSnapshot(schema);
        int type = BuiltInRegistries.BLOCK_ENTITY_TYPE.getId(getType());
        long base = publication.base(0);
        long units = publication.selectedUnits(base);
        PacketWire.sendTo(
                publication.retainFrame(getBlockPos().asLong(), type, base, units), player);
        ChunkTrackerIndex.snapshotSent(player, this, publication.revision());
        if ((Object) this instanceof BlobSynced source) source.syncBlob().sendFull(player);
    }

    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        if (!((Object) this instanceof SyncUnitSchema schema))
            return super.getUpdateTag(registries);
        if (SyncWire.replayCompat() && getLevel() != null && getLevel().isClientSide()) {
            return hbm$syncReceivedTag(registries, schema);
        }
        return hbm$syncUnitUpdateTag(registries, schema);
    }

    private CompoundTag hbm$syncReceivedTag(
            HolderLookup.Provider registries, SyncUnitSchema schema) {
        CompoundTag tag = super.getUpdateTag(registries);
        SyncUnitState state = hbm$syncUnitState;
        SyncUnitState.Snapshot received = state == null ? null : state.snapshot();
        if (received == null) return tag;
        ByteBuf scratch = SyncWire.SCRATCH.get();
        scratch.clear();
        VarLong.write(scratch, received.revision());
        received.writeBody(schema.syncUnitMask(), scratch);
        schema.writeInitialExtras(scratch);
        byte[] bytes = new byte[scratch.readableBytes()];
        scratch.getBytes(scratch.readerIndex(), bytes);
        tag.putByteArray(SyncWire.KEY, bytes);
        return tag;
    }

    private CompoundTag hbm$syncUnitUpdateTag(
            HolderLookup.Provider registries, SyncUnitSchema schema) {
        hbm$syncBind();
        SyncUnitState.Snapshot publication = hbm$syncUnitSnapshot(schema);
        int layout = SyncWire.initialLayout(getClass());
        boolean published = (layout & SyncWire.INITIAL_REPUBLISHES) != 0 || hbm$syncRelays();
        if (hbm$syncInitial != null
                && hbm$syncInitialVersion == hbm$syncVersion
                && (published && (layout & SyncWire.INITIAL_EXTRAS) == 0
                        || (hbm$syncDirty & 2) == 0 && !hbm$syncRelays())) {
            hbm$syncDirty &= ~2;
            ChunkTrackerIndex.initialSnapshot(this, publication, schema.initialMatchesSyncUnits());
            return hbm$syncInitial;
        }
        ByteBuf scratch = SyncWire.SCRATCH.get();
        scratch.clear();
        VarLong.write(scratch, publication.revision());
        if (published) publication.writeBody(schema.syncUnitMask(), scratch);
        else SyncUnitFrame.writeInitial(schema, scratch);
        schema.writeInitialExtras(scratch);
        byte[] bytes = new byte[scratch.readableBytes()];
        scratch.getBytes(scratch.readerIndex(), bytes);
        CompoundTag tag = super.getUpdateTag(registries);
        tag.putByteArray(SyncWire.KEY, bytes);
        hbm$syncDirty &= ~2;
        hbm$syncInitialVersion = hbm$syncVersion;
        ChunkTrackerIndex.initialSnapshot(this, publication, schema.initialMatchesSyncUnits());
        return hbm$syncInitial = tag;
    }

    public Packet<ClientGamePacketListener> getUpdatePacket() {
        if ((Object) this instanceof SyncUnitSchema) syncToTracking();
        return null;
    }

    private void com$hbm$blockentity$Synced$setRemoved() {
        hbm$syncRemove();
    }

    @Override
    public void clearRemoved() {
        super.clearRemoved();
        syncWatching(true);
    }
}
