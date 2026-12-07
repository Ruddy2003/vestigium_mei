package io.github.ruddy2003.vestigium.ui.pantallas

import io.github.ruddy2003.vestigium.data.porNumero

import io.github.ruddy2003.vestigium.data.privado
import io.github.ruddy2003.vestigium.data.esAnimo
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.ruddy2003.vestigium.data.Fechas
import io.github.ruddy2003.vestigium.data.Repo
import io.github.ruddy2003.vestigium.ui.Ayuda
import io.github.ruddy2003.vestigium.ui.BotonSecundario
import io.github.ruddy2003.vestigium.ui.Clave
import io.github.ruddy2003.vestigium.ui.Estilo
import io.github.ruddy2003.vestigium.ui.Ficha
import io.github.ruddy2003.vestigium.ui.Hoja
import io.github.ruddy2003.vestigium.ui.Meandro
import io.github.ruddy2003.vestigium.ui.Nav
import io.github.ruddy2003.vestigium.ui.Romano
import io.github.ruddy2003.vestigium.ui.Seccion
import io.github.ruddy2003.vestigium.ui.Tarjeta
import io.github.ruddy2003.vestigium.ui.TemaId
import io.github.ruddy2003.vestigium.ui.Tonos
import io.github.ruddy2003.vestigium.ui.esOscuro
import io.github.ruddy2003.vestigium.ui.figEstrella
import io.github.ruddy2003.vestigium.ui.figOndulado
import io.github.ruddy2003.vestigium.ui.biblioteca.caballoGalia
import io.github.ruddy2003.vestigium.ui.figPoligono
import io.github.ruddy2003.vestigium.ui.figuraTema
import java.time.LocalDate
import io.github.ruddy2003.vestigium.ui.elegirFecha

/** Fecha que otra pantalla le pide abrir al Día. */
object Seleccion {
    var pedida by mutableStateOf<String?>(null)
    /** La fecha de cada día abierto encima de otra pantalla, por su nivel en la pila. */
    private val apilados = HashMap<Int, String>()
    fun diaApilado(nivel: Int): String? = apilados[nivel]
    fun recordarDiaApilado(nivel: Int, fecha: String) { apilados[nivel] = fecha }
    /** Al cerrar niveles de la pila, sus fechas ya no sirven. */
    fun olvidarDiasSobre(nivel: Int) { apilados.keys.removeAll { it > nivel } }
    /** Día que abre la pantalla Privado (desde «privado de este día» en Día). */
    var privado by mutableStateOf<String?>(null)
    var ultimoMes by mutableStateOf<String?>(null)
    /** Sección de Día a la que hay que llevar al abrirlo (por ejemplo, desde el atajo «Diario de hoy»). */
    var seccion by mutableStateOf<String?>(null)
    /** Día que se está llenando en la hoja de la noche, y día al que vuelve Día al cerrarla. */
    var noche by mutableStateOf<String?>(null)
    /** La hoja de la noche se pidió en «Solo lo básico» (el botón del aviso de la noche; esquema 30). */
    var basico by mutableStateOf(false)
    /** El día (del despertar) que abre la pantalla de la noche pasada; null = hoy (esquema 30). */
    var nochePasada by mutableStateOf<String?>(null)
    /** La noche pasada se pidió en «Solo lo básico» (esquema 30). */
    var suenoBasico by mutableStateOf(false)
    var diaAbierto by mutableStateOf<String?>(null)
    /** Días sin llenar que se están rellenando juntos en la hoja de la noche («ponerte al día», N-09). */
    var ponerse by mutableStateOf<List<String>>(emptyList())
    /** El Día se abre con la corrección del sueño abierta (acción del buscador, N-22). */
    var editarSueno by mutableStateOf(false)
    /** Texto con el que se abre el buscador (una @persona o un #tema del resumen semanal). */
    var buscar: String? = null
    /** Día para el que se abre Notas desde «＋ agregar a este día» (N-26). */
    var notaPara: String? = null
    /** Entrada abierta en la biblioteca del diario. */
    var entrada by mutableStateOf<String?>(null)
    /** Sueño abierto en la biblioteca de sueños, y carta abierta en la de cartas. */
    var sueno by mutableStateOf<String?>(null)
    var carta by mutableStateOf<String?>(null)
    /** Pestaña de la biblioteca: «diario», «suenos» o «cartas». */
    var biblioteca by mutableStateOf("diario")
    /** Día abierto en la cinta de 24 horas. */
    var cinta by mutableStateOf<String?>(null)
    /** Día abierto en la libreta de momentos. */
    var momentos by mutableStateOf<String?>(null)
    /** Cajón abierto del fichero del Ideario: un tema, o "" para las ideas sin tema. */
    var cajon by mutableStateOf<String?>(null)
    /** La idea que se estaba leyendo en el cajón (para volver a ella después de editarla). */
    var fichaIdea by mutableStateOf<String?>(null)
    /**
     * Abre el Día de [fecha] encima de la pantalla actual, para que «atrás» regrese a ella (N-12). La pestaña Hoy no cambia
     * de fecha por esto.
     */
    fun abrir(nav: Nav, fecha: String) { pedida = fecha; ultimoMes = Fechas.mesDe(fecha); nav.ir("dia_fecha") }

    /** Olvida las fechas que quedaron de la última vez (noche, cinta, libreta), para abrir esas pantallas en hoy. */
    fun limpiarFechas() { noche = null; cinta = null; momentos = null }
}

private data class CapaCal(val id: String, val nombre: String, val divergente: Boolean, val valor: (String) -> Double?, val rango: (List<Double>) -> Pair<Double, Double>, val texto: (Double) -> String)

private fun capas(): List<CapaCal> {
    val gastos = Repo.gastos.groupBy { it.dia }.mapValues { e -> e.value.sumOf { it.monto } }
    val fijo = { a: Double, b: Double -> { _: List<Double> -> a to b } }
    val datos = { xs: List<Double> -> (xs.minOrNull() ?: 0.0) to (xs.maxOrNull()?.takeIf { it > 0 } ?: 1.0) }
    return listOf(
        CapaCal("animo", "ánimo", true, { f -> io.github.ruddy2003.vestigium.ciencia.Periodo.animoDia(f)?.valor }, fijo(1.0, 7.0)) { "%.1f".format(it) },
        CapaCal("sueno", "sueño", true, { f -> Repo.salud[f]?.sueno_min?.let { it / 60.0 } }, fijo(5.0, 8.5)) { "%.1f h".format(it) },
        CapaCal("pasos", "pasos", false, { f -> Repo.salud[f]?.pasos?.toDouble() }, datos) { "%,.0f".format(it) },
        CapaCal("pantalla", "pantalla", false, { f -> Repo.pantalla[f]?.total_min?.toDouble() }, datos) { "${(it / 60).toInt()} h ${(it % 60).toInt()} m" },
        CapaCal("gasto", "gasto", false, { f -> gastos[f] }, datos) { "$%,.0f".format(it) },
        CapaCal("fotos", "fotos", false, { f -> Repo.fotos[f]?.fotos?.toDouble() }, datos) { "%.0f".format(it) },
        CapaCal("momentos", "momentos", false, { f -> Repo.momentos.count { it.fecha == f && it.tipo != "muestreo" && !it.privado }.toDouble().takeIf { it > 0 } }, datos) { "%.0f".format(it) },
        CapaCal("lluvia", "lluvia", false, { f -> Repo.entorno[f]?.precip_mm }, datos) { "%.1f mm".format(it) },
    )
}

