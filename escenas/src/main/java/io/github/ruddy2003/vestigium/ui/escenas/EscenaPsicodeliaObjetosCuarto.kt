package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.LaminaPsicodelia.Companion.ARRIBA
import io.github.ruddy2003.vestigium.ui.escenas.LaminaPsicodelia.Companion.FRENTE
import io.github.ruddy2003.vestigium.ui.escenas.LaminaPsicodelia.Companion.arco
import io.github.ruddy2003.vestigium.ui.escenas.LaminaPsicodelia.Companion.aro
import io.github.ruddy2003.vestigium.ui.escenas.LaminaPsicodelia.Companion.esquinas
import kotlin.math.cos
import kotlin.math.sin

/**
 * Los objetos de la casa y del bolsillo: las gafas redondas, de vidrio claro, en su gamuza; el tocadiscos de maleta, abierto y con un disco
 * puesto; la radio de válvulas, con el dial encendido (de noche alumbra la tapa); el disco a medio sacar de una funda con un dibujo propio;
 * el botón de solapa, con otro vuelto que enseña el alfiler; la cinta bordada para la frente, anudada; y un clavel en un vaso de agua.
 */
internal object CuartoPsicodelia {
    private val C = ColorPsicodelia
    private val K = ColorObjPsicodelia
    private val VIOLETA = TintaPsicodelia.VIOLETA

    fun LaminaPsicodelia.pieza(id: String, m: MarcoObjPsicodelia) = when (id) {
        "gafas" -> gafas(m)
        "tocadiscos" -> tocadiscos(m)
        "radio" -> radio(m)
        "disco" -> discoEnSuFunda(m)
        "boton" -> boton(m)
        "cinta" -> cintaBordada(m)
        "flor" -> flor(m)
        else -> Unit
    }

    // ---------------------------------------------------------------- Las gafas

    /** Las gafas: dos aros de metal fino con el vidrio claro, el puente y las patillas abiertas, una más torcida que la otra; en la gamuza de limpiarlas. */
    private fun LaminaPsicodelia.gafas(m: MarcoObjPsicodelia) {
        val r = 0.0235f; val x = 0.0305f; val y = 0.0265f
        val pano = listOf(V3(-0.074f, 0.0015f, -0.03f), V3(0.066f, 0.0015f, -0.036f), V3(0.078f, 0.0015f, 0.034f), V3(-0.05f, 0.0015f, 0.05f)); val doblez = listOf(V3(-0.074f, 0.004f, -0.03f), V3(-0.01f, 0.004f, -0.0325f), V3(-0.05f, 0.004f, 0.03f), V3(-0.062f, 0.004f, 0.012f))
        sombra(pano.map { m.en(it) }); cara(m, pano, ARRIBA, GAMUZA); cara(m, doblez, ARRIBA, GAMUZA_CLARA)
        if (!L.tinta) hilo(listOf(m.q(pano[0]), m.q(pano[1])), L.c(K.LATON, ARRIBA), 0.7f)
        val f = m.otro(0f, 0.002f, -0.006f, 0f, 0.1f); val metal = L.c(ARMAZON); val claro = L.c(K.LATON, f.n(V3(0f, 0.6f, -0.8f)))
        // Las patillas, por detrás: suben de la bisagra y doblan hacia abajo donde va la oreja.
        for ((s, fin) in listOf(-1f to 0.088f, 1f to 0.074f)) { val a = f.q(s * (x + r * 0.98f), y + 0.008f, 0f); val c = m.q(s * (x + r) + 0.004f, 0.034f, fin * 0.72f); val d = m.q(s * (x + r) + 0.006f, 0.02f, fin)
            hilo(listOf(a, c, c + (d - c) * 0.5f + Offset(0.6f, 0f), d), metal, 1.7f, true) }
        for (s in listOf(-1f, 1f)) {
            // El vidrio: claro, con la franja del cielo en diagonal.
            forma(arco(f, s * x, y, 0f, r, 0f, 360f, 26), L.c(LENTE, f.n(FRENTE)), true)
            fun e(a: Float, b: Float) = f.q(s * x + r * 0.9f * a, y + r * 0.9f * b, -0.0005f)
            brillo(listOf(e(-0.62f, 0.74f), e(-0.1f, 0.96f), e(-0.72f, -0.64f), e(-0.97f, -0.1f)), 0.75f); brillo(listOf(e(0.3f, 0.92f), e(0.48f, 0.84f), e(-0.2f, -0.94f), e(-0.4f, -0.88f)), 0.6f)
            hilo(arco(f, s * x, y, 0f, r, 0f, 360f, 26), metal, 2.3f, true); hilo(arco(f, s * x, y, -0.001f, r, 40f, 165f, 12), claro, 0.9f)
            val b = f.q(s * (x + r), y + 0.008f, 0f); hilo(listOf(b, b + Offset(s * 1.4f, 0f)), metal, 3f, true)
        }
        hilo((0..6).map { val t = it / 6f; f.q(-0.0085f + 0.017f * t, y + 0.004f + 0.007f * sin(3.1416f * t), 0f) }, metal, 2f, true); hilo((1..5).map { val t = it / 6f; f.q(-0.0085f + 0.017f * t, y + 0.005f + 0.007f * sin(3.1416f * t), 0f) }, claro, 0.7f)
    }
    private val ARMAZON = PigmentoPsicodelia(lerp(C.TINTA, C.GASTADO, 0.28f), C.NEGRO, C.NEGRO)
    private val LENTE = PigmentoPsicodelia(lerp(C.NIEBLA, C.AZUL_VERDE, 0.28f), C.ULTRAMAR, C.ULTRAMAR)
    private val GAMUZA = PigmentoPsicodelia(lerp(C.OCRE, C.PUERTA, 0.4f), C.BERMELLON, C.BERMELLON)
    private val GAMUZA_CLARA = PigmentoPsicodelia(lerp(C.OCRE, C.PUERTA, 0.24f), C.MAGENTA, C.MAGENTA)

