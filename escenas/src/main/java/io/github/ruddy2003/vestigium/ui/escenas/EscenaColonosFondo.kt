package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraColonos.H
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Luces
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.astros
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.cielo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.curva
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.monte
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.nube
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.nubes
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.perfil
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.resplandor
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.Estacion
import io.github.ruddy2003.vestigium.vidas.Semilla

/**
 * Lo que se ve por encima del muro (S21): el cielo grande con **cúmulos con volumen** (las nubes de la biblioteca, sin
 * cambiarlas), y **el llano en tres capas** que se aclaran y se enfrían con la distancia. Lejos, la raya y **la loma**; en
 * medio, unas lomitas y **la gasolinera sin techo**; cerca, **la carretera vieja con sus coches oxidados en fila** y los
 * postes de cercas que ya no cercan nada. A la izquierda, los sauces bajos del arroyo, que se van con él hacia el este.
 */
internal object FondoColonos {
    private val C = ColorColonos

    /** La fila del lienzo del llano a [d] metros. */
    fun yLlano(d: Float): Float = H + CamaraColonos.F * (CamaraColonos.OJO - CamaraColonos.LLANO) / d

    /** Hasta dónde llega el llano por abajo (lo que se ve por el hueco del muro y por lo quemado). */
    const val LLANO_HASTA = 182f

    /** La carretera vieja, a unos 56 m, un poco más cerca por la derecha. */
    fun carretera(x: Float): Float = yLlano(56f) + 0.018f * (x - 190f)

    // ---------------------------------------------------------------- El cielo

    fun DrawScope.cielo(v: MiradaColonos) {
        val l = v.cielo; val semilla = v.m.semilla("cielo")
        cielo(l, H, semilla)
        // A mediodía claro, el azul de arriba más hondo («un azul tan grande que marea»); el de la raya sigue pálido.
        val mediodia = if (v.sol.luna) 0f else ((v.sol.dir.y - 0.6f) / 0.25f).coerceIn(0f, 1f) * v.sol.fuerza
        if (mediodia > 0.02f) drawRect(Brush.verticalGradient(0f to Color(0xFF3A68B4).copy(alpha = 0.42f * mediodia), 0.55f to Color(0xFF5A86C4).copy(alpha = 0.12f * mediodia), 1f to Color.Transparent, startY = 0f, endY = H * 0.8f), Offset.Zero, Size(ANCHO, H * 0.8f))
        astros(l, H, semilla)
        when (v.clima) {
            Clima.DESPEJADO -> cumulos(l, Azar(Semilla.de(semilla, "cumulos")), 0f, v.noche)
            Clima.NUBES -> cumulos(l, Azar(Semilla.de(semilla, "cumulos")), 0.3f, v.noche, muchos = true)
            Clima.VIENTO, Clima.LLUVIA, Clima.TORMENTA, Clima.NIEVE, Clima.NIEBLA, Clima.SIN_CLIMA -> nubes(l, H, v.clima, semilla)
            Clima.POLVO -> drawRect(Brush.verticalGradient(0f to Color.Transparent, 0.6f to Color(0xFFB08A5C).copy(alpha = 0.45f), 1f to Color(0xFFA88456).copy(alpha = 0.7f), startY = 30f, endY = H + 4f), Offset(0f, 30f), Size(ANCHO, H - 26f))
        }
    }

