package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.FACHADA
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.FONDO_Z
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.H
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.N_ARRIBA
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.N_FRENTE
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.N_TALLER
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.p
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Luces
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.astros
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.cielo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.nube
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.nubes
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.Estacion
import io.github.ruddy2003.vestigium.vidas.Semilla
import kotlin.math.sin

/**
 * Lo de lejos y lo alto: el cielo de París con **cúmulos con volumen** (las nubes de la biblioteca, sin cambiarlas), el
 * **fondo de la calle en tres capas** que se aclaran y se enfrían (las casas de piedra crema que la cierran; detrás,
 * mansardas y tejados de cinc; detrás, chimeneas y bruma, en las cuestas del oeste **[Diseño propio]**), las casas de la
 * acera del taller que fugan hacia el fondo, y los dos árboles de la acera de enfrente.
 */
internal object FondoNouveau {
    private val C = ColorNouveau
    /** Las fachadas del fondo a contraluz: siluetas violeta. */
    private val VIOLETA = Color(0xFF8C7FA6)

    // ---------------------------------------------------------------- El cielo

    /** La zona de los astros, que nada tapa: ni las nubes. */
    private val ASTROS = Rect(266f, 40f, 336f, 114f)

    fun DrawScope.cielo(v: MiradaNouveau) {
        val l = v.l; val semilla = v.m.semilla("cielo")
        cielo(l, H, semilla)
        astros(l, H, semilla)
        when (v.clima) {
            Clima.DESPEJADO -> cumulos(l, Azar(Semilla.de(semilla, "cumulos")), 0f, v.noche, false)
            Clima.NUBES -> cumulos(l, Azar(Semilla.de(semilla, "cumulos")), 0.35f, v.noche, true)
            Clima.VIENTO, Clima.LLUVIA, Clima.TORMENTA, Clima.NIEVE, Clima.SIN_CLIMA, Clima.POLVO -> nubes(l, H, v.clima, semilla)
            Clima.NIEBLA -> drawRect(Brush.verticalGradient(0f to l.bruma.nv(0.25f), 1f to l.bruma.nv(0.85f), startY = 0f, endY = H), Offset.Zero, Size(ANCHO, H))
        }
    }

    /**
     * Los cúmulos de París: una fila de chicos sobre los tejados, unos medianos a media altura y uno o dos grandes arriba,
     * cada día otros y nunca en la zona de los astros. Con [muchos] (nublado), más y más cargados. De noche, menos.
     */
    private fun DrawScope.cumulos(l: Luces, az: Azar, carga: Float, noche: Float, muchos: Boolean) {
        val pocos = noche > 0.5f
        fun una(x: Float, y: Float, w: Float, c: Float, lejos: Float) {
            if (!Rect(x, y - w * 0.45f, x + w, y).overlaps(ASTROS)) nube(l, x, y, w, az, c, lejos)
        }
        repeat(if (pocos) 3 else if (muchos) 9 else 6 + az.entero(3)) { una(az.entre(60f, ANCHO), H * az.entre(0.62f, 0.72f), az.entre(13f, 24f), carga, 0.85f) }
        repeat(if (pocos) 1 else if (muchos) 4 else 2 + az.entero(2)) { una(az.entre(80f, ANCHO - 30f), H * az.entre(0.36f, 0.5f), az.entre(28f, 46f), carga, 0.5f) }
        repeat(if (pocos) 0 else if (muchos) 3 else 1 + az.entero(2)) { una(az.entre(90f, ANCHO - 100f), H * az.entre(0.14f, 0.3f), az.entre(60f, 92f), carga * 1.2f, 0.2f) }
    }

    // ---------------------------------------------------------------- El fondo de la calle

    /** La línea de arriba de la capa de las chimeneas (la más lejana), en la columna [x]. */
    private fun cima3(x: Float): Float = 71f + 4f * sin(x * 0.05f) + 3f * sin(x * 0.13f + 1f) + ((x - 205f) * 0.5f).coerceAtLeast(0f)
    /** La de los tejados de cinc. */
    private fun cima2(x: Float): Float = 84f + 3f * sin(x * 0.07f + 2f) + ((x - 215f) * 0.42f).coerceAtLeast(0f)

