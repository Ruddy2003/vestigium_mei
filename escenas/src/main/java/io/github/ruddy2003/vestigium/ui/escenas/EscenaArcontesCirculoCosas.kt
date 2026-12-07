package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.PiezasCirculo.ABAJO
import io.github.ruddy2003.vestigium.ui.escenas.PiezasCirculo.ARRIBA
import io.github.ruddy2003.vestigium.ui.escenas.PiezasCirculo.A_QUIEN_MIRA
import io.github.ruddy2003.vestigium.ui.escenas.PiezasCirculo.DE_LA_PUERTA
import io.github.ruddy2003.vestigium.ui.escenas.PiezasCirculo.DE_LA_VENTANA
import io.github.ruddy2003.vestigium.ui.escenas.PiezasCirculo.cara
import io.github.ruddy2003.vestigium.ui.escenas.PiezasCirculo.caraDegradada
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.vidas.Azar
import kotlin.math.cos
import kotlin.math.sin

/**
 * Las cosas de la casa en el cuarto de atrás: lo que cuelga de las vigas (cebollas, higos, hierbas, un cesto tapado), lo de
 * la pared (las clavijas con los mantos, la calabaza, el bastón, la estera enrollada) y lo del suelo (las
 * tinajas del rincón con su plato, el haz de leña, el molino de mano, el cesto de junco, el poyo de adobe con el cántaro;
 * en invierno, el brasero; con lluvia, el cuenco de la gotera). Cada una se pinta con la luz de su sitio ([VistaCirculo.c])
 * y da su contorno para la sombra que le tumba la lámpara ([contornos]).
 */
internal object CosasCirculo {
    /** El poyo de adobe a lo largo de la pared de la ventana, a la derecha: de x 2,98 al final, 0,36 de fondo y 0,42 de alto. */
    const val POYO_DESDE = 2.98f
    const val POYO_FONDO = 0.36f
    const val POYO_ALTO = 0.42f

    /** El mirador del gato: la punta izquierda del poyo, bajo la esquina de la ventana. */
    val MIRADOR: Offset = CamCirculo.p(3.12f, POYO_ALTO, 0.18f)

    val TINAJA_1 = V3(0.48f, 0f, 0.42f)
    val TINAJA_2 = V3(1.02f, 0f, 0.3f)
    val PERFIL_TINAJA_1 = listOf(0f to 0.13f, 0.08f to 0.19f, 0.3f to 0.25f, 0.52f to 0.23f, 0.68f to 0.16f, 0.74f to 0.12f, 0.78f to 0.13f)
    val PERFIL_TINAJA_2 = listOf(0f to 0.11f, 0.07f to 0.16f, 0.25f to 0.21f, 0.44f to 0.19f, 0.56f to 0.12f, 0.6f to 0.1f, 0.63f to 0.11f)
    /** Las asas de cada tinaja (del hombro al cuello: alto de abajo, alto de arriba), que se ven en ellas y en su sombra. */
    val ASAS_TINAJA_1 = 0.5f to 0.7f
    val ASAS_TINAJA_2 = 0.4f to 0.56f
    val CANTARO = V3(3.4f, POYO_ALTO, 0.18f)
    val PERFIL_CANTARO = listOf(0f to 0.07f, 0.06f to 0.11f, 0.17f to 0.13f, 0.27f to 0.09f, 0.33f to 0.05f, 0.38f to 0.055f)
    val MOLINO = V3(1.56f, 0f, 0.34f)
    val CESTO = V3(1.92f, 0f, 0.26f)
    val PERFIL_CESTO = listOf(0f to 0.13f, 0.2f to 0.17f, 0.24f to 0.175f)
    /** El brasero de invierno, junto al ruedo entre los sitios 3 y 4. */
    val BRASERO = V3(1.15f, 0f, 1.35f)
    /** La gotera cae dentro del ruedo, entre la lámpara y el sitio 6: ahí han puesto el cuenco. */
    val GOTERA = V3(2.98f, 0f, 1.42f)
    /** La estera enrollada, tendida al pie de la pared de la ventana, bajo el hueco: de su punta de atrás a la boca. */
    val ESTERA_ROLLO = V3(2.42f, 0f, 0.13f)
    const val ROLLO_R = 0.075f
    val ROLLO_PIE = V3(2.12f, ROLLO_R, 0.14f)
    val ROLLO_ARRIBA = V3(2.74f, ROLLO_R, 0.12f)
    /** El bastón, apoyado junto a la puerta. */
    val BASTON_PIE = V3(0.14f, 0f, 1.42f)
    val BASTON_ARRIBA = V3(0.02f, 1.42f, 1.36f)
    val LENA = V3(0.13f, 0f, 0.16f)

    /**
     * El anaquel de la pared de la ventana, entre el rincón y el hueco: una tabla sobre dos estacas, con los cuencos apilados,
     * la jarrita del aceite y el frasco de la sal. La lámpara, de abajo, le alumbra el canto y tira su sombra hacia arriba.
     */
    const val ANAQUEL_DESDE = 1.22f
    const val ANAQUEL_HASTA = 1.84f
    const val ANAQUEL_Y = 1.25f
    const val ANAQUEL_FONDO = 0.17f
    const val ANAQUEL_GRUESO = 0.035f
    val EN_EL_ANAQUEL = listOf(
        V3(1.34f, ANAQUEL_Y + ANAQUEL_GRUESO, 0.09f) to listOf(0f to 0.04f, 0.03f to 0.07f, 0.045f to 0.075f, 0.05f to 0.055f, 0.08f to 0.072f, 0.09f to 0.075f),
        V3(1.53f, ANAQUEL_Y + ANAQUEL_GRUESO, 0.09f) to listOf(0f to 0.035f, 0.04f to 0.055f, 0.09f to 0.05f, 0.13f to 0.028f, 0.16f to 0.022f, 0.17f to 0.03f),
        V3(1.72f, ANAQUEL_Y + ANAQUEL_GRUESO, 0.08f) to listOf(0f to 0.03f, 0.03f to 0.045f, 0.07f to 0.04f, 0.09f to 0.02f, 0.11f to 0.018f),
    )

    /**
     * Lo que cuelga del techo: en qué x, a qué hondo (z), de qué alto a qué alto, y qué es. Cada cosa en su sitio de la pared
     * de enfrente (ninguna delante de otra): la ristra de cebollas junto al rincón, el cesto en el rincón de la puerta, los
     * higos junto a la puerta, las hierbas sobre el anaquel. La ristra y el cesto, **a un palmo largo de la pared**: su sombra
     * se ve a su lado, en la cal, de su tamaño y con su forma (ninguna sombra manda).
     */
    enum class Colgada { CEBOLLAS, HIGOS, HIERBAS, CESTO }

    class Colgado(val que: Colgada, val x: Float, val z: Float, val arriba: Float, val abajo: Float)

