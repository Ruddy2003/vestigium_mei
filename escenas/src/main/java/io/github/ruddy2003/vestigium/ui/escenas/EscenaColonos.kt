package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Luces
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Rayo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.grano
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.tiempoQuieto
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.tiempoVivo
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.Semilla
import io.github.ruddy2003.vestigium.vidas.FichaDelDia
import java.time.LocalDate

/**
 * La paleta de Colonos: catorce colores de materia y cuatro de luz. Manda el gris cálido de la lámina vieja con su óxido,
 * sobre la tierra parda del llano y la negra de la milpa; lo acompañan el gris de las tablas viejas y el claro de las
 * nuevas, el verde del maíz y el de los sauces, y la cal de los barriles y de la torre. Los acentos van en pequeño y se
 * repiten: el azul marino gastado de las láminas azules vuelve en la puerta azul del muro; el rojo ladrillo del trapo que
 * marca lo flojo, en una manta y en el óxido; el amarillo maíz de la espiga, en la luz de las bombillas y de los faroles.
 * Del tema de la app (un almacén de frontera) se quedan solo esos tonos (gaceta, marino, ladrillo, pino, maíz)
 * **[Diseño propio]**: el cuento es un pueblo pobre hecho con lo que hubo a mano.
 */
internal object ColorColonos {
    // ---- Catorce colores de materia.
    val LAMINA = Color(0xFF8D8880)                                              // la lámina galvanizada vieja, gris cálido
    val OXIDO = Color(0xFF94532F)                                               // el óxido de la lámina y de los coches
    val AZUL = Color(0xFF4D6E92)                                                // las láminas azules y la puerta azul del muro (marino gastado)
    val TABLA = Color(0xFF8A7D6C)                                               // la tabla vieja, gris de sol
    val PINO = Color(0xFFC09A68)                                                // la tabla nueva, el mango, la madera clara
    val TIERRA = Color(0xFF94795A)                                              // la tierra pisada del llano y de la plaza
    val NEGRA = Color(0xFF3F3530)                                               // la tierra negra de la milpa, el hollín
    val HIERBA = Color(0xFF9C9862)                                              // la hierba rala del llano
    val MAIZ = Color(0xFF6A8A3C)                                                // el maíz y las calabazas en verde
    val ESPIGA = Color(0xFFD4B45E)                                              // la espiga, el maíz seco, la paja
    val CAL = Color(0xFFEAE5D8)                                                 // la cal de la torre, los barriles blancos
    val PIEDRA = Color(0xFF9B978E)                                              // la piedra del arroyo, redonda y gris
    val ADOBE = Color(0xFFAB8460)                                               // el adobe de las trojes
    val LADRILLO = Color(0xFF9F4632)                                            // el trapo rojo, una manta, la bombona

    // ---- Las cuatro luces: la bombilla y los faroles, la lumbre de la fogata, el violeta de las sombras y la luna.
    val BOMBILLA = Color(0xFFFFD27A)
    val LUMBRE = Color(0xFFFFA24E)
    val SOMBRA = Color(0xFF6C6AAE)
    val LUNA = Color(0xFFC4D0EE)

    // ---- Mezclas con nombre.
    val LAMINA_OSC = lerp(LAMINA, NEGRA, 0.45f)
    val TABLA_OSC = lerp(TABLA, NEGRA, 0.5f)
    val QUEMADO = lerp(NEGRA, Color(0xFF1E1A18), 0.5f)
    val SAUCE = lerp(MAIZ, HIERBA, 0.55f)
    val AGUA = lerp(Color(0xFF7C9594), TIERRA, 0.25f)
    val NIEVE = Color(0xFFF0F0EA)                                               // nunca blanco puro
    val NIEVE_SOMBRA = lerp(NIEVE, SOMBRA, 0.42f)
    val BARRO = lerp(LADRILLO, TIERRA, 0.45f)
    val GACETA = lerp(CAL, ESPIGA, 0.35f)                                       // los costales, la manta cruda
    val MULA = lerp(OXIDO, NEGRA, 0.55f)
}