    /**
     * El fondo de la calle, de lejos a cerca: las chimeneas y la bruma, los tejados de cinc, la bruma entre capas y las casas
     * que cierran la calle, con su luz de la hora; de noche, el resplandor de los bulevares detrás de los tejados.
     */
    fun DrawScope.lejos(v: MiradaNouveau) {
        val l = v.l
        resplandor(v)
        // Las dos capas de tejados se cortan antes de la zona de los astros (detrás de la valla no se ven).
        clipRect(right = ASTROS.left) {
            // La capa de las chimeneas: pálida, fría, casi sin forma.
            tejados(v, Azar(Semilla.de("nouveau", "chimeneas")), { cima3(it) }, 6f, 11f, 0.86f, lerp(C.CINC, C.CREMA, 0.3f), 0.4f)
            bruma(v, 88f, 126f, 0.45f)
            // La capa de los tejados de cinc, con sus mansardas y su brillo.
            tejados(v, Azar(Semilla.de("nouveau", "tejados")), { cima2(it) }, 9f, 17f, 0.64f, C.CINC, 1f)
        }
        bruma(v, 100f, 132f, 0.36f)
        casasDelFondo(v)
        // A contraluz, el aire dorado sobre el final de la calle, alrededor del sol.
        if (v.contraluz > 0.05f) {
            val x = (v.l.solX * ANCHO).coerceIn(120f, 260f); val oro = lerp(v.l.solColor, Color(0xFFFFD890), 0.5f)
            mancha(Offset(x, H - 18f), 150f, 46f, oro, 0.42f * v.contraluz * (1f - v.l.nublado))
            mancha(Offset(x, H - 4f), 90f, 14f, lerp(oro, Color.White, 0.3f), 0.4f * v.contraluz * (1f - v.l.nublado))
        }
        // Al pie de todo, la calima de la calle.
        drawRect(Brush.verticalGradient(0f to Color.Transparent, 1f to l.bruma.nv(0.35f * (1f - 0.5f * v.noche)), startY = 118f, endY = H + 6f), Offset(100f, 118f), Size(180f, H - 112f))
    }

    /** Un velo de bruma entre dos capas, de [y0] a [y1]. */
    private fun DrawScope.bruma(v: MiradaNouveau, y0: Float, y1: Float, cuanta: Float) {
        val k = cuanta * (1f + 0.6f * v.niebla)
        drawRect(Brush.verticalGradient(0f to Color.Transparent, 1f to v.l.bruma.nv(k.coerceAtMost(1f)), startY = y0, endY = y1), Offset(96f, y0), Size(190f, y1 - y0))
    }

