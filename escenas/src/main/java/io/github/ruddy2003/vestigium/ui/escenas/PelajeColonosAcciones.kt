package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.cubicTo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.lineTo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.moveTo
import kotlin.math.cos
import kotlin.math.sin

// =====================================================================
//  Las dos acciones del gato de Colonos (ver `PelajeColonos.kt`)
// =====================================================================
//
// **[Diseño propio]**: el de pixel solo ondea una bandera (la del calendario, que aquí no va). Sus dos acciones salen del
// cuento, del oficio de levantar el pueblo con lo que se encuentra:
// - «clava una tabla» (sentado): una tabla rescatada, gris de sol y con restos de pintura azul, tendida delante sobre una
//   piedra y un tocón; la sujeta con una mano y con la otra le da al clavo con un martillo hecho de dos (la cabeza de uno,
//   oscura y con su orejeta, y un mango claro de otro, atado con alambre). Dos golpes: el clavo baja, salta la astilla.
// - «toca la bombona» (sentado): la bombona chica de la plaza («un golpe, a comer; muchos, ven»), colgada de un travesaño
//   corto que descansa en dos horquetas de sauce, a la altura de su cara, como la olla del fuego y no como una horca. Le
//   da con la mano, la bombona se mece y suena (dos golpes).

private val TABLA_GRIS = Color(0xFF8A7D6C)
private val TABLA_LUZ = Color(0xFFB9AD99)
private val TABLA_HONDA = Color(0xFF5B5247)
private val PINTURA = Color(0xFF4D6E92)
private val MANGO = Color(0xFFD2B98C)
private val MANGO_HONDO = Color(0xFF8C7450)
private val HIERRO_CO = Color(0xFF3A383C)
private val HIERRO_CO_LUZ = Color(0xFF8E8C92)
private val OXIDO_CO = Color(0xFF94532F)
private val CLAVO = Color(0xFF77726C)
private val ASTILLA = Color(0xFFD9B884)
private val PIEDRA_CO = Color(0xFF9B978E)
private val PIEDRA_CO_HONDA = Color(0xFF66625A)
private val SAUCE_CO = Color(0xFF8C8466)
private val SAUCE_CO_LUZ = Color(0xFFC4BC9A)
private val SAUCE_CO_HONDO = Color(0xFF4F4A38)
private val CORDEL_CO = Color(0xFFCDB98E)
private val BOMBONA = Color(0xFFAB5F48)
private val CAL_CO = Color(0xFFEAE5D8)
private val SOMBRA_CO = Color(0xFF241C3A)

// ---- Clava una tabla (sentado).

/** Dónde tiene la mano del martillo en cada cuadro, hacia dónde apunta el mango (radianes) y cuánto asoma el clavo. */
private val MANO_TABLA = listOf(Offset(9.2f, -9.3f), Offset(11.2f, -17.8f), Offset(12.6f, -24.4f), Offset(9.2f, -8.3f), Offset(11f, -16.8f), Offset(12.4f, -23.8f), Offset(9.2f, -7.4f), Offset(8f, -9.6f))
private val MANGO_TABLA = listOf(0f, -0.9f, -1.4f, 0f, -0.85f, -1.35f, 0f, -0.35f)
private val CLAVO_FUERA = listOf(2.2f, 2.2f, 2.2f, 1.2f, 1.2f, 1.2f, 0.3f, 0.3f)
private const val CLAVO_X = 15.8f
private const val LARGO_MANGO = 6.6f
/** La tabla: de dónde a dónde, su cara de arriba (de la orilla de atrás a la de delante) y su canto. */
private const val TABLA_IZQ = 8.8f
private const val TABLA_DER = 26f
private const val CARA_ATRAS = -5.6f
private const val CARA_DELANTE = -4.6f
private const val CANTO = -2.8f

private fun golpeTabla(q: Int) = q == 3 || q == 6

/** Dónde la sujeta con la otra mano: sobre la tabla, a la izquierda del clavo. */
private val SUJETA = Offset(12.8f, -5.4f)

