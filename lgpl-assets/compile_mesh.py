# SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
# SPDX-License-Identifier: LGPL-3.0-only
"""Compile Wavefront OBJ models into the .hbm_mesh files the addon loads.

    python compile_mesh.py [--colored] PATH...

Each PATH is an .obj file or a directory searched for them; every model is written beside its source as
<name>.hbm_mesh. --colored keeps per-vertex colours (`v x y z r g b [a]`); no LGPL model uses them.
Python 3.9+, standard library only.
"""

import argparse
import math
import re
import struct
import sys
from fractions import Fraction
from pathlib import Path

MAGIC = 0x48424D4F
VERSION = 1
COLORED_VERSION = 2
STRIDE = 8
MAX_FLOAT = struct.unpack(">f", b"\x7f\x7f\xff\xff")[0]


# ---------------------------------------------------------------- IEEE single precision, as Java's float


def bits(value):
    return struct.unpack(">I", struct.pack(">f", value))[0]


def from_bits(raw):
    return struct.unpack(">f", struct.pack(">I", raw))[0]


def negative(value):
    return bits(value) >> 31 == 1


def nearest(exact, sign_if_zero=False):
    """`exact` rounded to the nearest float, ties to even; `sign_if_zero` is the sign of a zero result."""
    if exact == 0:
        return -0.0 if sign_if_zero else 0.0
    try:
        approximate = struct.unpack(">f", struct.pack(">f", float(exact)))[0]
    except OverflowError:
        return math.copysign(math.inf, exact)
    raw = bits(approximate)
    candidates = [approximate]
    for step in (-1, 1):
        neighbour = raw + step
        if 0 <= neighbour <= 0xFFFFFFFF:
            value = from_bits(neighbour)
            if math.isfinite(value):
                candidates.append(value)
    best = min(candidates, key=lambda value: (abs(Fraction(value) - exact), bits(value) & 1))
    if best == 0:
        return -0.0 if exact < 0 else 0.0
    return best


def parse(text):
    return nearest(Fraction(text), text.startswith("-"))


def sub(a, b):
    exact = Fraction(a) - Fraction(b)
    return nearest(exact, exact == 0 and negative(a) and not negative(b))


def add(a, b):
    exact = Fraction(a) + Fraction(b)
    return nearest(exact, exact == 0 and negative(a) and negative(b))


def mul(a, b):
    return nearest(Fraction(a) * Fraction(b), negative(a) != negative(b))


def div(a, b):
    return nearest(Fraction(a) / Fraction(b), negative(a) != negative(b))


def to_float(double):
    return struct.unpack(">f", struct.pack(">f", double))[0]


def minimum(a, b):
    return a if a < b or a == b and negative(a) else b


def maximum(a, b):
    return a if a > b or a == b and not negative(a) else b


LENGTH_FLOOR = parse("0.000001")


# ---------------------------------------------------------------- OBJ


class ObjError(Exception):
    pass


