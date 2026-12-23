package io.github.ruddy2003.vestigium

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import io.github.ruddy2003.vestigium.ui.TemaId
import io.github.ruddy2003.vestigium.ui.escenas.AnimGato
import io.github.ruddy2003.vestigium.ui.escenas.Banderita
import io.github.ruddy2003.vestigium.ui.escenas.BanderitaPsicodelia
import io.github.ruddy2003.vestigium.ui.escenas.CAMINO_MANCHA_PSICODELIA
import io.github.ruddy2003.vestigium.ui.escenas.ColorPsicodelia
import io.github.ruddy2003.vestigium.ui.escenas.CuerpoPsicodelia
import io.github.ruddy2003.vestigium.ui.escenas.DibujoPelaje
import io.github.ruddy2003.vestigium.ui.escenas.EscenaPsicodelia
import io.github.ruddy2003.vestigium.ui.escenas.EspecialGato
import io.github.ruddy2003.vestigium.ui.escenas.Gatuno
import io.github.ruddy2003.vestigium.ui.escenas.HUELLAS_PSICODELIA
import io.github.ruddy2003.vestigium.ui.escenas.LuzGato
import io.github.ruddy2003.vestigium.ui.escenas.Momento
import io.github.ruddy2003.vestigium.ui.escenas.PELAJE_PSICODELIA
import io.github.ruddy2003.vestigium.ui.escenas.Pelaje
import io.github.ruddy2003.vestigium.ui.escenas.Pose
import io.github.ruddy2003.vestigium.ui.escenas.PosturasPsicodelia
import io.github.ruddy2003.vestigium.ui.escenas.PuntosGato
import io.github.ruddy2003.vestigium.ui.escenas.TintaDelGatoPsicodelia
import io.github.ruddy2003.vestigium.ui.escenas.TipoAncla
import io.github.ruddy2003.vestigium.ui.escenas.banderitaHistoria
import io.github.ruddy2003.vestigium.ui.escenas.gato
import io.github.ruddy2003.vestigium.ui.escenas.gatoQuieto
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.rayoFijo
import io.github.ruddy2003.vestigium.ui.escenas.pelajeDe
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.FichaDelDia
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Assume
import org.junit.Test
import kotlin.math.abs

/**
 * La banderita y el gato del cuadro de Psicodelia, la calle Page (tanda S24). El gato sale del de pixel de la cara de ciudad: atigrado
 * naranja, sin nada puesto, con las patas manchadas de tinta; y sus dos acciones: perseguir una mancha de luz por las tablas (en lugar de
 * las luces líquidas de la pared, que son de la sala de baile) y sentarse sobre el cartel recién impreso. La banderita es una prueba de
 * cartel con el disco del día, que se imprime tinta a tinta al mantener el dedo.
 *
 * Lo propio de este gato es que **las noches de tinta sale impreso, como el cuadro**. Para eso lo puesto reconoce la postura por los puntos
 * que da el motor y repite sus cuentas: aquí se comprueba que las reconoce todas y que las dos siluetas son la misma.
 */
class EscenaBanderitaYGatoPsicodeliaPrueba {
    private val sePuedeDibujar: Boolean by lazy { runCatching { ImageBitmap(1, 1) }.isSuccess }
    private val NORMAL = "2029-08-15"
    private val DE_TINTA = "2029-07-29"
    private fun momento(dia: String, hora: Double, clima: Clima? = null) = Momento(FichaDelDia.de(dia, "cartelista")!!.let { if (clima == null) it else it.copy(clima = clima) }, hora)
    private val PIE = Offset(210f, 274f)