    // ---------------------------------------------------------------- El tocadiscos

    /** El tocadiscos de maleta: el asa y los cierres delante, el plato con su disco y el brazo, y la tapa abierta con el altavoz detrás de su tela. */
    private fun LaminaPsicodelia.tocadiscos(m: MarcoObjPsicodelia) {
        val w = 0.185f; val h = 0.098f; val d = 0.135f; val t = m.otro(0f, h, d - 0.006f, 0f, 0.2f); val a = 0.225f
        sombra(esquinas(m, -w, w, 0f, h, -d, d) + esquinas(t, -w, w, 0f, a, 0f, 0.06f))
        // La tapa: el canto de vinilo, el marco crema y la tela del altavoz, con su aro.
        caja(t, -w, w, 0f, a, 0f, 0.06f, K.LADRILLO)
        fun q(x: Float, y: Float) = t.q(x, y, -0.001f)
        val n = t.n(FRENTE)
        forma(listOf(q(-w + 0.012f, 0.012f), q(w - 0.012f, 0.012f), q(w - 0.012f, a - 0.012f), q(-w + 0.012f, a - 0.012f)), L.c(K.PAPEL_VIEJO, n))
        forma(listOf(q(-w + 0.03f, 0.03f), q(w - 0.03f, 0.03f), q(w - 0.03f, a - 0.028f), q(-w + 0.03f, a - 0.028f)), L.c(TELA_ALTAVOZ, n))
        val trama = if (L.tinta) C.NEGRO else lerp(L.c(TELA_ALTAVOZ, n), L.c(K.HONDO, n), 0.42f)
        for (i in 0..8) { val x = -w + 0.046f + 0.0348f * i; hilo(listOf(q(x, 0.036f), q(x, a - 0.034f)), trama, 0.8f) }
        hilo(arco(t, 0f, 0.118f, -0.001f, 0.071f, 0f, 360f, 24), trama, 1.3f); hilo(arco(t, 0f, 0.118f, -0.001f, 0.03f, 0f, 360f, 16), trama, 1.1f)
        // La caja, con su franja crema arriba.
        caja(m, -w, w, 0f, h, -d, d, K.LADRILLO, tapa = K.PAPEL_VIEJO)
        cara(m, listOf(V3(-w, h - 0.024f, -d - 0.0005f), V3(w, h - 0.024f, -d - 0.0005f), V3(w, h, -d - 0.0005f), V3(-w, h, -d - 0.0005f)), FRENTE, K.PAPEL_VIEJO, false); cara(m, listOf(V3(-w - 0.0005f, h - 0.024f, -d), V3(-w - 0.0005f, h - 0.024f, d), V3(-w - 0.0005f, h, d), V3(-w - 0.0005f, h, -d)), V3(-1f, 0f, 0f), K.PAPEL_VIEJO, false)
        // El plato y el disco, con las dos aguas de luz de los surcos.
        val o = V3(-0.032f, h + 0.006f, 0f); fun p(g: Float, r: Float): Offset { val x = Math.toRadians(g.toDouble()); return m.q(o.x + r * cos(x).toFloat(), o.y + 0.001f, o.z + r * sin(x).toFloat()) }
        forma(aro(V3(o.x, h + 0.001f, 0f), ARRIBA, 0.13f).map { m.q(it) }, L.c(K.CROMO, V3(0f, 0f, -1f))); forma(aro(o, ARRIBA, 0.127f).map { m.q(it) }, L.c(K.NEGRO, ARRIBA))
        for ((g, k) in listOf(118f to 0.34f, -68f to 0.26f)) { val abre = 15f; val f = listOf(p(g - abre, 0.12f), p(g, 0.122f), p(g + abre, 0.12f), p(g + abre, 0.05f), p(g - abre, 0.05f)); if (L.tinta) forma(f, C.ULTRAMAR) else brillo(f, k) }
        hilo((0..26).map { p(it * 360f / 26f, 0.085f) }, if (L.tinta) VIOLETA else lerp(L.c(K.NEGRO, ARRIBA), L.brillo, 0.2f), 0.6f)
        forma((0..17).map { p(it * 20f, 0.042f) }, L.c(ETIQUETA, ARRIBA)); forma((0..7).map { p(it * 45f, 0.007f) }, L.c(K.HONDO, ARRIBA))
        // El brazo: la base, el tubo acodado y la cabeza sobre los surcos.
        cilindro(m, V3(0.142f, h, 0.082f), V3(0.142f, h + 0.022f, 0.082f), 0.021f, K.CROMO, tiras = 4)
        hilo(listOf(m.q(0.142f, h + 0.034f, 0.095f), m.q(0.14f, h + 0.03f, -0.012f), m.q(0.092f, h + 0.02f, -0.062f)), L.c(K.HONDO), 2.7f, true); hilo(listOf(m.q(0.142f, h + 0.036f, 0.095f), m.q(0.14f, h + 0.032f, -0.012f), m.q(0.096f, h + 0.022f, -0.058f)), L.c(K.CROMO, ARRIBA), 1.6f)
        hilo(listOf(m.q(0.1f, h + 0.02f, -0.055f), m.q(0.08f, h + 0.016f, -0.074f)), L.c(K.HONDO), 3.4f, true)
        // Delante: el asa, los dos cierres y las perillas.
        val asa = { x: Float, y: Float -> m.q(x, y, -d - 0.008f) }
        hilo(listOf(asa(-0.105f, 0.054f), asa(-0.095f, 0.03f), asa(-0.02f, 0.03f), asa(-0.01f, 0.054f)), L.c(K.HONDO), 3f, true); brillo(listOf(asa(-0.09f, 0.0325f), asa(-0.026f, 0.0325f)), 0.4f, 0.7f)
        for (x in listOf(-0.158f, 0.045f)) forma(listOf(m.q(x - 0.011f, h - 0.04f, -d - 0.002f), m.q(x + 0.011f, h - 0.04f, -d - 0.002f), m.q(x + 0.011f, h - 0.01f, -d - 0.002f), m.q(x - 0.011f, h - 0.01f, -d - 0.002f)), L.c(K.LATON, m.n(FRENTE)))
        for (x in listOf(0.095f, 0.145f)) { cilindro(m, V3(x, 0.045f, -d), V3(x, 0.045f, -d - 0.014f), 0.0165f, K.CROMO, tapa = PERILLA, tiras = 4); brillo(listOf(m.q(x, 0.047f, -d - 0.015f), m.q(x + 0.004f, 0.058f, -d - 0.015f)), 0.8f, 0.8f) }
    }
    private val TELA_ALTAVOZ = PigmentoPsicodelia(lerp(C.OCRE, C.GASTADO, 0.45f), C.MAGENTA, C.MAGENTA)
    private val ETIQUETA = PigmentoPsicodelia(lerp(C.AMARILLO, C.AMBAR, 0.35f), C.PAPEL, C.PAPEL)
    private val PERILLA = PigmentoPsicodelia(lerp(C.TINTA, C.MADERA, 0.5f), C.NEGRO, C.NEGRO)

