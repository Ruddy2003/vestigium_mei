package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.briznas
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.capaSombra
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.curva
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.luna
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.resplandor
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.Estacion
import io.github.ruddy2003.vestigium.vidas.Semilla
import kotlin.math.cos
import kotlin.math.sin

/**
 * El claro del manantial, el primer plano: **oscuro y cálido**. La mitad izquierda, en la sombra del roble (es su valor de
 * base), con pocas manchas de sol en elipses tendidas, más grandes cerca; la parte clara es la de la derecha, alrededor
 * del manantial y de la puerta de la cabaña. **La poza** entre rocas grandes con musgo detrás y a la izquierda, la orilla
 * de delante baja y de tierra; el agua oscura junto a las rocas, el cielo copiado en medio y el fondo a la vista en la
 * orilla cercana (guijarros y un brillo de metal); el hilo de agua sale entre dos piedras. **Las ofrendas** de madera,
 * juntas a un lado; **la losa**, una piedra plana con su canto y su sombra, para el objeto chico.
 */
internal object ClaroGalia {
    private val C = ColorGalia

    /** El borde de atrás del claro, donde el suelo se va hacia el robledal. */
    private val BORDE = listOf(Offset(-10f, 197f), Offset(40f, 195f), Offset(100f, 198f), Offset(150f, 197f), Offset(200f, 199f), Offset(250f, 201f), Offset(300f, 206f), Offset(350f, 214f), Offset(392f, 220f))

    /** La poza: su centro y sus radios. */
    val POZA = Offset(236f, 247f)
    private const val POZA_RX = 40f
    private const val POZA_RY = 11f

    /** La losa del objeto chico: la cara de arriba (cuatro esquinas) y lo alto del canto. */
    val LOSA = listOf(Offset(158f, 253.5f), Offset(190f, 251.5f), Offset(197f, 257.5f), Offset(160f, 261f))
    private const val CANTO_LOSA = 4f

    /** Las ofrendas, juntas detrás de la poza a la derecha: estacas (x, pie, alto, ancho). */
    private val ESTACAS = listOf(listOf(255f, 233f, 14f, 2.4f), listOf(261f, 231.5f, 19f, 2.9f), listOf(267.5f, 232.5f, 12f, 2.2f), listOf(274f, 234f, 16f, 2.6f))

    /** Las rocas de la poza: centro, ancho y alto (las grandes detrás y a la izquierda; dos chicas donde sale el agua). */
    private class Roca(val c: Offset, val w: Float, val h: Float, val musgo: Boolean)
    private val ROCAS = listOf(
        Roca(Offset(206f, 238f), 30f, 19f, true), Roca(Offset(236f, 234.5f), 34f, 15f, true), Roca(Offset(267f, 237f), 22f, 14f, true),
        Roca(Offset(194f, 252f), 17f, 11f, true), Roca(Offset(279f, 251f), 12f, 8f, false), Roca(Offset(287f, 245.5f), 10f, 7f, false),
    )

    // ---------------------------------------------------------------- El suelo

    fun DrawScope.suelo(v: VistaGalia) {
        val pasto = lerp(lerp(LejosGalia.pastoDe(v), C.BARRO, 0.45f), Color(0xFF9A6A3A), 0.18f)          // la tierra, cálida
        val forma = curva(BORDE, 292f)
        val lejos = v.cara(lerp(pasto, C.TIERRA_OSC, 0.42f), V3(0f, 0.6f, -0.8f), 0.05f)
        val cerca = v.cara(lerp(pasto, C.TIERRA_OSC, 0.88f), V3(0f, 0.55f, -0.83f))
        drawPath(forma, Brush.verticalGradient(0f to lejos, 0.45f to lerp(lejos, cerca, 0.6f), 1f to cerca, startY = 196f, endY = 285f))
        // La tierra pisada: de la puerta de la cabaña a la poza y al roble.
        val pisada = v.cara(lerp(C.BARRO, C.PIEDRA, 0.1f), V3(0f, 0.6f, -0.8f))
        drawPath(curva(listOf(Offset(318f, 238f), Offset(300f, 262f), Offset(250f, 271f), Offset(180f, 270f), Offset(110f, 276f), Offset(50f, 286f))), pisada.copy(alpha = 0.4f), style = Stroke(12f, cap = StrokeCap.Round))
        if (v.nieve > 0.02f) drawPath(forma, v.cara(C.NIEVE, V3(0f, 0.9f, -0.4f)).copy(alpha = 0.88f * v.nieve))
        // Las matas del borde de atrás y las briznas.
        val az = Azar(Semilla.de("galia", "claro"))
        val hierba = lerp(LejosGalia.pastoDe(v), C.ROBLE, 0.3f)
        briznas(v.l, -4f, 150f, 199f, hierba, az, 5f, 2.6f)
        briznas(v.l, 150f, 300f, 204f, hierba, az, 4f, 3f)
        briznas(v.l, 80f, 150f, 283f, lerp(hierba, C.TIERRA_OSC, 0.3f), az, 7f, 4f)
    }

