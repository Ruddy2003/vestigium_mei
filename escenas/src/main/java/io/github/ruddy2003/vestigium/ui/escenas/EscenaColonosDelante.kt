package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraColonos.p
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ALTO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.capaSombra
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.sombra
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Semilla

/**
 * El primer plano (ronda de exteriores): **oscuro y cálido, con pocas cosas grandes**. El patio de tierra pisada de Ruth, en lo alto del
 * altillo, con su borde contra la plaza; a la izquierda, su casa: la pared en sombra, **el poste del alero**, que enmarca,
 * y **el alero** arriba (de donde cuelga la banderita); abajo a la izquierda, **el escalón** de tablón (con el objeto del
 * día, entre el poste y el bidón, y el mirador del gato en su punta: [CasaColonos]) y **el bidón del agua**; a la
 * derecha, **la leña** de sauce. En medio, despejado, el suelo del gato. En el encierro, el patio es nieve pisada desde
 * donde sale el pasillo a pala ([NieveColonos]), con el canto del altillo nevado y la leña bajo su capa de nieve.
 */
internal object DelanteColonos {
    private val C = ColorColonos

    /**
     * La tierra pisada del patio: parda y más oscura que la roja de la plaza (es otra tierra, apisonada y con ceniza); lo
     * que la hace el plano más oscuro del cuadro es **la sombra de verdad** del tejadillo y de la casa ([sombras]).
     */
    private val PATIO = lerp(lerp(C.TIERRA, C.OXIDO, 0.3f), C.NEGRA, 0.48f)
    private val MADERA = lerp(C.TABLA, C.NEGRA, 0.42f)

    /** El borde del patio en el lienzo (donde baja el altillo a la plaza): un poco irregular. */
    fun borde(x: Float): Float = p(0f, 0f, CamaraColonos.BORDE).y + 2.2f * kotlin.math.sin(x * 0.07f) + 1.4f * kotlin.math.sin(x * 0.19f + 1f)

    private fun formaDelPatio(): Path = Path().apply {
        moveTo(-4f, borde(-4f)); var x = -4f
        while (x <= ANCHO + 4f) { lineTo(x, borde(x)); x += 6f }
        lineTo(ANCHO + 4f, ALTO + 4f); lineTo(-4f, ALTO + 4f); close()
    }

    fun DrawScope.delante(v: MiradaColonos) {
        patio(v)
        sombras(v)
        bidon(v)
        lena(v)
        escalon(v)
        casa(v)
        with(SenalesPlazaColonos) { puerta(v); enLaPuerta(v) }
        objeto(v)
    }

    /**
     * El objeto del día: el chico, en el tablón; el grande, de pie en él y recostado en el poste ([CasaColonos]). De noche
     * (fuera del asedio), la luz de dentro o de la fogata le cae un poco más que al tablón, lo justo para que se lea.
     */
    private fun DrawScope.objeto(v: MiradaColonos) {
        if (!ObjetosColonos.sale(v.m)) return
        val chico = CasaColonos.SOPORTE_CHICO; val grande = CasaColonos.APOYO_GRANDE
        fun pincel(en: Offset) = pincelDelTablon(v, en).let { if (v.noche > 0.05f && !v.asedio) it.con(maxOf(it.calida, 0.85f * v.noche)) else it }
        with(ObjetosColonos) { sobreElSoporte(v.m, pincel(chico), chico, ESCALA_CHICO) }
        ObjetosColonos.grande(v.m, pincel(grande), grande, CasaColonos.APOYO_ARRIBA, ObjetosColonos.ESCALA_GRANDE)?.let { it.pintar(this) }
    }

