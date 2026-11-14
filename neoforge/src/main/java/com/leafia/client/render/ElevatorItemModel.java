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

import com.hbm.client.render.DynamicSpecialWrapper;
import com.hbm.client.render.flywheel.ItemVisuals;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import dev.engine_room.flywheel.api.visual.ItemStackVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.TrackingItemStackRenderState;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

public record ElevatorItemModel(Identifier base) implements ItemModel.Unbaked {
    public static final MapCodec<ElevatorItemModel> MAP_CODEC =
            Identifier.CODEC.fieldOf("base").xmap(ElevatorItemModel::new, ElevatorItemModel::base);

    @Override
    public void resolveDependencies(ResolvableModel.Resolver resolver) {
        resolver.markDependency(base);
    }

    @Override
    public MapCodec<? extends ItemModel.Unbaked> type() {
        return MAP_CODEC;
    }

    @Override
    public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transform) {
        if (!base.getNamespace().equals("leafia"))
            throw new IllegalArgumentException("Foreign elevator item " + base);
        Kind kind =
                switch (base.getPath()) {
                    case "item/ev_spawn" -> Kind.CABIN;
                    case "item/weight_spawn" -> Kind.WEIGHT;
                    case "item/elevator_pulley" -> Kind.PULLEY;
                    case "item/elevator_buffer" -> Kind.BUFFER;
                    case "item/elevator_s6floor" -> Kind.S6_FLOOR;
                    case "item/elevator_skyliftfloor" -> Kind.SKYLIFT_FLOOR;
                    case "item/ev_s6floor" -> Kind.FLOOR;
                    case "item/ev_s6ceiling" -> Kind.CEILING;
                    case "item/ev_s6door" -> Kind.S6_DOOR;
                    case "item/ev_s6wall" -> Kind.WALL;
                    case "item/ev_s6window" -> Kind.WINDOW;
                    case "item/ev_skyliftdoor" -> Kind.SKYLIFT_DOOR;
                    default ->
                            throw new IllegalArgumentException(
                                    "Unknown elevator item model " + base);
                };
        var poses =
                switch (kind) {
                    case FLOOR -> ElevatorItemFrames.style(ElevatorItemFrames.Surface.FLOOR);
                    case CEILING -> ElevatorItemFrames.style(ElevatorItemFrames.Surface.CEILING);
                    case WALL, WINDOW, S6_DOOR, SKYLIFT_DOOR ->
                            ElevatorItemFrames.style(ElevatorItemFrames.Surface.WALL);
                    default ->
                            LeafiaItemFrames.local(
                                    kind.size, kind.offset, new Matrix4f().scaling(kind.scale));
                };
        var draw =
                new Draw(
                        frame(kind),
                        switch (kind) {
                            case FLOOR, CEILING, WALL, WINDOW, S6_DOOR, SKYLIFT_DOOR -> true;
                            default -> false;
                        });
        var properties = DynamicSpecialWrapper.properties(context, base);
        ItemModel world =
                new DynamicSpecialWrapper<>(
                        draw,
                        (stack, display, owner) -> Argument.world(display),
                        false,
                        properties,
                        poses,
                        transform);
        ItemModel inventory =
                new DynamicSpecialWrapper<>(
                        draw,
                        (stack, display, owner) -> Argument.INVENTORY,
                        false,
                        properties,
                        poses,
                        transform);
        return new Scoped(world, inventory);
    }

    public record Argument(ItemDisplayContext display, boolean inventoryGui) {
        private static final Argument[] WORLD =
                Arrays.stream(ItemDisplayContext.values())
                        .map(display -> new Argument(display, false))
                        .toArray(Argument[]::new);
        static final Argument INVENTORY = new Argument(ItemDisplayContext.GUI, true);

        static Argument world(ItemDisplayContext display) {
            return WORLD[display.ordinal()];
        }
    }

    private record Scoped(ItemModel world, ItemModel inventory) implements ItemModel {
        @Override
        public void update(
                ItemStackRenderState output,
                ItemStack stack,
                ItemModelResolver resolver,
                ItemDisplayContext display,
                @Nullable ClientLevel level,
                @Nullable ItemOwner owner,
                int seed) {
            (display == ItemDisplayContext.GUI && output instanceof TrackingItemStackRenderState
                            ? inventory
                            : world)
                    .update(output, stack, resolver, display, level, owner, seed);
        }
    }

    public enum Kind {
        CABIN(5.2, -.05, .5F),
        WEIGHT(4.2, -.22, .5F),
        PULLEY(11, .1, 1),
        BUFFER(11.2, -.22, .5F),
        S6_FLOOR(9.3, -.15, 1),
        SKYLIFT_FLOOR(9.3, -.15, 1),
        FLOOR,
        WALL,
        WINDOW,
        CEILING,
        S6_DOOR,
        SKYLIFT_DOOR;
        final double size, offset;
        final float scale;

        Kind() {
            this(0, 0, 1);
        }

        Kind(double size, double offset, float scale) {
            this.size = size;
            this.offset = offset;
            this.scale = scale;
        }
    }

    public static ElevatorFrame frame(Kind kind) {
        var frame = new ElevatorFrame.Builder();
        var pose = new Matrix4f();
        switch (kind) {
            case CABIN -> frame.part("otis_s6", "Frames", ElevatorMeshes.SUPPORT, pose);
            case WEIGHT -> frame.part("weight", "Weight", ElevatorMeshes.SUPPORT, pose);
            case BUFFER -> {
                for (String part : new String[] {"Move", "Scale", "Base"})
                    frame.part("buffer", part, ElevatorMeshes.texture("buffer"), pose);
            }
            case PULLEY -> {
                frame.part("pulley", "Floor", ElevatorMeshes.CONCRETE, pose);
                frame.part("pulley", "Inlet", ElevatorMeshes.texture("elevator_cable"), pose);
                frame.part("pulley", "Motor", ElevatorMeshes.texture("motor"), pose);
                frame.part("pulley", "Support", ElevatorMeshes.SUPPORT, pose);
                frame.part("pulley", "Pulley", ElevatorMeshes.SUPPORT, pose);
            }
            case S6_FLOOR, SKYLIFT_FLOOR -> {
                boolean sky = kind == Kind.SKYLIFT_FLOOR;
                frame.part("floor_walled", "Wall", ElevatorMeshes.STEEL, pose);
                frame.part(
                        "floor_walled",
                        "Frames",
                        ElevatorMeshes.texture(sky ? "skylift/door" : "s6/door"),
                        pose);
                var texture = ElevatorMeshes.texture(sky ? "skylift/door_color" : "s6/door");
                frame.part("floor_walled", "DoorL", texture, pose);
                frame.part("floor_walled", "DoorR", texture, pose);
            }
            case FLOOR -> {
                frame.part("otis_s6", "FloorSide", ElevatorMeshes.SUPPORT, pose);
                frame.part("otis_s6", "Floor", ElevatorMeshes.texture("s6/floor"), pose);
            }
            case CEILING -> {
                frame.part("otis_s6", "CeilingSide", ElevatorMeshes.SUPPORT, pose);
                frame.part("otis_s6", "Ceiling", ElevatorMeshes.texture("s6/ceiling"), pose);
            }
            case WALL, WINDOW -> {
                frame.part("otis_s6", "WallFrames", ElevatorMeshes.SUPPORT, pose);
                var texture = ElevatorMeshes.texture(kind == Kind.WINDOW ? "s6/window" : "s6/wall");
                frame.part("otis_s6", "WallIn", texture, pose);
                frame.part("otis_s6", "WallOut", texture, pose);
            }
            case S6_DOOR, SKYLIFT_DOOR ->
                    ElevatorFrames.door(
                            frame, pose, kind == Kind.SKYLIFT_DOOR, 0, 0, " 1", true, true);
        }
        return frame.build();
    }

    private static final class Draw
            implements SpecialModelRenderer<Argument>, ItemVisuals.Factory<Argument> {
        private final ElevatorFrame gui, culled, unculled;

        Draw(ElevatorFrame frame, boolean style) {
            gui = material(frame, true, true, style);
            culled = material(frame, false, true, false);
            unculled = material(frame, false, false, false);
        }

        private static ElevatorFrame material(
                ElevatorFrame frame, boolean gui, boolean cull, boolean unlit) {
            var draws = new ArrayList<ElevatorFrame.Draw>();
            for (var draw : frame.draws())
                draws.add(
                        new ElevatorFrame.Draw(
                                draw.key().item(gui, cull, unlit), draw.pose(), draw.color()));
            return new ElevatorFrame(List.copyOf(draws), frame.labels());
        }

        private ElevatorFrame frame(Argument argument) {
            if (argument.inventoryGui()) {
                if (argument.display() != ItemDisplayContext.GUI)
                    throw new IllegalArgumentException(
                            "Inventory elevator item outside GUI context");
                return gui;
            }
            return switch (argument.display()) {
                case THIRD_PERSON_LEFT_HAND, THIRD_PERSON_RIGHT_HAND, HEAD -> unculled;
                default -> culled;
            };
        }

        @Override
        public Argument extractArgument(ItemStack stack) {
            return Argument.world(ItemDisplayContext.NONE);
        }

        @Override
        public void submit(
                @Nullable Argument argument,
                PoseStack pose,
                SubmitNodeCollector collector,
                int light,
                int overlay,
                boolean foil,
                int outline) {
            ElevatorNative.submit(
                    frame(argument), pose, collector, Minecraft.getInstance().font, light);
        }

        @Override
        public void getExtents(Consumer<Vector3fc> output) {
            var box = culled.bounds();
            for (int index = 0; index < 8; index++)
                output.accept(
                        new Vector3f(
                                (float) ((index & 1) == 0 ? box.minX : box.maxX),
                                (float) ((index & 2) == 0 ? box.minY : box.maxY),
                                (float) ((index & 4) == 0 ? box.minZ : box.maxZ)));
        }

        @Override
        public ItemStackVisual createVisual(
                VisualizationContext context,
                @Nullable Argument argument,
                ItemStack stack,
                ItemDisplayContext display,
                @Nullable ItemOwner owner) {
            if (argument.inventoryGui())
                throw new IllegalArgumentException(
                        "Inventory elevator item is owned by the native GUI compositor");
            return new Visual(context, frame(argument));
        }
    }

    private static final class Visual implements ItemStackVisual {
        private final ElevatorFrame frame;
        private final ElevatorInstances parts;

        Visual(VisualizationContext context, ElevatorFrame frame) {
            this.frame = frame;
            parts = new ElevatorInstances(context.instancerProvider());
        }

        @Override
        public boolean update(ItemStack stack) {
            return true;
        }

        @Override
        public void beginFrame(Matrix4fc pose, int light, int overlay, float partial) {
            parts.write(frame, pose, light);
        }

        @Override
        public void hide() {
            parts.hide();
        }

        @Override
        public void delete() {
            parts.delete();
        }
    }
}
