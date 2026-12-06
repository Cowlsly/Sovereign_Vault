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
