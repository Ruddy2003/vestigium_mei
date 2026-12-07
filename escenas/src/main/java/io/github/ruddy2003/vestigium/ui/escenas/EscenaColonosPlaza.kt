package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.EscenaColonos.Senal
import io.github.ruddy2003.vestigium.ui.escenas.HorasColonos.Fogata
import io.github.ruddy2003.vestigium.ui.escenas.PiezasColonos.lerpO
import io.github.ruddy2003.vestigium.ui.escenas.SitioColonos.BARRIL
import io.github.ruddy2003.vestigium.ui.escenas.SitioColonos.FOGATA
import io.github.ruddy2003.vestigium.ui.escenas.SitioColonos.POSTE
import io.github.ruddy2003.vestigium.ui.escenas.SitioColonos.POSTE_ALTO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.humo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.resplandor
import kotlin.math.cos
import kotlin.math.sin

/**
 * La plaza de tierra de El Remanso, que baja delante de las casas: **la fogata** (su corro de piedras, la ceniza, la leña
 * de sauce; humea de día, arde a la hora de la gente y se queda en brasas), el barril donde se pone la radio, el banco de
 * tablón y, a la izquierda del centro, **el poste con la campana hecha de una bombona de gas** (un golpe, a comer; muchos,
 * a las armas), que sube por encima del horizonte, con el alambre de la bombilla de la plaza. Y lo que dejan los días: las
 * sillas en corro de las canciones, las canastas de elotes, el montón con el sillón de la noche larga, la olla del jabón,
 * las mantas de colores de las fiestas. Los animales, en [AnimalesColonos].
 */
internal object PlazaColonos {
    private val C = ColorColonos

    private fun s(e: Float, n: Float, alto: Float = 0f) = SitioColonos.s(e, n, alto)
    private fun k(e: Float, n: Float) = SitioColonos.k(e, n)

    /** Lo de la plaza, de lo lejano a lo cercano: el barril y la fogata, los días, el poste y los animales. */
    fun DrawScope.plaza(v: VistaColonos) {
        banco(v)
        barril(v)
        asientos(v)
        if (Senal.MONTON_CON_SILLON in v.senales) monton(v)
        fogata(v)
        if (Senal.SILLAS_EN_CORRO in v.senales) sillas(v)
        if (Senal.CANASTAS_DE_ELOTES in v.senales) canastas(v)
        if (Senal.COSTALES_DE_MAIZ in v.senales) costales(v)
        with(AnimalesColonos) { animales(v) }
        poste(v)
        if (Senal.MANTAS_DE_COLORES in v.senales) mantas(v)
    }

    // ---------------------------------------------------------------- La fogata

    /** El corro de piedras, la ceniza y la leña; de noche, su luz en la tierra (las llamas y las brasas van en la parte viva). */
    private fun DrawScope.fogata(v: VistaColonos) {
        val f = HorasColonos.fogata(v.m); val c = SitioColonos.FOGATA_EN; val kk = k(FOGATA.x, FOGATA.z)
        val pinta = v.pintaLejos(V3(0f, 1f, 0f), c, 0.07f)
        // La ceniza y el hueco negro del fuego.
        drawOval(pinta(lerp(C.PIEDRA, C.NEGRA, 0.45f)), c + Offset(-0.75f * kk, -0.22f * kk), Size(1.5f * kk, 0.45f * kk))
        drawOval(pinta(C.QUEMADO), c + Offset(-0.45f * kk, -0.13f * kk), Size(0.9f * kk, 0.27f * kk))
        // La leña: troncos de sauce cruzados (más, la noche grande).
        val az = v.m.azar("fogata")
        val troncos = when (f) { Fogata.GRANDE -> 7; Fogata.LLAMAS -> 4; Fogata.APAGADA, Fogata.HUMEA, Fogata.BRASAS -> 3 }
        repeat(troncos) { i ->
            val a = i * 1.1f + az.entre(-0.3f, 0.3f); val l = az.entre(0.45f, 0.7f) * kk
            val q = c + Offset(0f, -0.06f * kk)
            drawLine(pinta(if (f == Fogata.APAGADA || f == Fogata.HUMEA) C.QUEMADO else lerp(C.TABLA, C.NEGRA, 0.35f)), q + Offset(-cos(a) * l * 0.5f, -sin(a) * l * 0.12f), q + Offset(cos(a) * l * 0.5f, sin(a) * l * 0.12f - (if (f == Fogata.GRANDE) 0.25f * kk * (i % 3) else 0f)), 0.12f * kk, StrokeCap.Round)
        }
        // Las piedras del corro, de la de atrás a la de delante.
        for (i in 0 until 11) {
            val a = (i / 11f) * 6.2832f + 0.3f; val e = FOGATA.x + cos(a) * 0.82f; val n = FOGATA.z + sin(a) * 0.82f
            val q = s(e, n); val r = (0.13f + 0.04f * (i % 3)) * kk
            drawOval(Color.Black.copy(alpha = 0.3f), q + Offset(-r, -r * 0.2f), Size(r * 2.1f, r * 0.7f))
            drawOval(v.pintaLejos(V3(cos(a), 0.6f, sin(a)), q, 0.07f)(C.PIEDRA), q + Offset(-r, -r * 0.75f), Size(r * 2f, r))
        }
        // La luz del fuego en la tierra de la plaza (de día casi no se nota).
        val fuerza = when (f) { Fogata.GRANDE -> 1f; Fogata.LLAMAS -> 0.75f; Fogata.BRASAS -> 0.55f; Fogata.HUMEA -> 0.08f; Fogata.APAGADA -> 0f }
        if (fuerza > 0f) {
            resplandor(c, 4.5f * kk * (0.6f + 0.4f * fuerza), fuerza * (0.2f + 0.8f * v.noche), C.LUMBRE)
            if (v.noche > 0.3f) resplandor(c + Offset(0f, -0.8f * kk), 1.8f * kk, fuerza * v.noche, Color(0xFFFFD08A))
        }
        if (Senal.OLLA_DE_JABON in v.senales) olla(v, c, kk)
    }

