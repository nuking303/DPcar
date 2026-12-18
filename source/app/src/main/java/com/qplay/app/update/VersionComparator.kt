package com.qplay.app.update

/**
 * versionName 分段数值比较（纯函数，单测门禁）。
 *
 * **不使用 versionCode 做客户端判定**：更新源（GitHub Releases）以 versionName / tag 为准，不依赖 versionCode
 * （release 正文里的 "versionCode 20" 只是人类文本），故按 versionName 归一化后逐段数值比较：
 *
 *  1. 剥前导 `v`（tag 形如 `v0.1.10.1`）；
 *  2. 取第一个 `-` 之前的部分 —— 本地 debug 包为 `0.1.10.2-debug`，远端允许
 *     `0.1.11-preview` 式后缀 tag，归一化后都归到 `0.1.x`；
 *  3. 按 `.` 切分，逐段转 Int 比较；段数不等时短侧补 0（`0.1.10` vs `0.1.10.0` 相等）；
 *  4. 归一化后任一段非数字 → 整体无效（[compare] 返回 null）—— 宁可不提示也不误判。
 *
 * 降级保护由系统兜底：`pm install -r` 与系统安装界面都拒绝同签名更低 versionCode 的包。
 */
object VersionComparator {

    /**
     * 归一化：剥前导 v/V，取第一个 '-' 之前的部分。无法归一化（空串）返回 null。
     */
    fun normalize(versionName: String): String? {
        var v = versionName.trim()
        if (v.startsWith("v") || v.startsWith("V")) v = v.substring(1)
        v = v.substringBefore('-').trim()
        return v.ifEmpty { null }
    }

    /**
     * 归一化后逐段数值比较。
     *
     * **先整体校验再比较**：任一段非数字即返回 null —— 不能边比边验，
     * 否则 `0.1.x` 会在碰到坏段之前就因 `1 > 0` 提前返回，把无效版本判成有效。
     *
     * @return 负数表示 a 旧于 b，0 相等，正数表示 a 新于 b；任一侧无法归一化或含非数字段返回 null。
     */
    fun compare(a: String, b: String): Int? {
        val na = normalize(a) ?: return null
        val nb = normalize(b) ?: return null
        val sa = na.split('.').map { it.trim().toIntOrNull() ?: return null }
        val sb = nb.split('.').map { it.trim().toIntOrNull() ?: return null }
        val n = maxOf(sa.size, sb.size)
        for (i in 0 until n) {
            val ia = sa.getOrNull(i) ?: 0
            val ib = sb.getOrNull(i) ?: 0
            if (ia != ib) return if (ia < ib) -1 else 1
        }
        return 0
    }

    /** versionName 是否可参与比较（归一化后每段都是数字）。 */
    fun isValid(versionName: String): Boolean = compare(versionName, "0") != null

    /**
     * 取版本最高的一项（数据源可能返回多页/多个候选，按版本号取 max 而非信任 DOM 顺序）。
     * 无效版本一律跳过；全无效返回 null。
     */
    fun max(releases: List<RemoteRelease>): RemoteRelease? {
        var best: RemoteRelease? = null
        for (r in releases) {
            if (!isValid(r.versionName)) continue
            if (best == null) {
                best = r
                continue
            }
            val c = compare(r.versionName, best.versionName) ?: continue
            if (c > 0) best = r
        }
        return best
    }
}