    /**
     * Una capa de tejados: casas de [w0] a [w1] de ancho, cada una con su mansarda (cinc arriba, la cara de pizarra) y sus
     * chimeneas, con la cima en [cima]; [lejos] para la bruma; [brillo], cuánto le brilla el cinc a mediodía.
     */
    private fun DrawScope.tejados(v: MiradaNouveau, az: Azar, cima: (Float) -> Float, w0: Float, w1: Float, lejos: Float, propio: Color, brillo: Float) {
        val techo = v.cara(propio, V3(0.15f, 0.75f, -0.64f), lejos)
        val cara = v.cara(lerp(propio, C.PIZARRA, 0.35f), N_FRENTE, lejos)
        val muro = lerp(v.cara(lerp(C.PIEDRA, propio, 0.3f), N_FRENTE, lejos), VIOLETA, 0.3f * v.contraluz * (1.2f - lejos))
        val chimenea = v.cara(lerp(C.PIEDRA, C.PIZARRA, 0.3f), N_FRENTE, lejos)
        val luz = lerp(techo, v.l.tono(Color(0xFFF4F2EA), lejos), (0.35f * brillo * v.dia * (1f - v.l.nublado)).coerceIn(0f, 1f))
        var x = 96f
        while (x < 282f) {
            val w = az.entre(w0, w1); val top = cima(x + w / 2f) + az.entre(-3.5f, 3.5f); val m = az.entre(3f, 6f) * (w / w1 + 0.4f)
            val forma = poligono(listOf(Offset(x, 150f), Offset(x, top + m), Offset(x + m * 0.5f, top), Offset(x + w - m * 0.5f, top), Offset(x + w, top + m), Offset(x + w, 150f)))
            drawPath(forma, muro)
            drawPath(poligono(Offset(x, top + m), Offset(x + m * 0.5f, top), Offset(x + w - m * 0.5f, top), Offset(x + w, top + m)), cara)
            drawRect(luz, Offset(x + m * 0.5f, top), Size(w - m, 0.9f))
            // Las chimeneas, de ritmo desigual: una o dos por casa, en los muros medianeros.
            repeat(az.entero(3)) {
                val cx = x + az.entre(0.1f, 0.9f) * w; val ch = az.entre(2.5f, 6f) * (1.2f - 0.4f * lejos); val cw = az.entre(1.4f, 2.6f)
                drawRect(chimenea, Offset(cx, top - ch), Size(cw, ch + 1f))
                drawRect(techo, Offset(cx - 0.3f, top - ch - 0.6f), Size(cw + 0.6f, 0.8f))
            }
            if (v.contraluz > 0.05f) drawRect(v.dorado(luz).nv(0.7f * v.contraluz), Offset(x + m * 0.5f, top - 0.4f), Size(w - m, 0.9f))
            if (v.noche > 0.4f && az.real() < 0.35f) drawRect(C.LAMPARA.nv(0.55f * v.noche * (1f - 0.6f * lejos)), Offset(x + w * az.entre(0.2f, 0.7f), top + m + az.entre(2f, 9f)), Size(1.2f, 1.6f))
            x += w * az.entre(0.82f, 1f)
        }
    }

    /**
     * Las casas que cierran la calle, a [FONDO_Z] m: seis, de piedra crema, cada una con su alto, su color y su mansarda,
     * de frente a quien mira. A mediodía, crema al sol; a contraluz, siluetas violeta con el canto encendido.
     */
    private val FONDO = listOf(
        Casa(-1.9f, 7.5f, 15.5f, 4.0f, 0f), Casa(7.5f, 17f, 14f, 3.4f, 0.4f), Casa(17f, 26f, 16.5f, 4.4f, 0.15f),
        Casa(26f, 36f, 13f, 3.2f, 0.65f), Casa(36f, 46f, 11.5f, 3.4f, 0.3f), Casa(46f, 58f, 9f, 3f, 0.8f),
    )
    private class Casa(val x0: Float, val x1: Float, val cornisa: Float, val techo: Float, val matiz: Float)

