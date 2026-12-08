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
import io.github.ruddy2003.vestigium.ui.escenas.AnimGato
import io.github.ruddy2003.vestigium.ui.escenas.EscenaNouveau
import io.github.ruddy2003.vestigium.ui.escenas.EscenaNouveau.Calle
import io.github.ruddy2003.vestigium.ui.escenas.EscenaNouveau.Metro
import io.github.ruddy2003.vestigium.ui.escenas.EscenaNouveau.Senal
import io.github.ruddy2003.vestigium.ui.escenas.Gatuno
import io.github.ruddy2003.vestigium.ui.escenas.HorasNouveau
import io.github.ruddy2003.vestigium.ui.escenas.MiradaNouveau
import io.github.ruddy2003.vestigium.ui.escenas.Momento
import io.github.ruddy2003.vestigium.ui.escenas.SitioNouveau
import io.github.ruddy2003.vestigium.ui.escenas.TipoAncla
import io.github.ruddy2003.vestigium.ui.escenas.VallaNouveau
import io.github.ruddy2003.vestigium.ui.escenas.escenaDe
import io.github.ruddy2003.vestigium.ui.escenas.gatoQuieto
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
 * El cuadro de Art nouveau (tanda S22: la esquina del taller de litografía de Marguerite, París 1898–1902) cuenta lo mismo
 * que su cuento: la calle de siempre y la de la Exposición, la entrada del metro por fechas, los carteles de la valla, lo
 * que deja cada día del cuento, la prensa con su caballo, las lámparas y los faroles de cada hora y el resplandor de la
 * Exposición salen de la ficha del día, y aquí se comparan con su calendario (`AnioG9.kt`) todos los días de 2026 a 2032.
 */
class EscenaNouveauPrueba {
    private fun momento(dia: String, hora: Double = 10.0) = Momento(FichaDelDia.de(dia, "litografa")!!, hora)
    private fun conClima(dia: String, hora: Double, clima: Clima) = momento(dia, hora).let { Momento(it.ficha.copy(clima = clima), hora) }
    private fun cadaDia(hora: Double = 10.0, hacer: (LocalDate, Momento) -> Unit) { var d = LocalDate.of(2026, 1, 1); while (d.year <= 2032) { hacer(d, momento(d.toString(), hora)); d = d.plusDays(1) } }
    private fun hoyEs(m: Momento, id: String) = m.ficha.especiales.any { it.dia.id == id }

    @Test fun laEscenaEsLaDeMarguerite() {
        assertEquals(listOf("litografa"), EscenaNouveau.vidas)
        assertEquals("nouveau", OtrasVidas.porId("litografa")!!.tema)
        assertTrue(escenaDe(TemaId.NOUVEAU) === EscenaNouveau)
    }

    /** La calle de la Exposición en sus fechas: el día que abre ya es suya; el día que cierra, ya no. Con ella, la torre lejos. */
    @Test fun laExposicionEnSusFechas() {
        val vistos = HashSet<Calle>()
        cadaDia { d, m ->
            val esperado = if (m.ficha.estado == "exposicion") Calle.EXPOSICION else Calle.DE_SIEMPRE
            assertEquals(d.toString(), esperado, EscenaNouveau.calle(m)); vistos += esperado
            assertEquals(d.toString(), esperado == Calle.EXPOSICION, EscenaNouveau.deFeria(m))
            assertEquals(d.toString(), esperado == Calle.EXPOSICION, Senal.BANDEROLAS in EscenaNouveau.senales(m))
            if (hoyEs(m, "abre_exposicion")) assertEquals(d.toString(), Calle.EXPOSICION, EscenaNouveau.calle(m))
            if (hoyEs(m, "cierra_exposicion")) { assertEquals(d.toString(), Calle.DE_SIEMPRE, EscenaNouveau.calle(m)); assertTrue(d.toString(), Senal.BANDEROLA_CAIDA in EscenaNouveau.senales(m)) }
        }
        assertEquals(Calle.entries.toSet(), vistos)
        assertEquals(Calle.DE_SIEMPRE, EscenaNouveau.calle(momento("2029-04-13"))); assertEquals(Calle.EXPOSICION, EscenaNouveau.calle(momento("2029-04-14")))
        assertEquals(Calle.EXPOSICION, EscenaNouveau.calle(momento("2029-11-11"))); assertEquals(Calle.DE_SIEMPRE, EscenaNouveau.calle(momento("2029-11-12")))
        // El cartel del pabellón sigue en la valla desde que ella lo ve hasta que cierra.
        assertFalse(Senal.CARTEL_DEL_PABELLON in EscenaNouveau.senales(momento("2029-04-19")))
        for (d in listOf("2029-04-20", "2029-07-01", "2029-11-11")) assertTrue(d, Senal.CARTEL_DEL_PABELLON in EscenaNouveau.senales(momento(d)))
        assertFalse(Senal.CARTEL_DEL_PABELLON in EscenaNouveau.senales(momento("2029-11-12")))
    }

