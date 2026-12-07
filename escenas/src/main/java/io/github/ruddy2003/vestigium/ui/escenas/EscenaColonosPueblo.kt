package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.EscenaColonos.Senal
import io.github.ruddy2003.vestigium.ui.escenas.PiezasColonos.lamina
import io.github.ruddy2003.vestigium.ui.escenas.PiezasColonos.lerpO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ALTO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.humo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.resplandor
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Clima
import kotlin.math.sqrt

/**
 * Las casas de El Remanso, «unas casas de láminas alrededor de una plaza de tierra», que bajan del altillo hacia el muro
 * en tres filas, cada una con su orientación, su lámina y sus remiendos (`docs/diseno/ESCENAS.md`, regla 5 y los fallos
 * de `s14`: nada de cajas grises iguales). Desde el escalón de Ruth se ven sus caras del sur y del oeste y, porque el
 * pueblo baja, **sus techos desde arriba**: el oficio del pueblo se lee en los techos (las piedras que sujetan la lámina,
 * los paños de otro color, la chimenea de lata). Las casas, de lo lejano a lo cercano:
 *
 * - **la casa común**, la más grande, con su techo remendado y la escalera apoyada, junto al muro del norte;
 * - **la casa de la radio**, la única con ventana de cristal (brilla con el sol bajo; encendida de noche), con el cuarto
 *   del generador detrás (su tubo, que humea negro cuando anda) y **la antena**, lo más alto del pueblo;
 * - **la de las láminas azules**, donde nace Elías;
 * - **la de Gabino**, al lado de la de Ruth, con la puerta atada con alambre desde `vuelve_molinos`;
 * - una del norte y, desde `llegan_nuevos`, **la nueva**, de lámina clara, junto al muro del este.
 *
 * El suelo del pueblo ([suelo]) también va aquí: la tierra pisada con la plaza gastada, las rodadas hacia el portón, las
 * matas al pie de las paredes, y lo que le hace el tiempo (el barro rojo y los charcos, la nieve con sus pisadas, el granizo).
 */
internal object PuebloColonos {
    private val C = ColorColonos

    internal enum class Cual { GABINO, AZUL, RADIO, GENERADOR, COMUN, NORTE, NUEVA }

    /**
     * Una casa: su [caja]; el color de su lámina ([propio]) y en cuántos paños ([paneles]); dónde va la [puerta] y la
     * [ventana] a lo ancho de su cara del sur (en metros desde el centro); y la [chimenea] (x, z en sus ejes) o ninguna.
     */
    internal class Casa(val cual: Cual, val caja: Caja, val propio: Color, val paneles: Int, val puerta: Float, val ventana: Float?, val chimenea: Offset?)

    // Con los ejes del pueblo: un puñado apretado a la izquierda de la plaza, en tres filas que bajan hacia el muro del
    // norte (la de Gabino y la de la radio, cerca; la azul y el cuarto del generador; la común, la más grande, y la del
    // norte, al fondo), y la nueva contra el muro del este.
    val GABINO = Caja.enElPueblo(3.9f, 10.3f, 4.0f, 3.2f, 2.3f, 8f, 0.35f)
    val RADIO = Caja.enElPueblo(9.2f, 10.8f, 4.0f, 3.4f, 2.6f, 3f)
    val AZUL = Caja.enElPueblo(5.6f, 14.6f, 4.2f, 3.2f, 2.4f, -6f)
    val GENERADOR = Caja.enElPueblo(11.6f, 13.9f, 2.4f, 2.0f, 2.0f, 3f, 0.25f)
    val COMUN = Caja.enElPueblo(7.4f, 21.0f, 7.2f, 4.6f, 3.3f, 2f, 0.5f)
    val NORTE = Caja.enElPueblo(12.5f, 20.0f, 2.8f, 2.6f, 2.2f, -4f)
    val NUEVA = Caja.enElPueblo(12.6f, 16.7f, 3.0f, 2.6f, 2.2f, -90f, 0.3f)

    private val CASAS: List<Casa> = listOf(
        Casa(Cual.COMUN, COMUN, C.LAMINA, 6, -1.7f, 1.5f, Offset(2.4f, 0.9f)),
        Casa(Cual.NORTE, NORTE, lerp(C.LAMINA, C.OXIDO, 0.28f), 3, 0.7f, -0.9f, Offset(-0.9f, 0.5f)),
        Casa(Cual.GENERADOR, GENERADOR, C.LAMINA_OSC, 2, 0.5f, null, null),
        Casa(Cual.RADIO, RADIO, lerp(C.LAMINA, C.TABLA, 0.25f), 3, 1.1f, -0.7f, null),
        Casa(Cual.NUEVA, NUEVA, lerp(C.LAMINA, C.CAL, 0.4f), 2, 0.4f, null, Offset(0.8f, 0.5f)),
        Casa(Cual.AZUL, AZUL, C.AZUL, 4, -0.9f, 1.0f, Offset(1.3f, 0.6f)),
        Casa(Cual.GABINO, GABINO, lerp(C.LAMINA, C.TABLA, 0.35f), 3, 0.6f, -0.9f, Offset(-1.0f, 0.7f)),
    ).sortedByDescending { it.caja.hondo }

    /** Las casas de hoy (la nueva, desde `llegan_nuevos`). */
    fun hoy(m: Momento): List<Casa> = CASAS.filter { it.cual != Cual.NUEVA || EscenaColonos.casaNueva(m) }

