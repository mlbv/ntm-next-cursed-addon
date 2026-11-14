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

package com.leafia.control.editor;

import com.leafia.control.Control;
import com.leafia.control.ControlPanel;
import com.leafia.control.EditError;
import com.leafia.control.EditPath;
import com.leafia.control.EditorSession;
import com.leafia.control.PanelEditTransaction;
import com.leafia.control.PanelFormatException;
import java.util.List;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

public record InstrumentClipboard(
        PanelEditTransaction.Instrument definition,
        EditorSession origin,
        List<UUID> originalOrder,
        Operation operation) {
    public enum Operation {
        COPY,
        CUT
    }

    public enum PasteKind {
        COPY,
        MOVE
    }

    public record Paste(Control control, PasteKind kind, int insertionIndex) {}

    public InstrumentClipboard {
        originalOrder = List.copyOf(originalOrder);
    }

    public static InstrumentClipboard capture(
            ControlPanel panel, Control source, EditorSession session, Operation operation) {
        if (!panel.controls.contains(source))
            throw new PanelFormatException(
                    EditError.INVALID_IDENTITY,
                    EditPath.of(EditPath.Field.CONTROLS).entry(source.id().toString()),
                    "Clipboard source is absent from its editor owner");
        return new InstrumentClipboard(
                PanelEditTransaction.captureInstrumentDefinition(source),
                session,
                panel.controls.stream().map(control -> control.id()).toList(),
                operation);
    }

    public Paste paste(
            ControlPanel target,
            EditorSession current,
            boolean activeTransaction,
            @Nullable Control pendingCut) {
        if (operation == Operation.CUT
                && activeTransaction
                && origin.equals(current)
                && pendingCut != null
                && pendingCut.panel == target
                && pendingCut.id().equals(definition.id())
                && target.controls.stream()
                        .noneMatch(control -> control.id().equals(definition.id()))) {
            return new Paste(pendingCut, PasteKind.MOVE, insertionIndex(target));
        }
        return new Paste(
                PanelEditTransaction.copyInstrument(target, definition),
                PasteKind.COPY,
                target.controls.size());
    }

    public int insertionIndex(ControlPanel target) {
        var original = originalOrder.indexOf(definition.id());
        if (original < 0) throw new IllegalStateException("Cut source has no original order entry");
        for (var index = original + 1; index < originalOrder.size(); index++) {
            var next = currentIndex(target, originalOrder.get(index));
            if (next >= 0) return next;
        }
        for (var index = original - 1; index >= 0; index--) {
            var previous = currentIndex(target, originalOrder.get(index));
            if (previous >= 0) return previous + 1;
        }
        return 0;
    }

    private static int currentIndex(ControlPanel panel, UUID id) {
        for (var index = 0; index < panel.controls.size(); index++)
            if (panel.controls.get(index).id().equals(id)) return index;
        return -1;
    }
}
