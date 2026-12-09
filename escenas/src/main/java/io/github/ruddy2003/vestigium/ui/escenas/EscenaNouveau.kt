package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Luces
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Rayo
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
 * son los del tema y van en pequeño. **El rojo ladrillo y el azul de Prusia solo existen dentro de los carteles** (y en
 * las banderas de la Exposición de 1900).
 */
internal object ColorNouveau {
    // ---- La materia.
    val PIEDRA = Color(0xFFC9C2B0)                                              // la piedra de París
    val CREMA = Color(0xFFE4DAC2)                                               // la piedra al sol del fondo
    val PIEDRA_CALIDA = Color(0xFFC8A884)                                       // el rebote tibio en la sombra
    val CINC = Color(0xFF8E99A6)                                                // los tejados de cinc
    val PIZARRA = Color(0xFF5C6370)                                             // la pizarra de las mansardas, el cinc en sombra
    val ADOQUIN = Color(0xFF7E8085)                                             // el adoquín de granito, gris frío
    val LOSA = Color(0xFFADAFAE)                                                // las losas de la acera, gris claro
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
    val ESCARCHA = Color(0xFFDCE6EE)                                            // la tela de hielo de la helada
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
 * de la calle, la cerca y los árboles ([FondoNouveau], con el remate de [TejadosNouveau]); el empedrado, las aceras, el
 * charco y las sombras ([CalleNouveau]); la entrada del metro por fechas ([MetroNouveau]); la valla y el farol
 * ([VallaNouveau]); la casa del taller ([TallerNouveau]); el carro ([CarroNouveau]) o, el día de la prensa, el carro con
 * su caballo ([PrensaNouveau]); la Exposición ([FeriaNouveau]); lo de cada día del cuento y de cada estación
 * ([DiasNouveau]); las luces de la noche, el tiempo y los velos de la niebla ([LucesNouveau]).
 */
internal object EscenaNouveau : EscenaVida {
    override val vidas = listOf("litografa")

    /**
     * La franja del fondo del teléfono ([franjaFondo]), un poco a la derecha del centro (en un teléfono de 1080 × 2400, de
     * x 134 a 262): la boca de la calle con el cañón y su cielo del oeste, el plátano grande, la esquina con el charco (o
     * la cerca de obra, o la entrada del metro con sus dos candelabros, que queda en el medio) y, en el borde de la
     * derecha, el farol de gas. La casa del taller, el cajón del objeto, la valla y el carro, que son el marco, quedan
     * fuera; el suelo del gato, a medias. Con 0.5 el farol se queda fuera y asoma el canto verde del escaparate.
     */
    override val franjaFondo: Float get() = 0.52f

    // ---------------------------------------------------------------- Dónde está la calle

    /**
     * La calle de siempre, o **la de la Exposición** (del 14 abr al 11 nov 2029: el estado `exposicion` del calendario), que
     * es la misma calle con banderas, la valla llena, la torre lejos y, de noche, el resplandor del oeste. Auteuil es una
     * visita de un día: ese día se ve la calle sin cambio (se anota para el autor).
     */
    enum class Calle(val clave: String) { DE_SIEMPRE(""), EXPOSICION("exposicion") }

    fun calle(m: Momento): Calle = Calle.entries.firstOrNull { it.clave == m.estado } ?: Calle.DE_SIEMPRE

    /** Si hoy la calle está de fiesta por la Exposición. */
    fun deFeria(m: Momento): Boolean = when (calle(m)) {
        Calle.DE_SIEMPRE -> false
        Calle.EXPOSICION -> true
    }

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

    // ---------------------------------------------------------------- Los días del cuento

    internal fun hoyEs(m: Momento, id: String): Boolean = m.ficha.especiales.any { it.dia.id == id }
    internal fun mesDia(m: Momento): String = m.ficha.dia.substring(5)

