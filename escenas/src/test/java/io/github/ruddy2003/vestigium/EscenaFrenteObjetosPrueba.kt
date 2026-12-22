package io.github.ruddy2003.vestigium

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import io.github.ruddy2003.vestigium.ui.escenas.CamaraFrente.p
import io.github.ruddy2003.vestigium.ui.escenas.EscenaFrente
import io.github.ruddy2003.vestigium.ui.escenas.LuzObjFrente
import io.github.ruddy2003.vestigium.ui.escenas.Momento
import io.github.ruddy2003.vestigium.ui.escenas.ObjetosFrente
import io.github.ruddy2003.vestigium.ui.escenas.V3
import io.github.ruddy2003.vestigium.ui.escenas.VistaFrente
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
 * Los doce objetos del día de Tadeo (`ObjetosFrente`, S23), en el banco de trabajo del desguace: que son los del calendario;
 * que salen todos los días; que cada uno tiene su puesto en el tablero y su escala; que con lluvia, tormenta o nieve los de
 * papel y los de corriente van bajo la campana y secos; que **cada uno de los doce se dibuja a las 7:00, a las 13:00 y a las
 * 21:00**, de un tamaño que se lee a 380 px, en su sitio y sin pisar el suelo del gato, y cambia el cuadro de ese día; y que
 * se dibujan con cualquier tiempo.
 */
class EscenaFrenteObjetosPrueba {
    private val HORAS = listOf(7.0, 13.0, 21.0)
    private val DIAS = listOf("2027-05-04", "2028-11-20", "2030-01-20")
    private val HUMEDOS = setOf(Clima.LLUVIA, Clima.TORMENTA, Clima.NIEVE)

    private fun momento(dia: String, hora: Double = 13.0) = Momento(FichaDelDia.de(dia, "agente_red")!!, hora)
    private fun conObjeto(dia: String, hora: Double, o: String?, clima: Clima? = null) = momento(dia, hora).let { Momento(it.ficha.copy(objeto = o, clima = clima ?: it.ficha.clima), hora) }

    /** De 2026 a 2032 salen los doce y ninguno más, y todos los días sale el suyo. */
    @Test fun losObjetosSonLosDelCalendario() {
        val vistos = sortedSetOf<String>(); var d = LocalDate.of(2026, 1, 1); var dias = 0
        while (d.year <= 2032) {
            val m = momento(d.toString()); val o = m.ficha.objeto
            assertNotNull("$d: sin objeto", o); vistos += o!!; assertTrue("$d: $o no sale", ObjetosFrente.sale(m)); dias++; d = d.plusDays(1)
        }
        assertTrue(dias > 2500)
        assertEquals(ObjetosFrente.TODOS.toSortedSet(), vistos)
        assertEquals(12, ObjetosFrente.TODOS.size)
        assertFalse(ObjetosFrente.sale(conObjeto(DIAS[0], 13.0, null)))
        assertFalse("el de otra vida no sale aquí", ObjetosFrente.sale(conObjeto(DIAS[0], 13.0, "piedra")))
    }

    /** Todos tienen su puesto dentro del tablero, menos la chaqueta, que cuelga de la esquina; los chicos van agrandados. */
    @Test fun cadaUnoTieneSuPuestoYSuEscala() {
        assertEquals(ObjetosFrente.TODOS.toSet() - "chaqueta", ObjetosFrente.PUESTOS.keys); assertNull(ObjetosFrente.marco("chaqueta"))
        assertTrue(ObjetosFrente.TODOS.containsAll(ObjetosFrente.GRANDES)); assertTrue(ObjetosFrente.TODOS.containsAll(ObjetosFrente.SE_TAPA))
        val t = ObjetosFrente.TABLA; assertEquals(4, t.size)
        for ((id, s) in ObjetosFrente.PUESTOS) assertTrue("$id: fuera del tablero", s.x in t.minOf { it.x }..t.maxOf { it.x } && s.z in t.minOf { it.z }..t.maxOf { it.z })
        for (id in ObjetosFrente.TODOS) { val e = ObjetosFrente.escala(id); assertTrue("$id: escala $e", if (id in ObjetosFrente.GRANDES) e in 1f..2f else e in 3f..16f) }
    }

    /** Bajo la campana, solo lo que no se puede mojar y solo con agua o nieve; ahí no se moja ni se nieva. */
    @Test fun loQueNoSeMojaVaBajoLaCampana() {
        for (o in ObjetosFrente.TODOS) for (c in Clima.entries) {
            val tapado = ObjetosFrente.tapado(c, o); assertEquals("$o $c", o in ObjetosFrente.SE_TAPA && c in HUMEDOS, tapado)
            val L = LuzObjFrente(VistaFrente(conObjeto(DIAS[0], 13.0, o, c)), V3(1.9f, 1f, 6.4f), tapado)
            if (tapado) { assertEquals("$o $c", 0f, L.mojado, 0f); assertFalse("$o $c", L.nieva) } else assertEquals("$o $c", c == Clima.NIEVE, L.nieva)
        }
        assertFalse(ObjetosFrente.tapado(Clima.LLUVIA, null))
        assertEquals(setOf("soplete", "linterna", "chaqueta", "ficha"), ObjetosFrente.TODOS.toSet() - ObjetosFrente.SE_TAPA)
    }

