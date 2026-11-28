# Repository layout

This is a cross-project scaffold, with optional Android module directories. Git does not track empty directories, so `.gitkeep` placeholders retain them; remove placeholders when adding real files. No build, deployment, or publishing is implied.

- `assets/branding/`: master artwork and usage guidance; `assets/drawable/` is a shared design staging area, not an Android resource directory. Other shared folders hold visuals only.
- `src/`, `tests/`, `scripts/`, `config/`, `infra/`: generic application/library source, test suites, utilities and non-secret configuration; no automatic deployments.
- `app/src/main/java/`: Kotlin/Java sources, grouped by the project's chosen package. `app/src/main/assets/`: uncompiled runtime assets addressed by file path. `app/src/main/res/drawable/`: Android graphics and XML drawables; `drawable-nodpi/`: graphics without density scaling. `mipmap-*`: launcher icons, including adaptive icon definitions in `mipmap-anydpi-v26`. `values/` and `values-night/`: strings, themes and colours; `layout/`: XML layouts if used; `xml/` and `menu/`: other Android resource types. Android resource names must be lowercase ASCII letters, digits and underscores. Review and optimise actual artwork before placing it in the app. Compose projects may omit XML layouts.
- `app/src/test/java/` and `app/src/androidTest/java/`: JVM and device/instrumentation tests.
- `docs/`: architecture, API, design, ADRs, testing, security, deployment and standards.

For non-Android projects, remove the optional `app/` scaffold. For Android, create the project-specific Gradle settings, wrapper, app build file and AndroidManifest.xml after choosing package name, SDK, toolchain and dependencies; this template does not include a functioning Gradle build. Use only `public-starter/` files to start public projects. Keep master assets private until cleared for use.
