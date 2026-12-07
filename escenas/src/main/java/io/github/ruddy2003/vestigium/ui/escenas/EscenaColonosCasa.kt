package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.EscenaColonos.Senal
import io.github.ruddy2003.vestigium.ui.escenas.ObjetosColonos.sobreElSoporte
import io.github.ruddy2003.vestigium.ui.escenas.PiezasColonos.lerpO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ALTO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.cubicTo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.moveTo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real

/**
 * La esquina de la casa de Ruth y el suelo de su puerta: el marco de la izquierda y de arriba y el primer plano
 * (`composicion_colonos.md`). La pared de láminas de distintos orígenes en tres cuartos y en fuga, cortada por el borde
 * izquierdo y por abajo; **la puerta** (entornada, cerrada, con la tranca por fuera en el auxilio, despejada a su pasillo en
 * el encierro) con **las botas** al lado cuando está en casa; el alero con su canal de lámina, que baja por la esquina a
 * **la cubeta**; la ristra y el frasco-farol colgados; **el escalón** de tablón sobre dos piedras; y la tierra pisada con
 * su uso: la piedra de enderezar clavos con su frasco, la silla coja, la escoba de ramas, el costal, la leña de sauce, la
 * lata que hace de maceta. El objeto del día va sobre el escalón (los chicos) o recostado en la lámina (los grandes).
 *
 * La pared es un plano del mundo: un punto suyo es ([t] metros a lo largo de la pared, de la puerta hacia la esquina;
 * [y] de alto; [o] metros hacia fuera), y desde ahí se proyecta con la cámara del cuadro ([q]).
 */
internal object CasaColonos {
    private val C = ColorColonos
    private val P0 = Offset(1.06f, 2.56f)
    val U = Offset(0.9205f, 0.3907f)
    private val N = Offset(0.3907f, -0.9205f)
    /** La normal de la pared, en el mundo. */
    val NORMAL = V3(0.3907f, 0f, -0.9205f)
    /** Hasta dónde llega la pared (la esquina): estrecha, para que la casa no pase de una cuarta parte del cuadro. */
    const val ESQUINA = 1.1f
    const val ALERO = 2.15f
    const val VUELO = 0.3f
    const val PUERTA0 = 0.08f
    const val PUERTA1 = 0.78f

    /** Un punto de la casa en el lienzo. */
    fun q(t: Float, y: Float, o: Float = 0f): Offset { val w = P0 + U * t + N * o; return SitioColonos.p(w.x, y, w.y) }
    /** El punto del mundo (este, norte). */
    fun mundo(t: Float, o: Float): Offset = P0 + U * t + N * o
    /** Cuántas unidades del lienzo mide un metro allí. */
    fun k(t: Float, o: Float = 0f): Float { val w = mundo(t, o); return SitioColonos.k(w.x, w.y) }

    /** Donde se sienta el gato, en el escalón, a la izquierda del objeto chico. */
    val ESCALON_ALTO: Offset get() = q(0.35f, 0.24f, 0.25f)
    /** El soporte del objeto chico: el extremo derecho del tablón del escalón. */
    val SOPORTE_CHICO: Offset get() = q(0.68f, 0.24f, 0.24f)
    /** Donde pisa el objeto grande, recostado en la lámina entre la puerta y la esquina, y donde se apoya. */
    val APOYO_GRANDE: Offset get() = q(0.94f, 0f, 0.2f)
    private val APOYO_ARRIBA: Offset get() = q(1.0f, 0.95f, 0.02f)
    /** El abrigo del gato: al pie de la pared, bajo el canal, junto a la esquina. */
    val ABRIGO: Offset get() = q(ESQUINA - 0.03f, 0f, 0.18f)
    /** Donde va el bulto del día (el saco de sal, la caja del cereal), en el suelo del gato. */
    val BULTO_DEL_DIA = Offset(236f, EscenaColonos.PISO_GATO)

    /** El punto del suelo cercano (alto 0) que se ve en ([x], [y]) del lienzo, en el mundo. */
    fun alSuelo(x: Float, y: Float): Offset {
        val z = SitioColonos.OJO * SitioColonos.F / (y - SitioColonos.H).coerceAtLeast(1f); val lado = (x - SitioColonos.CX) * z / SitioColonos.F
        return Offset(z * SitioColonos.SN + lado * SitioColonos.CS, z * SitioColonos.CS - lado * SitioColonos.SN)
    }

    // ---------------------------------------------------------------- El primer plano

    fun DrawScope.primerPlano(v: VistaColonos) {
        if (!v.encierro) pieDeLaPared(v)
        with(PuertaColonos) { pared(v); puerta(v); sombraDelAlero(v) }
        with(EscalonColonos) { ropaTendida(v) }
        alero(v)
        if (v.encierro) with(InviernoColonos) { nieveDeLaPuerta(v) }
        escalon(v)
        with(PuertaColonos) { rayaDeLuz(v) }
        cosas(v)
        objeto(v)
    }

