package io.github.ruddy2003.vestigium

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import io.github.ruddy2003.vestigium.data.OtrasVidas
import io.github.ruddy2003.vestigium.ui.TemaId
import io.github.ruddy2003.vestigium.ui.escenas.CamaraFrente
import io.github.ruddy2003.vestigium.ui.escenas.CascoFrente
import io.github.ruddy2003.vestigium.ui.escenas.CascoFrente.Fase
import io.github.ruddy2003.vestigium.ui.escenas.EscenaFrente
import io.github.ruddy2003.vestigium.ui.escenas.EscenaFrente.Radar
import io.github.ruddy2003.vestigium.ui.escenas.EscenaFrente.Relojeria
import io.github.ruddy2003.vestigium.ui.escenas.EscenaFrente.Senal
import io.github.ruddy2003.vestigium.ui.escenas.Gatuno
import io.github.ruddy2003.vestigium.ui.escenas.Momento
import io.github.ruddy2003.vestigium.ui.escenas.TipoAncla
import io.github.ruddy2003.vestigium.ui.escenas.VistaFrente
import io.github.ruddy2003.vestigium.ui.escenas.escenaDe
import io.github.ruddy2003.vestigium.ui.escenas.lienzo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ALTO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.FichaDelDia
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assume
import org.junit.Test
import java.time.LocalDate

/**
 * El cuadro de Frente exterior (tanda S23: el puerto de Halde, desde el desguace de Brun) cuenta lo mismo que su cuento: el
 * casco del año que se va comiendo el desguace, el radar de la Cresta, la relojería, el crucero, las patrulleras, las chispas
 * pintadas, la ventana de Tadeo, sus estados y las señales de cada día salen de la ficha, y aquí se comparan con su calendario
 * (`AnioG9.kt`) todos los días de 2026 a 2032.
 */
class EscenaFrentePrueba {
    private fun momento(dia: String, hora: Double = 13.0) = Momento(FichaDelDia.de(dia, "agente_red")!!, hora)
    private fun conClima(dia: String, hora: Double, clima: Clima) = momento(dia, hora).let { Momento(it.ficha.copy(clima = clima), hora) }
    private fun cadaDia(hora: Double = 13.0, hacer: (LocalDate, Momento) -> Unit) { var d = LocalDate.of(2026, 1, 1); while (d.year <= 2032) { hacer(d, momento(d.toString(), hora)); d = d.plusDays(1) } }
    private fun hoyEs(m: Momento, id: String) = m.ficha.especiales.any { it.dia.id == id }

    @Test fun laEscenaEsLaDeTadeo() {
        assertEquals(listOf("agente_red"), EscenaFrente.vidas)
        assertEquals("frente", OtrasVidas.porId("agente_red")!!.tema)
        assertTrue(escenaDe(TemaId.FRENTE) === EscenaFrente)
    }

    /** El casco: llega entero el 10 de marzo, mengua sin volver atrás y en febrero solo quedan la quilla y las costillas bajas. */
    @Test fun elCascoMenguaTodoElAnio() {
        var antes = 1f; var costillas = 1f; val fases = HashSet<Fase>()
        cadaDia { d, m ->
            val e = CascoFrente.estado(m.arco("casco")); fases += e.fase
            if (hoyEs(m, "casco_nuevo")) { assertEquals(d.toString(), Fase.ENTERO, e.fase); assertEquals(d.toString(), 1f, e.chapa, 0f); assertTrue(d.toString(), Senal.REMOLQUE in EscenaFrente.senales(m)) }
            else if (d.dayOfYear > 1 || d.year > 2026) { assertTrue("$d: no crece solo", e.chapa <= antes + 1e-3f); assertTrue("$d: las costillas tampoco", e.costillas <= costillas + 1e-3f) }
            antes = e.chapa; costillas = e.costillas
            if (d.monthValue == 2) { assertEquals(d.toString(), Fase.QUILLA, e.fase); assertEquals(d.toString(), 0f, e.chapa, 0f); assertTrue("$d: ${e.costillas}", e.costillas < 0.45f) }
            assertTrue("$d: ni cerradas por arriba", e.costillas <= 0.9f)
        }
        assertEquals(Fase.entries.toSet(), fases)
    }

