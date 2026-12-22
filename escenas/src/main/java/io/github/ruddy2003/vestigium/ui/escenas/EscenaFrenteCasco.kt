package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraFrente.eje
import io.github.ruddy2003.vestigium.ui.escenas.CamaraFrente.p
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.lineTo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.moveTo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Semilla
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * **El casco del año** en su grada: una patrullera jubilada del Directorio, larga, de chapa color hueso con óxido, con la
 * proa roma, la franja oscura de la cabina, el puente encima y **el anillo partido** que la ceñía. Llega entera cada 10 de
 * marzo y el desguace se la va comiendo: primero las planchas de arriba y de la popa, luego las costillas; en febrero
 * queda la quilla. La **grada**, los **andamios** y la **grúa pórtico** no se mueven de su sitio.
 */
internal object CascoFrente {
    private val C = ColorFrente

    /** Por dónde va el desguace, según el arco `casco`. */
    enum class Fase { ENTERO, PELADO, COSTILLAS, QUILLA }

    /** Lo que queda del casco: la fase, y cuánta chapa ([chapa]) y cuántas costillas ([costillas]) siguen puestas, de 0 a 1. */
    class Estado(val fase: Fase, val chapa: Float, val costillas: Float)

    fun estado(arco: Float): Estado {
        val chapa = ((arco - 0.2f) / 0.72f).coerceIn(0f, 1f); val costillas = (arco / 0.3f).coerceIn(0f, 1f)
        return Estado(when { chapa >= 0.95f -> Fase.ENTERO; chapa > 0.35f -> Fase.PELADO; costillas > 0.3f -> Fase.COSTILLAS; else -> Fase.QUILLA }, chapa, costillas)
    }

    const val LARGO = 24f

    // ---------------------------------------------------------------- La forma

    /** Una cuaderna: a [t] metros de la proa, media manga [w], de [bajo] a [alto] metros del suelo. */
    private class Cuaderna(val t: Float, val w: Float, val bajo: Float, val alto: Float)

    private val CUADERNAS = listOf(
        Cuaderna(0f, 1.9f, 2.5f, 4.9f), Cuaderna(0.5f, 2.5f, 2.0f, 5.5f), Cuaderna(1.4f, 3.0f, 1.5f, 5.95f), Cuaderna(2.6f, 3.2f, 1.2f, 6.1f),
        Cuaderna(4.6f, 3.25f, 1.1f, 6.2f), Cuaderna(7f, 3.25f, 1.1f, 6.2f), Cuaderna(9.5f, 3.25f, 1.1f, 6.2f), Cuaderna(12f, 3.25f, 1.1f, 6.2f),
        Cuaderna(14.5f, 3.25f, 1.1f, 6.2f), Cuaderna(17f, 3.25f, 1.1f, 6.2f), Cuaderna(18f, 3.25f, 1.1f, 6.2f),
        Cuaderna(18.5f, 3.9f, 0.9f, 6.75f), Cuaderna(21f, 3.9f, 0.9f, 6.75f), Cuaderna(LARGO, 3.7f, 1.2f, 6.4f),
    )
    private val PUENTE = listOf(
        Cuaderna(9.4f, 1.9f, 6.0f, 6.9f), Cuaderna(10.6f, 2.3f, 6.0f, 8.9f), Cuaderna(13f, 2.3f, 6.0f, 9.0f), Cuaderna(16.4f, 2.3f, 6.0f, 8.9f),
    )

    /** La sección, de lo alto a lo bajo por el lado derecho: (parte de la media manga, parte del alto). */
    private val SECCION = listOf(Offset(0f, 1f), Offset(0.62f, 1f), Offset(0.88f, 0.95f), Offset(1f, 0.8f), Offset(1f, 0.52f), Offset(0.98f, 0.27f), Offset(0.8f, 0.07f), Offset(0.5f, 0f), Offset(0f, 0f))

    private fun punto(c: Cuaderna, i: Int, lado: Float = 1f): V3 { val s = SECCION[i]; return eje(c.t, s.x * c.w * lado, c.bajo + (c.alto - c.bajo) * s.y) }

    /** La normal de la cara de la sección entre [i] e i + 1, en el lado [lado]. */
    private fun normal(i: Int, lado: Float, proa: Float = 0f): V3 {
        val a = SECCION[i]; val b = SECCION[i + 1]
        val du = (b.x - a.x) * 3.25f; val dv = (b.y - a.y) * 5.1f; val n = sqrt(du * du + dv * dv + proa * proa)
        return CamaraFrente.dir(-proa / n, -dv / n * lado, du / n)
    }

