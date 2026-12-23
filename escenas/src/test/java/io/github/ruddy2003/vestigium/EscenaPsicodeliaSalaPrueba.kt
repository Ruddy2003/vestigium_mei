package io.github.ruddy2003.vestigium

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import io.github.ruddy2003.vestigium.ui.escenas.CamaraSala
import io.github.ruddy2003.vestigium.ui.escenas.ColorPsicodelia
import io.github.ruddy2003.vestigium.ui.escenas.EscenaPsicodelia
import io.github.ruddy2003.vestigium.ui.escenas.EscenaPsicodelia.Cuadro
import io.github.ruddy2003.vestigium.ui.escenas.GaleriaSala
import io.github.ruddy2003.vestigium.ui.escenas.Gatuno
import io.github.ruddy2003.vestigium.ui.escenas.GotaSala
import io.github.ruddy2003.vestigium.ui.escenas.LiquidosSala
import io.github.ruddy2003.vestigium.ui.escenas.Momento
import io.github.ruddy2003.vestigium.ui.escenas.ObjetosPsicodelia
import io.github.ruddy2003.vestigium.ui.escenas.ObjetosSala
import io.github.ruddy2003.vestigium.ui.escenas.PELAJE_PSICODELIA
import io.github.ruddy2003.vestigium.ui.escenas.SalaPsicodelia
import io.github.ruddy2003.vestigium.ui.escenas.TintaDelGatoPsicodelia
import io.github.ruddy2003.vestigium.ui.escenas.TintaPsicodelia
import io.github.ruddy2003.vestigium.ui.escenas.TipoAncla
import io.github.ruddy2003.vestigium.ui.escenas.TonoDeSalaPsicodelia
import io.github.ruddy2003.vestigium.ui.escenas.VidrioSala
import io.github.ruddy2003.vestigium.ui.escenas.VistaSala
import io.github.ruddy2003.vestigium.ui.escenas.gatoQuieto
import io.github.ruddy2003.vestigium.ui.escenas.lienzo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ALTO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.FichaDelDia
import io.github.ruddy2003.vestigium.vidas.anios.NochesDeSala
import io.github.ruddy2003.vestigium.vidas.anios.SalaDeDavid
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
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

    /** Los sitios del gato caen dentro del cuadro; su suelo son las tablas: ni un pelo encima de la tarima de las luces. */
    @Test fun losSitios() {
        for (dia in DIAS) { val m = momento(dia, 22.0); val anclas = EscenaPsicodelia.anclas(m); for (t in listOf(TipoAncla.SUELO, TipoAncla.MIRADOR, TipoAncla.ABRIGO, TipoAncla.OBJETO)) assertTrue("$dia: $t", anclas.any { it.tipo == t })
            assertTrue(anclas.all { it.x in 0f..ANCHO && it.hasta in 0f..ANCHO && it.y in 0f..ALTO }); val suelo = anclas.first { it.tipo == TipoAncla.SUELO }; assertTrue(suelo.hasta - suelo.x >= 2 * LARGO + 60f)
            assertTrue("$dia: pisa la tarima", CamaraSala.suelo(Offset(suelo.hasta, suelo.y)).x < GaleriaSala.X_TARIMA)
            val q = gatoQuieto(suelo, anclas, EscenaPsicodelia.tallaDelGato, EscenaPsicodelia.estorbos(m)); assertTrue("$dia: quieto en ${q.x}", q.x - LARGO >= suelo.x - 0.01f && q.x + LARGO <= suelo.hasta + 0.01f && EscenaPsicodelia.estorbos(m).all { abs(it - q.x) >= LARGO && it in suelo.x..suelo.hasta })
        }
    }

    /** El atigrado naranja se despega de las tablas que tiene detrás y debajo, en claridad o en color, a cualquier hora. */
    @Test fun elGatoSeDespega() {
        for (dia in DIAS) for (h in listOf(20.0, 22.0, 1.7)) { val m = momento(dia, h); if (EscenaPsicodelia.deTinta(m)) continue
            val px = pixeles(m, 380); fun media(x: IntRange, y: IntRange): FloatArray { val s = FloatArray(3); var n = 0; for (j in y) for (i in x) { val p = px[j * 380 + i]; s[0] += (p shr 16 and 255) / 255f; s[1] += (p shr 8 and 255) / 255f; s[2] += (p and 255) / 255f; n++ }; return FloatArray(3) { s[it] / n } }
            val pelo = EscenaPsicodelia.luzDelGato(m, Offset(106f, 273f)).tono(PELAJE_PSICODELIA.manto)
            for ((donde, f) in listOf("las tablas de debajo" to media(80..140, 262..278), "las tablas de detrás" to media(90..130, 222..256))) assertTrue("$dia a las $h: no se despega de $donde ($pelo sobre ${f.toList()})", abs(pelo.red - f[0]) + abs(pelo.green - f[1]) + abs(pelo.blue - f[2]) > 0.4f && pelo.red > f[0] + 0.18f)
        }
    }

    /** En la sala, el gato lleva la luz de la mesa y persigue una mancha de las de la pared, de su color; en las noches de tinta, sale impreso; en la calle, como siempre. */
    @Test fun laLuzDelGato() {
        fun tono(dia: String, h: Double) = EscenaPsicodelia.luzDelGato(momento(dia, h), Offset(106f, 273f)).tono
        for (h in listOf(20.0, 22.0, 1.7)) { val t = tono("2029-08-12", h) as TonoDeSalaPsicodelia; assertTrue("a las $h: ${t.orilla}", t.orilla.red > t.orilla.green + 0.2f) }
        assertSame(TintaDelGatoPsicodelia, tono("2029-09-23", 22.0)); for (h in listOf(3.0, 13.0, 19.0)) assertFalse(tono("2029-08-12", h) is TonoDeSalaPsicodelia); assertFalse(tono("2029-08-15", 21.0) is TonoDeSalaPsicodelia)
    }

    /**
     * Los doce objetos de la calle, en la mesa de las luces, de noche y en tinta: de un tamaño que se lee a 380 px, sin tapar el vidrio de la platina
     * ni salirse del tablero; en tinta, con las planchas del cartel.
     */
    @Test fun losObjetosEnLaMesa() {
        val tintas = listOf(ColorPsicodelia.MAGENTA, ColorPsicodelia.BERMELLON, ColorPsicodelia.ULTRAMAR, ColorPsicodelia.NEGRO, ColorPsicodelia.PAPEL, TintaPsicodelia.VIOLETA)
        for (o in ObjetosPsicodelia.TODOS) for (noche in listOf(null, "noche_tinta")) for (h in listOf(20.0, 22.0, 1.7)) {
            val m = con(h, o, noche); val px = pixeles(380) { with(ObjetosSala) { objeto(VistaSala(m)) } }; var x0 = 999; var y0 = 999; var x1 = -1; var y1 = -1; var n = 0
            for (y in 0 until 285) for (x in 0 until 380) { val p = px[y * 380 + x]; if ((p ushr 24) < 180) continue; n++; x0 = minOf(x0, x); y0 = minOf(y0, y); x1 = maxOf(x1, x); y1 = maxOf(y1, y) }
            val donde = "$o, $noche, a las $h ($x0..$x1 × $y0..$y1, $n puntos)"
            // Los que en la realidad son chicos no pasan de la talla de los frascos de la mesa, y aun así se leen; los demás son grandes.
            val chico = o in CHICOS; assertTrue("muy chico: $donde", maxOf(x1 - x0, y1 - y0) >= (if (chico) 26 else 40) && minOf(x1 - x0, y1 - y0) >= (if (chico) 18 else 24) && n >= (if (chico) 260 else 420)); if (chico) assertTrue("fuera de escala: $donde", y1 - y0 <= (if (o == "flor") 54 else 46)); assertTrue("fuera de su sitio: $donde", x0 >= 196 && x1 <= 310 && y0 >= 135 && y1 <= 272)
            if (noche == null) continue
            val llenos = pixeles(1140) { scale(3f, Offset.Zero) { with(ObjetosSala) { objeto(VistaSala(m)) } } }.filter { (it ushr 24) == 255 }
            val planas = llenos.count { p -> tintas.any { abs(it.red - (p shr 16 and 255) / 255f) + abs(it.green - (p shr 8 and 255) / 255f) + abs(it.blue - (p and 255) / 255f) < 0.03f } }; assertTrue("$donde: $planas planas de ${llenos.size}", planas > 0.75f * llenos.size)
        }
        assertEquals("dos objetos iguales", 12, ObjetosPsicodelia.TODOS.map { foto(con(22.0, it)) }.toSet().size)
    }

    /** La mesa y la sala cuentan por dónde va la historia: de quién es la mesa, la última noche, los cantos, la mancha que se traga a otra; y `humo` y la lluvia se ven en una imagen quieta. */
    @Test fun losDiasDelCuento() {
        fun v(dia: String) = VistaSala(momento(dia, 22.0))
        assertFalse(v("2028-05-28").ellen); assertTrue(v("2028-06-18").ellen); assertFalse(v("2029-09-22").ayudante); assertTrue(v("2029-09-23").ayudante)
        for ((dia, id) in listOf("2028-08-25" to "luces_ellen", "2029-01-29" to "baile_krishna", "2031-01-25" to "cierra_sutter")) { val m = momento(dia, 22.0); assertTrue("$dia: no es $id", m.ficha.especiales.any { it.dia.id == id })
            fun sin(e: Boolean) = pixeles(190) { lienzo { with(SalaPsicodelia) { quieta(Momento(if (e) m.ficha.copy(especiales = emptyList(), noche = null) else m.ficha.copy(noche = null), 22.0)) } } }
            assertTrue("$id no cambia nada", distintos(sin(true), sin(false)) > 150)
        }
        val base = pixeles(con(22.0, "flor"), 190); for (noche in listOf("humo", "noche_tinta")) assertTrue(noche, distintos(base, pixeles(con(22.0, "flor", noche), 190)) > 4000); assertTrue(distintos(base, pixeles(con(22.0, "flor", clima = Clima.LLUVIA), 190)) > 300)
    }

    /** Las líneas de nivel de las gotas: una sola, si está sola o se tocan, y dos si están lejos; cerradas y del tamaño que dicen. */
    @Test fun lasGotasSeFunden() {
        val sola = LiquidosSala.contornos(listOf(GotaSala(0.1f, 0f, 0.3f))); assertEquals(1, sola.size)
        for (q in sola[0]) assertEquals(0.3f, (q - Offset(0.1f, 0f)).getDistance(), 0.02f)
        assertEquals(1, LiquidosSala.contornos(listOf(GotaSala(-0.25f, 0f, 0.25f), GotaSala(0.25f, 0f, 0.25f))).size)
        assertEquals(2, LiquidosSala.contornos(listOf(GotaSala(-0.6f, 0f, 0.2f), GotaSala(0.6f, 0f, 0.2f))).size)
    }

    /**
     * El redondel no puede leerse como un ojo: el aceite amarillo son dos o tres hilos finos, nunca un trazo gordo, y ninguno pasa por el medio del
     * vidrio, en ninguna noche de sala (una de cada cuatro), a ninguna hora ni en ningún momento de su vuelta.
     */
    @Test fun losHilosNoHacenUnOjo() {
        var d = LocalDate.of(2026, 1, 1); var vistos = 0
        while (d.year <= 2032) { val f = FichaDelDia.de(d.toString(), "cartelista")!!; d = d.plusDays(1); if (NochesDeSala.de(f) == null || ++vistos % 4 != 0) continue
            for (h in listOf(20.0, 22.0, 1.0 / 3, 1.7)) { val l = VistaSala(Momento(f, h)).liquido
                for (v in listOf(l.mesa, l.otro)) for (t in listOf(0f, 0.3f * v.vuelta, 0.7f * v.vuelta)) { val hilos = v.hilos(t); val donde = "${f.dia} a las $h, a los $t s"; assertTrue("$donde: ${hilos.size} hilos", hilos.size in 2..3)
                    for (q in hilos) { val n = q.size / 2; val medio = (0 until n).map { (q[it] + q[2 * n - 1 - it]) / 2f }; val grueso = (0 until n).maxOf { (q[it] - q[2 * n - 1 - it]).getDistance() }; val largo = (1 until n).sumOf { (medio[it] - medio[it - 1]).getDistance().toDouble() }
                        assertTrue("$donde: pasa a ${medio.minOf { it.getDistance() }} del centro", medio.all { it.getDistance() >= 0.3f }); assertTrue("$donde: $grueso de grueso y $largo de largo", grueso <= 0.05f && largo >= 7 * grueso) } } } }
        assertTrue(vistos > 400)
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
    /** Una noche de 1967 sin nada señalado, con el objeto, la noche y el tiempo que se pidan. */
    private fun con(hora: Double, o: String?, noche: String? = null, clima: Clima = Clima.DESPEJADO) = Momento(momento("2029-08-12", hora).ficha.copy(especiales = emptyList(), noche = noche, objeto = o, clima = clima), hora)
    /** Cuántos puntos cambian a la vista de una imagen a otra. */
    private fun distintos(a: IntArray, b: IntArray) = a.indices.count { i -> abs((a[i] shr 16 and 255) - (b[i] shr 16 and 255)) + abs((a[i] shr 8 and 255) - (b[i] shr 8 and 255)) + abs((a[i] and 255) - (b[i] and 255)) > 24 }
    private fun pixeles(m: Momento, ancho: Int) = pixeles(ancho) { lienzo { with(EscenaPsicodelia) { quieta(m); viva(m, 12f) } } }
    private fun pixeles(ancho: Int, dibujo: DrawScope.() -> Unit): IntArray {
        val alto = ancho * 3 / 4; val bmp = try { ImageBitmap(ancho, alto) } catch (e: Throwable) { Assume.assumeNoException("aquí no hay lienzo", e); throw e }
        CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(bmp), Size(ancho.toFloat(), alto.toFloat())) { dibujo() }
        val pix = IntArray(ancho * alto); bmp.readPixels(pix); return pix
    }

    private companion object {
        val CHICOS = setOf("tinta", "boton", "gafas", "pincel", "flor", "cinta")
        /** Media eslora del gato, a su talla. */
        val LARGO = Gatuno.MEDIO_LARGO * EscenaPsicodelia.tallaDelGato
        /** Una noche de 1966, dos de 1967 (una de `humo`), una de tinta, la última de la sala y una de las que quedan. */
        val DIAS = listOf("2028-05-27", "2029-08-12", "2029-08-18", "2029-09-23", "2031-01-25", "2031-08-15")
    }
}
