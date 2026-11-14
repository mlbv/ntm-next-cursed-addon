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

package com.leafia.blockentity.machine;

import com.hbm.blockentity.MachineBlockEntity;
import com.hbm.packet.SyncUnitSchema;
import com.hbm.platform.BlockLookupCache;
import com.hbm.platform.Caps;
import com.hbm.util.ChunkUtil;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.blocks.machine.RegexFilterBlock;
import com.leafia.inventory.container.RegexFilterMenu;
import com.leafia.items.machine.RegexFilterCreativeTabs;
import com.leafia.packet.RegexFilterActionPayload;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jspecify.annotations.Nullable;

public final class RegexFilterBlockEntity extends MachineBlockEntity
        implements MenuProvider, SyncUnitSchema {
    public enum Refusal {
        NONE,
        INVALID,
        DUPLICATE,
        STALE,
        WORK_LIMIT
    }

    private static final int[] SLOTS = {0}, NO_SLOTS = {};
    private static final Codec<RegexFilterRule> RULE =
            RecordCodecBuilder.create(
                    instance ->
                            instance.group(
                                            Codec.STRING
                                                    .xmap(
                                                            RegexFilterRule.Mode::valueOf,
                                                            RegexFilterRule.Mode::name)
                                                    .fieldOf("mode")
                                                    .forGetter(RegexFilterRule::mode),
                                            Codec.STRING
                                                    .fieldOf("expression")
                                                    .forGetter(RegexFilterRule::expression),
                                            Codec.BOOL
                                                    .fieldOf("blacklist")
                                                    .forGetter(RegexFilterRule::blacklist))
                                    .apply(instance, RegexFilterRule::new));
    private List<RegexFilterRule> rules = List.of();
    private int revision;
    private Refusal evaluationRefusal = Refusal.NONE;
    private Direction outputFacing;
    private BlockPos outputPosition;
    private BlockLookupCache<ResourceHandler<ItemResource>> sourceCache, outputCache;

    public RegexFilterBlockEntity(BlockPos position, BlockState state) {
        super(CursedBlockEntities.REGEX_FILTER.get(), position, state, 1);
    }

    public List<RegexFilterRule> rules() {
        return rules;
    }

    public int revision() {
        return revision;
    }

    public Refusal evaluationRefusal() {
        return evaluationRefusal;
    }

    public void refreshOutput() {
        if (!(level instanceof ServerLevel server)) return;
        var facing = getBlockState().getValue(RegexFilterBlock.FACING);
        if (facing == outputFacing) return;
        outputFacing = facing;
        outputPosition = worldPosition.relative(facing);
        sourceCache = Caps.createItemStoreCache(server, worldPosition, facing.getOpposite());
        outputCache = Caps.createItemStoreCache(server, outputPosition, facing.getOpposite());
    }

    @Override
    public void onGraphLoad(ServerLevel server) {
        super.onGraphLoad(server);
        refreshOutput();
    }

    public void tickServer() {
        if (isRemoved() || ChunkUtil.blockEntityIfLoaded(level, worldPosition) != this) return;
        if (!getItem(0).isEmpty()) {
            refreshOutput();
            if (ChunkUtil.chunkIfLoaded(level, outputPosition) != null) {
                var source = sourceCache.find();
                var destination = outputCache.find();
                if (source != null && destination != null)
                    Caps.move(source, destination, getItem(0).copy(), getItem(0).getCount());
            }
        }
        networkPackNTTracking();
    }

    private boolean intake(@Nullable Direction side) {
        return side == null
                || side == getBlockState().getValue(RegexFilterBlock.FACING).getOpposite();
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return intake(side) ? SLOTS : NO_SLOTS;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        return !isRemoved() && intake(side) && canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return !isRemoved() && slot == 0 && intake(side);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (slot != 0 || stack.isEmpty()) return false;
        boolean tags = false, tabs = false;
        for (var rule : rules) {
            tags |= rule.mode() == RegexFilterRule.Mode.ORE_DICT;
            tabs |= rule.mode() == RegexFilterRule.Mode.CREATIVE_TAB;
        }
        var evaluation =
                RegexFilterRule.evaluate(
                        rules,
                        BuiltInRegistries.ITEM.getKey(stack.getItem()).toString(),
                        tags
                                ? stack.typeHolder()
                                        .tags()
                                        .map(tag -> tag.location().toString())
                                        .sorted()
                                        .toList()
                                : List.of(),
                        tabs ? RegexFilterCreativeTabs.tabs(level, stack.getItem()) : List.of());
        var refusal = evaluation.exhausted() ? Refusal.WORK_LIMIT : Refusal.NONE;
        if (refusal != evaluationRefusal && !level.isClientSide()) {
            evaluationRefusal = refusal;
            syncUnitsChanged(-1, 2L);
            syncToTracking();
        }
        return evaluation.accepted();
    }

    public Refusal edit(
            int expectedRevision,
            RegexFilterActionPayload.Action action,
            int index,
            RegexFilterRule.Mode mode,
            String expression) {
        if (expectedRevision != revision
                || action == RegexFilterActionPayload.Action.ADD && index != -1)
            return Refusal.STALE;
        if (action != RegexFilterActionPayload.Action.ADD && (index < 0 || index >= rules.size()))
            return Refusal.STALE;
        var next = new ArrayList<>(rules);
        if (action == RegexFilterActionPayload.Action.DELETE) next.remove(index);
        else if (action == RegexFilterActionPayload.Action.TOGGLE)
            next.set(index, next.get(index).toggled());
        else {
            RegexFilterRule candidate;
            try {
                candidate =
                        new RegexFilterRule(
                                mode,
                                expression,
                                action == RegexFilterActionPayload.Action.UPDATE
                                        && next.get(index).blacklist());
            } catch (RegexFilterSyntax.Refused refusal) {
                return Refusal.WORK_LIMIT;
            } catch (IllegalArgumentException refusal) {
                return Refusal.INVALID;
            }
            for (int slot = 0; slot < next.size(); slot++)
                if (slot != index && next.get(slot).sameIdentity(candidate))
                    return Refusal.DUPLICATE;
            if (action == RegexFilterActionPayload.Action.ADD) next.add(candidate);
            else next.set(index, candidate);
        }
        rules = List.copyOf(next);
        revision++;
        markChanged();
        syncUnitsChanged(-1, 1L);
        syncToTracking();
        return Refusal.NONE;
    }

    @Override
    public Component getDisplayName() {
        return getName();
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new RegexFilterMenu(id, inventory, this);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("rules", RULE.listOf(), rules);
        output.putInt("revision", revision);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        rules = input.read("rules", RULE.listOf()).orElse(List.of());
        revision = input.getIntOr("revision", 0);
    }

    @Override
    public long syncUnitMask() {
        return super.syncUnitMask() | 3L;
    }

    @Override
    public void writeSyncUnit(int unit, ByteBuf output) {
        if (unit == 0) {
            output.writeInt(revision);
            output.writeInt(rules.size());
            for (var rule : rules) {
                output.writeByte(rule.mode().ordinal());
                output.writeBoolean(rule.blacklist());
                ByteBufCodecs.STRING_UTF8.encode(output, rule.expression());
            }
        } else if (unit == 1) output.writeByte(evaluationRefusal.ordinal());
        else super.writeSyncUnit(unit, output);
    }

    @Override
    public void readSyncUnit(int unit, ByteBuf input) {
        if (unit == 0) {
            revision = input.readInt();
            int count = input.readInt();
            if (count < 0 || count > input.readableBytes() / 3)
                throw new IllegalArgumentException("Invalid regex rule count");
            var result = new ArrayList<RegexFilterRule>(count);
            for (int index = 0; index < count; index++) {
                int mode = input.readUnsignedByte();
                if (mode >= RegexFilterRule.Mode.values().length)
                    throw new IllegalArgumentException("Invalid regex rule mode");
                boolean blacklist = input.readBoolean();
                result.add(
                        new RegexFilterRule(
                                RegexFilterRule.Mode.values()[mode],
                                ByteBufCodecs.STRING_UTF8.decode(input),
                                blacklist));
            }
            rules = List.copyOf(result);
        } else if (unit == 1) {
            int status = input.readUnsignedByte();
            if (status >= Refusal.values().length)
                throw new IllegalArgumentException("Invalid regex refusal");
            evaluationRefusal = Refusal.values()[status];
        } else super.readSyncUnit(unit, input);
    }
}
