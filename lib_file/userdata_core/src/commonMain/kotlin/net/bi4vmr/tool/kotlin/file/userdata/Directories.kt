package net.bi4vmr.tool.kotlin.file.userdata

/**
 * 知名目录。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
enum class Directories {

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
     * - Android 平台：没有该目录，将返回文档目录。
     */
    DESKTOP;
}
