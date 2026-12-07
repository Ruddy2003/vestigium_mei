package io.github.ruddy2003.vestigium

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import io.github.ruddy2003.vestigium.ui.TemaId
import io.github.ruddy2003.vestigium.ui.escenas.AnimGato
import io.github.ruddy2003.vestigium.ui.escenas.EscenaArcontes
import io.github.ruddy2003.vestigium.ui.escenas.EscenaArcontes.Barca
import io.github.ruddy2003.vestigium.ui.escenas.EscenaArcontes.Cuadro
import io.github.ruddy2003.vestigium.ui.escenas.EscenaArcontes.DondeFigura
import io.github.ruddy2003.vestigium.ui.escenas.EscenaArcontes.Lugar
import io.github.ruddy2003.vestigium.ui.escenas.EscenaArcontes.Nivel
import io.github.ruddy2003.vestigium.ui.escenas.EscenaArcontes.Tendido
import io.github.ruddy2003.vestigium.ui.escenas.Gatuno
import io.github.ruddy2003.vestigium.ui.escenas.LuzArcontes
import io.github.ruddy2003.vestigium.ui.escenas.Momento
import io.github.ruddy2003.vestigium.ui.escenas.ObjetosArcontes
import io.github.ruddy2003.vestigium.ui.escenas.TipoAncla
import io.github.ruddy2003.vestigium.ui.escenas.escenaDe
import io.github.ruddy2003.vestigium.ui.escenas.gatoQuieto
import io.github.ruddy2003.vestigium.ui.escenas.lienzo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ALTO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.FichaDelDia
import io.github.ruddy2003.vestigium.vidas.anios.Calendarios
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assume
import org.junit.Test
import java.time.LocalDate

/**
 * El cuadro de Arcontes (tanda S20, la orilla de Magdala) cuenta lo mismo que el cuento de Eleazar: dónde está (Magdala,
 * Jerusalén o la huida), cuánto pescado hay tendido, las barcas que salen de noche, la sombra del Arbel por la tarde, las
 * lámparas del pueblo, la figura de luz en sus días, el punto de la cueva, el Hermón por el mes y cada día del cuento.
 */
class EscenaArcontesPrueba {
    private fun momento(dia: String, hora: Double = 13.0) = Momento(FichaDelDia.de(dia, "iniciado")!!, hora)
    private fun con(m: Momento, clima: Clima, hora: Double = m.hora) = Momento(m.ficha.copy(clima = clima), hora)
    private fun cadaDia(paso: Long = 1L, hacer: (LocalDate, Momento) -> Unit) {
        var d = LocalDate.of(2026, 1, 1)
        while (d.year <= 2032) { hacer(d, momento(d.toString())); d = d.plusDays(paso) }
    }

    /** Los días del cuento de Eleazar, con cada vez que caen (fecha y número de día dentro del especial). */
    private val diasDelCuento: Map<String, List<Pair<String, Int>>> by lazy {
        val r = HashMap<String, MutableList<Pair<String, Int>>>()
        cadaDia { d, m -> for (e in m.ficha.especiales) r.getOrPut(e.dia.id) { ArrayList() } += d.toString() to e.numero }
        r
    }

    /** El primer día de cada estado («jerusalen», «huida»). */
    private val primerDiaDe: Map<String, String> by lazy {
        val r = HashMap<String, String>()
        cadaDia { d, m -> if (m.estado.isNotEmpty()) r.putIfAbsent(m.estado, d.toString()) }
        r
    }

    @Test fun laEscenaEsLaDeEleazar() {
        assertEquals(listOf("iniciado"), EscenaArcontes.vidas)
        assertTrue(escenaDe(TemaId.ARCONTES) === EscenaArcontes)
        assertTrue(EscenaArcontes.tallaDelGato in 0.8f..1.8f)
    }

