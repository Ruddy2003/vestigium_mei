package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Luces
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.vidas.Azar
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * La cámara del cuarto del círculo: de agujero, en metros, como la de Laboratorio y la de Art déco. Quien mira está
 * **sentado en el ruedo**, en su sitio, con los ojos a 0,95 m y la lámpara a metro y medio delante; mira hacia el rincón de
 * enfrente, un poco a la derecha: la pared de la ventana sube a la derecha, la de la puerta a la izquierda, el techo es una
 * franja de vigas arriba y el rincón cae hacia x 167. Lo que está a menos de un metro (nuestra estera) queda bajo el borde.
 *
 * Los ejes del cuarto ([V3]): x (aquí, «u») a lo largo de la pared de la ventana, desde el rincón; y hacia arriba; z («v») a lo
 * largo de la pared de la puerta, desde el rincón. El cuarto mide 4,8 × 4,2 m y 2,15 de alto (un cuarto de atrás, bajo).
 */
internal object CamCirculo {
    const val F = 215f
    const val CX = 190f
    const val CY = 82f
    const val OJO = 0.95f
    const val CU = 3.5f
    const val CV = 2.95f
    private val ANGULO = atan2(-CV, -CU) + Math.toRadians(6.0).toFloat()

    /** Hacia la derecha de quien mira, en el suelo (para lo que se estira de lado, como las sombras con viento). */
    val DERECHA: V3 get() = V3(-sin(ANGULO), 0f, cos(ANGULO))
    private val FX = cos(ANGULO); private val FZ = sin(ANGULO)
    private val RX = -FZ; private val RZ = FX

    /** Hacia quien mira, en el suelo (lo que da la cara). */
    val HACIA_QUIEN: V3 get() = V3(-FX, 0f, -FZ)

    /** Lo hondo que está [w] delante de quien mira (metros). */
    fun hondo(w: V3): Float = (w.x - CU) * FX + (w.z - CV) * FZ

    fun p(w: V3): Offset {
        val du = w.x - CU; val dv = w.z - CV
        val x = du * RX + dv * RZ; val z = (du * FX + dv * FZ).coerceAtLeast(0.05f)
        return Offset(CX + F * x / z, CY - F * (w.y - OJO) / z)
    }

    fun p(u: Float, y: Float, v: Float): Offset = p(V3(u, y, v))

    /** Unidades del lienzo por metro a la hondura de [w]. */
    fun k(w: V3): Float = F / hondo(w).coerceAtLeast(0.05f)

    fun forma(puntos: List<V3>): Path = poligono(puntos.map { p(it) })

    /** El punto del suelo que se ve en [en] (para la luz del gato). */
    fun enElSuelo(en: Offset): V3 = enAltura(en, 0f)

    /** El punto a [alto] metros del suelo que se ve en [en] (el gato en el poyo pisa a su altura, no en el suelo de detrás). */
    fun enAltura(en: Offset, alto: Float): V3 {
        val z = F * (OJO - alto) / (en.y - CY).coerceAtLeast(20f)
        val x = (en.x - CX) * z / F
        return V3(CU + x * RX + z * FX, alto, CV + x * RZ + z * FZ)
    }
}

/**
 * La paleta del cuarto: la de la orilla ([ColorArcontes]: la piedra negra, el adobe, el barro, el junco, el lino) y lo propio
 * de una casa de pueblo por dentro **[Diseño propio]**: la cal vieja, la tierra apisonada, las vigas de troncos, el cañizo,
 * el trapo de lino crudo, las esteras, los pellejos, los mantos teñidos (el rojo, el azul de las madejas de Judit) y lo que
 * cuelga (cebollas, higos, hierbas).
 */
