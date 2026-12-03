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

package com.leafia.blockentity.network;

import com.hbm.capability.Binding;
import com.hbm.capability.ForeignBridges;
import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.uninos.graph.LevelNodeGraph;
import com.hbm.uninos.graph.NodeNetwork;
import com.hbm.util.ChunkUtil;
import com.leafia.inventory.fluid.LftrFluidData;
import com.leafia.inventory.fluid.TaggedFluidStack;
import com.leafia.inventory.fluid.TaggedFluidTank;
import com.leafia.inventory.fluid.TaggedFluidTransfer;
import com.leafia.inventory.fluid.trait.FT_LFTRCoolant;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluid;
import org.jspecify.annotations.Nullable;

public final class FFNetwork {
    private static final long LINK_TICKS = 60;
    private static final Dead DEAD = new Dead();

    private FFNetwork() {}

    private static final class Endpoint implements Binding {
        FFConnector connector;

        Endpoint(FFConnector connector) {
            this.connector = connector;
        }

        @Override
        public void sever() {
            connector = DEAD;
        }

        @Override
        public void rearm(BlockEntity be) {
            connector = (FFConnector) be;
        }
    }

    private static final class Dead implements FFReceiver, FFProvider {
        @Override
        public boolean canConnectFF(@Nullable Direction side) {
            return false;
        }

        @Override
        public @Nullable TaggedFluidTank receiving(TaggedFluidStack offered) {
            return null;
        }

        @Override
        public @Nullable TaggedFluidTank sending(Fluid fluid) {
            return null;
        }
    }

    private record Subscription(
            Endpoint endpoint, BlockPos conductor, Direction side, Fluid fluid, long tick) {}

    private record Offer(
            Endpoint endpoint, BlockPos conductor, Direction side, TaggedFluidTank tank) {}

    private static final class State {
        final IdentityHashMap<Endpoint, Subscription> subscribers = new IdentityHashMap<>();
        final List<Offer> offers = new ArrayList<>();
        boolean settling;
    }

    private static State state(NodeNetwork<Fluid> net) {
        if (net.distributor instanceof State state) return state;
        State state = new State();
        net.distributor = state;
        return state;
    }

    public static void merge(NodeNetwork<Fluid> keep, NodeNetwork<Fluid> drain) {
        if (!(drain.distributor instanceof State from)) return;
        State into = state(keep);
        from.subscribers.forEach(
                (endpoint, subscription) ->
                        into.subscribers.merge(
                                endpoint, subscription, (a, b) -> a.tick > b.tick ? a : b));
        into.offers.addAll(from.offers);
    }

    public static void subscribe(
            ServerLevel level,
            FFReceiver receiver,
            BlockPos target,
            Direction towardTarget,
            Fluid fluid) {
        if (!receiver.canConnectFF(towardTarget)) return;
        LevelNodeGraph<Fluid> graph = FFGraph.TYPE.loaded(level);
        if (graph == null
                || graph.dataAt(target.asLong()) != fluid
                || !graph.isOpenAt(target.asLong(), towardTarget.getOpposite())) return;
        NodeNetwork<Fluid> net = graph.networkAt(target.asLong());
        if (net == null) return;
        Endpoint endpoint = endpoint(receiver);
        state(net)
                .subscribers
                .put(
                        endpoint,
                        new Subscription(
                                endpoint,
                                target.immutable(),
                                towardTarget,
                                fluid,
                                level.getGameTime()));
    }

    private static Endpoint endpoint(FFConnector connector) {
        var bridges = ForeignBridges.of((BlockEntity) connector);
        var bound = bridges.bindings();
        if (bound != null)
            for (Binding binding : bound) if (binding instanceof Endpoint endpoint) return endpoint;
        var created = new Endpoint(connector);
        bridges.bind(created);
        return created;
    }

