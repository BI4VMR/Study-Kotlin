plugins {
    alias(libKotlin.plugins.core)
    alias(libKotlin.plugins.compose.multiplatform)
    alias(libKotlin.plugins.compose.compiler)
}

dependencies {
    /* 工程组件 */
    implementation(project(":androidtoolkit:base"))
    implementation(project(":androidtoolkit:res"))
    implementation(project(":androidtoolkit:core"))
    implementation(project(":lib_ui:compose_material3_extend"))


    /* 私有组件 */
    api(project(":lib_external:adb_core"))
    api(project(":lib_external:adb_ktx"))
    // api(privateLibKotlin.external.adb.core)
    // api(privateLibKotlin.external.adb.ktx)
    api(project(":lib_external:adb_cast_compose_local"))
    api(project(":lib_external:adb_cast_compose_remote"))


    /* 外部组件 */
    api(libKotlin.ktx.coroutines.core)
    api(libKotlin.ktx.coroutines.swing)
    api(compose.desktop.currentOs)
    api(libKotlin.compose.material3)
    api(libKotlin.compose.viewmodel)
    api(libKotlin.compose.resources)
    api(libKotlin.filekit.dialogs.compose)
}