    // ---------------------------------------------------------------- La chapa

    /** El color de la chapa: el hueso, con el óxido que sube de la panza. */
    private fun chapa(i: Int, t: Float): Color {
        val sucio = when (i) { 0, 1 -> 0.1f; 2 -> 0.05f; 3 -> 0f; 4 -> 0.3f; else -> 0.9f }
        return lerp(lerp(C.HUESO, C.HUESO_VIEJO, sucio), C.OXIDO_HONDO, if (i >= 5) 0.72f else 0f)
    }

    /** Si la plancha de la cuaderna [j], fila [i], sigue puesta con [v] de chapa: se empieza por la popa y por lo alto. */
    private fun puesta(j: Int, i: Int, v: Float): Boolean {
        if (v >= 0.999f) return true
        val lejos = CUADERNAS[j].t / LARGO; val alto = 1f - i / 7f
        val orden = 0.55f * lejos + 0.38f * alto + 0.07f * Azar(Semilla.de("frente", "plancha", j, i)).entero(100) / 100f
        return orden < 0.12f + 0.9f * v
    }

    /**
     * Las tiras de chapa de un cuerpo ([cuerpo]) por un [lado] (1, el que mira a la dársena; −1, el otro): cada fila de
     * planchas es una tira a lo largo, con su luz de punta a punta.
     */
    private fun DrawScope.tiras(v: VistaFrente, cuerpo: List<Cuaderna>, lado: Float, oscura: Boolean = false, queda: (Int, Int) -> Boolean) {
        for (i in 0 until SECCION.size - 1) {
            var j = 0
            while (j < cuerpo.size - 1) {
                if (!queda(j, i)) { j++; continue }
                var fin = j; while (fin < cuerpo.size - 1 && queda(fin, i) && (fin == j || !quiebra(cuerpo, fin))) fin++
                tira(v, cuerpo.subList(j, fin + 1), i, lado, oscura)
                j = fin
            }
        }
    }

    /** Si entre la cuaderna [j] − 1 y la [j] cambia la manga: ahí la tira se corta, porque la cara mira a otro lado. */
    private fun quiebra(c: List<Cuaderna>, j: Int): Boolean { val a = c[j - 1]; val b = c[j]; val d = c[j + 1]; return (b.w - a.w) / (b.t - a.t) != (d.w - b.w) / (d.t - b.t) }

    private fun DrawScope.tira(v: VistaFrente, tramo: List<Cuaderna>, i: Int, lado: Float, oscura: Boolean) {
        val a = tramo.first(); val b = tramo.last(); val proa = (b.w - a.w) / (b.t - a.t).coerceAtLeast(0.1f)
        val n = normal(i, lado, proa * 4f)
        val centro = (punto(a, i, lado) + punto(b, i + 1, lado)) * 0.5f
        if (!CamaraFrente.seVe(centro, n)) return
        val arriba = tramo.map { p(punto(it, i, lado)) }; val abajo = tramo.map { p(punto(it, i + 1, lado)) }
        val forma = poligono(arriba + abajo.reversed())
        val colores = tramo.map { c ->
            val q = (punto(c, i, lado) + punto(c, i + 1, lado)) * 0.5f
            if (oscura) v.cara(lerp(C.HUESO_VIEJO, C.OXIDO_HONDO, 0.55f), n, q, enSombra = true) else v.cara(chapa(i, c.t), n, q)
        }
        val x0 = (arriba.first() + abajo.first()) * 0.5f; val x1 = (arriba.last() + abajo.last()) * 0.5f
        val brocha = if (tramo.size < 2 || (x1 - x0).getDistance() < 1f) Brush.linearGradient(listOf(colores.first(), colores.first()), x0, x0 + Offset(1f, 0f))
        else {
            val largo = (x1 - x0).getDistance()
            Brush.linearGradient(*tramo.indices.map { k -> val q = (arriba[k] + abajo[k]) * 0.5f; ((q - x0).getDistance() / largo).coerceIn(0f, 1f) to colores[k] }.toTypedArray(), start = x0, end = x1)
        }
        drawPath(forma, brocha); drawPath(forma, brocha, style = Stroke(0.5f, join = StrokeJoin.Round))
    }