internal fun poseTabla(c: Int): Pose {
    val q = Math.floorMod(c, 8)
    val golpe = golpeTabla(q)
    return Gatuno.SENTADO.copy(
        cabeza = if (q == 7) Offset(5.2f, -25.8f) else Offset(5.8f, -25.2f), morro = listOf(0.55f, 0.4f, 0.3f, 0.6f, 0.4f, 0.3f, 0.6f, 0.25f)[q],
        ojos = if (golpe) 0.35f else if (q == 7) 0.45f else 0.95f, orejas = if (golpe) 0.55f else 1f,
        manoC = MANO_TABLA[q], manoL = SUJETA, cola2 = listOf(2.3f, 2.4f, 2.6f, 2.2f, 2.4f, 2.6f, 2.2f, 2.8f)[q],
    )
}

/** La tabla sobre la piedra y el tocón, el clavo, el martillo en la mano y, al dar el golpe, la astilla que salta. */
internal val tablaDelGato: DrawScope.(PuntosGato, LuzGato, Int) -> Unit = { _, luz, c ->
    val q = Math.floorMod(c, 8)
    clipRect(-60f, -80f, 60f, 0.2f) {
        drawOval(SOMBRA_CO.copy(alpha = 0.22f), Offset(TABLA_IZQ - 0.6f, -0.9f), Size(TABLA_DER - TABLA_IZQ + 1.4f, 1.1f))
        apoyos(luz)
        tabla(luz)
        clavo(luz, CLAVO_FUERA[q])
        dedosCo(luz, SUJETA + Offset(0f, -0.2f), 1.1f)
        if (golpeTabla(q)) golpeDelMartillo(luz, q)
        martillo(luz, MANO_TABLA[q], MANGO_TABLA[q])
        dedosCo(luz, MANO_TABLA[q] + Offset(0.1f, -0.1f), 1.2f)
    }
}

/** La piedra plana de la izquierda y el tocón de la derecha, con su cara de anillos. */
private fun DrawScope.apoyos(luz: LuzGato) {
    val piedra = redondaCo(listOf(Offset(9.6f, 0f), Offset(9.9f, -2.6f), Offset(11.8f, -3f), Offset(13.6f, -2.5f), Offset(14f, 0f)))
    drawPath(piedra, ladoDeLuzCo(luz, luz.tono(PIEDRA_CO_HONDA), luz.tono(PIEDRA_CO), luz.tono(lerp(PIEDRA_CO, CAL_CO, 0.4f)), 9.6f, 14f))
    val x0 = 21.6f; val x1 = 25.2f
    drawRect(ladoDeLuzCo(luz, luz.tono(SAUCE_CO_HONDO), luz.tono(SAUCE_CO), luz.tono(SAUCE_CO_LUZ), x0, x1), Offset(x0, CANTO), Size(x1 - x0, -CANTO))
    val cara = Offset((x0 + x1) / 2f, CANTO / 2f)
    drawOval(luz.tono(lerp(ASTILLA, SAUCE_CO, 0.3f)), Offset(cara.x - 1.45f, cara.y - 1.35f), Size(2.9f, 2.7f))
    for (r in listOf(0.5f, 0.95f)) drawOval(luz.tono(MANGO_HONDO).copy(alpha = 0.6f), Offset(cara.x - r, cara.y - r * 0.93f), Size(r * 2f, r * 1.86f), style = Stroke(0.18f))
}

