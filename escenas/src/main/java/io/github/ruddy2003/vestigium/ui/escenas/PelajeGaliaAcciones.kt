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
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.cubicTo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.moveTo
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

// =====================================================================
//  Las dos acciones del gato de Galia (ver `PelajeGalia.kt`)
// =====================================================================
//
// Las del de pixel (`gato21.py`) son «se esconde entre el muérdago» y otra con el casco; la del casco se cambia por la de
// su reflejo en el agua del manantial.
//
// - **Se esconde entre el muérdago.** En el suelo, delante de él, una rama de roble caída con su mata de muérdago: los
//   tallos se ahorquillan de dos en dos desde la rama, con un par de hojas alargadas de un verde amarillo en cada punta y
//   bayas blancas en las horquillas. La mira y la huele, se agazapa y mete la cabeza dentro: quedan fuera la grupa en alto,
//   la cola, que barre, y las puntas de las orejas (la mata se mece). Se alza detrás de ella y asoma por encima los ojos y
//   las orejas, vuelve la cara hacia quien lo mira, cierra los ojos porque le cae una baya y sale con una ramita en la
//   cabeza.
// - **Toca con la pata su reflejo en el agua del manantial** **[Diseño propio]**. Delante de él, un charco del agua del
//   manantial, que no se hiela (por eso vale en las cuatro estaciones), con su orilla de tierra mojada, el cielo en lo
//   de lejos y, en el agua, su reflejo: oscuro, con las orejas hacia abajo y los ojos encendidos. Se asoma, alza la pata,
//   toca el agua (salen los anillos, que deshacen el reflejo), la retira, se sacude las gotas y vuelve a mirar hasta que
//   el agua se calma. Se prefirió a la de acechar una golondrina: cabe en el motor como el paño de Arcontes (algo en el
//   suelo, delante, dibujado encima del gato), vale a todas horas y en todas las estaciones (las golondrinas se van en
//   invierno) y se lee a tamaño de teléfono.
//
// Las dos cosas (la rama y el charco) salen con la acción y se van con ella, como el paño de Arcontes.

private val MU_HOJA = Color(0xFF94AC58)
private val MU_HOJA_LUZ = Color(0xFFB8CA72)
private val MU_HOJA_OSC = Color(0xFF64803A)
private val MU_HONDO = Color(0xFF34461F)
private val MU_TALLO = Color(0xFF8C9A4A)
private val MU_BAYA = Color(0xFFF2EEDC)
private val MU_BAYA_OSC = Color(0xFFBDB698)
private val RA_CORTEZA = Color(0xFF6A6058)
private val RA_CORTEZA_LUZ = Color(0xFFA39888)
private val RA_CORTEZA_OSC = Color(0xFF3A332E)
private val RA_MADERA = Color(0xFFCDB68A)
private val RA_SECA = Color(0xFF8E6A3A)
private val RA_SECA_OSC = Color(0xFF5E4426)

// ---- Se esconde entre el muérdago (de pie, ocho cuadros).

/** De dónde nace la mata, en la rama, y su cogollo (lo hondo y espeso, que tapa la cabeza). */
private val NACE = Offset(18.8f, -2.6f)
private val COGOLLO = Offset(18.8f, -10.2f)
private const val COGOLLO_RX = 8.6f
private const val COGOLLO_RY = 8.0f
/** Cuánto se mece en cada cuadro (en grados): más mientras tiene la cabeza dentro. */
private val MECE = listOf(0f, 1.2f, 3.0f, -2.8f, 1.4f, 0f, 0.8f, 2.0f)

