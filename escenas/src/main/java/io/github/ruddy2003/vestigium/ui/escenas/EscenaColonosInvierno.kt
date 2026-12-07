package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.EscenaColonos.Senal
import io.github.ruddy2003.vestigium.ui.escenas.PiezasColonos.lerpO
import io.github.ruddy2003.vestigium.ui.escenas.PuebloColonos.Cual
import io.github.ruddy2003.vestigium.ui.escenas.SitioColonos.H
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ALTO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.grano
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.tiempoQuieto
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.tiempoVivo
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.Semilla
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * El invierno de El Remanso, el mal tiempo y lo último de la parte quieta.
 *
 * - **El encierro** ([encierro]): «más de tres semanas tapados por la ventisca», «la nieve hasta las ventanas». No es el
 *   verano con blanco encima: el suelo del pueblo desaparece bajo un campo de nieve (de 0.7 m en lo alto del altillo,
 *   donde el viento la barre, a 1.1 m abajo, [hondura]), que entierra el pie del muro; **las casas son lomas**, con la
 *   nieve amontonada contra las paredes hasta media ventana y un techo de nieve gruesa y redonda, y de cada una sale «un
 *   hilo de humo»; **los pasillos** son zanjas azules de puerta en puerta, a la plaza y al portón; el poste y la antena
 *   salen de la nieve; las trojes, el carro y el pozo son lomas, y de la cerca solo asoman las puntas. En el primer
 *   plano, **la puerta de Ruth despejada** ([nieveDeLaPuerta]): un hoyo cavado con la pala, de paredes cortadas, con la
 *   boca de su pasillo hacia la plaza, la nieve contra la pared y la pala de lámina clavada junto a la boca.
 * - **El camino al arroyo** (`abren_camino`): la zanja de la plaza al portón abierto ([caminoAlArroyo]).
 * - **La niebla por capas** ([nieblaEntre]), como en Tierras Antiguas: un banco entre cada plano (detrás del llano, del
 *   muro, del pueblo y de la milpa), más espeso cuanto más lejos.
 * - **La lluvia y la nieve que caen**, el chorro del bajante con lluvia y la nieve que el viento levanta, en la parte viva.
 * - **El grano**, al final.
 */
internal object InviernoColonos {
    private val C = ColorColonos

    /** La plaza del encierro: donde se juntan los pasillos. */
    private val PLAZA = Offset(7.6f, 2.9f)
    /** La calle del pueblo, entre la casa azul y la nueva (en el mundo). */
    private val CALLE: Offset = SitioColonos.mundo(6.6f, 12.6f)
    private val CALLE_ESTE: Offset = SitioColonos.mundo(11.9f, 9.4f)

    /** Lo hondo de la nieve del encierro en (e, n), en metros. */
    fun hondura(e: Float, n: Float): Float = 0.7f + 0.4f * ((SitioColonos.hondo(e, n) - 4f) / 10f).coerceIn(0f, 1f)

    /** El color de la superficie de la nieve a la altura [y] del lienzo: lejos, más fría y con bruma; cerca, más blanca. */
    private fun superficie(v: VistaColonos, y: Float): Color {
        val arriba = v.luzDe(V3(0f, 1f, 0f))
        val lejos = v.p.por(lerp(C.NIEVE, C.NIEVE_SOMBRA, 0.2f), arriba, 0.12f)
        return lerp(lejos, v.p.por(C.NIEVE, arriba, 0f), ((y - 135f) / (ALTO - 135f)).coerceIn(0f, 1f))
    }

    /** Un contorno cerrado con las esquinas redondas: cada esquina, una curva entre los medios de sus dos lados. */
    private fun redondo(p: List<Offset>): Path = Path().apply {
        val n = p.size
        fun medio(i: Int) = lerpO(p[(i + n) % n], p[(i + 1) % n], 0.5f)
        val inicio = medio(n - 1); moveTo(inicio.x, inicio.y)
        for (i in 0 until n) {
            val a = medio(i - 1); val c = p[i]; val b = medio(i)
            cubicTo(a.x + (c.x - a.x) * 0.66f, a.y + (c.y - a.y) * 0.66f, b.x + (c.x - b.x) * 0.66f, b.y + (c.y - b.y) * 0.66f, b.x, b.y)
        }
        close()
    }

    // ---------------------------------------------------------------- El encierro: el campo y lo enterrado

    /** El pueblo enterrado, de lo lejano a lo cercano: el campo de nieve, las casas como lomas, los pasillos, lo que asoma. */
    fun DrawScope.encierro(v: VistaColonos) {
        campo(v)
        val cosas = ArrayList<Pair<Float, () -> Unit>>()
        for (c in PuebloColonos.hoy(v.m)) {
            cosas += c.caja.hondo to { enterrada(v, c) }
            if (c.cual == Cual.RADIO) cosas += c.caja.hondo - 0.01f to { with(PuebloColonos) { antena(v, hondura(SitioColonos.ANTENA.x, SitioColonos.ANTENA.z)) } }
        }
        val pp = SitioColonos.POSTE
        cosas += SitioColonos.hondo(pp.x, pp.z) to { with(PlazaColonos) { poste(v, hondura(pp.x, pp.z)) } }
        for (tj in listOf(MilpaColonos.TROJE1)) cosas += tj.hondo to { with(MilpaColonos) { troje(v, tj) }; ventisquero(v, tj, null); loma(v, tj) }
        for (i in 0 until 11) {
            val a0 = i * MilpaColonos.LARGO / 11f; val a1 = (i + 1) * MilpaColonos.LARGO / 11f; val q = MilpaColonos.w((a0 + a1) / 2f, 0f)
            cosas += SitioColonos.hondo(q.x, q.y) to { cercaEnterrada(v, a0, a1) }
        }
        for ((q, tam) in lomitas(v)) cosas += SitioColonos.hondo(q.x, q.y) to { lomita(v, q, tam) }
        for (z in pasillos(v)) cosas += z.hondo to { cavado(v, z) }
        cosas += SitioColonos.hondo(PLAZA.x, PLAZA.y) + 0.5f to { cavado(v, plaza()) }
        for ((_, pinta) in cosas.sortedByDescending { it.first }) pinta()
    }

