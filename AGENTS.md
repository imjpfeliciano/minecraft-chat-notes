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

## Store listing

`media/STORE_DESCRIPTION.md` names the published jar for each Minecraft version, once in the English table and once in the Spanish table. The release workflow rewrites the version suffix on those names in the same commit that bumps `mod_version`. Leave the suffix alone when cutting a release. Actions → release → enter the version is the whole bump.

A new version module needs one new row in each table before the first release that builds it. Copy a neighbouring row. The label is what a player sees, so a jar shared by several game patches says so: the 26.1 row is `26.1, 26.1.1, 26.1.2`. The jar cell is `ChatNotes-Fabric-mc<minecraft_version>-v<current mod_version>.jar`, with `minecraft_version` from that module's `gradle.properties`. The workflow fails the release if any module's jar name is missing from the file. Later releases only replace the version suffix.

## Testing locally

Client game tests boot a real client, join a fresh flat world, and drive the screens. The sources live in `shared/gametest` and every version module compiles that same tree. Each run writes `versions/<module>/run/clientGameTest` and leaves that version's playtest library alone. `build` compiles the tests and does not launch the client. The build workflow does: on a pull request and on main it runs `runClientGameTest` for every version, under a virtual display.

| Version | Command |
|---|---|
| 1.21.11 | `./gradlew :fabric-1.21.11:runClientGameTest` |
| 26.1 | `./gradlew :versions:fabric-26.1:runClientGameTest` |
| 26.2 | `./gradlew :versions:fabric-26.2:runClientGameTest` |
| 26.3 | `./gradlew :versions:fabric-26.3:runClientGameTest` |
| 26.4 | `./gradlew :versions:fabric-26.4:runClientGameTest` |
| 1.21.8 | `./gradlew :fabric-1.21.8:runClientGameTest` |

Unset `JAVA_HOME` before the first Gradle command. The wrapper pins the daemon to Java 25 in `gradle/gradle-daemon-jvm.properties` and downloads that JDK on a fresh machine. A `JAVA_HOME` that points at Java 21 stops the 26.x clients before the game starts.

Version-independent logic, with no Minecraft on the classpath:

```bash
./gradlew :core:test
```

Dev clients:

| Version | Command | Screen tree |
|---|---|---|
| 1.21.11 | `./gradlew :fabric-1.21.11:runClient` | `shared/mc121` |
| 26.1 | `./gradlew :versions:fabric-26.1:runClient` | `shared/mc26` |
| 26.2 | `./gradlew :versions:fabric-26.2:runClient` | `shared/mc26` |
| 26.3 | `./gradlew :versions:fabric-26.3:runClient` | `shared/mc26` |
| 26.4 | `./gradlew :versions:fabric-26.4:runClient` | `shared/mc26` |
| 1.21.8 | `./gradlew :fabric-1.21.8:runClient` | `shared/mc1218` |

1.21.8 and 1.21.11 are included builds, so their tasks have no `:versions:` prefix. 26.1 through 26.4 are subprojects of the root build.

Which clients to play:

- A behaviour change starts on 1.21.11. Play that client until it works, then play 26.4 for the `shared/mc26` copy, then play 1.21.8.
- A change to mouse, keyboard, rendering, or opening a screen also needs 26.1, 26.2, and 26.3. Those four compile one screen tree, and their input and render entry points differ. Play each client before the next.
- An input change stays unfinished until 1.21.8 has been played. That client is the only pre-1.21.9 tree.

In the client, create or open a world and press **K** (Controls → Miscellaneous). The title screen ignores the key. An empty library seeds one demo note. Walk the list, search, groups, the editor, Copy, and Use. Use opens chat with the stored text filled in and leaves the message unsent. Double-click a row and confirm it does the same.

Each client writes its game directory to `versions/<module>/run/`, including `config/chatnotes/notes.json`. Those directories are git-ignored, and each version keeps its own library.

## Formatting toolbar

The played editor is the screens, not the first sketch in `plans/Chat Notes Formatting Toolbar Plan.md`. Three agent rules hold the contract:

- `.cursor/rules/formatting-toolbar.mdc` — palette, `&e&l` order, pristine hex notes, layout, Paste, bold width
- `.cursor/rules/mc26-client-api.mdc` — official wideners, `gui.setScreen`, per-version shortcuts, 26.3 and 26.4 left click is button 1, the `Painted*` render hooks
- `.cursor/rules/mc1218-client-api.mdc` — the pre-1.21.9 input and list-row signatures `shared/mc1218` uses
