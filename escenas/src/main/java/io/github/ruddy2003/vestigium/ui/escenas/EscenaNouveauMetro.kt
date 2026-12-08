package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.N_ENFRENTE
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.N_FRENTE
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.p
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.trazo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Foco
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.charcoDeLuz
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.haloDeBruma
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.reflejoMojado
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.sombra
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Semilla
import kotlin.math.sin

/**
 * La entrada del metro en la esquina, por fechas (arco `metro`): vacía, con su charco; las vallas de obra al fondo de la
 * calle; las obras en la esquina; **la barandilla verde** alrededor del hueco de la escalera; y **los dos candelabros** con
 * su letrero y sus dos faroles rojo anaranjado, «como dos frutos encendidos». Está en un refugio de piedra en medio del
 * cruce **[Diseño propio]**: la escalera baja hacia quien mira, desde la cabeza (al fondo, entre los candelabros), así que
 * se ven los primeros peldaños y la sombra de dentro, y la barandilla de delante, de frente, con su escudo.
 */
internal object MetroNouveau {
    private val C = ColorNouveau

    // El hueco de la escalera (x, z) y el refugio de piedra alrededor.
    private const val X0 = 2.8f
    private const val X1 = 4.5f
    private const val Z0 = 8.6f
    private const val Z1 = 12.8f
    private const val BARANDA = 1.0f
    private const val CANDELABRO = 3.55f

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

    /** El refugio de piedra en medio del cruce, un palmo más alto que el adoquín, con su bordillo. */
    private fun DrawScope.refugio(v: MiradaNouveau) {
        val a = ACERA; val x0 = X0 - 0.7f; val x1 = X1 + 0.7f; val z0 = Z0 - 0.7f; val z1 = Z1 + 0.6f
        drawPath(trazo(V3(x0, 0f, z0), V3(x1, 0f, z0), V3(x1, a, z0), V3(x0, a, z0)), v.cara(C.PIEDRA, N_FRENTE))
        drawPath(trazo(V3(x0, a, z0), V3(x1, a, z0), V3(x1, a, z1), V3(x0, a, z1)), v.cara(C.LOSA, N_ARRIBA))
        drawPath(trazo(V3(x0, 0f, z0), V3(x0, 0f, z1), V3(x0, a, z1), V3(x0, a, z0)), v.cara(C.PIEDRA, N_ENFRENTE))
    }

    /** Lejos, calle abajo, las vallas de obra recién puestas con su tierra amarilla. */
    private fun DrawScope.obrasLejos(v: MiradaNouveau) {
        val z0 = 42f; val z1 = 49f; val x0 = 2.2f; val x1 = 5.6f; val lejos = CamaraNouveau.lejos(4f, 45f)
        drawPath(trazo(V3(x0 + 0.4f, 0f, z0 + 1f), V3(x1 - 0.4f, 0f, z0 + 1f), V3(x1 - 1f, 2.2f, z0 + 3f), V3(x0 + 1f, 2.0f, z0 + 3f)), v.cara(C.TIERRA, N_ARRIBA, lejos))
        drawPath(trazo(V3(x0, 0f, z0), V3(x1, 0f, z0), V3(x1, 1.4f, z0), V3(x0, 1.4f, z0)), v.cara(C.TABLA, N_FRENTE, lejos))
        drawPath(trazo(V3(x1, 0f, z0), V3(x1, 0f, z1), V3(x1, 1.4f, z1), V3(x1, 1.4f, z0)), v.cara(C.TABLA, CamaraNouveau.N_ENFRENTE, lejos))
    }

    /** Las obras en la esquina: la cerca de tablones alrededor de la zanja y, por encima, el montón de tierra amarilla. */
    private fun DrawScope.obrasEsquina(v: MiradaNouveau) {
        val x0 = X0 - 0.5f; val x1 = X1 + 0.5f; val z0 = Z0 - 0.4f; val z1 = Z1 + 0.3f; val a = ACERA; val h = 1.6f
        drawPath(trazo(V3(x0 + 0.5f, a, z0 + 1.5f), V3(x1 - 0.2f, a, z0 + 1.2f), V3(x1 - 0.8f, 2.4f, z0 + 2.8f), V3(x0 + 1.2f, 2.7f, z0 + 3f)), v.cara(C.TIERRA, V3(0.3f, 0.8f, -0.5f)))
        drawPath(trazo(V3(x0, a, z1), V3(x1, a, z1), V3(x1, h, z1), V3(x0, h, z1)), v.cara(C.TABLA, N_FRENTE, 0.1f))
        drawPath(trazo(V3(x0, a, z0), V3(x0, a, z1), V3(x0, h, z1), V3(x0, h, z0)), v.cara(C.TABLA, N_ENFRENTE))
        val cara = v.cara(C.TABLA, N_FRENTE)
        drawPath(trazo(V3(x0, a, z0), V3(x1, a, z0), V3(x1, h, z0), V3(x0, h, z0)), cara)
        var x = x0 + 0.3f
        while (x < x1) { drawLine(lerp(cara, C.NOCHE, 0.3f).nv(0.6f), p(x, a, z0), p(x, h, z0), 0.6f); x += 0.3f }
    }

