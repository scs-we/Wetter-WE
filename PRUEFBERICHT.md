# Prüfbericht Wetter-WE 2.2

## Ergebnis

| Prüfung | Ergebnis |
|---|---:|
| Projektstruktur und Ressourcen | bestanden |
| geänderter Widget-Datenpfad | mit Java 17 gegen API-Schnittstellenstubs kompiliert |
| Widget-Temperaturfälle | 5/5 bestanden |
| Stundenplätze | 6/6 vollständig |
| Symbolgröße im Stundenverlauf | 58 × 58 dp, unverändert |
| Intensitäts-/Grenzwerttests | 13/13 bestanden |
| direkte Symbolzuordnung | 10/10 bestanden |
| Widget-Views | 68 |
| Verschachtelung | 5 |
| nicht RemoteViews-sichere Klassen | 0 |
| vollständiger Android-Build | lokal ausstehend |

## Gezielte Korrektur

Die App erhält die stündlichen Open-Meteo-Temperaturen weiterhin unverändert als `double`. Zusätzlich speichert `WeatherStore` für das Widget bereits gerundete Anzeigetexte. `WetterWidgetProvider` verwendet diese Texte direkt und fällt nur für vorhandene ältere Daten auf die bisherige Liste zurück. Damit ist die fehleranfällige erneute Gleitkomma-Konvertierung aus dem normalen Widget-Pfad entfernt, ohne App-Anzeige, API-Abfrage oder andere Prognosebereiche zu ändern.

Der Stundenbereich enthält nun sechs gleich gewichtete Karten. Die bisherigen Textgrößen, Kartenstile und 58-dp-Symbole wurden beibehalten.

## Update und Signierung

`versionCode` wurde von 21 auf 22 erhöht; Paketname und Schlüssel blieben unverändert.

## Einschränkung

Eine APK wurde lokal nicht erzeugt. Der enthaltene GitHub-Workflow baut mit SDK 35 und prüft die APK mit `apksigner` und `aapt2`. Der Laufzeitnachweis auf dem Cozyla-Gerät bleibt nach Installation der erzeugten APK erforderlich.
