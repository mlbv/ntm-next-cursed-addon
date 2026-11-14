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

package com.leafia.items;

import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.material.MaterialShape;
import com.hbm.inventory.material.MaterialTags;
import com.hbm.inventory.material.Materials;
import com.hbm.items.MaterialShapeRoster;
import com.hbm.items.ModDataComponents;
import com.hbm.items.ModItems;
import com.hbm.items.block.TrinketBlockItem;
import com.hbm.items.machine.DepletedFuelItem;
import com.hbm.items.machine.FluidIdentifierData;
import com.hbm.items.special.CustomLoreItem;
import com.hbm.items.special.MaterialShapeItem;
import com.hbm.items.weapon.grenade.GrenadeFillingItem;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.items.weapon.sedna.Crosshair;
import com.hbm.items.weapon.sedna.GunConfig;
import com.hbm.items.weapon.sedna.Receiver;
import com.hbm.items.weapon.sedna.mags.MagazineInfinite;
import com.hbm.lib.ModDamageTypes;
import com.hbm.lib.ModifiedDamageSource;
import com.hbm.registration.ItemFamily;
import com.hbm.registration.ItemSubtype;
import com.hbm.registration.Reg;
import com.hbm.registration.RegistryHandle;
import com.hbm.render.anim.AnimationEnums;
import com.hbm.render.anim.AnimationSequence;
import com.hbm.render.anim.BusAnimation;
import com.hbm.render.anim.BusAnimationKeyframe;
import com.leafia.Cursed;
import com.leafia.blockentity.machine.elevator.ElevatorCabinData;
import com.leafia.blockentity.machine.elevator.ElevatorController;
import com.leafia.blockentity.machine.elevator.ElevatorRadioData;
import com.leafia.blockentity.machine.elevator.ElevatorStyle;
import com.leafia.blockentity.machine.pwr.PWRDebrisKind;
import com.leafia.blocks.machine.pwr.LeafiaFuelContent;
import com.leafia.blocks.machine.pwr.PWRBobbleContent;
import com.leafia.entity.effect.AbsorberShrapnelEntity;
import com.leafia.inventory.fluid.CursedPlacedFluids;
import com.leafia.items.armor.RadGlassesItem;
import com.leafia.items.food.FluidBottleItem;
import com.leafia.items.food.MeltdownPillItem;
import com.leafia.items.machine.AbsorptionParticleItem;
import com.leafia.items.machine.ControlUpgradeItem;
import com.leafia.items.machine.CursedBatteryPackItem;
import com.leafia.items.machine.CursedBatteryPacks;
import com.leafia.items.machine.DfcCrucifixItem;
import com.leafia.items.machine.DfcFocusLensItem;
import com.leafia.items.machine.ElevatorChipItem;
import com.leafia.items.machine.ElevatorRadioItem;
import com.leafia.items.machine.ElevatorSpawnItem;
import com.leafia.items.machine.ElevatorStyleItem;
import com.leafia.items.machine.EmptyLeafiaFuelItem;
import com.leafia.items.machine.FuzzyIdentifierItem;
import com.leafia.items.machine.LeafiaFuelDefinition;
import com.leafia.items.machine.LeafiaFuelItem;
import com.leafia.items.machine.LeafiaKysBillet;
import com.leafia.items.machine.MysticiteIngotItem;
import com.leafia.items.machine.NucliumRTGPellet;
import com.leafia.items.machine.PWRDebrisItem;
import com.leafia.items.machine.SolBlasterMaterials;
import com.leafia.items.special.AdvisorItem;
import com.leafia.items.special.CursedUnstableNugget;
import com.leafia.items.special.DigammaJukebox;
import com.leafia.items.tool.CursedBucketItem;
import com.leafia.items.weapon.AMRifleItem;
import com.leafia.items.weapon.CursedShieldItem;
import com.leafia.items.weapon.CursedShieldKind;
import com.leafia.items.weapon.CustomNukeMissileItem;
import com.leafia.items.weapon.grenade.CursedGrenadeFilling;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.EntityHitResult;

import static com.hbm.blocks.ModBlocks.*;
import static com.hbm.inventory.material.MaterialShape.*;
import static com.leafia.items.CursedMaterials.*;

public final class CursedItems {
    public static final ResourceKey<DamageType> AM_RIFLE_DAMAGE =
            ResourceKey.create(Registries.DAMAGE_TYPE, Identifier.parse("leafia:am_rifle"));

    public static final Reg.Handle<Item> RECORD_DIGAMMA =
            Cursed.REG.item(
                    "record_digamma",
                    Item::new,
                    () ->
                            new Item.Properties()
                                    .stacksTo(1)
                                    .rarity(Rarity.RARE)
                                    .jukeboxPlayable(DigammaJukebox.SONG));

    public static final Reg.Handle<CursedBucketItem> FLUORIDE_BUCKET =
            bucket("fluoride_bucket", CursedPlacedFluids.FLUORIDE_FLUID.source(), "hbmfluid.flibe");

    public static final Reg.Handle<CursedBucketItem> BALECORIUM_BUCKET =
            bucket("balecorium_bucket", CursedPlacedFluids.BALECORIUM_FLUID, "hbmfluid.balecorium");

    public static final Reg.Handle<CursedBucketItem> CORECOMPONENT_BUCKET =
            bucket(
                    "corecomponent_bucket",
                    CursedPlacedFluids.OSMIRIDIUM_FLUID,
                    "hbmfluid.corecomponent");

