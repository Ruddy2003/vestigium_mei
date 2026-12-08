package io.github.ruddy2003.vestigium

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import io.github.ruddy2003.vestigium.ui.escenas.CasaColonos
import io.github.ruddy2003.vestigium.ui.escenas.DelanteColonos
import io.github.ruddy2003.vestigium.ui.escenas.EntornoObjeto
import io.github.ruddy2003.vestigium.ui.escenas.EscenaColonos
import io.github.ruddy2003.vestigium.ui.escenas.EscenaColonos.Lugar
import io.github.ruddy2003.vestigium.ui.escenas.MiradaColonos
import io.github.ruddy2003.vestigium.ui.escenas.Momento
import io.github.ruddy2003.vestigium.ui.escenas.ObjetosColonos
import io.github.ruddy2003.vestigium.ui.escenas.lienzo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ALTO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Pincel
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
 * Los doce objetos del día de Ruth (`ObjetosColonos`; ronda de exteriores: bajo el alero de su casa): cuáles son grandes (de pie en el
 * tablón, recostados en el poste) y cuáles chicos (en el tablón), que ninguno sale dos veces (el cuadro quita su radio, su ristra, su farol, su
 * lata, su martillo y su manta el día que tocan), que en el auxilio no sale ninguno, que los grandes devuelven su `Cosa`
 * con el pie en el lienzo, que el farol solo arde de noche (y nunca en el asedio), y que se dibujan sueltos y en el cuadro
 * en cada estado, a cada hora y con cada tiempo.
 */
class EscenaColonosObjetosPrueba {
    private fun momento(dia: String, hora: Double = 13.0) = Momento(FichaDelDia.de(dia, "colona")!!, hora)
    private fun conObjeto(dia: String, hora: Double, o: String?, clima: Clima? = null) = momento(dia, hora).let { Momento(it.ficha.copy(objeto = o, clima = clima ?: it.ficha.clima), hora) }
    private fun cadaDia(hacer: (LocalDate, String) -> Unit) { var d = LocalDate.of(2026, 1, 1); while (d.year <= 2032) { hacer(d, d.toString()); d = d.plusDays(1) } }

    /** Los mismos puntos, escalas y pinceles con que los llama el cuadro (`DelanteColonos.objeto`). */
    private val sobre = CasaColonos.SOPORTE_CHICO
    private val escalaChico = ObjetosColonos.ESCALA_CHICO
    private val pie = CasaColonos.APOYO_GRANDE
    private val apoyo = CasaColonos.APOYO_ARRIBA
    private val escalaGrande = ObjetosColonos.ESCALA_GRANDE
    private fun pincelChico(m: Momento): Pincel = DelanteColonos.pincelDelTablon(MiradaColonos(m), sobre)
    private fun pincelGrande(m: Momento): Pincel = DelanteColonos.pincelDelTablon(MiradaColonos(m), pie)

    /** Un día de cada estado, del calendario: el pueblo (un día de verano), el auxilio, el asedio y el encierro. */
    private val ESTADOS: Map<Lugar, String> by lazy {
        val dias = linkedMapOf(Lugar.PUEBLO to "2027-07-16")
        cadaDia { _, d -> val l = EscenaColonos.lugar(momento(d)); if (l !in dias) dias[l] = d }
        dias
    }

    @Test fun losObjetosSonLosDelCalendario() {
        val delCalendario = sortedSetOf<String>()
        cadaDia { _, d -> momento(d).ficha.objeto?.let { delCalendario += it } }
        assertEquals(ObjetosColonos.TODOS.toSortedSet(), delCalendario)
        assertEquals(12, ObjetosColonos.TODOS.size)
        assertEquals(Lugar.entries.toSet(), ESTADOS.keys)
    }

