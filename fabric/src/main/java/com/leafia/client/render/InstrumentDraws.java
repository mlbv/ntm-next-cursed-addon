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

import com.leafia.client.InstrumentProcedural;
import com.leafia.client.InstrumentScaleLayouts;
import com.leafia.control.Control;
import com.leafia.control.PanelLayout;
import com.leafia.control.controls.*;
import com.leafia.control.controls.ButtonEmergencyPush;
import com.leafia.control.controls.ButtonEncasedPush;
import com.leafia.control.controls.ButtonPush;
import com.leafia.control.controls.DialLarge;
import com.leafia.control.controls.DialSquare;
import com.leafia.control.controls.DisplaySevenSeg;
import com.leafia.control.controls.DisplayText;
import com.leafia.control.controls.Drawing;
import com.leafia.control.controls.IndicatorLamp;
import com.leafia.control.controls.IndicatorLampRGB;
import com.leafia.control.controls.InstrumentValues;
import com.leafia.control.controls.KnobControl;
import com.leafia.control.controls.Label;
import com.leafia.control.controls.LargeButton;
import com.leafia.control.controls.LargeSwitch;
import com.leafia.control.controls.LeverHorizontal;
import com.leafia.control.controls.LeverVertical;
import com.leafia.control.controls.MeterHorizontal;
import com.leafia.control.controls.MeterVertical;
import com.leafia.control.controls.NixieDisplay;
import com.leafia.control.controls.RBMKDisplay;
import com.leafia.control.controls.SliderVertical;
import com.leafia.control.controls.SwitchRotaryToggle;
import com.leafia.control.controls.SwitchToggle;
import com.leafia.control.controls.TextIndicator;
import com.leafia.control.graph.GraphControl;
import java.util.List;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import org.joml.Matrix4d;

final class InstrumentDraws {
    private static final String INTEGRATED = "textures/_integrated/control_panel/instruments/";
    private static final Identifier WHITE = InstrumentCanvas.id("textures/misc/white.png");
    private static final Identifier SOLID = InstrumentCanvas.id("textures/solid.png");
    private static final Identifier EMISSIVE = InstrumentCanvas.id("textures/solid_emissive.png");
    private static final InstrumentCanvas.Surface UNTEXTURED = surface(WHITE);
    private static final InstrumentCanvas.Surface SOLID_FACE = surface(SOLID);
    private static final InstrumentCanvas.Surface GLOW =
            material(EMISSIVE, InstrumentCanvas.Blend.OPAQUE, false, true, true);
    private static final byte[] SEGMENTS = {
        0x7E, 0x30, 0x6D, 0x79, 0x33, 0x5B, 0x5F, 0x70, 0x7F, 0x7B, 0x77, 0x1F, 0x4E, 0x3D, 0x4F,
        0x47
    };

    private record Asset(Identifier model, InstrumentCanvas.Surface material) {}

    private record ButtonSkin(
            Asset asset, List<String> base, List<String> top, float travel, boolean cover) {}

    private record DialFace(
            Asset asset,
            float pivotX,
            float pivotZ,
            float sweep,
            List<InstrumentScaleLayouts.Label> labels,
            int labelX,
            int labelY,
            int labelWidth) {}

    private record GlyphLayer(float x, float y, float z, int color) {}

    private static final ButtonSkin PUSH =
            new ButtonSkin(
                    panel("button_push", "button_push"),
                    List.of("base", "btn_base"),
                    List.of("btn_top", "btn_top_top"),
                    .1F,
                    false);
    private static final ButtonSkin ENCASED =
            new ButtonSkin(
                    panel("button_encased_push", "button_encased_push"),
                    List.of("base"),
                    List.of("btn_top", "btn_top_top"),
                    .1F,
                    true);
    private static final ButtonSkin EMERGENCY =
            new ButtonSkin(
                    panel("button_emergency_push", "button_emergency_push"),
                    List.of("base"),
                    List.of("top"),
                    .125F,
                    false);
    private static final DialFace LARGE_DIAL =
            new DialFace(
                    panel("dial_large", "dial_large"),
                    0,
                    .77F,
                    180F,
                    InstrumentScaleLayouts.LARGE,
                    -31,
                    -10,
                    70);
    private static final DialFace SQUARE_DIAL =
            new DialFace(
                    panel("dial_square", "dial_square"),
                    .77F,
                    .77F,
                    90F,
                    InstrumentScaleLayouts.SQUARE,
                    -8,
                    -5,
                    50);
    private static final Asset LAMP = panel("indicator_lamp", "button_push");
    private static final Asset KNOB = panel("knob_control", "knob_control");
    private static final Asset SLIDER = panel("slider_vertical", "slider_vertical");
    private static final Asset TOGGLE = panel("switch_toggle", "switch_toggle");
    private static final Asset ROTARY = panel("switch_rotary_toggle", "switch_rotary_toggle");
    private static final Asset SEVEN_SEGMENT = panel("display_seven_seg", "display_7seg");
    private static final Asset LEVER = integrated("lever", SOLID_FACE);
    private static final Asset VERTICAL_METER = integrated("meter_vertical", SOLID_FACE);
    private static final Asset NIXIE = integrated("nixie", SOLID_FACE);
    private static final InstrumentCanvas.Surface PALETTE =
            surface(InstrumentCanvas.id(INTEGRATED + "largeswitch_palette.png"));
    private static final Asset LARGE_BUTTON = integrated("starboundbuttonlol", PALETTE);
    private static final Asset LARGE_SWITCH = integrated("starboundswitchlol", PALETTE);
    private static final Asset TEXT_INDICATOR = integrated("textindicator", SOLID_FACE);
    private static final InstrumentCanvas.Surface INDICATOR_LIGHT =
            surface(InstrumentCanvas.id(INTEGRATED + "textindicator_light.png"));
    private static final List<GlyphLayer> NIXIE_GLYPH =
            List.of(
                    new GlyphLayer(0, 0, 0, 0xffa746),
                    new GlyphLayer(-.25F, 0, -.01F, 0x724615),
                    new GlyphLayer(.25F, 0, -.02F, 0x724615),
                    new GlyphLayer(0, -.25F, -.03F, 0x724615),
                    new GlyphLayer(0, .25F, -.04F, 0x724615),
                    new GlyphLayer(-.5F, 0, -.05F, 0x724615),
                    new GlyphLayer(.5F, 0, -.06F, 0x724615),
                    new GlyphLayer(0, -.5F, -.07F, 0x724615),
                    new GlyphLayer(0, .5F, -.08F, 0x724615));

