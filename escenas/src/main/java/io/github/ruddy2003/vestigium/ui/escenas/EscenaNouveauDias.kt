package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.ACERA
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.CHAFLAN
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.ESCAPARATE
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.H
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.LARGO
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.N_ARRIBA
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.N_CHAFLAN
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.N_FRENTE
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.p
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.recortado
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.trazo
import io.github.ruddy2003.vestigium.ui.escenas.EscenaNouveau.Senal
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ALTO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.sombra
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Estacion
import io.github.ruddy2003.vestigium.vidas.Semilla
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Lo que dejan en la esquina los días del cuento y las estaciones, **pocas cosas y grandes** (todo **[Diseño propio]** a
 * partir de lo que dice el cuento ese día; nunca personas, solo lo que dejan):
 * - las obras (`obras_metro`, `obras_esquina`): la carretilla con su tierra amarilla y el montón que se derramó;
 * - la tormenta de abril: el agua que corre por el arroyo del bordillo, se sale a la acera y entra por la puerta;
 * - el metro recién abierto: el montón de adoquines que sobró junto a la barandilla; los faroles: la escalera de los que
 *   montaron los candelabros, recostada en el de la izquierda;
 * - la helada: la tela de hielo en el adoquín, en el charco y en las esquinas del vidrio;
 * - en primavera, el cubo de violetas junto a la puerta; en otoño, **las hojas pegadas al adoquín mojado**.
 * Los carteles nuevos con su cubo y su escalera están con la valla ([VallaNouveau.cuboYEscalera]).
 */
internal object DiasNouveau {
    private val C = ColorNouveau
    private val E = ESCAPARATE
    private val Q = CHAFLAN

    /** La carretilla de las obras (x, z del centro de la caja), con la rueda hacia la derecha; y el montón de tierra. */
    private val CARRETILLA = Offset(-0.25f, 5.4f)
    private val TIERRA = Offset(0.55f, 6.0f)
    /** El montón de adoquines que sobró, junto a la barandilla del metro. */
    private val ADOQUINES = Offset(2.05f, 6.1f)
    /** El cubo de violetas, al pie del machón, a la derecha del escalón de la puerta (en la planta del chaflán). */
    private const val VIOLETAS_S = 1.95f

    // ---------------------------------------------------------------- En el suelo (con el empedrado)

    /** Lo que va pintado en el suelo mismo: la escarcha, las hojas de otoño y el agua de la tormenta. */
    fun DrawScope.enElSuelo(v: MiradaNouveau) {
        if (v.escarcha > 0.02f) escarcha(v)
        if (v.m.ficha.estacion == Estacion.OTONO && v.nieve < 0.5f) hojas(v)
        if (v.hay(Senal.AGUA_EN_EL_BORDILLO)) arroyo(v)
    }

    /** La tela de hielo: el adoquín y las aceras, blanqueados y fríos; el charco, empañado; y los cristales de cerca que brillan. */
    private fun DrawScope.escarcha(v: MiradaNouveau) {
        val e = v.escarcha; val hielo = v.l.tono(C.ESCARCHA)
        drawRect(Brush.verticalGradient(0f to hielo.nv(0.18f * e), 0.4f to hielo.nv(0.32f * e), 1f to hielo.nv(0.46f * e), startY = H, endY = ALTO), Offset(0f, H), Size(ANCHO, ALTO - H))
        val az = Azar(Semilla.de("nouveau", "escarcha"))
        val brillo = lerp(hielo, Color.White, 0.6f)
        repeat(70) {
            val z = 3f + 6f * az.real() * az.real(); val x = az.entre(-2.5f, 3.5f) * z / 4f
            val q = p(x, 0f, z)
            if (q.y > H + 4f) drawCircle(brillo.nv(e * az.entre(0.3f, 0.8f)), (0.012f * CamaraNouveau.k(z)).coerceAtLeast(0.45f), q)
        }
    }

