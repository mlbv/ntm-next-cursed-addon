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

import com.hbm.client.render.flywheel.HbmDynamicEntityVisual;
import com.leafia.client.render.LeafiaTorexFrame;
import com.leafia.client.render.LeafiaTorexModels;
import com.leafia.entity.effect.LeafiaTorexEntity;
import dev.engine_room.flywheel.api.instance.Instancer;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.BillboardInstance;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.util.OverlayTexture;
import java.util.ArrayList;
import net.minecraft.util.LightCoordsUtil;
import org.joml.FrustumIntersection;
import org.joml.Matrix4f;

public final class LeafiaTorexVisual extends HbmDynamicEntityVisual<LeafiaTorexEntity> {
    private final ArrayList<BillboardInstance> additive = new ArrayList<>(),
            smoke = new ArrayList<>();
    private final BillboardInstance[] flare = new BillboardInstance[3];
    private final TransformedInstance flash;
    private Instancer<BillboardInstance> additiveInstancer, smokeInstancer;
    private final Matrix4f pose = new Matrix4f();

    public LeafiaTorexVisual(
            VisualizationContext context, LeafiaTorexEntity entity, float partial) {
        super(context, entity, partial);
        var flares =
                context.instancerProvider()
                        .instancer(InstanceTypes.BILLBOARD, LeafiaTorexModels.flare());
        for (int i = 0; i < flare.length; i++) {
            flare[i] = flares.createInstance();
            flare[i].uvRegion(0, 0, 1, 1).overlay(OverlayTexture.NO_OVERLAY);
            flare[i].setVisible(false);
        }
        flash =
                context.instancerProvider()
                        .instancer(InstanceTypes.TRANSFORMED, LeafiaTorexModels.flash())
                        .createInstance();
        flash.overlay(OverlayTexture.NO_OVERLAY);
        flash.light(LightCoordsUtil.FULL_BRIGHT);
        flash.setVisible(false);
    }

    @Override
    public boolean isVisible(FrustumIntersection frustum) {
        return true;
    }

    @Override
    protected void frame(Context context) {
        var frame = LeafiaTorexFrame.extract(entity, context.partialTick());
        var origin = renderOrigin();
        float x = (float) (entity.getX() - origin.getX()),
                y = (float) (entity.getY() - origin.getY()),
                z = (float) (entity.getZ() - origin.getZ());
        if (frame.x().length > 0 && additiveInstancer == null) {
            additiveInstancer =
                    instancerProvider()
                            .instancer(InstanceTypes.BILLBOARD, LeafiaTorexModels.additive());
            smokeInstancer =
                    instancerProvider()
                            .instancer(InstanceTypes.BILLBOARD, LeafiaTorexModels.smoke());
        }
        while (additive.size() < frame.x().length) {
            var a = additiveInstancer.createInstance();
            var s = smokeInstancer.createInstance();
            a.uvRegion(0, 0, 1, 1).overlay(OverlayTexture.NO_OVERLAY);
            s.uvRegion(0, 0, 1, 1).overlay(OverlayTexture.NO_OVERLAY);
            additive.add(a);
            smoke.add(s);
        }
        for (int i = 0; i < frame.x().length; i++) {
            updateSprite(
                    additive.get(i),
                    x + frame.x()[i],
                    y + frame.y()[i],
                    z + frame.z()[i],
                    frame.size()[i],
                    frame.additive()[i],
                    frame.additiveLight()[i]);
            updateSprite(
                    smoke.get(i),
                    x + frame.x()[i],
                    y + frame.y()[i],
                    z + frame.z()[i],
                    frame.size()[i],
                    frame.smoke()[i],
                    frame.smokeLight()[i]);
        }
        for (int i = frame.x().length; i < additive.size(); i++) {
            additive.get(i).setVisible(false);
            smoke.get(i).setVisible(false);
        }
        for (int i = 0; i < flare.length; i++)
            if (i < frame.flareX().length)
                updateSprite(
                        flare[i],
                        x + frame.flareX()[i],
                        y + frame.flareY()[i],
                        z + frame.flareZ()[i],
                        frame.flareSize(),
                        frame.flareColor(),
                        frame.flareLight());
            else flare[i].setVisible(false);
        if (frame.flash()) {
            pose.translation(x, y + frame.flashY(), z).scale(frame.flashSize());
            flash.setTransform(pose);
            flash.colorArgb(frame.flashColor());
            flash.setVisible(true);
            flash.setChanged();
        } else flash.setVisible(false);
    }

    private static void updateSprite(
            BillboardInstance instance,
            float x,
            float y,
            float z,
            float size,
            int color,
            int light) {
        instance.position(x, y, z).size(size * 2);
        instance.colorArgb(color);
        instance.light(light);
        instance.setVisible(true);
        instance.setChanged();
    }

    @Override
    protected void _delete() {
        for (var instance : additive) instance.delete();
        for (var instance : smoke) instance.delete();
        for (var instance : flare) instance.delete();
        flash.delete();
        additive.clear();
        smoke.clear();
    }
}
