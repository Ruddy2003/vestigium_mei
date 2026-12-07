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
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.EscenaColonos.Senal
import io.github.ruddy2003.vestigium.ui.escenas.HorasColonos.Puerta
import io.github.ruddy2003.vestigium.ui.escenas.ObjetosColonos.sobreElSoporte
import io.github.ruddy2003.vestigium.ui.escenas.PiezasColonos.lamina
import io.github.ruddy2003.vestigium.ui.escenas.PiezasColonos.lerpO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ALTO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.capaSombra
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.resplandor
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.sombra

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
    private val U = Offset(0.9205f, 0.3907f)
    private val N = Offset(0.3907f, -0.9205f)
    /** La normal de la pared, en el mundo. */
    private val NORMAL = V3(0.3907f, 0f, -0.9205f)
    const val ESQUINA = 1.5f
    private const val ALERO = 2.15f
    private const val VUELO = 0.5f
    private const val PUERTA0 = 0.08f
    private const val PUERTA1 = 0.78f

    /** Un punto de la casa en el lienzo. */
    fun q(t: Float, y: Float, o: Float = 0f): Offset { val w = P0 + U * t + N * o; return SitioColonos.p(w.x, y, w.y) }
    /** El punto del mundo (este, norte). */
    private fun mundo(t: Float, o: Float): Offset = P0 + U * t + N * o
    /** Cuántas unidades del lienzo mide un metro allí. */
    fun k(t: Float, o: Float = 0f): Float { val w = mundo(t, o); return SitioColonos.k(w.x, w.y) }

    /** Donde se sienta el gato, en el escalón, a la izquierda del objeto chico. */
    val ESCALON_ALTO: Offset get() = q(0.35f, 0.24f, 0.25f)
    /** El soporte del objeto chico: el extremo derecho del tablón del escalón. */
    val SOPORTE_CHICO: Offset get() = q(0.68f, 0.24f, 0.24f)
    /** Donde pisa el objeto grande, recostado en la lámina entre la puerta y la esquina, y donde se apoya. */
    val APOYO_GRANDE: Offset get() = q(1.02f, 0f, 0.2f)
    private val APOYO_ARRIBA: Offset get() = q(1.08f, 0.95f, 0.02f)
    /** El abrigo del gato: al pie de la pared, bajo el canal, junto a la esquina. */
    val ABRIGO: Offset get() = q(1.32f, 0f, 0.18f)
    /** Donde va el bulto del día (el saco de sal, la caja del cereal), en el suelo del gato. */
    val BULTO_DEL_DIA = Offset(236f, EscenaColonos.PISO_GATO)

    /** El punto del suelo cercano (alto 0) que se ve en ([x], [y]) del lienzo, en el mundo. */
    private fun alSuelo(x: Float, y: Float): Offset {
        val z = SitioColonos.OJO * SitioColonos.F / (y - SitioColonos.H).coerceAtLeast(1f); val lado = (x - SitioColonos.CX) * z / SitioColonos.F
        return Offset(z * SitioColonos.SN + lado * SitioColonos.CS, z * SitioColonos.CS - lado * SitioColonos.SN)
    }

    // ---------------------------------------------------------------- El primer plano

    fun DrawScope.primerPlano(v: VistaColonos) {
        if (!v.encierro) tierraPisada(v)
        sombras(v)
        pared(v)
        puerta(v)
        alero(v)
        if (v.encierro) with(InviernoColonos) { nieveDeLaPuerta(v) }
        escalon(v)
        cosas(v)
        objeto(v)
    }

    /**
     * La tierra pisada de delante de la puerta: las manchas anchas del barro seco, la vereda gastada que baja del escalón a
     * la plaza (la línea que lleva la mirada al centro), pocas piedras y casi todas a la orilla de la vereda, la tabla
     * echada en el barro, la raya de goteras bajo el alero, matitas al pie de la pared y lo más cercano, más oscuro.
     */
    private fun DrawScope.tierraPisada(v: VistaColonos) {
        val az = SitioColonos.fijo("tierra pisada")
        val arriba = v.luzDe(V3(0f, 1f, 0f)); val p = v.pincelEn(Offset(200f, 250f))
        val tierra = lerp(C.TIERRA, C.NEGRA, 0.06f)
        // Las manchas del barro seco: pinceladas anchas y bajas, más grandes cuanto más cerca.
        repeat(26) {
            val x = az.entre(30f, 350f); val y = az.entre(196f, 292f); val w = alSuelo(x, y); val kk = SitioColonos.k(w.x, w.y)
            val rx = az.entre(0.3f, 0.8f) * kk; val ry = rx * az.entre(0.14f, 0.24f); val claro = az.real() < 0.45f
            val c = lerp(tierra, if (claro) C.CAL else C.NEGRA, if (claro) 0.16f else 0.24f)
            drawOval(p.por(c, arriba, 0f).copy(alpha = az.entre(0.16f, 0.3f)), Offset(x - rx, y - ry), Size(rx * 2f, ry * 2f))
        }
        vereda(v, arriba, tierra)
        // Pocas piedras: la mayoría a la orilla de la vereda, donde las echa el pie; alguna suelta.
        repeat(20) { i ->
            val (x, y) = if (i < 9) { val t = az.entre(0.25f, 1f); val q = lerpO(VEREDA[0], VEREDA[1], t); val lado = if (az.real() < 0.5f) -1f else 1f; Pair(q.x + lado * az.entre(16f, 30f) * (1.4f - 0.5f * t), q.y + az.entre(-4f, 4f)) } else Pair(az.entre(40f, 340f), az.entre(206f, 288f))
            val w = alSuelo(x, y); val kk = SitioColonos.k(w.x, w.y); val r = az.entre(0.015f, 0.05f) * kk * (if (i % 7 == 0) 1.6f else 1f)
            val q = v.pincelEn(Offset(x, y))
            drawOval(Color.Black.copy(alpha = 0.22f), Offset(x - r, y - r * 0.15f), Size(r * 2.2f, r * 0.75f))
            drawOval(q.por(lerp(C.PIEDRA, C.TIERRA, az.entre(0f, 0.5f)), -0.3f, 0f), Offset(x - r, y - r * 0.7f), Size(r * 2f, r * 0.95f))
            drawOval(q.por(lerp(C.PIEDRA, C.CAL, 0.15f), 0.4f + 0.5f * arriba, 0f), Offset(x - r * 0.75f, y - r * 0.72f), Size(r * 1.3f, r * 0.5f))
        }
        // Lo más cercano, más oscuro: el suelo a los pies de quien mira, fuera de la luz.
        drawRect(Brush.verticalGradient(listOf(Color.Transparent, p.por(lerp(tierra, C.NEGRA, 0.55f), -0.4f, 0f).copy(alpha = 0.34f)), startY = 238f, endY = ALTO), Offset(0f, 238f), Size(ANCHO, ALTO - 238f))
        // La raya de goteras: hoyitos bajo el borde del alero.
        val pinta = v.pintaCerca(V3(0f, 1f, 0f), q(0.6f, 0f, VUELO))
        for (i in 0 until 26) { val t = -0.4f + i * 0.075f; if (t > ESQUINA + 0.05f) break; val c = q(t, 0f, VUELO + 0.03f); val r = 0.03f * k(t, VUELO); drawOval(pinta(lerp(C.TIERRA, C.NEGRA, 0.45f)), c + Offset(-r, -r * 0.3f), Size(r * 2f, r * 0.7f)) }
        // Matitas al pie de la pared y del escalón.
        val mes = v.m.ficha.dia.substring(5, 7).toInt()
        if (mes in 4..10 && v.nieve < 0.4f) for (i in 0 until 12) {
            val t = az.entre(0.85f, 1.45f); val c = q(t, 0f, az.entre(0.02f, 0.12f)); val h = az.entre(0.08f, 0.2f) * k(t)
            for (j in -1..1) drawLine(pinta(lerp(C.HIERBA, C.MAIZ, 0.3f)), c, c + Offset(j * h * 0.4f, -h), 0.7f)
        }
    }

    /** La vereda en el lienzo: del pie del escalón hacia la plaza (siguiendo el camino de Ruth del pueblo). */
    private val VEREDA = listOf(Offset(104f, 262f), Offset(170f, 236f))

    /**
     * La vereda gastada del escalón a la plaza: la tierra más clara y lisa por pisada, con su orilla algo más oscura, las
     * huellas hundidas y, cerca del escalón, la tabla echada en el barro para no meter el lodo en la casa.
     */
    private fun DrawScope.vereda(v: VistaColonos, arriba: Float, tierra: Color) {
        val p = v.pincelEn(Offset(150f, 248f)); val az = SitioColonos.fijo("vereda")
        val eje = listOf(mundo(0.42f, 0.66f), Offset(2.4f, 1.6f), Offset(3.5f, 2.2f))
        fun borde(ancho: Float): Path {
            val izq = ArrayList<Offset>(); val der = ArrayList<Offset>()
            for (i in eje.indices) {
                val a = eje[maxOf(0, i - 1)]; val b = eje[minOf(eje.size - 1, i + 1)]; val d = b - a; val l = d.getDistance().coerceAtLeast(0.01f)
                val nrm = Offset(-d.y / l, d.x / l) * (ancho * (1.15f - 0.25f * i / (eje.size - 1)) / 2f)
                izq += SitioColonos.s(eje[i].x + nrm.x, eje[i].y + nrm.y); der += SitioColonos.s(eje[i].x - nrm.x, eje[i].y - nrm.y)
            }
            return Path().apply {
                moveTo(izq[0].x, izq[0].y)
                for (i in 1 until izq.size) { val a = izq[i - 1]; val b = izq[i]; cubicTo(lerpO(a, b, 0.4f).x, lerpO(a, b, 0.4f).y, lerpO(a, b, 0.6f).x, lerpO(a, b, 0.6f).y, b.x, b.y) }
                val r = der.reversed(); lineTo(r[0].x, r[0].y)
                for (i in 1 until r.size) { val a = r[i - 1]; val b = r[i]; cubicTo(lerpO(a, b, 0.4f).x, lerpO(a, b, 0.4f).y, lerpO(a, b, 0.6f).x, lerpO(a, b, 0.6f).y, b.x, b.y) }
                close()
            }
        }
        drawPath(borde(1.25f), p.por(lerp(tierra, C.NEGRA, 0.2f), arriba, 0f).copy(alpha = 0.28f))
        drawPath(borde(0.95f), p.por(lerp(tierra, C.CAL, 0.22f), arriba + 0.2f, 0f).copy(alpha = 0.5f))
        drawPath(borde(0.5f), p.por(lerp(tierra, C.CAL, 0.3f), arriba + 0.3f, 0f).copy(alpha = 0.3f))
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
            val pinta = v.pintaCerca(V3(0f, 1f, 0f), lerpO(tabla[0], tabla[2], 0.5f))
            drawPath(poligono(tabla.map { it + Offset(0f, 1.6f) }), Color.Black.copy(alpha = 0.28f))
            drawPath(poligono(tabla), pinta(lerp(C.TABLA, C.TIERRA, 0.3f)))
            drawLine(pinta(lerp(C.TABLA, C.PINO, 0.3f)), tabla[0], tabla[1], 0.8f)
            drawLine(pinta(lerp(C.TABLA_OSC, C.TIERRA, 0.2f)).copy(alpha = 0.7f), lerpO(tabla[0], tabla[3], 0.5f), lerpO(tabla[1], tabla[2], 0.5f), 0.5f)
            drawPath(poligono(lerpO(tabla[2], tabla[1], 0.1f), tabla[2], lerpO(tabla[2], tabla[3], 0.25f)), pinta(lerp(C.TIERRA, C.NEGRA, 0.2f)).copy(alpha = 0.6f))   // el barro encima
        }
    }

    /** Las sombras de lo cercano en una capa: el escalón, la leña, la silla, la cubeta, el costal, la escoba y el bulto del día. */
    private fun DrawScope.sombras(v: VistaColonos) {
        if (v.encierro || v.sol.luna && v.r.fuerza < 0.1f) return
        val sol = v.sol
        val cajas = buildList {
            add(caja(0.4f, 0.24f, 0.95f, 0.48f, 0.24f))
            add(caja(1.45f, 0.38f, 0.34f, 0.34f, 0.36f))
            add(caja(1.95f, 0.3f, 0.7f, 0.45f, 0.4f))
            add(caja(2.0f, 0.9f, 0.45f, 0.45f, 0.85f))
        }
        val costal = alSuelo(304f, 263f)
        capaSombra(v.r, (1f - v.sombraEn(Offset(200f, 255f))).coerceIn(0f, 1f) * 0.85f) { c ->
            clipPath(Path().apply { addRect(androidx.compose.ui.geometry.Rect(0f, 195f, 400f, ALTO + 5f)) }) {
                for (cj in cajas) sombra(LuzColonos.sombraDeCaja(cj, sol), c)
                sombra(LuzColonos.sombraDeCaja(Caja(costal.x, costal.y, 0.36f, 0.3f, 0.28f, 20f, 0f), sol), c)
                val esc = mundo(0.9f, 0.3f); sombra(LuzColonos.sombraDePalo(esc.x, esc.y, 1.3f, 0.06f, sol), c)
                if (Senal.SACO_DE_SAL in v.senales || Senal.CAJA_EN_EL_ESCALON in v.senales) { val b = alSuelo(BULTO_DEL_DIA.x, BULTO_DEL_DIA.y); sombra(LuzColonos.sombraDeCaja(Caja(b.x, b.y, 0.4f, 0.3f, 0.35f, 20f, 0f), sol), c) }
            }
        }
    }

    /** Una caja pegada a la pared: [t] y [o] su centro, [ancho] a lo largo de la pared, [fondo] hacia fuera, [alto]. */
    private fun caja(t: Float, o: Float, ancho: Float, fondo: Float, alto: Float): Caja { val w = mundo(t, o); return Caja(w.x, w.y, ancho, fondo, alto, 23f, 0f) }

    /** La pared de láminas, de la puerta a la esquina, cortada por el borde; con la sombra del alero si le da el sol. */
    private fun DrawScope.pared(v: VistaColonos) {
        val cuatro = listOf(q(-1.8f, ALERO, 0f), q(ESQUINA, ALERO, 0f), q(ESQUINA, 0f, 0f), q(-1.8f, 0f, 0f))
        val pinta = v.pintaCerca(NORMAL, q(1.1f, 1f, 0.05f))
        val az = SitioColonos.fijo("pared de Ruth")
        lamina(cuatro, pinta, 40f, az, 5, lerp(C.LAMINA, C.TABLA, 0.15f))
        // Un paño con pintura vieja (el azul de otra casa) entre la puerta y la esquina.
        drawPath(poligono(q(0.95f, 1.9f, 0.005f), q(1.35f, 1.86f, 0.005f), q(1.35f, 0.5f, 0.005f), q(0.95f, 0.55f, 0.005f)), pinta(lerp(C.AZUL, C.LAMINA, 0.45f)).copy(alpha = 0.55f))
        // La arista de la esquina, con su luz o su sombra.
        drawLine(pinta(lerp(C.LAMINA, Color.White, 0.35f)), q(ESQUINA, ALERO, 0f), q(ESQUINA, 0f, 0f), 1.2f)
        // La escarcha en las láminas, las mañanas de invierno.
        val mes = v.m.ficha.dia.substring(5, 7).toInt()
        if (mes in listOf(12, 1, 2) && v.m.hora < 9.5 && v.m.hora > 5.5) drawPath(poligono(cuatro), Brush.verticalGradient(listOf(Color.Transparent, C.NIEVE.copy(alpha = 0.22f)), cuatro[0].y, cuatro[3].y))
        // La sombra del alero en la pared: baja con el sol alto de frente.
        val s = v.sol.mundo; val h = s.x * N.x + s.z * N.y
        if (!v.sol.luna && h > 0.05f && v.r.fuerza > 0.05f) {
            val baja = (VUELO * s.y / h).coerceIn(0.05f, 1.9f); val corre = VUELO * (s.x * U.x + s.z * U.y) / h
            val sombra = poligono(q(-1.8f, ALERO, 0f), q(ESQUINA, ALERO, 0f), q((ESQUINA - corre).coerceAtMost(ESQUINA), ALERO - baja, 0f), q(-1.8f - corre, ALERO - baja, 0f))
            drawPath(sombra, lerp(v.r.color, C.SOMBRA, 0.35f).copy(alpha = 0.5f * v.r.fuerza * (1f - v.sombraEn(q(1f, 1.5f)))))
        }
    }

    /** La puerta: el marco de tablas y la hoja según [HorasColonos.puerta]; con la luz de dentro de noche; el trapo negro del luto. */
    private fun DrawScope.puerta(v: VistaColonos) {
        val estado = HorasColonos.puerta(v.m)
        val pinta = v.pintaCerca(NORMAL, q(0.45f, 1f))
        val hueco = listOf(q(PUERTA0, 1.98f), q(PUERTA1, 1.98f), q(PUERTA1, 0.24f), q(PUERTA0, 0.24f))
        val dentro = HorasColonos.luzDeDentro(v.m) * v.noche
        // Dentro, en penumbra cálida (no un agujero negro): más oscuro arriba; de día, la luz de fuera entra por el suelo.
        val hondo = lerp(lerp(Color(0xFF17120F), C.TABLA_OSC, 0.22f), C.LUMBRE, 0.5f * dentro)
        drawPath(poligono(hueco), Brush.verticalGradient(listOf(lerp(hondo, Color.Black, 0.3f), hondo, lerp(hondo, C.TABLA, 0.18f * (1f - v.noche))), hueco[0].y, hueco[3].y))
        if (v.noche < 0.6f) {
            val umbral = listOf(lerpO(hueco[3], hueco[2], 0.15f), hueco[2], lerpO(hueco[2], hueco[1], 0.12f), lerpO(lerpO(hueco[3], hueco[0], 0.08f), lerpO(hueco[2], hueco[1], 0.08f), 0.45f))
            drawPath(poligono(umbral), lerp(v.l.bajo, C.TIERRA, 0.5f).copy(alpha = 0.22f * (1f - v.noche)))
        }
        when (estado) {
            Puerta.ENTORNADA, Puerta.DESPEJADA -> {
                // La hoja abierta hacia dentro: se ve de canto, pegada al marco de la izquierda.
                val abre = if (estado == Puerta.DESPEJADA) 0.75f else 0.4f
                val hoja = listOf(q(PUERTA0, 1.96f), lerpO(q(PUERTA0, 1.96f, -0.55f), q(PUERTA1, 1.96f, -0.55f), 1f - abre), lerpO(q(PUERTA0, 0.26f, -0.55f), q(PUERTA1, 0.26f, -0.55f), 1f - abre), q(PUERTA0, 0.26f))
                drawPath(poligono(hoja), lerp(pinta(C.TABLA_OSC), C.LUMBRE, 0.35f * dentro))
                if (dentro > 0.02f) resplandor(lerpO(hueco[0], hueco[2], 0.6f), 40f, 0.45f * dentro, C.LUMBRE)
            }
            Puerta.CERRADA, Puerta.TRANCADA -> {
                drawPath(poligono(hueco), pinta(C.TABLA))
                for (i in 1..4) drawLine(pinta(C.TABLA_OSC), lerpO(hueco[0], hueco[1], i / 5f), lerpO(hueco[3], hueco[2], i / 5f), 0.8f)
                for (y in listOf(0.55f, 1.6f)) drawLine(pinta(C.TABLA_OSC), q(PUERTA0, y), q(PUERTA1, y), 2.2f)
                drawCircle(pinta(C.LAMINA_OSC), 1.6f, q(PUERTA1 - 0.1f, 1.05f, 0.02f))
                if (estado == Puerta.TRANCADA) {
                    drawLine(pinta(lerp(C.TABLA, C.PINO, 0.4f)), q(PUERTA0 - 0.1f, 1.1f, 0.06f), q(PUERTA1 + 0.12f, 1.0f, 0.06f), 5f, StrokeCap.Round)
                    for (t in listOf(PUERTA0 - 0.06f, PUERTA1 + 0.08f)) drawRect(pinta(C.LAMINA_OSC), q(t, 1.15f, 0.04f) + Offset(-1.5f, 0f), Size(3f, 6f))
                }
            }
        }
        // El marco de tablas.
        for ((a, b) in listOf(hueco[0] to hueco[3], hueco[1] to hueco[2], hueco[0] to hueco[1])) drawLine(pinta(lerp(C.TABLA, C.PINO, 0.2f)), a, b, 3.2f)
        if (Senal.TRAPO_NEGRO in v.senales) {
            val a = q(PUERTA1 + 0.04f, 1.95f, 0.03f)
            drawPath(poligono(a, a + Offset(5f, 1f), a + Offset(4f, 26f), a + Offset(1f, 30f), a + Offset(-1f, 22f)), pinta(Color(0xFF1C1A1C)))
        }
    }

    /** El alero visto desde abajo, su filo ondulado, las piedras de encima, el alambre, el canal y su bajante, y lo colgado. */
    private fun DrawScope.alero(v: VistaColonos) {
        val pinta = v.pintaCerca(V3(0f, -1f, 0f), q(0.5f, ALERO, 0.25f))
        val bajo = listOf(q(-1.8f, ALERO, 0f), q(ESQUINA + 0.1f, ALERO, 0f), q(ESQUINA + 0.1f, ALERO + 0.1f, VUELO), q(-1.8f, ALERO + 0.1f, VUELO))
        drawPath(poligono(bajo), pinta(lerp(C.LAMINA_OSC, C.NEGRA, 0.25f)))
        // Las vigas que asoman por debajo.
        for (i in 0 until 7) { val t = -1.6f + i * 0.5f; drawLine(pinta(C.TABLA_OSC), q(t, ALERO, 0f), q(t, ALERO + 0.08f, VUELO - 0.05f), 2.6f) }
        // El filo de la lámina, ondulado, y lo que se ve de encima: las piedras y el alambre.
        val filo = (0..40).map { i -> val t = -1.8f + (ESQUINA + 1.9f) * i / 40f; q(t, ALERO + 0.1f + (if (i % 2 == 0) 0.025f else 0f), VUELO) }
        drawPath(PiezasColonos.linea(filo), pinta(lerp(C.LAMINA, Color.White, 0.2f)), style = Stroke(1.6f))
        val arriba = v.pintaCerca(V3(0f, 1f, -0.2f), q(0.5f, ALERO + 0.2f, 0.3f))
        for ((t, r) in listOf(-0.9f to 7f, 0.35f to 9f, 1.25f to 6f)) { val c = q(t, ALERO + 0.18f, VUELO - 0.08f); drawOval(arriba(C.PIEDRA), c + Offset(-r, -r * 0.6f), Size(r * 2f, r * 0.9f)) }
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
        if (v.nieve > 0.15f) drawPath(poligono(tapa.map { it + Offset(0f, -2f * v.nieve) }), arriba(C.NIEVE).copy(alpha = (0.4f + 0.6f * v.nieve).coerceAtMost(1f)))
    }

    /** Lo de la puerta: botas, escoba, cubeta, leña, silla, piedra de clavos, costal, lata; y las señales de hoy. */
    private fun DrawScope.cosas(v: VistaColonos) {
        if (!v.encierro) {
            lenaDeSauce(v)
            silla(v)
            cubeta(v)
            escoba(v)
            if (HorasColonos.botas(v.m)) botas(v)
            if (ObjetosColonos.elCuadroPinta(v.m, "lata")) lata(v)
            piedraDeClavos(v)
            costal(v)
        }
        senalesDeLaPuerta(v)
    }

    private fun DrawScope.lenaDeSauce(v: VistaColonos) {
        val pinta = v.pintaCerca(V3(-0.3f, 0.6f, -0.7f), q(1.95f, 0.2f, 0.3f)); val az = SitioColonos.fijo("leña")
        for (i in 0 until 9) {
            val fila = i / 3; val t0 = 1.62f + (i % 3) * 0.04f; val o = 0.12f + 0.16f * (i % 3); val y = 0.06f + 0.11f * fila
            val a = q(t0, y, o); val b = q(t0 + 0.65f + az.entre(-0.08f, 0.08f), y + az.entre(-0.02f, 0.03f), o)
            drawLine(pinta(lerp(C.TABLA, C.SAUCE, 0.2f)), a, b, 0.11f * k(t0, o), StrokeCap.Round)
            drawCircle(pinta(lerp(C.PINO, C.CAL, 0.25f)), 0.045f * k(t0 + 0.65f, o), b)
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
        val manta = lerp(C.LADRILLO, C.TABLA, 0.35f)
        drawPath(poligono(asiento + Offset(0.02f * kk, -0.53f * kk), asiento + Offset(0.2f * kk, -0.55f * kk), asiento + Offset(0.22f * kk, -0.12f * kk), asiento + Offset(0.12f * kk, -0.06f * kk), asiento + Offset(0.03f * kk, -0.14f * kk)), pinta(manta))
        drawLine(lado(lerp(manta, C.NEGRA, 0.4f)), asiento + Offset(0.12f * kk, -0.5f * kk), asiento + Offset(0.14f * kk, -0.1f * kk), 0.02f * kk)
    }

    /** La cubeta bajo el bajante (con lluvia, rebosando). */
    private fun DrawScope.cubeta(v: VistaColonos) {
        val pie = q(1.45f, 0f, 0.38f); val kk = k(1.45f, 0.38f); val pinta = v.pintaCerca(V3(-0.3f, 0f, -0.95f), pie)
        val w = 0.34f * kk; val h = 0.32f * kk
        drawPath(poligono(pie + Offset(-w / 2f, -h), pie + Offset(w / 2f, -h), pie + Offset(w * 0.4f, 0f), pie + Offset(-w * 0.4f, 0f)), Brush.horizontalGradient(listOf(pinta(C.LAMINA_OSC), pinta(lerp(C.LAMINA, Color.White, 0.2f)), pinta(C.LAMINA)), pie.x - w / 2f, pie.x + w / 2f))
        val llueve = v.clima == io.github.ruddy2003.vestigium.vidas.Clima.LLUVIA || v.clima == io.github.ruddy2003.vestigium.vidas.Clima.TORMENTA
        drawOval(if (llueve) lerp(v.l.medio, Color.White, 0.2f) else pinta(C.LAMINA_OSC), Offset(pie.x - w / 2f, pie.y - h - 0.05f * kk), Size(w, 0.1f * kk))
        drawLine(pinta(C.NEGRA), pie + Offset(-w / 2f, -h), pie + Offset(0f, -h - 0.15f * kk), 0.5f)
    }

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
        val f = c + Offset(0.34f * kk, 0f)
        drawRect(p.por(lerp(C.CAL, C.AZUL, 0.15f), 0.2f, 0f).copy(alpha = 0.7f), f + Offset(-0.05f * kk, -0.16f * kk), Size(0.1f * kk, 0.16f * kk))
        drawLine(Color.White.copy(alpha = 0.5f), f + Offset(-0.03f * kk, -0.14f * kk), f + Offset(-0.03f * kk, -0.03f * kk), 0.8f)
        for (i in 0 until 4) drawLine(p.por(C.LAMINA_OSC, 0f, 0f), f + Offset((-0.03f + 0.02f * i) * kk, -0.05f * kk), f + Offset((-0.02f + 0.02f * i) * kk, -0.19f * kk), 0.6f)
    }

    /** El costal recostado en el primer palo de la cerca. */
    private fun DrawScope.costal(v: VistaColonos) {
        val c = Offset(304f, 264f); val w = alSuelo(c.x, c.y); val kk = SitioColonos.k(w.x, w.y) * 0.72f; val p = v.pincelEn(c)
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
        ObjetosColonos.grande(v.m, v.pincelEn(APOYO_GRANDE, lumbre * 0.6f), APOYO_GRANDE, APOYO_ARRIBA, k(1.02f, 0.2f) / 48f)?.let { it.pintar(this) }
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
