# CLAUDE.md

Code repo for the book *Java Network Protocols* (LaTeX notes in `../tex/java_network_protocols`). Same technology and layout as `../security` (volume 1).

- One Gradle module per chapter: `chapterNN-<topic>`, package `com.net.ch<N>`, one class per listing, copied from the book's listings (the book is the source of truth; keep them identical).
- Convention plugin `study.java-conventions` in `build-logic/` (Java 25, Bouncy Castle bundle, JUnit 5, `-Xlint:all`). Versions only in `gradle/libs.versions.toml`.
- Add a chapter: create the module, `include(...)` it in `settings.gradle.kts`, add tests.
- `./gradlew build` must pass without warnings. Chapters use loopback only.
