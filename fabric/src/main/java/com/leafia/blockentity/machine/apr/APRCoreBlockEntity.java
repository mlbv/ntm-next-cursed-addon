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

package com.leafia.blockentity.machine.apr;

import com.hbm.api.fluidmk2.FluidFlushOutputs;
import com.hbm.api.fluidmk2.FluidTankHandler;
import com.hbm.api.fluidmk2.FlushLanes;
import com.hbm.blockentity.MachineBlockEntity;
import com.hbm.blocks.multiblock.MultiblockCoreBlock;
import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.hbm.items.ModDataComponents;
import com.hbm.items.ModItems;
import com.hbm.items.machine.FluidIdentifierData;
import com.hbm.items.machine.FluidIdentifierItem;
import com.hbm.packet.SyncUnitSchema;
import com.hbm.platform.Caps;
import com.hbm.platform.Platform;
import com.hbm.sound.ModSounds;
import com.hbm.sound.SoundHandle;
import com.hbm.uninos.graph.PhysicalGraph;
import com.hbm.util.ChunkUtil;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.blocks.machine.apr.APRComponentBlock;
import com.leafia.blocks.machine.apr.APRComponentContent;
import com.leafia.blocks.machine.apr.APRCoreBlock;
import com.leafia.blocks.machine.apr.APRFluidIOBlock;
import com.leafia.capability.OwnedFluidHost;
import com.leafia.capability.OwnedFluidPort;
import com.leafia.client.APRClientEffects;
import com.leafia.explosion.EndothermicExplosion;
import com.leafia.inventory.container.APRConfigurationMenu;
import com.leafia.inventory.container.APRMainMenu;
import com.leafia.inventory.fluid.CursedFluids;
import com.leafia.items.CursedItems;
import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.Arrays;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

