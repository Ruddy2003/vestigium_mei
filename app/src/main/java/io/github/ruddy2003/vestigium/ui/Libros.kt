@file:OptIn(ExperimentalLayoutApi::class, androidx.compose.ui.ExperimentalComposeUiApi::class, androidx.compose.foundation.ExperimentalFoundationApi::class)

package io.github.ruddy2003.vestigium.ui

import io.github.ruddy2003.vestigium.data.porNumero

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.launch
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.github.ruddy2003.vestigium.R
// Las letras están en :base desde la fase 2 de los módulos (dic 2026): su R es el de :base.
import io.github.ruddy2003.vestigium.base.R as RBase
import io.github.ruddy2003.vestigium.data.Dia
import io.github.ruddy2003.vestigium.data.Fechas
import io.github.ruddy2003.vestigium.data.Repo
import io.github.ruddy2003.vestigium.data.Texto
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

// =====================================================================
//  El diario como objeto: rollos, libros, cartas, expedientes y terminales
// =====================================================================

/** En qué se escribe el diario en cada tema (lo usan las cartas para su papelería; el dibujo de cada objeto va por tema). */
enum class Soporte { ROLLO, LIBRO, SOBRE, CARPETA, PANTALLA, DOSIER, CODICE, TABLILLAS, REVISTA, DISCO }

fun soporte(t: TemaId): Soporte = when (t) {
    TemaId.ROMANO -> Soporte.ROLLO
    TemaId.URBE -> Soporte.LIBRO
    TemaId.HELENO -> Soporte.ROLLO
    TemaId.EGIPTO -> Soporte.ROLLO
    TemaId.SEDA -> Soporte.ROLLO
    TemaId.EDO -> Soporte.LIBRO
    TemaId.MONGOL -> Soporte.ROLLO
    TemaId.MEDIEVAL -> Soporte.LIBRO
    TemaId.TEMPLARIO -> Soporte.LIBRO
    TemaId.COLONOS -> Soporte.LIBRO
    TemaId.ORDEN -> Soporte.LIBRO
    TemaId.VAPOR -> Soporte.LIBRO
    TemaId.BOTANICO -> Soporte.LIBRO
    TemaId.RUINAS -> Soporte.LIBRO
    TemaId.URSS -> Soporte.LIBRO
    TemaId.LABORATORIO -> Soporte.LIBRO
    TemaId.GOTICO -> Soporte.LIBRO
    TemaId.ARCANO -> Soporte.LIBRO
    TemaId.ANDALUS -> Soporte.LIBRO
    TemaId.MESO -> Soporte.LIBRO
    TemaId.RENACIMIENTO -> Soporte.LIBRO
    TemaId.PIRATA -> Soporte.LIBRO
    TemaId.REVOLUCION -> Soporte.LIBRO
    TemaId.ANTIGUAS -> Soporte.LIBRO
    TemaId.CUEVA -> Soporte.LIBRO      // una laja que se da vuelta, como una tapa
    TemaId.BASICO -> Soporte.LIBRO
    TemaId.NAPOLEON -> Soporte.SOBRE
    TemaId.DECO -> Soporte.SOBRE
    TemaId.NAVIDAD -> Soporte.SOBRE
    TemaId.DISTOPIA -> Soporte.CARPETA
    TemaId.PSICODELIA -> Soporte.DISCO       // el disco de larga duración en su funda, con la funda interior de papel de periódico
    TemaId.NOUVEAU -> Soporte.REVISTA      // el tomo encuadernado de la revista ilustrada del taller
    TemaId.GALIA -> Soporte.TABLILLAS     // el haz de tablillas enceradas, atado con su correa (recurso: César no dice el material)
    TemaId.ARCONTES -> Soporte.CODICE      // el códice de papiro con tapa de cuero, solapa y lazo, como los de Nag Hammadi
    TemaId.FRENTE -> Soporte.DOSIER      // el dosier de la red, con la foto engrapada
    TemaId.CIBER -> Soporte.PANTALLA
    TemaId.NEON -> Soporte.PANTALLA
    TemaId.REFUGIO -> Soporte.PANTALLA
    TemaId.ESPACIO -> Soporte.PANTALLA
    TemaId.ABISMO -> Soporte.LIBRO                // la bitácora impermeable del batiscafo
}

/** Colores del objeto físico (cuero, papiro, lacre…); no cambian con el modo claro u oscuro. */
class Materia(val cuerpo: Color, val sombra: Color, val brillo: Color, val acento: Color, val detalle: Color, val hoja: Color, val tinta: Color,
              val extra: Color = acento, val textoCuerpo: Color = tinta)

private fun c(x: Long) = Color(x)

fun materia(t: TemaId): Materia = when (t) {
    TemaId.ROMANO -> Materia(c(0xFFE3CC94), c(0xFFB08C52), c(0xFFF3E4BC), c(0xFF6B4423), c(0xFFC9A54A), c(0xFFEEDCAE), c(0xFF2A1E14), extra = c(0xFF8E2B1F))
    // El cuaderno escolar de tapa ocre, con el elástico rojo pompeyano, la etiqueta blanca y los boletos verde pálido entre las hojas.
    TemaId.URBE -> Materia(c(0xFFC98A3A), c(0xFF8E5A22), c(0xFFE2AE66), c(0xFFA8432A), c(0xFF3D5E45), c(0xFFF5EEDC), c(0xFF2B2420), extra = c(0xFFDCE8D2))
    TemaId.HELENO -> Materia(c(0xFFE6D3A6), c(0xFFB5935E), c(0xFFF4E6C4), c(0xFF2B1D14), c(0xFFC2652F), c(0xFFEFDFB8), c(0xFF1F1712), extra = c(0xFF1A1410))
    // Papiro del Nilo, signos en lapislázuli, rúbricas en cornalina, hilo de lino (el brillo) y sello de barro.
    TemaId.EGIPTO -> Materia(c(0xFFE6D29A), c(0xFFA88C4E), c(0xFFF4E7BF), c(0xFF1D2F7A), c(0xFFB8471E), c(0xFFEEDDA8), c(0xFF1E160C), extra = c(0xFF6E4A2E))
    TemaId.SEDA -> Materia(c(0xFF2B4A9E), c(0xFF15265F), c(0xFF5A78C8), c(0xFF3E9E83), c(0xFFD9B25B), c(0xFF233E8C), c(0xFFF2EAD3), extra = c(0xFFC0392B))
    // Tapa de índigo (aizome), hilo blanco de la costura, bermellón del sello y washi.
    TemaId.EDO -> Materia(c(0xFF1E3A5F), c(0xFF10223A), c(0xFF3C5F8C), c(0xFFEDE6D6), c(0xFFC9442E), c(0xFFF3EDDD), c(0xFF1B1A1E), extra = c(0xFFB8322A))
    TemaId.MEDIEVAL -> Materia(c(0xFF6B2E1A), c(0xFF3E190D), c(0xFF8A4429), c(0xFFD4A93C), c(0xFFB08D57), c(0xFFEFE3C2), c(0xFF2B1D12), extra = c(0xFFB3261E))
    // La regla de la casa: cuero blanco curtido al alumbre, la cruz roja, herrajes de hierro y correas de cuero pardo.
    TemaId.TEMPLARIO -> Materia(c(0xFFE6DDC6), c(0xFFA39880), c(0xFFFBF7EC), c(0xFFB0191F), c(0xFF4A4E54), c(0xFFF4EFE2), c(0xFF201E1B), extra = c(0xFF5A3A22))
    TemaId.COLONOS -> Materia(c(0xFF4A3423), c(0xFF2B1D12), c(0xFF6A4D35), c(0xFFB8893A), c(0xFF2E2016), c(0xFFF1E6CC), c(0xFF1E1A16), extra = c(0xFF9E2B25))
    TemaId.ORDEN -> Materia(c(0xFF4A525C), c(0xFF2A2F35), c(0xFF6E7883), c(0xFFC9A54A), c(0xFFA3172E), c(0xFFD6D9DC), c(0xFF1C2127))
    // El registro de patentes: tela verde de libro mayor, cantoneras de latón, lomo de ladrillo y el papel crema de los planos.
    TemaId.VAPOR -> Materia(c(0xFF34473C), c(0xFF1D2A22), c(0xFF52685A), c(0xFFC9A04A), c(0xFF9C3D24), c(0xFFEFE4CB), c(0xFF231B14), extra = c(0xFFE2BE6A))
    TemaId.BOTANICO -> Materia(c(0xFF6B4A2E), c(0xFF432C19), c(0xFF8C6844), c(0xFFC9A54A), c(0xFF2E5E5A), c(0xFFF2EAD3), c(0xFF2A2318), extra = c(0xFF8C4A22))
    // Lona verde gastada, cinta plateada, óxido, papel reciclado y una hoja de hiedra.
    TemaId.RUINAS -> Materia(c(0xFF5B6B45), c(0xFF333D27), c(0xFF7A8A60), c(0xFFB8BCB8), c(0xFFA34A1E), c(0xFFE6E3D6), c(0xFF1F2420), extra = c(0xFF7FA35A))
    TemaId.GOTICO -> Materia(c(0xFF1F2F7A), c(0xFF0E1640), c(0xFF3B4FA8), c(0xFFE2B34A), c(0xFFB3122E), c(0xFFF3EBD6), c(0xFF1A1630), extra = c(0xFFB3122E))
    // Tela verde gastada, latón oxidado, lacre oscuro, papel de libreta barata y tinta verde-negra; el bramante de extra.
    TemaId.ARCANO -> Materia(c(0xFF2E4A3E), c(0xFF17271F), c(0xFF4A6B5C), c(0xFFB59A5E), c(0xFF5A2A22), c(0xFFE8DDC0), c(0xFF1E3329), extra = c(0xFF8A7A58))
    TemaId.ANDALUS -> Materia(c(0xFF7A3B1E), c(0xFF45200F), c(0xFF9C5530), c(0xFFD9B25B), c(0xFF1E6B5C), c(0xFFF3E7CC), c(0xFF2A1A12), extra = c(0xFF1E6B5C))
    // Tapas de madera forradas de piel de jaguar, cinabrio, jade, el estuco de las páginas y el azul maya de la fecha.
    TemaId.MESO -> Materia(c(0xFFB9803A), c(0xFF6E4520), c(0xFFD9A65C), c(0xFFA3301E), c(0xFF2F7D57), c(0xFFF2E8D2), c(0xFF2A1810), extra = c(0xFF2C7F9C))
    TemaId.RENACIMIENTO -> Materia(c(0xFF9A7A50), c(0xFF5E462B), c(0xFFB89466), c(0xFF8C3B1E), c(0xFF3A2614), c(0xFFF0E4C6), c(0xFF3A2614), extra = c(0xFF8C3B1E))
    // Cuero ennegrecido de brea, latón, cabo de cáñamo y pergamino húmedo; la fecha en el rojo de la bandera.
    TemaId.PIRATA -> Materia(c(0xFF4A3424), c(0xFF2A1C12), c(0xFF6B4E36), c(0xFFC9A04A), c(0xFFB59A62), c(0xFFE6DCBA), c(0xFF2A1C0F), extra = c(0xFF9A2A1C))
    TemaId.MONGOL -> Materia(c(0xFF1F5FA8), c(0xFF0F3566), c(0xFF4A86CC), c(0xFFC48A1E), c(0xFFC2412D), c(0xFFF4EEDC), c(0xFF18202E), extra = c(0xFFC2412D))
    TemaId.ESPACIO -> Materia(c(0xFF0A1022), c(0xFF040814), c(0xFF17213D), c(0xFF8AB4FF), c(0xFFFFB86B), c(0xFF040814), c(0xFFE8ECF8), extra = c(0xFFC59BFF))
    // Lona engomada azul petróleo, latón de escafandra, papel impermeable y la luz azul del agua.
    TemaId.ABISMO -> Materia(c(0xFF1F4A59), c(0xFF0F2A34), c(0xFF3D7385), c(0xFFB8913E), c(0xFF5CC8E0), c(0xFFEDF2EE), c(0xFF0C2430), extra = c(0xFFC0563F))
    TemaId.URSS -> Materia(c(0xFFB71C1C), c(0xFF6E0F0F), c(0xFFD84343), c(0xFFE8B923), c(0xFF161414), c(0xFFEFE6D2), c(0xFF161414))
    TemaId.LABORATORIO -> Materia(c(0xFF20323F), c(0xFF101B23), c(0xFF3A5363), c(0xFF3CD2E5), c(0xFFFFFFFF), c(0xFFF7FBFC), c(0xFF1B2733))
    TemaId.NAPOLEON -> Materia(c(0xFFF1E6CC), c(0xFFC9B48A), c(0xFFFBF5E6), c(0xFFA3172E), c(0xFF1E3A8A), c(0xFFF6F0E0), c(0xFF14213D), extra = c(0xFFD9B25B))
    // El pasaje de primera clase: cartulina marfil, talón de laca, oro de imprenta, jade y el lacre coral.
    TemaId.DECO -> Materia(c(0xFFF3EAD4), c(0xFFC9B48A), c(0xFFFBF6EA), c(0xFFB8952E), c(0xFF1F6B57), c(0xFFF6F0E1), c(0xFF16130E), extra = c(0xFFB5523B))
    TemaId.NAVIDAD -> Materia(c(0xFFB71C1C), c(0xFF7A1010), c(0xFFD84343), c(0xFFC9A227), c(0xFF1B5E20), c(0xFFFBF6EC), c(0xFF1E2A22), extra = c(0xFFFF5252), textoCuerpo = c(0xFFFBF6EC))
    TemaId.DISTOPIA -> Materia(c(0xFFD8C08A), c(0xFFA88F58), c(0xFFE8D4A4), c(0xFFC8102E), c(0xFF141414), c(0xFFF2EFE6), c(0xFF141414))
    // El disco en su funda, según la cara del tema. La ciudad: la funda de cartón en naranja quemado, su sombra y su luz, el
    // verde botella, la etiqueta naranja, el papel de la funda interior, la tinta café, el vinilo y la crema de las letras.
    // La tinta: la funda impresa en magenta, el ultramar y el bermellón, el papel de cartel y la tinta que graba.
    TemaId.PSICODELIA -> if (EstadoTema.caraDe(TemaId.PSICODELIA) == Cara.BASE)
        Materia(c(0xFF9C4219), c(0xFF5E2810), c(0xFFC9733F), c(0xFF3D5838), c(0xFFC8662A), c(0xFFF1E4C6), c(0xFF2A2119), extra = c(0xFF1E1916), textoCuerpo = c(0xFFFFF4E8))
        else Materia(c(0xFFA94870), c(0xFF6E2A48), c(0xFFC77A9A), c(0xFF3F4C9E), c(0xFFC56851), c(0xFFF2E8D3), c(0xFF1E1A3A), extra = c(0xFF1E1A3A), textoCuerpo = c(0xFFF9F3E6))
    // El tomo de la revista ilustrada: tela verde salvia, el verde de hierro en sombra, el oro de las letras, el violeta del iris,
    // el papel crema, la tinta de la prensa y la malva de la cinta del registro.
    TemaId.NOUVEAU -> Materia(c(0xFF5E7A58), c(0xFF3D5A48), c(0xFF8FA67E), c(0xFFD9BE7A), c(0xFF6D4C82), c(0xFFEFE8D6), c(0xFF2A2530), extra = c(0xFFB48AB0), textoCuerpo = c(0xFFF7F2E6))
    // El haz de tablillas: el roble del marco, la cera de miel, el oro del torques, el bronce de la fíbula y la lana roja del manto.
    TemaId.GALIA -> Materia(c(0xFF8A6A40), c(0xFF4A3220), c(0xFFB4905C), c(0xFFC9962B), c(0xFF9A6A3A), c(0xFFD9BE82), c(0xFF20251A), extra = c(0xFF8E3B2A), textoCuerpo = c(0xFFF3E4C4))
    // El códice de Nag Hammadi: cuero pardo, el ocre de la lámpara, el barro de la bula, el papiro, la tinta de carbón y el violeta de la grieta.
    TemaId.ARCONTES -> Materia(c(0xFF6B4A2E), c(0xFF4A321E), c(0xFF8C6844), c(0xFFC9963E), c(0xFFB9774A), c(0xFFEDE3C8), c(0xFF1E1A2B), extra = c(0xFF9C7BFF), textoCuerpo = c(0xFFEFE6D0))
    // El dosier de la red: carpeta de lona acero, rótulo ámbar, grapa de cromo gastado, hojas de teletipo y el sello rojo de la célula.
    TemaId.FRENTE -> Materia(c(0xFF3E4C57), c(0xFF25303A), c(0xFF5B6B77), c(0xFFF2A33A), c(0xFFB9B6AE), c(0xFFF0EBE0), c(0xFF23252A), extra = c(0xFFD9372B), textoCuerpo = c(0xFFE7E1D4))
    TemaId.CIBER -> Materia(c(0xFF0A1416), c(0xFF030708), c(0xFF132529), c(0xFF00E5FF), c(0xFF2C8C99), c(0xFF030708), c(0xFFBDEFF5), extra = c(0xFFC8FBFF))
    TemaId.NEON -> Materia(c(0xFF1C1324), c(0xFF0C0811), c(0xFF33223E), c(0xFFFF3D9A), c(0xFFFFB238), c(0xFF0C0811), c(0xFFF4E7F0), extra = c(0xFF8CFF5A))
    TemaId.REFUGIO -> Materia(c(0xFFC9C2A6), c(0xFF8E886F), c(0xFFE2DCC4), c(0xFF3DFF7F), c(0xFF2F8F4E), c(0xFF031A0B), c(0xFF7CF098))
    // Cuaderno de quejas: tapa de cartón azul, cinta tricolor y escarapela.
    TemaId.REVOLUCION -> Materia(c(0xFF2F4A7A), c(0xFF1A2A4A), c(0xFF4A6699), c(0xFFB22234), c(0xFFF0EADB), c(0xFFF2ECDD), c(0xFF1C1A17), extra = c(0xFFB22234))
    // Libro de crónicas: cuero gastado, esquinas de hierro, oro viejo y una gema verde.
    TemaId.ANTIGUAS -> Materia(c(0xFF5A3A22), c(0xFF33210F), c(0xFF7A5232), c(0xFFC9A04A), c(0xFF4A4E54), c(0xFFEDE2C6), c(0xFF1E1D1A), extra = c(0xFF2E7A5A))
    // La laja de caliza: la piedra, su sombra y su brillo, el ocre rojo, el carbón, la cara lisa donde se pinta y el ocre amarillo de la fecha.
    TemaId.CUEVA -> Materia(c(0xFFD9C7A6), c(0xFF9C8664), c(0xFFEFE3CC), c(0xFFA2401F), c(0xFF2E2620), c(0xFFEFE4D0), c(0xFF2A211B), extra = c(0xFFB07418))
    TemaId.BASICO -> Materia(c(0xFF4A5B72), c(0xFF33404F), c(0xFF6C7D93), c(0xFF2F5D9A), c(0xFFAEB6C2), c(0xFFFAFAF7), c(0xFF1B1D21))
}

// =====================================================================
//  De noche: los sueños con el mismo objeto del tema, bajo el cielo y la luz de su noche
// =====================================================================

/** Qué se escribe en la página: el diario del día, un sueño, una carta o una idea (que va en una ficha del tema, no en un libro). */
enum class Escrito { DIARIO, SUENO, CARTA, IDEA }

internal val NOCHE = Color(0xFF111833)
internal val NOCHE_ALTA = Color(0xFF261C4C)
internal val LUNA = Color(0xFFEDE6C8)

/**
 * La noche de cada tema: el color de su cielo, la luz que alumbra el objeto (luna, lámpara, fuego, fósforo…), cuánto se
 * hunde el objeto en ese cielo ([hunde]: la lámpara de aceite deja ver más el cuero que la luz fría de las estrellas),
 * cuánto se oscurece el papel ([papel]) y la tinta con que se lee de noche ([tinta]), que es la de su luz.
 */
private class NocheTema(val cielo: Color, val luz: Color, val hunde: Float, val papel: Float, val tinta: Color) {
    /** La luna (o la luz principal) de ese cielo: el blanco de luna teñido de la luz del tema. */
    val luna: Color get() = lerp(LUNA, luz, 0.35f)
}

