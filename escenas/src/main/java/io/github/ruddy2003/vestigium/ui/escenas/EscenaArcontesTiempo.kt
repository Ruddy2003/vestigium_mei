package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.LuzArcontes.columna
import io.github.ruddy2003.vestigium.ui.escenas.SitioArcontes.HORIZONTE
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.a
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.cerrado
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ALTO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.resplandor
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.tiempoQuieto
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.tiempoVivo
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.Estacion

/**
 * El tiempo de la orilla: la niebla baja del invierno sobre el lago al alba, que se levanta por capas con los rayos
 * dentro; la tormenta que levanta el lago en olas blancas; los anillos de la lluvia en el agua de la orilla; el polvo del
 * sharav, que borra el horizonte; y el humo del incendio del 26 ago 2028, una columna negra al norte que se tuerce y tapa
 * el sol que sale. Lo del motor (la lluvia que cae, la niebla, los relámpagos) va por debajo y por encima.
 */
internal object TiempoArcontes {
    fun DrawScope.tiempo(v: VistaArcontes) {
        nieblaBaja(v)
        if (EscenaArcontes.humo(v.m)) humo(v)
        tiempoQuieto(v.l, v.clima, HORIZONTE, v.semilla)
        if (v.clima == Clima.TORMENTA) olas(v)
        if (v.clima == Clima.LLUVIA || v.clima == Clima.TORMENTA) anillos(v)
        if (v.clima == Clima.POLVO) polvo(v)
    }

    /** Cuánta niebla baja hay sobre el lago (de 0 a 1): en invierno, al alba, y se va levantando hasta las nueve y media. */
    fun nieblaBaja(m: Momento): Float {
        val e = m.ficha.estacion; val h = m.hora.toFloat()
        if (e != Estacion.INVIERNO && !(e == Estacion.OTONO && m.ficha.dia.substring(5, 7) == "11")) return 0f
        if (m.ficha.clima == Clima.TORMENTA || m.ficha.clima == Clima.LLUVIA || m.ficha.clima == Clima.POLVO) return 0f
        return ((9.6f - h) / 3f).coerceIn(0f, 1f) * ((h - 4f) / 0.5f).coerceIn(0f, 1f)
    }

    /** La niebla baja: capas tendidas sobre el agua que suben y se deshacen; con el sol dentro, unos rayos. */
    private fun DrawScope.nieblaBaja(v: VistaArcontes) {
        val k = nieblaBaja(v.m); if (k < 0.03f) return
        val l = v.l; val sube = (1f - k) * 10f
        val c = lerp(l.bajo, Color.White, 0.45f)
        val az = Azar(771L)
        for (capa in 0 until 4) {
            val y = 121f + capa * 9f - sube * (1f + capa * 0.4f)
            repeat(9) {
                val x = az.entre(150f, 400f)
                mancha(Offset(x, y + az.entre(-2f, 2f)), az.entre(40f, 80f), 3f + capa * 1.6f, c, (0.5f - 0.08f * capa) * k)
            }
        }
        val sol = LuzArcontes.sol(l)
        if (sol > 0.1f) {
            val s = Offset(l.solX * ANCHO, HORIZONTE * (1f - l.solAltura))
            clipPath(cerrado(listOf(Offset(160f, 112f), Offset(ANCHO, 112f), Offset(ANCHO, 170f), Offset(160f, 170f)))) {
                for (i in 0 until 5) {
                    val fin = Offset(s.x - 70f - 30f * i, s.y + 90f + 8f * i)
                    drawLine(Brush.linearGradient(listOf(l.solColor.a(0.22f * k * sol), Color.Transparent), s, fin), s, fin, 6f + 3f * i, blendMode = BlendMode.Screen)
                }
            }
        }
    }

