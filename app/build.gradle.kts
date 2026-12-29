import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// Only local builds receive credentials. A clean checkout can still compile and run tests.
val serverConfig = Properties().apply {
    val file = rootProject.file("pmp.properties")
    if (file.isFile) file.inputStream().use { load(it) }
}

fun serverSetting(key: String): String {
    val value = providers.environmentVariable(key).orNull ?: serverConfig.getProperty(key, "")
    require(value.all { it in '!'..'~' && it != '"' && it != '\\' }) { "Invalid characters in $key" }
    return "\"$value\""
}

android {
    namespace = "com.example.pmp_phoneside"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        applicationId = "com.example.pmp_phoneside"
        minSdk = 29
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        buildConfigField("String", "PMP_BASE_URL", serverSetting("PMP_BASE_URL"))
        buildConfigField("String", "PMP_AUTH_TOKEN", serverSetting("PMP_AUTH_TOKEN"))
    }

    buildTypes {
        release {
            optimization { enable = true }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        buildConfig = true
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.media3.common)
    implementation(libs.media3.exoplayer)
    implementation(libs.media3.session)
    implementation(libs.media3.datasource.okhttp)
    implementation(libs.okhttp)
    implementation(libs.retrofit.core)
    implementation(libs.retrofit.converter.gson)

    testImplementation(libs.junit)
    testImplementation(libs.coroutines.test)
}