    // ---------------------------------------------------------------- La poza, las ofrendas y la losa

    /** El borde del agua: un óvalo roto, más plano delante. */
    private val AGUA: List<Offset> = run {
        val az = Azar(Semilla.de("galia", "agua"))
        (0 until 14).map { i -> val a = 6.2832f * i / 14f; val k = az.entre(0.88f, 1.08f); Offset(POZA.x + cos(a) * POZA_RX * k, POZA.y + sin(a) * POZA_RY * k * (if (sin(a) > 0f) 0.9f else 1f)) }
    }

    fun DrawScope.manantial(v: VistaGalia) {
        val l = v.l
        // La orilla: tierra mojada alrededor, baja delante.
        drawPath(curva(AGUA.map { POZA + (it - POZA) * 1.14f } + AGUA.first().let { POZA + (it - POZA) * 1.14f }), v.cara(lerp(C.TIERRA_OSC, C.BARRO, 0.2f), V3(0f, 1f, -0.2f)))
        // El hilo de agua que sale entre las dos piedras chicas y se pierde en la hierba, abajo a la derecha.
        val de = Offset(277f, 251f); val a = Offset(309f, 286f)
        val hilo = curva(listOf(de, Offset(289f, 257f), Offset(298f, 265f), Offset(304f, 274f), a))
        val lecho = v.cara(lerp(C.TIERRA_OSC, Color(0xFF1C1814), 0.2f), V3(0f, 1f, -0.2f))
        drawPath(hilo, Brush.linearGradient(listOf(lecho, lecho.copy(alpha = 0f)), de, a), style = Stroke(4.6f, cap = StrokeCap.Round))
        val brilla = lerp(lerp(l.medio, l.alto, 0.5f), v.cara(C.AGUA, V3(0f, 1f, 0f)), 0.45f)
        drawPath(hilo, Brush.linearGradient(listOf(brilla, brilla.copy(alpha = 0.5f), brilla.copy(alpha = 0f)), de, a), style = Stroke(1.3f, cap = StrokeCap.Round))
        ofrendas(v)
        agua(v)
        for (r in ROCAS) roca(v, r)
        losa(v)
    }