internal object ColorCirculo {
    val CAL = Color(0xFFE6DDCB)
    val ADOBE = ColorArcontes.ADOBE
    val BARRO = Color(0xFF9A6E4C)
    val PIEDRA = ColorArcontes.BASALTO
    val TIERRA = Color(0xFF8E7356)
    val TIERRA_GASTADA = Color(0xFFA08664)
    val VIGA = Color(0xFF5E4330)
    val CANIZO = Color(0xFFA48A5E)
    val TABLA = Color(0xFF6E5038)
    val TRAPO = Color(0xFFD9C9A4)
    val JUNCO = Color(0xFFC0A266)
    val JUNCO_OSCURO = Color(0xFF8E7444)
    val PELLEJO = Color(0xFFCCBC9C)
    val PELLEJO_PARDO = Color(0xFF8A6A4C)
    val MANTO_ROJO = Color(0xFFA0442E)
    val MANTO_PARDO = Color(0xFF7A6248)
    val MANTO_AZUL = Color(0xFF3E5494)
    /** Los mantos de los sitios, cada uno de su tinte: granate, ocre de granada, añil, lana cruda. */
    val GRANATE = Color(0xFF8C2C2E)
    val OCRE = Color(0xFFC08A3A)
    val ANIL = Color(0xFF2E4A86)
    val LANA_CRUDA = Color(0xFFE0D2B2)
    val LINO = ColorArcontes.LINO
    val BARRO_COCIDO = Color(0xFFB0683E)
    val CEBOLLA = Color(0xFFCF9A58)
    val HIGO_SECO = Color(0xFF7A5642)
    val HIERBA = Color(0xFF7A9256)
    val PAPIRO = Color(0xFFE8D9AA)
    val HOLLIN = Color(0xFF1C1716)
    val CUERO = Color(0xFF7A5034)
    /** La luz de la lámpara de aceite: amarilla y caliente. */
    val LUZ = Color(0xFFFFBC6A)
    /** La sombra de la lámpara: lo que queda donde no llega es la penumbra, violeta y parda. */
    val SOMBRA = Color(0xFF5E4A6E)
}

/**
 * Todo lo que las partes del cuarto leen de un momento, calculado una vez: la lámpara (dónde, cuánta), la luz de fuera, la
 * penumbra con color y la luz de cada punto ([c]). Con [ligera] (la parte viva y la luz del gato) igual, que es barato.
 *
 * **La luz por punto** (como en Laboratorio, `VistaLab.c`): el color de una cara es su color propio por la penumbra de su
 * sitio (violeta en los rincones, azul hacia la ventana, parda cerca de la lámpara), más lo que le llega de la lámpara (con
 * la distancia y el ángulo) y del trapo de la ventana (la luz fría de fuera). Así cada cosa tiene un lado de cada luz.
 */
internal class VistaCirculo(val m: Momento, val ligera: Boolean = false) {
    val fuera: Luces = EscenaArcontes.luces(m)
    val hora: Float = m.hora.toFloat()
    val lampara: CirculoArcontes.Lampara = CirculoArcontes.lampara(m)
    val base: V3 = CirculoArcontes.dondeLaLampara(m)
    val acuesta: Float = CirculoArcontes.acuesta(m)

    /** Donde arde la mecha: en el pico de la lámpara, a unos once centímetros del suelo (la piedra, el cuerpo y la llama). */
    val llama: V3 = base + V3(0.07f + 0.03f * acuesta, 0.115f, -0.02f)

    /**
     * De dónde salen las sombras: de la llama; con la llama acostada por el aire, de más abajo y de un lado (la punta se va
     * hacia la izquierda de quien mira), así que **todas las sombras se estiran hacia el otro lado** y se alargan.
     */
    val luzDeLasSombras: V3 = llama + CamCirculo.DERECHA * (0.2f * acuesta) + V3(0f, -0.045f * kotlin.math.abs(acuesta), 0f)

    /** Cuánto se estiran de lado las sombras por metro de largo (con la llama acostada; si no, nada). */
    val estira: V3? = if (acuesta == 0f) null else CamCirculo.DERECHA * (-0.5f * acuesta)

    /** Cuánta luz da: entera, un aro por debajo del cuenco, o nada. */
    val fuerza: Float = when (lampara) {
        CirculoArcontes.Lampara.ENCENDIDA -> 1f
        CirculoArcontes.Lampara.TAPADA -> 0.07f
        CirculoArcontes.Lampara.APAGADA -> 0f
    }

    val colorFuera: Color
    val fuerzaFuera: Float

    init {
        val (c, k) = CirculoArcontes.luzDeFuera(m)
        colorFuera = c; fuerzaFuera = k
    }

    val brasero: Boolean = CirculoArcontes.brasero(m)
    val llueve: Boolean = CirculoArcontes.llueve(m)

    fun azar(vararg partes: Any): Azar = m.azar("circulo", *partes)

    /** El trapo de la ventana, que da la luz fría (su centro, del lado de dentro). */
    private val trapo = CuartoCirculo.TRAPO_CENTRO

    /**
     * Cuánto pesa la luz de fuera en el cuarto, por la hora **[Diseño propio]**: a las 19:00 el trapo arde de cobre y tiñe
     * media pared; en la hora azul, menos; de noche, la luna lo platea y sin luna casi no da.
     */
    val pesoFuera: Float = when (CirculoArcontes.fuera(m)) {
        CirculoArcontes.Fuera.COBRE -> 1.55f
        CirculoArcontes.Fuera.AZUL -> 0.95f
        CirculoArcontes.Fuera.PLATA -> 1.05f
        CirculoArcontes.Fuera.ESTRELLAS -> 0.45f
        CirculoArcontes.Fuera.GRIS -> 0.8f
    }