    val COLGADAS = listOf(
        Colgado(Colgada.CEBOLLAS, 0.85f, 0.3f, 1.95f, 1.36f),
        Colgado(Colgada.HIGOS, 0.25f, 1.3f, 1.98f, 1.5f),
        Colgado(Colgada.HIERBAS, 1.95f, 0.5f, 1.98f, 1.62f),
        Colgado(Colgada.CESTO, 0.3f, 0.66f, 1.98f, 1.62f),
    )

    /** Las clavijas de la pared de la puerta (z) y lo que cuelga de cada una: dos mantos y, entre ellos, la calabaza. */
    val CLAVIJAS = listOf(0.72f, 1.04f, 0.88f)
    const val CLAVIJA_Y = 1.58f
    /** Cuál de las clavijas tiene la calabaza (las demás, mantos). */
    const val DE_LA_CALABAZA = 2

    // ---------------------------------------------------------------- Las sombras

    /** Los contornos de todo lo que la lámpara tumba en el cuarto (vistos desde la llama). */
    fun contornos(v: VistaCirculo): List<List<V3>> = buildList {
        val l = v.luzDeLasSombras
        for (c in COLGADAS) add(PiezasCirculo.perfil(l, V3(c.x, c.abajo, c.z), perfilColgado(c)))
        add(PiezasCirculo.perfil(l, TINAJA_1, PERFIL_TINAJA_1)); add(PiezasCirculo.perfil(l, TINAJA_2, PERFIL_TINAJA_2))
        for ((pie, perfil, asas) in listOf(Triple(TINAJA_1, PERFIL_TINAJA_1, ASAS_TINAJA_1), Triple(TINAJA_2, PERFIL_TINAJA_2, ASAS_TINAJA_2)))
            for (lado in listOf(-1f, 1f)) add(asa(l, pie, perfil, asas, lado))
        add(rollo())
        add(listOf(V3(ANAQUEL_DESDE, ANAQUEL_Y, 0.005f), V3(ANAQUEL_DESDE, ANAQUEL_Y, ANAQUEL_FONDO), V3(ANAQUEL_HASTA, ANAQUEL_Y, ANAQUEL_FONDO), V3(ANAQUEL_HASTA, ANAQUEL_Y, 0.005f)))
        for ((pie, perfil) in EN_EL_ANAQUEL) add(PiezasCirculo.perfil(l, pie, perfil))
        add(PiezasCirculo.perfil(l, LENA, listOf(0f to 0.12f, 0.9f to 0.1f)))
        add(PiezasCirculo.perfil(l, MOLINO, listOf(0f to 0.2f, 0.15f to 0.19f, 0.15f to 0.03f, 0.3f to 0.02f)))
        add(PiezasCirculo.perfil(l, CESTO, PERFIL_CESTO))
        add(PiezasCirculo.perfil(l, CANTARO, PERFIL_CANTARO))
        add(listOf(BASTON_PIE + V3(0.02f, 0f, 0.02f), BASTON_ARRIBA + V3(0.02f, 0f, 0.02f), BASTON_ARRIBA + V3(0.02f, 0f, -0.02f), BASTON_PIE + V3(0.02f, 0f, -0.02f)))
        for ((i, z) in CLAVIJAS.withIndex()) if (i != DE_LA_CALABAZA) add(contornoDeManto(z, if (i == 0) 0.78f else 0.92f))
        add(listOf(V3(POYO_DESDE, 0f, POYO_FONDO), V3(POYO_DESDE, POYO_ALTO, POYO_FONDO), V3(POYO_DESDE, POYO_ALTO, 0f), V3(POYO_DESDE, 0f, 0f)))
        if (v.brasero) add(PiezasCirculo.perfil(l, BRASERO, listOf(0f to 0.06f, 0.06f to 0.1f, 0.16f to 0.17f, 0.19f to 0.17f)))
        if (CirculoArcontes.gotera(v.m)) add(PiezasCirculo.perfil(l, GOTERA, listOf(0f to 0.08f, 0.07f to 0.13f)))
        add(listOf(CuartoCirculo.TRANCA_PIE + V3(0f, 0f, 0.03f), CuartoCirculo.TRANCA_ARRIBA + V3(0.03f, 0f, 0.03f), CuartoCirculo.TRANCA_ARRIBA + V3(0.03f, 0f, -0.03f), CuartoCirculo.TRANCA_PIE + V3(0f, 0f, -0.03f)))
    }

    /** El radio de un [perfil] a la altura [h] (entre sus puntos, en línea). */
    private fun radioEn(perfil: List<Pair<Float, Float>>, h: Float): Float {
        for (i in 1 until perfil.size) {
            val (h0, r0) = perfil[i - 1]; val (h1, r1) = perfil[i]
            if (h <= h1) return r0 + (r1 - r0) * ((h - h0) / (h1 - h0).coerceAtLeast(0.001f)).coerceIn(0f, 1f)
        }
        return perfil.last().second
    }

    /** Los dos bordes de un asa de tinaja (del cuello al hombro, salida [fuera]): de fuera y de dentro, en (alto, radio). */
    private fun bordesDeAsa(perfil: List<Pair<Float, Float>>, asas: Pair<Float, Float>, fuera: Float = 0.075f, grueso: Float = 0.024f): Pair<List<Pair<Float, Float>>, List<Pair<Float, Float>>> {
        val (h0, h1) = asas
        val pasos = 8
        val ida = (0..pasos).map { i -> val t = i / pasos.toFloat(); val h = h1 + (h0 - h1) * t; h to radioEn(perfil, h) + fuera * sin(t * 3.1416f) }
        val vuelta = (0..pasos).map { i -> val t = i / pasos.toFloat(); val h = h1 + (h0 - h1) * t; h to radioEn(perfil, h) - 0.01f + (fuera - grueso) * sin(t * 3.1416f) }
        return ida to vuelta
    }

    /**
     * El asa de una tinaja, de lado a la luz: una oreja de barro del hombro al cuello, hecha banda (por dentro queda el
     * hueco), para que la sombra sea **la de una tinaja con sus dos asas** y no la de otra cosa.
     */
    private fun asa(luz: V3, pie: V3, perfil: List<Pair<Float, Float>>, asas: Pair<Float, Float>, lado: Float): List<V3> {
        val d = V3(pie.x - luz.x, 0f, pie.z - luz.z).unidad(); val de = V3(-d.z, 0f, d.x) * lado
        val (ida, vuelta) = bordesDeAsa(perfil, asas)
        return ida.map { (h, r) -> pie + de * r + V3(0f, h, 0f) } + vuelta.reversed().map { (h, r) -> pie + de * r + V3(0f, h, 0f) }
    }

