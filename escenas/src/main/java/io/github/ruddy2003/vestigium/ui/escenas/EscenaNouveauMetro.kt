package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.ACERA
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.N_ARRIBA
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.N_DER
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.N_FRENTE
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.izquierda
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.p
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.trazo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Foco
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.charcoDeLuz
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.haloDeBruma
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.reflejoMojado
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Semilla
import kotlin.math.hypot
import kotlin.math.sin

/**
 * La entrada del metro en la esquina, por fechas (arco `metro`): vacía, con su charco; las vallas de obra al fondo de la
 * calle; las obras en la esquina; **la barandilla verde** alrededor del hueco de la escalera; y **los dos candelabros** con
 * su letrero y sus dos faroles rojo anaranjado, «como dos frutos encendidos». Está en un refugio de piedra en medio de la
 * plaza, delante de la boca de la calle **[Diseño propio]**: la escalera baja hacia quien mira desde la cabeza (al fondo,
 * entre los candelabros), así que se ven los peldaños de arriba y la sombra de dentro, y la barandilla de delante, de
 * frente, con sus escudos.
 */
internal object MetroNouveau {
    private val C = ColorNouveau

    // El hueco de la escalera (x, z) y el refugio de piedra alrededor.
    private const val X0 = 0f
    private const val X1 = 1.6f
    private const val Z0 = 6.4f
    private const val Z1 = 9.0f
    private const val BARANDA = 0.92f
    private const val CANDELABRO = 4.0f
    private val N_DENTRO = V3(-1f, 0f, 0f)

    /** Los candelabros, en la cabeza de la escalera. */
    val CANDELABROS = listOf(Offset(X0, Z1), Offset(X1, Z1))

    fun DrawScope.metro(v: MiradaNouveau) {
        when (v.metro) {
            EscenaNouveau.Metro.NADA -> Unit
            EscenaNouveau.Metro.OBRAS_LEJOS -> obrasLejos(v)
            EscenaNouveau.Metro.OBRAS_ESQUINA -> { refugio(v); obrasEsquina(v) }
            EscenaNouveau.Metro.BARANDILLA -> { refugio(v); hueco(v); barandilla(v) }
            EscenaNouveau.Metro.FAROLES -> { refugio(v); hueco(v); candelabros(v, atras = true); barandilla(v); candelabros(v, atras = false) }
        }
    }

    /** El refugio de piedra, un palmo más alto que el adoquín, con su bordillo. */
    private fun DrawScope.refugio(v: MiradaNouveau) {
        val a = ACERA; val x0 = X0 - 0.6f; val x1 = X1 + 0.7f; val z0 = Z0 - 0.6f; val z1 = Z1 + 0.7f
        drawPath(trazo(V3(x0, a, z0), V3(x1, a, z0), V3(x1, a, z1), V3(x0, a, z1)), v.cara(C.LOSA, N_ARRIBA))
        drawPath(trazo(V3(x0, 0f, z0), V3(x1, 0f, z0), V3(x1, a, z0), V3(x0, a, z0)), v.cara(lerp(C.PIEDRA, C.ADOQUIN, 0.3f), N_FRENTE))
        drawLine(v.cara(lerp(C.PIEDRA, Color.White, 0.25f), N_ARRIBA).nv(0.85f), p(x0, a, z0), p(x1, a, z0), 1.2f)
    }

    /** Lejos, calle abajo, las vallas de obra recién puestas con su tierra amarilla. */
    private fun DrawScope.obrasLejos(v: MiradaNouveau) {
        val z0 = 40f; val z1 = 46f; val x0 = izquierda(z0) + 2.3f; val x1 = x0 + 3.2f; val lejos = CamaraNouveau.lejos(43f)
        drawPath(trazo(V3(x0 + 0.4f, 0f, z0 + 1f), V3(x1 - 0.4f, 0f, z0 + 1f), V3(x1 - 1f, 2.2f, z0 + 3f), V3(x0 + 1f, 2.0f, z0 + 3f)), v.cara(C.TIERRA, N_ARRIBA, lejos))
        drawPath(trazo(V3(x0, 0f, z0), V3(x1, 0f, z0), V3(x1, 1.4f, z0), V3(x0, 1.4f, z0)), v.cara(C.TABLA, N_FRENTE, lejos))
        drawPath(trazo(V3(x1, 0f, z0), V3(x1, 0f, z1), V3(x1, 1.4f, z1), V3(x1, 1.4f, z0)), v.cara(C.TABLA, N_DER, lejos))
    }