    /**
     * La tierra pisada de delante de la puerta: las manchas anchas del barro seco, la vereda gastada que baja del escalón a
     * la plaza (la línea que lleva la mirada al centro), pocas piedras y casi todas a la orilla de la vereda, la tabla
     * echada en el barro y lo más cercano, más oscuro. Va con el suelo del pueblo, **antes de las sombras**
     * (`revision_3_colonos.md`, punto 2): así la sombra larga de la mañana, la de la tarde y las de lo cercano le caen
     * encima de una sola pasada, rotas por las piedras y la vereda, y no queda una vereda alumbrada dentro de la sombra.
     */
    fun DrawScope.tierraPisada(v: VistaColonos) {
        val az = SitioColonos.fijo("tierra pisada")
        val arriba = v.luzDe(V3(0f, 1f, 0f)); val p = v.p
        val tierra = lerp(lerp(C.TIERRA, C.LADRILLO, 0.2f + 0.25f * v.mediodia), C.NEGRA, 0.06f)
        // Las manchas del barro seco: pinceladas anchas y bajas, más grandes cuanto más cerca, de borde blando.
        repeat(26) {
            val x = az.entre(30f, 350f); val y = az.entre(196f, 292f); val w = alSuelo(x, y); val kk = SitioColonos.k(w.x, w.y)
            val rx = az.entre(0.3f, 0.8f) * kk; val ry = rx * az.entre(0.14f, 0.24f); val claro = az.real() < 0.45f
            val c = p.por(lerp(tierra, if (claro) C.CAL else C.NEGRA, if (claro) 0.16f else 0.24f), arriba, 0f); val a = az.entre(0.2f, 0.36f)
            withTransform({ scale(1f, ry / rx, Offset(x, y)) }) { drawCircle(Brush.radialGradient(0f to c.copy(alpha = a), 0.6f to c.copy(alpha = a * 0.8f), 1f to c.copy(alpha = 0f), center = Offset(x, y), radius = rx), rx, Offset(x, y)) }
        }
        vereda(v, arriba, tierra)
        // Pocas piedras: la mayoría a la orilla de la vereda, donde las echa el pie; alguna suelta.
        repeat(20) { i ->
            val (x, y) = if (i < 9) { val t = az.entre(0.25f, 1f); val q = lerpO(VEREDA[0], VEREDA[1], t); val lado = if (az.real() < 0.5f) -1f else 1f; Pair(q.x + lado * az.entre(16f, 30f) * (1.4f - 0.5f * t), q.y + az.entre(-4f, 4f)) } else Pair(az.entre(40f, 340f), az.entre(206f, 288f))
            val w = alSuelo(x, y); val kk = SitioColonos.k(w.x, w.y); val r = az.entre(0.015f, 0.05f) * kk * (if (i % 7 == 0) 1.6f else 1f)
            val q = v.p
            drawOval(Color.Black.copy(alpha = 0.22f), Offset(x - r, y - r * 0.15f), Size(r * 2.2f, r * 0.75f))
            drawOval(q.por(lerp(C.PIEDRA, C.TIERRA, az.entre(0f, 0.5f)), -0.3f, 0f), Offset(x - r, y - r * 0.7f), Size(r * 2f, r * 0.95f))
            drawOval(q.por(lerp(C.PIEDRA, C.CAL, 0.15f), 0.4f + 0.5f * arriba, 0f), Offset(x - r * 0.75f, y - r * 0.72f), Size(r * 1.3f, r * 0.5f))
        }
        // Lo más cercano, más oscuro: el suelo a los pies de quien mira, fuera de la luz.
        drawRect(Brush.verticalGradient(listOf(Color.Transparent, p.por(lerp(tierra, C.NEGRA, 0.6f), -0.4f, 0f).copy(alpha = 0.5f)), startY = 224f, endY = ALTO), Offset(0f, 224f), Size(ANCHO, ALTO - 224f))
    }

    /** Al pie de la pared, después de las sombras (lo tapa la pared si se pinta antes): la raya de goteras y las matitas. */
    private fun DrawScope.pieDeLaPared(v: VistaColonos) {
        val az = SitioColonos.fijo("pie de la pared")
        // La raya de goteras: hoyitos bajo el borde del alero.
        val pinta = v.pintaCerca(V3(0f, 1f, 0f), q(0.6f, 0f, VUELO))
        for (i in 0 until 26) { val t = -0.4f + i * 0.075f; if (t > ESQUINA + 0.05f) break; val c = q(t, 0f, VUELO + 0.03f); val r = 0.03f * k(t, VUELO); drawOval(pinta(lerp(C.TIERRA, C.NEGRA, 0.45f)), c + Offset(-r, -r * 0.3f), Size(r * 2f, r * 0.7f)) }
        // Matitas al pie de la pared y del escalón.
        val mes = v.m.ficha.dia.substring(5, 7).toInt()
        if (mes in 4..10 && v.nieve < 0.4f) for (i in 0 until 12) {
            val t = az.entre(0.85f, ESQUINA - 0.03f); val c = q(t, 0f, az.entre(0.02f, 0.12f)); val h = az.entre(0.08f, 0.2f) * k(t)
            for (j in -1..1) drawLine(pinta(lerp(C.HIERBA, C.MAIZ, 0.3f)), c, c + Offset(j * h * 0.4f, -h), 0.7f)
        }
    }

    /** La vereda en el lienzo: del pie del escalón hacia la plaza (siguiendo el camino de Ruth del pueblo). */
    private val VEREDA = listOf(Offset(104f, 262f), Offset(170f, 236f))

