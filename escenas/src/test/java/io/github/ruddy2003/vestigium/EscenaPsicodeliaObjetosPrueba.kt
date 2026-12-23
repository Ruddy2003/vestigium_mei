package io.github.ruddy2003.vestigium

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import io.github.ruddy2003.vestigium.ui.escenas.CamaraPsicodelia
import io.github.ruddy2003.vestigium.ui.escenas.ColorPsicodelia
import io.github.ruddy2003.vestigium.ui.escenas.EscenaPsicodelia
import io.github.ruddy2003.vestigium.ui.escenas.Momento
import io.github.ruddy2003.vestigium.ui.escenas.ObjetosPsicodelia
import io.github.ruddy2003.vestigium.ui.escenas.TintaPsicodelia
import io.github.ruddy2003.vestigium.ui.escenas.TipoAncla
import io.github.ruddy2003.vestigium.ui.escenas.VistaPsicodelia
import io.github.ruddy2003.vestigium.ui.escenas.lienzo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ALTO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.FichaDelDia
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assume
import org.junit.Test
import java.time.LocalDate
import kotlin.math.abs

/**
 * Los doce objetos del día de David (`ObjetosPsicodelia`, S24), en la tapa del cajón de discos: que son los del calendario y salen todos
 * los días; que cada uno tiene su sitio en la tapa y su escala; que la tapa que usan es la que dibuja el cuadro; que **cada uno de los doce
 * se dibuja a las 7:00, a las 13:00 y a las 21:00, y en la noche de tinta**, de un tamaño que se lee a 380 px y sin salirse de su sitio; que en
 * tinta solo usa las planchas del cartel; que cambia el cuadro de ese día, y nada más que lo suyo, y que la lluvia solo moja el canto.
 */
class EscenaPsicodeliaObjetosPrueba {
    private val HORAS = listOf(7.0, 13.0, 21.0)
    private val DIA = "2029-04-10"
    private val TINTAS = listOf(ColorPsicodelia.MAGENTA, ColorPsicodelia.BERMELLON, ColorPsicodelia.ULTRAMAR, ColorPsicodelia.NEGRO, ColorPsicodelia.PAPEL, TintaPsicodelia.VIOLETA)

    private fun momento(dia: String, hora: Double = 13.0) = Momento(FichaDelDia.de(dia, "cartelista")!!, hora)

    /** El día [DIA], sin nada señalado, con el objeto, el tiempo y la noche que se pidan. */
    private fun con(hora: Double, o: String?, clima: Clima = Clima.DESPEJADO, noche: String? = null) = momento(DIA, hora).let { Momento(it.ficha.copy(especiales = emptyList(), noche = noche, estado = null, objeto = o, clima = clima), hora) }

    /** De 2026 a 2032 salen los doce y ninguno más, y todos los días sale el suyo. */
    @Test fun losObjetosSonLosDelCalendario() {
        val vistos = sortedSetOf<String>(); var d = LocalDate.of(2026, 1, 1)
        while (d.year <= 2032) { val m = momento(d.toString()); val o = m.ficha.objeto; assertNotNull("$d: sin objeto", o); vistos += o!!; assertTrue("$d: $o no sale", ObjetosPsicodelia.sale(m)); d = d.plusDays(1) }
        assertEquals(ObjetosPsicodelia.TODOS.toSortedSet(), vistos); assertEquals(12, ObjetosPsicodelia.TODOS.size)
        assertFalse(ObjetosPsicodelia.sale(con(13.0, null))); assertFalse("el de otra vida no sale aquí", ObjetosPsicodelia.sale(con(13.0, "piedra")))
    }

    /** Cada uno, dentro de la tapa; los grandes, casi a su tamaño; los chicos, agrandados. */
    @Test fun cadaUnoTieneSuSitioYSuEscala() {
        assertEquals(ObjetosPsicodelia.TODOS.toSet(), ObjetosPsicodelia.PUESTOS.keys); assertTrue(ObjetosPsicodelia.TODOS.containsAll(ObjetosPsicodelia.GRANDES + ObjetosPsicodelia.DEL_OFICIO))
        val t = ObjetosPsicodelia.TAPA
        for ((id, s) in ObjetosPsicodelia.PUESTOS) {
            assertTrue("$id: fuera de la tapa", s.x in t.minOf { it.x }..t.maxOf { it.x } && s.z in t.minOf { it.z }..t.maxOf { it.z })
            assertTrue("$id: escala ${s.escala}", if (id in ObjetosPsicodelia.GRANDES) s.escala in 1f..1.6f else s.escala in 2f..12f)
        }
        // El ancla del gato que mira el objeto cae en la tapa.
        val a = EscenaPsicodelia.anclas(con(13.0, "flor")).first { it.tipo == TipoAncla.OBJETO }; val q = t.map { CamaraPsicodelia.p(it) }
        assertTrue(a.x in q.minOf { it.x }..q.maxOf { it.x } && a.y in q.minOf { it.y }..q.maxOf { it.y })
    }

