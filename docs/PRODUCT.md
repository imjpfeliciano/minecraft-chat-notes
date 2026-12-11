# Chat Notes

This file is the whole brief. An agent can start from it alone: what the mod is, what it already does, where the code lives, which rules a change has to keep, and how to build and playtest. Do not treat `plans/` as the current editor. Those files are earlier sketches. The played editor is the screens described below.

## What it is

**Chat Notes** is a client-only Fabric mod. It is a personal library of chat snippets — shop ads, kit prices, announcements, greetings — usually written with server-style `&` colour codes.

The player opens the library in-game, picks a note, and either copies the exact text or drops it into the chat box already filled in. They still press Enter themselves. The mod never sends a message.

It does not need to be installed on a server. It never talks to the network. It never uses mixins. Vanilla chat does not colour `&` codes; the server's chat plugin does that after the player sends.

Supported clients, one jar each:

| Minecraft | Module | Jar name pattern |
| --- | --- | --- |
| **1.21.8** | `versions/fabric-1.21.8` (included build) | `ChatNotes-Fabric-mc1.21.8-v<mod_version>.jar` |
| **1.21.11** (played most) | `versions/fabric-1.21.11` (included build) | `ChatNotes-Fabric-mc1.21.11-v<mod_version>.jar` |
| **26.1**, including 26.1.1 and 26.1.2 | `versions/fabric-26.1` | `ChatNotes-Fabric-mc26.1-v<mod_version>.jar` |
| **26.2** | `versions/fabric-26.2` | `ChatNotes-Fabric-mc26.2-v<mod_version>.jar` |
| **26.3** | `versions/fabric-26.3` | `ChatNotes-Fabric-mc26.3-v<mod_version>.jar` |
| **26.4** | `versions/fabric-26.4` | `ChatNotes-Fabric-mc26.4-v<mod_version>.jar` |

One jar does not cover every version. `mod_version` lives in the root `gradle.properties`.

## Who it is for

A player who reuses the same coloured chat lines on multiplayer servers. They already have the text, often pasted from a generator or an old message. They want it stored once, found quickly, and placed into chat without the mod rewriting it or sending it.

They are not looking for a general notes app, a chat client, or a way to colour vanilla chat.

## How a session works

1. Fabric loads the client mod and calls `ChatNotesClient.onInitializeClient()`.
2. `FabricChatNotes` opens `config/chatnotes/notes.json` through `NoteStore`. If the file is missing, the library is empty. If it is empty, one demo note is seeded: title `Demo kit ad`, text `&lVENDO &e&lKIT ZEUS &a&l550K`.
3. In a world, the player presses **K** (rebindable: "Open Chat Notes"). The tick listener sees the key only when a player exists, so the title screen does nothing.
4. The notes screen shows search, a group filter, and the list.
5. **Use** (or double-click a row) opens `new ChatScreen(note.text(), false)`. Nothing is sent.
6. **Copy** puts the exact stored text on the system clipboard via `Minecraft.keyboardHandler` and shows "Copied to clipboard".
7. **Add** / **Edit** opens the editor. Nothing is written until **Save**.
8. **Delete** opens a confirm screen, then removes the note.

## Features that exist today

### Library

- Add, edit, and delete notes. Delete is confirmed and cannot be undone.
- Optional title. The list shows the title, or the message text when the title is blank.
- Manual order. Move up and move down. Reorder is disabled while a search query is active. With a group filter (or Ungrouped) selected, a note moves past the next note of that view, and notes the view hides keep their places.
- Search matches title or message text, case-insensitive. The search field max length is 128. It is not focused on open, so the empty hint stays visible.
- A character counter. **256** (`NoteRules.SOFT_LIMIT`) is a soft limit: the count turns red past it, and Save still works. There is no hard cap.
- Save requires a non-blank message after line-break collapsing. A title alone is not enough.

### Groups

- Single-level folders. A note belongs to one group or to none.
- The list filter cycles through all notes, ungrouped notes, and each group.
- The current filter can be saved as the default for the next time the screen opens. Store values: `null` = all, `""` = ungrouped, otherwise a group id. The UI uses sentinels `__all__` and `__ungrouped__` (`GroupFilter`). A default that points at a deleted group falls back to all notes.
- Creating a note while a real group is selected starts that note in that group. Editing keeps the note's own group.
- Groups can be added, renamed, reordered, and deleted. Deleting a group offers two choices: keep its notes (they become ungrouped) or delete the notes with the group.
- Each group gets a stable accent colour from its id (`GroupAccent`), used as a row badge. Six colours, hashed from the id.

