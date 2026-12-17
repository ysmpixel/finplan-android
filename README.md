# FinPlan Android
**Type:** mobile app | **Status:** working debug build | **Last updated:** 2026-11-07

## What it does
A real installable Android app for FinPlan (the personal finance dashboard at `01-web-apps\finplan`). It's a Capacitor-wrapped WebView pointed at `https://perfinplan.netlify.app/mobile` — a dedicated, restricted mobile screen in the same web app (not a separate codebase or backend), not the full desktop site. That screen shows only Cash on Hand and Monthly Budget vs Actual, plus a form to add a cash transaction (Spent or Received) — no access to the rest of the app (Transactions, Accounts, Admin, etc.) from here.

## Tech stack & versions
- Capacitor (`@capacitor/core`, `@capacitor/cli`, `@capacitor/android`), wrapping an Android WebView.
- Builds with Gradle via Android Studio's bundled JDK (`C:\Program Files\Android\Android Studio\jbr`) and the Android SDK at `C:\Users\ManojAcharya\AppData\Local\Android\Sdk`.
- No local web assets are actually used at runtime — `capacitor.config.json`'s `server.url` makes the WebView load the live Netlify URL directly. `www/index.html` is a placeholder only (Capacitor's tooling requires the folder to exist).

## How to run
1. Build the debug APK: `cd android && ./gradlew.bat assembleDebug` (set `JAVA_HOME` to the Android Studio JBR and `ANDROID_HOME` to the SDK path first).
2. The APK lands at `android/app/build/outputs/apk/debug/app-debug.apk`.
3. Install on a phone: enable "Install unknown apps" for whatever app you transfer it with, then open the APK file on the phone. Or install via `adb install app-debug.apk` with the phone connected and USB debugging on.
4. Logging in, session persistence, and all data are identical to the web app — same login, same account, same transactions.

## Project structure
- `android/` — the generated native Android project (Gradle, manifest, resources). This is what actually builds.
- `capacitor.config.json` — the one file that matters most: `server.url` points at the live site.
- `www/` — unused placeholder, required by Capacitor's tooling.
- `android/app/src/main/res/mipmap-*/ic_launcher*.png` — app icon, generated from the same FinPlan monogram design as the web app's favicon (dark teal badge, white "F"). Flat PNGs only — adaptive-icon XML was deliberately removed to avoid a shape/mask mismatch, since the flat icon already has its rounded-square shape baked in.

## Current state
- Re-pointed 2026-11-07 at `/mobile` (a new dedicated screen built in the web app specifically for this app) instead of the site root, per the user's request for a focused cash-only mobile experience. Rebuilt successfully and delivered to the user.
- Created 2026-11-04. Capacitor + Android project scaffolded, icon generated and installed, pointed at production (`perfinplan.netlify.app`).
- First debug build succeeded (`android/app/build/outputs/apk/debug/app-debug.apk`, ~4 MB). Had to be run from a real PowerShell terminal — building it through an AI tool's sandboxed shell failed with a JDK Unix-domain-socket error (`Unable to establish loopback connection`) that doesn't occur in a normal terminal session.

## Next steps
- Confirm the debug APK installs and runs correctly on a real device, including login, session persistence across app restarts, and the Android back button behaving sensibly within the web app's own navigation.
- Decide if this should ever go further (Play Store listing, release signing, push notifications) or stay a personal sideloaded APK.

## Key decisions & gotchas
- This app has no offline mode and no local data of its own — it requires network access to `perfinplan.netlify.app` to do anything, exactly like opening that URL in a mobile browser. That's intentional: zero data-sync complexity, perfect parity with the web app, by construction.
- If the web app's domain ever changes, update `server.url` in `capacitor.config.json` and rebuild.
- A full native rewrite (separate Kotlin UI calling the same API) was considered and explicitly rejected in favor of this approach, given the web app's size (~15 screens/flows) — see chat history for that discussion.
- Gradle builds must be run from a real terminal (PowerShell), not through an AI coding tool's sandboxed shell — see "Current state" above.

## Changelog (newest first)
- 2026-11-07 - Re-pointed `server.url` at `https://perfinplan.netlify.app/mobile` (a new restricted mobile screen: Cash on Hand, Monthly Budget vs Actual, add-cash-transaction only) instead of the full site. Rebuilt and delivered to the user.
- 2026-11-04 - First debug build succeeded (run manually in PowerShell after the sandboxed-shell build failed). APK delivered to the user.
- 2026-11-04 - Created project: Capacitor + Android scaffold, FinPlan monogram icon, pointed at production.

## AI handoff notes (read this first)
- Read this README fully before editing anything.
- This app has no business logic of its own to break — almost everything lives in `01-web-apps\finplan` instead. Treat changes here as infrastructure (build config, icon, native shell), not features.
- After every change, update "Current state", the changelog and the date above.
- Save exported AI chats to `ai-chats/` as `YYYY-MM-DD_tool_topic.md`.
