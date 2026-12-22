package net.bi4vmr.androidtoolkit.ui.files

/**
 * 导航功能状态。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
data class NavigationState(

    /**
     * 是否可以浏览历史目录（后退）。
     */
    val canBack: Boolean,

    /**
     * 是否可以浏览历史目录（前进）。
     */
    val canForward: Boolean,

    /**
     * 是否可以进入父级目录。
     */
    val canUp: Boolean
) {

    companion object {

        /**
         * 默认状态。
         */
        val INIT = NavigationState(
            canBack = false,
            canForward = false,
            canUp = false
        )
    }
}