    private InstrumentDraws() {}

    static void draw(Control control, InstrumentCanvas canvas) {
        if (control instanceof GraphControl graph) {
            InstrumentProcedural.graph(graph, canvas);
            return;
        }
        if (control instanceof RBMKDisplay rbmk) {
            InstrumentProcedural.rbmk(rbmk, canvas);
            return;
        }
        var recipe = new InstrumentRecipe(canvas);
        switch (control) {
            case ButtonEmergencyPush button -> button(recipe, button, EMERGENCY, false, -1, false);
            case ButtonEncasedPush button ->
                    button(
                            recipe,
                            button,
                            ENCASED,
                            lit(recipe, button),
                            dye(DyeColor.RED, lit(recipe, button) ? 1 : .6F),
                            !recipe.staticOnly()
                                    && button.getVar(InstrumentValues.IS_COVER_OPEN).value());
            case ButtonPush button ->
                    button(
                            recipe,
                            button,
                            PUSH,
                            lit(recipe, button),
                            recipe.staticOnly()
                                    ? 0xFF000000
                                    : dye(
                                            button.getVar(InstrumentValues.COLOR).value(),
                                            lit(recipe, button) ? 1 : .6F),
                            false);
            case DialLarge dial -> dial(recipe, dial, LARGE_DIAL, dial.label);
            case DialSquare dial -> dial(recipe, dial, SQUARE_DIAL, dial.label);
            case DisplaySevenSeg display -> sevenSegment(recipe, display);
            case DisplayText display ->
                    textPanel(
                            recipe,
                            display,
                            display.scale,
                            recipe.staticOnly()
                                    ? ""
                                    : display.getVar(InstrumentValues.TEXT).value(),
                            recipe.staticOnly()
                                    ? 0
                                    : display.getVar(InstrumentValues.COLOR)
                                            .value()
                                            .getTextureDiffuseColor(),
                            true,
                            true);
            case IndicatorLamp lamp -> {
                lampHousing(recipe, lamp);
                boolean lit = lit(recipe, lamp);
                int color =
                        recipe.staticOnly()
                                ? 0xFF000000
                                : dye(
                                        lamp.getVar(InstrumentValues.COLOR).value(),
                                        lit ? 1.5F : .5F);
                part(
                        recipe,
                        LAMP,
                        at(recipe, lamp),
                        bright(LAMP.material(), lit),
                        color,
                        false,
                        "lamp");
            }
            case IndicatorLampRGB lamp -> {
                lampHousing(recipe, lamp);
                var pose = at(recipe, lamp);
                part(recipe, LAMP, pose, LAMP.material(), rgb(.25F, .25F, .25F), true, "lamp");
                int color =
                        recipe.staticOnly()
                                ? 0xFF000000
                                : rgb(
                                        lamp.getVar(InstrumentValues.RED).value() / 255F,
                                        lamp.getVar(InstrumentValues.GREEN).value() / 255F,
                                        lamp.getVar(InstrumentValues.BLUE).value() / 255F);
                part(
                        recipe,
                        LAMP,
                        new Matrix4d(pose).scale(1.01),
                        material(
                                LAMP.material().texture(),
                                InstrumentCanvas.Blend.ADDITIVE,
                                true,
                                true,
                                true),
                        color,
                        false,
                        "lamp");
            }
            case KnobControl knob -> knob(recipe, knob);
            case Label label ->
                    textPanel(
                            recipe,
                            label,
                            label.scale,
                            label.text,
                            ((int) (label.color[0] * 255) << 16)
                                    | ((int) (label.color[1] * 255) << 8)
                                    | (int) (label.color[2] * 255),
                            false,
                            false);
            case SliderVertical slider -> slider(recipe, slider);
            case SwitchRotaryToggle toggle -> {
                var pose = at(recipe, toggle);
                part(recipe, ROTARY, pose, ROTARY.material(), -1, true, "base");
                part(
                        recipe,
                        ROTARY,
                        on(recipe, toggle) ? yaw(pose, -90F) : pose,
                        ROTARY.material(),
                        -1,
                        false,
                        "lever");
            }
            case SwitchToggle toggle -> toggle(recipe, toggle);
            case Drawing drawing ->
                    drawing(
                            recipe,
                            drawing,
                            pitch(
                                    at(recipe, drawing.posX() - 1 / 2D, 0, drawing.posY() - 1 / 2D),
                                    90),
                            1);
            case LeverHorizontal lever -> lever(recipe, lever, lever.curLevel, true);
            case LeverVertical lever -> lever(recipe, lever, lever.curLevel, false);
            case MeterHorizontal meter -> {
                float sample = number(recipe, meter);
                float value =
                        Float.isFinite(sample)
                                        && Float.isFinite(meter.max - meter.min)
                                        && meter.max != meter.min
                                ? Mth.clamp((sample - meter.min) / (meter.max - meter.min), 0, 1)
                                : Float.NaN;
                horizontalMeter(
                        recipe,
                        meter,
                        pitch(at(recipe, meter.posX() - 5 / 2D, 0, meter.posY() - .5), 90),
                        1,
                        value);
            }
            case MeterVertical meter -> verticalMeter(recipe, meter);
            case NixieDisplay display -> nixie(recipe, display);
            case LargeButton button -> {
                var pose = at(recipe, button).scale(3);
                recipe.except(
                        pose, LARGE_BUTTON.material(), -1, LARGE_BUTTON.model(), "Circle.001");
                if (!recipe.staticOnly())
                    part(
                            recipe,
                            LARGE_BUTTON,
                            pushed(recipe, button)
                                    ? new Matrix4d(pose).translate(0, -.125, 0)
                                    : pose,
                            bright(PALETTE, lit(recipe, button)),
                            lit(recipe, button) ? -1 : rgb(.5F, .5F, .5F),
                            false,
                            "Circle.001");
            }
            case LargeSwitch toggle -> {
                var pose = at(recipe, toggle).scale(3);
                recipe.except(pose, LARGE_SWITCH.material(), -1, LARGE_SWITCH.model(), "Switch");
                if (!recipe.staticOnly() && Float.isFinite(toggle.curLevel))
                    part(
                            recipe,
                            LARGE_SWITCH,
                            pivot(pose, .125, -65 * (1 - toggle.curLevel / 50)),
                            PALETTE,
                            -1,
                            false,
                            "Switch");
            }
            case TextIndicator indicator -> textIndicator(recipe, indicator);
            default ->
                    throw new IllegalArgumentException(
                            "Unregistered instrument renderer: " + control.registryName);
        }
        recipe.emit(canvas);
    }

