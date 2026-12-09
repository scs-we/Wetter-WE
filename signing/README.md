# Stabiler Test-Signaturschlüssel

`wetter-we-test.jks` signiert Debug- und Release-Builds dieses privaten Testprojekts mit demselben Zertifikat wie die geprüften APKs 1.2, 1.3, 1.5 und 1.8. Paketname und Schlüssel müssen für updatefähige Folgeversionen unverändert bleiben.

- Alias: `wetter-we-test`
- Store-/Key-Kennwort: `wetterwe-test-only`
- Zertifikat SHA-256: `B1:B2:3D:12:45:91:3B:F1:01:53:96:5E:D3:24:92:4E:C0:B3:D9:21:0C:0A:51:4F:AC:48:1F:BC:43:DB:35:4D`

## Wichtig

Der Schlüssel liegt absichtlich im Quellprojekt, damit der private GitHub-Actions-Build reproduzierbar bleibt. Er ist ausschließlich für diese private Test-App bestimmt und darf nicht für eine öffentliche Play-Store-Veröffentlichung verwendet werden. Das Repository muss privat bleiben; Schlüsseldatei, Alias und Kennwörter dürfen in künftigen Versionen nicht geändert werden.
