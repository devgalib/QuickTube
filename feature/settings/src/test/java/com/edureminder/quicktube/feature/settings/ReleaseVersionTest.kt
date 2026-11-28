package com.edureminder.quicktube.feature.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReleaseVersionTest {
    @Test fun comparesNumericComponentsNotLexically() {
        assertEquals(-1, compareVersions("1.9.9", "v1.10.0"))
        assertEquals(-1, compareVersions("v2.1", "2.1.1"))
        assertEquals(0, compareVersions("1.2.0", "v1.2"))
    }

    @Test fun acceptsBuildSuffixAndRejectsNonNumericTags() {
        assertEquals(0, compareVersions("1.2.3+build7", "v1.2.3"))
        assertNull(compareVersions("unknown", "v1.2.3"))
        assertNull(compareVersions("1.2.3", "release-latest"))
    }
}
