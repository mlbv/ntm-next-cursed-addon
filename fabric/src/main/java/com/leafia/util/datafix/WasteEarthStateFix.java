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

package com.leafia.util.datafix;

import com.hbm.util.datafix.BlockStateEncoding14;
import com.hbm.util.datafix.HbmDataFixers;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import net.minecraft.nbt.ByteArrayTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.LongArrayTag;

public final class WasteEarthStateFix extends DataFix {
    public WasteEarthStateFix(Schema schema) {
        super(schema, false);
    }

    @Override
    protected TypeRewriteRule makeRule() {
        return TypeRewriteRule.seq(
                rule(HbmDataFixers.CHUNK),
                rule(HbmDataFixers.ENTITY_CHUNK),
                rule(HbmDataFixers.PLAYER),
                rule(HbmDataFixers.STRUCTURE),
                rule(HbmDataFixers.SEALED_ITEMS));
    }

    private TypeRewriteRule rule(DSL.TypeReference type) {
        return fixTypeEverywhereTyped(
                "Cursed native earth states " + type.typeName(),
                getInputSchema().getType(type),
                typed -> typed.update(DSL.remainderFinder(), WasteEarthStateFix::walk));
    }

    private static Dynamic<?> walk(Dynamic<?> value) {
        if (value.getValue() instanceof ByteArrayTag
                || value.getValue() instanceof IntArrayTag
                || value.getValue() instanceof LongArrayTag) return value;
        var entries = value.getMapValues().result();
        if (entries.isPresent()) {
            var fixed = value;
            for (var entry : entries.get().entrySet()) {
                var child = walk(entry.getValue());
                if (child != entry.getValue())
                    fixed = fixed.set(entry.getKey().asString().getOrThrow(), child);
            }
            String id = BlockStateEncoding14.name(fixed);
            if (BlockStateEncoding14.stateMap(fixed)
                    && (id.equals("hbm:waste_earth")
                            || id.equals("hbm:waste_mycelium")
                            || id.equals("hbm:waste_trinitite")
                            || id.equals("hbm:waste_trinitite_red"))) {
                var properties = BlockStateEncoding14.properties(fixed);
                properties = properties.set("contamination", properties.createString("0"));
                fixed = BlockStateEncoding14.current(fixed, properties);
            }
            return fixed;
        }
        var elements = value.asStreamOpt().result();
        if (elements.isEmpty()) return value;
        var before = elements.get().toList();
        var after = before.stream().map(WasteEarthStateFix::walk).toList();
        for (int i = 0; i < before.size(); i++)
            if (after.get(i) != before.get(i)) return value.createList(after.stream());
        return value;
    }
}
