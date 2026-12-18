package com.qplay.app.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * sha256 文本解析与 pm install 输出解析（技术方案 §5.5-6 / §5.6-2）。
 */
class UpdateIoParsersTest {

    @Test
    fun `bare hex token parses`() {
        val hex = "c6f6492d4afc5e31386f5e3f78c5072833bd11daba9dd17cba0ebf8f483b8cd3"
        assertEquals(hex, Sha256Text.parseHex(hex))
        assertEquals(hex, Sha256Text.parseHex("$hex\n"))
    }

    @Test
    fun `hex with path suffix parses to first token`() {
        // 0.1.4 式带路径后缀格式：`hex *releases/xxx.apk`
        val hex = "c6f6492d4afc5e31386f5e3f78c5072833bd11daba9dd17cba0ebf8f483b8cd3"
        assertEquals(hex, Sha256Text.parseHex("$hex *releases/MiAuto-0.1.4.apk"))
    }

    @Test
    fun `uppercase and mixed text parse case-insensitively`() {
        val hex = "c6f6492d4afc5e31386f5e3f78c5072833bd11daba9dd17cba0ebf8f483b8cd3"
        assertEquals(hex, Sha256Text.parseHex("SHA256 = ${hex.uppercase()}\n"))
        assertTrue(Sha256Text.matches(hex.uppercase(), hex))
    }

    @Test
    fun `unparseable sha256 text yields null`() {
        assertNull(Sha256Text.parseHex(null))
        assertNull(Sha256Text.parseHex(""))
        assertNull(Sha256Text.parseHex("   "))
        assertNull(Sha256Text.parseHex("no hash here"))
        assertNull(Sha256Text.parseHex("tooShort1234"))
        assertFalse(Sha256Text.matches(null, "abc"))
        assertFalse(Sha256Text.matches("abc", null))
    }

    @Test
    fun `pm success output`() {
        assertTrue(PmOutput.isSuccess("Success\n"))
        assertTrue(PmOutput.isSuccess("Success"))
        assertFalse(PmOutput.isSuccess("Failure [INSTALL_FAILED_UPDATE_INCOMPATIBLE: ...]"))
        // 路径里恰好含 Success 字样不算成功（按行精确匹配）
        assertFalse(PmOutput.isSuccess("/sdcard/Success.apk\nFailure [INSTALL_FAILED_INVALID_APK]"))
    }

    @Test
    fun `pm failure reason extraction`() {
        assertEquals(
            "INSTALL_FAILED_UPDATE_INCOMPATIBLE",
            PmOutput.failureReason("Failure [INSTALL_FAILED_UPDATE_INCOMPATIBLE: blah]")
        )
        assertEquals(
            "INSTALL_FAILED_INVALID_APK",
            PmOutput.failureReason("pkg: /x\nFailure [INSTALL_FAILED_INVALID_APK: Failed to parse]")
        )
        assertNull(PmOutput.failureReason("Success"))
        assertNull(PmOutput.failureReason("Error: unknown command"))
    }

    @Test
    fun `apk file name guard rejects traversal and junk`() {
        assertEquals(
            "MiAuto-0.1.10.1.apk",
            apkFileName("https://github.com/nuking303/DPcar/releases/download/v0.1.10.1/MiAuto-0.1.10.1.apk")
        )
        assertEquals("MiAuto-0.1.10.1.apk", apkFileName("https://github.com/x/y/MiAuto-0.1.10.1.apk?token=abc"))
        assertNull(apkFileName("https://github.com/x/../../etc/passwd"))
        assertNull(apkFileName("https://github.com/x/MiAuto-0.1.10.1-debug.apk.part"))
        assertNull(apkFileName(""))
    }
}