    /**
     * Las hojas de los plátanos en el suelo, en otoño: pocas mientras el árbol está lleno y muchas cuando ya se le cayeron;
     * con el suelo seco, arrimadas al bordillo; mojado, «se pegan a los adoquines», más oscuras y con su brillo.
     */
    private fun DrawScope.hojas(v: MiradaNouveau) {
        val cuantas = ((1f - v.hojas) * 46f + 8f).toInt()
        val az = Azar(v.m.semilla("hojas en el suelo"))
        val tonos = listOf(C.ORO, C.TIERRA, lerp(C.TIERRA, C.TRONCO, 0.45f), lerp(C.ORO, C.PIEDRA_CALIDA, 0.5f))
        val w = v.mojado
        repeat(cuantas) {
            // Más cerca de los árboles y del arroyo de la valla; algunas en el adoquín de delante.
            val cerca = az.real() < 0.35f
            val z = if (cerca) az.entre(3f, 6.5f) else az.entre(6.5f, 12f)
            val x = if (cerca) az.entre(-1.6f, 2.6f) else az.entre(-0.4f, CamaraNouveau.derecha(z) - 0.2f)
            val k = CamaraNouveau.k(z); val q = p(x, 0.005f, z)
            val c = lerp(v.cara(tonos[az.entero(tonos.size)], N_ARRIBA, CamaraNouveau.lejos(z)), v.l.tono(C.MOJADO), 0.3f * w)
            val a = az.entre(0f, 3.14f); val l = 0.13f * k; val an = 0.06f * k
            val dx = cos(a) * l; val dy = sin(a) * l * 0.35f
            drawPath(poligono(Offset(q.x - dx, q.y - dy), Offset(q.x + dy * 0.6f, q.y - an * 0.5f), Offset(q.x + dx, q.y + dy), Offset(q.x - dy * 0.6f, q.y + an * 0.5f)), c.nv(0.9f))
            if (w > 0.3f && az.real() < 0.5f) drawLine(lerp(v.l.medio, Color.White, 0.4f).nv(0.4f * w), Offset(q.x - dx * 0.5f, q.y - dy * 0.5f - 0.4f), Offset(q.x + dx * 0.3f, q.y + dy * 0.3f - 0.4f), 0.5f)
        }
    }

    /**
     * La tormenta de abril: el arroyo del bordillo del taller lleno y corriendo (una tira clara con el cielo y sus hilos de
     * corriente), que se sale por la esquina y cruza la acera hasta el escalón de la puerta, por donde entra.
     */
    private fun DrawScope.arroyo(v: MiradaNouveau) {
        val agua = lerp(v.l.tono(C.MOJADO), lerp(v.l.medio, v.l.bajo, 0.5f), 0.42f)
        val pts = CalleNouveau.BORDILLO_TALLER.filter { it.y in 2.8f..12f }
        if (pts.size >= 2) {
            fun normal(i: Int): Offset {
                val a = pts[maxOf(i - 1, 0)]; val b = pts[minOf(i + 1, pts.size - 1)]
                val dx = b.x - a.x; val dz = b.y - a.y; val lg = hypot(dx, dz).coerceAtLeast(1e-3f)
                return Offset(dz / lg, -dx / lg)
            }
            val pie = pts.map { V3(it.x, 0.01f, it.y) }
            val fuera = pts.indices.map { i -> val n = normal(i); V3(pts[i].x + n.x * 0.32f, 0.01f, pts[i].y + n.y * 0.32f) }
            val tira = recortado(pie + fuera.reversed())
            if (tira.size >= 3) drawPath(poligono(tira.map { p(it) }), agua.nv(0.85f))
            // Los hilos de la corriente, a lo largo, con el cielo.
            val hilo = lerp(agua, Color.White, 0.35f)
            for (f in listOf(0.1f, 0.2f)) for (i in 0 until pts.size - 1) {
                if ((i + (f * 10).toInt()) % 3 == 0) continue
                val n0 = normal(i); val n1 = normal(i + 1)
                val a = V3(pts[i].x + n0.x * f, 0.012f, pts[i].y + n0.y * f); val b = V3(pts[i + 1].x + n1.x * f, 0.012f, pts[i + 1].y + n1.y * f)
                drawLine(hilo.nv(0.5f), p(a), p(b), 0.6f, StrokeCap.Round)
            }
        }
        // La lámina que cruza la acera, de la esquina al escalón, con el reflejo de la luz del escaparate.
        val lamina = trazo(Q.en(1.2f, ACERA + 0.005f, 0.3f), Q.en(2.05f, ACERA + 0.005f, 0.3f), E.en(0.8f, ACERA + 0.005f, 1.2f), E.en(0.9f, ACERA + 0.005f, 2.5f), Q.en(1.6f, ACERA + 0.005f, 2.6f), Q.en(0.4f, ACERA + 0.005f, 2.0f))
        drawPath(lamina, agua.nv(0.45f))
        val lampara = HorasNouveau.lampara(v.m)
        if (lampara > 0.05f) mancha(E.p(0.6f, ACERA, 1.3f), 16f, 3f, C.LAMPARA, 0.4f * lampara)
        drawLine(lerp(agua, Color.White, 0.55f).nv(0.8f), Q.p(1.0f, 0.31f, 0.2f), Q.p(1.9f, 0.31f, 0.2f), 1f)
    }

