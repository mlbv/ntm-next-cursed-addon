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

package com.leafia.control.controls;

import com.leafia.control.Control;
import com.leafia.control.ControlEvent;
import com.leafia.control.ControlPanel;
import com.leafia.control.ControlRegistry;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ControlInstruments {
    public static final List<String> CATEGORIES =
            List.of(
                    "Button",
                    "Switch",
                    "Slider",
                    "Knob",
                    "Dial",
                    "Display",
                    "Indicator",
                    "Meter",
                    "Label",
                    "RBMK Display",
                    "Graph",
                    "Lever");

    public static final List<Definition> ALL =
            List.of(
                    new Definition("button_push", "Push Button", "Button", ButtonPush::new),
                    new Definition(
                            "button_emergency_push",
                            "Emergency Push Button",
                            "Button",
                            ButtonEmergencyPush::new),
                    new Definition(
                            "button_encased_push",
                            "Encased Push Button",
                            "Button",
                            ButtonEncasedPush::new),
                    new Definition("switch_toggle", "Toggle Switch", "Switch", SwitchToggle::new),
                    new Definition(
                            "switch_rotary_toggle",
                            "Rotary Toggle Switch",
                            "Switch",
                            SwitchRotaryToggle::new),
                    new Definition(
                            "slider_vertical", "Vertical Slider", "Slider", SliderVertical::new),
                    new Definition("knob_control", "Control Knob", "Knob", KnobControl::new),
                    new Definition(
                            "display_7seg", "7-seg Display", "Display", DisplaySevenSeg::new),
                    new Definition("display_text", "Text Display", "Display", DisplayText::new),
                    new Definition("dial_square", "Square Dial", "Dial", DialSquare::new),
                    new Definition("dial_large", "Large Dial", "Dial", DialLarge::new),
                    new Definition(
                            "indicator_lamp", "Indicator Lamp", "Indicator", IndicatorLamp::new),
                    new Definition(
                            "indicator_lamp_rgb",
                            "Indicator Lamp (RGB)",
                            "Indicator",
                            IndicatorLampRGB::new),
                    new Definition("label", "Label", "Label", Label::new),
                    new Definition("leafia_nixie", "Nixie Tube", "Display", NixieDisplay::new),
                    new Definition("leafia_sbswitch", "Large Switch", "Switch", LargeSwitch::new),
                    new Definition("leafia_sbbutton", "Large Button", "Button", LargeButton::new),
                    new Definition(
                            "leafia_textindicator",
                            "Text Indicator",
                            "Indicator",
                            TextIndicator::new),
                    new Definition("leafia_rbmk", "RBMK Display", "RBMK Display", RBMKDisplay::new),
                    new Definition("leafia_graph", "Graph", "Graph", Graph::new),
                    new Definition(
                            "leafia_meter_h", "Horizontal Meter", "Meter", MeterHorizontal::new),
                    new Definition("leafia_meter_v", "Vertical Meter", "Meter", MeterVertical::new),
                    new Definition("leafia_drawing_box", "Boxed Label", "Label", Drawing::new),
                    new Definition(
                            "leafia_lever_h", "Horizontal Lever", "Lever", LeverHorizontal::new),
                    new Definition(
                            "leafia_lever_v", "Vertical Lever", "Lever", LeverVertical::new));

    private ControlInstruments() {}

    public static void register() {
        for (Definition definition : ALL)
            ControlRegistry.register(definition.id(), definition::create);
    }

    public static boolean populateDefaults(Control control) {
        if (!control.receiveNodeMap.isEmpty() || !control.sendNodeMap.isEmpty()) return false;
        Map<String, ControlEvent> events = new LinkedHashMap<>();
        for (String name : control.getOutEvents())
            events.putIfAbsent(name, ControlEvent.newEvent(name));
        for (String name : control.getInEvents())
            events.putIfAbsent(name, ControlEvent.newEvent(name));
        control.populateDefaultNodes(List.copyOf(events.values()));
        return !control.receiveNodeMap.isEmpty() || !control.sendNodeMap.isEmpty();
    }

    public record Definition(String id, String name, String category, Factory factory) {
        public Control create(ControlPanel panel) {
            return factory.create(name, id, panel);
        }
    }

    @FunctionalInterface
    public interface Factory {
        Control create(String name, String id, ControlPanel panel);
    }
}
