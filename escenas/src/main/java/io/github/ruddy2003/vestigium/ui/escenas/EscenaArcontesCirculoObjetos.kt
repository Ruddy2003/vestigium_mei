package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Cosa
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Luces
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Pincel
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Rayo
import kotlin.math.sqrt

/**
 * Los objetos del día en el cuarto del círculo: los mismos de la orilla ([ObjetosArcontes], que los dibuja sin cámara ni
 * luz de ningún cuadro), puestos aquí con la luz de la lámpara.
 *
 * - Los **chicos** van en el suelo de delante, entre nuestro sitio y la lámpara, a la derecha del zurrón: el centro de lo
 *   que apoya es [SOPORTE] (en el lienzo, hacia x 240, y 267, cortado casi por el borde de abajo), a la escala del cuarto
 *   ahí (unas 6,5: 195 unidades por metro; el objeto chico sale grande, de primer plano).
 * - Los **grandes** ([ObjetosArcontes.GRANDES]) van de pie fuera del ruedo, detrás del sitio 6, junto a la esquina del
 *   poyo y a su izquierda, para dejar libre el mirador del gato **[Diseño propio]**: el ánfora, la sal y la jarra pisan en
 *   [PIE_GRANDE] (hacia x 311, y 180) y se arriman a [APOYO_GRANDE] (la esquina de arriba del poyo); la red se tiende
 *   sobre el canto del poyo, más a la derecha, y cae al suelo por delante; el aparejo de la barca se arrima al canto en
 *   diagonal, por debajo del mirador ([SITIOS_GRANDES]). Se pintan entre los sitios del ruedo, a su hondura ([hondo]),
 *   y la lámpara les tumba la sombra con la de todo lo demás ([contornos]) y, sobre el poyo, aquí ([sombraEnElPoyo]).
 * - **La luz** ([luz]) **[Aproximación]**: el lado de la llama, con su color y cuánto llega ahí; el otro, la penumbra de
 *   color del cuarto en ese punto; la sombra corta, hacia fuera del ruedo (del lado contrario a la llama); y, desde la hora
 *   azul, la luz fría del trapo de la ventana como la «luna» de la orilla (a las 19:00 el trapo es de cobre y no cuenta).
 * - **Lo que ya está en el cuarto** ([YA_EN_EL_CUARTO]) **[Diseño propio]**: la lámpara (el día de la lámpara, el objeto es
 *   la del centro del ruedo: no se pinta otra al lado) y el cesto (el de junco del rincón, con las madejas: un cesto de
 *   pescado en medio del ruedo sería una comida de pescado en círculo); y las hojas, desde `hojas_29` (ya están junto a la
 *   lámpara). Ese día no se pinta otro. A diferencia de la orilla, aquí no están el cuchillo, la red, las ánforas, la sal,
 *   los plomos ni la barca: esos días el objeto sí sale en el cuarto.
 */
internal object ObjetosCirculo {
    val SOPORTE = V3(2.92f, 0f, 1.98f)
    val PIE_GRANDE = V3(2.9f, 0f, 0.62f)
    val APOYO_GRANDE = V3(CosasCirculo.POYO_DESDE, CosasCirculo.POYO_ALTO, CosasCirculo.POYO_FONDO)

    /** Dónde pisa un grande y a qué se arrima, en metros del cuarto. */
    class SitioGrande(val pie: V3, val apoyo: V3)

    /** El sitio de cada grande: el de [PIE_GRANDE], salvo la red y el aparejo de la barca, que se tienden más a la derecha. */
    val SITIOS_GRANDES: Map<String, SitioGrande> = mapOf(
        "red" to SitioGrande(V3(2.95f, 0f, 0.62f), V3(3.3f, CosasCirculo.POYO_ALTO, CosasCirculo.POYO_FONDO)),
        "barca" to SitioGrande(V3(2.95f, 0f, 0.66f), V3(3.35f, CosasCirculo.POYO_ALTO, CosasCirculo.POYO_FONDO)),
    )

    fun sitio(id: String?): SitioGrande = SITIOS_GRANDES[id] ?: SitioGrande(PIE_GRANDE, APOYO_GRANDE)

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

    /** La hondura del grande de hoy: se pinta antes que los sitios que tiene delante (el 6, el 2, la lámpara) y después que los de detrás. */
    fun hondo(m: Momento): Float = CamCirculo.hondo(sitio(m.ficha.objeto).pie)

    /** La escala de los objetos en [w] (1 son 30 unidades por metro): la del cuarto ahí. */
    fun escala(w: V3): Float = CamCirculo.k(w) / ObjetosArcontes.METRO

