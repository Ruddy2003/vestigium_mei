package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.data.OtrasVidas
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Luces
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.grano
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.tiempoQuieto
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.tiempoVivo
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.Estacion
import io.github.ruddy2003.vestigium.vidas.Semilla

/**
 * La paleta de Galia: catorce colores de materia y cuatro de luz. Manda el verde de la ladera y del robledal, con la
 * paja dorada de los techos y el gris claro de la piedra de la muralla; lo acompañan el barro ocre del zarzo y del
 * camino, la corteza gris del roble, la roca oscura del borde y el azul pálido de los montes. Los acentos, en chico: el
 * verde amarillo del muérdago, la yegua torda y la lumbre **[Diseño propio]**.
 */
internal object ColorGalia {
    // ---- Catorce colores de materia.
    val PAJA = Color(0xFFBF9E5C)                                                // los techos de paja, dorados
    val ZARZO = Color(0xFFA0805C)                                               // la pared de zarzo y barro
    val BARRO = Color(0xFF8A6A4A)                                               // el camino, la tierra pisada
    val PIEDRA = Color(0xFFC2B8A2)                                              // la piedra de la muralla, clara
    val ROCA = Color(0xFF6E6A66)                                                // la roca del borde (basalto)
    val MADERA = Color(0xFF6A4E36)                                              // las vigas, la puerta, las estacas
    val CORTEZA = Color(0xFF6A6058)                                             // la corteza gris del roble
    val PASTO = Color(0xFF7C9A4C)                                               // el pasto de la ladera y del prado
    val ROBLE = Color(0xFF3F5E32)                                               // la hoja del roble en verano
    val MUSGO = Color(0xFF5F7036)                                               // el musgo de las piedras del manantial
    val MUERDAGO = Color(0xFF9DAA4A)                                            // el muérdago, verde amarillo
    val MONTE = Color(0xFF7D8C92)                                               // los montes redondos
    val YEGUA = Color(0xFFC2BEB4)                                               // la yegua torda, gris clara
    val VACA = Color(0xFF9A5434)                                                // la vaca roja (la otra es pálida)

    // ---- Las cuatro luces: la lumbre, la brasa de los huecos del humo, el violeta de las sombras y la luna.
    val LUMBRE = Color(0xFFFFA04A)
    val BRASA = Color(0xFFFF7A2E)
    val SOMBRA = Color(0xFF6E6CAE)
    val LUNA = Color(0xFFC4D0EE)

    // ---- Mezclas con nombre.
    val PAJA_VIEJA = lerp(PAJA, ROCA, 0.35f)
    val TIERRA_OSC = lerp(BARRO, Color(0xFF2E2620), 0.45f)
    val VACA_PALIDA = Color(0xFFD2BE98)
    val AGUA = Color(0xFF5E7E78)
    val NIEVE = Color(0xFFF0F1EE)                                               // nunca blanco puro
    val TRIGO_VERDE = lerp(PASTO, MUERDAGO, 0.35f)
}

/**
 * Galia: el mundo de Segomaros, aprendiz de druida arverno en Gergovia (54–50 a. C.; tanda S22). **Un solo cuadro**:
 * Gergovia vista desde el claro del manantial, en el borde del robledal, al pie de la meseta por el sur, mirando al
 * norte. Arriba, a la izquierda, la mesa de la meseta con su muralla, la puerta, los techos de paja y sus humos (la masa
 * que manda); a la derecha, la llanura con sus parcelas, sus granjas y la cinta del río, y al fondo la fila de los montes
 * redondos, con el más alto asomando por detrás del flanco (el hito); en medio, la banda oscura del robledal con el prado
 * donde pastan las vacas; delante, el claro: el roble del marco a la izquierda, con la rama que cruza por arriba y su
 * mata de muérdago, la poza del manantial con sus ofrendas de madera y la losa, y la cabaña de la escuela a la derecha.
 * Sin personas.
 *
 * Los planos, cada uno en su archivo: desde dónde se mira y la luz ([CamaraGalia], [VistaGalia]); el cielo, los montes,
 * la llanura y las nieblas ([LejosGalia], [NieblaGalia]); la meseta ([MesetaGalia]); el robledal ([RobledalGalia]); el
 * claro ([ClaroGalia], [CabanaGalia]) y los animales ([BestiasGalia]).
 *
 * **Fase 1 (las masas).** Lo que cuenta el calendario (los arcos, los días del cuento, el objeto) va en la fase 2.
 */
