package io.github.ruddy2003.vestigium.vidas.anios

import io.github.ruddy2003.vestigium.vidas.FichaDelDia
import io.github.ruddy2003.vestigium.vidas.MesDia
import java.time.DayOfWeek
import java.time.LocalDate

/** En qué sala pasa David la noche: la de la calle Sutter o, cuando esa cierra, las que quedan («más grandes y más lejos»). */
enum class SalaDeDavid { SUTTER, OTRA }

/**
 * Las noches en que David está en la sala de baile, junto a la mesa de las luces. Vive aquí, al lado de su calendario
 * ([AnioG9]) y de sus textos (`PiezasDavid.kt`), porque lo decide la historia; el cuadro (`SalaPsicodelia`, tanda S25) solo
 * pregunta a [de] y pone sus horas.
 *
 * La regla, en orden:
 * 1. Nunca antes de [DESDE] (22 abr 1966, cuando empiezan los bailes) ni en un estado («monterey»: está de viaje).
 * 2. **Los días especiales mandan por su texto.** Uno de [EN_LA_SALA] lo lleva a la sala aunque no sea noche de baile (los
 *    cantos del 29 de enero de 1967 fueron un domingo); uno de [EN_OTRO_SITIO] lo deja fuera aunque lo sea (su cuarto, la
 *    escalera, otra sala, la lluvia). Si un mismo día tiene de los dos, manda el primero de la ficha.
 * 3. Los demás días, y los especiales de [SIGUE_EL_BAILE] (nada en ellos lo pone en otro sitio de noche), va las [NOCHES] de
 *    la semana, contadas en el calendario de su año histórico, como la noche de los viernes de `humo`.
 *
 * Desde el día siguiente a [HASTA] (25 ene 1969, su última noche) la sala es otra: ver [SalaDeDavid].
 *
 * **[Diseño propio]**: que vaya las tres noches. Que hubiera baile esas noches consta (`fuentes_psicodelia.md`); que él fuera a
 * todas, no. Para que sean menos basta con quitar días de [NOCHES].
 */
object NochesDeSala {
    const val VIDA = "cartelista"

    /** Las noches de baile de cada semana. Es el único sitio donde se dice cuántas son. */
    val NOCHES: Set<DayOfWeek> = setOf(DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY)

    /** El día especial con que empiezan los bailes y el de la última noche de la sala. */
    const val DESDE = "sutter"
    const val HASTA = "cierra_sutter"

    /** Su texto (o su título) pasa en la sala de la calle Sutter. */
    val EN_LA_SALA: Set<String> = setOf(
        "sutter", "sutter_luces", "conoce_ellen", "luces_ellen", "ellen_luces", "baile_krishna", "sutter_ellen", "cierra_sutter",
    )

    /** De noche, su texto lo pone en otro sitio: su cuarto, la cocina, la escalera, otra sala, la calle, un viaje. */
    val EN_OTRO_SITIO: Set<String> = setOf(
        // 1966
        "luces_geary", "geary_estrobo", "mala_noche", "ultima_legal", "ley_lsd", "primera_ilegal", "lluvia_ventana", "accion_gracias", "escaparates",
        // 1967
        "encuentro_parque", "ensayo_gil", "fm_noche", "ellen_novia", "colores_tiemblan", "naranja", "radio_noche", "escaleras", "hongos_mexico", "tamalpais", "monterey",
        "buena_vista", "calle_llena", "trolebus", "tres_carteles", "hongos_patio", "canario", "cuarto_ellen", "molino", "estufa", "manos", "cerros",
        // 1968 (de día le enseña la sala vacía a su madre: esa noche no hay baile)
        "ellen_se_muda", "retroproyector", "luz_negra", "cartel_late", "petrakis_cae", "hongos_cocina", "espejo", "amigo_mal", "hongos_cipreses", "cansado", "hongos_mal",
        "palabras", "madre_visita",
        // 1969
        "bufanda", "carteles_bajo_la_lluvia", "cien_eses", "media_dosis", "petrakis_cumple", "nota_larga", "hongos_casa_pintada", "noche_quieta", "estudio", "extranos",
        "calor_septiembre", "hongos_estudio", "el_azul", "navidad",
    )

    /** Un día señalado que no cambia su noche: si cae en noche de baile, va. */
    val SIGUE_EL_BAILE: Set<String> = setOf(
        // 1966
        "primer_cartel", "niebla_verano", "servicio_militar", "autopista_no", "un_numero", "periodico", "sala_grande", "cartel_arrancado", "periodico_nuevo", "entierro_dinero",
        // 1967
        "oficina_haight", "tienda_carteles", "marcha", "comida_panhandle", "clinica", "fluorescente", "portada_time", "primo", "life", "fm_todo_el_dia", "recorte",
        "entierro_hippie", "nora_se_va",
        // 1968
        "ultimo_periodico", "griffin", "petrakis_vuelve", "huelga_fm", "disco_gil", "graham_se_va", "galeria", "diggers_fin", "simbolo_paz",
        // 1969
        "lluvia_enero", "sal_retira", "pasaje", "gil_se_va", "colores_calle", "pintan_casa", "cartel_cien", "se_venden", "tienda_cerrada", "aprendiz", "fin_de_anio",
    )

    /** El lugar de cada día especial en la línea de los cinco años (la primera vez que pasa). */
    private val lugares: Map<String, Int> by lazy {
        val m = HashMap<String, Int>()
        Calendarios.de(VIDA)?.temporadas?.forEachIndexed { t, temp -> temp.dias.forEach { d -> m.getOrPut(d.id) { t * 365 + MesDia.indice(d.fecha) } } }
        m
    }

    /** La sala en que pasa la noche del día de [f], o null si esa noche no está en ninguna. No mira la hora. */
    fun de(f: FichaDelDia): SalaDeDavid? {
        if (f.vida != VIDA || f.estado != null) return null
        val d = LocalDate.parse(f.dia); val hoy = (f.temporada - 1) * 365 + MesDia.indice(d)
        if (hoy < (lugares[DESDE] ?: return null)) return null
        val sala = if (hoy > (lugares[HASTA] ?: Int.MAX_VALUE)) SalaDeDavid.OTRA else SalaDeDavid.SUTTER
        val manda = f.especiales.map { it.dia.id }.firstOrNull { it in EN_LA_SALA || it in EN_OTRO_SITIO }
        return if (if (manda != null) manda in EN_LA_SALA else enSuAnio(d, f.anioHistorico).dayOfWeek in NOCHES) sala else null
    }

    /** Si el día de [f] ya ha llegado (o pasado) el día especial [id], contando desde la primera vez que pasa. */
    fun desde(f: FichaDelDia, id: String): Boolean = lugares[id]?.let { (f.temporada - 1) * 365 + MesDia.indice(LocalDate.parse(f.dia)) >= it } ?: false

    /** La fecha «MM-DD» de [d] en el año histórico [anio] (el 29 de febrero cuenta como el 28 si ese año no es bisiesto). */
    fun enSuAnio(d: LocalDate, anio: Int): LocalDate { val primero = LocalDate.of(anio, d.monthValue, 1); return primero.withDayOfMonth(minOf(d.dayOfMonth, primero.lengthOfMonth())) }
}
