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

package com.leafia.client.render;

import com.hbm.blocks.ModBlocks;
import com.leafia.blocks.CursedBlocks;
import com.mojang.blaze3d.platform.InputConstants;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

public final class CursedMachineTooltips {
    private static final String[] NAMES = {
        "zirnox", "pwr", "rbmk", "watz", "apr", "fusion", "icf", "ams", "dfc"
    };
    private static final String[] CLASSES = {
        "fission", "fission", "fission", "fission", "particle", "fusion", "fusion", "core", "core"
    };

    private CursedMachineTooltips() {}

    public static void append(Item item, Consumer<Component> lines) {
        var window = Minecraft.getInstance().getWindow();
        boolean shift =
                InputConstants.isKeyDown(window, InputConstants.KEY_LSHIFT)
                        || InputConstants.isKeyDown(window, InputConstants.KEY_RSHIFT);
        append(item, shift, lines);
    }

    public static void append(Item item, boolean shift, Consumer<Component> lines) {
        int tier = Tiers.ITEMS.getInt(item);
        if (tier >= 0) {
            lines.accept(
                    Component.translatable(
                                    "desc.leafia.reactor_tier.title",
                                    name(tier),
                                    tier + 1,
                                    Component.translatable(
                                            "desc.leafia.reactor_tier.class." + CLASSES[tier]))
                            .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
            if (shift) {
                if (tier < NAMES.length - 1) lines.accept(tierLine("next", name(tier + 1)));
                if (tier > 0) lines.accept(tierLine("previous", name(tier - 1)));
            } else lines.accept(tierLine("shift"));
        }
        traits(BuiltInRegistries.ITEM.getKey(item).getPath(), lines);
    }

    private static Component name(int tier) {
        return Component.translatable("desc.leafia.reactor_tier.name." + NAMES[tier]);
    }

    private static Component tierLine(String key, Object... arguments) {
        return Component.literal("  ")
                .append(Component.translatable("desc.leafia.reactor_tier." + key, arguments))
                .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC);
    }

