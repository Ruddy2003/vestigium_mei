package io.github.ruddy2003.vestigium

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import io.github.ruddy2003.vestigium.ui.escenas.AnimGato
import io.github.ruddy2003.vestigium.ui.escenas.CamCirculo
import io.github.ruddy2003.vestigium.ui.escenas.CirculoArcontes
import io.github.ruddy2003.vestigium.ui.escenas.CirculoArcontes.Cae
import io.github.ruddy2003.vestigium.ui.escenas.CirculoArcontes.Fuera
import io.github.ruddy2003.vestigium.ui.escenas.CirculoArcontes.Hojas
import io.github.ruddy2003.vestigium.ui.escenas.CirculoArcontes.Lampara
import io.github.ruddy2003.vestigium.ui.escenas.CosasCirculo
import io.github.ruddy2003.vestigium.ui.escenas.EscenaArcontes
import io.github.ruddy2003.vestigium.ui.escenas.EscenaArcontes.Cuadro
import io.github.ruddy2003.vestigium.ui.escenas.EscenaArcontes.Lugar
import io.github.ruddy2003.vestigium.ui.escenas.Gatuno
import io.github.ruddy2003.vestigium.ui.escenas.Momento
import io.github.ruddy2003.vestigium.ui.escenas.ObjetosArcontes
import io.github.ruddy2003.vestigium.ui.escenas.ObjetosCirculo
import io.github.ruddy2003.vestigium.ui.escenas.RuedoCirculo
import io.github.ruddy2003.vestigium.ui.escenas.TipoAncla
import io.github.ruddy2003.vestigium.ui.escenas.V3
import io.github.ruddy2003.vestigium.ui.escenas.VistaCirculo
import io.github.ruddy2003.vestigium.ui.escenas.gatoQuieto
import io.github.ruddy2003.vestigium.ui.escenas.lienzo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ALTO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.Estacion
import io.github.ruddy2003.vestigium.vidas.FichaDelDia
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Assume
import org.junit.Test
import java.time.LocalDate

/**
 * El cuarto del círculo de Arcontes (tanda S20): se pinta de 19:00 a 21:00 en las noches de reunión en Magdala, hasta el
 * 3 nov 2030; nunca en Jerusalén, en la huida ni desde la cueva. Cuenta el círculo sin personas (los sitios, las
 * sandalias), las hojas que crecen con el arco `codice`, la lámpara tapada una noche de cada siete, la franja fría que
 * camina, la grieta solo la noche del sello y cada día del cuento; y deja al gato su tramo libre.
 */
class EscenaArcontesCirculoPrueba {
    private fun momento(dia: String, hora: Double = 20.0) = Momento(FichaDelDia.de(dia, "iniciado")!!, hora)
    private fun con(m: Momento, clima: Clima, hora: Double = m.hora) = Momento(m.ficha.copy(clima = clima), hora)
    private fun cadaDia(desde: LocalDate = LocalDate.of(2026, 1, 1), hasta: LocalDate = LocalDate.of(2032, 12, 31), paso: Long = 1L, hacer: (LocalDate, Momento) -> Unit) {
        var d = desde
        while (!d.isAfter(hasta)) { hacer(d, momento(d.toString())); d = d.plusDays(paso) }
    }

    private val CUEVA = LocalDate.of(2030, 11, 4)
    private val HORAS = listOf(18.67, 19.0, 19.34, 19.67, 20.0, 20.34, 20.67, 21.0)

    /** Los días del cuento de Eleazar, con cada vez que caen (fecha y número de día dentro del especial). */
    private val diasDelCuento: Map<String, List<Pair<String, Int>>> by lazy {
        val r = HashMap<String, MutableList<Pair<String, Int>>>()
        cadaDia { d, m -> for (e in m.ficha.especiales) r.getOrPut(e.dia.id) { ArrayList() } += d.toString() to e.numero }
        r
    }

    private fun primerDia(id: String): String = diasDelCuento.getValue(id).first { it.second == 1 }.first

