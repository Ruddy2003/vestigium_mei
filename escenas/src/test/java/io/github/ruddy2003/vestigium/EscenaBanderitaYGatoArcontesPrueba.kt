package io.github.ruddy2003.vestigium

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import io.github.ruddy2003.vestigium.ui.TemaId
import io.github.ruddy2003.vestigium.ui.escenas.AnimGato
import io.github.ruddy2003.vestigium.ui.escenas.Banderita
import io.github.ruddy2003.vestigium.ui.escenas.BanderitaArcontes
import io.github.ruddy2003.vestigium.ui.escenas.DibujoPelaje
import io.github.ruddy2003.vestigium.ui.escenas.EspecialGato
import io.github.ruddy2003.vestigium.ui.escenas.Gatuno
import io.github.ruddy2003.vestigium.ui.escenas.Momento
import io.github.ruddy2003.vestigium.ui.escenas.PELAJE_ARCONTES
import io.github.ruddy2003.vestigium.ui.escenas.Pelaje
import io.github.ruddy2003.vestigium.ui.escenas.Pose
import io.github.ruddy2003.vestigium.ui.escenas.banderitaHistoria
import io.github.ruddy2003.vestigium.ui.escenas.escenaDe
import io.github.ruddy2003.vestigium.ui.escenas.gato
import io.github.ruddy2003.vestigium.ui.escenas.pelajeDe
import io.github.ruddy2003.vestigium.vidas.FichaDelDia
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Assume
import org.junit.Test
import kotlin.math.abs

/**
 * La banderita y el gato del cuadro de Arcontes (tanda S20). El gato sale del de pixel del tema: negro cálido a la
 * encáustica, de ojos de luz (el blanco violeta de la grieta), con su filo violeta y, al cuello, el cordón con la gema de
 * jaspe verde, lisa; y sus dos acciones: alzar la punta de un paño de lino y que asome un hilo de luz (el de pixel rasga
 * un velo, que el cuento no tiene) y erizar el lomo ante una sombra que no se ve. La banderita es el trapo de la ventana:
 * un paño de lino con las dos listas añil y la lámpara de barro del círculo, con su llama pequeña. Aquí se comprueba que
 * van registrados en el tema, que las posturas de sus acciones caben en su sitio como las del gato de todos
 * (`GatoCuadroPrueba`) y que los dos se dibujan sin fallar, iguales cada vez y sin salirse de su sitio: la banderita de su
 * recuadro y el gato por debajo del suelo que pisa.
 */
class EscenaBanderitaYGatoArcontesPrueba {
    private val sePuedeDibujar: Boolean by lazy { runCatching { ImageBitmap(1, 1) }.isSuccess }

    @Test fun laBanderitaYElGatoSonLosDelTema() {
        assertSame(BanderitaArcontes, banderitaHistoria(TemaId.ARCONTES))
        assertSame(PELAJE_ARCONTES, pelajeDe(TemaId.ARCONTES))
        // Los colores del de pixel (`gato21.py`): negro cálido, ojos del violeta del halo de la grieta, cordón de cuero.
        assertEquals(Color(0xFF2A2226), PELAJE_ARCONTES.manto)
        assertEquals(Color(0xFFB9A3FF), PELAJE_ARCONTES.ojos)
        assertEquals(Color(0xFF6B4A2E), PELAJE_ARCONTES.collar)
        assertEquals(DibujoPelaje.LISO, PELAJE_ARCONTES.dibujo)
        // El filo violeta va con el del motor; la cera y la gema, en el accesorio.
        assertEquals(Color(0xFF54459A), PELAJE_ARCONTES.filo)
        assertNotNull(PELAJE_ARCONTES.accesorio)
        // Sus dos acciones, de ocho cuadros: la del paño, sentado; la de la sombra, de pie.
        assertEquals(
            listOf("alza la punta de un paño y asoma la luz" to true, "eriza el lomo ante una sombra que no se ve" to false),
            PELAJE_ARCONTES.especiales.map { it.nombre to it.sentado },
        )
        assertEquals(listOf(8, 8), PELAJE_ARCONTES.especiales.map { it.cuadros })
        PELAJE_ARCONTES.especiales.forEach { assertNotNull("${it.nombre}: lo que lleva", it.utileria) }
    }

    private fun huesos(p: Pose): List<Offset> = listOf(p.cadera, p.hombro, p.cabeza, p.manoC, p.manoL, p.pieC, p.pieL)
    private fun cola(p: Pose): List<Offset> = (0..10).map { Gatuno.cola(p, p.cadera + Offset(-4.2f, -1.6f), Gatuno.COLA, it / 10f) }