    /** El agua: oscura junto a las rocas, el cielo copiado en medio y, en la orilla de delante, el fondo a la vista. */
    private fun DrawScope.agua(v: VistaGalia) {
        val l = v.l
        val forma = curva(AGUA + AGUA.first())
        val oscura = v.cara(lerp(C.AGUA, Color(0xFF1C2420), 0.55f), V3(0f, 1f, 0f))
        val cielo = lerp(lerp(l.medio, l.alto, 0.4f), oscura, 0.35f + 0.35f * v.noche)
        val fondo = v.cara(lerp(C.BARRO, C.AGUA, 0.35f), V3(0f, 1f, -0.2f))
        drawPath(forma, oscura)
        clipPath(forma) {
            val arriba = POZA.y - POZA_RY; val abajo = POZA.y + POZA_RY
            // El cielo copiado, en medio; el fondo, cerca.
            drawRect(Brush.verticalGradient(0f to Color.Transparent, 0.32f to cielo.copy(alpha = 0.75f), 0.55f to cielo.copy(alpha = 0.55f), 0.78f to fondo.copy(alpha = 0.6f), 1f to fondo, startY = arriba, endY = abajo),
                Offset(POZA.x - POZA_RX - 4f, arriba), Size(POZA_RX * 2f + 8f, POZA_RY * 2f))
            val az = Azar(Semilla.de("galia", "poza"))
            repeat(12) { drawOval(lerp(fondo, v.cara(C.PIEDRA, V3(0f, 1f, 0f)), 0.4f), Offset(POZA.x + az.entre(-30f, 28f), abajo - az.entre(2.5f, 6f)), Size(az.entre(1.6f, 3.4f), az.entre(0.8f, 1.5f))) }
            // Un brillo de metal en el fondo: una moneda o un anillo.
            drawOval(lerp(Color(0xFFD8B860), Color.White, 0.2f).copy(alpha = 0.85f * (1f - 0.7f * v.noche)), Offset(POZA.x - 12f, abajo - 4.2f), Size(2.2f, 1f))
            // La luna dentro de la poza, si la hay; o el claro del cielo de la noche.
            if (v.noche > 0.5f) {
                val q = v.cielo.luna(CamaraGalia.H)
                val x = (POZA.x + (q.x - 300f) * 0.2f).coerceIn(POZA.x - 26f, POZA.x + 26f)
                if (CamaraGalia.luna(l) > 0.1f) mancha(Offset(x, POZA.y - 1f), 6f, 1.4f, lerp(C.LUNA, Color.White, 0.4f), 0.9f * CamaraGalia.luna(l))
                else mancha(Offset(POZA.x, POZA.y - 2f), 22f, 3f, lerp(l.alto, C.LUNA, 0.3f), 0.35f)
            }
            // La lumbre de la cabaña se copia en la orilla de la derecha.
            if (v.puerta > 0.02f) mancha(Offset(POZA.x + 28f, POZA.y - 1f), 10f, 2.4f, C.LUMBRE, 0.6f * v.puerta)
        }
    }

    /** Una roca con volumen: el lado de la luz arriba y hacia el sol, el de sombra abajo, musgo detrás y a la izquierda. */
    private fun DrawScope.roca(v: VistaGalia, r: Roca) {
        val az = Azar(Semilla.de("galia", "roca", r.c.x.toInt()))
        val piedra = lerp(C.ROCA, C.PIEDRA, 0.32f)
        val forma = RobledalGalia.silueta(r.c, r.w / 2f, r.h / 2f, az, 3, 0f, 20)
        val sx = (v.sol.dir.x * 0.6f).coerceIn(-0.6f, 0.6f)
        val luz = v.cara(piedra, V3(sx, 0.9f, -0.3f)); val sombra = v.cara(piedra, V3(-sx, -0.3f, -0.9f))
        drawPath(forma, Brush.linearGradient(0f to luz, 0.4f to lerp(luz, sombra, 0.45f), 1f to lerp(sombra, Color(0xFF1C1814), 0.25f), start = r.c + Offset(sx * r.w * 0.4f, -r.h * 0.5f), end = r.c + Offset(-sx * r.w * 0.25f, r.h * 0.55f)))
        clipPath(forma) {
            if (r.musgo) drawPath(RobledalGalia.silueta(r.c + Offset(-r.w * 0.2f, -r.h * 0.42f), r.w * 0.36f, r.h * 0.28f, az, 3, 0.6f, 16), v.cara(C.MUSGO, V3(-0.2f, 1f, -0.2f)))
            drawLine(lerp(sombra, Color(0xFF1C1814), 0.4f), Offset(r.c.x - r.w / 2f, r.c.y + r.h * 0.44f), Offset(r.c.x + r.w / 2f, r.c.y + r.h * 0.44f), 1.6f)
        }
        if (v.puerta > 0.02f && r.c.x > 240f) drawPath(forma, C.LUMBRE.copy(alpha = 0.32f * v.puerta))
        if (v.nieve > 0.02f) drawPath(RobledalGalia.silueta(r.c + Offset(0f, -r.h * 0.3f), r.w * 0.42f, r.h * 0.22f, az, 3, 0f, 16), v.cara(C.NIEVE, V3(0f, 1f, -0.2f)).copy(alpha = v.nieve))
    }

