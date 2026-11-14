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

package com.leafia.inventory.container;

import com.hbm.blockentity.machine.ReactorZirnoxBlockEntity;
import com.hbm.blockentity.machine.dfc.DfcChamberBlockEntity;
import com.hbm.blockentity.machine.dfc.DfcEmitterBlockEntity;
import com.hbm.blockentity.machine.dfc.DfcInjectorBlockEntity;
import com.hbm.blockentity.machine.dfc.DfcReceiverBlockEntity;
import com.hbm.blockentity.machine.dfc.DfcStabilizerBlockEntity;
import com.hbm.blockentity.machine.rbmk.RBMKControlAutoBlockEntity;
import com.hbm.blockentity.machine.storage.CrateBlockEntity;
import com.hbm.blockentity.machine.storage.CrateTungstenBlockEntity;
import com.hbm.inventory.BlockDataMenuType;
import com.hbm.inventory.BlockMenuType;
import com.hbm.registration.Registrar;
import com.hbm.registration.RegistryHandle;
import com.leafia.blockentity.machine.CoolantHeatexBlockEntity;
import com.leafia.blockentity.machine.HPBoilerBlockEntity;
import com.leafia.blockentity.machine.RTGBlastFurnaceBlockEntity;
import com.leafia.blockentity.machine.RTGHeaterBlockEntity;
import com.leafia.blockentity.machine.RegexFilterBlockEntity;
import com.leafia.blockentity.machine.SlopBlockEntity;
import com.leafia.blockentity.machine.SolBlasterBlockEntity;
import com.leafia.blockentity.machine.ams.AMSBaseBlockEntity;
import com.leafia.blockentity.machine.ams.AMSDriverBlockEntity;
import com.leafia.blockentity.machine.apr.APRCoreBlockEntity;
import com.leafia.blockentity.machine.dfc.CoreExchangerBlockEntity;
import com.leafia.blockentity.machine.dfc.CorePulserBlockEntity;
import com.leafia.blockentity.machine.dfc.CreativeEmitterBlockEntity;
import com.leafia.blockentity.machine.elevator.ElevatorFloorBlockEntity;
import com.leafia.blockentity.machine.lftr.MixingVatBlockEntity;
import com.leafia.blockentity.machine.lftr.SaltSeparatorBlockEntity;
import com.leafia.blockentity.machine.pwr.PWRTerminalBlockEntity;
import com.leafia.blockentity.machine.storage.BroofBlockEntity;
import com.leafia.blockentity.machine.storage.RackBlockEntity;
import com.leafia.blockentity.network.DuctGaugeBlockEntity;
import com.leafia.control.PanelMenuOpeningData;
import net.minecraft.core.Direction;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.inventory.MenuType;

import static com.hbm.blocks.ModBlocks.*;

public final class CursedMenus {
    public static final RegistryHandle<MenuType<AdvisorMenu>> ADVISOR =
            Registrar.registerMenu("leafia:advisor", AdvisorMenu::new);

    public static final RegistryHandle<MenuType<ControlPanelMenu>> CONTROL_PANEL =
            Registrar.registerDataMenu(
                    "leafia:control_panel",
                    ControlPanelMenu::fromOpeningData,
                    PanelMenuOpeningData.STREAM_CODEC);

    public static final RegistryHandle<MenuType<DuctGaugeMenu>> FLUID_DUCT_GAUGE =
            Registrar.registerBlockEntityMenu(
                    "leafia:fluid_duct_gauge", DuctGaugeBlockEntity.class);

    public static final RegistryHandle<MenuType<SaltSeparatorMenu>> SALT_SEPARATOR =
            Registrar.registerBlockEntityMenu(
                    "leafia:salt_separator", SaltSeparatorBlockEntity.class);

    public static final RegistryHandle<MenuType<MixingVatMenu>> MIXINGVAT =
            Registrar.registerBlockEntityMenu("leafia:mixingvat", MixingVatBlockEntity.class);

    public static final RegistryHandle<MenuType<DfcCoreMenu>> DFC_CORE =
            Registrar.registerBlockEntityMenu("leafia:dfc_core", DfcChamberBlockEntity.class);

    public static final RegistryHandle<MenuType<DfcInjectorMenu>> DFC_INJECTOR =
            Registrar.registerBlockEntityMenu("leafia:dfc_injector", DfcInjectorBlockEntity.class);

    public static final RegistryHandle<MenuType<DfcEmitterMenu>> DFC_EMITTER =
            Registrar.registerBlockEntityMenu("leafia:dfc_emitter", DfcEmitterBlockEntity.class);

    public static final RegistryHandle<MenuType<DfcReceiverMenu>> DFC_RECEIVER =
            Registrar.registerBlockEntityMenu("leafia:dfc_receiver", DfcReceiverBlockEntity.class);

    public static final RegistryHandle<MenuType<DfcStabilizerMenu>> DFC_STABILIZER =
            Registrar.registerBlockEntityMenu(
                    "leafia:dfc_stabilizer", DfcStabilizerBlockEntity.class);

    public static final RegistryHandle<MenuType<DfcExchangerMenu>> DFC_EXCHANGER =
            Registrar.registerBlockEntityMenu(
                    "leafia:dfc_exchanger", CoreExchangerBlockEntity.class);

    public static final RegistryHandle<MenuType<DfcPulserMenu>> DFC_PULSER =
            Registrar.registerBlockEntityMenu("leafia:dfc_pulser", CorePulserBlockEntity.class);