    // ---------------------------------------------------------------- La radio

    /** La radio de válvulas, de mesa: la caja de madera de esquinas redondas, el frente crema con su rejilla y el dial, que da una luz naranja; el cable, que cae por detrás. */
    private fun LaminaPsicodelia.radio(m: MarcoObjPsicodelia) {
        val w = 0.158f; val h = 0.19f; val g = 0.062f
        fun marco(d: Float, r: Float, y0: Float = 0.008f) = buildList {
            for ((cx, cy, a) in listOf(Triple(w - d - r, h - d - r, 0f), Triple(-w + d + r, h - d - r, 90f))) for (i in 0..5) { val t = Math.toRadians((a + 18f * i).toDouble()); add(Offset(cx + r * cos(t).toFloat(), cy + r * sin(t).toFloat())) }
            add(Offset(-w + d, y0 + d)); add(Offset(w - d, y0 + d))
        }
        sombra(esquinas(m, -w, w, 0f, h - 0.02f, -g, g))
        hilo(listOf(m.q(w * 0.9f, 0.03f, g), m.q(w + 0.045f, 0.004f, 0.03f), m.q(w + 0.085f, 0.002f, -0.01f)), L.c(K.HONDO), 1.5f, true)
        for (x in listOf(-w + 0.03f, w - 0.03f)) cilindro(m, V3(x, 0f, -g + 0.02f), V3(x, 0.01f, -g + 0.02f), 0.012f, K.HONDO, tapa = null, tiras = 2)
        conGrueso(m, marco(0f, 0.045f), -g, g, K.NOGAL)
        fun q(x: Float, y: Float) = m.q(x, y, -g - 0.001f)
        val n = m.n(FRENTE)
        if (!L.tinta) { val veta = lerp(L.c(K.NOGAL, m.n(ARRIBA)), L.c(K.HONDO), 0.3f); for (z in listOf(-0.02f, 0.02f)) hilo(listOf(m.q(-w + 0.05f, h + 0.001f, z), m.q(w - 0.05f, h + 0.001f, z)), veta, 0.6f) }
        brillo(listOf(q(-w + 0.045f, h - 0.004f), q(w - 0.045f, h - 0.004f)), 0.5f, 1f)
        forma(marco(0.013f, 0.034f).map { q(it.x, it.y) }, L.c(K.PAPEL_VIEJO, n))
        // La rejilla de tela con sus listones.
        val x0 = -w + 0.028f; val x1 = 0.022f; forma(listOf(q(x0, 0.04f), q(x1, 0.04f), q(x1, h - 0.032f), q(x1 - 0.01f, h - 0.026f), q(x0 + 0.016f, h - 0.026f), q(x0, h - 0.042f)), L.c(REJILLA, n))
        val liston = L.c(K.PAPEL_VIEJO, n); for (i in 1..5) hilo(listOf(q(x0 + 0.0255f * i, 0.041f), q(x0 + 0.0255f * i, h - 0.028f)), liston, 1.6f)
        // El dial, encendido, con sus marcas y su aguja; y las dos perillas.
        val dx = 0.089f; val dy = 0.112f; val r = 0.05f; val dial = L.propia(DIAL, C.PAPEL)
        forma(arco(m, dx, dy, -g - 0.001f, r, 0f, 360f, 24), L.c(K.HONDO, n)); forma(arco(m, dx, dy, -g - 0.0015f, r * 0.84f, 0f, 360f, 24), if (L.tinta) C.BERMELLON else lerp(dial, C.AMBAR, 0.45f)); forma(arco(m, dx, dy, -g - 0.0015f, r * 0.6f, 0f, 360f, 20), dial)
        val marca = if (L.tinta) C.NEGRO else L.c(K.HONDO, n); for (i in 0..8) { val t = Math.toRadians(-30.0 + 30.0 * i)
            fun e(k: Float) = q(dx + r * k * cos(t).toFloat(), dy + r * k * sin(t).toFloat())
            hilo(listOf(e(0.66f), e(0.8f)), marca, 0.8f) }
        hilo(listOf(q(dx - 0.006f, dy - 0.01f), q(dx + 0.021f, dy + 0.034f)), if (L.tinta) C.NEGRO else L.c(K.LADRILLO, n), 1.5f); forma(arco(m, dx, dy, -g - 0.002f, 0.008f, 0f, 360f, 10), marca)
        for (x in listOf(0.063f, 0.115f)) { cilindro(m, V3(x, 0.038f, -g), V3(x, 0.038f, -g - 0.013f), 0.0155f, K.HONDO, tapa = K.NOGAL, tiras = 4); brillo(listOf(m.q(x - 0.001f, 0.041f, -g - 0.014f), m.q(x + 0.004f, 0.05f, -g - 0.014f)), 0.7f, 0.9f) }
        // De noche, la lucecita naranja se derrama en la tapa.
        if (!L.tinta && L.v.noche > 0.1f) { val c = CamaraPsicodelia.p(m.en(dx, 0f, -g - 0.05f)); for ((k, a) in listOf(1f to 0.12f, 0.6f to 0.16f)) forma((0..19).map { val t = it * 0.31416f; c + Offset(21f * k * cos(t), 5.2f * k * sin(t)) }, C.AMBAR.copy(alpha = a * L.v.noche)) }
    }
    private val DIAL = lerp(ColorPsicodelia.VENTANA, ColorPsicodelia.PAPEL, 0.25f)
    private val REJILLA = PigmentoPsicodelia(lerp(C.MADERA, C.TINTA, 0.25f), C.NEGRO, C.NEGRO)

