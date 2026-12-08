package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Luces
import io.github.ruddy2003.vestigium.vidas.Clima
import java.time.LocalDate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * La paleta de la orilla de Magdala (tanda S20), corta: la materia (el basalto negro, la sal, el pez plateado, la caliza
 * del Arbel, el lino de la red, la brea de los cascos, el adobe y el lago con su cobre y su plomo) y tres luces (la llama
 * de las lámparas, la luna y el blanco violeta de la figura). Los colores de la guía del tema (`docs/diseno/temas/arcontes.md`)
 * son la caliza, el lino, el barro, el lago, el cielo antiguo, la llama y la figura; lo demás, mezclas **[Diseño propio]**.
 */
internal object ColorArcontes {
    val BASALTO = Color(0xFF2E2C30)
    val BASALTO_MOJADO = Color(0xFF1D1E25)
    val SAL = Color(0xFFEDEAE0)
    val PEZ = Color(0xFFB7C1C9)
    val CALIZA = Color(0xFFD9CBA6)
    val CALIZA_SOMBRA = Color(0xFF9C8A68)
    val LINO = Color(0xFFEFE6D0)
    val BREA = Color(0xFF251D1B)
    val ADOBE = Color(0xFFAE8862)
    val BARRO = Color(0xFF8A4E2B)
    val CANA = Color(0xFFC2A766)
    val ARENA = Color(0xFFB9AC94)
    val TIERRA = Color(0xFF8C7A62)
    val CEDRO = Color(0xFFCF955E)
    val TEJA = Color(0xFF9A5A3C)
    val VELA_OCRE = Color(0xFFB48A52)
    val VELA_PARDA = Color(0xFF8C7458)
    val VELA_ROJA = Color(0xFF9E4A34)
    val LAGO = Color(0xFF3F7A8A)
    val LAGO_HONDO = Color(0xFF1F4652)
    val LAGO_ORILLA = Color(0xFF86AE9C)
    val COBRE = Color(0xFFC27C4A)
    val PLOMO = Color(0xFF5E6670)
    val MONTE = Color(0xFF8B86A2)
    val LOMA = Color(0xFF7C8AA6)
    val OLIVO = Color(0xFF6E7A52)
    val CEBADA = Color(0xFF8FA35A)
    val CEBADA_MADURA = Color(0xFFD2B566)
    val RASTROJO = Color(0xFFB9A07A)
    val CIELO_ANTIGUO = Color(0xFF0B0D1C)
    // Las notas de color con uso (ronda 3): el patio ocre, la lana teñida, las cañas y las flores, el agua clara y el pez.
    val OCRE = Color(0xFFC9A46E)
    val OCRE_PISADO = Color(0xFFE2CFA6)
    val ANIL = Color(0xFF34508C)
    val GRANATE = Color(0xFF8E2E36)
    val ANEMONA = Color(0xFFD23A34)
    val CANA_VERDE = Color(0xFF6F9A46)
    val TURQUESA = Color(0xFF5CB8B0)
    val LAGO_AZUL = Color(0xFF1C5C8C)
    val PEZ_LOMO = Color(0xFF4E6F8E)
    val BARRO_ROJO = Color(0xFFB0603C)
    val JUNCO = Color(0xFFD8AE52)
    val LINO_CURTIDO = Color(0xFF8A6440)
    val SOMBRA_VIOLETA = Color(0xFF6F6CB4)
    // El pueblo y el monte (ronda de exteriores): los enlucidos de barro de cada casa, la piedra de la torre, la caliza rosa y ocre del
    // cantil y los dos verdes oscuros (la higuera y el tamarisco).
    val ENLUCIDO_CREMA = Color(0xFFEADCBE)
    val ENLUCIDO_OCRE = Color(0xFFDDAF74)
    val ENLUCIDO_ROSA = Color(0xFFE3B6A0)
    val PIEDRA_TORRE = Color(0xFFCDC9BC)
    val CALIZA_ROSA = Color(0xFFD8B19C)
    val CALIZA_OCRE = Color(0xFFD3AE78)
    val HIGUERA = Color(0xFF3E5B30)
    val TAMARISCO = Color(0xFF66806A)
    val BURRO = Color(0xFF7B7064)
    // Las luces.
    val LLAMA = Color(0xFFF0B24A)
    val HALO = Color(0xFFFFD98A)
    val LUNA = Color(0xFFDCE4FF)
    val FIGURA = Color(0xFFF4F1FF)
    val FIGURA_BORDE = Color(0xFF9C7BFF)
}