    /** Las cajas que echan sombra en el suelo (en el encierro, ninguna: son lomas de nieve). */
    fun cajas(v: VistaColonos): List<Caja> = if (v.encierro) emptyList() else hoy(v.m).map { it.caja }

    // ---------------------------------------------------------------- Siluetas para la luz

    private val SUELO_DENTRO: Path by lazy {
        val pie = SitioColonos.PIE_DEL_MURO
        poligono(pie + listOf(Offset(pie.last().x + 40f, ALTO + 10f), Offset(pie.first().x - 40f, ALTO + 10f)))
    }

    /** El suelo de dentro del muro, en el lienzo (para recortar las sombras arrojadas). */
    fun sueloDentro(): Path = SUELO_DENTRO

    /** El poste de la campana, como forma (la sombra de la tarde sube por él). */
    fun siluetaDelPoste(): Path {
        val p = SitioColonos.POSTE; val g = SitioColonos.suelo(p.x, p.z); val kk = SitioColonos.k(p.x, p.z)
        fun q(alto: Float, de: Float = 0f) = SitioColonos.p(p.x - de * 0.47f, g + alto, p.z + de * 0.2f)
        // Justo lo que pinta [PlazaColonos.poste]: el tronco, el brazo con su tornapunta y la bombona colgada. Una forma más
        // ancha que el palo oscurece (o dora) el cielo de al lado y se lee como una columna.
        val arriba = SitioColonos.POSTE_ALTO
        val brazo = q(arriba - 0.35f, 1.1f); val w = 0.17f * kk; val fondo = brazo.y + 0.97f * kk
        val bombona = poligono(Offset(brazo.x - w, brazo.y), Offset(brazo.x + w, brazo.y), Offset(brazo.x + w, fondo), Offset(brazo.x - w, fondo))
        return union(listOf(
            PiezasColonos.palo(SitioColonos.s(p.x, p.z), SitioColonos.PUNTA_POSTE, 0.1f * kk + 0.25f),
            PiezasColonos.palo(q(arriba - 0.35f), brazo, 0.06f * kk + 0.25f),
            PiezasColonos.palo(q(arriba - 1f), lerpO(q(arriba - 0.35f), brazo, 0.6f), 0.04f * kk + 0.25f),
            bombona,
        ))
    }

    /** La antena de la casa de la radio, como forma: el mástil (sus dos largueros) y lo de arriba, como lo pinta [antena]. */
    fun siluetaDeLaAntena(): Path {
        val a = SitioColonos.ANTENA; val g = SitioColonos.suelo(a.x, a.z); val alto = SitioColonos.ANTENA_ALTO
        fun q(y: Float, d: Float = 0f) = SitioColonos.p(a.x + d * 0.47f, g + y, a.z - d * 0.88f)
        val abajo = kotlin.math.abs(q(0f, 0.2f).x - q(0f, -0.2f).x) / 2f + 0.4f
        val arriba = kotlin.math.abs(q(alto, 0.06f).x - q(alto, -0.06f).x) / 2f + 0.4f
        val pie = q(0f); val punta = q(alto)
        val formas = buildList {
            add(poligono(pie + Offset(-abajo, 0f), pie + Offset(abajo, 0f), punta + Offset(arriba, 0f), punta + Offset(-arriba, 0f)))
            for (lado in listOf(-1f, 1f)) add(PiezasColonos.palo(q(alto - 0.35f), q(alto + 0.7f, lado * 1.05f), 0.35f))
            add(PiezasColonos.palo(q(alto - 1.4f, -0.15f), q(alto - 1.4f, 1.7f), 0.35f))
            for (d in listOf(0.3f, 0.75f, 1.2f, 1.62f)) add(PiezasColonos.palo(q(alto - 1.68f, d), q(alto - 1.12f, d), 0.3f))
        }
        return union(formas)
    }

    /** La boca de la chimenea de [c] en el lienzo. */
    private fun boca(c: Casa): Offset? = c.chimenea?.let { q -> c.caja.p(q.x, c.caja.techo(q.y) + 0.85f, q.y) }

    /** Las bocas de las chimeneas que humean hoy (la de Gabino, no, desde que la casa se queda vacía). */
    fun chimeneas(v: VistaColonos): List<Offset> = hoy(v.m).filter { it.cual != Cual.GABINO || !EscenaColonos.casaDeGabinoVacia(v.m) }.mapNotNull { boca(it) }.filter { it.x > TRAS_LA_ESQUINA }

    /** Lo que queda a la izquierda de esta x del lienzo, detrás de la pared de Ruth, no se ve (ni su humo). */
    private const val TRAS_LA_ESQUINA = 92f

    /** La boca del tubo del generador. */
    private val TUBO: Offset get() = GENERADOR.p(0.7f, GENERADOR.techo(0.3f) + 1.35f, 0.3f)

    // ---------------------------------------------------------------- El suelo

    /** El color de la tierra de hoy: pisada y parda; con lluvia, barro rojo; en invierno, más gris; con polvo, más clara. */
    private fun tierra(v: VistaColonos): Color {
        val mes = v.m.ficha.dia.substring(5, 7).toInt()
        // Roja, contra el llano verde amarillo (en invierno, gris de helada).
        val base = if (mes in listOf(12, 1, 2)) lerp(C.TIERRA, C.PIEDRA, 0.25f) else lerp(C.TIERRA, C.LADRILLO, 0.2f + 0.2f * v.mediodia)
        return when (v.clima) {
            Clima.LLUVIA, Clima.TORMENTA -> lerp(lerp(base, C.BARRO, 0.55f), C.NEGRA, 0.2f)
            Clima.POLVO -> lerp(base, C.ESPIGA, 0.2f)
            Clima.NIEBLA, Clima.NUBES, Clima.NIEVE -> lerp(base, C.NEGRA, 0.06f)
            Clima.DESPEJADO, Clima.VIENTO, Clima.SIN_CLIMA -> base
        }
    }