private val ESCONDE: List<Pose> = listOf(
    // 0. La mira y la huele.
    Gatuno.DE_PIE.copy(hombro = Offset(7.2f, -14.6f), cabeza = Offset(15.4f, -20.2f), morro = 0.3f, orejas = 0.95f, cola0 = 0.6f, cola1 = 0.5f, cola2 = 0.9f),
    // 1. Se agazapa y mete la nariz entre las hojas.
    Pose(
        cadera = Offset(-7.4f, -13.6f), hombro = Offset(7.2f, -9.6f), cabeza = Offset(15.2f, -13.4f), morro = 0.25f,
        manoC = Offset(10.8f, 0f), manoL = Offset(12.4f, 0f), pieC = Offset(-10.2f, 0f), pieL = Offset(-8.4f, 0f),
        cola0 = 1.0f, cola1 = 1.3f, cola2 = 1.1f, orejas = 0.8f,
    ),
    // 2. Dentro: quedan fuera la grupa, en alto, la cola, que barre, y las puntas de las orejas.
    Pose(
        cadera = Offset(-6.6f, -15.4f), hombro = Offset(9.0f, -9.4f), cabeza = Offset(18.2f, -10.8f), morro = 0.3f,
        manoC = Offset(12.8f, 0f), manoL = Offset(14.2f, 0f), pieC = Offset(-8.6f, 0f), pieL = Offset(-7f, 0f),
        cola0 = 1.35f, cola1 = 1.75f, cola2 = 2.1f, orejas = 0.35f,
    ),
    // 3. La cola barre hacia el otro lado; menea la grupa.
    Pose(
        cadera = Offset(-7.2f, -14.8f), hombro = Offset(9.0f, -9.4f), cabeza = Offset(18.4f, -11.0f), morro = 0.3f,
        manoC = Offset(12.8f, 0f), manoL = Offset(14.2f, 0f), pieC = Offset(-9.0f, 0f), pieL = Offset(-7.4f, 0f),
        cola0 = 1.15f, cola1 = 1.3f, cola2 = 0.8f, orejas = 0.35f,
    ),
    // 4. Se alza detrás y asoma por encima los ojos y las orejas.
    Pose(
        cadera = Offset(-5.6f, -14.8f), hombro = Offset(9.4f, -15.4f), cabeza = Offset(16.8f, -22.4f), morro = -0.05f,
        manoC = Offset(13.2f, 0f), manoL = Offset(14.6f, 0f), pieC = Offset(-8.4f, 0f), pieL = Offset(-6.8f, 0f),
        cola0 = 0.9f, cola1 = 1.2f, cola2 = 1.5f, orejas = 1f,
    ),
    // 5. Vuelve la cara hacia quien lo mira.
    Pose(
        cadera = Offset(-5.6f, -14.8f), hombro = Offset(9.4f, -15.4f), cabeza = Offset(16.4f, -22.6f), morro = -0.05f, cara = 0.55f,
        manoC = Offset(13.2f, 0f), manoL = Offset(14.6f, 0f), pieC = Offset(-8.4f, 0f), pieL = Offset(-6.8f, 0f),
        cola0 = 0.9f, cola1 = 1.25f, cola2 = 1.75f, orejas = 1f,
    ),
    // 6. Cierra los ojos: le cae una baya.
    Pose(
        cadera = Offset(-5.6f, -14.8f), hombro = Offset(9.4f, -15.2f), cabeza = Offset(16.6f, -22.0f), morro = 0.12f, ojos = 0f,
        manoC = Offset(13.2f, 0f), manoL = Offset(14.6f, 0f), pieC = Offset(-8.4f, 0f), pieL = Offset(-6.8f, 0f),
        cola0 = 0.9f, cola1 = 1.2f, cola2 = 1.4f, orejas = 0.45f,
    ),
    // 7. Sale, con una ramita en la cabeza.
    Gatuno.DE_PIE.copy(cabeza = Offset(13.4f, -22.6f), cara = 0.3f, cola0 = 0.9f, cola1 = 1.3f, cola2 = 1.8f),
)

internal fun poseMuerdago(c: Int): Pose = ESCONDE[Math.floorMod(c, 8)]