/**
 * El cuadro de Arcontes: **la orilla de Magdala**, el secadero de pescado de Eleazar (vida «iniciado», `AnioG9.kt`), en la
 * orilla oeste del lago, con el Arbel cortado a pico detrás del pueblo y los montes de la otra orilla. La composición y sus
 * decisiones están en la hoja de la tanda S20; aquí van el estado (qué se ve hoy y a qué hora) y el despacho a los planos:
 * lo lejano y el cielo ([LejosArcontes]), el lago con su espejo ([LagoArcontes]), el pueblo ([PuebloArcontes]), las barcas
 * ([BarcasArcontes]), el secadero con la red ([SecaderoArcontes]), el patio y el muelle ([PatioArcontes]), la luz
 * ([LuzArcontes]), el tiempo ([TiempoArcontes]) y la figura de luz ([FiguraArcontes]).
 */
internal object EscenaArcontes : EscenaVida {
    override val vidas = listOf("iniciado")
    /** La franja del fondo del teléfono ([franjaFondo]): en la orilla, el pueblo con la torre, la playa de las barcas y el lago; en el cuarto, la lámpara y el ruedo. */
    override val franjaFondo: Float get() = 0.55f

    // ---------------------------------------------------------------- Dónde está

    /** Dónde está hoy: en Magdala (sin estado), subiendo a Jerusalén o huido. */
    enum class Lugar(val clave: String) { MAGDALA(""), JERUSALEN("jerusalen"), HUIDA("huida") }

    fun lugar(m: Momento): Lugar = Lugar.entries.firstOrNull { it.clave == m.estado } ?: Lugar.MAGDALA

    /**
     * Si hoy el cuadro es el provisional, «el secadero sin él» **[Diseño propio]**: Jerusalén pide cuadro propio en la
     * tanda siguiente y la huida no tiene sitio; mientras, la orilla sigue, pero sin objeto del día, sin su cuchillo ni su
     * cesto en la piedra de abrir, con la tina tapada con una estera y sin la figura.
     */
    fun provisional(m: Momento): Boolean = when (lugar(m)) {
        Lugar.MAGDALA -> false
        Lugar.JERUSALEN, Lugar.HUIDA -> true
    }

    /** Los cuadros del tema: la orilla y, de 19 a 21 h en las noches de reunión, el cuarto del círculo ([CirculoArcontes]). */
    enum class Cuadro { ORILLA, CIRCULO }

    fun cuadro(l: Lugar): Cuadro = when (l) {
        Lugar.MAGDALA, Lugar.JERUSALEN, Lugar.HUIDA -> Cuadro.ORILLA
    }

    fun cuadro(m: Momento): Cuadro = if (CirculoArcontes.toca(m)) Cuadro.CIRCULO else cuadro(lugar(m))

    // ---------------------------------------------------------------- Fechas

    fun mesDia(m: Momento): String = m.ficha.dia.substring(5)
    fun hoyEs(m: Momento, id: String): Boolean = m.ficha.especiales.any { it.dia.id == id }
    private fun numeroDe(m: Momento, clave: String): Int = m.ficha.especiales.firstOrNull { it.dia.escena == clave }?.numero ?: 0
    private fun hora(m: Momento): Float = m.hora.toFloat()

    /** Si ya pasó el día [fecha] («MM-DD») de la temporada [temp]: desde ese día, para siempre. */
    fun paso(m: Momento, temp: Int, fecha: String): Boolean =
        m.ficha.temporada > temp || (m.ficha.temporada == temp && (m.ficha.vuelta > 0 || mesDia(m) >= fecha))

    /** Si hoy está entre [desde] y [hasta] (los dos incluidos) de la temporada [temp]. */
    private fun entre(m: Momento, temp: Int, desde: String, hasta: String): Boolean =
        m.ficha.temporada == temp && mesDia(m) >= desde && mesDia(m) <= hasta

    // ---------------------------------------------------------------- El secadero

    /** Cuánto pescado hay tendido, de 0 a 1 (el arco `secadero`): lleno en invierno, a medias en verano. */
    fun secadero(m: Momento): Float = when {
        provisional(m) -> 0.12f
        m.con("secadero") -> 1f
        else -> m.arco("secadero")
    }

    /** Los tramos del secadero, que se ven a tamaño de teléfono. */
    enum class Tendido { VACIO, A_MEDIAS, LLENO }

    fun tendido(m: Momento): Tendido = secadero(m).let { when { it < 0.25f -> Tendido.VACIO; it < 0.62f -> Tendido.A_MEDIAS; else -> Tendido.LLENO } }

    /** Los cañizos tapados con esteras: con lluvia o tormenta, de luto y en «el secadero sin él». */
    fun canizosTapados(m: Momento): Boolean =
        m.ficha.clima == Clima.LLUVIA || m.ficha.clima == Clima.TORMENTA || m.con("luto") || provisional(m)