    /** El campo de nieve: del pie del muro (enterrado, con su ventisquero) para abajo, con los rizos del viento. */
    private fun DrawScope.campo(v: VistaColonos) {
        val az = SitioColonos.fijo("campo de nieve")
        val norte = (0..10).map { i -> Offset(SitioColonos.MURO_OESTE + (SitioColonos.MURO_E - SitioColonos.MURO_OESTE) * i / 10f, SitioColonos.MURO_N - 0.3f) }
        val este = (1..34).map { i -> val n = SitioColonos.MURO_N + (SitioColonos.MURO_SUR - SitioColonos.MURO_N) * i / 34f; Offset(SitioColonos.esteEn(n) - 0.3f, n) }
        val borde = (norte + este).map { SitioColonos.sp(it.x, it.y, 1.35f + az.entre(-0.12f, 0.12f)) }
        val forma = poligono(borde + listOf(Offset(borde.last().x + 40f, ALTO + 10f), Offset(borde.first().x - 40f, ALTO + 10f)))
        drawPath(forma, Brush.verticalGradient(listOf(superficie(v, 135f), superficie(v, 200f), superficie(v, ALTO)), startY = 125f, endY = ALTO))
        clipPath(forma) { rizos(v) }
        // El ventisquero contra la cara de dentro del muro: una lengua azul.
        drawPath(PiezasColonos.linea(borde.map { it + Offset(0f, 1.2f) }), lerp(superficie(v, 135f), C.NIEVE_SOMBRA, 0.5f).copy(alpha = 0.55f), style = Stroke(2.2f))
        drawPath(PiezasColonos.linea(borde), lerp(superficie(v, 135f), Color.White, 0.3f).copy(alpha = 0.6f), style = Stroke(0.7f))
    }

    /** Los rizos que el viento deja en la nieve: rayas cortas y curvas, una azul y una clara, más juntas lejos. */
    private fun DrawScope.rizos(v: VistaColonos) {
        val az = SitioColonos.fijo("rizos")
        val clara = v.p.por(C.NIEVE, 0.9f, 0f).copy(alpha = 0.55f); val azul = v.p.por(C.NIEVE_SOMBRA, -0.2f, 0.05f).copy(alpha = 0.3f)
        repeat(110) {
            val e = az.entre(2f, 26f); val n = az.entre(-7f, 26f); val l = az.entre(0.6f, 1.8f)
            val k = SitioColonos.k(e, n); val q = SitioColonos.s(e, n, hondura(e, n))
            if (q.y < 118f || q.y > ALTO + 4f) return@repeat
            val w = (0.035f * k).coerceIn(0.35f, 1.8f)
            drawPath(rizo(q, l * k, k), azul, style = Stroke(w))
            drawPath(rizo(q + Offset(0f, -w), l * k * 0.8f, k), clara, style = Stroke(w * 0.7f))
        }
    }

    private fun rizo(q: Offset, l: Float, k: Float): Path = Path().apply {
        moveTo(q.x - l / 2f, q.y)
        cubicTo(q.x - l / 6f, q.y - 0.05f * k, q.x + l / 6f, q.y + 0.04f * k, q.x + l / 2f, q.y - 0.02f * k)
    }

    /** Una casa enterrada: la casa, la nieve contra sus paredes, su techo de nieve y la chimenea que asoma. */
    private fun DrawScope.enterrada(v: VistaColonos, c: PuebloColonos.Casa) {
        with(PuebloColonos) { casa(v, c) }
        ventisquero(v, c.caja, if (c.cual == Cual.GENERADOR) null else c.puerta)
        loma(v, c.caja)
        c.chimenea?.let { with(PuebloColonos) { chimenea(v, c, it) } }
    }

    /** Las caras de una caja: su normal (x, z) y sus dos esquinas, en múltiplos del medio ancho y del medio fondo. */
    private val CARAS = listOf(
        floatArrayOf(0f, -1f, -1f, -1f, 1f, -1f), floatArrayOf(1f, 0f, 1f, -1f, 1f, 1f),
        floatArrayOf(0f, 1f, 1f, 1f, -1f, 1f), floatArrayOf(-1f, 0f, -1f, 1f, -1f, -1f),
    )

    /**
     * La nieve amontonada contra las paredes que se ven de [q]: sube de la nieve de alrededor ([hondura]) un palmo más en
     * medio de cada pared, y tapa lo de abajo; con la mella de la puerta despejada ([puerta], a lo ancho de la cara del sur).
     */
    private fun DrawScope.ventisquero(v: VistaColonos, q: Caja, puerta: Float?) {
        val w = q.ancho / 2f; val f = q.fondo / 2f; val alto = hondura(q.e, q.n)
        val az = SitioColonos.fijo("ventisquero", q.e, q.n)
        for (cara in CARAS) {
            val nx = cara[0]; val nz = cara[1]; if (!q.seVe(nx, nz)) continue
            val arriba = ArrayList<Offset>(); val abajo = ArrayList<Offset>()
            for (i in 0..10) {
                val u = i / 10f
                val x = (cara[2] + (cara[4] - cara[2]) * u) * (w + 0.25f) + nx * 0.06f; val z = (cara[3] + (cara[5] - cara[3]) * u) * (f + 0.25f) + nz * 0.06f
                var h = alto + 0.28f * sin(PI.toFloat() * u) + az.entre(-0.05f, 0.05f)
                if (puerta != null && nz < 0f) { val d = ((abs(x - puerta) - 0.3f) / 0.35f).coerceIn(0f, 1f); h = 0.12f + (h - 0.12f) * d * d * (3f - 2f * d) }
                arriba += q.p(x, h - q.pie, z); abajo += q.p(x, -q.pie, z) + Offset(0f, 1.5f)
            }
            val n = q.normal(nx, 0f, nz); val medio = arriba[5]
            val lomo = lerp(v.pintaLejos(n, medio, q.lejos)(C.NIEVE), superficie(v, medio.y), 0.45f)
            drawPath(redondo(arriba + abajo.reversed()), Brush.verticalGradient(listOf(lomo, superficie(v, abajo[5].y)), startY = arriba.minOf { it.y }, endY = abajo.maxOf { it.y }))
            drawPath(PiezasColonos.linea(arriba), lerp(lomo, Color.White, 0.3f).copy(alpha = 0.5f), style = Stroke(0.6f))
        }
    }

