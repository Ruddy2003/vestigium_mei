package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.cubicTo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.lineTo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.moveTo

// =====================================================================
//  Las dos acciones del gato de Arcontes (ver `PelajeArcontes.kt`)
// =====================================================================
//
// Las del de pixel (`gato21.py`) son «rasga el velo con la pata y por un momento se ve la luz de detrás» (recurso del
// dibujo) y «eriza el lomo ante una sombra que no se ve».
//
// - **[Diseño propio] El velo, aquí, es un paño de lino.** El cuento no tiene velo (tiene redes tendidas, «un trapo en la
//   ventana» para que no se vea la lámpara y las mantas de la entrada de la cueva). En el suelo, delante del gato, hay un
//   paño de lino crudo con sus dos listas añil (el de la banderita), echado sobre algo bajo que no se ve. El gato lo mira,
//   alza la mano, engancha la punta, tira hacia arriba y por la rendija entre el paño y el suelo asoma un hilo de luz
//   blanca con su halo violeta (la luz de la grieta, la que no viene de una llama ni del sol: recurso del dibujo, como en
//   el de pixel). Es pequeña: nunca un estallido. Se echa un poco atrás, suelta, el paño cae y la luz se apaga; él se
//   queda mirando el sitio.
// - **La sombra que no se ve.** De pie, se eriza poco a poco (el lomo en arco, la cola esponjada, las orejas atrás) y
//   sigue con la cabeza algo que pasa por encima de delante atrás: alza el hocico, la echa atrás y vuelve la cara hacia
//   quien mira, como si se le fuera por encima del lomo; en lo más alto bufa, y luego lo deja. No se
//   dibuja ninguna sombra con forma (ni cabeza de animal ni orejas, como la del de pixel): solo, si hay sol o luna que
//   tapar, un oscurecimiento sin forma que cruza el suelo junto a él.

private val PA_LINO = Color(0xFFEFE6D0)
private val PA_LINO_LUZ = Color(0xFFFBF7EC)
private val PA_LINO_OSC = Color(0xFFC6B794)
private val PA_ORILLA = Color(0xFF7E6E50)
private val PA_ANIL = Color(0xFF2E447E)
private val PA_HUECO = Color(0xFF241C1A)
/** La sombra de arconte de la guía (`TrazosArcontes`): el color del oscurecimiento que pasa. */
private val PA_SOMBRA = Color(0xFF1A1424)

// ---- Alza la punta del paño (sentado, ocho cuadros).

/** Dónde va la mano en cada cuadro: mira, alza la mano, engancha la punta, tira, la sostiene, la suelta y la retira. */
private val MANO_PANO = listOf(
    Offset(5f, 0f), Offset(8.6f, -8.4f), Offset(9.9f, -1.3f), Offset(11.2f, -6.6f),
    Offset(11.8f, -9.8f), Offset(11.9f, -8.9f), Offset(9.0f, -4.6f), Offset(5.2f, 0f),
)
/** Cuánto se ve la luz en cada cuadro (de 0 a 1). */
private val LUZ_PANO = listOf(0f, 0f, 0f, 0.6f, 1f, 0.8f, 0.2f, 0f)
/** Cuánto le falta a la punta para llegar al suelo, recién soltada (cuadro 6). */
private const val CAE = 1.6f

/** El paño: su punta de este lado, en reposo; lo alto, donde lo sostiene lo que tapa; su otra punta, en el suelo. */
private val PUNTA = Offset(10.2f, 0.1f)
private val CIMA = Offset(20.2f, -8.6f)
private val OTRA = Offset(30.4f, 0.2f)
/** Hasta dónde el bajo sigue en el suelo cuando se alza la punta. */
private const val APOYO_X = 17.4f

private fun cuadroPano(c: Int) = Math.floorMod(c, 8)