/** La rama caída con su mata delante del gato; al asomar, la mata no le tapa los ojos; la baya que cae; la ramita. */
internal val muerdagoDelGato: DrawScope.(PuntosGato, LuzGato, Int) -> Unit = { p, luz, c ->
    val q = Math.floorMod(c, 8)
    clipRect(-60f, -80f, 60f, 0.3f) {
        drawOval(Color.Black.copy(alpha = 0.2f), Offset(8.6f, -2.6f), Size(22.6f, 3.0f))
        withTransform({ rotate(MECE[q], NACE) }) { mata(luz, if (q in 4..6) p.cabeza else null) }
        rama(luz)
    }
    if (q == 6) bayaQueCae(luz, p.cabeza)
    if (q == 7) ramita(luz, p.cabeza)
}

/** Una hoja de muérdago: alargada, gruesa y de punta roma, que nace en [pie] y apunta a [ang]. */
private fun hojaMu(pie: Offset, ang: Float, largo: Float): Path {
    val d = Offset(cos(ang), sin(ang)); val n = Offset(-d.y, d.x) * (largo * 0.24f)
    val punta = pie + d * largo
    return Path().apply {
        moveTo(pie)
        cubicTo(pie + d * (largo * 0.3f) + n, punta - d * (largo * 0.14f) + n * 1.1f, punta)
        cubicTo(punta - d * (largo * 0.14f) - n * 1.1f, pie + d * (largo * 0.3f) - n, pie)
        close()
    }
}

/** Una hoja de roble, seca: con sus lóbulos redondos a cada lado. */
private fun hojaDeRoble(pie: Offset, ang: Float, largo: Float): Path {
    val d = Offset(cos(ang), sin(ang)); val n = Offset(-d.y, d.x)
    fun en(t: Float, w: Float) = pie + d * (largo * t) + n * (largo * w)
    return Path().apply {
        moveTo(pie)
        cubicTo(en(0.1f, 0.18f), en(0.2f, 0.3f), en(0.3f, 0.2f))
        cubicTo(en(0.36f, 0.36f), en(0.5f, 0.38f), en(0.56f, 0.22f))
        cubicTo(en(0.64f, 0.34f), en(0.8f, 0.3f), en(0.82f, 0.16f))
        cubicTo(en(0.92f, 0.2f), en(1.02f, 0.08f), en(1f, 0f))
        cubicTo(en(1.02f, -0.08f), en(0.92f, -0.2f), en(0.82f, -0.16f))
        cubicTo(en(0.8f, -0.3f), en(0.64f, -0.34f), en(0.56f, -0.22f))
        cubicTo(en(0.5f, -0.38f), en(0.36f, -0.36f), en(0.3f, -0.2f))
        cubicTo(en(0.2f, -0.3f), en(0.1f, -0.18f), pie)
        close()
    }
}

/**
 * La rama de roble caída: echada en el suelo, más gruesa del lado del corte, con su corteza, su luz arriba, el corte
 * claro con su corazón, una ramilla y dos hojas secas.
 */
