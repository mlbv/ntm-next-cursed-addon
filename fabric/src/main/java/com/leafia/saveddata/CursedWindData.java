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

package com.leafia.saveddata;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Random;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

public final class CursedWindData extends SavedData {
    public static final Codec<CursedWindData> CODEC =
            RecordCodecBuilder.create(
                    instance ->
                            instance.group(
                                            Codec.DOUBLE
                                                    .fieldOf("power")
                                                    .forGetter(wind -> wind.power),
                                            Codec.INT
                                                    .fieldOf("shortWindCounter")
                                                    .forGetter(wind -> wind.randomShortWindCounter),
                                            Codec.intRange(1, Integer.MAX_VALUE)
                                                    .fieldOf("shortWindLength")
                                                    .forGetter(wind -> wind.randomShortWindLength),
                                            Codec.INT
                                                    .fieldOf("longWindCounter")
                                                    .forGetter(wind -> wind.randomLongWindCounter),
                                            Codec.intRange(1, Integer.MAX_VALUE)
                                                    .fieldOf("longWindLength")
                                                    .forGetter(wind -> wind.randomLongWindLength),
                                            Codec.BOOL
                                                    .fieldOf("strong")
                                                    .forGetter(wind -> wind.strongWind),
                                            Codec.DOUBLE
                                                    .fieldOf("startPower")
                                                    .forGetter(wind -> wind.startPower),
                                            Codec.DOUBLE
                                                    .fieldOf("endPower")
                                                    .forGetter(wind -> wind.endPower),
                                            Codec.DOUBLE
                                                    .fieldOf("angle")
                                                    .forGetter(wind -> wind.angle),
                                            Codec.DOUBLE
                                                    .fieldOf("lastAngle")
                                                    .forGetter(wind -> wind.lastAngle),
                                            Codec.INT
                                                    .fieldOf("angleCounter")
                                                    .forGetter(wind -> wind.randomAngleCounter),
                                            Codec.intRange(1, Integer.MAX_VALUE)
                                                    .fieldOf("angleLength")
                                                    .forGetter(wind -> wind.randomAngleLength),
                                            Codec.DOUBLE
                                                    .fieldOf("startAngle")
                                                    .forGetter(wind -> wind.startAngle),
                                            Codec.DOUBLE
                                                    .fieldOf("endAngle")
                                                    .forGetter(wind -> wind.endAngle))
                                    .apply(instance, CursedWindData::new));
    public static final SavedDataType<CursedWindData> TYPE =
            new SavedDataType<>(Identifier.parse("leafia:wind"), CursedWindData::new, CODEC, null);

    public double power;
    public int randomShortWindCounter;
    public int randomLongWindCounter;
    public int randomShortWindLength = 200;
    public int randomLongWindLength = 2000;
    public boolean strongWind;
    public double startPower;
    public double endPower;
    public double angle;
    public double lastAngle;
    public int randomAngleCounter;
    public int randomAngleLength = 200;
    public double startAngle;
    public double endAngle;
    private final Random random = new Random();

    public CursedWindData() {}

    private CursedWindData(
            double power,
            int shortCounter,
            int shortLength,
            int longCounter,
            int longLength,
            boolean strong,
            double startPower,
            double endPower,
            double angle,
            double lastAngle,
            int angleCounter,
            int angleLength,
            double startAngle,
            double endAngle) {
        this.power = power;
        randomShortWindCounter = shortCounter;
        randomShortWindLength = shortLength;
        randomLongWindCounter = longCounter;
        randomLongWindLength = longLength;
        strongWind = strong;
        this.startPower = startPower;
        this.endPower = endPower;
        this.angle = angle;
        this.lastAngle = lastAngle;
        randomAngleCounter = angleCounter;
        randomAngleLength = angleLength;
        this.startAngle = startAngle;
        this.endAngle = endAngle;
    }

    public static CursedWindData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    public void tick() {
        tick(random);
    }

    void tick(Random random) {
        lastAngle = angle;
        if (random.nextBoolean()) {
            randomAngleCounter++;
            if (randomAngleCounter > randomAngleLength) {
                randomAngleCounter = 0;
                randomAngleLength = 180 + random.nextInt(40);
                lastAngle = positiveModulo(lastAngle, 360);
                angle = positiveModulo(angle, 360);
                startAngle = angle;
                endAngle = angle + random.nextDouble(45 * 2) - 45;
            }
            angle = lerp(startAngle, endAngle, (double) randomAngleCounter / randomAngleLength);
        }
        randomShortWindCounter++;
        randomLongWindCounter++;
        if (randomLongWindCounter > randomLongWindLength) {
            randomLongWindCounter = 0;
            randomLongWindLength = random.nextInt(1000) + 1750;
            strongWind = random.nextFloat() >= 0.66f;
        }
        if (randomShortWindCounter > randomShortWindLength) {
            randomShortWindCounter = 0;
            randomShortWindLength = random.nextInt(200) + 150;
            startPower = power;
            endPower = calculateTargetPower(random);
        }
        power = lerp(startPower, endPower, (double) randomShortWindCounter / randomShortWindLength);
        setDirty();
    }

    private double calculateTargetPower(Random random) {
        double range = 20;
        double basePower = strongWind ? 100 - range : 5;
        double outPower = power + random.nextDouble() * range * 2 - range;
        double adjustment = basePower - power;
        outPower += adjustment / 4;
        if (outPower < 0) outPower = 0;
        if (outPower < basePower - range) outPower = basePower - range;
        if (outPower > 100) outPower = 100;
        if (outPower > basePower + range) outPower = basePower + range;
        return outPower;
    }

    private static double positiveModulo(double value, double modulus) {
        return (value % modulus + modulus) % modulus;
    }

    private static double lerp(double first, double second, double fraction) {
        return first + (second - first) * fraction;
    }
}