@Composable
fun PantallaCalendario(nav: Nav) {
    val ctx = LocalContext.current
    var mes by remember { mutableStateOf(Seleccion.ultimoMes ?: Fechas.mesDe(Fechas.diaLogico())) }
    var capaId by remember { mutableStateOf("animo") }
    var verFotos by remember { mutableStateOf(false) }
    val oscuro = esOscuro()
    val todas = capas()
    val capa = todas.first { it.id == capaId }
    val primero = Fechas.parse("$mes-01")
    val hoy = Fechas.diaLogico()
    val dias = (0 until primero.lengthOfMonth()).map { Fechas.iso(primero.plusDays(it.toLong())) }
    // El ánimo de cada día del mes con la definición única de las vistas (Periodo.animoDia): el del diario o, si falta, la
    // media de los avisos, que se dibuja hueca y se rotula «avisos».
    val animosMes = remember(mes, Repo.dias, Repo.momentos) { dias.zip(io.github.ruddy2003.vestigium.ciencia.Periodo.animoDias(dias)).toMap() }
    val valores = if (capaId == "animo") dias.associateWith { animosMes[it]?.valor } else dias.associateWith { capa.valor(it) }
    val deAvisos = if (capaId == "animo") dias.filter { animosMes[it]?.deAvisos == true }.toSet() else emptySet()
    val (lo, hi) = capa.rango(valores.values.filterNotNull())

    fun ir(fecha: String) { Seleccion.abrir(nav, fecha) }

    Hoja("Calendario", nav.atras, subtitulo = "Toca un día para abrirlo en el editor. El color muestra la capa elegida.") {
        Row(Modifier.fillMaxWidth().padding(top = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = { mes = Fechas.mesDe(Fechas.iso(primero.minusMonths(1))) }, shape = RoundedCornerShape(4.dp)) { Text("‹", fontSize = 18.sp) }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("${io.github.ruddy2003.vestigium.ui.Estilo.mes(primero.monthValue)} · ${io.github.ruddy2003.vestigium.ui.Estilo.numeral(primero.year)}", style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
                Text("// ${Fechas.mesTitulo(mes).lowercase()}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            OutlinedButton(onClick = { mes = Fechas.mesDe(Fechas.iso(primero.plusMonths(1))) }, shape = RoundedCornerShape(4.dp)) { Text("›", fontSize = 18.sp) }
        }

        Row(Modifier.fillMaxWidth().padding(top = 14.dp)) {
            io.github.ruddy2003.vestigium.ui.Estilo.semana.forEach { d -> Text(d, Modifier.weight(1f), style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        val desfase = primero.dayOfWeek.value - 1
        val celdas = List(desfase) { null } + dias
        celdas.chunked(7).forEach { semana ->
            Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                for (i in 0 until 7) {
                    val f = semana.getOrNull(i)
                    if (f == null) { Spacer(Modifier.weight(1f)); continue }
                    val v = valores[f]
                    val t = if (v == null) null else if (hi > lo) ((v - lo) / (hi - lo)).toFloat() else 0.5f
                    val fondo = when {
                        t == null -> MaterialTheme.colorScheme.surface
                        capa.divergente -> Tonos.divergente(t, oscuro)
                        else -> Tonos.secuencial(t, oscuro)
                    }
                    Celda(Modifier.weight(1f), f, fondo, f == hoy, f > hoy, verFotos, avisos = f in deAvisos) { ir(f) }
                }
            }
        }

        Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(if (capa.divergente) capa.texto(lo) else "0", style = MaterialTheme.typography.labelSmall)
            Row(Modifier.weight(1f).padding(horizontal = 8.dp).height(8.dp)) {
                for (k in 0..10) Box(Modifier.weight(1f).height(8.dp).background(if (capa.divergente) Tonos.divergente(k / 10f, oscuro) else Tonos.secuencial(k / 10f, oscuro)))
            }
            Text(capa.texto(hi), style = MaterialTheme.typography.labelSmall)
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Ficha("▣ fotos", verFotos) { verFotos = !verFotos }
            todas.forEach { c -> Ficha(c.nombre, c.id == capaId) { capaId = c.id } }
        }
        if (deAvisos.isNotEmpty()) Ayuda("Hueco = avisos: día sin ánimo en el diario; el color del borde es la media de sus registros.", Modifier.padding(top = 8.dp))
        Ayuda("▪ diario escrito · • momentos · ✦ hito · sello: día sellado (ánimo y diario) · KAL, NON, ID: calendas, nonas e idus del calendario romano.", Modifier.padding(top = 8.dp))

        Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BotonSecundario("hoy") { ir(hoy) }
            BotonSecundario("ir a una fecha…") {
                elegirFecha(ctx, hoy) { ir(it) }
            }
        }

        Seccion("Este mes") {
            Tarjeta {
                // Las mismas definiciones de los reportes (Periodo): día con diario = nota o valencia; gasto por día lógico.
                val conDiario = io.github.ruddy2003.vestigium.ciencia.Periodo.diasConDiario(dias)
                val transcurridos = dias.count { it <= hoy }
                val animos = dias.mapNotNull { animosMes[it] }
                val vals = animos.map { it.valor }
                val nAvisos = animos.count { it.deAvisos }
                Clave("dias", "$conDiario de $transcurridos con diario")
                if (vals.isNotEmpty()) Clave("animus", "%.2f de media · ${porNumero(vals.size, "1 día", "${vals.size} días")}".format(vals.average()) + (if (nAvisos > 0) " ($nAvisos de avisos)" else ""))
                val mejor = dias.filter { Repo.dias[it]?.valencia != null }.maxByOrNull { Repo.dias[it]!!.valencia!! }
                mejor?.let { Clave("optimus", Fechas.corto(it) + " · " + Repo.dias[it]?.valencia) }
                val mom = Repo.momentos.count { it.fecha.startsWith(mes) && it.tipo != "muestreo" && !it.privado }
                Clave("momenta", "$mom")
                val gasto = io.github.ruddy2003.vestigium.ciencia.Periodo.gastoEn(dias)
                if (gasto > 0) Clave("svmptvs", "$%,.0f".format(gasto))
                // Las fechas señaladas del mes (con los hitos de antes), en el formato de siempre: «✈ Viaje a la costa».
                val senaladas = dias.flatMap { io.github.ruddy2003.vestigium.data.Senaladas.etiquetas(Repo.dias[it]) }
                if (senaladas.isNotEmpty()) Clave("memorabilia", senaladas.distinct().take(8).joinToString(", "))
                val esc = Repo.ascensos.count { it.fecha.startsWith(mes) }
                if (esc > 0) Clave("ascensvs", "${porNumero(esc, "1 sesión", "$esc sesiones")}")
            }
        }
    }
}

/**
 * La forma de la celda en cada tema. Las esquinas que se cortan o redondean mucho no tocan la de arriba a la izquierda,
 * donde va el número.
 */
private fun formaCelda(tema: TemaId): Shape = when (tema) {
    TemaId.ROMANO -> RoundedCornerShape(1.dp)
    TemaId.URBE -> RoundedCornerShape(topStart = 1.dp, topEnd = 7.dp, bottomEnd = 2.dp, bottomStart = 2.dp)
    TemaId.CIBER -> RectangleShape
    TemaId.NEON -> RoundedCornerShape(8.dp)
    TemaId.HELENO -> RoundedCornerShape(2.dp)
    TemaId.EGIPTO -> RoundedCornerShape(topStart = 2.dp, topEnd = 9.dp, bottomEnd = 2.dp, bottomStart = 2.dp)
    TemaId.MEDIEVAL -> RoundedCornerShape(topStart = 1.dp, topEnd = 1.dp, bottomEnd = 7.dp, bottomStart = 1.dp)
    TemaId.TEMPLARIO -> CutCornerShape(topStart = 0.dp, topEnd = 0.dp, bottomEnd = 5.dp, bottomStart = 5.dp)
    TemaId.DISTOPIA -> RectangleShape
    // La ciudad: la copia de foto de esquinas apenas redondas. El cartel: el marco de arco (arriba redondo, abajo casi recto).
    TemaId.PSICODELIA -> if (io.github.ruddy2003.vestigium.ui.EstadoTema.caraDe(tema) == io.github.ruddy2003.vestigium.ui.Cara.BASE) RoundedCornerShape(5.dp) else RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp, bottomEnd = 2.dp, bottomStart = 2.dp)
    TemaId.NOUVEAU -> RoundedCornerShape(topStart = 2.dp, topEnd = 14.dp, bottomEnd = 5.dp, bottomStart = 5.dp)   // la hoja del almanaque, como un cartel de esquina redonda
    TemaId.GALIA -> RoundedCornerShape(topStart = 2.dp, topEnd = 5.dp, bottomEnd = 5.dp, bottomStart = 5.dp)   // la tablilla de roble, de esquinas gastadas
    TemaId.ARCONTES -> RoundedCornerShape(topStart = 3.dp, topEnd = 12.dp, bottomEnd = 3.dp, bottomStart = 6.dp)   // un sillar de caliza, gastado
    TemaId.FRENTE -> RoundedCornerShape(topStart = 2.dp, topEnd = 10.dp, bottomEnd = 10.dp, bottomStart = 2.dp)   // la tecla curva de la consola
    TemaId.REFUGIO -> RoundedCornerShape(7.dp)
    TemaId.ORDEN -> CutCornerShape(topEnd = 8.dp)
    TemaId.VAPOR -> RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomEnd = 2.dp, bottomStart = 2.dp)
    TemaId.LABORATORIO -> RoundedCornerShape(5.dp)
    TemaId.COLONOS -> RoundedCornerShape(2.dp)
    TemaId.NAPOLEON -> CutCornerShape(2.dp)
    TemaId.DECO -> CutCornerShape(5.dp)   // la placa de ascensor de esquinas cortadas
    TemaId.BOTANICO -> RoundedCornerShape(topStart = 9.dp, topEnd = 1.dp, bottomEnd = 9.dp, bottomStart = 1.dp)
    TemaId.RUINAS -> CutCornerShape(topStart = 0.dp, topEnd = 6.dp, bottomEnd = 0.dp, bottomStart = 2.dp)   // baldosa desportillada
    TemaId.NAVIDAD -> RoundedCornerShape(4.dp)
    TemaId.SEDA -> RectangleShape
    TemaId.EDO -> CutCornerShape(bottomEnd = 3.dp)
    TemaId.GOTICO -> RectangleShape
    TemaId.ARCANO -> CutCornerShape(topEnd = 4.dp)
    TemaId.ESPACIO -> RoundedCornerShape(3.dp)
    TemaId.ABISMO -> RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp, bottomStart = 9.dp, bottomEnd = 9.dp)
    TemaId.ANDALUS -> RectangleShape
    TemaId.MESO -> RoundedCornerShape(6.dp)          // el bloque de un glifo
    TemaId.MONGOL -> RoundedCornerShape(8.dp)
    TemaId.RENACIMIENTO -> RectangleShape
    TemaId.PIRATA -> CutCornerShape(topStart = 5.dp, bottomEnd = 5.dp)
    TemaId.URSS -> RectangleShape
    TemaId.REVOLUCION -> RoundedCornerShape(1.dp)
    TemaId.ANTIGUAS -> CutCornerShape(4.dp)
    TemaId.CUEVA -> RoundedCornerShape(topStart = 7.dp, topEnd = 3.dp, bottomEnd = 8.dp, bottomStart = 4.dp)   // un canto de río
    TemaId.BASICO -> RoundedCornerShape(6.dp)
}

