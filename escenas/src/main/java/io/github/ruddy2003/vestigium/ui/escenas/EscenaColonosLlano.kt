package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.EscenaColonos.Senal
import io.github.ruddy2003.vestigium.ui.escenas.SitioColonos.H
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.astros
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.cielo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.humo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.resplandor
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.Estacion

/**
 * Lo que se ve por encima del muro: el cielo enorme, **el llano** (una banda estrecha que tiene que tener distancia: el
 * color que cambia de lejos a cerca, la carretera vieja de punta a punta con sus coches oxidados cada vez más chicos, la
 * gasolinera sin techo, los postes de cercas que ya no cercan nada, la loma y la raya), y al fondo, junto al muro del
 * norte, **el arroyo** entre sauces bajos, los barriles blancos de los filtros y **la torre del agua**.
 */
internal object LlanoColonos {
    private val C = ColorColonos

    /** La carretera vieja: cruza de punta a punta, un poco más cerca por la derecha. */
    fun carretera(x: Float): Float = 111.6f + 0.036f * (x - 90f)

    /** El arroyo, que corre hacia el este pegado al muro del norte (en fuga hacia la salida del sol). */
    fun arroyo(x: Float): Float = H + (312f - x) * 0.155f

    /** La loma: un lomo bajo sobre la raya, a la izquierda, entre la casa de Ruth y la antena. */
    fun loma(): Path = poligono((0..16).map { i -> val x = 88f + 92f * i / 16f; Offset(x, lomaEn(x)) } + listOf(Offset(180f, H + 1f), Offset(88f, H + 1f)))
    fun lomaEn(x: Float): Float { val t = ((x - 88f) / 92f).coerceIn(0f, 1f); return H + 0.5f - 7.5f * (kotlin.math.sin(t * Math.PI.toFloat()) * (1f - 0.35f * t)) }

    // ---------------------------------------------------------------- El cielo

    fun DrawScope.cielo(v: VistaColonos) {
        val l = v.l; val semilla = v.m.semilla("cielo")
        cielo(l, H, semilla)
        // A mediodía claro, el cielo de arriba más azul y hondo (el de la raya sigue pálido de calima).
        if (v.mediodia > 0.02f) drawRect(Brush.verticalGradient(0f to Color(0xFF3A68B4).copy(alpha = 0.42f * v.mediodia), 0.55f to Color(0xFF5A86C4).copy(alpha = 0.12f * v.mediodia), 1f to Color.Transparent, startY = 0f, endY = H * 0.8f), Offset.Zero, Size(ANCHO, H * 0.8f))
        astros(LuzColonos.lucesDelCielo(l), H, semilla); with(NubesColonos) { nubesDelLlano(v, semilla) }
        if (Senal.EMBUDO in v.senales) tornado(v)
        if (v.clima == Clima.POLVO) drawRect(Brush.verticalGradient(0f to Color.Transparent, 0.6f to Color(0xFFB08A5C).copy(alpha = 0.45f), 1f to Color(0xFFA88456).copy(alpha = 0.7f), startY = 30f, endY = H + 4f), Offset(0f, 30f), Size(ANCHO, H - 26f))
        if (v.clima == Clima.TORMENTA) cortinas(v)
    }

    /**
     * El tornado, al norte (a la izquierda): por la mañana, «el cielo de ese lado tiene un color de moretón»; a la hora del
     * trabajo, el cielo verde y la cuerda negra que baja y toca el llano, lejos.
     */
    private fun DrawScope.tornado(v: VistaColonos) {
        val h = v.m.hora
        // El moretón del cielo del norte: una mancha ancha y blanda, sin bordes.
        drawRect(Brush.radialGradient(0f to Color(0xFF5A7056).copy(alpha = 0.5f), 0.5f to Color(0xFF6A5A78).copy(alpha = 0.26f), 1f to Color.Transparent, center = Offset(105f, 45f), radius = 170f), Offset(0f, 0f), Size(ANCHO, H))
        if (h < 11.0 || h > 17.0) return
        val c = v.l.tono(Color(0xFF2E2A2E))
        val embudo = Path().apply {
            moveTo(90f, 38f); cubicTo(104f, 52f, 100f, 78f, 108f, 96f); cubicTo(110f, 102f, 112f, 106f, 111f, H + 1f)
            lineTo(113f, H + 1f); cubicTo(114f, 104f, 113f, 92f, 112f, 84f); cubicTo(110f, 66f, 118f, 50f, 126f, 38f); close()
        }
        drawPath(embudo, c.copy(alpha = 0.85f))
        mancha(Offset(112f, H), 10f, 2.5f, v.l.tono(C.TIERRA), 0.7f)               // el polvo que levanta al tocar
        // La base de la nube de donde cuelga: oscura y blanda.
        drawOval(Brush.radialGradient(listOf(c.copy(alpha = 0.55f), c.copy(alpha = 0.2f), Color.Transparent), center = Offset(108f, 36f), radius = 70f), Offset(38f, 22f), Size(140f, 28f))
    }

