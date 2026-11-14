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

import com.hbm.world.structure.TemplateStructurePiece;
import com.leafia.world.gen.PWRSpaceshipProcessor;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(TemplateStructurePiece.class)
public abstract class MixinTemplateStructurePiece {
    @Shadow @Final private Identifier templateId;

    @ModifyExpressionValue(
            method = "postProcess",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/world/gen/nbt/DungeonProcessorLists;forTemplate(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/resources/Identifier;)Ljava/util/List;"))
    private List<StructureProcessor> leafia$spaceshipPalette(List<StructureProcessor> original) {
        if (!templateId.equals(Identifier.fromNamespaceAndPath("hbm", "spaceship")))
            return original;
        var result = new ArrayList<StructureProcessor>(original.size() + 1);
        result.addAll(original);
        result.add(PWRSpaceshipProcessor.INSTANCE);
        return List.copyOf(result);
    }
}
