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
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.curva
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Semilla
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * La galería del fondo, donde se está: sus tablas, **la tarima de las luces** (el cuento: «al fondo, en una tarima, alguien prepara las
 * luces de la pared»), la barandilla torneada, la columna con los carteles de luz negra y una silla. Lo alumbra la mesa, desde la
 * derecha; la pared, lejos, pone el filo de color.
 */
internal object GaleriaSala {
    private val ATRAS = CamaraSala.ATRAS
    const val X_TARIMA = -1.22f
    /** Hasta dónde se pintan las tablas y los tablones hacia la derecha: más allá los tapa la mesa. */
    private const val X_TABLAS = -1.1f
    private const val X_TABLONES = 0.1f
    private const val Z_TARIMA = 3.32f

    // ---------------------------------------------------------------- El suelo

    fun DrawScope.tablas(v: VistaSala) = with(v) {
        val b = r.borde + 0.14f; val az = Azar(Semilla.de("psicodelia", "sala", "tablas"))
        cara(listOf(V3(-8f, -0.3f, b), V3(3f, -0.3f, b), V3(3f, 0f, b), V3(-8f, 0f, b)), ColorSala.ZOCALO, ATRAS)
        // Las tablas corren a lo largo de la galería; cada una un poco distinta, con sus juntas a destiempo y lo gastado por el medio.
        var z = 0.9f; var i = 0
        while (z < b) { val z1 = (z + 0.15f).coerceAtMost(b); val t = lerp(ColorSala.TABLAS, if (i % 3 == 0) ColorSala.ZOCALO else ColorSala.TELA, 0.1f + 0.3f * ((i * 7) % 5) / 5f)
            if (tinta) drawPath(poligono(CamaraSala.p(-5f, 0f, z), CamaraSala.p(X_TABLAS, 0f, z), CamaraSala.p(X_TABLAS, 0f, z1), CamaraSala.p(-5f, 0f, z1)), TintaPsicodelia.VIOLETA) else cara(listOf(V3(-5f, 0f, z), V3(X_TABLAS, 0f, z), V3(X_TABLAS, 0f, z1), V3(-5f, 0f, z1)), t, CamaraSala.ARRIBA, V3(-3.6f, 0f, z), V3(-0.8f, 0f, z), sombra = 0.12f)
            val junta = if (tinta) ColorPsicodelia.NEGRO else c(V3(-1.6f, 0f, z), ColorSala.APARATO, CamaraSala.ARRIBA); drawLine(junta.copy(alpha = 0.8f), CamaraSala.p(-5f, 0f, z), CamaraSala.p(X_TABLAS, 0f, z), 0.6f)
            var x = -4.6f + az.entre(0f, 1.2f); while (x < -0.8f) { drawLine(junta.copy(alpha = 0.8f), CamaraSala.p(x, 0f, z), CamaraSala.p(x, 0f, z1), 0.7f); x += az.entre(1.1f, 1.9f) }
            z = z1; i++ }
        luzEnElSuelo(v)
        tarima(v)
    }

