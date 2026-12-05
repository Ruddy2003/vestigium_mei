package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaLibretaPirata as P
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.mancha
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.ideario.vetas
import io.github.ruddy2003.vestigium.ui.muebles.pinceladas
import kotlin.math.ceil
import kotlin.math.floor

/** Un polígono cerrado por sus esquinas, ya puestas en el lienzo (tres, cuatro o seis). */
internal fun poligonoLibretaPirata(a: Offset, b: Offset, c: Offset): Path = Path().apply {
    moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); close()
}

internal fun poligonoLibretaPirata(a: Offset, b: Offset, c: Offset, d: Offset): Path = Path().apply {
    moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); lineTo(d.x, d.y); close()
}

internal fun poligonoLibretaPirata(a: Offset, b: Offset, c: Offset, d: Offset, e: Offset, f: Offset): Path = Path().apply {
    moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); lineTo(d.x, d.y); lineTo(e.x, e.y); lineTo(f.x, f.y); close()
}

/**
 * El rincón fijo de la libreta de Pirata, que se pinta una vez por tamaño y modo: el forro de tracas de pino embreado de la bodega
 * del Ideario, con su comba, sus costuras de brea y estopa, sus topes clavados, el óxido y la sal; la cubierta por debajo y el
 * durmiente con sus pernos; la cuaderna de roble con su codo a la derecha; el plan de tablas; la escala de la escotilla que baja
 * en diagonal por la izquierda, y la cuadrícula del enjaretado que la luz (de día el sol, de noche la luna) deja en el forro.
 * Después, el cofre de marino y lo que hay en él y a su pie ([PiezasLibretaPirata]).
 */
internal object RinconLibretaPirata {

    fun DrawScope.rincon(s: SitioLibretaPirata, a: AireLibretaPirata) {
        forro(s, a)
        reja(s, a)
        costuras(s, a)
        clavazon(s, a)
        techoYDurmiente(s, a)
        cuaderna(s, a)
        plan(s, a)
        escala(s, a)
        with(PiezasLibretaPirata) {
            adujada(s, a)
            cofre(s, a)
            tapaCofre(s, a)
            tintero(s, a)
            farol(s, a)
            carretel(s, a)
        }
    }

    /**
     * Pinta [r] del color [c] con la luz que le llega a cada punto: franjas de arriba abajo, cada una con un degradado a lo ancho
     * de [n] paradas. Así la luz del farol y la de la luna (o la del día) quedan pintadas en la superficie, sin velos encima.
     */
    fun DrawScope.superficie(s: SitioLibretaPirata, a: AireLibretaPirata, c: Color, r: Rect, f: Float = 0f, paso: Float = 2.5f, n: Int = 21) {
        val alto = ceil(paso * s.U)
        var y = r.top
        while (y < r.bottom) {
            val y1 = minOf(r.bottom, floor(y) + alto)
            val ym = (y + y1) / 2f
            val paradas = Array(n) { i ->
                val k = i / (n - 1f)
                k to s.en(a, c, Offset(r.left + r.width * k, ym), f)
            }
            drawRect(Brush.horizontalGradient(*paradas, startX = r.left, endX = r.right), Offset(r.left, y), Size(r.width, minOf(r.bottom, y1 + 1f) - y))
            y = y1
        }
    }

    /** Un degradado a lo ancho con un brillo (o una sombra) que sigue la luz de cada punto, a la altura [y]. */
    private fun SitioLibretaPirata.filo(a: AireLibretaPirata, y: Float, alfa: Float, n: Int = 11): Brush {
        val paradas = Array(n) { i ->
            val t = i / (n - 1f)
            val p = Offset(w * t, y)
            t to (if (a.oscuro) a.brillo(alfa, kFarol(p), kLuna(p) * 0.7f) else a.brillo(alfa * (0.55f + 0.45f * sol(p))))
        }
        return Brush.horizontalGradient(*paradas, startX = 0f, endX = w)
    }

    /** Dónde cae la costura [k] del forro a la altura de [x]: las tracas se comban hacia los lados (suben hacia proa y popa). */
    fun SitioLibretaPirata.costura(k: Int, x: Float): Float {
        val d = (x - cx) / (270f * U)
        return durmiente + traca * (k + 0.35f) - 7f * U * d * d * (0.3f + 0.07f * k)
    }