    // ---------------------------------------------------------------- En la esquina (con la entrada del metro)

    /**
     * Lo de la esquina: la carretilla de las obras (el día que empiezan, con su tierra derramada; mientras dura la cerca de
     * obra, sola, a su lado), los adoquines que sobraron y la escalera del candelabro.
     */
    fun DrawScope.enLaEsquina(v: MiradaNouveau) {
        if (v.hay(Senal.CARRETILLA)) { montonDeTierra(v); carretilla(v) } else if (v.metro == EscenaNouveau.Metro.OBRAS_ESQUINA) carretilla(v)
        if (v.hay(Senal.ADOQUINES_SUELTOS)) adoquines(v)
        if (v.hay(Senal.ESCALERA_EN_EL_CANDELABRO) && v.metro == EscenaNouveau.Metro.FAROLES) escalera(v, V3(-0.62f, ACERA, 8.45f), V3(-0.1f, 3.25f, 8.92f), 0.4f)
    }

    /** La tierra amarilla que se derramó al lado de la carretilla: un montón bajo con su lado de luz. */
    private fun DrawScope.montonDeTierra(v: MiradaNouveau) {
        val t = TIERRA; val k = CamaraNouveau.k(t.y); val pie = p(t.x, 0f, t.y)
        mancha(Offset(pie.x, pie.y + 0.04f * k), 0.75f * k, 0.13f * k, lerp(v.cara(C.ADOQUIN, N_ARRIBA), C.NOCHE, 0.5f), 0.5f)
        val cuerpo = poligono(List(14) { i -> val a = 3.1416f * i / 13f; Offset(pie.x - cos(a) * 0.62f * k, pie.y - sin(a) * (0.36f + 0.05f * sin(5f * a)) * k) })
        drawPath(cuerpo, v.cara(C.TIERRA, V3(0f, 0.6f, -0.8f)))
        drawPath(poligono(List(8) { i -> val a = 3.1416f * (i / 7f) * 0.5f; Offset(pie.x + v.r.lat.coerceIn(-1f, 1f) * 0.1f * k - cos(a) * 0.42f * k, pie.y - sin(a) * 0.3f * k - 0.03f * k) }), v.cara(lerp(C.TIERRA, Color.White, 0.15f), V3(0.4f * v.sol.dir.x, 0.8f, -0.4f)).nv(0.6f))
    }