    /** La cara plana de la proa, con la franja de la cabina que la cruza. */
    private fun DrawScope.proa(v: VistaFrente) {
        val c = CUADERNAS[0]; val n = CamaraFrente.dir(-1f, 0f, 0.1f)
        val borde = (0 until SECCION.size).map { p(punto(c, it, -1f)) } + (SECCION.size - 1 downTo 0).map { p(punto(c, it, 1f)) }
        val color = v.cara(C.HUESO, n, eje(0f, 0f, 3.7f))
        drawPath(poligono(borde), color); drawPath(poligono(borde), color, style = Stroke(0.5f))
        val bajo = listOf(5, 6, 7).map { p(punto(c, it, -1f)) } + listOf(7, 6, 5).map { p(punto(c, it, 1f)) }
        drawPath(poligono(bajo), v.cara(chapa(5, 0f), n, eje(0f, 0f, 3f)))
    }

    /** La franja de la cabina: vidrio oscuro de lado a lado de la proa, con un filo de cielo. */
    private fun DrawScope.cabina(v: VistaFrente) {
        val a = 0.57f; val b = 0.83f
        fun en(c: Cuaderna, y: Float, lado: Float) = p(eje(c.t - 0.04f, (c.w + 0.03f) * lado * (if (y > 0.8f) 0.985f else 1f), c.bajo + (c.alto - c.bajo) * y))
        val cs = CUADERNAS.take(4) + Cuaderna(4.2f, 3.25f, 1.1f, 6.2f)
        val oscuro = v.encendida(v.l.tono(Color(0xFF26363A), 0.04f), C.HIERRO, CamaraFrente.dir(-1f, 0.3f, 0.3f), eje(0f, 0f, 4.4f))
        for (lado in listOf(-1f, 1f)) {
            val n = CamaraFrente.dir(-0.5f, lado, 0f); if (!CamaraFrente.seVe(eje(1.5f, 3f * lado, 4.5f), n)) continue
            val forma = poligono(cs.map { en(it, b, lado) } + en(Cuaderna(5.4f, 3.25f, 1.1f, 6.2f), b, lado) + cs.reversed().map { en(it, a, lado) })
            drawPath(forma, oscuro)
        }
        drawPath(poligono(en(cs[0], b, -1f), en(cs[0], b, 1f), en(cs[0], a, 1f), en(cs[0], a, -1f)), oscuro)
        val filo = lerp(v.l.medio, Color.White, 0.2f).copy(alpha = 0.55f)
        val linea = Path(); (listOf(en(cs[0], b - 0.05f, -1f)) + cs.map { en(it, b - 0.05f, 1f) }).forEachIndexed { k, q -> if (k == 0) linea.moveTo(q) else linea.lineTo(q) }
        drawPath(linea, filo, style = Stroke(1.1f))
    }

    // ---------------------------------------------------------------- El anillo

    private const val ANILLO_T = 5.8f
    private const val ANILLO_ANCHO = 1.7f
    private const val ANILLO_ALTO = 4.1f
    private const val FUERA = 5.9f
    private const val DENTRO = 4.75f

