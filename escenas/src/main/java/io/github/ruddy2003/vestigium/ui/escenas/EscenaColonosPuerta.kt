package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.EscenaColonos.Senal
import io.github.ruddy2003.vestigium.ui.escenas.HorasColonos.Puerta
import io.github.ruddy2003.vestigium.ui.escenas.PiezasColonos.lerpO
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.resplandor
import kotlin.math.cos
import kotlin.math.sin

/**
 * La pared de láminas de la casa de Ruth y su puerta (`revision_1_colonos.md`, punto 3).
 *
 * La pared, de tres orígenes: la lámina galvanizada, la oxidada y, arriba, un trozo de la azul vieja; con sus ondas (cada
 * falda con su luz, según por dónde venga el sol), las filas de clavos con su chorreón de óxido, un remiendo de lámina lisa
 * clavado sobre la costura, la salpicadura de barro abajo y la sombra del alero con el filo quebrado por las ondas.
 *
 * La puerta, de tablas con su Z, colgada del marco de la izquierda y **entornada un palmo**: por la rendija, la penumbra
 * cálida de dentro y lo que se adivina (la repisa con sus frascos, la olla colgada, la orilla de la mesa con el farol de la
 * cocina); de noche, con el farol encendido, la rendija encendida, un hilo de luz entre las tablas y su raya en el escalón y
 * en la tierra ([rayaDeLuz]).
 */
internal object PuertaColonos {
    private val C = ColorColonos
    private const val ESQUINA = CasaColonos.ESQUINA
    /** El verde lavado de la lámina de encima de la puerta (y del remiendo). */
    private val VERDE = Color(0xFF718A6C)
    private const val ALERO = CasaColonos.ALERO
    private const val VUELO = CasaColonos.VUELO
    private const val PUERTA0 = CasaColonos.PUERTA0
    private const val PUERTA1 = CasaColonos.PUERTA1
    private const val DINTEL = 1.98f
    private const val UMBRAL = 0.24f
    /** El paso de la onda de la lámina, en metros. */
    private const val ONDA = 0.076f
    private val NORMAL = CasaColonos.NORMAL
    private val A_LO_LARGO = V3(CasaColonos.U.x, 0f, CasaColonos.U.y)

    private fun q(t: Float, y: Float, o: Float = 0f): Offset = CasaColonos.q(t, y, o)

    /** Una falda de la onda: la que mira hacia la puerta ([lado] −1) o hacia la esquina (+1). */
    private fun falda(lado: Float): V3 = NORMAL * 0.85f + A_LO_LARGO * (0.53f * lado)

    /** Un paño de lámina: de [t0] a [t1] a lo largo de la pared, de [y0] a [y1] de alto. */
    private class Pano(val t0: Float, val t1: Float, val y0: Float, val y1: Float, val color: Color)

    private val PANOS = listOf(
        Pano(-1.8f, PUERTA0 - 0.07f, 0f, ALERO, lerp(C.LAMINA, C.OXIDO, 0.2f)),
        Pano(PUERTA0 - 0.07f, PUERTA1 + 0.07f, DINTEL + 0.07f, ALERO, lerp(VERDE, C.LAMINA, 0.3f)),
        Pano(PUERTA1 + 0.07f, ESQUINA, 0f, 1.6f, lerp(C.OXIDO, C.LAMINA, 0.3f)),
        Pano(PUERTA1 + 0.07f, ESQUINA, 1.52f, ALERO, lerp(C.AZUL, C.LAMINA, 0.25f)),
    )

    // ---------------------------------------------------------------- La pared