    /**
     * La vereda gastada del escalón a la plaza: la tierra más clara y lisa por pisada, sin orilla, las huellas hundidas y, cerca del escalón, la tabla echada en el barro para no meter el lodo en la casa.
     */
    private fun DrawScope.vereda(v: VistaColonos, arriba: Float, tierra: Color) {
        val p = v.p; val az = SitioColonos.fijo("vereda")
        val eje = listOf(mundo(0.42f, 0.66f), Offset(2.4f, 1.6f), Offset(3.5f, 2.2f))
        // La tierra gastada, más clara y lisa: manchas blandas que se pisan a lo largo del eje (sin orilla de regla).
        val clara = p.por(lerp(tierra, C.CAL, 0.26f), arriba + 0.25f, 0f)
        for (i in 0 until 22) {
            val t = (i + 0.5f) / 22f; val w = if (t < 0.5f) lerpO(eje[0], eje[1], t * 2f) else lerpO(eje[1], eje[2], t * 2f - 1f)
            val q = SitioColonos.s(w.x, w.y) + Offset(az.entre(-1.5f, 1.5f), 0f); val kk = SitioColonos.k(w.x, w.y)
            val rx = 0.62f * kk * (1.15f - 0.25f * t) * az.entre(0.85f, 1.1f); val ry = rx * 0.3f
            withTransform({ scale(1f, ry / rx, q) }) { drawCircle(Brush.radialGradient(0f to clara.copy(alpha = 0.3f), 0.55f to clara.copy(alpha = 0.2f), 1f to clara.copy(alpha = 0f), center = q, radius = rx), rx, q) }
        }
        // Las huellas: hoyitos alargados, por pares, a lo largo de la vereda.
        for (i in 0 until 9) {
            val t = (i + 0.5f) / 9f; val w = if (t < 0.5f) lerpO(eje[0], eje[1], t * 2f) else lerpO(eje[1], eje[2], t * 2f - 1f)
            val lado = if (i % 2 == 0) 0.12f else -0.12f; val q = SitioColonos.s(w.x - 0.47f * lado, w.y + 0.88f * lado)
            val kk = SitioColonos.k(w.x, w.y); val rx = 0.06f * kk * az.entre(0.85f, 1.15f)
            drawOval(p.por(lerp(tierra, C.NEGRA, 0.35f), -0.3f, 0f).copy(alpha = 0.35f), Offset(q.x - rx, q.y - rx * 0.3f), Size(rx * 2f, rx * 0.6f))
        }
        // La tabla en el barro, al pie del escalón, un poco torcida.
        if (v.nieve < 0.6f) {
            val a = mundo(0.05f, 0.72f); val b = mundo(0.85f, 0.86f); val d = (b - a).let { it / it.getDistance() }; val n = Offset(-d.y, d.x) * 0.13f
            val tabla = listOf(SitioColonos.s(a.x + n.x, a.y + n.y), SitioColonos.s(b.x + n.x, b.y + n.y), SitioColonos.s(b.x - n.x, b.y - n.y), SitioColonos.s(a.x - n.x, a.y - n.y))
            val luz = v.luzDe(V3(0f, 1f, 0f)); val pinta = { c: Color -> p.por(c, luz, 0f) }
            drawPath(poligono(tabla.map { it + Offset(0f, 1.6f) }), Color.Black.copy(alpha = 0.28f))
            drawPath(poligono(tabla), pinta(lerp(C.TABLA, C.TIERRA, 0.3f)))
            drawLine(pinta(lerp(C.TABLA, C.PINO, 0.3f)), tabla[0], tabla[1], 0.8f)
            drawLine(pinta(lerp(C.TABLA_OSC, C.TIERRA, 0.2f)).copy(alpha = 0.7f), lerpO(tabla[0], tabla[3], 0.5f), lerpO(tabla[1], tabla[2], 0.5f), 0.5f)
            drawPath(poligono(lerpO(tabla[2], tabla[1], 0.1f), tabla[2], lerpO(tabla[2], tabla[3], 0.25f)), pinta(lerp(C.TIERRA, C.NEGRA, 0.2f)).copy(alpha = 0.6f))   // el barro encima
        }
    }

    /** Una caja pegada a la pared: [t] y [o] su centro, [ancho] a lo largo de la pared, [fondo] hacia fuera, [alto]. */
    fun caja(t: Float, o: Float, ancho: Float, fondo: Float, alto: Float): Caja { val w = mundo(t, o); return Caja(w.x, w.y, ancho, fondo, alto, 23f, 0f) }

    /** El alero visto desde abajo, su filo ondulado, las piedras de encima, el alambre, el canal y su bajante, y lo colgado. */
    private fun DrawScope.alero(v: VistaColonos) {
        val pinta = v.pintaCerca(V3(0f, -1f, 0f), q(0.5f, ALERO, 0.25f))
        val bajo = listOf(q(-1.8f, ALERO, 0f), q(ESQUINA + 0.1f, ALERO, 0f), q(ESQUINA + 0.1f, ALERO + 0.1f, VUELO), q(-1.8f, ALERO + 0.1f, VUELO))
        drawPath(poligono(bajo), pinta(lerp(C.LAMINA_OSC, C.NEGRA, 0.25f)))
        // Las vigas que asoman por debajo.
        for (i in 0 until 7) { val t = -1.6f + i * 0.5f; if (t > ESQUINA) break; drawLine(pinta(C.TABLA_OSC), q(t, ALERO, 0f), q(t, ALERO + 0.08f, VUELO - 0.05f), 2.6f) }
        // El filo de la lámina, ondulado, y lo que se ve de encima: las piedras y el alambre.
        val filo = (0..40).map { i -> val t = -1.8f + (ESQUINA + 1.9f) * i / 40f; q(t, ALERO + 0.1f + (if (i % 2 == 0) 0.025f else 0f), VUELO) }
        val arriba = v.pintaCerca(V3(0f, 1f, -0.2f), q(0.5f, ALERO + 0.2f, 0.3f)); val cara = v.pintaCerca(NORMAL, q(0.5f, ALERO + 0.2f, 0.3f))
        for ((t, r) in listOf(-0.9f to 7f, 0.3f to 9f, 0.95f to 6f)) piedraDelAlero(t, r, arriba, cara)
        drawPath(PiezasColonos.linea(filo), pinta(lerp(C.LAMINA, Color.White, 0.2f)), style = Stroke(1.6f))
        drawPath(PiezasColonos.alambre(q(-1.8f, ALERO + 0.2f, VUELO - 0.1f), q(ESQUINA, ALERO + 0.2f, VUELO - 0.1f), 6f), pinta(C.NEGRA).copy(alpha = 0.7f), style = Stroke(0.6f))
        // El canal: media caña de lámina bajo el filo, y el bajante por la esquina hasta la cubeta.
        val canal = listOf(q(-1.8f, ALERO - 0.02f, VUELO + 0.05f), q(ESQUINA + 0.05f, ALERO - 0.12f, VUELO + 0.05f))
        val metal = v.pintaCerca(V3(0.3f, 0f, -0.95f), q(0.5f, ALERO, VUELO))
        drawLine(metal(lerp(C.LAMINA, C.OXIDO, 0.3f)), canal[0], canal[1], 6f, StrokeCap.Butt)
        drawLine(metal(lerp(C.LAMINA, Color.White, 0.3f)), canal[0] + Offset(0f, -2f), canal[1] + Offset(0f, -2f), 1.4f)
        val bajante = listOf(canal[1], q(ESQUINA + 0.05f, 1.6f, 0.3f), q(ESQUINA - 0.05f, 0.45f, 0.35f))
        drawPath(PiezasColonos.linea(bajante), metal(lerp(C.LAMINA, C.OXIDO, 0.35f)), style = Stroke(3.6f, cap = StrokeCap.Round))
        drawPath(PiezasColonos.linea(bajante), metal(lerp(C.LAMINA, Color.White, 0.25f)), style = Stroke(1f))
        // Lo colgado del alero: la ristra de mazorcas y el frasco-farol.
        if (ObjetosColonos.elCuadroPinta(v.m, "mazorca") && !v.encierro) ristra(v, q(-0.35f, ALERO + 0.05f, VUELO - 0.1f))
        if (ObjetosColonos.elCuadroPinta(v.m, "farol")) {
            val gancho = q(1.0f, ALERO + 0.05f, VUELO - 0.08f)
            drawLine(pinta(C.NEGRA), gancho, gancho + Offset(0f, 10f), 0.6f)
            val encendido = if (v.noche > 0.4f && !v.asedio && v.lugar != EscenaColonos.Lugar.AUXILIO && v.m.hora > 18.0) 1f else 0f
            with(PiezasColonos) { farol(gancho + Offset(0f, 22f), 12f, encendido, v.noche) }
        }
        if (v.nieve > 0.15f) {
            val labio = filo.map { it + Offset(0f, -1.5f) }
            drawPath(PiezasColonos.linea(labio), v.caraCerca(C.NIEVE, V3(0f, 1f, 0f), q(0.5f, ALERO, VUELO)).copy(alpha = (0.4f + 0.6f * v.nieve).coerceAtMost(1f)), style = Stroke(3.5f + 4f * v.nieve, cap = StrokeCap.Round))
        }
    }

