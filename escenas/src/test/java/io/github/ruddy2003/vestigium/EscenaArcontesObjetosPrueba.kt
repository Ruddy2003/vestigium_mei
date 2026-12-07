package io.github.ruddy2003.vestigium

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import io.github.ruddy2003.vestigium.ui.escenas.CobertizoArcontes
import io.github.ruddy2003.vestigium.ui.escenas.DelanteArcontes
import io.github.ruddy2003.vestigium.ui.escenas.EscenaArcontes
import io.github.ruddy2003.vestigium.ui.escenas.LuzObjetoArcontes
import io.github.ruddy2003.vestigium.ui.escenas.Momento
import io.github.ruddy2003.vestigium.ui.escenas.ObjetosArcontes
import io.github.ruddy2003.vestigium.ui.escenas.SitioArcontes
import io.github.ruddy2003.vestigium.ui.escenas.VistaArcontes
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

/**
 * Los doce objetos del día de Eleazar (`ObjetosArcontes`, tanda S20): que son los del calendario, cuáles son grandes, que
 * ninguno sale dos veces (el cuadro quita su cuchillo, su cesto, su saco abierto o un ánfora el día que son el objeto), que
 * los grandes devuelven su cosa con la sombra en el lienzo, que en «el secadero sin él» no hay objeto, que la lámpara arde
 * de noche y que la orilla se dibuja con cada uno a las 7, 13, 19 y 21 y con cada clima.
 */
class EscenaArcontesObjetosPrueba {
    private val dia = "2027-05-05"
    private fun momento(dia: String, hora: Double = 13.0) = Momento(FichaDelDia.de(dia, "iniciado")!!, hora)
    private fun con(m: Momento, objeto: String?, clima: Clima = m.ficha.clima) = Momento(m.ficha.copy(objeto = objeto, clima = clima), m.hora)
    private fun cadaDia(hora: Double = 13.0, hacer: (LocalDate, Momento) -> Unit) { var d = LocalDate.of(2026, 1, 1); while (d.year <= 2032) { hacer(d, momento(d.toString(), hora)); d = d.plusDays(1) } }
    private val sePuedeDibujar: Boolean by lazy { runCatching { ImageBitmap(1, 1) }.isSuccess }

    @Test fun losObjetosSonLosDelCalendario() {
        val delCalendario = sortedSetOf<String>()
        cadaDia { _, m -> m.ficha.objeto?.let { delCalendario += it } }
        assertEquals(ObjetosArcontes.TODOS.toSortedSet(), delCalendario)
        assertEquals(12, ObjetosArcontes.TODOS.size)
    }

    /** Cinco grandes (el ánfora, el saco de sal, la red, la jarra y la barca); las listas del contrato, dentro de los doce. */
    @Test fun lasListasDelContrato() {
        assertEquals(setOf("anfora", "sal", "red", "jarra", "barca"), ObjetosArcontes.GRANDES)
        assertEquals(setOf("cuchillo", "cesto", "sal"), ObjetosArcontes.QUITA_DEL_CUADRO)
        assertEquals(ObjetosArcontes.TODOS.toSet(), ObjetosArcontes.DIBUJADOS)
        assertTrue(ObjetosArcontes.TODOS.containsAll(ObjetosArcontes.GRANDES + ObjetosArcontes.YA_EN_EL_CUADRO + ObjetosArcontes.QUITA_DEL_CUADRO))
        assertTrue(ObjetosArcontes.YA_EN_EL_CUADRO.containsAll(ObjetosArcontes.QUITA_DEL_CUADRO))
        assertFalse(ObjetosArcontes.esGrande(null as String?))
        cadaDia { d, m -> val o = m.ficha.objeto ?: return@cadaDia; assertEquals("$d: $o", o in ObjetosArcontes.GRANDES, ObjetosArcontes.esGrande(m)) }
    }