    /** El hueco: la sombra de dentro, la pared del fondo y los primeros peldaños, que suben hacia la cabeza. */
    private fun DrawScope.hueco(v: MiradaNouveau) {
        val a = ACERA
        val boca = trazo(V3(X0, a, Z0), V3(X1, a, Z0), V3(X1, a, Z1), V3(X0, a, Z1))
        val hondo = lerp(v.cara(C.PIEDRA, N_FRENTE), C.NOCHE, 0.72f)
        drawPath(boca, hondo)
        clipPath(boca) {
            // Los peldaños de arriba: huella clara, tabica en sombra, bajando hacia quien mira.
            val huella = v.cara(C.PIEDRA, N_ARRIBA); val tabica = v.cara(C.PIEDRA, N_FRENTE, 0f, 0f, enSombra = true)
            for (i in 0 until 6) {
                val z = Z1 - 0.3f * i; val y = a - 0.17f * i
                drawPath(trazo(V3(X0, y, z - 0.3f), V3(X1, y, z - 0.3f), V3(X1, y, z), V3(X0, y, z)), lerp(huella, hondo, 0.16f * i))
                drawPath(trazo(V3(X0, y - 0.17f, z - 0.3f), V3(X1, y - 0.17f, z - 0.3f), V3(X1, y, z - 0.3f), V3(X0, y, z - 0.3f)), lerp(tabica, hondo, 0.2f * i))
            }
            // La pared de la derecha, por dentro.
            drawPath(trazo(V3(X1, a, Z0), V3(X1, a, Z1), V3(X1, -2.4f, Z1), V3(X1, -2.4f, Z0)), lerp(v.cara(C.PIEDRA, N_ENFRENTE), C.NOCHE, 0.55f))
        }
    }

    /** El trazo del pasamanos de [desde] a [hasta] (x, z), ondulado como un tallo. */
    private fun pasamanos(desde: Offset, hasta: Offset, alto: Float, onda: Float): Path = Path().apply {
        for (i in 0..14) {
            val t = i / 14f
            val q = p(desde.x + (hasta.x - desde.x) * t, ACERA + alto + onda * sin(t * 3.14159f * 2f), desde.y + (hasta.y - desde.y) * t)
            if (i == 0) moveTo(q.x, q.y) else lineTo(q.x, q.y)
        }
    }

