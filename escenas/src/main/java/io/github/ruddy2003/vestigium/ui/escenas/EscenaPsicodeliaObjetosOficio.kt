package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.LaminaPsicodelia.Companion.ARRIBA
import io.github.ruddy2003.vestigium.ui.escenas.LaminaPsicodelia.Companion.FRENTE
import io.github.ruddy2003.vestigium.ui.escenas.LaminaPsicodelia.Companion.aro
import io.github.ruddy2003.vestigium.ui.escenas.LaminaPsicodelia.Companion.esquinas
import kotlin.math.cos
import kotlin.math.sin

/**
 * Los objetos del oficio de David, con lo que los explica: el pincel de rotulista, cargado y cruzado en su lata de esmalte, junto a la
 * curva que acaba de hacer de una pasada; el frasco de tinta china con la plumilla mojada; la regla T y la escuadra, contra la columna; la
 * carpeta de dibujos, de cartón, con sus cintas y las esquinas blandas; y el cuaderno de bocetos, abierto contra el tarro de los lápices.
 */
internal object OficioPsicodelia {
    private val C = ColorPsicodelia
    private val K = ColorObjPsicodelia

    fun LaminaPsicodelia.pieza(id: String, m: MarcoObjPsicodelia) = when (id) {
        "pincel" -> pincel(m)
        "tinta" -> tinta(m)
        "regla" -> regla(m)
        "carpeta" -> carpeta(m)
        "cuaderno" -> cuaderno(m)
        else -> Unit
    }

    // ---------------------------------------------------------------- El pincel