internal fun posePano(c: Int): Pose {
    val q = cuadroPano(c)
    val tira = q in 2..5
    val atras = if (q == 4 || q == 5) 0.6f else 0f
    val inclina = if (tira) Offset(1.1f, 1.2f) else if (q == 1 || q == 6) Offset(0.5f, 0.4f) else Offset.Zero
    return Gatuno.SENTADO.copy(
        hombro = Gatuno.SENTADO.hombro + inclina,
        cabeza = Offset(5.6f - atras + (if (tira) 0.9f else 0f), -25.2f + (if (tira) 0.8f else 0f) + 0.3f * atras),
        morro = listOf(0.34f, 0.4f, 0.55f, 0.5f, 0.4f, 0.42f, 0.48f, 0.38f)[q],
        orejas = listOf(1f, 1f, 0.9f, 0.6f, 0.35f, 0.45f, 0.8f, 0.9f)[q],
        ojos = listOf(1f, 1f, 0.9f, 1f, 1f, 1f, 0.8f, 0.55f)[q],
        manoC = MANO_PANO[q],
        cola2 = listOf(2.3f, 2.4f, 2.5f, 2.7f, 2.8f, 2.6f, 2.4f, 2.3f)[q],
    )
}

/** Dónde queda la punta del paño en el cuadro [q]: bajo la mano mientras tira; si no, en el suelo (o cayendo). */
private fun puntaDelPano(q: Int): Offset = when (q) {
    2, 3, 4, 5 -> MANO_PANO[q] + Offset(0.6f, 1.2f)
    6 -> PUNTA + Offset(0.4f, -CAE)
    else -> PUNTA
}

/** El paño, la rendija con su hilo de luz y la punta de la mano encima de lo que agarra. */
internal val panoDelGato: DrawScope.(PuntosGato, LuzGato, Int) -> Unit = { _, luz, c ->
    val q = cuadroPano(c)
    val punta = puntaDelPano(q)
    val alzada = punta.y < -0.3f
    // Echado en el suelo: no baja del suelo que pisa el gato.
    clipRect(-60f, -80f, 60f, 0.3f) {
        drawOval(Color.Black.copy(alpha = 0.2f), Offset(PUNTA.x - 0.6f, -1.0f), Size(OTRA.x - PUNTA.x + 1.4f, 1.5f))
        if (alzada) rendija(luz, punta, LUZ_PANO[q])
        pano(luz, punta, alzada)
        if (alzada) halo(luz, punta, LUZ_PANO[q])
    }
    if (q in 2..5) dedosAr(luz, MANO_PANO[q] + Offset(0.2f, 0.4f))
}

/**
 * El bajo del paño, de la otra punta a la de este lado: por el suelo, en ondas (donde sube, un pliegue), y, si la punta
 * está alzada, subiendo hasta ella.
 */
private fun Path.bajo(punta: Offset, alzada: Boolean) {
    cubicTo(Offset(29.0f, 0.5f), Offset(27.8f, 0.6f), Offset(26.8f, 0.45f))
    cubicTo(Offset(25.8f, 0.3f), Offset(25.0f, -0.5f), Offset(24.2f, -0.45f))
    cubicTo(Offset(23.2f, -0.4f), Offset(22.6f, 0.5f), Offset(21.6f, 0.5f))
    cubicTo(Offset(20.6f, 0.5f), Offset(19.8f, -0.35f), Offset(19.0f, -0.3f))
    cubicTo(Offset(18.4f, -0.25f), Offset(17.9f, 0.3f), Offset(APOYO_X, 0.3f))
    if (alzada) cubicTo(Offset(APOYO_X - 2.2f, 0.25f), punta + Offset(2.0f, 1.2f), punta)
    else cubicTo(Offset(15.4f, 0.35f), Offset(12.6f, 0.4f), punta)
}

/**
 * La forma del paño echado sobre algo bajo que no se ve: la caída de este lado, de la punta a lo alto, lo alto
 * redondeado, la caída del otro lado hasta su punta y el bajo por el suelo.
 */