    /** Lo mismo que `GatoCuadroPrueba.todasLasPosturasCabenEnSuSitio`, para las posturas de sus dos acciones. */
    @Test fun lasPosturasDeSusAccionesCabenEnSuSitio() {
        for (e in PELAJE_ARCONTES.especiales) for (k in 0 until e.cuadros) {
            val p = e.pose(k)
            (huesos(p) + cola(p)).forEach { q ->
                assertTrue("${e.nombre} $k: un punto no es un número", q.x.isFinite() && q.y.isFinite())
                assertTrue("${e.nombre} $k: se sale por arriba (${q.y})", q.y >= -42f)
            }
            huesos(p).forEach { q -> assertTrue("${e.nombre} $k: se sale a lo ancho (${q.x})", abs(q.x) <= 30f) }
            cola(p).forEach { q -> assertTrue("${e.nombre} $k: la cola se sale a lo ancho (${q.x})", abs(q.x) <= 39f) }
            huesos(p).forEach { q -> assertTrue("${e.nombre} $k: se hunde en el suelo (${q.y})", q.y <= 0.01f) }
            cola(p).forEach { q -> assertTrue("${e.nombre} $k: la cola se hunde mucho en el suelo (${q.y})", q.y <= 3f) }
            assertTrue("${e.nombre} $k", p.giro in -1f..1f && p.caraVista in -1f..1f && p.ojos in 0f..1f && p.orejas in -1f..1f && p.erizo in 0f..1f && p.boca in 0f..1f)
        }
        // Con el paño: mira hacia abajo todo el rato; la mano empieza y acaba en el suelo, y en medio sube con la punta.
        val pano = PELAJE_ARCONTES.especiales[0]
        val manos = (0 until pano.cuadros).map { pano.pose(it).manoC.y }
        assertTrue("con el paño, no mira lo que alza", (0 until pano.cuadros).all { pano.pose(it).morro > 0f })
        assertEquals(0f, manos.first(), 0.001f); assertEquals(0f, manos.last(), 0.001f)
        assertTrue("con el paño, la mano no alza la punta", manos.minOrNull()!! < -8f)
        // Ante la sombra: se eriza y se le pasa; alza el hocico, vuelve la cara para seguirla y bufa.
        val sombra = PELAJE_ARCONTES.especiales[1]
        val poses = (0 until sombra.cuadros).map { sombra.pose(it) }
        assertEquals(0f, poses.first().erizo, 0.001f); assertEquals(0f, poses.last().erizo, 0.001f)
        assertTrue("ante la sombra, no se eriza", poses.any { it.erizo >= 1f })
        assertTrue("ante la sombra, no alza el hocico", poses.any { it.morro < -0.7f })
        assertTrue("ante la sombra, no vuelve la cara", poses.any { it.caraVista > 0.4f })
        assertTrue("ante la sombra, no bufa", poses.any { it.boca > 0.5f })
    }

