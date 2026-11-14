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

package com.leafia.blockentity.machine.elevator;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.OptionalDouble;
import java.util.OptionalInt;

public final class ElevatorController {
    public enum Chip {
        S6,
        SKYLIFT
    }

    public enum Cue {
        S6_BEEP,
        S6_BELL,
        ELECTRONIC_PING,
        SKYLIFT_ARRIVE
    }

    public interface World {
        OptionalInt floorAt(double y);

        OptionalDouble destinationHeight(int floor);

        void sound(Cue cue, float volume, float pitch);

        void music(int direction);

        void requestsChanged();
    }

    public final HashSet<Integer> requests = new HashSet<>();
    public final ArrayList<ElevatorButton> buttons = new ArrayList<>();
    public Chip chip;
    public int floor = 1, parkFloor = 1, arrow = 1, timeSinceStart;
    public boolean down, doorOpen, braking;
    public OptionalDouble targetHeight = OptionalDouble.empty();
    public float innerDoor, outerDoor, innerLevel, outerLevel;
    public double verticalMotion;
    public int bellTimer, doorOpenTimer, pingpongTimer, cooldown, closeTimer, moveCooldown;
    public boolean closing, dinged, shouldOpen, routeStopped;

    public ElevatorController(Chip chip) {
        this.chip = chip;
    }

    public int brakeDistance() {
        return chip == Chip.S6 ? 2 : 8;
    }

    public void press(ElevatorButton.Kind kind, int requestedFloor, double y, World world) {
        switch (kind) {
            case FLOOR -> {
                if (requests.contains(requestedFloor)) return;
                var height = world.destinationHeight(requestedFloor);
                if (height.isEmpty()) return;
                routeStopped = false;
                if (Math.abs(height.getAsDouble() - y) < .01) {
                    floor = parkFloor = requestedFloor;
                    if (chip == Chip.SKYLIFT) shouldOpen = true;
                    return;
                }
                requests.add(requestedFloor);
                if (chip == Chip.S6) world.sound(Cue.S6_BEEP, .35F, 1);
                world.requestsChanged();
            }
            case CLOSE -> {
                if (doorOpen && (chip == Chip.SKYLIFT || !requests.isEmpty())) {
                    closeTimer = chip == Chip.S6 ? 60 : 100;
                    if (chip == Chip.S6) cooldown = 0;
                    else shouldOpen = false;
                }
            }
            case OPEN -> {
                if (!closing) return;
                closing = false;
                closeTimer = 0;
                if (chip == Chip.S6) cooldown = 20;
                else shouldOpen = true;
            }
            case BELL -> {
                if (chip == Chip.S6 && bellTimer <= 0) {
                    bellTimer = 65;
                    world.sound(Cue.S6_BELL, 5, 1);
                }
            }
            case FIRE -> {}
        }
    }

    public void passiveTick() {
        if (bellTimer > 0) bellTimer--;
    }

    public void tick(double y, World world) {
        var detected = world.floorAt(y + .5);
        boolean active = targetHeight.isPresent() && requests.contains(parkFloor),
                changed = false,
                lost = false;
        if (active) {
            var current = world.destinationHeight(parkFloor);
            lost = current.isEmpty() || current.getAsDouble() != targetHeight.getAsDouble();
        }
        for (var iterator = requests.iterator(); iterator.hasNext(); )
            if (world.destinationHeight(iterator.next()).isEmpty()) {
                iterator.remove();
                changed = true;
            }
        if (lost) {
            changed |= requests.remove(parkFloor);
            targetHeight = OptionalDouble.empty();
            parkFloor = floor;
            braking = false;
            timeSinceStart = 0;
            verticalMotion = 0;
            routeStopped = true;
            shouldOpen = false;
            if (changed) world.requestsChanged();
            world.music(2);
            return;
        }
        if (changed) world.requestsChanged();
        var next =
                active
                        ? OptionalInt.of(parkFloor)
                        : ElevatorRouting.next(requests, y, down, braking, world);
        if (!active
                && next.isEmpty()
                && ElevatorRouting.reverseRequested(requests, y, down, braking, world)) {
            next = ElevatorRouting.next(requests, y, !down, braking, world);
            if (!doorOpen) down = !down;
        }
        if (!active && next.isPresent() && !doorOpen) {
            parkFloor = next.getAsInt();
            targetHeight = world.destinationHeight(parkFloor);
            down = targetHeight.orElseThrow() < y;
            routeStopped = false;
        }
        if (targetHeight.isPresent()
                && Math.min(1, Math.abs(targetHeight.getAsDouble() - y) / brakeDistance()) < 1)
            braking = true;
        double ratio =
                ElevatorMotion.ratio(
                        y,
                        targetHeight,
                        next,
                        floor,
                        timeSinceStart,
                        chip == Chip.S6 ? 1.5 : 3,
                        brakeDistance());
        verticalMotion = doorOpen ? 0 : ratio * (chip == Chip.S6 ? .08 : 1);

        if (chip == Chip.S6) {
            if (cooldown > 0) cooldown--;
            if (next.isPresent() && !doorOpen) {
                if (moveCooldown > 0) {
                    moveCooldown--;
                    if (moveCooldown <= 0 && detected.isPresent())
                        world.music(
                                world.destinationHeight(next.getAsInt()).orElseThrow() < y ? 1 : 0);
                } else timeSinceStart++;
            }
            if (next.isPresent() && doorOpen && !closing && cooldown <= 0) {
                if (closeTimer < 60) closeTimer++;
                else {
                    closing = true;
                    closeTimer = 0;
                }
            }
            if (detected.isPresent()
                    && detected.getAsInt() == parkFloor
                    && !closing
                    && !routeStopped) {
                world.music(2);
                if (ratio == 0) {
                    openS6(y, world);
                    timeSinceStart = 0;
                }
            }
            if (doorOpen && closing) closeS6();
        } else {
            if (!doorOpen && !requests.isEmpty()) {
                if (timeSinceStart == 0) {
                    arrow = down ? -1 : 1;
                    shouldOpen = true;
                }
                timeSinceStart++;
            }
            if (next.isPresent() && detected.isPresent() && !shouldOpen)
                world.music(world.destinationHeight(next.getAsInt()).orElseThrow() < y ? 1 : 0);
            else if (next.isEmpty()) world.music(2);
            if (doorOpen && !closing) {
                if (closeTimer < 100) closeTimer++;
                else {
                    closing = true;
                    closeTimer = 0;
                }
            }
            if (detected.isPresent()
                    && detected.getAsInt() == parkFloor
                    && ratio == 0
                    && !closing
                    && shouldOpen
                    && !routeStopped) openSkylift(world);
            if (doorOpen && closing) closeSkylift();
        }
        if (detected.isPresent() && detected.getAsInt() != floor) {
            floor = detected.getAsInt();
            world.sound(
                    chip == Chip.S6 ? Cue.S6_BEEP : Cue.ELECTRONIC_PING,
                    .35F,
                    chip == Chip.S6 ? 1 : 2);
        }
    }