    /** Tres grandes (la azada, la escopeta y el filtro) y nueve chicos; el cuadro quita solo lo que es el mismo objeto. */
    @Test fun cadaObjetoEsGrandeOChico() {
        assertEquals(setOf("azada", "escopeta", "filtro"), ObjetosColonos.GRANDES)
        assertEquals(setOf("radio", "lata", "garrafa", "martillo", "farol", "mazorca", "revista", "cantimplora", "manta"), ObjetosColonos.TODOS.filter { !ObjetosColonos.esGrande(it) }.toSet())
        assertFalse(ObjetosColonos.esGrande(null as String?))
        assertTrue(ObjetosColonos.YA_EN_EL_CUADRO.containsAll(ObjetosColonos.DIBUJADOS))
        assertTrue(ObjetosColonos.DIBUJADOS.none { it in ObjetosColonos.GRANDES })
    }

    /**
     * Ninguno sale dos veces, de 2026 a 2032, a las 7:00, las 13:00 y las 21:00: el día que el objeto es una pieza del cuadro
     * (y sale), el cuadro no la pinta; cualquier otro día, sí. En el auxilio no sale ninguno y el cuadro pinta todo lo suyo.
     * Un grande da su `Cosa` solo el día que sale.
     */
    @Test fun ningunoSaleDosVeces() {
        var dias = 0; var auxilio = 0
        val p = pincelGrande(momento("2027-07-16"))
        cadaDia { d, dia ->
            for (h in listOf(7.0, 13.0, 21.0)) {
                val m = momento(dia, h); val o = m.ficha.objeto
                val fuera = EscenaColonos.provisional(m)
                if (fuera) { auxilio++; assertFalse("$d $h: en el auxilio sale «$o»", ObjetosColonos.sale(m)) }
                for (pieza in ObjetosColonos.YA_EN_EL_CUADRO) {
                    val laQuita = pieza in ObjetosColonos.DIBUJADOS && o == pieza && !fuera
                    assertEquals("$d $h: $o y la pieza $pieza", !laQuita, ObjetosColonos.elCuadroPinta(m, pieza))
                }
                val g = ObjetosColonos.grande(m, p, pie, apoyo, escalaGrande)
                assertEquals("$d $h: $o", o in ObjetosColonos.GRANDES && !fuera, g != null)
            }
            dias++
        }
        assertTrue(dias > 2500)
        assertTrue("el calendario tiene días de auxilio", auxilio > 0)
    }

    /**
     * Cada grande devuelve su `Cosa` en cada estado (menos el auxilio) y a tres horas, con el pie, el apoyo y la escala del
     * cuadro: el pie y la silueta dentro del lienzo, la silueta sube del pie, y es la misma dos veces. Un chico no da nada.
     */
    @Test fun cadaGrandeDevuelveSuCosa() {
        for ((lugar, dia) in ESTADOS) for (h in listOf(7.0, 13.0, 21.0)) for (o in ObjetosColonos.TODOS + listOf<String?>(null)) {
            val m = conObjeto(dia, h, o); val p = pincelGrande(m)
            val g = ObjetosColonos.grande(m, p, pie, apoyo, escalaGrande)
            if (o == null || o !in ObjetosColonos.GRANDES || lugar == Lugar.AUXILIO) { assertNull("$dia $h $o", g); continue }
            assertNotNull("$dia $h $o", g); g!!
            assertTrue("$lugar $o: el pie fuera del lienzo (${g.pie})", g.pie.x in 0f..ANCHO && g.pie.y in 0f..ALTO)
            val caja = g.forma.getBounds()
            assertTrue("$lugar $o: fuera del lienzo ($caja)", caja.left >= 0f && caja.right <= ANCHO && caja.top >= 0f && caja.bottom <= ALTO)
            assertTrue("$lugar $o: el pie no está en la silueta (${g.pie} / $caja)", g.pie.x in caja.left - 2f..caja.right + 2f && g.pie.y in caja.top..caja.bottom + 6f)
            assertTrue("$lugar $o: no sube (${caja.top} / ${g.pie.y})", caja.top < g.pie.y - 20f)
            assertEquals("$lugar $o", caja, ObjetosColonos.grande(m, p, pie, apoyo, escalaGrande)!!.forma.getBounds())
        }
    }

