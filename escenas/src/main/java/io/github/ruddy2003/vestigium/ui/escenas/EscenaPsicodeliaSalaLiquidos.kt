package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.vidas.Azar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

/*
 * Las luces líquidas: aceite y tinta en un vidrio de reloj, encima de la platina de un retroproyector. Todo se da en las medidas
 * del vidrio (un disco de radio 1 con el centro en 0,0), y se pinta dos veces con la misma receta: chico, en el vidrio de la mesa, y
 * grande, en la pared. Lo que se ve allí es lo que hay aquí.
 *
 * Cada mancha es la **línea de nivel de unas gotas que se funden** (cuanto más cerca, más se pegan, con su cuello entre las dos),
 * que es como se junta el aceite en el agua: por eso ninguna es un círculo ni una flor. [Diseño propio]
 */

/** Una gota: su centro y su radio, en medidas del vidrio. */
internal class GotaSala(val x: Float, val y: Float, val r: Float)

/** Los colores de un vidrio: el agua teñida, y las masas de aceite, cada una con su claro, su color y su hondo. */
internal class TintasVidrio(val agua: Color, val aguaHonda: Color, val cuerpo: List<Color>, val otra: List<Color>, val corazon: List<Color>, val nucleo: List<Color>, val ascua: List<Color>)

/**
 * Lo que hay en un vidrio de reloj esta hora: sale de su [semilla]. [abierta], lo que se ha abierto la masa grande, de 0 a 1.
 *
 * La masa grande no es redonda ni tiene pétalos: es una **vena** que cruza el vidrio, gorda por un lado y con cola, y las otras dos
 * masas le aprietan los costados. El corazón no va en el centro: son cuentas sueltas a lo largo de la vena. Así no se lee como una flor (lo
 * retirado de la guía del tema) ni como un ojo.
 */
internal class VidrioSala(semilla: Long, val abierta: Float, val espeso: Boolean, val traga: Boolean = false) {
    private val az = Azar(semilla)
    /** La vena va siempre tendida, de lado a lado de la pared, nunca de pie. */
    private val rumbo = az.entre(0.04f, 0.42f) * (if (az.real() < 0.5f) -1f else 1f) + (if (az.real() < 0.5f) PI.toFloat() else 0f)
    private val comba = az.entre(0.16f, 0.32f) * (if (az.real() < 0.5f) -1f else 1f)
    private val fase = az.entre(-0.5f, 0.5f)
    private val k = 0.66f + 0.34f * abierta
    private val gordo = if (espeso) 1.14f else 1f
    /** Cuánto se ha removido el vidrio, en radianes en la orilla: lo de dentro queda torcido, como el aceite al girar el agua. */
    val torcido = (if (comba > 0f) 1f else -1f) * az.entre(0.4f, 0.75f)

    /** Un punto de la vena: [s], de −1 (la cola) a 1; [lado], lo que se aparta de ella hacia un costado. */
    private fun vena(s: Float, lado: Float = 0f): Offset { val l = 0.68f * k * s; val t = comba * sin(3f * s + fase) + lado; return Offset(l * cos(rumbo) - t * sin(rumbo), l * sin(rumbo) + t * cos(rumbo)) }
    private fun gota(s: Float, lado: Float, r: Float): GotaSala { val q = vena(s, lado); return GotaSala(q.x, q.y, r) }