    /** El cuchillo y el cesto en la piedra de abrir: no en el cuadro provisional ni de luto (la piedra, con un paño). */
    fun cuchilloEnLaPiedra(m: Momento): Boolean = !provisional(m) && !m.con("luto")

    /** El paño oscuro sobre la piedra de abrir, de luto **[Diseño propio]**: el secadero parado. */
    fun panoDeLuto(m: Momento): Boolean = m.con("luto") && !provisional(m)

    /** Los burros de la caravana, uno o dos, de 13 a 17 h (no con tormenta ni en el cuadro provisional). */
    fun burros(m: Momento): Int {
        val h = hora(m)
        if (provisional(m) || m.ficha.clima == Clima.TORMENTA || m.con("luto") || h < 13f || h >= 17f) return 0
        return if (m.ficha.semilla % 3L == 0L) 1 else 2
    }

    /** La lámpara de barro del secadero, en su nicho del cobertizo: antes del alba y del anochecer a las 22 h. */
    fun lamparaDelSecadero(m: Momento): Float {
        if (provisional(m) || m.con("luto")) return 0f
        val h = hora(m)
        return if ((h >= 4.6f && h < 6.2f) || (h >= 18.9f && h < 22f)) 1f else 0f
    }

    // ---------------------------------------------------------------- Las barcas

    /** Las barcas del pueblo (las de casa; las de fuera van aparte). */
    const val BARCAS = 4

    /** Hoy no sale nadie a pescar: con tormenta, con lluvia o con la crecida. */
    fun sinPesca(m: Momento): Boolean = m.ficha.clima == Clima.TORMENTA || m.ficha.clima == Clima.LLUVIA || nivel(m) == Nivel.CRECIDA

    /**
     * Dónde está cada barca del pueblo a esta hora: varada de día; al caer la tarde salen una tras otra con su antorcha en
     * la proa (una cada 20 minutos desde las 19:00, cada una 40 minutos saliendo); de noche, en el lago; y vuelven al alba,
     * una tras otra (la primera varada a las 4:40, la última a las 6:10) **[Diseño propio]**.
     */
    enum class Barca { VARADA, SALIENDO, EN_EL_LAGO, VOLVIENDO }

    fun barca(m: Momento, i: Int): Barca {
        if (sinPesca(m)) return Barca.VARADA
        val h = hora(m)
        val sale = 19f + 0.34f * i; val vuelve = 4.67f + 0.5f * i
        return when {
            h >= sale && h < sale + 0.67f -> Barca.SALIENDO
            h >= sale + 0.67f || h < vuelve - 0.6f -> Barca.EN_EL_LAGO
            h < vuelve -> Barca.VOLVIENDO
            h >= 6.67f && h < sale -> Barca.VARADA
            else -> Barca.VARADA
        }
    }

    fun barcasVaradas(m: Momento): Int = (0 until BARCAS).count { barca(m, it) == Barca.VARADA }

    /** Las barcas de fuera (el arco `barcas`): en fila en la playa del norte, con sus fogatas; ninguna el día de los panes. */
    fun barcasDeFuera(m: Momento): Int {
        val a = m.arco("barcas")
        if (hoyEs(m, "panes_29") || a < 0.15f) return 0
        return (1f + 4f * a).roundToInt().coerceIn(1, 5)
    }

    /** Las fogatas de los de fuera: encendidas de noche; al alba, un hilo de humo. */
    fun fogatas(m: Momento): Float { val h = hora(m); return if (barcasDeFuera(m) == 0) 0f else if (h >= 19.33f || h < 5f) 1f else 0f }

    /** La barca de cedro claro, nueva, desde el 5 sep 2029 (`barca_nueva_30`). */
    fun barcaDeCedro(m: Momento): Boolean = paso(m, 3, "09-05")

    /** Las barcas volcadas por la tormenta de 2027 (`tormenta_28`). */
    fun barcasVolcadas(m: Momento): Boolean = hoyEs(m, "tormenta_28")

    // ---------------------------------------------------------------- Lo que deja cada tormenta, y el nivel del lago

    /** Las tejas rotas del cobertizo, del granizo del 8 ene 2028 hasta que se arreglan (fin de febrero) **[Diseño propio]**. */
    fun tejasRotas(m: Momento): Boolean = entre(m, 2, "01-08", "02-28")

    /** Los cañizos arrancados por la tormenta del 5 ene 2030, hasta que se rehacen (diez días) **[Diseño propio]**. */
    fun canizosArrancados(m: Momento): Boolean = entre(m, 4, "01-05", "01-14")

    enum class Nivel { NORMAL, SEQUIA, CRECIDA }

