package net.bi4vmr.tool.kotlin.external.adb.common.exceptions

/**
 * 远程调用异常。
 *
 * 通用异常类，表示所有类型的业务异常。
 * TODO 迁移后删除
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
@Deprecated("Use [ADBException] instead, which is more specific and descriptive.")
class RPCException(message: String? = null) : Exception(message)
