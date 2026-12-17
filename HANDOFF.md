# Handoff

**Current status & active branch:** `main`. The GitHub Releases auto-update system is built, released as `v1.2.3`, and **confirmed installing cleanly on a real device** — Play Protect no longer blocks it, and the app opens normally (home screen, version row showing v1.2.3, working "Check for updates"). `v1.2.0` through `v1.2.2` remain unusable (they still had `REQUEST_INSTALL_PACKAGES`/`READ_SMS`) but that's moot now that `v1.2.3` is the real baseline. Remaining work is verifying the actual update-received experience (notification, banner, browser-download) with a subsequent release — see next steps.

**Recently completed:**
- Repo initialized in git for the first time, pushed to new public repo `ysmpixel/finplan-android`.
- Six native updater classes added under `com.ysmpixel.finplan.updater`, wired into `MainActivity`.
- Release signing configured and verified (real signed `FinPlan.apk` builds locally via `build-apk.ps1`).
- All four GitHub Actions secrets set (`ANDROID_KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`).
- Old update system (`/api/android-version`, the old `update-banner.tsx`) removed from the web app and replaced with one wired to the new native `AppUpdater` plugin.
- Released `v1.2.0`/`v1.2.1` — pipeline mechanics verified end to end (signed build, publish, unauthenticated GitHub API fetch all work). Hit and resolved two signing issues along the way (keystore/properties password mismatch, then a mismatched `KEY_ALIAS` secret) — documented in README's gotchas.
- **Found Google Play Protect hard-blocks installing the app.** This is why device testing was stuck for a while on what looked like a Capacitor plugin-registration bug but wasn't — the device was silently still running an old build the whole time, never the new one. First suspected `READ_SMS` + `REQUEST_INSTALL_PACKAGES` together; removed `READ_SMS` (v1.2.2) and it **still blocked** — `REQUEST_INSTALL_PACKAGES` alone is apparently enough on this app/device. Removed the native self-install flow entirely (`ApkDownloader.java` deleted, `AppUpdaterPlugin.downloadAndInstall` removed, permission dropped); the app now opens the browser for the download instead, same as the original pre-GitHub-Releases system (which was never flagged).

**In progress / next steps:**
- Tag a release *newer* than `v1.2.3` (e.g. `v1.2.4`) to actually exercise the update-detection path on the device now running v1.2.3: confirm the native notification appears (immediately on app foreground, or up to 12h via the background check), the in-app banner shows, tapping "Download update" opens the browser to the right GitHub release URL, and the manually-installed update preserves login/data.
- Test the failure paths: no network, a release with no APK asset.
- If SMS reading or any other sensitive permission is ever revisited, expect to risk the Play Protect block again — a sideloaded (non-Play-Store) APK may have no clean way around it; a Play Store listing or a Google false-positive appeal may be the only real options.

**Known issues / blockers:** none currently. Gradle cannot be run from a sandboxed AI-agent shell in this environment (`Unable to establish loopback connection`, even with `--no-daemon`) — always run Gradle commands in a real terminal.

**Key architectural decisions:**
- The in-app updater UI (banner, version row) lives in the **web app** (`01-web-apps\finplan\app\mobile\update-banner.tsx`), not here — this repo has no local web content to put it in.
- This repo is public; the real app logic stays private in `01-web-apps\finplan`. See README's "Key decisions & gotchas" for the full reasoning.
