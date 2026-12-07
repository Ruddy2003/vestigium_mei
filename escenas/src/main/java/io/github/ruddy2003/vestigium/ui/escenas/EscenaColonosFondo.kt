package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraColonos.H
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Luces
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.astros
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.cielo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.curva
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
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
 * Lo que se ve por encima del muro (S21b): el cielo grande con **cúmulos con volumen** (las nubes de la biblioteca, sin
 * cambiarlas), y **el llano en tres capas** que se aclaran y se enfrían con la distancia: lejos, **la loma** y una sierra
 * azul; en medio, **la carretera vieja con sus coches oxidados en fila** y **la gasolinera sin techo**; cerca, el pasto y
 * los postes de una cerca que ya no cerca nada.
 */
internal object FondoColonos {
    private val C = ColorColonos

    /** La fila del lienzo del llano a [d] metros. */
    fun yLlano(d: Float): Float = H + CamaraColonos.F * (CamaraColonos.OJO - CamaraColonos.LLANO) / d

    /** Hasta dónde llega el llano por abajo (lo que se ve por el hueco del muro y por lo quemado). */
    const val LLANO_HASTA = 200f

    /** La carretera vieja, a unos 50 m, un poco más cerca por la izquierda. */
    fun carretera(x: Float): Float = yLlano(50f) + 0.016f * (190f - x)

    // ---------------------------------------------------------------- El cielo