    private fun SitioLibretaPirata.tracas(): Int = ((plan - durmiente) / traca).toInt() + 1

    /**
     * El forro: la luz pintada en él (de día, la de la escotilla, alta a la izquierda; de noche, el charco del farol, cortado arriba
     * por su sombrerete, y el frío de la luna a la izquierda), el tono de cada traca, las vetas, la sal de abajo y lo hondo de la
     * junta con el plan.
     */
    private fun DrawScope.forro(s: SitioLibretaPirata, a: AireLibretaPirata) {
        val U = s.U; val w = s.w
        val r = Rect(0f, s.durmiente, w, s.plan)
        superficie(s, a, P.CASCO, r, 0f)
        // Cada traca, de su tono: unas más claras (más lavadas por la sal), otras más hondas (más brea).
        val n = s.tracas()
        for (k in 0 until n) {
            val t = Path()
            val paso = 12f * U
            var x = 0f
            t.moveTo(0f, s.costura(k - 1, 0f))
            while (x < w + paso) { t.lineTo(x, s.costura(k - 1, x)); x += paso }
            x = w + paso
            while (x > -paso) { t.lineTo(x, s.costura(k, x)); x -= paso }
            t.close()
            val z = azar(7001, k)
            val tono = when {
                a.oscuro -> a.sombra(0.05f + 0.1f * z)
                z < 0.4f -> P.SOL.copy(alpha = 0.06f + 0.08f * z)
                else -> P.ALQUITRAN.copy(alpha = 0.03f + 0.07f * (z - 0.4f))
            }
            clipRect(0f, s.durmiente, w, s.plan) { drawPath(t, tono) }
        }
        vetas(r, P.VETA.copy(alpha = if (a.oscuro) 0.12f else 0.16f), 7002, densidad = 0.55f, grosor = 0.55f, ondulacion = 0.6f)
        pinceladas(r, if (a.oscuro) P.NOCHE else P.CASCO_OSC, 7003, 30, U, if (a.oscuro) 0.05f else 0.08f)
        // La sal: la marca de la sentina abajo, blanquecina, con su cerco ondulado.
        val sal = Rect(0f, s.plan - 26f * U, w, s.plan)
        pinceladas(sal, P.LONA, 7004, 26, U, if (a.oscuro) 0.025f else 0.09f)
        val cerco = Path().apply {
            var x = 0f; var j = 0
            moveTo(0f, s.plan - 18f * U)
            while (x < w) {
                val nx = x + (14f + 12f * azar(7005, j)) * U
                quadraticTo((x + nx) / 2f, s.plan - (18f + 5f * azar(7006, j)) * U, nx, s.plan - (16f + 4f * azar(7007, j)) * U)
                x = nx; j++
            }
        }
        drawPath(cerco, (if (a.oscuro) P.LUNA else P.LONA).copy(alpha = if (a.oscuro) 0.06f else 0.22f), style = Stroke(1f * U))
        // Lo hondo de la junta con el plan: el forro dobla hacia el pantoque y la luz no llega.
        drawRect(Brush.verticalGradient(listOf(Color.Transparent, a.sombra(if (a.oscuro) 0.35f else 0.3f)), s.plan - 22f * U, s.plan),
            Offset(0f, s.plan - 22f * U), Size(w, 22f * U))
    }

