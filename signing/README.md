# Stabiler Test-Signaturschlüssel

`wetter-we-test.jks` signiert Debug- und Release-Builds dieses Testprojekts mit demselben Schlüssel. Dadurch können spätere Wetter-WE-Builds, die denselben Paketnamen und diese Datei verwenden, als Update installiert werden.

- Alias: `wetter-we-test`
- Kennwort: `wetterwe-test-only`
- Zertifikat-SHA-256: siehe `CERTIFICATE_SHA256.txt`

## Wichtig

Dieser Schlüssel liegt absichtlich im Quellprojekt, damit die private Test-APK über einen neuen GitHub-Actions-Runner reproduzierbar bleibt. Er ist nicht für eine Veröffentlichung im Play Store bestimmt. Das Repository sollte privat sein; Schlüsseldatei und Kennwort dürfen für updatefähige Testversionen nicht geändert werden.
