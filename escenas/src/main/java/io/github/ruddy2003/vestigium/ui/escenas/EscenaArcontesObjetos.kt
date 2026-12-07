package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Cosa
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Pincel

/**
 * Los doce objetos del día de Eleazar (`AnioG9.kt`). **Por ahora, solo el contrato** (tanda S20): el cuadro ya llama a
 * [sobreElSoporte] y a [grande] y deja su sitio a la vista de día y de noche; los dibuja otro dibujante después.
 *
 * - Los **chicos** van sobre el soporte: el centro de la cara de arriba de la piedra de abrir ([SitioArcontes.SOPORTE]),
 *   entre el cesto (a la izquierda) y el cuchillo (a la derecha). [escala] 1 son 30 unidades por metro (el cuadro pasa la
 *   suya: unas 2,65 en la piedra, que está a 3,8 m y se ve a la altura de los ojos).
 * - Los **grandes** ([GRANDES]) van de pie en el patio, a la derecha de la piedra de abrir: pisan en
 *   [SitioArcontes.PIE_GRANDE] y se arriman a [SitioArcontes.APOYO_GRANDE] (la punta de la piedra). Devuelven una [Cosa]
 *   que trae su silueta (el cuadro le tumba la sombra con la del sol o la luna) y su pintura.
 * - **Lo que ya está en el cuadro** ([YA_EN_EL_CUADRO]): el cuchillo de media luna, las ánforas, la red, las barcas, la
 *   sal, los cestos, los plomos y la lámpara del secadero. Mientras el objeto no se dibuje aparte ([DIBUJADOS] vacío), ese
 *   día no se pinta otro y el del cuadro se queda; cuando se dibuje, el cuadro quita el suyo ([elCuadroPinta]: lo hace ya con
 *   el cuchillo y el cesto de la piedra) para que no salga dos veces.
 * - En el cuadro provisional («el secadero sin él»: Jerusalén y la huida) no sale ningún objeto.
 */
internal object ObjetosArcontes {
    /** Los doce objetos del calendario de Eleazar. */
    val TODOS = listOf("lampara", "anfora", "sal", "cuchillo", "red", "pesa", "aguja", "cesto", "jarra", "hojas", "barca", "amuleto")

    /** Los que no caben en la piedra de abrir: van de pie en el patio, junto a los sacos. */
    val GRANDES = setOf("anfora", "red", "cesto", "barca")

    /** Los que ya pinta el cuadro (el cuchillo, las ánforas del cobertizo, la red, las barcas, la sal, los cestos, los plomos, la lámpara). */
    val YA_EN_EL_CUADRO = setOf("cuchillo", "anfora", "red", "barca", "sal", "cesto", "pesa", "lampara")

    /** De los que ya están en el cuadro, los que se dibujan aparte el día que son el objeto (ninguno todavía). */
    val DIBUJADOS: Set<String> = emptySet()

    /** Si el cuadro pinta hoy su [pieza]: no, el día que esa pieza es el objeto y se dibuja aparte. */
    fun elCuadroPinta(m: Momento, pieza: String): Boolean = !(m.ficha.objeto == pieza && pieza in DIBUJADOS)

    fun esGrande(m: Momento): Boolean = m.ficha.objeto in GRANDES
    fun esGrande(id: String?): Boolean = id in GRANDES

    /** Si hoy sale un objeto: lo hay, es de Eleazar, no está ya en el cuadro (o se dibuja aparte) y no es el cuadro provisional. */
    fun sale(m: Momento): Boolean {
        val id = m.ficha.objeto ?: return false
        return id in TODOS && (id !in YA_EN_EL_CUADRO || id in DIBUJADOS) && !EscenaArcontes.provisional(m)
    }

    /** El objeto chico de hoy sobre el soporte, [sobre] (el centro de la cara de arriba de la piedra). Todavía no dibuja nada. */
    @Suppress("UNUSED_PARAMETER")
    fun DrawScope.sobreElSoporte(m: Momento, p: Pincel, sobre: Offset, escala: Float = 1f) {
        if (!sale(m) || esGrande(m)) return
    }

    /** El objeto grande de hoy, que pisa en [pie] y se arrima a [apoyo]; null si no hay o es de los chicos. Todavía, siempre null. */
    @Suppress("UNUSED_PARAMETER")
    fun grande(m: Momento, p: Pincel, pie: Offset, apoyo: Offset, escala: Float = 1f): Cosa? {
        if (!sale(m) || !esGrande(m)) return null
        return null
    }
}