    @Test fun entraALas19YSaleALas21EnLasNochesDeReunion() {
        var noches = 0
        cadaDia { d, m ->
            val reunion = CirculoArcontes.hayReunion(m)
            if (reunion) noches++
            for (h in HORAS) {
                val mh = momento(d.toString(), h)
                val dentro = h >= 19.0 && h < 21.0 && reunion
                assertEquals("$d $h", dentro, CirculoArcontes.toca(mh))
                assertEquals("$d $h", if (dentro) Cuadro.CIRCULO else Cuadro.ORILLA, EscenaArcontes.cuadro(mh))
            }
        }
        // Casi todas las noches de Magdala hay reunión.
        assertTrue("solo $noches noches de reunión", noches > 1000)
        // Las noches que el cuento dice que no hubo reunión, la orilla.
        for (id in CirculoArcontes.SIN_REUNION) for ((dia, _) in diasDelCuento[id].orEmpty()) assertFalse("$id $dia", CirculoArcontes.toca(momento(dia)))
    }

    @Test fun nuncaEnJerusalenNiEnLaHuidaNiDesdeLaCueva() {
        cadaDia { d, m ->
            if (EscenaArcontes.lugar(m) != Lugar.MAGDALA || !d.isBefore(CUEVA)) {
                for (h in HORAS) assertEquals("$d $h", Cuadro.ORILLA, EscenaArcontes.cuadro(momento(d.toString(), h)))
            }
        }
        // El último día del cuarto es el 3 nov 2030 y el primero de la cueva, el 4.
        assertEquals(Cuadro.CIRCULO, EscenaArcontes.cuadro(momento("2030-11-03")))
        assertEquals(Cuadro.ORILLA, EscenaArcontes.cuadro(momento("2030-11-04")))
    }

    @Test fun losSitiosLasSandaliasYQuienFalta() {
        assertEquals(CirculoArcontes.SITIOS, RuedoCirculo.SITIOS.size)
        assertEquals((0 until CirculoArcontes.SITIOS).toList(), RuedoCirculo.SITIOS.map { it.i })
        val vistas = HashSet<Int>()
        cadaDia(hasta = CUEVA) { d, m ->
            if (!CirculoArcontes.hayReunion(m)) return@cadaDia
            val gente = CirculoArcontes.gente(m); vistas += gente
            assertTrue("$d: $gente", gente == 7 || gente == 8)
            assertEquals("$d: un par de sandalias por cada uno", gente, CirculoArcontes.sandalias(m))
            val vacio = CirculoArcontes.sitioVacio(m)
            assertEquals("$d: sitios con gente", gente, RuedoCirculo.SITIOS.count { it.i != vacio })
            assertTrue("$d: el sitio vacío", vacio != CirculoArcontes.NUESTRO && vacio != CirculoArcontes.DE_ISMAEL)
        }
        assertEquals(setOf(7, 8), vistas)
        for (id in listOf("sello_28", "circulo_30")) for ((dia, _) in diasDelCuento.getValue(id)) assertEquals(id, 8, CirculoArcontes.gente(momento(dia)))
        // Las lamparillas de camino, hasta el recado de María.
        assertEquals(3, CirculoArcontes.lamparillasDeCamino(momento("2030-08-19")))
        assertEquals(0, CirculoArcontes.lamparillasDeCamino(momento(primerDia("maria_31"))))
    }