    /** La olla grande del jabón, sobre tres piedras, en medio del fuego. */
    private fun DrawScope.olla(v: VistaColonos, c: Offset, kk: Float) {
        val pinta = v.pintaLejos(V3(-0.4f, 0.3f, -0.85f), c, 0.07f)
        val a = c + Offset(-0.42f * kk, -0.62f * kk); val w = 0.84f * kk; val h = 0.5f * kk
        drawRect(Brush.horizontalGradient(listOf(pinta(C.NEGRA), pinta(lerp(C.NEGRA, C.LAMINA, 0.4f)), pinta(C.NEGRA)), a.x, a.x + w), a, Size(w, h))
        drawOval(pinta(lerp(C.GACETA, C.ESPIGA, 0.3f)), Offset(a.x, a.y - 0.12f * kk), Size(w, 0.24f * kk))
        drawOval(pinta(C.NEGRA), Offset(a.x, a.y - 0.12f * kk), Size(w, 0.24f * kk), style = Stroke(0.6f))
    }

    // ---------------------------------------------------------------- El barril, el banco, la radio

    /** El barril de la radio: un bidón oxidado con su tablón encima; con la radio, los días que suena en la plaza. */
    private fun DrawScope.barril(v: VistaColonos) {
        val pie = s(BARRIL.x, BARRIL.z); val kk = k(BARRIL.x, BARRIL.z)
        val w = 0.58f * kk; val h = 0.88f * kk; val a = Offset(pie.x - w / 2f, pie.y - h)
        val claro = v.sol.dir.x > 0f
        val pinta = v.pintaLejos(V3(-0.5f, 0f, -0.85f), pie, 0.07f)
        val tonos = listOf(pinta(lerp(C.OXIDO, C.NEGRA, 0.45f)), pinta(C.OXIDO), pinta(lerp(C.OXIDO, C.ESPIGA, 0.25f)))
        drawOval(Color.Black.copy(alpha = 0.3f), Offset(a.x - 1f, pie.y - 0.1f * kk), Size(w + 2f, 0.22f * kk))
        drawRect(Brush.horizontalGradient(if (claro) tonos else tonos.reversed(), a.x, a.x + w), a, Size(w, h))
        for (y in listOf(0.3f, 0.65f)) drawLine(pinta(lerp(C.OXIDO, C.NEGRA, 0.5f)), Offset(a.x, a.y + h * y), Offset(a.x + w, a.y + h * y), 0.5f)
        drawOval(pinta(lerp(C.OXIDO, C.PIEDRA, 0.4f)), Offset(a.x, a.y - 0.1f * kk), Size(w, 0.2f * kk))
        val radio = (Senal.RADIO_EN_LA_PLAZA in v.senales || Senal.SILLAS_EN_CORRO in v.senales) && ObjetosColonos.elCuadroPinta(v.m, "radio")
        if (radio) {
            // La radio: una caja gris con perillas de colores distintos, cada una de otro aparato.
            val r0 = Offset(a.x + w * 0.05f, a.y - 0.34f * kk); val rw = w * 0.9f; val rh = 0.3f * kk
            drawRect(pinta(lerp(C.LAMINA, C.PIEDRA, 0.4f)), r0, Size(rw, rh))
            drawRect(pinta(lerp(C.LAMINA, C.NEGRA, 0.5f)), r0 + Offset(rw * 0.08f, rh * 0.2f), Size(rw * 0.4f, rh * 0.55f))
            for ((i, col) in listOf(C.LADRILLO, C.ESPIGA, C.AZUL).withIndex()) drawCircle(pinta(col), (0.04f * kk).coerceAtLeast(0.5f), r0 + Offset(rw * (0.6f + 0.13f * i), rh * 0.5f))
            drawLine(pinta(C.LAMINA_OSC), r0 + Offset(rw * 0.85f, 0f), r0 + Offset(rw * 1.1f, -0.5f * kk), 0.4f)
            if (v.noche > 0.3f) resplandor(r0 + Offset(rw * 0.3f, rh * 0.5f), 0.6f * kk, 0.3f * v.noche, C.BOMBILLA)
        } else {
            // El tablón y una lata que sirve de vaso.
            drawLine(pinta(C.TABLA), Offset(a.x - 0.1f * kk, a.y - 0.03f * kk), Offset(a.x + w + 0.15f * kk, a.y + 0.02f * kk), 0.12f * kk)
            drawRect(pinta(lerp(C.LAMINA, Color.White, 0.2f)), Offset(a.x + w * 0.6f, a.y - 0.2f * kk), Size(0.1f * kk, 0.15f * kk))
        }
    }

