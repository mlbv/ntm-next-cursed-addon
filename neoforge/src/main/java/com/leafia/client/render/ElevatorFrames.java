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

import com.hbm.blocks.multiblock.MultiblockCoreBlock;
import com.leafia.blockentity.machine.elevator.ElevatorBufferBlockEntity;
import com.leafia.blockentity.machine.elevator.ElevatorButton;
import com.leafia.blockentity.machine.elevator.ElevatorFloorBlockEntity;
import com.leafia.blockentity.machine.elevator.ElevatorStyle;
import com.leafia.blocks.CursedBlocks;
import com.leafia.entity.logic.ElevatorCabinEntity;
import com.leafia.entity.logic.ElevatorWeightEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;

public final class ElevatorFrames {
    private ElevatorFrames() {}

    public static ElevatorFrame cabin(ElevatorCabinEntity cabin, float partial) {
        var view = cabin.view();
        var frame = new ElevatorFrame.Builder();
        float yaw = Mth.rotLerp(partial, cabin.yRotO, cabin.getYRot());
        var root = ElevatorPoses.entity(new Matrix4f(), yaw);
        var pulley = view.pulleyPosition();
        if (pulley != null)
            cables(
                    frame,
                    root,
                    cabin,
                    partial,
                    new Vec3(pulley.getX() + .5, pulley.getY(), pulley.getZ() + .5),
                    2.5F);
        frame.part("otis_s6", "Frames", ElevatorMeshes.SUPPORT, root);
        for (int index = 0; index < 6; index++) {
            var style = view.style(index);
            if (style == null) continue;
            var wall = new Matrix4f(root);
            if (index >= 2) wall.rotateY((float) Math.toRadians(90 * (index - 2)));
            switch (style) {
                case S6_FLOOR -> {
                    frame.part("otis_s6", "Floor", ElevatorMeshes.texture("s6/floor"), wall);
                    frame.part("otis_s6", "FloorSide", ElevatorMeshes.SUPPORT, wall);
                }
                case S6_CEILING -> {
                    frame.part("otis_s6", "Ceiling", ElevatorMeshes.texture("s6/ceiling"), wall);
                    frame.part("otis_s6", "CeilingSide", ElevatorMeshes.SUPPORT, wall);
                }
                case S6_WALL -> {
                    frame.part("otis_s6", "WallFrames", ElevatorMeshes.SUPPORT, wall);
                    frame.part("otis_s6", "WallOut", ElevatorMeshes.SUPPORT, wall);
                    frame.part("otis_s6", "WallIn", ElevatorMeshes.texture("s6/wall"), wall);
                }
                case S6_WINDOW -> {
                    frame.part("otis_s6", "WallFrames", ElevatorMeshes.SUPPORT, wall);
                    frame.part("otis_s6", "WallOut", ElevatorMeshes.texture("s6/window"), wall);
                    frame.part("otis_s6", "WallIn", ElevatorMeshes.texture("s6/window"), wall);
                }
                case S6_DOOR, SKYLIFT_DOOR -> {
                    boolean sky = style == ElevatorStyle.SKYLIFT_DOOR;
                    float opening = view.hasExteriorDoor(index - 2) ? view.innerDoor() : 0;
                    door(
                            frame,
                            wall,
                            sky,
                            opening,
                            view.arrow(),
                            view.displayFloor(),
                            view.hasPower());
                    for (var button : view.buttons())
                        button(
                                frame,
                                wall,
                                sky,
                                button,
                                view.buttonEnabled(button) || view.pressedTicks(button) >= 0,
                                view.pressedTicks(button) >= 0);
                }
            }
        }
        return frame.build();
    }

    public static ElevatorFrame weight(ElevatorWeightEntity weight, float partial) {
        var frame = new ElevatorFrame.Builder();
        var root =
                ElevatorPoses.entity(
                        new Matrix4f(), Mth.rotLerp(partial, weight.yRotO, weight.getYRot()));
        frame.part("weight", "Weight", ElevatorMeshes.SUPPORT, root);
        var pulley = weight.pulleyPosition();
        if (pulley != null) {
            var face = weight.pulleyFacing().getClockWise();
            cables(
                    frame,
                    root,
                    weight,
                    partial,
                    new Vec3(
                            pulley.getX() + .5 + face.getStepX() * 1.4062,
                            pulley.getY(),
                            pulley.getZ() + .5 + face.getStepZ() * 1.4062),
                    3.0625F);
        }
        return frame.build();
    }

