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

package com.leafia.control.nodes.cursed;

import com.hbm.sound.ModSounds;
import com.leafia.control.ControlProvider;
import com.leafia.control.InputPort;
import com.leafia.control.NodeSystem;
import com.leafia.control.ValueType;
import com.leafia.control.nodes.NodeOptions;
import com.leafia.control.nodes.NodeOutput;
import com.leafia.control.types.DataValueFloat;
import com.leafia.sound.CursedSounds;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;

public class NodeSounder extends NodeOutput {
    public final InputPort<DataValueFloat> inVolume;
    public final InputPort<DataValueFloat> inPitch;

    private NodeSnd snd = NodeSnd.BUTTON_ACCEPT;

    public NodeSounder(float x, float y) {
        super(x, y);
        inVolume = input("Volume", ValueType.NUMBER, new DataValueFloat(0.5F));
        inPitch = input("Pitch", ValueType.NUMBER, new DataValueFloat(1));
        editorElements = 1;
        recalcSize();
    }

    public NodeSnd sound() {
        return snd;
    }

    public NodeSounder setSound(NodeSnd sound) {
        requireDetachedDefinition();
        Objects.requireNonNull(sound);
        if (snd != sound) {
            snd = sound;
            savedStateChanged();
        }
        return this;
    }

    @Override
    public String type() {
        return "sounder";
    }

    @Override
    public void readFromNBT(CompoundTag tag, NodeSystem system) {
        requireDetachedDefinition();
        snd = NodeOptions.read(tag, "sound", NodeSnd.class);
        super.readFromNBT(tag, system);
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag tag, NodeSystem system) {
        tag.putString("sound", snd.name());
        return super.writeToNBT(tag, system);
    }

    @Override
    public boolean doOutput(
            ControlProvider from,
            Map<String, NodeSystem> sendNodeMap,
            Map<String, BlockPos> links) {
        float volume = Mth.clamp(inVolume.read().value(), 0, 10);
        float pitch = Mth.clamp(inPitch.read().value(), 0.5F, 2);
        BlockPos position = from.getControlPos();
        from.getControlWorld()
                .playSound(
                        null,
                        position.getX() + 0.5,
                        position.getY() + 0.5,
                        position.getZ() + 0.5,
                        snd.sound.get(),
                        SoundSource.BLOCKS,
                        volume,
                        pitch);
        return true;
    }

    public enum NodeSnd {
        BUTTON_ACCEPT(() -> CursedSounds.BUTTON_ACCEPT.get()),
        BUTTON_DENY(() -> CursedSounds.BUTTON_DENY.get()),
        BUTTON(() -> CursedSounds.BUTTON.get()),
        CLICK_ACCEPT(() -> SoundEvents.UI_BUTTON_CLICK.value()),
        CLICK_INVALID(() -> CursedSounds.CLICK_INVALID.get()),
        KEYPAD(() -> CursedSounds.KEYPAD.get()),
        ARMED(() -> ModSounds.FSTBMB_START.get()),
        TIMER(() -> ModSounds.FSTBMB_PING.get()),
        BLEEP(() -> ModSounds.TECH_BLEEP.get()),
        POP(() -> ModSounds.TECH_BOOP.get()),
        SHUTDOWN(() -> ModSounds.RBMK_SHUTDOWN.get()),
        AZ_5(() -> CursedSounds.AZ_5.get());

        private final Supplier<SoundEvent> sound;

        NodeSnd(Supplier<SoundEvent> sound) {
            this.sound = sound;
        }

        public static NodeSnd getByName(String name) {
            for (NodeSnd sound : values()) if (sound.name().equals(name)) return sound;
            return null;
        }
    }
}
