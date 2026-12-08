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
import io.github.ruddy2003.vestigium.ui.escenas.CamaraColonos
import io.github.ruddy2003.vestigium.ui.escenas.ClaroColonos
import io.github.ruddy2003.vestigium.ui.escenas.EdificiosColonos
import io.github.ruddy2003.vestigium.ui.escenas.EscenaColonos
import io.github.ruddy2003.vestigium.ui.escenas.EscenaColonos.Lugar
import io.github.ruddy2003.vestigium.ui.escenas.EscenaColonos.Maiz
import io.github.ruddy2003.vestigium.ui.escenas.EscenaColonos.Muro
import io.github.ruddy2003.vestigium.ui.escenas.EscenaColonos.Senal
import io.github.ruddy2003.vestigium.ui.escenas.EscenaColonos.Torre
import io.github.ruddy2003.vestigium.ui.escenas.Gatuno
import io.github.ruddy2003.vestigium.ui.escenas.HorasColonos
import io.github.ruddy2003.vestigium.ui.escenas.HorasColonos.Bombilla
import io.github.ruddy2003.vestigium.ui.escenas.MiradaColonos
import io.github.ruddy2003.vestigium.ui.escenas.Momento
import io.github.ruddy2003.vestigium.ui.escenas.ObjetosColonos
import io.github.ruddy2003.vestigium.ui.escenas.TipoAncla
import io.github.ruddy2003.vestigium.ui.escenas.escenaDe
import io.github.ruddy2003.vestigium.ui.escenas.gatoQuieto
import io.github.ruddy2003.vestigium.ui.escenas.lienzo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ALTO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.FichaDelDia
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assume
import org.junit.Test
import java.time.LocalDate
import kotlin.math.abs

/**
 * El cuadro de Colonos (tanda S19: El Remanso, desde el escalón de Ruth) cuenta lo mismo que su cuento: dónde está (el
 * pueblo, el auxilio, el asedio y el encierro), el muro por fechas, el maíz, la torre, lo que queda desde su día, las
 * bombillas de cada hora, la sombra de la tarde que sube, la nieve en el suelo y las señales de cada día del cuento salen
 * de la ficha del día, y aquí se comparan con su calendario (`AnioG8.kt`) todos los días de 2026 a 2032.
 */
class EscenaColonosPrueba {
    private fun momento(dia: String, hora: Double = 10.0) = Momento(FichaDelDia.de(dia, "colona")!!, hora)
    private fun conClima(dia: String, hora: Double, clima: Clima) = momento(dia, hora).let { Momento(it.ficha.copy(clima = clima), hora) }
    private fun cadaDia(hora: Double = 10.0, hacer: (LocalDate, Momento) -> Unit) { var d = LocalDate.of(2026, 1, 1); while (d.year <= 2032) { hacer(d, momento(d.toString(), hora)); d = d.plusDays(1) } }
    private fun hoyEs(m: Momento, id: String) = m.ficha.especiales.any { it.dia.id == id }

    @Test fun laEscenaEsLaDeRuth() {
        assertEquals(listOf("colona"), EscenaColonos.vidas)
        assertEquals("colonos", OtrasVidas.porId("colona")!!.tema)
        assertTrue(escenaDe(TemaId.COLONOS) === EscenaColonos)
    }

    /** Los estados en sus fechas: el día que empieza cada uno ya es suyo; el día que se acaba, ya no. Solo el auxilio es provisional. */
    @Test fun estaDondeDiceElCalendario() {
        val vistos = HashSet<Lugar>()
        cadaDia { d, m ->
            val esperado = when (m.ficha.estado) { "auxilio" -> Lugar.AUXILIO; "asedio" -> Lugar.ASEDIO; "encierro" -> Lugar.ENCIERRO; else -> Lugar.PUEBLO }
            assertEquals(d.toString(), esperado, EscenaColonos.lugar(m)); vistos += esperado
            assertEquals(d.toString(), esperado == Lugar.AUXILIO, EscenaColonos.provisional(m))
            if (hoyEs(m, "asedio")) assertEquals(d.toString(), Lugar.ASEDIO, EscenaColonos.lugar(m))
            if (hoyEs(m, "fin_asedio")) assertEquals(d.toString(), Lugar.PUEBLO, EscenaColonos.lugar(m))
            if (hoyEs(m, "ventisca")) assertEquals(d.toString(), Lugar.ENCIERRO, EscenaColonos.lugar(m))
            if (hoyEs(m, "abren_camino")) assertEquals(d.toString(), Lugar.PUEBLO, EscenaColonos.lugar(m))
        }
        assertEquals(Lugar.entries.toSet(), vistos)
    }

