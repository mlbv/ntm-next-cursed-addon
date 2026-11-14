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

package com.leafia.client.gui;

import java.util.Locale;
import java.util.function.DoubleConsumer;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

final class PanelSlider extends AbstractSliderButton {
    private final String key;
    private final double minimum;
    private final double maximum;
    private final boolean integral;
    private final DoubleConsumer changed;

    PanelSlider(
            ControlPanelScreen screen,
            String key,
            int x,
            int y,
            int width,
            double minimum,
            double maximum,
            double initial,
            boolean integral,
            DoubleConsumer changed) {
        super(
                screen.left() + x,
                screen.top() + y,
                width,
                15,
                Component.empty(),
                (initial - minimum) / (maximum - minimum));
        this.key = key;
        this.minimum = minimum;
        this.maximum = maximum;
        this.integral = integral;
        this.changed = changed;
        updateMessage();
    }

    double number() {
        double result = minimum + value * (maximum - minimum);
        return integral ? Math.round(result) : result;
    }

    @Override
    protected void updateMessage() {
        setMessage(
                Component.translatable(
                        key,
                        integral
                                ? Long.toString(Math.round(number()))
                                : String.format(Locale.ROOT, "%.2f", number())));
    }

    @Override
    protected void applyValue() {
        changed.accept(number());
    }
}