    /** La entrada del metro por fechas: las obras lejos, en la esquina, la barandilla el día que abre y los faroles; nunca hacia atrás. */
    @Test fun elMetroPorFechas() {
        fun metro(dia: String) = EscenaNouveau.metro(momento(dia))
        assertEquals(Metro.NADA, metro("2027-10-03")); assertEquals(Metro.OBRAS_LEJOS, metro("2027-10-04"))
        assertEquals(Metro.OBRAS_LEJOS, metro("2028-10-09")); assertEquals(Metro.OBRAS_ESQUINA, metro("2028-10-10"))
        assertEquals(Metro.OBRAS_ESQUINA, metro("2029-07-18")); assertEquals(Metro.BARANDILLA, metro("2029-07-19"))
        assertEquals(Metro.BARANDILLA, metro("2030-03-17")); assertEquals(Metro.FAROLES, metro("2030-03-18"))
        assertEquals(Metro.FAROLES, metro("2032-06-01"))
        var antes = Metro.NADA; val vistos = HashSet<Metro>()
        cadaDia { d, m ->
            val metro = EscenaNouveau.metro(m); vistos += metro
            if (d.year in 2027..2032) { assertTrue("$d: el metro no va hacia atrás", metro.ordinal >= antes.ordinal); antes = metro }
            if (hoyEs(m, "abre_metro")) assertTrue(d.toString(), Senal.ADOQUINES_SUELTOS in EscenaNouveau.senales(m))
        }
        assertEquals(Metro.entries.toSet(), vistos)
    }

    /** La valla: los carteles se van pegando con los años, está llena en la Exposición y después le quedan menos. */
    @Test fun losCartelesDeLaValla() {
        fun cuantos(dia: String) = VallaNouveau.cuantos(momento(dia).arco("carteles"))
        assertTrue(cuantos("2027-03-01") < cuantos("2028-11-20"))
        assertTrue(cuantos("2028-11-20") < cuantos("2029-05-01"))
        assertTrue(cuantos("2029-12-01") < cuantos("2029-05-01"))
        cadaDia { d, m ->
            val n = VallaNouveau.cuantos(m.arco("carteles"))
            if (EscenaNouveau.calle(m) == Calle.EXPOSICION) assertEquals(d.toString(), VallaNouveau.cuantos(1f), n)
            assertTrue(d.toString(), n >= VallaNouveau.cuantos(0f))
            // El cubo de engrudo y la escalera de mano, solo los días de cartel nuevo.
            assertEquals(d.toString(), m.con("carteles"), Senal.CUBO_Y_ESCALERA in EscenaNouveau.senales(m))
        }
    }

    /** Cada día del cuento que deja algo a la vista lo deja ese día (su señal), y todos aparecen entre 2026 y 2032. */
    @Test fun cadaDiaDelCuentoCambiaAlgo() {
        val vistos = HashSet<String>()
        val siguen = setOf(Senal.BANDEROLAS, Senal.CARTEL_DEL_PABELLON)
        cadaDia { d, m ->
            for ((id, senal) in EscenaNouveau.SENAL_DE) if (hoyEs(m, id)) {
                vistos += id
                assertTrue("$d $id", senal in EscenaNouveau.senales(m))
                val ayer = momento(d.minusDays(1).toString())
                if (senal !in siguen && EscenaNouveau.SENAL_DE.none { (otro, s) -> s == senal && hoyEs(ayer, otro) })
                    assertFalse("$d $id", senal in EscenaNouveau.senales(ayer))
            }
        }
        assertEquals(EscenaNouveau.SENAL_DE.keys, vistos)
    }

    /** El día de la prensa, y solo ese, el carro bajo con su caballo (el único animal) en lugar del carro de mano. */
    @Test fun laPrensaYSuCaballoSoloSuDia() {
        var dias = 0
        cadaDia { d, m ->
            val prensa = MiradaNouveau(m, ligera = true).prensa
            assertEquals(d.toString(), hoyEs(m, "prensa_vapor"), prensa)
            if (prensa) {
                dias++
                val abrigo = EscenaNouveau.anclas(m).single { it.tipo == TipoAncla.ABRIGO }
                assertEquals(d.toString(), SitioNouveau.ABRIGO_PRENSA.x, abrigo.x, 0f)
                assertEquals(d.toString(), SitioNouveau.APOYO_PRENSA, SitioNouveau.apoyoCarro(m))
            } else assertEquals(d.toString(), SitioNouveau.APOYO_CARRO, SitioNouveau.apoyoCarro(m))
        }
        assertEquals(1, dias)
        assertTrue(MiradaNouveau(momento("2028-08-21")).prensa)
    }