    /**
     * El muro por épocas, con sus fechas de cambio: el hueco hasta `muro_este`; las tablas; un día ardiendo; quemado hasta
     * la piedra; la piedra por tramos (cuánta, según el arco) y terminado desde `muro_listo`, también cuando el calendario
     * repite la temporada 5. El asedio tiene sus dos tramos: con las tablas enteras antes del incendio y quemado después.
     */
    @Test fun elMuroPorFechas() {
        fun muro(dia: String) = EscenaColonos.muro(momento(dia))
        assertEquals(Muro.HUECO, muro("2027-11-14")); assertEquals(Muro.TABLAS, muro("2027-11-15"))
        assertEquals(Muro.TABLAS, muro("2029-08-01")); assertEquals(Muro.ARDE, muro("2029-08-02")); assertEquals(Muro.QUEMADO, muro("2029-08-03"))
        assertEquals(Muro.QUEMADO, muro("2029-10-14")); assertEquals(Muro.PIEDRA, muro("2029-10-15"))
        assertEquals(Muro.PIEDRA, muro("2031-08-24")); assertEquals(Muro.TERMINADO, muro("2031-08-25"))
        var antes = Muro.HUECO; val enElAsedio = HashSet<Muro>(); var piedra = 0f
        cadaDia { d, m ->
            val muro = EscenaColonos.muro(m)
            if (d.year in 2027..2031) { assertTrue("$d: el muro no va hacia atrás", muro.ordinal >= antes.ordinal); antes = muro }
            if (d.year == 2032) assertEquals(d.toString(), Muro.TERMINADO, muro)
            if (EscenaColonos.lugar(m) == Lugar.ASEDIO) enElAsedio += muro
            val p = EscenaColonos.piedraHecha(m)
            when (muro) {
                Muro.HUECO, Muro.TABLAS, Muro.ARDE, Muro.QUEMADO -> assertEquals(d.toString(), 0f, p, 0f)
                Muro.PIEDRA -> { assertTrue(d.toString(), p in 0f..1f); assertTrue("$d: la piedra no se deshace", p >= piedra - 1e-4f); piedra = p }
                Muro.TERMINADO -> assertEquals(d.toString(), 1f, p, 0f)
            }
            assertEquals(d.toString(), muro == Muro.HUECO, EscenaColonos.carroVolcado(m))
            assertEquals(d.toString(), muro == Muro.PIEDRA, EscenaColonos.carretilla(m))
            if (muro == Muro.QUEMADO) assertTrue(d.toString(), EscenaColonos.huecosEnLoQuemado(m))
        }
        assertTrue("el asedio empieza con las tablas enteras", Muro.TABLAS in enElAsedio)
        assertTrue("y acaba con el muro quemado", Muro.QUEMADO in enElAsedio || Muro.ARDE in enElAsedio)
        assertTrue("la piedra llega a hacerse", piedra > 0.3f)
    }

    /** El maíz y sus tramos: la siembra y la cosecha (la misma clave, días distintos), la granizada de 2028 y lo ralo después. */
    @Test fun elMaizYSusTramos() {
        val vistos = HashSet<Maiz>()
        cadaDia { d, m ->
            val maiz = EscenaColonos.maiz(m); vistos += maiz
            val alto = EscenaColonos.alturaDelMaiz(m)
            assertTrue("$d: $alto", alto in 0f..2.7f)
            if (hoyEs(m, "siembra")) assertEquals(d.toString(), Maiz.SURCOS, maiz)
            if (hoyEs(m, "cosecha")) { assertEquals(d.toString(), Maiz.COSECHA, maiz); assertTrue(d.toString(), Senal.COSTALES_DE_MAIZ in EscenaColonos.senales(m)) }
            if (maiz == Maiz.TUMBADO) assertTrue(d.toString(), d.year == 2028 && d.toString() >= "2028-07-08" && d.toString() < "2028-07-29")
            when (maiz) {
                Maiz.TIERRA, Maiz.SURCOS -> assertEquals(d.toString(), 0f, alto, 0f)
                Maiz.ALTO, Maiz.SECO, Maiz.TUMBADO -> assertTrue(d.toString(), alto >= 0.4f)
                Maiz.BROTES, Maiz.COSECHA, Maiz.RASTROJO -> assertTrue(d.toString(), alto > 0f && alto < 1.2f)
            }
        }
        assertEquals(Maiz.entries.toSet(), vistos)
        assertEquals(Maiz.TUMBADO, EscenaColonos.maiz(momento("2028-07-08"))); assertTrue(Senal.GRANIZO_EN_EL_SUELO in EscenaColonos.senales(momento("2028-07-08")))
        assertTrue(EscenaColonos.ralo(momento("2028-08-10"))); assertFalse(EscenaColonos.ralo(momento("2027-08-10")))
        assertEquals(Maiz.TIERRA, EscenaColonos.maiz(momento("2028-01-20"))); assertEquals(Maiz.ALTO, EscenaColonos.maiz(momento("2027-07-16")))
    }

