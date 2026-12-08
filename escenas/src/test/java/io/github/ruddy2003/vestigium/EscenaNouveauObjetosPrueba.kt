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
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau
import io.github.ruddy2003.vestigium.ui.escenas.DelantalNouveau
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

/**
 * Los doce objetos del día de Marguerite (`ObjetosNouveau`; S22: en la esquina del taller de litografía): la piedra, el único
 * grande, recostada en la jamba; el delantal, en el carro de mano (el día de la prensa, en el carro bajo); los demás, en el
 * alféizar del escaparate, a cubierto. Que son los del calendario; que salen todos los días que el calendario trae objeto,
 * también en la calle de la Exposición; que el día de la prensa todos tienen sitio; que la piedra devuelve su `Cosa`; que
 * cada uno se pinta una sola vez, junto a su sitio y fuera del suelo del gato; que el gato va a donde está; y que se dibujan
 * de día, de noche, con lluvia y con nieve, sueltos y en el cuadro.
 */
class EscenaNouveauObjetosPrueba {
    private fun momento(dia: String, hora: Double = 13.0) = Momento(FichaDelDia.de(dia, "litografa")!!, hora)
    private fun conObjeto(dia: String, hora: Double, o: String?, clima: Clima? = null) =
        momento(dia, hora).let { Momento(it.ficha.copy(objeto = o, clima = clima ?: it.ficha.clima), hora) }
    private fun cadaDia(hacer: (LocalDate, String) -> Unit) { var d = LocalDate.of(2026, 1, 1); while (d.year <= 2032) { hacer(d, d.toString()); d = d.plusDays(1) } }

    /** Un día de siempre, el día de la prensa (sin el carro de mano), uno de la calle de la Exposición y uno de nieve. */
    private val DE_SIEMPRE = "2027-05-12"
    private val PRENSA = "2028-08-21"
    private val EXPOSICION = "2029-05-20"
    private val NIEVE = "2030-01-30"
    private val DIAS = listOf(DE_SIEMPRE, PRENSA, EXPOSICION, NIEVE)

    @Test fun losObjetosSonLosDelCalendario() {
        val delCalendario = sortedSetOf<String>()
        cadaDia { _, d -> momento(d).ficha.objeto?.let { delCalendario += it } }
        assertEquals(ObjetosNouveau.TODOS.toSortedSet(), delCalendario)
        assertEquals(12, ObjetosNouveau.TODOS.size)
        assertEquals(ObjetosNouveau.TODOS.size, ObjetosNouveau.TODOS.toSet().size)
        assertEquals(setOf("piedra"), ObjetosNouveau.GRANDES)
        assertEquals(EscenaNouveau.GRANDES, ObjetosNouveau.GRANDES)
        // Cada chico del alféizar tiene su sitio a lo largo del listón; la piedra y el delantal van aparte.
        assertEquals(ObjetosNouveau.TODOS.toSet() - setOf("piedra", "delantal"), ObjetosNouveau.ALFEIZAR_DE.keys)
        assertTrue(ObjetosNouveau.TODOS.containsAll(ObjetosNouveau.DE_PAPEL))
        // Los días de prueba son lo que dicen.
        assertTrue(MiradaNouveau(momento(PRENSA)).prensa)
        assertEquals("exposicion", momento(EXPOSICION).ficha.estado)
        assertEquals(Clima.NIEVE, momento(NIEVE).ficha.clima)
    }

    /**
     * La piedra, en la jamba; el delantal, en el carro de mano o, el día de la prensa, en el carro bajo; lo demás, en el
     * alféizar. Lo de papel va siempre en el alféizar, a cubierto bajo la cornisa, con cualquier tiempo.
     */
    @Test fun cadaObjetoTieneSuSitio() {
        for (o in ObjetosNouveau.TODOS) {
            val (sin, con) = ObjetosNouveau.sitio(o, false) to ObjetosNouveau.sitio(o, true)
            when (o) {
                "piedra" -> { assertEquals(Sitio.JAMBA, sin); assertEquals(Sitio.JAMBA, con) }
                "delantal" -> { assertEquals(Sitio.CARRO, sin); assertEquals(Sitio.PRENSA, con) }
                else -> { assertEquals(o, Sitio.ALFEIZAR, sin); assertEquals(o, Sitio.ALFEIZAR, con) }
            }
            assertEquals(o, o == "piedra", ObjetosNouveau.esGrande(o))
        }
        assertFalse(ObjetosNouveau.esGrande(null))
        for (o in ObjetosNouveau.DE_PAPEL) for (clima in Clima.entries) for (dia in listOf(DE_SIEMPRE, PRENSA))
            assertEquals("$o $clima $dia", Sitio.ALFEIZAR, ObjetosNouveau.sitio(conObjeto(dia, 13.0, o, clima)))
    }

