val depInTOML: MinimalExternalModuleDependency = privateLibKotlin.common.format.get()
val mvnGroupID: String = requireNotNull(depInTOML.group)
val mvnArtifactID: String = depInTOML.name
val mvnVersion: String = requireNotNull(depInTOML.version)

val versionMinSDK: Int = Integer.valueOf(agp.versions.minSdk.get())
val versionCompileSDK: Int = Integer.valueOf(agp.versions.compileSdk.get())


plugins {
    alias(libKotlin.plugins.kotlin.multiplatform)
    alias(libKotlin.plugins.kotlin.multiplatform.android)
    alias(libKotlin.plugins.dokka)

    alias(privateLibJava.plugins.java.version)
    alias(privateLibJava.plugins.publish.private.kmp)
}


kotlin {
    /* 桌面平台配置 */
    jvm()

    /* Android 平台配置 */
    android {
        namespace = "net.bi4vmr.tool.kotlin.common.format"
        compileSdk = versionCompileSDK
        minSdk = versionMinSDK
    }

    /* 各平台依赖配置 */
    sourceSets {
        commonTest.dependencies {
            implementation(libKotlin.test)
        }
    }
}

tasks.withType<Test> {
    // 连接 Gradle 测试任务与 JUnit 工具
    useJUnitPlatform()
}

javaVersionConfig {
    jdkVersion = JavaVersion.VERSION_1_8
}

privatePublishConfig {
    groupID = mvnGroupID
    artifactID = mvnArtifactID
    version = mvnVersion
}