    /**
     * Un tramo del anillo, de [desde] a [hasta] grados (0, a la derecha; 90, arriba): su cara de fuera o de dentro y el
     * canto de delante. El anillo está cortado a ras de la grada y **partido** en lo alto.
     */
    private fun DrawScope.anillo(v: VistaFrente, desde: Float, hasta: Float, cae: Float = 0f) {
        fun q(g: Float, radio: Float, t: Float): V3 { val a = g * PI.toFloat() / 180f; return eje(ANILLO_T + t, cos(a) * radio, (ANILLO_ALTO + sin(a) * radio - cae).coerceAtLeast(0.05f)) }
        val pasos = ((hasta - desde) / 6f).toInt().coerceAtLeast(1)
        val color = lerp(C.HUESO_VIEJO, C.HIERRO_CLARO, 0.62f)
        fun cara(a: V3, b: V3, c: V3, d: V3, n: V3, propio: Color) {
            val centro = (a + b + c + d) * 0.25f
            if (!CamaraFrente.seVe(centro, n)) return
            val f = poligono(p(a), p(b), p(c), p(d)); val k = v.cara(propio, n, centro)
            drawPath(f, k); drawPath(f, k, style = Stroke(0.5f))
        }
        val tramos = (0 until pasos).map { desde + (hasta - desde) * it / pasos to desde + (hasta - desde) * (it + 1) / pasos }
        for ((g0, g1) in tramos) {
            val a = (g0 + g1) / 2f * PI.toFloat() / 180f; val w = ANILLO_ANCHO
            cara(q(g0, DENTRO, 0f), q(g1, DENTRO, 0f), q(g1, DENTRO, w), q(g0, DENTRO, w), CamaraFrente.dir(0f, -cos(a), -sin(a)), lerp(color, C.OXIDO, 0.35f))
        }
        for ((g0, g1) in tramos) {
            val a = (g0 + g1) / 2f * PI.toFloat() / 180f; val w = ANILLO_ANCHO
            cara(q(g0, FUERA, 0f), q(g1, FUERA, 0f), q(g1, FUERA, w), q(g0, FUERA, w), CamaraFrente.dir(0f, cos(a), sin(a)), color)
        }
        for ((g0, g1) in tramos) cara(q(g0, DENTRO, 0f), q(g1, DENTRO, 0f), q(g1, FUERA, 0f), q(g0, FUERA, 0f), CamaraFrente.dir(-1f, 0f, 0f), lerp(color, C.OXIDO, 0.12f))
        // Los cortes: el óxido vivo donde se partió.
        for (g in listOf(desde, hasta)) if (g in 30f..150f) drawPath(poligono(p(q(g, DENTRO, 0f)), p(q(g, FUERA, 0f)), p(q(g, FUERA, ANILLO_ANCHO)), p(q(g, DENTRO, ANILLO_ANCHO))), v.cara(C.OXIDO, CamaraFrente.dir(0f, 0.6f, 0.6f), q(g, FUERA, 0f)))
    }

    /** Un brazo que une el casco con el anillo, a [g] grados. */
    private fun DrawScope.brazo(v: VistaFrente, g: Float) {
        val a = g * PI.toFloat() / 180f; val t = ANILLO_T + ANILLO_ANCHO / 2f
        val r0 = if (g in 60f..120f) 2f else 3.1f
        val u = p(eje(t, cos(a) * r0, ANILLO_ALTO - 0.4f + sin(a) * r0)); val w = p(eje(t, cos(a) * DENTRO, ANILLO_ALTO - 0.4f + sin(a) * DENTRO))
        drawLine(v.cara(C.HIERRO, CamaraFrente.dir(-0.6f, 0.6f, 0.3f), eje(t, 4f, 4f)), u, w, 0.75f * CamaraFrente.k(30f), StrokeCap.Butt)
    }

    // ---------------------------------------------------------------- La grada

    /** La losa de la grada con sus carriles, por donde se arrastran los cascos: baja hacia quien mira. */
    fun DrawScope.grada(v: VistaFrente) {
        val losa = listOf(eje(-7f, -4.6f, 0f), eje(-7f, 4.6f, 0f), eje(28f, 4.6f, 0f), eje(28f, -4.6f, 0f)).map { p(it) }
        val claro = v.piso(lerp(C.HORMIGON, C.POLVO, 0.15f), 20f); val hondo = v.piso(lerp(C.HORMIGON, C.TIERRA, 0.3f), 40f)
        drawPath(poligono(losa), Brush.linearGradient(listOf(claro, hondo), losa[1], losa[2]))
        for (u in listOf(-1.9f, 1.9f)) {
            val c = v.piso(lerp(C.HIERRO, C.OXIDO_HONDO, 0.4f), 24f)
            drawPath(poligono(p(eje(-7f, u - 0.22f, 0.02f)), p(eje(-7f, u + 0.22f, 0.02f)), p(eje(28f, u + 0.22f, 0.02f)), p(eje(28f, u - 0.22f, 0.02f))), c)
        }
    }