    static InstrumentCanvas.Frame preview(Control control, float tint) {
        var canvas = new InstrumentCanvas(new Matrix4d(), false);
        var recipe = new InstrumentRecipe(canvas);
        if (control instanceof Drawing drawing) drawing(recipe, drawing, recipe.basis(), tint);
        else if (control instanceof MeterHorizontal meter)
            horizontalMeter(recipe, meter, recipe.basis(), tint, 0);
        else
            throw new IllegalArgumentException(
                    "Instrument has no procedural preview: " + control.registryName);
        recipe.emit(canvas);
        return canvas.finish();
    }

    private static Asset panel(String model, String texture) {
        return new Asset(
                InstrumentCanvas.id("models/control_panel/" + model + ".obj"),
                surface(InstrumentCanvas.id("textures/models/control_panel/" + texture + ".png")));
    }

    private static Asset integrated(String model, InstrumentCanvas.Surface material) {
        return new Asset(
                InstrumentCanvas.id("models/control_panel/instruments/" + model + ".obj"),
                material);
    }

    private static InstrumentCanvas.Surface surface(Identifier texture) {
        return material(texture, InstrumentCanvas.Blend.OPAQUE, true, false, true);
    }

    private static InstrumentCanvas.Surface material(
            Identifier texture,
            InstrumentCanvas.Blend blend,
            boolean lighting,
            boolean fullBright,
            boolean depthWrite) {
        return new InstrumentCanvas.Surface(
                texture, blend, lighting, fullBright, depthWrite, false, false);
    }

    private static InstrumentCanvas.Surface bright(
            InstrumentCanvas.Surface material, boolean fullBright) {
        return material(
                material.texture(),
                material.blend(),
                material.lighting(),
                fullBright,
                material.depthWrite());
    }

