package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraPsicodelia.BORDILLO
import io.github.ruddy2003.vestigium.ui.escenas.CamaraPsicodelia.BORDILLO_LEJOS
import io.github.ruddy2003.vestigium.ui.escenas.CamaraPsicodelia.FACHADA
import io.github.ruddy2003.vestigium.ui.escenas.CamaraPsicodelia.FIN
import io.github.ruddy2003.vestigium.ui.escenas.CamaraPsicodelia.PENDIENTE
import io.github.ruddy2003.vestigium.ui.escenas.CamaraPsicodelia.calle
import io.github.ruddy2003.vestigium.ui.escenas.CamaraPsicodelia.p
import io.github.ruddy2003.vestigium.ui.escenas.CamaraPsicodelia.pie
import io.github.ruddy2003.vestigium.ui.escenas.CamaraPsicodelia.suelo
import io.github.ruddy2003.vestigium.ui.escenas.FormasPsicodelia.palo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.capaSombra
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.haloDeBruma
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.reflejoMojado
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.sombra
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.Semilla

/**
 * El suelo de la cuesta (la calzada, las dos aceras y el cruce de abajo), las sombras grandes que caen sobre él, los faroles y lo mojado.
 *
 * La sombra que manda es la de **las casas de esta acera**, que no se ven: por la mañana cruza la calle y sube por las fachadas de
 * enfrente, con los dientes de los tejados; a mediodía se recoge en la calzada; a última hora el sol entra de calle abajo.
 */
internal object CallePsicodelia {
    private val C = ColorPsicodelia
    /** La normal de la cuesta. */
    private val N_SUELO = CamaraPsicodelia.rumboDe(PENDIENTE, 0f, 1f)

    /** Un trozo de suelo de [s0] a [s1] y de [d0] a [d1]. */
    fun losa(s0: Float, s1: Float, d0: Float, d1: Float): Path = poligono(pie(s0, d0), pie(s1, d0), pie(s1, d1), pie(s0, d1))

    /** La bocacalle, entre la lavandería y la tienda: ahí se corta la acera de enfrente. */
    private const val CRUCE_0 = 35.9f
    private const val CRUCE_1 = 40.6f

    fun DrawScope.suelo(v: VistaPsicodelia) {
        // El llano del parque, al pie de la cuesta.
        val llano = v.cara(C.ASFALTO, CamaraPsicodelia.N_CIELO, calle(FIN + 9f, 9f, suelo(FIN)), mate = 0.4f)
        drawPath(poligono(p(FIN + 8f, -30f, suelo(FIN + 8f)), p(FIN + 8f, 60f, suelo(FIN + 8f)), p(FIN + 15f, 60f, suelo(FIN + 8f)), p(FIN + 15f, -30f, suelo(FIN + 8f))), llano)
        // La cuesta, en tramos: cada uno con su distancia, para que la niebla se lo vaya llevando.
        val cortes = listOf(-13f, -4f, 1f, 5f, 9f, 13f, 18f, 24f, 30f, CRUCE_0, CRUCE_1, 47f, FIN + 8f)
        for (i in cortes.size - 2 downTo 0) {
            val a = cortes[i]; val b = cortes[i + 1] + if (i < cortes.size - 2) 0.15f else 0f; val c = calle((a + b) / 2f, 8.6f, suelo((a + b) / 2f))
            fun tono(q: Color, d: Float) = v.cara(q, N_SUELO, calle((a + b) / 2f, d, suelo((a + b) / 2f)))
            val cerca = if (b < 2f) 4f else BORDILLO
            drawPath(losa(a, b, cerca.coerceAtMost(BORDILLO), BORDILLO_LEJOS), v.cara(C.ASFALTO, N_SUELO, c, mate = 0.4f))
            if (cortes[i] == CRUCE_0) { drawPath(losa(a, b, BORDILLO_LEJOS, 40f), v.cara(C.ASFALTO, N_SUELO, c, mate = 0.4f)); continue }
            drawPath(losa(a, b, BORDILLO_LEJOS, FACHADA + 0.6f), tono(C.ACERA, 14.5f))
            if (b > 1f) drawPath(losa(a.coerceAtLeast(1f), b, 0.4f, BORDILLO), tono(C.ACERA, 2.5f))
        }
        // Los bordillos: el de enfrente enseña el canto, claro por arriba y en sombra por el lado; el de acá, solo el filo.
        for ((a, b) in listOf(CRUCE_1 to FIN + 6f, -6f to CRUCE_0)) {
            val en = calle((a + b) / 2f, BORDILLO_LEJOS, suelo((a + b) / 2f)); val canto = v.cara(lerp(C.ACERA, C.ASFALTO, 0.6f), CamaraPsicodelia.N_FACHADA, en)
            drawPath(poligono(pie(a, BORDILLO_LEJOS), pie(b, BORDILLO_LEJOS), pie(b, BORDILLO_LEJOS, 0.2f), pie(a, BORDILLO_LEJOS, 0.2f)), if (v.tinta) C.NEGRO else lerp(canto, v.l.tono(C.TINTA), 0.3f))
            drawPath(poligono(pie(a, BORDILLO_LEJOS, 0.2f), pie(b, BORDILLO_LEJOS, 0.2f), pie(b, BORDILLO_LEJOS + 0.28f, 0.2f), pie(a, BORDILLO_LEJOS + 0.28f, 0.2f)), v.cara(lerp(C.ACERA, C.MOLDURA, 0.6f), N_SUELO, en))
        }
        drawLine(v.cara(lerp(C.ACERA, C.MOLDURA, 0.5f), N_SUELO, calle(9f, BORDILLO, suelo(9f))), pie(1.4f, BORDILLO), pie(CRUCE_0, BORDILLO), 1.2f, StrokeCap.Round)
        if (v.tinta) return
        firme(v)
        // La claridad del cielo que resbala por la cuesta, hacia lo lejos.
        drawPath(losa(18f, 45f, BORDILLO, BORDILLO_LEJOS), lerp(v.l.bajo, v.l.bruma, 0.4f).copy(alpha = 0.06f + 0.26f * v.mojado))
    }

