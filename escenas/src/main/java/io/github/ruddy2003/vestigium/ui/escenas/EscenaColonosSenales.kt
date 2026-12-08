package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraColonos.enMuro
import io.github.ruddy2003.vestigium.ui.escenas.CamaraColonos.p
import io.github.ruddy2003.vestigium.ui.escenas.CamaraColonos.plaza
import io.github.ruddy2003.vestigium.ui.escenas.EscenaColonos.Senal
import io.github.ruddy2003.vestigium.ui.escenas.MuroFrenteColonos.Hecho
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.resplandor
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Semilla
import kotlin.math.cos
import kotlin.math.sin

/**
 * Lo que dejan los días del cuento en el llano y en el muro (ronda de exteriores, en la composición nueva) **[Diseño propio]**: los humos
 * de la carretera y de la loma, el embudo del tornado; en el muro, el portón abierto, las cadenas del asedio, la lista de
 * guardias, la tabla de la flecha, las tablas nuevas de la fundación, las rendijas tapadas, los faroles de la guardia, el
 * sombrero de Esteban y la última piedra; al pie del muro, el banco, los fardos, los carros, la carretilla con la piedra,
 * las estacas de la jauría y el camino abierto en la nieve. Lo que no se lee a 380 px no se pinta. Las señales las decide
 * [EscenaColonos.senales]; aquí solo se pintan.
 */
internal object SenalesColonos {
    private val C = ColorColonos
    private val TABLA_NUEVA = lerp(C.PINO, C.CAL, 0.25f)

    private fun k(z: Float) = CamaraColonos.k(z)
    private fun lejos(z: Float) = CamaraColonos.lejos(z)

    /**
     * Las matas secas al pie del muro: manojos de zacate donde no se pisa (no en el portón), con su lado de luz y, por la
     * tarde, en la sombra de la casa si cae ahí; con algo de nieve, más bajas.
     */
    private fun DrawScope.matas(v: MiradaColonos) {
        val az = Azar(Semilla.de("colonos", "matas"))
        val seca = lerp(C.HIERBA, C.ESPIGA, 0.5f); val tr = MuroFrenteColonos.PORTON
        var s = 5.4f
        while (s < 21f) {
            s += az.entre(0.3f, 0.85f)
            val ancho = az.entre(0.7f, 1.2f); val alto = az.entre(0.16f, 0.32f) * (1f - 0.6f * v.nieve); val dentro = az.entre(0.05f, 0.3f)
            if (s > tr.s0 - 0.25f && s < tr.s1 + 0.25f) continue
            val q = CamaraColonos.muro(s, dentro); val g = plaza(q.y); val kk = k(q.y); val lj = lejos(q.y)
            val tapada = v.tarde && g + 0.1f < CamaraColonos.sombraDeLaCasa(q.x, q.y, v.sol)
            val luz = v.cara(seca, V3(0f, 0.6f, -0.8f), lj, v.lumbreEn(q.x, q.y), tapada)
            val sombra = v.caraEnSombra(lerp(seca, C.NEGRA, 0.25f), V3(0f, 0.6f, -0.8f), lj, v.lumbreEn(q.x, q.y))
            val pie = p(q.x, g, q.y)
            for (i in 0 until 6) {
                val a = (-0.95f + 0.38f * i + az.entre(-0.12f, 0.12f)) * ancho
                drawLine(if (i % 3 == 0) sombra else luz, pie + Offset(a * 0.1f * kk, 0f), pie + Offset(sin(a) * alto * 0.8f * kk, -cos(a) * alto * kk), 0.7f, StrokeCap.Round)
            }
        }
    }

    /** El tramo de tablas que cierra el hueco (donde van la tabla de la flecha y el andador). */
    private val HUECO: MuroFrenteColonos.Tramo = MuroFrenteColonos.TRAMOS.first { it.enHueco }

    // ---------------------------------------------------------------- El llano (después del llano)

    fun DrawScope.delLlano(v: MiradaColonos) {
        val s = v.senales
        if (Senal.EMBUDO in s) embudo(v)
        if (Senal.HUMO_EN_LA_CARRETERA in s) humo(v, Offset(322f, 117f), 1f, 1)
        if (Senal.TRES_HUMOS_EN_LA_LOMA in s) for ((i, x) in listOf(216f, 250f, 288f).withIndex()) humo(v, Offset(x, CamaraColonos.H - 3f + i % 2), 0.8f, i + 2)
    }