### Editor and formatting

The played editor is `AbstractNoteEditScreen` in both `shared/mc121` and `shared/mc26`.

- Title field about 75% of the width, group button about 25%.
- **Input** and **Output** sit side by side, each about three lines tall. Input is the plain message you select and style. Output is the `&` string that Copy and Use will use. The output caption says this is the message added to the chat box. Enter does not insert a newline.
- Style buttons above the swatches: bold, italic, underline, strikethrough, obfuscated, reset.
- Two rows of eight swatches: the 16 vanilla chat colours (`&0`–`&9`, `&a`–`&f`). Swatches are drawn and hit-tested in `mouseClicked` before `super`. They are not widgets.
- **Paste**, **Save**, and **Cancel** are equal columns at `height - 28`. Keep Paste.
- The Paste button parses the clipboard through `FormattedDocument.paste`. A key paste into a focused field inserts the characters as typed. `NoteRules.paste` (blank field is replaced, otherwise the clipboard is appended after a space) is covered by tests and is not what the editor button calls.
- Caret, click, selection, and wrapping use styled widths (`LineWrap`, `TextMeasurer`). Bold is one pixel wider, so a bold line wraps onto the next row before the field clips it. Words break on whitespace only.
- Double-click selects a word. Triple-click, Ctrl+A, and Cmd+A select all.
- A shortcut-modified character event must not insert that character.
- Ignore a preedit whose text equals the clipboard (`ClipboardPreedit`). Leave any other macOS suggestion alone.

`FormattedDocument` is the editor model. Indexes are offsets into `plain()`, not into the code string. `setValue` jumps the caret to the end, so a style-only update must not call it.

Palette and serializer:

- Colours: `TextFormat` black through white, codes `0-9a-f`. Decorations: bold `&l`, italic `&o`, underline `&n`, strikethrough `&m`, obfuscated `&k`, reset `&r`.
- A colour code resets decorations inside `AmpersandParser`, so the serializer writes the colour first and then decorations in order `k l m n o`. Yellow + bold is always `&e&l`.
- Applying a colour keeps decorations. A decoration turns off only when every character in the range already has it.
- Reset with no selection clears formatting on the whole message in the editor. A selection resets only that range. Neither writes `notes.json` until Save.
- `serialize()` returns the original string until `apply`, `insert`, `delete`, or `paste` changes it. An empty edit stays pristine. Untouched `&#RRGGBB`, `&x&...`, and `§` stay byte for byte.
- A rewrite maps other RGB to the nearest of the 16 (`&#ff00aa` + bold becomes `&5&l…`). A literal `&` or `§` in plain text is stored as `&&` or `§§`.
- Do not add RGB, hex, gradient, rainbow, MiniMessage, or `§` as toolbar output.

### Preview

The list and the editor preview `&` codes. `AmpersandParser` turns them into `TextSpan` records. `Painter` draws them. Display only. Copy and Use send `note.text()` unchanged.

Understood on display:

- Legacy colours and styles: `&a`, `&l`, and the rest of the vanilla set.
- Hex: `&#RRGGBB`.
- The older hex form: `&x&R&R&G&G&B&B`.
- A visible warning when the text contains `§`. Section sign in chat can disconnect the player. The mod does not convert `§` on its own.

### Storage

- One global file: `config/chatnotes/notes.json` under the game directory. For `runClient` that is `versions/<module>/run/config/chatnotes/notes.json`. The same library is used on every world and server on that install.
- Schema version is `NotesDocument.CURRENT_SCHEMA_VERSION` (1). Gson. A future file may omit fields; missing lists become empty and a missing schema becomes 1. Unknown extra JSON fields are dropped by Gson.
- A note (`Note`, immutable): `id` (UUID string), `title`, `text`, `groupId` (null = ungrouped), `order`, `createdAt`, `updatedAt`. Reordering does not change `updatedAt`.
- A group (`Group`): `id`, `name`, `order`.
- `defaultGroupFilter` on the document: `null` = all, `""` = ungrouped, otherwise a group id. Older files omit it and load as all.
- The file is written after every completed change. Saves are atomic: write a temp file, keep the previous file as `.bak`, then move the temp into place.
- A corrupt file is never deleted. It is renamed to `notes.corrupt-<timestamp>.json` and the mod starts from an empty document. `NoteStore.recoveredFrom()` is set so the UI can warn. The player recovers the quarantined file by hand.
- `Note.normalizeText` collapses every run of line breaks and the whitespace around them into a single space. That is the only rewrite applied to text the user saved. Chat is one line. Any other character, including colour codes, is left untouched by that step.
- Formatting is not written until Save.