/**
 * Colonos: el mundo de Ruth, colona de El Remanso, un pueblo de láminas dentro de un muro hecho con lo que hubo a mano, en
 * mitad de un llano tan plano que el tiempo se ve venir (tanda S19, años 2288 a 2292; recompuesto en la ronda de exteriores). **Un solo
 * cuadro**: El Remanso visto desde el alero de Ruth, en lo alto del pueblo, de frente al muro del este. A la izquierda, el
 * poste del alero (con la banderita) y el escalón con el bidón y el objeto del día; abajo, el patio de tierra pisada del
 * gato y la leña; en medio, la plaza roja con la fogata, la mula y las gallinas, la casa común, la torre del agua, la
 * casa de la radio con su antena y, a la derecha, las trojes y la milpa; al fondo el muro cruza de frente, con su portón
 * y sus puertas de coche, y por encima se ve el llano con la carretera vieja y sus restos, la gasolinera, la loma y la
 * raya. Sin personas: el oficio se cuenta con lo que deja.
 *
 * Los planos, cada uno en su archivo: desde dónde se mira y la luz ([CamaraColonos], [MiradaColonos]); el cielo y el
 * llano ([FondoColonos]); el muro ([MuroFrenteColonos]) y su incendio ([FuegoColonos]); la plaza, su lumbre y la milpa
 * ([ClaroColonos]); los edificios y la torre ([EdificiosColonos]); los animales ([BestiasColonos]); el patio y la casa de
 * Ruth ([DelanteColonos]); lo que dejan los días del cuento, en el llano y el muro ([SenalesColonos]) y en la plaza y la
 * puerta ([SenalesPlazaColonos]); los doce objetos ([ObjetosColonos]). Las cuentas de la hora (lo encendido, el humo,
 * la fogata) están en [HorasColonos]. La casa nueva (desde el 5 abr 2031) y la de Gabino quedan fuera del cuadro: sus
 * cuentas siguen, para las pruebas y por si vuelven a caber.
 *
 * Lo que cuenta, igual que el cuento (todo sale de la ficha; ver el comentario de su calendario en `AnioG8.kt`):
 * - **Dónde está** ([lugar]): el pueblo, el auxilio (provisional: el pueblo sin ella, [provisional]), el asedio y el encierro.
 * - **El muro por fechas** ([muro], [piedraHecha]), **el maíz** ([maiz], [alturaDelMaiz]) y **la torre** ([torre]).
 * - **Lo que queda desde su día** ([tablaDeLaFlecha], [carro], [mula], [listaDeGuardias], [pozo], [bancoYSombrero],
 *   [alambreEnLaMilpa], [casaDeGabinoVacia], [casaNueva], [carretilla]).
 * - **La nieve en el suelo** ([nieveEnElSuelo]) y **los días del cuento** ([senales]).
 */
internal object EscenaColonos : EscenaVida {
    override val vidas = listOf("colona")
    /**
     * La franja del fondo del teléfono ([franjaFondo]), con la vista de frente de la ronda de exteriores: la plaza con la
     * fogata, el portón del muro con su bombilla y la mula en el abrevadero; la torre del agua queda fuera, a la izquierda
     * (con 0.5 se cortaban sus patas en el borde).
     */
    override val franjaFondo: Float get() = 0.55f

    // ---------------------------------------------------------------- Dónde está

    /** Dónde está Ruth. [clave] es el estado del calendario; el pueblo de siempre es lo que queda. */
    internal enum class Lugar(val clave: String) { PUEBLO(""), AUXILIO("auxilio"), ASEDIO("asedio"), ENCIERRO("encierro") }

    internal fun lugar(m: Momento): Lugar = Lugar.entries.firstOrNull { it.clave == m.estado } ?: Lugar.PUEBLO

    /**
     * Si hoy el cuadro es provisional: el auxilio (Piedra Blanca, Cuatro Molinos, Los Silos) pide «otro pueblo», que no
     * tiene cuadro; se pinta El Remanso sin ella (la puerta cerrada con la tranca, sin sus botas ni lo suyo en el escalón,
     * sin la mula ni el carro, menos humo) **[Diseño propio]**.
     */
    internal fun provisional(m: Momento): Boolean = when (lugar(m)) {
        Lugar.PUEBLO, Lugar.ASEDIO, Lugar.ENCIERRO -> false
        Lugar.AUXILIO -> true
    }

    // ---------------------------------------------------------------- Cuentas de fechas

    internal fun mesDia(m: Momento): String = m.ficha.dia.substring(5)

    /**
     * Si ya pasó el día [fecha] («MM-DD») de la temporada [temp]: la misma cuenta que hace el cuento. Desde 2032 se repite
     * la temporada 5, pero lo que ya pasó no se deshace (el muro de piedra sigue entero) **[Diseño propio]**.
     */
    internal fun paso(m: Momento, temp: Int, fecha: String): Boolean =
        m.ficha.temporada > temp || (m.ficha.temporada == temp && (m.ficha.vuelta > 0 || mesDia(m) >= fecha))

    internal fun hoyEs(m: Momento, id: String): Boolean = m.ficha.especiales.any { it.dia.id == id }

    /** El día del año de [md] («MM-DD») en un año sin bisiesto. */
    private fun diaDelAnio(md: String): Int = LocalDate.parse("2027-${if (md == "02-29") "02-28" else md}").dayOfYear

    /** El valor en el día [md] de una curva dada por puntos, en línea recta entre uno y otro. */
    internal fun curva(md: String, puntos: List<Pair<String, Float>>): Float {
        val d = diaDelAnio(md); val p = puntos.map { diaDelAnio(it.first) to it.second }
        val i = p.indexOfLast { it.first <= d }.coerceAtLeast(0); val a = p[i]; val b = p.getOrNull(i + 1) ?: return a.second
        return a.second + (b.second - a.second) * ((d - a.first).toFloat() / (b.first - a.first).coerceAtLeast(1))
    }

    // ---------------------------------------------------------------- El muro, por fechas