    private void arrived(World world) {
        doorOpen = true;
        if (requests.remove(parkFloor)) world.requestsChanged();
    }

    private void openS6(double y, World world) {
        if (!doorOpen && ElevatorRouting.end(buttons, y, down, world)) down = !down;
        arrived(world);
        if (doorOpenTimer < 10) {
            doorOpenTimer++;
            return;
        }
        arrow = down ? -1 : 1;
        if (innerLevel < 1) innerLevel = Math.min(1, innerLevel + 1 / 20F);
        innerDoor = ElevatorMotion.openingS6(innerLevel);
        if (outerLevel < 1) {
            outerLevel = Math.min(1, outerLevel + 1 / 20F);
            cooldown = 60;
        }
        outerDoor = ElevatorMotion.openingS6(outerLevel);
        if (pingpongTimer < 6) {
            if (pingpongTimer == 0) world.sound(Cue.ELECTRONIC_PING, .35F, 1.7F);
            pingpongTimer++;
            if (down && pingpongTimer == 6) world.sound(Cue.ELECTRONIC_PING, .35F, 1.45F);
        }
    }

    private void closeS6() {
        if (outerLevel > 0) {
            outerLevel = Math.max(0, outerLevel - 1 / 20F);
            outerDoor = ElevatorMotion.symmetricDoor(outerLevel);
        } else if (innerLevel > 0) {
            innerLevel = Math.max(0, innerLevel - 1 / 20F);
            innerDoor = ElevatorMotion.symmetricDoor(innerLevel);
        } else {
            moveCooldown = 10;
            timeSinceStart = 0;
            braking = false;
            doorOpen = false;
            arrow = 0;
            closing = false;
            doorOpenTimer = 0;
            pingpongTimer = 0;
            targetHeight = OptionalDouble.empty();
        }
    }

    private void openSkylift(World world) {
        arrived(world);
        if (doorOpenTimer < 20) {
            doorOpenTimer++;
            return;
        }
        if (innerLevel < 1 || outerLevel < 1) {
            innerLevel = Math.min(1, innerLevel + 1 / 20F);
            outerLevel = Math.min(1, outerLevel + 1 / 20F);
        } else shouldOpen = false;
        innerDoor = ElevatorMotion.symmetricDoor(innerLevel);
        outerDoor = ElevatorMotion.symmetricDoor(outerLevel);
        if (!dinged) {
            world.sound(Cue.SKYLIFT_ARRIVE, .35F, 1);
            dinged = true;
        }
    }

    private void closeSkylift() {
        if (innerLevel > 0 || outerLevel > 0) {
            innerLevel = Math.max(0, innerLevel - 1 / 20F);
            outerLevel = Math.max(0, outerLevel - 1 / 20F);
            innerDoor = ElevatorMotion.symmetricDoor(innerLevel);
            outerDoor = ElevatorMotion.symmetricDoor(outerLevel);
        } else {
            timeSinceStart = 0;
            braking = false;
            doorOpen = false;
            closing = false;
            doorOpenTimer = 0;
            dinged = false;
            targetHeight = OptionalDouble.empty();
        }
    }
}
