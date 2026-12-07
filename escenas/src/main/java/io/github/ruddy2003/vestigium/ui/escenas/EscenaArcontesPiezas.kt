package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Luces
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Pincel
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Rayo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.grano
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Clima

/**
 * Los sitios fijos de la orilla de Magdala, en unidades del lienzo (380 × 285). Quien mira está de pie en el secadero, al
 * nivel del agua (los ojos a 1,6 m, [OJO]), mirando al nordeste: a la izquierda el Arbel, al centro el pueblo con la torre
 * junto al agua y, a la derecha, el lago y los montes de la otra orilla. Lo de delante (las tinas, los cañizos, la piedra
 * de abrir, los sacos) se pone en metros y se proyecta con [en], a la altura de los ojos: lo que llega al pecho queda
 * justo por debajo del horizonte y lo más alto que una persona lo cruza. **[Diseño propio]**: la playa y el pueblo van a
 * escala de pintor (más chicos de lo que daría la cuenta exacta, para que quepan el pueblo y las barcas).
 */
internal object SitioArcontes {
    const val HORIZONTE = 118.5f

    /** La altura de los ojos (m) y el foco de la cámara (unidades del lienzo). */
    const val OJO = 1.6f
    const val FOCO = 300f

    /** El punto del lienzo de lo que está a [x] m a la derecha del eje de la mirada, a [d] m de frente y a [z] m del suelo. */
    fun en(x: Float, d: Float, z: Float = 0f): Offset = Offset(190f + FOCO * x / d, HORIZONTE + FOCO * (OJO - z) / d)

    /** Unidades del lienzo por metro a [d] m. */
    fun porMetro(d: Float): Float = FOCO / d

    /** La orilla, de abajo (a los pies, junto al muelle) a la playa del norte: la tierra queda a la izquierda. */
    val ORILLA = listOf(
        Offset(229f, 287f), Offset(230f, 276f), Offset(226f, 264f), Offset(232f, 252f), Offset(241f, 243f), Offset(245f, 236f),
        Offset(239f, 228f), Offset(230f, 221f), Offset(221f, 213f), Offset(211f, 203f), Offset(202f, 193f), Offset(195f, 183f),
        Offset(191f, 173f), Offset(190f, 164f), Offset(193f, 156f), Offset(199f, 149f), Offset(207f, 144f), Offset(216f, 140f),
        Offset(225f, 136f), Offset(233f, 132f), Offset(240f, 128.5f), Offset(250f, 126f), Offset(262f, 124.2f), Offset(278f, 122.8f),
        Offset(296f, 121.8f), Offset(316f, 121.1f),
    )

    /** El agua: de la orilla al pie de los montes de enfrente. */
    val AGUA: List<Offset> = ORILLA + listOf(Offset(326f, 119.9f), Offset(345f, 119.4f), Offset(381f, 119.2f), Offset(381f, 287f))

    /** La x de la orilla a la altura [y] (en la parte de la playa, de y 128 abajo). */
    fun orillaEn(y: Float): Float {
        for (i in 0 until ORILLA.size - 1) {
            val a = ORILLA[i]; val b = ORILLA[i + 1]
            if ((y <= a.y && y >= b.y) || (y >= a.y && y <= b.y)) { val k = if (a.y == b.y) 0f else (y - a.y) / (b.y - a.y); return a.x + (b.x - a.x) * k }
        }
        return if (y > 200f) 229f else 316f
    }

    /**
     * El perfil del Arbel: una mesa. La ladera sube del borde izquierdo a la meseta, casi llana y un poco tendida, y acaba
     * en la pared cortada a pico que mira al lago, con su pedregal al pie.
     */
    val ARBEL = listOf(
        Offset(-2f, 76f), Offset(8f, 67f), Offset(20f, 60f), Offset(34f, 55f), Offset(50f, 51.4f), Offset(66f, 49f), Offset(82f, 47.2f),
        Offset(96f, 45.8f), Offset(108f, 44.8f), Offset(118f, 44f), Offset(126f, 43.3f), Offset(131f, 43.6f), Offset(133.4f, 46.4f), Offset(134.2f, 52f),
        Offset(136.6f, 54f), Offset(137.2f, 61f), Offset(139.8f, 63.4f), Offset(140.4f, 70f), Offset(143.2f, 72.6f), Offset(143.8f, 80f), Offset(146.8f, 83f),
        Offset(147.6f, 89f), Offset(151f, 98f), Offset(158f, 106f), Offset(167f, 112f), Offset(177f, 116.5f), Offset(188f, 119.5f),
    )