    private static int rgb(float red, float green, float blue) {
        return rgba(red, green, blue, 1);
    }

    private static int rgba(float red, float green, float blue, float alpha) {
        return InstrumentCanvas.packColor(red, green, blue, alpha);
    }

    private static int dye(DyeColor dye, float multiplier) {
        int value = dye.getTextureDiffuseColor();
        return rgb(
                (value >> 16 & 255) / 255F * multiplier,
                (value >> 8 & 255) / 255F * multiplier,
                (value & 255) / 255F * multiplier);
    }

    private static float lerp(float start, float end, float ratio) {
        return start + (end - start) * ratio;
    }

    private static boolean lit(InstrumentRecipe recipe, Control control) {
        return !recipe.staticOnly() && control.getVar(InstrumentValues.IS_LIT).value();
    }

    private static boolean pushed(InstrumentRecipe recipe, Control control) {
        return !recipe.staticOnly() && control.getVar(InstrumentValues.IS_PUSHED).value();
    }

    private static boolean on(InstrumentRecipe recipe, Control control) {
        return !recipe.staticOnly() && control.getVar(InstrumentValues.IS_ON).value();
    }

    private static float number(InstrumentRecipe recipe, Control control) {
        return recipe.staticOnly() ? 0 : control.getVar(InstrumentValues.NUMBER_VALUE).value();
    }

    private static Matrix4d at(InstrumentRecipe recipe, Control control) {
        return at(recipe, control.posX(), 0, control.posY());
    }

    private static Matrix4d at(InstrumentRecipe recipe, double x, double y, double z) {
        return recipe.basis().translate(x, y, z);
    }

    private static Matrix4d pitch(Matrix4d pose, double angle) {
        return new Matrix4d(pose).rotate(Math.toRadians(angle), 1, 0, 0);
    }

    private static Matrix4d yaw(Matrix4d pose, double angle) {
        return new Matrix4d(pose).rotate(Math.toRadians(angle), 0, 1, 0);
    }

    private static Matrix4d pivot(Matrix4d pose, double height, double angle) {
        return pitch(new Matrix4d(pose).translate(0, height, 0), angle).translate(0, -height, 0);
    }

    private static void part(
            InstrumentRecipe recipe,
            Asset asset,
            Matrix4d pose,
            InstrumentCanvas.Surface material,
            int color,
            boolean fixed,
            String member) {
        recipe.part(pose, material, color, fixed, asset.model(), member);
    }

    private static PanelLayout.Rectangle renderFootprint(Control control) {
        var size = control.getSize();
        float x = .5F + (size[0] - 1) / 2, y = .5F + (size[1] - 1) / 2;
        return PanelLayout.footprint(control).translated(-x, -y);
    }

    private static InstrumentRecipe.Clip clip(
            Matrix4d basis, PanelLayout.Rectangle rectangle, boolean xz) {
        return InstrumentRecipe.rectangle(
                basis,
                rectangle.left(),
                rectangle.top(),
                rectangle.right(),
                rectangle.bottom(),
                xz);
    }

    private static void button(
            InstrumentRecipe recipe,
            Control control,
            ButtonSkin skin,
            boolean lit,
            int color,
            boolean open) {
        var pose = at(recipe, control);
        for (var member : skin.base())
            part(recipe, skin.asset(), pose, skin.asset().material(), -1, true, member);
        var top =
                at(
                        recipe,
                        control.posX(),
                        pushed(recipe, control) ? -skin.travel() : 0F,
                        control.posY());
        for (var member : skin.top())
            part(
                    recipe,
                    skin.asset(),
                    top,
                    bright(skin.asset().material(), lit),
                    color,
                    false,
                    member);
        if (skin.cover()) {
            var hinge = at(recipe, control.posX(), .625F, control.posY() - .75F);
            var cover = open ? pitch(hinge, -75F) : hinge;
            var material =
                    material(
                            skin.asset().material().texture(),
                            InstrumentCanvas.Blend.ALPHA,
                            true,
                            false,
                            true);
            recipe.parts(cover, material, -1, false, skin.asset().model(), "cover", "cover2");
        }
    }

    private static void dial(
            InstrumentRecipe recipe, Control control, DialFace face, String caption) {
        part(recipe, face.asset(), at(recipe, control), face.asset().material(), -1, true, "base");
        float pivotX = face.pivotX() == 0 ? control.posX() : control.posX() + face.pivotX();
        var needle =
                yaw(
                        at(recipe, pivotX, 0F, control.posY() + face.pivotZ()),
                        -Mth.clamp(
                                (int) number(recipe, control) * (face.sweep() / 100F),
                                0F,
                                face.sweep()));
        part(recipe, face.asset(), needle, face.asset().material(), -1, false, "dial");
        var labels = pitch(at(recipe, control.posX(), .07F, control.posY()).scale(.023F), 90);
        recipe.labels(labels, face.asset().material(), face.labels(), 0x303030);
        recipe.wrapped(
                labels,
                face.asset().material(),
                caption,
                face.labelX(),
                face.labelY(),
                face.labelWidth(),
                0x303030);
    }

