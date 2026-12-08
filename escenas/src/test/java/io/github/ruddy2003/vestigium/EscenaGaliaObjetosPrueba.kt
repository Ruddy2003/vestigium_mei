package io.github.ruddy2003.vestigium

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
import io.github.ruddy2003.vestigium.ui.escenas.EscenaGalia
import io.github.ruddy2003.vestigium.ui.escenas.EscenaGalia.Lugar
import io.github.ruddy2003.vestigium.ui.escenas.EscenaGalia.Senal
import io.github.ruddy2003.vestigium.ui.escenas.Momento
import io.github.ruddy2003.vestigium.ui.escenas.ObjetosGalia
import io.github.ruddy2003.vestigium.ui.escenas.ObjetosGalia.Sitio
import io.github.ruddy2003.vestigium.ui.escenas.TipoAncla
import io.github.ruddy2003.vestigium.ui.escenas.VistaGalia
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
 * Los doce objetos del día de Segomaros (`ObjetosGalia`; S22: en el claro del manantial): cuáles son grandes (arrimados al
 * roble o a la cabaña, o el caldero en su trípode) y cuáles chicos (en la losa; el manto, en la roca de la poza); que
 * ninguno sale dos veces (ni la hoz el día del muérdago, que ya está en el manto blanco); que en los estados provisionales
 * (la campaña, Alesia y el cautiverio) no sale ninguno; que el día del muérdago lo del roble pasa a la cabaña; que los
 * grandes devuelven su `Cosa` dentro del lienzo; que el gato va a donde está; y que se dibujan de día, de noche y con nieve,
 * sueltos y en el cuadro.
 */
class EscenaGaliaObjetosPrueba {
    private fun momento(dia: String, hora: Double = 13.0) = Momento(FichaDelDia.de(dia, "aprendiz_druida")!!, hora)
    private fun conObjeto(dia: String, hora: Double, o: String?, clima: Clima? = null) = momento(dia, hora).let { Momento(it.ficha.copy(objeto = o, clima = clima ?: it.ficha.clima), hora) }
    private fun cadaDia(hacer: (LocalDate, String) -> Unit) { var d = LocalDate.of(2026, 1, 1); while (d.year <= 2032) { hacer(d, d.toString()); d = d.plusDays(1) } }

    /** Un día de cada estado, del calendario (Gergovia, un día de verano), y el primer día del muérdago al pie del roble. */
    private val ESTADOS: Map<Lugar, String> by lazy {
        val dias = linkedMapOf(Lugar.GERGOVIA to "2027-06-27")
        cadaDia { _, d -> val l = EscenaGalia.lugar(momento(d)); if (l !in dias) dias[l] = d }
        dias
    }
    private val MUERDAGO: String by lazy {
        var dia: String? = null
        cadaDia { _, d -> if (dia == null) { val m = momento(d); if (Senal.MANTO_Y_HOZ in EscenaGalia.senales(m) && !EscenaGalia.provisional(m)) dia = d } }
        dia!!
    }

    @Test fun losObjetosSonLosDelCalendario() {
        val delCalendario = sortedSetOf<String>()
        cadaDia { _, d -> momento(d).ficha.objeto?.let { delCalendario += it } }
        assertEquals(ObjetosGalia.TODOS.toSortedSet(), delCalendario)
        assertEquals(12, ObjetosGalia.TODOS.size)
        assertEquals(Lugar.entries.toSet(), ESTADOS.keys)
    }

