package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.lineTo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.moveTo
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// =====================================================================
//  Las dos acciones del gato de Psicodelia (ver `PelajePsicodelia.kt`)
// =====================================================================
//
// - **Persigue una mancha de luz líquida por las tablas** (de pie). **[Cambiada]**: la del de pixel es «persigue las manchas de luz
//   líquida que se mueven por la pared», y esas son las del retroproyector de la sala de baile. En el rellano no hay pared ni
//   retroproyector: la mancha es una sola y va por el suelo, la luz que pasa por las botellas de leche del antepecho (de noche, la de la
//   lámpara del porche, que se mece). Tiene la misma forma, con lóbulos que se deforman, y la orilla de dos colores, como toda luz que
//   pasa por un vidrio. Él se agazapa, le salta encima y la tapa con las dos manos; pero la luz no se deja tapar: le queda **encima** de las
//   manos, le sube por el lomo y se le va.
// - **Se sienta sobre el cartel recién impreso y deja sus huellas de tinta** (sentado): la del de pixel, tal cual. El cartel está en las
//   tablas, con el disco hecho sol debajo de él y los rayos alrededor; él apoya una mano, la alza (queda la huella), la estira y la apoya otra
//   vez, y se queda mirando a quien lo ve, contento.
//
// Las noches de tinta, las dos cosas se imprimen: la mancha, en papel, magenta y ultramar planos (ahí sí son las luces de la sala); el
// cartel, en las suyas.

private val C_PSICODELIA = ColorPsicodelia

// ---------------------------------------------------------------- Persigue una mancha de luz (de pie, ocho cuadros)

private val PERSIGUE_PSICODELIA: List<Pose> = listOf(
    // 0. La ve venir por las tablas.
    Gatuno.DE_PIE.copy(hombro = Offset(6.8f, -14.2f), cabeza = Offset(14f, -19.6f), morro = 0.32f, orejas = 1f, cola0 = 0.7f, cola1 = 1.1f, cola2 = 1.5f),
    // 1. Se agazapa.
    Pose(
        cadera = Offset(-7.4f, -12.8f), hombro = Offset(6.2f, -7.8f), cabeza = Offset(12.6f, -11.8f), morro = 0.08f,
        manoC = Offset(10.2f, 0f), manoL = Offset(11.8f, 0f), pieC = Offset(-10.4f, 0f), pieL = Offset(-8.6f, 0f),
        cola0 = 1.0f, cola1 = 1.4f, cola2 = 1.1f, orejas = 0.9f,
    ),
    // 2. Menea la grupa.
    Pose(
        cadera = Offset(-6.4f, -14.4f), hombro = Offset(6.2f, -7.8f), cabeza = Offset(12.6f, -12f), morro = 0.05f,
        manoC = Offset(10.2f, 0f), manoL = Offset(11.8f, 0f), pieC = Offset(-10f, 0f), pieL = Offset(-8.2f, 0f),
        cola0 = 1.3f, cola1 = 1.7f, cola2 = 2.2f, orejas = 0.9f,
    ),
    // 3. Le salta encima, con las dos manos en alto.
    Pose(
        cadera = Offset(-4.6f, -13.6f), hombro = Offset(5f, -21.2f), cabeza = Offset(11.2f, -27f), morro = 0.42f,
        manoC = Offset(17.4f, -19.6f), manoL = Offset(18.8f, -16.4f), pieC = Offset(-5.4f, 0f), pieL = Offset(-3.8f, 0f),
        cola0 = -0.1f, cola1 = 0.3f, cola2 = 0.8f, orejas = 0.8f,
    ),
    // 4. La tapa; la luz le queda encima de las manos.
    Pose(
        cadera = Offset(-7f, -13.8f), hombro = Offset(7.2f, -9.8f), cabeza = Offset(12.6f, -15f), morro = 0.42f,
        manoC = Offset(18.6f, 0f), manoL = Offset(20.6f, 0f), pieC = Offset(-10f, 0f), pieL = Offset(-8.2f, 0f),
        cola0 = 1.1f, cola1 = 1.5f, cola2 = 1.9f, orejas = 1f,
    ),
    // 5. Alza una mano para ver qué hay debajo: la luz se parte en dos.
    Pose(
        cadera = Offset(-7f, -14f), hombro = Offset(6.8f, -13f), cabeza = Offset(12.4f, -19.4f), morro = 0.45f,
        manoC = Offset(18f, -6.6f), manoL = Offset(14.6f, 0f), pieC = Offset(-10.2f, 0f), pieL = Offset(-8.4f, 0f),
        cola0 = 0.8f, cola1 = 1.1f, cola2 = 1.7f, orejas = 0.9f,
    ),
    // 6. La tiene en el lomo, y no lo sabe: mira a quien lo ve.
    Gatuno.DE_PIE.copy(cabeza = Offset(12.6f, -22.6f), cara = 0.72f, orejas = 0.75f, cola0 = 0.6f, cola1 = 0.9f, cola2 = 1.3f),
    // 7. Se le va por delante, y la mira irse.
    Gatuno.DE_PIE.copy(cabeza = Offset(13.6f, -21.4f), morro = 0.18f, orejas = 1f, cola0 = 0.9f, cola1 = 1.3f, cola2 = 1.9f),
)