### Languages

UI follows Options → Language. Note titles and messages are never translated.

- English (`en_us`)
- Español (México) (`es_mx`)
- Español (España) (`es_es`)

The files are copied, not shared. A new string has to be added in all three languages in every version module:

- `versions/fabric-1.21.8/src/main/resources/assets/chatnotes/lang/`
- `versions/fabric-1.21.11/src/main/resources/assets/chatnotes/lang/`
- `versions/fabric-26.1/src/main/resources/assets/chatnotes/lang/`
- `versions/fabric-26.2/src/main/resources/assets/chatnotes/lang/`
- `versions/fabric-26.3/src/main/resources/assets/chatnotes/lang/`
- `versions/fabric-26.4/src/main/resources/assets/chatnotes/lang/`

Screens use `Component.translatable` / `Translator`. Do not hardcode English in a screen.

## Where the code lives

Package root: `com.imjpfeliciano.chatnotes`.

```
core/src/main/java/.../core/
  data/       Note, Group, NotesDocument, NoteStore, NoteStoreFile
  text/       AmpersandParser, TextSpan, TextFormat, FormattedDocument, LineWrap
  model/      GroupFilter, NoteRules, GroupAccent
  render/     Painter, NotesPainting, GroupsPainting, TextMeasurer, Translator, UiColors
  platform/   ClipboardAccess, ConfigPaths, ModLog
core/src/test/   unit tests, including FormattedDocumentTest and CoreBoundaryTest

shared/mc1218/         the same screens for 1.21.8. No Fabric imports.
  ui/                  same abstract screens, written against the pre-1.21.9 input API
  mc/                  the same painter and platform types as shared/mc121

shared/mc121/          abstract screens + GuiGraphics painter. No Fabric imports.
  ui/                  AbstractNotesScreen, AbstractNoteEditScreen, AbstractGroupsScreen,
                       AbstractGroupEditScreen, AbstractGroupDeleteScreen,
                       NoteTextArea, NoteLineEditBox
  mc/                  GuiGraphicsPainter, FontTextMeasurer, MinecraftClipboard,
                       MinecraftTranslator, UiPlatform

shared/mc26/           same screens for 26.1 through 26.4. No Fabric imports.
  ui/                  same abstract screens, plus ClipboardPreedit
  mc/                  ExtractorPainter (GuiGraphicsExtractor), and the same platform types

shared/fabric1218/     Fabric glue for 1.21.8 only; the key category is still a string
  fabric/              FabricChatNotes, KeyBindings, FabricConfigPaths, Slf4jModLog

shared/fabric121/      Fabric glue for 1.21.11 only
  fabric/              FabricChatNotes, KeyBindings, FabricConfigPaths, Slf4jModLog

shared/fabric26/       Fabric glue shared by 26.1 through 26.4
  fabric/              FabricChatNotes, KeyBindings, FabricConfigPaths, Slf4jModLog

versions/fabric-1.21.8/    thin screens, ChatNotesClient, lang, icon, access widener
versions/fabric-1.21.11/   same, with the two-argument ChatScreen
versions/fabric-26.1/      same, openScreen is minecraft.setScreen
versions/fabric-26.2/      same, openScreen is minecraft.gui.setScreen
versions/fabric-26.3/      same screen calls as 26.2
versions/fabric-26.4/      same screen calls as 26.3, with its own render entry points
```

Each version module adds `core/` and the matching `shared/` trees as extra `sourceSets.main.java.srcDirs` and compiles them again against its own Minecraft. Nothing publishes the core jar. `:core` exists so tests run without Loom. No version module depends on the core jar.

