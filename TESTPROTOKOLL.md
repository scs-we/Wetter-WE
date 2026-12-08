# Testprotokoll Wetter-WE 1.1

## Automatische Projektprüfung

`python3 tools/validate_project.py` prüft unter anderem:

- XML-Syntax aller Ressourcen und des Manifests
- jede XML- und Java-Ressourcenreferenz
- eindeutige IDs und übereinstimmende Java-Pakete/Pfade
- Manifest-Klassen und `android:exported`
- Internet- und Netzwerkberechtigungen
- zulässige Dimensionswerte
- Paketname, Version, SDK-Stufen, Java 17, Signatur und Workflow
- genau ein Widget-Layout und genau eine Widget-Provider-Konfiguration
- Forecast-IDs für fünf Stunden und fünf Tage

## GitHub-Actions-Build

Der Workflow führt in dieser Reihenfolge aus:

1. Projektvorprüfung
2. `:app:lintDebug`
3. `:app:assembleDebug`
4. Signaturprüfung mit `apksigner`
5. APK-Metadatenprüfung mit `aapt2`
6. Upload des APK-Artefakts

## Empfohlener Gerätetest

1. APK auf einem Android-Gerät installieren und die App öffnen.
2. Einen Ort suchen; aktuelles Wetter, Stundenliste und 5-Tage-Liste prüfen.
3. Das Widget hinzufügen und auf ausreichende Höhe ziehen.
4. Prüfen: Ort, aktuelles Wetter, fünf Stunden und fünf Tageszeilen werden angezeigt.
5. Widget antippen; die App muss sich öffnen.
6. Eine neue Stadt in der App laden; das Widget muss danach denselben Ort zeigen.
7. Netzwerk deaktivieren und Widget aktualisieren lassen; der letzte erfolgreiche Stand muss sichtbar bleiben.