    /**
     * La barandilla de fundición verde, «que se curva como un tallo»: el pasamanos ondulado, los barrotes y, en la de
     * delante, el escudo; por los dos lados y por delante. Pocas curvas, firmes, con grosor, luz y sombra.
     */
    private fun DrawScope.barandilla(v: MiradaNouveau) {
        val k = CamaraNouveau.k(3.6f, Z0)
        val hierro = v.cara(C.HIERRO, N_FRENTE); val oscuro = v.cara(C.HIERRO_OSC, N_FRENTE)
        val brillo = v.cara(lerp(C.HIERRO, C.SALVIA, 0.6f), N_ARRIBA)
        val gordo = Stroke(0.075f * k, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val lados = listOf(Offset(X0, Z1) to Offset(X0, Z0), Offset(X0, Z0) to Offset(X1, Z0), Offset(X1, Z0) to Offset(X1, Z1))
        for ((a, b) in lados) {
            val n = (kotlin.math.hypot(b.x - a.x, b.y - a.y) / 0.22f).toInt()
            for (i in 0..n) {
                val t = i / n.toFloat(); val x = a.x + (b.x - a.x) * t; val z = a.y + (b.y - a.y) * t
                drawLine(oscuro.nv(0.8f), p(x, ACERA, z), p(x, ACERA + BARANDA - 0.05f, z), (0.025f * CamaraNouveau.k(x, z)).coerceAtLeast(0.5f))
            }
            drawLine(oscuro, p(a.x, ACERA + 0.12f, a.y), p(b.x, ACERA + 0.12f, b.y), 0.05f * k)
            drawPath(pasamanos(a, b, BARANDA, 0.06f), hierro, style = gordo)
            drawPath(pasamanos(a, b, BARANDA + 0.03f, 0.06f), brillo.nv(0.7f), style = Stroke(0.025f * k, cap = StrokeCap.Round))
        }
        // El escudo de la barandilla de delante: un óvalo de fundición con su marco.
        for (cx in listOf(X0 + 0.55f, X1 - 0.55f)) {
            val q = p(cx, ACERA + 0.55f, Z0)
            drawOval(oscuro, Offset(q.x - 0.17f * k, q.y - 0.24f * k), Size(0.34f * k, 0.48f * k))
            drawOval(hierro, Offset(q.x - 0.12f * k, q.y - 0.18f * k), Size(0.24f * k, 0.36f * k))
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
     * letrero entre ellos (una mancha crema con renglones que no se leen) y, en lo alto de cada uno, su farol de vidrio rojo
     * anaranjado. [atras]: lo que va detrás de la barandilla (los tallos y el letrero); si no, los faroles.
     */
    private fun DrawScope.candelabros(v: MiradaNouveau, atras: Boolean) {
        val k = CamaraNouveau.k(3.6f, Z1)
        val hierro = v.cara(C.HIERRO, N_FRENTE, 0f, 0.5f * farol(v)); val oscuro = v.cara(C.HIERRO_OSC, N_FRENTE, 0f, 0.5f * farol(v))
        val luzFarol = farol(v)
        for ((i, c) in CANDELABROS.withIndex()) {
            val dentro = if (i == 0) 1f else -1f
            val pie = p(c.x, ACERA, c.y); val alto = p(c.x, ACERA + CANDELABRO - 0.5f, c.y)
            val punta = p(c.x + dentro * 0.32f, ACERA + CANDELABRO, c.y)
            if (atras) {
                drawOval(oscuro, Offset(pie.x - 0.12f * k, pie.y - 0.5f * k), Size(0.24f * k, 0.55f * k))
                val tallo = Path().apply { moveTo(pie.x, pie.y); cubicTo(pie.x, pie.y - 1.4f * k, alto.x - dentro * 0.1f * k, alto.y + 0.4f * k, alto.x, alto.y); cubicTo(alto.x + dentro * 0.05f * k, alto.y - 0.3f * k, punta.x - dentro * 0.15f * k, punta.y, punta.x, punta.y) }
                drawPath(tallo, oscuro, style = Stroke(0.11f * k, cap = StrokeCap.Round))
                drawPath(tallo, hierro.nv(0.8f), style = Stroke(0.04f * k, cap = StrokeCap.Round))
            } else {
                // El farol: un fruto de vidrio colgado de la punta del tallo.
                val q = Offset(punta.x, punta.y + 0.24f * k)
                val vidrio = lerp(v.cara(lerp(C.FAROL_METRO, C.ROJO, 0.45f), N_FRENTE), lerp(C.FAROL_METRO, C.ROJO, 0.3f), luzFarol)
                drawOval(oscuro, Offset(q.x - 0.15f * k, q.y - 0.2f * k), Size(0.3f * k, 0.42f * k))
                drawOval(vidrio, Offset(q.x - 0.12f * k, q.y - 0.17f * k), Size(0.24f * k, 0.36f * k))
                if (luzFarol > 0.05f) drawOval(lerp(C.FAROL_METRO, Color.White, 0.35f).nv(luzFarol), Offset(q.x - 0.05f * k, q.y - 0.08f * k), Size(0.1f * k, 0.16f * k))
            }
        }
        if (atras) {
            // El letrero entre los dos tallos, con su marco de fundición.
            val y0 = ACERA + 2.55f; val y1 = ACERA + 2.95f
            val marco = trazo(V3(X0 + 0.12f, y0 - 0.05f, Z1), V3(X1 - 0.12f, y0 - 0.05f, Z1), V3(X1 - 0.12f, y1 + 0.05f, Z1), V3(X0 + 0.12f, y1 + 0.05f, Z1))
            drawPath(marco, oscuro)
            val crema = v.cara(lerp(C.ORO_CLARO, C.PAPEL, 0.4f), N_FRENTE, 0f, 0.7f * luzFarol)
            drawPath(trazo(V3(X0 + 0.2f, y0, Z1), V3(X1 - 0.2f, y0, Z1), V3(X1 - 0.2f, y1, Z1), V3(X0 + 0.2f, y1, Z1)), crema)
            drawLine(hierro.nv(0.8f), p(X0 + 0.4f, (y0 + y1) / 2f, Z1), p(X1 - 0.4f, (y0 + y1) / 2f, Z1), 0.09f * k)
        }
    }

    /** Cuánto lucen los faroles del metro, de 0 a 1: con los de gas. */
    private fun farol(v: MiradaNouveau): Float = if (v.metro == EscenaNouveau.Metro.FAROLES) v.gas else 0f

    /** Las sombras de la entrada en el suelo: los tallos y la barandilla. Dentro de la capa de sombras de la calle. */
    fun DrawScope.sombraDelMetro(v: MiradaNouveau, c: Color) {
        when (v.metro) {
            EscenaNouveau.Metro.NADA, EscenaNouveau.Metro.OBRAS_LEJOS -> Unit
            EscenaNouveau.Metro.OBRAS_ESQUINA -> {
                val s = v.sol; val q = CamaraNouveau.ojo(X0 - 0.5f, 1.6f, Z0 - 0.4f); val r = CamaraNouveau.ojo(X1 + 0.5f, 1.6f, Z0 - 0.4f)
                sombra(androidx.compose.ui.graphics.Path().apply {
                    val a = p(X0 - 0.5f, ACERA, Z0 - 0.4f); val b = p(X1 + 0.5f, ACERA, Z0 - 0.4f); val cc = CamaraNouveau.pOjo(s.cae(r, ACERA, 6f)); val d = CamaraNouveau.pOjo(s.cae(q, ACERA, 6f))
                    moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(cc.x, cc.y); lineTo(d.x, d.y); close()
                }, c.nv(0.8f))
            }
            EscenaNouveau.Metro.BARANDILLA, EscenaNouveau.Metro.FAROLES -> {
                with(CalleNouveau) {
                    val s = v.sol
                    for ((a, b) in listOf(Offset(X0, Z0) to Offset(X1, Z0), Offset(X0, Z0) to Offset(X0, Z1), Offset(X1, Z0) to Offset(X1, Z1))) {
                        val pa = CamaraNouveau.pOjo(s.cae(CamaraNouveau.ojo(a.x, ACERA + BARANDA, a.y), ACERA, 5f)); val pb = CamaraNouveau.pOjo(s.cae(CamaraNouveau.ojo(b.x, ACERA + BARANDA, b.y), ACERA, 5f))
                        drawLine(c.nv(0.75f), pa, pb, 0.9f, StrokeCap.Round)
                    }
                    if (v.metro == EscenaNouveau.Metro.FAROLES) for (q in CANDELABROS) palo(v, q.x, q.y, CANDELABRO, 0.12f, c)
                }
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
        for ((i, c) in CANDELABROS.withIndex()) {
            val dentro = if (i == 0) 1f else -1f; val k = CamaraNouveau.k(c.x, c.y)
            val q = p(c.x + dentro * 0.32f, ACERA + CANDELABRO - 0.24f, c.y)
            haloDeBruma(q, (0.7f + 2.4f * v.niebla) * k, (0.7f + 2.4f * v.niebla) * k, C.FAROL_METRO, f * (0.9f + 0.6f * v.niebla))
            charcoDeLuz(Foco(q, C.FAROL_METRO, f, 2.6f * k), p(c.x + dentro * 0.32f, ACERA, c.y - 0.4f), 1.8f * k, 0.6f * k, v.l.tono(C.LOSA), 0.7f)
            if (v.mojado > 0.1f) reflejoMojado(p(c.x + dentro * 0.32f, 0f, c.y - 1.3f), 80f, 0.4f * k, C.FAROL_METRO, 0.75f * v.mojado * f, az)
        }
        val k = CamaraNouveau.k(3.6f, Z0)
        charcoDeLuz(Foco(p(3.6f, 2f, Z1), C.FAROL_METRO, f, 3f * k), p(3.6f, ACERA, Z0 + 1f), 2.6f * k, 0.9f * k, v.l.tono(C.ADOQUIN), 0.4f)
    }
}
