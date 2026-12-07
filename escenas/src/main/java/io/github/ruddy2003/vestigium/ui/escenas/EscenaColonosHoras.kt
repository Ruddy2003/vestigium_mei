package io.github.ruddy2003.vestigium.ui.escenas

import io.github.ruddy2003.vestigium.data.OtrasVidas.Hacer
import io.github.ruddy2003.vestigium.ui.escenas.EscenaColonos.Lugar
import io.github.ruddy2003.vestigium.ui.escenas.EscenaColonos.Senal
import io.github.ruddy2003.vestigium.ui.escenas.EscenaColonos.hoyEs
import io.github.ruddy2003.vestigium.ui.escenas.EscenaColonos.lugar
import io.github.ruddy2003.vestigium.ui.escenas.EscenaColonos.mesDia
import io.github.ruddy2003.vestigium.vidas.Clima

/**
 * Las cuentas de la hora de El Remanso, sin dibujo (las leen el cuadro y `EscenaColonosPrueba`): **el generador y sus
 * tres bombillas**, la ventana de la radio, los faroles del andador, la fogata de la plaza, el humo de las cocinas y la
 * puerta de Ruth con sus botas.
 */
internal object HorasColonos {

    // ---------------------------------------------------------------- El generador

    /** Las bombillas del pueblo: «la de la plaza, la del portón y la de la casa de la radio»; y la de la casa común (el encierro). */
    internal enum class Bombilla { PLAZA, PORTON, RADIO, COMUN }

    /** «Al caer la tarde, Matías enciende el generador»; se apaga a las 22:30 **[Diseño propio]**. */
    const val ENCIENDE = 19.75
    const val APAGA = 22.5
    /** «Un rato antes del alba», para cargar la radio: de 5:30 a que amanece, solo la de la casa de la radio. */
    const val ANTES_DEL_ALBA = 5.5
    const val AMANECE = 6.25
    /** El encierro: «una hora, solo una», de 20:30 a 21:30, para la radio y la bombilla de la casa común. */
    const val UNA_HORA = 20.5

    private val TRES = setOf(Bombilla.PLAZA, Bombilla.PORTON, Bombilla.RADIO)

    /**
     * Las noches en que el generador da luz toda la noche **[Diseño propio]** sobre el cuento: la de año nuevo (desde que
     * cae la tarde del 31 hasta que amanece el 1, y la noche del 1) y la de las canciones («hasta que clarea»: del 21 de
     * junio al alba del 22).
     */
    internal fun nocheDeFiesta(m: Momento): Boolean {
        val h = m.hora; val md = mesDia(m)
        return when (md) {
            "12-31" -> h >= ENCIENDE
            "01-01" -> h < AMANECE || h >= ENCIENDE
            "06-21" -> h >= ENCIENDE
            "06-22" -> h < AMANECE
            else -> false
        }
    }

    /**
     * Qué bombillas hay encendidas: en un día normal, las tres desde que cae la tarde hasta las 22:30, y de 5:30 al
     * amanecer solo la de la radio; en año nuevo y en la noche de las canciones, toda la noche; en el asedio, ninguna («un
     * pueblo con luz es un blanco»); en el encierro, una hora, la de la casa común. En el auxilio, el pueblo sigue con su
     * generador (ella no está, pero el pueblo sí).
     */
    internal fun bombillas(m: Momento): Set<Bombilla> {
        val h = m.hora
        return when (lugar(m)) {
            Lugar.ASEDIO -> emptySet()
            Lugar.ENCIERRO -> if (h >= UNA_HORA && h < UNA_HORA + 1.0) setOf(Bombilla.COMUN) else emptySet()
            Lugar.PUEBLO, Lugar.AUXILIO -> when {
                nocheDeFiesta(m) -> TRES
                h >= ENCIENDE && h < APAGA -> TRES
                h >= ANTES_DEL_ALBA && h < AMANECE -> setOf(Bombilla.RADIO)
                else -> emptySet()
            }
        }
    }

    /**
     * La ventana de cristal de la casa de la radio, encendida por dentro: con su bombilla, la hora del encierro y los días
     * de la radio (la llamada de los pueblos, las noticias de Cuatro Molinos, Celia, Nora), aunque sea de día.
     */
    internal fun ventanaDeLaRadio(m: Momento): Float = when {
        Bombilla.RADIO in bombillas(m) -> 1f
        lugar(m) == Lugar.ENCIERRO && m.hora >= UNA_HORA && m.hora < UNA_HORA + 1.0 -> 1f
        Senal.RADIO_ABIERTA in EscenaColonos.senales(m) && m.hora >= 6.0 -> 0.8f
        else -> 0f
    }

    /**
     * Los frascos-farol de la guardia en el andador, cuántos: dos de noche (de 20:00 al alba); el día de los nombres, uno
     * por nombre a lo largo del muro, que arden «hasta que se apagan solos»; en el asedio, ninguno; en el encierro, el de la
     * ronda por los pasillos (1).
     */
    internal fun faroles(m: Momento): Int {
        val h = m.hora; val noche = h >= 20.0 || h < 5.67
        return when (lugar(m)) {
            Lugar.ASEDIO -> 0
            Lugar.ENCIERRO -> if (h >= 20.0 && h < 23.0) 1 else 0
            Lugar.PUEBLO, Lugar.AUXILIO -> when {
                hoyEs(m, "nombres") && (h >= 18.67 || h < 2.0) -> 14
                hoyEs(m, "nora_guardia") && noche -> 3
                noche -> 2
                else -> 0
            }
        }
    }

