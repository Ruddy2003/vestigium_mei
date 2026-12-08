package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.data.OtrasVidas
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Luces
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Rayo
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
 * Galia: el mundo de Segomaros, aprendiz de druida arverno en Gergovia (54–50 a. C.; tanda S21). **Un solo cuadro**:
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
 * Lo que cuenta el calendario va en esos mismos planos: los arcos por fechas (el trigo, las granjas quemadas, los
 * campamentos de César, la muralla y los carros), las señales de los días del cuento ([senales]) y los estados
 * provisionales («Gergovia sin él», [provisional]); el objeto del día, en [ObjetosGalia], y lo de los días del cuento que
 * va en el claro, en [CosasGalia].
 */
internal object EscenaGalia : EscenaVida {
    override val vidas = listOf("aprendiz_druida")
    /**
     * La franja del fondo del teléfono ([franjaFondo]), en el centro (en un teléfono de 1080 × 2400, de x 126 a 254): la
     * puerta de la meseta con su hoguera de guardia, el monte del hito, el prado con las vacas (y el carro, cuando lo
     * hay) y, abajo, la losa con el objeto y la poza del manantial. El roble y la cabaña, que son el marco, quedan fuera.
     */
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

    // ---------------------------------------------------------------- Lo que cuenta el calendario

    /** Si hoy es el día especial [id] del calendario. */
    internal fun hoyEs(m: Momento, id: String): Boolean = m.ficha.especiales.any { it.dia.id == id }

    /** De noche (las lumbres de fiesta, las antorchas, los fuegos sembrados). */
    internal fun deNoche(m: Momento): Boolean = m.hora >= 18.67 || m.hora < 5.0

    /**
     * Lo que deja a la vista cada día del cuento (sin personas: con cosas). `socorro`, `batalla` y `entrega` caen fuera de
     * Gergovia (el cuadro es provisional) y `camino` ya no tiene montura que quitar: no dejan nada.
     */
    internal enum class Senal {
        /** `muerdago`: al pie del roble, el manto blanco con el manojo de muérdago y la hoz pequeña y dorada. */
        MANTO_Y_HOZ,
        /** `muerdago_lejos`: el manto blanco lejos, al pie de otro roble del robledal. */
        MANTO_LEJOS,
        /** `lobos`: las huellas que salen del bosque por la nieve del claro. */
        HUELLAS,
        /** `cosecha` de primavera: las parcelas recién aradas y un carro con grano en el prado. */
        SIEMBRA,
        /** `cosecha` de julio: gavillas en filas y la llanura de un amarillo sucio. */
        SIEGA,
        /** `tormenta`: el roble viejo que arde en el bosque de la otra ladera y, al final, el cielo rojo y amarillo. */
        ROBLE_ARDE,
        /** `samonios`: las hogueras de lo alto y los fuegos sembrados por la llanura y los montes. */
        FUEGOS_SEMBRADOS,
        /** `luto`: la cabaña sin humo y con la puerta cerrada; sin hoguera de guardia. */
        CABANA_CERRADA,
        /** `grito`: las antorchas que corren de noche por los caminos de la llanura. */
        ANTORCHAS,
        /** `rey`: los estandartes en la muralla y las hogueras. */
        ESTANDARTES,
        /** `humo` (en Gergovia): las granjas que arden lejos, con su columna de humo. */
        GRANJAS_ARDEN,
        /** `victoria`: hogueras de fiesta en la meseta. */
        HOGUERAS_DE_FIESTA,
        /** Arco `romanos`: los campamentos de César en la llanura. */
        CAMPAMENTOS,
    }

    /** La señal de cada clave de escena (las que tienen dos días distintos se separan por el día especial). */
    internal val SENAL_DE: Map<String, Senal> = mapOf(
        "muerdago" to Senal.MANTO_Y_HOZ, "muerdago_lejos" to Senal.MANTO_LEJOS, "lobos" to Senal.HUELLAS, "siembra" to Senal.SIEMBRA,
        "siega" to Senal.SIEGA, "siega_seca" to Senal.SIEGA, "tormenta" to Senal.ROBLE_ARDE, "samonios" to Senal.FUEGOS_SEMBRADOS,
        "samonios_52" to Senal.FUEGOS_SEMBRADOS, "acon" to Senal.CABANA_CERRADA, "avarico_cae" to Senal.CABANA_CERRADA,
        "uxellodunum_cae" to Senal.CABANA_CERRADA, "grito" to Senal.ANTORCHAS, "rey" to Senal.ESTANDARTES, "cevenas" to Senal.GRANJAS_ARDEN,
        "victoria" to Senal.HOGUERAS_DE_FIESTA, "cesar_gergovia" to Senal.CAMPAMENTOS,
    )