    fun DrawScope.cielo(v: MiradaColonos) {
        val l = v.cielo; val semilla = v.m.semilla("cielo")
        cielo(l, H, semilla)
        // A mediodía claro, el azul de arriba más hondo («un azul tan grande que marea»); el de la raya sigue pálido.
        val mediodia = if (v.sol.luna) 0f else ((v.sol.dir.y - 0.6f) / 0.25f).coerceIn(0f, 1f) * v.sol.fuerza
        if (mediodia > 0.02f) drawRect(Brush.verticalGradient(0f to Color(0xFF3A68B4).copy(alpha = 0.42f * mediodia), 0.55f to Color(0xFF5A86C4).copy(alpha = 0.12f * mediodia), 1f to Color.Transparent, startY = 0f, endY = H * 0.8f), Offset.Zero, Size(ANCHO, H * 0.8f))
        // El crepúsculo del llano, menos violeta: la franja de la raya se apaga hacia un gris tibio, sin rosa.
        val crepusculo = (1f - kotlin.math.abs(v.noche - 0.65f) / 0.45f).coerceIn(0f, 1f) * (1f - v.l.nublado)
        if (crepusculo > 0.02f) drawRect(Brush.verticalGradient(0f to Color.Transparent, 0.55f to Color(0xFF6E746C).copy(alpha = 0.35f * crepusculo), 1f to Color(0xFF7A8076).copy(alpha = 0.55f * crepusculo), startY = H * 0.45f, endY = H), Offset(0f, H * 0.45f), Size(ANCHO, H * 0.55f))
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
     * El llano, en tres capas con forma (S21b), que se aclaran y se enfrían con la distancia. **Cerca**, el pasto y el
     * rastrojo, ocre verdoso, con una cerca vieja de postes y alambre caído; **en medio**, la carretera vieja como una
     * línea clara que cruza de punta a punta, con su fila de coches oxidados (cada uno con su sombra) y la gasolinera sin
     * techo; **lejos**, la loma con su lado de sombra y, detrás, una sierra más azul. Por la tarde, con el sol bajo detrás,
     * el llano se apaga (el muro, dorado, se le recorta encima).
     */
    fun DrawScope.llano(v: MiradaColonos) {
        val l = v.l; val c = colorDelLlano(v)
        val frio = lerp(v.cielo.bajo, v.cielo.medio, 0.35f)
        val lejano = lerp(l.tono(c, 0.95f), frio, 0.45f * v.dia + 0.1f)
        val medio = lerp(l.tono(lerp(c, C.ESPIGA, 0.2f), 0.6f), frio, 0.2f * v.dia)
        val cerca = l.tono(lerp(c, C.HIERBA, 0.25f), 0.3f)
        val pie = l.tono(lerp(lerp(c, C.HIERBA, 0.3f), C.NEGRA, 0.22f), 0.12f)
        val camino = carretera(0f)
        // Cerca: del camino al pie del muro, más honda abajo.
        drawRect(Brush.verticalGradient(0f to lerp(cerca, medio, 0.3f), 0.25f to cerca, 1f to pie, startY = camino - 6f, endY = LLANO_HASTA), Offset(0f, camino - 8f), Size(ANCHO, LLANO_HASTA - camino + 8f))
        // En medio: de la raya al camino.
        drawRect(Brush.verticalGradient(0f to lerp(medio, lejano, 0.5f), 1f to medio, startY = yLlano(260f), endY = camino), Offset(0f, H + 2f), Size(ANCHO, camino - H - 2f))
        // Lejos: la raya, la sierra azul y la loma.
        drawRect(Brush.verticalGradient(0f to lejano, 1f to lerp(lejano, medio, 0.35f), startY = H - 0.5f, endY = yLlano(200f)), Offset(0f, H - 0.5f), Size(ANCHO, yLlano(200f) - H + 0.5f))
        sierra(v, frio)
        loma(v, lejano)
        franjas(v, medio, cerca)
        gasolinera(v, medio)
        carretera(v, medio)
        cerca(v)
        if (v.noche > 0.05f) {
            // «Fuera de su luz, el llano se pone negro de golpe»: lo cercano se hunde; la raya guarda la luz de la luna.
            drawRect(Brush.verticalGradient(0f to Color.Transparent, 0.3f to Color(0xFF101626).copy(alpha = 0.4f * v.noche), 1f to Color(0xFF0C101C).copy(alpha = 0.6f * v.noche), startY = H + 2f, endY = LLANO_HASTA), Offset(0f, H + 2f), Size(ANCHO, LLANO_HASTA - H - 2f))
        }
        // Por la tarde, con el sol bajo a la espalda, el llano se apaga y se enfría un poco.
        val apagado = v.ocaso
        // Se oscurece multiplicando (guarda su color de tierra, no se vuelve un mar gris), menos en la raya, que guarda la calima.
        if (apagado > 0.02f) drawRect(Brush.verticalGradient(0f to Color(0xFFB8B0AC).copy(alpha = 0.6f * apagado), 0.22f to Color(0xFF746C70).copy(alpha = 0.95f * apagado), 1f to Color(0xFF686064).copy(alpha = 0.95f * apagado), startY = H, endY = LLANO_HASTA), Offset(0f, H - 1f), Size(ANCHO, LLANO_HASTA - H + 1f), blendMode = BlendMode.Multiply)
    }

    /** La sierra, lejísimos, detrás de todo: una franja de picos bajos, más azul y más pálida que la loma. */
    private fun DrawScope.sierra(v: MiradaColonos, frio: Color) {
        val az = Azar(Semilla.de("colonos", "sierra"))
        val cresta = perfil(az, -10f, ANCHO + 10f, H + 1f, 7f, 0.7f, 30)
        val azul = lerp(lerp(v.l.tono(lerp(C.AZUL, C.LAMINA, 0.35f), 1f), frio, 0.5f), v.cielo.bajo, 0.25f)
        drawPath(curva(cresta, H + 2f), azul)
    }

    /**
     * La loma: un lomo largo y bajo sobre la raya, a la derecha del centro **[Aproximación]** (algo más alta de lo que
     * sería), con su lado de luz y su lado de sombra según de dónde viene el sol.
     */
    private fun DrawScope.loma(v: MiradaColonos, lejano: Color) {
        val az = Azar(Semilla.de("colonos", "loma"))
        val cresta = perfil(az, 175f, 350f, H + 2.5f, 14f, 0.25f, 20, isla = true)
        val propio = lerp(lerp(C.HIERBA, C.AZUL, 0.32f), C.LAMINA, 0.25f)
        val luz = lerp(v.l.tono(propio, 0.82f), lejano, 0.25f)
        val sombra = lerp(luz, lerp(v.cielo.medio, Color(0xFF5A6488), 0.5f), 0.42f)
        val forma = curva(cresta, H + 3f)
        drawPath(forma, Brush.verticalGradient(listOf(lerp(luz, Color.White, 0.06f), luz, lerp(luz, lejano, 0.4f)), cresta.minOf { it.y }, H + 3f))
        // El lado de sombra: del lomo hacia el lado contrario al sol (con el sol arriba, apenas).
        val lado = if (v.sol.luna) 1f else if (v.sol.dir.x >= 0f) -1f else 1f
        val cuanto = if (v.sol.luna) 0.5f else (0.3f + 0.7f * kotlin.math.abs(v.sol.dir.x)).coerceIn(0f, 1f) * (0.4f + 0.6f * v.sol.fuerza)
        val cima = cresta.minBy { it.y }
        val flanco = if (lado < 0f) cresta.filter { it.x <= cima.x } else cresta.filter { it.x >= cima.x }
        val pieCima = Offset(cima.x + lado * 10f, H + 3f)
        val parte = if (lado < 0f) flanco + listOf(pieCima, Offset(flanco.first().x, H + 3f)) else listOf(Offset(flanco.last().x, H + 3f), pieCima) + flanco
        clipPath(forma) { drawPath(poligono(parte), sombra.copy(alpha = cuanto)) }
        // Su pie se funde con la raya.
        drawRect(Brush.verticalGradient(listOf(lejano.copy(alpha = 0f), lejano), H - 1f, H + 3f), Offset(170f, H - 1f), Size(185f, 4f))
        if (v.asedio) for (x in listOf(205f, 268f, 300f)) resplandor(Offset(x, H - 6f), 9f, 0.5f * v.noche, C.LUMBRE)
    }

    /** Las franjas del llano: pasto y rastrojo tendidos, cada vez más grandes hacia el muro. */
    private fun DrawScope.franjas(v: MiradaColonos, medio: Color, cerca: Color) {
        val l = v.l; val c = colorDelLlano(v); val az = Azar(Semilla.de("colonos", "hierba"))
        repeat(60) {
            val y = az.entre(yLlano(160f), LLANO_HASTA); val k = ((y - H) / 30f).coerceIn(0.1f, 2.2f)
            val tono = if (az.real() > 0.5f) l.tono(lerp(c, C.ESPIGA, 0.35f), 0.3f) else l.tono(lerp(c, C.NEGRA, 0.22f), 0.3f)
            mancha(Offset(az.entre(0f, ANCHO), y), az.entre(8f, 22f) * k, az.entre(0.4f, 0.9f) * k, lerp(tono, if (y < carretera(190f)) medio else cerca, 0.3f), 0.35f)
        }
    }

    /**
     * La gasolinera sin techo, a unos 95 m, a la derecha del centro **[Aproximación]** (al doble): el cuarto de la tienda,
     * los postes del cobertizo con la marquesina rota (un pedazo caído de lado) y el poste alto del letrero vacío.
     */
    private fun DrawScope.gasolinera(v: MiradaColonos, medio: Color) {
        val l = v.l; val y = yLlano(95f)
        val lejos = 0.62f
        val luz = l.tono(lerp(C.CAL, C.LAMINA, 0.4f), lejos); val sombra = l.tono(lerp(C.LAMINA, C.NEGRA, 0.4f), lejos)
        val poste = l.tono(lerp(C.LAMINA, C.NEGRA, 0.3f), lejos)
        // La tienda: un cubo con su cara de luz y su costado en sombra, y la puerta en sombra.
        val solDerecha = v.sol.dir.x >= 0f
        drawRect(if (solDerecha) sombra else luz, Offset(216f, y - 8f), Size(11f, 8f))
        drawRect(if (solDerecha) luz else sombra, Offset(227f, y - 7.6f), Size(4f, 7.6f))
        drawRect(lerp(sombra, Color.Black, 0.25f), Offset(220f, y - 5f), Size(2.4f, 5f))
        // Los postes del cobertizo y la marquesina: la mitad en su sitio, la otra caída hasta el suelo.
        for (x in listOf(236f, 246f, 256f)) drawRect(poste, Offset(x, y - 11f), Size(1.4f, 11f))
        drawPath(poligono(Offset(233f, y - 12f), Offset(249f, y - 12.6f), Offset(249f, y - 10.6f), Offset(233f, y - 10.2f)), lerp(luz, poste, 0.3f))
        drawPath(poligono(Offset(249f, y - 12.4f), Offset(251f, y - 12f), Offset(262f, y - 0.5f), Offset(259f, y - 0.2f)), lerp(sombra, poste, 0.3f))
        // El poste del letrero, alto, con su marco vacío.
        drawRect(poste, Offset(209f, y - 23f), Size(1.3f, 23f))
        drawPath(poligono(Offset(205.5f, y - 27f), Offset(213.5f, y - 27f), Offset(213.5f, y - 22.4f), Offset(205.5f, y - 22.4f)), poste, style = Stroke(1.1f))
        // Su sombra en el llano, hacia donde no está el sol.
        drawRect(lerp(medio, sombra, 0.4f), Offset(if (solDerecha) 205f else 228f, y - 0.6f), Size(26f, 1.4f))
    }

    /**
     * La carretera vieja, de punta a punta: una línea clara (la tierra suelta del asfalto roto), un poco más lejos a la
     * derecha, con sus coches oxidados en fila: cada uno un volumen bajo (el techo con luz, el costado del color del óxido,
     * las ventanas como huecos oscuros) con su sombra tendida en el llano.
     */
    private fun DrawScope.carretera(v: MiradaColonos, medio: Color) {
        val l = v.l
        val claro = lerp(l.tono(lerp(C.CAL, C.ESPIGA, 0.4f), 0.45f), Color.White, 0.08f)
        val camino = Path().apply { moveTo(-2f, carretera(-2f) - 1.6f); lineTo(ANCHO + 2f, carretera(ANCHO + 2f) - 1.3f); lineTo(ANCHO + 2f, carretera(ANCHO + 2f) + 1.3f); lineTo(-2f, carretera(-2f) + 1.9f); close() }
        drawPath(camino, lerp(claro, medio, 0.15f * v.noche))
        drawLine(lerp(claro, Color.White, 0.2f).copy(alpha = 0.7f * v.dia), Offset(-2f, carretera(-2f) - 1.6f), Offset(ANCHO + 2f, carretera(ANCHO + 2f) - 1.3f), 0.6f)
        val az = Azar(Semilla.de("colonos", "coches"))
        val tintes = listOf(lerp(C.OXIDO, C.LAMINA, 0.3f), lerp(C.AZUL, C.OXIDO, 0.45f), lerp(C.OXIDO, C.NEGRA, 0.3f), lerp(C.LAMINA, C.CAL, 0.3f), lerp(C.LADRILLO, C.OXIDO, 0.5f))
        var x = az.entre(4f, 20f); var i = 0
        while (x < ANCHO - 8f) {
            val largo = az.entre(21f, 27f) * (1.08f - 0.16f * x / ANCHO)
            coche(v, Offset(x, carretera(x + largo / 2f) + 0.6f), largo, largo * az.entre(0.3f, 0.36f), tintes[i % tintes.size], medio, az)
            x += largo + az.entre(14f, 42f); i++
        }
    }

    /** Un coche viejo: la caja baja con la cabina encima, el lado del sol más claro, las ventanas en hueco y su sombra. */
    private fun DrawScope.coche(v: MiradaColonos, pie: Offset, largo: Float, alto: Float, tinte: Color, medio: Color, az: Azar) {
        val lejos = 0.42f; val d = v.sol.dir
        val techo = v.cara(tinte, V3(0f, 1f, 0f), lejos); val costado = v.cara(tinte, V3(0f, 0f, -1f), lejos); val oscuro = lerp(costado, C.NEGRA, 0.55f)
        // La sombra tendida: hacia el lado contrario al sol, más larga cuanto más bajo.
        if (!v.sol.luna && v.sol.fuerza > 0.05f) {
            val corre = (-d.x / d.y.coerceAtLeast(0.15f) * alto * 0.8f).coerceIn(-34f, 34f)
            drawPath(poligono(Offset(pie.x, pie.y), Offset(pie.x + largo, pie.y), Offset(pie.x + largo + corre, pie.y + 1.2f), Offset(pie.x + corre, pie.y + 1.2f)), lerp(medio, Color(0xFF3C3A4A), 0.45f).copy(alpha = 0.75f * v.sol.fuerza))
        }
        val caja = alto * 0.55f; val cabina = alto - caja
        val c0 = pie.x + largo * az.entre(0.2f, 0.32f); val c1 = pie.x + largo * az.entre(0.62f, 0.76f)
        drawPath(poligono(listOf(Offset(pie.x, pie.y), Offset(pie.x + largo, pie.y), Offset(pie.x + largo, pie.y - caja * 0.85f), Offset(pie.x + largo * 0.95f, pie.y - caja), Offset(pie.x + 0.8f, pie.y - caja), Offset(pie.x, pie.y - caja * 0.7f))), costado)
        drawPath(poligono(Offset(c0, pie.y - caja), Offset(c1 + 1.5f, pie.y - caja), Offset(c1 - 0.6f, pie.y - caja - cabina), Offset(c0 + 2.2f, pie.y - caja - cabina)), costado)
        drawLine(techo, Offset(c0 + 2.2f, pie.y - caja - cabina + 0.4f), Offset(c1 - 0.6f, pie.y - caja - cabina + 0.4f), 1.1f)
        drawLine(techo, Offset(pie.x + 0.6f, pie.y - caja + 0.4f), Offset(pie.x + largo * 0.95f, pie.y - caja + 0.4f), 1f)
        drawRect(oscuro, Offset(c0 + 1.8f, pie.y - caja - cabina * 0.8f), Size((c1 - c0) - 3f, cabina * 0.55f))
        // Las ruedas que faltan: los huecos oscuros de abajo.
        for (f in listOf(0.2f, 0.78f)) drawRect(lerp(oscuro, C.NEGRA, 0.4f), Offset(pie.x + largo * f - 1.6f, pie.y - 1.4f), Size(3.2f, 1.4f))
        if (v.noche < 0.4f) mancha(Offset(pie.x + largo * az.entre(0.3f, 0.7f), pie.y - caja * 0.5f), largo * 0.18f, caja * 0.28f, v.l.tono(C.OXIDO, 0.35f), 0.55f)
    }

    /** La cerca vieja, cerca del muro: una fila de postes ladeados que se va en diagonal, con el alambre caído entre ellos. */
    private fun DrawScope.cerca(v: MiradaColonos) {
        val l = v.l; val az = Azar(Semilla.de("colonos", "postes"))
        val poste = l.tono(lerp(C.TABLA, C.NEGRA, 0.4f), 0.28f); val alambre = poste.copy(alpha = 0.55f)
        var anterior: Offset? = null
        for (j in 0 until 14) {
            val d = 34f + j * 1.0f; val x = -10f + j * 30f + az.entre(-4f, 4f)
            val y = yLlano(d); val k = CamaraColonos.F / d
            val cima = Offset(x + az.entre(-0.25f, 0.25f) * k, y - 1.25f * k * az.entre(0.8f, 1f))
            drawLine(poste, Offset(x, y), cima, (0.13f * k).coerceIn(0.9f, 1.8f))
            anterior?.let { a -> drawLine(alambre, a, cima + Offset(0f, 0.15f * k), 0.5f); drawLine(alambre, a + Offset(0f, 0.5f * k), Offset(cima.x, y - 0.55f * k), 0.5f) }
            anterior = cima + Offset(0f, 0.15f * k)
        }
    }
}
