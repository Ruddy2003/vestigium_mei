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
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.briznas
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.capaSombra
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.curva
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.resplandor
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Estacion
import io.github.ruddy2003.vestigium.vidas.Semilla

/**
 * El claro del manantial, el primer plano: oscuro y cálido, con pocas cosas grandes. El suelo baja hacia la cabaña y el
 * robledal; **la poza** entre piedras con musgo, clara, que deja ver su fondo y copia el cielo, con el hilo de agua que
 * se va por la derecha; **las ofrendas** de madera clavadas en su orilla (estacas y una tabla, sin rasgos); **la losa**
 * plana del objeto chico; y, a la izquierda, **el roble del marco**: el tronco grueso cortado por el borde, sus raíces,
 * la rama baja que cruza por arriba con su franja de hojas y **la mata redonda del muérdago**.
 */
internal object ClaroGalia {
    private val C = ColorGalia

    /** El borde de atrás del claro, donde el suelo se va hacia el robledal. */
    private val BORDE = listOf(Offset(-10f, 197f), Offset(40f, 195f), Offset(100f, 198f), Offset(150f, 197f), Offset(200f, 199f), Offset(250f, 201f), Offset(300f, 206f), Offset(350f, 214f), Offset(392f, 220f))

    /** La poza: su centro y sus radios (el agua, un poco más chica). */
    val POZA = Offset(230f, 246f)
    private const val POZA_RX = 50f
    private const val POZA_RY = 14f

    /** La losa del objeto chico. */
    private val LOSA = Rect(162f, 250f, 206f, 262f)

    /** Las ofrendas: estacas (x, pie, alto, ancho) en la orilla de atrás de la poza. */
    private val ESTACAS = listOf(listOf(196f, 236.5f, 15f, 2.4f), listOf(206f, 234.5f, 19f, 2.8f), listOf(257f, 234.5f, 13f, 2.2f), listOf(266f, 237f, 17f, 2.6f))

    // ---------------------------------------------------------------- El suelo

    fun DrawScope.suelo(v: VistaGalia) {
        val pasto = lerp(LejosGalia.pastoDe(v), C.BARRO, 0.4f)
        val forma = curva(BORDE, 292f)
        val lejos = v.cara(lerp(pasto, C.TIERRA_OSC, 0.25f), V3(0f, 0.75f, -0.66f), 0.05f)
        val cerca = v.cara(lerp(pasto, C.TIERRA_OSC, 0.8f), V3(0f, 0.95f, -0.3f))
        drawPath(forma, Brush.verticalGradient(0f to lejos, 0.45f to lerp(lejos, cerca, 0.6f), 1f to cerca, startY = 196f, endY = 285f))
        // La tierra pisada: de la puerta de la cabaña a la poza y al roble.
        val pisada = v.cara(lerp(C.BARRO, C.PIEDRA, 0.15f), V3(0f, 0.95f, -0.3f))
        drawPath(curva(listOf(Offset(318f, 240f), Offset(290f, 262f), Offset(240f, 272f), Offset(170f, 270f), Offset(100f, 276f), Offset(40f, 286f))), pisada.copy(alpha = 0.55f), style = Stroke(12f, cap = StrokeCap.Round))
        if (v.nieve > 0.02f) drawPath(forma, v.cara(C.NIEVE, V3(0f, 0.9f, -0.4f)).copy(alpha = 0.88f * v.nieve))
        // Las matas del borde de atrás y las briznas.
        val az = Azar(Semilla.de("galia", "claro"))
        val hierba = lerp(LejosGalia.pastoDe(v), C.ROBLE, 0.3f)
        briznas(v.l, -4f, 150f, 199f, hierba, az, 5f, 2.6f)
        briznas(v.l, 150f, 300f, 204f, hierba, az, 4f, 3f)
        briznas(v.l, 60f, 160f, 283f, lerp(hierba, C.TIERRA_OSC, 0.3f), az, 7f, 4f)
    }

    // ---------------------------------------------------------------- La poza, las ofrendas y la losa

