package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraColonos.p
import io.github.ruddy2003.vestigium.ui.escenas.CamaraColonos.plaza
import io.github.ruddy2003.vestigium.ui.escenas.EscenaColonos.Maiz
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ALTO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Rayo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.brasas
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.capaSombra
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.humo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.llama
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.resplandor
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.sombra
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Semilla

/**
 * La plaza (S21): **el claro más luminoso del cuadro**, tierra roja al sol con la fogata en su centro, entre el muro y el
 * altillo de Ruth. Aquí va su suelo, la capa de sombras arrojadas sobre él (la del muro por la mañana, la de la casa de
 * Ruth por la tarde, la de cada edificio y la de cada animal: **una sola capa**), la fogata y el trozo de milpa.
 */
internal object ClaroColonos {
    private val C = ColorColonos

    /** La fogata, en el centro de la plaza (x, z). */
    val FOGATA = Offset(-0.8f, 9.2f)

    /** La tierra roja de la plaza, al sol. */
    val ROJA = lerp(lerp(C.TIERRA, C.LADRILLO, 0.5f), C.ESPIGA, 0.15f)

    /**
     * La milpa, abajo a la derecha, con los surcos hacia el muro y las trojes al fondo: de x0 a x1 y de z0 a z1 (su pie de
     * delante queda bajo el borde del patio; sigue más allá del lienzo, a la derecha).
     */
    const val MILPA_X0 = 3.8f
    const val MILPA_X1 = 9.8f
    const val MILPA_Z0 = 6.7f
    const val MILPA_Z1 = 8.5f
    /** Los surcos: el primero y lo que los separa. */
    private const val SURCO_X = 3.95f
    private const val SURCO_PASO = 0.62f

    /**
     * La forma del suelo de la plaza en el lienzo: del pie del muro hasta abajo del todo (el patio lo tapa por delante). Con
     * [alto] (la nieve del encierro), la nieve llega a esa altura del muro, en ventisqueros que suben y bajan.
     */
    fun suelo(alto: Float = 0f): Path = Path().apply {
        val pie = (0..68).map { val s = it * 0.5f; CamaraColonos.enMuro(s, if (alto > 0f) alto + 0.22f * kotlin.math.sin(s * 0.9f) + 0.1f * kotlin.math.sin(s * 2.3f + 1f) else 0f) }
        moveTo(-10f, pie.first().y); pie.forEach { lineTo(it.x, it.y) }
        lineTo(ANCHO + 10f, pie.last().y); lineTo(ANCHO + 10f, ALTO + 10f); lineTo(-10f, ALTO + 10f); close()
    }

    // ---------------------------------------------------------------- El suelo

    /** La tierra de la plaza hoy: la roja o, con nieve, la nieve. */
    private fun tierraDeHoy(v: MiradaColonos): Color = lerp(ROJA, C.NIEVE, if (v.encierro) 1f else v.nieve)

    /**
     * El color del suelo de la plaza a la luz de hoy (la tierra roja o la nieve). La plaza es el claro a toda hora **[Diseño
     * propio]**: la tierra se pinta como si se inclinara un poco hacia el sol, para que con el sol bajo siga siendo lo más
     * luminoso del cuadro; lo más claro sigue siendo **tierra roja al sol** (no se va a crema). Lo usan también los
     * ventisqueros del encierro, para fundirse con la nieve de la plaza.
     */
    fun luzDelSuelo(v: MiradaColonos): Color {
        val tierra = tierraDeHoy(v); val arriba = V3(0f, 1f, 0f)
        val d = v.sol.dir
        val haciaElSol = if (v.sol.luna) arriba else { val x = d.x * 0.75f; val z = d.z * 0.75f; val n = kotlin.math.sqrt(x * x + 1f + z * z); V3(x / n, 1f / n, z / n) }
        val claro = if (v.sol.luna) 0f else (0.12f + 0.5f * (1f - d.y).coerceIn(0f, 1f)) * v.dia * v.sol.fuerza.coerceAtLeast(0.5f)
        val alSol = Color((tierra.red * 1.55f).coerceAtMost(1f), (tierra.green * 1.4f).coerceAtMost(1f), (tierra.blue * 1.25f).coerceAtMost(1f))
        return lerp(v.cara(tierra, haciaElSol, 0.05f), lerp(alSol, v.l.solColor, 0.1f), claro)
    }