    /**
     * La tierra del pueblo, de la raya del muro para abajo: el color con la luz de arriba (las sombras las pone su capa),
     * la plaza más clara por gastada, las rodadas del portón, las matas, las piedras; y lo de hoy (el barro, los charcos, la
     * nieve con sus pisadas, el granizo). Lo cercano lo repinta la esquina de Ruth.
     */
    fun DrawScope.suelo(v: VistaColonos) {
        val forma = sueloDentro()
        val arriba = v.luzDe(V3(0f, 1f, 0f)); val c = tierra(v)
        drawPath(forma, Brush.verticalGradient(listOf(v.p.por(c, arriba, 0.14f), v.p.por(c, arriba, 0.05f), v.p.por(lerp(c, C.NEGRA, 0.08f), arriba, 0f)), startY = 135f, endY = ALTO))
        // A mediodía, la tierra al sol se enciende roja (no se lava): un velo que tiñe, antes del claro de la plaza.
        if (v.mediodia > 0.02f && v.nieve < 0.3f) drawPath(forma, Color(0xFFE89A6E).copy(alpha = 0.42f * v.mediodia), blendMode = androidx.compose.ui.graphics.BlendMode.Multiply)
        clipPath(forma) {
            plazaGastada(v, c, arriba)
            if (v.nieve < 0.7f) with(TierraColonos) { materia(v, c, arriba) }
            if (v.nieve < 0.7f) matasYPiedras(v, arriba)
            if (v.clima == Clima.LLUVIA || v.clima == Clima.TORMENTA) charcos(v)
            if (v.nieve > 0.03f) nieve(v)
            if (Senal.GRANIZO_EN_EL_SUELO in v.senales) granizo(v)
        }
    }

    /** Un punto del suelo en el lienzo. */
    private fun g(e: Float, n: Float) = SitioColonos.s(e, n)

    /** Un óvalo del suelo (en el mundo, centro y radios en metros) como forma del lienzo. */
    private fun ovalo(e: Float, n: Float, re: Float, rn: Float, az: Azar? = null): Path =
        poligono((0 until 20).map { i -> val a = i / 20f * 6.2832f; val k = 1f + (az?.entre(-0.12f, 0.12f) ?: 0f); g(e + re * k * kotlin.math.cos(a), n + rn * k * kotlin.math.sin(a)) })

    /** Una banda del suelo a lo largo de [eje] (puntos del mundo), de [ancho] metros. */
    private fun banda(eje: List<Offset>, ancho: Float): Path {
        val izq = ArrayList<Offset>(); val der = ArrayList<Offset>()
        for (i in eje.indices) {
            val a = eje[maxOf(0, i - 1)]; val b = eje[minOf(eje.size - 1, i + 1)]
            val d = b - a; val l = d.getDistance().coerceAtLeast(0.01f); val nrm = Offset(-d.y / l, d.x / l) * (ancho / 2f)
            izq += g(eje[i].x + nrm.x, eje[i].y + nrm.y); der += g(eje[i].x - nrm.x, eje[i].y - nrm.y)
        }
        return poligono(izq + der.reversed())
    }

    /** Los caminos (en el mundo): de la fogata al portón, rodeando la casa de la radio; del escalón de Ruth a la fogata; a la puerta de la milpa. */
    val PORTON_CAMINO = listOf(Offset(8.2f, 2.8f), Offset(11.6f, 4.1f), Offset(14.8f, 5.7f), Offset(17.8f, 7.0f))
    val CAMINO_RUTH = listOf(Offset(2.4f, 1.6f), Offset(4.0f, 2.0f), Offset(5.6f, 2.2f), Offset(6.7f, 2.3f))
    private val CAMINO_MILPA = listOf(Offset(7.4f, 1.9f), Offset(8.0f, 1.1f), Offset(8.4f, 0.5f))

    private fun DrawScope.plazaGastada(v: VistaColonos, c: Color, arriba: Float) {
        val az = SitioColonos.fijo("plaza")
        val clara = v.p.por(lerp(c, C.CAL, 0.12f), arriba, 0.05f)
        val f = SitioColonos.FOGATA
        drawPath(ovalo(f.x + 0.4f, f.z + 0.5f, 3.6f, 2.2f, az), clara.copy(alpha = 0.45f))
        drawPath(ovalo(f.x + 0.1f, f.z + 0.3f, 2.4f, 1.5f, az), clara.copy(alpha = 0.35f))
        drawPath(banda(CAMINO_RUTH, 1.3f), clara.copy(alpha = 0.4f))
        drawPath(banda(CAMINO_MILPA, 0.9f), clara.copy(alpha = 0.3f))
        drawPath(banda(PORTON_CAMINO, 2.4f), clara.copy(alpha = 0.35f))
        // El claro de la plaza, el centro del cuadro de día: la tierra más lisa y clara, que devuelve la luz; en capas que se
        // abren desde la fogata, para que no tenga borde. Nublado, menos; de noche lo alumbra la fogata.
        val dia = ((0.35f + 0.65f * v.r.fuerza) * (1f - v.noche)).coerceIn(0f, 1f)
        if (dia > 0.05f && v.nieve < 0.5f) {
            val luz = v.p.por(lerp(c, C.CAL, 0.5f), arriba, 0.12f)
            for (i in 0 until 4) { val r = 1.6f - 0.3f * i; drawPath(ovalo(f.x + 0.7f, f.z + 0.5f, 3.4f * r, 2.3f * r, az), luz.copy(alpha = (0.18f + 0.06f * v.mediodia) * dia)) }
        }
        // La ceniza de la fogata, que el viento esparce.
        drawPath(ovalo(SitioColonos.FOGATA.x, SitioColonos.FOGATA.z, 1.6f, 1.2f, az), v.p.por(lerp(C.PIEDRA, C.NEGRA, 0.4f), arriba, 0.05f).copy(alpha = 0.3f))
    }