    /** El asfalto gastado: las rodadas, los parches, las grietas selladas con brea, la mancha de aceite y las losas de la acera. */
    private fun DrawScope.firme(v: VistaPsicodelia) {
        fun tono(c: Color, s: Float, d: Float) = v.cara(c, N_SUELO, calle(s, d, suelo(s)), mate = 0.5f)
        for (d in listOf(6.6f, 8.2f, 9.6f, 11.2f)) drawPath(poligono(pie(2f, d), pie(45f, d), pie(45f, d + 0.5f), pie(2f, d + 0.5f)), tono(lerp(C.ASFALTO, C.ACERA, 0.35f), 16f, d).copy(alpha = 0.3f))
        // Los parches, más oscuros o más claros, de borde torcido.
        for ((s, d, g) in listOf(Triple(7.5f, 7.2f, 0.4f), Triple(11.5f, 9.8f, -0.25f), Triple(15.5f, 6.4f, 0.3f), Triple(21f, 8.8f, -0.3f), Triple(27.5f, 7f, 0.35f)))
            drawPath(poligono(pie(s, d), pie(s + 2.3f, d + 0.12f), pie(s + 2.5f, d + 1.35f), pie(s + 1.1f, d + 1.5f), pie(s + 0.1f, d + 1.25f)), tono(lerp(C.ASFALTO, if (g > 0f) C.TINTA else C.ACERA, kotlin.math.abs(g)), s, d).copy(alpha = 0.6f))
        val brea = Path(); val az = Azar(Semilla.de("psicodelia", "brea"))
        for ((s, d) in listOf(3.6f to 6f, 9.5f to 5.4f, 13.4f to 7.6f, 19f to 5.6f)) { var x = s; var y = d; pie(x, y).let { brea.moveTo(it.x, it.y) }; repeat(6) { x += az.entre(0.5f, 1.2f); y += az.entre(-0.35f, 0.75f); pie(x, y.coerceAtMost(12f)).let { brea.lineTo(it.x, it.y) } } }
        drawPath(brea, v.cara(C.TINTA, N_SUELO, calle(12f, 7f, suelo(12f)), enSombra = true).copy(alpha = 0.5f), style = Stroke(0.7f))
        // Las juntas de las losas.
        val juntas = Path(); for (i in 0..24) { val s = -1f + 1.5f * i; pie(s, BORDILLO_LEJOS + 0.28f).let { juntas.moveTo(it.x, it.y) }; pie(s, FACHADA).let { juntas.lineTo(it.x, it.y) } }
        pie(-4f, 14.6f).let { juntas.moveTo(it.x, it.y) }; pie(CRUCE_0, 14.6f).let { juntas.lineTo(it.x, it.y) }
        drawPath(juntas, v.cara(lerp(C.ACERA, C.SOMBRA, 0.6f), N_SUELO, calle(14f, 14f, suelo(14f)), enSombra = true).copy(alpha = 0.4f), style = Stroke(0.5f))
    }

