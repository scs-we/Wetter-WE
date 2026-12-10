#!/usr/bin/env python3
"""Strict, dependency-free preflight for the Wetter-WE Android project."""
from __future__ import annotations

import re
import sys
import xml.etree.ElementTree as ET
from collections import Counter, defaultdict
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
APP = ROOT / "app"
RES = APP / "src/main/res"
MANIFEST = APP / "src/main/AndroidManifest.xml"
JAVA = APP / "src/main/java"
ANDROID = "{http://schemas.android.com/apk/res/android}"
errors: list[str] = []
warnings: list[str] = []


def fail(message: str) -> None:
    errors.append(message)


def warn(message: str) -> None:
    warnings.append(message)


def parse_xml(path: Path) -> ET.Element | None:
    try:
        return ET.parse(path).getroot()
    except ET.ParseError as exc:
        fail(f"Ungültiges XML in {path.relative_to(ROOT)}: {exc}")
        return None


def need(path: Path) -> None:
    if not path.is_file():
        fail(f"Pflichtdatei fehlt: {path.relative_to(ROOT)}")


required = [
    ROOT / "settings.gradle",
    ROOT / "build.gradle",
    ROOT / "gradle.properties",
    APP / "build.gradle",
    MANIFEST,
    ROOT / ".github/workflows/android.yml",
    ROOT / "signing/wetter-we-test.jks",
    RES / "values/strings.xml",
    RES / "values/colors.xml",
    RES / "values/styles.xml",
    RES / "layout/activity_main.xml",
    RES / "layout/widget_wetter.xml",
    RES / "xml/wetter_widget_info.xml",
]
for path in required:
    need(path)

resources: dict[str, set[str]] = defaultdict(set)
value_locations: dict[tuple[str, str], list[str]] = defaultdict(list)
all_ids: set[str] = set()
xml_binary_types = {"drawable", "mipmap", "raw", "font"}
for asset in RES.rglob("*"):
    folder = asset.parent.name.split("-")[0]
    if asset.is_file() and folder in xml_binary_types and asset.suffix.lower() != ".xml":
        resources[folder].add(asset.stem)
xml_files = sorted(RES.rglob("*.xml")) + [MANIFEST]
xml_roots: dict[Path, ET.Element] = {}

for path in xml_files:
    if not path.is_file():
        continue
    root = parse_xml(path)
    if root is None:
        continue
    xml_roots[path] = root
    if path.is_relative_to(RES):
        folder = path.parent.name.split("-")[0]
        if folder in {"layout", "drawable", "xml", "mipmap", "anim", "menu", "raw", "font"}:
            resources[folder].add(path.stem)
        elif folder == "values":
            for child in root:
                kind = "style" if child.tag == "style" else child.tag
                name = child.attrib.get("name")
                if not name:
                    continue
                key = (kind, name)
                value_locations[key].append(str(path.relative_to(ROOT)))
                resources[kind].add(name)
    text = path.read_text(encoding="utf-8")
    all_ids.update(re.findall(r"@\+id/([A-Za-z0-9_]+)", text))
    local_ids = re.findall(r"@\+id/([A-Za-z0-9_]+)", text)
    duplicates = [name for name, count in Counter(local_ids).items() if count > 1]
    if duplicates:
        fail(f"Doppelte IDs in {path.relative_to(ROOT)}: {', '.join(sorted(duplicates))}")

for (kind, name), locations in sorted(value_locations.items()):
    if len(locations) > 1:
        fail(f"Ressource doppelt definiert: @{kind}/{name} in {', '.join(locations)}")

