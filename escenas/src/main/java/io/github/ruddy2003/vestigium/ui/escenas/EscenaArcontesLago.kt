package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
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
import io.github.ruddy2003.vestigium.ui.escenas.SitioArcontes.HORIZONTE
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.a
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.cerrado
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.suave
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ALTO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.bajio
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.destellos
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.estela
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.vidas.Azar
import kotlin.math.sin

/**
 * El lago, con sus cinco aguas de lejos a cerca: la bruma del fondo; la franja lisa que copia los montes y el cielo; las
 * calles del viento, más oscuras y mates; el camino del sol o de la luna, roto en escamas; y, a los pies, el agua clara con
 * su fondo de guijarros y plomos. **El espejo** copia de verdad lo que hay encima (los montes de enfrente, la torre y las
 * casas de la orilla, de noche el cielo con sus estrellas) dando la vuelta a sus siluetas sobre la línea del agua; el
 * viento lo rompe: con el lago en calma el reflejo manda, con viento casi desaparece.
 */
internal object LagoArcontes {
    /** La línea del agua al pie de los montes de enfrente: el eje del espejo de lo lejano. */
    const val LINEA = 119.6f

    /** Cuánto manda el espejo, de 0 (viento fuerte) a 1 (calma). */
    fun calma(v: VistaArcontes): Float = (1f - 1.1f * v.viento).coerceIn(0.08f, 1f)

    fun DrawScope.lago(v: VistaArcontes) {
        val agua = cerrado(SitioArcontes.AGUA)
        clipPath(agua) {
            fondo(v)
            espejo(v)
            calles(v)
            rizos(v)
            estela(v.l, Rect(0f, LINEA, ANCHO, ALTO), v.azar("estela"))
            camino(v)
            cobre(v)
            claro(v)
            velaLejos(v)
        }
        clipPath(agua) {
            // El agua de la orilla, turquesa clara (poco hondo, fondo de arena): más ancha cuanto más cerca.
            val orilla = suave(SitioArcontes.ORILLA.take(22)); val c = v.l.tono(lerp(ColorArcontes.TURQUESA, ColorArcontes.LAGO_ORILLA, 0.3f))
            for ((w, a) in listOf(30f to 0.14f, 16f to 0.2f, 7f to 0.24f)) drawPath(orilla, c.a(a * v.r.dia * (1f - 0.75f * v.noche)), style = Stroke(w, cap = StrokeCap.Round))
            fondoDeLaPlaya(v)
        }
    }

    /**
     * El agua clara junto a la playa: se ve el fondo (piedras y guijarros que se apagan hacia lo hondo) y, en la orilla, una
     * orla de espuma fina y rota, no una raya.
     */
    private fun DrawScope.fondoDeLaPlaya(v: VistaArcontes) {
        val l = v.l; val az = Azar(4410L); val dia = 1f - 0.8f * v.noche
        repeat(150) {
            val y = az.entre(130f, 250f); val k = (y - SitioArcontes.HORIZONTE) / SitioArcontes.OJO; val aplasta = (y - SitioArcontes.HORIZONTE) / SitioArcontes.FOCO
            val hondo = az.real(); val x = SitioArcontes.orillaEn(y) + 1f + hondo * (4f + (y - 128f) * 0.16f)
            val r = k * az.entre(0.02f, 0.09f)
            drawOval(lerp(l.tono(ColorArcontes.BASALTO), l.tono(ColorArcontes.LAGO_HONDO), 0.3f + 0.5f * hondo).a(0.4f * (1f - hondo) * dia), Offset(x - r, y - r * aplasta * 1.6f), Size(2f * r, 2f * r * aplasta * 1.6f))
        }
        val espuma = lerp(l.tono(Color.White), l.bajo, 0.2f)
        var y = 130f
        while (y < 250f) {
            val paso = 2f + (y - 128f) * 0.04f
            if (az.real() > 0.25f) {
                val a = Offset(SitioArcontes.orillaEn(y) + 0.6f + az.entre(0f, 0.8f), y); val b = Offset(SitioArcontes.orillaEn(y + paso) + 0.6f + az.entre(0f, 0.8f), y + paso)
                drawLine(espuma.a((0.45f + 0.3f * az.real()) * dia), a, b, 0.4f + (y - 128f) * 0.008f, StrokeCap.Round)
            }
            y += paso
        }
    }