    fun DrawScope.plaza(v: MiradaColonos) {
        val l = v.l; val forma = suelo(v.nieveAlta)
        val tierra = tierraDeHoy(v)
        val arriba = V3(0f, 1f, 0f)
        val luz = luzDelSuelo(v)
        val honda = lerp(v.cara(lerp(tierra, C.NEGRA, 0.25f), arriba, 0.02f), luz, 0.2f)
        val fogata = p(FOGATA.x, plaza(FOGATA.y), FOGATA.y)
        clipPath(forma) {
            // El claro: más luz en el centro, alrededor de la fogata; se oscurece hacia las casas y hacia el altillo.
            drawRect(Brush.verticalGradient(0f to lerp(luz, l.tono(C.TIERRA), 0.2f), 0.3f to luz, 0.85f to lerp(luz, honda, 0.25f), 1f to lerp(luz, honda, 0.5f), startY = 186f, endY = 240f), Offset(0f, 170f), Size(ANCHO, ALTO - 170f))
            drawOval(Brush.radialGradient(listOf(lerp(luz, l.tono(Color(0xFFFFE2B0)), 0.3f * v.dia), luz.copy(alpha = 0f)), fogata + Offset(0f, 4f), 110f), Offset(fogata.x - 130f, fogata.y - 22f), Size(260f, 52f))
            for (x in listOf(-30f, ANCHO + 30f)) drawOval(Brush.radialGradient(listOf(honda.copy(alpha = 0.6f), honda.copy(alpha = 0f)), Offset(x, 212f), 110f), Offset(x - 110f, 180f), Size(220f, 64f))
            // La tierra gastada: el camino del portón a la fogata, más claro, y unas manchas de pisadas.
            val porton = CamaraColonos.enMuro(MuroFrenteColonos.PORTON.medio, 0f)
            drawPath(poligono(porton + Offset(-14f, 0f), porton + Offset(14f, 0f), fogata + Offset(24f, 4f), fogata + Offset(-20f, 4f)), lerp(luz, l.tono(Color(0xFFF0D2A8)), 0.18f).copy(alpha = 0.55f))
            val az = Azar(Semilla.de("colonos", "plaza"))
            repeat(26) {
                val y = az.entre(192f, 236f); val k = (y - 168f) / 40f
                mancha(Offset(az.entre(0f, ANCHO), y), az.entre(6f, 16f) * k, az.entre(1f, 2.4f) * k, if (az.real() > 0.55f) lerp(luz, Color.White, 0.12f) else honda, 0.35f)
            }
            if (v.encierro) { lomas(v, luz); pasillos(v, luz) }
            if (!v.encierro) {
                // El ruedo de la fogata: ceniza y piedras.
                drawOval(lerp(luz, C.LAMINA, 0.45f), Offset(fogata.x - 15f, fogata.y - 3.5f), Size(30f, 8f))
                drawOval(v.cara(C.PIEDRA, arriba, 0.05f), Offset(fogata.x - 9f, fogata.y - 2.5f), Size(18f, 5f))
                drawOval(lerp(luz, C.NEGRA, 0.6f), Offset(fogata.x - 6.5f, fogata.y - 1.8f), Size(13f, 3.6f))
            }
        }
    }

