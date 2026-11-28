rootProject.name = "ufo"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
}

include(":androidApp")
include(":desktopApp")
include(":composeApp")

include(":core:common")
include(":core:preferences")
include(":core:designsystem")
include(":core:audio")
include(":core:ui")
include(":core:testing")
include(":domain")
include(":data")

include(":feature:start")
include(":feature:archive")
include(":feature:terminal")
include(":feature:settings")
