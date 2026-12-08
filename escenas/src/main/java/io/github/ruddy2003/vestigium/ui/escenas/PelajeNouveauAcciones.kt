package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.cubicTo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.moveTo
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

// =====================================================================
//  Las dos acciones del gato de Art nouveau (ver `PelajeNouveau.kt`)
// =====================================================================
//
// Las del de pixel (`gato21.py`), las dos:
//
// - **Persigue una libélula.** Una libélula chica, de cuerpo verde azulado con su nervio de oro y las alas de vidrio con
//   brillo verde y malva (la libélula de las joyas y los vidrios de 1900), le ronda la cabeza. La mira, se agazapa, menea
//   la grupa, se alza sobre las patas de atrás con las manos en alto, le tira un zarpazo, cae a cuatro patas, la mira
//   irse y volver por encima, y se queda mirándola. Vuela siempre dentro del sitio del gato (el recuadro que el motor le da
//   a su dibujo); de noche también vuela (es un cuento: la alumbra el gas). Lleva su sombra, chica, en el suelo.
// - **Se enrosca mientras una línea de oro dibuja la línea de látigo.** Sentado, ve encenderse una chispa de oro delante
//   de la nariz; se echa y se enrosca, y la chispa va dibujando en el aire, por delante y por encima de él, la línea de
//   látigo del estilo (la curva que se tuerce, se tiende y acaba en un rizo apretado), que brilla entera un momento y se
//   apaga mientras él cierra los ojos; al final se alza. La línea es luz: guarda su color de día y de noche y brilla más de
//   noche.
//
// Las dos cosas (la libélula y la línea) salen con la acción y se van con ella.

private val LI_CUERPO = Color(0xFF2F6E7A)
private val LI_CUERPO_LUZ = Color(0xFF5FA7A6)
private val LI_OJO = Color(0xFF3E8C6A)
private val LI_NERVIO = Color(0xFFC9A452)
private val LI_ALA = Color(0xFFE6E3EC)
private val LI_VERDE = Color(0xFF9FD8B8)
private val LA_ORO = Color(0xFFD2AE58)
private val LA_ORO_CLARO = Color(0xFFF2E2B0)
private val LA_DESTELLO = Color(0xFFFFF8E2)

// ---- Persigue una libélula (de pie, ocho cuadros).

private val PERSIGUE: List<Pose> = listOf(
    // 0. La ve rondarle la cabeza y la sigue con la mirada.
    Gatuno.DE_PIE.copy(cabeza = Offset(13.4f, -23.6f), morro = -0.35f, orejas = 1f, cola0 = 0.6f, cola1 = 0.9f, cola2 = 1.2f),
    // 1. Se agazapa, sin quitarle los ojos de encima.
    Pose(
        cadera = Offset(-7.2f, -13.2f), hombro = Offset(6.4f, -8.4f), cabeza = Offset(12.6f, -13.4f), morro = -0.3f,
        manoC = Offset(10.6f, 0f), manoL = Offset(12.2f, 0f), pieC = Offset(-10.2f, 0f), pieL = Offset(-8.4f, 0f),
        cola0 = 1.0f, cola1 = 1.4f, cola2 = 1.3f, orejas = 0.9f,
    ),
    // 2. Menea la grupa.
    Pose(
        cadera = Offset(-6.6f, -14f), hombro = Offset(6.4f, -8.4f), cabeza = Offset(12.6f, -13.6f), morro = -0.35f,
        manoC = Offset(10.6f, 0f), manoL = Offset(12.2f, 0f), pieC = Offset(-9.8f, 0f), pieL = Offset(-8.0f, 0f),
        cola0 = 1.3f, cola1 = 1.6f, cola2 = 1.9f, orejas = 0.9f,
    ),
    // 3. Se alza sobre las patas de atrás, con las manos en alto.
    Pose(
        cadera = Offset(-3.4f, -12.4f), hombro = Offset(1.6f, -24.2f), cabeza = Offset(5.2f, -31.4f), morro = -0.4f,
        manoC = Offset(8.8f, -33.4f), manoL = Offset(9.8f, -31f), pieC = Offset(-2.8f, 0f), pieL = Offset(-1.4f, 0f),
        cola0 = -0.6f, cola1 = -0.2f, cola2 = 0.3f, orejas = 1f,
    ),
    // 4. El zarpazo: una mano tendida hacia ella, la boca abierta.
    Pose(
        cadera = Offset(-3.2f, -12.6f), hombro = Offset(2.4f, -23.6f), cabeza = Offset(6.8f, -30.2f), morro = -0.3f, boca = 0.6f,
        manoC = Offset(14.4f, -31.6f), manoL = Offset(7.6f, -26f), pieC = Offset(-2.6f, 0f), pieL = Offset(-1.2f, 0f),
        cola0 = -0.4f, cola1 = 0.1f, cola2 = 0.7f, orejas = 0.8f,
    ),
    // 5. Cae a cuatro patas, con las manos por delante.
    Pose(
        cadera = Offset(-7f, -13.4f), hombro = Offset(7f, -12.4f), cabeza = Offset(13.6f, -17.6f), morro = -0.1f,
        manoC = Offset(11.8f, 0f), manoL = Offset(13.2f, 0f), pieC = Offset(-9.6f, 0f), pieL = Offset(-8f, 0f),
        cola0 = 0.9f, cola1 = 1.2f, cola2 = 1.6f, orejas = 0.85f,
    ),
    // 6. La mira irse y volver por encima de él.
    Gatuno.DE_PIE.copy(cabeza = Offset(12.6f, -24.2f), morro = -0.55f, orejas = 1f, cola0 = 0.8f, cola1 = 1.2f, cola2 = 1.9f),
    // 7. Se queda mirándola, con la cara hacia quien lo mira.
    Gatuno.DE_PIE.copy(cabeza = Offset(13f, -23.2f), morro = -0.3f, cara = 0.4f, cola0 = 0.9f, cola1 = 1.3f, cola2 = 1.7f),
)