    /**
     * Los cúmulos del llano: una fila de chicos sobre la raya (lejos, fundidos con la calima), unos medianos a media altura
     * y uno o dos grandes arriba, cada día otros. Con [muchos] (nublado), más y más cargados. De noche, menos.
     */
    private fun DrawScope.cumulos(l: Luces, az: Azar, carga: Float, noche: Float, muchos: Boolean = false) {
        val pocos = noche > 0.5f
        val filas = if (pocos) 3 else if (muchos) 9 else 6 + az.entero(3)
        repeat(filas) { nube(l, az.entre(-20f, ANCHO), H * az.entre(0.84f, 0.93f), az.entre(13f, 24f), az, carga, 0.9f) }
        repeat(if (pocos) 1 else if (muchos) 4 else 2 + az.entero(2)) { nube(l, az.entre(-30f, ANCHO - 30f), H * az.entre(0.6f, 0.74f), az.entre(28f, 46f), az, carga, 0.55f) }
        repeat(if (pocos) 0 else if (muchos) 3 else 1 + az.entero(2)) { nube(l, az.entre(10f, ANCHO - 110f), H * az.entre(0.3f, 0.48f), az.entre(62f, 96f), az, carga * 1.2f, 0.22f) }
    }

    // ---------------------------------------------------------------- El llano

    /** El color del llano según la estación y el tiempo: rubio en verano, «pelado y gris» en invierno, barro rojo con lluvia. */
    fun colorDelLlano(v: MiradaColonos): Color {
        val base = when (v.m.ficha.estacion) {
            Estacion.PRIMAVERA -> lerp(C.HIERBA, C.MAIZ, 0.3f)
            Estacion.VERANO -> lerp(lerp(C.HIERBA, C.MAIZ, 0.35f), C.ESPIGA, 0.32f)
            Estacion.OTONO -> lerp(lerp(C.HIERBA, C.ESPIGA, 0.3f), C.TIERRA, 0.35f)
            Estacion.INVIERNO, Estacion.SECAS, Estacion.LLUVIAS, Estacion.INUNDACION, Estacion.SIEMBRA, Estacion.COSECHA, Estacion.NINGUNA -> lerp(C.TIERRA, C.LAMINA, 0.4f)
        }
        val tiempo = when (v.clima) {
            Clima.LLUVIA, Clima.TORMENTA -> lerp(base, C.BARRO, 0.45f)
            Clima.NUBES -> lerp(base, C.LAMINA, 0.3f)
            Clima.POLVO -> lerp(base, Color(0xFFB89466), 0.5f)
            Clima.DESPEJADO, Clima.VIENTO, Clima.NIEBLA, Clima.NIEVE, Clima.SIN_CLIMA -> base
        }
        return lerp(tiempo, C.NIEVE, if (v.encierro) 1f else (v.nieve * 1.2f).coerceAtMost(0.92f))
    }

