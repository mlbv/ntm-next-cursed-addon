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

package com.leafia.entity.effect;

final class TorexVector {
    double xCoord, yCoord, zCoord;

    private TorexVector(double x, double y, double z) {
        xCoord = x;
        yCoord = y;
        zCoord = z;
    }

    static TorexVector createVectorHelper(double x, double y, double z) {
        return new TorexVector(x, y, z);
    }

    double length() {
        return (float) Math.sqrt(xCoord * xCoord + yCoord * yCoord + zCoord * zCoord);
    }

    TorexVector normalize() {
        double length = length();
        return length < 1.0E-4D
                ? createVectorHelper(0, 0, 0)
                : createVectorHelper(xCoord / length, yCoord / length, zCoord / length);
    }
}
