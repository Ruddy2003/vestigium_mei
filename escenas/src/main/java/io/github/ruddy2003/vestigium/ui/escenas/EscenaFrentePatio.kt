package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraFrente.eje
import io.github.ruddy2003.vestigium.ui.escenas.CamaraFrente.p
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ALTO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.agua
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.capaSombra
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.reflejoMojado
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.reflejoRoto
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.sombra
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.Semilla

/**
 * El patio del desguace de Brun: el suelo, que va de las **losas** del borde a la **tierra apisonada** de aquí, negra de
 * aceite; la **vía** por donde salen las vagonetas de chatarra; el **charco**; y la **dársena**, a la derecha, con el
 * remolcador y el reflejo del barrio.
 */
internal object PatioFrente {
    private val C = ColorFrente

    /** El borde de la dársena: paralelo a la grada, a [BORDE] metros de su eje, y de frente a [CERCA] metros de quien mira. */
    const val BORDE = 9.4f
    private const val CERCA = 13f
    private const val FIN = 27.5f

    private fun alBorde(z: Float, u: Float) = eje((z - CamaraFrente.PROA.y + CamaraFrente.GRADA_X * u) / CamaraFrente.GRADA_Z, u, 0f)
    private val ESQUINA: V3 = alBorde(CERCA, BORDE)

    /** El hueco de la dársena en el lienzo, de borde a borde. */
    private fun hueco(): List<Offset> { val a = ESQUINA; val b = eje(FIN, BORDE, 0f); return listOf(p(a), p(b), Offset(p(b).x, 141f), Offset(ANCHO + 4f, 141f), Offset(ANCHO + 4f, p(a).y)) }

    // ---------------------------------------------------------------- El suelo

    fun DrawScope.suelo(v: VistaFrente) {
        val lejos = v.piso(v.nevado(lerp(C.POLVO, C.HORMIGON, 0.4f)), 50f); val medio = v.piso(v.nevado(lerp(C.POLVO, C.TIERRA, 0.3f)), 16f); val cerca = v.piso(v.nevado(lerp(C.TIERRA, C.OXIDO_HONDO, 0.45f), v.nieve * 0.95f), 7f)
        val alto = p(0f, 0f, 58f).y; val tinta = v.l.tono(C.TINTA)
        drawPath(poligono(listOf(Offset(-4f, alto + 0.8f), Offset(120f, alto - 0.6f), Offset(ANCHO + 4f, alto - 0.4f), Offset(ANCHO + 4f, ALTO + 4f), Offset(-4f, ALTO + 4f))),
            Brush.verticalGradient(0f to lejos, 0.3f to medio, 0.56f to lerp(medio, cerca, 0.6f), 0.78f to lerp(cerca, tinta, 0.07f * v.noche), 1f to lerp(cerca, tinta, 0.3f + 0.08f * v.noche), startY = alto, endY = ALTO))
        val aceite = lerp(v.l.tono(C.OXIDO_HONDO), tinta, 0.5f); val claro = v.piso(v.nevado(lerp(C.POLVO, C.HUESO_VIEJO, 0.25f)), 10f)
        // Las rodadas del camión, hacia la grada: dos surcos hondos con su lomo claro.
        for (u in listOf(5.7f, 7.5f)) {
            fun q(t: Float, d: Float) = p(eje(t, u + d, 0f))
            drawPath(poligono(q(-15.6f, -0.26f), q(-15.6f, 0.26f), q(12f, 0.22f), q(12f, -0.22f)), aceite.copy(alpha = 0.34f * (1f - 0.5f * v.nieve)))
            drawPath(poligono(q(-15.6f, 0.26f), q(-15.6f, 0.36f), q(12f, 0.3f), q(12f, 0.22f)), claro.copy(alpha = 0.5f))
        }
        val az = Azar(Semilla.de("frente", "suelo"))
        // El aceite: manchas grandes y pocas, más hondas cuanto más cerca.
        for ((x, y, w) in listOf(Triple(70f, 208f, 40f), Triple(196f, 209f, 34f), Triple(150f, 246f, 58f), Triple(252f, 274f, 74f), Triple(40f, 274f, 60f), Triple(330f, 226f, 40f))) mancha(Offset(x, y), w, w * 0.16f, aceite, 0.5f * (1f - 0.75f * v.nieve))
        // Terrones y virutas de metal, solo de cerca.
        repeat(26) { val q = Offset(az.entero(372) + 4f, 214f + az.entero(66)); val k = (q.y - 128f) / 130f; drawLine((if (it % 3 == 0) claro else aceite).copy(alpha = 0.7f), q, q + Offset((2f + az.entero(4)) * k, (az.entero(10) - 5) / 8f), 1.3f * k, StrokeCap.Round) }
    }

