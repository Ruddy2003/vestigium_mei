package io.github.ruddy2003.vestigium.ui.ideario

import io.github.ruddy2003.vestigium.ui.halo
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.ruddy2003.vestigium.ui.Estilo
import io.github.ruddy2003.vestigium.ui.Pagina
import io.github.ruddy2003.vestigium.ui.Sentidos
import io.github.ruddy2003.vestigium.ui.esOscuro
import io.github.ruddy2003.vestigium.ui.rememberSentir
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/** Lo que se ve de un compartimento del mueble: su tema ("" = sin tema), cuántas fichas tiene y la fecha de la más reciente. */
class CajonIdeas(val tema: String, val n: Int, val ultima: String?)

/**
 * El mueble entero del Ideario ([DisenoIdeas.mueble]): la corona, las filas de compartimentos (uno por tema, [cajones]) y la
 * base. Crece con el número de temas; los huecos de la última fila que sobran se dibujan cerrados y sin rótulo. Si [mas] es
 * más de 0 (la vista corta), lo dice [textoMas] en la placa de la base, o debajo del mueble si el tema no tiene placa.
 * Al tocar un compartimento se abre (el cajón sale, el nicho se ilumina…) y después se llama a [abrir].
 */
@Composable
fun MuebleIdeas(cajones: List<CajonIdeas>, rotulo: (String) -> String, sub: (CajonIdeas) -> String, modifier: Modifier = Modifier,
                mas: Int = 0, textoMas: String = "", abrir: ((CajonIdeas) -> Unit)? = null) {
    val d = disenoIdeas(Estilo.tema)
    val oscuro = esOscuro()
    val sentir = rememberSentir()
    val alcance = rememberCoroutineScope()
    Column(modifier.fillMaxWidth()) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val ancho = maxWidth
            val lado = ancho * d.lado; val sep = ancho * d.hueco
            val anchoH = (ancho - lado * 2 - sep * (d.cols - 1)) / d.cols
            val altoH = anchoH / d.proporcion
            val filas = ((cajones.size + d.cols - 1) / d.cols).coerceAtLeast(1)
            val altoCorona = ancho * d.corona; val altoBase = ancho * d.base
            val alto = altoCorona + sep + altoH * filas + sep * (filas - 1) + sep + altoBase
            val huecos = filas * d.cols
            fun x(i: Int): Dp = lado + (anchoH + sep) * (i % d.cols)
            fun y(i: Int): Dp = altoCorona + sep + (altoH + sep) * (i / d.cols)
            Box(Modifier.fillMaxWidth().height(alto)) {
                // En su propia capa: el mueble tiene muchos trazos y no hace falta volver a dibujarlo al desplazar la pantalla.
                Canvas(Modifier.fillMaxSize().graphicsLayer()) {
                    val disp = Disposicion(
                        corona = Rect(0f, 0f, size.width, altoCorona.toPx()),
                        filas = (0 until filas).map { f -> Rect(0f, y(f * d.cols).toPx(), size.width, (y(f * d.cols) + altoH).toPx()) },
                        huecos = (0 until huecos).map { i -> Rect(x(i).toPx(), y(i).toPx(), (x(i) + anchoH).toPx(), (y(i) + altoH).toPx()) },
                        base = Rect(0f, size.height - altoBase.toPx(), size.width, size.height),
                        separacion = sep.toPx(), mas = mas,
                    )
                    // Sin sitio no se dibuja (ver [sinSitio]). El mueble no se sale de su lugar (la luz del fuego, por ejemplo, se
                    // queda en la cueva).
                    if (sinSitio()) return@Canvas
                    clipRect { with(d) { mueble(disp, oscuro) } }
                }
                for (i in 0 until huecos) {
                    val c = cajones.getOrNull(i)
                    val lugar = Modifier.offset(x(i), y(i)).size(anchoH, altoH)
                    if (c == null) Canvas(lugar) { if (!sinSitio()) with(d) { compartimento(EstadoCajon(0, false, 0f, 7919 * (i + 1), vacio = true, fila = i / d.cols, col = i % d.cols, filas = filas, cols = d.cols), oscuro) } }
                    else key(c.tema) {
                        val anim = remember { Animatable(0f) }
                        val toque = remember { MutableInteractionSource() }
                        CompartimentoIdeas(d, c.n, c.tema.isEmpty(), c.tema.hashCode(), rotulo(c.tema), sub(c), oscuro,
                            lugar.then(if (abrir != null) Modifier.halo(reposo = d.auraEnReposo) else Modifier).clickable(toque, null, enabled = abrir != null) {
                                alcance.launch {
                                    sentir(Sentidos.Evento.ABRIR)
                                    anim.animateTo(1f, tween(260))
                                    abrir?.invoke(c)
                                    anim.snapTo(0f)
                                }
                            }, abierto = { anim.value }, fila = i / d.cols, col = i % d.cols, filas = filas)
                    }
                }
                val placa = d.placa
                if (mas > 0 && placa != null) {
                    val alto0 = alto - altoBase
                    val altoP = altoBase * placa.height
                    // La caja del texto, centrada en la placa y nunca tan baja que corte las letras.
                    val caja = maxOf(altoP, 26.dp)
                    val tam0 = (altoP.value * 0.42f).coerceIn(10f, 14f)
                    val letraPlaca = d.letraRotulo ?: MaterialTheme.typography.labelMedium.fontFamily
                    // Si la frase no cabe en la placa, la letra se achica (hasta 8 sp) antes de cortarse.
                    val medidor = rememberTextMeasurer()
                    val anchoTexto = medidor.measure(textoMas, TextStyle(fontFamily = letraPlaca, fontSize = tam0.sp), maxLines = 1, softWrap = false).size.width
                    val anchoLibre = with(LocalDensity.current) { (ancho * placa.width - 10.dp).toPx() }
                    val tam = if (anchoTexto > anchoLibre) maxOf(8f, tam0 * anchoLibre / anchoTexto) else tam0
                    Box(Modifier.offset(ancho * placa.left, alto0 + altoBase * placa.top + (altoP - caja) / 2).size(ancho * placa.width, caja), contentAlignment = Alignment.Center) {
                        Text(textoMas, color = d.tintaPlaca(oscuro), fontFamily = letraPlaca,
                            fontSize = tam.sp, lineHeight = (tam * 1.15f).sp, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                    }
                }
            }
        }
        if (mas > 0 && d.placa == null)
            Text(textoMas, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 6.dp))
    }
}