# Widgets run as RemoteViews inside the launcher. Keep the layout deliberately
# small and restricted to classes supported by RemoteViews.
widget_layout = RES / "layout/widget_wetter.xml"
widget_root = xml_roots.get(widget_layout)
if widget_root is not None:
    allowed_widget_views = {"LinearLayout", "TextView", "ImageView", "TextClock"}
    widget_views = list(widget_root.iter())
    unsupported = sorted({element.tag for element in widget_views
                          if element.tag not in allowed_widget_views})
    if unsupported:
        fail("Nicht RemoteViews-sichere Widget-Klassen: " + ", ".join(unsupported))
    if len(widget_views) > 80:
        fail(f"Widget zu komplex: {len(widget_views)} Views (Grenze 80)")

    def tree_depth(element: ET.Element) -> int:
        children = list(element)
        return 1 if not children else 1 + max(tree_depth(child) for child in children)

    depth = tree_depth(widget_root)
    if depth > 6:
        fail(f"Widget zu tief verschachtelt: Tiefe {depth} (Grenze 6)")

    for slot in range(1, 7):
        for suffix in ("time", "icon", "temp"):
            widget_id = f"widget_hour_{slot}_{suffix}"
            if widget_id not in all_ids:
                fail(f"Stundenplatz {slot} unvollständig: {widget_id} fehlt")

    hourly_icons = [element for element in widget_root.iter("ImageView")
                    if re.search(r"widget_hour_[1-6]_icon$",
                                 element.attrib.get(ANDROID + "id", ""))]
    for icon in hourly_icons:
        if icon.attrib.get(ANDROID + "layout_width") != "58dp" or \
                icon.attrib.get(ANDROID + "layout_height") != "58dp":
            fail("Größe eines Stundensymbols wurde gegenüber 2.1 verändert")

for stale in (RES / "layout/widget_weather.xml", RES / "xml/weather_widget_info.xml"):
    if stale.exists():
        fail(f"Veraltete parallele Widget-Ressource vorhanden: {stale.relative_to(ROOT)}")

ref_pattern = re.compile(r"(?<![A-Za-z0-9_])@(?P<plus>\+?)(?P<type>[A-Za-z0-9_]+)/(?P<name>[A-Za-z0-9_.]+)")
for path in xml_files:
    if not path.is_file():
        continue
    text = path.read_text(encoding="utf-8")
    for match in ref_pattern.finditer(text):
        kind, name, plus = match.group("type"), match.group("name"), match.group("plus")
        if plus or kind == "android":
            continue
        if kind == "id":
            if name not in all_ids:
                fail(f"Fehlende ID @{kind}/{name}, verwendet in {path.relative_to(ROOT)}")
        elif name not in resources.get(kind, set()):
            fail(f"Fehlende Ressource @{kind}/{name}, verwendet in {path.relative_to(ROOT)}")

java_files = sorted(JAVA.rglob("*.java"))
if not java_files:
    fail("Keine Java-Quelldateien gefunden")
java_ref_pattern = re.compile(r"\bR\.(?P<type>[A-Za-z0-9_]+)\.(?P<name>[A-Za-z0-9_]+)\b")
for path in java_files:
    text = path.read_text(encoding="utf-8")
    package_match = re.search(r"^package\s+([A-Za-z0-9_.]+);", text, re.MULTILINE)
    if not package_match:
        fail(f"Package-Deklaration fehlt in {path.relative_to(ROOT)}")
    else:
        expected = JAVA.joinpath(*package_match.group(1).split("."), path.name)
        if expected != path:
            fail(f"Package/Pfad stimmen nicht überein: {path.relative_to(ROOT)}")
    for match in java_ref_pattern.finditer(text):
        kind, name = match.group("type"), match.group("name")
        if kind == "id":
            if name not in all_ids:
                fail(f"Fehlende Java-ID R.id.{name} in {path.relative_to(ROOT)}")
        elif name not in resources.get(kind, set()):
            fail(f"Fehlende Java-Ressource R.{kind}.{name} in {path.relative_to(ROOT)}")

weather_store = JAVA / "com/softstar/wetterwe/WeatherStore.java"
widget_provider = JAVA / "com/softstar/wetterwe/WetterWidgetProvider.java"
if weather_store.is_file() and widget_provider.is_file():
    store_text = weather_store.read_text(encoding="utf-8")
    provider_text = widget_provider.read_text(encoding="utf-8")
    temperature_key = '"widget_hourly_temperature_labels"'
    if temperature_key not in store_text or temperature_key not in provider_text:
        fail("Direkter Datenpfad für die Widget-Stundentemperaturen fehlt")
    if "slot < HOUR_TIME_IDS.length" not in provider_text:
        fail("Widget-Stundenschleife ist nicht an die sechs ID-Plätze gekoppelt")

