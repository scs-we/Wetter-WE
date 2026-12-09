# Wetter-WE 1.9 in das private GitHub-Repository übernehmen

1. Die ZIP-Datei entpacken.
2. Den **Inhalt** des Ordners `Wetter-WE-1.9-source` in das bestehende private Repository hochladen bzw. die vorhandenen Dateien ersetzen.
3. Prüfen, dass auch `.github/workflows/android.yml` und der private Ordner `signing` enthalten sind.
4. Commit-Nachricht `Wetter-WE 1.9 – einheitliche Tagesverlaufssymbole` verwenden.
5. Unter **Actions** den Lauf `Wetter-WE 1.9 APK` vollständig abwarten.
6. Nur bei grünem Lauf das Artefakt `Wetter-WE-1.9-APK` herunterladen.
7. Die darin enthaltene `Wetter-WE-1.9.apk` direkt über die funktionierende Version 1.8 installieren; vorher nicht deinstallieren.

Nach der Installation zuerst App-Start, gespeicherten Ort, aktuelle Werte und Widget-Aktualisierung prüfen. Danach Regen, Schnee und Gewitter im unteren Tagesverlauf vergleichen.

Der enthaltene Keystore ist privat und darf nicht in ein öffentliches Repository gelangen.