    /** Las ofrendas de madera: estacas clavadas y una tabla apoyada, grises de intemperie; formas simples, juntas. */
    private fun DrawScope.ofrendas(v: VistaGalia) {
        val madera = lerp(C.MADERA, C.ROCA, 0.35f)
        val izq = v.sol.dir.x < 0f
        for (e in ESTACAS) {
            val (x, pie, alto, ancho) = e
            drawRect(v.cara(madera, V3(0f, 0f, -1f)), Offset(x - ancho / 2f, pie - alto), Size(ancho, alto))
            drawRect(v.cara(madera, V3(if (izq) -1f else 1f, 0f, -0.3f)), Offset(if (izq) x - ancho / 2f else x + ancho * 0.1f, pie - alto), Size(ancho * 0.4f, alto))
            drawLine(v.cara(madera, V3(0f, 1f, 0f)), Offset(x - ancho / 2f, pie - alto), Offset(x + ancho / 2f, pie - alto - 0.6f), 0.9f)
        }
        drawPath(poligono(Offset(278f, 235f), Offset(285f, 235.5f), Offset(281f, 221f), Offset(276f, 221.5f)), v.cara(madera, V3(0.2f, 0.4f, -0.9f)))
    }

    /**
     * La losa: una piedra plana y gruesa, gastada, en perspectiva: la cara de arriba con el borde redondeado e irregular, el
     * canto de delante en sombra y más hondo en medio, una grieta, dos manchas de liquen y el filo de luz donde se gasta.
     */
    private fun DrawScope.losa(v: VistaGalia) {
        val piedra = lerp(lerp(C.PIEDRA, C.ROCA, 0.62f), C.BARRO, 0.1f)
        val (a, b, c, d) = LOSA
        fun en(p: Offset, q: Offset, t: Float) = p + (q - p) * t
        val borde = listOf(a + Offset(2f, -0.2f), en(a, b, 0.35f) + Offset(0f, -1f), en(a, b, 0.72f) + Offset(0f, -0.5f), b + Offset(-1.2f, 0.3f), b + Offset(1.4f, 2.4f),
            c + Offset(-0.8f, -0.6f), en(d, c, 0.6f) + Offset(0f, 0.5f), en(d, c, 0.22f) + Offset(0f, 0.1f), d + Offset(1.2f, -0.4f), d + Offset(-0.4f, -3f))
        // El canto de delante: del borde de abajo de la cara hacia abajo, más hondo en medio.
        val delante = listOf(d + Offset(-0.4f, -3f), d + Offset(1.2f, -0.4f), en(d, c, 0.22f) + Offset(0f, 0.1f), en(d, c, 0.6f) + Offset(0f, 0.5f), c + Offset(-0.8f, -0.6f), b + Offset(1.4f, 2.4f))
        val abajo = listOf(b + Offset(1.8f, 2.4f + CANTO_LOSA * 0.5f), c + Offset(0f, CANTO_LOSA * 0.8f), en(d, c, 0.6f) + Offset(0f, CANTO_LOSA + 1f), en(d, c, 0.22f) + Offset(0f, CANTO_LOSA + 0.8f), d + Offset(0.6f, CANTO_LOSA * 0.7f), d + Offset(-0.8f, -1.2f))
        drawPath(curva(delante + abajo + delante.first()), Brush.verticalGradient(listOf(v.cara(piedra, V3(0.2f, -0.1f, -1f)), lerp(v.cara(piedra, V3(0f, -0.4f, -0.9f)), Color(0xFF1C1814), 0.3f)), d.y - 1f, d.y + CANTO_LOSA + 1f))
        val cara = curva(borde + borde.first())
        drawPath(cara, Brush.linearGradient(listOf(v.cara(piedra, V3(0f, 1f, -0.15f)), v.cara(lerp(piedra, C.ROCA, 0.2f), V3(0f, 0.75f, -0.66f))), a, c))
        clipPath(cara) {
            val liquen = v.cara(lerp(lerp(piedra, C.MUERDAGO, 0.4f), Color(0xFFC8B870), 0.25f), V3(0f, 1f, -0.2f))
            drawOval(liquen.copy(alpha = 0.7f), Offset(a.x + 4f, a.y + 0.8f), Size(8f, 2.6f))
            drawOval(liquen.copy(alpha = 0.55f), Offset(b.x - 9f, b.y + 1.6f), Size(5f, 1.8f))
            drawPath(curva(listOf(en(a, b, 0.55f) + Offset(0f, 0.5f), en(a, b, 0.58f) + Offset(1f, 3f), en(d, c, 0.5f) + Offset(2f, -1.5f))), v.cara(piedra, V3(0f, -0.5f, -0.8f)), style = Stroke(0.5f))
        }
        drawPath(curva(delante), v.cara(lerp(piedra, Color.White, 0.18f), V3(0f, 1f, -0.4f)), style = Stroke(0.7f))
        // De noche, la lumbre de la puerta le da en el canto.
        if (v.puerta > 0.02f) drawLine(C.LUMBRE.copy(alpha = 0.55f * v.puerta), b + Offset(1.4f, 2.6f), c + Offset(0f, 1.5f), 1.4f)
        if (v.nieve > 0.02f) drawPath(cara, v.cara(C.NIEVE, V3(0f, 1f, -0.2f)).copy(alpha = 0.9f * v.nieve))
    }

