package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.EscenaColonos.Senal
import io.github.ruddy2003.vestigium.ui.escenas.MuroColonos.Tramo
import io.github.ruddy2003.vestigium.ui.escenas.PiezasColonos.alambre
import io.github.ruddy2003.vestigium.ui.escenas.PiezasColonos.farol
import io.github.ruddy2003.vestigium.ui.escenas.SitioColonos.MURO_E
import io.github.ruddy2003.vestigium.ui.escenas.SitioColonos.PORTON_ANCHO
import io.github.ruddy2003.vestigium.ui.escenas.SitioColonos.PORTON_N
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.humo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.resplandor
import io.github.ruddy2003.vestigium.vidas.Azar

/**
 * Lo que va en el muro además de su materia: el portón con su bombilla (y, según los días, sus cadenas, el carro
 * atravesado, el banco y el sombrero, la lista de guardias), el hueco del este con el carro volcado y el alambre, la tabla
 * de la flecha, el fuego del 2 de agosto de 2029, la carretilla de la piedra y los faroles de la guardia.
 */
internal object MuroCosasColonos {
    private val C = ColorColonos
    /** La normal de la cara de dentro del muro del este, en el mundo: la del tramo recto y la del muro en el norte [n]. */
    private val CARA = SitioColonos.mundo(V3(-1f, 0f, 0f))
    private fun cara(n: Float): V3 = MuroColonos.normal(MuroColonos.sDe(n))

    /** Un punto junto al portón, en la línea del tramo recto (las cosas grandes de dentro: el carro, los fardos). */
    private fun r(n: Float, alto: Float, adentro: Float = 0f) = MuroColonos.enRecto(n, alto, adentro)

    /** Dónde está en el muro del este el punto del norte [n] a [alto] metros, [adentro] hacia el pueblo. */
    private fun e(n: Float, alto: Float, adentro: Float = 0f) = MuroColonos.enEste(n, alto, adentro)

    /** El portón: dos hojas de tablas con su travesaño en zeta, entre dos postes más altos; abierto cuando sale la cuadrilla. */
    fun DrawScope.porton(v: VistaColonos, t: Tramo, pinta: (Color) -> Color, k: Float) {
        val n0 = PORTON_N - PORTON_ANCHO / 2f; val n1 = PORTON_N + PORTON_ANCHO / 2f
        val abierto = Senal.PORTON_ABIERTO in v.senales || Senal.CARROS_EN_EL_PORTON in v.senales || Senal.CAMINO_AL_ARROYO in v.senales
        for (n in listOf(n0, n1)) PiezasColonos.run { poste(e(n, 2.75f), e(n, 0f), (0.16f * k).coerceIn(1f, 3f), pinta(C.PINO), pinta(C.TABLA_OSC)) }
        if (abierto) {
            // Las hojas, abiertas hacia dentro; por el hueco se ve el llano.
            for ((n, dir) in listOf(n0 to 1f, n1 to -1f)) drawPath(poligono(e(n, 2.3f), e(n + 0.3f * dir, 2.3f, 0.95f), e(n + 0.3f * dir, 0.1f, 0.95f), e(n, 0.1f)), pinta(lerp(C.TABLA, C.PINO, 0.2f)))
            return
        }
        for ((a, b) in listOf(n0 to PORTON_N, PORTON_N to n1)) {
            drawPath(poligono(e(a, 2.3f), e(b, 2.3f), e(b, 0.08f), e(a, 0.08f)), pinta(lerp(C.TABLA, C.PINO, 0.25f)))
            for (i in 1 until 5) { val n = a + (b - a) * i / 5f; drawLine(pinta(C.TABLA_OSC), e(n, 2.3f), e(n, 0.08f), 0.4f) }
            drawLine(pinta(C.TABLA_OSC), e(a, 0.4f), e(b, 1.9f), (0.1f * k).coerceIn(0.6f, 2f))
            for (h in listOf(0.4f, 1.9f)) drawLine(pinta(C.TABLA_OSC), e(a, h), e(b, h), (0.1f * k).coerceIn(0.6f, 2f))
        }
        if (Senal.CADENAS in v.senales) {
            // Las cadenas del asedio, de poste a poste, en dos vueltas.
            for (h in listOf(1.0f, 1.4f)) drawPath(alambre(e(n0, h, 0.05f), e(n1, h, 0.05f), 2.5f), pinta(C.LAMINA_OSC), style = Stroke((0.05f * k).coerceIn(0.6f, 1.4f)))
        }
    }