private fun DrawScope.rama(luz: LuzGato) {
    val rama = Path().apply {
        moveTo(Offset(8.0f, -3.9f))
        cubicTo(Offset(14f, -4.0f), Offset(22f, -3.2f), Offset(30.4f, -2.1f))
        cubicTo(Offset(31.0f, -1.8f), Offset(31.0f, -0.8f), Offset(30.4f, -0.6f))
        cubicTo(Offset(22f, -0.3f), Offset(14f, -0.2f), Offset(8.0f, -0.2f))
        close()
    }
    drawPath(rama, luz.tono(RA_CORTEZA))
    clipPath(rama) {
        drawRect(Brush.verticalGradient(listOf(luz.tono(RA_CORTEZA_LUZ), Color.Transparent, luz.tono(RA_CORTEZA_OSC)), -4.0f, -0.2f), Offset(7f, -4.2f), Size(25f, 4.2f))
        for ((a, b) in listOf(10.4f to 14.6f, 16.2f to 21.0f, 23.0f to 27.4f)) drawLine(luz.tono(RA_CORTEZA_OSC).copy(alpha = 0.6f), Offset(a, -2.1f), Offset(b, -2.2f), 0.28f)
    }
    // La ramilla que sale hacia arriba, cortada.
    drawLine(luz.tono(RA_CORTEZA_OSC), Offset(26.0f, -2.6f), Offset(28.6f, -5.4f), 0.9f, StrokeCap.Round)
    drawLine(luz.tono(RA_CORTEZA_LUZ), Offset(25.9f, -2.8f), Offset(28.4f, -5.5f), 0.32f, StrokeCap.Round)
    // El corte de la punta rota: la madera clara con su corazón.
    drawOval(luz.tono(RA_CORTEZA_OSC), Offset(6.9f, -3.95f), Size(2.3f, 3.8f))
    drawOval(luz.tono(RA_MADERA), Offset(7.1f, -3.75f), Size(1.9f, 3.4f))
    drawOval(luz.tono(RA_SECA).copy(alpha = 0.6f), Offset(7.8f, -2.45f), Size(0.55f, 0.9f))
    // Dos hojas secas que le quedan en la punta de este lado.
    drawPath(hojaDeRoble(Offset(10.2f, -3.4f), -2.25f, 3.8f), luz.tono(RA_SECA_OSC))
    drawPath(hojaDeRoble(Offset(10.4f, -3.0f), -2.75f, 3.5f), luz.tono(RA_SECA))
}

/**
 * La mata, fija: los tallos que se ven (de, a, grueso; los primeros quedan dentro del cogollo), las puntas con su par de
 * hojas (dónde, hacia dónde) y las horquillas, con su par de hojas más chico.
 */
private class MataMu(val tallos: List<Triple<Offset, Offset, Float>>, val puntas: List<Pair<Offset, Float>>, val horquillas: List<Pair<Offset, Float>>)

/**
 * El muérdago se ahorquilla: de la rama salen once tallos en abanico, cada uno se parte en dos y cada uno de esos, otra
 * vez en dos; en cada horquilla y en cada punta, un par de hojas. Los de los lados, más cortos: queda una bola.
 */
private val MATA_MU: MataMu = run {
    val tallos = mutableListOf<Triple<Offset, Offset, Float>>(); val puntas = mutableListOf<Pair<Offset, Float>>(); val horquillas = mutableListOf<Pair<Offset, Float>>()
    fun crece(p: Offset, ang: Float, nivel: Int, largo: Float, semilla: Int) {
        val a = ang.coerceIn(-3.0f, -0.14f)
        val q = p + Offset(cos(a) * largo * 0.64f, sin(a) * largo)
        if (nivel > 0) tallos += Triple(p, q, 0.5f - nivel * 0.12f)
        if (nivel == 2) { puntas += q to a; return }
        if (nivel == 1) horquillas += q to a
        val j = ((semilla * 7) % 5 - 2) * 0.08f
        crece(q, a - 0.46f + j, nivel + 1, largo * 0.72f, semilla * 3 + 1)
        crece(q, a + 0.46f + j, nivel + 1, largo * 0.72f, semilla * 3 + 2)
    }
    for (i in 0 until 11) crece(NACE, (-PI / 2).toFloat() + (i - 5) * 0.27f, 0, 6.4f - abs(i - 5) * 0.32f + (i % 3) * 0.2f, i + 1)
    MataMu(tallos, puntas, horquillas)
}

/**
 * La mata de muérdago: el cogollo hondo (con su luz arriba), los tallos que se ahorquillan, las hojas de dos en dos (más
 * claras arriba, de donde viene la luz) y las bayas blancas en las horquillas. Si el gato asoma por encima ([cara] es el
 * centro de su cabeza), las hojas que le taparían los ojos se apartan.
 */