    public static final Reg.Handle<CursedBucketItem> LEAFIA_CONCRETE_BUCKET =
            bucket(
                    "leafia_concrete_bucket",
                    CursedPlacedFluids.CONCRETE_FLUID,
                    "hbmfluid.concrete");

    public static final Reg.Handle<CursedBucketItem> OXYGEN_BUCKET =
            bucket("oxygen_bucket", CursedPlacedFluids.LOX_FLUID.source(), "hbmfluid.oxygen");

    public static final List<Reg.Handle<CursedBucketItem>> PLACED_FLUID_BUCKETS =
            List.of(
                    FLUORIDE_BUCKET,
                    BALECORIUM_BUCKET,
                    CORECOMPONENT_BUCKET,
                    LEAFIA_CONCRETE_BUCKET,
                    OXYGEN_BUCKET);

    public static final Reg.Handle<MeltdownPillItem> PILL_MELTDOWN =
            Cursed.REG.item(
                    "pill_meltdown",
                    MeltdownPillItem::new,
                    () ->
                            new Item.Properties()
                                    .stacksTo(1)
                                    .food(
                                            new FoodProperties.Builder()
                                                    .nutrition(0)
                                                    .saturationModifier(.6F)
                                                    .alwaysEdible()
                                                    .build())
                                    .component(
                                            DataComponents.CONSUMABLE,
                                            Consumable.builder().consumeSeconds(.5F).build()));

    public static final Reg.Handle<FluidBottleItem> NTMFBOTTLE =
            Cursed.REG
                    .item(
                            "ntmfbottle",
                            FluidBottleItem::new,
                            () ->
                                    new Item.Properties()
                                            .stacksTo(1)
                                            .component(
                                                    DataComponents.CONSUMABLE,
                                                    Consumables.DEFAULT_DRINK)
                                            .usingConvertsTo(Items.GLASS_BOTTLE))
                    .subtypes(ItemSubtype.FLUID_CONTENT);

    public static final ItemFamily<CursedGrenadeFilling, GrenadeFillingItem> GRENADE_FILLINGS =
            Cursed.REG
                    .family(
                            "grenade_filling",
                            CursedGrenadeFilling.class,
                            GrenadeFillingItem::new,
                            Item.Properties::new)
                    .joins(ModItems.GRENADE_FILLING);

    public static final Reg.Handle<MaterialShapeItem> INGOT_XANAXIUM =
            CursedSimpleItems.shape("ingot_xanaxium", MAT_XANAXIUM, INGOT);

    public static final Reg.Handle<MaterialShapeItem> POWDER_XANAXIUM =
            CursedSimpleItems.shape("powder_xanaxium", MAT_XANAXIUM, DUST);

    public static final Reg.Handle<MaterialShapeItem> INGOT_TAINTIUM =
            CursedSimpleItems.shape("ingot_taintium", MAT_TAINTIUM, INGOT);

    public static final Reg.Handle<MaterialShapeItem> POWDER_TAINTIUM =
            CursedSimpleItems.shape("powder_taintium", MAT_TAINTIUM, DUST);

    public static final Reg.Handle<Item> INGOT_CHYDALIUM =
            cursedSimplePlain("ingot_chydalium", "resources/ingots/chydalium");

    public static final Reg.Handle<Item> POWDER_CHYDALIUM =
            cursedSimplePlain("powder_chydalium", "resources/powders/chydalium");

    public static final Reg.Handle<Item> BILLET_CHYDALIUM =
            cursedSimplePlain("billet_chydalium", "resources/billets/chydalium");

    public static final Reg.Handle<MaterialShapeItem> INGOT_TNALLOY =
            CursedSimpleItems.shape("ingot_tnalloy", MAT_TNALLOY, INGOT);

    public static final Reg.Handle<Item> COMPONENT_LIMITER =
            cursedSimplePlain("component_limiter", "component_limiter");

    public static final Reg.Handle<Item> COMPONENT_EMITTER =
            cursedSimplePlain("component_emitter", "component_emitter");

    public static final Reg.Handle<Item> SUPERCOOLER =
            cursedSimplePlain("supercooler", "supercooler");

    public static final List<RegistryHandle<? extends Item>> SIMPLE_ITEMS =
            List.of(
                    COMPONENT_LIMITER,
                    COMPONENT_EMITTER,
                    SUPERCOOLER,
                    INGOT_XANAXIUM,
                    POWDER_XANAXIUM,
                    INGOT_TAINTIUM,
                    POWDER_TAINTIUM,
                    INGOT_CHYDALIUM,
                    POWDER_CHYDALIUM,
                    BILLET_CHYDALIUM,
                    INGOT_TNALLOY);

    public static final Reg.Handle<Item> PELLET_RTG_FISSIUM =
            Cursed.REG.item(
                    "pellet_rtg_fissium",
                    Item::new,
                    () -> new Item.Properties().craftRemainder(ModItems.plateOf(Materials.IRON)));

    public static final Reg.Handle<MaterialShapeItem> POWDER_OSMIRIDIUM = powder();

    public static final Reg.Handle<CustomLoreItem> NUGGET_UNOBTAINIUM_LESSER =
            Cursed.REG.item("nugget_unobtainium_lesser", CustomLoreItem::new, Item.Properties::new);

    public static final Reg.Handle<CustomLoreItem> NUGGET_UNOBTAINIUM_GREATER =
            Cursed.REG.item(
                    "nugget_unobtainium_greater", CustomLoreItem::new, Item.Properties::new);