    @Test fun cadaDiaEstaDondeDiceElCuentoYElProvisionalEsElSecaderoSinEl() {
        val jerusalen = HashMap<Int, Int>(); val huida = HashMap<Int, Int>()
        cadaDia { d, m ->
            val l = EscenaArcontes.lugar(m)
            assertEquals("$d", m.estado, l.clave)
            assertEquals("$d", Cuadro.ORILLA, EscenaArcontes.cuadro(m))
            assertEquals("$d", l != Lugar.MAGDALA, EscenaArcontes.provisional(m))
            if (l == Lugar.JERUSALEN) jerusalen.merge(d.year, 1, Int::plus)
            if (l == Lugar.HUIDA) { huida.merge(d.year, 1, Int::plus); assertEquals("$d", 5, m.ficha.temporada) }
            if (EscenaArcontes.provisional(m)) {
                for (h in listOf(7.0, 13.0, 21.0)) {
                    val mh = momento(d.toString(), h)
                    assertFalse("$d $h: el cuchillo", EscenaArcontes.cuchilloEnLaPiedra(mh)); assertNull("$d $h: la figura", EscenaArcontes.figura(mh))
                    assertEquals("$d $h", Tendido.VACIO, EscenaArcontes.tendido(mh)); assertTrue("$d $h", EscenaArcontes.canizosTapados(mh))
                    assertEquals("$d $h", 0, EscenaArcontes.burros(mh)); assertEquals("$d $h", 0f, EscenaArcontes.lamparaDelSecadero(mh), 0f)
                }
                for (o in ObjetosArcontes.TODOS) assertFalse("$d $o", ObjetosArcontes.sale(Momento(m.ficha.copy(objeto = o), 13.0)))
            }
        }
        // Sube a Jerusalén todos los años del cuento; la huida, solo en la temporada 5 (2031 y su repetición).
        for (anio in 2027..2032) assertTrue("$anio: ninguna subida a Jerusalén", (jerusalen[anio] ?: 0) > 0)
        assertEquals(setOf(2031, 2032), huida.keys)
    }

    @Test fun elSecaderoSigueSuArcoPorTramos() {
        val vistos = HashSet<Tendido>()
        cadaDia { d, m ->
            val s = EscenaArcontes.secadero(m); val t = EscenaArcontes.tendido(m); vistos += t
            assertTrue("$d", s in 0f..1f)
            if (!EscenaArcontes.provisional(m) && !m.con("secadero")) assertEquals("$d", m.ficha.arcos["secadero"]!!.toFloat(), s, 0.0001f)
            if (m.con("secadero") && !EscenaArcontes.provisional(m)) assertEquals("$d: el banco de peces", Tendido.LLENO, t)
            assertEquals("$d", when { s < 0.25f -> Tendido.VACIO; s < 0.62f -> Tendido.A_MEDIAS; else -> Tendido.LLENO }, t)
        }
        assertEquals(Tendido.entries.toSet(), vistos)
    }

    @Test fun lasBarcasDeFueraSiguenSuArco() {
        val vistos = HashSet<Int>()
        cadaDia { d, m ->
            val n = EscenaArcontes.barcasDeFuera(m); vistos += n
            assertTrue("$d", n in 0..5)
            if (EscenaArcontes.hoyEs(m, "panes_29")) assertEquals("$d: el día de los panes la orilla está vacía", 0, n)
            if (m.arco("barcas") >= 0.15f && !EscenaArcontes.hoyEs(m, "panes_29")) assertTrue("$d", n >= 1)
        }
        assertTrue("las barcas de fuera no cambian: $vistos", vistos.size >= 3)
        // Más arco, más barcas (en la misma temporada que avanza).
        val a = momento("2028-03-01"); val b = momento("2028-11-01")
        if (a.arco("barcas") < b.arco("barcas")) assertTrue(EscenaArcontes.barcasDeFuera(a) <= EscenaArcontes.barcasDeFuera(b))
    }

    @Test fun lasBarcasVaranDeDiaYSalenDeNoche() {
        cadaDia(paso = 3L) { d, m ->
            val dia = momento(d.toString(), 13.0); val noche = momento(d.toString(), 23.0); val alba = momento(d.toString(), 5.0)
            assertEquals("$d 13 h", EscenaArcontes.BARCAS, EscenaArcontes.barcasVaradas(dia))
            if (EscenaArcontes.sinPesca(m)) {
                for (h in listOf(noche, alba)) assertEquals("$d: sin pesca, todas en la playa", EscenaArcontes.BARCAS, EscenaArcontes.barcasVaradas(h))
            } else {
                for (i in 0 until EscenaArcontes.BARCAS) assertEquals("$d barca $i", Barca.EN_EL_LAGO, EscenaArcontes.barca(noche, i))
                assertTrue("$d: al alba vuelven", (0 until EscenaArcontes.BARCAS).any { EscenaArcontes.barca(alba, it) == Barca.VOLVIENDO || EscenaArcontes.barca(alba, it) == Barca.EN_EL_LAGO })
                // Salen una tras otra al caer la tarde.
                val salen = listOf(19.0, 19.34, 19.67, 20.0, 20.34, 21.0).map { h -> EscenaArcontes.barcasVaradas(momento(d.toString(), h)) }
                assertEquals("$d: $salen", salen.sortedDescending(), salen)
                assertTrue("$d: $salen", salen.first() > salen.last())
            }
        }
        assertTrue(EscenaArcontes.sinPesca(momento("2027-01-27"))); assertTrue(EscenaArcontes.barcasVolcadas(momento("2027-01-27")))
    }

