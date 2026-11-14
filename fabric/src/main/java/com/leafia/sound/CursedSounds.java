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

package com.leafia.sound;

import com.hbm.registration.Registrar;
import com.hbm.registration.RegistryHandle;
import com.hbm.sound.ModSounds;
import com.leafia.Cursed;
import java.util.List;
import net.minecraft.sounds.SoundEvent;

import static com.hbm.blocks.ModBlocks.*;

public final class CursedSounds {
    public static final RegistryHandle<SoundEvent> FOLKVANGR =
            Registrar.registerSound("leafia:weapon.nuke_folkvangr");

    public static final RegistryHandle<SoundEvent> MACHINE_EXPLODE =
            Registrar.registerSound("leafia:external.machineexplode");

    public static final RegistryHandle<SoundEvent> CORE_VS =
            Registrar.registerSound("leafia:block.kfc.vs");

    public static final RegistryHandle<SoundEvent> CORE_TW =
            Registrar.registerSound("leafia:block.kfc.tw");

    public static final RegistryHandle<SoundEvent> CORE_EOH =
            Registrar.registerSound("leafia:block.kfc.eoh");

    public static final RegistryHandle<SoundEvent> STARTUP =
            Registrar.registerSound("leafia:external.fuckingfortnite");

    public static final RegistryHandle<SoundEvent> CORE_GLITCH =
            Registrar.registerSound("leafia:external.glitch_alpha10302");

    public static final RegistryHandle<SoundEvent> CORE_THINGY =
            Registrar.registerSound("leafia:block.kfc.thingy");

    public static final RegistryHandle<SoundEvent> MELTDOWN =
            Registrar.registerSound("leafia:block.kfc.meltdown");

    public static final RegistryHandle<SoundEvent> EXPLODE =
            Registrar.registerSound("leafia:block.kfc.explode");

    public static final RegistryHandle<SoundEvent> SHOCK =
            Registrar.registerSound("leafia:external.mus_sfx_a_lithit");

    public static final RegistryHandle<SoundEvent> CRUCIFIX =
            Registrar.registerSound("leafia:external.lsplash.crucifix");

    public static final RegistryHandle<SoundEvent> CRUCIFIX_FAIL =
            Registrar.registerSound("leafia:external.lsplash.crucifix_fail");

    public static final RegistryHandle<SoundEvent> OVERLOAD =
            Registrar.registerSound("leafia:external.overload");

    public static final RegistryHandle<SoundEvent> LONG_EXPLOSION =
            Registrar.registerSound("leafia:external.longexplosion");

    public static final RegistryHandle<SoundEvent> ACTUAL_EXPLOSION =
            Registrar.registerSound("leafia:external.actualexplosion");

    public static final RegistryHandle<SoundEvent> LASER1_START =
            Registrar.registerSound("leafia:block.laser1.start");

    public static final RegistryHandle<SoundEvent> LASER1_LOOP =
            Registrar.registerSound("leafia:block.laser1.loop");

    public static final RegistryHandle<SoundEvent> LASER1_STOP =
            Registrar.registerSound("leafia:block.laser1.stop");

    public static final RegistryHandle<SoundEvent> LASER2_START =
            Registrar.registerSound("leafia:block.laser2.start");

    public static final RegistryHandle<SoundEvent> LASER2_LOOP =
            Registrar.registerSound("leafia:block.laser2.loop");

    public static final RegistryHandle<SoundEvent> LASER2_STOP =
            Registrar.registerSound("leafia:block.laser2.stop");

    public static final RegistryHandle<SoundEvent> PULSER_ACTIVE =
            Registrar.registerSound("leafia:misc.hsp_active");

    public static final RegistryHandle<SoundEvent> PULSER_IGNITE =
            Registrar.registerSound("leafia:misc.hsp_ignite");

    public static final RegistryHandle<SoundEvent> DETONATE =
            Registrar.registerSound("leafia:block.kfc.detonate");

    @SuppressWarnings("unchecked")
    public static final RegistryHandle<SoundEvent>[] GEIGER = new RegistryHandle[9];

    static {
        for (int i = 0; i < GEIGER.length; i++)
            GEIGER[i] = Registrar.registerSound(Cursed.MOD_ID + ":item.geiger" + (i + 1));
    }