    /**
     * Ninguno sale dos veces: el día del cuchillo, del cesto o de la sal, el cuadro no pinta el suyo; el día del ánfora, al
     * sol queda una menos. Los demás que el cuadro ya tiene (la red tendida, las barcas, los plomos, la lámpara del nicho)
     * son otros: el del día es el que está «bien a la vista». Lo vigila cada día de 2026 a 2032.
     */
    @Test fun ningunoSaleDosVeces() {
        for (pieza in ObjetosArcontes.QUITA_DEL_CUADRO) for (otra in ObjetosArcontes.TODOS + listOf(null)) {
            val m = con(momento(dia), otra)
            assertEquals("$pieza el día de $otra", otra != pieza, ObjetosArcontes.elCuadroPinta(m, pieza))
        }
        val alSol = CobertizoArcontes.alSol(con(momento(dia), null)).size
        for (o in ObjetosArcontes.TODOS) assertEquals(o, if (o == "anfora") alSol - 1 else alSol, CobertizoArcontes.alSol(con(momento(dia), o)).size)
        val pie = SitioArcontes.PIE_GRANDE; val apoyo = SitioArcontes.APOYO_GRANDE
        cadaDia { d, m ->
            val o = m.ficha.objeto ?: return@cadaDia
            val g = ObjetosArcontes.grande(m, VistaArcontes(m, ligera = true).p, pie, apoyo, 2.9f)
            assertEquals("$d: el grande de «$o»", o in ObjetosArcontes.GRANDES && !EscenaArcontes.provisional(m), g != null)
            for (pieza in ObjetosArcontes.QUITA_DEL_CUADRO) assertEquals("$d: $pieza el día de «$o»", pieza != o || EscenaArcontes.provisional(m), ObjetosArcontes.elCuadroPinta(m, pieza))
        }
    }

    /**
     * Cada grande devuelve su cosa con el pie que se le dio, y su forma es su sombra en el suelo: cae en el lienzo y nace al
     * pie de la cosa. Lo mismo dos veces da lo mismo. En la orilla y en otro sitio, a otra escala (el cuarto del círculo).
     */
    @Test fun losGrandesDevuelvenSuCosaYSuSombraCaeEnElLienzo() {
        val sitios = listOf(Triple(SitioArcontes.PIE_GRANDE, SitioArcontes.APOYO_GRANDE, 2.9f), Triple(Offset(120f, 250f), Offset(150f, 200f), 2f), Triple(Offset(300f, 240f), Offset(280f, 200f), 3.6f))
        for ((pie, apoyo, escala) in sitios) for (h in listOf(7.0, 13.0, 19.0, 21.0)) {
            val base = momento(dia, h); val p = VistaArcontes(base, ligera = true).pincel(pie.x, pie.y)
            for (o in ObjetosArcontes.TODOS) {
                val m = con(base, o)
                val g = ObjetosArcontes.grande(m, p, pie, apoyo, escala)
                assertEquals("$h $o: la entrada sin cuadro", o in ObjetosArcontes.GRANDES, ObjetosArcontes.grande(o, LuzObjetoArcontes(p), pie, apoyo, escala) != null)
                if (o !in ObjetosArcontes.GRANDES) { assertNull("$h $o", g); continue }
                assertNotNull("$h $o", g); g!!
                assertEquals("$h $o", pie, g.pie)
                val caja = g.forma.getBounds(); val metro = 30f * escala
                assertFalse("$h $o: la sombra está vacía", caja.isEmpty)
                assertTrue("$h $o: la sombra cae en el lienzo ($caja)", caja.center.x in 0f..ANCHO && caja.center.y in 0f..ALTO + 20f && caja.top < ALTO)
                assertTrue("$h $o: la sombra nace al pie ($caja, pie $pie)", caja.bottom >= pie.y - 0.4f * metro && caja.bottom <= pie.y + 0.4f * metro)
                assertTrue("$h $o: la sombra no se va lejos ($caja)", caja.width < 1.6f * metro && caja.height < 1.4f * metro)
                assertEquals("$h $o", caja, ObjetosArcontes.grande(m, p, pie, apoyo, escala)!!.forma.getBounds())
            }
        }
    }