private fun nocheDe(t: TemaId): NocheTema = when (t) {
    // La lucerna: luz de aceite sobre el pórfido de noche.
    TemaId.ROMANO -> NocheTema(c(0xFF1A1426), c(0xFFE9B860), 0.62f, 0.8f, c(0xFFF2DDB0))
    // El cielo de la ciudad nunca es negro: violeta pardo, encendido por las farolas de sodio.
    TemaId.URBE -> NocheTema(c(0xFF231A22), c(0xFFF0A050), 0.55f, 0.78f, c(0xFFF6DDB8))
    // El monitor en reposo: el fósforo cian baja de brillo.
    TemaId.CIBER -> NocheTema(c(0xFF010304), c(0xFF00E5FF), 0.85f, 0.92f, c(0xFF9FE8F0))
    // La calle a las tres de la mañana: solo quedan encendidos los letreros magenta.
    TemaId.NEON -> NocheTema(c(0xFF0A0610), c(0xFFFF3D9A), 0.8f, 0.9f, c(0xFFF7DCEB))
    // Selene en plata sobre el Egeo.
    TemaId.HELENO -> NocheTema(c(0xFF0E1A33), c(0xFFDCE4F2), 0.7f, 0.86f, c(0xFFE4EAF6))
    // El cuerpo de Nut, azul de noche, y la lámpara de aceite del escriba.
    TemaId.EGIPTO -> NocheTema(c(0xFF0C1230), c(0xFFF2D27A), 0.66f, 0.82f, c(0xFFF4E6BE))
    // La vela del scriptorium.
    TemaId.MEDIEVAL -> NocheTema(c(0xFF1A130C), c(0xFFF2C46B), 0.6f, 0.78f, c(0xFFF0D9A8))
    TemaId.TEMPLARIO -> NocheTema(c(0xFF0F1117), c(0xFFF0A040), 0.62f, 0.8f, c(0xFFEEE7D8))
    // Apagón bajo el reflector.
    TemaId.DISTOPIA -> NocheTema(c(0xFF15171A), c(0xFFD8DEE4), 0.74f, 0.88f, c(0xFFDDE2E6))
    // La ciudad: el cuarto a media luz con la lámpara de pantalla. La tinta: el negro de terciopelo y el magenta del cartel.
    TemaId.PSICODELIA -> if (EstadoTema.caraDe(TemaId.PSICODELIA) == Cara.BASE) NocheTema(c(0xFF1B1511), c(0xFFF0A35A), 0.7f, 0.86f, c(0xFFEEE3D0))
        else NocheTema(c(0xFF0F0C17), c(0xFFDD80A4), 0.76f, 0.88f, c(0xFFF3E9D6))
    // La calle de París de noche, azul negro, y la luz cálida de la lámpara de vidrio de colores.
    TemaId.NOUVEAU -> NocheTema(c(0xFF121519), c(0xFFF5D488), 0.68f, 0.84f, c(0xFFECE5D6))
    // El robledal de noche, verde negro, y la luz de la hoguera de la casa grande.
    TemaId.GALIA -> NocheTema(c(0xFF0F1410), c(0xFFF2A040), 0.66f, 0.82f, c(0xFFF3E4C4))
    // La cueva de noche: el cielo antiguo, azul negro, y la lámpara de aceite de barro.
    TemaId.ARCONTES -> NocheTema(c(0xFF0B0D1C), c(0xFFF0B24A), 0.64f, 0.8f, c(0xFFF1E2C2))
    // La sala de radar de noche: pizarra con petróleo y el verde pálido de las pantallas.
    TemaId.FRENTE -> NocheTema(c(0xFF0F171A), c(0xFF9FD8A8), 0.7f, 0.86f, c(0xFFDCE8D6))
    TemaId.REFUGIO -> NocheTema(c(0xFF1A1003), c(0xFFFFB23F), 0.7f, 0.85f, c(0xFFFFC870))
    // Brasas de la forja.
    TemaId.ORDEN -> NocheTema(c(0xFF14181D), c(0xFFE8743A), 0.66f, 0.82f, c(0xFFF3C9A8))
    // La sala de máquinas de noche: hollín azulado y la luz amarilla del gas de alumbrado.
    TemaId.VAPOR -> NocheTema(c(0xFF16161B), c(0xFFF2C46A), 0.62f, 0.8f, c(0xFFF4E2B8))
    // La lámpara ultravioleta del laboratorio.
    TemaId.LABORATORIO -> NocheTema(c(0xFF0F0B22), c(0xFFB59CFF), 0.72f, 0.87f, c(0xFFE3DAFF))
    // El farol del pueblo.
    TemaId.COLONOS -> NocheTema(c(0xFF0F1626), c(0xFFF0A860), 0.64f, 0.8f, c(0xFFF3DDBF))
    // El fuego del vivac.
    TemaId.NAPOLEON -> NocheTema(c(0xFF0C1433), c(0xFFE8C35A), 0.66f, 0.83f, c(0xFFF1E3B8))
    // La noche en alta mar desde la cubierta de paseo, con el oro de las luces del salón.
    TemaId.DECO -> NocheTema(c(0xFF0A0C14), c(0xFFF2D27A), 0.62f, 0.82f, c(0xFFF0E6CC))
    // Luciérnagas en el bosque.
    TemaId.BOTANICO -> NocheTema(c(0xFF0B1A14), c(0xFFC6F06A), 0.7f, 0.85f, c(0xFFE6F2C8))
    // La luna fría sobre las azoteas, sin una sola luz eléctrica.
    TemaId.RUINAS -> NocheTema(c(0xFF0D1512), c(0xFF9FD0C8), 0.68f, 0.82f, c(0xFFDDE8E0))
    // La chimenea.
    TemaId.NAVIDAD -> NocheTema(c(0xFF1A0E0E), c(0xFFFF9E57), 0.6f, 0.79f, c(0xFFFBE0C4))
    // El farol de papel rojo de la caravana.
    TemaId.SEDA -> NocheTema(c(0xFF0D1433), c(0xFFF26B4E), 0.67f, 0.84f, c(0xFFF8DCCF))
    // La noche de la posta, índigo, a la luz ámbar de los farolillos.
    TemaId.EDO -> NocheTema(c(0xFF0E1420), c(0xFFF2B65A), 0.7f, 0.82f, c(0xFFF5E6CC))
    // La luna a través del vitral de zafiro.
    TemaId.GOTICO -> NocheTema(c(0xFF0B0F2E), c(0xFF9FB4FF), 0.75f, 0.88f, c(0xFFDCE3FF))
    // La niebla de la costa y la luz pálida del faro.
    TemaId.ARCANO -> NocheTema(c(0xFF08110E), c(0xFFE6D58C), 0.7f, 0.86f, c(0xFFE3E6CF))
    TemaId.ESPACIO -> NocheTema(c(0xFF07041A), c(0xFFC59BFF), 0.78f, 0.9f, c(0xFFECE6FA))
    // La zona abisal: negro de fondo y la única luz, la de los animales.
    TemaId.ABISMO -> NocheTema(c(0xFF020A12), c(0xFF5CF2C6), 0.8f, 0.9f, c(0xFFD6F0F2))
    // Las lámparas de la Alhambra en el patio.
    TemaId.ANDALUS -> NocheTema(c(0xFF0A1A1E), c(0xFFF2D27A), 0.63f, 0.81f, c(0xFFF6E8C2))
    // La noche de obsidiana en el templo, con la brasa del copal.
    TemaId.MESO -> NocheTema(c(0xFF0C1418), c(0xFFF0B062), 0.66f, 0.8f, c(0xFFF2E6CC))
    // La luz fría de las estrellas sobre la estepa.
    TemaId.MONGOL -> NocheTema(c(0xFF061433), c(0xFFBFD9FF), 0.76f, 0.89f, c(0xFFDCE8FA))
    // La vela del taller, en tono sanguina.
    TemaId.RENACIMIENTO -> NocheTema(c(0xFF1A140E), c(0xFFE3A06B), 0.61f, 0.79f, c(0xFFF2D6C0))
    // El farol de popa sobre el mar de noche.
    TemaId.PIRATA -> NocheTema(c(0xFF0E1416), c(0xFFE8B45A), 0.64f, 0.76f, c(0xFFEADFC4))
    // La estrella roja en la noche polar.
    TemaId.URSS -> NocheTema(c(0xFF141018), c(0xFFFF5A4E), 0.72f, 0.86f, c(0xFFF2D8D6))
    // Las antorchas de la barricada.
    TemaId.REVOLUCION -> NocheTema(c(0xFF101828), c(0xFFFF8A4A), 0.65f, 0.82f, c(0xFFF8D9C2))
    // La luz de estrellas de los bosques antiguos.
    TemaId.ANTIGUAS -> NocheTema(c(0xFF0E1612), c(0xFFB8E0C8), 0.73f, 0.87f, c(0xFFDCEFE2))
    // Lo hondo de la cueva: la roca casi negra y la luz amarilla de la lámpara de grasa.
    TemaId.CUEVA -> NocheTema(c(0xFF120C08), c(0xFFF2B36B), 0.7f, 0.85f, c(0xFFF6D9AE))
    TemaId.BASICO -> NocheTema(c(0xFF121316), c(0xFFB9C7DE), 0.6f, 0.82f, c(0xFFE3E5E9))
}

/** El objeto bajo su noche: el cuerpo se hunde en el cielo del tema y el oro toma la luz que lo alumbra. */
private fun materiaTenida(m: Materia, n: NocheTema): Materia {
    fun o(x: Color, k: Float) = lerp(x, n.cielo, k.coerceIn(0f, 0.95f))
    return Materia(cuerpo = o(m.cuerpo, n.hunde), sombra = o(m.sombra, n.hunde + 0.08f), brillo = o(m.brillo, n.hunde - 0.08f),
        acento = lerp(m.acento, n.luz, 0.3f), detalle = lerp(m.detalle, n.luz, 0.45f),
        hoja = o(m.hoja, n.hunde + 0.06f), tinta = n.tinta, extra = lerp(m.extra, n.luz, 0.35f), textoCuerpo = n.tinta)
}

/** La materia del tema de noche: el cuero, el papiro o la pantalla bajo el cielo y la luz de su noche. */
fun materiaNoche(t: TemaId): Materia {
    val m = materia(t); val n = nocheDe(t)
    return when (t) {
        // El fósforo verde se vuelve ámbar, como una pantalla en reposo.
        TemaId.REFUGIO -> Materia(c(0xFF6E6A58), c(0xFF3E3B30), c(0xFF8E886F), c(0xFFFFB23F), c(0xFFB3741E), c(0xFF1A1003), c(0xFFFFC870))
        // El monitor en reposo: el mismo cian, más bajo.
        TemaId.CIBER -> Materia(c(0xFF061012), c(0xFF020607), c(0xFF0B1C20), c(0xFF00B8CC), c(0xFF2C8C99), c(0xFF020607), c(0xFF9FE8F0), extra = c(0xFFC8FBFF))
        // Apagaron el ámbar de los puestos: queda el magenta y el verde de la farmacia de guardia.
        TemaId.NEON -> Materia(c(0xFF1A0E22), c(0xFF0A050F), c(0xFF2C1838), c(0xFFFF3D9A), c(0xFF8CFF5A), c(0xFF0A050F), c(0xFFF7DCEB), extra = c(0xFFFFB238))
        TemaId.ESPACIO -> Materia(c(0xFF120A2A), c(0xFF06040F), c(0xFF241645), c(0xFFC59BFF), c(0xFF8AB4FF), c(0xFF06040F), c(0xFFECE6FA), extra = c(0xFFFF8AD8))
        TemaId.ABISMO -> Materia(c(0xFF07161F), c(0xFF020A10), c(0xFF0F2A36), c(0xFF5CF2C6), c(0xFFE29BFF), c(0xFF041018), c(0xFFD6F0F2), extra = c(0xFF3FA9FF))
        TemaId.ROMANO -> materiaTenida(m, n)
        TemaId.URBE -> materiaTenida(m, n)
        TemaId.HELENO -> materiaTenida(m, n)
        TemaId.EGIPTO -> materiaTenida(m, n)
        TemaId.MEDIEVAL -> materiaTenida(m, n)
        TemaId.TEMPLARIO -> materiaTenida(m, n)
        TemaId.DISTOPIA -> materiaTenida(m, n)
        // El disco de noche. La ciudad: la funda en la penumbra del cuarto, con la luz de la lámpara y la etiqueta naranja. La
        // tinta: la funda impresa sobre negro de terciopelo, en magenta y ultramar, con el crema del papel.
        TemaId.PSICODELIA -> if (EstadoTema.caraDe(TemaId.PSICODELIA) == Cara.BASE)
            Materia(c(0xFF3A2416), c(0xFF1E140C), c(0xFF54361F), c(0xFFF0A35A), c(0xFFC8662A), c(0xFF2A221B), c(0xFFEEE3D0), extra = c(0xFF141010), textoCuerpo = c(0xFFEEE3D0))
            else Materia(c(0xFF211B2B), c(0xFF0F0C17), c(0xFF3A3050), c(0xFFDD80A4), c(0xFF94A1DB), c(0xFF17131F), c(0xFFF3E9D6), extra = c(0xFFE0907B), textoCuerpo = c(0xFFF3E9D6))
        // El tomo a la luz de la lámpara: la tela casi negra, el oro encendido, el violeta de la lámpara y el verde de los cafés.
        TemaId.NOUVEAU -> Materia(c(0xFF1E2A24), c(0xFF101612), c(0xFF2E3C34), c(0xFFF5D488), c(0xFFBFA6DE), c(0xFF23282C), c(0xFFECE5D6), extra = c(0xFF8CCBA4), textoCuerpo = c(0xFFECE5D6))
        // El haz a la luz del fuego: el roble casi negro, la hoguera por acento y el roble bajo la luna.
        TemaId.GALIA -> Materia(c(0xFF2E2418), c(0xFF17120C), c(0xFF46372A), c(0xFFF2A040), c(0xFFA9C795), c(0xFF2C2A1E), c(0xFFF3E4C4), extra = c(0xFFE58A5C), textoCuerpo = c(0xFFF3E4C4))
        // El cuero a la luz de la lámpara: casi negro, con el ocre de la llama y el violeta de la grieta.
        TemaId.ARCONTES -> Materia(c(0xFF2A1F17), c(0xFF17110C), c(0xFF3E2E20), c(0xFFF0B24A), c(0xFFC4B0FF), c(0xFF2A2420), c(0xFFF1E2C2), extra = c(0xFF9C7BFF), textoCuerpo = c(0xFFF1E2C2))
        // El dosier en la penumbra de la consola: la lona casi negra, el rótulo ámbar encendido y la grapa con el verde de la pantalla.
        TemaId.FRENTE -> Materia(c(0xFF1C252B), c(0xFF0E1418), c(0xFF2E3A42), c(0xFFF0A04B), c(0xFF9FD8A8), c(0xFF1A2226), c(0xFFDCE8D6), extra = c(0xFFFF7A6E), textoCuerpo = c(0xFFDCE8D6))
        TemaId.ORDEN -> materiaTenida(m, n)
        TemaId.VAPOR -> materiaTenida(m, n)
        TemaId.LABORATORIO -> materiaTenida(m, n)
        TemaId.COLONOS -> materiaTenida(m, n)
        TemaId.NAPOLEON -> materiaTenida(m, n)
        TemaId.DECO -> materiaTenida(m, n)
        TemaId.BOTANICO -> materiaTenida(m, n)
        TemaId.RUINAS -> materiaTenida(m, n)
        TemaId.NAVIDAD -> materiaTenida(m, n)
        TemaId.SEDA -> materiaTenida(m, n)
        TemaId.EDO -> materiaTenida(m, n)
        TemaId.GOTICO -> materiaTenida(m, n)
        TemaId.ARCANO -> materiaTenida(m, n)
        TemaId.ANDALUS -> materiaTenida(m, n)
        TemaId.MESO -> materiaTenida(m, n)
        TemaId.MONGOL -> materiaTenida(m, n)
        TemaId.RENACIMIENTO -> materiaTenida(m, n)
        TemaId.PIRATA -> materiaTenida(m, n)
        TemaId.URSS -> materiaTenida(m, n)
        TemaId.REVOLUCION -> materiaTenida(m, n)
        TemaId.ANTIGUAS -> materiaTenida(m, n)
        // La laja a la luz del fuego: la piedra se oscurece, el ocre se enciende y la cara lisa queda en sombra.
        TemaId.CUEVA -> Materia(c(0xFF5A4634), c(0xFF2E2219), c(0xFF8A6A4A), c(0xFFE8804F), c(0xFF1A130E), c(0xFF3A2C20), c(0xFFF2DDB8), extra = c(0xFFF4C76E))
        TemaId.BASICO -> materiaTenida(m, n)
    }
}

/** El papel bajo la noche del tema: se oscurece hacia su cielo y la tinta toma su luz. */
private fun paginaTenida(p: Pagina, n: NocheTema) = Pagina(p.fondo, lerp(p.color, n.cielo, n.papel), n.tinta, lerp(n.tinta, n.cielo, 0.42f),
    lerp(p.acento, n.luz, 0.45f), lerp(p.detalle, n.luz, 0.5f), p.texto, p.tam, p.interlinea, true, p.rayas, p.capitular)

/** La página de un sueño: el papel del tema bajo el cielo de su noche. */
fun paginaNoche(t: TemaId): Pagina {
    val p = pagina(t); val n = nocheDe(t)
    return when (t) {
        TemaId.REFUGIO -> Pagina(null, c(0xFF1A1003), c(0xFFFFC870), c(0xFFB3741E), c(0xFFFFB23F), c(0xFF7CF098), p.texto, p.tam, p.interlinea, true, p.rayas)
        TemaId.CIBER -> Pagina(null, c(0xFF010405), c(0xFF9FE8F0), c(0xFF3E7880), c(0xFF00E5FF), c(0xFF5FC4D2), p.texto, p.tam, p.interlinea, true, p.rayas)
        TemaId.NEON -> Pagina(null, c(0xFF0A0610), c(0xFFF7DCEB), c(0xFF8A6A84), c(0xFFFF3D9A), c(0xFF8CFF5A), p.texto, p.tam, p.interlinea, true, p.rayas)
        TemaId.ESPACIO -> Pagina(null, c(0xFF07041A), c(0xFFECE6FA), c(0xFF8A7BB0), c(0xFFC59BFF), c(0xFFFF8AD8), p.texto, p.tam, p.interlinea, true, p.rayas)
        TemaId.ABISMO -> Pagina(null, c(0xFF020A12), c(0xFFD6F0F2), c(0xFF5E8A96), c(0xFF5CF2C6), c(0xFFE29BFF), p.texto, p.tam, p.interlinea, true, p.rayas)
        TemaId.ROMANO -> paginaTenida(p, n)
        TemaId.URBE -> paginaTenida(p, n)
        TemaId.HELENO -> paginaTenida(p, n)
        TemaId.EGIPTO -> paginaTenida(p, n)
        TemaId.MEDIEVAL -> paginaTenida(p, n)
        TemaId.TEMPLARIO -> paginaTenida(p, n)
        TemaId.DISTOPIA -> paginaTenida(p, n)
        // La funda interior de noche: el cuarto a media luz (ciudad) o el negro de terciopelo (tinta), con sus colores.
        TemaId.PSICODELIA -> if (EstadoTema.caraDe(TemaId.PSICODELIA) == Cara.BASE)
            Pagina(p.fondo, c(0xFF1F1712), c(0xFFEEE3D0), c(0xFFB9AA94), c(0xFFE8975A), c(0xFFA3BB93), p.texto, p.tam, p.interlinea, true, p.rayas, p.capitular)
            else Pagina(p.fondo, c(0xFF17131F), c(0xFFF3E9D6), c(0xFFB9AFC4), c(0xFFDD80A4), c(0xFF94A1DB), p.texto, p.tam, p.interlinea, true, p.rayas, p.capitular)
        // El papel de cartel bajo la lámpara: azul de noche, la tinta clara, el oro de la luz eléctrica y el violeta de la lámpara.
        TemaId.NOUVEAU -> Pagina(p.fondo, c(0xFF1E2230), c(0xFFECE5D6), c(0xFFADA79A), c(0xFFE8C46E), c(0xFFBFA6DE), p.texto, p.tam, p.interlinea, true, p.rayas, p.capitular)
        // La cera a la luz de la hoguera: verde negro, la tinta clara, el fuego por acento y el roble bajo la luna.
        TemaId.GALIA -> Pagina(p.fondo, c(0xFF262A1E), c(0xFFF3E4C4), c(0xFFB4AA8C), c(0xFFF2A040), c(0xFFA9C795), p.texto, p.tam, p.interlinea, true, p.rayas, p.capitular)
        // El papiro a la luz de la lámpara: pardo oscuro, la tinta clara, la llama por acento y el violeta de la grieta.
        TemaId.ARCONTES -> Pagina(p.fondo, c(0xFF2B2418), c(0xFFF1E2C2), c(0xFFB3A487), c(0xFFF0B24A), c(0xFFC4B0FF), p.texto, p.tam, p.interlinea, true, p.rayas, p.capitular)
        // La hoja de teletipo bajo el resplandor verde del radar, con el ámbar de los pilotos.
        TemaId.FRENTE -> Pagina(p.fondo, c(0xFF172024), c(0xFFDCE8D6), c(0xFF7E9488), c(0xFFF0A04B), c(0xFF9FD8A8), p.texto, p.tam, p.interlinea, true, p.rayas, p.capitular)
        TemaId.ORDEN -> paginaTenida(p, n)
        TemaId.VAPOR -> paginaTenida(p, n)
        TemaId.LABORATORIO -> paginaTenida(p, n)
        TemaId.COLONOS -> paginaTenida(p, n)
        TemaId.NAPOLEON -> paginaTenida(p, n)
        TemaId.DECO -> paginaTenida(p, n)
        TemaId.BOTANICO -> paginaTenida(p, n)
        TemaId.RUINAS -> paginaTenida(p, n)
        TemaId.NAVIDAD -> paginaTenida(p, n)
        TemaId.SEDA -> paginaTenida(p, n)
        TemaId.EDO -> paginaTenida(p, n)
        TemaId.GOTICO -> paginaTenida(p, n)
        TemaId.ARCANO -> paginaTenida(p, n)
        TemaId.ANDALUS -> paginaTenida(p, n)
        TemaId.MESO -> paginaTenida(p, n)
        TemaId.MONGOL -> paginaTenida(p, n)
        TemaId.RENACIMIENTO -> paginaTenida(p, n)
        TemaId.PIRATA -> paginaTenida(p, n)
        TemaId.URSS -> paginaTenida(p, n)
        TemaId.REVOLUCION -> paginaTenida(p, n)
        TemaId.ANTIGUAS -> paginaTenida(p, n)
        TemaId.CUEVA -> Pagina(null, c(0xFF1C140E), c(0xFFEEDFC8), c(0xFF9A8670), c(0xFFE8804F), c(0xFFF4C76E), p.texto, p.tam, p.interlinea, true, p.rayas, p.capitular)
        TemaId.BASICO -> paginaTenida(p, n)
    }
}

/** El rótulo de la página de un sueño en cada tema. */
fun rotuloSueno(t: TemaId): String = when (t) {
    TemaId.ROMANO -> "SOMNIVM"
    TemaId.URBE -> "STANOTTE HO SOGNATO"
    TemaId.CIBER -> "~/suenos/"
    TemaId.NEON -> "夢 · LO QUE SOÑÉ"
    TemaId.HELENO -> "ΟΝΕΙΡΟΣ · sueño"
    TemaId.EGIPTO -> "Resut · el sueño"
    TemaId.MEDIEVAL -> "Visión de la noche"
    TemaId.TEMPLARIO -> "Lo soñado en la vigilia"
    TemaId.DISTOPIA -> "INFORME DE ACTIVIDAD ONÍRICA"
    TemaId.PSICODELIA -> "Lo que soñé con la radio de noche"
    TemaId.NOUVEAU -> "Rêverie sous la lampe"
    TemaId.GALIA -> "Lo que trajo la noche"
    TemaId.ARCONTES -> "חלום · lo que vi de noche"
    TemaId.FRENTE -> "ESCUCHA NOCTURNA · SUEÑO INTERCEPTADO"
    TemaId.REFUGIO -> "REGISTRO ONÍRICO · TERMINAL 03"
    TemaId.ORDEN -> "PARTE NOCTURNO"
    TemaId.VAPOR -> "Sueños del turno de noche"
    TemaId.LABORATORIO -> "REGISTRO DE SUEÑO"
    TemaId.COLONOS -> "Lo soñado"
    TemaId.NAPOLEON -> "SONGE · sueño"
    TemaId.DECO -> "SUEÑOS DE CAMAROTE"
    TemaId.BOTANICO -> "Flora nocturna"
    TemaId.RUINAS -> "Sueños en la azotea"
    TemaId.NAVIDAD -> "Sueños junto al fuego"
    TemaId.SEDA -> "梦 · sueño"
    TemaId.EDO -> "夢 · sueño en la posada"
    TemaId.URSS -> "СОН · SUEÑO"
    TemaId.GOTICO -> "Visio nocturna"
    TemaId.ARCANO -> "Lo que soñé"
    TemaId.ESPACIO -> "TRANSMISIÓN NOCTURNA"
    TemaId.ABISMO -> "SUEÑO DE LA LITERA"
    TemaId.ANDALUS -> "حلم · sueño"
    TemaId.MESO -> "Lo que pintó la noche"
    TemaId.MONGOL -> "ЗҮҮД · sueño"
    TemaId.RENACIMIENTO -> "Sogno"
    TemaId.PIRATA -> "Lo soñado en el coy"
    TemaId.REVOLUCION -> "RÊVE · SUEÑO"
    TemaId.ANTIGUAS -> "VISIONES DE LA NOCHE"
    TemaId.CUEVA -> "Visiones junto al fuego"
    TemaId.BASICO -> "Sueño"
}