    private static void knob(InstrumentRecipe recipe, KnobControl control) {
        part(recipe, KNOB, at(recipe, control), KNOB.material(), -1, true, "base");
        part(
                recipe,
                KNOB,
                yaw(
                        at(recipe, control.posX(), -.04F, control.posY()),
                        -((int) number(recipe, control) * (360F / control.positions))),
                KNOB.material(),
                -1,
                false,
                "knob");
        var labels = pitch(at(recipe, control.posX(), .07F, control.posY()).scale(.028F), 90);
        recipe.labels(
                labels, KNOB.material(), InstrumentScaleLayouts.knob(control.positions), 0x282828);
    }

    private static void lampHousing(InstrumentRecipe recipe, Control control) {
        part(recipe, LAMP, at(recipe, control), UNTEXTURED, rgb(.3F, .3F, .3F), true, "base");
    }

    private static void slider(InstrumentRecipe recipe, SliderVertical control) {
        int position = (int) Math.abs(number(recipe, control)) % 6;
        var pose = at(recipe, control);
        part(recipe, SLIDER, pose, SLIDER.material(), -1, true, "base");
        part(
                recipe,
                SLIDER,
                at(recipe, control.posX(), 0, control.posY() - .3125F * position),
                UNTEXTURED,
                rgb(51 / 255F, 51 / 255F, 51 / 255F),
                false,
                "slider");
        for (int index = 0; index <= position; index++)
            part(
                    recipe,
                    SLIDER,
                    pose,
                    bright(UNTEXTURED, true),
                    rgb(0, 1, 0),
                    false,
                    "light" + index);
    }

    private static void toggle(InstrumentRecipe recipe, SwitchToggle control) {
        var pose = at(recipe, control);
        boolean on = on(recipe, control);
        part(recipe, TOGGLE, pose, TOGGLE.material(), -1, true, "base");
        float active = on ? 3F : .4F, inactive = on ? .4F : 3F;
        part(
                recipe,
                TOGGLE,
                pose,
                bright(UNTEXTURED, on),
                rgb(.031F * active, .17F * active, .024F * active),
                false,
                "lamp_on");
        part(
                recipe,
                TOGGLE,
                pose,
                bright(UNTEXTURED, !on),
                rgb(.25F * inactive, .04F * inactive, .04F * inactive),
                false,
                "lamp_off");
        part(recipe, TOGGLE, pitch(pose, on ? -60F : 0F), TOGGLE.material(), -1, false, "lever");
    }

    private static void lever(
            InstrumentRecipe recipe, Control control, float level, boolean horizontal) {
        var pose = at(recipe, control);
        if (horizontal) pose = yaw(pose, -90);
        pose.scale(.5);
        part(recipe, LEVER, pose, SOLID_FACE, rgb(.306F, .306F, .306F), true, "Base");
        part(recipe, LEVER, pose, SOLID_FACE, rgb(.765F, .765F, .765F), true, "Base.001");
        if (!recipe.staticOnly() && Float.isFinite(level))
            part(
                    recipe,
                    LEVER,
                    pivot(pose, .1, -50 * (level / 50 - 1F)),
                    SOLID_FACE,
                    rgb(.533F, .533F, .533F),
                    false,
                    "Lever");
    }

    private static void sevenSegment(InstrumentRecipe recipe, DisplaySevenSeg control) {
        int value = Math.max(0, (int) number(recipe, control)), base = control.isDecimal ? 10 : 16;
        for (int digit = 0; digit < control.digitCount(); digit++) {
            byte character = SEGMENTS[value % base];
            value /= base;
            float offset = digit * control.getSize()[0] - digit * (digit > 0 ? .125F : 0);
            var pose = at(recipe, control.posX() - offset, 0F, control.posY());
            part(recipe, SEVEN_SEGMENT, pose, SEVEN_SEGMENT.material(), -1, true, "base");
            part(recipe, SEVEN_SEGMENT, pose, UNTEXTURED, rgb(.31F, .31F, .31F), true, "border");
            if (!recipe.staticOnly())
                for (int segment = 0; segment < 7; segment++) {
                    float multiplier = (character & (1 << segment)) != 0 ? 1F : .1F;
                    part(
                            recipe,
                            SEVEN_SEGMENT,
                            pose,
                            bright(UNTEXTURED, true),
                            rgb(
                                    control.color[0] * multiplier,
                                    control.color[1] * multiplier,
                                    control.color[2] * multiplier),
                            false,
                            "seg_" + (6 - segment));
                }
        }
    }