    /** En «el secadero sin él» (Jerusalén y la huida) no hay objeto: ni chico, ni grande, ni lámpara; el cuadro lo pinta todo. */
    @Test fun enElSecaderoSinElNoHayObjeto() {
        var provisionales = 0
        cadaDia(21.0) { d, m ->
            if (!EscenaArcontes.provisional(m)) return@cadaDia
            provisionales++
            for (o in ObjetosArcontes.TODOS) {
                val mo = con(m, o)
                assertFalse("$d $o", ObjetosArcontes.sale(mo))
                assertFalse("$d $o", ObjetosArcontes.hoyEs(mo, o))
                assertNull("$d $o", ObjetosArcontes.grande(mo, VistaArcontes(mo, ligera = true).p, SitioArcontes.PIE_GRANDE, SitioArcontes.APOYO_GRANDE, 2.9f))
                assertEquals("$d $o", 0f, ObjetosArcontes.lamparaEncendida(mo, 1f), 0f)
                assertNull("$d $o", DelanteArcontes.lumbreDelObjeto(VistaArcontes(mo, ligera = true)))
                for (pieza in ObjetosArcontes.QUITA_DEL_CUADRO) assertTrue("$d $o $pieza", ObjetosArcontes.elCuadroPinta(mo, pieza))
                assertEquals("$d $o", CobertizoArcontes.alSol(con(m, null)).size, CobertizoArcontes.alSol(mo).size)
            }
        }
        assertTrue("no hay días del secadero sin él", provisionales > 0)
    }

    /** La lámpara arde en cuanto oscurece y hasta que se acaba el aceite, de madrugada; de día, apagada; solo la del día. */
    @Test fun laLamparaArdeDeNoche() {
        val base = momento(dia)
        fun m(h: Double, o: String? = "lampara") = Momento(con(base, o).ficha, h)
        assertEquals(0f, ObjetosArcontes.lamparaEncendida(m(13.0), 0f), 0f)
        assertEquals(1f, ObjetosArcontes.lamparaEncendida(m(21.0), 1f), 0f)
        assertEquals(0f, ObjetosArcontes.lamparaEncendida(m(2.0), 1f), 0f)
        assertEquals(1f, ObjetosArcontes.lamparaEncendida(m(23.5), 1f), 0f)
        assertEquals(0f, ObjetosArcontes.lamparaEncendida(m(21.0, "jarra"), 1f), 0f)
        assertNotNull(DelanteArcontes.lumbreDelObjeto(VistaArcontes(m(21.5), ligera = true)))
        assertNull(DelanteArcontes.lumbreDelObjeto(VistaArcontes(m(13.0), ligera = true)))
        assertNull(DelanteArcontes.lumbreDelObjeto(VistaArcontes(m(21.5, "aguja"), ligera = true)))
    }