    /** La pared de láminas, de la puerta a la esquina, cortada por el borde; con su remiendo, sus clavos y el barro de abajo. */
    fun DrawScope.pared(v: VistaColonos) {
        val centro = q(1.1f, 1f, 0.05f)
        val pinta = v.pintaCerca(NORMAL, centro)
        val faldaA = v.pintaCerca(falda(-1f), centro); val faldaB = v.pintaCerca(falda(1f), centro)
        val az = SitioColonos.fijo("pared de Ruth")
        for (p in PANOS) pano(p, pinta, faldaA, faldaB, az)
        remiendo(pinta)
        // El barro que salpica la lluvia, abajo: tres franjas, más oscuro contra el suelo.
        for ((i, y) in listOf(0.34f, 0.2f, 0.09f).withIndex()) {
            drawPath(poligono(q(-1.8f, y), q(ESQUINA, y), q(ESQUINA, 0f), q(-1.8f, 0f)), pinta(lerp(C.TIERRA, C.OXIDO, 0.25f)).copy(alpha = 0.16f + 0.1f * i))
        }
        // La arista de la esquina, con su luz o su sombra.
        drawLine(pinta(lerp(C.LAMINA, Color.White, 0.35f)), q(ESQUINA, ALERO, 0f), q(ESQUINA, 0f, 0f), 1.2f)
        // La escarcha en las láminas, las mañanas de invierno.
        val mes = v.m.ficha.dia.substring(5, 7).toInt()
        if (mes in listOf(12, 1, 2) && v.m.hora < 9.5 && v.m.hora > 5.5) {
            val cuatro = listOf(q(-1.8f, ALERO), q(ESQUINA, ALERO), q(ESQUINA, 0f), q(-1.8f, 0f))
            drawPath(poligono(cuatro), Brush.verticalGradient(listOf(Color.Transparent, C.NIEVE.copy(alpha = 0.22f)), cuatro[0].y, cuatro[3].y))
        }
    }

    /** Un paño: su color, las ondas (las dos faldas con su luz y la cresta), la costura, los clavos con su óxido. */
    private fun DrawScope.pano(p: Pano, pinta: (Color) -> Color, faldaA: (Color) -> Color, faldaB: (Color) -> Color, az: Azar) {
        drawPath(poligono(q(p.t0, p.y1), q(p.t1, p.y1), q(p.t1, p.y0), q(p.t0, p.y0)), pinta(p.color))
        val cresta = pinta(lerp(p.color, Color.White, 0.3f)).copy(alpha = 0.4f)
        var t = p.t0 + ONDA * 0.25f
        while (t < p.t1 - ONDA * 0.3f) {
            val m = t + ONDA / 2f
            if (q(t + ONDA, 1f).x > -4f) {
                drawPath(poligono(q(t, p.y1), q(m, p.y1), q(m, p.y0), q(t, p.y0)), faldaA(p.color).copy(alpha = 0.6f))
                drawPath(poligono(q(m, p.y1), q(t + ONDA, p.y1), q(t + ONDA, p.y0), q(m, p.y0)), faldaB(p.color).copy(alpha = 0.6f))
                drawLine(cresta, q(m, p.y1), q(m, p.y0), 0.5f)
            }
            t += ONDA
        }
        // La costura: el canto del paño de encima, con su luz, y la sombrita que echa.
        drawLine(pinta(lerp(p.color, C.NEGRA, 0.45f)).copy(alpha = 0.7f), q(p.t0 + 0.012f, p.y1), q(p.t0 + 0.012f, p.y0), 0.8f)
        drawLine(pinta(lerp(p.color, Color.White, 0.35f)).copy(alpha = 0.6f), q(p.t0, p.y1), q(p.t0, p.y0), 0.6f)
        if (p.y0 > 0.05f) drawLine(pinta(lerp(p.color, C.NEGRA, 0.4f)).copy(alpha = 0.6f), q(p.t0, p.y0 - 0.01f), q(p.t1, p.y0 - 0.01f), 0.9f)
        // Los clavos de las tres filas (en las crestas, cada tres ondas) y el chorreón de óxido que baja de cada uno.
        for (y in listOf(0.14f, 1.04f, 1.96f)) {
            if (y < p.y0 + 0.05f || y > p.y1 - 0.04f) continue
            var c = p.t0 + ONDA * 0.75f
            while (c < p.t1 - 0.03f) {
                val n = q(c, y)
                if (n.x > -2f) {
                    val baja = az.entre(0.06f, 0.4f)
                    drawLine(pinta(C.OXIDO).copy(alpha = az.entre(0.25f, 0.5f)), n, q(c + az.entre(-0.01f, 0.01f), (y - baja).coerceAtLeast(p.y0)), az.entre(0.6f, 1.3f))
                    drawCircle(pinta(lerp(C.LAMINA_OSC, C.NEGRA, 0.3f)), 0.9f, n)
                }
                c += ONDA * 3f
            }
        }
    }

