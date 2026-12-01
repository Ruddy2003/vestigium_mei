package io.github.ruddy2003.vestigium.ui.biblioteca

import io.github.ruddy2003.vestigium.ui.TemaId

// El reparto de la biblioteca: qué diseño dibuja cada tema. Salió de DisenoBiblioteca.kt (:muebles:biblioteca) en la
// fase 2 de los módulos (dic 2026) y está en :app porque nombra también dos diseños que se quedaron aquí: el de Psicodelia
// (lee la cara y la intensidad del tema) y el de Frente exterior (usa el sello de las cartas, `selloCarta`).

/** El diseño de la biblioteca de cada tema: cada uno con su mueble y su volumen propios. */
fun disenoBiblioteca(t: TemaId): DisenoBiblioteca = when (t) {
    TemaId.ROMANO -> EstanteRomano
    TemaId.URBE -> EstanteUrbe
    TemaId.CIBER -> EstanteCiber
    TemaId.NEON -> EstanteNeon
    TemaId.HELENO -> EstanteHeleno
    TemaId.EGIPTO -> EstanteEgipto
    TemaId.MEDIEVAL -> EstanteMedieval
    TemaId.TEMPLARIO -> EstanteTemplario
    TemaId.DISTOPIA -> EstanteDistopia
    TemaId.PSICODELIA -> EstantePsicodelia
    TemaId.NOUVEAU -> EstanteNouveau
    TemaId.GALIA -> EstanteGalia
    TemaId.ARCONTES -> EstanteArcontes
    TemaId.FRENTE -> EstanteFrente
    TemaId.REFUGIO -> EstanteRefugio
    TemaId.ORDEN -> EstanteOrden
    TemaId.VAPOR -> EstanteVapor
    TemaId.LABORATORIO -> EstanteLaboratorio
    TemaId.COLONOS -> EstanteColonos
    TemaId.NAPOLEON -> EstanteNapoleon
    TemaId.DECO -> EstanteDeco
    TemaId.BOTANICO -> EstanteBotanico
    TemaId.RUINAS -> EstanteRuinas
    TemaId.NAVIDAD -> EstanteNavidad
    TemaId.SEDA -> EstanteSeda
    TemaId.EDO -> EstanteEdo
    TemaId.GOTICO -> EstanteGotico
    TemaId.ARCANO -> EstanteArcano
    TemaId.ESPACIO -> EstanteEspacio
    TemaId.ABISMO -> EstanteAbismo
    TemaId.ANDALUS -> EstanteAndalus
    TemaId.MESO -> EstanteMeso
    TemaId.MONGOL -> EstanteMongol
    TemaId.RENACIMIENTO -> EstanteRenacimiento
    TemaId.PIRATA -> EstantePirata
    TemaId.URSS -> EstanteUrss
    TemaId.REVOLUCION -> EstanteRevolucion
    TemaId.ANTIGUAS -> EstanteAntiguas
    TemaId.CUEVA -> EstanteCueva
    TemaId.BASICO -> BibliotecaBasico
}

// =====================================================================
//  Ayudantes de la biblioteca
// =====================================================================