    /** Las matas al pie de las paredes y del muro, y las piedras sueltas de la tierra pisada. */
    private fun DrawScope.matasYPiedras(v: VistaColonos, arriba: Float) {
        val mes = v.m.ficha.dia.substring(5, 7).toInt()
        val verde = if (mes in 5..9) lerp(C.HIERBA, C.MAIZ, 0.3f) else lerp(C.HIERBA, C.ESPIGA, 0.45f)
        val az = SitioColonos.fijo("matas")
        // Al pie de cada casa y del muro: matitas en rayas cortas, que salen donde no se pisa.
        val pies = hoy(v.m).flatMap { c -> c.caja.paredes().map { it.second[3] to it.second[2] } } +
            SitioColonos.PIE_DEL_MURO.zipWithNext()
        for ((a, b) in pies) {
            val cuantas = ((b - a).getDistance() / 3f).toInt().coerceIn(1, 12)
            repeat(cuantas) {
                val q = lerpO(a, b, az.real()) + Offset(0f, az.entre(0f, 1.6f)); val alto = az.entre(1.2f, 2.6f) * (q.y / 160f)
                for (k in -1..1) drawLine(v.p.por(verde, 0.3f * k + arriba * 0.4f, 0.08f), q, q + Offset(k * alto * 0.45f, -alto), 0.45f)
            }
        }
        // Las piedras sueltas.
        repeat(46) {
            val w = SitioColonos.mundo(az.entre(2f, 14f), az.entre(0f, 28f)); val e = w.x; val n = w.y; val q = g(e, n); val k = SitioColonos.k(e, n)
            val r = az.entre(0.04f, 0.11f) * k
            if (!SitioColonos.dentro(e, n, 0.2f)) return@repeat
            drawOval(v.p.por(C.PIEDRA, -0.4f, 0.06f).copy(alpha = 0.7f), q + Offset(-r, -r * 0.2f), androidx.compose.ui.geometry.Size(r * 2f, r * 0.8f))
            drawOval(v.p.por(C.PIEDRA, 0.6f, 0.06f), q + Offset(-r * 0.8f, -r * 0.6f), androidx.compose.ui.geometry.Size(r * 1.4f, r * 0.6f))
        }
    }

    /** Los charcos con lluvia: espejos del cielo en lo bajo de la plaza y de las rodadas, con su orilla de barro rojo. */
    private fun DrawScope.charcos(v: VistaColonos) {
        val az = SitioColonos.fijo("charcos")
        val cielo = lerp(v.l.medio, v.l.alto, 0.35f)
        for ((e, n) in listOf(12.6f to 4.6f, 5.2f to 3.2f, 15.6f to 6.1f, 9.0f to 3.3f, 18.0f to 8.0f, 4.4f to 1.9f)) {
            val re = az.entre(0.6f, 1.3f)
            drawPath(ovalo(e, n, re * 1.15f, re * 0.75f, az), lerp(C.BARRO, C.NEGRA, 0.35f).copy(alpha = 0.6f))
            drawPath(ovalo(e, n, re, re * 0.6f, az), lerp(cielo, Color.White, 0.08f).copy(alpha = 0.85f))
        }
    }

    /** La nieve en el suelo: cubre según [VistaColonos.nieve], con las pisadas pardas de las puertas a la plaza y el azul al pie de las paredes. */
    private fun DrawScope.nieve(v: VistaColonos) {
        val k = v.nieve; val arriba = v.luzDe(V3(0f, 1f, 0f))
        val blanca = v.p.por(C.NIEVE, arriba, 0.05f); val azul = v.p.por(C.NIEVE_SOMBRA, -0.3f, 0.05f)
        drawRect(Brush.verticalGradient(listOf(lerp(blanca, azul, 0.25f), blanca), startY = 135f, endY = ALTO), androidx.compose.ui.geometry.Offset(0f, 100f), androidx.compose.ui.geometry.Size(ANCHO, ALTO), alpha = (0.35f + 0.65f * k).coerceIn(0f, 1f))
        // Las pisadas: por donde se anda, la nieve se ensucia (menos con nieve fresca).
        val pisada = v.p.por(lerp(C.TIERRA, C.NIEVE_SOMBRA, 0.55f), arriba, 0.05f).copy(alpha = (0.75f - 0.35f * k).coerceIn(0.2f, 0.7f))
        drawPath(banda(CAMINO_RUTH, 0.8f), pisada)
        drawPath(banda(PORTON_CAMINO, 1.4f), pisada)
        for (c in hoy(v.m)) drawPath(banda(listOf(c.caja.en(c.puerta, -c.caja.fondo / 2f - 0.3f).let { Offset(it.first, it.second) }, Offset(7.6f, 2.9f)), 0.6f), pisada.copy(alpha = pisada.alpha * 0.7f))
        // Al pie de las paredes, la nieve amontonada en azul.
        for (c in hoy(v.m)) for ((_, q) in c.caja.paredes()) drawLine(azul.copy(alpha = 0.55f), q[3] + Offset(0f, 1f), q[2] + Offset(0f, 1f), (0.25f * c.caja.k).coerceIn(1.5f, 4f))
    }

