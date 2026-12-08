#!/usr/bin/env python3
"""Strict, dependency-free preflight for the Wetter-WE Android project."""
from __future__ import annotations

import re
import sys
import xml.etree.ElementTree as ET
import hashlib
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
    "versionCode 19": "versionCode",
    "versionName '1.9'": "versionName",
    "compileSdk 35": "compileSdk",
    "minSdk 26": "minSdk",
    "targetSdk 35": "targetSdk",
    "JavaVersion.VERSION_17": "Java 17",
    "wetter-we-test.jks": "fester Test-Signaturschlüssel",
}
for needle, description in checks.items():
    if needle not in app_gradle:
        fail(f"Gradle-Konfiguration fehlt/abweichend: {description}")

# Version 1.9 must reproduce the typography and proportions of the working
# 1.8 reference APK exactly. These counts correspond to the five hour cards
# and five day cards in the single widget layout.
widget_text = widget_layout.read_text(encoding="utf-8") if widget_layout.is_file() else ""
typography_counts = {
    'android:textSize="52sp"': 1,
    'android:textSize="32sp"': 5,
    'android:textSize="42sp"': 5,
    'android:textSize="34sp"': 5,
    'android:textSize="30sp"': 5,
    'android:lineSpacingExtra="6dp"': 5,
    'android:maxLines="4"': 5,
}
for needle, expected_count in typography_counts.items():
    actual_count = widget_text.count(needle)
    if actual_count != expected_count:
        fail(f"1.8-Typografie weicht ab: {needle} kommt {actual_count} statt {expected_count} Mal vor")

if widget_root is not None:
    by_id = {element.attrib.get(ANDROID + "id", ""): element for element in widget_root.iter()}
    exact_sizes = {"@+id/widget_temperature": "52sp"}
    for slot in range(1, 6):
        exact_sizes[f"@+id/widget_hour_{slot}_time"] = "32sp"
        exact_sizes[f"@+id/widget_hour_{slot}_temp"] = "42sp"
        exact_sizes[f"@+id/widget_day_{slot}_range"] = "34sp"
        exact_sizes[f"@+id/widget_day_{slot}_detail"] = "30sp"
    for view_id, expected_size in exact_sizes.items():
        element = by_id.get(view_id)
        actual_size = None if element is None else element.attrib.get(ANDROID + "textSize")
        if actual_size != expected_size:
            fail(f"1.8-Typografie weicht ab: {view_id} hat {actual_size!r} statt {expected_size}")
    forecast = by_id.get("@+id/widget_forecast")
    if forecast is None or forecast.attrib.get(ANDROID + "textSize") != "17sp":
        fail("Nicht angeforderte Abweichung: widget_forecast muss bei 17sp bleiben")
    for slot in range(1, 6):
        element = by_id.get(f"@+id/widget_day_{slot}_detail")
        if element is None:
            continue
        if element.attrib.get(ANDROID + "lineSpacingExtra") != "6dp":
            fail(f"1.8-Zeilenabstand weicht ab: widget_day_{slot}_detail")
        if element.attrib.get(ANDROID + "maxLines") != "4":
            fail(f"1.8-Zeilenanzahl weicht ab: widget_day_{slot}_detail")

weather_text_path = JAVA / "com/softstar/wetterwe/WeatherText.java"
provider_path = JAVA / "com/softstar/wetterwe/WetterWidgetProvider.java"
weather_text_source = weather_text_path.read_text(encoding="utf-8") if weather_text_path.is_file() else ""
provider_source = provider_path.read_text(encoding="utf-8") if provider_path.is_file() else ""
for symbol in ("🌤", "🌧", "🌨", "⛈", "🌫"):
    if symbol not in weather_text_source:
        fail(f"Detail-Wettersymbol fehlt: {symbol}")
if "WeatherText.detailIcon(codes.get(index))" not in provider_source:
    fail("Der untere Tagesverlauf verwendet nicht die isolierte detailIcon-Zuordnung")
if provider_source.count("WeatherText.detailIcon(") != 1:
    fail("detailIcon darf ausschließlich im unteren Tagesverlauf verwendet werden")

# Guard the parts that must remain byte-identical to the uploaded 1.5 source
# (and therefore to the functional 1.8 line, whose DEX/PNG payloads were equal).
reference_hashes = {
    "app/src/main/java/com/softstar/wetterwe/MainActivity.java": "c311381a0401e6711c1c8a380da5a00a1952ebf05c8ad5d7a5201d851be52387",
    "app/src/main/java/com/softstar/wetterwe/WeatherClient.java": "ae73611dc954814a5b75452c08754920c5ca7ba3a231e9dae3f9b8964bb4125f",
    "app/src/main/java/com/softstar/wetterwe/WeatherData.java": "ead5861f19a4aedda24320f97bee3b6784a3910878ce316da1b9f2233cad748e",
    "app/src/main/java/com/softstar/wetterwe/WeatherStore.java": "390c1b3b7aaea0b523afbafb74d385bce61a4df066e667c43b503427f67a1649",
    "app/src/main/res/drawable-nodpi/weather_clear.png": "591a5f9f7038925e45bcb3564f0ecedb4e31cfa04c78f4349f600c5a90f12ec2",
    "app/src/main/res/drawable-nodpi/weather_cloudy.png": "481cdc7e721cbbcd4c4489b3ddce28391fe3371b9e5b981f11870a5cee6f96c9",
    "app/src/main/res/drawable-nodpi/weather_fog.png": "f33cda7faf6673affdfdc00a9e5249f320d6d445bc5f613636f44304f72feb98",
    "app/src/main/res/drawable-nodpi/weather_partly_cloudy.png": "b35f0405c9ff08b4ab64cae9580a081332603455ac26707a3d19e30e5dec2e4f",
    "app/src/main/res/drawable-nodpi/weather_rain.png": "e2636c6bc4fb6f9e90f4f7b53956504cb0110421c3518fbfdf950e30080965c2",
    "app/src/main/res/drawable-nodpi/weather_showers.png": "9b3568f2dfd1a76c97840d46cca60dd0948e5d521c79ab30b3e643eb9a155a1f",
    "app/src/main/res/drawable-nodpi/weather_snow.png": "302c696cc2401c76a434395a0675292a1ccce8da75a52a5076baa8f7797a7d6d",
    "app/src/main/res/drawable-nodpi/weather_thunder.png": "8dc2f55d5e2bf0a0ee38146782868bde9db48a767667deba995d2fe313da25bd",
}
for relative, expected_hash in reference_hashes.items():
    path = ROOT / relative
    if path.is_file():
        actual_hash = hashlib.sha256(path.read_bytes()).hexdigest()
        if actual_hash != expected_hash:
            fail(f"Unbeabsichtigte Änderung an Referenzdatei: {relative}")

icon_method = re.search(r"    static String icon\(int code\) \{.*?\n    \}", weather_text_source, re.DOTALL)
if icon_method is None or hashlib.sha256(icon_method.group(0).encode("utf-8")).hexdigest() != \
        "71b3ba03aaa7956688e4f4bc00b7e136fab30debbc291cbb9409526f830f1161":
    fail("Die globale WeatherText.icon-Zuordnung wurde unbeabsichtigt verändert")

workflow_path = ROOT / ".github/workflows/android.yml"
if workflow_path.is_file():
    workflow = workflow_path.read_text(encoding="utf-8")
    for needle in (
        "actions/checkout@v5", "actions/setup-java@v5", "android-actions/setup-android@v4",
        "gradle-version: '8.11.1'", "platforms;android-35", "python3 tools/validate_project.py",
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
