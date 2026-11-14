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

package com.leafia.client.render;

import com.hbm.client.model.Meshes;
import com.hbm.render.loader.HFRWavefrontObject;
import com.leafia.blockentity.machine.WindTurbineBlockEntity;
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import java.util.Set;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;

public final class WindTurbineMeshes {
    public static final Identifier MODEL =
            Identifier.parse("leafia:models/windturbine_upgright.obj");
    public static final Identifier TEXTURE =
            Identifier.parse(
                    "leafia:textures/_integrated/machines/wind_turbines/windturbine_upright.png");
    private static final RendererReloadCache<Identifier, Parts> PARTS =
            new RendererReloadCache<>(
                    id -> {
                        HFRWavefrontObject model = Meshes.load(id);
                        if (model.groups.length != 2
                                || !Set.copyOf(model.getGroupNames())
                                        .equals(Set.of("Base", "Blades")))
                            throw new IllegalStateException(
                                    "Unexpected wind turbine mesh groups: "
                                            + model.getGroupNames());
                        return new Parts(model, model.partId("Base"), model.partId("Blades"));
                    });

    private WindTurbineMeshes() {}

    public record Parts(HFRWavefrontObject model, int base, int blades) {}

    public static Parts parts() {
        return PARTS.get(MODEL);
    }

    public static float angle(WindTurbineBlockEntity entity, float partial) {
        long pair = entity.bladeAngles;
        float previous = Float.intBitsToFloat((int) pair),
                current = Float.intBitsToFloat((int) (pair >>> 32));
        return previous + (current - previous) * partial;
    }

    public static Matrix4f pose(Matrix4f pose, float angle) {
        return pose.identity().translate(.5F, 0, .5F).rotateY((float) Math.toRadians(-angle));
    }

    public static AABB bounds(WindTurbineBlockEntity entity) {
        var p = entity.getBlockPos();
        return new AABB(
                p.getX() - 1, p.getY() - 1, p.getZ() - 1, p.getX() + 2, p.getY() + 8, p.getZ() + 2);
    }
}
