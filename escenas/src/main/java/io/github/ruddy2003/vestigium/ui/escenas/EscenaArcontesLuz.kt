package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.a
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.cerrado
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.suave
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ALTO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Luces
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Rayo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.capaSombra
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.resplandor
import kotlin.math.abs
import kotlin.math.sin

/**
 * La sombra del Arbel por la tarde **[Aproximación]**: a cada punto del suelo y del agua le llega a una hora ([llega]),
 * que sale de una rejilla hecha a mano: primero el pueblo, al pie de la pared (desde las 16:40); la playa hacia las 18:20;
 * el secadero y quien mira hacia las 18:50, cuando el sol se mete detrás del monte; el agua de delante hacia las 19:10, el
 * lago del fondo hacia las 19:30, y lo último, los montes de la otra orilla. Por la mañana, al revés y deprisa: la luz
 * baja por la pared del Arbel y luego llega a la tierra. [cuanta] es cuánto sol hay (0 con el cielo cubierto).
 */
internal class SombraArbel(val hora: Float, val cuanta: Float) {
    /** La hora a la que la sombra llega a ([x], [y]). */
    fun llega(x: Float, y: Float): Float {
        val i = (XS.indexOfLast { it <= x }).coerceIn(0, XS.size - 2)
        val j = (YS.indexOfLast { it <= y }).coerceIn(0, YS.size - 2)
        val u = ((x - XS[i]) / (XS[i + 1] - XS[i])).coerceIn(0f, 1f)
        val w = ((y - YS[j]) / (YS[j + 1] - YS[j])).coerceIn(0f, 1f)
        val a = H[j][i] + (H[j][i + 1] - H[j][i]) * u
        val b = H[j + 1][i] + (H[j + 1][i + 1] - H[j + 1][i]) * u
        return a + (b - a) * w
    }

    /** La hora a la que la luz de la mañana llega a la altura [y]: la cumbre del Arbel primero, la tierra después. */
    fun sale(y: Float): Float = 5.72f + 0.5f * ((y - 40f) / 90f).coerceIn(0f, 1f)

    /** Cuánta sombra hay en ([x], [y]), de 0 (al sol) a 1, con un borde de penumbra de unos diez minutos. */
    fun en(x: Float, y: Float): Float {
        if (cuanta <= 0.01f) return 0f
        val tarde = ((hora - llega(x, y) + 0.08f) / 0.16f).coerceIn(0f, 1f)
        val manana = if (hora < 7f) ((sale(y) - hora + 0.06f) / 0.12f).coerceIn(0f, 1f) else 0f
        return cuanta * maxOf(tarde, manana)
    }

    /** El borde roto de la sombra (no es una línea de regla). */
    fun borde(x: Float, y: Float): Float = 0.05f * sin(x * 0.061f + y * 0.03f + 1.3f) + 0.03f * sin(x * 0.17f + 0.4f) + 0.02f * sin(x * 0.41f + y * 0.2f + 2.2f)

    companion object {
        private val XS = floatArrayOf(0f, 120f, 165f, 240f, 300f, 380f)
        private val YS = floatArrayOf(112f, 125f, 150f, 200f, 285f)
        private val H = arrayOf(
            floatArrayOf(19.1f, 18.2f, 16.6f, 19.6f, 20.2f, 20.3f),
            floatArrayOf(19.0f, 18.0f, 16.8f, 17.6f, 19.4f, 19.6f),
            floatArrayOf(18.95f, 18.4f, 17.8f, 18.3f, 19.3f, 19.5f),
            floatArrayOf(18.9f, 18.8f, 18.7f, 18.9f, 19.2f, 19.4f),
            floatArrayOf(18.85f, 18.85f, 18.85f, 19.0f, 19.2f, 19.3f),
        )
    }
}

/**
 * La luz de la orilla: el rayo del sol y el de la luna, la sombra del Arbel, las sombras arrojadas, las lumbres y la luz
 * en el aire. La forma de luz del cuadro son tres piezas (el espejo del lago, la sombra a rayas de los cañizos y la sombra
 * del Arbel); aquí van las dos de la luz y la sombra, y el espejo en [LagoArcontes].
 */