    /**
     * El nivel del lago: desde 2031, la crecida de la tormenta de enero (`tormenta_32`, tres semanas) y la sequía de cada
     * verano desde `sequia_32` hasta las primeras lluvias de noviembre **[Diseño propio]**.
     */
    fun nivel(m: Momento): Nivel = when {
        m.ficha.temporada < 5 -> Nivel.NORMAL
        mesDia(m) >= "01-20" && mesDia(m) <= "02-09" -> Nivel.CRECIDA
        mesDia(m) >= "05-12" && mesDia(m) <= "10-31" -> Nivel.SEQUIA
        else -> Nivel.NORMAL
    }

    // ---------------------------------------------------------------- Las lámparas

    /** Las lámparas del pueblo (ventanas, patios, azoteas y la puerta de la torre). */
    const val LAMPARAS = 15

    /**
     * Cuántas lámparas del pueblo arden a esta hora: se encienden una a una al anochecer (de 18:50 a 20:20), se apagan a
     * partir de las 21 h (el pueblo duerme) hasta quedar dos (la puerta de la torre y la de quien vela), y antes del alba se
     * encienden las de los que madrugan **[Diseño propio]**. El día de la oscuridad, también de 12 a 15 h.
     */
    fun lamparas(m: Momento): Int {
        val h = hora(m)
        val n = when {
            h >= 18.8f && h < 21f -> (1 + ((h - 18.8f) / 1.5f * (LAMPARAS - 1)).toInt()).coerceIn(1, LAMPARAS)
            h >= 21f && h < 22.4f -> (LAMPARAS - ((h - 21f) / 1.4f * (LAMPARAS - 2)).toInt()).coerceIn(2, LAMPARAS)
            h >= 22.4f || h < 4.3f -> 2
            h < 5.9f -> (2 + ((h - 4.3f) / 0.5f).toInt()).coerceIn(2, 5)
            else -> 0
        }
        return if (oscuridad(m) > 0.4f) maxOf(n, 7) else n
    }

    /** La lámpara de la puerta de la torre (abajo; la torre no tiene luz arriba): de noche. */
    fun lamparaDeLaTorre(m: Momento): Boolean = lamparas(m) >= 1

    /** Janucá (`lamparas`): qué noche es (1 a 8; 0 si no toca). Cada puerta lleva tantas lucecitas como noches. */
    fun januca(m: Momento): Int = numeroDe(m, "lamparas")

    /** Las luces de Janucá arden al anochecer y hasta media noche. */
    fun lucesDeJanuca(m: Momento): Int { val h = hora(m); return if (h >= 18.6f || h < 0.5f) januca(m) else 0 }

    /** Sucot en Magdala (2029 y desde 2031): cabañas de ramas en las azoteas, en la orilla y encima de las barcas varadas. */
    fun sucot(m: Momento): Boolean = m.con("sucot") && lugar(m) == Lugar.MAGDALA

    // ---------------------------------------------------------------- Lo que se ve en el monte y en el cielo

    /**
     * El punto de luz de la cueva, en la pared del Arbel: del 4 nov al 20 dic de 2030 (de `cueva_31` a `guardia_31`) y el
     * día de `natan_cueva_32`, de 19:00 a 21:20 **[Diseño propio]**. Desde entonces el monte no tiene luz.
     */
    fun puntoDeLaCueva(m: Momento): Boolean {
        val h = hora(m)
        if (h < 19f || h >= 21.34f) return false
        return entre(m, 4, "11-04", "12-20") || hoyEs(m, "natan_cueva_32")
    }

    /** La luz blanca del monte del norte (`luz_monte`, 17 jul 2028), de 20:30 a 22:00 **[Diseño propio]**. */
    fun luzDelMonte(m: Momento): Boolean { val h = hora(m); return m.con("luz_monte") && h >= 20.5f && h < 22f }

    /** La estrella que cae sobre el Arbel la noche de `cielos_30` (22 dic 2029), de 20 a 23 h **[Diseño propio]**. */
    fun estrellaQueCae(m: Momento): Boolean { val h = hora(m); return hoyEs(m, "cielos_30") && h >= 20f && h < 23f }

    /**
     * Cuánto del Hermón está nevado, de arriba abajo (0 a 1), por el mes **[Aproximación]**: mucho en enero y febrero,
     * nada en agosto y septiembre. El 9 ene 2027 (`hermon_28`) entero, y el 24 feb 2031 (`nieve_hermon_32`) hasta la mitad,
     * «como un muro».
     */
    fun nieveDelHermon(m: Momento): Float {
        if (hoyEs(m, "hermon_28")) return 1f
        if (hoyEs(m, "nieve_hermon_32")) return 0.62f
        return NIEVE_POR_MES[m.ficha.dia.substring(5, 7).toInt() - 1]
    }

    private val NIEVE_POR_MES = floatArrayOf(0.5f, 0.52f, 0.44f, 0.32f, 0.2f, 0.1f, 0.05f, 0f, 0f, 0.06f, 0.2f, 0.38f)

