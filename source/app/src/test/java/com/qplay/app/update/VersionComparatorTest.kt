package com.qplay.app.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * [VersionComparator] 单测：归一化（剥 v、取 '-' 前）、分段数值比较、补零、无效源。
 */
class VersionComparatorTest {

    @Test
    fun `strip leading v`() {
        assertEquals("0.1.10.1", VersionComparator.normalize("v0.1.10.1"))
        assertEquals("0.1.10.1", VersionComparator.normalize("V0.1.10.1"))
    }

    @Test
    fun `suffix after dash is normalized away`() {
        assertEquals("0.1.11", VersionComparator.normalize("0.1.11-preview"))
        assertEquals("0.1.10.2", VersionComparator.normalize("0.1.10.2-debug"))
        assertEquals("0.1.10.2", VersionComparator.normalize("v0.1.10.2-debug"))
    }

    @Test
    fun `segment wise numeric compare`() {
        assertTrue(VersionComparator.compare("0.1.10.1", "0.1.9")!! > 0)
        assertTrue(VersionComparator.compare("0.1.9", "0.1.10.1")!! < 0)
        assertEquals(0, VersionComparator.compare("0.1.10", "0.1.10.0"))
        assertTrue(VersionComparator.compare("0.2.0", "0.1.99")!! > 0)
    }

    @Test
    fun `equal versions compare zero`() {
        assertEquals(0, VersionComparator.compare("0.1.10.1", "0.1.10.1"))
        assertEquals(0, VersionComparator.compare("v0.1.10.1", "0.1.10.1-debug"))
    }

    @Test
    fun `non numeric segment is invalid`() {
        assertNull(VersionComparator.compare("0.1.x", "0.1.9"))
        assertNull(VersionComparator.compare("0.1.9", "0.1.x"))
        assertNull(VersionComparator.compare("", "0.1.9"))
        assertNull(VersionComparator.normalize(""))
        assertNull(VersionComparator.normalize("v"))
        assertFalse(VersionComparator.isValid("0.1.x"))
        assertFalse(VersionComparator.isValid(""))
    }

    @Test
    fun `max picks highest valid release`() {
        val releases = listOf(
            RemoteRelease("0.1.9", "https://github.com/x/a.apk", "https://github.com/x/a.sha256"),
            RemoteRelease("0.1.11-preview", "https://github.com/x/b.apk", "https://github.com/x/b.sha256"),
            RemoteRelease("0.1.10.1", "https://github.com/x/c.apk", "https://github.com/x/c.sha256"),
            RemoteRelease("0.1.bad", "https://github.com/x/d.apk", "https://github.com/x/d.sha256"),
        )
        assertEquals("0.1.11-preview", VersionComparator.max(releases)?.versionName)
    }

    @Test
    fun `max skips invalid and returns null when all invalid`() {
        assertNull(VersionComparator.max(listOf(RemoteRelease("0.1.x", "u", "s"))))
        assertNull(VersionComparator.max(emptyList()))
    }
}
