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

public final class CrimsonDoorRenderer implements DoorMotion {
    private static final CrimsonDoorRenderer SMALL = new CrimsonDoorRenderer(CrimsonDoors.SMALL),
            LARGE = new CrimsonDoorRenderer(CrimsonDoors.LARGE);
    private final CrimsonDoors.Crimson door;

    private CrimsonDoorRenderer(CrimsonDoors.Crimson door) {
        this.door = door;
    }

    public static CrimsonDoorRenderer of(CrimsonDoors.Crimson door) {
        return door.large ? LARGE : SMALL;
    }

    @Override
    public void placeParts(DoorState state, DoorFrame frame) {
        double ratio = state.doorState == DoorBlockEntity.OPEN ? 1 : 0;
        if (state.animation != null) ratio = state.bus("DOOR", 1);
        var mesh = CrimsonDoorMeshes.mesh(door.large);
        frame.push()
                .obj(mesh, mesh.partId("DoorLeft"))
                .texture(CrimsonDoors.TEXTURE)
                .slide(0, 0, (float) (door.leftTravel * ratio))
                .slab(0, 0, 1, door.clip);
        frame.push()
                .obj(mesh, mesh.partId("DoorRight"))
                .texture(CrimsonDoors.TEXTURE)
                .slide(0, 0, (float) (door.rightTravel * ratio))
                .slab(0, 0, 1, door.clip);
    }
}