    public static final RegistryHandle<SoundEvent> BUTTON_ACCEPT =
            Registrar.registerSound(Cursed.MOD_ID + ":block.buttonyes");

    public static final RegistryHandle<SoundEvent> BUTTON_DENY =
            Registrar.registerSound(Cursed.MOD_ID + ":block.buttonno");

    public static final RegistryHandle<SoundEvent> BUTTON =
            Registrar.registerSound(Cursed.MOD_ID + ":external.sbwallbutton");

    public static final RegistryHandle<SoundEvent> SWITCH =
            Registrar.registerSound(Cursed.MOD_ID + ":external.sbwallswitch");

    public static final RegistryHandle<SoundEvent> CLICK_INVALID =
            Registrar.registerSound(Cursed.MOD_ID + ":ui.button.invalid");

    public static final RegistryHandle<SoundEvent> KEYPAD =
            Registrar.registerSound(Cursed.MOD_ID + ":ui.button.keypad");

    public static final RegistryHandle<SoundEvent> AZ_5 =
            Registrar.registerSound(Cursed.MOD_ID + ":block.az5");

    public static final RegistryHandle<SoundEvent> RBMK_LID =
            Registrar.registerSound(Cursed.MOD_ID + ":block.rbmk_lid");

    public static final RegistryHandle<SoundEvent> POINTED =
            Registrar.registerSound(Cursed.MOD_ID + ":item.pointed");

    public static final RegistryHandle<SoundEvent> BLOOD_SPLAT =
            Registrar.registerSound(Cursed.MOD_ID + ":weapon.blood_splat");

    public static final RegistryHandle<SoundEvent> EASTER_EGG =
            Registrar.registerSound(Cursed.MOD_ID + ":music.bgm013_50");

    public static final RegistryHandle<SoundEvent> ARC_WELDER =
            Registrar.registerSound(Cursed.MOD_ID + ":external.arc_welder");

    public static final RegistryHandle<SoundEvent> ARC_WELDER_START =
            Registrar.registerSound(Cursed.MOD_ID + ":external.arc_welder_start");

    public static final RegistryHandle<SoundEvent> ARC_WELDER_STOP =
            Registrar.registerSound(Cursed.MOD_ID + ":external.arc_welder_stop");

    public static final RegistryHandle<SoundEvent> SOLDERING =
            Registrar.registerSound(Cursed.MOD_ID + ":external.crafting_tech1_part");

    public static final RegistryHandle<SoundEvent> CONTROL_START =
            Registrar.registerSound("leafia:external.pwrcontrolstart");

    public static final RegistryHandle<SoundEvent> CONTROL_LOOP =
            Registrar.registerSound("leafia:external.pwrcontrol");

    public static final RegistryHandle<SoundEvent> CONTROL_STOP =
            Registrar.registerSound("leafia:external.pwrcontrolstop");

    public static final RegistryHandle<SoundEvent> ELEMENT =
            Registrar.registerSound("leafia:external.pwrelement");

    public static final List<RegistryHandle<SoundEvent>> STRESS =
            List.of(
                    Registrar.registerSound("leafia:external.furnacestressed00"),
                    Registrar.registerSound("leafia:external.furnacestressed01"),
                    Registrar.registerSound("leafia:external.furnacestressed02"),
                    Registrar.registerSound("leafia:external.furnacestressed03"),
                    Registrar.registerSound("leafia:external.furnacestressed04"),
                    Registrar.registerSound("leafia:external.furnacestressed05"),
                    Registrar.registerSound("leafia:external.furnacestressed06"));

    public static final RegistryHandle<SoundEvent> AMBIENCE =
            Registrar.registerSound("leafia:external.sbmoon_surface");

    public static final RegistryHandle<SoundEvent> BEAT =
            Registrar.registerSound("leafia:external.eversionsong7cut");

    public static final RegistryHandle<SoundEvent> RECORD =
            Registrar.registerSound("leafia:music.wtf");

    public static final RegistryHandle<SoundEvent> STATIC =
            Registrar.registerSound("leafia:player.static");

    public static final RegistryHandle<SoundEvent> NUKE =
            Registrar.registerSound("leafia:weapon.nuke");

    public static final RegistryHandle<SoundEvent> NEAR =
            Registrar.registerSound("leafia:weapon.nuke_n");