    /** Las losas del borde de la dársena: una franja clara de cantería, con sus juntas y sus norays. */
    private fun DrawScope.losas(v: VistaFrente) {
        val f = 2.3f; val z0 = CERCA - 1.9f; val a = ESQUINA; val b = eje(FIN, BORDE, 0f); val c = eje(FIN, BORDE - f, 0f); val aa = alBorde(z0, BORDE - f)
        val losa = v.piso(v.nevado(lerp(C.HORMIGON, C.POLVO, 0.22f)), CERCA); val forma = poligono(listOf(p(a), p(b), p(c), p(aa), Offset(ANCHO + 4f, p(aa).y), Offset(ANCHO + 4f, p(a).y)))
        drawPath(forma, Brush.verticalGradient(listOf(v.piso(v.nevado(C.HORMIGON), 34f), losa, lerp(losa, v.l.tono(C.OXIDO_HONDO), 0.2f)), p(b).y, p(aa).y))
        val junta = lerp(losa, v.l.tono(C.TINTA), 0.5f).copy(alpha = 0.6f)
        clipPath(forma) {
            var t = -4f; while (t < FIN) { drawLine(junta, p(eje(t, BORDE - f, 0f)), p(eje(t, BORDE, 0f)), 0.8f); t += 2.6f }
            var x = -5.6f; while (x < 10f) { drawLine(junta, p(x + 0.3f, 0f, z0), p(x, 0f, CERCA), 0.9f); x += 2.1f }
            val m = alBorde((CERCA + z0) / 2f, BORDE - f / 2f); drawPath(Path().apply { val q = p(eje(FIN, BORDE - f / 2f, 0f)); moveTo(q.x, q.y); val r = p(m); lineTo(r.x, r.y); lineTo(ANCHO + 4f, r.y) }, junta, style = Stroke(0.8f))
        }
        // El canto de hierro del borde.
        drawPath(Path().apply { val q = p(b); moveTo(q.x, q.y); lineTo(p(a).x, p(a).y); lineTo(ANCHO + 4f, p(a).y) }, v.piso(v.nevado(lerp(C.HORMIGON, C.HUESO, 0.45f)), CERCA), style = Stroke(1.8f))
    }

    /** El charco de agua y aceite: un trozo de cielo en el suelo, con el casco colgado boca abajo. */
    fun DrawScope.charco(v: VistaFrente) {
        val f = Path().apply { moveTo(150f, 224f); cubicTo(158f, 219f, 178f, 220.6f, 194f, 219.4f); cubicTo(212f, 218f, 224f, 220.6f, 232f, 222f); cubicTo(242f, 223.6f, 236f, 228f, 226f, 228f); cubicTo(214f, 228f, 210f, 233.6f, 192f, 233.4f); cubicTo(178f, 233f, 178f, 230.4f, 168f, 230.6f); cubicTo(152f, 231f, 144f, 228f, 150f, 224f); close() }
        val borde = lerp(v.l.tono(C.OXIDO_HONDO), v.l.tono(C.TINTA), 0.6f)
        drawPath(f, borde.copy(alpha = 0.4f), style = Stroke(4.4f))
        if (v.nieve > 0.45f) { drawPath(f, lerp(v.l.medio, v.l.tono(C.VIDRIO), 0.12f)); return }
        drawPath(f, Brush.verticalGradient(listOf(lerp(v.l.bajo, borde, 0.25f), lerp(v.l.medio, borde, 0.35f), lerp(v.l.alto, borde, 0.4f)), 218f, 234f))
        clipPath(f) {
            if (v.casco.chapa > 0.3f) reflejoRoto(150f, 188f, 219f, 11f, v.cara(C.HUESO_VIEJO, CamaraFrente.DERECHA, eje(8f, 3f, 4f)), 0.75f, Azar(Semilla.de("frente", "charco")), 0.6f)
            mancha(Offset(214f, 224f), 14f, 2.6f, C.VIDRIO, 0.22f * v.dia); mancha(Offset(202f, 229f), 12f, 2f, C.OXIDO, 0.3f * v.dia)
            if (v.noche > 0.3f && !v.apagado) mancha(Offset(210f, 224f), 22f, 5f, VistaFrente.REFLECTOR.color, 0.55f * v.noche)
        }
    }