    /**
     * Lo que alumbra el suelo: la luz de la pared, que pasa entre los balaustres y deja **barras de color, blandas**, que se abren desde la
     * barandilla y se apagan hacia nosotros; y la tibia de la mesa, más allá de la tarima.
     */
    private fun DrawScope.luzEnElSuelo(v: VistaSala) = with(v) {
        val planta = poligono(CamaraSala.p(-5f, 0f, 1f), CamaraSala.p(X_TABLAS, 0f, 1f), CamaraSala.p(X_TABLAS, 0f, r.borde), CamaraSala.p(-5f, 0f, r.borde))
        clipPath(planta) {
            // A las ocho la lámpara alumbra la sala, no la galería: sus tablas se van apagando hacia nosotros.
            if (!tinta && abriendo > 0f) drawRect(Brush.verticalGradient(0f to VistaSala.SOMBRA.copy(alpha = 0f), 1f to VistaSala.SOMBRA.copy(alpha = 0.55f * abriendo), startY = 206f, endY = 268f), size = VistaSala.TODO)
            val d = discos.last(); val foco = V3(d.a - 1f, d.h, r.pared)
            fun cae(x: Float, z: Float): Offset { val t = (foco.z - z) / (foco.z - r.borde); return CamaraSala.p(foco.x + (x - foco.x) * t, 0f, z) }
            var x = -4.8f; var i = 0
            while (x < 0.4f) { val color = when ((i * 5) % 7) { 0, 3 -> d.tintas.ascua[1]; 1, 5 -> d.tintas.otra[1]; else -> d.tintas.cuerpo[1] }
                if (tinta) drawPath(poligono(cae(x + 0.05f, r.borde), cae(x + PASO - 0.05f, r.borde), cae(x + 0.6f * PASO, 2.35f)), ColorPsicodelia.MAGENTA)
                else for ((k, a) in listOf(1.15f to 0.24f, 0.8f to 0.3f, 0.45f to 0.3f)) { val medio = x + PASO / 2f; val w = PASO * 0.36f * k; val tenue = if (x < -3.7f) 0.45f else 1f; val w1 = PASO * 0.5f * k
                    drawPath(poligono(cae(medio - w, r.borde), cae(medio + w, r.borde), cae(medio + w1, 2.35f), cae(medio - w1, 2.35f)), Brush.verticalGradient(0f to color.copy(alpha = a * fPared * tenue), 0.5f to color.copy(alpha = 0.4f * a * fPared * tenue), 1f to color.copy(alpha = 0f), startY = 206f, endY = 272f), blendMode = BlendMode.Plus) }
                x += PASO; i++ }
            derrame(Offset(216f, 270f), 86f, 22f, ColorSala.PLATINA, 0.16f * fPlatina)
        }
    }

    /** La tarima baja de las luces: su canto y sus tablones, hacia nosotros. Encima van la mesa y la caja. */
    private fun DrawScope.tarima(v: VistaSala) = with(v) {
        val t = CamaraSala.TARIMA; val x0 = X_TARIMA; val z1 = Z_TARIMA
        // Su sombra en las tablas.
        if (!tinta) for ((k, a) in listOf(0.34f to 0.26f, 0.2f to 0.3f, 0.08f to 0.34f)) drawPath(poligono(CamaraSala.p(x0 - k, 0f, 1f), CamaraSala.p(x0 - k, 0f, z1 + 0.05f), CamaraSala.p(x0, 0f, z1 + 0.05f), CamaraSala.p(x0, 0f, 1f)), VistaSala.SOMBRA.copy(alpha = a))
        cara(listOf(V3(x0, 0f, 0.9f), V3(x0, 0f, z1), V3(x0, t, z1), V3(x0, t, 0.9f)), ColorSala.TARIMA, CamaraSala.IZQUIERDA, sombra = 0.2f)
        for (z in listOf(2.5f, 3.05f)) drawLine(if (tinta) ColorPsicodelia.NEGRO else VistaSala.SOMBRA.copy(alpha = 0.55f), CamaraSala.p(x0, 0f, z), CamaraSala.p(x0, t - 0.04f, z), 0.8f)
        var z = 0.9f; var i = 0; while (z < z1) { val zz = (z + 0.2f).coerceAtMost(z1); cara(listOf(V3(x0, t, z), V3(X_TABLONES, t, z), V3(X_TABLONES, t, zz), V3(x0, t, zz)), lerp(ColorSala.TARIMA, ColorSala.MADERA, 0.12f * ((i * 3) % 4)), CamaraSala.ARRIBA, V3(x0, t, z), V3(0.4f, t, z), sombra = 0.25f)
            drawLine(if (tinta) ColorPsicodelia.NEGRO else VistaSala.SOMBRA.copy(alpha = 0.5f), CamaraSala.p(x0, t, z), CamaraSala.p(X_TABLONES, t, z), 0.7f); z = zz; i++ }
        drawLine(c(V3(x0, t, 2.4f), ColorSala.MADERA, V3(0.2f, 0.98f, 0f)), CamaraSala.p(x0, t, 0.9f), CamaraSala.p(x0, t, z1), 1.3f)
    }