    /** La torre del agua: nada, a medio levantar desde el 1 de agosto de 2028 y terminada desde `torre_agua`. */
    @Test fun laTorreDelAgua() {
        assertEquals(Torre.NADA, EscenaColonos.torre(momento("2028-07-31"))); assertEquals(Torre.A_MEDIO, EscenaColonos.torre(momento("2028-08-01")))
        assertEquals(Torre.TERMINADA, EscenaColonos.torre(momento("2028-10-25"))); assertEquals(Torre.TERMINADA, EscenaColonos.torre(momento("2032-03-01")))
        cadaDia { d, m ->
            val t = EscenaColonos.torre(m)
            if (d.year <= 2027) assertEquals(d.toString(), Torre.NADA, t)
            if (d.year >= 2029) assertEquals(d.toString(), Torre.TERMINADA, t)
        }
    }

    /** Lo que queda desde su día. */
    @Test fun loQueQuedaDesdeSuDia() {
        assertFalse(EscenaColonos.tablaDeLaFlecha(momento("2027-11-14"))); assertTrue(EscenaColonos.tablaDeLaFlecha(momento("2027-11-15")))
        assertFalse(EscenaColonos.tablaDeLaFlecha(momento("2031-08-25")))
        assertFalse(EscenaColonos.pozo(momento("2028-12-09"))); assertTrue(EscenaColonos.pozo(momento("2028-12-10")))
        assertFalse(EscenaColonos.bancoYSombrero(momento("2029-08-02"))); assertTrue(EscenaColonos.bancoYSombrero(momento("2029-08-03")))
        assertFalse(EscenaColonos.alambreEnLaMilpa(momento("2030-03-27"))); assertTrue(EscenaColonos.alambreEnLaMilpa(momento("2030-03-28")))
        assertFalse(EscenaColonos.casaDeGabinoVacia(momento("2030-07-11"))); assertTrue(EscenaColonos.casaDeGabinoVacia(momento("2030-07-12")))
        assertFalse(EscenaColonos.casaNueva(momento("2031-04-04"))); assertTrue(EscenaColonos.casaNueva(momento("2031-04-05")))
        assertFalse(EscenaColonos.mula(momento("2028-04-27"))); assertTrue(EscenaColonos.mula(momento("2028-04-28")))
        cadaDia { d, m ->
            if (EscenaColonos.lugar(m) == Lugar.AUXILIO) { assertFalse(d.toString(), EscenaColonos.mula(m)); assertFalse(d.toString(), EscenaColonos.carro(m)) }
            if (EscenaColonos.lugar(m) == Lugar.ENCIERRO) assertFalse(d.toString(), EscenaColonos.mula(m))
        }
    }

