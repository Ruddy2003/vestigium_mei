package io.github.ruddy2003.vestigium.ui.vida

import io.github.ruddy2003.vestigium.ui.TemaId

// El reparto de la pestaña Vida: qué diseño dibuja cada tema. Salió de DisenoVida.kt (:muebles:vida) en la fase 2 de los
// módulos (dic 2026) y está en :app porque nombra también el de Psicodelia, que se quedó aquí (lee la cara y la
// intensidad del tema).

/** Los muebles de Vida y de Diario de cada tema: cada uno con su objeto. */
fun disenoVida(t: TemaId): DisenoVida = when (t) {
    TemaId.ROMANO -> VidaRomano
    TemaId.URBE -> VidaUrbe
    TemaId.CIBER -> VidaCiber
    TemaId.NEON -> VidaNeon
    TemaId.HELENO -> VidaHeleno
    TemaId.EGIPTO -> VidaEgipto
    TemaId.MEDIEVAL -> VidaMedieval
    TemaId.TEMPLARIO -> VidaTemplario
    TemaId.DISTOPIA -> VidaDistopia
    TemaId.PSICODELIA -> VidaPsicodelia
    TemaId.NOUVEAU -> VidaNouveau
    TemaId.GALIA -> VidaGalia
    TemaId.ARCONTES -> VidaArcontes
    TemaId.FRENTE -> VidaFrente
    TemaId.REFUGIO -> VidaRefugio
    TemaId.ORDEN -> VidaOrden
    TemaId.VAPOR -> VidaVapor
    TemaId.LABORATORIO -> VidaLaboratorio
    TemaId.COLONOS -> VidaColonos
    TemaId.NAPOLEON -> VidaNapoleon
    TemaId.DECO -> VidaDeco
    TemaId.BOTANICO -> VidaBotanico
    TemaId.RUINAS -> VidaRuinas
    TemaId.NAVIDAD -> VidaNavidad
    TemaId.SEDA -> VidaSeda
    TemaId.EDO -> VidaEdo
    TemaId.URSS -> VidaUrss
    TemaId.GOTICO -> VidaGotico
    TemaId.ARCANO -> VidaArcano
    TemaId.ESPACIO -> VidaEspacio
    TemaId.ABISMO -> VidaAbismo
    TemaId.ANDALUS -> VidaAndalus
    TemaId.MESO -> VidaMeso
    TemaId.MONGOL -> VidaMongol
    TemaId.RENACIMIENTO -> VidaRenacimiento
    TemaId.PIRATA -> VidaPirata
    TemaId.REVOLUCION -> VidaRevolucion
    TemaId.ANTIGUAS -> VidaAntiguas
    TemaId.CUEVA -> VidaCueva
    TemaId.BASICO -> VidaPlana
}