    /**
     * La luz en el tablón: la del sol (o, en la sombra de la casa, sin él) y, de noche, la lumbre que llega de la fogata.
     * De noche, lo del escalón **se lee siempre** **[Diseño propio]**: le llega, por lo menos, un poco de la luz de dentro
     * (el farol de la cocina, por la puerta o por sus rendijas), más si la puerta está abierta con la luz encendida, y la
     * de la fogata se le suma; en el asedio, ni una luz: solo la del cielo, fría.
     */
    internal fun pincelDelTablon(v: MiradaColonos, en: Offset): io.github.ruddy2003.vestigium.ui.escenas.paisaje.Pincel {
        val w = CasaColonos.enElTablon(en)
        val sombra = v.tarde && w.y < CamaraColonos.sombraDeLaCasa(w.x, w.z, v.sol)
        val r = v.r
        val base = if (!sombra) v.p else io.github.ruddy2003.vestigium.ui.escenas.paisaje.Pincel(v.l, io.github.ruddy2003.vestigium.ui.escenas.paisaje.Rayo(r.dia, r.lat, r.cot, r.tan, r.ax, r.ay, r.fuerza * 0.1f, r.color, r.contraste * 0.45f), 0f, v.p.lumbre)
        val lumbre = (v.lumbreEn(w.x, w.z) * 0.6f).coerceIn(0f, 1f)
        if (v.noche > 0.05f && v.asedio) return io.github.ruddy2003.vestigium.ui.escenas.paisaje.Pincel(base.l, base.r, (0.32f * v.noche).coerceIn(0f, 1f), CIELO_DE_NOCHE)
        val dentro = if (v.noche > 0.05f) v.noche * (0.46f + 0.2f * HorasColonos.luzDeDentro(v.m)) else 0f
        val calor = maxOf(lumbre, dentro) + 0.4f * minOf(lumbre, dentro)
        return if (calor > 0.01f) base.con(calor) else base
    }

    /** La luz del cielo de noche en el asedio, sin fuego ni farol: fría y poca. */
    private val CIELO_DE_NOCHE = Color(0xFFB4C0D8)

    // ---------------------------------------------------------------- El patio

    private fun DrawScope.patio(v: MiradaColonos) {
        val arriba = V3(0f, 1f, 0f)
        // En el encierro, nieve pisada y sucia (el lomo del canto, en [bancos]; el pasillo, en [NieveColonos]).
        val tierra = lerp(PATIO, C.NIEVE, if (v.encierro) 0.5f else v.nieve * 0.9f)
        val luz = v.cara(tierra, arriba); val honda = lerp(v.cara(lerp(tierra, C.NEGRA, 0.25f), arriba), luz, 0.3f)
        val forma = formaDelPatio()
        drawPath(forma, Brush.verticalGradient(0f to luz, 0.6f to luz, 1f to honda, startY = 236f, endY = ALTO))
        // El canto del altillo: una raya clara donde da el sol y la oscuridad de lo que baja.
        val canto = Path().apply { moveTo(-4f, borde(-4f)); var x = -4f; while (x <= ANCHO + 4f) { lineTo(x, borde(x)); x += 6f } }
        drawPath(canto, lerp(luz, Color.White, 0.18f).copy(alpha = 0.55f * v.dia), style = androidx.compose.ui.graphics.drawscope.Stroke(1.2f))
        // Piedras del bordo y matas secas en el canto; marcas de pisadas en la tierra.
        val az = Azar(Semilla.de("colonos", "patio"))
        val piedra = v.cara(C.PIEDRA, V3(0f, 0.6f, -0.8f)); val mata = v.cara(lerp(C.HIERBA, C.ESPIGA, 0.3f), V3(0f, 0.6f, -0.8f))
        repeat(16) {
            val x = az.entre(150f, ANCHO - 10f); val y = borde(x) + az.entre(0f, 2f)
            if (az.real() < 0.5f) { val w = az.entre(4f, 9f); drawOval(piedra, Offset(x - w / 2f, y - w * 0.3f), Size(w, w * 0.55f)); drawOval(lerp(piedra, C.NEGRA, 0.4f), Offset(x - w / 2f, y), Size(w, w * 0.25f)) }
            else repeat(5) { drawLine(mata, Offset(x, y + 1f), Offset(x + az.entre(-4f, 4f), y - az.entre(3f, 8f)), 0.8f) }
        }
        repeat(18) { mancha(Offset(az.entre(130f, ANCHO), az.entre(232f, ALTO)), az.entre(8f, 18f), az.entre(1.5f, 3f), if (az.real() > 0.5f) lerp(luz, Color.White, 0.08f) else honda, 0.4f) }
        if (v.encierro) bancos(v)
    }