    private static void cables(
            ElevatorFrame.Builder frame,
            Matrix4fc root,
            Entity entity,
            float partial,
            Vec3 end,
            float anchorY) {
        double x = Mth.lerp(partial, entity.xOld, entity.getX()),
                y = Mth.lerp(partial, entity.yOld, entity.getY()),
                z = Mth.lerp(partial, entity.zOld, entity.getZ());
        var difference =
                new Vector3f(
                        (float) (end.x - x), (float) (end.y - y - anchorY), (float) (end.z - z));
        new Matrix4f(root).invert().transformDirection(difference);
        for (int index = -2; index <= 2; index++)
            frame.part(
                    "cable",
                    "",
                    ElevatorMeshes.ROPE,
                    new Matrix4f(root)
                            .mul(ElevatorPoses.cable(new Matrix4f(), difference, anchorY, index)));
    }

    public static ElevatorFrame buffer(ElevatorBufferBlockEntity buffer, float partial) {
        var frame = new ElevatorFrame.Builder();
        var root =
                ElevatorPoses.block(
                                new Matrix4f(),
                                buffer.getBlockState().getValue(MultiblockCoreBlock.FACING))
                        .scale((float) ElevatorPoses.BUFFER_SCALE);
        var cabin = buffer.cabin();
        double y = cabin == null ? 0 : Mth.lerp(partial, cabin.yOld, cabin.getY());
        float length = ElevatorPoses.bufferLength(buffer.getBlockPos().getY(), y, cabin != null);
        frame.part(
                "buffer",
                "Move",
                ElevatorMeshes.texture("buffer"),
                new Matrix4f(root).mul(ElevatorPoses.bufferMove(new Matrix4f(), length)));
        frame.part(
                "buffer",
                "Scale",
                ElevatorMeshes.texture("buffer"),
                new Matrix4f(root).mul(ElevatorPoses.bufferSpring(new Matrix4f(), length)));
        return frame.build();
    }

    public static ElevatorFrame floor(ElevatorFloorBlockEntity floor) {
        var frame = new ElevatorFrame.Builder();
        var root =
                ElevatorPoses.block(
                        new Matrix4f(), floor.getBlockState().getValue(MultiblockCoreBlock.FACING));
        boolean sky = floor.getBlockState().is(CursedBlocks.ELEVATOR_SKYLIFTFLOOR.get());
        String style = sky ? "skylift" : "s6";
        var door = ElevatorMeshes.texture(sky ? "skylift/door_color" : "s6/door");
        float opening = floor.opening();
        frame.part(
                "floor_walled",
                "DoorL",
                door,
                new Matrix4f(root).translate(-.440625F * opening, 0, 0));
        frame.part(
                "floor_walled",
                "DoorR",
                door,
                new Matrix4f(root).translate(.440625F * opening, 0, 0));
        double min = sky ? -.25 : .15, max = sky ? 1.25 : .85;
        frame.quad(
                ElevatorMeshes.texture(
                        style + "/buttons/button_" + (floor.callLit() ? "on" : "off")),
                root,
                .625 + min / 16,
                1 + min / 16,
                .501,
                (max - min) / 16,
                (max - min) / 16);
        return frame.build();
    }

    public static void door(
            ElevatorFrame.Builder frame,
            Matrix4fc parent,
            boolean sky,
            float opening,
            int arrow,
            String floor,
            boolean power) {
        door(frame, parent, sky, opening, arrow, floor, power, false);
    }

