# Geräte-Testprotokoll Wetter-WE 2.0

Nur mit einer APK aus einem vollständig grünen GitHub-Actions-Lauf testen.

## A. Build-Artefakt

- [ ] Workflow `Wetter-WE 2.0 APK` vollständig grün
- [ ] Artefakt heißt `Wetter-WE-2.0-APK`
- [ ] `apksigner verify` im Workflow erfolgreich
- [ ] `aapt2 dump badging` zeigt Paket `com.softstar.wetterwe`, Version 2.0 / Code 20

## B. Update

- [ ] Funktionierende 1.8 vorher nicht deinstalliert
- [ ] 2.0 lässt sich als Update installieren (kein Signatur-/Downgradefehler)
- [ ] Gespeicherter Ort bleibt erhalten

## C. App

- [ ] App startet ohne Absturz
- [ ] Ortssuche findet mindestens zwei Testorte
- [ ] aktuelle Werte, 24-Stunden-Liste und 5-Tage-Liste erscheinen
- [ ] Regen dunkel/blau, Schnee hell/weiß und auch klein eindeutig unterscheidbar
- [ ] 1/2/3 Reihen entsprechen leichten/mäßigen/starken Testdaten

## D. Widget

- [ ] vorhandenes Widget startet nach Update
- [ ] Widget notfalls einmal entfernen/neu hinzufügen und erneut prüfen
- [ ] Kopf/Stunden/Tage behalten die bekannten Proportionen 22/25/53
- [ ] Schriftgrößen entsprechen 1.8
- [ ] Hintergrund ist über die Fläche gleichmäßig dunkelblau; kein heller rechter Bereich
- [ ] aktuelle, Stunden-, Tages- und 06/12/18/00-Symbole sind sichtbar
- [ ] Gewitter zeigt weiterhin den Blitz

## E. Aktualisierung

- [ ] App-Suche aktualisiert das Widget sofort
- [ ] automatische Widget-Aktualisierung nach mindestens 30 Minuten sichtbar
- [ ] nach Neustart bleiben Ort und letzter erfolgreicher Datenstand sichtbar
- [ ] bei vorübergehendem Netzwerkfehler verschwinden bestehende Werte nicht