    public static final Reg.Handle<CursedUnstableNugget> NUGGET_U238M2 =
            Cursed.REG.item("nugget_u238m2", CursedUnstableNugget::new, Item.Properties::new);

    public static final MaterialTags POTASSIUM = MaterialTags.of("potassium");

    public static final Reg.Handle<Item> INGOT_POTASSIUM =
            cursedResourcePlain("ingot_potassium", "leafia/ingots/ingot_potassium");

    public static final MaterialTags RUBIDIUM = MaterialTags.of("rubidium");

    public static final Reg.Handle<Item> INGOT_RUBIDIUM =
            cursedResourcePlain("ingot_rubidium", "leafia/ingots/ingot_rubidium");

    public static final MaterialTags FRANCIUM = MaterialTags.of("francium");

    public static final Reg.Handle<Item> INGOT_FRANCIUM =
            cursedResourcePlain("ingot_francium", "leafia/ingots/ingot_francium");

    public static final Reg.Handle<Item> NUGGET_SCHRARANIUM =
            cursedResourcePlain("nugget_schraranium", "resources/nuggets/schraranium")
                    .materialShape(Materials.SCHRARANIUM, MaterialShape.NUGGET);

    public static final Reg.Handle<Item> NOTHING =
            Cursed.REG.item("nothing", Item::new, Item.Properties::new);

    public static final Reg.Handle<Item> PARTICLE_TAINT = plain("particle_taint");

    public static final Reg.Handle<Item> PARTICLE_CLOUD = plain("particle_cloud");

    public static final Reg.Handle<Item> GRENADE_CLOUD = plain("grenade_cloud");

    public static final Reg.Handle<Item> GRENADE_PINK_CLOUD = plain("grenade_pink_cloud");

    public static final Reg.Handle<ControlUpgradeItem> UPGRADE_CONTROL =
            Cursed.REG.item(
                    "upgrade_control",
                    ControlUpgradeItem::new,
                    () -> new Item.Properties().stacksTo(1));

    public static final Reg.Handle<RadGlassesItem> RADGLASSES =
            Cursed.REG.item("radglasses", RadGlassesItem::new, RadGlassesItem::properties);

    public static final Reg.Handle<AdvisorItem> ADVISOR =
            Cursed.REG.item("advisor", AdvisorItem::new, Item.Properties::new);

    public static final Reg.Handle<Item> POWDER_DIGAMMITITE =
            Cursed.REG.item("powder_digammitite", Item::new, Item.Properties::new);

    public static final Reg.Handle<Item> POWDER_DIGAMMITITE_TINY =
            Cursed.REG.item("powder_digammitite_tiny", Item::new, Item.Properties::new);

    public static final Reg.Handle<Item> PARTICLE_DINEUTRON =
            Cursed.REG.item("particle_dineutron", Item::new, Item.Properties::new);

    public static final Reg.Handle<MaterialShapeItem> INGOT_NC279 =
            shape(INGOT, "item.ingot_nc279.name");

    public static final Reg.Handle<MaterialShapeItem> POWDER_NC279 =
            shape(DUST, "item.powder_nc279.name");

    public static final Reg.Handle<MaterialShapeItem> BILLET_NC279 =
            shape(BILLET, "item.billet_nc279.name");

    public static final Reg.Handle<NucliumRTGPellet> PELLET_RTG_NC279 =
            Cursed.REG.item(
                    "pellet_rtg_nc279",
                    NucliumRTGPellet::new,
                    () -> new Item.Properties().stacksTo(1));

    public static final Reg.Handle<FuzzyIdentifierItem> FUZZY_IDENTIFIER =
            Cursed.REG.item(
                    "fuzzy_identifier",
                    FuzzyIdentifierItem::new,
                    () ->
                            new Item.Properties()
                                    .stacksTo(1)
                                    .component(
                                            ModDataComponents.FLUID_IDENTIFIER.get(),
                                            FluidIdentifierData.EMPTY));

    public static final Reg.Handle<DfcFocusLensItem> AMS_FOCUS_BLANK =
            lens("ams_focus_blank", 400000L, 0.5F, 1.75F, 1F, 0x121212, 0x646464);

    public static final Reg.Handle<DfcFocusLensItem> AMS_FOCUS_LIMITER =
            lens("ams_focus_limiter", 2500000000L, 1.5F, 1.75F, 0.8F, 0x001733, 0x7F7F7F);

    public static final Reg.Handle<DfcFocusLensItem> AMS_FOCUS_BOOSTER =
            lens("ams_focus_booster", 100000000L, 0.8F, 0.5F, 1.35F, 0x4f1600, 0x7F7F7F);

    public static final Reg.Handle<DfcFocusLensItem> AMS_FOCUS_OMEGA =
            lens("ams_focus_omega", 1000000000L, 5.0F, 10.0F, 3.5F, 0x64001e, 0x9A9A9A);

    public static final Reg.Handle<DfcFocusLensItem> AMS_FOCUS_SAFE =
            lens("ams_focus_safe", 5000000000L, 8F, 4.5F, 0.1F, 0x166800, 0x73ec51);

    public static final Reg.Handle<DfcCrucifixItem> FIX_TOOL = item("fix_tool", false, "crucifix");

    public static final Reg.Handle<DfcCrucifixItem> FIX_SURVIVAL =
            item("fix_survival", true, "fix_survival");