    @Test fun elRadarLaRelojeriaYElCrucero() {
        assertEquals(Radar.NADA, EscenaFrente.radar(momento("2028-04-29"))); assertEquals(Radar.ENCENDIDA, EscenaFrente.radar(momento("2028-04-30")))
        assertEquals(Radar.ENCENDIDA, EscenaFrente.radar(momento("2031-06-28"))); assertEquals(Radar.CIEGA, EscenaFrente.radar(momento("2031-06-29")))
        assertEquals(Relojeria.ABIERTA, EscenaFrente.relojeria(momento("2029-10-01"))); assertEquals(Relojeria.QUEMADA, EscenaFrente.relojeria(momento("2029-10-02")))
        assertEquals(Relojeria.QUEMADA, EscenaFrente.relojeria(momento("2031-09-09"))); assertEquals(Relojeria.RADIOS, EscenaFrente.relojeria(momento("2031-09-10")))
        assertFalse(EscenaFrente.crucero(momento("2030-07-11"))); assertTrue(EscenaFrente.crucero(momento("2030-07-12"))); assertTrue(EscenaFrente.crucero(momento("2031-07-02"))); assertFalse(EscenaFrente.crucero(momento("2031-07-03")))
        assertTrue(Senal.DESPEDIDA in EscenaFrente.senales(momento("2031-07-03")))
    }

    /** Las patrulleras siguen a la ocupación, y con el crucero solo quedan las dos de sus lados. */
    @Test fun lasPatrullerasSiguenALaOcupacion() {
        cadaDia { d, m ->
            val n = EscenaFrente.patrulleras(m); val o = m.arco("ocupacion")
            assertTrue(d.toString(), n in 1..3)
            if (EscenaFrente.crucero(m)) assertEquals(d.toString(), 2, n) else if (o < 0.4f) assertEquals(d.toString(), 1, n)
        }
        assertEquals(1, EscenaFrente.patrulleras(momento("2027-03-20"))); assertEquals(3, EscenaFrente.patrulleras(momento("2029-11-10"))); assertEquals(1, EscenaFrente.patrulleras(momento("2031-08-20")))
    }

    /** Las chispas: ninguna hasta que amanece la primera, y todas después del golpe. */
    @Test fun lasChispasPintadas() {
        assertEquals(0, EscenaFrente.pintadas(momento("2027-10-27"))); assertEquals(1, EscenaFrente.pintadas(momento("2027-10-28")))
        assertTrue(EscenaFrente.pintadas(momento("2029-03-23")) >= 2); assertTrue(EscenaFrente.pintadas(momento("2029-10-03")) < EscenaFrente.pintadas(momento("2029-10-01")))
        assertEquals(5, EscenaFrente.pintadas(momento("2031-07-03")))
    }

    /** Cada clave de escena de su calendario se ve en el cuadro, y sin clave no hay señales. */
    @Test fun cadaClaveTieneSuSenal() {
        val vistas = HashSet<Senal>(); val claves = HashSet<String>()
        cadaDia { d, m ->
            val s = EscenaFrente.senales(m); vistas += s; claves += m.claves
            if (m.claves.isEmpty() && !hoyEs(m, "feria")) assertTrue("$d: $s", s.isEmpty()) else assertTrue("$d: ${m.claves}", s.isNotEmpty())
            if (m.con("humo")) assertEquals(d.toString(), hoyEs(m, "redada"), Senal.INCENDIO in s)
            if (hoyEs(m, "feria")) assertTrue(d.toString(), Senal.PUESTOS in s && Senal.FAROLILLOS in s)
            if (hoyEs(m, "explosion")) assertTrue(d.toString(), Senal.HUMO_EN_LA_MINA in s && Senal.CRESPONES in s)
        }
        assertEquals("alguna señal no la usa ningún día", Senal.entries.toSet(), vistas)
        assertEquals(setOf("fiesta", "lamparas", "desfile", "convoy", "luto", "hogueras", "casco", "patrulla", "pintadas", "humo", "toque", "redada", "carteles", "golpe"), claves)
    }

