package io.github.ruddy2003.vestigium

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import io.github.ruddy2003.vestigium.data.OtrasVidas
import io.github.ruddy2003.vestigium.ui.TemaId
import io.github.ruddy2003.vestigium.ui.escenas.AnimGato
import io.github.ruddy2003.vestigium.ui.escenas.CamaraGalia
import io.github.ruddy2003.vestigium.ui.escenas.EscenaGalia
import io.github.ruddy2003.vestigium.ui.escenas.EscenaGalia.Granja
import io.github.ruddy2003.vestigium.ui.escenas.EscenaGalia.Lugar
import io.github.ruddy2003.vestigium.ui.escenas.EscenaGalia.Montura
import io.github.ruddy2003.vestigium.ui.escenas.EscenaGalia.Senal
import io.github.ruddy2003.vestigium.ui.escenas.Gatuno
import io.github.ruddy2003.vestigium.ui.escenas.LejosGalia
import io.github.ruddy2003.vestigium.ui.escenas.Momento
import io.github.ruddy2003.vestigium.ui.escenas.RobleGalia
import io.github.ruddy2003.vestigium.ui.escenas.TipoAncla
import io.github.ruddy2003.vestigium.ui.escenas.VistaGalia
import io.github.ruddy2003.vestigium.ui.escenas.escenaDe
import io.github.ruddy2003.vestigium.ui.escenas.gatoQuieto
import io.github.ruddy2003.vestigium.ui.escenas.lienzo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ALTO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.luna
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.FichaDelDia
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assume
import org.junit.Test
import java.time.LocalDate
import kotlin.math.abs

/**
 * El cuadro de Galia (tanda S22: Gergovia desde el robledal, junto al manantial) cuenta lo mismo que su cuento: dónde
 * está Segomaros (Gergovia, la campaña, Alesia y el cautiverio, los tres últimos provisionales), la montura, las granjas
 * por el arco `danos`, la muralla, los carros del comercio, la siega y la siembra, las señales de cada día del cuento, la
 * niebla de la mañana, la nieve, la luz (el disco del sol y las sombras del mismo lado; la luna, en su camino) y los sitios
 * del gato salen de la ficha del día, y aquí se comparan con su calendario (`AnioG9.kt`) todos los días de 2026 a 2032.
 */
class EscenaGaliaPrueba {
    private fun momento(dia: String, hora: Double = 13.0) = Momento(FichaDelDia.de(dia, "aprendiz_druida")!!, hora)
    private fun conClima(dia: String, hora: Double, clima: Clima) = momento(dia, hora).let { Momento(it.ficha.copy(clima = clima), hora) }
    private fun cadaDia(hora: Double = 13.0, hacer: (LocalDate, Momento) -> Unit) { var d = LocalDate.of(2026, 1, 1); while (d.year <= 2032) { hacer(d, momento(d.toString(), hora)); d = d.plusDays(1) } }
    private fun hoyEs(m: Momento, id: String) = m.ficha.especiales.any { it.dia.id == id }

    @Test fun laEscenaEsLaDeSegomaros() {
        assertEquals(listOf("aprendiz_druida"), EscenaGalia.vidas)
        assertEquals("galia", OtrasVidas.porId("aprendiz_druida")!!.tema)
        assertTrue(escenaDe(TemaId.GALIA) === EscenaGalia)
    }

    /** Los estados en sus fechas: fuera de Gergovia, 175 días de 2029 (provisionales: «Gergovia sin él»). */
    @Test fun estaDondeDiceElCalendario() {
        val vistos = HashSet<Lugar>(); var fuera = 0
        cadaDia { d, m ->
            val esperado = when (m.ficha.estado) { "campana" -> Lugar.CAMPANA; "alesia" -> Lugar.ALESIA; "cautivo" -> Lugar.CAUTIVO; else -> Lugar.GERGOVIA }
            assertEquals(d.toString(), esperado, EscenaGalia.lugar(m)); vistos += esperado
            assertEquals(d.toString(), esperado != Lugar.GERGOVIA, EscenaGalia.provisional(m))
            if (esperado != Lugar.GERGOVIA) { fuera++; assertEquals(d.toString(), 2029, d.year) }
            if (hoyEs(m, "entrega")) assertEquals(d.toString(), Lugar.CAUTIVO, EscenaGalia.lugar(m))
        }
        assertEquals(Lugar.entries.toSet(), vistos)
        assertEquals(175, fuera)
    }