    /** Un humo delgado que sube y el viento tumba a la izquierda, desde [pie]. */
    private fun DrawScope.humo(v: MiradaColonos, pie: Offset, escala: Float, semilla: Int) {
        val az = Azar(Semilla.de("colonos", "humo", semilla))
        val gris = lerp(v.l.tono(Color(0xFF5E5650), 0.5f), v.cielo.bajo, 0.15f)
        for (i in 0 until 7) {
            val f = i / 6f
            val c = pie + Offset(-(4f + 22f * f * f) * escala + az.entre(-1f, 1f), -(3f + 30f * f) * escala)
            val r = (1.4f + 4.5f * f) * escala
            drawOval(Brush.radialGradient(listOf(gris.copy(alpha = 0.85f - 0.55f * f), gris.copy(alpha = 0f)), c, r * 1.3f), Offset(c.x - r * 1.3f, c.y - r), Size(2.6f * r, 2f * r))
        }
    }

    /**
     * El tornado del 28 de mayo, al norte (a la izquierda): el cielo de ese lado verde de moretón y la cuerda negra que
     * baja de la nube y toca el llano, con su falda de polvo.
     */
    private fun DrawScope.embudo(v: MiradaColonos) {
        val horizonte = CamaraColonos.H
        drawRect(Brush.radialGradient(listOf(Color(0xFF6E8A5C).copy(alpha = 0.45f), Color.Transparent), Offset(40f, 40f), 160f), Offset(0f, 0f), Size(220f, horizonte))
        val oscuro = lerp(Color(0xFF2C3028), v.l.tono(Color(0xFF4A5046)), 0.3f)
        val arriba = 26f; val x = 64f
        val forma = Path().apply {
            moveTo(x - 16f, arriba); cubicTo(x - 6f, arriba + 18f, x - 6f, arriba + 34f, x - 1.6f, horizonte - 2f)
            lineTo(x + 1.6f, horizonte - 2f); cubicTo(x + 2f, arriba + 34f, x + 10f, arriba + 18f, x + 20f, arriba); close()
        }
        drawPath(forma, Brush.verticalGradient(listOf(oscuro, oscuro.copy(alpha = 0.85f)), arriba, horizonte))
        drawOval(Brush.radialGradient(listOf(lerp(C.TIERRA, oscuro, 0.4f).copy(alpha = 0.75f), Color.Transparent), Offset(x, horizonte - 3f), 11f), Offset(x - 12f, horizonte - 8f), Size(24f, 9f))
        drawOval(oscuro.copy(alpha = 0.9f), Offset(x - 30f, arriba - 6f), Size(64f, 12f))
    }

    // ---------------------------------------------------------------- El portón abierto (en vez de su cara)

    /** Si hoy el portón está abierto (la chatarra, el fin del asedio, los carros de los nuevos, el camino al arroyo). */
    fun abierto(v: MiradaColonos): Boolean =
        Senal.PORTON_ABIERTO in v.senales || Senal.CARROS_DE_LOS_NUEVOS in v.senales || Senal.CAMINO_AL_ARROYO in v.senales

    /** El portón abierto: las dos hojas, abiertas hacia dentro, y por el hueco el llano. */
    fun DrawScope.portonAbierto(v: MiradaColonos, tr: MuroFrenteColonos.Tramo) {
        val madera = lerp(C.TABLA, C.PINO, 0.25f); val z = CamaraColonos.muro(tr.medio).y
        val lumbre = v.lumbreEn(CamaraColonos.muro(tr.medio).x, z) * 0.6f
        for ((s, lado) in listOf(tr.s0 to 1f, tr.s1 to -1f)) {
            val n = V3(lado, 0f, -0.4f)
            val hoja = poligono(enMuro(s, 0f), enMuro(s, tr.alto), enMuro(s + lado * 0.25f, tr.alto, 0.75f), enMuro(s + lado * 0.25f, 0f, 0.75f))
            drawPath(hoja, v.cara(madera, n, lejos(z), lumbre))
            for (h in listOf(0.5f, 1.4f, 2.3f)) drawLine(v.cara(C.TABLA_OSC, n, lejos(z)), enMuro(s, h), enMuro(s + lado * 0.25f, h, 0.75f), 1.2f)
            drawLine(lerp(v.cara(madera, n, lejos(z), lumbre), Color.White, 0.15f), enMuro(s + lado * 0.25f, 0f, 0.75f), enMuro(s + lado * 0.25f, tr.alto, 0.75f), 0.8f)
        }
    }

    // ---------------------------------------------------------------- En la cara del muro (después del muro)

    fun DrawScope.enElMuro(v: MiradaColonos) {
        val s = v.senales; val m = v.m
        if (Senal.TABLAS_NUEVAS in s) tablasNuevas(v)
        if (Senal.RENDIJAS_TAPADAS in s) rendijas(v)
        if (EscenaColonos.tablaDeLaFlecha(m) && !v.encierro) flecha(v, Senal.TABLA_RECIEN_CLAVADA in s)
        if (EscenaColonos.listaDeGuardias(m) && !v.encierro) lista(v, Senal.LISTA_NUEVA in s)
        if (EscenaColonos.bancoYSombrero(m) && !v.encierro) sombrero(v)
        if (Senal.CADENAS in s) cadenas(v)
        if (Senal.ULTIMA_PIEDRA in s) ultimaPiedra(v)
        faroles(v)
    }

