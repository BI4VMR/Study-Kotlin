package net.bi4vmr.tool.kotlin.file.userdata.desktop.dotdir

import net.bi4vmr.tool.java.common.base.system.SystemUtil
import net.bi4vmr.tool.kotlin.file.userdata.UserDataDirectory
import net.bi4vmr.tool.kotlin.file.userdata.UserDataProvider
import java.io.File

/**
 * 点目录用户数据提供者。
 *
 * 在用户主目录下创建以点号开头的应用目录，例如 `~/.MyApp` ，并在其中按用途创建子目录。
 * 这种布局适合绿色软件或需要集中管理数据的桌面应用。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
class DotDirectoryUserDataProvider : UserDataProvider {

    override fun getDirectory(appName: String, type: UserDataDirectory): String? {
        val name = appName.trim().removePrefix(".")
        if (name.isEmpty() || name == "." || name == ".." ||
            name.contains('/') || name.contains('\\')
        ) {
            return null
        }

        // 用户主目录下的隐藏目录，例如 `~/.MyApp` 。
        val appDir = File(SystemUtil.getUserHome(), ".$name")
        val directory = when (type) {
            UserDataDirectory.CONFIG -> File(appDir, "config")
            UserDataDirectory.DATA -> File(appDir, "data")
            UserDataDirectory.CACHE -> File(appDir, "cache")
        }

        return directory.absolutePath
    }
}