    @Test fun lasHojasLleganConHojas29YCrecenConElCodice() {
        val hojas29 = LocalDate.parse(primerDia("hojas_29"))
        assertEquals(Hojas.EXTENDIDAS, CirculoArcontes.hojas(momento(hojas29.toString())))
        var antes = Hojas.NINGUNA
        val vistas = HashSet<Hojas>()
        cadaDia(desde = LocalDate.of(2027, 1, 1), hasta = CUEVA.minusDays(1)) { d, m ->
            if (EscenaArcontes.hoyEs(m, "hojas_29")) return@cadaDia
            val h = CirculoArcontes.hojas(m); vistas += h
            if (d.isBefore(hojas29)) assertEquals("$d", Hojas.NINGUNA, h)
            else {
                assertTrue("$d: $h", h != Hojas.NINGUNA && h != Hojas.EXTENDIDAS)
                assertTrue("$d: las hojas no menguan ($antes → $h)", h.ordinal >= antes.ordinal)
                antes = h
            }
            assertEquals("$d", CirculoArcontes.hojasSueltas(h) > 0, h != Hojas.NINGUNA)
        }
        assertEquals(setOf(Hojas.NINGUNA, Hojas.POCAS, Hojas.VARIAS, Hojas.FAJO), vistas)
        assertTrue(CirculoArcontes.hojasSueltas(Hojas.POCAS) < CirculoArcontes.hojasSueltas(Hojas.VARIAS))
        // Lee Ismael hasta que se le nublan los ojos; desde entonces, Eleazar.
        val ojos = LocalDate.parse(primerDia("ojos_30"))
        assertFalse(CirculoArcontes.leeEleazar(momento(ojos.minusDays(1).toString())))
        assertTrue(CirculoArcontes.leeEleazar(momento(ojos.toString())))
        assertEquals(RuedoCirculo.TABLA_NUESTRA, RuedoCirculo.tabla(momento(ojos.plusDays(3).toString())))
    }

    @Test fun laLamparaSeTapaUnaNocheDeCadaSiete() {
        var tapadas = 0; var noches = 0
        cadaDia(hasta = CUEVA) { d, m ->
            if (!CirculoArcontes.hayReunion(m)) return@cadaDia
            noches++
            val tapa = CirculoArcontes.nocheDeTapar(m)
            if (tapa) tapadas++
            for (h in HORAS) {
                val mh = momento(d.toString(), h)
                if (!CirculoArcontes.toca(mh) || EscenaArcontes.hoyEs(mh, "dos_ensenanzas_28")) continue
                val tapada = h >= 20.3 && h < 20.6 && tapa
                assertEquals("$d $h", if (tapada) Lampara.TAPADA else Lampara.ENCENDIDA, CirculoArcontes.lampara(mh))
            }
            // Una de cada siete noches seguidas.
            assertEquals("$d", 1, (0L until 7L).count { CirculoArcontes.nocheDeTapar(momento(d.plusDays(it).toString())) })
        }
        assertEquals(1.0 / 7.0, tapadas.toDouble() / noches, 0.02)
        val dos = primerDia("dos_ensenanzas_28")
        assertEquals(Lampara.ENCENDIDA, CirculoArcontes.lampara(momento(dos, 20.34)))
        assertEquals(Lampara.APAGADA, CirculoArcontes.lampara(momento(dos, 20.67)))
    }

    @Test fun laFranjaFriaCaminaYCambiaDeColor() {
        cadaDia(desde = LocalDate.of(2027, 1, 1), hasta = LocalDate.of(2030, 10, 31), paso = 9L) { d, m0 ->
            if (!CirculoArcontes.hayReunion(m0) || CirculoArcontes.llueve(con(m0, Clima.DESPEJADO))) return@cadaDia
            val horas = listOf(19.0, 19.34, 19.67, 20.0, 20.34, 20.67)
            val puntos = horas.map { CirculoArcontes.franja(con(m0, Clima.DESPEJADO, it)) }
            assertEquals("$d: a las 19:00, alta en la pared", Cae.PARED, puntos.first().first)
            assertEquals("$d: a las 20:40, en el suelo", Cae.SUELO, puntos.last().first)
            for (i in 1 until puntos.size) {
                val a = puntos[i - 1].second; val b = puntos[i].second
                val anda = kotlin.math.sqrt((a.x - b.x) * (a.x - b.x) + (a.y - b.y) * (a.y - b.y) + (a.z - b.z) * (a.z - b.z))
                assertTrue("$d ${horas[i]}: la franja no camina ($anda m)", anda > 0.1f)
            }
            assertEquals("$d", Fuera.COBRE, CirculoArcontes.fuera(con(m0, Clima.DESPEJADO, 19.0)))
            assertEquals("$d", Fuera.AZUL, CirculoArcontes.fuera(con(m0, Clima.DESPEJADO, 20.0)))
            val noche = CirculoArcontes.fuera(con(m0, Clima.DESPEJADO, 20.67))
            assertTrue("$d: $noche", noche == Fuera.PLATA || noche == Fuera.ESTRELLAS)
            assertEquals("$d", Fuera.GRIS, CirculoArcontes.fuera(con(m0, Clima.LLUVIA, 20.0)))
        }
        // Con luna llena, plata; sin luna, estrellas.
        val fases = HashSet<Fuera>()
        cadaDia(desde = LocalDate.of(2027, 1, 1), hasta = LocalDate.of(2027, 12, 31)) { _, m ->
            if (CirculoArcontes.hayReunion(m) && !CirculoArcontes.llueve(con(m, Clima.DESPEJADO))) fases += CirculoArcontes.fuera(con(m, Clima.DESPEJADO, 20.67))
        }
        assertEquals(setOf(Fuera.PLATA, Fuera.ESTRELLAS), fases)
    }

