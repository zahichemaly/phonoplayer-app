pluginManagement {
    includeBuild("build-logic")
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

rootProject.name = "Phonoplayer"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

include(":app")
include(":dsp")
include(":core:common")
include(":core:data")
include(":core:datastore")
include(":core:designsystem")
include(":core:media")
include(":core:model")
include(":core:playback")
include(":core:testing")
include(":feature:library")
include(":feature:player")
include(":feature:settings")
include(":feature:welcome")
