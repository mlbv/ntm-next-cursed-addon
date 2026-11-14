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

import com.hbm.blockentity.machine.storage.CrateBlockEntity;
import com.hbm.client.render.flywheel.LightBounds;
import com.hbm.client.render.flywheel.WorldItem;
import com.hbm.client.render.flywheel.WorldText;
import com.leafia.blockentity.machine.storage.CrateLabels;
import com.leafia.client.render.CrateLabelPoses;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.ShaderLightVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.visual.AbstractBoundedBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.CulledDynamicVisual;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

public final class CrateLabelVisual extends AbstractBoundedBlockEntityVisual<CrateBlockEntity>
        implements ShaderLightVisual, CulledDynamicVisual {
    private final WorldText[] text = new WorldText[20];
    private final WorldText.Posing[] textPoses = new WorldText.Posing[20];
    private final WorldItem[] icons = new WorldItem[4];
    private final String[] previous = new String[7];
    private final Component[] components = new Component[7];
    private final Component[] requested = new Component[20];
    private ItemStack previousIcon = ItemStack.EMPTY;
    private final Matrix4f local = new Matrix4f();
    private final Matrix4f world = new Matrix4f();
    private @Nullable AABB lastLightBounds;
    private int middleLength;

    public CrateLabelVisual(VisualizationContext context, CrateBlockEntity crate, float partial) {
        super(context, crate, partial);
        for (int side = 0; side < 4; side++) {
            icons[side] = new WorldItem(context, crate.getLevel(), crate.getBlockPos(), true);
            for (int kind = 0; kind < 5; kind++) {
                int orientation = side, part = kind, at = side * 5 + kind;
                text[at] = new WorldText(instancerProvider(), WorldText.Style.COLOR_ONLY, true);
                textPoses[at] =
                        (width, pose) -> {
                            CrateLabelPoses.text(
                                    pose, orientation, part, (int) width, middleLength);
                            pose.m30(pose.m30() + visualPos.getX())
                                    .m31(pose.m31() + visualPos.getY())
                                    .m32(pose.m32() + visualPos.getZ());
                        };
            }
        }
    }

    @Override
    public void frame(Context context) {
        CrateLabels labels = ((com.leafia.blockentity.machine.storage.CrateLabels) (blockEntity));
        for (int index = 0; index < 7; index++) {
            String value = labels.label(index);
            if (!value.equals(previous[index])) {
                previous[index] = value;
                components[index] = Component.literal(value);
            }
        }
        middleLength = previous[5].length();
        ItemStack icon = labels.labelIcon();
        if (icon != previousIcon) {
            previousIcon = icon;
            for (WorldItem item : icons) item.set(icon, ItemDisplayContext.FIXED);
        }
        for (int side = 0; side < 4; side++) {
            for (int kind = 0; kind < 5; kind++) {
                int index = CrateLabelPoses.labelIndex(side, kind), at = side * 5 + kind;
                boolean visible = !previous[index].isEmpty() && (kind != 1 || icon.isEmpty());
                Component next = visible ? components[index] : null;
                if (requested[at] != next) {
                    requested[at] = next;
                    text[at].set(next, 0, 0, -1);
                }
                text[at].write(textPoses[at]);
            }
            CrateLabelPoses.icon(local, side);
            world.translation(visualPos.getX(), visualPos.getY(), visualPos.getZ()).mul(local);
            icons[side].write(world, context.partialTick());
        }
    }

    @Override
    public void beforeFrame() {
        lastLightBounds =
                LightBounds.sections(
                        lightSections, getRenderBoundingBox().inflate(1), lastLightBounds);
    }

    @Override
    protected AABB getRenderBoundingBox() {
        return new AABB(pos).inflate(.01);
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> collector) {}

    @Override
    protected void _delete() {
        for (WorldText value : text) value.delete();
        for (WorldItem value : icons) value.delete();
    }
}