    public static int provide(
            ServerLevel level,
            FFProvider provider,
            TaggedFluidTank sending,
            BlockPos target,
            Direction towardTarget) {
        if (sending.contents().isEmpty() || !provider.canConnectFF(towardTarget)) return 0;
        var targetState = ChunkUtil.blockStateIfLoaded(level, target);
        if (targetState == null) return 0;
        Direction incoming = towardTarget.getOpposite();
        LevelNodeGraph<Fluid> graph = FFGraph.TYPE.loaded(level);
        NodeNetwork<Fluid> net = graph == null ? null : graph.networkAt(target.asLong());
        if (net != null
                && graph.dataAt(target.asLong()) == sending.contents().fluid()
                && graph.isOpenAt(target.asLong(), incoming)) {
            State state = state(net);
            if (state.settling) throw new IllegalStateException("Reentrant FF network settlement");
            Endpoint endpoint = endpoint(provider);
            boolean present = false;
            for (Offer offer : state.offers)
                if (offer.endpoint == endpoint && offer.tank == sending) {
                    present = true;
                    break;
                }
            if (!present)
                state.offers.add(new Offer(endpoint, target.immutable(), towardTarget, sending));
            return 0;
        }
        FFReceiver receiving = FFContracts.RECEIVER.at(level, target, targetState, incoming);
        if (receiving == null || receiving == provider) return 0;
        TaggedFluidTank tank = receiving.receiving(sending.contents());
        return tank == null ? 0 : move(sending, tank, sending.contents().amount());
    }

    static void tick(ServerLevel level, LevelNodeGraph<Fluid> graph) {
        for (NodeNetwork<Fluid> net : graph.networks()) {
            if (!(net.distributor instanceof State state)) continue;
            if (state.settling) throw new IllegalStateException("Reentrant FF network settlement");
            state.settling = true;
            try {
                state.subscribers
                        .values()
                        .removeIf(
                                subscription ->
                                        level.getGameTime() - subscription.tick > LINK_TICKS
                                                || graph.networkAt(subscription.conductor.asLong())
                                                        != net
                                                || graph.dataAt(subscription.conductor.asLong())
                                                        != subscription.fluid
                                                || !subscription.endpoint.connector.canConnectFF(
                                                        subscription.side));
                for (Offer offer : state.offers) {
                    if (graph.networkAt(offer.conductor.asLong()) != net
                            || !offer.endpoint.connector.canConnectFF(offer.side)
                            || offer.tank.contents().isEmpty()) continue;
                    TaggedFluidStack source = offer.tank.contents();
                    List<TaggedFluidTank> receiving = new ArrayList<>();
                    IdentityHashMap<TaggedFluidTank, Boolean> seen = new IdentityHashMap<>();
                    long totalDemand = 0;
                    for (Subscription subscription : state.subscribers.values()) {
                        if (subscription.endpoint == offer.endpoint) continue;
                        TaggedFluidTank target =
                                ((FFReceiver) subscription.endpoint.connector).receiving(source);
                        if (target == null
                                || target == offer.tank
                                || seen.put(target, Boolean.TRUE) != null
                                || !compatible(source, target)) continue;
                        int demand = target.capacity() - target.contents().amount();
                        if (demand > 0) {
                            receiving.add(target);
                            totalDemand += demand;
                        }
                    }
                    int totalAmount = source.amount();
                    for (TaggedFluidTank target : receiving) {
                        int demand = target.capacity() - target.contents().amount();
                        float ratio = demand / (float) totalDemand;
                        int amount = Math.min(demand, (int) Math.ceil(totalAmount * ratio));
                        if (amount > 0) move(offer.tank, target, amount);
                    }
                }
            } finally {
                state.offers.clear();
                state.settling = false;
            }
        }
    }

    private static boolean compatible(TaggedFluidStack source, TaggedFluidTank target) {
        if (!target.canFill() || !target.accepts(source.fluid())) return false;
        TaggedFluidStack receiving = target.contents();
        if (receiving.isEmpty() || source.sameFluidAndData(receiving)) return true;
        return NTMFluidProperties.hasTrait(source.fluid(), FT_LFTRCoolant.class)
                && LftrFluidData.compatible(source, receiving);
    }

    public static int move(TaggedFluidTank source, TaggedFluidTank target, int maximum) {
        if (source == target || maximum <= 0 || !compatible(source.contents(), target)) return 0;
        int accepted =
                Math.min(
                        Math.min(maximum, source.contents().amount()),
                        target.capacity() - target.contents().amount());
        if (accepted <= 0) return 0;
        if (NTMFluidProperties.hasTrait(source.contents().fluid(), FT_LFTRCoolant.class)
                && !target.contents().isEmpty()) {
            LftrFluidData.exchange(source, target, 1, true);
            return LftrFluidData.moveAfterExchange(source, target, accepted, true);
        }
        return TaggedFluidTransfer.move(source, target, accepted, true);
    }
}
