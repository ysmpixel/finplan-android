# Handoff

**Current status & active branch:** `main`. The GitHub Releases auto-update system is built, locally verified (signed build succeeds, unit tests pass), and secrets are configured — but **no tagged release has been published yet**. Until one exists, `ReleaseChecker` will get a 404 from GitHub's "latest release" endpoint (handled gracefully — just no update ever shows).

**Recently completed:**
- Repo initialized in git for the first time, pushed to new public repo `ysmpixel/finplan-android`.
- Six native updater classes added under `com.ysmpixel.finplan.updater`, wired into `MainActivity`.
- Release signing configured and verified (real signed `FinPlan.apk` builds locally via `build-apk.ps1`).
- All four GitHub Actions secrets set (`ANDROID_KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`).
- Old update system (`/api/android-version`, the old `update-banner.tsx`) removed from the web app and replaced with one wired to the new native `AppUpdater` plugin.

**In progress / next steps:**
- Tag and push the first release (e.g. `v1.2.0`) to test the pipeline end to end — see README's "How to release". This is outward-facing (creates a public release); confirm before doing it.
- After that release exists, verify on a real device: the update notification appears, the banner shows in-app, download/install works, and app data survives the update.
- Test the failure paths: no network, a release with no APK asset, installs-not-allowed (Settings → "Allow from this source").

**Known issues / blockers:** none currently. Gradle cannot be run from a sandboxed AI-agent shell in this environment (`Unable to establish loopback connection`, even with `--no-daemon`) — always run Gradle commands in a real terminal.

**Key architectural decisions:**
- The in-app updater UI (banner, version row) lives in the **web app** (`01-web-apps\finplan\app\mobile\update-banner.tsx`), not here — this repo has no local web content to put it in.
- This repo is public; the real app logic stays private in `01-web-apps\finplan`. See README's "Key decisions & gotchas" for the full reasoning.
