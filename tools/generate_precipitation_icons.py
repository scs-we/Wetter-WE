#!/usr/bin/env python3
"""Generate the six approved precipitation-intensity icons reproducibly."""
from __future__ import annotations

from pathlib import Path
from PIL import Image, ImageDraw, ImageFilter

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "app/src/main/res/drawable-nodpi"
SIZE = 256
SCALE = 4


def gradient_cloud(light: bool) -> Image.Image:
    size = SIZE * SCALE
    mask = Image.new("L", (size, size), 0)
    draw = ImageDraw.Draw(mask)
    # A broad cloud that stays recognisable when reduced to 24–32 px.
    parts = [
        (43, 74, 123, 139),
        (84, 45, 168, 139),
        (135, 63, 216, 139),
        (34, 94, 225, 145),
    ]
    for box in parts:
        draw.ellipse(tuple(v * SCALE for v in box), fill=255)
    draw.rounded_rectangle((34*SCALE, 94*SCALE, 225*SCALE, 145*SCALE), radius=24*SCALE, fill=255)

    shadow = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    shadow_mask = mask.filter(ImageFilter.GaussianBlur(4*SCALE))
    shadow.putalpha(shadow_mask.point(lambda a: int(a * 0.50)))
    shadow_colour = (12, 30, 55, 150) if not light else (54, 103, 137, 120)
    tint = Image.new("RGBA", (size, size), shadow_colour)
    tint.putalpha(shadow.getchannel("A"))
    shifted = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    shifted.alpha_composite(tint, (0, 5*SCALE))

    top = (108, 126, 151) if not light else (255, 255, 255)
    bottom = (47, 61, 82) if not light else (207, 232, 247)
    grad = Image.new("RGBA", (size, size))
    gp = grad.load()
    for y in range(size):
        t = min(1.0, max(0.0, (y/SCALE - 45) / 105.0))
        c = tuple(round(top[i]*(1-t) + bottom[i]*t) for i in range(3)) + (255,)
        for x in range(size):
            gp[x, y] = c
    grad.putalpha(mask)
    shifted.alpha_composite(grad)

    # Strong upper highlight; the dark rain cloud still remains clearly dark.
    high = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    hd = ImageDraw.Draw(high)
    hd.arc((58*SCALE, 63*SCALE, 190*SCALE, 139*SCALE), 195, 330,
           fill=((214, 228, 244, 155) if not light else (255, 255, 255, 220)), width=3*SCALE)
    shifted.alpha_composite(high)
    return shifted


def draw_drop(draw: ImageDraw.ImageDraw, cx: int, cy: int) -> None:
    cx *= SCALE; cy *= SCALE
    # Large cobalt-blue teardrop with cyan highlight and navy outline.
    pts = [(cx, cy-10*SCALE), (cx-8*SCALE, cy+3*SCALE), (cx-7*SCALE, cy+9*SCALE),
           (cx, cy+13*SCALE), (cx+7*SCALE, cy+9*SCALE), (cx+8*SCALE, cy+3*SCALE)]
    draw.polygon(pts, fill=(10, 83, 226, 255), outline=(0, 38, 130, 255), width=2*SCALE)
    draw.ellipse((cx-4*SCALE, cy+1*SCALE, cx+5*SCALE, cy+10*SCALE), fill=(20, 111, 240, 255))
    draw.ellipse((cx-3*SCALE, cy-1*SCALE, cx, cy+3*SCALE), fill=(117, 220, 255, 235))


def draw_flake(draw: ImageDraw.ImageDraw, cx: int, cy: int) -> None:
    cx *= SCALE; cy *= SCALE; r = 10*SCALE
    # Blue halo keeps white flakes visible on the widget's blue background.
    for colour, width in [((66, 155, 211, 235), 5*SCALE), ((255, 255, 255, 255), 2*SCALE)]:
        draw.line((cx-r, cy, cx+r, cy), fill=colour, width=width)
        draw.line((cx-r//2, cy-int(r*0.87), cx+r//2, cy+int(r*0.87)), fill=colour, width=width)
        draw.line((cx-r//2, cy+int(r*0.87), cx+r//2, cy-int(r*0.87)), fill=colour, width=width)
    draw.ellipse((cx-2*SCALE, cy-2*SCALE, cx+2*SCALE, cy+2*SCALE), fill=(255, 255, 255, 255))


def icon(kind: str, rows: int) -> Image.Image:
    image = gradient_cloud(light=kind == "snow")
    draw = ImageDraw.Draw(image)
    row_y = {1: [174], 2: [158, 196], 3: [151, 184, 217]}[rows]
    base_x = [66, 108, 150, 192]
    for row, y in enumerate(row_y):
        xs = [x + (8 if row % 2 else 0) for x in base_x]
        for x in xs:
            if kind == "rain":
                draw_drop(draw, x, y)
            else:
                draw_flake(draw, x, y)
    return image.resize((SIZE, SIZE), Image.Resampling.LANCZOS)


def main() -> None:
    OUT.mkdir(parents=True, exist_ok=True)
    generated = []
    labels = ["light", "moderate", "heavy"]
    for kind in ("rain", "snow"):
        for rows, label in enumerate(labels, 1):
            path = OUT / f"weather_{kind}_{label}.png"
            image = icon(kind, rows)
            image.save(path, optimize=True)
            generated.append((kind, rows, image))

    # A review sheet at three sizes makes small-icon differentiation inspectable.
    sheet = Image.new("RGB", (960, 560), (5, 42, 90))
    d = ImageDraw.Draw(sheet)
    for col, (_, rows, image) in enumerate(generated):
        x = 20 + col * 155
        d.text((x, 18), f"{rows} row{'s' if rows > 1 else ''}", fill="white")
        sheet.paste(image, (x, 48), image)
        for n, size in enumerate((64, 32, 24)):
            small = image.resize((size, size), Image.Resampling.LANCZOS)
            sheet.paste(small, (x + n*44, 326), small)
            d.text((x+n*44, 394), str(size), fill=(205, 232, 255))
    d.text((20, 450), "Rain: dark cloud + saturated blue drops   |   Snow: white cloud + outlined white flakes", fill="white")
    (ROOT / "WETTERSYMBOLE-2.0-VORSCHAU.png").write_bytes(b"")
    sheet.save(ROOT / "WETTERSYMBOLE-2.0-VORSCHAU.png", optimize=True)


if __name__ == "__main__":
    main()