    /** El agua sin nada encima: el cielo que refleja (el horizonte arriba, el cenit a los pies) mezclado con el color del lago. */
    private fun DrawScope.fondo(v: VistaArcontes) {
        val l = v.l
        val lago = l.tono(ColorArcontes.LAGO); val hondo = l.tono(ColorArcontes.LAGO_HONDO); val orilla = l.tono(ColorArcontes.LAGO_ORILLA)
        val noche = v.noche
        drawRect(Brush.verticalGradient(
            0f to lerp(l.bajo, lago, 0.3f), 0.04f to lerp(l.bajo, lago, 0.45f), 0.14f to lerp(l.medio, lago, 0.5f),
            0.45f to lerp(l.alto, hondo, 0.55f + 0.2f * noche), 0.8f to lerp(l.alto, lago, 0.6f), 1f to lerp(lago, orilla, 0.45f * (1f - noche)),
            startY = LINEA, endY = ALTO), Offset(0f, LINEA), Size(ANCHO, ALTO - LINEA))
        // En medio, el azul hondo (de día; lo de la orilla, turquesa, va en [lago]).
        val dia = v.r.dia * (1f - 0.5f * v.l.nublado)
        if (dia > 0.02f) drawRect(Brush.verticalGradient(0f to Color.Transparent, 0.12f to ColorArcontes.LAGO_AZUL.a(0.26f * dia), 0.5f to ColorArcontes.LAGO_AZUL.a(0.34f * dia), 0.9f to Color.Transparent,
            startY = LINEA + 2f, endY = ALTO), Offset(0f, LINEA + 2f), Size(ANCHO, ALTO - LINEA - 2f))
        // A mediodía, con sol, el lago se ahonda de azul (más contraste que en los otros cuadros).
        if (v.mediodia > 0.02f) drawRect(Brush.verticalGradient(0f to Color(0xFF2C6F9C).a(0.2f * v.mediodia), 0.3f to Color(0xFF1E5A8A).a(0.45f * v.mediodia), 1f to Color(0xFF22688C).a(0.3f * v.mediodia),
            startY = LINEA + 3f, endY = ALTO), Offset(0f, LINEA + 3f), Size(ANCHO, ALTO - LINEA - 3f))
        // La bruma del fondo: una línea clara justo bajo los montes.
        drawRect(Brush.verticalGradient(0f to lerp(l.bruma, l.bajo, 0.5f).a(0.55f * (1f - 0.5f * noche)), 1f to Color.Transparent, startY = LINEA, endY = LINEA + 5f),
            Offset(0f, LINEA), Size(ANCHO, 5f))
    }

    /**
     * El espejo: los montes de enfrente, la torre y las casas de la orilla vueltos sobre su línea del agua, más oscuros y
     * del color del agua; de noche, las estrellas y la Vía Láctea dentro del lago.
     */
    private fun DrawScope.espejo(v: VistaArcontes) {
        val k = calma(v); val l = v.l
        val montes = Path().apply { addPath(suave(SitioArcontes.MONTES)); lineTo(382f, 121f); lineTo(252f, 121f); close() }
        val color = lerp(v.p.lado(ColorArcontes.MONTE, 0.62f, alReves = true), l.tono(ColorArcontes.LAGO_HONDO), 0.35f)
        scale(1f, -0.92f, Offset(0f, LINEA)) { drawPath(montes, color.a(0.75f * k)) }
        with(PuebloArcontes) { reflejo(v, k) }
        if (l.estrellas * (1f - l.nublado) > 0.05f) estrellasEnElAgua(v, k)
    }