    /** La tabla gris de la flecha («que señala hacia algún sitio que ya no existe»), en el tramo que cerró el hueco. */
    fun DrawScope.tablaDeLaFlecha(v: VistaColonos, t: Tramo, pinta: (Color) -> Color, k: Float) {
        val s0 = t.s0 + (t.s1 - t.s0) * 0.25f; val s1 = s0 + 1.6f
        val p = { s: Float, h: Float -> MuroColonos.p(s, h, 0.02f) }
        val recien = Senal.TABLA_RECIEN_CLAVADA in v.senales
        drawPath(poligono(p(s0, 1.35f), p(s1, 1.38f), p(s1, 1.05f), p(s0, 1.02f)), pinta(if (recien) lerp(C.TABLA, C.CAL, 0.35f) else lerp(C.TABLA, C.CAL, 0.2f)))
        // La flecha: un trazo con su punta, de pintura blanca vieja.
        val a = p(s0 + 0.25f, 1.2f); val b = p(s1 - 0.25f, 1.21f)
        drawLine(pinta(C.CAL), a, b, (0.06f * k).coerceIn(0.5f, 1.4f))
        val dir = (b - a).let { it / it.getDistance().coerceAtLeast(0.1f) }; val nrm = Offset(-dir.y, dir.x) * (0.1f * k)
        drawPath(poligono(b + dir * (0.12f * k), b + nrm, b - nrm), pinta(C.CAL))
    }

    /**
     * El muro que arde [Diseño propio]: el cuerpo del fuego, una masa baja y redonda a lo largo del canto (clara en la
     * raíz, naranja y roja arriba, **sin puntas de sierra**), con unas pocas lenguas redondas que el viento tumba; las
     * tablas ennegrecidas con grietas encendidas, las brasas caídas al pie y el humo, negro arriba y alumbrado por
     * debajo. El fuego nace en lo alto de las tablas y su pie se deshace en ellas. De día se ve menos vivo y el humo
     * manda.
     */
    fun DrawScope.fuego(v: VistaColonos, t: Tramo, alto: Float) {
        val az = SitioColonos.fijo("fuego", t.semilla)
        val (e0, n0) = MuroColonos.punto((t.s0 + t.s1) / 2f); val k = SitioColonos.k(e0, n0)
        val noche = v.noche.coerceIn(0f, 1f); val viva = 0.6f + 0.4f * noche
        val brio = az.entre(0.8f, 1.4f)
        // Las tablas que arden se ennegrecen: carbón arriba, donde nace el fuego, que se aclara hacia el pie. Sobre ese
        // oscuro se leen las grietas encendidas, y la cara no queda como una pantalla clara.
        val mitad = (t.s0 + t.s1) / 2f
        val cara = poligono(MuroColonos.p(t.s0, 0f), MuroColonos.p(t.s1, 0f), MuroColonos.p(t.s1, alto), MuroColonos.p(t.s0, alto))
        val carbon = Color(0xFF231812)
        drawPath(cara, Brush.verticalGradient(0f to carbon.copy(alpha = 0.85f), 0.55f to carbon.copy(alpha = 0.6f), 1f to carbon.copy(alpha = 0.3f), startY = MuroColonos.p(mitad, alto).y, endY = MuroColonos.p(mitad, 0f).y))
        // Las grietas encendidas en las tablas que arden, y las brasas caídas al pie.
        val cuantas = ((t.s1 - t.s0) / 0.3f).toInt().coerceAtLeast(2)
        for (i in 0 until cuantas) {
            val s = t.s0 + (t.s1 - t.s0) * (i + 0.5f) / cuantas
            drawLine(Color(0xFFFF7A2A).copy(alpha = az.entre(0.35f, 0.8f) * viva), MuroColonos.p(s, alto * az.entre(0.05f, 0.35f)), MuroColonos.p(s + az.entre(-0.06f, 0.06f), alto * az.entre(0.5f, 0.95f)), (0.03f * k).coerceIn(0.4f, 1.3f))
            val b = MuroColonos.p(s + az.entre(-0.1f, 0.1f), 0f, az.entre(0.1f, 0.7f)); val r = az.entre(0.03f, 0.08f) * k
            drawOval(Color(0xFFFF8A3A).copy(alpha = 0.85f * viva), Offset(b.x - r, b.y - r * 0.4f), Size(r * 2f, r * 0.8f))
        }
        resplandor(MuroColonos.p(mitad, alto), 3f * k * brio, 0.32f * viva, Color(0xFFFF8A2A))
        // El humo: negro arriba y que el viento tumba; su panza, alumbrada por el fuego.
        val medio = MuroColonos.p((t.s0 + t.s1) / 2f, alto + brio * 1.3f)
        humo(v.l, medio, 90f, 36f, 0f, viento = 0.6f, oscuro = 0.85f, lejos = 0.2f, semilla = t.semilla, bocanadas = 8, fuerza = 0.9f)
        with(LuzColonos) { mancha(medio + Offset(4f, 3f), 1.9f * k * brio, 0.8f * k * brio, C.LUMBRE, 0.28f + 0.17f * noche) }
        // El cuerpo y las lenguas, en tres capas: de la más ancha y roja a la más chica y clara (el corazón).
        val capas = listOf(Triple(1f, 0.85f, listOf(0xFFB0301A, 0xFFE0581E, 0xFFF39A3A)), Triple(0.7f, 0.9f, listOf(0xFFE4601E, 0xFFF6A040, 0xFFFFD27A)), Triple(0.38f, 0.95f, listOf(0xFFFFC060, 0xFFFFE6A8, 0xFFFFF6DC)))
        for ((escala, alfa, colores) in capas) llama(t, alto, k, brio * escala, alfa * viva, colores.map { Color(it) }, az)
    }

