// 从版本目录中读取当前模块的 Maven 坐标
val depInTOML: MinimalExternalModuleDependency = privateLibKotlin.userdata.desktop.standard.get()
val mvnGroupID: String = requireNotNull(depInTOML.group)
val mvnArtifactID: String = depInTOML.name
val mvnVersion: String = requireNotNull(depInTOML.version)


plugins {
    alias(libKotlin.plugins.core)

    alias(privateLibJava.plugins.java.version)
    alias(privateLibJava.plugins.publish.private)
}

dependencies {
    /* 工程组件 */
    api(project(":lib_file:userdata_core"))


    /* 外部组件 */
    implementation(privateLibJava.common.base)
}

javaVersionConfig {
    jdkVersion = JavaVersion.VERSION_1_8
}

privatePublishConfig {
    groupID = mvnGroupID
    artifactID = mvnArtifactID
    version = mvnVersion
}