    /** El Hermón se ve solo los días claros: sin calima, nubes, polvo ni humo. */
    fun seVeElHermon(m: Momento): Boolean = (m.ficha.clima == Clima.DESPEJADO || m.ficha.clima == Clima.VIENTO) && !m.con("humo")

    /** La columna de humo del norte (`humo`, 26 ago 2028). */
    fun humo(m: Momento): Boolean = m.con("humo")

    /** La oscuridad de la tarde del 7 abr 2029 (`oscuridad`), de 12 a 15 h, de 0 a 1 **[Diseño propio]**. */
    fun oscuridad(m: Momento): Float {
        if (!m.con("oscuridad")) return 0f
        val h = hora(m)
        return ((h - 11.6f) / 0.6f).coerceIn(0f, 1f) * ((15.4f - h) / 0.6f).coerceIn(0f, 1f)
    }

    // ---------------------------------------------------------------- La luna

    /**
     * La fase de la luna, de 0 (nueva) a 1, por la fecha del cuento (el año es el 27 + la temporada; se pasa del calendario
     * juliano restando dos días) **[Aproximación]**. Sucot empieza con luna llena y Janucá cae casi sin luna, como en el
     * calendario judío, y así se fuerza esos días.
     */
    fun faseLunar(m: Momento): Float {
        numeroDe(m, "sucot").takeIf { it > 0 }?.let { return 0.5f + 0.034f * (it - 1) }
        januca(m).takeIf { it > 0 }?.let { return (0.88f + 0.034f * (it - 1)) % 1f }
        val md = mesDia(m)
        val anio = 27 + m.ficha.temporada.coerceIn(1, 5)
        val mes = md.substring(0, 2).toInt(); val dia = md.substring(3).toInt()
        val fecha = LocalDate.of(anio, mes, 1).plusDays(dia - 1L)
        val dias = (fecha.toEpochDay() - 2L - LUNA_NUEVA).toDouble() + (m.hora - 12.0) / 24.0
        val f = dias / 29.530588853
        return (f - floor(f)).toFloat()
    }

    /** El 6 ene 2000, una luna nueva conocida. */
    private val LUNA_NUEVA = LocalDate.of(2000, 1, 6).toEpochDay()

    /** Cuánto del disco está alumbrado (0 a 1). */
    fun iluminada(fase: Float): Float = ((1f - cos(2f * PI.toFloat() * fase)) / 2f)

    /**
     * Dónde está la luna a esta hora (x de 0 a 1 y altura como la del sol; negativa si no ha salido): pasa por lo más alto a
     * las 12 + 24 × fase y cruza el cuadro de derecha a izquierda como el sol, más baja **[Aproximación]**.
     */
    fun posicionLuna(m: Momento): Pair<Float, Float> {
        val f = faseLunar(m)
        val transito = 12f + 24f * f
        var dh = (hora(m) - (transito - 7.4f)) % 24f                              // horas desde que salió
        if (dh < 0f) dh += 24f
        if (dh > 22f) dh -= 24f                                                   // está a punto de salir
        val dia = dh / 14.8f
        val x = 0.86f - 0.52f * dia.coerceIn(-0.1f, 1.1f)
        val alt = if (dia in -0.06f..1.06f) sin(PI.toFloat() * dia.coerceIn(0f, 1f)) * 0.8f - (if (dia < 0f || dia > 1f) 0.1f else 0f) else -1f
        return x to alt
    }

    // ---------------------------------------------------------------- La figura

    /** Dónde sale la figura de luz. */
    enum class DondeFigura { ORILLA, AGUA }

    /**
     * La figura de luz de hoy, si toca: el sitio, el pie, cuánta (0 a 1, con un fundido de un cuarto de hora en los bordes de
     * su ventana), y si lleva el fuego pequeño y la barca que vuelve (el 28 abr 2029).
     */
    class Figura(val dia: String, val donde: DondeFigura, val pie: Offset, val alto: Float, val fuerza: Float, val fuego: Boolean)

    /** La ventana de cada día de la figura (horas), de la composición **[Diseño propio]**. */
    val VENTANAS: Map<String, ClosedFloatingPointRange<Float>> = mapOf(
        "orilla_30" to 5f..9f, "pescadores_28" to 5f..9f, "agua_29" to 5f..9f, "sembrador_29" to 5f..9f,
        "lo_ve_28" to 9f..14f, "panes_29" to 9f..14f, "magadan_29" to 9f..14f,
        "bautismo_28" to 14f..18f, "tempestad_29" to 17.33f..19.67f,
    )

    /** Los días de la figura sobre el agua; los demás, en la orilla. */
    val SOBRE_EL_AGUA = setOf("agua_29", "tempestad_29")

