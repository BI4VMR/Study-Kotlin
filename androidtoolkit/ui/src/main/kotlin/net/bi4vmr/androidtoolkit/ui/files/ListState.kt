package net.bi4vmr.androidtoolkit.ui.files

/**
 * 文件列表状态。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
enum class ListState {

    /**
     * 正在加载。
     */
    LOADING,

    /**
     * 加载成功。
     *
     * 可以从 `folderContentFlow` 获取与监听子项列表。
     */
    SUCCESS,

    /**
     * 加载失败。
     */
    ERROR;
}
