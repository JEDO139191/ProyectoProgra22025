pluginManagement {
    repositories {
        google()          // 🟢 obligatorio para Compose Compiler
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "PawsTogether"
include(":app")
