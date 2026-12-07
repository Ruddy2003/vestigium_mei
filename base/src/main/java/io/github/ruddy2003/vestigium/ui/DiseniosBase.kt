package io.github.ruddy2003.vestigium.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import io.github.ruddy2003.vestigium.base.R

// Lo de ui/Disenios.kt (que sigue en :app) que usan los muebles: las letras de los temas nuevos y la escala de tonos del
// ánimo de cada tema. Se mudaron tal cual a :base en la fase 2 de los módulos (dic 2026).

/** Letras de los temas nuevos. */
object LetraExtra {
    val gotica = FontFamily(Font(R.font.gotica_regular, FontWeight.Normal), Font(R.font.gotica_semibold, FontWeight.SemiBold))
    val oswald = FontFamily(Font(R.font.oswald_medium, FontWeight.Medium), Font(R.font.oswald_bold, FontWeight.Bold))
    /** Frente exterior: Michroma para los títulos, Chivo para leer y Chivo Mono para rótulos y cifras. */
    val michroma = FontFamily(Font(R.font.michroma_titulo, FontWeight.Normal))
    val chivo = FontFamily(Font(R.font.chivo_regular, FontWeight.Normal), Font(R.font.chivo_semibold, FontWeight.SemiBold))
    val chivoMono = FontFamily(Font(R.font.chivo_mono_medium, FontWeight.Medium), Font(R.font.chivo_mono_medium, FontWeight.Normal))
    /** Arcontes: Caudex (como «Códice Vestigium») para títulos y rótulos y Literata para leer; las dos con hebreo y copto dentro. */
    val caudex = FontFamily(Font(R.font.codice_regular, FontWeight.Normal), Font(R.font.codice_bold, FontWeight.Bold))
    val literata = FontFamily(Font(R.font.literata_regular, FontWeight.Normal), Font(R.font.literata_semibold, FontWeight.SemiBold))
    /** Galia: Piazzolla para títulos (negrita gruesa) y texto, e Ysabeau para rótulos y cifras; las tres con griego y sigma de luna. */
    val piazzolla = FontFamily(Font(R.font.piazzolla_regular, FontWeight.Normal), Font(R.font.piazzolla_titulo, FontWeight.ExtraBold))
    val ysabeau = FontFamily(Font(R.font.ysabeau_semibold, FontWeight.SemiBold), Font(R.font.ysabeau_semibold, FontWeight.Normal))
    /**
     * Art nouveau: Federant (como «Cartel Vestigium», la Feder Antiqua de 1911) para los títulos, Brygada 1918 para leer y
     * Della Respira (como «Vitrina Vestigium», la Della Robbia de 1902) para rótulos y cifras. La de rótulos tiene un solo peso.
     */
    val federant = FontFamily(Font(R.font.cartel_titulo, FontWeight.Normal))
    val brygada = FontFamily(Font(R.font.brygada_regular, FontWeight.Normal), Font(R.font.brygada_semibold, FontWeight.SemiBold))
    val dellaRespira = FontFamily(Font(R.font.vitrina_regular, FontWeight.Normal), Font(R.font.vitrina_regular, FontWeight.Medium), Font(R.font.vitrina_regular, FontWeight.SemiBold))
    /**
     * Psicodelia, versión 2 (`docs/diseno/temas/psicodelia.md`, «Letra y forma»). Libre Franklin, el grotesco americano de
     * los periódicos y los letreros, para el texto y las cifras de las dos caras: normal (400) y seminegra (600, también en
     * Medium); la extranegra (800) en Bold y ExtraBold. [franklinRotulo]: la seminegra en todos los pesos, para rótulos y
     * cifras. [franklinTitular]: la extranegra sola, para los titulares de la ciudad.
     */
    val franklin = FontFamily(Font(R.font.franklin_regular, FontWeight.Normal), Font(R.font.franklin_semibold, FontWeight.Medium),
        Font(R.font.franklin_semibold, FontWeight.SemiBold), Font(R.font.franklin_extrabold, FontWeight.Bold), Font(R.font.franklin_extrabold, FontWeight.ExtraBold))
    val franklinRotulo = FontFamily(Font(R.font.franklin_semibold, FontWeight.Normal), Font(R.font.franklin_semibold, FontWeight.Medium),
        Font(R.font.franklin_semibold, FontWeight.SemiBold), Font(R.font.franklin_extrabold, FontWeight.Bold))
    val franklinTitular = FontFamily(Font(R.font.franklin_extrabold, FontWeight.Normal), Font(R.font.franklin_extrabold, FontWeight.Medium),
        Font(R.font.franklin_extrabold, FontWeight.SemiBold), Font(R.font.franklin_extrabold, FontWeight.Bold), Font(R.font.franklin_extrabold, FontWeight.ExtraBold))
    /**
     * «Bloque Vestigium» (Chango renombrada): la letra de bloque de los carteles de la psicodelia, que llena su forma. Solo
     * en títulos y en lo decorativo, nunca en un párrafo ni en una cifra de datos. Tiene un solo peso.
     */
    val bloque = FontFamily(Font(R.font.bloque_titulo, FontWeight.Normal), Font(R.font.bloque_titulo, FontWeight.Medium),
        Font(R.font.bloque_titulo, FontWeight.SemiBold), Font(R.font.bloque_titulo, FontWeight.Bold))
    val vt323 = FontFamily(Font(R.font.vt323, FontWeight.Normal))
    val estarcido = FontFamily(Font(R.font.saira_stencil, FontWeight.Normal))
    val jost = FontFamily(Font(R.font.jost_regular, FontWeight.Normal), Font(R.font.jost_medium, FontWeight.Medium), Font(R.font.jost_semibold, FontWeight.SemiBold))
    val fell = FontFamily(Font(R.font.fell, FontWeight.Normal))
    val bodoniTitulo = FontFamily(Font(R.font.bodoni_titulo, FontWeight.Normal), Font(R.font.bodoni_titulo, FontWeight.SemiBold))
    val bodoni = FontFamily(Font(R.font.bodoni_texto, FontWeight.Normal), Font(R.font.bodoni_titulo, FontWeight.SemiBold))
    /** Poiret One: la línea fina y geométrica de los carteles y las marquesinas de los años veinte (títulos del Art déco). Tiene un solo peso. */
    val poiret = FontFamily(Font(R.font.poiret_titulo, FontWeight.Normal), Font(R.font.poiret_titulo, FontWeight.Medium), Font(R.font.poiret_titulo, FontWeight.SemiBold), Font(R.font.poiret_titulo, FontWeight.Bold))
    /** «Pasaje Vestigium» (Josefin Sans renombrada): geométrica de aire años veinte, para leer el texto del Art déco. */
    val pasaje = FontFamily(Font(R.font.pasaje_regular, FontWeight.Normal), Font(R.font.pasaje_regular, FontWeight.Medium), Font(R.font.pasaje_semibold, FontWeight.SemiBold), Font(R.font.pasaje_semibold, FontWeight.Bold))
    val textura = FontFamily(Font(R.font.gotica_textura, FontWeight.Normal))
    val orbita = FontFamily(Font(R.font.orbitron_medium, FontWeight.Normal), Font(R.font.orbitron_medium, FontWeight.Medium), Font(R.font.orbitron_bold, FontWeight.Bold), Font(R.font.orbitron_bold, FontWeight.SemiBold))
    val grotesk = FontFamily(Font(R.font.grotesk_regular, FontWeight.Normal), Font(R.font.grotesk_medium, FontWeight.Medium), Font(R.font.grotesk_medium, FontWeight.SemiBold))
    /** Barlow Condensed: los rótulos estrechos de los instrumentos del batiscafo (títulos del Abismo). */
    val batiscafo = FontFamily(Font(R.font.batiscafo_medium, FontWeight.Normal), Font(R.font.batiscafo_medium, FontWeight.Medium), Font(R.font.batiscafo_semibold, FontWeight.SemiBold), Font(R.font.batiscafo_semibold, FontWeight.Bold))
    /** Atkinson Hyperlegible Next: hecha para leerse con poca luz y poca vista (texto del Abismo). */
    val atkinson = FontFamily(Font(R.font.atkinson_regular, FontWeight.Normal), Font(R.font.atkinson_regular, FontWeight.Medium), Font(R.font.atkinson_semibold, FontWeight.SemiBold), Font(R.font.atkinson_semibold, FontWeight.Bold))
    val kufi = FontFamily(Font(R.font.kufi_medium, FontWeight.Normal), Font(R.font.kufi_medium, FontWeight.Medium), Font(R.font.kufi_bold, FontWeight.Bold), Font(R.font.kufi_bold, FontWeight.SemiBold))
    val amiri = FontFamily(Font(R.font.amiri_regular, FontWeight.Normal))
    /** Alegreya Sans SC, de Huerta Tipográfica: las versalitas de los títulos y rótulos de Mesoamérica, con los numerales mayas dentro. */
    val codice = FontFamily(Font(R.font.alegreya_sc_medium, FontWeight.Normal), Font(R.font.alegreya_sc_medium, FontWeight.Medium), Font(R.font.alegreya_sc_bold, FontWeight.SemiBold), Font(R.font.alegreya_sc_bold, FontWeight.Bold))
    /** Alegreya Sans: la letra de leer de Mesoamérica, humanista y abierta, también con los numerales mayas. */
    val amate = FontFamily(Font(R.font.alegreya_sans_regular, FontWeight.Normal), Font(R.font.alegreya_sans_regular, FontWeight.Medium), Font(R.font.alegreya_sans_bold, FontWeight.SemiBold), Font(R.font.alegreya_sans_bold, FontWeight.Bold))
    val filosofo = FontFamily(Font(R.font.philosopher_regular, FontWeight.Normal), Font(R.font.philosopher_bold, FontWeight.Bold), Font(R.font.philosopher_bold, FontWeight.SemiBold))
    val italianno = FontFamily(Font(R.font.italianno, FontWeight.Normal))
    val cormorant = FontFamily(Font(R.font.cormorant_regular, FontWeight.Normal), Font(R.font.cormorant_medium, FontWeight.Medium), Font(R.font.cormorant_medium, FontWeight.SemiBold))
    /** «Corsario Vestigium» (Pirata One renombrada): la letra negra de las cartas de marear y los avisos de puerto. */
    val corsario = FontFamily(Font(R.font.corsario_titulo, FontWeight.Normal))
    /** Libre Caslon Text: el Caslon (h. 1725) de los libros que se imprimían cuando zarpaban los balandros. */
    val caslon = FontFamily(Font(R.font.caslon_regular, FontWeight.Normal), Font(R.font.caslon_semibold, FontWeight.SemiBold), Font(R.font.caslon_semibold, FontWeight.Bold))
    val fraunces = FontFamily(Font(R.font.fraunces_titulo, FontWeight.Normal), Font(R.font.fraunces_titulo, FontWeight.Medium), Font(R.font.fraunces_negrita, FontWeight.SemiBold), Font(R.font.fraunces_negrita, FontWeight.Bold))
    val cinzelDeco = FontFamily(Font(R.font.cinzel_deco_regular, FontWeight.Normal), Font(R.font.cinzel_deco_bold, FontWeight.Bold))
    val almendra = FontFamily(Font(R.font.almendra_regular, FontWeight.Normal), Font(R.font.almendra_bold, FontWeight.Bold))
    val russo = FontFamily(Font(R.font.russo, FontWeight.Normal))