    /** Los calzos: los tacos de madera sobre los que descansa el casco. */
    private fun DrawScope.calzos(v: VistaFrente) {
        var t = LARGO - 1f
        while (t > 1f) {
            for (u in listOf(-1.9f, 1.9f)) {
                val a = eje(t, u, 0f); val b = 0.55f; val h = 1.12f
                val lado = poligono(p(eje(t - b, u + b, 0f)), p(eje(t + b, u + b, 0f)), p(eje(t + b, u + b, h)), p(eje(t - b, u + b, h)))
                val frente = poligono(p(eje(t - b, u - b, 0f)), p(eje(t - b, u + b, 0f)), p(eje(t - b, u + b, h)), p(eje(t - b, u - b, h)))
                val madera = lerp(C.OXIDO_HONDO, C.HIERRO, 0.45f)
                drawPath(frente, v.cara(madera, CamaraFrente.dir(-1f, 0f, 0f), a)); drawPath(lado, v.cara(madera, CamaraFrente.DERECHA, a))
            }
            t -= 3.1f
        }
    }

    // ---------------------------------------------------------------- Las costillas y la quilla

    /**
     * El esqueleto: la quilla y las costillas que quedan, en pares, como las de un animal varado. Las de la popa se cortan
     * antes; las de cerca de la proa duran hasta el final, cada vez más bajas.
     */
    private fun DrawScope.esqueleto(v: VistaFrente, e: Estado) {
        val hierro = lerp(C.HUESO, C.OXIDO, 0.14f)
        val n = 12
        for (i in n - 1 downTo 0) {
            val t = 1.6f + i * (LARGO - 2.8f) / (n - 1)
            val az = Azar(Semilla.de("frente", "costilla", i)).entero(100) / 100f
            val alto = 0.2f + 1.9f * e.costillas + 0.62f * (1f - 1.5f * t / LARGO) - 0.3f * az
            if (alto < 0.12f) continue
            val c = CUADERNAS.last { it.t <= t }
            for (lado in listOf(-1f, 1f)) {
                val puntos = costilla(Cuaderna(t, c.w, c.bajo + 0.5f, c.alto), alto.coerceAtMost(1f), lado)
                val k = CamaraFrente.k(puntos[0].z)
                val luz = v.cara(hierro, CamaraFrente.dir(-0.2f, if (lado > 0f) 1f else 0.4f, 0.2f), puntos.last()); val som = v.cara(lerp(hierro, C.OXIDO_HONDO, 0.45f), CamaraFrente.dir(-1f, 0f, 0f), puntos.last())
                for ((dt, color) in listOf(0.0f to som, 0.34f to luz)) {
                    val camino = Path().apply { puntos.forEachIndexed { j, q -> val o = p(q + CamaraFrente.EJE * dt); if (j == 0) moveTo(o) else lineTo(o) } }
                    drawPath(camino, color, style = Stroke(0.4f * k, cap = StrokeCap.Butt, join = StrokeJoin.Round))
                }
            }
        }
        // La quilla: una viga larga sobre los calzos.
        val b = 0.5f; val y0 = 1.1f; val y1 = 1.9f
        drawPath(poligono(p(eje(0.4f, b, y0)), p(eje(LARGO, b, y0)), p(eje(LARGO, b, y1)), p(eje(0.4f, b, y1))), v.cara(hierro, CamaraFrente.DERECHA, eje(10f, b, 1.5f)))
        drawPath(poligono(p(eje(0.4f, -b, y0)), p(eje(0.4f, b, y0)), p(eje(0.4f, b, y1)), p(eje(0.4f, -b, y1))), v.cara(hierro, CamaraFrente.dir(-1f, 0f, 0f), eje(0f, 0f, 1.5f)))
    }

    /** El arco de una costilla de la sección [c], de la quilla hasta [alto] (parte del alto), por un [lado]. */
    private fun costilla(c: Cuaderna, alto: Float, lado: Float): List<V3> {
        val fin = ArrayList<V3>(); val ys = SECCION.subList(1, SECCION.size).reversed()
        for (i in ys.indices) {
            val a = ys[i]; val b = ys.getOrNull(i + 1)
            fin += eje(c.t, a.x * c.w * lado, c.bajo + (c.alto - c.bajo) * a.y)
            if (b == null) break
            if (b.y > alto) { val f = ((alto - a.y) / (b.y - a.y).coerceAtLeast(0.01f)).coerceIn(0f, 1f); fin += eje(c.t, (a.x + (b.x - a.x) * f) * c.w * lado, c.bajo + (c.alto - c.bajo) * alto.coerceAtLeast(a.y)); break }
        }
        return fin
    }

