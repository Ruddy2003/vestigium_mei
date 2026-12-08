package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.H
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.N_ARRIBA
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.N_DER
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.N_FRENTE
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.N_IZQ
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.SOLAR_Z
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.derecha
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.izquierda
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.p
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.trazo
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
import io.github.ruddy2003.vestigium.vidas.Semilla
import kotlin.math.cos
import kotlin.math.sin

/**
 * Lo de lejos y lo alto: el cielo de París con **cúmulos grandes** (las nubes de la biblioteca, sin cambiarlas), y **la calle
 * que se cierra como un cañón**: a la izquierda, las casas que siguen a la del taller (se asoman desde lejos, retranqueadas);
 * a la derecha, la cerca vieja del solar y **las casas de más allá del solar**, que suben hasta y ≈ 35; al final, la ranura
 * del oeste, cerrada por una casa de frente y, detrás, **dos capas de mansardas, tejados de cinc y chimeneas** que se
 * aclaran y se enfrían. Ahí se pone el sol.
 */
internal object FondoNouveau {
    private val C = ColorNouveau
    /** Las fachadas a contraluz: siluetas violeta. */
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
            Clima.NUBES -> cumulos(l, Azar(Semilla.de(semilla, "cumulos")), 0.3f, v.noche, true)
            Clima.VIENTO, Clima.LLUVIA, Clima.TORMENTA, Clima.NIEVE, Clima.SIN_CLIMA, Clima.POLVO -> nubes(l, H, v.clima, semilla)
            Clima.NIEBLA -> drawRect(Brush.verticalGradient(0f to l.bruma.nv(0.3f), 1f to l.bruma.nv(0.9f), startY = 0f, endY = H), Offset.Zero, Size(ANCHO, H))
        }
    }

    /**
     * Los cúmulos de París, pocos y grandes, fundidos con el aire: uno grande que crece sobre el solar y la boca de la
     * calle, otro cortado por el borde de arriba a la derecha, alguno mediano más bajo a la derecha de los astros y, en la
     * ranura del oeste, jirones tendidos (no tapan el sol que baja por ella). Nunca en la zona de los astros. Con [muchos]
     * (nublado), más y más cargados. De noche, menos.
     */
    private fun DrawScope.cumulos(l: Luces, az: Azar, carga: Float, noche: Float, muchos: Boolean) {
        val pocos = noche > 0.5f
        fun una(x: Float, y: Float, w: Float, c: Float, lejos: Float, alza: Float = 1f) {
            if (!Rect(x, y - w * 0.45f * alza, x + w, y).overlaps(ASTROS)) nube(l, x, y, w, az, c, lejos, alza)
        }
        val jiron = lerp(l.tono(Color.White), l.medio, 0.25f)
        // El grande: sobre el solar y la boca de la calle, con jirones al pie.
        if (!pocos || az.real() < 0.5f) {
            val x = az.entre(186f, 204f); val y = az.entre(34f, 39f); val w = az.entre(150f, 172f)
            una(x, y, w, carga * 1.1f, 0.3f, 1.15f)
            repeat(3) { mancha(Offset(x + w * az.entre(0.1f, 0.9f), y + az.entre(1f, 5f)), w * az.entre(0.18f, 0.3f), az.entre(2.5f, 4.5f), jiron, 0.45f) }
        }
        // El cortado por arriba, a la derecha.
        if (!pocos) una(az.entre(326f, 340f), az.entre(20f, 28f), az.entre(110f, 130f), carga * 1.2f, 0.3f)
        // Los medianos, a la derecha de los astros, sobre la valla.
        repeat(if (pocos) 0 else if (muchos) 3 else 1 + az.entero(2)) { una(az.entre(337f, 352f), az.entre(80f, 104f), az.entre(36f, 54f), carga, 0.5f) }
        // En la ranura del oeste: jirones largos y bajos, del color del aire.
        repeat(if (pocos) 2 else 4) { mancha(Offset(az.entre(130f, 205f), az.entre(62f, 104f)), az.entre(18f, 34f), az.entre(1.8f, 3.4f), jiron, 0.5f) }
        if (muchos) repeat(2) { una(az.entre(120f, 240f), az.entre(52f, 70f), az.entre(50f, 80f), carga * 1.1f, 0.4f) }
    }

    // ---------------------------------------------------------------- La calle que se cierra

    /** Una casa de una fila: de [z0] a [z1] a lo largo de la calle, su [cornisa], el alto de su [techo] y su [matiz]. */
    private class Casa(val z0: Float, val z1: Float, val cornisa: Float, val techo: Float, val matiz: Float)

    /** Las casas de la izquierda de la calle, las que siguen a la del taller: más bajas y viejas, retranqueadas. */
    private val IZQUIERDA = listOf(Casa(14f, 30f, 14f, 3.4f, 0.3f), Casa(30f, 44f, 12.5f, 3.2f, 0.7f), Casa(44f, 58f, 15f, 3.6f, 0.15f),
        Casa(58f, 74f, 13f, 3.2f, 0.55f), Casa(74f, 92f, 14.5f, 3.4f, 0.35f), Casa(92f, 112f, 13f, 3f, 0.8f))
    /** Las de la derecha, de más allá del solar. */
    private val DERECHA = listOf(Casa(SOLAR_Z, 48f, 14f, 2.5f, 0.2f), Casa(48f, 62f, 15f, 3.4f, 0.6f), Casa(62f, 80f, 16.5f, 3.6f, 0.1f),
        Casa(80f, 96f, 14.5f, 3.2f, 0.45f), Casa(96f, 112f, 15.5f, 3.4f, 0.7f))
    /** El final de la calle: la casa de frente que la cierra. */
    private const val FINAL_Z = 112f

    /** La línea de arriba de la capa de las chimeneas (la más lejana), en la columna [x]. */
    private fun cima3(x: Float): Float = 92f + 3f * sin(x * 0.11f) + 2f * sin(x * 0.27f + 1f)
    /** La de los tejados de cinc. */
    private fun cima2(x: Float): Float = 100f + 2.5f * sin(x * 0.15f + 2f)

    /**
     * El fondo de la calle, de lejos a cerca: el resplandor de la noche, las chimeneas y los tejados de cinc (por la
     * ranura), la casa que cierra la calle, las casas de la izquierda, las de la derecha (con las de más allá del solar, de
     * cara) y la cerca del solar; a contraluz, el aire dorado del final de la calle.
     */
    fun DrawScope.lejos(v: MiradaNouveau) {
        resplandor(v)
        with(FeriaNouveau) { alOeste(v) }
        tejados(v, Azar(Semilla.de("nouveau", "chimeneas")), { cima3(it) }, 5f, 9f, 0.92f, lerp(C.CINC, C.CREMA, 0.35f))
        bruma(v, 86f, 116f, 0.5f)
        tejados(v, Azar(Semilla.de("nouveau", "tejados")), { cima2(it) }, 6f, 11f, 0.8f, C.CINC)
        bruma(v, 96f, 122f, 0.4f)
        final(v)
        for (c in IZQUIERDA.reversed()) fila(v, c, izq = true)
        for (c in DERECHA.reversed()) fila(v, c, izq = false)
        masAllaDelSolar(v)
        with(FeriaNouveau) { enLasCasas(v) }
        if (v.contraluz > 0.05f) {
            val x = (v.l.solX * ANCHO).coerceIn(135f, 200f); val oro = lerp(v.l.solColor, Color(0xFFFFD890), 0.5f)
            val k = v.contraluz * (1f - v.l.nublado)
            mancha(Offset(x, H - 30f), 60f, 70f, oro, 0.35f * k)
            mancha(Offset(x + 6f, H - 4f), 40f, 14f, lerp(oro, Color.White, 0.3f), 0.45f * k)
        }
        // Al pie de todo, la calima de la calle: solo en el último tramo, alrededor del final.
        drawRect(Brush.verticalGradient(0f to Color.Transparent, 1f to v.l.bruma.nv(0.32f * (1f - 0.5f * v.noche)), startY = 112f, endY = H + 6f), Offset(160f, 112f), Size(56f, H - 106f))
    }

    /** Un velo de bruma entre dos capas, de [y0] a [y1], en la ranura. */
    private fun DrawScope.bruma(v: MiradaNouveau, y0: Float, y1: Float, cuanta: Float) {
        val k = cuanta * (1f + 0.6f * v.niebla)
        drawRect(Brush.verticalGradient(0f to Color.Transparent, 1f to v.l.bruma.nv(k.coerceAtMost(1f)), startY = y0, endY = y1), Offset(130f, y0), Size(80f, y1 - y0))
    }

    /** Una capa de tejados del oeste, vista por la ranura: mansardas de cinc con su cara de pizarra y chimeneas de ritmo desigual. */
    private fun DrawScope.tejados(v: MiradaNouveau, az: Azar, cima: (Float) -> Float, w0: Float, w1: Float, lejos: Float, propio: Color) {
        val techo = v.cara(propio, V3(0.15f, 0.75f, -0.64f), lejos)
        val cara = v.cara(lerp(propio, C.PIZARRA, 0.35f), N_FRENTE, lejos)
        val muro = lerp(v.cara(lerp(C.PIEDRA, propio, 0.3f), N_FRENTE, lejos), VIOLETA, 0.35f * v.contraluz)
        val chimenea = v.cara(lerp(C.PIEDRA, C.PIZARRA, 0.3f), N_FRENTE, lejos)
        val luz = lerp(techo, v.l.tono(Color(0xFFF4F2EA), lejos), (0.35f * v.dia * (1f - v.l.nublado)).coerceIn(0f, 1f))
        var x = 132f
        while (x < 205f) {
            val w = az.entre(w0, w1); val top = cima(x + w / 2f) + az.entre(-2f, 2f); val m = az.entre(1.5f, 3f)
            drawPath(poligono(listOf(Offset(x, 146f), Offset(x, top + m), Offset(x + m * 0.5f, top), Offset(x + w - m * 0.5f, top), Offset(x + w, top + m), Offset(x + w, 146f))), muro)
            drawPath(poligono(Offset(x, top + m), Offset(x + m * 0.5f, top), Offset(x + w - m * 0.5f, top), Offset(x + w, top + m)), cara)
            drawRect(luz, Offset(x + m * 0.5f, top), Size(w - m, 0.7f))
            repeat(az.entero(3)) {
                val cx = x + az.entre(0.1f, 0.9f) * w; val ch = az.entre(1.5f, 3.5f); val cw = az.entre(0.9f, 1.6f)
                drawRect(chimenea, Offset(cx, top - ch), Size(cw, ch + 1f))
            }
            if (v.contraluz > 0.05f) drawRect(v.dorado(luz).nv(0.7f * v.contraluz), Offset(x + m * 0.5f, top - 0.3f), Size(w - m, 0.7f))
            if (v.noche > 0.4f && az.real() < 0.3f) drawRect(C.LAMPARA.nv(0.5f * v.noche), Offset(x + w * az.entre(0.2f, 0.7f), top + m + az.entre(2f, 6f)), Size(0.9f, 1.2f))
            x += w * az.entre(0.8f, 1f)
        }
    }

    /** La casa que cierra la calle, de frente, a [FINAL_Z] m: crema, con su mansarda; a contraluz, una silueta violeta. */
    private fun DrawScope.final(v: MiradaNouveau) {
        val z = FINAL_Z; val x0 = izquierda(z) - 2f; val x1 = derecha(z) + 2f; val lejos = CamaraNouveau.lejos(z)
        val muro = lerp(v.cara(lerp(C.CREMA, C.PIEDRA, 0.3f), N_FRENTE, lejos), VIOLETA, 0.45f * v.contraluz)
        drawPath(trazo(V3(x0, 0f, z), V3(x1, 0f, z), V3(x1, 15f, z), V3(x0, 15f, z)), muro)
        drawPath(trazo(V3(x0, 15f, z), V3(x1, 15f, z), V3(x1 - 0.5f, 18f, z + 1f), V3(x0 + 0.5f, 18f, z + 1f)), v.cara(C.PIZARRA, V3(0f, 0.5f, -0.86f), lejos))
        for (i in 0..3) {
            val y = 5f + 2.6f * i
            var x = x0 + 1f
            while (x < x1 - 1f) { drawPath(trazo(V3(x, y, z), V3(x + 0.8f, y, z), V3(x + 0.8f, y + 1.5f, z), V3(x, y + 1.5f, z)), lerp(muro, C.PIZARRA, 0.25f).nv(0.7f)); x += 2f }
        }
        if (v.noche > 0.4f) drawPath(trazo(V3(x0 + 3f, 7.6f, z), V3(x0 + 3.8f, 7.6f, z), V3(x0 + 3.8f, 9.1f, z), V3(x0 + 3f, 9.1f, z)), C.LAMPARA.nv(0.8f * v.noche))
    }

    /**
     * Una casa de una de las dos filas de la calle: la fachada (que mira a la calle) con su bajo más oscuro, sus filas de
     * ventanas apenas marcadas y su cornisa clara; la mansarda de pizarra y cinc. A contraluz, la de la derecha recibe el
     * sol bajo de lado (el canto encendido) y la de la izquierda queda en sombra violeta.
     */
    private fun DrawScope.fila(v: MiradaNouveau, c: Casa, izq: Boolean) {
        fun x(z: Float) = if (izq) izquierda(z) else derecha(z)
        val n = if (izq) N_IZQ else N_DER
        // Un paso más de valor que el aire: la piedra de París (no la crema del sol) y la bruma solo en el último tramo.
        val lejos = CamaraNouveau.lejos((c.z0 + c.z1) / 2f) * (if (c.z0 >= 90f) 1f else 0.5f)
        val propio = lerp(lerp(C.PIEDRA, C.PIEDRA_CALIDA, 0.12f + 0.3f * c.matiz), lerp(C.MALVA, C.ORO, c.matiz), 0.1f)
        val muro = lerp(v.cara(propio, n, lejos), VIOLETA, (if (izq) 0.4f else 0.15f) * v.contraluz)
        val bajo = lerp(muro, v.l.tono(C.INTERIOR, lejos), 0.4f)
        val a0 = V3(x(c.z0), 0f, c.z0); val a1 = V3(x(c.z1), 0f, c.z1)
        fun en(a: V3, y: Float) = V3(a.x, y, a.z)
        drawPath(trazo(a0, a1, en(a1, c.cornisa), en(a0, c.cornisa)), muro)
        drawPath(trazo(a0, a1, en(a1, 4f), en(a0, 4f)), bajo)
        // El remate, que es el hito: la mansarda de pizarra con sus buhardillas y el cinc, y el macizo de chimeneas de la
        // medianera de cerca.
        val dentro = Offset(-n.x, -n.z)
        with(TejadosNouveau) {
            mansarda(v, en(a0, c.cornisa), en(a1, c.cornisa), dentro, c.techo, n, lejos, muro, ((c.z1 - c.z0) / 3.2f).toInt())
            chimenea(v, V3(a0.x + dentro.x * 0.5f, c.cornisa + 0.6f * c.techo, c.z0 - 0.25f), dentro, 2.4f, 0.5f, 0.45f * c.techo + 1.5f, 5, lejos)
        }
        drawLine(lerp(muro, v.l.tono(Color.White, lejos), 0.3f), p(en(a0, c.cornisa)), p(en(a1, c.cornisa)), 1f)
        // La cornisa y la imposta del primer piso: su sombra debajo, apenas.
        drawLine(lerp(muro, C.PIZARRA, 0.3f).nv(0.7f), p(en(a0, c.cornisa - 0.35f)), p(en(a1, c.cornisa - 0.35f)), 0.8f)
        drawLine(lerp(muro, C.PIZARRA, 0.25f).nv(0.55f), p(en(a0, 4.6f)), p(en(a1, 4.6f)), 0.7f)
        // Las filas de ventanas: rayas oscuras a lo largo, para que se lea «casa» y no «pared»; el día del calor, las
        // persianas cerradas, gris azul.
        val hueco = if (v.hay(EscenaNouveau.Senal.PERSIANAS_CERRADAS)) lerp(muro, v.cara(lerp(C.CINC, C.PRUSIA, 0.2f), n, lejos), 0.7f) else lerp(muro, C.PIZARRA, 0.42f).nv(0.85f)
        var y = 5.4f
        while (y < c.cornisa - 1.5f) {
            var z = c.z0 + 1f
            while (z < c.z1 - 1.2f) { drawPath(trazo(V3(x(z), y, z), V3(x(z + 0.9f), y, z + 0.9f), V3(x(z + 0.9f), y + 1.6f, z + 0.9f), V3(x(z), y + 1.6f, z)), hueco); z += 2.2f }
            y += 2.9f
        }
        if (!izq && v.contraluz > 0.05f) drawLine(v.dorado(lerp(muro, Color.White, 0.3f)).nv(0.8f * v.contraluz), p(en(a0, c.cornisa + 0.1f)), p(en(a1, c.cornisa + 0.1f)), 1.2f)
        if (v.noche > 0.4f) {
            val az = Azar(Semilla.de(v.m.semilla("ventanas"), c.z0, izq))
            if (az.real() < 0.5f) { val z = az.entre(c.z0 + 1f, c.z1 - 2f); val wy = 5.4f + 2.9f * az.entero(3); drawPath(trazo(V3(x(z), wy, z), V3(x(z + 0.9f), wy, z + 0.9f), V3(x(z + 0.9f), wy + 1.6f, z + 0.9f), V3(x(z), wy + 1.6f, z)), C.LAMPARA.nv(0.85f * v.noche)) }
        }
    }

    /**
     * Las casas de más allá del solar, de cara a quien mira por encima de la cerca: a la izquierda, la casa crema (con el
     * café en el bajo, sus ventanas de persianas gris azul y su mansarda con buhardillas); a la derecha, detrás del farol,
     * **la medianera ciega** de la casa de al lado, más alta, que dejó a la vista la casa que se tiró para hacer el solar:
     * **ocre**, con la huella del tejado que ya no está, **un anuncio pintado desvaído sin letras** y, arriba, el macizo de
     * los cañones de las chimeneas. Acaban antes de la zona de los astros.
     */
    private fun DrawScope.masAllaDelSolar(v: MiradaNouveau) {
        val z = SOLAR_Z; val lejos = CamaraNouveau.lejos(z)
        val x0 = derecha(z); val xm = 5.6f; val x1 = 10.55f
        val frente = Offset(0f, 1f)
        // La medianera, a la derecha: piedra tosca y ocre, más alta; su tejado, de lado.
        val ciega = lerp(v.cara(lerp(C.PIEDRA_CALIDA, C.TIERRA, 0.4f), N_FRENTE, lejos), VIOLETA, 0.3f * v.contraluz)
        drawPath(trazo(V3(xm, 0f, z), V3(x1, 0f, z), V3(x1, 16f, z), V3(xm, 16f, z)), ciega)
        drawPath(trazo(V3(xm, 16f, z), V3(x1, 16f, z), V3(x1 - 0.4f, 17.6f, z + 2.5f), V3(xm + 0.2f, 17.6f, z + 2.5f)), lerp(v.cara(C.PIZARRA, V3(0f, 0.6f, -0.8f), lejos), C.NOCHE, 0.1f))
        // La huella de la casa que ya no está: su piso y su tejado a dos aguas, más oscuros, con la de sus cañones.
        val huella = lerp(ciega, C.TABLA_VIEJA, 0.35f).nv(0.75f)
        drawPath(trazo(V3(xm + 0.3f, 9f, z), V3(x1 - 0.3f, 9f, z), V3(x1 - 0.3f, 11.2f, z), V3((xm + x1) / 2f, 13.8f, z), V3(xm + 0.3f, 11.2f, z)), huella)
        for (i in 0..1) { val cx = xm + 1.6f + i * 1.5f; drawPath(trazo(V3(cx, 9f, z), V3(cx + 0.35f, 9f, z), V3(cx + 0.35f, 15.6f, z), V3(cx, 15.6f, z)), lerp(huella, C.NOCHE, 0.15f).nv(0.55f)) }
        // El anuncio pintado, desvaído y sin letras: un fondo rojo gastado con su faja de Prusia arriba, un óvalo crema con
        // una forma oscura (un sombrero, un frasco) y una franja clara abajo; todo comido por el tiempo.
        val ax0 = xm + 0.5f; val ax1 = x1 - 0.45f; val ay0 = 3.9f; val ay1 = 8.4f
        fun anuncio(x0a: Float, x1a: Float, y0a: Float, y1a: Float, c: Color, a: Float) =
            drawPath(trazo(V3(x0a, y0a, z - 0.02f), V3(x1a, y0a, z - 0.02f), V3(x1a, y1a, z - 0.02f), V3(x0a, y1a, z - 0.02f)), lerp(v.cara(c, N_FRENTE, lejos), ciega, 0.45f).nv(a))
        anuncio(ax0, ax1, ay0, ay1, C.ROJO, 0.8f)
        anuncio(ax0, ax1, ay1 - 1.1f, ay1, C.PRUSIA, 0.75f)
        anuncio(ax0, ax1, ay0, ay0 + 0.7f, C.PAPEL, 0.7f)
        val ov = p((ax0 + ax1) / 2f, (ay0 + ay1) / 2f - 0.15f, z - 0.02f); val ko = CamaraNouveau.k(z)
        drawOval(lerp(v.cara(C.PAPEL, N_FRENTE, lejos), ciega, 0.4f).nv(0.75f), Offset(ov.x - 1.4f * ko, ov.y - 1.05f * ko), androidx.compose.ui.geometry.Size(2.8f * ko, 2.1f * ko))
        anuncio((ax0 + ax1) / 2f - 0.5f, (ax0 + ax1) / 2f + 0.5f, 4.9f, 6.6f, C.HIERRO_OSC, 0.55f)
        // Lo que se ha comido el tiempo: unas manchas del ocre de la pared encima.
        val az = Azar(Semilla.de("nouveau", "anuncio"))
        repeat(5) { val q = p(az.entre(ax0, ax1), az.entre(ay0, ay1), z - 0.03f); mancha(q, az.entre(0.4f, 1.1f) * ko, az.entre(0.2f, 0.5f) * ko, ciega, 0.5f) }
        // Encima de la medianera, el macizo de los cañones (el hito, contra el cielo).
        with(TejadosNouveau) { chimenea(v, V3(xm + 0.4f, 15.2f, z + 0.3f), Offset(1f, 0f), 3.4f, 0.6f, 2.3f, 7, lejos) }
        // La casa crema, a la izquierda: más baja, de cara, con sus ventanas, sus persianas y su mansarda.
        val crema = lerp(v.cara(lerp(C.CREMA, C.PIEDRA, 0.2f), N_FRENTE, lejos), VIOLETA, 0.35f * v.contraluz)
        drawPath(trazo(V3(x0, 0f, z + 0.5f), V3(xm, 0f, z + 0.5f), V3(xm, 12f, z + 0.5f), V3(x0, 12f, z + 0.5f)), crema)
        with(TejadosNouveau) {
            mansarda(v, V3(x0, 12f, z + 0.5f), V3(xm, 12f, z + 0.5f), frente, 3.2f, N_FRENTE, lejos, crema, 2)
            chimenea(v, V3(x0 + 0.6f, 13.8f, z + 1.6f), Offset(1f, 0f), 1.6f, 0.5f, 2.6f, 4, lejos)
        }
        drawLine(lerp(crema, v.l.tono(Color.White, lejos), 0.3f), p(x0, 12f, z + 0.5f), p(xm, 12f, z + 0.5f), 1f)
        val persiana = v.cara(lerp(C.CINC, C.PRUSIA, 0.15f), N_FRENTE, lejos)
        val cerradas = v.hay(EscenaNouveau.Senal.PERSIANAS_CERRADAS)
        for (j in 0..2) for (i in 0..2) {
            val wx = x0 + 0.8f + i * 1.65f; val wy = 4.4f + j * 2.6f
            drawPath(trazo(V3(wx, wy, z + 0.5f), V3(wx + 0.75f, wy, z + 0.5f), V3(wx + 0.75f, wy + 1.7f, z + 0.5f), V3(wx, wy + 1.7f, z + 0.5f)), if (cerradas) persiana else lerp(crema, C.PIZARRA, 0.45f))
            drawPath(trazo(V3(wx + 0.75f, wy, z + 0.5f), V3(wx + 1.05f, wy, z + 0.5f), V3(wx + 1.05f, wy + 1.7f, z + 0.5f), V3(wx + 0.75f, wy + 1.7f, z + 0.5f)), persiana)
            if (v.noche > 0.4f && (i + 2 * j) % 4 == 1) drawPath(trazo(V3(wx, wy, z + 0.5f), V3(wx + 0.75f, wy, z + 0.5f), V3(wx + 0.75f, wy + 1.7f, z + 0.5f), V3(wx, wy + 1.7f, z + 0.5f)), C.LAMPARA.nv(0.85f * v.noche))
        }
        // El bajo de las dos: oscuro, con la tienda; de noche, el verde del café en la esquina con la calle.
        drawPath(trazo(V3(x0, 0f, z - 0.05f), V3(x1, 0f, z - 0.05f), V3(x1, 3.6f, z - 0.05f), V3(x0, 3.6f, z - 0.05f)), lerp(lerp(crema, ciega, 0.5f), v.l.tono(C.INTERIOR, lejos), 0.45f))
        if (v.gas > 0.05f) drawPath(trazo(V3(x0 + 0.3f, 0.4f, z - 0.1f), V3(x0 + 3f, 0.4f, z - 0.1f), V3(x0 + 3f, 3f, z - 0.1f), V3(x0 + 0.3f, 3f, z - 0.1f)), C.CAFE.nv(0.85f * v.gas))
    }

    /** De noche, el resplandor amarillo de los bulevares detrás de los tejados del oeste, tenue, por la ranura. */
    private fun DrawScope.resplandor(v: MiradaNouveau) {
        val k = ((v.noche - 0.5f) / 0.3f).coerceIn(0f, 1f) * (1f - 0.5f * v.niebla) * (1f - v.resplandor).coerceIn(0f, 1f)
        if (k <= 0.02f) return
        mancha(Offset(165f, 96f), 46f, 26f, Color(0xFFE8B868), 0.32f * k)
    }

    // ---------------------------------------------------------------- La cerca del solar y los árboles

    /** La cerca vieja del solar, a lo largo de la calle: tablones grises, bajos, que dejan ver las casas por encima. */
    fun DrawScope.cerca(v: MiradaNouveau) {
        val alto = 2.1f; val z0 = CamaraNouveau.VALLA_Z; val z1 = SOLAR_Z
        val forma = trazo(V3(derecha(z0), CamaraNouveau.ACERA, z0), V3(derecha(z1), CamaraNouveau.ACERA, z1), V3(derecha(z1), alto, z1), V3(derecha(z0), alto, z0))
        drawPath(forma, Brush.horizontalGradient(0f to v.cara(C.TABLA_VIEJA, N_DER, 0.25f), 1f to v.cara(C.TABLA_VIEJA, N_DER, 0.06f), startX = 190f, endX = 266f))
        val az = Azar(Semilla.de("nouveau", "cerca"))
        var z = z0 + 0.4f
        while (z < z1) { drawLine(lerp(v.cara(C.TABLA_VIEJA, N_DER, 0.2f), C.NOCHE, 0.3f).nv(0.45f), p(derecha(z), CamaraNouveau.ACERA, z), p(derecha(z), alto - az.entre(0f, 0.25f), z), 0.6f); z += 0.5f + 0.02f * z }
        drawLine(v.cara(lerp(C.TABLA_VIEJA, Color.White, 0.2f), N_ARRIBA, 0.2f), p(derecha(z0), alto, z0), p(derecha(z1), alto, z1), 0.9f)
    }

    /** Los dos árboles, en la acera de la derecha de la calle: (x, z) de su pie. */
    val ARBOLES = listOf(Offset(derecha(10.9f) - 1.15f, 10.9f), Offset(derecha(20f) - 1.15f, 20f))

    /**
     * Los dos plátanos de calle, según el arco `hojas`, pintados al gouache: el tronco recto con **su corteza a manchas**
     * (crema, oliva y gris), en su alcorque de hierro; la copa en **tres o cuatro masas redondeadas y lobuladas** (borde de
     * hoja, no de polígono), cada una con su sombra de base, **la luz que entra blanda** desde el lado del sol (un degradado,
     * sin plano ni borde) y **los lóbulos de ese lado más claros, como manchas**; abajo y del otro lado, lo hondo; **algún
     * hueco** por donde se ve lo de detrás y la rama que pasa, y **las ramas principales que asoman** entre las masas. Dorada
     * en otoño; desnudos en invierno (el tronco y las ramas). A contraluz, el sol bajo enciende los lóbulos de su lado (una
     * mancha, nunca un filo alrededor). El segundo, más atrás (a 20 m), más chico, con una masa menos y velado por la bruma.
     */
    fun DrawScope.arboles(v: MiradaNouveau) {
        val hojas = v.hojas
        val otono = v.m.ficha.estacion == io.github.ruddy2003.vestigium.vidas.Estacion.OTONO
        for ((i, a) in ARBOLES.withIndex().reversed()) {
            val k = CamaraNouveau.k(a.y); val lejos = CamaraNouveau.lejos(a.y)
            val pie = p(a.x, CamaraNouveau.ACERA, a.y); val cruz = p(a.x, 3.1f, a.y)
            val lado = if (v.r.lat > 0f) 1f else -1f
            val tronco = v.cara(lerp(C.TRONCO, C.PIEDRA, 0.4f), N_FRENTE, lejos)
            drawLine(tronco, pie, cruz, 0.3f * k)
            // La corteza del plátano, a manchas que se desprenden: crema, oliva y gris, dentro del tronco.
            val ac = Azar(Semilla.de("nouveau", "corteza", i))
            val tintas = listOf(C.CREMA, lerp(C.SALVIA_OSC, C.TRONCO, 0.35f), lerp(C.PIEDRA, C.PIZARRA, 0.35f))
            clipRect(pie.x - 0.15f * k, cruz.y, pie.x + 0.15f * k, pie.y) {
                repeat(11) { n ->
                    val y = cruz.y + (pie.y - cruz.y) * ac.entre(0f, 0.97f); val x = pie.x + ac.entre(-0.1f, 0.1f) * k
                    val alto = ac.entre(0.3f, 0.62f) * k; val ancho = ac.entre(0.14f, 0.26f) * k
                    val forma = lobulada(x, y, ancho / 2f, alto / 2f, ac, 3)
                    drawPath(forma, lerp(tronco, v.cara(tintas[n % 3], N_FRENTE, lejos), 0.65f).nv(0.4f + 0.2f * v.dia))
                }
            }
            drawLine(lerp(tronco, v.l.tono(C.CREMA, lejos), 0.4f).nv(0.7f), Offset(pie.x + lado * 0.09f * k, pie.y), Offset(cruz.x + lado * 0.08f * k, cruz.y), 0.07f * k)
            // El alcorque de hierro, al pie: una reja redonda, oscura, con su filo.
            val reja = lerp(v.cara(C.HIERRO_OSC, N_ARRIBA, lejos), C.NOCHE, 0.2f)
            drawOval(reja, Offset(pie.x - 0.65f * k, pie.y - 0.1f * k), Size(1.3f * k, 0.2f * k))
            drawOval(lerp(reja, Color.White, 0.18f).nv(0.6f), Offset(pie.x - 0.65f * k, pie.y - 0.1f * k), Size(1.3f * k, 0.2f * k), style = androidx.compose.ui.graphics.drawscope.Stroke(0.6f))
            // Las ramas: tres que se abren desde la cruz, con sus ramillas; en invierno es lo único.
            val az = Azar(Semilla.de("nouveau", "ramas", i))
            val fines = ArrayList<Offset>(3)
            for (b in listOf(-0.75f, 0.1f, 0.85f)) {
                val fin = Offset(cruz.x + b * 1.3f * k, cruz.y - az.entre(1.9f, 2.6f) * k)
                fines += fin
                drawLine(tronco.nv(0.95f), cruz, fin, 0.13f * k)
                repeat(3) {
                    val f = az.entre(0.4f, 0.9f); val q = Offset(cruz.x + (fin.x - cruz.x) * f, cruz.y + (fin.y - cruz.y) * f)
                    drawLine(tronco.nv(0.7f), q, Offset(q.x + az.entre(-0.8f, 0.8f) * k, q.y - az.entre(0.5f, 1.1f) * k), 0.05f * k)
                }
            }
            if (hojas <= 0.05f) continue
            val bruma = if (i == 1) 0.2f else 0f
            val color = if (otono) lerp(C.SALVIA, C.ORO, 0.6f) else C.SALVIA
            val luz = lerp(v.cara(lerp(color, C.ORO_CLARO, 0.12f), V3(lado * 0.7f, 0.6f, -0.3f), lejos), v.l.bruma, bruma)
            val media = lerp(v.cara(color, N_FRENTE, lejos), v.l.bruma, bruma)
            val sombra = lerp(v.cara(lerp(color, C.SALVIA_OSC, 0.85f), V3(-lado * 0.7f, -0.2f, -0.3f), lejos), v.l.bruma, bruma * 0.8f)
            val hondo = lerp(sombra, C.NOCHE, 0.3f)
            val alfa = (0.55f + 0.75f * hojas).coerceAtMost(1f)
            val tam = (0.75f + 0.25f * hojas) * (if (i == 1) 0.85f else 1f)
            // Los huecos ([HUECOS]), desiguales y sin simetría; más grandes con pocas hojas.
            val huecos = Path()
            val ralo = 1f + 0.8f * (1f - hojas)
            for ((n, h) in HUECOS.take(if (i == 1) 1 else 2).withIndex()) {
                val c = p(a.x + lado * h.x * tam, h.y, a.y)
                huecos.addPath(lobulada(c.x, c.y, h.rx * ralo * k, h.ry * ralo * k, Azar(Semilla.de("nouveau", "hueco", i, n)), 6))
            }
            clipPath(huecos, ClipOp.Difference) {
                for ((j, mm) in (if (i == 1) MASAS.take(3) else MASAS).withIndex()) {
                    val c = p(a.x + lado * mm.x * tam, mm.y, a.y); val rx = mm.rx * tam * k; val ry = mm.ry * tam * k
                    val forma = lobulada(c.x, c.y, rx, ry, Azar(Semilla.de("nouveau", "copa", i, j)))
                    drawPath(forma, lerp(sombra, media, 0.3f * mm.luz).nv(alfa))
                    clipPath(forma) {
                        // La luz, blanda: un degradado desde arriba y el lado del sol, sin borde.
                        val o = Offset(c.x + lado * 0.4f * rx, c.y - 0.45f * ry)
                        drawCircle(Brush.radialGradient(0f to lerp(media, luz, 0.5f + 0.3f * mm.luz).nv(alfa), 0.55f to media.nv(0.55f * alfa), 1f to media.nv(0f), center = o, radius = 1.3f * rx), 1.3f * rx, o)
                        // Lo hondo: abajo y del otro lado, donde la copa se mete.
                        val q = Offset(c.x - lado * 0.45f * rx, c.y + 0.6f * ry)
                        drawCircle(Brush.radialGradient(0f to hondo.nv(0.65f * alfa), 1f to hondo.nv(0f), center = q, radius = 0.85f * rx), 0.85f * rx, q)
                        // Los lóbulos del lado del sol, como manchas de gouache.
                        val rr = Azar(Semilla.de("nouveau", "lobulos", i, j))
                        repeat(3) {
                            val ang = -1.5708f + lado * rr.entre(0.15f, 1.25f); val d = rr.entre(0.42f, 0.72f)
                            val lc = Offset(c.x + cos(ang) * rx * d, c.y + sin(ang) * ry * d)
                            drawPath(lobulada(lc.x, lc.y, rx * rr.entre(0.26f, 0.38f), ry * rr.entre(0.22f, 0.32f), rr, 5), lerp(media, luz, 0.55f + 0.35f * mm.luz).nv(alfa * (0.5f + 0.35f * v.dia)))
                        }
                        // A contraluz, el sol bajo enciende los lóbulos de su lado: una mancha, no un filo.
                        if (v.contraluz > 0.05f) {
                            val sl = Offset(c.x + lado * 0.8f * rx, c.y - 0.3f * ry)
                            val oro = v.dorado(lerp(luz, Color.White, 0.2f))
                            drawCircle(Brush.radialGradient(0f to oro.nv(0.8f * v.contraluz * alfa), 1f to oro.nv(0f), center = sl, radius = 0.7f * rx), 0.7f * rx, sl)
                        }
                    }
                }
                // Las ramas principales asoman entre las masas: un trozo de cada una, que se pierde en la copa.
                val rama = lerp(tronco, C.NOCHE, 0.25f).nv(0.8f * alfa)
                for (fin in fines) drawLine(rama, Offset(cruz.x + (fin.x - cruz.x) * 0.5f, cruz.y + (fin.y - cruz.y) * 0.5f), Offset(cruz.x + (fin.x - cruz.x) * 0.78f, cruz.y + (fin.y - cruz.y) * 0.78f), 0.08f * k, StrokeCap.Round)
            }
        }
    }

    /**
     * Las masas de la copa, de atrás adelante: la de abajo del lado de la sombra, la de abajo del lado del sol, la de arriba
     * (la más clara) y un lóbulo alto del lado del sol.
     */
    private val MASAS = listOf(Mata(-0.62f, 4.75f, 1.3f, 0.98f, 0.2f), Mata(0.7f, 4.92f, 1.22f, 0.92f, 0.6f), Mata(0.0f, 5.8f, 1.25f, 0.92f, 1f),
        Mata(0.55f, 6.2f, 0.72f, 0.6f, 1f))

    /**
     * Los huecos de la copa (una [Mata] sin luz), irregulares y lejos del centro: uno arriba, cerca del borde del lado de la
     * sombra, donde se ve el cielo; otro abajo, entre las dos masas bajas, donde se ven las ramas.
     */
    private val HUECOS = listOf(Mata(-0.6f, 5.3f, 0.18f, 0.14f, 0f), Mata(0.22f, 4.2f, 0.2f, 0.14f, 0f))

    /** Una mata de la copa: su centro ([x] a un lado del tronco, [y] de alto), sus radios y cuánta luz le toca. */
    private class Mata(val x: Float, val y: Float, val rx: Float, val ry: Float, val luz: Float)

    /**
     * Una masa de copa de gouache: un óvalo de [ancho] × [alto] (radios) con el borde **lobulado**, lóbulos redondos de
     * distinto tamaño, como racimos de hojas, y un temblor fino de borde de hoja; el de abajo, más plano.
     */
    private fun lobulada(cx: Float, cy: Float, ancho: Float, alto: Float, r: Azar, lobulos: Int = 7 + r.entero(3)): Path {
        val f0 = r.entre(0f, 6.28f); val f1 = r.entre(0f, 6.28f); val f2 = r.entre(0f, 6.28f); val n = lobulos.toFloat()
        return poligono(List(96) { j ->
            val a = j / 96f * 6.2832f
            val lobulo = kotlin.math.sqrt(kotlin.math.abs(sin(n * a / 2f + f0)))
            val rr = 0.84f + 0.13f * lobulo * (0.75f + 0.25f * sin(3f * a + f1)) + 0.04f * sin(2f * a + f1) + 0.016f * sin(19f * a + f2)
            val abajo = if (sin(a) > 0f) 1f - 0.22f * sin(a) else 1f
            Offset(cx + cos(a) * ancho * rr, cy + sin(a) * alto * rr * abajo)
        })
    }
}
