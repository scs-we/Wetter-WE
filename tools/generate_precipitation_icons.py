#!/usr/bin/env python3
"""Generate the six precipitation-intensity resources used by Wetter-WE 2.0.

The cloud artwork comes from the established Wetter-WE icon family. Only the
precipitation area is rebuilt, making 1, 2, and 3 horizontal rows explicit.
"""
from pathlib import Path
from PIL import Image, ImageDraw, ImageFilter

ROOT = Path(__file__).resolve().parents[1]
DRAWABLES = ROOT / "app/src/main/res/drawable-nodpi"


def cloud_only(name: str) -> Image.Image:
    image = Image.open(DRAWABLES / name).convert("RGBA")
    pixels = image.load()
    # Existing symbols place precipitation below the cloud. Keep the cloud and
    # its shadow untouched; remove only the old rain/snow marks.
    for y in range(174, image.height):
        for x in range(image.width):
            pixels[x, y] = (0, 0, 0, 0)
    return image


def rain_drop_layer(centres):
    glow = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    gd = ImageDraw.Draw(glow)
    for x, y in centres:
        gd.line((x + 4, y - 8, x - 4, y + 9), fill=(53, 211, 255, 150), width=9)
    glow = glow.filter(ImageFilter.GaussianBlur(4))

    marks = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    md = ImageDraw.Draw(marks)
    for x, y in centres:
        md.polygon([(x + 3, y - 10), (x + 8, y - 10), (x - 1, y + 11), (x - 7, y + 11)],
                   fill=(75, 210, 255, 255))
        md.line((x + 5, y - 8, x - 2, y + 8), fill=(166, 239, 255, 255), width=2)
    glow.alpha_composite(marks)
    return glow


def snowflake(draw: ImageDraw.ImageDraw, x: int, y: int, radius: int, color, width: int):
    import math
    for angle in (0, 60, 120):
        a = math.radians(angle)
        dx, dy = math.cos(a) * radius, math.sin(a) * radius
        draw.line((x - dx, y - dy, x + dx, y + dy), fill=color, width=width)
        # Small branches make each row readable even after widget scaling.
        for sign in (-1, 1):
            ex, ey = x + sign * dx, y + sign * dy
            for branch in (-32, 32):
                b = math.radians(angle + (180 if sign < 0 else 0) + branch)
                draw.line((ex, ey, ex - math.cos(b) * radius * 0.42,
                           ey - math.sin(b) * radius * 0.42), fill=color, width=max(1, width - 1))


def snow_layer(centres):
    glow = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    gd = ImageDraw.Draw(glow)
    for x, y in centres:
        snowflake(gd, x, y, 9, (186, 231, 255, 150), 5)
    glow = glow.filter(ImageFilter.GaussianBlur(4))

    marks = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    md = ImageDraw.Draw(marks)
    for x, y in centres:
        snowflake(md, x, y, 9, (242, 250, 255, 255), 3)
        md.ellipse((x - 2, y - 2, x + 2, y + 2), fill=(255, 255, 255, 255))
    glow.alpha_composite(marks)
    return glow


def positions(rows: int, kind: str):
    if rows == 1:
        ys = [201]
    elif rows == 2:
        ys = [190, 224]
    else:
        ys = [184, 215, 244]
    base_x = [68, 108, 148, 188]
    result = []
    for row, y in enumerate(ys):
        shift = 15 if row % 2 else 0
        for x in base_x:
            xx = x + shift
            if xx <= 204:
                result.append((xx, y))
    return result


def create_family(kind: str, source: str):
    names = {1: "light", 2: "moderate", 3: "heavy"}
    for rows, label in names.items():
        image = cloud_only(source)
        layer = rain_drop_layer(positions(rows, kind)) if kind == "rain" else snow_layer(positions(rows, kind))
        image.alpha_composite(layer)
        image.save(DRAWABLES / f"weather_{kind}_{label}.png", optimize=True)


if __name__ == "__main__":
    create_family("rain", "weather_rain.png")
    create_family("snow", "weather_snow.png")
    print("Generated six Wetter-WE precipitation intensity icons.")