/** Lo que cierra la página de un sueño: el despertar, en cada tema. */
fun colofonSueno(t: TemaId): String = when (t) {
    TemaId.ROMANO -> "· EVIGILAVI ·"
    TemaId.URBE -> "— e poi mi sono svegliato —"
    TemaId.CIBER -> "-- wake --"
    TemaId.NEON -> "— abre la persiana —"
    TemaId.HELENO -> "ἐξηγέρθην · desperté"
    TemaId.EGIPTO -> "· rs: desperté ·"
    TemaId.MEDIEVAL -> "Y en esto desperté."
    TemaId.TEMPLARIO -> "Y tocaron a maitines."
    TemaId.DISTOPIA -> "FIN DEL INFORME NOCTURNO"
    TemaId.PSICODELIA -> "— sube la aguja y entra la niebla: amanece —"
    TemaId.NOUVEAU -> "— pasa el primer metro: amanece —"
    TemaId.GALIA -> "— y la hoguera se hizo brasa: amaneció —"
    TemaId.ARCONTES -> "ⲁⲓⲛⲉϩⲥⲉ · y desperté; la lámpara seguía encendida"
    TemaId.FRENTE -> "CORTE DE ESCUCHA · AMANECE"
    TemaId.REFUGIO -> "FIN DEL REGISTRO"
    TemaId.ORDEN -> "TOQUE DE DIANA"
    TemaId.VAPOR -> "— silba el tren del alba —"
    TemaId.LABORATORIO -> "fin del registro onírico"
    TemaId.COLONOS -> "Y amaneció."
    TemaId.NAPOLEON -> "Réveil."
    TemaId.DECO -> "Y sonó la campana del desayuno."
    TemaId.BOTANICO -> "Se cerraron las flores de la noche."
    TemaId.RUINAS -> "Amaneció sobre las azoteas."
    TemaId.NAVIDAD -> "Y llegó la mañana."
    TemaId.SEDA -> "Despertar en la caravana."
    TemaId.EDO -> "Se dobla el futón; sigue el camino."
    TemaId.URSS -> "ПОДЪЁМ · DE PIE"
    TemaId.GOTICO -> "Et evigilavi."
    TemaId.ARCANO -> "Y entonces desperté."
    TemaId.ESPACIO -> "FIN DE LA TRANSMISIÓN NOCTURNA"
    TemaId.ABISMO -> "Y SUBÍ A LA SUPERFICIE."
    TemaId.ANDALUS -> "واستيقظت · y desperté"
    TemaId.MESO -> "Y salió K'in por el oriente."
    TemaId.MONGOL -> "Сэрлээ · desperté"
    TemaId.RENACIMIENTO -> "E mi destai."
    TemaId.PIRATA -> "Y sonó la campana del alba."
    TemaId.REVOLUCION -> "DEBOUT · EN PIE"
    TemaId.ANTIGUAS -> "Y la compañía despertó."
    TemaId.CUEVA -> "— y el fuego aún tenía brasas —"
    TemaId.BASICO -> "Fin"
}

/** Media luna: un círculo menos otro corrido hacia un lado. */
internal fun DrawScope.mediaLuna(c: Offset, r: Float, color: Color) {
    val a = Path().apply { addOval(Rect(c, r)) }
    val b = Path().apply { addOval(Rect(Offset(c.x + r * 0.48f, c.y - r * 0.22f), r * 0.88f)) }
    drawPath(Path.combine(androidx.compose.ui.graphics.PathOperation.Difference, a, b), color)
}

/**
 * Estrellas fijas: la misma semilla da siempre el mismo cielo. Las más grandes llevan destello en cruz.
 * Los radios van en dp: 0.18 dp más hasta [max] dp (0.64 dp ≈ 1.6 px en un teléfono de densidad 2.6).
 */
internal fun DrawScope.estrellas(semilla: Int, n: Int, color: Color, area: Rect = size.toRect(), max: Float = 0.64f) {
    val u = density
    val az = java.util.Random(semilla.toLong())
    repeat(n) {
        val x = area.left + az.nextFloat() * area.width; val y = area.top + az.nextFloat() * area.height
        val rd = 0.18f + az.nextFloat() * max; val r = rd * u
        drawCircle(color.copy(alpha = 0.25f + az.nextFloat() * 0.6f), r, Offset(x, y))
        if (rd > max * 0.92f) {
            drawLine(color.copy(alpha = 0.45f), Offset(x - r * 2.8f, y), Offset(x + r * 2.8f, y), 0.32f * u)
            drawLine(color.copy(alpha = 0.45f), Offset(x, y - r * 2.8f), Offset(x, y + r * 2.8f), 0.32f * u)
        }
    }
}

private fun polarLibro(r: Float, a: Double) = Offset(r * cos(a).toFloat(), r * sin(a).toFloat())

/** Estrella de [puntas] puntas; [interior] es el radio de los valles respecto del de las puntas. */
private fun DrawScope.estrellaPuntas(ce: Offset, r: Float, color: Color, puntas: Int = 5, interior: Float = 0.42f) {
    val p = Path()
    for (i in 0 until puntas * 2) {
        val rr = if (i % 2 == 0) r else r * interior
        val q = ce + polarLibro(rr, -PI / 2 + PI * i / puntas)
        if (i == 0) p.moveTo(q.x, q.y) else p.lineTo(q.x, q.y)
    }
    p.close(); drawPath(p, color)
}

/** Asterisco de trazos (como las estrellitas de los márgenes). */
private fun DrawScope.asterisco(ce: Offset, l: Float, color: Color, brazos: Int, grosor: Float) {
    for (i in 0 until brazos / 2) { val a = 2 * PI * i / brazos; drawLine(color, ce - polarLibro(l, a), ce + polarLibro(l, a), grosor) }
}

/** Copo de nieve: seis brazos con sus ramitas. */
private fun DrawScope.copoNieve(ce: Offset, l: Float, color: Color) {
    val u = density
    for (i in 0 until 6) {
        val a = PI * i / 3
        val punta = ce + polarLibro(l, a); val medio = ce + polarLibro(l * 0.6f, a)
        drawLine(color, ce, punta, 0.32f * u)
        drawLine(color, medio, medio + polarLibro(l * 0.3f, a + 0.7), 0.28f * u); drawLine(color, medio, medio + polarLibro(l * 0.3f, a - 0.7), 0.28f * u)
    }
}

/**
 * Las estrellas de cada tema: puntos, píxeles, cruces, asteriscos, copos, rombos… La misma semilla da siempre el mismo cielo.
 * Radios y trazos en dp: el radio base es 0.18 dp más hasta [max] dp (0.64 dp ≈ 1.6 px en un teléfono de densidad 2.6).
 */
private fun DrawScope.estrellasDelTema(t: TemaId, semilla: Int, n: Int, color: Color, area: Rect = size.toRect(), max: Float = 0.64f) {
    val u = density
    val az = java.util.Random(semilla.toLong())
    repeat(n) { i ->
        val o = Offset(area.left + az.nextFloat() * area.width, area.top + az.nextFloat() * area.height)
        // [rd] en dp decide qué estrellas son grandes; [r] es el mismo radio en píxeles, para dibujar.
        val rd = 0.18f + az.nextFloat() * max; val r = rd * u
        val col = color.copy(alpha = 0.25f + az.nextFloat() * 0.6f)
        when (t) {
            TemaId.ROMANO -> drawCircle(col, r, o)
            // Con tanta luz de ciudad se ven pocas estrellas, y entre ellas pasan las luces de los aviones que van a Fiumicino.
            TemaId.URBE -> if (i % 7 == 0) { drawCircle(Color(0xFFFF6A50).copy(alpha = col.alpha), r * 0.7f, o); drawCircle(col, r * 0.5f, o + Offset(r * 2.4f, r * 0.3f)) }
                else drawCircle(col.copy(alpha = col.alpha * 0.55f), r * 0.75f, o)
            TemaId.CIBER -> drawRect(col, o, Size(r * 1.6f, r * 1.6f))
            // Luces de dron y de grúa: rayitas que cruzan el cielo turbio.
            TemaId.NEON -> drawLine(col, o, o + Offset(r * 3.2f, 0f), r * 0.7f, cap = StrokeCap.Round)
            TemaId.HELENO -> {
                drawCircle(col, r, o)
                if (rd > max * 0.92f) { drawLine(col, o - Offset(r * 2.8f, 0f), o + Offset(r * 2.8f, 0f), 0.32f * u); drawLine(col, o - Offset(0f, r * 2.8f), o + Offset(0f, r * 2.8f), 0.32f * u) }
            }
            // Las estrellas de cinco puntas de los techos de las tumbas; las pequeñas, puntos.
            TemaId.EGIPTO -> {
                if (rd > max * 0.5f) {
                    val p = Path()
                    for (k in 0 until 10) {
                        val q = o + polarLibro(if (k % 2 == 0) r * 2.2f else r * 0.9f, -PI / 2 + PI * k / 5)
                        if (k == 0) p.moveTo(q.x, q.y) else p.lineTo(q.x, q.y)
                    }
                    p.close(); drawPath(p, col)
                } else drawCircle(col, r * 0.8f, o)
            }
            TemaId.MEDIEVAL -> asterisco(o, r * 1.7f, col, 6, 0.36f * u)
            TemaId.TEMPLARIO -> drawPath(cruzPatada(o, r * 1.8f), col)
            TemaId.DISTOPIA -> drawCircle(col.copy(alpha = col.alpha * 0.45f), r * 0.8f, o)
            // La ciudad: estrellas finas y tibias sobre los tejados, alguna con su halo de niebla. La tinta: puntos de las tres
            // tintas y, de tanto en tanto, un disco chico con su anillo.
            TemaId.PSICODELIA -> if (EstadoTema.caraDe(TemaId.PSICODELIA) == Cara.BASE) {
                if (i % 7 == 0) drawCircle(col.copy(alpha = col.alpha * 0.2f), r * 2.2f, o)
                drawCircle(col.copy(alpha = col.alpha * 0.8f), r * 0.6f, o)
            } else {
                val tinte = listOf(TrazosTinta.Tinta.MAGENTA, TrazosTinta.Tinta.ULTRAMAR, TrazosTinta.Tinta.BERMELLON)[i % 3].let { TrazosTinta.tinta(it, true, 0f) }.copy(alpha = col.alpha)
                if (i % 6 == 0) { drawCircle(tinte, r * 1.6f, o, style = Stroke(0.4f * u)); drawCircle(col, r * 0.5f, o) }
                else drawCircle(tinte.copy(alpha = col.alpha * 0.8f), r * 0.7f, o)
            }
            // Sobre los tejados, estrellas finas y, de tanto en tanto, una luz eléctrica lejana: una florecita de cuatro pétalos.
            TemaId.NOUVEAU -> if (i % 8 == 0) {
                val luz = TrazosNouveau.LUZ.copy(alpha = col.alpha)
                drawCircle(TrazosNouveau.LUZ_HALO.copy(alpha = col.alpha * 0.25f), r * 2.6f, o)
                for (k in 0 until 4) { val a = PI / 2 * k; drawPath(TrazosNouveau.petalo(o, o + polarLibro(r * 1.9f, a), r * 1.3f), luz) }
            } else drawCircle(col.copy(alpha = col.alpha * 0.8f), r * 0.65f, o)
            // Estrellas finas sobre el robledal y, de tanto en tanto, una chispa que sube de las hogueras, con su estela.
            TemaId.GALIA -> if (i % 9 == 0) {
                val chispa = Color(0xFFF2A040).copy(alpha = col.alpha)
                drawPath(Path().apply { moveTo(o.x, o.y); quadraticTo(o.x + r * 1.4f, o.y + r * 2f, o.x + r * 0.4f, o.y + r * 4f) }, chispa.copy(alpha = col.alpha * 0.4f), style = Stroke(0.3f * u))
                drawCircle(chispa, r * 0.7f, o)
            } else drawCircle(col, r * 0.75f, o)
            // Estrellas finas y, de tanto en tanto, una chispa de la luz de arriba: blanca, con su halo violeta.
            TemaId.ARCONTES -> if (i % 11 == 0) { drawCircle(Color(0xFF9C7BFF).copy(alpha = col.alpha * 0.3f), r * 2.4f, o); drawCircle(Color(0xFFF4F1FF).copy(alpha = col.alpha), r * 0.75f, o) }
                else drawCircle(col.copy(alpha = col.alpha * 0.7f), r * 0.6f, o)
            // Ecos en la pantalla de radar: puntos, y de vez en cuando un contacto encerrado en las cuatro esquinas de la mira.
            TemaId.FRENTE -> {
                drawCircle(col, r * 0.7f, o)
                if (i % 6 == 0) {
                    val l = r * 2.6f; val k = l * 0.45f; val g = 0.3f * u
                    for (sx in listOf(-1f, 1f)) for (sy in listOf(-1f, 1f)) {
                        val e = o + Offset(sx * l, sy * l)
                        drawLine(col, e, e - Offset(sx * k, 0f), g); drawLine(col, e, e - Offset(0f, sy * k), g)
                    }
                }
            }
            TemaId.REFUGIO -> { val p = r * 0.8f; drawRect(col, Offset(o.x - p / 2, o.y - p * 1.5f), Size(p, p * 3)); drawRect(col, Offset(o.x - p * 1.5f, o.y - p / 2), Size(p * 3, p)) }
            TemaId.ORDEN -> { drawLine(col, o - Offset(r * 2.4f, 0f), o + Offset(r * 2.4f, 0f), 0.4f * u); drawLine(col, o - Offset(0f, r * 2.4f), o + Offset(0f, r * 2.4f), 0.4f * u); drawCircle(col, r * 0.7f, o) }
            // Con tanto hollín apenas se ven estrellas: son chispas de la chimenea que suben, con su halo.
            TemaId.VAPOR -> { drawCircle(col.copy(alpha = col.alpha * 0.25f), r * 2f, o); drawCircle(col, r * 0.6f, o); if (i % 5 == 0) drawLine(col.copy(alpha = col.alpha * 0.5f), o, o + Offset(-r * 1.5f, r * 3f), 0.32f * u) }
            TemaId.LABORATORIO -> { drawLine(col, o - Offset(r * 1.5f, 0f), o + Offset(r * 1.5f, 0f), 0.28f * u); drawLine(col, o - Offset(0f, r * 1.5f), o + Offset(0f, r * 1.5f), 0.28f * u) }
            TemaId.COLONOS -> { drawCircle(col, r * 0.8f, o); drawCircle(col.copy(alpha = col.alpha * 0.3f), r * 2f, o, style = Stroke(0.24f * u)) }
            TemaId.NAPOLEON -> estrellaPuntas(o, r * 1.8f, col, 5, 0.42f)
            // Destellos finos de cuatro puntas, como las bombillas de una marquesina vistas de lejos.
            TemaId.DECO -> estrellaPuntas(o, r * 1.7f, col, 4, 0.2f)
            TemaId.BOTANICO -> { drawCircle(col.copy(alpha = col.alpha * 0.25f), r * 3f, o); drawCircle(col, r * 0.8f, o) }
            // Sin luz eléctrica, el cielo de la ciudad vuelve a llenarse de estrellas: crucecitas nítidas.
            TemaId.RUINAS -> { drawLine(col, o - Offset(r * 1.4f, 0f), o + Offset(r * 1.4f, 0f), r * 0.4f); drawLine(col, o - Offset(0f, r * 1.4f), o + Offset(0f, r * 1.4f), r * 0.4f); drawCircle(col, r * 0.5f, o) }
            TemaId.NAVIDAD -> copoNieve(o, r * 2.2f, col)
            TemaId.SEDA -> drawPath(Path().apply { moveTo(o.x, o.y - r * 1.6f); lineTo(o.x + r, o.y); lineTo(o.x, o.y + r * 1.6f); lineTo(o.x - r, o.y); close() }, col)
            // Copos de pan de oro (kirihaku), como los que se esparcen sobre los biombos.
            TemaId.EDO -> rotate(((o.x * 7f) % 40f) - 20f, o) { drawRect(col, Offset(o.x - r * 0.8f, o.y - r * 0.8f), Size(r * 1.6f, r * 1.6f)) }
            TemaId.GOTICO -> estrellaPuntas(o, r * 2f, col, 8, 0.5f)
            // Estrellas veladas por la niebla: un halo y un punto.
            TemaId.ARCANO -> { drawCircle(col.copy(alpha = col.alpha * 0.25f), r * 2.4f, o); drawCircle(col, r * 0.6f, o) }
            TemaId.ESPACIO -> drawCircle(listOf(col, Color(0xFF8AB4FF), Color(0xFFFFB86B))[i % 3].copy(alpha = col.alpha), r, o)
            // Plancton con luz propia: un punto y su halo, verde agua, violeta o azul.
            TemaId.ABISMO -> { val luz = listOf(col, Color(0xFF5CF2C6), Color(0xFFE29BFF))[i % 3]; drawCircle(luz.copy(alpha = col.alpha * 0.25f), r * 2.4f, o); drawCircle(luz.copy(alpha = col.alpha), r * 0.8f, o) }
            TemaId.ANDALUS -> estrellaPuntas(o, r * 1.8f, col, 6, 0.55f)
            // Lamat, el signo de Venus: la estrella de cuatro puntas con un punto en cada hueco.
            TemaId.MESO -> { estrellaPuntas(o, r * 1.7f, col, 4, 0.3f); for (k in 0 until 4) { val a = Math.toRadians(45.0 + 90.0 * k); drawCircle(col, r * 0.28f, Offset(o.x + r * 1.1f * cos(a).toFloat(), o.y + r * 1.1f * sin(a).toFloat())) } }
            TemaId.MONGOL -> drawCircle(col, r * 1.2f, o, style = Stroke(0.36f * u))
            TemaId.RENACIMIENTO -> { val l = r * 1.3f; drawLine(col, o + Offset(-l, -l), o + Offset(l, l), 0.36f * u); drawLine(col, o + Offset(-l, l), o + Offset(l, -l), 0.36f * u) }
            // Las estrellas de marear de las cartas: cuatro puntas, la vertical más larga.
            TemaId.PIRATA -> { val l = r * 1.7f; drawLine(col, o + Offset(0f, -l), o + Offset(0f, l), 0.32f * u); drawLine(col, o + Offset(-l * 0.6f, 0f), o + Offset(l * 0.6f, 0f), 0.32f * u); drawCircle(col, r * 0.45f, o) }
            TemaId.URSS -> if (i % 9 == 0) estrellaPuntas(o, r * 2.2f, Color(0xFFE53935).copy(alpha = col.alpha), 5, 0.42f) else drawCircle(col, r * 0.8f, o)
            TemaId.REVOLUCION -> drawCircle(listOf(Color(0xFF8FA6E8), col, Color(0xFFE57373))[i % 3].copy(alpha = col.alpha), r, o)
            TemaId.ANTIGUAS -> estrellaPuntas(o, r * 2.2f, col, 4, 0.3f)
            // Puntos de dos en dos, como las parejas de puntos pintados en la roca.
            TemaId.CUEVA -> { drawCircle(col, r * 0.8f, o); drawCircle(col.copy(alpha = col.alpha * 0.5f), r * 0.5f, o + Offset(r * 2.2f, r * 0.6f)) }
            TemaId.BASICO -> drawCircle(col, r * 0.8f, o)
        }
    }
}

/**
 * La luna (o lo que alumbra la noche) de cada tema. Con [sola], solo la figura principal, sin lo que la acompaña
 * (para los lomos, que son angostos).
 */
