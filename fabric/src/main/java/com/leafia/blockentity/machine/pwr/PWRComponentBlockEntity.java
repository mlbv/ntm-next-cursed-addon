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

package com.leafia.blockentity.machine.pwr;

import com.hbm.api.fluidmk2.PlainFluidProvider;
import com.hbm.api.fluidmk2.PlainFluidReceiver;
import com.hbm.blockentity.BlockEntityTicks;
import com.hbm.blockentity.GraphResident;
import com.hbm.blockentity.Synced;
import com.hbm.blocks.network.FluidPipeBlock;
import com.hbm.client.ClientSyncRecovery;
import com.hbm.inventory.fluid.tank.FluidTankAccess;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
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
import com.hbm.platform.Caps;
import com.hbm.util.ChunkUtil;
import com.leafia.capability.OwnedFluidHost;
import com.leafia.capability.OwnedFluidPort;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.DecoderException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.VarLong;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

public abstract class PWRComponentBlockEntity extends BlockEntity
        implements BlockEntityTicks,
                Synced,
                SyncUnitSchema,
                PWRGeometryListener,
                PlainFluidProvider,
                PlainFluidReceiver,
                FluidTankAccess,
                GraphResident,
                OwnedFluidHost {
    public enum Status {
        UNFORMED,
        FORMED,
        UNREADABLE,
        INCOMPATIBLE,
        CAPACITY,
        NO_OWNER
    }

    @Nullable BlockPos ownerPosition;
    @Nullable PWRStorage storage;
    PWRTopology.@Nullable Result topology;
    private final List<PWRStorage> preserved = new ArrayList<>();
    private OwnedFluidPort rescuePort = OwnedFluidPort.none();
    private Status status = Status.UNFORMED;
    private boolean geometryDirty = true;

    protected PWRComponentBlockEntity(
            BlockEntityType<?> type, BlockPos position, BlockState state) {
        super(type, position, state);
    }

    public @Nullable PWRStorage ownStorage() {
        return storage;
    }

    public @Nullable BlockPos ownerPosition() {
        return ownerPosition;
    }

    public Status status() {
        return status;
    }

    public Component statusText() {
        var payload = gathered();
        if (payload != null && payload.failureSpent())
            return Component.translatable("leafia.pwr.failure.spent");
        var message =
                Component.translatable(
                        "leafia.pwr.status." + status.name().toLowerCase(Locale.ROOT));
        if (payload == null && payloads().stream().anyMatch(PWRStorage::failureSpent))
            message.append(" ").append(Component.translatable("leafia.pwr.failure.spent"));
        return message;
    }

    public List<PWRStorage> payloads() {
        var all = new ArrayList<PWRStorage>();
        if (storage != null) all.add(storage);
        all.addAll(preserved);
        return List.copyOf(all);
    }

    public boolean ownsStorage(PWRStorage payload) {
        return storage == payload || preserved.contains(payload);
    }

    public boolean rescueAvailable() {
        return status != Status.FORMED && (storage != null || !preserved.isEmpty());
    }

    public OwnedFluidPort rescue() {
        return rescueAvailable() ? rescuePort : OwnedFluidPort.none();
    }

    public OwnedFluidPort port() {
        return rescue();
    }

    @Override
    public OwnedFluidPort ownedFluidAccess(BlockPos cell, @Nullable Direction side) {
        return port();
    }

    @Override
    public void forEachTank(Consumer<FluidTankNTM> visitor) {
        if (storage != null) for (var tank : storage.coolant.tanks) visitor.accept(tank);
        for (var payload : preserved) for (var tank : payload.coolant.tanks) visitor.accept(tank);
    }

    @Override
    public int tankCount() {
        return port().tankCount();
    }

    @Override
    public FluidTankNTM tank(int index) {
        return port().tank(index);
    }

    @Override
    public boolean canReceiveFluid(Fluid fluid) {
        return port().canReceiveFluid(fluid);
    }

    @Override
    public boolean canProvideFluid(Fluid fluid) {
        return port().canProvideFluid(fluid);
    }

    @Override
    public long getDemand(Fluid fluid, int pressure) {
        return port().getDemand(fluid, pressure);
    }

    @Override
    public long transferFluid(Fluid fluid, int pressure, long amount) {
        return port().transferFluid(fluid, pressure, amount);
    }

    @Override
    public long getFluidAvailable(Fluid fluid, int pressure) {
        return port().getFluidAvailable(fluid, pressure);
    }

    @Override
    public void useUpFluid(Fluid fluid, int pressure, long amount) {
        port().useUpFluid(fluid, pressure, amount);
    }

    @Override
    public int receivingPressureMask(Fluid fluid) {
        return port().receivingPressureMask(fluid);
    }

    @Override
    public int providingPressureMask(Fluid fluid) {
        return port().providingPressureMask(fluid);
    }

    public void payloadChanged() {
        markChanged();
        syncUnitsChanged(-1, 1L);
        if (status != Status.FORMED && level instanceof ServerLevel server) {
            var index =
                    ((com.leafia.blockentity.machine.pwr.PWRLevelAccess) (server))
                            .leafia$pwrGeometryIfPresent();
            if (index != null) index.payloadChanged(worldPosition);
        }
    }

    @Override
    public void pwrPayloadChanged() {
        geometryDirty = true;
    }

    private void rescueChanged() {
        var payloads = payloads();
        var tanks = new FluidTankNTM[payloads.size() * 8];
        for (int i = 0; i < payloads.size(); i++)
            System.arraycopy(payloads.get(i).coolant.tanks, 0, tanks, i * 8, 8);
        if (rescuePort.storageOwner() != null) rescuePort.retire();
        rescuePort =
                OwnedFluidPort.owned(
                        this,
                        tanks,
                        new int[0],
                        IntStream.range(0, tanks.length).toArray(),
                        this::payloadChanged);
        if (level instanceof ServerLevel) {
            Caps.invalidateCaps(level, worldPosition);
            FluidPipeBlock.scheduleConnections(this);
        }
        portsChanged();
    }

    protected void portsChanged() {}

    void retain(PWRStorage payload) {
        if (storage == null) storage = payload;
        else preserved.add(payload);
        payload.activate();
        geometryDirty = true;
        status = Status.UNFORMED;
        for (var held : payloads()) held.formed(false);
        markChanged();
        syncUnitsChanged(-1, 1L);
        rescueChanged();
    }

    void clearPayloads() {
        if (storage == null && preserved.isEmpty()) return;
        for (var payload : payloads()) payload.retire();
        storage = null;
        preserved.clear();
        markChanged();
        syncUnitsChanged(-1, 1L);
        rescueChanged();
    }

    static @Nullable PWRComponentBlockEntity loaded(ServerLevel level, BlockPos position) {
        var chunk = ChunkUtil.chunkIfLoaded(level, position);
        var index =
                ((com.leafia.blockentity.machine.pwr.PWRLevelAccess) (level))
                        .leafia$pwrGeometryIfPresent();
        if (chunk == null
                || !chunk.getFullStatus().isOrAfter(FullChunkStatus.FULL)
                || (index != null && !index.readable(chunk.getPos()))) return null;
        var entity = chunk.getBlockEntity(position);
        return entity instanceof PWRComponentBlockEntity part ? part : null;
    }

    public @Nullable PWRStorage gathered() {
        if (status != Status.FORMED || ownerPosition == null) return null;
        PWRComponentBlockEntity owner;
        if (level instanceof ServerLevel server) owner = loaded(server, ownerPosition);
        else
            owner =
                    ChunkUtil.blockEntityIfLoaded(level, ownerPosition)
                                    instanceof PWRComponentBlockEntity part
                            ? part
                            : null;
        return owner != null
                        && owner.status == Status.FORMED
                        && ownerPosition.equals(owner.ownerPosition)
                ? owner.storage
                : null;
    }

    void publish(
            @Nullable BlockPos owner,
            @Nullable PWRStorage payload,
            Status status,
            PWRTopology.Result topology) {
        boolean changed =
                !Objects.equals(ownerPosition, owner)
                        || storage != payload
                        || this.status != status
                        || (status == Status.FORMED && !preserved.isEmpty());
        if (storage != null && storage != payload) storage.retire();
        if (status == Status.FORMED) {
            for (var retained : preserved) if (retained != payload) retained.retire();
            preserved.clear();
        }
        if (payload != null) payload.formed(status == Status.FORMED);
        else for (var retained : preserved) retained.formed(false);
        ownerPosition = owner;
        storage = payload;
        this.status = status;
        this.topology = topology;
        geometryDirty = false;
        if (changed) {
            markChanged();
            syncUnitsChanged(-1, 1L);
            rescueChanged();
        }
        diagnosed(topology);
    }

    protected void diagnosed(PWRTopology.Result topology) {}

    public void geometryChanged() {
        geometryDirty = true;
    }

    public void diagnoseNow() {
        if (level instanceof ServerLevel) PWRAssembly.getDebugInfo(this);
    }

    protected final void tickOwner() {
        if (PWRFuelTransfer.transactionOpen()) return;
        if (geometryDirty) diagnoseNow();
        if (status == Status.FORMED && storage != null && topology != null)
            storage.tick(this, topology);
    }

    @Override
    public void tickServer() {
        tickOwner();
        networkPackNTTracking();
    }

    public void loaded() {
        geometryDirty = true;
        diagnoseNow();
    }

    public void removed() {
        if (level instanceof ServerLevel server) {
            var index =
                    ((com.leafia.blockentity.machine.pwr.PWRLevelAccess) (server))
                            .leafia$pwrGeometryIfPresent();
            if (index != null) index.forget(this);
        }
    }

    @Override
    public void pwrGeometryChanged(BlockPos source, int roles) {
        if ((roles & PWRGeometryIndex.Role.ASSEMBLY.bit()) != 0) {
            geometryChanged();
            diagnoseNow();
        }
    }

    @Override
    public void pwrResidencyChanged(ChunkPos chunk, int roles) {
        if ((roles & PWRGeometryIndex.Role.ASSEMBLY.bit()) != 0) {
            geometryChanged();
            diagnoseNow();
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (ownerPosition != null) output.putLong("pwr_owner", ownerPosition.asLong());
        if (storage != null) storage.save(output.child("pwr_storage"));
        var retained = output.childrenList("pwr_preserved");
        for (var payload : preserved) payload.save(retained.addChild());
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        ownerPosition = input.getLong("pwr_owner").map(BlockPos::of).orElse(null);
        storage =
                input.child("pwr_storage")
                        .map(
                                saved -> {
                                    var payload = new PWRStorage(this);
                                    payload.load(saved);
                                    return payload;
                                })
                        .orElse(null);
        preserved.clear();
        for (var saved : input.childrenListOrEmpty("pwr_preserved")) {
            var payload = new PWRStorage(this);
            payload.load(saved);
            preserved.add(payload);
        }
        status = Status.UNFORMED;
        geometryDirty = true;
        rescueChanged();
    }

    @Override
    public long syncUnitMask() {
        return 1L;
    }

    @Override
    public void writeSyncUnit(int unit, ByteBuf output) {
        if (unit != 0) throw new IllegalArgumentException("Unknown PWR owner sync unit " + unit);
        output.writeByte(status.ordinal());
        output.writeBoolean(ownerPosition != null);
        if (ownerPosition != null) output.writeLong(ownerPosition.asLong());
        output.writeBoolean(storage != null);
        if (storage != null) writePayload(output, storage);
        output.writeInt(preserved.size());
        for (var payload : preserved) writePayload(output, payload);
    }

    @Override
    public void readSyncUnit(int unit, ByteBuf input) {
        if (unit != 0) throw new IllegalArgumentException("Unknown PWR owner sync unit " + unit);
        status = Status.values()[input.readUnsignedByte()];
        ownerPosition = input.readBoolean() ? BlockPos.of(input.readLong()) : null;
        if (input.readBoolean()) {
            var saved = ByteBufCodecs.COMPOUND_TAG.decode(input);
            if (storage == null) storage = new PWRStorage(this);
            storage.load(
                    TagValueInput.create(
                            ProblemReporter.DISCARDING, level.registryAccess(), saved));
        } else storage = null;
        preserved.clear();
        int count = input.readInt();
        if (count < 0) throw new IllegalArgumentException("Negative PWR retained payload count");
        for (int index = 0; index < count; index++) {
            var payload = new PWRStorage(this);
            payload.load(
                    TagValueInput.create(
                            ProblemReporter.DISCARDING,
                            level.registryAccess(),
                            ByteBufCodecs.COMPOUND_TAG.decode(input)));
            preserved.add(payload);
        }
        rescueChanged();
    }

    private void writePayload(ByteBuf output, PWRStorage payload) {
        var saved =
                TagValueOutput.createWithContext(
                        ProblemReporter.DISCARDING, level.registryAccess());
        payload.save(saved);
        ByteBufCodecs.COMPOUND_TAG.encode(output, saved.buildResult());
    }

    @Override
    public void preRemoveSideEffects(BlockPos position, BlockState state) {
        if (level instanceof ServerLevel) PWRAssembly.retire(this);
        super.preRemoveSideEffects(position, state);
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

    @Override
    public void setRemoved() {
        super.setRemoved();
        hbm$syncRemove();
    }

    @Override
    public void clearRemoved() {
        super.clearRemoved();
        syncWatching(true);
    }
}