private fun formaPano(punta: Offset, alzada: Boolean): Path = Path().apply {
    val sube = (-punta.y / 9f).coerceIn(0f, 1f)
    moveTo(punta)
    cubicTo(lerp(Offset(11.8f, -0.9f), punta + Offset(1.2f, -0.6f), sube), lerp(Offset(14.6f, -4.6f), punta + Offset(3.4f, -0.4f), sube), Offset(17.4f, -7.4f))
    cubicTo(Offset(18.4f, -8.5f), Offset(21.0f, -8.9f), Offset(22.2f, -7.8f))
    cubicTo(Offset(24.6f, -5.6f), Offset(27.6f, -1.6f), Offset(29.0f, -0.6f))
    lineTo(OTRA)
    bajo(punta, alzada)
    close()
}

/** El bajo alzado, de donde sigue en el suelo hasta la punta: la boca de la rendija. */
private fun bajoAlzado(punta: Offset): Path = Path().apply {
    moveTo(Offset(APOYO_X, 0.3f))
    cubicTo(Offset(APOYO_X - 2.2f, 0.25f), punta + Offset(2.0f, 1.2f), punta)
}

/** El lino con su luz arriba y su sombra abajo, sus pliegues, las dos listas añil junto al bajo y su canto. */
private fun DrawScope.pano(luz: LuzGato, punta: Offset, alzada: Boolean) {
    val forma = formaPano(punta, alzada)
    drawPath(forma, luz.tono(PA_LINO))
    clipPath(forma) {
        drawRect(Brush.verticalGradient(listOf(luz.tono(PA_LINO_LUZ), Color.Transparent), CIMA.y, -3.4f), Offset(8f, CIMA.y - 1f), Size(24f, 6.5f))
        drawRect(Brush.verticalGradient(listOf(Color.Transparent, luz.tono(PA_LINO_OSC)), -3.8f, 0.5f), Offset(8f, -3.8f), Size(24f, 4.4f))
        // La caída del otro lado, del lado de la sombra.
        drawRect(Brush.horizontalGradient(listOf(Color.Transparent, luz.tono(PA_ORILLA).copy(alpha = 0.35f)), 23f, 30.5f), Offset(23f, -9f), Size(8f, 9.6f))
        // Las listas, y encima los pliegues, que las cortan y las sombrean: así se leen tejidas en una tela, no como hojas.
        listas(luz, punta, alzada)
        pliegues(luz, alzada)
        // El bajo, un poco más oscuro donde toca el suelo.
        withTransform({ translate(0f, 0.35f) }) { drawPath(Path().apply { moveTo(OTRA); bajo(punta, alzada) }, luz.tono(PA_ORILLA).copy(alpha = 0.5f), style = Stroke(0.7f)) }
    }
    drawPath(forma, luz.tono(PA_ORILLA).copy(alpha = 0.6f), style = Stroke(0.3f))
    if (alzada) drawPath(bajoAlzado(punta), luz.tono(PA_LINO_OSC), style = Stroke(0.6f, cap = StrokeCap.Round))
}

/**
 * Los pliegues que bajan de lo alto, abriéndose, hasta el bajo: las hondonadas en sombra llegan a donde el bajo toca el
 * suelo, y los lomos de luz, a donde se levanta.
 */