    /** El suelo mojado: la chapa de agua que refleja el cielo a trechos, y lo claro y lo encendido, boca abajo y roto. */
    fun DrawScope.mojado(v: VistaFrente) {
        val w = v.mojado; if (w < 0.2f) return
        val az = Azar(Semilla.de("frente", "mojado")); val cielo = lerp(v.l.bajo, v.l.medio, 0.4f)
        for ((x, y, a) in listOf(Triple(92f, 172f, 60f), Triple(206f, 166f, 44f), Triple(130f, 186f, 70f), Triple(60f, 204f, 64f), Triple(286f, 201f, 80f), Triple(176f, 208f, 60f), Triple(128f, 252f, 54f), Triple(196f, 262f, 70f), Triple(90f, 268f, 40f))) mancha(Offset(x, y), a, a * 0.075f, cielo, 0.6f * w)
        val hueso = v.cara(C.HUESO_VIEJO, CamaraFrente.DERECHA, eje(8f, 3f, 4f))
        if (v.casco.chapa > 0.3f) for ((x, y, a) in listOf(Triple(44f, 170f, 40f), Triple(110f, 164f, 36f), Triple(170f, 156f, 30f))) reflejoMojado(Offset(x, y), 26f, a, hueso, 0.34f * w, az)
        reflejoMojado(Offset(118f, 246f), 16f, 9f, v.cara(C.OXIDO, FormasFrente.FRENTE, V3(-1.4f, 0.6f, 7.4f)), 0.4f * w, az); reflejoMojado(Offset(250f, 272f), 12f, 12f, v.cara(C.TIERRA, FormasFrente.FRENTE, V3(1f, 0.4f, 6f)), 0.4f * w, az)
        if (v.noche > 0.3f) reflejoMojado(Offset(226f, 256f), 26f, 40f, C.AMBAR, 0.34f * w * v.noche, az)
    }

    /** Los bancos de niebla que se quedan en la dársena y entre los picaderos, por delante del casco. */
    fun DrawScope.niebla(v: VistaFrente) {
        if (v.clima != Clima.NIEBLA) return
        val az = v.m.azar("niebla"); val c = lerp(v.l.bruma, Color.White, 0.2f)
        for ((x, y, w) in listOf(Triple(60f, 152f, 120f), Triple(190f, 160f, 110f), Triple(300f, 170f, 120f), Triple(120f, 186f, 130f))) mancha(Offset(x + az.entre(-24f, 24f), y + az.entre(-5f, 5f)), w, 13f, c, 0.5f)
    }

    // ---------------------------------------------------------------- La vía

    private val VIA_A = V3(1.75f, 0f, 5.1f)
    private val VIA_B = V3(-7.3f, 0f, 17.4f)
    private val VIA_LADO = CamaraFrente.unidad(V3(VIA_B.z - VIA_A.z, 0f, VIA_A.x - VIA_B.x))

    /** Un punto de la vía: a [s] (de 0, aquí, a 1, al pie de la proa), [d] metros a su derecha y a [h] del suelo. */
    private fun via(s: Float, d: Float, h: Float = 0f): V3 = VIA_A + (VIA_B - VIA_A) * s + VIA_LADO * d + V3(0f, h, 0f)

    /** La vía de las vagonetas: traviesas y dos raíles gastados, brillantes por arriba, que entran en diagonal desde los pies. */
    fun DrawScope.via(v: VistaFrente) {
        val madera = v.piso(v.nevado(lerp(C.OXIDO_HONDO, C.TINTA, 0.35f), v.nieve * 0.5f), 8f)
        var s = 0.01f; while (s < 0.97f) { drawPath(poligono(p(via(s, -0.62f)), p(via(s, 0.62f)), p(via(s + 0.0125f, 0.62f)), p(via(s + 0.0125f, -0.62f))), madera.copy(alpha = 0.85f)); s += 0.052f }
        val hierro = v.piso(lerp(C.HIERRO, C.OXIDO_HONDO, 0.35f), 8f); val brillo = lerp(v.piso(C.CHAPA, 8f), v.l.medio, 0.45f)
        for (d in listOf(-0.4f, 0.4f)) {
            drawPath(poligono(p(via(0f, d - 0.05f)), p(via(0f, d + 0.05f)), p(via(1f, d + 0.05f)), p(via(1f, d - 0.05f))), hierro)
            drawPath(poligono(p(via(0f, d - 0.05f, 0.07f)), p(via(0f, d + 0.02f, 0.07f)), p(via(1f, d + 0.02f, 0.07f)), p(via(1f, d - 0.05f, 0.07f))), brillo)
        }
    }

    // ---------------------------------------------------------------- La dársena

