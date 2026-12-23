package io.github.ruddy2003.vestigium

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import io.github.ruddy2003.vestigium.ui.escenas.EscenaPsicodelia
import io.github.ruddy2003.vestigium.ui.escenas.EscenaPsicodelia.Cuadro
import io.github.ruddy2003.vestigium.ui.escenas.GotaSala
import io.github.ruddy2003.vestigium.ui.escenas.LiquidosSala
import io.github.ruddy2003.vestigium.ui.escenas.Momento
import io.github.ruddy2003.vestigium.ui.escenas.PELAJE_PSICODELIA
import io.github.ruddy2003.vestigium.ui.escenas.SalaPsicodelia
import io.github.ruddy2003.vestigium.ui.escenas.TipoAncla
import io.github.ruddy2003.vestigium.ui.escenas.VidrioSala
import io.github.ruddy2003.vestigium.ui.escenas.lienzo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ALTO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.FichaDelDia
import io.github.ruddy2003.vestigium.vidas.anios.NochesDeSala
import io.github.ruddy2003.vestigium.vidas.anios.SalaDeDavid
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assume
import org.junit.Test
import java.time.LocalDate
import kotlin.math.abs

/** La sala de baile, el segundo cuadro de Psicodelia (tanda S25): a qué horas y qué noches entra, y que se dibuja sin fallar en todas sus variantes. */
class EscenaPsicodeliaSalaPrueba {
    private fun momento(dia: String, hora: Double) = Momento(FichaDelDia.de(dia, "cartelista")!!, hora)

    /** De 20 a 2 h, en las noches que dice la historia ([NochesDeSala]); el resto, la calle. */
    @Test fun cuandoToca() {
        var d = LocalDate.of(2026, 1, 1)
        while (d.year <= 2032) {
            val esta = NochesDeSala.de(FichaDelDia.de(d.toString(), "cartelista")!!) != null
            for (h in 0..23) { val m = momento(d.toString(), h + 0.5); assertEquals("$d a las $h", if (esta && (h >= 20 || h < 2)) Cuadro.SALA else Cuadro.CALLE, EscenaPsicodelia.cuadro(m)) }
            d = d.plusDays(1)
        }
        fun c(dia: String, h: Double) = EscenaPsicodelia.cuadro(momento(dia, h))
        assertEquals(Cuadro.CALLE, c("2029-08-12", 19.99)); assertEquals(Cuadro.SALA, c("2029-08-12", 20.0)); assertEquals(Cuadro.SALA, c("2029-08-12", 1.99)); assertEquals(Cuadro.CALLE, c("2029-08-12", 2.0))
        assertEquals(Cuadro.CALLE, c("2029-06-16", 22.0)) // en Monterey
        assertEquals(Cuadro.CALLE, c("2029-08-10", 22.0)) // un jueves que el cuento pasa en el trolebús
        assertEquals(Cuadro.CALLE, c("2029-08-15", 21.0)) // un martes
        assertEquals(SalaDeDavid.OTRA, SalaPsicodelia.sala(momento("2031-08-15", 22.0)))
    }

    /** Los sitios del gato caen dentro del cuadro, y su suelo no llega a la mesa. */
    @Test fun losSitios() {
        for (dia in DIAS) { val anclas = EscenaPsicodelia.anclas(momento(dia, 22.0)); for (t in listOf(TipoAncla.SUELO, TipoAncla.MIRADOR, TipoAncla.ABRIGO, TipoAncla.OBJETO)) assertTrue("$dia: $t", anclas.any { it.tipo == t })
            assertTrue(anclas.all { it.x in 0f..ANCHO && it.hasta in 0f..ANCHO && it.y in 0f..ALTO }); assertTrue(anclas.first { it.tipo == TipoAncla.SUELO }.let { it.hasta - it.x } >= 110f) }
    }