    /** El montón de chapa: lo que se le quita al casco se apila a su izquierda, y crece mientras él mengua. */
    private fun DrawScope.monton(v: VistaFrente, e: Estado) {
        val cuanto = 1f - e.chapa; if (cuanto < 0.1f) return
        val az = Azar(Semilla.de("frente", "monton")); val n = (3 + 9 * cuanto).toInt()
        for (i in 0 until n) {
            val fila = i / 4; val t = 3f + 3.4f * (i % 4) + az.entero(100) / 90f; val u = -7.6f + az.entero(100) / 80f; val alto = 0.15f + 0.75f * fila
            val largo = 2.6f + az.entero(100) / 60f; val sube = 0.8f + az.entero(100) / 80f
            val propio = when (az.entero(5)) { 0 -> C.OXIDO; 1 -> C.HIERRO_CLARO; 2 -> C.OXIDO_HONDO; else -> C.HUESO_VIEJO }
            val q = listOf(eje(t, u + 1.6f, alto), eje(t + largo, u + 1.8f, alto + 0.1f), eje(t + largo * 0.9f, u + 0.2f, alto + sube), eje(t + largo * 0.15f, u, alto + sube * 1.15f))
            drawPath(poligono(q.map { p(it) }), v.cara(propio, CamaraFrente.dir(-0.2f, 0.8f, 0.55f), q[0])); drawLine(v.cara(lerp(propio, C.TINTA, 0.5f), CamaraFrente.dir(-1f, 0f, 0f), q[0]), p(q[0]), p(q[1]), 1f)
        }
    }

    // ---------------------------------------------------------------- Todo

    /** La sombra del casco (o de lo que queda) en la grada. */
    private fun DrawScope.sombraDebajo(v: VistaFrente, e: Estado) {
        val k = if (e.chapa > 0.2f) 0.8f else 0.3f
        val forma = poligono(listOf(eje(-0.6f, 3.6f, 0f), eje(LARGO, 4.2f, 0f), eje(LARGO, -4.2f, 0f), eje(-0.6f, -3.6f, 0f)).map { p(it) })
        drawPath(forma, lerp(v.l.tono(C.OXIDO_HONDO), C.TINTA, 0.55f).copy(alpha = k))
    }

    /** El casco del año en su grada, de atrás adelante. */
    fun DrawScope.casco(v: VistaFrente) {
        val e = v.casco
        monton(v, e)
        sombraDebajo(v, e)
        porticoDeAtras(v)
        if (e.chapa > 0.05f) anillo(v, 96f, 215f, cae = 0.35f)
        calzos(v)
        if (e.chapa < 0.95f) {
            tiras(v, CUADERNAS, -1f, oscura = true) { j, i -> i in 2..7 && puesta(j, i, e.chapa) }
            esqueleto(v, e)
        }
        if (e.chapa > 0.6f) { for (l in listOf(-1f, 1f)) tiras(v, PUENTE, l) { _, i -> i < 6 }; vidrios(v) }
        if (e.chapa > 0f) {
            for (l in listOf(-1f, 1f)) tiras(v, CUADERNAS, l) { j, i -> puesta(j, i, e.chapa) }
            proa(v); cabina(v); senales(v, e)
        }
        if (e.chapa > 0.05f) { sombraDelAnillo(v); brazo(v, 0f); anillo(v, -40f, 62f) }
        andamios(v)
        porticoDeDelante(v)
    }

    /** Los vidrios del puente. */
    private fun DrawScope.vidrios(v: VistaFrente) {
        val a = PUENTE[1]; val b = PUENTE[3]
        fun en(c: Cuaderna, y: Float) = p(eje(c.t, c.w + 0.02f, c.bajo + (c.alto - c.bajo) * y))
        drawPath(poligono(en(a, 0.56f), en(b, 0.56f), en(b, 0.8f), en(a, 0.8f)), v.l.tono(Color(0xFF26363A), 0.05f))
    }

