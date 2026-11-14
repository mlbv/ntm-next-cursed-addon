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

import com.leafia.sound.CursedSounds;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

public final class CursedEasterEggScreen extends Screen {
    private static final Identifier BEDROCK =
            Identifier.parse("leafia:textures/gui/title_bedrock.png");
    private final RandomSource random = RandomSource.create();
    private SoundInstance music;
    private int ticks;

    public CursedEasterEggScreen() {
        super(Component.translatable("splash.leafia.easter_egg"));
    }

    @Override
    protected void init() {
        if (music == null) {
            music =
                    new SimpleSoundInstance(
                            CursedSounds.EASTER_EGG.get().location(),
                            SoundSource.MASTER,
                            1,
                            1,
                            random,
                            true,
                            0,
                            SoundInstance.Attenuation.NONE,
                            0,
                            0,
                            0,
                            true);
            minecraft.getSoundManager().play(music);
        }
    }

    @Override
    public void removed() {
        if (music != null) minecraft.getSoundManager().stop(music);
        super.removed();
    }

    @Override
    public void tick() {
        if (++ticks >= 440) minecraft.gui.setScreen(null);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        return true;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractBackground(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partial) {
        for (int y = 0; y < height; y += 32)
            for (int x = 0; x < width; x += 32) {
                int w = Math.min(32, width - x), h = Math.min(32, height - y);
                graphics.blit(
                        RenderPipelines.GUI_TEXTURED,
                        BEDROCK,
                        x,
                        y,
                        0,
                        0,
                        w,
                        h,
                        w,
                        h,
                        32,
                        32,
                        0xff404040);
            }
    }

    @Override
    public void extractRenderState(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partial) {
        Component message = Component.translatable("splash.leafia.easter_egg");
        int length = font.width(message);
        for (int x = 0; x <= width / length; x++)
            for (int y = 0; y <= height / 10; y++)
                graphics.text(
                        font,
                        message,
                        x * length,
                        y * 10,
                        0xff000000 | ((100 + random.nextInt(156)) << 16),
                        false);
        Component countdown = Component.literal(Integer.toString((440 - ticks + 19) / 20));
        graphics.pose().pushMatrix();
        graphics.pose().translate(width / 2F, height / 2F);
        graphics.pose().scale(2F, 2F);
        graphics.pose().translate(-font.width(countdown) / 2F, -4F);
        graphics.pose().translate((float) random.nextGaussian(), (float) random.nextGaussian());
        graphics.text(font, countdown, 0, 0, 0xffff0000, true);
        graphics.pose().popMatrix();
    }
}