/**
 * Un compartimento con su rótulo: el dibujo del tema ([DisenoIdeas.compartimento]) y, encima, el nombre del tema y su cuenta
 * en la zona de [DisenoIdeas.rotulo], con la letra del tema. La letra se ajusta al alto del rótulo. [abierto] se lee al dibujar
 * (sin recomponer): el rótulo baja con el frente del cajón.
 */
@Composable
fun CompartimentoIdeas(d: DisenoIdeas, n: Int, sinTema: Boolean, semilla: Int, titulo: String, sub: String, oscuro: Boolean,
                       modifier: Modifier = Modifier, abierto: () -> Float = { 0f }, fila: Int = 0, col: Int = 0, filas: Int = 1) {
    BoxWithConstraints(modifier) {
        Canvas(Modifier.fillMaxSize().graphicsLayer()) {
            if (!sinSitio()) with(d) { compartimento(EstadoCajon(n, sinTema, abierto(), semilla, fila = fila, col = col, filas = filas, cols = d.cols), oscuro) }
        }
        val r = d.rotulo
        val altoR = maxHeight * r.height
        val tam = (altoR.value * 0.36f).coerceIn(9f, 17f)
        val altoPx = with(LocalDensity.current) { maxHeight.toPx() }
        val tinta = d.tintaRotulo(oscuro)
        val letra = d.letraRotulo ?: MaterialTheme.typography.labelLarge.fontFamily
        // La cuenta («7 páginas del cronista · jue 12 nov») es larga en algunos temas: si no cabe, la letra se achica hasta
        // un 20 % antes de cortarse, para que la fecha no se pierda.
        val medidor = rememberTextMeasurer()
        val anchoLibre = with(LocalDensity.current) { (maxWidth * r.width - 6.dp).toPx() }
        val tamSub0 = tam * 0.74f
        val anchoSub = remember(sub, letra, tamSub0) {
            if (sub.isEmpty()) 0 else medidor.measure(sub, TextStyle(fontFamily = letra, fontSize = tamSub0.sp), maxLines = 1, softWrap = false).size.width
        }
        val tamSub = if (anchoSub > anchoLibre) maxOf(tamSub0 * 0.8f, tamSub0 * anchoLibre / anchoSub * 0.98f) else tamSub0
        // Si ni así cabe y el tema lo pide ([DisenoIdeas.cuentaEnDos], los de letra ancha), va en dos renglones: la cuenta y,
        // debajo, la fecha. Su tamaño: el que cabe a lo ancho y, con el título encima, en el alto del rótulo menos un margen
        // arriba y abajo (el 6 % del rótulo o, si es más, [DisenoIdeas.margenEnDos]: el filete de la placa y su aire), cada
        // renglón con su alto de línea (1.12 de su letra el título y 1.05 los otros dos, ver [altoDeRenglon]), pero no menos que
        // el 80 % al que se achica la cuenta en un renglón; si a ese tamaño no caben (con la letra del sistema grande), se
        // achican juntos el título y los dos renglones. Que se corte se mide de verdad, con el estilo del Text de abajo y el ancho
        // que le deja el rótulo: la que ya cabía al 80 % sigue en un renglón.
        val seCorta = if (d.cuentaEnDos && anchoSub * 0.8f > anchoLibre * 0.98f) with(LocalDensity.current) {
            val estilo = LocalTextStyle.current.merge(TextStyle(fontFamily = letra, fontSize = tamSub.sp))
            remember(sub, estilo) { medidor.measure(sub, estilo, maxLines = 1, softWrap = false).size.width } >
                (maxWidth * r.width).roundToPx() - 2 * 3.dp.roundToPx()
        } else false
        val partes = if (seCorta) sub.split(" · ", limit = 2).takeIf { it.size == 2 } else null
        val anchoPartes = remember(partes, letra, tamSub0) {
            partes?.maxOf { medidor.measure(it, TextStyle(fontFamily = letra, fontSize = tamSub0.sp), maxLines = 1, softWrap = false).size.width } ?: 0
        }
        var tamTitulo = tam
        var tamDos = 0f
        if (partes != null && anchoPartes > 0) with(LocalDensity.current) {
            val alto = altoR.toPx() - 2f * maxOf(altoR.toPx() * 0.06f, d.margenEnDos.dp.toPx())
            val porSp = 1f.sp.toPx()
            val s = minOf(tamSub0 * minOf(1f, anchoLibre / anchoPartes * 0.98f), maxOf(tamSub0 * 0.8f, (alto - tam * 1.12f * porSp) / 2f / 1.05f / porSp))
            val k = minOf(1f, alto / ((tam * 1.12f + 2f * s * 1.05f) * porSp))
            tamTitulo = tam * k; tamDos = s * k
        }
        Column(Modifier.offset(maxWidth * r.left, maxHeight * r.top).size(maxWidth * r.width, altoR)
            .graphicsLayer { translationY = abierto() * d.salida * altoPx }.padding(horizontal = 3.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            if (partes != null) {
                // En dos renglones, cada uno con la caja natural de su letra (sin alto de línea en el estilo, la misma en Android
                // y en el arnés) y su alto de línea puesto aquí ([altoDeRenglon]).
                val natural = LocalTextStyle.current.copy(lineHeight = TextUnit.Unspecified)
                Text(titulo, Modifier.altoDeRenglon((tamTitulo * 1.12f).sp), color = tinta, fontFamily = letra, fontSize = tamTitulo.sp,
                    fontWeight = FontWeight.SemiBold, fontStyle = if (sinTema) FontStyle.Italic else FontStyle.Normal, maxLines = 1,
                    overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center, style = natural)
                partes.forEach { p ->
                    Text(p, Modifier.altoDeRenglon((tamDos * 1.05f).sp), color = tinta.copy(alpha = 0.78f), fontFamily = letra, fontSize = tamDos.sp,
                        maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center, style = natural)
                }
            } else {
                Text(titulo, color = tinta, fontFamily = letra, fontSize = tamTitulo.sp, lineHeight = (tamTitulo * 1.12f).sp, fontWeight = FontWeight.SemiBold,
                    fontStyle = if (sinTema) FontStyle.Italic else FontStyle.Normal, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                if (sub.isNotEmpty()) Text(sub, color = tinta.copy(alpha = 0.78f), fontFamily = letra, fontSize = tamSub.sp, lineHeight = (tam * 0.86f).sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
            }
        }
    }
}

/**
 * El renglón ocupa [alto] a lo alto (su alto de línea) con su caja natural encima, recortada arriba y abajo en proporción a su
 * ascenso y su descenso (como reparte Compose un alto de línea), sin cortar la letra. Para los rótulos en dos renglones: a un
 * renglón suelto, Android no le achica la caja al alto de línea (Compose 1.7 le devuelve el relleno para no cortar la letra, y
 * queda del alto natural de la letra: 1.32 veces su tamaño en Camino) y Skia, en el arnés, sí; con el texto sin alto de línea (el
 * natural, igual en los dos) y el recorte hecho aquí, el teléfono y el arnés reparten igual los renglones.
 */
private fun Modifier.altoDeRenglon(alto: TextUnit): Modifier = layout { medible, restricciones ->
    val p = medible.measure(restricciones.copy(minHeight = 0, maxHeight = Constraints.Infinity))
    val h = alto.toPx().roundToInt().coerceIn(restricciones.minHeight, restricciones.maxHeight)
    val base = p[FirstBaseline]
    val y = if (base == AlignmentLine.Unspecified || p.height <= 0) (h - p.height) / 2 else ((h - p.height) * base.toFloat() / p.height).roundToInt()
    layout(p.width, h) { p.place(0, y) }
}

/** El interior del compartimento abierto, a pantalla completa ([DisenoIdeas.interior]). [oscuro] se pasa: adentro de una ficha el esquema de colores es el del papel. */
@Composable
fun InteriorIdeas(oscuro: Boolean, modifier: Modifier = Modifier) {
    val d = disenoIdeas(Estilo.tema)
    Canvas(modifier.fillMaxSize().graphicsLayer()) { with(d) { interior(oscuro) } }
}

/** La marca de cómo la tienes, chica, para poner junto al texto de una ficha. No dibuja nada si la idea no tiene postura. */
@Composable
fun MarcaPostura(id: String, p: Pagina, modifier: Modifier = Modifier, tam: Dp = 10.dp) {
    if (id.isBlank()) return
    val d = disenoIdeas(Estilo.tema)
    Canvas(modifier.size(tam)) { with(d) { marcaPostura(id, p) } }
}

/** La marca de una idea fijada (la chincheta, el lacre, el nudo… de cada tema). */
@Composable
fun MarcaFijada(p: Pagina, modifier: Modifier = Modifier, tam: Dp = 10.dp) {
    val d = disenoIdeas(Estilo.tema)
    Canvas(modifier.size(tam)) { with(d) { marcaFijada(p) } }
}

/** Un botón sobre el interior del contenedor: una placa con el borde y la letra de la tinta del interior. */
@Composable
fun BotonArchivo(texto: String, tinta: Color, modifier: Modifier = Modifier, habilitado: Boolean = true, onClick: () -> Unit) {
    val d = disenoIdeas(Estilo.tema)
    val forma = RoundedCornerShape(5.dp)
    Text(texto, color = tinta.copy(alpha = if (habilitado) 1f else 0.35f), fontFamily = d.letraRotulo ?: MaterialTheme.typography.labelLarge.fontFamily,
        fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1,
        modifier = modifier.clip(forma).background(tinta.copy(alpha = 0.08f)).border(1.dp, tinta.copy(alpha = if (habilitado) 0.45f else 0.15f), forma)
            .clickable(enabled = habilitado, onClick = onClick).padding(horizontal = 14.dp, vertical = 8.dp))
}

/**
 * La parte de arriba de un compartimento abierto, en una franja de [alto]: para que una ficha suelta (como «Una idea de
 * antes») se vea saliendo de su cajón.
 */
@Composable
fun BordeCompartimento(modifier: Modifier = Modifier, alto: Dp = 26.dp, n: Int = 3) {
    val d = disenoIdeas(Estilo.tema)
    val oscuro = esOscuro()
    BoxWithConstraints(modifier.fillMaxWidth().height(alto).clipToBounds()) {
        val completo = maxWidth / d.proporcion
        Canvas(Modifier.fillMaxWidth().wrapContentHeight(Alignment.Top, unbounded = true).requiredHeight(completo)) {
            if (!sinSitio()) with(d) { compartimento(EstadoCajon(n, false, 1f, 31), oscuro) }
        }
    }
}

/**
 * Si el lienzo se quedó sin ancho o sin alto (menos de un píxel). Pasa cuando el mueble no cabe donde lo pusieron: una
 * columna sin desplazamiento más baja que él, una animación de tamaño. Ahí no se dibuja nada: los dibujos de los temas
 * reparten trazos con pasos que salen del ancho y del alto, y con un alto de cero un bucle así no termina nunca (le pasó
 * al quiosco de Urbe en las capturas, que se quedaron colgadas más de una hora).
 */
internal fun androidx.compose.ui.graphics.drawscope.DrawScope.sinSitio(): Boolean = !(size.width >= 1f && size.height >= 1f)