    /** La yegua desde `yegua` (15 mar) hasta que sale con la caballería; el potro desde el 20 feb 2030; nunca a las horas de camino ni fuera de Gergovia. */
    @Test fun laMonturaPorFechas() {
        fun en(d: String, h: Double = 13.0) = EscenaGalia.montura(momento(d, h))
        assertEquals(Montura.NINGUNA, en("2026-03-14")); assertEquals(Montura.YEGUA, en("2026-03-15"))
        assertEquals(Montura.NINGUNA, en("2027-03-14")); assertEquals(Montura.YEGUA, en("2027-03-15"))
        assertEquals(Montura.YEGUA, en("2028-01-10")); assertEquals(Montura.YEGUA, en("2029-05-10"))
        assertEquals(Montura.NINGUNA, en("2029-12-01")); assertEquals(Montura.NINGUNA, en("2030-02-19")); assertEquals(Montura.POTRO, en("2030-02-20"))
        assertEquals(Montura.POTRO, en("2032-06-01"))
        cadaDia(17.0) { d, m -> assertEquals("$d: a las horas de camino la lleva él", Montura.NINGUNA, EscenaGalia.montura(m)) }
        cadaDia { d, m -> if (EscenaGalia.provisional(m)) assertEquals(d.toString(), Montura.NINGUNA, EscenaGalia.montura(m)) }
    }

    /** Las granjas por el arco `danos`: sanas hasta las Cevenas; dos arden ese día, la tercera el día que llegan los romanos; luego, con techo nuevo; nunca vuelven a quemarse. */
    @Test fun lasGranjasPorElArcoDanos() {
        fun g(d: String) = (0..2).map { EscenaGalia.granja(momento(d), it) }
        assertEquals(List(3) { Granja.SANA }, g("2029-02-23"))
        assertEquals(listOf(Granja.ARDE, Granja.ARDE, Granja.SANA), g("2029-02-24"))
        assertEquals(listOf(Granja.QUEMADA, Granja.QUEMADA, Granja.SANA), g("2029-04-30"))
        assertEquals(listOf(Granja.QUEMADA, Granja.QUEMADA, Granja.ARDE), g("2029-05-05"))
        assertEquals(List(3) { Granja.QUEMADA }, g("2029-05-06"))
        assertEquals(List(3) { Granja.NUEVA }, g("2031-06-01"))
        assertEquals(List(3) { Granja.NUEVA }, g("2032-01-01"))
        val nuevas = BooleanArray(3)
        cadaDia { d, m ->
            for (i in 0..2) {
                val e = EscenaGalia.granja(m, i)
                if (d.year < 2029) assertEquals("$d $i", Granja.SANA, e)
                if (e == Granja.NUEVA) nuevas[i] = true
                if (nuevas[i]) assertEquals("$d $i: una granja rehecha no se vuelve a quemar", Granja.NUEVA, e)
                if (e == Granja.ARDE) assertTrue("$d $i", hoyEs(m, "cevenas") || hoyEs(m, "cesar_gergovia"))
            }
        }
        assertTrue(nuevas.all { it })
    }

    /** La muralla: el tramo bajo hasta el 1 mar 2029; crece sin volver atrás; entera desde el 30 abr 2029. */
    @Test fun laMurallaSeRefuerza() {
        var antes = 0f
        cadaDia { d, m ->
            val o = EscenaGalia.obraDeLaMuralla(m)
            assertTrue("$d $o", o in 0f..1f)
            if (d.toString() <= "2029-03-01") assertEquals(d.toString(), 0f, o, 0.001f)
            if (d.toString() >= "2029-04-30") assertEquals(d.toString(), 1f, o, 0.001f)
            assertTrue("$d: la muralla no se deshace", o >= antes - 1e-4f); antes = o
        }
    }

    /** Los carros de los mercaderes: uno hasta el grito, ninguno hasta los mercaderes, y otra vez uno y luego dos. */
    @Test fun losCarrosDelComercio() {
        assertEquals(1, EscenaGalia.carros(momento("2028-06-01"))); assertEquals(0, EscenaGalia.carros(momento("2029-01-23")))
        assertEquals(0, EscenaGalia.carros(momento("2030-06-02"))); assertEquals(1, EscenaGalia.carros(momento("2030-06-03")))
        assertEquals(2, EscenaGalia.carros(momento("2031-12-31")))
        cadaDia { d, m -> if (d.toString() in "2029-01-23".."2030-06-02") assertEquals(d.toString(), 0, EscenaGalia.carros(m)) }
    }

