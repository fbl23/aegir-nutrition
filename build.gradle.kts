plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    // Puts our Kotlin version on the build classpath, which AGP's built-in Kotlin then uses.
    alias(libs.plugins.kotlin.jvm) apply false
}
