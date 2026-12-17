# Handoff

**Current status & active branch:** `main`. The GitHub Releases auto-update system is built and the pipeline verified end to end, but **`v1.2.0` and `v1.2.1` are unusable** — Play Protect hard-blocks installing them (see below). `READ_SMS` has been removed on `main` to fix this, but no release has been tagged from that fixed state yet. Do that next before anything else.

**Recently completed:**
- Repo initialized in git for the first time, pushed to new public repo `ysmpixel/finplan-android`.
- Six native updater classes added under `com.ysmpixel.finplan.updater`, wired into `MainActivity`.
- Release signing configured and verified (real signed `FinPlan.apk` builds locally via `build-apk.ps1`).
- All four GitHub Actions secrets set (`ANDROID_KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`).
- Old update system (`/api/android-version`, the old `update-banner.tsx`) removed from the web app and replaced with one wired to the new native `AppUpdater` plugin.
- Released `v1.2.0`/`v1.2.1` — pipeline mechanics verified end to end (signed build, publish, unauthenticated GitHub API fetch all work). Hit and resolved two signing issues along the way (keystore/properties password mismatch, then a mismatched `KEY_ALIAS` secret) — documented in README's gotchas.
- **Found Google Play Protect hard-blocks installing the app** — `READ_SMS` + `REQUEST_INSTALL_PACKAGES` together trip its malware heuristic, no "install anyway" option. This is why the device testing below was stuck for a while on what looked like a Capacitor plugin-registration bug but wasn't — the device was silently still running an old build the whole time. Removed `READ_SMS` and unregistered `SmsReaderPlugin` (unfinished feature, not otherwise in use) to fix it.

**In progress / next steps:**
- Tag and push a new release (e.g. `v1.2.2`) from the current `main` (post-`READ_SMS`-removal), then actually confirm it installs on a real device without a Play Protect block.
- Once installed, verify the real update experience with a subsequent release: native notification, in-app banner, download/install, login/data surviving the update.
- Test the failure paths: no network, a release with no APK asset, installs-not-allowed (Settings → "Allow from this source").
- If SMS reading is ever revisited, expect to hit the Play Protect block again — there may be no clean way around it for a sideloaded (non-Play-Store) APK.

**Known issues / blockers:** none currently. Gradle cannot be run from a sandboxed AI-agent shell in this environment (`Unable to establish loopback connection`, even with `--no-daemon`) — always run Gradle commands in a real terminal.

**Key architectural decisions:**
- The in-app updater UI (banner, version row) lives in the **web app** (`01-web-apps\finplan\app\mobile\update-banner.tsx`), not here — this repo has no local web content to put it in.
- This repo is public; the real app logic stays private in `01-web-apps\finplan`. See README's "Key decisions & gotchas" for the full reasoning.