    /** El techo enterrado: la nieve encima, gruesa y redonda, que vuela sobre el alero, con su cara de delante más azul. */
    private fun DrawScope.loma(v: VistaColonos, q: Caja) {
        val vuela = 0.3f; val grueso = 0.45f
        val w = q.ancho / 2f + vuela; val f = q.fondo / 2f + vuela
        val esquinas = listOf(-1f to -1f, 1f to -1f, 1f to 1f, -1f to 1f)
        val bajo = esquinas.map { (x, z) -> q.p(x * w, q.techo(z * f) - 0.08f, z * f) }
        val alto = esquinas.map { (x, z) -> q.p(x * w * 0.9f, q.techo(z * f) + grueso, z * f * 0.9f) }
        val arriba = v.pintaLejos(V3(0f, 1f, 0f), q.p(0f, q.techo(0f), 0f), q.lejos)
        drawPath(redondo(envolvente(bajo + alto)), arriba(C.NIEVE))
        // La cara de la nieve sobre cada alero que se ve, y la cornisa que cuelga.
        for ((i, cara) in CARAS.withIndex()) {
            if (!q.seVe(cara[0], cara[1])) continue
            val a = i; val b = (i + 1) % 4
            val pinta = v.pintaLejos(q.normal(cara[0], 0.3f, cara[1]), lerpO(bajo[a], bajo[b], 0.5f), q.lejos)
            drawPath(redondo(listOf(bajo[a], bajo[b], alto[b], alto[a])), lerp(pinta(C.NIEVE), C.NIEVE_SOMBRA, 0.15f))
            drawLine(lerp(pinta(C.NIEVE), Color.White, 0.2f).copy(alpha = 0.6f), alto[a], alto[b], 0.7f)
        }
    }

    /** Un tramo de la cerca de la milpa enterrado: solo asoman las puntas de los palos y el alambre de arriba. */
    private fun DrawScope.cercaEnterrada(v: VistaColonos, a0: Float, a1: Float) {
        with(MilpaColonos) { cerca(v, a0, a1) }
        val arriba = (0..4).map { i -> val q = MilpaColonos.w(a0 + (a1 - a0) * i / 4f, 0f); SitioColonos.s(q.x, q.y, hondura(q.x, q.y) + 0.12f) }
        val abajo = (0..4).map { i -> val q = MilpaColonos.w(a0 + (a1 - a0) * i / 4f, 0f); SitioColonos.s(q.x, q.y) + Offset(0f, 2f) }
        drawPath(poligono(arriba + abajo.reversed()), superficie(v, arriba[2].y))
        drawPath(PiezasColonos.linea(arriba), lerp(superficie(v, arriba[2].y), C.NIEVE_SOMBRA, 0.35f).copy(alpha = 0.6f), style = Stroke(0.8f))
    }

    /** Las lomas chicas donde la nieve tapa algo: el carro, el barril de la plaza y el pozo, con su ancho y su alto. */
    private fun lomitas(v: VistaColonos): List<Pair<Offset, V3>> = buildList {
        add(Offset(SitioColonos.BARRIL.x, SitioColonos.BARRIL.z) to V3(1.0f, 0.45f, 1.0f))
        if (EscenaColonos.carro(v.m)) add(MilpaColonos.CARRO to V3(2.6f, 0.7f, 1.6f))
        if (EscenaColonos.pozo(v.m)) add(MilpaColonos.POZO to V3(1.4f, 0.4f, 1.4f))
    }

    /** Una loma chica en [q] de [tam] (ancho, alto, fondo): la base en la nieve y una cima redonda, con su lado azul. */
    private fun DrawScope.lomita(v: VistaColonos, q: Offset, tam: V3) {
        val base = hondura(q.x, q.y)
        val pie = (0 until 14).map { i -> val a = i / 14f * 2f * PI.toFloat(); SitioColonos.s(q.x + cos(a) * tam.x / 2f, q.y + sin(a) * tam.z / 2f, base) }
        val cima = (0 until 10).map { i -> val a = i / 10f * 2f * PI.toFloat(); SitioColonos.s(q.x + cos(a) * tam.x * 0.22f, q.y + sin(a) * tam.z * 0.22f, base + tam.y) }
        val forma = redondo(envolvente(pie + cima))
        val arriba = v.pintaLejos(V3(0f, 1f, 0f), cima[0], SitioColonos.lejos(q.x, q.y))
        drawPath(forma, Brush.verticalGradient(listOf(arriba(C.NIEVE), superficie(v, pie[3].y)), startY = cima.minOf { it.y }, endY = pie.maxOf { it.y }))
        // El lado contrario al sol, azul.
        val lado = if (v.p.solALaDerecha) -1f else 1f; val c = SitioColonos.s(q.x, q.y, base + tam.y * 0.4f); val k = SitioColonos.k(q.x, q.y)
        clipPath(forma) { mancha(c + Offset(lado * tam.x * 0.35f * k, 0f), tam.x * 0.4f * k, tam.y * 0.9f * k, C.NIEVE_SOMBRA, 0.35f * v.r.fuerza.coerceIn(0.3f, 1f)) }
    }

    // ---------------------------------------------------------------- Lo cavado: los pasillos y la plaza

    /** Algo cavado en la nieve: su piso (en el mundo), las paredes que lo cierran y la nieve de alrededor, de [alto] metros. */
    private class Cavado(val piso: List<Offset>, val paredes: List<Pair<Offset, Offset>>, val dentro: Offset, val alto: Float) {
        val hondo: Float get() = SitioColonos.hondo(dentro.x, dentro.y)
    }

    /** Los pasillos de hoy: de la boca del hoyo de Ruth a la plaza, de cada puerta a la plaza o al del portón, y al portón. */
    private fun pasillos(v: VistaColonos): List<Cavado> = buildList {
        val ejes = ArrayList<List<Offset>>()
        ejes += listOf(Offset(3.45f, 1.6f), Offset(5.0f, 2.1f), Offset(6.4f, 2.6f), PLAZA)
        ejes += listOf(PLAZA, Offset(11.6f, 4.1f), Offset(14.8f, 5.7f), Offset(17.6f, 6.9f))
        for (c in PuebloColonos.hoy(v.m)) {
            val via = when (c.cual) {
                // Las de atrás bajan por la calle entre la de Gabino y la de la radio; las del este, junto a la radio.
                Cual.COMUN, Cual.AZUL -> listOf(CALLE, PLAZA)
                Cual.NORTE, Cual.NUEVA -> listOf(CALLE_ESTE, PLAZA)
                Cual.RADIO, Cual.GABINO -> listOf(PLAZA)
                Cual.GENERADOR -> emptyList()
            }
            if (via.isNotEmpty()) { val (e, n) = c.caja.en(c.puerta, -c.caja.fondo / 2f - 0.15f); ejes += listOf(Offset(e, n)) + via }
        }
        for (eje in ejes) addAll(zanja(eje, 0.85f) { e, n -> hondura(e, n) })
    }