    /**
     * Las lomas del encierro: lo que la nieve enterró en la plaza (la fogata, la pila, el pozo, la leña de la casa común)
     * son **lomas redondas**, con su lado al sol, su lado en sombra azul y su sombra tendida en la nieve.
     */
    private fun DrawScope.lomas(v: MiradaColonos, luz: Color) {
        val sombra = lerp(luz, lerp(C.NIEVE_SOMBRA, CamaraColonos.SOMBRA, 0.35f), 0.55f)
        val lado = if (v.sol.luna || v.sol.dir.x >= 0f) 1f else -1f
        for ((x, z, r) in listOf(Triple(-0.9f, 9.3f, 0.8f), Triple(1.2f, 7.9f, 0.7f), Triple(-2.6f, 7.6f, 0.8f), Triple(4.6f, 7.4f, 1.1f), Triple(6.4f, 8.0f, 0.9f), Triple(-4.8f, 7.2f, 0.9f))) {
            val c = p(x, v.piso(z), z); val k = CamaraColonos.k(z); val w = r * k; val h = 0.45f * r * k
            drawOval(sombra.copy(alpha = 0.45f), Offset(c.x - w + lado * 0.25f * w * -1f, c.y - h * 0.2f), Size(2f * w * 1.1f, h * 0.7f))
            drawOval(Brush.radialGradient(listOf(lerp(luz, Color.White, 0.1f), luz, sombra), c + Offset(-lado * 0.35f * w, -0.7f * h), w * 1.15f), Offset(c.x - w, c.y - h), Size(2f * w, 1.4f * h))
        }
    }

    /**
     * Los pasillos del encierro, abiertos a pala en la nieve: del altillo de Ruth a la puerta de la casa común y al portón.
     * Cada uno es **una zanja honda y angosta**: desde lo alto se ve su pared de enfrente (la que mira a quien mira), al sol o
     * en sombra azul, el fondo en sombra (nieve a la sombra, no un tajo negro), el rincón más hondo entre los dos y el labio
     * blanco de cada orilla.
     */
    private fun DrawScope.pasillos(v: MiradaColonos, luz: Color) {
        val hondo = lerp(luz, lerp(C.NIEVE_SOMBRA, CamaraColonos.SOMBRA, 0.5f).let { v.caraEnSombra(it, V3(0f, 1f, 0f)) }, 0.6f)
        val rincon = lerp(hondo, lerp(CamaraColonos.SOMBRA, C.NEGRA, 0.3f), 0.35f)
        val labio = lerp(luz, Color.White, 0.18f).copy(alpha = 0.85f)
        val porton = CamaraColonos.muro(MuroFrenteColonos.PORTON.medio, 1.2f)
        val tramos = listOf(listOf(Offset(0.2f, 6.2f), Offset(-1.0f, 7.8f), Offset(-3.2f, 8.9f)), listOf(Offset(-1.0f, 7.8f), Offset(0.6f, 9.2f), porton))
        for (camino in tramos) for ((a, b) in camino.zipWithNext()) {
            val dx = b.x - a.x; val dz = b.y - a.y; val n = kotlin.math.sqrt(dx * dx + dz * dz); val ox = -dz / n * 0.32f; val oz = dx / n * 0.32f
            val q = listOf(Offset(a.x - ox, a.y - oz), Offset(b.x - ox, b.y - oz), Offset(b.x + ox, b.y + oz), Offset(a.x + ox, a.y + oz)).map { p(it.x, v.piso(it.y), it.y) }
            drawPath(poligono(q), hondo)
            // La pared que se ve: la del lado contrario a quien mira (su normal apunta hacia el ojo).
            val pared = V3(if ((a.x + b.x) / 2f < 0f) 1f else -1f, 0.2f, -0.3f)
            val muro = lerp(v.cara(C.NIEVE, pared), luz, 0.5f)
            val lejos0 = if (pared.x > 0f) q[0] else q[3]; val lejos1 = if (pared.x > 0f) q[1] else q[2]
            val cerca0 = if (pared.x > 0f) q[3] else q[0]; val cerca1 = if (pared.x > 0f) q[2] else q[1]
            drawPath(poligono(lejos0, lejos1, lerp(lejos1, cerca1, 0.45f), lerp(lejos0, cerca0, 0.45f)), muro)
            drawLine(rincon, lerp(lejos0, cerca0, 0.47f), lerp(lejos1, cerca1, 0.47f), 1f)
            drawLine(labio, lejos0, lejos1, 0.8f); drawLine(labio, cerca0, cerca1, 1.1f)
        }
    }