    private fun DrawScope.casasDelFondo(v: MiradaNouveau) {
        val z = FONDO_Z
        for (c in FONDO) {
            val lejos = CamaraNouveau.lejos((c.x0 + c.x1) / 2f, z)
            val propio = lerp(lerp(C.CREMA, C.PIEDRA, c.matiz), lerp(C.MALVA, C.ORO, c.matiz), 0.1f)
            val muro = lerp(v.cara(propio, N_FRENTE, lejos), VIOLETA, 0.4f * v.contraluz)
            val bajo = lerp(v.cara(lerp(propio, C.INTERIOR, 0.45f), N_FRENTE, lejos), VIOLETA, 0.4f * v.contraluz)
            val techo = v.cara(C.CINC, V3(0.15f, 0.7f, -0.7f), lejos)
            val pizarra = v.cara(C.PIZARRA, V3(0.2f, 0.45f, -0.87f), lejos)
            drawPath(CamaraNouveau.trazo(V3(c.x0, 0f, z), V3(c.x1, 0f, z), V3(c.x1, c.cornisa, z), V3(c.x0, c.cornisa, z)), muro)
            drawPath(CamaraNouveau.trazo(V3(c.x0, 0f, z), V3(c.x1, 0f, z), V3(c.x1, 3.8f, z), V3(c.x0, 3.8f, z)), bajo)
            // La mansarda: la cara de pizarra, inclinada, y el cinc de arriba.
            val r = c.techo
            drawPath(CamaraNouveau.trazo(V3(c.x0, c.cornisa, z), V3(c.x1, c.cornisa, z), V3(c.x1 - 0.4f, c.cornisa + r * 0.8f, z + 1.2f), V3(c.x0 + 0.4f, c.cornisa + r * 0.8f, z + 1.2f)), pizarra)
            drawPath(CamaraNouveau.trazo(V3(c.x0 + 0.4f, c.cornisa + r * 0.8f, z + 1.2f), V3(c.x1 - 0.4f, c.cornisa + r * 0.8f, z + 1.2f), V3(c.x1 - 0.6f, c.cornisa + r, z + 3f), V3(c.x0 + 0.6f, c.cornisa + r, z + 3f)), techo)
            // La cornisa, un filo claro; y las filas de ventanas, apenas, para que se lea «casa» y no «pared».
            val a = p(c.x0, c.cornisa, z); val b = p(c.x1, c.cornisa, z)
            drawLine(lerp(muro, v.l.tono(Color.White, lejos), 0.25f), a, b, 1f)
            val pisos = ((c.cornisa - 4.5f) / 3f).toInt()
            for (i in 0 until pisos) {
                val y = 5.6f + i * 3f
                var x = c.x0 + 1.1f
                while (x < c.x1 - 1f) {
                    drawPath(CamaraNouveau.trazo(V3(x, y, z), V3(x + 0.9f, y, z), V3(x + 0.9f, y + 1.7f, z), V3(x, y + 1.7f, z)), lerp(muro, C.PIZARRA, 0.22f).nv(0.8f))
                    x += 2.1f
                }
            }
            // La chimenea del muro medianero.
            val q = p(c.x1, c.cornisa + r * 0.85f, z + 2f); val k = CamaraNouveau.k(c.x1, z)
            drawRect(lerp(muro, C.PIZARRA, 0.25f), Offset(q.x - 0.7f * k, q.y - 1.6f * k), Size(1.1f * k, 1.7f * k))
            if (v.contraluz > 0.05f) drawLine(v.dorado(lerp(muro, Color.White, 0.3f)).nv(0.8f * v.contraluz), p(c.x0 + 0.6f, c.cornisa + r, z + 3f), p(c.x1 - 0.6f, c.cornisa + r, z + 3f), 1f)
            if (v.noche > 0.4f) {
                val az = Azar(Semilla.de(v.m.semilla("ventanas"), c.x0))
                repeat(2) { if (az.real() < 0.6f) { val wx = az.entre(c.x0 + 1f, c.x1 - 2f); val wy = 5.6f + 3f * az.entero(pisos.coerceAtLeast(1)); drawPath(CamaraNouveau.trazo(V3(wx, wy, z), V3(wx + 0.9f, wy, z), V3(wx + 0.9f, wy + 1.7f, z), V3(wx, wy + 1.7f, z)), C.LAMPARA.nv(0.8f * v.noche)) } }
            }
        }
    }

    /** De noche, el resplandor amarillo de los bulevares detrás de los tejados del oeste, tenue. */
    private fun DrawScope.resplandor(v: MiradaNouveau) {
        val k = ((v.noche - 0.5f) / 0.3f).coerceIn(0f, 1f) * (1f - 0.5f * v.niebla)
        if (k <= 0.02f) return
        mancha(Offset(170f, 92f), 120f, 34f, Color(0xFFE8B868), 0.28f * k)
    }

    // ---------------------------------------------------------------- La acera del taller, calle abajo