    /** Una tabla en el muro, de [s0] a [s1] y de [h0] a [h1], con su color y la sombra en su canto de abajo. */
    private fun DrawScope.tabla(v: MiradaColonos, s0: Float, s1: Float, h0: Float, h1: Float, color: Color, adentro: Float = 0.03f) {
        val q = CamaraColonos.muro((s0 + s1) / 2f)
        drawPath(poligono(enMuro(s0, h1, adentro), enMuro(s1, h1, adentro), enMuro(s1, h0, adentro), enMuro(s0, h0, adentro)), v.cara(color, CamaraColonos.MURO_DENTRO, lejos(q.y), v.lumbreEn(q.x, q.y) * 0.6f))
        drawLine(lerp(CamaraColonos.SOMBRA, C.NEGRA, 0.6f).copy(alpha = 0.45f), enMuro(s0, h0, adentro), enMuro(s1, h0, adentro), 0.8f)
        drawLine(lerp(color, Color.White, 0.2f).copy(alpha = 0.6f), enMuro(s0, h1, adentro), enMuro(s1, h1, adentro), 0.6f)
    }

    /**
     * La fundación: cada uno clava su tabla nueva, **clara, entre las grises** (sin letras): en el tramo que cerró el hueco,
     * encima del andador; antes de que se cierre, en el zócalo de las puertas de coche.
     */
    private fun DrawScope.tablasNuevas(v: MiradaColonos) {
        val az = Azar(Semilla.de("colonos", "tablas_nuevas"))
        val enElHueco = MuroFrenteColonos.hecho(v.m, HUECO) == Hecho.TABLAS
        val tr = if (enElHueco) HUECO else MuroFrenteColonos.TRAMOS.first { it.tipo == MuroFrenteColonos.Tipo.PUERTA_COCHE }
        if (MuroFrenteColonos.hecho(v.m, tr) != Hecho.TABLAS) return
        val h0 = if (enElHueco) 1.4f else 0.1f; val h1 = if (enElHueco) 2.3f else 0.75f
        var s = tr.s0 + 0.08f
        while (s < tr.s1 - 0.25f) { val w = az.entre(0.16f, 0.24f); tabla(v, s, s + w, h0 + az.entre(0f, 0.15f), h1 - az.entre(0f, 0.2f), TABLA_NUEVA); s += w + az.entre(0.1f, 0.22f) }
    }

    /** El invierno: las rendijas tapadas con barro, paja y trapos, a lo largo del muro. */
    private fun DrawScope.rendijas(v: MiradaColonos) {
        val az = Azar(Semilla.de("colonos", "rendijas"))
        val colores = listOf(C.BARRO, C.ESPIGA, lerp(C.GACETA, C.LADRILLO, 0.3f))
        repeat(30) { i ->
            val sm = az.entre(5.5f, 21f); val tr = MuroFrenteColonos.TRAMOS.first { sm >= it.s0 && sm < it.s1 }
            val alto = MuroFrenteColonos.alto(v.m, tr)
            val h = az.entre(0.2f, (alto - 0.2f).coerceAtLeast(0.25f))
            if (tr.tipo == MuroFrenteColonos.Tipo.PORTON || alto < 0.5f) return@repeat
            val q = CamaraColonos.muro(sm); val kk = k(q.y)
            val c = enMuro(sm, h, 0.04f)
            val color = v.cara(colores[i % 3], CamaraColonos.MURO_DENTRO, lejos(q.y))
            drawOval(color, Offset(c.x - 0.16f * kk, c.y - 0.06f * kk), Size(0.32f * kk, 0.12f * kk))
            drawLine(lerp(color, C.NEGRA, 0.3f), Offset(c.x - 0.14f * kk, c.y + 0.05f * kk), Offset(c.x + 0.14f * kk, c.y + 0.05f * kk), 0.6f)
        }
    }

    /** La última tabla, gris, con una flecha pintada (un trazo y su punta); recién clavada, clara. */
    private fun DrawScope.flecha(v: MiradaColonos, nueva: Boolean) {
        if (MuroFrenteColonos.hecho(v.m, HUECO) != Hecho.TABLAS) return
        val s0 = HUECO.s0 + 0.82f; val s1 = s0 + 0.3f
        tabla(v, s0, s1, 0.2f, 2.3f, if (nueva) TABLA_NUEVA else lerp(C.TABLA, C.PIEDRA, 0.45f))
        val z = CamaraColonos.muro(s0).y; val kk = k(z)
        val pintura = v.cara(C.LADRILLO, CamaraColonos.MURO_DENTRO, lejos(z))
        val a = enMuro((s0 + s1) / 2f, 1.45f, 0.04f); val b = enMuro((s0 + s1) / 2f, 2.05f, 0.04f)
        drawLine(pintura, a, b, 0.06f * kk, StrokeCap.Round)
        drawPath(poligono(b + Offset(0f, -0.16f * kk), b + Offset(-0.12f * kk, 0.04f * kk), b + Offset(0.12f * kk, 0.04f * kk)), pintura)
    }