    /** El pincel de rotulista: el mango largo y lacado, la virola y el pelo largo y fino cargado de pintura; descansa en la lata de esmalte. */
    private fun LaminaPsicodelia.pincel(m: MarcoObjPsicodelia) {
        val r = 0.043f; val h = 0.07f; val lata = V3(-0.03f, 0f, 0.036f)
        val cola = V3(0.137f, 0.0085f, -0.05f); val punta = V3(-0.142f, 0.106f, -0.012f)
        fun s(t: Float) = cola + (punta - cola) * t
        // Una hoja de papel con la curva recién hecha, de una pasada: sobre ella se recorta el mango.
        val hoja = listOf(V3(-0.108f, 0.001f, -0.078f), V3(0.095f, 0.001f, -0.084f), V3(0.125f, 0.001f, 0.028f), V3(-0.085f, 0.001f, 0.04f))
        sombra(aro(lata, ARRIBA, r).map { m.en(it) } + aro(lata + V3(0f, h, 0f), ARRIBA, r).map { m.en(it) }); sombra(listOf(m.en(s(0f)), m.en(s(0.03f)), m.en(s(0.4f)), m.en(s(0.8f))))
        cara(m, hoja, ARRIBA, K.PAPEL_VIEJO)
        hilo((0..14).map { val t = it / 14f; m.q(-0.082f + 0.105f * t, 0.002f, -0.058f + 0.014f * sin(6.2f * t)) }, L.c(K.LADRILLO, ARRIBA), 2.2f)
        // La lata: el metal, la etiqueta sin letras, el borde y la pintura, con su chorrete.
        cilindro(m, lata, lata + V3(0f, h, 0f), r, K.CROMO, tapa = K.CROMO, tiras = 6)
        cilindro(m, lata + V3(0f, 0.013f, 0f), lata + V3(0f, 0.052f, 0f), r * 1.015f, K.AZUL, tapa = null, tiras = 6)
        disco(m, lata + V3(0f, h + 0.0005f, 0f), ARRIBA, r * 0.86f, K.LADRILLO)
        brillo(aro(lata + V3(-0.012f, h + 0.001f, 0.012f), ARRIBA, r * 0.3f, 12).map { m.q(it) }, 0.35f)
        val b = m.q(lata + V3(0.012f, h, -0.0405f)); hilo(listOf(b, b + Offset(0.2f, 5.5f)), L.c(K.LADRILLO), 2.4f); hilo(listOf(b + Offset(3.2f, -0.2f), b + Offset(3.3f, 2.6f)), L.c(K.LADRILLO), 1.9f)
        // El pincel, por encima del borde de la lata: el mango lacado, con la punta clara, y la virola.
        cilindro(m, s(0f), s(0.09f), 0.0058f, K.PAPEL_VIEJO, rb = 0.0078f, tiras = 3); cilindro(m, s(0.09f), s(0.26f), 0.0078f, MANGO, rb = 0.0104f, tapa = null, tiras = 3); cilindro(m, s(0.26f), s(0.58f), 0.0104f, MANGO, rb = 0.0074f, tapa = null, tiras = 3)
        cilindro(m, s(0.58f), s(0.72f), 0.0084f, K.CROMO, tapa = null, tiras = 3); for (t in listOf(0.61f, 0.68f)) hilo(listOf(m.q(s(t) + V3(0.0025f, 0.0075f, 0f)), m.q(s(t) - V3(0.0025f, 0.0075f, 0f))), L.c(K.HONDO), 0.7f)
        // El pelo: ancho en la virola, un poco panzudo y en filo en la punta, mojado hasta la mitad.
        val a = m.q(s(0.715f)); val z = m.q(s(1.03f)); val u = (z - a) / (z - a).getDistance(); val w = Offset(-u.y, u.x); val g = 0.0112f * m.k; val d = (z - a).getDistance()
        fun e(t: Float) = g * (if (t < 0.4f) 0.76f + 0.6f * t else 1f - 0.96f * ((t - 0.4f) / 0.6f) * ((t - 0.4f) / 0.6f))
        fun pelo(t0: Float, c: Color) { val ts = (0..8).map { t0 + (1f - t0) * it / 8f }; forma(ts.map { a + u * (d * it) + w * e(it) } + ts.reversed().map { a + u * (d * it) - w * e(it) }, c, true) }
        pelo(0f, L.c(PELO, m.n(FRENTE))); pelo(0.42f, L.c(K.LADRILLO, m.n(V3(0f, 0.4f, -0.9f))))
        for (k in listOf(-0.3f, 0.25f)) hilo(listOf(a + u * (0.06f * d) + w * (k * g), a + u * (0.36f * d) + w * (1.3f * k * g)), if (L.tinta) C.PAPEL else lerp(L.c(PELO), L.c(K.PERAL), 0.45f), 0.7f)
        brillo(listOf(a + u * (0.5f * d) - w * (0.4f * g), a + u * (0.82f * d) - w * (0.2f * g)), 0.6f, 0.9f)
        brillo(listOf(m.q(s(0.13f) + V3(0f, 0.005f, 0f)), m.q(s(0.54f) + V3(0f, 0.005f, 0f))), 0.6f, 0.9f)
    }
    private val MANGO = PigmentoPsicodelia(lerp(C.TINTA, C.AZUL_VERDE, 0.28f), C.NEGRO, C.NEGRO)
    private val PELO = PigmentoPsicodelia(lerp(C.MADERA, C.GASTADO, 0.35f), C.NEGRO, C.NEGRO)

    // ---------------------------------------------------------------- La tinta china