    fun DrawScope.manantial(v: VistaGalia) {
        val l = v.l
        // La orilla mojada.
        drawOval(v.cara(C.TIERRA_OSC, V3(0f, 1f, -0.2f)), Offset(POZA.x - POZA_RX - 5f, POZA.y - POZA_RY - 4f), Size((POZA_RX + 5f) * 2f, (POZA_RY + 4f) * 2f))
        // El hilo de agua que se va, abajo a la derecha.
        val hilo = curva(listOf(Offset(272f, 252f), Offset(292f, 262f), Offset(312f, 272f), Offset(330f, 290f)))
        drawPath(hilo, v.cara(C.TIERRA_OSC, V3(0f, 1f, -0.2f)), style = Stroke(7f, cap = StrokeCap.Round))
        drawPath(hilo, lerp(l.medio, l.alto, 0.5f).let { lerp(it, v.cara(C.AGUA, V3(0f, 1f, 0f)), 0.4f) }, style = Stroke(3f, cap = StrokeCap.Round))
        // El agua: se ve el fondo cerca y el cielo copiado lejos.
        val agua = Path().apply { addOval(Rect(POZA.x - POZA_RX + 4f, POZA.y - POZA_RY + 2f, POZA.x + POZA_RX - 4f, POZA.y + POZA_RY - 2f)) }
        clipPath(agua) {
            val fondo = v.cara(lerp(C.AGUA, C.BARRO, 0.35f), V3(0f, 1f, 0f))
            drawRect(fondo, Offset(POZA.x - POZA_RX, POZA.y - POZA_RY), Size(POZA_RX * 2f, POZA_RY * 2f))
            val az = Azar(Semilla.de("galia", "poza"))
            repeat(14) { drawOval(lerp(fondo, v.cara(C.PIEDRA, V3(0f, 1f, 0f)), 0.35f), Offset(POZA.x + az.entre(-40f, 40f), POZA.y + az.entre(-2f, 9f)), Size(az.entre(2f, 4.5f), az.entre(1f, 2f))) }
            val cielo = lerp(l.medio, l.alto, 0.35f)
            drawRect(Brush.verticalGradient(0f to v.cara(C.ROBLE, V3(0f, 0f, -1f)), 0.12f to cielo.copy(alpha = 0.95f), 0.55f to cielo.copy(alpha = 0.6f), 1f to cielo.copy(alpha = 0.12f), startY = POZA.y - POZA_RY + 2f, endY = POZA.y + POZA_RY - 2f),
                Offset(POZA.x - POZA_RX, POZA.y - POZA_RY), Size(POZA_RX * 2f, POZA_RY * 2f))
            // De noche, la lumbre de la cabaña se copia en la orilla derecha.
            if (v.lumbres > 0.02f) mancha(Offset(POZA.x + 36f, POZA.y - 2f), 12f, 3f, C.LUMBRE, 0.55f * v.lumbres)
        }
        piedras(v)
        ofrendas(v)
        losa(v)
    }

    /** Las piedras redondas de la orilla, con musgo encima: las de atrás chicas, las de delante grandes. */
    private fun DrawScope.piedras(v: VistaGalia) {
        val az = Azar(Semilla.de("galia", "piedras"))
        val piedra = lerp(C.ROCA, C.PIEDRA, 0.35f)
        val angulos = (0 until 16).map { 6.2832f * it / 16f + az.entre(-0.12f, 0.12f) }.sortedBy { kotlin.math.sin(it) }
        for (a in angulos) {
            val s = kotlin.math.sin(a); val c = kotlin.math.cos(a)
            val cerca = (s + 1f) / 2f                                           // 0 atrás, 1 delante
            val w = 6f + 7f * cerca * az.entre(0.7f, 1.2f); val h = w * az.entre(0.5f, 0.7f)
            val centro = Offset(POZA.x + c * (POZA_RX + 1f), POZA.y + s * (POZA_RY + 1.5f))
            if (centro.x > 272f && s > 0.2f) continue                           // por ahí se va el agua
            val forma = Path().apply { addOval(Rect(centro.x - w / 2f, centro.y - h * 0.7f, centro.x + w / 2f, centro.y + h * 0.3f)) }
            drawPath(forma, Brush.verticalGradient(listOf(v.cara(piedra, V3(0f, 1f, -0.3f)), v.cara(piedra, V3(0f, -0.2f, -1f))), centro.y - h * 0.7f, centro.y + h * 0.3f))
            if (az.real() < 0.6f) drawOval(v.cara(C.MUSGO, V3(0f, 1f, -0.2f)), Offset(centro.x - w * 0.35f, centro.y - h * 0.72f), Size(w * 0.6f, h * 0.35f))
        }
    }