    /** El remiendo: un trozo de lámina lisa, verde lavada, clavado sobre la lámina oxidada, un poco torcido. */
    private fun DrawScope.remiendo(pinta: (Color) -> Color) {
        val cuatro = listOf(q(0.89f, 0.98f, 0.006f), q(1.05f, 1.02f, 0.006f), q(1.06f, 0.37f, 0.006f), q(0.9f, 0.33f, 0.006f))
        val color = lerp(VERDE, C.LAMINA, 0.2f)
        drawPath(poligono(cuatro.map { it + Offset(1.2f, 1.4f) }), Color.Black.copy(alpha = 0.18f))
        drawPath(poligono(cuatro), Brush.linearGradient(listOf(pinta(lerp(color, C.LAMINA, 0.3f)), pinta(color), pinta(lerp(color, C.NEGRA, 0.2f))), cuatro[0], cuatro[2]))
        drawLine(pinta(lerp(color, Color.White, 0.3f)), cuatro[0], cuatro[1], 0.8f)
        // Una mancha más clara donde se le cayó la pintura, y el óxido corrido desde abajo.
        drawPath(poligono(lerpO(cuatro[0], cuatro[2], 0.2f), lerpO(cuatro[0], cuatro[2], 0.35f), lerpO(cuatro[1], cuatro[3], 0.55f), lerpO(cuatro[1], cuatro[3], 0.4f)), pinta(lerp(color, C.LAMINA, 0.55f)).copy(alpha = 0.6f))
        for (i in 0 until 4) drawCircle(pinta(C.NEGRA), 1f, lerpO(cuatro[i], lerpO(cuatro[0], cuatro[2], 0.5f), 0.1f))
        drawLine(pinta(C.OXIDO).copy(alpha = 0.5f), lerpO(cuatro[3], cuatro[2], 0.3f), q(0.95f, 0.14f), 1.2f)
    }

    /** La sombra del alero en la pared y en la puerta: con el sol de frente baja mucho; su filo, quebrado por las ondas. */
    fun DrawScope.sombraDelAlero(v: VistaColonos) {
        val s = v.sol.mundo; val h = s.x * NORMAL.x + s.z * NORMAL.z
        if (v.sol.luna || h <= 0.05f || v.r.fuerza <= 0.05f) return
        val fuerza = v.r.fuerza * (1f - v.sombraEn(q(1f, 1.5f)))
        if (fuerza < 0.05f) return
        val baja = (VUELO * s.y / h).coerceIn(0.05f, 1.9f); val corre = VUELO * (s.x * A_LO_LARGO.x + s.z * A_LO_LARGO.z) / h
        val fin = (ESQUINA + 0.1f - corre).coerceAtMost(ESQUINA)
        fun sombra(mas: Float): androidx.compose.ui.graphics.Path {
            val filo = ArrayList<Offset>()
            var t = fin; var i = 0
            while (t > -1.8f) { filo += q(t, (ALERO - baja - mas + if (i % 2 == 0) 0.025f else -0.02f).coerceAtLeast(0f)); t -= ONDA / 2f; i++ }
            filo += q(-1.8f, (ALERO - baja - mas).coerceAtLeast(0f))
            return poligono(listOf(q(-1.8f, ALERO), q(ESQUINA, ALERO)) + filo)
        }
        drawPath(sombra(0.05f), v.r.color, alpha = 0.3f * fuerza, blendMode = BlendMode.Multiply)
        drawPath(sombra(0f), v.r.color, alpha = 0.6f * fuerza, blendMode = BlendMode.Multiply)
    }

    // ---------------------------------------------------------------- La puerta

    /** Cuánto se abre la hoja hacia dentro, en grados. */
    private fun abre(estado: Puerta): Float = when (estado) {
        Puerta.ENTORNADA -> 10f
        Puerta.DESPEJADA -> 38f
        Puerta.CERRADA, Puerta.TRANCADA -> 0f
    }

    /** Un punto de la hoja abierta [grados]: [f] de la bisagra (0) al canto (1), a [y] de alto. */
    private fun enLaHoja(grados: Float, f: Float, y: Float): Offset {
        val a = Math.toRadians(grados.toDouble()); val l = (PUERTA1 - PUERTA0) * f
        return q(PUERTA0 + l * cos(a).toFloat(), y, -l * sin(a).toFloat())
    }

    /** La cara de fuera de la hoja abierta [grados]. */
    private fun caraDeLaHoja(grados: Float): V3 {
        val a = Math.toRadians(grados.toDouble()); return NORMAL * cos(a).toFloat() + A_LO_LARGO * sin(a).toFloat()
    }