    /** De noche, dos luces de color opuesto: la cálida de los faroles de gas y la fría de la luna (el ambiente azul). */
    @Test fun deNocheHayDosLuces() {
        var d = LocalDate.of(2026, 1, 3)
        while (d.year <= 2032) {
            val m = conClima(d.toString(), 22.5, Clima.DESPEJADO); val l = EscenaNouveau.luces(m)
            assertTrue("$d", l.noche > 0.5f)
            assertTrue("$d: sin la luz cálida", HorasNouveau.gas(m) > 0.5f)
            assertTrue("$d: sin la fría", l.ambiente.blue > l.ambiente.red)
            d = d.plusDays(11)
        }
    }

    /** Las luces de cada hora: la lámpara del taller, los faroles del metro y el resplandor de la Exposición. */
    @Test fun lasLucesDeCadaHora() {
        fun lampara(dia: String, h: Double) = HorasNouveau.lampara(momento(dia, h))
        assertEquals(0f, lampara("2027-05-12", 7.0), 0f); assertEquals(0f, lampara("2027-05-12", 19.5), 0f); assertEquals(0f, lampara("2027-05-12", 21.0), 0f)
        assertTrue(lampara("2027-05-12", 13.0) > 0f)
        assertEquals(1f, lampara("2030-01-30", 13.0), 0f)                     // la nieve: las lámparas todo el día
        assertEquals(1f, lampara("2030-07-08", 21.0), 0f)                     // el dibujo bajo la lluvia, hasta las diez
        assertEquals(0f, lampara("2030-07-08", 22.5), 0f)
        fun faroles(dia: String, h: Double) = momento(dia, h).let { HorasNouveau.farolesDelMetro(it, EscenaNouveau.metro(it), HorasNouveau.gas(it)) }
        assertEquals(0f, faroles("2030-03-17", 22.5), 0f); assertTrue(faroles("2030-03-18", 22.5) > 0.5f)
        assertEquals(0f, faroles("2031-07-08", 13.0), 0f); assertTrue(faroles("2030-07-08", 13.0) >= 0.85f)
        assertTrue(MiradaNouveau(momento("2030-07-08", 13.0)).hay(Senal.FAROLES_BAJO_LA_LLUVIA))
        fun feria(dia: String, h: Double) = HorasNouveau.feria(momento(dia, h))
        assertEquals(0f, feria("2029-05-20", 13.0), 0f); assertTrue(feria("2029-05-20", 22.5) > 0.5f); assertEquals(0f, feria("2029-05-20", 23.5), 0f)
        assertEquals(0f, feria("2029-12-20", 22.5), 0f); assertEquals(0f, feria("2028-05-20", 22.5), 0f)
        assertTrue(feria("2029-06-09", 22.5) > feria("2029-06-10", 22.5))  // la noche de la electricidad, más
    }

    @Test fun elGatoTieneSueloLuzYSusSitios() {
        fun valido(c: Color) = c.red in 0f..1f && c.green in 0f..1f && c.blue in 0f..1f && c.alpha == 1f
        val talla = EscenaNouveau.tallaDelGato; val medio = Gatuno.MEDIO_LARGO * talla
        var d = LocalDate.of(2026, 1, 1)
        while (d.year <= 2032) {
            for (h in listOf(3.0, 7.0, 13.0, 18.5, 21.0)) {
                val m = momento(d.toString(), h); val anclas = EscenaNouveau.anclas(m)
                val suelo = anclas.single { it.tipo == TipoAncla.SUELO }
                assertTrue("$d $h: el suelo es corto", suelo.hasta - suelo.x >= 2 * medio + 30f && suelo.hasta - suelo.x >= 110f)
                assertTrue("$d $h: el gato no cabe", suelo.y - Gatuno.ALTO * talla > 150f && suelo.y <= 285f)
                for (t in listOf(TipoAncla.MIRADOR, TipoAncla.OBJETO, TipoAncla.ABRIGO)) assertEquals("$d $h $t", 1, anclas.count { it.tipo == t })
                for (a in anclas) assertTrue("$d $h ${a.tipo}", a.x in 0f..ANCHO && a.y in 0f..ALTO)
                val quieto = gatoQuieto(suelo, anclas, talla, EscenaNouveau.estorbos(m))
                assertEquals(AnimGato.SENTADO, quieto.anim)
                for (x in listOf(suelo.x, quieto.x, suelo.hasta)) {
                    val luz = EscenaNouveau.luzDelGato(m, Offset(x, suelo.y))
                    for (c in listOf(Color(0xFFA09A8C), Color.White, Color.Black, Color(0xFF8E1B24))) assertTrue("$d $h: un color del gato no es válido", valido(luz.tono(c)))
                    assertTrue("$d $h: la luz del gato", luz.rayo.fuerza in 0f..1f && luz.rayo.contraste in 0f..1f && luz.rayo.ax.isFinite() && luz.rayo.ay.isFinite() && luz.noche in 0f..1f)
                }
            }
            d = d.plusDays(5)
        }
        // Los apoyos de los objetos: el chico en el alféizar o en el umbral; el grande, en la jamba; todos dentro del lienzo.
        for (q in listOf(SitioNouveau.SOPORTE_CHICO, SitioNouveau.UMBRAL, SitioNouveau.PIE_GRANDE, SitioNouveau.APOYO_GRANDE, SitioNouveau.APOYO_CARRO, SitioNouveau.APOYO_PRENSA, SitioNouveau.MIRADOR))
            assertTrue("$q", q.x in 0f..ANCHO && q.y in 0f..ALTO)
        val base = momento("2027-05-05").ficha
        for (o in listOf("piedra", "lapiz", "periodico")) {
            val objeto = EscenaNouveau.anclas(Momento(base.copy(objeto = o), 13.0)).single { it.tipo == TipoAncla.OBJETO }
            assertEquals(o, if (o == "piedra") SitioNouveau.APOYO_GRANDE.x else SitioNouveau.SOPORTE_CHICO.x, objeto.x, 0f)
        }
    }