    /** Las bombillas a cada hora: las tres de la tarde a las 22:30; la de la radio antes del alba; ninguna en el asedio; la de la casa común una hora en el encierro. */
    @Test fun lasBombillasACadaHora() {
        val tres = setOf(Bombilla.PLAZA, Bombilla.PORTON, Bombilla.RADIO)
        fun en(dia: String, h: Double) = HorasColonos.bombillas(momento(dia, h))
        assertEquals(tres, en("2027-07-16", 21.0)); assertEquals(tres, en("2027-07-16", 20.0)); assertEquals(emptySet<Bombilla>(), en("2027-07-16", 23.0))
        assertEquals(emptySet<Bombilla>(), en("2027-07-16", 13.0)); assertEquals(setOf(Bombilla.RADIO), en("2027-07-16", 5.75))
        assertEquals(tres, en("2027-12-31", 23.5)); assertEquals(tres, en("2028-01-01", 3.0)); assertEquals(tres, en("2027-06-21", 23.5))
        var asedio = 0; var encierro = 0
        cadaDia(21.0) { d, m ->
            when (EscenaColonos.lugar(m)) {
                Lugar.ASEDIO -> { asedio++; assertEquals(d.toString(), emptySet<Bombilla>(), HorasColonos.bombillas(m)) }
                Lugar.ENCIERRO -> { encierro++; assertEquals(d.toString(), setOf(Bombilla.COMUN), HorasColonos.bombillas(m)); assertEquals(d.toString(), emptySet<Bombilla>(), HorasColonos.bombillas(momento(d.toString(), 22.0))) }
                Lugar.PUEBLO, Lugar.AUXILIO -> assertEquals(d.toString(), tres, HorasColonos.bombillas(m))
            }
        }
        assertTrue(asedio > 0 && encierro > 0)
    }

    /**
     * La sombra de la tarde sube (ronda de exteriores: la de la casa de Ruth, con el sol detrás y a la izquierda): de las 16:30 a las 18:00
     * cubre, hora a hora, más de la plaza que se ve (entre el altillo y el pie del muro), hasta pasar de la mitad; por la
     * mañana, a mediodía y hasta las 15:00 se queda en el patio (el tejadillo), sin llegar a la plaza. La punta de la antena
     * se queda con la última luz: está al sol mientras quede algo al sol, hay un rato en que es lo único (el patio y la
     * fogata ya en sombra), también sin torre (2027), y luego, nada. Con el cielo cubierto, ni sol, ni sombra de la tarde,
     * ni sombras arrojadas; por la mañana despejada, el sol de enfrente tiende la del muro.
     */
    @Test fun laSombraDeLaTardeSube() {
        val dia = "2029-06-20"
        fun mirada(d: String, h: Double, clima: Clima = Clima.DESPEJADO) = MiradaColonos(conClima(d, h, clima))
        fun linea(v: MiradaColonos) = CamaraColonos.lineaDeLaSombra(v.sol) { CamaraColonos.plaza(it) }
        // Cuánto de la plaza que se ve queda en la sombra de la casa, de 0 a 1 (una rejilla del lienzo).
        fun enSombra(v: MiradaColonos): Float {
            var n = 0; var total = 0
            for (y in 150 until 238 step 2) {
                val z = CamaraColonos.zDeLaPlaza(y.toFloat()); if (z > 10.6f) continue
                for (x in 0 until 380 step 6) { total++; if (CamaraColonos.plaza(z) < CamaraColonos.sombraDeLaCasa(CamaraColonos.xEn(x.toFloat(), z), z, v.sol)) n++ }
            }
            return n.toFloat() / total
        }
        var antes = -1f
        for (h in listOf(16.5, 17.0, 17.5, 18.0)) {
            val v = mirada(dia, h); assertTrue("$h", v.tarde && v.sol.fuerza > 0.1f)
            val s = enSombra(v); assertTrue("$h: la sombra no sube ($s, antes $antes)", s > antes); antes = s
        }
        assertTrue("a las 18:00 la sombra no llega a media plaza ($antes)", antes > 0.5f)
        for (h in listOf(9.0, 11.0, 12.5, 13.5, 15.0)) assertEquals("$h: la sombra ya llega a la plaza", 0f, enSombra(mirada(dia, h)), 0f)
        // Lo alumbrado: el patio, la fogata y la punta de la antena (por lo bajo: el pie del mástil está en el techo).
        fun alumbrados(d: String, h: Double): Set<String> {
            val v = mirada(d, h); if (!v.tarde) return emptySet()
            fun luz(x: Float, y: Float, z: Float) = y > CamaraColonos.sombraDeLaCasa(x, z, v.sol)
            val f = ClaroColonos.FOGATA; val a = EdificiosColonos.ANTENA
            return buildSet {
                if (luz(0.5f, 0.05f, 2f)) add("patio")
                if (luz(f.x, CamaraColonos.plaza(f.y) + 0.05f, f.y)) add("fogata")
                if (luz(a.x, CamaraColonos.plaza(a.y) + EdificiosColonos.ANTENA_ALTO, a.y)) add("antena")
            }
        }
        for (d in listOf(dia, "2027-06-20")) {
            var soloLaAntena = false; var nada = false; var h = 15.0
            while (h <= 21.0) {
                val a = alumbrados(d, h)
                if (a.isNotEmpty()) { assertTrue("$d $h: la antena se apaga antes que lo de abajo ($a)", "antena" in a); assertFalse("$d $h: vuelve la luz ($a)", nada) }
                if (a == setOf("antena")) soloLaAntena = true
                if (a.isEmpty()) nada = true
                h += 1.0 / 30.0
            }
            assertTrue("$d: la antena nunca es lo último al sol", soloLaAntena); assertTrue(d, nada)
        }
        // La casa tapa el patio por la tarde.
        for (h in listOf(15.0, 17.5, 18.5)) assertFalse("$h", "patio" in alumbrados(dia, h))
        // Con el cielo cubierto, ni sol, ni sombra de la tarde, ni sombra del muro, ni sombras arrojadas.
        for (clima in listOf(Clima.LLUVIA, Clima.TORMENTA, Clima.NIEVE, Clima.NIEBLA)) for (hh in listOf(7.0, 13.0, 17.5)) {
            val v = mirada(dia, hh, clima)
            assertEquals("$clima $hh", 0f, v.sol.fuerza, 0f)
            assertFalse("$clima $hh", v.tarde)
            assertNull("$clima $hh", linea(v))
            assertEquals("$clima $hh", -99f, CamaraColonos.sombraDeLaCasa(0.5f, 2f, v.sol), 0f)
        }
        // Por la mañana despejada, el sol de enfrente (a contraluz del muro): la sombra larga del muro, hacia quien mira.
        val v7 = mirada(dia, 7.0)
        assertTrue("${v7.sol.dir.z} ${v7.sol.fuerza}", v7.sol.dir.z > 0.02f && v7.sol.fuerza > 0.3f && !v7.tarde)
    }

