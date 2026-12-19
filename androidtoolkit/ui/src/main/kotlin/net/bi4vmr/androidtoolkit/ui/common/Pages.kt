package net.bi4vmr.androidtoolkit.ui.common

import androidx.compose.ui.graphics.vector.ImageVector
import net.bi4vmr.androidtoolkit.res.*
import net.bi4vmr.androidtoolkit.ui.common.icon.Icons
import org.jetbrains.compose.resources.StringResource

/**
 * 页面。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
enum class Pages(

    /**
     * 标签文本资源。
     */
    val titleRes: StringResource,

    /**
     * 图标。
     */
    val icon: ImageVector
) {

    /**
     * 主页。
     */
    GENERAL(Res.string.common_home, Icons.Home),

    /**
     * 屏幕管理。
     */
    DISPLAY(Res.string.common_display, Icons.Screen),

    /**
     * 文件管理。
     */
    FILE(Res.string.common_files, Icons.File),

    /**
     * 应用管理。
     */
    APP(Res.string.common_apps, Icons.Apps),

    /**
     * 后台任务。
     */
    TASK(Res.string.common_tasks, Icons.Tasks),

    /**
     * 设置。
     */
    SETTING(Res.string.common_setting, Icons.Settings),

    /**
     * 关于。
     */
    ABOUT(Res.string.common_about, Icons.Info);
}