    public static final RegistryHandle<SoundEvent> FAR =
            Registrar.registerSound("leafia:weapon.nuke_d");

    public static final RegistryHandle<SoundEvent> SMALL =
            Registrar.registerSound("leafia:weapon.nuke_s");

    public static final RegistryHandle<SoundEvent> MUKE =
            Registrar.registerSound("leafia:weapon.muke_explosion");

    public static final RegistryHandle<SoundEvent> ACTIVATE =
            Registrar.registerSound("leafia:item.advisor_activate");

    public static final RegistryHandle<SoundEvent> WARNING =
            Registrar.registerSound("leafia:item.advisor_warning");

    public static final RegistryHandle<SoundEvent> EXTERNAL_SBPICKORE =
            Registrar.registerSound("leafia:external.sbpickore");

    public static final RegistryHandle<SoundEvent> OPEN =
            Registrar.registerSound("leafia:external.reactor_door_open");

    public static final RegistryHandle<SoundEvent> CLOSE =
            Registrar.registerSound("leafia:external.reactor_door_close");

    public static final RegistryHandle<SoundEvent> CHARGE =
            Registrar.registerSound("leafia:weapon.am_rifle_charge");

    public static final RegistryHandle<SoundEvent> FIRE =
            Registrar.registerSound("leafia:weapon.am_rifle_fire");

    public static final RegistryHandle<SoundEvent> FAN =
            Registrar.registerSound("leafia:block.fan");

    public static final List<RegistryHandle<SoundEvent>> LOCK_SOUNDS =
            List.of(
                    Registrar.registerSound("leafia:weapon.lockon0"),
                    Registrar.registerSound("leafia:weapon.lockon1"),
                    Registrar.registerSound("leafia:weapon.lockon2"));

    public static final RegistryHandle<SoundEvent> TURBINE =
            Registrar.registerSound("leafia:external.modular_turbine");

    public static final RegistryHandle<SoundEvent> PIPE_STRESS =
            Registrar.registerSound("leafia:external.pipestressed");

    public static final RegistryHandle<SoundEvent> MACHINE_DESTROYED =
            Registrar.registerSound("leafia:external.machinedestroyed");

    public static final RegistryHandle<SoundEvent> S6_BEEP =
            Registrar.registerSound("leafia:elevators.s6beep");

    public static final RegistryHandle<SoundEvent> S6_BELL =
            Registrar.registerSound("leafia:elevators.s6bell");

    public static final RegistryHandle<SoundEvent> ELECTRONIC_PING =
            Registrar.registerSound("leafia:elevators.electronicpingshort");

    public static final RegistryHandle<SoundEvent> SKYLIFT_ARRIVE =
            Registrar.registerSound("leafia:elevators.skyliftarrive");

    public static final RegistryHandle<SoundEvent> LOCAL_FORECAST =
            Registrar.registerSound("leafia:music.incompetech.local_forecast");

    public static final RegistryHandle<SoundEvent> ELEVATOR_JAM =
            Registrar.registerSound("leafia:music.lsplash.elevator_jam.loop");

    public static final RegistryHandle<SoundEvent> ELEVATOR_JAM_END =
            Registrar.registerSound("leafia:music.lsplash.elevator_jam.end");

    public static final RegistryHandle<SoundEvent> HANDLE =
            Registrar.registerSound("leafia:external.reactor_door_handle");

    public static final RegistryHandle<SoundEvent> OPEN_START =
            Registrar.registerSound("leafia:external.scp_sl_gate_open.start");

    public static final RegistryHandle<SoundEvent> OPEN_END =
            Registrar.registerSound("leafia:external.scp_sl_gate_open.end");

    public static final RegistryHandle<SoundEvent> CLOSE_START =
            Registrar.registerSound("leafia:external.scp_sl_gate_close.start");

    public static final RegistryHandle<SoundEvent> CLOSE_END =
            Registrar.registerSound("leafia:external.scp_sl_gate_close.end");

    public static final RegistryHandle<SoundEvent> ZOMG_SHOOT =
            Registrar.registerSound("leafia:weapon.zomgshoot");

    private CursedSounds() {}

    public static void init() {
        System.arraycopy(GEIGER, 0, ModSounds.GEIGER, 0, ModSounds.GEIGER.length);
    }
}