    val cuerpo: List<GotaSala> = listOf(gota(0.34f, 0f, 0.31f * k * gordo), gota(0.92f, 0.1f, 0.18f * k), gota(-0.2f, 0f, 0.2f * k * gordo), gota(-0.72f, 0.02f, 0.13f * k), gota(-1.12f, -0.08f, 0.15f * k), gota(0.5f, -0.4f * k, 0.1f * k))
    /** La masa que le aprieta un costado, y la del otro: cada una, un par de gotas que se tocan. */
    val ascua: List<GotaSala> = (if (abierta < 0.5f) emptyList() else listOf(gota(-0.62f, 0.52f, 0.21f), gota(-0.1f, 0.68f, 0.13f), gota(-1f, 0.38f, 0.09f)))
    val otra: List<GotaSala> = listOf(gota(-0.12f, -0.62f, 0.27f), gota(0.5f, -0.78f, 0.16f), gota(-0.72f, -0.5f, 0.15f), gota(0.98f, 0.62f, 0.2f), gota(0.6f, 0.78f, 0.13f)) +
        // La noche de `luces_ellen`, «una mancha azul se traga a una roja»: el azul la abraza por fuera y ya le cubre medio lado.
        (if (traga) listOf(gota(-0.98f, 0.74f, 0.2f), gota(-0.66f, 0.92f, 0.2f), gota(-0.2f, 0.98f, 0.16f), gota(-1.22f, 0.44f, 0.13f)) else emptyList())
    val sueltas: List<GotaSala> = List(if (espeso) 3 else 7) { i -> gota(az.entre(-1f, 1f), (if (i % 2 == 0) 1f else -1f) * az.entre(0.36f, 0.85f), az.entre(0.018f, 0.05f)) }
        .filter { g -> LiquidosSala.suma(otra, g.x, g.y) < 0.7f && LiquidosSala.suma(ascua, g.x, g.y) < 0.7f } // siempre en el agua: dos sobre una masa parecen ojos
    /** Los huecos de agua dentro de la masa: las burbujas, casi todas juntas en la cola. */
    val burbujas: List<GotaSala> = List(if (espeso) 3 else 7) { i -> gota(az.entre(-0.6f, 0f) + (if (i == 0) 1.25f else 0f), az.entre(-0.11f, 0.11f), az.entre(0.018f, 0.055f)) }
    private val fases = List(6) { az.entre(0f, 6.28f) }

    /** Una vuelta del corazón, en segundos: 48; las noches de `humo`, el doble. */
    val vuelta = if (espeso) 2f * VUELTA else VUELTA

