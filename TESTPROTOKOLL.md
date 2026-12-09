# Testprotokoll Wetter-WE 2.0

Erfolgreich ausgeführt:

- XML-, Manifest-, Ressourcen- und ID-Prüfung
- 9/9 Java-Quellen gegen Android/API-Stubs kompiliert
- 13/13 Grenzwerttests für Regen und Schnee
- 6/6 Niederschlagsgrafiken als 256 × 256 RGBA geprüft
- automatische Erkennung von genau 1, 2 und 3 Niederschlagsreihen
- Datenpfade `current` und `hourly` für `rain` und `snowfall` geprüft
- Zuordnung in aktuellem Wetter, Stundenkarten, Tageskarten und Detailverlauf geprüft
- RemoteViews: 64 Views, Tiefe 5, nur unterstützte Klassen
- Version: 2.0 (`versionCode 20`)
- Paket: `com.softstar.wetterwe`
- GitHub-Actions-Workflow für Android SDK 35 vorhanden

Ausstehend: vollständiger Android-Gradle-Build und Installationstest auf dem Zielgerät. Diese Schritte führt der enthaltene GitHub-Workflow beziehungsweise das Cozyla-Gerät aus.
