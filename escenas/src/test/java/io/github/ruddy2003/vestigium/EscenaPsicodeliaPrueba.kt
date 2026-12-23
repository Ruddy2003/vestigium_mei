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
import io.github.ruddy2003.vestigium.ui.escenas.CamaraPsicodelia
import io.github.ruddy2003.vestigium.ui.escenas.CasasPsicodelia
import io.github.ruddy2003.vestigium.ui.escenas.EscenaPsicodelia
import io.github.ruddy2003.vestigium.ui.escenas.EscenaPsicodelia.Rotulo
import io.github.ruddy2003.vestigium.ui.escenas.EscenaPsicodelia.Senal
import io.github.ruddy2003.vestigium.ui.escenas.Momento
import io.github.ruddy2003.vestigium.ui.escenas.TipoAncla
import io.github.ruddy2003.vestigium.ui.escenas.escenaDe
import io.github.ruddy2003.vestigium.ui.escenas.lienzo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ALTO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.ui.escenas.recorteFranja
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.FichaDelDia
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assume
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

/**
 * El cuadro de Psicodelia (tanda S24: la calle Page) cuenta lo mismo que su cuento: los carteles del poste, las casas que se van
 * pintando, la ventana de David, sus días señalados, las noches de los viernes y las de tinta salen de la ficha, y aquí se
 * comparan con su calendario (`AnioG9.kt`) todos los días de 2026 a 2032. Además, se dibuja con y sin cada señal, y el cuadro
 * tiene que cambiar.
 */
class EscenaPsicodeliaPrueba {
    private fun momento(dia: String, hora: Double = 13.0) = Momento(FichaDelDia.de(dia, "cartelista")!!, hora)
    private fun cadaDia(hora: Double = 13.0, hacer: (LocalDate, Momento) -> Unit) { var d = LocalDate.of(2026, 1, 1); while (d.year <= 2032) { hacer(d, momento(d.toString(), hora)); d = d.plusDays(1) } }

    /** El mismo día, sin nada señalado y con lo que se pida: una clave, un estado, un arco o un tiempo. */
    private fun con(dia: String, hora: Double, clave: String? = null, estado: String? = null, arcos: Map<String, Double> = emptyMap(), clima: Clima? = null): Momento {
        val f = momento(dia, hora).ficha
        return Momento(f.copy(especiales = emptyList(), noche = clave, estado = estado, arcos = f.arcos + arcos, clima = clima ?: f.clima), hora)
    }

    @Test fun laEscenaEsLaDeDavid() {
        assertEquals(listOf("cartelista"), EscenaPsicodelia.vidas)
        assertEquals("psicodelia", OtrasVidas.porId("cartelista")!!.tema)
        assertTrue(escenaDe(TemaId.PSICODELIA) === EscenaPsicodelia)
    }

    /** Cada clave de escena de su calendario tiene su señal, y sin clave no hay señales. */
    @Test fun cadaClaveTieneSuSenal() {
        val vistas = HashSet<Senal>(); val claves = HashSet<String>()
        cadaDia(22.0) { d, m ->
            val s = EscenaPsicodelia.senales(m); vistas += s; claves += m.claves
            assertEquals("$d: ${m.claves} y $s", m.claves.size, s.size)
        }
        assertEquals("alguna señal no la usa ningún día", Senal.entries.toSet(), vistas)
        assertEquals(setOf("carteles", "rotulo", "radio", "parque", "mudanza", "luz_negra", "pintura", "cerrado", "fiesta", "humo", "noche_tinta"), claves)
    }