private fun DrawScope.lunaDelTema(t: TemaId, ce: Offset, r: Float, n: NocheTema, sola: Boolean = false) {
    val luna = n.luna
    // Los trazos finos van en dp (0.4 dp ≈ 1 px en un teléfono de densidad 2.6); lo demás es proporcional a [r].
    val u = density
    when (t) {
        // Luna llena con su halo, como sobre el Foro.
        TemaId.ROMANO -> { drawCircle(luna.copy(alpha = 0.18f), r * 1.45f, ce); drawCircle(luna, r * 0.9f, ce); drawCircle(n.cielo.copy(alpha = 0.18f), r * 0.25f, ce + Offset(-r * 0.25f, -r * 0.1f)) }
        // La luna que sale detrás de una cúpula, con su linterna recortada.
        TemaId.URBE -> {
            drawCircle(luna.copy(alpha = 0.16f), r * 1.5f, ce); drawCircle(luna, r * 0.9f, ce)
            if (!sola) {
                val base = ce.y + r * 0.95f
                drawArc(n.cielo, 180f, 180f, true, Offset(ce.x - r * 1.1f, base - r * 0.9f), Size(r * 2.2f, r * 1.8f))
                drawRect(n.cielo, Offset(ce.x - r * 0.12f, base - r * 1.25f), Size(r * 0.24f, r * 0.4f))
            }
        }
        // Una media luna hecha de cuadritos, como en una consola.
        TemaId.CIBER -> {
            val paso = maxOf(r / 3.5f, 1f); var y = -r
            while (y <= r) {
                var x = -r
                while (x <= r) {
                    val dentro = x * x + y * y <= r * r
                    val fuera = (x - r * 0.48f) * (x - r * 0.48f) + (y + r * 0.22f) * (y + r * 0.22f) > r * 0.88f * r * 0.88f
                    if (dentro && fuera) drawRect(luna, Offset(ce.x + x - paso * 0.45f, ce.y + y - paso * 0.45f), Size(paso * 0.9f, paso * 0.9f))
                    x += paso
                }
                y += paso
            }
        }
        // Una luna de neón: el tubo curvo con su halo y, al lado, el letrero vertical de un bar (月, «luna»).
        TemaId.NEON -> {
            val tubo = Path().apply { addArc(Rect(ce.x - r, ce.y - r, ce.x + r, ce.y + r), 110f, 260f) }
            drawPath(tubo, n.luz.copy(alpha = 0.25f), style = Stroke(r * 0.45f, cap = StrokeCap.Round))
            drawPath(tubo, n.luz, style = Stroke(r * 0.14f, cap = StrokeCap.Round))
            if (!sola) {
                val o = Offset(ce.x + r * 1.9f, ce.y - r * 0.9f)
                drawRect(n.luz.copy(alpha = 0.2f), o, Size(r * 0.8f, r * 2.2f), style = Stroke(r * 0.08f))
                repeat(3) { k -> drawLine(n.luz.copy(alpha = 0.8f), o + Offset(r * 0.2f, r * (0.45f + k * 0.6f)), o + Offset(r * 0.6f, r * (0.45f + k * 0.6f)), r * 0.09f) }
            }
        }
        // Selene: la media luna tumbada como una barca, y las Pléyades al lado.
        TemaId.HELENO -> {
            rotate(-90f, ce) { mediaLuna(ce, r, luna) }
            if (!sola) listOf(0f to 0f, 0.8f to -0.3f, 1.4f to 0.2f, 0.6f to 0.6f, -0.5f to 0.5f, 1.9f to -0.4f, 0.2f to -0.9f).forEach { (x, y) ->
                drawCircle(luna, r * 0.1f, ce + Offset(-r * 3f + x * r * 0.5f, r * 0.3f + y * r * 0.5f))
            }
        }
        // La luna de Jonsu: el creciente como una cuna con el disco encima; al lado, el cinturón de Sah (Orión) y Sopdet (Sirio).
        TemaId.EGIPTO -> {
            rotate(-90f, ce) { mediaLuna(ce, r, luna) }
            drawCircle(luna.copy(alpha = luna.alpha * 0.85f), r * 0.42f, ce - Offset(0f, r * 0.62f))
            if (!sola) {
                listOf(-2.6f to 0.95f, -2.2f to 0.8f, -1.8f to 0.65f).forEach { (x, y) -> drawCircle(luna, r * 0.09f, ce + Offset(x * r, y * r)) }
                drawCircle(luna, r * 0.16f, ce + Offset(-3.4f * r, 1.6f * r))
            }
        }
        // Media luna con una estrellita de seis puntas, como en los márgenes iluminados.
        TemaId.MEDIEVAL -> { mediaLuna(ce, r, luna); if (!sola) asterisco(ce + Offset(-r * 1.9f, r * 0.6f), r * 0.45f, luna, 6, 0.56f * u) }
        // Media luna sobre la torre de vigía, con su antorcha.
        TemaId.TEMPLARIO -> { mediaLuna(ce, r, luna)
            if (!sola) { val b = ce + Offset(-r * 2.2f, r * 0.4f); drawRect(luna.copy(alpha = 0.7f), Offset(b.x - r * 0.3f, b.y), Size(r * 0.6f, r * 1.4f))
                for (k in 0 until 2) drawRect(luna.copy(alpha = 0.7f), Offset(b.x - r * 0.3f + k * r * 0.4f, b.y - r * 0.22f), Size(r * 0.2f, r * 0.22f))
                drawCircle(Color(0xFFF0A040).copy(alpha = 0.8f), r * 0.12f, Offset(b.x + r * 0.42f, b.y + r * 0.2f)) } }
        // Una luna gris cortada por el haz de un reflector.
        TemaId.DISTOPIA -> {
            drawCircle(luna.copy(alpha = 0.75f), r, ce)
            if (!sola) drawPath(Path().apply { moveTo(ce.x - r * 2.2f, ce.y + r * 2.6f); lineTo(ce.x - r * 0.2f, ce.y - r * 1.4f); lineTo(ce.x + r * 0.8f, ce.y - r * 1.2f); close() }, luna.copy(alpha = 0.16f))
        }
        // La luna llena sobre los tejados y, al lado, el frontón de una casa victoriana gris con una ventana encendida. En la
        // ciudad, la luna con su halo de niebla y la ventana tibia de una lámpara; en la tinta, la luna con sus anillos que
        // ondulan, en magenta y ultramar, y la ventana impresa en bermellón.
        TemaId.PSICODELIA -> {
            val ciudad = EstadoTema.caraDe(TemaId.PSICODELIA) == Cara.BASE
            if (ciudad) drawCircle(luna.copy(alpha = 0.14f), r * 1.6f, ce)
            else for (k in 1..3) {
                val anillo = Path()
                for (q in 0..72) { val a = 2 * PI * q / 72; val rr = r * (0.95f + 0.3f * k) * (1f + 0.04f * sin(8 * a + k).toFloat())
                    val x = ce.x + rr * cos(a).toFloat(); val y = ce.y + rr * sin(a).toFloat(); if (q == 0) anillo.moveTo(x, y) else anillo.lineTo(x, y) }
                anillo.close()
                drawPath(anillo, TrazosTinta.tinta(if (k % 2 == 0) TrazosTinta.Tinta.ULTRAMAR else TrazosTinta.Tinta.MAGENTA, true, 0f).copy(alpha = 0.45f), style = Stroke(0.6f * u))
            }
            drawCircle(luna, r * 0.85f, ce)
            if (!sola) {
                val b = ce + Offset(-r * 3.8f, r * 2.7f)
                val casa = lerp(n.cielo, if (ciudad) TrazosCiudad.CASA_GRIS else Color.Black, if (ciudad) 0.25f else 0.4f)
                val frente = Path().apply {
                    moveTo(b.x - r * 1.3f, b.y); lineTo(b.x - r * 1.3f, b.y - r * 1.5f); lineTo(b.x, b.y - r * 2.4f)
                    lineTo(b.x + r * 1.3f, b.y - r * 1.5f); lineTo(b.x + r * 1.3f, b.y); close()
                }
                drawPath(frente, casa)
                drawPath(Path().apply { moveTo(b.x - r * 1.45f, b.y - r * 1.42f); lineTo(b.x, b.y - r * 2.4f); lineTo(b.x + r * 1.45f, b.y - r * 1.42f) }, luna.copy(alpha = 0.3f), style = Stroke(0.5f * u))
                drawCircle(luna.copy(alpha = 0.3f), r * 0.14f, Offset(b.x, b.y - r * 1.85f))
                val ventana = if (ciudad) TrazosCiudad.LAMPARA else TrazosTinta.tinta(TrazosTinta.Tinta.BERMELLON, true, 0f)
                drawRect(ventana.copy(alpha = 0.85f), Offset(b.x - r * 0.8f, b.y - r * 1.2f), Size(r * 0.6f, r * 0.7f))
                drawRect(casa.copy(alpha = 0.6f), Offset(b.x + r * 0.2f, b.y - r * 1.2f), Size(r * 0.6f, r * 0.7f))
                listOf(b.x - r * 0.5f, b.x + r * 0.5f).forEach { x -> drawLine(casa, Offset(x, b.y - r * 1.2f), Offset(x, b.y - r * 0.5f), 0.5f * u) }
            }
        }
        // La luna creciente sobre París y, al lado, un candelabro de fundición de una entrada de metro (desde 1901), con su tallo
        // que se curva y su farol encendido.
        TemaId.NOUVEAU -> {
            drawCircle(luna.copy(alpha = 0.14f), r * 1.4f, ce)
            mediaLuna(ce, r * 0.9f, luna)
            if (!sola) {
                val pie = Offset(ce.x - r * 2.4f, ce.y + r * 2.6f)
                val tope = Offset(ce.x - r * 2.9f, ce.y - r * 0.3f)
                val hierro = lerp(TrazosNouveau.HIERRO, n.cielo, 0.2f)
                drawPath(Path().apply { moveTo(pie.x, pie.y); cubicTo(pie.x + r * 0.3f, pie.y - r * 1.2f, tope.x - r * 0.4f, tope.y + r * 1.2f, tope.x, tope.y) }, hierro, style = Stroke(0.7f * u))
                drawCircle(TrazosNouveau.FAROL.copy(alpha = 0.3f), r * 0.55f, tope + Offset(r * 0.05f, r * 0.15f))
                drawPath(TrazosNouveau.petalo(tope + Offset(0f, r * 0.42f), tope + Offset(r * 0.05f, -r * 0.2f), r * 0.42f), TrazosNouveau.FAROL)
            }
        }
        // La luna del sexto día, con la que se corta el muérdago (Plinio): el creciente gordo, con su halo; al lado, el oppidum en
        // su colina, con la empalizada y la lumbre de una casa.
        TemaId.GALIA -> {
            drawCircle(luna.copy(alpha = 0.14f), r * 1.45f, ce)
            val disco = Path().apply { addOval(Rect(ce, r * 0.9f)) }
            val sombra = Path().apply { addOval(Rect(Offset(ce.x - r * 0.72f, ce.y - r * 0.05f), r * 0.94f)) }
            drawPath(Path.combine(androidx.compose.ui.graphics.PathOperation.Difference, disco, sombra), luna)
            if (!sola) {
                val base = ce.y + r * 2.3f; val x0 = ce.x - r * 4.4f; val x1 = ce.x - r * 0.9f
                val medio = (x0 + x1) / 2; val mitad = (x1 - x0) / 2
                val colina = Path().apply { moveTo(x0, base); cubicTo(x0 + r * 0.8f, base - r * 1.5f, x1 - r * 0.9f, base - r * 1.6f, x1, base); close() }
                drawPath(colina, lerp(n.cielo, luna, 0.16f))
                // La empalizada sigue la cresta de la colina.
                var x = medio - mitad * 0.62f
                while (x < medio + mitad * 0.62f) {
                    val f = (x - medio) / mitad
                    val cima = base - r * 1.17f * (1f - f * f)
                    drawLine(lerp(n.cielo, luna, 0.34f), Offset(x, cima + r * 0.1f), Offset(x, cima - r * 0.32f), 0.4f * u)
                    x += r * 0.22f
                }
                val fuego = Offset(medio + mitad * 0.2f, base - r * 1.17f * (1f - 0.04f) - r * 0.08f)
                drawCircle(n.luz.copy(alpha = 0.3f), r * 0.32f, fuego)
                drawCircle(n.luz, r * 0.1f, fuego)
            }
        }
        // La luna en la primera de las siete esferas: el creciente y, alrededor, los arcos finos de las esferas de arriba; al
        // lado, un hilo de la grieta de luz.
        TemaId.ARCONTES -> {
            mediaLuna(ce, r * 0.7f, luna)
            if (!sola) {
                for (k in 1..3) drawArc(Color(0xFF6E6A9E).copy(alpha = 0.7f - k * 0.15f), 150f, 240f, false, Offset(ce.x - r * (0.8f + 0.45f * k), ce.y - r * (0.8f + 0.45f * k)),
                    Size(r * (1.6f + 0.9f * k) , r * (1.6f + 0.9f * k)), style = Stroke(0.4f * u))
                with(TrazosArcontes) { grieta(ce + Offset(-r * 3.2f, -r * 0.4f), ce + Offset(-r * 3f, r * 1.2f), 0.5f * u, 0.7f, 5) }
            }
        }
        // La luna del mundo ocupado, con sus cráteres y un arco de alcance del radar; al lado, la torre de antena con su piloto rojo.
        TemaId.FRENTE -> {
            drawCircle(luna.copy(alpha = 0.12f), r * 1.4f, ce); drawCircle(luna, r * 0.85f, ce)
            drawCircle(n.cielo.copy(alpha = 0.16f), r * 0.2f, ce + Offset(-r * 0.3f, -r * 0.2f)); drawCircle(n.cielo.copy(alpha = 0.12f), r * 0.13f, ce + Offset(r * 0.28f, r * 0.32f))
            drawArc(n.luz.copy(alpha = 0.35f), 200f, 110f, false, Offset(ce.x - r * 1.6f, ce.y - r * 1.6f), Size(r * 3.2f, r * 3.2f), style = Stroke(0.4f * u))
            if (!sola) {
                val x = ce.x - r * 2.6f; val pie = ce.y + r * 2.4f; val tope = ce.y - r * 0.5f; val torre = luna.copy(alpha = 0.55f)
                drawLine(torre, Offset(x - r * 0.35f, pie), Offset(x, tope), 0.44f * u); drawLine(torre, Offset(x + r * 0.35f, pie), Offset(x, tope), 0.44f * u)
                for (k in 1..4) { val f = k / 5f; val y = pie + (tope - pie) * f; val a = r * 0.35f * (1f - f); drawLine(torre, Offset(x - a, y), Offset(x + a, y), 0.32f * u) }
                drawLine(torre, Offset(x, tope), Offset(x, tope - r * 0.5f), 0.4f * u)
                drawCircle(Color(0xFFD9372B).copy(alpha = 0.25f), r * 0.32f, Offset(x, tope - r * 0.55f)); drawCircle(Color(0xFFD9372B), r * 0.1f, Offset(x, tope - r * 0.55f))
            }
        }
        // Luna de fósforo: un círculo hecho de líneas de barrido.
        TemaId.REFUGIO -> {
            drawCircle(n.luz, r, ce, style = Stroke(0.4f * u))
            val paso = maxOf(r / 5f, 1f); var y = -r + paso
            while (y < r) { val m = sqrt(r * r - y * y); drawLine(n.luz.copy(alpha = 0.8f), Offset(ce.x - m, ce.y + y), Offset(ce.x + m, ce.y + y), 0.48f * u); y += paso }
        }
        // Media luna de acero: un semicírculo recto, con su anillo.
        TemaId.ORDEN -> { drawArc(luna, 90f, 180f, true, Offset(ce.x - r, ce.y - r), Size(2 * r, 2 * r)); drawCircle(luna.copy(alpha = 0.4f), r * 1.25f, ce, style = Stroke(0.48f * u)) }
        // En lugar de luna, el reloj de la estación, con la hora del ferrocarril: esfera, doce marcas y las dos agujas.
        TemaId.VAPOR -> {
            drawCircle(luna.copy(alpha = 0.16f), r * 1.5f, ce); drawCircle(luna, r * 0.95f, ce)
            drawCircle(n.cielo.copy(alpha = 0.55f), r * 0.95f, ce, style = Stroke(r * 0.08f))
            for (k in 0 until 12) { val a = k * PI / 6; drawLine(n.cielo.copy(alpha = 0.6f), ce + Offset((r * 0.78f * cos(a)).toFloat(), (r * 0.78f * sin(a)).toFloat()), ce + Offset((r * 0.66f * cos(a)).toFloat(), (r * 0.66f * sin(a)).toFloat()), r * 0.06f) }
            drawLine(n.cielo.copy(alpha = 0.75f), ce, ce + Offset(-r * 0.3f, -r * 0.38f), r * 0.08f)
            drawLine(n.cielo.copy(alpha = 0.75f), ce, ce + Offset(r * 0.55f, -r * 0.1f), r * 0.05f)
            if (!sola) drawRect(n.cielo, Offset(ce.x - r * 0.08f, ce.y - r * 1.5f), Size(r * 0.16f, r * 0.55f))
        }
        // Diagrama de fase: la mitad iluminada y las marcas de los grados.
        TemaId.LABORATORIO -> {
            drawCircle(luna, r, ce, style = Stroke(0.48f * u))
            drawArc(luna, -90f, 180f, true, Offset(ce.x - r, ce.y - r), Size(2 * r, 2 * r))
            if (!sola) for (i in 0 until 12) { val a = PI * i / 6; drawLine(luna.copy(alpha = 0.6f), ce + polarLibro(r * 1.15f, a), ce + polarLibro(r * 1.35f, a), 0.4f * u) }
        }
        // Media luna y el Carro (la Osa Mayor), con que se orientaban los colonos.
        TemaId.COLONOS -> {
            mediaLuna(ce, r, luna)
            if (!sola) {
                val s = r * 0.55f; val o = ce + Offset(-r * 2.8f, r * 0.4f)
                val puntos = listOf(-1.6f to -0.5f, -1.0f to -0.3f, -0.45f to -0.15f, 0f to 0f, 0.1f to 0.6f, 0.9f to 0.65f, 0.95f to 0.05f).map { (x, y) -> o + Offset(x * s, y * s) }
                puntos.zipWithNext().forEach { (a, b) -> drawLine(luna.copy(alpha = 0.35f), a, b, 0.32f * u) }
                drawLine(luna.copy(alpha = 0.35f), puntos[6], puntos[3], 0.32f * u)
                puntos.forEach { drawCircle(luna, s * 0.14f, it) }
            }
        }
        // La estrella del Emperador junto a la luna.
        TemaId.NAPOLEON -> { mediaLuna(ce, r * 0.85f, luna); if (!sola) estrellaPuntas(ce + Offset(-r * 2f, r * 0.4f), r * 0.7f, n.luz, 5, 0.42f) }
        // La luna creciente junto a la aguja de un rascacielos escalonado.
        TemaId.DECO -> {
            mediaLuna(ce, r * 0.85f, luna)
            if (!sola) {
                val x = ce.x - r * 2.2f; val b = ce.y + r * 2.4f; val torre = n.luz.copy(alpha = 0.3f)
                drawRect(torre, Offset(x - r * 0.6f, b - r * 1.6f), Size(r * 1.2f, r * 1.6f))
                drawRect(torre, Offset(x - r * 0.4f, b - r * 2.2f), Size(r * 0.8f, r * 0.6f))
                drawRect(torre, Offset(x - r * 0.2f, b - r * 2.7f), Size(r * 0.4f, r * 0.5f))
                drawLine(torre, Offset(x, b - r * 2.7f), Offset(x, b - r * 3.4f), r * 0.08f)
            }
        }
        // Una polilla nocturna cruza la luna llena.
        TemaId.BOTANICO -> {
            drawCircle(luna, r, ce)
            val o = ce + Offset(r * 0.15f, r * 0.15f); val s = r * 0.5f
            drawPath(Path().apply { moveTo(o.x, o.y); lineTo(o.x - s, o.y - s * 0.7f); lineTo(o.x - s * 0.8f, o.y + s * 0.5f); close() }, n.cielo)
            drawPath(Path().apply { moveTo(o.x, o.y); lineTo(o.x + s, o.y - s * 0.7f); lineTo(o.x + s * 0.8f, o.y + s * 0.5f); close() }, n.cielo)
            drawLine(n.cielo, o + Offset(0f, -s * 0.3f), o + Offset(0f, s * 0.5f), s * 0.18f)
            drawLine(n.cielo, o + Offset(0f, -s * 0.3f), o + Offset(-s * 0.35f, -s * 0.8f), 0.4f * u); drawLine(n.cielo, o + Offset(0f, -s * 0.3f), o + Offset(s * 0.35f, -s * 0.8f), 0.4f * u)
        }
        TemaId.RUINAS -> {
            // La luna llena detrás de la punta de una torre rota, con su antena doblada.
            drawCircle(luna, r, ce)
            val b = ce.y + r * 1.1f
            drawPath(Path().apply { moveTo(ce.x - r * 0.9f, b); lineTo(ce.x - r * 0.9f, ce.y + r * 0.1f); lineTo(ce.x - r * 0.6f, ce.y - r * 0.15f); lineTo(ce.x - r * 0.45f, ce.y + r * 0.2f); lineTo(ce.x - r * 0.2f, ce.y + r * 0.05f); lineTo(ce.x - r * 0.1f, b); close() }, n.cielo)
            drawLine(n.cielo, Offset(ce.x - r * 0.6f, ce.y - r * 0.15f), Offset(ce.x - r * 0.55f, ce.y - r * 0.7f), 0.6f * u)
            drawLine(n.cielo, Offset(ce.x - r * 0.55f, ce.y - r * 0.7f), Offset(ce.x - r * 0.3f, ce.y - r * 0.85f), 0.6f * u)
        }
        // La estrella de Belén, con su cola larga, y una luna pequeña.
        TemaId.NAVIDAD -> {
            if (!sola) mediaLuna(ce + Offset(r * 0.6f, -r * 0.4f), r * 0.55f, luna)
            val o = if (sola) ce else ce + Offset(-r * 1.4f, r * 0.1f)
            drawCircle(n.luz.copy(alpha = 0.18f), r * 0.7f, o)
            val k = r * 0.14f
            drawPath(Path().apply {
                moveTo(o.x, o.y - r * 0.8f); lineTo(o.x + k, o.y - k); lineTo(o.x + r * 0.6f, o.y); lineTo(o.x + k, o.y + k)
                lineTo(o.x, o.y + r * 1.9f); lineTo(o.x - k, o.y + k); lineTo(o.x - r * 0.6f, o.y); lineTo(o.x - k, o.y - k); close()
            }, n.luz)
        }
        // Luna llena de otoño tras dos nubes alargadas.
        TemaId.SEDA -> {
            drawCircle(luna, r, ce)
            listOf(-0.35f, 0.3f).forEachIndexed { i, f -> drawRoundRect(n.cielo.copy(alpha = 0.85f), Offset(ce.x - r * (1.3f - i * 0.5f), ce.y + r * f), Size(r * 1.8f, r * 0.32f), CornerRadius(r * 0.16f)) }
        }
        // La luna llena con tres gansos salvajes (karigane) que la cruzan, un motivo de otoño de los grabados.
        TemaId.EDO -> {
            drawCircle(luna, r, ce)
            for (i in 0 until 3) {
                val g = Offset(ce.x - r * 0.55f + i * r * 0.5f, ce.y - r * 0.15f + i * r * 0.2f); val a = r * (0.2f - i * 0.03f)
                drawPath(Path().apply { moveTo(g.x - a, g.y - a * 0.35f); quadraticTo(g.x - a * 0.4f, g.y - a * 0.5f, g.x, g.y); quadraticTo(g.x + a * 0.4f, g.y - a * 0.5f, g.x + a, g.y - a * 0.35f) },
                    n.cielo, style = Stroke(r * 0.07f))
            }
        }
        // Estrella de oro de ocho puntas, como en la bóveda de la capilla.
        TemaId.GOTICO -> { estrellaPuntas(ce, r, n.luz, 8, 0.5f); drawCircle(n.cielo, r * 0.18f, ce) }
        // La luna en la fase de esta noche (calculada), con dos bandas de niebla que la cruzan.
        TemaId.ARCANO -> {
            val k = (Temas.edadLuna(java.time.LocalDate.now()) / 29.530588853 * 2).toFloat()
            val dx = if (k <= 1f) -2f * r * k else 2f * r * (2f - k)
            drawCircle(luna.copy(alpha = 0.14f), r * 1.5f, ce)
            clipPath(Path().apply { addOval(Rect(ce, r * 0.9f)) }) { drawCircle(luna, r * 0.9f, ce); drawCircle(n.cielo, r * 0.92f, ce + Offset(dx, 0f)) }
            listOf(0.15f, 0.45f).forEach { f -> drawRect(n.cielo.copy(alpha = 0.55f), Offset(ce.x - r * 1.6f, ce.y + r * f), Size(r * 3.2f, r * 0.14f)) }
        }
        // Un planeta con su anillo.
        TemaId.ESPACIO -> { drawCircle(luna, r * 0.75f, ce); rotate(-20f, ce) { drawOval(n.luz, Offset(ce.x - r * 1.5f, ce.y - r * 0.38f), Size(r * 3f, r * 0.76f), style = Stroke(0.64f * u)) } }
        // La linterna del rape: la luz al final de su varilla curva, con su halo.
        TemaId.ABISMO -> {
            drawCircle(n.luz.copy(alpha = 0.2f), r * 1.5f, ce)
            drawPath(Path().apply { moveTo(ce.x - r * 1.6f, ce.y + r * 1.8f); quadraticTo(ce.x - r * 1.4f, ce.y - r * 0.6f, ce.x - r * 0.4f, ce.y - r * 0.2f) }, n.luz.copy(alpha = 0.7f), style = Stroke(r * 0.12f))
            drawCircle(luna, r * 0.55f, ce); drawCircle(Color.White.copy(alpha = 0.7f), r * 0.18f, ce - Offset(r * 0.15f, r * 0.15f))
        }
        // Media luna y la estrella de ocho puntas (dos cuadrados girados).
        TemaId.ANDALUS -> {
            mediaLuna(ce, r, luna)
            if (!sola) {
                val e = ce + Offset(-r * 1.8f, r * 0.5f); val l = r * 0.32f
                drawRect(n.luz, Offset(e.x - l, e.y - l), Size(2 * l, 2 * l))
                rotate(45f, e) { drawRect(n.luz, Offset(e.x - l, e.y - l), Size(2 * l, 2 * l)) }
            }
        }
        // La luna y su conejo, el que lleva en brazos la diosa lunar en las vasijas pintadas.
        TemaId.MESO -> {
            mediaLuna(ce, r, luna)
            if (!sola) {
                val e = ce + Offset(-r * 1.9f, r * 0.55f); val l = r * 0.3f
                drawOval(n.luz, Offset(e.x - l, e.y - l * 0.6f), Size(2 * l, l * 1.2f)); drawCircle(n.luz, l * 0.45f, e + Offset(l * 0.95f, -l * 0.5f))
                drawOval(n.luz, Offset(e.x + l * 0.8f, e.y - l * 1.8f), Size(l * 0.28f, l * 1.1f)); drawOval(n.luz, Offset(e.x + l * 1.15f, e.y - l * 1.7f), Size(l * 0.28f, l * 1f))
            }
        }
        // El sol y la luna del soyombo: la media luna boca arriba con el disco encima.
        TemaId.MONGOL -> {
            rotate(-90f, ce + Offset(0f, r * 0.3f)) { mediaLuna(ce + Offset(0f, r * 0.3f), r * 0.8f, luna) }
            drawCircle(luna, r * 0.38f, ce + Offset(0f, -r * 0.8f))
            if (!sola) listOf(-0.3f, 0f, 0.3f).forEach { dx -> drawCircle(n.luz, r * 0.1f, ce + Offset(dx * r, -r * (1.45f + if (dx == 0f) 0.15f else 0f))) }
        }
        // La luz cenicienta que dibujó Leonardo: el creciente iluminado y el resto rayado a pluma.
        TemaId.RENACIMIENTO -> {
            drawCircle(luna.copy(alpha = 0.5f), r, ce, style = Stroke(0.4f * u))
            mediaLuna(ce, r, luna)
            val paso = maxOf(r / 5f, 1f); var x = r * 0.05f
            while (x < r) { val m = sqrt(r * r - x * x) * 0.92f; drawLine(luna.copy(alpha = 0.35f), Offset(ce.x + x, ce.y - m), Offset(ce.x + x - r * 0.15f, ce.y + m), 0.32f * u); x += paso }
        }
        // La luna sobre el mar, con su reflejo roto en las olas.
        TemaId.PIRATA -> {
            mediaLuna(ce, r, luna)
            for (k in 1..6) {
                val y = ce.y + r * (1.5f + k * 0.32f); val a = r * (0.7f - k * 0.08f)
                drawLine(luna.copy(alpha = 0.35f * (1f - k / 7f)), Offset(ce.x - a, y), Offset(ce.x + a * 0.8f, y), 0.48f * u)
            }
        }
        // El Sputnik cruza junto a la luna.
        TemaId.URSS -> {
            mediaLuna(ce + Offset(r * 0.4f, 0f), r * 0.8f, luna)
            if (!sola) {
                val o = ce + Offset(-r * 1.8f, r * 0.6f); val s = r * 0.28f
                drawCircle(n.luz, s, o)
                listOf(20.0, 34.0, -20.0, -34.0).forEach { a -> drawLine(n.luz, o, o + polarLibro(s * 4f, Math.toRadians(a)), 0.36f * u) }
            }
        }
        // Media luna y la escarapela.
        TemaId.REVOLUCION -> {
            mediaLuna(ce, r, luna)
            if (!sola) { val e = ce + Offset(-r * 1.8f, r * 0.5f); drawCircle(Color(0xFFB22234), r * 0.42f, e); drawCircle(Color(0xFFF4F1E8), r * 0.28f, e); drawCircle(Color(0xFF1F3A6E), r * 0.14f, e) }
        }
        // La luna con su anillo de runas inventadas.
        TemaId.ANTIGUAS -> {
            drawCircle(luna, r * 0.8f, ce)
            if (!sola) for (i in 0 until 16) { val a = 2 * PI * i / 16; val p0 = ce + polarLibro(r * 1.1f, a); drawLine(luna.copy(alpha = 0.7f), p0, p0 + polarLibro(r * 0.25f, a + if (i % 3 == 0) 0.6 else -0.4), 0.44f * u) }
        }
        // La luna llena y, alrededor, una hilera de muescas en zigzag: las noches de una luna contadas en un hueso.
        TemaId.CUEVA -> {
            drawCircle(luna.copy(alpha = 0.16f), r * 1.3f, ce); drawCircle(luna, r * 0.8f, ce)
            if (!sola) for (i in 0 until 15) { val a = -PI / 2 + PI * 1.6 * i / 14 - PI * 0.3; val p0 = ce + polarLibro(r * (if (i % 2 == 0) 1.2f else 1.38f), a); drawCircle(luna.copy(alpha = 0.75f), 0.48f * u, p0) }
        }
        TemaId.BASICO -> drawCircle(luna, r * 0.85f, ce)
    }
}