    /**
     * Una capa del fuego: el lomo de la llama a lo largo del tramo, con el borde de arriba suave (una curva que pasa por
     * todas las alturas sin quebrarse: sin dientes) y dos o tres lenguas: bultos redondos y anchos (campanas de medio
     * metro), en el mismo sitio en las tres capas, tumbados hacia donde va el viento (más cuanto más altos: sin picos).
     */
    @Suppress("UNUSED_PARAMETER")
    private fun DrawScope.llama(t: Tramo, alto: Float, k: Float, sube: Float, alfa: Float, colores: List<Color>, az: Azar) {
        // Cada tramo se mete un poco en los de al lado y baja poco en sus puntas: el fuego de dos tramos seguidos es uno.
        val s0 = t.s0 - 0.25f; val s1 = t.s1 + 0.25f; val largo = s1 - s0
        // Lejos, el muro se ve de canto y un metro de muro mide en el lienzo mucho menos que un metro de alto: las lenguas
        // se ensanchan otro tanto, para que de lejos sigan siendo bultos redondos y no una fila de campanas delgadas.
        val medio = (t.s0 + t.s1) / 2f
        val escorzo = (MuroColonos.p(medio + 0.5f, alto) - MuroColonos.p(medio - 0.5f, alto)).getDistance()
        val ancho = (k / escorzo.coerceAtLeast(0.01f)).coerceIn(1f, 3f)
        val sitio = SitioColonos.fijo("lenguas", t.semilla)
        val lenguas = (0 until 1 + (sitio.real() * 3f).toInt()).map { Triple(s0 + largo * sitio.entre(0.15f, 0.85f), sitio.entre(0.22f, 0.6f) * ancho, sitio.entre(0.3f, 1f)) }
        val lomo = sitio.entre(0.25f, 0.38f)
        val pasos = (largo / 0.1f).toInt().coerceIn(8, 40)
        val tope = (0..pasos).map { i ->
            val u = i / pasos.toFloat(); val s = s0 + largo * u; val orilla = 0.5f + 0.5f * (minOf(u, 1f - u) * 4f).coerceAtMost(1f)
            val bultos = lenguas.sumOf { (c, a, h) -> val d = (s - c) / a; (h * kotlin.math.exp(-d * d)).toDouble() }.toFloat()
            val sobre = sube * orilla * (lomo + 0.05f * kotlin.math.sin(u * 11f + lomo * 20f) + bultos)
            MuroColonos.p(s, alto + sobre) + Offset(0.12f * k * sobre, 0f)
        }
        // La raíz, en lo alto de las tablas, y el pie del fuego se deshace en ellas: nada de una pantalla clara con borde.
        val raiz = (0..pasos).map { i -> MuroColonos.p(s0 + (s1 - s0) * i / pasos.toFloat(), alto * 0.8f) }
        val forma = Path().apply {
            moveTo(raiz[0].x, raiz[0].y); lineTo(tope[0].x, tope[0].y)
            for (i in 0 until pasos) {
                val a = tope[i]; val b = tope[i + 1]; val antes = tope[maxOf(0, i - 1)]; val luego = tope[minOf(pasos, i + 2)]
                cubicTo(a.x + (b.x - antes.x) / 6f, a.y + (b.y - antes.y) / 6f, b.x - (luego.x - a.x) / 6f, b.y - (luego.y - a.y) / 6f, b.x, b.y)
            }
            for (q in raiz.reversed()) lineTo(q.x, q.y)
            close()
        }
        // El degradado corre de lo más alto a la línea de la raíz (de través a ella, no en vertical): así toda la raíz
        // queda en cero aunque el muro baje en fuga, y no deja borde.
        val r0 = raiz.first(); val linea = raiz.last() - r0
        var arribaDe = Offset(linea.y, -linea.x) / linea.getDistance().coerceAtLeast(0.01f); if (arribaDe.y > 0f) arribaDe = -arribaDe
        val alzada = tope.maxOf { (it.x - r0.x) * arribaDe.x + (it.y - r0.y) * arribaDe.y }.coerceAtLeast(1f)
        val pie = (r0 + raiz.last()) / 2f
        drawPath(forma, Brush.linearGradient(0f to colores[0].copy(alpha = alfa * 0.8f), 0.45f to colores[1].copy(alpha = alfa), 0.8f to colores[2].copy(alpha = alfa * 0.4f), 1f to colores[2].copy(alpha = 0f), start = pie + arribaDe * alzada, end = pie))
    }

