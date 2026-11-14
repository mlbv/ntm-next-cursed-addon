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

package com.leafia.blockentity.machine.pwr;

import com.hbm.inventory.fluid.tank.FluidTankNTM;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;

public record PWRMenuView(
        BlockPos terminal,
        int generation,
        Direction facing,
        boolean formed,
        int page,
        int pages,
        PWRComponentBlockEntity.Status status,
        PWRTerminalLayout layout,
        List<Cell> cells,
        List<Fuel> fuels,
        List<PWRControls.Group> groups,
        double master,
        int compression,
        int residues,
        boolean spent,
        List<Tank> tanks) {
    public record Cell(int x, int z, int state, double control) {
        public Cell(int x, int z, int state) {
            this(x, z, state, 0);
        }
    }

    public record Fuel(BlockPos position, int x, int z) {}

    public record Tank(Identifier type, int fill, int capacity, int pressure) {
        public FluidTankNTM preview() {
            var tank =
                    new FluidTankNTM(
                            BuiltInRegistries.FLUID.getOptional(type).orElseThrow(), capacity);
            tank.withPressure(pressure);
            tank.setFill(fill);
            return tank;
        }
    }

    public PWRMenuView {
        cells = List.copyOf(cells);
        fuels = List.copyOf(fuels);
        groups = List.copyOf(groups);
        tanks = List.copyOf(tanks);
    }

    public void write(ByteBuf out) {
        out.writeLong(terminal.asLong());
        out.writeInt(generation);
        out.writeByte(facing.ordinal());
        out.writeBoolean(formed);
        out.writeInt(page);
        out.writeInt(pages);
        out.writeByte(status.ordinal());
        out.writeInt(layout.minX());
        out.writeInt(layout.maxX());
        out.writeInt(layout.minZ());
        out.writeInt(layout.maxZ());
        out.writeInt(cells.size());
        for (var cell : cells) {
            out.writeInt(cell.x);
            out.writeInt(cell.z);
            out.writeInt(cell.state);
            out.writeDouble(cell.control);
        }
        out.writeInt(fuels.size());
        for (var fuel : fuels) {
            out.writeLong(fuel.position.asLong());
            out.writeInt(fuel.x);
            out.writeInt(fuel.z);
        }
        out.writeInt(groups.size());
        for (var group : groups) {
            ByteBufCodecs.STRING_UTF8.encode(out, group.name());
            out.writeInt(group.count());
            out.writeDouble(group.position());
            out.writeDouble(group.demand());
            out.writeBoolean(group.equal());
        }
        out.writeDouble(master);
        out.writeInt(compression);
        out.writeInt(residues);
        out.writeBoolean(spent);
        out.writeInt(tanks.size());
        for (var tank : tanks) {
            ByteBufCodecs.STRING_UTF8.encode(out, tank.type.toString());
            out.writeInt(tank.fill);
            out.writeInt(tank.capacity);
            out.writeInt(tank.pressure);
        }
    }

    public static PWRMenuView read(ByteBuf in) {
        var terminal = BlockPos.of(in.readLong());
        int generation = in.readInt();
        var facing = Direction.VALUES[in.readUnsignedByte()];
        boolean formed = in.readBoolean();
        int page = in.readInt(), pages = in.readInt();
        var status = PWRComponentBlockEntity.Status.values()[in.readUnsignedByte()];
        var layout = new PWRTerminalLayout(in.readInt(), in.readInt(), in.readInt(), in.readInt());
        var cells = new ArrayList<Cell>();
        int count = count(in);
        for (int i = 0; i < count; i++)
            cells.add(new Cell(in.readInt(), in.readInt(), in.readInt(), in.readDouble()));
        var fuels = new ArrayList<Fuel>();
        count = count(in);
        for (int i = 0; i < count; i++)
            fuels.add(new Fuel(BlockPos.of(in.readLong()), in.readInt(), in.readInt()));
        var groups = new ArrayList<PWRControls.Group>();
        count = count(in);
        for (int i = 0; i < count; i++)
            groups.add(
                    new PWRControls.Group(
                            ByteBufCodecs.STRING_UTF8.decode(in),
                            in.readInt(),
                            in.readDouble(),
                            in.readDouble(),
                            in.readBoolean()));
        double master = in.readDouble();
        int compression = in.readInt(), residues = in.readInt();
        boolean spent = in.readBoolean();
        var tanks = new ArrayList<Tank>();
        count = count(in);
        for (int i = 0; i < count; i++)
            tanks.add(
                    new Tank(
                            Identifier.parse(ByteBufCodecs.STRING_UTF8.decode(in)),
                            in.readInt(),
                            in.readInt(),
                            in.readInt()));
        return new PWRMenuView(
                terminal,
                generation,
                facing,
                formed,
                page,
                pages,
                status,
                layout,
                cells,
                fuels,
                groups,
                master,
                compression,
                residues,
                spent,
                tanks);
    }

    private static int count(ByteBuf in) {
        int count = in.readInt();
        if (count < 0 || count > in.readableBytes())
            throw new IllegalArgumentException("Invalid PWR menu population " + count);
        return count;
    }
}