    /**
     * El llano, en tres capas con su borde propio: lejos, la raya azulada y la loma; en medio, las lomitas pálidas con la
     * gasolinera; cerca, la hierba con la carretera, los coches y los postes, hasta el pie del muro.
     */
    fun DrawScope.llano(v: MiradaColonos) {
        val l = v.l; val c = colorDelLlano(v)
        val fijo = Azar(Semilla.de("colonos", "llano"))
        val frio = lerp(v.cielo.bajo, v.cielo.medio, 0.35f)
        val lejano = lerp(l.tono(c, 0.95f), frio, 0.42f * v.dia + 0.1f)
        val medio = lerp(l.tono(c, 0.62f), frio, 0.16f * v.dia)
        val cerca = l.tono(c, 0.3f)
        val pie = l.tono(lerp(c, C.NEGRA, 0.16f), 0.12f)
        // La capa cercana, hasta el pie del muro: más honda abajo.
        drawRect(Brush.verticalGradient(0f to cerca, 0.45f to lerp(cerca, pie, 0.5f), 1f to pie, startY = 112f, endY = LLANO_HASTA), Offset(0f, 110f), Size(ANCHO, LLANO_HASTA - 110f))
        // La de en medio: lomitas bajas, con el borde de abajo fundido en la cercana.
        val lomitas = perfil(fijo, -10f, ANCHO + 10f, yLlano(150f) + 1.5f, 3.2f, 0.3f, 26)
        drawPath(curva(lomitas, yLlano(70f)), Brush.verticalGradient(0f to medio, 0.7f to lerp(medio, cerca, 0.45f), 1f to cerca, startY = yLlano(150f) - 2f, endY = yLlano(70f)))
        // La lejana: la raya y la loma, azuladas.
        drawRect(Brush.verticalGradient(0f to lejano, 1f to lerp(lejano, medio, 0.5f), startY = H - 0.5f, endY = yLlano(260f)), Offset(0f, H - 0.5f), Size(ANCHO, yLlano(260f) - H + 0.5f))
        loma(v, lejano)
        gasolinera(v, medio)
        // La hierba: trazos tendidos cada vez más grandes hacia el muro.
        val az = Azar(Semilla.de("colonos", "hierba"))
        repeat(70) {
            val y = az.entre(yLlano(120f), LLANO_HASTA); val k = ((y - H) / 40f).coerceIn(0.1f, 2f)
            mancha(Offset(az.entre(0f, ANCHO), y), az.entre(6f, 16f) * k, az.entre(0.5f, 1.1f) * k, if (az.real() > 0.5f) l.tono(lerp(c, C.ESPIGA, 0.3f), 0.3f) else l.tono(lerp(c, C.NEGRA, 0.2f), 0.3f), 0.3f)
        }
        carretera(v)
        postes(v)
        if (v.noche > 0.05f) {
            // «Fuera de su luz, el llano se pone negro de golpe»: lo cercano se hunde; la raya guarda la luz de la luna.
            drawRect(Brush.verticalGradient(0f to Color.Transparent, 0.3f to Color(0xFF101626).copy(alpha = 0.35f * v.noche), 1f to Color(0xFF0C101C).copy(alpha = 0.55f * v.noche), startY = H + 2f, endY = LLANO_HASTA), Offset(0f, H + 2f), Size(ANCHO, LLANO_HASTA - H - 2f))
        }
    }

    /** La loma: un lomo largo y bajo sobre la raya, a la derecha del centro **[Aproximación]** (algo más alta de lo que sería). */
    private fun DrawScope.loma(v: MiradaColonos, lejano: Color) {
        val az = Azar(Semilla.de("colonos", "loma"))
        val cresta = perfil(az, 150f, 345f, H + 1f, 13f, 0.25f, 18, isla = true)
        monte(v.l, cresta, H + 2f, lerp(lerp(C.HIERBA, C.AZUL, 0.35f), C.LAMINA, 0.3f), 0.72f)
        // Su pie se funde con la raya.
        drawRect(Brush.verticalGradient(listOf(lejano.copy(alpha = 0f), lejano), H - 3f, H + 2f), Offset(150f, H - 3f), Size(195f, 5f))
        if (v.asedio) for (x in listOf(205f, 268f, 300f)) resplandor(Offset(x, H - 6f), 9f, 0.5f * v.noche, C.LUMBRE)
    }

    /** La gasolinera sin techo, a unos 150 m, a la izquierda: los postes del cobertizo y el cuarto de la tienda **[Aproximación]** (al doble). */
    private fun DrawScope.gasolinera(v: MiradaColonos, medio: Color) {
        val l = v.l; val y = yLlano(150f) + 0.5f
        val cuarto = l.tono(lerp(C.CAL, C.LAMINA, 0.4f), 0.66f); val sombra = l.tono(lerp(C.LAMINA, C.NEGRA, 0.35f), 0.66f)
        drawRect(cuarto, Offset(84f, y - 6.5f), Size(9f, 6.5f))
        drawRect(sombra, Offset(93f, y - 6.2f), Size(3.2f, 6.2f))
        drawRect(lerp(sombra, medio, 0.3f), Offset(88f, y - 4f), Size(2f, 3.6f))                    // la puerta, en sombra
        // Los postes del cobertizo, sin techo: solo la viga torcida.
        val poste = l.tono(lerp(C.LAMINA, C.NEGRA, 0.2f), 0.66f)
        for (x in listOf(99f, 106f, 113f)) drawRect(poste, Offset(x, y - 8f), Size(1.1f, 8f))
        drawLine(poste, Offset(98.5f, y - 8.2f), Offset(114f, y - 7.2f), 1.1f)
    }