class Line:
    def __init__(self, text, number):
        self.text, self.number = text, number
        self.at, self.end = 0, len(text)
        while self.at < self.end and text[self.at] <= " ":
            self.at += 1
        while self.end > self.at and text[self.end - 1] <= " ":
            self.end -= 1

    def fail(self):
        return ObjError(f"line {self.number}: {self.text.strip()!r}")

    def has_next(self):
        return self.at < self.end

    @staticmethod
    def space(char):
        return char == " " or "\t" <= char <= "\r"

    def command(self, name):
        nxt = self.at + len(name)
        if nxt >= self.end or not self.text.startswith(name, self.at) or not self.space(self.text[nxt]):
            return False
        self.at = nxt
        self.skip()
        return True

    def consume(self, char):
        if self.at < self.end and self.text[self.at] == char:
            self.at += 1
            return True
        return False

    def digits(self):
        start = self.at
        while self.at < self.end and "0" <= self.text[self.at] <= "9":
            self.at += 1
        if self.at == start:
            raise self.fail()

    def skip(self):
        while self.at < self.end and self.space(self.text[self.at]):
            self.at += 1

    def end_token(self):
        if self.at < self.end and not self.space(self.text[self.at]):
            raise self.fail()
        self.skip()

    def float(self):
        start = self.at
        self.consume("-")
        self.digits()
        if self.consume("."):
            self.digits()
        stop = self.at
        self.end_token()
        return parse(self.text[start:stop])

    def index(self):
        start = self.at
        self.digits()
        return int(self.text[start:self.at]) - 1

    def name(self):
        start = self.at
        while self.at < self.end and re.match(r"[A-Za-z0-9_.]", self.text[self.at]):
            self.at += 1
        if self.at == start:
            raise self.fail()
        stop = self.at
        self.end_token()
        if self.has_next():
            raise self.fail()
        return self.text[start:stop]

    def extra(self, maximum_count):
        count = 0
        while self.has_next():
            if count == maximum_count:
                raise self.fail()
            self.float()
            count += 1

    def colour(self):
        if not self.has_next():
            return -1
        red = self.float()
        if not self.has_next():
            return -1
        green = self.float()
        if not self.has_next():
            return -1
        blue = self.float()
        alpha = self.float() if self.has_next() else 1.0
        if self.has_next():
            raise self.fail()

        def channel(value):
            scaled = mul(value, 255.0)
            whole = 0 if math.isnan(scaled) else max(-2 ** 31, min(2 ** 31 - 1, int(scaled)))
            return whole & 255

        packed = channel(alpha) << 24 | channel(red) << 16 | channel(green) << 8 | channel(blue)
        return packed - 2 ** 32 if packed >= 2 ** 31 else packed


def face_normal(quad):
    p0, p1, p2 = quad[0], quad[1], quad[2]
    ax, ay, az = sub(p1[0], p0[0]), sub(p1[1], p0[1]), sub(p1[2], p0[2])
    bx, by, bz = sub(p2[0], p0[0]), sub(p2[1], p0[1]), sub(p2[2], p0[2])
    nx = sub(mul(ay, bz), mul(az, by))
    ny = sub(mul(az, bx), mul(ax, bz))
    nz = sub(mul(ax, by), mul(ay, bx))
    length = to_float(math.sqrt(add(add(mul(nx, nx), mul(ny, ny)), mul(nz, nz))))
    if length < LENGTH_FLOOR:
        length = 1.0
    return div(nx, length), div(ny, length), div(nz, length)


class Group:
    def __init__(self, name):
        self.name = name
        self.faces = []  # [(corners as 8-float tuples x4, face normal, colours x4)]
        self.colored = False


def lines(data):
    parts = re.split(r"\r\n|\r|\n", data.decode("utf-8", errors="replace"))
    if parts[-1] == "":
        parts.pop()
    return parts


def read_obj(path):
    positions, uvs, normals, colours = [], [], [], []
    groups, current = [], None
    for number, raw in enumerate(lines(path.read_bytes()), 1):
        line = Line(raw, number)
        if not line.has_next() or raw[line.at] == "#":
            continue
        if line.command("v"):
            positions.append((line.float(), line.float(), line.float()))
            colours.append(line.colour())
        elif line.command("vn"):
            normals.append((line.float(), line.float(), line.float()))
            line.extra(1)
        elif line.command("vt"):
            u = line.float()
            uvs.append((u, sub(1.0, line.float())))
            line.extra(1)
        elif line.command("f"):
            if current is None:
                current = Group("Default")
            read_face(line, current, positions, uvs, normals, colours)
        elif line.command("g") or line.command("o"):
            name = line.name()
            if current is not None:
                groups.append(current)
            current = Group(name)
    if current is not None:
        groups.append(current)
    return groups