    /** El lomo de nieve del canto del altillo, en el encierro (la leña nevada, a la derecha, va con la leña: [lena]). */
    private fun DrawScope.bancos(v: MiradaColonos) {
        val lomo = lerp(ClaroColonos.luzDelSuelo(v), v.caraEnSombra(C.NIEVE, V3(0f, 1f, 0f)), 0.2f); val cara = v.caraEnSombra(C.NIEVE, V3(0f, 0.3f, -1f))
        // El lomo del canto del altillo: liso, con la luz arriba y su cara hacia quien mira en la sombra del alero.
        val canto = Path().apply {
            moveTo(-4f, borde(-4f) + 3f); var x = -4f
            while (x <= ANCHO + 4f) { lineTo(x, borde(x) - 3.5f - 2.5f * kotlin.math.sin(x * 0.03f + 0.6f)); x += 6f }
            lineTo(ANCHO + 4f, borde(ANCHO) + 6f); x = ANCHO + 4f
            while (x >= -4f) { lineTo(x, borde(x) + 5f); x -= 6f }
            close()
        }
        // Cortado donde sale el pasillo a la plaza ([NieveColonos.BOCA]): cada cabo, con la cara de la pala en sombra.
        val (b0, b1) = NieveColonos.BOCA
        clipPath(Path().apply { addRect(Rect(-10f, 200f, b0, ALTO + 10f)); addRect(Rect(b1, 200f, ANCHO + 10f, ALTO + 10f)) }) {
            drawPath(canto, Brush.verticalGradient(0f to lerp(lomo, Color.White, 0.06f), 0.45f to lomo, 1f to lerp(lomo, cara, 0.7f), startY = 222f, endY = 240f))
        }
        for ((x, d) in listOf(b0 to 1f, b1 to -1f)) drawPath(poligono(Offset(x, borde(x) - 6.5f), Offset(x + d * 3f, borde(x) - 7f), Offset(x + d * 3f, borde(x) + 5f), Offset(x, borde(x) + 5f)), lerp(lomo, cara, 0.8f))
    }