    /** El granizo de 2028: bolitas blancas por toda la tierra, más juntas donde rebotan. */
    private fun DrawScope.granizo(v: VistaColonos) {
        val az = v.m.azar("granizo"); val c = v.p.por(C.NIEVE, 0.5f, 0.05f)
        repeat(260) {
            val e = az.entre(2f, 27f); val n = az.entre(-6f, 26f); val q = g(e, n)
            drawCircle(c.copy(alpha = 0.85f), (0.035f * SitioColonos.k(e, n)).coerceIn(0.35f, 1.4f), q)
        }
    }

    // ---------------------------------------------------------------- Las casas

    /** Todas las casas, de la lejana a la cercana, cada una con lo suyo (la antena, el tubo, la escalera). */
    fun DrawScope.casas(v: VistaColonos) {
        for (c in hoy(v.m)) {
            casa(v, c)
            when (c.cual) {
                Cual.RADIO -> antena(v)
                Cual.GENERADOR -> tubo(v)
                Cual.COMUN -> escalera(v)
                Cual.AZUL -> if (Senal.MANTA_EN_LA_CASA_AZUL in v.senales) mantaAzul(v)
                Cual.GABINO, Cual.NORTE, Cual.NUEVA -> Unit
            }
        }
    }

    fun DrawScope.casa(v: VistaColonos, c: Casa) {
        val q = c.caja; val az = SitioColonos.fijo("casa", c.cual.name); val k = q.k; val lejos = q.lejos
        val paredes = q.paredes()
        // El contacto con el suelo, oscuro también sin sol.
        for ((_, cuatro) in paredes) drawLine(Color.Black.copy(alpha = 0.28f), cuatro[3] + Offset(0f, 0.5f), cuatro[2] + Offset(0f, 0.5f), (0.2f * k).coerceIn(1f, 3.2f))
        for ((n, cuatro) in paredes) {
            val pinta = v.pintaLejos(n, lerpO(cuatro[3], cuatro[2], 0.5f), lejos)
            lamina(cuatro, pinta, k, az, c.paneles, c.propio)
            // La sombra del alero: una franja bajo el borde de arriba, si a la cara le da el sol.
            if (v.luzDe(n) > 0f && v.r.fuerza > 0.1f) {
                val franja = (0.12f + 0.25f * (v.l.solAltura).coerceIn(0f, 1f))
                // A mediodía, honda: el sol de arriba la hace corta y oscura.
                drawPath(poligono(cuatro[0], cuatro[1], lerpO(cuatro[1], cuatro[2], franja), lerpO(cuatro[0], cuatro[3], franja)), lerp(v.r.color, C.SOMBRA, 0.4f + 0.3f * v.mediodia).copy(alpha = ((0.35f + 0.3f * v.mediodia) * v.r.fuerza).coerceAtMost(0.75f)))
            }
        }
        puertaYVentana(v, c)
        techo(v, c, az)
    }

    /** La normal del techo de un agua de [q] en el mundo. */
    private fun normalDelTecho(q: Caja): V3 { val l = sqrt(q.fondo * q.fondo + q.caida * q.caida); return q.normal(0f, q.fondo / l, -q.caida / l) }