internal object LuzArcontes {
    /** La hora del sol, sacada de dónde lo pone el motor. */
    fun horaDelSol(l: Luces): Float = 5.6f + 14.8f * ((EscenaArcontes.SOL_X0 - l.solX) / EscenaArcontes.SOL_PASO)

    /** Cuánto sol hay (0 de noche o con el cielo cubierto). */
    fun sol(l: Luces): Float = (Rayo(l).fuerza / 0.72f).coerceIn(0f, 1f)

    fun sombra(l: Luces): SombraArbel = SombraArbel(horaDelSol(l), sol(l) * ((0.55f - l.nublado) / 0.25f).coerceIn(0f, 1f))

    /** La luz de la luna: su fase, su altura, las nubes y lo de noche que es. */
    fun luna(l: Luces, fase: Float): Float =
        (EscenaArcontes.iluminada(fase) * (l.lunaAltura / 0.12f).coerceIn(0f, 1f) * (1f - l.nublado) * ((l.noche - 0.25f) / 0.55f).coerceIn(0f, 1f)).coerceIn(0f, 1f)

    /** La luz fría de la noche: la luna, o sin luna, el cielo cargado de estrellas (una noche sin luna sigue teniendo cuadro). */
    fun frio(l: Luces, luna: Float): Float = maxOf(luna, 0.32f * l.estrellas * (1f - l.nublado)).coerceIn(0f, 1f)

    /**
     * El rayo: de día, el del motor, pero con el sol enfrente por la mañana y por la tarde (las sombras vienen hacia quien
     * mira) y detrás a mediodía (se van al fondo) **[Aproximación]**; de noche, el de la luna, fría y baja.
     */
    fun rayo(l: Luces, luna: Float): Rayo {
        val d = Rayo(l)
        if (d.dia > 0.08f) {
            val g = ((l.solAltura - 0.75f) / 0.45f).coerceIn(-0.7f, 1f)
            return Rayo(d.dia, d.lat, d.cot, d.tan, d.ax, d.ay * g, d.fuerza, d.color, d.contraste)
        }
        val cruda = ((l.lunaX - 0.5f) * 2.6f).coerceIn(-1f, 1f)
        val lat = if (abs(cruda) < 0.35f) (if (cruda < 0f) -0.35f else 0.35f) else cruda
        val cot = 1.5f
        return Rayo(dia = 0f, lat = lat, cot = cot, tan = 1f / cot, ax = -lat * cot, ay = 0.2f * cot,
            fuerza = 0.42f * luna, color = Color(0xFF6E72B4), contraste = 0.3f + 0.45f * luna)
    }

    /** El rayo en la sombra del Arbel ([s] de 0 a 1): sin sol que arroje sombras y con menos contraste. */
    fun enSombra(r: Rayo, s: Float): Rayo =
        if (s <= 0.01f) r else Rayo(r.dia, r.lat, r.cot, r.tan, r.ax, r.ay, r.fuerza * (1f - s), r.color, r.contraste * (1f - 0.65f * s))

    /** El color de la sombra del Arbel: azul violeta, más caliente cuanto más baja el sol. */
    private fun colorDeSombra(v: VistaArcontes): Color = lerp(Color(0xFF6C6AA6), Color(0xFF7E6A9E), ((v.sombra.hora - 18f) / 1.5f).coerceIn(0f, 1f))

    /** Las sombras arrojadas por el sol o la luna sobre la tierra y la playa (una sola capa para todo). */
    fun DrawScope.sombrasArrojadas(v: VistaArcontes) {
        capaSombra(v.r, 1f + 0.3f * v.mediodia) { r ->
            val c = lerp(r, ColorArcontes.SOMBRA_VIOLETA, 0.55f * v.mediodia)   // a mediodía, cortas y azul violeta sobre lo blanco
            with(BarcasArcontes) { sombras(v, c) }
            with(CobertizoArcontes) { sombra(v, c) }
            with(SecaderoArcontes) { sombras(v, c) }
            with(DelanteArcontes) { sombras(v, c) }
        }
    }