    /** El muro del este por épocas (el arco `muro` sirve igual para tablas que para piedra: manda la fecha). */
    internal enum class Muro {
        /** Hasta `muro_este` (15 nov 2027): el lado este «nunca se ha terminado», con un carro volcado y alambre en el hueco. */
        HUECO,
        /** Cerrado: «una colcha de todo», con la tabla gris de la flecha. */
        TABLAS,
        /** El 2 de agosto de 2029: «los saqueadores prenden fuego al muro del lado este». */
        ARDE,
        /** Del 3 de agosto al 14 de octubre de 2029: «una fila de tablas negras y láminas torcidas por el fuego». */
        QUEMADO,
        /** Del 15 de octubre de 2029 al 24 de agosto de 2031: piedra del arroyo por tramos, «al hombro»; tablas viejas donde no. */
        PIEDRA,
        /** Desde `muro_listo` (25 ago 2031): «gris, a la altura de un hombre con los brazos arriba». */
        TERMINADO,
    }

    internal fun muro(m: Momento): Muro = when {
        paso(m, 5, "08-25") -> Muro.TERMINADO
        paso(m, 3, "10-15") -> Muro.PIEDRA
        paso(m, 3, "08-03") -> Muro.QUEMADO
        paso(m, 3, "08-02") -> Muro.ARDE
        paso(m, 1, "11-15") -> Muro.TABLAS
        else -> Muro.HUECO
    }

    /**
     * Cuánto del muro es ya de piedra, de 0 a 1: la piedra posible, `(muro − 0.344) / (1 − 0.344)`, mientras se levanta;
     * toda al terminarlo; nada antes. **La piedra empieza por el tramo quemado** [Diseño propio] ([MuroFrenteColonos]).
     */
    internal fun piedraHecha(m: Momento): Float = when (muro(m)) {
        Muro.HUECO, Muro.TABLAS, Muro.ARDE, Muro.QUEMADO -> 0f
        Muro.PIEDRA -> ((m.arco("muro") - 0.344f) / (1f - 0.344f)).coerceIn(0f, 1f)
        Muro.TERMINADO -> 1f
    }

    /** Si quedan huecos en lo quemado (mientras el arco no pasa de 0.5, con la piedra recién empezada). */
    internal fun huecosEnLoQuemado(m: Momento): Boolean = when (muro(m)) {
        Muro.QUEMADO -> true
        Muro.PIEDRA -> m.arco("muro") <= 0.5f
        Muro.HUECO, Muro.TABLAS, Muro.ARDE, Muro.TERMINADO -> false
    }

    // ---------------------------------------------------------------- La milpa

    /** Cómo está la milpa (el arco `maiz` y las fechas: la siembra y la cosecha tienen la misma clave, se separan con [hoyEs]). */
    internal enum class Maiz {
        /** Tierra negra desnuda (el invierno), o con la nieve encima. */
        TIERRA,
        /** Surcos recién abiertos: de la arada de primavera a los días de la siembra. */
        SURCOS,
        /** Brotes y matas bajas (el arco hasta 0.3). */
        BROTES,
        /** Las cañas altas, verdes, con su espiga cuando pasan de 0.75. */
        ALTO,
        /** Seco y doblado, esperando la cosecha (de fin de agosto al 14 de septiembre). */
        SECO,
        /** Los cinco días de la cosecha: la milpa a medio cortar, matas tumbadas y costales. */
        COSECHA,
        /** Rastrojo, del fin de la cosecha a que se ara (y se quema algún día de otoño). */
        RASTROJO,
        /** La milpa tumbada por el granizo de 2028, tres semanas. */
        TUMBADO,
    }

    internal fun maiz(m: Momento): Maiz {
        val a = m.arco("maiz"); val md = mesDia(m)
        return when {
            hoyEs(m, "cosecha") -> Maiz.COSECHA
            hoyEs(m, "siembra") -> Maiz.SURCOS
            granizada(m) -> Maiz.TUMBADO
            md >= "09-15" && md < "10-20" -> Maiz.RASTROJO
            a <= 0.001f -> if (md >= "04-20" && md < "05-12") Maiz.SURCOS else Maiz.TIERRA
            a < 0.3f -> Maiz.BROTES
            md >= "08-25" && md < "09-15" -> Maiz.SECO
            else -> Maiz.ALTO
        }
    }

    /** La granizada de 2028 (`granizo`, 8 jul): el maíz queda tumbado tres semanas, y después ralo hasta la cosecha. */
    internal fun granizada(m: Momento): Boolean = m.ficha.temporada == 2 && m.ficha.vuelta == 0 && mesDia(m) >= "07-08" && mesDia(m) < "07-29"
    internal fun ralo(m: Momento): Boolean = m.ficha.temporada == 2 && m.ficha.vuelta == 0 && mesDia(m) >= "07-08" && mesDia(m) < "09-15"

    /** La altura de las cañas, en metros: de los brotes a las cañas de 2.6 m (el arco va en línea recta; el maíz crece en S). */
    internal fun alturaDelMaiz(m: Momento): Float {
        val a = m.arco("maiz").coerceIn(0f, 1f)
        return when (maiz(m)) {
            Maiz.TIERRA, Maiz.SURCOS -> 0f
            Maiz.RASTROJO, Maiz.COSECHA -> 0.35f
            Maiz.BROTES -> 0.1f + 2.2f * a
            Maiz.ALTO, Maiz.SECO, Maiz.TUMBADO -> 0.4f + 2.2f * (a * a * (3f - 2f * a)).coerceIn(0f, 1f)
        }
    }

