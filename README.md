# FinPlan Android
**Type:** mobile app | **Status:** live, with a real signed release pipeline | **Last updated:** 2026-12-17 (latest)

## What it does
A real installable Android app for FinPlan (the personal finance dashboard at `01-web-apps\finplan`). It's a Capacitor-wrapped WebView pointed at `https://perfinplan.netlify.app/mobile` — a dedicated, restricted mobile screen in the same web app (not a separate codebase or backend), not the full desktop site. That screen shows only Cash on Hand and Monthly Budget vs Actual, plus a form to add a cash transaction (Spent or Received) — no access to the rest of the app (Transactions, Accounts, Admin, etc.) from here.

## Tech stack & versions
- Capacitor (`@capacitor/core`, `@capacitor/cli`, `@capacitor/android`), wrapping an Android WebView.
- Builds with Gradle via Android Studio's bundled JDK (`C:\Program Files\Android\Android Studio\jbr`) and the Android SDK at `C:\Users\ManojAcharya\AppData\Local\Android\Sdk`.
- No local web assets are actually used at runtime — `capacitor.config.json`'s `server.url` makes the WebView load the live Netlify URL directly. `www/index.html` is a placeholder only (Capacitor's tooling requires the folder to exist).

## How to run
1. Debug build: `cd android && ./gradlew.bat assembleDebug` (set `JAVA_HOME` to the Android Studio JBR and `ANDROID_HOME` to the SDK path first), or just run `.\build-apk.ps1` from the repo root — it does both, and builds a signed release if `android/keystore.properties` exists, debug otherwise.
2. Debug APK lands at `android/app/build/outputs/apk/debug/app-debug.apk`; `build-apk.ps1` copies its output to `FinPlan.apk` in the repo root either way.
3. Install on a phone: enable "Install unknown apps" for whatever app you transfer it with, then open the APK file on the phone. Or install via `adb install FinPlan.apk` with the phone connected and USB debugging on.
4. Logging in, session persistence, and all data are identical to the web app — same login, same account, same transactions.

## How to release
1. Bump the version in your head (not in a file — the workflow derives it from the tag).
2. Commit and push any pending changes to `main`.
3. Tag it: `git tag v1.2.0 && git push origin v1.2.0` (bump the number as appropriate).
4. Watch the build: `gh run watch --repo ysmpixel/finplan-android`.
5. Confirm it published: `gh release view v1.2.0 --repo ysmpixel/finplan-android` — should show `FinPlan.apk` attached.
6. Installed apps with an older version get a notification within 12 hours (or immediately on next app open) offering to download and install it in place.

## Project structure
- `android/` — the generated native Android project (Gradle, manifest, resources). This is what actually builds.
- `android/app/src/main/java/com/ysmpixel/finplan/updater/` — the auto-update system: checks GitHub Releases (`ysmpixel/finplan-android`), schedules a 12-hour background check via WorkManager, posts a native notification, downloads and installs the APK. The in-app banner/version-row UI for this lives in the **web app** instead (`01-web-apps\finplan\app\mobile\update-banner.tsx`), since this app has no local web UI of its own to put it in — see "Key decisions & gotchas".
- `capacitor.config.json` — the one file that matters most: `server.url` points at the live site.
- `www/` — unused placeholder, required by Capacitor's tooling.
- `android/app/src/main/res/mipmap-*/ic_launcher*.png` — app icon, generated from the same FinPlan monogram design as the web app's favicon (dark teal badge, white "F"). Flat PNGs only — adaptive-icon XML was deliberately removed to avoid a shape/mask mismatch, since the flat icon already has its rounded-square shape baked in.
- `.github/workflows/release.yml` — pushing a `v*` tag builds a signed release APK and publishes it as a GitHub Release with `FinPlan.apk` attached.
- `build-apk.ps1` — local build script; signs the build if `android/keystore.properties` exists (gitignored, not present in a fresh checkout — see "Key decisions & gotchas").

