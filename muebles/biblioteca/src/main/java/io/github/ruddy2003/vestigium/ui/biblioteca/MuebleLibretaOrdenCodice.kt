package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaOrden as P
import io.github.ruddy2003.vestigium.ui.ideario.arcoApuntado
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/** Un cuadrilátero (o polígono) cerrado por sus esquinas, agregado a [this]. */
private fun Path.cara(o: List<Offset>): Path {
    moveTo(o[0].x, o[0].y)
    for (i in 1 until o.size) lineTo(o[i].x, o[i].y)
    close()
    return this
}

/**
 * Los caminos del códice, armados una vez por tamaño y grueso (y por cuántas rayas de láminas lleva, [n]): las caras de la tapa
 * de delante, de la contratapa y del bloque de las láminas (la cabeza y el canto de delante, con sus rayas), la tira del lomo con
 * sus nervios y su cofia, la media piel, el campo rehundido con sus biseles, la orla de remaches, las dos cantoneras, la cartela,
 * los broches que abrazan el canto, la lámina azul que sale de entre las hojas y la cadena.
 */
private class FormasCodiceOrden(val t: Rect, val U: Float, val g: Float, val n: Int, private val s: SitioLibretaOrden) {
    private fun p(fx: Float, fy: Float, d: Float = 0f) = s.punto(fx, fy, d)

    /** Lo que va de la media piel (de 0 a [piel], a lo ancho de la tapa) y la ceja del bloque, en fracciones de la tapa. */
    val piel = 0.1f
    val cx = s.ceja / t.width
    val cy = s.ceja / t.height

    val cara = Path().cara(listOf(p(0f, 0f), p(1f, 0f), p(1f, 1f), p(0f, 1f)))
    val tablaArriba = Path().cara(listOf(p(0f, 0f), p(1f, 0f), p(1f, 0f, s.tabla), p(0f, 0f, s.tabla)))
    val tablaPielArriba = Path().cara(listOf(p(0f, 0f), p(piel, 0f), p(piel, 0f, s.tabla), p(0f, 0f, s.tabla)))
    val tablaDerecha = Path().cara(listOf(p(1f, 0f), p(1f, 1f), p(1f, 1f, s.tabla), p(1f, 0f, s.tabla)))
    private val d0 = s.tabla + g
    val atrasCara = Path().cara(listOf(p(0f, 0f, d0), p(1f, 0f, d0), p(1f, 1f, d0), p(0f, 1f, d0)))
    val atrasArriba = Path().cara(listOf(p(0f, 0f, d0), p(1f, 0f, d0), p(1f, 0f, s.hondo), p(0f, 0f, s.hondo)))
    val atrasDerecha = Path().cara(listOf(p(1f, 0f, d0), p(1f, 1f, d0), p(1f, 1f, s.hondo), p(1f, 0f, s.hondo)))
    /** El bloque de las láminas, rehundido bajo las tapas: la cabeza (arriba) y el canto de delante (a la derecha). */
    val fr = 1f - cx
    val cabeza = Path().cara(listOf(p(0f, cy, s.tabla), p(fr, cy, s.tabla), p(fr, cy, d0), p(0f, cy, d0)))
    val canto = Path().cara(listOf(p(fr, cy, s.tabla), p(fr, 1f - cy, s.tabla), p(fr, 1f - cy, d0), p(fr, cy, d0)))
    val rayasCabeza = Path(); val azulesCabeza = Path(); val rayasCanto = Path(); val azulesCanto = Path()
    val cejas = Path()
    val silueta: Path
    /** El lomo: la tira redonda que asoma a la izquierda, sus nervios, la cofia y su borde. */
    val lomoLado: Path; val cofia: Path; val cofiaBorde = Path()
    val nervios = Path(); val nerviosLuz = Path(); val nerviosSombra = Path()
    val lomoIzq: Offset; val lomoIzqAbajo: Offset
    /** La media piel sobre la tapa, con el cajo y el filete gofrado. */
    val pielCara = Path().cara(listOf(p(0f, 0f), p(piel, 0f), p(piel, 1f), p(0f, 1f)))
    /** La plancha: el campo rehundido con sus biseles, la orla, las cantoneras, la cartela, la pátina y el roce. */
    val campo: Path; val biselSombra = Path(); val biselLuz = Path(); val gofrado = Path()
    val orla = Path(); val orlaBrillo = Path()
    val cantoneras = Path(); val cantRemaches = Path(); val cantBrillo = Path()
    val cartela: Rect
    val ocho: Path
    val patina = Path(); val roce = Path()
    /** Los broches: la correa sobre el canto, la de la cara con su uña, sus filos, la placa de enganche y el pasador. */
    val correasCanto = Path(); val correasCara = Path(); val correasLuz = Path(); val correasSombra = Path()
    val enganches = ArrayList<Rect>(2); val pasadores = ArrayList<Offset>(2)
    /** La lámina azul de plano que sale de entre las hojas de la cabeza, doblada, con su oreja y el trazo blanco. */
    val lamina = Path(); val laminaMitad = Path(); val oreja = Path(); val laminaSombra = Path(); val laminaTrazo = Path()
    val laminaArriba: Pair<Offset, Offset>; val laminaBase: Pair<Offset, Offset>; val laminaCanto: Pair<Offset, Offset>
    val laminaDoblez: Pair<Offset, Offset>
    val laminaCentro: Offset
    /** La cadena: los eslabones de cara y de canto, de la grapa del pie de la tapa a la argolla del listón. */
    val caras = Path(); val cantos = Path(); val cantosBrillo = Path()
    val grapa: Offset
    val argolla: Offset

    private fun remache(q: Path, b: Path, c: Offset, r: Float) {
        q.addOval(Rect(c.x - r, c.y - r, c.x + r, c.y + r))
        b.addOval(Rect(c.x - r * 0.7f, c.y - r * 0.75f, c.x - r * 0.02f, c.y - r * 0.08f))
    }