    /** Si hoy se quema el rastrojo (algún día de otoño, sin lluvia): humo bajo en la milpa **[Diseño propio]**. */
    internal fun quemaDeRastrojo(m: Momento): Boolean =
        maiz(m) == Maiz.RASTROJO && mesDia(m) >= "10-01" && m.ficha.clima != Clima.LLUVIA && m.azar("quema").real01() < 0.18f

    // ---------------------------------------------------------------- La torre del agua

    internal enum class Torre {
        /** Antes del 1 de agosto de 2028. */
        NADA,
        /** Del 1 de agosto al 24 de octubre de 2028: los cuatro postes y el tanque sin encalar, con su andamio. */
        A_MEDIO,
        /** Desde `torre_agua` (25 oct 2028): el tanque encalado, el tubo a los filtros y la bomba de viento. */
        TERMINADA,
    }

    internal fun torre(m: Momento): Torre = when {
        m.arco("torre") >= 0.999f -> Torre.TERMINADA
        paso(m, 2, "08-01") -> Torre.A_MEDIO
        else -> Torre.NADA
    }

    /** Cuánto ha subido la torre a medias, de 0 a 1. */
    internal fun obraDeLaTorre(m: Momento): Float = m.arco("torre").coerceIn(0f, 1f)

    // ---------------------------------------------------------------- Lo que queda desde su día

    /** El carro volcado y el alambre en el hueco del este, hasta que se cierra el muro. */
    internal fun carroVolcado(m: Momento): Boolean = muro(m) == Muro.HUECO

    /** La última tabla, gris, con una flecha pintada (desde `muro_este`; con la piedra, la tabla sigue en su tramo hasta que le toca). */
    internal fun tablaDeLaFlecha(m: Momento): Boolean = paso(m, 1, "11-15") && muro(m) != Muro.TERMINADO

    /** El carro, apartado junto a las trojes desde `muro_este`; fuera con la cuadrilla en el auxilio y los dos días de la chatarra. */
    internal fun carro(m: Momento): Boolean = paso(m, 1, "11-15") && lugar(m) != Lugar.AUXILIO && !hoyEs(m, "chatarra")

    /** La mula de Joaquín y Lidia, desde `forasteros` (28 abr 2028); se va con la cuadrilla en el auxilio. */
    internal fun mula(m: Momento): Boolean = paso(m, 2, "04-28") && lugar(m) != Lugar.AUXILIO && lugar(m) != Lugar.ENCIERRO

    /** La tabla de la lista de guardias, con rayas de carbón, junto al portón (desde `jefa_guardia`). */
    internal fun listaDeGuardias(m: Momento): Boolean = paso(m, 2, "05-20")

    /** El pozo de Joaquín «junto a la milpa», desde `jabon` (10 dic 2028). */
    internal fun pozo(m: Momento): Boolean = paso(m, 2, "12-10")

    /** El banco vacío y el sombrero de paja en su clavo, junto al portón, desde `esteban` (3 ago 2029). */
    internal fun bancoYSombrero(m: Momento): Boolean = paso(m, 3, "08-03")

    /** Dos vueltas de alambre en la puerta de la milpa, desde que Elías camina (28 mar 2030). */
    internal fun alambreEnLaMilpa(m: Momento): Boolean = paso(m, 4, "03-28")

    /** La casa de Gabino, al lado, vacía y con la puerta atada con alambre, desde `vuelve_molinos` (12 jul 2030). */
    internal fun casaDeGabinoVacia(m: Momento): Boolean = paso(m, 4, "07-12")

    /** Una casa nueva, de lámina clara, al fondo, desde `llegan_nuevos` (5 abr 2031) **[Deducción]**. */
    internal fun casaNueva(m: Momento): Boolean = paso(m, 5, "04-05")

    /** La carretilla de una rueda y el montón de piedra del arroyo, mientras se levanta el muro de piedra. */
    internal fun carretilla(m: Momento): Boolean = muro(m) == Muro.PIEDRA

    // ---------------------------------------------------------------- La nieve en el suelo

    /**
     * La nieve en el suelo del pueblo, de 0 a 1 **[Aproximación]**, que no tiene arco: sigue al clima de hoy y de los cuatro
     * días de antes y al mes (la nieve dura más en pleno invierno y se va pronto en marzo y en noviembre; la lluvia la
     * funde). Con la clave `nieve` (`jauria`, `abren_camino`) hay nieve aunque el día salga nublado, y en el encierro el
     * pueblo sigue enterrado aunque esté despejado.
     */
    internal fun nieveEnElSuelo(m: Momento): Float {
        if (lugar(m) == Lugar.ENCIERRO) return 1f
        val dura = curva(mesDia(m), DURA)
        var n = if (m.ficha.clima == Clima.NIEVE) 0.75f else 0f
        if (dura > 0f) for (k in 1..4) {
            val antes = climaDeAntes(m, k) ?: continue
            if (antes == Clima.NIEVE) n = maxOf(n, dura * (1.05f - 0.2f * k))
        }
        if (m.con("nieve")) n = maxOf(n, 0.85f)
        if (hoyEs(m, "abren_camino")) n = 1f
        return when (m.ficha.clima) {
            Clima.LLUVIA, Clima.TORMENTA -> n * 0.45f
            Clima.DESPEJADO -> if (dura < 0.6f) n * 0.75f else n
            else -> n
        }.coerceIn(0f, 1f)
    }