    /** El banco de la plaza: un tablón sobre dos bloques, con la leña de sauce apilada al lado. */
    private fun DrawScope.banco(v: VistaColonos) {
        val w0 = SitioColonos.mundo(7.6f, 6.6f); val e0 = w0.x; val n0 = w0.y; val pinta = v.pintaLejos(V3(0f, 1f, 0f), s(e0, n0), 0.07f)
        val a = s(e0 - 0.9f, n0 + 0.35f, 0.45f); val b = s(e0 + 0.9f, n0 - 0.35f, 0.45f); val kk = k(e0, n0)
        for (q in listOf(a, b)) drawRect(pinta(lerp(C.PIEDRA, C.TIERRA, 0.3f)), q + Offset(-0.12f * kk, 0f), Size(0.24f * kk, 0.45f * kk))
        drawLine(pinta(C.TABLA), a, b, 0.14f * kk)
        drawLine(pinta(C.TABLA_OSC), a + Offset(0f, 0.08f * kk), b + Offset(0f, 0.08f * kk), 0.05f * kk)
        // La leña.
        val l = SitioColonos.mundo(4.0f, 6.0f).let { s(it.x, it.y) }
        for (i in 0 until 6) { val y = l.y - (i % 3) * 0.12f * kk - (i / 3) * 0.1f * kk; drawLine(pinta(lerp(C.TABLA, C.SAUCE, 0.25f)), Offset(l.x - 0.4f * kk + (i / 3) * 3f, y), Offset(l.x + 0.4f * kk + (i / 3) * 3f, y - 0.05f * kk), 0.11f * kk, StrokeCap.Round) }
    }

    /**
     * Los asientos de todos los días junto al fuego: un tronco de sauce aserrado, de pie, y un cajón de fruta boca abajo
     * con un costal doblado encima (las sillas del corro, solo los días de canciones).
     */
    private fun DrawScope.asientos(v: VistaColonos) {
        if (v.encierro) return
        val lumbre = when (HorasColonos.fogata(v.m)) { Fogata.GRANDE, Fogata.LLAMAS -> 0.6f; Fogata.BRASAS -> 0.3f; Fogata.HUMEA, Fogata.APAGADA -> 0f } * v.noche
        // El tronco: un cilindro corto, con la cara de arriba clara y los anillos.
        val t = SitioColonos.mundo(5.0f, 3.9f); val pie = s(t.x, t.y); val kk = k(t.x, t.y)
        val lado = v.pintaLejos(V3(-0.5f, 0f, -0.85f), pie, 0.05f, lumbre); val tapa = v.pintaLejos(V3(0f, 1f, 0f), pie, 0.05f, lumbre)
        val r = 0.22f * kk; val h = 0.42f * kk
        drawOval(Color.Black.copy(alpha = 0.3f), Offset(pie.x - r * 1.2f, pie.y - r * 0.25f), Size(r * 2.4f, r * 0.55f))
        drawRect(Brush.horizontalGradient(listOf(lado(lerp(C.TABLA_OSC, C.SAUCE, 0.2f)), lado(lerp(C.TABLA, C.SAUCE, 0.3f)), lado(C.TABLA_OSC)), pie.x - r, pie.x + r), Offset(pie.x - r, pie.y - h), Size(r * 2f, h))
        drawOval(lado(C.TABLA_OSC), Offset(pie.x - r, pie.y - r * 0.3f), Size(r * 2f, r * 0.6f))
        drawOval(tapa(lerp(C.PINO, C.CAL, 0.2f)), Offset(pie.x - r, pie.y - h - r * 0.3f), Size(r * 2f, r * 0.6f))
        drawOval(tapa(lerp(C.PINO, C.TABLA, 0.5f)), Offset(pie.x - r * 0.55f, pie.y - h - r * 0.17f), Size(r * 1.1f, r * 0.33f), style = Stroke(0.5f))
        // El cajón boca abajo, con el costal.
        val c = SitioColonos.mundo(7.1f, 4.0f); val pc = s(c.x, c.y); val kc = k(c.x, c.y)
        val frente = v.pintaLejos(V3(-0.5f, 0f, -0.85f), pc, 0.05f, lumbre); val arriba = v.pintaLejos(V3(0f, 1f, 0f), pc, 0.05f, lumbre)
        val w = 0.5f * kc; val hc = 0.34f * kc
        drawOval(Color.Black.copy(alpha = 0.3f), Offset(pc.x - w * 0.65f, pc.y - 0.05f * kc), Size(w * 1.3f, 0.14f * kc))
        drawRect(frente(lerp(C.PINO, C.TABLA, 0.35f)), Offset(pc.x - w / 2f, pc.y - hc), Size(w, hc))
        for (i in 1..2) drawLine(frente(C.TABLA_OSC).copy(alpha = 0.7f), Offset(pc.x - w / 2f, pc.y - hc * i / 3f), Offset(pc.x + w / 2f, pc.y - hc * i / 3f), (0.02f * kc).coerceAtLeast(0.5f))
        drawPath(poligono(Offset(pc.x - w / 2f, pc.y - hc), Offset(pc.x + w / 2f, pc.y - hc), Offset(pc.x + w * 0.42f, pc.y - hc - 0.1f * kc), Offset(pc.x - w * 0.58f, pc.y - hc - 0.1f * kc)), arriba(lerp(C.PINO, C.TABLA, 0.2f)))
        drawPath(poligono(Offset(pc.x - w * 0.4f, pc.y - hc - 0.02f * kc), Offset(pc.x + w * 0.3f, pc.y - hc - 0.03f * kc), Offset(pc.x + w * 0.34f, pc.y - hc * 0.45f), Offset(pc.x - w * 0.36f, pc.y - hc * 0.5f)), frente(lerp(C.GACETA, C.TABLA, 0.45f)).copy(alpha = 0.9f))
    }

