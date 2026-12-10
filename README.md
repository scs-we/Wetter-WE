# Wetter-WE 2.2 – Widget-Stundenkorrektur

Diese Version baut auf Wetter-WE 2.1 auf und ändert gezielt nur die stündliche Vorschau des Widgets.

## Änderungen

- Die Stundentemperaturen werden beim Speichern bereits als fertige Widget-Anzeigetexte (`6°`, `-2°` usw.) abgelegt. Das Widget muss die gespeicherten Gleitkommawerte dadurch nicht mehr erneut parsen; der beobachtete Rückfall auf durchgehend `0°` wird vermieden.
- Für bereits vorhandene Daten bleibt ein kompatibler Fallback auf die bisherige Speicherung erhalten.
- Die Vorschau zeigt jetzt sechs statt fünf aufeinanderfolgende Stunden.
- Uhrzeit-, Temperatur- und Wettersymbolgrößen bleiben unverändert; insbesondere bleiben die Stundensymbole 58 × 58 dp groß.
- App-Ansicht, Open-Meteo-Abfrage, aktuelle Temperatur, Tagesprognose, Niederschlagslogik, Widget-Intervall und übrige Gestaltung bleiben unverändert.

## Updatefähigkeit

- Paketname: `com.softstar.wetterwe` (unverändert)
- Version: `2.2`, `versionCode 22`
- Signierung: derselbe enthaltene Schlüssel wie bei 2.0/2.1
- Widget-Intervall: 30 Minuten (unverändert)

Die APK kann als Update installiert werden. Die bestehende App nicht deinstallieren, damit Ort und letzter Datenstand erhalten bleiben.

## Prüfung

- Projekt-/Ressourcenprüfung bestanden: 34 XML-Dateien, 10 Java-Dateien, 79 Ressourcen und 57 IDs.
- Geänderter Widget-Datenpfad mit Java 17 gegen Android-API-Schnittstellenstubs kompiliert.
- 5/5 Tests für positive, negative, gespeicherte, ältere und fehlende Stundentemperaturen bestanden.
- 13/13 Niederschlagsgrenztests und 10/10 Symbolzuordnungstests weiterhin bestanden.
- Sechs vollständige Stundenplätze und unveränderte 58-dp-Symbolgrößen automatisch geprüft.
- `WIDGET-VORSCHAU-2.2.png` mit 1600 × 900 Pixeln gerendert und visuell geprüft.

Ein vollständiger Android-Gradle-Build konnte lokal nicht ausgeführt werden, weil Gradle und Android SDK in der Arbeitsumgebung fehlen. Der enthaltene GitHub-Workflow baut `Wetter-WE-2.2.apk` mit Java 17, Gradle 8.11.1, Android Gradle Plugin 8.9.1 und Android SDK 35 und prüft danach Signatur und Paketdaten.
