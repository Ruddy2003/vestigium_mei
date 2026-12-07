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
// Lo que comparten la app, los muebles y las escenas: los temas, sus letras y sus fechas (fase 2, diciembre de 2026).
include(":base")
// Los muebles de cada tema (fase 2): el Ideario, la biblioteca, la pestaña Vida, las piezas comunes y los logros.
include(":muebles:ideario", ":muebles:biblioteca", ":muebles:vida", ":muebles:comun", ":muebles:logros")
