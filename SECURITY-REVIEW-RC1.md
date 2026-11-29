# DUO Tube RC1 Security Review

**Reviewed ref:** production (RC1 candidate)  
**Scope:** Android manifest, browser WebView configuration, JS bridge input handling, adult-content URL filter, sign-in WebView, privacy statements.  
**Review type:** Source review only; no dynamic penetration test or independent device test was performed.

## Summary

No confirmed exploit was identified in this source review. The user has chosen to **defer SR-01 and SR-02 for the current RC1**, accepting the documented residual risks for now. This is a temporary risk acceptance—not a statement that the findings are fixed or that the security review is fully passed.

## Findings

### SR-01 — App-wide cleartext HTTP allowance
**Severity:** Medium (configuration risk; impact depends on user-directed HTTP use)  
**Status:** Deferred / risk accepted for RC1; follow-up required before reassessing public-release security readiness.

AndroidManifest.xml sets android:usesCleartextTraffic=true. This enables cleartext HTTP networking broadly across app components and libraries, not just the browser. HTTP is retained for user-entered/shared links and downloader compatibility, so disabling it outright may break intended features.

**Residual risk accepted for RC1:** HTTP traffic is unencrypted and can potentially be intercepted or modified on the network.  
**Follow-up:** Inventory HTTP consumers and migrate network libraries to HTTPS where supported. If the product continues to support HTTP links, document the risk clearly and consider separating user-directed browser traffic from app/service networking where architecture permits. Do not silently disable HTTP without regression testing.

### SR-02 — WebView JavaScript interfaces exposed to page scripts
**Severity:** Medium (attack surface; mitigations observed)  
**Status:** Deferred / risk accepted for RC1; follow-up required before reassessing public-release security readiness.

The browser registers QtSniffer and QtFetch JavaScript interfaces on WebViews that load arbitrary user-requested websites. This is inherently broad because WebView interfaces are visible to page scripts. Observed mitigations include:
- QtSniffer.report bounds JSON length and video count/source count.
- Bridge media URLs are restricted to bounded HTTP(S), reject userinfo and non-HTTP schemes.
- QtFetch.fetchResult requires UUID format and resolves only pending requests; response text is size-bounded.
- SSL errors are cancelled; Safe Browsing is enabled where platform support exists; mixed content is disabled.
- Browser permissions are denied.

**Residual risk accepted for RC1:** A malicious or compromised page may attempt to misuse exposed bridge functionality; no exploit was confirmed in this source review.  
**Follow-up:** Review whether interfaces can be reduced further, ideally by isolating media sniffing to trusted origins or using a safer message channel with origin verification when supported. Avoid exposing unnecessary interfaces in sign-in or auxiliary WebViews. Keep bridges narrowly scoped and regression-test extraction behavior.

### SR-03 — Exported entry points
**Severity:** Low / expected functionality

MainActivity is exported for launcher and supported YouTube URL handling; ShareActivity is exported for text sharing. Both are expected external entry points. The app routes shared URLs through URL extraction and adult-content filtering in the bulk-link path; continue validating external intents and avoid trusting extras.

### SR-04 — Adult-content filter limitations
**Severity:** Informational / product limitation

The browser filter blocks known adult hosts and explicit terms in URL text. Tests cover domain lookalikes, encoded terms, and bridge URL scheme restrictions. It is not a classifier for content hosted on otherwise allowed domains; this limitation is documented.

## Positive controls observed

- allowBackup=false
- No installer permission found in the reviewed manifest.
- SSL certificate errors are cancelled, not overridden.
- WebView mixed content is blocked.
- WebView permission requests are denied.
- Safe Browsing is enabled on supported Android versions.
- FileProvider is non-exported and grants URI permissions.
- Player activities and job service are non-exported.
- Adult URL filter tests cover representative edge cases.
- Privacy document states no analytics/crash SDKs and describes user-directed network activity.

## Release recommendation

**Security gate: partially complete; SR-01 and SR-02 deferred with residual risk accepted for RC1 by user direction.** This does not mean the findings are fixed, nor does it constitute a penetration test or a complete security pass. Before any public release, revisit the deferred findings, document the release decision, and perform targeted regression testing. Physical-device QA is user-reported and not independently repeated in this review.
