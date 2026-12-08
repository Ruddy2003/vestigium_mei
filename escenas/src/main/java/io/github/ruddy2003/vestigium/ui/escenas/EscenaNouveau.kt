package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Luces
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.grano
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.tiempoVivo
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.Estacion
import io.github.ruddy2003.vestigium.vidas.Semilla

/**
 * La paleta de la calle del taller (`docs/diseno/temas/nouveau.md`): una esquina de París **gris perla**, de piedra crema
 * y cinc, donde lo único de color fuerte es el papel. Manda la piedra (crema al sol, gris violeta en la sombra) sobre el
 * adoquín gris pardo; la acompañan el cinc azulado de los tejados y el verde de hierro (el de las fundiciones de
 * Guimard), que es también el de la madera pintada del escaparate. El salvia es el de las hojas; el iris, el malva y el oro
 * son los del tema y van en pequeño. **El rojo ladrillo y el azul de Prusia solo existen dentro de los carteles.**
 */
internal object ColorNouveau {
    // ---- La materia.
    val PIEDRA = Color(0xFFC9C2B0)                                              // la piedra de París
    val CREMA = Color(0xFFE4DAC2)                                               // la piedra al sol del fondo
    val PIEDRA_CALIDA = Color(0xFFC8A884)                                       // el rebote tibio en la sombra
    val CINC = Color(0xFF8E99A6)                                                // los tejados de cinc
    val PIZARRA = Color(0xFF5C6370)                                             // la pizarra de las mansardas, el cinc en sombra
    val ADOQUIN = Color(0xFF8B8579)                                             // el adoquín de granito, gris pardo
    val LOSA = Color(0xFFA59E8E)                                                // las losas de la acera
    val HIERRO = Color(0xFF3D5A48)                                              // la fundición verde, la madera pintada del escaparate
    val HIERRO_OSC = Color(0xFF24372B)
    val SALVIA = Color(0xFF8FA67E)                                              // las hojas
    val SALVIA_OSC = Color(0xFF5F7A55)
    val TRONCO = Color(0xFF5A5048)
    val TABLA = Color(0xFF8A7860)                                               // los tablones de la valla
    val TABLA_VIEJA = Color(0xFF6E665C)                                         // la cerca vieja del solar
    val TIERRA = Color(0xFFC6A058)                                              // la tierra amarilla de las obras
    val INTERIOR = Color(0xFF3A2F2A)                                            // lo de dentro del taller

    // ---- El papel y sus tintas (solo en los carteles).
    val PAPEL = Color(0xFFEDE3C8)
    val ROJO = Color(0xFFB5533A)
    val PRUSIA = Color(0xFF2C4A6B)
    val IRIS = Color(0xFF7E5FA6)
    val MALVA = Color(0xFFB48AB0)
    val ORO = Color(0xFFD9BE7A)
    val ORO_CLARO = Color(0xFFF2E2B0)
    val AMARILLO = Color(0xFFE2B84A)

    // ---- Las luces: el gas de los faroles, la lámpara de trabajo, los faroles del metro, el verde del café y la luna.
    val GAS = Color(0xFFF6D58C)
    val LAMPARA = Color(0xFFF0C074)
    val FAROL_METRO = Color(0xFFF2B55A)
    val CAFE = Color(0xFF6FB58C)
    val LUNA = Color(0xFFC4D0EE)
    val NOCHE = Color(0xFF2A2A48)                                               // lo oscuro de la noche, azul violeta

    // ---- Mezclas con nombre.
    val NIEVE = Color(0xFFEEF0F0)
    val BARRO = lerp(ADOQUIN, Color(0xFF4A4038), 0.5f)
    val MOJADO = Color(0xFF3C3B42)                                              // el adoquín negro de lluvia
}

