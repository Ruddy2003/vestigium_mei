package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.graphics.drawscope.DrawScope
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.grano
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.tiempoQuieto
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.tiempoVivo
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Semilla

/**
 * **Frente exterior: el puerto de Halde**, visto desde el patio del desguace de Brun (tanda S23), donde trabaja Tadeo, del
 * Frente. Cinco masas: el **primer plano** oscuro (la plancha cortada, el banco y la grúa que enmarca); **el casco del año**
 * en su grada, claro, que es lo que manda y lo que el calendario se va comiendo; **el barrio de ladrillo** al otro lado de la
 * dársena, con la relojería, el taller y la Prefectura; **la Cresta** con el radar, y las lomas de escoria; y **el cielo**,
 * con sitio para el crucero de anillo.
 *
 * **Hoja de manchas (fase 1):** están las masas, la luz y el color; falta el detalle, los objetos, las señales de los días y
 * lo que se mueve.
 */
object EscenaFrente : EscenaVida {
    override val vidas = listOf("agente_red")

    override fun DrawScope.quieta(m: Momento) {
        val v = VistaFrente(m)
        with(LejosFrente) { cielo(v); crucero(v); cresta(v); lomas(v); mar(v); muelle(v) }
        with(PuebloFrente) { pueblo(v) }
        tiempoQuieto(v.l, v.clima, CamaraFrente.H, m.semilla("tiempo"))
        with(PatioFrente) { suelo(v); darsena(v) }
        with(CascoFrente) { grada(v) }
        with(PatioFrente) { sombras(v) }
        with(CascoFrente) { casco(v) }
        with(PatioFrente) { penumbra(v); plancha(v); bombona(v); banco(v); lampara(v); grua(v) }
        grano(Azar(Semilla.de("frente", "grano")), 0.6f + 0.4f * v.r.dia)
    }

    override fun DrawScope.viva(m: Momento, reloj: Float) {
        tiempoVivo(m.luces(), m.ficha.clima, reloj, CamaraFrente.H, m.semilla("tiempo"))
    }

    override fun seMueve(m: Momento): Boolean = io.github.ruddy2003.vestigium.ui.escenas.paisaje.seMueve(m.ficha.clima)

    /** Los sitios del gato: el suelo del patio, entre la bombona y el banco, y el borde de la dársena. */
    override fun anclas(m: Momento): List<Ancla> = listOf(Ancla(TipoAncla.SUELO, 150f, 262f, 232f), Ancla(TipoAncla.SUELO, 214f, 214f))
}
