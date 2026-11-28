# DUO Tube production-readiness progress

Last repository audit: 2026-11-29. This log supersedes older pending/completion statements below; use the evidence in the current section as the source of truth.

## Latest verified source/build baseline

At code SHA `196e71f4438643cd95c9dbe6fbf3024c58a487e7`:

- CI `46172657661`: successful (build/tests).
- QA APK workflow `46172657571`: successful; APKs built, signature/certificate and `.qa` package-ID checks passed, tests passed.
- GitLab mirror `46172657539`: workflow success but push skipped; `GITLAB_TOKEN` is not configured.
- QA artifact ID `15274731628` (`DUO-QA-APK`), ZIP SHA-256 `6993311a5d4f579d2bb0903d6456877adc1fb6dd6ae043bad98a0d4b3bb8adc9`. Downloaded and ZIP-integrity checked locally. Contents: arm64-v8a, armeabi-v7a and universal QA APKs. CI verified the pinned QA certificate and `.qa` application IDs.
- Artifact expiry: 2026-12-12 UTC. QA/debug-signed only; not a production APK and cannot update the production package.

Subsequent commit `01cd384` fixes the About Share text's literal `\\n` to a real newline. Documentation commits follow; their CI/APK runs must be rechecked before calling the new main SHA verified.

## Backlog status

- [x] **WhatsApp Status in-app viewer:** image/video full-screen dialog, close/save actions, video pause on lifecycle pause and cleanup on dismiss/dispose. Status label uses file metadata; owner/contact name is not guessed. Build passed on baseline; device verification remains.
- [x] **About release checker:** calls GitHub Releases API on demand, filters draft/prerelease, compares numeric versions, shows update/current/unknown/offline states and official release link. Comparator unit tests passed. No automatic download/install.
- [ ] **Swipe-down mini-player:** not implemented. Existing video gestures route vertical swipes to brightness/volume, horizontal swipes to seek; explicit collapse/PiP/floating flow exists. Audit and device-test gesture arbitration before adding swipe-down.
- [x] **Gallery/Play in-app media:** Gallery photos use in-app viewer; Gallery and Play/library videos use in-app player. Explicit user-selected “Open with” actions remain system chooser actions.
- [x] **Share app:** About Share includes installed version and official releases URL. A newline bug was fixed in commit `01cd384`; latest code validation pending.
- [ ] **Crash investigation:** no stack trace, logcat or reproducible case provided. No crash root cause claimed.
- [ ] **DUO media folder:** current default public folder is `Download/QuickTube`; app-private fallback is `QuickTube`. Existing file-path/database records remain legacy paths; no move/migration is implemented. New downloaded files use DUO branding. Need a non-destructive compatibility migration decision and tests.
- [ ] **Privacy/security:** no telemetry SDK; analytics implementation is no-op. Voice-search microphone permission is on-demand. Gallery media permissions are scoped. WebView Safe Browsing, mixed-content blocking, third-party-cookie restriction and SSL-error cancellation are present. Residual review: JavaScript bridges `QtSniffer`/`QtFetch` on arbitrary pages, global cleartext HTTP enabled, broad FileProvider path scope, exported MediaSession, and device permission/runtime testing.
- [ ] **Release QA:** main CI and QA APK baseline passed; production signing fingerprint has not been confirmed by a successful release signature verification. No public Release and no `production` branch. GitLab mirror push skipped due missing token. Real-device QA not performed.

## Verified workflow history and resolved regressions

- Launcher icon regression: corrupted PNG mipmaps caused AAPT2 crashes. Launcher resources were replaced with vector XML and the manifest restored; subsequent main CI/QA workflows passed.
- Release version comparator: an initial test expected the wrong sign. Corrected in `196e71f`; CI passed.
- Status viewer state syntax regression: fixed earlier; the malformed state declaration was the root cause of that compile failure.
- QA build package identity is `.qa`, separated from production. QA signing certificate is pinned in the workflow and checked by CI.

## Security/config findings

- `android:usesCleartextTraffic="true"` is still global for user-directed HTTP browsing/download compatibility. Residual risk.
- FileProvider currently includes external-storage root, app files and cache roots. Narrowing requires auditing actual consumers and preserving file-sharing flows.
- `QtSniffer` and `QtFetch` JavaScript interfaces are attached to the browser WebView. Origin/navigation isolation has not been proven; review before production.
- Media playback service is exported for MediaSession/external controls by design; foreground playback and wake-lock behavior need device QA.
- Crash reporting is disabled. This avoids telemetry but means crash diagnosis requires user-supplied logcat/reproduction evidence.

## Next batches

1. Recheck CI, QA APK workflow, artifacts and logs for the latest main SHA after share-text/doc updates; resolve any regression.
2. Review WebView bridge exposure and FileProvider paths; implement only a defensible restriction that preserves supported features.
3. Audit gesture routing and integrate swipe-down collapse/minimize with existing floating player/PiP after tests.
4. Audit DUO media folder/default path and implement a safe migration only with collision handling and database/file-path compatibility.
5. Complete device QA, production signing verification, release review and mirror configuration. Do not publish until blockers are resolved.