`shared/mc1218`, `shared/mc121`, and `shared/mc26` must not import `net.fabricmc` or `net.neoforged`. `CoreBoundaryTest` fails the build if they do.

Concrete screens in each version module implement two hooks and almost nothing else:

- `openScreen(Screen)` — `minecraft.setScreen` on 1.21.8, 1.21.11, and 26.1; `minecraft.gui.setScreen` on 26.2, 26.3, and 26.4.
- `chatScreenWith(String)` — `new ChatScreen(text, false)` from 1.21.11 on, and `new ChatScreen(text)` on 1.21.8, which has no draft flag.

The keybind cannot call `setScreen` itself, because that method moved. `FabricChatNotes.ScreenDisplay` is the hook `ChatNotesClient` passes at startup.

Drawing goes through `Painter`: `text`, `centeredText`, `fill`, `outline`. 1.21 implements it with `GuiGraphics`. 26.x implements it with `GuiGraphicsExtractor`. Abstract screens call `render` / `renderBackground` / `renderContent` on 1.21. On 26.x they no longer override the vanilla method at all: 26.4 dropped `mouseX`, `mouseY`, and `partialTick` from the whole `extract*` family and moved them onto the extractor, so the override lives in each version module on `PaintedScreen`, `PaintedEntry`, and `PaintedTextArea`, and `shared/mc26` implements `paintScreen` / `paintBackground` / `paintContent` / `paintContents` instead. Do not change `Painter` unless both trees implement the new method.

### Startup classes

- `ChatNotesClient` (in the version module): entry point. Chooses how this Minecraft build shows a screen.
- `FabricChatNotes`: opens the store, seeds the demo note, builds `UiPlatform`.
- `KeyBindings`: registers the open-notes key and listens on `END_CLIENT_TICK`.

Key registration:

- 1.21.8 and 1.21.11: `KeyBindingHelper`, `InputConstants.Type.KEYSYM`, default key K, category Miscellaneous. 1.21.8 names that category `KeyMapping.CATEGORY_MISC`; the `KeyMapping.Category` enum arrives in 1.21.9.
- 26.x: `KeyMappingHelper`, `new KeyMapping(name, InputConstants.KEY_K, KeyMapping.Category.MISC)`. That constructor selects `KEYSYM` when compiled for 26.1 or 26.2 and `KEYBOARD` for 26.3 and 26.4. Shared code must not pick the type itself.

### Toolchain

Check fabricmc.net/develop before bumping any of these.

- Minecraft 1.21.8 — Fabric Loader 0.17.2, Fabric API 0.136.1+1.21.8, Loom 1.14-SNAPSHOT, Java 21, official Mojang mappings. Also an included build, for the same Loom reason as 1.21.11.
- Minecraft 1.21.11 — Fabric Loader 0.18.2, Fabric API 0.139.4+1.21.11, Loom 1.14-SNAPSHOT, Java 21, official Mojang mappings. This module is an included build because `fabric-loom-remap` 1.14 cannot share a buildscript classpath with `fabric-loom` 1.19.
- Minecraft 26.1 — Fabric Loader 0.20.1, Fabric API 0.155.3+26.1.2, Loom 1.19.7, Java 25, unobfuscated (no mappings line).
- Minecraft 26.2 — Fabric Loader 0.20.1, Fabric API 0.161.0+26.2, Loom 1.19.7, Java 25, unobfuscated.
- Minecraft 26.3 — Fabric Loader 0.20.1, Fabric API 0.166.2+26.3, Loom 1.19.7, Java 25, unobfuscated.
- Minecraft 26.4 — Fabric Loader 0.20.1, Fabric API 0.169.2+26.4, Loom 1.19.7, Java 25, unobfuscated. Loom 1.19.4 cannot configure 26.4: it fails parsing the `-mojang` suffix on the LWJGL version.
- Gradle 9.8.2 via the wrapper, which provisions its own JDK 25 for the daemon.

26.x Loom is the literal `id 'net.fabricmc.fabric-loom' version '1.19.4'` in the module `plugins` block. A module `gradle.properties` is not loaded automatically; that module's `build.gradle` reads it. `mod_version` and `mod_name` stay in the root `gradle.properties`.

## Version priority

Do new behaviour on **1.21.11 first**:

- Screens: `shared/mc121`
- Version module: `versions/fabric-1.21.11`
- Playtest: `./gradlew :fabric-1.21.11:runClient`

