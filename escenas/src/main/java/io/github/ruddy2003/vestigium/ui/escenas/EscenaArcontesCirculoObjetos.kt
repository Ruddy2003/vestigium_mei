package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope

/**
 * Los objetos del día en el cuarto del círculo **(solo el contrato, tanda S20)**, como los de la orilla
 * ([ObjetosArcontes]): el cuarto deja su sitio y llama aquí; los dibuja otro dibujante después.
 *
 * - Los **chicos** van en el suelo de delante, entre nuestro sitio y la lámpara, a la derecha del zurrón: el centro de lo
 *   que apoya es [SOPORTE] (en metros del cuarto; en el lienzo, hacia x 240, y 267, cortado casi por el borde de abajo).
 *   [escala] 1 son 30 unidades por metro (ahí, unas 6,5: el objeto chico sale grande, de primer plano).
 * - Los **grandes** ([ObjetosArcontes.GRANDES]) van de pie fuera del ruedo, a la derecha, detrás del sitio 6, al pie del
 *   poyo: pisan en [PIE_GRANDE] (hacia x 334, y 185) y se arriman a [APOYO_GRANDE] (el canto del poyo). Devuelven una
 *   [io.github.ruddy2003.vestigium.ui.escenas.paisaje.Cosa]; el cuarto le tumba la sombra de la lámpara.
 * - **Lo que ya está en el cuarto** ([YA_EN_EL_CUARTO]): la lámpara y el cesto; y las hojas, desde `hojas_29`. Ese
 *   día no se pinta otro. A diferencia de la orilla, aquí no están el cuchillo, la red, las ánforas, la sal, los plomos ni la barca:
 *   esos días el objeto sí sale en el cuarto.
 */
internal object ObjetosCirculo {
    val SOPORTE = V3(2.92f, 0f, 1.98f)
    val PIE_GRANDE = V3(3.08f, 0f, 0.6f)
    val APOYO_GRANDE = V3(3.08f, 0.42f, 0.36f)

    val YA_EN_EL_CUARTO = setOf("lampara", "cesto")

    fun esGrande(m: Momento): Boolean = ObjetosArcontes.esGrande(m)

    /** Si hoy sale un objeto en el cuarto: lo hay, es de Eleazar y no está ya en el cuarto. */
    fun sale(m: Momento): Boolean {
        val id = m.ficha.objeto ?: return false
        if (id == "hojas" && CirculoArcontes.hojas(m) != CirculoArcontes.Hojas.NINGUNA) return false
        return id in ObjetosArcontes.TODOS && id !in YA_EN_EL_CUARTO
    }

    /** La x del objeto chico en el lienzo (para el ancla del gato, dentro de su suelo). */
    fun xChico(m: Momento): Float = CamCirculo.p(SOPORTE).x.coerceIn(CirculoArcontes.GATO_DESDE + 4f, CirculoArcontes.GATO_HASTA - 4f)

    /** Pinta el objeto de hoy en su sitio (todavía nada: solo el contrato). */
    fun DrawScope.objetos(v: VistaCirculo) {
        if (!sale(v.m)) return
        val p = v.pincel(SOPORTE)
        if (esGrande(v.m)) grande(v.m, p, CamCirculo.p(PIE_GRANDE), CamCirculo.p(APOYO_GRANDE), CamCirculo.k(PIE_GRANDE) / 30f)
        else sobreLaEstera(v.m, p, CamCirculo.p(SOPORTE), CamCirculo.k(SOPORTE) / 30f)
    }

    /** El objeto chico de hoy sobre nuestra estera, [sobre]. Todavía no dibuja nada. */
    @Suppress("UNUSED_PARAMETER")
    fun DrawScope.sobreLaEstera(m: Momento, p: io.github.ruddy2003.vestigium.ui.escenas.paisaje.Pincel, sobre: Offset, escala: Float = 1f) {
        if (!sale(m) || esGrande(m)) return
    }

    /** El objeto grande de hoy, que pisa en [pie] y se arrima a [apoyo]; null si no hay o es de los chicos. Todavía, siempre null. */
    @Suppress("UNUSED_PARAMETER")
    fun grande(m: Momento, p: io.github.ruddy2003.vestigium.ui.escenas.paisaje.Pincel, pie: Offset, apoyo: Offset, escala: Float = 1f): io.github.ruddy2003.vestigium.ui.escenas.paisaje.Cosa? {
        if (!sale(m) || !esGrande(m)) return null
        return null
    }
}