    /** El techo: la lámina vista desde arriba, con sus paños, las piedras que la sujetan, el filo del alero y, con nieve, su manto. */
    private fun DrawScope.techo(v: VistaColonos, c: Casa, az: Azar) {
        val q = c.caja; val t = q.cubierta(0.28f); val n = normalDelTecho(q)
        val pinta = v.pintaLejos(n, q.p(0f, q.techo(0f), 0f), q.lejos)
        val cuatro = listOf(t[3], t[2], t[1], t[0])
        // El cielo se refleja en la lámina del techo (gris azulado de día, plata con la luna).
        lamina(cuatro, { col -> lerp(pinta(col), v.l.alto, 0.12f * (1f - v.l.noche * 0.5f)) }, q.k * 0.6f, az, c.paneles + 1, lerp(c.propio, C.LAMINA, if (c.cual == Cual.AZUL) 0.55f else 0f))
        // Con luna, la lámina brilla: un velo de plata y el lomo de cada onda encendido, del caballete al alero.
        if (v.luna > 0.1f && v.nieve < 0.15f) {
            drawPath(poligono(cuatro), C.LUNA.copy(alpha = 0.1f * v.luna), blendMode = androidx.compose.ui.graphics.BlendMode.Plus)
            // Los lomos van en dos trazos por techo (los fuertes y, de cerca, los tenues), no en una raya por onda: de noche pesa menos.
            val ondas = (q.ancho / 0.3f).toInt().coerceIn(4, 22)
            val fuertes = Path(); val tenues = Path()
            for (i in 1 until ondas) if (i % 2 == 0 || q.k > 14f) {
                val u = i / ondas.toFloat(); val lomo = if (i % 2 == 0) fuertes else tenues
                val a = lerpO(t[3], t[2], u); val b = lerpO(t[0], t[1], u)
                lomo.moveTo(a.x, a.y); lomo.lineTo(b.x, b.y)
            }
            val grueso = Stroke((0.03f * q.k).coerceIn(0.3f, 0.9f))
            drawPath(fuertes, C.LUNA.copy(alpha = 0.3f * v.luna), style = grueso, blendMode = androidx.compose.ui.graphics.BlendMode.Plus)
            if (!tenues.isEmpty) drawPath(tenues, C.LUNA.copy(alpha = 0.16f * v.luna), style = grueso, blendMode = androidx.compose.ui.graphics.BlendMode.Plus)
        }
        // Las piedras que sujetan la lámina contra el viento.
        val cuantas = if (c.cual == Cual.COMUN) 7 else 3 + az.entero(3)
        repeat(cuantas) {
            val u = az.entre(0.1f, 0.9f); val w = az.entre(0.15f, 0.85f)
            val pt = lerpO(lerpO(t[0], t[1], u), lerpO(t[3], t[2], u), w); val r = (0.13f * q.k).coerceIn(0.7f, 2.6f)
            drawOval(Color.Black.copy(alpha = 0.3f), pt + Offset(-r, -r * 0.15f), androidx.compose.ui.geometry.Size(r * 2.1f, r * 0.75f))
            drawOval(pinta(C.PIEDRA), pt + Offset(-r, -r * 0.6f), androidx.compose.ui.geometry.Size(r * 1.8f, r * 0.9f))
        }
        // El filo del alero (el grueso de la lámina y su sombra).
        drawLine(pinta(C.NEGRA).copy(alpha = 0.6f), t[0] + Offset(0f, 0.6f), t[1] + Offset(0f, 0.6f), (0.05f * q.k).coerceIn(0.5f, 1.2f))
        // La nieve encima: un manto que cuelga un poco del alero.
        if (v.nieve > 0.15f) {
            val nieve = pinta(C.NIEVE); val labio = (0.1f * q.k).coerceIn(0.6f, 2.2f)
            drawPath(poligono(t[3], t[2], t[1] + Offset(0f, labio), t[0] + Offset(0f, labio)), nieve.copy(alpha = (0.4f + 0.6f * v.nieve).coerceAtMost(1f)))
            drawLine(lerp(nieve, C.NIEVE_SOMBRA, 0.5f), t[0] + Offset(0f, labio), t[1] + Offset(0f, labio), 0.6f)
        }
        c.chimenea?.let { chimenea(v, c, it) }
    }

    /** La chimenea: un tubo de lata con su sombrerete, del techo arriba. */
    fun DrawScope.chimenea(v: VistaColonos, c: Casa, en: Offset) {
        val q = c.caja; val base = q.p(en.x, q.techo(en.y), en.y); val top = q.p(en.x, q.techo(en.y) + 0.85f, en.y)
        val w = (0.16f * q.k).coerceIn(0.9f, 2.6f)
        val pinta = v.pintaLejos(V3(-0.5f, 0f, -0.85f), base, q.lejos)
        drawLine(pinta(C.LAMINA_OSC), base, top, w)
        drawLine(pinta(lerp(C.LAMINA, Color.White, 0.2f)), base + Offset(-w * 0.25f, 0f), top + Offset(-w * 0.25f, 0f), w * 0.35f)
        drawLine(pinta(C.NEGRA), top + Offset(-w * 0.9f, 0f), top + Offset(w * 0.9f, 0f), (w * 0.45f).coerceAtLeast(0.6f))
    }

    /** La puerta y la ventana de la cara del sur: de tablas o de lámina; abiertas a la hora de la gente; tapadas con tablas en el asedio. */
    private fun DrawScope.puertaYVentana(v: VistaColonos, c: Casa) {
        val q = c.caja; if (!q.seVe(0f, -1f)) return
        val f = -q.fondo / 2f - 0.02f; val k = q.k
        val pie = q.p(c.puerta, 0f, f); val n = q.normal(0f, 0f, -1f)
        val pinta = v.pintaLejos(n, pie, q.lejos)
        val cocina = HorasColonos.cocinas(v.m) * v.noche
        val vacia = c.cual == Cual.GABINO && EscenaColonos.casaDeGabinoVacia(v.m)
        val abierta = !vacia && !v.asedio && c.cual != Cual.GENERADOR && (cocina > 0.1f || (c.cual == Cual.RADIO && Senal.RADIO_ABIERTA in v.senales))
        val d = c.puerta; val alto = if (c.cual == Cual.GENERADOR) 1.6f else 1.85f
        val hoja = listOf(q.p(d - 0.42f, alto, f), q.p(d + 0.42f, alto, f), q.p(d + 0.42f, 0f, f), q.p(d - 0.42f, 0f, f))
        drawPath(poligono(hoja.map { it + Offset(0f, 0f) }), pinta(C.TABLA_OSC))
        if (abierta) {
            val hueco = listOf(hoja[0], lerpO(hoja[0], hoja[1], 0.55f), lerpO(hoja[3], hoja[2], 0.55f), hoja[3])
            drawPath(poligono(hueco), lerp(Color(0xFF1C1614), C.LUMBRE, 0.55f * cocina))
            if (cocina > 0.05f) resplandor(lerpO(hueco[2], hueco[0], 0.5f), 0.9f * k, 0.5f * cocina, C.LUMBRE)
        } else for (i in 1..3) drawLine(pinta(C.NEGRA).copy(alpha = 0.5f), lerpO(hoja[0], hoja[1], i / 4f), lerpO(hoja[3], hoja[2], i / 4f), 0.4f)
        if (vacia) for ((a, b) in listOf(0.3f to 0.75f, 0.5f to 0.95f)) {
            drawLine(pinta(lerp(C.LAMINA, Color.White, 0.25f)), lerpO(hoja[0], hoja[3], a), lerpO(hoja[1], hoja[2], b), 0.45f)
            drawLine(pinta(lerp(C.LAMINA, Color.White, 0.25f)), lerpO(hoja[1], hoja[2], a), lerpO(hoja[0], hoja[3], b), 0.45f)
        }
        // El marco de tablas.
        drawPath(poligono(hoja), pinta(C.TABLA), style = Stroke((0.08f * k).coerceIn(0.5f, 1.4f)))
        val w = c.ventana ?: return
        if (c.cual == Cual.RADIO) { ventanaDeCristal(v, c, w, f, pinta); return }
        val vent = listOf(q.p(w - 0.32f, 1.6f, f), q.p(w + 0.32f, 1.6f, f), q.p(w + 0.32f, 1.05f, f), q.p(w - 0.32f, 1.05f, f))
        drawPath(poligono(vent), lerp(lerp(Color(0xFF241D1A), pinta(C.GACETA), 0.35f), C.LUMBRE, 0.8f * cocina))
        if (cocina > 0.05f && !vacia) resplandor(lerpO(vent[0], vent[2], 0.5f), 1.3f * k, 0.55f * cocina, C.LUMBRE)
        if (v.asedio || vacia) for (i in 0..2) drawLine(pinta(lerp(C.TABLA, C.PINO, 0.3f * i)), lerpO(vent[0], vent[3], 0.15f + 0.35f * i) + Offset(-1f, 0f), lerpO(vent[1], vent[2], 0.25f + 0.3f * i) + Offset(1f, 0f), (0.14f * k).coerceIn(0.8f, 2f))
        drawPath(poligono(vent), pinta(C.TABLA), style = Stroke((0.06f * k).coerceIn(0.4f, 1.2f)))
    }