    @Test fun laSombraDelArbelAvanzaPorLaTardeYNoHayConElCieloCubierto() {
        val pueblo = Offset(215f, 131f); val secadero = Offset(100f, 230f)
        val puntos = (0..19).flatMap { i -> (0..8).map { j -> Offset(i * 20f, 125f + j * 20f) } }
        for (dia in listOf("2027-05-05", "2027-12-10", "2028-07-01", "2030-03-20")) {
            fun s(h: Double, clima: Clima = Clima.DESPEJADO) = LuzArcontes.sombra(EscenaArcontes.luces(con(momento(dia), clima, h)))
            assertEquals("$dia: a las 15 el pueblo aún al sol", 0f, s(15.0).en(pueblo.x, pueblo.y), 0.001f)
            assertTrue("$dia: a las 18 el pueblo ya en sombra", s(18.0).en(pueblo.x, pueblo.y) > 0.5f)
            assertEquals("$dia: a las 18 el secadero aún al sol", 0f, s(18.0).en(secadero.x, secadero.y), 0.001f)
            assertTrue("$dia: a las 19:20 el secadero en sombra", s(19.34).en(secadero.x, secadero.y) > 0.5f)
            val cuantos = listOf(14.0, 16.0, 17.0, 18.0, 19.0).map { h -> puntos.count { s(h).en(it.x, it.y) > 0.5f } }
            assertEquals("$dia: la sombra no avanza: $cuantos", cuantos.sorted(), cuantos)
            assertTrue("$dia: $cuantos", cuantos.last() > cuantos.first() + 40)
            for (clima in listOf(Clima.NUBES, Clima.NIEBLA, Clima.LLUVIA, Clima.TORMENTA)) for (h in listOf(15.0, 18.0, 19.0))
                assertTrue("$dia $clima $h: con el cielo cubierto no hay sombra del Arbel", puntos.all { s(h, clima).en(it.x, it.y) == 0f })
        }
    }

    @Test fun lasLamparasSeEnciendenUnaAUnaYDeNocheQuedanDos() {
        cadaDia(paso = 7L) { d, m ->
            if (EscenaArcontes.oscuridad(momento(d.toString(), 13.0)) > 0f) return@cadaDia
            val tarde = listOf(18.67, 19.0, 19.34, 19.67, 20.0, 20.34).map { EscenaArcontes.lamparas(momento(d.toString(), it)) }
            assertEquals("$d: $tarde", tarde.sorted(), tarde)
            assertEquals("$d", 0, tarde.first()); assertEquals("$d", EscenaArcontes.LAMPARAS, tarde.last())
            assertTrue("$d: de una en una", tarde.zipWithNext().all { (a, b) -> b - a <= 4 })
            for (h in listOf(23.0, 1.0, 3.0)) assertEquals("$d $h: de noche, dos luces", 2, EscenaArcontes.lamparas(momento(d.toString(), h)))
            assertEquals("$d 13 h", 0, EscenaArcontes.lamparas(momento(d.toString(), 13.0)))
            assertTrue("$d", EscenaArcontes.lamparaDeLaTorre(momento(d.toString(), 23.0)))
            if (!EscenaArcontes.provisional(m) && !m.con("luto")) assertEquals("$d", 1f, EscenaArcontes.lamparaDelSecadero(momento(d.toString(), 21.0)), 0f)
        }
        // Janucá: cada noche una luz más en cada puerta, al anochecer.
        val januca = diasDelCuento.getValue("januca_29")
        for ((dia, n) in januca) { assertEquals(dia, n, EscenaArcontes.lucesDeJanuca(momento(dia, 20.0))); assertEquals(dia, 0, EscenaArcontes.lucesDeJanuca(momento(dia, 13.0))) }
        assertEquals(8, januca.size)
        // La oscuridad de la tarde de la cruz enciende las lámparas a mediodía.
        assertTrue(EscenaArcontes.lamparas(momento("2029-04-07", 13.0)) >= 7)
    }