    /** Las asas de una tinaja vistas por quien mira: dos orejas a los lados, con su lado de luz y su hueco oscuro. */
    private fun DrawScope.asas(v: VistaCirculo, pie: V3, perfil: List<Pair<Float, Float>>, asas: Pair<Float, Float>, propio: Color) {
        for (lado in listOf(-1f, 1f)) {
            val de = CamCirculo.DERECHA * lado
            val (ida, vuelta) = bordesDeAsa(perfil, asas)
            val forma = poligono(ida.map { (h, r) -> CamCirculo.p(pie + de * r + V3(0f, h, 0f)) } + vuelta.reversed().map { (h, r) -> CamCirculo.p(pie + de * r + V3(0f, h, 0f)) })
            val medio = pie + de * (radioEn(perfil, (asas.first + asas.second) / 2f) + 0.05f) + V3(0f, (asas.first + asas.second) / 2f, 0f)
            drawPath(forma, v.c(medio, propio, de + PiezasCirculo.A_QUIEN_MIRA * 0.5f))
        }
    }

    private fun perfilColgado(c: Colgado): List<Pair<Float, Float>> {
        val alto = c.arriba - c.abajo
        return when (c.que) {
            Colgada.CEBOLLAS -> listOf(0f to 0.03f, 0.1f to 0.08f, 0.5f * alto to 0.07f, 0.85f * alto to 0.05f, alto to 0.008f)
            Colgada.HIGOS -> listOf(0f to 0.02f, 0.1f to 0.05f, 0.8f * alto to 0.045f, alto to 0.006f)
            Colgada.HIERBAS -> listOf(0f to 0.1f, 0.15f to 0.12f, 0.6f * alto to 0.05f, alto to 0.01f)
            Colgada.CESTO -> listOf(0f to 0.12f, 0.2f to 0.18f, 0.22f to 0.02f, alto to 0.01f)
        }
    }

    /** El contorno de la estera enrollada, tendida: de punta a punta, del suelo a su lomo. */
    private fun rollo(): List<V3> {
        val alto = V3(0f, ROLLO_R, 0f)
        return listOf(ROLLO_PIE - alto, ROLLO_PIE + alto, ROLLO_ARRIBA + alto, ROLLO_ARRIBA - alto)
    }

    private fun contornoDeManto(z: Float, pie: Float): List<V3> =
        listOf(V3(0.03f, CLAVIJA_Y, z - 0.03f), V3(0.08f, CLAVIJA_Y - 0.1f, z - 0.16f), V3(0.08f, pie, z - 0.2f), V3(0.08f, pie, z + 0.19f), V3(0.08f, CLAVIJA_Y - 0.1f, z + 0.15f), V3(0.03f, CLAVIJA_Y, z + 0.03f))

    // ---------------------------------------------------------------- Ayudas: vasijas

    /**
     * Una vasija (tinaja, cántaro, cuenco, cesto) que pisa en [pie] con su [perfil] (alto, radio): la silueta vista desde
     * quien mira y, de lado a lado, el color de cada cara con su luz (la lámpara de un lado, la penumbra o el trapo del otro).
     * Con [boca], la boca por dentro (si se ve desde arriba); con [tapa], un plato encima.
     */
    fun DrawScope.vasija(v: VistaCirculo, pie: V3, perfil: List<Pair<Float, Float>>, propio: Color, boca: Color? = null, tapa: Color? = null, veta: Color? = null) {
        val k = CamCirculo.k(pie); val hondo = CamCirculo.hondo(pie)
        val rMax = perfil.maxOf { it.second }
        fun centro(h: Float) = CamCirculo.p(pie.x, pie.y + h, pie.z)
        fun aplasta(h: Float) = ((CamCirculo.OJO - (pie.y + h)) / hondo).coerceIn(-0.6f, 0.9f)
        val base = perfil.first(); val top = perfil.last()
        val forma = Path().apply {
            val c0 = centro(base.first); val r0 = base.second * k; val a0 = aplasta(base.first) * r0
            moveTo(c0.x - r0, c0.y)
            cubicTo(c0.x - r0, c0.y + a0 * 1.33f, c0.x + r0, c0.y + a0 * 1.33f, c0.x + r0, c0.y)
            for ((h, r) in perfil.drop(1)) { val c = centro(h); lineTo(c.x + r * k, c.y) }
            val ct = centro(top.first); val rt = top.second * k; val at = aplasta(top.first) * rt
            if (at < 0f) cubicTo(ct.x + rt, ct.y + at * 1.33f, ct.x - rt, ct.y + at * 1.33f, ct.x - rt, ct.y) else lineTo(ct.x - rt, ct.y)
            for ((h, r) in perfil.dropLast(1).reversed()) { val c = centro(h); lineTo(c.x - r * k, c.y) }
            close()
        }
        val medio = perfil[perfil.size / 2].first
        val cm = centro(medio)
        val haciaQuien = CamCirculo.HACIA_QUIEN; val derecha = CamCirculo.DERECHA
        val paradas = Array(7) { i ->
            val t = i / 6f; val a = (t - 0.5f) * 3.0f
            val n = haciaQuien * cos(a) + derecha * sin(a)
            t to v.c(pie + V3(0f, medio, 0f) + n * rMax, propio, n)
        }
        drawPath(forma, Brush.horizontalGradient(*paradas, startX = cm.x - rMax * k, endX = cm.x + rMax * k))
        if (veta != null) for (i in 1 until perfil.size - 1) {
            val (h, r) = perfil[i]; val c = centro(h)
            drawLine(veta.copy(alpha = 0.25f), Offset(c.x - r * k * 0.95f, c.y), Offset(c.x + r * k * 0.95f, c.y + 0.4f), 0.5f)
        }
        val ct = centro(top.first); val rt = top.second * k; val at = aplasta(top.first) * rt
        if (at > 0.4f && boca != null) {
            drawOval(v.c(pie + V3(0f, top.first, 0f), lerp(propio, Color.White, 0.15f), ARRIBA), Offset(ct.x - rt, ct.y - at), Size(rt * 2f, at * 2f))
            drawOval(v.c(pie + V3(0f, top.first - 0.05f, 0f), boca, ARRIBA), Offset(ct.x - rt * 0.8f, ct.y - at * 0.8f), Size(rt * 1.6f, at * 1.6f))
        }
        if (tapa != null) {
            val rr = rt * 1.35f; val aa = (at * 1.35f).coerceAtLeast(0.8f)
            drawOval(v.c(pie + V3(0f, top.first + 0.01f, 0f), tapa, ARRIBA), Offset(ct.x - rr, ct.y - aa - 1f), Size(rr * 2f, aa * 2f))
            drawOval(v.c(pie + V3(0f, top.first, 0f), lerp(tapa, ColorCirculo.HOLLIN, 0.4f), haciaQuien), Offset(ct.x - rr, ct.y - aa * 0.3f), Size(rr * 2f, 1.6f))
        }
        // El brillo del barro, del lado de la lámpara, siguiendo el perfil (de cerca de la boca a cerca del pie).
        val lado = if (CamCirculo.p(v.llama).x > cm.x) 1f else -1f
        val luz = v.cuanto(pie + V3(0f, medio, 0f), derecha * lado + haciaQuien * 0.3f)
        if (luz > 0.05f) {
            val alto = top.first - base.first
            val brillo = (0..4).map { i ->
                val h = base.first + alto * (0.82f - 0.6f * i / 4f)
                centro(h) + Offset(lado * radioEn(perfil, h) * k * 0.66f, 0f)
            }
            drawPath(TrazoArcontes.suave(brillo), ColorCirculo.LUZ.copy(alpha = (0.4f * luz).coerceIn(0f, 0.5f)), style = Stroke((0.012f * k).coerceIn(0.6f, 2.4f), cap = StrokeCap.Round), blendMode = BlendMode.Plus)
        }
    }