    /** El frasco de tinta china: vidrio de hombros anchos, casi lleno de negro, con su tapón de goma y una etiqueta con una gota; delante, la plumilla mojada. */
    private fun LaminaPsicodelia.tinta(m: MarcoObjPsicodelia) {
        val b = V3(-0.004f, 0f, 0.004f); val r = 0.0245f
        fun y(t: Float) = b + V3(0f, t, 0f)
        val pluma = m.enLaTapa(0.004f, -0.0255f, -0.1f, 0f, 3.1f); val cola = V3(0.07f, 0.0045f, 0.008f); val punta = V3(-0.1f, 0.003f, -0.012f); fun s(t: Float) = cola + (punta - cola) * t
        sombra(aro(b, ARRIBA, r).map { m.en(it) } + aro(y(0.034f), ARRIBA, r).map { m.en(it) } + aro(y(0.06f), ARRIBA, 0.01f, 10).map { m.en(it) }); sombra(listOf(pluma.en(s(0f)), pluma.en(s(0.02f)), pluma.en(s(1f)), pluma.en(s(1f) + V3(0f, 0.004f, 0f))))
        // El cuerpo, el hombro y el cuello: negro por dentro; arriba, la franja de vidrio que la tinta ya no llena.
        cilindro(m, b, y(0.03f), r, K.NEGRO, tapa = null, tiras = 6); cilindro(m, y(0.03f), y(0.037f), r, TINTA_AL_TRASLUZ, rb = r * 0.88f, tapa = null, tiras = 6); cilindro(m, y(0.037f), y(0.043f), r * 0.88f, K.VIDRIO, rb = 0.0115f, tapa = K.VIDRIO, tiras = 6)
        cilindro(m, y(0.042f), y(0.047f), 0.0108f, K.VIDRIO, tapa = null, tiras = 4)
        // El tapón de goma, con su reborde y su pezón.
        cilindro(m, y(0.046f), y(0.052f), 0.0132f, K.LADRILLO, tapa = K.LADRILLO, tiras = 5); cilindro(m, y(0.052f), y(0.0625f), 0.0086f, K.LADRILLO, rb = 0.0066f, tapa = K.LADRILLO, tiras = 4)
        // La etiqueta, ceñida al vidrio, con una gota de tinta por toda seña.
        fun e(g: Float, t: Float, k: Float = 1.02f) = m.q(b + V3(r * k * sin(g), t, -r * k * cos(g)))
        val gs = (0..8).map { -1.02f + 0.22f * it }; forma(gs.map { e(it, 0.006f) } + gs.reversed().map { e(it, 0.0262f) }, L.c(K.PAPEL, m.n(FRENTE)))
        val lado = (0..2).map { 0.42f + 0.16f * it }; if (!L.tinta) forma(lado.map { e(it, 0.006f) } + lado.reversed().map { e(it, 0.0262f) }, L.c(K.PAPEL_VIEJO, m.n(V3(0.8f, 0f, -0.6f))))
        for (t in listOf(0.0078f, 0.0244f)) hilo(gs.map { e(it, t) }, L.c(K.LADRILLO), 0.8f)
        val g = e(-0.16f, 0.0145f); val k = m.k * 0.0052f; forma((0..15).map { val a = it * 0.41888f; val f = if (sin(a) > 0f) 1f + 0.9f * sin(a) * sin(a) * sin(a) else 1f; Offset(g.x + k * cos(a) * (if (sin(a) > 0f) 1f - 0.55f * sin(a) else 1f), g.y - k * sin(a) * f) }, L.c(K.NEGRO))
        // El brillo del vidrio: la ventana de la calle en el hombro y una raya en el costado.
        brillo((0..4).map { e(-1.1f + 0.14f * it, 0.0335f, 0.98f) }, 0.85f, 1.3f); brillo(listOf(e(-1.32f, 0.008f), e(-1.32f, 0.027f)), 0.6f, 1.1f); brillo(listOf(e(1.24f, 0.01f), e(1.24f, 0.026f)), 0.3f, 0.8f)
        // La plumilla: el mango, corto, el casquillo y la punta de acero, con la gota negra que deja en la tapa.
        val gota = pluma.q(-0.103f, 0.001f, -0.03f); forma((0..11).map { val a = it * 0.5236f; gota + Offset(2.6f * cos(a) * (1f + 0.16f * sin(3f * a)), 1.2f * sin(a)) }, L.c(K.NEGRO))
        cilindro(pluma, s(0f), s(0.22f), 0.0044f, K.LADRILLO, rb = 0.0072f, tiras = 3); cilindro(pluma, s(0.22f), s(0.4f), 0.0072f, K.LADRILLO, rb = 0.0064f, tapa = null, tiras = 3); cilindro(pluma, s(0.4f), s(0.5f), 0.0068f, K.LATON, tapa = null, tiras = 3)
        // La punta de acero, clara: los hombros anchos, el ojo y la ranura que la parte en dos hasta el pico; solo la puntita va mojada.
        val pa = pluma.q(s(0.49f)); val pz = pluma.q(s(1f)); val pu = (pz - pa) / (pz - pa).getDistance(); val pw = Offset(-pu.y, pu.x); val pl = (pz - pa).getDistance(); val pg = 0.0098f * pluma.k
        fun en(t: Float, k: Float) = pa + pu * (pl * t) + pw * (pg * k)
        val perfil = listOf(0f to 0.62f, 0.2f to 1.02f, 0.4f to 1f, 0.62f to 0.62f, 0.82f to 0.32f, 1f to 0.16f); val acero = L.c(K.CROMO, ARRIBA)
        for (l in listOf(-1f, 1f)) forma(perfil.map { (t, k) -> en(t, l * k) } + listOf(en(1f, 0.05f * l), en(0.45f, 0.02f * l), en(0f, 0f)), if (L.tinta) acero else if (l < 0f) lerp(acero, L.brillo, 0.35f) else lerp(acero, L.c(K.HONDO, ARRIBA), 0.18f), true)
        hilo(listOf(en(0.42f, 0f), en(1f, 0f)), L.c(K.HONDO), 0.9f); forma((0..9).map { val a = it * 0.62832f; en(0.36f, 0f) + Offset(1.5f * cos(a), 1.1f * sin(a)) }, L.c(K.HONDO))
        for (l in listOf(-1f, 1f)) hilo(listOf(en(0.93f, 0.17f * l), en(1.02f, 0.09f * l)), L.c(K.NEGRO), 0.9f)
        filo(perfil.map { (t, k) -> en(t, -k) }, 0.8f, 0.8f)
        brillo(listOf(pluma.q(s(0.06f) + V3(0f, 0.005f, 0f)), pluma.q(s(0.38f) + V3(0f, 0.005f, 0f))), 0.4f, 0.8f)
    }
    private val TINTA_AL_TRASLUZ = PigmentoPsicodelia(lerp(C.TINTA, C.PIZARRA, 0.5f), C.ULTRAMAR, C.ULTRAMAR)