    /** Cuánto dura la nieve caída según el mes (de 0, nada, a 1, todo el invierno). */
    private val DURA = listOf("01-01" to 1f, "02-15" to 1f, "03-20" to 0.35f, "04-15" to 0f, "10-25" to 0f, "11-20" to 0.5f, "12-10" to 1f, "12-31" to 1f)

    /** El clima de hace [k] días (de la ficha del calendario, que se recuerda). */
    private fun climaDeAntes(m: Momento, k: Int): Clima? =
        FichaDelDia.de(LocalDate.parse(m.ficha.dia).minusDays(k.toLong()).toString(), m.ficha.vida)?.clima

    // ---------------------------------------------------------------- Los días del cuento

    /** Lo que un día del cuento deja a la vista (todo **[Diseño propio]** a partir de lo que dice el cuento ese día). */
    internal enum class Senal {
        LUZ_TODA_LA_NOCHE, RADIO_EN_LA_PLAZA, COSTALES_EN_LA_ORILLA, RADIO_ABIERTA, TABLAS_NUEVAS, CUBETAS_EN_FILA, SILLAS_EN_CORRO,
        PORTON_ABIERTO, CANASTAS_DE_ELOTES, COSTALES_DE_MAIZ, TROJES_ABIERTAS, FAROLES_EN_EL_MURO, RENDIJAS_TAPADAS, MONTON_CON_SILLON,
        HUELLAS_Y_ESTACAS, CAJA_EN_EL_ESCALON, EMBUDO, PUERTA_CON_TRANCA, SACO_DE_SAL, REVISTA_EN_EL_ESCALON, TABLA_RECIEN_CLAVADA,
        HUMO_EN_LA_CARRETERA, FARDOS_EN_EL_PORTON, LISTA_NUEVA, GRANIZO_EN_EL_SUELO, DOS_TAZAS, TRAPO_EN_EL_TANQUE, OLLA_DE_JABON,
        MANTA_EN_LA_CASA_AZUL, TRES_HUMOS_EN_LA_LOMA, CADENAS, MURO_ARDIENDO, BANCO_Y_SOMBRERO, CARROS_EN_EL_PORTON,
        CARRETILLA_Y_PIEDRAS, PASILLOS, CAMINO_AL_ARROYO, TRAPO_NEGRO, ALAMBRE_EN_LA_PUERTA, PUERTA_DE_GABINO_ATADA, FAROL_DE_NORA,
        CARROS_DE_LOS_NUEVOS, ULTIMA_PIEDRA, MANTAS_DE_COLORES,
    }

    /** Los días del cuento y la señal que deja cada uno (los lee la prueba). */
    internal val SENAL_DE = mapOf(
        "anio_nuevo" to Senal.LUZ_TODA_LA_NOCHE, "filtros" to Senal.COSTALES_EN_LA_ORILLA, "llamada" to Senal.RADIO_ABIERTA,
        "fundacion" to Senal.TABLAS_NUEVAS, "siembra" to Senal.CUBETAS_EN_FILA, "canciones" to Senal.SILLAS_EN_CORRO,
        "chatarra" to Senal.PORTON_ABIERTO, "elotes" to Senal.CANASTAS_DE_ELOTES, "cosecha" to Senal.COSTALES_DE_MAIZ,
        "trojes" to Senal.TROJES_ABIERTAS, "nombres" to Senal.FAROLES_EN_EL_MURO, "invierno" to Senal.RENDIJAS_TAPADAS,
        "noche_larga" to Senal.MONTON_CON_SILLON, "jauria" to Senal.HUELLAS_Y_ESTACAS, "cereal" to Senal.CAJA_EN_EL_ESCALON,
        "tornado" to Senal.EMBUDO, "sale_piedra" to Senal.PUERTA_CON_TRANCA, "vuelve_piedra" to Senal.SACO_DE_SAL,
        "nora_lee" to Senal.REVISTA_EN_EL_ESCALON, "muro_este" to Senal.TABLA_RECIEN_CLAVADA, "humo_lejos" to Senal.HUMO_EN_LA_CARRETERA,
        "forasteros" to Senal.FARDOS_EN_EL_PORTON, "jefa_guardia" to Senal.LISTA_NUEVA, "granizo" to Senal.GRANIZO_EN_EL_SUELO,
        "espera" to Senal.DOS_TAZAS, "torre_agua" to Senal.TRAPO_EN_EL_TANQUE, "jabon" to Senal.OLLA_DE_JABON,
        "nace_elias" to Senal.MANTA_EN_LA_CASA_AZUL, "extranos" to Senal.TRES_HUMOS_EN_LA_LOMA, "asedio" to Senal.CADENAS,
        "muro_arde" to Senal.MURO_ARDIENDO, "esteban" to Senal.BANCO_Y_SOMBRERO, "fin_asedio" to Senal.CARROS_EN_EL_PORTON,
        "piedra" to Senal.CARRETILLA_Y_PIEDRAS, "ventisca" to Senal.PASILLOS, "abren_camino" to Senal.CAMINO_AL_ARROYO,
        "muere_madre" to Senal.TRAPO_NEGRO, "elias_camina" to Senal.ALAMBRE_EN_LA_PUERTA, "molinos" to Senal.RADIO_ABIERTA,
        "sale_molinos" to Senal.PUERTA_CON_TRANCA, "vuelve_molinos" to Senal.PUERTA_DE_GABINO_ATADA, "nora_guardia" to Senal.FAROL_DE_NORA,
        "llegan_nuevos" to Senal.CARROS_DE_LOS_NUEVOS, "sale_semillas" to Senal.PUERTA_CON_TRANCA, "conoce_celia" to Senal.RADIO_ABIERTA,
        "vuelve_semillas" to Senal.RADIO_EN_LA_PLAZA, "muro_listo" to Senal.ULTIMA_PIEDRA, "nora_radio" to Senal.RADIO_ABIERTA,
        "gabino_visita" to Senal.FARDOS_EN_EL_PORTON,
    )

