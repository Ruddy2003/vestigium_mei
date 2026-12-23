package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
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
 * mojado de la cuesta. Las noches de los viernes (`humo`), un cambio leve; las de `noche_tinta`, el cuadro entero se imprime como un
 * cartel ([TintaPsicodelia]). El objeto del día va en la tapa del cajón ([ObjetosPsicodelia]); la banderita es una prueba de cartel
 * ([BanderitaPsicodelia]), y el gato, el atigrado naranja de la ciudad ([PELAJE_PSICODELIA]).
 *
 * El otro cuadro del tema es **la sala de baile** ([SalaPsicodelia], tanda S25), que entra de 20 a 2 h las noches de baile ([cuadro]).
 */
object EscenaPsicodelia : EscenaVida {
    override val vidas = listOf("cartelista")

    /**
     * La franja del fondo del teléfono ([franjaFondo]): la casa de la señora Petrakis entera, con la ventana de David (en un teléfono de 1080 × 2400, de
     * x = 198 a 326). Comprobada con los objetos y el gato: el fondo no lleva gato, y el objeto del día asoma por la derecha, cortado; para dejarlo fuera
     * habría que bajar a 0.6, y la casa perdería la puerta.
     */
    override val franjaFondo: Float get() = 0.69f

    /** El cuadro de cada momento: la sala, a sus horas y en sus noches; si no, la calle. */
    enum class Cuadro { CALLE, SALA }
    fun cuadro(m: Momento): Cuadro = if (SalaPsicodelia.toca(m)) Cuadro.SALA else Cuadro.CALLE

    // ---------------------------------------------------------------- Lo que cuenta la ficha

    /**
     * La niebla que ha entrado, de 0 a 1: la del día de niebla, toda; los demás, la de cada hora: de mañana tapa media loma, a
     * mediodía se retira y al atardecer vuelve por encima de los tejados. En verano, más que el resto del año; en septiembre y octubre, los meses
     * cálidos de aquí, casi nada. **[Aproximación]**
     */
    fun niebla(m: Momento): Float {
        if (m.ficha.clima == Clima.NIEBLA) return 1f
        val h = m.hora.toFloat(); val i = HORAS_NIEBLA.indexOfLast { it.first <= h }.coerceIn(0, HORAS_NIEBLA.size - 2)
        val a = HORAS_NIEBLA[i]; val b = HORAS_NIEBLA[i + 1]
        val base = a.second + (b.second - a.second) * ((h - a.first) / (b.first - a.first)).coerceIn(0f, 1f)
        val mes = m.ficha.dia.substring(5, 7).toInt()
        val epoca = when (mes) { 6, 7, 8 -> 1f; 5 -> 0.85f; 9, 10 -> 0.5f; else -> 0.65f }
        return base * epoca * (if (m.ficha.clima == Clima.LLUVIA || m.ficha.clima == Clima.TORMENTA || m.ficha.clima == Clima.VIENTO) 0.6f else 1f)
    }
    private val HORAS_NIEBLA = listOf(0f to 0.7f, 5f to 0.85f, 7f to 0.72f, 10f to 0.4f, 13f to 0.2f, 16f to 0.26f, 17.5f to 0.5f, 18.6f to 0.84f, 19.8f to 0.92f, 21f to 0.72f, 24f to 0.7f)

    /** Lo verde que está la loma, de 0 (dorada y seca, de julio a octubre) a 1 (verde, con las lluvias del invierno). **[Aproximación]** */
    fun verdor(m: Momento): Float {
        val mes = m.ficha.dia.substring(5, 7).toInt(); val k = (m.ficha.dia.substring(8, 10).toInt() - 1) / 31f
        return VERDOR[mes - 1] + (VERDOR[mes % 12] - VERDOR[mes - 1]) * k
    }
    private val VERDOR = listOf(0.9f, 1f, 1f, 1f, 0.75f, 0.4f, 0.12f, 0f, 0f, 0f, 0.1f, 0.5f)

    /** Lo mojado del asfalto, de 0 a 1: con lluvia, todo; con niebla, el rocío; de madrugada y de noche en verano, un poco. */
    fun mojado(m: Momento): Float = when (m.ficha.clima) {
        Clima.LLUVIA, Clima.TORMENTA -> 1f
        Clima.NIEBLA -> 0.55f
        else -> if (m.hora >= 20.0 || m.hora < 8.0) 0.95f * niebla(m) else 0f
    }