    // ---------------------------------------------------------------- Lo que cuelga

    fun DrawScope.colgadas(v: VistaCirculo) {
        for (c in COLGADAS.sortedByDescending { CamCirculo.hondo(V3(it.x, 1.7f, it.z)) }) {
            val arriba = CamCirculo.p(c.x, c.arriba, c.z); val k = CamCirculo.k(V3(c.x, 1.7f, c.z))
            // La cuerda desde la viga.
            drawLine(v.c(V3(c.x, c.arriba, c.z), ColorCirculo.CANIZO, ABAJO), arriba, CamCirculo.p(c.x, c.arriba - 0.12f, c.z), 0.6f)
            when (c.que) {
                Colgada.CEBOLLAS -> ristra(v, c, k, ColorCirculo.CEBOLLA, 0.045f, 13)
                Colgada.HIGOS -> ristra(v, c, k, ColorCirculo.HIGO_SECO, 0.026f, 16)
                Colgada.HIERBAS -> hierbas(v, c, k)
                Colgada.CESTO -> cestoColgado(v, c)
            }
        }
    }

    /** Una ristra trenzada: bulbos (o higos secos) en espiga a lo largo de la cuerda, alumbrados de abajo. */
    private fun DrawScope.ristra(v: VistaCirculo, c: Colgado, k: Float, propio: Color, r: Float, cuantos: Int) {
        val az = Azar(c.x.toBits().toLong())
        drawLine(v.c(V3(c.x, 1.7f, c.z), ColorCirculo.CANIZO, ABAJO), CamCirculo.p(c.x, c.arriba - 0.1f, c.z), CamCirculo.p(c.x, c.abajo, c.z), 0.8f)
        for (i in 0 until cuantos) {
            val t = i / (cuantos - 1f)
            val y = c.arriba - 0.12f - (c.arriba - 0.12f - c.abajo) * t
            val lado = if (i % 2 == 0) -1f else 1f
            val w = V3(c.x + lado * r * 0.9f * (1f - 0.4f * t), y, c.z + az.entre(-0.02f, 0.02f))
            val p = CamCirculo.p(w); val rr = r * k * (1f - 0.35f * t) * az.entre(0.85f, 1.1f)
            val luz = v.c(w, propio, V3(lado * 0.4f, -0.9f, 0.3f)); val sombra = v.c(w, propio, V3(-lado * 0.3f, 0.6f, 0.4f))
            drawOval(Brush.verticalGradient(0f to sombra, 1f to luz, startY = p.y - rr, endY = p.y + rr), Offset(p.x - rr, p.y - rr * 0.9f), Size(rr * 2f, rr * 1.9f))
            if (propio == ColorCirculo.CEBOLLA) drawLine(lerp(sombra, ColorCirculo.HOLLIN, 0.3f), p - Offset(0f, rr * 0.9f), p - Offset(lado * rr * 0.4f, rr * 1.5f), 0.5f)
        }
    }

    /** El manojo de hierbas, colgado cabeza abajo: tallos atados arriba y las hojas, verdes grises, abajo. */
    private fun DrawScope.hierbas(v: VistaCirculo, c: Colgado, k: Float) {
        val az = Azar(4747L)
        val atado = CamCirculo.p(c.x, c.arriba - 0.14f, c.z)
        for (i in 0 until 18) {
            val a = az.entre(-0.5f, 0.5f); val largo = az.entre(0.24f, 0.38f)
            val w = V3(c.x + sin(a) * 0.1f, c.arriba - 0.14f - largo, c.z + az.entre(-0.03f, 0.03f))
            val fin = CamCirculo.p(w)
            val verde = lerp(Color(0xFF5E7A3A), Color(0xFF8AA060), az.entre(0f, 0.6f))
            val col = v.c(w, verde, V3(sin(a), -0.8f, 0.4f))
            drawLine(lerp(col, ColorCirculo.HOLLIN, 0.2f), atado, fin, 0.008f * k)
            // Las hojas: largas y estrechas, de dos en dos a lo largo del tallo, caídas hacia la punta (ramillete seco, no racimo).
            val dir = (fin - atado).let { it / it.getDistance().coerceAtLeast(0.1f) }; val n = Offset(-dir.y, dir.x)
            for ((j, f) in listOf(0.35f, 0.55f, 0.75f, 0.92f).withIndex()) {
                val q = atado + (fin - atado) * f; val lado = if (j % 2 == 0) 1f else -1f
                val largo = 0.05f * k; val ancho = 0.009f * k
                val eje = (dir * 0.85f + n * (0.5f * lado)).let { it / it.getDistance() }; val m = Offset(-eje.y, eje.x)
                val hoja = listOf(q, q + eje * (largo * 0.5f) + m * ancho, q + eje * largo, q + eje * (largo * 0.5f) - m * ancho)
                drawPath(TrazoArcontes.suave(hoja, cerrar = true, tension = 0.4f), if (lado > 0f) col else lerp(col, ColorCirculo.HOLLIN, 0.25f))
            }
        }
        drawLine(v.c(V3(c.x, c.arriba, c.z), ColorCirculo.MANTO_ROJO, ABAJO), atado - Offset(0.03f * k, 0f), atado + Offset(0.03f * k, 0.005f * k), 0.02f * k)
    }

    /** El cesto colgado de tres cuerdas (lo que se guarda de los ratones), tapado con un paño. */
    private fun DrawScope.cestoColgado(v: VistaCirculo, c: Colgado) {
        val pie = V3(c.x, c.abajo, c.z)
        val arriba = CamCirculo.p(c.x, c.arriba - 0.12f, c.z)
        for (s in listOf(-0.16f, 0f, 0.16f)) drawLine(v.c(V3(c.x, 1.8f, c.z), ColorCirculo.CANIZO, ABAJO), arriba, CamCirculo.p(c.x + s, c.abajo + 0.2f, c.z + s * 0.3f), 0.5f)
        vasija(v, pie, listOf(0f to 0.12f, 0.1f to 0.17f, 0.2f to 0.18f), ColorCirculo.JUNCO, veta = ColorCirculo.JUNCO_OSCURO)
        // El paño que asoma por el borde, caído de un lado.
        val k = CamCirculo.k(pie); val borde = CamCirculo.p(c.x + 0.1f, c.abajo + 0.2f, c.z + 0.05f)
        drawPath(poligono(listOf(borde, borde + Offset(0.08f * k, 0f), borde + Offset(0.07f * k, 0.1f * k), borde + Offset(0.03f * k, 0.07f * k))), v.c(pie + V3(0.12f, 0.15f, 0f), ColorCirculo.LINO, V3(0.5f, -0.6f, 0.6f)))
    }