    /** La puerta según [HorasColonos.puerta]: lo de dentro por la rendija, la hoja, el marco, la tranca del auxilio y el trapo del luto. */
    fun DrawScope.puerta(v: VistaColonos) {
        val estado = HorasColonos.puerta(v.m)
        val grados = abre(estado)
        val dentro = HorasColonos.luzDeDentro(v.m) * v.noche
        if (grados > 0f) adentro(v, listOf(enLaHoja(grados, 1f, DINTEL), q(PUERTA1, DINTEL), q(PUERTA1, UMBRAL), enLaHoja(grados, 1f, UMBRAL)), dentro)
        hoja(v, grados, dentro)
        val pinta = v.pintaCerca(NORMAL, q(0.45f, 1f))
        marco(pinta)
        if (estado == Puerta.TRANCADA) {
            drawLine(pinta(lerp(C.TABLA, C.PINO, 0.4f)), q(PUERTA0 - 0.12f, 1.1f, 0.06f), q(PUERTA1 + 0.14f, 1.0f, 0.06f), 5f, StrokeCap.Round)
            for (t in listOf(PUERTA0 - 0.07f, PUERTA1 + 0.09f)) drawRect(pinta(C.LAMINA_OSC), q(t, 1.15f, 0.04f) + Offset(-1.5f, 0f), Size(3f, 6f))
        }
        if (Senal.TRAPO_NEGRO in v.senales) {
            val a = q(PUERTA1 + 0.04f, 1.95f, 0.03f)
            drawPath(poligono(a, a + Offset(5f, 1f), a + Offset(4f, 26f), a + Offset(1f, 30f), a + Offset(-1f, 22f)), pinta(Color(0xFF1C1A1C)))
        }
    }

    /**
     * Lo que se ve por la abertura [abierto] (canto de arriba, marco de arriba, marco de abajo, canto de abajo): la penumbra
     * cálida, la repisa con sus frascos, la olla colgada, la orilla de la mesa y el farol de la cocina, encendido de noche.
     */
    private fun DrawScope.adentro(v: VistaColonos, abierto: List<Offset>, dentro: Float) {
        val (a, b, c, d) = abierto
        val forma = poligono(abierto)
        val dia = 1f - v.noche
        val hondo = lerp(Color(0xFF221A14), C.TABLA_OSC, 0.2f + 0.15f * dia)
        val calor = lerp(hondo, C.LUMBRE, 0.7f * dentro)
        drawPath(forma, Brush.verticalGradient(listOf(lerp(hondo, Color.Black, 0.3f), lerp(hondo, calor, 0.8f), lerp(calor, C.TABLA, 0.2f * dia)), minOf(a.y, b.y), maxOf(c.y, d.y)))
        fun en(f: Float, y: Float): Offset { val k = (DINTEL - y) / (DINTEL - UMBRAL); return lerpO(lerpO(a, d, k), lerpO(b, c, k), f) }
        val cosa = lerp(lerp(hondo, C.TABLA, 0.3f + 0.25f * dia), C.LUMBRE, 0.45f * dentro)
        val brillo = lerp(lerp(hondo, C.CAL, 0.35f + 0.2f * dia), C.BOMBILLA, 0.6f * dentro)
        clipPath(forma) {
            // La repisa y sus frascos.
            drawLine(cosa, en(-0.6f, 1.44f), en(1.6f, 1.4f), 1.8f)
            for (f in listOf(0.12f, 0.5f, 0.86f)) {
                val pie = en(f, 1.43f); val alto = (en(f, 1.43f) - en(f, 1.6f)).getDistance()
                drawRoundRect(lerp(cosa, hondo, 0.35f), pie + Offset(-alto * 0.22f, -alto), Size(alto * 0.44f, alto), androidx.compose.ui.geometry.CornerRadius(alto * 0.12f, alto * 0.12f))
                drawLine(brillo, pie + Offset(-alto * 0.1f, -alto * 0.85f), pie + Offset(-alto * 0.1f, -alto * 0.25f), 0.7f)
            }
            // La olla colgada de un clavo.
            val olla = en(0.45f, 1.08f); val r = (en(0.45f, 1.08f) - en(0.45f, 1.2f)).getDistance()
            drawLine(hondo, en(0.45f, 1.3f), olla + Offset(0f, -r), 0.6f)
            drawOval(lerp(cosa, hondo, 0.2f), olla + Offset(-r, -r * 0.8f), Size(r * 2f, r * 1.6f))
            drawLine(brillo.copy(alpha = 0.7f), olla + Offset(-r * 0.5f, -r * 0.5f), olla + Offset(-r * 0.6f, r * 0.3f), 0.8f)
            // La orilla de la mesa y, encima, el farol de la cocina.
            drawLine(cosa, en(-0.6f, 0.8f), en(1.6f, 0.76f), 2.2f)
            drawPath(poligono(en(-0.6f, 0.79f), en(1.6f, 0.75f), en(1.6f, 0.62f), en(-0.6f, 0.66f)), lerp(hondo, Color.Black, 0.25f))
            val farol = en(0.62f, 0.88f)
            if (dentro > 0.02f) {
                resplandor(farol, 16f, 0.9f * dentro, C.LUMBRE)
                drawCircle(C.BOMBILLA, 1.8f, farol)
            } else drawCircle(lerp(cosa, C.CAL, 0.2f), 1.4f, farol)
            // De día, la luz de fuera que entra por el suelo.
            if (dia > 0.2f) drawPath(poligono(en(0f, 0.36f), en(1f, 0.32f), c, d), lerp(v.l.bajo, C.TIERRA, 0.5f).copy(alpha = 0.3f * dia))
        }
    }

