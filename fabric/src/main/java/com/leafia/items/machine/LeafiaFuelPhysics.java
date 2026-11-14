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

public final class LeafiaFuelPhysics {
    public record Spec(
            String function, double life, double meltingPoint, double emission, double reactivity) {
        public Spec(String function, double life, double meltingPoint) {
            this(function, life, meltingPoint, 1, 1);
        }
    }

    private LeafiaFuelPhysics() {}

    public static double equilibrium(String functionId, double x, double temperature) {
        double heat = temperature - 20;
        double y = 0;
        switch (functionId) {
            case "depleteduranium":
            case "depletedmox":
            case "depletednaturaluranium":
            case "depleteduranium233":
            case "depleteduranium235":
            case "depleteduranium238":
                y = 80 - 20;
                break;
            case "depletedplutonium":
                y = 90 - 20;
                break;
            case "depletedthorium":
                y = 60 - 20;
                break;
            case "depletedschrabidium":
            case "depletedmesa326":
            case "depletedhesa326":
            case "depletedsa326":
            case "depletedsa327":
                y = 100 - 20;
                break;
            case "confusium":
                y = Math.abs(Math.tan(x)) * 1000;
                break;
            case "catsmilium":
            case "meu235":
            case "nu":
                y = Math.pow(x * 8, 0.56) * 3;
                break;
            case "heu235":
            case "heu233":
                y = Math.pow(x * 8, 0.56) * 3 + Math.pow(Math.max(x - 2500, 0) / 1000, 3);
                break;
            case "mox":
                y = Math.pow(x * 8, 0.56) * 2;
                break;
            case "thmeu":
                y = Math.pow(x * 65, 0.35) * 3;
                break;
            case "lepu239":
            case "mepu239":
            case "npu":
            case "pu240":
                y = Math.pow(x * 8, 0.6) * 3;
                break;
            case "hepu239":
            case "hepu241":
                y = Math.pow(x * 8, 0.6) * 3 + Math.pow(Math.max(x - 2500, 0) / 800, 3);
                break;
            case "leam242":
            case "meam242":
            case "heam242":
                y = Math.pow(x * 8, 0.64) * 3;
                break;
            case "heam241":
                y = Math.pow(x * 8, 0.64) * 3 + Math.pow(Math.max(x - 2500, 0) / 800, 3);
                break;
            case "menp237":
            case "henp237":
                y = Math.pow(x * 8, 0.52) * 3;
                break;
            case "lesa326":
            case "mesa326":
            case "hesa326":
            case "sa326":
            case "sa327":
                y = Math.pow(x, 0.65) * 12 + Math.pow(Math.max(x - 2500, 0) / 1600, 3);
                break;
            case "ra226be":
                y = 300 / (1 + Math.pow(Math.E, -0.02 * x)) - 150;
                break;
            case "potentialinstantblowoutapplicator":
                y = Math.tan(Math.min(heat / 400, 0.5) * Math.PI) + x / 4;
                break;
            case "balefire":
                y =
                        100 * Math.pow(x / 1000 - 2, 3)
                                - 500 * Math.pow(x / 1000 - 2, 2)
                                + x / 600
                                + 2800;
                break;
            case "blazingbalefire":
                double z = x + 1000;
                y =
                        100 * Math.pow(z / 1000 - 2, 3)
                                - 500 * Math.pow(z / 1000 - 2, 2)
                                + z / 600
                                + 2800;
                break;
            case "po210":
            case "po210be":
                y = 700 + Math.pow(x * 2, 0.69);
                break;
            case "au198":
                y = 1580 + Math.pow(x, 0.75) * 2.5;
                break;
            case "pb209":
                y = 2300 + x * 0.4;
                break;
            case "pu238":
            case "pu238be":
                y = 1330 + Math.pow(x * 2, 0.62);
                break;
            case "leaus":
            case "heaus":
                y = Math.pow(x * 5, 0.65) * 2;
                break;
            case "yhxxx":
                y = Math.pow(x, 0.75) * 8;
                break;
            case "dgomega":
                y = Math.pow(1.01916169, x);
                break;
            case "kys3000":
                y = Math.tan(x);
                break;
            case "shitfuckium":
                y = (double) ShitfuckiumCurve.evaluate(x / 3200 * 0.6) * 3200 / 440 * 1.25;
                break;
            case "u238", "th232", "lead", "lithium", "emitter", "null":
                break;
            default:
                throw new IllegalArgumentException("Unknown Leafia fuel program " + functionId);
        }
        return y;
    }