    /** El canto de la pared de caliza, la arista que no es silueta (de la meseta al pie): la cara que se ve, de unas 25 unidades. */
    val CANTO_PARED = listOf(Offset(110f, 44.6f), Offset(110.6f, 55f), Offset(112f, 67f), Offset(115f, 79f), Offset(120f, 91f), Offset(127f, 102f),
        Offset(137f, 111f), Offset(150f, 117f), Offset(168f, 120.5f))

    /**
     * Las bocas de las cuevas en la pared (centro, medio ancho, medio alto), de tamaños distintos y en tres corros, como en
     * el Arbel de verdad; la cuarta es la del punto de luz.
     */
    val CUEVAS = listOf(floatArrayOf(119.5f, 57.5f, 2.6f, 1.8f), floatArrayOf(124.5f, 59.6f, 1.4f, 1f), floatArrayOf(116.6f, 61f, 1f, 0.8f),
        floatArrayOf(127f, 69.6f, 2.2f, 1.5f), floatArrayOf(131.6f, 71.6f, 1.5f, 1.1f), floatArrayOf(123.2f, 72.6f, 0.9f, 0.7f),
        floatArrayOf(135f, 85f, 2.8f, 1.9f), floatArrayOf(139.6f, 87.6f, 1.3f, 0.9f))
    val PUNTO_CUEVA = Offset(127f, 69.3f)

    /** El talud de derrubios al pie de la pared: un cono de piedra suelta y matas que baja hacia el agua, detrás del pueblo. */
    val TALUD = listOf(Offset(126f, 99f), Offset(138f, 94f), Offset(150f, 91.6f), Offset(162f, 92.2f), Offset(174f, 94.4f), Offset(188f, 98.2f),
        Offset(202f, 103.4f), Offset(216f, 109.6f), Offset(229f, 116f), Offset(240f, 120.6f))

    /** Las lomas de la orilla norte, la capa de lo lejano más cercana: suben detrás del pueblo para que la torre se lea clara contra ellas. */
    val LOMAS = listOf(Offset(150f, 119f), Offset(166f, 114.5f), Offset(182f, 110.4f), Offset(196f, 107.6f), Offset(210f, 105.8f), Offset(224f, 104.6f),
        Offset(238f, 105.4f), Offset(252f, 108.2f), Offset(266f, 112.2f), Offset(282f, 116f), Offset(300f, 119f), Offset(322f, 120.4f))

    /**
     * El Hermón, «un hombro que asoma por encima de los montes»: una mole ancha, larga y lejana, de lomo casi llano, que
     * asoma unas 20 unidades por detrás de las lomas del norte (no un cono).
     */
    val HERMON = listOf(Offset(166f, 118f), Offset(178f, 111f), Offset(192f, 105f), Offset(206f, 100.5f), Offset(220f, 97.4f), Offset(232f, 95.6f),
        Offset(242f, 94.6f), Offset(250f, 95f), Offset(258f, 94.2f), Offset(268f, 95.4f), Offset(280f, 98f), Offset(292f, 102f), Offset(304f, 107f),
        Offset(316f, 113f), Offset(326f, 118f))

    /** Los montes de la otra orilla: una banda baja (de y 108 abajo entre x 270 y 330) que sube un poco hacia la derecha. */
    val MONTES = listOf(Offset(252f, 119.4f), Offset(262f, 115.5f), Offset(274f, 111f), Offset(288f, 109.4f), Offset(302f, 108.6f), Offset(316f, 109.8f),
        Offset(330f, 108.4f), Offset(342f, 104.6f), Offset(356f, 101.8f), Offset(370f, 100.6f), Offset(382f, 101.4f))