    /**
     * Cuánto se ve de lo hondo en [w]: la perspectiva del cuarto (los ojos a 0,95 m, entre lo hondo que está), con tope en
     * 0,6 para que lo de encima no se vea a vista de pájaro **[Aproximación]**.
     */
    fun aplasta(w: V3): Float = (CamCirculo.OJO / CamCirculo.hondo(w).coerceAtLeast(0.3f)).coerceIn(ObjetosArcontes.APLASTA, 0.6f)

    // ---------------------------------------------------------------- El dibujo

    /** El chico de hoy en el soporte (va con lo de nuestro sitio, lo último del ruedo). */
    fun DrawScope.chico(v: VistaCirculo) {
        if (!sale(v.m) || esGrande(v.m)) return
        val id = v.m.ficha.objeto
        with(ObjetosArcontes) { chico(id, luz(v, SOPORTE + V3(0f, 0.06f, 0f)), CamCirculo.p(SOPORTE), escala(SOPORTE), aplasta(SOPORTE)) }
    }

    /** El grande de hoy, de pie junto al poyo (el ruedo lo llama a su hondura), con su sombra en el poyo. */
    fun DrawScope.grande(v: VistaCirculo) {
        val cosa = cosa(v) ?: return
        sombraEnElPoyo(v)
        cosa.pintar(this)
    }

    /** El grande de hoy como [Cosa] (su silueta y su pintura); null si no hay o es de los chicos. */
    fun cosa(v: VistaCirculo): Cosa? {
        if (!sale(v.m) || !esGrande(v.m)) return null
        val id = v.m.ficha.objeto; val s = sitio(id)
        val luz = luz(v, s.pie + V3(0f, 0.3f, 0f))
        return ObjetosArcontes.grande(id, luz, CamCirculo.p(s.pie), CamCirculo.p(s.apoyo), escala(s.pie), aplasta(s.pie))
    }

    // ---------------------------------------------------------------- La sombra del grande

    /**
     * El perfil de cada grande para su sombra (alto y medio ancho, en metros): el cuerpo, el cuello y lo de arriba, como el
     * dibujo. La red no tiene: es casi transparente (su sombra es la de contacto que pinta ella). El aparejo de la barca,
     * que va inclinado, la tiene aparte ([aparejo]).
     */
    private val PERFILES = mapOf(
        // El cuello, más fino que el del dibujo: la sombra se ablanda y lo engorda, y un cuello ancho sobre hombros se
        // leería como cabeza.
        "anfora" to listOf(0f to 0.03f, 0.1f to 0.07f, 0.25f to 0.11f, 0.42f to 0.127f, 0.53f to 0.112f, 0.6f to 0.07f, 0.64f to 0.034f,
            0.71f to 0.028f, 0.73f to 0.042f, 0.75f to 0.04f),
        "jarra" to listOf(0f to 0.11f, 0.06f to 0.16f, 0.15f to 0.19f, 0.3f to 0.19f, 0.4f to 0.16f, 0.47f to 0.106f, 0.53f to 0.11f, 0.57f to 0.13f),
        "sal" to listOf(0f to 0.2f, 0.2f to 0.22f, 0.32f to 0.2f, 0.38f to 0.13f, 0.4f to 0.06f),
    )

    /** El contorno del grande de hoy para la capa de sombras de la lámpara (vacía si no hay). */
    fun contornos(v: VistaCirculo): List<List<V3>> {
        val k = contorno(v) ?: return emptyList()
        return listOf(k)
    }

    private fun contorno(v: VistaCirculo): List<V3>? {
        if (!sale(v.m) || !esGrande(v.m)) return null
        val id = v.m.ficha.objeto; val s = sitio(id)
        if (id == "barca") return aparejo(v.luzDeLasSombras, s)
        val perfil = PERFILES[id] ?: return null
        return PiezasCirculo.perfil(v.luzDeLasSombras, s.pie, perfil)
    }

    /** El aparejo de la barca, para la sombra: una banda del pie a algo más allá del canto del poyo, de cara a la luz. */
    private fun aparejo(luz: V3, s: SitioGrande): List<V3> {
        val pie = s.pie + V3(0f, 0.04f, 0f); val cima = s.apoyo + (s.apoyo - pie) * 0.12f
        val dx = s.pie.x - luz.x; val dz = s.pie.z - luz.z; val l = sqrt(dx * dx + dz * dz).coerceAtLeast(0.01f)
        val lado = V3(-dz / l, 0f, dx / l)
        return listOf(pie + lado * 0.1f, cima + lado * 0.07f, cima - lado * 0.07f, pie - lado * 0.1f)
    }

