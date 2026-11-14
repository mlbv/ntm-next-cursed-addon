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

import java.util.ArrayDeque;

public final class RegexFilterSyntax {
    public static final int MAX_REPETITION_PRODUCT = 4096, MAX_NESTING = 8;

    public static final class Refused extends IllegalArgumentException {
        public Refused() {
            super("Regex filter expression exceeds structural work bounds");
        }
    }

    private record Flags(boolean comments, boolean unix) {}

    private final String text;
    private final ArrayDeque<Flags> groups = new ArrayDeque<>();
    private final ArrayDeque<Integer> classes = new ArrayDeque<>();
    private Flags flags = new Flags(false, false);
    private int cursor, product = 1;

    private RegexFilterSyntax(String text) {
        this.text = text;
    }

    public static void validate(String expression) {
        if (expression.indexOf(0) >= 0) throw new Refused();
        if (expression.length() > RegexFilterRule.MAX_LENGTH)
            throw new IllegalArgumentException("Regex filter expression exceeds 50 characters");
        new RegexFilterSyntax(expression).scan();
    }

    private boolean lineEnd(char value) {
        return value == '\n'
                || !flags.unix
                        && (value == '\r'
                                || value == '\u0085'
                                || value == '\u2028'
                                || value == '\u2029');
    }

    private boolean space(char value) {
        return value == ' '
                || value == '\t'
                || value == '\n'
                || value == '\u000B'
                || value == '\f'
                || value == '\r';
    }

    private char peek() {
        if (flags.comments)
            while (cursor < text.length()) {
                char value = text.charAt(cursor);
                if (space(value)) {
                    cursor++;
                    continue;
                }
                if (value == '#') {
                    while (cursor < text.length() && !lineEnd(text.charAt(cursor))) cursor++;
                    continue;
                }
                break;
            }
        return cursor == text.length() ? 0 : text.charAt(cursor);
    }

    private char take() {
        char value = peek();
        if (value != 0) cursor++;
        return value;
    }

    private void classAtom() {
        if (!classes.isEmpty()) {
            classes.pop();
            classes.push(2);
        }
    }

    private void escape() {
        if (cursor >= text.length()) return;
        char kind = text.charAt(cursor++);
        if (kind == 'Q') {
            boolean atom = false;
            while (cursor < text.length()) {
                if (text.charAt(cursor) == '\\'
                        && cursor + 1 < text.length()
                        && text.charAt(cursor + 1) == 'E') {
                    cursor += 2;
                    break;
                }
                cursor++;
                atom = true;
            }
            if (atom) classAtom();
            return;
        }
        if (kind == 'p' || kind == 'P' || kind == 'N') {
            if (take() == '{') while (peek() != 0 && take() != '}') {}
        } else if (kind == 'u') {
            for (int index = 0; index < 4; index++) take();
        } else if (kind == 'x') {
            if (take() == '{') while (peek() != 0 && take() != '}') {}
            else take();
        } else if (kind == 'c') take();
        else if (kind == 'k') {
            if (take() == '<') while (peek() != 0 && take() != '>') {}
        }
        classAtom();
    }

    private void group() {
        var previous = flags;
        if (groups.size() >= MAX_NESTING) throw new Refused();
        if (peek() != '?') {
            groups.push(previous);
            return;
        }
        take();
        char next = take();
        if (next == ':' || next == '=' || next == '!' || next == '>') {
            groups.push(previous);
            return;
        }
        if (next == '<') {
            char value = peek();
            if (value == '=' || value == '!') take();
            else {
                while (peek() != 0 && take() != '>') {}
            }
            groups.push(previous);
            return;
        }
        boolean enable = true;
        char value = next;
        while (true) {
            if (value == '-') enable = false;
            else if ("dimsuxUc".indexOf(value) >= 0) {
                if (value == 'x') flags = new Flags(enable, flags.unix);
                else if (value == 'd') flags = new Flags(flags.comments, enable);
            } else if (value == ':') {
                groups.push(previous);
                return;
            } else if (value == ')') return;
            else throw new Refused();
            value = take();
            if (value == 0) throw new Refused();
        }
    }

    private int count() {
        long result = 0;
        boolean found = false;
        while (peek() >= '0' && peek() <= '9') {
            found = true;
            result = result * 10 + (take() - '0');
            if (result > MAX_REPETITION_PRODUCT) throw new Refused();
        }
        return found ? (int) result : -1;
    }

    private void repetition() {
        int minimum = count();
        if (minimum < 0) return;
        int bound = minimum;
        if (peek() == ',') {
            take();
            int maximum = count();
            if (maximum >= 0) bound = Math.max(bound, maximum);
        }
        if (peek() != '}') return;
        take();
        bound = Math.max(1, bound);
        if (product > MAX_REPETITION_PRODUCT / bound) throw new Refused();
        product *= bound;
    }

    private void scan() {
        while (peek() != 0) {
            int position = cursor;
            char value = take();
            if (value == '\\') {
                escape();
                continue;
            }
            if (value == '[') {
                classAtom();
                if (classes.size() >= MAX_NESTING) throw new Refused();
                classes.push(0);
                continue;
            }
            if (!classes.isEmpty()) {
                if (value == ']') {
                    if (classes.peek() < 2) {
                        classes.pop();
                        classes.push(2);
                    } else classes.pop();
                } else if (value == '^'
                        && classes.peek() == 0
                        && position > 0
                        && text.charAt(position - 1) == '[') {
                    classes.pop();
                    classes.push(1);
                } else classAtom();
                continue;
            }
            if (value == '(') group();
            else if (value == ')') {
                if (!groups.isEmpty()) flags = groups.pop();
            } else if (value == '{') repetition();
        }
    }
}