    /** Las señales de hoy, de la ficha: las claves de escena, los días especiales y el arco `romanos`. */
    internal fun senales(m: Momento): Set<Senal> = buildSet {
        if (m.con("muerdago")) add(if (hoyEs(m, "muerdago_lejos")) Senal.MANTO_LEJOS else Senal.MANTO_Y_HOZ)
        if (hoyEs(m, "lobos")) add(Senal.HUELLAS)
        if (m.con("cosecha")) add(if (hoyEs(m, "siembra")) Senal.SIEMBRA else Senal.SIEGA)
        if (m.con("tormenta")) add(Senal.ROBLE_ARDE)
        if (m.con("samonios")) add(Senal.FUEGOS_SEMBRADOS)
        if (m.con("luto")) add(Senal.CABANA_CERRADA)
        if (m.con("grito")) add(Senal.ANTORCHAS)
        if (m.con("rey")) add(Senal.ESTANDARTES)
        if (m.con("humo") && lugar(m) == Lugar.GERGOVIA) add(Senal.GRANJAS_ARDEN)
        if (m.con("victoria")) add(Senal.HOGUERAS_DE_FIESTA)
        if (m.arco("romanos") >= 0.5f) add(Senal.CAMPAMENTOS)
    }

    /**
     * La mata de muérdago del roble, con el corte: desde el día del muérdago de este año (el de la temporada) hasta el 31 de
     * marzo **[Diseño propio]**. En 2029 no se corta (la luna cae el día del grito) y en 2030 se corta en otro roble.
     */
    internal fun muerdagoCortado(m: Momento): Boolean {
        val dia = when (m.ficha.temporada) { 1 -> "01-16"; 2 -> "02-04"; 5 -> "01-31"; else -> return false }
        val md = mesDia(m)
        return md >= dia && md <= "03-31"
    }

    /** Cuánto de la muralla nueva está hecho, de 0 (el tramo bajo, con su terraplén) a 1 (entera), por el arco `muralla`. */
    internal fun obraDeLaMuralla(m: Momento): Float = ((m.arco("muralla") - 0.6f) / 0.4f).coerceIn(0f, 1f)

    /** Los estandartes del día del rey. */
    internal fun estandartes(m: Momento): Boolean = Senal.ESTANDARTES in senales(m)

    /** Si hay hoguera de guardia en la puerta (de noche, todos los días menos el de luto). */
    internal fun guardia(m: Momento): Boolean = Senal.CABANA_CERRADA !in senales(m)

    /** Si la cabaña tiene la puerta cerrada y no echa humo (el día de luto). */
    internal fun cabanaCerrada(m: Momento): Boolean = Senal.CABANA_CERRADA in senales(m)

    /** Cuántas hogueras grandes arden en lo alto de la meseta: dos el día del rey, tres de fiesta y tres las noches de Samonios. */
    internal fun hoguerasEnLaMeseta(m: Momento): Int {
        val s = senales(m)
        return when {
            Senal.HOGUERAS_DE_FIESTA in s -> 3
            Senal.FUEGOS_SEMBRADOS in s && deNoche(m) -> 3
            Senal.ESTANDARTES in s -> 2
            else -> 0
        }
    }

    /** Los campamentos de César en la llanura (arco `romanos`). */
    internal fun campamentos(m: Momento): Boolean = Senal.CAMPAMENTOS in senales(m)

    /** La siega: gavillas en filas y la llanura de un amarillo sucio. */
    internal fun siega(m: Momento): Boolean = Senal.SIEGA in senales(m)

    /** La siembra: las parcelas recién aradas y el carro con grano en el prado. */
    internal fun siembra(m: Momento): Boolean = Senal.SIEMBRA in senales(m)

