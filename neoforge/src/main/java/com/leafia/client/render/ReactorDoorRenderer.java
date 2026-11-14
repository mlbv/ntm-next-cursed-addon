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

import com.hbm.blockentity.door.DoorBlockEntity;
import com.hbm.client.render.DoorFrame;
import com.hbm.client.render.DoorMotion;
import com.hbm.client.render.DoorState;

public final class ReactorDoorRenderer implements DoorMotion {
    public static final ReactorDoorRenderer INSTANCE = new ReactorDoorRenderer();

    private ReactorDoorRenderer() {}

    @Override
    public void placeParts(DoorState state, DoorFrame frame) {
        double handle = 0, door = 0;
        if (state.doorState == DoorBlockEntity.OPEN) handle = door = 1;
        if (state.animation != null) {
            handle = state.bus("HANDLE", 1);
            door = state.bus("DOOR", 1);
        }
        var mesh = ReactorDoorMeshes.mesh();
        var texture = state.look.getSkin(state.skinIndex);
        var leaf = frame.push().obj(mesh, mesh.partId("Door")).texture(texture);
        leaf.pose
                .rotateY(DoorMotion.radians(90))
                .translate(0, 0, -.5F)
                .translate(-.625F, 0, .5F)
                .rotateY(DoorMotion.radians(-140 * door))
                .translate(.625F, 0, -.5F);
        var grip = frame.push().obj(mesh, mesh.partId("Handle")).texture(texture);
        grip.pose
                .set(leaf.pose)
                .translate(0, 1.0625F, 0)
                .rotateZ(DoorMotion.radians(-90 * handle))
                .translate(0, -1.0625F, 0);
    }
}