# Catch the exact class of error that previously broke the build.
dimension_attributes = {
    "width", "height", "minWidth", "minHeight", "maxWidth", "maxHeight",
    "layout_margin", "layout_marginTop", "layout_marginBottom", "layout_marginStart",
    "layout_marginEnd", "padding", "paddingHorizontal", "paddingVertical",
}
invalid_dimension_words = {"match_parent", "fill_parent", "wrap_content"}
for path, root in xml_roots.items():
    for element in root.iter():
        for full_name, value in element.attrib.items():
            local_name = full_name.split("}")[-1]
            if local_name in dimension_attributes and value in invalid_dimension_words:
                # layout_width/layout_height legitimately accept these words.
                if local_name not in {"width", "height"}:
                    fail(f"Ungültiger Dimensionswert {local_name}=\"{value}\" in {path.relative_to(ROOT)}")

manifest_root = xml_roots.get(MANIFEST)
if manifest_root is not None:
    manifest_text = MANIFEST.read_text(encoding="utf-8")
    for permission in ("android.permission.INTERNET", "android.permission.ACCESS_NETWORK_STATE"):
        if permission not in manifest_text:
            fail(f"Manifest-Berechtigung fehlt: {permission}")
    package_root = JAVA / "com/softstar/wetterwe"
    for tag in ("activity", "receiver", "service"):
        for component in manifest_root.iter(tag):
            name = component.attrib.get(ANDROID + "name", "")
            if name.startswith("."):
                source = package_root / f"{name[1:]}.java"
                if not source.is_file():
                    fail(f"Manifest-Klasse ohne Quelldatei: {name}")
            exported = component.attrib.get(ANDROID + "exported")
            has_filter = any(child.tag == "intent-filter" for child in component)
            if has_filter and exported not in {"true", "false"}:
                fail(f"android:exported fehlt bei {name}")

app_gradle = (APP / "build.gradle").read_text(encoding="utf-8") if (APP / "build.gradle").is_file() else ""
checks = {
    "applicationId 'com.softstar.wetterwe'": "Paketname",
    "versionCode 22": "versionCode",
    "versionName '2.2'": "versionName",
    "compileSdk 35": "compileSdk",
    "minSdk 26": "minSdk",
    "targetSdk 35": "targetSdk",
    "JavaVersion.VERSION_17": "Java 17",
    "wetter-we-test.jks": "fester Test-Signaturschlüssel",
}
for needle, description in checks.items():
    if needle not in app_gradle:
        fail(f"Gradle-Konfiguration fehlt/abweichend: {description}")

workflow_path = ROOT / ".github/workflows/android.yml"
if workflow_path.is_file():
    workflow = workflow_path.read_text(encoding="utf-8")
    for needle in (
        "actions/checkout@v5", "actions/setup-java@v5", "android-actions/setup-android@v4",
        "gradle-version: '8.11.1'", "platforms;android-35", "python3 -m pip install --disable-pip-version-check Pillow",
        "python3 tools/validate_project.py", "tools/WeatherIconMapperTest.java",
        "tools/WidgetTemperatureFormatterTest.java", "Wetter-WE-2.2.apk",
        "gradle :app:clean :app:assembleDebug", "apksigner", "aapt2", "actions/upload-artifact@v4",
    ):
        if needle not in workflow:
            fail(f"Workflow-Baustein fehlt: {needle}")
    if re.search(r"^\s*branches:\s*\[\s*main\s*\]", workflow, re.MULTILINE) is None:
        fail("Workflow reagiert nicht auf main")

# Non-fatal hygiene checks.
for path in ROOT.rglob("*"):
    if path.is_file() and path.suffix.lower() in {".xml", ".java", ".gradle", ".yml", ".md", ".properties"}:
        data = path.read_bytes()
        if b"\r\n" in data:
            warn(f"CRLF-Zeilenenden: {path.relative_to(ROOT)}")
        if data.startswith(b"\xef\xbb\xbf"):
            warn(f"UTF-8-BOM: {path.relative_to(ROOT)}")

print(f"Geprüft: {len(xml_files)} XML-Dateien, {len(java_files)} Java-Dateien, "
      f"{sum(len(v) for v in resources.values())} Ressourcen, {len(all_ids)} IDs")
for message in warnings:
    print(f"WARNUNG: {message}")
if errors:
    for message in errors:
        print(f"FEHLER: {message}")
    print(f"Projektprüfung fehlgeschlagen: {len(errors)} Fehler")
    sys.exit(1)
print("Projektprüfung erfolgreich: keine fehlenden Ressourcen oder Strukturfehler gefunden.")
