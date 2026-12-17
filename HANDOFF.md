# Handoff

**Current status & active branch:** `main`. The GitHub Releases auto-update system is fully built and the pipeline is verified end to end — `v1.2.0` is published and publicly fetchable. Not yet verified: the actual device-side experience (notification, in-app banner, install, data surviving the update) — see next steps.

**Recently completed:**
- Repo initialized in git for the first time, pushed to new public repo `ysmpixel/finplan-android`.
- Six native updater classes added under `com.ysmpixel.finplan.updater`, wired into `MainActivity`.
- Release signing configured and verified (real signed `FinPlan.apk` builds locally via `build-apk.ps1`).
- All four GitHub Actions secrets set (`ANDROID_KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`).
- Old update system (`/api/android-version`, the old `update-banner.tsx`) removed from the web app and replaced with one wired to the new native `AppUpdater` plugin.
- First real release, `v1.2.0`, tagged and published via the Actions workflow — `FinPlan.apk` attached, confirmed fetchable from the unauthenticated GitHub API exactly as `ReleaseChecker` calls it. Hit two signing issues along the way (both now resolved and documented in README's gotchas): a keystore/properties password mismatch, then a `KEY_ALIAS` GitHub secret that didn't match the keystore's actual alias.

**In progress / next steps:**
- Install `v1.2.0` (or an older build) on a real device, then verify the actual update experience once a *newer* tag is released: the native notification appears (may take up to 12 hours on its own, or immediately on app foreground/open), the in-app banner shows, download/install works, and login/data survive the update.
- Test the failure paths: no network, a release with no APK asset, installs-not-allowed (Settings → "Allow from this source").

**Known issues / blockers:** none currently. Gradle cannot be run from a sandboxed AI-agent shell in this environment (`Unable to establish loopback connection`, even with `--no-daemon`) — always run Gradle commands in a real terminal.

**Key architectural decisions:**
- The in-app updater UI (banner, version row) lives in the **web app** (`01-web-apps\finplan\app\mobile\update-banner.tsx`), not here — this repo has no local web content to put it in.
- This repo is public; the real app logic stays private in `01-web-apps\finplan`. See README's "Key decisions & gotchas" for the full reasoning.