    /** La lista de guardias en una tabla, junto al portón: renglones de carbón (rayas, no letras); nueva, más clara. */
    private fun DrawScope.lista(v: MiradaColonos, nueva: Boolean) {
        val s0 = MuroFrenteColonos.PORTON.s1 + 0.05f; val s1 = s0 + 0.42f
        tabla(v, s0, s1, 1.05f, 1.65f, if (nueva) TABLA_NUEVA else lerp(C.TABLA, C.CAL, 0.3f), 0.06f)
        val z = CamaraColonos.muro(s0).y
        val carbon = v.cara(C.NEGRA, CamaraColonos.MURO_DENTRO, lejos(z)).copy(alpha = 0.75f)
        for (i in 0 until 5) { val h = 1.55f - 0.09f * i; drawLine(carbon, enMuro(s0 + 0.06f, h, 0.07f), enMuro(s1 - 0.06f - 0.08f * (i % 2), h, 0.07f), 0.7f) }
    }

    /** El sombrero de paja de Esteban, colgado de un clavo sobre su banco, junto al portón. */
    private fun DrawScope.sombrero(v: MiradaColonos) {
        val s = BANCO + 0.78f; val z = CamaraColonos.muro(s).y; val kk = k(z)
        val lumbre = v.lumbreEn(CamaraColonos.muro(s).x, z) * 0.6f
        val c = enMuro(s, 1.35f, 0.08f); val paja = v.cara(lerp(C.ESPIGA, C.GACETA, 0.3f), V3(0f, 0.2f, -1f), lejos(z), lumbre)
        drawOval(lerp(paja, C.NEGRA, 0.12f), Offset(c.x - 0.26f * kk, c.y - 0.06f * kk), Size(0.52f * kk, 0.13f * kk))
        drawPath(poligono(c + Offset(-0.13f * kk, 0f), c + Offset(-0.11f * kk, -0.17f * kk), c + Offset(0.11f * kk, -0.17f * kk), c + Offset(0.13f * kk, 0f)), paja)
        drawLine(lerp(paja, C.LADRILLO, 0.5f), c + Offset(-0.13f * kk, -0.04f * kk), c + Offset(0.13f * kk, -0.04f * kk), 0.04f * kk)
        drawLine(lerp(paja, Color.White, 0.2f), c + Offset(-0.11f * kk, -0.17f * kk), c + Offset(0.11f * kk, -0.17f * kk), 0.6f)
    }

    /** Las cadenas del asedio en el portón: la tranca cruzada, dos vueltas que cuelgan y su candado. */
    private fun DrawScope.cadenas(v: MiradaColonos) {
        val tr = MuroFrenteColonos.PORTON; val z = CamaraColonos.muro(tr.medio).y; val kk = k(z)
        val hierro = lerp(v.cara(C.LAMINA_OSC, CamaraColonos.MURO_DENTRO, lejos(z)), C.NEGRA, 0.2f)
        val brillo = lerp(hierro, Color.White, 0.35f)
        drawPath(poligono(enMuro(tr.s0 - 0.1f, 1.15f, 0.06f), enMuro(tr.s1 + 0.1f, 1.15f, 0.06f), enMuro(tr.s1 + 0.1f, 1.34f, 0.06f), enMuro(tr.s0 - 0.1f, 1.34f, 0.06f)), v.cara(lerp(C.TABLA, C.NEGRA, 0.3f), CamaraColonos.MURO_DENTRO, lejos(z)))
        for (h in listOf(0.95f, 1.6f)) {
            val a = enMuro(tr.s0 + 0.12f, h, 0.08f); val b = enMuro(tr.s1 - 0.12f, h, 0.08f)
            for (i in 0..12) {
                val f = i / 12f; val c = a + (b - a) * f + Offset(0f, 0.16f * kk * 4f * f * (1f - f))
                drawOval(if (i % 2 == 0) hierro else brillo, Offset(c.x - 0.06f * kk, c.y - 0.035f * kk), Size(0.12f * kk, 0.07f * kk), style = Stroke(0.03f * kk))
            }
        }
        val candado = enMuro(tr.medio, 1.08f, 0.1f)
        drawRect(hierro, Offset(candado.x - 0.08f * kk, candado.y), Size(0.16f * kk, 0.15f * kk))
        drawOval(brillo, Offset(candado.x - 0.055f * kk, candado.y - 0.09f * kk), Size(0.11f * kk, 0.11f * kk), style = Stroke(0.03f * kk))
    }