    /** La nieve en el suelo: nada en verano; la del encierro, entera; con `jauria` y `abren_camino`, aunque el día salga nublado. */
    @Test fun laNieveEnElSuelo() {
        var encierro = 0; var jauria = 0
        cadaDia { d, m ->
            val n = EscenaColonos.nieveEnElSuelo(m)
            assertTrue(d.toString(), n in 0f..1f)
            if (d.monthValue in 5..9) assertEquals(d.toString(), 0f, n, 0f)
            if (EscenaColonos.lugar(m) == Lugar.ENCIERRO) { encierro++; assertEquals(d.toString(), 1f, n, 0f) }
            if (hoyEs(m, "abren_camino")) assertEquals(d.toString(), 1f, n, 0f)
            if (hoyEs(m, "jauria")) { jauria++; assertTrue(d.toString(), n >= 0.85f * (if (m.ficha.clima == Clima.LLUVIA || m.ficha.clima == Clima.TORMENTA) 0.45f else 1f) - 1e-4f) }
        }
        assertTrue(encierro > 0); assertTrue(jauria > 0)
        // El encierro sigue enterrado los días despejados.
        cadaDia { d, m -> if (EscenaColonos.lugar(m) == Lugar.ENCIERRO) assertEquals(d.toString(), 1f, EscenaColonos.nieveEnElSuelo(Momento(m.ficha.copy(clima = Clima.DESPEJADO), 13.0)), 0f) }
    }

    /** De noche, dos luces de color opuesto: la cálida de las bombillas (o de la fogata, o de la puerta) y la fría de la luna o de la nieve. */
    @Test fun deNocheHayDosLuces() {
        var d = LocalDate.of(2026, 1, 3)
        while (d.year <= 2032) {
            val m = conClima(d.toString(), 21.0, Clima.DESPEJADO); val l = EscenaColonos.luces(m)
            // En el asedio no hay bombillas ni fogata («un pueblo con luz es un blanco»): la cálida son las hogueras de fuera, en el llano.
            val calida = HorasColonos.bombillas(m).isNotEmpty() || HorasColonos.luzDeDentro(m) > 0.3f ||
                HorasColonos.fogata(m) != HorasColonos.Fogata.APAGADA || EscenaColonos.lugar(m) == Lugar.ASEDIO
            assertTrue("$d", calida)
            assertTrue("$d", l.noche > 0.5f)
            // La fría: el ambiente de la noche, azul (más azul que rojo).
            assertTrue("$d", l.ambiente.blue > l.ambiente.red)
            d = d.plusDays(11)
        }
    }

