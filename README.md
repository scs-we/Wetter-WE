# Wetter-WE 1.5 – Tablet-Widget mit Tagesverlauf

Version 1.5 entwickelt das stabile Widget-Konzept der funktionierenden 1.4/1.2-Linie vorsichtig weiter. Die App, die Ortssuche, die Open-Meteo-Abfrage, die gespeicherte letzte Wetterlage und die 30-Minuten-Widget-Aktualisierung bleiben erhalten.

## Widget-Aufteilung

- **22 % Kopf:** Uhrzeit, Datum, Ort und aktuelles Wetter
- **25 % Stunden:** fünf große Karten für die nächsten Stunden
- **53 % Tage:** fünf große Tageskarten
- Jede Tageskarte enthält Tagesname, Wettergrafik, Maximum/Minimum sowie einen Verlauf für **06, 12, 18 und 00 Uhr**.

Die vier Zeitpunkte einer Tageskarte werden bewusst in **einem einzigen TextView** ausgegeben. Dadurch hat das Layout trotz der zusätzlichen Informationen nur **64 Views** und bleibt sogar kleiner als die funktionierende Version 1.2 mit 67 Views.

## RemoteViews-Sicherheit

`widget_wetter.xml` verwendet ausschließlich:

- `LinearLayout`
- `TextView`
- `ImageView`
- `TextClock`

Es gibt keine `View`-, `Space`-, Constraint-, Animations- oder benutzerdefinierten Elemente. Die maximale Verschachtelung beträgt 5.

## Vorschau

`WIDGET-VORSCHAU-1.5.png` zeigt die beabsichtigte Darstellung auf einem großen Tablet im Querformat. Wetterwerte und Schriftmetriken können auf dem Gerät geringfügig abweichen.

## Build

Der GitHub-Workflow baut mit Java 17, Gradle 8.11.1, Android Gradle Plugin 8.9.1 und Android SDK 35. Er prüft zuerst das Projekt, erstellt anschließend die APK und validiert Signatur und Paketdaten.

1. Projektinhalt in das bestehende Repository hochladen.
2. GitHub Actions abwarten.
3. Das Artefakt `Wetter-WE-1.5-APK` herunterladen.
4. Erst nach Freigabe der Vorschau über die vorhandene Installation installieren.

Der enthaltene Testschlüssel ist derselbe Schlüssel, dessen Zertifikat in den bereitgestellten APKs 1.2 und 1.3 gefunden wurde. Damit bleibt die Updatefähigkeit erhalten.
