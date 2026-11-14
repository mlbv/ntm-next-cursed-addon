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

package com.leafia.fabric.client;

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
import com.leafia.client.model.BaleoniteModel;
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
import com.leafia.client.render.DfcRenderers;
import com.leafia.client.render.DfcTextureGlitch;
import com.leafia.client.render.ElevatorRenderers;
import com.leafia.client.render.FFRenderers;
import com.leafia.client.render.FabricationRenderers;
import com.leafia.client.render.FalloutWeatherRenderer;
import com.leafia.client.render.FluidControlsClient;
import com.leafia.client.render.FluorescentLightMeshes;
import com.leafia.client.render.FluorescentLightRenderers;
import com.leafia.client.render.FogOverrides;
import com.leafia.client.render.GlowingOneRenderer;
import com.leafia.client.render.HeatConsumerClient;
import com.leafia.client.render.LaserClient;
import com.leafia.client.render.LaserRenderers;
import com.leafia.client.render.LeafiaFuelRenderers;
import com.leafia.client.render.LetterSignGlyphs;
import com.leafia.client.render.LetterSignRenderers;
import com.leafia.client.render.MixingVatRenderers;
import com.leafia.client.render.PWRFragmentRenderers;
import com.leafia.client.render.PWRGuiPipelines;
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
import com.leafia.fabric.fluid.CursedFabricPlacedFluidClient;
import com.leafia.handler.cataclysm.CataclysmClientState;
import com.leafia.hazard.CursedAdvisorWarnings;
import com.leafia.integration.recipeviewer.CursedDfcPage;
import com.leafia.integration.recipeviewer.CursedMachinePages;
import com.leafia.integration.recipeviewer.LeafiaRodPages;
import com.leafia.integration.recipeviewer.RTGBlastFurnacePage;
import com.leafia.integration.recipeviewer.SolBlasterPage;
import com.leafia.inventory.container.CursedMenus;
import com.leafia.items.food.FluidBottleItem;
import com.leafia.particle.CursedParticles;
import com.leafia.particle.TurbineSteamOptions;
import com.leafia.world.SellafieldAppearance;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.particle.v1.ParticleGroupRegistry;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.SpriteSourceRegistry;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.reloader.ResourceReloaderKeys.Client;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.item.ItemModels;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;

public final class CursedFabricClient implements ClientModInitializer {
    private static void clearConnectionEffects() {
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
    }

