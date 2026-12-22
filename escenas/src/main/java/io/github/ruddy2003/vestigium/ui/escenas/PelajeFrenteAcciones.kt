package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.lineTo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.moveTo
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// =====================================================================
//  Las dos acciones del gato de Frente exterior (ver `PelajeFrente.kt`)
// =====================================================================
//
// - **Esconde un microfilm en el collar** (sentado): la del de pixel (`gato21.py`), tal cual. Es la de la historia: el
//   microfilm viaja «a veces, en el collar de un gato». Tiene en la mano una tira de película ámbar con sus fotogramas; la
//   mira al trasluz, la acerca al cuello, se abre la cápsula de cromo, la tira entra, la cápsula se cierra con un destello
//   y él mira a quien lo ve, como si nada.
// - **Persigue una chispa del soplete** (de pie). **[Cambiada]**: la del de pixel es «se agacha cuando el escáner de una
//   patrulla entra por la rendija del techo». En el cuadro no hay techo ni rendija (el patio está al aire libre), y el haz
//   de la patrullera traería al Directorio al primer plano, que la guía del cuadro no quiere. En su lugar, algo del
//   desguace: del soplete de la grada llega una chispa que cae, bota en el suelo y lo va probando; él se agazapa, menea la
//   grupa, se le echa encima, la tapa con las dos manos… y al levantar una se le escapa hacia arriba. La chispa es también
//   el nombre de la marca de la red: la que se escapa por el hueco.

private val FRENTE_PELICULA = Color(0xFFE3A04A)
private val FRENTE_PELICULA_BORDE = Color(0xFF3A2E26)
private val FRENTE_PELICULA_CLARA = Color(0xFFFFE2A6)
private val DESTELLO_FRENTE = Color(0xFFFFF6DC)
private val FRENTE_CHISPA = Color(0xFFFFA834)
private val FRENTE_CHISPA_HONDA = Color(0xFFE05A1C)

// ---- Esconde un microfilm en el collar (sentado, ocho cuadros).

private val ESCONDE_FRENTE: List<Pose> = listOf(
    // 0. Lo saca: la tira en la mano, delante del pecho; la mira.
    Gatuno.SENTADO.copy(cabeza = Offset(5.4f, -25.2f), morro = 0.32f, manoC = Offset(13.6f, -13.4f), cola2 = 2.3f),
    // 1. La alza y la mira al trasluz.
    Gatuno.SENTADO.copy(cabeza = Offset(4.8f, -25.8f), morro = -0.12f, manoC = Offset(14.6f, -19.6f), cola2 = 2.5f),
    // 2. Mira a los lados, por si acaso.
    Gatuno.SENTADO.copy(cabeza = Offset(4.8f, -25.6f), morro = 0f, cara = 0.55f, orejas = 0.8f, manoC = Offset(13.8f, -17f), cola2 = 2.7f),
    // 3. La acerca al cuello; la cápsula se abre.
    Gatuno.SENTADO.copy(cabeza = Offset(4.6f, -26.6f), morro = 0.42f, manoC = Offset(12.6f, -15.6f), cola2 = 2.6f),
    // 4. La mete.
    Gatuno.SENTADO.copy(cabeza = Offset(4.4f, -26.8f), morro = 0.5f, manoC = Offset(11.4f, -15.8f), cola2 = 2.4f),
    // 5. La cierra, y brilla.
    Gatuno.SENTADO.copy(cabeza = Offset(4.4f, -26.6f), morro = 0.36f, ojos = 0.5f, manoC = Offset(11f, -13.6f), cola2 = 2.2f),
    // 6. Baja la mano y mira a quien lo ve.
    Gatuno.SENTADO.copy(cara = 0.7f, manoC = Offset(7.6f, -3f), cola2 = 2.1f),
    // 7. Como si nada: cierra los ojos.
    Gatuno.SENTADO.copy(cara = 0.7f, ojos = 0.12f, orejas = 0.9f, cola2 = 2.4f),
)

internal fun poseMicrofilmFrente(c: Int): Pose = ESCONDE_FRENTE[Math.floorMod(c, 8)]

/** Cuánto se ve de la tira en cada cuadro (de 0 a 1) y hacia dónde cuelga, en grados. */
private val TIRA_FRENTE = listOf(1f, 1f, 1f, 0.8f, 0.36f, 0f, 0f, 0f)
private val CUELGA_FRENTE = listOf(74f, 38f, 62f, 116f, 160f, 0f, 0f, 0f)