    public static void traits(String path, Consumer<Component> lines) {
        switch (path) {
            case "machine_condenser",
                    "machine_condenser_powered",
                    "machine_tower_small",
                    "machine_tower_large" ->
                    lines.accept(row("condenser", ChatFormatting.LIGHT_PURPLE));
            case "machine_turbine",
                    "machine_industrial_turbine",
                    "machine_chungus",
                    "machine_generator",
                    "machine_diesel",
                    "machine_rtg_grey",
                    "machine_flare",
                    "machine_turbofan",
                    "machine_radgen",
                    "machine_amgen",
                    "machine_geo",
                    "machine_minirtg",
                    "rtg_polonium",
                    "machine_spp_bottom",
                    "machine_spp_top" ->
                    lines.accept(row("power", ChatFormatting.AQUA));
            case "machine_solar_boiler",
                    "heat_boiler",
                    "machine_boiler",
                    "machine_industrial_boiler",
                    "machine_hephaestus" ->
                    lines.accept(row("steam", ChatFormatting.GOLD));
            case "machine_zirnox" ->
                    lines.accept(
                            suffix(
                                    row("steam", ChatFormatting.GOLD),
                                    "nuclear",
                                    ChatFormatting.DARK_GREEN));
            case "fusion_boiler" -> {
                lines.accept(
                        suffix(
                                row("multiblock", ChatFormatting.GRAY),
                                "modular",
                                ChatFormatting.GREEN));
                lines.accept(row("steam", ChatFormatting.GOLD));
            }
            case "fusion_torus",
                    "rbmk_rod",
                    "rbmk_rod_mod",
                    "rbmk_rod_reasim",
                    "rbmk_rod_reasim_mod",
                    "rbmk_fuel_rod",
                    "rbmk_fuel_rod_moderated",
                    "rbmk_fuel_rod_reasim",
                    "rbmk_fuel_rod_reasim_moderated" ->
                    lines.accept(
                            suffix(
                                    suffix(
                                            row("multiblock", ChatFormatting.GRAY),
                                            "modular",
                                            ChatFormatting.GREEN),
                                    "nuclear",
                                    ChatFormatting.DARK_GREEN));
            case "fusion_klystron",
                    "fusion_breeder",
                    "fusion_collector",
                    "fusion_coupler",
                    "icf_laser_component",
                    "icf_casing",
                    "icf_port",
                    "icf_cell",
                    "icf_emitter",
                    "icf_capacitor",
                    "icf_turbocharger",
                    "rbmk_blank",
                    "rbmk_moderator",
                    "rbmk_control",
                    "rbmk_control_mod",
                    "rbmk_control_auto",
                    "rbmk_reflector",
                    "rbmk_absorber",
                    "rbmk_outgasser",
                    "rbmk_cooler",
                    "rbmk_storage",
                    "pa_beamline",
                    "pa_rfc",
                    "pa_quadrupole",
                    "pa_dipole" ->
                    lines.accept(
                            suffix(
                                    row("multiblock", ChatFormatting.GRAY),
                                    "modular",
                                    ChatFormatting.GREEN));
            case "fusion_mhdt" -> {
                lines.accept(
                        suffix(
                                row("multiblock", ChatFormatting.GRAY),
                                "modular",
                                ChatFormatting.GREEN));
                lines.accept(row("power", ChatFormatting.AQUA));
            }
            case "struct_torus_core",
                    "struct_launcher_core",
                    "struct_launcher_core_large",
                    "struct_soyuz_core",
                    "watz_pump" ->
                    lines.accept(
                            suffix(
                                    row("multiblock", ChatFormatting.GRAY),
                                    "core",
                                    ChatFormatting.RED));
            case "fusion_component",
                    "fusion_component_bscco_welded",
                    "fusion_component_blanket",
                    "fusion_component_motor",
                    "struct_launcher",
                    "struct_scaffold",
                    "watz_element",
                    "watz_cooler",
                    "watz_casing" ->
                    lines.accept(row("multiblock", ChatFormatting.GRAY));
            case "icf_controller", "pa_source", "pa_detector" ->
                    lines.accept(
                            suffix(
                                    suffix(
                                            row("multiblock", ChatFormatting.GRAY),
                                            "modular",
                                            ChatFormatting.GREEN),
                                    "core",
                                    ChatFormatting.RED));
            case "rbmk_boiler", "rbmk_heater" -> {
                lines.accept(
                        suffix(
                                row("multiblock", ChatFormatting.GRAY),
                                "modular",
                                ChatFormatting.GREEN));
                lines.accept(row("steam", ChatFormatting.GOLD));
            }
            case "watz" -> {
                lines.accept(row("multiblock", ChatFormatting.GRAY));
                lines.accept(
                        suffix(
                                row("steam", ChatFormatting.GOLD),
                                "nuclear",
                                ChatFormatting.DARK_GREEN));
            }
            case "struct_watz_core" -> {
                lines.accept(
                        suffix(row("multiblock", ChatFormatting.GRAY), "core", ChatFormatting.RED));
                lines.accept(
                        suffix(
                                row("steam", ChatFormatting.GOLD),
                                "nuclear",
                                ChatFormatting.DARK_GREEN));
            }
            case "struct_icf_core" ->
                    lines.accept(
                            suffix(
                                    suffix(
                                            row("multiblock", ChatFormatting.GRAY),
                                            "core",
                                            ChatFormatting.RED),
                                    "nuclear",
                                    ChatFormatting.DARK_GREEN));
            case "icf_component",
                    "icf_component_vessel",
                    "icf_component_vessel_welded",
                    "icf_component_structure",
                    "icf_component_structure_bolted" ->
                    lines.accept(
                            suffix(
                                    row("multiblock", ChatFormatting.GRAY),
                                    "nuclear",
                                    ChatFormatting.DARK_GREEN));
        }
    }

    private static MutableComponent row(String key, ChatFormatting color) {
        return Component.literal("< ")
                .append(Component.translatable("trait.leafia.machine." + key))
                .append(" >")
                .withStyle(color);
    }

    private static MutableComponent suffix(MutableComponent row, String key, ChatFormatting color) {
        return row.append(
                Component.literal(" -")
                        .append(Component.translatable("trait.leafia.machine." + key))
                        .withStyle(color));
    }

    private static final class Tiers {
        private static final Reference2IntOpenHashMap<Item> ITEMS = build();