    /** Las cortinas de lluvia que cuelgan de la tormenta sobre el llano, lejos («los rayos bajan al llano lejos, de tres en tres»). */
    private fun DrawScope.cortinas(v: VistaColonos) {
        val az = v.m.azar("cortinas"); val c = v.l.tono(Color(0xFF6A6E7C))
        // Cada cortina, de rayas inclinadas que empiezan a distinta altura: sin bordes duros.
        repeat(3) {
            val x = az.entre(100f, 360f); val w = az.entre(20f, 50f); val inclina = az.entre(-6f, 6f)
            repeat(22) {
                val u = az.real(); val cx = x + w * u; val borde = 1f - kotlin.math.abs(u - 0.5f) * 2f
                val arriba = Offset(cx, az.entre(48f, 70f)); val abajo = Offset(cx + inclina, H + 1f)
                drawLine(Brush.verticalGradient(listOf(c.copy(alpha = 0f), c.copy(alpha = 0.16f * borde), c.copy(alpha = 0.06f * borde)), arriba.y, abajo.y), arriba, abajo, az.entre(1.2f, 2.6f))
            }
        }
    }

    // ---------------------------------------------------------------- El llano

    /** El color del llano según la estación y el tiempo: rubio en verano, «pelado y gris» en invierno, barro rojo con lluvia, «color de lata vieja» con nubes. */
    fun colorDelLlano(v: VistaColonos): Color {
        val base = when (v.m.ficha.estacion) {
            Estacion.PRIMAVERA -> lerp(C.HIERBA, C.MAIZ, 0.25f)
            Estacion.VERANO -> lerp(lerp(C.HIERBA, C.MAIZ, 0.45f), C.ESPIGA, 0.2f)       // verde amarillo, contra la tierra roja
            Estacion.OTONO -> lerp(C.HIERBA, C.TIERRA, 0.5f)
            Estacion.INVIERNO, Estacion.SECAS, Estacion.LLUVIAS, Estacion.INUNDACION, Estacion.SIEMBRA, Estacion.COSECHA, Estacion.NINGUNA -> lerp(C.TIERRA, C.LAMINA, 0.45f)
        }
        val tiempo = when (v.clima) {
            Clima.LLUVIA, Clima.TORMENTA -> lerp(base, C.BARRO, 0.5f)
            Clima.NUBES -> lerp(base, C.LAMINA, 0.35f)
            Clima.POLVO -> lerp(base, Color(0xFFB89466), 0.5f)
            Clima.DESPEJADO, Clima.VIENTO, Clima.NIEBLA, Clima.NIEVE, Clima.SIN_CLIMA -> base
        }
        return lerp(tiempo, C.NIEVE, if (v.encierro) 1f else (v.nieve * 1.2f).coerceAtMost(0.92f))
    }