    @Test fun laGrietaSoloLaNocheDelSello() {
        var vistas = 0
        cadaDia { d, m ->
            for (h in listOf(19.0, 20.0, 20.67)) {
                val mh = momento(d.toString(), h)
                val sello = EscenaArcontes.hoyEs(mh, "sello_28")
                assertEquals("$d $h", sello, CirculoArcontes.grieta(mh))
                if (sello) { assertTrue("$d $h: la noche del sello es en el cuarto", CirculoArcontes.toca(mh)); vistas++ }
            }
        }
        assertTrue(vistas > 0)
    }

    @Test fun cadaDiaDelCuentoCambiaAlgo() {
        for ((id, senal) in CirculoArcontes.SENAL_DE) {
            val veces = diasDelCuento[id].orEmpty().filter { it.second == 1 }
            assertTrue("$id no está en el calendario", veces.isNotEmpty())
            for ((dia, _) in veces) {
                val h = CirculoArcontes.horaDe(senal)
                val m = momento(dia, h)
                assertTrue("$id $dia: no es en el cuarto", CirculoArcontes.toca(m))
                assertTrue("$id $dia $h: no se ve $senal", senal in CirculoArcontes.senales(m))
                val otro = momento(LocalDate.parse(dia).minusDays(20).toString(), h)
                if (otro.ficha.especiales.isEmpty()) assertNotEquals("$id $dia: igual que un día cualquiera", CirculoArcontes.huella(otro), CirculoArcontes.huella(m))
            }
        }
        // Lo que se ve por la rendija: Janucá con sus luces, Sucot con la cabaña, la higuera por el mes.
        assertTrue(CirculoArcontes.januca(momento(primerDia("januca_29"))) > 0)
        assertTrue(CirculoArcontes.cabana(momento(primerDia("sucot_30"))))
        assertEquals(CirculoArcontes.Higuera.PELADA, CirculoArcontes.higuera(momento("2028-01-10")))
        assertEquals(CirculoArcontes.Higuera.HIGOS, CirculoArcontes.higuera(momento("2028-08-20")))
    }

    @Test fun elTiempoSeVeDesdeDentro() {
        val m = momento("2027-05-05")
        assertTrue(CirculoArcontes.gotera(con(m, Clima.LLUVIA)) && CirculoArcontes.mantosMojados(con(m, Clima.TORMENTA)))
        assertFalse(CirculoArcontes.gotera(con(m, Clima.DESPEJADO)))
        assertTrue(CirculoArcontes.acuesta(con(m, Clima.VIENTO)) < 0f)
        assertEquals(0f, CirculoArcontes.acuesta(con(m, Clima.DESPEJADO)), 0f)
        assertTrue(CirculoArcontes.brasero(Momento(m.ficha.copy(estacion = Estacion.INVIERNO), 20.0)))
        assertTrue(CirculoArcontes.trapoCorto(Momento(m.ficha.copy(estacion = Estacion.VERANO), 20.0)))
    }