internal fun poseLibelula(c: Int): Pose = PERSIGUE[Math.floorMod(c, 8)]

/** Dónde vuela la libélula en cada cuadro (siempre a menos de 30 del pie del gato y a menos de 50 de alto) y hacia dónde va, en grados. */
internal val VUELO: List<Offset> = listOf(
    Offset(21f, -34f), Offset(19f, -26.5f), Offset(16.5f, -29.5f), Offset(13.2f, -40.5f),
    Offset(21.5f, -44.5f), Offset(25.5f, -39.5f), Offset(18f, -47f), Offset(25f, -45f),
)
private val RUMBO = listOf(195f, 165f, 205f, 175f, -35f, 15f, 155f, 10f)

/** La libélula de cada cuadro, con su sombra en el suelo. */
internal val libelulaDelGato: DrawScope.(PuntosGato, LuzGato, Int) -> Unit = { _, luz, c ->
    val q = Math.floorMod(c, 8)
    val en = VUELO[q]
    clipRect(-60f, -80f, 60f, 0.3f) {
        val lejos = (1f + en.y / 70f).coerceIn(0.2f, 1f)
        drawOval(Color.Black.copy(alpha = 0.13f * lejos * (1f - 0.5f * luz.noche)), Offset(en.x - 1.2f, -1f), Size(4.4f, 0.9f))
    }
    translate(en.x, en.y) { rotate(RUMBO[q], Offset.Zero) { scale(1.2f, 1.2f, Offset.Zero) { libelula(luz, q % 2 == 0) } } }
}

/**
 * La libélula, vista desde arriba y algo de lado, con la cabeza hacia +x: el abdomen largo y fino con sus anillos de oro,
 * el tórax, la cabeza de ojos grandes y las cuatro alas de vidrio. [abiertas]: el batir (abiertas del todo o a medio
 * golpe, más cortas).
 */
