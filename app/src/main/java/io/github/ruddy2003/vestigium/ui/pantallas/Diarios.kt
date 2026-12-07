@file:OptIn(ExperimentalLayoutApi::class)

package io.github.ruddy2003.vestigium.ui.pantallas

import io.github.ruddy2003.vestigium.data.porNumero

import io.github.ruddy2003.vestigium.data.privado
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import io.github.ruddy2003.vestigium.ui.BotonPrincipal
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.ruddy2003.vestigium.data.Dia
import io.github.ruddy2003.vestigium.data.Fechas
import io.github.ruddy2003.vestigium.data.Repo
import io.github.ruddy2003.vestigium.data.Texto
import io.github.ruddy2003.vestigium.ui.Ayuda
import io.github.ruddy2003.vestigium.ui.BotonSecundario
import io.github.ruddy2003.vestigium.ui.Estilo
import io.github.ruddy2003.vestigium.ui.Ficha
import io.github.ruddy2003.vestigium.ui.Hoja
import io.github.ruddy2003.vestigium.ui.LibroDiario
import io.github.ruddy2003.vestigium.ui.Nav
import io.github.ruddy2003.vestigium.ui.Seccion
import io.github.ruddy2003.vestigium.ui.Tarjeta
import io.github.ruddy2003.vestigium.ui.Tonos
import io.github.ruddy2003.vestigium.ui.Vacio
import io.github.ruddy2003.vestigium.ui.esOscuro
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/** Minúsculas y sin acentos, para buscar sin importar cómo se escribió. */
private fun normal(s: String) = java.text.Normalizer.normalize(s.lowercase(), java.text.Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "")

/** Exporta en segundo plano y abre el menú para guardar o enviar el archivo. */
@Composable
private fun rememberExportar(): (String, () -> File, String) -> Unit {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    return remember(ctx) {
        { _: String, hacer: () -> File, mime: String ->
            scope.launch {
                val f = runCatching { withContext(Dispatchers.IO) { hacer() } }.getOrNull()
                if (f != null) LibroDiario.compartir(ctx, f, mime)
                else android.widget.Toast.makeText(ctx, "No se pudo generar el archivo.", android.widget.Toast.LENGTH_LONG).show()
            }
            Unit
        }
    }
}

/**
 * Pestaña Diario: todo lo que escribiste en una sola línea de tiempo (entradas, momentos y sueños, por día),
 * con registro rápido arriba, buscador, filtros y exportación.
 */
