package io.github.ruddy2003.vestigium.ui.ideario

import io.github.ruddy2003.vestigium.ui.TemaId

// El reparto del Ideario: qué diseño dibuja cada tema. Salió de DisenoIdeas.kt (:muebles:ideario) en la fase 2 de los
// módulos (dic 2026) y está en :app porque nombra también dos diseños que se quedaron aquí: el de Psicodelia (lee la cara
// y la intensidad del tema) y el de Helénico (usa el símbolo de calificación, `simboloCalificacion`).

/** El diseño del Ideario de cada tema. */
fun disenoIdeas(t: TemaId): DisenoIdeas = when (t) {
    TemaId.ROMANO -> IdeasRomano
    TemaId.URBE -> IdeasUrbe
    TemaId.CIBER -> IdeasCiber
    TemaId.NEON -> IdeasNeon
    TemaId.HELENO -> IdeasHeleno
    TemaId.EGIPTO -> IdeasEgipto
    TemaId.MEDIEVAL -> IdeasMedieval
    TemaId.TEMPLARIO -> IdeasTemplario
    TemaId.DISTOPIA -> IdeasDistopia
    TemaId.PSICODELIA -> IdeasPsicodelia
    TemaId.NOUVEAU -> IdeasNouveau
    TemaId.GALIA -> IdeasGalia
    TemaId.ARCONTES -> IdeasArcontes
    TemaId.FRENTE -> IdeasFrente
    TemaId.REFUGIO -> IdeasRefugio
    TemaId.ORDEN -> IdeasOrden
    TemaId.VAPOR -> IdeasVapor
    TemaId.LABORATORIO -> IdeasLaboratorio
    TemaId.COLONOS -> IdeasColonos
    TemaId.NAPOLEON -> IdeasNapoleon
    TemaId.DECO -> IdeasDeco
    TemaId.BOTANICO -> IdeasBotanico
    TemaId.RUINAS -> IdeasRuinas
    TemaId.NAVIDAD -> IdeasNavidad
    TemaId.SEDA -> IdeasSeda
    TemaId.EDO -> IdeasEdo
    TemaId.GOTICO -> IdeasGotico
    TemaId.ARCANO -> IdeasArcano
    TemaId.ESPACIO -> IdeasEspacio
    TemaId.ABISMO -> IdeasAbismo
    TemaId.ANDALUS -> IdeasAndalus
    TemaId.MESO -> IdeasMeso
    TemaId.MONGOL -> IdeasMongol
    TemaId.RENACIMIENTO -> IdeasRenacimiento
    TemaId.PIRATA -> IdeasPirata
    TemaId.URSS -> IdeasUrss
    TemaId.REVOLUCION -> IdeasRevolucion
    TemaId.ANTIGUAS -> IdeasAntiguas
    TemaId.CUEVA -> IdeasCueva
    TemaId.BASICO -> IdeasBasico
}

// =====================================================================
//  Ayudantes de dibujo para todos los temas
// =====================================================================
