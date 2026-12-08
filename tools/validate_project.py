#!/usr/bin/env python3
from pathlib import Path
import sys
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
REQUIRED = [
    'settings.gradle',
    'build.gradle',
    'app/build.gradle',
    'app/src/main/AndroidManifest.xml',
    'app/src/main/java/de/softstar/wetterwe/MainActivity.java',
    'app/src/main/java/de/softstar/wetterwe/WetterWidgetProvider.java',
    'app/src/main/res/layout/activity_main.xml',
    'app/src/main/res/layout/widget_wetter.xml',
    'app/src/main/res/xml/wetter_widget_info.xml',
]

missing = [item for item in REQUIRED if not (ROOT / item).is_file()]
if missing:
    print('Fehlende Dateien:')
    for item in missing:
        print(f'  - {item}')
    sys.exit(1)

for xml_file in (ROOT / 'app/src/main/res').rglob('*.xml'):
    ET.parse(xml_file)
ET.parse(ROOT / 'app/src/main/AndroidManifest.xml')

manifest = (ROOT / 'app/src/main/AndroidManifest.xml').read_text(encoding='utf-8')
provider = (ROOT / 'app/src/main/res/xml/wetter_widget_info.xml').read_text(encoding='utf-8')
if 'android.intent.category.LAUNCHER' not in manifest:
    raise SystemExit('Launcher-Activity fehlt.')
if 'android.appwidget.action.APPWIDGET_UPDATE' not in manifest:
    raise SystemExit('Widget-Receiver fehlt.')
if 'android:widgetCategory="home_screen"' not in provider:
    raise SystemExit('Homescreen-Widget-Kategorie fehlt.')

print('Projektstruktur und XML-Dateien sind gültig.')