    /** Las estrellas del cielo, dentro del agua: puntos que el agua estira y rompe; sin luna, también la Vía Láctea. */
    private fun DrawScope.estrellasEnElAgua(v: VistaArcontes, k: Float) {
        val l = v.l; val e = l.estrellas * (1f - l.nublado) * k
        val apaga = 0.65f * v.luna
        val az = Azar(4713L)
        for (s in LejosArcontes.ESTRELLAS) {
            val b = s[2]; if (b < apaga + 0.15f) continue
            val y = 2f * LINEA - s[1]
            if (y > ALTO) continue
            val corre = (az.real() - 0.5f) * (1f + 3f * v.viento)
            val w = 0.4f + 1.4f * b + 2f * v.viento
            drawLine(Color(0xFFEDEBF6).a(0.55f * e * b), Offset(s[0] + corre - w, y), Offset(s[0] + corre + w, y), 0.5f + 0.4f * b, StrokeCap.Round)
        }
        val lactea = (e - 0.6f * v.luna).coerceIn(0f, 1f) * l.noche
        if (lactea > 0.1f) repeat(14) {
            val x = az.entre(0f, ANCHO); val y = 2f * LINEA - LejosArcontes.viaLactea(x) + az.entre(-6f, 6f)
            if (y > LINEA + 2f && y < ALTO) mancha(Offset(x, y), az.entre(14f, 28f), az.entre(2f, 4f), Color(0xFFBFC2E0), 0.05f * lactea)
        }
    }

    /**
     * Las calles del viento: bandas largas más oscuras y mates que cruzan el lago y rompen el espejo; cada día por un sitio,
     * más y más anchas cuanto más viento.
     */
    private fun DrawScope.calles(v: VistaArcontes) {
        val az = v.azar("calles"); val l = v.l
        val mate = lerp(l.tono(ColorArcontes.LAGO_HONDO), l.medio, 0.18f)
        val n = 2 + (5f * v.viento).toInt()
        repeat(n) {
            val y = az.entre(123f, 205f); val prof = (y - LINEA) / (ALTO - LINEA)
            val x = az.entre(200f, 360f); val largo = az.entre(60f, 160f) * (0.6f + prof)
            val alto = (1f + 9f * prof) * (0.6f + 0.8f * v.viento)
            mancha(Offset(x, y), largo, alto, mate, (0.32f + 0.3f * v.viento) * (1f - 0.4f * v.noche))
            mancha(Offset(x + largo * 0.3f, y + alto * 0.3f), largo * 0.6f, alto * 0.6f, mate, 0.18f + 0.2f * v.viento)
        }
    }

    /** Los rizos: cresta clara (el cielo) y seno oscuro, más largos y curvos cuanto más cerca; más con viento. */
    private fun DrawScope.rizos(v: VistaArcontes) {
        val az = v.azar("rizos"); val l = v.l
        val claro = lerp(l.bajo, Color.White, 0.25f); val oscuro = lerp(l.tono(ColorArcontes.LAGO_HONDO), Color(0xFF0A1A2C), 0.3f)
        val n = (180 + 380 * v.viento).toInt()
        repeat(n) {
            val k = az.real(); val prof = k * k
            val y = LINEA + 1.5f + (ALTO - LINEA - 2f) * prof                     // más rizos lejos, y cortos
            val largo = (2f + 15f * prof) * az.entre(0.5f, 1.3f)
            val x = az.entre(180f, ANCHO)
            val c = (if (az.real() > 0.45f) claro else oscuro).a((0.1f + 0.2f * az.real()) * (1f + 0.6f * v.viento) * (1f - 0.4f * v.noche))
            val curva = 0.15f + 0.4f * prof                                             // casi tendidos: rizos, no gaviotas
            drawPath(Path().apply { moveTo(x, y); cubicTo(x + largo * 0.3f, y - curva, x + largo * 0.7f, y - curva, x + largo, y + 0.3f) }, c, style = Stroke(0.45f + 0.6f * prof, cap = StrokeCap.Round))
        }
    }

