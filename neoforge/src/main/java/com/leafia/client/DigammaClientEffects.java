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

package com.leafia.client;

import com.hbm.extprop.LivingHazards;
import com.hbm.packet.PacketWire;
import com.hbm.util.GameTime;
import com.leafia.client.render.DigammaPostEffects;
import com.leafia.packet.DigammaActionPayload;
import com.leafia.sound.CursedSounds;
import com.leafia.world.CursedWorldClientConfig;
import com.leafia.world.biome.CursedBiomes;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import org.jspecify.annotations.Nullable;

public final class DigammaClientEffects {
    public record Message(Component text, float x, float y, float scale, float lifetime) {}

    private static final class TimedMessage {
        final Message message;
        float elapsed;
        float jitterX, jitterY;

        TimedMessage(Message message) {
            this.message = message;
        }
    }

    public static final class LevelState {
        private final List<TimedMessage> messages = new ArrayList<>();
        private long lastTick = Long.MIN_VALUE;
        private double ambienceVolume;
        private int beatTicks, vignetteTicks;
        private int noiseOffset;
        private double cameraOffset;
        private float dose, messageTimer, nextMessage = 5;
    }

    private static final Random RANDOM = new Random();
    private static @Nullable Ambience ambience;
    private static int staticTicks;

    private DigammaClientEffects() {}

    public static boolean inBiome() {
        var client = Minecraft.getInstance();
        return client.level != null
                && client.player != null
                && (CursedWorldClientConfig.schizoMode()
                        || client.level
                                .getBiome(client.player.blockPosition())
                                .is(CursedBiomes.DIGAMMA_CRATER));
    }

    public static void clear() {
        if (ambience != null) Minecraft.getInstance().getSoundManager().stop(ambience);
        ambience = null;
        DigammaPostEffects.close();
        staticTicks = 0;
        CursedWorldClientConfig.forced(false);
    }

    private static LevelState state(ClientLevel level) {
        return CursedClientLevel.of(level).leafia$digamma();
    }

    private static LevelState current() {
        return state(Minecraft.getInstance().level);
    }

    public static void tick() {
        var client = Minecraft.getInstance();
        var level = client.level;
        if (level == null || client.player == null) return;
        var state = state(level);
        if (!client.isPaused() && GameTime.ticks() != state.lastTick) {
            state.lastTick = GameTime.ticks();
            if (state.vignetteTicks > 0) state.vignetteTicks--;
            if (staticTicks > 0 && --staticTicks == 0) {
                CursedWorldClientConfig.forced(true);
                client.getSoundManager()
                        .play(
                                new SimpleSoundInstance(
                                        CursedSounds.RECORD.get().location(),
                                        SoundSource.MASTER,
                                        .25F,
                                        .7F,
                                        SoundInstance.createUnseededRandom(),
                                        false,
                                        0,
                                        SoundInstance.Attenuation.NONE,
                                        0,
                                        0,
                                        0,
                                        true));
            }
            if (!client.player.isSpectator()
                    && !client.player.isCreative()
                    && inBiome()
                    && client.player.getHealth() > 6
                    && level.getRandom().nextInt(30000) == 0
                    && client.options.getCameraType().isFirstPerson())
                PacketWire.sendToServer(
                        new DigammaActionPayload(
                                DigammaActionPayload.BACKSTAB,
                                0,
                                CursedWorldClientConfig.schizoMode()));
            if (inBiome()) {
                state.ambienceVolume = Math.min(state.ambienceVolume + .01, 1);
                if (++state.beatTicks >= 17) {
                    state.beatTicks = 0;
                    state.vignetteTicks = 10;
                    client.getSoundManager()
                            .play(
                                    new SimpleSoundInstance(
                                            CursedSounds.BEAT.get().location(),
                                            SoundSource.MASTER,
                                            .25F,
                                            1,
                                            SoundInstance.createUnseededRandom(),
                                            false,
                                            0,
                                            SoundInstance.Attenuation.NONE,
                                            0,
                                            0,
                                            0,
                                            true));
                }
            } else state.ambienceVolume = Math.max(state.ambienceVolume - .01, 0);
            state.dose = (float) Math.pow(LivingHazards.digamma(client.player) / 10, .666);
            for (var it = state.messages.iterator(); it.hasNext(); ) {
                var message = it.next();
                message.elapsed += .05F;
                if (message.elapsed > message.message.lifetime()) it.remove();
            }
            state.messageTimer += .05F;
            if (state.messageTimer >= state.nextMessage) {
                state.messageTimer = 0;
                state.nextMessage = RANDOM.nextFloat() * 3 + 1;
                if (RANDOM.nextFloat() + .1F < state.dose) {
                    var text = Component.translatable("gui.digamma_message." + RANDOM.nextInt(10));
                    float offset = RANDOM.nextFloat() - .5F;
                    state.messages.add(
                            new TimedMessage(
                                    new Message(
                                            text,
                                            .5F
                                                    + offset
                                                            * Math.max(
                                                                    0,
                                                                    1
                                                                            - text.getString()
                                                                                            .length()
                                                                                    / 60F),
                                            .1F + RANDOM.nextFloat() * .8F,
                                            1 + RANDOM.nextFloat(),
                                            5 + RANDOM.nextFloat() * 4)));
                }
            }
            for (var message : state.messages) {
                message.jitterX = RANDOM.nextFloat() * 4 - 2;
                message.jitterY = RANDOM.nextFloat() * 4 - 2;
            }
            state.cameraOffset =
                    state.dose <= .25F
                            ? 0
                            : RANDOM.nextGaussian() * ((state.dose - .25F) / .75F) * .065;
            if (staticTicks > 0) state.noiseOffset = level.getRandom().nextInt(1280);
        }
        if (state.ambienceVolume > 0) {
            if (ambience == null || ambience.isStopped()) ambience = new Ambience();
            ambience.setGain((float) state.ambienceVolume);
            if (!client.getSoundManager().isActive(ambience))
                client.getSoundManager().play(ambience);
        } else if (ambience != null) {
            client.getSoundManager().stop(ambience);
            ambience = null;
        }
    }

