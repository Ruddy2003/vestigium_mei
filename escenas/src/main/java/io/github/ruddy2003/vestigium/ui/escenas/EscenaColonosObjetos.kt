package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Cosa
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Pincel
import io.github.ruddy2003.vestigium.vidas.Clima

/**
 * Los doce objetos del día de Ruth, en la puerta de su casa: **por ahora, solo el contrato** (el dibujo de cada objeto lo
 * hará la tanda de los objetos). Los chicos van sobre su soporte, el extremo derecho del escalón, junto a la puerta; los
 * grandes, de pie en la tierra pisada y recostados en la pared de lámina, entre la puerta y la esquina, donde se ven de día
 * y de noche (la luz de la puerta entornada les llega de lado), en verano, con nieve y en el encierro (con la puerta
 * despejada a su pasillo).
 *
 * - **Chicos**: la radio, la lata, el martillo, el farol, la mazorca, la revista y la cantimplora.
 * - **Grandes** ([GRANDES]): la azada y la escopeta (recostadas), la manta (echada en la silla o colgada), el filtro (el
 *   barril con su grifo) y la garrafa.
 *
 * **Para que nada salga dos veces** (`lectura_colonos.md`, sección 5): cinco objetos son también parte fija del pueblo
 * ([YA_EN_EL_CUADRO]): la radio (la del pueblo, que se saca a la plaza en las fiestas), el filtro (los barriles blancos de
 * la orilla del arroyo), la mazorca (la ristra colgada del alero de Ruth; las del muro de piedra van dentro de la mezcla),
 * el farol (el frasco-farol colgado del alero; los de la guardia, en el andador) y la lata (la maceta del escalón). De
 * esos, **el cuadro quita el suyo** el día que el objeto los saca a la puerta ([DIBUJADOS], [elCuadroPinta]): la radio
 * de la plaza, la ristra del alero, el frasco-farol del alero y la lata del escalón **[Diseño propio]**. El filtro no se
 * quita: los barriles de la orilla son la planta del pueblo, lejos, y el objeto es el filtro de la casa, un barril chico.
 * Los faroles de la guardia y las mazorcas del muro tampoco, porque no son los de Ruth.
 */
internal object ObjetosColonos {
    /** Los doce objetos del calendario de Ruth (`AnioG8.kt`). */
    val TODOS = listOf("azada", "escopeta", "radio", "lata", "garrafa", "martillo", "farol", "mazorca", "revista", "cantimplora", "manta", "filtro")

    /** Los grandes: no caben en el escalón y van de pie, recostados en la lámina, junto a la puerta. */
    val GRANDES = setOf("azada", "escopeta", "manta", "filtro", "garrafa")

    /** Los objetos que el cuadro ya tiene como piezas suyas. */
    val YA_EN_EL_CUADRO = setOf("radio", "filtro", "mazorca", "farol", "lata")

    /** Los que este contrato dibujará el día que tocan, en lugar de la pieza del cuadro. */
    val DIBUJADOS = setOf("radio", "mazorca", "farol", "lata")

    /** Si el cuadro pinta hoy su pieza [pieza]: sí, salvo que sea el objeto del día y este contrato la dibuje. */
    fun elCuadroPinta(m: Momento, pieza: String): Boolean = !(m.ficha.objeto == pieza && pieza in DIBUJADOS)

    /** Si el objeto de hoy es de los grandes. */
    fun esGrande(m: Momento): Boolean = m.ficha.objeto in GRANDES

    /** Si [id] es de los grandes. */
    fun esGrande(id: String?): Boolean = id in GRANDES

    /** Lo que los objetos leen del momento: la nieve del suelo, si nieva, si hay niebla y un número del día. */
    fun entorno(m: Momento): EntornoObjeto =
        EntornoObjeto(EscenaColonos.nieveEnElSuelo(m), m.ficha.clima == Clima.NIEVE, m.ficha.clima == Clima.NIEBLA, m.azar("objeto").entero(1000))

    /**
     * El objeto chico de hoy, sobre el escalón. No pinta nada si hoy no hay objeto o es de los grandes. [sobre] es el punto
     * del tablón donde se apoya; [escala], cuántas veces 48 unidades del lienzo mide allí un metro; [p] trae la luz del sitio.
     */
    fun DrawScope.sobreElSoporte(m: Momento, p: Pincel, sobre: Offset, escala: Float = 1f) = chico(m.ficha.objeto, p, sobre, escala, entorno(m))

    /** El objeto chico [id] sobre el soporte (sin el momento: para las pruebas y las hojas). Todavía no dibuja nada. */
    @Suppress("UNUSED_PARAMETER")
    fun DrawScope.chico(id: String?, p: Pincel, sobre: Offset, escala: Float = 1f, e: EntornoObjeto = EntornoObjeto()) {
        if (id == null || id in GRANDES || id !in TODOS) return
    }

    /**
     * El objeto grande de hoy: pisa en [pie] (la tierra pisada, junto a la pared) y se recuesta en [apoyo] (la lámina, a la
     * altura de la cadera). Devuelve null si hoy no hay objeto o es de los chicos (y, por ahora, siempre).
     */
    fun grande(m: Momento, p: Pincel, pie: Offset, apoyo: Offset, escala: Float = 1f): Cosa? = grande(m.ficha.objeto, p, pie, apoyo, escala, entorno(m))

    /** El objeto grande [id] (lo mismo que el de arriba, sin el momento). Todavía no dibuja nada. */
    @Suppress("UNUSED_PARAMETER")
    fun grande(id: String?, p: Pincel, pie: Offset, apoyo: Offset, escala: Float = 1f, e: EntornoObjeto = EntornoObjeto()): Cosa? {
        if (id == null || id !in GRANDES) return null
        return null
    }
}