    /**
     * Las señales de hoy. Cada día del cuento que deja algo a la vista tiene la suya (lo vigila `EscenaColonosPrueba`); la
     * escena las lee para pintarlas y no las decide en otra parte. Algunas siguen los días que dura lo suyo (las cadenas del
     * asedio, los pasillos del encierro, la carretilla de la piedra, el banco y el sombrero).
     */
    internal fun senales(m: Momento): Set<Senal> = buildSet {
        for ((id, s) in SENAL_DE) if (hoyEs(m, id)) add(s)
        if (hoyEs(m, "anio_nuevo")) add(Senal.RADIO_EN_LA_PLAZA)
        if (hoyEs(m, "fundacion")) add(Senal.MANTAS_DE_COLORES)
        if (m.con("fiesta")) add(Senal.MANTAS_DE_COLORES)
        if (m.con("luto")) add(Senal.TRAPO_NEGRO)
        if (lugar(m) == Lugar.ASEDIO) add(Senal.CADENAS)
        if (lugar(m) == Lugar.ENCIERRO) add(Senal.PASILLOS)
        if (lugar(m) == Lugar.AUXILIO) add(Senal.PUERTA_CON_TRANCA)
        if (carretilla(m)) add(Senal.CARRETILLA_Y_PIEDRAS)
        if (bancoYSombrero(m)) add(Senal.BANCO_Y_SOMBRERO)
        if (alambreEnLaMilpa(m)) add(Senal.ALAMBRE_EN_LA_PUERTA)
        if (casaDeGabinoVacia(m)) add(Senal.PUERTA_DE_GABINO_ATADA)
        if (hoyEs(m, "fin_asedio")) add(Senal.PORTON_ABIERTO)
    }

    // ---------------------------------------------------------------- La luz

    private fun Luces.con(ambiente: Color, bruma: Color, medio: Color = this.medio, bajo: Color = this.bajo, alto: Color = this.alto, brumaFuerza: Float = this.brumaFuerza) = Luces(
        alto = alto, medio = medio, bajo = bajo, ambiente = ambiente, bruma = bruma, brumaFuerza = brumaFuerza,
        solX = solX, solAltura = solAltura, solColor = solColor, solFuerza = solFuerza, lunaX = lunaX, lunaAltura = lunaAltura,
        estrellas = estrellas, noche = noche, nublado = nublado, eclipse = 0f,
    )

    /**
     * La luz de fuera. El aire del llano: el cielo de día, «de un azul tan grande que marea», más hondo arriba; la bruma de
     * la raya, parda y caliente en verano; con polvo, «todo del mismo color»; con nieve y en el encierro, la claridad fría
     * de la nieve que de noche deja ver el pueblo. En el asedio, el aire sucio del humo de fuera.
     */
    internal fun luces(m: Momento): Luces {
        val l = m.luces(); val dia = (1f - l.noche).coerceIn(0f, 1f); val n = l.noche * (1f - 0.3f * l.nublado)
        val k = nieveEnElSuelo(m)
        val despejado = (1f - l.nublado / 0.4f).coerceIn(0f, 1f)
        val polvo = if (m.ficha.clima == Clima.POLVO) 1f else 0f
        val asedio = if (lugar(m) == Lugar.ASEDIO) 1f else 0f
        val ambiente = lerp(lerp(l.ambiente, Color(0xFFF0F0F2), 0.16f * dia * k), Color(0xFF96A0D4), (0.38f + 0.18f * k) * n)
        val bruma = lerp(lerp(l.bruma, lerp(Color(0xFFD9C9A8), Color(0xFFE2E6EC), k), 0.3f * dia), Color(0xFF545E98), 0.5f * n)
        // El crepúsculo del llano, menos violeta: la franja de la raya se va a un gris tibio, sin rosa.
        val crepusculo = (1f - kotlin.math.abs(l.noche - 0.65f) / 0.45f).coerceIn(0f, 1f) * (1f - l.nublado)
        fun tibio(c: Color, cuanto: Float): Color {
            val g = 0.3f * c.red + 0.59f * c.green + 0.11f * c.blue
            return lerp(c, Color((g * 1.05f).coerceAtMost(1f), g, (g * 0.94f).coerceAtMost(1f)), cuanto)
        }
        val bajo = tibio(lerp(lerp(l.bajo, Color(0xFFF0E6D2), 0.16f * dia * despejado), Color(0xFFD2B07C), 0.5f * polvo), 0.85f * crepusculo)
        val medio0 = tibio(l.medio, 0.55f * crepusculo)
        return l.con(
            ambiente = lerp(ambiente, Color(0xFFD8B888), 0.35f * polvo * dia),
            bruma = lerp(lerp(bruma, Color(0xFFC09A6A), 0.5f * polvo), Color(0xFF8C8478), 0.3f * asedio * dia),
            alto = lerp(lerp(l.alto, Color(0xFF3F74B8), 0.22f * dia * despejado), Color(0xFFB89468), 0.55f * polvo),
            medio = lerp(lerp(medio0, Color(0xFFD4DCE6), 0.12f * dia * k), Color(0xFFC6A472), 0.5f * polvo),
            bajo = bajo,
            brumaFuerza = (l.brumaFuerza + 0.25f * polvo + 0.15f * asedio).coerceAtMost(1f),
        )
    }