    // ---------------------------------------------------------------- La barandilla

    const val PASO = 0.21f
    /** El perfil de un balaustre torneado: a qué altura (de 0 a 1) y cuánto mide de radio, en metros. */
    private val TORNEADO = listOf(0f to 0.042f, 0.07f to 0.042f, 0.09f to 0.022f, 0.14f to 0.03f, 0.22f to 0.05f, 0.32f to 0.055f, 0.44f to 0.042f, 0.58f to 0.026f, 0.72f to 0.02f, 0.77f to 0.033f, 0.82f to 0.02f, 0.9f to 0.03f, 0.92f to 0.042f, 1f to 0.042f)

    fun DrawScope.barandilla(v: VistaSala) = with(v) {
        val z = r.borde; val color = if (otra) ColorSala.METAL else ColorSala.BARNIZ; val y1 = r.pasamanos
        fun barra(a: Float, b: Float) = cara(listOf(V3(-8f, a, z), V3(3f, a, z), V3(3f, b, z), V3(-8f, b, z)), color, V3(0.25f, 0.1f, -0.96f), V3(-4f, b, z), V3(0.2f, b, z))
        if (otra) { barra(0.28f, 0.33f); barra(0.58f, 0.63f); for (i in -5..1) redondo(V3(i * 1.25f - 0.2f, 0f, z), 0.035f, y1, color) }
        else {
            var x = -7.9f; while (x < 2.4f) { balaustre(v, x, color); x += PASO }
            barra(0.03f, 0.13f)
        }
        barra(y1 - 0.08f, y1 - 0.02f)
        // El pasamanos, ancho, con el brillo del barniz: tibio del lado de la mesa y de color por el canto de fuera.
        cara(listOf(V3(-8f, y1, z - 0.07f), V3(3f, y1, z - 0.07f), V3(3f, y1, z + 0.07f), V3(-8f, y1, z + 0.07f)), color, CamaraSala.ARRIBA, V3(-4f, y1, z), V3(0.2f, y1, z)); cara(listOf(V3(-8f, y1 - 0.045f, z - 0.075f), V3(3f, y1 - 0.045f, z - 0.075f), V3(3f, y1, z - 0.07f), V3(-8f, y1, z - 0.07f)), color, V3(0.3f, 0.2f, -0.93f), V3(-4f, y1, z), V3(0.2f, y1, z))
        if (!tinta) { drawLine(Brush.horizontalGradient(0f to filo.copy(alpha = 0.3f * filo.alpha), 0.4f to filo, 1f to filo, startX = 0f, endX = 380f), CamaraSala.p(-8f, y1, z + 0.07f), CamaraSala.p(3f, y1, z + 0.07f), 0.9f)
            drawLine(Brush.horizontalGradient(0f to filoTibio.copy(alpha = 0f), 0.35f to filoTibio.copy(alpha = 0.1f), 0.8f to filoTibio, startX = 0f, endX = 330f), CamaraSala.p(-8f, y1, z - 0.045f), CamaraSala.p(3f, y1, z - 0.045f), 0.7f) }
        poste(v, X_POSTE); with(DiasSala) { enLaBarandilla(v) }
    }

    private fun DrawScope.balaustre(v: VistaSala, x: Float, color: Color) = with(v) {
        val z = r.borde; val w = V3(x, 0.45f, z); val k = CamaraSala.k(w); val a = CamaraSala.p(x, 0.12f, z); val b = CamaraSala.p(x, r.pasamanos - 0.06f, z)
        fun q(t: Float, d: Float) = Offset(a.x + (b.x - a.x) * t + d * k, a.y + (b.y - a.y) * t)
        val forma = poligono(TORNEADO.map { (t, d) -> q(t, -d) } + TORNEADO.reversed().map { (t, d) -> q(t, d) })
        if (tinta) { drawPath(forma, c(w, color, V3(0.5f, 0f, -0.85f))); return@with }
        // De izquierda a derecha: el filo de la pared, lo propio en sombra y el lado de la mesa.
        val medio = c(w, color, V3(0f, 0f, -1f)); drawPath(forma, Brush.horizontalGradient(0f to lerp(medio, ColorSala.DE_LA_PARED, 0.3f * fPared), 0.22f to lerp(medio, Color.Black, 0.25f), 0.6f to medio, 1f to c(w, color, V3(0.96f, 0.1f, -0.25f)), startX = a.x - 0.055f * k, endX = a.x + 0.055f * k))
        drawLine(filoTibio.copy(alpha = (0.5f * c(w, Color.White, V3(1f, 0f, -0.1f)).red).coerceIn(0f, 1f)), q(0.2f, 0.028f), q(0.36f, 0.032f), 0.7f, StrokeCap.Round)
    }

