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

import com.hbm.blockentity.machine.rbmk.RBMKColumnType;
import com.hbm.blockentity.machine.rbmk.RBMKConsoleBlockEntity;
import com.hbm.client.gui.InfoContainerScreen;
import com.hbm.client.gui.RBMKConsoleScreen;
import com.hbm.inventory.container.RBMKConsoleMenu;
import com.hbm.packet.PacketWire;
import com.leafia.blockentity.machine.rbmk.CursedRBMKControlSnapshot;
import com.leafia.packet.CursedRBMKScramPayload;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RBMKConsoleScreen.class)
public abstract class MixinScreenRBMKConsole extends InfoContainerScreen<RBMKConsoleMenu> {
    protected MixinScreenRBMKConsole(RBMKConsoleMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 244, 172);
    }

    @Inject(
            method = "pressAz5",
            at =
                    @At(
                            value = "FIELD",
                            target = "Lcom/hbm/client/gui/RBMKConsoleScreen;lastPress:J",
                            opcode = Opcodes.PUTFIELD),
            require = 1)
    private void cursed$automaticScram(
            RBMKConsoleBlockEntity console, CallbackInfoReturnable<Boolean> callback) {
        PacketWire.sendToServer(new CursedRBMKScramPayload(menu.containerId));
    }

    @Inject(method = "extractLabels", at = @At("TAIL"), require = 1)
    private void cursed$markers(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, CallbackInfo callback) {
        var columns = menu.blockEntity().columns;
        for (int i = 0; i < columns.length; i++) {
            var column = columns[i];
            if (column != null
                    && column.type() == RBMKColumnType.CONTROL_AUTO
                    && ((CursedRBMKControlSnapshot) (Object) column).cursed$scrammed()) {
                graphics.blit(
                        RenderPipelines.GUI_TEXTURED,
                        Identifier.parse("leafia:textures/gui/reactors/rbmk_console_additions.png"),
                        86 + i % 15 * 10,
                        11 + i / 15 * 10,
                        0,
                        0,
                        10,
                        10,
                        256,
                        256);
            }
        }
    }
}