    /**
     * La carretilla de las obras, de perfil, con la rueda hacia la calle: la caja de tablas en artesa con su carga de tierra
     * amarilla, la rueda de hierro, las dos patas y los brazos que bajan hacia quien mira.
     */
    private fun DrawScope.carretilla(v: MiradaNouveau) {
        val o = CARRETILLA; val k = CamaraNouveau.k(o.y)
        fun w(x: Float, y: Float, d: Float) = V3(o.x + x, y, o.y + d)
        val madera = lerp(C.TABLA, C.INTERIOR, 0.35f)
        val lado = v.cara(madera, N_FRENTE); val dentro = v.cara(lerp(madera, C.NOCHE, 0.3f), N_ARRIBA)
        mancha(p(w(0f, 0f, 0f)), 0.75f * k, 0.12f * k, lerp(v.cara(C.ADOQUIN, N_ARRIBA), C.NOCHE, 0.55f), 0.55f)
        // Los brazos y las patas (del lado de lejos, más oscuros).
        val hierro = v.cara(C.HIERRO_OSC, N_FRENTE)
        for ((d, c) in listOf(0.26f to lerp(lado, C.NOCHE, 0.3f), -0.26f to lado)) {
            drawLine(c, p(w(0.5f, 0.32f, d)), p(w(-1.05f, 0.5f, d)), 0.05f * k, StrokeCap.Round)
            drawLine(lerp(c, C.NOCHE, 0.2f), p(w(-0.32f, 0.4f, d)), p(w(-0.38f, 0f, d)), 0.04f * k, StrokeCap.Round)
        }
        // La caja: la cara de atrás (dentro), la carga de tierra y la cara de delante (de cerca).
        drawPath(trazo(w(-0.42f, 0.56f, 0.3f), w(0.36f, 0.56f, 0.3f), w(0.5f, 0.6f, 0f), w(0.36f, 0.56f, -0.3f), w(-0.42f, 0.56f, -0.3f)), dentro)
        val tierra = v.cara(C.TIERRA, V3(0.2f, 0.85f, -0.4f))
        drawPath(poligono(List(10) { i -> val a = 3.1416f * i / 9f; p(w(-0.02f - cos(a) * 0.4f, 0.56f + sin(a) * 0.2f, -0.05f)) }), tierra)
        drawPath(trazo(w(-0.42f, 0.56f, -0.3f), w(0.36f, 0.56f, -0.3f), w(0.5f, 0.6f, -0.28f), w(0.2f, 0.3f, -0.22f), w(-0.3f, 0.3f, -0.22f)), lado)
        drawLine(lerp(lado, Color.White, 0.25f).nv(0.8f), p(w(-0.42f, 0.56f, -0.3f)), p(w(0.36f, 0.56f, -0.3f)), 0.025f * k)
        // La rueda de hierro, delante, con su cubo.
        val c0 = p(w(0.5f, 0.19f, 0f)); val r = 0.19f * k
        drawCircle(hierro, r, c0, style = Stroke(0.05f * k))
        for (i in 0 until 6) { val a = i / 6f * 6.2832f; drawLine(hierro.nv(0.8f), c0, Offset(c0.x + cos(a) * r, c0.y + sin(a) * r), 0.02f * k) }
        drawCircle(hierro, 0.04f * k, c0)
    }

    /** Los adoquines que sobraron al poner la barandilla: un montón bajo de piedras con sus caras de luz. */
    private fun DrawScope.adoquines(v: MiradaNouveau) {
        val o = ADOQUINES; val k = CamaraNouveau.k(o.y)
        val granito = lerp(C.ADOQUIN, C.PIEDRA, 0.25f)
        val pie = p(o.x, ACERA, o.y)
        mancha(Offset(pie.x, pie.y + 0.03f * k), 0.6f * k, 0.1f * k, lerp(v.cara(C.LOSA, N_ARRIBA), C.NOCHE, 0.5f), 0.5f)
        val az = Azar(Semilla.de("nouveau", "adoquines"))
        for (fila in 0..2) {
            val n = 4 - fila
            for (i in 0 until n) {
                val x = o.x - 0.07f * n + i * 0.16f + az.entre(-0.02f, 0.02f); val y = ACERA + fila * 0.11f; val z = o.y + az.entre(-0.05f, 0.05f)
                drawPath(trazo(V3(x, y, z), V3(x + 0.14f, y, z), V3(x + 0.14f, y + 0.11f, z), V3(x, y + 0.11f, z)), v.cara(granito, N_FRENTE).let { lerp(it, C.NOCHE, az.entre(0f, 0.15f)) })
                drawPath(trazo(V3(x, y + 0.11f, z), V3(x + 0.14f, y + 0.11f, z), V3(x + 0.14f, y + 0.11f, z + 0.14f), V3(x, y + 0.11f, z + 0.14f)), v.cara(lerp(granito, Color.White, 0.1f), N_ARRIBA))
            }
        }
    }