    /** El día de la figura que toca hoy (en Magdala, de 2026 a 2029), aunque no sea su hora. */
    fun diaDeFigura(m: Momento): String? {
        if (lugar(m) != Lugar.MAGDALA || m.ficha.temporada > 3 || !m.con("figura_luz")) return null
        return m.ficha.especiales.firstOrNull { it.dia.id in VENTANAS }?.dia?.id
    }

    fun figura(m: Momento): Figura? {
        val id = diaDeFigura(m) ?: return null
        val v = VENTANAS.getValue(id); val h = hora(m)
        if (h < v.start || h >= v.endInclusive) return null
        val fuerza = ((h - v.start + 0.34f) / 0.5f).coerceIn(0f, 1f) * ((v.endInclusive - h) / 0.34f).coerceIn(0f, 1f)
        val agua = id in SOBRE_EL_AGUA
        val pie = if (agua) Offset(276f, 141f) else Offset(230f, 133.6f)              // en la orilla, al pie de la torre: lejos de las barcas
        return Figura(id, if (agua) DondeFigura.AGUA else DondeFigura.ORILLA, pie, 8.6f, fuerza.coerceAtLeast(0.35f), id == "orilla_30")
    }

    // ---------------------------------------------------------------- Las señales de cada día del cuento

    /** Lo que deja a la vista cada día del cuento (lo comprueba la prueba). */
    enum class Senal {
        SECADERO_LLENO, LAMPARAS_DE_JANUCA, CABANAS_DE_SUCOT, BARCAS_VOLCADAS, TEJAS_ROTAS, CANIZOS_ARRANCADOS, CRECIDA, SEQUIA,
        HERMON_BLANCO, HUMO, LUZ_DEL_MONTE, ESTRELLA_QUE_CAE, OSCURIDAD, PANO_DE_LUTO, ORILLA_VACIA, BARCA_DE_CEDRO, PUNTO_DE_LA_CUEVA,
        FIGURA, CIELO_DE_POLVO, ARBEL_SIN_LUZ,
    }

    /** El día del cuento y lo que deja (a la hora que se dice en [HORA_DE]). */
    val SENAL_DE: Map<String, Senal> = mapOf(
        "banco_28" to Senal.SECADERO_LLENO, "banco_31" to Senal.SECADERO_LLENO,
        "januca_28" to Senal.LAMPARAS_DE_JANUCA, "januca_29" to Senal.LAMPARAS_DE_JANUCA, "januca_30" to Senal.LAMPARAS_DE_JANUCA,
        "januca_31" to Senal.LAMPARAS_DE_JANUCA, "januca_32" to Senal.LAMPARAS_DE_JANUCA,
        "sucot_30" to Senal.CABANAS_DE_SUCOT, "sucot_32" to Senal.CABANAS_DE_SUCOT,
        "tormenta_28" to Senal.BARCAS_VOLCADAS, "granizo_29" to Senal.TEJAS_ROTAS, "tormenta_31" to Senal.CANIZOS_ARRANCADOS,
        "tormenta_32" to Senal.CRECIDA, "sequia_32" to Senal.SEQUIA,
        "hermon_28" to Senal.HERMON_BLANCO, "nieve_hermon_32" to Senal.HERMON_BLANCO, "incendio_29" to Senal.HUMO,
        "luz_monte_29" to Senal.LUZ_DEL_MONTE, "cielos_30" to Senal.ESTRELLA_QUE_CAE, "cruz_30" to Senal.OSCURIDAD,
        "muerte_juan_29" to Senal.PANO_DE_LUTO, "muere_shifra_31" to Senal.PANO_DE_LUTO, "panes_29" to Senal.ORILLA_VACIA,
        "barca_nueva_30" to Senal.BARCA_DE_CEDRO, "cueva_31" to Senal.PUNTO_DE_LA_CUEVA, "guardia_31" to Senal.PUNTO_DE_LA_CUEVA,
        "natan_cueva_32" to Senal.PUNTO_DE_LA_CUEVA,
        "sharav_28" to Senal.CIELO_DE_POLVO,
        "orilla_30" to Senal.FIGURA, "pescadores_28" to Senal.FIGURA, "agua_29" to Senal.FIGURA, "sembrador_29" to Senal.FIGURA,
        "lo_ve_28" to Senal.FIGURA, "panes_29" to Senal.FIGURA, "magadan_29" to Senal.FIGURA, "bautismo_28" to Senal.FIGURA, "tempestad_29" to Senal.FIGURA,
    )