    // ---------------------------------------------------------------- Lo de la pared

    fun DrawScope.dePared(v: VistaCirculo) {
        val mojados = CirculoArcontes.mantosMojados(v.m)
        for ((i, z) in CLAVIJAS.withIndex()) {
            val p = CamCirculo.p(0f, CLAVIJA_Y, z)
            when (i) {
                0 -> manto(v, z, 0.78f, ColorCirculo.MANTO_PARDO, mojados)
                DE_LA_CALABAZA -> calabaza(v, z)
                else -> manto(v, z, 0.92f, ColorCirculo.MANTO_ROJO, mojados)
            }
            drawLine(v.c(V3(0.04f, CLAVIJA_Y, z), ColorCirculo.VIGA, DE_LA_PUERTA), p, CamCirculo.p(0.08f, CLAVIJA_Y + 0.01f, z), 1.4f, StrokeCap.Round)
        }
        baston(v)
        esteraEnrollada(v)
        anaquel(v)
    }

    private fun DrawScope.anaquel(v: VistaCirculo) {
        val x0 = ANAQUEL_DESDE; val x1 = ANAQUEL_HASTA; val y = ANAQUEL_Y; val g = ANAQUEL_GRUESO; val f = ANAQUEL_FONDO
        // Las dos estacas metidas en el adobe, debajo.
        for (x in listOf(x0 + 0.12f, x1 - 0.12f)) {
            val estaca = listOf(V3(x - 0.02f, y, 0.005f), V3(x - 0.02f, y, f * 0.8f), V3(x + 0.02f, y, f * 0.8f), V3(x + 0.02f, y, 0.005f))
            cara(v, listOf(V3(x - 0.02f, y - 0.05f, 0.005f), V3(x - 0.02f, y, f * 0.8f), V3(x + 0.02f, y, f * 0.8f), V3(x + 0.02f, y - 0.05f, 0.005f)), ColorCirculo.VIGA, V3(0f, -0.6f, 0.8f))
            cara(v, estaca, lerp(ColorCirculo.VIGA, ColorCirculo.HOLLIN, 0.2f), ABAJO)
        }
        // La tabla: lo de abajo (lo ve la lámpara), el canto y lo de arriba.
        cara(v, listOf(V3(x0, y, 0.005f), V3(x1, y, 0.005f), V3(x1, y, f), V3(x0, y, f)), ColorCirculo.TABLA, ABAJO)
        cara(v, listOf(V3(x0, y, f), V3(x1, y, f), V3(x1, y + g, f), V3(x0, y + g, f)), ColorCirculo.TABLA, A_QUIEN_MIRA)
        cara(v, listOf(V3(x0, y + g, 0.005f), V3(x1, y + g, 0.005f), V3(x1, y + g, f), V3(x0, y + g, f)), lerp(ColorCirculo.TABLA, Color(0xFFB08A60), 0.2f), ARRIBA)
        drawLine(v.c(V3((x0 + x1) / 2f, y + g, f), lerp(ColorCirculo.TABLA, ColorCirculo.CAL, 0.3f), V3(0f, 0.3f, 1f)).copy(alpha = 0.6f), CamCirculo.p(x0, y + g, f), CamCirculo.p(x1, y + g, f), 0.5f)
        // Lo de encima: los cuencos apilados, la jarrita del aceite, el frasco de la sal.
        val tonos = listOf(lerp(ColorCirculo.BARRO_COCIDO, ColorCirculo.BARRO, 0.4f), ColorCirculo.BARRO_COCIDO, lerp(ColorCirculo.CAL, ColorCirculo.BARRO, 0.35f))
        for ((i, cosa) in EN_EL_ANAQUEL.withIndex()) vasija(v, cosa.first, cosa.second, tonos[i], veta = ColorCirculo.HOLLIN)
    }

    /** Un manto colgado de su clavija: la tela que cae en pliegues; mojado, más oscuro, con su goteo en el suelo. */
    private fun DrawScope.manto(v: VistaCirculo, z: Float, pie: Float, propio: Color, mojado: Boolean) {
        val tela = if (mojado) lerp(propio, ColorCirculo.HOLLIN, 0.3f) else propio
        val c = contornoDeManto(z, pie)
        val forma = TrazoArcontes.suave(c.map { CamCirculo.p(it) }, cerrar = true, tension = 0.25f)
        val a = CamCirculo.p(0.08f, 1.2f, z - 0.2f); val b = CamCirculo.p(0.08f, 1.2f, z + 0.19f)
        drawPath(forma, Brush.linearGradient(0f to v.c(V3(0.08f, 1.2f, z - 0.2f), tela, V3(1f, 0f, -0.5f)), 0.5f to v.c(V3(0.1f, 1.2f, z), tela, V3(1f, -0.2f, 0.2f)),
            1f to v.c(V3(0.08f, 1.2f, z + 0.19f), tela, V3(1f, 0f, 0.6f)), start = a, end = b))
        // Los pliegues: rayas de sombra que bajan de la clavija y se abren, con el lomo claro al lado.
        val arriba = CamCirculo.p(0.05f, CLAVIJA_Y - 0.04f, z)
        val kk = CamCirculo.k(V3(0.08f, 1.2f, z))
        for (s in listOf(-0.12f, -0.04f, 0.05f, 0.13f)) {
            val abajo = CamCirculo.p(0.08f, pie + 0.03f, z + s)
            drawLine(lerp(tela, ColorCirculo.HOLLIN, 0.55f).copy(alpha = 0.5f), arriba + (abajo - arriba) * 0.2f, abajo, 0.014f * kk)
            drawLine(v.c(V3(0.1f, 1.2f, z + s), lerp(tela, Color.White, 0.2f), V3(1f, 0f, 0.3f)).copy(alpha = 0.45f), arriba + (abajo - arriba) * 0.25f + Offset(0.01f * kk, 0f), abajo + Offset(0.012f * kk, 0f), 0.007f * kk)
        }
        if (mojado) chorrea(v, z, pie, tela)
    }