    /**
     * La ventana del cuarto de David, en el primer piso: encendida de tarde y de noche; los días de `radio`, también de madrugada; a oscuras
     * mientras está en Monterey.
     */
    fun ventanaDeDavid(m: Momento): Boolean = m.estado != "monterey" && (m.hora >= 15.0 || m.hora < 3.0 || m.con("radio") && m.hora < 6.5)

    /** Las letras del escaparate de la lavandería: ninguna hasta que David las pinta (`rotulo`), en junio de 1965; ese día, nuevas; después, las mismas, apagadas. */
    enum class Rotulo { NADA, NUEVO, VIEJO }
    fun rotulo(m: Momento): Rotulo = when {
        m.con("rotulo") -> Rotulo.NUEVO
        m.ficha.temporada > 1 || m.ficha.dia.substring(5) > "06-26" -> Rotulo.VIEJO
        else -> Rotulo.NADA
    }

    /** La tienda de carteles de la esquina: cierra el 30 de agosto de 1969 (`cerrado`) y así se queda hasta que acaba la temporada. */
    fun tiendaCerrada(m: Momento): Boolean = m.con("cerrado") || m.ficha.temporada == 5 && m.ficha.dia.substring(5) >= "08-30"

    /** Las noches de los viernes (`humo`), de 20 a 4 h. */
    fun deHumo(m: Momento): Boolean = m.con("humo") && (m.hora >= 20.0 || m.hora < 4.0)

    /** Lo que el cuento cambia hoy en el cuadro. */
    enum class Senal { CARTEL_NUEVO, ROTULO_NUEVO, RADIO, BANDERINES, MUDANZA, LUZ_NEGRA, ANDAMIO, TABLAS, LUCES, HUMO, TINTA }
    fun senales(m: Momento): Set<Senal> = buildSet {
        for ((clave, senal) in listOf("carteles" to Senal.CARTEL_NUEVO, "rotulo" to Senal.ROTULO_NUEVO, "radio" to Senal.RADIO, "parque" to Senal.BANDERINES, "mudanza" to Senal.MUDANZA,
            "luz_negra" to Senal.LUZ_NEGRA, "pintura" to Senal.ANDAMIO, "cerrado" to Senal.TABLAS, "fiesta" to Senal.LUCES)) if (m.con(clave)) add(senal)
        if (deHumo(m)) add(Senal.HUMO)
        if (deTinta(m)) add(Senal.TINTA)
    }

    /** Cuántos carteles hay en el poste, de 0 a 5, según el arco `carteles`; el nuevo de hoy va aparte. */
    fun cartelesDelPoste(m: Momento): Int = m.arco("carteles").let { if (it <= 0.01f) 0 else kotlin.math.ceil(it * 5f - 0.05f).toInt().coerceIn(1, 5) }

    /** Las noches de tinta (de 20 a 4 h): el cuadro entero, a la manera del cartel. */
    fun deTinta(m: Momento): Boolean = m.con("noche_tinta") && (m.hora >= 20.0 || m.hora < 4.0)

