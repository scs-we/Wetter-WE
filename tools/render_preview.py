#!/usr/bin/env python3
"""Render a deterministic design preview of the RemoteViews tablet widget."""
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "WIDGET-VORSCHAU-1.9.png"
ASSETS = ROOT / "app/src/main/res/drawable-nodpi"
W, H = 1600, 900


def font(size: int, bold: bool = False) -> ImageFont.FreeTypeFont:
    name = "DejaVuSans-Bold.ttf" if bold else "DejaVuSans.ttf"
    return ImageFont.truetype(f"/usr/share/fonts/truetype/dejavu/{name}", size)


def rounded(draw, box, fill, outline=(255, 255, 255, 55), radius=22, width=2):
    draw.rounded_rectangle(box, radius=radius, fill=fill, outline=outline, width=width)


def place_icon(canvas: Image.Image, name: str, box: tuple[int, int, int, int]):
    icon = Image.open(ASSETS / f"weather_{name}.png").convert("RGBA")
    bw, bh = box[2] - box[0], box[3] - box[1]
    icon.thumbnail((bw, bh), Image.Resampling.LANCZOS)
    x = box[0] + (bw - icon.width) // 2
    y = box[1] + (bh - icon.height) // 2
    canvas.alpha_composite(icon, (x, y))


img = Image.new("RGBA", (W, H), (5, 42, 90, 255))
p = img.load()
for x in range(W):
    t = x / (W - 1)
    c = tuple(int(a + (b - a) * t) for a, b in zip((5, 42, 90), (11, 141, 208)))
    for y in range(H):
        p[x, y] = (*c, 255)
d = ImageDraw.Draw(img, "RGBA")

# Compact 22% header.
header_top, header_bottom = 22, 202
left = (22, header_top, 778, header_bottom)
right = (794, header_top, 1578, header_bottom)
rounded(d, left, (5, 36, 73, 72))
rounded(d, right, (5, 36, 73, 82))
d.text((52, 34), "21:16", font=font(52), fill="white")
d.text((54, 96), "Dienstag, 8. Dezember", font=font(22), fill=(217, 242, 255, 255))
d.text((54, 130), "Hebertfelden, Deutschland", font=font(24, True), fill="white")
d.text((54, 165), "Stand 21:15 Uhr · Antippen zum Öffnen", font=font(16), fill=(180, 220, 242, 220))
place_icon(img, "snow", (830, 46, 980, 182))
d.text((1002, 42), "−1 °C", font=font(50, True), fill="white")
d.text((1004, 103), "Schnee", font=font(26, True), fill="white")
d.text((1004, 142), "Gefühlt −4 °C · Wind 12 km/h", font=font(18), fill=(217, 242, 255, 255))

# Hour strip (25%).
d.text((28, 220), "DIE NÄCHSTEN FÜNF STUNDEN", font=font(17, True), fill=(217, 242, 255, 255))
hours = [("22:00", "snow", "−1°"), ("23:00", "cloudy", "−2°"),
         ("00:00", "cloudy", "−2°"), ("01:00", "partly_cloudy", "−3°"),
         ("02:00", "clear", "−3°")]
card_gap = 12
card_w = (W - 44 - card_gap * 4) // 5
y0, y1 = 250, 425
for i, (tm, ico, temp) in enumerate(hours):
    x0 = 22 + i * (card_w + card_gap)
    x1 = x0 + card_w
    rounded(d, (x0, y0, x1, y1), (10, 61, 117, 78), radius=18)
    d.text(((x0+x1)//2, y0+12), tm, font=font(21, True), fill=(217, 242, 255), anchor="ma")
    place_icon(img, ico, ((x0+x1)//2-47, y0+42, (x0+x1)//2+47, y0+120))
    d.text(((x0+x1)//2, y0+128), temp, font=font(29, True), fill="white", anchor="ma")

# Five large day cards (53%), each with four checkpoints in one compact block.
d.text((28, 444), "5-TAGE-VORSCHAU · TAGESVERLAUF 06 / 12 / 18 / 00 UHR", font=font(17, True), fill=(217, 242, 255, 255))
days = [
    ("Heute", "snow", "1°", "−4°", [("06", "cloudy", "−3°"), ("12", "snow", "0°"), ("18", "snow", "−1°"), ("00", "cloudy", "−2°")]),
    ("Morgen", "partly_cloudy", "3°", "−2°", [("06", "cloudy", "−2°"), ("12", "clear", "2°"), ("18", "partly_cloudy", "0°"), ("00", "cloudy", "−1°")]),
    ("Donnerstag", "rain", "5°", "1°", [("06", "cloudy", "1°"), ("12", "rain", "4°"), ("18", "showers", "3°"), ("00", "cloudy", "2°")]),
    ("Freitag", "thunder", "4°", "0°", [("06", "rain", "0°"), ("12", "thunder", "3°"), ("18", "rain", "2°"), ("00", "cloudy", "1°")]),
    ("Samstag", "clear", "6°", "−1°", [("06", "cloudy", "−1°"), ("12", "clear", "5°"), ("18", "partly_cloudy", "2°"), ("00", "cloudy", "0°")]),
]
y0, y1 = 474, 878
for i, (name, ico, hi, lo, points) in enumerate(days):
    x0 = 22 + i * (card_w + card_gap)
    x1 = x0 + card_w
    rounded(d, (x0, y0, x1, y1), (5, 36, 73, 88), radius=20)
    d.text(((x0+x1)//2, y0+16), name, font=font(25, True), fill="white", anchor="ma")
    place_icon(img, ico, ((x0+x1)//2-58, y0+52, (x0+x1)//2+58, y0+158))
    d.text(((x0+x1)//2, y0+164), f"↑ {hi}   ↓ {lo}", font=font(21, True), fill=(217, 242, 255), anchor="ma")
    xs = [x0 + 40, x0 + 102, x0 + 166, x0 + 232]
    for xx, (hour, symbol, temp) in zip(xs, points):
        d.text((xx, y0+222), hour, font=font(17, True), fill=(200, 232, 250), anchor="ma")
        place_icon(img, symbol, (xx-31, y0+240, xx+31, y0+302))
        d.text((xx, y0+319), temp, font=font(19, True), fill="white", anchor="ma")

img.convert("RGB").save(OUT, quality=95)
print(OUT)
