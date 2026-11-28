# Security policy

Report suspected vulnerabilities privately through GitHub private vulnerability reporting if enabled, or via the project's designated private security contact. Do not post exploit details, credentials or personal data in public issues. Maintainers must configure a working private contact before release.

Use least privilege, scoped and rotated credentials, encryption at rest and in transit, secure defaults, and verified dependencies. Never commit real .env files, service-account keys, Android signing material or production data. A .gitignore is not a security boundary: enable secret scanning/push protection where available; inspect staged changes. If a secret leaks, revoke/rotate it and assess exposure promptly.

For public repositories: isolate untrusted pull requests, use read-only tokens and standard hosted runners; avoid pull_request_target execution of contributor code. Require approval and protected environments for sensitive actions where supported. Use project-specific threat modelling and documented test evidence.
