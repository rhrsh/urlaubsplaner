pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "urlaubsplaner"

include(":kalender")

// NUR_LOGIK=1 baut nur die Kalenderlogik (ohne Android-SDK), z. B. für lokale Tests.
if (System.getenv("NUR_LOGIK") == null) {
    include(":app")
}
