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
rootProject.name = "hakuX"
include(":app")

// RomM: the part of the RomM integration that emulator apps share.
include(":romm-kit")
project(":romm-kit").projectDir = file("../external/RomM-On-Demand/android/kit")