    /** La ventana de Tadeo: solo de 23 a 2, y nunca mientras está escondido, en la Cresta o la noche del golpe. Su lámpara, igual. */
    @Test fun laVentanaDeTransmision() {
        val estados = HashSet<String>()
        for (h in 0..23) cadaDia(h + 0.5) { d, m ->
            estados += m.estado
            val esperada = m.estado.isEmpty() && !m.con("golpe") && (h == 23 || h < 2)
            assertEquals("$d a las $h", esperada, EscenaFrente.ventanaDeTadeo(m))
            if (m.estado.isNotEmpty()) { assertFalse(d.toString(), EscenaFrente.lampara(m)); assertFalse(d.toString(), EscenaFrente.tallerEncendido(m)); assertFalse(d.toString(), EscenaFrente.cortando(m)) }
        }
        assertEquals(setOf("", "cresta", "escondido"), estados)
    }

    /** Se corta a las horas del turno, nunca de noche ni el día de los caídos. */
    @Test fun seCortaEnSuTurno() {
        assertTrue(EscenaFrente.cortando(momento("2029-03-23", 13.0))); assertFalse(EscenaFrente.cortando(momento("2029-03-23", 21.0)))
        assertFalse(EscenaFrente.cortando(momento("2029-09-21", 13.0))); assertFalse(EscenaFrente.cortando(momento("2029-10-12", 13.0)))
        cadaDia(3.0) { d, m -> assertFalse(d.toString(), EscenaFrente.cortando(m)) }
    }

    /** Las ventanas del barrio: con toque de queda, ninguna después de las diez; la noche del golpe, ninguna; en fiesta, más. */
    @Test fun lasVentanasDelBarrio() {
        assertEquals(0f, EscenaFrente.ventanasDelBarrio(momento("2028-09-10", 22.5)), 0f); assertTrue(EscenaFrente.ventanasDelBarrio(momento("2028-09-10", 21.0)) > 0.5f)
        assertEquals(0f, EscenaFrente.ventanasDelBarrio(momento("2031-06-29", 21.0)), 0f); assertTrue(VistaFrente(momento("2031-06-29", 21.0)).apagado)
        assertTrue(EscenaFrente.tallerEncendido(momento("2029-03-23", 21.0))); assertFalse(EscenaFrente.tallerEncendido(momento("2031-06-29", 21.0)))
        assertTrue(EscenaFrente.ventanasDelBarrio(momento("2029-03-23", 21.0)) > EscenaFrente.ventanasDelBarrio(momento("2029-03-23", 23.5)))
    }

    /** La nieve cuaja en invierno, se va con los días y nunca hay en verano. */
    @Test fun laNieve() {
        var hubo = false
        cadaDia { d, m ->
            val n = EscenaFrente.nieveEnElSuelo(m); assertTrue("$d: $n", n in 0f..1f)
            if (m.ficha.clima == Clima.NIEVE) { hubo = true; assertTrue(d.toString(), n >= 0.8f) }
            if (d.monthValue in 5..9) assertEquals(d.toString(), 0f, n, 0f)
        }
        assertTrue(hubo)
    }

