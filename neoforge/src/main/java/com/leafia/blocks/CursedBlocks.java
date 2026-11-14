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

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.ModSoundTypes;
import com.hbm.blocks.generic.GenericDoorBlock;
import com.hbm.blocks.multiblock.CellBuckets;
import com.hbm.blocks.multiblock.GeometryCellPartition;
import com.hbm.blocks.multiblock.MultiblockCellBlock;
import com.hbm.blocks.multiblock.MultiblockGeometryCellBlock;
import com.hbm.client.model.DoorModel;
import com.hbm.client.model.RBMKColumnModel;
import com.hbm.handler.radiation.RadiationSystemNT;
import com.hbm.items.CreativeContents;
import com.hbm.items.DescBlockItem;
import com.hbm.items.block.BlastInfoBlockItem;
import com.hbm.registration.ItemSubtype;
import com.hbm.registration.Reg;
import com.hbm.registration.RegistryHandle;
import com.hbm.tags.HbmEntityTypeTags;
import com.leafia.Cursed;
import com.leafia.blockentity.machine.turbine.ModularTurbines;
import com.leafia.blockentity.machine.turbine.TurbinePart;
import com.leafia.blocks.bomb.NukeChudBlock;
import com.leafia.blocks.bomb.ThermonuclearAshBlock;
import com.leafia.blocks.fluid.CursedBalecoriumBlock;
import com.leafia.blocks.fluid.CursedConcreteBlock;
import com.leafia.blocks.fluid.CursedFluorideBlock;
import com.leafia.blocks.fluid.CursedLoxBlock;
import com.leafia.blocks.fluid.CursedOsmiridiumBlock;
import com.leafia.blocks.generic.BaleoniteBlock;
import com.leafia.blocks.generic.CatwalkRailingBlock;
import com.leafia.blocks.generic.CoriumOreBlock;
import com.leafia.blocks.generic.CursedBuildingBlocks;
import com.leafia.blocks.generic.CursedDigammaBuildingBlock;
import com.leafia.blocks.generic.CursedDoorBlock;
import com.leafia.blocks.generic.CursedGradedEarthBlock;
import com.leafia.blocks.generic.CursedPosterBlock;
import com.leafia.blocks.generic.CursedScorchedBlock;
import com.leafia.blocks.generic.CursedWasteBlock;
import com.leafia.blocks.generic.CursedWasteContent;
import com.leafia.blocks.generic.CursedWasteFallingBlock;
import com.leafia.blocks.generic.CursedWasteGrassBlock;
import com.leafia.blocks.generic.CursedWasteHazardBlock;
import com.leafia.blocks.generic.CursedWasteIceBlock;
import com.leafia.blocks.generic.CursedWasteLayerBlock;
import com.leafia.blocks.generic.DigammititeBlock;
import com.leafia.blocks.generic.FluorescentLightBlock;
import com.leafia.blocks.generic.LetterSignBlock;
import com.leafia.blocks.generic.LightEmitterBlock;
import com.leafia.blocks.generic.MixedConcreteBlock;
import com.leafia.blocks.generic.OilyCoalBlock;
import com.leafia.blocks.generic.PaintedAsphaltBlock;
import com.leafia.blocks.generic.PinkDoorBlock;
import com.leafia.blocks.generic.ReactorDoorBlock;
import com.leafia.blocks.generic.ReactorDoorContent;
import com.leafia.blocks.machine.AmspBlock;
import com.leafia.blocks.machine.BMPowerBoxBlock;
import com.leafia.blocks.machine.ControlPanelBlock;
import com.leafia.blocks.machine.CoolantHeatexBlock;
import com.leafia.blocks.machine.HPBoilerBlock;
import com.leafia.blocks.machine.MeteorDiverterBlock;
import com.leafia.blocks.machine.RTGBlastFurnaceBlock;
import com.leafia.blocks.machine.RTGHeaterBlock;
import com.leafia.blocks.machine.RegexFilterBlock;
import com.leafia.blocks.machine.SlopBlock;
import com.leafia.blocks.machine.SolBlasterBlock;
import com.leafia.blocks.machine.SpinnyLightBlock;
import com.leafia.blocks.machine.WindTurbineBlock;
import com.leafia.blocks.machine.ams.AMSBaseBlock;
import com.leafia.blocks.machine.ams.AMSDriverBlock;
import com.leafia.blocks.machine.apr.APRComponentBlock;
import com.leafia.blocks.machine.apr.APRCoreBlock;
import com.leafia.blocks.machine.apr.APRFluidIOBlock;
import com.leafia.blocks.machine.apr.APRPowerOutletBlock;
import com.leafia.blocks.machine.dfc.DfcMachineBlock;
import com.leafia.blocks.machine.elevator.ElevatorBufferBlock;
import com.leafia.blocks.machine.elevator.ElevatorFloorBlock;
import com.leafia.blocks.machine.elevator.ElevatorLightBlock;
import com.leafia.blocks.machine.elevator.ElevatorPulleyBlock;
import com.leafia.blocks.machine.elevator.ElevatorShaftBlock;
import com.leafia.blocks.machine.lftr.MSRArbitraryBlock;
import com.leafia.blocks.machine.lftr.MSRBlock;
import com.leafia.blocks.machine.lftr.MSRControlExtensionBlock;
import com.leafia.blocks.machine.lftr.MSRDirectionalBlock;
import com.leafia.blocks.machine.lftr.MSRPlugBlock;
import com.leafia.blocks.machine.lftr.MixingVatBlock;
import com.leafia.blocks.machine.lftr.SaltSeparatorBlock;
import com.leafia.blocks.machine.pwr.PWRBasicContent;
import com.leafia.blocks.machine.pwr.PWRControlBlock;
import com.leafia.blocks.machine.pwr.PWRFuelBlock;
import com.leafia.blocks.machine.pwr.PWRPassiveBlock;
import com.leafia.blocks.machine.pwr.PWRPeripheralBlock;
import com.leafia.blocks.machine.pwr.PWRPortBlock;
import com.leafia.blocks.machine.pwr.PWRTerminalBlock;
import com.leafia.blocks.machine.pwr.PWRWreckBlock;
import com.leafia.blocks.machine.pwr.RBMKSmokeBlock;
import com.leafia.blocks.machine.rbmk.CursedRealerSimBlock;
import com.leafia.blocks.machine.storage.BroofBlock;
import com.leafia.blocks.machine.storage.FFTankBlock;
import com.leafia.blocks.machine.storage.RackBlock;
import com.leafia.blocks.machine.turbine.TurbineComponentBlock;
import com.leafia.blocks.machine.turbine.TurbineCoreBlock;
import com.leafia.blocks.machine.turbine.TurbineFluidPortBlock;
import com.leafia.blocks.machine.turbine.TurbinePowerPortBlock;
import com.leafia.blocks.network.AmatChargerBlock;
import com.leafia.blocks.network.AmatPipeBlock;
import com.leafia.blocks.network.ControlTorchBlock;
import com.leafia.blocks.network.DuctEquipmentBlock;
import com.leafia.blocks.network.DuctGaugeBlock;
import com.leafia.blocks.network.DuctValveBlock;
import com.leafia.blocks.network.FFConverterBlock;
import com.leafia.blocks.network.FFDuctBlock;
import com.leafia.blocks.network.FFDuctStandardBlock;
import com.leafia.blocks.network.FFFilterBlock;
import com.leafia.blocks.network.FFPumpBlock;
import com.leafia.blocks.network.SPKCableBlock;
import com.leafia.blocks.test.DebugActionBlock;
import com.leafia.blocks.test.DebugBlackholeBlock;
import com.leafia.blocks.test.DebugBoomBlock;
import com.leafia.blocks.test.DebugFluidBlock;
import com.leafia.blocks.test.DebugVoiderBlock;
import com.leafia.client.model.AmatPipeModel;
import com.leafia.client.model.BaleoniteModel;
import com.leafia.client.model.CatwalkRailingModel;
import com.leafia.client.model.ControlPanelModel;
import com.leafia.client.model.DfcConditionalModel;
import com.leafia.client.model.DigammititeModel;
import com.leafia.client.model.DuctEquipmentBodyModel;
import com.leafia.client.model.ElevatorFloorModel;
import com.leafia.client.model.FFPipeModel;
import com.leafia.client.model.FFTankModel;
import com.leafia.client.model.FFUtilityModel;
import com.leafia.client.model.MSRArbitraryModel;
import com.leafia.client.model.MixingVatModel;
import com.leafia.client.model.PWRControlModel;
import com.leafia.client.model.PWRWreckModel;
import com.leafia.client.model.ReactorDoorModel;
import com.leafia.client.model.SolBlasterModel;
import com.leafia.client.render.CrimsonDoors;
import com.leafia.client.render.DfcModelParts;
import com.leafia.inventory.fluid.CursedPlacedFluids;
import com.leafia.items.CursedCreativeContents;
import com.leafia.items.block.AmatPipeBlockItem;
import com.leafia.items.block.BroofBlockItem;
import com.leafia.items.block.CursedShieldingGlassItem;
import com.leafia.items.block.FFFilterItem;
import com.leafia.items.block.FFShieldedPipeItem;
import com.leafia.items.block.FFTankBlockItem;
import com.leafia.items.block.SpinnyLightItem;
import com.leafia.items.machine.AMSBlockItem;
import com.leafia.items.machine.APRComponentBlockItem;
import com.leafia.items.machine.APRCoreBlockItem;
import com.leafia.items.machine.AmspBlockItem;
import com.leafia.items.machine.CoolantHeatexBlockItem;
import com.leafia.items.machine.CursedRealerSimBlockItem;
import com.leafia.items.machine.HeatConsumerBlockItem;
import com.leafia.items.machine.MSRBlockItem;
import com.leafia.items.machine.MixingVatBlockItem;
import com.leafia.items.machine.PWRBasicItem;
import com.leafia.items.machine.SaltSeparatorBlockItem;
import com.leafia.items.machine.SolBlasterBlockItem;
import com.leafia.items.machine.WindTurbineItem;
import com.leafia.items.special.CatwalkRailingItem;
import com.leafia.items.special.CursedBuildingBlastInfoItem;
import com.leafia.items.special.CursedMixedMaterials;
import com.leafia.items.special.CursedWasteBlockItem;
import com.leafia.items.special.DigammititeBlockItem;
import com.leafia.items.special.OilyCoalItem;
import com.leafia.items.special.PinkDoorItem;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import static com.hbm.inventory.material.MaterialShape.*;
import static com.leafia.items.CursedMaterials.*;

public final class CursedBlocks {
    static final SoundType PWR_BASIC_TUBE = new PWRBasicContent.TubeSound();

    public static final Reg.Handle<WindTurbineBlock> WIND_TURBINE_MEDIUM =
            Cursed.REG.blockItem(
                    "wind_turbine_medium",
                    WindTurbineBlock::new,
                    () ->
                            BlockBehaviour.Properties.of()
                                    .mapColor(MapColor.METAL)
                                    .strength(5, 6)
                                    .noOcclusion()
                                    .requiresCorrectToolForDrops(),
                    WindTurbineItem::new);

    public static final Reg.Handle<AmspBlock> AMSP_ANALYZER =
            block("amsp_analyzer", AmspBlock.Kind.ANALYZER, "ams_emitter", -6);

    public static final Reg.Handle<AmspBlock> AMSP_RECEIVER =
            block("amsp_receiver", AmspBlock.Kind.RECEIVER, "ams_base", 0);

    public static final Reg.Handle<MultiblockCellBlock> MULTIBLOCK_CELL_AMSP =
            ModBlocks.addonPlainCell(
                    Cursed.REG,
                    "multiblock_cell_amsp",
                    CellBuckets.Plain.of(25, 36, MapColor.METAL));

