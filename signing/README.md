# Stabiler Test-Signaturschlüssel

`wetter-we-test.jks` signiert Debug- und Release-Builds dieses privaten Testprojekts mit demselben Schlüssel. Dadurch können spätere Wetter-WE-Builds mit demselben Paketnamen als Update installiert werden.

- Alias: `wetter-we-test`
- Keystore- und Schlüsselkennwort: `wetterwe-test-only`
- Zertifikat SHA-256: `b1b23d1245913bf10153965ed324924ec0b3d9210c0a514fac481fbc43db354d`

Der GitHub-Actions-Workflow berechnet den Fingerabdruck vor jedem Build neu und vergleicht ihn mit `CERTIFICATE_SHA256.txt`.

## Wichtig

Dieser Schlüssel liegt absichtlich im Quellprojekt, damit die APK-Erstellung über einen neuen GitHub-Actions-Runner reproduzierbar bleibt. Er ist nur für die private Test-App gedacht und nicht für eine Veröffentlichung im Play Store. Das Repository sollte privat bleiben. Schlüsseldatei, Alias und Kennwörter dürfen in künftigen Testversionen nicht geändert werden.
