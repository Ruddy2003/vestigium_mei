package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.EscenaArcontes.Barca
import io.github.ruddy2003.vestigium.ui.escenas.LuzArcontes.columna
import io.github.ruddy2003.vestigium.ui.escenas.LuzArcontes.punto
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.a
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.cerrado
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.suave
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Pincel
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.llama
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.sombraArrojada
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Las barcas: las del pueblo, varadas en la playa curva «como animales que descansan» (cascos negros de brea tumbados
 * sobre su pantoque, la popa al agua, el palo con la verga **inclinada** y la vela recogida: ningún palo con travesaño de
 * frente); al caer la tarde salen una tras otra con una antorcha en la proa y de noche son puntos de luz en el lago; de
 * noche, en la playa quedan los surcos de las quillas y los rodillos. Las de fuera (el arco `barcas`), en fila en la playa
 * del norte, cada una con su vela, y sus fogatas. Desde 2029, una de cedro claro.
 */
internal object BarcasArcontes {
    /** El sitio de cada barca del pueblo en la playa: el centro de la quilla, el largo y el giro (radianes; 0, la proa a la izquierda). */
    class Hueco(val centro: Offset, val largo: Float, val giro: Float, val vela: Color)

    val HUECOS = listOf(
        Hueco(Offset(212.5f, 140.6f), 23f, 0.26f, ColorArcontes.VELA_PARDA),
        Hueco(Offset(193f, 148f), 31f, -0.13f, ColorArcontes.VELA_OCRE),
        Hueco(Offset(172f, 157.5f), 38f, 0.2f, ColorArcontes.VELA_ROJA),
        Hueco(Offset(182f, 172f), 46f, -0.2f, ColorArcontes.VELA_PARDA),
    )

    /** La barca de cedro es la segunda. */
    private const val CEDRO = 1

    private fun eje(h: Hueco): Offset = Offset(-cos(h.giro), -sin(h.giro))

    fun DrawScope.barcas(v: VistaArcontes) {
        val m = v.m
        for (i in HUECOS.indices.reversed()) {
            val h = HUECOS[i]
            when (EscenaArcontes.barca(m, i)) {
                Barca.VARADA -> if (EscenaArcontes.barcasVolcadas(m) && i % 2 == 0) volcada(v, h) else varada(v, h, i)
                Barca.SALIENDO, Barca.VOLVIENDO, Barca.EN_EL_LAGO -> surco(v, h)
            }
        }
        for (i in HUECOS.indices) { val e = EscenaArcontes.barca(m, i); if (e != Barca.VARADA) enElAgua(v, i, e) }
    }

    /** El casco de una barca: el costado que se ve, con la regala arqueada (más alta en la proa) y el pantoque. */
    private fun casco(c: Offset, u: Offset, largo: Float, alto: Float): Pair<List<Offset>, List<Offset>> {
        val arriba = ArrayList<Offset>(); val abajo = ArrayList<Offset>()
        for (j in 0..10) {
            val t = j / 10f; val q = c + u * (largo * (t - 0.5f))
            val arrufo = 0.72f + 0.38f * (2f * t - 1f).let { it * it * it * it } + 0.12f * t
            arriba += q + Offset(0f, -alto * arrufo)
            abajo += q + Offset(0f, -alto * 0.12f * (1f - sin(PI.toFloat() * t)))
        }
        return arriba to abajo
    }