    init {
        // Las rayas de las láminas en la cabeza y en el canto (una de cada cuatro, azul: un plano).
        for (j in 1..n) {
            val d = s.tabla + g * j / (n + 1f)
            val cab = if (j % 4 == 2) azulesCabeza else rayasCabeza
            val can = if (j % 4 == 2) azulesCanto else rayasCanto
            val a0 = p(0.05f, cy, d); val a1 = p(fr, cy, d); val a2 = p(fr, 1f - cy, d)
            cab.moveTo(a0.x, a0.y); cab.lineTo(a1.x, a1.y)
            can.moveTo(a1.x, a1.y); can.lineTo(a2.x, a2.y)
        }
        // La sombra de las cejas: el filo de la tapa de delante, que vuela sobre el bloque.
        val e0 = p(0.03f, cy, s.tabla); val e1 = p(fr, cy, s.tabla); val e2 = p(fr, 1f - cy, s.tabla)
        cejas.moveTo(e0.x, e0.y); cejas.lineTo(e1.x, e1.y); cejas.lineTo(e2.x, e2.y)

        // El lomo, redondo: su cabeza (la cofia) va de la esquina de la tapa a la de la contratapa, abombada a la izquierda.
        val tl0 = p(0f, 0f); val tlh = p(0f, 0f, s.hondo)
        val c = Offset((tl0.x + tlh.x) / 2f - 0.9f * s.hondo, (tl0.y + tlh.y) / 2f - 0.22f * s.hondo)
        cofia = Path().apply { moveTo(tl0.x, tl0.y); quadraticTo(c.x, c.y, tlh.x, tlh.y); close() }
        cofiaBorde.moveTo(tl0.x, tl0.y); cofiaBorde.quadraticTo(c.x, c.y, tlh.x, tlh.y)
        lomoIzq = tl0 * 0.36f + c * 0.48f + tlh * 0.16f
        val bl0 = p(0f, 1f)
        lomoIzqAbajo = lomoIzq + (bl0 - tl0)
        lomoLado = Path().cara(listOf(tl0, lomoIzq, lomoIzqAbajo, bl0))
        val sale = lomoIzq - tl0
        val largo = sale.getDistance().coerceAtLeast(0.01f)
        val haciaFuera = sale * ((largo + 0.3f * U) / largo)
        for (i in 1..5) {
            val a = p(0f, 0.1f + i * 0.15f - 0.06f)
            val b = a + haciaFuera
            nervios.moveTo(a.x, a.y); nervios.lineTo(b.x, b.y)
            nerviosLuz.moveTo(a.x, a.y - 0.9f * U); nerviosLuz.lineTo(b.x, b.y - 0.9f * U)
            nerviosSombra.moveTo(a.x, a.y + 1.8f * U); nerviosSombra.lineTo(b.x, b.y + 1.8f * U)
        }
        silueta = Path().cara(listOf(lomoIzq, tlh, p(1f, 0f, s.hondo), p(1f, 1f, s.hondo), p(1f, 1f), bl0, lomoIzqAbajo))

        // El campo rehundido, al centro de la chapa, con su bisel: en sombra arriba y a la izquierda, a la luz abajo y a la derecha.
        val f0 = 0.145f; val f1 = 0.94f; val g0 = 0.11f; val g1 = 0.89f
        val k00 = p(f0, g0); val k10 = p(f1, g0); val k11 = p(f1, g1); val k01 = p(f0, g1)
        val b = 2.3f * U
        val i00 = k00 + Offset(b, b); val i10 = k10 + Offset(-b, b); val i11 = k11 + Offset(-b, -b); val i01 = k01 + Offset(b, -b)
        campo = Path().cara(listOf(k00, k10, k11, k01))
        // El filete gofrado (hundido en la chapa, como el de una encuadernación), alrededor del campo.
        val o = 3.2f * U
        gofrado.cara(listOf(k00 + Offset(-o, -o), k10 + Offset(o, -o), k11 + Offset(o, o), k01 + Offset(-o, o)))
        biselSombra.cara(listOf(k00, k10, i10, i00)); biselSombra.cara(listOf(k00, i00, i01, k01))
        biselLuz.cara(listOf(k01, i01, i11, k11)); biselLuz.cara(listOf(k10, k11, i11, i10))
        // La cartela ochavada, al centro del campo.
        val cc = Offset((k00.x + k10.x + k11.x + k01.x) / 4f, (k00.y + k11.y) / 2f + 1f * U)
        cartela = Rect(cc.x - 41f * U, cc.y - 25f * U, cc.x + 41f * U, cc.y + 25f * U)
        val ch = 7f * U
        ocho = poligonoOrden(cartela.left + ch, cartela.top, cartela.right - ch, cartela.top, cartela.right, cartela.top + ch, cartela.right, cartela.bottom - ch,
            cartela.right - ch, cartela.bottom, cartela.left + ch, cartela.bottom, cartela.left, cartela.bottom - ch, cartela.left, cartela.top + ch)

        // La orla de remaches, solo en el marco de la chapa (entre la piel, las cantoneras y el campo).
        val r = 1.5f * U
        val mx = 3.6f * U / t.width; val my = 5.6f * U / t.height
        val paso = 12f * U
        var x = 0.17f
        while (x < 1f - 24f * U / t.width) { remache(orla, orlaBrillo, p(x, my), r); remache(orla, orlaBrillo, p(x, 1f - my), r); x += paso / t.width }
        var y = 0.05f
        while (y < 0.96f) { remache(orla, orlaBrillo, p(0.1225f, y), r); y += paso / t.height }
        y = 0.2f
        while (y < 0.81f) {
            if (kotlin.math.abs(y - 0.3f) > 0.055f && kotlin.math.abs(y - 0.7f) > 0.055f) remache(orla, orlaBrillo, p(1f - mx, y), r)
            y += paso / t.height
        }
        // Las cantoneras de latón apuntadas, en las dos esquinas del canto (las del lomo las cubre la piel).
        listOf(p(1f, 0f) to Offset(-1f, 1f), p(1f, 1f) to Offset(-1f, -1f)).forEach { (o, d) ->
            fun q(dx: Float, dy: Float) = Offset(o.x + d.x * dx * U, o.y + d.y * dy * U)
            val a0 = q(0f, 0f); val a1 = q(22f, 0f); val a2 = q(22f, 4f); val tip = q(12.8f, 12.8f); val a3 = q(4f, 22f); val a4 = q(0f, 22f)
            val c1 = q(15f, 5f); val c2 = q(5f, 15f)
            cantoneras.moveTo(a0.x, a0.y); cantoneras.lineTo(a1.x, a1.y); cantoneras.lineTo(a2.x, a2.y)
            cantoneras.quadraticTo(c1.x, c1.y, tip.x, tip.y); cantoneras.quadraticTo(c2.x, c2.y, a3.x, a3.y)
            cantoneras.lineTo(a4.x, a4.y); cantoneras.close()
            remache(cantRemaches, cantBrillo, q(6.2f, 6.2f), 1.8f * U)
        }
        // La pátina (pocas manchas hondas) y el roce claro de las manos, hacia el canto.
        for (q in 0 until 5) {
            val o = p(0.18f + 0.75f * azar(1101, q), 0.1f + 0.8f * azar(1102, q))
            val rr = (5f + 10f * azar(1103, q)) * U
            patina.addOval(Rect(o.x - rr, o.y - rr * 0.6f, o.x + rr, o.y + rr * 0.6f))
        }
        for (q in 0 until 5) {
            val o = p(0.8f + 0.12f * azar(1105, q), 0.2f + 0.65f * azar(1104, q))
            roce.moveTo(o.x, o.y); roce.lineTo(o.x + (5f + 8f * azar(1106, q)) * U, o.y + 1f * U)
        }

        // Los broches: la correa sale de la contratapa, abraza el canto sobre el bloque y engancha en la cara, con su uña.
        val hh = 3.4f * U / t.height
        listOf(0.3f, 0.7f).forEach { fy ->
            correasCanto.cara(listOf(p(1f, fy - hh, s.hondo), p(1f, fy + hh, s.hondo), p(1f, fy + hh), p(1f, fy - hh)))
            val uña = p(0.815f, fy)
            correasCara.cara(listOf(p(1f, fy - hh), p(0.85f, fy - hh), uña, p(0.85f, fy + hh), p(1f, fy + hh)))
            val l0 = p(1f, fy - hh, s.hondo); val l1 = p(1f, fy - hh); val l2 = p(0.85f, fy - hh)
            correasLuz.moveTo(l0.x, l0.y); correasLuz.lineTo(l1.x, l1.y); correasLuz.lineTo(l2.x, l2.y)
            val s0 = p(1f, fy + hh, s.hondo); val s1 = p(1f, fy + hh); val s2 = p(0.85f, fy + hh)
            correasSombra.moveTo(s0.x, s0.y); correasSombra.lineTo(s1.x, s1.y); correasSombra.lineTo(s2.x, s2.y)
            val e = p(0.875f, fy)
            enganches.add(Rect(e.x - 4.5f * U, e.y - 6f * U, e.x + 4.5f * U, e.y + 6f * U))
            pasadores.add(p(0.86f, fy))
        }

        // La lámina azul de plano: sale de entre las hojas de la cabeza, delgada, doblada a lo largo, con la oreja de arriba
        // doblada hacia delante y el trazo blanco de un arco apuntado acotado.
        val dd = s.tabla + g * 0.58f
        val b0 = p(0.45f, cy, dd); val b1 = p(0.75f, cy, dd)
        val t0 = b0 + Offset(1f * U, -15f * U); val t1 = b1 + Offset(0.4f * U, -13f * U)
        val k = t0 + (t1 - t0) * 0.76f
        val k2 = t1 + (b1 - t1) * 0.38f
        lamina.cara(listOf(b0, t0, k, k2, b1))
        val m0 = (t0 + t1) * 0.5f; val m1 = (b0 + b1) * 0.5f
        laminaMitad.cara(listOf(m0, k, k2, b1, m1))
        laminaDoblez = m0 to m1
        oreja.cara(listOf(k, k2, k + k2 - t1))
        laminaSombra.cara(listOf(b0, b1, b1 + s.dir * (2.6f * U) + Offset(1.5f * U, 0f), b0 + s.dir * (2.6f * U) + Offset(1.5f * U, 0f)))
        laminaArriba = t0 to k
        laminaBase = b0 to b1
        laminaCanto = k2 to b1
        laminaCentro = (b0 + t1) * 0.5f
        // El trazo: el arco apuntado con su línea de tierra, y una cota en diagonal con su círculo (un perno), en la otra mitad.
        val ab = Rect(b0.x + 2.6f * U, t0.y + 4f * U, b0.x + 9.4f * U, b0.y - 3f * U)
        laminaTrazo.addPath(arcoApuntado(ab, 4.6f * U))
        laminaTrazo.moveTo(ab.left - 1f * U, ab.bottom + 0.2f * U); laminaTrazo.lineTo(ab.right + 1.6f * U, ab.bottom + 0.1f * U)
        laminaTrazo.moveTo(ab.right + 0.4f * U, ab.top + 3f * U); laminaTrazo.lineTo(m1.x + 4.6f * U, t0.y + 5.2f * U)
        laminaTrazo.addOval(Rect(m1.x + 4.6f * U, t0.y + 3.8f * U, m1.x + 7.4f * U, t0.y + 6.6f * U))

        // La cadena: de la grapa del pie de la tapa, sobre la piel, a la argolla del extremo izquierdo del listón, colgando.
        grapa = p(0.05f, 0.9f)
        argolla = Offset(s.barra.left + 3f * U, s.barra.bottom + 3f * U)
        val ctrl = Offset((grapa.x + argolla.x) / 2f - 2f * U, maxOf(grapa.y, argolla.y) + 13f * U)
        fun bez(f: Float): Offset { val mm = 1f - f; return grapa * (mm * mm) + ctrl * (2f * mm * f) + argolla * (f * f) }
        val muestras = 48
        val pts = Array(muestras + 1) { bez(it / muestras.toFloat()) }
        val pasoC = 3.7f * U
        var acum = pasoC * 0.6f
        var i = 0
        for (j in 1..muestras) {
            acum += (pts[j] - pts[j - 1]).getDistance()
            if (acum >= pasoC) {
                acum -= pasoC
                val cc2 = pts[j]
                val tan = pts[j] - pts[j - 1]
                val ang = atan2(tan.y, tan.x)
                val ux = cos(ang); val uy = sin(ang)
                if (i % 2 == 0) {
                    caras.moveTo(cc2.x + ux * 2.5f * U, cc2.y + uy * 2.5f * U)
                    for (kk in 1..12) {
                        val th = kk / 12f * 6.2832f
                        val ax = cos(th) * 2.5f * U; val ay = sin(th) * 1.45f * U
                        caras.lineTo(cc2.x + ax * ux - ay * uy, cc2.y + ax * uy + ay * ux)
                    }
                    caras.close()
                } else {
                    cantos.moveTo(cc2.x - ux * 2.2f * U, cc2.y - uy * 2.2f * U); cantos.lineTo(cc2.x + ux * 2.2f * U, cc2.y + uy * 2.2f * U)
                    cantosBrillo.moveTo(cc2.x - ux * 1.6f * U - uy * 0.5f * U, cc2.y - uy * 1.6f * U + ux * -0.5f * U)
                    cantosBrillo.lineTo(cc2.x + ux * 1.2f * U - uy * 0.5f * U, cc2.y + uy * 1.2f * U + ux * -0.5f * U)
                }
                i++
            }
        }
    }
}