    public static float dose(ClientLevel level) {
        return state(level).dose;
    }

    public static int staticTicks() {
        return staticTicks;
    }

    public static float noiseOffset() {
        return current().noiseOffset / 2160F;
    }

    public static void force() {
        if (CursedWorldClientConfig.schizoMode()) return;
        var level = Minecraft.getInstance().level;
        Minecraft.getInstance()
                .getSoundManager()
                .play(
                        new SimpleSoundInstance(
                                CursedSounds.STATIC.get().location(),
                                SoundSource.MASTER,
                                .25F,
                                1,
                                SoundInstance.createUnseededRandom(),
                                false,
                                0,
                                SoundInstance.Attenuation.NONE,
                                0,
                                0,
                                0,
                                true));
        staticTicks = 5;
        state(level).noiseOffset = level.getRandom().nextInt(1280);
    }

    public static void backstab() {
        var client = Minecraft.getInstance();
        var player = client.player;
        if (player == null) return;
        float strength = .4F,
                yaw = player.getYRot() + client.level.getRandom().nextFloat() * 90 - 45;
        float x = (float) Math.sin(yaw / 180 * Math.PI),
                z = (float) -Math.cos(yaw / 180 * Math.PI),
                length = (float) Math.sqrt(x * x + z * z);
        var motion = player.getDeltaMovement();
        double y =
                player.onGround()
                        ? Math.min(motion.y / 2 + (double) strength, .4000000059604645D)
                        : motion.y;
        player.setDeltaMovement(
                motion.x / 2 - x / (double) length * (double) strength,
                y,
                motion.z / 2 - z / (double) length * (double) strength);
    }

    public static float vignetteAlpha(float partialTick) {
        int vignetteTicks = current().vignetteTicks;
        return vignetteTicks <= 0
                ? 0
                : (float) Math.sin((vignetteTicks - partialTick) / 10F * Math.PI) / 2.5F;
    }

    public static void extractMessages(GuiGraphicsExtractor graphics) {
        var font = Minecraft.getInstance().font;
        for (var timed : current().messages) {
            var message = timed.message;
            graphics.pose().pushMatrix();
            graphics.pose()
                    .translate(
                            graphics.guiWidth() * message.x() + timed.jitterX,
                            graphics.guiHeight() * message.y() + timed.jitterY);
            graphics.pose().scale(message.scale());
            graphics.pose().translate(-font.width(message.text()) / 2F, -font.lineHeight / 2F);
            graphics.text(font, message.text(), 0, 0, 0xFFFFFFFF, false);
            graphics.pose().popMatrix();
        }
    }

    public static double cameraJitter() {
        return current().cameraOffset;
    }

    private static final class Ambience extends AbstractTickableSoundInstance {
        Ambience() {
            super(CursedSounds.AMBIENCE.get(), SoundSource.AMBIENT, RandomSource.create());
            looping = true;
            relative = true;
            attenuation = SoundInstance.Attenuation.NONE;
        }

        void setGain(float gain) {
            volume = gain;
        }

        @Override
        public void tick() {}
    }
}