    /**
     * La sombra del grande sobre el poyo (su frente y su cara de arriba): la capa de sombras del cuarto la echa en el suelo y
     * en la pared, pero el poyo se pinta después, encima; sin esto, la sombra de la pared quedaba cortada en el canto, como
     * un cuadro colgado. Del mismo color y casi la misma fuerza que la capa, recortada a cada cara.
     */
    private fun DrawScope.sombraEnElPoyo(v: VistaCirculo) {
        if (v.lampara != CirculoArcontes.Lampara.ENCENDIDA) return
        val k = contorno(v) ?: return
        val x0 = CosasCirculo.POYO_DESDE; val x1 = CuartoCirculo.LARGO; val z1 = CosasCirculo.POYO_FONDO; val h = CosasCirculo.POYO_ALTO
        val caras = listOf(
            Triple(2, z1, listOf(V3(x0, 0f, z1), V3(x1, 0f, z1), V3(x1, h, z1), V3(x0, h, z1))),
            Triple(1, h, listOf(V3(x0, h, 0f), V3(x1, h, 0f), V3(x1, h, z1), V3(x0, h, z1))),
        )
        val c = ColorCirculo.SOMBRA
        for ((e, valor, cara) in caras) {
            val s = PiezasCirculo.sombraEn(e, valor, v.luzDeLasSombras, k, v.estira) ?: continue
            clipPath(CamCirculo.forma(cara)) {
                drawPath(s, c, alpha = 0.22f, style = Stroke(2.4f, join = StrokeJoin.Round), blendMode = BlendMode.Multiply)
                drawPath(s, c, alpha = 0.66f, blendMode = BlendMode.Multiply)
            }
        }
    }

    // ---------------------------------------------------------------- La luz

    /**
     * La luz de un objeto con su centro en [w], hecha del cuarto: el ambiente es la penumbra de color de ahí (lo que le llega
     * a una cara de frente y a una de espaldas a la llama, a medias); la lumbre ([Pincel.calida]) es cuánto llega de la
     * llama a la cara que la mira, con su color; el lado de la luz, el de la llama en el lienzo; la sombra, corta y hacia
     * fuera, tendida en el suelo (sin correrse hacia el fondo); la «luna», la luz fría del trapo.
     */
    fun luz(v: VistaCirculo, w: V3): LuzObjetoArcontes {
        val d = v.llama - w
        val aLaLlama = V3(d.x, 0f, d.z).unidad()
        val frente = v.c(w, Color.White, PiezasCirculo.A_QUIEN_MIRA)
        val espalda = v.c(w, Color.White, aLaLlama * -1f)
        val calida = (0.55f * v.cuanto(w, aLaLlama)).coerceIn(0f, 1f)
        val lado = if (CamCirculo.p(v.llama).x >= CamCirculo.p(w).x) 1f else -1f
        val f = v.fuera
        val l = Luces(alto = f.alto, medio = f.medio, bajo = f.bajo, ambiente = lerp(espalda, frente, 0.5f), bruma = Color(0xFF2A2234), brumaFuerza = 0.5f,
            solX = 0.5f, solAltura = -1f, solColor = f.solColor, solFuerza = 0f, lunaX = f.lunaX, lunaAltura = f.lunaAltura, estrellas = 0f, noche = 0.9f,
            nublado = f.nublado, eclipse = 0f)
        val llano = sqrt(d.x * d.x + d.z * d.z).coerceAtLeast(0.05f)
        val cot = (llano / (v.llama.y - w.y + 0.12f).coerceAtLeast(0.05f)).coerceIn(0.4f, 2.6f)
        val lat = 0.8f * lado
        val r = Rayo(dia = 1f, lat = lat, cot = cot, tan = 1f / cot, ax = -lat * cot, ay = 0f, fuerza = 0.4f * v.fuerza, color = ColorCirculo.SOMBRA,
            contraste = (0.35f + 0.55f * v.fuerza).coerceIn(0f, 1f))
        return LuzObjetoArcontes(Pincel(l, r, calida, ColorCirculo.LUZ), fria(v, w), lumbreDesde = lado)
    }

    /** Cuánto platea la luz fría del trapo lo que brilla en [w] (0 a 1): nada a las 19:00, cuando el trapo es de cobre. */
    private fun fria(v: VistaCirculo, w: V3): Float {
        if (CirculoArcontes.fuera(v.m) == CirculoArcontes.Fuera.COBRE) return 0f
        val n = (CuartoCirculo.TRAPO_CENTRO - w).unidad()
        return (3f * v.cuantoFrio(w, n)).coerceIn(0f, 0.8f)
    }
}