    /** Cada día del cuento que deja algo a la vista lo deja ese día (su señal) y no el día de antes; todos aparecen entre 2026 y 2032. */
    @Test fun cadaDiaDelCuentoCambiaAlgo() {
        val vistos = HashSet<String>()
        cadaDia { d, m ->
            for ((id, senal) in EscenaGalia.SENAL_DE) if (hoyEs(m, id)) {
                vistos += id
                assertTrue("$d $id", senal in EscenaGalia.senales(m))
                val ayer = momento(d.minusDays(1).toString())
                if (EscenaGalia.SENAL_DE.none { (otro, s) -> s == senal && hoyEs(ayer, otro) }) assertFalse("$d $id", senal in EscenaGalia.senales(ayer))
            }
        }
        assertEquals(EscenaGalia.SENAL_DE.keys, vistos)
        // Y lo que dibuja cada señal, a su hora.
        assertTrue(EscenaGalia.muerdagoCortado(momento("2027-01-16"))); assertFalse(EscenaGalia.muerdagoCortado(momento("2027-01-15")))
        assertFalse(EscenaGalia.muerdagoCortado(momento("2030-01-12"))); assertFalse(EscenaGalia.muerdagoCortado(momento("2029-02-01")))
        assertEquals(2, EscenaGalia.hoguerasEnLaMeseta(momento("2029-02-12"))); assertEquals(3, EscenaGalia.hoguerasEnLaMeseta(momento("2029-05-20")))
        assertEquals(3, EscenaGalia.hoguerasEnLaMeseta(momento("2027-11-18", 21.0))); assertEquals(0, EscenaGalia.hoguerasEnLaMeseta(momento("2027-11-18", 13.0)))
        assertTrue(EscenaGalia.antorchas(momento("2029-01-23", 21.0))); assertFalse(EscenaGalia.antorchas(momento("2029-01-23", 13.0)))
        assertTrue(EscenaGalia.rayoEnElRobledal(momento("2027-07-01", 17.5))); assertFalse(EscenaGalia.rayoEnElRobledal(momento("2027-07-01", 7.0)))
        assertTrue(EscenaGalia.cieloLimpio(momento("2027-07-01", 20.0)))
        assertTrue(EscenaGalia.cabanaCerrada(momento("2028-10-18"))); assertFalse(EscenaGalia.guardia(momento("2028-10-18", 21.0)))
        assertTrue(EscenaGalia.estandartes(momento("2029-02-12"))); assertTrue(EscenaGalia.campamentos(momento("2029-05-12")))
        assertFalse(EscenaGalia.campamentos(momento("2029-05-23")))
    }

    /** La siembra y la siega, los días de `cosecha` (ninguno en 2029). */
    @Test fun laSiembraYLaSiega() {
        var siembras = 0; var siegas = 0
        cadaDia { d, m ->
            if (EscenaGalia.siembra(m)) { siembras++; assertTrue(d.toString(), d.monthValue == 3 && d.year != 2029) }
            if (EscenaGalia.siega(m)) { siegas++; assertTrue(d.toString(), d.monthValue == 7 && d.year != 2029) }
            assertFalse(d.toString(), EscenaGalia.siembra(m) && EscenaGalia.siega(m))
        }
        assertTrue(siembras >= 6 * 4 && siegas >= 6 * 8)
    }

    /** La niebla de la mañana: solo de 5:00 a 8:30, nunca con lluvia, tormenta, nieve o viento; la nieve en el suelo, solo cuando nieva. */
    @Test fun laNieblaYLaNieve() {
        assertTrue(EscenaGalia.nieblaDeLaManana(conClima("2027-10-20", 7.0, Clima.DESPEJADO)) > 0.5f)
        for (h in listOf(4.0, 9.0, 13.0, 21.0)) assertEquals("$h", 0f, EscenaGalia.nieblaDeLaManana(conClima("2027-10-20", h, Clima.DESPEJADO)), 0f)
        for (c in listOf(Clima.LLUVIA, Clima.TORMENTA, Clima.NIEVE, Clima.VIENTO)) assertEquals("$c", 0f, EscenaGalia.nieblaDeLaManana(conClima("2027-10-20", 7.0, c)), 0f)
        cadaDia { d, m ->
            val n = EscenaGalia.nieveEnElSuelo(m)
            assertEquals(d.toString(), m.ficha.clima == Clima.NIEVE, n > 0f)
            if (d.monthValue in 5..9) assertEquals(d.toString(), 0f, n, 0f)
            assertTrue(d.toString(), EscenaGalia.nieveEnLosMontes(m) in 0f..1f)
        }
        assertTrue(EscenaGalia.nieveEnElSuelo(momento("2028-01-20")) > 0.5f)                               // los lobos
    }

