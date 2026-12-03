package net.bi4vmr.tool.kotlin.external.adb.common.constants

/**
 * 设备配置项。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
object Settings {

    object Key {

        /**
         * 开发者模式：全局开关。
         */
        const val DEV_MODE: String = "development_settings_enabled"

        /**
         * 开发者模式：显示触摸位置。
         */
        const val DEV_SHOW_TOUCHES: String = "show_touches"

        /**
         * 开发者模式：显示触摸座标。
         */
        const val DEV_SHOW_POINTER_LOCATION: String = "pointer_location"
    }

    object Value {

        /**
         * 开发者模式：全局开关 - 已启用。
         *
         * 其他值或空值均表示关闭。
         */
        const val DEV_MODE_ON: Int = 1

        /**
         * 开发者模式：显示触摸位置 - 已启用。
         *
         * 其他值或空值均表示关闭。
         */
        const val DEV_SHOW_TOUCHES_ON: Int = 1

        /**
         * 开发者模式：显示触摸座标 - 已启用。
         *
         * 其他值或空值均表示关闭。
         */
        const val DEV_SHOW_POINTER_LOCATION_ON: Int = 1
    }

    /**
     * 作用域。
     */
    enum class Scope(

        /**
         * ADB 命令行参数。
         */
        val cli: String
    ) {
        GLOBAL("global"),
        SYSTEM("system"),
        SECURE("secure");
    }
}