def read_face(line, group, positions, uvs, normals, colours):
    corners, normal_index, tints, layout = [], [], [], None
    try:
        while line.has_next():
            if len(corners) == 4:
                raise line.fail()
            position, uv, normal, current = line.index(), -1, -1, 0
            if line.consume("/"):
                if line.consume("/"):
                    normal, current = line.index(), 2
                else:
                    uv, current = line.index(), 1
                    if line.consume("/"):
                        normal, current = line.index(), 3
            line.end_token()
            if layout is None:
                layout = current
            elif layout != current:
                raise line.fail()
            tint = colours[position]
            tints.append(tint)
            group.colored |= tint != -1
            u, v = uvs[uv] if layout & 1 else (0.0, 0.0)
            corners.append(list(positions[position]) + [u, v])
            normal_index.append(normal)
        if len(corners) < 3:
            raise line.fail()
        if len(corners) == 3:
            corners.append(list(corners[2]))
            normal_index.append(normal_index[2])
            tints.append(tints[2])
        facing = face_normal(corners)
        quad = tuple(tuple(corner + list(normals[n] if n >= 0 else facing)) for corner, n in
                     zip(corners, normal_index))
    except IndexError:
        raise line.fail() from None
    group.faces.append((quad, facing, tints))


# ---------------------------------------------------------------- .hbm_mesh


class Table:
    def __init__(self, width):
        self.width, self.entries = width, {}

    def key(self, values):
        return tuple(bits(value) for value in values[:self.width])

    def add(self, values):
        self.entries.setdefault(self.key(values), len(self.entries))

    def write(self, out):
        out += struct.pack(">i", len(self.entries))
        for key in self.entries:
            out += struct.pack(f">{self.width}I", *key)

    def index(self, out, values, previous):
        index = self.entries[self.key(values)]
        difference = index - previous
        delta = ((difference << 1) ^ (difference >> 31)) & 0xFFFFFFFF
        while delta & ~0x7F:
            out.append(delta & 0x7F | 0x80)
            delta >>= 7
        out.append(delta)
        return index


def compile_mesh(groups, keep_colours):
    colored = keep_colours and any(group.colored for group in groups)
    positions, uvs, normals = Table(3), Table(2), Table(3)
    for group in groups:
        for quad, _, _ in group.faces:
            for corner in quad:
                positions.add(corner[0:3])
                uvs.add(corner[3:5])
                normals.add(corner[5:8])
        for _, facing, _ in group.faces:
            normals.add(facing)
    out = bytearray(struct.pack(">ii", MAGIC, COLORED_VERSION if colored else VERSION))
    positions.write(out)
    uvs.write(out)
    normals.write(out)
    out += struct.pack(">i", len(groups))
    for group in groups:
        name = group.name.encode("utf-8")
        out += struct.pack(">i", len(name)) + name
        bounds = [MAX_FLOAT] * 3 + [-MAX_FLOAT] * 3
        for quad, _, _ in group.faces:
            for corner in quad:
                for axis in range(3):
                    bounds[axis] = minimum(bounds[axis], corner[axis])
                    bounds[axis + 3] = maximum(bounds[axis + 3], corner[axis])
        out += struct.pack(">6I", *(bits(value) for value in bounds))
        out += struct.pack(">i", len(group.faces))
        with_colours = colored and group.colored
        if colored:
            out.append(1 if with_colours else 0)
        position = uv = normal = facing_index = 0
        for quad, facing, tints in group.faces:
            corners = 3 if all(bits(a) == bits(b) for a, b in zip(quad[2], quad[3])) else 4
            out.append(corners)
            facing_index = normals.index(out, facing, facing_index)
            for c in range(corners):
                position = positions.index(out, quad[c][0:3], position)
                uv = uvs.index(out, quad[c][3:5], uv)
                normal = normals.index(out, quad[c][5:8], normal)
                if with_colours:
                    out += struct.pack(">i", tints[c])
    return bytes(out)


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--colored", action="store_true", help="keep per-vertex colours (version 2)")
    parser.add_argument("paths", nargs="+", type=Path)
    args = parser.parse_args()
    models = []
    for path in args.paths:
        models += sorted(path.rglob("*.obj")) if path.is_dir() else [path]
    failed = False
    for model in models:
        try:
            data = compile_mesh(read_obj(model), args.colored)
        except (ObjError, OSError) as error:
            print(f"{model}: {error}", file=sys.stderr)
            failed = True
            continue
        model.with_suffix(".hbm_mesh").write_bytes(data)
        print(f"{model.with_suffix('.hbm_mesh')}: {len(data)} bytes")
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main())