    /** El poste donde la barandilla empalma, con su bola. */
    const val X_POSTE = -0.98f
    private fun DrawScope.poste(v: VistaSala, x: Float) = with(v) {
        val z = r.borde - 0.01f; val color = if (otra) ColorSala.METAL else ColorSala.BARNIZ
        caja(V3(x, 0f, z), 0.13f, r.pasamanos + 0.05f, 0.13f, color); caja(V3(x, r.pasamanos + 0.05f, z), 0.17f, 0.035f, 0.17f, color)
        val w = V3(x, r.pasamanos + 0.15f, z); val o = CamaraSala.p(w); val u = 0.07f * CamaraSala.k(w)
        if (tinta) drawCircle(c(w, color, V3(0.6f, 0.4f, -0.7f)), u, o) else drawCircle(Brush.radialGradient(0f to c(w, lerp(color, Color.White, 0.3f), V3(0.8f, 0.4f, -0.5f)), 0.6f to c(w, color, V3(0.2f, 0.2f, -0.95f)), 1f to c(w, color, V3(-0.9f, 0f, -0.4f)), center = o + Offset(0.4f * u, -0.25f * u), radius = 1.5f * u), u, o)
    }

    // ---------------------------------------------------------------- La columna y sus carteles

    val COLUMNA = V3(-3.36f, 0f, 3f)
    private const val R_COLUMNA = 0.21f

    /** La columna de la izquierda, que enmarca: redonda, a oscuras por un lado y con el otro encendido; tranquila arriba, donde va la banderita. */
    fun DrawScope.columna(v: VistaSala) = with(v) {
        val w = COLUMNA; val k = CamaraSala.k(w); val o = CamaraSala.p(w); val color = if (otra) ColorSala.NAVE else lerp(ColorSala.PARED, ColorSala.BARNIZ, 0.35f); val u = R_COLUMNA * k
        caja(w, 0.56f, 0.2f, 0.56f, color); redondo(w + V3(0f, 0.2f, 0f), R_COLUMNA + 0.045f, 0.07f, color)
        val alto = V3(w.x, 1.1f, w.z); val y1 = CamaraSala.p(w.x, 0.26f, w.z).y
        if (tinta) { drawRect(ColorPsicodelia.NEGRO, Offset(o.x - u, 0f), Size(2f * u, y1)); drawRect(ColorPsicodelia.MAGENTA, Offset(o.x + u - 1.6f, 0f), Size(1.6f, y1)) }
        else {
            drawRect(Brush.horizontalGradient(0f to c(alto, color, V3(-0.95f, 0f, -0.3f)), 0.35f to c(alto, color, V3(-0.3f, 0f, -0.95f)), 0.72f to c(alto, color, V3(0.45f, 0f, -0.89f)), 0.93f to c(alto, color, V3(0.93f, 0f, -0.36f)), 1f to lerp(c(alto, color, CamaraSala.DERECHA), ColorSala.DE_LA_PARED, 0.55f * fPared), startX = o.x - u, endX = o.x + u), Offset(o.x - u, 0f), Size(2f * u, y1))
            if (!otra) for (i in 0..5) { val t = -0.8f + 0.3f * i; drawLine(VistaSala.SOMBRA.copy(alpha = 0.3f), Offset(o.x + t * u, 0f), Offset(o.x + t * u, y1), 0.7f) }
            // Arriba, a oscuras; de la altura de la barandilla para abajo, el resplandor de la pista en el canto.
            drawRect(Brush.verticalGradient(listOf(VistaSala.SOMBRA.copy(alpha = 0.6f), VistaSala.SOMBRA.copy(alpha = 0f)), startY = 0f, endY = 120f), Offset(o.x - u, 0f), Size(2f * u, 120f))
        }
        carteles(v, o.x, u, k)
    }