    /**
     * Las casas de la acera del taller más allá de él: fugan hacia el fondo, cada una con su alto y su mansarda; en el bajo
     * de la primera, un comercio con su toldo; más abajo, el café (de noche, su verde en el empedrado).
     */
    private val ACERA = listOf(Casa(24f, 34f, 16f, 3.6f, 0.2f), Casa(34f, 45f, 14.5f, 3.2f, 0.55f), Casa(45f, 58f, 17f, 3.8f, 0.1f), Casa(58f, 72f, 15f, 3.4f, 0.7f), Casa(72f, 90f, 15.5f, 3.6f, 0.35f))

    fun DrawScope.acera(v: MiradaNouveau) {
        val x = FACHADA
        for (c in ACERA) {
            // Aquí x0 y x1 son la z de cada casa.
            val lejos = CamaraNouveau.lejos(x, (c.x0 + c.x1) / 2f)
            val propio = lerp(C.PIEDRA, C.CREMA, 0.4f - 0.3f * c.matiz)
            val muro = v.cara(propio, N_TALLER, lejos)
            drawPath(CamaraNouveau.trazo(V3(x, 0f, c.x0), V3(x, 0f, c.x1), V3(x, c.cornisa, c.x1), V3(x, c.cornisa, c.x0)), muro)
            drawPath(CamaraNouveau.trazo(V3(x, 0f, c.x0), V3(x, 0f, c.x1), V3(x, 4f, c.x1), V3(x, 4f, c.x0)), v.cara(lerp(propio, C.INTERIOR, 0.5f), N_TALLER, lejos))
            drawPath(CamaraNouveau.trazo(V3(x, c.cornisa, c.x0), V3(x, c.cornisa, c.x1), V3(x - 1.5f, c.cornisa + c.techo, c.x1), V3(x - 1.5f, c.cornisa + c.techo, c.x0)), v.cara(C.PIZARRA, V3(0.6f, 0.75f, 0.2f), lejos))
        }
        // El toldo del comercio: una mancha de salvia con su sombra.
        val toldo = CamaraNouveau.trazo(V3(x, 3.4f, 25.5f), V3(x, 3.4f, 32f), V3(x + 1.7f, 2.6f, 32f), V3(x + 1.7f, 2.6f, 25.5f))
        drawPath(toldo, v.cara(lerp(C.SALVIA, C.CREMA, 0.25f), V3(0.4f, 0.9f, 0.1f), CamaraNouveau.lejos(0f, 28f)))
    }

    // ---------------------------------------------------------------- Los árboles de la acera de enfrente

    /** Los dos árboles, más allá del cruce: (x, z) de su pie. */
    val ARBOLES = listOf(Offset(8.25f, 17.4f), Offset(8.25f, 23.6f))

