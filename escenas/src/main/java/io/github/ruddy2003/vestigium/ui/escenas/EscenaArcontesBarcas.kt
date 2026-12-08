package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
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
    /**
     * El sitio de cada barca del pueblo en la playa: el centro de la quilla, el largo y el giro (radianes; 0, la proa a la
     * izquierda), la vela, cuánto se tumba sobre el pantoque ([escora]), si tiene el palo puesto o tendido dentro y lo alto del
     * palo (por el largo).
     */
    class Hueco(val centro: Offset, val largo: Float, val giro: Float, val vela: Color, val escora: Float, val arbolada: Boolean, val palo: Float = 0.72f)

    /**
     * Cada una tumbada a su manera; las dos que quedan delante del pueblo, con el palo tendido dentro (que no tache las casas);
     * la tercera, con un palo corto; la de cerca, de 56 unidades, con el palo tendido a lo largo y la red en las piedras.
     */
    val HUECOS = listOf(
        Hueco(Offset(213f, 140.4f), 25f, 0.26f, ColorArcontes.VELA_OCRE, 0.2f, false),
        Hueco(Offset(193f, 150f), 33f, -0.13f, ColorArcontes.VELA_OCRE, 0.32f, false),
        Hueco(Offset(180f, 162f), 41f, 0.18f, ColorArcontes.VELA_ROJA, 0.14f, true, palo = 0.46f),
        Hueco(Offset(176f, 184f), 56f, -0.22f, ColorArcontes.VELA_PARDA, 0.4f, false),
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
        // Sucot: también en la playa, entre las barcas varadas.
        if (EscenaArcontes.sucot(m)) with(PuebloArcontes) { cabana(v, Offset(128f, 173f), 3.2f); cabana(v, Offset(203f, 139.5f), 1.5f) }
    }

    /** Los palos y las vergas de las barcas varadas que tienen el palo puesto, para que lo alto siga al sol. */
    fun altos(v: VistaArcontes): List<LuzArcontes.Alto> {
        val r = ArrayList<LuzArcontes.Alto>()
        for (i in HUECOS.indices) {
            val h = HUECOS[i]
            if (!h.arbolada || EscenaArcontes.barca(v.m, i) != Barca.VARADA || (EscenaArcontes.barcasVolcadas(v.m) && i % 2 == 0)) continue
            val pie = casco(h.centro, eje(h), h.largo, h.largo * 0.2f).first[5]
            val alto = h.largo * h.palo; val cima = pie + Offset(alto * (0.05f + h.escora * 0.6f), -alto)
            r += LuzArcontes.Alto(h.centro, pie, cima, 0.9f + h.largo * 0.012f)
            val g = h.palo / 0.72f
            r += LuzArcontes.Alto(h.centro, cima + Offset(h.largo * 0.34f * g, h.largo * 0.42f * g), cima + Offset(-h.largo * 0.06f * g, h.largo * 0.04f * g), 1.6f + h.largo * 0.03f)
        }
        return r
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

    /**
     * Una barca varada, tumbada sobre su pantoque a su manera: el costado de brea con sus tracas y su brillo (la de cedro,
     * clara y limpia), la banda de sal seca del pantoque, la regala clara, la roda alta, el hueco de dentro con los bancos,
     * y el palo con la verga inclinada (o tendido a lo largo dentro). Al lado, sus remos; a la de cerca, la red en las
     * piedras y un cesto.
     */
    private fun DrawScope.varada(v: VistaArcontes, h: Hueco, i: Int) {
        val p = v.pincel(h.centro.x, h.centro.y)
        val u = eje(h); val alto = h.largo * 0.2f; val lejos = v.lejos(h.centro.y)
        val (arriba, abajo) = casco(h.centro, u, h.largo, alto)
        val cedro = i == CEDRO && EscenaArcontes.barcaDeCedro(v.m)
        val propio = if (cedro) lerp(ColorArcontes.CEDRO, ColorArcontes.LINO, 0.22f) else ColorArcontes.BREA
        if (i == HUECOS.size - 1) { redTendida(v, h.centro + Offset(-h.largo * 0.08f, h.largo * 0.11f), h.largo * 0.42f, h.largo * 0.07f); remos(p, h, lejos) }
        // Dentro: la otra regala, más alta cuanto más se tumba, y el hueco oscuro.
        val otra = arriba.mapIndexed { j, q -> q + Offset(0f, -alto * (0.1f + h.escora) * sin(PI.toFloat() * j / 10f)) }
        drawPath(cerrado(arriba + otra.reversed()), p.sombra(lerp(propio, ColorArcontes.CEDRO, 0.35f), lejos))
        drawPath(suave(otra), p.arriba(lerp(propio, ColorArcontes.CEDRO, 0.5f), lejos), style = Stroke(0.7f))
        for (j in listOf(3, 6)) drawLine(p.medio(ColorArcontes.CEDRO, lejos), arriba[j], otra[j], 0.8f)        // los bancos
        if (!h.arbolada) drawLine(p.lado(ColorArcontes.CEDRO, lejos), lerpO(arriba[1], otra[1], 0.5f), lerpO(arriba[9], otra[9], 0.6f) + Offset(0f, -0.6f), 1.1f, StrokeCap.Round)
        drawPath(cerrado(arriba + abajo.reversed()), p.frente(propio, lejos))
        clipPath(cerrado(arriba + abajo.reversed())) {
            for (f in 1..3) drawPath(suave(arriba.indices.map { j -> lerpO(arriba[j], abajo[j], f / 4f) }), p.sombra(propio, lejos).a(if (cedro) 0.5f else 0.4f), style = Stroke(0.35f + h.largo * 0.006f))
            if (!cedro) drawPath(suave(arriba.subList(2, 9).map { it + Offset(0f, alto * 0.2f) }), p.luz(lerp(ColorArcontes.BREA, ColorArcontes.LAGO, 0.4f), lejos).a(0.55f * v.r.dia), style = Stroke(0.6f + h.largo * 0.01f))
            drawPath(suave(abajo.map { it + Offset(0f, -alto * 0.1f) }), p.luz(ColorArcontes.SAL, lejos).a(0.32f), style = Stroke(0.6f + h.largo * 0.012f))
        }
        drawPath(suave(arriba), p.luz(lerp(propio, ColorArcontes.CEDRO, 0.6f), lejos), style = Stroke(0.9f))
        drawLine(p.lado(propio, lejos), arriba[10], arriba[10] + u * (h.largo * 0.035f) + Offset(0f, -alto * 0.3f), 0.8f + h.largo * 0.012f, StrokeCap.Round)   // la roda
        drawPath(suave(abajo), p.sombra(propio, lejos).a(0.8f), style = Stroke(0.8f))
        if (v.noche > 0.4f) {                                                     // de noche, con luna o sin ella: la regala y la quilla toman el cielo
            val cielo = lerp(v.l.alto, ColorArcontes.LUNA, 0.5f)
            drawPath(suave(arriba), cielo.a(0.3f * v.frio + 0.22f * v.noche), style = Stroke(0.7f))
            drawPath(suave(abajo), cielo.a(0.12f * v.noche), style = Stroke(0.5f))
        }
        if (h.arbolada) palo(v, p, arriba[5], h.largo, h.vela, lejos, 0.05f + h.escora * 0.6f, h.palo)
        if (EscenaArcontes.sucot(v.m) && (i == 1 || i == 2)) with(PuebloArcontes) { cabana(v, otra[5] + Offset(0f, 0.5f), h.largo * 0.05f) }
        if (i != HUECOS.size - 1) remos(p, h, lejos) else cestoDePesca(v, arriba[10] + u * (h.largo * 0.08f) + Offset(0f, alto * 1.1f), h.largo * 0.07f)
    }

    private fun lerpO(a: Offset, b: Offset, t: Float) = Offset(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t)

    /** Una red tendida a secar en las piedras: un paño de malla de rombos con su orla de corchos. */
    private fun DrawScope.redTendida(v: VistaArcontes, c: Offset, w: Float, h: Float) {
        val p = v.pincel(c.x, c.y); val lejos = v.lejos(c.y)
        val hilo = p.medio(lerp(ColorArcontes.LINO, ColorArcontes.BARRO, 0.35f), lejos)
        val forma = suave(listOf(c + Offset(-w, 0f), c + Offset(-w * 0.55f, -h * 0.9f), c + Offset(w * 0.3f, -h), c + Offset(w, -h * 0.25f), c + Offset(w * 0.7f, h * 0.6f), c + Offset(-w * 0.3f, h * 0.7f)), cerrar = true, tension = 0.35f)
        drawPath(forma, hilo.a(0.22f))
        clipPath(forma) { var s = -w * 1.5f; while (s < w * 1.5f) { drawLine(hilo.a(0.55f), c + Offset(s - h * 1.4f, -h), c + Offset(s + h * 1.4f, h), 0.3f); drawLine(hilo.a(0.55f), c + Offset(s + h * 1.4f, -h), c + Offset(s - h * 1.4f, h), 0.3f); s += 1.5f } }
        var t = 0.08f
        while (t < 0.95f) { val q = c + Offset(-w + 2f * w * t, -h * (0.95f - 0.7f * (t - 0.5f) * (t - 0.5f) * 4f)); drawOval(p.luz(lerp(ColorArcontes.CEDRO, ColorArcontes.CANA, 0.5f), lejos), Offset(q.x - 0.8f, q.y - 0.45f), androidx.compose.ui.geometry.Size(1.6f, 0.9f)); t += 0.11f }
    }

    /** Un cesto de pesca de pie en la arena, junto a la proa. */
    private fun DrawScope.cestoDePesca(v: VistaArcontes, pie: Offset, r: Float) {
        val p = v.pincel(pie.x, pie.y); val lejos = v.lejos(pie.y); val alto = r * 1.3f
        drawPath(cerrado(listOf(pie + Offset(-r * 0.8f, 0f), pie + Offset(-r, -alto), pie + Offset(r, -alto), pie + Offset(r * 0.8f, 0f))), p.lado(ColorArcontes.CANA, lejos, alReves = true))
        for (k in 1..3) drawLine(p.sombra(ColorArcontes.CANA, lejos).a(0.5f), pie + Offset(-r * (0.8f + 0.2f * k / 4f), -alto * k / 4f), pie + Offset(r * (0.8f + 0.2f * k / 4f), -alto * k / 4f), 0.4f)
        drawOval(p.sombra(ColorArcontes.BREA, lejos), Offset(pie.x - r, pie.y - alto - r * 0.25f), androidx.compose.ui.geometry.Size(2f * r, r * 0.5f))
        drawOval(p.luz(ColorArcontes.CANA, lejos), Offset(pie.x - r, pie.y - alto - r * 0.25f), androidx.compose.ui.geometry.Size(2f * r, r * 0.5f), style = Stroke(0.5f))
    }

    /**
     * El palo, inclinado con la escora, y la verga **bien inclinada** (de lo alto del palo hacia la popa, a unos 40°) con la
     * vela recogida en un rollo a lo largo: nada que se lea como una cruz.
     */
    private fun DrawScope.palo(v: VistaArcontes, p: Pincel, pie: Offset, largo: Float, vela: Color, lejos: Float, escora: Float, fraccion: Float = 0.72f) {
        val alto = largo * fraccion
        val cima = pie + Offset(alto * escora, -alto)
        drawLine(p.lado(ColorArcontes.CEDRO, lejos), pie, cima, 0.9f + largo * 0.012f, StrokeCap.Round)
        val g = fraccion / 0.72f
        val a = cima + Offset(-largo * 0.06f * g, largo * 0.04f * g); val b = cima + Offset(largo * 0.34f * g, largo * 0.42f * g)
        drawLine(p.medio(ColorArcontes.CEDRO, lejos), a, b, 0.8f, StrokeCap.Round)
        val rollo = Path().apply { moveTo(a.x, a.y + 0.4f); cubicTo(a.x + (b.x - a.x) * 0.3f, a.y + (b.y - a.y) * 0.3f + 1.6f, a.x + (b.x - a.x) * 0.7f, a.y + (b.y - a.y) * 0.7f + 1.8f, b.x, b.y + 0.6f) }
        drawPath(rollo, p.lado(vela, lejos, alReves = true), style = Stroke(1.8f + largo * 0.04f, cap = StrokeCap.Round))
        drawPath(rollo, lerp(p.luz(vela, lejos), Color.White, 0.15f).a(0.7f), style = Stroke(0.7f + largo * 0.01f, cap = StrokeCap.Round))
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
        // El día de la figura sobre el agua, las del pueblo que vuelven esperan lejos, del otro lado del lago: que no parezca que van con ella.
        val aparte = e == Barca.VOLVIENDO && EscenaArcontes.hoyEs(v.m, "agua_29")
        val lejos = if (aparte) Offset(332f + 12f * i, 121.4f + 0.4f * i) else Offset(262f + 27f * i, 124.4f + 1.6f * (i % 2) + 0.8f * i)
        val popa = h.centro - eje(h) * (h.largo * 0.5f) + Offset(6f, 2f)
        val q = when {
            aparte -> 1f
            e == Barca.SALIENDO -> ((v.hora - (19f + 0.34f * i)) / 0.67f).coerceIn(0f, 1f)
            e == Barca.VOLVIENDO -> 1f - ((v.hora - (4.07f + 0.5f * i)) / 0.6f).coerceIn(0f, 1f)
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
    /**
     * Una vela chica en el lago, lejos, de día y cuando se pesca: el casco, una raya oscura; la vela latina, un triángulo
     * claro con el puño alto a popa (sin palo que cruce); y su reflejo, roto.
     */
    fun DrawScope.velaLejana(v: VistaArcontes) {
        val h = v.hora
        if (v.r.dia < 0.3f || EscenaArcontes.sinPesca(v.m) || v.clima == io.github.ruddy2003.vestigium.vidas.Clima.NIEBLA || h < 7f || h > 18.5f) return
        val c = Offset(346f, 124.6f); val p = v.p; val lejos = 0.6f
        val lona = lerp(ColorArcontes.LINO, ColorArcontes.VELA_OCRE, 0.35f)
        drawLine(p.medio(lerp(lona, ColorArcontes.LAGO, 0.5f), lejos).a(0.4f), c + Offset(-1.2f, 1.4f), c + Offset(1.6f, 1.4f), 0.6f)
        drawLine(p.medio(lerp(lona, ColorArcontes.LAGO, 0.5f), lejos).a(0.3f), c + Offset(-0.6f, 2.6f), c + Offset(1.1f, 2.6f), 0.5f)
        drawPath(cerrado(listOf(c + Offset(-3.4f, -0.9f), c + Offset(1.6f, -7.6f), c + Offset(1.9f, -0.8f))), p.lado(lona, lejos, alReves = true))
        drawPath(cerrado(listOf(c + Offset(0.2f, -1.1f), c + Offset(1.6f, -7.6f), c + Offset(1.9f, -0.8f))), p.lado(lona, lejos).a(0.6f))
        drawLine(p.sombra(ColorArcontes.BREA, lejos), c + Offset(-3.6f, 0f), c + Offset(3.2f, -0.2f), 1.1f, StrokeCap.Round)
    }

    fun DrawScope.deFuera(v: VistaArcontes) {
        val n = EscenaArcontes.barcasDeFuera(v.m); if (n == 0) return
        val velas = listOf(ColorArcontes.VELA_OCRE, ColorArcontes.LINO, ColorArcontes.VELA_ROJA, ColorArcontes.VELA_PARDA, ColorArcontes.CEDRO)
        for (i in 0 until n) {
            val x = xDeFuera(i); val y = orillaNorte(x)
            val p = v.pincel(x, y); val largo = 9.5f - 0.6f * i; val lejos = 0.62f
            // Otra hechura: la proa alta y vuelta, el casco más hondo, pintado por arriba.
            val casco = cerrado(listOf(Offset(x - largo / 2f, y - 4.2f), Offset(x - largo * 0.42f, y - 2f), Offset(x + largo / 2f, y - 2.6f), Offset(x + largo * 0.4f, y), Offset(x - largo * 0.4f, y)))
            drawPath(casco, p.frente(lerp(ColorArcontes.BREA, ColorArcontes.CEDRO, 0.25f), lejos))
            drawLine(p.luz(velas[(i + 2) % velas.size], lejos).a(0.8f), Offset(x - largo * 0.42f, y - 2f), Offset(x + largo / 2f, y - 2.6f), 0.6f)
            palo(v, p, Offset(x, y - 2.2f), largo, velas[i], lejos, 0.12f * (if (i % 2 == 0) 1f else -1f))
            // El ruedo de ceniza de su fogata: gris, con el corazón negro.
            val f = Offset(x - largo * 0.9f, y - 0.45f)
            drawOval(p.arriba(lerp(ColorArcontes.PLOMO, ColorArcontes.SAL, 0.35f), lejos).a(0.8f), Offset(f.x - 1.7f, f.y - 0.6f), androidx.compose.ui.geometry.Size(3.4f, 1.2f))
            drawOval(ColorArcontes.BREA.a(0.8f), Offset(f.x - 0.8f, f.y - 0.3f), androidx.compose.ui.geometry.Size(1.6f, 0.6f))
        }
    }

    /** La x de la barca de fuera [i], en fila en la playa del norte, más allá de las casas de la orilla. */
    private fun xDeFuera(i: Int): Float = 287f + 12.5f * i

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
            // La antorcha alumbra su trozo de casco (la proa y la regala) y la vela recogida.
            val (c, largo) = enElLago(v, i, EscenaArcontes.barca(v.m, i))
            mancha(c + Offset(-largo * 0.25f, -largo * 0.1f), largo * 0.32f, largo * 0.1f, ColorArcontes.LLAMA, 0.55f * n)
            drawLine(ColorArcontes.LLAMA.a(0.6f * n), c + Offset(-largo / 2f, -largo * 0.18f), c + Offset(0f, -largo * 0.2f), 0.6f, StrokeCap.Round)
            if (largo > 9f) mancha(c + Offset(largo * 0.05f, -largo * 0.55f), largo * 0.12f, largo * 0.22f, ColorArcontes.LLAMA, 0.3f * n)
            punto(q, 0.55f, 0.95f * n); columna(Offset(q.x, q.y + 3f), 26f, 0.65f * n)
            if (jan) punto(q + Offset(3.5f, 0.6f), 0.35f, 0.8f * n)
        }
        val f = EscenaArcontes.fogatas(v.m) * n
        if (f > 0.02f) for (i in 0 until EscenaArcontes.barcasDeFuera(v.m)) {
            val x = xDeFuera(i) - (9.5f - 0.6f * i) * 0.9f; val y = orillaNorte(x) - 0.6f
            punto(Offset(x, y), 0.6f, f); columna(Offset(x, orillaNorte(x) + 1.5f), 10f, 0.4f * f)
        }
        val alba = EscenaArcontes.barcasDeFuera(v.m) > 0 && v.hora >= 5f && v.hora < 7.4f
        if (alba) for (i in 0 until EscenaArcontes.barcasDeFuera(v.m)) {
            val x = xDeFuera(i) - 8f; val y = orillaNorte(x)
            for (j in 0 until 5) mancha(Offset(x + j * 1.6f * (1f + v.viento), y - 2f - 3.2f * j), 1f + 0.6f * j, 1.4f + 0.8f * j, v.l.tono(Color(0xFFD8D2C8), 0.5f), 0.25f - 0.04f * j)
        }
    }

    /** Las llamas de las antorchas, temblando. */
    fun DrawScope.vivo(v: VistaArcontes, reloj: Float) {
        for (i in HUECOS.indices) { val q = antorcha(v, i) ?: continue; llama(q + Offset(0f, 0.4f), 1.6f, reloj, 10 + i) }
    }
}