    /** Una zanja a lo largo de [eje], partida en tramos cortos (para ponerlos en orden con lo demás). */
    private fun zanja(eje: List<Offset>, ancho: Float, alto: (Float, Float) -> Float): List<Cavado> = buildList {
        for (i in 0 until eje.size - 1) {
            val a = eje[i]; val b = eje[i + 1]; val d = b - a; val l = d.getDistance().coerceAtLeast(0.01f)
            val lado = Offset(-d.y / l, d.x / l) * (ancho / 2f); val partes = (l / 2.2f).toInt().coerceAtLeast(1)
            for (j in 0 until partes) {
                val p0 = lerpO(a, b, j / partes.toFloat()); val p1 = lerpO(a, b, (j + 1) / partes.toFloat()); val m = lerpO(p0, p1, 0.5f)
                add(Cavado(listOf(p0 + lado, p1 + lado, p1 - lado, p0 - lado), listOf(p0 + lado to p1 + lado, p0 - lado to p1 - lado), m, alto(m.x, m.y)))
            }
        }
    }

    /** La plaza del encierro: un redondel cavado donde se juntan los pasillos. */
    private fun plaza(): Cavado {
        val borde = (0 until 14).map { i -> val a = i / 14f * 2f * PI.toFloat(); PLAZA + Offset(cos(a) * 1.7f, sin(a) * 1.4f) }
        return Cavado(borde, borde.indices.map { borde[it] to borde[(it + 1) % borde.size] }, PLAZA, hondura(PLAZA.x, PLAZA.y))
    }

    /**
     * Lo cavado, visto desde el escalón: el piso de nieve pisada; las paredes que dan a quien mira, con su luz y su azul; y
     * las que le dan la espalda, tapadas por la nieve de delante (se pintan del color de la superficie, que es lo que se ve).
     */
    private fun DrawScope.cavado(v: VistaColonos, z: Cavado) {
        fun g(p: Offset, y: Float) = SitioColonos.s(p.x, p.y, y)
        val lejos = SitioColonos.lejos(z.dentro.x, z.dentro.y); val piso = 0.1f
        drawPath(poligono(z.piso.map { g(it, piso) }), v.p.por(lerp(C.NIEVE_SOMBRA, C.TIERRA, 0.16f), -0.1f, lejos))
        val tapadas = ArrayList<List<Offset>>()
        for ((a, b) in z.paredes) {
            val m = lerpO(a, b, 0.5f); val d = b - a; var n = Offset(-d.y, d.x); if (n.x * (z.dentro.x - m.x) + n.y * (z.dentro.y - m.y) < 0f) n = -n
            val cara = listOf(g(a, z.alto), g(b, z.alto), g(b, piso), g(a, piso))
            if (n.x * -m.x + n.y * -m.y > 0f) {
                val l = n.getDistance().coerceAtLeast(0.001f); val pinta = v.pintaLejos(V3(n.x / l, 0.1f, n.y / l), cara[3], lejos)
                drawPath(poligono(cara), Brush.verticalGradient(listOf(pinta(C.NIEVE), lerp(pinta(C.NIEVE), C.NIEVE_SOMBRA, 0.45f)), startY = minOf(cara[0].y, cara[1].y), endY = maxOf(cara[2].y, cara[3].y)))
                materiaDeNieve(cara, pinta(C.NIEVE), lerp(pinta(C.NIEVE), C.NIEVE_SOMBRA, 0.6f))
                // El canto redondo (la nieve de arriba que se dobla hacia la cara) y la sombra azul al pie, dentro de la zanja.
                val nn = Offset(n.x / l, n.y / l)
                drawPath(poligono(cara[0], cara[1], g(b - nn * 0.25f, z.alto + 0.03f), g(a - nn * 0.25f, z.alto + 0.03f)), lerp(pinta(C.NIEVE), Color.White, 0.25f).copy(alpha = 0.6f))
                for (f in listOf(0.4f, 0.2f)) drawPath(poligono(cara[3], cara[2], g(b + nn * f, piso), g(a + nn * f, piso)), C.NIEVE_SOMBRA.copy(alpha = 0.16f))
            } else tapadas += cara
        }
        for (cara in tapadas) {
            drawPath(poligono(cara), superficie(v, cara[0].y))
            drawLine(lerp(superficie(v, cara[0].y), C.NIEVE_SOMBRA, 0.4f).copy(alpha = 0.6f), cara[0], cara[1], 0.7f)
        }
    }

    /**
     * La materia de una pared de nieve cortada a pala ([cara]: arriba a, arriba b, abajo b, abajo a): las capas de cada
     * nevada (rayas finas a lo largo), los cortes de la pala (marcas casi verticales, un bloque por palada), la sombra fría
     * bajo la ceja de arriba y el filo de luz de la ceja.
     */
    private fun DrawScope.materiaDeNieve(cara: List<Offset>, clara: Color, fria: Color) {
        val largo = (cara[1] - cara[0]).getDistance(); val alto = maxOf((cara[3] - cara[0]).getDistance(), (cara[2] - cara[1]).getDistance())
        if (alto < 2f) return
        for (f in listOf(0.3f, 0.52f, 0.78f)) drawLine(fria.copy(alpha = 0.22f), lerpO(cara[0], cara[3], f), lerpO(cara[1], cara[2], f), (0.025f * alto).coerceIn(0.35f, 0.9f))
        val cortes = (largo / 11f).toInt().coerceIn(1, 14)
        for (i in 1..cortes) {
            val u = i / (cortes + 1f); val arriba = lerpO(lerpO(cara[0], cara[1], u), lerpO(cara[3], cara[2], u), 0.1f); val abajo = lerpO(lerpO(cara[0], cara[1], u + 0.012f), lerpO(cara[3], cara[2], u + 0.012f), 0.92f)
            drawLine(fria.copy(alpha = 0.16f), arriba, abajo, (0.03f * alto).coerceIn(0.4f, 1.2f))
        }
        drawPath(poligono(cara[0], cara[1], lerpO(cara[1], cara[2], 0.1f), lerpO(cara[0], cara[3], 0.1f)), fria.copy(alpha = 0.3f))
        drawLine(lerp(clara, Color.White, 0.45f).copy(alpha = 0.85f), cara[0], cara[1], (0.035f * alto).coerceIn(0.6f, 1.6f))
    }

