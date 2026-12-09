# Wetter-WE 2.1 in das bestehende private GitHub-Repository übernehmen

1. Den aktuellen funktionierenden 2.0-Stand und das Repository vorher sichern.
2. Den **Inhalt** dieses Projektordners in das bestehende **private** Repository übernehmen.
3. Die Struktur unverändert lassen, insbesondere `.github/workflows/android.yml`, `app/`, `signing/` und `tools/`.
4. Commit-Nachricht `Wetter-WE 2.1 – Hintergrund und Tagesdetails vergrößert` verwenden.
5. Unter **Actions** den Lauf `Wetter-WE 2.1 APK` vollständig grün abwarten.
6. Das Artefakt `Wetter-WE-2.1-APK` herunterladen.
7. Die APK als Update über 2.0 installieren; die App vorher nicht deinstallieren, damit Ort und letzter Datenstand erhalten bleiben.

Vor dem Build können `WIDGET-VORSCHAU-2.1.png` und `WETTERSYMBOLE-2.1-VORSCHAU.png` geprüft werden.