    @Test fun laFiguraSoloEnSusDiasEnMagdalaYDentroDeSuVentana() {
        cadaDia { d, m ->
            for (h in listOf(5.34, 7.0, 10.0, 13.0, 16.0, 18.34)) {
                val mh = momento(d.toString(), h); val f = EscenaArcontes.figura(mh) ?: continue
                assertTrue("$d $h", mh.con("figura_luz")); assertEquals("$d $h", Lugar.MAGDALA, EscenaArcontes.lugar(mh))
                assertTrue("$d $h: la figura pasa de 2029", d.year in 2026..2029 && mh.ficha.temporada <= 3)
                assertTrue("$d $h: fuera de su ventana", mh.hora.toFloat() in EscenaArcontes.VENTANAS.getValue(f.dia))
                assertTrue("$d $h: la figura es pequeña", f.alto <= 10f && f.fuerza in 0f..1f)
                assertEquals("$d $h", if (f.dia in EscenaArcontes.SOBRE_EL_AGUA) DondeFigura.AGUA else DondeFigura.ORILLA, f.donde)
            }
        }
        for ((id, ventana) in EscenaArcontes.VENTANAS) {
            val veces = diasDelCuento[id].orEmpty().filter { it.second == 1 }
            assertTrue("$id no está en el calendario", veces.isNotEmpty())
            for ((dia, _) in veces) {
                val m = momento(dia, ventana.start + 0.67)
                if (m.ficha.temporada > 3) continue
                assertEquals("$id $dia", Lugar.MAGDALA, EscenaArcontes.lugar(m))
                assertTrue("$id $dia: no sale la figura", EscenaArcontes.figura(m) != null)
                // Cae a la hora de una captura (7 o 13 h), salvo el bautismo (de tarde) y la tempestad (al anochecer).
                if (id != "bautismo_28" && id != "tempestad_29") assertTrue("$id: ni a las 7 ni a las 13", 7f in ventana || 13f in ventana)
                assertNull("$id $dia: la figura fuera de su ventana", EscenaArcontes.figura(momento(dia, (ventana.endInclusive + 1f).toDouble())))
            }
        }
        // Las de antes de que el monte se apague (2026 o 2027): alguna.
        assertTrue(EscenaArcontes.VENTANAS.keys.any { id -> diasDelCuento[id].orEmpty().any { it.first.startsWith("2026") || it.first.startsWith("2027") } })
    }

    @Test fun elPuntoDeLaCuevaSoloEnSusFechas() {
        cadaDia { d, _ ->
            val m = momento(d.toString(), 20.0)
            val toca = (m.ficha.temporada == 4 && EscenaArcontes.mesDia(m) in "11-04".."12-20") || EscenaArcontes.hoyEs(m, "natan_cueva_32")
            assertEquals("$d", toca, EscenaArcontes.puntoDeLaCueva(m))
            assertFalse("$d: de día no", EscenaArcontes.puntoDeLaCueva(momento(d.toString(), 13.0)))
        }
        assertTrue(EscenaArcontes.puntoDeLaCueva(momento("2030-11-10", 20.0)))
    }

    @Test fun elHermonSeNievaPorElMes() {
        for (anio in 2027..2032) {
            assertTrue("$anio", EscenaArcontes.nieveDelHermon(momento("$anio-01-15")) > EscenaArcontes.nieveDelHermon(momento("$anio-05-15")))
            assertEquals("$anio", 0f, EscenaArcontes.nieveDelHermon(momento("$anio-08-15")), 0f)
        }
        assertEquals(1f, EscenaArcontes.nieveDelHermon(momento("2027-01-09")), 0f)
        val m = momento("2027-03-03")
        assertTrue(EscenaArcontes.seVeElHermon(con(m, Clima.DESPEJADO))); assertFalse(EscenaArcontes.seVeElHermon(con(m, Clima.NUBES))); assertFalse(EscenaArcontes.seVeElHermon(con(m, Clima.POLVO)))
        assertFalse(EscenaArcontes.seVeElHermon(momento("2028-08-26")))
    }

