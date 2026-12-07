plugins {
    alias(libKotlin.plugins.core)
}

dependencies {
    /* 私有组件 */
    implementation(privateLibJava.common.base)
    implementation(privateLibKotlin.common.base)
    // implementation(privateLibKotlin.file.userdata.core)
    implementation(project(":lib_file:userdata_core"))

    implementation(project(":lib_external:adb_proxy_common"))
}
