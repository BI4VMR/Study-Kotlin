@file:Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")

package net.bi4vmr.tool.kotlin.file.userdata

/*
 * 平台公共能力接口。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
internal expect object Platform {

    /**
     * 获取知名数据目录。
     *
     * @param[type] 数据类型。
     * @return 目录路径。
     */
    fun getKnownDataPath(type: KnownDataType): String

    /**
     * 获取应用数据目录。
     *
     * @param[appName] 应用名称。
     * @param[type] 数据类型。
     * @return 目录路径。
     */
    fun getAppDataPath(appName: String, type: AppDataType): String
}