    /**
     * Una piedra de las que sujetan la lámina contra el viento. Desde abajo solo asoma su lomo por encima del filo, sentado
     * en él (el filo se pinta después y le tapa el pie): arriba, la cara de la luz; abajo, la cara de sombra que mira a
     * quien ve; y, pegada al filo, la raya oscura donde asienta.
     */
    private fun DrawScope.piedraDelAlero(t: Float, r: Float, arriba: (Color) -> Color, cara: (Color) -> Color) {
        val c = q(t, ALERO + 0.11f, VUELO); val d = (q(t + 0.2f, ALERO + 0.11f, VUELO) - c).let { it / it.getDistance() }
        val n = Offset(d.y, -d.x).let { if (it.y > 0f) -it else it }; val h = r * 0.7f
        val a = c - d * r; val b = c + d * (r * 0.85f)
        val lomo = Path().apply {
            moveTo(a.x, a.y + 1f)
            cubicTo(a + n * (h * 0.75f), c - d * (r * 0.55f) + n * (h * 1.08f), c - d * (r * 0.05f) + n * h)
            cubicTo(c + d * (r * 0.45f) + n * (h * 0.95f), b + n * (h * 0.6f), b + Offset(0f, 1f))
            close()
        }
        drawPath(lomo, Brush.linearGradient(listOf(arriba(lerp(C.PIEDRA, C.CAL, 0.2f)), cara(C.PIEDRA), cara(lerp(C.PIEDRA, C.NEGRA, 0.45f))), c + n * h, c))
        drawPath(Path().apply { moveTo(c - d * (r * 0.6f) + n * (h * 0.78f)); cubicTo(c - d * (r * 0.3f) + n * (h * 0.98f), c + d * (r * 0.1f) + n * (h * 0.98f), c + d * (r * 0.35f) + n * (h * 0.85f)) },
            arriba(lerp(C.PIEDRA, C.CAL, 0.55f)).copy(alpha = 0.7f), style = Stroke(0.8f, cap = StrokeCap.Round))
        drawLine(cara(lerp(C.PIEDRA, C.NEGRA, 0.7f)).copy(alpha = 0.8f), a + d * (r * 0.1f) + n * 0.6f, b - d * (r * 0.1f) + n * 0.6f, 1.4f, StrokeCap.Round)
    }

    /** La ristra de mazorcas colgada del alero: las mejores, trenzadas, para la semilla. */
    private fun DrawScope.ristra(v: VistaColonos, gancho: Offset) {
        val p = v.pincelEn(gancho + Offset(0f, 30f))
        drawLine(p.por(C.GACETA, 0f), gancho, gancho + Offset(1f, 12f), 0.8f)
        for (i in 0 until 7) {
            val c = gancho + Offset(((i % 2) * 2 - 1) * 3.2f + 1f, 14f + i * 5.2f)
            drawOval(p.por(lerp(C.ESPIGA, C.OXIDO, 0.15f * (i % 3)), 0.3f - 0.3f * (i % 2), 0f), c + Offset(-3f, -4.5f), Size(6f, 9f))
            drawLine(p.por(lerp(C.ESPIGA, C.TABLA, 0.5f), -0.2f, 0f), c + Offset(-1f, -4f), c + Offset(-4f, -8f), 1f)
        }
    }

    /** El escalón: un tablón grueso sobre dos piedras, gastado en medio; con nieve, su colchón. */
    private fun DrawScope.escalon(v: VistaColonos) {
        if (v.encierro) return
        val arriba = v.pintaCerca(V3(0f, 1f, 0f), q(0.4f, 0.24f, 0.25f)); val frente = v.pintaCerca(NORMAL, q(0.4f, 0.12f, 0.48f))
        val lado = v.pintaCerca(V3(U.x, 0f, U.y), q(0.88f, 0.12f, 0.25f))
        for (t in listOf(-0.02f, 0.72f)) { val a = q(t, 0f, 0.44f); drawOval(frente(C.PIEDRA), a + Offset(-2f, -8f), Size(22f, 10f)) }
        val tapa = listOf(q(-0.1f, 0.24f, 0.0f), q(0.9f, 0.24f, 0.0f), q(0.9f, 0.24f, 0.48f), q(-0.1f, 0.24f, 0.48f))
        drawPath(poligono(q(-0.1f, 0.24f, 0.48f), q(0.9f, 0.24f, 0.48f), q(0.9f, 0.13f, 0.48f), q(-0.1f, 0.13f, 0.48f)), frente(C.TABLA_OSC))
        drawPath(poligono(q(0.9f, 0.24f, 0.0f), q(0.9f, 0.24f, 0.48f), q(0.9f, 0.13f, 0.48f), q(0.9f, 0.13f, 0.0f)), lado(C.TABLA_OSC))
        drawPath(poligono(tapa), arriba(C.TABLA))
        drawPath(poligono(q(0.15f, 0.241f, 0.08f), q(0.6f, 0.241f, 0.08f), q(0.6f, 0.241f, 0.42f), q(0.15f, 0.241f, 0.42f)), arriba(lerp(C.TABLA, C.PINO, 0.35f)).copy(alpha = 0.6f))
        for (o in listOf(0.16f, 0.32f)) drawLine(arriba(C.TABLA_OSC).copy(alpha = 0.6f), q(-0.1f, 0.24f, o), q(0.9f, 0.24f, o), 0.6f)
        // Junto a la pared, bajo el alero, el tablón ve menos cielo: una sombra blanda que se va hacia el canto. Contra ella se
        // lee el gato de espaldas a mediodía (arena sobre tablas claras).
        val junto = arriba(lerp(C.TABLA_OSC, C.NEGRA, 0.45f))
        for (i in 0 until 12) { val o0 = 0.04f * i; val f = 1f - (i + 0.5f) / 12f; drawPath(poligono(q(-0.1f, 0.241f, o0), q(0.9f, 0.241f, o0), q(0.9f, 0.241f, o0 + 0.04f), q(-0.1f, 0.241f, o0 + 0.04f)), junto.copy(alpha = 0.6f * f)) }
        if (v.nieve > 0.15f) drawPath(poligono(tapa.map { it + Offset(0f, -2f * v.nieve) }), arriba(C.NIEVE).copy(alpha = (0.4f + 0.6f * v.nieve).coerceAtMost(1f)))
    }