    /**
     * Cinco grandes (la espada, la lanza, el escudo, el carnyx y el caldero) y siete chicos. Los chicos van en la losa, menos
     * el manto (en la roca de la poza); la lanza, siempre en la cabaña; el caldero, en su trípode; la espada, el escudo y el
     * carnyx, en el roble, o en la cabaña el día del muérdago.
     */
    @Test fun cadaObjetoEsGrandeOChicoYTieneSuSitio() {
        assertEquals(setOf("espada", "lanza", "escudo", "carnyx", "caldero"), ObjetosGalia.GRANDES)
        assertEquals(setOf("torques", "moneda", "hoz", "tablilla", "manto", "fibula", "cuerno"), ObjetosGalia.TODOS.filter { !ObjetosGalia.esGrande(it) }.toSet())
        assertFalse(ObjetosGalia.esGrande(null as String?))
        for (o in ObjetosGalia.TODOS) {
            val (sin, con) = ObjetosGalia.sitio(o, false) to ObjetosGalia.sitio(o, true)
            when (o) {
                "manto" -> { assertEquals(Sitio.ROCA, sin); assertEquals(Sitio.ROCA, con) }
                "lanza" -> { assertEquals(Sitio.CABANA, sin); assertEquals(Sitio.CABANA, con) }
                "caldero" -> { assertEquals(Sitio.TRIPODE, sin); assertEquals(Sitio.TRIPODE, con) }
                "espada", "escudo", "carnyx" -> { assertEquals(o, Sitio.ROBLE, sin); assertEquals(o, Sitio.CABANA, con) }
                else -> { assertEquals(o, Sitio.LOSA, sin); assertEquals(o, Sitio.LOSA, con) }
            }
        }
    }

    /**
     * De 2026 a 2032, a las 7:00, las 13:00 y las 21:00: en los estados provisionales no sale ninguno (ni grande ni sitio); el
     * día del muérdago no sale la hoz (la del cuadro está en el manto blanco) y nada se arrima al roble; cualquier otro día
     * sale el objeto del calendario, y un grande da su `Cosa` solo el día que sale.
     */
    @Test fun ningunoSaleDosVecesNiEnLosProvisionales() {
        var dias = 0; var provisionales = 0; var muerdagos = 0
        cadaDia { d, dia ->
            for (h in listOf(7.0, 13.0, 21.0)) {
                val m = momento(dia, h); val o = m.ficha.objeto; val v = VistaGalia(m)
                val fuera = EscenaGalia.provisional(m); val muerdago = Senal.MANTO_Y_HOZ in EscenaGalia.senales(m)
                if (fuera) {
                    provisionales++
                    assertFalse("$d $h: en un estado provisional sale «$o»", ObjetosGalia.sale(m))
                    assertNull("$d $h: $o", ObjetosGalia.sitio(m)); assertNull("$d $h: $o", ObjetosGalia.grande(m, v))
                    continue
                }
                if (muerdago) {
                    muerdagos++
                    if (o == "hoz") assertFalse("$d $h: la hoz sale dos veces el día del muérdago", ObjetosGalia.sale(m))
                    assertTrue("$d $h: «$o» se arrima al roble el día del muérdago", ObjetosGalia.sitio(m) != Sitio.ROBLE)
                }
                assertEquals("$d $h: $o", o != null && !(muerdago && o == "hoz"), ObjetosGalia.sale(m))
                assertEquals("$d $h: $o", o in ObjetosGalia.GRANDES, ObjetosGalia.grande(m, v) != null)
            }
            dias++
        }
        assertTrue(dias > 2500)
        assertTrue("el calendario tiene días provisionales", provisionales > 0)
        assertTrue("el calendario tiene días del muérdago", muerdagos > 0)
    }

