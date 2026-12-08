package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.resplandor

/**
 * La muralla de la meseta y lo que pasa en ella: el *murus gallicus* de lejos (una banda clara de piedra con el ritmo de
 * las testas de las vigas), **la puerta** de madera (dos postes gruesos, el dintel con su pasarela y el vano en sombra
 * con su jamba) y, de noche, **la hoguera de la guardia** junto a la puerta, que alumbra un trozo de muralla, y el
 * resplandor de los huecos del humo.
 *
 * Con el arco `muralla` **[Diseño propio: el cuento no dice cómo]**: a 0.6 el tramo a la derecha de la puerta es más
 * bajo, un terraplén oscuro con estacas; al subir, la muralla nueva crece desde la puerta hacia el hombro, de madera
 * nueva clara con sus tablas, con el andamio en la punta y montones de troncos claros al pie; a 1.0, entera. Los días del cuento que pasan en lo alto: `rey` (estandartes de paños a
 * cuadros en la muralla y hogueras), `samonios` y `victoria` (hogueras grandes), `luto` (sin hoguera de guardia).
 */
internal object MurallaGalia {
    private val C = ColorGalia
    private const val LEJOS = MesetaGalia.LEJOS
    private const val MURO = MesetaGalia.MURO
    private const val PUERTA_X = MesetaGalia.PUERTA_X
    /** Desde dónde empieza el tramo que se refuerza en la primavera del 52, y hasta dónde llega (el hombro). */
    private const val TRAMO_DESDE = PUERTA_X + 10f
    private const val TRAMO_HASTA = 194f

    /** La madera nueva, recién labrada: clara, para que la obra se distinga de la piedra vieja. */
    private val MADERA_NUEVA = Color(0xFFD8B47A)

    private fun borde(x: Float) = MesetaGalia.borde(x)