    /** El corazón, en el segundo [t]: cuentas de aceite encarnado a lo largo de la vena, la mayor en la parte gorda (con otra pegada, para que nunca sea un redondel), que se acercan, se pegan por un cuello y se sueltan. Al cabo de una [vuelta] está como al principio. */
    fun corazon(t: Float): List<GotaSala> {
        val w = (2.0 * PI * t / vuelta).toFloat(); val a = sin(w + fases[0]); val b = sin(w + fases[1]); val c = cos(w + fases[2])
        return listOf(gota(0.5f + 0.04f * a, 0.08f + 0.02f * c, k * gordo * (0.115f + 0.012f * b)), gota(0.645f + 0.03f * b, 0.15f + 0.015f * a, k * gordo * 0.078f), gota(0.24f + 0.05f * b, 0.02f - 0.02f * a, k * gordo * (0.105f + 0.012f * a)), gota(0.76f + 0.05f * c, 0.04f, k * (0.075f + 0.014f * c)), gota(-0.06f - 0.08f * a, -0.05f, k * (0.062f + 0.012f * b)), gota(-0.42f + 0.05f * b, 0f, k * (0.05f + 0.01f * a)), gota(-0.6f + 0.06f * b, -0.03f, k * (0.036f + 0.01f * a)))
    }
    /** Una línea cerrada por la que se puede andar: la orilla de la masa grande, a la altura [nivel] de la gota. */
    private inner class Borde(nivel: Float) {
        private val l: List<Offset> = LiquidosSala.contornos(cuerpo, nivel, 44).maxBy { it.size }
        private val pasos = FloatArray(l.size + 1).also { p -> for (i in l.indices) p[i + 1] = p[i] + (l[(i + 1) % l.size] - l[i]).getDistance() }
        val vuelta: Float = pasos.last()
        /** El punto que está a [s] del principio, andando por él. */
        fun en(s: Float): Offset { val d = ((s % vuelta) + vuelta) % vuelta; var i = pasos.binarySearch(d); if (i < 0) i = -i - 2; i = i.coerceIn(0, l.size - 1); val t = (d - pasos[i]) / (pasos[i + 1] - pasos[i]).coerceAtLeast(1e-6f); return l[i] + (l[(i + 1) % l.size] - l[i]) * t }
        /** Por dónde pasa más cerca de [q]. */
        fun cerca(q: Offset): Float { var mejor = 0f; var d = 9f; for (i in 0 until PRUEBAS) { val s = vuelta * i / PRUEBAS; val e = (en(s) - q).getDistance(); if (e < d) { d = e; mejor = s } }; return mejor }
        /** Lo más cerca del centro del vidrio que pasa un tramo, con lo que se corre. */
        fun aparte(s: Float, largo: Float): Float { var d = 9f; for (i in 0..8) d = minOf(d, en(s - CORRE + (largo + 2f * CORRE) * i / 8f).getDistance()); return d }
        /** Dónde empieza el tramo de [largo] más apartado del centro y menos doblado, lejos de los puntos de [no]. */
        fun tramo(largo: Float, no: List<Offset>): Float {
            var mejor = 0f; var nota = -99f
            for (i in 0 until PRUEBAS) { val s = vuelta * i / PRUEBAS; var gira = 0f; var junto = 9f; var p = en(s); var u = Offset.Zero
                for (j in 1..7) { val q = en(s + largo * j / 7f); val w = q - p; if (j > 1) gira += kotlin.math.abs(kotlin.math.atan2(u.x * w.y - u.y * w.x, u.x * w.x + u.y * w.y)); for (e in no) junto = minOf(junto, (q - e).getDistance()); p = q; u = w }
                val lejos = aparte(s, largo); val n = minOf(lejos, 0.62f) * 2f - (if (lejos < LEJOS_DEL_MEDIO) 9f else 0f) - 0.6f * (gira - 0.6f).coerceAtLeast(0f) - 2f * (0.55f - junto).coerceAtLeast(0f); if (n > nota) { nota = n; mejor = s } }
            return mejor }
    }
    /** Un hilo de aceite: el borde por el que va, dónde empieza, lo que mide y su medio grueso, en medidas del vidrio. */
    private class Hilo(val borde: Borde, val desde: Float, val largo: Float, val grueso: Float)

    /**
     * El aceite amarillo, lo más claro: **tres hilos finos, nunca uno**, que van por dentro de la orilla de la masa grande, donde el aceite se
     * escurre. Dos corren juntos por un flanco, uno más largo que el otro; el tercero, más corto, por otro lado. Ninguno pasa por el medio del
     * redondel ([LEJOS_DEL_MEDIO]): un trazo solo en forma de lente, ahí, se leería como la pupila de un ojo. Se eligen los tramos de la
     * orilla más tendidos y más apartados del centro.
     */
    private val hilos: List<Hilo> by lazy {
        val orilla = Borde(1.3f); val dentro = Borde(1.72f); val l = 0.62f * k; val a = Hilo(orilla, orilla.tramo(l, emptyList()), l, 0.017f); val medio = orilla.en(a.desde + 0.62f * l)
        val s = dentro.cerca(medio); val b = if (dentro.aparte(s, 0.36f * k) >= LEJOS_DEL_MEDIO) Hilo(dentro, s, 0.36f * k, 0.011f) else Hilo(orilla, orilla.tramo(0.3f * k, listOf(medio)), 0.3f * k, 0.011f)
        listOf(a, b, Hilo(orilla, orilla.tramo(0.34f * k, listOf(medio, b.borde.en(b.desde))), 0.34f * k, 0.013f))
    }