@Composable
fun PantallaDiario(nav: Nav) {
    val ctx = LocalContext.current
    val discreto = Repo.config.discreto
    var editando by remember { mutableStateOf<io.github.ruddy2003.vestigium.data.Momento?>(null) }
    var escribiendo by remember { mutableStateOf<String?>(null) }
    var busca by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf("todo") }
    var anio by remember { mutableStateOf<String?>(null) }
    var conFoto by remember { mutableStateOf(false) }
    var largas by remember { mutableStateOf(false) }
    var mostrar by remember { mutableIntStateOf(30) }
    val exportar = rememberExportar()
    fun rapido(modo: String, t: String? = null) {
        val i = Intent(ctx, io.github.ruddy2003.vestigium.ui.QuickActivity::class.java).putExtra(io.github.ruddy2003.vestigium.ui.QuickActivity.MODO, modo)
            .putExtra(io.github.ruddy2003.vestigium.ui.QuickActivity.ORIGEN, "app")
        if (t != null) i.putExtra(io.github.ruddy2003.vestigium.ui.QuickActivity.TIPO, t)
        ctx.startActivity(i)
    }
    val visiblesM = remember(Repo.momentos) { Repo.momentos.filter { !it.privado } }
    val porDia = remember(visiblesM) { visiblesM.groupBy { it.fecha } }
    val fechas = remember(Repo.dias, visiblesM) {
        (Repo.dias.values.filter { it.nota.isNotBlank() || it.sueno_texto.isNotBlank() }.map { it.fecha } + visiblesM.map { it.fecha }).distinct().sortedDescending()
    }
    val q = normal(busca.trim())
    // Se recalcula solo si cambian los datos o los filtros (antes, en cada redibujo de la pantalla).
    val visibles = remember(fechas, porDia, Repo.dias, q, tipo, anio, conFoto, largas) { fechas.filter { f ->
        val d = Repo.dias[f]; val ms = porDia[f].orEmpty()
        val tieneEntrada = d?.nota?.isNotBlank() == true; val tieneSueno = d?.sueno_texto?.isNotBlank() == true
        (when (tipo) { "entradas" -> tieneEntrada; "momentos" -> ms.isNotEmpty(); "suenos" -> tieneSueno; else -> true }) &&
            (anio == null || f.startsWith(anio!!)) && (!conFoto || d?.foto != null) && (!largas || Texto.palabras(d?.nota) >= 200) &&
            (q.isBlank() || normal(listOfNotNull(d?.nota, d?.mejor_momento, d?.peor_momento, d?.sueno_texto).joinToString(" ") + " " +
                ms.joinToString(" ") { it.texto + " " + io.github.ruddy2003.vestigium.data.Catalogo.titulo(it, false) + " " + io.github.ruddy2003.vestigium.data.Catalogo.pensamientosDe(it).joinToString(" ") }).contains(q))
    } }
    val entradas = visibles.mapNotNull { Repo.dias[it]?.takeIf { d -> d.nota.isNotBlank() } }
    // Contar las palabras de todo el diario va en otro hilo: con cada autoguardado cambia Repo.dias y se volvía a contar
    // todo en el hilo principal, mientras escribías.
    val diasAhora = Repo.dias
    val palabras by produceState(0, diasAhora) { value = withContext(Dispatchers.Default) { diasAhora.values.sumOf { Texto.palabras(it.nota) } } }

    Hoja("Diario", buscar = { nav.ir("buscar") }, ajustes = { nav.ir("mas") }) {
        // Un solo botón: el ánimo de ahora (sentimientos, pensamiento, con quién) y, desde ahí, una sustancia o un impulso.
        BotonAnimo(Modifier.padding(top = 14.dp)) { rapido(io.github.ruddy2003.vestigium.ui.QuickActivity.M_ANIMO) }
        // El diario de hoy, como objeto del tema: al tocarlo se abre a pantalla completa. La lámpara de la escena, solo si el
        // tema la pide (`lamparaDeEscenaEnTapa`): las tapas que dibujan su propia luz de noche con lado van sin ella.
        val hoy = Fechas.diaLogico()
        Seccion("Hoy", "Se guarda mientras escribes.") {
            val lampara = io.github.ruddy2003.vestigium.ui.biblioteca.disenoBiblioteca(Estilo.tema).lamparaDeEscenaEnTapa
            io.github.ruddy2003.vestigium.ui.Escena(Modifier.fillMaxWidth(), relleno = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 14.dp), luz = lampara) {
                io.github.ruddy2003.vestigium.ui.ObjetoDiario(hoy, Repo.dias[hoy]?.nota.orEmpty()) { escribiendo = hoy }
            }
        }
        // Las cinco bibliotecas, cada una con su objeto: el estante del diario, la libreta de momentos, el estante de sueños de
        // noche, el fichero del Ideario y las cartas. Cada una tiene su puerta para entrar.
        val ultimas = remember(Repo.dias) { LibroDiario.entradas().take(9) }
        Seccion("Biblioteca del diario", Repo.dias.values.count { it.nota.isNotBlank() }.let { n -> porNumero(n, "1 entrada", "$n entradas") } + " · %,d palabras".format(palabras)) {
            if (ultimas.isEmpty()) Vacio("Aquí se irán guardando tus entradas.")
            else io.github.ruddy2003.vestigium.ui.Escena(Modifier.fillMaxWidth()) { io.github.ruddy2003.vestigium.ui.EstanteDiario(ultimas) { f -> Seleccion.entrada = f; nav.ir("entrada") } }
            BotonSecundario("entrar a la biblioteca del diario →", Modifier.fillMaxWidth().padding(top = 10.dp)) { nav.ir("biblioteca_diario") }
        }
        val hojas = remember(Repo.momentos, Repo.consumos) { diasConMomentos() }
        Seccion("Libreta de momentos", if (hojas.isEmpty()) null else "${hojas.size} ${if (hojas.size == 1) "hoja" else "hojas"}, una por día") {
            if (hojas.isEmpty()) Vacio("Se llena con «¿Cómo estás ahora?», una hoja por día.")
            else io.github.ruddy2003.vestigium.ui.Escena(Modifier.fillMaxWidth().padding(top = 4.dp)) {
                LibretaCerrada(hojas.size, hojas.lastOrNull(), Modifier.fillMaxWidth()) { Seleccion.momentos = hojas.first(); nav.ir("hoja_momentos") }
            }
            // «Todos tus registros» se retiró (hallazgo 31): cada renglón de la Libreta se toca para corregirlo.
            BotonSecundario("entrar a la libreta →", Modifier.fillMaxWidth().padding(top = 10.dp)) { nav.ir("biblioteca_momentos") }
        }
        val suenos = remember(Repo.dias) { LibroDiario.suenos().take(9) }
        Seccion("Biblioteca de sueños", if (suenos.isEmpty()) null else "${Repo.dias.values.count { it.sueno_texto.isNotBlank() }} sueños escritos") {
            if (suenos.isEmpty()) Vacio("Tus sueños irán aquí.")
            else io.github.ruddy2003.vestigium.ui.Escena(Modifier.fillMaxWidth(), fondo = false) {
                io.github.ruddy2003.vestigium.ui.CieloNoche(relleno = 0.dp) { io.github.ruddy2003.vestigium.ui.EstanteDiario(suenos, noche = true) { f -> Seleccion.sueno = f; nav.ir("sueno") } }
            }
            BotonSecundario("entrar a la biblioteca de sueños →", Modifier.fillMaxWidth().padding(top = 10.dp)) { nav.ir("biblioteca_suenos") }
        }
        Seccion("Ideario", if (Repo.ideas.isEmpty()) "Lo que aprendiste y pensaste, un cajón por tema." else "${porNumero(Repo.ideas.size, "1 idea", "${Repo.ideas.size} ideas")} · ${io.github.ruddy2003.vestigium.data.Ideario.temas(Repo.ideas).size} temas") {
            if (Repo.ideas.isEmpty()) Vacio("Anota una idea y ponle un tema: cada tema es un cajón del fichero.")
            else io.github.ruddy2003.vestigium.ui.Escena(Modifier.fillMaxWidth(), relleno = androidx.compose.foundation.layout.PaddingValues(10.dp), luz = true) { FicheroIdeas(nav, Repo.ideas, max = 6) }
            Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BotonSecundario("entrar al Ideario →", Modifier.weight(1f)) { nav.ir("biblioteca_ideas") }
                BotonSecundario("＋ idea", Modifier.weight(1f)) { EdicionIdea.abrir(nav, EdicionIdea.nueva()) }
            }
        }
        // Las notas, con su propio mueble (9 nov 2026; antes solo estaban en Más).
        Seccion("Notas", if (Repo.notas.isEmpty()) "Pensamientos, propósitos y recordatorios." else
            "${porNumero(Repo.notas.size, "1 nota", "${Repo.notas.size} notas")} · ${Repo.notas.count { it.fijada }} fijadas") {
            if (Repo.notas.isEmpty()) Vacio("Un pensamiento, un propósito o un recordatorio: van a tu tablero.")
            else io.github.ruddy2003.vestigium.ui.Escena(Modifier.fillMaxWidth(), relleno = androidx.compose.foundation.layout.PaddingValues(10.dp)) { io.github.ruddy2003.vestigium.ui.vida.TableroDeNotas(Repo.notas) { nav.ir("notas") } }
            Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BotonSecundario("entrar a las notas →", Modifier.weight(1f)) { nav.ir("notas") }
                BotonSecundario("＋ nota", Modifier.weight(1f)) { nav.ir("notas") }
            }
        }
        val cartas = remember(Repo.cartas) { Repo.cartas.sortedByDescending { it.escrita }.take(2) }
        Seccion("Cartas", if (Repo.cartas.isEmpty()) "A tu yo del futuro y a otras personas." else "${Repo.cartas.size} ${if (Repo.cartas.size == 1) "carta" else "cartas"}") {
            if (cartas.isNotEmpty()) io.github.ruddy2003.vestigium.ui.Escena(Modifier.fillMaxWidth(), relleno = androidx.compose.foundation.layout.PaddingValues(12.dp), luz = true) { Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                cartas.forEach { c -> io.github.ruddy2003.vestigium.ui.SobreCarta(c, Modifier.weight(1f).height(112.dp)) { nav.ir("cartas") } }
                if (cartas.size == 1) androidx.compose.foundation.layout.Spacer(Modifier.weight(1f))
            } }
            Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BotonSecundario("entrar a las cartas →", Modifier.weight(1f)) { nav.ir("cartas") }
                BotonSecundario("✉ escribir una", Modifier.weight(1f)) { nav.ir("carta_nueva") }
            }
        }
        // La línea de tiempo y la exportación empiezan plegadas, y se vuelven a plegar al cerrar la app o al cambiar de día.
        Seccion("Línea de tiempo", "Día por día, con buscador.", autoPlegar = true) { Column {
        Text("${porNumero(visiblesM.size, "1 registro", "${visiblesM.size} registros")} de ánimo y momentos", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        io.github.ruddy2003.vestigium.ui.biblioteca.CampoTema(busca, { busca = it; mostrar = 30 }, "buscar en tu diario, @personas, #temas", Modifier.padding(top = 8.dp))
        FlowRow(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("todo" to "todo", "entradas" to "entradas", "momentos" to "momentos", "suenos" to "sueños").forEach { (id, n) -> Ficha(n, tipo == id) { tipo = id; mostrar = 30 } }
        }
        FlowRow(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            fechas.map { it.take(4) }.distinct().forEach { a -> Ficha(a, anio == a) { anio = if (anio == a) null else a } }
            Ficha("con foto", conFoto) { conFoto = !conFoto }
            Ficha("largas", largas) { largas = !largas }
        }

        if (fechas.isEmpty()) Vacio("Todavía no hay nada escrito. Registra un momento arriba o escribe el diario de hoy.")
        else if (visibles.isEmpty()) Vacio("Nada coincide con la búsqueda o los filtros.")
        var mesAnterior = ""
        visibles.take(mostrar).forEach { f ->
            val mes = f.take(7)
            if (mes != mesAnterior) {
                mesAnterior = mes
                val rotulo = Estilo.mesConComun(mes.drop(5).toInt(), mes.take(4).toInt())
                Text(rotulo, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 18.dp, bottom = 6.dp))
            }
            TarjetaDiaDiario(f, Repo.dias[f], porDia[f].orEmpty(), tipo, discreto,
                abrirDia = { Seleccion.abrir(nav, f) }, abrirEntrada = { Seleccion.entrada = f; nav.ir("entrada") }, editar = { editando = it })
        }
        if (visibles.size > mostrar) BotonSecundario("ver ${porNumero(minOf(30, visibles.size - mostrar), "1 día", "${minOf(30, visibles.size - mostrar)} días")} más", Modifier.padding(top = 8.dp)) { mostrar += 30 }
        } }

        Seccion("Exportar", porNumero(entradas.size, "La entrada", "Las ${entradas.size} entradas") + " de lo que estás viendo.",
            autoPlegar = true, explica = "El PDF y el HTML llevan el diseño del tema; el de Obsidian es una nota por día con sus datos.") {
            // El libro: un periodo, con portada e índice del tema, una página por día con su foto y sus datos, y el resumen de cada mes.
            var libro by remember { mutableStateOf(false) }
            BotonPrincipal("Libro del diario (PDF)…", Modifier.fillMaxWidth().padding(bottom = 10.dp), habilitado = Repo.dias.isNotEmpty()) { libro = true }
            if (libro) DialogoLibro { libro = false }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                BotonSecundario("PDF", habilitado = entradas.isNotEmpty()) { exportar("pdf", { LibroDiario.pdf(ctx, entradas) }, "application/pdf") }
                BotonSecundario("HTML", habilitado = entradas.isNotEmpty()) { exportar("html", { LibroDiario.html(ctx, entradas) }, "text/html") }
                BotonSecundario("Markdown", habilitado = entradas.isNotEmpty()) { exportar("md", { LibroDiario.markdown(ctx, entradas) }, "text/markdown") }
                BotonSecundario("Obsidian (.zip)", habilitado = entradas.isNotEmpty()) { exportar("zip", { LibroDiario.obsidian(ctx, entradas) }, "application/zip") }
                BotonSecundario("Texto", habilitado = entradas.isNotEmpty()) { exportar("txt", { LibroDiario.texto(ctx, entradas) }, "text/plain") }
            }
        }
    }
    editando?.let { m -> DialogoMomento(m) { editando = null } }
    escribiendo?.let { f -> io.github.ruddy2003.vestigium.ui.EscribirDia(f) { escribiendo = null } }
}