    // ---------------------------------------------------------------- El disco

    /** El disco de larga duración, a medio sacar de su funda de cartón, con otra funda detrás. El dibujo es propio: un sol entre bandas que ondulan, sin letras. */
    private fun LaminaPsicodelia.discoEnSuFunda(m: MarcoObjPsicodelia) {
        val s = 0.158f; val r = 0.151f; val cx = -0.15f; val cy = 0.155f
        sombra(esquinas(m, -s, s, 0f, 2f * s, 0f, 0.012f) + listOf(m.en(-0.2f, 0f, 0f), m.en(cx - r, cy, 0f), m.en(cx, 2f * r, 0f)))
        // La funda de atrás, lisa y torcida.
        val z = m.otro(0.03f, 0f, 0.02f, 0.03f, 0.2f); cara(z, listOf(V3(-s, 0f, 0f), V3(s, 0f, 0f), V3(s, 2f * s, 0f), V3(-s, 2f * s, 0f)), FRENTE, K.LADRILLO)
        // El vinilo: negro, con dos aguas de luz y su etiqueta.
        fun v(g: Float, k: Float): Offset { val t = Math.toRadians(g.toDouble()); return m.q(cx + r * k * cos(t).toFloat(), cy + r * k * sin(t).toFloat(), 0.003f) }
        forma((0..35).map { v(it * 10f, 1f) }, L.c(K.NEGRO, m.n(FRENTE)), true)
        for ((g, k) in listOf(132f to 0.4f, 228f to 0.22f)) { val f = listOf(v(g - 13f, 0.96f), v(g, 0.97f), v(g + 13f, 0.96f), v(g + 13f, 0.42f), v(g - 13f, 0.42f)); if (L.tinta) forma(f, C.ULTRAMAR) else brillo(f, k) }
        val surco = if (L.tinta) VIOLETA else lerp(L.c(K.NEGRO), L.brillo, 0.22f); for (k in listOf(0.86f, 0.66f, 0.5f)) hilo((9..27).map { v(it * 10f, k) }, surco, 0.6f)
        forma((0..19).map { v(it * 18f, 0.34f) }, L.c(ETIQUETA_ROJA, m.n(FRENTE))); forma((0..7).map { v(it * 45f, 0.06f) }, L.c(K.PAPEL))
        // La funda: el cartón y su dibujo.
        caja(m, -s, s, 0f, 2f * s, -0.004f, 0.001f, K.PAPEL_VIEJO)
        fun q(x: Float, y: Float) = m.q(x, y, -0.005f)
        val n = m.n(FRENTE); val b = s - 0.012f
        forma(listOf(q(-b, 0.012f), q(b, 0.012f), q(b, 2f * s - 0.012f), q(-b, 2f * s - 0.012f)), L.c(FONDO_FUNDA, n))
        for ((k, p) in listOf(0.088f to SOL_FUNDA, 0.066f to K.PAPEL, 0.046f to SOL_FUNDA)) forma(arco(m, 0.012f, 0.196f, -0.005f, k, 0f, 360f, 24), L.c(p, n))
        for ((i, p) in listOf(K.PAPEL, K.LADRILLO, K.PAPEL, BANDA_FUNDA).withIndex()) { val y = 0.15f - 0.034f * i
            forma((0..12).map { val t = it / 12f; q(-b + 2f * b * t, y + 0.017f * sin(6.8f * t + 0.55f * i) + 0.014f * t) } + listOf(q(b, 0.012f), q(-b, 0.012f)), L.c(p, n)) }
        // El cartón gastado: las esquinas y la huella redonda del disco.
        if (!L.tinta) { val uso = lerp(L.c(K.PAPEL_VIEJO, n), L.brillo, 0.2f); hilo(listOf(q(s - 0.028f, 2f * s - 0.002f), q(s - 0.003f, 2f * s - 0.004f), q(s - 0.002f, 2f * s - 0.03f)), uso, 1.4f); hilo(arco(m, 0f, s, -0.005f, 0.136f, 20f, 70f, 8), uso.copy(alpha = 0.4f), 0.8f) }
        brillo(listOf(q(-s, 2f * s), q(s, 2f * s)), 0.5f, 0.8f)
    }
    private val ETIQUETA_ROJA = PigmentoPsicodelia(lerp(C.AMARILLO, C.OCRE, 0.2f), C.BERMELLON, C.BERMELLON)
    private val FONDO_FUNDA = PigmentoPsicodelia(lerp(C.AZUL_VERDE, C.TINTA, 0.22f), C.ULTRAMAR, C.ULTRAMAR)
    private val SOL_FUNDA = PigmentoPsicodelia(lerp(C.AMARILLO, C.AMBAR, 0.5f), C.MAGENTA, C.MAGENTA)
    private val BANDA_FUNDA = PigmentoPsicodelia(lerp(C.TINTA, C.AZUL, 0.3f), C.NEGRO, C.NEGRO)