    /**
     * La cuadrícula del enjaretado: la luz que baja por la escotilla cae en el forro de la izquierda en recuadros (de día, el sol
     * tibio; de noche, la luna fría y más débil), con su orilla blanda.
     */
    private fun DrawScope.reja(s: SitioLibretaPirata, a: AireLibretaPirata) {
        val A = s.rejaA; val B = s.rejaB; val D = s.rejaD
        val C = B + D - A
        fun p(u: Float, v: Float) = A + (B - A) * u + (D - A) * v
        val cols = 5; val filas = 4; val barra = 0.2f
        val celdas = Path()
        for (i in 0 until cols) for (j in 0 until filas) {
            val u0 = (i + barra / 2f) / cols; val u1 = (i + 1 - barra / 2f) / cols
            val v0 = (j + barra / 2f) / filas; val v1 = (j + 1 - barra / 2f) / filas
            val q0 = p(u0, v0); val q1 = p(u1, v0); val q2 = p(u1, v1); val q3 = p(u0, v1)
            celdas.moveTo(q0.x, q0.y); celdas.lineTo(q1.x, q1.y); celdas.lineTo(q2.x, q2.y); celdas.lineTo(q3.x, q3.y); celdas.close()
        }
        val borde = poligonoLibretaPirata(A, B, C, D)
        val luz = if (a.oscuro) P.LUNA else mezcla(P.SOL, P.CASCO, 0.12f)
        if (a.oscuro) {
            // De noche la luna baja más débil y el forro la funde: cada recuadro es un resplandor blando, sin lados rectos.
            for (i in 0 until cols) for (j in 0 until filas) {
                val q = p((i + 0.5f) / cols, (j + 0.5f) / filas)
                mancha(q, 19f * s.U, luz.copy(alpha = 0.2f - 0.03f * j))
            }
        } else {
            // La orilla blanda (la luz rebota en el forro alrededor) y los recuadros, más fuertes arriba, más cerca de la escotilla.
            drawPath(borde, Brush.linearGradient(listOf(luz.copy(alpha = 0.12f), luz.copy(alpha = 0.05f)), A, C))
            drawPath(celdas, Brush.linearGradient(listOf(luz.copy(alpha = 0.42f), luz.copy(alpha = 0.26f)), A, C))
        }
        // El polvo que flota en la luz que baja, de la escotilla a la reja.
        for (k in 0 until 26) {
            val q = A + (B - A) * azar(7090, k) + Offset(0f, -30f * s.U) * azar(7091, k) + (D - A) * (0.9f * azar(7092, k))
            drawCircle(luz.copy(alpha = (if (a.oscuro) 0.25f else 0.55f) * (0.4f + 0.6f * azar(7093, k))), (0.4f + 0.7f * azar(7094, k)) * s.U, q)
        }
    }

    /** Las costuras de las tracas: la brea honda con la estopa que asoma, y el filo de luz del canto de la traca de abajo. */
    private fun DrawScope.costuras(s: SitioLibretaPirata, a: AireLibretaPirata) {
        val U = s.U; val w = s.w
        val n = s.tracas()
        val brea = Path(); val canto = Path(); val estopa = Path()
        for (k in 0 until n) {
            val paso = 12f * U
            var x = 0f
            brea.moveTo(0f, s.costura(k, 0f)); canto.moveTo(0f, s.costura(k, 0f) + 1.3f * U)
            while (x < w + paso) {
                x += paso
                brea.lineTo(x, s.costura(k, x)); canto.lineTo(x, s.costura(k, x) + 1.3f * U)
            }
            // La estopa que asoma de la costura, en hebras cortas.
            for (j in 0 until 7) {
                val ex = s.cx + (-250f + 500f * azar(7010 + k, j)) * U
                val ey = s.costura(k, ex)
                estopa.moveTo(ex, ey - 0.2f * U); estopa.lineTo(ex + (2f + 3f * azar(7030 + k, j)) * U, ey + 0.2f * U)
            }
        }
        clipRect(0f, s.durmiente, w, s.plan) {
            drawPath(canto, s.filo(a, s.cx, if (a.oscuro) 0.35f else 0.32f, 13), style = Stroke(0.8f * U))
            drawPath(brea, s.pincel(a, P.ALQUITRAN, Rect(0f, s.plan * 0.5f, w, s.plan * 0.5f + 1f), -0.3f, 9), style = Stroke(1.7f * U))
            drawPath(estopa, s.pincel(a, P.ESTOPA, Rect(0f, s.plan * 0.5f, w, s.plan * 0.5f + 1f), 0f, 7), style = Stroke(0.6f * U, cap = StrokeCap.Round))
        }
    }