/** La tira de película en la mano, la cápsula que se abre y se cierra, y su destello. */
internal val microfilmDelGatoFrente: DrawScope.(PuntosGato, LuzGato, Int) -> Unit = { p, luz, c ->
    val q = Math.floorMod(c, 8); val k = TroncoFrente(p)
    val boca = k.capsula
    if (q in 3..4) capsulaFrente(boca, luz, 1f)
    if (TIRA_FRENTE[q] > 0f) {
        // En los cuadros 3 y 4 la tira va de la mano a la boca de la cápsula; en los demás, cuelga de la mano.
        val mano = p.manoC + Offset(0.6f, -1.2f)
        if (q >= 3) peliculaFrente(mano + Offset(0.6f, -0.4f), boca + Offset(0.3f, -1.4f), if (q == 3) -2.6f else -1.2f, luz)
        else { val a = (CUELGA_FRENTE[q] * PI / 180f).toFloat(); peliculaFrente(mano + Offset(cos(a), sin(a)) * -4.6f, mano + Offset(cos(a), sin(a)) * 7.4f, 1.5f, luz) }
        // Los dedos, por delante de la tira.
        drawCircle(luz.tono(FRENTE_MANTO), 1.35f, mano + Offset(-0.5f, 0.3f)); drawCircle(lerp(luz.tono(FRENTE_MANTO), luz.brillo, 0.3f), 0.6f, mano + Offset(-0.6f, -0.2f))
    }
    if (q == 5) destelloFrente(boca + Offset(0f, 0.2f), 5.4f)
    if (q == 6) destelloFrente(boca + Offset(0f, 0.2f), 2.6f)
}

/** Una tira de película de [a] a [b], combada [comba] hacia un lado: ámbar, con sus fotogramas y las perforaciones del canto. */
private fun DrawScope.peliculaFrente(a: Offset, b: Offset, comba: Float, luz: LuzGato) {
    val d = b - a; val n0 = unidadFrente(d).let { Offset(-it.y, it.x) }; val m = (a + b) / 2f + n0 * comba * 2f
    fun en(t: Float): Offset { val v = 1f - t; return a * (v * v) + m * (2f * v * t) + b * (t * t) }
    fun n(t: Float): Offset = unidadFrente(en((t + 0.04f).coerceAtMost(1f)) - en((t - 0.04f).coerceAtLeast(0f))).let { Offset(-it.y, it.x) }
    // La película se ve al trasluz: guarda su color, también de noche.
    val ambar = lerp(luz.tono(FRENTE_PELICULA), FRENTE_PELICULA, 0.55f); val borde = luz.tono(FRENTE_PELICULA_BORDE); val clara = lerp(luz.tono(FRENTE_PELICULA_CLARA), FRENTE_PELICULA_CLARA, 0.6f)
    val media = 1.55f; val pasos = 14
    fun cinta(w: Float) = Path().apply { for (i in 0..pasos) { val t = i / pasos.toFloat(); val o = en(t) + n(t) * w; if (i == 0) moveTo(o) else lineTo(o) }; for (i in pasos downTo 0) { val t = i / pasos.toFloat(); lineTo(en(t) - n(t) * w) }; close() }
    drawPath(cinta(media + 0.4f), borde); drawPath(cinta(media), ambar)
    val largo = d.getDistance(); val cuadros = (largo / 2.6f).toInt().coerceIn(1, 5)
    for (i in 0 until cuadros) {
        val t0 = (i + 0.16f) / cuadros; val t1 = (i + 0.84f) / cuadros
        val f = Path().apply { moveTo(en(t0) + n(t0) * 0.95f); lineTo(en(t1) + n(t1) * 0.95f); lineTo(en(t1) - n(t1) * 0.95f); lineTo(en(t0) - n(t0) * 0.95f); close() }
        drawPath(f, if (i % 2 == 0) borde.copy(alpha = 0.82f) else lerp(borde, ambar, 0.35f)); drawLine(clara, en(t0 + (t1 - t0) * 0.3f) + n(t0) * 0.4f, en(t0 + (t1 - t0) * 0.7f) + n(t1) * 0.4f, 0.35f, StrokeCap.Round)
    }
}

/** El destello del cromo: cuatro puntas finas y su resplandor. */
private fun DrawScope.destelloFrente(c: Offset, r: Float) {
    drawCircle(Brush.radialGradient(listOf(DESTELLO_FRENTE.copy(alpha = 0.6f), Color.Transparent), c, r), r, c)
    for (i in 0..3) { val a = (PI / 2 * i + PI / 8).toFloat(); val l = if (i % 2 == 0) r else r * 0.6f; drawLine(DESTELLO_FRENTE, c, c + Offset(cos(a), sin(a)) * l, 0.45f, StrokeCap.Round) }
    drawCircle(Color.White, 0.75f, c)
}

