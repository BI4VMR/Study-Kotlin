val depInTOML: MinimalExternalModuleDependency = privateLibKotlin.ui.compose.material3.extend.get()
val mvnGroupID: String = requireNotNull(depInTOML.group)
val mvnArtifactID: String = depInTOML.name
val mvnVersion: String = requireNotNull(depInTOML.version)

val versionMinSDK: Int = Integer.valueOf(agp.versions.minSdk.get())
val versionCompileSDK: Int = Integer.valueOf(agp.versions.compileSdk.get())


plugins {
    alias(libKotlin.plugins.kotlin.multiplatform)
    alias(libKotlin.plugins.kotlin.multiplatform.android)
    alias(libKotlin.plugins.compose.multiplatform)
    alias(libKotlin.plugins.compose.compiler)
    alias(libKotlin.plugins.dokka)

    alias(privateLibJava.plugins.java.version)
    alias(privateLibJava.plugins.publish.private.kmp)
}


kotlin {
    /* 桌面平台配置 */
    jvm()

    /* Android 平台配置 */
    android {
        namespace = "net.bi4vmr.tool.kotlin.ui.compose.material3.extend"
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

javaVersionConfig {
    // Compose Multiplatform 需要 JDK 11 及以上版本。
    jdkVersion = JavaVersion.VERSION_11
}

privatePublishConfig {
    groupID = mvnGroupID
    artifactID = mvnArtifactID
    version = mvnVersion
}
