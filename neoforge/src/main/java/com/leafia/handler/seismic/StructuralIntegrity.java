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

package com.leafia.handler.seismic;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.ChungusBlock;
import com.hbm.blocks.machine.CokerBlock;
import com.hbm.blocks.machine.ElectrolyserBlock;
import com.hbm.blocks.machine.ExcavatorBlock;
import com.hbm.blocks.machine.FrackingTowerBlock;
import com.hbm.blocks.machine.ICFMachineBlock;
import com.hbm.blocks.machine.MiningLaserBlock;
import com.hbm.blocks.machine.OilWellBlock;
import com.hbm.blocks.machine.rbmk.RBMKBlock;
import com.hbm.blocks.multiblock.MultiblockCellBlock;
import com.hbm.blocks.multiblock.MultiblockCoreBlock;
import com.hbm.blocks.multiblock.MultiblockSurface;
import com.hbm.util.ChunkUtil;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public final class StructuralIntegrity {
    private static final int MAX_DEPTH = 50;
    private static final Direction[] SOURCE_HORIZONTAL = {
        Direction.SOUTH, Direction.WEST, Direction.NORTH, Direction.EAST
    };
    private static final TagKey<Block> IRON = tag("pwr/metal_wreck_sources"),
            ROCK = tag("corium_rock"),
            WOOD = tag("structural_wood");
    private static final Engine SERVER = new Engine(), LOCAL = new Engine();
    private static int calculations;

    private StructuralIntegrity() {}

    private static TagKey<Block> tag(String name) {
        return TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("leafia", name));
    }

    public record Simulation(double maxRatio, double maxMass, double maxGlue) {}

    public static void beginTick(MinecraftServer server) {
        calculations = 0;
        for (ServerLevel level : server.getAllLevels())
            ((com.leafia.extprop.CursedLevelState) (level)).leafia$seismicChecked().clear();
    }

    public static void handleBlock(ServerLevel level, BlockPos pos) {
        SERVER.run(level, pos, false, null);
    }

    public static @Nullable Simulation simulate(
            Level level, BlockPos pos, @Nullable BlockState forcedState) {
        return (level.isClientSide() ? LOCAL : SERVER).run(level, pos, true, forcedState);
    }

    public static boolean needsSupport(BlockState state) {
        return state.getBlock() instanceof MultiblockCoreBlock
                || state.getBlock() instanceof MultiblockCellBlock
                || state.isSolid()
                || state.is(IRON)
                || state.is(ROCK)
                || state.is(WOOD)
                || state.is(BlockTags.LEAVES)
                || state.is(Blocks.COBWEB)
                || state.is(Blocks.CAKE)
                || state.getBlock() instanceof IronBarsBlock;
    }

    private static int machineGlue(Block block) {
        if (block instanceof ElectrolyserBlock
                || block instanceof ICFMachineBlock
                || block instanceof OilWellBlock
                || block instanceof MiningLaserBlock
                || block instanceof ChungusBlock) return 22;
        if (block instanceof RBMKBlock) return 20;
        if (block instanceof FrackingTowerBlock) return 62;
        if (block instanceof CokerBlock) return 32;
        if (block instanceof ExcavatorBlock) return 42;
        return 0;
    }

    public static int glue(BlockState state) {
        var block = state.getBlock();
        if (block instanceof MultiblockCoreBlock) return machineGlue(block);
        if (block instanceof MultiblockCellBlock || state.is(ModBlocks.DFC_CORE.get())) return 0;
        if (state.is(ROCK)) return 25;
        int glue = state.is(IRON) || state.is(BlockTags.ANVIL) ? 40 : state.is(WOOD) ? 6 : 12;
        if (state.is(ModBlocks.CONCRETE_REBAR.get())) glue *= 8;
        if (state.is(ModBlocks.STEEL_SCAFFOLD.get())) glue *= 4;
        return glue;
    }

    public static int mass(BlockState state) {
        var block = state.getBlock();
        if (block instanceof RBMKBlock) return 1;
        if (block instanceof MultiblockCoreBlock || block instanceof MultiblockCellBlock) return 10;
        if (state.is(ModBlocks.DFC_CORE.get())) return 0;
        if (state.is(ROCK))
            return 1 + Math.min((int) Math.pow(block.getExplosionResistance(), .45) / 2, 15);
        int mass = state.is(IRON) || state.is(BlockTags.ANVIL) ? 5 : 1;
        if (!Block.isShapeFullBlock(state.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)))
            mass /= 3;
        return Math.max(mass, 1);
    }

    private static BlockState identity(Level level, BlockPos pos, BlockState state) {
        if (!MultiblockSurface.isFoldedCell(state)) return state;
        var core = MultiblockSurface.coreOfAny(level, pos, state);
        if (core == null) return state;
        var owner = ChunkUtil.blockStateIfLoaded(level, core);
        return owner == null ? state : owner;
    }

    private static int placedGlue(Level level, BlockPos pos, BlockState state) {
        if (state.getBlock() instanceof MultiblockCoreBlock core && !core.isCellState(state))
            return 0;
        return glue(identity(level, pos, state));
    }

    private static void collapse(ServerLevel level, BlockPos pos) {
        var state = ChunkUtil.blockStateIfLoaded(level, pos);
        if (state == null || state.isAir()) return;
        if (Block.isShapeFullBlock(state.getShape(level, pos))
                && needsSupport(state)
                && !state.canBeReplaced()
                && state.getRenderShape() == RenderShape.MODEL) {
            var falling = FallingBlockEntity.fall(level, pos, state);
            falling.time = 1;
        } else level.destroyBlock(pos, true);
    }

    private static final class Frame {
        int mass, glue, count;
        boolean terminate, propagate;
        final BlockPos.MutableBlockPos scratch = new BlockPos.MutableBlockPos();
        final LongOpenHashSet added = new LongOpenHashSet();
    }

    private static final class Engine {
        final Frame[] frames = new Frame[MAX_DEPTH + 2];
        final LongOpenHashSet ignored = new LongOpenHashSet(), supported = new LongOpenHashSet();
        Level level;
        BlockPos origin;
        @Nullable BlockState forced;
        boolean simulation;
        double maxRatio, maxMass, maxGlue;

        Frame frame(int depth, int mass) {
            var frame = frames[depth];
            if (frame == null) frames[depth] = frame = new Frame();
            frame.mass = mass;
            frame.glue = 0;
            frame.count = depth;
            frame.terminate = false;
            frame.propagate = false;
            frame.added.clear();
            return frame;
        }

        @Nullable BlockState state(BlockPos pos) {
            return forced != null && pos.equals(origin)
                    ? forced
                    : ChunkUtil.blockStateIfLoaded(level, pos);
        }

        @Nullable Simulation run(
                Level level, BlockPos pos, boolean simulate, @Nullable BlockState forced) {
            if (level.dimension() == Level.NETHER || level.dimension() == Level.END) return null;
            var blocked =
                    level.isClientSide()
                            ? null
                            : ((com.leafia.extprop.CursedLevelState) (((ServerLevel) level)))
                                    .leafia$seismicChecked();
            if (!simulate && calculations > 200) return null;
            var actual = ChunkUtil.blockStateIfLoaded(level, pos);
            if (actual == null) return null;
            if (!needsSupport(forced == null ? actual : forced)) return null;
            if (blocked != null && blocked.contains(pos.asLong())) return null;
            if (!simulate) {
                blocked.add(pos.asLong());
                calculations++;
            }
            this.level = level;
            this.origin = pos.immutable();
            this.forced = forced;
            this.simulation = simulate;
            ignored.clear();
            supported.clear();
            maxRatio = 0;
            maxMass = 0;
            maxGlue = 0;
            var root = frame(0, 0);
            try {
                calculate(root, pos);
            } finally {
                this.level = null;
            }
            if (root.terminate) return null;
            if (!simulate) return null;
            if (maxRatio <= 0)
                maxRatio = maxGlue == 0 ? (maxMass <= 0 ? 0 : 1) : Math.min(maxMass / maxGlue, .99);
            return new Simulation(maxRatio, maxMass, maxGlue);
        }

        void calculate(Frame frame, BlockPos pos) {
            var mutable = frame.scratch;
            int x = pos.getX(), y = pos.getY(), z = pos.getZ(), maxY = 0, minY = 0;
            mutable.set(x, y, z);
            var initial = state(pos);
            if (initial == null) {
                frame.terminate = true;
                return;
            }
            frame.mass += mass(identity(level, pos, initial));
            frame.added.add(pos.asLong());
            int extraMass = 0;
            while (true) {
                mutable.move(Direction.UP);
                if (!level.isInsideBuildHeight(mutable)) break;
                long packed = mutable.asLong();
                if (ignored.contains(packed)) break;
                var state = state(mutable);
                if (state == null) {
                    frame.terminate = true;
                    return;
                }
                if (!needsSupport(state)) break;
                frame.added.add(packed);
                maxY++;
                extraMass +=
                        Math.max(
                                mass(identity(level, mutable, state))
                                        - placedGlue(level, mutable, state),
                                0);
            }
            mutable.setY(y);
            while (true) {
                mutable.move(Direction.DOWN);
                if (!level.isInsideBuildHeight(mutable)) {
                    ignored.addAll(frame.added);
                    frame.glue = Integer.MAX_VALUE;
                    return;
                }
                long packed = mutable.asLong();
                if (ignored.contains(packed)) break;
                var state = state(mutable);
                if (state == null) {
                    frame.terminate = true;
                    return;
                }
                if (!needsSupport(state)) break;
                frame.added.add(packed);
                minY--;
                extraMass +=
                        Math.max(
                                mass(identity(level, mutable, state))
                                        - placedGlue(level, mutable, state),
                                0);
            }
            ignored.addAll(frame.added);
            frame.mass += extraMass;
            if (frame.count > MAX_DEPTH) return;
            int mass = frame.mass, glue = frame.glue;
            outer:
            for (int dy = minY; dy <= maxY; dy++)
                for (var face : SOURCE_HORIZONTAL) {
                    mutable.set(x + face.getStepX(), y + dy, z + face.getStepZ());
                    var state = state(mutable);
                    if (state == null) {
                        frame.terminate = true;
                        return;
                    }
                    if (!needsSupport(state)) continue;
                    int addition = placedGlue(level, mutable, state);
                    long packed = mutable.asLong();
                    if (!ignored.contains(packed)) {
                        frame.mass = mass;
                        frame.glue = glue;
                        var child = frame(frame.count + 1, frame.mass);
                        calculate(child, mutable);
                        if (child.terminate) {
                            frame.terminate = true;
                            return;
                        }
                        if (child.mass <= child.glue) supported.addAll(child.added);
                        if (child.propagate) frame.mass = Math.max(frame.mass, child.mass);
                    }
                    if (supported.contains(packed)) {
                        frame.glue += addition;
                        supported.addAll(frame.added);
                        if (frame.glue >= frame.mass) break outer;
                    }
                }
            if (frame.count == 0 && frame.mass > frame.glue) {
                if (simulation) maxRatio = 1;
                else collapse((ServerLevel) level, pos.below(-minY));
            }
            if (frame.count > 0) frame.propagate = true;
            if (simulation) {
                maxMass = Math.max(maxMass, frame.mass);
                maxGlue = Math.max(maxGlue, frame.glue);
            }
        }
    }
}