// ---- Persigue una chispa del soplete (de pie, ocho cuadros).

private val PERSIGUE_FRENTE: List<Pose> = listOf(
    // 0. La ve venir por el aire.
    Gatuno.DE_PIE.copy(cabeza = Offset(12.8f, -24f), morro = -0.4f, orejas = 1f, cola0 = 0.7f, cola1 = 1.0f, cola2 = 1.3f),
    // 1. Cae y bota en el suelo: baja la cabeza a mirarla.
    Gatuno.DE_PIE.copy(hombro = Offset(6.8f, -13.4f), cabeza = Offset(13.6f, -18.4f), morro = 0.2f, orejas = 1f, cola0 = 0.8f, cola1 = 1.2f, cola2 = 1.4f),
    // 2. Se agazapa.
    Pose(
        cadera = Offset(-7.4f, -12.8f), hombro = Offset(6.2f, -7.8f), cabeza = Offset(12.4f, -11.6f), morro = 0.05f,
        manoC = Offset(10.2f, 0f), manoL = Offset(11.8f, 0f), pieC = Offset(-10.4f, 0f), pieL = Offset(-8.6f, 0f),
        cola0 = 1.0f, cola1 = 1.4f, cola2 = 1.1f, orejas = 0.9f,
    ),
    // 3. Menea la grupa.
    Pose(
        cadera = Offset(-6.6f, -14.2f), hombro = Offset(6.2f, -7.8f), cabeza = Offset(12.4f, -11.8f), morro = 0f,
        manoC = Offset(10.2f, 0f), manoL = Offset(11.8f, 0f), pieC = Offset(-10f, 0f), pieL = Offset(-8.2f, 0f),
        cola0 = 1.3f, cola1 = 1.7f, cola2 = 2.1f, orejas = 0.9f,
    ),
    // 4. Se le echa encima, con las dos manos en alto.
    Pose(
        cadera = Offset(-4.6f, -13.6f), hombro = Offset(5f, -21.4f), cabeza = Offset(11f, -27.2f), morro = 0.35f, boca = 0.35f,
        manoC = Offset(17.4f, -21f), manoL = Offset(18.6f, -17.6f), pieC = Offset(-5.4f, 0f), pieL = Offset(-3.8f, 0f),
        cola0 = -0.1f, cola1 = 0.3f, cola2 = 0.8f, orejas = 0.8f,
    ),
    // 5. La tapa con las dos manos.
    Pose(
        cadera = Offset(-7f, -13.8f), hombro = Offset(7.2f, -9.6f), cabeza = Offset(13.2f, -13.8f), morro = 0.3f,
        manoC = Offset(18.6f, -0.4f), manoL = Offset(20.4f, 0f), pieC = Offset(-10f, 0f), pieL = Offset(-8.2f, 0f),
        cola0 = 1.1f, cola1 = 1.5f, cola2 = 1.9f, orejas = 0.95f,
    ),
    // 6. Levanta una mano… y se le escapa hacia arriba.
    Pose(
        cadera = Offset(-7f, -14f), hombro = Offset(6.8f, -13f), cabeza = Offset(12.4f, -20.6f), morro = -0.25f,
        manoC = Offset(17.6f, -6.4f), manoL = Offset(14.6f, 0f), pieC = Offset(-10.2f, 0f), pieL = Offset(-8.4f, 0f),
        cola0 = 0.8f, cola1 = 1.1f, cola2 = 1.7f, orejas = 1f,
    ),
    // 7. La mira irse.
    Gatuno.DE_PIE.copy(cabeza = Offset(12.4f, -24.2f), morro = -0.5f, orejas = 1f, cola0 = 0.7f, cola1 = 1.1f, cola2 = 1.8f),
)

internal fun poseChispaFrente(c: Int): Pose = PERSIGUE_FRENTE[Math.floorMod(c, 8)]