private fun DrawScope.libelula(luz: LuzGato, abiertas: Boolean) {
    val cuerpo = luz.tono(LI_CUERPO); val cuerpoLuz = lerp(luz.tono(LI_CUERPO_LUZ), luz.brillo, 0.2f)
    val nervio = lerp(luz.tono(LI_NERVIO), LI_NERVIO, 0.3f)
    val ala = lerp(luz.tono(LI_ALA), LI_ALA, 0.35f)
    val largo = if (abiertas) 3.6f else 2.9f
    // Las alas: las de atrás, más anchas y algo hacia atrás; las de delante, hacia delante.
    for ((raiz, inclina, ancho) in listOf(Triple(-0.1f, -14f, 0.95f), Triple(0.5f, 12f, 0.82f))) for (lado in listOf(-1f, 1f)) {
        val a = (inclina * PI / 180f).toFloat()
        val d = Offset(sin(a), lado * cos(a)); val n = Offset(-d.y, d.x) * (ancho / 2f)
        val pie = Offset(raiz, 0.25f * lado); val punta = pie + d * largo
        val forma = Path().apply {
            moveTo(pie)
            cubicTo(pie + d * (largo * 0.3f) + n * 1.2f, punta + n * 1.0f - d * 0.4f, punta)
            cubicTo(punta - n * 0.9f - d * 0.5f, pie + d * (largo * 0.35f) - n * 0.8f, pie)
            close()
        }
        drawPath(forma, ala.copy(alpha = 0.5f))
        drawPath(forma, Brush.linearGradient(listOf(LI_VERDE.copy(alpha = 0.45f), NV_MALVA.copy(alpha = 0.4f), luz.brillo.copy(alpha = 0.3f)), pie, punta))
        drawLine(nervio.copy(alpha = 0.7f), pie + n * 0.6f, punta + n * 0.2f, 0.13f, StrokeCap.Round)
        drawCircle(luz.brillo.copy(alpha = 0.6f), 0.18f, punta - d * 0.5f + n * 0.3f)
    }
    // El abdomen, con sus anillos, y la punta en horquilla.
    drawLine(cuerpo, Offset(-4.6f, 0f), Offset(0f, 0f), 0.62f, StrokeCap.Round)
    drawLine(cuerpoLuz.copy(alpha = 0.7f), Offset(-4.2f, -0.12f), Offset(-0.3f, -0.12f), 0.2f, StrokeCap.Round)
    for (i in 1..4) drawLine(nervio, Offset(-0.9f * i, -0.3f), Offset(-0.9f * i, 0.3f), 0.16f)
    // El tórax, y la cabeza con sus dos ojos grandes.
    drawOval(cuerpo, Offset(-0.3f, -0.62f), Size(1.6f, 1.24f))
    drawOval(cuerpoLuz.copy(alpha = 0.7f), Offset(0f, -0.5f), Size(0.9f, 0.5f))
    drawCircle(luz.tono(LI_OJO), 0.48f, Offset(1.55f, -0.32f)); drawCircle(luz.tono(LI_OJO), 0.48f, Offset(1.55f, 0.32f))
    drawCircle(luz.brillo.copy(alpha = 0.8f), 0.15f, Offset(1.7f, -0.42f))
}

// ---- Se enrosca mientras una línea de oro dibuja la línea de látigo (sentado, ocho cuadros).

private val ENROSCA: List<Pose> = listOf(
    // 0. Sentado, ve encenderse la chispa delante de la nariz.
    Gatuno.SENTADO.copy(cabeza = Offset(5.4f, -24.8f), morro = 0.4f, cola2 = 2.6f),
    // 1. Se echa, mirándola.
    mezcla(Gatuno.SENTADO, Gatuno.ECHADO, 0.5f).copy(ojos = 0.85f, orejas = 0.9f, morro = 0.2f, colaDelante = false),
    // 2. Enroscado, la ve subir delante de él.
    Gatuno.ECHADO.copy(cabeza = Offset(11.4f, -6.2f), morro = 0.1f, ojos = 0.9f, orejas = 0.95f),
    // 3. Alza la cabeza y la sigue por encima.
    Gatuno.ECHADO.copy(cabeza = Offset(10.8f, -7.6f), morro = -0.3f, ojos = 1f, orejas = 1f),
    // 4. La línea, entera: la mira, y la punta de la cola se le mueve.
    Gatuno.ECHADO.copy(cabeza = Offset(10.6f, -7.8f), morro = -0.4f, ojos = 1f, orejas = 1f, cola2 = 3.5f),
    // 5. Se le cierran los ojos mientras se apaga.
    Gatuno.ECHADO.copy(cabeza = Offset(11f, -6.4f), morro = 0.15f, ojos = 0.4f, orejas = 0.7f),
    // 6. Dormido, enroscado.
    Gatuno.ECHADO,
    // 7. Se alza.
    mezcla(Gatuno.ECHADO, Gatuno.SENTADO, 0.4f).copy(ojos = 0.7f, orejas = 0.9f),
)

internal fun poseLatigo(c: Int): Pose = ENROSCA[Math.floorMod(c, 8)]

/**
 * La línea de látigo, en el aire, por delante y por encima del gato enroscado: nace delante de su nariz, sube, se vuelve
 * por encima de él con su doble curva y acaba detrás en un rizo apretado. Tramos de Bézier: (control, control, fin).
 */
private val LATIGO_DESDE = Offset(19f, -1.6f)
private val LATIGO: List<Triple<Offset, Offset, Offset>> = listOf(
    Triple(Offset(23f, -3f), Offset(24.2f, -10f), Offset(20f, -14f)),
    Triple(Offset(16f, -18f), Offset(9f, -23f), Offset(1f, -22f)),
    Triple(Offset(-7f, -21f), Offset(-12f, -27f), Offset(-18f, -26f)),
    Triple(Offset(-24f, -25f), Offset(-25f, -17f), Offset(-20f, -16.5f)),
    Triple(Offset(-16.5f, -16.2f), Offset(-16f, -20.5f), Offset(-18.8f, -21.2f)),
    Triple(Offset(-20.6f, -21.6f), Offset(-21.4f, -19.6f), Offset(-20.2f, -18.9f)),
)