    private val sePuedeDibujar: Boolean by lazy { runCatching { ImageBitmap(1, 1) }.isSuccess }
    private fun pide() = Assume.assumeTrue("esta JVM no tiene con qué dibujar (se dibuja en el arnés)", sePuedeDibujar)

    /** Lo que pinta [dibujo] en un lienzo transparente del tamaño del cuadro, agrandado [veces]. */
    private fun pintar(veces: Int = 1, dibujo: DrawScope.() -> Unit): PixelMap {
        val img = ImageBitmap(ANCHO.toInt() * veces, ALTO.toInt() * veces); CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(img), Size(ANCHO * veces, ALTO * veces)) { scale(veces.toFloat(), Offset.Zero) { dibujo() } }; return img.toPixelMap()
    }
    private fun objeto(m: Momento, veces: Int = 1) = pintar(veces) { with(ObjetosPsicodelia) { objeto(VistaPsicodelia(m)) } }
    private fun cuadro(m: Momento) = pintar { lienzo { with(EscenaPsicodelia) { quieta(m) } } }
    private fun distan(a: Color, b: Color) = abs(a.red - b.red) + abs(a.green - b.green) + abs(a.blue - b.blue)

    /** Los momentos en que se comprueba cada objeto: las tres horas y la noche de tinta. */
    private fun momentos(o: String?) = HORAS.map { "a las $it" to con(it, o) } + ("en tinta" to con(23.0, o, noche = "noche_tinta"))

    /**
     * Cada uno de los doce, a las tres horas y en tinta: se pinta; mide 38 puntos o más por su lado mayor y 20 o más por el menor; y no se sale de
     * su sitio: no pisa el suelo del gato, a la izquierda del cajón, ni llega a la lámpara.
     */
    @Test fun cadaUnoSeDibujaALasTresHorasYEnTinta() {
        pide()
        for (o in ObjetosPsicodelia.TODOS) for ((cuando, m) in momentos(o)) {
            val px = objeto(m); var x0 = 999; var y0 = 999; var x1 = -1; var y1 = -1; var n = 0
            for (y in 0 until px.height) for (x in 0 until px.width) if (px[x, y].alpha > 0.7f) { n++; x0 = minOf(x0, x); y0 = minOf(y0, y); x1 = maxOf(x1, x); y1 = maxOf(y1, y) }
            val donde = "$o $cuando ($x0..$x1 × $y0..$y1, $n puntos)"
            assertTrue("no se pinta: $donde", n > 0)
            assertTrue("muy chico para leerse a 380 px: $donde", maxOf(x1 - x0, y1 - y0) >= 38 && minOf(x1 - x0, y1 - y0) >= 20 && n >= 420)
            assertTrue("se sale de su sitio: $donde", x0 >= 266 && x1 <= 372 && y0 >= 166 && y1 <= 284)
        }
    }

    /** En la noche de tinta, solo las planchas del cartel y el papel, planas; y no menos de cuatro en cada objeto. A la misma hora, los viernes (`humo`), de gouache. */
    @Test fun enTintaSoloLasPlanchasDelCartel() {
        pide()
        for (o in ObjetosPsicodelia.TODOS) {
            val px = objeto(con(23.0, o, noche = "noche_tinta"), 3); val cuenta = IntArray(TINTAS.size); var llenos = 0
            for (y in 0 until px.height) for (x in 0 until px.width) { val c = px[x, y]; if (c.alpha < 0.99f) continue; llenos++; val i = TINTAS.indexOfFirst { distan(it, c) < 0.03f }; if (i >= 0) cuenta[i]++ }
            assertTrue("$o: ${cuenta.toList()} de $llenos", cuenta.sum() > 0.75f * llenos); assertTrue("$o usa pocas planchas: ${cuenta.toList()}", cuenta.count { it > 0.02f * llenos } >= 4)
            val viernes = objeto(con(23.0, o, noche = "humo")); var planos = 0; var todos = 0
            for (y in 0 until viernes.height) for (x in 0 until viernes.width) { val c = viernes[x, y]; if (c.alpha < 0.99f) continue; todos++; if (TINTAS.any { distan(it, c) < 0.03f }) planos++ }
            assertTrue("$o: un viernes no se imprime ($planos de $todos)", planos < 0.05f * todos)
        }
    }

    /** El enganche: en el cuadro entero, a las tres horas y en tinta, el objeto cambia la tapa del cajón, y nada más que lo suyo. */
    @Test fun elObjetoSaleEnElCuadro() {
        pide()
        val sin = momentos(null).map { cuadro(it.second) }
        for (o in ObjetosPsicodelia.TODOS) for ((i, par) in momentos(o).withIndex()) {
            val con = cuadro(par.second); var cambian = 0; var fuera = 0
            for (y in 0 until con.height) for (x in 0 until con.width) if (distan(sin[i][x, y], con[x, y]) > 0.12f) { cambian++; if (x < 264 || y < 166) fuera++ }
            assertTrue("$o ${par.first}: apenas se nota en el cuadro ($cambian puntos)", cambian >= 420); assertEquals("$o ${par.first}: cambia lo que no es suyo", 0, fuera)
        }
    }

    /** Con cada tiempo y a cinco horas, de gouache y en tinta: ninguno falla al dibujarse. */
    @Test fun cadaUnoSeDibujaConCadaTiempo() {
        pide()
        for (h in HORAS + 3.0 + 18.7) for (c in Clima.entries) for (n in listOf(null, "noche_tinta")) for (o in ObjetosPsicodelia.TODOS)
            try { objeto(con(h, o, c, n)) } catch (x: Exception) { throw AssertionError("$o a las $h con $c y $n: $x", x) }
    }

    /** Con lluvia solo se moja el canto izquierdo de la tapa, que asoma del alero: lo que se pinta de más no pasa de ahí. */
    @Test fun laLluviaSoloMojaElCanto() {
        pide()
        for (o in ObjetosPsicodelia.TODOS) {
            val seco = objeto(con(13.0, o)); val mojado = objeto(con(13.0, o, Clima.LLUVIA)); var gotas = 0; var fuera = 0
            for (y in 0 until seco.height) for (x in 0 until seco.width) if (mojado[x, y].alpha > 0.3f && seco[x, y].alpha < 0.05f) { gotas++; if (x > 300) fuera++ }
            assertTrue("$o: no salpica ($gotas)", gotas > 20); assertTrue("$o: moja lo que está bajo el alero ($fuera)", fuera <= 6) // el filo de una sombra puede cambiar un punto
        }
    }

    /** La tapa que usan los objetos es la que dibuja el cuadro: en tinta, el papel llena su contorno y se acaba justo fuera. Si el cajón se mueve, esto falla. */
    @Test fun laTapaEsLaDelCajon() {
        pide()
        val px = cuadro(con(23.0, null, noche = "noche_tinta")); val (di, dd, ad, ai) = ObjetosPsicodelia.TAPA.map { CamaraPsicodelia.p(it) }
        fun papel(q: Offset) = distan(px[q.x.toInt().coerceIn(0, px.width - 1), q.y.toInt().coerceIn(0, px.height - 1)], ColorPsicodelia.PAPEL) < 0.05f
        fun entre(a: Offset, b: Offset, t: Float) = a + (b - a) * t
        val ts = (1..19).map { it / 20f }
        val dentro = ts.flatMap { t -> (1..9).map { s -> entre(entre(di, dd, t), entre(ai, ad, t), s / 10f) } }
        assertTrue("dentro: ${dentro.count(::papel)} de ${dentro.size}", dentro.count(::papel) > 0.8f * dentro.size)
        val delante = ts.map { entre(di, dd, it) + Offset(0f, 2.5f) }; val detras = ts.map { entre(ai, ad, it) + Offset(0f, -2.5f) }; val izquierda = ts.map { entre(di, ai, it) + Offset(-2.5f, 0f) }
        for ((lado, ps) in listOf("delante" to delante, "detrás" to detras, "a la izquierda" to izquierda)) assertTrue("$lado: ${ps.count(::papel)} de ${ps.size}", ps.count(::papel) <= 2)
        assertEquals(CamaraPsicodelia.RELLANO + 1.03f * 0.68f, ObjetosPsicodelia.ALTO, 0.001f)
    }
}
