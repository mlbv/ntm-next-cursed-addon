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

import com.hbm.blockentity.door.DoorType;
import com.hbm.client.render.DoorAnimations;
import com.hbm.client.render.DoorRenderDefinition;
import com.hbm.client.render.DoorTextures;
import com.hbm.render.anim.AnimationSequence;
import com.hbm.render.anim.BusAnimation;
import com.hbm.render.anim.BusAnimationKeyframe.IType;
import java.util.stream.Stream;
import net.minecraft.resources.Identifier;

public final class ReactorDoor {
    public static final Identifier[] SKINS =
            Stream.of(
                            "reactordoor",
                            "reactordoor_trefoilless",
                            "reactordoor_yellow",
                            "reactordoor_gray",
                            "reactordoor_gray_trefoilless",
                            "reactordoor_but_grayer",
                            "reactordoor_geen_trefoilless")
                    .map(
                            name ->
                                    Identifier.parse(
                                            "leafia:textures/_integrated/decoration/doors/reactordoor/"
                                                    + name
                                                    + ".png"))
                    .toArray(Identifier[]::new);
    public static final int TICKS = 86 + 23;
    private static final int LOCK = 3;
    private static final double LOCK_AMOUNT = .25;

    public static final DoorType KIND =
            DoorType.builder(TICKS)
                    .footprint(2, 0, 1, 0, 1, 1)
                    .row(0, 0, 1, -2, 2, 0)
                    .skins(SKINS.length)
                    .look(
                            kind ->
                                    DoorRenderDefinition.builder()
                                            .motion(ReactorDoorRenderer.INSTANCE)
                                            .clips(
                                                    DoorAnimations.of(
                                                            () ->
                                                                    new BusAnimation()
                                                                            .addBus(
                                                                                    "HANDLE",
                                                                                    new AnimationSequence()
                                                                                            .jump(
                                                                                                    0,
                                                                                                    0,
                                                                                                    0)
                                                                                            .to(
                                                                                                    0,
                                                                                                    LOCK_AMOUNT,
                                                                                                    0,
                                                                                                    LOCK
                                                                                                            * 50,
                                                                                                    IType
                                                                                                            .SIN_FULL)
                                                                                            .to(
                                                                                                    0,
                                                                                                    1
                                                                                                            - LOCK_AMOUNT,
                                                                                                    0,
                                                                                                    (20
                                                                                                                    - LOCK
                                                                                                                            * 2)
                                                                                                            * 50)
                                                                                            .to(
                                                                                                    0,
                                                                                                    1,
                                                                                                    0,
                                                                                                    LOCK
                                                                                                            * 50,
                                                                                                    IType
                                                                                                            .SIN_FULL))
                                                                            .addBus(
                                                                                    "DOOR",
                                                                                    new AnimationSequence()
                                                                                            .jump(
                                                                                                    0,
                                                                                                    0,
                                                                                                    0)
                                                                                            .to(
                                                                                                    0,
                                                                                                    0,
                                                                                                    0,
                                                                                                    43
                                                                                                            * 50)
                                                                                            .to(
                                                                                                    0,
                                                                                                    1,
                                                                                                    0,
                                                                                                    44
                                                                                                            * 50,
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
                                                                                                    44
                                                                                                            * 50,
                                                                                                    IType
                                                                                                            .SIN_UP))
                                                                            .addBus(
                                                                                    "HANDLE",
                                                                                    new AnimationSequence()
                                                                                            .jump(
                                                                                                    0,
                                                                                                    1,
                                                                                                    0)
                                                                                            .to(
                                                                                                    0,
                                                                                                    1,
                                                                                                    0,
                                                                                                    (23
                                                                                                                    + 43)
                                                                                                            * 50)
                                                                                            .to(
                                                                                                    0,
                                                                                                    1
                                                                                                            - LOCK_AMOUNT,
                                                                                                    0,
                                                                                                    LOCK
                                                                                                            * 50,
                                                                                                    IType
                                                                                                            .SIN_FULL)
                                                                                            .to(
                                                                                                    0,
                                                                                                    LOCK_AMOUNT,
                                                                                                    0,
                                                                                                    (20
                                                                                                                    - LOCK
                                                                                                                            * 2)
                                                                                                            * 50)
                                                                                            .to(
                                                                                                    0,
                                                                                                    0,
                                                                                                    0,
                                                                                                    LOCK
                                                                                                            * 50,
                                                                                                    IType
                                                                                                            .SIN_FULL))))
                                            .model(ReactorDoorMeshes::mesh)
                                            .staticParts("Wall")
                                            .movingParts("Door", "Handle")
                                            .externalParts("FrameA", "FrameB")
                                            .skins(DoorTextures.cycle(SKINS))
                                            .yaw(90)
                                            .offset(0, 0, -.5F)
                                            .build(kind))
                    .build();

    private ReactorDoor() {}
}
