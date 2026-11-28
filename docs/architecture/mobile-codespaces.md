# Cowlsly Labs mobile Codespaces v2

## What this copy is

`.cowlsly-devcontainer.json` is a **hidden dotfile backup/template**. It is not automatically applied as a devcontainer. Copy it to `.devcontainer/devcontainer.json` inside a project and adapt the image/features for that project's toolchain. A Codespace must be rebuilt to apply changes. Do not copy a Node profile over Android/Java or Python project requirements.

## Why v2
- Shell-first, terminal text size 20, editor text size 20, large readable UI.
- Single visible editor tab, stacked diff, no minimap, no terminal tabs for narrow Android screens.
- GitHub CLI and lightweight runtime probes; no auto-install, auto-push, privileged mode, public ports, or secrets.
- Preserve project-specific features, scripts and VS Code extensions when upgrading an existing configuration.
- Dotfile `.inputrc` improves case-insensitive tab completion; `.bash_aliases` provides small optional shell shortcuts.

## To enable for Codespaces
Configure optional dotfiles through your GitHub account's Codespaces settings, if authorized. Confirm shell settings in a new Codespace only when needed. No private repository access is assumed.

## Phone-to-Codespace workflow
Use GitHub Codespaces in a browser and open Terminal > New Terminal. Commands: `pwd`, `ls -la`, `git status -sb`, `gh auth status`. For a terminal outside the browser, SSH into a Codespace via GitHub CLI on a device with the CLI installed and authenticated. **Terminal inside a Codespace** does not require an extra authentication step for ordinary Git commands if GitHub integration is working.

## Security and backups
Store tokens as GitHub Codespaces secrets or in an approved secret manager. GitHub is the authoritative current copy. Drive/OneDrive are dated snapshots and need explicit readback verification. Never commit environment secrets.