    public static final Reg.Handle<CursedFluorideBlock> FLUORIDE_FLUID =
            Cursed.REG.blockItem(
                    "fluoride_fluid",
                    properties ->
                            new CursedFluorideBlock(
                                    CursedPlacedFluids.FLUORIDE_FLUID.source().get(), properties),
                    () -> cursedPlacedFluidsProperties(MapColor.FIRE, false));

    public static final Reg.Handle<CursedBalecoriumBlock> BALECORIUM_FLUID =
            Cursed.REG.blockItem(
                    "balecorium_fluid",
                    properties ->
                            new CursedBalecoriumBlock(
                                    CursedPlacedFluids.BALECORIUM_FLUID.get(), properties),
                    () -> cursedPlacedFluidsProperties(MapColor.COLOR_BROWN, false));

    public static final Reg.Handle<CursedOsmiridiumBlock> OSMIRIDIUM_FLUID =
            Cursed.REG.blockItem(
                    "osmiridium_fluid",
                    properties ->
                            new CursedOsmiridiumBlock(
                                    CursedPlacedFluids.OSMIRIDIUM_FLUID.get(), properties),
                    () -> cursedPlacedFluidsProperties(MapColor.FIRE, false));

    public static final Reg.Handle<CursedConcreteBlock> LEAFIA_CONCRETE_FLUID =
            Cursed.REG.blockItem(
                    "leafia_concrete_fluid",
                    properties ->
                            new CursedConcreteBlock(
                                    CursedPlacedFluids.CONCRETE_FLUID.get(), properties),
                    () -> cursedPlacedFluidsProperties(MapColor.COLOR_GRAY, true));

    public static final Reg.Handle<CursedLoxBlock> OXYGEN_FLUID =
            Cursed.REG.blockItem(
                    "oxygen_fluid",
                    properties ->
                            new CursedLoxBlock(
                                    CursedPlacedFluids.LOX_FLUID.source().get(), properties),
                    () -> cursedPlacedFluidsProperties(MapColor.WATER, false));

    public static final List<Reg.Handle<? extends Block>> PLACED_FLUID_BLOCKS =
            List.of(
                    FLUORIDE_FLUID,
                    BALECORIUM_FLUID,
                    OSMIRIDIUM_FLUID,
                    LEAFIA_CONCRETE_FLUID,
                    OXYGEN_FLUID);

    public static final Reg.Handle<DebugFluidBlock> TEST_FF_SOURCE =
            Cursed.REG.blockItem(
                    "test_ff_source",
                    p -> new DebugFluidBlock(true, p),
                    CursedBlocks::debugProperties);

    public static final Reg.Handle<DebugFluidBlock> TEST_FF_TANK =
            Cursed.REG.blockItem(
                    "test_ff_tank",
                    p -> new DebugFluidBlock(false, p),
                    CursedBlocks::debugProperties);

    public static final Reg.Handle<DebugBoomBlock> TEST_BOOM =
            Cursed.REG.blockItem("test_boom", DebugBoomBlock::new, CursedBlocks::debugProperties);

    public static final Reg.Handle<DebugActionBlock> TEST_RBMK_JET =
            action("test_rbmk_jet", DebugActionBlock.Action.JET);

    public static final Reg.Handle<DebugBlackholeBlock> TEST_BLACKHOLE_RENDER =
            Cursed.REG.blockItem(
                    "test_blackhole_render",
                    DebugBlackholeBlock::new,
                    CursedBlocks::debugProperties);

    public static final Reg.Handle<DebugVoiderBlock> TEST_FLUID_VOIDER =
            Cursed.REG.blockItem(
                    "test_fluid_voider", DebugVoiderBlock::new, CursedBlocks::debugProperties);

    public static final Reg.Handle<Block> TEST_RENDER =
            Cursed.REG.blockItem(
                    "test_render",
                    Block::new,
                    () -> debugProperties().noOcclusion().forceSolidOff());

    public static final Reg.Handle<DebugActionBlock> TEST_TOM =
            action("test_tom", DebugActionBlock.Action.TOM);

    public static final Reg.Handle<DebugActionBlock> TEST_CIRCLE =
            action("test_circle", DebugActionBlock.Action.CIRCLE);

    public static final Reg.Handle<Block> BRICK_CONCRETE_DARK = bricks("", "normal", true);

    public static final Reg.Handle<Block> BRICK_CONCRETE_DARK_MOSSY =
            bricks("_mossy", "mossy", true);

    public static final Reg.Handle<Block> BRICK_CONCRETE_DARK_CRACKED =
            bricks("_cracked", "cracked", false);

    public static final Reg.Handle<Block> BRICK_CONCRETE_DARK_BROKEN =
            bricks("_broken", "broken", false);

    public static final Reg.Handle<MeteorDiverterBlock> METEOR_DIVERTER =
            Cursed.REG.blockItem(
                    "meteor_diverter",
                    MeteorDiverterBlock::new,
                    () ->
                            BlockBehaviour.Properties.of()
                                    .mapColor(MapColor.STONE)
                                    .sound(SoundType.STONE)
                                    .instabreak()
                                    .requiresCorrectToolForDrops()
                                    .noCollision()
                                    .lightLevel(
                                            state ->
                                                    state.getValue(MeteorDiverterBlock.LIT)
                                                            ? 7
                                                            : 0),
                    (block, properties) -> new DescBlockItem(block, properties, 2));

    public static final List<CursedBuildingBlocks.Mixed> MIXED = createMixed();

    public static final Reg.Handle<Block> DECO_TURBINE =
            Cursed.REG.blockItem(
                    "deco_turbine",
                    Block::new,
                    () ->
                            BlockBehaviour.Properties.of()
                                    .mapColor(MapColor.METAL)
                                    .strength(5.0F, 6.0F)
                                    .sound(SoundType.STONE)
                                    .requiresCorrectToolForDrops());

    public static final Reg.Handle<PaintedAsphaltBlock> ASPHALT_LINED =
            Cursed.REG.block(
                    "asphalt_lined",
                    PaintedAsphaltBlock::new,
                    () ->
                            BlockBehaviour.Properties.of()
                                    .mapColor(MapColor.STONE)
                                    .strength(15, 42)
                                    .sound(SoundType.STONE)
                                    .requiresCorrectToolForDrops());

    public static final Reg.Handle<CoriumOreBlock> ORE_CORIUM_CHERNOBYLITE =
            Cursed.REG.blockItem(
                    "ore_corium_chernobylite",
                    CoriumOreBlock::new,
                    () ->
                            BlockBehaviour.Properties.of()
                                    .mapColor(MapColor.STONE)
                                    .strength(20, 5400)
                                    .sound(SoundType.STONE)
                                    .requiresCorrectToolForDrops()
                                    .randomTicks(),
                    CursedBuildingBlastInfoItem::new);

    public static final Reg.Handle<BaleoniteBlock> BALEONITE =
            Cursed.REG
                    .blockItem(
                            "baleonite",
                            BaleoniteBlock::new,
                            () ->
                                    BlockBehaviour.Properties.of()
                                            .mapColor(MapColor.STONE)
                                            .strength(5, 3.6F)
                                            .sound(SoundType.STONE)
                                            .requiresCorrectToolForDrops()
                                            .randomTicks(),
                            BaleoniteBlock.Item::new)
                    .bakedBy(() -> new BaleoniteModel.Family());

    public static final Reg.Handle<ThermonuclearAshBlock> ASH_BALEFIRE =
            Cursed.REG.blockItem(
                    "ash_balefire",
                    ThermonuclearAshBlock::new,
                    () ->
                            BlockBehaviour.Properties.of()
                                    .mapColor(MapColor.SAND)
                                    .strength(.5F)
                                    .sound(SoundType.SAND)
                                    .noOcclusion()
                                    .randomTicks()
                                    .lightLevel(state -> 11));

    public static final Reg.Handle<CursedDigammaBuildingBlock> BLOCK_WELDED_OSMIRIDIUM =
            digamma("block_welded_osmiridium");

    public static final Reg.Handle<CursedDigammaBuildingBlock> BLOCK_XANAXIUM =
            digamma("block_xanaxium");

    public static final Reg.Handle<CursedPosterBlock> POSTER_SLIZE =
            Cursed.REG.blockItem(
                    "poster_slize",
                    CursedPosterBlock::new,
                    () ->
                            BlockBehaviour.Properties.of()
                                    .mapColor(MapColor.WOOD)
                                    .strength(5, 5)
                                    .sound(SoundType.STONE)
                                    .noCollision()
                                    .noOcclusion()
                                    .ignitedByLava());

    public static final Reg.Handle<DigammititeBlock> DIGAMMITITE =
            Cursed.REG
                    .blockItem(
                            "digammitite",
                            DigammititeBlock::new,
                            () ->
                                    BlockBehaviour.Properties.of()
                                            .mapColor(MapColor.STONE)
                                            .strength(5, 3.6F)
                                            .sound(SoundType.STONE)
                                            .randomTicks()
                                            .requiresCorrectToolForDrops(),
                            (block, properties) ->
                                    new DigammititeBlockItem(
                                            block,
                                            properties.component(
                                                    DataComponents.BLOCK_STATE,
                                                    BlockItemStateProperties.EMPTY.with(
                                                            DigammititeBlock.LEVEL, 0))))
                    .bakedBy(() -> new DigammititeModel.Family());

    public static final Reg.Handle<OilyCoalBlock> ORE_COAL_OIL =
            Cursed.REG.blockItem(
                    "ore_coal_oil",
                    OilyCoalBlock::new,
                    () ->
                            BlockBehaviour.Properties.of()
                                    .mapColor(MapColor.STONE)
                                    .strength(5, 9)
                                    .sound(SoundType.STONE)
                                    .requiresCorrectToolForDrops()
                                    .lightLevel(
                                            state ->
                                                    state.getValue(OilyCoalBlock.BURNING) ? 10 : 0),
                    OilyCoalItem::new);

    public static final Reg.Handle<? extends Block> WASTE_TERRACOTTA =
            cursedWasteRegister(CursedWasteContent.Kind.TERRACOTTA);

    public static final Reg.Handle<? extends Block> WASTE_SAND_RED =
            cursedWasteRegister(CursedWasteContent.Kind.RED_SAND);

    public static final Reg.Handle<? extends Block> WASTE_RED_SANDSTONE =
            cursedWasteRegister(CursedWasteContent.Kind.RED_SANDSTONE);

    public static final Reg.Handle<? extends Block> WASTE_SAND =
            cursedWasteRegister(CursedWasteContent.Kind.SAND);

    public static final Reg.Handle<? extends Block> WASTE_SANDSTONE =
            cursedWasteRegister(CursedWasteContent.Kind.SANDSTONE);

    public static final Reg.Handle<? extends Block> WASTE_GRAVEL =
            cursedWasteRegister(CursedWasteContent.Kind.GRAVEL);

    public static final Reg.Handle<? extends Block> WASTE_DIRT =
            cursedWasteRegister(CursedWasteContent.Kind.DIRT);

    public static final Reg.Handle<? extends Block> WASTE_SNOW =
            cursedWasteRegister(CursedWasteContent.Kind.SNOW_LAYER);

    public static final Reg.Handle<? extends Block> WASTE_SNOW_BLOCK =
            cursedWasteRegister(CursedWasteContent.Kind.SNOW_BLOCK);

    public static final Reg.Handle<? extends Block> WASTE_ICE =
            cursedWasteRegister(CursedWasteContent.Kind.ICE);

    public static final Reg.Handle<? extends Block> SCORCHED_EARTH =
            cursedWasteRegister(CursedWasteContent.Kind.SCORCHED);