    /**
     * Cada grande devuelve su `Cosa` en cada sitio y a tres horas: el pie y la silueta dentro del lienzo, la silueta sube del
     * pie, y es la misma dos veces. Un chico no da nada.
     */
    @Test fun cadaGrandeDevuelveSuCosa() {
        val dia = ESTADOS.getValue(Lugar.GERGOVIA)
        for (h in listOf(7.0, 13.0, 21.0)) for (o in ObjetosGalia.TODOS + listOf<String?>(null)) for (s in Sitio.entries) {
            val m = conObjeto(dia, h, o); val v = VistaGalia(m)
            val g = ObjetosGalia.grande(o, v, s)
            if (o == null || o !in ObjetosGalia.GRANDES) { assertNull("$h $o", g); continue }
            assertNotNull("$h $o $s", g); g!!
            assertTrue("$o $s: el pie fuera del lienzo (${g.pie})", g.pie.x in 0f..ANCHO && g.pie.y in 0f..ALTO)
            val caja = g.forma.getBounds()
            assertTrue("$o $s: fuera del lienzo ($caja)", caja.left >= 0f && caja.right <= ANCHO && caja.top >= 0f && caja.bottom <= ALTO)
            assertTrue("$o $s: el pie no está en la silueta (${g.pie} / $caja)", g.pie.x in caja.left - 2f..caja.right + 2f && g.pie.y in caja.top..caja.bottom + 6f)
            assertTrue("$o $s: no sube (${caja.top} / ${g.pie.y})", caja.top < g.pie.y - 20f)
            assertEquals("$o $s", caja, ObjetosGalia.grande(o, v, s)!!.forma.getBounds())
        }
        // Lo del roble y lo de la cabaña no pisan el suelo del gato (de su tramo, y lo que alza el gato encima).
        val suelo = Path().apply { addRect(Rect(EscenaGalia.GATO_DESDE + 1f, EscenaGalia.PISO_GATO - 24f, EscenaGalia.GATO_HASTA, EscenaGalia.PISO_GATO + 2f)) }
        for (o in ObjetosGalia.GRANDES) for (s in listOf(Sitio.ROBLE, Sitio.CABANA)) {
            val forma = ObjetosGalia.grande(o, VistaGalia(conObjeto(dia, 13.0, o)), s)!!.forma
            val cruce = Path.combine(PathOperation.Intersect, forma, suelo)
            assertTrue("$o $s: entra en el suelo del gato (${cruce.getBounds()})", cruce.isEmpty || cruce.getBounds().width < 1f)
        }
    }