    /**
     * El llano: de la raya hasta detrás del muro, con la distancia que dan el color (pálido y calimoso en la raya, más
     * hondo cerca), las matas cada vez más grandes, la carretera, los coches, la gasolinera, los postes y la loma. De noche,
     * «fuera de su luz, el llano se pone negro de golpe», con la forma que le da la luna y el resplandor de la raya.
     */
    fun DrawScope.llano(v: VistaColonos) {
        val c = colorDelLlano(v); val l = v.l
        val lejos = l.tono(c, 0.85f); val cerca = l.tono(lerp(c, C.NEGRA, 0.12f), 0.25f)
        // Hasta el pie del muro cercano (lo que se ve por el hueco y por lo quemado), no solo hasta la raya de lo alto.
        drawRect(Brush.verticalGradient(0f to lejos, 0.22f to l.tono(c, 0.6f), 0.55f to cerca, 1f to l.tono(lerp(c, C.NEGRA, 0.18f), 0.15f), startY = H, endY = LLANO_HASTA), Offset(0f, H), Size(ANCHO, LLANO_HASTA - H))
        val noche = (v.noche * 0.6f).coerceIn(0f, 1f)
        if (!v.encierro) {
            textura(v, c)
            postes(v)
            coches(v)
            gasolinera(v)
        } else viento(v)
        loma(v, c)
        if (Senal.HUMO_EN_LA_CARRETERA in v.senales || v.asedio || Senal.TRES_HUMOS_EN_LA_LOMA in v.senales) hogueras(v)
        // La raya: la calima del horizonte, y de noche el llano negro bajo ella.
        drawRect(Brush.verticalGradient(0f to l.bruma.copy(alpha = 0.55f), 1f to Color.Transparent, startY = H - 2f, endY = H + 7f), Offset(0f, H - 2f), Size(ANCHO, 9f))
        if (noche > 0.05f) drawRect(Brush.verticalGradient(0f to Color(0xFF0E1020).copy(alpha = 0.3f * noche), 1f to Color(0xFF0A0C18).copy(alpha = 0.75f * noche), startY = H + 1f, endY = LLANO_HASTA), Offset(0f, H + 1f), Size(ANCHO, LLANO_HASTA - H))
        // Con luna, el llano tiene forma: la carretera, que brilla un poco, y el lomo de la loma.
        if (v.luna > 0.1f && !v.encierro) {
            val luna = C.LUNA.copy(alpha = 0.22f * v.luna)
            drawPath(PiezasColonos.linea((0..12).map { val x = 86f + 300f * it / 12f; Offset(x, carretera(x) - 0.3f) }), luna, style = androidx.compose.ui.graphics.drawscope.Stroke(0.7f))
            drawPath(PiezasColonos.linea((0..16).map { i -> val x = 88f + 92f * i / 16f; Offset(x, lomaEn(x)) }), C.LUNA.copy(alpha = 0.3f * v.luna), style = androidx.compose.ui.graphics.drawscope.Stroke(0.6f))
        }
    }

    /** La hierba rala y las matas: rayitas tendidas, más largas y separadas cerca; dos semanas de primavera, flores amarillas y moradas. */
    /** Hasta dónde se pinta el llano: el pie del tramo cercano del muro sale en y ≈ 233 por el borde derecho. */
    private const val LLANO_HASTA = 250f

    private fun DrawScope.textura(v: VistaColonos, c: Color) {
        val az = SitioColonos.fijo("llano"); val l = v.l
        val flores = EscenaColonos.mesDia(v.m) in "04-18".."05-04" && v.nieve < 0.2f
        repeat(330) {
            val t = az.real(); val y = H + 1f + (LLANO_HASTA - H - 12f) * t * t; val x = az.entre(0f, ANCHO); val largo = 0.8f + 7f * t
            val tono = if (az.real() < 0.5f) lerp(c, C.NEGRA, 0.25f) else lerp(c, C.CAL, 0.18f)
            drawLine(l.tono(tono, 0.8f - 0.6f * t).copy(alpha = 0.6f), Offset(x, y), Offset(x + largo, y), (0.3f + 0.9f * t))
            if (flores && az.real() < 0.25f) drawCircle(l.tono(if (az.real() < 0.6f) C.ESPIGA else Color(0xFF8A6AA8), 0.7f - 0.5f * t), 0.3f + 0.8f * t, Offset(x, y - 0.6f))
        }
    }

    /** Los postes de cercas que ya no cercan nada: una fila que se va, cada vez más chicos. */
    private fun DrawScope.postes(v: VistaColonos) {
        val c = v.l.tono(C.TABLA_OSC, 0.6f)
        for (i in 0 until 14) {
            val t = i / 13f; val x = 96f + 250f * t; val y = 118.5f - 6f * t; val alto = 3.2f - 2f * t
            drawLine(c, Offset(x, y), Offset(x + 0.3f, y - alto), (0.7f - 0.4f * t))
        }
    }

