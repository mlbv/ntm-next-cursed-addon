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

package com.leafia.blockentity.machine;

import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

public final class RegexFilterRule {
    public enum Mode {
        RESOURCE_ID,
        ORE_DICT,
        CREATIVE_TAB
    }

    public static final int MAX_LENGTH = 50, MAX_WORK = 1 << 16;
    private final Mode mode;
    private final String expression;
    private final boolean blacklist;
    private final Pattern pattern;

    public RegexFilterRule(Mode mode, String expression, boolean blacklist) {
        RegexFilterSyntax.validate(expression);
        this.mode = mode;
        this.expression = expression;
        this.blacklist = blacklist;
        pattern = Pattern.compile(expression);
    }

    private RegexFilterRule(RegexFilterRule original, boolean blacklist) {
        mode = original.mode;
        expression = original.expression;
        pattern = original.pattern;
        this.blacklist = blacklist;
    }

    public Mode mode() {
        return mode;
    }

    public String expression() {
        return expression;
    }

    public boolean blacklist() {
        return blacklist;
    }

    public RegexFilterRule toggled() {
        return new RegexFilterRule(this, !blacklist);
    }

    public boolean sameIdentity(RegexFilterRule other) {
        return mode == other.mode && expression.equals(other.expression);
    }

    public record Evaluation(boolean accepted, boolean exhausted, int work) {}

    public static Evaluation evaluate(
            List<RegexFilterRule> rules, String resource, List<String> tags, List<String> tabs) {
        if (rules.isEmpty()) return new Evaluation(false, false, 0);
        boolean whitelist = false, matched = false;
        for (var rule : rules) if (!rule.blacklist) whitelist = true;
        var work = new Work();
        try {
            for (var rule : rules) {
                boolean matches = false;
                if (rule.mode == Mode.RESOURCE_ID)
                    matches =
                            rule.pattern
                                    .matcher(new Input(resource, 0, resource.length(), work))
                                    .matches();
                else
                    for (var value : rule.mode == Mode.ORE_DICT ? tags : tabs)
                        if (rule.pattern
                                .matcher(new Input(value, 0, value.length(), work))
                                .matches()) {
                            matches = true;
                            break;
                        }
                if (matches) {
                    if (rule.blacklist) return new Evaluation(false, false, work.used);
                    matched = true;
                }
            }
            return new Evaluation(!whitelist || matched, false, work.used);
        } catch (WorkLimit | StackOverflowError refusal) {
            return new Evaluation(false, true, work.used);
        }
    }

    private static final class Work {
        int used;

        void spend(int amount) {
            if (amount > MAX_WORK - used) throw WorkLimit.INSTANCE;
            used += amount;
        }
    }

    private static final class WorkLimit extends RuntimeException {
        static final WorkLimit INSTANCE = new WorkLimit();

        private WorkLimit() {
            super(null, null, false, false);
        }
    }

    private record Input(String value, int start, int end, Work work) implements CharSequence {
        @Override
        public int length() {
            return end - start;
        }

        @Override
        public char charAt(int index) {
            Objects.checkIndex(index, length());
            work.spend(1);
            return value.charAt(start + index);
        }

        @Override
        public CharSequence subSequence(int first, int last) {
            Objects.checkFromToIndex(first, last, length());
            return new Input(value, start + first, start + last, work);
        }

        @Override
        public String toString() {
            work.spend(length());
            return value.substring(start, end);
        }
    }
}