    /**
     * El manto mojado chorrea: el bajo más oscuro y empapado, gotas colgando del borde y, en el suelo, la mancha oscura del
     * agua con el brillo de la lámpara.
     */
    private fun DrawScope.chorrea(v: VistaCirculo, z: Float, pie: Float, tela: Color) {
        val kk = CamCirculo.k(V3(0.1f, pie, z))
        val bajo = poligono(listOf(CamCirculo.p(0.08f, pie + 0.25f, z - 0.2f), CamCirculo.p(0.08f, pie + 0.25f, z + 0.19f), CamCirculo.p(0.08f, pie, z + 0.19f), CamCirculo.p(0.08f, pie, z - 0.2f)))
        drawPath(bajo, Brush.verticalGradient(0f to Color(0xFF1C1620).copy(alpha = 0f), 1f to Color(0xFF1C1620).copy(alpha = 0.4f), startY = CamCirculo.p(0.08f, pie + 0.25f, z).y, endY = CamCirculo.p(0.08f, pie, z).y))
        val suelo = CuartoCirculo.formaDe(PiezasCirculo.Plano.SUELO)
        clipPath(suelo) {
            PiezasCirculo.run {
                manchaEnPlano(V3(0.2f, 0f, z), V3(0.24f, 0f, 0f), V3(0f, 0f, 0.26f), Color(0xFF1C1A26), 0.6f, 0.6f, suma = false)
                manchaEnPlano(V3(0.24f, 0f, z + 0.05f), V3(0.12f, 0f, 0f), V3(0f, 0f, 0.14f), ColorCirculo.LUZ, 0.22f * v.fuerza, 0.4f)
            }
        }
        val az = Azar((z * 1000f).toLong())
        for (s in listOf(-0.14f, -0.03f, 0.09f, 0.16f)) {
            val q = CamCirculo.p(0.08f, pie - 0.005f, z + s)
            val largo = az.entre(0.02f, 0.05f) * kk
            drawLine(lerp(tela, ColorCirculo.HOLLIN, 0.4f), q, q + Offset(0f, largo), 0.012f * kk, StrokeCap.Round)
            drawCircle(lerp(v.colorFuera, Color.White, 0.5f).copy(alpha = 0.7f), 0.006f * kk, q + Offset(0f, largo))
        }
    }

    /** La calabaza del agua, colgada de su cuerda. */
    private fun DrawScope.calabaza(v: VistaCirculo, z: Float) {
        val clavija = CamCirculo.p(0.06f, CLAVIJA_Y, z)
        val pie = V3(0.1f, 1.16f, z)
        drawLine(v.c(pie, ColorCirculo.CANIZO, DE_LA_PUERTA), clavija, CamCirculo.p(0.1f, 1.38f, z), 0.5f)
        vasija(v, pie, listOf(0f to 0.03f, 0.05f to 0.07f, 0.1f to 0.075f, 0.15f to 0.045f, 0.19f to 0.05f, 0.24f to 0.025f, 0.26f to 0.02f), Color(0xFFC0A060))
    }

    /** El bastón apoyado en la pared, junto al rincón. */
    private fun DrawScope.baston(v: VistaCirculo) {
        val a = CamCirculo.p(BASTON_PIE); val b = CamCirculo.p(BASTON_ARRIBA)
        val medio = BASTON_PIE + (BASTON_ARRIBA - BASTON_PIE) * 0.5f
        drawLine(v.c(medio, ColorCirculo.VIGA, V3(0.8f, 0f, 0.6f)), a, b, 1.7f, StrokeCap.Round)
        drawLine(v.c(medio, lerp(ColorCirculo.VIGA, ColorCirculo.CEBOLLA, 0.4f), V3(1f, 0f, 0.8f)), a + Offset(0.5f, 0f), b + Offset(0.5f, 0f), 0.5f, StrokeCap.Round)
        // El cayado de arriba, curvo.
        drawArc(v.c(BASTON_ARRIBA, ColorCirculo.VIGA, DE_LA_PUERTA), 180f, 200f, false, b - Offset(4f, 2.2f), Size(4.6f, 4.4f), style = Stroke(1.6f, cap = StrokeCap.Round))
    }

    /**
     * La estera enrollada, tendida al pie de la pared de la ventana, atada con dos cuerdas: el lomo lo toca la lámpara
     * (de abajo, de lado), el vientre se hunde en su sombra, y la boca da a quien mira, con la espiral del junco.
     */
    private fun DrawScope.esteraEnrollada(v: VistaCirculo) {
        val a = CamCirculo.p(ROLLO_PIE); val b = CamCirculo.p(ROLLO_ARRIBA); val k = CamCirculo.k(ESTERA_ROLLO)
        val dir = b - a; val l = dir.getDistance().coerceAtLeast(1f); val n = Offset(dir.y / l, -dir.x / l)
        val r = ROLLO_R * k
        val medio = (ROLLO_PIE + ROLLO_ARRIBA) * 0.5f
        drawLine(Brush.linearGradient(0f to v.c(medio, ColorCirculo.JUNCO, ARRIBA), 0.45f to v.c(medio, ColorCirculo.JUNCO, V3(0.2f, 0.4f, 1f)),
            1f to v.c(medio, ColorCirculo.JUNCO_OSCURO, V3(0f, -0.7f, 0.7f)), start = a + n * r, end = a - n * r), a, b, r * 2f)
        // Los haces de junco, a lo largo, y la boca del rollo, con la espiral.
        for (s in listOf(-0.5f, 0f, 0.5f)) drawLine(v.c(medio, ColorCirculo.JUNCO_OSCURO, A_QUIEN_MIRA).copy(alpha = 0.45f), a + n * (r * s), b + n * (r * s), 0.45f)
        val boca = Size(r * 1.1f, r * 2f)
        drawOval(v.c(ROLLO_ARRIBA, lerp(ColorCirculo.JUNCO, ColorCirculo.JUNCO_OSCURO, 0.4f), V3(1f, 0.2f, 0.3f)), b - Offset(boca.width / 2f, boca.height / 2f), boca)
        drawArc(v.c(ROLLO_ARRIBA, ColorCirculo.JUNCO_OSCURO, A_QUIEN_MIRA), 0f, 300f, false, b - Offset(r * 0.3f, r * 0.6f), Size(r * 0.6f, r * 1.2f), style = Stroke(0.5f))
        drawCircle(ColorCirculo.HOLLIN.copy(alpha = 0.7f), r * 0.12f, b)
        for (t in listOf(0.22f, 0.74f)) {
            val c = a + dir * t; val cuerda = v.c(medio, ColorCirculo.CUERO, A_QUIEN_MIRA)
            drawLine(cuerda, c - n * r, c + n * r, 1f)
        }
    }

    // ---------------------------------------------------------------- Lo del suelo