    /**
     * Dibuja en una imagen de [ancho] × [alto] px y devuelve sus píxeles. El dibujo cree que su lienzo mide [lienzo] y
     * empieza [margen] px adentro, para ver si algo se sale de él.
     */
    private fun pixeles(ancho: Int, alto: Int, margen: Int = 0, lienzo: Size = Size(ancho.toFloat(), alto.toFloat()), dibujo: DrawScope.() -> Unit): IntArray {
        val img = ImageBitmap(ancho, alto)
        val tela = Canvas(img).apply { translate(margen.toFloat(), margen.toFloat()) }
        CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, tela, lienzo) { dibujo() }
        return IntArray(ancho * alto).also { img.readPixels(it) }
    }

    /**
     * La banderita se dibuja en reposo, a medio llenar y llena, a dos tamaños; no se sale de su recuadro de 26 × 40 (más
     * que lo que asoman la sombra y la boca de la caña, como los remates de las demás); llena se ve distinta que vacía, y
     * es igual cada vez.
     */
    @Test fun laBanderitaSeDibujaYSeLlenaSinSalirseDeSuSitio() {
        Assume.assumeTrue("esta JVM no tiene con qué dibujar (se dibuja en el arnés)", sePuedeDibujar)
        for (k in listOf(1f, 3f)) {
            val m = (4 * k).toInt()
            val ancho = (Banderita.ANCHO * k).toInt(); val alto = (Banderita.ALTO * k).toInt()
            fun con(lleno: Float) = pixeles(ancho + 2 * m, alto + 2 * m, m, Size(ancho.toFloat(), alto.toFloat())) { with(BanderitaArcontes) { dibujar(lleno) } }
            val vacia = con(0f)
            for (lleno in listOf(0f, 0.2f, 0.5f, 0.8f, 1f)) {
                val px = con(lleno)
                for (y in 0 until alto + 2 * m) for (x in 0 until ancho + 2 * m) {
                    val fuera = x < m - 1.5f * k || x >= m + ancho + 1.5f * k || y < m - 1.5f * k || y >= m + alto + 1.5f * k
                    if (fuera) assertEquals("×$k lleno $lleno: se sale de su recuadro en ($x, $y)", 0, px[y * (ancho + 2 * m) + x] ushr 24)
                }
                assertTrue("×$k lleno $lleno: no es igual cada vez", px.contentEquals(con(lleno)))
                assertEquals("×$k lleno $lleno: llena tiene que verse distinta", lleno == 0f, px.contentEquals(vacia))
            }
        }
    }

    /**
     * El gato se dibuja en todas las posturas de los trece del de pixel, en las reacciones y en sus dos acciones, mirando
     * a cada lado, con la luz de la orilla de Magdala a las siete, a la una, a las siete de la tarde (con la sombra del
     * Arbel) y a las nueve con luna llena y sin luna; es igual cada vez, y nada de lo que lleva baja del suelo que pisa:
     * por debajo de los pies queda lo mismo que en el gato sin nada puesto (las zarpas y la sombra, como en todos los gatos).
     */
    @Test fun elGatoSeDibujaEnTodasSusPosturasSinBajarDelSuelo() {
        Assume.assumeTrue("esta JVM no tiene con qué dibujar (se dibuja en el arnés)", sePuedeDibujar)
        val escena = escenaDe(TemaId.ARCONTES)!!
        // El mismo gato sin la cera ni la gema y sin lo que lleva en sus acciones, para comparar (con su filo, que es del motor).
        val p = PELAJE_ARCONTES
        val desnudo = Pelaje(p.manto, p.claro, p.marca, p.dibujo, p.ojos, p.nariz, p.collar, filo = p.filo)
        val posturas = mutableListOf<Triple<String, Pose, Pair<EspecialGato?, Int>>>()
        for (a in AnimGato.entries) if (a.cuadros > 0) for (i in 0 until a.cuadros) posturas += Triple("$a $i", Gatuno.poseDe(a, i), null to i)
        for (e in p.especiales) for (i in 0 until e.cuadros) posturas += Triple("«${e.nombre}» $i", e.pose(i), e to i)
        val k = 2f; val ancho = 220; val alto = 140; val pie = Offset(55f, 55f)
        val bajo = ((pie.y + 0.5f) * k).toInt()
        // La luna llena del 25 de junio de 2027 y la nueva del 12 de abril.
        for ((dia, h) in listOf("2027-06-25" to 7.0, "2027-06-25" to 13.0, "2027-06-25" to 19.0, "2027-06-25" to 21.0, "2027-04-12" to 21.0)) {
            val m = Momento(FichaDelDia.de(dia, "iniciado")!!, h)
            val luz = escena.luzDelGato(m, Offset(125f, 277f))
            for ((nombre, pose, ei) in posturas) for (dir in listOf(1, -1)) {
                val (esp, i) = ei
                val que = "$dia $h, $nombre, mirando a ${if (dir > 0) "la derecha" else "la izquierda"}"
                fun dibujo(pel: Pelaje, e: EspecialGato?) = pixeles(ancho, alto) { scale(k, k, Offset.Zero) { gato(pose, pel, luz, pie, dir, 1f, 0f, e, i) } }
                val px = dibujo(p, esp)
                assertTrue("$que: no es igual cada vez", px.contentEquals(dibujo(p, esp)))
                assertFalse("$que: no se dibujó nada", px.all { it ushr 24 == 0 })
                val sin = dibujo(desnudo, esp?.let { EspecialGato(it.nombre, it.sentado, it.cuadros, it.pose) })
                for (y in bajo until alto) for (x in 0 until ancho) {
                    val a = px[y * ancho + x] ushr 24; val b = sin[y * ancho + x] ushr 24
                    assertTrue("$que: baja del suelo en ($x, $y): $a frente a $b", a <= b + 40)
                }
            }
        }
    }
}
