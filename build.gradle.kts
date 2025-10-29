// build.gradle.kts (Project: PawsTogether)

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    id("com.google.gms.google-services") version "4.4.2" apply false
}

// 🔧 Repositorios globales
buildscript {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

allprojects {
    repositories {
        google()
        mavenCentral()
    }
}

// 🧪 Opcional
tasks.withType<Test> {
    useJUnitPlatform()
}