/** La tabla: la cara de arriba con su luz, el canto con su veta, la pintura azul que le queda, una grieta y un agujero viejo. */
private fun DrawScope.tabla(luz: LuzGato) {
    val arriba = Path().apply { moveTo(TABLA_IZQ + 0.3f, CARA_ATRAS); lineTo(TABLA_DER, CARA_ATRAS + 0.1f); lineTo(TABLA_DER - 0.2f, CARA_DELANTE); lineTo(TABLA_IZQ, CARA_DELANTE); close() }
    val canto = Path().apply { moveTo(TABLA_IZQ, CARA_DELANTE); lineTo(TABLA_DER - 0.2f, CARA_DELANTE); lineTo(TABLA_DER - 0.3f, CANTO); cubicTo(Offset(TABLA_DER - 0.8f, CANTO - 0.5f), Offset(TABLA_DER - 1.3f, CANTO + 0.1f), Offset(TABLA_DER - 1.8f, CANTO)); lineTo(TABLA_IZQ + 0.1f, CANTO); close() }
    drawPath(arriba, luz.tono(TABLA_LUZ))
    drawLine(luz.tono(lerp(TABLA_LUZ, CAL_CO, 0.6f)), Offset(TABLA_IZQ + 0.4f, CARA_ATRAS + 0.15f), Offset(TABLA_DER - 0.3f, CARA_ATRAS + 0.25f), 0.25f)
    drawPath(canto, luz.tono(TABLA_GRIS))
    clipPath(canto) {
        drawRect(luz.tono(PINTURA).copy(alpha = 0.85f), Offset(17.4f, CARA_DELANTE), Size(5.2f, CANTO - CARA_DELANTE))
        drawRect(luz.tono(TABLA_GRIS), Offset(19.2f, CARA_DELANTE + 0.6f), Size(1.4f, 0.6f))
        for (dy in listOf(0.5f, 1.1f)) drawLine(luz.tono(TABLA_HONDA).copy(alpha = 0.5f), Offset(TABLA_IZQ, CARA_DELANTE + dy), Offset(TABLA_DER, CARA_DELANTE + dy + 0.05f), 0.16f)
    }
    drawLine(luz.tono(TABLA_HONDA), Offset(TABLA_IZQ, CARA_DELANTE), Offset(TABLA_DER - 0.2f, CARA_DELANTE), 0.22f)
    // La grieta de la punta y el agujero de un clavo viejo.
    drawLine(luz.tono(TABLA_HONDA), Offset(TABLA_DER - 0.1f, CARA_ATRAS + 0.4f), Offset(TABLA_DER - 3.4f, CARA_ATRAS + 0.5f), 0.22f, StrokeCap.Round)
    drawCircle(luz.tono(TABLA_HONDA), 0.22f, Offset(10.6f, (CARA_ATRAS + CARA_DELANTE) / 2f))
    drawPath(Path().apply { addPath(arriba); addPath(canto) }, luz.tono(TABLA_HONDA).copy(alpha = 0.6f), style = Stroke(0.2f))
}

/** El clavo: la caña que asoma de la tabla y la cabeza. */
private fun DrawScope.clavo(luz: LuzGato, fuera: Float) {
    val pie = Offset(CLAVO_X, (CARA_ATRAS + CARA_DELANTE) / 2f)
    val cabeza = pie + Offset(0f, -fuera)
    drawLine(luz.tono(CLAVO), pie, cabeza, 0.34f)
    drawLine(luz.tono(HIERRO_CO_LUZ).copy(alpha = 0.7f), pie + Offset(-0.08f, 0f), cabeza + Offset(-0.08f, 0f), 0.12f)
    drawOval(luz.tono(HIERRO_CO), Offset(cabeza.x - 0.5f, cabeza.y - 0.2f), Size(1f, 0.36f))
}

/**
 * El martillo hecho de dos: el mango claro que sale de la mano hacia [a] (radianes), atado con alambre bajo la cabeza, y la
 * cabeza de hierro oscura, con la boca hacia abajo cuando el mango está tendido y la orejeta curva del otro lado.
 */
private fun DrawScope.martillo(luz: LuzGato, mano: Offset, a: Float) {
    val d = Offset(cos(a), sin(a)); val n = Offset(-d.y, d.x)
    val ojo = mano + d * LARGO_MANGO
    drawLine(luz.tono(MANGO_HONDO), mano - d * 1.1f, ojo + d * 0.6f, 0.85f, StrokeCap.Round)
    drawLine(luz.tono(MANGO), mano - d * 1.1f - n * 0.12f, ojo + d * 0.6f - n * 0.12f, 0.5f, StrokeCap.Round)
    for (j in 0..1) { val o = ojo - d * (1.1f + j * 0.45f); drawLine(luz.tono(HIERRO_CO), o + n * 0.55f, o - n * 0.55f, 0.28f) }
    val hierro = luz.tono(HIERRO_CO); val filo = luz.tono(HIERRO_CO_LUZ)
    // La orejeta: curva, hacia atrás.
    drawPath(Path().apply { moveTo(ojo - n * 0.4f); cubicTo(ojo - n * 1.5f, ojo - n * 2.4f - d * 0.4f, ojo - n * 2.9f - d * 1.4f) }, hierro, style = Stroke(1.2f, cap = StrokeCap.Round))
    // El ojo y la boca, más ancha.
    drawPath(Path().apply { moveTo(ojo - n * 0.8f + d * 0.9f); lineTo(ojo + n * 0.7f + d * 0.85f); lineTo(ojo + n * 1.3f + d * 0.7f); lineTo(ojo + n * 2.1f + d * 1f); lineTo(ojo + n * 2.1f - d * 1f); lineTo(ojo + n * 1.3f - d * 0.7f); lineTo(ojo + n * 0.7f - d * 0.85f); lineTo(ojo - n * 0.8f - d * 0.9f); close() }, hierro)
    drawLine(filo.copy(alpha = 0.8f), ojo + n * 2f + d * 0.85f, ojo + n * 2f - d * 0.85f, 0.25f)
    drawLine(filo.copy(alpha = 0.5f), ojo - n * 0.5f + d * 0.5f, ojo + n * 1.2f + d * 0.45f, 0.2f)
    drawCircle(luz.tono(OXIDO_CO).copy(alpha = 0.7f), 0.3f, ojo + n * 0.2f - d * 0.3f)
}

