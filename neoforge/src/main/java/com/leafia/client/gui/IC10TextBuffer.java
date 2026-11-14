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

package com.leafia.client.gui;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

final class IC10TextBuffer {
    private static final class Edit {
        int start;
        String removed;
        String inserted;
        final int before;
        final int anchorBefore;
        int after;

        Edit(int start, String removed, String inserted, int before, int anchorBefore, int after) {
            this.start = start;
            this.removed = removed;
            this.inserted = inserted;
            this.before = before;
            this.anchorBefore = anchorBefore;
            this.after = after;
        }
    }

    private final StringBuilder text;
    private final List<Edit> history = new ArrayList<>();
    private int historyPosition;
    private int caret;
    private int anchor = -1;
    private int desiredColumn;
    private boolean mergeTyping;
    private List<String> lines;
    private int[] lineStarts;
    private int[] lineEnds;
    private int revision;

    IC10TextBuffer(String source) {
        text = new StringBuilder(source);
    }

    String source() {
        return text.toString();
    }

    int caret() {
        return caret;
    }

    int anchor() {
        return anchor;
    }

    int revision() {
        return revision;
    }

    boolean hasSelection() {
        return anchor >= 0 && anchor != caret;
    }

    int selectionStart() {
        return hasSelection() ? Math.min(anchor, caret) : caret;
    }

    int selectionEnd() {
        return hasSelection() ? Math.max(anchor, caret) : caret;
    }

    String selection() {
        return text.substring(selectionStart(), selectionEnd());
    }

    private void indexLines() {
        if (lines != null) return;
        var contents = new ArrayList<String>();
        var starts = new IntArrayList();
        var ends = new IntArrayList();
        int start = 0;
        for (int position = 0; position < text.length(); position++) {
            char character = text.charAt(position);
            if (character != '\r' && character != '\n') continue;
            starts.add(start);
            ends.add(position);
            contents.add(text.substring(start, position));
            if (character == '\r'
                    && position + 1 < text.length()
                    && text.charAt(position + 1) == '\n') position++;
            start = position + 1;
        }
        starts.add(start);
        ends.add(text.length());
        contents.add(text.substring(start));
        lineStarts = starts.toIntArray();
        lineEnds = ends.toIntArray();
        lines = List.copyOf(contents);
    }

    List<String> lines() {
        indexLines();
        return lines;
    }

    private int rowAt(int position) {
        indexLines();
        int index = Arrays.binarySearch(lineStarts, position);
        return index >= 0 ? index : -index - 2;
    }

    int row() {
        return rowAt(caret);
    }

    int column() {
        return caret - lineStart(caret);
    }

    int offset(int row, int column) {
        indexLines();
        row = Math.clamp(row, 0, lines.size() - 1);
        int result = lineStarts[row] + Math.clamp(column, 0, lineEnds[row] - lineStarts[row]);
        return boundary(result, 1);
    }

    void point(int row, int column, boolean selecting) {
        move(offset(row, column), selecting, false);
    }

    void selectAll() {
        anchor = 0;
        caret = text.length();
        desiredColumn = column();
        mergeTyping = false;
    }

    void horizontal(int direction, boolean selecting, boolean word) {
        int next = caret;
        if (!selecting && hasSelection()) next = direction < 0 ? selectionStart() : selectionEnd();
        else if (word) {
            if (direction < 0) {
                while (next > 0 && Character.isWhitespace(text.charAt(next - 1))) next--;
                while (next > 0 && !Character.isWhitespace(text.charAt(next - 1))) next--;
            } else {
                while (next < text.length() && !Character.isWhitespace(text.charAt(next))) next++;
                while (next < text.length() && Character.isWhitespace(text.charAt(next))) next++;
            }
        } else if (direction < 0 && next > 0) next = Character.offsetByCodePoints(text, next, -1);
        else if (direction > 0 && next < text.length())
            next = Character.offsetByCodePoints(text, next, 1);
        move(boundary(next, direction), selecting, false);
    }

    void vertical(int direction, boolean selecting) {
        move(offset(row() + direction, desiredColumn), selecting, true);
    }

    void home(boolean selecting, boolean document) {
        move(document ? 0 : lineStart(caret), selecting, false);
    }

    void end(boolean selecting, boolean document) {
        move(document ? text.length() : lineEnd(caret), selecting, false);
    }

    private int boundary(int position, int direction) {
        if (position > 0 && position < text.length()) {
            char previous = text.charAt(position - 1), next = text.charAt(position);
            if (previous == '\r' && next == '\n'
                    || Character.isHighSurrogate(previous) && Character.isLowSurrogate(next))
                return position + (direction < 0 ? -1 : 1);
        }
        return position;
    }

    private void move(int next, boolean selecting, boolean preserveColumn) {
        if (selecting) {
            if (anchor < 0) anchor = caret;
        } else anchor = -1;
        caret = boundary(Math.clamp(next, 0, text.length()), next < caret ? -1 : 1);
        if (!preserveColumn) desiredColumn = column();
        mergeTyping = false;
    }

