# Stabiler Test-Signaturschlüssel

`wetter-we-test.jks` signiert Debug- und Release-Builds dieses Testprojekts mit demselben Schlüssel. Dadurch können spätere Wetter-WE-Builds mit identischem Paketnamen und unveränderter Schlüsseldatei als Update installiert werden.

- Alias: `wetter-we-test`
- Store-Kennwort: `wetterwe-test-only`
- Schlüssel-Kennwort: `wetterwe-test-only`
- Erwarteter Zertifikat-SHA-256-Fingerabdruck: siehe `CERTIFICATE_SHA256.txt`

## Wichtig

Dieser Schlüssel liegt absichtlich im Quellprojekt, damit die APK-Erstellung auf einem neuen GitHub-Actions-Runner reproduzierbar bleibt. Er ist ausschließlich für die private Test-App bestimmt und nicht für eine Veröffentlichung im Play Store. Das Repository sollte privat bleiben; Schlüsseldatei und Zugangsdaten dürfen in künftigen Testversionen nicht geändert werden.