## Current state
- 2026-12-17 (latest) — Removing `READ_SMS` alone (v1.2.2) did **not** clear the Play Protect block — same full block, no override, on a build with `REQUEST_INSTALL_PACKAGES` as the only even-slightly-sensitive permission left. Concluded `REQUEST_INSTALL_PACKAGES` itself is enough to trip it for a sideloaded, unknown-publisher app (possibly compounded by this app's identity already being flagged from an earlier build). Removed the entire native self-install flow (`ApkDownloader.java` deleted, `downloadAndInstall` removed from `AppUpdaterPlugin`) — the app now just opens the release's APK/HTML URL in the system browser, the same approach the original pre-GitHub-Releases update system always used and was never flagged for. Not yet tag-released or installed on a device — see Next steps.
- 2026-12-17 (later) — Found that installing the new build was being silently hard-blocked by Google Play Protect the whole time (not a code bug) — `READ_SMS` + `REQUEST_INSTALL_PACKAGES` together match a common malware permission pattern closely enough to trip its heuristic scanner, with no override available. Removed `READ_SMS` and unregistered `SmsReaderPlugin` (never-finished feature anyway) — this alone turned out to be insufficient (see entry above).
- 2026-12-17 — Added a real GitHub Releases-based auto-update system (native WorkManager periodic check, notification, in-app download/install), replacing the old `/api/android-version`-based one. Initialized this repo in git for the first time (it was never version-controlled before) and pushed it as a new **public** repo, `ysmpixel/finplan-android` — public because the updater's GitHub API check can't embed a token. This repo has no business logic or secrets of its own (that stays private in `01-web-apps\finplan`), so making it public cost nothing. Tagged and published the first real release, `v1.2.0` — pipeline verified fully end to end, including the unauthenticated public API call the app itself makes.
- Re-pointed 2026-11-07 at `/mobile` (a new dedicated screen built in the web app specifically for this app) instead of the site root, per the user's request for a focused cash-only mobile experience. Rebuilt successfully and delivered to the user.
- Created 2026-11-04. Capacitor + Android project scaffolded, icon generated and installed, pointed at production (`perfinplan.netlify.app`).
- First debug build succeeded (`android/app/build/outputs/apk/debug/app-debug.apk`, ~4 MB). Had to be run from a real PowerShell terminal — building it through an AI tool's sandboxed shell failed with a JDK Unix-domain-socket error (`Unable to establish loopback connection`) that doesn't occur in a normal terminal session; the same is true of every Gradle invocation, including unit tests, confirmed again 2026-12-17.

## Next steps
- Tag and push a new release (e.g. `v1.2.3`) now that the native self-install flow and `REQUEST_INSTALL_PACKAGES` are both removed, then confirm it actually installs without a Play Protect block on a real device — `v1.2.0` through `v1.2.2` cannot be used for this, they all still carry it.
- Once an install succeeds, confirm the full device-side update experience: native notification appears, in-app banner shows, tapping it opens the browser to the right URL, and the manually-installed update preserves login/data.
- Confirm the Android back button behaves sensibly within the web app's own navigation.

## Key decisions & gotchas
- This app has no offline mode and no local data of its own — it requires network access to `perfinplan.netlify.app` to do anything, exactly like opening that URL in a mobile browser. That's intentional: zero data-sync complexity, perfect parity with the web app, by construction.
- If the web app's domain ever changes, update `server.url` in `capacitor.config.json` and rebuild.
- A full native rewrite (separate Kotlin UI calling the same API) was considered and explicitly rejected in favor of this approach, given the web app's size (~15 screens/flows) — see chat history for that discussion.
- Gradle builds must be run from a real terminal (PowerShell), not through an AI coding tool's sandboxed shell — see "Current state" above.
- **The auto-updater's in-app UI lives in the web app, not here.** Because this app has no local web content (it's a remote WebView), the banner/version-row/"Check for updates" button that talks to the native `AppUpdater` Capacitor plugin is in `01-web-apps\finplan\app\mobile\update-banner.tsx`, not in this repo's (unused) `www/`. Changing that UI means editing the web app, not this one.
- `android/keystore.properties` and `C:\Keys\finplan-release.jks` are **not in this repo** (gitignored) and won't exist on a fresh checkout — release builds silently fall back to an unsigned debug build without them. The signing key lives only on this machine (backed up separately) and as the base64-encoded `ANDROID_KEYSTORE_BASE64` GitHub secret; losing both means starting over with a new key, which breaks in-place updates for everyone already installed.
- This repo is **public** (required for the update-check API call to work without embedding a token), but contains no business logic or secrets — just the Capacitor/Gradle wrapper shell and the updater. The real app logic stays private in `01-web-apps\finplan`.
- Signing gotchas hit setting this up (2026-12-17), in case they recur: (1) a password typed into `keystore.properties` has to match `keytool`'s password **exactly** — a mismatch fails with a `BadPaddingException`/`UnrecoverableKeyException` deep in the stack, not an obvious "wrong password" message; (2) the `KEY_ALIAS` GitHub secret has to match the alias the keystore was actually generated with (here, `finplan`) — a mismatch fails release builds specifically (not local ones, since local reads the same `keystore.properties` consistently) with "No key with alias '***' found in keystore". Use `gh secret set NAME --body "value"` rather than the interactive prompt to avoid typos.
- **`REQUEST_INSTALL_PACKAGES` alone gets a sideloaded app hard-blocked by Google Play Protect** ("App blocked to protect your device", no "Install anyway" option) on this specific app/device. Originally found with `READ_SMS` also present (that pairing — OTP interception + self-update — is a textbook malware pattern), but removing `READ_SMS` by itself did **not** clear the block, so `REQUEST_INSTALL_PACKAGES` is itself enough to trip it here, possibly combined with this app's package/signing identity already being flagged from an earlier build. There's no in-app permission fix for this — the native self-install flow (`ApkDownloader`, `downloadAndInstall`) was removed entirely; the updater now opens the browser instead, the same way the original pre-GitHub-Releases system always did (and was never flagged for). If a true one-tap in-app install is ever wanted again, expect to need either a Play Store listing or a Google false-positive appeal — a sideloaded APK requesting this permission appears to be a lost cause on its own.
- `SmsReaderPlugin.java` is still in the codebase but **unregistered** (not called from `MainActivity`) for exactly the reason above — the class itself is harmless dead code, but the manifest permission it needs is not currently requested.