    /**
     * La sombra del Arbel sobre el pueblo, la tierra y el agua, por filas: en cada fila, los tramos donde ya ha llegado, con
     * su borde roto. Una capa que multiplica; en lo que aún está al sol, con el sol bajo, un velo dorado. En el agua (y en el
     * muelle, que está en ella) no es una mancha con contorno: se borra y se vuelve a pintar como un degradado ancho y blando
     * que sigue una curva suave ([sombraEnElAgua]); el cobre del cielo aguanta en unas pocas calles lisas ([cobreEnLoLiso]).
     * Lo alto que aún da el sol se saca de la capa (queda pintado al sol) y se calienta del color del sol ([loAltoAlSol]).
     */
    fun DrawScope.sombraDelArbel(v: VistaArcontes) {
        val s = v.sombra
        if (s.cuanta <= 0.02f) return
        val c = colorDeSombra(v)
        val forma = contorno(s) ?: return
        val agua = cerrado(SitioArcontes.AGUA)
        val borde = bordeEnElAgua(s)
        val altos = if (s.hora >= 12f) altos(v) else emptyList()
        drawIntoCanvas { tela ->
            tela.saveLayer(Rect(0f, 0f, ANCHO, ALTO), Paint().apply { blendMode = BlendMode.Multiply; alpha = (0.9f * s.cuanta).coerceIn(0f, 1f) })
            drawPath(forma, c)
            // La penumbra: ancha, el borde se aclara poco a poco hacia fuera (sin arista ni raya oscura de contorno).
            for ((ancho, f) in listOf(26f to 0.1f, 18f to 0.12f, 11f to 0.16f, 5f to 0.22f)) drawPath(forma, Color.Black.a(f), style = androidx.compose.ui.graphics.drawscope.Stroke(ancho), blendMode = BlendMode.DstOut)
            clipPath(agua) { sombraEnElAgua(borde, c) }
            for (a in altos) encendido(v, a) { q0, q1, f -> drawLine(Color.Black.a(f), q0, q1, a.grueso + 0.8f, blendMode = BlendMode.DstOut) }
            tela.restore()
        }
        clipPath(agua) { clipPath(enElAgua(borde, 0.6f)) { cobreEnLoLiso(v) } }
        loAltoAlSol(v, altos)
        doradoAlSol(v)
    }

    /**
     * Algo alto: dónde pisa el suelo ([suelo], donde se mira cuándo llega la sombra), de dónde a dónde va, su grueso y, si
     * hace falta, la cara donde se recorta ([dentro]).
     */
    class Alto(val suelo: Offset, val de: Offset, val a: Offset, val grueso: Float, val dentro: List<Offset>? = null)

    /** Las horas que tarda la sombra en subir una unidad del lienzo por algo alto **[Aproximación]**. */
    private const val SUBE_POR_UNIDAD = 0.012f

    /** Lo alto del cuadro: los palos de la red, los palos y las vergas de las barcas varadas y la torre. */
    private fun altos(v: VistaArcontes): List<Alto> {
        val altos = ArrayList<Alto>()
        altos += Alto(SitioArcontes.PIE_RED_1, SitioArcontes.PIE_RED_1, SitioArcontes.PALO_RED_1, 3f)
        altos += Alto(SitioArcontes.PIE_RED_2, SitioArcontes.PIE_RED_2, SitioArcontes.PALO_RED_2, 2.4f)
        altos += BarcasArcontes.altos(v)
        val torre = PuebloArcontes.TORRE; val pie = Offset(torre.x + torre.ancho * 0.6f, torre.y)
        altos += Alto(pie, pie + Offset(0f, 1f), pie + Offset(0f, -torre.alto - 6f), 40f, PuebloArcontes.caraDeLaTorre())
        return altos
    }