    /** Si Ruth está fuera (en el auxilio de Piedra Blanca): la puerta atrancada y lo suyo del escalón, guardado. */
    fun fuera(v: VistaColonos): Boolean = v.lugar == EscenaColonos.Lugar.AUXILIO

    /**
     * Lo de la puerta: botas, escoba, cubeta, leña, silla, piedra de clavos, costal, lata; y las señales de hoy. Cuando
     * Ruth está fuera, se queda lo que no es de nadie (la leña, la escoba, la piedra) y falta lo suyo.
     */
    private fun DrawScope.cosas(v: VistaColonos) {
        if (!v.encierro) {
            lenaDeSauce(v)
            if (!fuera(v)) { silla(v); cubeta(v) }
            if (hayEscoba(v)) escoba(v)
            if (HorasColonos.botas(v.m) && !fuera(v)) botas(v)
            if (ObjetosColonos.elCuadroPinta(v.m, "lata")) lata(v)
            piedraDeClavos(v)
            if (!fuera(v)) {
                if (ObjetosColonos.elCuadroPinta(v.m, "martillo")) with(EscalonColonos) { martillo(v) }
                costal(v)
                with(EscalonColonos) { canasta(v) }
            }
        }
        senalesDeLaPuerta(v)
    }

    private fun DrawScope.lenaDeSauce(v: VistaColonos) {
        val pinta = v.pintaCerca(V3(-0.3f, 0.6f, -0.7f), q(ESQUINA + 0.45f, 0.2f, 0.3f)); val az = SitioColonos.fijo("leña")
        val corteza = lerp(C.TABLA_OSC, C.SAUCE, 0.25f)
        // De atrás (contra la pared) a delante, de abajo arriba: cuatro hiladas, la de arriba incompleta.
        for (i in 0 until 11) {
            val fila = i / 3; if (fila == 3 && i % 3 == 0) continue
            val col = 2 - i % 3; val o = 0.1f + 0.13f * col + az.entre(-0.02f, 0.02f); val y = 0.06f + 0.1f * fila
            val t0 = ESQUINA + 0.1f + az.entre(-0.06f, 0.06f); val t1 = t0 + az.entre(0.56f, 0.72f)
            val g = az.entre(0.075f, 0.11f); val kk = k(t1, o)
            val a = q(t0, y, o); val b = q(t1, y + az.entre(-0.015f, 0.02f), o)
            drawLine(pinta(lerp(corteza, C.NEGRA, 0.25f)), a, b, g * kk, StrokeCap.Butt)
            drawLine(pinta(lerp(corteza, C.PINO, 0.35f)), a + Offset(0f, -g * kk * 0.28f), b + Offset(0f, -g * kk * 0.28f), g * kk * 0.3f, StrokeCap.Butt)
            for (j in 1..3) { val m = lerpO(a, b, j / 4f + az.entre(-0.05f, 0.05f)); drawLine(pinta(lerp(corteza, C.NEGRA, 0.45f)).copy(alpha = 0.6f), m + Offset(-1f, -g * kk * 0.3f), m + Offset(1.5f, g * kk * 0.2f), 0.5f) }
            // El corte, de cara: claro, con su anillo oscuro y el corazón.
            val r = g * kk * 0.5f
            drawOval(pinta(lerp(C.PINO, C.CAL, 0.2f)), Offset(b.x - r * 0.8f, b.y - r), Size(r * 1.6f, r * 2f))
            drawOval(pinta(lerp(C.TABLA, C.PINO, 0.4f)).copy(alpha = 0.7f), Offset(b.x - r * 0.45f, b.y - r * 0.6f), Size(r * 0.9f, r * 1.2f), style = Stroke(0.5f))
            drawOval(pinta(lerp(corteza, C.NEGRA, 0.2f)), Offset(b.x - r * 0.8f, b.y - r), Size(r * 1.6f, r * 2f), style = Stroke(0.6f))
        }
    }

