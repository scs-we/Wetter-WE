# Testprotokoll Wetter-WE 1.5

## Erfolgreich geprüft

- XML-Syntax, Ressourcenverweise, Manifest-Komponenten und Java-Ressourcenverweise
- genau ein Widget-Layout, eine Widget-Konfiguration und ein Widget-Provider
- keine veralteten Parallelressourcen `widget_weather.xml` / `weather_widget_info.xml`
- RemoteViews-Whitelist: nur LinearLayout, TextView, ImageView und TextClock
- Widget-Komplexität: 64 Views, maximale Verschachtelung 5
- Java-17-Kompilierung aller sechs App-Klassen gegen Android-API-Schnittstellenstubs
- Speichern und Zurücklesen von 144 Stunden- und fünf Tageswerten
- Auswahl der aktuellen fünf Stunden
- Erzeugung der Tagesverläufe 06/12/18/00 Uhr einschließlich Mitternacht des Folgetags
- Versionsdaten 1.5 / versionCode 15
- Paketname `com.softstar.wetterwe`
- Zertifikat des enthaltenen Testschlüssels stimmt mit den APKs 1.2 und 1.3 überein
- Vorschau 1600 × 900 Pixel erfolgreich gerendert

## Im GitHub-Workflow zu prüfen

- vollständiger Android-Gradle-Build gegen SDK 35
- APK-Signaturprüfung mit `apksigner`
- Paket- und Manifestprüfung mit `aapt2`

## Noch geräteabhängig

- Start des Widgets im Cozyla-Launcher
- genaue Schrift- und Emoji-Darstellung des Launchers
- automatische Aktualisierung nach mindestens 30 Minuten
- Verhalten nach Neustart und längerer Offline-Phase
