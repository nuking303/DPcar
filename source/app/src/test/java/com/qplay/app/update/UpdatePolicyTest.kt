package com.qplay.app.update

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * [UpdatePolicy] 单测门禁：对齐技术方案 §5.4 十条矩阵 + URL 信任校验。
 */
class UpdatePolicyTest {

    private fun release(
        version: String,
        apkUrl: String = "https://github.com/nuking303/DPcar/releases/download/v$version/DPcar-$version.apk",
        sha256Url: String = "https://github.com/nuking303/DPcar/releases/download/v$version/DPcar-$version.apk.sha256"
    ) = RemoteRelease(version, apkUrl, sha256Url)

    private fun UpdateDecision.isAvailable() = this is UpdateDecision.UpdateAvailable

    // #1 远端 null（解析失败）→ InvalidSource
    @Test
    fun `null remote is invalid source`() {
        assertTrue(UpdatePolicy("0.1.10.2").decide(null) is UpdateDecision.InvalidSource)
    }

    // #2 远端 == 本地 → UpToDate
    @Test
    fun `equal remote is up to date`() {
        assertTrue(UpdatePolicy("0.1.10.1").decide(release("0.1.10.1")) is UpdateDecision.UpToDate)
    }

    // #3 远端 > 本地（0.1.10.1 vs 0.1.9）→ UpdateAvailable
    @Test
    fun `newer remote is available`() {
        assertTrue(UpdatePolicy("0.1.9").decide(release("0.1.10.1")).isAvailable())
    }

    // #4 远端 < 本地 → UpToDate（防回退，不提示降级）
    @Test
    fun `older remote stays up to date`() {
        assertTrue(UpdatePolicy("0.1.10.1").decide(release("0.1.9")) is UpdateDecision.UpToDate)
    }

    // #5 段数不等补零（0.1.10 vs 0.1.10.0）→ UpToDate
    @Test
    fun `zero padded equal remote stays up to date`() {
        assertTrue(UpdatePolicy("0.1.10").decide(release("0.1.10.0")) is UpdateDecision.UpToDate)
    }

    // #6 远端带后缀（0.1.11-preview vs 本地 0.1.10.2）→ UpdateAvailable
    @Test
    fun `remote suffix is normalized before compare`() {
        assertTrue(UpdatePolicy("0.1.10.2").decide(release("0.1.11-preview")).isAvailable())
    }

    // #7 本地带后缀（本地 0.1.10.2-debug vs 远端 0.1.10.1）→ UpToDate
    @Test
    fun `local debug suffix is normalized before compare`() {
        assertTrue(UpdatePolicy("0.1.10.2-debug").decide(release("0.1.10.1")) is UpdateDecision.UpToDate)
    }

    // #8 归一化后仍非数字（0.1.x / 空串）→ InvalidSource
    @Test
    fun `non numeric version is invalid source`() {
        assertTrue(UpdatePolicy("0.1.10.2").decide(release("0.1.x")) is UpdateDecision.InvalidSource)
        assertTrue(UpdatePolicy("0.1.10.2").decide(release("")) is UpdateDecision.InvalidSource)
    }

    // #9 apkUrl 缺失/空 → InvalidSource
    @Test
    fun `blank apk url is invalid source`() {
        assertTrue(
            UpdatePolicy("0.1.10.2").decide(release("0.1.11", apkUrl = "")) is UpdateDecision.InvalidSource
        )
    }

    // #10 远端 versionName 含前导 v → 先剥前缀再比
    @Test
    fun `remote leading v is stripped before compare`() {
        val r = release("v0.1.11").copy(apkUrl = "https://github.com/nuking303/DPcar/releases/download/v0.1.11/DPcar-0.1.11.apk")
        assertTrue(UpdatePolicy("0.1.10.2").decide(r).isAvailable())
        assertTrue(UpdatePolicy("0.1.11").decide(r) is UpdateDecision.UpToDate)
    }

    // URL 注入防护：非 https / 非信任域 → InvalidSource
    @Test
    fun `untrusted apk url is invalid source`() {
        val policy = UpdatePolicy("0.1.10.2")
        val http = release("0.1.11").copy(apkUrl = "http://github.com/nuking303/DPcar/releases/download/v0.1.11/DPcar-0.1.11.apk")
        val evil = release("0.1.11").copy(apkUrl = "https://evil.example.com/MiAuto-0.1.11.apk")
        val lookalike = release("0.1.11").copy(apkUrl = "https://github.com.evil.com/DPcar-0.1.11.apk")
        assertTrue(policy.decide(http) is UpdateDecision.InvalidSource)
        assertTrue(policy.decide(evil) is UpdateDecision.InvalidSource)
        assertTrue(policy.decide(lookalike) is UpdateDecision.InvalidSource)
    }

    @Test
    fun `github release and asset hosts are trusted`() {
        val policy = UpdatePolicy("0.1.10.2")
        val r = release("0.1.11")
        assertTrue(policy.isTrustedUrl(r.apkUrl))
        assertTrue(policy.isTrustedUrl("https://objects.githubusercontent.com/github-production-release-asset/x.apk"))
        assertTrue(policy.isTrustedUrl("https://raw.githubusercontent.com/nuking303/DPcar/main/README.md"))
    }

    @Test
    fun `legacy gitee hosts are no longer trusted`() {
        val policy = UpdatePolicy("0.1.10.2")
        assertTrue(!policy.isTrustedUrl("https://gitee.com/deku772/QPlay/raw/master/releases/x.apk"))
        assertTrue(!policy.isTrustedUrl("https://foruda.gitee.com/attach_file/x.apk"))
    }

    // sha256Url 与 apkUrl 同边界校验：两个 URL 最终都会被 HttpURLConnection 直连
    @Test
    fun `untrusted sha256 url is invalid source`() {
        val policy = UpdatePolicy("0.1.10.2")
        val http = release("0.1.11").copy(sha256Url = "http://github.com/nuking303/DPcar/releases/download/v0.1.11/DPcar-0.1.11.apk.sha256")
        val evil = release("0.1.11").copy(sha256Url = "https://evil.example.com/x.sha256")
        val blank = release("0.1.11").copy(sha256Url = "")
        assertTrue(policy.decide(http) is UpdateDecision.InvalidSource)
        assertTrue(policy.decide(evil) is UpdateDecision.InvalidSource)
        assertTrue(policy.decide(blank) is UpdateDecision.InvalidSource)
    }
}