    /** Las ofrendas de madera: estacas clavadas y una tabla apoyada, grises de intemperie; formas simples. */
    private fun DrawScope.ofrendas(v: VistaGalia) {
        val madera = lerp(C.MADERA, C.ROCA, 0.35f)
        val luzALaIzquierda = v.sol.dir.x < 0f
        for (e in ESTACAS) {
            val (x, pie, alto, ancho) = e
            drawRect(v.cara(madera, V3(0f, 0f, -1f)), Offset(x - ancho / 2f, pie - alto), Size(ancho, alto))
            drawRect(v.cara(madera, V3(if (luzALaIzquierda) -1f else 1f, 0f, -0.3f)), Offset(if (luzALaIzquierda) x - ancho / 2f else x + ancho * 0.1f, pie - alto), Size(ancho * 0.4f, alto))
            drawLine(v.cara(madera, V3(0f, 1f, 0f)), Offset(x - ancho / 2f, pie - alto), Offset(x + ancho / 2f, pie - alto - 0.6f), 0.9f)
        }
        // La tabla, apoyada contra la estaca alta.
        drawPath(poligono(Offset(211f, 235.5f), Offset(218f, 236f), Offset(213f, 222f), Offset(208f, 222.5f)), v.cara(madera, V3(0.2f, 0.4f, -0.9f)))
    }

    /** La losa plana: la cara de arriba, clara, y el canto en sombra. */
    private fun DrawScope.losa(v: VistaGalia) {
        val piedra = lerp(C.PIEDRA, C.ROCA, 0.3f)
        val r = LOSA
        drawPath(poligono(Offset(r.left + 1f, r.bottom - 5f), Offset(r.right, r.bottom - 6f), Offset(r.right - 1f, r.bottom), Offset(r.left, r.bottom + 0.5f)), v.cara(piedra, V3(0f, -0.1f, -1f)))
        drawPath(poligono(Offset(r.left + 3f, r.top), Offset(r.right - 4f, r.top - 0.5f), Offset(r.right, r.bottom - 6f), Offset(r.left + 1f, r.bottom - 5f)), v.cara(piedra, V3(0f, 1f, -0.15f)))
    }

    // ---------------------------------------------------------------- Las sombras del claro (una capa)

    /**
     * La capa de sombras del claro: la del roble sobre el suelo (luz moteada, manchas de sol con forma; con el sol bajo
     * de la mañana, el claro entero en la sombra del bosque), la de la cabaña, la de las ofrendas y las de los animales.
     */
    fun DrawScope.sombras(v: VistaGalia) {
        val sol = v.sol
        if (sol.luna && sol.fuerza < 0.05f) return
        val az = Azar(Semilla.de("galia", "follaje", v.estacion.name))
        val manana = !sol.luna && sol.dir.x > 0.5f && sol.bajo > 0.4f
        capaSombra(v.r) { c ->
            if (!sol.luna) {
                if (manana) {
                    clipPath(curva(BORDE, 292f)) {
                        drawRect(c, Offset(-10f, 190f), Size(ANCHO + 20f, 110f))
                        repeat(3) { drawOval(Color.Black, Offset(az.entre(60f, 160f), az.entre(214f, 250f)), Size(az.entre(8f, 18f), az.entre(1.5f, 3f)), blendMode = BlendMode.Clear) }
                    }
                } else moteado(v, az, c)
            }
            // Las ofrendas.
            for (e in ESTACAS) { val pie = Offset(e[0], e[1]); drawLine(c, pie, v.sombraDe(pie, e[2], 0.3f), e[3] * 0.8f, StrokeCap.Round) }
            with(CabanaGalia) { sombra(v, c) }
            with(BestiasGalia) { sombras(v, c) }
        }
    }

