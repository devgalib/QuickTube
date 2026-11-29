# DUO Tube Production Candidate RC1

## Candidate
- Base commit: `64fda2b1de8e36b0e95a18f938657e3a857adf3f`
- Candidate branch: `production`
- Public release: **Not authorized/published by this checklist**

## Verification gates
- [ ] Production signing secrets are present and validated by release workflow
- [ ] Release keystore certificate matches pinned fingerprint
- [ ] arm64-v8a APK built and verified
- [ ] armeabi-v7a APK built and verified
- [ ] Universal APK built and verified
- [ ] v1/v2 signature checks pass
- [ ] SHA-256 checksums generated
- [ ] QA on a physical device completed
- [ ] Security review completed (cleartext HTTP, WebView JS bridge, permissions, exported components)
- [ ] Final release approval

The release workflow is configured to upload signed APKs as a short-lived artifact. A public GitHub Release is only published when explicitly requested through the workflow's `publish_release` input.