    /** Una escalera de mano de [pie] a [punta] (sus dos largueros a ±[ancho]/2), con su luz. */
    private fun DrawScope.escalera(v: MiradaNouveau, pie: V3, punta: V3, ancho: Float) {
        val madera = v.cara(lerp(C.TABLA, C.PIEDRA_CALIDA, 0.3f), N_FRENTE, 0.05f, 0.5f * v.farolMetro)
        val oscura = lerp(madera, C.NOCHE, 0.3f)
        val a0 = V3(pie.x - ancho / 2f, pie.y, pie.z); val a1 = V3(punta.x - ancho * 0.4f, punta.y, punta.z)
        val b0 = V3(pie.x + ancho / 2f, pie.y, pie.z); val b1 = V3(punta.x + ancho * 0.4f, punta.y, punta.z)
        val pasos = ((punta.y - pie.y) / 0.3f).toInt()
        for (i in 1 until pasos) {
            val t = i / pasos.toFloat()
            fun en(a: V3, b: V3) = V3(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t, a.z + (b.z - a.z) * t)
            drawLine(oscura, p(en(a0, a1)), p(en(b0, b1)), 0.9f)
        }
        val k = CamaraNouveau.k(pie.z)
        drawLine(madera, p(a0), p(a1), 0.05f * k, StrokeCap.Round); drawLine(madera, p(b0), p(b1), 0.05f * k, StrokeCap.Round)
        drawLine(lerp(madera, Color.White, 0.25f).nv(0.6f), p(b0), p(b1), 0.015f * k)
    }

    // ---------------------------------------------------------------- Al pie de la valla

    /** Al pie de la valla: el cubo y la escalera de los carteles nuevos. */
    fun DrawScope.alPieDeLaValla(v: MiradaNouveau) {
        with(VallaNouveau) { cuboYEscalera(v) }
    }

    // ---------------------------------------------------------------- En la puerta del taller

    /**
     * En la puerta: el cubo de violetas en primavera; el día de la helada, la escarcha en las esquinas del vidrio; y con la
     * acera mojada y la lámpara encendida, su luz en el agua.
     */
    fun DrawScope.enLaPuerta(v: MiradaNouveau) {
        luzEnLaAcera(v)
        if (v.m.ficha.estacion == Estacion.PRIMAVERA) violetas(v)
        if (v.escarcha > 0.02f) vidrioHelado(v)
    }

    /**
     * La lámpara del taller en la acera mojada: la mancha tibia delante del vidrio y su reflejo largo, roto por las losas.
     * El día del dibujo bajo la lluvia, entera.
     */
    private fun DrawScope.luzEnLaAcera(v: MiradaNouveau) {
        val lam = HorasNouveau.lampara(v.m); val w = v.mojado
        if (lam <= 0.05f || w <= 0.3f) return
        val f = lam * w * (if (v.hay(Senal.FAROLES_BAJO_LA_LLUVIA)) 1f else 0.55f)
        val az = Azar(Semilla.de("nouveau", "luz en la acera"))
        mancha(E.p(LARGO / 2f, ACERA, 0.8f), 1.7f * CamaraNouveau.k(E.z(LARGO / 2f, 0.8f)), 0.3f * CamaraNouveau.k(E.z(LARGO / 2f, 0.8f)), C.LAMPARA, 0.32f * f)
        // Solo en la acera: el bordillo corta el reflejo.
        with(CalleNouveau) {
            clipPath(planta(CASAS_TALLER + BORDILLO_TALLER, ACERA)) {
                var s = 0.5f
                while (s < LARGO - 0.35f) {
                    val pie = espejo(E.en(s, 0.65f, 0.05f), ACERA)
                    val largo = (0.75f * (espejo(E.en(s, 2.4f, 0.05f), ACERA).y - pie.y)).coerceAtMost(58f)
                    estela(pie, 0.36f * CamaraNouveau.k(E.z(s)), largo, C.LAMPARA, 0.34f * f, az)
                    s += 0.55f
                }
            }
        }
    }