    private static void textPanel(
            InstrumentRecipe recipe,
            Control control,
            float scale,
            String text,
            int color,
            boolean depthWrite,
            boolean background) {
        if (recipe.staticOnly()) return;
        var rectangle = renderFootprint(control);
        float size = scale / 500F;
        var pose =
                pitch(
                        recipe.basis()
                                .translate(rectangle.left(), 0, rectangle.top())
                                .translate(0, .03F, 0)
                                .scale(size, -size, size),
                        90);
        recipe.text(
                pose,
                material(
                        WHITE,
                        InstrumentCanvas.Blend.OPAQUE,
                        false,
                        lit(recipe, control),
                        depthWrite),
                clip(recipe.basis(), rectangle, true),
                InstrumentRecipe.Face.DEFAULT,
                text,
                0,
                0,
                color);
        if (background) {
            var back = pitch(recipe.basis(), 90).translate(0, 0, -.01F);
            float inset = .05F;
            xyQuad(
                    recipe,
                    back,
                    UNTEXTURED,
                    rgb(0, 0, 0),
                    false,
                    null,
                    rectangle.left() + inset,
                    rectangle.top() + inset,
                    rectangle.right() - inset,
                    rectangle.bottom() - inset,
                    -.01F);
            xyQuad(
                    recipe,
                    back,
                    UNTEXTURED,
                    rgb(.3F, .3F, .3F),
                    false,
                    null,
                    rectangle.left(),
                    rectangle.top(),
                    rectangle.right(),
                    rectangle.bottom(),
                    0);
        }
    }

    private static void drawing(
            InstrumentRecipe recipe, Drawing control, Matrix4d basis, float tint) {
        var face = new Matrix4d(basis).translate(0, 0, -.002);
        recipe.quad(
                face,
                SOLID_FACE,
                rgb(control.r / 100F, control.g / 100F * tint, control.b / 100F),
                true,
                null,
                0,
                control.height(),
                0,
                0,
                1,
                control.width(),
                control.height(),
                0,
                1,
                1,
                control.width(),
                0,
                0,
                1,
                0,
                0,
                0,
                0,
                0,
                0);
        if (!control.text.isBlank()) {
            float scale = control.scale / 500F;
            var pose =
                    new Matrix4d(face)
                            .translate(control.width() / 2, control.height() / 2, -.002)
                            .scale(scale)
                            .translate(
                                    -recipe.width(control.text, InstrumentRecipe.Face.DEFAULT) / 2D,
                                    0,
                                    0);
            var clip =
                    InstrumentRecipe.rectangle(
                            face, 0, 0, control.width(), control.height(), false);
            recipe.text(
                    pose,
                    SOLID_FACE,
                    clip,
                    InstrumentRecipe.Face.DEFAULT,
                    control.text,
                    0,
                    -7 / 2,
                    control.white ? 0xFFFFFF : 0);
        }
    }

    private static void xyQuad(
            InstrumentRecipe recipe,
            Matrix4d pose,
            InstrumentCanvas.Surface material,
            int color,
            boolean fixed,
            InstrumentRecipe.Clip clip,
            double left,
            double top,
            double right,
            double bottom,
            double z) {
        recipe.quad(
                pose, material, color, fixed, clip, left, top, z, 0, 0, left, bottom, z, 0, 1,
                right, bottom, z, 1, 1, right, top, z, 1, 0);
    }

    private static Matrix4d horizontalTick(
            InstrumentRecipe recipe, Matrix4d basis, float position, int height) {
        var pose = new Matrix4d(basis).translate(position, 0, 0).scale(.025).translate(-.5, 0, 0);
        recipe.quad(
                pose,
                SOLID_FACE,
                0xFF000000,
                true,
                null,
                0,
                25,
                0,
                0,
                1,
                1,
                25,
                0,
                1,
                1,
                1,
                22 - height,
                0,
                1,
                0,
                0,
                22 - height,
                0,
                0,
                0);
        return pose;
    }

