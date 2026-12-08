# VORTEX MOD – 1.21.11 (Fabric) mit einstellbarer Item-Größe

Portierung der Mod **VORTEX MOD** von Noryea (CC0-1.0) von 1.21.4 auf **Minecraft 1.21.11**,
dazu neu: Größe von Items auf dem Boden einstellbar, mit eigenem Menü.

## Bauen (Windows)

Voraussetzungen: JDK 21, Internet (Gradle lädt Minecraft + Fabric).

1. Gradle-Wrapper erzeugen (einmalig). Entweder
   - `gradle wrapper --gradle-version 9.2.1` (falls Gradle installiert ist), oder
   - auf https://fabricmc.net/develop/template/ ein Template für 1.21.11 erzeugen und den Ordner
     `gradle/` sowie `gradlew` / `gradlew.bat` hierher kopieren.
2. `gradlew.bat build`
3. Fertige Mod: `build/libs/vortex_mod-fabric-1.2.0+1.21.11.jar` (nicht die `-sources.jar`)

Zum Testen im Spiel: `gradlew.bat runClient`

Laufzeit-Voraussetzungen im Spiel: Fabric Loader >= 0.18.1 und **Fabric API**.
Mod Menu ist optional (zeigt dann den Konfigurieren-Knopf).

## Menü öffnen

- Taste **K** (Steuerung -> VORTEX MOD, frei belegbar)
- Befehl `/vortex_mod`
- Mod Menu -> VORTEX MOD -> Konfigurieren

## Was das Menü kann

- Live-Vorschau mit drei Beispiel-Items auf einem Boden-Streifen
- Globale Item-Größe 10-400 % (100 % genau in der Mitte, 5-%-Schritte) + Schnellwahl 25/50/100/150/200 %
- Die vier alten Schalter: VORTEX MOD an/aus, Schatten, Seitenflächen, 3D-Modelle
- "Einzelne Item-Größen": pro Item-Typ eine eigene Größe (überschreibt die globale), z. B. Bruchstein
  oder Zombiefleisch auf 50 %. Items per Suche (Name oder ID) oder "Item in der Hand" hinzufügen.
- Schatten wachsen/schrumpfen mit dem Item mit

Config: `.minecraft/config/vortex_mod.json` (die vier alten Schalter werden aus der alten
MidnightLib-Config übernommen). MidnightLib wird nicht mehr gebraucht.

## Technisches (falls etwas nicht startet)

Ich konnte das Projekt nicht gegen das echte Minecraft bauen, nur gegen eigene Stubs prüfen.
Die Mixin-Ziele sind aus den Yarn-1.21.11-Javadocs übernommen. Wenn der Build oder Start
meckert, sind das die Stellen zum Prüfen:

- `ItemEntityRendererMixin` – Wrap um `ItemEntityRenderer.render(MatrixStack, OrderedRenderCommandQueue, int, ItemStackEntityRenderState, Random, Box)`
  (macht Billboard + Größe), `Camera.getRotation()`, `MatrixStack.multiply(...)`
- `ItemRenderStateMixin` – Inject in `ItemRenderState.render(...)` (entfernt Seitenflächen flacher Items)
- `EntityRendererMixin` – `getShadowRadius`
- GUI: `Screen.addDrawable`, `clearAndInit`, `DrawContext.getMatrices()` (Matrix3x2fStack)
- `gradle.properties`: Versionen von Loader/Fabric API/Mod Menu, falls Gradle eine nicht findet

Der komplette Fehlertext (Build) oder `latest.log` (Start) reicht, um es schnell zu fixen.

## Bauen (JAR erstellen)
1. JDK 21 + Gradle installieren (oder Projekt in IntelliJ oeffnen) und `build.bat` bzw. `gradle build` ausfuehren.
2. Die Mod liegt danach in `build/libs/vortex_mod-1.7.0+1.21.11.jar` (NICHT die `-sources.jar`).
3. Alternativ: Projekt auf GitHub hochladen, der Workflow in `.github/workflows/build.yml` baut die JAR automatisch (Reiter Actions -> Artifacts).