/**
 * El «Códice técnico» de la libreta de Orden, recostado en el tablero del atril y apoyado en el listón, visto un poco desde la
 * derecha y desde arriba: lo que cambia en cada dibujo (engorda con las láminas y se abre). La sombra del libro en la tabla; la
 * contratapa; el bloque de las láminas a la vista, rehundido bajo las tapas (la cabeza, a la luz, y el canto de delante: de día
 * en su sombra teñida, de noche el plano frío de la guardia), con sus rayas, y la lámina azul de plano que sale de entre las
 * hojas; el lomo redondo de cuero carmesí que asoma a la izquierda, con sus nervios y su cofia; la tapa de chapa pavonada en
 * escorzo (más angosta arriba), con la media piel del lomo, el filo de luz del canto de arriba, el campo rehundido, la orla de
 * remaches, las dos cantoneras de latón del canto y la cartela con el nombre y la cuenta (nada pasa por delante); los dos broches
 * que abrazan el canto; el listón con su argolla, la cadena (por la izquierda, lejos de la cartela) y las cintas de registro. Al
 * abrirse, la tapa gira sobre el lomo y deja ver la primera lámina.
 */
internal object CodiceLibretaOrden {
    /** Las cintas de registro: azul de plano, el oro de las franjas, carmesí y el trazo claro. */
    private val CINTAS = listOf(P.AZUL_PLANO, Color(0xFFC9A042), P.GRANA, Color(0xFF8FA6B8))