/** Un cielo de noche propio de cada tema (su color, su luna y sus estrellas), para los estantes de los sueños. */
@Composable
fun CieloNoche(modifier: Modifier = Modifier, tema: TemaId = Estilo.tema, relleno: androidx.compose.ui.unit.Dp = 10.dp, content: @Composable () -> Unit) {
    val m = materiaNoche(tema); val n = nocheDe(tema)
    val alto = lerp(n.cielo, n.luz, 0.16f)
    // Las mismas esquinas que las demás escenas, y sin línea de contorno: el cielo es el fondo (9 nov 2026).
    val forma = MaterialTheme.shapes.medium
    val e = MaterialTheme.colorScheme.copy(onSurfaceVariant = Color(0xFFB8BEDA), onSurface = Color(0xFFE8E6F2), onBackground = Color(0xFFE8E6F2), primary = m.acento)
    Box(modifier.fillMaxWidth().clip(forma).background(Brush.verticalGradient(listOf(n.cielo, alto)))) {
        Canvas(Modifier.matchParentSize()) {
            // Básico, sin partículas: ni estrellas ni luna, solo el cielo liso.
            if (!tema.sinDiseno) {
                estrellasDelTema(tema, tema.ordinal * 31 + 5, (size.width * size.height / 9000f).toInt().coerceIn(20, 140), n.luna)
                lunaDelTema(tema, Offset(size.width - 24.dp.toPx(), 22.dp.toPx()), 10.dp.toPx(), n)
            }
        }
        MaterialTheme(colorScheme = e, typography = MaterialTheme.typography, shapes = MaterialTheme.shapes) {
            // [relleno] en 0 cuando lo de dentro trae su propia pared de noche: si no, el cielo queda como un marco alrededor.
            Box(Modifier.padding(relleno)) { content() }
        }
    }
}

/** Lo que dice el botón de guardar en cada tema. */
fun textoGuardar(t: TemaId): String = when (t) {
    TemaId.ROMANO -> "SIGNARE"
    TemaId.URBE -> "SEGNA"
    TemaId.CIBER -> "git commit"
    TemaId.NEON -> "cerrar el ticket"
    TemaId.HELENO -> "γράφε · anotar"
    TemaId.EGIPTO -> "sellar el papiro"
    TemaId.MEDIEVAL -> "rubricar"
    TemaId.TEMPLARIO -> "inscribir en el rol"
    TemaId.DISTOPIA -> "ARCHIVAR"
    TemaId.PSICODELIA -> "Prensar el disco"
    TemaId.NOUVEAU -> "Pasar por la prensa"
    TemaId.GALIA -> "Rayar en la cera"
    TemaId.ARCONTES -> "Copiar al códice"
    TemaId.FRENTE -> "CIFRAR Y ENVIAR"
    TemaId.REFUGIO -> "GUARDAR"
    TemaId.ORDEN -> "REGISTRAR"
    TemaId.VAPOR -> "Asentar en el registro"
    TemaId.LABORATORIO -> "guardar registro"
    TemaId.COLONOS -> "asentar"
    TemaId.NAPOLEON -> "SELLAR"
    TemaId.DECO -> "guardar en el carnet"
    TemaId.BOTANICO -> "prensar la hoja"
    TemaId.RUINAS -> "apuntarlo en el cuaderno"
    TemaId.NAVIDAD -> "guardar carta"
    TemaId.SEDA -> "sellar el rollo"
    TemaId.EDO -> "poner el sello"
    TemaId.URSS -> "ENTREGAR"
    TemaId.GOTICO -> "sellar el folio"
    TemaId.ARCANO -> "archivar el legajo"
    TemaId.ESPACIO -> "TRANSMITIR"
    TemaId.ABISMO -> "ANOTAR EN LA BITÁCORA"
    TemaId.ANDALUS -> "guardar · حفظ"
    TemaId.MESO -> "PINTAR EN EL CÓDICE"
    TemaId.MONGOL -> "ТАМГА · sellar"
    TemaId.RENACIMIENTO -> "annotare"
    TemaId.PIRATA -> "ASENTAR LA SINGLADURA"
    TemaId.REVOLUCION -> "FIRMAR"
    TemaId.ANTIGUAS -> "ASENTAR EN LA CRÓNICA"
    TemaId.CUEVA -> "Pintar en la pared"
    TemaId.BASICO -> "Guardar"
}

/** Lo que cierra cada página al leerla. */
fun colofon(t: TemaId): String = when (t) {
    TemaId.ROMANO -> "· FINIS ·"
    TemaId.URBE -> "— FINE —"
    TemaId.CIBER -> "-- EOF --"
    TemaId.NEON -> "— se apaga el letrero —"
    TemaId.HELENO -> "ΤΕΛΟΣ"
    TemaId.EGIPTO -> "llegó de principio a fin, como estaba escrito"
    TemaId.MEDIEVAL -> "Aquí se acaba el folio."
    TemaId.TEMPLARIO -> "Non nobis, Domine: aquí acaba la jornada."
    TemaId.DISTOPIA -> "FIN DE LA DECLARACIÓN"
    TemaId.PSICODELIA -> "— fin de la cara: dale la vuelta al disco —"
    TemaId.NOUVEAU -> "— fin de la livraison —"
    TemaId.GALIA -> "Lo que no se escribe, se recuerda."
    // Como el título al final de los tratados de los códices (recurso): «el libro del día».
    TemaId.ARCONTES -> "ⲡϫⲱⲱⲙⲉ ⲙⲡⲉϩⲟⲟⲩ · el libro de este día"
    TemaId.FRENTE -> "TRANSMISIÓN CERRADA · QUEMA ESTA HOJA"
    TemaId.REFUGIO -> "FIN DE LA ENTRADA"
    TemaId.ORDEN -> "FIN DEL PARTE"
    TemaId.VAPOR -> "— fin de la memoria descriptiva —"
    TemaId.LABORATORIO -> "fin del registro"
    TemaId.COLONOS -> "Asentado."
    TemaId.NAPOLEON -> "Dado en el cuartel general."
    TemaId.DECO -> "Fin de la función."
    TemaId.BOTANICO -> "Ex herbario."
    TemaId.RUINAS -> "Escrito tras el silencio."
    TemaId.NAVIDAD -> "Con cariño, junto al fuego."
    TemaId.SEDA -> "Fin del rollo."
    TemaId.EDO -> "Aquí se cose el cuaderno."
    TemaId.URSS -> "INFORME ENTREGADO"
    TemaId.GOTICO -> "Explicit. Deo gratias."
    TemaId.ARCANO -> "Fin del legajo. Que nadie más lo lea."
    TemaId.ESPACIO -> "FIN DE TRANSMISIÓN"
    TemaId.ABISMO -> "FIN DE LA INMERSIÓN"
    TemaId.ANDALUS -> "تمّ · Se acabó."
    TemaId.MESO -> "Así quedó pintado."
    TemaId.MONGOL -> "Ингэж бичив · Así quedó escrito."
    TemaId.RENACIMIENTO -> "Finito."
    TemaId.PIRATA -> "Fin de la singladura."
    TemaId.REVOLUCION -> "Lu et approuvé."
    TemaId.ANTIGUAS -> "Así quedó escrito en la crónica."
    TemaId.CUEVA -> "Aquí termina la pintura; sigue la roca."
    TemaId.BASICO -> "Fin"
}

/** Lo que invita a abrir el objeto cerrado cuando aún no tiene nada escrito. */
private fun pistaDia(t: TemaId): String = when (t) {
    TemaId.ROMANO -> "toca para desenrollar el volumen"
    TemaId.URBE -> "toca para abrir el cuaderno (quita el elástico)"
    TemaId.CIBER -> "> toca para abrir el editor_"
    TemaId.NEON -> "toca y cuenta cómo estuvo la calle"
    TemaId.HELENO -> "toca para desplegar el rollo"
    TemaId.EGIPTO -> "toca para desenrollar el papiro"
    TemaId.MEDIEVAL -> "toca para abrir el códice"
    TemaId.TEMPLARIO -> "toca para abrir la regla"
    TemaId.DISTOPIA -> "TOCA PARA ABRIR EL EXPEDIENTE"
    TemaId.PSICODELIA -> "toca para sacar el disco de su funda"
    TemaId.NOUVEAU -> "toca para abrir el tomo del día"
    TemaId.GALIA -> "toca para soltar la fíbula y abrir la tablilla"
    TemaId.ARCONTES -> "toca para soltar el lazo y abrir el códice"
    TemaId.FRENTE -> "TOCA PARA QUITAR LA GRAPA Y ABRIR EL DOSIER"
    TemaId.REFUGIO -> "> TOCA PARA ABRIR LA BITÁCORA_"
    TemaId.ORDEN -> "toca para abrir el libro de partes"
    TemaId.VAPOR -> "toca para abrir el registro de patentes"
    TemaId.LABORATORIO -> "toca para abrir el cuaderno de laboratorio"
    TemaId.COLONOS -> "toca para abrir el libro de registro"
    TemaId.NAPOLEON -> "toca para desplegar el boletín"
    TemaId.DECO -> "toca para abrir el pasaje del día"
    TemaId.BOTANICO -> "toca para abrir la libreta de campo"
    TemaId.RUINAS -> "toca para abrir el cuaderno del superviviente"
    TemaId.NAVIDAD -> "toca para abrir la carta"
    TemaId.SEDA -> "toca para desenrollar la seda"
    TemaId.EDO -> "toca para abrir el cuaderno cosido"
    TemaId.GOTICO -> "toca para abrir el libro de horas"
    TemaId.ARCANO -> "toca para soltar el cordel y abrir el diario"
    TemaId.ESPACIO -> "toca para abrir la bitácora de vuelo"
    TemaId.ABISMO -> "toca para abrir la bitácora de inmersiones"
    TemaId.ANDALUS -> "toca para soltar la solapa y abrir el cuaderno"
    TemaId.MESO -> "toca para desatar el cordel y desplegar el códice"
    TemaId.MONGOL -> "toca para abrir el libro de la estepa"
    TemaId.RENACIMIENTO -> "toca para desatar el cuaderno de notas"
    TemaId.PIRATA -> "toca para desatar el cabo de la bitácora"
    TemaId.URSS -> "toca para abrir la libreta de informes"
    TemaId.REVOLUCION -> "toca para abrir el cuaderno de quejas"
    TemaId.ANTIGUAS -> "toca para abrir la crónica"
    TemaId.CUEVA -> "toca para dar vuelta la laja"
    TemaId.BASICO -> "toca para abrir"
}

/** Lo mismo, de noche: invita a contar el sueño. */
private fun pistaNoche(t: TemaId): String = when (t) {
    TemaId.ROMANO -> "toca para contar el somnium"
    TemaId.URBE -> "toca para contar lo que soñaste"
    TemaId.CIBER -> "> toca para registrar el sueño_"
    TemaId.NEON -> "toca y cuenta lo que soñaste entre el ruido"
    TemaId.HELENO -> "toca para contar lo que trajo Hipnos"
    TemaId.EGIPTO -> "toca para contar lo que trajo la noche"
    TemaId.MEDIEVAL -> "toca para asentar la visión de la noche"
    TemaId.TEMPLARIO -> "toca para inscribir lo soñado en la vigilia"
    TemaId.DISTOPIA -> "TOCA PARA DECLARAR LO SOÑADO"
    TemaId.PSICODELIA -> "toca para escribir lo que soñaste con la radio de noche"
    TemaId.NOUVEAU -> "toca para escribir lo que soñaste a la luz de la vela"
    TemaId.GALIA -> "toca para rayar en la cera lo que trajo la noche"
    TemaId.ARCONTES -> "toca para escribir lo que viste de noche"
    TemaId.FRENTE -> "TOCA PARA PASAR LO SOÑADO AL CANAL"
    TemaId.REFUGIO -> "> TOCA PARA REGISTRAR EL SUEÑO_"
    TemaId.ORDEN -> "toca para dar el parte nocturno"
    TemaId.VAPOR -> "toca para anotar los sueños del turno de noche"
    TemaId.LABORATORIO -> "toca para registrar la observación nocturna"
    TemaId.COLONOS -> "toca para anotar lo soñado"
    TemaId.NAPOLEON -> "toca para dictar el sueño"
    TemaId.DECO -> "toca para contar lo que soñaste en el camarote"
    TemaId.BOTANICO -> "toca para anotar la flora de la noche"
    TemaId.RUINAS -> "toca para apuntar lo que soñaste en la azotea"
    TemaId.NAVIDAD -> "toca para contar lo que soñaste junto al fuego"
    TemaId.SEDA -> "toca para escribir el sueño de la caravana"
    TemaId.EDO -> "toca para escribir lo que soñaste en la posada"
    TemaId.GOTICO -> "toca para escribir la visión nocturna"
    TemaId.ARCANO -> "toca para anotar lo que soñaste antes de que se borre"
    TemaId.ESPACIO -> "toca para transmitir el sueño"
    TemaId.ABISMO -> "toca para anotar el sueño de la litera"
    TemaId.ANDALUS -> "toca para escribir el sueño del patio"
    TemaId.MESO -> "toca para pintar el sueño del petate"
    TemaId.MONGOL -> "toca para contar el sueño de la yurta"
    TemaId.RENACIMIENTO -> "toca para dibujar el sogno con palabras"
    TemaId.PIRATA -> "toca para contar lo que soñaste en el coy"
    TemaId.URSS -> "toca para entregar el informe del sueño"
    TemaId.REVOLUCION -> "toca para levantar acta del sueño"
    TemaId.ANTIGUAS -> "toca para contar las visiones de la noche"
    TemaId.CUEVA -> "toca para contar lo que viste con los ojos cerrados"
    TemaId.BASICO -> "toca para anotar lo que soñaste"
}

/**
 * La ayuda bajo la libreta de momentos cerrada (`BibliotecaMomentosLibreta`), con el objeto que de verdad dibuja el tema
 * ([objetoLibreta]): «Toca el rollo para abrirlo en la última hoja; …».
 */
internal fun pistaLibreta(t: TemaId): String {
    val o = objetoLibreta(t)
    val lo = when (o.substringBefore(' ')) { "la" -> "la"; "los" -> "los"; "las" -> "las"; else -> "lo" }
    return "Toca $o para abrir$lo en la última hoja; adentro se pasa de día deslizando."
}

/**
 * El objeto de la libreta de momentos de cada tema, con su artículo, como lo dibuja su contenedor ([contenedorDe]).
 * Donde el contenedor es un cuaderno, una libreta o un carnet, se queda «la libreta».
 */
private fun objetoLibreta(t: TemaId): String = when (t) {
    TemaId.ROMANO -> "el rollo"
    TemaId.URBE -> "la libreta"
    TemaId.CIBER -> "la consola"
    TemaId.NEON -> "el pincho de tickets"
    TemaId.HELENO -> "las tablillas"
    TemaId.EGIPTO -> "el papiro"
    TemaId.MEDIEVAL -> "el códice"
    TemaId.TEMPLARIO -> "la regla"
    TemaId.DISTOPIA -> "el expediente"
    TemaId.PSICODELIA -> "el periódico"
    TemaId.NOUVEAU -> "la libreta"
    TemaId.GALIA -> "el haz de tablillas"
    TemaId.ARCONTES -> "la jarra"
    TemaId.FRENTE -> "el cartucho"
    TemaId.REFUGIO -> "la carpeta"
    TemaId.ORDEN -> "el códice"
    TemaId.VAPOR -> "la libreta"
    TemaId.LABORATORIO -> "la libreta"
    TemaId.COLONOS -> "la libreta"
    TemaId.NAPOLEON -> "el legajo"
    TemaId.DECO -> "la libreta"
    TemaId.BOTANICO -> "el herbario"
    TemaId.RUINAS -> "la libreta"
    TemaId.NAVIDAD -> "el calendario de adviento"
    TemaId.SEDA -> "el libro plegado"
    TemaId.EDO -> "la libreta"
    TemaId.GOTICO -> "el libro de horas"
    TemaId.ARCANO -> "el diario de recortes"
    TemaId.ESPACIO -> "la bitácora"
    TemaId.ABISMO -> "la bitácora"
    TemaId.ANDALUS -> "el manuscrito"
    TemaId.MESO -> "el códice"
    TemaId.MONGOL -> "el rollo"
    TemaId.RENACIMIENTO -> "la libreta"
    TemaId.PIRATA -> "la bitácora"
    TemaId.URSS -> "la libreta"
    TemaId.REVOLUCION -> "el registro"
    TemaId.ANTIGUAS -> "el libro de mapas"
    TemaId.CUEVA -> "la bolsa"
    TemaId.BASICO -> "la libreta"
}

/** Lo que dice la página de un día sin nada escrito. */
private fun textoVacio(t: TemaId): String = when (t) {
    TemaId.ROMANO -> "Nihil scriptum: este día quedó en blanco."
    TemaId.URBE -> "Niente: la página de ese día quedó en blanco."
    TemaId.CIBER -> "// archivo vacío: nada escrito este día"
    TemaId.NEON -> "Letrero apagado: este día no se escribió nada."
    TemaId.HELENO -> "Ἄγραφος: nada escrito este día."
    TemaId.EGIPTO -> "Papiro en blanco: nada escrito este día."
    TemaId.MEDIEVAL -> "Folio en blanco: nada se asentó este día."
    TemaId.TEMPLARIO -> "Guardia sin parte: nada se inscribió esta jornada."
    TemaId.DISTOPIA -> "SIN DECLARACIÓN REGISTRADA PARA ESTA JORNADA."
    TemaId.PSICODELIA -> "Funda vacía: ese día no se grabó nada."
    TemaId.NOUVEAU -> "Página en blanco: ese día no pasó nada por la prensa."
    TemaId.GALIA -> "Cera lisa: ese día no se rayó nada en la tablilla."
    TemaId.ARCONTES -> "Hoja en blanco: ese día no se copió nada en el códice."
    TemaId.FRENTE -> "SIN NOVEDAD EN LA RED: ESE DÍA NO SALIÓ NINGÚN DESPACHO."
    TemaId.REFUGIO -> "SIN ENTRADAS EN LA BITÁCORA PARA ESTE DÍA."
    TemaId.ORDEN -> "Sin parte para esta jornada."
    TemaId.VAPOR -> "Ninguna patente registrada en esta jornada."
    TemaId.LABORATORIO -> "Sin datos registrados en esta fecha."
    TemaId.COLONOS -> "Nada asentado en el registro este día."
    TemaId.NAPOLEON -> "Aucun bulletin: no hubo despacho este día."
    TemaId.DECO -> "Butaca vacía: no hubo función este día."
    TemaId.BOTANICO -> "Lámina vacía: no se anotó nada este día."
    TemaId.RUINAS -> "Hoja en blanco: nadie apuntó nada este día."
    TemaId.NAVIDAD -> "Nadie escribió junto al fuego este día."
    TemaId.SEDA -> "El rollo de este día quedó sin tinta."
    TemaId.EDO -> "La hoja de washi de este día quedó en blanco."
    TemaId.GOTICO -> "Folium vacuum: nada escrito este día."
    TemaId.ARCANO -> "Folio en blanco: ese día no quedó nada anotado."
    TemaId.ESPACIO -> "SIN TRANSMISIONES EN ESTA FECHA."
    TemaId.ABISMO -> "SIN INMERSIÓN ESTE DÍA: EL SONAR NO DEVUELVE ECO."
    TemaId.ANDALUS -> "Página en blanco: nada escrito este día."
    TemaId.MESO -> "Página sin pintar: nada en este día de la cuenta."
    TemaId.MONGOL -> "Хоосон · nada escrito este día."
    TemaId.RENACIMIENTO -> "Carta bianca: nada escrito este día."
    TemaId.PIRATA -> "Mar en calma: nada asentado en esta singladura."
    TemaId.URSS -> "ЗАПИСЕЙ НЕТ · sin informe este día."
    TemaId.REVOLUCION -> "Rien à signaler: nada escrito este día."
    TemaId.ANTIGUAS -> "Las crónicas callan sobre este día."
    TemaId.CUEVA -> "Pared lisa: este sol no dejó pintura."
    TemaId.BASICO -> "Sin entrada este día."
}

