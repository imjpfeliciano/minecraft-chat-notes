## Summary

<!-- What changed, and why. A behaviour change lands in shared/mc121 first, then shared/mc26, then shared/mc1218. -->

-

## Test plan

<!--
CI builds every version and runs its client game tests when this pull request changes code.
A pull request that only edits markdown, docs, plans, media, or .cursor skips that matrix.
Unset JAVA_HOME before Gradle so the daemon is Java 25.
Check the rows you ran. Leave the rest unchecked and say why.
-->

- [ ] `./gradlew :core:test`
- [ ] 1.21.11 — `./gradlew :fabric-1.21.11:runClient` (`shared/mc121`)
- [ ] 26.4 — `./gradlew :versions:fabric-26.4:runClient` (`shared/mc26`)
- [ ] 26.1 — `./gradlew :versions:fabric-26.1:runClient` (mouse, keyboard, rendering, or opening a screen)
- [ ] 26.2 — `./gradlew :versions:fabric-26.2:runClient` (same)
- [ ] 26.3 — `./gradlew :versions:fabric-26.3:runClient` (same)
- [ ] 1.21.8 — `./gradlew :fabric-1.21.8:runClient` (`shared/mc1218`; required for an input change)

In a client: open a world, press **K**, and walk the screens this pull request touches. Use opens chat with the stored text filled in and leaves the message unsent.

What you played:
