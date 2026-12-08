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
import io.github.ruddy2003.vestigium.ui.escenas.BanderitaNouveau
import io.github.ruddy2003.vestigium.ui.escenas.DibujoPelaje
import io.github.ruddy2003.vestigium.ui.escenas.EspecialGato
import io.github.ruddy2003.vestigium.ui.escenas.Gatuno
import io.github.ruddy2003.vestigium.ui.escenas.LATIGO_PUNTOS
import io.github.ruddy2003.vestigium.ui.escenas.Momento
import io.github.ruddy2003.vestigium.ui.escenas.PELAJE_NOUVEAU
import io.github.ruddy2003.vestigium.ui.escenas.Pelaje
import io.github.ruddy2003.vestigium.ui.escenas.Pose
import io.github.ruddy2003.vestigium.ui.escenas.VUELO
import io.github.ruddy2003.vestigium.ui.escenas.banderitaHistoria
import io.github.ruddy2003.vestigium.ui.escenas.escenaDe
import io.github.ruddy2003.vestigium.ui.escenas.gato
import io.github.ruddy2003.vestigium.ui.escenas.pelajeDe
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.FichaDelDia
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Assume
import org.junit.Test
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * La banderita y el gato del cuadro de Art nouveau (tanda S22). El gato sale del de pixel del tema: atigrado crema y
 * caramelo, con las rayas en tinta plana y el crachis del cartel litografiado, y su lazo de seda malva al cuello; y sus dos
 * acciones: perseguir una libélula y enroscarse mientras una línea de oro dibuja la línea de látigo. La banderita es un
 * pliego de cartel colgado a secar de dos pinzas en el brazo de hierro, que al mantener el dedo recibe sus tintas una a
 * una (el amarillo, el salvia, el violeta y el trazo oscuro) hasta ser un iris en su marco de tallos. Aquí se comprueba
 * que van registrados en el tema, que las posturas de sus acciones caben en su sitio como las del gato de todos
 * (`GatoCuadroPrueba`), que la libélula y la línea no se salen del sitio del gato, y que los dos se dibujan sin fallar,
 * iguales cada vez y sin salirse de su sitio: la banderita de su recuadro y el gato por debajo del suelo que pisa.
 */
class EscenaBanderitaYGatoNouveauPrueba {
    private val sePuedeDibujar: Boolean by lazy { runCatching { ImageBitmap(1, 1) }.isSuccess }

    @Test fun laBanderitaYElGatoSonLosDelTema() {
        assertSame(BanderitaNouveau, banderitaHistoria(TemaId.NOUVEAU))
        assertSame(PELAJE_NOUVEAU, pelajeDe(TemaId.NOUVEAU))
        // Los colores del de pixel (`gato21.py`): el crema, el caramelo de las rayas, los ojos de oliva claro y la nariz de rosa viejo.
        assertEquals(Color(0xFFEBD3A3), PELAJE_NOUVEAU.manto)
        assertEquals(Color(0xFFCF9A5E), PELAJE_NOUVEAU.marca)
        assertEquals(Color(0xFFB2C064), PELAJE_NOUVEAU.ojos)
        assertEquals(Color(0xFFC98E99), PELAJE_NOUVEAU.nariz)
        assertEquals(DibujoPelaje.ATIGRADO, PELAJE_NOUVEAU.dibujo)
        // El lazo, las tintas planas y el crachis van en el accesorio: ni el collar ni el filo del motor.
        assertNull(PELAJE_NOUVEAU.collar)
        assertNull(PELAJE_NOUVEAU.filo)
        assertNotNull(PELAJE_NOUVEAU.accesorio)
        // Sus dos acciones, de ocho cuadros: la de la libélula, de pie; la de la línea de látigo, sentado.
        assertEquals(
            listOf("persigue una libélula" to false, "se enrosca mientras una línea de oro dibuja la línea de látigo" to true),
            PELAJE_NOUVEAU.especiales.map { it.nombre to it.sentado },
        )
        assertEquals(listOf(8, 8), PELAJE_NOUVEAU.especiales.map { it.cuadros })
        PELAJE_NOUVEAU.especiales.forEach { assertNotNull("${it.nombre}: lo que tiene delante", it.utileria) }
    }