    /**
     * La capa de sombras de la plaza (una sola): la del muro por la mañana (con el sol de frente, larga hacia quien mira),
     * la de la casa de Ruth por la tarde, la de cada edificio, la de la milpa y la de cada animal. Recortada al suelo.
     */
    fun DrawScope.sombras(v: MiradaColonos) {
        val sol = v.sol
        val forma = suelo(v.nieveAlta)
        capaSombra(v.r) { c ->
            clipPath(forma) {
                if (sol.dir.z > 0.02f && !v.encierro) sombraDelMuro(v, c)
                if (v.tarde) sombraDeLaCasa(v, c)
                with(EdificiosColonos) { sombras(v, c) }
                if (!v.encierro) sombraDeLaMilpa(v, c)
                if (!v.encierro) with(BestiasColonos) { sombras(v, c) }
            }
        }
        // El filo claro donde empieza el sol, al borde de la sombra de la casa (por la tarde).
        if (v.tarde && v.sol.fuerza > 0.1f) {
            val linea = CamaraColonos.lineaDeLaSombra(v.sol) { plaza(it) }
            if (linea != null) clipPath(forma) {
                val filo = lerp(v.l.solColor, Color.White, 0.25f).copy(alpha = (0.32f * v.sol.fuerza).coerceIn(0f, 1f))
                for ((a, b) in linea.zipWithNext()) if (a.y > 6.6f && b.y > 6.6f) drawLine(filo, p(a.x, plaza(a.y), a.y) + Offset(0f, -0.6f), p(b.x, plaza(b.y), b.y) + Offset(0f, -0.6f), 1.2f)
            }
        }
    }

    /**
     * Una sombra que tiende la fogata en el suelo de noche: la de lo que está en (x, z), de [ancho] y [alto] metros, hacia
     * fuera del fuego, más larga cuanto más lejos y más ancha al final (la luz es un punto).
     */
    fun DrawScope.sombraDelFuego(x: Float, z: Float, ancho: Float, alto: Float, c: Color) {
        val dx = x - FOGATA.x; val dz = z - FOGATA.y; val n = kotlin.math.sqrt(dx * dx + dz * dz).coerceAtLeast(0.3f)
        val ux = dx / n; val uz = dz / n
        val largo = (alto * n / 0.9f).coerceIn(0.5f, 4.5f)
        val wx = -uz * ancho / 2f; val wz = ux * ancho / 2f
        val q = listOf(Offset(x - wx, z - wz), Offset(x + wx, z + wz), Offset(x + ux * largo + wx * 1.8f, z + uz * largo + wz * 1.8f), Offset(x + ux * largo - wx * 1.8f, z + uz * largo - wz * 1.8f))
        sombra(poligono(q.map { p(it.x, plaza(it.y), it.y) }), c)
    }

    /** La sombra del muro, tramo a tramo, tendida hacia quien mira: los huecos dejan pasar franjas de sol. */
    private fun DrawScope.sombraDelMuro(v: MiradaColonos, c: Color) {
        for ((s0, s1, alto) in MuroFrenteColonos.perfil(v.m)) {
            if (alto <= 0.05f) continue
            val a = CamaraColonos.muro(s0); val b = CamaraColonos.muro(s1)
            val ga = plaza(a.y); val gb = plaza(b.y)
            val ta = v.sol.cae(V3(a.x, ga + alto, a.y), ga); val tb = v.sol.cae(V3(b.x, gb + alto, b.y), gb)
            sombra(poligono(p(a.x, ga, a.y), p(b.x, gb, b.y), p(tb.x, plaza(tb.z), tb.z), p(ta.x, plaza(ta.z), ta.z)), c)
        }
    }