    /** Los hilos en el segundo [t], cada uno con su contorno, a [k] de su grueso: se corren un poco por la orilla y vuelven. */
    fun hilos(t: Float, k: Float = 1f): List<List<Offset>> {
        val w = (2.0 * PI * t / vuelta).toFloat(); val n = 12; val miel = if (espeso) 1.25f else 1f
        return hilos.mapIndexed { j, h -> val s = h.desde + CORRE * sin(w + fases[3] + 2f * j); val e = h.borde
            fun lado(d: Float) = (0..n).map { i -> val u = i / n.toFloat(); val p = e.en(s + h.largo * u); val q = e.en(s + h.largo * u + 0.04f) - e.en(s + h.largo * u - 0.04f); val l = q.getDistance().coerceAtLeast(1e-5f)
                val g = d * k * miel * h.grueso * (0.22f + 0.78f * sin(PI.toFloat() * u.pow(0.7f)).coerceAtLeast(0f)); Offset(p.x - q.y / l * g, p.y + q.x / l * g) }
            lado(1f) + lado(-1f).reversed() }
    }
    /** Una gota chica que sube despacio por el agua, una por vuelta. */
    fun suben(t: Float): List<GotaSala> = List(1) { i -> val u = (((t / vuelta) + 0.5f * i + fases[i] / 6.28f) % 1f + 1f) % 1f; val lado = if (i == 0) -0.78f else 0.74f
        GotaSala(lado + 0.05f * sin(9f * u + fases[i]), -0.55f + 1.1f * u, 0.045f * sin(PI.toFloat() * u)) }

    companion object { const val VUELTA = 48f
        /** Lo más cerca del centro del vidrio (que mide 1) que puede pasar un hilo, y lo que se corre por la orilla. */
        const val LEJOS_DEL_MEDIO = 0.34f
        private const val CORRE = 0.05f
        private const val PRUEBAS = 72 }
}

/** Todo lo que se proyecta esta hora: el vidrio de esta mesa y el del otro proyector (si no, [solo]). */
internal class LiquidoSala(semilla: Long, val fuerza: Float, val espeso: Boolean, val solo: Boolean, val ralea: Float, traga: Boolean = false) {
    val mesa = VidrioSala(semilla, abierta = (1f - 0.75f * ralea) * (if (solo) 0.55f else 1f), espeso = espeso, traga = traga)
    val otro = VidrioSala(semilla * 31L + 7L, abierta = 1f - 0.6f * ralea, espeso = espeso)
}

internal object LiquidosSala {
    /** Lo que pesan las [gotas] en un punto: donde pasa de 1, hay aceite. */
    fun suma(gotas: List<GotaSala>, x: Float, y: Float): Float { var s = 0f; for (g in gotas) { val dx = x - g.x; val dy = y - g.y; s += g.r * g.r / (dx * dx + dy * dy + 1e-4f) }; return s }