    /** El día de la prensa (21 ago 2028) todos tienen sitio, dentro del lienzo; el delantal pasa al carro bajo. */
    @Test fun elDiaDeLaPrensaTodosTienenSitio() {
        for (o in ObjetosNouveau.TODOS) for (h in listOf(7.0, 13.0, 21.0)) {
            val m = conObjeto(PRENSA, h, o)
            assertTrue("$o $h", ObjetosNouveau.sale(m))
            val sitio = ObjetosNouveau.sitio(m)
            assertNotNull("$o $h", sitio)
            assertEquals(o, if (o == "delantal") Sitio.PRENSA else ObjetosNouveau.sitio(o, false), sitio)
            val q = ObjetosNouveau.donde(m)
            assertTrue("$o: fuera del lienzo ($q)", q.x in 0f..ANCHO && q.y in 0f..ALTO)
        }
        assertEquals(DelantalNouveau.EN_LA_PRENSA, ObjetosNouveau.donde(conObjeto(PRENSA, 13.0, "delantal")))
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
        // null, en elGatoVaADondeEstaElObjeto y cadaObjetoSePintaUnaVezYEnSuSitio.
    }

    /**
     * La piedra devuelve su `Cosa` a cuatro horas y con cada tiempo: el pie y la silueta dentro del lienzo, la silueta sube
     * del pie y es la misma dos veces; no entra en el suelo del gato. Un chico no da nada.
     */
    @Test fun laPiedraDevuelveSuCosa() {
        val suelo = Path().apply { addRect(Rect(EscenaNouveau.GATO_DESDE + 1f, EscenaNouveau.PISO_GATO - 24f, EscenaNouveau.GATO_HASTA, EscenaNouveau.PISO_GATO + 2f)) }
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
     * El gato va a donde está el objeto: el ancla OBJETO es la x de su sitio de hoy, en el suelo del gato. Los chicos, en el
     * alféizar (el ancla de siempre); la piedra, en la jamba; el delantal, donde cuelga.
     */
    @Test fun elGatoVaADondeEstaElObjeto() {
        for (dia in DIAS) for (o in ObjetosNouveau.TODOS + listOf<String?>(null)) {
            val m = conObjeto(dia, 13.0, o)
            val ancla = EscenaNouveau.anclas(m).single { it.tipo == TipoAncla.OBJETO }
            assertEquals("$dia $o", ObjetosNouveau.donde(m).x, ancla.x, 0f)
            assertEquals("$dia $o", EscenaNouveau.PISO_GATO, ancla.y, 0f)
            val esperado = when (ObjetosNouveau.sitio(m)) {
                null, Sitio.ALFEIZAR -> SitioNouveau.SOPORTE_CHICO
                Sitio.JAMBA -> SitioNouveau.APOYO_GRANDE
                Sitio.CARRO -> DelantalNouveau.EN_EL_CARRO
                Sitio.PRENSA -> DelantalNouveau.EN_LA_PRENSA
            }
            assertEquals("$dia $o", esperado, ObjetosNouveau.donde(m))
        }
    }

    /**
     * Las medidas que los objetos copian del cuadro siguen siendo las suyas: el alféizar (el ancla del chico está en su
     * listón) y el carro de mano y el carro bajo (sus anclas, calculadas con las medidas copiadas, dan las del cuadro).
     */
    @Test fun lasMedidasCopiadasSonLasDelCuadro() {
        fun cerca(a: Offset, b: Offset) = kotlin.math.abs(a.x - b.x) < 0.01f && kotlin.math.abs(a.y - b.y) < 0.01f
        val alfeizar = CamaraNouveau.ESCAPARATE.p(1.2f, ObjetosNouveau.ALFEIZAR_Y + 0.04f, ObjetosNouveau.ALFEIZAR_D + 0.025f)
        assertTrue("el alféizar se movió ($alfeizar / ${SitioNouveau.SOPORTE_CHICO})", cerca(alfeizar, SitioNouveau.SOPORTE_CHICO))
        assertTrue("el carro de mano se movió", cerca(DelantalNouveau.APOYO_CARRO, SitioNouveau.APOYO_CARRO))
        assertTrue("el carro bajo se movió", cerca(DelantalNouveau.APOYO_PRENSA, SitioNouveau.APOYO_PRENSA))
    }

    private val sePuedeDibujar: Boolean by lazy { runCatching { ImageBitmap(1, 1) }.isSuccess }

    /** La caja de lo que pinta [dibujo] en un lienzo transparente, o null si no pinta nada. */
    private fun caja(dibujo: DrawScope.() -> Unit): IntArray? {
        val img = ImageBitmap(ANCHO.toInt(), ALTO.toInt())
        CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(img), Size(ANCHO, ALTO)) { dibujo() }
        val px = img.toPixelMap()
        var x0 = Int.MAX_VALUE; var y0 = Int.MAX_VALUE; var x1 = -1; var y1 = -1
        for (y in 0 until px.height) for (x in 0 until px.width) if (px[x, y].alpha > 0.3f) { x0 = minOf(x0, x); y0 = minOf(y0, y); x1 = maxOf(x1, x); y1 = maxOf(y1, y) }
        return if (x1 < 0) null else intArrayOf(x0, y0, x1, y1)
    }