    // ---------------------------------------------------------------- Las sombras

    /**
     * Los tejados de las casas de esta acera, que no se ven: (s, alto sobre su acera), de calle arriba a calle abajo. Van en escalones, como la
     * fila de enfrente: azoteas llanas de distinto alto, alguna chimenea y, de tanto en tanto, un frontón.
     */
    private val TEJADOS = buildList {
        var s = -66f; var i = 0
        while (s < 72f) {
            val b = suelo(s + 3.4f); val alto = b + listOf(9.6f, 10.8f, 8.7f, 10.1f, 9.1f)[i % 5]; val ancho = 6.6f
            if (i % 5 == 1) { add(Offset(s, alto - 1.5f)); add(Offset(s + ancho / 2f, alto + 0.5f)); add(Offset(s + ancho, alto - 1.5f)) }
            else { add(Offset(s, alto)); add(Offset(s + 1.3f, alto)); add(Offset(s + 1.3f, alto + 1.2f)); add(Offset(s + 2.2f, alto + 1.2f)); add(Offset(s + 2.2f, alto)); add(Offset(s + ancho, alto)) }
            add(Offset(s + ancho + 0.05f, alto - 3.6f)); add(Offset(s + ancho + 0.85f, alto - 3.6f)); s += ancho + 0.9f; i++
        }
    }

    /** De noche, con el cielo tapado del todo, no hay luna que haga sombra. */
    private fun sinLuna(v: VistaPsicodelia) = v.noche > 0.6f && (v.clima == Clima.NIEBLA || v.clima == Clima.LLUVIA || v.clima == Clima.TORMENTA || v.clima == Clima.NIEVE)

    fun DrawScope.sombras(v: VistaPsicodelia) {
        if (v.tinta) return
        val s = v.sol
        if (!sinLuna(v)) clipRect(0f, 124f, 380f, 286f) { capaSombra(v.r) { c ->
            // La sombra de nuestra fila de casas, en el suelo.
            if (s.d < -0.08f) {
                val borde = TEJADOS.map { q -> s.cae(q.x, -0.5f, q.y).let { Offset(it.x, it.y.coerceAtMost(FACHADA + 0.5f)) } }.filter { it.x > -12f && it.x < 60f }
                if (borde.size > 2) sombra(poligono(borde.map { pie(it.x.coerceIn(-6f, FIN), it.y.coerceAtLeast(1f)) } + pie(FIN, 0.5f) + pie(1.2f, 0.5f)), c)
            } else for (h in CasasPsicodelia.FILA) {
                // El sol de última hora viene de calle abajo: las casas de enfrente se tumban unas sobre otras y sobre su acera.
                val a = s.cae(h.s0, FACHADA, h.base + h.cornisa); val b = s.cae(h.s1, FACHADA, h.base + h.cornisa)
                sombra(poligono(listOf(Offset(h.s0, FACHADA), Offset(a.x, a.y), Offset(b.x, b.y), Offset(h.s1, FACHADA)).map { pie(it.x.coerceIn(-6f, FIN), it.y.coerceIn(4.7f, FACHADA)) }), c)
            }
            sombraDelCoche(v, s, c)
            // El pie de las casas: la sombra de lo que toca el suelo.
            for (h in CasasPsicodelia.FILA) sombra(losa(h.s0, h.s1, FACHADA - 0.9f, FACHADA + 0.4f), c.copy(alpha = 0.6f))
        } }
        if (v.noche > 0.4f) { // De noche, al pie de las casas y bajo las escaleras no llega la luz.
            val r = io.github.ruddy2003.vestigium.ui.escenas.paisaje.rayoFijo(0.2f, 40f, 0.66f * v.noche, C.SOMBRA)
            // Y el farol tumba la sombra de las escaleras que tiene al lado.
            clipRect(0f, 140f, 340f, 226f) { capaSombra(r) { c ->
                for (h in CasasPsicodelia.FILA) sombra(losa(h.s0, h.s1, FACHADA - 0.7f, FACHADA + 0.4f), c)
                sombraDelCoche(v, null, c)
                for ((f, casas) in listOf(VistaPsicodelia.FAROL_S to CasasPsicodelia.FILA.subList(0, 3))) for (h in casas) {
                    val planta = listOf(Offset(h.puerta - 0.95f, 13.5f), Offset(h.puerta + 0.95f, 13.5f), Offset(h.puerta - 0.95f, 15.5f), Offset(h.puerta + 0.95f, 15.5f)); val luz = Offset(f, BORDILLO_LEJOS - 0.9f)
                    val lejos = planta.map { q -> val u = q - luz; q + u * (1.15f / (VistaPsicodelia.FAROL_ALTO - 1.15f) * 1.6f) }
                    sombra(poligono(envolvente((planta + lejos).map { pie(it.x, it.y.coerceAtMost(FACHADA)) })), c)
                }
            } }
        }
    }

