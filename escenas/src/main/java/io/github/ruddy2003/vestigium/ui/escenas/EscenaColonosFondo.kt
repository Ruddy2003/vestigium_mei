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
 * Lo que se ve por encima del muro (ronda de exteriores): el cielo grande con **cúmulos con volumen** (las nubes de la biblioteca, sin
 * cambiarlas), y **el llano en tres capas** que se aclaran y se enfrían con la distancia: lejos, **la loma** y una sierra
 * azul; en medio, **la carretera vieja con sus restos** (pocos y distintos, el autobús volcado entre ellos) y **la
 * gasolinera sin techo**; cerca, el pasto y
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
     * El llano, en tres capas con forma (ronda de exteriores), que se aclaran y se enfrían con la distancia. **Cerca**, el pasto y el
     * rastrojo, ocre verdoso, con una cerca vieja de postes y alambre caído; **en medio**, la carretera vieja como una
     * línea clara que cruza de punta a punta, con su fila de coches oxidados (cada uno con su sombra) y la gasolinera sin
     * techo; **lejos**, la loma con su lado de sombra y, detrás, una sierra más azul. Por la tarde, con el sol bajo detrás,
     * el llano se apaga (el muro, dorado, se le recorta encima).
     */
    fun DrawScope.llano(v: MiradaColonos) {
        val l = v.l; val c = colorDelLlano(v)
        val frio = lerp(v.cielo.bajo, v.cielo.medio, 0.35f)
        val lejano = lerp(l.tono(c, 0.95f), frio, (0.45f * v.dia + 0.1f) * (1f - 0.45f * v.ocaso))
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
        doradoDeLaTarde(v)
    }

    /**
     * La tarde en el llano: con el sol bajo **a la espalda**, el llano lo recibe de frente y se enciende **dorado verdoso y
     * luminoso** (no se apaga): una veladura de oro verde que se enfría hacia la raya, con la calima tibia, y las sombras
     * largas de los postes, que se tienden hacia donde huye la luz. El muro se separa de él por temperatura (es más
     * anaranjado) y por su base en sombra, no porque el llano se oscurezca.
     */
    private fun DrawScope.doradoDeLaTarde(v: MiradaColonos) {
        val o = v.ocaso; if (o <= 0.02f) return
        val oroVerde = Color(0xFFC4B044); val cerca = Color(0xFF9EA23E)
        drawRect(Brush.verticalGradient(0f to lerp(v.cielo.bajo, Color(0xFFDCC27A), 0.6f).copy(alpha = 0.18f * o), 0.2f to oroVerde.copy(alpha = 0.32f * o), 1f to cerca.copy(alpha = 0.34f * o), startY = H, endY = LLANO_HASTA), Offset(0f, H - 1f), Size(ANCHO, LLANO_HASTA - H + 1f))
        // Las sombras largas: cada poste de la cerca tiende la suya hacia el punto por donde se va la luz.
        val d0 = v.sol.dir; if (v.sol.luna || d0.z > -0.05f) return
        val hz = kotlin.math.sqrt(d0.x * d0.x + d0.z * d0.z).coerceAtLeast(0.05f); val ux = -d0.x / hz; val uz = -d0.z / hz
        val sombra = Color(0xFF4E5236).copy(alpha = 0.5f * o)
        val az = Azar(Semilla.de("colonos", "postes"))
        for (j in 0 until 14) {
            val d = 34f + j * 1.0f; val x = -10f + j * 30f + az.entre(-4f, 4f)
            az.entre(-0.25f, 0.25f); az.entre(0.8f, 1f)
            val y = yLlano(d); val k = CamaraColonos.F / d
            // La punta de la sombra, en el mundo: 1.25 m de poste entre la tangente del sol, hacia donde no está.
            val largo = 1.25f * hz / v.sol.dir.y.coerceAtLeast(0.12f)
            val xw = (x - 190f) * d / CamaraColonos.F + largo * ux; val zw = d + largo * uz
            drawLine(sombra, Offset(x, y), Offset(190f + CamaraColonos.F * xw / zw, yLlano(zw)), (0.13f * k).coerceIn(0.8f, 1.6f))
        }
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
     * derecha, y **pocos restos, cada uno distinto** (ronda de exteriores): un casco sin ruedas hundido en el pasto, una camioneta con el
     * morro clavado, **el autobús volcado** del cuento (la panza hacia acá, con sus ejes al aire), un coche de lado y otro
     * hundido a la orilla; matorral entre ellos, el óxido en dos tonos (el pardo hondo y el naranja de la costra) sobre la
     * pintura que queda, y la sombra de cada uno tendida en el llano. En el asedio, lumbres entre los coches (de día, humo).
     */
    private fun DrawScope.carretera(v: MiradaColonos, medio: Color) {
        val l = v.l
        val claro = lerp(l.tono(lerp(C.CAL, C.ESPIGA, 0.4f), 0.45f), Color.White, 0.08f)
        val camino = Path().apply { moveTo(-2f, carretera(-2f) - 1.6f); lineTo(ANCHO + 2f, carretera(ANCHO + 2f) - 1.3f); lineTo(ANCHO + 2f, carretera(ANCHO + 2f) + 1.3f); lineTo(-2f, carretera(-2f) + 1.9f); close() }
        drawPath(camino, lerp(claro, medio, 0.15f * v.noche))
        drawLine(lerp(claro, Color.White, 0.2f).copy(alpha = 0.7f * v.dia), Offset(-2f, carretera(-2f) - 1.6f), Offset(ANCHO + 2f, carretera(ANCHO + 2f) - 1.3f), 0.6f)
        val az = Azar(Semilla.de("colonos", "chatarra"))
        for (x in listOf(74f, 118f, 160f, 226f, 296f, 312f, 350f)) matorral(v, Offset(x, carretera(x) + az.entre(0.4f, 1.6f)), az.entre(4f, 7f), az)
        for (r in CHATARRA) {
            val pie = Offset(r.x, carretera(r.x + r.largo / 2f) + 0.6f)
            sombraDeResto(v, pie, r, medio)
            when (r.cual) {
                Resto.CASCO -> casco(v, pie, r)
                Resto.CAMIONETA -> camioneta(v, pie, r)
                Resto.AUTOBUS -> autobus(v, pie, r)
                Resto.DE_LADO -> deLado(v, pie, r)
            }
        }
        // El pasto que crece delante de los restos: les come el pie.
        for (x in listOf(88f, 131f, 244f, 262f, 280f, 330f, 364f)) matorral(v, Offset(x, carretera(x) + 1.8f), az.entre(2.5f, 4.5f), az)
        if (v.asedio) for (x in listOf(150f, 306f)) {
            val pie = Offset(x, carretera(x) + 0.5f)
            if (v.noche > 0.3f) { resplandor(pie + Offset(0f, -1.5f), 9f, 0.7f * v.noche, C.LUMBRE); drawPath(poligono(pie + Offset(-1.6f, 0f), pie + Offset(1.6f, 0f), pie + Offset(0.3f, -4.5f)), lerp(C.LUMBRE, Color.White, 0.25f)) }
            else drawPath(poligono(pie + Offset(-1.2f, 0f), pie + Offset(1.4f, 0f), pie + Offset(7f, -26f), pie + Offset(2f, -28f)), l.tono(lerp(C.LAMINA, C.NEGRA, 0.3f), 0.5f).copy(alpha = 0.45f))
        }
    }

    /** Lo que queda en la carretera: un casco hundido, una camioneta, el autobús volcado y un coche de lado. */
    private enum class Resto { CASCO, CAMIONETA, AUTOBUS, DE_LADO }

    /** Un resto en el lienzo: dónde empieza ([x]), qué es, lo que mide de largo y de alto (px) y su pintura vieja. */
    private class Chatarra(val x: Float, val cual: Resto, val largo: Float, val alto: Float, val pintura: Color)

    private val CHATARRA = listOf(
        Chatarra(84f, Resto.CASCO, 19f, 5.2f, lerp(C.AZUL, C.LAMINA, 0.5f)),
        Chatarra(124f, Resto.CAMIONETA, 23f, 8.5f, lerp(C.CAL, C.HIERBA, 0.35f)),
        Chatarra(234f, Resto.AUTOBUS, 50f, 9.5f, lerp(lerp(C.ESPIGA, C.CAL, 0.3f), C.HIERBA, 0.2f)),
        Chatarra(316f, Resto.DE_LADO, 19f, 7.5f, lerp(C.LADRILLO, C.LAMINA, 0.35f)),
        Chatarra(357f, Resto.CASCO, 21f, 5.6f, lerp(C.LAMINA, C.CAL, 0.25f)),
    )

    /** Las caras de un resto con el sol de hoy: la de arriba, la que mira acá, la del lado y el óxido en sus dos tonos. */
    private class Caras(v: MiradaColonos, pintura: Color) {
        val lejos = 0.42f
        val arriba = v.cara(pintura, V3(0f, 1f, 0f), lejos)
        val frente = v.cara(pintura, V3(0f, 0f, -1f), lejos)
        val lado = v.cara(pintura, V3(if (v.sol.dir.x >= 0f) 1f else -1f, 0f, -0.3f), lejos)
        val hondo = v.cara(lerp(C.OXIDO, C.NEGRA, 0.35f), V3(0f, 0f, -1f), lejos)
        val costra = v.cara(lerp(C.OXIDO, C.ESPIGA, 0.3f), V3(0f, 0.6f, -1f), lejos)
        val hueco = lerp(v.cara(C.NEGRA, V3(0f, 0f, -1f), lejos), Color(0xFF1C1A1E), 0.4f)
    }

    /** La sombra de un resto, hacia el lado contrario al sol y más larga cuanto más bajo está. */
    private fun DrawScope.sombraDeResto(v: MiradaColonos, pie: Offset, r: Chatarra, medio: Color) {
        if (v.sol.luna || v.sol.fuerza < 0.05f) return
        val d = v.sol.dir
        val corre = (-d.x / d.y.coerceAtLeast(0.15f) * r.alto * 0.8f).coerceIn(-34f, 34f)
        val hondo = (if (d.z < 0f) 1.2f else -0.6f) * (1f + 1.2f * (1f - d.y))
        drawPath(poligono(Offset(pie.x, pie.y), Offset(pie.x + r.largo, pie.y), Offset(pie.x + r.largo + corre, pie.y - hondo), Offset(pie.x + corre, pie.y - hondo)), lerp(medio, Color(0xFF3C3A4A), 0.45f).copy(alpha = 0.7f * v.sol.fuerza))
    }

    /** Unas manchas de óxido en dos tonos dentro de [forma]: el pardo hondo abajo y la costra naranja, a trozos. */
    private fun DrawScope.oxido(forma: Path, a: Offset, b: Offset, c: Caras, az: Azar, n: Int) {
        clipPath(forma) {
            drawRect(Brush.verticalGradient(listOf(Color.Transparent, c.hondo.copy(alpha = 0.75f)), a.y, b.y), a, Size(b.x - a.x, b.y - a.y))
            repeat(n) { mancha(Offset(az.entre(a.x, b.x), az.entre(a.y, b.y)), az.entre(1.5f, 3.5f), az.entre(0.8f, 1.6f), if (it % 2 == 0) c.costra else c.hondo, 0.85f) }
        }
    }

    /** Un casco sin ruedas, hundido en el pasto hasta los ejes: la caja baja con la cabina y las ventanas sin vidrio. */
    private fun DrawScope.casco(v: MiradaColonos, pie: Offset, r: Chatarra) {
        val c = Caras(v, r.pintura); val az = Azar(Semilla.de("colonos", "casco", r.x.toInt()))
        val L = r.largo; val h = r.alto; val y = pie.y + 1f                   // hundido: el pie, bajo el pasto
        val caja = Path().apply { moveTo(pie.x, y); lineTo(pie.x + L, y); lineTo(pie.x + L, y - h * 0.5f); lineTo(pie.x + L * 0.93f, y - h * 0.58f); lineTo(pie.x + L * 0.05f, y - h * 0.55f); lineTo(pie.x, y - h * 0.42f); close() }
        drawPath(caja, c.frente)
        val cabina = poligono(Offset(pie.x + L * 0.27f, y - h * 0.56f), Offset(pie.x + L * 0.7f, y - h * 0.57f), Offset(pie.x + L * 0.62f, y - h), Offset(pie.x + L * 0.35f, y - h))
        drawPath(cabina, c.frente)
        drawLine(c.arriba, Offset(pie.x + L * 0.35f, y - h + 0.4f), Offset(pie.x + L * 0.62f, y - h + 0.4f), 1f)
        drawLine(c.arriba, Offset(pie.x + 0.6f, y - h * 0.55f + 0.4f), Offset(pie.x + L * 0.93f, y - h * 0.58f + 0.4f), 0.8f)
        drawPath(poligono(Offset(pie.x + L * 0.33f, y - h * 0.6f), Offset(pie.x + L * 0.47f, y - h * 0.6f), Offset(pie.x + L * 0.47f, y - h * 0.92f), Offset(pie.x + L * 0.37f, y - h * 0.92f)), c.hueco)
        drawPath(poligono(Offset(pie.x + L * 0.5f, y - h * 0.6f), Offset(pie.x + L * 0.64f, y - h * 0.6f), Offset(pie.x + L * 0.6f, y - h * 0.92f), Offset(pie.x + L * 0.5f, y - h * 0.92f)), c.hueco)
        oxido(caja, Offset(pie.x, y - h * 0.6f), Offset(pie.x + L, y), c, az, 4)
    }

    /** La camioneta: la cabina con su parabrisas, la batea abierta con su borde, el morro clavado (sin la rueda de delante). */
    private fun DrawScope.camioneta(v: MiradaColonos, pie: Offset, r: Chatarra) {
        val c = Caras(v, r.pintura); val az = Azar(Semilla.de("colonos", "camioneta"))
        val L = r.largo; val h = r.alto; val inclina = 1.6f                    // el morro (a la izquierda) más bajo
        fun q(f: Float, alto: Float) = Offset(pie.x + L * f, pie.y + inclina * (1f - f) - alto)
        // La rueda de atrás, con su llanta, y el hueco de la de delante.
        val rueda = q(0.78f, 1.3f)
        drawCircle(c.hueco, 1.5f, rueda); drawCircle(lerp(c.hueco, c.arriba, 0.35f), 0.6f, rueda)
        val cabina = Path().apply { val a = q(0f, 0.6f); moveTo(a.x, a.y); listOf(q(0.42f, 0.6f), q(0.42f, h), q(0.2f, h), q(0.12f, h * 0.55f), q(0f, h * 0.5f)).forEach { lineTo(it.x, it.y) }; close() }
        drawPath(cabina, c.frente)
        drawPath(poligono(q(0.14f, h * 0.6f), q(0.21f, h * 0.92f), q(0.38f, h * 0.92f), q(0.38f, h * 0.6f)), c.hueco)
        drawLine(c.arriba, q(0.2f, h - 0.4f), q(0.42f, h - 0.4f), 1f)
        // La batea: el costado de óxido y el borde de arriba, con luz; adentro, hueco.
        val batea = poligono(q(0.43f, 0.6f), q(1f, 0.6f), q(1f, h * 0.62f), q(0.43f, h * 0.62f))
        drawPath(batea, lerp(c.frente, c.hondo, 0.5f))
        drawLine(c.costra, q(0.43f, h * 0.62f), q(1f, h * 0.62f), 1f)
        drawLine(lerp(c.hueco, c.frente, 0.2f), q(0.45f, h * 0.62f - 0.9f), q(0.98f, h * 0.62f - 0.9f), 0.8f)
        oxido(cabina, q(0f, h), q(0.42f, 0f), c, az, 3)
        drawCircle(c.hueco, 1.4f, q(0.18f, 1.1f))
    }

    /**
     * El autobús volcado: **panza arriba**, con las ruedas al aire (una se la llevaron: queda el cubo), el chasis oscuro
     * encima, el costado de lámina con su óxido en medio y, abajo, la fila de ventanas aplastada contra el pasto.
     */
    private fun DrawScope.autobus(v: MiradaColonos, pie: Offset, r: Chatarra) {
        val c = Caras(v, r.pintura); val az = Azar(Semilla.de("colonos", "autobus"))
        val L = r.largo; val h = r.alto
        // Las ruedas al aire, detrás del chasis: medio óvalo oscuro con su llanta; de la que falta, el cubo.
        for ((f, hay) in listOf(0.18f to true, 0.8f to false)) {
            val e = Offset(pie.x + L * f, pie.y - h * 0.94f)
            if (hay) { drawOval(c.hueco, Offset(e.x - 3.4f, e.y - 3.8f), Size(6.8f, 6.4f)); drawOval(lerp(c.hueco, c.costra, 0.45f), Offset(e.x - 1.2f, e.y - 2.4f), Size(2.4f, 2f)) }
            else { drawRect(c.hueco, Offset(e.x - 0.6f, e.y - 2.2f), Size(1.2f, 2.4f)); drawOval(lerp(c.hueco, c.costra, 0.5f), Offset(e.x - 1.2f, e.y - 2.8f), Size(2.4f, 1.2f)) }
        }
        // El costado de lámina (el de los asientos, ahora boca abajo): la pintura vieja, más oscura hacia arriba.
        val costado = Path().apply { moveTo(pie.x + 0.8f, pie.y); lineTo(pie.x + L - 0.6f, pie.y); lineTo(pie.x + L, pie.y - h * 0.3f); lineTo(pie.x + L, pie.y - h * 0.86f); lineTo(pie.x + 1.2f, pie.y - h * 0.86f); lineTo(pie.x, pie.y - h * 0.55f); lineTo(pie.x, pie.y - 1.2f); close() }
        drawPath(costado, c.frente)
        oxido(costado, Offset(pie.x, pie.y - h * 0.86f), Offset(pie.x + L, pie.y - h * 0.3f), c, az, 10)
        // El chasis arriba, con su luz de canto, y la fila de ventanas abajo (unas tapadas de tierra).
        drawRect(lerp(c.hueco, c.hondo, 0.35f), Offset(pie.x + 1.2f, pie.y - h), Size(L - 1.8f, h * 0.16f))
        drawLine(lerp(c.arriba, c.costra, 0.4f), Offset(pie.x + 1.4f, pie.y - h + 0.3f), Offset(pie.x + L - 0.8f, pie.y - h + 0.3f), 0.7f)
        for (i in 0 until 9) {
            val x = pie.x + 3.5f + i * (L - 6f) / 9f
            drawRect(if (az.real() < 0.25f) lerp(c.hueco, C.TIERRA, 0.5f) else c.hueco, Offset(x, pie.y - h * 0.3f), Size((L - 6f) / 9f * 0.65f, h * 0.18f))
        }
        drawLine(lerp(c.frente, c.arriba, 0.5f), Offset(pie.x + 1f, pie.y - h * 0.34f), Offset(pie.x + L - 0.5f, pie.y - h * 0.34f), 0.7f)
        // El frente, de canto, con el parabrisas cerca del suelo.
        drawPath(poligono(Offset(pie.x, pie.y - 1.2f), Offset(pie.x, pie.y - h * 0.55f), Offset(pie.x - 1.4f, pie.y - h * 0.5f), Offset(pie.x - 1.4f, pie.y - 1f)), c.lado)
        drawLine(c.hueco, Offset(pie.x - 0.7f, pie.y - h * 0.28f), Offset(pie.x - 0.7f, pie.y - 1.4f), 1.1f)
    }

    /** Un coche de lado: el techo hacia acá (con el parabrisas y la ventana de atrás a los lados) y las ruedas asomando arriba. */
    private fun DrawScope.deLado(v: MiradaColonos, pie: Offset, r: Chatarra) {
        val c = Caras(v, r.pintura); val az = Azar(Semilla.de("colonos", "delado"))
        val L = r.largo; val h = r.alto
        for (f in listOf(0.22f, 0.78f)) { val e = Offset(pie.x + L * f, pie.y - h + 0.6f); drawOval(c.hueco, Offset(e.x - 2f, e.y - 1.8f), Size(4f, 2.6f)) }
        val techo = Path().apply { moveTo(pie.x + 1.5f, pie.y); lineTo(pie.x + L - 1f, pie.y); lineTo(pie.x + L, pie.y - h * 0.35f); lineTo(pie.x + L - 0.6f, pie.y - h + 0.6f); lineTo(pie.x + 0.8f, pie.y - h + 0.6f); lineTo(pie.x, pie.y - h * 0.3f); close() }
        drawPath(techo, c.frente)
        drawPath(poligono(Offset(pie.x + L * 0.2f, pie.y - 1f), Offset(pie.x + L * 0.3f, pie.y - 1f), Offset(pie.x + L * 0.3f, pie.y - h + 1.6f), Offset(pie.x + L * 0.22f, pie.y - h + 1.6f)), c.hueco)
        drawPath(poligono(Offset(pie.x + L * 0.72f, pie.y - 1f), Offset(pie.x + L * 0.8f, pie.y - 1f), Offset(pie.x + L * 0.79f, pie.y - h + 1.6f), Offset(pie.x + L * 0.72f, pie.y - h + 1.6f)), c.hueco)
        drawLine(c.arriba, Offset(pie.x + 1f, pie.y - h + 0.9f), Offset(pie.x + L - 0.8f, pie.y - h + 0.9f), 0.9f)
        oxido(techo, Offset(pie.x, pie.y - h), Offset(pie.x + L, pie.y), c, az, 4)
    }

    /** Un matorral del llano: tres o cuatro bolas de rama seca, la de arriba con luz. */
    private fun DrawScope.matorral(v: MiradaColonos, pie: Offset, ancho: Float, az: Azar) {
        val c = colorDelLlano(v)
        val sombra = v.cara(lerp(lerp(C.HIERBA, C.NEGRA, 0.45f), c, 0.2f), V3(0f, 0f, -1f), 0.4f); val luz = v.cara(lerp(C.HIERBA, c, 0.4f), V3(0f, 1f, -0.4f), 0.4f)
        repeat(3 + az.entero(2)) {
            val x = pie.x + az.entre(-ancho / 2f, ancho / 2f); val r = az.entre(0.35f, 0.55f) * ancho / 2f
            drawOval(sombra, Offset(x - r, pie.y - r * 1.5f), Size(2f * r, r * 1.6f))
            drawOval(luz, Offset(x - r * 0.7f, pie.y - r * 1.55f), Size(1.4f * r, r * 0.7f))
        }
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