    // ---------------------------------------------------------------- La regla T

    /** La regla T, de peral, con la cabeza en la tapa y la hoja tumbada contra la columna, y la escuadra de celuloide apoyada en ella. */
    private fun LaminaPsicodelia.regla(m: MarcoObjPsicodelia) {
        val g = 0.6f; val u = Offset(sin(g), cos(g)); val w = Offset(cos(g), -sin(g)); val o = Offset(-0.13f, 0.112f)
        fun e(a: Float, b: Float) = Offset(o.x + u.x * a + w.x * b, o.y + u.y * a + w.y * b)
        fun en(a: Float, b: Float, z: Float) = e(a, b).let { m.en(it.x, it.y, z) }
        val hoja = listOf(e(0f, -0.032f), e(0.62f, -0.032f), e(0.62f, 0.032f), e(0f, 0.032f)); val cabeza = listOf(e(-0.034f, -0.15f), e(0.034f, -0.15f), e(0.034f, 0.15f), e(-0.034f, 0.15f))
        // La sombra: la de la cabeza, que toca la tapa por una esquina, y la de la hoja, que se aparta de ella hacia la columna.
        sombra(listOf(en(-0.034f, 0.15f, 0f), en(0.034f, 0.15f, 0f), en(-0.034f, 0.15f, 0.02f), en(-0.034f, -0.02f, 0f), en(0.034f, -0.02f, 0f)))
        conGrueso(m, hoja, 0.004f, 0.016f, HOJA_T, PERAL_HONDO)
        // El canto de celuloide, por el lado de trazar, con sus divisiones, y la veta.
        fun q(a: Float, b: Float, z: Float = 0.0035f) = e(a, b).let { m.q(it.x, it.y, z) }
        forma(listOf(q(0.04f, -0.032f), q(0.62f, -0.032f), q(0.62f, -0.019f), q(0.04f, -0.019f)), L.c(K.AMBAR, m.n(FRENTE)))
        val raya = L.c(K.HONDO); for (i in 1..17) hilo(listOf(q(0.04f + 0.0325f * i, -0.019f), q(0.04f + 0.0325f * i, if (i % 4 == 0) -0.001f else -0.0095f)), raya, 0.7f)
        if (!L.tinta) { val veta = lerp(L.c(HOJA_T), L.c(K.HONDO), 0.22f); for ((b, a0, a1) in listOf(Triple(0.009f, 0.06f, 0.42f), Triple(0.02f, 0.16f, 0.57f))) hilo(listOf(q(a0, b), q(a1, b)), veta, 0.6f) }
        val ojal = e(0.592f, 0.008f); hilo(LaminaPsicodelia.arco(m, ojal.x, ojal.y, 0.0035f, 0.0088f, 0f, 360f, 10), raya, 1f); forma(LaminaPsicodelia.arco(m, ojal.x, ojal.y, 0.0035f, 0.007f, 0f, 360f, 10), L.c(K.HONDO))
        conGrueso(m, cabeza, -0.008f, 0.004f, CABEZA_T, K.NOGAL)
        for ((a, b) in listOf(-0.014f to -0.014f, 0.014f to 0.014f, -0.014f to 0.014f, 0.014f to -0.014f)) { val c = q(a, b, -0.0085f); forma(listOf(c + Offset(-0.9f, 0f), c + Offset(0f, -0.9f), c + Offset(0.9f, 0f), c + Offset(0f, 0.9f)), L.c(K.LATON)) }
        brillo(listOf(q(0.03f, -0.14f, -0.0085f), q(0.03f, 0.14f, -0.0085f)), 0.4f, 0.8f); brillo(listOf(q(0.06f, 0.03f), q(0.6f, 0.03f)), 0.35f, 0.7f)
        // La escuadra de celuloide, de pie delante, recostada en la cabeza: por el hueco se ve lo de atrás.
        val s = m.enLaTapa(-0.36f, -0.075f, 0.06f, 0.2f); val t = 0.006f; val l = 0.225f
        sombra(listOf(s.en(0f, 0f, 0f), s.en(l, 0f, 0f), s.en(0f, l, 0f), s.en(0f, 0f, t), s.en(l, 0f, t)))
        val n = L.c(K.AMBAR, s.n(FRENTE)); val a = Offset(0f, 0f); val b = Offset(l, 0f); val c = Offset(0f, l); val a1 = Offset(0.034f, 0.034f); val b1 = Offset(l - 0.082f, 0.034f); val c1 = Offset(0.034f, l - 0.082f)
        fun lado(p0: Offset, p1: Offset, p2: Offset, p3: Offset) = forma(listOf(s.q(p0.x, p0.y, 0f), s.q(p1.x, p1.y, 0f), s.q(p2.x, p2.y, 0f), s.q(p3.x, p3.y, 0f)), n, true)
        cara(s, listOf(V3(a.x, a.y, 0f), V3(c.x, c.y, 0f), V3(c.x, c.y, t), V3(a.x, a.y, t)), V3(-1f, 0f, 0f), K.AMBAR)
        lado(a, b, b1, a1); lado(b, c, c1, b1); lado(c, a, a1, c1)
        brillo(listOf(s.q(0.016f, l - 0.024f, -0.001f), s.q(l - 0.024f, 0.016f, -0.001f)), 0.6f, 0.9f); hilo(listOf(s.q(0.034f, 0.034f, -0.001f), s.q(l - 0.082f, 0.034f, -0.001f)), if (L.tinta) C.NEGRO else lerp(n, L.c(K.HONDO), 0.35f), 0.7f)
    }
    // La madera de la regla, un punto más honda y rojiza que el pino de la tapa, para que no se fundan: la hoja, su canto y la cabeza, de cerezo.
    private val HOJA_T = PigmentoPsicodelia(lerp(K.PERAL.c, C.OXIDO, 0.24f), C.BERMELLON, C.MAGENTA)
    private val PERAL_HONDO = PigmentoPsicodelia(lerp(C.GASTADO, C.MADERA, 0.75f), C.NEGRO, C.NEGRO)
    private val CABEZA_T = PigmentoPsicodelia(lerp(C.OXIDO, C.MADERA, 0.3f), C.MAGENTA, C.MAGENTA)

