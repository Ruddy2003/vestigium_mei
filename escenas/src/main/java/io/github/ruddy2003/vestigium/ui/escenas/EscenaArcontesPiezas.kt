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
 * Los sitios fijos de la orilla de Magdala, en unidades del lienzo (380 × 285). La cámara mira al nordeste desde el
 * secadero, en un bancal sobre la playa (los ojos, a unos cuatro metros sobre el agua): a la izquierda el Arbel, al
 * centro el pueblo con la torre junto al agua y, a la derecha, el lago y los montes de la otra orilla. **[Diseño propio]**:
 * la escala de pintor de [VistaArcontes.k] (lo de delante, grande y con uso; lo de la playa, más chico de lo que daría la
 * cuenta exacta, para que quepan el pueblo y las barcas).
 */
internal object SitioArcontes {
    const val HORIZONTE = 118.5f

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

    /** El perfil del Arbel: la ladera larga desde el borde izquierdo, la cumbre y la pared cortada a pico que mira al lago. */
    val ARBEL = listOf(
        Offset(-2f, 86f), Offset(14f, 80.5f), Offset(30f, 75.5f), Offset(44f, 69.5f), Offset(56f, 65.5f), Offset(66f, 60.5f), Offset(78f, 57.5f),
        Offset(88f, 53.5f), Offset(97f, 51.2f), Offset(105f, 48.2f), Offset(112f, 46.8f), Offset(119f, 45.2f), Offset(125f, 43.8f), Offset(131f, 42.8f),
        Offset(135f, 42.5f), Offset(138f, 43.6f), Offset(140f, 47f), Offset(142f, 53f), Offset(145f, 60f), Offset(147f, 66f), Offset(150f, 74f),
        Offset(152f, 81f), Offset(155f, 88f), Offset(158f, 95f), Offset(163f, 102f), Offset(169f, 109f), Offset(177f, 114.5f), Offset(188f, 119f),
    )

    /** El canto de la pared de caliza, el lado que no es silueta (de la cumbre al pie). */
    val CANTO_PARED = listOf(Offset(131f, 42.8f), Offset(130f, 52f), Offset(132f, 63f), Offset(136f, 76f), Offset(142f, 90f), Offset(149f, 103f), Offset(158f, 114f), Offset(170f, 120.5f))

    /** Las bocas de las cuevas en la pared (centro, ancho, alto), chicas y desiguales; la segunda es la del punto de luz. */
    val CUEVAS = listOf(floatArrayOf(137.5f, 57f, 2f, 1.4f), floatArrayOf(142.5f, 69f, 1.8f, 1.3f), floatArrayOf(138.5f, 73.5f, 1.4f, 1.1f), floatArrayOf(147f, 83f, 2.2f, 1.4f),
        floatArrayOf(143f, 87.5f, 1.5f, 1.2f), floatArrayOf(152f, 95f, 1.8f, 1.2f), floatArrayOf(135.5f, 64f, 1.2f, 1f))
    val PUNTO_CUEVA = Offset(142.5f, 69.3f)

    /** Las lomas de la orilla norte. */
    val LOMAS = listOf(Offset(150f, 119f), Offset(166f, 117f), Offset(182f, 115.5f), Offset(198f, 114.4f), Offset(214f, 115.2f), Offset(230f, 113.6f),
        Offset(246f, 114.8f), Offset(262f, 116.4f), Offset(280f, 118.2f), Offset(300f, 119.6f), Offset(322f, 120.4f))

    /** El Hermón, «como un hombro», chico, sin pasar de y 88. */
    val HERMON = listOf(Offset(226f, 117f), Offset(233f, 108.5f), Offset(239f, 103f), Offset(244f, 99.6f), Offset(249f, 98.2f), Offset(254f, 99f),
        Offset(259f, 102f), Offset(265f, 107.4f), Offset(272f, 113f), Offset(278f, 117f))

    /** Los montes de la otra orilla: una banda baja (de y 108 abajo entre x 270 y 330) que sube un poco hacia la derecha. */
    val MONTES = listOf(Offset(252f, 119.4f), Offset(262f, 115.5f), Offset(274f, 111f), Offset(288f, 109.4f), Offset(302f, 108.6f), Offset(316f, 109.8f),
        Offset(330f, 108.4f), Offset(342f, 104.6f), Offset(356f, 101.8f), Offset(370f, 100.6f), Offset(382f, 101.4f))

    /** Los palos de la red: la x, lo alto y el pie. */
    val PALO_RED_1 = Offset(70f, 18f); val PIE_RED_1 = Offset(70f, 247f)
    val PALO_RED_2 = Offset(225f, 52f); val PIE_RED_2 = Offset(225f, 210f)