    /**
     * La sombra del roble en el suelo del claro: una masa continua de borde roto, con manchas de sol con forma (más
     * largas con el sol bajo). Con el sol a la espalda cae delante y a la izquierda; con el sol a la izquierda, hacia la
     * derecha. La poza queda al sol: es la luz del primer plano. En invierno, la sombra de las ramas peladas.
     */
    private fun DrawScope.moteado(v: VistaGalia, az: Azar, c: Color) {
        val sol = v.sol
        val estira = 1f + (sol.bajo * 1.4f).coerceAtMost(1.4f)
        val corre = (-sol.dir.x * 40f).coerceIn(-20f, 40f)
        val zona = Rect(-24f + corre, 212f, 172f + corre, 300f)
        if (v.estacion == Estacion.INVIERNO) {
            repeat(26) {
                val a = Offset(az.entre(zona.left, zona.right), az.entre(zona.top, zona.bottom))
                drawLine(c, a, a + Offset(az.entre(14f, 40f) * estira, az.entre(-3f, 3f)), az.entre(0.8f, 2.4f), StrokeCap.Round)
            }
            return
        }
        // La masa: óvalos tendidos que se tocan, más ralos hacia el borde de la zona.
        var y = zona.top + 4f
        while (y < zona.bottom + 6f) {
            var x = zona.left + az.entre(-6f, 6f)
            while (x < zona.right) {
                val borde = minOf((x - zona.left) / 30f, (zona.right - x) / 30f, (y - zona.top) / 12f).coerceIn(0f, 1f)
                if (az.real() < 0.35f + 0.65f * borde) {
                    val k = 0.45f + 0.55f * borde
                    drawOval(c, Offset(x - 16f * estira * k, y - 7f * k), Size(32f * estira * k * az.entre(0.7f, 1.2f), az.entre(10f, 16f) * k))
                }
                x += az.entre(14f, 22f) * estira
            }
            y += az.entre(7f, 10f)
        }
        // Las manchas de sol, con la forma de los huecos entre las hojas: pocas grandes y muchas chicas, en racimos.
        repeat(11) {
            val centro = Offset(az.entre(zona.left + 16f, zona.right - 10f), az.entre(zona.top + 10f, zona.bottom - 4f))
            val crece = 0.6f + (centro.y - zona.top) / 80f
            repeat(1 + az.entero(4)) { k ->
                val p = centro + Offset(az.entre(-14f, 14f) * estira, az.entre(-4f, 4f))
                val w = (if (k == 0) az.entre(7f, 13f) else az.entre(2f, 5f)) * estira * crece
                drawOval(Color.Black, Offset(p.x - w, p.y - w * 0.24f), Size(w * 2f, w * 0.48f), blendMode = BlendMode.Clear)
            }
        }
    }

    // ---------------------------------------------------------------- La lumbre de la escuela, de noche

    /** La lumbre de la cabaña sale por la puerta: alumbra el umbral, la losa, la orilla de la poza y el flanco de la yegua. */
    fun DrawScope.lumbre(v: VistaGalia) {
        val k = v.lumbres
        if (k <= 0.02f) return
        resplandor(Offset(312f, 244f), 150f, 0.62f * k, C.LUMBRE)
        resplandor(Offset(320f, 236f), 44f, 0.9f * k, C.LUMBRE)
    }

    // ---------------------------------------------------------------- El roble del marco

    /** El borde derecho del tronco, de abajo arriba (se inclina a la izquierda al subir). */
    private val TRONCO = listOf(Offset(27f, 292f), Offset(23f, 262f), Offset(25f, 236f), Offset(21f, 200f), Offset(18f, 160f), Offset(15f, 120f), Offset(12f, 80f), Offset(9f, 40f), Offset(7f, 10f), Offset(5f, -6f))
    /** La rama baja que cruza por arriba: su borde de arriba y su borde de abajo. */
    private val RAMA_ARRIBA = listOf(Offset(0f, -6f), Offset(30f, -3f), Offset(60f, 3f), Offset(95f, 10f), Offset(130f, 15f), Offset(165f, 15f), Offset(200f, 11f), Offset(238f, 6f))
    private val RAMA_ABAJO = listOf(Offset(238f, 8.5f), Offset(200f, 15.5f), Offset(165f, 20.5f), Offset(130f, 22f), Offset(95f, 18f), Offset(60f, 11f), Offset(30f, 9f), Offset(6f, 14f))
    /** El muérdago: la mata redonda que cuelga de la rama. */
    val MUERDAGO = Offset(122f, 38f)

