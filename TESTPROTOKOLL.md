# Testprotokoll Wetter-WE 2.2

Erfolgreich ausgeführt:

- 34 XML-Dateien, 10 Java-Dateien, 79 Ressourcen und 57 IDs strukturell geprüft
- geänderter Widget-Datenpfad mit Java 17 gegen Android/API-Schnittstellenstubs kompiliert
- 5/5 Tests der Widget-Temperaturanzeige bestanden
- sechs vollständige Stundenplätze erkannt
- alle sechs Stundensymbole weiterhin 58 × 58 dp
- 13/13 Grenzwerttests für Regen und Schnee bestanden
- 10/10 direkte Zuordnungstests für Regen-/Schnee-Symbole und Gewitter bestanden
- 6/6 Niederschlagsgrafiken als 256 × 256 RGBA geprüft
- RemoteViews: 68 Views, Tiefe 5, ausschließlich unterstützte Klassen
- Vorschau 1600 × 900 gerendert und visuell auf Überlappungen kontrolliert
- Version: 2.2 (`versionCode 22`), Paket: `com.softstar.wetterwe`

Nicht ausgeführt:

- vollständiger Android-Gradle-Build und APK-Erzeugung, weil Gradle und Android SDK lokal fehlen
- Installation und Laufzeittest auf dem Cozyla-Zielgerät

Der enthaltene GitHub-Workflow führt Build, Signatur- und Paketprüfungen aus.