    /**
     * Los coches oxidados en fila en la carretera, «como si esperaran a que cambie un semáforo»: cascos sin forma
     * reconocible (un bulto bajo, el techo hundido, el óxido), cada uno con su sombra; más chicos cuanto más lejos.
     */
    private fun DrawScope.coches(v: VistaColonos) {
        val az = SitioColonos.fijo("coches"); val l = v.l
        // La carretera: el asfalto roto, gris pardo, con sus bordes comidos por la tierra.
        val franja = poligono((0..10).map { val x = 86f + 300f * it / 10f; Offset(x, carretera(x) - 0.6f - 0.4f * it / 10f) } + (10 downTo 0).map { val x = 86f + 300f * it / 10f; Offset(x, carretera(x) + 0.6f + 0.6f * it / 10f) })
        drawPath(franja, l.tono(lerp(C.LAMINA_OSC, C.TIERRA, 0.4f), 0.6f))
        var x = 96f + az.entre(0f, 8f)
        while (x < 380f) {
            // El tamaño, por lo cerca, algo crecido para que se lean (son cascos de coche, no puntos).
            val y = carretera(x) + az.entre(-0.4f, 0.5f); val k = (0.55f + (y - 110f) * 0.11f) * 1.35f
            val largo = az.entre(3.6f, 5.2f) * k; val alto = az.entre(0.9f, 1.4f) * k
            val oxido = lerp(lerp(C.OXIDO, C.LAMINA_OSC, az.entre(0.35f, 0.8f)), C.TIERRA, 0.2f)
            // La sombra en el asfalto, hacia el lado contrario del sol.
            if (v.r.fuerza > 0.05f) drawOval(Color(0xFF2A2630).copy(alpha = 0.45f * v.r.fuerza), Offset(x - largo * 0.05f + v.r.ax * 1.2f, y - alto * 0.15f), Size(largo * 1.2f, alto * 0.55f))
            // El casco: una caja baja y torcida, con el techo hundido y la cabina corrida, cada uno distinto; a veces volcado.
            val volcado = az.real() < 0.18f; val hundido = az.entre(0.15f, 0.45f); val cabina = az.entre(0.2f, 0.45f)
            val casco = Path().apply {
                moveTo(x, y); lineTo(x + largo * 0.04f, y - alto * 0.6f)
                if (volcado) lineTo(x + largo * 0.9f, y - alto * 0.75f)
                else {
                    lineTo(x + largo * cabina, y - alto * 0.65f); lineTo(x + largo * (cabina + 0.08f), y - alto)
                    lineTo(x + largo * (cabina + 0.22f), y - alto * (1f - hundido * 0.4f)); lineTo(x + largo * (cabina + 0.36f), y - alto * 0.95f)
                    lineTo(x + largo * (cabina + 0.45f), y - alto * 0.6f); lineTo(x + largo * 0.96f, y - alto * 0.5f)
                }
                lineTo(x + largo, y); close()
            }
            drawPath(casco, l.tono(oxido, 0.4f))
            drawLine(l.tono(lerp(oxido, C.NEGRA, 0.5f), 0.55f), Offset(x + largo * 0.05f, y - alto * 0.12f), Offset(x + largo * 0.95f, y - alto * 0.1f), (0.3f * k).coerceAtLeast(0.3f))
            // El techo, que recoge la luz (y la luna).
            val filo = if (v.sol.luna) C.LUNA else lerp(C.LAMINA, C.CAL, 0.3f)
            if (!volcado) drawLine(l.tono(filo, 0.4f).copy(alpha = 0.5f + 0.35f * v.r.fuerza), Offset(x + largo * (cabina + 0.08f), y - alto), Offset(x + largo * (cabina + 0.34f), y - alto * 0.96f), 0.55f)
            // Los huecos de las ventanillas, oscuros: por ellos se lee que es un coche y no una piedra.
            if (!volcado) drawLine(l.tono(C.NEGRA, 0.4f).copy(alpha = 0.7f), Offset(x + largo * (cabina + 0.1f), y - alto * 0.82f), Offset(x + largo * (cabina + 0.33f), y - alto * 0.8f), (0.25f * k).coerceAtLeast(0.35f))
            if (v.nieve > 0.3f) drawLine(l.tono(C.NIEVE, 0.4f), Offset(x + largo * 0.1f, y - alto * 0.85f), Offset(x + largo * 0.8f, y - alto * 0.8f), 0.7f)
            x += largo + az.entre(6f, 16f) + (if (az.real() < 0.35f) az.entre(12f, 34f) else 0f)
        }
    }