    // ---------------------------------------------------------------- El poste de la campana

    /** El poste, con su brazo, la bombona colgada de una cadena, la barra para tocarla y el alambre de la bombilla. */
    fun DrawScope.poste(v: VistaColonos, enterrado: Float = 0f) {
        val pie = s(POSTE.x, POSTE.z, enterrado); val kk = k(POSTE.x, POSTE.z)
        val top = SitioColonos.PUNTA_POSTE
        val pinta = v.pintaLejos(V3(-0.6f, 0f, -0.8f), lerpO(pie, top, 0.3f), 0.06f)
        val g = SitioColonos.suelo(POSTE.x, POSTE.z)
        fun q(alto: Float, de: Float = 0f) = SitioColonos.p(POSTE.x - de * 0.47f, g + alto, POSTE.z + de * 0.2f)
        // El alambre de la bombilla, del poste a la casa azul, y la bombilla.
        val foco = LuzColonos.dondeCuelga(HorasColonos.Bombilla.PLAZA).let { SitioColonos.p(it.x, g + it.y, it.z) }
        val alero = PuebloColonos.AZUL.p(-2.2f, PuebloColonos.AZUL.techo(-1.6f), -1.6f)
        if (enterrado < 0.5f) {
            drawPath(PiezasColonos.alambre(q(4.2f), alero, 3f), pinta(C.NEGRA).copy(alpha = 0.6f), style = Stroke(0.35f))
            drawLine(pinta(C.NEGRA), foco + Offset(0f, -0.5f * kk), foco, 0.35f)
            drawCircle(pinta(lerp(C.CAL, C.ESPIGA, 0.3f)), (0.08f * kk).coerceAtLeast(0.7f), foco)
        }
        // El poste: un tronco rescatado, algo torcido, con su lado de luz y su pie de piedras.
        val w = 0.2f * kk
        drawLine(pinta(C.TABLA_OSC), pie, top, w, StrokeCap.Butt)
        drawLine(pinta(lerp(C.TABLA, C.PINO, 0.3f)), pie + Offset(if (v.sol.dir.x > 0f) w * 0.25f else -w * 0.25f, 0f), top + Offset(if (v.sol.dir.x > 0f) w * 0.2f else -w * 0.2f, 0f), w * 0.4f)
        if (enterrado < 0.1f) for (i in 0 until 5) { val a = i * 1.25f; val r = 0.12f * kk; val c = s(POSTE.x + cos(a) * 0.3f, POSTE.z + sin(a) * 0.3f); drawOval(pinta(C.PIEDRA), c + Offset(-r, -r * 0.7f), Size(r * 2f, r)) }
        // El brazo y la bombona colgada.
        val brazo = q(POSTE_ALTO - 0.35f, 1.1f)
        drawLine(pinta(C.TABLA_OSC), q(POSTE_ALTO - 0.35f), brazo, 0.12f * kk)
        drawLine(pinta(C.TABLA_OSC), q(POSTE_ALTO - 1.0f), lerpO(q(POSTE_ALTO - 0.35f), brazo, 0.6f), 0.08f * kk)
        val boca = brazo + Offset(0f, 0.3f * kk)
        drawLine(pinta(C.NEGRA), brazo, boca, 0.35f)
        bombona(v, boca, kk, pinta)
        // La barra de hierro para tocarla, colgada de un clavo.
        drawLine(pinta(lerp(C.OXIDO, C.NEGRA, 0.4f)), q(2.6f) + Offset(-w * 0.6f, 0f), q(1.7f) + Offset(-w * 0.9f, 0f), 0.06f * kk)
    }