    /** El farol arde de noche (al caer la noche y hasta medianoche) y no de día, ni de madrugada, ni en el asedio, ni en el auxilio. */
    @Test fun elFarolSoloArdeDeNoche() {
        fun arde(dia: String, h: Double, o: String? = "farol"): Float { val m = conObjeto(dia, h, o, Clima.DESPEJADO); return ObjetosColonos.farolEncendido(m, MiradaColonos(m).noche) }
        val pueblo = ESTADOS.getValue(Lugar.PUEBLO)
        assertTrue("a las 23:00 arde (${arde(pueblo, 23.0)})", arde(pueblo, 23.0) > 0.9f)
        assertTrue(arde("2027-01-15", 21.0) > 0.9f)
        for (h in listOf(3.0, 7.0, 10.0, 13.0, 16.0)) assertEquals("$h", 0f, arde(pueblo, h), 0f)
        assertEquals(0f, arde(pueblo, 23.0, "radio"), 0f)
        assertEquals(0f, arde(ESTADOS.getValue(Lugar.ASEDIO), 23.0), 0f)
        assertEquals(0f, arde(ESTADOS.getValue(Lugar.AUXILIO), 23.0), 0f)
        assertTrue(arde(ESTADOS.getValue(Lugar.ENCIERRO), 23.0) > 0.9f)
    }

    private val sePuedeDibujar: Boolean by lazy { runCatching { ImageBitmap(1, 1) }.isSuccess }

