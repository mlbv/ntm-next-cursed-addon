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

import com.hbm.api.energymk2.EnergyHandler;
import com.hbm.blockentity.BlockEntityTicks;
import com.hbm.blockentity.GraphResident;
import com.hbm.blockentity.Synced;
import com.hbm.blocks.multiblock.MultiblockCoreBlock;
import com.hbm.blocks.multiblock.MultiblockFootprint;
import com.hbm.blocks.multiblock.MultiblockSurface;
import com.hbm.client.ClientSyncRecovery;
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
import com.hbm.sound.SoundHandle;
import com.hbm.util.ChunkUtil;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.blocks.machine.turbine.TurbineComponentBlock;
import com.leafia.blocks.machine.turbine.TurbineCoreBlock;
import com.leafia.capability.OwnedFluidPort;
import com.leafia.control.ControlProvider;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueFloat;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.DecoderException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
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
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

public final class TurbineCoreBlockEntity extends BlockEntity
        implements BlockEntityTicks,
                Synced,
                SyncUnitSchema,
                GraphResident,
                ControlProvider,
                EnergyHandler {
    public enum Error {
        OPEN_END,
        NOT_ALIGNED,
        INCOMPATIBLE_SIZE,
        BUG,
        NO_IDENTIFIER,
        IDENTIFIER_MISMATCH,
        CANT_DECOMPRESS,
        INVALID_IDENTIFIER,
        NO_BLADES,
        TOO_LONG
    }

    public record AssemblyError(BlockPos first, BlockPos second, Error reason) {}

    static final class Slot {
        final long origin;
        final int shaft;
        final BlockState state;
        final @Nullable Fluid identifier;
        @Nullable TurbineStage stage;
        @Nullable TurbineComponentBlockEntity member;

        Slot(TurbineComponentBlockEntity component, int shaft) {
            origin = component.getBlockPos().asLong();
            this.shaft = shaft;
            state = component.getBlockState();
            identifier =
                    component instanceof TurbineFluidPortBlockEntity port
                            ? port.identifier()
                            : null;
        }
    }

    private static final long[] NO_CHUNKS = new long[0];
    final List<Slot> slots = new ArrayList<>();
    final List<TurbineStage> stages = new ArrayList<>();
    final List<TurbinePowerPortBlockEntity> powerPorts = new ArrayList<>();
    final EnergyHandler[] powerBuffers = {this};
    FluidTankNTM[] tanks = new FluidTankNTM[0];
    private int length, overdrive, stressTimer;
    private double weight, rps, turbulence, admission, governorIntegral, generatorLoad = .000001D;
    private double physicalEquilibrium,
            targetRps,
            driveTorque,
            generatorTorque,
            frictionTorque,
            windageTorque;
    private long power, generated, generatedPerSecond;
    private final long[] generationHistory = new long[20];
    private int historyCursor;
    private boolean surgeReason, inverseReason, stackReason, pendingAttach;
    private double previousAngle, angle;
    private volatile TurbineFrame frame = TurbineFrame.EMPTY;
    private long[] filedChunks = NO_CHUNKS;
    private TurbineFrame.Stage[] clientStageFrames = new TurbineFrame.Stage[0];
    public SoundHandle[] loopSounds = new SoundHandle[0];
    public int clientAssemblyRevision, audioAssemblyRevision;

    public void stopSounds() {
        for (var sound : loopSounds) sound.stop();
        loopSounds = new SoundHandle[0];
    }

    @Override
    public void setRemoved() {
        stopSounds();
        super.setRemoved();
        if (level instanceof ServerLevel server) leaveShafts(server);

        com$hbm$blockentity$Synced$setRemoved();
    }

    public TurbineCoreBlockEntity(BlockPos pos, BlockState state) {
        super(CursedBlockEntities.MODULAR_TURBINE_CORE.get(), pos, state);
    }

    public Direction direction() {
        return getBlockState().getValue(MultiblockCoreBlock.FACING).getOpposite();
    }

    public double rps() {
        return rps;
    }

    public double turbulence() {
        return turbulence;
    }

    public double weight() {
        return weight;
    }

    public int length() {
        return length;
    }

    public int overdrive() {
        return overdrive;
    }

    public long generated() {
        return generated;
    }

    public long power() {
        return power;
    }

    public double admission() {
        return admission;
    }

    public boolean surgeReason() {
        return surgeReason;
    }

    public boolean inverseReason() {
        return inverseReason;
    }

    public boolean stackReason() {
        return stackReason;
    }

    public TurbineFrame frame() {
        return frame;
    }

    public boolean assembled() {
        return length > 0 && !pendingAttach;
    }

    @Override
    public long getPower() {
        return power;
    }

    @Override
    public long getMaxPower() {
        return power;
    }

    @Override
    public long getReceiveRate() {
        return 0;
    }

    @Override
    public long transferPower(long amount) {
        return amount;
    }

    @Override
    public void setPower(long amount) {
        power = Math.clamp(amount, 0, power);
    }

    @Override
    public void onEnergyChanged() {}

    public void installOverdrive(int tier) {
        if (tier < 1 || tier > 3)
            throw new IllegalArgumentException("Invalid turbine overdrive tier " + tier);
        if (overdrive == 0) {
            overdrive = tier;
            markChanged();
            syncUnitsChanged(-1, 1L);
        }
    }

    public int removeOverdrive() {
        int previous = overdrive;
        if (previous != 0) {
            overdrive = 0;
            markChanged();
            syncUnitsChanged(-1, 1L);
        }
        return previous;
    }

    public void disassemble() {
        if (length == 0 && stages.isEmpty() && slots.isEmpty()) return;
        for (var port : List.copyOf(powerPorts)) port.retireCore(this);
        for (var slot : slots) if (slot.member != null) slot.member.detach();
        OwnedFluidPort.retireStorage(this, tanks);
        leaveShafts((ServerLevel) level);
        slots.clear();
        stages.clear();
        tanks = new FluidTankNTM[0];
        length = 0;
        weight = 0;
        generatorLoad = .000001D;
        admission = governorIntegral = 0;
        pendingAttach = false;
        markChanged();
        syncUnitsChanged(-1, 7L);
    }

    public @Nullable AssemblyError assemble() {
        disassemble();
        Direction direction = direction();
        BlockPos previous = worldPosition;
        TurbinePart previousPart = TurbinePart.core();
        boolean previousSeparator = false;
        TurbineStage stage = null;
        BlockPos previousPort = null;
        var server = (ServerLevel) level;
        for (int shaft = 0; ; shaft++) {
            BlockPos position = worldPosition.relative(direction, shaft + 1);
            if (shaft > 300) return fail(worldPosition, position, Error.TOO_LONG);
            LevelChunk chunk =
                    MultiblockCoreBlock.readableChunk(server, position.getX(), position.getZ());
            BlockState state = chunk == null ? null : chunk.getBlockState(position);
            BlockPos owner =
                    state == null ? null : MultiblockSurface.coreOfAny(level, position, state);
            LevelChunk held =
                    owner == null
                            ? null
                            : MultiblockCoreBlock.readableChunk(server, owner.getX(), owner.getZ());
            if (state == null || owner != null && held == null) {
                disassemble();
                return new AssemblyError(previous, position, Error.OPEN_END);
            }
            BlockEntity entity = held == null ? null : held.getBlockEntity(owner);
            if (!(entity instanceof TurbineComponentBlockEntity component)) {
                if (state.getBlock() instanceof TurbineComponentBlock)
                    return fail(previous, position, Error.BUG);
                if (!previousSeparator) return fail(previous, position, Error.OPEN_END);
                if (stage != null) {
                    var error = validateStage(stage, position);
                    if (error != null) return error;
                }
                length = shaft;
                break;
            }
            if (!holds(component)) {
                var part = component.part();
                BlockPos core = component.getBlockPos();
                Direction partFacing = component.direction();
                boolean aligned =
                        direction.getAxis() == Direction.Axis.X
                                ? core.getZ() == position.getZ()
                                : core.getX() == position.getX();
                if (!aligned
                        || core.getY() + part.shaftHeight() != position.getY()
                        || partFacing.getAxis() != direction.getAxis())
                    return fail(previous, position, Error.NOT_ALIGNED);
                if (!part.compatible(previousPart))
                    return fail(previous, position, Error.INCOMPATIBLE_SIZE);
                var slot = new Slot(component, shaft);
                slots.add(slot);
                component.link(this, slot);
                weight += part.weight();
                boolean separates = part.role().separates;
                if (part.role() == TurbinePart.Role.INLINE_PORT && previousSeparator)
                    separates = false;
                boolean joins =
                        !separates || part.role() == TurbinePart.Role.INLINE_PORT && stage != null;
                if (!separates && !previousSeparator && shaft == 0)
                    return fail(previous, position, Error.OPEN_END);
                if (joins) {
                    if (stage == null) {
                        stage = new TurbineStage();
                        stages.add(stage);
                    }
                    stage.positions.add(shaft);
                    slot.stage = stage;
                    component.stage = stage;
                    if (part.role() == TurbinePart.Role.BLADES) {
                        stage.blades.put(shaft, partFacing != direction);
                        stage.size = part.size();
                    }
                    if (component instanceof TurbineFluidPortBlockEntity port
                            && port.identifier() != null) {
                        if (stage.type != null
                                && (stage.type != port.identifier() || !stage.decompress))
                            return fail(previousPort, position, Error.IDENTIFIER_MISMATCH);
                        stage.type = port.identifier();
                        stage.decompress = true;
                        previousPort = position;
                        if (TurbineSteam.index(stage.type) < 0)
                            return fail(previous, position, Error.INVALID_IDENTIFIER);
                        if (TurbineSteam.next(stage.type, true) == null)
                            return fail(previous, position, Error.CANT_DECOMPRESS);
                    }
                }
                if (separates) {
                    if (stage != null) {
                        var error = validateStage(stage, previous);
                        if (error != null) return error;
                    }
                    stage = null;
                }
                previousSeparator = part.role().separates;
                previousPart = part;
            }
            previous = position;
        }
        for (var current : stages) {
            current.initializeTanks();
            current.compile();
        }
        double weightedLog = 0, totalAuthority = 0;
        for (var current : stages) {
            if (current.inletWhirl <= 0 || current.radius <= 0) continue;
            weightedLog += current.authority * Math.log(current.inletWhirl / current.radius);
            totalAuthority += current.authority;
        }
        if (totalAuthority > 0) {
            double reference = Math.exp(weightedLog / totalAuthority);
            for (var current : stages)
                current.baseGear =
                        current.inletWhirl > 0 && current.radius > 0
                                ? current.inletWhirl / current.radius / reference
                                : 1;
        }
        rebuildStorage();
        compileGenerator();
        fileShafts(server);
        markChanged();
        syncUnitsChanged(-1, 7L);
        return null;
    }

    private boolean holds(TurbineComponentBlockEntity component) {
        for (var slot : slots) if (slot.member == component) return true;
        return false;
    }

    private void fileShafts(ServerLevel server) {
        filedChunks = TurbineShafts.file(server, this, length);
    }

    private void leaveShafts(ServerLevel server) {
        if (filedChunks.length == 0) return;
        TurbineShafts.leave(server, worldPosition, filedChunks);
        filedChunks = NO_CHUNKS;
    }

    private @Nullable AssemblyError validateStage(TurbineStage stage, BlockPos end) {
        if (stage.type == null)
            return fail(
                    worldPosition.relative(direction(), stage.start() + 1),
                    end,
                    Error.NO_IDENTIFIER);
        if (stage.blades.isEmpty())
            return fail(
                    worldPosition.relative(direction(), stage.start() + 1), end, Error.NO_BLADES);
        return null;
    }

    private AssemblyError fail(BlockPos first, BlockPos second, Error reason) {
        var error = new AssemblyError(first, second, reason);
        disassemble();
        return error;
    }

    private void compileGenerator() {
        generatorLoad = .000001D;
        for (var slot : slots)
            if (((TurbineComponentBlock) slot.state.getBlock()).part().role()
                    == TurbinePart.Role.GENERATOR) generatorLoad += 5D;
    }

    void tanksChanged() {
        markChanged();
        syncUnitsChanged(-1, 4L);
    }

    private void rebuildStorage() {
        tanks = new FluidTankNTM[stages.size() * 2];
        for (int i = 0; i < stages.size(); i++) {
            var stage = stages.get(i);
            tanks[i * 2] = stage.input;
            tanks[i * 2 + 1] = stage.output;
            stage.input.bindOwner(this);
            stage.output.bindOwner(this);
        }
        for (var slot : slots) {
            var member = slot.member;
            member.publishStage();
            if (member instanceof TurbineFluidPortBlockEntity port) port.rebuildView();
        }
    }

    @Override
    public void tickServer() {
        if (pendingAttach) return;
        if (stressTimer <= 0) {
            stressTimer = 70;
            TurbineEffects.stress((ServerLevel) level, worldPosition, direction(), length, rps);
        }
        stressTimer--;
        double oldRps = rps,
                oldTurbulence = turbulence,
                oldAdmission = admission,
                oldIntegral = governorIntegral;
        long oldGenerated = generated;
        boolean oldSurge = surgeReason, oldInverse = inverseReason, oldStack = stackReason;
        boolean storageChanged = false, savedStageChanged = false;
        double stackTurbulence = 0;
        surgeReason = inverseReason = stackReason = false;
        power = generated = 0;
        targetRps = driveTorque = generatorTorque = frictionTorque = windageTorque = 0;
        if (weight > 0) {
            double governed =
                    TurbineConfig.governedRps() + TurbineRotorMath.overdriveBoost(overdrive);
            double error = governed - rps,
                    proportional = error * .04D,
                    unclamped = governorIntegral + proportional;
            double target = Math.clamp(unclamped, 0D, 1D);
            if (target == unclamped || target <= 0 && error > 0 || target >= 1 && error < 0)
                governorIntegral += error * .0025D;
            target = Math.clamp(governorIntegral + proportional, 0D, 1D);
            admission += Math.clamp(target - admission, -.02D, .02D);
            double omega = rps * TurbineRotorMath.TWO_PI, intercept = 0, slope = 0;
            for (var stage : stages) {
                int oldInput = stage.input.getFill(),
                        oldOutput = stage.output.getFill(),
                        oldConsumed = stage.lastConsumed;
                double oldCarry = stage.opCarry,
                        oldBuffer = stage.bufferMass,
                        oldNominal = stage.nominalMass;
                boolean markersChanged =
                        !stage.receiving.isEmpty()
                                && !stage.receiving.equals(stage.previousReceiving);
                stage.evaluate(admission, TurbineConfig.governed());
                storageChanged |=
                        oldInput != stage.input.getFill()
                                || oldOutput != stage.output.getFill()
                                || oldConsumed != stage.lastConsumed
                                || markersChanged;
                savedStageChanged |=
                        oldCarry != stage.opCarry
                                || oldBuffer != stage.bufferMass
                                || oldNominal != stage.nominalMass;
                double inverse =
                        stage.wrongBlades
                                * 2D
                                / stage.blades.size()
                                * Math.min(stage.lastConsumed, 1);
                inverseReason |= inverse > .3D;
                turbulence = Math.min(turbulence + inverse, 100);
                stackTurbulence =
                        Math.max(
                                stackTurbulence,
                                TurbineRotorMath.bladeStackTurbulence(
                                        stage.maxStacked,
                                        TurbineConfig.optimalLength(),
                                        stage.lastConsumed));
                double gear = stage.baseGear * TurbineRotorMath.GEAR_SCALE;
                intercept += stage.torqueScale * stage.inletWhirl * gear;
                slope += stage.torqueScale * stage.radius * gear * gear;
                driveTorque +=
                        TurbineRotorMath.bladeDrive(
                                omega, gear, stage.radius, stage.inletWhirl, stage.torqueScale);
            }
            physicalEquilibrium =
                    TurbineRotorMath.equilibrium(
                            intercept,
                            slope,
                            generatorLoad,
                            Double.MAX_VALUE,
                            .7D,
                            .25D,
                            .05D,
                            .01D);
            targetRps = Math.min(physicalEquilibrium, governed);
            generatorTorque =
                    TurbineRotorMath.generatorTorque(omega, generatorLoad, Double.MAX_VALUE);
            frictionTorque = TurbineRotorMath.frictionTorque(rps, .7D, .25D, .05D);
            windageTorque = TurbineRotorMath.windageTorque(rps, .01D);
            rps =
                    TurbineRotorMath.advanceBounded(
                            rps,
                            driveTorque,
                            generatorTorque,
                            frictionTorque,
                            windageTorque,
                            weight,
                            .8D,
                            physicalEquilibrium);
            power = generated = TurbineRotorMath.generated(generatorTorque, rps, .04D);
        }
        double surge = TurbineRotorMath.surge(targetRps, rps, TurbineConfig.governedRps());
        turbulence = Math.max(turbulence - turbulence * .008D - .008D, 0);
        turbulence = Math.min(turbulence + stackTurbulence, 100);
        double loadFactor = Math.pow(Math.max(generatorTorque, 0) / 10000, .5D);
        turbulence =
                Math.min(
                        turbulence
                                + surge
                                        * TurbineConfig.surgeMultiplier()
                                        * Math.pow(loadFactor, 2.25D),
                        100);
        surgeReason = surge > .3D;
        stackReason = stackTurbulence > .3D;
        rps -= rps * Math.pow(turbulence / 100, 1.35D) * .05D;
        generatedPerSecond -= generationHistory[historyCursor];
        generationHistory[historyCursor] = generated;
        generatedPerSecond += generated;
        historyCursor = (historyCursor + 1) % 20;
        boolean summaryChanged =
                oldRps != rps
                        || oldTurbulence != turbulence
                        || oldGenerated != generated
                        || oldSurge != surgeReason
                        || oldInverse != inverseReason
                        || oldStack != stackReason;
        if (summaryChanged
                || storageChanged
                || savedStageChanged
                || oldAdmission != admission
                || oldIntegral != governorIntegral) markChanged();
        if (summaryChanged) syncUnitsChanged(-1, 1L);
        if (storageChanged) syncUnitsChanged(-1, 4L);
        networkPackNTTracking();
    }

    @Override
    public void tickClient() {
        previousAngle = angle;
        angle += TurbineRotorMath.visualDeltaAngle(rps);
        if (angle >= 360) {
            angle -= 360;
            previousAngle -= 360;
        }
        frame = new TurbineFrame(previousAngle, angle, rps, turbulence, length, clientStageFrames);
        TurbineClientTickers.tick(this);
    }

    void componentLoaded(TurbineComponentBlockEntity loaded) {
        if (pendingAttach) {
            attachSaved();
            return;
        }
        long origin = loaded.getBlockPos().asLong();
        for (var slot : slots)
            if (slot.origin == origin) {
                if (slot.member == null) relink(slot, loaded);
                return;
            }
    }

    void chunkReadable(long chunk) {
        if (pendingAttach) {
            attachSaved();
            return;
        }
        var server = (ServerLevel) level;
        boolean own = chunk == ChunkPos.pack(worldPosition);
        for (var slot : slots) {
            if (slot.member != null) continue;
            int x = BlockPos.getX(slot.origin), z = BlockPos.getZ(slot.origin);
            if (!own && ChunkPos.pack(x >> 4, z >> 4) != chunk) continue;
            var held = MultiblockCoreBlock.readableChunk(server, x, z);
            if (held != null
                    && held.getBlockEntity(BlockPos.of(slot.origin))
                            instanceof TurbineComponentBlockEntity member) relink(slot, member);
        }
    }

    private void relink(Slot slot, TurbineComponentBlockEntity member) {
        if (!worldPosition.equals(member.controllerPosition())
                || member.shaftIndex() != slot.shaft
                || member.getBlockState() != slot.state
                || member instanceof TurbineFluidPortBlockEntity port
                        && port.identifier() != slot.identifier
                || !physicalMember(member, slot.shaft)) return;
        member.link(this, slot);
        member.publishStage();
        if (member instanceof TurbineFluidPortBlockEntity port) port.rebuildView();
    }

    private boolean physicalMember(TurbineComponentBlockEntity component, int shaft) {
        if (shaft < 0
                || shaft >= length
                || component.direction().getAxis() != direction().getAxis()) return false;
        BlockPos origin = component.getBlockPos(),
                first = worldPosition.relative(direction(), shaft + 1);
        var block = (TurbineComponentBlock) component.getBlockState().getBlock();
        var footprint =
                block.footprint(component.getBlockState().getValue(MultiblockCoreBlock.FACING));
        if (origin.getY() + component.part().shaftHeight() != worldPosition.getY()
                || direction().getAxis() == Direction.Axis.X
                        && origin.getZ() != worldPosition.getZ()
                || direction().getAxis() == Direction.Axis.Z
                        && origin.getX() != worldPosition.getX()
                || !footprint.contains(
                        first.getX() - origin.getX(),
                        first.getY() - origin.getY(),
                        first.getZ() - origin.getZ())) return false;
        for (int i = 0; i < footprint.offsets.length; i++) {
            BlockPos cell = origin.offset(BlockPos.of(footprint.offsets[i]));
            if (cell.getY() != worldPosition.getY()
                    || direction().getAxis() == Direction.Axis.X
                            && cell.getZ() != worldPosition.getZ()
                    || direction().getAxis() == Direction.Axis.Z
                            && cell.getX() != worldPosition.getX()) continue;
            int at =
                    (cell.getX() - worldPosition.getX()) * direction().getStepX()
                            + (cell.getZ() - worldPosition.getZ()) * direction().getStepZ();
            if (at <= 0 || at > length) return false;
            var actual = ChunkUtil.blockStateIfLoaded(level, cell);
            if (actual == null || !MultiblockFootprint.matches(actual, footprint.states[i]))
                return false;
            long owner =
                    MultiblockSurface.recordedCorePacked(
                            (ServerLevel) level, cell.getX(), cell.getY(), cell.getZ());
            if (MultiblockSurface.hasCore(owner) && owner != origin.asLong()) return false;
        }
        return true;
    }

    private void attachSaved() {
        var server = (ServerLevel) level;
        List<TurbineComponentBlockEntity> found = new ArrayList<>();
        for (int shaft = 0; shaft < length; shaft++) {
            BlockPos position = worldPosition.relative(direction(), shaft + 1);
            LevelChunk chunk =
                    MultiblockCoreBlock.readableChunk(server, position.getX(), position.getZ());
            if (chunk == null) return;
            BlockPos owner =
                    MultiblockSurface.coreOfAny(level, position, chunk.getBlockState(position));
            if (owner == null) {
                disassemble();
                return;
            }
            LevelChunk held = MultiblockCoreBlock.readableChunk(server, owner.getX(), owner.getZ());
            if (held == null) return;
            if (!(held.getBlockEntity(owner) instanceof TurbineComponentBlockEntity component)) {
                disassemble();
                return;
            }
            if (!found.contains(component)) found.add(component);
        }
        for (var component : found) {
            int shaft =
                    (component.getBlockPos().getX() - worldPosition.getX()) * direction().getStepX()
                            + (component.getBlockPos().getZ() - worldPosition.getZ())
                                    * direction().getStepZ()
                            - 1;
            var slot = new Slot(component, shaft);
            for (var stage : stages)
                if (stage.positions.contains(shaft)) {
                    slot.stage = stage;
                    break;
                }
            slots.add(slot);
            component.link(this, slot);
        }
        compileGenerator();
        rebuildStorage();
        pendingAttach = false;
    }

    @Override
    public void onGraphLoad(ServerLevel server) {
        if (!pendingAttach) return;
        fileShafts(server);
        attachSaved();
    }

    @Override
    public void onGraphDetach(ServerLevel server) {
        disassemble();
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (overdrive != 0) {
            Containers.dropItemStack(
                    level,
                    pos.getX(),
                    pos.getY(),
                    pos.getZ(),
                    new ItemStack(TurbineCoreBlock.overdriveItem(overdrive)));
            overdrive = 0;
        }
        disassemble();
        super.preRemoveSideEffects(pos, state);
    }

    @Override
    protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        out.putDouble("rps", rps);
        out.putDouble("turbulence", turbulence);
        out.putInt("overdrive", overdrive);
        out.putInt("length", length);
        out.putDouble("weight", weight);
        out.putDouble("admission", admission);
        out.putDouble("integral", governorIntegral);
        out.putInt("stageCount", stages.size());
        for (int i = 0; i < stages.size(); i++) stages.get(i).save(out.child("stage" + i));
    }

    @Override
    protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        rps = in.getDoubleOr("rps", 0);
        turbulence = in.getDoubleOr("turbulence", 0);
        overdrive = in.getIntOr("overdrive", 0);
        length = in.getIntOr("length", 0);
        weight = in.getDoubleOr("weight", 0);
        admission = in.getDoubleOr("admission", 0);
        governorIntegral = in.getDoubleOr("integral", 0);
        int count = in.getIntOr("stageCount", 0);
        if (length < 0
                || length > 300
                || count < 0
                || count > 150
                || overdrive < 0
                || overdrive > 3
                || !Double.isFinite(rps)
                || rps < 0
                || !Double.isFinite(weight)
                || weight < 0
                || !Double.isFinite(turbulence)
                || turbulence < 0
                || turbulence > 100
                || !Double.isFinite(admission)
                || admission < 0
                || admission > 1
                || !Double.isFinite(governorIntegral))
            throw new IllegalArgumentException("Invalid saved modular turbine");
        stages.clear();
        for (int i = 0; i < count; i++) stages.add(TurbineStage.load(in.childOrEmpty("stage" + i)));
        pendingAttach = length > 0;
    }

    @Override
    public long syncUnitMask() {
        return 7L;
    }

    @Override
    public void writeSyncUnit(int unit, ByteBuf out) {
        if (unit == 0) {
            out.writeDouble(rps)
                    .writeDouble(turbulence)
                    .writeDouble(weight)
                    .writeLong(generated)
                    .writeByte(overdrive)
                    .writeByte(
                            (surgeReason ? 1 : 0)
                                    | (inverseReason ? 2 : 0)
                                    | (stackReason ? 4 : 0));
            return;
        }
        if (unit == 1) {
            out.writeShort(length).writeShort(stages.size());
            for (var stage : stages) {
                out.writeByte(TurbineSteam.index(stage.type))
                        .writeByte(stage.size)
                        .writeBoolean(stage.decompress)
                        .writeDouble(stage.baseGear);
                out.writeShort(stage.positions.size());
                for (int position : stage.positions) out.writeShort(position);
            }
            return;
        }
        if (unit != 2) throw new IllegalArgumentException("Unknown turbine unit " + unit);
        out.writeShort(stages.size());
        for (var stage : stages) {
            stage.input.packetSerialize(out);
            stage.output.packetSerialize(out);
            out.writeInt(stage.lastConsumed);
            int[] receiving = stage.previousReceiving.toIntArray();
            Arrays.sort(receiving);
            out.writeShort(receiving.length);
            for (int position : receiving) out.writeShort(position);
        }
    }

    @Override
    public void readSyncUnit(int unit, ByteBuf in) {
        if (unit == 0) {
            rps = in.readDouble();
            turbulence = in.readDouble();
            weight = in.readDouble();
            generated = in.readLong();
            overdrive = in.readUnsignedByte();
            int reasons = in.readUnsignedByte();
            surgeReason = (reasons & 1) != 0;
            inverseReason = (reasons & 2) != 0;
            stackReason = (reasons & 4) != 0;
            return;
        }
        if (unit == 1) {
            clientAssemblyRevision++;
            length = in.readUnsignedShort();
            int count = in.readUnsignedShort();
            if (length > 300 || count > 150)
                throw new IllegalArgumentException("Oversized turbine synchronization");
            stages.clear();
            clientStageFrames = new TurbineFrame.Stage[count];
            for (int i = 0; i < count; i++) {
                TurbineStage stage = new TurbineStage();
                stage.type = TurbineSteam.fluid(in.readUnsignedByte());
                stage.size = in.readUnsignedByte();
                stage.decompress = in.readBoolean();
                stage.baseGear = in.readDouble();
                int positions = in.readUnsignedShort();
                if (positions > 300) throw new IllegalArgumentException("Oversized turbine stage");
                for (int j = 0; j < positions; j++) stage.positions.add(in.readUnsignedShort());
                stage.input = new FluidTankNTM(0);
                stage.output = new FluidTankNTM(0);
                stages.add(stage);
                clientStageFrames[i] =
                        new TurbineFrame.Stage(
                                stage.size, 0, stage.positions.toIntArray(), new int[0]);
            }
            return;
        }
        if (unit != 2) throw new IllegalArgumentException("Unknown turbine unit " + unit);
        int count = in.readUnsignedShort();
        if (count != stages.size())
            throw new IllegalArgumentException("Turbine runtime state precedes its assembly");
        var nextFrames = new TurbineFrame.Stage[count];
        for (int i = 0; i < count; i++) {
            var stage = stages.get(i);
            stage.input.packetDeserialize(in);
            stage.output.packetDeserialize(in);
            stage.lastConsumed = in.readInt();
            stage.previousReceiving.clear();
            int receiving = in.readUnsignedShort();
            if (receiving > stage.positions.size())
                throw new IllegalArgumentException("Invalid turbine flow markers");
            for (int j = 0; j < receiving; j++) stage.previousReceiving.add(in.readUnsignedShort());
            nextFrames[i] =
                    new TurbineFrame.Stage(
                            stage.size,
                            stage.lastConsumed,
                            clientStageFrames[i].positions(),
                            stage.previousReceiving.toIntArray());
        }
        clientStageFrames = nextFrames;
    }

    @Override
    public Map<String, DataValue> getQueryData() {
        return Map.of(
                "rps",
                new DataValueFloat((float) rps),
                "turbulence",
                new DataValueFloat((float) turbulence),
                "generated",
                new DataValueFloat((float) generatedPerSecond));
    }

    @Override
    public BlockPos getControlPos() {
        return worldPosition;
    }

    @Override
    public Level getControlWorld() {
        return level;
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
