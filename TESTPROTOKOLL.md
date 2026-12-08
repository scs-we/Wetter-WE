# Testprotokoll Wetter-WE 1.1

## Automatische Prüfungen

Der GitHub-Actions-Lauf führt aus:

- statische Prüfung aller erforderlichen Projektdateien
- XML-Validierung aller Ressourcen
- Prüfung von Paketname, `versionCode` und `versionName`
- Prüfung auf den früheren `minHeight="match_parent"`-Fehler
- sauberer Debug-APK-Build mit Android SDK 36 und Java 17
- APK-Signaturprüfung
- Vergleich des Zertifikat-Fingerabdrucks mit `signing/CERTIFICATE_SHA256.txt`
- Kontrolle von Paketname, Label und Start-Activity über `aapt2`

## Gerätetest auf dem Galaxy S24

- [ ] APK über die vorhandene Wetter-WE 1.0 installieren
- [ ] Installation wird als Aktualisierung angeboten
- [ ] App startet ohne Absturz
- [ ] München wird beim ersten Start live geladen
- [ ] eigener Ort lässt sich suchen und bleibt nach Neustart gespeichert
- [ ] 24 Stunden sind horizontal scrollbar
- [ ] genau fünf Tage werden angezeigt
- [ ] manuelle Aktualisierung funktioniert
- [ ] Widget bleibt vorhanden oder lässt sich neu platzieren
- [ ] Widget zeigt denselben gewählten Ort
- [ ] Widget-Aktualisierung über `↻` funktioniert
- [ ] Antippen des Widgets öffnet die App
- [ ] bei deaktiviertem Internet erscheint eine verständliche Meldung
- [ ] Widget zeigt bei Netzwerkfehler den letzten erfolgreichen Stand

## Cozyla

Version 1.1 ist funktional, aber noch nicht speziell für das 15,6-Zoll-Cozyla gestaltet. Für diesen Zwischentest nur prüfen:

- [ ] App startet
- [ ] Widget kann platziert und skaliert werden
- [ ] Live-Daten werden angezeigt