/**
 * El marco de la celda en cada tema, encima del color de la capa: tesela, píxel de fósforo, entablamento, folio con rúbrica,
 * expediente, mampara, ficha perforada, papel milimétrico, retazo cosido, placa, hoja de herbario, nieve, celosía, vidriera,
 * mira, alicatado, fieltro, trazo de construcción, cartel, franja tricolor y losa. [hoy] lo marca más fuerte; [sellado]
 * (ánimo y diario del día, como en la hoja de la noche) pone el sello del día a la derecha, con la figura del tema impresa.
 * Todo va pegado al borde o en el hueco de la derecha, para no tapar el número ni las marcas.
 */
private fun DrawScope.marcoCelda(tema: TemaId, fecha: String, forma: Shape, hoy: Boolean, sellado: Boolean, linea: Color, acento: Color, oro: Color, sobre: Color) {
    val s = density
    val w = size.width; val h = size.height
    val borde = forma.createOutline(size, layoutDirection, this)
    // La celda va recortada con su forma: del trazo solo se ve la mitad de adentro.
    fun contorno(color: Color, grosor: Float) = drawOutline(borde, color, style = Stroke(grosor * s * 2))
    val pc = Offset(w - 7f * s, h * 0.55f)
    fun sello(base: Color) {
        drawCircle(base, 5.2f * s, pc)
        drawCircle(sobre.copy(alpha = 0.5f), 4.3f * s, pc, style = Stroke(0.6f * s))
        figuraTema(tema, sobre, pc, 3.2f * s, base)
    }
    when (tema) {
        // Tesela: el borde de teselas de un mosaico; hoy, alternando pórfido y oro.
        TemaId.ROMANO -> {
            val lado = (if (hoy) 2.6f else 2.2f) * s; val paso = lado + 1.1f * s
            var i = 0; var x = 0f
            while (x < w) { val col = if (!hoy) linea else if (i % 2 == 0) acento else oro; drawRect(col, Offset(x, 0f), Size(lado, lado)); drawRect(col, Offset(x, h - lado), Size(lado, lado)); x += paso; i++ }
            var y = paso
            while (y < h - lado) { val col = if (!hoy) linea else if (i % 2 == 0) acento else oro; drawRect(col, Offset(0f, y), Size(lado, lado)); drawRect(col, Offset(w - lado, y), Size(lado, lado)); y += paso; i++ }
            if (sellado) sello(acento)
        }
        // Una ventana de la ciudad: el alféizar abajo y la cornisa arriba; hoy, con las persianas abiertas a los lados.
        TemaId.URBE -> {
            contorno(linea, if (hoy) 0.9f else 0.6f)
            drawRect(if (hoy) oro else linea, Offset(0f, h - 2.4f * s), Size(w, 2.4f * s))
            drawRect(linea, Offset(0f, 0f), Size(w, 1.4f * s))
            if (hoy) listOf(0f, w - 2.6f * s).forEach { x ->
                drawRect(acento, Offset(x, 2 * s), Size(2.6f * s, h - 5 * s))
                var y = 4 * s; while (y < h - 4 * s) { drawLine(sobre.copy(alpha = 0.4f), Offset(x, y), Offset(x + 2.6f * s, y), 0.5f * s); y += maxOf(2.4f * s, 1f) }
            }
            if (sellado) sello(acento)
        }
        // Píxel de fósforo: líneas de barrido; hoy, el borde encendido con su halo y el cursor bajo el número.
        TemaId.CIBER -> {
            var y = 2f * s
            while (y < h) { drawLine(Color.Black.copy(alpha = 0.14f), Offset(0f, y), Offset(w, y), 0.6f * s); y += 2.6f * s }
            if (hoy) { contorno(acento.copy(alpha = 0.35f), 3f); contorno(acento, 1.2f); drawRect(acento, Offset(4f * s, 20f * s), Size(6f * s, 1.6f * s)) } else contorno(linea, 0.6f)
            if (sellado) sello(acento)
        }
        // Un letrerito por día: el tubo apagado y, hoy, encendido con su halo y un punto verde de «abierto».
        TemaId.NEON -> {
            if (hoy) { contorno(acento.copy(alpha = 0.3f), 3.4f); contorno(acento, 1.1f); drawCircle(Color(0xFF8CFF5A), 1.4f * s, Offset(5f * s, 5f * s)) } else contorno(linea, 0.7f)
            if (sellado) sello(acento)
        }
        // Entablamento: doble filete arriba y abajo; hoy, un frontón de oro.
        TemaId.HELENO -> {
            val col = if (hoy) acento else linea; val g = (if (hoy) 1.2f else 0.7f) * s
            drawLine(col, Offset(0f, g / 2), Offset(w, g / 2), g); drawLine(col, Offset(0f, 2.2f * s), Offset(w, 2.2f * s), g * 0.6f)
            drawLine(col, Offset(0f, h - g / 2), Offset(w, h - g / 2), g); drawLine(col, Offset(0f, h - 2.2f * s), Offset(w, h - 2.2f * s), g * 0.6f)
            drawLine(col.copy(alpha = 0.5f), Offset(0.4f * s, 0f), Offset(0.4f * s, h), 0.6f * s); drawLine(col.copy(alpha = 0.5f), Offset(w - 0.4f * s, 0f), Offset(w - 0.4f * s, h), 0.6f * s)
            if (hoy) drawPath(Path().apply { moveTo(w / 2 - 6f * s, 3.2f * s); lineTo(w / 2 + 6f * s, 3.2f * s); lineTo(w / 2, 0f); close() }, oro)
            if (sellado) sello(oro)
        }
        // La cenefa de rectángulos al pie; hoy, la cenefa también arriba, en colores, y el disco del sol en la esquina.
        TemaId.EGIPTO -> {
            val lado = 2.2f * s; val paso = lado + 1f * s
            var x = 0f; var i = 0
            while (x < w) {
                val col = if (!hoy) linea else if (i % 2 == 0) acento else oro
                drawRect(col, Offset(x, h - lado * 0.8f), Size(lado, lado * 0.8f))
                if (hoy) drawRect(col, Offset(x, 0f), Size(lado, lado * 0.8f))
                x += maxOf(paso, 1f); i++
            }
            if (hoy) drawCircle(oro, 2.6f * s, Offset(w - 5f * s, 6f * s))
            if (sellado) sello(oro)
        }
        // Folio: la rúbrica roja al margen y la esquina gastada; el día sellado lleva lacre.
        TemaId.MEDIEVAL -> {
            drawRect((if (hoy) acento else Color(0xFFA3312F)).copy(alpha = 0.85f), Offset.Zero, Size((if (hoy) 2.6f else 1.8f) * s, h))
            contorno(if (hoy) oro else linea, if (hoy) 1.4f else 0.5f)
            drawPath(Path().apply { moveTo(w - 6f * s, h); lineTo(w, h - 6f * s); lineTo(w - 6f * s, h - 6f * s); close() }, linea.copy(alpha = 0.35f))
            if (sellado) {
                val lacre = Color(0xFF9E2A22)
                drawPath(figOndulado(pc, 5.6f * s, 7, 0.14f), lacre)
                figuraTema(tema, Color(0xFFE9C9A0), pc, 3.2f * s, lacre)
            }
        }
        // Sillar: el borde de acero arriba (hoy, rojo y más grueso); la jornada sellada lleva el escudo de la casa.
        TemaId.TEMPLARIO -> {
            drawRect((if (hoy) acento else linea).copy(alpha = 0.85f), Offset.Zero, Size(w, (if (hoy) 2.6f else 1.4f) * s))
            contorno(if (hoy) acento else linea, if (hoy) 1.2f else 0.5f)
            if (sellado) figuraTema(tema, Color(0xFFF4EFE2), pc, 5f * s, Color(0xFFB0191F))
        }
        // Expediente: borde de ficha y pestaña; el día sellado lleva un timbre de goma torcido.
        TemaId.DISTOPIA -> {
            contorno(if (hoy) acento else linea, if (hoy) 1.6f else 0.9f)
            drawRect(if (hoy) acento else linea, Offset(w * 0.55f, 0f), Size(w * 0.45f, 2.6f * s))
            if (sellado) rotate(-14f, pc) {
                val tinta = Color(0xFFB3261E)
                drawRect(tinta, Offset(pc.x - 5.5f * s, pc.y - 3.6f * s), Size(11f * s, 7.2f * s), style = Stroke(s))
                figuraTema(tema, tinta, pc, 2.6f * s, Color.White)
            }
        }
        // Cada día es un disco (recurso): a la derecha asoman los surcos del vinilo alrededor de su etiqueta, de las tintas que le
        // tocan por su número de disco (`Psicodelia.disco`). La ciudad: la etiqueta naranja quemado, verde botella u ocre, y hoy
        // el brazo del tocadiscos baja sobre el surco; el día sellado lleva en la etiqueta el agujero y su renglón. El cartel: la
        // etiqueta en magenta o ultramar con su corona de rayos, y el día sellado, el disco hecho sol entero.
        TemaId.PSICODELIA -> {
            contorno(if (hoy) acento else linea, if (hoy) 1.4f else 0.6f)
            val dia = runCatching { io.github.ruddy2003.vestigium.data.Fechas.parse(fecha) }.getOrNull()
            val n = dia?.let { io.github.ruddy2003.vestigium.ui.Psicodelia.disco(it) } ?: 1
            val ciudad = io.github.ruddy2003.vestigium.ui.EstadoTema.caraDe(tema) == io.github.ruddy2003.vestigium.ui.Cara.BASE
            val etiqueta = if (ciudad) listOf(Color(0xFF9C4219), Color(0xFF3D5838), Color(0xFFA77A2A))[n % 3]
                else listOf(io.github.ruddy2003.vestigium.ui.TrazosTinta.tinta(io.github.ruddy2003.vestigium.ui.TrazosTinta.Tinta.MAGENTA, false, 0f),
                    io.github.ruddy2003.vestigium.ui.TrazosTinta.tinta(io.github.ruddy2003.vestigium.ui.TrazosTinta.Tinta.ULTRAMAR, false, 0f))[n % 2]
            val c0 = Offset(w - 7.5f * s, h * 0.56f)
            for (k in 1..4) drawCircle(linea.copy(alpha = if (hoy) 0.5f else 0.32f), (4.8f + k * 2.3f) * s, c0, style = Stroke(0.4f * s))
            if (ciudad) {
                if (hoy) drawArc(acento.copy(alpha = 0.45f), 200f, 50f, false, Offset(c0.x - 11f * s, c0.y - 11f * s), Size(22f * s, 22f * s), style = Stroke(1.2f * s))
                drawCircle(etiqueta, 4.2f * s, c0)
                if (sellado) drawLine(sobre.copy(alpha = 0.8f), Offset(c0.x - 2.4f * s, c0.y - 1.6f * s), Offset(c0.x + 2.4f * s, c0.y - 1.6f * s), 0.6f * s)
                drawCircle(sobre, 0.6f * s, c0)
                if (hoy) {
                    // El brazo del tocadiscos, desde la esquina de arriba, con la cápsula sobre el surco.
                    val eje = Offset(w - 2.2f * s, 2.8f * s)
                    val punta = Offset(c0.x - 3.5f * s, c0.y - 8.5f * s)
                    drawCircle(oro, 1.4f * s, eje)
                    drawLine(oro, eje, punta, 0.8f * s)
                    drawRect(oro, Offset(punta.x - 1.4f * s, punta.y - 0.6f * s), Size(2.6f * s, 1.8f * s))
                }
            } else {
                if (hoy || sellado) drawPath(io.github.ruddy2003.vestigium.ui.PiezasPsicodelia.cunas(c0, 4.4f * s, (if (sellado) 9.5f else 7.5f) * s, 12, 0.5f, 0.12f, 0f), if (hoy) acento else etiqueta.copy(alpha = 0.8f))
                drawCircle(etiqueta, 4.2f * s, c0)
                drawCircle(sobre, 0.6f * s, c0)
            }
        }
        // La hoja del almanaque de flores: la fila de agujeros por donde se arranca del taco, arriba, y a la derecha la flor del día
        // (la de La Tour que le toca, con tantos pétalos y el color que le da su nombre: recurso de dibujo). Hoy, el borde en
        // acento y un látigo de oro bajo los agujeros; el día sellado lleva el medallón esmaltado en lugar de la flor.
        TemaId.NOUVEAU -> {
            contorno(if (hoy) acento else linea, if (hoy) 1.3f else 0.6f)
            var x = 2.2f * s
            while (x < w - 2 * s) { drawCircle((if (hoy) acento else linea).copy(alpha = 0.55f), 0.5f * s, Offset(x, 1.3f * s)); x += 2.4f * s }
            if (hoy) {
                val l = Offset(w - 12f * s, 3.4f * s)
                drawPath(Path().apply { moveTo(l.x - 5f * s, l.y); cubicTo(l.x - 1f * s, l.y - 1.2f * s, l.x + 3f * s, l.y + 1.6f * s, l.x + 6f * s, l.y + 0.6f * s); cubicTo(l.x + 8f * s, l.y, l.x + 7.5f * s, l.y + 2.6f * s, l.x + 6.2f * s, l.y + 2.2f * s) },
                    oro, style = Stroke(0.7f * s))
            }
            if (sellado) sello(acento)
            else {
                val dia = runCatching { io.github.ruddy2003.vestigium.data.Fechas.parse(fecha) }.getOrNull()
                if (dia != null) {
                    val flor = io.github.ruddy2003.vestigium.ui.Nouveau.flor(dia)
                    val k = Math.floorMod(flor.nombre.hashCode(), 12)
                    val color = listOf(io.github.ruddy2003.vestigium.ui.TrazosNouveau.IRIS, io.github.ruddy2003.vestigium.ui.TrazosNouveau.MALVA,
                        io.github.ruddy2003.vestigium.ui.TrazosNouveau.VIDRIO_AMBAR, io.github.ruddy2003.vestigium.ui.TrazosNouveau.ORO_BRILLO)[k % 4]
                    val hoja = io.github.ruddy2003.vestigium.ui.TrazosNouveau.TALLO_SOMBRA
                    val pie = Offset(w - 6f * s, h - 3f * s)
                    val cima = Offset(w - 7f * s, h * 0.42f)
                    drawLine(hoja, pie, cima, 0.6f * s)
                    drawPath(io.github.ruddy2003.vestigium.ui.TrazosNouveau.hojaLanza(Offset(pie.x - 0.4f * s, pie.y - 3f * s), Offset(pie.x - 4f * s, pie.y - 7f * s), 1.4f * s, 0.2f), hoja)
                    val petalos = 3 + k % 3
                    for (j in 0 until petalos) {
                        val ang = -kotlin.math.PI / 2 + (j - (petalos - 1) / 2f) * 0.75
                        val punta = Offset(cima.x + (3.6f * s * kotlin.math.cos(ang)).toFloat(), cima.y + (3.6f * s * kotlin.math.sin(ang)).toFloat())
                        drawPath(io.github.ruddy2003.vestigium.ui.TrazosNouveau.petalo(cima, punta, 2.6f * s), color)
                    }
                    drawCircle(androidx.compose.ui.graphics.lerp(color, Color.Black, 0.35f), 0.7f * s, cima)
                }
            }
        }
        // Una tablilla: el marco de roble y, por dentro, el filo de la cera; hoy, el marco se dora y lleva arriba a la derecha las
        // muescas de la noche. El día sellado lleva el sello de barro con el caballo de las monedas.
        TemaId.GALIA -> {
            val g = (if (hoy) 2.4f else 1.8f) * s
            contorno(if (hoy) oro else linea, if (hoy) 1.4f else 0.9f)
            drawRect((if (hoy) oro else linea).copy(alpha = 0.4f), Offset(g, g), Size(w - 2 * g, h - 2 * g), style = Stroke(0.6f * s))
            if (hoy) for (k in 0 until 3) drawLine(oro, Offset(w - (4.5f + k * 1.7f) * s, 2.6f * s), Offset(w - (4.5f + k * 1.7f) * s, 6.6f * s), 0.7f * s)
            if (sellado) {
                val barro = Color(0xFFA4704A)
                drawPath(figOndulado(pc, 5.4f * s, 9, 0.1f), barro)
                drawCircle(Color.Black.copy(alpha = 0.25f), 5.4f * s, pc, style = Stroke(0.5f * s))
                caballoGalia(pc, 3.7f * s, Color(0xFF5E3519))
            }
        }
        // Un sillar de caliza: el borde fino y tres marcas del cincel abajo; hoy, la luz de la lámpara entra por la esquina y
        // una grieta fina de luz cruza el canto. El día sellado lleva la bula de barro con la figura del tema.
        TemaId.ARCONTES -> {
            contorno(if (hoy) acento else linea, if (hoy) 1.3f else 0.6f)
            for (k in 0 until 3) drawLine(linea.copy(alpha = 0.6f), Offset((3f + k * 1.6f) * s, h - 2f * s), Offset((4.4f + k * 1.6f) * s, h - 5.5f * s), 0.5f * s)
            if (hoy) {
                drawCircle(Brush.radialGradient(listOf(Color(0xFFFFD98A).copy(alpha = 0.45f), Color.Transparent), Offset(w, 0f), w * 0.55f), w * 0.55f, Offset(w, 0f))
                with(io.github.ruddy2003.vestigium.ui.TrazosArcontes) { grieta(Offset(w - 3f * s, 1.5f * s), Offset(w - 5.5f * s, 9f * s), 0.45f * s, 0.9f, 11) }
            }
            if (sellado) {
                val barro = Color(0xFFB9774A)
                drawPath(figOndulado(pc, 5.4f * s, 9, 0.08f), barro)
                drawCircle(Color.Black.copy(alpha = 0.25f), 5.4f * s, pc, style = Stroke(0.5f * s))
                figuraTema(tema, Color(0xFF5E3519), pc, 3.2f * s, barro)
            }
        }
        // Tecla de consola: el piloto apagado arriba a la derecha y la placa grabada al pie; hoy, el piloto ámbar encendido con
        // su halo. El día sellado lleva una pantallita de radar con su barrido y un eco.
        TemaId.FRENTE -> {
            if (hoy) { contorno(acento.copy(alpha = 0.3f), 2.6f); contorno(acento, 1.2f) } else contorno(linea, 0.7f)
            drawLine(linea.copy(alpha = 0.45f), Offset(3f * s, h - 2.6f * s), Offset(w * 0.6f, h - 2.6f * s), 0.6f * s)
            val piloto = Offset(w - 5f * s, 5f * s)
            if (hoy) { drawCircle(Color(0xFFF2A33A).copy(alpha = 0.3f), 3.4f * s, piloto); drawCircle(Color(0xFFF2A33A), 1.6f * s, piloto) }
            else drawCircle(linea.copy(alpha = 0.5f), 1.3f * s, piloto, style = Stroke(0.5f * s))
            if (sellado) {
                val verde = Color(0xFF9FD8A8)
                drawCircle(Color(0xFF0F1A16), 5.2f * s, pc)
                drawCircle(verde.copy(alpha = 0.7f), 4.6f * s, pc, style = Stroke(0.5f * s))
                drawCircle(verde.copy(alpha = 0.35f), 2.4f * s, pc, style = Stroke(0.4f * s))
                drawLine(verde, pc, pc + Offset(3.3f * s, -3.3f * s), 0.6f * s)
                drawCircle(verde, 0.8f * s, pc + Offset(-1.8f * s, 1.4f * s))
            }
        }
        // Mampara del refugio: esquinas redondas y remaches; hoy, el fósforo encendido.
        TemaId.REFUGIO -> {
            if (hoy) { contorno(acento.copy(alpha = 0.3f), 3f); contorno(acento, 1.2f) } else contorno(linea, 0.8f)
            drawCircle(if (hoy) acento else linea, 0.9f * s, Offset(w / 2, 1.8f * s)); drawCircle(if (hoy) acento else linea, 0.9f * s, Offset(w / 2, h - 1.8f * s))
            if (sellado) sello(acento)
        }
        // Ficha perforada: la esquina cortada y las perforaciones; hoy, de latón.
        TemaId.ORDEN -> {
            contorno(if (hoy) oro else linea, if (hoy) 1.3f else 0.8f)
            if (hoy) drawLine(oro, Offset(w - 10.5f * s, 0f), Offset(w, 10.5f * s), s)
            for (k in 0 until 3) drawRect(linea.copy(alpha = 0.7f), Offset(w - 3.4f * s, h * 0.22f + k * 3.2f * s), Size(1.4f * s, 2.2f * s))
            if (sellado) sello(acento)
        }
        // Una casilla de horario: dos remaches abajo; hoy, la esferita de un manómetro arriba a la derecha.
        TemaId.VAPOR -> {
            contorno(if (hoy) oro else linea, if (hoy) 1.3f else 0.8f)
            listOf(3.5f * s, w - 3.5f * s).forEach { x -> drawCircle(linea.copy(alpha = 0.8f), 1f * s, Offset(x, h - 3.5f * s)) }
            if (hoy) { val o = Offset(w - 6 * s, 6 * s); drawCircle(oro, 3.4f * s, o, style = Stroke(0.9f * s)); drawLine(oro, o, o + Offset(2 * s, -1.6f * s), 0.9f * s) }
            if (sellado) sello(acento)
        }
        // Papel milimétrico; hoy, las marcas de la mira en los cuatro lados.
        TemaId.LABORATORIO -> {
            val rejilla = linea.copy(alpha = 0.16f)
            var x = 5f * s; while (x < w) { drawLine(rejilla, Offset(x, 0f), Offset(x, h), 0.5f * s); x += 5f * s }
            var y = 5f * s; while (y < h) { drawLine(rejilla, Offset(0f, y), Offset(w, y), 0.5f * s); y += 5f * s }
            contorno(if (hoy) acento else linea, if (hoy) 1.2f else 0.6f)
            if (hoy) {
                drawLine(acento, Offset(w / 2, 0f), Offset(w / 2, 2.6f * s), s); drawLine(acento, Offset(w / 2, h), Offset(w / 2, h - 2.6f * s), s)
                drawLine(acento, Offset(0f, h * 0.4f), Offset(2.6f * s, h * 0.4f), s); drawLine(acento, Offset(w, h * 0.4f), Offset(w - 2.6f * s, h * 0.4f), s)
            }
            if (sellado) sello(oro)
        }
        // Retazo cosido: el pespunte por dentro del borde.
        TemaId.COLONOS -> {
            contorno(if (hoy) acento else linea, if (hoy) 1.2f else 0.5f)
            drawRoundRect((if (hoy) acento else linea).copy(alpha = 0.8f), Offset(1.6f * s, 1.6f * s), Size(w - 3.2f * s, h - 3.2f * s), CornerRadius(1.5f * s),
                style = Stroke(0.6f * s, pathEffect = PathEffect.dashPathEffect(floatArrayOf(1.8f * s, 1.4f * s))))
            if (sellado) sello(acento)
        }
        // Placa imperial: filete de oro por dentro con sus rosetas en las esquinas.
        TemaId.NAPOLEON -> {
            contorno(if (hoy) acento else linea, if (hoy) 1.4f else 0.6f)
            val m = 1.6f * s
            drawRect(oro.copy(alpha = if (hoy) 1f else 0.6f), Offset(m, m), Size(w - 2 * m, h - 2 * m), style = Stroke(0.5f * s))
            listOf(Offset(m, m), Offset(w - m, m), Offset(m, h - m), Offset(w - m, h - m)).forEach { drawCircle(oro, 0.9f * s, it) }
            if (sellado) sello(acento)
        }
        // Placa de esquinas cortadas con tres líneas de velocidad abajo; hoy, además, el abanico de oro arriba.
        TemaId.DECO -> {
            contorno(if (hoy) acento else linea, if (hoy) 1.4f else 0.6f)
            for (k in 0..2) drawLine(oro.copy(alpha = if (hoy) 0.9f else 0.45f), Offset(w * (0.2f + k * 0.08f), h - (2.4f + k * 1.4f) * s), Offset(w * (0.8f - k * 0.08f), h - (2.4f + k * 1.4f) * s), 0.6f * s)
            if (hoy) { val r = 3.5f * s; drawArc(oro, 180f, 180f, true, Offset(w / 2 - r, 1.2f * s), Size(2 * r, 2 * r)) }
            if (sellado) sello(acento)
        }
        // Hoja de herbario: forma de hoja con su nervadura; hoy, clavada con alfiler.
        TemaId.BOTANICO -> {
            contorno(if (hoy) acento else linea, if (hoy) 1.2f else 0.6f)
            drawLine(linea.copy(alpha = 0.22f), Offset(2f * s, h - 2f * s), Offset(w - 2f * s, 2f * s), 0.6f * s)
            if (hoy) { drawLine(Color(0xFF5A4A3A), Offset(w / 2, 0f), Offset(w / 2, 5f * s), 0.7f * s); drawCircle(acento, 1.8f * s, Offset(w / 2, 1.8f * s)) }
            if (sellado) sello(oro)
        }
        TemaId.RUINAS -> {
            contorno(if (hoy) acento else linea, if (hoy) 1.3f else 0.6f)
            // Musgo en la esquina de abajo a la izquierda.
            listOf(Offset(2.5f, -2.5f) to 1.4f, Offset(4.5f, -2f) to 1f, Offset(2f, -4.5f) to 0.9f).forEach { (o, r) -> drawCircle(Color(0xFF4F7A33).copy(alpha = 0.45f), r * s, Offset(o.x * s, h + o.y * s)) }
            // Hoy: la marca de tiza del día, tres palotes y uno que los cruza.
            if (hoy) {
                for (k in 0 until 3) drawLine(acento, Offset((3f + k * 1.6f) * s, 2f * s), Offset((3f + k * 1.6f) * s, 6f * s), 0.6f * s)
                drawLine(acento, Offset(2f * s, 5.5f * s), Offset(8f * s, 2.5f * s), 0.6f * s)
            }
            if (sellado) sello(oro)
        }
        // Nieve sobre el borde de arriba; hoy, el borde de bastón de caramelo.
        TemaId.NAVIDAD -> {
            if (hoy) {
                drawOutline(borde, Color.White, style = Stroke(2.4f * s))
                drawOutline(borde, acento, style = Stroke(2.4f * s, pathEffect = PathEffect.dashPathEffect(floatArrayOf(3f * s, 3f * s))))
            } else contorno(linea, 0.6f)
            var x = 0f; var k = 0
            while (x < w + 2f * s) { drawCircle(Color.White.copy(alpha = 0.85f), (if (k % 2 == 0) 2.2f else 1.6f) * s, Offset(x, 0f)); x += 3.2f * s; k++ }
            if (sellado) sello(acento)
        }
        // Celosía: esquinas en escuadra doble; el día sellado lleva el sello de cinabrio.
        TemaId.SEDA -> {
            contorno(if (hoy) acento else linea, if (hoy) 1.3f else 0.5f)
            val m = 1.4f * s; val l = 6f * s; val l2 = 3.5f * s; val m2 = 2.8f * s
            drawPath(Path().apply {
                moveTo(m, l); lineTo(m, m); lineTo(l, m); moveTo(w - l, m); lineTo(w - m, m); lineTo(w - m, l)
                moveTo(w - m, h - l); lineTo(w - m, h - m); lineTo(w - l, h - m); moveTo(l, h - m); lineTo(m, h - m); lineTo(m, h - l)
                moveTo(w - l2 - m2, m2); lineTo(w - m2, m2); lineTo(w - m2, m2 + l2)
                moveTo(m2, h - m2 - l2); lineTo(m2, h - m2); lineTo(m2 + l2, h - m2)
            }, if (hoy) oro else linea, style = Stroke(0.7f * s))
            if (sellado) {
                val cinabrio = Color(0xFFB8322A); val papel = Color(0xFFF3E3C8)
                drawRect(cinabrio, Offset(pc.x - 4.6f * s, pc.y - 4.6f * s), Size(9.2f * s, 9.2f * s))
                drawRect(papel.copy(alpha = 0.8f), Offset(pc.x - 3.4f * s, pc.y - 3.4f * s), Size(6.8f * s, 6.8f * s), style = Stroke(0.6f * s))
                figuraTema(tema, papel, pc, 2.6f * s, cinabrio)
            }
        }
        // Una estera de tatami: la orilla oscura (heri) arriba y abajo; hoy, un trazo de pincel bermellón; el día sellado,
        // el sello redondo (maru-in) con el mon de cerezo.
        TemaId.EDO -> {
            contorno(linea, 0.5f)
            drawRect(linea.copy(alpha = linea.alpha * 0.8f), Offset(0f, 0f), Size(w, 1.6f * s)); drawRect(linea.copy(alpha = linea.alpha * 0.8f), Offset(0f, h - 1.6f * s), Size(w, 1.6f * s))
            if (hoy) drawPath(Path().apply { moveTo(3 * s, h - 4 * s); quadraticTo(w * 0.5f, h - 6.5f * s, w - 3 * s, h - 4.4f * s); quadraticTo(w * 0.5f, h - 3.2f * s, 3 * s, h - 4 * s); close() }, acento)
            if (sellado) {
                val bermellon = Color(0xFFC9442E); val papel = Color(0xFFF3EDDD)
                drawCircle(bermellon, 5f * s, pc)
                drawCircle(papel.copy(alpha = 0.75f), 4.1f * s, pc, style = Stroke(0.6f * s))
                figuraTema(tema, papel, pc, 3f * s, bermellon)
            }
        }
        // Vidriera: el plomo del borde y la lanceta por dentro; hoy, plomo dorado y una estrella.
        TemaId.GOTICO -> {
            val plomo = Color(0xFF1C1A24).copy(alpha = 0.75f)
            contorno(if (hoy) oro else plomo, if (hoy) 1.6f else 1.1f)
            drawPath(Path().apply {
                moveTo(2.4f * s, h); lineTo(2.4f * s, h * 0.5f); quadraticTo(2.4f * s, h * 0.26f, w / 2, h * 0.2f)
                quadraticTo(w - 2.4f * s, h * 0.26f, w - 2.4f * s, h * 0.5f); lineTo(w - 2.4f * s, h)
            }, plomo.copy(alpha = 0.35f), style = Stroke(0.7f * s))
            if (hoy) drawPath(figEstrella(Offset(w / 2, 3.4f * s), 2.4f * s, 1f * s, 5), oro)
            if (sellado) sello(acento)
        }
        // La ficha del día con la esquina recortada; hoy, rodeada a lápiz dos veces, como quien no quiere olvidarla.
        TemaId.ARCANO -> {
            contorno(linea, 0.9f)
            if (hoy) {
                drawOval(acento.copy(alpha = 0.8f), Offset(1.5f * s, 2f * s), Size(w - 3f * s, h - 3.5f * s), style = Stroke(1.1f * s))
                drawOval(acento.copy(alpha = 0.45f), Offset(2.5f * s, 1f * s), Size(w - 4.5f * s, h - 2.5f * s), style = Stroke(0.7f * s))
            }
            if (sellado) sello(acento)
        }
        // Mira de la pantalla de control: solo las esquinas.
        TemaId.ESPACIO -> {
            val col = if (hoy) acento else linea; val l = 5f * s
            drawPath(Path().apply {
                moveTo(0f, l); lineTo(0f, 0f); lineTo(l, 0f); moveTo(w - l, 0f); lineTo(w, 0f); lineTo(w, l)
                moveTo(w, h - l); lineTo(w, h); lineTo(w - l, h); moveTo(l, h); lineTo(0f, h); lineTo(0f, h - l)
            }, col, style = Stroke((if (hoy) 1.4f else 0.8f) * s * 2))
            if (hoy) contorno(acento.copy(alpha = 0.35f), 0.5f)
            if (sellado) sello(acento)
        }
        // Casillas de casco redondeado abajo; hoy lleva la superficie ondulada arriba y el contorno encendido.
        TemaId.ABISMO -> {
            contorno(if (hoy) acento else linea, if (hoy) 1.2f else 0.6f)
            if (hoy) {
                val ola = Path(); var x = 0f
                ola.moveTo(0f, 3f * s)
                while (x <= w) { ola.lineTo(x, 3f * s + 1.2f * s * kotlin.math.sin(x / (3f * s))); x += maxOf(1.5f * s, 1f) }
                drawPath(ola, acento, style = Stroke(1f * s))
            }
            if (sellado) sello(acento)
        }
        // Alicatado: doble filete y los rombos del lazo arriba y abajo.
        TemaId.ANDALUS -> {
            contorno(if (hoy) oro else linea, if (hoy) 1.3f else 0.6f)
            drawRect(oro.copy(alpha = 0.5f), Offset(1.8f * s, 1.8f * s), Size(w - 3.6f * s, h - 3.6f * s), style = Stroke(0.5f * s))
            listOf(Offset(w / 2, 0f), Offset(w / 2, h)).forEach { drawPath(figPoligono(it, 2.2f * s, 4, -90f), if (hoy) oro else linea) }
            if (sellado) sello(oro)
        }
        // El bloque de glifo con su renglón rojo arriba y, el día de hoy, el borde en cinabrio.
        TemaId.MESO -> {
            contorno(if (hoy) acento else linea, if (hoy) 1.4f else 0.6f)
            drawLine(acento.copy(alpha = if (hoy) 0.8f else 0.35f), Offset(3f * s, 2.6f * s), Offset(w - 3f * s, 2.6f * s), 0.9f * s)
            if (sellado) sello(oro)
        }
        // Fieltro: la franja de cielo arriba y la puntada por dentro.
        TemaId.MONGOL -> {
            drawRect(Brush.verticalGradient(listOf(acento.copy(alpha = if (hoy) 0.55f else 0.25f), Color.Transparent), 0f, 4f * s), Offset.Zero, Size(w, 4f * s))
            contorno(if (hoy) acento else linea, if (hoy) 1.3f else 0.6f)
            drawRoundRect(linea.copy(alpha = 0.5f), Offset(2f * s, 2f * s), Size(w - 4f * s, h - 4f * s), CornerRadius(6f * s),
                style = Stroke(0.5f * s, pathEffect = PathEffect.dashPathEffect(floatArrayOf(0.8f * s, 1.6f * s))))
            if (sellado) sello(oro)
        }
        // Trazo de construcción: diagonales y el círculo inscrito; hoy, en sanguina.
        TemaId.RENACIMIENTO -> {
            val guia = linea.copy(alpha = 0.22f)
            drawLine(guia, Offset.Zero, Offset(w, h), 0.5f * s); drawLine(guia, Offset(w, 0f), Offset(0f, h), 0.5f * s)
            drawCircle(if (hoy) acento.copy(alpha = 0.6f) else guia, minOf(w, h) / 2 - s, center, style = Stroke((if (hoy) 0.8f else 0.5f) * s))
            contorno(if (hoy) acento else linea, if (hoy) 1.2f else 0.5f)
            if (sellado) sello(acento)
        }
        // La casilla de la bitácora: renglón de asiento abajo y, el día de hoy, el doble filete del capitán.
        TemaId.PIRATA -> {
            val guia = linea.copy(alpha = 0.25f)
            drawLine(guia, Offset(w * 0.15f, h - 3 * s), Offset(w * 0.85f, h - 3 * s), 0.6f * s, pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(2 * s, 1.2f * s)))
            contorno(if (hoy) acento else linea, if (hoy) 1.2f else 0.5f)
            if (hoy) drawRect(acento.copy(alpha = 0.5f), Offset(2.5f * s, 2.5f * s), Size(w - 5 * s, h - 5 * s), style = Stroke(0.5f * s))
            if (sellado) sello(acento)
        }
        // Cartel constructivista: barra gruesa abajo y cuña roja en la esquina.
        TemaId.URSS -> {
            contorno(if (hoy) acento else linea, if (hoy) 1.6f else 0.5f)
            drawRect(if (hoy) acento else linea, Offset(0f, h - 2.4f * s), Size(w, 2.4f * s))
            drawPath(Path().apply { moveTo(w - 6f * s, 0f); lineTo(w, 0f); lineTo(w, 6f * s); close() }, acento.copy(alpha = 0.85f))
            if (sellado) sello(acento)
        }
        // La franja tricolor abajo; hoy, también arriba.
        TemaId.REVOLUCION -> {
            contorno(if (hoy) acento else linea, if (hoy) 1.3f else 0.5f)
            val tri = listOf(Color(0xFF1F3A93), Color(0xFFF4F1EA), Color(0xFFC8102E))
            tri.forEachIndexed { i, col -> drawRect(col, Offset(w * i / 3f, h - 1.8f * s), Size(w / 3f, 1.8f * s)) }
            if (hoy) tri.forEachIndexed { i, col -> drawRect(col, Offset(w * i / 3f, 0f), Size(w / 3f, 1.8f * s)) }
            if (sellado) sello(acento)
        }
        // Losa de piedra: chaflanes y bisel; hoy, una runa grabada arriba.
        TemaId.ANTIGUAS -> {
            contorno(if (hoy) acento else linea, if (hoy) 1.3f else 0.7f)
            val m = 1.8f * s; val k = 3.2f * s
            drawPath(Path().apply {
                moveTo(m + k, m); lineTo(w - m - k, m); lineTo(w - m, m + k); lineTo(w - m, h - m - k); lineTo(w - m - k, h - m); lineTo(m + k, h - m)
                lineTo(m, h - m - k); lineTo(m, m + k); close()
            }, Color.White.copy(alpha = 0.18f), style = Stroke(0.6f * s))
            if (hoy) {
                drawLine(acento, Offset(w / 2, 0.6f * s), Offset(w / 2, 4f * s), 0.8f * s)
                drawLine(acento, Offset(w / 2 - 2f * s, 0.6f * s), Offset(w / 2 + 2f * s, 3f * s), 0.8f * s)
                drawLine(acento, Offset(w / 2 + 2f * s, 0.6f * s), Offset(w / 2 - 2f * s, 3f * s), 0.8f * s)
            }
            if (sellado) sello(oro)
        }
        TemaId.CUEVA -> {
            // El canto con su borde; hoy, una mano de ocre arriba; sellado, el sello del día.
            contorno(if (hoy) acento else linea, if (hoy) 1.3f else 0.7f)
            for (k in 0 until 3) drawCircle(linea.copy(alpha = 0.5f), 0.7f * s, Offset(3f * s + k * 2.4f * s, h - 3f * s))
            if (hoy) drawPath(io.github.ruddy2003.vestigium.ui.manoUnida(Offset(w / 2, 4f * s), 2.6f * s), acento)
            if (sellado) sello(oro)
        }
        TemaId.BASICO -> {
            contorno(if (hoy) acento else linea, if (hoy) 1.3f else 0.7f)
            if (sellado) sello(oro)
        }
    }
}

