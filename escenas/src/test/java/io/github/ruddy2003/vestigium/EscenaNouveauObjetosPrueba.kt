package io.github.ruddy2003.vestigium

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import io.github.ruddy2003.vestigium.ui.escenas.CajonNouveau
import io.github.ruddy2003.vestigium.ui.escenas.CalleNouveau
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau
import io.github.ruddy2003.vestigium.ui.escenas.DelantalNouveau
import io.github.ruddy2003.vestigium.ui.escenas.DibujoObjNouveau
import io.github.ruddy2003.vestigium.ui.escenas.EscenaNouveau
import io.github.ruddy2003.vestigium.ui.escenas.MiradaNouveau
import io.github.ruddy2003.vestigium.ui.escenas.Momento
import io.github.ruddy2003.vestigium.ui.escenas.ObjetosNouveau
import io.github.ruddy2003.vestigium.ui.escenas.ObjetosNouveau.Sitio
import io.github.ruddy2003.vestigium.ui.escenas.SitioNouveau
import io.github.ruddy2003.vestigium.ui.escenas.TipoAncla
import io.github.ruddy2003.vestigium.ui.escenas.lienzo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ALTO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.FichaDelDia
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assume
import org.junit.Test
import java.time.LocalDate
import kotlin.math.abs

/**
 * Los doce objetos del día de Marguerite (`ObjetosNouveau`; S22: en la esquina del taller de litografía): la piedra, el único
 * grande, recostada en la jamba; el delantal, en el carro de mano (el día de la prensa, en el canto del cajón); los demás,
 * encima del cajón de resmas que el taller deja en la acera junto a la puerta (`CajonNouveau`), que está todos los días.
 * Que son los del calendario; que salen todos los días que el calendario trae objeto, también en la calle de la Exposición;
 * que el día de la prensa todos tienen sitio; que la piedra devuelve su `Cosa`; que el cajón está en la acera, fuera del suelo
 * del gato, y se pinta todos los días; que cada objeto se pinta una sola vez, junto a su sitio, de un tamaño que se lee y
 * fuera del suelo del gato; que lo de papel va bajo el paraguas y seco con lluvia y nieve; que el gato va a su tramo de
 * siempre; y que se dibujan de día, de noche, con lluvia y con nieve, sueltos y en el cuadro.
 */
class EscenaNouveauObjetosPrueba {
    private fun momento(dia: String, hora: Double = 13.0) = Momento(FichaDelDia.de(dia, "litografa")!!, hora)
    private fun conObjeto(dia: String, hora: Double, o: String?, clima: Clima? = null) =
        momento(dia, hora).let { Momento(it.ficha.copy(objeto = o, clima = clima ?: it.ficha.clima), hora) }
    private fun cadaDia(paso: Long = 1, hacer: (LocalDate, String) -> Unit) { var d = LocalDate.of(2026, 1, 1); while (d.year <= 2032) { hacer(d, d.toString()); d = d.plusDays(paso) } }

    /** Un día de siempre, el día de la prensa (sin el carro de mano), uno de la calle de la Exposición y uno de nieve. */
    private val DE_SIEMPRE = "2027-05-12"
    private val PRENSA = "2028-08-21"
    private val EXPOSICION = "2029-05-20"
    private val NIEVE = "2030-01-30"
    private val DIAS = listOf(DE_SIEMPRE, PRENSA, EXPOSICION, NIEVE)

    /** Los chicos que van encima del cajón, y los tres largos (de 38 a 45 px en el cuadro, según el encargo). */
    private val ENCIMA = ObjetosNouveau.TODOS.toSet() - setOf("piedra", "delantal")
    private val LARGOS = setOf("rodillo", "periodico", "abanico")

    /** El suelo del gato: su tramo y lo que alza el gato encima. */
    private val SUELO = Rect(EscenaNouveau.GATO_DESDE + 1f, EscenaNouveau.PISO_GATO - 24f, EscenaNouveau.GATO_HASTA, EscenaNouveau.PISO_GATO + 2f)

