package net.bi4vmr.androidtoolkit.ui.files

import net.bi4vmr.androidtoolkit.res.Res
import net.bi4vmr.androidtoolkit.res.button_close
import org.jetbrains.compose.resources.StringResource

/**
 * 底部工具栏页面。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
enum class ToolbarTab(

    /**
     * 标签名称资源。
     */
    val labelRes: StringResource,

    /**
     * 设备未就绪时是否可用。
     */
    val enableIfDeviceNotReady: Boolean = false
) {

    /**
     * 设备选择器。
     */
    DEVICE(
        // TODO
        labelRes = Res.string.button_close,
        enableIfDeviceNotReady = true
    ),

    /**
     * 文件上传工具。
     */
    UPLOAD(
        // TODO
        labelRes = Res.string.button_close,
        enableIfDeviceNotReady = false
    );
}
