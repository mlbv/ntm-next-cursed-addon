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

import com.hbm.blockentity.machine.rbmk.ColumnSnapshot;
import com.hbm.packet.SyncSource;
import com.leafia.blockentity.machine.rbmk.CursedRBMKControlSnapshot;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ColumnSnapshot.Control.class)
public abstract class MixinControlColumn implements CursedRBMKControlSnapshot {
    @Unique private boolean cursed$scrammed;

    @Override
    public boolean cursed$scrammed() {
        return cursed$scrammed;
    }

    @Override
    public void cursed$scrammed(boolean value) {
        if (cursed$scrammed == value) return;
        cursed$scrammed = value;
        ((SyncSource) (Object) this).syncChanged(-1);
    }

    @Inject(method = "serialize", at = @At("TAIL"), remap = false)
    private void cursed$write(ByteBuf output, CallbackInfo callback) {
        output.writeBoolean(cursed$scrammed);
    }

    @Inject(method = "deserialize", at = @At("TAIL"), remap = false)
    private void cursed$read(ByteBuf input, CallbackInfo callback) {
        cursed$scrammed = input.readBoolean();
    }

    @Inject(method = "kindLines", at = @At("TAIL"), remap = false)
    private void cursed$stats(List<Component> lines, CallbackInfo callback) {
        if (cursed$scrammed)
            lines.add(
                    Component.translatable("rbmk.leafia.control.scrammed")
                            .withStyle(ChatFormatting.GOLD));
    }
}
