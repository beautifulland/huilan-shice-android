// 这里只是把插件的版本集中声明,真正的版本号在 gradle/libs.versions.toml 里
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
}