/** Lo que dice la página de una noche sin sueño anotado. */
private fun textoSinSueno(t: TemaId): String = when (t) {
    TemaId.ROMANO -> "Nullum somnium: no anotaste ningún sueño esa noche."
    TemaId.URBE -> "Nessun sogno: esa noche no anotaste nada."
    TemaId.CIBER -> "// sin sueños registrados esa noche"
    TemaId.NEON -> "Esa noche no quedó ningún sueño en el ticket."
    TemaId.HELENO -> "Hipnos no dejó nada escrito esa noche."
    TemaId.EGIPTO -> "La noche no dejó ningún signo en el papiro."
    TemaId.MEDIEVAL -> "Ninguna visión se asentó esa noche."
    TemaId.TEMPLARIO -> "Ningún sueño se inscribió en esa vigilia."
    TemaId.DISTOPIA -> "SIN ACTIVIDAD ONÍRICA DECLARADA."
    TemaId.PSICODELIA -> "Esa noche no quedó ningún sueño en la funda; solo sonó la radio."
    TemaId.NOUVEAU -> "Esa noche no quedó ningún sueño en el papel; solo la lámpara encendida."
    TemaId.GALIA -> "Esa noche no dejó nada en la cera; solo ardió la hoguera."
    TemaId.ARCONTES -> "Esa noche no quedó ningún sueño escrito; la lámpara ardió sola."
    TemaId.FRENTE -> "CANAL MUDO: ESA NOCHE NO ENTRÓ NINGÚN SUEÑO."
    TemaId.REFUGIO -> "SIN REGISTRO ONÍRICO ESA NOCHE."
    TemaId.ORDEN -> "Sin parte nocturno."
    TemaId.VAPOR -> "Esa noche la caldera durmió sin sueños."
    TemaId.LABORATORIO -> "Sin registro de sueño esa noche."
    TemaId.COLONOS -> "No quedó nada soñado esa noche."
    TemaId.NAPOLEON -> "Pas de songe: no anotaste ningún sueño."
    TemaId.DECO -> "Esa noche el camarote no guardó ningún sueño."
    TemaId.BOTANICO -> "La flora de esa noche quedó sin describir."
    TemaId.RUINAS -> "Esa noche no quedó ningún sueño apuntado."
    TemaId.NAVIDAD -> "No anotaste ningún sueño junto al fuego."
    TemaId.SEDA -> "La caravana durmió sin sueños anotados."
    TemaId.EDO -> "En la posada no se anotó ningún sueño."
    TemaId.GOTICO -> "Nulla visio esa noche."
    TemaId.ARCANO -> "Esa noche no se anotó ningún sueño. Quizá fue mejor así."
    TemaId.ESPACIO -> "SIN TRANSMISIÓN NOCTURNA."
    TemaId.ABISMO -> "NINGÚN SUEÑO SUBIÓ A LA SUPERFICIE ESA NOCHE."
    TemaId.ANDALUS -> "Ningún sueño quedó escrito esa noche."
    TemaId.MESO -> "Ningún sueño quedó pintado esa noche."
    TemaId.MONGOL -> "Зүүдгүй · no anotaste ningún sueño esa noche."
    TemaId.RENACIMIENTO -> "Nessun sogno: no anotaste nada esa noche."
    TemaId.PIRATA -> "Noche sin sueños en el coy: no anotaste nada."
    TemaId.URSS -> "СНОВ НЕТ · sin informe de sueño."
    TemaId.REVOLUCION -> "Nuit sans rêve: no anotaste ningún sueño."
    TemaId.ANTIGUAS -> "La compañía no recordó visiones esa noche."
    TemaId.CUEVA -> "Esa noche el fuego no trajo visiones."
    TemaId.BASICO -> "Esa noche no anotaste sueños."
}

/** Cómo se anuncian «lo mejor» y «lo peor» del día al pie de la página. */
private fun mejorPeor(t: TemaId): Pair<String, String> = when (t) {
    TemaId.ROMANO -> "Optimum — " to "Pessimum — "
    TemaId.URBE -> "Il bello — " to "Il brutto — "
    TemaId.CIBER -> "// mejor: " to "// peor: "
    TemaId.NEON -> "▲ lo mejor: " to "▼ lo peor: "
    TemaId.HELENO -> "Τὸ ἄριστον — " to "Τὸ χείριστον — "
    TemaId.EGIPTO -> "Lo justo — " to "Lo torcido — "
    TemaId.MEDIEVAL -> "Lo bueno del día — " to "Lo amargo del día — "
    TemaId.TEMPLARIO -> "Lo ganado en la jornada — " to "Lo perdido en la jornada — "
    TemaId.DISTOPIA -> "MÉRITO — " to "FALTA — "
    TemaId.PSICODELIA -> "Lo que sonó bien — " to "Lo que desafinó — "
    TemaId.NOUVEAU -> "Lo que florece — " to "Lo que se marchita — "
    TemaId.GALIA -> "Para el canto del bardo — " to "Para el reproche del bardo — "
    TemaId.ARCONTES -> "Lo que vino de la luz — " to "Lo que vino de abajo — "
    TemaId.FRENTE -> "CANAL LIMPIO — " to "INTERFERENCIA — "
    TemaId.REFUGIO -> "LO MEJOR > " to "LO PEOR > "
    TemaId.ORDEN -> "Acierto — " to "Baja — "
    TemaId.VAPOR -> "A todo vapor — " to "Avería — "
    TemaId.LABORATORIO -> "Resultado positivo — " to "Resultado negativo — "
    TemaId.COLONOS -> "Lo que salió bien — " to "Lo que salió mal — "
    TemaId.NAPOLEON -> "Victoire — " to "Revers — "
    TemaId.DECO -> "Ovación — " to "Abucheo — "
    TemaId.BOTANICO -> "Hallazgo — " to "Plaga — "
    TemaId.RUINAS -> "Lo que encontré — " to "Lo que perdí — "
    TemaId.NAVIDAD -> "Lo más bonito — " to "Lo más frío — "
    TemaId.SEDA -> "Lo más dulce — " to "Lo más amargo — "
    TemaId.EDO -> "El cerezo — " to "El tifón — "
    TemaId.GOTICO -> "Gaudium — " to "Dolor — "
    TemaId.ARCANO -> "Lo claro — " to "Lo turbio — "
    TemaId.ESPACIO -> "ÉXITO — " to "FALLO — "
    TemaId.ABISMO -> "AGUAS CLARAS — " to "MAR DE FONDO — "
    TemaId.ANDALUS -> "Lo mejor · خير — " to "Lo peor · شرّ — "
    TemaId.MESO -> "Día propicio — " to "Día nefasto — "
    TemaId.MONGOL -> "Сайн · lo bueno — " to "Муу · lo malo — "
    TemaId.RENACIMIENTO -> "Il meglio — " to "Il peggio — "
    TemaId.PIRATA -> "Viento a favor — " to "Mar gruesa — "
    TemaId.URSS -> "ДОСТИЖЕНИЕ · logro — " to "НЕДОСТАТОК · falla — "
    TemaId.REVOLUCION -> "Bonheur — " to "Doléance — "
    TemaId.ANTIGUAS -> "La hazaña — " to "El tropiezo — "
    TemaId.CUEVA -> "La mejor presa — " to "La que se escapó — "
    TemaId.BASICO -> "Lo mejor: " to "Lo peor: "
}

/** La invitación a escribir en la página en blanco del día. */
private fun pistaEscribir(t: TemaId): String = when (t) {
    TemaId.ROMANO -> "Quid hodie? ¿Cómo fue el día?"
    TemaId.URBE -> "Com'è andata oggi? ¿Cómo fue el día?"
    TemaId.CIBER -> "// ¿cómo fue el día?"
    TemaId.NEON -> "¿Qué pasó hoy en la calle?"
    TemaId.HELENO -> "Τί ἐγένετο; ¿Qué pasó hoy?"
    TemaId.EGIPTO -> "Moja el cálamo: ¿qué pasó hoy?"
    TemaId.MEDIEVAL -> "Asiéntese aquí lo acontecido en este día…"
    TemaId.TEMPLARIO -> "Inscribe, hermano, lo que pasó en esta guardia…"
    TemaId.DISTOPIA -> "DECLARE LAS ACTIVIDADES DE LA JORNADA."
    TemaId.PSICODELIA -> "¿Qué pasó hoy en la calle y en el departamento? Escríbelo…"
    TemaId.NOUVEAU -> "¿Qué pasó hoy en el taller y en la calle? Escríbelo…"
    TemaId.GALIA -> "¿Qué pasó hoy en el oppidum? Ráyalo en la cera…"
    TemaId.ARCONTES -> "Escribe lo que viste hoy, y lo que hubo detrás…"
    TemaId.FRENTE -> "DESPACHO DEL DÍA: QUÉ VISTE, CON QUIÉN, DÓNDE. SÉ BREVE."
    TemaId.REFUGIO -> "> REGISTRE LA ENTRADA DEL DÍA_"
    TemaId.ORDEN -> "Redacte el parte de la jornada."
    TemaId.VAPOR -> "Memoria descriptiva de la jornada:"
    TemaId.LABORATORIO -> "Observaciones del día:"
    TemaId.COLONOS -> "¿Qué pasó hoy en el pueblo?"
    TemaId.NAPOLEON -> "Dictez: ¿qué noticias trae el día?"
    TemaId.DECO -> "¿Qué pasó hoy a bordo?"
    TemaId.BOTANICO -> "Observaciones de campo: ¿qué viste hoy?"
    TemaId.RUINAS -> "¿Qué encontraste hoy entre las ruinas?"
    TemaId.NAVIDAD -> "Querido diario: hoy junto al fuego…"
    TemaId.SEDA -> "¿Por dónde pasó hoy la caravana?"
    TemaId.EDO -> "¿Por qué posta pasaste hoy?"
    TemaId.GOTICO -> "Scribe: ¿qué trajeron las horas de hoy?"
    TemaId.ARCANO -> "Anota lo que viste hoy, aunque no tenga explicación…"
    TemaId.ESPACIO -> "BITÁCORA: ¿cómo fue la jornada a bordo?"
    TemaId.ABISMO -> "BITÁCORA: ¿qué pasó hoy por el ojo de buey?"
    TemaId.ANDALUS -> "Escribe lo que trajo el día…"
    TemaId.MESO -> "Pinta lo que trajo este k'in…"
    TemaId.MONGOL -> "Өнөөдөр юу болсон бэ? ¿Qué pasó hoy en la estepa?"
    TemaId.RENACIMIENTO -> "Annota: ¿qué viste y pensaste hoy?"
    TemaId.PIRATA -> "Asienta la singladura: rumbo, viento y lo que pasó a bordo."
    TemaId.URSS -> "ОТЧЁТ: ¿qué se cumplió hoy?"
    TemaId.REVOLUCION -> "Escribe tus quejas y tus esperanzas del día."
    TemaId.ANTIGUAS -> "¿Qué caminos recorrió hoy la compañía?"
    TemaId.CUEVA -> "¿Qué pasó este sol? Píntalo con palabras."
    TemaId.BASICO -> "¿Qué pasó hoy?"
}

/** La invitación a escribir el sueño. */
private fun pistaSonar(t: TemaId): String = when (t) {
    TemaId.ROMANO -> "Quid somniavisti? ¿Qué soñaste?"
    TemaId.URBE -> "Cos'hai sognato? ¿Qué soñaste?"
    TemaId.CIBER -> "// ¿qué soñaste?"
    TemaId.NEON -> "¿Qué soñaste con la ciudad zumbando afuera?"
    TemaId.HELENO -> "¿Qué te mostró Hipnos esta noche?"
    TemaId.EGIPTO -> "¿Qué te mostró la noche? Anótalo como en un libro de sueños."
    TemaId.MEDIEVAL -> "Asiéntese la visión de la noche…"
    TemaId.TEMPLARIO -> "Inscribe lo que soñaste entre vigilia y vigilia…"
    TemaId.DISTOPIA -> "DECLARE LA ACTIVIDAD ONÍRICA."
    TemaId.PSICODELIA -> "¿Qué soñaste? Escríbelo antes de que se apague la radio."
    TemaId.NOUVEAU -> "¿Qué soñaste? Escríbelo antes de que se apague la lámpara."
    TemaId.GALIA -> "¿Qué trajo la noche? Ráyalo antes de que se apague la hoguera."
    TemaId.ARCONTES -> "¿Qué viste de noche? Escríbelo a la luz de la lámpara."
    TemaId.FRENTE -> "ESCUCHA NOCTURNA: ¿QUÉ SOÑASTE? ANÓTALO ANTES DEL ALBA."
    TemaId.REFUGIO -> "> REGISTRE EL SUEÑO_"
    TemaId.ORDEN -> "Parte nocturno: ¿qué soñó?"
    TemaId.VAPOR -> "Lo que soñaste junto a la caldera…"
    TemaId.LABORATORIO -> "Registro onírico: fragmentos, imágenes, emociones."
    TemaId.COLONOS -> "¿Qué soñaste anoche?"
    TemaId.NAPOLEON -> "Racontez le songe: ¿qué soñaste?"
    TemaId.DECO -> "¿Qué soñaste en el camarote?"
    TemaId.BOTANICO -> "¿Qué flora creció en el sueño?"
    TemaId.RUINAS -> "¿Qué soñaste mientras crecía la hiedra?"
    TemaId.NAVIDAD -> "¿Qué soñaste junto al fuego?"
    TemaId.SEDA -> "¿Qué soñaste bajo la luna de la caravana?"
    TemaId.EDO -> "¿Qué soñaste bajo el farolillo de la posada?"
    TemaId.GOTICO -> "Visio nocturna: ¿qué viste en sueños?"
    TemaId.ARCANO -> "¿Qué viste en el sueño? Anótalo antes de que se borre."
    TemaId.ESPACIO -> "TRANSMISIÓN NOCTURNA: ¿qué soñaste?"
    TemaId.ABISMO -> "LITERA: ¿qué soñaste allá abajo?"
    TemaId.ANDALUS -> "¿Qué soñaste? Aunque sean fragmentos."
    TemaId.MESO -> "¿Qué te mostró la noche? Aunque sean pedazos."
    TemaId.MONGOL -> "Ямар зүүд зүүдлэв? ¿Qué soñaste?"
    TemaId.RENACIMIENTO -> "Il sogno: ¿qué viste dormido?"
    TemaId.PIRATA -> "¿Qué soñaste mecido en el coy?"
    TemaId.URSS -> "СОН: ¿qué soñaste? Informe breve."
    TemaId.REVOLUCION -> "Le rêve: ¿qué soñaste?"
    TemaId.ANTIGUAS -> "¿Qué visiones tuvo la compañía esta noche?"
    TemaId.CUEVA -> "¿Qué viste con los ojos cerrados, junto al fuego?"
    TemaId.BASICO -> "¿Qué soñaste?"
}

/** Un esquema de color con los colores del objeto, para que bandas, botones y fichas combinen con la página. */
/**
 * Si la app está en modo oscuro, visto desde adentro de una página: allí el esquema de colores es el del papel y
 * [esOscuro] miraría el papel. Lo proveen la lectura y el escritor; fuera de ellos vale [esOscuro].
 */
internal val LocalOscuroApp = androidx.compose.runtime.compositionLocalOf<Boolean?> { null }

/** El modo oscuro de la app, también adentro de una página (ver [LocalOscuroApp]). */
@Composable
internal fun oscuroApp(): Boolean = LocalOscuroApp.current ?: esOscuro()

@Composable
internal fun esquemaPagina(p: Pagina): ColorScheme {
    val b = MaterialTheme.colorScheme
    return b.copy(
        primary = p.acento, onPrimary = if (p.oscura) Color(0xFF05080E) else Color.White, secondary = p.detalle, tertiary = p.detalle,
        background = p.color, onBackground = p.tinta, surface = p.color, onSurface = p.tinta, surfaceVariant = p.color.copy(alpha = 0.6f),
        onSurfaceVariant = p.tenue, outline = p.tenue.copy(alpha = 0.6f), outlineVariant = p.tenue.copy(alpha = 0.4f),
        primaryContainer = p.acento.copy(alpha = 0.18f), onPrimaryContainer = p.tinta, secondaryContainer = p.detalle.copy(alpha = 0.18f),
    )
}

// =====================================================================
//  El objeto cerrado: «Hoy» en el Diario y en la hoja de la noche
// =====================================================================

/**
 * El diario de un día como objeto del tema, cerrado: la tapa de su biblioteca ([io.github.ruddy2003.vestigium.ui.biblioteca.DisenoBiblioteca.tapa]),
 * con la fecha y la cuenta de palabras dibujadas dentro y el extracto de lo escrito en su caja. Al tocarlo se abre (la
 * tapa gira, el rollo se desenrolla…) y después pasa a pantalla completa.
 */
@Composable
fun ObjetoDiario(fecha: String, texto: String, modifier: Modifier = Modifier, tema: TemaId = Estilo.tema, noche: Boolean = false, onClick: () -> Unit) {
    val sentir = rememberSentir()
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val abre = remember { androidx.compose.animation.core.Animatable(0f) }
    val animar = Repo.config.animaciones
    TapaDiario(fecha, texto, modifier.halo(realce = true).clickable {
        sentir(Sentidos.Evento.ABRIR)
        if (animar) scope.launch { abre.animateTo(1f, androidx.compose.animation.core.tween(300)); onClick(); abre.snapTo(0f) } else onClick()
    }, tema, noche) { abre.value }
}

/** La tapa sola, sin el toque: [abierto] se lee al dibujar (de 0, cerrada, a 1, abierta). Las capturas la usan a medio abrir. */
@Composable
internal fun TapaDiario(fecha: String, texto: String, modifier: Modifier = Modifier, tema: TemaId = Estilo.tema, noche: Boolean = false, abierto: () -> Float = { 0f }) {
    val d = io.github.ruddy2003.vestigium.ui.biblioteca.disenoBiblioteca(tema)
    val oscuro = esOscuro()
    val medidor = androidx.compose.ui.text.rememberTextMeasurer()
    val palabras = Texto.palabras(texto)
    val vista = texto.trim().replace(Regex("\\s+"), " ").take(160)
    val fechaTema = Estilo.fecha(fecha)
    val etiqueta = (if (noche) "El sueño de " else "El diario de ") + Fechas.corto(fecha) + if (palabras > 0) ", " + porNumero(palabras, "1 palabra", "$palabras palabras") else ", en blanco"
    BoxWithConstraints(modifier.fillMaxWidth().height(d.altoTapa).semantics { contentDescription = etiqueta }) {
        Canvas(Modifier.fillMaxSize().graphicsLayer()) {
            // El brillo de una lámpara o de la luna no se sale del objeto.
            clipRect {
                with(d) { tapa(io.github.ruddy2003.vestigium.ui.biblioteca.EstadoTapa(fechaTema, palabras, vista.isBlank(), noche, abierto(), fecha.hashCode()), medidor, oscuro) }
            }
        }
        val k = d.cajaTapa
        val w = maxWidth; val h = maxHeight
        Text(if (vista.isBlank()) (if (noche) pistaNoche(tema) else pistaDia(tema)) else vista,
            color = d.tintaTapa(oscuro, noche).copy(alpha = if (vista.isBlank()) 0.62f else 0.92f),
            fontFamily = d.letraTapa, fontSize = d.tamTapa.sp, lineHeight = (d.tamTapa * 1.28f).sp, maxLines = d.lineasTapa,
            overflow = TextOverflow.Ellipsis, textAlign = if (d.centradoTapa) TextAlign.Center else TextAlign.Start,
            modifier = Modifier.offset(w * k.left, h * k.top).size(w * (k.right - k.left), h * (k.bottom - k.top))
                .wrapContentHeight(Alignment.CenterVertically).graphicsLayer { alpha = 1f - abierto() })
    }
}


// =====================================================================
//  La biblioteca: lomos en estantes, rollos, boletines, cartas, expedientes, logs
// =====================================================================

/**
 * Las entradas del diario como objetos del tema: el mueble de su biblioteca ([io.github.ruddy2003.vestigium.ui.biblioteca.disenoBiblioteca])
 * con un volumen por entrada. De noche ([noche]) guarda los sueños. [abrir] recibe la fecha.
 */
@Composable
fun EstanteDiario(entradas: List<Dia>, tema: TemaId = Estilo.tema, noche: Boolean = false, abrir: (String) -> Unit) {
    if (entradas.isEmpty()) return
    io.github.ruddy2003.vestigium.ui.biblioteca.EstanteTema(io.github.ruddy2003.vestigium.ui.biblioteca.disenoBiblioteca(tema),
        listOf(io.github.ruddy2003.vestigium.ui.biblioteca.GrupoEstante(null, entradas)), noche, abrir)
}

// =====================================================================
//  La página abierta: para leer y para escribir, a pantalla completa
// =====================================================================

/** La capitular de Galia: la Piazzolla gruesa de los títulos, sola (así la capitular no cae en el corte de leer). */
private val CAPITULAR_GALIA = FontFamily(Font(RBase.font.piazzolla_titulo, FontWeight.Normal))

/**
 * El papel y la letra de cada tema. Cada tema escribe con una letra propia: inscripción romana, Garamond con griego,
 * gótica de copista, textura de vitral, kúfica, Didot, letra de molde soviética, estarcido, máquina de escribir, cursiva de carta…
 */
