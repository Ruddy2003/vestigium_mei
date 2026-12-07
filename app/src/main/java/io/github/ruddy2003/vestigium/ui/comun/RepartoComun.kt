package io.github.ruddy2003.vestigium.ui.comun

import io.github.ruddy2003.vestigium.ui.TemaId

// El reparto de las piezas comunes: qué diseño dibuja cada tema. Salió de DisenoComun.kt (:muebles:comun) en la fase 2 de
// los módulos (dic 2026) y está en :app porque nombra también el de Psicodelia, que se quedó aquí (lee la cara y la
// intensidad del tema).

/** Las piezas comunes de cada tema: cada uno con su objeto. */
fun disenoComun(t: TemaId): DisenoComun = when (t) {
    TemaId.ROMANO -> ComunRomano
    TemaId.URBE -> ComunUrbe
    TemaId.CIBER -> ComunCiber
    TemaId.NEON -> ComunNeon
    TemaId.HELENO -> ComunHeleno
    TemaId.EGIPTO -> ComunEgipto
    TemaId.MEDIEVAL -> ComunMedieval
    TemaId.TEMPLARIO -> ComunTemplario
    TemaId.DISTOPIA -> ComunDistopia
    TemaId.PSICODELIA -> ComunPsicodelia
    TemaId.NOUVEAU -> ComunNouveau
    TemaId.GALIA -> ComunGalia
    TemaId.ARCONTES -> ComunArcontes
    TemaId.FRENTE -> ComunFrente
    TemaId.REFUGIO -> ComunRefugio
    TemaId.ORDEN -> ComunOrden
    TemaId.VAPOR -> ComunVapor
    TemaId.LABORATORIO -> ComunLaboratorio
    TemaId.COLONOS -> ComunColonos
    TemaId.NAPOLEON -> ComunNapoleon
    TemaId.DECO -> ComunDeco
    TemaId.BOTANICO -> ComunBotanico
    TemaId.RUINAS -> ComunRuinas
    TemaId.NAVIDAD -> ComunNavidad
    TemaId.SEDA -> ComunSeda
    TemaId.EDO -> ComunEdo
    TemaId.GOTICO -> ComunGotico
    TemaId.ARCANO -> ComunArcano
    TemaId.ESPACIO -> ComunEspacio
    TemaId.ABISMO -> ComunAbismo
    TemaId.ANDALUS -> ComunAndalus
    TemaId.MESO -> ComunMeso
    TemaId.MONGOL -> ComunMongol
    TemaId.RENACIMIENTO -> ComunRenacimiento
    TemaId.PIRATA -> ComunPirata
    TemaId.URSS -> ComunUrss
    TemaId.REVOLUCION -> ComunRevolucion
    TemaId.ANTIGUAS -> ComunAntiguas
    TemaId.CUEVA -> ComunCueva
    TemaId.BASICO -> ComunBasico
}