    /** La silla coja: de palo, con una pata calzada con una piedra, mirando a la plaza. */
    private fun DrawScope.silla(v: VistaColonos) {
        val w = mundo(2.0f, 0.9f); val pie = SitioColonos.s(w.x, w.y); val kk = SitioColonos.k(w.x, w.y)
        val pinta = v.pintaCerca(V3(-0.5f, 0.3f, -0.8f), pie + Offset(0f, -0.4f * kk)); val lado = v.pintaCerca(V3(0.6f, 0.2f, -0.6f), pie)
        val asiento = pie + Offset(0f, -0.45f * kk)
        // Las patas (la de atrás a la derecha, calzada con una piedra) y el travesaño.
        for ((dx, dz) in listOf(-0.16f to -0.1f, 0.22f to -0.08f)) drawLine(lado(C.TABLA_OSC), asiento + Offset(dx * kk, -0.04f * kk), pie + Offset(dx * kk, dz * kk), 0.05f * kk)
        for ((dx, dz) in listOf(-0.22f to 0.06f, 0.2f to 0.08f)) drawLine(pinta(lerp(C.TABLA, C.TABLA_OSC, 0.3f)), asiento + Offset(dx * kk, 0.02f * kk), pie + Offset(dx * kk * 1.05f, dz * kk), 0.06f * kk)
        drawLine(pinta(C.TABLA_OSC), asiento + Offset(-0.21f * kk, 0.22f * kk), asiento + Offset(0.2f * kk, 0.24f * kk), 0.035f * kk)
        drawOval(pinta(C.PIEDRA), pie + Offset(0.14f * kk, -0.12f * kk), Size(0.16f * kk, 0.09f * kk))
        // El respaldo: dos palos y una tabla ancha, de espaldas a quien mira, con la manta vieja echada.
        drawLine(lado(C.TABLA_OSC), asiento + Offset(0.2f * kk, -0.02f * kk), asiento + Offset(0.25f * kk, -0.52f * kk), 0.06f * kk)
        drawLine(lado(C.TABLA_OSC), asiento + Offset(-0.19f * kk, 0f), asiento + Offset(-0.15f * kk, -0.5f * kk), 0.06f * kk)
        drawPath(poligono(asiento + Offset(-0.17f * kk, -0.5f * kk), asiento + Offset(0.26f * kk, -0.54f * kk), asiento + Offset(0.25f * kk, -0.36f * kk), asiento + Offset(-0.16f * kk, -0.33f * kk)), pinta(C.TABLA))
        drawLine(lado(lerp(C.TABLA, C.PINO, 0.4f)), asiento + Offset(-0.17f * kk, -0.5f * kk), asiento + Offset(0.26f * kk, -0.54f * kk), 0.025f * kk)
        // El asiento, visto un poco desde arriba.
        drawPath(poligono(asiento + Offset(-0.24f * kk, -0.02f * kk), asiento + Offset(0.24f * kk, -0.05f * kk), asiento + Offset(0.27f * kk, 0.04f * kk), asiento + Offset(-0.22f * kk, 0.07f * kk)), pinta(lerp(C.TABLA, C.PINO, 0.25f)))
        drawPath(poligono(asiento + Offset(-0.22f * kk, 0.07f * kk), asiento + Offset(0.27f * kk, 0.04f * kk), asiento + Offset(0.27f * kk, 0.08f * kk), asiento + Offset(-0.22f * kk, 0.11f * kk)), lado(C.TABLA_OSC))
        if (!ObjetosColonos.elCuadroPinta(v.m, "manta")) return                                       // la manta de hoy está en el escalón
        val manta = lerp(C.LADRILLO, C.TABLA, 0.35f)
        drawPath(poligono(asiento + Offset(0.02f * kk, -0.53f * kk), asiento + Offset(0.2f * kk, -0.55f * kk), asiento + Offset(0.22f * kk, -0.12f * kk), asiento + Offset(0.12f * kk, -0.06f * kk), asiento + Offset(0.03f * kk, -0.14f * kk)), pinta(manta))
        drawLine(lado(lerp(manta, C.NEGRA, 0.4f)), asiento + Offset(0.12f * kk, -0.5f * kk), asiento + Offset(0.14f * kk, -0.1f * kk), 0.02f * kk)
    }

    /** La cubeta bajo el bajante (con lluvia, rebosando). */
    private fun DrawScope.cubeta(v: VistaColonos) {
        val pie = q(ESQUINA - 0.05f, 0f, 0.38f); val kk = k(ESQUINA - 0.05f, 0.38f); val pinta = v.pintaCerca(V3(-0.3f, 0f, -0.95f), pie)
        val w = 0.34f * kk; val h = 0.32f * kk
        drawPath(poligono(pie + Offset(-w / 2f, -h), pie + Offset(w / 2f, -h), pie + Offset(w * 0.4f, 0f), pie + Offset(-w * 0.4f, 0f)), Brush.horizontalGradient(listOf(pinta(C.LAMINA_OSC), pinta(lerp(C.LAMINA, Color.White, 0.2f)), pinta(C.LAMINA)), pie.x - w / 2f, pie.x + w / 2f))
        val llueve = v.clima == io.github.ruddy2003.vestigium.vidas.Clima.LLUVIA || v.clima == io.github.ruddy2003.vestigium.vidas.Clima.TORMENTA
        drawOval(if (llueve) lerp(v.l.medio, Color.White, 0.2f) else pinta(C.LAMINA_OSC), Offset(pie.x - w / 2f, pie.y - h - 0.05f * kk), Size(w, 0.1f * kk))
        drawLine(pinta(C.NEGRA), pie + Offset(-w / 2f, -h), pie + Offset(0f, -h - 0.15f * kk), 0.5f)
    }

    /**
     * Si la escoba está en su sitio: los días de la azada y de la escopeta se aparta, porque ellas se recuestan en la lámina
     * justo donde va (la azada le hacía una V y la escopeta la tapaba); con el filtro, que va en el suelo, se queda.
     */
    fun hayEscoba(v: VistaColonos): Boolean = !ObjetosColonos.hoyEs(v.m, "azada") && !ObjetosColonos.hoyEs(v.m, "escopeta")

    /** La escoba de ramas, recostada junto a la puerta. */
    private fun DrawScope.escoba(v: VistaColonos) {
        val pie = q(0.9f, 0f, 0.3f); val arriba = q(0.86f, 1.3f, 0.02f); val pinta = v.pintaCerca(NORMAL, pie)
        drawLine(pinta(C.PINO), pie, arriba, 2.2f, StrokeCap.Round)
        val az = SitioColonos.fijo("escoba")
        for (i in 0 until 9) drawLine(pinta(lerp(C.ESPIGA, C.TABLA, az.real())), pie + Offset(0f, -12f), pie + Offset(-7f + i * 1.8f, 2f), 0.9f)
        drawLine(pinta(C.GACETA), pie + Offset(-3f, -10f), pie + Offset(3f, -10f), 1.4f)
    }