    /**
     * Los dos árboles de calle (plátanos jóvenes), según el arco `hojas`: desnudos en invierno (el tronco y las ramas), con
     * la copa en grumos en verano (salvia al sol, verde hondo en la sombra, algún hueco de cielo), dorados en otoño; a
     * contraluz, el canto de arriba encendido. Cada uno un volumen con su lado de luz.
     */
    fun DrawScope.arboles(v: MiradaNouveau) {
        val hojas = v.hojas
        val otono = v.m.ficha.estacion == Estacion.OTONO
        for ((i, a) in ARBOLES.withIndex().reversed()) {
            val k = CamaraNouveau.k(a.x, a.y); val lejos = CamaraNouveau.lejos(a.x, a.y)
            val pie = p(a.x, 0.14f, a.y); val cruz = p(a.x, 3.3f, a.y)
            val lado = if (v.r.lat > 0f) 1f else -1f
            val tronco = v.cara(C.TRONCO, N_FRENTE, lejos)
            drawLine(tronco, pie, cruz, 0.26f * k)
            drawLine(lerp(tronco, v.l.tono(C.CREMA, lejos), 0.35f).nv(0.7f), Offset(pie.x + lado * 0.07f * k, pie.y), Offset(cruz.x + lado * 0.06f * k, cruz.y), 0.08f * k)
            // El alcorque de hierro, al pie.
            drawOval(lerp(v.cara(C.HIERRO_OSC, N_ARRIBA, lejos), C.NOCHE, 0.2f), Offset(pie.x - 0.55f * k, pie.y - 0.1f * k), Size(1.1f * k, 0.22f * k))
            val centro = p(a.x, 5.5f, a.y); val rx = 1.8f * k; val ry = 1.95f * k
            // Las ramas: siempre; en invierno es lo único.
            val az = Azar(Semilla.de("nouveau", "ramas", i))
            repeat(8) {
                val ang = az.entre(-1.2f, 1.2f); val largo = az.entre(0.55f, 1f)
                val fin = Offset(cruz.x + sin(ang) * rx * largo, cruz.y - ry * 1.6f * largo * kotlin.math.cos(ang * 0.6f))
                drawLine(tronco.nv(0.9f), cruz, fin, 0.08f * k)
                drawLine(tronco.nv(0.7f), Offset((cruz.x + fin.x) / 2f, (cruz.y + fin.y) / 2f), Offset(fin.x + sin(ang + 0.6f) * 0.4f * k, fin.y - 0.5f * k), 0.04f * k)
            }
            if (hojas <= 0.05f) continue
            val color = if (otono) lerp(C.SALVIA, C.ORO, 0.6f) else C.SALVIA
            val luz = v.cara(color, V3(lado * 0.7f, 0.6f, -0.3f), lejos)
            val sombra = v.cara(lerp(color, C.SALVIA_OSC, 0.75f), V3(-lado * 0.7f, -0.2f, -0.3f), lejos)
            val medio = lerp(luz, sombra, 0.5f)
            val alfa = 0.45f + 0.55f * hojas
            val r = Azar(Semilla.de("nouveau", "copa", i))
            val ancho = rx * (0.7f + 0.3f * hojas); val altoC = ry * (0.7f + 0.3f * hojas)
            // A contraluz, primero el filo de oro: la copa un poco más arriba, que queda en su canto.
            if (v.contraluz > 0.05f) drawPath(copa(centro.x, centro.y - 0.06f * altoC, ancho * 1.02f, altoC * 1.02f, Azar(Semilla.de("nouveau", "copa", i))), v.dorado(luz).nv(0.85f * v.contraluz * alfa))
            // La masa en sombra, de borde roto; encima, la masa de luz hacia el sol y arriba; entre las dos, tres lóbulos de medio tono.
            drawPath(copa(centro.x, centro.y, ancho, altoC, r), sombra.nv(alfa))
            drawPath(copa(centro.x + lado * 0.16f * ancho, centro.y - 0.2f * altoC, ancho * 0.72f, altoC * 0.66f, r), lerp(luz, medio, 0.25f).nv(alfa))
            repeat(3) {
                val u = r.entre(-0.6f, 0.6f); val w = r.entre(-0.1f, 0.45f)
                drawPath(copa(centro.x + u * ancho, centro.y + w * altoC, ancho * 0.3f, altoC * 0.26f, r), medio.nv(alfa))
            }
            drawPath(copa(centro.x + lado * 0.3f * ancho, centro.y - 0.42f * altoC, ancho * 0.36f, altoC * 0.3f, r), luz.nv(alfa))
        }
    }

    /** Una copa de borde roto: un óvalo de [ancho] × [alto] (radios) con lóbulos, el de abajo más plano. */
    private fun copa(cx: Float, cy: Float, ancho: Float, alto: Float, r: Azar): Path {
        val f1 = r.entre(0f, 6.28f); val f2 = r.entre(0f, 6.28f); val lobulos = 5f + r.entero(3)
        return poligono(List(56) { j ->
            val a = j / 56f * 6.2832f
            val rr = 0.86f + 0.16f * kotlin.math.abs(sin(lobulos * a / 2f + f1)) + 0.07f * sin(3f * a + f2)
            val abajo = if (sin(a) > 0f) 1f - 0.22f * sin(a) else 1f
            Offset(cx + kotlin.math.cos(a) * ancho * rr, cy + sin(a) * alto * rr * abajo)
        })
    }
}