internal fun poseManchaPsicodelia(c: Int): Pose = PERSIGUE_PSICODELIA[Math.floorMod(c, 8)]

/** Una mancha: dónde está, cuánto mide de medio ancho, y si va por el suelo (aplastada) o sobre el gato. */
internal class ManchaPsicodelia(val en: Offset, val r: Float, val enSuelo: Boolean)
/** Las manchas de cada cuadro (a menos de 32 del pie del gato). */
internal val CAMINO_MANCHA_PSICODELIA: List<List<ManchaPsicodelia>> = listOf(
    listOf(ManchaPsicodelia(Offset(24.5f, -0.6f), 7.6f, true)),
    listOf(ManchaPsicodelia(Offset(22.4f, -0.2f), 8f, true)),
    listOf(ManchaPsicodelia(Offset(24f, -0.8f), 7.6f, true)),
    listOf(ManchaPsicodelia(Offset(21f, -0.4f), 8f, true)),
    listOf(ManchaPsicodelia(Offset(20.6f, -1f), 8f, true)),
    listOf(ManchaPsicodelia(Offset(25f, -0.4f), 5.6f, true), ManchaPsicodelia(Offset(11.6f, 0.4f), 4.8f, true)),
    listOf(ManchaPsicodelia(Offset(-1.4f, -15.4f), 6f, false)),
    listOf(ManchaPsicodelia(Offset(25f, -0.8f), 7f, true)),
)

/** Una forma de tres lóbulos que se deforma con [fase], como el aceite entre dos vidrios: [rx] y [ry], sus medios anchos. */
private fun gotaPsicodelia(c: Offset, rx: Float, ry: Float, fase: Float): Path = Path().apply {
    for (i in 0 until 40) { val g = (2.0 * PI * i / 40).toFloat(); val f = 1f + 0.17f * sin(3f * g + fase) + 0.09f * sin(5f * g - 1.6f * fase); val o = c + Offset(rx * f * cos(g), ry * f * sin(g)); if (i == 0) moveTo(o) else lineTo(o) }
    close()
}

/** La mancha de luz de cada cuadro. Va por encima de las patas: es luz, no se deja tapar. */
internal val manchaDeLuzPsicodelia: DrawScope.(PuntosGato, LuzGato, Int) -> Unit = { _, luz, c ->
    val q = Math.floorMod(c, 8); val k = CuerpoPsicodelia(poseManchaPsicodelia(q)); val tinta = luz.tono === TintaDelGatoPsicodelia
    for ((i, m) in CAMINO_MANCHA_PSICODELIA[q].withIndex()) {
        val fase = 0.9f * q + 2.1f * i; val alto = if (m.enSuelo) 0.38f else 0.62f
        fun pinta() { if (tinta) imprimeManchaPsicodelia(m, alto, fase) else pintaManchaPsicodelia(m, alto, fase, luz) }
        if (m.enSuelo) pinta() else clipPath(k.tronco(if (tinta) -0.1f else 0.1f)) { pinta() }
    }
}

/**
 * De día y de noche: luz que se suma a lo que hay debajo (las tablas y las rayas del gato se siguen viendo), con las dos orillas de color
 * y, en medio, donde se junta, lo más claro.
 */