    /**
     * La clavazón: los topes de las tracas (la junta de dos tablas, con dos clavos a cada lado y su chorrera de óxido), las
     * cabillas de madera que las sujetan a las cuadernas de detrás y algún goterón de brea.
     */
    private fun DrawScope.clavazon(s: SitioLibretaPirata, a: AireLibretaPirata) {
        val U = s.U
        val n = s.tracas()
        val juntas = Path(); val juntasLuz = Path()
        for (k in 0 until n) {
            val topes = if (azar(7040, k) < 0.5f) 1 else 2
            for (j in 0 until topes) {
                val x = s.cx + (-230f + 460f * ((azar(7041 + k, j) + j * 0.5f) % 1f)) * U
                val y0 = s.costura(k - 1, x) + 0.8f * U; val y1 = s.costura(k, x) - 0.8f * U
                if (y1 <= s.durmiente || y0 >= s.plan) continue
                juntas.moveTo(x, y0); juntas.lineTo(x, y1)
                juntasLuz.moveTo(x + 0.9f * U, y0); juntasLuz.lineTo(x + 0.9f * U, y1)
                for (lado in 0..1) for (m in 0..1) {
                    val c = Offset(x + (if (lado == 0) -3.2f else 3.2f) * U, y0 + (y1 - y0) * (0.3f + 0.4f * m))
                    clavo(s, a, c, 1.1f, 5f + 6f * azar(7042 + k, j * 4 + lado * 2 + m))
                }
            }
            // Las cabillas, en las cuadernas de detrás (cada 66 dp), una por traca.
            var xc = s.cx - 231f * U
            while (xc < s.cx + 240f * U) {
                val y = (s.costura(k - 1, xc) + s.costura(k, xc)) / 2f
                if (y > s.durmiente + 4f * U && y < s.plan - 3f * U) {
                    val c = Offset(xc + (azar(7043, k) - 0.5f) * 2f * U, y)
                    drawCircle(s.en(a, P.ROBLE, c, -0.2f), 1.3f * U, c)
                    drawCircle(a.sombra(0.35f), 1.3f * U, c, style = Stroke(0.45f * U))
                }
                xc += 66f * U
            }
        }
        drawPath(juntas, s.pincel(a, P.ALQUITRAN, Rect(0f, 0f, s.w, 1f), -0.2f, 9, s.plan * 0.5f), style = Stroke(1.1f * U))
        drawPath(juntasLuz, s.filo(a, s.plan * 0.5f, 0.22f, 9), style = Stroke(0.5f * U))
        // Los goterones de brea que bajaron de alguna costura.
        for (j in 0 until 5) {
            val x = s.cx + (-200f + 400f * azar(7044, j)) * U
            val y = s.costura(2 + (azar(7045, j) * (n - 4)).toInt(), x)
            val largo = (4f + 7f * azar(7046, j)) * U
            drawLine(s.en(a, P.ALQUITRAN, Offset(x, y), -0.2f).copy(alpha = 0.7f), Offset(x, y), Offset(x + 0.3f * U, y + largo), 1.2f * U, StrokeCap.Round)
            drawCircle(s.en(a, P.ALQUITRAN, Offset(x, y), -0.2f).copy(alpha = 0.7f), 1f * U, Offset(x + 0.3f * U, y + largo))
        }
    }

    /** Un clavo de hierro: la cabeza con su luz y su sombra, y la chorrera de óxido de [chorrera] dp que baja de él. */
    fun DrawScope.clavo(s: SitioLibretaPirata, a: AireLibretaPirata, c: Offset, radio: Float, chorrera: Float) {
        val U = s.U
        if (chorrera > 0f) {
            val ox = s.en(a, P.OXIDO, c, 0f)
            drawRect(Brush.verticalGradient(listOf(ox.copy(alpha = if (a.oscuro) 0.35f else 0.45f), ox.copy(alpha = 0f)), c.y, c.y + chorrera * U),
                Offset(c.x - 0.55f * U, c.y), Size(1.1f * U, chorrera * U))
        }
        drawCircle(s.en(a, P.HIERRO, c, -0.2f), radio * U, c)
        drawCircle(a.brillo(if (a.oscuro) 0.5f else 0.45f, s.kFarol(c), s.kLuna(c) * 0.6f), radio * 0.4f * U, c + (if (a.oscuro && s.kFarol(c) > s.kLuna(c)) Offset(0.35f, -0.35f) else Offset(-0.35f, -0.35f)) * (radio * U))
    }

