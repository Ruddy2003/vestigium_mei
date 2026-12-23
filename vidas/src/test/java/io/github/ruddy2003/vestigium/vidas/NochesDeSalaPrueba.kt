package io.github.ruddy2003.vestigium.vidas

import io.github.ruddy2003.vestigium.vidas.anios.Calendarios
import io.github.ruddy2003.vestigium.vidas.anios.NochesDeSala
import io.github.ruddy2003.vestigium.vidas.anios.SalaDeDavid
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/** Las noches de la sala de baile (`NochesDeSala`): cada día señalado está clasificado, y la regla sale de la historia. */
class NochesDeSalaPrueba {
    private val cal = Calendarios.de(NochesDeSala.VIDA)!!
    private fun ficha(dia: String) = FichaDelDia.de(dia, NochesDeSala.VIDA)!!
    private fun sala(dia: String) = NochesDeSala.de(ficha(dia))
    private fun cadaDia(hacer: (LocalDate, FichaDelDia) -> Unit) { var d = LocalDate.of(2026, 1, 1); while (d.year <= 2036) { hacer(d, ficha(d.toString())); d = d.plusDays(1) } }

    /** Todos los días especiales desde que empiezan los bailes están en uno de los tres grupos, y en uno solo. */
    @Test fun cadaDiaSenaladoEstaClasificado() {
        val grupos = listOf(NochesDeSala.EN_LA_SALA, NochesDeSala.EN_OTRO_SITIO, NochesDeSala.SIGUE_EL_BAILE)
        val desde = cal.temporadas.flatMapIndexed { t, temp -> temp.dias.map { t * 365 + MesDia.indice(it.fecha) to it.id } }
        val empieza = desde.first { it.second == NochesDeSala.DESDE }.first
        val ids = desde.filter { it.first >= empieza }.map { it.second }.toSet()
        assertEquals("sin clasificar", emptyList<String>(), ids.filter { id -> grupos.none { id in it } })
        assertEquals("en dos grupos", emptyList<String>(), ids.filter { id -> grupos.count { id in it } > 1 })
        assertEquals("no existen", emptyList<String>(), grupos.flatten().filter { it !in ids })
    }

    /** La regla, todos los días de 2026 a 2036 (con la temporada 5 repetida y sus sucesos movidos de fecha). */
    @Test fun laReglaDeLasNoches() {
        var noches = 0
        cadaDia { d, f ->
            val s = NochesDeSala.de(f); val ids = f.especiales.map { it.dia.id }
            if (f.temporada == 1 || f.estado != null) assertNull(d.toString(), s)
            if (f.temporada >= 3 && f.estado == null) {
                val baile = NochesDeSala.enSuAnio(d, f.anioHistorico).dayOfWeek in NochesDeSala.NOCHES
                val esperada = when { ids.any { it in NochesDeSala.EN_LA_SALA } -> true; ids.any { it in NochesDeSala.EN_OTRO_SITIO } -> false; else -> baile }
                assertEquals("$d: $ids", esperada, s != null)
            }
            if (s != null) { noches++; assertEquals(d.toString(), f.temporada == 5 && MesDia.indice(d) > MesDia.indice("01-25"), s == SalaDeDavid.OTRA) }
        }
        assertTrue("$noches noches", noches > 900)
    }

    @Test fun lasFechasDeLaHistoria() {
        assertNull(sala("2028-04-21")); assertEquals(SalaDeDavid.SUTTER, sala("2028-04-22"))                      // empieza
        assertEquals(SalaDeDavid.SUTTER, sala("2029-01-29")); assertNull(sala("2029-01-30"))                       // los cantos, un domingo
        assertNull(sala("2029-06-16")); assertEquals(SalaDeDavid.SUTTER, sala("2029-08-18")); assertNull(sala("2029-08-15"))   // Monterey; un viernes; un martes
        assertEquals(SalaDeDavid.SUTTER, sala("2031-01-25")); assertEquals(SalaDeDavid.OTRA, sala("2031-01-31"))   // la última noche; después, otra sala
    }
}
