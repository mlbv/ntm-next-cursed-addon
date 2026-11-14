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

import com.leafia.control.nodes.Node;
import com.leafia.control.types.DataValue;
import java.util.Objects;
import java.util.function.Supplier;

public final class OutputPort<T extends DataValue> extends NodeConnection<T> {
    public record Publication<T extends DataValue>(T value, T snapshot, boolean frozen) {}

    private T value;
    private T snapshot;
    private boolean frozen;
    private boolean cyclic;
    private Supplier<T> feedback;

    public OutputPort(String name, Node parent, int index, ValueType<T> type, T initial) {
        super(name, parent, index, false, type, initial);
    }

    public void publish(T value) {
        this.value = value;
    }

    public T published() {
        if (frozen) return snapshot;
        verifyPublication();
        return value;
    }

    public void verifyPublication() {
        if (value == null)
            throw new IllegalStateException(
                    "Output was not published: " + parent.type() + "/" + name);
    }

    public void clearPublication() {
        value = null;
    }

    public boolean isSnapshotFrozen() {
        return frozen;
    }

    boolean hasFeedback() {
        return feedback != null;
    }

    void classifyFeedback(boolean cyclic) {
        this.cyclic = cyclic && feedback != null;
    }

    void beginEvent() {
        value = null;
        snapshot = cyclic ? feedback.get() : null;
        frozen = cyclic;
    }

    public OutputPort<T> withFeedback(Supplier<T> feedback) {
        this.feedback = Objects.requireNonNull(feedback);
        parent.connectionChanged();
        return this;
    }

    public Publication<T> capturePublication() {
        return new Publication<>(value, snapshot, frozen);
    }

    public void restorePublication(Publication<T> saved) {
        value = saved.value();
        snapshot = saved.snapshot();
        frozen = saved.frozen();
    }
}
