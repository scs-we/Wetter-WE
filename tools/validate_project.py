#!/usr/bin/env python3
from pathlib import Path
import re
import subprocess
import sys
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
required = [
    "settings.gradle",
    "build.gradle",
    "app/build.gradle",
    "app/src/main/AndroidManifest.xml",
    "app/src/main/java/com/softstar/wetterwe/MainActivity.java",
    "app/src/main/java/com/softstar/wetterwe/WeatherWidgetProvider.java",
    "app/src/main/java/com/softstar/wetterwe/WeatherRepository.java",
    "app/src/main/res/layout/activity_main.xml",
    "app/src/main/res/layout/widget_weather.xml",
    "app/src/main/res/xml/weather_widget_info.xml",
    "signing/wetter-we-test.jks",
    "signing/CERTIFICATE_SHA256.txt",
]

errors = []
for item in required:
    if not (ROOT / item).is_file():
        errors.append(f"Fehlt: {item}")

for xml_file in (ROOT / "app/src/main/res").rglob("*.xml"):
    try:
        ET.parse(xml_file)
    except ET.ParseError as exc:
        errors.append(f"Ungültiges XML {xml_file.relative_to(ROOT)}: {exc}")

app_gradle = (ROOT / "app/build.gradle").read_text(encoding="utf-8")
for expected in [
    "applicationId 'com.softstar.wetterwe'",
    "versionCode 11",
    "versionName '1.1'",
    "signingConfig signingConfigs.stableTest",
]:
    if expected not in app_gradle:
        errors.append(f"app/build.gradle enthält nicht: {expected}")

manifest = (ROOT / "app/src/main/AndroidManifest.xml").read_text(encoding="utf-8")
for expected in ["android.permission.INTERNET", ".MainActivity", ".WeatherWidgetProvider"]:
    if expected not in manifest:
        errors.append(f"Manifest enthält nicht: {expected}")

repository = (ROOT / "app/src/main/java/com/softstar/wetterwe/WeatherRepository.java").read_text(encoding="utf-8")
for expected in [
    "https://geocoding-api.open-meteo.com/v1/search",
    "https://api.open-meteo.com/v1/forecast",
    "hourStart + 24",
    "Math.min(5, dDates.length())",
]:
    if expected not in repository:
        errors.append(f"Open-Meteo-Implementierung enthält nicht: {expected}")

for xml_file in (ROOT / "app/src/main/res").rglob("*.xml"): 
    text = xml_file.read_text(encoding="utf-8")
    if re.search(r'android:min(?:Width|Height)="match_parent"', text):
        errors.append(f"Ungültige minWidth/minHeight-Angabe in {xml_file.relative_to(ROOT)}")

fingerprint_path = ROOT / "signing/CERTIFICATE_SHA256.txt"
if fingerprint_path.is_file():
    fingerprint = fingerprint_path.read_text(encoding="ascii").strip()
    if not re.fullmatch(r"[0-9a-f]{64}", fingerprint):
        errors.append("CERTIFICATE_SHA256.txt muss genau 64 hexadezimale Zeichen enthalten.")

if errors:
    print("Projektprüfung fehlgeschlagen:")
    for error in errors:
        print("-", error)
    sys.exit(1)

print("Projektstruktur, XML, App-ID, Version und Signaturkonfiguration sind gültig.")