    /** Una barca varada, tumbada sobre su pantoque: el costado negro, la regala clara, el hueco de dentro, el palo y la verga inclinada. */
    private fun DrawScope.varada(v: VistaArcontes, h: Hueco, i: Int) {
        val p = v.pincel(h.centro.x, h.centro.y)
        val u = eje(h); val alto = h.largo * 0.2f; val lejos = v.lejos(h.centro.y)
        val (arriba, abajo) = casco(h.centro, u, h.largo, alto)
        val propio = if (i == CEDRO && EscenaArcontes.barcaDeCedro(v.m)) ColorArcontes.CEDRO else ColorArcontes.BREA
        // Dentro: la otra regala, más alta por la escora, y el hueco oscuro.
        val otra = arriba.mapIndexed { j, q -> q + Offset(0f, -alto * 0.28f * sin(PI.toFloat() * j / 10f)) }
        drawPath(cerrado(arriba + otra.reversed()), p.sombra(lerp(propio, ColorArcontes.CEDRO, 0.35f), lejos))
        drawPath(suave(otra), p.arriba(lerp(propio, ColorArcontes.CEDRO, 0.5f), lejos), style = Stroke(0.7f))
        for (j in listOf(3, 6)) drawLine(p.medio(ColorArcontes.CEDRO, lejos), arriba[j], otra[j], 0.8f)        // los bancos
        drawPath(cerrado(arriba + abajo.reversed()), p.frente(propio, lejos))
        drawPath(suave(arriba), p.luz(lerp(propio, ColorArcontes.CEDRO, 0.6f), lejos), style = Stroke(0.9f))
        drawPath(suave(abajo), p.sombra(propio, lejos).a(0.8f), style = Stroke(0.8f))
        if (v.noche > 0.4f) drawPath(suave(arriba), ColorArcontes.LUNA.a(0.25f * v.frio), style = Stroke(0.6f))
        palo(v, p, arriba[5], h.largo, h.vela, lejos, 0.18f)
        if (EscenaArcontes.sucot(v.m) && i == 2) with(PuebloArcontes) { cabana(v, otra[5] + Offset(0f, 0.5f), 1.8f) }
        remos(p, h, lejos)
    }

    /**
     * El palo, inclinado con la escora, y la verga **bien inclinada** (de lo alto del palo hacia la popa, a unos 40°) con la
     * vela recogida en un rollo a lo largo: nada que se lea como una cruz.
     */
    private fun DrawScope.palo(v: VistaArcontes, p: Pincel, pie: Offset, largo: Float, vela: Color, lejos: Float, escora: Float) {
        val alto = largo * 0.72f
        val cima = pie + Offset(alto * escora, -alto)
        drawLine(p.lado(ColorArcontes.CEDRO, lejos), pie, cima, 0.9f + largo * 0.012f, StrokeCap.Round)
        val a = cima + Offset(-largo * 0.06f, largo * 0.04f); val b = cima + Offset(largo * 0.34f, largo * 0.42f)
        drawLine(p.medio(ColorArcontes.CEDRO, lejos), a, b, 0.8f, StrokeCap.Round)
        val rollo = Path().apply { moveTo(a.x, a.y + 0.4f); cubicTo(a.x + (b.x - a.x) * 0.3f, a.y + (b.y - a.y) * 0.3f + 1.6f, a.x + (b.x - a.x) * 0.7f, a.y + (b.y - a.y) * 0.7f + 1.8f, b.x, b.y + 0.6f) }
        drawPath(rollo, p.lado(vela, lejos, alReves = true), style = Stroke(1.6f + largo * 0.03f, cap = StrokeCap.Round))
        drawPath(rollo, p.luz(vela, lejos).a(0.5f), style = Stroke(0.6f, cap = StrokeCap.Round))
        if (v.noche > 0.4f) drawLine(ColorArcontes.LUNA.a(0.2f * v.frio), pie, cima, 0.5f)
    }

    /** Dos remos tendidos en la arena junto a la barca. */
    private fun DrawScope.remos(p: Pincel, h: Hueco, lejos: Float) {
        val u = eje(h); val c = h.centro + Offset(0f, h.largo * 0.08f)
        for (s in listOf(-1f, 1f)) {
            val a = c + u * (h.largo * 0.35f) + Offset(0f, s * 1.2f); val b = c - u * (h.largo * 0.2f) + Offset(0f, h.largo * 0.06f + s * 0.8f)
            drawLine(p.arriba(ColorArcontes.CEDRO, lejos), a, b, 0.6f + h.largo * 0.008f, StrokeCap.Round)
        }
    }

    /** Una barca volcada por la tormenta: la quilla al cielo, el casco redondo y negro, sin palo. */
    private fun DrawScope.volcada(v: VistaArcontes, h: Hueco) {
        val p = v.pincel(h.centro.x, h.centro.y); val u = eje(h); val alto = h.largo * 0.22f; val lejos = v.lejos(h.centro.y)
        val lomo = ArrayList<Offset>(); val base = ArrayList<Offset>()
        for (j in 0..10) {
            val t = j / 10f; val q = h.centro + u * (h.largo * (t - 0.5f))
            lomo += q + Offset(0f, -alto * (0.35f + 0.65f * sin(PI.toFloat() * t)))
            base += q
        }
        drawPath(cerrado(lomo + base.reversed()), p.frente(ColorArcontes.BREA, lejos))
        drawPath(suave(lomo), p.luz(ColorArcontes.BREA, lejos), style = Stroke(0.9f))
        remos(p, h, lejos)
    }