/** El golpe: la estela del martillo al bajar y la astilla y el polvo que saltan del clavo. Su propia luz, no. */
private fun DrawScope.golpeDelMartillo(luz: LuzGato, q: Int) {
    val mano = MANO_TABLA[q]
    for ((i, r) in listOf(LARGO_MANGO + 1.4f, LARGO_MANGO + 2.6f).withIndex()) {
        drawArc(luz.tono(CAL_CO).copy(alpha = 0.45f - 0.15f * i), -72f, 58f, false, Offset(mano.x - r, mano.y - r), Size(r * 2f, r * 2f), style = Stroke(0.35f, cap = StrokeCap.Round))
    }
    val o = Offset(CLAVO_X, (CARA_ATRAS + CARA_DELANTE) / 2f - CLAVO_FUERA[q])
    for ((ang, l) in listOf(-2.7f to 1.8f, -2.2f to 1.3f, -0.9f to 1.5f, -0.4f to 2f)) {
        val v = Offset(cos(ang), sin(ang))
        drawLine(luz.tono(ASTILLA), o + v * 1.1f, o + v * (1.1f + l), 0.3f, StrokeCap.Round)
    }
    for (dx in listOf(-2.2f, 2.4f)) drawOval(luz.tono(CAL_CO).copy(alpha = 0.35f), Offset(CLAVO_X + dx - 0.9f, CARA_ATRAS - 0.9f), Size(1.8f, 1.1f))
}

// ---- Toca la bombona (sentado).

/** El travesaño en sus dos horquetas y de dónde cuelga la bombona. */
private const val HORQUETA_CERCA = 14.8f
private const val HORQUETA_LEJOS = 26.4f
private const val TRAVESANO = -27f
private val GANCHO = Offset(20.4f, -26.6f)

/** Dónde tiene la mano en cada cuadro y cuánto se mece la bombona (grados; negativo, hacia fuera). */
private val MANO_BOMBONA = listOf(Offset(5f, 0f), Offset(11f, -19f), Offset(18.3f, -21.6f), Offset(13f, -17.5f), Offset(9f, -13f), Offset(18.2f, -21f), Offset(12f, -16.5f), Offset(6.2f, 0f))
private val MECE_BOMBONA = listOf(2f, 1.5f, -8f, -15f, 9f, -9f, -13f, 6f)
private fun golpeBombona(q: Int) = q == 2 || q == 5

internal fun poseBombona(c: Int): Pose {
    val q = Math.floorMod(c, 8)
    val golpe = golpeBombona(q)
    return Gatuno.SENTADO.copy(
        cabeza = Offset(5.2f, -26.2f), morro = listOf(-0.3f, -0.15f, 0f, -0.05f, -0.2f, 0f, -0.05f, -0.1f)[q],
        ojos = if (golpe) 0.45f else if (q == 7) 0.55f else 1f, orejas = listOf(1f, 1f, 0.5f, 0.1f, 0.7f, 0.5f, 0.2f, 1f)[q],
        manoC = MANO_BOMBONA[q], cola2 = listOf(2.3f, 2.4f, 2.2f, 2.5f, 2.6f, 2.2f, 2.5f, 2.8f)[q],
    )
}