    private var formas: FormasCodiceOrden? = null

    private fun formas(s: SitioLibretaOrden, hojas: Int): FormasCodiceOrden {
        val n = (3 + hojas / 10).coerceAtMost(16)
        return formas?.takeIf { it.t == s.tapa && it.U == s.U && it.g == s.g && it.n == n } ?: FormasCodiceOrden(s.tapa, s.U, s.g, n, s).also { formas = it }
    }

    fun DrawScope.codice(e: EstadoLibreta, s: SitioLibretaOrden, a: AireOrden, medidor: TextMeasurer) {
        val U = s.U
        val t = s.tapa
        val f = formas(s, e.hojas)
        val ab = e.abierto.coerceIn(0f, 1f)
        // La sombra del libro: cerca y honda en la tabla del atril, en la que se recuesta; arriba, en el muro, que está lejos,
        // más corrida y más suave. De día, abajo a la derecha; de noche, a la derecha (la vela, a la izquierda).
        val d = if (a.oscuro) Offset(8f * U, 2.5f * U) else Offset(5f * U, 5f * U)
        val tb = s.tablero
        clipRect(0f, tb.top, size.width, size.height) { translate(d.x, d.y) { drawPath(f.silueta, a.sombra(if (a.oscuro) 0.45f else 0.34f)) } }
        clipRect(0f, 0f, size.width, tb.top) { translate(d.x * 2.2f, d.y * 1.6f) { drawPath(f.silueta, a.sombra(if (a.oscuro) 0.22f else 0.16f)) } }
        contratapa(s, a, f)
        bloque(s, a, f)
        lamina(s, a, f)
        lomo(s, a, f)
        if (ab > 0.01f) primeraLamina(s, a, f)
        val sx = 1f - 0.93f * ab
        scale(sx, 1f, Offset(t.left, t.center.y)) { tapa(e, s, a, f, medidor) }
        if (ab > 0.01f) drawRect(a.sombra(0.4f * ab), Offset(t.left + t.width * sx, t.top), Size(9f * U, t.height))
        else broches(s, a, f)
        liston(s, a)
        cadena(s, a, f)
        cintas(e, s, a)
    }

    /** La contratapa: su cara de dentro (se ve en las cejas), su canto de arriba, a la luz, y el de la derecha. */
    private fun DrawScope.contratapa(s: SitioLibretaOrden, a: AireOrden, f: FormasCodiceOrden) {
        val ar = s.punto(0.6f, 0f, s.hondo); val de = s.punto(1f, 0.5f, s.hondo)
        drawPath(f.atrasCara, s.en(a, P.PAVON_HONDO, ar, -0.12f, 0.4f))
        drawPath(f.atrasArriba, s.en(a, P.ACERO_MEDIO, ar, 0.1f, 0.6f))
        drawPath(f.atrasDerecha, s.en(a, P.PAVON_HONDO, de, -0.12f, 0.3f))
        if (a.oscuro) drawPath(f.atrasDerecha, P.GUARDIA.copy(alpha = 0.4f * s.kFrio(de)))
    }