    private static void horizontalMeter(
            InstrumentRecipe recipe,
            MeterHorizontal control,
            Matrix4d basis,
            float tint,
            float value) {
        var back = new Matrix4d(basis).translate(0, 0, -.002);
        recipe.quad(
                back,
                SOLID_FACE,
                rgb(.1F, .1F * tint, .1F),
                true,
                null,
                0,
                1,
                0,
                0,
                1,
                control.length(),
                1,
                0,
                1,
                1,
                control.length(),
                0,
                0,
                1,
                0,
                0,
                0,
                0,
                1,
                0);
        var face = new Matrix4d(back).translate(0, 0, -.002);
        var inset = new Matrix4d(face).translate(.1, .1, 0).scale(1, .8, 1);
        float innerLength = control.length() - .2F;
        recipe.quad(
                inset,
                SOLID_FACE,
                rgb(1, tint, 1),
                true,
                null,
                0,
                1,
                0,
                0,
                1,
                innerLength,
                1,
                0,
                1,
                1,
                innerLength,
                0,
                0,
                1,
                0,
                0,
                0,
                0,
                1,
                0);
        var ticks = new Matrix4d(face).translate(0, 0, -.002).translate(0, .1, 0);
        float padding = .4F, endpoint = control.length() - padding;
        for (int division = 0; division < control.divisions; division++) {
            float ratio = division / (float) (control.divisions - 1);
            if (control.subdivisions > 0 && division < control.divisions - 1) {
                float increment = 1F / (control.divisions - 1) / (control.subdivisions + 1);
                for (int minor = 1; minor <= control.subdivisions; minor++)
                    horizontalTick(
                            recipe,
                            ticks,
                            lerp(padding, endpoint, ratio + increment * minor),
                            control.subdivisions % 2 == 1 && minor - 1 == control.subdivisions / 2
                                    ? 5
                                    : 3);
            }
            var tick = horizontalTick(recipe, ticks, lerp(padding, endpoint, ratio), 7);
            var label =
                    String.format(
                            "%01." + control.decimals + "f", lerp(control.min, control.max, ratio));
            recipe.text(
                    tick,
                    SOLID_FACE,
                    null,
                    InstrumentRecipe.Face.CONTROL,
                    label,
                    -(recipe.width(label, InstrumentRecipe.Face.CONTROL) - 1) / 2,
                    7,
                    0);
        }
        var track = new Matrix4d(ticks).translate(0, 0, -.002);
        float width = .05F, height = .7F;
        recipe.quad(
                track,
                SOLID_FACE,
                0xFF000000,
                true,
                null,
                padding - width,
                height,
                0,
                0,
                1,
                endpoint + width,
                height,
                0,
                1,
                1,
                endpoint + width,
                height - width * 2,
                0,
                1,
                0,
                padding - width,
                height - width * 2,
                0,
                0,
                0);
        if (recipe.staticOnly() || !Float.isFinite(value)) return;
        var needle = new Matrix4d(track).translate(0, 0, -.002);
        float outline = width / 3, x = lerp(padding, endpoint, value);
        recipe.fan(
                needle,
                SOLID_FACE,
                0xFF000000,
                x - width - outline,
                height - width * 2 - outline,
                0,
                0,
                0,
                x - width - outline,
                height + outline,
                0,
                0,
                1,
                x + width + outline,
                height + outline,
                0,
                1,
                1,
                x + width + outline,
                height - width * 2 - outline,
                0,
                1,
                0,
                x,
                height - width * 3 - outline,
                0,
                0,
                0);
        recipe.fan(
                new Matrix4d(needle).translate(0, 0, -.002),
                GLOW,
                rgb(control.r / 255F, control.g / 255F * tint, control.b / 255F),
                x - width,
                height - width * 2,
                0,
                0,
                0,
                x - width,
                height,
                0,
                0,
                1,
                x + width,
                height,
                0,
                1,
                1,
                x + width,
                height - width * 2,
                0,
                1,
                0,
                x,
                height - width * 3,
                0,
                0,
                0);
    }

    private static Matrix4d verticalTick(
            InstrumentRecipe recipe, Matrix4d basis, InstrumentRecipe.Clip clip, int end) {
        var pose =
                pitch(new Matrix4d(basis).translate(0, 2.9, 0), 90)
                        .scale(.025)
                        .translate(0, -.5, 0);
        recipe.quad(
                pose,
                SOLID_FACE,
                0xFF000000,
                false,
                clip,
                end,
                1,
                0,
                0,
                1,
                22,
                1,
                0,
                1,
                1,
                22,
                0,
                0,
                1,
                0,
                end,
                0,
                0,
                0,
                0);
        return pose;
    }

    private static void verticalMeter(InstrumentRecipe recipe, MeterVertical control) {
        var base = at(recipe, control);
        part(recipe, VERTICAL_METER, base, SOLID_FACE, rgb(.1F, .1F, .1F), true, "Base");
        var clip = InstrumentRecipe.above(base);
        var needle = pivot(base, -1.75, -control.needleOffset * (360 / 32F));
        recipe.part(needle, SOLID_FACE, -1, true, clip, VERTICAL_METER.model(), "Needle");
        if (recipe.staticOnly() || !Float.isFinite(control.curAngle)) return;
        var face = pivot(needle, -1.75, control.curAngle);
        recipe.part(face, SOLID_FACE, -1, false, clip, VERTICAL_METER.model(), "Meter");
        for (int division = 0; division <= control.divisions; division++) {
            float ratio = division / (float) control.divisions;
            var tick =
                    pitch(
                            new Matrix4d(face).translate(0, -1.75, 0),
                            control.getAngleForRatio(ratio));
            if (control.subdivisions > 0 && division < control.divisions) {
                float increment = 1F / control.divisions / (control.subdivisions + 1);
                for (int minor = 1; minor <= control.subdivisions; minor++)
                    verticalTick(
                            recipe,
                            pitch(tick, control.getAngleForRatio(increment * minor + .5F)),
                            clip,
                            14);
            }
            var labelPose = verticalTick(recipe, tick, clip, 10);
            var label =
                    String.format(
                            "%01." + control.decimals + "f", lerp(control.min, control.max, ratio));
            recipe.text(
                    labelPose,
                    SOLID_FACE,
                    clip,
                    InstrumentRecipe.Face.CONTROL,
                    label,
                    12 - recipe.width(label, InstrumentRecipe.Face.CONTROL),
                    -7 / 2,
                    0);
        }
    }

