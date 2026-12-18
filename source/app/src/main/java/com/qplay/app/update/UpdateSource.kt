package com.qplay.app.update

import com.andrerinas.openheadunit.utils.AppLog
import org.json.JSONArray
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

/**
 * 数据源（IO 层）：拉取远端最新发布件。实现绝不抛异常打断调用方 —— 失败一律返回 null，
 * 由 [UpdatePolicy] 归一成 InvalidSource（静默放弃，下轮再试）。
 */
interface UpdateSource {

    /** @return 最新发布件；解析失败 / 网络失败返回 null（已留 INFO 日志） */
    fun fetchLatest(): RemoteRelease?
}

/**
 * 数据源共用的 HTTP 细节（超时、重定向跟随、UA）。
 */
internal object HttpSupport {

    /** 请求 UA（GitHub API 要求带 User-Agent，否则 403）。 */
    const val USER_AGENT =
        "Mozilla/5.0 (Linux; Android 14; Pixel) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"

    private const val CONNECT_TIMEOUT_MS = 10_000
    private const val READ_TIMEOUT_MS = 60_000

    /** 文本响应（网页 / sha256 文件）大小上限：防劫持响应把进程撑爆。 */
    private const val MAX_TEXT_CHARS = 2 * 1024 * 1024

    /**
     * GET 一段文本。302 链必须跟随（GitHub Release 资产会重定向到 objects.githubusercontent.com 的短期签名 URL）。
     *
     * @return 响应体；网络错误 / 非 2xx / 超限返回 null（调用方负责记日志）
     */
    fun getText(url: String): String? {
        var conn: HttpURLConnection? = null
        return try {
            conn = open(url)
            val code = conn.responseCode
            if (code !in 200..299) {
                AppLog.w("更新检测：HTTP $code ← $url")
                return null
            }
            val stream = conn.inputStream ?: return null
            BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { reader ->
                val sb = StringBuilder()
                val buf = CharArray(8 * 1024)
                var overflow = false
                while (true) {
                    val n = reader.read(buf)
                    if (n < 0) break
                    if (sb.length + n > MAX_TEXT_CHARS) {
                        overflow = true
                        break
                    }
                    sb.append(buf, 0, n)
                }
                if (overflow) {
                    AppLog.w("更新检测：响应超过 $MAX_TEXT_CHARS 字符上限，已截断：$url")
                }
                sb.toString()
            }
        } catch (e: Exception) {
            AppLog.w("更新检测：HTTP GET 失败 $url → ${e.javaClass.simpleName}: ${e.message}")
            null
        } finally {
            conn?.disconnect()
        }
    }

    private fun open(url: String): HttpURLConnection {
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.connectTimeout = CONNECT_TIMEOUT_MS
        conn.readTimeout = READ_TIMEOUT_MS
        conn.instanceFollowRedirects = true
        conn.setRequestProperty("User-Agent", USER_AGENT)
        conn.setRequestProperty("Accept-Language", "en-US,en;q=0.9")
        return conn
    }
}

/**
 * DPCar 0.1.0：GitHub Releases 数据源（仓库 nuking303/DPcar）。
 *
 * 无鉴权调用 GitHub REST `repos/{owner}/{repo}/releases`（公开仓库 60 次/小时/IP）。
 * 资产命名约定：`DPcar-{版本}.apk` + 同名 `.sha256`；两者都存在的 release 才算可用，
 * 多个可用 release 按 VersionComparator 取最高版本（不信任 API 返回顺序）。
 */
class GitHubReleaseSource(
    private val log: (String) -> Unit = { AppLog.i(it) }
) : UpdateSource {

    override fun fetchLatest(): RemoteRelease? {
        val body = HttpSupport.getText(API_URL) ?: run {
            log("更新检测[github]：Releases API 拉取失败（网络/超时/限流），本轮放弃")
            return null
        }
        val arr = try {
            JSONArray(body)
        } catch (e: Exception) {
            log("更新检测[github]：返回不是 JSON 数组（${e.message}），本轮放弃")
            return null
        }
        val found = parseReleases(arr)
        if (found.isEmpty()) {
            log("更新检测[github]：无可用发布（需同时包含 DPcar-{ver}.apk 与 DPcar-{ver}.apk.sha256）")
            return null
        }
        val best = VersionComparator.max(found)
        log("更新检测[github]：命中 ${found.size} 个发布，取最高版本 ${best?.versionName}")
        return best
    }

    /** 纯解析（无 IO），单测可直接喂 JSON。 */
    fun parseReleases(arr: JSONArray): List<RemoteRelease> {
        val out = mutableListOf<RemoteRelease>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            if (obj.optBoolean("draft", false)) continue
            val tag = obj.optString("tag_name").takeIf { it.isNotEmpty() } ?: continue
            if (!VersionComparator.isValid(tag)) continue
            val ver = tag.removePrefix("v")
            val apkName = "DPcar-$ver.apk"
            val shaName = "$apkName.sha256"
            var apkUrl: String? = null
            var shaUrl: String? = null
            val assets = obj.optJSONArray("assets") ?: continue
            for (j in 0 until assets.length()) {
                val a = assets.optJSONObject(j) ?: continue
                val name = a.optString("name")
                val url = a.optString("browser_download_url")
                if (name == apkName && url.isNotEmpty()) apkUrl = url
                if (name == shaName && url.isNotEmpty()) shaUrl = url
            }
            if (apkUrl == null || shaUrl == null) {
                log("更新检测[github]：tag=$tag 缺少资产 $apkName 或 $shaName，跳过")
                continue
            }
            out += RemoteRelease(versionName = ver, apkUrl = apkUrl, sha256Url = shaUrl)
        }
        return out
    }

    private companion object {
        const val API_URL = "https://api.github.com/repos/nuking303/DPcar/releases?per_page=30"
    }
}