    /**
     * El bloque de las láminas: la cabeza, de cara a la luz (de noche, a la vela), y el canto de delante, a la derecha (de día,
     * en su sombra teñida; de noche, el plano frío de la guardia), con las rayas de las hojas (alguna azul, de plano) y la sombra
     * de las cejas de la tapa de delante.
     */
    private fun DrawScope.bloque(s: SitioLibretaOrden, a: AireOrden, f: FormasCodiceOrden) {
        val u = density
        val U = s.U
        val i0 = s.punto(0f, 0f, s.tabla); val i1 = s.punto(1f, 0f, s.hondo)
        drawPath(f.cabeza, Brush.linearGradient(listOf(s.en(a, P.PAPEL, i0, 0.12f, 0.6f), s.en(a, P.PAPEL, i1, 0.02f, 0.55f)), start = i0, end = i1))
        drawPath(f.rayasCabeza, s.en(a, P.LONA, i0, -0.2f).copy(alpha = 0.6f), style = Stroke(0.6f * u))
        drawPath(f.azulesCabeza, s.en(a, P.AZUL_PLANO, i0).copy(alpha = 0.75f), style = Stroke(0.9f * u))
        val c0 = s.punto(1f, 0.1f, s.tabla); val c1 = s.punto(1f, 0.95f, s.tabla)
        drawPath(f.canto, Brush.verticalGradient(listOf(s.en(a, P.PAPEL, c0, -0.14f, 0.35f), s.en(a, P.PAPEL, c1, -0.3f, 0.25f)), c0.y, c1.y))
        if (a.oscuro) drawPath(f.canto, P.GUARDIA.copy(alpha = 0.45f * s.kFrio(c0)))
        else drawPath(f.canto, P.SOMBRA_FRIA.copy(alpha = 0.22f))
        drawPath(f.rayasCanto, s.en(a, P.LONA, c0, -0.35f).copy(alpha = 0.55f), style = Stroke(0.6f * u))
        drawPath(f.azulesCanto, s.en(a, P.AZUL_PLANO, c0, -0.1f).copy(alpha = 0.7f), style = Stroke(0.9f * u))
        drawPath(f.cejas, a.sombra(0.45f), style = Stroke(1.5f * U))
    }

    /** La lámina azul de plano que sale de entre las hojas de la cabeza: delgada, doblada a lo largo, con su oreja y su trazo. */
    private fun DrawScope.lamina(s: SitioLibretaOrden, a: AireOrden, f: FormasCodiceOrden) {
        val u = density
        val pl = f.laminaCentro
        val k = s.k(a, pl); val fr = s.fr(a, pl)
        drawPath(f.laminaSombra, a.sombra(0.28f))
        drawPath(f.lamina, s.en(a, P.AZUL_PLANO, pl, 0.06f, 0.6f))
        drawPath(f.laminaMitad, a.sombra(0.16f))
        drawLine(a.destello(0.4f, k, fr), f.laminaDoblez.first, f.laminaDoblez.second, 0.7f * u)
        drawPath(f.laminaTrazo, a.luz(P.TRAZO, k, fr).copy(alpha = 0.85f), style = Stroke(0.6f * u))
        drawPath(f.oreja, s.en(a, mezcla(P.AZUL_PLANO, P.TRAZO, 0.35f), pl, 0.1f, 0.6f))
        drawLine(a.destello(0.55f, k, fr), f.laminaArriba.first, f.laminaArriba.second, 0.8f * u)
        drawLine(a.sombra(0.55f), f.laminaBase.first, f.laminaBase.second, 0.9f * u)
        if (a.oscuro) drawLine(P.GUARDIA.copy(alpha = 0.55f * s.kFrio(pl)), f.laminaCanto.first, f.laminaCanto.second, 0.9f * u)
    }

    /** El lomo redondo de cuero carmesí que asoma a la izquierda: su luz (la luminaria o la vela), los nervios y la cofia. */
    private fun DrawScope.lomo(s: SitioLibretaOrden, a: AireOrden, f: FormasCodiceOrden) {
        val u = density
        val U = s.U
        val pm = s.punto(0f, 0.5f)
        val c = s.en(a, P.GRANA, pm, 0f, 0.5f)
        val claro = if (a.oscuro) mezcla(c, P.LLAMA, 0.55f * s.kVela(pm)) else mezcla(c, P.GRANA_LUZ, 0.55f)
        drawPath(f.lomoLado, Brush.horizontalGradient(listOf(claro, c, mezcla(c, P.NOCHE, 0.4f)), f.lomoIzq.x, pm.x))
        if (a.oscuro) drawPath(f.lomoLado, Brush.radialGradient(listOf(P.LLAMA.copy(alpha = 0.3f), P.LLAMA.copy(alpha = 0f)), s.llama, 110f * U))
        drawPath(f.nerviosSombra, a.sombra(0.5f), style = Stroke(1.2f * u))
        drawPath(f.nervios, mezcla(c, claro, 0.5f), style = Stroke(2.2f * U, cap = StrokeCap.Round))
        drawPath(f.nerviosLuz, mezcla(c, if (a.oscuro) P.LLAMA else P.LUZ_FRIA, if (a.oscuro) 0.55f * s.kVela(pm) else 0.45f), style = Stroke(0.8f * u))
        drawPath(f.cofia, s.en(a, P.GRANA, f.lomoIzq, 0.14f, 0.6f))
        drawPath(f.cofiaBorde, mezcla(claro, if (a.oscuro) P.LLAMA else P.LUZ_FRIA, 0.3f), style = Stroke(1f * u))
        drawLine(if (a.oscuro) a.filo(0.8f * s.kVela(pm)) else a.destello(0.35f, 0f), f.lomoIzq + Offset(0.5f * u, 1f * U), f.lomoIzqAbajo + Offset(0.5f * u, -3f * U), 1.2f * u)
    }