    /** Las botas, cuando está en casa: una de pie y otra caída. */
    private fun DrawScope.botas(v: VistaColonos) {
        val pie = q(0.5f, 0f, 0.6f); val kk = k(0.5f, 0.6f); val p = v.pincelEn(pie)
        val cuero = lerp(C.TABLA_OSC, C.OXIDO, 0.25f)
        drawPath(poligono(listOf(pie + Offset(-0.06f * kk, -0.32f * kk), pie + Offset(0.06f * kk, -0.32f * kk), pie + Offset(0.07f * kk, -0.05f * kk), pie + Offset(0.17f * kk, -0.03f * kk), pie + Offset(0.17f * kk, 0f), pie + Offset(-0.07f * kk, 0f))), p.por(cuero, 0.3f, 0f))
        val b = pie + Offset(0.24f * kk, 0.02f * kk)
        drawPath(poligono(b + Offset(-0.02f * kk, -0.08f * kk), b + Offset(0.28f * kk, -0.12f * kk), b + Offset(0.3f * kk, 0f), b + Offset(-0.04f * kk, 0.01f * kk)), p.por(cuero, -0.2f, 0f))
        drawOval(p.por(C.NEGRA, 0f, 0f), b + Offset(0.24f * kk, -0.12f * kk), Size(0.07f * kk, 0.12f * kk))
    }

    /** La lata sin etiqueta que hace de maceta, con su mata, en la punta del escalón. */
    private fun DrawScope.lata(v: VistaColonos) {
        val pie = q(-0.02f, 0.24f, 0.36f); val kk = k(-0.02f, 0.36f); val p = v.pincelEn(pie)
        drawRect(Brush.horizontalGradient(listOf(p.por(C.LAMINA, -0.4f, 0f), p.por(lerp(C.LAMINA, Color.White, 0.3f), 0.6f, 0f), p.por(C.LAMINA, 0f, 0f)), pie.x - 0.05f * kk, pie.x + 0.05f * kk), pie + Offset(-0.05f * kk, -0.12f * kk), Size(0.1f * kk, 0.12f * kk))
        for (i in -2..2) drawLine(p.por(C.MAIZ, 0.3f, 0f), pie + Offset(0f, -0.12f * kk), pie + Offset(i * 0.03f * kk, -(0.2f + 0.03f * (2 - kotlin.math.abs(i))) * kk), 1f)
    }

    /** La piedra plana de enderezar clavos, con su frasco de clavos torcidos al lado. */
    private fun DrawScope.piedraDeClavos(v: VistaColonos) {
        val c = Offset(120f, 262f); val w = alSuelo(c.x, c.y); val kk = SitioColonos.k(w.x, w.y); val p = v.pincelEn(c)
        drawOval(Color.Black.copy(alpha = 0.3f), c + Offset(-0.24f * kk, -0.02f * kk), Size(0.5f * kk, 0.1f * kk))
        drawOval(p.por(C.PIEDRA, -0.4f, 0f), c + Offset(-0.24f * kk, -0.1f * kk), Size(0.48f * kk, 0.14f * kk))
        drawOval(p.por(lerp(C.PIEDRA, Color.White, 0.1f), 0.6f, 0f), c + Offset(-0.22f * kk, -0.13f * kk), Size(0.44f * kk, 0.11f * kk))
        for (i in 0 until 3) drawLine(p.por(C.LAMINA_OSC, 0.5f, 0f), c + Offset((-0.1f + 0.07f * i) * kk, -0.1f * kk), c + Offset((-0.04f + 0.07f * i) * kk, -0.11f * kk), 0.7f)
        if (!ObjetosColonos.elCuadroPinta(v.m, "martillo")) return                                    // el frasco de clavos sale con el martillo del día
        val f = c + Offset(0.34f * kk, 0f)
        drawRect(p.por(lerp(C.CAL, C.AZUL, 0.15f), 0.2f, 0f).copy(alpha = 0.7f), f + Offset(-0.05f * kk, -0.16f * kk), Size(0.1f * kk, 0.16f * kk))
        drawLine(Color.White.copy(alpha = 0.5f), f + Offset(-0.03f * kk, -0.14f * kk), f + Offset(-0.03f * kk, -0.03f * kk), 0.8f)
        for (i in 0 until 4) drawLine(p.por(C.LAMINA_OSC, 0f, 0f), f + Offset((-0.03f + 0.02f * i) * kk, -0.05f * kk), f + Offset((-0.02f + 0.02f * i) * kk, -0.19f * kk), 0.6f)
    }

    /** El costal recostado en el primer palo de la cerca, del lado de la plaza. */
    private fun DrawScope.costal(v: VistaColonos) {
        val w = MilpaColonos.w(MilpaColonos.DESDE - 0.12f, -0.3f); val c = SitioColonos.s(w.x, w.y); val kk = SitioColonos.k(w.x, w.y) * 0.72f; val p = v.pincelEn(c)
        val tela = lerp(C.GACETA, C.TABLA, 0.45f)
        // Lleno a medias y vencido hacia la cerca: ancho abajo, la boca atada y doblada hacia un lado.
        val forma = Path().apply {
            moveTo(c.x - 0.26f * kk, c.y); cubicTo(c.x - 0.32f * kk, c.y - 0.16f * kk, c.x - 0.2f * kk, c.y - 0.3f * kk, c.x - 0.02f * kk, c.y - 0.34f * kk)
            cubicTo(c.x + 0.1f * kk, c.y - 0.38f * kk, c.x + 0.16f * kk, c.y - 0.4f * kk, c.x + 0.2f * kk, c.y - 0.36f * kk)
            cubicTo(c.x + 0.3f * kk, c.y - 0.22f * kk, c.x + 0.3f * kk, c.y - 0.06f * kk, c.x + 0.24f * kk, c.y); close()
        }
        drawOval(Color.Black.copy(alpha = 0.3f), Offset(c.x - 0.3f * kk, c.y - 0.05f * kk), Size(0.6f * kk, 0.1f * kk))
        drawPath(forma, Brush.horizontalGradient(listOf(p.por(tela, -0.6f, 0f), p.por(tela, 0.1f, 0f), p.por(tela, 0.7f, 0f)), c.x - 0.3f * kk, c.x + 0.3f * kk))
        // La boca atada, el pliegue y la trama.
        val boca = c + Offset(0.17f * kk, -0.38f * kk)
        drawPath(poligono(boca + Offset(-0.05f * kk, 0.02f * kk), boca + Offset(0.03f * kk, -0.08f * kk), boca + Offset(0.12f * kk, -0.05f * kk), boca + Offset(0.06f * kk, 0.04f * kk)), p.por(tela, 0.4f, 0f))
        drawLine(p.por(C.TABLA_OSC, 0f, 0f), boca + Offset(-0.04f * kk, 0.03f * kk), boca + Offset(0.07f * kk, 0.04f * kk), 1.4f)
        drawPath(Path().apply { moveTo(c.x - 0.12f * kk, c.y - 0.3f * kk); cubicTo(c.x - 0.05f * kk, c.y - 0.2f * kk, c.x + 0.02f * kk, c.y - 0.12f * kk, c.x - 0.02f * kk, c.y - 0.02f * kk) }, p.por(lerp(tela, C.NEGRA, 0.4f), -0.3f, 0f).copy(alpha = 0.6f), style = Stroke(1.2f))
        for (i in 0 until 4) drawLine(p.por(lerp(tela, C.NEGRA, 0.25f), 0f, 0f).copy(alpha = 0.35f), c + Offset(-0.22f * kk, -(0.05f + 0.07f * i) * kk), c + Offset(0.24f * kk, -(0.06f + 0.07f * i) * kk), 0.5f)
    }