    /** Las líneas donde las [gotas] juntas valen [nivel]: contornos cerrados, en medidas del vidrio. [n], lo fina que es la cuadrícula. */
    fun contornos(gotas: List<GotaSala>, nivel: Float = 1f, n: Int = 52): List<List<Offset>> {
        val lado = 1.3f; val paso = 2f * lado / n; val m = n + 1
        val f = FloatArray(m * m) { i -> val x = i % m; val y = i / m; if (x == 0 || y == 0 || x == n || y == n) -1f else suma(gotas, -lado + x * paso, -lado + y * paso) - nivel }
        // Cada lado de la cuadrícula que cruza la línea tiene un número: 2·esquina, si es acostado; 2·esquina + 1, si es de pie.
        val sigue = HashMap<Int, Int>()
        for (y in 0 until n) for (x in 0 until n) {
            val i = y * m + x; val a = f[i] > 0f; val b = f[i + 1] > 0f; val c = f[i + m + 1] > 0f; val d = f[i + m] > 0f
            if (a == b && b == c && c == d) continue
            val arriba = 2 * i; val derecha = 2 * (i + 1) + 1; val abajo = 2 * (i + m); val izquierda = 2 * i + 1
            // Se recorre dejando lo de dentro siempre al mismo lado: de cada lado por el que se entra al siguiente por el que se sale.
            val lados = intArrayOf(arriba, derecha, abajo, izquierda); val v = booleanArrayOf(a, b, c, d)
            for (j in 0..3) if (v[j] && !v[(j + 1) % 4]) { var q = (j + 3) % 4; while (!(!v[q] && v[(q + 1) % 4])) q = (q + 3) % 4; sigue[lados[j]] = lados[q] }
        }
        fun punto(e: Int): Offset { val i = e / 2; val o = if (e % 2 == 0) i + 1 else i + m; val t = (f[i] / (f[i] - f[o])).coerceIn(0.05f, 0.95f)
            val x = (i % m) + (if (e % 2 == 0) t else 0f); val y = (i / m) + (if (e % 2 == 0) 0f else t); return Offset(-lado + x * paso, -lado + y * paso) }
        val lineas = ArrayList<List<Offset>>()
        while (sigue.isNotEmpty()) {
            val primero = sigue.keys.first(); val l = ArrayList<Offset>(); var e = primero
            while (true) { val s = sigue.remove(e) ?: break; l += punto(e); e = s }
            if (l.size > 5) lineas += l
        }
        return lineas
    }

    /** Los contornos hechos trazo, llevados a su sitio con [mapa]: una curva suave cerrada por uno de cada dos puntos (en las gotas chicas, por todos, que si no salen picudas). */
    fun trazo(lineas: List<List<Offset>>, mapa: (Float, Float) -> Offset): Path = Path().apply {
        for (l in lineas) {
            val q = (if (l.size < 28) l else l.filterIndexed { i, _ -> i % 2 == 0 }).map { mapa(it.x, it.y) }; val s = q.size; if (s < 3) continue
            moveTo(q[0].x, q[0].y)
            for (i in 0 until s) { val a = q[(i + s - 1) % s]; val b = q[i]; val c = q[(i + 1) % s]; val d = q[(i + 2) % s]; cubicTo(b.x + (c.x - a.x) / 6f, b.y + (c.y - a.y) / 6f, c.x - (d.x - b.x) / 6f, c.y - (d.y - b.y) / 6f, c.x, c.y) }
            close()
        }
    }

    /**
     * El mapa de un vidrio con lo que se ha removido: cada punto gira alrededor del centro, más cuanto más lejos, y el agua, que no está
     * quieta, ondula un poco las orillas (lo que se mueve pasa por esas ondas, como por un vidrio desigual).
     */
    fun removido(v: VidrioSala, mapa: (Float, Float) -> Offset): (Float, Float) -> Offset = { x0, y0 ->
        val x = x0 + 0.034f * sin(7.3f * y0 + 5f * v.torcido) + 0.014f * sin(15f * y0 + 2f); val y = y0 + 0.034f * sin(6.7f * x0 + 3f * v.torcido) + 0.014f * sin(13f * x0 + 1f)
        val g = v.torcido * (x * x + y * y); val s = sin(g); val c = cos(g); mapa(x * c - y * s, x * s + y * c)
    }

    // Las orillas blandas: cuánto ocupan (en radios del vidrio) y cuánto tapan.
    private val SOMBRA = listOf(0.165f to 0.09f, 0.11f to 0.14f, 0.06f to 0.16f)
    private val SOMBRA_LIGERA = listOf(0.11f to 0.1f, 0.06f to 0.14f)
    private val DERRAME = listOf(0.075f to 0.16f, 0.05f to 0.26f, 0.026f to 0.42f)
    private val DERRAME_LIGERO = listOf(0.055f to 0.32f)

