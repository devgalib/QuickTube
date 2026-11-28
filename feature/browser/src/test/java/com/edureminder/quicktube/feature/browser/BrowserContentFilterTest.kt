package com.edureminder.quicktube.feature.browser

import org.junit.Assert.assertFalse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BrowserContentFilterTest {
    @Test
    fun blocksKnownAdultDomainsAndTheirSubdomains() {
        assertTrue(duoBlockedUrl("https://pornhub.com/"))
        assertTrue(duoBlockedUrl("https://www.xvideos.com/video"))
        assertTrue(duoBlockedUrl("https://subdomain.onlyfans.com/path"))
        assertTrue(duoBlockedUrl("http://xnxx.com/"))
    }

    @Test
    fun hostMatchingDoesNotBlockLookalikeSuffixes() {
        assertFalse(duoBlockedUrl("https://notpornhub.com/"))
        assertFalse(duoBlockedUrl("https://pornhub.com.example.org/"))
        assertFalse(duoBlockedUrl("https://example.org/?site=pornhub.com"))
    }

    @Test
    fun normalizesWwwAndTrailingDot() {
        assertTrue(duoBlockedUrl("https://www.pornhub.com./"))
    }

    @Test
    fun blocksExplicitSearchTermsIncludingEncodedTerms() {
        assertTrue(duoBlockedUrl("https://search.example/?q=nsfw"))
        assertTrue(duoBlockedUrl("https://search.example/?q=adult-content"))
        assertTrue(duoBlockedUrl("https://search.example/?q=%70%6f%72%6e"))
        assertTrue(duoBlockedUrl("https://search.example/?q=%2570%256f%2572%256e"))
    }

    @Test
    fun blocksStandaloneSexTermInUrlPathOrQuery() {
        assertTrue(duoBlockedUrl("https://search.example/?q=sex"))
        assertTrue(duoBlockedUrl("https://example.org/sex/"))
    }

    @Test
    fun doesNotBlockSexAsPartOfAnOrdinaryWord() {
        assertFalse(duoBlockedUrl("https://example.org/?q=sexton"))
        assertFalse(duoBlockedUrl("https://example.org/?q=sexiness"))
    }

    @Test
    fun doesNotBlockOrdinaryUrlsOrWordsAsSubstrings() {
        assertFalse(duoBlockedUrl("https://youtube.com/watch?v=abc"))
        assertFalse(duoBlockedUrl("https://instagram.com/"))
        assertFalse(duoBlockedUrl("https://example.org/?q=important"))
        assertFalse(duoBlockedUrl("https://example.org/?q=horn"))
    }
    @Test
    fun webViewBridgeAcceptsOnlyBoundedHttpUrls() {
        assertEquals("https://cdn.example/video.mp4", safeBridgeHttpUrl(" https://cdn.example/video.mp4 "))
        assertEquals("http://media.example/file", safeBridgeHttpUrl("http://media.example/file"))
        assertNull(safeBridgeHttpUrl("javascript:alert(1)"))
        assertNull(safeBridgeHttpUrl("data:video/mp4;base64,abc"))
        assertNull(safeBridgeHttpUrl("file:///etc/passwd"))
        assertNull(safeBridgeHttpUrl("https://user:pass@example.com/video"))
        assertNull(safeBridgeHttpUrl("https://example.com/" + "x".repeat(4100)))
        assertNull(safeBridgeHttpUrl("not a url"))
    }
}