internal object EscenaGalia : EscenaVida {
    override val vidas = listOf("aprendiz_druida")
    /** La franja del fondo del teléfono ([franjaFondo]): la puerta de la meseta y el manantial. */
    override val franjaFondo: Float get() = 0.5f

    // ---------------------------------------------------------------- Dónde está

    /** Dónde está Segomaros. [clave] es el estado del calendario; Gergovia es lo que queda. */
    internal enum class Lugar(val clave: String) { GERGOVIA(""), CAMPANA("campana"), ALESIA("alesia"), CAUTIVO("cautivo") }

    internal fun lugar(m: Momento): Lugar = Lugar.entries.firstOrNull { it.clave == m.estado } ?: Lugar.GERGOVIA

    /**
     * Si hoy el cuadro es provisional: el campamento, Alesia y el cautiverio no tienen cuadro todavía (van en tandas
     * aparte); se pinta **Gergovia sin él**: sin montura, sin objeto y con la losa vacía **[Diseño propio]**.
     */
    internal fun provisional(m: Momento): Boolean = when (lugar(m)) {
        Lugar.GERGOVIA -> false
        Lugar.CAMPANA, Lugar.ALESIA, Lugar.CAUTIVO -> true
    }

    // ---------------------------------------------------------------- Cuentas de fechas

    internal fun mesDia(m: Momento): String = m.ficha.dia.substring(5)

    /** Si ya pasó el día [fecha] («MM-DD») de la temporada [temp] (desde 2032 se repite la 5: lo pasado no se deshace). */
    internal fun paso(m: Momento, temp: Int, fecha: String): Boolean =
        m.ficha.temporada > temp || (m.ficha.temporada == temp && (m.ficha.vuelta > 0 || mesDia(m) >= fecha))

    /** La montura que pace en el claro. */
    internal enum class Montura { NINGUNA, YEGUA, POTRO }

    /**
     * La yegua torda, de `yegua` (15 mar de la temporada 1) a `sale_caballeria` (25 ago 2029); el potro bayo, desde
     * `potro` (20 feb 2030). A las horas de camino él la monta, y fuera de Gergovia no está.
     */
    internal fun montura(m: Momento): Montura {
        if (provisional(m) || m.hacer == OtrasVidas.Hacer.CAMINO) return Montura.NINGUNA
        return when {
            paso(m, 4, "02-20") -> Montura.POTRO
            paso(m, 3, "08-25") -> Montura.NINGUNA
            paso(m, 1, "03-15") -> Montura.YEGUA
            else -> Montura.NINGUNA
        }
    }

    /** Las vacas, en el prado de la ladera: de primavera a otoño, de día, sin tormenta ni nieve. */
    internal fun vacasFuera(m: Momento): Boolean {
        val estacion = when (m.ficha.estacion) {
            Estacion.INVIERNO -> false
            Estacion.PRIMAVERA, Estacion.VERANO, Estacion.OTONO, Estacion.SECAS, Estacion.LLUVIAS, Estacion.INUNDACION,
            Estacion.SIEMBRA, Estacion.COSECHA, Estacion.NINGUNA -> true
        }
        val tiempo = when (m.ficha.clima) {
            Clima.TORMENTA, Clima.NIEVE -> false
            Clima.DESPEJADO, Clima.NUBES, Clima.LLUVIA, Clima.NIEBLA, Clima.VIENTO, Clima.POLVO, Clima.SIN_CLIMA -> true
        }
        return estacion && tiempo && m.hora >= 6.33 && m.hora < 20.67
    }