        private static Reference2IntOpenHashMap<Item> build() {
            var items = new Reference2IntOpenHashMap<Item>();
            items.defaultReturnValue(-1);
            add(items, 0, ModBlocks.REACTOR_ZIRNOX.get());
            add(
                    items,
                    1,
                    CursedBlocks.LWR_ELEMENT.get(),
                    CursedBlocks.REACTOR_ELEMENT.get(),
                    CursedBlocks.REACTOR_ELEMENT_BLANK.get(),
                    CursedBlocks.LWR_CONTROL.get(),
                    CursedBlocks.REACTOR_CONTROL.get(),
                    CursedBlocks.LWR_CHANNEL.get(),
                    CursedBlocks.REACTOR_CONDUCTOR.get(),
                    CursedBlocks.LWR_EXCHANGER.get(),
                    CursedBlocks.LWR_TERMINAL.get(),
                    CursedBlocks.REACTOR_HATCH.get(),
                    CursedBlocks.REACTOR_HATCH_ALT.get(),
                    CursedBlocks.LWR_PORT.get(),
                    CursedBlocks.LWR_OCCS_IN.get(),
                    CursedBlocks.LWR_OCCS_OUT.get(),
                    CursedBlocks.LWR_SIGNAL.get());
            add(
                    items,
                    2,
                    ModBlocks.RBMK_ABSORBER.get(),
                    ModBlocks.RBMK_AUTOLOADER.get(),
                    ModBlocks.RBMK_BLANK.get(),
                    ModBlocks.RBMK_BOILER.get(),
                    ModBlocks.RBMK_CONTROL.get(),
                    ModBlocks.RBMK_CONTROL_MOD.get(),
                    ModBlocks.RBMK_CONTROL_AUTO.get(),
                    ModBlocks.RBMK_CONSOLE.get(),
                    ModBlocks.RBMK_CRANE_CONSOLE.get(),
                    ModBlocks.RBMK_COOLER.get(),
                    ModBlocks.RBMK_HEATER.get(),
                    ModBlocks.RBMK_STORAGE.get(),
                    ModBlocks.RBMK_ROD.get(),
                    ModBlocks.RBMK_ROD_MODERATED.get(),
                    ModBlocks.RBMK_ROD_REASIM.get(),
                    ModBlocks.RBMK_ROD_REASIM_MODERATED.get(),
                    CursedBlocks.RBMK_ROD_REALERSIM.get(),
                    CursedBlocks.RBMK_ROD_REALERSIM_MOD.get());
            add(
                    items,
                    3,
                    ModBlocks.WATZ.get(),
                    ModBlocks.STRUCT_WATZ_CORE.get(),
                    ModBlocks.WATZ_COOLER.get(),
                    ModBlocks.WATZ_ELEMENT.get(),
                    ModBlocks.WATZ_PUMP.get());
            add(
                    items,
                    4,
                    CursedBlocks.APR_CORE.get(),
                    CursedBlocks.APR_PORT.get(),
                    CursedBlocks.APR_COMPONENT.get(),
                    CursedBlocks.APR_OUTLET.get());
            add(
                    items,
                    5,
                    ModBlocks.FUSION_TORUS.get(),
                    ModBlocks.FUSION_KLYSTRON.get(),
                    ModBlocks.FUSION_COMPONENT.get(),
                    ModBlocks.FUSION_COMPONENT_BSCCO_WELDED.get(),
                    ModBlocks.FUSION_COMPONENT_BLANKET.get(),
                    ModBlocks.FUSION_COMPONENT_MOTOR.get(),
                    ModBlocks.STRUCT_TORUS_CORE.get(),
                    ModBlocks.FUSION_BOILER.get(),
                    ModBlocks.FUSION_MHDT.get(),
                    ModBlocks.FUSION_BREEDER.get(),
                    ModBlocks.FUSION_COLLECTOR.get(),
                    ModBlocks.FUSION_COUPLER.get());
            add(
                    items,
                    6,
                    ModBlocks.STRUCT_ICF_CORE.get(),
                    ModBlocks.ICF_COMPONENT.get(),
                    ModBlocks.ICF_COMPONENT_VESSEL.get(),
                    ModBlocks.ICF_COMPONENT_VESSEL_WELDED.get(),
                    ModBlocks.ICF_COMPONENT_STRUCTURE.get(),
                    ModBlocks.ICF_COMPONENT_STRUCTURE_BOLTED.get(),
                    ModBlocks.ICF_CONTROLLER.get(),
                    ModBlocks.ICF_CASING.get(),
                    ModBlocks.ICF_PORT.get(),
                    ModBlocks.ICF_CELL.get(),
                    ModBlocks.ICF_EMITTER.get(),
                    ModBlocks.ICF_CAPACITOR.get(),
                    ModBlocks.ICF_TURBOCHARGER.get());
            add(
                    items,
                    7,
                    CursedBlocks.AMS_BASE.get(),
                    CursedBlocks.AMS_EMITTER.get(),
                    CursedBlocks.AMS_LIMITER.get());
            add(
                    items,
                    8,
                    ModBlocks.DFC_CORE.get(),
                    ModBlocks.DFC_EMITTER.get(),
                    ModBlocks.DFC_RECEIVER.get(),
                    ModBlocks.DFC_STABILIZER.get(),
                    ModBlocks.DFC_INJECTOR.get(),
                    CursedBlocks.DFC_EXCHANGER.get(),
                    CursedBlocks.DFC_REINFORCED.get());
            return items;
        }

        private static void add(Reference2IntOpenHashMap<Item> map, int tier, Block... blocks) {
            for (Block block : blocks) {
                Item item = block.asItem();
                if (item != Items.AIR) map.put(item, tier);
            }
        }
    }
}
