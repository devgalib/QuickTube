# DUO Tube production readiness

Current state: **not production-ready yet**. This checklist reflects the repository and GitHub Actions evidence checked on 2026-11-29.

## Verified current-main build

- Main SHA: `196e71f4438643cd95c9dbe6fbf3024c58a487e7`.
- CI run `46172657661`: successful (build and unit tests).
- QA APK run `46172657571`: successful; optimized `.qa` APKs built, signatures and application IDs verified by workflow, tests passed, artifact uploaded.
- GitLab mirror run `46172657539`: workflow completed, but **mirror push skipped** because `GITLAB_TOKEN` is unset.
- QA artifact ID: `15274731628`, name `DUO-QA-APK`, ZIP SHA-256 `6993311a5d4f579d2bb0903d6456877adc1fb6dd6ae043bad98a0d4b3bb8adc9`. ZIP integrity was checked locally. It contains arm64, armeabi-v7a, and universal QA APKs.
- Artifact expires 2026-12-12 UTC. This is a QA/debug-signed build with `.qa` application ID; it is **not** a production release APK and cannot update a production package.

## Implemented and CI-verified (static/build evidence only)

- [x] Unique Android application ID: `com.savan5685k.duo`; QA ID is `com.savan5685k.duo.qa`.
- [x] Gallery photos use the in-app full-screen viewer; Gallery and Play/library video playback use the app player. Explicit “Open with” actions may still invoke Android's chooser by design.
- [x] WhatsApp Status images/videos open in an in-app full-screen dialog with close/save controls. Video pauses on lifecycle pause and stops when dismissed/disposed. The displayed label is a file name, not a guessed status-owner identity.
- [x] About checks the GitHub Releases API, ignores draft/prerelease entries, compares dotted numeric versions, shows offline/unknown status and links to official releases. Comparator tests pass. It does not download/install updates automatically.
- [x] Analytics/crash-reporting SDKs removed; analytics implementation is no-op. This is static dependency/config review, not packet-capture proof.
- [x] Microphone permission is declared for voice search and requested on demand; photo/video/audio permissions are scoped to gallery features, with legacy storage permissions limited to older Android versions.
- [x] WebView Safe Browsing enabled on supported Android, mixed content blocked, third-party cookies disabled, SSL errors cancelled, WebView permission requests denied.
- [x] QA workflow pins a debug signing certificate and verifies APK signature and `.qa` package IDs for every variant. ZIP integrity/checksum verified.

## Remaining release blockers and risks

- [ ] **Production certificate identity:** release workflow pins SHA-256 `45f117b4c36b2c5c9592a50faa5c572c2415d7b3d25d0f4ea19eda980b5dc88c`. Signing secrets/alias validation succeeded in an earlier Release run, but that run failed before APK signature verification. Confirm the actual keystore certificate fingerprint on a successful signed build before publishing.
- [ ] **No public Release:** repository has no `production` branch and no GitHub Release. Manual Release workflow defaults to build-only; public publishing requires the explicit `publish_release` input. Do not claim release availability.
- [ ] **Device QA:** install/update/reinstall, package coexistence, downloads, storage-full, permissions, Status Saver, voice search, Gallery, PiP/background audio, WebView and screen-size/rotation behavior have not been tested on a real device.
- [ ] **WebView bridge review:** `QtSniffer` and `QtFetch` JavaScript interfaces are attached to the browsing WebView. Review origin/navigation exposure and redesign or restrict before production; no allowlist was confirmed.
- [ ] **Cleartext traffic:** `usesCleartextTraffic=true` remains global for user-directed HTTP browser/downloader compatibility. Decide on policy and test before tightening.
- [ ] **FileProvider scope:** `file_paths.xml` exposes the external-storage root, app files root and cache root. Confirm actual consumers and narrow these paths where safe.
- [ ] **DUO media-folder migration:** default public folder remains `Download/QuickTube`; app-private fallback is also named `QuickTube`. Existing database file paths and legacy files have not been migrated. New files carry DUO branding in metadata/names. Audit and plan a non-destructive migration before changing defaults.
- [ ] **Swipe-down mini-player:** gesture-routing audit is incomplete. Current vertical gestures control brightness/volume; horizontal controls seek. Integrate swipe-down collapse only after conflict routing and existing floating/PiP behavior are device-tested.
- [ ] **Crash investigation:** no crash log, stack trace or reproducible case is available. No root cause is asserted.
- [ ] **Mirror:** GitLab workflow skipped its push because the repository secret `GITLAB_TOKEN` is missing; external maintainer configuration is needed.
- [ ] **License/source review:** verify GPLv3 obligations, upstream notices, third-party notices and distribution/source offer before publication.

## Final release checklist

- [x] CI and QA APK workflows green on exact current main SHA.
- [x] QA APKs package/signature checks passed; artifact archive integrity and SHA-256 verified.
- [ ] Successful production-signed build and certificate fingerprint confirmation.
- [ ] Device QA with Android version/device recorded; install/update/uninstall tests.
- [ ] Network/WebView/FileProvider security review/remediation.
- [ ] Folder compatibility migration review and data-preserving behavior.
- [ ] Crash evidence reviewed (if supplied/available).
- [ ] Release notes, licenses, source tag and checksums checked.
- [ ] GitLab mirror push verified (or mirror intentionally disabled/documented).
- [ ] Public Release explicitly approved and published.

This is a source/config/CI audit, not a runtime or independent security assessment.