    /**
     * El camino del sol por la mañana, cuando sale por encima de los montes de enfrente: una calle de escamas de oro blanco
     * que baja del pie de los montes hasta el muelle, estrecha lejos y abierta cerca; con calma, un espejo casi entero; con
     * viento, rota en muchas chispas. De tarde el sol se pone detrás del Arbel, en tierra: no hay camino.
     */
    private fun DrawScope.camino(v: VistaArcontes) {
        val l = v.l
        val x0 = l.solX * ANCHO
        val bajo = (1f - (l.solAltura - 0.05f) / 0.75f).coerceIn(0f, 1f)
        val k = LuzArcontes.sol(l) * bajo * ((x0 - 215f) / 30f).coerceIn(0f, 1f) * (1f - l.nublado / 0.55f).coerceIn(0f, 1f)
        if (k < 0.03f) return
        val oro = lerp(l.solColor, Color(0xFFFFF4D8), 0.55f)
        // El brillo de fondo: una cuña tenue que se abre hacia los pies.
        val abre = 1f + 0.7f * bajo                                                                  // con el sol bajo, más ancho
        val cuna = cerrado(listOf(Offset(x0 - 4f, LINEA), Offset(x0 + 4f, LINEA), Offset(x0 + 34f * abre, ALTO), Offset(x0 - 40f * abre, ALTO)))
        drawPath(cuna, Brush.verticalGradient(0f to oro.a(0.55f * k), 0.35f to oro.a(0.22f * k), 1f to oro.a(0.08f * k), startY = LINEA, endY = ALTO), blendMode = BlendMode.Screen)
        // Las escamas: trazos cortos, más largos y separados cuanto más cerca; con viento, más y más sueltos.
        val az = v.azar("camino")
        val n = (200 + 120 * v.viento).toInt()
        repeat(n) {
            val f = az.real(); val prof = f * f
            val y = LINEA + 1f + (ALTO - LINEA - 1f) * prof
            val ancho = (3.5f + 40f * prof * (1f + 0.6f * v.viento)) * abre
            val g = (az.real() + az.real() + az.real()) / 3f - 0.5f                            // más escamas en el centro de la calle
            val x = x0 - 3f * prof + g * 2f * ancho
            val largo = (1.2f + 9f * prof) * az.entre(0.4f, 1.2f)
            val a = k * (1f - 1.6f * kotlin.math.abs(g)) * (0.45f + 0.55f * az.real())
            if (a > 0.02f) drawLine(oro.a(a.coerceAtMost(1f)), Offset(x - largo / 2f, y), Offset(x + largo / 2f, y), 0.5f + 0.9f * prof, StrokeCap.Round, blendMode = BlendMode.Screen)
        }
    }

    /** Al caer la tarde, el lago del color del cobre (lo que aún da el sol) y luego del plomo (lo que ya tapa el Arbel). */
    private fun DrawScope.cobre(v: VistaArcontes) {
        val h = v.sombra.hora
        val k = ((h - 17.8f) / 0.8f).coerceIn(0f, 1f) * ((20.5f - h) / 0.6f).coerceIn(0f, 1f) * LuzArcontes.sol(v.l)
        if (k > 0.02f) drawRect(ColorArcontes.COBRE.a(0.3f * k), Offset(0f, LINEA), Size(ANCHO, ALTO - LINEA), blendMode = BlendMode.Overlay)
        val plomo = ((h - 19.3f) / 0.8f).coerceIn(0f, 1f) * (1f - v.noche)
        if (plomo > 0.02f) drawRect(v.l.tono(ColorArcontes.PLOMO).a(0.3f * plomo), Offset(0f, LINEA), Size(ANCHO, ALTO - LINEA))
    }