    // ---------------------------------------------------------------- La fogata

    internal enum class Fogata { APAGADA, HUMEA, LLAMAS, BRASAS, GRANDE }

    /**
     * La fogata de la plaza: humea de día (las cenizas de anoche y la olla del mediodía); arde a la hora de la gente; «se va
     * quedando en brasas» al caer la noche; apagada de madrugada, con lluvia, en el asedio («sin fogata») y en el
     * encierro. La grande, la de las canciones y la de la noche larga (y en año nuevo, el pueblo entero en la plaza).
     */
    internal fun fogata(m: Momento): Fogata {
        val h = m.hora
        if (lugar(m) == Lugar.ASEDIO || lugar(m) == Lugar.ENCIERRO) return Fogata.APAGADA
        val grande = (hoyEs(m, "canciones") || hoyEs(m, "noche_larga")) && h >= 18.0 || hoyEs(m, "anio_nuevo") && h < 2.0
        val llueve = m.ficha.clima == Clima.LLUVIA || m.ficha.clima == Clima.TORMENTA
        return when {
            grande && !llueve -> Fogata.GRANDE
            llueve -> Fogata.APAGADA
            h >= 18.0 && h < 21.0 -> Fogata.LLAMAS
            hoyEs(m, "elotes") && h >= 11.0 -> Fogata.LLAMAS
            h >= 21.0 -> Fogata.BRASAS
            h < 5.0 -> Fogata.APAGADA
            else -> Fogata.HUMEA
        }
    }

    // ---------------------------------------------------------------- El humo y las ventanas

    /**
     * El humo de las cocinas, de 0 a 1: a la hora de comer, todas; algo a media mañana, más en los meses fríos; casi nada de
     * madrugada. En el auxilio, menos (no está ella); en el asedio, apenas; en el encierro, «un hilo de humo» por loma.
     */
    internal fun humoDeCocinas(m: Momento): Float {
        val frio = if (m.ficha.dia.substring(5, 7).toInt() in listOf(11, 12, 1, 2, 3)) 0.3f else 0f
        val base = when (m.hacer) {
            Hacer.COMER -> 1f
            Hacer.GENTE -> 0.75f
            Hacer.DORMIR -> 0.12f + frio * 0.6f
            Hacer.TRABAJO, Hacer.CAMINO, Hacer.CUIDAR, Hacer.LIBRE, Hacer.REZAR, null -> 0.35f + frio
        }
        return when (lugar(m)) {
            Lugar.PUEBLO -> base
            Lugar.AUXILIO -> base * 0.7f
            Lugar.ASEDIO -> base * 0.35f
            Lugar.ENCIERRO -> 0.45f
        }.coerceIn(0f, 1f)
    }

    /** Las ventanas de las cocinas, con el farol dentro, de 0 a 1: a la hora de la gente; nada en el asedio (tapadas con tablas). */
    internal fun cocinas(m: Momento): Float {
        val h = m.hora
        return when (lugar(m)) {
            Lugar.ASEDIO -> 0f
            Lugar.ENCIERRO -> 0f
            Lugar.PUEBLO, Lugar.AUXILIO -> when {
                h >= 18.67 && h < 21.67 -> 0.6f
                h >= 5.0 && h < 6.34 -> 0.35f
                nocheDeFiesta(m) -> 0.6f
                else -> 0f
            }
        }
    }

    // ---------------------------------------------------------------- La puerta de Ruth

    internal enum class Puerta {
        /** Entornada, como la deja cuando entra y sale. */
        ENTORNADA,
        /** Cerrada: para dormir y con el mal tiempo. */
        CERRADA,
        /** Cerrada con la tranca por fuera: está en el auxilio. */
        TRANCADA,
        /** En el encierro: abierta a su pasillo de nieve, con la nieve cortada a los lados. */
        DESPEJADA,
    }

    internal fun puerta(m: Momento): Puerta = when (lugar(m)) {
        Lugar.AUXILIO -> Puerta.TRANCADA
        Lugar.ENCIERRO -> if (m.hacer == Hacer.DORMIR) Puerta.CERRADA else Puerta.DESPEJADA
        Lugar.PUEBLO, Lugar.ASEDIO -> when {
            m.hacer == Hacer.DORMIR && !nocheDeFiesta(m) -> Puerta.CERRADA
            m.ficha.clima == Clima.LLUVIA || m.ficha.clima == Clima.TORMENTA || m.ficha.clima == Clima.NIEVE || m.ficha.clima == Clima.POLVO -> Puerta.CERRADA
            else -> Puerta.ENTORNADA
        }
    }

    /** Las botas junto a la puerta: cuando está en casa (para comer, con la gente, para dormir); con ellas puestas, no. */
    internal fun botas(m: Momento): Boolean = lugar(m) != Lugar.AUXILIO &&
        (m.hacer == Hacer.DORMIR || m.hacer == Hacer.COMER || m.hacer == Hacer.GENTE || lugar(m) == Lugar.ENCIERRO)

    /** La luz de dentro por la puerta entornada, de 0 a 1 (el farol de la cocina): de noche, cuando está en casa y despierta. */
    internal fun luzDeDentro(m: Momento): Float = when (puerta(m)) {
        Puerta.ENTORNADA, Puerta.DESPEJADA -> if (m.hacer == Hacer.GENTE || m.hacer == Hacer.COMER || nocheDeFiesta(m)) 1f else 0f
        Puerta.CERRADA, Puerta.TRANCADA -> 0f
    }
}
