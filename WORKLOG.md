# Worklog

Record UTC timestamp, task, changed files, commit, tests executed/results, blockers, cost impact and next step. Do not record credentials.

## 2026-12-01 UTC / 2026-12-02 AWST — Verdrone compatibility phase 1
- Baseline Vault `8b57d99c03721d510108cc8fbca1c522dfb2ad18`; Verdrone `6ca187cdf0c021d41d5f7c20489fb4db9429f06f`.
- Added narrow package visibility, pure discovery classification, Android discovery adapter, seven JUnit cases, and integration design/release gates.
- Local standalone Kotlin smoke harness executed: seven checks passed. Android adapter, Gradle JUnit suite, APK and device behavior NOT tested; Android SDK unavailable in local environment.
- No authority or credentials exchanged; no live connection claimed. No changes to Verdrone or production infrastructure, no new paid resources. Next: build baseline repair and independent security review before authenticated IPC.

## Follow-up — build stabilization and companion UI
- Added Kotlin 2 Compose plugin at root and app; removed legacy compiler extension setting. Separated optional release signing from debug builds; partial signing environment rejected.
- Corrected SettingsActivity and MainActivity theme imports, back callback, StateFlow collection, painter parameter and RowScope, and insets controller. Added a read-only companion status card in Settings; it explicitly does not authenticate or pair.
- Reproduced all seven discovery checks independently in a standalone Kotlin/JVM harness; source read back from GitHub. No Android SDK/Gradle build completed locally. Android CI run 46742363666 was in progress when inspected.
- Confirmed gradlew, gradle/wrapper/gradle-wrapper.properties, strings.xml, data_extraction_rules.xml and backup_rules.xml are absent at inspected branch. Other UI and dependency issues remain; Hilt plugin/runtime version mismatch requires review. Do not merge or release until full Android build and security review pass. No changes to Verdrone's canonical branch, no manual deployment or paid resources.

## 2026-12-02 AWST — CI bootstrap failure mitigation
- CI run 46742363666 / job 142982667248 failed at chmod: gradlew missing; assemble, lint and tests skipped. PR is mergeable, not a Git conflict.
- Restore official Gradle v8.11.1 wrapper files (upstream blob SHA checked), executable Unix script, distribution checksum; validate wrapper before execution in CI. Align AGP 8.7.3, Kotlin/Compose/serialization 2.0.21 and KSP 2.0.21-1.0.28 with Verdrone's build baseline where applicable. Align Hilt plugin and runtime to 2.53.1, coroutines to 1.9.0; these are candidate compatibility pins, not a validated build. Add lifecycle Compose dependency and Hilt Work processor; remove duplicate/invalid configuration and use BOM icons.
- CI least-privilege read access, no checkout credentials persisted, 25-minute timeout, concurrency cancellation, upload only after successful build/lint/tests. Existing missing resources and other unresolved dependencies remain blockers until CI reports actual results. No Verdrone modifications or production deploy.