/** El botón grande de la pestaña Diario: abre el selector de ánimo. */
@Composable
fun BotonAnimo(modifier: Modifier = Modifier, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val hoy = Fechas.diaLogico()
    val ultimo = Repo.momentos.filter { it.fecha == hoy && io.github.ruddy2003.vestigium.data.Catalogo.esRegistro(it) }.maxByOrNull { it.ts }
    Surface(onClick = onClick, modifier = modifier.fillMaxWidth().heightIn(min = 76.dp), shape = MaterialTheme.shapes.medium, color = cs.primary) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
            Text("¿Cómo estás ahora?", style = MaterialTheme.typography.titleLarge, color = cs.onPrimary)
            Text(ultimo?.let { "último: ${Fechas.horaDe(it.ts)} · ${io.github.ruddy2003.vestigium.data.Catalogo.titulo(it, Repo.config.discreto)}" }
                ?: "ánimo, sentimientos y lo que tomaste",
                style = MaterialTheme.typography.labelMedium, color = cs.onPrimary.copy(alpha = 0.85f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** Un día en la línea de tiempo: la entrada, el sueño y los momentos, cada cosa tocable. */
@Composable
private fun TarjetaDiaDiario(f: String, d: Dia?, ms: List<io.github.ruddy2003.vestigium.data.Momento>, tipo: String, discreto: Boolean,
                             abrirDia: () -> Unit, abrirEntrada: () -> Unit, editar: (io.github.ruddy2003.vestigium.data.Momento) -> Unit) {
    val cs = MaterialTheme.colorScheme
    val color = Tonos.valencia(d?.valencia?.toDouble(), esOscuro()) ?: cs.outline
    Surface(shape = MaterialTheme.shapes.small, color = cs.surface, border = androidx.compose.foundation.BorderStroke(1.dp, cs.outline),
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            Box(Modifier.width(5.dp).fillMaxHeight().background(color))
            Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Row(Modifier.fillMaxWidth().clickable(onClick = abrirDia), verticalAlignment = Alignment.CenterVertically) {
                    Text(Fechas.titulo(f), style = MaterialTheme.typography.labelLarge, color = cs.primary, modifier = Modifier.weight(1f))
                    Text(listOfNotNull(d?.nota?.takeIf { it.isNotBlank() }?.let { "${porNumero(Texto.palabras(it), "1 palabra", "${Texto.palabras(it)} palabras")}" }, d?.valencia?.let { "$it/7" }).joinToString(" · "),
                        style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                }
                if (tipo != "momentos" && tipo != "suenos" && d != null && d.nota.isNotBlank())
                    io.github.ruddy2003.vestigium.ui.TextoMarcado(d.nota.trim(), style = MaterialTheme.typography.bodyMedium, maxLines = 4, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp).clickable(onClick = abrirEntrada))
                if ((tipo == "todo" || tipo == "suenos") && d != null && d.sueno_texto.isNotBlank())
                    Text("☾ " + d.sueno_texto.trim(), style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                        maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 6.dp))
                if (tipo == "todo" || tipo == "momentos") {
                    ms.sortedBy { it.ts }.take(8).forEach { m ->
                        Row(Modifier.fillMaxWidth().clickable { editar(m) }.padding(top = 5.dp), verticalAlignment = Alignment.Top) {
                            Text(Fechas.horaDe(m.ts), style = MaterialTheme.typography.labelMedium, color = cs.primary, modifier = Modifier.width(46.dp))
                            io.github.ruddy2003.vestigium.ui.TextoMarcado(io.github.ruddy2003.vestigium.data.Catalogo.tituloDetallado(m, discreto) + (m.valencia?.let { " · $it/7" } ?: "") + (m.intensidad?.let { " · $it/5" } ?: "") +
                                io.github.ruddy2003.vestigium.data.Catalogo.detalleMomento(m, discreto).let { if (it.isNotBlank()) " · $it" else "" } +
                                (if (m.texto.isNotBlank()) " — ${m.texto}" else ""), style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    if (ms.size > 8) Text("+${porNumero(ms.size - 8, "1 momento", "${ms.size - 8} momentos")} más", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
                }
            }
        }
    }
}

@Composable
private fun FichaEntrada(d: Dia, abrir: () -> Unit) {
    val color = Tonos.valencia(d.valencia?.toDouble(), esOscuro()) ?: MaterialTheme.colorScheme.outline
    Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp).clickable(onClick = abrir)) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            Box(Modifier.width(5.dp).fillMaxHeight().background(color))
            Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(Fechas.titulo(d.fecha), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                    Text("${porNumero(Texto.palabras(d.nota), "1 palabra", "${Texto.palabras(d.nota)} palabras")}" + (d.valencia?.let { " · $it/7" } ?: ""), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                io.github.ruddy2003.vestigium.ui.TextoMarcado(d.nota.trim(), style = MaterialTheme.typography.bodyMedium, maxLines = 3, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 3.dp))
            }
        }
    }
}

