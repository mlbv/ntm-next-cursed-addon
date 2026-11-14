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

package com.leafia.client.render.flywheel;

import com.hbm.client.render.flywheel.LightBounds;
import com.hbm.client.render.flywheel.WorldText;
import com.leafia.blockentity.LetterSignBlockEntity;
import com.leafia.blocks.generic.LetterSignBlock;
import com.leafia.client.render.LetterSignGlyphs;
import com.leafia.client.render.LetterSignPoses;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.ShaderLightVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.visual.AbstractBoundedBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.CulledDynamicVisual;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

public final class LetterSignVisual extends AbstractBoundedBlockEntityVisual<LetterSignBlockEntity>
        implements ShaderLightVisual, CulledDynamicVisual {
    private final WorldText[] text = new WorldText[2];
    private final WorldText.Posing[] poses = new WorldText.Posing[2];
    private final Component glyph;
    private final AABB bounds;
    private int color;
    private @Nullable AABB lastLightBounds;

    public LetterSignVisual(
            VisualizationContext context, LetterSignBlockEntity entity, float partial) {
        super(context, entity, partial);
        var state = entity.getBlockState();
        String letter = ((LetterSignBlock) state.getBlock()).letter();
        glyph = LetterSignGlyphs.text(letter);
        var facing = state.getValue(LetterSignBlock.FACING);
        int width = LetterSignGlyphs.width(letter);
        bounds =
                LetterSignGlyphs.bounds(
                                glyph,
                                LetterSignPoses.world(new Matrix4f(), facing, width, 0),
                                LetterSignPoses.world(new Matrix4f(), facing, width, 1))
                        .move(pos)
                        .inflate(.001);
        color = entity.color().getTextureDiffuseColor();
        for (int pass = 0; pass < 2; pass++) {
            int selected = pass;
            text[pass] = new WorldText(instancerProvider(), WorldText.Style.TWO_SIDED, false);
            text[pass].set(glyph, 0, 0, color);
            poses[pass] =
                    (measured, pose) -> {
                        LetterSignPoses.world(pose, facing, measured, selected);
                        pose.m30(pose.m30() + visualPos.getX())
                                .m31(pose.m31() + visualPos.getY())
                                .m32(pose.m32() + visualPos.getZ());
                    };
        }
    }

    @Override
    public void frame(Context context) {
        int next = blockEntity.color().getTextureDiffuseColor();
        if (next != color) {
            color = next;
            for (var line : text) line.set(glyph, 0, 0, color);
        }
        for (int pass = 0; pass < 2; pass++) text[pass].write(poses[pass]);
    }

    @Override
    public void beforeFrame() {
        lastLightBounds = LightBounds.sections(lightSections, bounds.inflate(1), lastLightBounds);
    }

    @Override
    protected AABB getRenderBoundingBox() {
        return bounds;
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> collector) {}

    @Override
    protected void _delete() {
        for (var line : text) line.delete();
    }
}