    /** El soporte: un día de chico se pinta algo encima; un día de grande o sin objeto, el soporte queda como estaba. */
    @Test fun elSoporteSoloLlevaLoQueToca() {
        Assume.assumeTrue("esta JVM no tiene con qué dibujar (se dibuja en el arnés)", sePuedeDibujar)
        val sobre = SitioArcontes.SOPORTE
        for (h in listOf(13.0, 21.0)) for (o in ObjetosArcontes.TODOS + listOf(null)) {
            val m = con(momento(dia, h), o); val p = VistaArcontes(m, ligera = true).pincel(sobre.x, sobre.y + 60f)
            val img = ImageBitmap(380, 285)
            CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(img), Size(380f, 285f)) { with(ObjetosArcontes) { sobreElSoporte(m, p, sobre, 2.58f) } }
            val px = img.toPixelMap(); var pintado = 0
            for (x in 0 until 380 step 2) for (y in 0 until 285 step 2) if (px[x, y].alpha > 0.05f) pintado++
            val toca = o != null && o !in ObjetosArcontes.GRANDES
            assertEquals("$h «$o»: ${if (toca) "no se pintó" else "se pintó y no tocaba"} ($pintado)", toca, pintado > 20)
        }
    }

    /**
     * Cada objeto se dibuja suelto, sin cámara ni luz de la orilla: con la luz del cuadro a las 7, 13, 19 y 21 y con cada
     * clima, y con la de una lámpara a cada lado (como en el cuarto del círculo), a varias escalas y aplastados distintos.
     */
    @Test fun cadaObjetoSeDibujaSuelto() {
        Assume.assumeTrue("esta JVM no tiene con qué dibujar (se dibuja en el arnés)", sePuedeDibujar)
        val lienzoImg = Canvas(ImageBitmap(380, 285))
        for (clima in Clima.entries) for (h in listOf(7.0, 13.0, 19.0, 21.0)) {
            val v = VistaArcontes(con(momento(dia, h), null, clima), ligera = true)
            val luces = listOf(LuzObjetoArcontes(v.p, 0.5f * v.noche, -1f), LuzObjetoArcontes(Pincel(v.l, v.r, 0.85f), 0f, 1f), LuzObjetoArcontes(v.pincel(150f, 200f, 0.6f), 0.3f, -1f))
            for (luz in luces) for ((escala, aplasta) in listOf(1f to 0.2f, 2.6f to 0.36f, 4f to 0.6f)) for (o in ObjetosArcontes.TODOS) {
                try {
                    CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, lienzoImg, Size(380f, 285f)) {
                        with(ObjetosArcontes) { chico(o, luz, Offset(160f, 190f), escala, aplasta, if (o == "lampara") 1f else 0f) }
                        ObjetosArcontes.grande(o, luz, Offset(200f, 260f), Offset(180f, 205f), escala, aplasta)?.pintar?.invoke(this)
                        ObjetosArcontes.grande(o, luz, Offset(80f, 250f), Offset(110f, 205f), escala, aplasta)?.pintar?.invoke(this)
                    }
                } catch (x: Exception) {
                    throw AssertionError("$clima $h con «$o» a escala $escala: $x", x)
                }
            }
        }
    }

    /**
     * La orilla se dibuja entera, la parte quieta y la viva, con cada objeto, a las 7, 13, 19 y 21 y con cada clima; y en un
     * día del secadero sin él (allí no sale ninguno: basta con la lámpara y el ánfora).
     */
    @Test fun laOrillaSeDibujaConCadaObjetoACadaHoraYConCadaClima() {
        Assume.assumeTrue("esta JVM no tiene con qué dibujar (se dibuja en el arnés)", sePuedeDibujar)
        val ancho = 190; val alto = (ancho * ALTO / ANCHO).toInt()
        val lienzoImg = Canvas(ImageBitmap(ancho, alto))
        var provisional: String? = null
        cadaDia { d, m -> if (provisional == null && EscenaArcontes.provisional(m)) provisional = d.toString() }
        for (d in listOfNotNull(dia, provisional)) for (clima in Clima.entries) for (h in listOf(7.0, 13.0, 19.0, 21.0)) for (o in if (d == dia) ObjetosArcontes.TODOS else listOf("lampara", "anfora")) {
            val m = con(momento(d, h), o, clima)
            try {
                CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, lienzoImg, Size(ancho.toFloat(), alto.toFloat())) {
                    lienzo { with(EscenaArcontes) { quieta(m) } }
                    lienzo { with(EscenaArcontes) { viva(m, 2.3f) } }
                }
            } catch (x: Exception) {
                throw AssertionError("$d $h $clima con «$o»: $x", x)
            }
        }
    }
}