    fun DrawScope.muralla(v: VistaGalia) {
        val obra = EscenaGalia.obraDeLaMuralla(v.m)
        val hecha = TRAMO_DESDE + (TRAMO_HASTA - TRAMO_DESDE) * obra           // hasta dónde llega la muralla entera
        // Con la cara en sombra (a contraluz), la muralla es un solo tono continuo: pardo gris frío, un punto más oscuro que
        // el cantil, con las vigas apenas insinuadas; el canto de arriba lo pone tibio `canto` de la meseta.
        val enSombra = v.contraluz.coerceIn(0f, 1f)
        val pardo = lerp(v.cara(lerp(lerp(C.ROCA, C.BARRO, 0.3f), C.PIEDRA, 0.15f), V3(0f, 0.2f, -1f), LEJOS), Color(0xFF2E3038), 0.12f)
        val cara = lerp(v.cara(C.PIEDRA, MesetaGalia.N_MURO, LEJOS), pardo, enSombra)
        val nueva = v.cara(MADERA_NUEVA, MesetaGalia.N_MURO, LEJOS)
        val tabla = v.cara(lerp(MADERA_NUEVA, C.MADERA, 0.5f), MesetaGalia.N_MURO, LEJOS)
        val arriba = lerp(v.cara(C.PIEDRA, MesetaGalia.N_ARRIBA, LEJOS), Color(0xFFE6CFA0), 0.35f * enSombra)
        val testa = lerp(v.cara(lerp(C.MADERA, C.ROCA, 0.3f), V3(0f, -0.2f, -1f), LEJOS), cara, 0.6f * enSombra)
        fun alto(x: Float) = if (x <= hecha || obra >= 0.999f) MURO else MURO * 0.45f
        val xs = (0..48).map { -6f + 200f * it / 48f }
        // La banda de la muralla (o del terraplén, donde aún no está).
        drawPath(poligono(xs.map { Offset(it, borde(it) - alto(it)) } + xs.reversed().map { Offset(it, borde(it) + 0.6f) }), cara)
        if (obra in 0.001f..0.999f && hecha - TRAMO_DESDE > 0.5f) {
            // Lo levantado: madera nueva clara, con sus tablas y el filo de arriba.
            val nuevos = (0..12).map { TRAMO_DESDE + (hecha - TRAMO_DESDE) * it / 12f }
            drawPath(poligono(nuevos.map { Offset(it, borde(it) - MURO) } + nuevos.reversed().map { Offset(it, borde(it) + 0.6f) }), nueva)
            for (f in listOf(0.36f, 0.68f)) drawLine(tabla, Offset(TRAMO_DESDE, borde(TRAMO_DESDE) - MURO * f), Offset(hecha, borde(hecha) - MURO * f), 0.4f)
            drawLine(v.cara(lerp(MADERA_NUEVA, Color.White, 0.25f), MesetaGalia.N_ARRIBA, LEJOS), Offset(TRAMO_DESDE, borde(TRAMO_DESDE) - MURO + 0.3f), Offset(hecha, borde(hecha) - MURO + 0.3f), 0.6f)
        }
        if (obra < 0.999f) {
            // El terraplén oscuro con su empalizada de estacas.
            val tierra = v.cara(lerp(C.BARRO, C.TIERRA_OSC, 0.35f), MesetaGalia.N_MURO, LEJOS)
            val bajos = xs.filter { it > hecha }
            if (bajos.size >= 2) drawPath(poligono(bajos.map { Offset(it, borde(it) - MURO * 0.45f) } + bajos.reversed().map { Offset(it, borde(it) + 0.6f) }), tierra)
            var x = maxOf(hecha, TRAMO_DESDE) + 1.2f
            while (x < TRAMO_HASTA) { drawLine(testa, Offset(x, borde(x) - MURO * 0.45f), Offset(x, borde(x) - MURO * 0.95f), 0.7f); x += 2.1f }
            if (obra > 0.001f) {
                // En la punta de la obra, el andamio (dos postes y una riostra) y, al pie, los troncos claros amontonados.
                val palo = v.cara(lerp(MADERA_NUEVA, C.MADERA, 0.35f), V3(0f, 0f, -1f), LEJOS)
                for (dx in listOf(0.6f, 3.4f)) drawLine(palo, Offset(hecha + dx, borde(hecha + dx) + 0.6f), Offset(hecha + dx, borde(hecha + dx) - MURO - 3.2f), 0.5f)
                drawLine(palo, Offset(hecha + 0.6f, borde(hecha) - MURO - 2.4f), Offset(hecha + 3.4f, borde(hecha + 3.4f) - MURO * 0.4f), 0.4f)
                val tronco = v.cara(lerp(MADERA_NUEVA, C.MADERA, 0.15f), V3(0f, 0.5f, -0.9f), LEJOS)
                val corte = v.cara(lerp(MADERA_NUEVA, Color.White, 0.2f), V3(-0.8f, 0.2f, -0.6f), LEJOS)
                for ((k, largo) in listOf(0 to 11f, 1 to 10f, 2 to 8f)) {
                    val a = Offset(hecha + 4f + k * 0.8f, borde(hecha + 4f) + 2.2f - k * 1.1f)
                    val b = Offset(a.x + largo, borde(a.x + largo) + 2.4f - k * 1.1f)
                    drawLine(tronco, a, b, 1.1f, StrokeCap.Round)
                    drawCircle(corte, 0.5f, a)
                }
            }
        }
        // La vuelta de la muralla por el hombro, de cara a la derecha.
        if (obra >= 0.999f) drawPath(poligono(Offset(192f, 77.5f - MURO), Offset(200f, 82f - MURO + 0.5f), Offset(200f, 82.6f), Offset(192f, 78.1f)), v.cara(C.PIEDRA, V3(0.8f, 0f, -0.6f), LEJOS))
        // El remate de arriba, al cielo.
        for (x in xs.dropLast(1)) if (alto(x) == MURO) drawLine(arriba, Offset(x, borde(x) - MURO + 0.4f), Offset(x + 4.2f, borde(x + 4.2f) - MURO + 0.4f), 0.8f)
        // Las testas de las vigas, en dos hileras al tresbolillo.
        var x = -4f
        while (x < hecha - 1f || (obra >= 0.999f && x < 191f)) {
            val y = borde(x) - MURO
            drawCircle(testa, 0.5f, Offset(x, y + 1.8f)); drawCircle(testa, 0.5f, Offset(x + 1.6f, y + 3.6f))
            x += 3.2f
        }
        if (v.nieve > 0.02f) for (q in xs.dropLast(1)) drawLine(v.cara(C.NIEVE, MesetaGalia.N_ARRIBA, LEJOS), Offset(q, borde(q) - alto(q)), Offset(q + 4.2f, borde(q + 4.2f) - alto(q)), 1.1f)
        if (EscenaGalia.estandartes(v.m)) estandartes(v)
    }

