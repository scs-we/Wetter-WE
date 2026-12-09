# Testprotokoll Wetter-WE 2.1

Erfolgreich ausgeführt:

- 34 XML-Dateien, 9 Java-Dateien, 79 Ressourcen und 54 IDs strukturell geprüft
- 9/9 App-Java-Quellen mit Java 17 gegen Android/API-Schnittstellenstubs kompiliert
- 13/13 Grenzwerttests für Regen und Schnee bestanden
- 10/10 direkte Zuordnungstests für Regen-/Schnee-Symbole und Gewitter bestanden
- 6/6 Niederschlagsgrafiken als 256 × 256 RGBA geprüft
- je Wetterart genau 1, 2 und 3 Niederschlagsreihen automatisch erkannt
- Datenpfade `current` und `hourly` für `rain` und `snowfall` geprüft
- die Übergabe der tatsächlichen Niederschlagswerte an alle vier 06/12/18/00-Uhr-Punkte geprüft
- Detailgeometrie geprüft: vier 60-px-Spalten, Symbolbreite höchstens 58 px, getrennte Zeit-/Symbol-/Temperaturbänder
- RemoteViews: 64 Views, Tiefe 5, ausschließlich unterstützte Klassen
- GitHub-Actions-YAML geparst; separater Pillow-Schritt vorhanden
- Vorschau 1600 × 900 gerendert und visuell auf Überlappungen kontrolliert
- Version: 2.1 (`versionCode 21`), Paket: `com.softstar.wetterwe`
- Schlüsselzertifikat gegen die bereitgestellte Wetter-WE-2.0-APK geprüft: identischer SHA-256-Fingerabdruck

Nicht ausgeführt:

- vollständiger Android-Gradle-Build und APK-Erzeugung, weil Gradle/Android SDK lokal fehlen und die offiziellen Downloads durch die Sandbox blockiert wurden
- Installation und Laufzeittest auf dem Cozyla-Zielgerät

Der enthaltene GitHub-Workflow führt die ausstehenden Build-, Signatur- und Paketprüfungen aus.