private fun DrawScope.mata(luz: LuzGato, cara: Offset?) {
    drawOval(Brush.verticalGradient(listOf(luz.tono(MU_HOJA_OSC), luz.tono(MU_HONDO)), COGOLLO.y - COGOLLO_RY, COGOLLO.y + COGOLLO_RY),
        Offset(COGOLLO.x - COGOLLO_RX, COGOLLO.y - COGOLLO_RY), Size(COGOLLO_RX * 2f, COGOLLO_RY * 2f))
    val tallo = luz.tono(lerp(MU_TALLO, MU_HONDO, 0.6f))
    for ((de, a, g) in MATA_MU.tallos) drawLine(tallo, de, a, g, StrokeCap.Round)
    val tonos = listOf(luz.tono(MU_HONDO), luz.tono(MU_HOJA_OSC), luz.tono(MU_HOJA), luz.tono(MU_HOJA_LUZ))
    // Lo que se aparta: la franja de los ojos del gato, delante de su cabeza.
    val ojos = cara?.let { Rect(it.x - 1.5f, it.y - 6f, it.x + 7.5f, it.y + 3.0f) }
    /** Un par de hojas en [en], abiertas a los lados de [ang], del tono que les da su altura (más claras arriba). */
    fun par(en: Offset, ang: Float, largo: Float, i: Int, sombra: Int) {
        val alto = ((NACE.y - en.y) / 16f).coerceIn(0f, 1f)
        val tono = (alto * 2.6f + (i % 3) * 0.4f).toInt().coerceIn(0, 3) - sombra
        for ((k, d) in listOf(-0.5f, 0.42f).withIndex()) {
            val l = largo - 0.3f * k
            val punta = en + Offset(cos(ang + d), sin(ang + d)) * l
            if (ojos != null && (ojos.contains(en) || ojos.contains(punta))) continue
            drawPath(hojaMu(en, ang + d, l), tonos[(tono - k).coerceIn(0, 3)])
        }
    }
    for ((i, h) in MATA_MU.horquillas.withIndex()) par(h.first, h.second, 2.8f, i, 1)
    // Las bayas, en algunas horquillas, de dos o tres: entre las hojas de dentro y las de fuera.
    for ((i, h) in MATA_MU.horquillas.withIndex()) {
        val en = h.first
        if (i % 4 != 1 || (ojos != null && ojos.contains(en))) continue
        for (b in listOf(en + Offset(-0.45f, -0.1f), en + Offset(0.45f, 0.15f), en + Offset(0f, 0.6f)).take(2 + i % 2)) {
            drawCircle(luz.tono(MU_BAYA_OSC), 0.6f, b + Offset(0.07f, 0.1f))
            drawCircle(luz.tono(MU_BAYA), 0.52f, b)
            drawCircle(lerp(luz.tono(MU_BAYA), luz.brillo, 0.6f), 0.17f, b + Offset(-0.17f, -0.17f))
        }
    }
    for ((i, pa) in MATA_MU.puntas.withIndex()) par(pa.first, pa.second, 3.4f, i, 0)
}

/** La baya que le cae en la frente al asomarse, con dos rayitas de caída. */
private fun DrawScope.bayaQueCae(luz: LuzGato, cabeza: Offset) {
    val b = cabeza + Offset(3.4f, -6.6f)
    val raya = lerp(luz.tono(MU_BAYA), luz.brillo, 0.4f).copy(alpha = 0.6f)
    drawLine(raya, b + Offset(-0.35f, -4.2f), b + Offset(-0.15f, -1.6f), 0.26f, StrokeCap.Round)
    drawLine(raya, b + Offset(0.55f, -3.4f), b + Offset(0.45f, -1.5f), 0.2f, StrokeCap.Round)
    drawCircle(luz.tono(MU_BAYA_OSC), 0.9f, b + Offset(0.08f, 0.1f))
    drawCircle(luz.tono(MU_BAYA), 0.8f, b)
    drawCircle(lerp(luz.tono(MU_BAYA), luz.brillo, 0.6f), 0.26f, b + Offset(-0.25f, -0.25f))
}