    /** Cada día del cuento que deja algo a la vista lo deja ese día (su señal), y todos aparecen entre 2026 y 2032. */
    @Test fun cadaDiaDelCuentoCambiaAlgo() {
        val vistos = HashSet<String>()
        cadaDia { d, m ->
            for ((id, senal) in EscenaColonos.SENAL_DE) if (hoyEs(m, id)) {
                vistos += id
                assertTrue("$d $id", senal in EscenaColonos.senales(m))
                val ayer = momento(d.minusDays(1).toString())
                val siguen = setOf(Senal.CADENAS, Senal.PASILLOS, Senal.CARRETILLA_Y_PIEDRAS, Senal.BANCO_Y_SOMBRERO, Senal.ALAMBRE_EN_LA_PUERTA, Senal.PUERTA_DE_GABINO_ATADA, Senal.PUERTA_CON_TRANCA, Senal.TRAPO_NEGRO, Senal.MANTAS_DE_COLORES, Senal.RADIO_EN_LA_PLAZA, Senal.PORTON_ABIERTO)
                if (senal !in siguen && EscenaColonos.SENAL_DE.none { (otro, s) -> s == senal && hoyEs(ayer, otro) })
                    assertFalse("$d $id", senal in EscenaColonos.senales(ayer))
            }
        }
        assertEquals(EscenaColonos.SENAL_DE.keys, vistos)
    }

    @Test fun elGatoTieneSueloLuzYSusSitios() {
        fun valido(c: Color) = c.red in 0f..1f && c.green in 0f..1f && c.blue in 0f..1f && c.alpha == 1f
        val talla = EscenaColonos.tallaDelGato; val medio = Gatuno.MEDIO_LARGO * talla
        var d = LocalDate.of(2026, 1, 1)
        while (d.year <= 2032) {
            for (h in listOf(3.0, 7.0, 13.0, 18.5, 21.0)) {
                val m = momento(d.toString(), h); val anclas = EscenaColonos.anclas(m)
                val suelo = anclas.single { it.tipo == TipoAncla.SUELO }
                assertTrue("$d $h: el suelo es corto", suelo.hasta - suelo.x >= 2 * medio + 30f && suelo.hasta - suelo.x >= 110f)
                assertTrue("$d $h: el gato no cabe", suelo.y - Gatuno.ALTO * talla > 150f && suelo.y <= 285f)
                for (t in listOf(TipoAncla.MIRADOR, TipoAncla.OBJETO, TipoAncla.ABRIGO)) assertEquals("$d $h $t", 1, anclas.count { it.tipo == t })
                for (a in anclas) assertTrue("$d $h ${a.tipo}", a.x in 0f..ANCHO && a.y in 0f..ALTO)
                val estorbos = EscenaColonos.estorbos(m)
                for (x in estorbos) assertTrue("$d $h: lo plantado está fuera del suelo del gato", x in suelo.x..suelo.hasta)
                val quieto = gatoQuieto(suelo, anclas, talla, estorbos)
                assertEquals(AnimGato.SENTADO, quieto.anim)
                for (x in estorbos) assertTrue("$d $h: quieto encima de lo plantado", abs(quieto.x - x) >= medio)
                for (x in listOf(suelo.x, quieto.x, suelo.hasta)) {
                    val luz = EscenaColonos.luzDelGato(m, Offset(x, suelo.y))
                    for (c in listOf(Color(0xFFA09A8C), Color.White, Color.Black, Color(0xFF8E1B24))) assertTrue("$d $h: un color del gato no es válido", valido(luz.tono(c)))
                    assertTrue("$d $h: la luz del gato", luz.rayo.fuerza in 0f..1f && luz.rayo.contraste in 0f..1f && luz.rayo.ax.isFinite() && luz.rayo.ay.isFinite() && luz.noche in 0f..1f)
                }
            }
            d = d.plusDays(5)
        }
        // El tramo libre: el saco de sal y la caja del cereal caen dentro, y queda sitio a un lado.
        cadaDia { dd, m -> if (EscenaColonos.estorbos(m).isNotEmpty()) { val s = EscenaColonos.anclas(m).single { it.tipo == TipoAncla.SUELO }; val x = EscenaColonos.estorbos(m).single(); assertTrue(dd.toString(), maxOf(x - s.x, s.hasta - x) >= 2 * medio + 10f) } }
    }