    // ---------------------------------------------------------------- El botón

    /** El botón de solapa: una chapa redonda y abombada, con rayas que ondulan por todo dibujo, recostada en la cajita de cartón de la que salió; al lado, otra vuelta, con su alfiler. */
    private fun LaminaPsicodelia.boton(m: MarcoObjPsicodelia) {
        val r = 0.0172f; val o = V3(0.0045f, r, 0f); val caja = m.enLaTapa(0.0025f, 0.005f, 0.2f)
        // La cajita y, a su izquierda, el otro botón, vuelto y recostado en ella.
        val suelto = m.enLaTapa(-0.0225f, -0.0045f, -0.1f, 0.75f); val rs = 0.0142f; val os = V3(0f, rs, 0f)
        sombra(esquinas(caja, -0.016f, 0.02f, 0f, 0.021f, 0f, 0.012f)); sombra(aro(o, FRENTE, r).map { m.en(it) } + listOf(m.en(0f, 0f, 0f), m.en(0.009f, 0f, 0f))); sombra(aro(os, FRENTE, rs).map { suelto.en(it) } + listOf(suelto.en(-0.004f, 0f, 0f), suelto.en(0.004f, 0f, 0f)))
        caja(caja, -0.016f, 0.02f, 0f, 0.021f, 0f, 0.012f, CARTON, tapa = K.HONDO)
        // El canto de la chapa, el borde y el dibujo: rayas negras que ondulan sobre papel.
        for (i in 2 downTo 1) disco(m, o + V3(0f, 0f, 0.0009f * i), FRENTE, r, K.CROMO)
        fun q(g: Float, k: Float) = m.q(o.x + r * k * cos(g), o.y + r * k * sin(g), -0.0004f)
        val n = m.n(FRENTE); val lleno = 0.8f
        disco(m, o, FRENTE, r * 0.985f, K.LADRILLO); forma((0..25).map { q(it * 0.24166f, lleno) }, L.c(K.PAPEL, n))
        for (i in -2..2) { val ys = (0..16).map { -lleno + 2f * lleno * it / 16f }
            fun x(y: Float, k: Float): Offset { val tope = kotlin.math.sqrt((lleno * lleno - y * y).coerceAtLeast(0f)); val d = (0.345f * i + k + 0.17f * sin(4.4f * y + 0.3f)).coerceIn(-tope, tope); return m.q(o.x + r * d, o.y + r * y, -0.0004f) }
            forma(ys.map { x(it, -0.092f) } + ys.reversed().map { x(it, 0.092f) }, L.c(K.NEGRO, n)) }
        // Lo abombado: el borde en sombra por abajo y a la izquierda, y el reflejo del cielo arriba.
        if (!L.tinta) forma((0..12).map { q(2.7f + 0.26f * it, 0.985f) } + (12 downTo 0).map { q(2.7f + 0.26f * it, 0.985f - 0.24f * sin(0.2618f * it)) }, lerp(ColorPsicodelia.SOMBRA, ColorPsicodelia.TINTA, 0.5f).copy(alpha = 0.34f))
        brillo((0..8).map { q(0.75f + 0.13f * it, 0.92f) } + (8 downTo 0).map { q(0.75f + 0.13f * it, 0.92f - 0.17f * sin(0.3927f * it)) }, 0.8f)
        // El otro, por dentro: el reborde de lata, el fondo en sombra y el alfiler, con su muelle y su cierre.
        disco(suelto, os, FRENTE, rs, K.CROMO); forma(aro(os + V3(0f, 0f, -0.0004f), FRENTE, rs * 0.8f, 22).map { suelto.q(it) }, if (L.tinta) VIOLETA else lerp(L.c(K.CROMO), L.c(K.HONDO), 0.62f))
        fun a(x: Float, y: Float) = suelto.q(os.x + x, os.y + y, -0.0012f)
        val alambre = if (L.tinta) C.PAPEL else lerp(L.c(K.LATON), L.brillo, 0.4f); hilo((0..8).map { val t = 1.7f + 0.55f * it; a(-0.0066f + 0.0026f * cos(t), 0.0026f + 0.0026f * sin(t)) } + listOf(a(0.0094f, -0.0014f)), alambre, 1.5f); hilo(listOf(a(-0.0066f, 0.0052f), a(0.0072f, 0.0052f), a(0.0098f, 0.0024f), a(0.0094f, -0.0014f)), alambre, 1.5f)
    }
    private val CARTON = PigmentoPsicodelia(lerp(C.GASTADO, C.OCRE, 0.3f), C.BERMELLON, C.MAGENTA)
    private val CENTRO = PigmentoPsicodelia(lerp(C.AZUL, C.TINTA, 0.2f), C.ULTRAMAR, C.ULTRAMAR)