    /**
     * Una masa de aceite, con cuerpo: el color encendido en medio y hondo en la orilla, la gota más gruesa por dentro y el filo claro donde
     * dobla la luz. En el vidrio de la mesa ([lejos] = falso) la orilla es limpia; **proyectada en la pared, queda desenfocada**: su color
     * se derrama un poco fuera y el filo apenas se ve. [ligera]: lo que se dibuja quince veces por segundo lleva la mitad de orillas. [u], cuántas unidades mide el radio del vidrio; [k], lo que alumbra, de 0 a 1.
     */
    fun DrawScope.masa(gotas: List<GotaSala>, tonos: List<Color>, mapa: (Float, Float) -> Offset, u: Float, k: Float, noche: Color, n: Int = 52, filo: Float = 1f, lejos: Boolean = true, ligera: Boolean = false) {
        val forma = trazo(contornos(gotas, 1f, n), mapa); val g = gotas.maxBy { it.r }; val centro = mapa(g.x, g.y)
        fun t(c: Color) = lerp(noche, c, k)
        // Alrededor, la sombra blanda de la gota en el agua y, si está en la pared, lo que su color se derrama.
        for ((w, a) in if (ligera) SOMBRA_LIGERA else SOMBRA) drawPath(forma, noche.copy(alpha = a), style = Stroke(u * w, join = StrokeJoin.Round))
        if (lejos) for ((w, a) in if (ligera) DERRAME_LIGERO else DERRAME) drawPath(forma, lerp(t(tonos[2]), t(tonos[1]), 0.35f).copy(alpha = a), style = Stroke(u * w, join = StrokeJoin.Round))
        drawPath(forma, Brush.radialGradient(0f to t(tonos[0]), 0.36f to t(tonos[1]), 1f to t(tonos[2]), center = centro, radius = u * (g.r * 1.2f + 0.36f)))
        if (filo <= 0f) return
        drawPath(trazo(contornos(gotas, 1.22f, n), mapa), t(tonos[1]).copy(alpha = 0.4f)); drawPath(trazo(contornos(gotas, 1.75f, n), mapa), t(tonos[0]).copy(alpha = 0.2f))
        val claro = lerp(t(tonos[0]), Color.White, 0.25f); val orilla = trazo(contornos(gotas, 1.1f, n), mapa)
        if (lejos) for ((w, a) in listOf(0.035f to 0.12f, 0.014f to 0.24f)) drawPath(orilla, claro.copy(alpha = a * filo * k), style = Stroke(u * w, join = StrokeJoin.Round))
        else drawPath(orilla, claro.copy(alpha = 0.6f * filo * k), style = Stroke((u * 0.012f).coerceAtLeast(0.3f), join = StrokeJoin.Round))
    }

    /** Lo quieto de un vidrio, de atrás adelante: el agua, la segunda masa, las gotas de la orilla y la masa grande con sus burbujas. [ligera]: el del otro proyector, cortado por el marco, con la mitad de orillas blandas. */
    fun DrawScope.quieto(v: VidrioSala, t: TintasVidrio, redondo: Path, mapa: (Float, Float) -> Offset, u: Float, k: Float, noche: Color, agua: Float = 1f, lejos: Boolean = true, ligera: Boolean = false) {
        val o = mapa(0f, 0f); val m = removido(v, mapa)
        // La luz de un proyector es más fuerte en medio y se apaga hacia la orilla: allí deja ver lo que haya debajo (la pared, o el otro vidrio).
        drawPath(redondo, Brush.radialGradient(0f to lerp(noche, t.agua, k).copy(alpha = agua), 0.6f to lerp(noche, t.agua, 0.85f * k).copy(alpha = 0.9f * agua), 1f to lerp(noche, t.aguaHonda, k).copy(alpha = agua * agua * agua * 0.55f), center = o, radius = u * 1.08f))
        if (v.ascua.isNotEmpty() && v.traga) masa(v.ascua, t.ascua, m, u, k, noche, lejos = lejos, ligera = ligera)
        masa(v.otra, t.otra, m, u, 0.94f * k, noche, lejos = lejos, ligera = ligera)
        if (v.ascua.isNotEmpty() && !v.traga) masa(v.ascua, t.ascua, m, u, k, noche, lejos = lejos, ligera = ligera)
        for (g in v.sueltas) masa(listOf(g), if (g.r > 0.034f) t.cuerpo else t.nucleo, m, u, 0.8f * k, noche, 60, filo = 0f, lejos = lejos, ligera = true)
        masa(v.cuerpo, t.cuerpo, m, u, k, noche, lejos = lejos, ligera = ligera)
        for (g in v.burbujas) { val q = m(g.x, g.y); val r = g.r * u; drawCircle(lerp(noche, t.agua, 0.85f * k), r, q); drawCircle(lerp(noche, t.cuerpo[0], k).copy(alpha = if (lejos) 0.45f else 0.8f), r, q, style = Stroke((r * 0.16f).coerceAtLeast(0.3f))) }
    }

