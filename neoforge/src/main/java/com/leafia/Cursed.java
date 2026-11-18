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

package com.leafia;

import com.hbm.blocks.multiblock.MultiblockLayouts;
import com.hbm.explosion.SoliniumBlockConversion;
import com.hbm.registration.Reg;
import com.hbm.registration.Registrar;
import com.leafia.advancement.PWRAdvancements;
import com.leafia.blockentity.machine.CursedWind;
import com.leafia.blockentity.machine.apr.APRFailure;
import com.leafia.blockentity.machine.dfc.DfcClientTickers;
import com.leafia.blockentity.machine.dfc.DfcFieldLifecycle;
import com.leafia.blockentity.machine.dfc.DfcRuntimeData;
import com.leafia.blockentity.machine.rbmk.CursedRBMKEffects;
import com.leafia.blockentity.machine.turbine.ModularTurbines;
import com.leafia.blockentity.network.AmatGraph;
import com.leafia.blockentity.network.FFGraph;
import com.leafia.blockentity.network.SPKGraph;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.blocks.CursedBlocks;
import com.leafia.blocks.CursedCellBuckets;
import com.leafia.blocks.bomb.ChudContent;
import com.leafia.blocks.bomb.CustomNukeMissileContent;
import com.leafia.blocks.bomb.ThermonuclearAshContent;
import com.leafia.blocks.generic.CatwalkRailingContent;
import com.leafia.blocks.generic.CoriumContent;
import com.leafia.blocks.generic.CrimsonDoorContent;
import com.leafia.blocks.generic.CursedAsphalts;
import com.leafia.blocks.generic.CursedBuildingBlocks;
import com.leafia.blocks.generic.CursedDenseBuildingBlocks;
import com.leafia.blocks.generic.CursedDigammitite;
import com.leafia.blocks.generic.CursedReactorBuildingBlocks;
import com.leafia.blocks.generic.FluorescentLightContent;
import com.leafia.blocks.generic.GlowingOneContent;
import com.leafia.blocks.generic.LetterSignContent;
import com.leafia.blocks.generic.OilyCoalContent;
import com.leafia.blocks.generic.OilyCoalMining;
import com.leafia.blocks.generic.PinkDoorContent;
import com.leafia.blocks.generic.ReactorDoorContent;
import com.leafia.blocks.generic.ZetaliteContent;
import com.leafia.blocks.machine.AmspContent;
import com.leafia.blocks.machine.BMPowerBoxContent;
import com.leafia.blocks.machine.ControlPanelContent;
import com.leafia.blocks.machine.CoolantHeatexContent;
import com.leafia.blocks.machine.CursedZirnoxContent;
import com.leafia.blocks.machine.FabricationContent;
import com.leafia.blocks.machine.HeatConsumerContent;
import com.leafia.blocks.machine.MeteorDiverterContent;
import com.leafia.blocks.machine.RTGBlastFurnaceContent;
import com.leafia.blocks.machine.RegexFilterContent;
import com.leafia.blocks.machine.SlopContent;
import com.leafia.blocks.machine.SolBlasterContent;
import com.leafia.blocks.machine.WindTurbineContent;
import com.leafia.blocks.machine.ams.AMSContent;
import com.leafia.blocks.machine.apr.APRComponentContent;
import com.leafia.blocks.machine.apr.APRContent;
import com.leafia.blocks.machine.dfc.DfcContent;
import com.leafia.blocks.machine.elevator.ElevatorContent;
import com.leafia.blocks.machine.lftr.MSRContent;
import com.leafia.blocks.machine.lftr.MixingVatContent;
import com.leafia.blocks.machine.lftr.SaltSeparatorContent;
import com.leafia.blocks.machine.pwr.LeafiaFuelContent;
import com.leafia.blocks.machine.pwr.PWRBasicContent;
import com.leafia.blocks.machine.pwr.PWRBobbleContent;
import com.leafia.blocks.machine.pwr.PWRContent;
import com.leafia.blocks.machine.pwr.PWRControlContent;
import com.leafia.blocks.machine.pwr.PWRFuelContent;
import com.leafia.blocks.machine.pwr.PWRPeripheralContent;
import com.leafia.blocks.machine.pwr.PWRTerminalContent;
import com.leafia.blocks.machine.pwr.RBMKSmokeContent;
import com.leafia.blocks.machine.rbmk.CursedRealerSimContent;
import com.leafia.blocks.machine.storage.BroofContent;
import com.leafia.blocks.machine.storage.CrateLabelContent;
import com.leafia.blocks.machine.storage.FFTankContent;
import com.leafia.blocks.machine.storage.RackContent;
import com.leafia.blocks.network.AmatContent;
import com.leafia.blocks.network.ControlTorchContent;
import com.leafia.blocks.network.FFContent;
import com.leafia.blocks.network.FluidControlsContent;
import com.leafia.blocks.network.SPKContent;
import com.leafia.blocks.test.DebugContent;
import com.leafia.control.CEPhysicalControls;
import com.leafia.control.ControlEvent;
import com.leafia.control.controls.ControlInstruments;
import com.leafia.data.CursedExplosionData;
import com.leafia.data.CursedMachineData;
import com.leafia.data.CursedRecipeConditions;
import com.leafia.data.CursedWorldData;
import com.leafia.entity.CursedEntities;
import com.leafia.entity.effect.DigammaFallout;
import com.leafia.entity.effect.LeafiaTorexes;
import com.leafia.explosion.EndothermicExplosion;
import com.leafia.explosion.SoliniumTerrain;
import com.leafia.handler.cataclysm.Cataclysm;
import com.leafia.handler.fallout.FalloutFields;
import com.leafia.handler.seismic.SeismicWorldState;
import com.leafia.hazard.CursedHazards;
import com.leafia.inventory.container.APRMenus;
import com.leafia.inventory.container.CursedMenus;
import com.leafia.inventory.container.CursedRBMKMenus;
import com.leafia.inventory.container.DfcMenus;
import com.leafia.inventory.fluid.CursedFluids;
import com.leafia.inventory.fluid.CursedPlacedFluids;
import com.leafia.inventory.recipes.CursedDfcRecipes;
import com.leafia.items.CursedCloudCapsules;
import com.leafia.items.CursedDataComponents;
import com.leafia.items.CursedDenseBuildingItems;
import com.leafia.items.CursedDfcItems;
import com.leafia.items.CursedItems;
import com.leafia.items.CursedResourceItems;
import com.leafia.items.CursedSimpleItems;
import com.leafia.items.armor.RadGlassesItem;
import com.leafia.items.food.CursedFluidBottles;
import com.leafia.items.food.CursedMeltdownPills;
import com.leafia.items.machine.APRComponentItems;
import com.leafia.items.machine.ControlUpgradeItem;
import com.leafia.items.machine.CursedAPRItems;
import com.leafia.items.machine.CursedFissiumPellet;
import com.leafia.items.machine.DfcCrucifixes;
import com.leafia.items.machine.DfcFocusLenses;
import com.leafia.items.machine.DfcHardwareItems;
import com.leafia.items.machine.DfcItemProperties;
import com.leafia.items.machine.DfcShrapnelItems;
import com.leafia.items.machine.FuzzyContent;
import com.leafia.items.machine.PWRCreativeContents;
import com.leafia.items.machine.PWRDebrisItems;
import com.leafia.items.special.Advisor;
import com.leafia.items.tool.CursedLaserDetonator;
import com.leafia.items.weapon.AMRifleContent;
import com.leafia.items.weapon.AMRifleParts;
import com.leafia.items.weapon.grenade.CursedGrenades;
import com.leafia.packet.DfcCloudStatePayload;
import com.leafia.packet.DfcEffectsPayload;
import com.leafia.packet.DigammaEffectPayload;
import com.leafia.packet.EndothermicAshes;
import com.leafia.packet.FuzzyTankLearnPayload;
import com.leafia.packet.GeigerReportPayload;
import com.leafia.packet.OperatorShakePayload;
import com.leafia.packet.PWRPressurePayload;
import com.leafia.packet.PWRShakePayload;
import com.leafia.particle.CursedParticleEmitters;
import com.leafia.particle.CursedParticles;
import com.leafia.potion.CursedEffects;
import com.leafia.sound.APRSounds;
import com.leafia.sound.CursedSounds;
import com.leafia.world.CursedCraterAura;
import com.leafia.world.CursedWorldServerConfig;
import com.leafia.world.SellafieldAppearance;
import com.leafia.world.biome.SellacityBiomeSource;
import com.leafia.world.feature.SellacityRoadFeature;
import com.leafia.world.gen.PWRBunkerProcessor;
import com.leafia.world.gen.PWRSpaceshipProcessor;
import com.leafia.world.gen.sellacity.SellacityHeight;
import com.leafia.world.gen.sellacity.SellacityRoadHeight;