    /** Lo que da escala y dice de quién era: la franja de óxido que chorrea, las juntas de las planchas y una compuerta. */
    private fun DrawScope.senales(v: VistaFrente, e: Estado) {
        fun en(t: Float, y: Float): Offset { val c = CUADERNAS.last { it.t <= t }; return p(eje(t, c.w + 0.02f, c.bajo + (c.alto - c.bajo) * y)) }
        val junta = lerp(v.cara(C.HUESO_VIEJO, CamaraFrente.DERECHA, eje(9f, 3.2f, 4f)), v.l.tono(C.OXIDO_HONDO), 0.55f).copy(alpha = 0.6f)
        for (j in listOf(4, 5, 6, 7, 8, 9)) if (puesta(j, 3, e.chapa)) { val t = CUADERNAS[j].t; drawLine(junta, en(t, 0.8f), en(t, 0.27f), 0.7f) }
        // Las planchas cambiadas, de otro color, y el óxido que chorrea bajo la cabina, las juntas y la cubierta.
        val otra = v.cara(lerp(C.HUESO_VIEJO, C.CHAPA, 0.45f), CamaraFrente.DERECHA, eje(9f, 3.2f, 3f)); val oxido = v.cara(C.OXIDO, CamaraFrente.DERECHA, eje(9f, 3.2f, 2f))
        if (puesta(8, 3, e.chapa)) drawPath(poligono(en(14.5f, 0.8f), en(17f, 0.8f), en(17f, 0.52f), en(14.5f, 0.52f)), otra)
        if (puesta(4, 4, e.chapa)) drawPath(poligono(en(2.9f, 0.52f), en(4.6f, 0.52f), en(4.6f, 0.27f), en(2.9f, 0.27f)), otra)
        for ((k, q) in listOf(Offset(5.4f, 0.8f), Offset(8.4f, 0.8f), Offset(10.8f, 0.6f), Offset(13.4f, 0.8f), Offset(2.0f, 0.55f), Offset(16.2f, 0.52f)).withIndex()) {
            if (!puesta(3 + k, 4, e.chapa)) continue
            val az = Azar(Semilla.de("frente", "oxido", k)); var t = q.x
            repeat(5) {
                val w = 0.14f + az.entero(100) / 320f; val largo = (0.12f + az.entero(100) / 260f).coerceAtMost(q.y - 0.14f)
                val a = en(t, q.y); val b = en(t, q.y - largo)
                drawPath(poligono(a, en(t + w, q.y), en(t + w * 0.75f, q.y - largo), en(t + w * 0.25f, q.y - largo)), Brush.verticalGradient(listOf(oxido.copy(alpha = 0.8f), oxido.copy(alpha = 0.55f), oxido.copy(alpha = 0f)), a.y, b.y))
                t += w + az.entero(100) / 900f
            }
        }
        // Las troneras: una fila de huecos oscuros que da la escala.
        val vidrio = v.l.tono(Color(0xFF2A3839), 0.05f)
        for (j in 0..5) { val t = 9.6f + 1.35f * j; if (puesta(CUADERNAS.indexOfLast { it.t <= t }, 3, e.chapa)) drawPath(poligono(en(t, 0.71f), en(t + 0.6f, 0.71f), en(t + 0.6f, 0.6f), en(t, 0.6f)), vidrio) }
        // La compuerta abierta por donde entran a cortar.
        val hueco = lerp(v.l.tono(C.OXIDO_HONDO), C.TINTA, 0.6f)
        drawPath(poligono(en(10.4f, 0.08f), en(12.2f, 0.08f), en(12.2f, 0.5f), en(10.4f, 0.5f)), hueco)
    }

    private fun DrawScope.sombraDelAnillo(v: VistaFrente) {
        if (v.sol.fuerza < 0.05f) return
        fun en(t: Float, y: Float) = p(eje(t, 3.27f, 1.1f + 5.1f * y))
        val c = lerp(v.sol.rayo.color, C.TINTA, 0.1f)
        drawPath(poligono(en(ANILLO_T + 1.2f, 0.96f), en(ANILLO_T + 3.1f, 0.96f), en(ANILLO_T + 2.7f, 0.12f), en(ANILLO_T + 0.8f, 0.12f)), c.copy(alpha = 0.34f * v.sol.fuerza))
    }

    // ---------------------------------------------------------------- Los andamios y la grúa pórtico

    private fun hierro(v: VistaFrente, en: V3, claro: Float = 0f) = v.cara(lerp(C.HIERRO, C.HIERRO_CLARO, claro), CamaraFrente.dir(-0.9f, 0.3f, 0.1f), en)