    // ---------------------------------------------------------------- Los helechos del primer plano

    /**
     * Una mata de helechos en la esquina de abajo a la derecha, al pie de la cabaña, que cierra el cuadro por ese lado: unas
     * frondas que salen del pie, suben y se doblan, con sus pinnas; las de atrás en sombra, las de delante con el lado de la
     * luz. Verdes en primavera y verano, color de óxido en otoño, pardas y secas en invierno.
     */
    fun DrawScope.helechos(v: VistaGalia) {
        val verde = when (v.estacion) {
            Estacion.OTONO -> Color(0xFF9A5A2A)
            Estacion.INVIERNO -> Color(0xFF7A604A)
            Estacion.PRIMAVERA, Estacion.VERANO, Estacion.SECAS, Estacion.LLUVIAS, Estacion.INUNDACION, Estacion.SIEMBRA, Estacion.COSECHA, Estacion.NINGUNA -> lerp(C.ROBLE, C.MUERDAGO, 0.4f)
        }
        val az = Azar(Semilla.de("galia", "helechos"))
        val luz = v.cara(verde, V3(v.sol.dir.x * 0.5f, 0.8f, -0.4f)); val sombra = lerp(v.cara(verde, V3(0f, -0.2f, -1f)), C.TIERRA_OSC, 0.35f)
        for ((pie, k) in listOf(Offset(364f, 289f) to 32f, Offset(340f, 290f) to 22f)) {
            for (atras in listOf(true, false)) for (i in 0 until 4) {
                val ang = (if (atras) -2.45f else -2.25f) + i * (if (atras) 0.55f else 0.5f) + az.entre(-0.08f, 0.08f)
                val largo = k * az.entre(0.75f, 1.05f) * (if (atras) 0.9f else 1f)
                fronda(pie + Offset(az.entre(-3f, 3f), 0f), ang, largo, if (atras) sombra else lerp(sombra, luz, 0.5f + 0.5f * (i / 3f)), if (atras) sombra else luz)
            }
        }
        if (v.nieve > 0.02f) drawOval(v.cara(C.NIEVE, V3(0f, 1f, -0.3f)).copy(alpha = 0.8f * v.nieve), Offset(334f, 284f), Size(46f, 7f))
    }

    /** Una fronda: el raquis que sale con el ángulo [ang], se dobla al final, y sus pinnas a los dos lados, cada vez más chicas. */
    private fun DrawScope.fronda(pie: Offset, ang: Float, largo: Float, color: Color, filo: Color) {
        val n = 9
        val eje = (0..n).map { j -> val t = j / n.toFloat(); pie + Offset(cos(ang) * largo * t, sin(ang) * largo * t + t * t * 0.3f * largo) }
        drawPath(curva(eje), color, style = Stroke(0.8f, cap = StrokeCap.Round))
        for (j in 1 until n) {
            val p = eje[j]; val d = eje[j + 1] - eje[j - 1]
            val ld = kotlin.math.sqrt(d.x * d.x + d.y * d.y).coerceAtLeast(1e-3f)
            val u = Offset(d.x / ld, d.y / ld); val nor = Offset(-u.y, u.x)
            val t = j / n.toFloat(); val l = largo * 0.2f * (1f - t * 0.75f)
            for (lado in listOf(-1f, 1f)) {
                val punta = p + nor * (l * lado) + u * (l * 0.55f) + Offset(0f, l * 0.25f)
                drawPath(poligono(p - u * (l * 0.16f), punta, p + u * (l * 0.22f)), if (lado < 0f) filo else color)
            }
        }
    }

    // ---------------------------------------------------------------- Las sombras del claro (una capa)