    /** La luz del incendio en lo que tiene delante: las casas, la tierra de la plaza y la panza de las nubes. */
    fun DrawScope.luzDelIncendio(v: VistaColonos) {
        val ardiendo = MuroColonos.TRAMOS.filter { MuroColonos.hecho(v.m, it) == MuroColonos.Hecho.ARDIENDO }; if (ardiendo.isEmpty()) return
        val pies = ardiendo.map { MuroColonos.p((it.s0 + it.s1) / 2f, 0f, 1.5f) }
        val centro = Offset(pies.map { it.x }.average().toFloat(), pies.map { it.y }.average().toFloat())
        val fuerza = 0.5f + 0.5f * v.noche
        with(LuzColonos) {
            mancha(centro, 170f, 80f, C.LUMBRE, 0.2f * fuerza)                                         // las casas y la plaza
            for (p in pies) mancha(p + Offset(-20f, 8f), 60f, 16f, Color(0xFFFF8A3A), 0.16f * fuerza)  // la tierra al pie
            mancha(Offset(centro.x, 46f), 190f, 60f, Color(0xFFFF9A50), 0.22f * fuerza)                // la panza de las nubes
        }
    }

    /** Las chispas del incendio, que suben y se apagan (lo vivo). */
    fun DrawScope.chispas(v: VistaColonos, reloj: Float) {
        for (t in MuroColonos.TRAMOS) if (MuroColonos.hecho(v.m, t) == MuroColonos.Hecho.ARDIENDO) {
            val (e0, n0) = MuroColonos.punto((t.s0 + t.s1) / 2f); val k = SitioColonos.k(e0, n0)
            for (i in 0 until 7) {
                val f = ((reloj * (0.22f + 0.04f * (i % 3)) + i * 0.618f + t.semilla * 0.13f) % 1f + 1f) % 1f
                val s = t.s0 + (t.s1 - t.s0) * ((i * 0.37f + t.semilla * 0.11f) % 1f)
                val q = MuroColonos.p(s, MuroColonos.alto(v.m, t) + 0.5f + 3.5f * f) + Offset(f * f * 0.9f * k + kotlin.math.sin(i * 2.1f + f * 6f) * 0.15f * k, 0f)
                drawCircle(Color(0xFFFFC870).copy(alpha = ((1f - f) * 0.9f).coerceIn(0f, 1f)), (0.04f * k).coerceIn(0.5f, 1.4f), q, blendMode = androidx.compose.ui.graphics.BlendMode.Plus)
            }
        }
    }