    // ---------------------------------------------------------------- La niebla y la nieve

    /**
     * La niebla de la mañana, de 0 a 1 **[Diseño propio]**: de 5:00 a 8:30, los días sin lluvia, tormenta, viento ni
     * nieve (con el clima de niebla manda la otra); más honda de otoño a primavera, un velo en verano. Llena la llanura y
     * el pie del robledal y deja la meseta como una isla («llena los valles y deja las alturas como islas»).
     */
    internal fun nieblaDeLaManana(m: Momento): Float {
        val puede = when (m.ficha.clima) {
            Clima.DESPEJADO, Clima.NUBES, Clima.SIN_CLIMA -> true
            Clima.LLUVIA, Clima.TORMENTA, Clima.NIEVE, Clima.NIEBLA, Clima.VIENTO, Clima.POLVO -> false
        }
        if (!puede) return 0f
        val h = m.hora.toFloat()
        if (h < 5f || h >= 8.5f) return 0f
        val enHora = ((h - 4.67f) / 0.66f).coerceIn(0f, 1f) * ((8.67f - h) / 1f).coerceIn(0f, 1f)
        val hondo = when (m.ficha.estacion) {
            Estacion.VERANO -> 0.6f
            Estacion.PRIMAVERA, Estacion.OTONO, Estacion.INVIERNO -> 1f
            Estacion.SECAS, Estacion.LLUVIAS, Estacion.INUNDACION, Estacion.SIEMBRA, Estacion.COSECHA, Estacion.NINGUNA -> 0.8f
        }
        return enHora * hondo
    }

    /** La nieve en el suelo, de 0 a 1 **[Aproximación]** (fase 1: solo el día que nieva). */
    internal fun nieveEnElSuelo(m: Momento): Float = if (m.ficha.clima == Clima.NIEVE) 0.85f else 0f

    /** Lo blancos que están los montes redondos, por mes **[Diseño propio]**: blancos en pleno invierno y cuando nieva. */
    internal fun nieveEnLosMontes(m: Momento): Float {
        val mes = mesDia(m).substring(0, 2)
        val porMes = when (mes) { "01", "02" -> 1f; "12", "03" -> 0.65f; "11", "04" -> 0.3f; else -> 0f }
        return if (m.ficha.clima == Clima.NIEVE) 1f else porMes
    }

    // ---------------------------------------------------------------- La luz

    private fun Luces.con(ambiente: Color, bruma: Color, medio: Color = this.medio, alto: Color = this.alto) = Luces(
        alto = alto, medio = medio, bajo = bajo, ambiente = ambiente, bruma = bruma, brumaFuerza = brumaFuerza,
        solX = solX, solAltura = solAltura, solColor = solColor, solFuerza = solFuerza, lunaX = lunaX, lunaAltura = lunaAltura,
        estrellas = estrellas, noche = noche, nublado = nublado, eclipse = 0f,
    )

    /**
     * La luz de fuera: el aire húmedo de la Galia, con la bruma de la llanura verde gris de día; de noche, la claridad
     * azul de la luna, que deja ver la meseta y el claro (lo oscuro con forma y color).
     */
    internal fun luces(m: Momento): Luces {
        val l = m.luces(); val dia = (1f - l.noche).coerceIn(0f, 1f); val n = l.noche * (1f - 0.3f * l.nublado)
        val ambiente = lerp(l.ambiente, Color(0xFF93A2D6), 0.42f * n)
        val bruma = lerp(lerp(l.bruma, Color(0xFFC8D4D6), 0.3f * dia), Color(0xFF4C5890), 0.45f * n)
        val alto = lerp(l.alto, Color(0xFF4F7CB2), 0.18f * dia * (1f - l.nublado))
        return l.con(ambiente = ambiente, bruma = bruma, alto = alto)
    }

    // ---------------------------------------------------------------- El cuadro