    public static final List<Reg.Handle<? extends Block>> WASTE_BLOCKS =
            List.of(
                    WASTE_TERRACOTTA,
                    WASTE_SAND_RED,
                    WASTE_RED_SANDSTONE,
                    WASTE_SAND,
                    WASTE_SANDSTONE,
                    WASTE_GRAVEL,
                    WASTE_DIRT,
                    WASTE_SNOW,
                    WASTE_SNOW_BLOCK,
                    WASTE_ICE,
                    SCORCHED_EARTH);

    public static final Reg.Handle<CoriumOreBlock> ORE_CORIUM_ZETALITE =
            Cursed.REG.blockItem(
                    "ore_corium_zetalite",
                    CoriumOreBlock::new,
                    () ->
                            BlockBehaviour.Properties.of()
                                    .mapColor(MapColor.STONE)
                                    .strength(50, 5400)
                                    .sound(SoundType.STONE)
                                    .requiresCorrectToolForDrops()
                                    .randomTicks(),
                    CursedBuildingBlastInfoItem::new);

    public static final Reg.Handle<CursedGradedEarthBlock> WASTE_MYCELIUM =
            pwrFalloutRegister("waste_mycelium", true);

    public static final Reg.Handle<CursedGradedEarthBlock> WASTE_EARTH =
            pwrFalloutRegister("waste_earth", false);

    public static final Reg.Handle<CursedWasteGrassBlock> WASTE_GRASS_TALL =
            Cursed.REG.blockItem(
                    "waste_grass_tall",
                    CursedWasteGrassBlock::new,
                    () ->
                            BlockBehaviour.Properties.of()
                                    .mapColor(MapColor.GRASS)
                                    .strength(0)
                                    .sound(SoundType.GRASS)
                                    .noCollision()
                                    .noOcclusion()
                                    .replaceable()
                                    .pushReaction(((PushReaction) (PushReaction.POPPED))));

    public static final List<Reg.Handle<LetterSignBlock>> LETTER_SIGNS = create();

    public static final Reg.Handle<Block> SLOP_REACTOR_CASING =
            Cursed.REG.blockItem(
                    "slop_reactor_casing",
                    Block::new,
                    () ->
                            BlockBehaviour.Properties.of()
                                    .mapColor(MapColor.METAL)
                                    .strength(0, 0)
                                    .sound(SoundType.STONE)
                                    .requiresCorrectToolForDrops());

    public static final Reg.Handle<TransparentBlock> SLOP_REACTOR_GLASS =
            Cursed.REG
                    .blockItem(
                            "slop_reactor_glass",
                            TransparentBlock::new,
                            () ->
                                    BlockBehaviour.Properties.of()
                                            .mapColor(MapColor.METAL)
                                            .strength(0, 0)
                                            .sound(SoundType.STONE)
                                            .noOcclusion()
                                            .requiresCorrectToolForDrops()
                                            .isRedstoneConductor((state, level, pos) -> false)
                                            .isSuffocating((state, level, pos) -> false)
                                            .isViewBlocking(
                                                    (state, level, pos, nearPlaneBox) -> false)
                                            .isValidSpawn((state, level, pos, type) -> false),
                            CursedShieldingGlassItem::new)
                    .afterRegistration(RadiationSystemNT::markRadResistant);

    public static final String CATWALK_RAILING_SPRITE =
            "leafia:_integrated/decoration/catwalks/railings/curved";

    public static final Reg.Handle<CatwalkRailingBlock> CATWALK_RAILING_CURVED =
            Cursed.REG
                    .blockItem(
                            "catwalk_railing_curved",
                            CatwalkRailingBlock::new,
                            () ->
                                    BlockBehaviour.Properties.of()
                                            .mapColor(MapColor.METAL)
                                            .noOcclusion(),
                            CatwalkRailingItem::new)
                    .bakedBy(() -> new CatwalkRailingModel());

    public static final Reg.Handle<ControlPanelBlock> CONTROL_PANEL_CUSTOM =
            Cursed.REG
                    .blockItem(
                            "control_panel_custom",
                            ControlPanelBlock::new,
                            () ->
                                    BlockBehaviour.Properties.of()
                                            .mapColor(MapColor.METAL)
                                            .strength(0.25F, 1.2F)
                                            .sound(SoundType.STONE)
                                            .noOcclusion()
                                            .requiresCorrectToolForDrops())
                    .bakedBy(() -> new ControlPanelModel.Family());

    public static final Reg.Handle<ControlTorchBlock> CONTROL_TORCH_UNLIT =
            Cursed.REG.blockItem(
                    "control_torch_unlit",
                    ControlTorchBlock::new,
                    () ->
                            BlockBehaviour.Properties.ofFullCopy(Blocks.REDSTONE_TORCH)
                                    .lightLevel(
                                            state ->
                                                    state.getValue(ControlTorchBlock.LIT) ? 7 : 0));

    public static final Reg.Handle<SpinnyLightBlock> SPINNY_LIGHT =
            Cursed.REG.blockItem(
                    "spinny_light",
                    SpinnyLightBlock::new,
                    () ->
                            BlockBehaviour.Properties.of()
                                    .mapColor(MapColor.METAL)
                                    .strength(5, 3)
                                    .sound(SoundType.STONE)
                                    .noOcclusion()
                                    .requiresCorrectToolForDrops()
                                    .lightLevel(
                                            state ->
                                                    state.getValue(SpinnyLightBlock.POWERED)
                                                            ? 5
                                                            : 0),
                    SpinnyLightItem::new);

    public static final Reg.Handle<BMPowerBoxBlock> BM_POWER_BOX =
            Cursed.REG.blockItem(
                    "bm_power_box",
                    BMPowerBoxBlock::new,
                    () ->
                            BlockBehaviour.Properties.of()
                                    .mapColor(MapColor.METAL)
                                    .strength(10, 9)
                                    .noOcclusion()
                                    .requiresCorrectToolForDrops());

    public static final Reg.Handle<SPKCableBlock> SPK_CABLE =
            Cursed.REG.blockItem(
                    "spk_cable",
                    SPKCableBlock::new,
                    () ->
                            BlockBehaviour.Properties.of()
                                    .mapColor(MapColor.METAL)
                                    .strength(5, 6)
                                    .noOcclusion()
                                    .requiresCorrectToolForDrops());

    public static final Reg.Handle<FFDuctStandardBlock> FF_DUCT =
            Cursed.REG
                    .blockItem(
                            "ff_duct",
                            FFDuctStandardBlock::new,
                            () -> ffProperties(5, 6).sound(ModSoundTypes.PIPE),
                            (block, item) ->
                                    new BlockItem(
                                            block,
                                            item.component(
                                                    DataComponents.BLOCK_STATE,
                                                    BlockItemStateProperties.EMPTY.with(
                                                            FFDuctStandardBlock.STYLE, 0))))
                    .bakedBy(() -> new FFPipeModel.Family());

    public static final Reg.Handle<FFPumpBlock> FF_PUMP =
            Cursed.REG
                    .blockItem("ff_pump", FFPumpBlock::new, () -> ffProperties(5, 6))
                    .bakedBy(() -> new FFUtilityModel.Family(true));

    public static final Reg.Handle<FFConverterBlock> FF_CONVERTER =
            Cursed.REG
                    .blockItem("ff_converter", FFConverterBlock::new, () -> ffProperties(5, 6))
                    .bakedBy(() -> new FFUtilityModel.Family(false));

    public static final Reg.Handle<FFFilterBlock> FF_FILTER =
            Cursed.REG
                    .blockItem(
                            "ff_filter",
                            FFFilterBlock::new,
                            () -> ffProperties(5, 6),
                            FFFilterItem::new)
                    .bakedBy(() -> new FFUtilityModel.Family(false));

    public static final Reg.Handle<FFDuctBlock> FF_DUCT_SOLID_SHIELDED =
            Cursed.REG
                    .blockItem(
                            "ff_duct_solid_shielded",
                            FFDuctBlock::new,
                            () ->
                                    BlockBehaviour.Properties.of()
                                            .mapColor(MapColor.METAL)
                                            .strength(15, 144)
                                            .requiresCorrectToolForDrops(),
                            FFShieldedPipeItem::new)
                    .afterRegistration(RadiationSystemNT::markRadResistant);

    public static final String AMAT_BASE = "leafia:_integrated/fluids/ntmf/pipe_amat/pipe_amat";

    public static final String AMAT_OVERLAY =
            "leafia:_integrated/fluids/ntmf/pipe_amat/pipe_amat_overlay";

    public static final Reg.Handle<AmatPipeBlock> AMAT_DUCT =
            Cursed.REG
                    .blockItem(
                            "amat_duct",
                            AmatPipeBlock::new,
                            () ->
                                    amatProperties()
                                            .sound(ModSoundTypes.PIPE)
                                            .noOcclusion()
                                            .forceSolidOn(),
                            AmatPipeBlockItem::new)
                    .subtypes(ItemSubtype.FLUID_CONTENT)
                    .bakedBy(() -> new AmatPipeModel.Family());

    public static final Reg.Handle<AmatChargerBlock> AMAT_DUCT_CHARGER =
            Cursed.REG.blockItem(
                    "amat_duct_charger", AmatChargerBlock::new, CursedBlocks::amatProperties);

    public static final Reg.Handle<DuctGaugeBlock> FLUID_DUCT_GAUGE_MDL =
            declaration(
                    Cursed.REG.blockItem(
                            "fluid_duct_gauge_mdl",
                            DuctGaugeBlock::new,
                            CursedBlocks::fluidControlsProperties),
                    "gauge",
                    "tile.fluid_duct_gauge_mdl.name",
                    "leafia:models/leafia/pipes/gauge");

    public static final Reg.Handle<DuctValveBlock> FLUID_DUCT_VALVE_MDL =
            declaration(
                    Cursed.REG.blockItem(
                            "fluid_duct_valve_mdl",
                            properties -> new DuctValveBlock(properties, false),
                            CursedBlocks::fluidControlsProperties),
                    "valve",
                    "tile.fluid_duct_valve_mdl.name",
                    "leafia:models/leafia/pipes/valve");

    public static final Reg.Handle<DuctValveBlock> FLUID_DUCT_VALVE_MDL_RS =
            declaration(
                    Cursed.REG.blockItem(
                            "fluid_duct_valve_mdl_rs",
                            properties -> new DuctValveBlock(properties, true),
                            CursedBlocks::fluidControlsProperties),
                    "valve_rs",
                    "tile.fluid_duct_valve_mdl_rs.name",
                    "leafia:models/leafia/pipes/valve");

    public static final Reg.Handle<SaltSeparatorBlock> SALT_SEPARATOR =
            Cursed.REG.blockItem(
                    "salt_separator",
                    SaltSeparatorBlock::new,
                    () ->
                            BlockBehaviour.Properties.of()
                                    .mapColor(MapColor.METAL)
                                    .strength(5, 12)
                                    .noOcclusion()
                                    .requiresCorrectToolForDrops(),
                    SaltSeparatorBlockItem::new);

    public static final Reg.Handle<MultiblockCellBlock> MULTIBLOCK_CELL_SALT_SEPARATOR =
            ModBlocks.addonPlainCell(
                    Cursed.REG,
                    "multiblock_cell_salt_separator",
                    CellBuckets.Plain.of(5, 12, MapColor.METAL));

    public static final Reg.Handle<MSRBlock> MSR_ELEMENT =
            Cursed.REG.blockItem(
                    "msr_element",
                    MSRBlock::new,
                    CursedBlocks::msrProperties,
                    (block, itemProperties) ->
                            new MSRBlockItem(block, itemProperties, true, false));