    /** La ventana de cristal de la casa de la radio: el cielo de día, el sol bajo que la enciende por la tarde, y la luz de dentro de noche. */
    private fun DrawScope.ventanaDeCristal(v: VistaColonos, c: Casa, w: Float, f: Float, pinta: (Color) -> Color) {
        val q = c.caja
        val vent = listOf(q.p(w - 0.55f, 1.75f, f), q.p(w + 0.55f, 1.75f, f), q.p(w + 0.55f, 1.0f, f), q.p(w - 0.55f, 1.0f, f))
        val dentro = HorasColonos.ventanaDeLaRadio(v.m)
        val cielo = lerp(lerp(v.l.medio, v.l.alto, 0.5f), Color.White, 0.18f)
        val tarde = ((LuzColonos.horaDelSol(v.l) - 16.5f) / 2f).coerceIn(0f, 1f) * (1f - v.tarde.sube.coerceIn(0f, 1f) * 0.6f) * LuzColonos.cuantaDeSol(v.l)
        drawPath(poligono(vent), Brush.linearGradient(listOf(lerp(cielo, C.NEGRA, 0.25f), cielo, lerp(cielo, C.NEGRA, 0.35f)), vent[0], vent[2]))
        if (tarde > 0.02f) drawPath(poligono(vent), lerp(v.l.solColor, Color(0xFFFFE0A0), 0.4f).copy(alpha = 0.75f * tarde))
        if (v.asedio) for (i in 0..2) drawLine(pinta(lerp(C.TABLA, C.PINO, 0.3f * i)), lerpO(vent[0], vent[3], 0.15f + 0.35f * i) + Offset(-1f, 0f), lerpO(vent[1], vent[2], 0.2f + 0.3f * i) + Offset(1f, 0f), (0.14f * q.k).coerceIn(0.8f, 2f))
        else if (dentro > 0.01f) {
            drawPath(poligono(vent), lerp(C.BOMBILLA, Color.White, 0.25f).copy(alpha = (0.9f * dentro * (0.4f + 0.6f * v.noche)).coerceIn(0f, 1f)))
            resplandor(lerpO(vent[0], vent[2], 0.5f), 2.2f * q.k, 0.6f * dentro * v.noche, C.BOMBILLA)
        }
        // El travesaño en cruz y el marco.
        drawLine(pinta(C.TABLA_OSC), lerpO(vent[0], vent[1], 0.5f), lerpO(vent[3], vent[2], 0.5f), 0.6f)
        drawPath(poligono(vent), pinta(C.TABLA_OSC), style = Stroke(0.8f))
    }

