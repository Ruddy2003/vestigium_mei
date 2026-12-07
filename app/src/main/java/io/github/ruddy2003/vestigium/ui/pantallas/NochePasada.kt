package io.github.ruddy2003.vestigium.ui.pantallas

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.ruddy2003.vestigium.data.Dia
import io.github.ruddy2003.vestigium.data.Fechas
import io.github.ruddy2003.vestigium.data.Repo
import io.github.ruddy2003.vestigium.data.nocheSellada
import io.github.ruddy2003.vestigium.data.recuerdoContestado
import io.github.ruddy2003.vestigium.ui.Ayuda
import io.github.ruddy2003.vestigium.ui.Ficha
import io.github.ruddy2003.vestigium.ui.Hoja
import io.github.ruddy2003.vestigium.ui.Nav
import io.github.ruddy2003.vestigium.ui.Seccion
import io.github.ruddy2003.vestigium.ui.Tarjeta
import io.github.ruddy2003.vestigium.ui.comun.BotonTexto

/**
 * La noche pasada (tanda 3, esquema 30): lo que se llena al despertar, en una sola pantalla. Arriba el sueño (qué soñaste,
 * la calidad, el diario de sueño, si recordaste un sueño y lo demás del sueño); debajo, las horas que da el reloj y cómo
 * corregirlas; al final, «Cómo estás al despertar» (solo la mañana de hoy). Va en el día en que despiertas (la fecha del
 * calendario, como el resto del sueño). «Solo lo básico» deja la calidad y si recordaste un sueño.
 * La noche queda sellada con la calidad y la respuesta de si recordaste un sueño (y, si sí, el sueño escrito): [nocheSellada].
 */
@Composable
fun PantallaNochePasada(nav: Nav) {
    var fecha by remember { mutableStateOf(Seleccion.nochePasada ?: Fechas.hoyCalendario()) }
    LaunchedEffect(Seleccion.nochePasada) { Seleccion.nochePasada?.let { fecha = it } }
    DisposableEffect(Unit) { onDispose { Seleccion.nochePasada = null } }
    var basico by remember { mutableStateOf(Seleccion.suenoBasico) }
    LaunchedEffect(Seleccion.suenoBasico) { if (Seleccion.suenoBasico) { basico = true; Seleccion.suenoBasico = false } }
    val d = Repo.dias[fecha] ?: Dia(fecha = fecha)
    var editarSueno by remember { mutableStateOf(false) }
    // Se guarda al tocar; con «Solo lo básico» puesta, el día lo dice.
    fun guardar(n: Dia) = Repo.guardarDia(n.copy(noche_basica = n.noche_basica || basico))
    val hoy = fecha == Fechas.hoyCalendario()
    Hoja("La noche pasada", nav.atras, "La noche que terminó el ${Fechas.titulo(fecha).lowercase()}. Se guarda sola.") {
        Row(Modifier.padding(top = 8.dp)) { Ficha((if (basico) "✓ " else "") + "solo lo básico", basico) { basico = !basico } }
        Seccion("El sueño", if (basico) "La calidad y si recordaste un sueño." else "Mejor apenas despiertes: el recuerdo se borra en minutos.") {
            Tarjeta { io.github.ruddy2003.vestigium.ui.FormularioSueno(fecha, d, narracionPrimero = true, basico = basico) { guardar(it) } }
        }
        Seccion("Las horas del reloj", "Lo que midió el reloj; se corrige si no fue así.", plegable = true, plegadaPorDefecto = true) {
            Tarjeta {
                val sr = Repo.salud[fecha]
                Text(sr?.sueno_min?.let { m -> "${m / 60} h ${m % 60} min dormido " + if (sr.sueno_manual) "(corregido a mano)" else "según tu reloj" }
                    ?: "El reloj no dio esta noche.", style = MaterialTheme.typography.bodyMedium)
                BotonTexto(onClick = { editarSueno = true }) {
                    Text(if (sr?.sueno_min != null) "corregir las horas de sueño" else "anotar a qué hora dormí y desperté", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
        // Solo la mañana de hoy: en otro día sería «ahora» con la fecha de otra mañana (como el cierre, H-2-8).
        if (hoy) Seccion("Cómo estás al despertar", "Opcional. Cómo te sientes ahora, al empezar el día.") {
            BloqueAnimoDelMomento(Fechas.diaLogico(), "despertar", "Un toque: qué tan agradable y cuánta energía, al despertar.")
        }
        val faltan = listOfNotNull(if (d.sueno_calidad == null) "la calidad" else null, if (!d.recuerdoContestado) "si recordaste un sueño" else null,
            if (d.sueno_recordado && d.sueno_texto.isBlank() && !d.noche_basica && !basico) "escribir el sueño" else null)
        Spacer(Modifier.height(16.dp))
        Ayuda(if (d.nocheSellada) "Noche sellada." else "Para sellar la noche falta " + faltan.joinToString(" y ") + ".")
        Row(Modifier.fillMaxWidth().padding(top = 8.dp)) { io.github.ruddy2003.vestigium.ui.BotonPrincipal("Listo", Modifier.fillMaxWidth()) { nav.atras() } }
        Spacer(Modifier.height(48.dp))
    }
    if (editarSueno) io.github.ruddy2003.vestigium.ui.EditarSueno(fecha) { editarSueno = false }
}