    /** De noche, donde estaba la barca: los surcos de la quilla en la arena y dos rodillos. */
    private fun DrawScope.surco(v: VistaArcontes, h: Hueco) {
        val p = v.pincel(h.centro.x, h.centro.y); val u = eje(h); val lejos = v.lejos(h.centro.y)
        val a = h.centro + u * (h.largo * 0.45f); val b = h.centro - u * (h.largo * 0.7f)
        drawLine(p.sombra(ColorArcontes.ARENA, lejos).a(0.6f), a, b, 0.9f, StrokeCap.Round)
        drawLine(p.luz(ColorArcontes.ARENA, lejos).a(0.4f), a + Offset(0f, 0.8f), b + Offset(0f, 0.8f), 0.5f, StrokeCap.Round)
        for (k in listOf(0.1f, -0.25f)) {
            val c = h.centro + u * (h.largo * k)
            drawLine(p.medio(ColorArcontes.CEDRO, lejos), c + Offset(-0.6f, -h.largo * 0.06f), c + Offset(0.6f, h.largo * 0.06f), 1.2f + h.largo * 0.02f, StrokeCap.Round)
        }
    }

    /** Dónde está en el agua la barca [i] que sale, que vuelve o que ya está en el lago, y su tamaño. */
    fun enElLago(v: VistaArcontes, i: Int, e: Barca): Pair<Offset, Float> {
        val h = HUECOS[i]
        val lejos = Offset(262f + 27f * i, 124.4f + 1.6f * (i % 2) + 0.8f * i)
        val popa = h.centro - eje(h) * (h.largo * 0.5f) + Offset(6f, 2f)
        val q = when (e) {
            Barca.SALIENDO -> ((v.hora - (19f + 0.34f * i)) / 0.67f).coerceIn(0f, 1f)
            Barca.VOLVIENDO -> 1f - ((v.hora - (4.07f + 0.5f * i)) / 0.6f).coerceIn(0f, 1f)
            else -> 1f
        }
        val k = q * q * (3f - 2f * q)
        return Offset(popa.x + (lejos.x - popa.x) * k, popa.y + (lejos.y - popa.y) * k) to (h.largo * (1f - 0.82f * k))
    }

    /** Una barca en el agua: el casco recto, el palo con su vela recogida y, si arde, su antorcha en la proa con su reflejo. */
    private fun DrawScope.enElAgua(v: VistaArcontes, i: Int, e: Barca) {
        val (c, largo) = enElLago(v, i, e)
        val p = v.pincel(c.x, c.y); val lejos = v.lejos(c.y); val alto = largo * 0.18f
        val forma = cerrado(listOf(c + Offset(-largo / 2f, -alto), c + Offset(largo / 2f, -alto * 1.2f), c + Offset(largo * 0.38f, 0f), c + Offset(-largo * 0.4f, 0f)))
        drawPath(forma, p.frente(ColorArcontes.BREA, lejos))
        scale(1f, -1f, c) { drawPath(forma, p.frente(ColorArcontes.BREA, lejos).a(0.35f * LagoArcontes.calma(v))) }
        if (largo > 9f) palo(v, p, c + Offset(-largo * 0.05f, -alto), largo, HUECOS[i].vela, lejos, 0.02f)
    }

    /** Dónde arde la antorcha de proa de la barca [i], o null si no lleva (de día, o varada). */
    private fun antorcha(v: VistaArcontes, i: Int): Offset? {
        val e = EscenaArcontes.barca(v.m, i)
        if (e == Barca.VARADA || (e == Barca.VOLVIENDO && v.noche < 0.3f)) return null
        val (c, largo) = enElLago(v, i, e)
        return c + Offset(-largo * 0.5f, -largo * 0.18f - 1.6f - largo * 0.05f)
    }

