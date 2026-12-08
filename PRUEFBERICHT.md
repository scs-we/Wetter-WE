# Prüfbericht Wetter-WE 1.1

## Behobene Ursachen

1. Die Ressourcen `white_18` und `white_90` sind definiert.
2. Die Ressourcen `weather_icon_description`, `test_forecast_short` und `test_temperature` sind definiert.
3. Alle XML- und Java-Ressourcenverweise wurden projektweit gegen die vorhandenen Definitionen geprüft.
4. Ungültige Dimensionswerte wie `android:minHeight="match_parent"` werden vom Prüfer abgefangen.
5. Das Widget hält die Broadcast-Laufzeit bei seiner asynchronen Aktualisierung mit `goAsync()` offen.
6. Der 24-Stunden-Verlauf beginnt bei der aktuellen Stunde statt um Mitternacht.
7. Java-Quellen werden ausdrücklich als UTF-8 kompiliert.
8. Der Workflow prüft das Projekt vor dem Android-Build und verifiziert danach APK-Signatur, Paketname, Start-Activity und Widget-Metadaten.

## Durchgeführte Prüfungen

- 11 XML-Dateien erfolgreich geparst
- 6 Java-Dateien streng gegen Android-API-Stubs kompiliert (`javac -Xlint:all -Werror`)
- 38 Android-Ressourcen und 16 IDs abgeglichen
- Funktionsprüfungen der Wettercode-, Symbol- und Temperaturformatierung
- Workflow als YAML eingelesen und alle neun Schritte kontrolliert
- Test-Signaturschlüssel mit `keytool` geprüft
- ZIP-Integrität und SHA-256-Prüfsumme werden bei der Paketierung kontrolliert

## Grenze der lokalen Prüfung

In dieser Ausführungsumgebung sind Android SDK, AAPT2 und Gradle nicht installiert und externe Binärdownloads sind gesperrt. Deshalb kann hier kein echter APK-Build ausgeführt werden. Der beigefügte GitHub-Workflow führt genau diesen letzten Build mit Android SDK 35 und Gradle 8.13 aus. Anders als zuvor stoppt der Workflow bereits vor Gradle, falls eine Ressource oder Projektdatei fehlt.
