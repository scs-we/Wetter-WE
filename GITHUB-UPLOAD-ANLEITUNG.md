# GitHub-Upload Wetter-WE 1.1

1. Den bisherigen Repository-Inhalt vollständig durch den Inhalt dieses Projektordners ersetzen. Dadurch bleiben keine alten Java- oder Widget-Dateien zurück.
2. Vergewissern, dass auch `.github/workflows/android.yml` und `signing/wetter-we-test.jks` hochgeladen wurden.
3. Auf den Branch `main` committen und pushen.
4. Unter **Actions** den Workflow **Wetter-WE 1.1 APK** öffnen.
5. Nach erfolgreichem Lauf unter **Artifacts** `Wetter-WE-1.1-APK` herunterladen.

Vor dem Push kann die dependency-freie Strukturprüfung lokal gestartet werden:

```bash
python3 tools/validate_project.py
```

Die alte Test-App muss nur dann deinstalliert werden, wenn Android wegen einer früher verwendeten, abweichenden Signatur keine Aktualisierung zulässt.
