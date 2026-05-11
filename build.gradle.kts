// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
}

// Force kotlin-stdlib to match project Kotlin version (2.1.10)
subprojects {
    configurations.all {
        resolutionStrategy {
            force("org.jetbrains.kotlin:kotlin-stdlib:2.1.10")
            force("org.jetbrains.kotlin:kotlin-stdlib-jdk7:2.1.10")
            force("org.jetbrains.kotlin:kotlin-stdlib-jdk8:2.1.10")
            force("org.jetbrains.kotlin:kotlin-stdlib-common:2.1.10")
        }
    }
}