    /**
     * Los carteles de luz negra, uno, dos o tres según el arco `carteles`, con su tubo de luz violeta a la vista, que es lo que los hace
     * brillar. Llevan lo que llevan los de la calle, sin letras: la llama, las ondas y el sol de rayos.
     */
    private fun DrawScope.carteles(v: VistaSala, x: Float, u: Float, k: Float) = with(v) {
        val ultima = dia == "cierra_sutter"; val n = if (ultima) 3 else (1 + carteles * 2.2f).toInt().coerceIn(1, 3); val alto = 0.45f * k; val y0 = CamaraSala.p(COLUMNA.x, 2.4f, COLUMNA.z).y; val w = u * 0.86f
        val tubo = x + u + 2.4f; val fin = y0 + n * (alto + 3f) - 3f
        for (i in 0 until n) { val y = y0 + i * (alto + 3f); if (!tinta && !(ultima && i != 1)) derrame(Offset(x, y + alto / 2f), 24f, 26f, ColorSala.LUZ_NEGRA, 0.16f)
            val hoja = Path().apply { moveTo(x - w, y - 1f); cubicTo(x - 0.4f * w, y + 0.8f, x + 0.4f * w, y + 0.8f, x + w, y - 1f); lineTo(x + w, y + alto - 1f); cubicTo(x + 0.4f * w, y + alto + 0.8f, x - 0.4f * w, y + alto + 0.8f, x - w, y + alto - 1f); close() }
            // La última noche ya los han despegado, menos uno: el primero que él hizo.
            if (ultima && i != 1) with(DiasSala) { huecoDeCartel(v, hoja, Offset(x, y + alto / 2f), w, alto / 2f) } else with(CartelesSala) { cartel(v, hoja, Offset(x, y + alto / 2f), w, alto / 2f, (i + 1) % 3) }
            if (ultima && i == 1) with(DiasSala) { florDelCartel(v, Offset(x + 0.62f * w, y + 0.5f)) } }
        val violeta = if (tinta) ColorPsicodelia.ULTRAMAR else lerp(ColorSala.LUZ_NEGRA, Color.White, 0.3f); val metal = c(COLUMNA + V3(0.3f, 1.8f, 0f), ColorSala.METAL, ATRAS)
        for (y in listOf(y0 + 1f, fin - 1f)) drawLine(metal, Offset(x + u - 1f, y), Offset(tubo + 1f, y), 2.2f); drawLine(violeta, Offset(tubo, y0 + 1f), Offset(tubo, fin - 1f), 1.5f, StrokeCap.Round)
        derrame(Offset(tubo, (y0 + fin) / 2f), 9f, (fin - y0) * 0.66f, ColorSala.LUZ_NEGRA, 0.5f)
    }

    // ---------------------------------------------------------------- La silla y lo que hay por el suelo