    @Test fun losObjetosSonLosDelCalendarioYNoSalenDosVeces() {
        val delCalendario = sortedSetOf<String>()
        cadaDia { _, m -> m.ficha.objeto?.let { delCalendario += it } }
        assertEquals(ObjetosColonos.TODOS.toSortedSet(), delCalendario)
        assertTrue(ObjetosColonos.TODOS.containsAll(ObjetosColonos.GRANDES + ObjetosColonos.YA_EN_EL_CUADRO))
        val base = momento("2027-05-05").ficha
        for (pieza in ObjetosColonos.YA_EN_EL_CUADRO) assertEquals(pieza, pieza !in ObjetosColonos.DIBUJADOS, ObjetosColonos.elCuadroPinta(Momento(base.copy(objeto = pieza), 13.0), pieza))
        for (o in ObjetosColonos.TODOS) assertEquals(o, o in ObjetosColonos.GRANDES, ObjetosColonos.esGrande(Momento(base.copy(objeto = o), 13.0)))
    }

    @Test fun elMismoMomentoDaLoMismo() {
        val a = momento("2027-05-05", 13.0); val b = momento("2027-05-05", 13.0)
        assertEquals(EscenaColonos.senales(a), EscenaColonos.senales(b))
        assertEquals(EscenaColonos.anclas(a).map { it.x to it.y }, EscenaColonos.anclas(b).map { it.x to it.y })
        assertEquals(EscenaColonos.nieveEnElSuelo(momento("2028-01-20")), EscenaColonos.nieveEnElSuelo(momento("2028-01-20")), 0f)
        cadaDia { d, m -> assertTrue("$d", EscenaColonos.seMueve(m)) }
    }

    private val sePuedeDibujar: Boolean by lazy { runCatching { ImageBitmap(1, 1) }.isSuccess }

    /** El cuadro se dibuja entero (la parte quieta y la viva) en cada estado, a cada hora, con cada tiempo y con cada objeto, sin lanzar nada. */
    @Test fun seDibujaEnCadaEstadoACadaHoraYConCadaTiempo() {
        Assume.assumeTrue("esta JVM no tiene con qué dibujar (se dibuja en el arnés)", sePuedeDibujar)
        val ancho = 190; val alto = (ancho * ALTO / ANCHO).toInt()
        val lienzoImg = Canvas(ImageBitmap(ancho, alto))
        val dias = mutableListOf("2027-07-16", "2027-01-15", "2027-01-01", "2027-11-15", "2028-07-08", "2028-09-01", "2028-12-10", "2029-08-02", "2029-08-20", "2030-01-10", "2030-07-12", "2031-04-05", "2031-08-25", "2032-02-01")
        // Un día de cada estado (del calendario, para no depender de fechas sueltas).
        val lugares = HashSet<Lugar>()
        cadaDia { d, m -> val l = EscenaColonos.lugar(m); if (l !in lugares) { lugares += l; dias += d.toString() } }
        for (dia in dias) for (h in listOf(4.0, 7.0, 13.0, 18.5, 21.0, 23.5)) {
            val base = momento(dia, h)
            val climas = if (h == 7.0 || h == 21.0 || h == 13.0) listOf(base.ficha.clima) + Clima.entries else listOf(base.ficha.clima)
            for (o in ObjetosColonos.TODOS + listOf(null)) for (clima in climas) {
                if (clima != base.ficha.clima && o != null) continue
                if (o != null && h != 13.0) continue
                val m = Momento(base.ficha.copy(objeto = o, clima = clima), h)
                CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, lienzoImg, Size(ancho.toFloat(), alto.toFloat())) {
                    lienzo { with(EscenaColonos) { quieta(m) } }
                    lienzo { with(EscenaColonos) { viva(m, 3.7f) } }
                }
            }
        }
        assertEquals(Lugar.entries.toSet(), lugares)
    }
}
