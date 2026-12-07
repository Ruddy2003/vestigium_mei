package io.github.ruddy2003.vestigium.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import io.github.ruddy2003.vestigium.base.R

// Lo de ui/Tema.kt (que sigue en :app) que usan los muebles y la base: las letras de los temas, los tonos del tema Básico,
// esOscuro y los números y nombres de Romano y de Urbe. Se mudaron tal cual a :base en la fase 2 de los módulos (dic 2026);
// el resto del tema (los esquemas, TemaVestigium, el modo oscuro, la vista previa) lee la configuración de la app y se quedó.

/**
 * Dirección visual: una inscripción romana leída en un editor de código.
 * De día, mármol de Carrara con pórfido imperial y bronce verde; de noche, basalto con oro, como una terminal tallada.
 * Cinzel (capitales lapidarias) para títulos, IBM Plex Mono para datos y claves, IBM Plex Sans para leer.
 */
object Letra {
    val inscripcion = FontFamily(Font(R.font.cinzel_regular, FontWeight.Normal), Font(R.font.cinzel_semibold, FontWeight.SemiBold))
    val codigo = FontFamily(Font(R.font.plex_mono_regular, FontWeight.Normal), Font(R.font.plex_mono_medium, FontWeight.Medium), Font(R.font.plex_mono_semibold, FontWeight.SemiBold))
    val texto = FontFamily(Font(R.font.plex_sans_regular, FontWeight.Normal), Font(R.font.plex_sans_medium, FontWeight.Medium), Font(R.font.plex_sans_semibold, FontWeight.SemiBold))
    /** EB Garamond: tiene griego politónico, para el tema helénico. */
    val garamond = FontFamily(Font(R.font.garamond_regular, FontWeight.Normal), Font(R.font.garamond_medium, FontWeight.Medium), Font(R.font.garamond_semibold, FontWeight.SemiBold))
    /** El Messiri, de un tipógrafo egipcio: los títulos del tema Egipto (no trae jeroglíficos; esos los pone la letra del sistema). */
    val messiri = FontFamily(Font(R.font.messiri_medium, FontWeight.Normal), Font(R.font.messiri_medium, FontWeight.Medium), Font(R.font.messiri_bold, FontWeight.SemiBold), Font(R.font.messiri_bold, FontWeight.Bold))
    /** Escriba (Gentium Book Plus renombrada): el texto del tema Egipto, con las letras de la transliteración egiptológica (ꜣ, ꜥ, ḥ, š…). */
    val escriba = FontFamily(Font(R.font.escriba_regular, FontWeight.Normal), Font(R.font.escriba_bold, FontWeight.SemiBold), Font(R.font.escriba_bold, FontWeight.Bold))
    /** Share Tech Mono: rótulos de consola para el tema Terminal. */
    val terminal = FontFamily(Font(R.font.sharetech_mono, FontWeight.Normal))
    /** Chakra Petch: la letra cuadrada de los letreros de Ciudad neón. */
    val letrero = FontFamily(Font(R.font.chakra_regular, FontWeight.Normal), Font(R.font.chakra_semibold, FontWeight.SemiBold))
    /** Titillium Web (de la Academia de Bellas Artes de Urbino): la letra de las placas y los letreros de Roma de hoy. */
    val placa = FontFamily(Font(R.font.titillium_regular, FontWeight.Normal), Font(R.font.titillium_semibold, FontWeight.Medium), Font(R.font.titillium_semibold, FontWeight.SemiBold), Font(R.font.titillium_bold, FontWeight.Bold))
    /** Newsreader: letra de periódico para leer párrafos, como el diario que se compra en el quiosco de la esquina. */
    val cronaca = FontFamily(Font(R.font.newsreader_regular, FontWeight.Normal), Font(R.font.newsreader_semibold, FontWeight.Medium), Font(R.font.newsreader_semibold, FontWeight.SemiBold))
    /** Spectral: los títulos del horror cósmico, una serifa de libro antiguo hecha para la pantalla. */
    val spectral = FontFamily(Font(R.font.spectral_medium, FontWeight.Normal), Font(R.font.spectral_medium, FontWeight.Medium), Font(R.font.spectral_medium, FontWeight.SemiBold))
    /** La cursiva de Spectral: la mano del archivista en las notas al margen, los sellos y las cartas. */
    val spectralCursiva = FontFamily(Font(R.font.spectral_cursiva, FontWeight.Normal), Font(R.font.spectral_cursiva, FontWeight.Medium))
    /** Castoro: la letra de leer los legajos del archivo. */
    val castoro = FontFamily(Font(R.font.castoro_regular, FontWeight.Normal), Font(R.font.castoro_semibold, FontWeight.SemiBold), Font(R.font.castoro_semibold, FontWeight.Bold))
}