    /** La campana: una bombona de gas cortada por abajo, roja desteñida, con su abolladura y el óxido de los bordes. */
    private fun DrawScope.bombona(v: VistaColonos, boca: Offset, kk: Float, pinta: (Color) -> Color) {
        val w = 0.3f * kk; val h = 0.55f * kk; val a = Offset(boca.x - w / 2f, boca.y + 0.1f * kk)
        val claro = v.sol.dir.x > 0f
        val rojo = lerp(C.LADRILLO, C.GACETA, 0.18f)
        val tonos = listOf(pinta(lerp(rojo, C.NEGRA, 0.35f)), pinta(rojo), pinta(lerp(rojo, Color.White, 0.25f)))
        drawRoundRect(Brush.horizontalGradient(if (claro) tonos else tonos.reversed(), a.x, a.x + w), a, Size(w, h), androidx.compose.ui.geometry.CornerRadius(w * 0.45f, w * 0.45f))
        drawLine(pinta(lerp(C.LAMINA, C.NEGRA, 0.3f)), Offset(boca.x, boca.y), Offset(boca.x, a.y + 0.05f * kk), 0.12f * kk)
        drawLine(pinta(C.OXIDO), Offset(a.x, a.y + h * 0.92f), Offset(a.x + w, a.y + h * 0.92f), 0.06f * kk)
        drawOval(pinta(lerp(rojo, C.NEGRA, 0.5f)), Offset(a.x + w * 0.2f, a.y + h * 0.4f), Size(w * 0.3f, h * 0.18f))
    }

    // ---------------------------------------------------------------- Lo de los días

    /** Las sillas de las canciones, en corro alrededor del fuego: cada una distinta (de palo, un cajón, una cubeta boca abajo). */
    private fun DrawScope.sillas(v: VistaColonos) {
        val lista = (0 until 9).map { i -> val a = i / 9f * 6.2832f + 0.2f; Triple(FOGATA.x + cos(a) * 2.1f, FOGATA.z + 0.3f + sin(a) * 1.7f, i) }
            .filter { (e, n, _) -> SitioColonos.alaCerca(e, n) < -0.4f }
            .sortedByDescending { SitioColonos.hondo(it.first, it.second) }
        for ((e, n, i) in lista) {
            val pie = s(e, n); val kk = k(e, n); val pinta = v.pintaLejos(V3(-0.5f, 0.4f, -0.8f), pie, 0.07f)
            val lumbre = (0.5f * v.noche).coerceIn(0f, 1f)
            val col = pinta(listOf(C.PINO, C.TABLA, C.AZUL, C.LADRILLO, C.LAMINA)[i % 5])
            val tinte = lerp(col, C.LUMBRE, 0.25f * lumbre)
            when (i % 3) {
                0 -> { // de palo, con respaldo
                    drawRect(tinte, pie + Offset(-0.22f * kk, -0.45f * kk), Size(0.44f * kk, 0.07f * kk))
                    for (x in listOf(-0.2f, 0.18f)) drawLine(tinte, pie + Offset(x * kk, -0.45f * kk), pie + Offset(x * kk, 0f), 0.05f * kk)
                    drawLine(tinte, pie + Offset(-0.2f * kk, -0.45f * kk), pie + Offset(-0.24f * kk, -0.9f * kk), 0.06f * kk)
                    drawLine(tinte, pie + Offset(-0.24f * kk, -0.8f * kk), pie + Offset(0.12f * kk, -0.85f * kk), 0.08f * kk)
                }
                1 -> drawRect(tinte, pie + Offset(-0.2f * kk, -0.4f * kk), Size(0.4f * kk, 0.4f * kk))          // un cajón
                else -> drawPath(poligono(pie + Offset(-0.16f * kk, -0.38f * kk), pie + Offset(0.16f * kk, -0.38f * kk), pie + Offset(0.2f * kk, 0f), pie + Offset(-0.2f * kk, 0f)), tinte)   // una cubeta boca abajo
            }
        }
    }

    /** Las canastas de elotes junto al fuego. */
    private fun DrawScope.canastas(v: VistaColonos) {
        for ((pe, pn) in listOf(5.0f to 3.6f, 7.0f to 3.6f, 6.2f to 3.1f)) {
            val sitio = SitioColonos.mundo(pe, pn); val e = sitio.x; val n = sitio.y
            val pie = s(e, n); val kk = k(e, n); val pinta = v.pintaLejos(V3(-0.4f, 0.5f, -0.8f), pie, 0.07f)
            val w = 0.6f * kk; val h = 0.35f * kk
            drawPath(poligono(pie + Offset(-w / 2f, -h), pie + Offset(w / 2f, -h), pie + Offset(w * 0.4f, 0f), pie + Offset(-w * 0.4f, 0f)), pinta(lerp(C.ESPIGA, C.TABLA, 0.4f)))
            for (i in 0 until 3) drawLine(pinta(lerp(C.ESPIGA, C.TABLA, 0.7f)), pie + Offset(-w * 0.45f, -h * (0.25f + 0.25f * i)), pie + Offset(w * 0.45f, -h * (0.25f + 0.25f * i)), 0.3f)
            for (i in 0 until 4) { val x = -w * 0.35f + w * 0.23f * i; drawOval(pinta(if (i % 2 == 0) C.MAIZ else lerp(C.MAIZ, C.ESPIGA, 0.5f)), pie + Offset(x, -h - 0.12f * kk), Size(0.2f * kk, 0.14f * kk)) }
        }
    }