    // ---------------------------------------------------------------- La cinta

    /** La cinta para la frente: una tira de tela bordada con su greca en zigzag, cerrada en redondo con un nudo; de las dos puntas, con flecos, una cuelga por el canto del cajón. */
    private fun LaminaPsicodelia.cintaBordada(m: MarcoObjPsicodelia) {
        val r = 0.074f; val alto = 0.044f; val n = 28; val o = V3(-0.014f, 0f, 0.012f)
        fun c(g: Float, y: Float, k: Float = 1f): V3 { val t = Math.toRadians(g.toDouble()); return V3(o.x + r * k * cos(t).toFloat(), y + 0.004f * sin(2.2f * t.toFloat()), o.z + 0.86f * r * k * sin(t).toFloat()) }
        sombra((0 until n).flatMap { val g = it * 360f / n; listOf(m.en(c(g, 0f)), m.en(c(g, alto))) })
        fun tramo(i: Int, p: PigmentoPsicodelia, dentro: Boolean) { val a = i * 360f / n; val b = (i + 1) * 360f / n + 0.6f; val t = Math.toRadians(((a + b) / 2f).toDouble()); val nn = CamaraPsicodelia.unidad(V3(cos(t).toFloat(), 0f, sin(t).toFloat()) * (if (dentro) -1f else 1f))
            cara(m, listOf(c(a, 0f), c(b, 0f), c(b, alto), c(a, alto)), nn, p) }
        // Por dentro, el revés de la tela; por fuera, el bordado: dos galones y la greca en zigzag.
        for (i in 0 until n) tramo(i, REVES, true); for (i in 0 until n) tramo(i, TELA_CINTA, false)
        fun borda(gs: List<Float>, y: (Int) -> Float, color: PigmentoPsicodelia, g: Float) { val vis = gs.withIndex().filter { (_, a) -> val t = Math.toRadians(a.toDouble()); m.seVe(c(a, 0f), V3(cos(t).toFloat(), 0f, sin(t).toFloat())) }; hilo(vis.map { (i, a) -> m.q(c(a, y(i), 1.01f)) }, L.c(color), g) }
        val vuelta = (0..48).map { 150f + 7.5f * it }
        borda(vuelta, { alto * 0.9f }, GALON, 2.1f); borda(vuelta, { alto * 0.1f }, GALON, 2.1f); borda((0..26).map { 146f + 14f * it }, { if (it % 2 == 0) alto * 0.27f else alto * 0.74f }, GRECA, 2.3f)
        // El nudo y las dos puntas, las dos del derecho: una cuelga por el canto del cajón; la otra se queda tendida en la tapa, donde le da la lámpara.
        val nudo = c(298f, alto * 0.48f, 1.05f); val canto = (2.192f - m.o.z) / m.tam; val f = V3(0f, 0.001f, 0f)
        fun punta(ps: List<V3>, an: V3, tendida: Boolean) {
            cinta(m, ps, an, TELA_CINTA, REVES)
            for (s in listOf(-0.82f, 0.82f)) hilo(ps.map { m.q(it + an * s + f) }, L.c(GALON, m.n(ARRIBA)), 1.5f)
            hilo(ps.withIndex().filter { it.index % 3 == 0 }.mapIndexed { j, (_, q) -> m.q(q + an * (if (j % 2 == 0) 0.42f else -0.42f) + f) }, L.c(GRECA), 1.6f)
            val fin = ps.last(); val va = (m.q(fin) - m.q(ps[ps.size - 3])).let { it / it.getDistance().coerceAtLeast(0.01f) }; val fleco = if (tendida && !L.tinta) lerp(L.c(TELA_CINTA), L.brillo, 0.4f * L.v.noche) else L.c(TELA_CINTA)
            for (j in 0..5) { val b = m.q(fin + an * (-0.92f + 0.368f * j)); hilo(listOf(b, b + va * 4.2f + Offset(0.35f * (j - 2.5f), 0f)), fleco, 1.1f, true) }
            if (tendida) for (s in listOf(-1f, 1f)) filo(ps.drop(4).map { m.q(it + an * s + f) }, 1f, 0.9f)
        }
        punta(PiezasObjFrente.curva(listOf(nudo, V3(nudo.x + 0.03f, 0.012f, nudo.z + 0.004f), V3(nudo.x + 0.066f, 0.004f, nudo.z + 0.0f), V3(nudo.x + 0.1f, 0.003f, nudo.z - 0.008f)), 6), V3(-0.002f, 0f, -0.0165f), tendida = true)
        punta(PiezasObjFrente.curva(listOf(nudo, V3(nudo.x + 0.004f, 0.012f, nudo.z - 0.01f), V3(nudo.x + 0.006f, 0.002f, canto + 0.004f), V3(nudo.x + 0.006f, -0.012f, canto - 0.004f), V3(nudo.x + 0.003f, -0.034f, canto - 0.003f), V3(nudo.x + 0.006f, -0.056f, canto - 0.006f)), 6), V3(-0.0155f, 0f, 0f), tendida = false)
        val b = m.q(nudo); val k = m.k * 0.0165f; forma((0..11).map { val t = it * 0.5236f; b + Offset(k * 0.85f * cos(t), k * 1.05f * sin(t)) }, L.c(NUDO, m.n(FRENTE)), true); hilo(listOf(b + Offset(-1.8f, -2.2f), b + Offset(1.6f, 2f)), L.c(GRECA), 1.2f)
    }
    private val REVES = PigmentoPsicodelia(lerp(C.PUERTA, C.TINTA, 0.42f), VIOLETA, VIOLETA)
    private val TELA_CINTA = PigmentoPsicodelia(lerp(C.MOLDURA, C.CREMA, 0.3f), C.PAPEL, C.PAPEL)
    private val GRECA = PigmentoPsicodelia(lerp(C.PUERTA, C.BERMELLON, 0.12f), C.BERMELLON, C.BERMELLON)
    private val GALON = PigmentoPsicodelia(lerp(C.AZUL, C.TINTA, 0.15f), C.ULTRAMAR, C.ULTRAMAR)
    private val NUDO = PigmentoPsicodelia(lerp(C.MOLDURA, C.CREMA, 0.6f), C.PAPEL, C.PAPEL)