fun pagina(t: TemaId): Pagina = when (t) {
    TemaId.ROMANO -> Pagina(R.drawable.papel_romano, c(0xFFE8D4A2), c(0xFF2A1E14), c(0xFF6B5536), c(0xFF8E2B1F), c(0xFF6B4423), Letra.inscripcion, 16.5f, 27f, false, capitular = Letra.inscripcion)
    // La página de cuaderno escolar, a renglones, en letra de periódico; la primera letra en Titillium, como un rótulo.
    TemaId.URBE -> Pagina(R.drawable.papel_urbe, c(0xFFF5EEDC), c(0xFF2B2420), c(0xFF6A5D51), c(0xFFA8432A), c(0xFF3D5E45), Letra.cronaca, 17f, 27f, false, Rayas.RENGLONES, Letra.placa)
    // Pergamino de Pérgamo: más claro y liso que el papiro romano.
    TemaId.HELENO -> Pagina(R.drawable.papel_heleno, c(0xFFF3E9D2), c(0xFF1F1712), c(0xFF6B5536), c(0xFFA8471F), c(0xFF1A1410), Letra.garamond, 18.5f, 27f, false)
    // Papiro del Nilo, tinta de carbón, rúbricas en cornalina y signos en lapislázuli; Escriba (Gentium) para leer de corrido.
    TemaId.EGIPTO -> Pagina(R.drawable.papel_egipto, c(0xFFEFE0B2), c(0xFF1E160C), c(0xFF6E5A36), c(0xFFB8471E), c(0xFF1D2F7A), Letra.escriba, 17.5f, 27.5f, false, capitular = Letra.messiri)
    TemaId.SEDA -> Pagina(R.drawable.papel_seda, c(0xFF1F3578), c(0xFFF2EAD3), c(0xFFB9B29F), c(0xFFE0B04F), c(0xFFE26A50), LetraExtra.alegreya, 17.5f, 27f, true, capitular = LetraExtra.almendra)
    // Washi claro con tinta sumi; sin capitular, como en los libros japoneses.
    TemaId.EDO -> Pagina(R.drawable.papel_edo, c(0xFFF3EDDD), c(0xFF1B1A1E), c(0xFF6B655B), c(0xFFC9442E), c(0xFF1E3A5F), LetraExtra.zenMincho, 17f, 29f, false)
    TemaId.MEDIEVAL -> Pagina(R.drawable.papel_medieval, c(0xFFEDDDB8), c(0xFF2B1D12), c(0xFF6E5639), c(0xFFB3261E), c(0xFF1F3A93), LetraExtra.gotica, 19.5f, 28f, false, capitular = LetraExtra.gotica)
    // El pergamino blanqueado de la regla, en la letra de la regla, con capitulares de estandarte.
    TemaId.TEMPLARIO -> Pagina(R.drawable.papel_templario, c(0xFFF1EADA), c(0xFF201E1B), c(0xFF5B574E), c(0xFFB0191F), c(0xFF4A5560), LetraExtra.regla, 17.5f, 27f, false, capitular = LetraExtra.cruzada)
    TemaId.COLONOS -> Pagina(R.drawable.papel_colonos, c(0xFFF3EBD7), c(0xFF1E1A16), c(0xFF6B6255), c(0xFF9E2B25), c(0xFF3E4B60), LetraExtra.gaceta, 17.5f, 28f, false, Rayas.RENGLONES, LetraExtra.fell)
    TemaId.ORDEN -> Pagina(R.drawable.papel_orden, c(0xFF1C2127), c(0xFFDDE2E7), c(0xFF9DA6B0), c(0xFFD6B25A), c(0xFFD0333B), LetraExtra.estarcido, 16f, 25f, true, Rayas.NADA)
    TemaId.VAPOR -> Pagina(R.drawable.papel_vapor, c(0xFFEDE3CB), c(0xFF231B14), c(0xFF6E5E46), c(0xFF8A5A14), c(0xFF9C3D24), LetraExtra.bitter, 16.5f, 25.5f, false, Rayas.CUADRICULA, LetraExtra.caldera)
    TemaId.BOTANICO -> Pagina(R.drawable.papel_botanico, c(0xFFF1E9D2), c(0xFF2A2318), c(0xFF6B5E45), c(0xFF3F5A2C), c(0xFF8C4A22), LetraExtra.fraunces, 17.5f, 27f, false, Rayas.NADA, LetraExtra.fraunces)
    TemaId.RUINAS -> Pagina(R.drawable.papel_ruinas, c(0xFFE6E3D6), c(0xFF1F2420), c(0xFF5A5F55), c(0xFF3E6B2A), c(0xFFA34A1E), LetraExtra.overpass, 16.5f, 26f, false, Rayas.RENGLONES, LetraExtra.letrero)
    TemaId.GOTICO -> Pagina(R.drawable.papel_gotico, c(0xFFF1E8D2), c(0xFF1A1630), c(0xFF5E5870), c(0xFFB3122E), c(0xFF1F3A9E), LetraExtra.textura, 19.5f, 28f, false, capitular = LetraExtra.textura)
    TemaId.ARCANO -> Pagina(R.drawable.papel_arcano, c(0xFFE8DDC0), c(0xFF1E3329), c(0xFF5E665A), c(0xFF7A2C24), c(0xFF2D5446), Letra.castoro, 18f, 27f, false, Rayas.RENGLONES, capitular = Letra.spectralCursiva)
    TemaId.ESPACIO -> Pagina(R.drawable.papel_espacio, c(0xFF050A18), c(0xFFE8ECF8), c(0xFF6E7BA0), c(0xFF8AB4FF), c(0xFFFFB86B), LetraExtra.grotesk, 16f, 25f, true, Rayas.RENGLONES)
    // El papel impermeable de la bitácora, verdoso, con la letra hecha para leerse con poca luz y la capitular estrecha.
    TemaId.ABISMO -> Pagina(R.drawable.papel_abismo, c(0xFFE9F1F0), c(0xFF0C2430), c(0xFF4B6B78), c(0xFF0A5C8C), c(0xFFB8913E), LetraExtra.atkinson, 16.5f, 26f, false, Rayas.RENGLONES, LetraExtra.batiscafo)
    TemaId.ANDALUS -> Pagina(R.drawable.papel_andalus, c(0xFFF2E6C8), c(0xFF2A1A12), c(0xFF6A5640), c(0xFF1E6B5C), c(0xFFB5432A), LetraExtra.amiri, 18.5f, 28f, false, capitular = LetraExtra.kufi)
    // La página de estuco del códice, con renglones rojos; la letra de leer y la capitular en versalitas.
    TemaId.MESO -> Pagina(R.drawable.papel_meso, c(0xFFF2E8D2), c(0xFF2A1810), c(0xFF6B5238), c(0xFFA3301E), c(0xFF2F7D57), LetraExtra.amate, 17.5f, 27f, false, Rayas.RENGLONES, capitular = LetraExtra.codice)
    TemaId.MONGOL -> Pagina(R.drawable.papel_mongol, c(0xFFF1EBDC), c(0xFF18202E), c(0xFF5C6577), c(0xFF1F5FA8), c(0xFFC2412D), LetraExtra.filosofo, 17.5f, 27f, false)
    TemaId.RENACIMIENTO -> Pagina(R.drawable.papel_renacimiento, c(0xFFEEDFBC), c(0xFF3A2614), c(0xFF7A6040), c(0xFF8C3B1E), c(0xFF2F4F6F), LetraExtra.cormorant, 19.5f, 28f, false, capitular = LetraExtra.italianno)
    TemaId.PIRATA -> Pagina(R.drawable.papel_pirata, c(0xFFE6DCBA), c(0xFF2A1C0F), c(0xFF6A5A42), c(0xFF1E5157), c(0xFF9A2A1C), LetraExtra.caslon, 17f, 27f, false, Rayas.RENGLONES, capitular = LetraExtra.corsario)
    TemaId.URSS -> Pagina(R.drawable.papel_urss, c(0xFFEFE6D2), c(0xFF161414), c(0xFF6A625A), c(0xFFC1121F), c(0xFF161414), LetraExtra.russo, 15.5f, 26f, false, Rayas.RENGLONES)
    TemaId.LABORATORIO -> Pagina(R.drawable.papel_laboratorio, c(0xFFF7FBFC), c(0xFF1B2733), c(0xFF5D6F80), c(0xFF0B8FA3), c(0xFFE0557A), LetraExtra.jost, 16.5f, 26f, false, Rayas.CUADRICULA)
    TemaId.NAPOLEON -> Pagina(R.drawable.papel_napoleon, c(0xFFF6F0E0), c(0xFF14213D), c(0xFF5A6278), c(0xFF1E3A8A), c(0xFFA3172E), LetraExtra.bodoni, 18f, 27f, false, Rayas.NADA, LetraExtra.bodoniTitulo)
    // El papel de cartas del salón de escribir del barco: marfil, tinta de laca, oro y jade; capitulares de marquesina.
    TemaId.DECO -> Pagina(R.drawable.papel_deco, c(0xFFF6F0E1), c(0xFF16130E), c(0xFF6A6052), c(0xFF8A6A12), c(0xFF1F6B57), LetraExtra.pasaje, 17f, 27f, false, Rayas.NADA, LetraExtra.poiret)
    // La carta de Navidad va en cursiva de pluma, grande para que se lea bien.
    TemaId.NAVIDAD -> Pagina(R.drawable.papel_navidad, c(0xFFFBF6EC), c(0xFF1E2A22), c(0xFF5E6B62), c(0xFFB71C1C), c(0xFF1B5E20), LetraExtra.italianno, 27f, 32f, false, Rayas.NADA, LetraExtra.cinzelDeco)
    // La declaración, tecleada.
    TemaId.DISTOPIA -> Pagina(R.drawable.papel_distopia, c(0xFFECE8DC), c(0xFF141414), c(0xFF55585C), c(0xFFC8102E), c(0xFF141414), Letra.terminal, 15.5f, 24f, false, Rayas.RENGLONES)
    // La funda interior, según la cara del tema. Se lee en Libre Franklin en las dos (la legibilidad no depende de la hora).
    // La ciudad: el papel de la copia de foto, la tinta café, el naranja quemado y el verde botella; la capitular, el titular
    // de los 70. La tinta (de noche, o con un consumo en curso): el papel crema del cartel con su trama apenas visible, la
    // tinta azul negra, el magenta y el ultramar; la capitular, la letra de bloque.
    TemaId.PSICODELIA -> if (EstadoTema.caraDe(TemaId.PSICODELIA) == Cara.BASE)
        Pagina(R.drawable.papel_psicodelia, c(0xFFF3ECDD), c(0xFF2A2119), c(0xFF5C4F41), c(0xFF9C4219), c(0xFF3D5838), LetraExtra.franklin, 16.5f, 26f, false, Rayas.NADA, LetraExtra.franklinTitular)
        else Pagina(R.drawable.papel_psicodelia_cartel, c(0xFFF9F3E6), c(0xFF1E1A3A), c(0xFF4E4868), c(0xFF974164), c(0xFF404D99), LetraExtra.franklin, 16.5f, 26f, false, Rayas.NADA, LetraExtra.bloque)
    // El papel de cartel crema con su cenefa de tallos, la tinta de la prensa, el verde salvia y el violeta del iris; se lee en
    // Brygada 1918 y la capitular va en la letra del cartel.
    TemaId.NOUVEAU -> Pagina(R.drawable.papel_nouveau, c(0xFFEFE8D6), c(0xFF2A2530), c(0xFF5E5662), c(0xFF4B6A4E), c(0xFF6D4C82), LetraExtra.brygada, 17f, 27f, false, Rayas.NADA, LetraExtra.federant)
    // La cera de la tablilla en su marco de roble, sin renglones, en Piazzolla, con la tinta verde negra del roble, el oro viejo
    // del torques y la capitular en la Piazzolla gruesa de los títulos.
    TemaId.GALIA -> Pagina(R.drawable.papel_galia, c(0xFFEADFC1), c(0xFF20251A), c(0xFF555B44), c(0xFF7E590C), c(0xFF3E5F24), LetraExtra.piazzolla, 17.5f, 27.5f, false, Rayas.NADA, CAPITULAR_GALIA)
    // La hoja de papiro del códice, sin renglones, en Literata de leer y tinta de carbón; la capitular en Caudex, ocre.
    TemaId.ARCONTES -> Pagina(R.drawable.papel_arcontes, c(0xFFECE2C6), c(0xFF1E1A2B), c(0xFF5E5466), c(0xFF87590F), c(0xFF5A3B8F), LetraExtra.literata, 17.5f, 27.5f, false, Rayas.NADA, LetraExtra.caudex)
    // La hoja de despacho en papel continuo de teletipo, mecanografiada en la letra de la consola; la capitular, en la de los rótulos.
    TemaId.FRENTE -> Pagina(R.drawable.papel_frente, c(0xFFE6E1D5), c(0xFF23252A), c(0xFF5A5D63), c(0xFFB85C0F), c(0xFFA8201A), LetraExtra.chivoMono, 15f, 25f, false, Rayas.NADA, LetraExtra.michroma)
    TemaId.CIBER -> Pagina(R.drawable.papel_ciber, c(0xFF030708), c(0xFFBDEFF5), c(0xFF3E7880), c(0xFF00E5FF), c(0xFF5FC4D2), Letra.codigo, 15f, 23f, true, Rayas.NUMEROS)
    // El reverso de un ticket térmico bajo la luz del letrero: oscuro, con la tinta clara y el corte en ámbar.
    TemaId.NEON -> Pagina(R.drawable.papel_neon, c(0xFF120C17), c(0xFFF4E7F0), c(0xFF8E7488), c(0xFFFF3D9A), c(0xFFFFB238), Letra.letrero, 16f, 24f, true, Rayas.RENGLONES)
    TemaId.REFUGIO -> Pagina(R.drawable.papel_refugio, c(0xFF031A0B), c(0xFF7CF098), c(0xFF2F8F4E), c(0xFF3DFF7F), c(0xFFFFB23F), LetraExtra.vt323, 22f, 26f, true, Rayas.NADA)
    TemaId.REVOLUCION -> Pagina(R.drawable.papel_revolucion, c(0xFFF2ECDD), c(0xFF1C1A17), c(0xFF5E584E), c(0xFFB22234), c(0xFF1F3A6E), LetraExtra.ciudadana, 17.5f, 28f, false, Rayas.NADA, LetraExtra.convencion)
    TemaId.ANTIGUAS -> Pagina(R.drawable.papel_antiguas, c(0xFFEDE2C6), c(0xFF1E1D1A), c(0xFF5E5646), c(0xFF8E1B24), c(0xFF2E5A3E), LetraExtra.vollkorn, 18f, 27f, false, Rayas.NADA, LetraExtra.camino)
    TemaId.CUEVA -> Pagina(R.drawable.papel_cueva, c(0xFFEADCC2), c(0xFF2A211B), c(0xFF6A5A48), c(0xFFA2401F), c(0xFFB07418), LetraExtra.abrigo, 17f, 27f, false, Rayas.NADA, LetraExtra.trazo)
    TemaId.BASICO -> Pagina(null, c(0xFFFFFFFF), c(0xFF1B1D21), c(0xFF5D636C), c(0xFF2F5D9A), c(0xFF545E6B), FontFamily.Default, 16f, 24f, false)
}

/**
 * Fondo de la página: papel, papiro, seda, pantalla… y lo que el tema dibuja encima ([io.github.ruddy2003.vestigium.ui.biblioteca.DisenoBiblioteca.pagina]):
 * sus adornos y, en modo oscuro, la luz con que se lee. [oscuro] se pasa desde fuera del esquema del papel.
 */
@Composable
internal fun FondoPagina(t: TemaId, p: Pagina, modifier: Modifier = Modifier, noche: Boolean = false, oscuro: Boolean = esOscuro()) {
    val n = nocheDe(t)
    val d = io.github.ruddy2003.vestigium.ui.biblioteca.disenoBiblioteca(t)
    Box(modifier.fillMaxSize().background(p.color)) {
        p.fondo?.let { Image(painterResource(it), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
        // De noche el papel queda debajo del cielo del tema: se adivina la textura, pero manda su noche.
        if (noche) Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(lerp(p.color, n.cielo, 0.4f).copy(alpha = if (p.fondo != null) 0.9f else 0.7f),
            lerp(lerp(n.cielo, n.luz, 0.1f), p.acento, 0.12f).copy(alpha = if (p.fondo != null) 0.88f else 0.6f)))))
        Canvas(Modifier.fillMaxSize()) {
            // Los adornos del papel y, en modo oscuro, la luz con que se lee: los dibuja el tema.
            with(d) { pagina(p, oscuro, noche) }
            if (noche && !t.sinDiseno) estrellasDelTema(t, t.ordinal * 17 + 3, (size.width * size.height / 5200f).toInt().coerceIn(60, 260), n.luna, max = 0.6f)
        }
    }
}

/** La capitular: primera letra grande y de color, como en un libro iluminado. */
private class Capitular(val familia: FontFamily, val color: Color) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText = TransformedText(conCapitular(text, familia, color), OffsetMapping.Identity)
}

internal fun conCapitular(text: AnnotatedString, familia: FontFamily, color: Color): AnnotatedString = buildAnnotatedString {
    append(text)
    val i = text.text.indexOfFirst { it.isLetterOrDigit() }
    if (i >= 0) addStyle(SpanStyle(fontFamily = familia, color = color, fontSize = 2.1.em), i, i + 1)
}

/** Dibuja renglones, cuadrícula o números de línea detrás del texto, alineados con sus líneas. */
@Composable
internal fun Modifier.rayado(p: Pagina, layout: TextLayoutResult?): Modifier {
    if (p.rayas == Rayas.NADA) return this
    val medidor = rememberTextMeasurer(cacheSize = 64)
    val estiloNum = TextStyle(fontFamily = Letra.codigo, fontSize = 11.sp, color = p.tenue)
    return this.drawBehind {
        val paso = (layout?.takeIf { it.lineCount > 1 }?.let { (it.getLineBottom(it.lineCount - 1) - it.getLineTop(0)) / it.lineCount } ?: p.interlinea.sp.toPx())
            .coerceAtLeast(8.dp.toPx())
        val lineas = layout?.lineCount ?: 0
        fun fondoDe(i: Int) = if (layout != null && i < lineas) layout.getLineBottom(i) else (if (lineas > 0) layout!!.getLineBottom(lineas - 1) else 0f) + paso * (i - lineas + 1)
        val total = ((size.height / paso).toInt() + 1).coerceIn(0, 2000)
        when (p.rayas) {
            Rayas.RENGLONES -> for (i in 0 until total) { val y = fondoDe(i) - paso * 0.12f; if (y < size.height) drawLine(p.tenue.copy(alpha = 0.3f), Offset(-12.dp.toPx(), y), Offset(size.width + 12.dp.toPx(), y), 0.4.dp.toPx()) }
            Rayas.CUADRICULA -> {
                // Paso mínimo de 1 px y tope de 2000 rayas por dirección, por si el lienzo es enorme.
                val g = maxOf(paso / 2, 1f); val grosor = 0.4.dp.toPx(); var x = -g * 2; var k = 0
                while (x < size.width + g * 2 && k++ < 2000) { drawLine(p.acento.copy(alpha = 0.12f), Offset(x, -g), Offset(x, size.height), grosor); x += g }
                var y = 0f; k = 0; while (y < size.height && k++ < 2000) { drawLine(p.acento.copy(alpha = 0.12f), Offset(-g * 2, y), Offset(size.width + g * 2, y), grosor); y += g }
            }
            Rayas.NUMEROS -> for (i in 0 until minOf(total, 999)) {
                val top = if (layout != null && i < lineas) layout.getLineTop(i) else fondoDe(i) - paso
                if (top > size.height) break
                // Se mide aparte: así no depende del espacio que queda abajo (con drawText(medidor, …) fallaba en el último renglón).
                drawText(medidor.measure("%3d".format(i + 1), estiloNum), topLeft = Offset(-40.dp.toPx(), top + paso * 0.18f))
            }
            else -> {}
        }
    }
}

/**
 * Lo que dice la cabecera de la página de cada tema (la gaceta, la rúbrica, el expediente, la ruta…), con el número del día
 * donde el tema lo usa. El dibujo de la cabecera es del tema ([io.github.ruddy2003.vestigium.ui.biblioteca.DisenoBiblioteca.encabezado]).
 */
private fun rotuloPagina(t: TemaId, fecha: String): String {
    val dia = runCatching { Fechas.parse(fecha) }.getOrNull()
    val nDia = dia?.dayOfYear ?: 1
    return when (t) {
        TemaId.ROMANO -> "ACTA · DIVRNA"
        TemaId.URBE -> "CRONACA DI ROMA · " + Urbe.rione(nDia)
        TemaId.CIBER -> "~/vestigium/diario/$fecha.log"
        TemaId.NEON -> "屋台 · TICKET DEL DÍA · Nº $nDia"
        TemaId.HELENO -> "ΕΦΗΜΕΡΙΔΕΣ · diario"
        TemaId.EGIPTO -> "El papiro del día · hru"
        TemaId.MEDIEVAL -> "Aquí comiença el folio ${Temas.copista(nDia)}"
        TemaId.TEMPLARIO -> "Parte de la jornada ${Temas.puntos(nDia)}"
        TemaId.DISTOPIA -> "EXPEDIENTE Nº %04d · DECLARACIÓN DIARIA".format((fecha.hashCode() and 0x7fffffff) % 10000)
        TemaId.PSICODELIA -> "Funda interior · notas del disco " + Psicodelia.numero(nDia)
        TemaId.NOUVEAU -> "L'Atelier · revue illustrée"
        // Lo de todos los días sí se escribía, con letras griegas; lo sagrado, no (César 6.14).
        TemaId.GALIA -> "Lo de todos los días, rayado en la cera"
        TemaId.ARCONTES -> "ⲡϫⲱⲱⲙⲉ · el códice del día"
        TemaId.FRENTE -> "DESPACHO CIFRADO Nº ${Frente.contador(nDia)}" + (dia?.let { " · VENTANA ${Frente.ventana(it)}" } ?: "")
        TemaId.REFUGIO -> "BITÁCORA PERSONAL · TERMINAL 03"
        TemaId.ORDEN -> "PARTE DE LA ORDEN · Nº %03d".format(nDia)
        TemaId.VAPOR -> "Patente n.º %d · memoria descriptiva".format(1000 + nDia)
        TemaId.LABORATORIO -> "PROTOCOLO VM-%03d · CUADERNO DE LABORATORIO".format((fecha.hashCode() and 0x7fffffff) % 900 + 100)
        TemaId.COLONOS -> "LA GACETA DEL PUEBLO · Año ${dia?.year ?: ""} · Número $nDia"
        TemaId.NAPOLEON -> "BULLETIN DE LA GRANDE ARMÉE · Nº $nDia"
        TemaId.DECO -> "PASAJE Nº $nDia · LÍNEA TRANSATLÁNTICA"
        TemaId.BOTANICO -> "Lámina $nDia · observaciones de campo"
        TemaId.RUINAS -> "Hoja del cuaderno"
        TemaId.NAVIDAD -> "— Junto al fuego —"
        TemaId.SEDA -> "日記 · diario de la caravana"
        TemaId.EDO -> "道中日記 · jornada ${Estilo.numeral(nDia)}"
        TemaId.GOTICO -> "Liber horarum · Horae diei"
        TemaId.ARCANO -> "Archivo del caso · legajo " + Temas.tachado(nDia)
        TemaId.ESPACIO -> "REGISTRO DE MISIÓN / CANAL 1"
        TemaId.ABISMO -> "HOJA DE INMERSIÓN · COTA ${nDia * 10} m"
        TemaId.ANDALUS -> "يوميات · Diario"
        TemaId.MESO -> "Códice del día · " + (dia?.let { Maya.tzolkin(it) } ?: "k'in")
        TemaId.MONGOL -> "Өдрийн тэмдэглэл · diario"
        TemaId.RENACIMIENTO -> "Quaderno di note · c. $nDia"
        TemaId.PIRATA -> "Bitácora · singladura $nDia"
        TemaId.URSS -> "ОТЧЁТ · INFORME DE JORNADA"
        TemaId.REVOLUCION -> "CAHIER DE DOLÉANCES · de la commune · Nº $nDia"
        TemaId.ANTIGUAS -> "CRÓNICA DE LA COMPAÑÍA"
        TemaId.CUEVA -> "La pared de este sol"
        TemaId.BASICO -> "Diario"
    }
}