    /** La hoja de tablas, colgada del marco de la izquierda: cinco tablas de su tono, los dos travesaños y la Z, los clavos y el jalador. */
    private fun DrawScope.hoja(v: VistaColonos, grados: Float, dentro: Float) {
        val pinta = v.pintaCerca(caraDeLaHoja(grados), q(0.45f, 1f))
        val az = SitioColonos.fijo("hoja de la puerta")
        fun p(f: Float, y: Float) = enLaHoja(grados, f, y)
        val y0 = UMBRAL + 0.02f; val y1 = DINTEL - 0.02f
        val madera = lerp(C.TABLA, C.TABLA_OSC, 0.15f)
        val junta = if (dentro > 0.05f) lerp(pinta(C.NEGRA), C.LUMBRE, 0.75f * dentro) else pinta(lerp(C.NEGRA, C.TABLA_OSC, 0.3f))
        for (i in 0 until 5) {
            val f0 = i / 5f; val f1 = (i + 1) / 5f
            val tono = lerp(madera, if (i % 2 == 0) C.PINO else C.TABLA_OSC, az.entre(0.05f, 0.25f))
            drawPath(poligono(p(f0, y1 - az.entre(0f, 0.04f)), p(f1, y1 - az.entre(0f, 0.04f)), p(f1, y0), p(f0, y0)), pinta(tono))
            repeat(2) {
                val f = az.entre(f0 + 0.04f, f1 - 0.04f)
                drawLine(pinta(lerp(tono, C.TABLA_OSC, 0.45f)).copy(alpha = 0.45f), p(f, y1 - az.entre(0f, 0.5f)), p(f + az.entre(-0.015f, 0.015f), y0 + az.entre(0f, 0.6f)), 0.5f)
            }
            if (i > 0) drawLine(junta, p(f0, y1), p(f0, y0), 0.9f)
        }
        // Los dos travesaños y la riostra en Z, de tabla más clara, con su canto de luz y su sombrita.
        val trav = lerp(C.TABLA, C.PINO, 0.25f)
        drawPath(poligono(p(0.05f, 0.62f), p(0.17f, 0.6f), p(0.96f, 1.6f), p(0.84f, 1.62f)), pinta(lerp(trav, C.TABLA_OSC, 0.1f)))
        for (y in listOf(0.52f, 1.68f)) {
            drawPath(poligono(p(0.02f, y + 0.07f), p(0.98f, y + 0.07f), p(0.98f, y - 0.07f), p(0.02f, y - 0.07f)), pinta(trav))
            drawLine(pinta(lerp(trav, Color.White, 0.3f)), p(0.02f, y + 0.07f), p(0.98f, y + 0.07f), 0.7f)
            drawLine(pinta(C.NEGRA).copy(alpha = 0.45f), p(0.02f, y - 0.075f), p(0.98f, y - 0.075f), 0.9f)
            for (f in listOf(0.1f, 0.3f, 0.5f, 0.7f, 0.9f)) drawCircle(pinta(C.LAMINA_OSC), 0.8f, p(f, y))
        }
        // El jalador: una gaza de alambre junto al canto, con el óxido que corre debajo.
        val jal = p(0.9f, 1.08f)
        drawOval(pinta(C.LAMINA_OSC), jal + Offset(-2.2f, -3f), Size(4.4f, 6f), style = Stroke(0.9f))
        drawLine(pinta(C.OXIDO).copy(alpha = 0.4f), jal + Offset(0f, 3f), jal + Offset(0.3f, 12f), 1f)
        // Abajo, la madera gastada y el barro salpicado.
        drawPath(poligono(p(0f, y0 + 0.24f), p(1f, y0 + 0.24f), p(1f, y0), p(0f, y0)), pinta(lerp(C.TIERRA, C.NEGRA, 0.3f)).copy(alpha = 0.35f))
        // El canto de la hoja abierta: su grueso, que coge la luz.
        if (grados > 0f) drawLine(pinta(lerp(C.PINO, Color.White, 0.15f)), p(1f, y1), p(1f, y0), 1.6f)
    }