    /** Las obras en la esquina: la cerca de tablones alrededor de la zanja y, por encima, el montón de tierra amarilla. */
    private fun DrawScope.obrasEsquina(v: MiradaNouveau) {
        val x0 = X0 - 0.3f; val x1 = X1 + 0.4f; val z0 = Z0 - 0.3f; val z1 = Z1 + 0.3f; val a = ACERA; val h = 1.7f
        drawPath(trazo(V3(x0 + 0.3f, a, z0 + 1.2f), V3(x1 - 0.1f, a, z0 + 1f), V3(x1 - 0.6f, 2.5f, z0 + 2.2f), V3(x0 + 0.8f, 2.8f, z0 + 2.4f)), v.cara(C.TIERRA, V3(0.3f, 0.8f, -0.5f)))
        drawPath(trazo(V3(x0, a, z1), V3(x1, a, z1), V3(x1, h, z1), V3(x0, h, z1)), v.cara(C.TABLA, N_FRENTE, 0.05f))
        drawPath(trazo(V3(x1, a, z0), V3(x1, a, z1), V3(x1, h, z1), V3(x1, h, z0)), v.cara(C.TABLA, V3(1f, 0f, 0f)))
        val cara = v.cara(C.TABLA, N_FRENTE)
        drawPath(trazo(V3(x0, a, z0), V3(x1, a, z0), V3(x1, h, z0), V3(x0, h, z0)), cara)
        var x = x0 + 0.28f
        while (x < x1) { drawLine(lerp(cara, C.NOCHE, 0.3f).nv(0.6f), p(x, a, z0), p(x, h, z0), 0.8f); x += 0.28f }
        drawLine(v.cara(lerp(C.TABLA, Color.White, 0.2f), N_ARRIBA), p(x0, h, z0), p(x1, h, z0), 1.4f)
        linterna(v, V3(x1 - 0.12f, h - 0.12f, z0 - 0.06f), x0, x1, z0, h)
    }

    /**
     * El farol de obra colgado en la esquina de la cerca **[Diseño propio]**: de día, una linterna de hierro apagada; de
     * noche, la luz tibia que baña los tablones de cerca de ella (así la cerca no es un bloque oscuro en medio de la noche).
     */
    private fun DrawScope.linterna(v: MiradaNouveau, q: V3, x0: Float, x1: Float, z0: Float, h: Float) {
        val k = CamaraNouveau.k(q.z); val c = p(q); val luz = v.gas
        if (luz > 0.05f) {
            val cerca = trazo(V3(x0, ACERA, z0), V3(x1, ACERA, z0), V3(x1, h, z0), V3(x0, h, z0))
            clipPath(cerca) { drawCircle(Brush.radialGradient(listOf(C.GAS.nv(0.55f * luz), C.GAS.nv(0.18f * luz), C.GAS.nv(0f)), c, 1.6f * k), 1.6f * k, c) }
            haloDeBruma(c, (0.5f + 0.8f * v.niebla) * k, (0.5f + 0.8f * v.niebla) * k, C.GAS, 0.7f * luz)
        }
        drawLine(v.cara(C.HIERRO_OSC, N_FRENTE), Offset(c.x, c.y - 0.16f * k), Offset(c.x, c.y - 0.26f * k), 0.025f * k)
        drawRect(v.cara(C.HIERRO_OSC, N_FRENTE), Offset(c.x - 0.07f * k, c.y - 0.16f * k), Size(0.14f * k, 0.26f * k))
        val vidrio = lerp(v.cara(lerp(C.GAS, C.PIEDRA, 0.5f), N_FRENTE), lerp(C.GAS, Color.White, 0.3f), luz)
        drawRect(vidrio, Offset(c.x - 0.05f * k, c.y - 0.12f * k), Size(0.1f * k, 0.18f * k))
    }