    /**
     * La cubierta vista por debajo (sus tablas, en lo alto) y el durmiente de roble que corre a lo largo, con sus pernos y sus
     * chorreras, el filo de luz de su canto y la sombra que deja en el forro.
     */
    private fun DrawScope.techoYDurmiente(s: SitioLibretaPirata, a: AireLibretaPirata) {
        val U = s.U; val w = s.w
        superficie(s, a, P.CASCO_OSC, Rect(0f, 0f, w, s.techo), -0.5f, 3f, 9)
        drawLine(a.sombra(0.5f), Offset(0f, s.techo * 0.45f), Offset(w, s.techo * 0.45f), 0.8f * U)
        drawRect(a.sombra(0.55f), Offset(0f, s.techo - 1f * U), Size(w, 1f * U))
        val d = Rect(0f, s.techo, w, s.durmiente)
        superficie(s, a, P.ROBLE, d, 0.15f, 2f, 15)
        vetas(d, P.VETA.copy(alpha = if (a.oscuro) 0.14f else 0.2f), 7050, densidad = 0.7f, grosor = 0.5f)
        // El chaflán de abajo, en sombra, y el filo de luz de arriba.
        drawRect(s.pincel(a, P.ROBLE_OSC, d, -0.4f, 9), Offset(0f, s.durmiente - 2.2f * U), Size(w, 2.2f * U))
        drawRect(s.filo(a, s.techo, if (a.oscuro) 0.4f else 0.5f), Offset(0f, s.techo), Size(w, 0.9f * U))
        // La sombra que deja en el forro: de día, abajo; de noche el farol está más abajo y apenas queda la junta.
        val alto = (if (a.oscuro) 4f else 9f) * U
        drawRect(Brush.verticalGradient(listOf(a.sombra(if (a.oscuro) 0.35f else 0.32f), Color.Transparent), s.durmiente, s.durmiente + alto),
            Offset(0f, s.durmiente), Size(w, alto))
        var x = s.cx - 260f * U
        while (x < s.cx + 270f * U) {
            clavo(s, a, Offset(x, (s.techo + s.durmiente) / 2f), 1.9f, 9f)
            x += 52f * U
        }
    }

    /**
     * La cuaderna de roble de la derecha: su cara, su costado (que de noche mira al farol y se enciende), el codo que la ata al
     * durmiente con sus pernos, y la sombra que deja en el forro, a su derecha.
     */
    private fun DrawScope.cuaderna(s: SitioLibretaPirata, a: AireLibretaPirata) {
        val U = s.U
        val x0 = s.cuadernaIzq; val x1 = s.cuadernaDer
        if (x0 - 40f * U > s.w) return
        val ancho = (if (a.oscuro) 16f else 9f) * U
        drawRect(Brush.horizontalGradient(listOf(a.sombra(if (a.oscuro) 0.4f else 0.28f), Color.Transparent), x1, x1 + ancho), Offset(x1, s.durmiente), Size(ancho, s.plan - s.durmiente))
        val hondo = s.dir * (8f * U)
        val lado = poligonoLibretaPirata(Offset(x0, s.durmiente), Offset(x0 + hondo.x, s.durmiente + hondo.y), Offset(x0 + hondo.x, s.plan + hondo.y), Offset(x0, s.plan))
        val pm = Offset(x0 - 3f * U, s.plan * 0.5f)
        drawPath(lado, Brush.verticalGradient(listOf(s.en2(a, P.ROBLE, Offset(pm.x, 60f * U), 0.4f, 0.7f), s.en2(a, P.ROBLE, pm, 0.35f, 0.75f), s.en2(a, P.ROBLE, Offset(pm.x, s.plan), 0.3f, 0.5f)), s.durmiente, s.plan))
        val cara = Rect(x0, s.durmiente, x1, s.plan + 2f * U)
        superficie(s, a, P.ROBLE, cara, 0f, 4f, 5)
        vetas(cara, P.VETA.copy(alpha = if (a.oscuro) 0.16f else 0.22f), 7060, densidad = 0.9f, vertical = true, grosor = 0.5f)
        drawLine(a.brillo(if (a.oscuro) 0.55f else 0.4f, s.kFarol(pm), 0f), Offset(x0 + 0.5f * U, s.durmiente), Offset(x0 + 0.5f * U, s.plan), 0.9f * U)
        drawLine(a.sombra(0.4f), Offset(x1 - 0.5f * U, s.durmiente), Offset(x1 - 0.5f * U, s.plan), 1f * U)
        // El codo: una escuadra de roble con su curva, atornillada al durmiente y a la cuaderna.
        val codo = Path().apply {
            moveTo(x0 + hondo.x, s.durmiente); lineTo(x0 - 34f * U, s.durmiente); lineTo(x0 - 31f * U, s.durmiente + 4f * U)
            quadraticTo(x0 - 9f * U, s.durmiente + 9f * U, x0 + hondo.x - 3f * U, s.codo); lineTo(x0 + hondo.x, s.codo + 3f * U); close()
        }
        val pc = Offset(x0 - 14f * U, s.durmiente + 8f * U)
        translate(4f * U, 3f * U) { drawPath(codo, a.sombra(if (a.oscuro) 0.3f else 0.22f)) }
        drawPath(codo, Brush.linearGradient(listOf(s.en2(a, P.ROBLE_LUZ, pc, 0.3f, 0.5f), s.en2(a, P.ROBLE, Offset(x0, s.codo), 0f, 0.6f)), Offset(x0 - 34f * U, s.durmiente), Offset(x0, s.codo)))
        drawPath(codo, a.sombra(0.35f), style = Stroke(0.7f * U))
        clavo(s, a, Offset(x0 - 20f * U, s.durmiente + 4f * U), 1.6f, 6f)
        clavo(s, a, Offset(x0 - 5f * U, s.durmiente + 22f * U), 1.6f, 6f)
        clavo(s, a, Offset((x0 + x1) / 2f, 92f * U), 1.8f, 10f)
        clavo(s, a, Offset((x0 + x1) / 2f, 168f * U), 1.8f, 10f)
    }