    /** La última piedra: el bloque claro, nuevo, en lo alto del tramo junto al portón, con la cuerda con que lo subieron. */
    private fun DrawScope.ultimaPiedra(v: MiradaColonos) {
        val tr = MuroFrenteColonos.TRAMOS.first { it.tipo == MuroFrenteColonos.Tipo.PUERTA_COCHE }; val alto = MuroFrenteColonos.alto(v.m, tr)
        val z = CamaraColonos.muro(tr.medio).y; val kk = k(z)
        val a = enMuro(tr.medio - 0.45f, alto - 0.02f, 0.05f); val b = enMuro(tr.medio + 0.45f, alto + 0.42f, 0.05f)
        val piedra = v.cara(lerp(C.PIEDRA, C.CAL, 0.7f), CamaraColonos.MURO_DENTRO, lejos(z))
        drawRect(lerp(CamaraColonos.SOMBRA, C.NEGRA, 0.5f).copy(alpha = 0.5f), Offset(a.x, a.y - 1f), Size(b.x - a.x, 2f))
        drawRoundRect(piedra, Offset(a.x, b.y), Size(b.x - a.x, a.y - b.y), CornerRadius(0.06f * kk))
        drawLine(lerp(piedra, Color.White, 0.3f), Offset(a.x + 1f, b.y + 0.5f), Offset(b.x - 1f, b.y + 0.5f), 0.8f)
        drawLine(v.cara(C.ESPIGA, V3(0f, 0f, -1f), lejos(z)), Offset((a.x + b.x) / 2f, b.y), enMuro(tr.medio + 0.7f, 0f, 1.1f), 0.03f * kk)
        val mazorca = Offset((a.x + b.x) / 2f + 0.1f * kk, b.y - 0.05f * kk)
        drawOval(v.cara(C.ESPIGA, V3(0f, 0.6f, -0.8f), lejos(z)), Offset(mazorca.x - 0.14f * kk, mazorca.y - 0.06f * kk), Size(0.28f * kk, 0.12f * kk))
    }

    /**
     * Los frascos-farol de la guardia ([HorasColonos.faroles]): de noche, dos en el andador (tres con la guardia de Nora;
     * sin andador, en los postes del portón; en el encierro, el de la ronda, sobre la nieve); el día de los nombres, uno
     * por nombre a lo largo del canto del muro.
     */
    private fun DrawScope.faroles(v: MiradaColonos) {
        val n = HorasColonos.faroles(v.m); if (n <= 0) return
        val andador = !v.encierro && MuroFrenteColonos.hecho(v.m, HUECO) != Hecho.NADA && MuroFrenteColonos.alto(v.m, HUECO) >= 1.6f
        val sitios: List<Triple<Float, Float, Float>> = when {
            n > 3 -> (0 until n).map { val s = 1.2f + 26f * it / (n - 1f); val tr = MuroFrenteColonos.TRAMOS.first { t2 -> s >= t2.s0 && s < t2.s1 }; Triple(s, MuroFrenteColonos.alto(v.m, tr) + 0.1f, 0.05f) }
            v.encierro -> listOf(Triple(MuroFrenteColonos.PORTON.s0 - 0.6f, v.nieveAlta + 0.35f, 0.4f))
            andador -> (0 until n).map { Triple(HUECO.s0 + 0.35f + 0.42f * it, 1.42f, 0.85f) }
            else -> listOf(MuroFrenteColonos.PORTON.s0 - 0.1f, MuroFrenteColonos.PORTON.s1 + 0.1f, MuroFrenteColonos.PORTON.medio).take(n).map { Triple(it, 2.1f, 0.12f) }
        }
        for ((s, alto, adentro) in sitios) {
            val c = enMuro(s, alto, adentro); val kk = k(CamaraColonos.muro(s, adentro).y)
            resplandor(c, 1.5f * kk, 0.85f * v.noche, C.BOMBILLA)
            drawRoundRect(lerp(C.BOMBILLA, Color.White, 0.3f), Offset(c.x - 0.06f * kk, c.y - 0.1f * kk), Size(0.12f * kk, 0.17f * kk), CornerRadius(0.04f * kk))
        }
    }

    // ---------------------------------------------------------------- Al pie del muro (después de la plaza)

    /** Dónde está el banco de Esteban, en [s] (el sombrero cuelga encima). */
    private val BANCO = MuroFrenteColonos.PORTON.s1 + 0.05f

    fun DrawScope.alPieDelMuro(v: MiradaColonos) {
        val s = v.senales; val m = v.m
        if (!v.encierro && v.nieve < 0.7f) matas(v)
        if (Senal.CAMINO_AL_ARROYO in s) camino(v)
        if (Senal.HUELLAS_Y_ESTACAS in s) estacas(v)
        if (EscenaColonos.bancoYSombrero(m) && !v.encierro) banco(v)
        if (Senal.FARDOS_EN_EL_PORTON in s) fardos(v)
        if (EscenaColonos.carretilla(m) && !v.encierro) carretilla(v)
        if (Senal.CARROS_EN_EL_PORTON in s) carro(v, MuroFrenteColonos.PORTON.medio + 0.3f, 1.0f, 0)
        if (Senal.CARROS_DE_LOS_NUEVOS in s) { carro(v, MuroFrenteColonos.PORTON.medio + 0.2f, 0.9f, 1); if (Senal.FARDOS_EN_EL_PORTON !in s) fardos(v) }
    }