    /** El humo del incendio: una columna negra y gorda al norte, en la orilla, que se tuerce hacia el sol; y la ceniza. */
    private fun DrawScope.humo(v: VistaArcontes) {
        val az = Azar(772L)
        val camino = listOf(Offset(284f, 121f), Offset(286f, 96f), Offset(296f, 70f), Offset(314f, 44f), Offset(340f, 18f), Offset(372f, -6f))
        val negro = lerp(Color(0xFF2A2420), v.l.bajo, 0.15f)
        for (i in 0 until 60) {
            val s = i / 59f; val f = s * (camino.size - 1); val j = f.toInt().coerceIn(0, camino.size - 2); val t = f - j
            val q = Offset(camino[j].x + (camino[j + 1].x - camino[j].x) * t + az.entre(-3f, 3f), camino[j].y + (camino[j + 1].y - camino[j].y) * t)
            mancha(q, 5f + 26f * s, 4f + 16f * s, negro, (0.55f - 0.25f * s))
        }
        drawRect(Brush.verticalGradient(0f to Color(0xFF6A5040).a(0.18f), 1f to Color.Transparent, startY = 0f, endY = 140f), Offset.Zero, Size(ANCHO, 140f))
        repeat(90) { drawCircle(lerp(Color(0xFF8A8580), v.l.bajo, 0.3f).a(0.55f), az.entre(0.3f, 0.7f), Offset(az.entre(0f, ANCHO), az.entre(0f, ALTO))) }
    }

    /** La tormenta: el lago levantado en olas blancas, más grandes cuanto más cerca. */
    private fun DrawScope.olas(v: VistaArcontes) {
        val az = Azar(773L); val blanco = v.l.tono(Color.White)
        val hondo = lerp(v.l.tono(ColorArcontes.LAGO_HONDO), Color(0xFF0A1420), 0.35f)
        clipPath(cerrado(SitioArcontes.AGUA)) {
            // Cada ola: la cara oscura que mira a quien mira y, encima, la cresta rota que el viento del oeste tumba hacia la derecha.
            repeat(110) {
                val prof = az.real().let { it * it }; val y = 121f + (ALTO - 121f) * prof
                val x = az.entre(190f, ANCHO); val w = 3f + 22f * prof * az.entre(0.7f, 1.3f); val alto = 0.6f + 3.2f * prof
                drawPath(cerrado(listOf(Offset(x, y), Offset(x + w * 0.55f, y - alto * 0.5f), Offset(x + w, y - alto * 0.15f), Offset(x + w * 0.9f, y + alto * 0.5f), Offset(x + w * 0.1f, y + alto * 0.35f))),
                    hondo.a(0.35f + 0.2f * prof))
                val cresta = Path().apply { moveTo(x + w * 0.2f, y - alto * 0.1f); cubicTo(x + w * 0.45f, y - alto * 0.45f, x + w * 0.7f, y - alto * 0.55f, x + w * 0.95f, y - alto * 0.2f) }
                drawPath(cresta, blanco.a(0.5f + 0.3f * prof), style = Stroke(0.5f + 1.1f * prof, cap = StrokeCap.Round))
                if (prof > 0.3f) repeat(3) { drawCircle(blanco.a(0.4f), 0.3f + 0.5f * prof, Offset(x + w * az.entre(0.75f, 1.1f), y - alto * az.entre(0.2f, 0.9f))) }
                if (prof > 0.4f) mancha(Offset(x + w * 0.55f, y + alto * 0.6f), w * 0.5f, 1.2f + prof, blanco, 0.18f)
            }
        }
    }

    /** Los anillos de la lluvia en el agua de la orilla. */
    private fun DrawScope.anillos(v: VistaArcontes) {
        val az = Azar(774L); val c = v.l.tono(Color.White)
        clipPath(cerrado(SitioArcontes.AGUA)) {
            repeat(40) {
                val y = az.entre(190f, 285f); val x = az.entre(SitioArcontes.orillaEn(y), ANCHO); val r = az.entre(1.2f, 3.6f) * (0.6f + (y - 190f) / 100f)
                drawOval(c.a(0.35f), Offset(x - r, y - r * 0.3f), Size(2f * r, r * 0.6f), style = Stroke(0.5f))
            }
        }
    }

    /** El polvo del sharav: un velo amarillo sucio que se come el horizonte («el lago sin horizonte»). */
    private fun DrawScope.polvo(v: VistaArcontes) {
        val c = lerp(Color(0xFFC9AE7A), v.l.bajo, 0.3f)
        drawRect(Brush.verticalGradient(0f to Color.Transparent, 0.35f to c.a(0.45f), 0.55f to c.a(0.7f), 0.8f to c.a(0.35f), 1f to Color.Transparent, startY = 60f, endY = 190f),
            Offset(0f, 60f), Size(ANCHO, 130f))
    }