    fun DrawScope.darsena(v: VistaFrente) {
        val h = hueco(); val contorno = poligono(h)
        clipPath(contorno) {
            agua(v.l, Rect(80f, 140f, ANCHO + 4f, h[0].y + 1f), Azar(Semilla.de("frente", "darsena")), propio = C.AGUA, viento = v.m.viento * 0.5f, hondo = C.AGUA_HONDA, orilla = C.AGUA_ORILLA)
            // El reflejo del barrio, roto: el hierro del mercado, el ladrillo claro de la esquina, el taller y las luces de la noche.
            val az = Azar(Semilla.de("frente", "reflejos")); val y = 147f
            reflejoRoto(224f, 276f, y, 26f, v.l.tono(C.HIERRO), 0.45f, az); reflejoRoto(278f, 300f, y, 36f, v.l.tono(if (v.relojeria == EscenaFrente.Relojeria.ABIERTA) C.LADRILLO_CLARO else lerp(C.LADRILLO_HONDO, C.TINTA, 0.5f), 0.05f), 0.65f, az, 1.5f)
            mancha(Offset(338f, 152f), 46f, 13f, v.l.tono(C.LADRILLO_HONDO, 0.05f), 0.45f); reflejoRoto(303f, 384f, y, 30f, v.l.tono(C.LADRILLO_HONDO, 0.05f), 0.55f, az); reflejoRoto(305f, 328f, y + 16f, 20f, v.l.tono(C.HUESO_VIEJO, 0.05f), 0.45f, az, 1.4f)
            if (v.noche > 0.2f && !v.apagado) {
                if (v.relojeria == EscenaFrente.Relojeria.ABIERTA) reflejoRoto(284f, 294f, y + 6f, 38f, C.VENTANA, 0.8f * v.noche, az)
                if (v.ventanas > 0.3f) { reflejoRoto(326f, 350f, y, 26f, C.AMBAR, 0.6f * v.noche, az); for (x in listOf(231f, 249f, 267f)) reflejoRoto(x - 3f, x + 3f, y, 24f, C.AMBAR, 0.5f * v.noche, az) }
            }
            if (v.ventanaDeTadeo) reflejoRoto(312f, 321f, y + 8f, 38f, C.VENTANA, 0.95f * v.noche, az, 0.8f)
            // El muro del patio, que baja al agua por este lado.
            val a = ESQUINA; val b = eje(FIN, BORDE, 0f); val bajo = CamaraFrente.AGUA
            val crudo = lerp(C.HORMIGON, C.HIERRO, 0.35f); val pared = lerp(v.cara(crudo, CamaraFrente.DERECHA, a), v.l.tono(crudo), 0.72f * v.noche)
            drawPath(poligono(p(a), p(b), p(b.x, bajo, b.z), p(a.x, bajo, a.z)), Brush.horizontalGradient(listOf(pared, lerp(pared, v.l.bajo, 0.12f)), p(a).x, p(b).x))
            drawPath(poligono(p(a.x, bajo + 0.35f, a.z), p(b.x, bajo + 0.35f, b.z), p(b.x, bajo, b.z), p(a.x, bajo, a.z)), lerp(pared, C.TINTA, 0.45f))
        }
        losas(v)
        remolcador(v)
    }

    /** El remolcador que trajo el casco, amarrado en la dársena. */
    private fun DrawScope.remolcador(v: VistaFrente) {
        val o = Offset(258f, 178f); val en = V3(8f, 0f, 27f)
        fun q(x: Float, y: Float) = o + Offset(x, -y)
        val negro = v.cara(C.HIERRO, V3(0.2f, 0.2f, -1f), en); val oxido = v.cara(C.OXIDO, V3(0.2f, 0f, -1f), en); val hueso = v.cara(C.HUESO_VIEJO, V3(0.3f, 0.2f, -1f), en)
        val az = Azar(Semilla.de("frente", "remolcador")); reflejoRoto(o.x - 25f, o.x + 25f, o.y, 9f, v.l.tono(C.TINTA), 0.6f, az)
        drawPath(poligono(listOf(q(-28f, 9.5f), q(-23f, 0f), q(24f, 0f), q(27f, 7f), q(6f, 6.4f), q(-12f, 7f))), negro)
        drawPath(poligono(q(-24.2f, 2.4f), q(-23f, 0f), q(24f, 0f), q(24.9f, 2.2f)), oxido)
        drawPath(poligono(q(-10f, 6.8f), q(-9f, 16f), q(4f, 16f), q(6f, 6.4f)), hueso)
        val luz = v.noche > 0.3f && !v.apagado
        drawPath(poligono(q(-8.4f, 11f), q(-8f, 14.4f), q(2.6f, 14.4f), q(3.2f, 11f)), if (luz) lerp(C.VENTANA, C.AMBAR, 0.4f) else v.l.tono(Color(0xFF2F3A3A)))
        drawPath(poligono(q(8f, 6.6f), q(8.6f, 15f), q(13f, 15f), q(13.4f, 6.8f)), oxido); drawRect(negro, q(8.4f, 16.6f), Size(4.8f, 2.6f))
        if (v.nieve > 0.2f) { drawLine(v.l.tono(v.blanca), q(-9f, 16.4f), q(4f, 16.4f), 1.6f * v.nieve); drawLine(v.l.tono(v.blanca), q(-26f, 9.2f), q(-13f, 7.4f), 1.2f * v.nieve) }
        if (luz) { mancha(q(-3f, 12f), 14f, 9f, C.AMBAR, 0.4f * v.noche); reflejoRoto(o.x - 8f, o.x + 3f, o.y + 1f, 13f, C.AMBAR, 0.55f * v.noche, az) }
    }