/** La ramita que se lleva en la cabeza: un tallo ahorquillado, dos pares de hojas y una baya, ladeada entre las orejas. */
private fun DrawScope.ramita(luz: LuzGato, cabeza: Offset) {
    val base = cabeza + Offset(0.6f, -6.0f)
    val tallo = luz.tono(MU_TALLO)
    val izq = base + Offset(-2.2f, -1.8f); val der = base + Offset(1.9f, -2.2f)
    drawLine(tallo, base, izq, 0.4f, StrokeCap.Round); drawLine(tallo, base, der, 0.4f, StrokeCap.Round)
    drawPath(hojaMu(izq, -2.6f, 2.8f), luz.tono(MU_HOJA_OSC)); drawPath(hojaMu(izq, -1.8f, 2.6f), luz.tono(MU_HOJA))
    drawPath(hojaMu(der, -0.6f, 2.8f), luz.tono(MU_HOJA)); drawPath(hojaMu(der, -1.3f, 2.6f), luz.tono(MU_HOJA_LUZ))
    drawCircle(luz.tono(MU_BAYA_OSC), 0.72f, base + Offset(0.15f, -0.5f))
    drawCircle(luz.tono(MU_BAYA), 0.62f, base + Offset(0.05f, -0.62f))
}

// ---- Toca con la pata su reflejo en el agua (sentado, ocho cuadros).

/** El charco: su centro y su tamaño; y dónde lo toca la pata. */
private val CHARCO = Offset(19.8f, -3.2f)
private const val CHARCO_RX = 9.8f
private const val CHARCO_RY = 2.9f
private val TOQUE = Offset(15.8f, -3.0f)

private val REFLEJO: List<Pose> = run {
    val s = Gatuno.SENTADO
    listOf(
        // 0. Mira el agua.
        s.copy(cabeza = Offset(5.8f, -25f), morro = 0.45f),
        // 1. Se asoma.
        s.copy(hombro = Offset(4.2f, -15f), cabeza = Offset(8.4f, -22.2f), morro = 0.62f, orejas = 0.95f),
        // 2. Alza la pata.
        s.copy(hombro = Offset(4.4f, -15f), cabeza = Offset(8.8f, -21.8f), morro = 0.62f, manoC = Offset(11.8f, -8.0f), orejas = 0.9f, cola2 = 2.5f),
        // 3. Toca el agua.
        s.copy(hombro = Offset(4.8f, -14.6f), cabeza = Offset(9.2f, -21.2f), morro = 0.7f, manoC = Offset(14.6f, -2.6f), orejas = 0.85f, cola2 = 2.6f),
        // 4. La retira, con las orejas atrás.
        s.copy(hombro = Offset(3.6f, -15.6f), cabeza = Offset(7.0f, -23.4f), morro = 0.4f, manoC = Offset(9.4f, -10.6f), orejas = 0.2f, ojos = 0.7f, cola2 = 2.9f),
        // 5. Se sacude las gotas.
        s.copy(hombro = Offset(3.4f, -15.8f), cabeza = Offset(6.6f, -23.8f), morro = 0.3f, manoC = Offset(8.4f, -13.0f), orejas = 0.4f, ojos = 0.35f, cola2 = 2.8f),
        // 6. Vuelve a mirar.
        s.copy(hombro = Offset(4.2f, -15f), cabeza = Offset(8.2f, -22.4f), morro = 0.62f, manoC = Offset(5.6f, 0f)),
        // 7. Se queda tranquilo, con el agua ya en calma.
        s.copy(cabeza = Offset(6.0f, -25.2f), morro = 0.5f, ojos = 0.6f, cola2 = 2.4f),
    )
}

internal fun poseReflejo(c: Int): Pose = REFLEJO[Math.floorMod(c, 8)]

/** Los anillos del agua en cada cuadro (sus radios), desde que la toca, y cuánto tiembla el reflejo. */
private val ANILLOS = listOf(emptyList(), emptyList(), emptyList(), listOf(1.2f), listOf(2.9f, 1.0f), listOf(4.6f, 2.5f), listOf(6.4f, 4.2f), listOf(8.2f))
private val TIEMBLA = listOf(0f, 0f, 0f, 0.6f, 0.9f, 0.65f, 0.35f, 0.12f)