    private val sePuedeDibujar: Boolean by lazy { runCatching { ImageBitmap(1, 1) }.isSuccess }
    private fun pide() = Assume.assumeTrue("esta JVM no tiene con qué dibujar (se dibuja en el arnés)", sePuedeDibujar)

    /** Lo que pinta [dibujo] en un lienzo transparente del tamaño del cuadro. */
    private fun pintar(dibujo: DrawScope.() -> Unit): PixelMap {
        val img = ImageBitmap(ANCHO.toInt(), ALTO.toInt()); CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(img), Size(ANCHO, ALTO)) { dibujo() }; return img.toPixelMap()
    }

    /**
     * Cada uno de los doce, a las tres horas y en seco: se pinta; mide 38 px o más por su lado mayor y no es un hilo; está en
     * el banco (no toca el casco, el radar ni la lámpara); y no pisa el suelo del gato, delante del rollo de la manguera.
     */
    @Test fun cadaUnoSeDibujaALasTresHoras() {
        pide()
        for (o in ObjetosFrente.TODOS) for (h in HORAS) {
            val px = pintar { with(ObjetosFrente) { objeto(VistaFrente(conObjeto(DIAS[0], h, o))) } }
            var x0 = 999; var y0 = 999; var x1 = -1; var y1 = -1; var n = 0; var gato = 0; var lampara = 0
            for (y in 0 until px.height) for (x in 0 until px.width) if (px[x, y].alpha > 0.6f) { n++; x0 = minOf(x0, x); y0 = minOf(y0, y); x1 = maxOf(x1, x); y1 = maxOf(y1, y); if (x < EscenaFrente.GATO_HASTA && y > EscenaFrente.PISO_GATO - 15f) gato++; if (x in 322..352 && y in 150..172) lampara++ }
            val donde = "$o a las $h ($x0..$x1 × $y0..$y1, $n puntos)"
            assertTrue("no se pinta: $donde", n > 0)
            assertTrue("muy chico para leerse a 380 px: $donde", maxOf(x1 - x0, y1 - y0) >= 38 && minOf(x1 - x0, y1 - y0) >= 20 && n >= 500)
            assertTrue("se sale del banco: $donde", x0 >= (if (o == "soplete") 218 else 227) && x1 <= 345 && y0 >= 144 && y1 <= 264)
            assertEquals("toca la campana de la lámpara: $donde", 0, lampara)
            assertEquals("pisa el suelo del gato: $donde", 0, gato)
        }
    }

    /** El enganche: en el cuadro entero, a las tres horas, el objeto cambia el banco, y nada más que lo suyo. */
    @Test fun elObjetoSaleEnElCuadro() {
        pide()
        for (h in HORAS) {
            fun cuadro(o: String?) = pintar { lienzo { with(EscenaFrente) { quieta(conObjeto(DIAS[0], h, o)) } } }
            val sin = cuadro(null)
            for (o in ObjetosFrente.TODOS) {
                val con = cuadro(o); var cambian = 0; var fuera = 0
                for (y in 0 until sin.height) for (x in 0 until sin.width) { val a = sin[x, y]; val b = con[x, y]
                    if (abs(a.red - b.red) + abs(a.green - b.green) + abs(a.blue - b.blue) > 0.12f) { cambian++; if (x < 200 || y < 140) fuera++ } }
                assertTrue("$o a las $h: apenas se nota en el cuadro ($cambian puntos)", cambian >= 400)
                assertEquals("$o a las $h: cambia lo que no es suyo", 0, fuera)
            }
        }
    }

    /** Con cada tiempo, a cuatro horas y en tres días (uno de nieve): ninguno falla al dibujarse. */
    @Test fun cadaUnoSeDibujaConCadaTiempo() {
        pide()
        for (dia in DIAS) for (h in HORAS + 3.0) for (c in Clima.entries) for (o in ObjetosFrente.TODOS)
            try { pintar { with(ObjetosFrente) { objeto(VistaFrente(conObjeto(dia, h, o, c))) } } } catch (x: Exception) { throw AssertionError("$dia a las $h con «$o» y $c: $x", x) }
    }

    /** El borde del tablero que usan los objetos es el del banco del cuadro: si el banco se mueve, se mueven con él. */
    @Test fun elTableroEsElDelBanco() {
        val t = ObjetosFrente.TABLA.map { p(it) }; assertTrue(t.minOf { it.y } > 195f && t.maxOf { it.y } < 225f); assertEquals(ObjetosFrente.TABLA[0].y, ObjetosFrente.ALTO, 0f)
        assertTrue(t.minOf { it.x } in 226f..240f)
    }
}
