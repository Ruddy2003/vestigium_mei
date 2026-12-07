package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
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
 * El primer plano (S21): **oscuro y cálido, con pocas cosas grandes**. El patio de tierra pisada de Ruth, en lo alto del
 * altillo, con su borde contra la plaza; a la izquierda, su casa: la pared en sombra, **el poste del alero**, que enmarca,
 * y **el alero** arriba (de donde cuelga la banderita); abajo a la izquierda, **el escalón** de tablón y **el bidón del
 * agua**; a la derecha, **la leña** de sauce. En medio, despejado, el suelo del gato. En el encierro, el patio es el
 * pasillo abierto a pala, con sus bancos de nieve.
 */
internal object DelanteColonos {
    private val C = ColorColonos

    /** La tierra pisada del patio: parda y honda (el primer plano es lo más oscuro del cuadro). */
    private val PATIO = lerp(lerp(C.TIERRA, C.OXIDO, 0.3f), C.NEGRA, 0.68f)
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
    }

    // ---------------------------------------------------------------- El patio

    private fun DrawScope.patio(v: MiradaColonos) {
        val arriba = V3(0f, 1f, 0f)
        // En el encierro, el pasillo abierto a pala: nieve pisada y sucia (la de los lados, en [bancos]).
        val tierra = lerp(PATIO, C.NIEVE, if (v.encierro) 0.5f else v.nieve * 0.9f)
        // La tierra pisada es áspera (terrones, pisadas, huellas de agua): ni al mediodía se enciende como la plaza lisa.
        val luz = lerp(v.cara(tierra, arriba), v.cara(tierra, V3(0f, 0.2f, -1f)), 0.45f); val honda = lerp(v.cara(lerp(tierra, C.NEGRA, 0.35f), arriba), luz, 0.15f)
        val forma = formaDelPatio()
        drawPath(forma, Brush.verticalGradient(0f to lerp(luz, honda, 0.1f), 0.5f to luz, 1f to honda, startY = 222f, endY = ALTO))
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

    /** Los bancos de nieve del pasillo del encierro: a la derecha, alto, y un lomo bajo en el canto del altillo. */
    private fun DrawScope.bancos(v: MiradaColonos) {
        val lomo = lerp(v.cara(C.NIEVE, V3(0f, 1f, 0f)), v.caraEnSombra(C.NIEVE, V3(0f, 1f, 0f)), 0.35f); val cara = v.caraEnSombra(C.NIEVE, V3(0f, 0.3f, -1f))
        val canto = Path().apply {
            moveTo(-4f, borde(-4f) + 3f); var x = -4f
            while (x <= ANCHO + 4f) { lineTo(x, borde(x) - 4f - 2f * kotlin.math.sin(x * 0.05f)); x += 8f }
            lineTo(ANCHO + 4f, borde(ANCHO) + 6f); x = ANCHO + 4f
            while (x >= -4f) { lineTo(x, borde(x) + 5f); x -= 8f }
            close()
        }
        drawPath(canto, Brush.verticalGradient(listOf(lomo, cara), 218f, 236f))
        val banco = Path().apply {
            moveTo(296f, ALTO + 4f); cubicTo(299f, 258f, 312f, 242f, 340f, 239f); cubicTo(360f, 238f, 376f, 240f, ANCHO + 4f, 242f)
            lineTo(ANCHO + 4f, ALTO + 4f); close()
        }
        drawPath(banco, Brush.verticalGradient(0f to lomo, 0.25f to lerp(lomo, cara, 0.6f), 1f to lerp(cara, C.NEGRA, 0.22f), startY = 238f, endY = ALTO))
        drawPath(Path().apply { moveTo(296f, ALTO + 4f); cubicTo(299f, 258f, 312f, 242f, 340f, 239f) }, lerp(cara, CamaraColonos.SOMBRA, 0.3f), style = androidx.compose.ui.graphics.drawscope.Stroke(2.5f))
    }

    /** La capa de sombras del patio: la de la casa de Ruth por la tarde, la del escalón, el bidón y el poste. */
    private fun DrawScope.sombras(v: MiradaColonos) {
        capaSombra(v.r) { c ->
            if (v.tarde) {
                val linea = CamaraColonos.lineaDeLaSombra(v.sol) { 0f }
                if (linea != null) {
                    val puntos = linea.map { q -> p(q.x, 0f, q.y.coerceAtMost(CamaraColonos.BORDE + 0.05f)) }
                    sombra(poligono(puntos + listOf(Offset(puntos.last().x, ALTO + 40f), Offset(puntos.first().x, ALTO + 40f))), c)
                }
            }
            if (v.sol.luna) return@capaSombra
            // El bidón y el poste tienden su sombra con el sol.
            val pie = Offset(59f, 249f); val d = v.sol.dir
            val corre = Offset(-d.x / d.y.coerceAtLeast(0.15f), d.z / d.y.coerceAtLeast(0.15f)).let { Offset(it.x * 26f, it.y * 9f) }
            drawPath(poligono(pie + Offset(-24f, 0f), pie + Offset(24f, 0f), pie + Offset(24f, 0f) + corre * 2.4f, pie + Offset(-24f, 0f) + corre * 2.4f), c)
            drawOval(c, Rect(pie.x - 26f, pie.y - 5f, pie.x + 26f, pie.y + 5f))
            drawPath(poligono(Offset(0f, 270f), Offset(140f, 274f), Offset(140f, 278f) + corre, Offset(0f, 276f) + corre), c)
        }
    }

    // ---------------------------------------------------------------- Lo grande

    /** El bidón del agua de lluvia, de lámina vieja con sus aros: un cilindro con su luz y su sombra, a la izquierda. */
    private fun DrawScope.bidon(v: MiradaColonos) {
        val x0 = 36f; val x1 = 82f; val base = 250f; val alto = 60f
        val tinte = lerp(lerp(C.AZUL, C.LAMINA, 0.5f), C.NEGRA, 0.32f)
        val claro = v.cara(tinte, V3(0.7f, 0.2f, -0.7f)); val medio = v.cara(tinte, V3(0f, 0f, -1f)); val oscuro = v.cara(tinte, V3(-0.8f, 0f, -0.5f))
        val sol = v.sol.dir.x >= 0f
        val cuerpo = Path().apply {
            moveTo(x0, base - alto); lineTo(x1, base - alto); lineTo(x1, base)
            cubicTo(x1, base + 5f, x0, base + 5f, x0, base); close()
        }
        drawPath(cuerpo, Brush.horizontalGradient(0f to (if (sol) oscuro else claro), 0.35f to medio, 0.75f to (if (sol) claro else oscuro), 1f to lerp(if (sol) claro else oscuro, C.NEGRA, 0.2f), startX = x0, endX = x1))
        // Los aros y el óxido que chorrea.
        for (y in listOf(base - alto * 0.3f, base - alto * 0.68f)) drawPath(Path().apply { moveTo(x0, y); cubicTo(x0, y + 4f, x1, y + 4f, x1, y) }, lerp(medio, C.NEGRA, 0.35f), style = androidx.compose.ui.graphics.drawscope.Stroke(1.6f))
        drawRect(lerp(medio, C.OXIDO, 0.5f).copy(alpha = 0.5f), Offset(x0 + 12f, base - alto + 4f), Size(5f, alto * 0.5f))
        // La boca: el agua oscura con el cielo reflejado.
        drawOval(v.cara(tinte, V3(0f, 1f, 0f)), Offset(x0, base - alto - 6f), Size(x1 - x0, 12f))
        drawOval(lerp(v.l.tono(Color(0xFF1C2228)), v.l.alto, 0.25f), Offset(x0 + 3f, base - alto - 4f), Size(x1 - x0 - 6f, 8f))
    }

    /**
     * La leña de sauce apilada a la derecha, contra el bordo: tres hileras de troncos que enseñan la punta (el corte claro con
     * su corazón más oscuro) y, encima, una lámina vieja que la tapa de la lluvia.
     */
    private fun DrawScope.lena(v: MiradaColonos) {
        if (v.encierro) return
        val az = Azar(Semilla.de("colonos", "lena"))
        val corte = v.cara(lerp(lerp(C.PINO, C.TABLA, 0.7f), C.NEGRA, 0.18f), V3(-0.3f, 0.2f, -1f)); val corteOsc = lerp(corte, C.NEGRA, 0.4f)
        val corteza = v.cara(lerp(C.TABLA, C.NEGRA, 0.45f), V3(0f, 0.3f, -1f))
        val x0 = 300f; val base = 276f; val r = 7.2f
        // El fondo de la pila, en sombra, para que no se vea a través.
        drawPath(poligono(Offset(x0 - 4f, base + 2f), Offset(ANCHO + 4f, base + 2f), Offset(ANCHO + 4f, base - 6f * r - 4f), Offset(x0 + 2f, base - 6f * r - 2f)), lerp(corteza, C.NEGRA, 0.4f))
        for (fila in 0 until 3) {
            val n = 6 - fila
            for (i in 0 until n) {
                val c = Offset(x0 + r + 1f + i * (2f * r + 0.6f) + fila * r + az.entre(-1f, 1f), base - r - fila * (1.75f * r) + az.entre(-0.8f, 0.8f))
                val rr = r * az.entre(0.85f, 1.1f)
                drawCircle(corteza, rr + 0.8f, c)
                drawCircle(corte, rr, c)
                drawCircle(corteOsc, rr * 0.45f, c + Offset(rr * 0.12f, rr * 0.1f))
            }
        }
        // La lámina de encima, con su canto encendido.
        val lamina = v.cara(lerp(C.LAMINA, C.OXIDO, 0.4f), V3(0f, 1f, -0.4f))
        drawPath(poligono(Offset(x0 + 8f, base - 5.6f * r), Offset(ANCHO + 4f, base - 5.9f * r), Offset(ANCHO + 4f, base - 5.2f * r), Offset(x0 + 6f, base - 5.0f * r)), lamina)
    }

    /** El escalón: un tablón grueso sobre dos piedras, delante de la puerta, abajo a la izquierda. */
    private fun DrawScope.escalon(v: MiradaColonos) {
        val tabla = lerp(MADERA, C.PINO, 0.25f)
        val arriba = v.cara(tabla, V3(0f, 1f, 0f)); val frente = v.cara(tabla, V3(0f, 0f, -1f)); val lado = v.cara(tabla, V3(1f, 0f, 0f))
        val piedra = v.cara(C.PIEDRA, V3(0f, 0f, -1f))
        // Las dos piedras planas de debajo, anchas y bajas, con el hueco en sombra entre ellas.
        drawPath(poligono(Offset(-4f, 259f), Offset(132f, 261f), Offset(132f, 266f), Offset(-4f, 265f)), lerp(v.caraEnSombra(PATIO, V3(0f, 0f, -1f)), C.NEGRA, 0.45f))
        for (x in listOf(4f, 92f)) drawPath(poligono(listOf(Offset(x, 259f), Offset(x + 34f, 260f), Offset(x + 36f, 266f), Offset(x + 30f, 268f), Offset(x - 2f, 267f), Offset(x - 3f, 262f))), lerp(piedra, C.NEGRA, 0.25f))
        drawPath(poligono(Offset(-4f, 240f), Offset(124f, 246f), Offset(132f, 252f), Offset(-4f, 249f)), arriba)
        drawPath(poligono(Offset(-4f, 249f), Offset(132f, 252f), Offset(132f, 262f), Offset(-4f, 260f)), frente)
        drawPath(poligono(Offset(124f, 246f), Offset(132f, 252f), Offset(132f, 262f), Offset(124f, 255f)), lado)
        drawLine(lerp(arriba, Color.White, 0.12f), Offset(-4f, 249f), Offset(132f, 252f), 0.9f)
        drawLine(lerp(frente, C.NEGRA, 0.3f), Offset(-4f, 255f), Offset(132f, 257.5f), 0.6f)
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
        drawRect(delante, Offset(18f, 30f), Size(11f, 222f))
        drawRect(derecha, Offset(29f, 28f), Size(4.5f, 222f))
        drawLine(lerp(delante, C.NEGRA, 0.35f), Offset(18f, 30f), Offset(18f, 252f), 0.8f)
        drawRect(v.cara(C.PIEDRA, V3(0f, 0f, -1f)), Offset(15f, 250f), Size(22f, 8f))
        // El alero: el vuelo de lámina, oscuro por debajo, con su canto encendido.
        val bajo = v.caraEnSombra(lerp(MADERA, C.TABLA, 0.2f), V3(0f, -1f, 0f))
        val alero = Path().apply { moveTo(-2f, -2f); lineTo(150f, -2f); lineTo(134f, 4f); cubicTo(96f, 18f, 50f, 30f, -2f, 44f); close() }
        drawPath(alero, Brush.linearGradient(listOf(lerp(bajo, C.NEGRA, 0.35f), bajo), Offset(0f, 0f), Offset(60f, 40f)))
        // Las vigas que asoman, y el canto de la lámina.
        for (i in 0..4) { val x = 10f + i * 28f; val y0 = 40f - i * 8.5f; drawLine(lerp(bajo, C.NEGRA, 0.4f), Offset(x, y0 - 2f), Offset(x - 12f, 0f), 2.4f) }
        val canto = Path().apply { moveTo(134f, 4f); cubicTo(96f, 18f, 50f, 30f, -2f, 44f) }
        drawPath(canto, v.cara(lerp(C.LAMINA, C.OXIDO, 0.35f), V3(0f, 0.4f, -1f)), style = androidx.compose.ui.graphics.drawscope.Stroke(3.2f))
        drawPath(canto, lerp(v.l.tono(Color(0xFFFFF0D0)), Color.Transparent, 1f - 0.4f * v.dia), style = androidx.compose.ui.graphics.drawscope.Stroke(0.8f))
    }
}