    /**
     * Lo alto sigue al sol: la sombra del Arbel llega primero al pie de las cosas y sube por ellas (la base en sombra, lo
     * alto encendido). [hacer] recibe cada trozo de [a] que aún da el sol, con cuánto (de 0 a 1), recortado a su cara.
     */
    private fun DrawScope.encendido(v: VistaArcontes, a: Alto, hacer: DrawScope.(Offset, Offset, Float) -> Unit) {
        val s = v.sombra
        val atraso = s.hora + s.borde(a.suelo.x, a.suelo.y) - s.llega(a.suelo.x, a.suelo.y)       // las horas desde que la sombra llegó al pie
        val n = 12
        fun trozos() {
            for (k in 0 until n) {
                val q0 = Offset(a.de.x + (a.a.x - a.de.x) * k / n, a.de.y + (a.a.y - a.de.y) * k / n)
                val q1 = Offset(a.de.x + (a.a.x - a.de.x) * (k + 1) / n, a.de.y + (a.a.y - a.de.y) * (k + 1) / n)
                val q = Offset((q0.x + q1.x) * 0.5f, (q0.y + q1.y) * 0.5f)
                val sol = (((a.suelo.y - q.y) * SUBE_POR_UNIDAD - atraso) / 0.1f).coerceIn(0f, 1f)
                val tapado = if (sombraAqui(s, q.x, q.y) > 0f) (s.en(q.x, q.y) / s.cuanta).coerceIn(0.4f, 1f) else 0f
                val f = sol * tapado
                if (f > 0.02f) hacer(q0, q1, f)
            }
        }
        val dentro = a.dentro
        if (dentro != null) clipPath(cerrado(dentro)) { trozos() } else trozos()
    }

    /**
     * Lo alto encendido de verdad: ya sacado de la sombra, se calienta del color del sol de esa hora (que se pone detrás
     * del Arbel, a la izquierda) y, en los palos, el filo que mira al sol brilla.
     */
    private fun DrawScope.loAltoAlSol(v: VistaArcontes, altos: List<Alto>) {
        if (altos.isEmpty()) return
        val s = v.sombra
        val calido = lerp(v.l.solColor, ColorArcontes.LLAMA, 0.3f); val filo = lerp(calido, Color.White, 0.45f)
        for (a in altos) encendido(v, a) { q0, q1, f ->
            drawLine(calido.a(0.6f * f * s.cuanta), q0, q1, a.grueso, blendMode = BlendMode.Overlay)
            if (a.grueso < 10f) drawLine(filo.a(0.7f * f * s.cuanta), q0 + Offset(-a.grueso * 0.3f, 0f), q1 + Offset(-a.grueso * 0.3f, 0f), maxOf(0.5f, a.grueso * 0.3f))
        }
    }

    /** La x del borde de la sombra en el agua, fila a fila (cada 4 unidades), suavizada: una curva, no la rejilla. */
    private fun bordeEnElAgua(s: SombraArbel): Pair<List<Float>, List<Float>> {
        val ys = ArrayList<Float>(); val crudo = ArrayList<Float>()
        var y = LagoArcontes.LINEA - 2f
        while (y <= ALTO + 6f) { ys += y; crudo += tramo(s, y)?.second?.coerceAtMost(ANCHO + 90f) ?: -80f; y += 4f }
        // Suavizada, y con la forma del perfil del cantil: un lomo largo (la meseta) y un saliente (la pared).
        val liso = crudo.indices.map { i ->
            var suma = 0f; for (j in i - 5..i + 5) suma += crudo[j.coerceIn(0, crudo.size - 1)]
            val prof = ((ys[i] - LagoArcontes.LINEA) / (ALTO - LagoArcontes.LINEA)).coerceIn(0f, 1f)
            suma / 11f + 14f * sin(prof * 3.4f + 0.3f) - 6f * sin(prof * 8.5f)
        }
        return ys to liso
    }