    /**
     * El cuadro por planos, de lo lejano a lo cercano: el cielo, los montes y la llanura ([LejosGalia]) con la niebla
     * que la llena; la meseta ([MesetaGalia]) y la niebla de su pie; el robledal con el prado y las vacas
     * ([RobledalGalia]) y la niebla de su pie; el claro ([ClaroGalia]) con su capa de sombras; los animales
     * ([BestiasGalia]); la cabaña ([CabanaGalia]); el roble del marco; el tiempo y el grano.
     */
    override fun DrawScope.quieta(m: Momento) {
        val v = VistaGalia(m)
        with(LejosGalia) { cielo(v); montes(v); llanura(v) }
        with(NieblaGalia) { velo(v, NieblaGalia.Plano.LLANURA) }
        with(MesetaGalia) { meseta(v) }
        with(NieblaGalia) { velo(v, NieblaGalia.Plano.MESETA) }
        with(RobledalGalia) { robledal(v) }
        with(NieblaGalia) { velo(v, NieblaGalia.Plano.ROBLEDAL) }
        with(ClaroGalia) { suelo(v); manantial(v); sombras(v) }
        with(BestiasGalia) { vacas(v); montura(v) }
        with(CabanaGalia) { cabana(v) }
        with(ClaroGalia) { lumbre(v); roble(v) }
        when (v.clima) {
            Clima.NIEBLA -> Unit                                                 // la pone NieblaGalia, por capas
            Clima.DESPEJADO, Clima.NUBES, Clima.LLUVIA, Clima.TORMENTA, Clima.NIEVE, Clima.VIENTO, Clima.POLVO, Clima.SIN_CLIMA ->
                tiempoQuieto(v.l, v.clima, CamaraGalia.H, m.semilla("tiempo"))
        }
        grano(Azar(Semilla.de("galia", "grano")), 0.6f + 0.4f * v.r.dia)
    }

    override fun seMueve(m: Momento): Boolean = true                             // los humos no paran nunca

    override fun DrawScope.viva(m: Momento, reloj: Float) {
        val v = VistaGalia(m, ligera = true)
        with(MesetaGalia) { humos(v, reloj) }
        with(LejosGalia) { humosDeLasGranjas(v, reloj) }
        with(CabanaGalia) { humea(v, reloj) }
        tiempoVivo(v.l, v.clima, reloj, CamaraGalia.H, m.semilla("tiempo"))
    }

    // ---------------------------------------------------------------- El gato y los apoyos

    /** El suelo del gato: la tierra del claro, entre las raíces del roble y la losa. */
    const val PISO_GATO = 268f
    const val GATO_DESDE = 44f
    const val GATO_HASTA = 156f

    /** Donde va el objeto chico: encima de la losa del manantial. */
    val SOPORTE_CHICO = Offset(184f, 253f)
    /** Donde se apoya el objeto grande: contra el tronco del roble, entre las raíces. */
    val APOYO_GRANDE = Offset(30f, 270f)
    /** Donde se apoya un objeto grande en la cabaña: contra su pared, a la izquierda de la puerta. */
    val APOYO_CABANA = Offset(306f, 230f)
    /** Donde se guarece el gato: bajo el alero de la cabaña, junto a la puerta. */
    val ABRIGO = Offset(304f, 231f)

    override fun luzDelGato(m: Momento, en: Offset): LuzGato {
        val l = luces(m); val sol = CamaraGalia.sol(l)
        return LuzGato(sol.rayo, l.noche) { l.tono(it) }
    }

    override fun anclas(m: Momento): List<Ancla> = buildList {
        add(Ancla(TipoAncla.SUELO, GATO_DESDE, PISO_GATO, hasta = GATO_HASTA))
        add(Ancla(TipoAncla.OBJETO, if (provisional(m)) APOYO_GRANDE.x else SOPORTE_CHICO.x, PISO_GATO))
        add(Ancla(TipoAncla.ABRIGO, ABRIGO.x, ABRIGO.y))
    }
}