    @Override
    public void onInitializeClient() {
        KeyMappingHelper.registerKeyMapping(LaserClient.POINT);
        LaserRenderers.forEachGroup(ParticleGroupRegistry::register);
        FabricationRenderers.forEachPipeline(RenderPipelines::register);
        DebugBlackholeRenderTypes.forEach(RenderPipelines::register);
        TomPostEffects.forEachPipeline(RenderPipelines::register);
        RenderPipelines.register(DfcTextureGlitch.PIPELINE);
        TomBlackSphere.forEachPipeline(RenderPipelines::register);
        RenderPipelines.register(SeismicPlacementPreview.PIPELINE);
        EntityRendererRegistry.register(
                CursedEntities.ENTITY_GLOWING_ONE.get(), GlowingOneRenderer::new);
        ElevatorRenderers.initializeClient();
        ElevatorRenderers.forEachPipeline(RenderPipelines::register);
        CursedDoorRenderTypes.forEach(RenderPipelines::register);
        CursedTextRenderTypes.forEach(RenderPipelines::register);
        BaleoniteModel.FACTORY = FabricBaleoniteModel::new;
        ClientPlayConnectionEvents.INIT.register(
                (listener, client) -> client.execute(CursedFabricClient::clearConnectionEffects));
        ClientPlayConnectionEvents.DISCONNECT.register(
                (listener, client) -> client.execute(CursedFabricClient::clearConnectionEffects));
        RecipePages.addon(new CursedDfcPage());
        RecipePages.addon(new SolBlasterPage());
        RTGBlastFurnacePage.register();
        LeafiaRodPages.register();
        CursedMachinePages.register();
        SpinnyLightRenderers.registerItemModel();
        SPKRenderers.registerItemModel(ItemModels.ID_MAPPER::put);
        DfcRenderers.registerItemModel(ItemModels.ID_MAPPER::put);
        ClientTickEvents.END_CLIENT_TICK.register(
                client -> {
                    DfcClientEffects.tick();
                    DigammaClientEffects.tick();
                    TomClientEffects.tick();
                    LaserClient.tick();
                    SeismicPresentation.tick();
                });
        MixingVatRenderers.registerItemModel(ItemModels.ID_MAPPER::put);
        APRRenderers.registerItemModel(ItemModels.ID_MAPPER::put);
        FFRenderers.registerItemModels(ItemModels.ID_MAPPER::put);
        FluidControlsClient.registerItemModels(ItemModels.ID_MAPPER::put);
        FluidControlsClient.registerScreens(MenuScreens::register);
        AmatClient.registerBlockTints(BlockColorRegistry::register);
        LetterSignRenderers.registerItemModel(ItemModels.ID_MAPPER::put);
        PWRFragmentRenderers.registerItemModel(ItemModels.ID_MAPPER::put);
        SolBlasterRenderers.registerItemModels(ItemModels.ID_MAPPER::put);
        TurbineItemModel.registerItemModel(ItemModels.ID_MAPPER::put);
        BroofRenderers.registerItemModel(ItemModels.ID_MAPPER::put);
        ReactorDoorItemModel.register(ItemModels.ID_MAPPER::put);
        CatwalkRailingItemModel.register(ItemModels.ID_MAPPER::put);
        FluorescentLightRenderers.registerItemModel(ItemModels.ID_MAPPER::put);
        HeatConsumerClient.registerItemModel(ItemModels.ID_MAPPER::put);
        AMSRenderers.registerItemModel(ItemModels.ID_MAPPER::put);
        ElevatorRenderers.registerItemModel(ItemModels.ID_MAPPER::put);
        AMSGui.register(MenuScreens::register);
        SlopGui.register(MenuScreens::register);
        CursedRBMKScreens.register(MenuScreens::register);
        CursedZirnoxScreens.register(MenuScreens::register);
        PWRWreckRenderers.initializeClient();
        PWRClient.initialize();
        ControlUpgradeScreen.register();
        AdvisorClient.initialize();
        AMRifleClient.initialize();
        AdvisorClient.registerItemModel(ItemModels.ID_MAPPER::put);
        AMRifleClient.registerItemModel(ItemModels.ID_MAPPER::put);
        MenuScreens.register(CursedMenus.ADVISOR.get(), AdvisorScreen::new);
        SpriteSourceRegistry.register(
                FluidBottleItem.OVERLAY_SOURCE, FluidBottleOverlaySource.MAP_CODEC);
        SpriteSourceRegistry.register(
                SellafieldAppearance.SPRITE_SOURCE, SellafieldSpriteSource.MAP_CODEC);
        LeafiaFuelRenderers.registerItemModel(ItemModels.ID_MAPPER::put);
        LeafiaFuelRenderers.forEachPipeline(RenderPipelines::register);
        RBMKJumpRenderTypes.forEachPipeline(RenderPipelines::register);
        PWRGuiPipelines.forEach(RenderPipelines::register);
        SolBlasterRenderers.initializeClient();
        TurbineClientEffects.register();
        TurbineHighlights.pipelines(RenderPipelines::register);
        RenderPipelines.register(AMRifleLockHud.PIPELINE);
        FalloutWeatherRenderer.pipelines(RenderPipelines::register);
        FalloutFieldsClient.initialize();
        ParticleProviderRegistry.getInstance()
                .register(CursedParticles.ACID_CLOUD.get(), SellacityCloudParticle.Provider::new);
        ParticleProviderRegistry.getInstance()
                .register(TurbineSteamOptions.TYPE.get(), TurbineSteamParticle.Provider::new);
        FFRenderers.registerBlockTints(BlockColorRegistry::register);
        FogOverrides.register(CursedBiomeFog::select);
        CursedImmersionFog.init();
        CursedFabricPlacedFluidClient.initialize();
        MenuScreens.register(CursedMenus.CONTROL_PANEL.get(), ControlPanelScreen::new);
        MenuScreens.register(CursedMenus.ELEVATOR_CABIN.get(), ElevatorCabinScreen::new);
        MenuScreens.register(CursedMenus.REGEX_FILTER.get(), RegexFilterScreen::new);
        MenuScreens.register(CursedMenus.ELEVATOR_FLOOR.get(), ElevatorFloorScreen::new);
        MenuScreens.register(CursedMenus.ELEVATOR_RADIO.get(), ElevatorRadioScreen::new);
        APRGui.register(MenuScreens::register);
        HeatConsumerClient.registerScreens(MenuScreens::register);
        MenuScreens.register(CursedMenus.COOLANT_HEATEX.get(), CoolantHeatexScreen::new);
        MenuScreens.register(CursedMenus.LWR_TERMINAL.get(), PWRTerminalScreen::new);
        MenuScreens.register(CursedMenus.SOL_BLASTER.get(), SolBlasterScreen::new);
        MenuScreens.register(CursedMenus.DFC_CORE.get(), DfcCoreScreen::new);
        MenuScreens.register(CursedMenus.DFC_INJECTOR.get(), DfcInjectorScreen::new);
        MenuScreens.register(CursedMenus.DFC_EMITTER.get(), DfcEmitterScreen::new);
        MenuScreens.register(CursedMenus.DFC_RECEIVER.get(), DfcReceiverScreen::new);
        MenuScreens.register(CursedMenus.DFC_STABILIZER.get(), DfcStabilizerScreen::new);
        MenuScreens.register(CursedMenus.DFC_EXCHANGER.get(), DfcExchangerScreen::new);
        MenuScreens.register(CursedMenus.DFC_PULSER.get(), DfcPulserScreen::new);
        MenuScreens.register(CursedMenus.DFC_CREATIVE_EMITTER.get(), DfcCreativeEmitterScreen::new);
        MenuScreens.register(CursedMenus.MIXINGVAT.get(), MixingVatScreen::new);
        MenuScreens.register(CursedMenus.SALT_SEPARATOR.get(), SaltSeparatorScreen::new);
        MenuScreens.register(CursedMenus.CRATE_LABEL.get(), CrateLabelScreen::new);
        MenuScreens.register(CursedMenus.CRATE_TUNGSTEN.get(), TungstenCrateScreen::new);
        MenuScreens.register(CursedMenus.RACK_CRATE.get(), RackCrateScreen::new);
        MenuScreens.register(CursedMenus.BROOF.get(), BroofScreen::new);
        MenuScreens.register(CursedMenus.MISSILE_CUSTOMNUKE.get(), CustomNukeMissileScreen::new);
        BlockEntityShading.claim(Cursed.MOD_ID);
        BlockEntityRendererRegistry.register(
                CursedBlockEntities.CONTROL_PANEL.get(), ControlPanelRenderers.nativeRenderer());
        BlockEntityRendererRegistry.register(
                CursedBlockEntities.APR_CORE.get(), APRRenderers.nativeRenderer());
        EntityRendererRegistry.register(
                CursedEntities.ENTITY_ELEVATOR.get(), ElevatorRenderers.cabin());
        EntityRendererRegistry.register(
                CursedEntities.ENTITY_COUNTERWEIGHT.get(), ElevatorRenderers.weight());
        BlockEntityRendererRegistry.register(
                CursedBlockEntities.ELEVATOR_BUFFER.get(), ElevatorRenderers.buffer());
        BlockEntityRendererRegistry.register(
                CursedBlockEntities.ELEVATOR_FLOOR.get(), ElevatorRenderers.floor());
        BlockEntityRendererRegistry.register(
                CursedBlockEntities.AMS_BASE.get(), AMSRenderers.base());
        BlockEntityRendererRegistry.register(
                CursedBlockEntities.AMS_EMITTER.get(), AMSRenderers.driver());
        BlockEntityRendererRegistry.register(
                CursedBlockEntities.AMS_LIMITER.get(), AMSRenderers.driver());
        BlockEntityRendererRegistry.register(
                CursedBlockEntities.SOL_BLASTER.get(), SolBlasterRenderers.nativeRenderer());
        BlockEntityRendererRegistry.register(
                CursedBlockEntities.LETTER_SIGN.get(), LetterSignRenderers.nativeRenderer());
        BlockEntityRendererRegistry.register(
                CursedBlockEntities.MIXINGVAT.get(), MixingVatRenderers.nativeRenderer());
        BlockEntityRendererRegistry.register(
                CursedBlockEntities.COOLANT_HEATEX.get(), CoolantHeatexRenderers.nativeRenderer());
        BlockEntityRendererRegistry.register(
                CursedBlockEntities.SELLACITY_RACK.get(), RackRenderers.nativeRenderer());
        BlockEntityRendererRegistry.register(
                CursedBlockEntities.LIGHT_UNLIT.get(), FluorescentLightRenderers.nativeRenderer());
        BlockEntityRendererRegistry.register(
                CursedBlockEntities.LWRWRECK.get(), PWRWreckRenderers.nativeRenderer());
        BlockEntityRendererRegistry.register(
                CursedBlockEntities.WIND_TURBINE_MEDIUM.get(),
                WindTurbineRenderers.nativeRenderer());
        BlockEntityRendererRegistry.register(
                CursedBlockEntities.SPINNY_LIGHT.get(), SpinnyLightRenderers.nativeRenderer());
        BlockEntityRendererRegistry.register(
                CursedBlockEntities.BM_POWER_BOX.get(), BMPowerBoxRenderers.nativeRenderer());
        BlockEntityRendererRegistry.register(
                CursedBlockEntities.SPK_CABLE.get(), SPKRenderers.nativeRenderer());
        BlockEntityRendererRegistry.register(
                ModBlockEntities.CRATE_IRON.get(), CrateLabelRenderers.nativeRenderer());
        BlockEntityRendererRegistry.register(
                ModBlockEntities.CRATE_STEEL.get(), CrateLabelRenderers.nativeRenderer());
        BlockEntityRendererRegistry.register(
                ModBlockEntities.CRATE_DESH.get(), CrateLabelRenderers.nativeRenderer());
        BlockEntityRendererRegistry.register(
                ModBlockEntities.CRATE_HOT.get(), CrateLabelRenderers.nativeRenderer());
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
        ParticleProviderRegistry.getInstance()
                .register(
                        CursedParticles.BALEFIRE.get(), CursedParticleRenderers.balefireProvider());
        ParticleProviderRegistry.getInstance()
                .register(
                        CursedParticles.BALEFIRE_LAVA.get(),
                        CursedParticleRenderers.balefireLavaProvider());
        ParticleProviderRegistry.getInstance()
                .register(CursedParticles.FIRE_K.get(), CursedParticleRenderers.fireProvider());
        ParticleProviderRegistry.getInstance()
                .register(
                        CursedParticles.FIRE_LAVA_K.get(),
                        CursedParticleRenderers.fireLavaProvider());
        CursedParticleRenderers.forEachGroup(ParticleGroupRegistry::register);
        DfcParticleRenderers.forEachGroup(ParticleGroupRegistry::register);
        FabricationRenderers.forEachGroup(ParticleGroupRegistry::register);
        EndothermicAshesClient.forEachGroup(ParticleGroupRegistry::register);
        RBMKSmokeRenderers.forEachGroup(ParticleGroupRegistry::register);
        RBMKJumpParticleGroups.forEachGroup(ParticleGroupRegistry::register);
        Identifier resources = Identifier.parse("leafia:instrument_resources");
        var loader = ResourceLoader.get(PackType.CLIENT_RESOURCES);
        loader.registerReloadListener(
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
        loader.registerReloadListener(
                glyphs, (ResourceManagerReloadListener) manager -> LetterSignGlyphs.reload());
        loader.addListenerOrdering(Client.FONTS, glyphs);
        loader.addListenerOrdering(ObjMeshCache.ID, resources);
        loader.addListenerOrdering(Client.MODELS, resources);
    }
}
