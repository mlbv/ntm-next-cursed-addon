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

package com.leafia.entity;

import com.hbm.registration.Reg;
import com.leafia.Cursed;
import com.leafia.entity.effect.AbsorberShrapnelEntity;
import com.leafia.entity.effect.AnnihilationCubeEntity;
import com.leafia.entity.effect.DigammaFalloutRain;
import com.leafia.entity.effect.EndothermicBlast;
import com.leafia.entity.effect.EndothermicFalloutRain;
import com.leafia.entity.effect.FolkvangrEntity;
import com.leafia.entity.effect.LeafiaTorexEntity;
import com.leafia.entity.effect.PWRDebrisEntity;
import com.leafia.entity.effect.RainbowEntity;
import com.leafia.entity.logic.ElevatorCabinEntity;
import com.leafia.entity.logic.ElevatorWeightEntity;
import com.leafia.entity.missile.CustomNukeMissileEntity;
import com.leafia.entity.mob.GlowingOne;
import com.leafia.entity.projectile.AMRifleBeam;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class CursedEntities {
    public static final Reg.EntityHandle<GlowingOne> ENTITY_GLOWING_ONE =
            Cursed.REG.entity(
                    "entity_glowing_one",
                    () ->
                            EntityType.Builder.<GlowingOne>of(GlowingOne::new, MobCategory.MONSTER)
                                    .notInPeaceful()
                                    .sized(.6F, 1.95F)
                                    .eyeHeight(1.74F)
                                    .passengerAttachments(2.0125F)
                                    .ridingOffset(-.7F)
                                    .clientTrackingRange((1000 + 15) / 16)
                                    .updateInterval(1)
                                    .build(
                                            ResourceKey.create(
                                                    Registries.ENTITY_TYPE,
                                                    Identifier.parse(
                                                            "leafia:entity_glowing_one"))));

    public static final Reg.EntityHandle<LeafiaTorexEntity> ENTITY_CURSED_TOREX =
            Cursed.REG.entity(
                    "entity_cursed_torex",
                    () ->
                            EntityType.Builder.of(LeafiaTorexEntity::new, MobCategory.MISC)
                                    .noLootTable()
                                    .fireImmune()
                                    .sized(20, 40)
                                    .clientTrackingRange(63)
                                    .updateInterval(Integer.MAX_VALUE)
                                    .build(
                                            ResourceKey.create(
                                                    Registries.ENTITY_TYPE,
                                                    Identifier.parse(
                                                            "leafia:entity_cursed_torex"))));

    public static final Reg.EntityHandle<DigammaFalloutRain> ENTITY_DIGAMMA_FALLOUT_RAIN =
            Cursed.REG.entity(
                    "entity_digamma_fallout_rain",
                    () ->
                            EntityType.Builder.of(DigammaFalloutRain::new, MobCategory.MISC)
                                    .noLootTable()
                                    .fireImmune()
                                    .sized(1, 1)
                                    .clientTrackingRange(0)
                                    .updateInterval(Integer.MAX_VALUE)
                                    .build(
                                            ResourceKey.create(
                                                    Registries.ENTITY_TYPE,
                                                    Identifier.parse(
                                                            "leafia:entity_digamma_fallout_rain"))));

    public static final Reg.EntityHandle<EndothermicBlast> ENTITY_ENDOTHERMIC_BLAST =
            Cursed.REG.entity(
                    "entity_endothermic_blast",
                    () ->
                            EntityType.Builder.of(EndothermicBlast::new, MobCategory.MISC)
                                    .noLootTable()
                                    .fireImmune()
                                    .sized(.6F, 1.8F)
                                    .clientTrackingRange(0)
                                    .updateInterval(Integer.MAX_VALUE)
                                    .build(
                                            ResourceKey.create(
                                                    Registries.ENTITY_TYPE,
                                                    Identifier.parse(
                                                            "leafia:entity_endothermic_blast"))));

    public static final Reg.EntityHandle<EndothermicFalloutRain> ENTITY_ENDOTHERMIC_FALLOUT_RAIN =
            Cursed.REG.entity(
                    "entity_endothermic_fallout_rain",
                    () ->
                            EntityType.Builder.of(EndothermicFalloutRain::new, MobCategory.MISC)
                                    .noLootTable()
                                    .fireImmune()
                                    .sized(4, 20)
                                    .clientTrackingRange(10)
                                    .updateInterval(Integer.MAX_VALUE)
                                    .build(
                                            ResourceKey.create(
                                                    Registries.ENTITY_TYPE,
                                                    Identifier.parse(
                                                            "leafia:entity_endothermic_fallout_rain"))));

    public static final Reg.EntityHandle<FolkvangrEntity> ENTITY_NUKE_FOLKVANGR =
            Cursed.REG.entity(
                    "entity_nuke_folkvangr",
                    () ->
                            EntityType.Builder.of(FolkvangrEntity::new, MobCategory.MISC)
                                    .noLootTable()
                                    .fireImmune()
                                    .sized(1, 1)
                                    .clientTrackingRange(0)
                                    .updateInterval(Integer.MAX_VALUE)
                                    .build(
                                            ResourceKey.create(
                                                    Registries.ENTITY_TYPE,
                                                    Identifier.parse(
                                                            "leafia:entity_nuke_folkvangr"))));

    public static final Reg.EntityHandle<AbsorberShrapnelEntity> ENTITY_DFC_ABSORBER_SHRAPNEL =
            Cursed.REG.entity(
                    "entity_dfc_absorber_shrapnel",
                    () ->
                            EntityType.Builder.of(AbsorberShrapnelEntity::new, MobCategory.MISC)
                                    .noLootTable()
                                    .fireImmune()
                                    .sized(.45F, .3F)
                                    .clientTrackingRange(63)
                                    .updateInterval(1)
                                    .build(
                                            ResourceKey.create(
                                                    Registries.ENTITY_TYPE,
                                                    Identifier.parse(
                                                            "leafia:entity_dfc_absorber_shrapnel"))));

    public static final Reg.EntityHandle<AMRifleBeam> ENTITY_AM_BEAM =
            Cursed.REG.entity(
                    "entity_am_beam",
                    () ->
                            EntityType.Builder.<AMRifleBeam>of(AMRifleBeam::new, MobCategory.MISC)
                                    .noLootTable()
                                    .sized(.25F, .25F)
                                    .clientTrackingRange(63)
                                    .updateInterval(1)
                                    .build(
                                            ResourceKey.create(
                                                    Registries.ENTITY_TYPE,
                                                    Identifier.parse("leafia:entity_am_beam"))));

    public static final Reg.EntityHandle<PWRDebrisEntity> ENTITY_LWR_DEBRIS =
            Cursed.REG.entity(
                    "entity_lwr_debris",
                    () ->
                            EntityType.Builder.<PWRDebrisEntity>of(
                                            PWRDebrisEntity::new, MobCategory.MISC)
                                    .noLootTable()
                                    .sized(.5F, .5F)
                                    .clientTrackingRange(63)
                                    .updateInterval(1)
                                    .build(
                                            ResourceKey.create(
                                                    Registries.ENTITY_TYPE,
                                                    Identifier.parse("leafia:entity_lwr_debris"))));

    public static final Reg.EntityHandle<AnnihilationCubeEntity> ANNIHILATION_CUBE =
            Cursed.REG.entity(
                    "annihilation_cube",
                    () ->
                            EntityType.Builder.of(AnnihilationCubeEntity::new, MobCategory.MISC)
                                    .noSummon()
                                    .noLootTable()
                                    .fireImmune()
                                    .sized(.1F, .1F)
                                    .clientTrackingRange(0)
                                    .updateInterval(Integer.MAX_VALUE)
                                    .build(
                                            ResourceKey.create(
                                                    Registries.ENTITY_TYPE,
                                                    Identifier.parse("leafia:annihilation_cube"))));

    public static final Reg.EntityHandle<CustomNukeMissileEntity> ENTITY_MISSILE_CUSTOMNUKE =
            Cursed.REG.entity(
                    "entity_missile_customnuke",
                    () ->
                            EntityType.Builder.<CustomNukeMissileEntity>of(
                                            CustomNukeMissileEntity::new, MobCategory.MISC)
                                    .noLootTable()
                                    .fireImmune()
                                    .sized(1.5F, 1.5F)
                                    .clientTrackingRange(63)
                                    .updateInterval(1)
                                    .build(
                                            ResourceKey.create(
                                                    Registries.ENTITY_TYPE,
                                                    Identifier.parse(
                                                            "leafia:entity_missile_customnuke"))));

    public static final Reg.EntityHandle<ElevatorCabinEntity> ENTITY_ELEVATOR =
            Cursed.REG.entity(
                    "entity_elevator",
                    () ->
                            EntityType.Builder.of(ElevatorCabinEntity::new, MobCategory.MISC)
                                    .noLootTable()
                                    .sized(36 / 16F, 2.5F)
                                    .clientTrackingRange(63)
                                    .updateInterval(1)
                                    .build(
                                            ResourceKey.create(
                                                    Registries.ENTITY_TYPE,
                                                    Identifier.parse("leafia:entity_elevator"))));

    public static final Reg.EntityHandle<ElevatorWeightEntity> ENTITY_COUNTERWEIGHT =
            Cursed.REG.entity(
                    "entity_counterweight",
                    () ->
                            EntityType.Builder.of(ElevatorWeightEntity::new, MobCategory.MISC)
                                    .noLootTable()
                                    .sized(1.5F, 3.0625F)
                                    .clientTrackingRange(63)
                                    .updateInterval(1)
                                    .build(
                                            ResourceKey.create(
                                                    Registries.ENTITY_TYPE,
                                                    Identifier.parse(
                                                            "leafia:entity_counterweight"))));

    public static final Reg.EntityHandle<RainbowEntity> ENTITY_RAINBOW =
            Cursed.REG.entity(
                    "entity_rainbow",
                    () ->
                            EntityType.Builder.<RainbowEntity>of(
                                            RainbowEntity::new, MobCategory.MISC)
                                    .noLootTable()
                                    .sized(.5F, .5F)
                                    .clientTrackingRange(63)
                                    .updateInterval(1)
                                    .build(
                                            ResourceKey.create(
                                                    Registries.ENTITY_TYPE,
                                                    Identifier.parse("leafia:entity_rainbow"))));

    private CursedEntities() {}
}