/**
 * Art nouveau: el mundo de Marguerite, aprendiz en el taller de litografía de monsieur Ferrand, en París, de 1898 a 1902
 * (tanda S22). **Un solo cuadro:** la esquina del taller vista desde el adoquín de una plaza pequeña y torcida (fase 1b).
 * A la izquierda, la casa del taller en tres cuartos: el chaflán con la puerta y su escalón, y el escaparate con el cartel
 * que se seca colgado de un cordel, el rótulo y el balcón; en medio, la boca de la calle, que se cierra como un cañón hacia
 * el oeste (por su ranura, el cielo de la tarde, dos capas de tejados de cinc y la puesta de sol), con dos plátanos en la
 * acera de la derecha y la esquina de adoquines con el charco (y, desde el 19 jul 2029, la entrada del metro en su sitio);
 * a la derecha, de cara, la valla de carteles del solar con su farol de gas; abajo a la derecha, el carro de mano del
 * taller con su carga. Sin personas: el oficio se cuenta con el papel.
 *
 * Los planos, cada uno en su archivo: desde dónde se mira y la luz ([CamaraNouveau], [MiradaNouveau]); el cielo, el fondo
 * de la calle, la cerca y los árboles ([FondoNouveau]); el empedrado, las aceras, el charco y las sombras ([CalleNouveau]);
 * la entrada del metro por fechas ([MetroNouveau]); la valla y el farol ([VallaNouveau]); la casa del taller
 * ([TallerNouveau]); el carro ([CarroNouveau]); las luces de la noche, el tiempo y los velos de la niebla ([LucesNouveau]).
 *
 * **Fase 1 (las manchas):** las masas con la luz de cada hora, el mal tiempo en grande y la entrada del metro en sus
 * formas. Lo de los días del cuento, los estados y los objetos van en la fase 2.
 */
internal object EscenaNouveau : EscenaVida {
    override val vidas = listOf("litografa")

    /** La franja del fondo del teléfono: la esquina con el charco (o la entrada del metro) y la boca de la calle. */
    override val franjaFondo: Float get() = 0.52f

    // ---------------------------------------------------------------- Lo que cambia por fechas

    /** La entrada del metro en la esquina, por el arco `metro` (lectura, sección 4). */
    enum class Metro { NADA, OBRAS_LEJOS, OBRAS_ESQUINA, BARANDILLA, FAROLES }

    fun metro(m: Momento): Metro {
        val a = m.arco("metro")
        return if (a < 0.05f) Metro.NADA else if (a < 0.25f) Metro.OBRAS_LEJOS else if (a < 0.7f) Metro.OBRAS_ESQUINA else if (a < 0.9f) Metro.BARANDILLA else Metro.FAROLES
    }

    /**
     * Lo mojado del empedrado, de 0 (seco y mate) a 1 (negro y brillante): con lluvia y tormenta, entero; con nieve, el
     * barro; con niebla, húmedo; y las mañanas de verano, recién regado («las calles se riegan temprano») **[Diseño propio]**.
     */
    fun mojado(m: Momento): Float {
        val regado = if (m.ficha.estacion == Estacion.VERANO && m.hora >= 6.0 && m.hora < 9.0) 0.45f else 0f
        return when (m.ficha.clima) {
            Clima.LLUVIA, Clima.TORMENTA -> 1f
            Clima.NIEVE -> 0.6f
            Clima.NIEBLA -> 0.35f
            Clima.NUBES -> maxOf(0.08f, regado)
            Clima.DESPEJADO, Clima.VIENTO, Clima.POLVO, Clima.SIN_CLIMA -> regado
        }
    }

    // ---------------------------------------------------------------- La luz

    private fun Luces.con(ambiente: Color, bruma: Color, alto: Color = this.alto, medio: Color = this.medio, bajo: Color = this.bajo, brumaFuerza: Float = this.brumaFuerza) = Luces(
        alto = alto, medio = medio, bajo = bajo, ambiente = ambiente, bruma = bruma, brumaFuerza = brumaFuerza,
        solX = solX, solAltura = solAltura, solColor = solColor, solFuerza = solFuerza, lunaX = lunaX, lunaAltura = lunaAltura,
        estrellas = estrellas, noche = noche, nublado = nublado, eclipse = 0f,
    )

    /**
     * La luz de París: el aire gris perla, un poco lila en la bruma (el humo de las chimeneas); los días cubiertos, «un gris
     * parejo, como una piedra recién graniada»; la niebla, amarillenta; la noche, azul violeta con forma, no negra.
     */
    internal fun luces(m: Momento): Luces {
        val l = m.luces(); val dia = (1f - l.noche).coerceIn(0f, 1f); val n = l.noche * (1f - 0.3f * l.nublado)
        val niebla = if (m.ficha.clima == Clima.NIEBLA) 1f else 0f
        val perla = Color(0xFFCFCBD2)
        val bruma = lerp(lerp(lerp(l.bruma, perla, 0.35f * dia), Color(0xFFD8CCA4), 0.4f * niebla * dia), Color(0xFF4E4E86), 0.45f * n)
        val ambiente = lerp(l.ambiente, Color(0xFF9096CC), 0.32f * n)
        val bajo = lerp(lerp(l.bajo, perla, 0.18f * dia * (1f - l.nublado)), Color(0xFFD9CBA0), 0.35f * niebla * dia)
        return l.con(ambiente = ambiente, bruma = bruma, bajo = bajo, alto = lerp(l.alto, Color(0xFF5E86B4), 0.15f * dia * (1f - l.nublado)),
            brumaFuerza = (l.brumaFuerza + 0.12f * niebla).coerceAtMost(1f))
    }