/** Los tonos de un modo del tema Básico (ver [PaletaBasica]). */
class TonosBasicos(
    val fondo: Color, val superficie: Color, val variante: Color,
    val contenedorBajo: Color, val contenedor: Color, val contenedorAlto: Color, val contenedorMasAlto: Color, val contenedorMasBajo: Color,
    val texto: Color, val tenue: Color, val borde: Color, val bordeSuave: Color,
    val acento: Color, val sobreAcento: Color, val acentoSuave: Color, val sobreAcentoSuave: Color,
    val secundario: Color, val sobreSecundario: Color, val secundarioSuave: Color,
    val terciario: Color, val sobreTerciario: Color, val error: Color, val sobreError: Color,
)

/**
 * Los colores del tema Básico: grises neutros con un acento azul sobrio, en claro y en oscuro. Todo el texto pasa WCAG AA
 * (4.5:1 o más) sobre su fondo: el texto sobre el fondo da 15.9:1 en claro y 14.7:1 en oscuro; el tenue, 7.7:1 y 8.2:1;
 * el azul, 6.3:1 y 9.7:1. Los usan su esquema ([basicoClaro], [basicoOscuro]) y sus piezas planas (la biblioteca, el
 * Ideario, los logros y las piezas comunes), que no reciben el esquema.
 */
object PaletaBasica {
    val claro = TonosBasicos(
        fondo = Color(0xFFF7F8FA), superficie = Color(0xFFFFFFFF), variante = Color(0xFFE9ECF0),
        contenedorBajo = Color(0xFFF4F5F7), contenedor = Color(0xFFF0F2F5), contenedorAlto = Color(0xFFE9ECF0), contenedorMasAlto = Color(0xFFE3E6EA), contenedorMasBajo = Color(0xFFFFFFFF),
        texto = Color(0xFF1B1D21), tenue = Color(0xFF4A5059), borde = Color(0xFF868D97), bordeSuave = Color(0xFFCDD2D9),
        acento = Color(0xFF2F5D9A), sobreAcento = Color(0xFFFFFFFF), acentoSuave = Color(0xFFDCE6F5), sobreAcentoSuave = Color(0xFF0F2747),
        secundario = Color(0xFF545E6B), sobreSecundario = Color(0xFFFFFFFF), secundarioSuave = Color(0xFFE1E5EB),
        terciario = Color(0xFF2E6E6A), sobreTerciario = Color(0xFFFFFFFF), error = Color(0xFFB3261E), sobreError = Color(0xFFFFFFFF),
    )
    val oscuro = TonosBasicos(
        fondo = Color(0xFF121316), superficie = Color(0xFF1A1C20), variante = Color(0xFF26292E),
        contenedorBajo = Color(0xFF17191C), contenedor = Color(0xFF1E2024), contenedorAlto = Color(0xFF26292E), contenedorMasAlto = Color(0xFF2E3136), contenedorMasBajo = Color(0xFF0E0F11),
        texto = Color(0xFFE3E5E9), tenue = Color(0xFFA7ADB6), borde = Color(0xFF8C929B), bordeSuave = Color(0xFF3A3F46),
        acento = Color(0xFF9DBDF0), sobreAcento = Color(0xFF0D2240), acentoSuave = Color(0xFF243A5C), sobreAcentoSuave = Color(0xFFDCE6F5),
        secundario = Color(0xFFB4BCC7), sobreSecundario = Color(0xFF1E242C), secundarioSuave = Color(0xFF30363F),
        terciario = Color(0xFF86C9C3), sobreTerciario = Color(0xFF0B2A28), error = Color(0xFFF2B8B5), sobreError = Color(0xFF601410),
    )

    fun de(oscuro: Boolean): TonosBasicos = if (oscuro) this.oscuro else claro
}

