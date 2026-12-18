package com.qplay.app.update

/**
 * 远端发布件 —— 数据源层（{@link UpdateSource}）的唯一产出，纯数据类。
 *
 * SDK 类型不进策略层：本类只含基本类型，[UpdatePolicy] 与 [VersionComparator] 只认它。
 *
 * @property versionName 原始 versionName（已剥 v 前缀；可能带 -preview 等后缀，
 *   比较时归一化，见 [VersionComparator]）
 * @property apkUrl https 直链，形如
 *   `https://gitee.com/guo-zhc/MiAuto/releases/download/v0.1.10.1/MiAuto-0.1.10.1.apk`
 * @property sha256Url raw 校验文件链接，形如
 *   `https://gitee.com/guo-zhc/MiAuto/raw/master/releases/MiAuto-0.1.10.1.apk.sha256`
 */
data class RemoteRelease(
    val versionName: String,
    val apkUrl: String,
    val sha256Url: String
)

/**
 * 失败分类（跨层类型化契约）。
 *
 * 下载器 / 安装分发器 / 调度器都按 kind 归类失败，UI 只按 kind 映射文案 ——
 * **不匹配 reason 字符串**：文案一改（标点/大小写）就会静默退化成通用提示。
 * reason 字符串仅进日志，给人看；kind 给代码看。
 */
enum class UpdateFailKind {
    /** 网络错误 / 非 2xx / 超时 / 文件超过大小上限。 */
    NETWORK,

    /** 空间不足（StatFs 预检或流式写超上限）。 */
    SPACE,

    /** sha256 缺失或不匹配。 */
    CHECKSUM,

    /** 待装包签名与当前应用不一致。 */
    SIGNATURE_MISMATCH,

    /** 目录创建 / rename 等文件操作失败。 */
    FILE_IO,

    /** 下载完成但投屏会话已开始 —— 推迟安装（安装包保留）。 */
    CAST_ACTIVE,

    /** 其他（含未预期异常）。 */
    OTHER
}

/**
 * 检测决策。UI 与调度层只认这四种结果，不接触数据源细节。
 */
sealed class UpdateDecision {

    /** 远端就是本地（或更旧）—— 防回退，不提示降级。 */
    object UpToDate : UpdateDecision()

    /**
     * 数据源解析失败 / 字段缺失 / URL 不信任。
     *
     * 静默放弃，下轮再试：绝不抛异常打断调用方，也绝不凭猜测提示升级。
     */
    object InvalidSource : UpdateDecision()

    /** 发现可升级版本。 */
    data class UpdateAvailable(val release: RemoteRelease) : UpdateDecision()
}