    // ---------------------------------------------------------------- El cuadro

    /**
     * El cuadro por planos, de lo lejano a lo cercano (ronda de exteriores, la recomposición): el cielo con sus cúmulos y el llano en tres
     * capas ([FondoColonos]); el muro de frente ([MuroFrenteColonos]); la plaza con su capa de
     * sombras y la lumbre de la fogata ([ClaroColonos]); los edificios y la torre ([EdificiosColonos]); la milpa; los
     * animales ([BestiasColonos]); el patio y la casa de Ruth ([DelanteColonos]); el tiempo y el grano. Desde dónde se
     * mira: [CamaraColonos].
     */
    override fun DrawScope.quieta(m: Momento) {
        val v = MiradaColonos(m)
        with(FondoColonos) { cielo(v); llano(v) }
        with(SenalesColonos) { delLlano(v) }
        with(MuroFrenteColonos) { muro(v) }
        with(SenalesColonos) { enElMuro(v) }
        with(ClaroColonos) { plaza(v); sombras(v); lumbre(v) }
        with(SenalesColonos) { alPieDelMuro(v) }
        with(EdificiosColonos) { edificios(v) }
        with(SenalesPlazaColonos) { enLaPlaza(v) }
        with(ClaroColonos) { milpa(v) }
        with(SenalesPlazaColonos) { puertaDeLaMilpa(v) }
        with(BestiasColonos) { bestias(v) }
        with(DelanteColonos) { delante(v) }
        if (v.clima == Clima.NIEVE) drawRect(Brush.verticalGradient(0f to Color.Transparent, 0.35f to v.l.tono(Color(0xFFE8ECF0)).copy(alpha = 0.22f), 1f to Color.Transparent, startY = 0f, endY = 230f), Offset.Zero, Size(ANCHO, 230f))
        else tiempoQuieto(v.l, v.clima, CamaraColonos.H, m.semilla("tiempo"))
        grano(Azar(Semilla.de("colonos", "grano")), 0.6f + 0.4f * v.r.dia)
    }

    override fun seMueve(m: Momento): Boolean = true                             // la fogata, el humo y el tiempo no paran

    override fun DrawScope.viva(m: Momento, reloj: Float) {
        val v = MiradaColonos(m, ligera = true)
        with(ClaroColonos) { fogataViva(v, reloj) }
        with(EdificiosColonos) { humos(v, reloj) }
        tiempoVivo(v.l, v.clima, reloj, CamaraColonos.H, m.semilla("tiempo"))
    }

    // ---------------------------------------------------------------- El gato

    /** El suelo del gato: la tierra pisada del patio de Ruth, delante de la punta del escalón y hasta la leña. */
    const val PISO_GATO = 272f
    const val GATO_DESDE = 146f
    const val GATO_HASTA = 266f