private val AG_CIELO = Color(0xFFC4D2D6)
private val AG_HONDO = Color(0xFF4E5E66)
private val AG_ORILLA = Color(0xFF4E4030)
private val AG_PASTO = Color(0xFF6E8040)

/**
 * El charco con su reflejo, los anillos y las gotas. La pata de este lado no queda debajo del agua: el charco se pinta
 * a su alrededor (así, cuando lo toca, la pata queda encima y los anillos le salen por detrás).
 */
internal val aguaDelGato: DrawScope.(PuntosGato, LuzGato, Int) -> Unit = { p, luz, c ->
    val q = Math.floorMod(c, 8)
    val pose = REFLEJO[q]
    clipRect(-60f, -80f, 60f, 0.3f) {
        clipPath(PataGa(p).forma(0.15f), ClipOp.Difference) { charco(luz, pose, q) }
    }
    gotas(luz, p.manoC, q)
}

/** La forma del charco: un óvalo de orilla algo irregular. */
private fun formaCharco(): Path = Path().apply {
    val n = 16
    fun punto(i: Int): Offset {
        val a = i * 2f * PI.toFloat() / n
        val f = 1f + 0.05f * sin(i * 2.3f) + 0.04f * cos(i * 3.7f)
        return CHARCO + Offset(cos(a) * CHARCO_RX * f, sin(a) * CHARCO_RY * f)
    }
    fun medio(i: Int) = (punto(i) + punto(i + 1)) / 2f
    moveTo(medio(-1))
    for (i in 0 until n) { val a = medio(i - 1); val b = medio(i); val c = punto(i); cubicTo(a + (c - a) * 0.67f, b + (c - b) * 0.67f, b) }
    close()
}

private fun DrawScope.charco(luz: LuzGato, pose: Pose, q: Int) {
    val forma = formaCharco()
    // La tierra mojada de la orilla y dos matas de hierba.
    drawOval(luz.tono(AG_ORILLA).copy(alpha = 0.4f), Offset(CHARCO.x - CHARCO_RX - 1.4f, CHARCO.y - CHARCO_RY - 0.7f), Size(CHARCO_RX * 2f + 2.8f, CHARCO_RY * 2f + 1.4f))
    for ((x, alto) in listOf(10.6f to 2.6f, 29.0f to 2.2f)) for (j in -1..1) {
        drawLine(luz.tono(AG_PASTO), Offset(x + j * 0.45f, -1.4f), Offset(x + j * 1.0f + 0.2f, -1.4f - alto + abs(j) * 0.6f), 0.34f, StrokeCap.Round)
    }
    // El agua: lo de lejos copia el cielo; lo de cerca, lo hondo.
    drawPath(forma, Brush.verticalGradient(listOf(luz.tono(AG_CIELO), lerp(luz.tono(AG_CIELO), luz.tono(AG_HONDO), 0.5f), luz.tono(AG_HONDO)), CHARCO.y - CHARCO_RY, CHARCO.y + CHARCO_RY))
    clipPath(forma) {
        reflejo(luz, pose, q)
        // El brillo de la luz en lo de lejos.
        drawOval(luz.brillo.copy(alpha = 0.18f + 0.16f * luz.noche), Offset(CHARCO.x + 1.6f, CHARCO.y - CHARCO_RY + 0.3f), Size(6.0f, 0.8f))
        // Los anillos, claros por arriba y oscuros por abajo, que se apagan al abrirse.
        for (r in ANILLOS[q]) {
            val a = (1f - r / 9.5f).coerceIn(0.1f, 1f)
            val ry = r * 0.3f
            drawOval(luz.tono(AG_HONDO).copy(alpha = 0.55f * a), Offset(TOQUE.x - r, TOQUE.y - ry + 0.16f), Size(r * 2f, ry * 2f), style = Stroke(0.36f))
            drawOval(lerp(luz.tono(AG_CIELO), luz.brillo, 0.5f).copy(alpha = 0.85f * a), Offset(TOQUE.x - r, TOQUE.y - ry - 0.12f), Size(r * 2f, ry * 2f), style = Stroke(0.3f))
        }
    }
    drawPath(forma, luz.tono(AG_ORILLA).copy(alpha = 0.6f), style = Stroke(0.55f))
}