/** Las dos horquetas con el travesaño, la bombona colgada que se mece y, al darle, cómo suena. */
internal val bombonaDelGato: DrawScope.(PuntosGato, LuzGato, Int) -> Unit = { _, luz, c ->
    val q = Math.floorMod(c, 8)
    clipRect(-60f, -80f, 60f, 0.2f) {
        horqueta(luz, HORQUETA_LEJOS, 0.8f)
        rotate(MECE_BOMBONA[q], GANCHO) { bombona(luz) }
        travesano(luz)
        horqueta(luz, HORQUETA_CERCA, -0.9f)
        if (golpeBombona(q) || golpeBombona(q - 1)) suena(luz, golpeBombona(q))
        if (golpeBombona(q)) dedosCo(luz, MANO_BOMBONA[q] + Offset(0.2f, 0f), 1.2f)
    }
}

/** Una horqueta de sauce clavada en el suelo: el palo, algo inclinado, y sus dos puntas, con el cordel que ata el travesaño. */
private fun DrawScope.horqueta(luz: LuzGato, x: Float, inclina: Float) {
    val pie = Offset(x, 0.2f); val cruz = Offset(x + inclina, TRAVESANO + 1.2f)
    val honda = luz.tono(SAUCE_CO_HONDO); val sauce = luz.tono(SAUCE_CO); val clara = luz.tono(SAUCE_CO_LUZ)
    drawLine(honda, pie, cruz, 0.95f, StrokeCap.Round)
    drawLine(sauce, pie + Offset(-0.12f, 0f), cruz + Offset(-0.1f, 0f), 0.55f, StrokeCap.Round)
    drawLine(clara.copy(alpha = 0.6f), pie + Offset(if (luz.rayo.lat >= 0f) 0.22f else -0.22f, 0f), cruz + Offset(if (luz.rayo.lat >= 0f) 0.18f else -0.18f, 0f), 0.18f)
    for (punta in listOf(cruz + Offset(-1.2f, -2.9f), cruz + Offset(1.4f, -2.8f))) {
        drawLine(honda, cruz, punta, 0.7f, StrokeCap.Round)
        drawLine(sauce, cruz, punta + Offset(-0.05f, 0.1f), 0.38f, StrokeCap.Round)
    }
    drawLine(luz.tono(CORDEL_CO), cruz + Offset(-0.7f, -0.5f), cruz + Offset(0.7f, -1.6f), 0.3f, StrokeCap.Round)
    drawLine(luz.tono(CORDEL_CO), cruz + Offset(-0.7f, -1.4f), cruz + Offset(0.7f, -0.3f), 0.3f, StrokeCap.Round)
}

/** El travesaño: un palo torcido, con su corteza, su lado de luz y la punta cortada, clara. */
private fun DrawScope.travesano(luz: LuzGato) {
    val a = Offset(HORQUETA_CERCA - 2f, TRAVESANO + 0.1f); val b = Offset(HORQUETA_LEJOS + 2f, TRAVESANO - 0.2f)
    val palo = Path().apply { moveTo(a); cubicTo(Offset(17f, TRAVESANO - 0.5f), Offset(22f, TRAVESANO + 0.4f), b) }
    drawPath(palo, luz.tono(SAUCE_CO_HONDO), style = Stroke(1.15f, cap = StrokeCap.Round))
    drawPath(palo, luz.tono(SAUCE_CO), style = Stroke(0.7f, cap = StrokeCap.Round))
    drawPath(Path().apply { addPath(palo, Offset(0f, -0.28f)) }, luz.tono(SAUCE_CO_LUZ).copy(alpha = 0.6f), style = Stroke(0.2f, cap = StrokeCap.Round))
    drawOval(luz.tono(ASTILLA), Offset(a.x - 0.55f, a.y - 0.55f), Size(0.7f, 1.1f))
    // El alambre que da la vuelta al travesaño y baja al cuello de la bombona.
    drawOval(luz.tono(HIERRO_CO), Offset(GANCHO.x - 0.55f, TRAVESANO - 0.75f), Size(1.1f, 1.6f), style = Stroke(0.22f))
}

/**
 * La bombona chica, colgada de [GANCHO] por la llave: el aro que protege la llave, con su agujero de asa, y el cuerpo, un
 * cilindro de hombros redondos cortado por abajo, rojo desteñido, con su costura de en medio, una abolladura y el óxido
 * del borde cortado.
 */