    /**
     * La capa de sombras del claro: la del roble (la mitad izquierda del claro, con sus manchas de sol), la de la losa, la
     * de las ofrendas, la de la cabaña y las de los animales. Con la luna, la misma sombra, más blanda.
     */
    fun DrawScope.sombras(v: VistaGalia) {
        val sol = v.sol
        if (sol.fuerza < 0.04f) return
        capaSombra(v.r) { c ->
            sombraDelRoble(v, c)
            for (e in ESTACAS) { val pie = Offset(e[0], e[1]); drawLine(c, pie, v.sombraDe(pie, e[2], 0.3f), e[3] * 0.8f, StrokeCap.Round) }
            val (_, b, cc, d) = LOSA
            drawPath(poligono(d + Offset(0f, CANTO_LOSA), cc + Offset(0f, CANTO_LOSA), cc + Offset(-v.sol.dir.x * 4f, CANTO_LOSA + 2.5f), d + Offset(-v.sol.dir.x * 4f, CANTO_LOSA + 2.5f)), c)
            drawLine(c, b + Offset(0f, CANTO_LOSA), cc + Offset(1.5f, CANTO_LOSA + 1f), 1.6f)
            with(CabanaGalia) { sombra(v, c) }
            with(BestiasGalia) { sombras(v, c) }
        }
    }

    /**
     * La sombra del roble: de la orilla izquierda hasta cerca de la losa (con la luz de lado se corre hacia el otro lado),
     * con el borde roto, y dentro **pocas manchas de sol**: elipses tendidas, más grandes cerca. Por la mañana el claro
     * entero queda en la sombra del bosque, con dos o tres manchas.
     */
    private fun DrawScope.sombraDelRoble(v: VistaGalia, c: Color) {
        val sol = v.sol
        val manana = !sol.luna && sol.dir.x > 0.5f && sol.bajo > 0.4f
        val corre = (-sol.dir.x * 30f).coerceIn(-26f, 34f)
        val estira = 1f + (sol.bajo * 0.8f).coerceAtMost(0.8f)
        val az = Azar(Semilla.de("galia", "follaje", v.estacion.name))
        val forma = if (manana) curva(BORDE, 292f)
        else curva(listOf(Offset(-12f, 197f), Offset(96f + corre, 197.5f), Offset(132f + corre, 203f), Offset(150f + corre, 216f), Offset(160f + corre, 234f),
            Offset(150f + corre, 252f), Offset(140f + corre, 266f), Offset(132f + corre, 282f), Offset(126f + corre, 293f), Offset(-12f, 293f)))
        drawPath(forma, c)
        // El borde roto: los lóbulos de la copa, que salen hacia la luz en elipses tendidas (más grandes cerca).
        if (!manana) for ((y, w) in listOf(200f to 22f, 209f to 26f, 221f to 30f, 236f to 34f, 250f to 36f, 263f to 40f, 277f to 44f, 289f to 46f)) {
            val x = 150f + corre - (y - 232f).let { it * it } / 160f + az.entre(-6f, 6f)
            drawOval(c, Offset(x - w * 0.55f, y - w * 0.1f), Size(w * az.entre(0.8f, 1.05f), w * 0.22f))
        }
        // Las manchas de sol, con la forma de los huecos de la copa: en elipses tendidas, más grandes cerca.
        val manchas = if (manana) listOf(Triple(62f, 214f, 10f), Triple(150f, 230f, 14f), Triple(40f, 262f, 22f))
        else listOf(Triple(64f, 210f, 10f), Triple(112f, 226f, 13f), Triple(70f, 250f, 20f), Triple(116f, 272f, 26f))
        val mas = v.estacion == Estacion.INVIERNO
        for ((x, y, w) in manchas + if (mas) listOf(Triple(46f, 226f, 10f), Triple(140f, 262f, 16f), Triple(60f, 286f, 20f)) else emptyList()) {
            val p = Offset(x + corre * 0.5f + az.entre(-4f, 4f), y + az.entre(-2f, 2f)); val ww = w * estira * az.entre(0.85f, 1.15f)
            drawOval(Color.Black, Offset(p.x - ww / 2f, p.y - ww * 0.12f), Size(ww * 0.7f, ww * 0.24f), blendMode = BlendMode.Clear)
            drawOval(Color.Black, Offset(p.x - ww * 0.1f, p.y - ww * 0.08f), Size(ww * 0.6f, ww * 0.2f), blendMode = BlendMode.Clear)
            if (az.real() < 0.5f) drawOval(Color.Black, Offset(p.x + ww * 0.45f, p.y + 1f), Size(ww * 0.3f, ww * 0.09f), blendMode = BlendMode.Clear)
        }
    }

