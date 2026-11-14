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

import com.hbm.blockentity.door.DoorCollisionShapes;
import com.hbm.blockentity.door.DoorSounds;
import com.hbm.blockentity.door.DoorType;
import com.hbm.client.render.DoorAnimations;
import com.hbm.client.render.DoorRenderDefinition;
import com.hbm.client.render.DoorTextures;
import com.hbm.render.anim.AnimationSequence;
import com.hbm.render.anim.BusAnimation;
import com.hbm.render.anim.BusAnimationKeyframe.IType;
import com.leafia.sound.CursedSounds;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

import static com.hbm.blockentity.door.DoorCollisionShapes.Box.box;
import static com.hbm.blockentity.door.DoorCollisionShapes.Cell.y;
import static com.hbm.blockentity.door.DoorCollisionShapes.Cell.z;

public final class CrimsonDoors {
    public static final Identifier TEXTURE =
            Identifier.parse(
                    "leafia:textures/_integrated/decoration/doors/crimdoorlarge/texture.png");
    public static final Crimson SMALL =
            new Crimson(false, .2F, 20, 40, 1, 2, 1.499F, 1.4375F, -.4375F);
    public static final Crimson LARGE = new Crimson(true, .4F, 30, 54, 3, 4, 3.499F, 3, -3);

    private CrimsonDoors() {}

    public static @Nullable Crimson of(DoorType kind) {
        return kind == SMALL.kind ? SMALL : kind == LARGE.kind ? LARGE : null;
    }

    public static final class Crimson {
        public final boolean large;
        public final float closeShakeIntensity, shakeRange, clip, leftTravel, rightTravel;
        public final DoorType kind;

        private Crimson(
                boolean large,
                float closeShakeIntensity,
                float shakeRange,
                int ticks,
                int edge,
                int reach,
                float clip,
                float leftTravel,
                float rightTravel) {
            this.large = large;
            this.closeShakeIntensity = closeShakeIntensity;
            this.shakeRange = shakeRange;
            this.clip = clip;
            this.leftTravel = leftTravel;
            this.rightTravel = rightTravel;
            kind =
                    DoorType.builder(ticks)
                            .footprint(2, 0, 0, 0, edge, edge)
                            .row(0, 0, 0, -reach, 3, 2)
                            .row(0, 0, 0, reach, 3, 2)
                            .bounds(
                                    DoorCollisionShapes.DEFAULT
                                            .open(z(edge), box(.4375, 0, 0, 1, 1, 1))
                                            .open(z(-edge), box(0, 0, 0, .5625, 1, 1))
                                            .open(y(2), box(0, .6875, 0, 1, 1, 1)))
                            .sounds(
                                    () ->
                                            DoorSounds.of(
                                                            null,
                                                            CursedSounds.OPEN_START,
                                                            CursedSounds.OPEN_END)
                                                    .withCloseLoop(CursedSounds.CLOSE_START)
                                                    .withCloseEnd(CursedSounds.CLOSE_END))
                            .look(
                                    door ->
                                            DoorRenderDefinition.builder()
                                                    .motion(CrimsonDoorRenderer.of(this))
                                                    .clips(
                                                            DoorAnimations.of(
                                                                    () ->
                                                                            new BusAnimation()
                                                                                    .addBus(
                                                                                            "DOOR",
                                                                                            new AnimationSequence()
                                                                                                    .jump(
                                                                                                            0,
                                                                                                            0,
                                                                                                            0)
                                                                                                    .to(
                                                                                                            0,
                                                                                                            1,
                                                                                                            0,
                                                                                                            50
                                                                                                                    * ticks,
                                                                                                            IType
                                                                                                                    .SIN_FULL)),
                                                                    () ->
                                                                            new BusAnimation()
                                                                                    .addBus(
                                                                                            "DOOR",
                                                                                            new AnimationSequence()
                                                                                                    .jump(
                                                                                                            0,
                                                                                                            1,
                                                                                                            0)
                                                                                                    .to(
                                                                                                            0,
                                                                                                            0,
                                                                                                            0,
                                                                                                            50
                                                                                                                    * ticks,
                                                                                                            IType
                                                                                                                    .SIN_UP))))
                                                    .model(() -> CrimsonDoorMeshes.mesh(large))
                                                    .staticParts(
                                                            "Track", "OuterFrame", "InnerFrame")
                                                    .movingParts("DoorLeft", "DoorRight")
                                                    .externalParts("Light")
                                                    .skins(DoorTextures.fixed(TEXTURE))
                                                    .build(door))
                            .build();
        }
    }
}