    /** Lo que un día del cuento deja a la vista (todo **[Diseño propio]** a partir de lo que dice el cuento ese día). */
    enum class Senal {
        /** `obras_metro`, `obras_esquina`: la carretilla de las obras con su tierra amarilla, delante del taller. */
        CARRETILLA,
        /** `medee`, `hamlet`: el cartel nuevo, alto y estrecho «como una puerta», de dibujo propio. */
        CARTEL_COMO_UNA_PUERTA,
        /** `su_cartel`: el cartel del pabellón con sus banderas (se queda en la valla lo que dura la Exposición). */
        CARTEL_DEL_PABELLON,
        /** Los días de cartel nuevo: el cubo de engrudo con su brocha y la escalera de mano, al pie de la valla. */
        CUBO_Y_ESCALERA,
        /** `tormenta_abril`: el agua corre por el arroyo y entra por la puerta del taller. */
        AGUA_EN_EL_BORDILLO,
        /** `prensa_vapor`: el carro con la caja de la prensa de vapor y su caballo, en lugar del carro de mano. */
        PRENSA,
        /** La Exposición entera, desde `abre_exposicion`: banderolas de lado a lado de la calle y banderas en el balcón. */
        BANDEROLAS,
        /** `cierra_exposicion`: la guirnalda descolgada de un lado, colgando de la casa del taller. */
        BANDEROLA_CAIDA,
        /** `electricidad`: de noche, el resplandor más fuerte, de colores, y los haces de los reflectores. */
        REFLECTORES,
        /** `abre_metro`: la barandilla recién puesta, con el montón de adoquines que sobraron. */
        ADOQUINES_SUELTOS,
        /** `nieve`: el taller trabaja todo el día con las lámparas encendidas. */
        LAMPARAS_TODO_EL_DIA,
        /** `faroles`: los candelabros recién puestos, con la escalera de los que los montaron. */
        ESCALERA_EN_EL_CANDELABRO,
        /** `calor`: el cielo blanco de tanto azul y las persianas cerradas. */
        PERSIANAS_CERRADAS,
        /** `dibujo_lluvia`: la entrada del metro bajo la lluvia, con los faroles encendidos todo el día. */
        FAROLES_BAJO_LA_LLUVIA,
        /** `helada`: la escarcha en el adoquín, en el cinc y en el vidrio. */
        ESCARCHA,
    }

    /** Los días del cuento y la señal que deja cada uno (los lee la prueba). `auteuil` y `anvers` no cambian la calle. */
    internal val SENAL_DE = mapOf(
        "obras_metro" to Senal.CARRETILLA, "obras_esquina" to Senal.CARRETILLA, "medee" to Senal.CARTEL_COMO_UNA_PUERTA,
        "hamlet" to Senal.CARTEL_COMO_UNA_PUERTA, "su_cartel" to Senal.CARTEL_DEL_PABELLON, "tormenta_abril" to Senal.AGUA_EN_EL_BORDILLO,
        "prensa_vapor" to Senal.PRENSA, "abre_exposicion" to Senal.BANDEROLAS, "cierra_exposicion" to Senal.BANDEROLA_CAIDA,
        "electricidad" to Senal.REFLECTORES, "abre_metro" to Senal.ADOQUINES_SUELTOS, "nieve" to Senal.LAMPARAS_TODO_EL_DIA,
        "faroles" to Senal.ESCALERA_EN_EL_CANDELABRO, "calor" to Senal.PERSIANAS_CERRADAS, "dibujo_lluvia" to Senal.FAROLES_BAJO_LA_LLUVIA,
        "helada" to Senal.ESCARCHA,
    )