    /** El banco vacío de Esteban, junto al portón, por dentro. */
    private fun DrawScope.banco(v: MiradaColonos) {
        val s0 = BANCO; val s1 = s0 + 1.1f
        val z = CamaraColonos.muro(s0).y; val lumbre = v.lumbreEn(CamaraColonos.muro(s0).x, z) * 0.6f
        val madera = lerp(C.TABLA, C.NEGRA, 0.2f)
        val arriba = v.cara(madera, V3(0f, 1f, 0f), lejos(z), lumbre); val frente = v.cara(madera, V3(0f, 0f, -1f), lejos(z), lumbre)
        drawPath(poligono(enMuro(s0, 0.02f, 0.55f), enMuro(s1, 0.02f, 0.55f), enMuro(s1, 0.02f, 0.75f), enMuro(s0, 0.02f, 0.75f)), lerp(CamaraColonos.SOMBRA, C.NEGRA, 0.55f).copy(alpha = 0.4f))
        drawPath(poligono(enMuro(s0, 0.45f, 0.15f), enMuro(s1, 0.45f, 0.15f), enMuro(s1, 0.45f, 0.5f), enMuro(s0, 0.45f, 0.5f)), lerp(arriba, Color.White, 0.06f))
        drawPath(poligono(enMuro(s0, 0.45f, 0.5f), enMuro(s1, 0.45f, 0.5f), enMuro(s1, 0.37f, 0.5f), enMuro(s0, 0.37f, 0.5f)), frente)
        for (s in listOf(s0 + 0.08f, s1 - 0.14f)) drawPath(poligono(enMuro(s, 0.37f, 0.45f), enMuro(s + 0.06f, 0.37f, 0.45f), enMuro(s + 0.06f, 0f, 0.45f), enMuro(s, 0f, 0.45f)), lerp(frente, C.NEGRA, 0.3f))
    }

    /** Los fardos de los forasteros, junto al portón por dentro: tres bultos atados, de tela parda y gris. */
    private fun DrawScope.fardos(v: MiradaColonos) {
        for ((i, tela) in listOf(C.GACETA, lerp(C.TABLA, C.GACETA, 0.4f), lerp(C.LAMINA, C.GACETA, 0.5f)).withIndex()) {
            val q = listOf(Offset(-1.95f, 9.55f), Offset(-1.55f, 9.35f), Offset(-1.2f, 9.65f))[i]; val g = plaza(q.y); val kk = k(q.y)
            val pie = p(q.x, g, q.y); val lumbre = v.lumbreEn(q.x, q.y) * 0.6f
            drawOval(lerp(CamaraColonos.SOMBRA, C.NEGRA, 0.55f).copy(alpha = 0.4f), Offset(pie.x - 0.32f * kk, pie.y - 0.06f * kk), Size(0.64f * kk, 0.13f * kk))
            drawRoundRect(Brush.horizontalGradient(listOf(v.cara(tela, V3(-0.7f, 0.2f, -0.7f), lejos(q.y), lumbre), v.cara(tela, V3(0.7f, 0f, -0.7f), lejos(q.y), lumbre)), pie.x - 0.28f * kk, pie.x + 0.28f * kk), Offset(pie.x - 0.28f * kk, pie.y - 0.44f * kk), Size(0.56f * kk, 0.44f * kk), CornerRadius(0.13f * kk))
            drawLine(v.cara(C.TABLA_OSC, V3(0f, 0f, -1f), lejos(q.y)), Offset(pie.x - 0.27f * kk, pie.y - 0.22f * kk), Offset(pie.x + 0.27f * kk, pie.y - 0.25f * kk), 0.04f * kk)
        }
    }