    /**
     * La luz del cuadro es una sola: cuando el disco del sol se ve (o asoma por un borde), está del mismo lado que la luz
     * con que se pintan las caras y se tienden las sombras; la luna alumbra desde donde la pone el motor.
     */
    @Test fun elSolYLaLunaEstanDondeDicenLasSombras() {
        var vistos = 0
        var d = LocalDate.of(2026, 1, 4)
        while (d.year <= 2032) {
            var h = 5.0
            while (h < 23.9) {
                val v = VistaGalia(conClima(d.toString(), h, Clima.DESPEJADO))
                val p = CamaraGalia.solEnElCielo(v.l)
                if (!v.sol.luna && p != null && v.sol.fuerza > 0.05f && abs(v.sol.dir.x) > 0.15f && abs(p.x - CamaraGalia.CX) > 20f) {
                    vistos++
                    assertEquals("$d $h: el disco y la luz", p.x > CamaraGalia.CX, v.sol.dir.x > 0f)
                    // La sombra cae del lado contrario.
                    val cae = v.sombraDe(Offset(200f, 250f), 20f)
                    assertEquals("$d $h: la sombra", p.x > CamaraGalia.CX, cae.x < 200f)
                }
                if (v.sol.luna && v.sol.fuerza > 0.05f) {
                    val q = v.l.luna(CamaraGalia.H)
                    if (abs(q.x - CamaraGalia.CX) > 20f) assertEquals("$d $h: la luna", q.x > CamaraGalia.CX, v.sol.dir.x > 0f)
                }
                h += 1.0 / 3.0
            }
            d = d.plusDays(23)
        }
        assertTrue(vistos > 100)
    }

    /** De noche, dos luces: la cálida (la puerta de la escuela, la hoguera de la guardia o los fuegos de las granjas) y la fría de la luna. */
    @Test fun deNocheHayDosLuces() {
        var d = LocalDate.of(2026, 1, 3)
        while (d.year <= 2032) {
            val m = conClima(d.toString(), 21.0, Clima.DESPEJADO); val v = VistaGalia(m)
            assertTrue("$d", v.lumbres > 0.3f)
            assertTrue("$d", !EscenaGalia.cabanaCerrada(m) || EscenaGalia.guardia(m) || LejosGalia.fuegosDeLasGranjas(v) > 0)
            assertTrue("$d", v.l.ambiente.blue > v.l.ambiente.red)
            d = d.plusDays(11)
        }
    }

    /** Nada del roble ni de la cabaña entra en la zona de los astros. */
    @Test fun nadaTapaLosAstros() {
        val astros = Rect(270f, 45f, 330f, 110f)
        assertFalse(RobleGalia.CAJA_MUERDAGO.overlaps(astros))
        for (x in 270..330 step 5) assertTrue("$x", RobleGalia.canto(x.toFloat()) < 45f)
    }