    /** La gasolinera sin techo: los postes y la viga donde estuvo el techo, la caseta, el surtidor sin forma. */
    private fun DrawScope.gasolinera(v: VistaColonos) {
        val c = v.l.tono(C.LAMINA_OSC, 0.5f); val y = carretera(205f) - 1.5f
        // Su sombra, tendida en la tierra.
        if (v.r.fuerza > 0.05f) drawOval(Color(0xFF2A2630).copy(alpha = 0.35f * v.r.fuerza), Offset(194f + v.r.ax * 3f, y - 1f), Size(32f, 2.6f))
        for (x in listOf(196f, 207f, 218f)) drawLine(c, Offset(x, y), Offset(x, y - 8.5f), 0.9f)
        drawLine(c, Offset(194f, y - 8.5f), Offset(208f, y - 8.9f), 1f)                         // la viga rota
        drawLine(c, Offset(208f, y - 8.9f), Offset(214f, y - 6.6f), 0.8f)                       // el trozo que cuelga
        drawRect(v.l.tono(lerp(C.CAL, C.LAMINA, 0.5f), 0.45f), Offset(220f, y - 6f), Size(9f, 6f))  // la caseta
        drawRect(v.l.tono(C.NEGRA, 0.45f), Offset(222f, y - 4.2f), Size(2.4f, 2.6f))             // su ventana sin vidrio
        drawRect(c, Offset(201f, y - 3.2f), Size(1.6f, 3.2f)); drawRect(c, Offset(211f, y - 2.8f), Size(1.4f, 2.8f))
    }

    /** La loma, «cada piedra con su sombra»: un lomo pardo con su lado de sombra, sus piedras y el resplandor de la raya de noche. */
    private fun DrawScope.loma(v: VistaColonos, c: Color) {
        val l = v.l
        drawPath(loma(), l.tono(lerp(c, C.TIERRA, 0.3f), 0.7f))
        val sombra = poligono((0..8).map { i -> val x = 134f + 46f * i / 8f; Offset(x, lomaEn(x)) } + listOf(Offset(180f, H + 1f), Offset(134f, H + 1f)))
        drawPath(sombra, l.tono(lerp(c, C.SOMBRA, 0.35f), 0.7f).copy(alpha = 0.5f))
        val az = SitioColonos.fijo("loma")
        repeat(16) { val x = az.entre(95f, 172f); val y = az.entre(lomaEn(x) + 1f, H); drawCircle(l.tono(C.PIEDRA, 0.7f), 0.45f, Offset(x, y)) }
    }

    /** Con el encierro, el llano «no existe»: blanco y viento, con las rayas de la nieve que corre. */
    private fun DrawScope.viento(v: VistaColonos) {
        val az = SitioColonos.fijo("viento"); val c = v.l.tono(C.NIEVE_SOMBRA, 0.4f)
        repeat(30) { val y = az.entre(H + 2f, 150f); val x = az.entre(0f, ANCHO); drawLine(c.copy(alpha = 0.4f), Offset(x, y), Offset(x + az.entre(8f, 30f), y - 0.4f), 0.5f) }
    }

    /**
     * Los fuegos de fuera: los hilos de humo de los saqueadores en la carretera y en la loma (de día) y su collar de
     * hogueras (de noche, «una a una, como un collar alrededor del cuello»); el humo de saqueadores de 2028; los tres hilos
     * de humo de los extraños en la loma.
     */
    private fun DrawScope.hogueras(v: VistaColonos) {
        val sitios = when {
            v.asedio -> listOf(100f, 128f, 150f, 236f, 262f, 290f, 318f, 345f, 370f)
            Senal.TRES_HUMOS_EN_LA_LOMA in v.senales -> listOf(118f, 126f, 135f)
            else -> listOf(300f, 330f)
        }
        for ((i, x) in sitios.withIndex()) {
            val y = if (x in 95f..175f) lomaEn(x) + 1.5f else carretera(x) + 0.5f
            if (v.noche > 0.4f && Senal.TRES_HUMOS_EN_LA_LOMA !in v.senales) {
                drawCircle(Color(0xFFFFB050), 0.9f, Offset(x, y - 0.6f))
                resplandor(Offset(x, y - 1f), 6f, 0.6f * v.noche, Color(0xFFFF8A3A))
            } else {
                // Los hilos de humo de día: delgados, altos y tumbados por el viento, con la brasa al pie.
                humo(v.l, Offset(x, y), 34f + 8f * (i % 3), 4.5f, 0f, viento = 0.55f, oscuro = 0.6f, lejos = 0.45f, semilla = i, bocanadas = 6, fuerza = 0.9f)
                drawCircle(v.l.tono(Color(0xFFE07A3A), 0.4f), 0.55f, Offset(x, y - 0.4f))
            }
        }
    }