    /** La sombra de la casa de Ruth en la plaza: todo lo que queda más cerca que su línea. */
    private fun DrawScope.sombraDeLaCasa(v: MiradaColonos, c: Color) {
        val linea = CamaraColonos.lineaDeLaSombra(v.sol) { plaza(it) } ?: return
        val puntos = linea.map { p(it.x, plaza(it.y), it.y) }
        sombra(poligono(puntos + listOf(Offset(puntos.last().x, ALTO + 40f), Offset(puntos.first().x, ALTO + 40f))), c)
    }

    // ---------------------------------------------------------------- La fogata

    /** La fogata en lo quieto: la lumbre que echa en la tierra de noche (las llamas van en lo vivo). */
    fun DrawScope.lumbre(v: MiradaColonos) {
        if (v.encierro) return
        val pie = p(FOGATA.x, plaza(FOGATA.y), FOGATA.y); val k = CamaraColonos.k(FOGATA.y)
        if (v.lumbre > 0.01f) {
            // De noche manda el fuego: la tierra se enciende alrededor y la luz llega, más débil, hasta las casas (solo en el
            // suelo: lo que se levanta, el muro y las casas, recibe la lumbre en su propio color).
            clipPath(suelo(v.nieveAlta)) {
                drawOval(Brush.radialGradient(listOf(C.LUMBRE.copy(alpha = (0.9f * v.lumbre).coerceIn(0f, 1f)), C.LUMBRE.copy(alpha = (0.4f * v.lumbre).coerceIn(0f, 1f)), Color.Transparent), pie, 7.5f * k),
                    Offset(pie.x - 7.5f * k, pie.y - 2.2f * k), Size(15f * k, 4.8f * k), blendMode = androidx.compose.ui.graphics.BlendMode.Plus)
                drawOval(Brush.radialGradient(listOf(C.LUMBRE.copy(alpha = (0.24f * v.lumbre).coerceIn(0f, 1f)), Color.Transparent), pie, 12f * k),
                    Offset(pie.x - 12f * k, pie.y - 3.2f * k), Size(24f * k, 7.6f * k), blendMode = androidx.compose.ui.graphics.BlendMode.Plus)
            }
        }
        // La leña: unos troncos cruzados, quemados.
        val lena = v.cara(lerp(C.TABLA, C.NEGRA, 0.45f), V3(0f, 1f, 0f), 0.05f)
        drawLine(lena, pie + Offset(-0.45f * k, 0.05f * k), pie + Offset(0.4f * k, -0.12f * k), 0.13f * k)
        drawLine(lena, pie + Offset(-0.3f * k, -0.14f * k), pie + Offset(0.45f * k, 0.06f * k), 0.12f * k)
        if (v.fogata == HorasColonos.Fogata.BRASAS) brasas(v.l, pie + Offset(0f, -0.05f * k), 0.8f * k, 0f)
        // Las sombras que huyen del fuego: las de los animales, la del abrevadero y la de los postes (una capa).
        if (v.lumbre > 0.05f) capaSombra(Rayo(0f, 0.35f, 1f, 1f, 0f, 0f, (0.75f * v.lumbre).coerceIn(0f, 1f), Color(0xFF3A3040), 0f)) { c ->
            clipPath(suelo(v.nieveAlta)) {
                with(BestiasColonos) { sombrasDelFuego(v, c) }
                sombraDelFuego(EdificiosColonos.POSTE.x, EdificiosColonos.POSTE.y, 0.25f, 4f, c)
                if (v.torre != EscenaColonos.Torre.NADA) sombraDelFuego(EdificiosColonos.TORRE.x + EdificiosColonos.PATA, EdificiosColonos.TORRE.y - EdificiosColonos.PATA, 0.2f, 4f, c)
            }
        }
    }

