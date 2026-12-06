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
- [ ] P0: reconcile DefenderEngine, KeyManager, WorkerGuard, AgentAudit and VaultStore against actual source; implement redacted audit, least privilege, caller/agent binding, replay protection, safe backup/restore and negative tests. Never expose raw secrets to agents or memory.
- [ ] P1: coordinate portable encrypted Soul Core/.rt3 and proposed .sol compatibility with Transferable Soul Bank; keep identity/memory export consent separate from credentials, reject unauthorized recovery and cross-agent access.
- [ ] P0: remote GitHub workflow; no persistent phone clone or paid activation. Release requires exact-head tests, Android integration, recovery drill and independent security review.