    @Test fun laBanderitaYElGatoSonLosDelTema() {
        assertSame(BanderitaPsicodelia, banderitaHistoria(TemaId.PSICODELIA))
        assertSame(PELAJE_PSICODELIA, pelajeDe(TemaId.PSICODELIA))
        // Los colores del de pixel de la ciudad (`gato21.py`): el naranja, la crema tostada, la raya de ladrillo, los ojos y la nariz.
        assertEquals(Color(0xFFCB7630), PELAJE_PSICODELIA.manto); assertEquals(Color(0xFFE2C59E), PELAJE_PSICODELIA.claro); assertEquals(Color(0xFF7E3E1A), PELAJE_PSICODELIA.marca)
        assertEquals(Color(0xFFA9A55C), PELAJE_PSICODELIA.ojos); assertEquals(Color(0xFFC98478), PELAJE_PSICODELIA.nariz)
        assertEquals(DibujoPelaje.ATIGRADO, PELAJE_PSICODELIA.dibujo)
        // Ni collar ni filo: sin nada puesto.
        assertNull(PELAJE_PSICODELIA.collar); assertNull(PELAJE_PSICODELIA.filo); assertNotNull(PELAJE_PSICODELIA.accesorio)
        assertEquals(
            listOf("persigue una mancha de luz líquida por las tablas" to false, "se sienta sobre el cartel recién impreso y deja sus huellas de tinta" to true),
            PELAJE_PSICODELIA.especiales.map { it.nombre to it.sentado },
        )
        assertEquals(listOf(8, 8), PELAJE_PSICODELIA.especiales.map { it.cuadros })
        PELAJE_PSICODELIA.especiales.forEach { assertNotNull("${it.nombre}: lo que tiene delante", it.utileria) }
    }

    private fun huesos(p: Pose): List<Offset> = listOf(p.cadera, p.hombro, p.cabeza, p.manoC, p.manoL, p.pieC, p.pieL)
    private fun cola(p: Pose): List<Offset> = (0..10).map { Gatuno.cola(p, p.cadera + Offset(-4.2f, -1.6f), Gatuno.COLA, it / 10f) }

