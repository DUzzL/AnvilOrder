# AnvilOrder für Minecraft 26.4 und 26.4.1

## Installation
- Minecraft Java Edition 26.4 oder 26.4.1
- Fabric Loader 0.20.1 oder neuer
- Fabric API passend zur Minecraft-Version (0.170.0+26.4.1 für 26.4.1)
- Java 25 oder neuer

Die Datei `anvilorder-1.0.4+26.4.1.jar` zusammen mit Fabric API in den `mods`-Ordner legen. Die alte AnvilOrder-JAR ersetzen. Der Mod läuft auf dem Client.

## Änderungen
### 1.0.4+26.4.1
- Behoben: Im Amboss wurden Items neben den Slots angezeigt und Klicks landeten an der falschen Stelle. Seit Minecraft 26.4 sind Slots eigene Widgets mit fester Position; sie folgen jetzt der nach links verschobenen Amboss-GUI.

### 1.0.3+26.4.1
- Läuft jetzt auf Minecraft 26.4 und 26.4.1 (`"minecraft": "~26.4"`). Version 1.0.2+26.4 verlangte exakt 26.4 und wurde von Fabric Loader auf 26.4.1 abgelehnt.
- Gebaut gegen Minecraft 26.4.1 und Fabric API 0.170.0+26.4.1. Der Code ist unverändert.

## Prüfung
`gradlew build` und `gradlew runClientGameTest` mit Java 25 gegen Minecraft 26.4.1 erfolgreich.
8 Unit-Tests erfolgreich. Clienttest: Amboss-Mixin (echter `AnvilScreen`, Slot-Positionen passend zur verschobenen GUI), Verzauberungsauswahl, Sweeping-Edge-Levelregler und Scrollleisten-Eingabe erfolgreich.

Die Verzauberungsdaten (Kosten, maximale Level, Ausschlussgruppen) wurden für 26.4.1 nicht erneut mit Vanilla verglichen. Kein umfassender Test mit anderen Mods oder auf Multiplayer-Servern.

## Quellen
- https://meta.fabricmc.net/v2/versions/loader/26.4.1
- https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/maven-metadata.xml
- https://piston-meta.mojang.com/mc/game/version_manifest_v2.json

Der Quellcode basiert auf DUzzL/AnvilOrder.
