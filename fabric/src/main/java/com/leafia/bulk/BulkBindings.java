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

package com.leafia.bulk;

import com.hbm.blockentity.MachineBlockEntity;
import com.hbm.blocks.TickingEntityBlock;
import com.hbm.blocks.multiblock.AssembledMembers.Member;
import com.hbm.blocks.multiblock.MultiblockCoreBlock;
import com.hbm.blocks.network.FluidPipeBlock;
import com.hbm.capability.CapabilityBlock;
import com.hbm.capability.PhysicalConnector;
import com.leafia.blockentity.CursedDoorBlockEntity;
import com.leafia.blockentity.ReactorDoorBlockEntity;
import com.leafia.blockentity.machine.CoolantHeatexBlockEntity;
import com.leafia.blockentity.machine.HPBoilerBlockEntity;
import com.leafia.blockentity.machine.RTGBlastFurnaceBlockEntity;
import com.leafia.blockentity.machine.RTGHeaterBlockEntity;
import com.leafia.blockentity.machine.RegexFilterBlockEntity;
import com.leafia.blockentity.machine.SlopBlockEntity;
import com.leafia.blockentity.machine.SolBlasterBlockEntity;
import com.leafia.blockentity.machine.WindTurbineBlockEntity;
import com.leafia.blockentity.machine.ams.AMSBaseBlockEntity;
import com.leafia.blockentity.machine.ams.AMSDriverBlockEntity;
import com.leafia.blockentity.machine.apr.APRCoreBlockEntity;
import com.leafia.blockentity.machine.dfc.CoreExchangerBlockEntity;
import com.leafia.blockentity.machine.dfc.CorePulserBlockEntity;
import com.leafia.blockentity.machine.dfc.CreativeEmitterBlockEntity;
import com.leafia.blockentity.machine.dfc.DfcTargetMachine;
import com.leafia.blockentity.machine.dfc.ReinforcedAbsorberBlockEntity;
import com.leafia.blockentity.machine.elevator.ElevatorPulleyBlockEntity;
import com.leafia.blockentity.machine.lftr.MixingVatBlockEntity;
import com.leafia.blockentity.machine.lftr.SaltSeparatorBlockEntity;
import com.leafia.blockentity.machine.rbmk.CursedRealerSimBlockEntity;
import com.leafia.blockentity.machine.storage.BroofBlockEntity;
import com.leafia.blockentity.machine.storage.FFTankBlockEntity;
import com.leafia.blocks.generic.CursedDoorBlock;
import com.leafia.blocks.generic.FluorescentLightBlock;
import com.leafia.blocks.generic.LightEmitterBlock;
import com.leafia.blocks.generic.ReactorDoorBlock;
import com.leafia.blocks.machine.AmspBlock;
import com.leafia.blocks.machine.ControlPanelBlock;
import com.leafia.blocks.machine.CoolantHeatexBlock;
import com.leafia.blocks.machine.HPBoilerBlock;
import com.leafia.blocks.machine.MeteorDiverterBlock;
import com.leafia.blocks.machine.RTGBlastFurnaceBlock;
import com.leafia.blocks.machine.RTGHeaterBlock;
import com.leafia.blocks.machine.RegexFilterBlock;
import com.leafia.blocks.machine.SlopBlock;
import com.leafia.blocks.machine.SolBlasterBlock;
import com.leafia.blocks.machine.WindTurbineBlock;
import com.leafia.blocks.machine.ams.AMSBaseBlock;
import com.leafia.blocks.machine.ams.AMSBlock;
import com.leafia.blocks.machine.ams.AMSDriverBlock;
import com.leafia.blocks.machine.apr.APRCoreBlock;
import com.leafia.blocks.machine.apr.APRFluidIOBlock;
import com.leafia.blocks.machine.apr.APRPowerOutletBlock;
import com.leafia.blocks.machine.dfc.DfcMachineBlock;
import com.leafia.blocks.machine.elevator.ElevatorBufferBlock;
import com.leafia.blocks.machine.elevator.ElevatorFloorBlock;
import com.leafia.blocks.machine.elevator.ElevatorPulleyBlock;
import com.leafia.blocks.machine.lftr.MSRArbitraryBlock;
import com.leafia.blocks.machine.lftr.MSRBlock;
import com.leafia.blocks.machine.lftr.MSRDirectionalBlock;
import com.leafia.blocks.machine.lftr.MSRPlugBlock;
import com.leafia.blocks.machine.lftr.MixingVatBlock;
import com.leafia.blocks.machine.lftr.SaltSeparatorBlock;
import com.leafia.blocks.machine.pwr.PWRColumnBlock;
import com.leafia.blocks.machine.pwr.PWRComponentBlock;
import com.leafia.blocks.machine.pwr.PWRControlBlock;
import com.leafia.blocks.machine.pwr.PWRFuelBlock;
import com.leafia.blocks.machine.pwr.PWRPeripheralBlock;
import com.leafia.blocks.machine.pwr.PWRPortBlock;
import com.leafia.blocks.machine.pwr.PWRTerminalBlock;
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
import com.leafia.blocks.network.FFFilterBlock;
import com.leafia.blocks.network.FFPumpBlock;
import com.leafia.blocks.network.FFUtilityBlock;
import com.leafia.blocks.network.SPKCableBlock;
import com.leafia.blocks.test.DebugFluidBlock;
import com.leafia.blocks.test.DebugVoiderBlock;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class BulkBindings implements com.hbm.world.bulk.BulkBindings {
    public Class<?>[] types() {
        return new Class<?>[] {
            CursedDoorBlockEntity.class,
            ReactorDoorBlockEntity.class,
            CoolantHeatexBlockEntity.class,
            HPBoilerBlockEntity.class,
            RTGBlastFurnaceBlockEntity.class,
            RTGHeaterBlockEntity.class,
            RegexFilterBlockEntity.class,
            SlopBlockEntity.class,
            SolBlasterBlockEntity.class,
            WindTurbineBlockEntity.class,
            AMSBaseBlockEntity.class,
            AMSDriverBlockEntity.class,
            APRCoreBlockEntity.class,
            CoreExchangerBlockEntity.class,
            CorePulserBlockEntity.class,
            CreativeEmitterBlockEntity.class,
            DfcTargetMachine.class,
            ReinforcedAbsorberBlockEntity.class,
            ElevatorPulleyBlockEntity.class,
            MixingVatBlockEntity.class,
            SaltSeparatorBlockEntity.class,
            CursedRealerSimBlockEntity.class,
            BroofBlockEntity.class,
            FFTankBlockEntity.class,
            CursedDoorBlock.class,
            FluorescentLightBlock.class,
            LightEmitterBlock.class,
            ReactorDoorBlock.class,
            AmspBlock.class,
            ControlPanelBlock.class,
            CoolantHeatexBlock.class,
            HPBoilerBlock.class,
            MeteorDiverterBlock.class,
            RTGBlastFurnaceBlock.class,
            RTGHeaterBlock.class,
            RegexFilterBlock.class,
            SlopBlock.class,
            SolBlasterBlock.class,
            WindTurbineBlock.class,
            AMSBaseBlock.class,
            AMSBlock.class,
            AMSDriverBlock.class,
            APRCoreBlock.class,
            APRFluidIOBlock.class,
            APRPowerOutletBlock.class,
            DfcMachineBlock.class,
            ElevatorBufferBlock.class,
            ElevatorFloorBlock.class,
            ElevatorPulleyBlock.class,
            MSRArbitraryBlock.class,
            MSRBlock.class,
            MSRDirectionalBlock.class,
            MSRPlugBlock.class,
            MixingVatBlock.class,
            SaltSeparatorBlock.class,
            PWRColumnBlock.class,
            PWRComponentBlock.class,
            PWRControlBlock.class,
            PWRFuelBlock.class,
            PWRPeripheralBlock.class,
            PWRPortBlock.class,
            PWRTerminalBlock.class,
            CursedRealerSimBlock.class,
            BroofBlock.class,
            FFTankBlock.class,
            RackBlock.class,
            TurbineComponentBlock.class,
            TurbineCoreBlock.class,
            TurbineFluidPortBlock.class,
            TurbinePowerPortBlock.class,
            AmatChargerBlock.class,
            AmatPipeBlock.class,
            ControlTorchBlock.class,
            DuctEquipmentBlock.class,
            DuctGaugeBlock.class,
            DuctValveBlock.class,
            FFConverterBlock.class,
            FFFilterBlock.class,
            FFPumpBlock.class,
            FFUtilityBlock.class,
            SPKCableBlock.class,
            DebugFluidBlock.class,
            DebugVoiderBlock.class,
        };
    }

    public boolean relevant(int kind, BlockState state) {
        switch (kind) {
            case 24, 27, 46, 47, 66 -> {
                boolean result = false;
                result |= ((MultiblockCoreBlock) state.getBlock()).bulkCoreRelevant(state);
                result |= ((TickingEntityBlock) state.getBlock()).bulkTickingRelevant(state);
                return result;
            }
            case 25, 30, 31, 34, 37, 38, 39, 40, 41, 42, 48, 53, 54, 62, 67, 68 -> {
                boolean result = false;
                result |= ((MultiblockCoreBlock) state.getBlock()).bulkCoreRelevant(state);
                result |= ((TickingEntityBlock) state.getBlock()).bulkTickingRelevant(state);
                result |= ((CapabilityBlock) state.getBlock()).bulkCapabilityRelevant(state);
                return result;
            }
            case 26 -> {
                boolean result = false;
                result |= ((Member) state.getBlock()).bulkMemberRelevant(state);
                return result;
            }
            case 28, 65 -> {
                boolean result = false;
                result |= ((MultiblockCoreBlock) state.getBlock()).bulkCoreRelevant(state);
                return result;
            }
            case 29, 32, 49, 50, 51, 52, 72, 77, 79, 80 -> {
                boolean result = false;
                result |= ((TickingEntityBlock) state.getBlock()).bulkTickingRelevant(state);
                return result;
            }
            case 33, 35, 36, 43, 44, 45, 55, 56, 57, 58, 59, 60, 61, 69, 70, 76, 78, 81, 82 -> {
                boolean result = false;
                result |= ((TickingEntityBlock) state.getBlock()).bulkTickingRelevant(state);
                result |= ((CapabilityBlock) state.getBlock()).bulkCapabilityRelevant(state);
                return result;
            }
            case 63, 64 -> {
                boolean result = false;
                result |= ((MultiblockCoreBlock) state.getBlock()).bulkCoreRelevant(state);
                result |= ((CapabilityBlock) state.getBlock()).bulkCapabilityRelevant(state);
                return result;
            }
            case 71, 73, 74, 75 -> {
                boolean result = false;
                result |= ((PhysicalConnector) state.getBlock()).bulkPhysicalRelevant(state);
                result |= ((TickingEntityBlock) state.getBlock()).bulkTickingRelevant(state);
                return result;
            }
            default -> {
                return com.hbm.world.bulk.BulkBindings.super.relevant(kind, state);
            }
        }
    }

    public boolean cell(int kind, BlockState state) {
        switch (kind) {
            case 24,
                    25,
                    27,
                    28,
                    30,
                    31,
                    34,
                    37,
                    38,
                    39,
                    40,
                    41,
                    42,
                    46,
                    47,
                    48,
                    53,
                    54,
                    62,
                    63,
                    64,
                    65,
                    66,
                    67,
                    68 -> {
                boolean result = false;
                result |= ((MultiblockCoreBlock) state.getBlock()).bulkSnapshotCell(state);
                return result;
            }
            case 26 -> {
                boolean result = false;
                result |= ((Member) state.getBlock()).bulkMemberCell(state);
                return result;
            }
            default -> {
                return com.hbm.world.bulk.BulkBindings.super.cell(kind, state);
            }
        }
    }

    public boolean capture(
            int kind,
            ServerLevel level,
            BlockPos pos,
            BlockState state,
            CompoundTag data,
            Consumer<BlockPos> cells) {
        switch (kind) {
            case 24,
                    25,
                    27,
                    28,
                    30,
                    31,
                    34,
                    37,
                    38,
                    39,
                    40,
                    41,
                    42,
                    46,
                    47,
                    48,
                    53,
                    54,
                    62,
                    63,
                    64,
                    65,
                    66,
                    67,
                    68 -> {
                boolean result = false;
                result |=
                        ((MultiblockCoreBlock) state.getBlock())
                                .captureBulkCells(level, pos, state, data, cells);
                return result;
            }
            case 71 -> {
                boolean result = false;
                result |=
                        ((FluidPipeBlock) state.getBlock())
                                .captureBulkFluid(level, pos, state, data, cells);
                return result;
            }
            default -> {
                return com.hbm.world.bulk.BulkBindings.super.capture(
                        kind, level, pos, state, data, cells);
            }
        }
    }

    public void blockPublished(
            int kind, ServerLevel level, BlockPos pos, BlockState state, CompoundTag data) {
        switch (kind) {
            case 24,
                    25,
                    27,
                    28,
                    30,
                    31,
                    34,
                    37,
                    38,
                    39,
                    40,
                    41,
                    42,
                    46,
                    47,
                    48,
                    53,
                    54,
                    62,
                    63,
                    64,
                    65,
                    66,
                    67,
                    68 -> {
                ((MultiblockCoreBlock) state.getBlock()).publishBulkCells(level, pos, state, data);
                return;
            }
            case 71 -> {
                ((FluidPipeBlock) state.getBlock()).publishBulkFluid(level, pos, state, data);
                return;
            }
            default -> {
                com.hbm.world.bulk.BulkBindings.super.blockPublished(kind, level, pos, state, data);
            }
        }
    }

    public void clearInventory(int kind, BlockEntity be) {
        switch (kind) {
            case 0,
                    1,
                    2,
                    3,
                    4,
                    5,
                    6,
                    7,
                    8,
                    9,
                    10,
                    11,
                    12,
                    13,
                    14,
                    15,
                    16,
                    17,
                    18,
                    19,
                    20,
                    21,
                    22,
                    23 -> {
                ((MachineBlockEntity) be).clearBulkInventory();
                return;
            }
            default -> {
                com.hbm.world.bulk.BulkBindings.super.clearInventory(kind, be);
            }
        }
    }

    public void forgetDrops(int kind, BlockEntity be) {
        switch (kind) {
            case 0,
                    1,
                    2,
                    3,
                    4,
                    5,
                    6,
                    7,
                    8,
                    9,
                    10,
                    11,
                    12,
                    13,
                    14,
                    15,
                    16,
                    17,
                    18,
                    19,
                    20,
                    21,
                    22,
                    23 -> {
                ((MachineBlockEntity) be).forgetBulkDrops();
                return;
            }
            default -> {
                com.hbm.world.bulk.BulkBindings.super.forgetDrops(kind, be);
            }
        }
    }
}
