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

package com.leafia.inventory.container;

import com.hbm.blockentity.machine.storage.CrateTungstenBlockEntity;
import com.hbm.blockentity.machine.storage.CrateType;
import com.hbm.inventory.container.CrateMenu;
import com.hbm.util.ChunkUtil;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class TungstenCrateMenu extends CrateMenu {
    private final CrateTungstenBlockEntity crate;

    public TungstenCrateMenu(int id, Inventory inventory, CrateTungstenBlockEntity crate) {
        super(CursedMenus.CRATE_TUNGSTEN.get(), id, inventory, CrateType.TUNGSTEN, crate);
        this.crate = crate;
    }

    public CrateTungstenBlockEntity blockEntity() {
        return crate;
    }

    @Override
    public boolean stillValid(Player player) {
        return !crate.isRemoved()
                && crate.getLevel() == player.level()
                && ChunkUtil.blockEntityIfLoaded(player.level(), crate.getBlockPos()) == crate
                && player.distanceToSqr(Vec3.atCenterOf(crate.getBlockPos())) <= 64;
    }
}