    /** El hueco: la sombra de dentro, la pared del fondo y los peldaños de arriba, que suben hacia la cabeza. */
    private fun DrawScope.hueco(v: MiradaNouveau) {
        val a = ACERA
        val boca = trazo(V3(X0, a, Z0), V3(X1, a, Z0), V3(X1, a, Z1), V3(X0, a, Z1))
        val hondo = lerp(v.cara(C.PIEDRA, N_FRENTE), C.NOCHE, 0.82f)
        drawPath(boca, hondo)
        clipPath(boca) {
            // Los peldaños: huella clara, tabica en sombra, bajando hacia quien mira.
            val huella = lerp(v.cara(C.PIEDRA, N_ARRIBA), Color.White, 0.12f); val tabica = lerp(v.caraEnSombra(C.PIEDRA, N_FRENTE), C.NOCHE, 0.25f)
            for (i in 0 until 9) {
                val z = Z1 - 0.3f * i; val y = a - 0.17f * i
                drawPath(trazo(V3(X0, y, z - 0.3f), V3(X1, y, z - 0.3f), V3(X1, y, z), V3(X0, y, z)), lerp(huella, hondo, 0.08f * i))
                drawPath(trazo(V3(X0, y - 0.17f, z - 0.3f), V3(X1, y - 0.17f, z - 0.3f), V3(X1, y, z - 0.3f), V3(X0, y, z - 0.3f)), lerp(tabica, hondo, 0.16f * i))
            }
            // La pared de la derecha, por dentro, y su sombra hacia el fondo.
            drawPath(trazo(V3(X1, a, Z0), V3(X1, a, Z1), V3(X1, -2.6f, Z1), V3(X1, -2.6f, Z0)), lerp(v.cara(C.PIEDRA, N_DENTRO), C.NOCHE, 0.5f))
        }
        drawPath(boca, style = Stroke(0.8f), color = lerp(v.cara(C.LOSA, N_ARRIBA), Color.White, 0.2f).nv(0.6f))
    }

    /** El trazo del pasamanos de [desde] a [hasta] (x, z), ondulado como un tallo. */
    private fun pasamanos(desde: Offset, hasta: Offset, alto: Float, onda: Float): Path = Path().apply {
        for (i in 0..16) {
            val t = i / 16f
            val q = p(desde.x + (hasta.x - desde.x) * t, ACERA + alto + onda * sin(t * 3.14159f * 2f), desde.y + (hasta.y - desde.y) * t)
            if (i == 0) moveTo(q.x, q.y) else lineTo(q.x, q.y)
        }
    }

    /**
     * La barandilla de fundición verde, «que se curva como un tallo»: el pasamanos ondulado, los barrotes y, en la de
     * delante, los escudos; por los dos lados y por delante. Pocas curvas, firmes, con grosor, luz y sombra.
     */
    private fun DrawScope.barandilla(v: MiradaNouveau) {
        val k = CamaraNouveau.k(Z0)
        val hierro = v.cara(C.HIERRO, N_FRENTE); val oscuro = v.cara(C.HIERRO_OSC, N_FRENTE)
        val brillo = v.cara(lerp(C.HIERRO, C.SALVIA, 0.6f), N_ARRIBA)
        val gordo = Stroke(0.075f * k, cap = StrokeCap.Round, join = StrokeJoin.Round)
        // De atrás adelante: los lados y, al final, la de delante.
        val lados = listOf(Offset(X0, Z1) to Offset(X0, Z0), Offset(X1, Z1) to Offset(X1, Z0), Offset(X0, Z0) to Offset(X1, Z0))
        for ((a, b) in lados) {
            val n = (hypot(b.x - a.x, b.y - a.y) / 0.3f).toInt()
            for (i in 0..n) {
                val t = i / n.toFloat(); val x = a.x + (b.x - a.x) * t; val z = a.y + (b.y - a.y) * t
                drawLine(oscuro.nv(0.85f), p(x, ACERA, z), p(x, ACERA + BARANDA - 0.05f, z), (0.022f * CamaraNouveau.k(z)).coerceAtLeast(0.5f))
            }
            drawLine(oscuro, p(a.x, ACERA + 0.12f, a.y), p(b.x, ACERA + 0.12f, b.y), 0.05f * CamaraNouveau.k(minOf(a.y, b.y)))
            drawPath(pasamanos(a, b, BARANDA, 0.06f), hierro, style = gordo)
            drawPath(pasamanos(a, b, BARANDA + 0.03f, 0.06f), brillo.nv(0.7f), style = Stroke(0.025f * k, cap = StrokeCap.Round))
        }
        // Los escudos de la barandilla de delante: aros de fundición, que dejan ver el hueco.
        for (cx in listOf(X0 + 0.45f, X1 - 0.45f)) {
            val q = p(cx, ACERA + 0.55f, Z0)
            drawOval(oscuro, Offset(q.x - 0.15f * k, q.y - 0.22f * k), Size(0.3f * k, 0.44f * k), style = Stroke(0.05f * k))
            drawOval(hierro, Offset(q.x - 0.15f * k, q.y - 0.22f * k), Size(0.3f * k, 0.44f * k), style = Stroke(0.02f * k))
        }
        // Los postes de las esquinas, con su remate de capullo.
        for (q0 in listOf(Offset(X0, Z0), Offset(X1, Z0))) {
            val b = p(q0.x, ACERA, q0.y); val t = p(q0.x, ACERA + BARANDA + 0.18f, q0.y)
            drawLine(oscuro, b, t, 0.08f * k, StrokeCap.Round)
            drawCircle(hierro, 0.07f * k, t)
        }
    }

