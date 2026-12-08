# Wetter-WE 1.9 in das bestehende GitHub-Repository übernehmen

1. ZIP entpacken.
2. Den **Inhalt** des Ordners `Wetter-WE-1.9-source` in das bestehende Repository hochladen.
3. Sicherstellen, dass auch `.github/workflows/android.yml` übernommen wird.
4. Prüfen, dass die alten Dateien `app/src/main/res/layout/widget_weather.xml` und `app/src/main/res/xml/weather_widget_info.xml` nicht vorhanden sind.
5. Commit-Nachricht `Wetter-WE 1.9 – einheitliche Symbole im Tagesverlauf` verwenden.
6. Unter **Actions** den Lauf `Wetter-WE 1.9 APK` abwarten.
7. Nur wenn der Lauf vollständig grün ist, das Artefakt `Wetter-WE-1.9-APK` herunterladen.
8. Die erzeugte `Wetter-WE-1.9.apk` direkt über die funktionierende Originalversion 1.8 installieren; vorher nicht deinstallieren.

Der Workflow bricht ab, wenn Zertifikat, Paketname, Versionscode oder Versionsname nicht den geprüften Sollwerten entsprechen. Nach der Installation zuerst App-Start, gespeicherten Ort, Wetterwerte und die unteren Tagesverlauf-Symbole kontrollieren.