    /**
     * La capa de sombras del patio: **la del tejadillo y la casa de Ruth** (al mediodía cubre la franja de abajo, con su
     * borde donde empieza el sol; por la tarde, el patio entero), y la del bidón, el escalón, el poste y la leña. Encima,
     * fuera de la capa, el filo claro del borde de la sombra.
     */
    private fun DrawScope.sombras(v: MiradaColonos) {
        val linea = if (v.tarde) CamaraColonos.lineaDeLaSombra(v.sol) { 0f } else null
        val puntos = linea?.map { q -> p(q.x, 0f, q.y.coerceAtMost(CamaraColonos.BORDE + 0.05f)) }
        capaSombra(v.r) { c ->
            if (puntos != null) sombra(poligono(puntos + listOf(Offset(puntos.last().x, ALTO + 40f), Offset(puntos.first().x, ALTO + 40f))), c)
            if (v.sol.luna) return@capaSombra
            // Lo de pie tiende su sombra con el sol: hacia donde no está, más larga cuanto más bajo.
            val d = v.sol.dir; val y = d.y.coerceAtLeast(0.15f)
            fun corre(alto: Float) = Offset((-d.x / y * alto).coerceIn(-90f, 90f), (-d.z / y * alto * 0.35f).coerceIn(-30f, 30f))
            val pie = Offset(BIDON_X, BIDON_BASE)
            drawPath(poligono(pie + Offset(-BIDON_R, 0f), pie + Offset(BIDON_R, 0f), pie + Offset(BIDON_R, 0f) + corre(BIDON_ALTO), pie + Offset(-BIDON_R, 0f) + corre(BIDON_ALTO)), c)
            drawOval(c, Rect(pie.x - BIDON_R - 2f, pie.y - 5f, pie.x + BIDON_R + 2f, pie.y + 5f))
            drawPath(poligono(Offset(-4f, 262f), Offset(170f, 265f), Offset(170f, 267f) + corre(16f), Offset(-4f, 264f) + corre(16f)), c)
            drawPath(poligono(Offset(18f, 256f), Offset(33f, 256f), Offset(33f, 256f) + corre(150f), Offset(18f, 256f) + corre(150f)), c)
            drawPath(poligono(Offset(296f, 279f), Offset(ANCHO + 4f, 279f), Offset(ANCHO + 4f, 279f) + corre(46f), Offset(296f, 279f) + corre(46f)), c)
        }
        // El filo claro donde empieza el sol, al borde de la sombra del tejadillo.
        if (puntos != null && v.sol.fuerza > 0.1f) {
            val filo = lerp(v.l.solColor, Color.White, 0.4f).copy(alpha = (0.4f * v.sol.fuerza).coerceIn(0f, 1f))
            val borde = p(0f, 0f, CamaraColonos.BORDE).y + 3f
            for ((a, b) in puntos.zipWithNext()) if (a.y > borde && b.y > borde && a.y < ALTO && b.y < ALTO) drawLine(filo, a, b, 1.6f)
        }
    }

    // ---------------------------------------------------------------- Lo grande

    /** El bidón: dónde pisa (el centro de su base), su radio y su alto en el lienzo. */
    private const val BIDON_X = 108f
    private const val BIDON_BASE = 248f
    private const val BIDON_R = 23f
    private const val BIDON_ALTO = 58f

