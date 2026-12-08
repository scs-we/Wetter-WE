# Stabiler Test-Signaturschlüssel

`wetter-we-test.jks` signiert Debug- und Release-Builds dieses Testprojekts mit demselben Schlüssel. Dadurch können spätere Wetter-WE-Builds, die **denselben Paketnamen und diese Datei** verwenden, als Update installiert werden.

- Alias: `wetter-we-test`
- Keystore-/Schlüsselkennwort: `wetterwe-test-only`
- Erwarteter SHA-256-Fingerabdruck: siehe `CERTIFICATE_SHA256.txt`

## Wichtig

Dieser Schlüssel liegt absichtlich im Quellprojekt, damit die APK-Erstellung über einen neuen GitHub-Actions-Runner reproduzierbar bleibt. Er ist nur für die private Test-App gedacht und **nicht** für eine Veröffentlichung im Play Store. Das Repository sollte privat sein. Schlüsseldatei und Kennwort dürfen in künftigen Versionen nicht geändert werden.