    /** Lo mismo que `GatoCuadroPrueba.todasLasPosturasCabenEnSuSitio`, para las posturas de sus dos acciones; y lo que cuenta cada una. */
    @Test fun lasPosturasDeSusAccionesCabenEnSuSitio() {
        for (e in PELAJE_PSICODELIA.especiales) for (k in 0 until e.cuadros) {
            val p = e.pose(k); val que = "${e.nombre} $k"
            (huesos(p) + cola(p)).forEach { q -> assertTrue("$que: un punto no es un número", q.x.isFinite() && q.y.isFinite()); assertTrue("$que: se sale por arriba (${q.y})", q.y >= -42f) }
            huesos(p).forEach { q -> assertTrue("$que: se sale a lo ancho (${q.x})", abs(q.x) <= 30f); assertTrue("$que: se hunde en el suelo (${q.y})", q.y <= 0.01f) }
            cola(p).forEach { q -> assertTrue("$que: la cola se sale a lo ancho (${q.x})", abs(q.x) <= 39f); assertTrue("$que: la cola se hunde mucho en el suelo (${q.y})", q.y <= 3f) }
            assertTrue(que, p.giro in -1f..1f && p.caraVista in -1f..1f && p.ojos in 0f..1f && p.orejas in -1f..1f && p.erizo in 0f..1f && p.boca in 0f..1f)
            listOf(p.pieC, p.pieL).forEach { q -> assertEquals("$que: una pata de atrás no pisa", 0f, q.y, 0.001f) }
        }
        // La mancha: la mira, se agazapa, le salta encima, la tapa con las dos manos y le queda encima; después la tiene en el lomo sin saberlo, y se le va.
        val m = PELAJE_PSICODELIA.especiales[0]
        assertEquals(m.cuadros, CAMINO_MANCHA_PSICODELIA.size)
        for (l in CAMINO_MANCHA_PSICODELIA) for (q in l) assertTrue("la mancha se sale del sitio del gato (${q.en})", abs(q.en.x) + q.r <= 32.5f && q.en.y in -20f..1f)
        assertTrue("con la mancha, no se agazapa", (1..2).all { m.pose(it).hombro.y > -9f })
        assertTrue("con la mancha, no salta", m.pose(3).manoC.y < -15f)
        assertTrue("la mancha no le queda encima de las manos", m.pose(4).let { p -> CAMINO_MANCHA_PSICODELIA[4].single().en.let { abs(it.x - p.manoC.x) < 4f && p.manoC.y == 0f && p.manoL.y == 0f } })
        assertTrue("la mancha no se le sube al lomo", CAMINO_MANCHA_PSICODELIA[6].single().let { !it.enSuelo && it.en.y < -12f } && m.pose(6).caraVista > 0.5f)
        // El cartel: sentado todo el rato; cada huella queda donde apoyó la mano, y desde el cuadro siguiente.
        val c = PELAJE_PSICODELIA.especiales[1]
        assertTrue("con el cartel, no está sentado", (0 until c.cuadros).all { c.pose(it).cadera == Gatuno.SENTADO.cadera })
        assertEquals(2, HUELLAS_PSICODELIA.size)
        for ((en, desde) in HUELLAS_PSICODELIA) { val p = c.pose(desde - 1); assertEquals("la huella no sale de una mano apoyada", 0f, p.manoC.y, 0.001f); assertTrue("la huella no queda donde pisó", abs(en.x - p.manoC.x) < 1.6f); assertTrue("la mano no se alza para dejarla ver", c.pose(desde).manoC.y < -5f) }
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

    /** La banderita se dibuja a dos tamaños en cada décimo de lo lleno, sin salirse de su recuadro (más que lo que asoma su sombra), cada paso la cambia, y es igual cada vez. */
    @Test fun laBanderitaSeImprimeSinSalirseDeSuSitio() {
        Assume.assumeTrue("esta JVM no tiene con qué dibujar (se dibuja en el arnés)", sePuedeDibujar)
        for (k in listOf(1f, 3f)) {
            val m = (4 * k).toInt(); val ancho = (Banderita.ANCHO * k).toInt(); val alto = (Banderita.ALTO * k).toInt()
            fun con(lleno: Float) = pixeles(ancho + 2 * m, alto + 2 * m, m, Size(ancho.toFloat(), alto.toFloat())) { with(BanderitaPsicodelia) { dibujar(lleno) } }
            val vacia = con(0f); var antes = vacia
            for (lleno in (0..10).map { it / 10f }) {
                val px = con(lleno)
                for (y in 0 until alto + 2 * m) for (x in 0 until ancho + 2 * m) {
                    val fuera = x < m - 1.5f * k || x >= m + ancho + 1.5f * k || y < m - 1.5f * k || y >= m + alto + 1.5f * k
                    if (fuera) assertEquals("×$k lleno $lleno: se sale de su sitio en ($x, $y)", 0, px[y * (ancho + 2 * m) + x] ushr 24)
                }
                assertTrue("×$k lleno $lleno: no es igual cada vez", px.contentEquals(con(lleno)))
                assertEquals("×$k lleno $lleno: llena tiene que verse distinta", lleno == 0f, px.contentEquals(vacia))
                if (lleno > 0f) assertFalse("×$k lleno $lleno: no avanza", px.contentEquals(antes))
                antes = px
            }
        }
        // Las tintas entran una a una: en reposo, ninguna; después, el ultramar, el magenta y el bermellón, por ese orden.
        fun hay(lleno: Float, c: Color): Int { val px = pixeles(260, 400) { with(BanderitaPsicodelia) { dibujar(lleno) } }; return px.count { p -> listOf(p shr 16 and 255 to c.red, p shr 8 and 255 to c.green, p and 255 to c.blue).all { (a, b) -> abs(a - b * 255f) < 26f } } }
        val c = ColorPsicodelia
        for (tinta in listOf(c.ULTRAMAR, c.MAGENTA, c.BERMELLON)) assertTrue("en reposo no es sobria", hay(0f, tinta) < 60)
        assertTrue(hay(0.25f, c.ULTRAMAR) > 3000 && hay(0.25f, c.MAGENTA) < 60 && hay(0.25f, c.BERMELLON) < 60)
        assertTrue(hay(0.5f, c.MAGENTA) > 2000 && hay(0.5f, c.BERMELLON) < 60)
        assertTrue(hay(0.75f, c.BERMELLON) > 1500 && hay(1f, c.BERMELLON) > hay(0.75f, c.BERMELLON) * 1.5f)
    }

    /** Todas las posturas que puede tener, con su nombre: las de los trece del de pixel, las reacciones (con cada zancada) y sus dos acciones. */
    private fun posturas(): List<Triple<String, Pose, Pair<EspecialGato?, Int>>> = buildList {
        for (a in AnimGato.entries) if (a.cuadros > 0) for (i in 0 until a.cuadros) for (marcha in if (a == AnimGato.CAMINAR || a == AnimGato.CAMINAR_TRISTE) listOf(1f, 0.6f, 1.15f, 0.7f, 0.6f * 0.7f, 1.15f * 0.7f) else listOf(1f)) add(Triple("$a $i ×$marcha", Gatuno.poseDe(a, i, marcha), null to i))
        for (e in PELAJE_PSICODELIA.especiales) for (i in 0 until e.cuadros) add(Triple("«${e.nombre}» $i", e.pose(i), e to i))
    }

    /** Lo puesto reconoce todas las posturas: las cuatro patas y la cola caen donde las pone el motor. */
    @Test fun reconoceTodasSusPosturas() {
        Assume.assumeTrue("esta JVM no tiene con qué dibujar (se dibuja en el arnés)", sePuedeDibujar)
        var puntos: PuntosGato? = null
        val chismoso = Pelaje(Color.Gray, Color.White, Color.Black, DibujoPelaje.LISO, Color.Green, accesorio = { p, _ -> puntos = p })
        val luz = LuzGato(rayoFijo(0.4f, 60f, 0.4f, Color.Gray), 0f) { it }
        var igual = 0; val todas = posturas()
        for ((nombre, pose, _) in todas) {
            pixeles(4, 4) { gato(pose, chismoso, luz, Offset.Zero, 1) }
            val p = PosturasPsicodelia.de(puntos!!); assertNotNull("$nombre: no la reconoce", p); p!!
            if (p == pose) igual++
            val a = CuerpoPsicodelia(p); val b = CuerpoPsicodelia(pose)
            for ((x, y) in listOf(a.manoC.pie to b.manoC.pie, a.manoL.pie to b.manoL.pie, a.pieC.pie to b.pieC.pie, a.pieL.pie to b.pieL.pie, a.puntoCola(0.5f) to b.puntoCola(0.5f), a.puntoCola(1f) to b.puntoCola(1f))) assertTrue("$nombre: la toma por otra", (x - y).getDistance() < 0.05f)
        }
        assertTrue("solo ${todas.size - igual} se confunden con otra igual", igual > todas.size * 0.9)
    }

    /** La silueta de lo puesto es la del motor: si el dibujo del gato de todos cambia, esta prueba avisa de que hay que cambiar también la de aquí. */
    @Test fun laSiluetaEsLaDelMotor() {
        Assume.assumeTrue("esta JVM no tiene con qué dibujar (se dibuja en el arnés)", sePuedeDibujar)
        val k = 4f; val ancho = 400; val alto = 220; val pie = Offset(50f, 48f)
        val negro = Pelaje(Color.Black, Color.Black, Color.Black, DibujoPelaje.LISO, Color.Black)
        val luz = LuzGato(rayoFijo(0.4f, 60f, 0f, Color.Black, 0f), 0f, Color.Black) { Color.Black }
        for ((nombre, pose, _) in posturas()) {
            val motor = pixeles(ancho, alto) { scale(k, k, Offset.Zero) { gato(pose, negro, luz, pie, 1) } }
            fun mia(mas: Float) = pixeles(ancho, alto) { scale(k, k, Offset.Zero) { translate(pie.x, pie.y) { drawPath(CuerpoPsicodelia(pose).silueta(mas), Color.Black) } } }
            // El motor pinta además su borde, corrido medio punto a un lado y abajo: por eso lo suyo se compara con la silueta algo más gorda.
            val justa = mia(0f); val gorda = mia(0.8f)
            // Por encima de la sombra; los bigotes, finos y medio transparentes, no cuentan.
            var falta = 0; var sobra = 0; var suyo = 0
            for (y in 0 until ((pie.y - 2.4f) * k).toInt()) for (x in 0 until ancho) { val i = y * ancho + x; val a = motor[i] ushr 24 > 200; if (a) suyo++; if (a && gorda[i] ushr 24 < 100) falta++; if (!a && justa[i] ushr 24 > 200) sobra++ }
            // El pelo de punta no va en la silueta.
            assertTrue("$nombre: al gato impreso le falta cuerpo ($falta de $suyo)", falta < suyo * (if (pose.erizo > 0f) 0.06 else 0.004)); assertTrue("$nombre: al gato impreso le sobra cuerpo ($sobra de $suyo)", sobra < suyo * 0.004)
        }
    }

    /**
     * El gato se dibuja en todas sus posturas, mirando a cada lado, con la luz del rellano a cualquier hora, con lluvia, con niebla y en una noche de
     * tinta; es igual cada vez, y nada de lo que lleva baja del suelo: solo el cartel, que está tendido en las tablas, y la sombra impresa.
     */
    @Test fun elGatoSeDibujaEnTodasSusPosturas() {
        Assume.assumeTrue("esta JVM no tiene con qué dibujar (se dibuja en el arnés)", sePuedeDibujar)
        val p = PELAJE_PSICODELIA; val desnudo = Pelaje(p.manto, p.claro, p.marca, p.dibujo, p.ojos, p.nariz)
        val k = 2f; val ancho = 220; val alto = 160; val pie = Offset(55f, 65f)
        val momentos = listOf(momento(NORMAL, 7.0), momento(NORMAL, 13.0), momento(NORMAL, 19.0), momento(NORMAL, 21.0), momento(NORMAL, 13.0, Clima.LLUVIA), momento(NORMAL, 23.5, Clima.NIEBLA), momento(DE_TINTA, 23.0))
        for (m in momentos) {
            val luz = EscenaPsicodelia.luzDelGato(m, PIE); val tinta = luz.tono === TintaDelGatoPsicodelia
            for ((nombre, pose, ei) in posturas()) if ("×0." !in nombre && "×1.1" !in nombre) for (dir in listOf(1, -1)) {
                val (esp, i) = ei; val que = "${m.sello}, $nombre, mirando a ${if (dir > 0) "la derecha" else "la izquierda"}"
                fun dibujo(pel: Pelaje, e: EspecialGato?) = pixeles(ancho, alto) { scale(k, k, Offset.Zero) { gato(pose, pel, luz, pie, dir, 1f, 0f, e, i) } }
                val px = dibujo(p, esp)
                assertTrue("$que: no es igual cada vez", px.contentEquals(dibujo(p, esp)))
                assertFalse("$que: no se dibujó nada", px.all { it ushr 24 == 0 })
                val sin = dibujo(desnudo, null); val hasta = if (esp?.sentado == true) 6.6f else if (tinta || esp != null) 4.2f else 0.5f
                for (y in ((pie.y + hasta) * k).toInt() until alto) for (x in 0 until ancho) {
                    val a = px[y * ancho + x] ushr 24; val b = sin[y * ancho + x] ushr 24
                    assertTrue("$que: baja del suelo en ($x, $y): $a frente a $b", a <= b + 40)
                }
            }
        }
    }

    /** Quieto no tapa el cajón de los discos (que empieza en 270), y sus anclas tampoco lo llevan delante de él. */
    @Test fun noTapaElCajon() {
        val cajon = 270f; val e = EscenaPsicodelia; val margen = Gatuno.MEDIO_LARGO * e.tallaDelGato
        for (dia in listOf("2027-03-11", "2028-12-10", NORMAL, "2031-06-03")) for (h in listOf(7.0, 13.0, 21.0)) { // noches sin baile: las de baile, a las 21 h, sale la sala
            val m = momento(dia, h); val anclas = e.anclas(m); val suelo = anclas.first { it.tipo == TipoAncla.SUELO }
            val q = gatoQuieto(suelo, anclas, e.tallaDelGato, e.estorbos(m))
            assertTrue("$dia $h: se sienta en ${q.x}", q.x in 200f..222f)
            assertTrue("$dia $h: quieto, tapa el cajón", q.x + (Gatuno.SENTADO.cabeza.x + Gatuno.R_CABEZA) * e.tallaDelGato < cajon - 20f)
            // A oler el objeto se pone a un lado de su ancla (`SimulacionGato.sitioDe`): tiene que caer dentro de su suelo.
            val huele = anclas.first { it.tipo == TipoAncla.OBJETO }.x - margen - 8f * e.tallaDelGato
            assertTrue("$dia $h: huele el objeto desde $huele", huele in suelo.x + margen..suelo.hasta - margen + 0.5f)
            // Al abrigo anda un trecho a cada lado.
            assertTrue("$dia $h: al abrigo se mete delante del cajón", anclas.first { it.tipo == TipoAncla.ABRIGO }.x + 14f * e.tallaDelGato + margen < cajon + 2f)
        }
    }

    private fun claro(c: Color) = 0.3f * c.red + 0.59f * c.green + 0.11f * c.blue

    /** De noche la lámpara del porche le da de verdad, también con niebla, con lluvia y en `humo`: su naranja se despega de las tablas y del antepecho, y es más cálido cerca de ella. De día, también. */
    @Test fun elNaranjaSeRecorta() {
        Assume.assumeTrue("esta JVM no tiene con qué dibujar (se dibuja en el arnés)", sePuedeDibujar)
        for (m in listOf(momento(NORMAL, 7.0), momento(NORMAL, 13.0), momento(NORMAL, 13.0, Clima.NIEBLA), momento(NORMAL, 21.0), momento(NORMAL, 23.5), momento(NORMAL, 21.0, Clima.LLUVIA), momento(NORMAL, 21.0, Clima.NIEBLA), momento("2029-08-18", 2.5))) { // `humo`, pasadas las dos: antes sale la sala
            val px = pixeles(380, 285) { with(EscenaPsicodelia) { quieta(m) } }
            fun media(x: IntRange, y: IntRange): Color { var r = 0f; var g = 0f; var b = 0f; var n = 0; for (j in y) for (i in x) { val c = Color(px[j * 380 + i]); r += c.red; g += c.green; b += c.blue; n++ }; return Color(r / n, g / n, b / n) }
            val pelo = EscenaPsicodelia.luzDelGato(m, PIE).tono(PELAJE_PSICODELIA.manto)
            for ((donde, fondo) in listOf("las tablas" to media(196..226, 262..276), "el antepecho" to media(214..236, 236..248))) {
                val d = abs(pelo.red - fondo.red) + abs(pelo.green - fondo.green) + abs(pelo.blue - fondo.blue)
                assertTrue("${m.sello} ${m.ficha.clima}: no se despega de $donde ($d; $pelo sobre $fondo)", d > 0.42f && pelo.red > fondo.red + 0.12f)
            }
            if (m.luces().noche > 0.8f) {
                assertTrue("${m.sello} ${m.ficha.clima}: el gato se queda sin luz (${claro(pelo)})", claro(pelo) > 0.4f)
                val junto = EscenaPsicodelia.luzDelGato(m, Offset(240f, 274f)).tono(PELAJE_PSICODELIA.manto); val lejos = EscenaPsicodelia.luzDelGato(m, Offset(179f, 274f)).tono(PELAJE_PSICODELIA.manto)
                assertTrue("${m.sello}: la lámpara no lo entibia", junto.red > lejos.red + 0.02f); assertTrue("${m.sello}: la luz no viene de la lámpara", EscenaPsicodelia.luzDelGato(m, PIE).rayo.lat > 0.3f)
            }
        }
    }

    /** Las noches de tinta, y solo de 20 a 4, el gato va impreso: en las tintas del cartel, planas, y nada más. */
    @Test fun lasNochesDeTintaVaImpreso() {
        for ((h, tinta) in listOf(19.9 to false, 20.0 to true, 23.0 to true, 3.9 to true, 4.0 to false, 13.0 to false)) {
            val t = EscenaPsicodelia.luzDelGato(momento(DE_TINTA, h), PIE).tono
            if (tinta) assertSame("a las $h", TintaDelGatoPsicodelia, t) else assertNotSame("a las $h", TintaDelGatoPsicodelia, t)
        }
        assertNotSame(TintaDelGatoPsicodelia, EscenaPsicodelia.luzDelGato(momento(NORMAL, 23.0), PIE).tono)
        Assume.assumeTrue("esta JVM no tiene con qué dibujar (se dibuja en el arnés)", sePuedeDibujar)
        val c = ColorPsicodelia; val tintas = listOf(c.NEGRO, c.PAPEL, c.BERMELLON, c.MAGENTA, c.ULTRAMAR)
        val k = 6f; val ancho = 560; val alto = 380; val pie = Offset(42f, 54f)
        for ((nombre, pose, ei) in posturas()) if ("CAMINAR" !in nombre || "×1.0" in nombre) {
            val px = pixeles(ancho, alto) { scale(k, k, Offset.Zero) { gato(pose, PELAJE_PSICODELIA, EscenaPsicodelia.luzDelGato(momento(DE_TINTA, 23.0), PIE), pie, 1, 1f, 0f, ei.first, ei.second) } }
            val opacos = px.filter { it ushr 24 > 250 }; assertTrue("$nombre: no se dibujó", opacos.size > 4000)
            val planos = opacos.count { p -> tintas.any { q -> abs((p shr 16 and 255) - q.red * 255f) < 3f && abs((p shr 8 and 255) - q.green * 255f) < 3f && abs((p and 255) - q.blue * 255f) < 3f } }
            assertTrue("$nombre: no va en tintas planas (${100 * planos / opacos.size} %)", planos > opacos.size * 0.8)
            for (q in if (pose.giro < -0.25f) listOf(c.BERMELLON, c.NEGRO) else listOf(c.BERMELLON, c.PAPEL, c.NEGRO)) assertTrue("$nombre: le falta una tinta", opacos.count { p -> abs((p shr 16 and 255) - q.red * 255f) < 3f && abs((p shr 8 and 255) - q.green * 255f) < 3f } > opacos.size * 0.02)
        }
    }
}