    /** La silla plegable junto a la columna, con una **pandereta** encima (el parche, el aro y sus sonajas); pasada la medianoche, un chal en el respaldo. */
    fun DrawScope.silla(v: VistaSala) = with(v) {
        if (dia == "cierra_sutter") { with(DiasSala) { recogido(v) }; return@with }
        val c = V3(-2.72f, 0f, 2.92f); val madera = if (tinta) ColorSala.EN_ULTRAMAR else ColorSala.MADERA; fun q(x: Float, y: Float, z: Float) = c + V3(x * 0.96f - z * 0.28f, y, x * 0.28f + z * 0.96f)
        apaga(CamaraSala.p(c + V3(-0.1f, 0f, 0f)), 26f, 8f, 0.6f)
        fun palo(a: V3, b: V3, g: Float) { val p0 = CamaraSala.p(a); val p1 = CamaraSala.p(b); val k = g * CamaraSala.k(a); drawLine(c((a + b) * 0.5f, madera, V3(0.1f, 0.2f, -0.97f)), p0, p1, k, StrokeCap.Round); if (!tinta) drawLine(c((a + b) * 0.5f, madera, V3(0.98f, 0.1f, -0.2f)), p0 + Offset(0.32f * k, 0f), p1 + Offset(0.32f * k, 0f), 0.36f * k, StrokeCap.Round) }
        for (x in listOf(-0.2f, 0.2f)) { palo(q(x, 0f, 0.24f), q(x, 0.44f, -0.16f), 0.036f); palo(q(x, 0f, -0.22f), q(x, 0.9f, 0.27f), 0.036f) }
        val n = V3(0.28f, 0f, -0.96f); for ((a, b) in listOf(0.62f to 0.71f, 0.77f to 0.9f)) { fun zz(y: Float) = -0.22f + 0.49f * y / 0.9f
            cara(listOf(q(-0.2f, a, zz(a)), q(0.2f, a, zz(a)), q(0.2f, b, zz(b)), q(-0.2f, b, zz(b))), madera, n) }
        if (h >= 24f) with(RopaSala) { chal(v, ::q) }
        cara(listOf(q(-0.22f, 0.44f, -0.2f), q(0.22f, 0.44f, -0.2f), q(0.22f, 0.44f, 0.16f), q(-0.22f, 0.44f, 0.16f)), madera, CamaraSala.ARRIBA); cara(listOf(q(-0.22f, 0.4f, -0.2f), q(0.22f, 0.4f, -0.2f), q(0.22f, 0.44f, -0.2f), q(-0.22f, 0.44f, -0.2f)), madera, n)
        val asiento = q(0.02f, 0.445f, -0.02f)
        when (dia) { "baile_krishna" -> with(DiasSala) { platillos(v, asiento) }; "sutter" -> with(DiasSala) { rollos(v, asiento) }; else -> pandereta(v, asiento) }
    }

    private fun DrawScope.pandereta(v: VistaSala, w: V3) = with(v) {
        val rad = 0.155f; val alto = 0.055f; val aro = ColorSala.BUFANDA; redondo(w, rad, alto, aro); val arriba = w + V3(0f, alto, 0f)
        drawPath(rueda(arriba, rad), c(arriba, aro, CamaraSala.ARRIBA)); drawPath(rueda(arriba, rad * 0.86f), c(arriba, ColorSala.PARCHE, V3(0.3f, 0.95f, 0f)))
        // Las sonajas: pares de platillos en las ranuras del aro, del lado de acá.
        for (g in listOf(200f, 238f, 276f, 314f, 350f)) { val t = Math.toRadians(g.toDouble()); val q = CamaraSala.p(w.x + (rad * 1.02f * cos(t)).toFloat(), w.y + alto * 0.5f, w.z + (rad * 1.02f * sin(t)).toFloat())
            drawOval(if (tinta) ColorPsicodelia.NEGRO else VistaSala.SOMBRA, q + Offset(-2f, -1.5f), Size(4f, 3f)); drawOval(if (tinta) ColorPsicodelia.PAPEL else c(w, ColorSala.METAL, V3(0.7f, 0.5f, -0.4f)), q + Offset(-1.5f, -1f), Size(3f, 2f)) }
    }