    /** El cubo de violetas de la florista, junto al escalón: el cubo de cinc y el ramillete apretado, iris y malva. */
    private fun DrawScope.violetas(v: MiradaNouveau) {
        val pie = Q.p(VIOLETAS_S, ACERA, 0.42f); val k = CamaraNouveau.k(Q.en(VIOLETAS_S, 0f, 0.42f).z)
        val zinc = v.cara(C.CINC, N_CHAFLAN)
        mancha(Offset(pie.x, pie.y + 0.02f * k), 0.24f * k, 0.05f * k, lerp(v.cara(C.LOSA, N_ARRIBA), C.NOCHE, 0.5f), 0.55f)
        val boca = pie.y - 0.3f * k
        drawPath(poligono(Offset(pie.x - 0.11f * k, pie.y), Offset(pie.x + 0.11f * k, pie.y), Offset(pie.x + 0.14f * k, boca), Offset(pie.x - 0.14f * k, boca)), zinc)
        drawLine(lerp(zinc, Color.White, 0.3f).nv(0.7f), Offset(pie.x - 0.14f * k, boca), Offset(pie.x + 0.14f * k, boca), 0.02f * k)
        // El ramillete: las hojas debajo y las flores en un domo, con su lado de luz.
        val hoja = v.cara(C.SALVIA_OSC, N_CHAFLAN)
        drawOval(hoja, Offset(pie.x - 0.2f * k, boca - 0.12f * k), Size(0.4f * k, 0.18f * k))
        val az = Azar(Semilla.de("nouveau", "violetas"))
        repeat(16) {
            val a = az.entre(3.3f, 6.1f); val r = az.entre(0.03f, 0.15f)
            val q = Offset(pie.x + cos(a) * r * k, boca - 0.06f * k + sin(a) * r * 0.75f * k)
            val col = if (az.real() < 0.6f) C.IRIS else C.MALVA
            drawCircle(v.cara(col, if (q.x > pie.x) V3(0.5f, 0.6f, -0.6f) else N_CHAFLAN), 0.035f * k, q)
        }
    }

    /** La escarcha en las esquinas de abajo del vidrio del escaparate: abanicos de agujas blancas. */
    private fun DrawScope.vidrioHelado(v: MiradaNouveau) {
        val blanco = lerp(v.l.tono(C.ESCARCHA), Color.White, 0.3f)
        for ((s, lado) in listOf(0.22f to 1f, LARGO - 0.24f to -1f)) {
            val o = E.p(s, 0.68f, 0.26f); val k = CamaraNouveau.k(E.en(s, 0f, 0.26f).z)
            mancha(Offset(o.x + lado * 0.2f * k, o.y - 0.1f * k), 0.4f * k, 0.2f * k, blanco, 0.35f * v.escarcha)
            for (i in 0 until 9) {
                val a = -1.57f + lado * (0.2f + i * 0.14f); val l = (0.25f + 0.25f * ((i * 7) % 4) / 3f) * k
                drawLine(blanco.nv(0.55f * v.escarcha), o, Offset(o.x + cos(a) * l * lado * lado, o.y + sin(a) * l), 0.5f)
            }
        }
    }

    // ---------------------------------------------------------------- Las sombras (dentro de la capa de la calle)

    /** Las sombras de lo de los días: la carretilla y su montón y los adoquines. */
    fun DrawScope.sombras(v: MiradaNouveau, c: Color) {
        val s = v.sol
        fun bulto(o: Offset, suelo: Float, alto: Float, ancho: Float) {
            val pie = V3(o.x, suelo, o.y); val punta = s.cae(V3(o.x, alto, o.y), suelo, 6f)
            val pts = recortado(listOf(V3(pie.x - ancho, suelo, pie.z), V3(pie.x + ancho, suelo, pie.z), V3(punta.x + ancho * 0.6f, suelo, punta.z), V3(punta.x - ancho * 0.6f, suelo, punta.z)))
            if (pts.size >= 3) sombra(poligono(pts.map { p(it) }), c)
        }
        if (v.hay(Senal.CARRETILLA)) { bulto(CARRETILLA, 0f, 0.65f, 0.5f); bulto(TIERRA, 0f, 0.36f, 0.5f) }
        else if (v.metro == EscenaNouveau.Metro.OBRAS_ESQUINA) bulto(CARRETILLA, 0f, 0.65f, 0.5f)
        if (v.hay(Senal.ADOQUINES_SUELTOS)) bulto(ADOQUINES, ACERA, ACERA + 0.33f, 0.3f)
    }
}