    public static void door(
            ElevatorFrame.Builder frame,
            Matrix4fc parent,
            boolean sky,
            float opening,
            int arrow,
            String floor,
            boolean power,
            boolean item) {
        String source = sky ? "skylift" : "otis_s6", style = sky ? "skylift" : "s6";
        Identifier door = ElevatorMeshes.texture(sky ? "skylift/door_color" : "s6/door");
        frame.part(source, "DoorFrame", ElevatorMeshes.texture(style + "/door"), parent);
        frame.part(
                source, "DoorL", door, new Matrix4f(parent).translate(-.440625F * opening, 0, 0));
        frame.part(source, "DoorR", door, new Matrix4f(parent).translate(.440625F * opening, 0, 0));
        if (item) arrows(frame, parent, source, style, arrow, power);
        frame.part(source, "DoorFloor", ElevatorMeshes.texture("s6/floor"), parent);
        frame.part(
                source,
                "Logo",
                sky
                        ? ElevatorMeshes.texture("skylift/logo")
                        : Identifier.parse("leafia:textures/models/leafia/exaprism_txt_lowres.png"),
                parent);
        if (sky) {
            frame.part(source, "Name", ElevatorMeshes.texture("skylift/leafia"), parent);
            frame.part(source, "Skylift", ElevatorMeshes.texture("skylift/skylift"), parent);
        }
        if (!item) arrows(frame, parent, source, style, arrow, power);
        String display = power ? floor : "  ";
        if (display.length() < 2) display = " " + display;
        if (display.length() < 2) display = " " + display;
        if (item) {
            frame.part(
                    source, "Digit10", ElevatorMeshes.digit(sky, display.charAt(0)), parent, true);
            frame.part(
                    source, "Digit0", ElevatorMeshes.digit(sky, display.charAt(1)), parent, true);
        } else {
            frame.part(
                    source, "Digit0", ElevatorMeshes.digit(sky, display.charAt(1)), parent, true);
            frame.part(
                    source, "Digit10", ElevatorMeshes.digit(sky, display.charAt(0)), parent, true);
        }
    }

    private static void arrows(
            ElevatorFrame.Builder frame,
            Matrix4fc parent,
            String source,
            String style,
            int arrow,
            boolean power) {
        frame.part(
                source,
                "ArrowUp",
                ElevatorMeshes.texture(style + "/arrow_" + (power && arrow == 1 ? "on" : "off")),
                parent,
                power && arrow == 1);
        frame.part(
                source,
                "ArrowDn",
                ElevatorMeshes.texture(style + "/arrow_" + (power && arrow == -1 ? "on" : "off")),
                parent,
                power && arrow == -1);
    }

    private static void button(
            ElevatorFrame.Builder frame,
            Matrix4fc parent,
            boolean sky,
            ElevatorButton button,
            boolean enabled,
            boolean pressed) {
        double x = (-11 + button.x()) / 16D, y = button.y() / 16D, z = -.9365;
        String style = sky ? "skylift" : "s6";
        if (button.kind() == ElevatorButton.Kind.FIRE) {
            frame.quad(
                    ElevatorMeshes.texture("s6/buttons/" + (pressed ? "28275551" : "28275428")),
                    parent,
                    x - 1 / 16D,
                    y - .2 / 16D,
                    z,
                    2 / 16D,
                    1.4 / 16D);
            return;
        }
        double min = sky ? -.25 : .15, max = sky ? 1.25 : .85;
        frame.quad(
                ElevatorMeshes.texture(style + "/buttons/button_" + (enabled ? "on" : "off")),
                parent,
                x + min / 16,
                y + min / 16,
                z,
                (max - min) / 16,
                (max - min) / 16);
        frame.quad(
                ElevatorMeshes.texture(style + "/buttons/button_label"),
                parent,
                x - 1 / 16D,
                y,
                z,
                (sky ? .75 : 1) / 16D,
                (sky ? 1.25 : 1) / 16D);
        var label =
                new Matrix4f(parent)
                        .mul(ElevatorPoses.panelLabel(new Matrix4f(), button.x(), button.y()));
        if (button.kind() == ElevatorButton.Kind.FLOOR)
            frame.label(Component.literal(button.label()), label);
        else {
            String icon =
                    switch (button.kind()) {
                        case OPEN -> "open";
                        case CLOSE -> "close";
                        case BELL -> "bell";
                        default ->
                                throw new IllegalStateException(
                                        "Non-label elevator button " + button.kind());
                    };
            frame.quad(
                    ElevatorMeshes.texture("buttons/" + icon),
                    new Matrix4f(label).translate(1, -1, 0),
                    0,
                    -11,
                    0,
                    11,
                    11);
        }
    }
}