    @Test fun elLagoCreceYBajaDesde2031() {
        assertEquals(Nivel.NORMAL, EscenaArcontes.nivel(momento("2030-07-01")))
        for (anio in 2031..2032) {
            assertEquals(Nivel.CRECIDA, EscenaArcontes.nivel(momento("$anio-01-25"))); assertTrue(EscenaArcontes.sinPesca(momento("$anio-01-25")))
            assertEquals(Nivel.SEQUIA, EscenaArcontes.nivel(momento("$anio-07-01"))); assertEquals(Nivel.NORMAL, EscenaArcontes.nivel(momento("$anio-12-01")))
        }
    }

    /** Cada día del cuento deja algo a la vista a su hora, y no es lo de un día cualquiera. */
    @Test fun cadaDiaDelCuentoCambiaAlgo() {
        for ((id, senal) in EscenaArcontes.SENAL_DE) {
            val veces = diasDelCuento[id].orEmpty().filter { it.second == 1 }
            assertTrue("$id no está en el calendario", veces.isNotEmpty())
            for ((dia, _) in veces) {
                val h = EscenaArcontes.horaDe(senal, id)
                val m = momento(dia, h)
                if (senal == EscenaArcontes.Senal.FIGURA && m.ficha.temporada > 3) continue
                assertTrue("$id $dia $h: no se ve $senal", senal in EscenaArcontes.senales(m))
                val otro = momento(LocalDate.parse(dia).minusDays(20).toString(), h)
                if (otro.ficha.especiales.isEmpty() && senal !in EscenaArcontes.senales(otro)) assertNotEquals("$id $dia: igual que un día cualquiera", EscenaArcontes.huella(otro), EscenaArcontes.huella(m))
            }
        }
    }

    /** Los doce de Eleazar salen todos en la orilla (el detalle, en `EscenaArcontesObjetosPrueba`); el gato les deja su sitio. */
    @Test fun losObjetosSonLosDeEleazar() {
        assertEquals(Calendarios.de("iniciado")!!.objetos.toSet(), ObjetosArcontes.TODOS.toSet())
        assertTrue(ObjetosArcontes.TODOS.containsAll(ObjetosArcontes.GRANDES)); assertTrue(ObjetosArcontes.TODOS.containsAll(ObjetosArcontes.YA_EN_EL_CUADRO))
        assertEquals(ObjetosArcontes.TODOS.toSet(), ObjetosArcontes.DIBUJADOS)
        val m = momento("2027-05-05")
        for (o in ObjetosArcontes.TODOS) {
            val mo = Momento(m.ficha.copy(objeto = o), 13.0)
            assertTrue(o, ObjetosArcontes.sale(mo))
            assertEquals(o, o != "cuchillo", ObjetosArcontes.elCuadroPinta(mo, "cuchillo")); assertEquals(o, o != "cesto", ObjetosArcontes.elCuadroPinta(mo, "cesto"))
            val objeto = EscenaArcontes.anclas(mo).single { it.tipo == TipoAncla.OBJETO }
            assertEquals(o, if (o in ObjetosArcontes.GRANDES) 188f else 132f, objeto.x, 0f)
        }
    }

    @Test fun elGatoTieneSueloLibreLuzYSusSitios() {
        fun valido(c: Color) = c.red in 0f..1f && c.green in 0f..1f && c.blue in 0f..1f && c.alpha == 1f
        val talla = EscenaArcontes.tallaDelGato; val medio = Gatuno.MEDIO_LARGO * talla
        cadaDia(paso = 5L) { d, _ ->
            for (h in listOf(3.0, 7.0, 13.0, 18.34, 19.34, 21.0)) {
                val m = momento(d.toString(), h); val anclas = EscenaArcontes.anclas(m)
                val suelo = anclas.single { it.tipo == TipoAncla.SUELO }
                assertTrue("$d $h: el suelo es corto", suelo.hasta - suelo.x >= 2 * medio + 30f && suelo.hasta - suelo.x >= 110f)
                assertTrue("$d $h: el gato no cabe", suelo.y - Gatuno.ALTO * talla > 150f && suelo.y <= 285f)
                assertTrue("$d $h: algo plantado en el tramo del gato", EscenaArcontes.estorbos(m).isEmpty())
                for (t in listOf(TipoAncla.MIRADOR, TipoAncla.OBJETO, TipoAncla.ABRIGO)) assertEquals("$d $h $t", 1, anclas.count { it.tipo == t })
                for (a in anclas) { assertTrue("$d $h ${a.tipo}", a.x in 0f..ANCHO && a.y in 0f..ALTO); if (a.tipo == TipoAncla.OBJETO || a.tipo == TipoAncla.ABRIGO) assertTrue("$d $h ${a.tipo}", a.x in suelo.x..suelo.hasta) }
                assertEquals(AnimGato.SENTADO, gatoQuieto(suelo, anclas, talla, EscenaArcontes.estorbos(m)).anim)
                for (x in listOf(suelo.x, (suelo.x + suelo.hasta) / 2f, suelo.hasta)) {
                    val luz = EscenaArcontes.luzDelGato(m, Offset(x, suelo.y))
                    for (c in listOf(Color(0xFF8C9FAE), Color.White, Color.Black, Color(0xFFC9A24A))) assertTrue("$d $h: un color del gato no es válido", valido(luz.tono(c)))
                    assertTrue("$d $h: la luz del gato", luz.rayo.fuerza in 0f..1f && luz.rayo.contraste in 0f..1f && luz.rayo.ax.isFinite() && luz.rayo.ay.isFinite() && luz.noche in 0f..1f)
                }
            }
        }
    }