    // Letras de texto propias de cada tema (lote 5; ver herramientas/fuentes.py).
    /** Courier Prime: la máquina de escribir del refugio. */
    val maquina = FontFamily(Font(R.font.courier_regular, FontWeight.Normal), Font(R.font.courier_bold, FontWeight.Bold), Font(R.font.courier_bold, FontWeight.SemiBold))
    /** Cardo: la letra de los medievalistas. */
    val cardo = FontFamily(Font(R.font.cardo_regular, FontWeight.Normal), Font(R.font.cardo_bold, FontWeight.Bold), Font(R.font.cardo_bold, FontWeight.SemiBold))
    /** «Regla Vestigium» (Gentium Book Plus renombrada): el libro de la regla de la orden, para leer en párrafos. */
    val regla = FontFamily(Font(R.font.regla_regular, FontWeight.Normal), Font(R.font.regla_bold, FontWeight.Bold), Font(R.font.regla_bold, FontWeight.SemiBold))
    /** «Cruzada Vestigium» (MedievalSharp renombrada): la letra de los estandartes y las cartas de la frontera. */
    val cruzada = FontFamily(Font(R.font.cruzada_titulo, FontWeight.Normal), Font(R.font.cruzada_titulo, FontWeight.SemiBold))
    /** Barlow: la grotesca de los rótulos oficiales. */
    val barlow = FontFamily(Font(R.font.barlow_regular, FontWeight.Normal), Font(R.font.barlow_semibold, FontWeight.SemiBold))
    /** Saira: la hermana de texto del estarcido de la orden. */
    val saira = FontFamily(Font(R.font.saira_regular, FontWeight.Normal), Font(R.font.saira_semibold, FontWeight.SemiBold))
    /** «Caldera Vestigium» (Abril Fatface renombrada): la «fat face» de los carteles de ferrocarril y de las exposiciones del XIX. */
    val caldera = FontFamily(Font(R.font.caldera_titulo, FontWeight.Normal), Font(R.font.caldera_titulo, FontWeight.Medium), Font(R.font.caldera_titulo, FontWeight.SemiBold), Font(R.font.caldera_titulo, FontWeight.Bold))
    /** Bitter: egipcia de remates cuadrados, la familia de las letras de los horarios y los billetes de tren, para leer en párrafos. */
    val bitter = FontFamily(Font(R.font.bitter_regular, FontWeight.Normal), Font(R.font.bitter_regular, FontWeight.Medium), Font(R.font.bitter_semibold, FontWeight.SemiBold), Font(R.font.bitter_semibold, FontWeight.Bold))
    /** Old Standard: la letra de los periódicos del siglo XIX. */
    val gaceta = FontFamily(Font(R.font.oldstandard_regular, FontWeight.Normal), Font(R.font.oldstandard_bold, FontWeight.Bold), Font(R.font.oldstandard_bold, FontWeight.SemiBold))
    /** Crimson Pro: el libro del naturalista. */
    val crimson = FontFamily(Font(R.font.crimson_regular, FontWeight.Normal), Font(R.font.crimson_semibold, FontWeight.SemiBold))
    /** «Letrero Vestigium» (Londrina Solid renombrada): los letreros pintados a mano sobre tablas en la Ciudad verde. */
    val letrero = FontFamily(Font(R.font.letrero_titulo, FontWeight.Normal), Font(R.font.letrero_titulo, FontWeight.Medium), Font(R.font.letrero_titulo, FontWeight.SemiBold), Font(R.font.letrero_titulo, FontWeight.Bold))
    /** Overpass: la letra de las señales de carretera, para el texto de la Ciudad verde. */
    val overpass = FontFamily(Font(R.font.overpass_regular, FontWeight.Normal), Font(R.font.overpass_regular, FontWeight.Medium), Font(R.font.overpass_semibold, FontWeight.SemiBold), Font(R.font.overpass_semibold, FontWeight.Bold))
    /** «Calida Vestigium» (Lora renombrada): cálida, de cuento de Navidad. */
    val calida = FontFamily(Font(R.font.calida_regular, FontWeight.Normal), Font(R.font.calida_semibold, FontWeight.SemiBold))
    /** Alegreya: humanista caligráfica, para las crónicas de la caravana. */
    val alegreya = FontFamily(Font(R.font.alegreya_regular, FontWeight.Normal), Font(R.font.alegreya_semibold, FontWeight.SemiBold))
    /** Shippori Mincho (recortada: latino y los kanji y kana que usa el tema): los títulos de Japón Edo, de trazo de pincel grabado en madera. */
    val shippori = FontFamily(Font(R.font.shippori_titulo, FontWeight.Normal), Font(R.font.shippori_titulo, FontWeight.Medium), Font(R.font.shippori_titulo, FontWeight.SemiBold), Font(R.font.shippori_titulo, FontWeight.Bold))
    /** Zen Old Mincho (recortada igual): el texto de Japón Edo, un mincho antiguo que se lee bien en párrafos. */
    val zenMincho = FontFamily(Font(R.font.zenmincho_regular, FontWeight.Normal), Font(R.font.zenmincho_semibold, FontWeight.SemiBold), Font(R.font.zenmincho_semibold, FontWeight.Bold))
    /** «Obrera Vestigium» (PT Sans renombrada): hecha para el ruso. */
    val obrera = FontFamily(Font(R.font.obrera_regular, FontWeight.Normal), Font(R.font.obrera_bold, FontWeight.Bold), Font(R.font.obrera_bold, FontWeight.SemiBold))
    /** Fira Sans: sans con cirílico para la estepa. */
    val fira = FontFamily(Font(R.font.fira_regular, FontWeight.Normal), Font(R.font.fira_semibold, FontWeight.SemiBold))
    /** Sorts Mill Goudy: libro antiguo para la capilla. */
    val goudy = FontFamily(Font(R.font.goudy_regular, FontWeight.Normal))
    /** «Ciudadana Vestigium» (Libre Baskerville renombrada): la letra del siglo de la Revolución. */
    val ciudadana = FontFamily(Font(R.font.ciudadana_regular, FontWeight.Normal), Font(R.font.ciudadana_semibold, FontWeight.SemiBold))
    /** Vollkorn: el libro de crónicas de las Tierras Antiguas. */
    val vollkorn = FontFamily(Font(R.font.vollkorn_regular, FontWeight.Normal), Font(R.font.vollkorn_semibold, FontWeight.SemiBold))
    /** «Camino Vestigium» (Uncial Antiqua renombrada): títulos de las Tierras Antiguas. */
    val camino = FontFamily(Font(R.font.camino_titulo, FontWeight.Normal))
    /** Amatic SC: los títulos de la Prehistoria, angostos y a mano alzada, como trazos de carbón en la pared. */
    val trazo = FontFamily(Font(R.font.amatic_regular, FontWeight.Normal), Font(R.font.amatic_regular, FontWeight.Medium), Font(R.font.amatic_bold, FontWeight.SemiBold), Font(R.font.amatic_bold, FontWeight.Bold))
    /** «Abrigo Vestigium» (Andika renombrada, hecha para quien aprende a leer): el texto de la Prehistoria. */
    val abrigo = FontFamily(Font(R.font.abrigo_regular, FontWeight.Normal), Font(R.font.abrigo_regular, FontWeight.Medium), Font(R.font.abrigo_bold, FontWeight.SemiBold), Font(R.font.abrigo_bold, FontWeight.Bold))
    /** «Convencion Vestigium» (Playfair Display renombrada): los carteles de la Convención. */
    val convencion = FontFamily(Font(R.font.convencion_titulo, FontWeight.Normal), Font(R.font.convencion_negrita, FontWeight.Bold), Font(R.font.convencion_negrita, FontWeight.SemiBold))
}

