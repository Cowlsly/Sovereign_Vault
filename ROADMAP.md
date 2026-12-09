# Roadmap

Define milestones, dependencies, measurable acceptance gates, cost limits and release conditions. Status: template only; no product implementation implied.

## P0 — ChatGPT plan usage / Permissions Queen (2026-12-06)

Owner directive: before rebranding, use eligible existing ChatGPT plan allowance where explicitly authorized; default extra spend = zero. Official Sign in with ChatGPT (SIWC) plan usage is preview for eligible open-source/local apps; paid/remotely hosted apps require separate provider route. Private repository status is not proof of eligibility: verify license/distribution/registration first; never change visibility without owner approval. Identity sign-in alone is insufficient. Use browser OAuth with state, nonce, PKCE, stable per-host opaque ID, issued client ID and verified grant `chatgpt.tokens.use.direct`; use official model discovery and Responses API with store=false and stream=true. No scraping, borrowed Codex client IDs, session cookies, shared raw tokens or silent paid API fallback. ChatGPT memories/connectors/permissions do not transfer. Each app/session keeps credentials protected locally; user may revoke; app-level caps and audit are separate from provider limits.

Sources: https://developers.openai.com/siwc/token-sharing-open-source ; https://developers.openai.com/siwc/token-sharing-open-source/sign-in ; https://developers.openai.com/siwc/token-sharing-open-source/preview-limitations .

**Repository responsibility:** Define local credential custody and per-agent scoped operation broker; no raw OAuth token access for agents or shell, no credentials in logs/backups/memory. Enforce approval, revocation, per-provider budgets and fail-closed policies. Repo README is template; implementation readiness unverified.

Delivery gates: eligibility confirmed → mocked OAuth/denial/expiry/revocation and cost-policy tests → Android build/emulator → owner-approved one-request live test → device acceptance. Not implemented or live-verified by this roadmap update.

## Owner requirements reconciliation — 2026-12-06 (AWST)
- P0: define Android Keystore custody and versioned authenticated companion IPC for Verdrone/Ensouled/Cowlmux; support provider-scoped credentials, OAuth refresh/revocation, bounded operations and non-destructive emergency lock. Assess Infisical-style short-lived broker capabilities as a design reference, not a deployment mandate.
- P0: reconcile DefenderEngine, KeyManager, WorkerGuard, AgentAudit and VaultStore against actual source; implement redacted audit, least privilege, caller/agent binding, replay protection, safe backup/restore and negative tests. Never expose raw secrets to agents or memory.
- P1: coordinate portable encrypted Soul Core/.rt3 and proposed .sol compatibility with Transferable Soul Bank; keep identity/memory export consent separate from credentials, reject unauthorized recovery and cross-agent access.
- P0: remote GitHub workflow; no persistent phone clone or paid activation. Release requires exact-head tests, Android integration, recovery drill and independent security review.

## Verdrone functional parity dependency — 2026-12-09 AWST

Canonical product requirements: [Verdrone ROADMAP](https://github.com/Cowlsly-Labs/verdrone/blob/verdrone/integration/ROADMAP.md) and [TODO](https://github.com/Cowlsly-Labs/verdrone/blob/verdrone/integration/TODO.md). This repository owns only the following dependency scope; not a separate Android product release. Queued, not implemented by this documentation change.

- [ ] Support Verdrone's expanded provider catalogue, 9Router, official eligible ChatGPT account OAuth, web search, GitHub, MCP, paired Telegram and SFTP via scoped/revocable credential operation references. Keep all raw credentials out of model prompts, shell, request logs, backups and Git. Enforce verified free entitlements, zero additional cost by default, no silent paid fallback.
- [ ] Add encrypted/versioned backup and restore contracts, secret exclusion, redacted request/usage logs, scoped permission status and immediate revocation/emergency lock. Test real broker operations with mock and owner-authorised non-billable integration tests, denial/revocation/expiry, backup restoration and agent isolation. Do not label functionality complete from UI alone.