    /** `humo` y `noche_tinta` solo actúan de 20 a 4 h; el resto del día, el cuadro de siempre. `humo`, los viernes de su año histórico (y la primera vez, que es un día señalado). */
    @Test fun lasNochesSoloDeOchoACuatro() {
        for (h in 0..23) cadaDia(h + 0.5) { d, m ->
            val noche = h >= 20 || h < 4
            assertEquals("$d a las $h", noche && m.con("humo"), EscenaPsicodelia.deHumo(m)); assertEquals("$d a las $h", noche && m.con("noche_tinta"), EscenaPsicodelia.deTinta(m))
            assertFalse("$d: las dos a la vez", EscenaPsicodelia.deHumo(m) && EscenaPsicodelia.deTinta(m))
            if (EscenaPsicodelia.deHumo(m) && m.ficha.especiales.none { it.dia.escena == "humo" }) assertEquals(d.toString(), DayOfWeek.FRIDAY, LocalDate.of(m.ficha.anioHistorico, d.monthValue, 1).let { it.withDayOfMonth(minOf(d.dayOfMonth, it.lengthOfMonth())) }.dayOfWeek)
            if (EscenaPsicodelia.deTinta(m)) assertTrue(d.toString(), EscenaPsicodelia.seMueve(m))
        }
        assertTrue(EscenaPsicodelia.deHumo(momento("2027-03-12", 22.0))); assertFalse(EscenaPsicodelia.deHumo(momento("2027-03-11", 22.0)))
        assertTrue(EscenaPsicodelia.deTinta(momento("2029-07-29", 23.0))); assertFalse(EscenaPsicodelia.deTinta(momento("2029-07-29", 19.0)))
    }

    /** La ventana de David: encendida de tarde y de noche, y nunca los días de Monterey. */
    @Test fun laVentanaDeDavid() {
        var monterey = 0
        for (h in 0..23) cadaDia(h + 0.5) { d, m ->
            val esperada = m.estado != "monterey" && (h >= 15 || h < 3 || m.con("radio") && h <= 6)
            assertEquals("$d a las $h", esperada, EscenaPsicodelia.ventanaDeDavid(m)); if (h == 21 && m.estado == "monterey") monterey++
        }
        assertEquals(3, monterey)
    }

    /** Los carteles del poste, las letras de la lavandería y la tienda de la esquina, a lo largo de los cinco años. */
    @Test fun loQueCambiaConLosAnios() {
        cadaDia { d, m ->
            val n = EscenaPsicodelia.cartelesDelPoste(m); val a = m.arco("carteles"); assertTrue("$d: $n con $a", n in 0..5 && (n == 0) == (a <= 0.01f))
            assertEquals(d.toString(), m.con("rotulo"), EscenaPsicodelia.rotulo(m) == Rotulo.NUEVO)
        }
        assertEquals(0, EscenaPsicodelia.cartelesDelPoste(momento("2027-01-10"))); assertEquals(5, EscenaPsicodelia.cartelesDelPoste(momento("2029-08-15")))
        assertEquals(Rotulo.NADA, EscenaPsicodelia.rotulo(momento("2027-06-25"))); assertEquals(Rotulo.NUEVO, EscenaPsicodelia.rotulo(momento("2027-06-26"))); assertEquals(Rotulo.VIEJO, EscenaPsicodelia.rotulo(momento("2027-06-27")))
        assertFalse(EscenaPsicodelia.tiendaCerrada(momento("2031-08-29"))); assertTrue(EscenaPsicodelia.tiendaCerrada(momento("2031-08-30"))); assertTrue(EscenaPsicodelia.tiendaCerrada(momento("2031-12-31")))
    }

    /** La niebla: entera el día de niebla; los demás, más de mañana y al atardecer que a mediodía, y más en verano que en septiembre. */
    @Test fun laNieblaYLasEstaciones() {
        cadaDia { d, m ->
            val n = EscenaPsicodelia.niebla(m); assertTrue("$d: $n", n in 0f..1f); if (m.ficha.clima == Clima.NIEBLA) assertEquals(d.toString(), 1f, n, 0f)
            assertTrue(d.toString(), EscenaPsicodelia.verdor(m) in 0f..1f); assertTrue(d.toString(), EscenaPsicodelia.mojado(m) in 0f..1f)
        }
        fun n(dia: String, h: Double) = EscenaPsicodelia.niebla(con(dia, h, clima = Clima.DESPEJADO))
        assertTrue(n("2029-07-15", 7.0) > 2f * n("2029-07-15", 13.0)); assertTrue(n("2029-07-15", 19.0) > 2f * n("2029-07-15", 13.0)); assertTrue(n("2029-07-15", 13.0) > n("2029-09-15", 13.0))
        assertTrue(EscenaPsicodelia.verdor(momento("2029-03-01")) > 0.9f); assertTrue(EscenaPsicodelia.verdor(momento("2029-09-15")) < 0.05f)
    }