/**
 * El encabezado de la página: la cabecera dibujada por el tema, con su rótulo, la fecha y el detalle dentro; debajo, la
 * banda del tema. De noche ([modo] sueño), el rótulo y el detalle de la noche. [oscuro]: si la app está en modo oscuro
 * (se pasa: adentro de la página el esquema de colores es el del papel).
 */
@Composable
private fun EncabezadoPagina(t: TemaId, p: Pagina, fecha: String, modo: Escrito = Escrito.DIARIO, oscuro: Boolean = esOscuro()) {
    val d = io.github.ruddy2003.vestigium.ui.biblioteca.disenoBiblioteca(t)
    val noche = modo == Escrito.SUENO
    val dia = runCatching { Fechas.parse(fecha) }.getOrNull()
    val detalle = if (!noche) Fechas.titulo(fecha).lowercase() + " · " + Fechas.relativo(fecha) else {
        val antes = dia?.minusDays(1)
        fun sem(x: java.time.LocalDate) = x.dayOfWeek.getDisplayName(java.time.format.TextStyle.FULL, Fechas.ES)
        (if (antes != null && dia != null) "la noche del ${sem(antes)} ${antes.dayOfMonth} al ${sem(dia)} ${dia.dayOfMonth}"
            else "la noche antes del " + Fechas.titulo(fecha).lowercase()) + " · " + Fechas.relativo(fecha)
    }
    val rotulo = if (noche) rotuloSueno(t) else rotuloPagina(t, fecha)
    val fechaTema = Estilo.fecha(fecha)
    val medidor = androidx.compose.ui.text.rememberTextMeasurer()
    val estado = io.github.ruddy2003.vestigium.ui.biblioteca.EstadoEncabezado(rotulo, fechaTema, detalle, dia?.dayOfYear ?: 1, noche)
    Column(Modifier.fillMaxWidth().padding(top = 6.dp)) {
        Canvas(Modifier.fillMaxWidth().height(d.altoEncabezado).semantics { contentDescription = "$rotulo. $fechaTema. $detalle" }) {
            clipRect { with(d) { encabezado(estado, p, medidor, oscuro) } }
        }
        if (noche) Meandro(Modifier.padding(top = 10.dp, bottom = 12.dp), color = p.acento.copy(alpha = 0.5f))
        else Meandro(Modifier.padding(top = 10.dp, bottom = 12.dp))
    }
}


/** Las frases con ♥ del día, como epígrafe arriba de la hoja: se ven ahí, pero no se guardan en el diario. */
@Composable
private fun Epigrafe(fecha: String, p: Pagina) {
    val frases = remember(fecha, Repo.config.frases_guardadas) { Frases.deLaHoja(fecha) }
    var armada by remember(fecha) { mutableStateOf<String?>(null) }
    val sentirEp = rememberSentir()
    frases.forEach { f ->
        // Tocar la frase deja quitarle el ♥ (y con eso desaparece de la hoja).
        Column(Modifier.fillMaxWidth().padding(start = 44.dp, bottom = 16.dp).clickable { sentirEp(Sentidos.Evento.TOQUE); armada = if (armada == f.texto) null else f.texto },
            horizontalAlignment = Alignment.End) {
            f.original?.let { Text(it, fontFamily = p.texto, fontSize = (p.tam - 5).sp, lineHeight = (p.tam - 2).sp, color = p.tenue,
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic, textAlign = TextAlign.End) }
            Text("«${f.texto}»", fontFamily = p.texto, fontSize = (p.tam - 3).sp, lineHeight = (p.tam + 1).sp, color = p.tinta.copy(alpha = 0.82f),
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic, textAlign = TextAlign.End)
            Text("— ${f.autor}  ♥", style = MaterialTheme.typography.labelSmall, color = p.acento, textAlign = TextAlign.End, modifier = Modifier.padding(top = 2.dp))
            if (armada == f.texto) Text("quitar ♥", style = MaterialTheme.typography.labelLarge, color = p.acento,
                modifier = Modifier.padding(top = 4.dp).clickable {
                    sentirEp(Sentidos.Evento.CAMBIO)
                    val antes = Repo.config.frases_guardadas.filter { it.texto == f.texto && it.autor == f.autor }
                    Frases.quitar(f); armada = null
                    Deshacer.ofrecer("Frase quitada") { Repo.cambiarConfig { c -> c.copy(frases_guardadas = c.frases_guardadas + antes.filter { a -> c.frases_guardadas.none { it.texto == a.texto && it.autor == a.autor } }) } }
                }.padding(horizontal = 8.dp, vertical = 6.dp))
        }
    }
}

/**
 * Barra superior de lectura o escritura, sobre la franja del tema ([io.github.ruddy2003.vestigium.ui.biblioteca.DisenoBiblioteca.barra]).
 * [fondo] en false la deja sin franja (adentro de una ficha del Ideario).
 */
@Composable
internal fun BarraPagina(p: Pagina, volver: () -> Unit, centro: String, oscuro: Boolean = esOscuro(), noche: Boolean = false, fondo: Boolean = true,
                         derecha: @Composable () -> Unit) {
    val sentir = rememberSentir()
    val d = io.github.ruddy2003.vestigium.ui.biblioteca.disenoBiblioteca(Estilo.tema)
    Row(Modifier.fillMaxWidth().then(if (fondo) Modifier.drawBehind { with(d) { barra(p, oscuro, noche) } } else Modifier)
        .padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(Estilo.atras, style = MaterialTheme.typography.labelLarge, color = p.acento,
            modifier = Modifier.clickable { sentir(Sentidos.Evento.TOQUE); volver() }.padding(horizontal = 8.dp, vertical = 10.dp))
        Text(centro, style = MaterialTheme.typography.labelMedium, color = p.tenue, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, maxLines = 1)
        derecha()
    }
}

/** El botón de guardar como pieza del tema (el lacre, la tecla, el sello…), con su texto encima. */
@Composable
internal fun BotonGuardarTema(texto: String, p: Pagina, oscuro: Boolean, noche: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val d = io.github.ruddy2003.vestigium.ui.biblioteca.disenoBiblioteca(Estilo.tema)
    Text(texto, style = MaterialTheme.typography.labelLarge, color = d.tintaBoton(p, oscuro, noche), maxLines = 1,
        modifier = modifier.drawBehind { with(d) { botonGuardar(p, oscuro, noche) } }.clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp))
}

/**
 * Una entrada abierta a pantalla completa con el diseño del tema. [pie] va debajo del texto, antes del colofón (en la
 * Biblioteca del diario: «Personas de este día»).
 */
@Composable
fun LecturaTema(fecha: String, d: Dia?, volver: () -> Unit, anterior: (() -> Unit)?, siguiente: (() -> Unit)?, acciones: List<Pair<String, () -> Unit>>,
                tema: TemaId = Estilo.tema, modo: Escrito = Escrito.DIARIO, capitular: Boolean = true, pie: (@Composable () -> Unit)? = null) {
    val sueno = modo == Escrito.SUENO
    val p = if (sueno) paginaNoche(tema) else pagina(tema)
    val cuerpo = if (sueno) d?.sueno_texto.orEmpty() else d?.nota.orEmpty()
    val sentirPagina = rememberSentir()
    // Antes de cambiar al esquema del papel: si la app está de noche.
    val oscuroApp = esOscuro()
    var menu by remember { mutableStateOf(false) }
    // Deslizar a los lados pasa de día: a la derecha, el anterior; a la izquierda, el siguiente.
    val umbralPaso = with(androidx.compose.ui.platform.LocalDensity.current) { 110.dp.toPx() }
    val ant by androidx.compose.runtime.rememberUpdatedState(anterior)
    val sig by androidx.compose.runtime.rememberUpdatedState(siguiente)
    val deslizar = Modifier.pointerInput(fecha) {
        var total = 0f
        detectHorizontalDragGestures(onDragStart = { total = 0f }, onDragEnd = {
            if (total > umbralPaso) ant?.let { sentirPagina(Sentidos.Evento.PASAR); it() }
            else if (total < -umbralPaso) sig?.let { sentirPagina(Sentidos.Evento.PASAR); it() }
        }) { _, dx -> total += dx }
    }
    androidx.compose.runtime.CompositionLocalProvider(LocalOscuroApp provides oscuroApp) { MaterialTheme(colorScheme = esquemaPagina(p), typography = MaterialTheme.typography, shapes = MaterialTheme.shapes) {
        Box(Modifier.fillMaxSize().then(deslizar)) {
            FondoPagina(tema, p, noche = sueno, oscuro = oscuroApp)
            Column(Modifier.fillMaxSize()) {
                BarraPagina(p, volver, if (d != null) "${porNumero(Texto.palabras(cuerpo), "1 palabra", "${Texto.palabras(cuerpo)} palabras")}" else "", oscuro = oscuroApp, noche = sueno) {
                    Text("‹", fontSize = 24.sp, color = if (anterior != null) p.acento else p.tenue.copy(alpha = 0.3f),
                        modifier = Modifier.clickable(enabled = anterior != null) { sentirPagina(Sentidos.Evento.PASAR); anterior?.invoke() }.padding(horizontal = 10.dp))
                    Text("›", fontSize = 24.sp, color = if (siguiente != null) p.acento else p.tenue.copy(alpha = 0.3f),
                        modifier = Modifier.clickable(enabled = siguiente != null) { sentirPagina(Sentidos.Evento.PASAR); siguiente?.invoke() }.padding(horizontal = 10.dp))
                    Box {
                        Text("⋯", fontSize = 22.sp, color = p.acento, modifier = Modifier.clickable { menu = true }.padding(horizontal = 10.dp))
                        Menu(expanded = menu, onDismissRequest = { menu = false }, containerColor = p.color) {
                            acciones.forEach { (t, f) -> OpcionMenu(text = { Text(t, color = p.tinta) }, onClick = { menu = false; f() }) }
                        }
                    }
                }
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(start = if (p.rayas == Rayas.NUMEROS) 52.dp else 30.dp, end = 26.dp, bottom = 40.dp)) {
                    EncabezadoPagina(tema, p, fecha, modo, oscuroApp)
                    if (!sueno) Epigrafe(fecha, p)
                    if (d == null || cuerpo.isBlank()) {
                        Text(if (sueno) textoSinSueno(tema) else textoVacio(tema), color = p.tenue, fontFamily = p.texto, fontSize = p.tam.sp, lineHeight = p.interlinea.sp)
                    } else if (sueno) {
                        var layout by remember(cuerpo) { mutableStateOf<TextLayoutResult?>(null) }
                        val csPag = MaterialTheme.colorScheme
                        val texto = AnnotatedString(cuerpo.trim()).let { if (capitular && p.capitular != null) conCapitular(it, p.capitular!!, p.acento) else it }.let { Marcas.anotar(it, tema, csPag, conFondo = false) }
                        SelectionContainer {
                            Text(texto, color = p.tinta, fontFamily = p.texto, fontSize = p.tam.sp, lineHeight = p.interlinea.sp, onTextLayout = { layout = it },
                                modifier = Modifier.fillMaxWidth().rayado(p, layout).drawBehind { layout?.let { l -> with(Marcas) { dibujar(l, texto.text, tema, csPag) } } })
                        }
                        LibroDiario.metaSueno(d).takeIf { it.isNotBlank() }?.let { Text(it, style = MaterialTheme.typography.labelMedium, color = p.tenue, modifier = Modifier.padding(top = 22.dp)) }
                    } else {
                        var layout by remember(d.nota) { mutableStateOf<TextLayoutResult?>(null) }
                        val csPag = MaterialTheme.colorScheme
                        val texto = AnnotatedString(d.nota.trim()).let { if (capitular && p.capitular != null) conCapitular(it, p.capitular!!, p.acento) else it }.let { Marcas.anotar(it, tema, csPag, conFondo = false) }
                        SelectionContainer {
                            Text(texto, color = p.tinta, fontFamily = p.texto, fontSize = p.tam.sp, lineHeight = p.interlinea.sp, onTextLayout = { layout = it },
                                modifier = Modifier.fillMaxWidth().rayado(p, layout).drawBehind { layout?.let { l -> with(Marcas) { dibujar(l, texto.text, tema, csPag) } } })
                        }
                        val (mejor, peor) = mejorPeor(tema)
                        if (d.mejor_momento.isNotBlank() || d.peor_momento.isNotBlank()) Column(Modifier.padding(top = 22.dp)) {
                            if (d.mejor_momento.isNotBlank()) Text(mejor + d.mejor_momento, color = p.tinta, fontFamily = p.texto, fontSize = (p.tam - 2).sp, lineHeight = (p.interlinea - 3).sp)
                            if (d.peor_momento.isNotBlank()) Text(peor + d.peor_momento, color = p.tinta, fontFamily = p.texto, fontSize = (p.tam - 2).sp, lineHeight = (p.interlinea - 3).sp, modifier = Modifier.padding(top = 6.dp))
                        }
                        if (d.sueno_texto.isNotBlank()) Text("☾ " + d.sueno_texto.trim(), color = p.tenue, fontFamily = p.texto, fontSize = (p.tam - 2).sp, lineHeight = (p.interlinea - 3).sp,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic, modifier = Modifier.padding(top = 18.dp))
                        LibroDiario.meta(d).takeIf { it.isNotBlank() }?.let { Text(it, style = MaterialTheme.typography.labelMedium, color = p.tenue, modifier = Modifier.padding(top = 22.dp)) }
                    }
                    pie?.invoke()
                    Text(if (sueno) colofonSueno(tema) else colofon(tema), color = p.acento, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 26.dp))
                }
            }
        }
    }
    }
}

/** Escribir el diario a pantalla completa, sobre el papel del tema. Se guarda solo; el botón guarda y vuelve. */
@Composable
fun EscritorTema(fecha: String, valor: String, onCambio: (String) -> Unit, guardar: () -> Unit, tema: TemaId = Estilo.tema, dictado: Boolean = true,
                 modo: Escrito = Escrito.DIARIO, encabezado: (@Composable (Pagina) -> Unit)? = null, pista: String? = null, textoBoton: String? = null,
                 pie: (@Composable (Pagina) -> Unit)? = null) {
    val p = when (modo) { Escrito.SUENO -> paginaNoche(tema); Escrito.IDEA -> paginaFicha(tema); else -> pagina(tema) }
    val ficha = modo == Escrito.IDEA
    val diseno = io.github.ruddy2003.vestigium.ui.ideario.disenoIdeas(tema)
    // Antes de cambiar al esquema del papel: si la app está de noche.
    val oscuroApp = esOscuro()
    val sentir = rememberSentir()
    var campo by remember { mutableStateOf(TextFieldValue(valor, TextRange(valor.length))) }
    if (campo.text != valor) campo = TextFieldValue(valor, TextRange(valor.length))
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    val etiquetas = remember { Etiquetas.frecuentes() }
    val antes = campo.text.substring(0, campo.selection.start.coerceIn(0, campo.text.length))
    val token = Regex("[@#][\\p{L}\\d_]*$").find(antes)?.value
    val sugerencias = if (token == null) emptyList() else {
        val pre = token.first(); val q = token.drop(1).lowercase()
        (if (pre == '@') etiquetas.first else etiquetas.second).filter { it.startsWith(q) && it != q }.take(6).map { "$pre$it" }
    }
    androidx.compose.runtime.CompositionLocalProvider(LocalOscuroApp provides oscuroApp) { MaterialTheme(colorScheme = esquemaPagina(p), typography = MaterialTheme.typography, shapes = MaterialTheme.shapes) {
        Box(Modifier.fillMaxSize()) {
            if (ficha) io.github.ruddy2003.vestigium.ui.ideario.InteriorIdeas(oscuroApp) else FondoPagina(tema, p, noche = modo == Escrito.SUENO, oscuro = oscuroApp)
            // Lo de adentro de la página: la barra, el texto y la fila de abajo. En una idea va dentro de una ficha grande del tema.
            val interior: @Composable ColumnScope.() -> Unit = {
                if (ficha && diseno.barra) Spacer(Modifier.height(diseno.altoBarra(true)))
                else if (ficha) Spacer(Modifier.height(diseno.margenes.arribaGrande / 2))
                BarraPagina(p, guardar, Texto.palabras(campo.text).let { n -> Estilo.texto("palabras").format(n).let { if (n == 1) it.replace(" palabras", " palabra") else it } },
                    oscuro = oscuroApp, noche = modo == Escrito.SUENO, fondo = !ficha) {
                    BotonGuardarTema(textoBoton ?: textoGuardar(tema), p, oscuroApp, modo == Escrito.SUENO, Modifier.padding(end = 6.dp)) { sentir(Sentidos.Evento.GUARDAR); guardar() }
                }
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(start = if (p.rayas == Rayas.NUMEROS) 52.dp else 30.dp, end = 26.dp, bottom = 24.dp)) {
                    if (encabezado != null) encabezado(p) else EncabezadoPagina(tema, p, fecha, modo, oscuroApp)
                    if (modo == Escrito.DIARIO) Epigrafe(fecha, p)
                    // La línea de color de la ficha, bajo el encabezado.
                    if (ficha) Box(Modifier.fillMaxWidth().padding(bottom = 6.dp).height(1.6.dp).background(p.acento.copy(alpha = 0.7f)))
                    val estilo = TextStyle(fontFamily = p.texto, fontSize = p.tam.sp, lineHeight = p.interlinea.sp, color = p.tinta)
                    BasicTextField(
                        value = campo, onValueChange = { campo = it; if (it.text != valor) onCambio(it.text) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 420.dp).rayado(p, layout),
                        textStyle = estilo, cursorBrush = SolidColor(p.acento), onTextLayout = { layout = it },
                        visualTransformation = rememberMarcas(p.capitular?.let { Capitular(it, p.acento) } ?: VisualTransformation.None),
                        decorationBox = { interior ->
                            Box {
                                if (campo.text.isEmpty()) Text(pista ?: if (modo == Escrito.SUENO) pistaSonar(tema) else pistaEscribir(tema), style = estilo.copy(color = p.tenue.copy(alpha = 0.7f)))
                                interior()
                            }
                        },
                    )
                    if (pie != null) pie(p)
                }
                // Abajo, junto al teclado, también está «guardar»: con el texto largo, el de arriba queda lejos del pulgar (N-27).
                // La fila de abajo lleva la misma franja del tema que la barra de arriba (en una ficha, el papel de la ficha).
                FlowRow(Modifier.fillMaxWidth().then(if (ficha) Modifier.background(p.color.copy(alpha = 0.92f))
                        else Modifier.drawBehind { with(io.github.ruddy2003.vestigium.ui.biblioteca.disenoBiblioteca(tema)) { barra(p, oscuroApp, modo == Escrito.SUENO) } })
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    BotonGuardarTema(textoBoton ?: textoGuardar(tema), p, oscuroApp, modo == Escrito.SUENO) { sentir(Sentidos.Evento.GUARDAR); guardar() }
                    if (dictado) BotonDictado { t -> val nuevo = (campo.text + " " + t).trim(); campo = TextFieldValue(nuevo, TextRange(nuevo.length)); onCambio(nuevo) }
                    sugerencias.forEach { s ->
                        Ficha(s, false) {
                            val ini = antes.length - token!!.length
                            val nuevo = campo.text.substring(0, ini) + s + " " + campo.text.substring(antes.length)
                            campo = TextFieldValue(nuevo, TextRange(ini + s.length + 1)); onCambio(nuevo)
                        }
                    }
                }
            }
            // Arriba y a los lados, la barra del sistema; abajo, el teclado del teléfono o la barra de navegación (sin contarlas dos veces).
            if (!ficha) Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)).imePadding()) {
                interior()
                androidx.compose.foundation.layout.Spacer(Modifier.navigationBarsPadding())
            } else Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)).imePadding()) {
                // La ficha grande, con la forma de las del tema, sobre el interior del contenedor.
                val forma = remember(tema) { diseno.forma(fecha.hashCode()) }
                androidx.compose.material3.Surface(shape = forma, color = Color.Transparent, shadowElevation = 6.dp,
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp)) {
                    Box {
                        PapelFicha(p)
                        Canvas(Modifier.matchParentSize()) { with(diseno) { adornoFicha(p, true, fecha.hashCode()) } }
                        Column(Modifier.fillMaxSize()) { interior() }
                    }
                }
                androidx.compose.foundation.layout.Spacer(Modifier.navigationBarsPadding())
            }
        }
    }
    }
}

/** El escritor en una ventana que tapa toda la pantalla (también la barra de abajo). */
@Composable
fun DialogoEscritor(fecha: String, valor: String, onCambio: (String) -> Unit, modo: Escrito = Escrito.DIARIO, cerrar: () -> Unit) {
    Dialog(onDismissRequest = cerrar, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        EscritorTema(fecha, valor, onCambio, cerrar, modo = modo)
    }
}

/** Escribir el sueño de una noche sobre la página nocturna del tema. Se guarda mientras escribes y al cerrar. */
@Composable
fun EscribirSueno(fecha: String, cerrar: () -> Unit) {
    var texto by remember(fecha) { mutableStateOf(Repo.dia(fecha).sueno_texto) }
    var sucio by remember(fecha) { mutableStateOf(false) }
    // Solo se escribe este campo sobre el día tal como está ahora: si algo más del día cambió mientras escribías (la
    // hoja de la noche, un widget), no se pierde. Antes se guardaba el día entero que se cargó al abrir.
    fun guardar() { val hoyDia = Repo.dia(fecha); Repo.guardarDia(hoyDia.copy(sueno_texto = texto, sueno_recordado = hoyDia.sueno_recordado || texto.isNotBlank())); sucio = false }
    val guardarAlCerrar by rememberUpdatedState { if (sucio) guardar() }
    LaunchedEffect(texto, sucio) { if (sucio) { delay(800); guardar() } }
    // También si la pantalla se cierra sin pasar por «cerrar» (atrás del sistema, otra pantalla encima).
    DisposableEffect(fecha) { onDispose { guardarAlCerrar() } }
    DialogoEscritor(fecha, texto, { texto = it; sucio = true }, Escrito.SUENO) { if (sucio) guardar(); cerrar() }
}

/** Escribir el diario de un día desde fuera de la hoja de la noche: carga el día, guarda mientras escribes y al cerrar. */
@Composable
fun EscribirDia(fecha: String, cerrar: () -> Unit) {
    var texto by remember(fecha) { mutableStateOf(Repo.dia(fecha).nota) }
    var sucio by remember(fecha) { mutableStateOf(false) }
    // Solo la nota, sobre el día tal como está ahora (ver EscribirSueno).
    fun guardar() { Repo.guardarDia(Repo.dia(fecha).copy(nota = texto)); sucio = false }
    val guardarAlCerrar by rememberUpdatedState { if (sucio) guardar() }
    LaunchedEffect(texto, sucio) { if (sucio) { delay(800); guardar() } }
    DisposableEffect(fecha) { onDispose { guardarAlCerrar() } }
    DialogoEscritor(fecha, texto, { texto = it; sucio = true }) { if (sucio) guardar(); cerrar() }
}