    @Test fun losObjetosSonLosDelCalendario() {
        val delCalendario = sortedSetOf<String>()
        cadaDia { _, d -> momento(d).ficha.objeto?.let { delCalendario += it } }
        assertEquals(ObjetosNouveau.TODOS.toSortedSet(), delCalendario)
        assertEquals(12, ObjetosNouveau.TODOS.size)
        assertEquals(ObjetosNouveau.TODOS.size, ObjetosNouveau.TODOS.toSet().size)
        assertEquals(setOf("piedra"), ObjetosNouveau.GRANDES)
        assertEquals(EscenaNouveau.GRANDES, ObjetosNouveau.GRANDES)
        // Cada chico del cajón tiene su sitio encima; la piedra y el delantal van aparte.
        assertEquals(ENCIMA, ObjetosNouveau.ENCIMA_DE.keys)
        assertTrue(ObjetosNouveau.TODOS.containsAll(ObjetosNouveau.DE_PAPEL))
        assertTrue(ENCIMA.containsAll(ObjetosNouveau.A_CUBIERTO))
        // Los días de prueba son lo que dicen.
        assertTrue(MiradaNouveau(momento(PRENSA)).prensa)
        assertEquals("exposicion", momento(EXPOSICION).ficha.estado)
        assertEquals(Clima.NIEVE, momento(NIEVE).ficha.clima)
    }

    /**
     * La piedra, en la jamba; el delantal, en el carro de mano o, el día de la prensa, en el cajón; lo demás, encima del
     * cajón con cualquier tiempo. Con lluvia, tormenta o nieve, lo de papel y el lazo van bajo el paraguas, y no se mojan.
     */
    @Test fun cadaObjetoTieneSuSitio() {
        for (o in ObjetosNouveau.TODOS) {
            val (sin, con) = ObjetosNouveau.sitio(o, false) to ObjetosNouveau.sitio(o, true)
            when (o) {
                "piedra" -> { assertEquals(Sitio.JAMBA, sin); assertEquals(Sitio.JAMBA, con) }
                "delantal" -> { assertEquals(Sitio.CARRO, sin); assertEquals(Sitio.CAJON, con) }
                else -> { assertEquals(o, Sitio.CAJON, sin); assertEquals(o, Sitio.CAJON, con) }
            }
            assertEquals(o, o == "piedra", ObjetosNouveau.esGrande(o))
        }
        assertFalse(ObjetosNouveau.esGrande(null))
        val humedos = setOf(Clima.LLUVIA, Clima.TORMENTA, Clima.NIEVE)
        for (o in ENCIMA) for (clima in Clima.entries) for (dia in listOf(DE_SIEMPRE, PRENSA)) {
            val m = conObjeto(dia, 13.0, o, clima); val v = MiradaNouveau(m)
            assertEquals("$o $clima $dia", Sitio.CAJON, ObjetosNouveau.sitio(m))
            val cubierto = o in ObjetosNouveau.A_CUBIERTO && clima in humedos
            assertEquals("$o $clima $dia: el paraguas", cubierto, ObjetosNouveau.bajoElParaguas(v, o))
            if (cubierto) assertEquals("$o $clima $dia: se moja bajo el paraguas", 0f, DibujoObjNouveau.mojado(CajonNouveau.luz(v, true)), 0f)
        }
    }

    /** El día de la prensa (21 ago 2028) todos tienen sitio, dentro del lienzo; el delantal pasa al canto del cajón. */
    @Test fun elDiaDeLaPrensaTodosTienenSitio() {
        for (o in ObjetosNouveau.TODOS) for (h in listOf(7.0, 13.0, 21.0)) {
            val m = conObjeto(PRENSA, h, o)
            assertTrue("$o $h", ObjetosNouveau.sale(m))
            val sitio = ObjetosNouveau.sitio(m)
            assertNotNull("$o $h", sitio)
            assertEquals(o, if (o == "delantal") Sitio.CAJON else ObjetosNouveau.sitio(o, false), sitio)
            val q = ObjetosNouveau.donde(m)
            assertTrue("$o: fuera del lienzo ($q)", q.x in 0f..ANCHO && q.y in 0f..ALTO)
        }
        assertEquals(CajonNouveau.ENCIMA, ObjetosNouveau.donde(conObjeto(PRENSA, 13.0, "delantal")))
        assertEquals(DelantalNouveau.EN_EL_CARRO, ObjetosNouveau.donde(conObjeto(DE_SIEMPRE, 13.0, "delantal")))
    }

