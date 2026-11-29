// Gradle 插件声明
plugins {
    alias(libKotlin.plugins.core).apply(false)
    alias(libKotlin.plugins.compose.compiler).apply(false)
    alias(libKotlin.plugins.dokka).apply(false)
    alias(libKotlin.plugins.kotlin.multiplatform).apply(false)
    alias(libKotlin.plugins.kotlin.multiplatform.android).apply(false)
    alias(libKotlin.plugins.compose.multiplatform).apply(false)
    alias(libKotlin.plugins.sqldelight).apply(false)

    alias(privateLibJava.plugins.repo.private).apply(false)
    alias(privateLibJava.plugins.repo.public).apply(false)
    alias(privateLibJava.plugins.publish.private).apply(false)
    alias(privateLibJava.plugins.publish.private.kmp).apply(false)
}


val pluginMavenRepoPrivate: String = privateLibJava.plugins.repo.private.get().pluginId
val pluginMavenRepoPublic: String = privateLibJava.plugins.repo.public.get().pluginId

// 为子工程应用自定义插件
allprojects {
    project.pluginManager.apply(pluginMavenRepoPrivate)
    project.pluginManager.apply(pluginMavenRepoPublic)
}

/*
 * 统一默认编码为 UTF-8，防止在 Windows 平台 CLI 输出乱码。
 *
 * 如果该配置在 Windows 上仍然无效，可以尝试通过 `chcp 65001` 命令修改控制台编码。
 */
subprojects {
    tasks.withType<JavaExec>().configureEach {
        doFirst {
            jvmArgs(
                "-Dfile.encoding=UTF-8",
                // 以下两项为 JDK 19 新增的属性
                "-Dstdout.encoding=UTF-8",
                "-Dstderr.encoding=UTF-8"
            )
        }
    }
}