    /** Lo que se mueve en la fogata: las llamas a la hora de la gente, las brasas de la noche, el hilo de humo de día. */
    fun DrawScope.fogataViva(v: MiradaColonos, reloj: Float) {
        if (v.encierro) return
        val pie = p(FOGATA.x, plaza(FOGATA.y), FOGATA.y); val k = CamaraColonos.k(FOGATA.y)
        when (v.fogata) {
            HorasColonos.Fogata.GRANDE -> { resplandor(pie + Offset(0f, -0.8f * k), 4f * k, v.noche, C.LUMBRE); for (i in 0..2) llama(pie + Offset((i - 1) * 0.3f * k, 0f), (1.4f + 0.25f * i) * k, reloj, i) }
            HorasColonos.Fogata.LLAMAS -> {
                // Tres lenguas separadas, cada una a su alto, y el resplandor que hace de la plaza el centro de la noche.
                resplandor(pie + Offset(0f, -0.35f * k), 2.3f * k, 0.85f * v.noche, C.LUMBRE)
                llama(pie + Offset(-0.26f * k, 0f), 0.62f * k, reloj, 1); llama(pie + Offset(0.02f * k, 0f), 0.95f * k, reloj, 2); llama(pie + Offset(0.3f * k, 0.02f * k), 0.5f * k, reloj, 3)
            }
            HorasColonos.Fogata.BRASAS -> {
                // Las brasas con tres lenguas chicas y separadas, que todavía alumbran.
                resplandor(pie + Offset(0f, -0.3f * k), 2.4f * k, 0.75f * v.noche, C.LUMBRE)
                llama(pie + Offset(-0.22f * k, 0f), 0.42f * k, reloj, 4); llama(pie + Offset(0.05f * k, 0f), 0.58f * k, reloj, 5); llama(pie + Offset(0.3f * k, 0.02f * k), 0.34f * k, reloj, 6)
            }
            HorasColonos.Fogata.HUMEA -> humo(v.l, pie, 2.4f * k, 0.4f * k, reloj, viento = 0.4f, oscuro = 0.1f, semilla = 3, bocanadas = 6, fuerza = 0.5f)
            HorasColonos.Fogata.APAGADA -> Unit
        }
    }

    // ---------------------------------------------------------------- La milpa

    /** La altura de la milpa hoy, en metros: **la que tiene** ([EscenaColonos.alturaDelMaiz], hasta 2.6 m en agosto). */
    private fun altoDeLaMilpa(v: MiradaColonos): Float = when (v.maiz) {
        Maiz.TIERRA, Maiz.SURCOS -> 0f
        Maiz.TUMBADO -> 0.5f
        Maiz.BROTES, Maiz.ALTO, Maiz.SECO, Maiz.COSECHA, Maiz.RASTROJO -> EscenaColonos.alturaDelMaiz(v.m)
    }

    /** El color de las cañas hoy. */
    private fun colorDeLaMilpa(v: MiradaColonos): Color = when (v.maiz) {
        Maiz.TIERRA, Maiz.SURCOS -> C.NEGRA
        Maiz.BROTES -> lerp(C.MAIZ, C.HIERBA, 0.2f)
        Maiz.ALTO -> lerp(C.MAIZ, C.HIERBA, 0.3f)
        Maiz.TUMBADO -> lerp(C.MAIZ, C.ESPIGA, 0.35f)
        Maiz.SECO, Maiz.COSECHA -> lerp(C.ESPIGA, C.TABLA, 0.3f)
        Maiz.RASTROJO -> lerp(C.ESPIGA, C.TIERRA, 0.4f)
    }