private fun DrawScope.pintaManchaPsicodelia(m: ManchaPsicodelia, alto: Float, fase: Float, luz: LuzGato) {
    // En la sala de baile, la mancha es una de las de la pared ([TonoDeSalaPsicodelia]); en la calle, la luz tibia que se cuela por las tablas.
    val sala = luz.tono as? TonoDeSalaPsicodelia; val tibia = sala?.orilla ?: lerp(Color(0xFFFFC850), Color(0xFFFFB648), luz.noche); val fuerza = (if (m.enSuelo) 0.32f else 0.22f) - 0.05f * luz.noche + (if (sala != null) 0.1f else 0f)
    fun suma(forma: Path, c: Color, a: Float) = drawPath(forma, c.copy(alpha = a), blendMode = BlendMode.Plus)
    scale(1f, alto, m.en) { drawCircle(Brush.radialGradient(listOf(tibia.copy(alpha = 0.16f), tibia.copy(alpha = 0.06f), Color.Transparent), m.en, m.r * 1.7f), m.r * 1.7f, m.en, blendMode = BlendMode.Plus) }
    suma(gotaPsicodelia(m.en + Offset(-0.9f, 0.2f), m.r, m.r * alto, fase), C_PSICODELIA.MAGENTA, 0.09f); suma(gotaPsicodelia(m.en + Offset(0.9f, -0.2f), m.r, m.r * alto, fase), C_PSICODELIA.ULTRAMAR, 0.1f)
    suma(gotaPsicodelia(m.en, m.r * 0.94f, m.r * 0.94f * alto, fase), tibia, fuerza)
    suma(gotaPsicodelia(m.en + Offset(-0.12f * m.r, 0.03f * m.r), m.r * 0.56f, m.r * 0.52f * alto, fase + 1f), sala?.centro ?: tibia, 0.7f * fuerza)
}

/** Las noches de tinta: la luz líquida de la sala, en tintas planas. */
private fun DrawScope.imprimeManchaPsicodelia(m: ManchaPsicodelia, alto: Float, fase: Float) {
    for ((g, c) in listOf(1.2f to C_PSICODELIA.NEGRO, 1.05f to C_PSICODELIA.PAPEL, 0.8f to C_PSICODELIA.ULTRAMAR, 0.56f to C_PSICODELIA.PAPEL, 0.32f to C_PSICODELIA.MAGENTA)) drawPath(gotaPsicodelia(m.en, m.r * g, m.r * g * alto, fase + g), c)
}

// ---------------------------------------------------------------- El cartel recién impreso (sentado, ocho cuadros)

private val CARTEL_PSICODELIA: List<Pose> = listOf(
    // 0. Sentado en medio del sol, mira el papel.
    Gatuno.SENTADO.copy(cabeza = Offset(5.6f, -24.8f), morro = 0.42f, cola2 = 2.3f),
    // 1. Alza una mano.
    Gatuno.SENTADO.copy(cabeza = Offset(5.4f, -25.2f), morro = 0.36f, manoC = Offset(9.6f, -5.4f), cola2 = 2.5f),
    // 2. La apoya más adelante.
    Gatuno.SENTADO.copy(cabeza = Offset(6.2f, -24.8f), morro = 0.44f, manoC = Offset(12.4f, 0f), cola2 = 2.7f),
    // 3. La alza: queda la huella.
    Gatuno.SENTADO.copy(cabeza = Offset(6.4f, -24.6f), morro = 0.46f, orejas = 0.8f, manoC = Offset(13.4f, -7.4f), cola2 = 2.5f),
    // 4. La estira y la apoya otra vez.
    Gatuno.SENTADO.copy(hombro = Offset(4.4f, -15.8f), cabeza = Offset(8f, -23.8f), morro = 0.5f, manoC = Offset(18f, 0f), cola2 = 2.3f),
    // 5. La recoge: la segunda huella.
    Gatuno.SENTADO.copy(hombro = Offset(3.4f, -16.2f), cabeza = Offset(6.8f, -24.8f), morro = 0.4f, orejas = 0.8f, manoC = Offset(12.6f, -8.2f), cola2 = 2.1f),
    // 6. Las mira.
    Gatuno.SENTADO.copy(cabeza = Offset(5.8f, -25.2f), morro = 0.36f, orejas = 0.95f, cola2 = 2.4f),
    // 7. Y mira a quien lo ve, contento.
    Gatuno.SENTADO.copy(cabeza = Offset(4.8f, -26.2f), cara = 0.68f, ojos = 0.5f, cola2 = 2.8f),
)

internal fun poseCartelPsicodelia(c: Int): Pose = CARTEL_PSICODELIA[Math.floorMod(c, 8)]