    /** El roble viejo que arde en la otra ladera: desde la tormenta de la tarde (14:00) del día de la tormenta. */
    internal fun rayoEnElRobledal(m: Momento): Boolean = Senal.ROBLE_ARDE in senales(m) && m.hora >= 14.0

    /** Después de la tormenta, «el cielo se limpia de golpe, rojo y amarillo»: al atardecer de ese día. */
    internal fun cieloLimpio(m: Momento): Boolean = Senal.ROBLE_ARDE in senales(m) && m.hora >= 19.0 && m.hora < 21.67

    /** Los fuegos sembrados de Samonios, de noche. */
    internal fun fuegosSembrados(m: Momento): Boolean = Senal.FUEGOS_SEMBRADOS in senales(m) && deNoche(m)

    /** Las antorchas del grito, de noche. */
    internal fun antorchas(m: Momento): Boolean = Senal.ANTORCHAS in senales(m) && deNoche(m)

    /** Cómo está una granja de la llanura. */
    internal enum class Granja { SANA, ARDE, QUEMADA, NUEVA }

    /**
     * Cómo está la granja [i] (0, la más cercana) por el arco `danos`: desde 0.25, una, dos o tres negras y sin techo (la
     * cercana la primera, la lejana la última en quemarse y la primera en rehacerse); por debajo, con el techo nuevo,
     * más claro. Arden el día que se queman: las dos primeras el 24 feb 2029 (`humo`), la tercera el día que llegan los
     * romanos (5 may 2029).
     */
    internal fun granja(m: Momento, i: Int): Granja {
        val d = m.arco("danos")
        if (d <= 0.001f) return Granja.SANA
        val quemadas = when { d >= 0.55f -> 3; d >= 0.4f -> 2; d >= 0.25f -> 1; else -> 0 }
        // La lejana no se quema hasta que llegan los romanos: antes, sana.
        if (i >= quemadas) return if (i == 2 && m.ficha.temporada == 3 && mesDia(m) < "05-05") Granja.SANA else Granja.NUEVA
        val arde = (Senal.GRANJAS_ARDEN in senales(m) && i < 2) || (hoyEs(m, "cesar_gergovia") && i == 2)
        return if (arde) Granja.ARDE else Granja.QUEMADA
    }