    /**
     * Lo que queda a la izquierda del borde en el agua, corrido hacia fuera (1 − [f]) del ancho del degradado: con [f] 1, justo
     * hasta donde llega la sombra (como en la tierra de al lado); con 0, todo el ancho del degradado más allá.
     */
    private fun enElAgua(borde: Pair<List<Float>, List<Float>>, f: Float): androidx.compose.ui.graphics.Path {
        val (ys, xs) = borde
        val puntos = ys.indices.map { i ->
            val prof = ((ys[i] - LagoArcontes.LINEA) / (ALTO - LagoArcontes.LINEA)).coerceIn(0f, 1f)
            Offset(xs[i] + (28f + 96f * prof) * (1f - f), ys[i])
        }
        return suave(listOf(Offset(-20f, ys.first())) + puntos + listOf(Offset(-20f, ys.last())), cerrar = true, tension = 0.3f)
    }

    /**
     * La sombra en el agua: se borra la mancha y se pinta un degradado ancho y blando (de 16 unidades lejos a 90 a los pies),
     * en capas que se corren, más fuerte cerca que lejos.
     */
    private fun DrawScope.sombraEnElAgua(borde: Pair<List<Float>, List<Float>>, c: Color) {
        drawRect(Color.Black, blendMode = BlendMode.DstOut)
        val tinta = Brush.verticalGradient(0f to c.a(0.55f), 0.5f to c.a(0.85f), 1f to c, startY = LagoArcontes.LINEA, endY = ALTO)
        val capas = 11
        for (k in 0 until capas) drawPath(enElAgua(borde, k / (capas - 1f)), tinta, alpha = 0.2f)
    }

    /**
     * El cobre en lo liso: por la tarde, en la sombra del agua, las calles sin viento siguen copiando el cielo encendido de
     * enfrente; tres o cuatro calles largas y desiguales, rotas en dos trozos que se apagan en las puntas, más con calma.
     */
    private fun DrawScope.cobreEnLoLiso(v: VistaArcontes) {
        val tarde = ((v.sombra.hora - 17.6f) / 1.2f).coerceIn(0f, 1f) * v.sombra.cuanta * (1f - 0.6f * v.viento)
        if (tarde <= 0.02f) return
        val az = v.azar("lisas"); val cobre = lerp(ColorArcontes.COBRE, v.l.bajo, 0.2f)
        val n = 3 + (az.real() * 1.99f).toInt()
        repeat(n) {
            val y = az.entre(124f, 232f); val prof = (y - LagoArcontes.LINEA) / (ALTO - LagoArcontes.LINEA)
            val x = az.entre(230f, 330f); val largo = az.entre(90f, 190f) * (0.55f + prof)
            for (k in 0..1) {
                val a0 = x + largo * (-0.5f + 0.56f * k); val b = a0 + largo * az.entre(0.36f, 0.5f); val dy = az.entre(-0.5f, 0.5f) * (1f + 3f * prof)
                val a = maxOf(a0, SitioArcontes.orillaEn(y + dy) + 16f)                    // en el agua abierta: no por encima de las cañas
                if (b - a < 12f || (y > 205f && b > 255f)) continue                       // ni por el muelle
                val tinta = if (k == 0) lerp(cobre, ColorArcontes.LLAMA, 0.3f) else cobre
                drawLine(Brush.horizontalGradient(0f to tinta.a(0f), 0.4f to tinta.a(0.55f * tarde), 0.7f to tinta.a(0.45f * tarde), 1f to tinta.a(0f), startX = a, endX = b),
                    Offset(a, y + dy), Offset(b, y + dy), 0.7f + 3f * prof, StrokeCap.Round)
            }
        }
    }

