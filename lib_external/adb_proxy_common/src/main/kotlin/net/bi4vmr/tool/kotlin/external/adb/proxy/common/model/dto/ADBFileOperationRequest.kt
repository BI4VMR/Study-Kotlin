package net.bi4vmr.tool.kotlin.external.adb.proxy.common.model.dto

import kotlinx.serialization.Serializable

/**
 * 请求：文件系统操作。
 *
 * 适用于需要指明设备、目标路径及递归选项的操作。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
@Serializable
data class ADBFileOperationRequest(

    /**
     * 设备序列号。
     */
    val sn: String,

    /**
     * 目标路径。
     */
    val path: String,

    /**
     * 是否递归操作。
     */
    val recursive: Boolean = true
)