    /** La hora a la que se mira cada señal (las de noche, de noche; las de la figura, dentro de su ventana). */
    fun horaDe(s: Senal, id: String): Double = when (s) {
        Senal.LAMPARAS_DE_JANUCA, Senal.PUNTO_DE_LA_CUEVA -> 20.0
        Senal.LUZ_DEL_MONTE -> 21.0
        Senal.ESTRELLA_QUE_CAE -> 21.0
        Senal.OSCURIDAD -> 13.0
        Senal.FIGURA -> VENTANAS[id]?.let { (it.start + 0.67f).toDouble() } ?: 13.0
        else -> 13.0
    }

    /** Las señales que se ven en [m]. */
    fun senales(m: Momento): Set<Senal> = buildSet {
        if (m.con("secadero") && !provisional(m)) add(Senal.SECADERO_LLENO)
        if (lucesDeJanuca(m) > 0) add(Senal.LAMPARAS_DE_JANUCA)
        if (sucot(m)) add(Senal.CABANAS_DE_SUCOT)
        if (barcasVolcadas(m)) add(Senal.BARCAS_VOLCADAS)
        if (tejasRotas(m)) add(Senal.TEJAS_ROTAS)
        if (canizosArrancados(m)) add(Senal.CANIZOS_ARRANCADOS)
        if (nivel(m) == Nivel.CRECIDA) add(Senal.CRECIDA)
        if (nivel(m) == Nivel.SEQUIA) add(Senal.SEQUIA)
        if (nieveDelHermon(m) > 0.6f) add(Senal.HERMON_BLANCO)
        if (humo(m)) add(Senal.HUMO)
        if (luzDelMonte(m)) add(Senal.LUZ_DEL_MONTE)
        if (estrellaQueCae(m)) add(Senal.ESTRELLA_QUE_CAE)
        if (oscuridad(m) > 0.4f) add(Senal.OSCURIDAD)
        if (panoDeLuto(m)) add(Senal.PANO_DE_LUTO)
        if (hoyEs(m, "panes_29")) add(Senal.ORILLA_VACIA)
        if (barcaDeCedro(m)) add(Senal.BARCA_DE_CEDRO)
        if (puntoDeLaCueva(m)) add(Senal.PUNTO_DE_LA_CUEVA)
        if (figura(m) != null) add(Senal.FIGURA)
        if (m.ficha.clima == Clima.POLVO) add(Senal.CIELO_DE_POLVO)
        if (m.ficha.temporada >= 5 && januca(m) > 0) add(Senal.ARBEL_SIN_LUZ)
    }

    /** Todo lo que el cuadro lee del día, junto (para comprobar que cada día del cuento cambia algo). */
    fun huella(m: Momento): String = listOf(
        lugar(m), tendido(m), canizosTapados(m), cuchilloEnLaPiedra(m), burros(m), lamparaDelSecadero(m), barcasVaradas(m),
        barcasDeFuera(m), barcaDeCedro(m), barcasVolcadas(m), tejasRotas(m), canizosArrancados(m), nivel(m), lamparas(m), januca(m),
        sucot(m), puntoDeLaCueva(m), luzDelMonte(m), estrellaQueCae(m), nieveDelHermon(m), seVeElHermon(m), humo(m), oscuridad(m),
        figura(m)?.dia, senales(m).sorted(),
    ).joinToString("|")

    // ---------------------------------------------------------------- La luz del momento

    /**
     * La luz de [m]: la del motor, con la luna propia (su fase y su sitio) y, si toca, teñida por el humo del incendio (un
     * velo pardo y un sol rojo que se puede mirar), por la oscuridad de la tarde o por la calima del verano **[Diseño propio]**.
     */
    fun luces(m: Momento): Luces {
        val base = m.luces()
        val (lx, la) = posicionLuna(m)
        val dia = (0.86f - base.solX) / 0.52f
        var l = base.con(solX = SOL_X0 - SOL_PASO * dia, lunaX = lx, lunaAltura = la)
        if (humo(m)) {
            val k = 0.75f
            l = l.con(alto = lerp(l.alto, Color(0xFF6E5A4E), 0.6f * k), medio = lerp(l.medio, Color(0xFF9A6A4C), 0.6f * k), bajo = lerp(l.bajo, Color(0xFFC07A4E), 0.5f * k),
                ambiente = lerp(l.ambiente, Color(0xFFC4A288), 0.45f * k), bruma = lerp(l.bruma, Color(0xFF8E7462), 0.6f * k), brumaFuerza = 0.96f,
                solColor = lerp(l.solColor, Color(0xFFE0502E), 0.8f), solFuerza = l.solFuerza * 0.7f)
        }
        val o = oscuridad(m)
        if (o > 0f) {
            l = l.con(alto = lerp(l.alto, Color(0xFF1C1E30), 0.8f * o), medio = lerp(l.medio, Color(0xFF3A3448), 0.75f * o), bajo = lerp(l.bajo, Color(0xFF6A5056), 0.7f * o),
                ambiente = lerp(l.ambiente, Color(0xFF6A6A84), 0.7f * o), bruma = lerp(l.bruma, Color(0xFF3E3A4E), 0.7f * o),
                solFuerza = l.solFuerza * (1f - 0.9f * o), noche = maxOf(l.noche, 0.6f * o), estrellas = maxOf(l.estrellas, 0.15f * o))
        }
        return l
    }

