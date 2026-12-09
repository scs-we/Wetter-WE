# Wetter-WE 2.0 – korrigierte Vorschaufassung

Diese Fassung passt ausschließlich die zuletzt gewünschten Punkte an. Aufbau, Kartenproportionen, übrige Schriftgrößen, Paketname und Signierung bleiben auf der stabilen Wetter-WE-Linie.

## Sichtbare Korrekturen

- Der fast gleichmäßige blau-graue Hintergrund bleibt erhalten und wurde nur minimal aufgehellt: `#082D5D` → `#093061` → `#0A3465`.
- Die Wettersymbole im 06/12/18/00-Uhr-Verlauf der fünf Tageskarten werden wieder in der zuvor gut lesbaren Größe dargestellt.
- Regen und Schnee besitzen je drei eigenständige PNG-Ressourcen mit exakt 1, 2 oder 3 Niederschlagsreihen.
- Die Intensitätsgrafiken werden im aktuellen Wetter, in den fünf Stundenkarten, in der Tageszusammenfassung und im Tagesverlauf verwendet.

## Intensitätsauswahl

Open-Meteo liefert nun `rain` und `snowfall` sowohl für `current` als auch `hourly`. Aktuelle Intervallwerte werden auf eine Stundenrate normalisiert.

| Niederschlag | 1 Reihe | 2 Reihen | 3 Reihen |
|---|---:|---:|---:|
| Regen | unter 2,5 mm/h | 2,5 bis unter 7,5 mm/h | ab 7,5 mm/h |
| Schnee | unter 0,5 cm/h | 0,5 bis unter 1,5 cm/h | ab 1,5 cm/h |

Wenn Open-Meteo keine positive Menge liefert, fällt die Auswahl auf die abgestufte Intensität des WMO-Wettercodes zurück. Gewitter behalten immer das Blitzsymbol.

## RemoteViews-Sicherheit

`widget_wetter.xml` enthält weiterhin nur `LinearLayout`, `TextView`, `ImageView` und `TextClock`. Das Widget bleibt bei 64 Views und Verschachtelungstiefe 5. Die vier Detailpunkte pro Tag werden als ein kompaktes, dynamisch gerendertes Bitmap in einem einzigen `ImageView` ausgegeben; so erscheinen die echten Niederschlags-PNGs ohne eine große Zahl zusätzlicher RemoteViews.

Die fünf Detailbitmaps belegen zusammen rund 675 KiB und lassen damit Sicherheitsabstand zur Binder-Transaktionsgrenze.

## Vorschauen

- `WIDGET-VORSCHAU-2.0-KORRIGIERT.png`: vollständiges Widget mit den wieder vergrößerten Detailgrafiken.
- `WETTERSYMBOLE-2.0-KORRIGIERT-VORSCHAU.png`: sechs Regen-/Schneegrafiken.

## Build

Der GitHub-Workflow verwendet Java 17, Gradle 8.11.1, Android Gradle Plugin 8.9.1 und Android SDK 35. Er prüft Ressourcen, XML, Niederschlagsgrafiken und 13 Intensitätsgrenzen, baut anschließend `Wetter-WE-2.0.apk` und validiert Signatur und Paketdaten.

1. Projektinhalt in ein **privates** GitHub-Repository hochladen.
2. GitHub Actions ausführen lassen.
3. Das Artefakt `Wetter-WE-2.0-APK` herunterladen.
4. Die vorhandene funktionierende 1.8 erst nach erfolgreichem 2.0-Test ersetzen.

Der enthaltene private Testschlüssel ist ausschließlich für dieses private Projekt bestimmt. Sein Zertifikat entspricht der bereitgestellten APK 1.8.