    /** `abren_camino`: la zanja de la plaza al portón abierto, en la nieve del suelo (el pueblo ya no está enterrado). */
    fun DrawScope.caminoAlArroyo(v: VistaColonos) {
        if (Senal.CAMINO_AL_ARROYO !in v.senales) return
        val eje = listOf(Offset(5.0f, 2.1f), Offset(6.4f, 2.6f), PLAZA, Offset(11.6f, 4.1f), Offset(14.8f, 5.7f), Offset(17.9f, 7.1f))
        for (z in zanja(eje, 1.1f) { _, _ -> 0.55f }.sortedByDescending { it.hondo }) cavado(v, z)
    }

    // ---------------------------------------------------------------- La puerta de Ruth en el encierro

    /** El borde del hoyo de la puerta (en el mundo, al pie): desde la esquina de la casa, rodeando a quien mira, hasta fuera del cuadro. */
    private val HOYO = listOf(Offset(2.12f, 3.0f), Offset(3.6f, 2.4f), Offset(3.9f, 1.2f), Offset(3.0f, 0.6f), Offset(2.3f, 0.2f), Offset(2.0f, -0.6f))

    /** Dónde se abre la boca del pasillo, entre el segundo y el tercer punto del borde. */
    private const val BOCA0 = 0.22f
    private const val BOCA1 = 0.84f

    /** Una línea quebrada (en el mundo) hecha curva: repartida cada [paso] metros y suavizada, sin mover sus puntas. */
    private fun suave(p: List<Offset>, paso: Float = 0.14f): List<Offset> {
        var q: List<Offset> = buildList {
            for (i in 0 until p.size - 1) { val k = ((p[i + 1] - p[i]).getDistance() / paso).toInt().coerceAtLeast(1); for (j in 0 until k) add(lerpO(p[i], p[i + 1], j / k.toFloat())) }
            add(p.last())
        }
        repeat(24) { q = q.indices.map { i -> if (i == 0 || i == q.size - 1) q[i] else q[i - 1] * 0.25f + q[i] * 0.5f + q[i + 1] * 0.25f } }
        return q
    }

    /** Las dos paredes del hoyo, curvas: de la esquina de la casa a la boca (combada hacia fuera: el hoyo es redondo), y de la boca hasta fuera del cuadro. */
    private val IZQUIERDA: List<Offset> = suave(listOf(HOYO[0], Offset(3.08f, 2.9f), HOYO[1], lerpO(HOYO[1], HOYO[2], BOCA0)))
    private val DERECHA: List<Offset> = suave(listOf(lerpO(HOYO[1], HOYO[2], BOCA1)) + HOYO.drop(2))

    /**
     * La puerta de Ruth en el encierro: el hoyo cavado con su piso de nieve pisada, sus paredes cortadas a pala (con la boca
     * de su pasillo), la nieve contra la pared a los dos lados de la puerta y la pala de lámina clavada junto a la boca.
     */
    fun DrawScope.nieveDeLaPuerta(v: VistaColonos) {
        pisoDelHoyo(v)
        paredCortada(v, IZQUIERDA)
        paredCortada(v, DERECHA)
        contraLaPared(v)
        pala(v, IZQUIERDA[(IZQUIERDA.size * 0.82f).toInt()])
    }

    private fun DrawScope.pisoDelHoyo(v: VistaColonos) {
        val pared = (0..6).map { i -> CasaColonos.q(CasaColonos.ESQUINA * i / 6f, 0f) }
        val borde = (IZQUIERDA + DERECHA).map { SitioColonos.s(it.x, it.y) }
        val forma = poligono(listOf(Offset(-10f, pared[0].y)) + pared + borde + listOf(Offset(ANCHO + 60f, ALTO + 60f), Offset(-10f, ALTO + 60f)))
        val pinta = v.pintaCerca(V3(0f, 1f, 0f), Offset(190f, 250f))
        drawPath(forma, Brush.verticalGradient(listOf(pinta(lerp(C.NIEVE_SOMBRA, C.NIEVE, 0.35f)), pinta(lerp(C.NIEVE, C.TIERRA, 0.12f))), startY = 195f, endY = ALTO))
        // Lo pisado: las raspaduras de la pala en arcos y unas pisadas hacia la boca.
        val az = SitioColonos.fijo("hoyo")
        clipPath(forma) {
            val raspa = pinta(lerp(C.NIEVE_SOMBRA, C.TIERRA, 0.25f)).copy(alpha = 0.35f)
            repeat(9) {
                val c = Offset(az.entre(60f, 300f), az.entre(215f, 285f)); val r = az.entre(14f, 30f)
                drawArc(raspa, 200f, 110f, false, c - Offset(r, r * 0.35f), Size(r * 2f, r * 0.7f), style = Stroke(az.entre(0.8f, 1.6f)))
            }
            // Las pisadas: de la puerta a la boca del pasillo, y las que van y vienen a la pala y a la pared.
            for ((desde, hasta) in listOf(Offset(120f, 262f) to Offset(200f, 205f), Offset(90f, 280f) to Offset(150f, 214f), Offset(160f, 250f) to Offset(255f, 236f))) {
                val pasos = ((hasta - desde).getDistance() / 9f).toInt().coerceAtLeast(3)
                for (i in 0 until pasos) {
                    val f = i / pasos.toFloat(); val q = lerpO(desde, hasta, f) + Offset(if (i % 2 == 0) -4f else 4f, 0f); val r = 3.4f - 1.6f * f
                    drawOval(pinta(C.NIEVE_SOMBRA).copy(alpha = 0.42f), q - Offset(r, r * 0.42f), Size(r * 2f, r * 0.84f))
                    drawLine(pinta(lerp(C.NIEVE, Color.White, 0.5f)).copy(alpha = 0.6f), q + Offset(-r, r * 0.4f), q + Offset(r, r * 0.4f), 0.5f)
                }
            }
        }
    }