    /**
     * La carretera vieja, de punta a punta, con sus coches oxidados en fila: cada uno un volumen bajo (el techo con luz, el
     * costado en sombra), cada vez más chicos hacia la izquierda, donde la carretera se aleja un poco.
     */
    private fun DrawScope.carretera(v: MiradaColonos) {
        val l = v.l
        val asfalto = l.tono(lerp(C.LAMINA, C.TIERRA, 0.3f), 0.42f)
        val camino = Path().apply { moveTo(0f, carretera(0f) - 1.4f); lineTo(ANCHO, carretera(ANCHO) - 1.8f); lineTo(ANCHO, carretera(ANCHO) + 1.6f); lineTo(0f, carretera(0f) + 1.2f); close() }
        drawPath(camino, asfalto)
        val az = Azar(Semilla.de("colonos", "coches"))
        var x = -6f
        var i = 0
        while (x < ANCHO) {
            val largo = az.entre(13f, 18f) * (0.85f + 0.3f * x / ANCHO); val alto = largo * az.entre(0.32f, 0.38f)
            val y = carretera(x + largo / 2f) + 0.8f
            val tinte = listOf(lerp(C.OXIDO, C.LAMINA, 0.35f), lerp(C.OXIDO, C.NEGRA, 0.35f), lerp(C.LAMINA, C.OXIDO, 0.4f), lerp(C.AZUL, C.OXIDO, 0.5f))[i % 4]
            coche(v, Offset(x, y), largo, alto, tinte, az)
            x += largo + az.entre(12f, 38f); i++
        }
    }

    /** Un coche viejo: la caja baja con la cabina encima, el lado del sol más claro, las ventanas como huecos oscuros. */
    private fun DrawScope.coche(v: MiradaColonos, pie: Offset, largo: Float, alto: Float, tinte: Color, az: Azar) {
        val l = v.l; val lejos = 0.4f
        val luz = v.cara(tinte, V3(0f, 1f, 0f), lejos); val costado = v.cara(tinte, V3(0f, 0f, -1f), lejos); val oscuro = lerp(costado, C.NEGRA, 0.45f)
        val caja = alto * 0.55f; val cabina = alto - caja
        val c0 = pie.x + largo * az.entre(0.18f, 0.32f); val c1 = pie.x + largo * az.entre(0.62f, 0.78f)
        drawPath(poligono(Offset(pie.x, pie.y), Offset(pie.x + largo, pie.y), Offset(pie.x + largo, pie.y - caja * 0.9f), Offset(pie.x + largo * 0.96f, pie.y - caja), Offset(pie.x + 0.6f, pie.y - caja)), costado)
        drawPath(poligono(Offset(c0, pie.y - caja), Offset(c1 + 1f, pie.y - caja), Offset(c1 - 0.5f, pie.y - caja - cabina), Offset(c0 + 2f, pie.y - caja - cabina)), costado)
        drawLine(luz, Offset(c0 + 2f, pie.y - caja - cabina + 0.3f), Offset(c1 - 0.5f, pie.y - caja - cabina + 0.3f), 0.9f)       // el techo
        drawLine(luz, Offset(pie.x + 0.5f, pie.y - caja + 0.3f), Offset(pie.x + largo * 0.95f, pie.y - caja + 0.3f), 0.8f)
        drawRect(oscuro, Offset(c0 + 1.6f, pie.y - caja - cabina * 0.78f), Size((c1 - c0) - 2.8f, cabina * 0.5f))        // las ventanas
        drawRect(lerp(oscuro, C.NEGRA, 0.4f), Offset(pie.x + 1f, pie.y - 0.6f), Size(largo - 2f, 0.9f))                   // su sombra al pie
        if (v.noche < 0.4f && az.real() < 0.5f) mancha(Offset(pie.x + largo * 0.5f, pie.y - caja * 0.5f), largo * 0.2f, caja * 0.3f, l.tono(C.OXIDO, 0.3f), 0.5f)
    }

