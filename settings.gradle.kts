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
        // Primary Sherpa-ONNX repository root for Android AARs
        maven { url = uri("https://k2-fsa.github.io/sherpa/onnx/android/") }
        maven { url = uri("https://k2-fsa.github.io/sherpa/onnx/") }
        maven { url = uri("https://jitpack.io") }
    }
}

rootProject.name = "TravelCopilot"

include(":app")
