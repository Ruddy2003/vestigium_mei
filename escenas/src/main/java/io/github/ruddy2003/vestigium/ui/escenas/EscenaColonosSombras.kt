package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ALTO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Las sombras arrojadas en el suelo del pueblo (`revision_3_colonos.md`, punto 2) [Diseño propio]: cada una con la forma
 * de lo que la echa, con **el borde blando que se abre con la distancia** y **una sola pasada donde se pisan**.
 *
 * El borde blando sale de pintar la misma sombra con cinco soles, el de la hora y cuatro corridos unos grados alrededor
 * (el disco del sol agrandado a propósito, como lo pintaría un pintor): el pie de lo que echa la sombra no se mueve y la
 * punta sí, así que la penumbra es fina junto a la cosa y ancha lejos de ella. Cada sol pinta un quinto, sumado; dentro de
 * cada sol, todas las formas van en un solo camino del mismo sentido, así que donde se pisan se pintan una sola vez.
 */
internal object SombrasColonos {
    /** Cuánto se corre cada sol de la penumbra, en grados (a los lados; arriba y abajo, algo menos). */
    private const val GRADOS = 3.2f

    /** El sol de la hora y los cuatro de la penumbra. */
    fun soles(sol: LuzColonos.Sol): List<LuzColonos.Sol> {
        val m = sol.mundo; val h = sqrt(m.x * m.x + m.z * m.z)
        val az = atan2(m.x, m.z); val el = atan2(m.y, h)
        val d = Math.toRadians(GRADOS.toDouble()).toFloat()
        return listOf(0f to 0f, d to 0f, -d to 0f, 0f to d * 0.6f, 0f to -d * 0.6f).map { (da, de) ->
            val a = az + da; val e = (el + de).coerceAtLeast(0.03f)
            LuzColonos.Sol(sol.dir, V3(sin(a) * cos(e), sin(e), cos(a) * cos(e)), sol.rayo, sol.luna)
        }
    }

    /** La sombra de una caja en el suelo, como puntos del lienzo: la envolvente de su pie y de sus esquinas de arriba empujadas. */
    fun puntosDeCaja(caja: Caja, sol: LuzColonos.Sol, margen: Float = 0.2f): List<Offset> {
        val c = sol.corre; val w = caja.ancho / 2f + margen; val f = caja.fondo / 2f + margen
        val puntos = ArrayList<Offset>()
        for ((x, z) in listOf(-w to -f, w to -f, w to f, -w to f)) {
            val (e, n) = caja.en(x, z); val alto = caja.techo(z) + caja.pie
            puntos += Offset(e, n); puntos += Offset(e + c.x * alto, n + c.y * alto)
        }
        val g = caja.base - caja.pie
        return envolvente(puntos).map { SitioColonos.p(it.x, g, it.y) }
    }

    /** La sombra de un palo de [alto] metros en (e, n), de [grueso] metros, como puntos del lienzo. */
    fun puntosDePalo(e: Float, n: Float, alto: Float, grueso: Float, sol: LuzColonos.Sol): List<Offset> {
        val c = sol.corre; val g = SitioColonos.suelo(e, n)
        val fin = Offset(e + c.x * alto, n + c.y * alto)
        val lado = Offset(-c.y, c.x).let { val d = it.getDistance().coerceAtLeast(0.01f); it / d * grueso }
        return listOf(Offset(e, n) + lado, fin + lado, fin - lado, Offset(e, n) - lado).map { SitioColonos.p(it.x, g, it.y) }
    }

    /** Varias formas en un solo camino, todas del mismo sentido: donde se pisan, el relleno las pinta una vez. */
    fun juntas(formas: List<List<Offset>>): Path = Path().apply {
        for (f in formas) if (f.size >= 3) {
            val q = if (area(f) < 0f) f.reversed() else f
            moveTo(q[0].x, q[0].y); for (i in 1 until q.size) lineTo(q[i].x, q[i].y); close()
        }
    }

    private fun area(q: List<Offset>): Float {
        var a = 0f; for (i in q.indices) { val p = q[i]; val r = q[(i + 1) % q.size]; a += p.x * r.y - r.x * p.y }
        return a / 2f
    }

    /** Lo largo de la sombra de un palo en cada pasada (una por sol): cada vez más corta. */
    private val LARGOS = listOf(1f, 0.74f, 0.54f, 0.38f, 0.26f)

