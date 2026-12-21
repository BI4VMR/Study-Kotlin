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
    implementation(project(":lib_external:adb_core"))
    implementation(project(":lib_external:adb_ktx"))
    // implementation(privateLibKotlin.external.adb.core)
    // implementation(privateLibKotlin.external.adb.ktx)
    implementation(project(":lib_external:adb_cast_compose_local"))
    implementation(project(":lib_external:adb_cast_compose_remote"))
    implementation(project(":lib_common:format"))


    /* 外部组件 */
    implementation(libKotlin.ktx.coroutines.core)
    implementation(libKotlin.ktx.coroutines.swing)
    implementation(compose.desktop.currentOs)
    implementation(libKotlin.compose.material3)
    implementation(libKotlin.compose.viewmodel)
    implementation(libKotlin.compose.resources)
    implementation(libKotlin.filekit.dialogs.compose)
}