    /** El tramo de la fila [y] que ya está en sombra: desde dónde hasta dónde (el cruce, interpolado), o null. */
    private fun tramo(s: SombraArbel, y: Float): Pair<Float, Float>? {
        var xa = Float.NaN; var xb = Float.NaN
        var x = -6f; var antes = sombraAqui(s, x, y)
        if (antes > 0f) xa = x
        while (x < ANCHO + 6f) {
            val sig = x + 3f; val f = sombraAqui(s, sig, y)
            if (antes <= 0f && f > 0f && xa.isNaN()) xa = x + 3f * (-antes / (f - antes)).coerceIn(0f, 1f)
            if (antes > 0f && f <= 0f) xb = x + 3f * (antes / (antes - f)).coerceIn(0f, 1f)
            antes = f; x = sig
        }
        if (xa.isNaN()) return null
        return xa to (if (xb.isNaN() || xb < xa) ANCHO + 6f else xb)
    }

    /** El contorno de la sombra: los tramos de cada fila, con eso un contorno suave. Null si aún no hay sombra. */
    fun contorno(s: SombraArbel): androidx.compose.ui.graphics.Path? {
        val izq = ArrayList<Offset>(); val der = ArrayList<Offset>()
        var y = 100f
        while (y <= ALTO + 6f) {
            tramo(s, y)?.let { (xa, xb) -> izq += Offset(xa, y); der += Offset(xb, y) }
            y += 3f
        }
        if (izq.size < 2) return null
        return suave(izq + der.reversed(), cerrar = true, tension = 0.4f)
    }

    /** Cuánto le sobra a ([x], [y]) para estar en sombra (positivo: ya está), con el borde roto; por encima de los montes, nunca. */
    private fun sombraAqui(s: SombraArbel, x: Float, y: Float): Float {
        if (y < cimaEn(x)) return -1f
        val h = s.hora + s.borde(x, y)
        if (s.hora < 7f) return maxOf(h - s.llega(x, y), s.sale(y) - s.hora)
        return h - s.llega(x, y)
    }

    /** Lo alto de lo que hay en el fondo en [x] (el Arbel, las lomas, los montes): por encima, cielo. */
    private fun cimaEn(x: Float): Float = when {
        x < 186f -> 125f                     // el Arbel se ilumina con su propio pincel; la sombra empieza en su pie
        x < 252f -> 116f
        else -> SitioArcontes.MONTES.minByOrNull { abs(it.x - x) }?.y?.plus(1f) ?: 112f
    }

    /** Con el sol bajo, lo que aún está al sol se calienta (oro), y más la pared del Arbel por la mañana. */
    private fun DrawScope.doradoAlSol(v: VistaArcontes) {
        val bajo = (1f - v.l.solAltura / 0.55f).coerceIn(0f, 1f) * v.sombra.cuanta
        if (bajo < 0.05f) return
        val tarde = v.sombra.hora > 13f
        val c = lerp(v.l.solColor, Color(0xFFFFB25A), 0.4f)
        if (tarde) mancha(Offset(330f, 113f), 70f, 10f, c, 0.35f * bajo)                   // los montes de enfrente, lo último encendido
        else mancha(Offset(150f, 150f), 120f, 40f, c, 0.12f * bajo)
    }

    /**
     * Las lumbres de la orilla (la parte quieta: los halos y los charcos de luz; las llamas tiemblan en [vivo]): las
     * lámparas del pueblo y su reflejo, las antorchas de las barcas, las fogatas de los de fuera, la lámpara del secadero,
     * el punto de la cueva y la luz del monte.
     */
    fun DrawScope.lumbres(v: VistaArcontes) {
        if (v.noche < 0.05f && EscenaArcontes.oscuridad(v.m) < 0.3f) return
        with(PuebloArcontes) { lumbres(v) }
        with(BarcasArcontes) { lumbres(v) }
        with(CobertizoArcontes) { lumbre(v) }
        DelanteArcontes.lumbreDelObjeto(v)?.let { (c, f) -> resplandor(c, 44f, 0.3f * f, ColorArcontes.LLAMA) }       // la lámpara del objeto, en el aire
        with(LejosArcontes) { lucesDelMonte(v) }
    }

