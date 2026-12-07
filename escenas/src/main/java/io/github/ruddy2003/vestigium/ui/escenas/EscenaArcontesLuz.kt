package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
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
        capaSombra(v.r, 1f + 0.3f * v.mediodia) { c ->
            with(BarcasArcontes) { sombras(v, c) }
            with(CobertizoArcontes) { sombra(v, c) }
            with(SecaderoArcontes) { sombras(v, c) }
            with(DelanteArcontes) { sombras(v, c) }
        }
    }

    /**
     * La sombra del Arbel sobre el pueblo, la tierra y el agua, por filas: en cada fila, los tramos donde ya ha llegado, con
     * su borde roto. Una capa que multiplica; en lo que aún está al sol, con el sol bajo, un velo dorado. En el agua no es
     * una mancha con contorno: se borra y se vuelve a pintar a bandas horizontales ([bandasEnElAgua]), y el cobre del
     * cielo aguanta en las calles lisas ([cobreEnLoLiso]).
     */
    fun DrawScope.sombraDelArbel(v: VistaArcontes) {
        val s = v.sombra
        if (s.cuanta <= 0.02f) return
        val c = colorDeSombra(v)
        val forma = contorno(s) ?: return
        val agua = cerrado(SitioArcontes.AGUA); val espigon = cerrado(PatioArcontes.espigon())
        drawIntoCanvas { tela ->
            tela.saveLayer(Rect(0f, 0f, ANCHO, ALTO), Paint().apply { blendMode = BlendMode.Multiply; alpha = (0.9f * s.cuanta).coerceIn(0f, 1f) })
            drawPath(forma, c)
            // La penumbra: el borde se aclara hacia fuera (sin raya oscura de contorno).
            drawPath(forma, Color.Black.a(0.22f), style = androidx.compose.ui.graphics.drawscope.Stroke(7f), blendMode = BlendMode.DstOut)
            drawPath(forma, Color.Black.a(0.3f), style = androidx.compose.ui.graphics.drawscope.Stroke(3.5f), blendMode = BlendMode.DstOut)
            clipPath(agua) { clipPath(espigon, ClipOp.Difference) { bandasEnElAgua(s, c) } }
            tela.restore()
        }
        clipPath(agua) { clipPath(espigon, ClipOp.Difference) { clipPath(forma) { cobreEnLoLiso(v) } } }
        loAltoAlSol(v)
        doradoAlSol(v)
    }

    /** Algo alto: dónde pisa el suelo ([suelo], donde se mira cuándo llega la sombra), de dónde a dónde va y su grueso. */
    class Alto(val suelo: Offset, val de: Offset, val a: Offset, val grueso: Float)

    /** Las horas que tarda la sombra en subir una unidad del lienzo por algo alto **[Aproximación]**. */
    private const val SUBE_POR_UNIDAD = 0.012f

    /**
     * Lo alto sigue al sol: la sombra del Arbel llega primero al pie de las cosas y sube por ellas (la base en sombra, lo
     * alto encendido). Los palos de la red, los palos y las vergas de las barcas y la torre, que la mancha de la sombra ha
     * tapado enteros, se vuelven a encender a trozos donde aún les da el sol.
     */
    private fun DrawScope.loAltoAlSol(v: VistaArcontes) {
        val s = v.sombra
        if (s.hora < 12f) return
        val altos = ArrayList<Alto>()
        altos += Alto(SitioArcontes.PIE_RED_1, SitioArcontes.PIE_RED_1, SitioArcontes.PALO_RED_1, 3f)
        altos += Alto(SitioArcontes.PIE_RED_2, SitioArcontes.PIE_RED_2, SitioArcontes.PALO_RED_2, 2.4f)
        altos += BarcasArcontes.altos(v)
        for (a in altos) alto(v, a)
        val torre = PuebloArcontes.TORRE; val pie = Offset(torre.x + torre.ancho * 0.6f, torre.y)
        clipPath(cerrado(PuebloArcontes.caraDeLaTorre())) { alto(v, Alto(pie, pie + Offset(0f, 1f), pie + Offset(0f, -torre.alto - 6f), 40f)) }
    }

    private fun DrawScope.alto(v: VistaArcontes, a: Alto) {
        val s = v.sombra
        val atraso = s.hora + s.borde(a.suelo.x, a.suelo.y) - s.llega(a.suelo.x, a.suelo.y)       // las horas desde que la sombra llegó al pie
        val calido = lerp(v.l.solColor, ColorArcontes.LLAMA, 0.35f)
        val n = 12
        for (k in 0 until n) {
            val q0 = Offset(a.de.x + (a.a.x - a.de.x) * k / n, a.de.y + (a.a.y - a.de.y) * k / n)
            val q1 = Offset(a.de.x + (a.a.x - a.de.x) * (k + 1) / n, a.de.y + (a.a.y - a.de.y) * (k + 1) / n)
            val q = Offset((q0.x + q1.x) * 0.5f, (q0.y + q1.y) * 0.5f)
            val sol = (((a.suelo.y - q.y) * SUBE_POR_UNIDAD - atraso) / 0.1f).coerceIn(0f, 1f)
            val tapado = if (sombraAqui(s, q.x, q.y) > 0f) (s.en(q.x, q.y) / s.cuanta).coerceIn(0.4f, 1f) else 0f
            val f = sol * tapado
            if (f > 0.02f) drawLine(calido.a(0.52f * f * s.cuanta), q0, q1, a.grueso, blendMode = BlendMode.Screen)       // aclara sin borrar la materia
        }
    }

    /**
     * La sombra en el agua: se borra la mancha y se pinta fila a fila, bandas horizontales de ancho y fuerza desiguales, a
     * veces con un hilo de agua entre ellas, más finas, más juntas y más apagadas cuanto más lejos, y con las dos puntas de cada banda en degradado (el borde
     * blando, de 6 a 16 unidades). Las bandas de arriba se encienden poco a poco, según va llegando la sombra.
     */
    private fun DrawScope.bandasEnElAgua(s: SombraArbel, c: Color) {
        drawRect(Color.Black, blendMode = BlendMode.DstOut)
        var y = LagoArcontes.LINEA + 0.3f; var i = 0
        while (y < ALTO + 2f) {
            val prof = ((y - LagoArcontes.LINEA) / (ALTO - LagoArcontes.LINEA)).coerceIn(0f, 1f)
            val paso = (0.8f + 4.4f * prof) * (0.75f + 0.5f * (0.5f + 0.5f * sin(i * 1.37f + 0.3f)))
            val hueco = if (prof > 0.2f && sin(i * 2.71f + 1.1f) > 0.6f) 0.35f else -0.06f            // casi siempre juntas; a veces, un hilo de agua
            val t = tramo(s, y)
            if (t != null) {
                val (xa, xb0) = t
                val xb = if (xb0 > ANCHO) xb0 else xb0 + (6f + 14f * prof) * (sin(i * 1.93f + 0.4f) + 0.5f * sin(i * 0.61f))   // las puntas, desiguales
                val medio = (maxOf(xa, 190f) + minOf(xb, ANCHO)) * 0.5f
                val llegada = (s.en(medio, y) / s.cuanta).coerceIn(0f, 1f)
                val fuerza = (0.5f + 0.45f * prof) * (0.74f + 0.26f * sin(i * 0.83f + 0.7f)) * (0.35f + 0.65f * llegada)
                val blando = 10f + 18f * prof
                val desde = xa - blando * 0.5f; val hasta = xb + blando * 0.5f
                val f = (blando / (hasta - desde)).coerceIn(0f, 0.5f)
                val tinta = Brush.horizontalGradient(0f to c.a(0f), f to c.a(fuerza), (1f - f) to c.a(fuerza), 1f to c.a(0f), startX = desde, endX = hasta)
                drawLine(tinta, Offset(desde, y + paso * 0.5f), Offset(hasta, y + paso * 0.5f), paso * (1f - hueco))
            }
            y += paso; i++
        }
    }

    /**
     * El cobre en lo liso: por la tarde, en la sombra del agua, las calles sin viento siguen copiando el cielo encendido de
     * enfrente; unas rayas largas de cobre, más con calma.
     */
    private fun DrawScope.cobreEnLoLiso(v: VistaArcontes) {
        val tarde = ((v.sombra.hora - 17.6f) / 1.2f).coerceIn(0f, 1f) * v.sombra.cuanta * (1f - 0.6f * v.viento)
        if (tarde <= 0.02f) return
        val az = v.azar("lisas"); val cobre = lerp(ColorArcontes.COBRE, v.l.bajo, 0.25f)
        repeat(6) {
            val y = az.entre(123f, 240f); val prof = (y - LagoArcontes.LINEA) / (ALTO - LagoArcontes.LINEA)
            val x = az.entre(215f, 370f); val largo = az.entre(40f, 120f) * (0.5f + prof)
            for (k in 0..2) {                                                     // la calle, rota en dos o tres trozos que se apagan en las puntas
                val a = x + largo * (-0.5f + 0.36f * k); val b = a + largo * az.entre(0.18f, 0.32f); val dy = az.entre(-0.4f, 0.4f) * (1f + 3f * prof)
                val tinta = if (k == 1) lerp(cobre, ColorArcontes.LLAMA, 0.35f) else cobre
                drawLine(Brush.horizontalGradient(0f to tinta.a(0f), 0.5f to tinta.a(0.5f * tarde), 1f to tinta.a(0f), startX = a, endX = b),
                    Offset(a, y + dy), Offset(b, y + dy), 0.5f + 2.4f * prof)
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