    /** Todo lo de los días y las épocas, en el muro y a su pie. */
    fun DrawScope.cosas(v: VistaColonos) {
        if (EscenaColonos.carroVolcado(v.m)) hueco(v)
        portonDeNoche(v)
        if (EscenaColonos.listaDeGuardias(v.m)) listaDeGuardias(v)
        if (EscenaColonos.bancoYSombrero(v.m)) bancoYSombrero(v)
        if (Senal.CADENAS in v.senales) asedio(v)
        if (EscenaColonos.carretilla(v.m) || Senal.ULTIMA_PIEDRA in v.senales) carretilla(v)
        if (Senal.FARDOS_EN_EL_PORTON in v.senales || Senal.CARROS_EN_EL_PORTON in v.senales || Senal.CARROS_DE_LOS_NUEVOS in v.senales) llegados(v)
        faroles(v)
    }

    /** El hueco del este: un carro volcado, con las ruedas al aire, y alambre de púas tendido; con la jauría, estacas afiladas. */
    private fun DrawScope.hueco(v: VistaColonos) {
        val n0 = SitioColonos.HUECO_DESDE; val n1 = SitioColonos.HUECO_HASTA; val k = SitioColonos.kp(SitioColonos.esteEn((n0 + n1) / 2f), (n0 + n1) / 2f)
        val pinta = { c: Color -> v.cara(c, cara((n0 + n1) / 2f), e((n0 + n1) / 2f, 0.6f), 0.1f) }
        // El carro volcado, bajo y corto (por encima y a los lados se ve el llano al sol): la caja de tablas de lado, con
        // sus tablas y su canto gastado, y las dos ruedas al aire.
        val c0 = n0 + 1.3f; val c1 = n1 - 1.5f
        val caja = poligono(e(c0, 0.62f, -0.2f), e(c1, 0.58f, -0.2f), e(c1, 0f, -0.1f), e(c0, 0f, -0.1f))
        drawPath(caja, pinta(lerp(C.TABLA, C.TABLA_OSC, 0.55f)))
        for (h in listOf(0.2f, 0.4f)) drawLine(pinta(C.NEGRA).copy(alpha = 0.5f), e(c0, h + 0.02f, -0.2f), e(c1, h - 0.02f, -0.2f), (0.03f * k).coerceIn(0.3f, 0.9f))
        drawLine(pinta(lerp(C.TABLA, C.PINO, 0.4f)), e(c0, 0.62f, -0.2f), e(c1, 0.58f, -0.2f), (0.05f * k).coerceIn(0.4f, 1.2f))
        for ((n, alto) in listOf(c1 - 0.15f to 0.86f, c0 + 0.2f to 0.84f)) {
            val rueda = e(n, alto, -0.1f); val r = 0.34f * k
            // Rayos de lado a lado (doce, para que la rueda se lea rueda y no otra cosa), el cubo y la llanta.
            for (i in 0 until 6) { val a = i * 0.5236f + 0.2f; val d = Offset(kotlin.math.cos(a), kotlin.math.sin(a)) * (r * 0.95f); drawLine(pinta(C.TABLA_OSC), rueda - d, rueda + d, (0.025f * k).coerceIn(0.35f, 0.8f)) }
            drawCircle(pinta(C.TABLA_OSC), r, rueda, style = Stroke((0.07f * k).coerceIn(0.6f, 1.6f)))
            drawCircle(pinta(C.LAMINA_OSC), (0.08f * k).coerceAtLeast(0.6f), rueda)
        }
        // El alambre de púas, en tres hilos de poste a poste; con la jauría, más alambre y estacas afiladas en la nieve.
        val jauria = Senal.HUELLAS_Y_ESTACAS in v.senales
        for (j in 0 until if (jauria) 5 else 2) drawPath(alambre(e(n0, 0.45f + 0.4f * j), e(n1, 0.45f + 0.4f * j), 1.2f), pinta(C.LAMINA_OSC).copy(alpha = 0.7f), style = Stroke(0.4f))
        if (jauria) {
            val az = SitioColonos.fijo("estacas")
            repeat(9) { val n = az.entre(n0, n1); val pie = e(n, 0f, -az.entre(0.2f, 1.2f)); drawLine(pinta(C.PINO), pie, pie + Offset(-0.2f * k, -0.9f * k), (0.06f * k).coerceIn(0.5f, 1.3f)) }
        }
    }