/**
 * Cuántos momentos (sin avisos ni privados) hay cada día, contado una sola vez por versión de la lista: antes cada celda
 * del mes recorría todos los momentos, en cada redibujo.
 */
private object MomentosPorDia {
    private var de: List<io.github.ruddy2003.vestigium.data.Momento>? = null
    private var conteo: Map<String, Int> = emptyMap()
    fun en(fecha: String): Int {
        val l = Repo.momentos
        if (l !== de) { conteo = l.filter { it.tipo != "muestreo" && !it.privado }.groupingBy { it.fecha }.eachCount(); de = l }
        return conteo[fecha] ?: 0
    }
}

/**
 * Un día del calendario: su número, su marca, el diario, las fechas señaladas, los momentos y la foto, sobre el color [fondo];
 * hoy, con el marco del tema. También va en la barra de la semana de Día (`SemanaEnCurso`, 17 nov 2026).
 */
@Composable
internal fun Celda(modifier: Modifier, fecha: String, fondo: Color, hoy: Boolean, futuro: Boolean, verFotos: Boolean, avisos: Boolean = false, onClick: () -> Unit) {
    val d = Repo.dias[fecha]
    // Con «fotos», los días con foto del día la muestran de fondo (las letras van en blanco sobre una sombra).
    val conFoto = verFotos && d?.foto != null
    // [avisos]: el valor del día sale de los avisos, no del diario; la celda va hueca, con el color solo en el borde.
    val relleno = if (avisos) MaterialTheme.colorScheme.surface else fondo
    val tinta = if (conFoto) Color.White else if (avisos) MaterialTheme.colorScheme.onSurface else Tonos.sobre(fondo)
    val nMom = MomentosPorDia.en(fecha)
    val marca = io.github.ruddy2003.vestigium.ui.Estilo.marca(fecha)
    // Sellado: con ánimo y diario, lo mismo que pide la hoja de la noche para «día sellado».
    val sellado = d != null && d.valencia != null && d.nota.isNotBlank()
    val tema = Estilo.tema
    val forma = formaCelda(tema)
    val cs = MaterialTheme.colorScheme
    Box(
        modifier.aspectRatio(0.78f).clip(forma).background(relleno)
            .drawWithContent { drawContent(); if (avisos) { val g = 3.dp.toPx(); drawRect(fondo, Offset(g / 2, g / 2), Size(size.width - g, size.height - g), style = Stroke(g)) }; marcoCelda(tema, fecha, forma, hoy, sellado, cs.outline, cs.primary, cs.tertiary, cs.onPrimary) }
            .clickable(onClick = onClick),
    ) {
        if (conFoto) {
            MiniaturaDe(d, 200, Modifier.matchParentSize())
            Box(Modifier.matchParentSize().background(Color.Black.copy(alpha = 0.28f)))
        }
        Box(Modifier.matchParentSize().padding(3.dp)) {
        Text(fecha.takeLast(2).trimStart('0'), style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp), color = if (futuro) tinta.copy(alpha = 0.4f) else tinta,
            modifier = Modifier.align(Alignment.TopStart))
        if (marca != null) Text(marca, style = MaterialTheme.typography.titleLarge.copy(fontSize = 7.sp, letterSpacing = 0.5.sp), color = tinta.copy(alpha = 0.7f), modifier = Modifier.align(Alignment.TopEnd))
        Row(Modifier.align(Alignment.BottomStart), verticalAlignment = Alignment.CenterVertically) {
            if (d != null && d.nota.isNotBlank()) Box(Modifier.size(5.dp).background(tinta))
            if (io.github.ruddy2003.vestigium.data.Senaladas.de(d).isNotEmpty()) Text("✦", fontSize = 8.sp, color = tinta, modifier = Modifier.padding(start = 2.dp))
            if (nMom > 0) Text("•".repeat(minOf(nMom, 3)), fontSize = 9.sp, color = tinta, modifier = Modifier.padding(start = 2.dp))
        }
        if (d?.foto != null && !conFoto) Box(Modifier.align(Alignment.BottomEnd).size(4.dp).background(MaterialTheme.colorScheme.primary))
        }
    }
}