    /** El objeto del día: el chico sobre el escalón; el grande recostado en la lámina. */
    private fun DrawScope.objeto(v: VistaColonos) {
        val lumbre = HorasColonos.luzDeDentro(v.m) * v.noche * 0.6f
        val sobre = SOPORTE_CHICO
        with(ObjetosColonos) { sobreElSoporte(v.m, v.pincelEn(sobre, lumbre), sobre, k(0.68f, 0.24f) / 48f) }
        ObjetosColonos.grande(v.m, v.pincelEn(APOYO_GRANDE, lumbre * 0.6f), APOYO_GRANDE, APOYO_ARRIBA, k(0.94f, 0.2f) / 48f)?.let { it.pintar(this) }
    }

    /** Lo que dejan los días en la puerta: el saco de sal o la caja del cereal en la tierra, la revista y las dos tazas en el escalón. */
    private fun DrawScope.senalesDeLaPuerta(v: VistaColonos) {
        val s = v.senales
        if (Senal.SACO_DE_SAL in s || Senal.CAJA_EN_EL_ESCALON in s) {
            val c = BULTO_DEL_DIA; val w = alSuelo(c.x, c.y); val kk = SitioColonos.k(w.x, w.y); val p = v.pincelEn(c)
            if (Senal.SACO_DE_SAL in s) {
                drawRoundRect(Brush.horizontalGradient(listOf(p.por(C.CAL, -0.4f, 0f), p.por(C.CAL, 0.6f, 0f)), c.x - 0.2f * kk, c.x + 0.2f * kk), c + Offset(-0.2f * kk, -0.36f * kk), Size(0.4f * kk, 0.36f * kk), androidx.compose.ui.geometry.CornerRadius(0.1f * kk, 0.1f * kk))
                drawLine(p.por(C.GACETA, 0f, 0f), c + Offset(-0.08f * kk, -0.36f * kk), c + Offset(0.06f * kk, -0.42f * kk), 1.2f)
            } else {
                drawRect(p.por(lerp(C.TABLA, C.PINO, 0.5f), 0.5f, 0f), c + Offset(-0.22f * kk, -0.3f * kk), Size(0.44f * kk, 0.3f * kk))
                drawPath(poligono(c + Offset(-0.22f * kk, -0.3f * kk), c + Offset(0.22f * kk, -0.3f * kk), c + Offset(0.14f * kk, -0.38f * kk), c + Offset(-0.3f * kk, -0.38f * kk)), p.por(lerp(C.TABLA, C.PINO, 0.5f), 0.9f, 0f))
                for (i in 0 until 3) drawCircle(p.por(C.ESPIGA, 0.6f, 0f), 0.025f * kk, c + Offset((-0.12f + 0.08f * i) * kk, -0.34f * kk))
            }
        }
        if (Senal.REVISTA_EN_EL_ESCALON in s && v.m.ficha.objeto != "revista") {
            val a = q(0.12f, 0.245f, 0.12f); val b = q(0.42f, 0.245f, 0.1f); val c = q(0.42f, 0.245f, 0.36f); val d = q(0.12f, 0.245f, 0.38f)
            val p = v.pincelEn(a)
            drawPath(poligono(a, b, c, d), p.por(lerp(C.CAL, C.ESPIGA, 0.2f), 0.6f, 0f))
            drawPath(poligono(lerpO(a, b, 0.1f), lerpO(a, b, 0.45f), lerpO(d, c, 0.45f), lerpO(d, c, 0.1f)), p.por(lerp(C.LADRILLO, C.AZUL, 0.3f), 0.3f, 0f))
            for (i in 0 until 3) drawLine(p.por(C.TABLA_OSC, 0f, 0f).copy(alpha = 0.5f), lerpO(lerpO(a, d, 0.25f + 0.2f * i), lerpO(b, c, 0.25f + 0.2f * i), 0.55f), lerpO(lerpO(a, d, 0.25f + 0.2f * i), lerpO(b, c, 0.25f + 0.2f * i), 0.92f), 0.5f)
        }
        if (Senal.DOS_TAZAS in s) for (t in listOf(0.5f, 0.6f)) {
            val pie = q(t, 0.24f, 0.4f); val kk = k(t, 0.4f); val p = v.pincelEn(pie)
            drawRect(Brush.horizontalGradient(listOf(p.por(C.CAL, -0.3f, 0f), p.por(C.CAL, 0.7f, 0f)), pie.x - 0.045f * kk, pie.x + 0.045f * kk), pie + Offset(-0.045f * kk, -0.09f * kk), Size(0.09f * kk, 0.09f * kk))
            drawOval(p.por(C.TABLA_OSC, 0f, 0f), pie + Offset(-0.045f * kk, -0.1f * kk), Size(0.09f * kk, 0.025f * kk))
        }
    }
}