    /**
     * Una pared del hoyo, cortada a pala, a lo largo de la [curva] (en el mundo): la cara que mira a quien mira, con la luz
     * de cada trecho (es curva: se aclara o se enfría poco a poco) y más fría al pie; los bloques de la pala, las capas de
     * cada nevada y la sombra fría bajo el canto, que se deshace hacia abajo; el canto, redondo y con su grueso (la nieve de
     * arriba que se dobla hacia la cara, más clara donde mira al cielo), con los terrones; la punta de la pared en la boca,
     * con su grueso; y al pie, la sombra azul que echa dentro del hoyo.
     */
    private fun DrawScope.paredCortada(v: VistaColonos, curva: List<Offset>) {
        val az = SitioColonos.fijo("pared cortada", curva.size)
        val n = curva.size - 1
        val hacia = curva.indices.map { j ->
            val d = curva[minOf(n, j + 1)] - curva[maxOf(0, j - 1)]; val l = d.getDistance().coerceAtLeast(0.001f)
            val m = Offset(-d.y / l, d.x / l); if (m.x * -curva[j].x + m.y * -curva[j].y < 0f) -m else m
        }
        val arriba = ArrayList<Offset>(); val abajo = ArrayList<Offset>(); val atras = ArrayList<Offset>(); val altos = ArrayList<Float>()
        var palada = az.entre(-0.03f, 0.03f)
        for (j in 0..n) {
            val w = curva[j]
            if (j % 3 == 0) palada = az.entre(-0.07f, 0.05f)                                        // cada palada, a su altura
            val alto = hondura(w.x, w.y) + 0.04f + palada + az.entre(-0.01f, 0.01f); altos += alto
            arriba += SitioColonos.s(w.x, w.y, alto); abajo += SitioColonos.s(w.x, w.y)
            val b = w - hacia[j] * 0.3f; atras += SitioColonos.s(b.x, b.y, alto + 0.04f)
        }
        // La sombra azul dentro del hoyo, al pie: en capas, ancha y deshecha hacia quien mira.
        for (f in listOf(0.55f, 0.32f, 0.15f)) drawPath(poligono(abajo + (n downTo 0).map { j -> val q = curva[j] + hacia[j] * f; SitioColonos.s(q.x, q.y) }), C.NIEVE_SOMBRA.copy(alpha = 0.15f))
        val mitad = n / 2
        val pinta = v.pintaCerca(V3(hacia[mitad].x, 0.05f, hacia[mitad].y), lerpO(arriba[mitad], abajo[mitad], 0.5f))
        val nieve = pinta(C.NIEVE); val fria = lerp(nieve, C.NIEVE_SOMBRA, 0.55f)
        val forma = poligono(arriba + abajo.reversed())
        clipPath(forma) {
            // La cara: cada trecho con su luz, y más fría hacia el pie (cada trecho tapa un poco el siguiente: sin costuras).
            for (j in 0 until n) {
                val m = lerpO(hacia[j], hacia[j + 1], 0.5f)
                val tono = v.pintaCerca(V3(m.x, 0.05f, m.y), lerpO(arriba[j], abajo[j + 1], 0.5f))(C.NIEVE)
                val e1 = (arriba[j + 1] - arriba[j]) * 0.25f; val e2 = (abajo[j + 1] - abajo[j]) * 0.25f
                drawPath(poligono(arriba[j], arriba[j + 1] + e1, abajo[j + 1] + e2, abajo[j]), Brush.verticalGradient(listOf(tono, lerp(tono, C.NIEVE_SOMBRA, 0.45f)), startY = minOf(arriba[j].y, arriba[j + 1].y), endY = maxOf(abajo[j].y, abajo[j + 1].y)))
            }
            // Los bloques de la pala: cada uno con su tono y el corte, un poco tendido, entre uno y otro.
            for (j in 0 until n step 3) {
                val j1 = (j + 3).coerceAtMost(n)
                val tono = if (az.real() < 0.5f) lerp(nieve, Color.White, 0.3f) else lerp(nieve, C.NIEVE_SOMBRA, 0.25f)
                drawPath(poligono(arriba[j], arriba[j1], abajo[j1], abajo[j]), tono.copy(alpha = 0.2f))
                drawLine(fria.copy(alpha = 0.4f), arriba[j1] + Offset(0f, 1.5f), lerpO(arriba[j1], abajo[j1], 0.95f) + Offset(-1.2f, 0f), 0.6f)
            }
            // Las capas de cada nevada, onduladas.
            for (f in listOf(0.3f, 0.48f, 0.64f, 0.82f)) {
                val capa = (0..n).map { j -> lerpO(arriba[j], abajo[j], f + 0.03f * sin(j * 0.9f + f * 7f)) }
                drawPath(PiezasColonos.linea(capa), fria.copy(alpha = 0.28f), style = Stroke(0.55f))
            }
            // La sombra fría bajo el canto: el canto es redondo, así que no corta: se deshace hacia abajo.
            for ((f, a) in listOf(0.24f to 0.14f, 0.14f to 0.16f, 0.06f to 0.2f)) drawPath(poligono(arriba + (n downTo 0).map { lerpO(arriba[it], abajo[it], f) }), fria.copy(alpha = a))
        }
        canto(v, curva, hacia, arriba, atras, altos)
    }