    fun DrawScope.delSuelo(v: VistaCirculo) {
        lena(v)
        val barro2 = lerp(ColorCirculo.BARRO_COCIDO, ColorCirculo.ADOBE, 0.4f)
        asas(v, TINAJA_1, PERFIL_TINAJA_1, ASAS_TINAJA_1, ColorCirculo.BARRO_COCIDO)
        vasija(v, TINAJA_1, PERFIL_TINAJA_1, ColorCirculo.BARRO_COCIDO, tapa = lerp(ColorCirculo.BARRO_COCIDO, ColorCirculo.CAL, 0.25f), veta = ColorCirculo.HOLLIN)
        asas(v, TINAJA_2, PERFIL_TINAJA_2, ASAS_TINAJA_2, barro2)
        vasija(v, TINAJA_2, PERFIL_TINAJA_2, barro2, tapa = ColorCirculo.BARRO, veta = ColorCirculo.HOLLIN)
        molino(v)
        vasija(v, CESTO, PERFIL_CESTO, ColorCirculo.JUNCO, boca = ColorCirculo.JUNCO_OSCURO, veta = ColorCirculo.JUNCO_OSCURO)
        // Las madejas de lino de Judit, en el cesto (azules, «manos azules»).
        val bc = CamCirculo.p(CESTO.x, 0.25f, CESTO.z); val kc = CamCirculo.k(CESTO)
        drawOval(v.c(CESTO + V3(0f, 0.26f, 0f), ColorCirculo.MANTO_AZUL, ARRIBA), bc - Offset(0.12f * kc, 0.04f * kc), Size(0.16f * kc, 0.05f * kc))
        drawOval(v.c(CESTO + V3(0f, 0.26f, 0f), ColorArcontes.LINO, ARRIBA), bc - Offset(0.0f, 0.045f * kc), Size(0.11f * kc, 0.045f * kc))
        poyo(v)
        if (v.brasero) brasero(v)
        if (CirculoArcontes.gotera(v.m)) gotera(v)
    }

    /** El haz de leña de pie en el rincón de la puerta: palos casi paralelos, atados (ninguno cruzado). */
    private fun DrawScope.lena(v: VistaCirculo) {
        val az = Azar(6161L)
        for (i in 0 until 9) {
            val s = (i - 4) * 0.026f
            val pie = LENA + V3(0.03f + az.entre(-0.02f, 0.02f), 0f, s)
            val arriba = LENA + V3(0.0f, 0.82f + az.entre(-0.08f, 0.08f), s * 0.8f + az.entre(-0.01f, 0.01f))
            drawLine(v.c(pie + V3(0f, 0.4f, 0f), lerp(ColorCirculo.VIGA, ColorCirculo.CANIZO, az.entre(0f, 0.5f)), V3(1f, 0f, 0.4f)), CamCirculo.p(pie), CamCirculo.p(arriba), az.entre(1.2f, 2f), StrokeCap.Round)
        }
        for (h in listOf(0.22f, 0.6f)) drawLine(v.c(LENA + V3(0f, h, 0f), ColorCirculo.CANIZO, DE_LA_PUERTA), CamCirculo.p(LENA + V3(0.05f, h, -0.12f)), CamCirculo.p(LENA + V3(0.05f, h + 0.01f, 0.12f)), 0.8f)
    }

    /** El molino de mano: la piedra de abajo y la de arriba, de basalto, con su palo. */
    private fun DrawScope.molino(v: VistaCirculo) {
        vasija(v, MOLINO, listOf(0f to 0.2f, 0.08f to 0.2f), ColorCirculo.PIEDRA)
        vasija(v, MOLINO + V3(0f, 0.08f, 0f), listOf(0f to 0.18f, 0.07f to 0.18f), lerp(ColorCirculo.PIEDRA, ColorCirculo.CAL, 0.12f), boca = ColorCirculo.PIEDRA)
        val a = CamCirculo.p(MOLINO + V3(0.12f, 0.15f, 0.05f)); val b = CamCirculo.p(MOLINO + V3(0.12f, 0.34f, 0.05f))
        drawLine(v.c(MOLINO + V3(0.12f, 0.25f, 0f), ColorCirculo.VIGA, V3(0.6f, 0f, 0.8f)), a, b, 1.4f, StrokeCap.Round)
    }

    /** El poyo de adobe con el cántaro del agua (y donde se sube el gato). */
    private fun DrawScope.poyo(v: VistaCirculo) {
        val x0 = POYO_DESDE; val x1 = CuartoCirculo.LARGO; val z1 = POYO_FONDO; val h = POYO_ALTO
        // Revocado de barro, no de cal: del color de la tierra del suelo, más claro arriba donde se sientan.
        val barro = lerp(ColorCirculo.ADOBE, ColorCirculo.BARRO, 0.3f)
        val frente = listOf(V3(x0, 0f, z1), V3(x1, 0f, z1), V3(x1, h, z1), V3(x0, h, z1))
        caraDegradada(v, frente, barro, DE_LA_VENTANA, V3(x0, h * 0.6f, z1), V3(x0 + 0.8f, h * 0.6f, z1))
        drawPath(CamCirculo.forma(frente), Brush.verticalGradient(0f to Color(0xFFE8E0E4), 1f to Color(0xFFA898A8), startY = CamCirculo.p(x0, h, z1).y, endY = CamCirculo.p(x0, 0f, z1).y), blendMode = BlendMode.Multiply)
        caraDegradada(v, listOf(V3(x0, 0f, 0f), V3(x0, 0f, z1), V3(x0, h, z1), V3(x0, h, 0f)), barro, V3(-1f, 0f, 0f), V3(x0, h * 0.6f, 0.02f), V3(x0, h * 0.6f, z1))
        caraDegradada(v, listOf(V3(x0, h, 0f), V3(x0, h, z1), V3(x1, h, z1), V3(x1, h, 0f)), ColorCirculo.ADOBE, ARRIBA, V3(x0, h, z1 / 2f), V3(x0 + 0.8f, h, z1 / 2f))
        materiaDelPoyo(v, frente, barro)
        // El canto de arriba, gastado y redondo, y la arista de la esquina; abajo, la junta con el suelo.
        drawLine(v.c(V3(x0 + 0.3f, h, z1), ColorCirculo.ADOBE, V3(-0.3f, 0.6f, 0.8f)), CamCirculo.p(x0, h, z1), CamCirculo.p(x1, h, z1), 1f, StrokeCap.Round)
        drawLine(v.c(V3(x0, h * 0.5f, z1), ColorCirculo.ADOBE, V3(-0.8f, 0.2f, 0.6f)), CamCirculo.p(x0, 0.02f, z1), CamCirculo.p(x0, h, z1), 0.8f)
        drawLine(v.c(V3(x0 + 0.4f, 0f, z1), ColorCirculo.HOLLIN, ARRIBA).copy(alpha = 0.5f), CamCirculo.p(x0, 0f, z1), CamCirculo.p(x1, 0f, z1), 1f)
        vasija(v, CANTARO, PERFIL_CANTARO, ColorCirculo.BARRO_COCIDO, boca = ColorCirculo.HOLLIN, veta = ColorCirculo.HOLLIN)
        val asa0 = CamCirculo.p(CANTARO + V3(0.1f, 0.3f, -0.02f)); val asa1 = CamCirculo.p(CANTARO + V3(0.12f, 0.12f, -0.02f))
        drawPath(TrazoArcontes.suave(listOf(asa0, asa0 + Offset(3.6f, 1f), asa1 + Offset(2.2f, -1f), asa1)), v.c(CANTARO + V3(0.12f, 0.2f, 0f), ColorCirculo.BARRO_COCIDO, V3(1f, 0f, 0f)), style = Stroke(1.2f))
    }