    public static final RegistryHandle<MenuType<DfcCreativeEmitterMenu>> DFC_CREATIVE_EMITTER =
            Registrar.registerBlockEntityMenu(
                    "leafia:dfc_creative_emitter", CreativeEmitterBlockEntity.class);

    public static final BlockDataMenuType<CrateBlockEntity, CrateLabelMenu, Direction> CRATE_LABEL =
            Registrar.registerBlockEntityMenu(
                    "leafia:crate_label",
                    CrateBlockEntity.class,
                    Direction.STREAM_CODEC,
                    CrateLabelMenu::new);

    public static final RegistryHandle<MenuType<TungstenCrateMenu>> CRATE_TUNGSTEN =
            Registrar.registerBlockEntityMenu(
                    "leafia:crate_tungsten", CrateTungstenBlockEntity.class);

    public static final BlockDataMenuType<RackBlockEntity, RackCrateMenu, Integer> RACK_CRATE =
            Registrar.registerBlockEntityMenu(
                    "leafia:rack_crate",
                    RackBlockEntity.class,
                    ByteBufCodecs.VAR_INT,
                    (id, inventory, rack, index) -> rack.crateMenu(id, inventory, index));

    public static final RegistryHandle<MenuType<BroofMenu>> BROOF =
            Registrar.registerBlockEntityMenu("leafia:broof", BroofBlockEntity.class);

    public static final RegistryHandle<MenuType<SolBlasterMenu>> SOL_BLASTER =
            Registrar.registerBlockEntityMenu("leafia:sol_blaster", SolBlasterBlockEntity.class);

    public static final BlockMenuType<APRCoreBlockEntity, APRConfigurationMenu> APR_CONFIGURATION =
            Registrar.registerBlockEntityMenu(
                    "leafia:apr_configuration",
                    APRCoreBlockEntity.class,
                    APRConfigurationMenu::new);

    public static final BlockMenuType<APRCoreBlockEntity, APRMainMenu> APR_MAIN =
            Registrar.registerBlockEntityMenu(
                    "leafia:apr_main", APRCoreBlockEntity.class, APRMainMenu::new);

    public static final RegistryHandle<MenuType<CursedRBMKAutoMenu>> RBMK_CONTROL_AUTO =
            Registrar.registerBlockEntityMenu(
                    "leafia:rbmk_control_auto", RBMKControlAutoBlockEntity.class);

    public static final RegistryHandle<MenuType<CursedZirnoxMenu>> ZIRNOX =
            Registrar.registerBlockEntityMenu("leafia:zirnox", ReactorZirnoxBlockEntity.class);

    public static final RegistryHandle<MenuType<RTGHeaterMenu>> HEATER_RT =
            Registrar.registerBlockEntityMenu("leafia:heater_rt", RTGHeaterBlockEntity.class);

    public static final RegistryHandle<MenuType<HPBoilerMenu>> HP_BOILER =
            Registrar.registerBlockEntityMenu("leafia:hp_boiler", HPBoilerBlockEntity.class);

    public static final RegistryHandle<MenuType<CoolantHeatexMenu>> COOLANT_HEATEX =
            Registrar.registerBlockEntityMenu(
                    "leafia:coolant_heatex", CoolantHeatexBlockEntity.class);

    public static final RegistryHandle<MenuType<RTGBlastFurnaceMenu>> MACHINE_DIFURNACE_RTG =
            Registrar.registerBlockEntityMenu(
                    "leafia:machine_difurnace_rtg", RTGBlastFurnaceBlockEntity.class);

    public static final BlockDataMenuType<PWRTerminalBlockEntity, PWRTerminalMenu, Integer>
            LWR_TERMINAL =
                    Registrar.registerBlockEntityMenu(
                            "leafia:lwr_terminal",
                            PWRTerminalBlockEntity.class,
                            ByteBufCodecs.VAR_INT,
                            (id, inventory, terminal, generation) ->
                                    terminal.menu(id, inventory, generation));

    public static final RegistryHandle<MenuType<AMSBaseMenu>> AMS_BASE =
            Registrar.registerBlockEntityMenu("leafia:ams_base", AMSBaseBlockEntity.class);

    public static final RegistryHandle<MenuType<AMSDriverMenu>> AMS_DRIVER =
            Registrar.registerBlockEntityMenu("leafia:ams_driver", AMSDriverBlockEntity.class);

    public static final RegistryHandle<MenuType<SlopMenu>> SLOP_REACTOR =
            Registrar.registerBlockEntityMenu("leafia:slop_reactor", SlopBlockEntity.class);

    public static final RegistryHandle<MenuType<CustomNukeMissileMenu>> MISSILE_CUSTOMNUKE =
            Registrar.registerMenu("leafia:missile_customnuke", CustomNukeMissileMenu::new);

    public static final RegistryHandle<MenuType<ElevatorCabinMenu>> ELEVATOR_CABIN =
            Registrar.registerMenu("leafia:elevator_cabin", ElevatorCabinMenu::new);

    public static final RegistryHandle<MenuType<ElevatorFloorMenu>> ELEVATOR_FLOOR =
            Registrar.registerBlockEntityMenu(
                    "leafia:elevator_floor", ElevatorFloorBlockEntity.class);

    public static final RegistryHandle<MenuType<ElevatorRadioMenu>> ELEVATOR_RADIO =
            Registrar.registerMenu("leafia:elevator_radio", ElevatorRadioMenu::new);

    public static final RegistryHandle<MenuType<RegexFilterMenu>> REGEX_FILTER =
            Registrar.registerBlockEntityMenu("leafia:regex_filter", RegexFilterBlockEntity.class);

    private CursedMenus() {}
}