    public static final Reg.Handle<Item> DFCSH_CABLE = dfcShrapnelItem("cable", "framecable");

    public static final Reg.Handle<Item> DFCSH_CORE = dfcShrapnelItem("core", "core");

    public static final Reg.Handle<Item> DFCSH_CORNER = dfcShrapnelItem("corner", "framecorner");

    public static final Reg.Handle<Item> DFCSH_FRONT = dfcShrapnelItem("front", "framefront");

    public static final Reg.Handle<Item> DFCSH_BEAM = dfcShrapnelItem("beam", "framebeam");

    public static final Reg.Handle<Item> SAT_HEAD_LASER =
            Cursed.REG.item("sat_head_laser", Item::new, Item.Properties::new);

    public static final Reg.Handle<PWRDebrisItem> LWR_PIECE =
            pwrDebrisItem("lwr_piece", PWRDebrisKind.CONCRETE, true, "item.lwrdebris.piece");

    public static final Reg.Handle<PWRDebrisItem> LWR_SHRAPNEL =
            pwrDebrisItem("lwr_shrapnel", PWRDebrisKind.SHRAPNEL, true, "item.lwrdebris.shrapnel");

    public static final Reg.Handle<PWRDebrisItem> LWR_SHARD =
            pwrDebrisItem("lwr_shard", PWRDebrisKind.BLANK, false, "item.lwrdebris.shard");

    public static final Reg.Handle<Item> BLANKET_MYSTICITE =
            Cursed.REG.item("blanket_mysticite", Item::new, Item.Properties::new);

    public static final Reg.Handle<Item> BLANKET_MYSTICITE_BUNDLE =
            Cursed.REG.item("blanket_mysticite_bundle", Item::new, Item.Properties::new);

    public static final Reg.Handle<Item> PARTICLE_CHYDALIUM =
            Cursed.REG.item("particle_chydalium", Item::new, Item.Properties::new);

    public static final Reg.Handle<AbsorptionParticleItem> PARTICLE_ABSORPTION =
            Cursed.REG.item(
                    "particle_absorption", AbsorptionParticleItem::new, Item.Properties::new);

    public static final MaterialTags MYSTICITE = CursedMaterials.MYSTICITE;

    public static final Reg.Handle<Item> PLATE_MYSTICITE =
            Cursed.REG.item("plate_mysticite", Item::new, Item.Properties::new);

    public static final Reg.Handle<Item> INGOT_FISSIUM =
            Cursed.REG
                    .item("ingot_fissium", Item::new, Item.Properties::new)
                    .materialShape(SolBlasterMaterials.FISSIUM_METAL, MaterialShape.INGOT);

    public static final Reg.Handle<Item> BILLET_FISSIUM =
            Cursed.REG
                    .item("billet_fissium", Item::new, Item.Properties::new)
                    .materialShape(SolBlasterMaterials.FISSIUM_METAL, MaterialShape.BILLET);

    public static final Reg.Handle<Item> INGOT_FISSITE =
            Cursed.REG
                    .item("ingot_fissite", Item::new, Item.Properties::new)
                    .materialShape(SolBlasterMaterials.FISSITE_ALLOY, MaterialShape.INGOT);

    public static final Reg.Handle<Item> PLATE_FISSITE =
            Cursed.REG
                    .item("plate_fissite", Item::new, Item.Properties::new)
                    .materialShape(SolBlasterMaterials.FISSITE_ALLOY, MaterialShape.PLATE);

    public static final Reg.Handle<MysticiteIngotItem> INGOT_MYSTICITE =
            Cursed.REG
                    .item("ingot_mysticite", MysticiteIngotItem::new, Item.Properties::new)
                    .materialShape(SolBlasterMaterials.MYSTICITE, MaterialShape.INGOT);

    public static final Reg.Handle<Item> CELLS_FISSITE =
            Cursed.REG.item("cells_fissite", Item::new, Item.Properties::new);

    public static final Reg.Handle<Item> CELLS_MYSTICITE =
            Cursed.REG.item("cells_mysticite", Item::new, Item.Properties::new);

    public static final Reg.Handle<Item> BLANKET_FISSITE =
            Cursed.REG.item("blanket_fissite", Item::new, Item.Properties::new);

    public static final Reg.Handle<Item> BLANKET_FISSITE_BUNDLE =
            Cursed.REG.item("blanket_fissite_bundle", Item::new, Item.Properties::new);

    public static final Reg.Handle<CursedShieldItem> STEEL_SHIELD = shield(CursedShieldKind.STEEL);

    public static final Reg.Handle<CursedShieldItem> TITANIUM_SHIELD =
            shield(CursedShieldKind.TITANIUM);

    public static final Reg.Handle<CursedShieldItem> ELEC_SHIELD = shield(CursedShieldKind.ELEC);

    public static final Reg.Handle<CursedShieldItem> PU238_SHIELD = shield(CursedShieldKind.PU238);

    public static final Reg.Handle<CursedShieldItem> FISSITE_SHIELD =
            shield(CursedShieldKind.FISSITE);

    public static final Reg.Handle<CursedShieldItem> MYSTICITE_SHIELD =
            shield(CursedShieldKind.MYSTICITE);

    public static final TagKey<Item> AM_RIFLE_HIDDEN =
            TagKey.create(Registries.ITEM, Identifier.parse("c:hidden_from_recipe_viewers"));

    public static final Reg.Handle<Item> CELLS_MYSTICITE_FILLED =
            Cursed.REG.item("cells_mysticite_filled", Item::new, Item.Properties::new);