    // ---------------------------------------------------------------- El arroyo y la torre

    /**
     * El arroyo detrás del muro del norte: un trozo de agua que brilla entre sauces bajos (crecido y turbio en primavera,
     * bajo en verano, con hielo en las orillas en invierno), los barriles blancos de los filtros junto a la orilla y la torre
     * del agua. Lo de abajo lo tapa el muro.
     */
    fun DrawScope.arroyo(v: VistaColonos) {
        val l = v.l; val crecido = EscenaColonos.mesDia(v.m) in "03-15".."05-20"
        val agua = when { v.nieve > 0.5f || v.encierro -> lerp(C.AGUA, C.NIEVE, 0.5f); crecido -> lerp(C.AGUA, C.BARRO, 0.45f); else -> C.AGUA }
        val ancho = if (crecido) 1.6f else 1f
        val cinta = poligono((0..12).map { i -> val x = 110f + 160f * i / 12f; Offset(x, arroyo(x) - 0.8f * ancho * (1.4f - i / 12f)) } + (12 downTo 0).map { i -> val x = 110f + 160f * i / 12f; Offset(x, arroyo(x) + 1.2f * ancho * (1.4f - i / 12f)) })
        drawPath(cinta, l.tono(agua, 0.55f))
        // El brillo del cielo en el agua (o de la luna).
        val brillo = if (v.sol.luna) C.LUNA else lerp(l.alto, Color.White, 0.5f)
        drawLine(l.tono(brillo, 0.4f).copy(alpha = 0.5f + 0.3f * v.r.fuerza), Offset(180f, arroyo(180f) - 0.3f), Offset(232f, arroyo(232f) - 0.3f), 0.6f)
        sauces(v)
        barriles(v)
        torre(v)
    }

    /** Los sauces bajos del arroyo: copas redondas de gris verde, cada una con su lado de luz; en invierno, ramas peladas. */
    private fun DrawScope.sauces(v: VistaColonos) {
        val az = SitioColonos.fijo("sauces"); val l = v.l
        val hoja = when (v.m.ficha.estacion) { Estacion.INVIERNO -> null; Estacion.OTONO -> lerp(C.SAUCE, C.ESPIGA, 0.45f); else -> C.SAUCE }
        var x = 92f
        while (x < 268f) {
            val y = arroyo(x) + 1f; val s = 0.5f + (y - H) * 0.035f
            val alto = az.entre(6f, 11f) * s; val ancho = az.entre(7f, 12f) * s
            if (hoja == null) {
                val c = l.tono(lerp(C.TABLA_OSC, C.OXIDO, 0.2f), 0.55f)
                for (r in 0 until 5) drawLine(c, Offset(x, y), Offset(x + az.entre(-ancho, ancho) * 0.5f, y - alto * az.entre(0.6f, 1f)), 0.4f)
                if (v.nieve > 0.3f) mancha(Offset(x, y - alto * 0.4f), ancho * 0.5f, alto * 0.25f, l.tono(C.NIEVE_SOMBRA, 0.5f), 0.4f)
            } else {
                val forma = TrazosValle.blando(Offset(x, y - alto * 0.55f), ancho * 0.5f, alto * 0.5f, az, 9, 0.2f)
                drawPath(forma, l.tono(hoja, 0.55f))
                val luz = if (v.sol.dir.x > 0f) 1f else -1f
                drawPath(TrazosValle.blando(Offset(x + luz * ancho * 0.15f, y - alto * 0.62f), ancho * 0.3f, alto * 0.3f, az, 7, 0.2f), v.p.por(hoja, 0.7f, 0.55f).copy(alpha = 0.7f))
            }
            x += az.entre(6f, 14f)
        }
    }

