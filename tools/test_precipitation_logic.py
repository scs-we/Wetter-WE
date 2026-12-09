#!/usr/bin/env python3
"""Deterministic tests for intensity thresholds and the six generated PNGs."""
from __future__ import annotations

import subprocess
import tempfile
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
JAVA = ROOT / "app/src/main/java/com/softstar/wetterwe/PrecipitationIntensity.java"
ASSETS = ROOT / "app/src/main/res/drawable-nodpi"

HARNESS = r"""
package com.softstar.wetterwe;
public final class IntensityHarness {
    private static void expect(String name, int actual, int wanted) {
        if (actual != wanted) throw new AssertionError(name + ": " + actual + " != " + wanted);
    }
    public static void main(String[] args) {
        expect("rain 0.2", PrecipitationIntensity.rain(0.2, 61), 1);
        expect("rain 2.49", PrecipitationIntensity.rain(2.49, 61), 1);
        expect("rain 2.5", PrecipitationIntensity.rain(2.5, 61), 2);
        expect("rain 7.49", PrecipitationIntensity.rain(7.49, 61), 2);
        expect("rain 7.5", PrecipitationIntensity.rain(7.5, 61), 3);
        expect("WMO drizzle moderate", PrecipitationIntensity.rain(0.0, 53), 2);
        expect("WMO shower heavy", PrecipitationIntensity.rain(0.0, 82), 3);
        expect("snow 0.2", PrecipitationIntensity.snow(0.2, 71), 1);
        expect("snow 1.0", PrecipitationIntensity.snow(1.0, 71), 2);
        expect("snow 2.99", PrecipitationIntensity.snow(2.99, 71), 2);
        expect("snow 3.0", PrecipitationIntensity.snow(3.0, 71), 3);
        expect("WMO snow moderate", PrecipitationIntensity.snow(0.0, 73), 2);
        expect("WMO snow shower heavy", PrecipitationIntensity.snow(0.0, 86), 3);
        System.out.println("Intensity mapping: 13/13 passed");
    }
}
"""


def bands(flags: list[bool]) -> int:
    count = 0
    inside = False
    for value in flags:
        if value and not inside:
            count += 1
        inside = value
    return count


def test_java() -> None:
    with tempfile.TemporaryDirectory() as tmp:
        root = Path(tmp)
        package = root / "com/softstar/wetterwe"
        package.mkdir(parents=True)
        target = package / JAVA.name
        target.write_bytes(JAVA.read_bytes())
        (package / "IntensityHarness.java").write_text(HARNESS)
        subprocess.run(["javac", "-Xlint:all", "-d", str(root), str(target),
                        str(package / "IntensityHarness.java")], check=True)
        subprocess.run(["java", "-cp", str(root), "com.softstar.wetterwe.IntensityHarness"], check=True)


def test_assets() -> None:
    for kind in ("rain", "snow"):
        luminance = []
        for rows, label in enumerate(("light", "moderate", "heavy"), 1):
            path = ASSETS / f"weather_{kind}_{label}.png"
            image = Image.open(path).convert("RGBA")
            assert image.size == (256, 256), path
            px = image.load()
            occupied = []
            for y in range(146, 244):
                if kind == "rain":
                    present = any(px[x, y][3] > 100 and px[x, y][2] > px[x, y][0] + 70
                                  and px[x, y][2] > px[x, y][1] + 30 for x in range(30, 230))
                else:
                    present = any(px[x, y][3] > 100 and min(px[x, y][:3]) > 238
                                  for x in range(30, 230))
                occupied.append(present)
            actual = bands(occupied)
            assert actual == rows, f"{path.name}: detected {actual} rows, expected {rows}"
            cloud = [px[x, y] for y in range(65, 135) for x in range(50, 215) if px[x, y][3] > 200]
            luminance.append(sum((r+g+b)/3 for r,g,b,_ in cloud) / len(cloud))
        # All three strengths retain the same cloud family.
        assert max(luminance) - min(luminance) < 1.0
    rain = Image.open(ASSETS / "weather_rain_light.png").convert("RGBA")
    snow = Image.open(ASSETS / "weather_snow_light.png").convert("RGBA")
    def cloud_luma(img: Image.Image) -> float:
        p = img.load(); values=[]
        for y in range(65, 135):
            for x in range(50, 215):
                r,g,b,a=p[x,y]
                if a>200: values.append((r+g+b)/3)
        return sum(values)/len(values)
    assert cloud_luma(snow) - cloud_luma(rain) > 80, "rain/snow cloud contrast is too weak"
    print("Icon assets: 6/6 passed; exact 1/2/3 precipitation rows detected")


if __name__ == "__main__":
    test_java()
    test_assets()