    fun DrawScope.roble(v: VistaGalia) {
        val corteza = C.CORTEZA
        val frente = v.cara(corteza, V3(0f, 0f, -1f))
        val lado = v.cara(lerp(corteza, C.PIEDRA, 0.15f), V3(0.9f, 0.1f, -0.4f))
        val oscuro = v.cara(corteza, V3(-0.9f, 0f, -0.4f))
        // El tronco y las raíces.
        val tronco = poligono(listOf(Offset(-20f, 292f)) + TRONCO + listOf(Offset(-20f, -6f)))
        drawPath(tronco, Brush.horizontalGradient(listOf(oscuro, frente), -20f, 10f))
        val raiz = Path().apply { moveTo(10f, 292f); cubicTo(22f, 270f, 24f, 262f, 23f, 258f); cubicTo(30f, 268f, 40f, 278f, 52f, 292f); close() }
        drawPath(raiz, Brush.verticalGradient(listOf(frente, v.cara(corteza, V3(0.3f, 0.8f, -0.5f))), 258f, 292f))
        // El lado del tronco que mira a la derecha: el filo de luz por la mañana, la sombra por la tarde.
        drawPath(poligono(TRONCO + TRONCO.reversed().map { it + Offset(-5.5f, 0f) }), lado)
        // Las grietas de la corteza, siguiendo la inclinación.
        val grieta = lerp(oscuro, Color(0xFF1E1A18), 0.3f)
        for (i in 0..3) drawPath(curva(TRONCO.map { it + Offset(-8f - 5.5f * i + 1.5f * kotlin.math.sin(it.y / 17f + i), 0f) }), grieta, style = Stroke(1f, cap = StrokeCap.Round))
        // El musgo del lado del norte, abajo.
        drawPath(curva(listOf(Offset(-4f, 290f), Offset(2f, 262f), Offset(0f, 232f), Offset(-6f, 210f))), v.cara(C.MUSGO, V3(-0.4f, 0.3f, -0.8f)), style = Stroke(5f, cap = StrokeCap.Round))
        // La rama, con la luz del cielo por arriba.
        val rama = poligono(RAMA_ARRIBA + RAMA_ABAJO)
        drawPath(rama, Brush.verticalGradient(listOf(v.cara(lerp(corteza, C.PIEDRA, 0.2f), V3(0f, 1f, -0.2f)), oscuro), -6f, 20f))
        hojas(v)
        muerdago(v)
    }

    /**
     * Los racimos de hojas que cuelgan de la rama (de x 50 a 250; nunca sobre la banderita ni en la zona de los astros):
     * se tocan y hacen una sola masa, con el borde de abajo roto y dos racimos chicos que bajan más.
     */
    private val RACIMOS = listOf(
        Offset(66f, 9f) to 12f, Offset(82f, 15f) to 14f, Offset(100f, 11f) to 13f, Offset(116f, 20f) to 13f,
        Offset(134f, 14f) to 15f, Offset(152f, 24f) to 16f, Offset(170f, 16f) to 15f, Offset(190f, 22f) to 14f,
        Offset(206f, 12f) to 12f, Offset(224f, 13f) to 10f, Offset(240f, 6f) to 8f, Offset(96f, 27f) to 8f, Offset(178f, 33f) to 8f,
    )

