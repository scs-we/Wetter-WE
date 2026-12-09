#!/usr/bin/env python3
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "app/src/main/res/drawable-nodpi"
OUT = ROOT / "WETTERSYMBOLE-2.0-KORRIGIERT-VORSCHAU.png"
items = [
    ("Regen · 1 Reihe", "weather_rain_light.png"),
    ("Regen · 2 Reihen", "weather_rain_moderate.png"),
    ("Regen · 3 Reihen", "weather_rain_heavy.png"),
    ("Schnee · 1 Reihe", "weather_snow_light.png"),
    ("Schnee · 2 Reihen", "weather_snow_moderate.png"),
    ("Schnee · 3 Reihen", "weather_snow_heavy.png"),
]
canvas = Image.new("RGBA", (1200, 720), (9, 48, 97, 255))
draw = ImageDraw.Draw(canvas)
font = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf", 28)
for index, (label, filename) in enumerate(items):
    column, row = index % 3, index // 3
    x0, y0 = column * 400, row * 360
    image = Image.open(ASSETS / filename).convert("RGBA").resize((280, 280), Image.Resampling.LANCZOS)
    canvas.alpha_composite(image, (x0 + 60, y0 + 8))
    draw.text((x0 + 200, y0 + 310), label, font=font, anchor="ma", fill="white")
canvas.convert("RGB").save(OUT, quality=95)
print(OUT)