    /** Los barriles blancos de los filtros, en fila junto a la orilla (el día de los filtros, abiertos, con los costales). */
    private fun DrawScope.barriles(v: VistaColonos) {
        val l = v.l; val abiertos = Senal.COSTALES_EN_LA_ORILLA in v.senales
        for (i in 0 until 5) {
            val x = 150f + i * 4.6f; val y = arroyo(x) - 0.5f
            val c = v.p.por(C.CAL, if (v.sol.dir.x > 0f) 0.3f else 0.6f, 0.45f)
            drawRect(c, Offset(x - 1.4f, y - 3.6f), Size(2.8f, 3.6f))
            drawLine(l.tono(C.LAMINA_OSC, 0.5f).copy(alpha = 0.5f), Offset(x - 1.4f, y - 1.8f), Offset(x + 1.4f, y - 1.8f), 0.3f)
            if (abiertos) drawOval(l.tono(C.NEGRA, 0.5f), Offset(x - 1.3f, y - 4.1f), Size(2.6f, 1f))
        }
        if (abiertos) for (i in 0 until 4) drawOval(v.p.por(C.GACETA, 0.4f, 0.45f), Offset(176f + i * 2.6f, arroyo(178f) - 2.4f - (i % 2) * 1.2f), Size(2.8f, 1.8f))
    }

    /**
     * La torre del agua: «un tanque viejo sobre cuatro postes, pintado con cal, del que baja un tubo hasta los filtros», con
     * la bomba de viento (su rueda gira en la parte viva). A medio levantar en 2028: los postes a la altura de la obra, el
     * andamio y el tanque todavía en el suelo, sin encalar.
     */
    private fun DrawScope.torre(v: VistaColonos) {
        val t = SitioColonos.TORRE; val k = SitioColonos.k(t.x, t.z); val g = SitioColonos.suelo(t.x, t.z)
        fun q(dx: Float, y: Float, dz: Float) = SitioColonos.p(t.x + dx, g + y, t.z + dz)
        val lejos = SitioColonos.lejos(t.x, t.z)
        val madera = { tt: Float -> v.p.por(C.TABLA, tt, lejos) }
        when (v.torre) {
            EscenaColonos.Torre.NADA -> return
            EscenaColonos.Torre.A_MEDIO -> {
                val alto = 1.5f + 7.5f * EscenaColonos.obraDeLaTorre(v.m)
                for ((dx, dz) in listOf(-1f to -1f, 1f to -1f, -1f to 1f, 1f to 1f)) drawLine(madera(if (dx > 0f) -0.4f else 0.3f), q(dx, 0f, dz), q(dx * 0.85f, alto, dz * 0.85f), (0.14f * k).coerceAtLeast(0.6f))
                for (y in listOf(alto * 0.4f, alto * 0.8f)) drawLine(madera(0f), q(-1f, y, -1f), q(1f, y + 0.6f, -1f), 0.5f)
                drawLine(madera(0.2f), q(-1.4f, alto, -1f), q(1.4f, alto, -1f), 0.6f)                // el andamio de arriba
            }
            EscenaColonos.Torre.TERMINADA -> {
                val alto = SitioColonos.TORRE_ALTO - 2.2f
                for ((dx, dz) in listOf(-1f to -1f, 1f to -1f, -1f to 1f, 1f to 1f)) drawLine(madera(if (dx > 0f) -0.4f else 0.3f), q(dx, 0f, dz), q(dx * 0.75f, alto, dz * 0.75f), (0.15f * k).coerceAtLeast(0.7f))
                for (y in listOf(2.5f, 5.2f)) { drawLine(madera(0f), q(-0.95f, y, -0.95f), q(0.9f, y + 1.8f, -0.9f), 0.5f); drawLine(madera(0f), q(0.95f, y, -0.95f), q(-0.9f, y + 1.8f, -0.9f), 0.5f) }
                // El tubo que baja a los filtros, por el lado del norte.
                drawLine(v.p.por(C.LAMINA, 0f, lejos), q(-0.5f, alto, 0.6f), q(-0.7f, 0f, 1.2f), 0.7f)
                // El tanque encalado: un cilindro con su lado de luz y su lado de sombra.
                val a = q(-1.3f, alto, 0f); val b = q(1.3f, alto + 2.2f, 0f)
                val ancho = b.x - a.x
                val cal = if (Senal.TRAPO_EN_EL_TANQUE in v.senales) C.CAL else lerp(C.CAL, C.TIERRA, 0.12f)
                drawRect(Brush.horizontalGradient(listOf(v.p.por(cal, -0.6f, lejos), v.p.por(cal, 0.2f, lejos), v.p.por(cal, 0.9f, lejos), v.p.por(cal, 0.1f, lejos)), a.x, b.x), Offset(a.x, b.y), Size(ancho, a.y - b.y))
                drawOval(v.p.por(cal, 0.8f, lejos), Offset(a.x, b.y - ancho * 0.08f), Size(ancho, ancho * 0.16f))
                drawLine(v.p.por(C.OXIDO, 0f, lejos).copy(alpha = 0.6f), Offset(a.x + ancho * 0.3f, a.y - 1f), Offset(a.x + ancho * 0.3f, a.y - (a.y - b.y) * 0.5f), 0.6f)
                // La bomba de viento, arriba: el mástil, el eje y la cola (la rueda, en la parte viva).
                val eje = q(0f, alto + 3.6f, 0f)
                drawLine(madera(0.2f), Offset((a.x + b.x) / 2f, b.y), eje, 0.6f)
                drawLine(v.p.por(C.LAMINA, 0f, lejos), eje, eje + Offset(4f, 0.5f), 0.6f)
                drawPath(poligono(eje + Offset(3.2f, -1.2f), eje + Offset(5.2f, -1f), eje + Offset(5.2f, 1.6f), eje + Offset(3.2f, 1f)), v.p.por(C.LAMINA, 0.3f, lejos))
                if (Senal.TRAPO_EN_EL_TANQUE in v.senales) drawPath(poligono(Offset(b.x - 2f, b.y + 1f), Offset(b.x + 3f, b.y + 3f), Offset(b.x - 1.5f, b.y + 5f)), v.p.por(C.LADRILLO, 0.5f, lejos))
            }
        }
    }