    /** Un punto de lumbre con su halo: lo que usan las lámparas, las antorchas y las fogatas. */
    fun DrawScope.punto(en: Offset, radio: Float, fuerza: Float, color: Color = ColorArcontes.LLAMA) {
        if (fuerza <= 0.02f) return
        resplandor(en, radio * 5f, 0.55f * fuerza, color)
        drawCircle(lerp(color, Color.White, 0.55f).a(fuerza), radio, en)
    }

    /** El reflejo largo y tembloroso de una lumbre en el agua negra (la parte quieta). */
    fun DrawScope.columna(pie: Offset, alto: Float, fuerza: Float, color: Color = ColorArcontes.LLAMA) {
        if (fuerza <= 0.02f) return
        var y = pie.y + 1.2f; var i = 0
        while (y < pie.y + alto) {
            val k = (y - pie.y) / alto
            val w = 0.6f + 2.2f * k + 0.8f * sin(i * 2.3f)
            drawLine(color.a(fuerza * (0.7f - 0.6f * k)), Offset(pie.x - w + sin(i * 1.7f) * 0.8f, y), Offset(pie.x + w + sin(i * 1.7f) * 0.8f, y), 0.8f, StrokeCap.Round, blendMode = BlendMode.Screen)
            y += 1.6f + 1.4f * k; i++
        }
    }

    /**
     * La luz en el aire: por la mañana, el vaho dorado sobre el lago a contraluz; al atardecer, los abanicos de rayos por
     * encima del Arbel, que se ven en el humo de las cocinas; a mediodía, el calor que tiembla sobre la playa (un velo).
     */
    fun DrawScope.aire(v: VistaArcontes) {
        val l = v.l; val sol = sol(l)
        if (sol < 0.05f || l.nublado > 0.5f) return
        val h = v.sombra.hora
        if (h < 9f) {
            val k = sol * (1f - ((h - 6f) / 3f).coerceIn(0f, 1f) * 0.6f)
            drawRect(Brush.verticalGradient(0f to Color.Transparent, 0.45f to lerp(l.solColor, Color.White, 0.3f).a(0.16f * k), 1f to Color.Transparent, startY = 96f, endY = 150f),
                Offset(200f, 96f), Size(180f, 54f), blendMode = BlendMode.Screen)
        }
        if (h > 18.4f && h < 20.3f) abanicos(v, sol * ((20.3f - h) / 0.6f).coerceIn(0f, 1f) * ((h - 18.4f) / 0.4f).coerceIn(0f, 1f))
    }

    /** Los rayos que salen por detrás del Arbel al ponerse el sol: anchos, tenues, abiertos en abanico hacia la derecha. */
    private fun DrawScope.abanicos(v: VistaArcontes, fuerza: Float) {
        if (fuerza < 0.03f) return
        val o = Offset(130f, 46f); val c = lerp(v.l.solColor, Color(0xFFFFD9A0), 0.4f)
        val az = v.azar("abanicos")
        clipPath(cerrado(listOf(Offset(128f, 0f), Offset(ANCHO, 0f), Offset(ANCHO, 140f)) + SitioArcontes.ARBEL.filter { it.x >= 131f }.reversed())) {
            repeat(7) { i ->
                val ang = -0.35f + 0.16f * i + az.entre(-0.04f, 0.04f); val largo = 260f
                val fin = Offset(o.x + largo * kotlin.math.cos(ang), o.y + largo * sin(ang))
                val ancho = az.entre(6f, 16f)
                drawLine(Brush.linearGradient(listOf(c.a(0.16f * fuerza), Color.Transparent), o, fin), o, fin, ancho, blendMode = BlendMode.Screen)
            }
        }
    }

    /** Lo que se mueve de la luz: las llamas de las lámparas, de las antorchas y de las fogatas, y sus reflejos. */
    fun DrawScope.vivo(v: VistaArcontes, reloj: Float) {
        if (v.noche < 0.05f && EscenaArcontes.oscuridad(v.m) < 0.3f) return
        with(PuebloArcontes) { vivo(v, reloj) }
        with(BarcasArcontes) { vivo(v, reloj) }
    }
}