    /** Las barcas de fuera, en fila en la playa del norte, cada una con su vela recogida de un color, y el cerco de su fogata. */
    fun DrawScope.deFuera(v: VistaArcontes) {
        val n = EscenaArcontes.barcasDeFuera(v.m); if (n == 0) return
        val velas = listOf(ColorArcontes.VELA_OCRE, ColorArcontes.LINO, ColorArcontes.VELA_ROJA, ColorArcontes.VELA_PARDA, ColorArcontes.CEDRO)
        for (i in 0 until n) {
            val x = 248f + 13.5f * i; val y = orillaNorte(x)
            val p = v.pincel(x, y); val largo = 9.5f - 0.6f * i; val lejos = 0.62f
            drawPath(cerrado(listOf(Offset(x - largo / 2f, y - 1.8f), Offset(x + largo / 2f, y - 2.3f), Offset(x + largo * 0.4f, y), Offset(x - largo * 0.42f, y))), p.frente(ColorArcontes.BREA, lejos))
            palo(v, p, Offset(x, y - 2f), largo, velas[i], lejos, 0.12f * (if (i % 2 == 0) 1f else -1f))
            drawOval(p.sombra(ColorArcontes.ARENA, lejos).a(0.7f), Offset(x - largo * 0.9f - 1.4f, y - 0.9f), androidx.compose.ui.geometry.Size(2.8f, 0.9f), style = Stroke(0.4f))
        }
    }

    /** La y de la playa del norte en [x]. */
    private fun orillaNorte(x: Float): Float {
        val o = SitioArcontes.ORILLA.filter { it.x >= 238f }
        for (j in 0 until o.size - 1) if (x >= o[j].x && x <= o[j + 1].x) return o[j].y + (o[j + 1].y - o[j].y) * (x - o[j].x) / (o[j + 1].x - o[j].x)
        return 121.5f
    }

    /** Las sombras de las barcas varadas en la arena (dentro de la capa de sombras). */
    fun DrawScope.sombras(v: VistaArcontes, c: Color) {
        for ((i, h) in HUECOS.withIndex()) {
            if (EscenaArcontes.barca(v.m, i) != Barca.VARADA) continue
            val s = 1f - v.sombra.en(h.centro.x, h.centro.y); if (s < 0.05f) continue
            val (arriba, abajo) = casco(h.centro, eje(h), h.largo, h.largo * 0.2f)
            sombraArrojada(v.r, cerrado(arriba + abajo.reversed()), h.centro, c.a(s), h.centro.y - 4f, h.centro.y - 4f)
        }
    }

    /** Las antorchas de proa (y una de más en Janucá) y las fogatas de los de fuera, con su reflejo. */
    fun DrawScope.lumbres(v: VistaArcontes) {
        val n = v.noche; val jan = EscenaArcontes.januca(v.m) > 0
        for (i in HUECOS.indices) {
            val q = antorcha(v, i) ?: continue
            punto(q, 0.5f, 0.95f * n); columna(Offset(q.x, q.y + 3f), 22f, 0.6f * n)
            if (jan) punto(q + Offset(3.5f, 0.6f), 0.35f, 0.8f * n)
        }
        val f = EscenaArcontes.fogatas(v.m) * n
        if (f > 0.02f) for (i in 0 until EscenaArcontes.barcasDeFuera(v.m)) {
            val x = 248f + 13.5f * i - (9.5f - 0.6f * i) * 0.9f; val y = orillaNorte(x) - 0.6f
            punto(Offset(x, y), 0.6f, f); columna(Offset(x, orillaNorte(x) + 1.5f), 10f, 0.4f * f)
        }
        val alba = EscenaArcontes.barcasDeFuera(v.m) > 0 && v.hora >= 5f && v.hora < 7.4f
        if (alba) for (i in 0 until EscenaArcontes.barcasDeFuera(v.m)) {
            val x = 248f + 13.5f * i - 8f; val y = orillaNorte(x)
            for (j in 0 until 5) mancha(Offset(x + j * 1.6f * (1f + v.viento), y - 2f - 3.2f * j), 1f + 0.6f * j, 1.4f + 0.8f * j, v.l.tono(Color(0xFFD8D2C8), 0.5f), 0.25f - 0.04f * j)
        }
    }

    /** Las llamas de las antorchas, temblando. */
    fun DrawScope.vivo(v: VistaArcontes, reloj: Float) {
        for (i in HUECOS.indices) { val q = antorcha(v, i) ?: continue; llama(q + Offset(0f, 0.4f), 1.6f, reloj, 10 + i) }
    }
}
