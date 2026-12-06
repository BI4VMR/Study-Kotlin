package net.bi4vmr.tool.kotlin.file.userdata

/*
 * 平台公共能力接口。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */

/**
 * 获取知名目录的路径。
 *
 * @param[type] 目录类型。
 * @return 目录的绝对路径。当前平台不支持该目录时返回空值。
 */
internal expect fun getKnownDirectoryPath(type: Directories): String?

/**
 * 获取应用用户数据目录的路径。
 *
 * @param[type] 目录类型。
 * @return 目录的绝对路径。未设置应用名称、未初始化上下文或未安装桌面端实现时返回空值。
 */
internal expect fun getUserDataDirectoryPath(type: UserDataDirectory): String?