    public static boolean disablesDecay(String function) {
        return switch (function) {
            case "depleteduranium",
                    "depletedmox",
                    "depletednaturaluranium",
                    "depleteduranium233",
                    "depleteduranium235",
                    "depleteduranium238",
                    "depletedplutonium",
                    "depletedthorium",
                    "depletedschrabidium",
                    "depletedmesa326",
                    "depletedhesa326",
                    "depletedsa326",
                    "depletedsa327",
                    "catsmilium",
                    "yhxxx",
                    "dgomega" ->
                    true;
            default -> false;
        };
    }

    public static LeafiaFuelState step(
            Spec fuel,
            LeafiaFuelState state,
            double incoming,
            double coolant,
            double desiredTemperature,
            double coolingRate,
            double minimumRequired,
            double heatMultiplier) {
        double y = equilibrium(fuel.function, incoming, state.heat());
        if (state.depletion() >= fuel.life && fuel.life > 0) y = 0;
        double heat = state.heat();
        double decay = state.decay();
        double heatX = Math.max(heat, 20);
        double heatMove = Math.pow(Math.abs((20 + y) - heat) + 1, .25) - 1;
        if (heatX > 20 + y) heatMove = -heatMove;
        if (Math.abs(heatMove) < .00001) heatMove = 0;
        double depletion = state.depletion();
        if (!state.melting() && (heatMove != 0 || incoming > 0))
            depletion += Math.max(heatMove / 2 + Math.pow(incoming, .95) / 2000, 0);
        if (heatMove > 0) heatMove *= heatMultiplier;
        double decayBase = Math.min(heatMove / 2, incoming);
        if (decayBase > decay) decay += (decayBase - decay) * .01;
        if (disablesDecay(fuel.function)) decay = 0;
        decay *= .99992694932;
        double coolingFactor = 1 - Math.pow(Math.min(decay * 20 / 12, 1), .5);
        if (heatMove < 0) heatMove *= coolingFactor;
        double next = heat + heatMove + Math.max(decay - Math.max(heatMove, 0), 0);
        if (Double.isNaN(next)) next = Double.MAX_VALUE;
        double cooled =
                (Math.pow(
                                        Math.max(next - desiredTemperature, 0) + 1,
                                        Math.pow(coolingRate, .5) / 100)
                                - 1)
                        * coolant;
        if (cooled < minimumRequired) cooled = 0;
        next = Math.max(next - cooled, -273.15);
        if (Double.isNaN(next)) next = Double.MAX_VALUE;
        int timer = state.generosityTimer();
        int spillage = state.spillage() + (state.melting() ? 1 : 0);
        boolean melting = state.melting();
        if (!state.melting() && fuel.meltingPoint != 0) {
            if (next >= fuel.meltingPoint) {
                if (next - heatX >= 0) timer--;
                else timer = Math.min(timer + 20, 90);
                if (timer <= 0) {
                    timer = 0;
                    melting = true;
                }
            } else {
                timer = 90;
                spillage = Math.max(spillage - 1, 0);
            }
        }
        if (state.melting() && next < fuel.meltingPoint) {
            melting = false;
            spillage = 0;
        }
        return new LeafiaFuelState(
                next,
                depletion,
                melting,
                timer,
                spillage,
                decay,
                incoming,
                cooled,
                state.nuclear() || next >= 10_000_000);
    }

    public static double neutronFlux(
            double emitterHeat,
            double emission,
            double reactivity,
            boolean splitIntoFast,
            boolean splitWithFast,
            boolean splitWithAny) {
        double compatibility = splitWithAny || splitIntoFast == splitWithFast ? 3 : .5;
        return Math.max(emitterHeat, 20) * (compatibility * emission * reactivity);
    }

    public static double moderatedFlux(
            double emitterHeat,
            double emission,
            double reactivity,
            boolean moderated,
            boolean splitWithFast,
            boolean splitWithAny) {
        double compatibility = splitWithAny || moderated != splitWithFast ? 3 : .5;
        return Math.max(emitterHeat, 20) * (compatibility * emission * reactivity);
    }
}