    /**
     * Las hojas de la rama: una sola masa hecha de racimos que se tocan, vista desde abajo (oscura, con la luz del cielo
     * en lo alto y del lado del sol). En invierno, la rama pelada con sus ramitas.
     */
    private fun DrawScope.hojas(v: VistaGalia) {
        val hoja = RobledalGalia.hojaDe(v.estacion)
        val az = Azar(Semilla.de("galia", "hojas"))
        if (v.estacion == Estacion.INVIERNO) {
            val ramita = v.cara(C.CORTEZA, V3(0f, 0f, -1f))
            repeat(14) { val x = az.entre(52f, 236f); val y = alturaRama(x) - 1f; drawLine(ramita, Offset(x, y), Offset(x + az.entre(-7f, 7f), y + az.entre(6f, 14f)), 0.8f, StrokeCap.Round) }
            return
        }
        val sombra = lerp(v.cara(hoja, V3(0f, -0.7f, -0.7f)), Color(0xFF161E14), 0.3f)
        val medio = v.cara(hoja, V3(0f, 0.1f, -1f))
        val luz = v.cara(lerp(hoja, C.MUERDAGO, 0.25f), V3(v.sol.dir.x, 0.7f, v.sol.dir.z))
        val lx = (v.sol.dir.x * 0.8f).coerceIn(-0.8f, 0.8f)
        val masa = Path()
        for ((centro, r) in RACIMOS) masa.addPath(RobledalGalia.silueta(centro + Offset(0f, r * 0.2f), r * 1.2f, r * 0.74f, az, 4, 1.5f))
        drawPath(masa, sombra)
        clipPath(masa) {
            for ((centro, r) in RACIMOS) drawPath(RobledalGalia.silueta(centro + Offset(lx * r * 0.3f, -r * 0.3f), r * 0.92f, r * 0.42f, az, 3, 1.2f), medio)
            for ((centro, r) in RACIMOS.filterIndexed { i, _ -> i % 3 == 1 }) drawPath(RobledalGalia.silueta(centro + Offset(lx * r * 0.5f, -r * 0.42f), r * 0.4f, r * 0.17f, az, 3, 0.8f), luz)
        }
    }

    /** La altura del borde de abajo de la rama en [x]. */
    private fun alturaRama(x: Float): Float {
        val p = RAMA_ABAJO.reversed()
        val i = p.indexOfLast { it.x <= x }.coerceIn(0, p.size - 2)
        val a = p[i]; val b = p[i + 1]
        return a.y + (b.y - a.y) * ((x - a.x) / (b.x - a.x)).coerceIn(0f, 1f)
    }

    /** La mata del muérdago: una bola verde amarilla con su lado de luz, colgada de un tallo corto. */
    private fun DrawScope.muerdago(v: VistaGalia) {
        val q = MUERDAGO; val r = 9.5f
        drawLine(v.cara(C.CORTEZA, V3(0f, 0f, -1f)), Offset(q.x, alturaRama(q.x) - 1f), Offset(q.x, q.y - r + 2f), 1.4f)
        val sombra = v.cara(C.MUERDAGO, V3(0f, -0.7f, -0.7f)); val medio = v.cara(C.MUERDAGO, V3(0f, 0.2f, -1f))
        val luz = v.cara(lerp(C.MUERDAGO, Color(0xFFE6E2A0), 0.25f), V3(v.sol.dir.x, 0.7f, v.sol.dir.z))
        val az = Azar(Semilla.de("galia", "muerdago"))
        // Una bola: su silueta de hojitas, el lado de luz corrido hacia el sol y un toque arriba.
        val forma = RobledalGalia.silueta(q, r * 1.08f, r, az, 5, 1.6f)
        drawPath(forma, sombra)
        clipPath(forma) {
            drawPath(RobledalGalia.silueta(q + Offset(v.sol.dir.x * r * 0.25f, -r * 0.25f), r * 0.82f, r * 0.7f, az, 4, 1.2f), medio)
            drawPath(RobledalGalia.silueta(q + Offset(v.sol.dir.x * r * 0.4f, -r * 0.5f), r * 0.42f, r * 0.26f, az, 3, 0.8f), luz)
        }
        // Las puntas de las ramitas que se ahorquillan y asoman del borde.
        val ramita = lerp(medio, luz, 0.4f)
        repeat(6) { val a = az.entre(0f, 6.28f); val p0 = q + Offset(kotlin.math.cos(a) * r * 0.75f, kotlin.math.sin(a) * r * 0.7f); drawLine(ramita, p0, p0 + Offset(kotlin.math.cos(a) * 3.5f, kotlin.math.sin(a) * 3.5f), 0.7f) }
    }
}