    /** La misma sombra de esta acera, subida a las fachadas de enfrente: por la mañana, el sol solo toca lo alto. */
    fun DrawScope.sombrasEnLasFachadas(v: VistaPsicodelia) {
        if (v.tinta || sinLuna(v)) return
        val s = v.sol
        val borde = TEJADOS.mapNotNull { s.enFachada(it.x, -0.5f, it.y) }.filter { it.x > -8f && it.x < 48f }
        if (borde.size < 3 || borde.all { q -> q.y < suelo(q.x) }) return
        // La luz es más corta hacia el suelo: todo lo que queda por debajo del borde.
        fun hasta(sube: Float) = FormasPsicodelia.plano(FACHADA - 0.4f, borde.map { Offset(it.x, it.y + sube) } + Offset(borde.last().x, -14f) + Offset(borde.first().x, -14f))
        // El borde es blando: el sol no es un punto, y la sombra viene de lejos.
        clipRect(0f, 8f, 340f, 240f) { capaSombra(v.r, 0.92f) { c -> clipPath(CasasPsicodelia.SILUETAS) { for ((sube, k) in listOf(0.62f to 0.16f, 0.42f to 0.22f, 0.22f to 0.32f, 0.05f to 0.5f)) drawPath(hasta(sube), c.copy(alpha = k)); drawPath(hasta(-0.14f), c) } } }
    }

    // ---------------------------------------------------------------- El coche

    private const val COCHE_0 = 16.8f
    private const val COCHE_1 = 21.4f
    private const val COCHE_D0 = 10.6f
    private const val COCHE_D1 = 12.3f

    private fun DrawScope.sombraDelCoche(v: VistaPsicodelia, s: CamaraPsicodelia.Sol?, c: Color) {
        sombra(losa(COCHE_0 - 0.1f, COCHE_1 + 0.1f, COCHE_D0 - 0.12f, COCHE_D1), c)
        if (s == null || s.fuerza < 0.05f) return
        val planta = listOf(COCHE_0 to COCHE_D0, COCHE_1 to COCHE_D0, COCHE_1 to COCHE_D1, COCHE_0 to COCHE_D1)
        sombra(poligono(envolvente(planta.map { (a, b) -> pie(a, b) } + planta.map { (a, b) -> s.cae(a, b, suelo(a) + 1.1f).let { pie(it.x.coerceIn(COCHE_0 - 4f, COCHE_1 + 4f), it.y.coerceIn(BORDILLO, BORDILLO_LEJOS)) } })), c)
    }

