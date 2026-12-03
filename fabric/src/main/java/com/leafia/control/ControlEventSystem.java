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

package com.leafia.control;

import com.hbm.capability.Binding;
import com.hbm.capability.ForeignBridges;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class ControlEventSystem {
    private final ServerLevel level;
    private final Reference2ObjectOpenHashMap<ControlProvider, Membership> members =
            new Reference2ObjectOpenHashMap<>();
    private final ObjectOpenHashSet<ControlProvider> tickables = new ObjectOpenHashSet<>();
    private final Long2ObjectOpenHashMap<ControlProvider> controllablesByPosition =
            new Long2ObjectOpenHashMap<>();
    private final Map<String, Long2ObjectOpenHashMap<ControlProvider>> controllablesByEventName =
            new Object2ObjectOpenHashMap<>();
    private final Long2ObjectOpenHashMap<ObjectOpenHashSet<ControlProvider>> positionSubscriptions =
            new Long2ObjectOpenHashMap<>();
    private int dispatchDepth;
    private int dispatched;

    private ControlEventSystem(ServerLevel level) {
        this.level = level;
    }

    public void addControllable(ControlProvider controllable) {
        if (controllable.getControlWorld() != level)
            throw new IllegalArgumentException("Control endpoint belongs to another level");
        if (!controllable.controlEndpointActive()) {
            removeControllable(controllable);
            return;
        }
        if (members.containsKey(controllable)) return;
        var membership = new Membership(controllable);
        members.put(controllable, membership);
        if (controllable instanceof BlockEntity entity) ForeignBridges.of(entity).bind(membership);
        if (!membership.severed) link(controllable);
    }

    public void removeControllable(ControlProvider controllable) {
        Membership membership = members.remove(controllable);
        unlink(controllable);
        if (membership != null && controllable instanceof BlockEntity entity)
            ForeignBridges.of(entity).unbind(membership);
        for (var iterator = positionSubscriptions.long2ObjectEntrySet().fastIterator();
                iterator.hasNext(); ) {
            ObjectOpenHashSet<ControlProvider> subscribers = iterator.next().getValue();
            subscribers.remove(controllable);
            if (subscribers.isEmpty()) iterator.remove();
        }
    }

    private void link(ControlProvider controllable) {
        long position = controllable.getControlPos().asLong();
        ControlProvider previous = controllablesByPosition.put(position, controllable);
        if (previous != null) removeControllable(previous);
        for (String event : controllable.getInEvents()) {
            if (event.equals("tick")) tickables.add(controllable);
            else
                controllablesByEventName
                        .computeIfAbsent(
                                event, _ -> new Long2ObjectOpenHashMap<>())
                        .put(position, controllable);
        }
    }

    private void unlink(ControlProvider controllable) {
        long position = controllable.getControlPos().asLong();
        controllablesByPosition.remove(position, controllable);
        tickables.remove(controllable);
        for (var iterator = controllablesByEventName.entrySet().iterator(); iterator.hasNext(); ) {
            Long2ObjectOpenHashMap<ControlProvider> targets = iterator.next().getValue();
            targets.remove(position, controllable);
            if (targets.isEmpty()) iterator.remove();
        }
    }

    public boolean isValid(ControlProvider controllable) {
        return members.containsKey(controllable);
    }

    public ControlProvider getControllable(BlockPos position) {
        ControlProvider controllable = controllablesByPosition.get(position.asLong());
        return controllable != null && canReceive(controllable) ? controllable : null;
    }

    public void subscribeTo(ControlProvider subscriber, ControlProvider target) {
        subscribeTo(subscriber, target.getControlPos());
    }

    public void subscribeTo(ControlProvider subscriber, BlockPos target) {
        positionSubscriptions
                .computeIfAbsent(target.asLong(), ignored -> new ObjectOpenHashSet<>())
                .add(subscriber);
    }

    public void unsubscribeFrom(ControlProvider subscriber, ControlProvider target) {
        unsubscribeFrom(subscriber, target.getControlPos());
    }

    public void unsubscribeFrom(ControlProvider subscriber, BlockPos target) {
        long position = target.asLong();
        ObjectOpenHashSet<ControlProvider> subscribers = positionSubscriptions.get(position);
        if (subscribers != null) {
            subscribers.remove(subscriber);
            if (subscribers.isEmpty()) positionSubscriptions.remove(position);
        }
    }

    public void broadcastEvent(BlockPos from, ControlEvent event, BlockPos position) {
        Long2ObjectOpenHashMap<ControlProvider> targets = controllablesByEventName.get(event.name);
        if (targets == null) return;
        ControlProvider target = targets.get(position.asLong());
        if (target != null) dispatch(from, event, new ControlProvider[] {target});
    }

    public void broadcastEvent(BlockPos from, ControlEvent event, Collection<BlockPos> positions) {
        Long2ObjectOpenHashMap<ControlProvider> targets = controllablesByEventName.get(event.name);
        if (targets == null) return;
        ArrayList<ControlProvider> ordered = new ArrayList<>(positions.size());
        for (BlockPos position : positions.toArray(BlockPos[]::new)) {
            ControlProvider target = targets.get(position.asLong());
            if (target != null) ordered.add(target);
        }
        dispatch(from, event, ordered.toArray(ControlProvider[]::new));
    }

    public void broadcastEvent(BlockPos from, ControlEvent event) {
        Long2ObjectOpenHashMap<ControlProvider> targets = controllablesByEventName.get(event.name);
        if (targets == null) return;
        dispatch(from, event, targets.values().toArray(ControlProvider[]::new));
    }

    public void broadcastToSubscribed(ControlProvider source, ControlEvent event) {
        ObjectOpenHashSet<ControlProvider> subscribers =
                positionSubscriptions.get(source.getControlPos().asLong());
        if (subscribers == null) return;
        dispatch(source.getControlPos(), event, subscribers.toArray(ControlProvider[]::new));
    }

    private void dispatch(BlockPos from, ControlEvent event, ControlProvider[] targets) {
        if (dispatchDepth == 0) dispatched = 0;
        if (dispatchDepth >= PanelLimits.MAX_EVENT_DEPTH)
            throw new EndpointRefusalException(
                    ControlProblem.EVENT_DEPTH, Integer.toString(PanelLimits.MAX_EVENT_DEPTH));
        dispatchDepth++;
        try {
            for (var target : targets) {
                if (!canReceive(target)) continue;
                if (++dispatched > PanelLimits.MAX_EVENT_DELIVERIES)
                    throw new EndpointRefusalException(
                            ControlProblem.EVENT_BUDGET,
                            Integer.toString(PanelLimits.MAX_EVENT_DELIVERIES));
                target.receiveEvent(from, event.copy());
            }
        } finally {
            dispatchDepth--;
        }
    }

    private boolean canReceive(ControlProvider controllable) {
        Membership membership = members.get(controllable);
        return membership != null && !membership.severed && controllable.controlEndpointActive();
    }

    public static ControlEventSystem get(Level level) {
        if (!(level instanceof ServerLevel serverLevel))
            throw new IllegalArgumentException("Control routing requires a server level");
        ControlEventSystem system =
                ((com.leafia.extprop.CursedLevelState) (serverLevel)).leafia$controlEvents();
        if (system == null)
            ((com.leafia.extprop.CursedLevelState) (serverLevel))
                    .leafia$controlEvents(system = new ControlEventSystem(serverLevel));
        return system;
    }

    public static void tick(ServerLevel level) {
        if (!level.tickRateManager().runsNormally()) return;
        ControlEventSystem system =
                ((com.leafia.extprop.CursedLevelState) (level)).leafia$controlEvents();
        if (system == null) return;
        for (ControlProvider controllable : system.tickables.toArray(ControlProvider[]::new)) {
            if (system.canReceive(controllable)) {
                system.dispatch(
                        controllable.getControlPos(),
                        ControlEvent.newEvent("tick").set(ControlEvents.TIME, level.getGameTime()),
                        new ControlProvider[] {controllable});
            }
        }
    }

    private final class Membership implements Binding {
        final ControlProvider controllable;
        boolean severed;

        Membership(ControlProvider controllable) {
            this.controllable = controllable;
        }

        @Override
        public void sever() {
            if (severed) return;
            severed = true;
            unlink(controllable);
        }

        @Override
        public void rearm(BlockEntity be) {
            if (!severed) return;
            severed = false;
            link(controllable);
        }
    }
}