    /**
     * El agua clara de los pies, junto al muelle: se ve el fondo (guijarros de basalto y de caliza, unos plomos de red
     * perdidos) a través del agua, más de día y con calma.
     */
    private fun DrawScope.claro(v: VistaArcontes) {
        val ve = (0.65f * v.r.dia * (1f - 0.5f * v.viento) * (1f - 0.35f * v.l.nublado)).coerceIn(0f, 1f)
        if (ve < 0.03f) return
        val az = Azar(915L); val p = v.p
        val zona = Rect(224f, 205f, ANCHO, ALTO)
        drawRect(Brush.verticalGradient(0f to Color.Transparent, 0.4f to v.l.tono(ColorArcontes.TURQUESA).a(0.4f * ve), 1f to v.l.tono(lerp(ColorArcontes.TURQUESA, ColorArcontes.ARENA, 0.35f)).a(0.62f * ve), startY = zona.top, endY = zona.bottom),
            zona.topLeft, zona.size)
        repeat(70) {
            val x = az.entre(zona.left, zona.right); val y = az.entre(zona.top + 6f, zona.bottom)
            if (x < SitioArcontes.orillaEn(y) + 3f) return@repeat
            val w = az.entre(1.5f, 5f) * (0.5f + (y - 220f) / 70f); val alto = w * az.entre(0.4f, 0.6f)
            val c = if (az.real() > 0.35f) ColorArcontes.BASALTO else ColorArcontes.CALIZA
            drawOval(lerp(p.medio(c), v.l.tono(ColorArcontes.LAGO), 0.4f).a(0.75f * ve), Offset(x - w / 2f, y - alto / 2f), Size(w, alto))
        }
        repeat(4) {
            val x = az.entre(260f, 370f); val y = az.entre(238f, 280f)
            drawOval(p.luz(ColorArcontes.PLOMO).a(0.8f * ve), Offset(x - 2.2f, y - 1.1f), Size(4.4f, 2.2f))
            drawCircle(lerp(v.l.tono(ColorArcontes.LAGO), Color.Black, 0.3f).a(0.8f * ve), 0.5f, Offset(x, y))
        }
        // La luz del cielo en la superficie, por encima del fondo: el agua no es un cristal.
        drawRect(Brush.verticalGradient(0f to Color.Transparent, 0.35f to v.l.medio.a(0.2f), 1f to v.l.alto.a(0.08f), startY = zona.top, endY = zona.bottom), zona.topLeft, zona.size)
    }

    /** Una barca lejos con su vela abierta (de día, con poco viento, cuando no hay pesca de noche): un trapecio ocre y su reflejo. */
    private fun DrawScope.velaLejos(v: VistaArcontes) {
        if (v.r.dia < 0.5f || EscenaArcontes.sinPesca(v.m) || v.m.ficha.semilla % 4L == 0L) return
        val az = v.azar("velaLejos")
        val x = az.entre(300f, 365f); val y = az.entre(123.5f, 127f)
        val p = v.p; val lejos = 0.6f
        val vela = cerrado(listOf(Offset(x - 2.2f, y - 6.5f), Offset(x + 2.4f, y - 6.8f), Offset(x + 2.8f, y - 1.6f), Offset(x - 2.6f, y - 1.4f)))
        drawPath(vela, p.lado(ColorArcontes.VELA_OCRE, lejos, alReves = true))
        drawLine(p.medio(ColorArcontes.BREA, lejos), Offset(x - 3.4f, y - 0.6f), Offset(x + 3.6f, y - 0.6f), 1.2f, StrokeCap.Round)
        scale(1f, -1f, Offset(x, y)) { drawPath(vela, p.medio(ColorArcontes.VELA_OCRE, lejos).a(0.35f * calma(v))) }
    }

    /** Lo que se mueve del agua: los destellos que se encienden y se apagan. */
    fun DrawScope.vivo(v: VistaArcontes, reloj: Float) {
        clipPath(cerrado(SitioArcontes.AGUA)) {
            destellos(v.l, Rect(200f, LINEA, ANCHO, ALTO), reloj, v.semilla, (14 + 18 * v.viento).toInt())
            // Un pez que salta, de vez en cuando: un anillo que se abre.
            val ciclo = (reloj * 0.23f) % 1f
            if (v.r.dia > 0.3f && ciclo < 0.35f) {
                val az = Azar(v.semilla + (reloj * 0.23f).toInt())
                val c = Offset(az.entre(250f, 360f), az.entre(135f, 200f)); val r = 1f + 9f * ciclo
                drawOval(v.l.tono(Color.White).a(0.5f * (1f - ciclo / 0.35f)), Offset(c.x - r, c.y - r * 0.25f), Size(2f * r, r * 0.5f), style = Stroke(0.6f))
            }
        }
        if (v.noche > 0.4f) {
            val k = sin(reloj * 1.3f) * 0.5f + 0.5f
            mancha(Offset(LejosArcontes.sitioLuna(v).x, LINEA + 30f + 20f * k), 8f, 2f, ColorArcontes.LUNA, 0.08f * v.luna)
        }
    }
}