    /**
     * De 2026 a 2032, a las 13:00 y a las 21:00: sale el objeto del calendario, y solo él (también en la calle de la
     * Exposición, que no es un estado provisional); la piedra da su `Cosa` solo el día que sale. Un día sin objeto, si
     * lo hubiera, no sacaría nada.
     */
    @Test fun saleElDelCalendarioYSoloEse() {
        var dias = 0; var deExposicion = 0
        cadaDia { d, dia ->
            for (h in listOf(13.0, 21.0)) {
                val m = momento(dia, h); val o = m.ficha.objeto; val v = MiradaNouveau(m, ligera = true)
                assertEquals("$d $h: $o", o != null, ObjetosNouveau.sale(m))
                assertEquals("$d $h: $o", o == "piedra", ObjetosNouveau.grande(m, v) != null)
                if (o == null) assertNull("$d $h", ObjetosNouveau.sitio(m))
                else if (m.ficha.estado == "exposicion") deExposicion++
            }
            dias++
        }
        assertTrue(dias > 2500)
        assertTrue("la calle de la Exposición también trae objetos", deExposicion > 0)
        // Hoy el calendario de Marguerite trae objeto todos los días; el día sin objeto se prueba a mano, con el objeto en
        // null, en elGatoVaASuTramo y cadaObjetoSePintaUnaVezYEnSuSitio.
    }

    /**
     * La piedra devuelve su `Cosa` a cuatro horas y con cada tiempo: el pie y la silueta dentro del lienzo, la silueta sube
     * del pie y es la misma dos veces; no entra en el suelo del gato. Un chico no da nada.
     */
    @Test fun laPiedraDevuelveSuCosa() {
        val suelo = Path().apply { addRect(SUELO) }
        for (dia in DIAS) for (h in listOf(3.0, 7.0, 13.0, 21.0)) for (o in ObjetosNouveau.TODOS + listOf<String?>(null)) {
            val m = conObjeto(dia, h, o); val v = MiradaNouveau(m)
            val g = ObjetosNouveau.grande(o, v)
            if (o != "piedra") { assertNull("$dia $h $o", g); assertNull("$dia $h $o", ObjetosNouveau.grande(m, v)); continue }
            assertNotNull("$dia $h", g); g!!
            assertNotNull("$dia $h", ObjetosNouveau.grande(m, v))
            assertTrue("el pie fuera del lienzo (${g.pie})", g.pie.x in 0f..ANCHO && g.pie.y in 0f..ALTO)
            val caja = g.forma.getBounds()
            assertTrue("fuera del lienzo ($caja)", caja.left >= 0f && caja.right <= ANCHO && caja.top >= 0f && caja.bottom <= ALTO)
            assertTrue("el pie no está en la silueta (${g.pie} / $caja)", g.pie.x in caja.left - 2f..caja.right + 2f && g.pie.y in caja.top..caja.bottom + 6f)
            assertTrue("no sube (${caja.top} / ${g.pie.y})", caja.top < g.pie.y - 15f)
            assertEquals(caja, ObjetosNouveau.grande(o, v)!!.forma.getBounds())
            val cruce = Path.combine(PathOperation.Intersect, g.forma, suelo)
            assertTrue("entra en el suelo del gato (${cruce.getBounds()})", cruce.isEmpty || cruce.getBounds().width < 1f)
        }
    }

