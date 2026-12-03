package net.bi4vmr.tool.kotlin.external.adb.common.model

/**
 * 界面焦点信息。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
data class FocusInfo(

    /**
     * 前台应用程序包名。
     *
     * 若解析失败则为空字符串。
     */
    @get:JvmName("getActivityPackage")
    val activityPackage: String = "",

    /**
     * 前台 Activity 类名。
     *
     * 若解析失败则为空字符串。
     */
    @get:JvmName("getActivityClass")
    val activityClass: String = "",

    /**
     * 前台 Activity Hash。
     *
     * 若解析失败则为空字符串。
     */
    @get:JvmName("getActivityHash")
    val activityHash: String = "",

    /**
     * 前台 Window 名称。
     *
     * 若解析失败则为空字符串。
     */
    @get:JvmName("getWindowName")
    val windowName: String = "",

    /**
     * 前台 Window Hash。
     *
     * 若解析失败则为空字符串。
     */
    @get:JvmName("getWindowHash")
    val windowHash: String = "",

    /**
     * 屏幕 ID。
     *
     * 若解析失败则为空字符串。
     */
    @get:JvmName("getDisplayID")
    val displayID: String = ""
) {

    /**
     * 前台 Activity 组件名称。
     */
    @get:JvmName("getComponentName")
    val componentName: String = "$activityPackage/$activityClass"


    /**
     * 获取前台 Activity 完整组件名称。
     *
     * 如果类名为 `.` 开头的简写形式，将其补全为完全限定名称。
     *
     * @return 组件名称。
     */
    fun getFullComponentName(): String {
        return if (activityClass.startsWith(".")) {
            "$activityPackage/$activityPackage$activityClass"
        } else {
            "$activityPackage/$activityClass"
        }
    }
}