    public static final Reg.Handle<MSRPlugBlock> MSR_PLUG =
            Cursed.REG
                    .blockItem(
                            "msr_plug",
                            MSRPlugBlock::new,
                            CursedBlocks::msrProperties,
                            (block, itemProperties) ->
                                    new MSRBlockItem(block, itemProperties, false, true))
                    .afterRegistration(RadiationSystemNT::markRadResistant);

    public static final Reg.Handle<MSRDirectionalBlock> MSR_CONTROL =
            Cursed.REG
                    .blockItem(
                            "msr_control",
                            properties ->
                                    new MSRDirectionalBlock(
                                            properties, MSRDirectionalBlock.Kind.CONTROL),
                            CursedBlocks::msrProperties,
                            (block, itemProperties) ->
                                    new MSRBlockItem(block, itemProperties, false, true))
                    .afterRegistration(RadiationSystemNT::markRadResistant);

    public static final Reg.Handle<MSRControlExtensionBlock> MSR_CONTROL_EXTENSION =
            Cursed.REG.blockItem(
                    "msr_control_extension",
                    MSRControlExtensionBlock::new,
                    () -> msrProperties().noOcclusion(),
                    (block, itemProperties) ->
                            new MSRBlockItem(block, itemProperties, false, false));

    public static final Reg.Handle<MSRArbitraryBlock> MSR_ARBITRARY =
            Cursed.REG
                    .blockItem(
                            "msr_arbitrary",
                            MSRArbitraryBlock::new,
                            CursedBlocks::msrProperties,
                            (block, itemProperties) ->
                                    new MSRBlockItem(block, itemProperties, false, false))
                    .bakedBy(() -> new MSRArbitraryModel.Family());

    public static final Reg.Handle<MSRDirectionalBlock> MSR_EJECTOR =
            Cursed.REG
                    .blockItem(
                            "msr_ejector",
                            properties ->
                                    new MSRDirectionalBlock(
                                            properties, MSRDirectionalBlock.Kind.EJECTOR),
                            CursedBlocks::msrProperties,
                            (block, itemProperties) ->
                                    new MSRBlockItem(block, itemProperties, false, true))
                    .afterRegistration(RadiationSystemNT::markRadResistant);

    public static final Reg.Handle<Block> LWR_REFLECTOR =
            Cursed.REG
                    .blockItem(
                            "lwr_reflector",
                            Block::new,
                            () ->
                                    BlockBehaviour.Properties.of()
                                            .mapColor(MapColor.METAL)
                                            .strength(24, 165)
                                            .sound(SoundType.METAL)
                                            .requiresCorrectToolForDrops(),
                            (block, itemProperties) ->
                                    new MSRBlockItem(block, itemProperties, false, true))
                    .afterRegistration(RadiationSystemNT::markRadResistant);

    public static final Reg.Handle<MixingVatBlock> MIXINGVAT =
            Cursed.REG
                    .blockItem(
                            "mixingvat",
                            MixingVatBlock::new,
                            () ->
                                    BlockBehaviour.Properties.of()
                                            .mapColor(MapColor.METAL)
                                            .strength(5, 6)
                                            .noOcclusion()
                                            .requiresCorrectToolForDrops(),
                            MixingVatBlockItem::new)
                    .bakedBy(() -> new MixingVatModel.Family());

    public static final Reg.Handle<FFTankBlock> FF_TANK =
            Cursed.REG
                    .blockItem(
                            "ff_tank",
                            FFTankBlock::new,
                            () ->
                                    BlockBehaviour.Properties.of()
                                            .mapColor(MapColor.METAL)
                                            .strength(5, 60)
                                            .noOcclusion()
                                            .requiresCorrectToolForDrops(),
                            FFTankBlockItem::new)
                    .bakedBy(() -> new FFTankModel.Family());

    public static final Reg.Handle<MultiblockCellBlock> MULTIBLOCK_CELL_FF_TANK =
            ModBlocks.addonPlainCell(
                    Cursed.REG,
                    "multiblock_cell_ff_tank",
                    CellBuckets.Plain.of(5, 60, MapColor.METAL));

    public static final Reg.Handle<DfcMachineBlock> DFC_REINFORCED =
            dfcBlock("dfc_reinforced", DfcMachineBlock.Kind.REINFORCED, "receiver");

    public static final Reg.Handle<DfcMachineBlock> DFC_EXCHANGER =
            dfcBlock("dfc_exchanger", DfcMachineBlock.Kind.EXCHANGER, "exchanger");

    public static final Reg.Handle<DfcMachineBlock> DFC_CEMITTER =
            dfcBlock("dfc_cemitter", DfcMachineBlock.Kind.CREATIVE, "emitter");

    public static final Reg.Handle<DfcMachineBlock> DFC_PULSER =
            dfcBlock("dfc_pulser", DfcMachineBlock.Kind.PULSER, "detonator");

    public static final Reg.Handle<RackBlock> SELLACITY_RACK =
            Cursed.REG.blockItem(
                    "sellacity_rack",
                    RackBlock::new,
                    () ->
                            BlockBehaviour.Properties.of()
                                    .mapColor(MapColor.METAL)
                                    .strength(5, 6)
                                    .noOcclusion()
                                    .requiresCorrectToolForDrops());

    public static final Reg.Handle<BroofBlock> BROOF =
            Cursed.REG.blockItem(
                    "broof",
                    BroofBlock::new,
                    () ->
                            BlockBehaviour.Properties.of()
                                    .mapColor(MapColor.WOOL)
                                    .strength(.1F, .1F)
                                    .sound(SoundType.WOOL)
                                    .ignitedByLava()
                                    .noOcclusion()
                                    .noCollision(),
                    BroofBlockItem::new);

    public static final Reg.Handle<FluorescentLightBlock> LIGHT_UNLIT =
            Cursed.REG.blockItem(
                    "light_unlit",
                    FluorescentLightBlock::new,
                    () ->
                            BlockBehaviour.Properties.of()
                                    .mapColor(MapColor.METAL)
                                    .strength(5, 6)
                                    .requiresCorrectToolForDrops()
                                    .noOcclusion()
                                    .lightLevel(
                                            state ->
                                                    state.getValue(FluorescentLightBlock.LIT)
                                                            ? 15
                                                            : 0));

    public static final Reg.Handle<LightEmitterBlock> LIGHT_EMITTER =
            Cursed.REG.blockItem(
                    "light_emitter",
                    LightEmitterBlock::new,
                    () ->
                            BlockBehaviour.Properties.of()
                                    .air()
                                    .noCollision()
                                    .noOcclusion()
                                    .replaceable()
                                    .noLootTable()
                                    .mapColor(MapColor.NONE)
                                    .lightLevel(state -> 15));

    public static final Reg.Handle<PWRWreckBlock.Stone> LWRWRECK_STONE =
            Cursed.REG
                    .blockItem(
                            "lwrwreck_stone",
                            PWRWreckBlock.Stone::new,
                            () -> pwrWreckProperties(SoundType.STONE))
                    .bakedBy(() -> new PWRWreckModel.Family());

    public static final Reg.Handle<PWRWreckBlock.Metal> LWRWRECK_METAL =
            Cursed.REG
                    .blockItem(
                            "lwrwreck_metal",
                            PWRWreckBlock.Metal::new,
                            () -> pwrWreckProperties(SoundType.METAL))
                    .bakedBy(() -> new PWRWreckModel.Family());

    public static final Reg.Handle<APRComponentBlock> APR_COMPONENT =
            Cursed.REG.blockItem(
                    "apr_component",
                    APRComponentBlock::new,
                    () ->
                            BlockBehaviour.Properties.of()
                                    .mapColor(MapColor.METAL)
                                    .strength(5, 5)
                                    .sound(SoundType.METAL)
                                    .requiresCorrectToolForDrops()
                                    .isValidSpawn((state, level, pos, type) -> false),
                    APRComponentBlockItem::new);

    public static final Reg.Handle<SolBlasterBlock> SOL_BLASTER =
            Cursed.REG
                    .blockItem(
                            "sol_blaster",
                            SolBlasterBlock::new,
                            () ->
                                    BlockBehaviour.Properties.of()
                                            .mapColor(MapColor.METAL)
                                            .strength(15, 96)
                                            .requiresCorrectToolForDrops()
                                            .noOcclusion(),
                            SolBlasterBlockItem::new)
                    .bakedBy(() -> new SolBlasterModel.Family());

    public static final Reg.Handle<MultiblockCellBlock> MULTIBLOCK_CELL_SOL_BLASTER =
            ModBlocks.addonPlainCell(
                    Cursed.REG, "multiblock_cell_sol_blaster", CursedCellBuckets.SOL_BLASTER);

    public static final Reg.Handle<MultiblockCellBlock> APR_CORE_CELL =
            ModBlocks.addonPlainCell(
                    Cursed.REG, "apr_core_cell", CellBuckets.Plain.of(5, 18, MapColor.METAL));

    public static final Reg.Handle<APRCoreBlock> APR_CORE =
            Cursed.REG.blockItem(
                    "apr_core",
                    APRCoreBlock::new,
                    () ->
                            BlockBehaviour.Properties.of()
                                    .mapColor(MapColor.METAL)
                                    .strength(5, 18)
                                    .sound(SoundType.STONE)
                                    .noOcclusion()
                                    .requiresCorrectToolForDrops(),
                    APRCoreBlockItem::new);

    public static final Reg.Handle<APRFluidIOBlock> APR_PORT =
            Cursed.REG.blockItem(
                    "apr_port",
                    APRFluidIOBlock::new,
                    () ->
                            BlockBehaviour.Properties.of()
                                    .mapColor(MapColor.METAL)
                                    .strength(5, 5)
                                    .sound(SoundType.METAL)
                                    .requiresCorrectToolForDrops());

    public static final Reg.Handle<APRPowerOutletBlock> APR_OUTLET =
            Cursed.REG.blockItem(
                    "apr_outlet",
                    APRPowerOutletBlock::new,
                    () ->
                            BlockBehaviour.Properties.of()
                                    .mapColor(MapColor.METAL)
                                    .strength(5, 5)
                                    .sound(SoundType.METAL)
                                    .requiresCorrectToolForDrops());

    public static final Reg.Handle<CursedRealerSimBlock> RBMK_ROD_REALERSIM = channel(false);

    public static final Reg.Handle<CursedRealerSimBlock> RBMK_ROD_REALERSIM_MOD = channel(true);

    public static final Reg.Handle<TurbinePowerPortBlock> MODULAR_TURBINE_PORT = powerPort();

    public static final Reg.Handle<TurbineCoreBlock> MODULAR_TURBINE_CORE = core();

    public static final Reg.Handle<TurbineComponentBlock> MODULAR_TURBINE_SHAFT =
            component("modular_turbine_shaft", TurbinePart.shaft());

    public static final Reg.Handle<TurbineComponentBlock> MODULAR_TURBINE_2X2_BLADES =
            component(
                    "modular_turbine_2x2_blades", TurbinePart.blades(2, TurbinePart.Skin.DEFAULT));

    public static final Reg.Handle<TurbineComponentBlock> MODULAR_TURBINE_3X3_BLADES =
            component(
                    "modular_turbine_3x3_blades", TurbinePart.blades(3, TurbinePart.Skin.DEFAULT));

    public static final Reg.Handle<TurbineComponentBlock> MODULAR_TURBINE_5X5_BLADES =
            component(
                    "modular_turbine_5x5_blades", TurbinePart.blades(5, TurbinePart.Skin.DEFAULT));

    public static final Reg.Handle<TurbineComponentBlock> MODULAR_TURBINE_7X7_BLADES =
            component(
                    "modular_turbine_7x7_blades", TurbinePart.blades(7, TurbinePart.Skin.DEFAULT));

    public static final Reg.Handle<TurbineComponentBlock> MODULAR_TURBINE_9X9_BLADES =
            component(
                    "modular_turbine_9x9_blades", TurbinePart.blades(9, TurbinePart.Skin.DEFAULT));

