# Wetter-WE 2.2 in das bestehende private GitHub-Repository übernehmen

1. Den aktuellen Repository-Stand vorher sichern.
2. Den **Inhalt** dieses Projektordners in das bestehende **private** Wetter-WE-Repository übernehmen.
3. Die Struktur unverändert lassen, insbesondere `.github/workflows/android.yml`, `app/`, `signing/` und `tools/`.
4. Commit-Nachricht `Wetter-WE 2.2 – Widget-Temperaturen korrigiert und sechs Stunden` verwenden.
5. Unter **Actions** den Lauf `Wetter-WE 2.2 APK` vollständig grün abwarten.
6. Das Artefakt `Wetter-WE-2.2-APK` herunterladen.
7. Die APK als Update installieren; die App vorher nicht deinstallieren, damit Ort und letzter Datenstand erhalten bleiben.
8. Im Widget kontrollieren, dass sechs Stunden mit plausiblen, unterschiedlichen Temperaturen erscheinen.

Vor dem Build kann `WIDGET-VORSCHAU-2.2.png` geprüft werden.