    /** La bombilla del portón ya la pinta la luz; aquí, su casquillo y su cable en el poste. */
    private fun DrawScope.portonDeNoche(v: VistaColonos) {
        val q = LuzColonos.dondeCuelga(HorasColonos.Bombilla.PORTON)
        val foco = SitioColonos.p(q.x, SitioColonos.suelo(q.x, q.z) + q.y, q.z)
        drawLine(v.cara(C.NEGRA, CARA, foco, 0.1f), foco, e(PORTON_N + PORTON_ANCHO / 2f, 2.75f), 0.4f)
        drawCircle(v.cara(C.LAMINA_OSC, CARA, foco, 0.1f), 0.8f, foco)
    }

    /** La tabla de la lista de guardias: rayas de carbón en filas (sin letras), junto al portón. */
    private fun DrawScope.listaDeGuardias(v: VistaColonos) {
        val n = PORTON_N + PORTON_ANCHO / 2f + 0.7f; val pinta = { c: Color -> v.cara(c, CARA, e(n, 1.4f), 0.1f) }
        drawPath(poligono(e(n, 1.7f, 0.03f), e(n + 0.7f, 1.7f, 0.03f), e(n + 0.7f, 1.15f, 0.03f), e(n, 1.15f, 0.03f)), pinta(if (Senal.LISTA_NUEVA in v.senales) lerp(C.PINO, C.CAL, 0.3f) else C.PINO))
        for (f in 0 until 4) drawLine(pinta(C.NEGRA), e(n + 0.08f, 1.6f - 0.12f * f, 0.04f), e(n + 0.5f - 0.08f * (f % 2), 1.6f - 0.12f * f, 0.04f), 0.4f)
    }

    /** El banco vacío y el sombrero de paja colgado de un clavo, junto al portón, «que nadie quita». */
    private fun DrawScope.bancoYSombrero(v: VistaColonos) {
        val n = PORTON_N - PORTON_ANCHO / 2f - 1.2f; val k = SitioColonos.kp(SitioColonos.esteEn(n), n)
        val pinta = { c: Color -> v.cara(c, cara(n), e(n, 0.5f), 0.1f) }
        drawPath(poligono(e(n - 0.7f, 0.45f, 0.5f), e(n + 0.6f, 0.45f, 0.5f), e(n + 0.6f, 0.45f, 0.15f), e(n - 0.7f, 0.45f, 0.15f)), pinta(C.PINO))
        for (s in listOf(n - 0.6f, n + 0.5f)) drawLine(pinta(C.TABLA_OSC), e(s, 0.45f, 0.45f), e(s, 0f, 0.45f), (0.06f * k).coerceIn(0.5f, 1.2f))
        val clavo = e(n + 0.1f, 1.55f, 0.02f)
        drawOval(pinta(C.ESPIGA), Offset(clavo.x - 0.28f * k, clavo.y - 0.06f * k), Size(0.56f * k, 0.18f * k))
        drawOval(pinta(lerp(C.ESPIGA, C.PINO, 0.3f)), Offset(clavo.x - 0.14f * k, clavo.y - 0.16f * k), Size(0.28f * k, 0.16f * k))
    }