    /**
     * La tapa de delante: sus cantos (el de arriba, de cara a la luminaria, con su filo de luz; el de la derecha, en sombra o, de
     * noche, frío), la chapa con su luz, la pátina y el roce, el campo rehundido con sus biseles, la media piel con el cajo y el
     * filete, la orla, las cantoneras y la cartela con su texto.
     */
    private fun DrawScope.tapa(e: EstadoLibreta, s: SitioLibretaOrden, a: AireOrden, f: FormasCodiceOrden, medidor: TextMeasurer) {
        val u = density
        val U = s.U
        val t = s.tapa
        val ar = s.punto(0.5f, 0f); val de = s.punto(1f, 0.5f)
        drawPath(f.tablaArriba, s.en(a, P.ACERO_CLARO, ar, 0.12f, 0.7f))
        drawPath(f.tablaPielArriba, s.en(a, P.GRANA, ar, 0.18f, 0.6f))
        drawPath(f.tablaDerecha, s.en(a, P.ACERO_HONDO, de, -0.05f, 0.3f))
        if (a.oscuro) drawPath(f.tablaDerecha, P.GUARDIA.copy(alpha = 0.55f * s.kFrio(de)))
        val k0 = s.k(a, t.topLeft); val f1 = s.fr(a, Offset(t.right, t.top))
        drawPath(f.cara, Brush.linearGradient(
            listOf(s.en(a, P.PAVON, t.topLeft, 0.16f, 0.6f), s.en(a, P.PAVON, Offset(t.left + t.width * 0.35f, t.center.y), 0.02f, 0.5f),
                s.en(a, P.PAVON, Offset(t.right, t.center.y), -0.08f, 0.4f), s.en(a, P.PAVON, t.bottomRight, -0.2f, 0.3f)),
            start = t.topLeft, end = Offset(t.right, t.bottom)))
        drawPath(f.patina, a.sombra(0.08f))
        drawPath(f.roce, a.destello(0.16f, s.k(a, t.center), s.fr(a, t.center)), style = Stroke(1.2f * u, cap = StrokeCap.Round))
        // De noche, el charco de la vela en la mitad izquierda de la tapa y el frío de la guardia en la derecha, de arriba.
        if (a.oscuro) {
            drawPath(f.cara, Brush.radialGradient(listOf(P.LLAMA.copy(alpha = 0.3f), P.LLAMA.copy(alpha = 0.1f), P.LLAMA.copy(alpha = 0f)), s.llama, 150f * U))
            drawPath(f.cara, Brush.radialGradient(listOf(P.GUARDIA.copy(alpha = 0.26f), P.GUARDIA.copy(alpha = 0f)), s.lampara, 120f * U))
        }
        // El filete gofrado y el campo rehundido.
        translate(0.7f * u, 0.7f * u) { drawPath(f.gofrado, a.destello(0.3f, s.k(a, t.center), s.fr(a, t.center)), style = Stroke(0.8f * u)) }
        drawPath(f.gofrado, a.sombra(0.5f), style = Stroke(0.8f * u))
        drawPath(f.campo, a.sombra(0.1f))
        drawPath(f.biselSombra, a.sombra(0.42f))
        drawPath(f.biselLuz, a.destello(0.32f, s.k(a, t.center), s.fr(a, t.center)))
        // La media piel del lomo: el cuero carmesí que dobla sobre la tapa, el cajo y el filete de latón gofrado.
        val p0 = s.punto(0f, 0.5f); val p1 = s.punto(f.piel, 0.5f)
        val cuero = s.en(a, P.GRANA, p0, 0f, 0.5f)
        val claro = if (a.oscuro) mezcla(cuero, P.LLAMA, 0.45f * s.kVela(p0)) else mezcla(cuero, P.GRANA_LUZ, 0.45f)
        drawPath(f.pielCara, Brush.horizontalGradient(0f to mezcla(cuero, P.NOCHE, 0.25f), 0.3f to claro, 0.6f to cuero, 1f to mezcla(cuero, P.NOCHE, 0.12f), startX = p0.x, endX = p1.x))
        val cj0 = s.punto(0.045f, 0.01f); val cj1 = s.punto(0.045f, 0.99f)
        drawLine(a.sombra(0.55f), cj0, cj1, 1.2f * U)
        drawLine(mezcla(claro, if (a.oscuro) P.LLAMA else P.LUZ_FRIA, 0.3f), cj0 + Offset(1.1f * U, 0f), cj1 + Offset(1.1f * U, 0f), 0.7f * u)
        val fl0 = s.punto(f.piel - 0.018f, 0.015f); val fl1 = s.punto(f.piel - 0.018f, 0.985f)
        drawLine(s.en(a, P.LATON, fl0, 0.1f, 0.6f).copy(alpha = 0.8f), fl0, fl1, 0.7f * u)
        // El canto de la chapa: a la luz arriba y a la izquierda (sobre la piel), en sombra abajo y a la derecha.
        val c00 = s.punto(f.piel, 0f); val c10 = s.punto(1f, 0f); val c01 = s.punto(f.piel, 1f); val c11 = s.punto(1f, 1f)
        drawLine(a.sombra(0.4f), c00 + Offset(-1f * U, 1f * U), c01 + Offset(-1f * U, -0.5f * U), 1.4f * u)
        drawLine(a.destello(0.6f, k0, f1), c00 + Offset(0.6f * u, 0.6f * u), c10 + Offset(-2f * U, 0.6f * u), 1.3f * u)
        drawLine(a.destello(0.55f, k0, 0f), c00 + Offset(0.6f * u, 1f * U), c01 + Offset(0.6f * u, -1f * U), 1.3f * u)
        drawLine(a.sombra(0.55f), c01 + Offset(0f, -0.7f * u), c11 + Offset(-2f * U, -0.7f * u), 1.4f * u)
        drawLine(a.sombra(0.5f), c10 + Offset(-0.7f * u, 2f * U), c11 + Offset(-0.7f * u, -2f * U), 1.4f * u)
        // La orla de remaches.
        translate(0.8f * U, 0.9f * U) { drawPath(f.orla, a.sombra(0.45f)) }
        drawPath(f.orla, s.pincel(a, P.ACERO_MEDIO, t, 0.05f, 0.5f))
        if (a.oscuro) drawPath(f.orlaBrillo, s.pincel(a, P.DESTELLO, t, 0.1f)) else drawPath(f.orlaBrillo, a.destello(0.7f, 0f))
        // Las cantoneras de latón, con su remache.
        translate(1f * U, 1.2f * U) { drawPath(f.cantoneras, a.sombra(0.4f)) }
        drawPath(f.cantoneras, s.pincel(a, P.LATON, t, 0.05f, 0.6f))
        drawPath(f.cantoneras, s.pincel(a, P.LATON_HONDO, t, 0f), style = Stroke(0.8f * u))
        translate(0.8f * U, 0.9f * U) { drawPath(f.cantRemaches, a.sombra(0.4f)) }
        drawPath(f.cantRemaches, s.pincel(a, P.LATON_HONDO, t, 0.2f))
        drawPath(f.cantBrillo, a.brillo(0.7f, 1f).copy(alpha = if (a.oscuro) 0.5f else 0.75f))
        cartela(e, s, a, f, medidor)
        // De noche, el filo cálido del canto de arriba (hacia la vela) y el frío de la guardia en el de la derecha.
        if (a.oscuro) {
            drawLine(a.filo(0.6f * s.kVela(c00)), c00 + Offset(0f, 0.6f * u), s.punto(0.55f, 0f) + Offset(0f, 0.6f * u), 1.3f * u)
            drawLine(P.GUARDIA.copy(alpha = 0.6f * s.kFrio(c10)), c10 + Offset(-0.7f * u, 3f * U), c11 + Offset(-0.7f * u, -10f * U), 1.3f * u)
        }
    }