    /** Los costales de la cosecha, de pie en fila a la puerta de la troje abierta (los días de la cosecha). */
    private fun DrawScope.costales(v: VistaColonos) {
        val az = v.m.azar("costales")
        for (i in 0 until 5) {
            val sitio = SitioColonos.mundo(2.6f + 0.42f * i + az.entre(-0.08f, 0.08f), 6.1f - 0.14f * (i % 2))
            val pie = s(sitio.x, sitio.y); val kk = k(sitio.x, sitio.y) * az.entre(0.75f, 0.9f)
            val izq = v.pintaLejos(V3(-0.7f, 0.3f, -0.6f), pie, 0.07f); val der = v.pintaLejos(V3(0.7f, 0.3f, -0.6f), pie, 0.07f)
            saco(pie, kk, lerp(C.GACETA, C.TABLA, az.entre(0.3f, 0.55f)), izq, der)
        }
    }

    /** Un costal de pie: ancho abajo, los hombros redondos y la boca atada; cada mitad con su luz. */
    private fun DrawScope.saco(c: Offset, kk: Float, tela: Color, izq: (Color) -> Color, der: (Color) -> Color) {
        val w = 0.24f * kk; val h = 0.52f * kk
        drawOval(Color.Black.copy(alpha = 0.25f), Offset(c.x - w * 1.25f, c.y - 0.04f * kk), Size(w * 2.5f, 0.09f * kk))
        fun mitad(lado: Float) = Path().apply {
            moveTo(c.x, c.y); lineTo(c.x + lado * w, c.y)
            cubicTo(c.x + lado * w * 1.15f, c.y - h * 0.5f, c.x + lado * w * 0.85f, c.y - h * 0.9f, c.x + lado * w * 0.3f, c.y - h)
            lineTo(c.x, c.y - h * 1.02f); close()
        }
        drawPath(mitad(-1f), izq(tela)); drawPath(mitad(1f), der(tela))
        // La boca atada, el pliegue de la tela y el polvo del maíz abajo.
        drawLine(izq(lerp(tela, C.NEGRA, 0.45f)), Offset(c.x - w * 0.32f, c.y - h * 0.96f), Offset(c.x + w * 0.32f, c.y - h * 0.97f), (0.04f * kk).coerceAtLeast(0.5f))
        drawLine(izq(lerp(tela, C.NEGRA, 0.3f)).copy(alpha = 0.6f), Offset(c.x - w * 0.15f, c.y - h * 0.9f), Offset(c.x - w * 0.4f, c.y - h * 0.35f), 0.5f)
        drawLine(der(lerp(tela, C.ESPIGA, 0.5f)).copy(alpha = 0.5f), Offset(c.x - w * 0.9f, c.y - 0.03f * kk), Offset(c.x + w * 0.9f, c.y - 0.03f * kk), (0.05f * kk).coerceAtLeast(0.5f))
    }

    /** El montón de la noche larga: tablas viejas, ramas y, encima, un sillón destripado. */
    private fun DrawScope.monton(v: VistaColonos) {
        val w = SitioColonos.mundo(8.4f, 4.4f); val e = w.x; val n = w.y
        val pie = s(e, n); val kk = k(e, n); val pinta = v.pintaLejos(V3(-0.4f, 0.5f, -0.8f), pie, 0.07f)
        val az = v.m.azar("monton")
        repeat(12) { val a = az.entre(-0.6f, 0.6f); val l = az.entre(0.6f, 1.2f) * kk; val y = pie.y - az.entre(0f, 0.6f) * kk; val x = pie.x + az.entre(-0.7f, 0.7f) * kk
            drawLine(pinta(listOf(C.TABLA, C.TABLA_OSC, C.PINO, C.SAUCE)[it % 4]), Offset(x - l / 2f, y - a * l * 0.3f), Offset(x + l / 2f, y + a * l * 0.3f), 0.1f * kk, StrokeCap.Round) }
        val s0 = pie + Offset(-0.45f * kk, -1.35f * kk)
        drawRoundRect(pinta(lerp(C.LADRILLO, C.TABLA, 0.45f)), s0, Size(0.9f * kk, 0.55f * kk), androidx.compose.ui.geometry.CornerRadius(0.1f * kk, 0.1f * kk))
        drawRoundRect(pinta(lerp(C.LADRILLO, C.NEGRA, 0.35f)), s0 + Offset(0f, -0.45f * kk), Size(0.9f * kk, 0.5f * kk), androidx.compose.ui.geometry.CornerRadius(0.15f * kk, 0.15f * kk))
        drawLine(pinta(C.GACETA), s0 + Offset(0.5f * kk, 0.1f * kk), s0 + Offset(0.7f * kk, -0.15f * kk), 0.06f * kk)
    }

