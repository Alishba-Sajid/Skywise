pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Skywise"
include(":app")

include(":domain")
include(":core:common")
include(":core:network")
include(":core:database")
include(":core:datastore")
include(":core:location")
include(":core:designsystem")
include(":data")

include(":feature:onboarding")
include(":feature:home")
include(":feature:cities")
include(":feature:forecast")
include(":feature:airquality")
include(":feature:laundry")
include(":feature:tripplanner")
include(":feature:settings")