/** Las huellas: dónde queda cada una y desde qué cuadro. */
internal val HUELLAS_PSICODELIA = listOf(Offset(12.8f, 0.5f) to 3, Offset(19f, -0.2f) to 5)

/** Un punto del cartel tendido en las tablas: [x] a lo ancho y [y] hacia quien mira, de −1 a 1. Lo de cerca es más ancho. El gato se sienta hacia el borde de atrás: por delante asoma el disco. */
private fun enCartelPsicodelia(x: Float, y: Float) = Offset(4.6f + x * (18.4f + 1.6f * y), 0.75f + 5f * y)

/** El cartel en el suelo, debajo del gato, con el disco hecho sol y sus huellas. */
internal val cartelConHuellasPsicodelia: DrawScope.(PuntosGato, LuzGato, Int) -> Unit = { _, luz, c ->
    val q = Math.floorMod(c, 8); val k = CuerpoPsicodelia(poseCartelPsicodelia(q)); val impreso = luz.tono === TintaDelGatoPsicodelia
    fun t(tinta: Color) = if (impreso) tinta else lerp(luz.tono(lerp(tinta, C_PSICODELIA.CREMA, 0.14f)), tinta, 0.16f)
    clipPath(k.silueta(if (impreso) 1.4f else 0.1f), ClipOp.Difference) {
        val hoja = Path().apply { for ((i, o) in listOf(-1f to -1f, 1f to -1f, 1f to 1f, -1f to 1f).withIndex()) { val e = enCartelPsicodelia(o.first, o.second); if (i == 0) moveTo(e) else lineTo(e) }; close() }
        translate(0.3f, 0.7f) { drawPath(hoja, if (impreso) C_PSICODELIA.NEGRO else luz.tono(C_PSICODELIA.TINTA).copy(alpha = 0.4f)) }
        drawPath(hoja, t(C_PSICODELIA.PAPEL))
        val campo = Path().apply { for ((i, o) in listOf(-0.92f to -0.8f, 0.5f to -0.8f, 0.5f to 0.8f, -0.92f to 0.8f).withIndex()) { val e = enCartelPsicodelia(o.first, o.second); if (i == 0) moveTo(e) else lineTo(e) }; close() }
        drawPath(campo, t(C_PSICODELIA.ULTRAMAR))
        val sol = Offset(-0.22f, 0f)
        clipPath(campo) {
            for (j in 0..14 step 2) {
                val rayo = Path()
                for (i in 0..13) { val u = if (i < 7) i / 6f else (13 - i) / 6f; val a = (2.0 * PI * (j + if (i < 7) 0f else 0.92f) / 16).toFloat() + 0.2f * sin(u * 5f); val o = enCartelPsicodelia(sol.x + 1.5f * u * cos(a), sol.y + 2.6f * u * sin(a)); if (i == 0) rayo.moveTo(o) else rayo.lineTo(o) }
                rayo.close(); drawPath(rayo, t(C_PSICODELIA.MAGENTA))
            }
        }
        for ((r, tinta) in listOf(0.46f to C_PSICODELIA.PAPEL, 0.36f to C_PSICODELIA.BERMELLON)) {
            val aro = Path(); for (i in 0 until 30) { val a = (2.0 * PI * i / 30).toFloat(); val o = enCartelPsicodelia(sol.x + r * cos(a), sol.y + r * 1.75f * sin(a)); if (i == 0) aro.moveTo(o) else aro.lineTo(o) }
            aro.close(); drawPath(aro, t(tinta))
        }
        // La sombra del gato en el papel.
        if (!impreso) drawOval(luz.rayo.color.copy(alpha = 0.34f), Offset(-10.5f, -2.6f), Size(20f, 4f))
        for ((en, desde) in HUELLAS_PSICODELIA) if (q >= desde) huellaPsicodelia(en, if (impreso) C_PSICODELIA.NEGRO else luz.tono(TINTA_DE_PATAS_PSICODELIA))
    }
}

/** Una huella de tinta, vista tendida: la planta y cuatro dedos hacia delante. */
private fun DrawScope.huellaPsicodelia(c: Offset, tinta: Color) {
    drawOval(tinta, Offset(c.x - 2f, c.y - 1f), Size(3f, 2.1f))
    for ((x, y) in listOf(0.7f to -1.9f, 2.1f to -1f, 2.2f to 0.45f, 0.9f to 1.4f)) drawOval(tinta, Offset(c.x + x - 0.7f, c.y + y - 0.5f), Size(1.4f, 1f))
}