    public static final BulletConfig AM_RIFLE_BULLET =
            new BulletConfig()
                    .setupDamageClass(ModDamageTypes.LASER)
                    .setBeam()
                    .setSpread(0)
                    .setLife(5)
                    .setRenderRotations(false)
                    .setDoesPenetrate(true)
                    .setOnBeamImpact(
                            (beam, hit) -> {
                                if (!(hit instanceof EntityHitResult entityHit)) return;
                                var target = entityHit.getEntity();
                                if (target instanceof LivingEntity living
                                        && living.getHealth() <= 0) return;
                                var server = (ServerLevel) beam.level();
                                var source =
                                        new DamageSource(
                                                server.registryAccess()
                                                        .lookupOrThrow(Registries.DAMAGE_TYPE)
                                                        .getOrThrow(AM_RIFLE_DAMAGE),
                                                beam,
                                                beam.getThrower());
                                target.hurtServer(
                                        server,
                                        ModifiedDamageSource.bypassingCooldown(source),
                                        beam.damage);
                            });

    public static final Reg.Handle<AMRifleItem> GUN_LEAFIA_AMRIFLE =
            Cursed.REG.item(
                    "gun_leafia_amrifle",
                    properties ->
                            new AMRifleItem(
                                    properties,
                                    GunConfig.builder()
                                            .dura(50)
                                            .draw(10)
                                            .crosshair(Crosshair.CIRCLE)
                                            .rec(
                                                    Receiver.builder()
                                                            .dmg(200)
                                                            .mag(
                                                                    new MagazineInfinite(
                                                                            AM_RIFLE_BULLET))
                                                            .offset(.75, -.0625 * 1.5, -.1875)
                                                            .setupStandardFire()
                                                            .fire(AMRifleItem::fire))
                                            .setupStandardConfiguration()
                                            .pp(AMRifleItem::primary)
                                            .anim(CursedItems::animation)
                                            .orchestra(AMRifleItem::orchestra)),
                    Item.Properties::new);