    /** El atigrado naranja se despega de las tablas y de lo que tiene detrás, en claridad o en color, a cualquier hora. */
    @Test fun elGatoSeDespega() {
        for (dia in DIAS) for (h in listOf(20.0, 22.0, 1.7)) { val m = momento(dia, h); if (EscenaPsicodelia.deTinta(m)) continue
            val px = pixeles(m, 380); fun media(x: IntRange, y: IntRange): FloatArray { val s = FloatArray(3); var n = 0; for (j in y) for (i in x) { val p = px[j * 380 + i]; s[0] += (p shr 16 and 255) / 255f; s[1] += (p shr 8 and 255) / 255f; s[2] += (p and 255) / 255f; n++ }; return FloatArray(3) { s[it] / n } }
            val pelo = EscenaPsicodelia.luzDelGato(m, Offset(150f, 272f)).tono(PELAJE_PSICODELIA.manto)
            for ((donde, f) in listOf("las tablas" to media(120..190, 250..276), "la barandilla" to media(120..190, 205..228))) assertTrue("$dia a las $h: no se despega de $donde ($pelo sobre ${f.toList()})", abs(pelo.red - f[0]) + abs(pelo.green - f[1]) + abs(pelo.blue - f[2]) > 0.3f && pelo.red > f[0] + 0.1f)
        }
    }

    /** Las líneas de nivel de las gotas: una sola, si está sola o se tocan, y dos si están lejos; cerradas y del tamaño que dicen. */
    @Test fun lasGotasSeFunden() {
        val sola = LiquidosSala.contornos(listOf(GotaSala(0.1f, 0f, 0.3f))); assertEquals(1, sola.size)
        for (q in sola[0]) assertEquals(0.3f, (q - Offset(0.1f, 0f)).getDistance(), 0.02f)
        assertEquals(1, LiquidosSala.contornos(listOf(GotaSala(-0.25f, 0f, 0.25f), GotaSala(0.25f, 0f, 0.25f))).size)
        assertEquals(2, LiquidosSala.contornos(listOf(GotaSala(-0.6f, 0f, 0.2f), GotaSala(0.6f, 0f, 0.2f))).size)
    }

    /** Lo que se mueve va despacio: una vuelta de 48 segundos (96 las noches de `humo`), al cabo de la cual está donde estaba, y nunca un salto. */
    @Test fun lasLucesVanDespacio() {
        for (espeso in listOf(false, true)) { val v = VidrioSala(7L, 1f, espeso); assertEquals(if (espeso) 96f else 48f, v.vuelta, 0f)
            val a = v.corazon(3f); val b = v.corazon(3f + v.vuelta); for (i in a.indices) { assertEquals(a[i].x, b[i].x, 1e-3f); assertEquals(a[i].y, b[i].y, 1e-3f) }
            var t = 0f; while (t < v.vuelta) { val p = v.corazon(t); val q = v.corazon(t + 1f); for (i in p.indices) assertTrue("a los $t s", abs(p[i].x - q[i].x) + abs(p[i].y - q[i].y) < 0.03f); t += 1f } }
    }

    /** Se dibuja sin fallar en cada hora y en cada variante, y la imagen cambia de una a otra. */
    @Test fun seDibuja() {
        val fotos = HashMap<String, Int>()
        for (dia in DIAS) for (h in listOf(20.0, 20.7, 22.0, 0.4, 1.7)) fotos["$dia $h"] = foto(momento(dia, h))
        assertEquals("dos momentos distintos salen iguales", fotos.size, fotos.values.toSet().size)
        val f = momento("2029-08-12", 22.0).ficha; for (c in Clima.entries) foto(Momento(f.copy(clima = c), 22.0))
        assertFalse(EscenaPsicodelia.seMueve(momento("2029-01-10", 13.0)) && !EscenaPsicodelia.seMueve(momento("2029-08-12", 22.0))); assertTrue(EscenaPsicodelia.seMueve(momento("2029-08-12", 22.0)))
    }

    private fun foto(m: Momento): Int = pixeles(m, 190).contentHashCode()
    private fun pixeles(m: Momento, ancho: Int): IntArray {
        val alto = ancho * 3 / 4; val bmp = try { ImageBitmap(ancho, alto) } catch (e: Throwable) { Assume.assumeNoException("aquí no hay lienzo", e); throw e }
        CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(bmp), Size(ancho.toFloat(), alto.toFloat())) { lienzo { with(EscenaPsicodelia) { quieta(m); viva(m, 12f) } } }
        val pix = IntArray(ancho * alto); bmp.readPixels(pix); return pix
    }

    private companion object {
        /** Una noche de 1966, dos de 1967 (una de `humo`), una de tinta, la última de la sala y una de las que quedan. */
        val DIAS = listOf("2028-05-27", "2029-08-12", "2029-08-18", "2029-09-23", "2031-01-25", "2031-08-15")
    }
}