    fun DrawScope.vivo(v: VistaArcontes, reloj: Float) {
        tiempoVivo(v.l, v.clima, reloj, HORIZONTE, v.semilla)
    }
}

/**
 * La figura de luz (decisión del autor): solo los días `figura_luz` en Magdala, de 2026 a 2029, en su ventana
 * ([EscenaArcontes.figura]). De espaldas, sin rasgos, blanca con borde violeta, lejos y pequeña (8,6 unidades), sola: sin
 * aureola (el resplandor es una mancha alargada de todo el cuerpo, nunca un disco tras la cabeza), sin gesto, sin rayos.
 * Su luz se refleja en el agua y alumbra un poco el suelo a sus pies. El 28 abr 2029, un fuego pequeño a su lado y una
 * barca que vuelve sin prisa (vacía de gente: no se dibuja a nadie).
 */
internal object FiguraArcontes {
    /** El blanco frío de su luz en el suelo y en el agua (se ve también de día). */
    private val FRIA = Color(0xFFE4ECFF)

    fun DrawScope.figura(v: VistaArcontes) {
        val f = EscenaArcontes.figura(v.m) ?: return
        val a = f.fuerza; val pie = f.pie; val h = f.alto
        val forma = silueta(pie, h)
        // A sus pies, un charco pequeño de luz blanca y fría en la tierra (o en el agua); y su reflejo, vuelto y roto.
        mancha(pie + Offset(h * 0.1f, 0.7f), h * 0.85f, h * 0.17f, FRIA, 0.6f * a)
        mancha(pie + Offset(h * 0.05f, 0.5f), h * 0.42f, h * 0.08f, Color.White, 0.55f * a)
        scale(1f, -0.85f, pie) { drawPath(forma, ColorArcontes.FIGURA.a(0.28f * a)) }
        columna(pie + Offset(0f, 1f), h * 2.4f, 0.45f * a, FRIA)
        // El resplandor: alargado, de todo el cuerpo.
        mancha(pie + Offset(0f, -h * 0.5f), h * 0.5f, h * 0.8f, ColorArcontes.FIGURA_BORDE, 0.22f * a)
        drawPath(forma, ColorArcontes.FIGURA_BORDE.a(0.7f * a), style = Stroke(0.6f))
        drawPath(forma, ColorArcontes.FIGURA.a(a))
        // Los pliegues del manto, que caen de los hombros.
        for ((de, hasta) in listOf(Offset(-0.05f, -0.7f) to Offset(-0.09f, -0.05f), Offset(0.07f, -0.66f) to Offset(0.13f, -0.04f), Offset(0.01f, -0.5f) to Offset(0.02f, -0.02f))) {
            drawLine(ColorArcontes.FIGURA_BORDE.a(0.3f * a), pie + de * h, pie + hasta * h, 0.35f, StrokeCap.Round)
        }
        if (f.fuego) fuego(v, pie + Offset(-6f, 1.2f))
        if (f.fuego) barcaQueVuelve(v)
    }

    /**
     * De espaldas y vuelta un poco hacia el lago (a la derecha): la cabeza apenas asoma, cubierta por el manto, que cae
     * desde los hombros hasta el suelo y se abre un poco hacia el agua. Nada de cara ni de brazos.
     */
    private fun silueta(pie: Offset, h: Float): Path {
        val x = pie.x; val y = pie.y
        return Path().apply {
            moveTo(x - h * 0.02f, y - h * 0.98f)
            cubicTo(x - h * 0.09f, y - h * 0.97f, x - h * 0.1f, y - h * 0.87f, x - h * 0.075f, y - h * 0.81f)
            cubicTo(x - h * 0.15f, y - h * 0.79f, x - h * 0.185f, y - h * 0.71f, x - h * 0.18f, y - h * 0.58f)
            cubicTo(x - h * 0.19f, y - h * 0.36f, x - h * 0.2f, y - h * 0.14f, x - h * 0.18f, y)
            lineTo(x + h * 0.23f, y + h * 0.01f)
            cubicTo(x + h * 0.21f, y - h * 0.16f, x + h * 0.17f, y - h * 0.38f, x + h * 0.16f, y - h * 0.6f)
            cubicTo(x + h * 0.16f, y - h * 0.69f, x + h * 0.12f, y - h * 0.755f, x + h * 0.065f, y - h * 0.785f)
            cubicTo(x + h * 0.1f, y - h * 0.86f, x + h * 0.07f, y - h * 0.97f, x - h * 0.02f, y - h * 0.98f)
            close()
        }
    }