    /**
     * El bidón del agua de lluvia, de lámina vieja: **un cilindro** con su lado de luz hacia el sol (o hacia la lumbre), su
     * lado de sombra y su reflejo de la tierra abajo; **dos aros** que sobresalen, cada uno con su canto de luz arriba y su
     * sombra debajo; **la boca**, con el borde encendido y el agua oscura que refleja el cielo; y el óxido que chorrea.
     */
    private fun DrawScope.bidon(v: MiradaColonos) {
        val x0 = BIDON_X - BIDON_R; val x1 = BIDON_X + BIDON_R; val base = BIDON_BASE; val alto = BIDON_ALTO; val elipse = 6f
        val tinte = lerp(lerp(C.AZUL, C.LAMINA, 0.45f), C.NEGRA, 0.2f)
        val lumbre = v.lumbreEn(-0.9f, 2.6f) * 0.6f
        val lado = if (v.sol.luna || v.sol.fuerza < 0.05f) 1f else if (v.sol.dir.x >= 0f) 1f else -1f
        val claro = v.cara(tinte, V3(0.75f * lado, 0.2f, -0.65f), calida = lumbre); val medio = v.cara(tinte, V3(0f, 0f, -1f), calida = lumbre)
        val oscuro = lerp(v.cara(tinte, V3(-0.85f * lado, 0f, -0.5f), calida = lumbre), C.NEGRA, 0.15f)
        val rebote = lerp(oscuro, v.cara(PATIO, V3(0f, 1f, 0f)), 0.25f)
        val cuerpo = Path().apply {
            moveTo(x0, base - alto); lineTo(x1, base - alto); lineTo(x1, base)
            cubicTo(x1, base + elipse * 0.9f, x0, base + elipse * 0.9f, x0, base); close()
        }
        val tonos = if (lado > 0f) listOf(0f to rebote, 0.18f to oscuro, 0.5f to medio, 0.78f to claro, 0.92f to lerp(claro, Color.White, 0.08f), 1f to medio)
        else listOf(0f to medio, 0.08f to lerp(claro, Color.White, 0.08f), 0.22f to claro, 0.5f to medio, 0.82f to oscuro, 1f to rebote)
        drawPath(cuerpo, Brush.horizontalGradient(*tonos.toTypedArray(), startX = x0, endX = x1))
        // El óxido que chorrea del aro de arriba.
        drawPath(poligono(Offset(BIDON_X - 8f, base - alto * 0.66f), Offset(BIDON_X - 2f, base - alto * 0.66f), Offset(BIDON_X - 3f, base - alto * 0.2f), Offset(BIDON_X - 7f, base - alto * 0.28f)), lerp(medio, C.OXIDO, 0.55f))
        // Los aros: una banda que sobresale, con luz arriba y su sombra debajo.
        for (f in listOf(0.26f, 0.7f)) {
            val y = base - alto * f
            val aro = Path().apply { moveTo(x0 - 1f, y - 2f); cubicTo(x0 - 1f, y + elipse * 0.8f - 2f, x1 + 1f, y + elipse * 0.8f - 2f, x1 + 1f, y - 2f); lineTo(x1 + 1f, y + 1.5f); cubicTo(x1 + 1f, y + elipse * 0.8f + 1.5f, x0 - 1f, y + elipse * 0.8f + 1.5f, x0 - 1f, y + 1.5f); close() }
            drawPath(aro, Brush.horizontalGradient(*tonos.map { (t, c) -> t to lerp(c, C.NEGRA, 0.12f) }.toTypedArray(), startX = x0, endX = x1))
            drawPath(Path().apply { moveTo(x0, y - 2f); cubicTo(x0, y + elipse * 0.8f - 2f, x1, y + elipse * 0.8f - 2f, x1, y - 2f) }, lerp(claro, Color.White, 0.18f).copy(alpha = 0.7f), style = Stroke(0.8f))
            drawPath(Path().apply { moveTo(x0, y + 2.2f); cubicTo(x0, y + elipse * 0.8f + 2.2f, x1, y + elipse * 0.8f + 2.2f, x1, y + 2.2f) }, lerp(oscuro, C.NEGRA, 0.35f).copy(alpha = 0.7f), style = Stroke(1f))
        }
        // La boca: el borde de lámina con su canto de luz, y el agua oscura con el cielo reflejado.
        drawOval(v.cara(tinte, V3(0f, 1f, 0f), calida = lumbre), Offset(x0 - 1f, base - alto - elipse), Size(x1 - x0 + 2f, elipse * 2f))
        drawOval(lerp(v.l.tono(Color(0xFF1C2228)), v.l.alto, 0.3f), Offset(x0 + 2.5f, base - alto - elipse + 2f), Size(x1 - x0 - 5f, elipse * 2f - 3.5f))
        drawPath(Path().apply { moveTo(x0 - 1f, base - alto); cubicTo(x0 - 1f, base - alto + elipse * 0.95f, x1 + 1f, base - alto + elipse * 0.95f, x1 + 1f, base - alto) }, lerp(claro, Color.White, 0.3f).copy(alpha = 0.85f), style = Stroke(1.1f))
    }

