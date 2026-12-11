val versionMinSDK: Int = Integer.valueOf(agp.versions.minSdk.get())
val versionCompileSDK: Int = Integer.valueOf(agp.versions.compileSdk.get())


plugins {
    alias(libKotlin.plugins.kotlin.multiplatform)
    alias(libKotlin.plugins.kotlin.multiplatform.android)
    alias(libKotlin.plugins.compose.multiplatform)
    alias(libKotlin.plugins.compose.compiler)
}


kotlin {
    /* 桌面平台配置 */
    jvm()

    /* Android 平台配置 */
    android {
        namespace = "net.bi4vmr.tool.kotlin.ui.compose.material3.nopadding"
        compileSdk = versionCompileSDK
        minSdk = versionMinSDK
    }

    /* 各平台依赖配置 */
    sourceSets {
        commonMain.dependencies {
            /* 外部组件 */
            api(libKotlin.compose.ui)
            api(libKotlin.compose.foundation)
            api(libKotlin.compose.material3)
        }
    }
}