    @Test fun losObjetosSonLosDelCalendario() {
        val delCalendario = sortedSetOf<String>()
        cadaDia { _, m -> m.ficha.objeto?.let { delCalendario += it } }
        assertTrue(delCalendario.containsAll(EscenaNouveau.GRANDES))
        for (o in delCalendario) assertEquals(o, o in EscenaNouveau.GRANDES, EscenaNouveau.esGrande(Momento(momento("2027-05-05").ficha.copy(objeto = o), 13.0)))
    }

    @Test fun elMismoMomentoDaLoMismo() {
        val a = momento("2029-06-09", 22.5); val b = momento("2029-06-09", 22.5)
        assertEquals(EscenaNouveau.senales(a), EscenaNouveau.senales(b))
        assertEquals(EscenaNouveau.anclas(a).map { it.x to it.y }, EscenaNouveau.anclas(b).map { it.x to it.y })
        assertEquals(HorasNouveau.feria(a), HorasNouveau.feria(b), 0f)
        assertEquals(EscenaNouveau.luces(a).ambiente, EscenaNouveau.luces(b).ambiente)
    }

    private val sePuedeDibujar: Boolean by lazy { runCatching { ImageBitmap(1, 1) }.isSuccess }

    /** El cuadro se dibuja entero (la parte quieta y la viva) en cada estado, cada día del cuento, a cada hora y con cada tiempo, sin lanzar nada. */
    @Test fun seDibujaEnCadaEstadoACadaHoraYConCadaTiempo() {
        Assume.assumeTrue("esta JVM no tiene con qué dibujar (se dibuja en el arnés)", sePuedeDibujar)
        val ancho = 190; val alto = (ancho * ALTO / ANCHO).toInt()
        val lienzoImg = Canvas(ImageBitmap(ancho, alto))
        val dias = mutableListOf("2027-05-12", "2027-01-20", "2027-10-25", "2029-05-20", "2030-07-12")
        // Un día de cada metro, de cada calle y cada día del cuento con señal.
        val metros = HashSet<Metro>(); val calles = HashSet<Calle>()
        cadaDia { d, m ->
            val metro = EscenaNouveau.metro(m); val calle = EscenaNouveau.calle(m)
            if (metro !in metros) { metros += metro; dias += d.toString() }
            if (calle !in calles) { calles += calle; dias += d.toString() }
            if (EscenaNouveau.SENAL_DE.keys.any { hoyEs(m, it) }) dias += d.toString()
        }
        for (dia in dias.distinct()) for (h in listOf(4.0, 7.0, 13.0, 18.5, 21.0, 23.5)) {
            val base = momento(dia, h)
            val climas = if (h == 13.0 || h == 21.0) listOf(base.ficha.clima) + Clima.entries else listOf(base.ficha.clima)
            for (clima in climas) {
                val m = Momento(base.ficha.copy(clima = clima), h)
                CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, lienzoImg, Size(ancho.toFloat(), alto.toFloat())) {
                    lienzo { with(EscenaNouveau) { quieta(m) } }
                    lienzo { with(EscenaNouveau) { viva(m, 3.7f) } }
                }
            }
        }
        assertEquals(Metro.entries.toSet(), metros)
    }
}