    /**
     * El camino del sol en el lienzo **[Diseño propio]**: sale por la derecha, sobre los montes de la otra orilla, y por la
     * tarde cruza más que en los demás cuadros, para meterse detrás de la meseta del Arbel hacia las 18:10 (es lo que hace la
     * sombra del Arbel sobre el pueblo).
     */
    const val SOL_X0 = 0.84f
    const val SOL_PASO = 0.62f

    fun Luces.con(
        alto: Color = this.alto, medio: Color = this.medio, bajo: Color = this.bajo, ambiente: Color = this.ambiente, bruma: Color = this.bruma,
        brumaFuerza: Float = this.brumaFuerza, solX: Float = this.solX, solColor: Color = this.solColor, solFuerza: Float = this.solFuerza, lunaX: Float = this.lunaX,
        lunaAltura: Float = this.lunaAltura, estrellas: Float = this.estrellas, noche: Float = this.noche,
    ) = Luces(alto, medio, bajo, ambiente, bruma, brumaFuerza, solX, solAltura, solColor, solFuerza, lunaX, lunaAltura, estrellas, noche, nublado, eclipse)

    // ---------------------------------------------------------------- El dibujo

    override fun DrawScope.quieta(m: Momento) {
        when (cuadro(m)) {
            Cuadro.ORILLA -> with(OrillaArcontes) { orilla(VistaArcontes(m)) }
            Cuadro.CIRCULO -> with(CirculoArcontes) { cuarto(m) }
        }
    }

    override fun seMueve(m: Momento): Boolean = true                             // el agua, las llamas y el humo no paran

    override fun DrawScope.viva(m: Momento, reloj: Float) {
        when (cuadro(m)) {
            Cuadro.ORILLA -> with(OrillaArcontes) { orillaViva(VistaArcontes(m, ligera = true), reloj) }
            Cuadro.CIRCULO -> with(CirculoArcontes) { cuartoVivo(m, reloj) }
        }
    }

    // ---------------------------------------------------------------- El gato

    /** El suelo del gato: el patio de tierra con sal, a tres metros, delante de los sacos y de la piedra de abrir (la tina del rincón queda a su izquierda). */
    const val PISO_GATO = 277f
    const val GATO_DESDE = 70f
    const val GATO_HASTA = 222f

    override fun luzDelGato(m: Momento, en: Offset): LuzGato {
        if (cuadro(m) == Cuadro.CIRCULO) return CirculoArcontes.luzDelGato(m, en)
        val v = VistaArcontes(m, ligera = true)
        val l = v.l; val k = v.sombra.en(en.x, en.y)
        val r = v.r
        val blanco = l.tono(Color.White); val frio = lerp(r.color, Color.White, 0.16f)
        val aqui = lerp(blanco, Color(blanco.red * frio.red, blanco.green * frio.green, blanco.blue * frio.blue), 0.75f * k)
        val astro = (r.fuerza * (1f - k) / 0.6f).coerceIn(0f, 1f)
        val lumbre = (lamparaDelSecadero(m) * l.noche * (1f - (en.x - 120f) / 160f).coerceIn(0f, 1f) * 0.7f).coerceIn(0f, 1f)
        val filo = lerp(lerp(Color(0xFFFFF0D8), ColorArcontes.LUNA, l.noche), ColorArcontes.LLAMA, lumbre)
        return CuadroLab.luzPareja(aqui, l.noche, filo, if (lumbre > astro) -1f else r.lat, maxOf(astro, lumbre), r.color)
    }

    override fun estorbos(m: Momento): List<Float> = emptyList()

    override fun anclas(m: Momento): List<Ancla> = if (cuadro(m) == Cuadro.CIRCULO) CirculoArcontes.anclas(m) else buildList {
        add(Ancla(TipoAncla.SUELO, GATO_DESDE, PISO_GATO, hasta = GATO_HASTA))
        add(Ancla(TipoAncla.MIRADOR, 326f, 258f))                                  // en el bloque a ras del muelle, a la derecha del noray, mirando el lago
        add(Ancla(TipoAncla.OBJETO, if (ObjetosArcontes.esGrande(m)) 188f else 132f, PISO_GATO))
        add(Ancla(TipoAncla.ABRIGO, 80f, PISO_GATO))                               // junto al brocal de la tina del rincón y los sacos
    }
}