    /** El gato tiene suelo, sitio alto y abrigo, y todo cae dentro del cuadro. */
    @Test fun losSitios() {
        cadaDia { d, m ->
            val anclas = EscenaPsicodelia.anclas(m)
            for (t in listOf(TipoAncla.SUELO, TipoAncla.MIRADOR, TipoAncla.ABRIGO, TipoAncla.OBJETO)) assertTrue("$d: $t", anclas.any { it.tipo == t })
            assertTrue(d.toString(), anclas.first { it.tipo == TipoAncla.SUELO }.let { it.hasta - it.x } >= 110f)
            assertTrue(d.toString(), anclas.all { it.x in 0f..ANCHO && it.hasta in 0f..ANCHO && it.y in 0f..ALTO })
        }
        for (h in listOf(2.0, 7.0, 13.0, 21.0)) { val luz = EscenaPsicodelia.luzDelGato(momento("2029-12-21", h), Offset(210f, 274f)); assertTrue(luz.noche in 0f..1f); assertTrue(luz.tono(Color.White).red > 0.2f) }
    }

    /** La cuesta baja hacia la izquierda, la casa de la señora Petrakis es la más alta, y la franja del fondo del teléfono la coge entera. */
    @Test fun laCamaraYLaFranja() {
        val cerca = CamaraPsicodelia.pie(3f, CamaraPsicodelia.FACHADA); val lejos = CamaraPsicodelia.pie(30f, CamaraPsicodelia.FACHADA)
        assertTrue(lejos.x < cerca.x && lejos.y > cerca.y && cerca.y > CamaraPsicodelia.H)
        fun cima(h: io.github.ruddy2003.vestigium.ui.escenas.CasaPsicodelia) = CamaraPsicodelia.p(h.medio, CamaraPsicodelia.FACHADA, h.base + h.alto).y
        val casa = CasasPsicodelia.PETRAKIS; assertTrue(CasasPsicodelia.FILA.all { it === casa || cima(it) > cima(casa) })
        val r = recorteFranja(1080, 2400, EscenaPsicodelia.franjaFondo); val u = ANCHO / r.anchoCuadro; val x0 = r.izquierda * u; val x1 = x0 + 1080 * u
        assertTrue("$x0", x0 < CamaraPsicodelia.p(casa.s1, CamaraPsicodelia.FACHADA, casa.base + 3f).x); assertTrue("$x1", x1 > CamaraPsicodelia.p(casa.s0, CamaraPsicodelia.FACHADA, casa.base + 3f).x)
    }

    // ---------------------------------------------------------------- El dibujo

