#!/usr/bin/env python3
"""Convert the osu! navigation SVGs (tools/osu-icons/*.svg) into Android
VectorDrawables.

Two variants per icon:
  ic_osu_<name>.xml      full icon (hexagon frame + glyph) — screen titles
  ic_osu_nav_<name>.xml  glyph only (frame dropped, cropped + centred) — bottom nav

The source icons are single-colour white, so every <path> is emitted with
fillColor #FFFFFFFF and tinted in Compose. Clip paths/defs are dropped: they
only crop the hexagon border and are not needed at icon size.
"""

import glob
import os
import re

SRC = "tools/osu-icons"
DST = "app/src/main/res/drawable"

HEX_FRAME_SPAN = 85.0

HEADER = """<?xml version="1.0" encoding="utf-8"?>
<!-- Generated from tools/osu-icons/{name}.svg by tools/svg_to_vector.py. -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="{vw}"
    android:viewportHeight="{vh}">
"""


def numbers(path_data: str):
    return [float(n) for n in re.findall(r"-?\d+\.?\d*(?:e-?\d+)?", path_data)]


def span(path_data: str) -> float:
    """Rough width of a path (all numeric tokens) — enough to spot the frame."""
    nums = numbers(path_data)
    return (max(nums) - min(nums)) if nums else 0.0


def fmt(value: float) -> str:
    return ("%.4f" % value).rstrip("0").rstrip(".")


def convert(svg_path: str, glyph_only: bool) -> str:
    with open(svg_path, encoding="utf-8") as f:
        txt = f.read()

    view_box = re.search(r'viewBox="([^"]+)"', txt).group(1).split()
    vw, vh = float(view_box[2]), float(view_box[3])

    body = re.sub(r"<defs>.*?</defs>", "", txt, flags=re.S)

    paths = []
    for attrs in re.findall(r"<path\b([^>]*)>", body):
        d = re.search(r'\bd="([^"]+)"', attrs)
        if d:
            paths.append((d.group(1), 'fill-rule="evenodd"' in attrs))

    if glyph_only:
        paths = [p for p in paths if span(p[0]) < HEX_FRAME_SPAN]

    # Crop the viewport to a square around the icon centre (50,50) so the glyph
    # fills the nav box instead of floating small inside the hexagon frame.
    origin_x, origin_y, crop = 0.0, 0.0, (vw, vh)
    if glyph_only and paths:
        extent = max(abs(n - 50.0) for p in paths for n in numbers(p[0])) + 2.0
        origin_x = origin_y = 50.0 - extent
        crop = (extent * 2.0, extent * 2.0)

    body_paths = []
    for path_data, even_odd in paths:
        fill_type = '\n        android:fillType="evenOdd"' if even_odd else ""
        body_paths.append(
            '    <path\n'
            '        android:fillColor="#FFFFFFFF"{fill_type}\n'
            '        android:pathData="{d}" />'.format(fill_type=fill_type, d=path_data)
        )

    # Android vectors have no viewport origin, so <group> translates the crop.
    if origin_x or origin_y:
        body_paths = [
            '    <group\n'
            '        android:translateX="{}"\n'
            '        android:translateY="{}">'.format(fmt(-origin_x), fmt(-origin_y)),
        ] + ["    " + line for line in body_paths] + ["    </group>"]

    name = os.path.splitext(os.path.basename(svg_path))[0]
    header = HEADER.format(name=name, vw=fmt(crop[0]), vh=fmt(crop[1]))
    return header + "\n" + "\n".join(body_paths) + "\n</vector>\n"


def main() -> None:
    for svg in sorted(glob.glob(os.path.join(SRC, "*.svg"))):
        name = os.path.splitext(os.path.basename(svg))[0]
        for suffix, glyph_only in (("", False), ("nav_", True)):
            target = os.path.join(DST, f"ic_osu_{suffix}{name}.xml")
            with open(target, "w", encoding="utf-8") as f:
                f.write(convert(svg, glyph_only))
        print(f"{svg} -> ic_osu_{name}.xml + ic_osu_nav_{name}.xml")


if __name__ == "__main__":
    main()