When that path has been played, copy the same behaviour to 26.x:

- Screens: `shared/mc26` (one tree for all four)
- Modules: `versions/fabric-26.1`, `versions/fabric-26.2`, `versions/fabric-26.3`, `versions/fabric-26.4`
- Playtest the copy once with `./gradlew :versions:fabric-26.4:runClient`

Keep version-independent logic in `core/`. Do not start the 26.x screen copy until the 1.21.11 path has been played. A UI change that exists only on one tree is unfinished.

26.1 through 26.4 compile the same `shared/mc26` tree, but mouse, keyboard, and the render entry points differ. When a change touches any of those, or opening a screen, playtest each client. `unset JAVA_HOME` first so the Gradle daemon is Java 25.

### 26.x input and wideners

- Access wideners: 1.21.11 uses `accessWidener v2 named`. Every 26.x widener uses `accessWidener v2 official`. `named` fails configure. Point `loom.accessWidenerPath` and `fabric.mod.json` `accessWidener` at that file.
- Widen the `MultiLineEditBox` constructor, its `textField`, and `accessible class net/minecraft/client/gui/components/MultilineTextField$StringView`. The class file is public, but the InnerClasses attribute is protected, so the compiler rejects it without that line. Do not override `setCharacterLimit` or `setValueListener`; they are already public.
- `CharacterEvent` on 26.x has a codepoint and no modifiers. Read Ctrl and Cmd from `KeyShortcuts.shortcutDown()` in that version module, package `com.imjpfeliciano.chatnotes.ui`. 26.1 and 26.2 call `InputConstants.isKeyDown(Window, int)` with `KEY_LCONTROL`, `KEY_RCONTROL`, `KEY_LSUPER`, and `KEY_RSUPER`. 26.3 and 26.4 call `isKeyDown(int)` and Cmd is `KEY_LGUI` / `KEY_RGUI`. Shared code cannot call either signature.
- Left click is button 0 on 26.1 and 26.2, and button 1 on 26.3 and 26.4. Compare with `InputConstants.MOUSE_BUTTON_LEFT`. Never hardcode `0`. Style buttons already use the version's `isValidClickButton`. If those work and the colour swatches do not, the button id is the first check.
- Render entry points differ. 26.1 through 26.3 take `(extractor, mouseX, mouseY, partialTick)`; 26.4 takes the extractor alone and exposes `mouseX()`, `mouseY()`, and `partialTicks()` on it. The vanilla override therefore lives per module in `PaintedScreen`, `PaintedEntry`, and `PaintedTextArea`. Shared screens override `paintScreen`, `paintBackground`, `paintContent`, and `paintContents` and never the `extract*` methods.

## Commands

```bash
./gradlew :core:test                      # version-independent tests, no Minecraft
./gradlew :fabric-1.21.11:runClient       # playtest 1.21.11
./gradlew :fabric-1.21.8:runClient        # playtest 1.21.8
./gradlew :versions:fabric-26.1:runClient
./gradlew :versions:fabric-26.2:runClient
./gradlew :versions:fabric-26.3:runClient
./gradlew :versions:fabric-26.4:runClient
./gradlew :fabric-1.21.11:build
./gradlew :fabric-1.21.8:build
./gradlew :versions:fabric-26.1:build
./gradlew :versions:fabric-26.2:build
./gradlew :versions:fabric-26.3:build
./gradlew :versions:fabric-26.4:build
./gradlew buildAll                        # :core and every version module
```

Formatting changes need a new or updated case in `core/src/test/java/.../text/FormattedDocumentTest.java`, then `./gradlew :core:test`.

Jars land in `versions/<module>/build/libs/`. Dev game files land in `versions/<module>/run/`, which is git-ignored.

## Rules a change has to keep