    public static final Reg.Handle<TurbineComponentBlock> MODULAR_TURBINE_2X2_BLADES_GLASS =
            component(
                    "modular_turbine_2x2_blades_glass",
                    TurbinePart.blades(2, TurbinePart.Skin.GLASS));

    public static final Reg.Handle<TurbineComponentBlock> MODULAR_TURBINE_3X3_BLADES_GLASS =
            component(
                    "modular_turbine_3x3_blades_glass",
                    TurbinePart.blades(3, TurbinePart.Skin.GLASS));

    public static final Reg.Handle<TurbineComponentBlock> MODULAR_TURBINE_5X5_BLADES_GLASS =
            component(
                    "modular_turbine_5x5_blades_glass",
                    TurbinePart.blades(5, TurbinePart.Skin.GLASS));

    public static final Reg.Handle<TurbineComponentBlock> MODULAR_TURBINE_7X7_BLADES_GLASS =
            component(
                    "modular_turbine_7x7_blades_glass",
                    TurbinePart.blades(7, TurbinePart.Skin.GLASS));

    public static final Reg.Handle<TurbineComponentBlock> MODULAR_TURBINE_9X9_BLADES_GLASS =
            component(
                    "modular_turbine_9x9_blades_glass",
                    TurbinePart.blades(9, TurbinePart.Skin.GLASS));

    public static final Reg.Handle<TurbineComponentBlock> MODULAR_TURBINE_2X2_BLADES_SMOOTH =
            component(
                    "modular_turbine_2x2_blades_smooth",
                    TurbinePart.blades(2, TurbinePart.Skin.SMOOTH));

    public static final Reg.Handle<TurbineComponentBlock> MODULAR_TURBINE_3X3_BLADES_SMOOTH =
            component(
                    "modular_turbine_3x3_blades_smooth",
                    TurbinePart.blades(3, TurbinePart.Skin.SMOOTH));

    public static final Reg.Handle<TurbineComponentBlock> MODULAR_TURBINE_5X5_BLADES_SMOOTH =
            component(
                    "modular_turbine_5x5_blades_smooth",
                    TurbinePart.blades(5, TurbinePart.Skin.SMOOTH));

    public static final Reg.Handle<TurbineComponentBlock> MODULAR_TURBINE_7X7_BLADES_SMOOTH =
            component(
                    "modular_turbine_7x7_blades_smooth",
                    TurbinePart.blades(7, TurbinePart.Skin.SMOOTH));

    public static final Reg.Handle<TurbineComponentBlock> MODULAR_TURBINE_9X9_BLADES_SMOOTH =
            component(
                    "modular_turbine_9x9_blades_smooth",
                    TurbinePart.blades(9, TurbinePart.Skin.SMOOTH));

    public static final Reg.Handle<TurbineComponentBlock> MODULAR_TURBINE_2X2_BLADES_GLASS_SMOOTH =
            component(
                    "modular_turbine_2x2_blades_glass_smooth",
                    TurbinePart.blades(2, TurbinePart.Skin.GLASS_SMOOTH));

    public static final Reg.Handle<TurbineComponentBlock> MODULAR_TURBINE_3X3_BLADES_GLASS_SMOOTH =
            component(
                    "modular_turbine_3x3_blades_glass_smooth",
                    TurbinePart.blades(3, TurbinePart.Skin.GLASS_SMOOTH));

    public static final Reg.Handle<TurbineComponentBlock> MODULAR_TURBINE_5X5_BLADES_GLASS_SMOOTH =
            component(
                    "modular_turbine_5x5_blades_glass_smooth",
                    TurbinePart.blades(5, TurbinePart.Skin.GLASS_SMOOTH));

    public static final Reg.Handle<TurbineComponentBlock> MODULAR_TURBINE_7X7_BLADES_GLASS_SMOOTH =
            component(
                    "modular_turbine_7x7_blades_glass_smooth",
                    TurbinePart.blades(7, TurbinePart.Skin.GLASS_SMOOTH));

    public static final Reg.Handle<TurbineComponentBlock> MODULAR_TURBINE_9X9_BLADES_GLASS_SMOOTH =
            component(
                    "modular_turbine_9x9_blades_glass_smooth",
                    TurbinePart.blades(9, TurbinePart.Skin.GLASS_SMOOTH));

    public static final Reg.Handle<TurbineComponentBlock> MODULAR_TURBINE_3X3_SEPARATOR =
            component("modular_turbine_3x3_separator", TurbinePart.separator(3));

    public static final Reg.Handle<TurbineComponentBlock> MODULAR_TURBINE_5X5_SEPARATOR =
            component("modular_turbine_5x5_separator", TurbinePart.separator(5));

    public static final Reg.Handle<TurbineComponentBlock> MODULAR_TURBINE_7X7_SEPARATOR =
            component("modular_turbine_7x7_separator", TurbinePart.separator(7));

    public static final Reg.Handle<TurbineComponentBlock> MODULAR_TURBINE_9X9_SEPARATOR =
            component("modular_turbine_9x9_separator", TurbinePart.separator(9));

    public static final Reg.Handle<TurbineComponentBlock> MODULAR_TURBINE_3X3_PORT_TOP =
            fluidPort("modular_turbine_3x3_port_top", 3, TurbineFluidPortBlock.Position.TOP);

    public static final Reg.Handle<TurbineComponentBlock> MODULAR_TURBINE_5X5_PORT_TOP =
            fluidPort("modular_turbine_5x5_port_top", 5, TurbineFluidPortBlock.Position.TOP);

    public static final Reg.Handle<TurbineComponentBlock> MODULAR_TURBINE_7X7_PORT_TOP =
            fluidPort("modular_turbine_7x7_port_top", 7, TurbineFluidPortBlock.Position.TOP);

    public static final Reg.Handle<TurbineComponentBlock> MODULAR_TURBINE_9X9_PORT_TOP =
            fluidPort("modular_turbine_9x9_port_top", 9, TurbineFluidPortBlock.Position.TOP);

    public static final Reg.Handle<TurbineComponentBlock> MODULAR_TURBINE_3X3_PORT_SIDE =
            fluidPort("modular_turbine_3x3_port_side", 3, TurbineFluidPortBlock.Position.SIDE);

    public static final Reg.Handle<TurbineComponentBlock> MODULAR_TURBINE_5X5_PORT_SIDE =
            fluidPort("modular_turbine_5x5_port_side", 5, TurbineFluidPortBlock.Position.SIDE);

    public static final Reg.Handle<TurbineComponentBlock> MODULAR_TURBINE_7X7_PORT_SIDE =
            fluidPort("modular_turbine_7x7_port_side", 7, TurbineFluidPortBlock.Position.SIDE);

    public static final Reg.Handle<TurbineComponentBlock> MODULAR_TURBINE_9X9_PORT_SIDE =
            fluidPort("modular_turbine_9x9_port_side", 9, TurbineFluidPortBlock.Position.SIDE);

    public static final Reg.Handle<TurbineComponentBlock> MODULAR_TURBINE_3X3_PORT_INLINE =
            fluidPort("modular_turbine_3x3_port_inline", 3, TurbineFluidPortBlock.Position.INLINE);

    public static final Reg.Handle<TurbineComponentBlock> MODULAR_TURBINE_5X5_PORT_INLINE =
            fluidPort("modular_turbine_5x5_port_inline", 5, TurbineFluidPortBlock.Position.INLINE);

    public static final Reg.Handle<TurbineComponentBlock> MODULAR_TURBINE_7X7_PORT_INLINE =
            fluidPort("modular_turbine_7x7_port_inline", 7, TurbineFluidPortBlock.Position.INLINE);

    public static final Reg.Handle<TurbineComponentBlock> MODULAR_TURBINE_9X9_PORT_INLINE =
            fluidPort("modular_turbine_9x9_port_inline", 9, TurbineFluidPortBlock.Position.INLINE);

    public static final Reg.Handle<TurbineComponentBlock> MODULAR_TURBINE_2X2_FLYWHEEL =
            component("modular_turbine_2x2_flywheel", TurbinePart.flywheel(2));

    public static final Reg.Handle<TurbineComponentBlock> MODULAR_TURBINE_3X3_FLYWHEEL =
            component("modular_turbine_3x3_flywheel", TurbinePart.flywheel(3));

    public static final Reg.Handle<TurbineComponentBlock> MODULAR_TURBINE_5X5_FLYWHEEL =
            component("modular_turbine_5x5_flywheel", TurbinePart.flywheel(5));

    public static final Reg.Handle<TurbineComponentBlock> MODULAR_TURBINE_7X7_FLYWHEEL =
            component("modular_turbine_7x7_flywheel", TurbinePart.flywheel(7));

    public static final Reg.Handle<TurbineComponentBlock> MODULAR_TURBINE_9X9_FLYWHEEL =
            component("modular_turbine_9x9_flywheel", TurbinePart.flywheel(9));

    public static final Reg.Handle<TurbineComponentBlock> MODULAR_TURBINE_3X3_GENERATOR =
            component("modular_turbine_3x3_generator", TurbinePart.generator());

    public static final List<Reg.Handle<? extends Block>> MODULAR_TURBINES =
            List.of(
                    MODULAR_TURBINE_PORT,
                    MODULAR_TURBINE_CORE,
                    MODULAR_TURBINE_SHAFT,
                    MODULAR_TURBINE_2X2_BLADES,
                    MODULAR_TURBINE_3X3_BLADES,
                    MODULAR_TURBINE_5X5_BLADES,
                    MODULAR_TURBINE_7X7_BLADES,
                    MODULAR_TURBINE_9X9_BLADES,
                    MODULAR_TURBINE_2X2_BLADES_GLASS,
                    MODULAR_TURBINE_3X3_BLADES_GLASS,
                    MODULAR_TURBINE_5X5_BLADES_GLASS,
                    MODULAR_TURBINE_7X7_BLADES_GLASS,
                    MODULAR_TURBINE_9X9_BLADES_GLASS,
                    MODULAR_TURBINE_2X2_BLADES_SMOOTH,
                    MODULAR_TURBINE_3X3_BLADES_SMOOTH,
                    MODULAR_TURBINE_5X5_BLADES_SMOOTH,
                    MODULAR_TURBINE_7X7_BLADES_SMOOTH,
                    MODULAR_TURBINE_9X9_BLADES_SMOOTH,
                    MODULAR_TURBINE_2X2_BLADES_GLASS_SMOOTH,
                    MODULAR_TURBINE_3X3_BLADES_GLASS_SMOOTH,
                    MODULAR_TURBINE_5X5_BLADES_GLASS_SMOOTH,
                    MODULAR_TURBINE_7X7_BLADES_GLASS_SMOOTH,
                    MODULAR_TURBINE_9X9_BLADES_GLASS_SMOOTH,
                    MODULAR_TURBINE_3X3_SEPARATOR,
                    MODULAR_TURBINE_5X5_SEPARATOR,
                    MODULAR_TURBINE_7X7_SEPARATOR,
                    MODULAR_TURBINE_9X9_SEPARATOR,
                    MODULAR_TURBINE_3X3_PORT_TOP,
                    MODULAR_TURBINE_5X5_PORT_TOP,
                    MODULAR_TURBINE_7X7_PORT_TOP,
                    MODULAR_TURBINE_9X9_PORT_TOP,
                    MODULAR_TURBINE_3X3_PORT_SIDE,
                    MODULAR_TURBINE_5X5_PORT_SIDE,
                    MODULAR_TURBINE_7X7_PORT_SIDE,
                    MODULAR_TURBINE_9X9_PORT_SIDE,
                    MODULAR_TURBINE_3X3_PORT_INLINE,
                    MODULAR_TURBINE_5X5_PORT_INLINE,
                    MODULAR_TURBINE_7X7_PORT_INLINE,
                    MODULAR_TURBINE_9X9_PORT_INLINE,
                    MODULAR_TURBINE_2X2_FLYWHEEL,
                    MODULAR_TURBINE_3X3_FLYWHEEL,
                    MODULAR_TURBINE_5X5_FLYWHEEL,
                    MODULAR_TURBINE_7X7_FLYWHEEL,
                    MODULAR_TURBINE_9X9_FLYWHEEL,
                    MODULAR_TURBINE_3X3_GENERATOR);