private fun DrawScope.pliegues(luz: LuzGato, alzada: Boolean) {
    val sombra = luz.tono(PA_ORILLA)
    val hondonadas = listOf(
        Triple(Offset(19.4f, -7.9f), Offset(15.2f, 0.3f), 0.8f), Triple(Offset(20.9f, -8.0f), Offset(21.6f, 0.5f), 0.75f),
        Triple(Offset(22.3f, -7.4f), Offset(26.8f, 0.45f), 0.7f),
    )
    for ((i, h) in hondonadas.withIndex()) {
        val (de, a, g) = h
        if (alzada && i == 0) continue
        drawPath(Path().apply { moveTo(de); cubicTo(de + (a - de) * 0.3f + Offset(0.4f, 0f), a + Offset(0f, -2.2f), a) }, sombra.copy(alpha = 0.38f), style = Stroke(g, cap = StrokeCap.Round))
    }
    for ((de, a) in listOf(Offset(20.2f, -8.2f) to Offset(19.0f, -0.4f), Offset(21.7f, -7.9f) to Offset(24.2f, -0.6f))) {
        drawPath(Path().apply { moveTo(de); cubicTo(de + (a - de) * 0.3f, a + Offset(0f, -2.2f), a) }, luz.tono(PA_LINO_LUZ).copy(alpha = 0.8f), style = Stroke(0.55f, cap = StrokeCap.Round))
    }
}

/** Las dos listas añil, una ancha y una fina, que siguen el bajo (también por la punta alzada). */
private fun DrawScope.listas(luz: LuzGato, punta: Offset, alzada: Boolean) {
    for ((alto, g) in listOf(2.1f to 0.62f, 3.15f to 0.32f)) {
        val linea = Path().apply { moveTo(OTRA); bajo(punta, alzada) }
        withTransform({ translate(0.3f * alto, -alto) }) { drawPath(linea, luz.tono(PA_ANIL).copy(alpha = 0.9f), style = Stroke(g)) }
    }
}

/** La boca entre el bajo alzado y el suelo: oscura, alumbrada desde el fondo, con el hilo de luz (blanco y su halo violeta). */
private fun DrawScope.rendija(luz: LuzGato, punta: Offset, fuerza: Float) {
    val boca = Path().apply {
        moveTo(Offset(APOYO_X, 0.3f)); cubicTo(Offset(APOYO_X - 2.2f, 0.25f), punta + Offset(2.0f, 1.2f), punta)
        lineTo(Offset(punta.x - 0.2f, 0.3f)); close()
    }
    drawPath(boca, luz.tono(PA_HUECO))
    if (fuerza <= 0f) return
    clipPath(boca) {
        drawRect(Brush.verticalGradient(listOf(Color.Transparent, AR_GRIETA_HALO.copy(alpha = 0.35f * fuerza)), punta.y, 0.2f), Offset(punta.x - 1f, punta.y), Size(APOYO_X - punta.x + 2f, 0.4f - punta.y))
        val y = -0.8f
        val desde = punta.x + 0.8f; val hasta = APOYO_X - 0.9f - 2.2f * (1f - fuerza)
        drawLine(AR_GRIETA_HALO.copy(alpha = 0.75f * fuerza), Offset(desde, y), Offset(hasta, y), 1.4f * fuerza + 0.5f, StrokeCap.Round)
        drawLine(AR_GRIETA.copy(alpha = 0.95f), Offset(desde + 0.4f, y), Offset(hasta - 0.3f, y), 0.3f + 0.3f * fuerza, StrokeCap.Round)
        // La luz alumbra por debajo el lino alzado.
        drawPath(bajoAlzado(punta), AR_GRIETA_HALO.copy(alpha = 0.5f * fuerza), style = Stroke(1.2f))
    }
}

/** El halo que sale de la rendija: pequeño, más de noche que de día; alumbra el suelo de al lado y la mano. */
private fun DrawScope.halo(luz: LuzGato, punta: Offset, fuerza: Float) {
    if (fuerza <= 0f) return
    val c = Offset((punta.x + APOYO_X) / 2f - 0.4f, -1.2f)
    val a = (0.22f + 0.38f * luz.noche) * fuerza
    withTransform({ scale(1f, 0.5f, c) }) {
        drawCircle(Brush.radialGradient(listOf(AR_GRIETA_HALO.copy(alpha = a), AR_GRIETA_HALO.copy(alpha = a * 0.3f), Color.Transparent), c, 6f), 6f, c, blendMode = BlendMode.Plus)
    }
}

