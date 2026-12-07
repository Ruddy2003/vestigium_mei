package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraColonos.p
import io.github.ruddy2003.vestigium.ui.escenas.CamaraColonos.plaza
import io.github.ruddy2003.vestigium.ui.escenas.EscenaColonos.Maiz
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ALTO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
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
    val FOGATA = Offset(-0.8f, 12.6f)

    /** La tierra roja de la plaza, al sol. */
    val ROJA = lerp(lerp(C.TIERRA, C.LADRILLO, 0.5f), C.ESPIGA, 0.15f)

    /** El trozo de milpa, a la derecha: de x0 a x1 y de z0 a z1. */
    const val MILPA_X0 = 3.3f
    const val MILPA_X1 = 6.5f
    const val MILPA_Z0 = 8.2f
    const val MILPA_Z1 = 10.9f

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

    fun DrawScope.plaza(v: MiradaColonos) {
        val l = v.l; val forma = suelo(v.nieveAlta)
        val tierra = lerp(ROJA, C.NIEVE, if (v.encierro) 1f else v.nieve)
        val arriba = V3(0f, 1f, 0f)
        val luz = v.cara(tierra, arriba, 0.05f)
        val honda = lerp(v.cara(lerp(tierra, C.NEGRA, 0.25f), arriba, 0.02f), luz, 0.2f)
        val fogata = p(FOGATA.x, plaza(FOGATA.y), FOGATA.y)
        clipPath(forma) {
            // El claro: más luz en el centro, alrededor de la fogata; se oscurece hacia las casas y hacia el altillo.
            drawRect(Brush.verticalGradient(0f to lerp(luz, l.tono(C.TIERRA), 0.25f), 0.35f to luz, 1f to honda, startY = 165f, endY = 235f), Offset(0f, 150f), Size(ANCHO, ALTO - 150f))
            drawOval(Brush.radialGradient(listOf(lerp(luz, l.tono(Color(0xFFFFE2B0)), 0.3f * v.dia), luz.copy(alpha = 0f)), fogata + Offset(0f, 6f), 110f), Offset(fogata.x - 130f, fogata.y - 28f), Size(260f, 70f))
            for (x in listOf(-20f, ANCHO + 20f)) drawOval(Brush.radialGradient(listOf(honda.copy(alpha = 0.7f), honda.copy(alpha = 0f)), Offset(x, 205f), 120f), Offset(x - 120f, 160f), Size(240f, 90f))
            // La tierra gastada: el camino del portón a la fogata, más claro, y unas manchas de pisadas.
            val porton = CamaraColonos.enMuro(MuroFrenteColonos.PORTON.medio, 0f)
            drawPath(poligono(porton + Offset(-14f, 0f), porton + Offset(14f, 0f), fogata + Offset(24f, 4f), fogata + Offset(-20f, 4f)), lerp(luz, l.tono(Color(0xFFF0D2A8)), 0.18f).copy(alpha = 0.55f))
            val az = Azar(Semilla.de("colonos", "plaza"))
            repeat(26) {
                val y = az.entre(170f, 228f); val k = (y - 150f) / 50f
                mancha(Offset(az.entre(0f, ANCHO), y), az.entre(6f, 16f) * k, az.entre(1f, 2.4f) * k, if (az.real() > 0.55f) lerp(luz, Color.White, 0.12f) else honda, 0.35f)
            }
            if (v.encierro) pasillos(v)
            if (!v.encierro) {
                // El ruedo de la fogata: ceniza y piedras.
                drawOval(lerp(luz, C.LAMINA, 0.45f), Offset(fogata.x - 15f, fogata.y - 3.5f), Size(30f, 8f))
                drawOval(v.cara(C.PIEDRA, arriba, 0.05f), Offset(fogata.x - 9f, fogata.y - 2.5f), Size(18f, 5f))
                drawOval(lerp(luz, C.NEGRA, 0.6f), Offset(fogata.x - 6.5f, fogata.y - 1.8f), Size(13f, 3.6f))
            }
        }
    }

    /**
     * Los pasillos del encierro, abiertos a pala en la nieve: del altillo de Ruth a la puerta de la casa común y al portón.
     * Cada uno es una zanja: el fondo en sombra y la pared de enfrente, la que mira a quien mira, con luz en su canto.
     */
    private fun DrawScope.pasillos(v: MiradaColonos) {
        val fondo = lerp(v.cara(C.NIEVE, V3(0f, 1f, 0f)), v.caraEnSombra(C.NIEVE, V3(0f, 0.3f, -1f)), 0.55f)
        val canto = v.cara(C.NIEVE, V3(0f, 0.4f, -1f))
        val porton = CamaraColonos.muro(MuroFrenteColonos.PORTON.medio, 1.2f)
        val tramos = listOf(listOf(Offset(0.2f, 5.6f), Offset(-0.9f, 8.6f), Offset(-3.3f, 12.3f)), listOf(Offset(-0.9f, 8.6f), Offset(1.6f, 11.6f), porton))
        for (camino in tramos) for ((a, b) in camino.zipWithNext()) {
            val dx = b.x - a.x; val dz = b.y - a.y; val n = kotlin.math.sqrt(dx * dx + dz * dz); val ox = -dz / n * 0.35f; val oz = dx / n * 0.35f
            val q = listOf(Offset(a.x - ox, a.y - oz), Offset(b.x - ox, b.y - oz), Offset(b.x + ox, b.y + oz), Offset(a.x + ox, a.y + oz)).map { p(it.x, v.piso(it.y), it.y) }
            drawPath(poligono(q), fondo)
            drawLine(canto, q[2], q[3], 1.2f)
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
            // De noche manda el fuego: la tierra se enciende alrededor y la luz llega, más débil, hasta las casas.
            drawOval(Brush.radialGradient(listOf(C.LUMBRE.copy(alpha = (0.75f * v.lumbre).coerceIn(0f, 1f)), C.LUMBRE.copy(alpha = (0.3f * v.lumbre).coerceIn(0f, 1f)), Color.Transparent), pie, 6.5f * k),
                Offset(pie.x - 6.5f * k, pie.y - 2.2f * k), Size(13f * k, 4.4f * k), blendMode = androidx.compose.ui.graphics.BlendMode.Plus)
            drawOval(Brush.radialGradient(listOf(C.LUMBRE.copy(alpha = (0.18f * v.lumbre).coerceIn(0f, 1f)), Color.Transparent), pie, 12f * k),
                Offset(pie.x - 12f * k, pie.y - 3.6f * k), Size(24f * k, 7.2f * k), blendMode = androidx.compose.ui.graphics.BlendMode.Plus)
        }
        // La leña: unos troncos cruzados, quemados.
        val lena = v.cara(lerp(C.TABLA, C.NEGRA, 0.45f), V3(0f, 1f, 0f), 0.05f)
        drawLine(lena, pie + Offset(-0.45f * k, 0.05f * k), pie + Offset(0.4f * k, -0.12f * k), 0.13f * k)
        drawLine(lena, pie + Offset(-0.3f * k, -0.14f * k), pie + Offset(0.45f * k, 0.06f * k), 0.12f * k)
        if (v.fogata == HorasColonos.Fogata.BRASAS) brasas(v.l, pie + Offset(0f, -0.05f * k), 0.8f * k, 0f)
    }

    /** Lo que se mueve en la fogata: las llamas a la hora de la gente, las brasas de la noche, el hilo de humo de día. */
    fun DrawScope.fogataViva(v: MiradaColonos, reloj: Float) {
        if (v.encierro) return
        val pie = p(FOGATA.x, plaza(FOGATA.y), FOGATA.y); val k = CamaraColonos.k(FOGATA.y)
        when (v.fogata) {
            HorasColonos.Fogata.GRANDE -> { resplandor(pie + Offset(0f, -0.8f * k), 4f * k, v.noche, C.LUMBRE); for (i in 0..2) llama(pie + Offset((i - 1) * 0.3f * k, 0f), (1.4f + 0.25f * i) * k, reloj, i) }
            HorasColonos.Fogata.LLAMAS -> { resplandor(pie + Offset(0f, -0.5f * k), 3f * k, 0.8f * v.noche, C.LUMBRE); llama(pie, 0.9f * k, reloj, 1); llama(pie + Offset(0.2f * k, 0f), 0.65f * k, reloj, 2) }
            HorasColonos.Fogata.BRASAS -> resplandor(pie, 1.6f * k, 0.6f * v.noche, C.LUMBRE)
            HorasColonos.Fogata.HUMEA -> humo(v.l, pie, 2.4f * k, 0.4f * k, reloj, viento = 0.4f, oscuro = 0.1f, semilla = 3, bocanadas = 6, fuerza = 0.5f)
            HorasColonos.Fogata.APAGADA -> Unit
        }
    }

    // ---------------------------------------------------------------- La milpa

    /** La altura de la milpa hoy, en metros. */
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
        val puntos = base.map { p(it) } + base.map { val q = v.sol.cae(V3(it.x, it.y + alto, it.z), it.y); p(q.x, plaza(q.z), q.z) }
        sombra(poligono(envolvente(puntos)), c)
    }

    /**
     * El trozo de milpa, a la derecha de la plaza: la tierra negra con sus surcos y, según la fecha, los brotes, las cañas
     * altas (un bloque con su cara de delante en sombra y su copa al sol, con la espiga), el maíz seco o el rastrojo.
     */
    fun DrawScope.milpa(v: MiradaColonos) {
        if (v.encierro) return
        val l = v.l; val arriba = V3(0f, 1f, 0f)
        val x0 = MILPA_X0; val x1 = MILPA_X1; val z0 = MILPA_Z0; val z1 = MILPA_Z1
        val tierra = lerp(C.NEGRA, C.NIEVE, v.nieve)
        val suelo = listOf(V3(x0, plaza(z0), z0), V3(x1, plaza(z0), z0), V3(x1, plaza(z1), z1), V3(x0, plaza(z1), z1))
        drawPath(trazoColonos(suelo), v.cara(tierra, arriba, 0.04f))
        // Los surcos, hacia el fondo.
        val surco = v.cara(lerp(tierra, Color.Black, 0.3f), arriba, 0.04f).copy(alpha = 0.5f)
        var x = x0 + 0.35f
        while (x < x1) { drawLine(surco, p(x, plaza(z0), z0), p(x, plaza(z1), z1), 0.8f); x += 0.7f }
        val alto = altoDeLaMilpa(v); if (alto < 0.08f) return
        val cana = colorDeLaMilpa(v)
        val az = Azar(Semilla.de("colonos", "milpa"))
        val espiga = v.maiz == Maiz.ALTO && v.m.arco("maiz") > 0.75f
        val copa = v.cara(lerp(cana, C.ESPIGA, 0.15f), arriba, 0.04f)
        val medio = lerp(v.cara(cana, V3(-0.3f, 0.3f, -1f), 0.04f), C.NEGRA, 0.12f)
        val honda = lerp(v.cara(cana, V3(0f, -0.3f, -1f), 0.04f), C.NEGRA, 0.45f)
        // Los surcos de matas, de atrás adelante: cada uno una franja con su borde roto de hojas, su copa con luz y su pie
        // en sombra; el de delante tapa el pie del de detrás, así se ve un campo y no un bloque.
        val filas = 5
        for (f in 0 until filas) {
            val z = z1 - (z1 - z0) * f / (filas - 1f); val g = plaza(z)
            val k = CamaraColonos.k(z)
            val bordo = ArrayList<Offset>()
            var xx = x0
            while (xx <= x1 + 0.01f) {
                val h = alto * az.entre(0.8f, 1.06f)
                bordo += p(xx, g + h * 0.92f, z); bordo += p(xx + 0.08f, g + h + (if (espiga) 0.18f else 0.05f), z); bordo += p(xx + 0.16f, g + h * az.entre(0.75f, 0.95f), z)
                xx += 0.24f
            }
            val forma = Path().apply { moveTo(p(x0, g, z).x, p(x0, g, z).y); bordo.forEach { lineTo(it.x, it.y) }; lineTo(p(x1, g, z).x, p(x1, g, z).y); close() }
            val arribaY = p(x0, g + alto, z).y; val abajoY = p(x0, g, z).y
            drawPath(forma, Brush.verticalGradient(0f to copa, 0.3f to medio, 1f to honda, startY = arribaY, endY = abajoY))
            // Las hojas: trazos inclinados de luz y de sombra en la franja.
            repeat(14) {
                val hx = az.entre(x0, x1); val hy = g + alto * az.entre(0.35f, 0.85f); val c = p(hx, hy, z)
                val lado = if (az.real() < 0.5f) -1f else 1f
                drawLine(if (it % 2 == 0) lerp(copa, Color.White, 0.08f).copy(alpha = 0.7f * v.dia) else honda.copy(alpha = 0.6f), c, c + Offset(lado * 0.35f * k, 0.12f * k), (0.05f * k).coerceIn(0.6f, 1.4f))
            }
        }
        // El costado que da a la plaza (de cara a quien mira desde la izquierda): una sola masa, más honda que las filas, con
        // su borde de hojas arriba; tapa los cabos de los surcos, que si no se ven en escalera.
        val ga = plaza(z0); val gb = plaza(z1)
        val lado = ArrayList<Offset>()
        var zz = z1
        while (zz >= z0 - 0.01f) {
            val g = plaza(zz); val h = alto * az.entre(0.82f, 1.04f)
            lado += p(x0 - 0.05f, g + h * 0.9f, zz); lado += p(x0 - 0.1f, g + h + (if (espiga) 0.16f else 0.04f), zz - 0.08f)
            zz -= 0.22f
        }
        val costado = Path().apply {
            moveTo(p(x0, gb, z1).x, p(x0, gb, z1).y); lado.forEach { lineTo(it.x, it.y) }; lineTo(p(x0, ga, z0).x, p(x0, ga, z0).y); close()
        }
        val sombraLado = lerp(v.cara(cana, V3(-1f, 0.2f, 0f), 0.04f), C.NEGRA, 0.3f)
        drawPath(costado, Brush.verticalGradient(0f to lerp(copa, sombraLado, 0.45f), 0.35f to sombraLado, 1f to lerp(sombraLado, C.NEGRA, 0.15f), startY = p(x0, gb + alto, z1).y, endY = p(x0, ga, z0).y))
        repeat(10) {
            val zh = az.entre(z0, z1); val c = p(x0 - 0.05f, plaza(zh) + alto * az.entre(0.3f, 0.85f), zh)
            drawLine(lerp(sombraLado, C.NEGRA, 0.3f).copy(alpha = 0.7f), c, c + Offset(-0.3f * CamaraColonos.k(zh), 0.14f * CamaraColonos.k(zh)), 0.9f)
        }
    }
}