/**
 * Su reflejo en el agua, oscuro y de cabeza: el cuerpo, la cabeza con las orejas hacia abajo y, si mira el agua con los
 * ojos abiertos, sus dos ojos encendidos. Con los anillos tiembla, en tiras.
 */
private fun DrawScope.reflejo(luz: LuzGato, pose: Pose, q: Int) {
    val oscuro = luz.tono(lerp(GA_MANTO, Color.Black, 0.5f))
    val c = Offset((pose.cabeza.x + 7.4f).coerceIn(14.6f, 17.4f), CHARCO.y - 0.9f)
    val mira = pose.morro > 0.35f && pose.ojos > 0.3f
    val ojo = lerp(lerp(luz.tono(GA_OJOS), GA_OJOS, 0.5f + 0.5f * luz.noche), Color.White, 0.2f)
    fun figura() {
        drawOval(oscuro.copy(alpha = 0.45f), Offset(c.x - 9.0f, c.y - 1.8f), Size(7.0f, 2.6f))
        drawOval(oscuro.copy(alpha = 0.8f), Offset(c.x - 3.0f, c.y - 1.3f), Size(6.0f, 2.6f))
        for (lado in listOf(-1f, 1f)) {
            val b = c + Offset(1.6f * lado, 0.9f)
            drawPath(Path().apply { moveTo(b + Offset(-0.85f, 0f)); cubicTo(b + Offset(-0.6f, 0.7f), b + Offset(0.25f * lado, 1.3f), b + Offset(0.4f * lado, 1.7f)); cubicTo(b + Offset(0.6f, 1.0f), b + Offset(0.85f, 0.4f), b + Offset(0.85f, 0f)); close() }, oscuro.copy(alpha = 0.8f))
        }
        if (mira) for (lado in listOf(-1f, 1f)) drawOval(ojo.copy(alpha = 0.9f), Offset(c.x + 0.95f * lado - 0.45f, c.y - 0.1f), Size(0.9f, 0.5f))
    }
    val tiembla = TIEMBLA[q]
    if (tiembla <= 0f) { figura(); return }
    for (j in 0 until 10) {
        val y0 = CHARCO.y - CHARCO_RY + j * 0.6f
        clipRect(0f, y0, 40f, y0 + 0.6f) { withTransform({ translate(sin(j * 1.7f + q * 1.3f) * tiembla, 0f) }) { figura() } }
    }
}

/** Las gotas que caen de la pata al retirarla, y las que salen al sacudirla. */
private fun DrawScope.gotas(luz: LuzGato, mano: Offset, q: Int) {
    val donde = when (q) {
        4 -> listOf(Offset(1.4f, 2.8f), Offset(2.2f, 5.0f), Offset(0.8f, 7.0f))
        5 -> listOf(Offset(-2.6f, -1.6f), Offset(3.0f, -2.0f), Offset(3.8f, 0.4f), Offset(-1.8f, 1.4f))
        else -> emptyList()
    }
    val agua = lerp(luz.tono(AG_CIELO), luz.brillo, 0.35f)
    for ((i, d) in donde.withIndex()) {
        val g = mano + d
        if (g.y > -0.4f) continue
        if (q == 5) drawLine(agua.copy(alpha = 0.45f), g - d * 0.2f, g, 0.22f, StrokeCap.Round)
        drawCircle(luz.tono(AG_HONDO).copy(alpha = 0.6f), 0.44f + 0.05f * (i % 2), g + Offset(0.06f, 0.08f))
        drawCircle(agua, 0.38f + 0.05f * (i % 2), g)
    }
}
