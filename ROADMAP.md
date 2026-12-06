# Roadmap

Define milestones, dependencies, measurable acceptance gates, cost limits and release conditions. Status: template only; no product implementation implied.

## P0 — ChatGPT plan usage / Permissions Queen (2026-12-06)

Owner directive: before rebranding, use eligible existing ChatGPT plan allowance where explicitly authorized; default extra spend = zero. Official Sign in with ChatGPT (SIWC) plan usage is preview for eligible open-source/local apps; paid/remotely hosted apps require separate provider route. Private repository status is not proof of eligibility: verify license/distribution/registration first; never change visibility without owner approval. Identity sign-in alone is insufficient. Use browser OAuth with state, nonce, PKCE, stable per-host opaque ID, issued client ID and verified grant `chatgpt.tokens.use.direct`; use official model discovery and Responses API with store=false and stream=true. No scraping, borrowed Codex client IDs, session cookies, shared raw tokens or silent paid API fallback. ChatGPT memories/connectors/permissions do not transfer. Each app/session keeps credentials protected locally; user may revoke; app-level caps and audit are separate from provider limits.

Sources: https://developers.openai.com/siwc/token-sharing-open-source ; https://developers.openai.com/siwc/token-sharing-open-source/sign-in ; https://developers.openai.com/siwc/token-sharing-open-source/preview-limitations .

**Repository responsibility:** Define local credential custody and per-agent scoped operation broker; no raw OAuth token access for agents or shell, no credentials in logs/backups/memory. Enforce approval, revocation, per-provider budgets and fail-closed policies. Repo README is template; implementation readiness unverified.

Delivery gates: eligibility confirmed → mocked OAuth/denial/expiry/revocation and cost-policy tests → Android build/emulator → owner-approved one-request live test → device acceptance. Not implemented or live-verified by this roadmap update.