private fun DrawScope.bombona(luz: LuzGato) {
    val g = GANCHO; val w = 1.9f; val arriba = g.y + 2.4f; val abajo = g.y + 9.8f
    val rojo = BOMBONA
    val hondo = luz.tono(lerp(rojo, HIERRO_CO, 0.55f))
    val tonos = ladoDeLuzCo(luz, luz.tono(lerp(rojo, HIERRO_CO, 0.4f)), luz.tono(rojo), luz.tono(lerp(rojo, Color.White, 0.32f)), g.x - w, g.x + w)
    drawLine(luz.tono(HIERRO_CO), g, g + Offset(0f, 0.9f), 0.22f)
    drawRect(luz.tono(HIERRO_CO), Offset(g.x - 0.35f, g.y + 0.8f), Size(0.7f, 1f))
    // El aro de la llave, con el agujero para agarrarla.
    drawRoundRect(tonos, Offset(g.x - 1.3f, g.y + 1f), Size(2.6f, 1.7f), CornerRadius(0.35f))
    drawRoundRect(hondo, Offset(g.x - 0.75f, g.y + 1.35f), Size(1.5f, 0.6f), CornerRadius(0.3f))
    val cuerpo = Path().apply {
        moveTo(g.x - w, abajo); lineTo(g.x - w, arriba + 1.6f)
        cubicTo(Offset(g.x - w, arriba + 0.2f), Offset(g.x - 0.9f, arriba), Offset(g.x, arriba))
        cubicTo(Offset(g.x + 0.9f, arriba), Offset(g.x + w, arriba + 0.2f), Offset(g.x + w, arriba + 1.6f))
        lineTo(g.x + w, abajo); close()
    }
    drawPath(cuerpo, tonos)
    clipPath(cuerpo) {
        val medio = (arriba + abajo) / 2f + 0.4f
        drawLine(hondo.copy(alpha = 0.8f), Offset(g.x - w, medio), Offset(g.x + w, medio), 0.22f)
        drawLine(luz.tono(lerp(rojo, Color.White, 0.4f)).copy(alpha = 0.5f), Offset(g.x - w, medio + 0.25f), Offset(g.x + w, medio + 0.25f), 0.12f)
        drawOval(hondo.copy(alpha = 0.7f), Offset(g.x - 1.2f, medio + 1f), Size(1.1f, 0.9f))
        drawRect(luz.tono(OXIDO_CO), Offset(g.x - w, abajo - 0.55f), Size(w * 2f, 0.55f))
        for ((dx, dy) in listOf(1f to -1.3f, -0.5f to -1f, 0.8f to -6.2f)) drawCircle(luz.tono(OXIDO_CO).copy(alpha = 0.7f), 0.2f, Offset(g.x + dx, abajo + dy))
    }
    drawPath(cuerpo, hondo.copy(alpha = 0.6f), style = Stroke(0.2f))
}

/** Cómo suena: tres arcos a cada lado de la bombona, claros, que se abren y se apagan al cuadro siguiente. */
private fun DrawScope.suena(luz: LuzGato, recien: Boolean) {
    val c = GANCHO + Offset(0f, 6f)
    val fuerza = if (recien) 0.8f else 0.4f
    val abre = if (recien) 0f else 1.2f
    for ((i, r) in listOf(3.6f, 4.8f, 6f).withIndex()) {
        val rr = r + abre
        val color = luz.tono(CAL_CO).copy(alpha = fuerza * (1f - 0.22f * i))
        drawArc(color, -38f, 76f, false, Offset(c.x - rr, c.y - rr), Size(rr * 2f, rr * 2f), style = Stroke(0.4f, cap = StrokeCap.Round))
        if (i < 2) drawArc(color, 200f, 40f, false, Offset(c.x - rr, c.y - rr - 1f), Size(rr * 2f, rr * 2f), style = Stroke(0.35f, cap = StrokeCap.Round))
    }
}

/** Las dos acciones del gato de Colonos. Van al final: usan lo de arriba, que tiene que estar listo antes. */
internal val ACCIONES_COLONOS = listOf(
    EspecialGato("clava una tabla", true, 8, ::poseTabla, tablaDelGato),
    EspecialGato("toca la bombona", true, 8, ::poseBombona, bombonaDelGato),
)