    private val hay: Boolean by lazy { runCatching { ImageBitmap(2, 2) }.isSuccess }
    private fun pinta(m: Momento, reloj: Float? = null, w: Int = W): IntArray {
        val h = (w * 3 + 3) / 4; val imagen = ImageBitmap(w, h)
        CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(imagen), Size(w.toFloat(), w * 0.75f)) { lienzo { with(EscenaPsicodelia) { quieta(m); if (reloj != null) viva(m, reloj) } } }
        return IntArray(w * h).also { imagen.readPixels(it) }
    }
    /** Cuántos píxeles cambian de verdad entre dos cuadros. */
    private fun distintos(a: IntArray, b: IntArray, cuanto: Int = 12) = a.indices.count { i -> listOf(0, 8, 16).any { s -> kotlin.math.abs((a[i] shr s and 255) - (b[i] shr s and 255)) > cuanto } }

    /** Cada clave, cada arco y el estado cambian el dibujo, a las horas en que tienen que verse; y `humo` y `noche_tinta`, de día, no lo tocan. */
    @Test fun cadaSenalSeVe() {
        Assume.assumeTrue("sin gráficos en esta máquina", hay)
        val dia = "2028-03-12"
        for (clave in listOf("carteles", "rotulo", "parque", "mudanza", "pintura", "cerrado", "fiesta")) for (h in listOf(13.0, 21.0)) distintos(pinta(con(dia, h)), pinta(con(dia, h, clave))).let { assertTrue("$clave a las $h: $it píxeles", it >= 20) }
        for (clave in listOf("radio", "luz_negra")) distintos(pinta(con(dia, 21.0)), pinta(con(dia, 21.0, clave))).let { assertTrue("$clave: $it píxeles", it >= 20) }
        for (clave in listOf("humo", "noche_tinta")) {
            for (h in listOf(4.0, 7.0, 13.0, 19.5)) assertEquals("$clave a las $h", 0, distintos(pinta(con(dia, h)), pinta(con(dia, h, clave)), 0))
            for (h in listOf(20.0, 23.0, 3.5)) distintos(pinta(con(dia, h)), pinta(con(dia, h, clave)), 4).let { assertTrue("$clave a las $h: $it píxeles", it >= if (clave == "humo") 400 else W * 60) }
        }
        for (h in listOf(17.0, 21.0)) distintos(pinta(con(dia, h)), pinta(con(dia, h, estado = "monterey"))).let { assertTrue("monterey a las $h: $it píxeles", it >= 60) }
        for ((arco, pasos) in mapOf("carteles" to listOf(0.0, 0.2, 0.6, 1.0), "casa" to listOf(0.0, 0.3, 0.6, 1.0), "calle" to listOf(0.0, 0.1, 0.25))) for ((a, b) in pasos.zipWithNext())
            distintos(pinta(con(dia, 13.0, arcos = mapOf(arco to a))), pinta(con(dia, 13.0, arcos = mapOf(arco to b)))).let { assertTrue("$arco de $a a $b: $it píxeles", it >= 20) }
    }

    /** La noche de tinta son tintas planas: casi todo el cuadro cabe en seis colores, el negro no se come el primer plano, y lo vivo se mueve poco. */
    @Test fun laNocheDeTintaEsUnCartel() {
        Assume.assumeTrue("sin gráficos en esta máquina", hay)
        for (dia in listOf("2029-07-29", "2029-02-04")) {
            val m = momento(dia, 23.0); val w = 4 * W; val q = pinta(m, w = w); // en grande: el suavizado de los bordes pesa menos
            val cuenta = q.toList().groupingBy { it and 0xFFFFFF }.eachCount().entries.sortedByDescending { it.value }
            val planos = cuenta.take(6).sumOf { it.value }; assertTrue("$dia: ${planos * 100 / q.size} %", planos > q.size * 0.62)
            val abajo = q.toList().subList(w * 420, w * 570); val negros = abajo.count { (it shr 16 and 255) < 40 && (it shr 8 and 255) < 40 && (it and 255) < 50 }
            assertTrue("$dia: ${negros * 100 / abajo.size} % de negro abajo", negros < abajo.size * 0.4)
            val mueve = distintos(pinta(m, 3f), pinta(m, 4f)); assertTrue("$dia: $mueve", mueve in 1..(W * 143 / 12))
        }
    }

    @Test fun elMismoMomentoDaLoMismo() {
        for (h in listOf(7.0, 13.0, 21.0, 23.5)) { val a = momento("2030-08-10", h); val b = momento("2030-08-10", h); assertEquals(a.sello, b.sello); assertEquals(EscenaPsicodelia.senales(a), EscenaPsicodelia.senales(b)); if (hay) assertEquals(0, distintos(pinta(a), pinta(b), 0)) }
    }

    /** Se dibuja, quieto y vivo, con cada señal, estado y tiempo, a varias horas. */
    @Test fun seDibujaEnTodo() {
        Assume.assumeTrue("sin gráficos en esta máquina", hay)
        val dias = LinkedHashMap<String, String>()
        cadaDia(22.0) { d, m -> (EscenaPsicodelia.senales(m).map { it.name } + "estado ${m.estado}" + "carteles ${EscenaPsicodelia.cartelesDelPoste(m)}" + "temporada ${m.ficha.temporada}" + "tiempo ${m.ficha.clima}" + "mes ${d.monthValue}").forEach { dias.putIfAbsent(it, d.toString()) } }
        for (dia in dias.values.distinct()) for (h in listOf(2.0, 6.0, 13.0, 18.7, 21.0)) pinta(momento(dia, h), 37.3f)
        for (c in Clima.entries) for (clave in listOf(null, "noche_tinta", "humo", "fiesta")) for (h in listOf(7.0, 13.0, 19.0, 23.0)) pinta(con("2029-08-15", h, clave, clima = c), 5f)
    }

    private companion object { const val W = 190 }
}