    /** Lo que se mueve: el corazón, que respira, los hilos amarillos de la orilla y una gota que sube. [encima]: lo que se ve a través de él (el relieve de la pared). */
    fun DrawScope.vivo(v: VidrioSala, t: TintasVidrio, mapa: (Float, Float) -> Offset, u: Float, k: Float, noche: Color, reloj: Float, n: Int = 40, lejos: Boolean = true, encima: DrawScope.() -> Unit = {}) {
        val m = removido(v, mapa)
        val gotas = v.corazon(reloj); masa(gotas, t.corazon, m, u, k, noche, n, filo = 0.8f, lejos = lejos, ligera = true)
        val hilos = trazo(v.hilos(reloj), m); if (lejos) drawPath(hilos, lerp(noche, t.nucleo[2], k).copy(alpha = 0.3f), style = Stroke(u * 0.03f, join = StrokeJoin.Round))
        drawPath(hilos, lerp(noche, t.nucleo[1], k)); if (lejos) drawPath(trazo(v.hilos(reloj, 0.45f), m), lerp(noche, t.nucleo[0], k).copy(alpha = 0.75f))
        for (g in v.suben(reloj)) if (g.r > 0.012f) { val q = mapa(g.x, g.y); drawCircle(lerp(noche, t.cuerpo[1], 0.7f * k), g.r * u, q); drawCircle(lerp(noche, t.cuerpo[0], 0.7f * k), g.r * u, q, style = Stroke(0.6f)) }
        clipPath(trazo(contornos(gotas, 0.95f, n), m)) { encima() }
    }

    // ---------------------------------------------------------------- Las tintas

    /** En la pared, sobre lo negro: el vidrio de esta mesa, cálido. */
    val CALIDO = TintasVidrio(Color(0xFF241652), Color(0xFF150B30), listOf(Color(0xFFFFADC8), Color(0xFFF2559E), Color(0xFF9A1F6C)), listOf(Color(0xFF93A2FF), Color(0xFF4A56D6), Color(0xFF241E80)),
        listOf(Color(0xFFFFC08A), Color(0xFFFB7446), Color(0xFFC22E40)), listOf(Color(0xFFFFF6CC), ColorSala.ACEITE, Color(0xFFB9B848)), listOf(Color(0xFFFF9C74), Color(0xFFE2503C), Color(0xFF8A2038)))
    /** El otro proyector: azules y violetas. */
    val FRIO = TintasVidrio(Color(0xFF151C5C), Color(0xFF0C0A2A), listOf(Color(0xFF7A8EF2), Color(0xFF3744B8), Color(0xFF1C186A)), listOf(Color(0xFFA872E2), Color(0xFF6E34B4), Color(0xFF38196A)),
        listOf(Color(0xFFD8A0FF), Color(0xFF9A4FE0), Color(0xFF5A2A9E)), listOf(Color(0xFFFFB0D0), Color(0xFFF2559C), Color(0xFFA02A74)), listOf(Color(0xFF7A8CFF), Color(0xFF3A46C0), Color(0xFF1E1C70)))
}