    /**
     * La penumbra de [w]: la luz de fondo, con color (no es negra ni gris). Cerca de la lámpara, el pardo cálido del rebote
     * llega lejos (la cal y el adobe se lo devuelven); hacia los rincones y arriba, violeta; hacia la ventana, azul.
     */
    fun penumbra(w: V3): Color {
        val dv = (w - trapo).largo(); val dl = (w - llama).largo()
        val azul = (fuerzaFuera * pesoFuera * 0.9f / (1f + (dv / 1.8f) * (dv / 1.8f))).coerceIn(0f, 0.9f)
        val calido = ((fuerza + (if (brasero) 0.25f else 0f)) / (1f + (dl / 2.3f) * (dl / 2.3f))).coerceIn(0f, 1f)
        val rincon = 1f - 0.26f * (1f - minOf(w.x, w.z) / 1.1f).coerceIn(0f, 1f) - 0.1f * (w.y / CuartoCirculo.ALTO).coerceIn(0f, 1f)
        // Sin luz de fuera (la noche sin luna) la penumbra baja mucho: queda la lámpara sola.
        val claro = 0.45f + 0.52f * (fuerzaFuera * pesoFuera).coerceAtMost(1.5f)
        val c = lerp(lerp(VIOLETA, AZUL, azul), PARDO, 0.85f * calido)
        val k = rincon * claro
        return Color((c.red * k).coerceIn(0f, 1f), (c.green * k).coerceIn(0f, 1f), (c.blue * k).coerceIn(0f, 1f))
    }

    /**
     * Cuánta luz de la lámpara le llega a [w] en una cara que mira a [n] (sin el color): cae con la distancia, pero sin
     * prisa (a dos metros aún enciende la cal), y envuelve un poco las caras de lado, como el gouache.
     */
    fun cuanto(w: V3, n: V3): Float {
        if (fuerza <= 0.001f) return 0f
        val d = llama - w; val dist = d.largo().coerceAtLeast(0.04f)
        val lam = ((n.unidad().punto(d * (1f / dist)) + 0.3f) / 1.3f).coerceAtLeast(0f)
        return 1.75f * fuerza * lam / (1f + (dist / 1.3f) * (dist / 1.3f))
    }

    /** Cuánta luz fría del trapo le llega a [w] en una cara que mira a [n]. */
    fun cuantoFrio(w: V3, n: V3): Float {
        val d = trapo - w; val dist = d.largo().coerceAtLeast(0.05f)
        val lam = ((n.unidad().punto(d * (1f / dist)) + 0.15f) / 1.15f).coerceAtLeast(0f)
        return 0.6f * fuerzaFuera * pesoFuera * lam / (1f + (dist / 1.2f) * (dist / 1.2f))
    }

    /** El color [propio] de algo que está en [w] con la cara mirando a [n]. */
    fun c(w: V3, propio: Color, n: V3): Color {
        val a = penumbra(w)
        var r = propio.red * a.red; var g = propio.green * a.green; var b = propio.blue * a.blue
        val k = cuanto(w, n)
        if (k > 0.002f) { r += (propio.red * 0.92f + 0.05f) * ColorCirculo.LUZ.red * k; g += (propio.green * 0.92f + 0.05f) * ColorCirculo.LUZ.green * k; b += (propio.blue * 0.92f + 0.05f) * ColorCirculo.LUZ.blue * k }
        val f = cuantoFrio(w, n)
        if (f > 0.002f) { r += (propio.red * 0.9f + 0.04f) * colorFuera.red * f; g += (propio.green * 0.9f + 0.04f) * colorFuera.green * f; b += (propio.blue * 0.9f + 0.04f) * colorFuera.blue * f }
        return Color(r.coerceIn(0f, 1f), g.coerceIn(0f, 1f), b.coerceIn(0f, 1f), propio.alpha)
    }

    fun c(w: V3, propio: Long, n: V3): Color = c(w, Color(propio), n)

    /** Las luces de un sitio, para lo que se pinta con las piezas de la biblioteca (el humo): su ambiente es la luz que llega ahí a algo que mira arriba y a quien mira. */
    fun luces(w: V3): Luces {
        val luz = c(w, Color.White, V3(0f, 0.6f, 1f))
        val f = fuera
        return Luces(alto = f.alto, medio = f.medio, bajo = f.bajo, ambiente = luz, bruma = Color(0xFF2A2234), brumaFuerza = 0.5f, solX = 0.5f,
            solAltura = -1f, solColor = f.solColor, solFuerza = 0f, lunaX = f.lunaX, lunaAltura = f.lunaAltura, estrellas = 0f, noche = 0.9f,
            nublado = f.nublado, eclipse = 0f)
    }

