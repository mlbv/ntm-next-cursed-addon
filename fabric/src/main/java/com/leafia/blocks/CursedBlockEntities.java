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

package com.leafia.blocks;

import com.hbm.blockentity.BlockEntityTicks;
import com.hbm.registration.Reg;
import com.leafia.Cursed;
import com.leafia.blockentity.CursedDoorBlockEntity;
import com.leafia.blockentity.DebugBlackholeBlockEntity;
import com.leafia.blockentity.DebugFluidSourceBlockEntity;
import com.leafia.blockentity.DebugFluidTankBlockEntity;
import com.leafia.blockentity.DebugVoiderBlockEntity;
import com.leafia.blockentity.FluorescentLightBlockEntity;
import com.leafia.blockentity.LetterSignBlockEntity;
import com.leafia.blockentity.ReactorDoorBlockEntity;
import com.leafia.blockentity.machine.BMPowerBoxBlockEntity;
import com.leafia.blockentity.machine.ControlPanelBlockEntity;
import com.leafia.blockentity.machine.CoolantHeatexBlockEntity;
import com.leafia.blockentity.machine.HPBoilerBlockEntity;
import com.leafia.blockentity.machine.MeteorDiverterBlockEntity;
import com.leafia.blockentity.machine.RTGBlastFurnaceBlockEntity;
import com.leafia.blockentity.machine.RTGHeaterBlockEntity;
import com.leafia.blockentity.machine.RegexFilterBlockEntity;
import com.leafia.blockentity.machine.SlopBlockEntity;
import com.leafia.blockentity.machine.SolBlasterBlockEntity;
import com.leafia.blockentity.machine.SpinnyLightBlockEntity;
import com.leafia.blockentity.machine.WindTurbineBlockEntity;
import com.leafia.blockentity.machine.ams.AMSBaseBlockEntity;
import com.leafia.blockentity.machine.ams.AMSDriverBlockEntity;
import com.leafia.blockentity.machine.apr.APRCoreBlockEntity;
import com.leafia.blockentity.machine.apr.APRFluidIOBlockEntity;
import com.leafia.blockentity.machine.apr.APRPowerOutletBlockEntity;
import com.leafia.blockentity.machine.dfc.CoreExchangerBlockEntity;
import com.leafia.blockentity.machine.dfc.CorePulserBlockEntity;
import com.leafia.blockentity.machine.dfc.CreativeEmitterBlockEntity;
import com.leafia.blockentity.machine.dfc.ReinforcedAbsorberBlockEntity;
import com.leafia.blockentity.machine.elevator.ElevatorBufferBlockEntity;
import com.leafia.blockentity.machine.elevator.ElevatorFloorBlockEntity;
import com.leafia.blockentity.machine.elevator.ElevatorPulleyBlockEntity;
import com.leafia.blockentity.machine.lftr.MSRArbitraryBlockEntity;
import com.leafia.blockentity.machine.lftr.MSRControlBlockEntity;
import com.leafia.blockentity.machine.lftr.MSREjectorBlockEntity;
import com.leafia.blockentity.machine.lftr.MSRElementBlockEntity;
import com.leafia.blockentity.machine.lftr.MSRPlugBlockEntity;
import com.leafia.blockentity.machine.lftr.MixingVatBlockEntity;
import com.leafia.blockentity.machine.lftr.SaltSeparatorBlockEntity;
import com.leafia.blockentity.machine.pwr.PWRComputerBlockEntity;
import com.leafia.blockentity.machine.pwr.PWRControlBlockEntity;
import com.leafia.blockentity.machine.pwr.PWRFuelBlockEntity;
import com.leafia.blockentity.machine.pwr.PWROccsBlockEntity;
import com.leafia.blockentity.machine.pwr.PWRPortBlockEntity;
import com.leafia.blockentity.machine.pwr.PWRTerminalBlockEntity;
import com.leafia.blockentity.machine.pwr.PWRWreckBlockEntity;
import com.leafia.blockentity.machine.pwr.RBMKSmokeBlockEntity;
import com.leafia.blockentity.machine.rbmk.CursedRealerSimBlockEntity;
import com.leafia.blockentity.machine.storage.BroofBlockEntity;
import com.leafia.blockentity.machine.storage.FFTankBlockEntity;
import com.leafia.blockentity.machine.storage.RackBlockEntity;
import com.leafia.blockentity.machine.turbine.TurbineComponentBlockEntity;
import com.leafia.blockentity.machine.turbine.TurbineCoreBlockEntity;
import com.leafia.blockentity.machine.turbine.TurbineFluidPortBlockEntity;
import com.leafia.blockentity.machine.turbine.TurbineFlywheelBlockEntity;
import com.leafia.blockentity.machine.turbine.TurbinePowerPortBlockEntity;
import com.leafia.blockentity.network.AmatChargerBlockEntity;
import com.leafia.blockentity.network.AmatDuctBlockEntity;
import com.leafia.blockentity.network.ControlTorchBlockEntity;
import com.leafia.blockentity.network.DuctGaugeBlockEntity;
import com.leafia.blockentity.network.DuctValveBlockEntity;
import com.leafia.blockentity.network.FFConverterBlockEntity;
import com.leafia.blockentity.network.FFDuctBlockEntity;
import com.leafia.blockentity.network.FFFilterBlockEntity;
import com.leafia.blockentity.network.FFPumpBlockEntity;
import com.leafia.blockentity.network.SPKCableBlockEntity;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class CursedBlockEntities {
    public static final Reg.BeHandle<WindTurbineBlockEntity> WIND_TURBINE_MEDIUM =
            (Cursed.REG.<WindTurbineBlockEntity>be(
                            "wind_turbine_medium",
                            () ->
                                    new BlockEntityType<>(
                                            WindTurbineBlockEntity::new,
                                            Set.of(CursedBlocks.WIND_TURBINE_MEDIUM.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER)
                    .ticksClientAt(BlockEntityTicks.CLIENT);

    public static final Reg.BeHandle<DebugFluidSourceBlockEntity> TEST_FF_SOURCE =
            (Cursed.REG.<DebugFluidSourceBlockEntity>be(
                            "test_ff_source",
                            () ->
                                    new BlockEntityType<>(
                                            DebugFluidSourceBlockEntity::new,
                                            Set.of(CursedBlocks.TEST_FF_SOURCE.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER)
                    .ticksClientAt(BlockEntityTicks.CLIENT);

    public static final Reg.BeHandle<DebugFluidTankBlockEntity> TEST_FF_TANK =
            (Cursed.REG.<DebugFluidTankBlockEntity>be(
                            "test_ff_tank",
                            () ->
                                    new BlockEntityType<>(
                                            DebugFluidTankBlockEntity::new,
                                            Set.of(CursedBlocks.TEST_FF_TANK.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER);

    public static final Reg.BeHandle<DebugBlackholeBlockEntity> TEST_BLACKHOLE_RENDER =
            (Cursed.REG.<DebugBlackholeBlockEntity>be(
                    "test_blackhole_render",
                    () ->
                            new BlockEntityType<>(
                                    DebugBlackholeBlockEntity::new,
                                    Set.of(CursedBlocks.TEST_BLACKHOLE_RENDER.get()))));

    public static final Reg.BeHandle<DebugVoiderBlockEntity> TEST_FLUID_VOIDER =
            (Cursed.REG.<DebugVoiderBlockEntity>be(
                            "test_fluid_voider",
                            () ->
                                    new BlockEntityType<>(
                                            DebugVoiderBlockEntity::new,
                                            Set.of(CursedBlocks.TEST_FLUID_VOIDER.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER);

    public static final Reg.BeHandle<MeteorDiverterBlockEntity> METEOR_DIVERTER =
            (Cursed.REG.<MeteorDiverterBlockEntity>be(
                            "meteor_diverter",
                            () ->
                                    new BlockEntityType<>(
                                            MeteorDiverterBlockEntity::new,
                                            Set.of(CursedBlocks.METEOR_DIVERTER.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER);

    public static final Reg.BeHandle<LetterSignBlockEntity> LETTER_SIGN =
            (Cursed.REG.<LetterSignBlockEntity>be(
                    "letter_sign",
                    () ->
                            new BlockEntityType<>(
                                    LetterSignBlockEntity::new,
                                    CursedBlocks.LETTER_SIGNS.stream()
                                            .map(Reg.Handle::get)
                                            .collect(Collectors.toUnmodifiableSet()))));

    public static final Reg.BeHandle<ControlPanelBlockEntity> CONTROL_PANEL =
            (Cursed.REG.<ControlPanelBlockEntity>be(
                            "control_panel",
                            () ->
                                    new BlockEntityType<>(
                                            ControlPanelBlockEntity::new,
                                            Set.of(CursedBlocks.CONTROL_PANEL_CUSTOM.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER);

    public static final Reg.BeHandle<ControlTorchBlockEntity> CONTROL_TORCH =
            (Cursed.REG.<ControlTorchBlockEntity>be(
                    "control_torch",
                    () ->
                            new BlockEntityType<>(
                                    ControlTorchBlockEntity::new,
                                    Set.of(CursedBlocks.CONTROL_TORCH_UNLIT.get()))));

    public static final Reg.BeHandle<SpinnyLightBlockEntity> SPINNY_LIGHT =
            (Cursed.REG.<SpinnyLightBlockEntity>be(
                    "spinny_light",
                    () ->
                            new BlockEntityType<>(
                                    SpinnyLightBlockEntity::new,
                                    Set.of(CursedBlocks.SPINNY_LIGHT.get()))));

    public static final Reg.BeHandle<BMPowerBoxBlockEntity> BM_POWER_BOX =
            (Cursed.REG.<BMPowerBoxBlockEntity>be(
                    "bm_power_box",
                    () ->
                            new BlockEntityType<>(
                                    BMPowerBoxBlockEntity::new,
                                    Set.of(CursedBlocks.BM_POWER_BOX.get()))));

    public static final Reg.BeHandle<SPKCableBlockEntity> SPK_CABLE =
            (Cursed.REG.<SPKCableBlockEntity>be(
                            "spk_cable",
                            () ->
                                    new BlockEntityType<>(
                                            SPKCableBlockEntity::new,
                                            Set.of(CursedBlocks.SPK_CABLE.get()))))
                    .ticksClientAt(BlockEntityTicks.CLIENT);

    public static final Reg.BeHandle<FFDuctBlockEntity> FF_DUCT =
            (Cursed.REG.<FFDuctBlockEntity>be(
                    "ff_duct",
                    () ->
                            new BlockEntityType<>(
                                    FFDuctBlockEntity::new,
                                    Set.of(
                                            CursedBlocks.FF_DUCT.get(),
                                            CursedBlocks.FF_DUCT_SOLID_SHIELDED.get()))));

    public static final Reg.BeHandle<FFPumpBlockEntity> FF_PUMP =
            (Cursed.REG.<FFPumpBlockEntity>be(
                            "ff_pump",
                            () ->
                                    new BlockEntityType<>(
                                            FFPumpBlockEntity::new,
                                            Set.of(CursedBlocks.FF_PUMP.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER);

    public static final Reg.BeHandle<FFConverterBlockEntity> FF_CONVERTER =
            (Cursed.REG.<FFConverterBlockEntity>be(
                            "ff_converter",
                            () ->
                                    new BlockEntityType<>(
                                            FFConverterBlockEntity::new,
                                            Set.of(CursedBlocks.FF_CONVERTER.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER);

    public static final Reg.BeHandle<FFFilterBlockEntity> FF_FILTER =
            (Cursed.REG.<FFFilterBlockEntity>be(
                            "ff_filter",
                            () ->
                                    new BlockEntityType<>(
                                            FFFilterBlockEntity::new,
                                            Set.of(CursedBlocks.FF_FILTER.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER);

    public static final Reg.BeHandle<AmatDuctBlockEntity> AMAT_DUCT =
            (Cursed.REG.<AmatDuctBlockEntity>be(
                            "amat_duct",
                            () ->
                                    new BlockEntityType<>(
                                            AmatDuctBlockEntity::new,
                                            Set.of(CursedBlocks.AMAT_DUCT.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER);

    public static final Reg.BeHandle<AmatChargerBlockEntity> AMAT_DUCT_CHARGER =
            (Cursed.REG.<AmatChargerBlockEntity>be(
                            "amat_duct_charger",
                            () ->
                                    new BlockEntityType<>(
                                            AmatChargerBlockEntity::new,
                                            Set.of(CursedBlocks.AMAT_DUCT_CHARGER.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER);

    public static final Reg.BeHandle<DuctGaugeBlockEntity> FLUID_DUCT_GAUGE =
            (Cursed.REG.<DuctGaugeBlockEntity>be(
                            "fluid_duct_gauge",
                            () ->
                                    new BlockEntityType<>(
                                            DuctGaugeBlockEntity::new,
                                            Set.of(CursedBlocks.FLUID_DUCT_GAUGE_MDL.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER)
                    .ticksClientAt(BlockEntityTicks.CLIENT);

    public static final Reg.BeHandle<DuctValveBlockEntity> FLUID_DUCT_VALVE =
            (Cursed.REG.<DuctValveBlockEntity>be(
                            "fluid_duct_valve",
                            () ->
                                    new BlockEntityType<>(
                                            DuctValveBlockEntity::new,
                                            Set.of(
                                                    CursedBlocks.FLUID_DUCT_VALVE_MDL.get(),
                                                    CursedBlocks.FLUID_DUCT_VALVE_MDL_RS.get()))))
                    .ticksClientAt(BlockEntityTicks.CLIENT);

    public static final Reg.BeHandle<SaltSeparatorBlockEntity> SALT_SEPARATOR =
            (Cursed.REG.<SaltSeparatorBlockEntity>be(
                            "salt_separator",
                            () ->
                                    new BlockEntityType<>(
                                            SaltSeparatorBlockEntity::new,
                                            Set.of(CursedBlocks.SALT_SEPARATOR.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER);

    public static final Reg.BeHandle<MSRElementBlockEntity> MSR_ELEMENT =
            (Cursed.REG.<MSRElementBlockEntity>be(
                            "msr_element",
                            () ->
                                    new BlockEntityType<>(
                                            MSRElementBlockEntity::new,
                                            Set.of(CursedBlocks.MSR_ELEMENT.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER);

    public static final Reg.BeHandle<MSRPlugBlockEntity> MSR_PLUG =
            (Cursed.REG.<MSRPlugBlockEntity>be(
                            "msr_plug",
                            () ->
                                    new BlockEntityType<>(
                                            MSRPlugBlockEntity::new,
                                            Set.of(CursedBlocks.MSR_PLUG.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER);

    public static final Reg.BeHandle<MSRControlBlockEntity> MSR_CONTROL =
            (Cursed.REG.<MSRControlBlockEntity>be(
                            "msr_control",
                            () ->
                                    new BlockEntityType<>(
                                            MSRControlBlockEntity::new,
                                            Set.of(CursedBlocks.MSR_CONTROL.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER);

    public static final Reg.BeHandle<MSRArbitraryBlockEntity> MSR_ARBITRARY =
            (Cursed.REG.<MSRArbitraryBlockEntity>be(
                            "msr_arbitrary",
                            () ->
                                    new BlockEntityType<>(
                                            MSRArbitraryBlockEntity::new,
                                            Set.of(CursedBlocks.MSR_ARBITRARY.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER);

    public static final Reg.BeHandle<MSREjectorBlockEntity> MSR_EJECTOR =
            (Cursed.REG.<MSREjectorBlockEntity>be(
                            "msr_ejector",
                            () ->
                                    new BlockEntityType<>(
                                            MSREjectorBlockEntity::new,
                                            Set.of(CursedBlocks.MSR_EJECTOR.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER);

    public static final Reg.BeHandle<MixingVatBlockEntity> MIXINGVAT =
            (Cursed.REG.<MixingVatBlockEntity>be(
                            "mixingvat",
                            () ->
                                    new BlockEntityType<>(
                                            MixingVatBlockEntity::new,
                                            Set.of(CursedBlocks.MIXINGVAT.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER)
                    .ticksClientAt(BlockEntityTicks.CLIENT);

    public static final Reg.BeHandle<FFTankBlockEntity> FF_TANK =
            (Cursed.REG.<FFTankBlockEntity>be(
                    "ff_tank",
                    () ->
                            new BlockEntityType<>(
                                    FFTankBlockEntity::new, Set.of(CursedBlocks.FF_TANK.get()))));

    public static final Reg.BeHandle<ReinforcedAbsorberBlockEntity> DFC_REINFORCED =
            (Cursed.REG.<ReinforcedAbsorberBlockEntity>be(
                            "dfc_reinforced",
                            () ->
                                    new BlockEntityType<>(
                                            ReinforcedAbsorberBlockEntity::new,
                                            Set.of(CursedBlocks.DFC_REINFORCED.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER)
                    .ticksClientAt(BlockEntityTicks.CLIENT);

    public static final Reg.BeHandle<CoreExchangerBlockEntity> DFC_EXCHANGER =
            (Cursed.REG.<CoreExchangerBlockEntity>be(
                            "dfc_exchanger",
                            () ->
                                    new BlockEntityType<>(
                                            CoreExchangerBlockEntity::new,
                                            Set.of(CursedBlocks.DFC_EXCHANGER.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER)
                    .ticksClientAt(BlockEntityTicks.CLIENT);

    public static final Reg.BeHandle<CreativeEmitterBlockEntity> DFC_CEMITTER =
            (Cursed.REG.<CreativeEmitterBlockEntity>be(
                            "dfc_cemitter",
                            () ->
                                    new BlockEntityType<>(
                                            CreativeEmitterBlockEntity::new,
                                            Set.of(CursedBlocks.DFC_CEMITTER.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER)
                    .ticksClientAt(BlockEntityTicks.CLIENT);

    public static final Reg.BeHandle<CorePulserBlockEntity> DFC_PULSER =
            (Cursed.REG.<CorePulserBlockEntity>be(
                            "dfc_pulser",
                            () ->
                                    new BlockEntityType<>(
                                            CorePulserBlockEntity::new,
                                            Set.of(CursedBlocks.DFC_PULSER.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER)
                    .ticksClientAt(BlockEntityTicks.CLIENT);

    public static final Reg.BeHandle<RackBlockEntity> SELLACITY_RACK =
            (Cursed.REG.<RackBlockEntity>be(
                    "sellacity_rack",
                    () ->
                            new BlockEntityType<>(
                                    RackBlockEntity::new,
                                    Set.of(CursedBlocks.SELLACITY_RACK.get()))));

    public static final Reg.BeHandle<BroofBlockEntity> BROOF =
            (Cursed.REG.<BroofBlockEntity>be(
                    "broof",
                    () ->
                            new BlockEntityType<>(
                                    BroofBlockEntity::new, Set.of(CursedBlocks.BROOF.get()))));

    public static final Reg.BeHandle<FluorescentLightBlockEntity> LIGHT_UNLIT =
            (Cursed.REG.<FluorescentLightBlockEntity>be(
                            "light_unlit",
                            () ->
                                    new BlockEntityType<>(
                                            FluorescentLightBlockEntity::new,
                                            Set.of(CursedBlocks.LIGHT_UNLIT.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER);

    public static final Reg.BeHandle<PWRWreckBlockEntity> LWRWRECK =
            (Cursed.REG.<PWRWreckBlockEntity>be(
                    "lwrwreck",
                    () ->
                            new BlockEntityType<>(
                                    PWRWreckBlockEntity::new,
                                    Set.of(
                                            CursedBlocks.LWRWRECK_STONE.get(),
                                            CursedBlocks.LWRWRECK_METAL.get()))));

    public static final Reg.BeHandle<SolBlasterBlockEntity> SOL_BLASTER =
            (Cursed.REG.<SolBlasterBlockEntity>be(
                            "sol_blaster",
                            () ->
                                    new BlockEntityType<>(
                                            SolBlasterBlockEntity::new,
                                            Set.of(CursedBlocks.SOL_BLASTER.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER)
                    .ticksClientAt(BlockEntityTicks.CLIENT);

    public static final Reg.BeHandle<APRCoreBlockEntity> APR_CORE =
            (Cursed.REG.<APRCoreBlockEntity>be(
                            "apr_core",
                            () ->
                                    new BlockEntityType<>(
                                            APRCoreBlockEntity::new,
                                            Set.of(CursedBlocks.APR_CORE.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER)
                    .ticksClientAt(BlockEntityTicks.CLIENT);

    public static final Reg.BeHandle<APRFluidIOBlockEntity> APR_PORT =
            (Cursed.REG.<APRFluidIOBlockEntity>be(
                            "apr_port",
                            () ->
                                    new BlockEntityType<>(
                                            APRFluidIOBlockEntity::new,
                                            Set.of(CursedBlocks.APR_PORT.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER);

    public static final Reg.BeHandle<APRPowerOutletBlockEntity> APR_OUTLET =
            (Cursed.REG.<APRPowerOutletBlockEntity>be(
                            "apr_outlet",
                            () ->
                                    new BlockEntityType<>(
                                            APRPowerOutletBlockEntity::new,
                                            Set.of(CursedBlocks.APR_OUTLET.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER);

    public static final Reg.BeHandle<CursedRealerSimBlockEntity> RBMK_REALERSIM =
            (Cursed.REG.<CursedRealerSimBlockEntity>be(
                            "rbmk_realersim",
                            () ->
                                    new BlockEntityType<>(
                                            CursedRealerSimBlockEntity::new,
                                            Set.of(
                                                    CursedBlocks.RBMK_ROD_REALERSIM.get(),
                                                    CursedBlocks.RBMK_ROD_REALERSIM_MOD.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER);

    public static final Reg.BeHandle<TurbineCoreBlockEntity> MODULAR_TURBINE_CORE =
            (Cursed.REG.<TurbineCoreBlockEntity>be(
                            "modular_turbine_core",
                            () ->
                                    new BlockEntityType<>(
                                            TurbineCoreBlockEntity::new,
                                            blocks(CursedBlocks.MODULAR_TURBINE_CORE))))
                    .ticksServerAt(BlockEntityTicks.SERVER)
                    .ticksClientAt(BlockEntityTicks.CLIENT);

    public static final Reg.BeHandle<TurbineComponentBlockEntity> MODULAR_TURBINE_COMPONENT =
            (Cursed.REG.<TurbineComponentBlockEntity>be(
                            "modular_turbine_component",
                            () ->
                                    new BlockEntityType<>(
                                            TurbineComponentBlockEntity::new,
                                            blocks(
                                                    CursedBlocks.MODULAR_TURBINE_SHAFT,
                                                    CursedBlocks.MODULAR_TURBINE_2X2_BLADES,
                                                    CursedBlocks.MODULAR_TURBINE_3X3_BLADES,
                                                    CursedBlocks.MODULAR_TURBINE_5X5_BLADES,
                                                    CursedBlocks.MODULAR_TURBINE_7X7_BLADES,
                                                    CursedBlocks.MODULAR_TURBINE_9X9_BLADES,
                                                    CursedBlocks.MODULAR_TURBINE_2X2_BLADES_GLASS,
                                                    CursedBlocks.MODULAR_TURBINE_3X3_BLADES_GLASS,
                                                    CursedBlocks.MODULAR_TURBINE_5X5_BLADES_GLASS,
                                                    CursedBlocks.MODULAR_TURBINE_7X7_BLADES_GLASS,
                                                    CursedBlocks.MODULAR_TURBINE_9X9_BLADES_GLASS,
                                                    CursedBlocks.MODULAR_TURBINE_2X2_BLADES_SMOOTH,
                                                    CursedBlocks.MODULAR_TURBINE_3X3_BLADES_SMOOTH,
                                                    CursedBlocks.MODULAR_TURBINE_5X5_BLADES_SMOOTH,
                                                    CursedBlocks.MODULAR_TURBINE_7X7_BLADES_SMOOTH,
                                                    CursedBlocks.MODULAR_TURBINE_9X9_BLADES_SMOOTH,
                                                    CursedBlocks
                                                            .MODULAR_TURBINE_2X2_BLADES_GLASS_SMOOTH,
                                                    CursedBlocks
                                                            .MODULAR_TURBINE_3X3_BLADES_GLASS_SMOOTH,
                                                    CursedBlocks
                                                            .MODULAR_TURBINE_5X5_BLADES_GLASS_SMOOTH,
                                                    CursedBlocks
                                                            .MODULAR_TURBINE_7X7_BLADES_GLASS_SMOOTH,
                                                    CursedBlocks
                                                            .MODULAR_TURBINE_9X9_BLADES_GLASS_SMOOTH,
                                                    CursedBlocks.MODULAR_TURBINE_3X3_SEPARATOR,
                                                    CursedBlocks.MODULAR_TURBINE_5X5_SEPARATOR,
                                                    CursedBlocks.MODULAR_TURBINE_7X7_SEPARATOR,
                                                    CursedBlocks.MODULAR_TURBINE_9X9_SEPARATOR,
                                                    CursedBlocks.MODULAR_TURBINE_3X3_GENERATOR))))
                    .ticksServerAt(BlockEntityTicks.SERVER)
                    .ticksClientAt(BlockEntityTicks.CLIENT);

    public static final Reg.BeHandle<TurbineFluidPortBlockEntity> MODULAR_TURBINE_FLUID_PORT =
            (Cursed.REG.<TurbineFluidPortBlockEntity>be(
                            "modular_turbine_fluid_port",
                            () ->
                                    new BlockEntityType<>(
                                            TurbineFluidPortBlockEntity::new,
                                            blocks(
                                                    CursedBlocks.MODULAR_TURBINE_3X3_PORT_TOP,
                                                    CursedBlocks.MODULAR_TURBINE_5X5_PORT_TOP,
                                                    CursedBlocks.MODULAR_TURBINE_7X7_PORT_TOP,
                                                    CursedBlocks.MODULAR_TURBINE_9X9_PORT_TOP,
                                                    CursedBlocks.MODULAR_TURBINE_3X3_PORT_SIDE,
                                                    CursedBlocks.MODULAR_TURBINE_5X5_PORT_SIDE,
                                                    CursedBlocks.MODULAR_TURBINE_7X7_PORT_SIDE,
                                                    CursedBlocks.MODULAR_TURBINE_9X9_PORT_SIDE,
                                                    CursedBlocks.MODULAR_TURBINE_3X3_PORT_INLINE,
                                                    CursedBlocks.MODULAR_TURBINE_5X5_PORT_INLINE,
                                                    CursedBlocks.MODULAR_TURBINE_7X7_PORT_INLINE,
                                                    CursedBlocks.MODULAR_TURBINE_9X9_PORT_INLINE))))
                    .ticksServerAt(BlockEntityTicks.SERVER)
                    .ticksClientAt(BlockEntityTicks.CLIENT);

    public static final Reg.BeHandle<TurbineFlywheelBlockEntity> MODULAR_TURBINE_FLYWHEEL =
            (Cursed.REG.<TurbineFlywheelBlockEntity>be(
                            "modular_turbine_flywheel",
                            () ->
                                    new BlockEntityType<>(
                                            TurbineFlywheelBlockEntity::new,
                                            blocks(
                                                    CursedBlocks.MODULAR_TURBINE_2X2_FLYWHEEL,
                                                    CursedBlocks.MODULAR_TURBINE_3X3_FLYWHEEL,
                                                    CursedBlocks.MODULAR_TURBINE_5X5_FLYWHEEL,
                                                    CursedBlocks.MODULAR_TURBINE_7X7_FLYWHEEL,
                                                    CursedBlocks.MODULAR_TURBINE_9X9_FLYWHEEL))))
                    .ticksServerAt(BlockEntityTicks.SERVER)
                    .ticksClientAt(BlockEntityTicks.CLIENT);

    public static final Reg.BeHandle<TurbinePowerPortBlockEntity> MODULAR_TURBINE_PORT =
            (Cursed.REG.<TurbinePowerPortBlockEntity>be(
                            "modular_turbine_port",
                            () ->
                                    new BlockEntityType<>(
                                            TurbinePowerPortBlockEntity::new,
                                            Set.of(CursedBlocks.MODULAR_TURBINE_PORT.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER);

    public static final Reg.BeHandle<RTGHeaterBlockEntity> HEATER_RT =
            (Cursed.REG.<RTGHeaterBlockEntity>be(
                            "heater_rt",
                            () ->
                                    new BlockEntityType<>(
                                            RTGHeaterBlockEntity::new,
                                            Set.of(CursedBlocks.HEATER_RT.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER);

    public static final Reg.BeHandle<HPBoilerBlockEntity> HP_BOILER =
            (Cursed.REG.<HPBoilerBlockEntity>be(
                            "hp_boiler",
                            () ->
                                    new BlockEntityType<>(
                                            HPBoilerBlockEntity::new,
                                            Set.of(CursedBlocks.HP_BOILER.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER)
                    .ticksClientAt(BlockEntityTicks.CLIENT);

    public static final Reg.BeHandle<CoolantHeatexBlockEntity> COOLANT_HEATEX =
            (Cursed.REG.<CoolantHeatexBlockEntity>be(
                            "coolant_heatex",
                            () ->
                                    new BlockEntityType<>(
                                            CoolantHeatexBlockEntity::new,
                                            Set.of(CursedBlocks.COOLANT_HEATEX.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER)
                    .ticksClientAt(BlockEntityTicks.CLIENT);

    public static final Reg.BeHandle<RTGBlastFurnaceBlockEntity> MACHINE_DIFURNACE_RTG =
            (Cursed.REG.<RTGBlastFurnaceBlockEntity>be(
                            "machine_difurnace_rtg",
                            () ->
                                    new BlockEntityType<>(
                                            RTGBlastFurnaceBlockEntity::new,
                                            Set.of(CursedBlocks.MACHINE_DIFURNACE_RTG.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER);

    public static final Reg.BeHandle<PWRPortBlockEntity> LWR_PORT =
            (Cursed.REG.<PWRPortBlockEntity>be(
                            "lwr_port",
                            () ->
                                    new BlockEntityType<>(
                                            PWRPortBlockEntity::new,
                                            Set.of(CursedBlocks.LWR_PORT.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER);

    public static final Reg.BeHandle<PWRFuelBlockEntity> LWR_ELEMENT =
            (Cursed.REG.<PWRFuelBlockEntity>be(
                            "lwr_element",
                            () ->
                                    new BlockEntityType<>(
                                            (position, state) ->
                                                    new PWRFuelBlockEntity(
                                                            CursedBlockEntities.LWR_ELEMENT.get(),
                                                            position,
                                                            state),
                                            Set.of(
                                                    CursedBlocks.LWR_ELEMENT.get(),
                                                    CursedBlocks.REACTOR_ELEMENT.get(),
                                                    CursedBlocks.REACTOR_ELEMENT_BLANK.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER)
                    .ticksClientAt(BlockEntityTicks.CLIENT);

    public static final Reg.BeHandle<PWRControlBlockEntity> LWR_CONTROL =
            (Cursed.REG.<PWRControlBlockEntity>be(
                            "lwr_control",
                            () ->
                                    new BlockEntityType<>(
                                            (position, state) ->
                                                    new PWRControlBlockEntity(
                                                            CursedBlockEntities.LWR_CONTROL.get(),
                                                            position,
                                                            state),
                                            Set.of(
                                                    CursedBlocks.LWR_CONTROL.get(),
                                                    CursedBlocks.REACTOR_CONTROL.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER)
                    .ticksClientAt(BlockEntityTicks.CLIENT);

    public static final Reg.BeHandle<PWRComputerBlockEntity> LWR_SIGNAL =
            (Cursed.REG.<PWRComputerBlockEntity>be(
                            "lwr_signal",
                            () ->
                                    new BlockEntityType<>(
                                            PWRComputerBlockEntity::new,
                                            Set.of(CursedBlocks.LWR_SIGNAL.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER);

    public static final Reg.BeHandle<PWROccsBlockEntity> LWR_OCCS =
            (Cursed.REG.<PWROccsBlockEntity>be(
                            "lwr_occs",
                            () ->
                                    new BlockEntityType<>(
                                            PWROccsBlockEntity::new,
                                            Set.of(
                                                    CursedBlocks.LWR_OCCS_IN.get(),
                                                    CursedBlocks.LWR_OCCS_OUT.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER);

    public static final Reg.BeHandle<PWRTerminalBlockEntity> LWR_TERMINAL =
            (Cursed.REG.<PWRTerminalBlockEntity>be(
                            "lwr_terminal",
                            () ->
                                    new BlockEntityType<>(
                                            PWRTerminalBlockEntity::new,
                                            Set.of(
                                                    CursedBlocks.LWR_TERMINAL.get(),
                                                    CursedBlocks.REACTOR_HATCH.get(),
                                                    CursedBlocks.REACTOR_HATCH_ALT.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER);

    public static final Reg.BeHandle<RBMKSmokeBlockEntity> PRIBRIS_SMOKE =
            (Cursed.REG.<RBMKSmokeBlockEntity>be(
                            "pribris_smoke",
                            () ->
                                    new BlockEntityType<>(
                                            RBMKSmokeBlockEntity::new,
                                            Set.of(CursedBlocks.PRIBRIS_SMOKE.get()))))
                    .ticksClientAt(BlockEntityTicks.CLIENT);

    public static final Reg.BeHandle<AMSBaseBlockEntity> AMS_BASE =
            (Cursed.REG.<AMSBaseBlockEntity>be(
                            "ams_base",
                            () ->
                                    new BlockEntityType<>(
                                            AMSBaseBlockEntity::new,
                                            Set.of(CursedBlocks.AMS_BASE.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER);

    public static final Reg.BeHandle<AMSDriverBlockEntity> AMS_EMITTER =
            (Cursed.REG.<AMSDriverBlockEntity>be(
                            "ams_emitter",
                            () ->
                                    new BlockEntityType<>(
                                            (position, state) ->
                                                    new AMSDriverBlockEntity(true, position, state),
                                            Set.of(CursedBlocks.AMS_EMITTER.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER);

    public static final Reg.BeHandle<AMSDriverBlockEntity> AMS_LIMITER =
            (Cursed.REG.<AMSDriverBlockEntity>be(
                            "ams_limiter",
                            () ->
                                    new BlockEntityType<>(
                                            (position, state) ->
                                                    new AMSDriverBlockEntity(
                                                            false, position, state),
                                            Set.of(CursedBlocks.AMS_LIMITER.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER);

    public static final Reg.BeHandle<SlopBlockEntity> SLOP_REACTOR =
            (Cursed.REG.<SlopBlockEntity>be(
                            "slop_reactor",
                            () ->
                                    new BlockEntityType<>(
                                            SlopBlockEntity::new,
                                            Set.of(CursedBlocks.SLOP_REACTOR.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER);

    public static final Reg.BeHandle<ElevatorPulleyBlockEntity> ELEVATOR_PULLEY =
            (Cursed.REG.<ElevatorPulleyBlockEntity>be(
                            "elevator_pulley",
                            () ->
                                    new BlockEntityType<>(
                                            ElevatorPulleyBlockEntity::new,
                                            Set.of(CursedBlocks.ELEVATOR_PULLEY.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER);

    public static final Reg.BeHandle<ElevatorBufferBlockEntity> ELEVATOR_BUFFER =
            (Cursed.REG.<ElevatorBufferBlockEntity>be(
                            "elevator_buffer",
                            () ->
                                    new BlockEntityType<>(
                                            ElevatorBufferBlockEntity::new,
                                            Set.of(CursedBlocks.ELEVATOR_BUFFER.get()))))
                    .ticksClientAt(BlockEntityTicks.CLIENT);

    public static final Reg.BeHandle<ElevatorFloorBlockEntity> ELEVATOR_FLOOR =
            (Cursed.REG.<ElevatorFloorBlockEntity>be(
                            "elevator_floor",
                            () ->
                                    new BlockEntityType<>(
                                            ElevatorFloorBlockEntity::new,
                                            Set.of(
                                                    CursedBlocks.ELEVATOR_S6FLOOR.get(),
                                                    CursedBlocks.ELEVATOR_SKYLIFTFLOOR.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER);

    public static final Reg.BeHandle<RegexFilterBlockEntity> REGEX_FILTER =
            (Cursed.REG.<RegexFilterBlockEntity>be(
                            "regex_filter",
                            () ->
                                    new BlockEntityType<>(
                                            RegexFilterBlockEntity::new,
                                            Set.of(CursedBlocks.REGEX_FILTER.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER);

    public static final Reg.BeHandle<ReactorDoorBlockEntity> REACTOR_DOOR =
            (Cursed.REG.<ReactorDoorBlockEntity>be(
                            "reactor_door",
                            () ->
                                    new BlockEntityType<>(
                                            ReactorDoorBlockEntity::new,
                                            Set.of(CursedBlocks.REACTOR_DOOR.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER_WITH_SOUND)
                    .ticksClientAt(BlockEntityTicks.CLIENT);

    public static final Reg.BeHandle<CursedDoorBlockEntity> DOOR =
            (Cursed.REG.<CursedDoorBlockEntity>be(
                            "door",
                            () ->
                                    new BlockEntityType<>(
                                            CursedDoorBlockEntity::new,
                                            Set.of(
                                                    CursedBlocks.CRIMSON_DOOR_SMALL.get(),
                                                    CursedBlocks.CRIMSON_DOOR_LARGE.get()))))
                    .ticksServerAt(BlockEntityTicks.SERVER_WITH_SOUND)
                    .ticksClientAt(BlockEntityTicks.CLIENT);

    private static Set<Block> blocks(Reg.Handle<? extends Block>... handles) {
        Set<Block> blocks = new HashSet<>();
        for (var handle : handles) blocks.add(handle.get());
        return blocks;
    }

    private CursedBlockEntities() {}
}
