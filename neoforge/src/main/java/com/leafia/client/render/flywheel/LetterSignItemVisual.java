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

import com.hbm.client.render.flywheel.HbmItemVisual;
import com.hbm.client.render.flywheel.WorldText;
import com.leafia.blocks.generic.LetterSignBlock;
import com.leafia.client.render.LetterSignGlyphs;
import com.leafia.client.render.LetterSignPoses;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

public final class LetterSignItemVisual extends HbmItemVisual {
    private final String letter;
    private final WorldText[] text = new WorldText[2];
    private final WorldText.Posing[] poses = new WorldText.Posing[2];
    private final Matrix4f parent = new Matrix4f();

    public LetterSignItemVisual(
            VisualizationContext context, String letter, ItemDisplayContext display) {
        super(context);
        this.letter = letter;
        var glyph = LetterSignGlyphs.text(letter);
        for (int pass = 0; pass < 2; pass++) {
            int selected = pass;
            text[pass] =
                    new WorldText(
                            instancers, WorldText.Style.NORMAL, display == ItemDisplayContext.GUI);
            text[pass].set(glyph, 0, 0, -1);
            poses[pass] =
                    (width, pose) -> LetterSignPoses.centered(pose.set(parent), width, selected);
        }
    }

    @Override
    public boolean update(ItemStack stack) {
        return stack.getItem() instanceof BlockItem item
                && item.getBlock() instanceof LetterSignBlock sign
                && sign.letter().equals(letter);
    }

    @Override
    protected void frame(Matrix4fc pose, int light, int overlay, float partial) {
        parent.set(pose);
        for (int pass = 0; pass < 2; pass++) {
            text[pass].setVisible(true);
            text[pass].write(poses[pass]);
        }
    }

    @Override
    public void hide() {
        super.hide();
        for (var line : text) line.setVisible(false);
    }

    @Override
    public void delete() {
        super.delete();
        for (var line : text) line.delete();
    }
}
