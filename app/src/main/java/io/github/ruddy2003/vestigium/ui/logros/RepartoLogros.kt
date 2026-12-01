package io.github.ruddy2003.vestigium.ui.logros

import io.github.ruddy2003.vestigium.ui.TemaId

// El reparto de los logros: qué diseño dibuja cada tema. Salió de DisenoLogros.kt (:muebles:logros) en la fase 2 de los
// módulos (dic 2026) y está en :app porque nombra también el de Psicodelia, que se quedó aquí (lee la cara y la
// intensidad del tema).

/** Los logros y el viaje de cada tema: cada uno con su objeto. */
fun disenoLogros(t: TemaId): DisenoLogros = when (t) {
    TemaId.ROMANO -> LogrosRomano
    TemaId.URBE -> LogrosUrbe
    TemaId.CIBER -> LogrosCiber
    TemaId.NEON -> LogrosNeon
    TemaId.HELENO -> LogrosHeleno
    TemaId.EGIPTO -> LogrosEgipto
    TemaId.MEDIEVAL -> LogrosMedieval
    TemaId.TEMPLARIO -> LogrosTemplario
    TemaId.DISTOPIA -> LogrosDistopia
    TemaId.PSICODELIA -> LogrosPsicodelia
    TemaId.NOUVEAU -> LogrosNouveau
    TemaId.GALIA -> LogrosGalia
    TemaId.ARCONTES -> LogrosArcontes
    TemaId.FRENTE -> LogrosFrente
    TemaId.REFUGIO -> LogrosRefugio
    TemaId.ORDEN -> LogrosOrden
    TemaId.VAPOR -> LogrosVapor
    TemaId.LABORATORIO -> LogrosLaboratorio
    TemaId.COLONOS -> LogrosColonos
    TemaId.NAPOLEON -> LogrosNapoleon
    TemaId.DECO -> LogrosDeco
    TemaId.BOTANICO -> LogrosBotanico
    TemaId.RUINAS -> LogrosRuinas
    TemaId.NAVIDAD -> LogrosNavidad
    TemaId.SEDA -> LogrosSeda
    TemaId.EDO -> LogrosEdo
    TemaId.GOTICO -> LogrosGotico
    TemaId.ARCANO -> LogrosArcano
    TemaId.ESPACIO -> LogrosEspacio
    TemaId.ABISMO -> LogrosAbismo
    TemaId.ANDALUS -> LogrosAndalus
    TemaId.MESO -> LogrosMeso
    TemaId.MONGOL -> LogrosMongol
    TemaId.RENACIMIENTO -> LogrosRenacimiento
    TemaId.PIRATA -> LogrosPirata
    TemaId.URSS -> LogrosUrss
    TemaId.REVOLUCION -> LogrosRevolucion
    TemaId.ANTIGUAS -> LogrosAntiguas
    TemaId.CUEVA -> LogrosCueva
    TemaId.BASICO -> LogrosBasico
}