    /**
     * El gato va a su tramo de siempre: el ancla OBJETO está en su suelo y no lo saca de él. La piedra, la x de la jamba (la
     * del cuadro); lo del cajón y el delantal, la de los chicos que fija la prueba del cuadro ([SitioNouveau.SOPORTE_CHICO]),
     * dentro del tramo, junto al cajón. Y [ObjetosNouveau.donde] dice dónde está el objeto: el cajón, la jamba o el carro.
     */
    @Test fun elGatoVaASuTramo() {
        for (dia in DIAS) for (o in ObjetosNouveau.TODOS + listOf<String?>(null)) {
            val m = conObjeto(dia, 13.0, o)
            val ancla = EscenaNouveau.anclas(m).single { it.tipo == TipoAncla.OBJETO }
            assertEquals("$dia $o", ObjetosNouveau.ancla(m), ancla.x, 0f)
            assertEquals("$dia $o", EscenaNouveau.PISO_GATO, ancla.y, 0f)
            val sitio = ObjetosNouveau.sitio(m)
            // La de la jamba es la del cuadro (a la izquierda del tramo: el gato se pone a su derecha, dentro).
            if (sitio != Sitio.JAMBA) assertTrue("$dia $o: el ancla saca al gato de su tramo (${ancla.x})", ancla.x in EscenaNouveau.GATO_DESDE..EscenaNouveau.GATO_HASTA)
            assertEquals("$dia $o", if (sitio == Sitio.JAMBA) SitioNouveau.APOYO_GRANDE.x else SitioNouveau.SOPORTE_CHICO.x, ancla.x, 0f)
            val esperado = when (sitio) {
                null, Sitio.CAJON -> CajonNouveau.ENCIMA
                Sitio.JAMBA -> SitioNouveau.APOYO_GRANDE
                Sitio.CARRO -> DelantalNouveau.EN_EL_CARRO
            }
            assertEquals("$dia $o", esperado, ObjetosNouveau.donde(m))
        }
    }

    /** Las medidas que los objetos copian del cuadro siguen siendo las suyas: el carro de mano (su ancla da la del cuadro). */
    @Test fun lasMedidasCopiadasSonLasDelCuadro() {
        fun cerca(a: Offset, b: Offset) = abs(a.x - b.x) < 0.01f && abs(a.y - b.y) < 0.01f
        assertTrue("el carro de mano se movió", cerca(DelantalNouveau.APOYO_CARRO, SitioNouveau.APOYO_CARRO))
    }

    /** Si [p] está dentro del polígono [poli] (en la planta). */
    private fun dentro(p: Offset, poli: List<Offset>): Boolean {
        var esta = false; var j = poli.size - 1
        for (i in poli.indices) {
            val a = poli[i]; val b = poli[j]
            if ((a.y > p.y) != (b.y > p.y) && p.x < (b.x - a.x) * (p.y - a.y) / (b.y - a.y) + a.x) esta = !esta
            j = i
        }
        return esta
    }

    /**
     * El cajón está en la acera del taller (sus cuatro patas en la planta de la acera, entre la fachada y el bordillo, y en
     * el suelo), abajo a la izquierda del lienzo y a la izquierda del suelo del gato.
     */
    @Test fun elCajonEstaEnLaAceraJuntoALaPuerta() {
        val acera = CalleNouveau.CASAS_TALLER + CalleNouveau.BORDILLO_TALLER
        for (x in listOf(-CajonNouveau.MX, CajonNouveau.MX)) for (z in listOf(-CajonNouveau.MZ, CajonNouveau.MZ)) {
            val p = CajonNouveau.MARCO.en(x, -CajonNouveau.ALTO, z)
            assertEquals("una pata en el aire", CamaraNouveau.ACERA, p.y, 1e-4f)
            assertTrue("una pata fuera de la acera ($p)", dentro(Offset(p.x, p.z), acera))
        }
        assertEquals(8, CajonNouveau.ESQUINAS.size)
        for (q in CajonNouveau.ESQUINAS) assertTrue("una esquina fuera de su sitio ($q)", q.x in 0f..EscenaNouveau.GATO_DESDE && q.y in ALTO * 0.6f..ALTO)
        val e = CajonNouveau.ENCIMA
        assertTrue("la tapa fuera de su sitio ($e)", e.x in 0f..EscenaNouveau.GATO_DESDE && e.y in ALTO * 0.6f..ALTO)
    }

    private val sePuedeDibujar: Boolean by lazy { runCatching { ImageBitmap(1, 1) }.isSuccess }