    /** El asedio: el carro atravesado delante del portón, cubetas junto al muro y la lámina con el agujero a la altura de los ojos. */
    private fun DrawScope.asedio(v: VistaColonos) {
        val k = SitioColonos.kp(MURO_E, PORTON_N)
        val pinta = { c: Color -> v.cara(c, CARA, e(PORTON_N, 0.6f), 0.1f) }
        drawPath(poligono(r(PORTON_N - 1.6f, 1.0f, 1.4f), r(PORTON_N + 1.6f, 1.0f, 1.4f), r(PORTON_N + 1.6f, 0.45f, 1.4f), r(PORTON_N - 1.6f, 0.45f, 1.4f)), pinta(C.TABLA_OSC))
        for (n in listOf(PORTON_N - 1.1f, PORTON_N + 1.1f)) drawCircle(pinta(C.NEGRA), 0.4f * k, r(n, 0.4f, 1.5f), style = Stroke((0.07f * k).coerceIn(0.6f, 1.5f)))
        for (n in listOf(-3f, 1f, 5f, 15f)) { val q = e(n, 0f, 0.6f); drawRect(pinta(C.LAMINA), Offset(q.x - 0.15f * k, q.y - 0.35f * k), Size(0.3f * k, 0.35f * k)) }
        val agujero = e(PORTON_N + 3.2f, 1.55f, 0.02f); drawCircle(pinta(C.NEGRA), (0.05f * k).coerceAtLeast(0.6f), agujero)
    }

    /** La carretilla de una rueda y el montón de piedra redonda del arroyo, al pie del tramo donde se trabaja. */
    private fun DrawScope.carretilla(v: VistaColonos) {
        val siguiente = MuroColonos.TRAMOS.filter { MuroColonos.hecho(v.m, it) != MuroColonos.Hecho.PIEDRA && it.tipo != MuroColonos.Tipo.PORTON }.minByOrNull { it.orden }
        val s = siguiente?.let { (it.s0 + it.s1) / 2f } ?: 6f
        val (e0, n0) = MuroColonos.punto(s); val k = SitioColonos.k(e0, n0)
        val pinta = { c: Color -> v.cara(c, V3(-0.5f, 0.6f, -0.3f), MuroColonos.p(s, 0.4f, 1.5f), 0.1f) }
        val az = SitioColonos.fijo("piedras")
        repeat(12) { val q = MuroColonos.p(s + az.entre(-0.9f, 0.9f), az.entre(0f, 0.35f), az.entre(0.8f, 1.8f)); val r = 0.16f * k; drawOval(pinta(lerp(C.PIEDRA, C.CAL, az.entre(0f, 0.3f))), Offset(q.x - r, q.y - r * 0.75f), Size(2f * r, 1.5f * r)) }
        // El andamio: dos burros de palo pegados al tramo que se levanta, con su tablón, la cubeta de mezcla y piedras encima.
        if (siguiente != null && MuroColonos.hecho(v.m, siguiente) != MuroColonos.Hecho.PIEDRA) {
            val g = (0.05f * k).coerceIn(0.5f, 1.6f); val palo = pinta(lerp(C.TABLA, C.PINO, 0.3f)); val y = 1.25f
            for (d in listOf(-0.85f, 0.85f)) {
                val tope = MuroColonos.p(s + d, y, 0.85f)
                for (q in listOf(MuroColonos.p(s + d - 0.3f, 0f, 0.85f), MuroColonos.p(s + d + 0.3f, 0f, 0.85f), MuroColonos.p(s + d, 0f, 1.35f))) drawLine(palo, q, tope, g)
            }
            drawPath(poligono(MuroColonos.p(s - 1.25f, y, 0.62f), MuroColonos.p(s + 1.25f, y, 0.62f), MuroColonos.p(s + 1.25f, y, 1.08f), MuroColonos.p(s - 1.25f, y, 1.08f)), pinta(C.PINO))
            drawPath(poligono(MuroColonos.p(s - 1.25f, y, 1.08f), MuroColonos.p(s + 1.25f, y, 1.08f), MuroColonos.p(s + 1.25f, y - 0.08f, 1.08f), MuroColonos.p(s - 1.25f, y - 0.08f, 1.08f)), pinta(C.TABLA_OSC))
            val cubeta = MuroColonos.p(s + 0.5f, y, 0.85f); val rc = 0.16f * k
            drawRect(pinta(C.LAMINA_OSC), Offset(cubeta.x - rc, cubeta.y - rc * 1.4f), Size(rc * 2f, rc * 1.4f))
            drawOval(pinta(lerp(C.CAL, C.TIERRA, 0.4f)), Offset(cubeta.x - rc, cubeta.y - rc * 1.6f), Size(rc * 2f, rc * 0.5f))
            for (d in listOf(-0.6f, -0.3f)) { val q = MuroColonos.p(s + d, y + 0.08f, 0.85f); drawOval(pinta(C.PIEDRA), Offset(q.x - 0.13f * k, q.y - 0.1f * k), Size(0.26f * k, 0.18f * k)) }
        }
        val rueda = MuroColonos.p(s - 1.8f, 0.18f, 2.2f)
        drawPath(poligono(MuroColonos.p(s - 1.7f, 0.55f, 2.0f), MuroColonos.p(s - 0.7f, 0.6f, 2.0f), MuroColonos.p(s - 0.8f, 0.3f, 2.1f), MuroColonos.p(s - 1.6f, 0.3f, 2.1f)), pinta(lerp(C.LAMINA, C.OXIDO, 0.4f)))
        drawCircle(pinta(C.NEGRA), 0.18f * k, rueda)
        if (Senal.ULTIMA_PIEDRA in v.senales) {
            val q = MuroColonos.p(s, 2.3f, 0.1f); drawCircle(pinta(C.LADRILLO), 0.15f * k, q)
        }
    }

