package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.graphics.drawscope.DrawScope
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.grano
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.tiempoQuieto
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.tiempoVivo
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.FichaDelDia
import io.github.ruddy2003.vestigium.vidas.Semilla
import java.time.LocalDate

/**
 * **Frente exterior: el puerto de Halde**, visto desde el patio del desguace de Brun (tanda S23), donde trabaja Tadeo, del
 * Frente. Cinco masas: el **primer plano** oscuro (el trozo de casco, la chapa cortada, el banco y la grúa que enmarca); **el
 * casco del año** en su grada, claro, que es lo que manda y lo que el calendario se va comiendo; **el barrio de ladrillo** al
 * otro lado de la dársena, con el mercado, la relojería, el taller y la Prefectura; **la Cresta** con el radar, y las lomas
 * de escoria; y **el cielo**, con las patrulleras y, un año, el crucero de anillo.
 */
object EscenaFrente : EscenaVida {
    override val vidas = listOf("agente_red")

    // ---------------------------------------------------------------- Lo que dice el cuento

    /** La estación de radar de la Cresta, según el arco `radar`. */
    enum class Radar { NADA, ENCENDIDA, CIEGA }

    /** La tienda de Odila, según el arco `relojeria`: la relojería, el hueco quemado y el taller de radios de Lis. */
    enum class Relojeria { ABIERTA, QUEMADA, RADIOS }

    fun radar(m: Momento): Radar = m.arco("radar").let { when { it <= 0f -> Radar.NADA; it < 0.75f -> Radar.CIEGA; else -> Radar.ENCENDIDA } }
    fun relojeria(m: Momento): Relojeria = m.arco("relojeria").let { when { it <= 0f -> Relojeria.ABIERTA; it > 0.6f -> Relojeria.QUEMADA; else -> Relojeria.RADIOS } }
    fun crucero(m: Momento): Boolean = m.arco("crucero") > 0.5f

    /** Cuántas patrulleras se ven, según la `ocupacion`: una de siempre, y hasta cuatro. */
    fun patrulleras(m: Momento): Int = m.arco("ocupacion").let { when { it < 0.4f -> 1; it < 0.6f -> 2; it < 0.9f -> 3; else -> 2 } }

    /**
     * La ventana del cuarto de Tadeo: encendida en la ventana de transmisión, de 23 a 2; a oscuras mientras anda escondido o en
     * la Cresta, y la noche del golpe, que se para el puerto.
     */
    fun ventanaDeTadeo(m: Momento): Boolean = m.estado.isEmpty() && !m.con("golpe") && (m.hora >= 23.0 || m.hora < 2.0)

    /** Qué parte de las ventanas del barrio está encendida a esta hora de la noche: pocas de madrugada, ninguna con toque de queda o con el puerto parado. */
    fun ventanasDelBarrio(m: Momento): Float = when {
        m.con("golpe") || m.con("toque") && (m.hora >= 22.0 || m.hora < 5.0) -> 0f
        m.con("fiesta") || m.con("lamparas") || m.con("hogueras") -> 0.85f
        m.hora >= 23.0 || m.hora < 5.0 -> 0.16f
        else -> 0.62f
    }

    // ---------------------------------------------------------------- La nieve

    /**
     * La nieve en el suelo, de 0 a 1 **[Aproximación]**, que no tiene arco: la de hoy o la de los cuatro días de antes, que en
     * pleno invierno aguanta y en marzo y noviembre se va pronto. La lluvia la funde.
     */
    fun nieveEnElSuelo(m: Momento): Float {
        val hoy = LocalDate.parse(m.ficha.dia); val dura = when (hoy.monthValue) { 12, 1, 2 -> 1f; 3, 11 -> 0.45f; else -> 0f }
        var n = if (m.ficha.clima == Clima.NIEVE) 0.85f else 0f
        if (dura > 0f) for (k in 1..4) if (FichaDelDia.de(hoy.minusDays(k.toLong()).toString(), m.ficha.vida)?.clima == Clima.NIEVE) n = maxOf(n, dura * (0.95f - 0.18f * k))
        return (if (m.ficha.clima == Clima.LLUVIA || m.ficha.clima == Clima.TORMENTA) n * 0.4f else n).coerceIn(0f, 1f)
    }

    // ---------------------------------------------------------------- El cuadro

    override fun DrawScope.quieta(m: Momento) {
        val v = VistaFrente(m)
        with(LejosFrente) { cielo(v) }
        with(NavesFrente) { if (v.crucero) crucero(v); patrulleras(v) }
        with(LejosFrente) { if (v.crucero) nubesDelCrucero(v); cresta(v); lomas(v); mar(v); muelle(v) }
        with(PuebloFrente) { pueblo(v) }
        tiempoQuieto(v.l, v.clima, CamaraFrente.H, m.semilla("tiempo"))
        with(PatioFrente) { suelo(v); darsena(v) }
        with(GradaFrente) { grada(v) }
        with(PatioFrente) { via(v); sombras(v); charco(v) }
        with(GradaFrente) { detras(v) }
        with(CascoFrente) { casco(v) }
        with(GradaFrente) { delante(v) }
        with(CercaFrente) { penumbra(v); cosas(v); grua(v) }
        grano(Azar(Semilla.de("frente", "grano")), 0.6f + 0.4f * v.r.dia)
    }

    override fun DrawScope.viva(m: Momento, reloj: Float) {
        tiempoVivo(m.luces(), m.ficha.clima, reloj, CamaraFrente.H, m.semilla("tiempo"))
    }

    override fun seMueve(m: Momento): Boolean = io.github.ruddy2003.vestigium.ui.escenas.paisaje.seMueve(m.ficha.clima)

    /** Los sitios del gato: el suelo del patio, entre la chapa apilada y el banco, y el borde de la dársena. */
    override fun anclas(m: Momento): List<Ancla> = listOf(Ancla(TipoAncla.SUELO, 126f, 264f, 238f), Ancla(TipoAncla.SUELO, 214f, 214f))
}