    /** Las mantas de colores de las fiestas, colgadas de una cuerda del poste a la casa azul. */
    private fun DrawScope.mantas(v: VistaColonos) {
        val g = SitioColonos.suelo(POSTE.x, POSTE.z)
        val a = SitioColonos.p(POSTE.x, g + 2.9f, POSTE.z); val b = PuebloColonos.AZUL.p(-2.0f, 2.1f, -1.7f)
        val pinta = v.pintaLejos(V3(-0.2f, 0f, -1f), lerpO(a, b, 0.5f), 0.07f)
        drawPath(PiezasColonos.alambre(a, b, 2.5f), pinta(C.NEGRA).copy(alpha = 0.6f), style = Stroke(0.35f))
        val colores = listOf(C.LADRILLO, C.ESPIGA, C.AZUL, C.MAIZ, lerp(C.LADRILLO, C.ESPIGA, 0.5f), C.GACETA)
        val kk = k(POSTE.x + 2f, POSTE.z + 2f)
        for ((i, col) in colores.withIndex()) {
            val u0 = 0.1f + i * 0.14f; val u1 = u0 + 0.11f
            val p0 = lerpO(a, b, u0) + Offset(0f, 2.5f * 4f * u0 * (1f - u0)); val p1 = lerpO(a, b, u1) + Offset(0f, 2.5f * 4f * u1 * (1f - u1))
            val largo = (0.9f + 0.15f * (i % 3)) * kk
            drawPath(poligono(p0, p1, p1 + Offset(0f, largo), p0 + Offset(0f, largo * 0.97f)), pinta(col))
            drawLine(pinta(lerp(col, Color.White, 0.35f)), p0 + Offset(0f, largo * 0.4f), p1 + Offset(0f, largo * 0.4f), 0.5f)
        }
    }

    // ---------------------------------------------------------------- Lo vivo

    /** Las llamas, las brasas y el humo de la fogata; el vapor de la olla. */
    fun DrawScope.vivo(v: VistaColonos, reloj: Float) {
        val f = HorasColonos.fogata(v.m); val c = SitioColonos.FOGATA_EN + Offset(0f, -1f); val kk = k(FOGATA.x, FOGATA.z)
        when (f) {
            Fogata.GRANDE -> { rescoldo(v, c + Offset(0f, 0.6f), kk, reloj, 1f); lumbre(c + Offset(0f, 0.4f), 1.15f * kk, 1.45f * kk, reloj, 1); chispas(v, c, kk, reloj, 9); humo(v.l, c + Offset(0f, -1.6f * kk), 50f, 7f, reloj, 0.3f, 0.25f, 0.1f, 61, 7, 0.5f) }
            Fogata.LLAMAS -> { rescoldo(v, c + Offset(0f, 0.6f), kk, reloj, 0.8f); lumbre(c + Offset(0f, 0.4f), 0.8f * kk, 0.8f * kk, reloj, 2); chispas(v, c, kk, reloj, 5); humo(v.l, c + Offset(0f, -0.8f * kk), 34f, 5f, reloj, 0.3f, 0.2f, 0.1f, 62, 6, 0.4f) }
            Fogata.BRASAS -> { rescoldo(v, c + Offset(0f, 0.6f), kk, reloj, 0.65f); chispas(v, c, kk, reloj, 2) }
            Fogata.HUMEA -> humo(v.l, c, 28f, 4f, reloj, 0.35f, 0.18f, 0.1f, 63, 5, 0.35f)
            Fogata.APAGADA -> Unit
        }
        if (EscenaColonos.hoyEs(v.m, "jabon")) humo(v.l, c + Offset(0f, -0.9f * kk), 24f, 6f, reloj, 0.2f, 0f, 0.1f, 64, 6, 0.5f)
    }