    public static final Reg.Handle<MultiblockCellBlock> MULTIBLOCK_CELL_MODULAR_TURBINE =
            ModBlocks.addonPlainCell(
                    Cursed.REG,
                    "multiblock_cell_modular_turbine",
                    CellBuckets.Plain.of(5, 30, MapColor.METAL));

    public static final Reg.Handle<RTGHeaterBlock> HEATER_RT =
            Cursed.REG.blockItem(
                    "heater_rt",
                    RTGHeaterBlock::new,
                    CursedBlocks::heatConsumerProperties,
                    HeatConsumerBlockItem::new);

    public static final Reg.Handle<HPBoilerBlock> HP_BOILER =
            Cursed.REG.blockItem(
                    "hp_boiler",
                    HPBoilerBlock::new,
                    CursedBlocks::heatConsumerProperties,
                    HeatConsumerBlockItem::new);

    public static final Reg.Handle<CoolantHeatexBlock> COOLANT_HEATEX =
            Cursed.REG.blockItem(
                    "coolant_heatex",
                    CoolantHeatexBlock::new,
                    () ->
                            BlockBehaviour.Properties.of()
                                    .mapColor(MapColor.METAL)
                                    .strength(5, 6)
                                    .noOcclusion()
                                    .requiresCorrectToolForDrops(),
                    CoolantHeatexBlockItem::new);

    public static final Reg.Handle<RTGBlastFurnaceBlock> MACHINE_DIFURNACE_RTG =
            Cursed.REG.blockItem(
                    "machine_difurnace_rtg",
                    RTGBlastFurnaceBlock::new,
                    () ->
                            BlockBehaviour.Properties.of()
                                    .mapColor(MapColor.METAL)
                                    .strength(5, 10)
                                    .requiresCorrectToolForDrops()
                                    .lightLevel(
                                            state ->
                                                    state.getValue(RTGBlastFurnaceBlock.LIT)
                                                            ? 15
                                                            : 0));

    public static final Reg.Handle<Block> LWR_CASING =
            Cursed.REG
                    .blockItem(
                            "lwr_casing",
                            Block::new,
                            () ->
                                    BlockBehaviour.Properties.of()
                                            .mapColor(MapColor.METAL)
                                            .strength(24, 165)
                                            .sound(SoundType.STONE)
                                            .requiresCorrectToolForDrops(),
                            PWRBasicItem::new)
                    .afterRegistration(RadiationSystemNT::markRadResistant);

    public static final Reg.Handle<PWRPassiveBlock> LWR_CHANNEL =
            part("lwr_channel", "tile.lwr_channel.name", PWRPassiveBlock.Kind.CHANNEL);

    public static final Reg.Handle<PWRPassiveBlock> REACTOR_CONDUCTOR =
            part("reactor_conductor", "tile.lwr_conductor.name", PWRPassiveBlock.Kind.CONDUCTOR);

    public static final Reg.Handle<PWRPassiveBlock> LWR_EXCHANGER =
            part("lwr_exchanger", "tile.lwr_exchanger.name", PWRPassiveBlock.Kind.EXCHANGER);

    public static final Reg.Handle<PWRPortBlock> LWR_PORT =
            Cursed.REG
                    .blockItem(
                            "lwr_port",
                            PWRPortBlock::new,
                            () ->
                                    BlockBehaviour.Properties.of()
                                            .mapColor(MapColor.METAL)
                                            .strength(275, 165)
                                            .sound(SoundType.STONE)
                                            .requiresCorrectToolForDrops(),
                            PWRBasicItem::new)
                    .afterRegistration(RadiationSystemNT::markRadResistant);

    public static final Reg.Handle<PWRFuelBlock> LWR_ELEMENT =
            fuel(
                    "lwr_element",
                    true,
                    "leafia:block/pwr/pwr_fuel_side",
                    "leafia:block/pwr/pwr_fuel_top");

    public static final Reg.Handle<PWRFuelBlock> REACTOR_ELEMENT =
            fuel(
                    "reactor_element",
                    false,
                    "leafia:block/reactor_element_side",
                    "leafia:block/reactor_element_top");

    public static final Reg.Handle<PWRFuelBlock> REACTOR_ELEMENT_BLANK =
            fuel(
                    "reactor_element_blank",
                    false,
                    "leafia:block/reactor_element_base",
                    "leafia:block/reactor_element_top");

    public static final Reg.Handle<PWRControlBlock> LWR_CONTROL = control("lwr_control", true);

    public static final Reg.Handle<PWRControlBlock> REACTOR_CONTROL =
            control("reactor_control", false);

    public static final Reg.Handle<PWRPeripheralBlock> LWR_SIGNAL =
            pwrPeripheralPart(
                    "lwr_signal",
                    PWRPeripheralBlock.Kind.COMPUTER,
                    "leafia:block/pwr/pwr_control_port");

    public static final Reg.Handle<PWRPeripheralBlock> LWR_OCCS_IN =
            pwrPeripheralPart(
                    "lwr_occs_in", PWRPeripheralBlock.Kind.INLET, "leafia:block/pwr/pwr_occs_in");

    public static final Reg.Handle<PWRPeripheralBlock> LWR_OCCS_OUT =
            pwrPeripheralPart(
                    "lwr_occs_out",
                    PWRPeripheralBlock.Kind.OUTLET,
                    "leafia:block/pwr/pwr_occs_out");

    public static final Reg.Handle<PWRTerminalBlock> LWR_TERMINAL =
            terminal(
                    "lwr_terminal",
                    "leafia:block/pwr/pwr_controller",
                    "leafia:block/pwr/pwr_casing_blank",
                    275,
                    165);

    public static final Reg.Handle<PWRTerminalBlock> REACTOR_HATCH =
            terminal(
                    "reactor_hatch",
                    "leafia:block/pwr/reactor_hatch",
                    "hbm:block/brick_concrete",
                    5,
                    96);

    public static final Reg.Handle<PWRTerminalBlock> REACTOR_HATCH_ALT =
            terminal(
                    "reactor_hatch_alt",
                    "leafia:block/pwr/reactor_hatch_alt",
                    "hbm:block/brick_concrete",
                    5,
                    96);

    public static final Reg.Handle<RBMKSmokeBlock> PRIBRIS_SMOKE =
            Cursed.REG.blockItem(
                    "pribris_smoke",
                    RBMKSmokeBlock::new,
                    () ->
                            BlockBehaviour.Properties.of()
                                    .mapColor(MapColor.METAL)
                                    .strength(50, 60_000_000_000F * 3F / 5F)
                                    .requiresCorrectToolForDrops()
                                    .noOcclusion()
                                    .isRedstoneConductor((state, level, position) -> false));

    public static final Reg.Handle<AMSBaseBlock> AMS_BASE =
            Cursed.REG.blockItem(
                    "ams_base", AMSBaseBlock::new, CursedBlocks::amsProperties, AMSBlockItem::new);

    public static final Reg.Handle<AMSDriverBlock> AMS_EMITTER =
            driver("ams_emitter", true, "Circle");

    public static final Reg.Handle<AMSDriverBlock> AMS_LIMITER =
            driver("ams_limiter", false, "Cube.001_Cube.002");

    public static final Reg.Handle<SlopBlock> SLOP_REACTOR =
            Cursed.REG.blockItem(
                    "slop_reactor",
                    SlopBlock::new,
                    () ->
                            BlockBehaviour.Properties.of()
                                    .mapColor(MapColor.METAL)
                                    .strength(0, 0)
                                    .sound(SoundType.STONE)
                                    .requiresCorrectToolForDrops(),
                    (block, properties) -> new DescBlockItem(block, properties, 8));

    public static final Reg.Handle<NukeChudBlock> NUKE_CHUD =
            Cursed.REG.blockItem(
                    "nuke_chud",
                    NukeChudBlock::new,
                    () ->
                            BlockBehaviour.Properties.of()
                                    .mapColor(MapColor.METAL)
                                    .strength(5, 3600)
                                    .noOcclusion()
                                    .requiresCorrectToolForDrops()
                                    .isRedstoneConductor(CursedBlocks::never)
                                    .isSuffocating(CursedBlocks::never)
                                    .isViewBlocking((state, level, pos, nearPlaneBox) -> false),
                    (block, properties) ->
                            new DescBlockItem(block, properties, 2, DescBlockItem.Desc.PLAIN));

    public static final Reg.Handle<ElevatorPulleyBlock> ELEVATOR_PULLEY =
            Cursed.REG.blockItem(
                    "elevator_pulley", ElevatorPulleyBlock::new, CursedBlocks::elevatorProperties);

    public static final Reg.Handle<ElevatorShaftBlock> ELEVATOR_SHAFT =
            Cursed.REG.blockItem(
                    "elevator_shaft", ElevatorShaftBlock::new, CursedBlocks::elevatorProperties);

    public static final Reg.Handle<ElevatorBufferBlock> ELEVATOR_BUFFER =
            Cursed.REG.blockItem(
                    "elevator_buffer", ElevatorBufferBlock::new, CursedBlocks::elevatorProperties);

    public static final Reg.Handle<ElevatorFloorBlock> ELEVATOR_S6FLOOR =
            floor("elevator_s6floor", false);

    public static final Reg.Handle<ElevatorFloorBlock> ELEVATOR_SKYLIFTFLOOR =
            floor("elevator_skyliftfloor", true);

    public static final Reg.Handle<ElevatorLightBlock> ELEVATOR_LIGHT =
            Cursed.REG.blockItem(
                    "elevator_light",
                    ElevatorLightBlock::new,
                    () ->
                            BlockBehaviour.Properties.of()
                                    .air()
                                    .replaceable()
                                    .noCollision()
                                    .noOcclusion()
                                    .noLootTable()
                                    .lightLevel(state -> 15));

    public static final Reg.Handle<RegexFilterBlock> REGEX_FILTER =
            Cursed.REG.blockItem(
                    "regex_filter",
                    RegexFilterBlock::new,
                    () ->
                            BlockBehaviour.Properties.of()
                                    .mapColor(MapColor.METAL)
                                    .strength(.1F, 6)
                                    .sound(ModSoundTypes.PIPE)
                                    .noOcclusion()
                                    .requiresCorrectToolForDrops());

    public static final Reg.Handle<ReactorDoorBlock> REACTOR_DOOR =
            Cursed.REG
                    .blockItem(
                            "reactor_door",
                            ReactorDoorBlock::new,
                            () ->
                                    BlockBehaviour.Properties.of()
                                            .mapColor(MapColor.METAL)
                                            .strength(150, 8100)
                                            .noOcclusion()
                                            .dynamicShape()
                                            .forceSolidOn()
                                            .requiresCorrectToolForDrops(),
                            ReactorDoorContent.Item::new)
                    .afterRegistration(
                            block ->
                                    RadiationSystemNT.markRadResistant(
                                            block, state -> !state.getValue(GenericDoorBlock.OPEN)))
                    .bakedBy(() -> new ReactorDoorModel());