    // ---------------------------------------------------------------- La carpeta

    /** La carpeta de dibujos: dos tapas de cartón con el lomo y las cantoneras de tela, los dibujos que asoman y las cintas atadas. */
    private fun LaminaPsicodelia.carpeta(m: MarcoObjPsicodelia) {
        val w = 0.245f; val h = 0.335f; val z = -0.001f
        sombra(esquinas(m, -w, w, 0f, h, 0f, 0.035f))
        // La tapa de atrás y las hojas, que asoman por arriba y por un lado.
        conGrueso(m, listOf(Offset(-w, 0f), Offset(w, 0f), Offset(w, h - 0.008f), Offset(w - 0.01f, h), Offset(-w + 0.01f, h), Offset(-w, h - 0.008f)), 0.026f, 0.034f, K.VERDE, K.HONDO)
        for ((x, y, g) in listOf(Triple(0.02f, 0.05f, -0.06f), Triple(-0.03f, 0.034f, 0.04f))) { val s = MarcoObjPsicodelia(m.en(x, 0f, if (x > 0f) 0.02f else 0.012f), m.giro, m.tam, 0.17f)
            fun e(a: Float, b: Float) = s.q(a * cos(g) - b * sin(g), a * sin(g) + b * cos(g), 0f)
            forma(listOf(e(-0.2f, 0.03f), e(0.2f, 0.03f), e(0.2f, h + y), e(-0.2f, h + y)), L.c(if (x > 0f) K.PAPEL_VIEJO else K.PAPEL, s.n(FRENTE)), true)
            // Lo que se ve del dibujo: una orilla de tinta.
            hilo((0..10).map { e(-0.17f + 0.034f * it, h + y - 0.02f - 0.009f * sin(it * 1.1f + x * 90f)) }, L.c(if (x > 0f) K.LADRILLO else K.AZUL), 1.7f) }
        // La tapa de delante.
        conGrueso(m, listOf(Offset(-w, 0.006f), Offset(-w + 0.006f, 0f), Offset(w - 0.006f, 0f), Offset(w, 0.006f), Offset(w, h - 0.012f), Offset(w - 0.013f, h), Offset(-w + 0.016f, h), Offset(-w, h - 0.014f)), 0f, 0.007f, K.VERDE, K.HONDO)
        fun q(x: Float, y: Float) = m.q(x, y, z)
        val n = m.n(FRENTE)
        if (!L.tinta) { val jaspe = lerp(L.c(K.VERDE, n), L.c(K.PAPEL_VIEJO, n), 0.16f); for (i in 0..8) { val x = -0.2f + 0.05f * i; val y = 0.09f + 0.17f * ((i * 37) % 11) / 11f; hilo(listOf(q(x - 0.02f, y), q(x, y + 0.012f), q(x + 0.025f, y + 0.004f)), jaspe, 0.8f) } }
        else for (i in 0..5) hilo((0..12).map { q(-0.21f + 0.035f * it, 0.075f + 0.038f * i + 0.009f * sin(it * 0.9f + i)) }, TintaPsicodelia.VIOLETA, 1.1f)
        val tela = L.c(TELA_LOMO, n); forma(listOf(q(-w, 0.006f), q(-w + 0.006f, 0f), q(w - 0.006f, 0f), q(w, 0.006f), q(w, 0.05f), q(-w, 0.05f)), tela)
        forma(listOf(q(-w, h - 0.014f), q(-w + 0.016f, h), q(-w + 0.08f, h), q(-w, h - 0.08f)), tela); forma(listOf(q(w, h - 0.012f), q(w - 0.013f, h), q(w - 0.08f, h), q(w, h - 0.08f)), tela)
        // Las esquinas blandas: el cartón, a la vista donde la tela se gastó.
        val gastado = L.c(K.PAPEL_VIEJO, n); if (!L.tinta) { hilo(listOf(q(-w + 0.001f, h - 0.02f), q(-w + 0.016f, h - 0.002f), q(-w + 0.03f, h - 0.001f)), gastado, 1.3f); hilo(listOf(q(w - 0.03f, h - 0.001f), q(w - 0.012f, h - 0.002f), q(w - 0.001f, h - 0.018f)), gastado, 1.5f); hilo(listOf(q(-w + 0.004f, 0.003f), q(-w + 0.03f, 0.001f)), gastado, 1.2f) }
        brillo(listOf(q(-w + 0.08f, h - 0.001f), q(w - 0.08f, h - 0.001f)), 0.45f, 0.8f)
        // Las cintas: el lazo de arriba, con sus dos puntas, y la del costado, suelta.
        val o = q(0.005f, h - 0.012f); val k = m.k; val cinta = L.c(CINTA, n); val honda = L.c(CINTA_HONDA, n)
        for (s in listOf(-1f, 1f)) { val lazo = lazada(o, s, 0.062f * k); forma(lazo, cinta, true); forma(lazada(o, s, 0.034f * k), honda) }
        hilo((0..6).map { val t = it / 6f; o + Offset(-(0.012f + 0.045f * t) * k + 1.6f * sin(3f * t), 0.13f * t * k) }, cinta, 2.6f, true); hilo((0..6).map { val t = it / 6f; o + Offset((0.01f + 0.035f * t) * k - 1.4f * sin(3.4f * t), 0.105f * t * k) }, cinta, 2.6f, true)
        forma((0..9).map { val a = it * 0.62832f; o + Offset(2.6f * cos(a), 2.3f * sin(a)) }, cinta, true); hilo(listOf(o + Offset(-0.4f, -1.4f), o + Offset(0.3f, 1.5f)), honda, 0.8f)
    }
    private val TELA_LOMO = PigmentoPsicodelia(lerp(C.PUERTA, C.MADERA, 0.45f), C.NEGRO, C.NEGRO)
    private val CINTA = PigmentoPsicodelia(lerp(C.MOLDURA, C.CREMA, 0.35f), C.PAPEL, C.PAPEL)
    private val CINTA_HONDA = PigmentoPsicodelia(lerp(C.GASTADO, C.MADERA, 0.35f), C.BERMELLON, C.BERMELLON)