    /** La antena: un mástil de celosía con sus vientos y sus brazos, lo más alto del pueblo. */
    fun DrawScope.antena(v: VistaColonos, enterrado: Float = 0f) {
        val a = SitioColonos.ANTENA; val g = SitioColonos.suelo(a.x, a.z)
        fun q(y: Float, d: Float = 0f) = SitioColonos.p(a.x + d * 0.47f, g + y, a.z - d * 0.88f)
        val pinta = v.pintaLejos(V3(-0.6f, 0f, -0.8f), q(5f), 0.12f)
        val metal = pinta(lerp(C.LAMINA, C.TABLA_OSC, 0.4f)); val luz = pinta(lerp(C.LAMINA, Color.White, 0.3f))
        val alto = SitioColonos.ANTENA_ALTO
        // Los vientos, de alambre, a tres puntos.
        for ((d, y) in listOf(-4.5f to 0f, 3.8f to -0.8f)) drawLine(metal.copy(alpha = 0.45f), q(alto * 0.72f), q(y, d), 0.35f)
        drawLine(metal.copy(alpha = 0.45f), q(alto * 0.72f), SitioColonos.s(a.x - 3.5f, a.z + 2f), 0.35f)
        // Los dos largueros y la celosía en zigzag.
        val izq = (0..12).map { i -> val y = enterrado + (alto - enterrado) * i / 12f; q(y, -0.2f + 0.14f * i / 12f) }
        val der = (0..12).map { i -> val y = enterrado + (alto - enterrado) * i / 12f; q(y, 0.2f - 0.14f * i / 12f) }
        drawPath(PiezasColonos.linea(izq), metal, style = Stroke(0.6f))
        drawPath(PiezasColonos.linea(der), luz, style = Stroke(0.5f))
        for (i in 0 until 12) drawLine(metal.copy(alpha = 0.8f), izq[i], der[i + 1], 0.3f)
        // Arriba, lo que es de radio y no puede leerse como otra cosa: el dipolo en V abierto y, más abajo, la antena de
        // peine, de un solo lado (el brazo con sus cuatro varillas), nunca dos brazos parejos que crucen el mástil.
        for (lado in listOf(-1f, 1f)) drawLine(metal, q(alto - 0.35f), q(alto + 0.7f, lado * 1.05f), 0.45f)
        drawLine(metal, q(alto - 1.4f, -0.15f), q(alto - 1.4f, 1.7f), 0.5f)
        for (d in listOf(0.3f, 0.75f, 1.2f, 1.62f)) drawLine(metal, q(alto - 1.4f - 0.28f, d), q(alto - 1.4f + 0.28f, d), 0.4f)
    }

    /** El tubo del generador: un caño de escape que sube del cuarto de atrás y se dobla arriba. */
    private fun DrawScope.tubo(v: VistaColonos) {
        val q = GENERADOR; val pie = q.p(0.7f, q.techo(0.3f), 0.3f); val codo = q.p(0.7f, q.techo(0.3f) + 1.2f, 0.3f)
        val pinta = v.pintaLejos(V3(-0.5f, 0f, -0.85f), pie, q.lejos)
        drawLine(pinta(lerp(C.OXIDO, C.NEGRA, 0.4f)), pie, codo, (0.13f * q.k).coerceIn(0.8f, 2f))
        drawLine(pinta(lerp(C.OXIDO, C.NEGRA, 0.4f)), codo, TUBO + Offset(1.6f, 0f), (0.13f * q.k).coerceIn(0.8f, 2f), StrokeCap.Round)
    }

    /** La escalera de la casa común, apoyada en el alero (se sube al techo, «desde arriba se ve el pueblo entero»). */
    private fun DrawScope.escalera(v: VistaColonos) {
        val q = COMUN; val f = -q.fondo / 2f
        val pinta = v.pintaLejos(V3(0f, 0.3f, -1f), q.p(2.6f, 1f, f), q.lejos)
        val tope = q.techo(f) + 0.35f
        val rieles = listOf(2.35f, 2.85f).map { x -> q.p(x, 0f, f - 0.85f) to q.p(x + 0.05f, tope, f - 0.05f) }
        for ((a, b) in rieles) drawLine(pinta(C.PINO), a, b, 0.7f)
        for (i in 1..7) { val u = i / 8f; drawLine(pinta(lerp(C.PINO, C.TABLA, 0.4f)), lerpO(rieles[0].first, rieles[0].second, u), lerpO(rieles[1].first, rieles[1].second, u), 0.5f) }
    }

    /** El día que nace Elías: una manta de todos los colores tendida junto a la puerta de la casa azul. */
    private fun DrawScope.mantaAzul(v: VistaColonos) {
        val q = AZUL; val f = -q.fondo / 2f - 0.05f
        val pinta = v.pintaLejos(q.normal(0f, 0f, -1f), q.p(1.2f, 1.2f, f), q.lejos)
        val colores = listOf(C.LADRILLO, C.ESPIGA, C.AZUL, C.MAIZ, C.GACETA)
        for ((i, col) in colores.withIndex()) {
            val x0 = 0.4f + i * 0.28f
            drawPath(poligono(q.p(x0, 1.95f, f), q.p(x0 + 0.28f, 1.95f, f), q.p(x0 + 0.28f, 0.75f + 0.05f * (i % 2), f), q.p(x0, 0.75f, f)), pinta(col))
        }
        drawLine(pinta(C.NEGRA), q.p(0.3f, 1.97f, f), q.p(1.9f, 1.97f, f), 0.5f)
    }

    // ---------------------------------------------------------------- Lo vivo: el humo

    /** El humo de las cocinas (cuánto, por la hora) y el del tubo del generador cuando anda, que el viento tumba. */
    fun DrawScope.humos(v: VistaColonos, reloj: Float) {
        val cuanto = HorasColonos.humoDeCocinas(v.m); val viento = 0.25f + 0.6f * v.m.viento
        // En el encierro, «un hilo de humo» por loma: delgado y alto.
        // Se tiene que ver: un gris de leña, algo oscuro, que se abre y se tumba con el viento.
        val ancho = if (v.encierro) 2.2f else 5.5f; val alto = if (v.encierro) 38f else 32f
        val fuerza = (0.4f + 0.65f * cuanto).coerceAtMost(1f) * (1f - 0.5f * v.noche)
        if (cuanto > 0.05f) for ((i, b) in chimeneas(v).withIndex()) humo(v.l, b, alto + 5f * i, ancho, reloj, viento, 0.4f, 0.15f, 40 + i, 7, fuerza)
        if (v.bombillas.isNotEmpty()) humo(v.l, TUBO + Offset(1.6f, 0f), 18f, 3f, reloj, viento, 0.65f, 0.2f, 51, 5, 0.45f)
    }
}