    /** Lo que pinta [dibujo] en un lienzo transparente. */
    private fun pintar(dibujo: DrawScope.() -> Unit): androidx.compose.ui.graphics.PixelMap {
        val img = ImageBitmap(ANCHO.toInt(), ALTO.toInt())
        CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(img), Size(ANCHO, ALTO)) { dibujo() }
        return img.toPixelMap()
    }

    /** La caja de lo que pinta [dibujo] en un lienzo transparente, o null si no pinta nada. */
    private fun caja(dibujo: DrawScope.() -> Unit): IntArray? {
        val px = pintar(dibujo)
        var x0 = Int.MAX_VALUE; var y0 = Int.MAX_VALUE; var x1 = -1; var y1 = -1
        for (y in 0 until px.height) for (x in 0 until px.width) if (px[x, y].alpha > 0.3f) { x0 = minOf(x0, x); y0 = minOf(y0, y); x1 = maxOf(x1, x); y1 = maxOf(y1, y) }
        return if (x1 < 0) null else intArrayOf(x0, y0, x1, y1)
    }

    /** Cuántos puntos de lo que pinta [dibujo] caen en el suelo del gato. */
    private fun enElSuelo(dibujo: DrawScope.() -> Unit): Int {
        val px = pintar(dibujo); var n = 0
        for (y in SUELO.top.toInt()..minOf(SUELO.bottom.toInt(), px.height - 1)) for (x in SUELO.left.toInt()..minOf(SUELO.right.toInt(), px.width - 1))
            if (px[x, y].alpha > 0.3f) n++
        return n
    }

    /** El cajón solo, como lo pinta el cuadro hoy (con el paraguas si hoy toca). */
    private fun DrawScope.cajonDeHoy(v: MiradaNouveau, o: String?) = with(CajonNouveau) { cajon(luz(v), ObjetosNouveau.bajoElParaguas(v, o)) }

    /**
     * Cada objeto se pinta una sola vez (lo que pinta el enganche del cuadro es el cajón más el chico o la piedra sueltos), es
     * de un tamaño que se lee (los chicos del cajón, de 30 px o más por su lado mayor; el rodillo, el periódico y el
     * abanico, de 38 o más), está junto a su sitio y nada pisa el suelo del gato. Sin objeto, solo el cajón.
     */
    @Test fun cadaObjetoSePintaUnaVezYEnSuSitio() {
        Assume.assumeTrue("esta JVM no tiene con qué dibujar (se dibuja en el arnés)", sePuedeDibujar)
        for (dia in DIAS) for (o in ObjetosNouveau.TODOS + listOf<String?>(null)) for (h in listOf(13.0, 21.0)) {
            val m = conObjeto(dia, h, o); val v = MiradaNouveau(m)
            val enElCuadro = caja { with(ObjetosNouveau) { objetos(v) } }
            val cajon = caja { cajonDeHoy(v, o) }
            assertNotNull("$dia $o $h: no se pinta el cajón", cajon); cajon!!
            assertNotNull("$dia $o $h: no se pinta nada", enElCuadro); val c = enElCuadro!!
            assertEquals("$dia $o $h: pisa el suelo del gato", 0, enElSuelo { with(ObjetosNouveau) { objetos(v) } })
            if (o == null) { assertEquals("$dia $h", cajon.toList(), c.toList()); continue }
            val chico = caja { with(ObjetosNouveau) { chico(o, v) } }
            val grande = caja { ObjetosNouveau.grande(o, v)?.pintar?.invoke(this) }
            assertTrue("$dia $o $h: se pinta dos veces o ninguna", (chico == null) != (grande == null))
            val solo = (chico ?: grande)!!
            val juntos = intArrayOf(minOf(solo[0], cajon[0]), minOf(solo[1], cajon[1]), maxOf(solo[2], cajon[2]), maxOf(solo[3], cajon[3]))
            for (i in 0..3) assertTrue("$dia $o $h: no es el cajón más el objeto (${c.toList()} / ${juntos.toList()})", abs(c[i] - juntos[i]) <= 1)
            val ancho = solo[2] - solo[0]; val alto = solo[3] - solo[1]
            assertTrue("$o $h: es muy chico para leerse ($ancho × $alto)", maxOf(ancho, alto) >= 12 && minOf(ancho, alto) >= 5 && ancho * alto >= 100)
            if (o in ENCIMA) {
                val mayor = maxOf(ancho, alto)
                assertTrue("$dia $o $h: mide $mayor px por su lado mayor (al menos 30)", mayor >= 30)
                if (o in LARGOS) assertTrue("$dia $o $h: mide $mayor px por su lado mayor (de 38 a 50)", mayor in 38..50)
                assertTrue("$dia $o $h: se sale del cajón hacia el gato (${solo.toList()})", solo[2] <= EscenaNouveau.GATO_DESDE + 1f)
            }
            val sitio = ObjetosNouveau.donde(m)
            assertTrue("$dia $o $h: no está junto a su sitio (${solo.toList()} / $sitio)", sitio.x in solo[0] - 40f..solo[2] + 40f && sitio.y in solo[1] - 30f..solo[3] + 30f)
        }
    }

    /** El cajón sale todos los días (cada siete, de 2026 a 2032, a las 13:00 y a las 21:00), con su objeto o sin él. */
    @Test fun elCajonEstaTodosLosDias() {
        Assume.assumeTrue("esta JVM no tiene con qué dibujar (se dibuja en el arnés)", sePuedeDibujar)
        val xs = CajonNouveau.ESQUINAS.map { it.x }; val ys = CajonNouveau.ESQUINAS.map { it.y }
        cadaDia(7) { d, dia ->
            for (h in listOf(13.0, 21.0)) {
                val m = momento(dia, h); val v = MiradaNouveau(m)
                val c = caja { with(ObjetosNouveau) { objetos(v) } }
                assertNotNull("$d $h: no está el cajón", c); c!!
                assertTrue("$d $h: no está el cajón (${c.toList()})", c[0] <= xs.min() + 1f && c[2] >= xs.max() - 1f && c[3] >= ys.max() - 1f)
            }
        }
    }

    /** Cada objeto se dibuja suelto, a cuatro horas y con cada tiempo (de día, de noche, con lluvia y con nieve), en sus días. */
    @Test fun cadaObjetoSeDibujaConCadaTiempo() {
        Assume.assumeTrue("esta JVM no tiene con qué dibujar (se dibuja en el arnés)", sePuedeDibujar)
        val lienzoImg = Canvas(ImageBitmap(380, 285))
        for (dia in DIAS) for (h in listOf(3.0, 7.0, 13.0, 21.0)) for (clima in Clima.entries) for (o in ObjetosNouveau.TODOS + listOf<String?>(null)) {
            val m = conObjeto(dia, h, o, clima); val v = MiradaNouveau(m)
            try {
                CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, lienzoImg, Size(380f, 285f)) {
                    with(ObjetosNouveau) { chico(o, v) }
                    ObjetosNouveau.grande(o, v)?.pintar?.invoke(this)
                    with(ObjetosNouveau) { objetos(v) }
                }
            } catch (x: Exception) {
                throw AssertionError("$dia $h con «$o» y $clima: $x", x)
            }
        }
    }

    /** El cuadro entero (la parte quieta y la viva) se dibuja con cada objeto en sus días, a tres horas, con su tiempo, lluvia y nieve. */
    @Test fun elCuadroSeDibujaConCadaObjeto() {
        Assume.assumeTrue("esta JVM no tiene con qué dibujar (se dibuja en el arnés)", sePuedeDibujar)
        val ancho = 190; val alto = (ancho * ALTO / ANCHO).toInt()
        val lienzoImg = Canvas(ImageBitmap(ancho, alto))
        for (dia in DIAS) for (h in listOf(7.0, 13.0, 21.0)) {
            val base = momento(dia, h)
            for (o in ObjetosNouveau.TODOS) for (clima in setOf(base.ficha.clima, Clima.LLUVIA, Clima.NIEVE)) {
                val m = conObjeto(dia, h, o, clima)
                try {
                    CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, lienzoImg, Size(ancho.toFloat(), alto.toFloat())) {
                        lienzo { with(EscenaNouveau) { quieta(m) } }
                        lienzo { with(EscenaNouveau) { viva(m, 3.7f) } }
                    }
                } catch (x: Exception) {
                    throw AssertionError("$dia $h con «$o» y $clima: $x", x)
                }
            }
        }
    }
}
