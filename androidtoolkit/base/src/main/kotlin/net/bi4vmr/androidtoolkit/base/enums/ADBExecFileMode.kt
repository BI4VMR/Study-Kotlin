package net.bi4vmr.androidtoolkit.base.enums

/**
 * ADB 可执行文件选择模式。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
enum class ADBExecFileMode(

    /**
     * 配置编码。
     */
    val code: Int
) {

    /**
     * 程序内置。
     */
    INTERNAL(1),

    /**
     * 自动侦测。
     */
    AUTO(2),

    /**
     * 用户定义。
     */
    USER(3);


    companion object {

        /**
         * 根据编码获取枚举。
         *
         * @param[input] 编码。
         * @return 枚举，若无匹配项则返回 [INTERNAL]。
         */
        fun fromCode(input: Int): ADBExecFileMode =
            entries.firstOrNull { it.code == input } ?: INTERNAL
    }
}
