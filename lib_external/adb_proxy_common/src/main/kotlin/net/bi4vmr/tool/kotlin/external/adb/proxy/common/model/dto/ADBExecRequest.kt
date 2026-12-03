package net.bi4vmr.tool.kotlin.external.adb.proxy.common.model.dto

import kotlinx.serialization.Serializable

/**
 * 远程 ADB 命令请求参数。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
@Serializable
data class ADBExecRequest(

    /**
     * 设备序列号。
     */
    val sn: String,

    /**
     * 命令语句。
     */
    val command: String,

    /**
     * 是否重定向错误输出。
     *
     * 默认不重定向。
     */
    val redirectError: Boolean = false
)