/** Una entrada abierta a pantalla completa, con el diseño del tema: anterior y siguiente, editar, PDF y compartir. */
@Composable
fun PantallaEntrada(nav: Nav) {
    val ctx = LocalContext.current
    val todas = remember(Repo.dias) { LibroDiario.entradas() }
    var fecha by remember { mutableStateOf(Seleccion.entrada ?: todas.firstOrNull()?.fecha ?: Fechas.diaLogico()) }
    var escribiendo by remember { mutableStateOf(false) }
    val d = Repo.dias[fecha]
    val exportar = rememberExportar()
    val i = todas.indexOfFirst { it.fecha == fecha }
    // La lista va de la más reciente a la más antigua: «anterior» en el tiempo es el índice siguiente.
    io.github.ruddy2003.vestigium.ui.LecturaTema(fecha, d, volver = nav.atras,
        anterior = if (i in 0 until todas.size - 1) ({ fecha = todas[i + 1].fecha; Seleccion.entrada = fecha }) else null,
        siguiente = if (i > 0) ({ fecha = todas[i - 1].fecha; Seleccion.entrada = fecha }) else null,
        acciones = listOf(
            "Editar" to { escribiendo = true },
            "PDF de esta entrada" to { if (d != null) exportar("pdf", { LibroDiario.pdf(ctx, listOf(d)) }, "application/pdf") },
            "Compartir texto" to {
                if (d != null) {
                    val t = Fechas.titulo(fecha) + "\n\n" + d.nota.trim()
                    ctx.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, t), "Compartir").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
            },
            "Abrir el día" to { Seleccion.abrir(nav, fecha) },
            // Una copia: el diario queda igual. Se recorta en la idea a lo que valga la pena conservar.
            "Pasar al Ideario" to {
                if (d != null) EdicionIdea.abrir(nav, io.github.ruddy2003.vestigium.data.Ideario.deDiario(d.nota, fecha, Fechas.ahoraIso(), Repo.nuevoId()),
                    contexto = "Del diario del ${Fechas.titulo(fecha).lowercase()}. Deja solo la parte que quieres conservar; el diario no cambia.")
            },
        ),
        pie = { if (d != null && Texto.personas(d.nota).isNotEmpty()) PersonasDelDia(d) })
    if (escribiendo) io.github.ruddy2003.vestigium.ui.EscribirDia(fecha) { escribiendo = false }
}

