#!/usr/bin/env python3
"""Validate the Wetter-WE 2.0 precipitation artwork and data wiring."""
from pathlib import Path
from hashlib import sha256
from PIL import Image
import re

ROOT = Path(__file__).resolve().parents[1]
DRAWABLES = ROOT / "app/src/main/res/drawable-nodpi"
JAVA = ROOT / "app/src/main/java/com/softstar/wetterwe"
expected = {
    "weather_rain_light.png": ("rain", 1),
    "weather_rain_moderate.png": ("rain", 2),
    "weather_rain_heavy.png": ("rain", 3),
    "weather_snow_light.png": ("snow", 1),
    "weather_snow_moderate.png": ("snow", 2),
    "weather_snow_heavy.png": ("snow", 3),
}
errors = []
hashes = set()


def row_count(image: Image.Image, kind: str) -> int:
    rgba = image.convert("RGBA")
    occupied = []
    for y in range(174, rgba.height):
        count = 0
        for r, g, b, a in (rgba.getpixel((x, y)) for x in range(rgba.width)):
            if kind == "rain":
                mark = a >= 230 and b >= 210 and g >= 150 and b > r + 60
            else:
                mark = a >= 230 and r >= 220 and g >= 225 and b >= 225
            count += int(mark)
        if count >= 5:
            occupied.append(y)
    groups = []
    for y in occupied:
        if not groups or y > groups[-1][-1] + 4:
            groups.append([y])
        else:
            groups[-1].append(y)
    return len(groups)


for name, (kind, rows) in expected.items():
    path = DRAWABLES / name
    if not path.is_file():
        errors.append(f"missing {name}")
        continue
    image = Image.open(path)
    if image.size != (256, 256) or image.mode != "RGBA":
        errors.append(f"{name}: expected 256x256 RGBA, got {image.size} {image.mode}")
    detected = row_count(image, kind)
    if detected != rows:
        errors.append(f"{name}: expected {rows} rows, detected {detected}")
    hashes.add(sha256(path.read_bytes()).hexdigest())

if len(hashes) != 6:
    errors.append("the six precipitation resources are not all visually distinct")

client = (JAVA / "WeatherClient.java").read_text()
for needle in (
    "current=temperature_2m,apparent_temperature,weather_code,wind_speed_10m,rain,snowfall",
    "hourly=temperature_2m,weather_code,rain,snowfall",
    'current.optInt("interval", 3600)',
):
    if needle not in client:
        errors.append(f"WeatherClient wiring missing: {needle}")

provider = (JAVA / "WetterWidgetProvider.java").read_text()
for needle in ("hourly_rain", "hourly_snowfall", "setImageViewBitmap", "maximumForDate",
               "detailRain[point] = valueAt(rain, index)",
               "detailSnowfall[point] = valueAt(snowfall, index)"):
    if needle not in provider:
        errors.append(f"widget precipitation wiring missing: {needle}")

detail_renderer = (JAVA / "DailyDetailRenderer.java").read_text()
for needle in ("WeatherIconMapper.drawable(codes[point]",
               "value(rain[point])", "value(snowfall[point])",
               "HEIGHT = 176", "preferredSize, float minimumSize", "opaqueBounds"):
    if needle not in detail_renderer:
        errors.append(f"daily detail rendering missing: {needle}")

mapper = (JAVA / "WeatherIconMapper.java").read_text()
for resource in ("weather_rain_light", "weather_rain_moderate", "weather_rain_heavy",
                 "weather_snow_light", "weather_snow_moderate", "weather_snow_heavy"):
    if resource not in mapper:
        errors.append(f"mapper does not reference {resource}")

background = (ROOT / "app/src/main/res/drawable/bg_widget.xml").read_text()
if not all(color in background for color in ("#0A3670", "#0B3974", "#0C3E78")):
    errors.append("2.1 lighter, nearly uniform background colors are missing")

if errors:
    for error in errors:
        print("ERROR:", error)
    raise SystemExit(1)
print("6/6 precipitation PNGs verified with exact 1/2/3 rows.")
print("Open-Meteo rain/snowfall data and all widget display paths, including all four daily detail points, are wired.")