    private fun DrawScope.sombraDeLaMilpa(v: MiradaColonos, c: Color) {
        val alto = altoDeLaMilpa(v); if (alto < 0.3f) return
        val base = listOf(V3(MILPA_X0, plaza(MILPA_Z0), MILPA_Z0), V3(MILPA_X1, plaza(MILPA_Z0), MILPA_Z0), V3(MILPA_X1, plaza(MILPA_Z1), MILPA_Z1), V3(MILPA_X0, plaza(MILPA_Z1), MILPA_Z1))
        val puntos = base.map { p(it) } + base.map { val q = v.sol.caeCorta(V3(it.x, it.y + alto * 0.85f, it.z), it.y); p(q.x, plaza(q.z), q.z) }
        sombra(poligono(envolvente(puntos)), c)
    }

    /**
     * La milpa, abajo a la derecha, con las trojes al fondo (S21b): **surcos en perspectiva** que corren hacia el muro, con
     * la tierra negra entre ellos y, según la fecha, los brotes, las cañas con sus hojas y, al final del verano, **sus
     * espigas**; el maíz seco o el rastrojo. **A su altura de verdad**: en agosto pasa de los dos metros y medio y tapa
     * las trojes, como tapa una milpa lo que tiene detrás. Cada surco es una hilera de matas con su cara de luz y su pie
     * en sombra; el de la izquierda tapa el pie del siguiente, y las puntas de todos se van juntando hacia el fondo.
     */
    fun DrawScope.milpa(v: MiradaColonos) {
        if (v.encierro) return
        val arriba = V3(0f, 1f, 0f)
        val x0 = MILPA_X0; val x1 = MILPA_X1; val z0 = MILPA_Z0; val z1 = MILPA_Z1
        val tierra = lerp(lerp(C.NEGRA, C.TIERRA, 0.25f), C.NIEVE, v.nieve)
        drawPath(trazoColonos(listOf(V3(x0, plaza(z0), z0), V3(x1, plaza(z0), z0), V3(x1, plaza(z1), z1), V3(x0, plaza(z1), z1))), v.cara(tierra, arriba, 0.04f))
        // Los lomos de los surcos, con su luz, y la tierra honda entre ellos.
        val lomo = v.cara(lerp(tierra, C.TIERRA, 0.35f), V3(-0.5f, 0.8f, 0f), 0.04f); val hondo = v.cara(lerp(tierra, C.NEGRA, 0.45f), arriba, 0.04f)
        var x = SURCO_X
        while (x < x1) {
            drawPath(trazoColonos(listOf(V3(x - 0.2f, plaza(z1), z1), V3(x + 0.2f, plaza(z1), z1), V3(x + 0.2f, plaza(z0), z0), V3(x - 0.2f, plaza(z0), z0))), lomo)
            drawLine(hondo, p(x + SURCO_PASO / 2f, plaza(z1), z1), p(x + SURCO_PASO / 2f, plaza(z0), z0), 1.2f)
            x += SURCO_PASO
        }
        val alto = altoDeLaMilpa(v); if (alto < 0.08f) return
        val cana = colorDeLaMilpa(v)
        val az = Azar(Semilla.de("colonos", "milpa"))
        val espiga = (v.maiz == Maiz.ALTO && v.m.arco("maiz") > 0.75f) || v.maiz == Maiz.SECO
        val luz = v.cara(lerp(cana, C.ESPIGA, 0.12f), V3(-0.4f, 0.8f, -0.3f), 0.04f)
        val cara = v.cara(cana, V3(-1f, 0.2f, -0.2f), 0.04f)
        val pie = lerp(v.cara(cana, V3(-1f, -0.2f, 0f), 0.04f), C.NEGRA, 0.45f)
        val hoja = v.cara(lerp(cana, C.HIERBA, 0.2f), V3(-0.3f, 1f, -0.2f), 0.04f)
        val dorada = v.cara(C.ESPIGA, V3(-0.3f, 1f, -0.3f), 0.04f)
        val bajo = !v.sol.luna && v.sol.dir.y < 0.45f && v.sol.fuerza > 0.2f
        // Las hojas: más y más largas cuanto más alta (una mata de dos metros tiene ocho o diez, de casi un metro).
        val hojas = (2 + (alto * 2.6f).toInt()).coerceIn(2, 8); val largoHoja = (0.22f + 0.22f * alto).coerceAtMost(0.78f)
        // De atrás adelante y, en cada surco, de la derecha a la izquierda: el de la izquierda tapa el pie del siguiente.
        val surcos = generateSequence(SURCO_X) { it + SURCO_PASO }.takeWhile { it < x1 }.toList().reversed()
        for (sx in surcos) {
            if (CamaraColonos.p(V3(sx - 0.5f, 0f, z1)).x > ANCHO + 4f) continue
            // La hilera: una franja con el borde de arriba roto en matas (cada mata a su altura, con su espiga).
            val puntas = ArrayList<Offset>(); val cimas = ArrayList<V3>()
            var z = z1
            while (z >= z0 - 0.01f) {
                val g = plaza(z); val h = alto * az.entre(0.84f, 1.08f)
                puntas += p(sx, g + h * 0.82f, z + 0.13f); puntas += p(sx, g + h, z); puntas += p(sx, g + h * 0.82f, z - 0.13f)
                cimas += V3(sx, g + h, z)
                z -= 0.34f
            }
            val forma = Path().apply {
                val a = p(sx, plaza(z1), z1); moveTo(a.x, a.y)
                puntas.forEach { lineTo(it.x, it.y) }
                val b = p(sx, plaza(z0), z0); lineTo(b.x, b.y); close()
            }
            val ys = puntas.map { it.y }
            drawPath(forma, Brush.verticalGradient(0f to luz, 0.3f to cara, 1f to pie, startY = ys.min(), endY = p(sx, plaza(z0), z0).y))
            // Cada mata: la caña recta, sus hojas que salen hacia arriba y se doblan (las de arriba, con luz) y, al final
            // del verano, la espiga dorada con sus ramitas. Con el sol bajo, un toque de luz en la punta.
            for ((i, c) in cimas.withIndex()) {
                val k = CamaraColonos.k(c.z); val base = p(c.x, plaza(c.z), c.z); val top = p(c.x, c.y, c.z)
                drawLine(lerp(cara, C.NEGRA, 0.18f), base, top, (0.035f * k).coerceIn(0.6f, 1.4f))
                for (j in 0 until hojas) {
                    val f = 0.22f + 0.7f * j / hojas
                    val q = lerp(base, top, f); val lado = if ((i + j) % 2 == 0) -1f else 1f
                    val largo = largoHoja * (1.05f - 0.45f * f) * k
                    val curva = Path().apply {
                        moveTo(q.x, q.y)
                        cubicTo(q.x + lado * largo * 0.3f, q.y - largo * 0.5f, q.x + lado * largo * 0.8f, q.y - largo * 0.35f, q.x + lado * largo, q.y + largo * 0.15f)
                    }
                    drawPath(curva, if (f > 0.55f) hoja else lerp(hoja, cara, 0.45f), style = Stroke((0.05f * k).coerceIn(0.6f, 1.6f)))
                }
                if (espiga) {
                    drawLine(dorada, top, top + Offset(0f, -0.26f * k), (0.035f * k).coerceIn(0.6f, 1.2f))
                    drawLine(dorada, top + Offset(0f, -0.12f * k), top + Offset(-0.12f * k, -0.22f * k), (0.025f * k).coerceIn(0.5f, 1f))
                    drawLine(dorada, top + Offset(0f, -0.12f * k), top + Offset(0.12f * k, -0.21f * k), (0.025f * k).coerceIn(0.5f, 1f))
                }
                if (bajo) drawLine(lerp(v.l.solColor, Color.White, 0.4f).copy(alpha = 0.55f * v.sol.fuerza), top + Offset(0f, 0.05f * k), top + Offset(0f, (if (espiga) -0.24f else -0.02f) * k), (0.03f * k).coerceIn(0.5f, 1f))
            }
        }
    }
}