    /** El gato tiene suelo de sobra, sitio alto y abrigo, y el objeto del día cae en el tablero del banco. */
    @Test fun losSitiosDelGato() {
        cadaDia { d, m ->
            val anclas = EscenaFrente.anclas(m); val suelo = anclas.first { it.tipo == TipoAncla.SUELO }
            assertTrue(d.toString(), suelo.hasta - suelo.x >= maxOf(110f, 2f * Gatuno.MEDIO_LARGO * EscenaFrente.tallaDelGato + 30f))
            assertTrue(d.toString(), anclas.any { it.tipo == TipoAncla.MIRADOR } && anclas.any { it.tipo == TipoAncla.ABRIGO } && anclas.any { it.tipo == TipoAncla.OBJETO })
            assertTrue(d.toString(), anclas.all { it.x in 0f..ANCHO && it.hasta in 0f..ANCHO && it.y in 0f..ALTO })
            assertEquals(d.toString(), m.con("hogueras"), anclas.any { it.tipo == TipoAncla.FUEGO })
            assertEquals(d.toString(), m.con("hogueras"), EscenaFrente.estorbos(m).isNotEmpty())
        }
        for (h in listOf(2.0, 7.0, 13.0, 21.0)) { val luz = EscenaFrente.luzDelGato(momento("2029-12-21", h), Offset(180f, 264f)); assertTrue(luz.noche in 0f..1f); assertTrue(luz.tono(Color.White).red > 0.2f) }
    }

    /** La cámara y el sol: la grada va de la izquierda, cerca, a la derecha, lejos; y la sombra de la mañana es más larga que la de mediodía. */
    @Test fun laCamaraYLasSombras() {
        val proa = CamaraFrente.p(CamaraFrente.eje(0f, 0f, 0f)); val popa = CamaraFrente.p(CamaraFrente.eje(CascoFrente.LARGO, 0f, 0f))
        assertTrue(proa.x < popa.x && proa.y > popa.y && popa.y > CamaraFrente.H)
        fun largo(h: Double): Float { val q = CamaraFrente.sol(momento("2029-03-23", h).luces()).cae(androidx.compose.ui.geometry.Offset(0f, 0f).let { CamaraFrente.enElSuelo(300f, 210f).copy(y = 5f) }, veces = 3f); val o = CamaraFrente.enElSuelo(300f, 210f); return kotlin.math.hypot(q.x - o.x, q.z - o.z) }
        assertTrue("${largo(7.0)} y ${largo(13.0)}", largo(7.0) > 2f * largo(13.0))
    }

    @Test fun elMismoMomentoDaLoMismo() {
        for (h in listOf(7.0, 13.0, 21.0, 23.5)) { val a = momento("2030-08-10", h); val b = momento("2030-08-10", h); assertEquals(a.sello, b.sello); assertEquals(EscenaFrente.senales(a), EscenaFrente.senales(b)); assertEquals(EscenaFrente.nieveEnElSuelo(a), EscenaFrente.nieveEnElSuelo(b), 0f) }
    }

    /** Se dibuja, quieto y vivo, en cada fase del casco, estado, señal, tiempo y a varias horas. */
    @Test fun seDibujaEnTodo() {
        val imagen = runCatching { ImageBitmap(190, 143) }.getOrNull(); Assume.assumeTrue("sin gráficos en esta máquina", imagen != null)
        fun dibuja(m: Momento) = CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(imagen!!), Size(190f, 142.5f)) { lienzo { with(EscenaFrente) { quieta(m); viva(m, 0f); viva(m, 37.3f) } } }
        val dias = LinkedHashMap<String, String>()
        cadaDia { d, m -> (EscenaFrente.senales(m).map { it.name } + "estado ${m.estado}" + "fase ${CascoFrente.estado(m.arco("casco")).fase}" + "tienda ${EscenaFrente.relojeria(m)}" + "radar ${EscenaFrente.radar(m)}" + "crucero ${EscenaFrente.crucero(m)}" + "chispas ${EscenaFrente.pintadas(m)}").forEach { dias.putIfAbsent(it, d.toString()) } }
        for ((_, dia) in dias) for (h in listOf(6.0, 13.0, 18.7, 21.0, 23.5)) dibuja(momento(dia, h))
        for (c in Clima.entries) for (dia in listOf("2029-02-08", "2029-03-23", "2030-08-10")) for (h in listOf(7.0, 13.0, 21.0)) dibuja(conClima(dia, h, c))
    }
}
