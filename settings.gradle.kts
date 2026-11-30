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
rootProject.name = "VestigiumMei"
include(":app")
// Partes de la app en módulos aparte, para que el compilador de Kotlin no tenga que tragarse todo de una vez:
// «Otras vidas» (los personajes y sus cuentos) y el dibujo de sus cuadros.
include(":vidas", ":escenas")