    /** El fuego pequeño en la orilla: unas brasas, una llama quieta, su charco de luz en la arena y un hilo de humo. */
    private fun DrawScope.fuego(v: VistaArcontes, en: Offset) {
        resplandor(en + Offset(0f, -1.5f), 14f, 0.55f, ColorArcontes.LLAMA)
        mancha(en + Offset(0f, 0.8f), 9f, 2f, ColorArcontes.LLAMA, 0.45f)
        for (k in -2..2) drawCircle(lerp(ColorArcontes.LLAMA, Color(0xFFFF5A2A), 0.5f), 0.45f, en + Offset(k * 0.9f, 0.2f + 0.15f * (k % 2)))
        drawPath(Path().apply { moveTo(en.x - 1.8f, en.y); cubicTo(en.x - 1.6f, en.y - 2.6f, en.x - 0.3f, en.y - 3.4f, en.x, en.y - 4.8f); cubicTo(en.x + 0.8f, en.y - 3.2f, en.x + 1.8f, en.y - 2.1f, en.x + 1.8f, en.y); close() },
            ColorArcontes.LLAMA)
        drawPath(Path().apply { moveTo(en.x - 0.8f, en.y); cubicTo(en.x - 0.7f, en.y - 1.4f, en.x - 0.1f, en.y - 1.9f, en.x, en.y - 2.6f); cubicTo(en.x + 0.4f, en.y - 1.7f, en.x + 0.8f, en.y - 1.1f, en.x + 0.8f, en.y); close() },
            lerp(ColorArcontes.LLAMA, Color.White, 0.6f))
        drawLine(lerp(ColorArcontes.BREA, ColorArcontes.BARRO, 0.4f), en + Offset(-2.4f, 0.4f), en + Offset(2.4f, 0.2f), 0.9f)
        for (j in 0 until 5) mancha(en + Offset(0.6f + j * 0.9f, -7f - 3f * j), 1.4f + 0.5f * j, 2.2f + 0.6f * j, v.l.tono(Color(0xFFD8D4CC)), 0.3f - 0.05f * j)
    }

    /** La barca que vuelve sin prisa, sola en el agua, con la vela recogida, su estela y su reflejo. */
    private fun DrawScope.barcaQueVuelve(v: VistaArcontes) {
        val c = Offset(262f, 141f); val p = v.pincel(c.x, c.y); val largo = 16f
        val estela = v.l.tono(Color.White).a(0.45f)
        drawLine(estela, c + Offset(largo * 0.4f, 0.3f), c + Offset(largo * 1.6f, -1.4f), 0.5f, StrokeCap.Round)
        drawLine(estela, c + Offset(largo * 0.4f, 0.6f), c + Offset(largo * 1.5f, 2.2f), 0.5f, StrokeCap.Round)
        val casco = cerrado(listOf(c + Offset(-largo / 2f, -2.8f), c + Offset(largo / 2f, -3.3f), c + Offset(largo * 0.38f, 0f), c + Offset(-largo * 0.4f, 0f)))
        scale(1f, -1f, c) { drawPath(casco, p.frente(ColorArcontes.BREA, 0.4f).a(0.35f)) }
        drawPath(casco, p.frente(ColorArcontes.BREA, 0.4f))
        drawLine(p.luz(ColorArcontes.CEDRO, 0.4f), c + Offset(-largo / 2f, -2.8f), c + Offset(largo / 2f, -3.3f), 0.6f)
        drawLine(p.lado(ColorArcontes.CEDRO, 0.4f), c + Offset(0f, -2.9f), c + Offset(0.5f, -12.5f), 0.8f)
        drawLine(p.lado(ColorArcontes.VELA_PARDA, 0.4f, alReves = true), c + Offset(-0.6f, -11.8f), c + Offset(5.4f, -6.2f), 1.6f, StrokeCap.Round)
    }
}
