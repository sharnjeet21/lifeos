pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
        mavenCentral()
    }
    resolutionStrategy {
        eachPlugin {
            if (requested.id.namespace == "com.android") {
                useModule("com.android.tools.build:gradle:8.13.2")
            }
            if (requested.id.namespace == "org.jetbrains.kotlin") {
                useModule("org.jetbrains.kotlin:kotlin-gradle-plugin:2.0.21")
            }
        }
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}

rootProject.name = "LifeOS"

include(
    ":core-common",
    ":core-data",
    ":core-domain",
    ":core-ml",
    ":core-ui",
    ":feature-context",
    ":feature-scheduler",
    ":feature-health",
    ":feature-finance",
    ":feature-home",
    ":feature-safety",
    ":feature-focus",
    ":feature-ai",
    ":feature-lifelog",
    ":feature-voice",
    ":feature-habits",
    ":feature-nutrition",
    ":feature-meditation",
    ":feature-calendar",
    ":feature-learning",
    ":feature-social",
    ":feature-travel",
    ":feature-home",
    ":feature-backup",
    ":app",
    ":wear"
)
