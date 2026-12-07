@file:OptIn(ExperimentalLayoutApi::class)

package io.github.ruddy2003.vestigium.ui

import io.github.ruddy2003.vestigium.ui.comun.BotonTexto
import io.github.ruddy2003.vestigium.data.porNumero

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.ruddy2003.vestigium.data.Catalogo
import io.github.ruddy2003.vestigium.data.Dia
import io.github.ruddy2003.vestigium.data.Opcion
import io.github.ruddy2003.vestigium.data.Repo
import io.github.ruddy2003.vestigium.data.Texto

/**
 * Categorías del sueño: arriba las que más usas (calculadas, ver [Catalogo.suenoRapidas]), y abajo los ejes (quiénes, dónde,
 * qué pasa entre personas, temas, cómo me fue, sensaciones, estructura, emociones y cómo desperté). Se pueden marcar varias en cada eje.
 */
@Composable
fun CategoriasSueno(sel: List<String>, onCambio: (List<String>) -> Unit) {
    var abierto by remember { mutableStateOf<String?>(null) }
    val rapidas = remember(Repo.dias.size) { Catalogo.suenoRapidas(Repo.dias.values) }
    fun alternar(id: String) = onCambio(if (id in sel) sel - id else sel + id)
    Column {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            rapidas.forEach { id -> Catalogo.opcionSueno(id)?.let { o -> Ficha(o.nombre, id in sel) { alternar(id) } } }
        }
        FlowRow(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            Catalogo.SUENO_EJES.forEach { e ->
                val n = e.opciones.count { it.id in sel }
                BotonTexto(onClick = { abierto = if (abierto == e.id) null else e.id }, contentPadding = PaddingValues(horizontal = 8.dp)) {
                    Text((if (abierto == e.id) "− " else "+ ") + e.ayuda.lowercase() + if (n > 0) " ($n)" else "", style = MaterialTheme.typography.labelLarge,
                        color = if (abierto == e.id || n > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Catalogo.SUENO_EJES.firstOrNull { it.id == abierto }?.let { e ->
            Ayuda(e.nombre, Modifier.padding(bottom = 4.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                e.opciones.forEach { o -> Ficha(o.nombre, o.id in sel) { alternar(o.id) } }
            }
        }
    }
}

private val SI_NO = listOf(Opcion("si", "Sí"), Opcion("no", "No"))

/**
 * Un día con el «tipo» de sueño de antes pasado a los campos del esquema 17 (rareza, pesadilla y «se repite» en la estructura),
 * para que al corregir algo no quede la mitad en el campo viejo y la mitad en los nuevos.
 */
private fun migrado(d: Dia): Dia = if (d.sueno_tipo == null) d else d.copy(
    sueno_rareza = Catalogo.rarezaDe(d), sueno_pesadilla = Catalogo.pesadillaDe(d), sueno_categorias = Catalogo.categoriasSuenoDe(d), sueno_tipo = null)

/**
 * Todo lo del sueño de una noche, igual en Día y en la pantalla rápida «Tu sueño». La narración se escribe en el libro de noche
 * del tema, a pantalla completa ([DialogoEscritor] en modo sueño), como el diario. Con [narracionPrimero] (la pantalla rápida),
 * el libro va arriba: es lo que se olvida primero.
 */
@Composable
fun FormularioSueno(fecha: String, d: Dia, narracionPrimero: Boolean = false, basico: Boolean = false, guardar: (Dia) -> Unit) {
    val actual by rememberUpdatedState(d)
    var escribiendo by remember(fecha) { mutableStateOf(false) }
    /** Cada cambio parte del día ya migrado al esquema 17. */
    fun cambiar(f: (Dia) -> Dia) = guardar(f(migrado(actual)))
    fun ponerTexto(t: String) = cambiar { it.copy(sueno_texto = t, sueno_recordado = it.sueno_recordado || t.isNotBlank(), sueno_recordado_dicho = it.sueno_recordado_dicho || t.isNotBlank()) }

    val libro: @Composable () -> Unit = {
        Etiqueta("Qué soñaste")
        ObjetoDiario(fecha, d.sueno_texto, noche = true) { escribiendo = true }
        Ayuda(if (d.sueno_texto.isBlank()) "Toca el libro para escribirlo a pantalla completa: dónde estabas, quién aparecía, qué pasaba, qué sentías, cómo terminó. Aunque sean fragmentos."
            else "${porNumero(Texto.palabras(d.sueno_texto), "1 palabra", "${Texto.palabras(d.sueno_texto)} palabras")}. Toca el libro para seguir escribiendo.", Modifier.padding(top = 6.dp))
        Row(Modifier.padding(top = 6.dp)) { BotonDictado { t -> ponerTexto((actual.sueno_texto + " " + t).trim()) } }
    }

    Column {
        // «Solo lo básico» (esquema 30): la calidad y si recordaste un sueño; nada más.
        if (narracionPrimero && !basico) libro()
        Etiqueta("Calidad del sueño, como la sentiste")
        Escala(d.sueno_calidad, 1, 5, Catalogo.ANCLAS["sueno_calidad"]) { v -> cambiar { it.copy(sueno_calidad = v) } }
        if (!basico) DiarioDeSueno(d) { f -> cambiar(f) }
        // Sí o no (esquema 30): hasta el 29 era un interruptor y un «no» no se distinguía de no haber contestado.
        Etiqueta("¿Recordaste un sueño?")
        FilaFichas(SI_NO, if (d.sueno_recordado) "si" else if (d.sueno_recordado_dicho) "no" else null) { v ->
            cambiar { it.copy(sueno_recordado = v == "si", sueno_recordado_dicho = v != null) }
        }
        AnimatedVisibility(!basico && (d.sueno_recordado || narracionPrimero && d.sueno_texto.isNotBlank())) {
            Column {
                if (!narracionPrimero) libro()
                Etiqueta("Qué tan agradable fue")
                Escala(d.sueno_valencia, 1, 7, Catalogo.ANCLAS["sueno_valencia"]) { v -> cambiar { it.copy(sueno_valencia = v) } }
                Etiqueta("¿Fue pesadilla? (angustia fuerte o te despertó)")
                FilaFichas(SI_NO, Catalogo.pesadillaDe(d)?.let { if (it) "si" else "no" }) { v -> cambiar { it.copy(sueno_pesadilla = v?.let { x -> x == "si" }) } }
                Etiqueta("¿Qué tan raro fue?")
                FilaFichas(Catalogo.SUENO_RAREZA, Catalogo.rarezaDe(d)) { v -> cambiar { it.copy(sueno_rareza = v) } }
                Etiqueta("Qué tan claro lo recuerdas")
                FilaFichas(Catalogo.SUENO_VIVIDEZ, d.sueno_vividez) { v -> cambiar { it.copy(sueno_vividez = v) } }
                Etiqueta("Lucidez: ¿sabías que soñabas?")
                FilaFichas(Catalogo.SUENO_LUCIDEZ, d.sueno_lucidez) { v -> cambiar { it.copy(sueno_lucidez = v) } }
                Etiqueta("De qué fue")
                CategoriasSueno(Catalogo.categoriasSuenoDe(d)) { l -> cambiar { it.copy(sueno_categorias = l) } }
                Etiqueta("Nombres y temas propios (@ana, #mudanza)")
                ListaEtiquetas(d.sueno_temas, "@persona o #tema", normalizar = { Texto.etiquetaConSimbolo(it) }) { l -> cambiar { it.copy(sueno_temas = l) } }
                Ayuda("Las @ y # que escribas en la narración también cuentan.", Modifier.padding(top = 4.dp))
            }
        }
    }
    if (escribiendo) DialogoEscritor(fecha, d.sueno_texto, { t -> ponerTexto(t) }, Escrito.SUENO) { escribiendo = false }
}

/**
 * El diario de sueño (esquema 30): lo que el reloj no sabe, como lo viviste. Las preguntas del núcleo del Consensus Sleep
 * Diary (Carney y colaboradores, 2012) que la app no tenía: cuándo te acostaste y te levantaste, cuánto tardaste en
 * dormirte, cuántas veces despertaste, cuánto rato estuviste despierto y qué tan descansado te sentiste. La calidad ya
 * estaba arriba; las horas de dormirte y despertar las da el reloj (o las corriges en «corregir las horas de sueño»).
 * Plegado: se abre solo si ya hay algo.
 */
@Composable
private fun DiarioDeSueno(d: Dia, cambiar: ((Dia) -> Dia) -> Unit) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val hay = listOf(d.hora_acostarse, d.latencia_sueno_min, d.despertares, d.despierto_noche_min, d.hora_levantarse, d.descanso).any { it != null }
    var abierto by remember(d.fecha) { mutableStateOf(hay) }
    BotonTexto(onClick = { abierto = !abierto }, contentPadding = PaddingValues(0.dp)) {
        Text(if (abierto) "− tu noche, según tú" else "＋ tu noche, según tú: a qué hora te acostaste, cuánto tardaste en dormirte…",
            style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
    }
    AnimatedVisibility(abierto) {
        Column {
            fun reloj(valor: String?, base: String, poner: (String?) -> Unit) {
                val (h, m) = (valor ?: base).split(":").mapNotNull { it.toIntOrNull() }.let { (it.getOrNull(0) ?: 0) to (it.getOrNull(1) ?: 0) }
                elegirHora(ctx, h, m) { hh, mm -> poner("%02d:%02d".format(hh, mm)) }
            }
            Etiqueta("Me acosté a las")
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                BotonTexto(onClick = { reloj(d.hora_acostarse, "23:00") { v -> cambiar { it.copy(hora_acostarse = v) } } }) {
                    Text(d.hora_acostarse ?: "elegir hora", style = MaterialTheme.typography.labelLarge)
                }
                if (d.hora_acostarse != null) BotonTexto(onClick = { cambiar { it.copy(hora_acostarse = null) } }) { Text("quitar", style = MaterialTheme.typography.labelMedium) }
            }
            Etiqueta("¿Cuánto tardaste en dormirte?")
            SelectorDuracion(d.latencia_sueno_min, listOf(5, 10, 15, 30, 45, 60, 90)) { v -> cambiar { it.copy(latencia_sueno_min = v) } }
            Etiqueta("¿Cuántas veces despertaste en la noche?")
            FilaFichas(DESPERTARES, d.despertares?.let { if (it >= 5) "5" else "$it" }) { v -> cambiar { it.copy(despertares = v?.toIntOrNull()) } }
            Etiqueta("¿Cuánto rato estuviste despierto en total?")
            SelectorDuracion(d.despierto_noche_min, listOf(5, 10, 15, 30, 45, 60, 90, 120)) { v -> cambiar { it.copy(despierto_noche_min = v) } }
            Etiqueta("Me levanté a las")
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                BotonTexto(onClick = { reloj(d.hora_levantarse, "07:00") { v -> cambiar { it.copy(hora_levantarse = v) } } }) {
                    Text(d.hora_levantarse ?: "elegir hora", style = MaterialTheme.typography.labelLarge)
                }
                if (d.hora_levantarse != null) BotonTexto(onClick = { cambiar { it.copy(hora_levantarse = null) } }) { Text("quitar", style = MaterialTheme.typography.labelMedium) }
            }
            Etiqueta("¿Qué tan descansado te sentiste al levantarte?")
            Escala(d.descanso, 1, 5, Catalogo.ANCLAS["descanso"]) { v -> cambiar { it.copy(descanso = v) } }
        }
    }
}

/** Cuántas veces despertaste: de 0 a 5 o más («5»). */
private val DESPERTARES = listOf(Opcion("0", "ninguna"), Opcion("1", "1"), Opcion("2", "2"), Opcion("3", "3"), Opcion("4", "4"), Opcion("5", "5 o más"))
