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

package com.leafia.neoforge.client;

import com.hbm.blocks.ModBlockEntities;
import com.hbm.client.render.BlockEntityShading;
import com.hbm.integration.recipeviewer.RecipePages;
import com.hbm.platform.Platform;
import com.hbm.render.loader.ObjMeshCache;
import com.leafia.Cursed;
import com.leafia.blockentity.machine.CursedWind;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.client.AMSGui;
import com.leafia.client.APRGui;
import com.leafia.client.AmatClient;
import com.leafia.client.CursedRBMKScreens;
import com.leafia.client.CursedZirnoxScreens;
import com.leafia.client.DigammaClientEffects;
import com.leafia.client.EndothermicAshesClient;
import com.leafia.client.FalloutFieldsClient;
import com.leafia.client.FluidBottleOverlaySource;
import com.leafia.client.PWRClient;
import com.leafia.client.RBMKJumpEffects;
import com.leafia.client.SeismicClientState;
import com.leafia.client.SeismicPresentation;
import com.leafia.client.SlopGui;
import com.leafia.client.TurbineClientEffects;
import com.leafia.client.gui.AdvisorScreen;
import com.leafia.client.gui.BroofScreen;
import com.leafia.client.gui.ControlPanelScreen;
import com.leafia.client.gui.ControlUpgradeScreen;
import com.leafia.client.gui.CoolantHeatexScreen;
import com.leafia.client.gui.CrateLabelScreen;
import com.leafia.client.gui.CustomNukeMissileScreen;
import com.leafia.client.gui.DfcCoreScreen;
import com.leafia.client.gui.DfcCreativeEmitterScreen;
import com.leafia.client.gui.DfcEmitterScreen;
import com.leafia.client.gui.DfcExchangerScreen;
import com.leafia.client.gui.DfcInjectorScreen;
import com.leafia.client.gui.DfcPulserScreen;
import com.leafia.client.gui.DfcReceiverScreen;
import com.leafia.client.gui.DfcStabilizerScreen;
import com.leafia.client.gui.ElevatorCabinScreen;
import com.leafia.client.gui.ElevatorFloorScreen;
import com.leafia.client.gui.ElevatorRadioScreen;
import com.leafia.client.gui.MixingVatScreen;
import com.leafia.client.gui.PWRTerminalScreen;
import com.leafia.client.gui.RackCrateScreen;
import com.leafia.client.gui.RegexFilterScreen;
import com.leafia.client.gui.SaltSeparatorScreen;
import com.leafia.client.gui.SolBlasterScreen;
import com.leafia.client.gui.TungstenCrateScreen;
import com.leafia.client.particle.SellacityCloudParticle;
import com.leafia.client.particle.TurbineSteamParticle;
import com.leafia.client.render.AMRifleClient;
import com.leafia.client.render.AMRifleLockHud;
import com.leafia.client.render.AMSRenderers;
import com.leafia.client.render.APRRenderers;
import com.leafia.client.render.AdvisorClient;
import com.leafia.client.render.BMPowerBoxRenderers;
import com.leafia.client.render.BroofRenderers;
import com.leafia.client.render.CatwalkRailingItemModel;
import com.leafia.client.render.ControlPanelRenderers;
import com.leafia.client.render.CoolantHeatexRenderers;
import com.leafia.client.render.CrateLabelRenderers;
import com.leafia.client.render.CursedBiomeFog;
import com.leafia.client.render.CursedDoorRenderTypes;
import com.leafia.client.render.CursedImmersionFog;
import com.leafia.client.render.CursedParticleRenderers;
import com.leafia.client.render.CursedTextRenderTypes;
import com.leafia.client.render.DebugBlackholeRenderTypes;
import com.leafia.client.render.DfcClientEffects;
import com.leafia.client.render.DfcParticleRenderers;
import com.leafia.client.render.DfcPostEffects;
import com.leafia.client.render.DfcRenderTypes;
import com.leafia.client.render.DfcRenderers;
import com.leafia.client.render.DfcTextureGlitch;
import com.leafia.client.render.DigammaPostEffects;
import com.leafia.client.render.ElevatorRenderers;
import com.leafia.client.render.FFRenderers;
import com.leafia.client.render.FabricationRenderers;
import com.leafia.client.render.FalloutWeatherRenderer;
import com.leafia.client.render.FluidControlsClient;
import com.leafia.client.render.FluorescentLightMeshes;
import com.leafia.client.render.FluorescentLightRenderers;
import com.leafia.client.render.FogOverrides;
import com.leafia.client.render.FuzzyRenderTypes;
import com.leafia.client.render.GlowingOneRenderer;
import com.leafia.client.render.HeatConsumerClient;
import com.leafia.client.render.LaserClient;
import com.leafia.client.render.LaserRenderers;
import com.leafia.client.render.LeafiaFuelRenderers;
import com.leafia.client.render.LeafiaTorexRenderTypes;
import com.leafia.client.render.LetterSignGlyphs;
import com.leafia.client.render.LetterSignRenderers;
import com.leafia.client.render.MixingVatRenderers;
import com.leafia.client.render.PWRFragmentRenderers;
import com.leafia.client.render.PWRGuiPipelines;
import com.leafia.client.render.PWRSpriteRepeats;
import com.leafia.client.render.PWRWreckRenderers;
import com.leafia.client.render.RBMKJumpParticleGroups;
import com.leafia.client.render.RBMKJumpRenderTypes;
import com.leafia.client.render.RBMKSmokeRenderers;
import com.leafia.client.render.RackRenderers;
import com.leafia.client.render.ReactorDoorItemModel;
import com.leafia.client.render.SPKRenderers;
import com.leafia.client.render.SeismicPlacementPreview;
import com.leafia.client.render.SellafieldSpriteSource;
import com.leafia.client.render.ShieldMeshes;
import com.leafia.client.render.ShieldTextures;
import com.leafia.client.render.SolBlasterMeshes;
import com.leafia.client.render.SolBlasterRenderers;
import com.leafia.client.render.SpinnyLightRenderers;
import com.leafia.client.render.TomBlackSphere;
import com.leafia.client.render.TomClientEffects;
import com.leafia.client.render.TomPostEffects;
import com.leafia.client.render.TurbineHighlights;
import com.leafia.client.render.TurbineItemModel;
import com.leafia.client.render.TurbineMeshes;
import com.leafia.client.render.WindTurbineRenderers;
import com.leafia.client.sound.ElevatorRadioAudio;
import com.leafia.entity.CursedEntities;
import com.leafia.handler.cataclysm.CataclysmClientState;
import com.leafia.hazard.CursedAdvisorWarnings;
import com.leafia.integration.recipeviewer.CursedDfcPage;
import com.leafia.integration.recipeviewer.CursedMachinePages;
import com.leafia.integration.recipeviewer.LeafiaRodPages;
import com.leafia.integration.recipeviewer.RTGBlastFurnacePage;
import com.leafia.integration.recipeviewer.SolBlasterPage;
import com.leafia.inventory.container.CursedMenus;
import com.leafia.items.food.FluidBottleItem;
import com.leafia.neoforge.fluid.CursedNeoForgePlacedFluidClient;
import com.leafia.particle.CursedParticles;
import com.leafia.particle.TurbineSteamOptions;
import com.leafia.world.SellafieldAppearance;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingIn;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.BlockTintSources;
import net.neoforged.neoforge.client.event.RegisterItemModelsEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterParticleGroupsEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import net.neoforged.neoforge.client.event.RegisterSpriteSourcesEvent;
import net.neoforged.neoforge.client.resources.VanillaClientListeners;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = Cursed.MOD_ID, dist = Dist.CLIENT)
public final class CursedNeoForgeClient {
    public CursedNeoForgeClient(IEventBus bus) {
        bus.addListener((RegisterKeyMappingsEvent event) -> event.register(LaserClient.POINT));
        bus.addListener(
                (RegisterParticleGroupsEvent event) ->
                        LaserRenderers.forEachGroup(event::register));
        bus.addListener(
                (RegisterParticleGroupsEvent event) ->
                        FabricationRenderers.forEachGroup(event::register));
        NeoForge.EVENT_BUS.addListener(
                (LoggingIn event) -> {
                    CursedAdvisorWarnings.clear();
                    CursedWind.clearClient();
                    DfcClientEffects.clear();
                    DigammaClientEffects.clear();
                    CataclysmClientState.clear();
                    TomClientEffects.clear();
                    ShieldTextures.reload();
                    TurbineHighlights.clear();
                    AMRifleClient.clear();
                    FalloutFieldsClient.clear();
                    ElevatorRadioAudio.clear();
                    LaserClient.clear();
                    SeismicClientState.clear();
                    SeismicPresentation.clear();
                });
        NeoForge.EVENT_BUS.addListener(
                (LoggingOut event) -> {
                    CursedAdvisorWarnings.clear();
                    CursedWind.clearClient();
                    DfcClientEffects.clear();
                    DigammaClientEffects.clear();
                    CataclysmClientState.clear();
                    TomClientEffects.clear();
                    ShieldTextures.reload();
                    TurbineHighlights.clear();
                    AMRifleClient.clear();
                    FalloutFieldsClient.clear();
                    ElevatorRadioAudio.clear();
                    LaserClient.clear();
                    SeismicClientState.clear();
                    SeismicPresentation.clear();
                });
        NeoForge.EVENT_BUS.addListener(
                (Post event) -> {
                    DfcClientEffects.tick();
                    DigammaClientEffects.tick();
                    TomClientEffects.tick();
                    LaserClient.tick();
                    SeismicPresentation.tick();
                });
        bus.addListener(
                (RegisterItemModelsEvent event) -> {
                    DfcRenderers.registerItemModel(event::register);
                    SpinnyLightRenderers.registerItemModel(event::register);
                    SPKRenderers.registerItemModel(event::register);
                    MixingVatRenderers.registerItemModel(event::register);
                    APRRenderers.registerItemModel(event::register);
                    FFRenderers.registerItemModels(event::register);
                    FluidControlsClient.registerItemModels(event::register);
                    LetterSignRenderers.registerItemModel(event::register);
                    PWRFragmentRenderers.registerItemModel(event::register);
                    SolBlasterRenderers.registerItemModels(event::register);
                    TurbineItemModel.registerItemModel(event::register);
                    BroofRenderers.registerItemModel(event::register);
                    ReactorDoorItemModel.register(event::register);
                    CatwalkRailingItemModel.register(event::register);
                    FluorescentLightRenderers.registerItemModel(event::register);
                    HeatConsumerClient.registerItemModel(event::register);
                    AMSRenderers.registerItemModel(event::register);
                    ElevatorRenderers.registerItemModel(event::register);
                    AdvisorClient.registerItemModel(event::register);
                    AMRifleClient.registerItemModel(event::register);
                    PWRWreckRenderers.initializeClient();
                    LeafiaFuelRenderers.registerItemModel(event::register);
                    SolBlasterRenderers.initializeClient();
                    TurbineClientEffects.register();
                });
        bus.addListener(CursedNeoForgePlacedFluidClient::register);
        bus.addListener(
                (RegisterSpriteSourcesEvent event) ->
                        event.register(
                                FluidBottleItem.OVERLAY_SOURCE,
                                FluidBottleOverlaySource.MAP_CODEC));
        bus.addListener(
                (RegisterSpriteSourcesEvent event) ->
                        event.register(
                                SellafieldAppearance.SPRITE_SOURCE,
                                SellafieldSpriteSource.MAP_CODEC));
        bus.addListener(
                (BlockTintSources event) -> FFRenderers.registerBlockTints(event::register));
        bus.addListener((BlockTintSources event) -> AmatClient.registerBlockTints(event::register));
        bus.addListener(
                (RegisterRenderPipelinesEvent event) -> {
                    ControlPanelRenderers.forEachPipeline(event::registerPipeline);
                    DfcRenderTypes.forEach(event::registerPipeline);
                    FabricationRenderers.forEachPipeline(event::registerPipeline);
                    DebugBlackholeRenderTypes.forEach(event::registerPipeline);
                    TomPostEffects.forEachPipeline(event::registerPipeline);
                    event.registerPipeline(DfcTextureGlitch.PIPELINE);
                    TomBlackSphere.forEachPipeline(event::registerPipeline);
                    event.registerPipeline(SeismicPlacementPreview.PIPELINE);
                    LeafiaTorexRenderTypes.forEach(event::registerPipeline);
                    DfcPostEffects.forEachPipeline(event::registerPipeline);
                    DigammaPostEffects.forEachPipeline(event::registerPipeline);
                    PWRSpriteRepeats.forEachPipeline(event::registerPipeline);
                    LeafiaFuelRenderers.forEachPipeline(event::registerPipeline);
                    RBMKJumpRenderTypes.forEachPipeline(event::registerPipeline);
                    PWRGuiPipelines.forEach(event::registerPipeline);
                    TurbineHighlights.pipelines(event::registerPipeline);
                    event.registerPipeline(AMRifleLockHud.PIPELINE);
                    FalloutWeatherRenderer.pipelines(event::registerPipeline);
                    SpinnyLightRenderers.forEachPipeline(event::registerPipeline);
                    MixingVatRenderers.forEachPipeline(event::registerPipeline);
                    APRRenderers.forEachPipeline(event::registerPipeline);
                    AMSRenderers.forEachPipeline(event::registerPipeline);
                    RBMKSmokeRenderers.forEachPipeline(event::registerPipeline);
                    ElevatorRenderers.forEachPipeline(event::registerPipeline);
                    CursedDoorRenderTypes.forEach(event::registerPipeline);
                    CursedTextRenderTypes.forEach(event::registerPipeline);
                    FuzzyRenderTypes.forEach(event::registerPipeline);
                });
        bus.addListener(
                (FMLClientSetupEvent event) ->
                        event.enqueueWork(
                                () -> {
                                    FogOverrides.register(CursedBiomeFog::select);
                                    CursedImmersionFog.init();
                                    ElevatorRenderers.initializeClient();
                                    PWRClient.initialize();
                                    FalloutFieldsClient.initialize();
                                    ControlUpgradeScreen.register();
                                    AdvisorClient.initialize();
                                    AMRifleClient.initialize();
                                    RecipePages.addon(new CursedDfcPage());
                                    RecipePages.addon(new SolBlasterPage());
                                    RTGBlastFurnacePage.register();
                                    LeafiaRodPages.register();
                                    CursedMachinePages.register();
                                }));
        bus.addListener(
                (RegisterMenuScreensEvent event) -> {
                    AMSGui.register(event::register);
                    SlopGui.register(event::register);
                    CursedRBMKScreens.register(event::register);
                    CursedZirnoxScreens.register(event::register);
                    APRGui.register(event::register);
                    HeatConsumerClient.registerScreens(event::register);
                    event.register(CursedMenus.COOLANT_HEATEX.get(), CoolantHeatexScreen::new);
                    FluidControlsClient.registerScreens(event::register);
                    event.register(CursedMenus.ADVISOR.get(), AdvisorScreen::new);
                    event.register(CursedMenus.LWR_TERMINAL.get(), PWRTerminalScreen::new);
                    event.register(CursedMenus.CONTROL_PANEL.get(), ControlPanelScreen::new);
                    event.register(CursedMenus.ELEVATOR_CABIN.get(), ElevatorCabinScreen::new);
                    event.register(CursedMenus.REGEX_FILTER.get(), RegexFilterScreen::new);
                    event.register(CursedMenus.ELEVATOR_FLOOR.get(), ElevatorFloorScreen::new);
                    event.register(CursedMenus.ELEVATOR_RADIO.get(), ElevatorRadioScreen::new);
                    event.register(CursedMenus.SOL_BLASTER.get(), SolBlasterScreen::new);
                    event.register(CursedMenus.DFC_CORE.get(), DfcCoreScreen::new);
                    event.register(CursedMenus.DFC_INJECTOR.get(), DfcInjectorScreen::new);
                    event.register(CursedMenus.DFC_EMITTER.get(), DfcEmitterScreen::new);
                    event.register(CursedMenus.DFC_RECEIVER.get(), DfcReceiverScreen::new);
                    event.register(CursedMenus.DFC_STABILIZER.get(), DfcStabilizerScreen::new);
                    event.register(CursedMenus.DFC_EXCHANGER.get(), DfcExchangerScreen::new);
                    event.register(CursedMenus.DFC_PULSER.get(), DfcPulserScreen::new);
                    event.register(
                            CursedMenus.DFC_CREATIVE_EMITTER.get(), DfcCreativeEmitterScreen::new);
                    event.register(CursedMenus.MIXINGVAT.get(), MixingVatScreen::new);
                    event.register(CursedMenus.SALT_SEPARATOR.get(), SaltSeparatorScreen::new);
                    event.register(CursedMenus.CRATE_LABEL.get(), CrateLabelScreen::new);
                    event.register(CursedMenus.CRATE_TUNGSTEN.get(), TungstenCrateScreen::new);
                    event.register(CursedMenus.RACK_CRATE.get(), RackCrateScreen::new);
                    event.register(CursedMenus.BROOF.get(), BroofScreen::new);
                    event.register(
                            CursedMenus.MISSILE_CUSTOMNUKE.get(), CustomNukeMissileScreen::new);
                });
        bus.addListener(
                (EntityRenderersEvent.RegisterRenderers event) -> {
                    BlockEntityShading.claim(Cursed.MOD_ID);
                    event.registerEntityRenderer(
                            CursedEntities.ENTITY_GLOWING_ONE.get(), GlowingOneRenderer::new);
                    event.registerEntityRenderer(
                            CursedEntities.ENTITY_ELEVATOR.get(), ElevatorRenderers.cabin());
                    event.registerEntityRenderer(
                            CursedEntities.ENTITY_COUNTERWEIGHT.get(), ElevatorRenderers.weight());
                    event.registerBlockEntityRenderer(
                            CursedBlockEntities.ELEVATOR_BUFFER.get(), ElevatorRenderers.buffer());
                    event.registerBlockEntityRenderer(
                            CursedBlockEntities.ELEVATOR_FLOOR.get(), ElevatorRenderers.floor());
                    event.registerBlockEntityRenderer(
                            CursedBlockEntities.APR_CORE.get(), APRRenderers.nativeRenderer());
                    event.registerBlockEntityRenderer(
                            CursedBlockEntities.AMS_BASE.get(), AMSRenderers.base());
                    event.registerBlockEntityRenderer(
                            CursedBlockEntities.AMS_EMITTER.get(), AMSRenderers.driver());
                    event.registerBlockEntityRenderer(
                            CursedBlockEntities.AMS_LIMITER.get(), AMSRenderers.driver());
                    event.registerBlockEntityRenderer(
                            CursedBlockEntities.CONTROL_PANEL.get(),
                            ControlPanelRenderers.nativeRenderer());
                    event.registerBlockEntityRenderer(
                            CursedBlockEntities.SOL_BLASTER.get(),
                            SolBlasterRenderers.nativeRenderer());
                    event.registerBlockEntityRenderer(
                            CursedBlockEntities.LETTER_SIGN.get(),
                            LetterSignRenderers.nativeRenderer());
                    event.registerBlockEntityRenderer(
                            CursedBlockEntities.MIXINGVAT.get(),
                            MixingVatRenderers.nativeRenderer());
                    event.registerBlockEntityRenderer(
                            CursedBlockEntities.COOLANT_HEATEX.get(),
                            CoolantHeatexRenderers.nativeRenderer());
                    event.registerBlockEntityRenderer(
                            CursedBlockEntities.SELLACITY_RACK.get(),
                            RackRenderers.nativeRenderer());
                    event.registerBlockEntityRenderer(
                            CursedBlockEntities.LIGHT_UNLIT.get(),
                            FluorescentLightRenderers.nativeRenderer());
                    event.registerBlockEntityRenderer(
                            CursedBlockEntities.LWRWRECK.get(), PWRWreckRenderers.nativeRenderer());
                    event.registerBlockEntityRenderer(
                            CursedBlockEntities.WIND_TURBINE_MEDIUM.get(),
                            WindTurbineRenderers.nativeRenderer());
                    event.registerBlockEntityRenderer(
                            CursedBlockEntities.SPINNY_LIGHT.get(),
                            SpinnyLightRenderers.nativeRenderer());
                    event.registerBlockEntityRenderer(
                            CursedBlockEntities.BM_POWER_BOX.get(),
                            BMPowerBoxRenderers.nativeRenderer());
                    event.registerBlockEntityRenderer(
                            CursedBlockEntities.SPK_CABLE.get(), SPKRenderers.nativeRenderer());
                    event.registerBlockEntityRenderer(
                            ModBlockEntities.CRATE_IRON.get(),
                            CrateLabelRenderers.nativeRenderer());
                    event.registerBlockEntityRenderer(
                            ModBlockEntities.CRATE_STEEL.get(),
                            CrateLabelRenderers.nativeRenderer());
                    event.registerBlockEntityRenderer(
                            ModBlockEntities.CRATE_DESH.get(),
                            CrateLabelRenderers.nativeRenderer());
                    event.registerBlockEntityRenderer(
                            ModBlockEntities.CRATE_HOT.get(), CrateLabelRenderers.nativeRenderer());
                });
        bus.addListener(
                (FMLClientSetupEvent event) ->
                        event.enqueueWork(
                                () -> {
                                    if (Platform.isModLoaded("crankshaft")) {
                                        ControlPanelRenderers.registerRetained();
                                        GlowingOneRenderer.registerRetained();
                                        LetterSignRenderers.registerRetained();
                                        SpinnyLightRenderers.registerRetained();
                                        BMPowerBoxRenderers.registerRetained();
                                        SPKRenderers.registerRetained();
                                        MixingVatRenderers.registerRetained();
                                        CoolantHeatexRenderers.registerRetained();
                                        APRRenderers.registerRetained();
                                        AMSRenderers.registerRetained();
                                        ElevatorRenderers.registerRetained();
                                        CrateLabelRenderers.registerRetained();
                                        RackRenderers.registerRetained();
                                        PWRWreckRenderers.registerRetained();
                                        SolBlasterRenderers.registerRetained();
                                        WindTurbineRenderers.registerRetained();
                                        FluorescentLightRenderers.registerRetained();
                                    }
                                }));
        bus.addListener(
                (RegisterParticleProvidersEvent event) -> {
                    event.registerSpriteSet(
                            CursedParticles.ACID_CLOUD.get(), SellacityCloudParticle.Provider::new);
                    event.registerSpecial(
                            CursedParticles.BALEFIRE.get(),
                            CursedParticleRenderers.balefireProvider());
                    event.registerSpriteSet(
                            TurbineSteamOptions.TYPE.get(), TurbineSteamParticle.Provider::new);
                    event.registerSpecial(
                            CursedParticles.BALEFIRE_LAVA.get(),
                            CursedParticleRenderers.balefireLavaProvider());
                    event.registerSpecial(
                            CursedParticles.FIRE_K.get(), CursedParticleRenderers.fireProvider());
                    event.registerSpecial(
                            CursedParticles.FIRE_LAVA_K.get(),
                            CursedParticleRenderers.fireLavaProvider());
                });
        bus.addListener(
                (RegisterParticleGroupsEvent event) -> {
                    CursedParticleRenderers.forEachGroup(event::register);
                    DfcParticleRenderers.forEachGroup(event::register);
                    EndothermicAshesClient.forEachGroup(event::register);
                    RBMKSmokeRenderers.forEachGroup(event::register);
                    RBMKJumpParticleGroups.forEachGroup(event::register);
                });
        bus.addListener(
                (AddClientReloadListenersEvent event) -> {
                    Identifier resources = Identifier.parse("leafia:instrument_resources");
                    event.addListener(
                            resources,
                            (ResourceManagerReloadListener)
                                    manager -> {
                                        ControlPanelRenderers.reload();
                                        SpinnyLightRenderers.reload();
                                        MixingVatRenderers.reload();
                                        CoolantHeatexRenderers.reload();
                                        SolBlasterMeshes.reload();
                                        FluorescentLightMeshes.reload();
                                        TurbineMeshes.reload();
                                        TurbineHighlights.reload();
                                        AMRifleClient.clear();
                                        ShieldMeshes.reload();
                                        RBMKJumpEffects.reload();
                                        TomPostEffects.close();
                                        TomBlackSphere.close();
                                    });
                    Identifier glyphs = Identifier.parse("leafia:letter_sign_font");
                    event.addListener(
                            glyphs,
                            (ResourceManagerReloadListener) manager -> LetterSignGlyphs.reload());
                    event.addDependency(VanillaClientListeners.FONTS, glyphs);
                    event.addDependency(ObjMeshCache.ID, resources);
                    event.addDependency(VanillaClientListeners.MODELS, resources);
                });
    }
}