    /** Media lazada, desde [o] hacia el lado [s], de [r] de largo. */
    private fun lazada(o: Offset, s: Float, r: Float): List<Offset> = (0..12).map { val t = it / 12f * 6.2832f; val a = r * (0.5f - 0.5f * cos(t)); o + Offset(s * a, -0.16f * a + 0.36f * r * sin(t) * (0.4f + 0.6f * a / r)) }

    // ---------------------------------------------------------------- El cuaderno

    /** El cuaderno de bocetos, abierto y recostado en el tarro de los lápices: en una hoja, el piñón de la casa de enfrente; en la otra, una forma que llena la página; delante, el lápiz. */
    private fun LaminaPsicodelia.cuaderno(m: MarcoObjPsicodelia) {
        val w = 0.102f; val h = 0.142f; val abre = 0.03f
        // El tarro, de pie detrás.
        val tarro = MarcoObjPsicodelia(m.en(V3(0.052f, 0f, 0.075f)).let { V3(it.x, ObjetosPsicodelia.ALTO, it.z + 0.04f) }, m.giro, m.tam)
        sombra(aro(V3(0f, 0f, 0f), ARRIBA, 0.034f).map { tarro.en(it) } + aro(V3(0f, 0.12f, 0f), ARRIBA, 0.034f).map { tarro.en(it) }); sombra(esquinas(m, -w, w, 0f, h, 0f, 0.012f))
        for ((x, t, p) in listOf(Triple(-0.018f, 0.2f, K.PERAL), Triple(0.004f, 0.225f, K.LADRILLO), Triple(0.02f, 0.19f, K.AZUL))) {
            val a = V3(x * 0.5f, 0.06f, 0.01f); val b = V3(x * 2f, t - 0.022f, 0.012f); cilindro(tarro, a, b, 0.0058f, p, tapa = null, tiras = 3)
            val c = b + (b - a) * (0.022f / 0.13f); cilindro(tarro, b, c, 0.0058f, MADERA_LAPIZ, rb = 0.0008f, tapa = null, tiras = 2)
        }
        cilindro(tarro, V3(0f, 0f, 0f), V3(0f, 0.125f, 0f), 0.034f, K.TELA, tapa = null, tiras = 5)
        // Las tapas, que asoman alrededor, y las dos páginas, un poco vueltas hacia quien mira.
        for (s in listOf(-1f, 1f)) {
            val ns = CamaraPsicodelia.unidad(V3(-s * abre / w, 0f, -1f)); fun e(a: Float, y: Float, z: Float = 0f) = V3(s * a, y, -abre * a / w + z)
            cara(m, listOf(e(0f, -0.004f, 0.006f), e(w + 0.006f, -0.004f, 0.006f), e(w + 0.006f, h + 0.006f, 0.006f), e(0f, h + 0.006f, 0.006f)), ns, K.AZUL)
            cara(m, listOf(e(w + 0.006f, -0.004f, 0.006f), e(w + 0.006f, h + 0.006f, 0.006f), e(w + 0.006f, h + 0.006f, 0.011f), e(w + 0.006f, -0.004f, 0.011f)), V3(s, 0f, 0f), K.AZUL)
            cara(m, listOf(e(0f, 0f), e(w, 0.002f), e(w, h - 0.001f), e(0f, h)), ns, if (s < 0f) K.PAPEL else K.PAPEL, false)
            if (!L.tinta) forma(listOf(m.q(e(0f, 0f)), m.q(e(0.018f, 0f)), m.q(e(0.018f, h)), m.q(e(0f, h))), lerp(L.c(K.PAPEL, m.n(ns)), L.c(K.HONDO, m.n(ns)), 0.2f))
        }
        val grafito = if (L.tinta) ColorPsicodelia.NEGRO else lerp(L.c(K.HONDO), L.c(K.PAPEL), 0.12f)
        fun i(x: Float, y: Float) = m.q(-x, y, -abre * x / w - 0.001f)
        fun d(x: Float, y: Float) = m.q(x, y, -abre * x / w - 0.001f)
        // La casa de enfrente, a lápiz: el piñón, la ventana salediza y la escalera.
        hilo(listOf(i(0.088f, 0.03f), i(0.088f, 0.086f), i(0.056f, 0.126f), i(0.026f, 0.086f), i(0.026f, 0.03f)), grafito, 1.1f); hilo(listOf(i(0.095f, 0.083f), i(0.056f, 0.131f), i(0.019f, 0.083f)), grafito, 0.9f)
        forma(listOf(i(0.078f, 0.05f), i(0.056f, 0.05f), i(0.056f, 0.078f), i(0.078f, 0.078f)), L.c(K.LADRILLO)); hilo(listOf(i(0.067f, 0.05f), i(0.067f, 0.078f)), L.c(K.PAPEL), 0.8f); forma(listOf(i(0.062f, 0.092f), i(0.05f, 0.092f), i(0.05f, 0.107f), i(0.062f, 0.107f)), grafito)
        forma(listOf(i(0.046f, 0.03f), i(0.034f, 0.03f), i(0.034f, 0.06f), i(0.046f, 0.06f)), grafito); hilo(listOf(i(0.095f, 0.028f), i(0.02f, 0.028f)), grafito, 0.9f); for (j in 0..1) hilo(listOf(i(0.08f - 0.004f * j, 0.019f - 0.008f * j), i(0.034f + 0.008f * j, 0.019f - 0.008f * j)), grafito, 0.6f)
        // La forma: tres ondas que se hinchan hasta llenar la hoja.
        for ((j, c) in listOf(L.c(K.AZUL), L.c(K.LADRILLO), grafito).withIndex()) { val y = 0.098f - 0.034f * j
            forma((0..10).map { val t = it / 10f; d(0.022f + 0.068f * t, y + 0.014f * sin(5.4f * t + 0.5f * j) + 0.013f) } + (10 downTo 0).map { val t = it / 10f; d(0.022f + 0.068f * t, y + 0.014f * sin(5.4f * t + 0.5f * j) - 0.012f * sin(3.1416f * t).coerceAtLeast(0.12f)) }, c) }
        // El lápiz, delante, en la tapa del cajón.
        val s = m.enLaTapa(0.006f, -0.05f, 0.12f); val a = V3(0.096f, 0.005f, 0.006f); val b = V3(-0.056f, 0.005f, -0.016f); fun l(t: Float) = a + (b - a) * t
        sombra(listOf(s.en(l(0f)), s.en(l(0.02f)), s.en(l(1f)), s.en(l(1f) + V3(0f, 0.006f, 0f))))
        cilindro(s, l(0f), l(0.07f), 0.0058f, K.ROSA, tiras = 3); cilindro(s, l(0.07f), l(0.13f), 0.006f, K.LATON, tapa = null, tiras = 3); cilindro(s, l(0.13f), l(0.84f), 0.0058f, LAPIZ, tapa = null, tiras = 3)
        cilindro(s, l(0.84f), l(0.96f), 0.0058f, MADERA_LAPIZ, rb = 0.0016f, tapa = null, tiras = 2); cilindro(s, l(0.95f), l(1f), 0.0018f, K.NEGRO, rb = 0.0004f, tapa = null, tiras = 2)
    }
    private val MADERA_LAPIZ = PigmentoPsicodelia(lerp(C.CREMA, C.GASTADO, 0.2f), C.PAPEL, C.PAPEL)
    private val LAPIZ = PigmentoPsicodelia(lerp(C.AMBAR, C.AMARILLO, 0.4f), C.BERMELLON, C.MAGENTA)
}