    /** La puerta: dos postes gruesos de madera, el dintel con su pasarela por encima y el vano en sombra con su jamba. */
    fun DrawScope.puerta(v: VistaGalia) {
        val y = borde(PUERTA_X)
        val izq = v.sol.dir.x < 0f
        val madera = v.cara(C.MADERA, MesetaGalia.N_MURO, LEJOS)
        val luz = v.cara(lerp(C.MADERA, C.PAJA, 0.4f), V3(if (izq) -0.8f else 0.8f, 0.2f, -0.6f), LEJOS)
        val hondo = v.alumbrado(lerp(madera, Color(0xFF2A2018), 0.6f), C.MADERA, 0.75f * v.lumbres * (if (EscenaGalia.guardia(v.m)) 1f else 0f))
        val arriba = y - MURO - 6f
        // El vano, hondo pero no negro, con la jamba clara del lado del sol.
        drawRect(hondo, Offset(PUERTA_X - 5f, arriba + 2f), Size(10f, y + 0.6f - arriba - 2f))
        drawRect(lerp(hondo, luz, 0.45f), Offset(if (izq) PUERTA_X + 3.6f else PUERTA_X - 5f, arriba + 2f), Size(1.4f, y + 0.6f - arriba - 2f))
        // Los dos postes gruesos.
        for (px in listOf(PUERTA_X - 8.5f, PUERTA_X + 5f)) {
            drawRect(madera, Offset(px, arriba - 1.5f), Size(3.5f, y + 0.8f - arriba + 1.5f))
            drawRect(luz, Offset(if (izq) px else px + 2.4f, arriba - 1.5f), Size(1.1f, y + 0.8f - arriba + 1.5f))
        }
        // El dintel y la pasarela, con su baranda de estacas.
        drawRect(madera, Offset(PUERTA_X - 9f, arriba), Size(18f, 2.2f))
        drawLine(v.cara(C.MADERA, MesetaGalia.N_ARRIBA, LEJOS), Offset(PUERTA_X - 9.5f, arriba), Offset(PUERTA_X + 9.5f, arriba), 0.8f)
        for (k in 0..5) drawLine(madera, Offset(PUERTA_X - 8.5f + k * 3.4f, arriba), Offset(PUERTA_X - 8.5f + k * 3.4f, arriba - 2.6f), 0.6f)
        drawLine(madera, Offset(PUERTA_X - 9f, arriba - 2.4f), Offset(PUERTA_X + 9f, arriba - 2.4f), 0.6f)
    }

    /** Los estandartes del día del rey: astas con paños de color a cuadros, sin jabalí ni figura. */
    private fun DrawScope.estandartes(v: VistaGalia) {
        val colores = listOf(Color(0xFFA8402E), Color(0xFF3E6A3A), Color(0xFFC8A040))
        for ((i, x) in listOf(108f, 132f, 168f, 178f).withIndex()) {
            val y = borde(x) - MURO
            drawLine(v.cara(C.MADERA, V3(0f, 0f, -1f), LEJOS), Offset(x, y), Offset(x, y - 13f), 0.6f)
            val a = colores[i % 3]; val b = colores[(i + 1) % 3]
            for (fx in 0..2) for (fy in 0..1) drawRect(v.cara(if ((fx + fy) % 2 == 0) a else b, V3(0f, 0f, -1f), LEJOS), Offset(x + 0.4f + fx * 1.6f, y - 12.6f + fy * 1.8f), Size(1.6f, 1.8f))
        }
    }

    /**
     * Las lumbres de lo alto: de noche, la hoguera de la guardia junto a la puerta (alumbra el vano y un trozo de muralla y
     * de camino; no la hay el día de luto) y el resplandor de los huecos del humo; los días de fiesta, las hogueras
     * grandes por encima de la muralla (de día, su llama y su humo).
     */
    fun DrawScope.lumbres(v: VistaGalia) {
        val k = v.lumbres
        val y = borde(PUERTA_X)
        if (k > 0.02f && EscenaGalia.guardia(v.m)) {
            val fuego = Offset(PUERTA_X + 13f, y - 1.2f)
            // El trozo de muralla que alumbra: la luz se pega a la piedra, más fuerte abajo, cerca del fuego.
            drawRect(Brush.radialGradient(0f to C.LUMBRE.copy(alpha = 0.6f * k), 0.6f to C.LUMBRE.copy(alpha = 0.2f * k), 1f to Color.Transparent, center = fuego, radius = 26f), Offset(fuego.x - 26f, y - MURO - 8f), Size(52f, MURO + 10f))
            drawLine(C.LUMBRE.copy(alpha = 0.45f * k), fuego + Offset(4f, 2f), fuego + Offset(22f, 9f), 1.6f)
            resplandor(fuego, 20f, 0.95f * k, C.LUMBRE)
            drawCircle(lerp(C.LUMBRE, Color.White, 0.45f), 1.4f, fuego)
            drawCircle(C.BRASA, 0.8f, fuego + Offset(0.6f, -0.9f))
        }
        if (k > 0.02f) for (q in MesetaGalia.HUMOS) resplandor(q + Offset(0f, 1.5f), 6f, 0.5f * k, C.BRASA)
        val hogueras = EscenaGalia.hoguerasEnLaMeseta(v.m)
        if (hogueras > 0) for ((i, x) in listOf(46f, 98f, 172f, 20f, 136f).take(hogueras).withIndex()) {
            val q = Offset(x, borde(x) - MURO - 1.5f - (i % 2) * 1.5f)
            resplandor(q, 16f + 10f * k, (0.45f + 0.5f * k), C.LUMBRE)
            drawPath(poligono(q + Offset(-2.2f, 1.5f), q + Offset(2.2f, 1.5f), q + Offset(0.3f, -5f)), lerp(C.LUMBRE, Color.White, 0.3f))
        }
    }
}