    /**
     * Lo que echa sombra larga en el suelo del pueblo con el sol [sol], el de la pasada [i]: el muro (por la mañana), las
     * casas, el poste y la antena; y lo cercano de la puerta de Ruth ([EscalonColonos.formas]). Los palos van siempre con el sol de la hora y más cortos en cada pasada: cinco soles
     * corridos abrirían su sombra en cinco rayas sueltas (las «cuñas de vidrio»); así se oscurece al pie y se deshace
     * hacia la punta, como la de un palo delgado con el sol bajo.
     */
    private fun formas(v: VistaColonos, sol: LuzColonos.Sol, i: Int): List<List<Offset>> = buildList {
        if (v.manana != null) LuzColonos.sombraDelMuro(v.m, sol)?.let { addAll(it.formas) }
        for (caja in PuebloColonos.cajas(v)) add(puntosDeCaja(caja, sol))
        val largo = LARGOS[i.coerceIn(0, LARGOS.lastIndex)]
        add(puntosDePalo(SitioColonos.POSTE.x, SitioColonos.POSTE.z, SitioColonos.POSTE_ALTO * largo, 0.12f, v.sol))
        add(puntosDePalo(SitioColonos.ANTENA.x, SitioColonos.ANTENA.z, SitioColonos.ANTENA_ALTO * largo, 0.08f, v.sol))
        addAll(EscalonColonos.formas(v, sol, largo))
    }

    /**
     * Las sombras largas en el suelo del pueblo, en una sola capa: la del muro (larga por la mañana, hacia quien mira), las
     * de las casas, el poste y la antena, y las de lo cercano (el escalón, la leña, la silla, la cubeta, el costal, la
     * escoba). Con la luna, cortas y azules. Donde ya llegó la sombra de la tarde no se suman.
     */
    fun DrawScope.sombrasLargas(v: VistaColonos) {
        if (v.r.fuerza <= 0.03f || v.encierro) return
        // A mediodía, cortas y hondas (`revision_3_colonos.md`, punto 3).
        val c = lerp(lerp(v.r.color, Color(0xFF5C5AA6), 0.3f), Color(0xFF34305A), 0.45f * v.mediodia)
        val soles = soles(v.sol); val parte = 1f / soles.size
        val tarde = v.tarde.let { if (it.cuanta > 0.02f && it.sube > 0f) zona(it, Offset.Zero) else null }
        drawIntoCanvas { tela ->
            tela.saveLayer(Rect(0f, 0f, ANCHO, ALTO), Paint().apply { blendMode = BlendMode.Multiply; alpha = (0.62f * v.r.fuerza / 0.72f + 0.1f).coerceIn(0f, 0.85f) })
            clipPath(PuebloColonos.sueloDentro()) {
                val pinta = { soles.forEachIndexed { i, s -> drawPath(juntas(formas(v, s, i)), c.copy(alpha = parte), blendMode = BlendMode.Plus) } }
                if (tarde == null) pinta() else clipPath(tarde, ClipOp.Difference) { pinta() }
            }
            tela.restore()
        }
    }

    /**
     * La línea de la sombra de la tarde, corrida [o] (y más cuanto más cerca de quien mira, donde la sombra está más
     * lejos de lo que la echa): la zona que queda por debajo.
     */
    private fun zona(s: LuzColonos.Sombra, o: Offset): Path {
        val linea = (-16..396 step 6).map { x -> val y = s.y(x.toFloat()); val k = 0.5f + ((y - 170f) / 50f).coerceIn(0f, 1.6f); Offset(x + o.x * k, y + o.y * k) }
        return poligono(linea + listOf(Offset(396f, ALTO + 10f), Offset(-16f, ALTO + 10f)))
    }

    /**
     * La sombra de la tarde sobre todo lo pintado hasta ahora (el llano, el muro, las casas y la plaza): una capa que
     * multiplica, azul violeta y honda, con el borde blando (cinco pasadas corridas). Lo cercano (la milpa, la esquina, las
     * cosas de la puerta) la recibe con su pincel ([VistaColonos.pincelEn]). Lo que queda al sol, con el sol bajo, se dora.
     */
    fun DrawScope.sombraQueSube(v: VistaColonos) {
        val s = v.tarde; if (s.cuanta <= 0.02f || s.sube <= 0f) return
        val c = lerp(v.r.color, Color(0xFF5A58A6), 0.35f)
        val tierra = LuzColonos.tierra(v)
        val corridas = listOf(Offset.Zero, Offset(-5f, -3f), Offset(5f, -3f), Offset(-5f, 3f), Offset(5f, 3f))
        drawIntoCanvas { tela ->
            tela.saveLayer(Rect(0f, 0f, ANCHO, ALTO), Paint().apply { blendMode = BlendMode.Multiply; alpha = (0.85f * s.cuanta).coerceIn(0f, 1f) })
            clipPath(tierra) { for (o in corridas) drawPath(zona(s, o), c.copy(alpha = 1f / corridas.size), blendMode = BlendMode.Plus) }
            tela.restore()
        }
        // Lo que queda al sol se dora: la luz baja enciende lo pintado.
        val bajo = ((1.1f - v.l.solAltura) / 0.8f).coerceIn(0f, 1f)
        if (bajo > 0.05f) clipPath(tierra) { clipPath(zona(s, Offset.Zero), ClipOp.Difference) {
            drawRect(lerp(v.l.solColor, Color(0xFFFFB070), 0.5f).copy(alpha = 0.2f * bajo * s.cuanta), Offset(0f, 0f), Size(ANCHO, ALTO), blendMode = BlendMode.Plus)
        } }
    }
}