    // ---------------------------------------------------------------- La lumbre de la escuela, de noche

    /**
     * La lumbre de la cabaña sale por la puerta **con forma**: un trapecio de luz cálida en el suelo, que se abre hacia
     * quien mira; alumbra el umbral, el canto de la losa, las piedras de la poza de ese lado y, apenas, el flanco de la
     * yegua. Lo demás del claro queda en la noche, azul verdosa.
     */
    fun DrawScope.lumbre(v: VistaGalia) {
        val k = v.lumbres
        if (k <= 0.02f) return
        if (EscenaGalia.cabanaCerrada(v.m)) {
            // El día de luto la puerta está cerrada: solo una raya de luz al pie.
            drawLine(C.LUMBRE.copy(alpha = 0.5f * k), Offset(314f, 233f), Offset(329f, 235f), 1.2f)
            return
        }
        val trapecio = poligono(Offset(313f, 232f), Offset(330f, 234f), Offset(346f, 260f), Offset(282f, 256f))
        drawPath(trapecio, Brush.verticalGradient(0f to C.LUMBRE.copy(alpha = 0.55f * k), 0.45f to C.LUMBRE.copy(alpha = 0.26f * k), 1f to C.LUMBRE.copy(alpha = 0f), startY = 232f, endY = 260f))
        mancha(Offset(316f, 246f), 30f, 10f, C.LUMBRE, 0.3f * k)
        resplandor(Offset(320f, 236f), 40f, 0.8f * k, C.LUMBRE)
        resplandor(Offset(300f, 250f), 120f, 0.28f * k, C.LUMBRE)
    }

    // ---------------------------------------------------------------- La lluvia en el claro

    /** Con lluvia o tormenta: el barro de la tierra pisada brilla con el cielo, y la poza se llena de anillos. */
    fun DrawScope.mojado(v: VistaGalia) {
        val llueve = when (v.clima) {
            Clima.LLUVIA, Clima.TORMENTA -> true
            Clima.DESPEJADO, Clima.NUBES, Clima.NIEVE, Clima.NIEBLA, Clima.VIENTO, Clima.POLVO, Clima.SIN_CLIMA -> false
        }
        if (!llueve) return
        val l = v.l
        val brillo = lerp(lerp(l.medio, l.alto, 0.4f), Color.White, 0.15f)
        val az = Azar(v.m.semilla("charcos"))
        // Los charcos en la tierra pisada (de la puerta a la losa y al roble), tendidos.
        for (q in listOf(Offset(298f, 261f), Offset(255f, 273f), Offset(208f, 268f), Offset(146f, 276f), Offset(96f, 282f))) {
            val w = az.entre(9f, 20f) * (0.7f + (q.y - 250f) / 60f)
            val charco = curva(listOf(Offset(-0.5f, 0f), Offset(-0.2f, -0.1f), Offset(0.3f, -0.08f), Offset(0.5f, 0.02f), Offset(0.1f, 0.1f), Offset(-0.4f, 0.08f), Offset(-0.5f, 0f)).map { q + Offset(it.x * w, it.y * w * az.entre(0.8f, 1.2f)) })
            drawPath(charco, lerp(lerp(C.TIERRA_OSC, Color(0xFF1C1814), 0.3f), brillo, 0.28f).copy(alpha = 0.85f))
            drawLine(brillo.copy(alpha = 0.55f), Offset(q.x - w * 0.25f, q.y - w * 0.04f), Offset(q.x + w * 0.15f, q.y - w * 0.05f), 0.5f)
        }
        // Los anillos de las gotas en la poza.
        val anillo = lerp(brillo, Color.White, 0.2f).copy(alpha = 0.6f)
        repeat(9) {
            val c = Offset(POZA.x + az.entre(-30f, 28f), POZA.y + az.entre(-6f, 6f)); val r = az.entre(1.5f, 4f)
            drawOval(anillo, Offset(c.x - r, c.y - r * 0.3f), Size(2f * r, 0.6f * r), style = Stroke(0.5f))
        }
    }
}