@Composable
fun esOscuro(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f

/** Numerales romanos y nombres latinos de cada parte de la app. */
object Romano {
    fun de(n: Int): String {
        if (n <= 0) return "N"
        val v = intArrayOf(1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1)
        val s = arrayOf("M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I")
        var x = n; val sb = StringBuilder()
        for (i in v.indices) while (x >= v[i]) { sb.append(s[i]); x -= v[i] }
        return sb.toString()
    }
    fun fecha(iso: String): String {
        val p = iso.split("-")
        return if (p.size < 3) iso else "${de(p[2].toInt())} · ${de(p[1].toInt())} · ${de(p[0].toInt())}"
    }

    private val LATIN = mapOf(
        "Mundo" to "ORBIS TERRARVM", "Patrimonio Mundial" to "MIRABILIA MVNDI", "Mapa para rascar" to "ORBIS PICTVS", "Ciudades visitadas" to "CIVITATES",
        "Biblioteca de sueños" to "LIBRI SOMNIORVM", "Cartas" to "EPISTVLAE", "Carta" to "EPISTVLA", "Conocerte" to "DE TE", "Brújula política" to "RES PVBLICA", "Mapas" to "TABVLAE ORBIS", "Salud" to "VALETVDO", "Tus apps" to "INSTRVMENTA", "Otras vidas" to "ALIAE VITAE", "Logros" to "PALMAE", "Tu año en historias" to "ANNVS TVVS", "Te moviste" to "MOTVS", "Dormiste" to "SOMNVS", "Tu ánimo" to "ANIMVS", "Tu gente" to "HOMINES", "Lo que leíste y viste" to "CVLTVRA", "Lo que escuchaste" to "MVSICA", "Comida y fuerza" to "CORPVS", "Tu pantalla" to "TELEPHONVM", "Tu dinero" to "PECVNIA", "Lo más común" to "VSITATVM", "Único y curioso" to "MIRABILIA", "Tus medallas" to "PALMAE", "Tu arquetipo" to "TYPVS", "La palabra de tu año" to "VERBVM ANNI", "Anoche" to "HAC NOCTE", "Listas para abrir" to "APERIENDAE", "A otras personas" to "AD ALIOS", "Del pasado" to "EX PRAETERITO", "Tus mapas" to "TABVLAE", "Tus calles" to "VIAE", "Tú" to "TV", "Con quién vives" to "CONTVBERNIVM", "A quién ves más" to "FAMILIARES", "Pareja" to "CONIVX", "A qué te dedicas" to "OPVS", "Tus costumbres" to "MORES", "Lo que está pasando en tu vida" to "TEMPVS PRAESENS", "Cómo ha cambiado" to "MVTATIONES", "Tu brújula" to "PYXIS", "Los cinco ejes" to "QVINQVE AXES", "Qué cambió" to "QVID MVTATVM", "Lo que viviste cada año" to "ANNALES", "¿Para quién?" to "CVI?", "La carta" to "EPISTVLA", "Donde más has estado" to "VBI MAXIME",
        "Día" to "DIES", "Momentos" to "MOMENTA", "Gastos" to "SVMPTVS", "Explorar" to "EXPLORATIO", "Más" to "CETERA",
        "Hábitos" to "CONSVETVDINES", "Cartas al futuro" to "EPISTVLAE", "Experimentos personales" to "EXPERIMENTA",
        "Cómo leer tus datos" to "DOCTRINA", "Guía científica" to "DOCTRINA", "Cuestionarios" to "QVAESTIONES", "Prueba de reacción" to "CELERITAS",
        "Lugares" to "LOCA", "Datos" to "TABVLARIVM", "Permisos y sensores" to "SENSVS", "Ajustes" to "ORDINATIO",
        "Reportes" to "RELATIONES", "Bienvenido" to "SALVE", "Calendario" to "CALENDARIVM", "Escalada" to "ASCENSVS",
        "Obras" to "OPERA", "Tu año" to "ANNVS", "Privacidad" to "SECRETVM",
        // Secciones
        "Sueño" to "SOMNVS", "Contexto" to "CONTEXTVS", "Hitos" to "MEMORABILIA", "Episodios" to "CASVS", "Ánimo y cuerpo" to "ANIMVS ET CORPVS",
        "Lectura del día" to "LECTIO DIEI", "Lo mejor y lo peor" to "OPTIMVM ET PESSIMVM", "Medicamentos" to "MEDICAMENTA",
        "Seguimiento privado" to "ARCANVM", "Diario" to "DIARIVM", "Predicción" to "PRAESAGIVM", "Momentos de este día" to "MOMENTA DIEI",
        "Este día hace un año" to "ANTE ANNVM", "Lo que registró el teléfono" to "VESTIGIA", "Registrar" to "SCRIBERE",
        "Ahora mismo estoy…" to "NVNC", "Últimos 30 días" to "TRIGINTA DIES", "Cobertura" to "CONSTANTIA",
        "Cruzar dos variables" to "COMPARATIO", "Las relaciones más marcadas" to "NEXVS", "¿Qué tan bien te conoces?" to "NOSCE TE IPSVM",
        "A qué hora aparecen tus emociones" to "HORAE", "Personas, temas e hitos" to "PERSONAE", "Lugares y ánimo" to "LOCA ET ANIMVS",
        "Medir" to "METIRI", "Entenderte" to "INTELLEGERE", "Sistema" to "MACHINA", "Mapa emocional" to "MAPPA",
        "Tus lugares" to "LOCA TVA", "Marcar dónde estoy ahora" to "HIC ET NVNC", "Resultado" to "EXITVS", "Historial" to "ANNALES",
        "Exportar" to "EXPORTARE", "Importar" to "IMPORTARE", "Respaldo automático" to "CVSTODIA", "Google Drive" to "ARCA",
        "Etiquetas equivalentes" to "AEQVIVALENTIA", "Categorías de gasto" to "GENERA", "Resumen" to "SVMMA",
        "Avisos" to "MONITA", "Ubicación" to "LOCVS", "Cuerpo" to "CORPVS", "Teléfono" to "TELEPHONVM", "Entorno" to "AMBITVS",
        "Generar ahora" to "FACERE", "Nuevo experimento" to "NOVVM", "Escribir una carta" to "SCRIBERE", "Selladas" to "SIGNATAE",
        "Activos" to "ACTIVAE", "Archivados" to "ARCHIVVM", "Disponibles" to "PARATA", "Cómo leer tus datos" to "LEGERE",
        "Marcos y referencias" to "FONTES", "Clima" to "CAELVM",
        "Fotos del día" to "IMAGINES", "Mapa" to "MAPPA", "Sesiones" to "EXERCITATIONES", "Nueva sesión" to "NOVA EXERCITATIO",
        "Progreso" to "PROGRESSVS", "Bloques" to "SAXA", "Cómo te sentiste" to "AFFECTVS", "Libros" to "LIBRI", "Películas" to "PELLICVLAE",
        "Series" to "SERIES", "Juegos" to "LVDI", "Leyendo ahora" to "IN MANIBVS", "Terminados" to "PERFECTA", "Pendientes" to "EXPECTANTIA",
        "Mes por mes" to "MENSES", "El año en píxeles" to "ANNVS IN PVNCTIS", "Lo más frecuente" to "FREQVENTISSIMA", "Este mes" to "HIC MENSIS",
        "Ir a una fecha" to "SALTVS", "Sincronizar" to "SYNCHRONIA", "Notificaciones y música" to "SONI", "Galería y agenda" to "IMAGINES ET FASTI",
        "Movimiento" to "MOTVS", "Música" to "MVSICA", "Agenda" to "FASTI", "Escuchado hoy" to "AVDITA", "Capas" to "STRATA",
        "Rutas del día" to "ITINERA", "Widgets" to "TABELLAE",
        "Tablero" to "TABVLA", "Tu día" to "HORAE DIEI", "Tu día en 24 horas" to "HORAE DIEI", "Te falta hoy" to "RELIQVA", "Datos que faltan" to "LACVNAE",
        "Tema" to "SPECIES", "Recordatorios" to "MONITIONES", "Resumen semanal" to "HEBDOMAS", "Totales" to "SVMMA OMNIVM",
        "Gimnasio" to "ROBVR", "Análisis" to "ANALYSIS", "Buscar" to "QVAERERE", "Cifras" to "NVMERI", "Momentos de la semana" to "MOMENTA HEBDOMADIS",
        "Llenar el día" to "ACTA DIVRNA", "La noche pasada" to "NOX", "Entender" to "INTELLEGERE", "Registros especiales" to "TABVLAE", "Apariencia" to "SPECIES", "Avisos y recordatorios" to "MONITIONES", "Biblioteca del diario" to "LIBRI DIERVM", "Entrada" to "PAGINA", "Hoy" to "HODIE", "Línea de tiempo" to "ORDO TEMPORVM", "Ahora mismo estoy…" to "NVNC",
    )
    fun latin(titulo: String): String? = io.github.ruddy2003.vestigium.ui.nombres.NombresCompletos.de(TemaId.ROMANO, titulo) ?: LATIN[titulo] ?: NombresNuevos.de(TemaId.ROMANO, titulo)

    val MESES = listOf("IANVARIVS", "FEBRVARIVS", "MARTIVS", "APRILIS", "MAIVS", "IVNIVS", "IVLIVS", "AVGVSTVS", "SEPTEMBER", "OCTOBER", "NOVEMBER", "DECEMBER")
    /** Días de la semana romanos, de lunes a domingo: de ahí vienen lunes (Lunae), martes (Martis), miércoles (Mercurii)… */
    val SEMANA = listOf("LVN", "MAR", "MER", "IOV", "VEN", "SAT", "SOL")

    fun mes(n: Int): String = MESES[(n - 1).coerceIn(0, 11)]

    /** Calendas (día 1), Nonas (5 o 7) e Idus (13 o 15): en marzo, mayo, julio y octubre caen más tarde. */
    fun marca(fecha: String): String? {
        val p = fecha.split("-"); if (p.size < 3) return null
        val m = p[1].toInt(); val d = p[2].toInt()
        val tarde = m == 3 || m == 5 || m == 7 || m == 10
        return when (d) {
            1 -> "KAL"
            (if (tarde) 7 else 5) -> "NON"
            (if (tarde) 15 else 13) -> "ID"
            else -> null
        }
    }
}

/**
 * La Roma de hoy (tema «urbe»): la fecha en italiano con el año contado desde la fundación de la ciudad, los números de
 * los portales, los meses y los días como en los letreros, los 22 rioni del centro y las fiestas de la ciudad.
 * Los numerales romanos (del año de la fundación y de los rioni) salen de [Romano.de].
 */
object Urbe {
    /** El número del portal, como en las placas de travertino de las casas: «n. 17». */
    fun numero(n: Int): String = if (n in 1..9999) "n. $n" else "$n"

    /**
     * El año desde la fundación de Roma (ab Urbe condita), en la cuenta de Varrón: el 1 d. C. es el 754 AUC, así que se suma
     * 753. Se cuenta por años civiles, como en las fechas de las placas modernas; la fiesta del 21 de abril no lo cambia.
     */
    fun auc(anio: Int): Int = anio + 753

    val MESI = listOf("gennaio", "febbraio", "marzo", "aprile", "maggio", "giugno", "luglio", "agosto", "settembre", "ottobre", "novembre", "dicembre")
    private val GIORNI = listOf("lunedì", "martedì", "mercoledì", "giovedì", "venerdì", "sabato", "domenica")

    /** Los días, en dos letras, como en los horarios de las tiendas y de los autobuses. */
    val SEMANA = listOf("LU", "MA", "ME", "GI", "VE", "SA", "DO")

    /** «Roma, sabato 17 ottobre 2026 · AUC MMDCCLXXIX». */
    fun fecha(iso: String): String = runCatching {
        val d = io.github.ruddy2003.vestigium.data.Fechas.parse(iso)
        "Roma, ${GIORNI[d.dayOfWeek.value - 1]} ${if (d.dayOfMonth == 1) "1º" else d.dayOfMonth} ${MESI[d.monthValue - 1]} ${d.year} · AUC ${Romano.de(auc(d.year))}"
    }.getOrDefault(iso)

    /** El mes en mayúsculas, como en las placas: «OTTOBRE 2026». */
    fun mes(n: Int, anio: Int? = null): String = MESI[(n - 1).coerceIn(0, 11)].uppercase() + (anio?.let { " $it" } ?: "")

    /** Los 22 rioni del centro de Roma, en su orden oficial (el número va en romanos en las placas: «R. XIII TRASTEVERE»). */
    val RIONI = listOf("Monti", "Trevi", "Colonna", "Campo Marzio", "Ponte", "Parione", "Regola", "Sant'Eustachio", "Pigna", "Campitelli",
        "Sant'Angelo", "Ripa", "Trastevere", "Borgo", "Esquilino", "Ludovisi", "Sallustiano", "Castro Pretorio", "Celio", "Testaccio",
        "San Saba", "Prati")

    /** «R. XIII · TRASTEVERE»: el rione [n] (de 1 a 22). */
    fun rione(n: Int): String {
        val i = Math.floorMod(n - 1, RIONI.size)
        return "R. ${Romano.de(i + 1)} · ${RIONI[i].uppercase()}"
    }

    /**
     * Las fiestas de la ciudad: el Natale di Roma (21 de abril), los santos patronos Pedro y Pablo (29 de junio), la
     * nieve de Santa Maria Maggiore (5 de agosto), la brecha de Porta Pia (20 de septiembre de 1870) y las fiestas de toda Italia.
     */
    private val FIESTAS = mapOf(
        "01-01" to "Capodanno", "01-06" to "Befana", "01-17" to "S. Antonio", "04-21" to "Natale Urbe", "04-25" to "Liberazione",
        "05-01" to "1º maggio", "06-02" to "Repubblica", "06-29" to "Ss. Pietro", "08-05" to "Neve", "08-15" to "Ferragosto",
        "09-20" to "Porta Pia", "11-01" to "Ognissanti", "12-08" to "Immacolata", "12-25" to "Natale",
    )

    fun marca(fecha: String): String? = FIESTAS[fecha.takeLast(5)]
}
