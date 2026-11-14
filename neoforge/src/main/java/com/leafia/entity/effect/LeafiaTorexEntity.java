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

package com.leafia.entity.effect;

import com.hbm.client.TorexClientFX;
import com.hbm.entity.effect.NukeTorexEntity;
import com.hbm.handler.FarTracking;
import com.hbm.util.ChunkUtil;
import com.leafia.client.render.LeafiaTorexClient;
import java.util.ArrayList;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

public final class LeafiaTorexEntity extends NukeTorexEntity {
    private static final EntityDataAccessor<Long> LCE_BIRTH =
            SynchedEntityData.defineId(LeafiaTorexEntity.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Boolean> FINISHED =
            SynchedEntityData.defineId(LeafiaTorexEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SOUND =
            SynchedEntityData.defineId(LeafiaTorexEntity.class, EntityDataSerializers.BOOLEAN);
    public static final float animationSpeedShk = 6, animationSpeedGeneral = 3;
    public final ArrayList<Cloudlet> lceCloudlets = new ArrayList<>();
    public double initPosX, initPosY, initPosZ, heatScaled = 1, scaleCurrent, scaleGrow;
    public boolean reachedPlayer;
    private int simulationAge, subt, heldServerTicks;
    private float animTick;
    private int animTickI;
    private Entity boundEntity;
    private boolean calculationFinished = true, initialized;
    private static final int CATCHUP_UPDATES = 200_000;

    public LeafiaTorexEntity(EntityType<? extends LeafiaTorexEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(LCE_BIRTH, Long.MIN_VALUE);
        builder.define(FINISHED, true);
        builder.define(SOUND, true);
    }

    public boolean soundEnabled() {
        return entityData.get(SOUND);
    }

    public void soundEnabled(boolean value) {
        entityData.set(SOUND, value);
    }

    public void bind(Entity entity) {
        if (entity.level() != level())
            throw new IllegalArgumentException("Torex and producer dimensions differ");
        boundEntity = entity;
        entityData.set(FINISHED, false);
    }

    @Override
    public int age() {
        long birth = entityData.get(LCE_BIRTH);
        return birth == Long.MIN_VALUE
                ? tickCount
                : (int) Math.min(Integer.MAX_VALUE, Math.max(1, level().getGameTime() - birth));
    }

    @Override
    public LeafiaTorexEntity setScale(float scale) {
        coreHeight = convectionHeight = torusWidth = 3;
        rollerSize = 1;
        super.setScale(scale);
        return this;
    }

    @Override
    public LeafiaTorexEntity setTorexType(int type) {
        if (type < 0 || type > 3)
            throw new IllegalArgumentException("Unknown LCE Torex type " + type);
        super.setTorexType(type);
        return this;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        entityData.set(LCE_BIRTH, input.getLongOr("lce_birth", Long.MIN_VALUE));
        entityData.set(SOUND, input.getBooleanOr("lce_sound", true));
        heldServerTicks = input.getIntOr("lce_held", 0);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putFloat("Scale", (float) getScaleVal());
        output.putByte("Type", getTorexType());
        output.putLong("lce_birth", entityData.get(LCE_BIRTH));
        output.putBoolean("lce_sound", soundEnabled());
        output.putInt("lce_held", heldServerTicks);
    }

    @Override
    public void tick() {
        baseTick();
        if (!initialized) {
            initPosX = getX();
            initPosY = getY();
            initPosZ = getZ();
            initialized = true;
            if (level().isClientSide()) setScale((float) getScaleVal());
        }
        if (!level().isClientSide()) {
            if (entityData.get(LCE_BIRTH) == Long.MIN_VALUE)
                entityData.set(LCE_BIRTH, level().getGameTime() - tickCount);
            if (boundEntity != null && boundEntity.isAlive()) {
                heldServerTicks++;
                entityData.set(FINISHED, false);
            } else {
                boundEntity = null;
                entityData.set(FINISHED, true);
            }
            if (FarTracking.anyFarViewer(this)) ChunkUtil.holdOwnChunk(this);
            if (age() - heldServerTicks > maxAge) discard();
            return;
        }
        calculationFinished = entityData.get(FINISHED);
        int target = age();
        for (int spent = 0; simulationAge < target && spent < CATCHUP_UPDATES; ) {
            simulationAge++;
            simulateTick(simulationAge == target);
            spent += lceCloudlets.size();
        }
        LeafiaTorexClient.tick(this);
        if (simulationAge - subt > maxAge) discard();
    }

    private int surface(int x, int z) {
        return level().getChunkSource().getChunk(x >> 4, z >> 4, false) != null
                ? level().getHeight(Heightmap.Types.MOTION_BLOCKING, x, z)
                : LeafiaTorexClient.surface(this, x, z);
    }

    private void simulateTick(boolean live) {
        animTick = this.simulationAge * animationSpeedGeneral;
        animTickI = (int) animTick;
        double s = this.getScaleVal();
        double cs = 1.5;

        if (humidity == -1)
            humidity =
                    level().getBiome(blockPosition())
                            .value()
                            .getModifiedClimateSettings()
                            .downfall();
        if (lastSpawnY == -1) {
            lastSpawnY = initPosY - 3;
        }
        int spawnTarget =
                Math.max(surface((int) Math.floor(initPosX), (int) Math.floor(initPosZ)) - 3, 1);
        double moveSpeed = 0.5D;
        if (Math.abs(spawnTarget - lastSpawnY) < moveSpeed) {
            lastSpawnY = spawnTarget;
        } else {
            lastSpawnY += moveSpeed * Math.signum(spawnTarget - lastSpawnY);
        }
        double range = (torusWidth - rollerSize) * 0.5;
        double simSpeed = getSimulationSpeed();
        int lifetime =
                Math.min(
                        (int) Math.pow(Math.min(this.simulationAge, 1200), 2) + 200,
                        (maxAge + subt) - this.simulationAge + 200);
        boolean doSpawn =
                level().getRandom()
                                .nextInt(
                                        Math.max(
                                                        0,
                                                        (int)
                                                                Math.floor(
                                                                        1
                                                                                        / Math.max(
                                                                                                simSpeed,
                                                                                                0.001)
                                                                                - 0.25))
                                                + 1)
                        == 0;
        for (int i = 0;
                i < (doSpawn ? Math.ceil(simSpeed - 0.1) * 2 * (getTorexType() == 3 ? 5 : 1) : 0);
                i++) {
            if (getTorexType() != 3) {
                double x = initPosX + random.nextGaussian() * range;
                double z = initPosZ + random.nextGaussian() * range;
                Cloudlet cloud =
                        new Cloudlet(
                                x,
                                lastSpawnY,
                                z,
                                (float) (random.nextDouble() * 2D * Math.PI),
                                0,
                                lifetime);
                cloud.setScale(
                        (float) (Math.sqrt(s) * 3 + scaleCurrent * s),
                        (float) (Math.sqrt(s) * 3 + scaleGrow * animationSpeedGeneral * cs * s),
                        (float) (Math.sqrt(s) * 3 + scaleGrow * cs * s));
                lceCloudlets.add(cloud);
            } else {
                SequencedCloudlet cloud =
                        new SequencedCloudlet(
                                random.nextDouble() * Math.PI * 2,
                                initPosX,
                                initPosY,
                                initPosZ,
                                (float) (random.nextDouble() * 2D * Math.PI),
                                0,
                                (int) ((3.14 * 2) / 4 * 20 * 4));
                cloud.setScale(
                        (float) (Math.sqrt(s) * 3 + scaleCurrent * s) / 2,
                        (float) (Math.sqrt(s) * 3 + scaleGrow * animationSpeedGeneral * cs * s) / 2,
                        (float) (Math.sqrt(s) * 3 + scaleGrow * cs * s) / 2);
                cloud.type = TorexType.ENDOTHERMIC;
                cloud.param0 = random.nextDouble() + 0.75;
                lceCloudlets.add(cloud);
            }
        }
        if (getTorexType() == 3) {
            for (int i = 0; i < (doSpawn ? Math.ceil(simSpeed - 0.1) * 2 * 6 : 0); i++) {
                SequencedCloudlet cloud =
                        new SequencedCloudlet(
                                random.nextDouble() * Math.PI * 2,
                                initPosX,
                                initPosY,
                                initPosZ,
                                (float) (random.nextDouble() * 2D * Math.PI),
                                0,
                                (int) ((Math.sqrt(s) * 3 + scaleCurrent * s) * 15 + 25));
                cloud.setScale((float) (Math.sqrt(s) * 3 + scaleCurrent * s), 0);
                cloud.type = TorexType.ENDOTHERMIC_PILLAR;
                cloud.param0 = random.nextDouble() * 0.15 + 0.6;
                cloud.param1 = random.nextDouble() * 0.75 + 0.5;
                lceCloudlets.add(cloud);
            }
        }
        if (this.simulationAge < 120 * s) {
            if (live) TorexClientFX.skyFlash(level());
        }
        double tickOffset = getScaleVal() * 15 * 3.65;
        double simulationAgeO = simulationAge - tickOffset;
        int animTickIO = animTickI - (int) tickOffset;
        if (this.simulationAge * animationSpeedShk < 150 + tickOffset * animationSpeedShk
                && this.simulationAge > tickOffset) {
            int cloudCount = Math.min((int) (simulationAgeO * animationSpeedShk) * 2, 300);
            int shockLife = Math.max(400 - (int) (simulationAgeO * animationSpeedShk) * 20, 50);
            for (int i = 0; i < cloudCount; i++) {
                double shockRadius =
                        (simulationAgeO + random.nextDouble() * 2) * 1.5 * animationSpeedShk;
                float rot = (float) (Math.PI * 2 * random.nextDouble());
                double shockX = shockRadius * Mth.cos(rot), shockZ = -shockRadius * Mth.sin(rot);
                this.lceCloudlets.add(
                        new Cloudlet(
                                        shockX + initPosX,
                                        surface(
                                                (int) (shockX + initPosX) + 1,
                                                (int) (shockZ + initPosZ)),
                                        shockZ + initPosZ,
                                        rot,
                                        0,
                                        shockLife,
                                        TorexType.SHOCK)
                                .setScale((float) s * 5F * 2, (float) s * 2F * 2)
                                .setMotion(
                                        Mth.clamp(
                                                0.25 * (int) (simulationAgeO * animationSpeedShk)
                                                        - 5,
                                                0,
                                                1)));
            }
        }
        if (this.simulationAge < 200 && getTorexType() != 3) {
            lifetime *= s;
            for (int i = 0; i < 2; i++) {
                Cloudlet cloud =
                        new Cloudlet(
                                initPosX,
                                initPosY + coreHeight,
                                initPosZ,
                                (float) (random.nextDouble() * 2D * Math.PI),
                                0,
                                lifetime,
                                TorexType.RING);
                cloud.setScale(
                        1F + (float) scaleCurrent * 0.0025F * (float) (cs * s),
                        1F + animTick * 0.0025F * 5F * (float) (cs * s),
                        1F + this.simulationAge * 0.0025F * 5F * (float) (cs * s));
                lceCloudlets.add(cloud);
            }
        }
        if (this.humidity > 0 && animTick < 220 + tickOffset && animTick > tickOffset) {
            spawnCondensationClouds(animTickIO, this.humidity, firstCondenseHeight, 80, 4, s, cs);
            spawnCondensationClouds(animTickIO, this.humidity, secondCondenseHeight, 80, 2, s, cs);
        }
        lceCloudlets.removeIf(x -> x.isDead);
        for (Cloudlet cloud : lceCloudlets) {
            cloud.update();
        }
        if (getTorexType() != 3)
            coreHeight +=
                    0.15
                            / (Math.max(this.simulationAge - 240, 0)
                                            / (Math.pow(s, 0.6) * 1.6)
                                            * 1.75
                                    + 1);
        torusWidth +=
                0.05
                        / (Math.max(this.simulationAge - 300, 0) / (Math.pow(s, 0.6) * 1.75) * 1.75
                                + 1);
        rollerSize = torusWidth * 0.35;
        convectionHeight = coreHeight + rollerSize;
        scaleCurrent +=
                (0.0025 * simSpeed)
                        / (Math.max(this.simulationAge - 300, 0) / (Math.pow(s, 0.6) * 1.45) * 1.75
                                + 1);
        scaleGrow += (0.0025 * 6) / (Math.max(this.simulationAge - 600, 0) / 350d + 1);
        int maxHeat = (int) (50 * s * s);
        if (this.getTorexType() == 3) maxHeat *= 2;
        heat = maxHeat - Math.pow((maxHeat * (this.simulationAge - subt)) / maxAge, 0.6);
        heatScaled = (maxHeat - Math.pow((maxHeat * this.simulationAge) / maxAge, 0.6)) / maxHeat;
    }

    public void spawnCondensationClouds(
            int age, float humidity, int height, int count, int spreadAngle, double s, double cs) {
        if ((initPosY + age) > height) {
            for (int i = 0; i < (int) (5 * humidity * count / (double) spreadAngle); i++) {
                for (int j = 1; j < spreadAngle; j++) {
                    float angle = (float) (Math.PI * 2 * random.nextDouble());
                    float cloudTilt =
                            (float) Math.acos((height - initPosY) / (age))
                                    + (float)
                                            Math.toRadians(
                                                    humidity
                                                            * humidity
                                                            * 90
                                                            * j
                                                            * (0.1 * random.nextDouble() - 0.05));
                    double cloudSide = (double) age * Mth.sin(cloudTilt);
                    double cloudY = (double) age * Mth.cos(cloudTilt);
                    double cloudX = cloudSide * Mth.cos(angle),
                            cloudZ = -cloudSide * Mth.sin(angle);
                    Cloudlet cloud =
                            new Cloudlet(
                                    initPosX + cloudX,
                                    initPosY + cloudY,
                                    initPosZ + cloudZ,
                                    angle,
                                    0,
                                    (int) ((20 + age / 10) * (1 + random.nextDouble() * 0.1)),
                                    TorexType.CONDENSATION);
                    cloud.setScale(3F * (float) (cs * s), 4F * (float) (cs * s));
                    lceCloudlets.add(cloud);
                }
            }
        }
    }

    public double getSimulationSpeed() {
        int life = this.simulationAge - subt;
        int pauseTick = (int) (maxAge * 0.25);
        int slowTick = (int) (maxAge * 0.75);
        if (!this.calculationFinished && (this.simulationAge >= pauseTick)) {
            subt = this.simulationAge - pauseTick;
            life = pauseTick;
        }
        double out = 1;
        if (life >= slowTick)
            out *= Mth.clampedLerp((life - slowTick) / (float) (maxAge - slowTick), 1D, 0D);
        double startBoostDuration = 20 * 10;
        int slowStart = 20 * 30;
        double slowDuration = 20 * 180;
        if (this.simulationAge <= startBoostDuration) {
            out *=
                    Mth.clampedLerp(
                            LeafiaTorexCurves.exponentialOut(
                                    this.simulationAge / startBoostDuration),
                            Mth.clamp((this.getScaleVal() - 0.5) * 2 / 3 + 1, 1, 2),
                            1);
        } else if (this.simulationAge >= slowStart) {
            out *= Mth.clampedLerp((this.simulationAge - slowStart) / slowDuration, 1, 0.25);
        }
        return out;
    }

    public float getAlpha() {
        int fadeOut = maxAge * 3 / 4;
        int life = simulationAge - subt;
        if (life > fadeOut) {
            float fac = (float) (life - fadeOut) / (float) (maxAge - fadeOut);
            return 1F - fac;
        }
        return 1.0F;
    }

    TorexVector getInterpColor(double interp, byte type) {
        if (type == 0) {
            return TorexVector.createVectorHelper(
                    (nr2 + (nr1 - nr2) * interp),
                    (ng2 + (ng1 - ng2) * interp),
                    (nb2 + (nb1 - nb2) * interp));
        }
        if (type == 2) {
            return TorexVector.createVectorHelper(
                    (bg2 + (bg1 - bg2) * interp),
                    (bb2 + (bb1 - bb2) * interp),
                    (bb2 + (bb1 - bb2) * interp));
        }
        if (type == 3) {
            return TorexVector.createVectorHelper(
                    (nb2 + (nb1 - nb2) * interp),
                    (ng2 + (ng1 - ng2) * interp),
                    (nr2 + (nr1 - nr2) * interp));
        }
        return TorexVector.createVectorHelper(
                (br2 + (br1 - br2) * interp),
                (bg2 + (bg1 - bg2) * interp),
                (bb2 + (bb1 - bb2) * interp));
    }

    public class SequencedCloudlet extends Cloudlet {
        public double theta;
        public boolean first = true;
        public double t = 0;

        public SequencedCloudlet(
                double theta,
                double initPosX,
                double initPosY,
                double initPosZ,
                float angle,
                int age,
                int maxAge) {
            super(initPosX, initPosY, initPosZ, angle, age, maxAge);
            this.theta = theta;
        }

        public SequencedCloudlet(
                double theta,
                double initPosX,
                double initPosY,
                double initPosZ,
                float angle,
                int age,
                int maxAge,
                TorexType type) {
            super(initPosX, initPosY, initPosZ, angle, age, maxAge, type);
            this.theta = theta;
        }

        public double param0 = 1;
        public double param1 = 1;

        @Override
        public void update() {
            age++;
            this.curScale +=
                    Mth.clampedLerp((LeafiaTorexEntity.this.simulationAge - 600) / 1200d, 1d, 0d)
                            / this.growDiv
                            * Mth.clampedLerp(
                                    LeafiaTorexEntity.this.heatScaled,
                                    this.growingScaleEnd,
                                    this.growingScale);
            if (age > cloudletLife) {
                this.isDead = true;
            }
            this.prevPosX = this.initPosX;
            this.prevPosY = this.initPosY;
            this.prevPosZ = this.initPosZ;
            double alpha = 0;
            double beta = 0;
            double mul = scaleCurrent * 13;
            switch (type) {
                case ENDOTHERMIC -> {
                    t += 1 / 20d * 4 * getSimulationSpeed();
                    double a = Math.cos(t) - 1;
                    double b = Math.sin(t);
                    alpha = a;
                    beta = b;
                    if (beta < 0) {
                        double sign = Math.signum(alpha);
                        alpha = Math.pow(Math.abs(alpha / 2), 0.45) * sign * 2;
                    }
                    beta = (b * 0.45 + Math.pow(-alpha / 2, 1.5)) / 2 * param0;
                }
                case ENDOTHERMIC_PILLAR -> {
                    t += 1d / (cloudletLife - 20) * getSimulationSpeed();
                    if (t < 1) {
                        alpha = (1 - param0 + t * param0) * param1;
                        beta = t;
                    } else {
                        double t1 = (age - cloudletLife + 20) / 20d;
                        double ma = Math.cos(t1 * Math.PI) / 2 + 0.5;
                        double mb = Math.sin(t1 * Math.PI);
                        alpha = 1 * ma * param1;
                        if (ma > 0.5) beta = t + 0.1 * mb;
                        else beta = (t + 0.1) * mb;
                    }
                    beta *= 1.9;
                }
            }
            initPosX = LeafiaTorexEntity.this.initPosX + alpha * Math.cos(theta) * mul;
            initPosZ = LeafiaTorexEntity.this.initPosZ + alpha * Math.sin(theta) * mul;
            initPosY = LeafiaTorexEntity.this.initPosY + beta * mul;
            if (first) {
                this.prevPosX = this.initPosX;
                this.prevPosY = this.initPosY;
                this.prevPosZ = this.initPosZ;
            }
            first = false;
            this.updateColor();
        }
    }

    public class Cloudlet {
        public double initPosX;
        public double initPosY;
        public double initPosZ;
        public double prevPosX;
        public double prevPosY;
        public double prevPosZ;
        public double motionX;
        public double motionY;
        public double motionZ;
        public int age;
        public int cloudletLife;
        public float angle;
        public boolean isDead = false;
        float rangeMod = 1.0F;
        public float colorMod = 1.0F;
        public double colorR, colorG, colorB;
        public double prevColorR, prevColorG, prevColorB;
        public TorexType type;
        public float startingScale = 3F;
        public float growingScale = 5F;
        public float growingScaleEnd = 5F;
        public double curScale = 0;
        public double growDiv = 1;

        public Cloudlet(
                double initPosX,
                double initPosY,
                double initPosZ,
                float angle,
                int age,
                int maxAge) {
            this(
                    initPosX,
                    initPosY,
                    initPosZ,
                    angle,
                    age,
                    Math.min(maxAge, age + (int) (2400 / Math.max(getSimulationSpeed(), 0.001))),
                    TorexType.STANDARD);
            this.growDiv = maxAge;
        }

        public Cloudlet(
                double initPosX,
                double initPosY,
                double initPosZ,
                float angle,
                int age,
                int maxAge,
                TorexType type) {
            this.initPosX = initPosX;
            this.initPosY = initPosY;
            this.initPosZ = initPosZ;
            this.age = age;
            this.cloudletLife = maxAge;
            this.angle = angle;
            this.rangeMod = 0.3F + random.nextFloat() * 0.7F;
            this.colorMod = 0.8F + random.nextFloat() * 0.2F;
            this.type = type;
            this.growDiv = maxAge;
            this.updateColor();
        }

        public double motionMult = 1F;
        public double motionConvectionMult = 0.5F;
        public double motionLiftMult = 0.625F;
        public double motionRingMult = 0.5F;
        public double motionCondensationMult = 1F;
        public double motionShockwaveMult = 1F;

        public void update() {
            age++;
            this.curScale +=
                    Mth.clampedLerp((LeafiaTorexEntity.this.simulationAge - 600) / 1200d, 1d, 0d)
                            / this.growDiv
                            * Mth.clampedLerp(
                                    LeafiaTorexEntity.this.heatScaled,
                                    this.growingScaleEnd,
                                    this.growingScale);
            if (age > cloudletLife) {
                this.isDead = true;
            }
            this.prevPosX = this.initPosX;
            this.prevPosY = this.initPosY;
            this.prevPosZ = this.initPosZ;
            TorexVector simPos =
                    TorexVector.createVectorHelper(
                            LeafiaTorexEntity.this.initPosX - this.initPosX,
                            0,
                            LeafiaTorexEntity.this.initPosZ - this.initPosZ);
            double simPosX = LeafiaTorexEntity.this.initPosX + simPos.length();
            double simPosZ = LeafiaTorexEntity.this.initPosZ + 0D;
            double mult = this.motionMult;
            if (this.type.isMainEffect) mult *= getSimulationSpeed();
            switch (this.type) {
                case STANDARD -> {
                    TorexVector convection = getConvectionMotion(simPosX, simPosZ);
                    TorexVector lift = getLiftMotion(simPosX, simPosZ);
                    double factor =
                            Mth.clamp(
                                    (this.initPosY - LeafiaTorexEntity.this.initPosY)
                                            / LeafiaTorexEntity.this.coreHeight,
                                    0,
                                    1);
                    this.motionX = convection.xCoord * factor + lift.xCoord * (1D - factor);
                    this.motionY = convection.yCoord * factor + lift.yCoord * (1D - factor);
                    this.motionZ = convection.zCoord * factor + lift.zCoord * (1D - factor);
                }
                case RING -> {
                    TorexVector motion = getRingMotion(simPosX, simPosZ);
                    this.motionX = motion.xCoord;
                    this.motionY = motion.yCoord;
                    this.motionZ = motion.zCoord;
                }
                case CONDENSATION -> {
                    TorexVector motion = getCondensationMotion();
                    this.motionX = motion.xCoord;
                    this.motionY = motion.yCoord;
                    this.motionZ = motion.zCoord;
                }
                case SHOCK -> {
                    TorexVector motion = getShockwaveMotion();
                    this.motionX = motion.xCoord;
                    this.motionY = motion.yCoord;
                    this.motionZ = motion.zCoord;
                }
            }
            this.initPosX += this.motionX * mult;
            this.initPosY += this.motionY * mult;
            this.initPosZ += this.motionZ * mult;
            this.updateColor();
        }

        public TorexVector getCondensationMotion() {
            TorexVector delta =
                    TorexVector.createVectorHelper(
                                    initPosX - LeafiaTorexEntity.this.initPosX,
                                    0,
                                    initPosZ - LeafiaTorexEntity.this.initPosZ)
                            .normalize();
            double speed =
                    motionCondensationMult
                            * LeafiaTorexEntity.this.getScaleVal()
                            * 0.125D
                            * animationSpeedGeneral;
            delta.xCoord *= speed;
            delta.yCoord = 0;
            delta.zCoord *= speed;
            return delta;
        }

        public TorexVector getShockwaveMotion() {
            TorexVector delta =
                    TorexVector.createVectorHelper(
                                    initPosX - LeafiaTorexEntity.this.initPosX,
                                    0,
                                    initPosZ - LeafiaTorexEntity.this.initPosZ)
                            .normalize();
            double speed =
                    motionShockwaveMult
                            * LeafiaTorexEntity.this.getScaleVal()
                            * 0.25D
                            * animationSpeedShk;
            delta.xCoord *= speed;
            delta.yCoord = 0;
            delta.zCoord *= speed;
            return delta;
        }

        public TorexVector getRingMotion(double simPosX, double simPosZ) {
            if (simPosX > LeafiaTorexEntity.this.initPosX + torusWidth * 2)
                return TorexVector.createVectorHelper(0, 0, 0);
            var motion =
                    TorexMotion.toroidal(
                            LeafiaTorexEntity.this.initPosX + torusWidth,
                            LeafiaTorexEntity.this.initPosY + coreHeight * 0.35,
                            LeafiaTorexEntity.this.initPosZ,
                            simPosX,
                            initPosY,
                            simPosZ,
                            rollerSize * rangeMod * 0.25,
                            angle,
                            motionRingMult * 0.5D * animationSpeedGeneral);
            return TorexVector.createVectorHelper(motion.x(), motion.y(), motion.z());
        }

        public TorexVector getConvectionMotion(double simPosX, double simPosZ) {
            if (simPosX > LeafiaTorexEntity.this.initPosX + torusWidth * 2)
                return TorexVector.createVectorHelper(0, 0, 0);
            var motion =
                    TorexMotion.toroidal(
                            LeafiaTorexEntity.this.initPosX + torusWidth,
                            LeafiaTorexEntity.this.initPosY + coreHeight,
                            LeafiaTorexEntity.this.initPosZ,
                            simPosX,
                            initPosY,
                            simPosZ,
                            rollerSize * rangeMod,
                            angle,
                            motionConvectionMult);
            return TorexVector.createVectorHelper(motion.x(), motion.y(), motion.z());
        }

        public TorexVector getLiftMotion(double simPosX, double simPosZ) {
            double scale =
                    Mth.clamp(1D - (simPosX - (LeafiaTorexEntity.this.initPosX + torusWidth)), 0, 1)
                            * motionLiftMult;
            TorexVector motion =
                    TorexVector.createVectorHelper(
                            LeafiaTorexEntity.this.initPosX - this.initPosX,
                            (LeafiaTorexEntity.this.initPosY + convectionHeight) - this.initPosY,
                            LeafiaTorexEntity.this.initPosZ - this.initPosZ);
            motion = motion.normalize();
            motion.xCoord *= scale * animationSpeedGeneral;
            motion.yCoord *= scale * animationSpeedGeneral;
            motion.zCoord *= scale * animationSpeedGeneral;
            return motion;
        }

        public void updateColor() {
            this.prevColorR = colorR;
            this.prevColorG = colorG;
            this.prevColorB = colorB;
            double exX = LeafiaTorexEntity.this.initPosX;
            double exY = LeafiaTorexEntity.this.initPosY + LeafiaTorexEntity.this.coreHeight;
            double exZ = LeafiaTorexEntity.this.initPosZ;
            double distX = exX - initPosX;
            double distY = exY - initPosY;
            double distZ = exZ - initPosZ;
            double distSq = distX * distX + distY * distY + distZ * distZ;
            distSq /=
                    this.type == TorexType.SHOCK
                            ? LeafiaTorexEntity.this.heat * 3
                            : LeafiaTorexEntity.this.heat;
            double div = 2.5 - Math.min(1, LeafiaTorexEntity.this.getScaleVal() / 5) * 1.5;
            double col = 2D / Math.max(distSq / div, 1);
            byte type = LeafiaTorexEntity.this.getTorexType();
            TorexVector color = LeafiaTorexEntity.this.getInterpColor(col, type);
            this.colorR = color.xCoord;
            this.colorG = color.yCoord;
            this.colorB = color.zCoord;
        }

        public Vec3 getInterpPos(float interp) {
            return new Vec3(
                    this.prevPosX + (this.initPosX - this.prevPosX) * interp,
                    this.prevPosY + (this.initPosY - this.prevPosY) * interp,
                    this.prevPosZ + (this.initPosZ - this.prevPosZ) * interp);
        }

        public Vec3 getInterpColor(float interp) {
            if (this.type == TorexType.CONDENSATION) {
                return new Vec3(1F, 1F, 1F);
            }
            double greying = 0;
            if (this.type == TorexType.RING) {
                greying += 0.05;
            }
            return new Vec3(
                    (prevColorR + (colorR - prevColorR) * interp) + greying,
                    (prevColorG + (colorG - prevColorG) * interp) + greying,
                    (prevColorB + (colorB - prevColorB) * interp) + greying);
        }

        public float getAlpha() {
            float alpha =
                    (1F - ((float) age / (float) cloudletLife)) * LeafiaTorexEntity.this.getAlpha();
            if (this.type == TorexType.CONDENSATION) alpha *= 0.25;
            return Mth.clamp(alpha, 0.0001F, 1F);
        }

        public float getScale() {
            return startingScale + (float) curScale;
        }

        public Cloudlet setScale(float start, float grow, float growEnd) {
            this.startingScale = start;
            this.growingScale = grow;
            this.growingScaleEnd = growEnd;
            return this;
        }

        public Cloudlet setScale(float start, float grow) {
            return setScale(start, grow, grow);
        }

        public Cloudlet setMotion(double mult) {
            this.motionMult = mult;
            return this;
        }
    }

    public static enum TorexType {
        STANDARD(true),
        RING(true),
        CONDENSATION(false),
        SHOCK(false),
        ENDOTHERMIC(true),
        ENDOTHERMIC_PILLAR(true);
        public boolean isMainEffect;

        TorexType(boolean isMain) {
            this.isMainEffect = isMain;
        }
    }
}