    /** Los postes de cercas viejas: filas cortas que se van, ladeados, sin alambre que se vea. */
    private fun DrawScope.postes(v: MiradaColonos) {
        val l = v.l; val az = Azar(Semilla.de("colonos", "postes"))
        val poste = l.tono(lerp(C.TABLA, C.NEGRA, 0.35f), 0.3f)
        repeat(3) { fila ->
            val d0 = az.entre(38f, 48f); val x0 = az.entre(20f, 340f); val paso = az.entre(14f, 22f)
            repeat(5) { j ->
                val d = d0 + j * az.entre(8f, 14f) * (if (fila == 1) 1f else 0.6f)
                val y = yLlano(d); val k = CamaraColonos.F / d
                val x = x0 + j * paso * (if (fila == 2) -0.6f else 0.4f)
                drawLine(poste, Offset(x, y), Offset(x + az.entre(-0.4f, 0.4f) * k * 0.1f, y - 1.2f * k), (0.1f * k).coerceIn(0.6f, 1.4f))
            }
        }
    }

    // ---------------------------------------------------------------- Los sauces del arroyo

    /**
     * Los sauces bajos del arroyo, que corre pegado al lado norte del pueblo y sigue hacia el este fuera del muro: una
     * franja verde gris que asoma tras el muro a la izquierda y se va achicando hacia el centro, como el arroyo.
     */
    fun DrawScope.sauces(v: MiradaColonos) {
        val l = v.l; val az = Azar(Semilla.de("colonos", "sauces"))
        val hoja = when (v.m.ficha.estacion) {
            Estacion.INVIERNO -> lerp(C.SAUCE, C.TABLA, 0.6f)
            Estacion.OTONO -> lerp(C.SAUCE, C.ESPIGA, 0.4f)
            Estacion.PRIMAVERA, Estacion.VERANO, Estacion.SECAS, Estacion.LLUVIAS, Estacion.INUNDACION, Estacion.SIEMBRA, Estacion.COSECHA, Estacion.NINGUNA -> C.SAUCE
        }.let { lerp(it, C.NIEVE, if (v.encierro) 0.8f else v.nieve * 0.5f) }
        // De lejos a cerca: cada copa, una masa con su lado de luz arriba y su sombra abajo.
        for (i in 0 until 16) {
            val d = 150f - i * 8.4f
            val x = CamaraColonos.CX + CamaraColonos.F * (-12.5f + az.entre(-1.5f, 1.5f)) / d
            val k = CamaraColonos.F / d; val lejos = (d / 200f).coerceIn(0f, 0.85f)
            val base = yLlano(d); val alto = az.entre(2.6f, 3.6f) * k; val ancho = az.entre(3f, 4.6f) * k
            val propio = v.cara(hoja, V3(0f, 0.6f, -0.8f), lejos); val luz = v.cara(hoja, V3(0f, 1f, 0f), lejos)
            val copa = Path().apply {
                moveTo(x - ancho / 2f, base)
                cubicTo(x - ancho * 0.6f, base - alto * 0.6f, x - ancho * 0.25f, base - alto, x + ancho * 0.05f, base - alto * 0.98f)
                cubicTo(x + ancho * 0.4f, base - alto * 0.95f, x + ancho * 0.62f, base - alto * 0.4f, x + ancho / 2f, base)
                close()
            }
            drawPath(copa, Brush.verticalGradient(0f to luz, 0.45f to propio, 1f to lerp(propio, C.NEGRA, 0.25f), startY = base - alto, endY = base))
        }
    }
}
