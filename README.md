# AnvilOrder für Minecraft 26.4

## Installation
- Minecraft Java Edition 26.4
- Fabric Loader 0.20.1 oder neuer
- Fabric API 0.169.2+26.4 (passend zu Minecraft 26.4)
- Java 25 oder neuer

Die Datei `anvilorder-1.0.2+26.4.jar` zusammen mit Fabric API in den `mods`-Ordner legen. Die alte AnvilOrder-JAR ersetzen. Der Mod läuft auf dem Client.

## Änderungen
- Minecraft-Zielversion auf 26.4 aktualisiert, einschließlich Test-Mod.
- Fabric Loader auf 0.20.1 und Fabric API auf 0.169.2+26.4 aktualisiert.
- Loom auf 1.19.7 und Gradle auf 9.8.2 aktualisiert (Loom 1.17.x kann die 26.4-Metadaten nicht lesen).
- Anpassung an die neue Render-API: `extractRenderState` und `extractBackground` erhalten keine Mausposition und kein Delta mehr (Mausposition über `GuiGraphicsExtractor.mouseX()/mouseY()`); Sichtbarkeit von Widgets über `setVisible`/`isVisible`. Der Anvil-Mixin wurde entsprechend angepasst.

## Prüfung
`gradlew build` und `gradlew runClientGameTest` mit Java 25 erfolgreich.
8 Unit-Tests erfolgreich. Clienttest: Amboss-Mixin (echter `AnvilScreen`), Verzauberungsauswahl, Sweeping-Edge-Levelregler und Scrollleisten-Eingabe erfolgreich.

Die Verzauberungsdaten (Kosten, maximale Level, Ausschlussgruppen) wurden für 26.4 nicht erneut mit Vanilla verglichen. Kein umfassender Test mit anderen Mods oder auf Multiplayer-Servern.

## Quellen
- https://meta.fabricmc.net/v2/versions/loader/26.4
- https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/maven-metadata.xml
- https://maven.fabricmc.net/net/fabricmc/fabric-loom/maven-metadata.xml
- https://piston-meta.mojang.com/mc/game/version_manifest_v2.json

Der Quellcode basiert auf DUzzL/AnvilOrder.