    @Test fun elGatoTieneSuTramoLibreYSusSitios() {
        fun valido(c: Color) = c.red in 0f..1f && c.green in 0f..1f && c.blue in 0f..1f && c.alpha == 1f
        val talla = EscenaArcontes.tallaDelGato; val medio = Gatuno.MEDIO_LARGO * talla
        cadaDia(hasta = CUEVA, paso = 7L) { d, _ ->
            for (h in listOf(19.0, 19.34, 20.0, 20.34, 20.67)) {
                val m = momento(d.toString(), h)
                if (!CirculoArcontes.toca(m)) continue
                val anclas = EscenaArcontes.anclas(m)
                val suelo = anclas.single { it.tipo == TipoAncla.SUELO }
                assertTrue("$d $h: el tramo libre es corto", suelo.hasta - suelo.x >= 110f && suelo.hasta - suelo.x >= 2 * medio + 30f)
                assertTrue("$d $h: el gato no cabe", suelo.y - Gatuno.ALTO * talla > 150f && suelo.y <= 285f)
                assertTrue("$d $h: algo plantado en el tramo del gato", EscenaArcontes.estorbos(m).isEmpty())
                for (t in listOf(TipoAncla.MIRADOR, TipoAncla.OBJETO, TipoAncla.ABRIGO)) assertEquals("$d $h $t", 1, anclas.count { it.tipo == t })
                for (a in anclas) {
                    assertTrue("$d $h ${a.tipo}", a.x in 0f..ANCHO && a.y in 0f..ALTO)
                    if (a.tipo == TipoAncla.OBJETO || a.tipo == TipoAncla.ABRIGO) assertTrue("$d $h ${a.tipo}", a.x in suelo.x..suelo.hasta)
                }
                assertEquals(AnimGato.SENTADO, gatoQuieto(suelo, anclas, talla, EscenaArcontes.estorbos(m)).anim)
                for (x in listOf(suelo.x, (suelo.x + suelo.hasta) / 2f, suelo.hasta)) {
                    val luz = EscenaArcontes.luzDelGato(m, Offset(x, suelo.y))
                    for (c in listOf(Color(0xFF8C9FAE), Color.White, Color.Black, Color(0xFFC9A24A))) assertTrue("$d $h: un color del gato", valido(luz.tono(c)))
                    assertTrue("$d $h: la luz del gato", luz.rayo.fuerza in 0f..1f && luz.rayo.contraste in 0f..1f && luz.noche in 0f..1f)
                }
            }
        }
    }

