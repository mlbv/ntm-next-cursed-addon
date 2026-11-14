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

import com.hbm.blockentity.door.DoorType;
import com.hbm.client.model.DoorModel;
import com.hbm.client.model.ObjUnbakedGeometry;
import com.hbm.render.loader.HFRWavefrontObject;
import com.leafia.client.render.CrimsonDoors;
import com.leafia.client.render.ReactorDoor;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.client.resources.model.sprite.Material;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(DoorModel.Root.class)
public abstract class MixinRoot {
    @Shadow @Final private DoorType kind;

    @WrapOperation(
            method = "quads",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/client/model/ObjUnbakedGeometry$Group;opaque(Lcom/hbm/render/loader/HFRWavefrontObject;[Ljava/lang/String;Lnet/minecraft/client/resources/model/sprite/Material$Baked;Lnet/minecraft/client/renderer/block/dispatch/ModelState;)Lcom/hbm/client/model/ObjUnbakedGeometry$Group;"))
    private ObjUnbakedGeometry.Group leafia$sheetTransparency(
            HFRWavefrontObject model,
            String[] parts,
            Material.Baked material,
            ModelState state,
            Operation<ObjUnbakedGeometry.Group> original) {
        return kind == ReactorDoor.KIND || CrimsonDoors.of(kind) != null
                ? new ObjUnbakedGeometry.Group(model, parts, material, state)
                : original.call(model, parts, material, state);
    }
}