    // ---------------------------------------------------------------- Las sombras

    /** Una viga de celosía que va de [a] a [b], tumbada por el sol en el suelo: dos largueros y las diagonales. [m] es su media anchura. */
    private fun escalera(v: VistaFrente, a: V3, b: V3, m: V3, tramos: Int): Path = Path().apply {
        fun q(t: Float, lado: Float, d: Float) = p(v.sol.cae(a + (b - a) * t + m * lado * d, veces = 3f))
        for (lado in listOf(-1f, 1f)) addPath(poligono(q(0f, lado, 1f), q(1f, lado, 1f), q(1f, lado, 0.7f), q(0f, lado, 0.7f)))
        for (i in 0 until tramos) { val t0 = i / tramos.toFloat(); val t1 = (i + 1) / tramos.toFloat(); val s = if (i % 2 == 0) 1f else -1f; val g = 0.22f / tramos
            addPath(poligono(q(t0, s, 0.8f), q(t0 + g * 2f, s, 0.8f), q(t1 + g * 2f, -s, 0.8f), q(t1, -s, 0.8f))) }
    }

    /** Las sombras arrojadas en el patio: la del casco, la celosía de la grúa que enmarca, las de lo de cerca y la del cobertizo, en una sola capa. */
    fun DrawScope.sombras(v: VistaFrente) {
        val s = v.sol
        fun tumba(puntos: List<V3>, c: Color) = sombra(poligono(envolvente(puntos.map { p(V3(it.x, 0f, it.z)) } + puntos.map { p(s.cae(it)) })), c)
        // Recortada al patio: una capa del cuadro entero pesa el doble.
        clipRect(0f, 146f, ANCHO, ALTO) {
            capaSombra(v.r, if (v.r.fuerza > 0.06f) maxOf(0.95f, (0.5f + 0.2f * v.rasante) / v.r.fuerza) else 0.95f) { c ->
                if (v.casco.chapa > 0.3f) tumba(listOf(eje(0f, -1.9f, 5f), eje(0f, 1.9f, 5f), eje(2.6f, 3f, 6.1f), eje(2.6f, -3f, 6.1f), eje(CascoFrente.LARGO, 3.3f, 6.6f), eje(CascoFrente.LARGO, -3.3f, 6.6f)), c)
                for (q in CercaFrente.BULTOS) tumba(q, c)
                // El mástil y el brazo de la grúa: larga y tendida a las siete, corta y hacia la grada a mediodía.
                val g = CercaFrente.GRUA; val hombro = V3(g.x, 5.6f, g.z); val punta = V3(CamaraFrente.xEn(246f, g.z), 6.9f, g.z)
                clipPath(poligono(hueco()), ClipOp.Difference) { sombra(escalera(v, g, V3(g.x, 7.4f, g.z), V3(0.2f, 0f, 0.95f), 7), c); sombra(escalera(v, hombro, punta, V3(0f, 0.3f, 0.5f), 6), c) }
                // El cobertizo alto que queda a la espalda deja los pies en la sombra; con el sol de frente o de lado, se retira.
                val tapa = if (s.luna) 1f else (-s.dir.z / 0.24f).coerceIn(0f, 1f); val y = 62f * (1f - tapa) - 41f * v.tarde
                if (tapa > 0.05f) sombra(poligono(listOf(Offset(-6f, 240f + y), Offset(120f, 243f + y), Offset(120f, 249f + y), Offset(388f, 256f + y), Offset(388f, 298f), Offset(-6f, 298f))), c)
            }
        }
    }
}
