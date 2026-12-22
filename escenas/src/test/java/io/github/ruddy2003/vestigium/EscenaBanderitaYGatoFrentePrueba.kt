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
import io.github.ruddy2003.vestigium.ui.escenas.BanderitaFrente
import io.github.ruddy2003.vestigium.ui.escenas.CAMINO_CHISPA_FRENTE
import io.github.ruddy2003.vestigium.ui.escenas.DibujoPelaje
import io.github.ruddy2003.vestigium.ui.escenas.EspecialGato
import io.github.ruddy2003.vestigium.ui.escenas.Gatuno
import io.github.ruddy2003.vestigium.ui.escenas.Momento
import io.github.ruddy2003.vestigium.ui.escenas.PELAJE_FRENTE
import io.github.ruddy2003.vestigium.ui.escenas.Pelaje
import io.github.ruddy2003.vestigium.ui.escenas.Pose
import io.github.ruddy2003.vestigium.ui.escenas.TipoAncla
import io.github.ruddy2003.vestigium.ui.escenas.banderitaHistoria
import io.github.ruddy2003.vestigium.ui.escenas.escenaDe
import io.github.ruddy2003.vestigium.ui.escenas.gato
import io.github.ruddy2003.vestigium.ui.escenas.gatoQuieto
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
 * La banderita y el gato del cuadro de Frente exterior (tanda S23). El gato sale del de pixel del tema: gris pizarra, con su
 * chaqueta de vuelo de cuero y cuello de borrego; y sus dos acciones: esconder un microfilm en el collar (la del de pixel)
 * y perseguir una chispa del soplete (en lugar de agacharse ante el escáner de una patrulla). La banderita es un gallardete
 * de señales del puerto, de lona gastada, en el que la marca de la red se va haciendo en cinco etapas al mantener el dedo.
 * Aquí se comprueba que van registrados en el tema, que las posturas de sus acciones caben en su sitio como las del gato de
 * todos (`GatoCuadroPrueba`), que la chispa no se sale del sitio del gato, que cada etapa cambia la marca, y que los dos se
 * dibujan sin fallar, iguales cada vez y sin salirse de su sitio; y que de noche el gato se despega del suelo del patio.
 */
class EscenaBanderitaYGatoFrentePrueba {
    private val sePuedeDibujar: Boolean by lazy { runCatching { ImageBitmap(1, 1) }.isSuccess }

    @Test fun laBanderitaYElGatoSonLosDelTema() {
        assertSame(BanderitaFrente, banderitaHistoria(TemaId.FRENTE))
        assertSame(PELAJE_FRENTE, pelajeDe(TemaId.FRENTE))
        // Los colores del de pixel (`gato21.py`): el gris pizarra, el gris perla y la nariz; y los ojos, ámbar.
        assertEquals(Color(0xFF6E7780), PELAJE_FRENTE.manto)
        assertEquals(Color(0xFFA7AEB3), PELAJE_FRENTE.claro)
        assertEquals(Color(0xFFB98A86), PELAJE_FRENTE.nariz)
        assertTrue("los ojos no son ámbar", PELAJE_FRENTE.ojos.let { it.red > it.green && it.green > it.blue + 0.2f })
        assertEquals(DibujoPelaje.LISO, PELAJE_FRENTE.dibujo)
        // La chaqueta, el cuello de borrego y la cápsula van en el accesorio: ni el collar ni el filo del motor.
        assertNull(PELAJE_FRENTE.collar)
        assertNull(PELAJE_FRENTE.filo)
        assertNotNull(PELAJE_FRENTE.accesorio)
        // Sus dos acciones, de ocho cuadros: la del microfilm, sentado; la de la chispa, de pie.
        assertEquals(
            listOf("esconde un microfilm en el collar" to true, "persigue una chispa del soplete" to false),
            PELAJE_FRENTE.especiales.map { it.nombre to it.sentado },
        )
        assertEquals(listOf(8, 8), PELAJE_FRENTE.especiales.map { it.cuadros })
        PELAJE_FRENTE.especiales.forEach { assertNotNull("${it.nombre}: lo que tiene delante", it.utileria) }
    }

    private fun huesos(p: Pose): List<Offset> = listOf(p.cadera, p.hombro, p.cabeza, p.manoC, p.manoL, p.pieC, p.pieL)
    private fun cola(p: Pose): List<Offset> = (0..10).map { Gatuno.cola(p, p.cadera + Offset(-4.2f, -1.6f), Gatuno.COLA, it / 10f) }
    private fun lejos(a: Offset, b: Offset) = (a - b).let { sqrt(it.x * it.x + it.y * it.y) }

