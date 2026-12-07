package io.github.ruddy2003.vestigium.data

/** Los avisos de ánimo: cuáles quedan sin contestar hoy y las cifras de cada día para el panel (P-10). */
object AvisosAnimo {
    /**
     * Cuánto vale un aviso (decisión del autor del 7 dic 2026, esquema 30): una hora desde que salió de verdad, lo mismo que
     * dura la notificación. Pasado ese tiempo el aviso se pierde; lo que registres después es un registro tuyo («animo»).
     */
    const val VIGENCIA_MS = 60 * 60_000L

    /**
     * Si el aviso planeado para [planeado] todavía se puede contestar a la hora [ms]: desde que salió de verdad ([reales],
     * hora planeada → hora real, ambas ISO) o, si no se sabe, desde su hora planeada, han pasado menos de [VIGENCIA_MS].
     */
    fun vigente(planeado: Long, ms: Long = System.currentTimeMillis(), real: String? = realDe(planeado)): Boolean {
        val salio = real?.let { Fechas.millis(it) }?.takeIf { it > 0 } ?: planeado
        return ms - salio < VIGENCIA_MS
    }

    /** La hora real en que salió el aviso planeado para [planeado] (ISO), si se anotó. */
    private fun realDe(planeado: Long): String? { val k = Fechas.isoDeMillis(planeado); return Repo.avisos.values.firstNotNullOfOrNull { it.reales[k] } }

    /**
     * Las horas de los avisos de hoy que ya pasaron, no tienen respuesta y todavía están vigentes ([vigente]), de la más
     * antigua a la más reciente. Hasta el esquema 29 se ofrecían todo el día.
     */
    fun sinContestar(ms: Long = System.currentTimeMillis()): List<Long> {
        val resp = respondidos(Repo.momentos)
        return Repo.config.plan_muestreo[Fechas.hoyCalendario()].orEmpty().filter { it <= ms && Fechas.isoDeMillis(it) !in resp && vigente(it, ms) }.sorted()
    }

    /** Las horas de aviso que ya tienen respuesta: un registro «muestreo» con ese aviso, tenga o no valencia. */
    fun respondidos(momentos: List<Momento>): Set<String> = momentos.filter { it.tipo == "muestreo" }.mapNotNullTo(HashSet()) { it.aviso_ts }

    /**
     * Las cifras de un día: planeados, mostrados, respondidos (de los mostrados) y la tasa de respuesta
     * (respondidos ÷ mostrados; sin dato si no se mostró ninguno).
     */
    fun cifras(a: AvisosDia, respondidos: Set<String>): Map<String, Double?> {
        val r = a.mostrados.count { it in respondidos }
        return mapOf("avisos_planeados" to a.planeados.toDouble(), "avisos_mostrados" to a.mostrados.size.toDouble(), "avisos_respondidos" to r.toDouble(),
            "tasa_respuesta" to if (a.mostrados.isEmpty()) null else r.toDouble() / a.mostrados.size)
    }
}
