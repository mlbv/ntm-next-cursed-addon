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

package com.leafia.items.machine;

public final class LeafiaFuelDisplay {
    public enum Rating {
        NONE,
        FINE,
        POOR,
        RISKY,
        DANGEROUS,
        JUST_NO,
        KYS,
        UNKNOWN
    }

    public record Equation(String expression, Rating rating) {}

    private LeafiaFuelDisplay() {}

    public static Equation equation(String function) {
        return switch (function) {
            case "depleteduranium",
                    "depletedmox",
                    "depletednaturaluranium",
                    "depleteduranium233",
                    "depleteduranium235",
                    "depleteduranium238" ->
                    new Equation("80-20", Rating.NONE);
            case "depletedplutonium" -> new Equation("90-20", Rating.NONE);
            case "depletedthorium" -> new Equation("60-20", Rating.NONE);
            case "depletedschrabidium",
                    "depletedmesa326",
                    "depletedhesa326",
                    "depletedsa326",
                    "depletedsa327" ->
                    new Equation("100-20", Rating.NONE);
            case "confusium" -> new Equation("abs(tan({x}))×1000", Rating.UNKNOWN);
            case "catsmilium", "meu235", "nu" -> new Equation("({x}×8)^0.56×3", Rating.FINE);
            case "heu235", "heu233" ->
                    new Equation("({x}×8)^0.56×3+(max({x}-2500,0)/1000)³", Rating.FINE);
            case "mox" -> new Equation("({x}×8)^0.56×2", Rating.FINE);
            case "thmeu" -> new Equation("({x}×65)^0.35×3", Rating.POOR);
            case "lepu239", "mepu239", "npu", "pu240" -> new Equation("({x}×8)^0.6×3", Rating.FINE);
            case "hepu239", "hepu241" ->
                    new Equation("({x}×8)^0.6×3+(max({x}-2500,0)/800)³", Rating.FINE);
            case "leam242", "meam242", "heam242" -> new Equation("({x}×8)^0.64×3", Rating.RISKY);
            case "heam241" -> new Equation("({x}×8)^0.64×3+(max({x}-2500,0)/800)³", Rating.RISKY);
            case "menp237", "henp237" -> new Equation("({x}×8)^0.52×3", Rating.FINE);
            case "lesa326", "mesa326", "hesa326", "sa326", "sa327" ->
                    new Equation("{x}^0.65×12+(max({x}-2500,0)/1600)³", Rating.RISKY);
            case "ra226be" -> new Equation("300/(1+e^(-0.02×{x}))-150", Rating.POOR);
            case "potentialinstantblowoutapplicator" ->
                    new Equation("tan(min({t}/400,0.5)×π)+{x}/4", Rating.JUST_NO);
            case "balefire" ->
                    new Equation(
                            "100({x}/1000-2)³-500({x}/1000-2)²+{x}/600+2800", Rating.DANGEROUS);
            case "blazingbalefire" ->
                    new Equation(
                            "100({x}/1000-1)³-500({x}/1000-1)²+({x}+1000)/600+2800",
                            Rating.DANGEROUS);
            case "po210", "po210be" -> new Equation("700+({x}×2)^0.69", Rating.RISKY);
            case "au198" -> new Equation("1580+{x}^0.75×2.5", Rating.RISKY);
            case "pb209" -> new Equation("2300+{x}×0.4", Rating.DANGEROUS);
            case "pu238", "pu238be" -> new Equation("1330+({x}×2)^0.62", Rating.RISKY);
            case "leaus", "heaus" -> new Equation("({x}×5)^0.65×2", Rating.FINE);
            case "yhxxx" -> new Equation("{x}^0.75×8", Rating.DANGEROUS);
            case "dgomega" -> new Equation("1.01916169^{x}", Rating.JUST_NO);
            case "kys3000" -> new Equation("tan({x})", Rating.KYS);
            case "shitfuckium" -> new Equation("", Rating.JUST_NO);
            case "u238", "th232", "lead", "lithium", "emitter", "null" ->
                    new Equation("0", Rating.NONE);
            default ->
                    throw new IllegalArgumentException("Unknown Leafia fuel program " + function);
        };
    }

    public static String multiplier(double value) {
        boolean divide = value < 1;
        double shown = Math.round((divide ? 1 / value : value) * 1000) / 1000D;
        String result = Double.toString(shown);
        if (result.endsWith(".0")) result = result.substring(0, result.length() - 2);
        return (divide ? "/" : "×") + result;
    }

    public static int status(double heat, double meltingPoint, boolean melting) {
        if (melting) return 3;
        if (heat < 0) return -1;
        if (heat / meltingPoint > .65) return 2;
        return heat > 300 ? 1 : 0;
    }

    public static int barFill(double heat, double meltingPoint) {
        double percent = heat >= 0 ? heat / meltingPoint : 1 - heat / -273.15;
        return Math.clamp((int) Math.floor(60 * percent), 0, 60);
    }

    public static String[] graph(String function, double meltingPoint) {
        if (equation(function).expression.equals("0")) return new String[0];
        int[] mapping = {1 << 6, 1 << 2, 1 << 1, 1, 1 << 7, 1 << 5, 1 << 4, 1 << 3};
        StringBuilder[] output = {
            new StringBuilder(45),
            new StringBuilder(45),
            new StringBuilder(45),
            new StringBuilder(45)
        };
        Integer previous = null;
        double increment = meltingPoint / 45 / 2;
        for (int xb = 0; xb < 90; xb += 2) {
            int[] bits = new int[4];
            for (int column = 0; column < 2; column++) {
                double x = (xb + column) * increment;
                double y = LeafiaFuelPhysics.equilibrium(function, x, 20);
                int yf = (int) (y / meltingPoint * 16 + .5),
                        target = previous == null ? yf : previous;
                if (Math.abs(yf - target) >= 1) target += (int) Math.signum(yf - target);
                int from = Math.min(yf, target), to = Math.max(yf, target);
                for (int row = 0; row < 4; row++) {
                    int y0 = row * 5, y1 = y0 + 3;
                    for (int yc = Math.max(from, y0); yc <= Math.min(to, y1); yc++)
                        bits[row] |= mapping[yc - y0 + column * 4];
                }
                previous = yf;
            }
            for (int row = 0; row < 4; row++) output[3 - row].append((char) (0x2800 + bits[row]));
        }
        return new String[] {
            output[0].toString(), output[1].toString(), output[2].toString(), output[3].toString()
        };
    }
}