public final class Cursed {
    public static final String MOD_ID = "leafia";
    public static final Reg.Namespace REG = Reg.in(MOD_ID, Cursed.class);

    private Cursed() {}

    public static void register() {
        CursedCellBuckets.register();
        CursedMachineData.register();
        CursedRecipeConditions.add(
                "leafia_reflector_compat", CursedWorldServerConfig::reflectorCompat);
        MultiblockLayouts.addSource(Cursed.class, MOD_ID);
        load(CursedDataComponents.class);
        load(CursedSounds.class);
        load(CursedBlocks.class);
        load(CursedItems.class);
        load(CursedBlockEntities.class);
        load(CursedEntities.class);
        load(CursedMenus.class);
        load(SPKGraph.class);
        load(FFGraph.class);
        load(AmatGraph.class);
        CursedExplosionData.register();
        SoliniumBlockConversion.claim(SoliniumTerrain::transmute);
        CursedWorldData.register();
        DfcRuntimeData.register();
        DfcItemProperties.register();
        ControlEvent.init();
        CursedWind.register();
        WindTurbineContent.register();
        AmspContent.register();
        CursedSounds.init();
        GlowingOneContent.register();
        CursedCraterAura.register();
        SellafieldAppearance.register();
        Cataclysm.register();
        OperatorShakePayload.register();
        DigammaEffectPayload.register();
        CursedParticles.init();
        CursedParticleEmitters.register();
        ControlInstruments.register();
        CursedFluids.register();
        CursedPlacedFluids.register();
        DebugContent.register();
        LeafiaTorexes.register();
        DigammaFallout.register();
        FalloutFields.register();
        EndothermicExplosion.register();
        EndothermicAshes.register();
        CursedEffects.register();
        CursedMeltdownPills.register();
        CursedFluidBottles.register();
        CursedGrenades.register();
        CursedHazards.register();
        CursedBlocks.register();
        MeteorDiverterContent.register();
        CursedBuildingBlocks.register();
        CursedAsphalts.register();
        CursedSimpleItems.register();
        CoriumContent.register();
        ThermonuclearAshContent.register();
        CursedFissiumPellet.register();
        CursedLaserDetonator.register();
        GeigerReportPayload.register();
        CursedDenseBuildingItems.register();
        CursedDfcItems.register();
        CursedResourceItems.register();
        FuzzyTankLearnPayload.register();
        CursedCloudCapsules.register();
        ControlUpgradeItem.register();
        RadGlassesItem.register();
        Advisor.register();
        SellacityRoadHeight.register();
        SellacityRoadFeature.register();
        Registrar.registerBiomeSource("leafia:sellacity", SellacityBiomeSource.CODEC);
        Registrar.registerDensityFunctionType("leafia:sellacity_height", SellacityHeight.CODEC);
        CursedDenseBuildingBlocks.register();
        CursedDigammitite.register();
        OilyCoalContent.register();
        OilyCoalMining.register();
        CursedBlocks.cursedWasteRegister();
        ZetaliteContent.register();
        CursedBlocks.pwrFalloutRegister();
        LetterSignContent.register();
        CursedReactorBuildingBlocks.register();
        CatwalkRailingContent.register();
        ControlPanelContent.register();
        ControlTorchContent.register();
        CEPhysicalControls.register();
        BMPowerBoxContent.register();
        SPKContent.register();
        FFContent.register();
        AmatContent.register();
        FluidControlsContent.register();
        FuzzyContent.register();
        SaltSeparatorContent.register();
        MSRContent.register();
        MixingVatContent.register();
        FFTankContent.register();
        CursedDfcRecipes.register();
        DfcFocusLenses.register();
        DfcCrucifixes.register();
        DfcShrapnelItems.register();
        DfcHardwareItems.register();
        DfcContent.register();
        DfcMenus.register();
        DfcEffectsPayload.register();
        DfcFieldLifecycle.register();
        DfcCloudStatePayload.register();
        DfcClientTickers.register();
        FabricationContent.register();
        CrateLabelContent.register();
        RackContent.register();
        BroofContent.register();
        FluorescentLightContent.register();
        PWRDebrisItems.register();
        CursedAPRItems.register();
        APRComponentItems.register();
        APRComponentContent.register();
        SolBlasterContent.register();
        AMRifleParts.register();
        AMRifleContent.register();
        APRFailure.register();
        APRContent.register();
        APRMenus.register();
        APRSounds.register();
        CursedRealerSimContent.register();
        CursedRBMKMenus.register();
        CursedRBMKEffects.register();
        CursedZirnoxContent.register();
        ModularTurbines.register();
        LeafiaFuelContent.register();
        HeatConsumerContent.register();
        CoolantHeatexContent.register();
        RTGBlastFurnaceContent.register();
        PWRAdvancements.register();
        PWRBasicContent.register();
        PWRContent.register();
        PWRFuelContent.register();
        PWRControlContent.register();
        PWRPeripheralContent.register();
        PWRTerminalContent.register();
        PWRBobbleContent.register();
        PWRCreativeContents.register();
        RBMKSmokeContent.register();
        PWRShakePayload.register();
        PWRPressurePayload.register();
        AMSContent.register();
        SlopContent.register();
        ChudContent.register();
        CustomNukeMissileContent.register();
        PWRBunkerProcessor.register();
        PWRSpaceshipProcessor.register();
        SeismicWorldState.register();
        ElevatorContent.register();
        RegexFilterContent.register();
        ReactorDoorContent.register();
        CrimsonDoorContent.register();
        PinkDoorContent.register();
    }

    private static void load(Class<?> holder) {
        try {
            Class.forName(holder.getName(), true, holder.getClassLoader());
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("content holder is missing: " + holder.getName(), e);
        }
    }
}