    /** Los que llegan: fardos y, los días de los carros, un carro con su toldo junto al portón, por dentro. */
    private fun DrawScope.llegados(v: VistaColonos) {
        val k = SitioColonos.kp(MURO_E - 3f, PORTON_N)
        val pinta = { c: Color -> v.cara(c, V3(-0.6f, 0.5f, -0.4f), r(PORTON_N, 0.5f, 3f), 0.1f) }
        for ((i, n) in listOf(PORTON_N - 1.5f, PORTON_N - 0.8f, PORTON_N + 1.4f).withIndex()) {
            val q = r(n, 0f, 2.2f + 0.3f * i); drawOval(pinta(if (i == 1) C.LADRILLO else C.GACETA), Offset(q.x - 0.3f * k, q.y - 0.4f * k), Size(0.6f * k, 0.45f * k))
        }
        if (Senal.CARROS_EN_EL_PORTON in v.senales || Senal.CARROS_DE_LOS_NUEVOS in v.senales) {
            drawPath(poligono(r(PORTON_N - 2.5f, 1.8f, 4f), r(PORTON_N + 0.8f, 1.8f, 4f), r(PORTON_N + 0.8f, 0.5f, 4f), r(PORTON_N - 2.5f, 0.5f, 4f)), pinta(C.GACETA))
            for (n in listOf(PORTON_N - 2f, PORTON_N + 0.3f)) drawCircle(pinta(C.NEGRA), 0.45f * k, r(n, 0.45f, 4.1f), style = Stroke(0.8f))
        }
    }

    /**
     * Los frascos-farol de la guardia en el andador: dos de noche, uno por nombre a lo largo del muro el día de los
     * nombres («una corona de luces pequeñas»), el de Nora, y ninguno en el asedio.
     */
    private fun DrawScope.faroles(v: VistaColonos) {
        val cuantos = HorasColonos.faroles(v.m); if (cuantos == 0 || v.encierro) return
        val sitios = if (cuantos >= 10) (0 until cuantos).map { 2.5f + it * 3.6f } else listOf(9f, 20f, 27f).take(cuantos)
        for (s in sitios) {
            val (e0, n0) = MuroColonos.punto(s); val k = SitioColonos.k(e0, n0)
            val q = MuroColonos.p(s, 1.5f, 0.3f)
            farol(q, (0.3f * k).coerceIn(1.6f, 5f), 1f, v.noche)
            resplandor(q, 1.8f * k, 0.3f * v.noche, C.BOMBILLA)
        }
    }
}