    companion object {
        val VIOLETA = Color(0xFF41365C)
        val AZUL = Color(0xFF36446E)
        val PARDO = Color(0xFF684A3A)
    }
}

/** Las ayudas de dibujo del cuarto: caras con su luz, manchas de luz tendidas en un plano y sombras proyectadas desde la llama. */
internal object PiezasCirculo {
    val ARRIBA = V3(0f, 1f, 0f)
    val ABAJO = V3(0f, -1f, 0f)
    /** Lo que mira hacia dentro desde la pared de la ventana (z+), desde la de la puerta (x+), y a quien mira. */
    val DE_LA_VENTANA = V3(0f, 0f, 1f)
    val DE_LA_PUERTA = V3(1f, 0f, 0f)
    val A_QUIEN_MIRA = CamCirculo.HACIA_QUIEN

    /** Una cara plana con el color de luz de su centro. */
    fun DrawScope.cara(v: VistaCirculo, puntos: List<V3>, propio: Color, n: V3) {
        val c = centro(puntos)
        drawPath(CamCirculo.forma(puntos), v.c(c, propio, n))
    }

    /** Una cara con el color de [a] a [b] mezclado en [pasos] (lo que cambia de luz de un lado a otro). */
    fun DrawScope.caraDegradada(v: VistaCirculo, puntos: List<V3>, propio: Color, n: V3, a: V3, b: V3, pasos: Int = 5) {
        val pa = CamCirculo.p(a); val pb = CamCirculo.p(b)
        val paradas = Array(pasos + 1) { i -> val t = i / pasos.toFloat(); t to v.c(a + (b - a) * t, propio, n) }
        drawPath(CamCirculo.forma(puntos), Brush.linearGradient(*paradas, start = pa, end = pb))
    }

    fun centro(puntos: List<V3>): V3 {
        var x = 0f; var y = 0f; var z = 0f
        for (p in puntos) { x += p.x; y += p.y; z += p.z }
        return V3(x / puntos.size, y / puntos.size, z / puntos.size)
    }

    /**
     * Una mancha redonda de borde blando tendida en un plano: su [centro] y dos radios ([e1], [e2], en metros, en el plano).
     * Se dibuja con una transformación afín (la perspectiva, aproximada en el centro: la mancha es blanda y no se nota).
     * [paradas]: alfa en el centro, en el medio y en el borde. Con [suma], se suma (luz); si no, se pinta encima.
     */
    fun DrawScope.manchaEnPlano(centro: V3, e1: V3, e2: V3, color: Color, alfa: Float, medio: Float = 0.42f, suma: Boolean = true, modo: BlendMode? = null) {
        if (alfa <= 0.004f) return
        val c = CamCirculo.p(centro); val a = CamCirculo.p(centro + e1) - c; val b = CamCirculo.p(centro + e2) - c
        val mat = Matrix().apply { values[0] = a.x; values[1] = a.y; values[4] = b.x; values[5] = b.y; values[12] = c.x; values[13] = c.y }
        val k = alfa.coerceIn(0f, 1f)
        val bm = modo ?: if (suma) BlendMode.Plus else BlendMode.SrcOver
        withTransform({ transform(mat) }) {
            drawCircle(Brush.radialGradient(0f to color.copy(alpha = k), medio to color.copy(alpha = k * 0.42f), 1f to color.copy(alpha = 0f), center = Offset.Zero, radius = 1f),
                radius = 1f, center = Offset.Zero, blendMode = bm)
        }
    }

    // ---------------------------------------------------------------- Sombras proyectadas

    /** Un plano del cuarto donde caen las sombras: el suelo, el techo y las dos paredes que se ven. */
    enum class Plano { SUELO, TECHO, VENTANA, PUERTA }

    /** El eje que es fijo en cada plano (0, x; 1, y; 2, z) y cuánto vale. */
    private fun ejeDe(p: Plano): Int = when (p) { Plano.SUELO, Plano.TECHO -> 1; Plano.VENTANA -> 2; Plano.PUERTA -> 0 }
    private fun valor(p: Plano): Float = when (p) { Plano.SUELO -> 0f; Plano.TECHO -> CuartoCirculo.ALTO; Plano.VENTANA -> 0f; Plano.PUERTA -> 0f }
    private fun V3.en(e: Int): Float = if (e == 0) x else if (e == 1) y else z
    private fun V3.sinEje(e: Int): V3 = if (e == 0) V3(0f, y, z) else if (e == 1) V3(x, 0f, z) else V3(x, y, 0f)

