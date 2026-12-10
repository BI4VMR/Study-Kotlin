package net.bi4vmr.tool.kotlin.external.adb.common.exceptions

import net.bi4vmr.tool.kotlin.external.adb.common.enums.ADBErrors

/**
 * ADB 异常。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
class ADBException @JvmOverloads constructor(

    /**
     * 异常编码。
     *
     * 可在 [ADBErrors] 中查找对应的枚举获取详情。
     */
    val code: Int = ADBErrors.UNKNOWN.code,

    /**
     * 异常消息。
     */
    message: String = ADBErrors.UNKNOWN.message
) : RuntimeException(message)