    /**
     * El canto de una pared del hoyo: la nieve de arriba que se dobla hacia la cara (de la luz del cielo, en el filo, al
     * color de la superficie, atrás), su filo de luz y los terrones; y la punta de la pared, si mira a quien mira.
     */
    private fun DrawScope.canto(v: VistaColonos, curva: List<Offset>, hacia: List<Offset>, arriba: List<Offset>, atras: List<Offset>, altos: List<Float>) {
        val az = SitioColonos.fijo("canto", curva.size)
        val n = curva.size - 1
        val cielo = lerp(v.pintaCerca(V3(0f, 1f, 0f), arriba[n / 2])(C.NIEVE), Color.White, 0.2f)
        val banda = poligono(atras + arriba.reversed())
        clipPath(banda) {
            for (j in 0 until n) {
                val e1 = (arriba[j + 1] - arriba[j]) * 0.25f; val e2 = (atras[j + 1] - atras[j]) * 0.25f
                drawPath(poligono(atras[j], atras[j + 1] + e2, arriba[j + 1] + e1, arriba[j]), Brush.linearGradient(listOf(superficie(v, atras[j].y), cielo), lerpO(atras[j], atras[j + 1], 0.5f), lerpO(arriba[j], arriba[j + 1], 0.5f)))
            }
        }
        drawPath(PiezasColonos.linea(arriba), lerp(cielo, Color.White, 0.35f), style = Stroke(1.1f, cap = StrokeCap.Round))
        // Los terrones que se quedan en el canto, redondos, con su lado azul.
        val fria = lerp(cielo, C.NIEVE_SOMBRA, 0.5f)
        for (j in 1 until n step 2) if (az.real() < 0.4f) {
            val q = arriba[j]; val r = az.entre(1.2f, 2.6f)
            drawOval(fria.copy(alpha = 0.6f), Offset(q.x - r, q.y - r * 0.5f), Size(r * 2f, r * 1.1f))
            drawOval(lerp(cielo, Color.White, 0.3f), Offset(q.x - r * 0.9f, q.y - r * 0.8f), Size(r * 1.7f, r * 1f))
        }
        // La punta de la pared, donde se abre la boca: su grueso, cortado a pala y con el canto redondo.
        for (j in listOf(0, n)) {
            val fuera = if (j == 0) curva[0] - curva[1] else curva[n] - curva[n - 1]; val l = fuera.getDistance().coerceAtLeast(0.001f)
            if (fuera.x * -curva[j].x + fuera.y * -curva[j].y <= 0f) continue
            val b = curva[j] - hacia[j] * 0.3f; val medio = curva[j] - hacia[j] * 0.15f
            val tono = v.pintaCerca(V3(fuera.x / l, 0.05f, fuera.y / l), arriba[j])(C.NIEVE)
            val pie = SitioColonos.s(curva[j].x, curva[j].y); val pieAtras = SitioColonos.s(b.x, b.y)
            val lomo = SitioColonos.s(medio.x, medio.y, altos[j] + 0.08f)
            val punta = Path().apply {
                moveTo(pie.x, pie.y); lineTo(arriba[j].x, arriba[j].y)
                cubicTo(arriba[j].x, arriba[j].y - 1.5f, lomo.x - 1f, lomo.y, lomo.x, lomo.y)
                cubicTo(lomo.x + 1f, lomo.y, atras[j].x, atras[j].y - 1f, atras[j].x, atras[j].y)
                lineTo(pieAtras.x, pieAtras.y); close()
            }
            drawPath(punta, Brush.verticalGradient(listOf(tono, lerp(tono, C.NIEVE_SOMBRA, 0.5f)), startY = lomo.y, endY = maxOf(pie.y, pieAtras.y)))
            drawLine(lerp(tono, C.NIEVE_SOMBRA, 0.5f).copy(alpha = 0.5f), arriba[j], pie, 0.7f)
        }
    }

    /** La nieve contra la pared de la casa: a la izquierda de la puerta, y de la puerta a la esquina, con el hueco del bajante. */
    private fun DrawScope.contraLaPared(v: VistaColonos) {
        val pinta = v.pintaCerca(V3(0.39f, 0.6f, -0.7f), CasaColonos.q(1.1f, 0.2f, 0.2f))
        for ((desde, hasta) in listOf(-0.3f to 0.05f, 0.86f to CasaColonos.ESQUINA)) {
            val arriba = ArrayList<Offset>(); val pie = ArrayList<Offset>()
            for (i in 0..8) {
                val u = desde + (hasta - desde) * i / 8f
                val bajante = ((u - (CasaColonos.ESQUINA - 0.12f)) / 0.08f).coerceIn(0f, 1f)                              // el bajante gotea: ahí no hay nieve
                val h = (0.42f * sin(PI.toFloat() * ((u - desde) / (hasta - desde)).coerceIn(0f, 1f)) + 0.08f) * (1f - 0.85f * bajante)
                arriba += CasaColonos.q(u, h, 0.03f); pie += CasaColonos.q(u, 0f, 0.12f + 0.8f * h)
            }
            val forma = redondo(arriba + pie.reversed())
            drawPath(forma, Brush.verticalGradient(listOf(pinta(C.NIEVE), lerp(pinta(C.NIEVE), C.NIEVE_SOMBRA, 0.4f)), startY = arriba.minOf { it.y }, endY = pie.maxOf { it.y }))
            drawPath(PiezasColonos.linea(arriba), lerp(pinta(C.NIEVE), Color.White, 0.3f).copy(alpha = 0.6f), style = Stroke(0.9f))
        }
    }

    /** La pala de lámina, clavada en el labio de la pared junto a la boca del pasillo, con el mango hacia el cielo. */
    private fun DrawScope.pala(v: VistaColonos, en: Offset) {
        val alto = hondura(en.x, en.y); val pie = SitioColonos.s(en.x, en.y, alto - 0.25f); val k = SitioColonos.k(en.x, en.y)
        val punta = SitioColonos.s(en.x + 0.25f, en.y - 0.1f, alto + 0.85f)
        val pinta = v.pintaCerca(V3(-0.6f, 0.2f, -0.8f), pie)
        // La hoja: una lámina doblada, medio enterrada.
        val hoja = listOf(pie + Offset(-0.17f * k, -0.32f * k), pie + Offset(0.15f * k, -0.3f * k), pie + Offset(0.16f * k, 0.02f * k), pie + Offset(-0.16f * k, 0f))
        drawPath(poligono(hoja), pinta(lerp(C.LAMINA, C.OXIDO, 0.35f)))
        drawLine(pinta(lerp(C.LAMINA, Color.White, 0.3f)), hoja[0], hoja[1], 0.7f)
        // La nieve que la entierra, delante.
        drawOval(pinta(C.NIEVE), Offset(pie.x - 0.25f * k, pie.y - 0.1f * k), Size(0.5f * k, 0.16f * k))
        // El mango, de madera clara, con su lado de luz.
        val cuello = pie + Offset(0f, -0.3f * k)
        drawLine(pinta(C.TABLA_OSC), cuello, punta, (0.045f * k).coerceAtLeast(1f), StrokeCap.Round)
        drawLine(pinta(lerp(C.PINO, Color.White, 0.1f)), cuello + Offset(-0.01f * k, 0f), punta + Offset(-0.01f * k, 0f), (0.018f * k).coerceAtLeast(0.5f))
        drawLine(pinta(C.TABLA_OSC), punta + Offset(-0.07f * k, 0.01f * k), punta + Offset(0.07f * k, -0.01f * k), (0.04f * k).coerceAtLeast(1f), StrokeCap.Round)
    }