    /**
     * El único coche de la calle, aparcado calle abajo junto al bordillo de enfrente: un sedán cualquiera de principios de los sesenta, de color
     * salvia desteñido con el techo claro. Da la escala, la época y la pendiente.
     */
    fun DrawScope.coche(v: VistaPsicodelia) {
        val a = COCHE_0; val z = COCHE_1; val d0 = COCHE_D0; val d1 = COCHE_D1; val largo = z - a; val en = calle((a + z) / 2f, d0, suelo((a + z) / 2f) + 0.8f); val k = CamaraPsicodelia.k(en.z)
        val chapa = lerp(C.SALVIA, C.PERLA, 0.15f); val techo = C.MOLDURA; val frente = CamaraPsicodelia.N_FACHADA; val cola = CamaraPsicodelia.N_ARRIBA_DE_LA_CUESTA; val arriba = CamaraPsicodelia.N_CIELO
        fun q(s: Float, d: Float, y: Float) = pie(a + s, d, y)
        fun cara(c: Color, n: V3, sombra: Boolean = false) = v.cara(c, n, en, enSombra = sombra)
        val vidrio = if (v.tinta) C.NEGRO else lerp(cara(C.VIDRIO, frente, true), v.l.bajo, 0.3f * v.dia)
        // Las ruedas de este lado y los bajos.
        drawPath(poligono(q(0.2f, d0, 0.18f), q(largo - 0.2f, d0, 0.18f), q(largo - 0.1f, d0, 0.45f), q(0.1f, d0, 0.45f)), cara(C.TINTA, frente, true))
        for (s in listOf(0.95f, largo - 0.85f)) { val c = q(s, d0, 0.33f); drawOval(cara(C.TINTA, frente, true), Offset(c.x - 0.32f * k, c.y - 0.35f * k), Size(0.64f * k, 0.7f * k)); drawCircle(cara(C.MOLDURA, frente), 0.14f * k, c) }
        // La caja: el costado, con su quiebro, la tapa del maletero y el capó.
        drawPath(poligono(listOf(q(0f, d0, 0.36f), q(0f, d0, 0.84f), q(1.2f, d0, 0.95f), q(3.4f, d0, 0.95f), q(largo, d0, 0.82f), q(largo, d0, 0.36f), q(largo - 0.5f, d0, 0.36f), q(largo - 0.85f, d0, 0.72f), q(largo - 1.2f, d0, 0.36f), q(1.3f, d0, 0.36f), q(0.95f, d0, 0.72f), q(0.6f, d0, 0.36f))), cara(chapa, frente))
        drawPath(poligono(q(0.05f, d0, 0.66f), q(largo, d0, 0.66f), q(largo, d0, 0.71f), q(0.05f, d0, 0.71f)), cara(C.MOLDURA, frente))
        drawPath(poligono(q(0f, d0, 0.84f), q(1.2f, d0, 0.95f), q(1.2f, d1, 0.95f), q(0f, d1, 0.84f)), cara(lerp(chapa, C.MOLDURA, 0.12f), arriba)); drawPath(poligono(q(3.4f, d0, 0.95f), q(largo, d0, 0.82f), q(largo, d1, 0.82f), q(3.4f, d1, 0.95f)), cara(chapa, arriba))
        // El habitáculo: la luna de atrás, el costado de vidrio con sus montantes y el techo claro.
        drawPath(poligono(q(1.05f, d0 + 0.1f, 0.93f), q(1.05f, d1 - 0.1f, 0.93f), q(1.6f, d1 - 0.26f, 1.44f), q(1.6f, d0 + 0.26f, 1.44f)), vidrio)
        drawPath(poligono(q(1.05f, d0 + 0.08f, 0.94f), q(3.6f, d0 + 0.08f, 0.94f), q(3f, d0 + 0.26f, 1.44f), q(1.6f, d0 + 0.26f, 1.44f)), vidrio)
        for ((x, y) in listOf(1.05f to 1.6f, 2.3f to 2.3f, 3.6f to 3f)) drawLine(cara(techo, frente), q(x, d0 + 0.08f, 0.94f), q(y, d0 + 0.26f, 1.44f), 0.09f * k)
        drawPath(poligono(q(1.5f, d0 + 0.22f, 1.44f), q(3.08f, d0 + 0.22f, 1.44f), q(3.08f, d1 - 0.22f, 1.44f), q(1.5f, d1 - 0.22f, 1.44f)), cara(techo, arriba)); drawPath(poligono(q(1.5f, d0 + 0.22f, 1.44f), q(3.08f, d0 + 0.22f, 1.44f), q(3.08f, d0 + 0.22f, 1.52f), q(1.5f, d0 + 0.22f, 1.52f)), cara(techo, frente))
        // La cola, que mira calle arriba: el parachoques y los dos pilotos.
        drawPath(poligono(q(0f, d0, 0.36f), q(0f, d1, 0.36f), q(0f, d1, 0.84f), q(0f, d0, 0.84f)), cara(chapa, cola)); drawPath(poligono(q(-0.08f, d0 - 0.03f, 0.34f), q(-0.08f, d1 + 0.03f, 0.34f), q(-0.08f, d1 + 0.03f, 0.48f), q(-0.08f, d0 - 0.03f, 0.48f)), cara(C.MOLDURA, cola))
        for (d in listOf(d0 + 0.18f, d1 - 0.18f)) drawCircle(cara(C.PUERTA, cola), 0.11f * k, q(-0.02f, d, 0.66f))
    }