    /** La rueda de la bomba de viento: casi siempre gira («casi siempre hay viento»). */
    fun DrawScope.rueda(v: VistaColonos, reloj: Float) {
        if (v.torre != EscenaColonos.Torre.TERMINADA) return
        val t = SitioColonos.TORRE; val g = SitioColonos.suelo(t.x, t.z)
        val eje = SitioColonos.p(t.x, g + SitioColonos.TORRE_ALTO - 2.2f + 3.6f, t.z)
        val giro = reloj * (if (v.clima == Clima.VIENTO || v.clima == Clima.TORMENTA) 6f else if (v.clima == Clima.DESPEJADO) 1.6f else 2.6f)
        val c = v.p.por(C.LAMINA, 0.2f, 0.3f)
        for (i in 0 until 10) {
            val a = giro + i * 0.628f
            drawLine(c, eje, eje + Offset(kotlin.math.cos(a) * 3.4f * 0.35f, kotlin.math.sin(a) * 3.4f), 0.55f)
        }
        drawCircle(c, 0.6f, eje)
    }

    /** La forma de la torre (para que la sombra de la tarde la cubra). */
    fun siluetaDeLaTorre(v: VistaColonos): Path {
        val t = SitioColonos.TORRE; val g = SitioColonos.suelo(t.x, t.z)
        fun q(dx: Float, y: Float, dz: Float) = SitioColonos.p(t.x + dx, g + y, t.z + dz)
        val terminada = v.torre == EscenaColonos.Torre.TERMINADA
        val alto = if (terminada) SitioColonos.TORRE_ALTO - 2.2f else 1.5f + 7.5f * EscenaColonos.obraDeLaTorre(v.m)
        val formas = ArrayList<Path>()
        for ((dx, dz) in listOf(-1f to -1f, 1f to -1f, -1f to 1f, 1f to 1f)) {
            val a = q(dx, 0f, dz); val b = q(dx * 0.8f, alto, dz * 0.8f)
            formas += poligono(a + Offset(-0.7f, 0f), a + Offset(0.7f, 0f), b + Offset(0.7f, 0f), b + Offset(-0.7f, 0f))
        }
        if (terminada) { val a = q(-1.3f, alto, 0f); val b = q(1.3f, alto + 2.2f, 0f); formas += poligono(Offset(a.x, a.y), Offset(b.x, a.y), Offset(b.x, b.y - 1.5f), Offset(a.x, b.y - 1.5f)) }
        return union(formas)
    }
}
