import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

/**
 * AI 的 Key 不写死在代码里。
 * 本地开发时在 local.properties 里加一行 AI_API_KEY=sk-xxx(local.properties 不会提交),
 * 没有也没关系,App 里"我的 → AI 设置"也能填,都不填就走离线解析。
 */
/**
 * 正式包的签名信息。
 * 放在 local.properties(不提交)里,四个键:
 *   STORE_FILE=keystore/huilan-release.jks
 *   STORE_PASSWORD=...
 *   KEY_ALIAS=huilan
 *   KEY_PASSWORD=...
 * 没配也能编译(release 会退回用 debug 签名),只是装到手机上时会和正式包签不上名。
 */
val keystoreProps = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) {
        file.inputStream().use { load(it) }
    }
}

val hasSigningConfig: Boolean = keystoreProps.getProperty("STORE_FILE") != null

val aiApiKey: String = run {
    val properties = Properties()
    val file = rootProject.file("local.properties")
    if (file.exists()) {
        file.inputStream().use { properties.load(it) }
    }
    properties.getProperty("AI_API_KEY") ?: ""
}

android {
    namespace = "com.example.shijian"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.shijian"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        buildConfigField("String", "AI_API_KEY", "\"$aiApiKey\"")
    }

    signingConfigs {
        if (hasSigningConfig) {
            create("release") {
                storeFile = rootProject.file(keystoreProps.getProperty("STORE_FILE"))
                storePassword = keystoreProps.getProperty("STORE_PASSWORD")
                keyAlias = keystoreProps.getProperty("KEY_ALIAS")
                keyPassword = keystoreProps.getProperty("KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            if (hasSigningConfig) {
                signingConfig = signingConfigs.getByName("release")
            }
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)

    debugImplementation(libs.androidx.compose.ui.tooling)

    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
