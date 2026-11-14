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

import com.hbm.packet.PayloadHandlerContext;
import com.hbm.packet.PayloadHandlerThread;
import com.hbm.packet.threading.ThreadedPayload;
import com.hbm.platform.Network;
import com.leafia.inventory.container.AdvisorMenu;
import com.leafia.items.special.AdvisorHistoryEntry;
import com.leafia.items.special.AdvisorWarningKind;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

public final class AdvisorViewPayload extends ThreadedPayload {
    public static final Type<AdvisorViewPayload> TYPE =
            new Type<>(Identifier.parse("leafia:advisor_view"));
    public static final StreamCodec<ByteBuf, AdvisorViewPayload> STREAM_CODEC =
            streamCodec(AdvisorViewPayload::read);
    public final int menu;
    public final long revision;
    public final List<AdvisorHistoryEntry> history;

    public AdvisorViewPayload(int menu, long revision, List<AdvisorHistoryEntry> history) {
        this.menu = menu;
        this.revision = revision;
        this.history = List.copyOf(history);
    }

    private static AdvisorViewPayload read(ByteBuf input) {
        int menu = input.readInt();
        long revision = input.readLong();
        int count = input.readInt();
        if (count < 0 || count > input.readableBytes() / 9)
            throw new IllegalArgumentException("Invalid Advisor history size " + count);
        var entries = new ArrayList<AdvisorHistoryEntry>(count);
        for (int index = 0; index < count; index++)
            entries.add(
                    new AdvisorHistoryEntry(
                            input.readLong(),
                            AdvisorWarningKind.values()[input.readUnsignedByte()]));
        return new AdvisorViewPayload(menu, revision, entries);
    }

    public static void register() {
        Network.clientbound.add(
                new Network.Registration<>(
                        TYPE, STREAM_CODEC, AdvisorViewPayload::handle, PayloadHandlerThread.MAIN));
    }

    private static void handle(AdvisorViewPayload payload, PayloadHandlerContext context) {
        if (context.player().containerMenu instanceof AdvisorMenu menu
                && menu.containerId == payload.menu)
            menu.receive(payload.revision, payload.history);
    }

    @Override
    public void toBytes(ByteBuf output) {
        output.writeInt(menu);
        output.writeLong(revision);
        output.writeInt(history.size());
        for (var entry : history) {
            output.writeLong(entry.id());
            output.writeByte(entry.warning().ordinal());
        }
    }

    @Override
    public Type<AdvisorViewPayload> type() {
        return TYPE;
    }
}