    // ---------------------------------------------------------------- El cuadro

    /**
     * El cuadro por planos, de lo lejano a lo cercano: el cielo; el empedrado con las aceras y el charco ([CalleNouveau],
     * antes que el fondo porque las casas de la calle se asientan en él); el fondo de la calle, la cerca del solar y el
     * camino de oro de la tarde; el primer velo de la niebla; las sombras en el suelo; los árboles y el segundo velo; la
     * entrada del metro, la valla y el farol, y el tercer velo; la casa del taller y el carro, nítidos; las luces de la
     * noche, el tiempo y el grano.
     */
    override fun DrawScope.quieta(m: Momento) {
        val v = MiradaNouveau(m)
        with(FondoNouveau) { cielo(v) }
        with(CalleNouveau) { suelo(v) }
        with(FondoNouveau) { lejos(v); cerca(v) }
        with(LucesNouveau) { caminoDeOro(v); velo(v, 0) }
        with(CalleNouveau) { sombras(v) }
        with(FondoNouveau) { arboles(v) }
        with(LucesNouveau) { velo(v, 1) }
        with(MetroNouveau) { metro(v) }
        with(VallaNouveau) { valla(v); farol(v) }
        with(LucesNouveau) { velo(v, 2) }
        with(TallerNouveau) { taller(v) }
        with(CarroNouveau) { carro(v) }
        with(LucesNouveau) { luces(v); tiempo(v) }
        grano(Azar(Semilla.de("nouveau", "grano")), 0.6f + 0.4f * v.r.dia)
    }

    override fun seMueve(m: Momento): Boolean = io.github.ruddy2003.vestigium.ui.escenas.paisaje.seMueve(m.ficha.clima)

    override fun DrawScope.viva(m: Momento, reloj: Float) {
        val v = MiradaNouveau(m, ligera = true)
        tiempoVivo(v.l, v.clima, reloj, CamaraNouveau.H, m.semilla("tiempo"))
    }

    // ---------------------------------------------------------------- El gato y los objetos (fase 1: los sitios)

    /** El suelo del gato: el adoquín de delante, entre la acera del taller y el carro. */
    const val PISO_GATO = 268f
    const val GATO_DESDE = 60f
    const val GATO_HASTA = 200f

    override fun anclas(m: Momento): List<Ancla> = buildList {
        add(Ancla(TipoAncla.SUELO, GATO_DESDE, PISO_GATO, hasta = GATO_HASTA))
        // El objeto del día: el chico, en el escalón de la puerta; el grande, en el carro (fase 2: con sus nombres).
        add(Ancla(TipoAncla.OBJETO, TallerNouveau.UMBRAL.x, TallerNouveau.UMBRAL.y))
        add(Ancla(TipoAncla.ABRIGO, TallerNouveau.ABRIGO.x, TallerNouveau.ABRIGO.y))
    }
}

/** Las cuentas de la hora: lo que está encendido. */
internal object HorasNouveau {
    /** Los faroles de gas, de 0 (apagados) a 1: se encienden al oscurecer y con niebla cerrada. */
    fun gas(m: Momento): Float {
        val l = m.luces()
        val niebla = if (m.ficha.clima == Clima.NIEBLA) 0.35f else 0f
        return maxOf(((l.noche - 0.25f) / 0.35f).coerceIn(0f, 1f), niebla * ((l.noche + 0.2f) / 0.4f).coerceIn(0f, 1f))
    }

    /** La lámpara de trabajo del taller, de 0 a 1: de 7:30 a 19:00, y se nota cuando falta luz de fuera. */
    fun lampara(m: Momento): Float {
        val h = m.hora
        if (h < 7.5 || h >= 19.0) return 0f
        val l = m.luces()
        return (0.35f + 0.9f * l.noche + 0.5f * l.nublado).coerceIn(0f, 1f)
    }
}