    void insert(String value, boolean typing) {
        replace(selectionStart(), selectionEnd(), value, typing);
    }

    void newline() {
        int position = selectionStart();
        int start = lineStart(position);
        int end = start;
        while (end < text.length() && (text.charAt(end) == ' ' || text.charAt(end) == '\t')) end++;
        int row = rowAt(position);
        String delimiter =
                row + 1 < lineStarts.length
                        ? text.substring(lineEnds[row], lineStarts[row + 1])
                        : row > 0 ? text.substring(lineEnds[row - 1], lineStarts[row]) : "\n";
        insert(delimiter + text.substring(start, end), false);
    }

    void tab(boolean reverse) {
        if (!hasSelection() && !reverse) {
            insert("  ", true);
            return;
        }
        int start = lineStart(selectionStart());
        int end = selectionEnd();
        String selected = text.substring(start, end);
        var replacement = new StringBuilder();
        int begin = 0;
        for (int position = 0; position <= selected.length(); position++) {
            if (position == selected.length() && begin == position && position > 0) break;
            if (position < selected.length()
                    && selected.charAt(position) != '\r'
                    && selected.charAt(position) != '\n') continue;
            int content = begin;
            if (reverse) {
                if (content < position && selected.charAt(content) == '\t') content++;
                else
                    while (content - begin < 2
                            && content < position
                            && selected.charAt(content) == ' ') content++;
            } else replacement.append("  ");
            replacement.append(selected, content, position);
            if (position == selected.length()) break;
            int next = position + 1;
            if (selected.charAt(position) == '\r'
                    && next < selected.length()
                    && selected.charAt(next) == '\n') next++;
            replacement.append(selected, position, next);
            begin = next;
            position = next - 1;
        }
        replace(start, end, replacement.toString(), false);
        anchor = boundary(Math.min(start, text.length()), -1);
    }

    void backspace(boolean word) {
        if (hasSelection()) {
            insert("", false);
            return;
        }
        if (caret == 0) return;
        int start = caret;
        if (word) {
            while (start > 0 && Character.isWhitespace(text.charAt(start - 1))) start--;
            while (start > 0 && !Character.isWhitespace(text.charAt(start - 1))) start--;
        } else start = Character.offsetByCodePoints(text, caret, -1);
        replace(boundary(start, -1), caret, "", true);
    }

    void delete(boolean word) {
        if (hasSelection()) {
            insert("", false);
            return;
        }
        if (caret == text.length()) return;
        int end = caret;
        if (word) {
            while (end < text.length() && Character.isWhitespace(text.charAt(end))) end++;
            while (end < text.length() && !Character.isWhitespace(text.charAt(end))) end++;
        } else end = Character.offsetByCodePoints(text, caret, 1);
        replace(caret, boundary(end, 1), "", false);
    }

    private void replace(int start, int end, String inserted, boolean typing) {
        String removed = text.substring(start, end);
        if (removed.equals(inserted)) return;
        if (historyPosition < history.size())
            history.subList(historyPosition, history.size()).clear();
        Edit edit = new Edit(start, removed, inserted, caret, anchor, start + inserted.length());
        if (typing && mergeTyping && !history.isEmpty() && !hasSelection()) {
            Edit previous = history.getLast();
            if (previous.after == caret
                    && previous.removed.isEmpty()
                    && removed.isEmpty()
                    && previous.start + previous.inserted.length() == start) {
                previous.inserted += inserted;
                previous.after = edit.after;
                edit = null;
            } else if (previous.after == caret
                    && previous.inserted.isEmpty()
                    && inserted.isEmpty()
                    && end == previous.start) {
                previous.removed = removed + previous.removed;
                previous.start = start;
                previous.after = start;
                edit = null;
            }
        }
        if (edit != null) history.add(edit);
        text.replace(start, end, inserted);
        lines = null;
        caret = boundary(start + inserted.length(), inserted.isEmpty() ? -1 : 1);
        history.getLast().after = caret;
        anchor = -1;
        desiredColumn = column();
        revision++;
        historyPosition = history.size();
        mergeTyping =
                typing
                        && inserted.indexOf('\n') < 0
                        && removed.indexOf('\n') < 0
                        && inserted.indexOf('\r') < 0
                        && removed.indexOf('\r') < 0;
    }

    void undo(boolean redo) {
        if (redo && historyPosition == history.size() || !redo && historyPosition == 0) return;
        Edit edit = history.get(redo ? historyPosition++ : --historyPosition);
        text.replace(
                edit.start,
                edit.start + (redo ? edit.removed.length() : edit.inserted.length()),
                redo ? edit.inserted : edit.removed);
        lines = null;
        caret = redo ? edit.after : edit.before;
        anchor = redo ? -1 : edit.anchorBefore;
        desiredColumn = column();
        revision++;
        mergeTyping = false;
    }

    private int lineStart(int position) {
        int row = rowAt(position);
        return lineStarts[row];
    }

    private int lineEnd(int position) {
        int row = rowAt(position);
        return lineEnds[row];
    }
}