    /**
     * Las llamas de la fogata, pintadas como las del muro que arde: tres capas (la masa roja, las lenguas naranjas y el
     * corazón amarillo), cada una de lenguas desiguales, más altas al centro, que se mecen y se tuercen; juntas por abajo
     * (los valles no bajan hasta la leña) y deshechas en el rescoldo, sin raya de corte.
     */
    private fun DrawScope.lumbre(c: Offset, ancho: Float, alto: Float, reloj: Float, semilla: Int) {
        val capas = listOf(
            Triple(1f, 0.6f, listOf(Color(0xFF9A2414), Color(0xFFD8461C), Color(0xFFF07A2A))),
            Triple(0.78f, 0.9f, listOf(Color(0xFFD23A18), Color(0xFFF2742A), Color(0xFFFFB24A))),
            Triple(0.45f, 0.95f, listOf(Color(0xFFFFB84E), Color(0xFFFFDC8A), Color(0xFFFFF2C8))))
        for ((j, capa) in capas.withIndex()) {
            val (escala, alfa, colores) = capa
            val az = SitioColonos.fijo("lumbre", semilla, j)
            val w = ancho * (0.5f + 0.5f * escala); val n = if (j == 2) 3 else 4; val izq = c.x - w / 2f
            val forma = androidx.compose.ui.graphics.Path().apply {
                moveTo(izq, c.y)
                for (i in 0 until n) {
                    val a = izq + w * i / n; val b = izq + w * (i + 1) / n; val m = (a + b) / 2f
                    val centro = 1f - kotlin.math.abs((m - c.x) / (w / 2f)) * 0.55f
                    val fase = reloj * (4.2f + 0.9f * i) + i * 1.9f + semilla + j * 0.7f
                    val h = alto * escala * centro * az.entre(0.6f, 1.15f) * (0.86f + 0.14f * sin(fase))
                    val q = Offset(m + alto * escala * (0.1f * sin(fase * 0.7f) + 0.06f), c.y - h)
                    val ya = if (i == 0) c.y else c.y - alto * escala * 0.22f
                    val yb = if (i == n - 1) c.y else c.y - alto * escala * 0.22f
                    cubicTo(a, ya - (ya - q.y) * 0.5f, q.x - (b - a) * 0.25f, q.y + h * 0.3f, q.x, q.y)
                    cubicTo(q.x + (b - a) * 0.15f, q.y + h * 0.35f, b, yb - (yb - q.y) * 0.45f, b, yb)
                }
                lineTo(izq + w, c.y); close()
            }
            val arriba = c.y - alto * escala * 1.2f
            drawPath(forma, Brush.verticalGradient(0f to colores[0].copy(alpha = alfa), 0.45f to colores[1].copy(alpha = alfa), 0.8f to colores[2].copy(alpha = alfa),
                1f to colores[2].copy(alpha = alfa * 0.3f), startY = arriba, endY = c.y))
        }
    }

    /**
     * El rescoldo: una cama de brasas que respira, del amarillo del centro al rojo y a la costra negra del borde, con los
     * dos tizones cruzados encendidos por debajo y su luz en el aire. [vivo], de 0 a 1, lo encendido que está.
     */
    private fun DrawScope.rescoldo(v: VistaColonos, c: Offset, kk: Float, reloj: Float, vivo: Float) {
        val w = 0.95f * kk; val h = 0.3f * kk; val respira = 0.85f + 0.15f * sin(reloj * 1.7f)
        resplandor(c + Offset(0f, -0.2f * kk), 2.4f * kk, (0.35f + 0.35f * v.noche) * vivo * respira, C.LUMBRE)
        drawOval(Brush.radialGradient(0f to Color(0xFFFFC560), 0.35f to Color(0xFFF07A2A), 0.75f to Color(0xFF9A2A12), 1f to Color(0xFF2A1A16), center = c, radius = w * 0.5f),
            Offset(c.x - w / 2f, c.y - h / 2f), Size(w, h), alpha = (0.55f + 0.45f * vivo).coerceIn(0f, 1f))
        val az = SitioColonos.fijo("rescoldo")
        repeat(14) { i ->
            val q = c + Offset(az.entre(-0.4f, 0.4f) * w, az.entre(-0.35f, 0.3f) * h); val r = az.entre(0.03f, 0.07f) * kk
            val brillo = (0.5f + 0.5f * sin(reloj * (1.1f + 0.3f * (i % 4)) + i * 2.3f)) * vivo
            drawOval(Color(0xFF2E1E18).copy(alpha = 0.7f), Offset(q.x - r, q.y - r * 0.55f), Size(r * 2f, r * 1.1f))
            drawOval(lerp(Color(0xFFB8361A), Color(0xFFFFD27A), brillo), Offset(q.x - r * 0.6f, q.y - r * 0.45f), Size(r * 1.2f, r * 0.7f))
        }
        // Los tizones: negros arriba, con la panza encendida.
        for ((a, b) in listOf(Offset(-0.42f, -0.02f) to Offset(0.3f, 0.07f), Offset(-0.2f, 0.09f) to Offset(0.45f, -0.06f))) {
            val p0 = c + Offset(a.x * kk, a.y * kk); val p1 = c + Offset(b.x * kk, b.y * kk)
            drawLine(Color(0xFF241A16), p0, p1, 0.11f * kk, StrokeCap.Round)
            drawLine(Color(0xFFFF8A3A).copy(alpha = 0.8f * vivo * respira), p0 + Offset(0f, 0.035f * kk), p1 + Offset(0f, 0.035f * kk), 0.035f * kk, StrokeCap.Round)
        }
    }

    /** Las chispas que suben del fuego y se apagan: [cuantas], en su sitio por el [reloj]. */
    private fun DrawScope.chispas(v: VistaColonos, c: Offset, kk: Float, reloj: Float, cuantas: Int) {
        for (i in 0 until cuantas) {
            val t = ((reloj * (0.33f + 0.05f * (i % 3)) + i * 0.618f) % 1f + 1f) % 1f
            val q = c + Offset(sin(i * 2.4f + t * 5f) * 0.35f * kk + t * 0.4f * kk, -t * 2.6f * kk)
            drawCircle(Color(0xFFFFC870).copy(alpha = ((1f - t) * (0.5f + 0.5f * v.noche)).coerceIn(0f, 1f)), (0.035f * kk).coerceIn(0.4f, 1.2f), q, blendMode = androidx.compose.ui.graphics.BlendMode.Plus)
        }
    }
}