    public static final Reg.Handle<MultiblockCellBlock> MULTIBLOCK_CELL_REACTOR_DOOR =
            ModBlocks.addonPlainCell(
                    Cursed.REG,
                    "multiblock_cell_reactor_door",
                    CursedCellBuckets.REACTOR_DOOR.traits(MultiblockCellBlock.SOUND_STONE, true));

    public static final RegistryHandle<MultiblockGeometryCellBlock>
            MULTIBLOCK_GEOMETRY_CELL_DOOR_SEALED_H150_R8100_M44 =
                    ModBlocks.addonGeometryCell(
                            Cursed.REG,
                            CellBuckets.addAddonGeometry(
                                    GeometryCellPartition.DOOR_SEALED,
                                    CursedCellBuckets.REACTOR_DOOR,
                                    2));

    public static final Reg.Handle<CursedDoorBlock> CRIMSON_DOOR_SMALL =
            door("crimson_door_small", CrimsonDoors.SMALL);

    public static final Reg.Handle<CursedDoorBlock> CRIMSON_DOOR_LARGE =
            door("crimson_door_large", CrimsonDoors.LARGE);

    public static final Reg.Handle<MultiblockCellBlock> MULTIBLOCK_CELL_CRIMSON_DOOR =
            ModBlocks.addonPlainCell(
                    Cursed.REG,
                    "multiblock_cell_crimson_door",
                    CursedCellBuckets.CRIMSON_DOOR.traits(MultiblockCellBlock.SOUND_STONE, true));

    public static final RegistryHandle<MultiblockGeometryCellBlock>
            MULTIBLOCK_GEOMETRY_CELL_DOOR_SEALED_H150_R81000_M45 =
                    ModBlocks.addonGeometryCell(
                            Cursed.REG,
                            CellBuckets.addAddonGeometry(
                                    GeometryCellPartition.DOOR_SEALED,
                                    CursedCellBuckets.CRIMSON_DOOR,
                                    6));