    /**
     * Cada objeto se pinta una sola vez (lo que pinta el enganche del cuadro es lo mismo que el chico o la piedra sueltos), es
     * de un tamaño que se lee, está junto a su sitio y no pisa el suelo del gato (su tramo, y lo que alza el gato encima). Sin
     * objeto no se pinta nada.
     */
    @Test fun cadaObjetoSePintaUnaVezYEnSuSitio() {
        Assume.assumeTrue("esta JVM no tiene con qué dibujar (se dibuja en el arnés)", sePuedeDibujar)
        for (dia in DIAS) for (o in ObjetosNouveau.TODOS + listOf<String?>(null)) for (h in listOf(13.0, 21.0)) {
            val m = conObjeto(dia, h, o); val v = MiradaNouveau(m)
            val enElCuadro = caja { with(ObjetosNouveau) { objetos(v) } }
            if (o == null) { assertNull("$dia $h", enElCuadro); continue }
            assertNotNull("$dia $o $h: no se pinta", enElCuadro); val c = enElCuadro!!
            val chico = caja { with(ObjetosNouveau) { chico(o, v) } }
            val grande = caja { ObjetosNouveau.grande(o, v)?.pintar?.invoke(this) }
            assertTrue("$dia $o $h: se pinta dos veces o ninguna", (chico == null) != (grande == null))
            assertEquals("$dia $o $h", (chico ?: grande)!!.toList(), c.toList())
            val ancho = c[2] - c[0]; val alto = c[3] - c[1]
            assertTrue("$o $h: es muy chico para leerse ($ancho × $alto)", maxOf(ancho, alto) >= 12 && minOf(ancho, alto) >= 5 && ancho * alto >= 100)
            val sitio = ObjetosNouveau.donde(m)
            assertTrue("$dia $o $h: no está junto a su sitio (${c.toList()} / $sitio)", sitio.x in c[0] - 40f..c[2] + 40f && sitio.y in c[1] - 30f..c[3] + 30f)
            val pisa = c[0] <= EscenaNouveau.GATO_HASTA && c[2] >= EscenaNouveau.GATO_DESDE + 1f && c[3] >= EscenaNouveau.PISO_GATO - 24f
            assertFalse("$dia $o $h: pisa el suelo del gato (${c.toList()})", pisa)
        }
    }

    /** Cada objeto se dibuja suelto, a cuatro horas y con cada tiempo (de día, de noche, con lluvia y con nieve), en sus días. */
    @Test fun cadaObjetoSeDibujaConCadaTiempo() {
        Assume.assumeTrue("esta JVM no tiene con qué dibujar (se dibuja en el arnés)", sePuedeDibujar)
        val lienzoImg = Canvas(ImageBitmap(380, 285))
        for (dia in DIAS) for (h in listOf(3.0, 7.0, 13.0, 21.0)) for (clima in Clima.entries) for (o in ObjetosNouveau.TODOS) {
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
