package net.bi4vmr.tool.kotlin.file.userdata

/**
 * 知名数据目录。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
enum class KnownDataType {

    /**
     * 下载。
     */
    DOWNLOAD,

    /**
     * 文档。
     */
    DOCUMENT,

    /**
     * 图片。
     */
    PICTURE,

    /**
     * 音乐。
     */
    MUSIC,

    /**
     * 视频。
     */
    VIDEO,

    /**
     * 桌面。
     *
     * 平台特殊行为：
     *
     * - Android：没有该目录，实际指向文档目录。
     */
    DESKTOP;
}