    /**
     * Las luces de este cuadro **[Aproximación]**: las de siempre, con el sol y la luna corridos de sitio. Se mira hacia donde
     * se pone el sol, así que el disco solo se pinta a última hora, a la izquierda, sobre la loma; el resto del día queda a la
     * espalda. La luna, a la izquierda también, que a la derecha la taparían las casas.
     */
    fun luces(m: Momento): Luces = m.luces().run {
        val h = m.hora.toFloat(); val seVe = h > 16.8f && h < 20.5f
        // El cielo de una foto de los setenta: el azul, con menos croma y más tibio cuanto más cerca del horizonte.
        val foto = (1f - 1.6f * noche).coerceIn(0f, 1f) * (((h - 7.5f) / 2.5f).coerceIn(0f, 1f) * ((18.5f - h) / 2f).coerceIn(0f, 1f))
        val mes = m.ficha.dia.substring(5, 7).toInt(); val tibio = if (mes == 9 || mes == 10) 0.35f * foto else 0f // el sol de septiembre
        fun sepia(c: Color, cuanto: Float, tinte: Color): Color { val g = 0.3f * c.red + 0.59f * c.green + 0.11f * c.blue; return lerp(lerp(c, Color(g, g, g), 0.55f * cuanto), Color((tinte.red * g / 0.8f).coerceAtMost(1f), (tinte.green * g / 0.8f).coerceAtMost(1f), (tinte.blue * g / 0.8f).coerceAtMost(1f)), 0.5f * cuanto) }
        Luces(alto = sepia(alto, 0.62f * foto, TIBIO_ALTO), medio = sepia(medio, 0.8f * foto, TIBIO_MEDIO), bajo = sepia(bajo, 0.95f * foto, TIBIO_BAJO), ambiente = lerp(lerp(lerp(ambiente, Color(1f, 0.965f, 0.885f), 0.5f * foto), Color(1f, 0.93f, 0.8f), tibio), Color(0.62f, 0.46f, 0.4f), if (deHumo(m)) 0.13f else 0f), bruma = sepia(bruma, 0.6f * foto, TIBIO_MEDIO), brumaFuerza = brumaFuerza,
            solX = if (seVe) 0.2f + 0.022f * (20.4f - h) else solX, solAltura = if (seVe) solAltura else if (h > 5.6f && h < 20.4f) 1.3f else solAltura,
            solColor = solColor, solFuerza = solFuerza, lunaX = 0.36f - (0.80f - lunaX) * 0.5f, lunaAltura = lunaAltura + 0.12f,
            estrellas = estrellas, noche = noche, nublado = nublado, eclipse = eclipse)
    }
    private val TIBIO_ALTO = Color(0xFFB9CDD2)
    private val TIBIO_MEDIO = Color(0xFFD3D3C4)
    private val TIBIO_BAJO = Color(0xFFE6D5B2)

    // ---------------------------------------------------------------- El cuadro

    override fun DrawScope.quieta(m: Momento) {
        if (cuadro(m) == Cuadro.SALA) { with(SalaPsicodelia) { quieta(m) }; return }
        val v = VistaPsicodelia(m)
        with(LejosPsicodelia) { firmamento(v); loma(v); ladera(v); arboles(v); cortina(v) }
        with(CallePsicodelia) { suelo(v); sombras(v) }
        with(CasasPsicodelia) { fila(v) }
        with(CallePsicodelia) { sombrasEnLasFachadas(v); humedad(v); coche(v) }
        with(LejosPsicodelia) { nieblaDelSuelo(v) }
        with(CallePsicodelia) { faroles(v); if (v.clima == Clima.VIENTO) papeles(v) }
        if (v.m.con("fiesta")) with(DiasPsicodelia) { lucesDeFiesta(v) }
        with(CercaPsicodelia) { cables(v); poste(v); rellano(v); alero(v) }
        with(ObjetosPsicodelia) { objeto(v) }
        if (v.tinta) { with(TintaPsicodelia) { bandas(v) }; return }
        grano(Azar(Semilla.de("psicodelia", "grano")), 0.6f + 0.4f * v.r.dia)
    }

    override fun seMueve(m: Momento): Boolean = io.github.ruddy2003.vestigium.ui.escenas.paisaje.seMueve(m.ficha.clima) || deTinta(m) || cuadro(m) == Cuadro.SALA

    override fun DrawScope.viva(m: Momento, reloj: Float) = if (cuadro(m) == Cuadro.SALA) with(SalaPsicodelia) { viva(m, reloj) } else if (deTinta(m)) with(TintaPsicodelia) { fluye(reloj) } else tiempoVivo(luces(m), m.ficha.clima, reloj, CamaraPsicodelia.H, m.semilla("vivo"))

    // ---------------------------------------------------------------- El gato: su luz y sus sitios

    /** La lámpara del porche, el sol de última hora o la luz pareja del rellano ([luzDelGatoPsicodelia]). */
    override fun luzDelGato(m: Momento, en: androidx.compose.ui.geometry.Offset): LuzGato = if (cuadro(m) == Cuadro.SALA) SalaPsicodelia.luzDelGato(m, en) else luzDelGatoPsicodelia(m, en)

    override fun estorbos(m: Momento): List<Float> = if (cuadro(m) == Cuadro.SALA) SalaPsicodelia.estorbos(m) else emptyList()

    override fun anclas(m: Momento): List<Ancla> = if (cuadro(m) == Cuadro.SALA) SalaPsicodelia.anclas(m) else listOf(
        Ancla(TipoAncla.SUELO, 154f, 274f, hasta = 265f),
        Ancla(TipoAncla.OBJETO, 275f, 241f),
        Ancla(TipoAncla.MIRADOR, 264f, 226f),
        Ancla(TipoAncla.ABRIGO, 228f, 270f),
    )
}