    /** Lo mismo que `GatoCuadroPrueba.todasLasPosturasCabenEnSuSitio`, para las posturas de sus dos acciones. */
    @Test fun lasPosturasDeSusAccionesCabenEnSuSitio() {
        for (e in PELAJE_FRENTE.especiales) for (k in 0 until e.cuadros) {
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
        // El microfilm: parte sentado y se queda sentado; lleva la mano de la tira al cuello, y al final la baja y mira a quien lo ve.
        val mi = PELAJE_FRENTE.especiales[0]
        assertTrue("con el microfilm, no está sentado", (0 until mi.cuadros).all { mi.pose(it).cadera == Gatuno.SENTADO.cadera && mi.pose(it).cabeza.y < -22f })
        assertTrue("con el microfilm, no alza la mano", (0..5).all { mi.pose(it).manoC.y < -12f })
        fun alCuello(k: Int) = lejos(mi.pose(k).manoC, mi.pose(k).hombro + Offset(4f, -1f))
        assertTrue("con el microfilm, no lo acerca al collar", alCuello(4) < alCuello(1) && alCuello(5) < alCuello(1))
        assertEquals("con el microfilm, no acaba con la mano en el suelo", 0f, mi.pose(7).manoC.y, 0.001f)
        assertTrue("con el microfilm, no mira a quien lo ve", mi.pose(6).caraVista > 0.5f && mi.pose(7).caraVista > 0.5f)
        // La chispa: la mira venir, se agazapa, se alza, le cae encima con las dos manos en el suelo y se le escapa hacia arriba.
        val ch = PELAJE_FRENTE.especiales[1]
        assertEquals(ch.cuadros, CAMINO_CHISPA_FRENTE.size)
        for (c in CAMINO_CHISPA_FRENTE) for (q in listOf(c.desde, c.en)) assertTrue("la chispa se sale del sitio del gato ($q)", abs(q.x) <= 30f && q.y >= -50f && q.y <= -1.5f)
        assertTrue("con la chispa, no mira hacia arriba al verla venir e irse", ch.pose(0).morro < 0f && ch.pose(7).morro < 0f)
        assertTrue("con la chispa, no se agazapa", (2..3).all { ch.pose(it).hombro.y > -9f })
        assertTrue("con la chispa, no se alza", ch.pose(4).manoC.y < -15f && ch.pose(4).hombro.y < -20f)
        assertTrue("con la chispa, no la tapa", CAMINO_CHISPA_FRENTE[5].grande == 0f && ch.pose(5).manoC.y > -1f && abs(ch.pose(5).manoC.x - CAMINO_CHISPA_FRENTE[5].en.x) < 3f)
        assertTrue("la chispa no se le escapa hacia arriba", CAMINO_CHISPA_FRENTE[6].en.y < -15f && CAMINO_CHISPA_FRENTE[7].en.y < CAMINO_CHISPA_FRENTE[6].en.y)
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
     * La banderita se dibuja vacía, al empezar, a medias y al acabar cada una de sus cinco etapas, y a dos tamaños; no se sale
     * de su recuadro de 26 × 40 (más que lo que asoma su sombra); cada paso la cambia (llena se ve distinta que vacía), y es
     * igual cada vez.
     */
    @Test fun laBanderitaSeDibujaYSeLlenaSinSalirseDeSuSitio() {
        Assume.assumeTrue("esta JVM no tiene con qué dibujar (se dibuja en el arnés)", sePuedeDibujar)
        for (k in listOf(1f, 3f)) {
            val m = (4 * k).toInt()
            val ancho = (Banderita.ANCHO * k).toInt(); val alto = (Banderita.ALTO * k).toInt()
            fun con(lleno: Float) = pixeles(ancho + 2 * m, alto + 2 * m, m, Size(ancho.toFloat(), alto.toFloat())) { with(BanderitaFrente) { dibujar(lleno) } }
            val vacia = con(0f)
            var antes = vacia
            for (lleno in (0..10).map { it / 10f }) {
                val px = con(lleno)
                for (y in 0 until alto + 2 * m) for (x in 0 until ancho + 2 * m) {
                    val fuera = x < m - 1.5f * k || x >= m + ancho + 1.5f * k || y < m - 1.5f * k || y >= m + alto + 1.5f * k
                    if (fuera) assertEquals("×$k lleno $lleno: se sale de su sitio en ($x, $y)", 0, px[y * (ancho + 2 * m) + x] ushr 24)
                }
                assertTrue("×$k lleno $lleno: no es igual cada vez", px.contentEquals(con(lleno)))
                assertEquals("×$k lleno $lleno: llena tiene que verse distinta", lleno == 0f, px.contentEquals(vacia))
                if (lleno > 0f) assertFalse("×$k lleno $lleno: la marca no avanza", px.contentEquals(antes))
                antes = px
            }
        }
    }

    /**
     * El gato se dibuja en todas las posturas de los trece del de pixel, en las reacciones y en sus dos acciones, mirando a
     * cada lado, con la luz del patio a las siete, a la una, a las siete de la tarde y a las nueve, en primavera y en invierno,
     * con lluvia, con nieve y con niebla; es igual cada vez, y nada de lo que lleva baja del suelo que pisa: por debajo de los
     * pies queda lo mismo que en el gato sin nada puesto (las zarpas y la sombra, como en todos los gatos).
     */
    @Test fun elGatoSeDibujaEnTodasSusPosturasSinBajarDelSuelo() {
        Assume.assumeTrue("esta JVM no tiene con qué dibujar (se dibuja en el arnés)", sePuedeDibujar)
        val escena = escenaDe(TemaId.FRENTE)!!
        // El mismo gato sin la chaqueta ni el cuello, y sin lo que tiene delante en sus acciones, para comparar.
        val p = PELAJE_FRENTE
        val desnudo = Pelaje(p.manto, p.claro, p.marca, p.dibujo, p.ojos, p.nariz, p.collar, filo = p.filo)
        val posturas = mutableListOf<Triple<String, Pose, Pair<EspecialGato?, Int>>>()
        for (a in AnimGato.entries) if (a.cuadros > 0) for (i in 0 until a.cuadros) posturas += Triple("$a $i", Gatuno.poseDe(a, i), null to i)
        for (e in p.especiales) for (i in 0 until e.cuadros) posturas += Triple("«${e.nombre}» $i", e.pose(i), e to i)
        val k = 2f; val ancho = 220; val alto = 150; val pie = Offset(55f, 65f)
        val bajo = ((pie.y + 0.5f) * k).toInt()
        val momentos = listOf(
            Triple("2027-05-12", 7.0, null), Triple("2027-05-12", 13.0, null), Triple("2027-05-12", 19.0, null), Triple("2027-05-12", 21.0, null),
            Triple("2027-01-20", 13.0, Clima.NIEVE), Triple("2027-01-20", 21.0, Clima.NIEVE), Triple("2027-04-07", 21.0, Clima.LLUVIA), Triple("2027-04-07", 7.0, Clima.NIEBLA),
        )
        for ((dia, h, clima) in momentos) {
            val ficha = FichaDelDia.de(dia, "agente_red")!!.let { if (clima == null) it else it.copy(clima = clima) }
            val m = Momento(ficha, h)
            val luz = escena.luzDelGato(m, Offset(177f, 264f))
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

    /** Quieto, se sienta entre las bombonas y el rollo de la manguera: no tapa el banco (que empieza en 236) ni la mitad clara del charco (de 195 a 238). */
    @Test fun quietoNoTapaElBancoNiElCharco() {
        for (dia in listOf("2027-05-12", "2028-01-20", "2029-03-23", "2031-06-29")) for (h in listOf(7.0, 13.0, 21.0)) {
            val m = Momento(FichaDelDia.de(dia, "agente_red")!!, h); val e = escenaDe(TemaId.FRENTE)!!; val anclas = e.anclas(m)
            val q = gatoQuieto(anclas.first { it.tipo == TipoAncla.SUELO }, anclas, e.tallaDelGato, e.estorbos(m))
            assertTrue("$dia $h: se sienta en ${q.x}", q.x in 140f..170f)
            assertTrue("$dia $h: tapa el charco", q.x + (Gatuno.SENTADO.cabeza.x + Gatuno.R_CABEZA) * e.tallaDelGato < 195f)
        }
    }

    /**
     * De noche el gato no se queda sin luz (lo que pasó al principio en las dos tandas anteriores): su gris, con la luz del
     * patio, es bastante más claro que el suelo que pisa, y cerca del banco es más cálido que lejos.
     */
    @Test fun deNocheElGatoTieneLuz() {
        Assume.assumeTrue("esta JVM no tiene con qué dibujar (se dibuja en el arnés)", sePuedeDibujar)
        fun claro(c: Color) = 0.3f * c.red + 0.59f * c.green + 0.11f * c.blue
        val escena = escenaDe(TemaId.FRENTE)!!
        for ((h, clima) in listOf(21.0 to null, 23.5 to null, 21.0 to Clima.LLUVIA, 21.0 to Clima.NIEBLA)) {
            val m = Momento(FichaDelDia.de("2029-03-23", "agente_red")!!.let { if (clima == null) it else it.copy(clima = clima) }, h)
            val ancho = 380; val alto = 285
            val px = pixeles(ancho, alto) { with(escena) { quieta(m) } }
            var suma = 0f; var n = 0
            for (y in 250..262) for (x in 150..165) { suma += claro(Color(px[y * ancho + x])); n++ }
            val junto = escena.luzDelGato(m, Offset(205f, 264f)).tono(PELAJE_FRENTE.manto); val lejos = escena.luzDelGato(m, Offset(125f, 264f)).tono(PELAJE_FRENTE.manto)
            val aqui = escena.luzDelGato(m, Offset(177f, 264f)).tono(PELAJE_FRENTE.manto)
            assertTrue("$h ${clima ?: ""}: el gato no se despega del suelo (${claro(aqui)} frente a ${suma / n})", claro(aqui) > 0.24f && claro(aqui) > suma / n + 0.1f)
            assertTrue("$h ${clima ?: ""}: la lámpara no lo entibia", junto.red - junto.blue > lejos.red - lejos.blue + 0.02f)
        }
    }
}