    public static final Reg.Handle<EmptyLeafiaFuelItem> LEAFIA_ROD =
            Cursed.REG.item("leafia_rod", EmptyLeafiaFuelItem::new, Item.Properties::new);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_U238 =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.U238);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_NU =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.NU);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_MEU235 =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.MEU235);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_HEU233 =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.HEU233);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_HEU235 =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.HEU235);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_THMEU =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.THMEU);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_LEPU239 =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.LEPU239);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_MEPU239 =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.MEPU239);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_HEPU239 =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.HEPU239);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_HEPU241 =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.HEPU241);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_LEAM242 =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.LEAM242);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_MEAM242 =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.MEAM242);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_HEAM241 =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.HEAM241);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_HEAM242 =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.HEAM242);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_MENP237 =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.MENP237);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_HENP237 =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.HENP237);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_MOX =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.MOX);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_LESA326 =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.LESA326);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_MESA326 =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.MESA326);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_HESA326 =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.HESA326);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_SA326 =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.SA326);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_LEAUS =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.LEAUS);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_HEAUS =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.HEAUS);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_RA226BE =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.RA226BE);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_PO210BE =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.PO210BE);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_PU238BE =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.PU238BE);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_PU238 =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.PU238);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_PO210 =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.PO210);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_SA327 =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.SA327);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_LITHIUM =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.LITHIUM);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_PU240 =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.PU240);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_DEPLETEDURANIUM =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.DEPLETEDURANIUM);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_DEPLETEDNATURALURANIUM =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.DEPLETEDNATURALURANIUM);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_DEPLETEDURANIUM233 =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.DEPLETEDURANIUM233);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_DEPLETEDURANIUM235 =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.DEPLETEDURANIUM235);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_DEPLETEDURANIUM238 =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.DEPLETEDURANIUM238);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_DEPLETEDPLUTONIUM =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.DEPLETEDPLUTONIUM);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_DEPLETEDTHORIUM =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.DEPLETEDTHORIUM);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_DEPLETEDMOX =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.DEPLETEDMOX);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_DEPLETEDSCHRABIDIUM =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.DEPLETEDSCHRABIDIUM);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_DEPLETEDMESA326 =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.DEPLETEDMESA326);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_DEPLETEDHESA326 =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.DEPLETEDHESA326);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_DEPLETEDSA326 =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.DEPLETEDSA326);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_DEPLETEDSA327 =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.DEPLETEDSA327);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_LEAD =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.LEAD);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_BALEFIRE =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.BALEFIRE);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_BLAZINGBALEFIRE =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.BLAZINGBALEFIRE);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_NPU =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.NPU);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_TH232 =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.TH232);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_AU198 =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.AU198);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_PB209 =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.PB209);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_POTENTIALINSTANTBLOWOUTAPPLICATOR =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.POTENTIALINSTANTBLOWOUTAPPLICATOR);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_YHXXX =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.YHXXX);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_DGOMEGA =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.DGOMEGA);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_KYS3000 =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.KYS3000);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_SHITFUCKIUM =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.SHITFUCKIUM);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_CATSMILIUM =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.CATSMILIUM);

    public static final Reg.Handle<LeafiaFuelItem> LEAFIA_ROD_CONFUSIUM =
            LeafiaFuelContent.rod(LeafiaFuelDefinition.CONFUSIUM);

    public static final List<Reg.Handle<LeafiaFuelItem>> LEAFIA_RODS =
            List.of(
                    LEAFIA_ROD_U238,
                    LEAFIA_ROD_NU,
                    LEAFIA_ROD_MEU235,
                    LEAFIA_ROD_HEU233,
                    LEAFIA_ROD_HEU235,
                    LEAFIA_ROD_THMEU,
                    LEAFIA_ROD_LEPU239,
                    LEAFIA_ROD_MEPU239,
                    LEAFIA_ROD_HEPU239,
                    LEAFIA_ROD_HEPU241,
                    LEAFIA_ROD_LEAM242,
                    LEAFIA_ROD_MEAM242,
                    LEAFIA_ROD_HEAM241,
                    LEAFIA_ROD_HEAM242,
                    LEAFIA_ROD_MENP237,
                    LEAFIA_ROD_HENP237,
                    LEAFIA_ROD_MOX,
                    LEAFIA_ROD_LESA326,
                    LEAFIA_ROD_MESA326,
                    LEAFIA_ROD_HESA326,
                    LEAFIA_ROD_SA326,
                    LEAFIA_ROD_LEAUS,
                    LEAFIA_ROD_HEAUS,
                    LEAFIA_ROD_RA226BE,
                    LEAFIA_ROD_PO210BE,
                    LEAFIA_ROD_PU238BE,
                    LEAFIA_ROD_PU238,
                    LEAFIA_ROD_PO210,
                    LEAFIA_ROD_SA327,
                    LEAFIA_ROD_LITHIUM,
                    LEAFIA_ROD_PU240,
                    LEAFIA_ROD_DEPLETEDURANIUM,
                    LEAFIA_ROD_DEPLETEDNATURALURANIUM,
                    LEAFIA_ROD_DEPLETEDURANIUM233,
                    LEAFIA_ROD_DEPLETEDURANIUM235,
                    LEAFIA_ROD_DEPLETEDURANIUM238,
                    LEAFIA_ROD_DEPLETEDPLUTONIUM,
                    LEAFIA_ROD_DEPLETEDTHORIUM,
                    LEAFIA_ROD_DEPLETEDMOX,
                    LEAFIA_ROD_DEPLETEDSCHRABIDIUM,
                    LEAFIA_ROD_DEPLETEDMESA326,
                    LEAFIA_ROD_DEPLETEDHESA326,
                    LEAFIA_ROD_DEPLETEDSA326,
                    LEAFIA_ROD_DEPLETEDSA327,
                    LEAFIA_ROD_LEAD,
                    LEAFIA_ROD_BALEFIRE,
                    LEAFIA_ROD_BLAZINGBALEFIRE,
                    LEAFIA_ROD_NPU,
                    LEAFIA_ROD_TH232,
                    LEAFIA_ROD_AU198,
                    LEAFIA_ROD_PB209,
                    LEAFIA_ROD_POTENTIALINSTANTBLOWOUTAPPLICATOR,
                    LEAFIA_ROD_YHXXX,
                    LEAFIA_ROD_DGOMEGA,
                    LEAFIA_ROD_KYS3000,
                    LEAFIA_ROD_SHITFUCKIUM,
                    LEAFIA_ROD_CATSMILIUM,
                    LEAFIA_ROD_CONFUSIUM);

    public static final Reg.Handle<DepletedFuelItem> WASTE_U238 =
            waste("waste_u238", "waste_uranium");

    public static final Reg.Handle<DepletedFuelItem> WASTE_MES =
            waste("waste_mes", "waste_schrabidium");

    public static final Reg.Handle<DepletedFuelItem> WASTE_HES =
            waste("waste_hes", "waste_schrabidium");

    public static final Reg.Handle<DepletedFuelItem> WASTE_SCH =
            waste("waste_sch", "waste_schrabidium");

    public static final Reg.Handle<DepletedFuelItem> WASTE_SOL =
            waste("waste_sol", "waste_schrabidium");

    public static final List<Reg.Handle<DepletedFuelItem>> LEAFIA_FUEL_WASTES =
            List.of(WASTE_U238, WASTE_MES, WASTE_HES, WASTE_SCH, WASTE_SOL);

    public static final Reg.Handle<LeafiaKysBillet> BILLET_KYS =
            Cursed.REG.item("billet_kys", LeafiaKysBillet::new, Item.Properties::new);

    public static final Reg.Handle<Item> DNA_FELID = dna("dna_felid");

    public static final Reg.Handle<Item> DNA_CANID = dna("dna_canid");

    public static final Reg.Handle<Item> DNA_EEVEE = dna("dna_eevee");

    public static final Reg.Handle<TrinketBlockItem<PWRBobbleContent.Kind>> BOBBLEHEAD_LEAFIA =
            Cursed.REG.item(
                    "bobblehead_leafia",
                    properties ->
                            new TrinketBlockItem<>(
                                    ModBlocks.BOBBLEHEAD.get(),
                                    properties,
                                    PWRBobbleContent.Kind.LEAFIA),
                    Item.Properties::new);

    public static final Reg.Handle<CursedBatteryPackItem> BATTERY_PACK_BATTERY_DESH =
            CursedBatteryPacks.pack("desh", 175_000L, 18_000L);

    public static final Reg.Handle<CursedBatteryPackItem> BATTERY_PACK_BATTERY_EUPHEMIUM =
            CursedBatteryPacks.pack("euphemium", 1_500_000L, 18_000L);

    public static final Reg.Handle<CursedBatteryPackItem> BATTERY_PACK_BATTERY_SLOP =
            CursedBatteryPacks.pack("slop", 12_222_222L, 12_000L);

    public static final Reg.Handle<CursedBatteryPackItem> BATTERY_PACK_BATTERY_SPK =
            CursedBatteryPacks.pack("spk", 16_666_666_667L, 6_000L);

    public static final Reg.Handle<CursedBatteryPackItem> BATTERY_PACK_BATTERY_ELECTRO =
            CursedBatteryPacks.pack("electro", 166_666_666_667L, 6_000L);

    public static final Reg.Handle<CursedBatteryPackItem> BATTERY_PACK_BATTERY_SATURNITE =
            CursedBatteryPacks.pack("saturnite", 800_000L, 18_000L);

    public static final Reg.Handle<CustomLoreItem> AMS_MUZZLE =
            Cursed.REG.item(
                    "ams_muzzle", CustomLoreItem::new, () -> new Item.Properties().stacksTo(1));

    public static final Reg.Handle<CustomNukeMissileItem> MISSILE_CUSTOMNUKE =
            Cursed.REG.item(
                    "missile_customnuke",
                    CustomNukeMissileItem::new,
                    () -> new Item.Properties().stacksTo(1));

    public static final Reg.Handle<ElevatorChipItem> EV_CHIP_S6 =
            chip("ev_chip_s6", ElevatorController.Chip.S6, "chip_s6");

    public static final Reg.Handle<ElevatorChipItem> EV_CHIP_SKYLIFT =
            chip("ev_chip_skylift", ElevatorController.Chip.SKYLIFT, "chip_skylift");

    public static final Reg.Handle<ElevatorStyleItem> EV_S6FLOOR =
            style("ev_s6floor", ElevatorStyle.S6_FLOOR);

    public static final Reg.Handle<ElevatorStyleItem> EV_S6CEILING =
            style("ev_s6ceiling", ElevatorStyle.S6_CEILING);

    public static final Reg.Handle<ElevatorStyleItem> EV_S6DOOR =
            style("ev_s6door", ElevatorStyle.S6_DOOR);

    public static final Reg.Handle<ElevatorStyleItem> EV_S6WALL =
            style("ev_s6wall", ElevatorStyle.S6_WALL);

    public static final Reg.Handle<ElevatorStyleItem> EV_S6WINDOW =
            style("ev_s6window", ElevatorStyle.S6_WINDOW);

    public static final Reg.Handle<ElevatorStyleItem> EV_SKYLIFTDOOR =
            style("ev_skyliftdoor", ElevatorStyle.SKYLIFT_DOOR);

    public static final Reg.Handle<ElevatorSpawnItem> EV_SPAWN =
            Cursed.REG.item(
                    "ev_spawn",
                    properties -> new ElevatorSpawnItem(false, properties),
                    () ->
                            new Item.Properties()
                                    .stacksTo(1)
                                    .component(
                                            CursedDataComponents.CABIN.get(),
                                            ElevatorCabinData.EMPTY));

    public static final Reg.Handle<ElevatorSpawnItem> WEIGHT_SPAWN =
            Cursed.REG.item(
                    "weight_spawn",
                    properties -> new ElevatorSpawnItem(true, properties),
                    () -> new Item.Properties().stacksTo(1));

    public static final Reg.Handle<ElevatorRadioItem> EV_RADIO =
            Cursed.REG.item(
                    "ev_radio",
                    ElevatorRadioItem::new,
                    () ->
                            new Item.Properties()
                                    .component(
                                            CursedDataComponents.RADIO.get(),
                                            ElevatorRadioData.SILENT));

    @SuppressWarnings("unchecked")
    private static Reg.Handle<MaterialShapeItem> shape(MaterialShape shape, String sourceKey) {
        Reg.Handle<MaterialShapeItem> handle =
                (Reg.Handle<MaterialShapeItem>)
                        MaterialShapeRoster.registerNamed(
                                Cursed.MOD_ID, shape, MAT_NC279, Item.Properties::new);
        return handle;
    }

    private static Reg.Handle<ElevatorStyleItem> style(String id, ElevatorStyle style) {
        return Cursed.REG.item(
                id,
                properties -> new ElevatorStyleItem(style, properties),
                () -> new Item.Properties().stacksTo(1));
    }

    private static Reg.Handle<ElevatorChipItem> chip(
            String id, ElevatorController.Chip chip, String texture) {
        return Cursed.REG.item(
                id,
                properties -> new ElevatorChipItem(chip, properties),
                () -> new Item.Properties().stacksTo(1));
    }

    private static Reg.Handle<Item> dna(String id) {
        return Cursed.REG.item(id, Item::new, Item.Properties::new);
    }

    private static Reg.Handle<DepletedFuelItem> waste(String id, String texture) {
        return Cursed.REG
                .item(
                        id,
                        DepletedFuelItem::new,
                        () ->
                                new Item.Properties()
                                        .component(ModDataComponents.DECAY_HEAT.get(), false))
                .state(ModDataComponents.DECAY_HEAT);
    }

    private static Reg.Handle<CursedBucketItem> bucket(
            String id, RegistryHandle<? extends Fluid> fluid, String key) {
        return Cursed.REG
                .item(
                        id,
                        properties -> new CursedBucketItem(fluid.get(), key, properties),
                        () -> new Item.Properties().stacksTo(1).craftRemainder(Items.BUCKET))
                .afterRegistration(CursedBucketItem::registerDispenser);
    }

    private static Reg.Handle<Item> plain(String id) {
        return Cursed.REG.item(id, Item::new, Item.Properties::new);
    }

    private static Reg.Handle<MaterialShapeItem> powder() {
        Materials.OSMIRIDIUM
                .addMemberShapes(MaterialShape.DUST)
                .addNamedId(MaterialShape.DUST, "powder_osmiridium");
        return ((Reg.Handle<MaterialShapeItem>)
                MaterialShapeRoster.registerNamed(
                        "leafia", MaterialShape.DUST, Materials.OSMIRIDIUM, Item.Properties::new));
    }

    private static Reg.Handle<Item> cursedResourcePlain(String id, String texture) {
        return Cursed.REG.item(id, Item::new, Item.Properties::new);
    }

    private static Reg.Handle<Item> cursedSimplePlain(String id, String texture) {
        return Cursed.REG.item(id, Item::new, Item.Properties::new);
    }

    private static Reg.Handle<DfcCrucifixItem> item(String name, boolean survival, String texture) {
        return Cursed.REG.item(
                name,
                p -> new DfcCrucifixItem(survival, p),
                () -> new Item.Properties().stacksTo(1));
    }

    private static Reg.Handle<DfcFocusLensItem> lens(
            String name,
            long maximum,
            float field,
            float drain,
            float energy,
            int outer,
            int inner) {
        return Cursed.REG.item(
                name,
                p -> new DfcFocusLensItem(maximum, field, drain, energy, outer, inner, p),
                () -> new Item.Properties().stacksTo(1));
    }

    private static Reg.Handle<Item> dfcShrapnelItem(String id, String texture) {
        return Cursed.REG.item("dfcsh_" + id, Item::new, Item.Properties::new);
    }

    public static Item dfcShrapnelItem(AbsorberShrapnelEntity.Kind kind) {
        return switch (kind) {
            case CABLE -> DFCSH_CABLE.get();
            case CORE -> DFCSH_CORE.get();
            case CORNER -> DFCSH_CORNER.get();
            case FRONT -> DFCSH_FRONT.get();
            case BEAM -> DFCSH_BEAM.get();
        };
    }

    private static Reg.Handle<PWRDebrisItem> pwrDebrisItem(
            String id, PWRDebrisKind kind, boolean canRestore, String name) {
        return Cursed.REG.item(
                id,
                properties -> new PWRDebrisItem(properties, kind, canRestore, name),
                Item.Properties::new);
    }

    public static BusAnimation animation(ItemStack stack, AnimationEnums.GunAnimation type) {
        return switch (type) {
            case EQUIP ->
                    new BusAnimation()
                            .addBus(
                                    "EQUIP",
                                    new AnimationSequence()
                                            .to(60, 0, 0, 0)
                                            .to(0, 0, 0, 500, BusAnimationKeyframe.IType.SIN_DOWN));
            case CYCLE ->
                    new BusAnimation()
                            .addBus(
                                    "RECOIL",
                                    new AnimationSequence()
                                            .to(0, 0, 0, 550)
                                            .to(0, 0, -.5, 50, BusAnimationKeyframe.IType.SIN_DOWN)
                                            .to(0, 0, 0, 150, BusAnimationKeyframe.IType.SIN_FULL))
                            .addBus(
                                    "CYCLE",
                                    new AnimationSequence()
                                            .to(0, 0, 0, 550)
                                            .to(0, 0, 0, 150)
                                            .to(0, 0, 22.5, 350))
                            .addBus(
                                    "COUNT",
                                    new AnimationSequence().to(0, 0, 0, 550).to(9999, 0, 0, 0))
                            .addBus(
                                    "CHARGE",
                                    new AnimationSequence()
                                            .to(0, 0, -.5, 550, BusAnimationKeyframe.IType.SIN_UP)
                                            .to(0, 0, 0, 30, BusAnimationKeyframe.IType.SIN_DOWN));
            default -> null;
        };
    }

    private static Reg.Handle<CursedShieldItem> shield(CursedShieldKind kind) {
        return Cursed.REG.item(
                kind.id() + "_shield",
                properties -> new CursedShieldItem(properties, kind),
                () -> properties(kind));
    }

    private static Item.Properties properties(CursedShieldKind kind) {
        var repair =
                TagKey.create(
                        Registries.ITEM,
                        Identifier.parse("leafia:repairs_" + kind.id() + "_shield"));
        var result =
                new Item.Properties()
                        .stacksTo(1)
                        .repairable(repair)
                        .equippableUnswappable(EquipmentSlot.OFFHAND)
                        .delayedComponent(
                                DataComponents.BLOCKS_ATTACKS,
                                context ->
                                        new BlocksAttacks(
                                                .25F,
                                                1,
                                                List.of(
                                                        new BlocksAttacks.DamageReduction(
                                                                90, Optional.empty(), 0, 1)),
                                                new BlocksAttacks.ItemDamageFunction(3, 1, 1),
                                                Optional.of(
                                                        context.getOrThrow(
                                                                DamageTypeTags.BYPASSES_SHIELD)),
                                                Optional.of(SoundEvents.SHIELD_BLOCK),
                                                Optional.of(SoundEvents.SHIELD_BREAK)))
                        .component(DataComponents.BREAK_SOUND, SoundEvents.SHIELD_BREAK);
        return kind.durability() == 0 ? result : result.durability(kind.durability());
    }

    private CursedItems() {}
}