    /**
     * Los palos de la red: la x, lo alto y el pie. Son dos palos del cañizo de cerca, más altos que los otros: el de delante
     * a la derecha (a 4,4 m) y el de atrás a la izquierda (a 5,4 m).
     */
    val PALO_RED_1 = Offset(72f, 18f); val PIE_RED_1 = en(-1.7307f, 4.4f)
    val PALO_RED_2 = Offset(4f, 66f); val PIE_RED_2 = en(-3.348f, 5.4f)             // el bajo: deja el cielo de la banderita (x 14–40, y 14–54) libre

    /**
     * El soporte del objeto chico: el centro de la cara de arriba de la piedra de abrir (a 0,7 m del suelo, a 3,8 m). Y el
     * sitio del grande: de pie a la derecha de la piedra, arrimado a su punta.
     */
    val SOPORTE = en(-0.415f, 3.875f, 0.58f)
    val PIE_GRANDE = en(0.27f, 3.45f)
    val APOYO_GRANDE = en(0.14f, 3.6f, 0.5f)
}

/**
 * Todo lo que los planos del cuadro leen de un momento, calculado una vez: la luz ([l]) con la luna propia, el rayo del sol
 * o de la luna ([r]), la sombra del Arbel ([sombra]), cuánta luna hay ([luna]) y cuánta luz fría ([frio]). Con [ligera]
 * (la parte viva y la luz del gato) no se calcula nada más.
 */
internal class VistaArcontes(val m: Momento, val ligera: Boolean = false) {
    val l: Luces = EscenaArcontes.luces(m)
    val fase: Float = EscenaArcontes.faseLunar(m)
    val luna: Float = LuzArcontes.luna(l, fase)
    val frio: Float = LuzArcontes.frio(l, luna)
    val r: Rayo = LuzArcontes.rayo(l, luna)
    val sombra: SombraArbel = LuzArcontes.sombra(l)
    val p: Pincel = Pincel(l, r)
    val noche: Float = l.noche
    val clima: Clima = m.ficha.clima
    val viento: Float = m.viento
    val semilla: Long = m.semilla("arcontes")
    val hora: Float = m.hora.toFloat()

    /** Cuánto es mediodía con sol (0 a 1): «la luz pega en las piedras hasta hacer daño»; el lago, más hondo de azul. */
    val mediodia: Float = r.dia * LuzArcontes.sol(l) * (1f - kotlin.math.abs(hora - 13f) / 3.2f).coerceIn(0f, 1f)

    fun azar(vararg partes: Any): Azar = m.azar("arcontes", *partes)

    /** Cuánto está de lejos lo que pisa en [y]: 0 a los pies, 1 en el horizonte. */
    fun lejos(y: Float): Float = (1f - (y - SitioArcontes.HORIZONTE) / 60f).coerceIn(0f, 1f).let { 0.7f * it * it }

    /** Unidades por metro de lo que pisa en [y], con los ojos a 1,6 m (lo de delante). */
    fun k(y: Float): Float = ((y - SitioArcontes.HORIZONTE) / SitioArcontes.OJO).coerceAtLeast(0.3f)

    /** El pincel de lo que está en ([x], [y]): sin sol donde llega la sombra del Arbel. */
    fun pincel(x: Float, y: Float, calida: Float = 0f): Pincel {
        val s = sombra.en(x, y)
        if (s <= 0.01f && calida <= 0f) return p
        return Pincel(l, LuzArcontes.enSombra(r, s), calida)
    }
}

/**
 * Las utilidades de trazo del cuadro, en un objeto (y no sueltas en el paquete) para que no choquen con las de otro
 * tema: se importan una a una.
 */