    /** Dónde se sienta David: la caja de madera de los frascos, en la tarima, al lado de la mesa. */
    val CAJA = V3(-1f, CamaraSala.TARIMA, 3.06f)
    const val ALTO_CAJA = 0.34f
    fun DrawScope.cajaDeMadera(v: VistaSala) = with(v) {
        val giro = -8f; val s = sin(Math.toRadians(giro.toDouble())).toFloat(); val co = cos(Math.toRadians(giro.toDouble())).toFloat(); val a = 0.2f; val b = 0.16f
        fun q(x: Float, y: Float, z: Float) = CamaraSala.p(CAJA.x + x * co - z * s, CAJA.y + y, CAJA.z + x * s + z * co)
        apaga(q(-0.1f, 0f, 0f), 27f, 9f, 0.7f); caja(CAJA, 2 * a, ALTO_CAJA, 2 * b, ColorSala.MADERA, giro)
        val raya = if (tinta) ColorPsicodelia.NEGRO else VistaSala.SOMBRA.copy(alpha = 0.55f); for (y in listOf(0.115f, 0.23f)) drawLine(raya, q(-a, y, -b), q(a, y, -b), 0.8f)
        for (x in listOf(-a + 0.02f, a - 0.02f)) for (y in listOf(0.055f, 0.17f, 0.285f)) drawCircle(raya, 0.5f, q(x, y, -b)); for (z in listOf(-0.05f, 0.055f)) drawLine(raya, q(-a, ALTO_CAJA, z), q(a, ALTO_CAJA, z), 0.7f)
        // Desde que es de Ellen, el orden de los colores, a pinceladas, en la tapa.
        if (ellen) for ((i, color) in listOf(ColorSala.ROJO, ColorSala.VERDE, ColorSala.ACEITE, ColorSala.AZUL).withIndex()) { val x = -0.145f + 0.08f * i
            drawPath(poligono(q(x, ALTO_CAJA + 0.003f, -0.1f), q(x + 0.05f, ALTO_CAJA + 0.003f, -0.09f), q(x + 0.052f, ALTO_CAJA + 0.003f, 0.05f), q(x + 0.004f, ALTO_CAJA + 0.003f, 0.06f)), c(CAJA + V3(0f, ALTO_CAJA, 0f), color, CamaraSala.ARRIBA)) }
    }

    /** Al pie de la columna, dos cojines: el sitio de quien se cansa de bailar. */
    fun DrawScope.cojines(v: VistaSala) = with(v) {
        with(DiasSala) { cojinesDeLosCantos(v) }
        if (h < 20.6f || dia == "cierra_sutter") return@with
        cojin(v, V3(-3.02f, 0f, 2.62f), ColorSala.GRANATE, 0.22f); cojin(v, V3(-2.98f, 0.11f, 2.64f), ColorSala.OLIVA, 0.19f)
    }

    /** Un cojín cuadrado, hinchado, con su botón: la cara de arriba, vista desde lo alto, y el canto que mira hacia aquí. */
    fun DrawScope.cojin(v: VistaSala, w: V3, color: Color, rad: Float, giro: Float = 24f) = with(v) {
        val k = CamaraSala.k(w); val o = CamaraSala.p(w); if (w.y < 0.01f) apaga(o, rad * k * 1.45f, rad * k * 0.6f, 0.65f)
        // Cuatro picos y, entre uno y otro, el lado un poco metido hacia dentro.
        fun orilla(y: Float, hincha: Float) = (0 until 8).map { i -> val g = Math.toRadians((giro + 45.0 * i)); val l = rad * (if (i % 2 == 0) 1.24f else 0.86f * hincha); CamaraSala.p(w.x + (l * cos(g)).toFloat(), w.y + y, w.z + (l * sin(g)).toFloat()) }
        fun cerrada(q: List<Offset>) = LiquidosSala.trazo(listOf(q)) { x, y -> Offset(x, y) }
        val abajo = cerrada(orilla(0.02f, 1.02f)); val medio = cerrada(orilla(0.055f, 1.1f)); val arriba = orilla(0.09f, 1f)
        val canto = c(w, color, V3(0.2f, -0.1f, -0.97f)); val tapa = cerrada(arriba); val a = arriba.minBy { it.x }; val b = arriba.maxBy { it.x }
        drawPath(abajo, if (tinta) ColorPsicodelia.NEGRO else lerp(canto, VistaSala.SOMBRA, 0.45f)); drawPath(medio, canto)
        if (tinta) drawPath(tapa, c(w, color, CamaraSala.ARRIBA)) else drawPath(tapa, Brush.linearGradient(listOf(c(w, color, V3(-0.45f, 0.85f, -0.2f)), c(w, color, V3(0.2f, 0.97f, 0f)), c(w, color, V3(0.75f, 0.6f, -0.2f))), a, b))
        val boton = CamaraSala.p(w + V3(0f, 0.08f, 0f)); val raya = if (tinta) ColorPsicodelia.NEGRO else VistaSala.SOMBRA.copy(alpha = 0.45f)
        for (q in arriba.filterIndexed { i, _ -> i % 2 == 0 }) drawLine(raya, boton, boton + (q - boton) * 0.42f, 0.8f, StrokeCap.Round); drawCircle(raya, 1.3f, boton)
        if (!tinta) drawPath(tapa, filoTibio.copy(alpha = 0.22f), style = Stroke(0.7f))
    }
}

