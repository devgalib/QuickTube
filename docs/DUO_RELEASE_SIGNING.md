# DUO release signing

DUO Tube is a fork of QuickTube; the upstream Android signing key is not inherited. The production release certificate is pinned in `.github/workflows/release.yml` and must be confirmed against the actual keystore before any public release.

## Current configured fingerprint

The workflow currently expects this public SHA-256 certificate fingerprint:

`45f117b4c36b2c5c9592a50faa5c572c2415d7b3d25d0f4ea19eda980b5dc88c`

This value is the workflow's configured expectation—not yet a confirmed fingerprint from a successfully signature-verified production APK. A previous Release workflow validated the keystore/password/alias but failed during Android resource compilation before signature verification. Do not treat the pin as confirmed until a successful signed build verifies against it.

## Required GitHub Actions secrets

- `RELEASE_KEYSTORE_BASE64`
- `RELEASE_KEYSTORE_PASSWORD`
- `RELEASE_KEY_ALIAS`
- `RELEASE_KEY_PASSWORD`

Optional:

- `GOOGLE_SERVICES_JSON` (not required for telemetry; analytics/crash reporting are removed)

Never commit or share the keystore, passwords, base64 keystore contents, or private configuration. Keep at least two secure offline backups of the keystore and passwords in a password manager.

## Verify locally

On the maintainer's trusted computer, inspect the certificate:

```bash
keytool -list -v -keystore <keystore-file> -alias <alias>
```

Compare the SHA-256 fingerprint with the release workflow's `EXPECTED_CERT_SHA256`. After a successful Release workflow, also verify each APK with Android `apksigner` and confirm the public fingerprint matches. The release workflow itself checks the pin, signatures and v1 compatibility; do not publish if those checks fail.

Before establishing a key, check whether any DUO-signed APK has already been distributed privately or installed. Never generate a replacement key for an existing distribution without a verified compatible update path.