    private fun huesos(p: Pose): List<Offset> = listOf(p.cadera, p.hombro, p.cabeza, p.manoC, p.manoL, p.pieC, p.pieL)
    private fun cola(p: Pose): List<Offset> = (0..10).map { Gatuno.cola(p, p.cadera + Offset(-4.2f, -1.6f), Gatuno.COLA, it / 10f) }
    private fun lejos(a: Offset, b: Offset) = (a - b).let { sqrt(it.x * it.x + it.y * it.y) }

    /** Lo mismo que `GatoCuadroPrueba.todasLasPosturasCabenEnSuSitio`, para las posturas de sus dos acciones. */
    @Test fun lasPosturasDeSusAccionesCabenEnSuSitio() {
        for (e in PELAJE_NOUVEAU.especiales) for (k in 0 until e.cuadros) {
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
            // Las patas de atrás, siempre en el suelo (echado, apenas alzada la de detrás, como en `Gatuno.ECHADO`).
            listOf(p.pieC, p.pieL).forEach { q -> assertTrue("${e.nombre} $k: una pata de atrás no pisa (${q.y})", q.y in -0.61f..0.001f) }
        }
        // La libélula: la mira hacia arriba todo el rato; se alza sobre las patas de atrás con las manos en alto y le tira
        // un zarpazo; ella vuela siempre dentro del sitio del gato y, en el zarpazo, se le escapa.
        val li = PELAJE_NOUVEAU.especiales[0]
        assertTrue("con la libélula, no mira hacia arriba", (0 until li.cuadros).all { li.pose(it).morro < 0f })
        assertTrue("con la libélula, no se alza", (3..4).all { li.pose(it).hombro.y < -22f && li.pose(it).manoC.y < -25f })
        assertTrue("con la libélula, apoya las manos fuera del salto", (0 until li.cuadros).filter { it !in 3..4 }.all { li.pose(it).manoC.y == 0f && li.pose(it).manoL.y == 0f })
        assertEquals(li.cuadros, VUELO.size)
        VUELO.forEach { v -> assertTrue("la libélula se sale del sitio del gato ($v)", abs(v.x) <= 30f && v.y >= -50f && v.y <= -20f) }
        assertTrue("la libélula no se le escapa del zarpazo", lejos(VUELO[4], li.pose(4).manoC) > lejos(VUELO[3], li.pose(3).manoC))
        // La línea de látigo: el gato parte sentado, se enrosca, la mira con los ojos abiertos mientras se dibuja, los cierra
        // cuando se apaga y se alza; la línea va por el aire, dentro del sitio del gato, nace delante de él y acaba en un rizo.
        val la = PELAJE_NOUVEAU.especiales[1]
        assertTrue("con la línea, no parte sentado", la.pose(0).cadera.y > -6f && la.pose(0).cabeza.y < -22f)
        assertTrue("con la línea, no se enrosca", (2..6).all { la.pose(it).hombro.y > -6f })
        assertTrue("con la línea, no la mira", (2..4).all { la.pose(it).ojos >= 0.8f })
        assertEquals("con la línea, no se duerme al apagarse", 0f, la.pose(6).ojos, 0.001f)
        assertTrue("con la línea, no se alza", la.pose(7).cabeza.y < la.pose(6).cabeza.y - 3f)
        LATIGO_PUNTOS.forEach { q -> assertTrue("la línea se sale del sitio del gato ($q)", abs(q.x) <= 30f && q.y >= -42f && q.y <= -1f) }
        assertTrue("la línea no nace delante del gato", LATIGO_PUNTOS.first().x > 15f)
        val fin = LATIGO_PUNTOS.last(); val n = LATIGO_PUNTOS.size
        assertTrue("la línea no acaba en un rizo", LATIGO_PUNTOS.subList(n * 3 / 4, n * 9 / 10).any { lejos(it, fin) < 3f })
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
     * La banderita se dibuja vacía, con cada tinta a medias y llena, a dos tamaños; no se sale de su recuadro de 26 × 40
     * (más que lo que asoma su sombra en la piedra); cada tinta la cambia (llena se ve distinta que vacía), y es igual cada
     * vez. Lo de arriba del recuadro, encima de las pinzas, queda vacío: ahí sigue el brazo de hierro del cuadro.
     */
    @Test fun laBanderitaSeDibujaYSeLlenaSinSalirseDeSuSitio() {
        Assume.assumeTrue("esta JVM no tiene con qué dibujar (se dibuja en el arnés)", sePuedeDibujar)
        for (k in listOf(1f, 3f)) {
            val m = (4 * k).toInt()
            val ancho = (Banderita.ANCHO * k).toInt(); val alto = (Banderita.ALTO * k).toInt()
            fun con(lleno: Float) = pixeles(ancho + 2 * m, alto + 2 * m, m, Size(ancho.toFloat(), alto.toFloat())) { with(BanderitaNouveau) { dibujar(lleno) } }
            val vacia = con(0f)
            var antes = vacia
            for (lleno in listOf(0f, 0.125f, 0.25f, 0.375f, 0.5f, 0.625f, 0.75f, 0.875f, 1f)) {
                val px = con(lleno)
                for (y in 0 until alto + 2 * m) for (x in 0 until ancho + 2 * m) {
                    val fuera = x < m - 1.5f * k || x >= m + ancho + 1.5f * k || y < m - 1.5f * k || y >= m + alto + 1.5f * k
                    val encima = y < m + 6.5f * k
                    if (fuera || encima) assertEquals("×$k lleno $lleno: se sale de su sitio en ($x, $y)", 0, px[y * (ancho + 2 * m) + x] ushr 24)
                }
                assertTrue("×$k lleno $lleno: no es igual cada vez", px.contentEquals(con(lleno)))
                assertEquals("×$k lleno $lleno: llena tiene que verse distinta", lleno == 0f, px.contentEquals(vacia))
                if (lleno > 0f) assertFalse("×$k lleno $lleno: la tinta no avanza", px.contentEquals(antes))
                antes = px
            }
        }
    }

    /**
     * El gato se dibuja en todas las posturas de los trece del de pixel, en las reacciones y en sus dos acciones, mirando
     * a cada lado, con la luz de la acera del taller a las siete, a la una, a las cinco y media y a las nueve, en primavera
     * y en invierno, con lluvia y con nieve; es igual cada vez, y nada de lo que lleva baja del suelo que pisa: por debajo
     * de los pies queda lo mismo que en el gato sin nada puesto (las zarpas y la sombra, como en todos los gatos; la
     * libélula deja la suya, chica, por encima del suelo).
     */
    @Test fun elGatoSeDibujaEnTodasSusPosturasSinBajarDelSuelo() {
        Assume.assumeTrue("esta JVM no tiene con qué dibujar (se dibuja en el arnés)", sePuedeDibujar)
        val escena = escenaDe(TemaId.NOUVEAU)!!
        // El mismo gato sin el lazo ni las tintas ni el crachis, y sin lo que tiene delante en sus acciones, para comparar.
        val p = PELAJE_NOUVEAU
        val desnudo = Pelaje(p.manto, p.claro, p.marca, p.dibujo, p.ojos, p.nariz, p.collar, filo = p.filo)
        val posturas = mutableListOf<Triple<String, Pose, Pair<EspecialGato?, Int>>>()
        for (a in AnimGato.entries) if (a.cuadros > 0) for (i in 0 until a.cuadros) posturas += Triple("$a $i", Gatuno.poseDe(a, i), null to i)
        for (e in p.especiales) for (i in 0 until e.cuadros) posturas += Triple("«${e.nombre}» $i", e.pose(i), e to i)
        val k = 2f; val ancho = 220; val alto = 150; val pie = Offset(55f, 65f)
        val bajo = ((pie.y + 0.5f) * k).toInt()
        val momentos = listOf(
            Triple("2027-05-12", 7.0, null), Triple("2027-05-12", 13.0, null), Triple("2027-05-12", 17.5, null), Triple("2027-05-12", 21.0, null),
            Triple("2027-01-20", 13.0, Clima.NIEVE), Triple("2027-01-20", 21.0, Clima.NIEVE), Triple("2027-04-07", 21.0, Clima.LLUVIA),
        )
        for ((dia, h, clima) in momentos) {
            val ficha = FichaDelDia.de(dia, "litografa")!!.let { if (clima == null) it else it.copy(clima = clima) }
            val m = Momento(ficha, h)
            val luz = escena.luzDelGato(m, Offset(130f, 268f))
            for ((nombre, pose, ei) in posturas) for (dir in listOf(1, -1)) {
                val (esp, i) = ei
                val que = "$dia $h ${clima ?: ""}, $nombre, mirando a ${if (dir > 0) "la derecha" else "la izquierda"}"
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