    /**
     * La sombra que la luz en [luz] echa de un contorno ([contorno], en metros) sobre el [plano]: cada punto se lleva por el
     * rayo desde la luz hasta el plano. Lo que no llegaría nunca al plano (el rayo se aleja) se recorta antes; lo que se
     * acerca demasiado a quien mira se para. Con [estira] (la llama acostada por el aire), cada punto de la sombra se corre
     * además de lado, tanto más cuanto más lejos queda de lo que la tumba: la sombra se estira hacia ese lado. Devuelve null
     * si no cae nada.
     */
    fun sombraEn(plano: Plano, luz: V3, contorno: List<V3>, estira: V3? = null): Path? = sombraEn(ejeDe(plano), valor(plano), luz, contorno, estira)

    /** Lo mismo sobre cualquier plano de los ejes: donde el eje [e] (0, x; 1, y; 2, z) vale [valor] (la cara de una cosa, como el poyo). */
    fun sombraEn(e: Int, valor: Float, luz: V3, contorno: List<V3>, estira: V3? = null): Path? {
        val la = luz.en(e); val hacia = valor - la
        if (kotlin.math.abs(hacia) < 0.01f) return null
        val signo = if (hacia > 0f) 1f else -1f
        fun f(q: V3) = (q.en(e) - la) * signo - 0.012f
        // Sutherland–Hodgman contra el semiespacio de lo que va hacia el plano.
        val dentro = ArrayList<V3>()
        for (i in contorno.indices) {
            val a = contorno[i]; val b = contorno[(i + 1) % contorno.size]
            val fa = f(a); val fb = f(b)
            if (fa >= 0f) dentro += a
            if ((fa >= 0f) != (fb >= 0f)) dentro += a + (b - a) * (fa / (fa - fb))
        }
        if (dentro.size < 3) return null
        val hl = CamCirculo.hondo(luz)
        val puntos = dentro.map { q ->
            var t = (hacia / (q.en(e) - la)).coerceIn(0f, 14f)
            val hq = CamCirculo.hondo(q)
            if (hq < hl) t = minOf(t, (hl - 0.45f) / (hl - hq))
            val s = luz + (q - luz) * t
            // Con viento, corrida de lado sin salirse del plano.
            CamCirculo.p(if (estira == null) s else s + estira.sinEje(e) * (s - q).largo())
        }
        return poligono(puntos)
    }

    /**
     * La sombra del contorno sobre los cuatro planos, cada una recortada a su plano, con su penumbra. [c] es la brocha de la
     * capa de sombras: más fuerte cerca de la lámpara, donde lo que quita es mucha luz, y más floja lejos.
     */
    private val PENUMBRA = listOf(3.2f to 0.16f, 2f to 0.22f, 1f to 0.3f)

    fun DrawScope.sombraEnElCuarto(luz: V3, contorno: List<V3>, planos: List<Plano> = Plano.entries, blanda: Float = 1.6f, estira: V3? = null, c: (Plano) -> Brush) {
        for (pl in planos) {
            val s = sombraEn(pl, luz, contorno, estira) ?: continue
            val brocha = c(pl)
            clipPath(CuartoCirculo.formaDe(pl)) {
                // La penumbra en tres pasos (la llama no es un punto): de fuera a dentro, cada vez más.
                for ((ancho, alfa) in PENUMBRA) drawPath(s, brocha, alpha = alfa, style = Stroke(blanda * ancho, join = StrokeJoin.Round))
                drawPath(s, brocha)
            }
        }
    }

    /** Un contorno vertical para la sombra de una cosa redonda que pisa en [pie]: su perfil (alto, medio ancho) puesto de cara a la luz. */
    fun perfil(luz: V3, pie: V3, perfil: List<Pair<Float, Float>>): List<V3> {
        val dx = pie.x - luz.x; val dz = pie.z - luz.z; val l = kotlin.math.sqrt(dx * dx + dz * dz).coerceAtLeast(0.01f)
        val px = -dz / l; val pz = dx / l
        val ida = perfil.map { (h, r) -> V3(pie.x + px * r, pie.y + h, pie.z + pz * r) }
        val vuelta = perfil.reversed().map { (h, r) -> V3(pie.x - px * r, pie.y + h, pie.z - pz * r) }
        return ida + vuelta
    }
}
