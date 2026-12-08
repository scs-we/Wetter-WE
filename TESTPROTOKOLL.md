# Testprotokoll Wetter-WE 1.1

## Automatische Prüfungen

- XML-Syntax aller Ressourcen und des Manifests
- jede `@string`, `@color`, `@drawable`, `@layout`, `@xml`, `@style`-Referenz auf vorhandene Definition
- jede Java-`R.*`-Referenz auf vorhandene Definition
- IDs zwischen Java, Layout und Widget
- Manifest-Klassen auf vorhandene Java-Dateien
- Android-12-Anforderung `android:exported`
- Netzwerkberechtigungen
- verbotene Dimensionswerte wie `minHeight="match_parent"`
- Paketname, Version, SDK-Stufen, Workflow und Signaturdatei

Ausführen mit:

```bash
python3 tools/validate_project.py
```

## Gerätetest

1. APK auf dem Galaxy S24 installieren.
2. App öffnen und einen Ort suchen.
3. Prüfen: aktuelles Wetter, Stundenliste, 5-Tage-Liste.
4. Widget hinzufügen und prüfen, ob Ort/Temperatur erscheinen.
5. Widget antippen; die App muss sich öffnen.
6. WLAN/Mobilfunk kurz deaktivieren; zuletzt gespeicherter Widget-Stand muss sichtbar bleiben.
