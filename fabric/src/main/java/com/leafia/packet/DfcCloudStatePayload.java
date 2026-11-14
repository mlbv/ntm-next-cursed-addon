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

package com.leafia.packet;

import com.hbm.packet.PacketWire;
import com.hbm.packet.PayloadHandlerContext;
import com.hbm.packet.PayloadHandlerThread;
import com.hbm.packet.threading.ThreadedPayload;
import com.hbm.platform.Network;
import com.leafia.entity.effect.FolkvangrCloud;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public final class DfcCloudStatePayload extends ThreadedPayload {
    public static final Type<DfcCloudStatePayload> TYPE =
            new Type<>(Identifier.parse("leafia:dfc_cloud_state"));
    public static final StreamCodec<ByteBuf, DfcCloudStatePayload> STREAM_CODEC =
            streamCodec(DfcCloudStatePayload::decode);
    private final int entityId, finishTicks;
    private final UUID entityUuid;
    private final float scale, rate;
    private final boolean finished, anti;

    private DfcCloudStatePayload(Entity entity) {
        this(
                entity.getId(),
                entity.getUUID(),
                ((FolkvangrCloud) entity).dfc$scale(),
                ((FolkvangrCloud) entity).dfc$tickrate(),
                ((FolkvangrCloud) entity).dfc$finishTicks(),
                ((FolkvangrCloud) entity).dfc$finished(),
                ((FolkvangrCloud) entity).dfc$antischrab());
    }

    private DfcCloudStatePayload(
            int entityId,
            UUID entityUuid,
            float scale,
            float rate,
            int finishTicks,
            boolean finished,
            boolean anti) {
        if (entityId < 0
                || !Float.isFinite(scale)
                || scale < 0
                || !Float.isFinite(rate)
                || rate <= 0
                || finishTicks < 0) throw new IllegalArgumentException("Invalid DFC cloud state");
        this.entityId = entityId;
        this.entityUuid = entityUuid;
        this.scale = scale;
        this.rate = rate;
        this.finishTicks = finishTicks;
        this.finished = finished;
        this.anti = anti;
    }

    public static void register() {
        Network.clientbound.add(
                new Network.Registration<>(
                        TYPE,
                        STREAM_CODEC,
                        DfcCloudStatePayload::handle,
                        PayloadHandlerThread.MAIN));
    }

    public static void update(Entity entity) {
        PacketWire.sendToAllTracking(new DfcCloudStatePayload(entity), entity);
    }

    public static void sendInitial(Entity entity, ServerPlayer observer) {
        PacketWire.sendTo(new DfcCloudStatePayload(entity), observer);
    }

    private static DfcCloudStatePayload decode(ByteBuf in) {
        int id = in.readInt();
        var uuid = new UUID(in.readLong(), in.readLong());
        float scale = in.readFloat(), rate = in.readFloat();
        int ticks = in.readInt(), flags = in.readUnsignedByte();
        if ((flags & ~3) != 0) throw new IllegalArgumentException("Unknown DFC cloud flags");
        return new DfcCloudStatePayload(
                id, uuid, scale, rate, ticks, (flags & 1) != 0, (flags & 2) != 0);
    }

    private static void handle(DfcCloudStatePayload payload, PayloadHandlerContext context) {
        var player = context.playerOrNull();
        if (player == null) return;
        Entity entity = player.level().getEntity(payload.entityId);
        if (entity == null || !entity.getUUID().equals(payload.entityUuid)) return;
        ((FolkvangrCloud) entity)
                .dfc$applyState(
                        payload.scale,
                        payload.rate,
                        payload.finishTicks,
                        payload.finished,
                        payload.anti);
    }

    @Override
    public void toBytes(ByteBuf out) {
        out.writeInt(entityId);
        out.writeLong(entityUuid.getMostSignificantBits());
        out.writeLong(entityUuid.getLeastSignificantBits());
        out.writeFloat(scale);
        out.writeFloat(rate);
        out.writeInt(finishTicks);
        out.writeByte((finished ? 1 : 0) | (anti ? 2 : 0));
    }

    @Override
    public Type<DfcCloudStatePayload> type() {
        return TYPE;
    }
}