    /** Los andamios de la popa, por el lado de la dársena: tres pisos de tablones y sus postes. */
    private fun DrawScope.andamios(v: VistaFrente) {
        val u0 = 4.5f; val u1 = 5.5f; val ts = listOf(12.4f, 14.8f, 17.2f, 19.6f); val pisos = listOf(2.2f, 4.2f)
        val palo = hierro(v, eje(16f, u1, 3f), 0.25f); val tabla = v.cara(lerp(C.TIERRA, C.HUESO_VIEJO, 0.45f), V3(0f, 0.6f, -0.8f), eje(16f, u1, 3f))
        for (t in ts) drawLine(lerp(palo, C.TINTA, 0.2f), p(eje(t, u0, 0f)), p(eje(t, u0, 6f)), 0.8f)
        for (h in pisos) {
            drawPath(poligono(p(eje(ts.first() - 0.3f, u1, h)), p(eje(ts.last() + 0.3f, u1, h)), p(eje(ts.last() + 0.3f, u0, h)), p(eje(ts.first() - 0.3f, u0, h))), lerp(tabla, C.TINTA, 0.5f))
            drawLine(tabla, p(eje(ts.first() - 0.3f, u1, h)), p(eje(ts.last() + 0.3f, u1, h)), 2f)
        }
        for (t in ts) drawLine(palo, p(eje(t, u1, 0f)), p(eje(t, u1, 6.2f)), 1.2f)
        drawLine(palo, p(eje(ts[0], u1, 0f)), p(eje(ts[1], u1, 2.2f)), 0.8f); drawLine(palo, p(eje(ts[1], u1, 2.2f)), p(eje(ts[2], u1, 4.2f)), 0.8f)
    }

    private const val PORTICO_T = 23.4f
    private const val PORTICO_U = 5.7f
    private const val PORTICO_ALTO = 14.6f

    /** Una pata del pórtico, en A, a [u] del eje. */
    private fun DrawScope.pata(v: VistaFrente, u: Float) {
        val arriba = eje(PORTICO_T, u, PORTICO_ALTO); val luz = hierro(v, arriba, 0.35f); val som = hierro(v, arriba, 0f)
        for ((dt, c) in listOf(1.9f to som, -1.9f to luz)) {
            val g = 0.36f
            drawPath(poligono(p(eje(PORTICO_T + dt - g, u, 0f)), p(eje(PORTICO_T + dt + g, u, 0f)), p(eje(PORTICO_T + dt * 0.25f + g, u, PORTICO_ALTO)), p(eje(PORTICO_T + dt * 0.25f - g, u, PORTICO_ALTO))), c)
        }
        drawLine(som, p(eje(PORTICO_T - 1.2f, u, 5f)), p(eje(PORTICO_T + 1.2f, u, 5f)), 0.4f * CamaraFrente.k(arriba.z))
    }

    private fun DrawScope.porticoDeAtras(v: VistaFrente) { pata(v, -PORTICO_U) }

    /** La viga del pórtico, con su pata de este lado, el carro y el gancho: cruza por detrás de la popa. */
    private fun DrawScope.porticoDeDelante(v: VistaFrente) {
        val a = -PORTICO_U - 1.2f; val b = PORTICO_U + 2.6f; val h0 = PORTICO_ALTO - 0.6f; val h1 = PORTICO_ALTO + 0.8f; val t = PORTICO_T - 0.6f
        fun q(u: Float, h: Float) = p(eje(t, u, h))
        val cara = hierro(v, eje(t, 0f, h1), 0.12f)
        drawPath(poligono(q(a, h0), q(b, h0), q(b, h1), q(a, h1)), cara)
        drawLine(hierro(v, eje(t, 0f, h1), 0.8f), q(a, h1), q(b, h1), 1f)
        pata(v, PORTICO_U)
        // El carro y su gancho.
        val u = -4.2f
        drawPath(poligono(q(u - 0.9f, h0 - 0.8f), q(u + 0.9f, h0 - 0.8f), q(u + 0.9f, h0 + 0.2f), q(u - 0.9f, h0 + 0.2f)), hierro(v, eje(t, u, h0), 0f))
        drawLine(hierro(v, eje(t, u, h0)), q(u, h0 - 0.6f), q(u, 9f), 0.8f)
        drawCircle(hierro(v, eje(t, u, 9f)), 1.5f, q(u, 8.9f))
        if (v.noche > 0.2f) for (e in listOf(a, b)) { mancha(q(e, h1 + 0.4f), 6f, 6f, C.PILOTO_ROJO, 0.5f * v.noche); drawCircle(lerp(C.PILOTO_ROJO, Color.White, 0.3f), 1.1f, q(e, h1 + 0.3f)) }
    }
}
