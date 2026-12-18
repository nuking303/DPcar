package com.qplay.app.update

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * [SignatureCheck.sameFingerprints] 单测门禁。
 *
 * 背景（2026-10-25 车机实测）：QCX Android 10 上 `getPackageArchiveInfo` 不回填
 * signingInfo，旧逻辑读到 0 张证书直接判 SIGNATURE_MISMATCH，拦死签名匹配的正常
 * 升级。修复后指纹读取带 GET_SIGNATURES 回退链；本测试锁住纯比对语义：
 * 「任一侧读不出 → 宁可不装」，读得出则要求待装集合为当前集合的子集。
 */
class SignatureCheckTest {

    private val certA = "aaaa"
    private val certB = "bbbb"

    // #1 当前应用读不出签名 → 不通过（宁可不装）
    @Test
    fun `empty current fails`() {
        assertFalse(SignatureCheck.sameFingerprints(emptySet(), setOf(certA)))
    }

    // #2 待装包读不出签名 → 不通过（本次车机误判路径：0 张证书必须仍然拦截）
    @Test
    fun `empty archive fails`() {
        assertFalse(SignatureCheck.sameFingerprints(setOf(certA), emptySet()))
    }

    // #3 双侧都读不出 → 不通过
    @Test
    fun `both empty fails`() {
        assertFalse(SignatureCheck.sameFingerprints(emptySet(), emptySet()))
    }

    // #4 单证书完全一致 → 通过
    @Test
    fun `same single cert passes`() {
        assertTrue(SignatureCheck.sameFingerprints(setOf(certA), setOf(certA)))
    }

    // #5 签名轮换：待装包证书在当前证书历史内 → 通过
    @Test
    fun `rotated cert in history passes`() {
        assertTrue(SignatureCheck.sameFingerprints(setOf(certA, certB), setOf(certB)))
    }

    // #6 待装包证书不在当前集合内（真·签名不匹配）→ 拦截
    @Test
    fun `foreign cert is rejected`() {
        assertFalse(SignatureCheck.sameFingerprints(setOf(certA), setOf(certB)))
    }

    // #7 待装包多证书，其中一张陌生 → 拦截（all 语义）
    @Test
    fun `partial match with extra foreign cert is rejected`() {
        assertFalse(SignatureCheck.sameFingerprints(setOf(certA), setOf(certA, certB)))
    }
}