    @Test fun elGatoTieneSueloLuzYSusSitios() {
        fun valido(c: Color) = c.red in 0f..1f && c.green in 0f..1f && c.blue in 0f..1f && c.alpha == 1f
        val talla = EscenaGalia.tallaDelGato; val medio = Gatuno.MEDIO_LARGO * talla
        var d = LocalDate.of(2026, 1, 1)
        while (d.year <= 2032) {
            for (h in listOf(3.0, 7.0, 13.0, 17.5, 21.0)) {
                val m = momento(d.toString(), h); val anclas = EscenaGalia.anclas(m)
                val suelo = anclas.single { it.tipo == TipoAncla.SUELO }
                assertTrue("$d $h: el suelo es corto", suelo.hasta - suelo.x >= 2 * medio + 30f && suelo.hasta - suelo.x >= 110f)
                assertTrue("$d $h: el gato no cabe", suelo.y - Gatuno.ALTO * talla > 150f && suelo.y <= 285f)
                for (t in listOf(TipoAncla.MIRADOR, TipoAncla.OBJETO, TipoAncla.ABRIGO)) assertEquals("$d $h $t", 1, anclas.count { it.tipo == t })
                for (a in anclas) assertTrue("$d $h ${a.tipo}", a.x in 0f..ANCHO && a.y in 0f..ALTO)
                val estorbos = EscenaGalia.estorbos(m)
                for (x in estorbos) assertTrue("$d $h: lo plantado está fuera del suelo del gato", x in suelo.x..suelo.hasta)
                val quieto = gatoQuieto(suelo, anclas, talla, estorbos)
                assertEquals(AnimGato.SENTADO, quieto.anim)
                for (x in estorbos) assertTrue("$d $h: quieto encima de lo plantado", abs(quieto.x - x) >= medio)
                for (x in listOf(suelo.x, quieto.x, suelo.hasta)) {
                    val luz = EscenaGalia.luzDelGato(m, Offset(x, suelo.y))
                    for (c in listOf(Color(0xFFA09A8C), Color.White, Color.Black, Color(0xFF8E1B24))) assertTrue("$d $h: un color del gato no es válido", valido(luz.tono(c)))
                    assertTrue("$d $h: la luz del gato", luz.rayo.fuerza in 0f..1f && luz.rayo.contraste in 0f..1f && luz.rayo.ax.isFinite() && luz.rayo.ay.isFinite() && luz.noche in 0f..1f)
                }
            }
            d = d.plusDays(5)
        }
        // El día del muérdago, el manto queda dentro del suelo del gato y le deja sitio a un lado.
        val m = momento("2027-01-16"); val s = EscenaGalia.anclas(m).single { it.tipo == TipoAncla.SUELO }; val x = EscenaGalia.estorbos(m).single()
        assertTrue(maxOf(x - s.x, s.hasta - x) >= 2 * medio + 10f)
        assertEquals(1, EscenaGalia.anclas(m).count { it.tipo == TipoAncla.ADORNO })
    }

    @Test fun elMismoMomentoDaLoMismo() {
        val a = momento("2029-05-12", 21.0); val b = momento("2029-05-12", 21.0)
        assertEquals(EscenaGalia.senales(a), EscenaGalia.senales(b))
        assertEquals(EscenaGalia.anclas(a).map { it.x to it.y }, EscenaGalia.anclas(b).map { it.x to it.y })
        cadaDia { d, m -> assertTrue("$d", EscenaGalia.seMueve(m)) }
    }

    private val sePuedeDibujar: Boolean by lazy { runCatching { ImageBitmap(1, 1) }.isSuccess }

    /** El cuadro se dibuja entero (la parte quieta y la viva) en cada estado, a cada hora y con cada tiempo, sin lanzar nada. */
    @Test fun seDibujaEnCadaEstadoACadaHoraYConCadaTiempo() {
        Assume.assumeTrue("esta JVM no tiene con qué dibujar (se dibuja en el arnés)", sePuedeDibujar)
        val ancho = 190; val alto = (ancho * ALTO / ANCHO).toInt()
        val lienzoImg = Canvas(ImageBitmap(ancho, alto))
        val dias = mutableListOf("2027-01-16", "2027-02-08", "2027-03-29", "2027-07-01", "2027-07-14", "2027-11-18", "2028-01-20", "2028-10-18",
            "2029-01-23", "2029-02-12", "2029-02-24", "2029-04-15", "2029-05-05", "2029-05-20", "2030-01-12", "2031-06-01", "2032-02-01")
        val lugares = HashSet<Lugar>()
        cadaDia { d, m -> val l = EscenaGalia.lugar(m); if (l !in lugares) { lugares += l; dias += d.toString() } }
        for (dia in dias) for (h in listOf(4.0, 7.0, 13.0, 17.5, 18.67, 21.0, 23.5)) {
            val base = momento(dia, h)
            val climas = if (h == 7.0 || h == 21.0 || h == 13.0) listOf(base.ficha.clima) + Clima.entries else listOf(base.ficha.clima)
            for (clima in climas) {
                val m = Momento(base.ficha.copy(clima = clima), h)
                CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, lienzoImg, Size(ancho.toFloat(), alto.toFloat())) {
                    lienzo { with(EscenaGalia) { quieta(m) } }
                    lienzo { with(EscenaGalia) { viva(m, 3.7f) } }
                }
            }
        }
        assertEquals(Lugar.entries.toSet(), lugares)
    }
}