    @Test fun losObjetosDelDiaTienenSuSitioYDejanElMirador() {
        val m = momento("2027-05-05")
        val mirador = CosasCirculo.MIRADOR
        for (o in ObjetosArcontes.TODOS) {
            val mo = Momento(m.ficha.copy(objeto = o), 20.0)
            assertEquals(o, o !in ObjetosCirculo.YA_EN_EL_CUARTO, ObjetosCirculo.sale(mo))
            val objeto = EscenaArcontes.anclas(mo).single { it.tipo == TipoAncla.OBJETO }
            assertEquals(o, if (o in ObjetosArcontes.GRANDES) 322f else ObjetosCirculo.xChico(mo), objeto.x, 0f)
            if (o !in ObjetosArcontes.GRANDES) continue
            // El grande pisa fuera del ruedo, entre los sitios de detrás y el 6, y a la izquierda del mirador del gato.
            val s = ObjetosCirculo.sitio(o)
            val pie = CamCirculo.p(s.pie)
            assertTrue(o, pie.x < mirador.x - 25f && pie.y > mirador.y + 30f && pie.x in 0f..ANCHO)
            assertTrue(o, ObjetosCirculo.hondo(mo) in CamCirculo.hondo(RuedoCirculo.SITIOS[6].centro)..CamCirculo.hondo(RuedoCirculo.SITIOS[3].centro))
            val luz = ObjetosCirculo.luz(VistaCirculo(mo), s.pie + V3(0f, 0.3f, 0f))
            assertTrue(o, luz.lumbreDesde < 0f && luz.p.calida in 0.2f..1f && luz.luna in 0f..1f)
            // Su sombra va con las de la lámpara (la red, casi transparente, no tiene).
            assertEquals(o, if (o == "red") 0 else 1, ObjetosCirculo.contornos(VistaCirculo(mo)).size)
        }
        // A las 19:00 el trapo es de cobre: sin luz fría en los objetos; desde la hora azul, sí.
        val chico = Momento(m.ficha.copy(objeto = "cuchillo", clima = Clima.DESPEJADO), 19.0)
        assertEquals(0f, ObjetosCirculo.luz(VistaCirculo(chico), ObjetosCirculo.SOPORTE).luna, 0f)
        assertTrue(ObjetosCirculo.luz(VistaCirculo(Momento(chico.ficha, 20.67)), ObjetosCirculo.SOPORTE).luna > 0f)
        // El día de la lámpara y el del cesto no se pinta otro: son los del cuarto.
        for (o in listOf("lampara", "cesto")) assertFalse(o, ObjetosCirculo.sale(Momento(m.ficha.copy(objeto = o), 20.0)))
        // Desde que hay hojas en el cuarto, el objeto «hojas» ya está.
        val conHojas = momento(LocalDate.parse(primerDia("hojas_29")).plusDays(5).toString())
        assertFalse(ObjetosCirculo.sale(Momento(conHojas.ficha.copy(objeto = "hojas"), 20.0)))
    }

    @Test fun elMismoMomentoDaLoMismo() {
        for (dia in listOf("2027-05-05", "2028-12-21", "2029-07-10", "2030-10-20")) for (h in listOf(19.0, 20.0, 20.67)) {
            assertEquals(CirculoArcontes.huella(momento(dia, h)), CirculoArcontes.huella(momento(dia, h)))
        }
    }

    private val sePuedeDibujar: Boolean by lazy { runCatching { ImageBitmap(1, 1) }.isSuccess }

    /** El cuarto se dibuja entero (lo quieto y lo vivo) a cada hora, con cada tiempo, cada estación y cada día del cuento. */
    @Test fun elCuartoSeDibujaACadaHoraConCadaTiempoYCadaDia() {
        Assume.assumeTrue("esta JVM no tiene con qué dibujar (se dibuja en el arnés)", sePuedeDibujar)
        val ancho = 190; val alto = (ancho * ALTO / ANCHO).toInt()
        val lienzoImg = Canvas(ImageBitmap(ancho, alto))
        fun dibuja(m: Momento) = CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, lienzoImg, Size(ancho.toFloat(), alto.toFloat())) {
            lienzo { with(EscenaArcontes) { quieta(m) } }
            lienzo { with(EscenaArcontes) { viva(m, 3.7f) } }
        }
        val delCuento = CirculoArcontes.SENAL_DE.keys.mapNotNull { diasDelCuento[it]?.firstOrNull()?.first }
        val dias = (listOf("2027-05-05", "2027-01-15", "2028-07-20", "2029-10-20", "2030-02-20", "2030-06-10", "2030-10-25") + delCuento).distinct()
        var dibujados = 0
        for (dia in dias) for (h in listOf(19.0, 19.34, 20.0, 20.34, 20.67)) {
            val base = momento(dia, h)
            if (!CirculoArcontes.toca(base)) continue
            dibuja(base); dibujados++
            if (h == 20.0) {
                for (clima in Clima.entries) dibuja(con(base, clima, h))
                for (e in Estacion.entries) dibuja(Momento(base.ficha.copy(estacion = e), h))
                for (o in ObjetosArcontes.TODOS) dibuja(Momento(base.ficha.copy(objeto = o), h))
            }
        }
        assertTrue("casi nada dibujado: $dibujados", dibujados >= 5 * (dias.size - 2))
    }
}
