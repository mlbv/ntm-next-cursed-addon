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

package com.leafia.mixin.hbm;

import com.hbm.blockentity.machine.storage.CrateBlockEntity;
import com.hbm.blockentity.security.LockableBlockEntity;
import com.leafia.blockentity.machine.storage.CrateLabels;
import com.leafia.items.CursedDataComponents;
import io.netty.buffer.ByteBuf;
import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = CrateBlockEntity.class, remap = false)
abstract class MixinBlockEntityCrate extends LockableBlockEntity implements CrateLabels {
    @Unique private static final int LEAFIA_LABEL_UNIT = 10;
    @Unique private static final long LEAFIA_LABEL_MASK = 1L << LEAFIA_LABEL_UNIT;
    @Unique private final String[] leafia$labels = {"", "", "", "", "", "", ""};
    @Unique private ItemStack leafia$icon = ItemStack.EMPTY;

    protected MixinBlockEntityCrate(
            BlockEntityType<?> type, BlockPos position, BlockState state, int slots) {
        super(type, position, state, slots);
    }

    @Unique
    private boolean leafia$supported() {
        return CrateLabels.supported((CrateBlockEntity) (Object) this);
    }

    @Override
    public String label(int index) {
        return leafia$labels[index];
    }

    @Override
    public ItemStack labelIcon() {
        return leafia$icon;
    }

    @Override
    public void label(int index, String text) {
        if (!leafia$supported() || !CrateLabels.validLabel(index, text))
            throw new IllegalArgumentException("Invalid crate label");
        if (leafia$labels[index].equals(text)) return;
        leafia$labels[index] = text;
        leafia$changed();
    }

    @Override
    public void labelIcon(ItemStack source) {
        if (!leafia$supported()) throw new IllegalStateException("This crate has no labels");
        ItemStack icon = CrateLabels.projectIcon(source);
        if (ItemStack.matches(leafia$icon, icon)) return;
        leafia$icon = icon;
        leafia$changed();
    }

    @Unique
    private void leafia$changed() {
        if (!level.isClientSide()) {
            markChanged();
            syncUnitsChanged(-1, LEAFIA_LABEL_MASK);
            networkPackNTTracking();
        }
    }

    @Override
    public CompoundTag labelsNBT() {
        CompoundTag tag = new CompoundTag();
        for (int index = 0; index < leafia$labels.length; index++)
            tag.putString("label" + index, leafia$labels[index]);
        if (!leafia$icon.isEmpty())
            tag.put("icon", ItemStack.CODEC.encodeStart(NbtOps.INSTANCE, leafia$icon).getOrThrow());
        return tag;
    }

    @Override
    public void readLabelsNBT(CompoundTag tag) {
        for (int index = 0; index < leafia$labels.length; index++)
            leafia$labels[index] = tag.getStringOr("label" + index, "");
        ItemStack icon =
                tag.contains("icon")
                        ? ItemStack.CODEC.parse(NbtOps.INSTANCE, tag.get("icon")).getOrThrow()
                        : ItemStack.EMPTY;
        leafia$icon = CrateLabels.projectIcon(icon);
        if (!ItemStack.matches(icon, leafia$icon))
            throw new IllegalArgumentException("Crate icon carries non-visual state");
    }

    @Unique
    private boolean leafia$blank() {
        for (String text : leafia$labels) if (!text.isEmpty()) return false;
        return leafia$icon.isEmpty();
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void leafia$saveLabels(ValueOutput output, CallbackInfo callback) {
        if (leafia$supported() && !leafia$blank())
            output.store("leafia_labels", CompoundTag.CODEC, labelsNBT());
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void leafia$loadLabels(ValueInput input, CallbackInfo callback) {
        if (leafia$supported())
            readLabelsNBT(
                    input.read("leafia_labels", CompoundTag.CODEC).orElseGet(CompoundTag::new));
    }

    @Inject(method = "writePersistent", at = @At("TAIL"))
    private void leafia$dropLabels(DataComponentMap.Builder components, CallbackInfo callback) {
        if (leafia$supported() && !leafia$blank())
            components.set(CursedDataComponents.LABELS.get(), CustomData.of(labelsNBT()));
    }

    @Inject(method = "readPersistent", at = @At("TAIL"))
    private void leafia$placeLabels(DataComponentGetter components, CallbackInfo callback) {
        if (!leafia$supported()) return;
        CustomData labels = components.get(CursedDataComponents.LABELS.get());
        readLabelsNBT(labels == null ? new CompoundTag() : labels.copyTag());
    }

    @Inject(method = "persistentKeys", at = @At("RETURN"), cancellable = true)
    private void leafia$stripLabels(CallbackInfoReturnable<String[]> callback) {
        if (!leafia$supported()) return;
        String[] old = callback.getReturnValue();
        String[] keys = Arrays.copyOf(old, old.length + 1);
        keys[old.length] = "leafia_labels";
        callback.setReturnValue(keys);
    }

    @Override
    public long syncUnitMask() {
        return super.syncUnitMask() | (leafia$supported() ? LEAFIA_LABEL_MASK : 0);
    }

    @Override
    public void writeSyncUnit(int unit, ByteBuf output) {
        if (unit == LEAFIA_LABEL_UNIT && leafia$supported())
            ByteBufCodecs.COMPOUND_TAG.encode(output, labelsNBT());
        else super.writeSyncUnit(unit, output);
    }

    @Override
    public void readSyncUnit(int unit, ByteBuf input) {
        if (unit == LEAFIA_LABEL_UNIT && leafia$supported())
            readLabelsNBT(ByteBufCodecs.COMPOUND_TAG.decode(input));
        else super.readSyncUnit(unit, input);
    }
}