- **Client only.** No server install, no network packets, no mixins. Public Minecraft and Fabric API only.
- **Never auto-send.** Use opens chat. The player sends.
- **Do not rewrite a note the user did not edit.** Pristine hex and section-sign text stay byte for byte until they change it and save.
- **Chat is one line.** Newlines become a space on save.
- **`&` codes, not a new markup.** Toolbar output is the 16 vanilla colours plus `k l m n o` and reset, colour first. Servers already consume `&`.
- **Groups stay single-level.** A note has one group or none.
- **Storage stays global** for this install. A per-server library is a new product decision, not a small toggle.
- **1.21.11 first, then copy to `shared/mc26`.** Version modules stay thin. New text and rules go in `core/` with a unit test.
- **Every screen tree.** Finish `shared/mc121`, `shared/mc26`, and `shared/mc1218`.
- **Translate new strings** in `en_us`, `es_mx`, and `es_es` in every version module.
- **Do not fork `shared/mc26` per version** for one API call. Add a hook on the abstract screen or on `FabricChatNotes`, and implement it in the version module.

## Out of scope unless the owner asks

- Sending chat, scheduling messages, or spam / macro playback.
- Colouring vanilla chat, or replacing the server's chat plugin.
- Per-world or per-server libraries, sync, accounts, or sharing notes with other players.
- Nested groups, tags as a second system, or a full outliner.
- Import from other mods' formats, unless it still lands in the current `notes.json` schema.
- NeoForge, Quilt, or Bukkit/Paper. Fabric only. A loader port would recompile `core/` and `shared/mc26` (not `shared/fabric26`) and supply its own entrypoint, keybind, config path, logger, lang, and icon. `MinecraftClipboard` already sits on vanilla `keyboardHandler`. Do not start that work unless asked.
- Backporting below 1.21.8.

## How to judge a proposed feature

Answer these before recommending it. A feature that fails the first three should be rejected or reshaped.

1. **Job.** Which repeated chat task gets shorter, for the player described above?
2. **Send boundary.** Does Use still leave the message unsent? If the idea sends, queues, or clicks for the player, reject it.
3. **Text fidelity.** Does Copy and Use still emit the stored string? Does an untouched note stay byte for byte, including hex and `§`?
4. **One line.** Does chat text stay a single line after save?
5. **Markup.** If it adds formatting, does it still serialize to vanilla `&` codes in colour-then-`klmno` order?
6. **Scope of the library.** Does it keep one global file? Splitting by server or world needs an explicit yes.
7. **Where the code goes.** Rules and text in `core/` with a test. Screens in `shared/mc121` first, then `shared/mc26`, then `shared/mc1218`. Version modules stay thin.
8. **Every screen tree, all three languages, every version module** for any new UI string.
9. **Playtest.** 1.21.11 first. Then 26.4. If the change touches mouse, keyboard, rendering, or opening a screen, also 26.1, 26.2, 26.3, and 1.21.8, with `JAVA_HOME` unset. 1.21.8 runs the only pre-1.21.9 input code, so an input change is unverified until it has been played there.

Prefer the smallest change that finishes an existing job: finding a note, not damaging its codes, and getting it into chat. Do not add a second way to do the same action unless the current one is failing that job.

## If you add a Minecraft version

Copy the module whose API is closest: `versions/fabric-26.4/` for a 26.x version, `versions/fabric-1.21.11/` for 1.21.9 and later, `versions/fabric-1.21.8/` for anything older, which compiles `shared/mc1218` instead of `shared/mc121`. Leave `build/`, `.gradle/`, and `run/` behind.

Change `minecraft_version`, `loader_version`, and `fabric_version` in the new module's `gradle.properties`, and `depends.minecraft` in its `fabric.mod.json` (`~26.4`, or a range such as `>=26.1 <26.2` when one jar covers patch releases).

Register it with `include 'versions:<module>'` in the root `settings.gradle` and `dependsOn ':versions:<module>:build'` on `buildAll`. A 1.21.x module cannot be a subproject of this build; add it with `includeBuild`, the way `versions/fabric-1.21.8` and `versions/fabric-1.21.11` are added, give it its own `settings.gradle` that loads the root `gradle.properties`, and add it to `buildAll` with `gradle.includedBuild('<name>').task(':build')`.

Compile before launching: `./gradlew :versions:fabric-<version>:compileJava`. Fix a compile break with a hook, not a second copy of `shared/mc26`. When it should ship, add the jar to `.github/workflows/release.yml` and a row to the matrix in `.github/workflows/build.yml`.

The jar name must be `ChatNotes-Fabric-mc<minecraft_version>-v<mod_version>.jar`. `fabric.mod.json` inside it uses the plain `mod_version`, without a `v` prefix.

License is MIT (`LICENSE`).
