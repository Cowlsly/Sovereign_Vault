# TODO

- [ ] Define project scope and architecture.
- [ ] Review licence, rights holder and third-party notices.
- [ ] Configure build/test workflow and verify results.
- [ ] Configure repository security and access settings.
- [ ] Validate publication permissions for example documents and assets.

## P0 — SIWC / Permissions Queen (2026-12-06)

- [ ] Verify eligible deployment, official OAuth registration and supported Android callback; do not publish private code without authorization.
- [ ] Define local credential custody and per-agent scoped operation broker; no raw OAuth token access for agents or shell, no credentials in logs/backups/memory. Enforce approval, revocation, per-provider budgets and fail-closed policies. Repo README is template; implementation readiness unverified.
- [ ] Add subscription-first routing only for verified consent, model entitlement and local budget; no extra charge or automatic paid fallback; use verified free/local alternative or stop.
- [ ] Test denied consent, invalid state/nonce, expired/revoked grant, quota exhaustion, agent isolation, secret redaction and offline recovery; no live calls in CI.
- [ ] Verify actual APK/build and owner-approved live plan request with no separately billed usage before release; report evidence and blockers.

## Owner requirements reconciliation — 2026-12-06 (AWST)
- [ ] P0: define Android Keystore custody and versioned authenticated companion IPC for Verdrone/Ensouled/Cowlmux; support provider-scoped credentials, OAuth refresh/revocation, bounded operations and non-destructive emergency lock. Assess Infisical-style short-lived broker capabilities as a design reference, not a deployment mandate.
  - Progress (2026-12-11): Non-destructive emergency lock implemented in KeyManager (default mode sets reversible encrypted flag that fail-closes credential ops without destroying keys; destructive wipe remains opt-in). EmergencyLockReceiver updated to use non-destructive by default and adjust notifications. PR in progress.
- [ ] P0: reconcile DefenderEngine, KeyManager, WorkerGuard, AgentAudit and VaultStore against actual source; implement redacted audit, least privilege, caller/agent binding, replay protection, safe backup/restore and negative tests. Never expose raw secrets to agents or memory.
- [ ] P1: coordinate portable encrypted Soul Core/.rt3 and proposed .sol compatibility with Transferable Soul Bank; keep identity/memory export consent separate from credentials, reject unauthorized recovery and cross-agent access.
- [ ] P0: remote GitHub workflow; no persistent phone clone or paid activation. Release requires exact-head tests, Android integration, recovery drill and independent security review.

## Verdrone functional parity dependency — 2026-12-09 AWST

Canonical product requirements: [Verdrone ROADMAP](https://github.com/Cowlsly-Labs/verdrone/blob/verdrone/integration/ROADMAP.md) and [TODO](https://github.com/Cowlsly-Labs/verdrone/blob/verdrone/integration/TODO.md). This repository owns only the following dependency scope; not a separate Android product release. Queued, not implemented by this documentation change.

- [ ] Support Verdrone's expanded provider catalogue, 9Router, official eligible ChatGPT account OAuth, web search, GitHub, MCP, paired Telegram and SFTP via scoped/revocable credential operation references. Keep all raw credentials out of model prompts, shell, request logs, backups and Git. Enforce verified free entitlements, zero additional cost by default, no silent paid fallback.
- [ ] Add encrypted/versioned backup and restore contracts, secret exclusion, redacted request/usage logs, scoped permission status and immediate revocation/emergency lock. Test real broker operations with mock and owner-authorised non-billable integration tests, denial/revocation/expiry, backup restoration and agent isolation. Do not label functionality complete from UI alone.
