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

public final class PanelFormatException extends IllegalArgumentException {
    private final EditError error;
    private final EditPath path;

    public PanelFormatException(String message) {
        this(EditError.INVALID_DOCUMENT, EditPath.ROOT, message);
    }

    public PanelFormatException(String message, Throwable cause) {
        this(EditError.INVALID_DOCUMENT, EditPath.ROOT, message, cause);
    }

    public PanelFormatException(EditError error, EditPath path, String message) {
        this(error, path, message, null);
    }

    public PanelFormatException(EditError error, EditPath path, String message, Throwable cause) {
        super(message, cause);
        this.error = error;
        this.path = path;
    }

    public EditError error() {
        return error;
    }

    public EditPath path() {
        return path;
    }

    public EditOutcome.Failure outcome() {
        return new EditOutcome.Failure(error, path);
    }

    public PanelFormatException prefixed(EditPath prefix) {
        return new PanelFormatException(error, prefix.then(path), getMessage(), this);
    }
}