    private static void ends(
            InstrumentRecipe recipe,
            Matrix4d pose,
            int index,
            int length,
            String member,
            int color) {
        if (index == 0) part(recipe, NIXIE, pose, SOLID_FACE, color, true, member);
        if (index == length - 1)
            part(recipe, NIXIE, yaw(pose, 180), SOLID_FACE, color, true, member);
    }

    private static void nixie(InstrumentRecipe recipe, NixieDisplay control) {
        for (int index = 0; index < control.length(); index++) {
            var pose = at(recipe, control.posX() + index, 0, control.posY());
            part(recipe, NIXIE, pose, SOLID_FACE, rgb(.1F, .1F, .1F), true, "Border");
            ends(recipe, pose, index, control.length(), "BorderLeft", rgb(.1F, .1F, .1F));
            ends(recipe, pose, index, control.length(), "Screws", rgb(.5F, .5F, .5F));
            part(recipe, NIXIE, pose, SOLID_FACE, rgb(.02F, .02F, .02F), true, "Inside");
            ends(recipe, pose, index, control.length(), "InsideLeft", rgb(.02F, .02F, .02F));
        }
        if (recipe.staticOnly()) return;
        var value = control.getVar(InstrumentValues.TEXT_VALUE).value();
        var glow = material(SOLID, InstrumentCanvas.Blend.ADDITIVE, true, true, true);
        var glass = material(SOLID, InstrumentCanvas.Blend.ALPHA, true, false, true);
        for (int index = 0; index < control.length(); index++) {
            var pose = at(recipe, control.posX() + index, 0, control.posY());
            var text = index < value.length() ? value.substring(index, index + 1) : "";
            var glyph =
                    pitch(pose, 90)
                            .translate(0, 0, .562)
                            .translate(0, -.1, 0)
                            .scale(1 / 6.4F)
                            .translate(
                                    -recipe.width(text, InstrumentRecipe.Face.UNICODE) / 2F + .5F,
                                    -7 / 2F,
                                    0);
            for (var layer : NIXIE_GLYPH)
                recipe.text(
                        layer.z() == 0
                                ? glyph
                                : new Matrix4d(glyph).translate(layer.x(), layer.y(), layer.z()),
                        glow,
                        null,
                        InstrumentRecipe.Face.UNICODE,
                        text,
                        0,
                        0,
                        layer.color());
            part(recipe, NIXIE, pose, glass, rgba(1, .462F, .076F, .2F), false, "Tube");
        }
    }

    private static void textIndicator(InstrumentRecipe recipe, TextIndicator control) {
        var pose = at(recipe, control).scale(1 / 1.5F);
        recipe.except(pose, SOLID_FACE, rgb(.29F, .29F, .29F), TEXT_INDICATOR.model(), "Plane.001");
        float offset = 20;
        part(
                recipe,
                TEXT_INDICATOR,
                pose,
                INDICATOR_LIGHT,
                rgb(
                        control.red / (255 + offset) * .25F + offset / 255,
                        control.green / (255 + offset) * .25F + offset / 255,
                        control.blue / (255 + offset) * .25F + offset / 255),
                true,
                "Plane.001");
        if (recipe.staticOnly()) return;
        offset = 80;
        var overlay = new Matrix4d(pose).translate(0, .001, 0);
        part(
                recipe,
                TEXT_INDICATOR,
                overlay,
                material(
                        INDICATOR_LIGHT.texture(),
                        InstrumentCanvas.Blend.ADDITIVE,
                        true,
                        true,
                        true),
                rgba(
                        control.red / (255 + offset) + offset / 255,
                        control.green / (255 + offset) + offset / 255,
                        control.blue / (255 + offset) + offset / 255,
                        (float) Math.pow((float) control.current / control.duration, .5)),
                false,
                "Plane.001");
        var text = pitch(new Matrix4d(overlay).translate(0, .376, 0).scale(.1), 90);
        double glyphScale = (1 / 1.5F) * .1D;
        var rectangle = renderFootprint(control).translated(-control.posX(), -control.posY());
        var clip =
                InstrumentRecipe.rectangle(
                        text,
                        (float) (rectangle.left() / glyphScale),
                        (float) (rectangle.top() / glyphScale),
                        (float) (rectangle.right() / glyphScale),
                        (float) (rectangle.bottom() / glyphScale),
                        false);
        recipe.text(
                text,
                INDICATOR_LIGHT,
                clip,
                InstrumentRecipe.Face.DEFAULT,
                control.text,
                -recipe.width(control.text, InstrumentRecipe.Face.DEFAULT) / 2,
                -7 / 2,
                0x4a4a4a);
    }
}