    /**
     * Un carro de dos ruedas **de costado** (se lee mejor que de frente), a lo largo del muro, en [s] y [adentro] metros
     * hacia el pueblo: la caja de tablas, la rueda de rayos y las varas que bajan al suelo.
     */
    private fun DrawScope.carro(v: MiradaColonos, s: Float, adentro: Float, i: Int) {
        val q = CamaraColonos.muro(s, adentro); val x = q.x; val z = q.y; val g = plaza(z); val kk = k(z); val lj = lejos(z)
        val lumbre = v.lumbreEn(x, z) * 0.6f
        val madera = lerp(C.TABLA, C.OXIDO, 0.15f + 0.12f * i)
        val lado = v.cara(madera, V3(0f, 0.1f, -1f), lj, lumbre)
        drawOval(lerp(CamaraColonos.SOMBRA, C.NEGRA, 0.55f).copy(alpha = 0.4f), Offset(p(x, g, z).x - 1.2f * kk, p(x, g, z).y - 0.1f * kk), Size(2.6f * kk, 0.2f * kk))
        // Las varas, hacia la derecha, del eje al suelo.
        drawLine(lerp(lado, C.NEGRA, 0.25f), p(x + 0.9f, g + 0.8f, z), p(x + 2.0f, g + 0.05f, z), 0.07f * kk, StrokeCap.Round)
        // La caja, con su canto de arriba y sus tablas; la carga (costales) si es de los nuevos.
        val a = p(x - 1.0f, g + 1.25f, z); val b = p(x + 0.9f, g + 0.7f, z)
        if (i > 0) for (j in 0 until 3) { val c = p(x - 0.7f + 0.55f * j, g + 1.25f, z); drawRoundRect(v.cara(lerp(C.GACETA, C.TABLA, 0.2f * j), V3(0f, 0.5f, -0.8f), lj, lumbre), Offset(c.x - 0.28f * kk, c.y - 0.32f * kk), Size(0.56f * kk, 0.36f * kk), CornerRadius(0.12f * kk)) }
        drawRect(lado, Offset(a.x, a.y), Size(b.x - a.x, b.y - a.y))
        for (j in 1..2) { val y = a.y + (b.y - a.y) * j / 3f; drawLine(lerp(lado, C.NEGRA, 0.3f), Offset(a.x, y), Offset(b.x, y), 0.6f) }
        drawLine(lerp(lado, Color.White, 0.15f), a, Offset(b.x, a.y), 0.9f)
        val rueda = v.cara(lerp(C.TABLA_OSC, C.NEGRA, 0.2f), V3(0f, 0f, -1f), lj, lumbre)
        val e = p(x - 0.05f, g + 0.5f, z); val r = 0.5f * kk
        drawCircle(rueda, r, e, style = Stroke(0.08f * kk))
        for (j in 0 until 4) { val ang = j * 0.785f + 0.3f; drawLine(rueda, e + Offset(cos(ang) * r, sin(ang) * r), e - Offset(cos(ang) * r, sin(ang) * r), 0.04f * kk) }
        drawCircle(lerp(rueda, C.NEGRA, 0.3f), 0.07f * kk, e)
    }

    /** La carretilla de una rueda y el montón de piedra del arroyo, al pie del tramo que se levanta. */
    private fun DrawScope.carretilla(v: MiradaColonos) {
        val hechos = (EscenaColonos.piedraHecha(v.m) * 10f).toInt()
        val visibles = MuroFrenteColonos.TRAMOS.filter { it.tipo != MuroFrenteColonos.Tipo.PORTON && it.s0 >= 7f && it.s1 <= 20.7f }
        val tr = visibles.firstOrNull { it.orden == hechos } ?: visibles.filter { it.orden > hechos }.minByOrNull { it.orden } ?: return
        val q = CamaraColonos.muro(tr.medio.coerceIn(12.2f, 19.5f), 1.1f); val g = plaza(q.y); val kk = k(q.y); val lj = lejos(q.y)
        val az = Azar(Semilla.de("colonos", "piedras"))
        val pie = p(q.x - 0.5f, g, q.y)
        for (i in 0 until 10) {
            val c = pie + Offset(az.entre(-0.5f, 0.5f) * kk * (1f - 0.25f * (i / 4)), -(0.08f + 0.12f * (i / 4)) * kk)
            val w = az.entre(0.22f, 0.34f) * kk
            val piedra = v.cara(lerp(C.PIEDRA, C.CAL, az.entre(0f, 0.25f)), V3(az.entre(-0.5f, 0.5f), 0.7f, -0.6f), lj)
            drawOval(lerp(piedra, C.NEGRA, 0.3f), Offset(c.x - w / 2f, c.y - w * 0.3f), Size(w, w * 0.7f))
            drawOval(piedra, Offset(c.x - w / 2f, c.y - w * 0.4f), Size(w * 0.9f, w * 0.6f))
        }
        val c = p(q.x + 0.6f, g, q.y)
        val lamina = v.cara(lerp(C.LAMINA, C.OXIDO, 0.4f), V3(0f, 0.3f, -1f), lj)
        drawPath(poligono(c + Offset(-0.45f * kk, -0.55f * kk), c + Offset(0.35f * kk, -0.55f * kk), c + Offset(0.25f * kk, -0.22f * kk), c + Offset(-0.35f * kk, -0.22f * kk)), lamina)
        drawLine(lerp(lamina, Color.White, 0.2f), c + Offset(-0.45f * kk, -0.55f * kk), c + Offset(0.35f * kk, -0.55f * kk), 0.7f)
        drawCircle(lerp(lamina, C.NEGRA, 0.5f), 0.17f * kk, c + Offset(0.3f * kk, -0.17f * kk))
        for (dx in listOf(-0.3f, -0.15f)) drawLine(v.cara(C.TABLA_OSC, V3(0f, 1f, -0.4f), lj), c + Offset(dx * kk, -0.45f * kk), c + Offset((dx - 0.5f) * kk, -0.66f * kk), 0.05f * kk)
    }

