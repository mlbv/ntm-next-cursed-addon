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

package com.leafia.client;

import java.util.List;

public final class InstrumentScaleLayouts {
    public record Label(String value, float x, float y) {}

    public static final List<Label> LARGE =
            List.of(
                    new Label("0", -0x1.38p+6F, 0x1.d8p+4F),
                    new Label("10", -0x1.26aff8p+6F, 0x1.0f943ap+3F),
                    new Label("20", -0x1.f81af2p+5F, -0x1.4f054ep+3F),
                    new Label("30", -0x1.77c154p+5F, -0x1.9835e2p+4F),
                    new Label("40", -0x1.b035e2p+4F, -0x1.195ffp+5F),
                    new Label("50", -0x1.4p+2F, -0x1.34p+5F),
                    new Label("60", 0x1.1035e2p+4F, -0x1.195ffp+5F),
                    new Label("70", 0x1.27c154p+5F, -0x1.9835e2p+4F),
                    new Label("80", 0x1.a81af2p+5F, -0x1.4f054ep+3F),
                    new Label("90", 0x1.fd5ffp+5F, 0x1.0f943ap+3F),
                    new Label("100", 0x1p+6F, 0x1.d8p+4F));
    public static final List<Label> SQUARE =
            List.of(
                    new Label("0", -0x1.4p+5F, 0x1.d8p+4F),
                    new Label("·", -0x1.392abp+5F, 0x1.2c183p+4F),
                    new Label("2", -0x1.24d6b4p+5F, 0x1.0903e6p+3F),
                    new Label("·", -0x1.0386c8p+5F, -0x1.a8ceaap+0F),
                    new Label("4", -0x1.ac225p+4F, -0x1.5a2aecp+3F),
                    new Label("·", -0x1.3b3466p+4F, -0x1.2f6948p+4F),
                    new Label("6", -0x1.6e342ep+3F, -0x1.9e4236p+4F),
                    new Label("·", -0x1.1927e2p+1F, -0x1.f6d75ap+4F),
                    new Label("8", 0x1.f3cd72p+2F, -0x1.1b7782p+5F),
                    new Label("·", 0x1.252956p+4F, -0x1.2e767ep+5F),
                    new Label("10", 0x1.d1431ep+4F, -0x1.33ee78p+5F));
    private static final List<List<Label>> KNOB =
            List.of(
                    List.of(new Label("0", -0x1.4p+1F, -0x1.fp+4F)),
                    List.of(
                            new Label("0", -0x1.4p+1F, -0x1.fp+4F),
                            new Label("1", -0x1.4p+1F, 0x1.9p+4F)),
                    List.of(
                            new Label("0", -0x1.4p+1F, -0x1.fp+4F),
                            new Label("1", 0x1.5bfab8p+4F, 0x1.6p+3F),
                            new Label("2", -0x1.abfab8p+4F, 0x1.6p+3F)),
                    List.of(
                            new Label("0", -0x1.4p+1F, -0x1.fp+4F),
                            new Label("1", 0x1.98p+4F, -0x1.8p+1F),
                            new Label("2", -0x1.4p+1F, 0x1.9p+4F),
                            new Label("3", -0x1.e8p+4F, -0x1.8p+1F)),
                    List.of(
                            new Label("0", -0x1.4p+1F, -0x1.fp+4F),
                            new Label("1", 0x1.8212c6p+4F, -0x1.74e116p+3F),
                            new Label("2", 0x1.bea7d4p+3F, 0x1.3a708ap+4F),
                            new Label("3", -0x1.2f53eap+4F, 0x1.3a708ap+4F),
                            new Label("4", -0x1.d212c6p+4F, -0x1.74e116p+3F)),
                    List.of(
                            new Label("0", -0x1.4p+1F, -0x1.fp+4F),
                            new Label("1", 0x1.5bfab8p+4F, -0x1.1p+4F),
                            new Label("2", 0x1.5bfab8p+4F, 0x1.6p+3F),
                            new Label("3", -0x1.4p+1F, 0x1.9p+4F),
                            new Label("4", -0x1.abfab8p+4F, 0x1.6p+3F),
                            new Label("5", -0x1.abfab8p+4F, -0x1.1p+4F)),
                    List.of(
                            new Label("0", -0x1.4p+1F, -0x1.fp+4F),
                            new Label("1", 0x1.3642bp+4F, -0x1.4752ccp+4F),
                            new Label("2", 0x1.8cc488p+4F, 0x1.9d83d8p+1F),
                            new Label("3", 0x1.34c284p+3F, 0x1.63a252p+4F),
                            new Label("4", -0x1.d4c284p+3F, 0x1.63a252p+4F),
                            new Label("5", -0x1.dcc488p+4F, 0x1.9d83d8p+1F),
                            new Label("6", -0x1.8642bp+4F, -0x1.4752ccp+4F)),
                    List.of(
                            new Label("0", -0x1.4p+1F, -0x1.fp+4F),
                            new Label("1", 0x1.14c8aap+4F, -0x1.6cc8aap+4F),
                            new Label("2", 0x1.98p+4F, -0x1.8p+1F),
                            new Label("3", 0x1.14c8aap+4F, 0x1.0cc8aap+4F),
                            new Label("4", -0x1.4p+1F, 0x1.9p+4F),
                            new Label("5", -0x1.64c8aap+4F, 0x1.0cc8aap+4F),
                            new Label("6", -0x1.e8p+4F, -0x1.8p+1F),
                            new Label("7", -0x1.64c8aap+4F, -0x1.6cc8aap+4F)),
                    List.of(
                            new Label("0", -0x1.4p+1F, -0x1.fp+4F),
                            new Label("1", 0x1.eff00cp+3F, -0x1.87301ap+4F),
                            new Label("2", 0x1.9131a2p+4F, -0x1.f72d72p+2F),
                            new Label("3", 0x1.5bfab8p+4F, 0x1.6p+3F),
                            new Label("4", 0x1.c4e66cp+2F, 0x1.74fb78p+4F),
                            new Label("5", -0x1.827336p+3F, 0x1.74fb78p+4F),
                            new Label("6", -0x1.abfab8p+4F, 0x1.6p+3F),
                            new Label("7", -0x1.e131a2p+4F, -0x1.f72d72p+2F),
                            new Label("8", -0x1.47f806p+4F, -0x1.87301ap+4F)),
                    List.of(
                            new Label("0", -0x1.4p+1F, -0x1.fp+4F),
                            new Label("1", 0x1.bea7d4p+3F, -0x1.9a708ap+4F),
                            new Label("2", 0x1.8212c6p+4F, -0x1.74e116p+3F),
                            new Label("3", 0x1.8212c6p+4F, 0x1.69c22ap+2F),
                            new Label("4", 0x1.bea7d4p+3F, 0x1.3a708ap+4F),
                            new Label("5", -0x1.4p+1F, 0x1.9p+4F),
                            new Label("6", -0x1.2f53eap+4F, 0x1.3a708ap+4F),
                            new Label("7", -0x1.d212c6p+4F, 0x1.69c22ap+2F),
                            new Label("8", -0x1.d212c6p+4F, -0x1.74e116p+3F),
                            new Label("9", -0x1.2f53eap+4F, -0x1.9a708ap+4F)),
                    List.of(
                            new Label("0", -0x1.4p+1F, -0x1.fp+4F),
                            new Label("1", 0x1.946a08p+3F, -0x1.a8e1bp+4F),
                            new Label("2", 0x1.6f83ep+4F, -0x1.d4363cp+3F),
                            new Label("3", 0x1.9370a4p+4F, 0x1.f839bcp-1F),
                            new Label("4", 0x1.2a9368p+4F, 0x1.eac156p+3F),
                            new Label("5", 0x1.58dd6p+2F, 0x1.7dda54p+4F),
                            new Label("6", -0x1.4c6ebp+3F, 0x1.7dda54p+4F),
                            new Label("7", -0x1.7a9368p+4F, 0x1.eac156p+3F),
                            new Label("8", -0x1.e370a4p+4F, 0x1.f839bcp-1F),
                            new Label("9", -0x1.bf83ep+4F, -0x1.d4363cp+3F),
                            new Label("10", -0x1.5a3504p+4F, -0x1.a8e1bp+4F)));

    public static List<Label> knob(int positions) {
        return KNOB.get(positions - 1);
    }

    private InstrumentScaleLayouts() {}
}