    /**
     * Los dos candelabros en la cabeza de la escalera: tallos de fundición altos y finos que se curvan hacia dentro, el
     * letrero entre ellos (una mancha crema con un renglón que no se lee) y, en lo alto de cada uno, su farol de vidrio rojo
     * anaranjado. [atras]: lo que va detrás de la barandilla (los tallos y el letrero); si no, los faroles.
     */
    private fun DrawScope.candelabros(v: MiradaNouveau, atras: Boolean) {
        val k = CamaraNouveau.k(Z1)
        val luzFarol = farol(v)
        val hierro = v.cara(C.HIERRO, N_FRENTE, 0f, 0.5f * luzFarol); val oscuro = v.cara(C.HIERRO_OSC, N_FRENTE, 0f, 0.5f * luzFarol)
        for ((i, c) in CANDELABROS.withIndex()) {
            val dentro = if (i == 0) 1f else -1f
            val pie = p(c.x, ACERA, c.y); val alto = p(c.x, ACERA + CANDELABRO - 0.55f, c.y)
            val punta = p(c.x + dentro * 0.34f, ACERA + CANDELABRO, c.y)
            if (atras) {
                drawOval(oscuro, Offset(pie.x - 0.12f * k, pie.y - 0.55f * k), Size(0.24f * k, 0.6f * k))
                val tallo = Path().apply { moveTo(pie.x, pie.y); cubicTo(pie.x, pie.y - 1.6f * k, alto.x - dentro * 0.1f * k, alto.y + 0.45f * k, alto.x, alto.y); cubicTo(alto.x + dentro * 0.05f * k, alto.y - 0.32f * k, punta.x - dentro * 0.16f * k, punta.y, punta.x, punta.y) }
                drawPath(tallo, oscuro, style = Stroke(0.12f * k, cap = StrokeCap.Round))
                drawPath(tallo, hierro.nv(0.8f), style = Stroke(0.045f * k, cap = StrokeCap.Round))
            } else {
                // El farol: un fruto de vidrio colgado de la punta del tallo.
                val q = Offset(punta.x, punta.y + 0.26f * k)
                val vidrio = lerp(v.cara(lerp(C.FAROL_METRO, C.ROJO, 0.45f), N_FRENTE), lerp(C.FAROL_METRO, C.ROJO, 0.3f), luzFarol)
                drawOval(oscuro, Offset(q.x - 0.16f * k, q.y - 0.22f * k), Size(0.32f * k, 0.45f * k))
                drawOval(vidrio, Offset(q.x - 0.12f * k, q.y - 0.18f * k), Size(0.24f * k, 0.37f * k))
                if (luzFarol > 0.05f) drawOval(lerp(C.FAROL_METRO, Color.White, 0.35f).nv(luzFarol), Offset(q.x - 0.05f * k, q.y - 0.08f * k), Size(0.1f * k, 0.16f * k))
            }
        }
        if (atras) {
            // El letrero entre los dos tallos, con su marco de fundición.
            val y0 = ACERA + 2.85f; val y1 = ACERA + 3.25f
            drawPath(trazo(V3(X0 + 0.1f, y0 - 0.05f, Z1), V3(X1 - 0.1f, y0 - 0.05f, Z1), V3(X1 - 0.1f, y1 + 0.05f, Z1), V3(X0 + 0.1f, y1 + 0.05f, Z1)), oscuro)
            val crema = v.cara(lerp(C.ORO_CLARO, C.PAPEL, 0.4f), N_FRENTE, 0f, 0.7f * luzFarol)
            drawPath(trazo(V3(X0 + 0.18f, y0, Z1), V3(X1 - 0.18f, y0, Z1), V3(X1 - 0.18f, y1, Z1), V3(X0 + 0.18f, y1, Z1)), crema)
            drawLine(hierro.nv(0.8f), p(X0 + 0.38f, (y0 + y1) / 2f, Z1), p(X1 - 0.38f, (y0 + y1) / 2f, Z1), 0.09f * k)
        }
    }