    /** Los dos broches: la placa de enganche en la cara, la correa de acero que abraza el canto y su uña con el pasador. */
    private fun DrawScope.broches(s: SitioLibretaOrden, a: AireOrden, f: FormasCodiceOrden) {
        val u = density
        val U = s.U
        val de = s.punto(1f, 0.5f)
        val k = s.k(a, de); val fr = s.fr(a, de)
        f.enganches.forEach { r ->
            drawRect(a.sombra(0.4f), r.topLeft + Offset(1f * U, 1.2f * U), r.size)
            drawRect(s.pincel(a, P.LATON, r, 0.05f, 0.5f), r.topLeft, r.size)
            drawRect(a.brillo(0.5f, k), r.topLeft, Size(r.width, 0.8f * u))
        }
        translate(1f * U, 1.4f * U) { drawPath(f.correasCara, a.sombra(0.45f)) }
        drawPath(f.correasCanto, s.en(a, P.ACERO_MEDIO, de, -0.18f, 0.3f))
        if (a.oscuro) drawPath(f.correasCanto, P.GUARDIA.copy(alpha = 0.5f * s.kFrio(de)))
        drawPath(f.correasCara, s.pincel(a, P.ACERO_MEDIO, s.tapa, 0.08f, 0.5f))
        drawPath(f.correasLuz, a.destello(0.55f, k, fr), style = Stroke(0.9f * u))
        drawPath(f.correasSombra, a.sombra(0.45f), style = Stroke(0.9f * u))
        f.pasadores.forEach { p -> roblonOrden(p, 1.6f * U, a, k, P.LATON_HONDO, fr) }
    }

    /**
     * La cartela ochavada de latón con el nombre arriba y la cuenta abajo, en dos renglones (corta por « · »), separados por una
     * raya grabada. El campo, liso: de día, el latón viejo de las placas con la luz de la luminaria; de noche, encendido por la
     * vela (más claro del lado de la vela), siempre claro de más para que la tinta honda dé más de 4.5 a 1.
     */
    private fun DrawScope.cartela(e: EstadoLibreta, s: SitioLibretaOrden, a: AireOrden, f: FormasCodiceOrden, medidor: TextMeasurer) {
        val u = density
        val U = s.U
        val c = f.cartela
        val k = s.k(a, c.center)
        translate(1.2f * U, 1.6f * U) { drawPath(f.ocho, a.sombra(0.5f)) }
        val campo = if (a.oscuro) Brush.horizontalGradient(listOf(P.PLACA_VELA, mezcla(P.PLACA_VELA, P.PLACA_NOCHE, 0.5f)), c.left, c.right)
        else s.pincel(a, P.LATON_PLACA, c, 0.04f, 0.5f)
        drawPath(f.ocho, campo)
        drawPath(f.ocho, if (a.oscuro) SolidLaton.hondoNoche else s.en(a, P.LATON_HONDO, c.center), style = Stroke(2f * U))
        translate(-0.8f * u, -0.8f * u) { drawPath(f.ocho, a.brillo(0.45f, maxOf(k, 0.6f)), style = Stroke(0.8f * u)) }
        listOf(c.left + 4f * U, c.right - 4f * U).forEach { x -> roblonOrden(Offset(x, c.top + 24f * U), 1.4f * U, a, maxOf(k, 0.5f), P.LATON_HONDO, 0f) }
        val tinta = a.tinta()
        val linea = c.top + 24f * U
        drawLine(tinta.copy(alpha = 0.55f), Offset(c.left + 12f * U, linea), Offset(c.right - 12f * U, linea), 0.8f * u)
        textoEn(medidor, e.nombre, Rect(c.left + 5f * U, c.top + 3.5f * U, c.right - 5f * U, linea - 1.5f * U), P.LETRA, tinta, 13f, peso = FontWeight.SemiBold, minimo = 8f)
        val partes = e.cuenta.split(" · ", limit = 2)
        if (partes.size == 2) {
            textoEn(medidor, partes[0], Rect(c.left + 8f * U, linea + 1.5f * U, c.right - 8f * U, linea + 12.5f * U), P.LETRA, tinta, 9.5f, minimo = 6.5f)
            textoEn(medidor, partes[1], Rect(c.left + 8f * U, linea + 12f * U, c.right - 8f * U, c.bottom - 2f * U), P.LETRA, tinta, 9.5f, minimo = 6.5f)
        } else textoEn(medidor, e.cuenta, Rect(c.left + 8f * U, linea + 2f * U, c.right - 8f * U, c.bottom - 3f * U), P.LETRA, tinta, 9.5f, minimo = 6.5f)
    }

    private object SolidLaton {
        val hondoNoche = mezcla(P.LATON_HONDO, P.PLACA_NOCHE, 0.35f)
    }

    /** La primera lámina, que se ve al abrir la tapa: el papel con el plano a tinta azul (un arco apuntado acotado y su cajetín). */
    private fun DrawScope.primeraLamina(s: SitioLibretaOrden, a: AireOrden, f: FormasCodiceOrden) {
        val u = density
        val U = s.U
        val t = s.tapa
        val r = Rect(t.left + 3f * U, t.top + f.cy * t.height, t.right - s.ceja - 1f * U, t.bottom - 1.5f * U)
        clipPath(f.cara) { drawRect(s.pincel(a, P.PAPEL, r, 0.08f, 0.6f), r.topLeft, r.size) }
        val tinta = s.en(a, P.AZUL_PLANO, r.center).copy(alpha = 0.8f)
        drawRect(tinta, Offset(r.left + 10f * U, r.top + 8f * U), Size(r.width - 20f * U, r.height - 16f * U), style = Stroke(0.9f * u))
        val arco = Rect(r.center.x - 24f * U, r.top + 22f * U, r.center.x + 24f * U, r.bottom - 34f * U)
        drawPath(arcoApuntado(arco, 38f * U), tinta, style = Stroke(1f * u))
        drawLine(tinta, Offset(arco.left - 8f * U, arco.top), Offset(arco.left - 8f * U, arco.bottom), 0.6f * u)
        drawLine(tinta, Offset(arco.left - 11f * U, arco.top), Offset(arco.left - 5f * U, arco.top), 0.6f * u)
        drawLine(tinta, Offset(arco.left - 11f * U, arco.bottom), Offset(arco.left - 5f * U, arco.bottom), 0.6f * u)
        drawLine(tinta, Offset(arco.left, arco.bottom + 6f * U), Offset(arco.right, arco.bottom + 6f * U), 0.6f * u)
        drawRect(tinta, Offset(r.right - 46f * U, r.bottom - 22f * U), Size(34f * U, 13f * U), style = Stroke(0.8f * u))
        drawLine(tinta, Offset(r.right - 46f * U, r.bottom - 15f * U), Offset(r.right - 12f * U, r.bottom - 15f * U), 0.6f * u)
    }