    // ---------------------------------------------------------------- La niebla, el tiempo y el grano

    /** Cuánta bruma hay detrás de cada plano (llano, muro, pueblo, milpa) con cada nivel de niebla (0 a 3). */
    private val ESPESOR = listOf(
        listOf(0f, 0.28f, 0.5f, 0.92f),
        listOf(0f, 0.16f, 0.36f, 0.78f),
        listOf(0f, 0.08f, 0.22f, 0.5f),
        listOf(0f, 0.03f, 0.1f, 0.22f),
    )

    /** De dónde a dónde va el banco de cada plano, en el lienzo. */
    private val BANDAS = listOf(40f to 150f, 88f to 178f, 112f to 215f, 150f to 268f)

    /**
     * El banco de bruma de detrás del plano [nivel] (0: detrás del llano, antes del muro; 1: antes del pueblo; 2: antes de
     * la milpa; 3: antes del primer plano). Con niebla cerrada, el llano y el muro se pierden, el pueblo se adivina y la
     * puerta de Ruth sigue ahí. Las mañanas claras de verano y otoño, la bruma que sube del arroyo.
     */
    fun DrawScope.nieblaEntre(v: VistaColonos, nivel: Int) {
        val k = ESPESOR[nivel][v.niebla]
        val (y0, y1) = BANDAS[nivel]
        val color = lerp(v.l.bruma, lerp(v.l.bajo, Color.White, 0.2f), 0.35f)
        if (k > 0.01f) {
            drawRect(Brush.verticalGradient(0f to color.copy(alpha = 0f), 0.35f to color.copy(alpha = 0.7f * k), 0.7f to color.copy(alpha = k), 1f to color.copy(alpha = 0f), startY = y0, endY = y1), Offset(0f, y0), Size(ANCHO, y1 - y0))
            val az = v.m.azar("bancos", nivel)
            var x = -30f
            while (x < ANCHO + 30f) { val w = az.entre(50f, 100f); mancha(Offset(x, az.entre(y0 + 0.4f * (y1 - y0), y1 - 6f)), w, (y1 - y0) * 0.14f, color, (0.5f * k).coerceIn(0f, 1f)); x += w * az.entre(0.55f, 0.85f) }
        }
        val mes = v.m.ficha.dia.substring(5, 7).toInt()
        if (nivel == 0 && v.niebla == 0 && mes in 6..10 && v.m.hora >= 5.5 && v.m.hora < 9.0 && v.clima != Clima.VIENTO) {
            val f = ((9.0 - v.m.hora) / 2.0).toFloat().coerceIn(0f, 1f)
            for (x in listOf(150f, 205f, 260f, 315f)) mancha(Offset(x, LlanoColonos.arroyo(x) - 1.5f), 46f, 3.5f, lerp(v.l.bajo, Color.White, 0.3f), 0.45f * f)
        }
    }

    /** El tiempo quieto (el velo de la lluvia, la claridad lechosa de la nevada); la niebla no: va por capas. */
    fun DrawScope.tiempo(v: VistaColonos) {
        when (v.clima) {
            Clima.NIEVE -> drawRect(Brush.verticalGradient(0f to Color.Transparent, 0.35f to v.l.tono(Color(0xFFE8ECF0)).copy(alpha = 0.22f), 1f to Color.Transparent, startY = 0f, endY = 230f), Offset.Zero, Size(ANCHO, 230f))
            Clima.NIEBLA -> Unit
            Clima.DESPEJADO, Clima.NUBES, Clima.LLUVIA, Clima.TORMENTA, Clima.VIENTO, Clima.POLVO, Clima.SIN_CLIMA -> tiempoQuieto(v.l, v.clima, H, v.m.semilla("tiempo"))
        }
    }

    fun DrawScope.grano(v: VistaColonos) {
        grano(Azar(Semilla.de("colonos", "grano")), 0.6f + 0.4f * v.r.dia)
    }

    /** Lo que se mueve del tiempo: la lluvia, la nieve y el relámpago; el chorro del bajante con lluvia; la nieve que corre con viento. */
    fun DrawScope.vivo(v: VistaColonos, reloj: Float) {
        tiempoVivo(v.l, v.clima, reloj, H, v.m.semilla("tiempo"))
        if (v.clima == Clima.LLUVIA || v.clima == Clima.TORMENTA) chorro(v, reloj)
        if (v.nieve > 0.5f && (v.clima == Clima.VIENTO || v.encierro && v.clima != Clima.DESPEJADO)) nieveQueCorre(v, reloj)
    }

    /** El agua que cae del bajante a la cubeta. */
    private fun DrawScope.chorro(v: VistaColonos, reloj: Float) {
        val boca = CasaColonos.q(CasaColonos.ESQUINA - 0.05f, 0.45f, 0.35f); val fondo = CasaColonos.q(CasaColonos.ESQUINA - 0.05f, 0.05f, 0.4f)
        val agua = lerp(v.l.medio, Color.White, 0.35f)
        for (i in 0 until 4) {
            val u = (reloj * 2.2f + i / 4f) % 1f
            drawLine(agua.copy(alpha = 0.55f), lerpO(boca, fondo, u), lerpO(boca, fondo, (u + 0.18f).coerceAtMost(1f)), 1.4f)
        }
    }

    /** La nieve que el viento arranca del campo y lleva a ras de suelo, en jirones. */
    private fun DrawScope.nieveQueCorre(v: VistaColonos, reloj: Float) {
        val c = lerp(v.l.bajo, Color.White, 0.55f)
        for (i in 0 until 7) {
            val u = (reloj * 0.07f + i / 7f) % 1f; val y = 150f + 18f * i + 3f * sin(reloj + i)
            mancha(Offset(-40f + 460f * u, y), 18f + 4f * i, 2.5f + 0.3f * i, c, 0.3f * sin(PI.toFloat() * u))
        }
    }
}
