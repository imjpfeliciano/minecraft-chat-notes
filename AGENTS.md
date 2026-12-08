# Agent notes

## Version priority

Minecraft **1.21.11 Fabric** is the primary version. It is the one played most.

Do new behaviour there first:

- Editor and screens: `shared/mc121`
- Version module: `versions/fabric-1.21.11`
- Playtest: `./gradlew :fabric-1.21.11:runClient`

When 1.21.11 works, copy the same behaviour to 26.1, 26.2, 26.3, and 26.4:

- Screens: `shared/mc26` (one tree for all four)
- Modules: `versions/fabric-26.1`, `versions/fabric-26.2`, `versions/fabric-26.3`, `versions/fabric-26.4`
- Playtest the copy once with `./gradlew :versions:fabric-26.4:runClient`

Then copy it to 1.21.8:

- Screens: `shared/mc1218`
- Version module: `versions/fabric-1.21.8`
- Playtest: `./gradlew :fabric-1.21.8:runClient`

`shared/mc1218` is the only pre-1.21.9 tree. A click, a key, and a typed character are loose
parameters there instead of `MouseButtonEvent`, `KeyEvent`, and `CharacterEvent`; list rows
override `render` with the row box instead of `renderContent`; `textHighlight` takes four
arguments; word selection and the double-click on a row are written out, because 1.21.8 has
neither. An input change is unfinished until it has been played on that client too.

Keep version-independent logic in `core/`. It has no Minecraft imports and is covered by `./gradlew :core:test`. Do not start the 26.x screen copy until the 1.21.11 path has been played.

26.1 through 26.4 compile the same `shared/mc26` tree, but mouse, keyboard, and the render entry points differ. When a change touches any of those, playtest each client before the next. `unset JAVA_HOME` first so the Gradle daemon is Java 25.

## Formatting toolbar

The played editor is the screens, not the first sketch in `plans/Chat Notes Formatting Toolbar Plan.md`. Three agent rules hold the contract:

- `.cursor/rules/formatting-toolbar.mdc` — palette, `&e&l` order, pristine hex notes, layout, Paste, bold width
- `.cursor/rules/mc26-client-api.mdc` — official wideners, `gui.setScreen`, per-version shortcuts, 26.3 and 26.4 left click is button 1, the `Painted*` render hooks
- `.cursor/rules/mc1218-client-api.mdc` — the pre-1.21.9 input and list-row signatures `shared/mc1218` uses