    /** La jauría: las estacas afiladas clavadas en la nieve del hueco, que apuntan hacia fuera, y las huellas alrededor. */
    private fun DrawScope.estacas(v: MiradaColonos) {
        val az = Azar(Semilla.de("colonos", "estacas"))
        val madera = lerp(C.TABLA, C.NEGRA, 0.25f)
        val huella = lerp(v.caraEnSombra(C.NIEVE, V3(0f, 1f, 0f)), CamaraColonos.SOMBRA, 0.4f).copy(alpha = 0.75f)
        repeat(40) {
            val x = az.entre(-5f, 4f); val z = az.entre(8.6f, 10.5f); val c = p(x, v.piso(z), z); val kk = k(z)
            drawOval(huella, Offset(c.x - 0.05f * kk, c.y - 0.02f * kk), Size(0.1f * kk, 0.045f * kk))
            drawOval(huella, Offset(c.x + 0.06f * kk, c.y - 0.05f * kk), Size(0.09f * kk, 0.04f * kk))
        }
        for (i in 0 until 11) {
            val s = HUECO.s0 - 0.2f + 0.16f * i; val q = CamaraColonos.muro(s, 0.15f + 0.3f * (i % 2)); val g = v.piso(q.y); val kk = k(q.y)
            val pie = p(q.x, g, q.y); val punta = p(q.x + az.entre(-0.12f, 0.12f), g + az.entre(0.9f, 1.25f), q.y + 0.45f)
            drawLine(lerp(v.cara(madera, V3(-0.6f, 0f, -0.8f), lejos(q.y)), C.NEGRA, 0.2f), pie, punta, 0.11f * kk, StrokeCap.Round)
            drawLine(v.cara(lerp(C.PINO, C.CAL, 0.2f), V3(-0.6f, 0.3f, -0.8f), lejos(q.y)), punta, pie + (punta - pie) * 0.78f, 0.07f * kk)
        }
    }

    /** El camino abierto a pala en la nieve, del portón abierto hacia quien mira: una zanja con su sombra azul. */
    private fun DrawScope.camino(v: MiradaColonos) {
        val porton = CamaraColonos.muro(MuroFrenteColonos.PORTON.medio, 0.1f)
        val fondo = lerp(v.cara(C.NIEVE, V3(0f, 1f, 0f)), lerp(CamaraColonos.SOMBRA, C.TIERRA, 0.3f), 0.28f)
        val labio = lerp(v.cara(C.NIEVE, V3(0f, 0.6f, -0.8f)), Color.White, 0.15f)
        val puntos = listOf(porton, Offset(porton.x - 0.25f, 9.4f), Offset(-0.1f, 8.2f), Offset(0.5f, 6.9f))
        val izq = ArrayList<Offset>(); val der = ArrayList<Offset>()
        for (q in puntos) { izq += p(q.x - 0.32f, plaza(q.y), q.y); der += p(q.x + 0.32f, plaza(q.y), q.y) }
        drawPath(poligono(izq + der.reversed()), fondo)
        drawPath(Path().apply { moveTo(der[0].x, der[0].y); for (q in der.drop(1)) lineTo(q.x, q.y) }, labio, style = Stroke(1.3f))
        drawPath(Path().apply { moveTo(izq[0].x, izq[0].y); for (q in izq.drop(1)) lineTo(q.x, q.y) }, lerp(fondo, CamaraColonos.SOMBRA, 0.4f), style = Stroke(1f))
    }

    // ---------------------------------------------------------------- Las ventanas cegadas del asedio

    /** Las ventanas cegadas con tablas, en el asedio: dos tablas en aspa y una de través, sobre el hueco [q] de normal [n]. */
    fun DrawScope.tapiada(v: MiradaColonos, q: List<V3>, n: V3) {
        val z = q.minOf { it.z }; val kk = k(z)
        val madera = v.cara(lerp(C.TABLA, C.PINO, 0.25f), n, lejos(z))
        val a = p(q[0]); val b = p(q[1]); val c = p(q[2]); val d = p(q[3])
        drawPath(poligono(a, b, c, d), lerp(madera, C.NEGRA, 0.35f))
        drawLine(madera, a, c, 0.12f * kk); drawLine(lerp(madera, C.NEGRA, 0.12f), b, d, 0.12f * kk)
        drawLine(lerp(madera, Color.White, 0.1f), (a + d) / 2f, (b + c) / 2f, 0.15f * kk)
    }
}