    private fun cajaDelChico(m: Momento): IntArray? {
        val img = ImageBitmap(ANCHO.toInt(), ALTO.toInt())
        CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(img), Size(ANCHO, ALTO)) {
            with(ObjetosColonos) { sobreElSoporte(m, pincelChico(m), sobre, escalaChico) }
        }
        val px = img.toPixelMap()
        var x0 = Int.MAX_VALUE; var y0 = Int.MAX_VALUE; var x1 = -1; var y1 = -1
        for (y in 0 until px.height) for (x in 0 until px.width) if (px[x, y].alpha > 0.3f) { x0 = minOf(x0, x); y0 = minOf(y0, y); x1 = maxOf(x1, x); y1 = maxOf(y1, y) }
        return if (x1 < 0) null else intArrayOf(x0, y0, x1, y1)
    }

    /**
     * El escalón solo lleva lo que toca: un chico se pinta junto a su sitio y de un tamaño que se lee; un grande, ningún
     * objeto o el auxilio, nada. En el encierro sigue en el tablón (barrido: el patio es el pasillo abierto a pala).
     */
    @Test fun elEscalonSoloLlevaLoQueToca() {
        Assume.assumeTrue("esta JVM no tiene con qué dibujar (se dibuja en el arnés)", sePuedeDibujar)
        for ((lugar, dia) in ESTADOS) for (o in ObjetosColonos.TODOS + listOf<String?>(null)) for (h in listOf(13.0, 21.0)) {
            val caja = cajaDelChico(conObjeto(dia, h, o))
            if (o == null || o in ObjetosColonos.GRANDES || lugar == Lugar.AUXILIO) { assertNull("$lugar $o $h", caja); continue }
            assertNotNull("$lugar $o $h: no se pinta", caja); caja!!
            val ancho = caja[2] - caja[0]; val alto = caja[3] - caja[1]
            assertTrue("$o $h: es muy chico para leerse ($ancho × $alto)", ancho >= 14 && alto >= 12 && ancho * alto >= 350)
            assertTrue("$lugar $o $h: no está junto a su sitio (${caja.toList()} / $sobre)", abs((caja[0] + caja[2]) / 2f - sobre.x) < 40f)
            val queda = if (lugar == Lugar.ENCIERRO) "en el encierro sigue en el tablón barrido" else "no está en el escalón"
            assertTrue("$lugar $o $h: $queda (${caja.toList()})", caja[1] < sobre.y - 10f && caja[3] > sobre.y - 8f)
        }
    }

    /** Cada objeto se dibuja en su sitio, por el camino del cuadro, en cada estado, a tres horas y con cada tiempo. */
    @Test fun cadaObjetoSeDibujaConCadaTiempo() {
        Assume.assumeTrue("esta JVM no tiene con qué dibujar (se dibuja en el arnés)", sePuedeDibujar)
        val lienzoImg = Canvas(ImageBitmap(380, 285))
        for ((_, dia) in ESTADOS) for (h in listOf(7.0, 13.0, 21.0)) for (clima in Clima.entries) for (o in ObjetosColonos.TODOS) {
            val m = conObjeto(dia, h, o, clima)
            try {
                CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, lienzoImg, Size(380f, 285f)) {
                    with(ObjetosColonos) { sobreElSoporte(m, pincelChico(m), sobre, escalaChico) }
                    ObjetosColonos.grande(m, pincelGrande(m), pie, apoyo, escalaGrande)?.pintar?.invoke(this)
                }
            } catch (x: Exception) {
                throw AssertionError("$dia $h con «$o» y $clima: $x", x)
            }
        }
    }

    /**
     * Cada objeto se dibuja suelto: en cada estado, a cuatro horas, con y sin nieve, nevando y con niebla, encendido y
     * apagado, a dos escalas, en su sitio y en otro (con otro apoyo), con y sin el montón de nieve del encierro.
     */
    @Test fun cadaObjetoSeDibujaSuelto() {
        Assume.assumeTrue("esta JVM no tiene con qué dibujar (se dibuja en el arnés)", sePuedeDibujar)
        val lienzoImg = Canvas(ImageBitmap(380, 285))
        val entornos = listOf(EntornoObjeto(), EntornoObjeto(nieve = 1f, nevando = true, dia = 7), EntornoObjeto(nieve = 0.4f, niebla = true, dia = 999))
        for ((lugar, dia) in ESTADOS) for (h in listOf(3.0, 7.0, 13.0, 21.0)) {
            val m = momento(dia, h); val encierro = lugar == Lugar.ENCIERRO
            for (p in listOf(pincelChico(m), pincelGrande(m).con(0.8f))) for (e in entornos) for (escala in listOf(1f, 1.3f)) for (o in ObjetosColonos.TODOS) {
                try {
                    CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, lienzoImg, Size(380f, 285f)) {
                        with(ObjetosColonos) { chico(o, p, sobre, escala * escalaChico, e, if (h >= 21.0) 1f else 0f) }
                        ObjetosColonos.grande(o, p, pie, apoyo, escala * escalaGrande, e, encierro)?.pintar?.invoke(this)
                        with(ObjetosColonos) { chico(o, p, Offset(120f, 230f), escala, e, 0.5f) }
                        ObjetosColonos.grande(o, p, Offset(80f, 270f), Offset(110f, 190f), escala, e, !encierro)?.pintar?.invoke(this)
                    }
                } catch (x: Exception) {
                    throw AssertionError("$dia $h con «$o» a escala $escala: $x", x)
                }
            }
        }
    }

    /** El cuadro entero (la parte quieta y la viva) se dibuja con cada objeto, en cada estado, a tres horas, con su tiempo y con nieve. */
    @Test fun elCuadroSeDibujaConCadaObjeto() {
        Assume.assumeTrue("esta JVM no tiene con qué dibujar (se dibuja en el arnés)", sePuedeDibujar)
        val ancho = 190; val alto = (ancho * ALTO / ANCHO).toInt()
        val lienzoImg = Canvas(ImageBitmap(ancho, alto))
        for ((_, dia) in ESTADOS) for (h in listOf(7.0, 13.0, 21.0)) {
            val base = momento(dia, h)
            for (o in ObjetosColonos.TODOS) for (clima in setOf(base.ficha.clima, Clima.NIEVE)) {
                val m = conObjeto(dia, h, o, clima)
                try {
                    CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, lienzoImg, Size(ancho.toFloat(), alto.toFloat())) {
                        lienzo { with(EscenaColonos) { quieta(m) } }
                        lienzo { with(EscenaColonos) { viva(m, 3.7f) } }
                    }
                } catch (x: Exception) {
                    throw AssertionError("$dia $h con «$o» y $clima: $x", x)
                }
            }
        }
    }
}