/**
 * Debajo de una entrada abierta en la Biblioteca (17 nov 2026): «Personas de este día», plegado al empezar, con las mismas
 * fichas que en Hoy ([ChipsPresencia]) para decir cómo estuviste con cada @persona de ESE día (no del de hoy): estuve
 * con, pensé en, mensaje o llamada. Se guarda como en «¿Estuviste o pensaste?»: el día tal cual, con
 * sus presencias, y queda revisado. [abiertoAlEmpezar] lo abre (las capturas).
 */
@Composable
internal fun PersonasDelDia(d: Dia, abiertoAlEmpezar: Boolean = false) {
    var abierto by remember(d.fecha) { mutableStateOf(abiertoAlEmpezar) }
    val n = Texto.personas(d.nota).distinct().size
    Column(Modifier.fillMaxWidth().padding(top = 18.dp)) {
        io.github.ruddy2003.vestigium.ui.comun.BotonTexto(onClick = { abierto = !abierto }, contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)) {
            Text((if (abierto) "− " else "+ ") + "Personas de este día ($n)", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
        if (abierto) {
            ChipsPresencia(d) { nuevo -> Repo.importarDias(listOf(nuevo), sobrescribir = true) }
            Ayuda("Toca un nombre si ese día solo pensaste en esa persona o hablaron por mensaje o por llamada.", Modifier.padding(top = 4.dp))
        }
    }
}

/**
 * Elegir y armar el libro del diario (9 nov 2026): el periodo, el tema (el de ahora o Básico, para imprimir), si lleva las
 * fotos del día y el resumen de cada mes. Más de tres meses salen en tomos, juntos en un .zip.
 */
@Composable
private fun DialogoLibro(cerrar: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val hoy = Fechas.diaLogico()
    val mesPasado = Fechas.iso(Fechas.parse(hoy).withDayOfMonth(1).minusMonths(1))
    val opciones = listOf(
        "este mes" to (hoy.take(7) + "-01" to hoy),
        "mes pasado" to (mesPasado to Fechas.iso(Fechas.parse(mesPasado).plusMonths(1).minusDays(1))),
        "este año" to (hoy.take(4) + "-01-01" to hoy),
        "año pasado" to ((hoy.take(4).toInt() - 1).toString() + "-01-01" to (hoy.take(4).toInt() - 1).toString() + "-12-31"),
        "todo" to ((Repo.dias.keys.minOrNull() ?: hoy) to hoy),
    )
    var desde by remember { mutableStateOf(opciones[0].second.first) }
    var hasta by remember { mutableStateOf(opciones[0].second.second) }
    val basico = io.github.ruddy2003.vestigium.ui.TemaId.entries.firstOrNull { it.id == "basico" }
    var deBasico by remember { mutableStateOf(false) }
    var fotos by remember { mutableStateOf(true) }
    var resumenes by remember { mutableStateOf(true) }
    var trabajando by remember { mutableStateOf(false) }
    var aviso by remember { mutableStateOf<String?>(null) }
    val valido = runCatching { Fechas.parse(desde); Fechas.parse(hasta); desde <= hasta }.getOrDefault(false)
    val n = if (valido) LibroDiario.diasDelLibro(desde, hasta).size else 0
    io.github.ruddy2003.vestigium.ui.Dialogo(onDismissRequest = { if (!trabajando) cerrar() },
        title = { Text("Libro del diario", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState())) {
                Ayuda("Portada, una página por día con su foto y sus datos, y el resumen de cada mes. Nunca lleva lo privado.")
                FlowRow(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    opciones.forEach { (t, r) -> Ficha(t, desde == r.first && hasta == r.second) { desde = r.first; hasta = r.second } }
                }
                Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    io.github.ruddy2003.vestigium.ui.comun.CampoTexto(desde, { desde = it.take(10) }, Modifier.weight(1f), singleLine = true, label = { Text("desde") })
                    io.github.ruddy2003.vestigium.ui.comun.CampoTexto(hasta, { hasta = it.take(10) }, Modifier.weight(1f), singleLine = true, label = { Text("hasta") })
                }
                Ayuda(if (!valido) "Escribe las fechas como AAAA-MM-DD." else porNumero(n, "1 día con algo que contar", "$n días con algo que contar") +
                    if (valido && Fechas.diasEntre(desde, hasta) > 92) ". Más de tres meses: sale en tomos, uno por trimestre." else ".", Modifier.padding(top = 4.dp))
                if (basico != null) Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Ficha("con el tema de ahora", !deBasico) { deBasico = false }
                    Ficha("Básico, para imprimir", deBasico) { deBasico = true }
                }
                io.github.ruddy2003.vestigium.ui.Interruptor("Con la foto de cada día", fotos) { fotos = it }
                io.github.ruddy2003.vestigium.ui.Interruptor("Con el resumen de cada mes", resumenes) { resumenes = it }
                if (trabajando) Ayuda("Armando el libro… (con muchos días puede tardar un minuto)", Modifier.padding(top = 8.dp))
                aviso?.let { Ayuda(it, Modifier.padding(top = 8.dp)) }
            }
        },
        confirmButton = {
            io.github.ruddy2003.vestigium.ui.comun.BotonTexto(enabled = valido && n > 0 && !trabajando, onClick = {
                trabajando = true; aviso = null
                scope.launch {
                    val o = LibroDiario.OpcionesLibro(desde, hasta, if (deBasico && basico != null) basico else io.github.ruddy2003.vestigium.ui.Estilo.tema, fotos, resumenes)
                    val r = withContext(Dispatchers.IO) { runCatching { LibroDiario.libro(ctx, o) } }
                    trabajando = false
                    val l = r.getOrNull().orEmpty()
                    when {
                        r.isFailure -> aviso = "No pude armar el libro: ${r.exceptionOrNull()?.message ?: "error desconocido"}" + if (r.exceptionOrNull() is OutOfMemoryError) " (prueba sin fotos o con un periodo más corto)" else ""
                        l.isEmpty() -> aviso = "No hay días en ese periodo."
                        l.size == 1 -> { LibroDiario.compartir(ctx, l.first(), "application/pdf"); cerrar() }
                        else -> {
                            val z = withContext(Dispatchers.IO) { LibroDiario.juntar(ctx, l, "diario_${desde}_a_${hasta}.zip") }
                            LibroDiario.compartir(ctx, z, "application/zip"); cerrar()
                        }
                    }
                }
            }) { Text("armar y compartir") }
        },
        dismissButton = { io.github.ruddy2003.vestigium.ui.comun.BotonTexto(enabled = !trabajando, onClick = cerrar) { Text("cancelar") } })
}
