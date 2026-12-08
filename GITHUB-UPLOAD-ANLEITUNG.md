# Wetter-WE 1.5 in das bestehende GitHub-Repository übernehmen

1. ZIP entpacken.
2. Den **Inhalt** des Ordners `Wetter-WE-1.5` in das bestehende Repository hochladen.
3. Sicherstellen, dass auch `.github/workflows/android.yml` übernommen wird.
4. Prüfen, dass die alten Dateien `app/src/main/res/layout/widget_weather.xml` und `app/src/main/res/xml/weather_widget_info.xml` nicht mehr vorhanden sind.
5. Commit-Nachricht `Wetter-WE 1.5` verwenden.
6. Unter **Actions** den Lauf `Wetter-WE 1.5 APK` abwarten.
7. Das Artefakt `Wetter-WE-1.5-APK` herunterladen.

Vor der Installation zuerst `WIDGET-VORSCHAU-1.5.png` beurteilen. Die APK anschließend als Update über die bestehende Version installieren; nicht deinstallieren, damit Einstellungen erhalten bleiben.
