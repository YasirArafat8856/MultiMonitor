plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.multimonitor.pairing"
    compileSdk = 35
    defaultConfig { minSdk = 26 }
}

kotlin { jvmToolchain(17) }

dependencies {
    implementation(project(":core-crypto"))
    implementation(project(":core-model"))
    implementation(project(":core-transport"))
    implementation(libs.javax.inject)
    implementation(libs.kotlinx.coroutines.core)
}