    /** El listón de latón del atril, por delante del pie del códice, con sus dos rosetas y la argolla de la cadena en la punta. */
    private fun DrawScope.liston(s: SitioLibretaOrden, a: AireOrden) {
        val u = density
        val U = s.U
        val b = s.barra
        drawRect(a.sombra(0.45f), Offset(b.left + 1.4f * U, b.top + 2f * U), b.size)
        drawRect(s.pincel(a, P.LATON, b, 0f, 0.6f), b.topLeft, b.size)
        drawRect(a.brillo(0.6f, s.k(a, b.topLeft)), Offset(b.left, b.top + 0.6f * u), Size(b.width, 1f * u))
        drawRect(s.pincel(a, P.LATON_HONDO, b, 0f), Offset(b.left, b.bottom - 2.2f * U), Size(b.width, 2.2f * U))
        listOf(b.left + 9f * U, b.right - 9f * U).forEach { x ->
            roblonOrden(Offset(x, b.center.y - 0.6f * U), 2f * U, a, s.k(a, Offset(x, b.center.y)), P.LATON, s.fr(a, Offset(x, b.center.y)))
        }
        // La argolla, colgada del ojo de la punta.
        val ar = Offset(b.left + 3f * U, b.bottom + 3f * U)
        drawCircle(a.sombra(0.4f), 3f * U, ar + Offset(0.8f * U, 1f * U), style = Stroke(1.3f * U))
        drawCircle(s.en(a, P.ACERO_MEDIO, ar, 0.1f), 3f * U, ar, style = Stroke(1.3f * U))
        drawArc(a.destello(0.6f, s.k(a, ar), s.fr(a, ar)), 190f, 90f, false, Offset(ar.x - 3f * U, ar.y - 3f * U), Size(6f * U, 6f * U), style = Stroke(0.6f * u))
    }

    /** La cadena de la grapa a la argolla: la grapa en el pie de la tapa y los eslabones de cara y de canto, alternados. */
    private fun DrawScope.cadena(s: SitioLibretaOrden, a: AireOrden, f: FormasCodiceOrden) {
        val u = density
        val U = s.U
        val g = f.grapa
        drawRect(s.en(a, P.LATON_HONDO, g, 0.1f), Offset(g.x - 2f * U, g.y - 3f * U), Size(4f * U, 6f * U))
        drawRect(a.brillo(0.5f, s.k(a, g)), Offset(g.x - 2f * U, g.y - 3f * U), Size(1f * u, 6f * U))
        val c = Offset((f.grapa.x + f.argolla.x) / 2f, (f.grapa.y + f.argolla.y) / 2f + 6f * U)
        val acero = s.en(a, P.ACERO_MEDIO, c, 0.1f, 0.6f)
        translate(1f * U, 1.3f * U) {
            drawPath(f.caras, a.sombra(0.4f), style = Stroke(1.2f * U))
            drawPath(f.cantos, a.sombra(0.4f), style = Stroke(1.6f * U, cap = StrokeCap.Round))
        }
        drawPath(f.caras, acero, style = Stroke(1.2f * U))
        drawPath(f.cantos, acero, style = Stroke(1.6f * U, cap = StrokeCap.Round))
        drawPath(f.cantosBrillo, a.destello(0.6f, s.k(a, c), s.fr(a, c)), style = Stroke(0.6f * u))
        if (a.oscuro) drawPath(f.caras, a.filo(0.45f * s.kVela(c)), style = Stroke(0.5f * u))
    }

    /** Las cintas de registro, que salen del pie del códice y cuelgan por delante del listón: más cuantas más láminas (hasta cuatro). */
    private fun DrawScope.cintas(e: EstadoLibreta, s: SitioLibretaOrden, a: AireOrden) {
        val u = density
        val U = s.U
        val t = s.tapa
        val n = (1 + e.hojas / 40).coerceAtMost(4)
        for (j in 0 until n) {
            val x = t.left + t.width * (0.3f + 0.16f * j) + (azar(1201, j) - 0.5f) * 6f * U
            val largo = (14f + 9f * azar(1202, j) + 3f * j) * U
            val y0 = s.barra.top - 1f * U
            val y1 = y0 + largo
            val ancho = 3.6f * U
            val dx = (azar(1203, j) - 0.4f) * 4f * U
            val cinta = Path().apply {
                moveTo(x, y0); lineTo(x + ancho, y0)
                quadraticTo(x + ancho + 0.5f * U, (y0 + y1) / 2f, x + ancho + dx, y1)
                lineTo(x + ancho / 2f + dx, y1 - 2.4f * U); lineTo(x + dx, y1)
                quadraticTo(x - 0.5f * U, (y0 + y1) / 2f, x, y0)
                close()
            }
            val col = s.en(a, CINTAS[j % CINTAS.size], Offset(x, (y0 + y1) / 2f), 0f, 0.5f)
            translate(1.2f * U, 1f * U) { drawPath(cinta, a.sombra(0.35f)) }
            drawPath(cinta, col)
            drawLine(mezcla(col, if (a.oscuro) P.LLAMA else P.LUZ_FRIA, if (a.oscuro) 0.3f * s.kVela(Offset(x, y0)) else 0.3f), Offset(x + 0.6f * u, y0), Offset(x + 0.6f * u + dx * 0.5f, y1 - 3f * U), 0.8f * u)
            drawRect(a.sombra(0.35f), Offset(x, y0), Size(ancho, 2.2f * U))
        }
    }
}