/** La línea entera, en puntos repartidos por su largo (para dibujar solo el trozo que ya está trazado). */
internal val LATIGO_PUNTOS: List<Offset> = run {
    val crudos = ArrayList<Offset>()
    var a = LATIGO_DESDE
    for ((c1, c2, b) in LATIGO) {
        for (i in 0 until 40) {
            val t = i / 40f; val q = 1f - t
            crudos.add(a * (q * q * q) + c1 * (3f * q * q * t) + c2 * (3f * q * t * t) + b * (t * t * t))
        }
        a = b
    }
    crudos.add(a)
    // Se reparten por igual a lo largo.
    val acum = FloatArray(crudos.size)
    for (i in 1 until crudos.size) { val v = crudos[i] - crudos[i - 1]; acum[i] = acum[i - 1] + sqrt(v.x * v.x + v.y * v.y) }
    val total = acum.last(); val n = 160
    var j = 0
    (0..n).map { i ->
        val s = total * i / n
        while (j < crudos.size - 2 && acum[j + 1] < s) j++
        val u = ((s - acum[j]) / (acum[j + 1] - acum[j]).coerceAtLeast(0.0001f)).coerceIn(0f, 1f)
        crudos[j] + (crudos[j + 1] - crudos[j]) * u
    }
}

/** Cuánto de la línea está trazado en cada cuadro, y cuánto brilla. */
private val TRAZADO = listOf(0.04f, 0.3f, 0.56f, 0.82f, 1f, 1f, 1f, 0f)
private val ENCENDIDA = listOf(1f, 1f, 1f, 1f, 1f, 0.62f, 0.28f, 0f)

/** La línea de oro, trazada hasta donde toca, con su resplandor; la chispa en la punta mientras dibuja; el destello al cerrarse. */
internal val latigoDelGato: DrawScope.(PuntosGato, LuzGato, Int) -> Unit = { _, luz, c ->
    val q = Math.floorMod(c, 8)
    val luce = ENCENDIDA[q]
    if (luce > 0f) {
        val hasta = (TRAZADO[q] * (LATIGO_PUNTOS.size - 1)).toInt().coerceAtLeast(1)
        val oro = lerp(luz.tono(LA_ORO), LA_ORO, 0.65f)
        val claro = lerp(luz.tono(LA_ORO_CLARO), LA_ORO_CLARO, 0.7f)
        val halo = 0.16f + 0.16f * luz.noche
        for (pasada in 0..2) for (i in 0 until hasta) {
            val a = LATIGO_PUNTOS[i]; val b = LATIGO_PUNTOS[i + 1]
            val u = i / (LATIGO_PUNTOS.size - 1f)
            // Se hincha en la curva grande y se afina en el rizo, como un trazo de pluma.
            val grueso = 0.55f + 0.6f * sin(PI.toFloat() * (u * 0.9f + 0.05f))
            when (pasada) {
                0 -> drawLine(oro.copy(alpha = halo * luce), a, b, 2.6f * grueso + 0.8f, StrokeCap.Round)
                1 -> drawLine(oro.copy(alpha = 0.95f * luce), a, b, 1.0f * grueso, StrokeCap.Round)
                else -> drawLine(claro.copy(alpha = 0.85f * luce), a, b, 0.38f * grueso, StrokeCap.Round)
            }
        }
        val punta = LATIGO_PUNTOS[hasta]
        if (q < 4) chispa(punta, 1f, luz)
        if (q == 4) chispa(punta, 1.5f, luz)
    }
    // Al alzarse quedan tres motas de oro que se apagan donde estuvo el rizo.
    if (q == 7) for ((i, m) in listOf(Offset(-19f, -20f), Offset(-12f, -25f), Offset(4f, -23f)).withIndex()) {
        drawCircle(LA_ORO_CLARO.copy(alpha = 0.35f - 0.08f * i), 0.35f, m)
    }
}

/** La chispa: un punto de luz con su halo y cuatro rayos cortos. */
private fun DrawScope.chispa(c: Offset, grande: Float, luz: LuzGato) {
    drawCircle(LA_ORO.copy(alpha = 0.3f + 0.15f * luz.noche), 1.5f * grande, c)
    drawCircle(LA_DESTELLO, 0.62f * grande, c)
    for (i in 0 until 4) {
        val a = (PI / 4 + PI / 2 * i).toFloat()
        val d = Offset(cos(a), sin(a))
        drawLine(LA_DESTELLO.copy(alpha = 0.75f), c + d * (0.6f * grande), c + d * (2.2f * grande), 0.22f, StrokeCap.Round)
    }
}