internal object TrazoArcontes {
    /** Un trazo suave que pasa por [puntos] (curvas de Bézier cúbicas, a la manera de Catmull-Rom); con [cerrar], cerrado. */
    fun suave(puntos: List<Offset>, cerrar: Boolean = false, tension: Float = 0.5f): Path = Path().apply {
        if (puntos.isEmpty()) return@apply
        moveTo(puntos[0].x, puntos[0].y)
        val n = puntos.size
        val ultimo = if (cerrar) n else n - 1
        for (i in 0 until ultimo) {
            val p0 = puntos[if (cerrar) (i - 1 + n) % n else maxOf(i - 1, 0)]; val p1 = puntos[i]
            val p2 = puntos[(i + 1) % n]; val p3 = puntos[if (cerrar) (i + 2) % n else minOf(i + 2, n - 1)]
            val c1 = Offset(p1.x + (p2.x - p0.x) * tension / 3f, p1.y + (p2.y - p0.y) * tension / 3f)
            val c2 = Offset(p2.x - (p3.x - p1.x) * tension / 3f, p2.y - (p3.y - p1.y) * tension / 3f)
            cubicTo(c1.x, c1.y, c2.x, c2.y, p2.x, p2.y)
        }
        if (cerrar) close()
    }

    /** Sigue el trazo desde el punto actual (que debe ser `puntos[0]`) pasando suave por [puntos], en el mismo contorno. */
    fun Path.porPuntos(puntos: List<Offset>, tension: Float = 0.5f) {
        val n = puntos.size
        for (i in 0 until n - 1) {
            val p0 = puntos[maxOf(i - 1, 0)]; val p1 = puntos[i]; val p2 = puntos[i + 1]; val p3 = puntos[minOf(i + 2, n - 1)]
            cubicTo(p1.x + (p2.x - p0.x) * tension / 3f, p1.y + (p2.y - p0.y) * tension / 3f, p2.x - (p3.x - p1.x) * tension / 3f, p2.y - (p3.y - p1.y) * tension / 3f, p2.x, p2.y)
        }
    }

    /** Un polígono con [puntos]. */
    fun cerrado(puntos: List<Offset>): Path = Path().apply {
        if (puntos.isEmpty()) return@apply
        moveTo(puntos[0].x, puntos[0].y); for (i in 1 until puntos.size) lineTo(puntos[i].x, puntos[i].y); close()
    }

    /** El color [c] con alfa [a] (acotada). */
    fun Color.a(a: Float): Color = copy(alpha = a.coerceIn(0f, 1f))
}

/**
 * El orden de los planos de la orilla (`docs/diseno/ESCENAS.md`): el cielo y lo lejano; el lago con su espejo; el pueblo;
 * la tierra con las sombras arrojadas; lo del plano medio y lo de delante, con su luz; la red; la sombra del Arbel sobre
 * todo lo de abajo; la figura; el tiempo; las lumbres y la luz en el aire; y el grano.
 */
internal object OrillaArcontes {
    fun DrawScope.orilla(v: VistaArcontes) {
        with(LejosArcontes) { cielo(v); montes(v); arbel(v) }
        with(LagoArcontes) { lago(v) }
        with(PatioArcontes) { tierra(v) }
        with(PuebloArcontes) { pueblo(v) }
        with(LuzArcontes) { sombrasArrojadas(v) }
        with(BarcasArcontes) { barcas(v) }
        with(PatioArcontes) { canas(v) }
        with(CobertizoArcontes) { cobertizo(v) }
        with(SecaderoArcontes) { canizosLejos(v) }
        with(DelanteArcontes) { tinasDelFondo(v) }
        with(MuelleArcontes) { muelle(v) }
        with(SecaderoArcontes) { canizoCerca(v) }
        with(DelanteArcontes) { cosas(v) }
        with(SecaderoArcontes) { red(v) }
        with(LuzArcontes) { sombraDelArbel(v) }                                 // encima de todo lo de abajo: lo alto sigue al sol
        with(FiguraArcontes) { figura(v) }
        with(TiempoArcontes) { tiempo(v) }
        with(LuzArcontes) { lumbres(v); aire(v) }
        grano(Azar(2020L), 0.6f + 0.4f * v.r.dia)                                // con semilla fija: el grano no cambia de un día a otro
    }

    fun DrawScope.orillaViva(v: VistaArcontes, reloj: Float) {
        with(LagoArcontes) { vivo(v, reloj) }
        with(CobertizoArcontes) { vivo(v, reloj) }
        with(SecaderoArcontes) { vivo(v, reloj) }
        with(LuzArcontes) { vivo(v, reloj) }
        with(TiempoArcontes) { vivo(v, reloj) }
    }
}
