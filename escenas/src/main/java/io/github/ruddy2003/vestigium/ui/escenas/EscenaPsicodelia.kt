package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.graphics.drawscope.DrawScope
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Luces
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.grano
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.tiempoVivo
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.Semilla

/**
 * **Psicodelia: la calle Page** (tanda S24), en San Francisco, de 1965 a 1969: la cuesta donde vive David, dibujante de carteles, vista
 * desde la escalera de entrada de una casa de la otra acera. Cinco masas: el **primer plano** oscuro y cálido (el rellano y los
 * peldaños de madera gastada, el pilar del pasamanos, el poste de los carteles y el alero que enmarcan); **la casa de la señora
 * Petrakis**, la grande y clara, con la ventana de David en el primer piso; **la fila que baja** en escalón hasta la esquina; **la
 * lejanía**, con los árboles del Panhandle, la ladera de enfrente y la loma; y **el cielo**, con la niebla que entra por la loma.
 *
 * La calle no tiene agua: la superficie con profundidad es **la niebla en capas**, y, cuando llueve o hay rocío, el asfalto
 * mojado de la cuesta. **Fase 1 (las manchas):** faltan el detalle, los climas, las señales de los días, los objetos, la
 * banderita y el gato.
 */
object EscenaPsicodelia : EscenaVida {
    override val vidas = listOf("cartelista")

    /** La franja del fondo del teléfono: la casa de la señora Petrakis. */
    override val franjaFondo: Float get() = 0.6f

    // ---------------------------------------------------------------- Lo que cuenta la ficha

    /**
     * La niebla que ha entrado, de 0 a 1: la del día de niebla, toda; los demás, la de cada hora: de mañana tapa media loma, a
     * mediodía se retira y al atardecer vuelve por encima de los tejados. En verano, más que el resto del año. **[Aproximación]**
     */
    fun niebla(m: Momento): Float {
        if (m.ficha.clima == Clima.NIEBLA) return 1f
        val h = m.hora.toFloat(); val i = HORAS_NIEBLA.indexOfLast { it.first <= h }.coerceIn(0, HORAS_NIEBLA.size - 2)
        val a = HORAS_NIEBLA[i]; val b = HORAS_NIEBLA[i + 1]
        val base = a.second + (b.second - a.second) * ((h - a.first) / (b.first - a.first)).coerceIn(0f, 1f)
        val mes = m.ficha.dia.substring(5, 7).toInt()
        val epoca = when (mes) { 6, 7, 8 -> 1f; 5, 9 -> 0.85f; else -> 0.7f }
        return base * epoca * (if (m.ficha.clima == Clima.LLUVIA || m.ficha.clima == Clima.TORMENTA || m.ficha.clima == Clima.VIENTO) 0.6f else 1f)
    }
    private val HORAS_NIEBLA = listOf(0f to 0.7f, 5f to 0.85f, 7f to 0.72f, 10f to 0.4f, 13f to 0.2f, 16f to 0.26f, 17.5f to 0.5f, 18.6f to 0.84f, 19.8f to 0.92f, 21f to 0.72f, 24f to 0.7f)

    /** Lo mojado del asfalto, de 0 a 1: con lluvia, todo; con niebla, el rocío; de madrugada y de noche en verano, un poco. */
    fun mojado(m: Momento): Float = when (m.ficha.clima) {
        Clima.LLUVIA, Clima.TORMENTA -> 1f
        Clima.NIEBLA -> 0.55f
        else -> if (m.hora >= 20.0 || m.hora < 8.0) 0.95f * niebla(m) else 0f
    }

    /** La ventana del cuarto de David, en el primer piso: encendida de tarde y de noche; a oscuras mientras está en Monterey. */
    fun ventanaDeDavid(m: Momento): Boolean = m.estado != "monterey" && (m.hora >= 15.0 || m.hora < 3.0)

    /** Las noches de tinta (de 20 a 4 h): el cuadro entero, a la manera del cartel. */
    fun deTinta(m: Momento): Boolean = m.con("noche_tinta") && (m.hora >= 20.0 || m.hora < 4.0)

    /**
     * Las luces de este cuadro **[Aproximación]**: las de siempre, con el sol y la luna corridos de sitio. Se mira hacia donde
     * se pone el sol, así que el disco solo se pinta a última hora, a la izquierda, sobre la loma; el resto del día queda a la
     * espalda. La luna, a la izquierda también, que a la derecha la taparían las casas.
     */
    fun luces(m: Momento): Luces = m.luces().run {
        val h = m.hora.toFloat(); val seVe = h > 16.8f && h < 20.5f
        Luces(alto = alto, medio = medio, bajo = bajo, ambiente = ambiente, bruma = bruma, brumaFuerza = brumaFuerza,
            solX = if (seVe) 0.2f + 0.022f * (20.4f - h) else solX, solAltura = if (seVe) solAltura else if (h > 5.6f && h < 20.4f) 1.3f else solAltura,
            solColor = solColor, solFuerza = solFuerza, lunaX = 0.36f - (0.80f - lunaX) * 0.5f, lunaAltura = lunaAltura + 0.12f,
            estrellas = estrellas, noche = noche, nublado = nublado, eclipse = eclipse)
    }

    // ---------------------------------------------------------------- El cuadro

    override fun DrawScope.quieta(m: Momento) {
        val v = VistaPsicodelia(m)
        with(LejosPsicodelia) { firmamento(v); loma(v); ladera(v); arboles(v) }
        with(CallePsicodelia) { suelo(v); sombras(v) }
        with(CasasPsicodelia) { fila(v) }
        with(CallePsicodelia) { sombrasEnLasFachadas(v); faroles(v); humedad(v) }
        with(CercaPsicodelia) { cables(v); rellano(v); poste(v); alero(v) }
        if (v.tinta) with(TintaPsicodelia) { bandas(v) }
        grano(Azar(Semilla.de("psicodelia", "grano")), 0.6f + 0.4f * v.r.dia)
    }

    override fun seMueve(m: Momento): Boolean = io.github.ruddy2003.vestigium.ui.escenas.paisaje.seMueve(m.ficha.clima)

    override fun DrawScope.viva(m: Momento, reloj: Float) = tiempoVivo(luces(m), m.ficha.clima, reloj, CamaraPsicodelia.H, m.semilla("vivo"))

    // ---------------------------------------------------------------- El gato (los sitios, para reservarlos; se afinan con él)

    override fun anclas(m: Momento): List<Ancla> = listOf(
        Ancla(TipoAncla.SUELO, 176f, 274f, hasta = 252f),
        Ancla(TipoAncla.OBJETO, 292f, 253f),
        Ancla(TipoAncla.MIRADOR, 262f, 231f),
        Ancla(TipoAncla.ABRIGO, 250f, 272f),
    )
}
