# Releasing DUO Tube

No public GitHub Release is currently published. The repository currently has `main` and `customization/duo-branding`; there is no `production` branch.

## Release workflow behavior

Workflow: [Release](../.github/workflows/release.yml)

- A push to a `production` branch runs the signed build, but the public publish step is not enabled for push events.
- Manual `workflow_dispatch` runs build signed APKs and upload a QA artifact by default.
- The `publish_release` checkbox must be explicitly enabled to publish a GitHub Release. Publishing is intentionally not automatic from main.
- The workflow version is `appVersionBase` from `gradle.properties` plus the GitHub run number. The tag is `vX.Y.Z`.
- The workflow restores the release keystore from repository secrets and validates the alias before building. It verifies every APK against the pinned release certificate and requires v1 (JAR) signing as well as the modern signature checks.
- Outputs are per-ABI arm64-v8a and armeabi-v7a APKs plus a universal APK; SHA-256 sidecars are generated. A release is published only after assets are uploaded.

## Required repository secrets

Required for a signed build:

- `RELEASE_KEYSTORE_BASE64`
- `RELEASE_KEYSTORE_PASSWORD`
- `RELEASE_KEY_ALIAS`
- `RELEASE_KEY_PASSWORD`

`GOOGLE_SERVICES_JSON` is optional. DUO's current build has no analytics or crash-reporting SDK and does not require Firebase telemetry configuration.

Never commit the keystore, passwords, base64 keystore data, or private configuration. Keep secure offline backups and store passwords in a password manager. Do not replace the pinned signing fingerprint with an unverified value.

## Update checking and sharing

The About screen checks the public GitHub Releases API for the newest published stable release (drafts and prereleases are ignored), compares the installed version with the release tag and displays a status. It opens the official Releases page; it does **not** download, install or replace the APK automatically.

The About Share action includes DUO Tube, installed version and the official Releases URL. If no public release exists, the URL still points to the official Releases page.

## QA builds

The QA workflow builds three installable APKs with a separate `.qa` application ID and a pinned debug certificate. They can coexist with the production package but are not production-signed and cannot update the production installation. Artifact retention is limited; check the run's artifact expiry before sharing it.

## Release approval

Before enabling `publish_release`, follow [Production readiness](PRODUCTION_READINESS.md): verify the production signing certificate, run device QA, complete the security review, check licenses and release notes, and verify the signed assets and checksums. Do not publish from a failing or stale build.