## Changelog (newest first)
- 2026-12-17 (latest) - Removing `READ_SMS` alone didn't clear the Play Protect block; `REQUEST_INSTALL_PACKAGES` turned out to be enough on its own. Deleted the native self-install flow entirely (`ApkDownloader.java`, `AppUpdaterPlugin.downloadAndInstall`) and the now-unused `updates/` FileProvider cache path; the web app (`update-banner.tsx`) now opens the APK/release URL in the system browser instead, matching the original pre-GitHub-Releases update system's approach.
- 2026-12-17 (later) - Removed `READ_SMS` and unregistered `SmsReaderPlugin` after discovering Google Play Protect hard-blocks installs with that permission combined with `REQUEST_INSTALL_PACKAGES` (the updater's own permission) — no "install anyway" override, confirmed via a real device. Not Play Protect's fault specifically being wrong: that exact pairing is a legitimate red flag (SMS access + self-update is a common malware pattern), so removing the unused permission is the correct fix rather than trying to work around the block.
- 2026-12-17 - Added a GitHub Releases-based auto-update system (adapted from Step Tracker's implementation): native WorkManager periodic check + notification + in-app download/install (`android/app/src/main/java/com/ysmpixel/finplan/updater/`), version/signing plumbing in `build.gradle`, `build-apk.ps1`, and `.github/workflows/release.yml`. Initialized git for this project for the first time and pushed it to a new public repo, `ysmpixel/finplan-android`. Generated the release signing key, verified a real signed build locally, and set the four GitHub Actions secrets. Replaced the old `/api/android-version`-based update banner in the web app with one that talks to the new native plugin.
- 2026-11-07 - Re-pointed `server.url` at `https://perfinplan.netlify.app/mobile` (a new restricted mobile screen: Cash on Hand, Monthly Budget vs Actual, add-cash-transaction only) instead of the full site. Rebuilt and delivered to the user.
- 2026-11-04 - First debug build succeeded (run manually in PowerShell after the sandboxed-shell build failed). APK delivered to the user.
- 2026-11-04 - Created project: Capacitor + Android scaffold, FinPlan monogram icon, pointed at production.

## AI handoff notes (read this first)
- Read this README fully before editing anything.
- This app has no business logic of its own to break — almost everything lives in `01-web-apps\finplan` instead. Treat changes here as infrastructure (build config, icon, native shell), not features.
- After every change, update "Current state", the changelog and the date above.
- Save exported AI chats to `ai-chats/` as `YYYY-MM-DD_tool_topic.md`.