    /** El soporte del objeto chico: el centro de la cara de arriba de la piedra de abrir. Y el sitio del grande, junto a los sacos. */
    val SOPORTE = Offset(155f, 234f)
    val PIE_GRANDE = Offset(190f, 266f)
    val APOYO_GRANDE = Offset(206f, 244f)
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

    fun azar(vararg partes: Any): Azar = m.azar("arcontes", *partes)

    /** Cuánto está de lejos lo que pisa en [y]: 0 a los pies, 1 en el horizonte. */
    fun lejos(y: Float): Float = (1f - (y - SitioArcontes.HORIZONTE) / 60f).coerceIn(0f, 1f).let { 0.7f * it * it }

    /** Unidades por metro de lo que pisa en [y] (escala de pintor, con los ojos a unos cuatro metros). */
    fun k(y: Float): Float = ((y - SitioArcontes.HORIZONTE) / 4f).coerceAtLeast(0.3f)

    /** El pincel de lo que está en ([x], [y]): sin sol donde llega la sombra del Arbel. */
    fun pincel(x: Float, y: Float, calida: Float = 0f): Pincel {
        val s = sombra.en(x, y)
        if (s <= 0.01f && calida <= 0f) return p
        return Pincel(l, LuzArcontes.enSombra(r, s), calida)
    }
}

/** Un trazo suave que pasa por [puntos] (curvas de Bézier cúbicas, a la manera de Catmull-Rom); con [cerrar], cerrado. */
internal fun suave(puntos: List<Offset>, cerrar: Boolean = false, tension: Float = 0.5f): Path = Path().apply {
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
internal fun Path.porPuntos(puntos: List<Offset>, tension: Float = 0.5f) {
    val n = puntos.size
    for (i in 0 until n - 1) {
        val p0 = puntos[maxOf(i - 1, 0)]; val p1 = puntos[i]; val p2 = puntos[i + 1]; val p3 = puntos[minOf(i + 2, n - 1)]
        cubicTo(p1.x + (p2.x - p0.x) * tension / 3f, p1.y + (p2.y - p0.y) * tension / 3f, p2.x - (p3.x - p1.x) * tension / 3f, p2.y - (p3.y - p1.y) * tension / 3f, p2.x, p2.y)
    }
}

/** Un polígono con [puntos]. */
internal fun cerrado(puntos: List<Offset>): Path = Path().apply {
    if (puntos.isEmpty()) return@apply
    moveTo(puntos[0].x, puntos[0].y); for (i in 1 until puntos.size) lineTo(puntos[i].x, puntos[i].y); close()
}

/** El color [c] con alfa [a] (acotada). */
internal fun Color.a(a: Float): Color = copy(alpha = a.coerceIn(0f, 1f))

/**
 * El orden de los planos de la orilla (`docs/diseno/ESCENAS.md`): el cielo y lo lejano; el lago con su espejo; el pueblo;
 * la tierra con las sombras arrojadas; la sombra del Arbel sobre todo lo de abajo; lo del plano medio y lo de delante, con
 * su luz; la red; la figura; el tiempo; las lumbres y la luz en el aire; y el grano.
 */
internal object OrillaArcontes {
    fun DrawScope.orilla(v: VistaArcontes) {
        with(LejosArcontes) { cielo(v); montes(v); arbel(v) }
        with(LagoArcontes) { lago(v) }
        with(PatioArcontes) { tierra(v) }
        with(PuebloArcontes) { pueblo(v) }
        with(LuzArcontes) { sombrasArrojadas(v); sombraDelArbel(v) }
        with(BarcasArcontes) { barcas(v) }
        with(SecaderoArcontes) { cobertizo(v); canizosLejos(v) }
        with(PatioArcontes) { muelle(v) }
        with(SecaderoArcontes) { canizoCerca(v) }
        with(PatioArcontes) { cosas(v) }
        with(SecaderoArcontes) { red(v) }
        with(FiguraArcontes) { figura(v) }
        with(TiempoArcontes) { tiempo(v) }
        with(LuzArcontes) { lumbres(v); aire(v) }
        grano(Azar(2020L), 0.6f + 0.4f * v.r.dia)                                // con semilla fija: el grano no cambia de un día a otro
    }

    fun DrawScope.orillaViva(v: VistaArcontes, reloj: Float) {
        with(LagoArcontes) { vivo(v, reloj) }
        with(LuzArcontes) { vivo(v, reloj) }
        with(TiempoArcontes) { vivo(v, reloj) }
    }
}