    // ---------------------------------------------------------------- Los faroles

    /** Los dos faroles de la otra acera: el poste, el brazo y la luz blanco verdosa, con su halo en la niebla y su charco en la acera. */
    fun DrawScope.faroles(v: VistaPsicodelia) {
        for (s in listOf(VistaPsicodelia.FAROL_LEJOS_S, VistaPsicodelia.FAROL_S)) {
            val d = BORDILLO_LEJOS + 0.35f; val b = suelo(s); val en = calle(s, d, b + 3f); val k = CamaraPsicodelia.k(en.z)
            val abajo = pie(s, d); val arriba = p(s, d, b + VistaPsicodelia.FAROL_ALTO)
            palo(v, abajo, arriba, 0.2f * k, 0.13f * k, C.PIZARRA, en)
            val punta = p(s, d - 1.3f, b + VistaPsicodelia.FAROL_ALTO + 0.15f); val lampara = v.cara(C.PIZARRA, CamaraPsicodelia.N_FACHADA, en)
            drawLine(lampara, arriba, punta, (0.1f * k).coerceAtLeast(0.7f), StrokeCap.Round)
            if (v.tinta) continue
            val encendido = ((v.noche - 0.08f) / 0.35f).coerceIn(0f, 1f)
            drawOval(lerp(v.cara(C.PERLA, CamaraPsicodelia.N_FACHADA, en), Color(0xFFF0FFE8), encendido), Offset(punta.x - 0.34f * k, punta.y - 0.06f * k), Size(0.68f * k, 0.28f * k))
            if (encendido <= 0f) continue
            // En la niebla el halo se abre; las noches de los viernes, un poco más ancho y más blando.
            val bruma = (0.55f + 0.45f * v.niebla + (if (v.clima == Clima.NIEBLA) 0.4f else 0f)) * (if (v.humo) 1.6f else 1f)
            haloDeBruma(punta, 6.6f * k * bruma, 6f * k * bruma, C.FAROL, 0.95f * encendido); haloDeBruma(punta, 1.7f * k, 1.6f * k, C.FAROL, 1.2f * encendido)
            // El cono de luz en la niebla y el charco en el suelo.
            val charco = pie(s, d - 1.3f)
            drawPath(poligono(Offset(punta.x - 0.25f * k, punta.y), Offset(punta.x + 0.25f * k, punta.y), Offset(charco.x + 2.7f * k, charco.y), Offset(charco.x - 2.7f * k, charco.y)),
                Brush.verticalGradient(listOf(C.FAROL.copy(alpha = 0.2f * encendido * bruma), C.FAROL.copy(alpha = 0.02f)), punta.y, charco.y), blendMode = BlendMode.Plus)
            scale(3.4f, 1f, charco) { drawCircle(Brush.radialGradient(listOf(C.FAROL.copy(alpha = 0.42f * encendido), C.FAROL.copy(alpha = 0.16f * encendido), Color.Transparent), charco, 1.15f * k), 1.15f * k, charco, blendMode = BlendMode.Plus) }
        }
    }