    /**
     * El plan: tablas de roble embreado que corren a lo largo del forro y se abren hacia quien mira, con sus juntas y sus topes, la
     * sal que dejó la sentina y lo hondo de la junta con el forro.
     */
    private fun DrawScope.plan(s: SitioLibretaPirata, a: AireLibretaPirata) {
        val U = s.U; val w = s.w
        val r = Rect(0f, s.plan, w, s.h)
        superficie(s, a, mezcla(P.ROBLE, P.CASCO_OSC, 0.45f), r, 0.25f, 2.5f, 17)
        vetas(r, P.VETA.copy(alpha = if (a.oscuro) 0.14f else 0.2f), 7070, densidad = 0.9f, grosor = 0.5f)
        val juntas = Path(); val luz = Path()
        var y = s.plan; var alto = 4.5f * U; var j = 0
        while (y < s.h) {
            juntas.moveTo(0f, y); juntas.lineTo(w, y)
            luz.moveTo(0f, y + 0.9f * U); luz.lineTo(w, y + 0.9f * U)
            // Los topes: la junta de dos tablas, hacia el forro.
            val y1 = y + alto
            for (m in 0 until 3) {
                val x = s.cx + (-240f + 480f * azar(7071 + j, m)) * U
                val dx = alto * (s.dir.x / s.dir.y)
                juntas.moveTo(x, y1); juntas.lineTo(x - dx, y)
            }
            y = y1; alto *= 1.32f; j++
        }
        drawPath(juntas, s.pincel(a, P.ALQUITRAN, r, -0.2f, 9), style = Stroke(1.1f * U))
        drawPath(luz, s.filo(a, s.plan + 10f * U, 0.25f), style = Stroke(0.6f * U))
        pinceladas(r, P.LONA, 7072, 18, U, if (a.oscuro) 0.02f else 0.07f)
        drawRect(Brush.verticalGradient(listOf(a.sombra(0.45f), Color.Transparent), s.plan, s.plan + 7f * U), Offset(0f, s.plan), Size(w, 7f * U))
    }

