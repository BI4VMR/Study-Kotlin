plugins {
    alias(libKotlin.plugins.core)
    alias(libKotlin.plugins.compose.multiplatform)
    alias(libKotlin.plugins.compose.compiler)
}

compose.resources {
    // 资源类默认是 `internal` 修饰符，若要让调用者也可以引用，需要设置为公开的。
    publicResClass = true
    // 默认资源类名为 `<工程名称><包名>generated.resources.Res`，可以修改为符合习惯的包名。
    packageOfResClass = "net.bi4vmr.androidtoolkit.res"
}

dependencies {
    implementation(libKotlin.compose.runtime)
    implementation(libKotlin.compose.resources)
}
