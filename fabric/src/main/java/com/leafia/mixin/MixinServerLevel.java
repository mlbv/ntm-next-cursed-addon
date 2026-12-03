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

package com.leafia.mixin;

import com.hbm.world.biome.NtmBiomes;
import com.leafia.blockentity.machine.MeteorDiverterBlockEntity;
import com.leafia.blockentity.machine.SlopAssembly;
import com.leafia.blockentity.machine.WelderWetness;
import com.leafia.blockentity.machine.WindChunkClaims;
import com.leafia.blockentity.machine.ams.AMSLinks;
import com.leafia.blockentity.machine.apr.APRAssembly;
import com.leafia.blockentity.machine.elevator.ElevatorPulleyIndex;
import com.leafia.blockentity.machine.pwr.PWRDebrisCollapses;
import com.leafia.blockentity.machine.pwr.PWRGeometryIndex;
import com.leafia.blockentity.machine.pwr.PWRLevelAccess;
import com.leafia.blockentity.network.OrdinaryAntimatter;
import com.leafia.blocks.generic.OilyCoalMining;
import com.leafia.capability.CellFaces;
import com.leafia.control.ControlEventSystem;
import com.leafia.extprop.CursedLevelState;
import com.leafia.handler.seismic.SeismicWorldState;
import com.leafia.hazard.CursedSharpDamage;
import com.leafia.items.food.CursedFluidBottles;
import com.leafia.items.special.DigammaJukebox;
import com.leafia.potion.CursedSkinDamage;
import com.leafia.world.CursedCraterAuraLevel;
import com.leafia.world.gen.sellacity.SellacityRoadMap;
import com.leafia.world.gen.sellacity.SellacityWorldgenLevel;
import com.llamalad7.mixinextras.sugar.Local;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.objects.ReferenceLinkedOpenHashSet;
import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.redstone.Orientation;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
public abstract class MixinServerLevel
        implements PWRLevelAccess, SellacityWorldgenLevel, CursedCraterAuraLevel, CursedLevelState {
    @ModifyVariable(method = "levelEvent", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private int leafia$record(
            int data,
            @Local(argsOnly = true, ordinal = 0) int event,
            @Local(argsOnly = true) BlockPos position) {
        return DigammaJukebox.playbackData((ServerLevel) (Object) this, event, position, data);
    }

    @Unique private @Nullable PWRDebrisCollapses leafia$pwrCollapses;

    @Override
    public PWRDebrisCollapses leafia$pwrCollapses() {
        if (leafia$pwrCollapses == null)
            leafia$pwrCollapses = new PWRDebrisCollapses((ServerLevel) (Object) this);
        return leafia$pwrCollapses;
    }

    @Override
    public @Nullable PWRDebrisCollapses leafia$pwrCollapsesIfPresent() {
        return leafia$pwrCollapses;
    }

    @Unique private @Nullable PWRGeometryIndex leafia$pwrGeometry;

    @Override
    public PWRGeometryIndex leafia$pwrGeometry() {
        if (leafia$pwrGeometry == null) leafia$pwrGeometry = new PWRGeometryIndex();
        return leafia$pwrGeometry;
    }

    @Override
    public @Nullable PWRGeometryIndex leafia$pwrGeometryIfPresent() {
        return leafia$pwrGeometry;
    }

    @Inject(
            method =
                    "updateNeighborsAt(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;Lnet/minecraft/world/level/redstone/Orientation;)V",
            at = @At("HEAD"))
    private void leafia$reactorBulkGeometry(
            BlockPos position,
            Block block,
            @Nullable Orientation orientation,
            CallbackInfo callback) {
        var server = (ServerLevel) (Object) this;
        APRAssembly.changed(server, position);
        AMSLinks.changed(server, position);
        SlopAssembly.changed(server, position);
        PWRGeometryIndex.changed(server, position);
        WelderWetness.changed(server, position);
    }

    @Inject(
            method =
                    "updateNeighborsAtExceptFromFacing(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;Lnet/minecraft/core/Direction;Lnet/minecraft/world/level/redstone/Orientation;)V",
            at = @At("HEAD"))
    private void leafia$reactorPartialNeighbors(
            BlockPos position,
            Block block,
            Direction excluded,
            @Nullable Orientation orientation,
            CallbackInfo callback) {
        var server = (ServerLevel) (Object) this;
        APRAssembly.changed(server, position);
        AMSLinks.changed(server, position);
        SlopAssembly.changed(server, position);
        PWRGeometryIndex.changed(server, position);
        WelderWetness.changed(server, position);
    }

    @Unique private volatile SellacityRoadMap leafia$roads;

    @Override
    public SellacityRoadMap leafia$sellacityRoads() {
        var current = leafia$roads;
        if (current != null) return current;
        synchronized (this) {
            if (leafia$roads == null) {
                var level = (ServerLevel) (Object) this;
                var dimension = level.dimension();
                int salt =
                        dimension == Level.OVERWORLD
                                ? 0
                                : dimension == Level.NETHER
                                        ? -1
                                        : dimension == Level.END
                                                ? 1
                                                : dimension.identifier().toString().hashCode();
                leafia$roads = new SellacityRoadMap(level.getSeed(), salt);
            }
            return leafia$roads;
        }
    }

    @Inject(
            method =
                    "updateNeighborsAt(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;Lnet/minecraft/world/level/redstone/Orientation;)V",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/level/redstone/CollectingNeighborUpdater;updateNeighborsAtExceptFromFacing(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;Lnet/minecraft/core/Direction;Lnet/minecraft/world/level/redstone/Orientation;)V"))
    private void leafia$neighbors(
            BlockPos pos, Block block, Orientation orientation, CallbackInfo ci) {
        SeismicWorldState.neighbors((ServerLevel) (Object) this, pos, null);
    }

    @Inject(
            method = "updateNeighborsAtExceptFromFacing",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/level/redstone/CollectingNeighborUpdater;updateNeighborsAtExceptFromFacing(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;Lnet/minecraft/core/Direction;Lnet/minecraft/world/level/redstone/Orientation;)V"))
    private void leafia$except(
            BlockPos pos,
            Block block,
            Direction omitted,
            Orientation orientation,
            CallbackInfo ci) {
        SeismicWorldState.neighbors((ServerLevel) (Object) this, pos, omitted);
    }

    @Inject(method = "destroyBlockProgress", at = @At("HEAD"))
    private void leafia$progress(int breaker, BlockPos pos, int progress, CallbackInfo callback) {
        OilyCoalMining.progress((ServerLevel) (Object) this, breaker, pos, progress);
    }

    @Unique private boolean leafia$checkedGenerator;
    @Unique private BiomeManager leafia$generatedBiomes;

    @Override
    public boolean aura$generatedCrater(BlockPos position) {
        if (!leafia$checkedGenerator) {
            leafia$checkedGenerator = true;
            var level = (ServerLevel) (Object) this;
            var source = level.getChunkSource().getGenerator().getBiomeSource();
            if (source.possibleBiomes().stream()
                    .noneMatch(
                            biome ->
                                    biome.is(NtmBiomes.CRATER) || biome.is(NtmBiomes.CRATER_INNER)))
                return false;
            var random = level.getChunkSource().randomState();
            leafia$generatedBiomes =
                    level.getBiomeManager()
                            .withDifferentSource(
                                    (x, y, z) -> source.getNoiseBiome(x, y, z, random.sampler()));
        }
        if (leafia$generatedBiomes == null) return false;
        var biome = leafia$generatedBiomes.getBiome(position);
        return biome.is(NtmBiomes.CRATER) || biome.is(NtmBiomes.CRATER_INNER);
    }

    @Unique private @Nullable ControlEventSystem leafia$controlEvents;
    @Unique private final LongLinkedOpenHashSet leafia$seismicQueue = new LongLinkedOpenHashSet();
    @Unique private final LongOpenHashSet leafia$seismicChecked = new LongOpenHashSet();
    @Unique private @Nullable WindChunkClaims leafia$windClaims;
    @Unique private @Nullable WelderWetness leafia$welderWetness;
    @Unique private @Nullable SlopAssembly leafia$slopAssembly;
    @Unique private @Nullable APRAssembly leafia$aprAssembly;
    @Unique private final LongOpenHashSet leafia$amsOwners = new LongOpenHashSet();

    @Unique
    private final Long2ObjectOpenHashMap<MeteorDiverterBlockEntity> leafia$meteorDiverters =
            new Long2ObjectOpenHashMap<>();

    @Unique
    private final Long2ObjectOpenHashMap<LongOpenHashSet> leafia$turbineShafts =
            new Long2ObjectOpenHashMap<>();

    @Unique private @Nullable ElevatorPulleyIndex leafia$elevatorPulleys;

    @Unique
    private final Long2ObjectOpenHashMap<LongOpenHashSet> leafia$lightColumns =
            new Long2ObjectOpenHashMap<>();

    @Unique
    private final ArrayList<OrdinaryAntimatter.Failure> leafia$amatFailures = new ArrayList<>(2);

    @Unique
    private final ReferenceLinkedOpenHashSet<LivingEntity> leafia$sharpTargets =
            new ReferenceLinkedOpenHashSet<>();

    @Unique
    private final ReferenceLinkedOpenHashSet<LivingEntity> leafia$skinRecoveries =
            new ReferenceLinkedOpenHashSet<>();

    @Unique
    private final ReferenceLinkedOpenHashSet<LivingEntity> leafia$retching =
            new ReferenceLinkedOpenHashSet<>();

    @Unique private @Nullable CellFaces leafia$cellFaces;

    @Override
    public @Nullable ControlEventSystem leafia$controlEvents() {
        return leafia$controlEvents;
    }

    @Override
    public void leafia$controlEvents(ControlEventSystem system) {
        leafia$controlEvents = system;
    }

    @Override
    public LongLinkedOpenHashSet leafia$seismicQueue() {
        return leafia$seismicQueue;
    }

    @Override
    public LongOpenHashSet leafia$seismicChecked() {
        return leafia$seismicChecked;
    }

    @Override
    public @Nullable WindChunkClaims leafia$windClaims() {
        return leafia$windClaims;
    }

    @Override
    public void leafia$windClaims(WindChunkClaims claims) {
        leafia$windClaims = claims;
    }

    @Override
    public @Nullable WelderWetness leafia$welderWetness() {
        return leafia$welderWetness;
    }

    @Override
    public void leafia$welderWetness(WelderWetness wetness) {
        leafia$welderWetness = wetness;
    }

    @Override
    public @Nullable SlopAssembly leafia$slopAssembly() {
        return leafia$slopAssembly;
    }

    @Override
    public void leafia$slopAssembly(SlopAssembly index) {
        leafia$slopAssembly = index;
    }

    @Override
    public @Nullable APRAssembly leafia$aprAssembly() {
        return leafia$aprAssembly;
    }

    @Override
    public void leafia$aprAssembly(APRAssembly index) {
        leafia$aprAssembly = index;
    }

    @Override
    public LongOpenHashSet leafia$amsOwners() {
        return leafia$amsOwners;
    }

    @Override
    public Long2ObjectOpenHashMap<MeteorDiverterBlockEntity> leafia$meteorDiverters() {
        return leafia$meteorDiverters;
    }

    @Override
    public Long2ObjectOpenHashMap<LongOpenHashSet> leafia$turbineShafts() {
        return leafia$turbineShafts;
    }

    @Override
    public @Nullable ElevatorPulleyIndex leafia$elevatorPulleys() {
        return leafia$elevatorPulleys;
    }

    @Override
    public void leafia$elevatorPulleys(ElevatorPulleyIndex index) {
        leafia$elevatorPulleys = index;
    }

    @Override
    public Long2ObjectOpenHashMap<LongOpenHashSet> leafia$lightColumns() {
        return leafia$lightColumns;
    }

    @Override
    public ArrayList<OrdinaryAntimatter.Failure> leafia$amatFailures() {
        return leafia$amatFailures;
    }

    @Override
    public ReferenceLinkedOpenHashSet<LivingEntity> leafia$sharpTargets() {
        return leafia$sharpTargets;
    }

    @Override
    public ReferenceLinkedOpenHashSet<LivingEntity> leafia$skinRecoveries() {
        return leafia$skinRecoveries;
    }

    @Override
    public ReferenceLinkedOpenHashSet<LivingEntity> leafia$retching() {
        return leafia$retching;
    }

    @Override
    public CellFaces leafia$cellFaces() {
        CellFaces faces = leafia$cellFaces;
        if (faces == null) {
            var level = (ServerLevel) (Object) this;
            leafia$cellFaces = faces = new CellFaces(level);
            ((com.hbm.interfaces.injected.ServerLevelExtension) (level))
                    .hbm$transitions()
                    .watchChunks(faces);
        }
        return faces;
    }

    @Override
    public @Nullable CellFaces leafia$cellFacesIfPresent() {
        return leafia$cellFaces;
    }

    @Inject(method = "addDuringTeleport", at = @At("TAIL"))
    private void leafia$deferredHazardsArrive(Entity entity, CallbackInfo callback) {
        if (!(entity instanceof LivingEntity living)) return;
        var level = (ServerLevel) (Object) this;
        CursedSharpDamage.arrived(level, living);
        CursedSkinDamage.arrived(level, living);
        CursedFluidBottles.arrived(level, living);
    }
}
