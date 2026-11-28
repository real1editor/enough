pluginManagement {
    repositories {
        // The Kotlin compiler jar is large and the public mirrors are slow from
        // this machine, so it is prefetched into a local Maven-layout repo.
        maven { url = uri(file("C:/Back Progm/Coding/starting/enough/.toolchain/m2")) }
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        maven { url = uri(file("C:/Back Progm/Coding/starting/enough/.toolchain/m2")) }
        google()
        mavenCentral()
    }
}

rootProject.name = "Enough"
include(":app")