    /**
     * La materia del revoque de barro del poyo (de cerca se ve): las pajas que asoman, unas grietas de lo seco, el pie más
     * oscuro (lo rozan los pies y le sube la humedad) y unos desconchones donde se ve el adobe de debajo.
     */
    private fun DrawScope.materiaDelPoyo(v: VistaCirculo, frente: List<V3>, barro: Color) {
        val az = Azar(4848L)
        val (a, b, _, d) = frente
        fun en(s: Float, t: Float) = a + (b - a) * s + (d - a) * t
        clipPath(CamCirculo.forma(frente)) {
            // El pie: una banda oscura y blanda, de borde irregular.
            val pie = (0..8).map { i -> CamCirculo.p(en(i / 8f, 0.18f + az.entre(-0.05f, 0.06f))) } + listOf(CamCirculo.p(en(1f, -0.1f)), CamCirculo.p(en(0f, -0.1f)))
            drawPath(TrazoArcontes.suave(pie, cerrar = true, tension = 0.3f), v.c(en(0.3f, 0.1f), lerp(barro, ColorCirculo.HOLLIN, 0.4f), DE_LA_VENTANA).copy(alpha = 0.45f))
            repeat(4) {
                val c = en(az.entre(0.05f, 0.7f), az.entre(0.3f, 0.85f)); val p = CamCirculo.p(c); val k = CamCirculo.k(c)
                mancha(p, az.entre(0.03f, 0.06f) * k, az.entre(0.02f, 0.035f) * k, v.c(c, ColorCirculo.ADOBE, DE_LA_VENTANA), 0.7f)
            }
            repeat(40) {
                val c = en(az.entre(0f, 1f), az.entre(0.05f, 0.95f)); val p = CamCirculo.p(c); val k = CamCirculo.k(c)
                val g = az.entre(-0.6f, 0.6f); val l = az.entre(0.015f, 0.035f) * k
                drawLine(v.c(c, lerp(ColorCirculo.JUNCO, Color(0xFFE8D08A), az.real()), DE_LA_VENTANA).copy(alpha = 0.55f), p, p + Offset(cos(g) * l, sin(g) * l), 0.6f, StrokeCap.Round)
            }
            repeat(3) {
                var c = en(az.entre(0.1f, 0.8f), 1f)
                val oscuro = v.c(c, lerp(barro, ColorCirculo.HOLLIN, 0.6f), DE_LA_VENTANA).copy(alpha = 0.6f)
                repeat(4) { val sig = c + V3(az.entre(-0.03f, 0.04f), -az.entre(0.05f, 0.09f), 0f); drawLine(oscuro, CamCirculo.p(c), CamCirculo.p(sig), 0.6f, StrokeCap.Round); c = sig }
            }
        }
    }

    /** El brasero de barro con sus ascuas (en invierno): su luz roja la pinta [LuzCirculo]. */
    private fun DrawScope.brasero(v: VistaCirculo) {
        val pie = BRASERO
        for (s in listOf(-0.08f, 0.08f)) drawLine(v.c(pie, ColorCirculo.BARRO, V3(0.5f, 0f, 0.8f)), CamCirculo.p(pie + V3(s, 0f, 0.04f)), CamCirculo.p(pie + V3(s * 0.8f, 0.07f, 0.04f)), 1.6f, StrokeCap.Round)
        vasija(v, pie + V3(0f, 0.06f, 0f), listOf(0f to 0.08f, 0.06f to 0.15f, 0.12f to 0.17f), ColorCirculo.BARRO_COCIDO, boca = Color(0xFF3A1E16), veta = ColorCirculo.HOLLIN)
        val boca = CamCirculo.p(pie + V3(0f, 0.18f, 0f)); val k = CamCirculo.k(pie)
        val az = Azar(1212L)
        repeat(9) {
            val q = boca + Offset(az.entre(-0.11f, 0.11f) * k, az.entre(-0.025f, 0.02f) * k)
            drawCircle(lerp(Color(0xFF7A2A16), Color(0xFFFF7A2E), az.real()), az.entre(0.7f, 1.4f), q)
        }
    }

    /** El cuenco de la gotera, con agua (las gotas que caen, en la parte viva). */
    private fun DrawScope.gotera(v: VistaCirculo) {
        // El charco que se ha ido haciendo alrededor (salpica fuera del cuenco), con el reflejo de la llama.
        clipPath(CuartoCirculo.formaDe(PiezasCirculo.Plano.SUELO)) {
            PiezasCirculo.run {
                manchaEnPlano(GOTERA + V3(0.02f, 0f, 0.03f), V3(0.3f, 0f, 0.04f), V3(-0.05f, 0f, 0.24f), Color(0xFF1A1E2A), 0.55f, 0.55f, suma = false)
                manchaEnPlano(GOTERA + V3(-0.12f, 0f, 0.1f), V3(0.08f, 0f, 0f), V3(0f, 0f, 0.05f), ColorCirculo.LUZ, 0.4f * v.fuerza, 0.35f)
            }
        }
        val k = CamCirculo.k(GOTERA)
        vasija(v, GOTERA, PERFIL_GOTERA, lerp(ColorCirculo.BARRO_COCIDO, ColorCirculo.BARRO, 0.5f), boca = lerp(Color(0xFF1E2636), v.colorFuera, 0.2f))
        // El agua del cuenco: el reflejo de la llama, una raya viva, y los anillos de la última gota.
        val boca = CamCirculo.p(GOTERA + V3(0f, 0.07f, 0f))
        drawOval(ColorCirculo.LUZ.copy(alpha = (0.75f * v.fuerza).coerceIn(0f, 0.8f)), boca + Offset(-0.07f * k, -0.006f * k), Size(0.05f * k, 0.014f * k), blendMode = BlendMode.Plus)
        for (r in listOf(0.035f, 0.065f)) drawOval(lerp(v.colorFuera, Color.White, 0.4f).copy(alpha = 0.4f), boca - Offset(r * k, r * k * 0.28f), Size(2f * r * k, 0.56f * r * k), style = Stroke(0.006f * k))
        // La mancha de humedad en el techo, encima.
        val kt = CamCirculo.k(V3(GOTERA.x, CuartoCirculo.ALTO, GOTERA.z))
        mancha(CamCirculo.p(GOTERA.x, CuartoCirculo.ALTO, GOTERA.z), 0.22f * kt, 0.08f * kt, Color(0xFF2A2430), 0.5f)
    }

    private val PERFIL_GOTERA = listOf(0f to 0.075f, 0.05f to 0.12f, 0.075f to 0.13f)
}