/** Los carteles de tinta fluorescente de la columna: el papel negro y, encima, dos tintas que brillan solas con la luz violeta. Sin letras. */
internal object CartelesSala {
    private val PARES = listOf(Color(0xFFFF6A3C) to Color(0xFFFFD04A), Color(0xFFFF5FA8) to Color(0xFF7E8CFF), Color(0xFFFFC24A) to Color(0xFFFF5FA8))

    fun DrawScope.cartel(v: VistaSala, hoja: Path, o: Offset, w: Float, a: Float, motivo: Int) {
        val brillo = if (v.tinta) 1f else 0.78f; val fondo = if (v.tinta) TintaPsicodelia.VIOLETA else Color(0xFF21123A)
        fun t(c: Color) = if (v.tinta) (if (c.blue > 0.9f) ColorPsicodelia.ULTRAMAR else if (c.green > 0.6f) ColorPsicodelia.PAPEL else ColorPsicodelia.MAGENTA) else lerp(fondo, c, brillo)
        val (uno, dos) = PARES[motivo].let { t(it.first) to t(it.second) }
        drawPath(hoja, fondo); fun q(x: Float, y: Float) = o + Offset(x * w, y * a)
        clipPath(hoja) {
            when (motivo) {
                // La llama: tres lenguas que suben torciéndose.
                0 -> { drawPath(curva(listOf(q(-0.62f, 0.66f), q(-0.8f, 0.2f), q(-0.42f, -0.1f), q(-0.5f, -0.5f), q(-0.12f, -0.24f), q(0.1f, -0.86f), q(0.34f, -0.3f), q(0.62f, -0.44f), q(0.62f, 0.06f), q(0.76f, 0.4f), q(0.5f, 0.68f), q(-0.62f, 0.66f))), uno)
                    drawPath(curva(listOf(q(-0.32f, 0.66f), q(-0.42f, 0.32f), q(-0.14f, 0.1f), q(-0.02f, -0.26f), q(0.2f, 0.12f), q(0.4f, 0.3f), q(0.3f, 0.66f), q(-0.32f, 0.66f))), dos) }
                // Las ondas: franjas que se pandean todas a una.
                1 -> for (i in -1..5) { fun borde(d: Float) = (0..8).map { val x = -1f + it / 4f; q(x, -0.9f + 0.34f * i + d + 0.16f * sin(2.6f * x + 0.5f * i)) }
                    drawPath(poligono(borde(0f) + borde(0.17f).reversed()), if (i % 2 == 0) uno else dos) }
                // El sol de rayos: medio sol que asoma por abajo y rayos torcidos que llenan el papel.
                else -> { for (i in 0..8) { val g = PI.toFloat() * (1f + (i + 0.1f) / 9f); fun r(d: Float, k: Float) = q(1.9f * k * cos(g + d), 0.62f + 1.7f * k * sin(g + d))
                    drawPath(curva(listOf(q(0f, 0.62f), r(-0.03f, 0.5f), r(0.08f, 1f), r(0.24f, 1f), r(0.14f, 0.5f), q(0f, 0.62f))), if (i % 2 == 0) uno else dos) }
                    drawPath(poligono((0..16).map { val g = PI.toFloat() * (1f + it / 16f); q(0.5f * cos(g), 0.62f + 0.36f * sin(g)) }), dos) }
            }
        }
        drawPath(hoja, if (v.tinta) ColorPsicodelia.PAPEL else lerp(fondo, ColorSala.LUZ_NEGRA, 0.55f), style = Stroke(0.7f))
    }
}