/** Una puntita de la mano, negra, encima de la punta del paño que agarra. */
private fun DrawScope.dedosAr(luz: LuzGato, en: Offset) {
    drawOval(luz.tono(AR_MANTO), Offset(en.x - 1.25f, en.y - 1.05f), Size(2.5f, 2.1f))
    drawLine(luz.tono(lerp(AR_MANTO, Color.White, 0.18f)).copy(alpha = 0.7f), en + Offset(-0.15f, -0.8f), en + Offset(0.05f, 0.7f), 0.2f)
}

// ---- Eriza el lomo ante una sombra que no se ve (de pie, ocho cuadros).

/** Cuánto se eriza, cuánto alza el hocico para seguirla (negativo: lo levanta) y cómo pone las orejas, cuadro a cuadro. */
private val ERIZA = listOf(0f, 0.55f, 1f, 1f, 1f, 1f, 0.5f, 0f)
private val ALZA_HOCICO = listOf(-0.3f, -0.55f, -0.78f, -0.9f, -0.9f, -0.8f, -0.4f, 0f)
private val OREJAS_SOMBRA = listOf(1f, -0.1f, -0.9f, -0.9f, -0.9f, -0.8f, -0.2f, 0.4f)
/** Hacia dónde vuelve la cara al seguirla (de perfil, a tres cuartos) y cuánto echa la cabeza atrás. */
private val CARA_SOMBRA = listOf(SIGUE, SIGUE, 0.1f, 0.3f, 0.5f, 0.55f, 0.3f, SIGUE)
private val ATRAS_SOMBRA = listOf(0f, 0.2f, 0.6f, 1.2f, 1.9f, 2.3f, 1.2f, 0f)

internal fun poseSombra(c: Int): Pose {
    val q = Math.floorMod(c, 8); val f = ERIZA[q]
    val base = mezcla(Gatuno.DE_PIE, Gatuno.poseDe(AnimGato.ENOJADO, q % 3), f)
    return base.copy(
        cabeza = base.cabeza + Offset(-0.6f * f - ATRAS_SOMBRA[q], -3.8f * f - 0.6f * ATRAS_SOMBRA[q]),
        morro = ALZA_HOCICO[q], cara = CARA_SOMBRA[q], orejas = OREJAS_SOMBRA[q], ojos = if (q == 7) 0.6f else 1f,
        boca = if (q == 3 || q == 4) 0.8f else 0f, erizo = f,
    )
}

/** Por dónde pasa lo que no se ve (de delante atrás) y cuánto tapa la luz, cuadro a cuadro. */
private val PASA_X = listOf(34f, 24f, 14f, 4f, -6f, -16f, -26f, -36f)
private val PASA_FUERZA = listOf(0.25f, 0.6f, 0.9f, 1f, 1f, 0.85f, 0.55f, 0.25f)

/**
 * Lo que pasa no se ve: solo, si hay sol o luna que tapar, el suelo se oscurece un poco a su paso, sin ninguna forma (un
 * óvalo ancho de bordes que se pierden), y cruza junto al gato de delante atrás.
 */
internal val sombraQuePasa: DrawScope.(PuntosGato, LuzGato, Int) -> Unit = { _, luz, c ->
    val q = Math.floorMod(c, 8)
    val a = 0.22f * PASA_FUERZA[q] * (luz.rayo.fuerza / 0.5f).coerceIn(0f, 1f)
    if (a > 0.004f) clipRect(-90f, -60f, 90f, 0.3f) {
        val centro = Offset(PASA_X[q], -2.6f)
        withTransform({ scale(1f, 0.15f, centro) }) {
            drawCircle(Brush.radialGradient(listOf(PA_SOMBRA.copy(alpha = a), PA_SOMBRA.copy(alpha = a * 0.5f), Color.Transparent), centro, 20f), 20f, centro, blendMode = BlendMode.Multiply)
        }
    }
}
