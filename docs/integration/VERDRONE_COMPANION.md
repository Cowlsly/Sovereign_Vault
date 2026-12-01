# Verdrone companion integration — phase 1

Status: discovery implementation only; NOT paired, authorized, or device-tested.

## Pinned upstream evidence
- Canonical app: Cowlsly-Labs/verdrone, branch `verdrone/integration`, revision `6ca187cdf0c021d41d5f7c20489fb4db9429f06f`.
- Android application ID: `com.cowlsly.verdrone`; Kotlin namespace: `com.cowlsly.marlashell`. Do not confuse these or target the legacy donors.
- Verdrone minSdk 26; Vault minSdk 30; both compile/target SDK 35 and Java 17. Joint operation therefore requires API 30+; Verdrone must remain usable without Vault on older devices.
- Vault baseline: `8b57d99c03721d510108cc8fbca1c522dfb2ad18`.

## Implemented
Narrow Android package visibility and read-only availability classification. No new exported component, data transfer, command execution, credential access, or grant of authority. The discovery adapter is not yet connected to UI. A matching package name or installed status is NOT proof of trusted signer, identity, readiness, or authorization.

## Required next gates (not implemented)
1. Repair each app's build independently; align Kotlin/Compose/Hilt configuration and verify wrapper/resources. Run unit tests, lint, assembleDebug, emulator and physical-device checks.
2. Define a versioned companion protocol with an explicit, reviewed IPC boundary. Verify caller UID and approved signer or separately enrolled device key, not package name alone. Debug and release trust must be separate; no production fallback to debug trust.
3. Preserve Verdrone Permissions Queen and its exact-action signed capability contract. Vault holds secrets locally and performs only narrowly authorized operations. Verify signature, issuer, subject, audience, exact action/target, expiry, nonce, replay, revocation, emergency lock, and cost/deployment constraints before execution. Do not expose raw credentials or reusable tokens to agents.
4. Use explicit deny-by-default operation allowlists and atomic nonce consumption. Do not route arbitrary shell, network capture, cloud writes, or recovery operations through discovery. Keep Vault locked if peer trust cannot be established.
5. Return redacted operation outcomes only; no secrets in intent extras, logs, shared external storage, backups, or Git. Audit both sides with correlation IDs. Keep emergency lock non-destructive unless separately authorized recovery/wipe policy is reviewed.
6. Add synthetic cross-app test vectors for wrong signer/UID, missing peer, expiry, replay/concurrent replay, wrong audience, emergency lock, revoked key, malformed input, and Android lifecycle/restart. Validate on real device before release.

No production deployment or version bump. Rollback: close this isolated branch/PR without merging.
