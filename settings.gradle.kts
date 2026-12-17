pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "MultiMonitor"

include(":app-primary")
include(":app-secondary")
include(":core-common")
include(":core-model")
include(":core-crypto")
include(":core-storage")
include(":core-transport")
include(":core-pairing")