    /**
     * La luz del gato donde pisa, pareja ([CuadroLab.luzPareja], como en Tierras Antiguas): el matiz del cuadro en su
     * sitio, más frío en la sombra de la casa de Ruth ([CamaraColonos.sombraDeLaCasa], la misma que oscurece el patio); le
     * da de lado el sol o la luna y, de noche, la bombilla de la plaza, lejos, solo un filo cálido. **La fogata** le llega según lo lejos que esté de ella ([lumbreDeLaFogata]): del lado del fuego, el filo
     * cálido y más contraste y, ya dentro de su luz, su calor en el pelo; y, lejos de toda lumbre, **el azul de la noche**
     * (no el pardo gris) **[Diseño propio]**.
     */
    override fun luzDelGato(m: Momento, en: Offset): LuzGato {
        val l = luces(m); val sol = CamaraColonos.sol(l); val r = sol.rayo
        val pisa = CamaraColonos.enElPatio(en)
        // En la sombra de la casa si le tapa el lomo (un palmo de alto); sin sol, la luz es pareja.
        val tarde = !sol.luna && sol.dir.z < -0.05f && sol.fuerza > 0.01f
        val k = if (tarde && CamaraColonos.sombraDeLaCasa(pisa.x, pisa.z, sol) > 0.2f) 1f else 0f
        val blanco = l.tono(Color.White); val frio = lerp(r.color, Color.White, 0.16f)
        val aqui = lerp(blanco, Color(blanco.red * frio.red, blanco.green * frio.green, blanco.blue * frio.blue), 0.8f * k)
        val astro = (r.fuerza * (1f - k) / 0.6f).coerceIn(0f, 1f)
        val bombilla = if (HorasColonos.Bombilla.PLAZA in HorasColonos.bombillas(m)) 0.35f * l.noche else 0f
        val lumbre = lumbreDeLaFogata(m, en, l.noche)
        val calida = bombilla + lumbre; val dela = (calida / (calida + 0.4f * astro + 0.01f)).coerceIn(0f, 0.6f)
        val tibio = lerp(ColorColonos.BOMBILLA, ColorColonos.LUMBRE, (lumbre / (calida + 0.001f)).coerceIn(0f, 1f))
        val filo = lerp(lerp(Color(0xFFFFF0D8), ColorColonos.LUNA, l.noche), tibio, dela)
        val lat = if (lumbre > 0.5f * maxOf(astro, bombilla)) (if (CamaraColonos.s(ClaroColonos.FOGATA.x, ClaroColonos.FOGATA.y).x >= en.x) 1f else -1f) else r.lat
        val pareja = CuadroLab.luzPareja(aqui, l.noche, filo, lat, maxOf(astro, bombilla, lumbre), lerp(r.color, ColorColonos.NEGRA, 0.2f))
        val w = (lumbre / 0.45f).coerceIn(0f, 1f); val azul = 0.65f * l.noche * (1f - w)
        if (azul < 0.02f && w < 0.02f) return pareja
        val q = pareja.rayo
        val rayo = Rayo(q.dia, q.lat, q.cot, q.tan, q.ax, q.ay, q.fuerza, q.color, (q.contraste + 0.15f * w).coerceAtMost(1f))
        val calor = lerp(Color.White, ColorColonos.LUMBRE, 0.6f)
        return LuzGato(rayo, pareja.noche, lerp(pareja.brillo, lerp(ColorColonos.LUMBRE, Color.White, 0.4f), w)) { c ->
            pareja.tono(c).let { t ->
                // El azul de la noche, con la misma luz (sin oscurecerlo): el pelo pierde el pardo y se va al azul de la luna.
                val y = 0.3f * t.red + 0.59f * t.green + 0.11f * t.blue
                lerp(t, Color(minOf(1f, y * 0.8f), minOf(1f, y * 0.98f), minOf(1f, y * 1.25f), t.alpha), azul)
            }.let { t -> lerp(t, Color(minOf(1f, t.red * 1.18f), t.green * calor.green * 1.06f, t.blue * calor.blue, t.alpha), 0.3f * ((w - 0.4f) / 0.6f).coerceIn(0f, 1f)) }
        }
    }

    /**
     * Cuánto le llega al gato en [en] la lumbre de la fogata, de 0 a 1: la misma que llega a lo que está a esa distancia
     * del fuego ([MiradaColonos.lumbreEn]: toda hasta los 2 m y nada a los 9), con su fuerza ([HorasColonos.fogata]:
     * grande, llamas, brasas) y por lo oscuro de la noche. El patio de Ruth queda a unos siete metros: al gato le llega un
     * filo, no el charco de la plaza **[Diseño propio]**.
     */
    private fun lumbreDeLaFogata(m: Momento, en: Offset, noche: Float): Float {
        val fuerza = when (HorasColonos.fogata(m)) { HorasColonos.Fogata.GRANDE -> 1f; HorasColonos.Fogata.LLAMAS -> 0.75f; HorasColonos.Fogata.BRASAS -> 0.55f; else -> 0f }
        if (fuerza <= 0f || noche <= 0.05f) return 0f
        val w = CamaraColonos.enElPatio(en)
        val d = kotlin.math.hypot(w.x - ClaroColonos.FOGATA.x, w.z - ClaroColonos.FOGATA.y)
        return fuerza * noche * (1f - ((d - 2f) / 7f).coerceIn(0f, 1f))
    }

    /** Lo plantado en el suelo del gato: el saco de sal o la caja del día, delante del escalón. */
    override fun estorbos(m: Momento): List<Float> = buildList {
        val s = senales(m)
        if (Senal.SACO_DE_SAL in s || Senal.CAJA_EN_EL_ESCALON in s) add(CasaColonos.BULTO_DEL_DIA.x)
    }

    override fun anclas(m: Momento): List<Ancla> = buildList {
        add(Ancla(TipoAncla.SUELO, GATO_DESDE, PISO_GATO, hasta = GATO_HASTA))
        add(Ancla(TipoAncla.MIRADOR, CasaColonos.ESCALON_ALTO.x, CasaColonos.ESCALON_ALTO.y))   // en la punta del escalón
        // El objeto del día: el chico, sobre el escalón; el grande, recostado en el poste del alero.
        add(Ancla(TipoAncla.OBJETO, if (ObjetosColonos.esGrande(m)) CasaColonos.APOYO_GRANDE.x else CasaColonos.SOPORTE_CHICO.x, PISO_GATO))
        add(Ancla(TipoAncla.ABRIGO, CasaColonos.ABRIGO.x, CasaColonos.ABRIGO.y))               // al pie del escalón, junto al bidón
    }
}