    public static final Reg.Handle<PinkDoorBlock> DOOR_FUCKOFF =
            Cursed.REG.blockItem(
                    "door_fuckoff",
                    PinkDoorBlock::new,
                    () -> BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_DOOR),
                    PinkDoorItem::new);

    private static Reg.Handle<TurbineComponentBlock> component(String name, TurbinePart part) {
        return ModularTurbines.declaration(
                Cursed.REG.blockItem(
                        name,
                        properties -> new TurbineComponentBlock(part, properties),
                        ModularTurbines::properties),
                name,
                part);
    }

    private static Reg.Handle<TurbineComponentBlock> fluidPort(
            String name, int size, TurbineFluidPortBlock.Position position) {
        return ModularTurbines.declaration(
                Cursed.REG.blockItem(
                        name,
                        properties -> new TurbineFluidPortBlock(size, position, properties),
                        ModularTurbines::properties),
                name,
                TurbinePart.port(size, position == TurbineFluidPortBlock.Position.INLINE));
    }

    private static Reg.Handle<TurbineCoreBlock> core() {
        return ModularTurbines.declaration(
                Cursed.REG.blockItem(
                        "modular_turbine_core", TurbineCoreBlock::new, ModularTurbines::properties),
                "modular_turbine_core",
                TurbinePart.core());
    }

    private static Reg.Handle<TurbinePowerPortBlock> powerPort() {
        return Cursed.REG.blockItem(
                "modular_turbine_port",
                TurbinePowerPortBlock::new,
                () ->
                        BlockBehaviour.Properties.of()
                                .mapColor(MapColor.METAL)
                                .strength(5, 6)
                                .requiresCorrectToolForDrops());
    }

    private static boolean never(BlockState state, BlockGetter level, BlockPos pos) {
        return false;
    }

    private static Reg.Handle<CursedDoorBlock> door(String name, CrimsonDoors.Crimson type) {
        return Cursed.REG
                .blockItem(
                        name,
                        properties -> new CursedDoorBlock(properties, type),
                        () ->
                                BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.METAL)
                                        .strength(150, 81000)
                                        .noOcclusion()
                                        .dynamicShape()
                                        .forceSolidOn()
                                        .requiresCorrectToolForDrops())
                .afterRegistration(
                        block ->
                                RadiationSystemNT.markRadResistant(
                                        block, state -> !state.getValue(GenericDoorBlock.OPEN)))
                .bakedBy(() -> new DoorModel());
    }

    private static Reg.Handle<Block> bricks(String suffix, String variant, boolean resistant) {
        return Cursed.REG
                .blockItem(
                        "brick_concrete_dark" + suffix,
                        Block::new,
                        () ->
                                BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.STONE)
                                        .strength(15.0F, 96.0F)
                                        .sound(SoundType.STONE)
                                        .requiresCorrectToolForDrops(),
                        BlastInfoBlockItem::new)
                .afterRegistration(
                        block -> {
                            if (resistant) RadiationSystemNT.markRadResistant(block);
                        });
    }

    private static List<CursedBuildingBlocks.Mixed> createMixed() {
        List<CursedBuildingBlocks.Mixed> result = new ArrayList<>();
        List<CursedMixedMaterials.Material> materials = CursedMixedMaterials.ALL;
        for (int i = 0; i < materials.size() - 1; i++) {
            for (int j = i + 1; j < materials.size(); j++) {
                CursedMixedMaterials.Material a = materials.get(i);
                CursedMixedMaterials.Material b = materials.get(j);
                String id = "concrete__mixed_" + a.alias() + "_" + b.alias();
                String sheet = "leafia:block/building/mixed/" + id;
                String aTexture = "leafia:block/building/mixed/" + a.texture();
                String bTexture = "leafia:block/building/mixed/" + b.texture();
                Reg.Handle<MixedConcreteBlock> block =
                        Cursed.REG.blockItem(
                                id,
                                MixedConcreteBlock::new,
                                () ->
                                        BlockBehaviour.Properties.of()
                                                .mapColor(MapColor.STONE)
                                                .strength(15.0F, 84.0F)
                                                .sound(SoundType.STONE)
                                                .requiresCorrectToolForDrops(),
                                BlastInfoBlockItem::new);
                result.add(new CursedBuildingBlocks.Mixed(a, b, block));
            }
        }
        return List.copyOf(result);
    }

    private static Reg.Handle<CursedDigammaBuildingBlock> digamma(String id) {
        return Cursed.REG.blockItem(
                id,
                CursedDigammaBuildingBlock::new,
                () ->
                        BlockBehaviour.Properties.of()
                                .mapColor(MapColor.METAL)
                                .strength(15, 3900000)
                                .sound(SoundType.STONE)
                                .randomTicks()
                                .requiresCorrectToolForDrops(),
                CursedBuildingBlastInfoItem::new);
    }

    public static String texture(int level, int variant) {
        return "leafia:block/digamma/sellafield_slaked"
                + (variant == 0 ? "" : "_" + variant)
                + "-"
                + level
                + "-copy";
    }

    private static Reg.Handle<? extends Block> cursedWasteRegister(CursedWasteContent.Kind kind) {

        Function<BlockBehaviour.Properties, Block> factory =
                kind == CursedWasteContent.Kind.ICE
                        ? CursedWasteIceBlock::new
                        : kind == CursedWasteContent.Kind.SNOW_LAYER
                                ? CursedWasteLayerBlock::new
                                : kind == CursedWasteContent.Kind.SCORCHED
                                        ? CursedScorchedBlock::new
                                        : kind.falling
                                                ? CursedWasteFallingBlock::new
                                                : kind.metaItem
                                                        ? CursedWasteHazardBlock::new
                                                        : CursedWasteBlock::new;

        var handle =
                kind.metaItem
                        ? Cursed.REG.blockItem(
                                kind.id, factory, () -> properties(kind), CursedWasteBlockItem::new)
                        : Cursed.REG.blockItem(kind.id, factory, () -> properties(kind));

        if (kind.bottomTop && kind != CursedWasteContent.Kind.SCORCHED)
            ;

        return handle;
    }

    public static void cursedWasteRegister() {

        for (int index = 0; index < WASTE_BLOCKS.size(); index++) {

            var handle = WASTE_BLOCKS.get(index);
            var kind = CursedWasteContent.Kind.values()[index];
            int count = kind.metaItem ? 7 : 1;

            for (int grade = 0; grade < count; grade++) {

                int selected = kind.metaItem ? grade : kind.minimum;

                CursedCreativeContents.append(
                        CreativeContents.Tab.BLOCKS, () -> stack(handle, selected));
            }
        }
    }

    public static ItemStack stack(Reg.Handle<? extends Block> handle, int grade) {

        CursedWasteContent.state(handle, grade);
        var stack = new ItemStack(handle.get());

        if (grade != 0)
            stack.set(
                    DataComponents.BLOCK_STATE,
                    new BlockItemStateProperties(Map.of("contamination", Integer.toString(grade))));

        return stack;
    }

    private static BlockBehaviour.Properties properties(CursedWasteContent.Kind kind) {

        if (kind == CursedWasteContent.Kind.ICE)
            return BlockBehaviour.Properties.ofFullCopy(Blocks.ICE)
                    .strength(kind.hardness, kind.resistance);

        var p =
                BlockBehaviour.Properties.of()
                        .mapColor(kind.mapColor)
                        .strength(kind.hardness, kind.resistance)
                        .sound(kind.sound);

        if (kind.metaItem) p.requiresCorrectToolForDrops();
        else
            p.isValidSpawn(
                    (state, level, pos, type) ->
                            type.builtInRegistryHolder().is(HbmEntityTypeTags.RADIATION_IMMUNE));

        if (kind == CursedWasteContent.Kind.SNOW_LAYER)
            p.noOcclusion()
                    .replaceable()
                    .forceSolidOff()
                    .pushReaction(((PushReaction) (PushReaction.POPPED)));

        if (kind == CursedWasteContent.Kind.SNOW_BLOCK)
            p.noOcclusion()
                    .replaceable()
                    .forceSolidOff()
                    .pushReaction(((PushReaction) (PushReaction.POPPED)))
                    .isValidSpawn((state, level, pos, type) -> false)
                    .isRedstoneConductor((state, level, pos) -> false);

        return p;
    }

    private static List<Reg.Handle<LetterSignBlock>> create() {
        var blocks = new ArrayList<Reg.Handle<LetterSignBlock>>();
        for (char value : "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ".toCharArray()) {
            String letter = Character.toString(value);
            var handle =
                    Cursed.REG.blockItem(
                            "letter_sign_" + Character.toLowerCase(value),
                            properties -> new LetterSignBlock(letter, properties),
                            () ->
                                    BlockBehaviour.Properties.of()
                                            .mapColor(MapColor.METAL)
                                            .strength(5)
                                            .sound(SoundType.STONE)
                                            .noCollision()
                                            .noOcclusion()
                                            .requiresCorrectToolForDrops());
            blocks.add(handle);
        }
        return List.copyOf(blocks);
    }

    private static Reg.Handle<CursedGradedEarthBlock> pwrFalloutRegister(
            String id, boolean mycelium) {
        return Cursed.REG.blockItem(
                id,
                properties -> new CursedGradedEarthBlock(properties, mycelium),
                () ->
                        BlockBehaviour.Properties.of()
                                .mapColor(MapColor.GRASS)
                                .strength(.5F, .6F)
                                .sound(SoundType.GRAVEL)
                                .randomTicks()
                                .lightLevel(state -> mycelium ? 3 : 0)
                                .isValidSpawn(
                                        (state, level, pos, type) ->
                                                type.builtInRegistryHolder()
                                                        .is(HbmEntityTypeTags.RADIATION_IMMUNE)));
    }

    public static void pwrFalloutRegister() {
        CursedCreativeContents.append(
                CreativeContents.Tab.BLOCKS, () -> new ItemStack(WASTE_MYCELIUM.get()));
        CursedCreativeContents.append(
                CreativeContents.Tab.BLOCKS, () -> new ItemStack(WASTE_EARTH.get()));
        CursedCreativeContents.append(
                CreativeContents.Tab.PARTS, () -> new ItemStack(WASTE_GRASS_TALL.get()));
    }

    private static Reg.Handle<AmspBlock> block(
            String name, AmspBlock.Kind kind, String model, float offsetY) {
        return Cursed.REG.blockItem(
                name,
                properties -> new AmspBlock(kind, properties),
                () ->
                        BlockBehaviour.Properties.of()
                                .mapColor(MapColor.METAL)
                                .strength(25, 36)
                                .noOcclusion()
                                .requiresCorrectToolForDrops(),
                AmspBlockItem::new);
    }

    private static BlockBehaviour.Properties heatConsumerProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(5, 6)
                .requiresCorrectToolForDrops()
                .noOcclusion();
    }

    private static Reg.Handle<AMSDriverBlock> driver(String name, boolean emitter, String object) {
        return Cursed.REG.blockItem(
                name,
                properties -> new AMSDriverBlock(emitter, properties),
                CursedBlocks::amsProperties,
                AMSBlockItem::new);
    }

    private static BlockBehaviour.Properties amsProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(5, 60)
                .sound(SoundType.STONE)
                .noOcclusion()
                .requiresCorrectToolForDrops()
                .isValidSpawn((state, level, position, type) -> false);
    }

    public static String sprite(APRComponentBlock.Type type) {
        return "leafia:block/apr/"
                + switch (type) {
                    case SUPPORT -> "apr_support";
                    case HULL -> "apr_empty";
                    case HULL_ASSEMBLED -> "apr_hull";
                    case PLATING -> "apr_plating";
                    case PLATING_DARK -> "apr_plating_dark";
                    case BLADES -> "apr_blades";
                    case MECHANICAL -> "apr_parts";
                    case COIL -> "hadron_coil_gold";
                };
    }

    private static Reg.Handle<DfcMachineBlock> dfcBlock(
            String name, DfcMachineBlock.Kind kind, String particle) {
        return Cursed.REG
                .blockItem(
                        name,
                        p -> new DfcMachineBlock(kind, p),
                        () ->
                                BlockBehaviour.Properties.of()
                                        .strength(5, 30)
                                        .requiresCorrectToolForDrops()
                                        .noOcclusion())
                .bakedBy(
                        () ->
                                new DfcConditionalModel.Declaration(
                                        switch (kind) {
                                            case REINFORCED -> DfcModelParts.Kind.REINFORCED;
                                            case EXCHANGER -> DfcModelParts.Kind.EXCHANGER;
                                            case CREATIVE -> DfcModelParts.Kind.CREATIVE;
                                            case PULSER -> DfcModelParts.Kind.PULSER;
                                        }));
    }

    private static Reg.Handle<ElevatorFloorBlock> floor(String id, boolean skylift) {
        return Cursed.REG
                .blockItem(
                        id,
                        properties -> new ElevatorFloorBlock(skylift, properties),
                        () -> elevatorProperties())
                .bakedBy(() -> new ElevatorFloorModel());
    }

    private static BlockBehaviour.Properties elevatorProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(15)
                .sound(SoundType.STONE)
                .noOcclusion()
                .requiresCorrectToolForDrops()
                .isValidSpawn((state, level, position, type) -> false);
    }

    private static int rotation(Direction facing) {
        return switch (facing) {
            case NORTH -> 180;
            case SOUTH -> 0;
            case WEST -> 90;
            case EAST -> 270;
            default -> throw new IllegalArgumentException("Vertical elevator facing");
        };
    }

    private static int shaftRotation(Direction facing) {
        return switch (facing) {
            case NORTH -> 90;
            case EAST -> 180;
            case SOUTH -> 270;
            case WEST -> 0;
            default -> throw new IllegalArgumentException("Vertical elevator facing");
        };
    }

    private static BlockBehaviour.Properties msrProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(12, 12)
                .sound(SoundType.STONE)
                .requiresCorrectToolForDrops();
    }

    private static Reg.Handle<PWRPassiveBlock> part(
            String id, String key, PWRPassiveBlock.Kind kind) {
        return Cursed.REG.blockItem(
                id,
                properties -> new PWRPassiveBlock(properties, kind),
                () ->
                        BlockBehaviour.Properties.of()
                                .mapColor(MapColor.METAL)
                                .strength(8, 27)
                                .sound(
                                        kind == PWRPassiveBlock.Kind.EXCHANGER
                                                ? SoundType.METAL
                                                : PWR_BASIC_TUBE)
                                .requiresCorrectToolForDrops(),
                PWRBasicItem::new);
    }

    private static Reg.Handle<PWRControlBlock> control(String id, boolean modern) {
        String mesh = "models/leafia/pwr_control_" + (modern ? "final" : "classic") + ".obj";
        String side =
                modern ? "leafia:block/pwr/pwr_control_side" : "leafia:block/reactor_control_side";
        String top =
                modern ? "leafia:block/pwr/pwr_control_top" : "leafia:block/reactor_control_top";
        return Cursed.REG
                .blockItem(
                        id,
                        properties -> new PWRControlBlock(properties, modern),
                        () ->
                                BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.METAL)
                                        .strength(modern ? 8 : 5, modern ? 27 : 6)
                                        .sound(SoundType.METAL)
                                        .noOcclusion()
                                        .requiresCorrectToolForDrops(),
                        PWRBasicItem::new)
                .bakedBy(() -> new PWRControlModel.Family());
    }

    private static Reg.Handle<PWRFuelBlock> fuel(
            String id, boolean modern, String side, String top) {
        return Cursed.REG.blockItem(
                id,
                properties -> new PWRFuelBlock(properties, modern),
                () ->
                        BlockBehaviour.Properties.of()
                                .mapColor(MapColor.METAL)
                                .strength(modern ? 8 : 5, modern ? 27 : 6)
                                .sound(CursedBlocks.PWR_BASIC_TUBE)
                                .requiresCorrectToolForDrops(),
                PWRBasicItem::new);
    }

    private static Reg.Handle<PWRPeripheralBlock> pwrPeripheralPart(
            String id, PWRPeripheralBlock.Kind kind, String sprite) {
        return Cursed.REG
                .blockItem(
                        id,
                        properties -> new PWRPeripheralBlock(properties, kind),
                        () ->
                                BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.METAL)
                                        .strength(275, 165)
                                        .sound(SoundType.STONE)
                                        .requiresCorrectToolForDrops(),
                        PWRBasicItem::new)
                .afterRegistration(RadiationSystemNT::markRadResistant);
    }

    private static Reg.Handle<PWRTerminalBlock> terminal(
            String id, String front, String body, float hardness, float resistance) {
        return Cursed.REG
                .blockItem(
                        id,
                        PWRTerminalBlock::new,
                        () ->
                                BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.METAL)
                                        .strength(hardness, resistance)
                                        .sound(SoundType.STONE)
                                        .requiresCorrectToolForDrops(),
                        PWRBasicItem::new)
                .afterRegistration(RadiationSystemNT::markRadResistant);
    }

    private static BlockBehaviour.Properties pwrWreckProperties(SoundType sound) {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(5, 5)
                .sound(sound)
                .noOcclusion()
                .noLootTable()
                .requiresCorrectToolForDrops();
    }

    private static Reg.Handle<CursedRealerSimBlock> channel(boolean moderated) {
        String name = "rbmk_rod_realersim" + (moderated ? "_mod" : ""),
                sheet = "leafia:block/rbmk/rbmk_element_realersim" + (moderated ? "_mod" : "");
        return Cursed.REG
                .blockItem(
                        name,
                        properties -> new CursedRealerSimBlock(properties, moderated),
                        () ->
                                BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.METAL)
                                        .strength(moderated ? 5 : 15, 60)
                                        .requiresCorrectToolForDrops()
                                        .noOcclusion(),
                        CursedRealerSimBlockItem::new)
                .bakedBy(() -> new RBMKColumnModel(RBMKColumnModel.Kind.FUEL));
    }

    private static BlockBehaviour.Properties amatProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(5, 6)
                .requiresCorrectToolForDrops();
    }

    private static BlockBehaviour.Properties ffProperties(float hardness, float resistance) {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(hardness, resistance)
                .noOcclusion()
                .requiresCorrectToolForDrops();
    }

    private static <B extends DuctEquipmentBlock> Reg.Handle<B> declaration(
            Reg.Handle<B> handle, String mesh, String legacy, String texture) {
        var declared = handle.bakedBy(() -> new DuctEquipmentBodyModel());
        return declared;
    }

    private static BlockBehaviour.Properties fluidControlsProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(5, 6)
                .requiresCorrectToolForDrops()
                .noOcclusion();
    }

    private static String[] parts(int mask) {
        if (SPKCableBlock.straight(mask)) {
            if ((mask & 1 << Direction.EAST.ordinal()) != 0) return new String[] {"CX"};
            if ((mask & 1 << Direction.UP.ordinal()) != 0) return new String[] {"CY"};
            return new String[] {"CZ"};
        }
        List<String> parts = new ArrayList<>();
        parts.add("Core");
        if ((mask & 1 << Direction.EAST.ordinal()) != 0) parts.add("posX");
        if ((mask & 1 << Direction.WEST.ordinal()) != 0) parts.add("negX");
        if ((mask & 1 << Direction.UP.ordinal()) != 0) parts.add("posY");
        if ((mask & 1 << Direction.DOWN.ordinal()) != 0) parts.add("negY");
        if ((mask & 1 << Direction.SOUTH.ordinal()) != 0) parts.add("negZ");
        if ((mask & 1 << Direction.NORTH.ordinal()) != 0) parts.add("posZ");
        return parts.toArray(new String[0]);
    }

    private static Reg.Handle<DebugActionBlock> action(String id, DebugActionBlock.Action action) {
        return Cursed.REG.blockItem(
                id, p -> new DebugActionBlock(action, p), CursedBlocks::debugProperties);
    }

    private static BlockBehaviour.Properties debugProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .sound(SoundType.STONE)
                .requiresCorrectToolForDrops()
                .pushReaction(((PushReaction) (PushReaction.IMMOVEABLE)));
    }

    private static <B extends Block> Reg.Handle<B> missingSurface(Reg.Handle<B> handle) {
        return handle;
    }

    private static BlockBehaviour.Properties cursedPlacedFluidsProperties(
            MapColor color, boolean solidMaterial) {
        BlockBehaviour.Properties properties =
                BlockBehaviour.Properties.of()
                        .mapColor(color)
                        .noCollision()
                        .noOcclusion()
                        .strength(0, 0)
                        .randomTicks()
                        .liquid()
                        .noLootTable()
                        .sound(SoundType.STONE)
                        .pushReaction(
                                solidMaterial
                                        ? ((PushReaction) (PushReaction.IMMOVEABLE))
                                        : ((PushReaction) (PushReaction.POPPED)));
        return solidMaterial ? properties.forceSolidOn() : properties.forceSolidOff().replaceable();
    }

    private static <B extends Block> Reg.Handle<B> declareBlock(
            Reg.Handle<B> handle, String still, String languageKey) {
        return handle;
    }

    private CursedBlocks() {}

    public static void register() {
        for (Reg.Handle<Block> brick :
                List.of(
                        BRICK_CONCRETE_DARK,
                        BRICK_CONCRETE_DARK_MOSSY,
                        BRICK_CONCRETE_DARK_CRACKED,
                        BRICK_CONCRETE_DARK_BROKEN)) {
            CreativeContents.insertAfter(
                    CreativeContents.Tab.CONTROL,
                    Identifier.parse("hbm:meltdown_tool"),
                    () -> new ItemStack(brick.get()));
        }
    }
}