    /**
     * La escala de la escotilla, de perfil: baja en diagonal desde la escotilla (fuera del cuadro, arriba) hasta el plan, con sus
     * dos gualderas y sus peldaños. De día pasa por la cuadrícula del sol, que la enciende, y deja su sombra en ella.
     */
    private fun DrawScope.escala(s: SitioLibretaPirata, a: AireLibretaPirata) {
        val U = s.U
        val p0 = s.escalaPie; val p1 = s.escalaCabeza
        if (maxOf(p0.x, p1.x) + 20f * U < 0f) return
        val eje = p1 - p0
        val largo = eje.getDistance()
        val n = Offset(-eje.y / largo, eje.x / largo)
        val medio = 4.5f * U
        val atras = s.dir * (17f * U)
        fun gualdera(o: Offset) = poligonoLibretaPirata(p0 + o + n * medio, p1 + o + n * medio, p1 + o - n * medio, p0 + o - n * medio)
        val delante = gualdera(Offset.Zero)
        val detras = gualdera(atras)
        val luzReja = poligonoLibretaPirata(s.rejaA, s.rejaB, s.rejaB + s.rejaD - s.rejaA, s.rejaD)
        // La sombra en el forro: de día, fuerte donde cae el sol de la reja y apenas fuera; de noche, la luna la deja leve.
        val sd = Offset(13f * U, 7f * U)
        translate(sd.x, sd.y) { drawPath(delante, a.sombra(if (a.oscuro) 0.08f else 0.1f)) }
        if (!a.oscuro) clipPath(luzReja) {
            translate(sd.x, sd.y) {
                drawPath(delante, a.sombra(0.32f))
                drawPath(detras, a.sombra(0.24f))
            }
        }
        val c0 = s.en2(a, P.ROBLE, p0, 0f, -0.2f, 0.4f, 1f); val c1 = s.en2(a, P.ROBLE, p1, 0.4f, 0.3f, 0.4f, 1.2f)
        drawPath(detras, Brush.linearGradient(listOf(mezcla(c0, a.sombra(1f), 0.3f), mezcla(c1, a.sombra(1f), 0.25f)), p0, p1))
        // Los peldaños: tablas de canto que van de una gualdera a la otra; se ve su cara de arriba y su canto.
        var t = 0.07f
        while (t < 1f) {
            val q = p0 + eje * t
            val hondo = 9f * U
            val arriba = poligonoLibretaPirata(q + Offset(-hondo * 0.5f, 0f), q + Offset(hondo * 0.5f, 0f), q + Offset(hondo * 0.5f, 0f) + atras, q + Offset(-hondo * 0.5f, 0f) + atras)
            drawPath(arriba, s.en2(a, P.ROBLE_LUZ, q, 0.5f, 0.35f, 0.4f, 1.2f))
            val canto = poligonoLibretaPirata(q + Offset(-hondo * 0.5f, 0f), q + Offset(hondo * 0.5f, 0f), q + Offset(hondo * 0.5f, 3.4f * U), q + Offset(-hondo * 0.5f, 3.4f * U))
            drawPath(canto, s.en2(a, P.ROBLE, q, -0.1f, -0.2f, 0.4f, 0.8f))
            drawLine(a.sombra(0.4f), q + Offset(-hondo * 0.5f, 3.4f * U), q + Offset(hondo * 0.5f, 3.4f * U), 0.6f * U)
            t += 0.095f
        }
        drawPath(delante, Brush.linearGradient(listOf(c0, s.en2(a, P.ROBLE, (p0 + p1) / 2f, 0.25f, 0f, 0.4f, 1.1f), c1), p0, p1))
        clipPath(delante) {
            // Lo gastado de la gualdera (las manos que se agarran) y su filo de luz, arriba.
            drawLine(a.brillo(if (a.oscuro) 0.35f else 0.4f, 0f, s.kLuna(p1)), p0 + n * (medio - 0.8f * U), p1 + n * (medio - 0.8f * U), 1.2f * U)
            drawLine(a.sombra(0.35f), p0 - n * (medio - 0.6f * U), p1 - n * (medio - 0.6f * U), 1.2f * U)
            // Por donde cruza la luz de la escotilla, un resplandor blando a lo largo de la gualdera.
            val luz = if (a.oscuro) P.LUNA else P.SOL
            drawRect(Brush.linearGradient(0f to Color.Transparent, 0.62f to Color.Transparent, 0.76f to luz.copy(alpha = if (a.oscuro) 0.12f else 0.3f),
                0.9f to luz.copy(alpha = if (a.oscuro) 0.08f else 0.22f), 1f to Color.Transparent, start = p0, end = p1), Offset(0f, 0f), Size(s.w, s.h))
        }
        drawPath(delante, a.sombra(0.35f), style = Stroke(0.6f * U))
    }
}
