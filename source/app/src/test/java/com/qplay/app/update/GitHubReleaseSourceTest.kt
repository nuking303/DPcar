package com.qplay.app.update

import org.json.JSONArray
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.ConscryptMode

/**
 * [GitHubReleaseSource.parseReleases] 纯解析单测（DPCar 0.1.0）：
 * 资产命名约定 `DPcar-{ver}.apk` + `DPcar-{ver}.apk.sha256`，两者齐全才算可用，按最高版本取。
 */
@RunWith(RobolectricTestRunner::class)
@ConscryptMode(ConscryptMode.Mode.OFF)
class GitHubReleaseSourceTest {

    private val source = GitHubReleaseSource { }

    @Test
    fun `parses complete release and maps asset urls`() {
        val json = JSONArray(
            """
            [
              {
                "tag_name": "v0.1.0",
                "draft": false,
                "assets": [
                  {"name": "DPcar-0.1.0.apk", "browser_download_url": "https://github.com/nuking303/DPcar/releases/download/v0.1.0/DPcar-0.1.0.apk"},
                  {"name": "DPcar-0.1.0.apk.sha256", "browser_download_url": "https://github.com/nuking303/DPcar/releases/download/v0.1.0/DPcar-0.1.0.apk.sha256"}
                ]
              }
            ]
            """.trimIndent()
        )
        val list = source.parseReleases(json)
        assertEquals(1, list.size)
        val r = list[0]
        assertEquals("0.1.0", r.versionName)
        assertEquals("https://github.com/nuking303/DPcar/releases/download/v0.1.0/DPcar-0.1.0.apk", r.apkUrl)
        assertEquals("https://github.com/nuking303/DPcar/releases/download/v0.1.0/DPcar-0.1.0.apk.sha256", r.sha256Url)
        assertEquals("0.1.0", VersionComparator.max(list)?.versionName)
    }

    @Test
    fun `skips release without sha256 asset and picks highest version`() {
        val json = JSONArray(
            """
            [
              {
                "tag_name": "v0.2.0",
                "assets": [
                  {"name": "DPcar-0.2.0.apk", "browser_download_url": "https://github.com/nuking303/DPcar/releases/download/v0.2.0/DPcar-0.2.0.apk"}
                ]
              },
              {
                "tag_name": "v0.1.1",
                "assets": [
                  {"name": "DPcar-0.1.1.apk", "browser_download_url": "https://github.com/nuking303/DPcar/releases/download/v0.1.1/DPcar-0.1.1.apk"},
                  {"name": "DPcar-0.1.1.apk.sha256", "browser_download_url": "https://github.com/nuking303/DPcar/releases/download/v0.1.1/DPcar-0.1.1.apk.sha256"}
                ]
              },
              {
                "tag_name": "v0.1.0",
                "draft": true,
                "assets": [
                  {"name": "DPcar-0.1.0.apk", "browser_download_url": "u1"},
                  {"name": "DPcar-0.1.0.apk.sha256", "browser_download_url": "u2"}
                ]
              }
            ]
            """.trimIndent()
        )
        val list = source.parseReleases(json)
        assertEquals(1, list.size)
        assertEquals("0.1.1", VersionComparator.max(list)?.versionName)
        assertTrue(source.parseReleases(JSONArray("[]")).isEmpty())
    }

    @Test
    fun `ignores invalid tag and mismatched asset names`() {
        val json = JSONArray(
            """
            [
              {"tag_name": "nightly", "assets": []},
              {"tag_name": "v0.3.0", "assets": [{"name": "QPlay-0.3.0.apk", "browser_download_url": "u"}]}
            ]
            """.trimIndent()
        )
        assertTrue(source.parseReleases(json).isEmpty())
    }
}