public final class APRCoreBlockEntity extends MachineBlockEntity
        implements FluidTankHandler, SyncUnitSchema, OwnedFluidHost, MenuProvider {
    private static final int[] SLOTS = {0, 1, 2, 3, 4, 5};
    private static final int[] NO_INDICES = new int[0];
    private static final long STATE_MASK = 2L, TANK_MASK = 4L;
    final Long2ByteOpenHashMap requirements = new Long2ByteOpenHashMap();
    private int[] radii = new int[0];
    private FluidTankNTM[] chamberTanks = new FluidTankNTM[0];
    private double[] blanketTemperature = new double[0];
    private long[] chamberInputBatch = new long[0], chamberOutputBatch = new long[0];
    private double[] chamberEnergy = new double[0];
    public final FluidTankNTM coolant = new FluidTankNTM(0), coldCoolant = new FluidTankNTM(0);
    private FluidTankNTM[] canonicalTanks = {coolant, coldCoolant};
    private OwnedFluidPort[] chamberViews = new OwnedFluidPort[0];
    private OwnedFluidPort coldView =
            OwnedFluidPort.owned(
                    this, canonicalTanks, NO_INDICES, new int[] {1}, this::tanksChanged);
    private final FluidFlushOutputs flush = new FluidFlushOutputs();
    private final FluidTankNTM[] sending = {coldCoolant};
    private long coolantInputBatch = 1, coolantOutputBatch = 1;
    private double coolantEnergy;
    private boolean assembled;
    private boolean structureReadable;
    private double hullTemperature = 20, particles, rotation, control = 10, targetControl = 10;
    private int particleCapacity, damage, page;
    double[] graphs = new double[0];
    long graphTick = Long.MIN_VALUE;
    int graphTimer;
    double previousControl = 10, queuedControl = 10;

    public APRCoreBlockEntity(BlockPos position, BlockState state) {
        this(CursedBlockEntities.APR_CORE.get(), position, state);
    }

    public APRCoreBlockEntity(BlockEntityType<?> type, BlockPos position, BlockState state) {
        super(type, position, state, 6);
        coolant.bindOwner(this);
        coldCoolant.bindOwner(this);
    }

    void structureReadable(boolean value) {
        structureReadable = value;
    }

    boolean operational() {
        return assembled && structureReadable;
    }

    public int chamberCount() {
        return radii.length;
    }

    public int[] chamberRadii() {
        return radii;
    }

    public Long2ByteMap requiredCells() {
        return requirements;
    }

    public SoundHandle controlSound, turbineSound;
    public int stressSoundTimer;
    public double stressTimer = 300;

    public int radius(int chamber) {
        return radii[chamber];
    }

    int chamberIndex(int radius) {
        return Arrays.binarySearch(radii, radius);
    }

    FluidTankNTM[] layoutIdentity() {
        return canonicalTanks;
    }

    public boolean assembled() {
        return assembled;
    }

    public double hullTemperature() {
        return hullTemperature;
    }

    public double blanketTemperature(int chamber) {
        return blanketTemperature[chamber];
    }

    public double particles() {
        return particles;
    }

    public int particleCapacity() {
        return particleCapacity;
    }

    public int damage() {
        return damage;
    }

    public double rotation() {
        return rotation;
    }

    public double control() {
        return control;
    }

    public double previousControl() {
        return previousControl;
    }

    public double graph(int chamber, int sample) {
        return graphs[chamber * 16 + sample];
    }

    void applyQueuedControl() {
        previousControl = control;
        control = queuedControl;
    }

    public double targetControl() {
        return targetControl;
    }

    public int page() {
        return page;
    }

    public long powerOutput() {
        return assembled && structureReadable ? APRPhysics.power(rotation, particleCapacity) : 0;
    }

    public FluidTankNTM chamberInput(int chamber) {
        return chamberTanks[chamber * 2];
    }

    public FluidTankNTM chamberOutput(int chamber) {
        return chamberTanks[chamber * 2 + 1];
    }

    OwnedFluidPort chamberView(int chamber) {
        return chamberViews[chamber];
    }

    OwnedFluidPort coldView() {
        return coldView;
    }

    private void rebuildPorts() {
        for (var port : chamberViews) port.retire();
        coldView.retire();
        canonicalTanks = new FluidTankNTM[chamberTanks.length + 2];
        canonicalTanks[0] = coolant;
        canonicalTanks[1] = coldCoolant;
        System.arraycopy(chamberTanks, 0, canonicalTanks, 2, chamberTanks.length);
        chamberViews = new OwnedFluidPort[radii.length];
        for (int i = 0; i < radii.length; i++)
            chamberViews[i] =
                    OwnedFluidPort.owned(
                            this,
                            canonicalTanks,
                            new int[] {2 + i * 2, 0},
                            new int[] {3 + i * 2},
                            this::tanksChanged);
        coldView =
                OwnedFluidPort.owned(
                        this, canonicalTanks, NO_INDICES, new int[] {1}, this::tanksChanged);
        flush.invalidate();
    }

    public boolean configure(int[] requested) {
        if (assembled) return false;
        int[] replacement = APRPhysics.radii(requested);
        if (Arrays.equals(radii, replacement)) return true;
        int capacity = 0;
        for (int radius : replacement)
            capacity = Math.addExact(capacity, APRPhysics.capacity(radius));
        if (particles > capacity / 10D || coolant.getFill() > capacity) return false;
        var cooling =
                APRCoolingPath.coolant(
                        coolant.getTankType() == null
                                ? CursedFluids.oxygenGas()
                                : coolant.getTankType());
        int outputCapacity =
                Math.toIntExact(
                        Math.multiplyExact((long) capacity, cooling.outputBatch())
                                / cooling.inputBatch());
        if (coldCoolant.getFill() > outputCapacity) return false;
        for (int i = 0; i < radii.length; i++)
            if (Arrays.binarySearch(replacement, radii[i]) < 0
                    && (chamberInput(i).getFill() > 0
                            || chamberOutput(i).getFill() > 0
                            || blanketTemperature[i] > 100)) return false;
        var contacts = new LongOpenHashSet();
        for (var entry : requirements.long2ByteEntrySet())
            if (entry.getByteValue() == APRRequirements.SUPPORT) contacts.add(entry.getLongKey());
        var tanks = new FluidTankNTM[replacement.length * 2];
        var temperatures = new double[replacement.length];
        for (int i = 0; i < replacement.length; i++) {
            int previous = Arrays.binarySearch(radii, replacement[i]);
            if (previous >= 0) {
                tanks[i * 2] = chamberInput(previous);
                tanks[i * 2 + 1] = chamberOutput(previous);
                temperatures[i] = blanketTemperature[previous];
            } else {
                tanks[i * 2] = new FluidTankNTM(APRPhysics.capacity(replacement[i]));
                tanks[i * 2 + 1] = new FluidTankNTM(APRPhysics.capacity(replacement[i]));
                tanks[i * 2].bindOwner(this);
                tanks[i * 2 + 1].bindOwner(this);
                temperatures[i] = 20;
            }
        }
        radii = replacement;
        chamberTanks = tanks;
        blanketTemperature = temperatures;
        particleCapacity = capacity / 10;
        chamberInputBatch = new long[radii.length];
        chamberOutputBatch = new long[radii.length];
        chamberEnergy = new double[radii.length];
        coolant.changeTankSize(capacity);
        coldCoolant.changeTankSize(outputCapacity);
        if (coolant.getTankType() == null) {
            coolant.setTankType(CursedFluids.oxygenGas());
            coldCoolant.setTankType(cooling.output());
        }
        cacheCoolant(cooling);
        for (int i = 0; i < radii.length; i++) cacheChamber(i);
        rebuildPorts();
        page = Math.min(page, Math.max(0, radii.length - 1));
        APRRequirements.rebuild(requirements, radii);
        changed(7L);
        notifyFluidLayout(contacts);
        return true;
    }

    private void notifyFluidLayout(LongOpenHashSet contacts) {
        if (!(level instanceof ServerLevel server)) return;
        for (var entry : requirements.long2ByteEntrySet())
            if (entry.getByteValue() == APRRequirements.SUPPORT) contacts.add(entry.getLongKey());
        for (var iterator = contacts.iterator(); iterator.hasNext(); ) {
            var position = worldPosition.offset(BlockPos.of(iterator.nextLong()));
            var chunk = MultiblockCoreBlock.readableChunk(server, position.getX(), position.getZ());
            if (chunk != null
                    && chunk.getBlockEntity(position) instanceof APRFluidIOBlockEntity port)
                port.publishLayout(this);
        }
        Caps.invalidateCaps(server, worldPosition);
        var state = getBlockState();
        ((APRCoreBlock) state.getBlock())
                .footprint(state.getValue(MultiblockCoreBlock.FACING))
                .visit(worldPosition, position -> Caps.invalidateCaps(server, position));
        for (var iterator = contacts.iterator(); iterator.hasNext(); )
            MultiblockCoreBlock.notifyCell(
                    server, worldPosition.offset(BlockPos.of(iterator.nextLong())));
    }

    public void targetControl(double value) {
        if (!Double.isFinite(value) || value < 10 || value > 100)
            throw new IllegalArgumentException("Invalid APR control " + value);
        if (targetControl != value) {
            targetControl = value;
            changed(STATE_MASK);
        }
    }

    public void page(int value) {
        if (value < 0 || value >= radii.length)
            throw new IllegalArgumentException("Invalid APR chamber page " + value);
        if (page != value) {
            page = value;
            changed(STATE_MASK);
        }
    }

    private void changed(long mask) {
        markChanged();
        syncUnitsChanged(-1, mask);
    }

    void tanksChanged() {
        changed(TANK_MASK);
    }

    private void cacheCoolant(APRCoolingPath.Result path) {
        coolantInputBatch = path.inputBatch();
        coolantOutputBatch = path.outputBatch();
        coolantEnergy = path.energy();
    }

    private void cacheChamber(int chamber) {
        var path = APRCoolingPath.chamber(chamberInput(chamber).getTankType());
        chamberInputBatch[chamber] = path == null ? 0 : path.inputBatch();
        chamberOutputBatch[chamber] = path == null ? 0 : path.outputBatch();
        chamberEnergy[chamber] = path == null ? 0 : path.energy();
    }

    private boolean selectCoolant(Fluid selected) {
        var path = APRCoolingPath.coolant(NTMFluidProperties.kindOf(selected));
        if (path == null || coolant.getDeclaredFluid() == selected) return false;
        if (coolant.getFill() > 0 && coolant.getFluid() != selected
                || coldCoolant.getFill() > 0 && coldCoolant.getTankType() != path.output())
            return false;
        int capacity =
                Math.toIntExact(
                        Math.multiplyExact((long) coolant.getMaxFill(), path.outputBatch())
                                / path.inputBatch());
        if (coldCoolant.getFill() > capacity) return false;
        coolant.setTankTypeByIdentifier(selected);
        coldCoolant.setTankType(path.output());
        coldCoolant.changeTankSize(capacity);
        cacheCoolant(path);
        changed(TANK_MASK);
        return true;
    }

    private boolean selectChamber(int chamber, Fluid selected) {
        var path = APRCoolingPath.chamber(NTMFluidProperties.kindOf(selected));
        var input = chamberInput(chamber);
        var output = chamberOutput(chamber);
        if (path == null || input.getDeclaredFluid() == selected) return false;
        if (input.getFill() > 0 && input.getFluid() != selected
                || output.getFill() > 0 && output.getTankType() != path.output()) return false;
        input.setTankTypeByIdentifier(selected);
        output.setTankType(path.output());
        cacheChamber(chamber);
        changed(TANK_MASK);
        return true;
    }

    private void consumeIdentifier(int input, int output, boolean main) {
        var stack = getItem(input);
        if (!(stack.getItem() instanceof FluidIdentifierItem) || !getItem(output).isEmpty()) return;
        Fluid selected =
                stack.getOrDefault(
                                ModDataComponents.FLUID_IDENTIFIER.get(), FluidIdentifierData.EMPTY)
                        .primary();
        if (!(main ? selectCoolant(selected) : selectChamber(page, selected))) return;
        forEachPortCell(cell -> PhysicalGraph.refreshAround((ServerLevel) level, cell));
        setItem(output, stack.copyWithCount(1));
        stack.shrink(1);
        setChanged();
    }

    private void admitParticle() {
        var input = getItem(0);
        var output = getItem(1);
        if (!input.is(CursedItems.PARTICLE_ABSORPTION.get()) || particleCapacity - particles < 1000)
            return;
        if (!output.isEmpty()
                && (!output.is(ModItems.PARTICLE_EMPTY.get())
                        || output.getCount() >= output.getMaxStackSize())) return;
        input.shrink(1);
        setItem(1, new ItemStack(ModItems.PARTICLE_EMPTY.get(), output.getCount() + 1));
        particles += 1000;
        changed(STATE_MASK);
    }

    public int exportParticles(Player player) {
        if (!getItem(0).isEmpty()) return 0;
        for (double temperature : blanketTemperature) if (temperature > 100) return 0;
        int count = 0;
        for (int slot = 0; slot < 36 && particles >= 1000; slot++) {
            var stack = player.getInventory().getItem(slot);
            while (stack.is(ModItems.PARTICLE_EMPTY.get())
                    && !stack.isEmpty()
                    && particles >= 1000) {
                stack.shrink(1);
                particles -= 1000;
                count++;
                if (stack.isEmpty()) player.getInventory().setItem(slot, ItemStack.EMPTY);
                player.getInventory()
                        .placeItemBackInInventory(
                                new ItemStack(CursedItems.PARTICLE_ABSORPTION.get()),
                                Prediction.SERVER_ONLY);
            }
        }
        if (count > 0) {
            changed(STATE_MASK);
            player.getInventory().setChanged();
            player.containerMenu.broadcastChanges();
        }
        return count;
    }

    @Override
    public void tickClient() {
        APRClientGraphs.tick(this);
        APRClientEffects.tick(this);
    }

    @Override
    public void setRemoved() {
        if (level != null && level.isClientSide()) APRClientEffects.stop(this);
        super.setRemoved();
    }

    @Override
    public void tickServer() {
        admitParticle();
        consumeIdentifier(2, 3, true);
        if (assembled && structureReadable) {
            consumeIdentifier(4, 5, false);
            process();
        } else if (!assembled) coolDisassembled();
        flush.provide((ServerLevel) level, this);
        networkPackNTTracking();
    }

    private void coolDisassembled() {
        boolean cooled = false;
        double highest = 20;
        for (int i = 0; i < radii.length; i++) {
            double before = blanketTemperature[i];
            blanketTemperature[i] = APRPhysics.blanketAfterTick(before);
            cooled |= before != blanketTemperature[i];
            highest = Math.max(highest, blanketTemperature[i]);
        }
        double before = hullTemperature;
        hullTemperature = APRPhysics.hullAfterBlankets(hullTemperature, highest);
        if (cooled || before != hullTemperature || rotation != 0) {
            rotation = 0;
            changed(STATE_MASK);
        }
    }

    private void process() {
        double previousControl = control,
                previousHull = hullTemperature,
                previousRotation = rotation;
        int previousDamage = damage;
        control = APRPhysics.controlAfterTick(control, targetControl);
        double highest = 0;
        for (double temperature : blanketTemperature) highest = Math.max(highest, temperature);
        hullTemperature = APRPhysics.hullAfterBlankets(hullTemperature, highest);
        int demand =
                (int)
                        (APRPhysics.availableParticleFraction(
                                        coolant.getFill(), particles, particleCapacity)
                                / 20D
                                * (control / 100));
        long cycles =
                Math.min(
                        demand / coolantInputBatch,
                        (coldCoolant.getMaxFill() - coldCoolant.getFill()) / coolantOutputBatch);
        if (cycles > 0) {
            int consumed = Math.toIntExact(cycles * coolantInputBatch),
                    produced = Math.toIntExact(cycles * coolantOutputBatch);
            coolant.setFill(coolant.getFill() - consumed);
            coldCoolant.setFill(coldCoolant.getFill() + produced);
            hullTemperature =
                    APRPhysics.hullAfterCoolant(hullTemperature, consumed, coolant.getMaxFill());
            double energy = APRPhysics.energyFor(coolantEnergy, consumed);
            if (energy > 0) {
                rotation = APRPhysics.rotationAfterEnergy(rotation, particleCapacity, energy);
                for (int i = 0; i < radii.length; i++)
                    blanketTemperature[i] =
                            APRPhysics.blanketAfterEnergy(blanketTemperature[i], energy);
            }
            changed(TANK_MASK);
        }
        rotation = APRPhysics.rotationAfterTick(rotation, particleCapacity);
        boolean damaging = rotation > 110, blanketsChanged = false;
        double highestAfter = 0;
        for (int i = 0; i < radii.length; i++) {
            double previous = blanketTemperature[i];
            var input = chamberInput(i);
            var output = chamberOutput(i);
            long in = chamberInputBatch[i], out = chamberOutputBatch[i];
            long batches =
                    in == 0
                            ? 0
                            : Math.min(
                                    APRPhysics.availableParticleFraction(
                                                    input.getFill(), particles, particleCapacity)
                                            / in,
                                    (output.getMaxFill() - output.getFill()) / out);
            if (batches > 0) {
                int consumed = Math.toIntExact(batches * in),
                        produced = Math.toIntExact(batches * out);
                input.setFill(input.getFill() - consumed);
                output.setFill(output.getFill() + produced);
                double energy = APRPhysics.energyFor(chamberEnergy[i], consumed);
                if (energy > 0) {
                    rotation = APRPhysics.rotationAfterEnergy(rotation, particleCapacity, energy);
                    blanketTemperature[i] =
                            APRPhysics.blanketAfterEnergy(blanketTemperature[i], energy);
                }
                changed(TANK_MASK);
            }
            blanketTemperature[i] = APRPhysics.blanketAfterTick(blanketTemperature[i]);
            highestAfter = Math.max(highestAfter, blanketTemperature[i]);
            damaging |= blanketTemperature[i] > 8192;
            blanketsChanged |= previous != blanketTemperature[i];
        }
        if (damaging) {
            if (++damage > APRPhysics.MAX_DAMAGE) {
                damage = APRPhysics.MAX_DAMAGE;
                for (int i = 0; i < radii.length && assembled; i++)
                    if (blanketTemperature[i] > 8192) {
                        double angle = Math.toRadians(level.getRandom().nextDouble() * 360);
                        level.explode(
                                null,
                                worldPosition.getX() + .5 - Math.sin(angle) * radii[i],
                                worldPosition.getY() + .5,
                                worldPosition.getZ() + .5 - Math.cos(angle) * radii[i],
                                8,
                                true,
                                Level.ExplosionInteraction.BLOCK);
                    }
                if (rotation > 110) disassemble(worldPosition);
            }
        } else if (highestAfter < 500) damage = Math.max(damage - 1, 0);
        if (hullTemperature > 1538) disassemble(worldPosition);
        if (previousControl != control
                || previousHull != hullTemperature
                || previousRotation != rotation
                || previousDamage != damage
                || blanketsChanged) changed(STATE_MASK);
    }

    public void disassemble(BlockPos broken) {
        if (!assembled || !(level instanceof ServerLevel server)) return;
        assembled = false;
        rotation = 0;
        APRAssembly.detach(this);
        changed(STATE_MASK);
        byte role =
                requirements.get(
                        BlockPos.asLong(
                                broken.getX() - worldPosition.getX(),
                                broken.getY() - worldPosition.getY(),
                                broken.getZ() - worldPosition.getZ()));
        boolean destructive =
                role == APRRequirements.SUPPORT
                        || role == APRRequirements.HULL_ASSEMBLED
                        || damage > 0
                        || hullTemperature > 1538;
        if (!destructive || particles <= 0) return;
        if (hullTemperature > 1538)
            for (var entry : requirements.long2ByteEntrySet())
                if (entry.getByteValue() == APRRequirements.SUPPORT
                        || entry.getByteValue() == APRRequirements.HULL_ASSEMBLED) {
                    var cell = worldPosition.offset(BlockPos.of(entry.getLongKey()));
                    var present = ChunkUtil.blockStateIfLoaded(server, cell);
                    if (present == null) continue;
                    boolean component =
                            present.getBlock() instanceof APRComponentBlock
                                    && (present.getValue(APRComponentBlock.TYPE)
                                                    == APRComponentBlock.Type.SUPPORT
                                            || present.getValue(APRComponentBlock.TYPE)
                                                    == APRComponentBlock.Type.HULL_ASSEMBLED);
                    if (!component
                            && !(entry.getByteValue() == APRRequirements.SUPPORT
                                    && present.getBlock() instanceof APRFluidIOBlock)) continue;
                    if (!server.getRandom().nextBoolean()) continue;
                    if (server.setBlock(
                            cell,
                            APRComponentContent.state(APRComponentBlock.Type.HULL),
                            Block.UPDATE_ALL))
                        Containers.dropItemStack(
                                server,
                                cell.getX() + .5,
                                cell.getY() + .5,
                                cell.getZ() + .5,
                                new ItemStack(CursedItems.BLANKET_MYSTICITE.get()));
                }
        double radius = 22 + (particles - 30000) / 600D / 5;
        server.playSound(null, broken, ModSounds.RBMK_EXPLOSION.get(), SoundSource.BLOCKS, 100, 1);
        EndothermicExplosion.detonate(
                server, broken.getX() + .5, broken.getY(), broken.getZ() + .5, radius);
        APRFailure.trigger(server, broken);
        particles = 0;
        changed(STATE_MASK);
    }

    public boolean assemble() {
        if (assembled) return true;
        if (radii.length == 0 || !APRAssembly.validateAndBind(this)) return false;
        assembled = true;
        page = 0;
        APRAssembly.attach(this);
        changed(STATE_MASK);
        return true;
    }

    @Override
    public void onGraphLoad(ServerLevel server) {
        if (assembled) APRAssembly.attach(this);
    }

    @Override
    public void onGraphDetach(ServerLevel server) {
        APRAssembly.detach(this);
    }

    @Override
    public void preRemoveSideEffects(BlockPos position, BlockState state) {
        disassemble(position);
        retireViews();
        super.preRemoveSideEffects(position, state);
    }

    private void retireViews() {
        if (!(level instanceof ServerLevel server)) return;
        for (var view : chamberViews) view.retire();
        coldView.retire();
        forEachPortCell(cell -> MultiblockCoreBlock.notifyCell(server, cell));
    }

    private void forEachPortCell(Consumer<BlockPos> visitor) {
        for (var entry : requirements.long2ByteEntrySet())
            if (entry.getByteValue() == APRRequirements.SUPPORT)
                visitor.accept(worldPosition.offset(BlockPos.of(entry.getLongKey())));
    }

    @Override
    public OwnedFluidPort ownedFluidAccess(BlockPos cell, @Nullable Direction side) {
        return coldView;
    }

    @Override
    public void declareFlush(FlushLanes lanes) {
        lanes.add(
                coldView,
                coldCoolant,
                (server, position, out) -> out.contact(position.above(2), Direction.DOWN));
    }

    @Override
    public int tankCount() {
        return canonicalTanks.length;
    }

    @Override
    public FluidTankNTM tank(int index) {
        return canonicalTanks[index];
    }

    @Override
    public FluidTankNTM[] getSendingTanks() {
        return sending;
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return SLOTS;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot >= 0 && slot < 6 && slot % 2 == 0 && Platform.canFitInsideContainerItems(stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return slot % 2 == 1;
    }

    @Override
    protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        out.putIntArray("radii", radii);
        out.putBoolean("assembled", assembled);
        out.putDouble("particles", particles);
        out.putDouble("hull", hullTemperature);
        out.putDouble("rotation", rotation);
        out.putDouble("control", control);
        out.putDouble("target_control", targetControl);
        out.putInt("damage", damage);
        out.putInt("page", page);
        coolant.serialize(out.child("coolant"));
        coldCoolant.serialize(out.child("cold_coolant"));
        for (int i = 0; i < radii.length; i++) {
            var child = out.child("chamber" + i);
            chamberInput(i).serialize(child.child("input"));
            chamberOutput(i).serialize(child.child("output"));
            child.putDouble("temperature", blanketTemperature[i]);
        }
    }

    @Override
    protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        radii = APRPhysics.radii(in.getIntArray("radii").orElseGet(() -> new int[0]));
        int capacity = 0;
        chamberTanks = new FluidTankNTM[radii.length * 2];
        blanketTemperature = new double[radii.length];
        chamberInputBatch = new long[radii.length];
        chamberOutputBatch = new long[radii.length];
        chamberEnergy = new double[radii.length];
        for (int i = 0; i < radii.length; i++) {
            int size = APRPhysics.capacity(radii[i]);
            capacity = Math.addExact(capacity, size);
            var input = new FluidTankNTM(size);
            var output = new FluidTankNTM(size);
            chamberTanks[i * 2] = input;
            chamberTanks[i * 2 + 1] = output;
            blanketTemperature[i] = 20;
            var saved = in.child("chamber" + i);
            if (saved.isPresent()) {
                var child = saved.get();
                child.child("input").ifPresent(input::deserialize);
                child.child("output").ifPresent(output::deserialize);
                blanketTemperature[i] = child.getDoubleOr("temperature", 20);
            }
            if (input.getMaxFill() != size
                    || output.getMaxFill() != size
                    || !Double.isFinite(blanketTemperature[i])
                    || blanketTemperature[i] < 20)
                throw new IllegalArgumentException("Invalid saved APR chamber " + i);
            input.bindOwner(this);
            output.bindOwner(this);
            cacheChamber(i);
        }
        particleCapacity = capacity / 10;
        coolant.changeTankSize(capacity);
        in.child("coolant").ifPresent(coolant::deserialize);
        in.child("cold_coolant").ifPresent(coldCoolant::deserialize);
        var path = APRCoolingPath.coolant(coolant.getTankType());
        if (capacity > 0
                && (path == null
                        || coolant.getMaxFill() != capacity
                        || coldCoolant.getTankType() != path.output()
                        || coldCoolant.getMaxFill()
                                != Math.toIntExact(
                                        Math.multiplyExact((long) capacity, path.outputBatch())
                                                / path.inputBatch())))
            throw new IllegalArgumentException("Invalid saved APR main coolant");
        if (path != null) cacheCoolant(path);
        particles = in.getDoubleOr("particles", 0);
        hullTemperature = in.getDoubleOr("hull", 20);
        rotation = in.getDoubleOr("rotation", 0);
        control = in.getDoubleOr("control", 10);
        targetControl = in.getDoubleOr("target_control", 10);
        damage = in.getIntOr("damage", 0);
        page = in.getIntOr("page", 0);
        if (!Double.isFinite(particles)
                || particles < 0
                || particles > particleCapacity
                || !Double.isFinite(hullTemperature)
                || hullTemperature < 20
                || !Double.isFinite(rotation)
                || rotation < 0
                || !Double.isFinite(control)
                || control < 10
                || control > 100
                || !Double.isFinite(targetControl)
                || targetControl < 10
                || targetControl > 100
                || damage < 0
                || damage > APRPhysics.MAX_DAMAGE
                || page < 0
                || page >= Math.max(1, radii.length))
            throw new IllegalArgumentException("Invalid saved APR reactor state");
        queuedControl = control;
        previousControl = control;
        assembled = in.getBooleanOr("assembled", false);
        if (assembled && radii.length == 0)
            throw new IllegalArgumentException("Assembled APR has no chambers");
        APRRequirements.rebuild(requirements, radii);
        rebuildPorts();
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.apr");
    }

    @Override
    public Component getDisplayName() {
        return getName();
    }

    @Override
    protected boolean syncName() {
        return true;
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return assembled
                ? new APRMainMenu(id, inventory, this)
                : new APRConfigurationMenu(id, inventory, this);
    }

    @Override
    public long syncUnitMask() {
        return super.syncUnitMask() | 7L;
    }

    @Override
    public void writeSyncUnit(int unit, ByteBuf out) {
        switch (unit) {
            case 1 -> {
                out.writeBoolean(assembled);
                out.writeDouble(particles);
                out.writeDouble(hullTemperature);
                out.writeDouble(rotation);
                out.writeDouble(control);
                out.writeDouble(targetControl);
                out.writeInt(damage);
                out.writeInt(page);
                for (double value : blanketTemperature) out.writeDouble(value);
            }
            case 2 -> {
                coolant.packetSerialize(out);
                coldCoolant.packetSerialize(out);
                for (var tank : chamberTanks) tank.packetSerialize(out);
            }
            case 0 -> {
                out.writeByte(radii.length);
                for (int radius : radii) out.writeByte(radius);
            }
            default -> super.writeSyncUnit(unit, out);
        }
    }

    @Override
    public void readSyncUnit(int unit, ByteBuf in) {
        switch (unit) {
            case 1 -> {
                assembled = in.readBoolean();
                particles = in.readDouble();
                hullTemperature = in.readDouble();
                rotation = in.readDouble();
                queuedControl = in.readDouble();
                targetControl = in.readDouble();
                damage = in.readInt();
                page = in.readInt();
                for (int i = 0; i < radii.length; i++) blanketTemperature[i] = in.readDouble();
            }
            case 2 -> {
                coolant.packetDeserialize(in);
                coldCoolant.packetDeserialize(in);
                for (var tank : chamberTanks) tank.packetDeserialize(in);
            }
            case 0 -> {
                int count = in.readUnsignedByte();
                if (count > 7) throw new IllegalArgumentException("Too many APR chambers");
                int[] values = new int[count];
                for (int i = 0; i < count; i++) values[i] = in.readUnsignedByte();
                radii = APRPhysics.radii(values);
                chamberTanks = new FluidTankNTM[count * 2];
                blanketTemperature = new double[count];
                particleCapacity = 0;
                if (graphs.length != count * 16) graphs = new double[count * 16];
                for (int i = 0; i < count; i++) {
                    int capacity = APRPhysics.capacity(radii[i]);
                    particleCapacity += capacity / 10;
                    chamberTanks[i * 2] = new FluidTankNTM(capacity);
                    chamberTanks[i * 2 + 1] = new FluidTankNTM(capacity);
                }
                APRRequirements.rebuild(requirements, radii);
            }
            default -> super.readSyncUnit(unit, in);
        }
    }
}