/** Por dónde va la chispa: de dónde viene, dónde está y qué tan grande se ve en cada cuadro (menos de 30 del pie del gato y de 50 de alto). */
internal class PasoChispaFrente(val desde: Offset, val en: Offset, val grande: Float)
internal val CAMINO_CHISPA_FRENTE: List<PasoChispaFrente> = listOf(
    PasoChispaFrente(Offset(28.5f, -46f), Offset(23.5f, -34f), 1f),
    PasoChispaFrente(Offset(25.4f, -13f), Offset(24f, -2.2f), 1.1f),
    PasoChispaFrente(Offset(25.6f, -3f), Offset(21.6f, -9f), 1f),
    PasoChispaFrente(Offset(23.6f, -8f), Offset(20.4f, -2.2f), 1f),
    PasoChispaFrente(Offset(20.4f, -2.2f), Offset(21.4f, -4.4f), 0.95f),
    PasoChispaFrente(Offset(20.6f, -2f), Offset(20.6f, -2f), 0f),
    PasoChispaFrente(Offset(20.4f, -9f), Offset(22.4f, -24f), 1f),
    PasoChispaFrente(Offset(22.6f, -31f), Offset(24.6f, -44f), 0.8f),
)

/** La chispa de cada cuadro, con su estela, lo que salta donde bota y la luz que le deja al suelo. */
internal val chispaDelGatoFrente: DrawScope.(PuntosGato, LuzGato, Int) -> Unit = { p, luz, c ->
    val q = Math.floorMod(c, 8); val paso = CAMINO_CHISPA_FRENTE[q]
    clipRect(-60f, -80f, 60f, 0.3f) {
        // La luz en el suelo, más cuanto más cerca y más de noche.
        val cerca = (1f + paso.en.y / 26f).coerceIn(0f, 1f)
        val suelo = cerca * (0.3f + 0.35f * luz.noche)
        if (suelo > 0.01f) { val c0 = Offset(paso.en.x, -1.5f); scale(1f, 0.2f, c0) { drawCircle(Brush.radialGradient(listOf(FRENTE_CHISPA.copy(alpha = suelo), FRENTE_CHISPA.copy(alpha = 0.35f * suelo), Color.Transparent), c0, 9f), 9f, c0) } }
        if (q == 1) for ((g, l) in listOf(-160f to 3.6f, -132f to 4.4f, -48f to 4.2f, -22f to 3.4f)) { val a = (g * PI / 180f).toFloat(); val d = Offset(cos(a), sin(a)); drawLine(FRENTE_CHISPA, paso.en + d * 1.9f, paso.en + d * l, 0.5f, StrokeCap.Round) }
        if (q == 5) {
            // Debajo de las manos: la luz que se le sale entre los dedos.
            val m = p.manoC + Offset(1.6f, -0.6f)
            drawCircle(Brush.radialGradient(listOf(FRENTE_CHISPA.copy(alpha = 0.75f), FRENTE_CHISPA.copy(alpha = 0.2f), Color.Transparent), m, 7f), 7f, m)
            for (g in listOf(-150f, -118f, -88f, -58f, -28f)) { val a = (g * PI / 180f).toFloat(); val d = Offset(cos(a), sin(a)); drawLine(lerp(FRENTE_CHISPA, DESTELLO_FRENTE, 0.4f), m + d * 2.6f, m + d * 4.8f, 0.5f, StrokeCap.Round) }
        }
        if (paso.grande > 0f) chispaFrente(paso.desde, paso.en, 1.2f * paso.grande, luz)
    }
}

/** La chispa: la estela que se afina hacia atrás, del naranja al ámbar, el resplandor y el punto casi blanco. */
private fun DrawScope.chispaFrente(desde: Offset, en: Offset, g: Float, luz: LuzGato) {
    val r = 6.4f * g
    drawCircle(Brush.radialGradient(listOf(FRENTE_CHISPA.copy(alpha = 0.7f + 0.1f * luz.noche), FRENTE_CHISPA.copy(alpha = 0.16f), Color.Transparent), en, r), r, en)
    val d = desde - en; val l = d.getDistance()
    if (l > 0.5f) {
        val v = d / l; val n = Offset(-v.y, v.x)
        val estela = Path().apply { moveTo(en + n * 1.05f * g); lineTo(desde); lineTo(en - n * 1.05f * g); close() }
        drawPath(estela, Brush.linearGradient(listOf(FRENTE_CHISPA, FRENTE_CHISPA_HONDA.copy(alpha = 0.85f), FRENTE_CHISPA_HONDA.copy(alpha = 0f)), en, desde))
    }
    drawCircle(FRENTE_CHISPA_HONDA, 1.75f * g, en); drawCircle(FRENTE_CHISPA, 1.5f * g, en); drawCircle(DESTELLO_FRENTE, 1.05f * g, en)
}