    // ---------------------------------------------------------------- La flor

    /** La flor: un clavel de jardín, de borde rizado, con su capullo al lado, en un vaso de agua. */
    private fun LaminaPsicodelia.flor(m: MarcoObjPsicodelia) {
        val r = 0.0255f; val h = 0.058f; val agua = 0.039f
        sombra(aro(V3(0f, 0f, 0f), ARRIBA, r).map { m.en(it) } + aro(V3(0f, h, 0f), ARRIBA, r).map { m.en(it) } + listOf(m.en(-0.03f, 0.13f, 0f), m.en(0.025f, 0.13f, 0f)))
        val flor = V3(-0.012f, 0.121f, -0.004f); val brote = V3(0.034f, 0.108f, 0.004f)
        // De noche, el tallo mira a la lámpara: si no, se pierde contra la mata de detrás.
        val dia = L.c(K.TALLO, m.n(V3(-0.5f, 0.2f, -0.8f))); val tallo = if (L.tinta) dia else lerp(dia, L.c(K.TALLO, m.n(V3(0.45f, 0.7f, -0.55f))), L.v.noche.coerceIn(0f, 1f)); val hondo = if (L.tinta) L.c(TALLO_HONDO) else lerp(L.c(TALLO_HONDO), tallo, 0.45f * L.v.noche)
        fun curva(a: V3, b: V3, c: V3) = PiezasObjFrente.curva(listOf(a, b, c), 6).map { m.q(it) }
        // El vaso por detrás, el agua y los tallos dentro.
        val orilla = aro(V3(0f, h, 0f), ARRIBA, r); forma(envolvente(orilla.map { m.q(it) } + aro(V3(0f, 0f, 0f), ARRIBA, r * 0.82f).map { m.q(it) }), L.c(K.VIDRIO, m.n(FRENTE)), true)
        forma(envolvente(aro(V3(0f, agua, 0f), ARRIBA, r * 0.95f).map { m.q(it) } + aro(V3(0f, 0.004f, 0f), ARRIBA, r * 0.8f).map { m.q(it) }), L.c(AGUA, m.n(FRENTE)))
        val largo = curva(V3(0.01f, 0.008f, 0f), V3(0.004f, 0.056f, 0f), flor); val corto = curva(V3(-0.01f, 0.01f, 0f), V3(0.012f, 0.06f, 0f), brote)
        hilo(largo, tallo, 2.8f, true); hilo(corto, hondo, 2.2f, true)
        filo(largo.map { it + Offset(0.9f, -0.2f) }, 1f, 0.9f); filo(corto.map { it + Offset(0.7f, -0.2f) }, 0.8f, 0.75f)
        // Las hojas, largas y estrechas, en pares.
        for ((y, s, l) in listOf(Triple(0.07f, -1f, 0.036f), Triple(0.072f, 1f, 0.03f), Triple(0.09f, -1f, 0.02f))) { val a = V3(0.002f, y, 0f); val b = m.q(a); val c = m.q(a + V3(s * l * 0.6f, l * 0.55f, -0.004f)); val d = m.q(a + V3(s * l, l * 0.42f, -0.008f)); forma(listOf(b, c + Offset(0f, -1.2f), d, c + Offset(0f, 1.2f)), if (s < 0f) tallo else hondo, true) }
        // Lo que tapa el vaso: el filo de la orilla, el del agua y los reflejos.
        hilo(aro(V3(0f, agua, 0f), ARRIBA, r * 0.95f).map { m.q(it) }.let { it + it[0] }, if (L.tinta) C.PAPEL else lerp(L.c(AGUA), L.brillo, 0.5f), 0.8f)
        hilo(orilla.map { m.q(it) }.let { it + it[0] }, if (L.tinta) C.NEGRO else lerp(L.c(K.VIDRIO), L.brillo, 0.55f), 1.1f); brillo(listOf(m.q(-r * 0.62f, 0.051f, -r * 0.66f), m.q(-r * 0.52f, 0.01f, -r * 0.6f)), 0.85f, 1.7f); brillo(listOf(m.q(r * 0.66f, 0.046f, -r * 0.55f), m.q(r * 0.56f, 0.016f, -r * 0.52f)), 0.4f, 0.9f)
        // De noche, la lámpara le da al vaso por el costado de la derecha y en la orilla.
        filo(listOf(m.q(r * 0.97f, h, 0f), m.q(r * 0.9f, 0.028f, 0f), m.q(r * 0.83f, 0.003f, 0f)), 1.3f); filo((16..25).map { orilla[it] }.map { m.q(it) }, 1.3f)
        // El cáliz y los pétalos: tres pisos de abanicos rizados, del oscuro de atrás al claro de delante.
        for ((c, k) in listOf(brote to 0.55f, flor to 1f)) {
            val b = m.q(c); val u = 0.0265f * m.k * k
            forma(listOf(b + Offset(-0.24f * u, -0.3f * u), b + Offset(0.24f * u, -0.3f * u), b + Offset(0.17f * u, 0.62f * u), b + Offset(-0.17f * u, 0.62f * u)), if (k < 1f) hondo else tallo, true)
            for ((i, piso) in (if (k < 1f) listOf(Petalos(0f, -0.42f, 0.62f, 0.9f, 1)) else listOf(Petalos(0f, -0.5f, 1.32f, 1.08f, 0), Petalos(-0.16f, -0.36f, 1.08f, 0.82f, 1), Petalos(0.2f, -0.2f, 0.84f, 0.62f, 2))).withIndex()) {
                val p = listOf(CLAVEL_HONDO, K.ROSA, CLAVEL_CLARO)[piso.tono]; val puntas = 9
                val fleco = (0..puntas * 2).map { val t = it / (puntas * 2f); val g = 3.36f - 3.58f * t; val f = if (it % 2 == 0) 1f else 0.86f; Offset(b.x + (piso.x + piso.w * f * cos(g)) * u, b.y + (piso.y - piso.h * f * (0.18f + 0.82f * sin(g).coerceAtLeast(-0.1f))) * u) }
                forma(fleco + listOf(b + Offset((piso.x + 0.2f) * u, 0.1f * u), b + Offset((piso.x - 0.2f) * u, 0.1f * u)), L.c(p, m.n(V3(0f, 0.25f + 0.2f * i, -1f))), true)
                if (k == 1f) { val raya = L.c(listOf(CLAVEL_FONDO, CLAVEL_HONDO, K.ROSA)[piso.tono], m.n(FRENTE)); for (j in listOf(4, 8, 11, 14)) { val f = fleco[j]; val a = b + Offset(piso.x * u, 0f); hilo(listOf(a + (f - a) * 0.45f, a + (f - a) * 0.86f), raya, 0.9f) } }
            }
        }
    }
    private class Petalos(val x: Float, val y: Float, val w: Float, val h: Float, val tono: Int)
    private val TALLO_HONDO = PigmentoPsicodelia(lerp(Color(0xFF5B6E45), C.TINTA, 0.35f), VIOLETA, VIOLETA)
    private val AGUA = PigmentoPsicodelia(lerp(C.AZUL_VERDE, C.NIEBLA, 0.45f), C.ULTRAMAR, C.ULTRAMAR)
    private val CLAVEL_FONDO = PigmentoPsicodelia(lerp(C.PUERTA, C.TINTA, 0.25f), C.NEGRO, C.NEGRO)
    private val CLAVEL_HONDO = PigmentoPsicodelia(lerp(Color(0xFFC56A66), C.PUERTA, 0.25f), VIOLETA, VIOLETA)
    private val CLAVEL_CLARO = PigmentoPsicodelia(lerp(Color(0xFFE2A198), C.MOLDURA, 0.5f), C.PAPEL, C.PAPEL)
}