    /**
     * Las señales de hoy. Cada día del cuento que deja algo a la vista tiene la suya (lo vigila `EscenaNouveauPrueba`); la
     * escena las lee para pintarlas y no las decide en otra parte. Las de la Exposición siguen lo que dura el estado: las
     * banderolas, y el cartel del pabellón desde `su_cartel`.
     */
    internal fun senales(m: Momento): Set<Senal> = buildSet {
        for ((id, s) in SENAL_DE) if (hoyEs(m, id)) add(s)
        if (m.con("carteles")) add(Senal.CUBO_Y_ESCALERA)
        if (deFeria(m)) {
            add(Senal.BANDEROLAS)
            if (m.ficha.temporada == 3 && mesDia(m) >= "04-20") add(Senal.CARTEL_DEL_PABELLON)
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
     * parejo, como una piedra recién graniada»; la niebla, amarillenta; la noche, azul violeta con forma, no negra. El día
     * del calor, «el cielo, blanco de tanto azul».
     */
    internal fun luces(m: Momento): Luces {
        val l = m.luces(); val dia = (1f - l.noche).coerceIn(0f, 1f); val n = l.noche * (1f - 0.3f * l.nublado)
        val niebla = if (m.ficha.clima == Clima.NIEBLA) 1f else 0f
        val calor = if (hoyEs(m, "calor")) dia else 0f
        // El día del dibujo bajo la lluvia, el aguacero oscurece el día hacia el azul pizarra, para que las luces manden.
        val aguacero = if (hoyEs(m, "dibujo_lluvia")) 0.34f * dia else 0f
        val perla = Color(0xFFCFCBD2)
        val bruma = lerp(lerp(lerp(lerp(lerp(l.bruma, perla, 0.35f * dia), Color(0xFFD8CCA4), 0.4f * niebla * dia), Color(0xFF4E4E86), 0.45f * n), Color(0xFFEDEBE2), 0.4f * calor), Color(0xFF9DA3B6), aguacero)
        val ambiente = lerp(lerp(l.ambiente, Color(0xFF9096CC), 0.32f * n), Color(0xFF747C96), aguacero)
        val bajo = lerp(lerp(lerp(lerp(l.bajo, perla, 0.18f * dia * (1f - l.nublado)), Color(0xFFD9CBA0), 0.35f * niebla * dia), Color(0xFFF2F1EC), 0.55f * calor), Color(0xFFA6ACBE), aguacero)
        val alto = lerp(lerp(lerp(l.alto, Color(0xFF5E86B4), 0.15f * dia * (1f - l.nublado)), Color(0xFFC9DAE6), 0.6f * calor), Color(0xFF6C7590), aguacero)
        return l.con(ambiente = ambiente, bruma = bruma, bajo = bajo, alto = alto, medio = lerp(lerp(l.medio, Color(0xFFE2E8EA), 0.55f * calor), Color(0xFF8C93A8), aguacero),
            brumaFuerza = (l.brumaFuerza + 0.12f * niebla).coerceAtMost(1f))
    }

    // ---------------------------------------------------------------- El cuadro

    /**
     * El cuadro por planos, de lo lejano a lo cercano: el cielo; el empedrado con las aceras y el charco ([CalleNouveau],
     * antes que el fondo porque las casas de la calle se asientan en él); el fondo de la calle, la cerca del solar y el
     * camino de oro de la tarde; el primer velo de la niebla; las sombras en el suelo; los árboles, las banderolas de la
     * Exposición y el segundo velo; la valla y el farol con lo que dejan a su pie los días del cuento, la entrada del metro
     * (más cerca que la valla) con lo de la esquina, y el tercer velo; la casa del taller y el carro (o la prensa), nítidos, con lo de la puerta; las luces de la noche, el
     * tiempo y el grano.
     */
    override fun DrawScope.quieta(m: Momento) {
        val v = MiradaNouveau(m)
        with(FondoNouveau) { cielo(v) }
        with(CalleNouveau) { suelo(v) }
        with(DiasNouveau) { enElSuelo(v) }
        with(FondoNouveau) { lejos(v); cerca(v) }
        with(LucesNouveau) { caminoDeOro(v); velo(v, 0) }
        with(CalleNouveau) { sombras(v) }
        with(FondoNouveau) { arboles(v) }
        with(FeriaNouveau) { guirnalda(v) }
        with(LucesNouveau) { velo(v, 1) }
        // La valla y su farol están detrás de la entrada del metro (z 9.8 y 9.3 contra 6 a 9.7): van antes.
        with(VallaNouveau) { valla(v); farol(v) }
        with(DiasNouveau) { alPieDeLaValla(v) }
        with(MetroNouveau) { metro(v) }
        with(DiasNouveau) { enLaEsquina(v) }
        with(LucesNouveau) { velo(v, 2) }
        with(TallerNouveau) { taller(v) }
        if (v.prensa) with(PrensaNouveau) { prensa(v) } else with(CarroNouveau) { carro(v) }
        with(DiasNouveau) { enLaPuerta(v) }
        with(ObjetosNouveau) { objetos(v) }                                                   // el objeto del día (EscenaNouveauObjetos.kt)
        with(FeriaNouveau) { caida(v) }
        with(LucesNouveau) { luces(v); tiempo(v) }
        grano(Azar(Semilla.de("nouveau", "grano")), 0.6f + 0.4f * v.r.dia)
    }

    override fun seMueve(m: Momento): Boolean = io.github.ruddy2003.vestigium.ui.escenas.paisaje.seMueve(m.ficha.clima)

    /** Lo que se mueve: el tiempo y, con viento, los carteles mal pegados, que «aletean como pájaros». */
    override fun DrawScope.viva(m: Momento, reloj: Float) {
        val v = MiradaNouveau(m, ligera = true)
        tiempoVivo(v.l, v.clima, reloj, CamaraNouveau.H, m.semilla("tiempo"))
        if (v.clima == Clima.VIENTO) with(VallaNouveau) { aleteo(v, reloj) }
    }

    // ---------------------------------------------------------------- El gato y los objetos

    /** El suelo del gato: el adoquín de delante, entre la esquina de la acera del taller y el carro. */
    const val PISO_GATO = 268f
    const val GATO_DESDE = 60f
    const val GATO_HASTA = 200f

    /** El objeto grande del calendario: la piedra litográfica, «que pesa como un niño», se recuesta en la jamba. */
    val GRANDES = setOf("piedra")

    fun esGrande(m: Momento): Boolean = m.ficha.objeto in GRANDES

    /**
     * La luz del gato donde pisa: la de la hora, pareja ([CuadroLab.luzPareja]); de lado le da el sol o la luna. **De noche,
     * dos luces** (como en Colonos): del lado de la lumbre que más le llega según su sitio en el suelo (la lámpara del
     * escaparate si está encendida, a su izquierda; el farol de la valla, calle adentro a la derecha; desde 2030, los faroles
     * del metro), el filo cálido del gas y más contraste; y lo demás, **el azul de la luna**, sin oscurecerlo **[Diseño
     * propio]**. El gas, un punto más fuerte que al principio (S22, cierre: el gato quedaba gris y apagado). Con nieve en el
     * suelo, su sombra en ella, más honda y más fría, para que se despegue del blanco (el color del gato no se toca).
     */
    override fun luzDelGato(m: Momento, en: Offset): LuzGato {
        val v = MiradaNouveau(m, ligera = true); val l = v.l; val r = v.r
        // Donde pisa, en el mundo: el adoquín a la altura de [en].
        val z = CamaraNouveau.F * CamaraNouveau.OJO / (en.y - CamaraNouveau.H).coerceAtLeast(20f)
        val x = (en.x - CamaraNouveau.CX) * z / CamaraNouveau.F
        fun cuanto(q: V3, d0: Float, d1: Float) = ((d1 - kotlin.math.hypot(q.x - x, q.z - z)) / (d1 - d0)).coerceIn(0f, 1f)
        val ventana = CamaraNouveau.ESCAPARATE.en(CamaraNouveau.LARGO / 2f, 1.3f, 0.3f)
        val farol = V3(VallaNouveau.FAROL.x, VallaNouveau.FAROL_ALTO - 0.3f, VallaNouveau.FAROL.y)
        val candelabros = V3(0.8f, 3.7f, 9.0f)
        val lampara = 0.85f * HorasNouveau.lampara(m) * cuanto(ventana, 1.5f, 7f)
        val gas = 0.95f * v.gas * cuanto(farol, 4f, 11f)
        val metro = 0.6f * v.farolMetro * cuanto(candelabros, 4f, 11f)
        val calida = (lampara + gas + metro).coerceAtMost(1f)
        val enLaNieve = sombraEnLaNieve(v, r)
        val manda = listOf(ventana to lampara, farol to gas, candelabros to metro).maxByOrNull { it.second }!!.first
        val astro = (r.fuerza / 0.6f).coerceIn(0f, 1f)
        val dela = (calida / (calida + 0.4f * astro + 0.01f)).coerceIn(0f, 0.7f)
        val tibio = lerp(ColorNouveau.GAS, ColorNouveau.LAMPARA, (lampara / (calida + 0.001f)).coerceIn(0f, 1f))
        val filo = lerp(lerp(Color(0xFFFFF0D8), ColorNouveau.LUNA, l.noche), tibio, dela)
        val lat = if (calida > 0.03f && calida > 0.5f * astro) (if (CamaraNouveau.p(manda).x >= en.x) 1f else -1f) else r.lat
        val pareja = CuadroLab.luzPareja(l.tono(Color.White), l.noche, filo, lat, maxOf(astro, calida), r.color)
        // Del otro lado, la luna: lo que no alumbra el gas se va al azul de la noche (con la misma luz, sin oscurecerlo).
        val azul = 0.6f * l.noche * (1f - 0.5f * dela)
        if (azul < 0.02f && dela < 0.02f) return if (enLaNieve == null) pareja else LuzGato(enLaNieve(pareja.rayo), pareja.noche, pareja.brillo, pareja.tono)
        val q = pareja.rayo
        val rayo = Rayo(q.dia, q.lat, q.cot, q.tan, q.ax, q.ay, q.fuerza, q.color, (q.contraste + 0.25f * dela).coerceAtMost(1f)).let { enLaNieve?.invoke(it) ?: it }
        // El lado del gas, con su color (no el crema del día); cerca del farol, el pelo entero un punto más tibio.
        val brillo = lerp(pareja.brillo, lerp(tibio, Color.White, 0.25f), dela)
        // De noche, un punto más de calor en el pelo cerca de las luces (S22, cierre); de día, como estaba.
        val calor = 0.12f * ((dela - 0.35f) / 0.35f).coerceIn(0f, 1f) + 0.14f * l.noche * ((dela - 0.3f) / 0.35f).coerceIn(0f, 1f)
        return LuzGato(rayo, pareja.noche, brillo) { c ->
            val t = pareja.tono(c); val y = 0.3f * t.red + 0.59f * t.green + 0.11f * t.blue
            val fria = lerp(t, Color(minOf(1f, y * 0.8f), minOf(1f, y * 0.98f), minOf(1f, y * 1.25f), t.alpha), azul)
            lerp(fria, Color(minOf(1f, fria.red * 1.18f), minOf(1f, fria.green * tibio.green * 1.06f), fria.blue * tibio.blue, fria.alpha), calor)
        }
    }

    /**
     * Con nieve, la sombra del gato en el suelo (la del motor, que sale del [Rayo]): más honda y de un gris azul, para que
     * el crema del gato se despegue del blanco (S22, cierre). Sin nieve, null: la de siempre.
     */
    private fun sombraEnLaNieve(v: MiradaNouveau, r: Rayo): ((Rayo) -> Rayo)? {
        if (v.nieve < 0.5f) return null
        val honda = lerp(lerp(r.color, Color(0xFF55607E), 0.55f), ColorNouveau.NOCHE, 0.15f * v.noche)
        return { q -> Rayo(q.dia, q.lat, q.cot, q.tan, q.ax, q.ay, maxOf(q.fuerza, 0.6f), honda, q.contraste) }
    }

    override fun estorbos(m: Momento): List<Float> = emptyList()

    override fun anclas(m: Momento): List<Ancla> = buildList {
        add(Ancla(TipoAncla.SUELO, GATO_DESDE, PISO_GATO, hasta = GATO_HASTA))
        add(Ancla(TipoAncla.MIRADOR, SitioNouveau.MIRADOR.x, SitioNouveau.MIRADOR.y))               // en el canto del bordillo de la esquina
        // El objeto del día: el chico, en el cajón junto a la puerta; el grande, recostado en la jamba (EscenaNouveauObjetos.kt).
        add(Ancla(TipoAncla.OBJETO, ObjetosNouveau.ancla(m), PISO_GATO))
        // A cubierto: debajo de la caja del carro de mano; el día de la prensa, arrimado a la esquina de la acera.
        add(Ancla(TipoAncla.ABRIGO, if (hoyEs(m, "prensa_vapor")) SitioNouveau.ABRIGO_PRENSA.x else SitioNouveau.ABRIGO.x, PISO_GATO))
    }
}

/**
 * Dónde van las cosas de la esquina en el lienzo, con los nombres de siempre (S19/S20) **[Diseño propio]**:
 * - [SOPORTE_CHICO]: el objeto chico, en el alféizar del escaparate (delante del vidrio oscuro, a la vista); [UMBRAL], el
 *   otro sitio: el escalón de la puerta del chaflán.
 * - [PIE_GRANDE] y [APOYO_GRANDE]: el grande (la piedra litográfica) pisa la acera al pie del machón entre la puerta y el
 *   escaparate y se recuesta en la jamba; [apoyoCarro]: si hace falta, el carro (encima de las resmas del carro de mano; el
 *   día de la prensa, en la cola del carro bajo, delante de la caja).
 * - [MIRADOR]: el gato, sentado en el canto del bordillo de la esquina de la acera, mirando la calle.
 * - [ABRIGO]: debajo de la caja del carro de mano, al pie de la rueda; el día de la prensa (sin el carro), [ABRIGO_PRENSA].
 */
internal object SitioNouveau {
    val SOPORTE_CHICO: Offset = TallerNouveau.ALFEIZAR
    val UMBRAL: Offset = TallerNouveau.UMBRAL
    val PIE_GRANDE: Offset = TallerNouveau.JAMBA
    val APOYO_GRANDE: Offset = TallerNouveau.JAMBA_ARRIBA
    val APOYO_CARRO: Offset get() = CarroNouveau.APOYO
    val APOYO_PRENSA: Offset get() = PrensaNouveau.APOYO
    fun apoyoCarro(m: Momento): Offset = if (EscenaNouveau.hoyEs(m, "prensa_vapor")) APOYO_PRENSA else APOYO_CARRO
    val MIRADOR: Offset = CamaraNouveau.p(-1.33f, CamaraNouveau.ACERA, 3.62f)
    val ABRIGO = Offset(350f, EscenaNouveau.PISO_GATO)
    val ABRIGO_PRENSA = Offset(66f, EscenaNouveau.PISO_GATO)
}

/** Las cuentas de la hora: lo que está encendido. */
internal object HorasNouveau {
    /** Los faroles de gas, de 0 (apagados) a 1: se encienden al oscurecer y con niebla cerrada. */
    fun gas(m: Momento): Float {
        val l = m.luces()
        val niebla = if (m.ficha.clima == Clima.NIEBLA) 0.35f else 0f
        return maxOf(((l.noche - 0.25f) / 0.35f).coerceIn(0f, 1f), niebla * ((l.noche + 0.2f) / 0.4f).coerceIn(0f, 1f))
    }

    /**
     * La lámpara de trabajo del taller, de 0 a 1: de 7:30 a 19:00, y se nota cuando falta luz de fuera. El día de la nieve
     * («el taller trabaja todo el día con las lámparas encendidas») y el del dibujo bajo la lluvia, entera; ese día, hasta
     * las diez de la noche (dibuja la entrada con sus faroles encendidos) **[Diseño propio]**.
     */
    fun lampara(m: Momento): Float {
        val h = m.hora
        val hasta = if (EscenaNouveau.hoyEs(m, "dibujo_lluvia")) 22.0 else 19.0
        if (h < 7.5 || h >= hasta) return 0f
        if (EscenaNouveau.hoyEs(m, "nieve") || EscenaNouveau.hoyEs(m, "dibujo_lluvia")) return 1f
        val l = m.luces()
        return (0.35f + 0.9f * l.noche + 0.5f * l.nublado).coerceIn(0f, 1f)
    }

    /**
     * Los faroles del metro, de 0 a 1 (desde el 18 mar 2030): con los de gas; el día del dibujo, encendidos todo el día
     * bajo la lluvia, que es como ella los dibuja.
     */
    fun farolesDelMetro(m: Momento, metro: EscenaNouveau.Metro, gas: Float): Float = when (metro) {
        EscenaNouveau.Metro.FAROLES -> if (EscenaNouveau.hoyEs(m, "dibujo_lluvia")) maxOf(gas, 0.85f) else gas
        EscenaNouveau.Metro.NADA, EscenaNouveau.Metro.OBRAS_LEJOS, EscenaNouveau.Metro.OBRAS_ESQUINA, EscenaNouveau.Metro.BARANDILLA -> 0f
    }

    /**
     * El resplandor de la Exposición, de 0 a 1,4: desde que oscurece hasta las 23:00, «el cielo se enciende de otro color,
     * como un amanecer equivocado»; la noche de la electricidad, más fuerte **[Diseño propio]**.
     */
    fun feria(m: Momento): Float {
        if (!EscenaNouveau.deFeria(m)) return 0f
        val h = m.hora
        if (h >= 23.0 || h < 5.0) return 0f
        val k = ((m.luces().noche - 0.3f) / 0.35f).coerceIn(0f, 1f)
        return k * (if (EscenaNouveau.hoyEs(m, "electricidad")) 1.4f else 1f)
    }
}