    @Test fun elMismoMomentoDaLoMismo() {
        for (dia in listOf("2027-05-05", "2028-12-21", "2030-11-10", "2031-06-20")) for (h in listOf(7.0, 13.0, 21.0)) {
            val a = momento(dia, h); val b = momento(dia, h)
            assertEquals(EscenaArcontes.huella(a), EscenaArcontes.huella(b))
            assertEquals(EscenaArcontes.faseLunar(a), EscenaArcontes.faseLunar(b), 0f)
            assertEquals(EscenaArcontes.anclas(a).map { it.x to it.y }, EscenaArcontes.anclas(b).map { it.x to it.y })
            assertTrue(EscenaArcontes.seMueve(a))
        }
        // Sucot empieza con luna llena; Janucá, casi sin luna.
        val sucot = diasDelCuento.getValue("sucot_30").first { it.second == 1 }.first
        assertEquals(1f, EscenaArcontes.iluminada(EscenaArcontes.faseLunar(momento(sucot, 21.0))), 0.01f)
        val januca = diasDelCuento.getValue("januca_29").first { it.second == 1 }.first
        assertTrue(EscenaArcontes.iluminada(EscenaArcontes.faseLunar(momento(januca, 21.0))) < 0.15f)
    }

    private val sePuedeDibujar: Boolean by lazy { runCatching { ImageBitmap(1, 1) }.isSuccess }

    /**
     * La orilla se dibuja entera (la parte quieta y la viva) en cada estado (Magdala, Jerusalén, la huida), en cada día del
     * cuento que cambia algo, a las horas de cada luz, con cada tiempo y con cada objeto.
     */
    @Test fun laOrillaSeDibujaEnCadaEstadoACadaHoraYConCadaTiempo() {
        Assume.assumeTrue("esta JVM no tiene con qué dibujar (se dibuja en el arnés)", sePuedeDibujar)
        val ancho = 190; val alto = (ancho * ALTO / ANCHO).toInt()
        val lienzoImg = Canvas(ImageBitmap(ancho, alto))
        fun dibuja(m: Momento) = CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, lienzoImg, Size(ancho.toFloat(), alto.toFloat())) {
            lienzo { with(EscenaArcontes) { quieta(m) } }
            lienzo { with(EscenaArcontes) { viva(m, 3.7f) } }
        }
        val estados = listOf("jerusalen", "huida").map { primerDiaDe.getValue(it) }
        val delCuento = EscenaArcontes.SENAL_DE.keys.mapNotNull { diasDelCuento[it]?.firstOrNull()?.first }
        val dias = (listOf("2027-05-05", "2027-01-15", "2028-07-20", "2029-10-20", "2031-01-25", "2031-07-01", "2032-04-01") + estados + delCuento).distinct()
        val lugares = HashSet<Lugar>()
        for (dia in dias) for (h in listOf(4.67, 5.67, 7.0, 13.0, 17.67, 18.67, 19.34, 21.0, 23.67)) {
            val base = momento(dia, h); lugares += EscenaArcontes.lugar(base)
            dibuja(base)
            if (h == 13.0 || h == 21.0) for (clima in Clima.entries) dibuja(con(base, clima, h))
        }
        assertEquals(Lugar.entries.toSet(), lugares)
        for (o in ObjetosArcontes.TODOS + listOf(null)) for (h in listOf(7.0, 21.0)) dibuja(Momento(momento("2027-05-05").ficha.copy(objeto = o), h))
    }
}