    /** El marco: dos jambas y el dintel de tabla, con su canto y sus clavos; el umbral gastado. */
    private fun DrawScope.marco(pinta: (Color) -> Color) {
        val madera = lerp(C.TABLA, C.PINO, 0.2f)
        val tablas = listOf(
            listOf(q(PUERTA0 - 0.08f, DINTEL + 0.08f), q(PUERTA0, DINTEL + 0.08f), q(PUERTA0, UMBRAL - 0.04f), q(PUERTA0 - 0.08f, UMBRAL - 0.04f)),
            listOf(q(PUERTA1, DINTEL + 0.08f), q(PUERTA1 + 0.08f, DINTEL + 0.08f), q(PUERTA1 + 0.08f, UMBRAL - 0.04f), q(PUERTA1, UMBRAL - 0.04f)),
            listOf(q(PUERTA0 - 0.1f, DINTEL + 0.1f), q(PUERTA1 + 0.11f, DINTEL + 0.1f), q(PUERTA1 + 0.11f, DINTEL), q(PUERTA0 - 0.1f, DINTEL)),
        )
        for ((i, tb) in tablas.withIndex()) {
            drawPath(poligono(tb), pinta(lerp(madera, C.TABLA_OSC, 0.12f * i)))
            drawLine(pinta(lerp(madera, Color.White, 0.25f)), tb[0], tb[3], 0.7f)
            drawLine(pinta(lerp(madera, C.NEGRA, 0.4f)).copy(alpha = 0.6f), tb[1], tb[2], 0.7f)
        }
        for (y in listOf(0.5f, 1.2f, 1.9f)) for (t in listOf(PUERTA0 - 0.04f, PUERTA1 + 0.04f)) drawCircle(pinta(C.LAMINA_OSC), 0.8f, q(t, y))
    }

    /**
     * De noche, con el farol de la cocina encendido y la puerta abierta, la raya de luz que sale por la rendija: un poco en la
     * punta del escalón y luego larga en la tierra, hacia la derecha, apagándose. Con la puerta despejada del encierro, ancha.
     */
    fun DrawScope.rayaDeLuz(v: VistaColonos) {
        val dentro = HorasColonos.luzDeDentro(v.m) * v.noche
        if (dentro < 0.05f) return
        val ancha = abre(HorasColonos.puerta(v.m)) > 20f
        val w0 = if (ancha) 0.35f else 0.06f; val w1 = if (ancha) 0.9f else 0.2f
        fun suelo(t: Float, o: Float): Offset { val w = CasaColonos.mundo(t, o); return SitioColonos.s(w.x, w.y) }
        val cerca = suelo(0.88f, 0.55f); val lejos = suelo(2.05f, 3.0f)
        val raya = poligono(suelo(0.86f - w0, 0.5f), suelo(0.86f + w0, 0.55f), suelo(2.05f + w1, 3.0f), suelo(2.05f - w1, 3.0f))
        drawPath(raya, Brush.linearGradient(listOf(C.LUMBRE.copy(alpha = 0.4f * dentro), C.LUMBRE.copy(alpha = 0f)), cerca, lejos))
        if (!v.encierro) drawPath(poligono(q(PUERTA1 - 0.02f, UMBRAL, 0.02f), q(0.9f, UMBRAL, 0.02f), q(0.9f, UMBRAL, 0.48f), q(0.8f - w0, UMBRAL, 0.48f)), C.LUMBRE.copy(alpha = 0.35f * dentro))
    }
}