    /** El gato va a donde está el objeto: el ancla OBJETO es su sitio de hoy (en los provisionales, el pie del roble). */
    @Test fun elGatoVaADondeEstaElObjeto() {
        for ((lugar, dia) in ESTADOS.toList() + (Lugar.GERGOVIA to MUERDAGO)) for (o in ObjetosGalia.TODOS + listOf<String?>(null)) {
            val m = conObjeto(dia, 13.0, o)
            val anclas = EscenaGalia.anclas(m).filter { it.tipo == TipoAncla.OBJETO }
            assertEquals("$dia $o", 1, anclas.size)
            val esperado = if (EscenaGalia.provisional(m)) EscenaGalia.APOYO_GRANDE else ObjetosGalia.donde(m)
            assertEquals("$lugar $dia $o", esperado.x, anclas[0].x, 0.01f); assertEquals("$lugar $dia $o", esperado.y, anclas[0].y, 0.01f)
            assertTrue("$dia $o: el ancla fuera del lienzo", anclas[0].x in 0f..ANCHO && anclas[0].y in 0f..ALTO)
        }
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
     * Cada objeto se pinta una sola vez: o con lo del claro o con lo del roble, nunca con los dos; nada en los provisionales
     * ni la hoz el día del muérdago. Lo que se pinta está junto a su sitio y es de un tamaño que se lee.
     */
    @Test fun cadaObjetoSePintaUnaVezYEnSuSitio() {
        Assume.assumeTrue("esta JVM no tiene con qué dibujar (se dibuja en el arnés)", sePuedeDibujar)
        for (dia in ESTADOS.values + MUERDAGO) for (o in ObjetosGalia.TODOS + listOf<String?>(null)) for (h in listOf(13.0, 21.0)) {
            val m = conObjeto(dia, h, o); val v = VistaGalia(m)
            val claro = caja { with(ObjetosGalia) { delClaro(v) } }
            val roble = caja { with(ObjetosGalia) { alRoble(v) } }
            if (!ObjetosGalia.sale(m)) { assertNull("$dia $o $h", claro); assertNull("$dia $o $h", roble); continue }
            assertTrue("$dia $o $h: se pinta dos veces o ninguna", (claro == null) != (roble == null))
            val c = (claro ?: roble)!!
            val ancho = c[2] - c[0]; val alto = c[3] - c[1]
            // En la cabaña (a unos 10 m) lo arrimado el día del muérdago va a su tamaño, más chico: la espada, unos 5 × 29.
            val area = if (ObjetosGalia.sitio(m) == Sitio.CABANA) 120 else 200
            assertTrue("$o $h: es muy chico para leerse ($ancho × $alto)", maxOf(ancho, alto) >= 16 && minOf(ancho, alto) >= 5 && ancho * alto >= area)
            val sitio = ObjetosGalia.donde(m)
            assertTrue("$dia $o $h: no está junto a su sitio (${c.toList()} / $sitio)", sitio.x in c[0] - 12f..c[2] + 12f && sitio.y in c[1] - 12f..c[3] + 12f)
            assertEquals("$dia $o $h", ObjetosGalia.sitio(m) == Sitio.ROBLE, roble != null)
        }
    }

    /** Cada objeto se dibuja suelto, en cada sitio, a cuatro horas y con cada tiempo (de día, de noche y con nieve). */
    @Test fun cadaObjetoSeDibujaConCadaTiempo() {
        Assume.assumeTrue("esta JVM no tiene con qué dibujar (se dibuja en el arnés)", sePuedeDibujar)
        val lienzoImg = Canvas(ImageBitmap(380, 285))
        val dia = ESTADOS.getValue(Lugar.GERGOVIA)
        for (fecha in listOf(dia, "2027-01-20")) for (h in listOf(3.0, 7.0, 13.0, 21.0)) for (clima in Clima.entries) for (o in ObjetosGalia.TODOS) {
            val m = conObjeto(fecha, h, o, clima); val v = VistaGalia(m)
            try {
                CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, lienzoImg, Size(380f, 285f)) {
                    with(ObjetosGalia) { chico(o, v) }
                    for (s in Sitio.entries) ObjetosGalia.grande(o, v, s)?.pintar?.invoke(this)
                    with(ObjetosGalia) { delClaro(v); alRoble(v) }
                }
            } catch (x: Exception) {
                throw AssertionError("$fecha $h con «$o» y $clima: $x", x)
            }
        }
    }

    /** El cuadro entero (la parte quieta y la viva) se dibuja con cada objeto, en cada estado, a tres horas, con su tiempo y con nieve. */
    @Test fun elCuadroSeDibujaConCadaObjeto() {
        Assume.assumeTrue("esta JVM no tiene con qué dibujar (se dibuja en el arnés)", sePuedeDibujar)
        val ancho = 190; val alto = (ancho * ALTO / ANCHO).toInt()
        val lienzoImg = Canvas(ImageBitmap(ancho, alto))
        for ((lugar, dia) in ESTADOS.toList() + (Lugar.GERGOVIA to MUERDAGO)) for (h in if (lugar == Lugar.GERGOVIA) listOf(7.0, 13.0, 21.0) else listOf(13.0)) {
            val base = momento(dia, h)
            for (o in ObjetosGalia.TODOS) for (clima in if (lugar == Lugar.GERGOVIA) setOf(base.ficha.clima, Clima.NIEVE) else setOf(base.ficha.clima)) {
                val m = conObjeto(dia, h, o, clima)
                try {
                    CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, lienzoImg, Size(ancho.toFloat(), alto.toFloat())) {
                        lienzo { with(EscenaGalia) { quieta(m) } }
                        lienzo { with(EscenaGalia) { viva(m, 3.7f) } }
                    }
                } catch (x: Exception) {
                    throw AssertionError("$dia $h con «$o» y $clima: $x", x)
                }
            }
        }
    }
}