    /** Cuántos carros de los mercaderes, con sus ánforas, hay en el arranque del camino: ninguno, uno desde 0.3, dos desde 0.55. */
    internal fun carros(m: Momento): Int {
        val c = m.arco("comercio")
        return when { c >= 0.55f -> 2; c >= 0.3f -> 1; else -> 0 }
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

    /** La nieve en el suelo, de 0 a 1 **[Aproximación]** (solo el día que nieva). */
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

    /** La claridad lechosa de un día de nieve sobre lo lejano: sube hacia el horizonte y se desvanece antes del claro. */
    private fun DrawScope.veloDeNieve(v: VistaGalia) {
        val leche = v.l.tono(Color(0xFFE8EDF2))
        drawRect(Brush.verticalGradient(0f to Color.Transparent, 0.55f to leche.copy(alpha = 0.3f), 1f to Color.Transparent, startY = 0f, endY = 212f), Offset.Zero, Size(ANCHO, 212f))
    }

    /**
     * El cuadro por planos, de lo lejano a lo cercano: el cielo, los montes y la llanura ([LejosGalia]) con lo que el cuento
     * pone en ella ([LlanoGalia]) y la niebla que la llena; la meseta ([MesetaGalia], [MurallaGalia]) y las lenguas de
     * niebla de su pie; el robledal con el prado, los carros y su sombra de la tarde ([RobledalGalia]); el claro
     * ([ClaroGalia]) con su capa de sombras; los animales ([BestiasGalia]); la cabaña ([CabanaGalia]); las cosas de los
     * días del cuento ([CosasGalia]); el roble del marco ([RobleGalia]); el tiempo y el grano.
     */
    override fun DrawScope.quieta(m: Momento) {
        val v = VistaGalia(m)
        with(LejosGalia) { cielo(v); montes(v); llanura(v) }
        with(LlanoGalia) { senales(v) }
        with(NieblaGalia) { velo(v, NieblaGalia.Plano.LLANURA) }
        with(MesetaGalia) { meseta(v) }
        with(RobledalGalia) { robledal(v) }
        with(NieblaGalia) { velo(v, NieblaGalia.Plano.ROBLEDAL) }
        // El tiempo borra lo lejano y lo de en medio; lo cercano (el claro, la cabaña, la yegua y el roble) queda nítido.
        when (v.clima) {
            Clima.NIEBLA -> Unit                                                 // la pone NieblaGalia, por capas
            Clima.NIEVE -> veloDeNieve(v)
            Clima.DESPEJADO, Clima.NUBES, Clima.LLUVIA, Clima.TORMENTA, Clima.VIENTO, Clima.POLVO, Clima.SIN_CLIMA ->
                tiempoQuieto(v.l, v.clima, CamaraGalia.H, m.semilla("tiempo"))
        }
        with(ClaroGalia) { suelo(v); manantial(v) }
        with(CosasGalia) { enElSuelo(v) }
        with(ClaroGalia) { sombras(v); helechos(v) }
        with(BestiasGalia) { vacas(v); montura(v) }
        with(CabanaGalia) { cabana(v) }
        with(ClaroGalia) { lumbre(v) }
        with(ObjetosGalia) { delClaro(v) }
        with(CosasGalia) { manto(v) }
        with(RobleGalia) { roble(v) }
        with(ObjetosGalia) { alRoble(v) }
        with(ClaroGalia) { mojado(v) }
        grano(Azar(Semilla.de("galia", "grano")), 0.6f + 0.4f * v.r.dia)
    }

    override fun seMueve(m: Momento): Boolean = true                             // los humos no paran nunca

    override fun DrawScope.viva(m: Momento, reloj: Float) {
        val v = VistaGalia(m, ligera = true)
        with(MesetaGalia) { humos(v, reloj) }
        with(LejosGalia) { humosDeLasGranjas(v, reloj) }
        with(LlanoGalia) { humos(v, reloj) }
        with(CabanaGalia) { humea(v, reloj) }
        tiempoVivo(v.l, v.clima, reloj, CamaraGalia.H, m.semilla("tiempo"))
    }

    // ---------------------------------------------------------------- El gato y los apoyos

    /** El suelo del gato: la tierra del claro, entre las raíces del roble y la losa. */
    const val PISO_GATO = 268f
    const val GATO_DESDE = 46f
    const val GATO_HASTA = 156f

    /** Donde va el objeto chico: encima de la losa del manantial. */
    val SOPORTE_CHICO = Offset(177f, 255f)
    /** Donde se apoya el objeto grande: contra el tronco del roble, entre las raíces. */
    val APOYO_GRANDE = Offset(40f, 272f)
    /** Donde se apoya un objeto grande en la cabaña: contra su pared, a la izquierda de la puerta. */
    val APOYO_CABANA = Offset(306f, 230f)
    /** Donde se guarece el gato: bajo el alero de la cabaña, junto a la puerta. */
    val ABRIGO = Offset(304f, 231f)
    /** Donde se sube a mirar: la piedra grande de atrás de la poza, la del musgo (pisa en su lomo). */
    val MIRADOR = Offset(207f, 230f)
    /** El manto del día del muérdago, al pie del roble: dónde está su centro (dentro del suelo del gato, para que no lo pise). */
    val MANTO = Offset(90f, 265f)

    /** El pie de la puerta de la cabaña, por donde sale la lumbre de la escuela. */
    private val PUERTA = Offset(321f, 234f)

    /**
     * La luz del gato donde pisa: la del sol o la luna del cuadro y, de noche, **la lumbre de la puerta de la cabaña**, que
     * le llega por la derecha según lo lejos que esté de ella ([lumbreDeLaPuerta]): del lado de la puerta, el filo cálido,
     * más contraste y su sombra hacia el roble, y ya cerca, su calor en el pelo; lejos de ella, **el azul de la noche** en
     * vez del gris. Es lo que hace Colonos con su fogata **[Diseño propio]**. El día de luto la puerta está cerrada y no le
     * llega nada.
     */
    override fun luzDelGato(m: Momento, en: Offset): LuzGato {
        val l = luces(m); val q = CamaraGalia.sol(l).rayo
        val base = LuzGato(q, l.noche) { l.tono(it) }
        val lumbre = lumbreDeLaPuerta(m, en, l.noche)
        val w = (lumbre / 0.45f).coerceIn(0f, 1f); val azul = 0.65f * l.noche * (1f - w)
        if (azul < 0.02f && w < 0.02f) return base
        // La lumbre manda sobre la luna cuando llega con algo de fuerza: le da por su lado y le echa la sombra al otro.
        val astro = (q.fuerza / 0.6f).coerceIn(0f, 1f)
        val contraste = (q.contraste + 0.15f * w).coerceAtMost(1f)
        val rayo = if (w > 0.05f && lumbre > 0.35f * astro) {
            val lat = if (PUERTA.x >= en.x) 1f else -1f
            Rayo(q.dia, lat, 2.2f, 1f / 2.2f, -lat * 1.1f, -0.15f, maxOf(q.fuerza, 0.3f * w), lerp(q.color, Color(0xFF3A3048), 0.5f), contraste)
        } else Rayo(q.dia, q.lat, q.cot, q.tan, q.ax, q.ay, q.fuerza, q.color, contraste)
        val calor = lerp(Color.White, ColorGalia.LUMBRE, 0.6f)
        return LuzGato(rayo, l.noche, lerp(base.brillo, lerp(ColorGalia.LUMBRE, Color.White, 0.4f), w)) { c ->
            l.tono(c).let { x ->
                // El azul de la noche, con la misma luz (sin oscurecerlo): el pelo pierde el pardo y se va al azul de la luna.
                val y = 0.3f * x.red + 0.59f * x.green + 0.11f * x.blue
                lerp(x, Color(minOf(1f, y * 0.8f), minOf(1f, y * 0.98f), minOf(1f, y * 1.25f), x.alpha), azul)
            }.let { x -> lerp(x, Color(minOf(1f, x.red * 1.18f), x.green * calor.green * 1.06f, x.blue * calor.blue, x.alpha), 0.3f * ((w - 0.4f) / 0.6f).coerceIn(0f, 1f)) }
        }
    }

    /**
     * Cuánto le llega al gato en [en] la lumbre de la puerta de la cabaña, de 0 a 1: más cuanto más cerca (en el suelo, lo
     * hondo cuenta doble), con las mismas distancias con que alumbra los objetos del claro ([ObjetosGalia.luzEn]: de lleno
     * junto a la puerta, unas seis décimas en la losa, apenas en las raíces del roble), algo más floja, y por lo encendidas
     * que están las lumbres ([VistaGalia.lumbres]). En el suelo del gato, de unas cuatro décimas junto a la losa a una y
     * media junto al roble; en el abrigo, junto a la puerta, 0,85. El día de luto, nada **[Diseño propio]**.
     */
    private fun lumbreDeLaPuerta(m: Momento, en: Offset, noche: Float): Float {
        if (cabanaCerrada(m)) return 0f
        val encendidas = ((noche - 0.25f) / 0.5f).coerceIn(0f, 1f)
        if (encendidas <= 0.01f) return 0f
        val d = kotlin.math.hypot(en.x - PUERTA.x, 2f * (en.y - PUERTA.y))
        return 0.85f * encendidas * (1.11f - 0.0033f * d).coerceIn(0f, 1f)
    }

    override fun estorbos(m: Momento): List<Float> = if (Senal.MANTO_Y_HOZ in senales(m)) listOf(MANTO.x) else emptyList()

    override fun anclas(m: Momento): List<Ancla> = buildList {
        add(Ancla(TipoAncla.SUELO, GATO_DESDE, PISO_GATO, hasta = GATO_HASTA))
        add(Ancla(TipoAncla.MIRADOR, MIRADOR.x, MIRADOR.y))
        val objeto = if (provisional(m)) APOYO_GRANDE else ObjetosGalia.donde(m)
        add(Ancla(TipoAncla.OBJETO, objeto.x, objeto.y))
        add(Ancla(TipoAncla.ABRIGO, ABRIGO.x, ABRIGO.y))
        if (Senal.MANTO_Y_HOZ in senales(m)) add(Ancla(TipoAncla.ADORNO, MANTO.x, MANTO.y))
    }
}