    /**
     * La leña de sauce apilada a la derecha, contra el bordo: tres hileras de troncos que enseñan la punta (el corte claro con
     * su corazón más oscuro) y, encima, una lámina vieja que la tapa de la lluvia.
     */
    private fun DrawScope.lena(v: MiradaColonos) {
        val az = Azar(Semilla.de("colonos", "lena"))
        val corte = v.cara(lerp(lerp(C.PINO, C.TABLA, 0.7f), C.NEGRA, 0.18f), V3(-0.3f, 0.2f, -1f)); val corteOsc = lerp(corte, C.NEGRA, 0.4f)
        val corteza = v.cara(lerp(C.TABLA, C.NEGRA, 0.45f), V3(0f, 0.3f, -1f))
        val x0 = 300f; val base = 276f; val r = 7.2f
        // El fondo de la pila, en sombra, para que no se vea a través (en el encierro, solo lo que deja ver la nieve).
        val tope = if (v.encierro) 3f * r else 6f * r
        drawPath(poligono(Offset(x0 - 4f, base + 2f), Offset(ANCHO + 4f, base + 2f), Offset(ANCHO + 4f, base - tope - 4f), Offset(x0 + 2f, base - tope - 2f)), lerp(corteza, C.NEGRA, 0.4f))
        for (fila in 0 until (if (v.encierro) 2 else 3)) {
            val n = 6 - fila
            for (i in 0 until n) {
                val c = Offset(x0 + r + 1f + i * (2f * r + 0.6f) + fila * r + az.entre(-1f, 1f), base - r - fila * (1.75f * r) + az.entre(-0.8f, 0.8f))
                val rr = r * az.entre(0.85f, 1.1f)
                drawCircle(corteza, rr + 0.8f, c)
                drawCircle(corte, rr, c)
                drawCircle(corteOsc, rr * 0.45f, c + Offset(rr * 0.12f, rr * 0.1f))
            }
        }
        if (v.encierro) { capaDeNieve(v, x0, base, r); return }
        // La lámina de encima, con su canto encendido.
        val lamina = v.cara(lerp(C.LAMINA, C.OXIDO, 0.4f), V3(0f, 1f, -0.4f))
        drawPath(poligono(Offset(x0 + 8f, base - 5.6f * r), Offset(ANCHO + 4f, base - 5.9f * r), Offset(ANCHO + 4f, base - 5.2f * r), Offset(x0 + 6f, base - 5.0f * r)), lamina)
    }

