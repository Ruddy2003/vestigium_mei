package io.github.ruddy2003.vestigium

import io.github.ruddy2003.vestigium.ciencia.Escalas
import io.github.ruddy2003.vestigium.data.AvisosAnimo
import io.github.ruddy2003.vestigium.data.Catalogo
import io.github.ruddy2003.vestigium.data.Dia
import io.github.ruddy2003.vestigium.data.Escucha
import io.github.ruddy2003.vestigium.data.Fechas
import io.github.ruddy2003.vestigium.data.JSON
import io.github.ruddy2003.vestigium.data.Momento
import io.github.ruddy2003.vestigium.data.Spotify
import io.github.ruddy2003.vestigium.data.esDespertar
import io.github.ruddy2003.vestigium.data.nocheSellada
import io.github.ruddy2003.vestigium.data.recuerdoContestado
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Esquema 30 (7 dic 2026): lo decidido tras la auditoría del piloto. */
class EsquemaTreintaPrueba {
    // ---- Los avisos valen una hora desde que salieron (D.204).
    @Test fun avisoVigenteUnaHora() {
        val t = Fechas.millis("2026-12-07T12:00:00-06:00")
        assertTrue(AvisosAnimo.vigente(t, t + 59 * 60_000L, real = null))
        assertFalse(AvisosAnimo.vigente(t, t + 60 * 60_000L, real = null))
        // Si salió tarde, la hora cuenta desde que salió de verdad.
        assertTrue(AvisosAnimo.vigente(t, t + 80 * 60_000L, real = "2026-12-07T12:30:00-06:00"))
        assertEquals(60 * 60_000L, AvisosAnimo.VIGENCIA_MS)
    }

    // ---- Cuestionarios: domingo y día 1 (D.205). El 2026-12-06 es domingo.
    @Test fun semanalesElDomingo() {
        // Nunca respondido: toca el domingo que ya llegó.
        assertEquals("2026-12-06", Escalas.proximaDe(7, null, "2026-12-08"))
        // Respondido el lunes (tarde): el siguiente es el domingo que sigue, no el lunes.
        assertEquals("2026-12-13", Escalas.proximaDe(7, "2026-12-07", "2026-12-09"))
        // Respondido el sábado, antes del domingo: el domingo vuelve a tocar.
        assertEquals("2026-12-06", Escalas.proximaDe(7, "2026-12-05", "2026-12-06"))
        // Una semana saltada entera no se acumula: toca el último domingo.
        assertEquals("2026-12-13", Escalas.proximaDe(7, "2026-11-29", "2026-12-15"))
    }

    @Test fun mensualesElDiaUno() {
        assertEquals("2026-12-01", Escalas.proximaDe(30, "2026-11-03", "2026-12-07"))
        assertEquals("2027-01-01", Escalas.proximaDe(30, "2026-12-02", "2026-12-20"))
        // El TIPI (365) sigue como antes: la última más la frecuencia.
        assertEquals("2027-12-07", Escalas.proximaDe(365, "2026-12-07", "2026-12-08"))
        assertEquals("2026-12-08", Escalas.proximaDe(365, null, "2026-12-08"))
    }

    // ---- Spotify: lo ya guardado cuenta (D.206).
    private fun e(ts: String, titulo: String = "Canción", dur: Int? = 200) =
        Escucha(id = ts, ts = ts, fecha = ts.take(10), titulo = titulo, artista = "Artista", app = "Spotify", duracion_s = dur)

    @Test fun spotifySinRepetir() {
        val antes = listOf(e("2026-12-07T12:00:00-06:00"))
        assertTrue(Spotify.repetida(e("2026-12-07T12:03:00-06:00"), antes))
        // Pasada su duración más un minuto, es otra escucha.
        assertFalse(Spotify.repetida(e("2026-12-07T12:04:30-06:00"), antes))
        assertFalse(Spotify.repetida(e("2026-12-07T12:01:00-06:00", titulo = "Otra"), antes))
        // Sin duración, el mínimo de 3 min más 1.
        assertTrue(Spotify.repetida(e("2026-12-07T12:03:30-06:00", dur = null), listOf(e("2026-12-07T12:00:00-06:00", dur = null))))
    }

    // ---- La escala breve de afecto (D.208).
    @Test fun afectoSoloConLasCinco() {
        assertEquals(10, Catalogo.AFECTO.size)
        assertEquals(5, Catalogo.AFECTO.count { it.detalle == "positivo" })
        val pos = Catalogo.AFECTO.filter { it.detalle == "positivo" }.associate { it.id to 3 }
        assertEquals(15, Catalogo.afectoTotal(pos, true))
        assertNull(Catalogo.afectoTotal(pos, false))
        assertNull(Catalogo.afectoTotal(pos - "activo", true))
    }

    // ---- Lo de antes se lee con lo nuevo vacío.
    @Test fun diaYMomentoDeAntes() {
        val d = JSON.decodeFromString(Dia.serializer(), """{"fecha":"2026-11-20","valencia":5,"dia_dificil":true}""")
        assertFalse(d.basico); assertTrue(d.afecto.isEmpty()); assertNull(d.hora_acostarse); assertNull(d.descanso)
        val m = JSON.decodeFromString(Momento.serializer(), """{"id":"m","ts":"2026-11-20T12:00:00-06:00","fecha":"2026-11-20","tipo":"intimidad"}""")
        assertNull(m.malestar); assertNull(m.eyaculacion); assertNull(m.placer_otra)
        val n = d.copy(basico = true, afecto = mapOf("alerta" to 4), latencia_sueno_min = 15, despertares = 2)
        assertEquals(n, JSON.decodeFromString(Dia.serializer(), JSON.encodeToString(Dia.serializer(), n)))
    }

    // ---- La noche pasada (tanda 3, D.211).
    @Test fun cuandoSeSellaLaNoche() {
        val base = Dia(fecha = "2026-12-08", sueno_calidad = 4)
        // Sin contestar si recordaste un sueño, no.
        assertFalse(base.recuerdoContestado); assertFalse(base.nocheSellada)
        // «No» contesta: sellada.
        assertTrue(base.copy(sueno_recordado_dicho = true).nocheSellada)
        // «Sí» sin el sueño escrito, no; escrito, sí; en «Solo lo básico», sí.
        val si = base.copy(sueno_recordado = true, sueno_recordado_dicho = true)
        assertFalse(si.nocheSellada)
        assertTrue(si.copy(sueno_texto = "un tren").nocheSellada)
        assertTrue(si.copy(noche_basica = true).nocheSellada)
        // Sin calidad, nunca; el diario de sueño no cuenta.
        assertFalse(si.copy(sueno_calidad = null, sueno_texto = "un tren").nocheSellada)
        // Un día de antes con el interruptor en «sí» ya contestó.
        assertTrue(Dia(fecha = "2026-11-20", sueno_recordado = true).recuerdoContestado)
    }

    @Test fun elDespertarEsUnRegistroDeAnimo() {
        val m = Momento("d", "2026-12-08T07:30:00-06:00", "2026-12-08", "animo", origen = "despertar")
        assertTrue(m.esDespertar)
        assertFalse(m.copy(origen = "cierre").esDespertar)
    }
}
