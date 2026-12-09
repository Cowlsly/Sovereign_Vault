<p align="center">
  <img src="brand/logos/full/circle.png" width="180" alt="Cowlsly Labs">
</p>
<p align="center">
  <img src="https://raw.githubusercontent.com/Cowlsly-Labs/cowlsly-labs-public-repository-template/cf6003f67e857e25a65debe9ced98c147dbd7ad2/assets/branding/animations/cowlsly-labs-beach-trio.gif" width="540" alt="Cowlsly Labs: Marla, Ussylia and Sascha on the beach" />
</p>

# Sovereign Vault

Android-first credential broker and security control centre for Cowlsly Labs: it keeps encrypted secrets, gives scoped agent access without exposing keys, and records every decision in an audit log.

**Status:** experimental · **Version:** 0.1.0 · **Updated:** 2026-12-08

## What it is

Sovereign Vault is the Android app that holds credentials on the device, brokers scoped access to them for AI agents, manages MCP integrations and token renewal, and provides Cowlsly SSO, audit logs, device monitoring and emergency revocation.

It is a credential broker and control surface. It is not a password manager for casual use, not a server-side secret store, and not a replacement for the shell's approval gate — a yes in the vault still has to be a signed, verifiable decision for the component that acts on it.

The app is a Compose host with local storage, a Keystore-backed security layer, provider integrations and a Defender engine. Backend and store signing remain incomplete; treat the build as experimental.

Start with [READTHIS1ST.md](READTHIS1ST.md), then [AGENTS.md](AGENTS.md) and [SECURITY.md](SECURITY.md). The presentation standard is [docs/standards/document-presentation-v1.md](docs/standards/document-presentation-v1.md).

## Quick start

**Prerequisites**

- JDK 17
- Android SDK 35

```bash
git clone https://github.com/Cowlsly/Sovereign_Vault.git
cd Sovereign_Vault
./gradlew :app:assembleDebug
./gradlew :app:lintDebug
./gradlew :app:testDebugUnitTest
```

The debug APK lands in `app/build/outputs/apk/debug/app-debug.apk`. CI runs the same three Gradle tasks on every push and pull request to `root`.

## Project structure

```text
Sovereign_Vault/
  app/                 Android application module (Kotlin, Compose, Hilt, Room)
  app/src/main/java/com/cowlsly/sovereignvault/
    audit/             evidence export
    data/              local DAO/Room entities, remote provider APIs, repositories
    defender/          Defender engine
    di/                Hilt modules
    integration/       provider and MCP integration manager
    mcp/               MCP bridge and client manager
    security/          credential broker and Keystore helpers
    ui/                Compose screens, theme and typography
  brand/               Cowlsly Labs logo set (master, simple, lockup)
  docs/                documentation and standards
  LICENSE              licence text, not edited per repository
```

## Security and permissions

- **Data:** credentials and audit records are stored on the device; provider APIs (AWS, Cloudflare, GitHub, Google Cloud) are called only with credentials the owner has stored and scoped.
- **Permissions:** Android Keystore for key material, no-backup storage for sealed data, and per-agent scopes for brokered access.
- **Secrets:** never committed. Keys live in the device Keystore or a local environment; `.env` files stay out of Git.
- **Reporting a vulnerability:** follow [SECURITY.md](SECURITY.md).

## Licence

The licence terms for this repository are in [LICENSE](LICENSE).

## Brand

Cowlsly Labs palette — Ivory `#F5F1E8` · Ivory light `#FFFCF7` · Marble `#EDE8DF` · Gold `#C9A96E` · Gold deep `#94713E` · Emerald `#008F65` · Emerald deep `#006B4C` · Charcoal `#252321` · Ruby `#B3202C`. Gold is structure, emerald means act or succeeded, ruby is destructive and jewels only. See [BRAND-NOTES.md](BRAND-NOTES.md).

---

©2026 Cowlsly Labs.
