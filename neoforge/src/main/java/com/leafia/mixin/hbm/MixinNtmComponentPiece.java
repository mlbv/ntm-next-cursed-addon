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

import com.hbm.world.gen.component.NtmComponentPiece;
import com.hbm.world.gen.component.PowerRoomPiece;
import com.leafia.world.gen.PWRBunkerProcessor;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(NtmComponentPiece.class)
public abstract class MixinNtmComponentPiece {
    @ModifyExpressionValue(
            method = "placeTemplate",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/world/gen/nbt/DungeonProcessorLists;forTemplate(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/resources/Identifier;)Ljava/util/List;"))
    private List<StructureProcessor> leafia$pwrPalette(List<StructureProcessor> original) {
        if (!((Object) this instanceof PowerRoomPiece)) return original;
        var result = new ArrayList<StructureProcessor>(original.size() + 1);
        result.addAll(original);
        result.add(PWRBunkerProcessor.INSTANCE);
        return List.copyOf(result);
    }
}