    /** Cuánto lucen los faroles del metro, de 0 a 1 ([HorasNouveau.farolesDelMetro]). */
    private fun farol(v: MiradaNouveau): Float = v.farolMetro

    /** Las sombras de la entrada en el suelo: la cerca de obra, o los tallos y la barandilla. Dentro de la capa de la calle. */
    fun DrawScope.sombraDelMetro(v: MiradaNouveau, c: Color) {
        when (v.metro) {
            EscenaNouveau.Metro.NADA, EscenaNouveau.Metro.OBRAS_LEJOS -> Unit
            EscenaNouveau.Metro.OBRAS_ESQUINA -> with(CalleNouveau) {
                val x0 = X0 - 0.3f; val x1 = X1 + 0.4f; val z0 = Z0 - 0.3f; val z1 = Z1 + 0.3f
                muro(v, listOf(Offset(x0, z0), Offset(x1, z0), Offset(x1, z1), Offset(x0, z1), Offset(x0, z0)), 1.7f, 8f, c)
            }
            EscenaNouveau.Metro.BARANDILLA, EscenaNouveau.Metro.FAROLES -> with(CalleNouveau) {
                val s = v.sol
                for ((a, b) in listOf(Offset(X0, Z0) to Offset(X1, Z0), Offset(X0, Z0) to Offset(X0, Z1), Offset(X1, Z0) to Offset(X1, Z1))) {
                    val pa = p(s.cae(V3(a.x, ACERA + BARANDA, a.y), ACERA, 5f)); val pb = p(s.cae(V3(b.x, ACERA + BARANDA, b.y), ACERA, 5f))
                    drawLine(c.nv(0.75f), pa, pb, 1.2f, StrokeCap.Round)
                }
                if (v.metro == EscenaNouveau.Metro.FAROLES) for (q in CANDELABROS) palo(v, q.x, q.y, CANDELABRO, 0.12f, c)
            }
        }
    }

    /**
     * Los faroles del metro encendidos (desde el 18 mar 2030): su halo, el letrero a su luz, el charco de luz en el refugio y
     * en el adoquín y, con el suelo mojado, **su reflejo largo**.
     */
    fun DrawScope.lucesDelMetro(v: MiradaNouveau) {
        val f = farol(v); if (f <= 0.02f) return
        val az = Azar(Semilla.de("nouveau", "reflejo metro"))
        val k = CamaraNouveau.k(Z1)
        // El día del dibujo bajo la lluvia: la flor de cada farol, más grande en el agua del aire, y su reflejo, entero.
        val lluvia = if (v.hay(EscenaNouveau.Senal.FAROLES_BAJO_LA_LLUVIA)) 1f else 0f
        for ((i, c) in CANDELABROS.withIndex()) {
            val dentro = if (i == 0) 1f else -1f
            val q = p(c.x + dentro * 0.34f, ACERA + CANDELABRO - 0.26f, c.y)
            val flor = (0.6f + 0.9f * v.niebla + 0.5f * lluvia) * k
            haloDeBruma(q, flor, flor, C.FAROL_METRO, f * (0.85f + 0.2f * v.niebla + 0.15f * lluvia))
            charcoDeLuz(Foco(q, C.FAROL_METRO, f, 2.8f * k), p(c.x + dentro * 0.34f, ACERA, c.y + 0.3f), 1.8f * k, 0.6f * k, v.l.tono(C.LOSA), 0.7f)
            if (v.mojado > 0.1f) reflejoMojado(p(c.x + dentro * 0.34f, 0f, Z0 - 1.2f), 70f + 40f * lluvia, (0.4f + 0.2f * lluvia) * k, C.FAROL_METRO, (0.75f + 0.25f * lluvia) * v.mojado * f, az)
        }
        if (lluvia > 0f) mancha(p((X0 + X1) / 2f, 0f, Z0 - 1.6f), 2.6f * k, 0.5f * k, C.FAROL_METRO, 0.3f * f * v.mojado)
        charcoDeLuz(Foco(p(0.8f, 2.4f, Z1), C.FAROL_METRO, f, 3f * k), p(0.8f, ACERA, Z0 - 0.4f), 2.4f * k, 0.8f * k, v.l.tono(C.ADOQUIN), 0.4f)
    }
}