/** Juegos de color para gráficas: bajo, medio, alto y el color fuerte (secuencial). */
fun juegoTonos(tema: TemaId, oscuro: Boolean): List<Color> = when (tema) {
    TemaId.ROMANO -> if (oscuro) listOf(0xFFA63A4D, 0xFF2A2F34, 0xFF3FA393, 0xFFD2AE5A) else listOf(0xFF9E3445, 0xFFE4E2DA, 0xFF2D7A6F, 0xFFB8892B)
    // Del rojo pompeyano de las fachadas al verde de las persianas, pasando por el travertino; fuerte, la ocra.
    TemaId.URBE -> if (oscuro) listOf(0xFFE07A52, 0xFF2B2420, 0xFF8DB596, 0xFFE3C07A) else listOf(0xFFA8432A, 0xFFE6D9BF, 0xFF3D5E45, 0xFFB98322)
    TemaId.CIBER -> listOf(0xFF2C6F7A, 0xFF0B191C, 0xFF00E5FF, 0xFFC8FBFF)
    TemaId.NEON -> listOf(0xFFFFB238, 0xFF221729, 0xFFFF3D9A, 0xFF8CFF5A)
    TemaId.HELENO -> if (oscuro) listOf(0xFFB04A6A, 0xFF2A2440, 0xFF5FA8D8, 0xFFD8B45C) else listOf(0xFF8E2C48, 0xFFE9E3D6, 0xFF1F6E9C, 0xFFA27B22)
    // Lo malo en cornalina, lo neutro en papiro y lo bueno en el verde de la fayenza (el verde «wadj» del papiro vivo).
    TemaId.EGIPTO -> if (oscuro) listOf(0xFFD9653E, 0xFF2C2218, 0xFF4FB8A6, 0xFFE3B341) else listOf(0xFFB0441E, 0xFFE3D3A2, 0xFF1F7A6C, 0xFF9A7212)
    TemaId.MEDIEVAL -> if (oscuro) listOf(0xFFC9473B, 0xFF2A2016, 0xFF8DA5E0, 0xFFD5A84A) else listOf(0xFF9E1B1B, 0xFFE5D6B4, 0xFF1F3F8F, 0xFFA97C1E)
    TemaId.TEMPLARIO -> if (oscuro) listOf(0xFFD0453A, 0xFF262219, 0xFF9AA8B4, 0xFFDAAE68) else listOf(0xFFA8181E, 0xFFE2D6BC, 0xFF46525D, 0xFFA2763A)
    TemaId.DISTOPIA -> if (oscuro) listOf(0xFFE0262F, 0xFF2A2C2E, 0xFFCFCFC8, 0xFFE0262F) else listOf(0xFFB3121B, 0xFFCFCBC0, 0xFF2E3B44, 0xFFB3121B)
    TemaId.PSICODELIA -> if (oscuro) listOf(0xFFC9F04A, 0xFF251935, 0xFFFF5CBE, 0xFFAE91FF) else listOf(0xFFB0246A, 0xFFE6DED2, 0xFF2E7344, 0xFFA84B0A)
    TemaId.NOUVEAU -> if (oscuro) listOf(0xFFBFA6DE, 0xFF23282C, 0xFFE8C46E, 0xFFE8C46E) else listOf(0xFF4B6A4E, 0xFFE2D8C0, 0xFF6D4C82, 0xFF6D4C82)
    // Del verde del roble al oro del torques, sobre el barro; de noche, del roble bajo la luna a la hoguera.
    TemaId.GALIA -> if (oscuro) listOf(0xFFA9C795, 0xFF212A20, 0xFFEBA53F, 0xFFEBA53F) else listOf(0xFF3E5F24, 0xFFD9D0B0, 0xFF7E590C, 0xFF7E590C)
    // Del azul del lago al oro del mundo visible, sobre la caliza; de noche, del lago bajo la luna a la llama.
    TemaId.ARCONTES -> if (oscuro) listOf(0xFF86BBCB, 0xFF1C2038, 0xFFE9B04F, 0xFFE9B04F) else listOf(0xFF2B5B6C, 0xFFE3D4AF, 0xFF87590F, 0xFF87590F)
    // Del verde turquesa del vidrio grabado al ámbar de las lámparas, sobre la consola; fuerte, el ámbar encendido.
    TemaId.FRENTE -> if (oscuro) listOf(0xFF6FD1B4, 0xFF1D2A26, 0xFFEE9A4A, 0xFFF2A33A) else listOf(0xFF3E8C76, 0xFFC9CBC1, 0xFFB5561C, 0xFFB5561C)
    TemaId.REFUGIO -> if (oscuro) listOf(0xFFFFB23F, 0xFF112016, 0xFF3DFF7F, 0xFF3DFF7F) else listOf(0xFFD9572B, 0xFFE6DAB8, 0xFF1C6E6A, 0xFF1C6E6A)
    TemaId.ORDEN -> if (oscuro) listOf(0xFFD0333B, 0xFF262A30, 0xFF8FB3C8, 0xFFD6B25A) else listOf(0xFF9E1B22, 0xFFD3D7DC, 0xFF2F4858, 0xFF7E6219)
    // Del ladrillo (bajo) al cardenillo (alto), pasando por el papel de plano o el hollín; fuerte, el latón.
    TemaId.VAPOR -> if (oscuro) listOf(0xFFE27A55, 0xFF29231B, 0xFF74B8A4, 0xFFDBA641) else listOf(0xFF9C3D24, 0xFFDCCEAF, 0xFF2F6B5E, 0xFF8A5A14)
    TemaId.LABORATORIO -> if (oscuro) listOf(0xFFFF7A9A, 0xFF18222F, 0xFF3CD2E5, 0xFF3CD2E5) else listOf(0xFFC0466A, 0xFFE6EDF2, 0xFF0B8FA1, 0xFF0B8FA1)
    TemaId.COLONOS -> if (oscuro) listOf(0xFFE07A62, 0xFF1E2838, 0xFF8FB3E0, 0xFFE3C27A) else listOf(0xFFA23B2A, 0xFFE7DDC8, 0xFF1F3A5F, 0xFF7A5A2E)
    TemaId.NAPOLEON -> if (oscuro) listOf(0xFFE05A6A, 0xFF1B2550, 0xFF9DB4FF, 0xFFD9B25B) else listOf(0xFFA3172E, 0xFFEAE1CB, 0xFF1E3A8A, 0xFFB8892B)
    TemaId.DECO -> if (oscuro) listOf(0xFFE48A6E, 0xFF201C15, 0xFF5FB59A, 0xFFD9B44A) else listOf(0xFFB5523B, 0xFFE8DEC6, 0xFF1F6B57, 0xFF84610F)
    TemaId.BOTANICO -> if (oscuro) listOf(0xFFE09A5E, 0xFF2A251B, 0xFFA9C27A, 0xFF6FC2B0) else listOf(0xFF8C4A22, 0xFFE3D9C0, 0xFF3F5A2C, 0xFF2E5E5A)
    TemaId.RUINAS -> if (oscuro) listOf(0xFFE08A55, 0xFF212923, 0xFF8FCB6A, 0xFFE9C25A) else listOf(0xFFA34A1E, 0xFFD6D6CC, 0xFF3E6B2A, 0xFFB57A0E)
    TemaId.NAVIDAD -> if (oscuro) listOf(0xFFE5484D, 0xFF1C3125, 0xFF66BB6A, 0xFFF2C94C) else listOf(0xFFB71C1C, 0xFFECE4D6, 0xFF1B5E20, 0xFFC9A227)
    TemaId.SEDA -> if (oscuro) listOf(0xFFE26A50, 0xFF1F2846, 0xFF4FC3C3, 0xFFE0B04F) else listOf(0xFFC0392B, 0xFFEADFC3, 0xFF23408E, 0xFF1A8C8C)
    TemaId.EDO -> if (oscuro) listOf(0xFFEF7A55, 0xFF23252C, 0xFF92ABD8, 0xFFE3C77A) else listOf(0xFF1E3A5F, 0xFFE7DFCC, 0xFFC9442E, 0xFF4F7146)
    TemaId.URSS -> if (oscuro) listOf(0xFFE5252F, 0xFF262020, 0xFFE8D9B5, 0xFFE5252F) else listOf(0xFFC1121F, 0xFFE3D6B8, 0xFF1D1D1B, 0xFFC1121F)
    TemaId.GOTICO -> if (oscuro) listOf(0xFFE0405E, 0xFF1A2356, 0xFF5C8DFF, 0xFFE2B34A) else listOf(0xFFB3122E, 0xFFE2D9C6, 0xFF1F3A9E, 0xFFB8892B)
    TemaId.ARCANO -> if (oscuro) listOf(0xFFC98472, 0xFF182622, 0xFF7DBBA4, 0xFFE6D58C) else listOf(0xFF7A2C24, 0xFFD8CCAF, 0xFF2D5446, 0xFF6A4B26)
    TemaId.ESPACIO -> if (oscuro) listOf(0xFFFF8A65, 0xFF121A31, 0xFF8AB4FF, 0xFFC59BFF) else listOf(0xFFE8601C, 0xFFE1E6EF, 0xFF1B3A8C, 0xFF6B4FD6)
    TemaId.ABISMO -> if (oscuro) listOf(0xFFE29BFF, 0xFF0A1A26, 0xFF5CF2C6, 0xFF3FA9FF) else listOf(0xFFC0563F, 0xFFD3E7EF, 0xFF0A5C8C, 0xFF0F8A86)
    TemaId.ANDALUS -> if (oscuro) listOf(0xFFE07A5F, 0xFF18302D, 0xFF4FC1A6, 0xFFE0B65A) else listOf(0xFFB5432A, 0xFFE9DEC6, 0xFF1E6B5C, 0xFF2A4F9E)
    TemaId.MESO -> if (oscuro) listOf(0xFFE8674D, 0xFF1F2829, 0xFF63C5DD, 0xFF6FCB8F) else listOf(0xFFA3301E, 0xFFDEC9A2, 0xFF2C7F9C, 0xFF2F7D57)
    TemaId.MONGOL -> if (oscuro) listOf(0xFFFF7A59, 0xFF18263F, 0xFF6FB1FF, 0xFFF2C14E) else listOf(0xFFC2412D, 0xFFE6DFCF, 0xFF1F5FA8, 0xFFC48A1E)
    TemaId.RENACIMIENTO -> if (oscuro) listOf(0xFFE08A5E, 0xFF302318, 0xFF9EC0E0, 0xFFD9B566) else listOf(0xFF8C3B1E, 0xFFE6D6B0, 0xFF2F4F6F, 0xFF9C7A2E)
    TemaId.PIRATA -> if (oscuro) listOf(0xFFD6AA4C, 0xFF25201A, 0xFF7DBFB6, 0xFFE47B4E) else listOf(0xFF1E5157, 0xFFD9CBA6, 0xFF85621A, 0xFF9A2A1C)
    TemaId.REVOLUCION -> if (oscuro) listOf(0xFFE5525E, 0xFF25282F, 0xFF8FAEE8, 0xFF8CC08A) else listOf(0xFFB22234, 0xFFE6DDC8, 0xFF1F3A6E, 0xFF3F6B3A)
    TemaId.ANTIGUAS -> if (oscuro) listOf(0xFFE06A72, 0xFF2A2B2F, 0xFF8CC79A, 0xFFD9BC6A) else listOf(0xFF8E1B24, 0xFFDCD5C3, 0xFF2E5A3E, 0xFF9A7B2E)
    TemaId.CUEVA -> if (oscuro) listOf(0xFFE8804F, 0xFF2D2219, 0xFFDCC9A8, 0xFFF4C76E) else listOf(0xFFA2401F, 0xFFE0D0B6, 0xFF3B302A, 0xFFB07418)   // ocre rojo, caliza, carbón y ocre amarillo
    TemaId.BASICO -> if (oscuro) listOf(0xFFE8817D, 0xFF2A2D33, 0xFF8DB4F0, 0xFF9DBDF0) else listOf(0xFFC0504D, 0xFFE6E8EC, 0xFF2F5D9A, 0xFF2F5D9A)   // rojo apagado, gris y el azul del tema
}.map { Color(it) }
