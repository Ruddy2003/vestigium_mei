package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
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
    private fun losa(s0: Float, s1: Float, d0: Float, d1: Float): Path = poligono(pie(s0, d0), pie(s1, d0), pie(s1, d1), pie(s0, d1))

    fun DrawScope.suelo(v: VistaPsicodelia) {
        // El llano del cruce, al pie de la cuesta.
        val llano = v.cara(C.ASFALTO, CamaraPsicodelia.N_CIELO, calle(FIN + 6f, 9f, suelo(FIN)), mate = 0.4f)
        drawPath(poligono(pie(FIN, -30f), pie(FIN, 60f), calle(FIN + 11f, 60f, suelo(FIN)).let { p(it) }, calle(FIN + 11f, -30f, suelo(FIN)).let { p(it) }), llano)
        drawPath(poligono(p(FIN + 11f, -30f, suelo(FIN)), p(FIN + 11f, 60f, suelo(FIN)), p(FIN + 13.5f, 60f, suelo(FIN)), p(FIN + 13.5f, -30f, suelo(FIN))),
            v.cara(C.ACERA, CamaraPsicodelia.N_CIELO, calle(FIN + 12f, 9f, suelo(FIN))))
        // La cuesta, en tramos: cada uno con su distancia, para que la niebla se lo vaya llevando.
        val cortes = listOf(-13f, -4f, 1f, 5f, 9f, 13f, 18f, 24f, 31f, 38f, FIN)
        for (i in cortes.size - 2 downTo 0) {
            val a = cortes[i]; val b = cortes[i + 1] + if (i < cortes.size - 2) 0.15f else 0f; val c = calle((a + b) / 2f, 8.6f, suelo((a + b) / 2f))
            fun tono(q: Color, d: Float) = v.cara(q, N_SUELO, calle((a + b) / 2f, d, suelo((a + b) / 2f)))
            val cerca = if (b < 2f) 4f else BORDILLO
            drawPath(losa(a, b, cerca.coerceAtMost(BORDILLO), BORDILLO_LEJOS), v.cara(C.ASFALTO, N_SUELO, c, mate = 0.4f))
            if (a < 38f) {
                drawPath(losa(a, b.coerceAtMost(40.3f), BORDILLO_LEJOS, FACHADA + 0.6f), tono(C.ACERA, 14.5f))
                if (b > 1f) drawPath(losa(a.coerceAtLeast(1f), b.coerceAtMost(40.3f), 0.4f, BORDILLO), tono(C.ACERA, 2.5f))
            }
        }
        // Los bordillos: el de enfrente enseña el canto; el de acá, solo el filo.
        val canto = v.cara(lerp(C.ACERA, C.ASFALTO, 0.6f), CamaraPsicodelia.N_FACHADA, calle(10f, BORDILLO_LEJOS, suelo(10f)))
        drawPath(poligono(pie(-6f, BORDILLO_LEJOS), pie(40.3f, BORDILLO_LEJOS), pie(40.3f, BORDILLO_LEJOS, 0.17f), pie(-6f, BORDILLO_LEJOS, 0.17f)), lerp(canto, v.l.tono(C.TINTA), 0.25f))
        drawLine(v.cara(lerp(C.ACERA, C.MOLDURA, 0.5f), N_SUELO, calle(9f, BORDILLO, suelo(9f))), pie(1.4f, BORDILLO), pie(40.3f, BORDILLO), 1.1f, StrokeCap.Round)
        if (v.tinta) return
        // La calzada gastada: las rodadas, más claras, y una mancha larga de aceite junto al bordillo.
        for (d in listOf(6.6f, 8.2f, 9.6f, 11.2f)) drawPath(poligono(pie(2f, d), pie(45f, d), pie(45f, d + 0.5f), pie(2f, d + 0.5f)), v.cara(lerp(C.ASFALTO, C.ACERA, 0.35f), N_SUELO, calle(16f, d, suelo(16f)), mate = 0.5f).copy(alpha = 0.3f))
        // La claridad del cielo que resbala por la cuesta, hacia lo lejos.
        drawPath(losa(18f, 45f, BORDILLO, BORDILLO_LEJOS), lerp(v.l.bajo, v.l.bruma, 0.4f).copy(alpha = 0.06f + 0.26f * v.mojado))
    }

    // ---------------------------------------------------------------- Las sombras

    /** Los tejados de las casas de esta acera, que no se ven: (s, alto sobre su acera), de calle arriba a calle abajo. */
    private val TEJADOS = buildList {
        var s = -64f; var i = 0
        while (s < 70f) {
            val b = suelo(s + 3.6f); val alto = listOf(9.4f, 11f, 8.6f, 10.2f)[i % 4]
            if (i % 4 == 1) { add(Offset(s, b + alto - 2.6f)); add(Offset(s + 3.4f, b + alto)); add(Offset(s + 6.8f, b + alto - 2.6f)) } else { add(Offset(s, b + alto)); add(Offset(s + 6.8f, b + alto)) }
            add(Offset(s + 6.9f, b + 5f)); add(Offset(s + 7.4f, b + 5f)); s += 7.5f; i++
        }
    }

    fun DrawScope.sombras(v: VistaPsicodelia) {
        if (v.tinta) return
        val s = v.sol
        capaSombra(v.r) { c ->
            // La sombra de nuestra fila de casas, en el suelo.
            if (s.d < -0.08f) {
                val borde = TEJADOS.map { q -> s.cae(q.x, -0.5f, q.y).let { Offset(it.x, it.y.coerceAtMost(FACHADA + 0.5f)) } }.filter { it.x > -12f && it.x < 60f }
                if (borde.size > 2) sombra(poligono(borde.map { pie(it.x.coerceIn(-6f, FIN), it.y.coerceAtLeast(1f)) } + pie(FIN, 0.5f) + pie(1.2f, 0.5f)), c)
            } else for (h in CasasPsicodelia.FILA) {
                // El sol de última hora viene de calle abajo: las casas de enfrente se tumban unas sobre otras y sobre su acera.
                val a = s.cae(h.s0, FACHADA, h.base + h.cornisa); val b = s.cae(h.s1, FACHADA, h.base + h.cornisa)
                sombra(poligono(listOf(Offset(h.s0, FACHADA), Offset(a.x, a.y), Offset(b.x, b.y), Offset(h.s1, FACHADA)).map { pie(it.x.coerceIn(-6f, FIN), it.y.coerceIn(4.7f, FACHADA)) }), c)
            }
            // El pie de las casas: la sombra de lo que toca el suelo.
            for (h in CasasPsicodelia.FILA) sombra(losa(h.s0, h.s1, FACHADA - 0.9f, FACHADA + 0.4f), c.copy(alpha = 0.6f))
        }
        if (v.noche > 0.4f) { // De noche, al pie de las casas y bajo las escaleras no llega la luz.
            capaSombra(io.github.ruddy2003.vestigium.ui.escenas.paisaje.rayoFijo(0.2f, 40f, 0.6f * v.noche, C.SOMBRA)) { c -> for (h in CasasPsicodelia.FILA) sombra(losa(h.s0, h.s1, FACHADA - 0.7f, FACHADA + 0.4f), c) }
            // Y cada farol tumba la sombra de las escaleras que tiene al lado.
            capaSombra(io.github.ruddy2003.vestigium.ui.escenas.paisaje.rayoFijo(0.2f, 40f, 0.7f * v.noche, C.SOMBRA)) { c ->
                for ((f, casas) in listOf(VistaPsicodelia.FAROL_S to CasasPsicodelia.FILA.subList(1, 4), VistaPsicodelia.FAROL_LEJOS_S to CasasPsicodelia.FILA.subList(4, 5))) for (h in casas) {
                    val planta = listOf(Offset(h.puerta - 0.95f, 13.5f), Offset(h.puerta + 0.95f, 13.5f), Offset(h.puerta - 0.95f, 15.5f), Offset(h.puerta + 0.95f, 15.5f)); val luz = Offset(f, BORDILLO_LEJOS - 0.9f)
                    val lejos = planta.map { q -> val u = q - luz; q + u * (1.15f / (VistaPsicodelia.FAROL_ALTO - 1.15f) * 1.6f) }
                    sombra(poligono(envolvente((planta + lejos).map { pie(it.x, it.y.coerceAtMost(FACHADA)) })), c)
                }
            }
        }
    }

    /** La misma sombra de esta acera, subida a las fachadas de enfrente: por la mañana, el sol solo toca lo alto. */
    fun DrawScope.sombrasEnLasFachadas(v: VistaPsicodelia) {
        if (v.tinta) return
        val s = v.sol
        val borde = TEJADOS.mapNotNull { s.enFachada(it.x, -0.5f, it.y) }.filter { it.x > -8f && it.x < 48f }
        if (borde.size < 3 || borde.all { q -> q.y < suelo(q.x) }) return
        // La luz es más corta hacia el suelo: todo lo que queda por debajo del borde.
        capaSombra(v.r, 0.92f) { c -> clipPath(CasasPsicodelia.SILUETAS) { sombra(FormasPsicodelia.plano(FACHADA - 0.4f, borde + Offset(borde.last().x, -12f) + Offset(borde.first().x, -12f)), c) } }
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
            val bruma = 0.55f + 0.45f * v.niebla
            haloDeBruma(punta, 6.6f * k * bruma, 6f * k * bruma, C.FAROL, 0.95f * encendido); haloDeBruma(punta, 1.7f * k, 1.6f * k, C.FAROL, 1.2f * encendido)
            // El cono de luz en la niebla y el charco en el suelo.
            val charco = pie(s, d - 1.3f)
            drawPath(poligono(Offset(punta.x - 0.25f * k, punta.y), Offset(punta.x + 0.25f * k, punta.y), Offset(charco.x + 2.7f * k, charco.y), Offset(charco.x - 2.7f * k, charco.y)),
                Brush.verticalGradient(listOf(C.FAROL.copy(alpha = 0.2f * encendido * bruma), C.FAROL.copy(alpha = 0.02f)), punta.y, charco.y), blendMode = BlendMode.Plus)
            scale(3.4f, 1f, charco) { drawCircle(Brush.radialGradient(listOf(C.FAROL.copy(alpha = 0.42f * encendido), C.FAROL.copy(alpha = 0.16f * encendido), Color.Transparent), charco, 1.15f * k), 1.15f * k, charco, blendMode = BlendMode.Plus) }
        }
    }

    // ---------------------------------------------------------------- Lo mojado

    /** El asfalto mojado (la lluvia o el rocío de la niebla): devuelve la claridad del cielo y las luces de las ventanas. */
    fun DrawScope.humedad(v: VistaPsicodelia) {
        if (v.mojado <= 0.05f || v.tinta) return
        val az = Azar(Semilla.de("psicodelia", "mojado")); val k = v.mojado
        for (i in 0..13) { val q = pie(az.entre(5f, 40f), az.entre(5.4f, 12f)); mancha(q, az.entre(14f, 34f), az.entre(1f, 2.4f), lerp(v.l.bajo, v.l.medio, 0.4f), 0.3f * k) }
        if (v.noche < 0.3f) return
        val f = pie(VistaPsicodelia.FAROL_S, BORDILLO_LEJOS - 1f); reflejoMojado(f, 40f, 10f, C.FAROL, 0.75f * k * v.noche, az)
        val g = pie(VistaPsicodelia.FAROL_LEJOS_S, BORDILLO_LEJOS - 1f); reflejoMojado(g, 26f, 6f, C.FAROL, 0.6f * k * v.noche, az)
        if (v.david) { val w = pie(9f, BORDILLO_LEJOS - 0.4f); reflejoMojado(w, 34f, 15f, C.VENTANA, 0.7f * k * v.noche, az) }
    }
}