    /** Lo que el viento trae por la calle: dos hojas de periódico y unas hojas secas. */
    fun DrawScope.papeles(v: VistaPsicodelia) {
        if (v.tinta) return
        for ((s, d, alza) in listOf(Triple(6.4f, 7.4f, 0.1f), Triple(9.6f, 9.4f, 1.3f), Triple(4.4f, 9.8f, 0.5f))) {
            val q = pie(s, d, alza); val k = CamaraPsicodelia.k(calle(s, d, 0f).z); val c = v.cara(C.MOLDURA, CamaraPsicodelia.N_CIELO, calle(s, d, suelo(s))); val w = 0.42f * k
            drawPath(Path().apply { moveTo(q.x - w, q.y); cubicTo(q.x - w * 0.4f, q.y - w * 0.9f, q.x + w * 0.2f, q.y + w * 0.1f, q.x + w, q.y - w * 0.7f); lineTo(q.x + w * 0.8f, q.y + w * 0.1f); cubicTo(q.x + w * 0.1f, q.y + w * 0.8f, q.x - w * 0.4f, q.y - w * 0.1f, q.x - w * 0.8f, q.y + w * 0.6f); close() }, c)
            drawLine(lerp(c, v.l.tono(C.SOMBRA), 0.5f), q + Offset(-w * 0.5f, -w * 0.05f), q + Offset(w * 0.6f, -w * 0.2f), 0.6f)
        }
        val az = Azar(Semilla.de(v.m.semilla("hojas"), "viento")); repeat(26) { val q = pie(az.entre(3f, 26f), az.entre(5.4f, 12.4f), az.entre(0f, 0.5f)); drawLine(v.l.tono(lerp(C.OCRE, C.PUERTA, az.entre(0f, 0.6f))), q, q + Offset(az.entre(1.2f, 2.6f), az.entre(-1f, 0.4f)), 1.1f, StrokeCap.Round) }
    }

    // ---------------------------------------------------------------- Lo mojado

    /** El asfalto mojado (la lluvia o el rocío de la niebla): devuelve la claridad del cielo y las luces de las ventanas. */
    fun DrawScope.humedad(v: VistaPsicodelia) {
        if (v.tinta) { with(TintaPsicodelia) { reflejos(v) }; return }
        if (v.mojado <= 0.05f) return
        val az = Azar(Semilla.de("psicodelia", "mojado")); val k = v.mojado
        for (i in 0..13) { val q = pie(az.entre(5f, 40f), az.entre(5.4f, 12f)); mancha(q, az.entre(14f, 34f), az.entre(1f, 2.4f), lerp(v.l.bajo, v.l.medio, 0.4f), 0.3f * k) }
        if (k > 0.8f) {
            // Con el asfalto empapado, cada casa se repite hacia abajo, deshecha; y en los baches, charcos con el cielo dentro.
            for ((h, c) in CasasPsicodelia.FILA.map { it to CasasPsicodelia.muroDeHoy(v, it) }) {
                val a = pie(h.s0, BORDILLO_LEJOS); val b = pie(h.s1, BORDILLO_LEJOS); val alto = 0.55f * (a.y - 60f).coerceIn(30f, 110f) * 0.45f
                drawPath(poligono(a, b, b + Offset(0f, alto * 0.7f), a + Offset(0f, alto)), Brush.verticalGradient(listOf(v.cara(c, CamaraPsicodelia.N_FACHADA, calle(h.medio, FACHADA, h.base + 3f)).copy(alpha = 0.42f * k), Color.Transparent), b.y, a.y + alto))
            }
            for ((s, d, r) in listOf(Triple(5.5f, 6.6f, 1.1f), Triple(9.4f, 8.6f, 1.2f), Triple(14.5f, 6.9f, 1.4f), Triple(4.2f, 10.4f, 0.8f))) { val q = pie(s, d); val e = CamaraPsicodelia.k(calle(s, d, 0f).z) * r; drawOval(lerp(v.l.medio, v.l.bajo, 0.55f).copy(alpha = 0.38f * k), Offset(q.x - e, q.y - e * 0.17f), Size(2f * e, 0.34f * e)); drawOval(lerp(v.l.bajo, Color.White, 0.2f).copy(alpha = 0.24f * k), Offset(q.x - e * 0.7f, q.y - e * 0.13f), Size(1.1f * e, 0.12f * e)) }
        }
        if (v.noche < 0.3f) return
        val f = pie(VistaPsicodelia.FAROL_S, BORDILLO_LEJOS - 1f); reflejoMojado(f, 40f, 10f, C.FAROL, 0.75f * k * v.noche, az)
        val g = pie(VistaPsicodelia.FAROL_LEJOS_S, BORDILLO_LEJOS - 1f); reflejoMojado(g, 26f, 6f, C.FAROL, 0.6f * k * v.noche, az)
        if (v.david) { val w = pie(9f, BORDILLO_LEJOS - 0.4f); reflejoMojado(w, 34f, 15f, C.VENTANA, 0.7f * k * v.noche, az) }
    }
}