    /**
     * En el encierro, la leña nevada: **la capa de nieve encima**, redonda, con su cara hacia quien mira y su borde que cuelga
     * sobre las testas; debajo, **la sombra de la capa** en los leños que asoman, un poco de nieve en cada hilera y, al
     * pie, la nieve echada del pasillo.
     */
    private fun DrawScope.capaDeNieve(v: MiradaColonos, x0: Float, base: Float, r: Float) {
        val arriba = V3(0f, 1f, 0f)
        val cima = lerp(ClaroColonos.luzDelSuelo(v), v.cara(C.NIEVE, arriba), 0.5f); val cara = v.cara(C.NIEVE, V3(-0.2f, 0.25f, -1f))
        val azul = lerp(v.caraEnSombra(C.NIEVE, V3(0f, -0.3f, -1f)), v.l.tono(CamaraColonos.SOMBRA), 0.35f); val blanco = v.l.tono(Color.White)
        // El borde de la capa: baja por la izquierda hasta el patio y cuelga en lóbulos redondos sobre la segunda hilera.
        val borde = listOf(Offset(x0 - 6f, base + 1f), Offset(x0 + 2f, base - 10f)) +
            (0..((ANCHO + 4f - x0 - 8f) / 3f).toInt()).map { i -> val x = x0 + 8f + i * 3f; Offset(x, base - 2.75f * r + 2.4f * kotlin.math.abs(kotlin.math.sin(x * 0.2f)) + 0.8f * kotlin.math.sin(x * 0.07f + 1f)) }
        // La sombra de la capa en las testas, justo debajo del borde.
        val colgado = borde.drop(1)
        drawPath(poligono(colgado + colgado.reversed().map { it + Offset(0f, 0.8f * r) }), lerp(azul, C.NEGRA, 0.35f).copy(alpha = 0.6f))
        val capa = Path().apply {
            moveTo(borde[0].x, borde[0].y)
            cubicTo(x0 - 2f, base - 22f, x0 + 6f, base - 6.2f * r, x0 + 30f, base - 6.6f * r)
            cubicTo(x0 + 50f, base - 6.9f * r, x0 + 70f, base - 6.3f * r, ANCHO + 4f, base - 6.5f * r)
            for (q in borde.reversed()) lineTo(q.x, q.y)
            close()
        }
        drawPath(capa, Brush.verticalGradient(0f to lerp(cima, blanco, 0.08f), 0.32f to cima, 0.72f to cara, 1f to lerp(cara, azul, 0.45f), startY = base - 6.9f * r, endY = base - 2.2f * r))
        // El canto del borde, con luz; la cara de la izquierda, la de la sombra si el sol viene de la derecha.
        drawPath(Path().apply { moveTo(borde[1].x, borde[1].y); for (q in borde.drop(2)) lineTo(q.x, q.y) }, lerp(cara, blanco, 0.25f).copy(alpha = 0.7f), style = Stroke(1f))
        if (!v.sol.luna && v.sol.dir.x > 0.05f) drawPath(capa, Brush.horizontalGradient(0f to azul.copy(alpha = 0.55f), 1f to azul.copy(alpha = 0f), startX = x0 - 6f, endX = x0 + 26f))
        // Un poco de nieve en la hilera de abajo y la nieve del pasillo, al pie.
        val az = Azar(Semilla.de("colonos", "lena-nieve"))
        for (i in 0 until 6) {
            if (az.entre(0f, 1f) < 0.35f) continue
            val c = Offset(x0 + r + 1f + i * (2f * r + 0.6f) + az.entre(-2f, 2f), base - 2f * r + 0.6f)
            drawOval(lerp(lerp(cima, cara, 0.5f), azul, 0.3f).copy(alpha = 0.85f), Rect(c.x - r * az.entre(0.3f, 0.6f), c.y - 1.1f, c.x + r * az.entre(0.2f, 0.5f), c.y + 0.5f))
        }
        val pie = Path().apply {
            moveTo(x0 - 8f, ALTO + 4f); lineTo(x0 - 8f, base + 2f); var x = x0 - 8f
            while (x < ANCHO + 4f) { x += 9f; lineTo(x, base - 0.5f + 2.5f * kotlin.math.sin(x * 0.21f)) }
            lineTo(ANCHO + 4f, ALTO + 4f); close()
        }
        drawPath(pie, Brush.verticalGradient(0f to cima, 1f to lerp(cara, azul, 0.3f), startY = base - 6f, endY = ALTO))
    }

    /** El escalón: un tablón largo y grueso sobre dos piedras, delante de la puerta, abajo a la izquierda. */
    private fun DrawScope.escalon(v: MiradaColonos) {
        val tabla = lerp(MADERA, C.PINO, 0.25f)
        val arriba = v.cara(tabla, V3(0f, 1f, 0f)); val frente = v.cara(tabla, V3(0f, 0f, -1f)); val lado = v.cara(tabla, V3(1f, 0f, 0f))
        val piedra = v.cara(C.PIEDRA, V3(0f, 0f, -1f))
        // Las dos piedras planas de debajo, anchas y bajas, con el hueco en sombra entre ellas.
        drawPath(poligono(Offset(-4f, 259f), Offset(170f, 262f), Offset(170f, 267f), Offset(-4f, 265f)), lerp(v.caraEnSombra(PATIO, V3(0f, 0f, -1f)), C.NEGRA, 0.45f))
        for (x in listOf(4f, 126f)) drawPath(poligono(listOf(Offset(x, 259f + x * 0.02f), Offset(x + 34f, 260f + x * 0.02f), Offset(x + 36f, 266f + x * 0.02f), Offset(x + 30f, 268f + x * 0.02f), Offset(x - 2f, 267f + x * 0.02f), Offset(x - 3f, 262f + x * 0.02f))), lerp(piedra, C.NEGRA, 0.25f))
        drawPath(poligono(Offset(-4f, 240f), Offset(162f, 247.5f), Offset(170f, 253.5f), Offset(-4f, 249f)), arriba)
        drawPath(poligono(Offset(-4f, 249f), Offset(170f, 253.5f), Offset(170f, 263.5f), Offset(-4f, 260f)), frente)
        drawPath(poligono(Offset(162f, 247.5f), Offset(170f, 253.5f), Offset(170f, 263.5f), Offset(162f, 257f)), lado)
        drawLine(lerp(arriba, Color.White, 0.12f), Offset(-4f, 249f), Offset(170f, 253.5f), 0.9f)
        drawLine(lerp(frente, C.NEGRA, 0.3f), Offset(-4f, 255f), Offset(170f, 258.5f), 0.6f)
    }

    /**
     * La casa de Ruth, a la izquierda: la pared de tablas en sombra, cortada por el borde; el poste del alero, que sube
     * hasta arriba y enmarca; el alero de lámina en lo alto, del que cuelga la banderita.
     */
    private fun DrawScope.casa(v: MiradaColonos) {
        val pared = v.caraEnSombra(MADERA, V3(1f, 0f, -0.3f))
        drawPath(poligono(Offset(-2f, 0f), Offset(18f, 0f), Offset(18f, 244f), Offset(-2f, 241f)), Brush.verticalGradient(0f to lerp(pared, C.NEGRA, 0.3f), 1f to pared, startY = 0f, endY = 244f))
        val az = Azar(Semilla.de("colonos", "pared"))
        var y = 10f
        while (y < 240f) { drawLine(lerp(pared, C.NEGRA, 0.35f), Offset(-2f, y), Offset(18f, y + 0.6f), 0.7f); y += az.entre(16f, 26f) }
        // El poste: su cara de delante y la de la derecha, con la luz del lado del sol.
        val poste = MADERA
        val delante = v.cara(poste, V3(0f, 0f, -1f)); val derecha = v.cara(poste, V3(1f, 0f, 0f))
        drawRect(delante, Offset(18f, 22f), Size(11f, 230f))
        drawRect(derecha, Offset(29f, 20f), Size(4.5f, 230f))
        drawLine(lerp(delante, C.NEGRA, 0.35f), Offset(18f, 22f), Offset(18f, 252f), 0.8f)
        drawRect(v.cara(C.PIEDRA, V3(0f, 0f, -1f)), Offset(15f, 250f), Size(22f, 8f))
        // El alero: el vuelo de lámina, oscuro por debajo, con su canto encendido.
        // El alero, más fino: el vuelo de lámina visto por debajo, con el rebote cálido del patio, sus vigas y su canto.
        val bajo = lerp(v.caraEnSombra(lerp(MADERA, C.TABLA, 0.35f), V3(0f, -1f, 0f)), v.cara(PATIO, V3(0f, 1f, 0f)), 0.2f)
        val alero = Path().apply { moveTo(-2f, -2f); lineTo(122f, -2f); lineTo(108f, 2f); cubicTo(76f, 11f, 40f, 20f, -2f, 30f); close() }
        drawPath(alero, Brush.linearGradient(listOf(lerp(bajo, C.NEGRA, 0.2f), bajo), Offset(0f, 0f), Offset(50f, 28f)))
        // Las vigas que asoman, y el canto de la lámina.
        for (i in 0..2) { val x = 14f + i * 34f; val y0 = 27f - i * 8.2f; drawLine(lerp(bajo, C.NEGRA, 0.3f), Offset(x, y0 - 2f), Offset(x - 10f, 0f), 2.2f) }
        val canto = Path().apply { moveTo(108f, 2f); cubicTo(76f, 11f, 40f, 20f, -2f, 30f) }
        drawPath(canto, v.cara(lerp(C.LAMINA, C.OXIDO, 0.35f), V3(0f, 0.4f, -1f)), style = androidx.compose.ui.graphics.drawscope.Stroke(3.2f))
        drawPath(canto, lerp(v.l.tono(Color(0xFFFFF0D0)), Color.Transparent, 1f - 0.4f * v.dia), style = androidx.compose.ui.graphics.drawscope.Stroke(0.8f))
    }
}
