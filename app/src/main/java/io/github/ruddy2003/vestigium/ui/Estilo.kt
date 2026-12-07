package io.github.ruddy2003.vestigium.ui

import io.github.ruddy2003.vestigium.data.porNumero

import io.github.ruddy2003.vestigium.data.Fechas
import io.github.ruddy2003.vestigium.data.Repo
import io.github.ruddy2003.vestigium.ui.nombres.NombresPsicodelia
import java.text.Normalizer

/**
 * Lo que cambia con el tema además de los colores: cómo se nombran las pantallas y secciones,
 * cómo se escriben números y fechas, y los pequeños rótulos. Lee el tema de la configuración,
 * así que cualquier pantalla se redibuja sola al cambiarlo.
 */
object Estilo {
    val tema: TemaId get() = Repo.config.tema.let { id -> TemaId.entries.firstOrNull { it.id == id } ?: if (id == "muertos") TemaId.BOTANICO else TemaId.ROMANO }

    private fun slug(s: String) = Normalizer.normalize(s.lowercase(), Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "")
        .replace(Regex("[^a-z0-9]+"), "_").trim('_')

    /** Número de expediente o de protocolo estable para cada pantalla (no cambia entre aperturas). */
    private fun folio(s: String, desde: Int, rango: Int) = (s.hashCode() and 0x7fffffff) % rango + desde

    /** Prefijo de los comentarios (la línea pequeña bajo los títulos). */
    val comentario: String get() = when (tema) {
        TemaId.ROMANO -> "// "
        TemaId.URBE -> "‖ "
        TemaId.CIBER -> "# "
        TemaId.NEON -> "⌁ "
        TemaId.HELENO -> "∴ "
        TemaId.EGIPTO -> "☥ "
        TemaId.MEDIEVAL -> "¶ "
        TemaId.TEMPLARIO -> "☩ "
        TemaId.DISTOPIA -> "▪ "
        TemaId.PSICODELIA -> "◉ "          // el disco del día, el emblema de las dos caras
        TemaId.NOUVEAU -> "• "          // el punto de las listas de los almanaques
        TemaId.GALIA -> "› "
        TemaId.ARCONTES -> "◌ "        // un círculo de puntos: una de las esferas del cielo
        TemaId.FRENTE -> "+ "          // la cruz de la retícula del radar
        TemaId.REFUGIO -> "> "
        TemaId.ORDEN -> "‡ "
        TemaId.VAPOR -> "☛ "
        TemaId.LABORATORIO -> "· "
        TemaId.COLONOS -> "~ "
        TemaId.NAPOLEON -> "— "
        TemaId.DECO -> "≡ "
        TemaId.BOTANICO -> "⁂ "
        TemaId.RUINAS -> "❦ "
        TemaId.NAVIDAD -> "✦ "
        TemaId.SEDA -> "◇ "
        TemaId.EDO -> "※ "
        TemaId.URSS -> "★ "
        TemaId.GOTICO -> "✠ "
        TemaId.ARCANO -> "† "
        TemaId.ESPACIO -> "⋆ "
        TemaId.ABISMO -> "≈ "
        TemaId.ANDALUS -> "❋ "
        TemaId.MESO -> "⁘ "
        TemaId.MONGOL -> "◆ "
        TemaId.RENACIMIENTO -> "❧ "
        TemaId.PIRATA -> "✷ "
        TemaId.REVOLUCION -> "✶ "
        TemaId.ANTIGUAS -> "⟡ "
        TemaId.CUEVA -> "∵ "
        TemaId.BASICO -> ""
    }

    /**
     * ¿Los títulos van en mayúsculas? Las capitales de inscripción, los carteles y las pantallas sí; la gótica, la letra de
     * imprenta antigua, la caligrafía y la letra de mano se leen mejor en minúsculas.
     */
    val mayusculas: Boolean get() = when (tema) {
        TemaId.ROMANO -> true          // capitales de inscripción
        TemaId.URBE -> true          // placa de mármol de la esquina
        TemaId.CIBER -> true           // consola
        TemaId.NEON -> true           // letreros
        TemaId.HELENO -> true          // capitales epigráficas
        TemaId.EGIPTO -> false         // hierático: la letra de corrido de los escribas
        TemaId.MEDIEVAL -> false       // gótica de libro
        TemaId.TEMPLARIO -> false       // letra de estandarte, en minúsculas
        TemaId.DISTOPIA -> true        // cartel
        TemaId.PSICODELIA -> false       // titular de periódico de día y letra de bloque de noche, con mayúsculas y minúsculas
        TemaId.NOUVEAU -> false       // letra de cartel, con mayúsculas y minúsculas
        TemaId.GALIA -> false       // letra de libro, con mayúsculas y minúsculas
        TemaId.ARCONTES -> false       // la letra de los códices, con mayúsculas y minúsculas
        TemaId.FRENTE -> true          // rótulo grabado en la consola
        TemaId.REFUGIO -> true         // pantalla de fósforo
        TemaId.ORDEN -> true           // estarcido
        TemaId.VAPOR -> false          // «fat face» de cartel: en minúsculas ya pesa bastante
        TemaId.LABORATORIO -> true     // rótulo de protocolo
        TemaId.COLONOS -> false        // imprenta de pueblo
        TemaId.NAPOLEON -> true        // capitales de Bodoni
        TemaId.DECO -> true            // marquesina de cabaret
        TemaId.BOTANICO -> false       // lámina de herbario
        TemaId.RUINAS -> false         // letrero pintado a mano
        TemaId.NAVIDAD -> false        // tarjeta escrita a mano
        TemaId.SEDA -> false           // manuscrito de caravana
        TemaId.EDO -> false           // pincel sobre washi
        TemaId.URSS -> true            // cartel constructivista
        TemaId.GOTICO -> false         // textura
        TemaId.ARCANO -> false         // libro antiguo
        TemaId.ESPACIO -> true         // tablero de misión
        TemaId.ABISMO -> true          // rótulos estrechos de instrumento
        TemaId.ANDALUS -> true         // cúfica de friso
        TemaId.MESO -> false           // la letra ya va en versalitas, como los rótulos pintados del códice
        TemaId.MONGOL -> true          // cirílico de rótulo
        TemaId.RENACIMIENTO -> false   // cancilleresca
        TemaId.PIRATA -> false         // letra negra de carta de marear
        TemaId.REVOLUCION -> true      // cartel de la Convención
        TemaId.ANTIGUAS -> true        // capitales grabadas
        TemaId.CUEVA -> false          // Amatic SC ya es de versalitas
        TemaId.BASICO -> false          // como se escribe
    }

    /** Nombre del tema para un título en español, o null si ese tema no lo renombra. */
    private fun nombreNuevo(titulo: String): String? = Temas.nombre(tema, titulo)

    private fun comentarioNuevo(titulo: String, nombre: String, pantalla: Boolean): String? {
        val t = titulo.lowercase()
        val igual = nombre.equals(titulo, true)
        return when (tema) {
            // Romano, terminal y heleno arman su comentario en [pantalla] y [seccion].
            TemaId.ROMANO -> null
            // Cada pantalla vive en un rione del centro, como la placa de una calle: «R. XIII · TRASTEVERE — momentos».
            TemaId.URBE -> if (pantalla) "${Urbe.rione(folio(titulo, 1, 22))} — $t" else if (igual) null else "‖ $t"
            TemaId.CIBER -> null
            TemaId.NEON -> if (igual) null else "⌁ $t"
            TemaId.HELENO -> null
            TemaId.EGIPTO -> if (igual) null else "☥ $t"
            TemaId.DISTOPIA -> if (pantalla) "EXPEDIENTE Nº %04d · %s".format(folio(titulo, 1000, 9000), t) else if (igual) null else "▪ $t"
            // Cada pantalla es una pista fija del disco: de día suena el lado A, de noche (o con la cara del cartel) el lado B.
            // Lo privado y lo de Sustancias van sin comentario, con la voz de la app (`NombresPsicodelia.NEUTROS`).
            TemaId.PSICODELIA -> if (titulo in NombresPsicodelia.NEUTROS) null
                else if (pantalla) "Lado %s · pista %d · %s".format(if (EstadoTema.cara == Cara.INTENSA) "B" else "A", folio(titulo, 1, 12), t)
                else if (igual) null else "◉ $t"
            TemaId.NOUVEAU -> if (pantalla) "Planche %d · %s".format(folio(titulo, 1, 120), t) else if (igual) null else "• $t"
            TemaId.GALIA -> if (igual) null else "› $t"
            // Cada pantalla es uno de los 365 cielos de Basílides, siempre el mismo: «Cielo 212 · Momentos».
            TemaId.ARCONTES -> if (pantalla) "Cielo %d · %s".format(folio(titulo, 1, 365), t) else if (igual) null else "◌ $t"
            // Cada pantalla es un canal de la red, siempre el mismo: «canal 07 · momentos».
            TemaId.FRENTE -> if (pantalla) "CANAL %02d · %s".format(folio(titulo, 1, 99), t) else if (igual) null else "+ $t"
            TemaId.LABORATORIO -> if (pantalla) "protocolo VM-%03d · %s".format(folio(titulo, 100, 900), t) else if (igual) null else "· $t"
            TemaId.REFUGIO -> if (igual) null else "[ $t ]"
            TemaId.ORDEN -> if (igual) null else "— $t —"
            // Cada pantalla tiene su patente, con su número fijo como en los registros de la oficina: «patente n.º 4.217 · hoy».
            TemaId.VAPOR -> if (pantalla) String.format(java.util.Locale.GERMANY, "patente n.º %,d · %s", folio(titulo, 1000, 9000), t) else if (igual) null else "☛ $t"
            TemaId.COLONOS -> if (igual) null else "~ $t ~"
            TemaId.MEDIEVAL -> if (igual) null else "¶ $t"
            // Cada pantalla es un artículo de la regla (la de la orden llegó a 686 artículos): «☩ art. ·CCXII· de la regla».
            TemaId.TEMPLARIO -> if (pantalla) "☩ art. %s de la regla · %s".format(Temas.puntos(folio(titulo, 1, 686)), t) else if (igual) null else "☩ $t"
            TemaId.NAPOLEON -> if (igual) null else "« $t »"
            // Cada pantalla es un camarote del trasatlántico, en su cubierta: «≡ cubierta C · camarote 214 · momentos».
            TemaId.DECO -> if (pantalla) "≡ cubierta %s · camarote %d · %s".format("ABCDEF"[folio(titulo, 0, 6)], folio(titulo + "≡", 101, 420), t) else if (igual) null else "≡ $t"
            TemaId.BOTANICO -> if (igual) null else "⁂ $t"
            TemaId.RUINAS -> if (igual) null else "❦ $t"
            TemaId.NAVIDAD -> if (igual) null else "✦ $t ✦"
            TemaId.SEDA -> if (igual) null else "◇ $t ◇"
            TemaId.EDO -> if (igual) null else "「$t」"
            TemaId.URSS -> if (igual) null else "★ $t"
            TemaId.GOTICO -> if (igual) null else "✠ $t"
            // La signatura del archivo: caja y legajo, como en los inventarios.
            TemaId.ARCANO -> if (pantalla) "† caja %d, legajo %d · %s".format(folio(titulo, 1, 40), folio(titulo + "·", 1, 300), t) else if (igual) null else "† $t"
            TemaId.ESPACIO -> if (igual) null else "⋆ $t ⋆"
            // Cada pantalla tiene su cota fija, como si estuviera a esa profundidad: «cota 3,412 m · hoy».
            TemaId.ABISMO -> if (pantalla) String.format(java.util.Locale.US, "cota %,d m · %s", folio(titulo, 10, 10900), t) else if (igual) null else "≈ $t"
            TemaId.ANDALUS -> if (igual) null else "❋ $t ❋"
            // Cada pantalla es un bloque de la inscripción, leído por columna y fila como lo citan los epigrafistas: «⁘ bloque C7 · hoy».
            TemaId.MESO -> if (pantalla) "⁘ bloque %s%d · %s".format("ABCDEFGH"[folio(titulo, 0, 8)], folio(titulo + "·", 1, 20), t) else if (igual) null else "⁘ $t"
            TemaId.MONGOL -> if (igual) null else "◆ $t"
            TemaId.RENACIMIENTO -> if (igual) null else "❧ $t"
            TemaId.PIRATA -> if (igual) null else "✷ $t"
            TemaId.REVOLUCION -> if (igual) null else "✶ $t ✶"
            TemaId.ANTIGUAS -> if (igual) null else "⟡ $t"
            TemaId.CUEVA -> if (igual) null else "⁘ $t"
            TemaId.BASICO -> null
        }
    }

    /** Título grande y comentario de una pantalla. Sin [latin], el romano busca el suyo en [Romano.latin]. */
    fun pantalla(titulo: String, latin: String?): Pair<String, String?> {
        val la = latin ?: Romano.latin(titulo)
        return when (tema) {
            TemaId.ROMANO -> (la ?: titulo.uppercase()) to (if (la != null) comentario + titulo.lowercase() else null)
            TemaId.URBE -> propio(titulo, true)
            TemaId.CIBER -> (nombreNuevo(titulo) ?: titulo.uppercase()) to "${comentario}sys.${slug(la ?: titulo)}"
            TemaId.NEON -> propio(titulo, true)
            TemaId.HELENO -> Griego.nombre(titulo)?.let { it to comentario + titulo.lowercase() } ?: (titulo.uppercase() to null)
            TemaId.EGIPTO -> propio(titulo, true)
            TemaId.MEDIEVAL -> propio(titulo, true)
            TemaId.TEMPLARIO -> propio(titulo, true)
            TemaId.DISTOPIA -> propio(titulo, true)
            TemaId.PSICODELIA -> propio(titulo, true)
            TemaId.NOUVEAU -> propio(titulo, true)
            TemaId.GALIA -> propio(titulo, true)
            TemaId.ARCONTES -> propio(titulo, true)
            TemaId.FRENTE -> propio(titulo, true)
            TemaId.REFUGIO -> propio(titulo, true)
            TemaId.ORDEN -> propio(titulo, true)
            TemaId.VAPOR -> propio(titulo, true)
            TemaId.LABORATORIO -> propio(titulo, true)
            TemaId.COLONOS -> propio(titulo, true)
            TemaId.NAPOLEON -> propio(titulo, true)
            TemaId.DECO -> propio(titulo, true)
            TemaId.BOTANICO -> propio(titulo, true)
            TemaId.RUINAS -> propio(titulo, true)
            TemaId.NAVIDAD -> propio(titulo, true)
            TemaId.SEDA -> propio(titulo, true)
            TemaId.EDO -> propio(titulo, true)
            TemaId.URSS -> propio(titulo, true)
            TemaId.GOTICO -> propio(titulo, true)
            TemaId.ARCANO -> propio(titulo, true)
            TemaId.ESPACIO -> propio(titulo, true)
            TemaId.ABISMO -> propio(titulo, true)
            TemaId.ANDALUS -> propio(titulo, true)
            TemaId.MESO -> propio(titulo, true)
            TemaId.MONGOL -> propio(titulo, true)
            TemaId.RENACIMIENTO -> propio(titulo, true)
            TemaId.PIRATA -> propio(titulo, true)
            TemaId.REVOLUCION -> propio(titulo, true)
            TemaId.ANTIGUAS -> propio(titulo, true)
            TemaId.CUEVA -> propio(titulo, true)
            TemaId.BASICO -> titulo to null       // sin nombre especial ni comentario
        }
    }

    /** El nombre del diccionario del tema (o el español, en mayúsculas si el tema las usa) y su comentario. */
    private fun propio(titulo: String, pantalla: Boolean): Pair<String, String?> {
        val n = nombreNuevo(titulo) ?: if (mayusculas) titulo.uppercase() else titulo
        return n to comentarioNuevo(titulo, n, pantalla)
    }

    /** ¿El comentario de la pantalla dice algo más que el nombre en español? (el número de expediente, el protocolo). */
    private val comentarioConFolio: Boolean get() = when (tema) {
        TemaId.DISTOPIA -> true
        TemaId.PSICODELIA -> true
        TemaId.NOUVEAU -> true
        TemaId.GALIA -> false
        TemaId.ARCONTES -> true
        TemaId.FRENTE -> true
        TemaId.LABORATORIO -> true
        TemaId.ROMANO -> false
        TemaId.URBE -> true
        TemaId.CIBER -> false
        TemaId.NEON -> false
        TemaId.HELENO -> false
        TemaId.EGIPTO -> false
        TemaId.MEDIEVAL -> false
        TemaId.TEMPLARIO -> true
        TemaId.REFUGIO -> false
        TemaId.ORDEN -> false
        TemaId.VAPOR -> true
        TemaId.COLONOS -> false
        TemaId.NAPOLEON -> false
        TemaId.DECO -> true
        TemaId.BOTANICO -> false
        TemaId.RUINAS -> false
        TemaId.NAVIDAD -> false
        TemaId.SEDA -> false
        TemaId.EDO -> false
        TemaId.URSS -> false
        TemaId.GOTICO -> false
        TemaId.ARCANO -> true
        TemaId.ESPACIO -> false
        TemaId.ABISMO -> true
        TemaId.ANDALUS -> false
        TemaId.MESO -> true
        TemaId.MONGOL -> false
        TemaId.RENACIMIENTO -> false
        TemaId.PIRATA -> false
        TemaId.REVOLUCION -> false
        TemaId.ANTIGUAS -> false
        TemaId.CUEVA -> false
        TemaId.BASICO -> false
    }

    /**
     * El título de una pantalla en una línea (P-1): el nombre del tema y, si el tema lo renombra, el nombre en español
     * aparte, para ponerlos juntos y del mismo tamaño («Quaestiones · Análisis»). El comentario solo queda si dice algo
     * más que el nombre en español (el número de expediente, el protocolo, el «sys.» de la terminal).
     */
    fun pantallaEnLinea(titulo: String, latin: String?): Triple<String, String?, String?> {
        val (n, c) = pantalla(titulo, latin)
        val renombra = slug(n) != slug(titulo)
        val extra = if (renombra && !comentarioConFolio) null else c
        return Triple(n, titulo.takeIf { renombra }, extra)
    }

    /** Título y comentario de una sección. */
    fun seccion(titulo: String, latin: String?): Pair<String, String?> {
        // Las fechas señaladas (esquema 21) heredan el nombre que cada tema le daba a los hitos («MEMORABILIA», «Hechos
        // notables»…); donde el tema no lo renombraba, se llaman «Fechas señaladas».
        if (titulo == "Fechas señaladas") {
            val h = seccionBase("Hitos", latin)
            return if (h.first.contains("hitos", ignoreCase = true)) seccionBase(titulo, latin)
            else h.first to h.second?.replace("hitos", "fechas señaladas")
        }
        return seccionBase(titulo, latin)
    }

    private fun seccionBase(titulo: String, latin: String?): Pair<String, String?> {
        val la = latin ?: Romano.latin(titulo)
        return when (tema) {
            TemaId.ROMANO -> (la ?: titulo.uppercase()) to (if (la != null) comentario + titulo.lowercase() else null)
            TemaId.URBE -> propio(titulo, false)
            TemaId.CIBER -> nombreNuevo(titulo)?.let { "> $it" to comentario + titulo.lowercase() } ?: ("> ${titulo.lowercase()}" to null)
            TemaId.NEON -> propio(titulo, false)
            TemaId.HELENO -> Griego.nombre(titulo)?.let { it to comentario + titulo.lowercase() } ?: (titulo.uppercase() to null)
            TemaId.EGIPTO -> propio(titulo, false)
            TemaId.MEDIEVAL -> propio(titulo, false)
            TemaId.TEMPLARIO -> propio(titulo, false)
            TemaId.DISTOPIA -> propio(titulo, false)
            TemaId.PSICODELIA -> propio(titulo, false)
            TemaId.NOUVEAU -> propio(titulo, false)
            TemaId.GALIA -> propio(titulo, false)
            TemaId.ARCONTES -> propio(titulo, false)
            TemaId.FRENTE -> propio(titulo, false)
            TemaId.REFUGIO -> propio(titulo, false)
            TemaId.ORDEN -> propio(titulo, false)
            TemaId.VAPOR -> propio(titulo, false)
            TemaId.LABORATORIO -> propio(titulo, false)
            TemaId.COLONOS -> propio(titulo, false)
            TemaId.NAPOLEON -> propio(titulo, false)
            TemaId.DECO -> propio(titulo, false)
            TemaId.BOTANICO -> propio(titulo, false)
            TemaId.RUINAS -> propio(titulo, false)
            TemaId.NAVIDAD -> propio(titulo, false)
            TemaId.SEDA -> propio(titulo, false)
            TemaId.EDO -> propio(titulo, false)
            TemaId.URSS -> propio(titulo, false)
            TemaId.GOTICO -> propio(titulo, false)
            TemaId.ARCANO -> propio(titulo, false)
            TemaId.ESPACIO -> propio(titulo, false)
            TemaId.ABISMO -> propio(titulo, false)
            TemaId.ANDALUS -> propio(titulo, false)
            TemaId.MESO -> propio(titulo, false)
            TemaId.MONGOL -> propio(titulo, false)
            TemaId.RENACIMIENTO -> propio(titulo, false)
            TemaId.PIRATA -> propio(titulo, false)
            TemaId.REVOLUCION -> propio(titulo, false)
            TemaId.ANTIGUAS -> propio(titulo, false)
            TemaId.CUEVA -> propio(titulo, false)
            TemaId.BASICO -> titulo to null
        }
    }

    fun numeral(n: Int): String = when (tema) {
        TemaId.ROMANO -> Romano.de(n)
        // El número del portal: «n. 17».
        TemaId.URBE -> Urbe.numero(n)
        TemaId.CIBER -> if (n < 100) "[%02d]".format(n) else "0x%X".format(n)
        TemaId.NEON -> n.toString().map { if (it.isDigit()) '０' + (it - '0') else it }.joinToString("")   // cifras de ancho completo, como en los letreros
        TemaId.HELENO -> Griego.numeral(n)
        // Numerales jeroglíficos: trazos, asas, rollos de cuerda, flores de loto y dedos (ver [Egipcio.numeral]).
        TemaId.EGIPTO -> Egipcio.numeral(n)
        TemaId.MEDIEVAL -> Temas.copista(n)
        // Romanos en mayúscula entre puntos, como en las cartas del siglo XII: «·XVII·».
        TemaId.TEMPLARIO -> Temas.puntos(n)
        TemaId.DISTOPIA -> if (n < 100) "Nº%02d".format(n) else "Nº$n"
        // Entre paréntesis, como en un horario: «(17)» (ver [Psicodelia.numero]).
        TemaId.PSICODELIA -> Psicodelia.numero(n)
        // El folio de una revista ilustrada, entre rayas: «– 17 –» (ver [Nouveau.numero]).
        TemaId.NOUVEAU -> Nouveau.numero(n)
        // Los ordinales galos de La Graufesenque del 1 al 10; por encima, romanos (ver [Galia.numero]).
        TemaId.GALIA -> Galia.numero(n)
        // Con letras hebreas que valen números: «כ״ג» (ver [Arcontes.numero]).
        TemaId.ARCONTES -> Arcontes.numero(n)
        // El contador mecánico de la consola, siempre de cuatro cifras: «0017».
        TemaId.FRENTE -> Frente.contador(n)
        TemaId.REFUGIO -> if (n < 100) "#%02d".format(n) else "#$n"
        // Ordinal de regimiento y de batallón: «17º».
        TemaId.ORDEN -> if (n in 1..999) "${n}º" else "$n"
        // La lectura del manómetro de la caldera: «17 lb».
        TemaId.VAPOR -> Vapor.numeral(n)
        // Muestra numerada del cuaderno: «M-17».
        TemaId.LABORATORIO -> if (n in 1..999) "M-%02d".format(n) else "$n"
        TemaId.COLONOS -> if (n < 100) "§ $n" else "$n"
        // El ordinal francés de las unidades («17ᵉ régiment», «1ᵉʳ corps»); los años, en romanos como en las medallas del Imperio.
        TemaId.NAPOLEON -> when { n == 1 -> "1ᵉʳ"; n in 2..999 -> "${n}ᵉ"; n in 1000..3999 -> Romano.de(n); else -> "$n" }
        // El número del pasaje o del camarote, con sus tres cifras: «Nº 017». Los años, tal cual.
        TemaId.DECO -> if (n in 1..999) "Nº %03d".format(n) else "$n"
        // Número de pliego del herbario: «n.º 17».
        TemaId.BOTANICO -> if (n in 1..999) "n.º $n" else "$n"
        // La lista del cuaderno del superviviente, a lápiz: «17)».
        TemaId.RUINAS -> if (n in 1..999) "$n)" else "$n"
        // La puertita del calendario de Adviento.
        TemaId.NAVIDAD -> if (n in 1..999) "✦$n" else "$n"
        // Cifras mongolas tradicionales: ᠑᠗.
        TemaId.MONGOL -> Temas.mongol(n)
        // Los numerales entre puntos de los manuscritos italianos: «.xvii.».
        TemaId.RENACIMIENTO -> if (n in 1..3999) "." + Romano.de(n).lowercase() + "." else "$n"
        // El folio de la bitácora: «f.º 17». Los años, tal cual.
        TemaId.PIRATA -> if (n in 1..999) "f.º $n" else "$n"
        TemaId.SEDA -> Temas.chino(n)
        // El ordinal japonés en kanji: «第十七» (el decimoséptimo), con las cifras de Temas.chino.
        TemaId.EDO -> if (n in 1..9999) "第" + Temas.chino(n) else "$n"
        TemaId.URSS -> "№ $n"
        TemaId.GOTICO -> if (n in 1..3999) Romano.de(n).lowercase() else "$n"
        // El investigador duda: escribe mal la cifra, la tacha y la corrige al lado.
        TemaId.ARCANO -> Temas.tachado(n)
        TemaId.ESPACIO -> "%03d".format(n)
        // La flecha que baja: cada número es un tramo más hondo, «▾17».
        TemaId.ABISMO -> if (n in 1..9999) "▾$n" else "$n"
        TemaId.ANDALUS -> Temas.arabe(n)
        // Puntos y barras, en base veinte (ver [Maya.numeral]).
        TemaId.MESO -> Maya.numeral(n)
        TemaId.REVOLUCION -> if (n < 100) "N° $n" else "$n"
        // La cuenta de jornadas y lunas del camino: «17ª».
        TemaId.ANTIGUAS -> if (n in 1..999) "${n}ª" else "$n"
        // Muescas en un hueso: «×» vale diez, «^» cinco y «|» uno, como en los huesos marcados del Paleolítico; 17 es «×^||».
        TemaId.CUEVA -> if (n in 1..39) "×".repeat(n / 10) + "^".repeat(n % 10 / 5) + "|".repeat(n % 5) else "$n"
        TemaId.BASICO -> "$n"
    }

    /** Días desde el primer registro: «día N en el refugio», «T+N» en el laboratorio. */
    private fun diasDesdeInicio(iso: String): Long? = runCatching {
        val primero = Repo.dias.keys.minOrNull() ?: return null
        Fechas.parse(iso).toEpochDay() - Fechas.parse(primero).toEpochDay() + 1
    }.getOrNull()

    /** Fecha solemne del encabezado. */
    fun fecha(iso: String): String = when (tema) {
        TemaId.ROMANO -> Romano.fecha(iso)
        TemaId.URBE -> Urbe.fecha(iso)
        TemaId.CIBER -> runCatching { val d = Fechas.parse(iso); "%04d.%02d.%02d // %s".format(d.year, d.monthValue, d.dayOfMonth, SEMANA_ES[d.dayOfWeek.value - 1]) }.getOrDefault(iso)
        TemaId.NEON -> runCatching { val d = Fechas.parse(iso); "%s %02d·%02d·%d · 区 %d".format(SEMANA_ES[d.dayOfWeek.value - 1], d.dayOfMonth, d.monthValue, d.year, d.dayOfYear % 9 + 1) }.getOrDefault(iso)   // el día y el distrito (区) donde cae
        TemaId.HELENO -> Griego.fecha(iso)
        TemaId.EGIPTO -> Egipcio.fecha(iso)
        TemaId.MEDIEVAL -> runCatching { val d = Fechas.parse(iso); "${Temas.copista(d.dayOfMonth)} de ${Temas.MESES_MEDIEVALES[d.monthValue - 1]} de ${Temas.copista(d.year)}" }.getOrDefault(iso)
        // En el calendario juliano (13 días por detrás) y, de noche, con su vigilia: «4 de octubre juliano · A. D. ·MMXXVI· · tercera vigilia».
        TemaId.TEMPLARIO -> runCatching {
            val (a, m, d) = Temas.juliano(Fechas.parse(iso))
            "$d de ${MESES_LARGOS[m - 1]} juliano · A. D. ${Temas.puntos(a)}" +
                (if (iso == Fechas.diaLogico()) Temas.vigilia(java.time.LocalTime.now().hour)?.let { " · $it" } ?: "" else "")
        }.getOrDefault(iso)
        TemaId.DISTOPIA -> runCatching { val d = Fechas.parse(iso); "JORNADA %03d · AÑO %d".format(d.dayOfYear, d.year) }.getOrDefault(iso)
        TemaId.PSICODELIA -> Psicodelia.fecha(iso)
        TemaId.NOUVEAU -> Nouveau.fecha(iso)
        // La noche del año y el mes de Coligny con su marca: «Noche 290 · Cantlos ANM» (ver [Galia]).
        TemaId.GALIA -> Galia.fecha(iso)
        // El cielo del día, su planeta y la fecha hebrea: «Cielo 290 · Saturno · 6 de jeshván» (ver [Arcontes]).
        TemaId.ARCONTES -> Arcontes.fecha(iso)
        // La operación del día, con su nombre en clave: «OPERACIÓN GARZA · 14.11.2026» (ver [Frente]).
        TemaId.FRENTE -> Frente.fecha(iso)
        TemaId.REFUGIO -> runCatching {
            val d = Fechas.parse(iso)
            "%02d.%s.%d".format(d.dayOfMonth, MESES_ES[d.monthValue - 1], d.year) + (diasDesdeInicio(iso)?.takeIf { it > 0 }?.let { " · DÍA $it" } ?: "")
        }.getOrDefault(iso)
        TemaId.ORDEN -> runCatching { val d = Fechas.parse(iso); "%02d %s %02d // %s".format(d.dayOfMonth, MESES_ES[d.monthValue - 1], d.year % 100, SEMANA_LARGA[d.dayOfWeek.value - 1].uppercase()) }.getOrDefault(iso)
        // «Sábado 17 de octubre de 2026 · tren n.º 290», contado desde el primer registro (o, sin registros, desde el 1 de
        // enero); hoy, además, la hora del ferrocarril: «· 2.32 t. hora del ferrocarril».
        TemaId.VAPOR -> runCatching {
            val d = Fechas.parse(iso)
            Vapor.fecha(d, diasDesdeInicio(iso)?.takeIf { it > 0 } ?: d.dayOfYear.toLong(), iso == Fechas.diaLogico())
        }.getOrDefault(iso)
        TemaId.LABORATORIO -> iso + (diasDesdeInicio(iso)?.takeIf { it > 0 }?.let { " · T+$it" } ?: "")
        TemaId.COLONOS -> runCatching { val d = Fechas.parse(iso); "${SEMANA_LARGA[d.dayOfWeek.value - 1]}, ${d.dayOfMonth} de ${MESES_LARGOS[d.monthValue - 1]} de ${d.year}" }.getOrDefault(iso)
        TemaId.NAPOLEON -> Temas.fechaImperial(iso)
        // El pasaje del trasatlántico: «PASAJE Nº 290 · sábado 17 de octubre de 2026», contado desde el primer registro;
        // hoy, de nueve de la noche a cuatro de la mañana, además, la función del cabaret.
        TemaId.DECO -> runCatching {
            val d = Fechas.parse(iso)
            val base = "${SEMANA_LARGA[d.dayOfWeek.value - 1]} ${d.dayOfMonth} de ${MESES_LARGOS[d.monthValue - 1]} de ${d.year}"
            val h = java.time.LocalTime.now().hour
            (diasDesdeInicio(iso)?.takeIf { it > 0 }?.let { "PASAJE Nº %03d · %s".format(it, base) } ?: base) +
                if (iso == Fechas.diaLogico() && (h >= 21 || h < 4)) " · función de medianoche" else ""
        }.getOrDefault(iso)
        TemaId.REVOLUCION -> Temas.republicano(iso)
        TemaId.ANTIGUAS -> Temas.fechaAntigua(iso)
        // «sol 12 de la luna 9», contado desde el primer registro, y lo que hacen las manadas ese mes; sin registros, la fecha.
        TemaId.CUEVA -> runCatching {
            val d = Fechas.parse(iso)
            (diasDesdeInicio(iso)?.takeIf { it > 0 }?.let { n -> val (luna, sol) = Temas.lunaYSol(n); "sol $sol de la luna $luna" }
                ?: "${d.dayOfMonth} de ${MESES_LARGOS[d.monthValue - 1]}") + " · " + Temas.MESES_CUEVA[d.monthValue - 1].lowercase()
        }.getOrDefault(iso)
        // «lunes 9 de noviembre de 2026».
        TemaId.BASICO -> runCatching { val d = Fechas.parse(iso); "${SEMANA_LARGA[d.dayOfWeek.value - 1]} ${d.dayOfMonth} de ${MESES_LARGOS[d.monthValue - 1]} de ${d.year}" }.getOrDefault(iso)
        TemaId.BOTANICO -> runCatching { val d = Fechas.parse(iso); "${d.dayOfMonth} de ${MESES_LARGOS[d.monthValue - 1]} · ${Temas.estacion(d)}" }.getOrDefault(iso)
        // «Día N tras el silencio», contado desde el primer registro, y la estación; sin registros, la fecha y la estación.
        TemaId.RUINAS -> runCatching {
            val d = Fechas.parse(iso)
            (diasDesdeInicio(iso)?.takeIf { it > 0 }?.let { "día $it tras el silencio" } ?: "${d.dayOfMonth} de ${MESES_LARGOS[d.monthValue - 1]}") + " · ${Temas.estacion(d)}"
        }.getOrDefault(iso)
        TemaId.GOTICO -> runCatching {
            val d = Fechas.parse(iso)
            Temas.fechaLatina(d) + if (iso == Fechas.diaLogico()) " · ad ${Temas.horaCanonica(java.time.LocalTime.now().hour)}" else ""
        }.getOrDefault(iso)
        // La fase de la luna, calculada, al lado de la fecha; esta noche, si el faro ya está encendido.
        TemaId.ARCANO -> runCatching {
            val d = Fechas.parse(iso)
            val h = java.time.LocalTime.now().hour
            "${SEMANA_LARGA[d.dayOfWeek.value - 1]} ${d.dayOfMonth} de ${MESES_LARGOS[d.monthValue - 1]} de ${d.year} · ${Temas.faseLunar(d)} (${Temas.luzLuna(d)} %)" +
                if (iso == Fechas.diaLogico() && (h >= 19 || h < 7)) " · el faro encendido" else ""
        }.getOrDefault(iso)
        TemaId.ESPACIO -> runCatching { val d = Fechas.parse(iso); String.format(java.util.Locale.US, "JD %,d · %04d-%02d-%02d", Temas.diaJuliano(d), d.year, d.monthValue, d.dayOfMonth).replace(',', ' ') }.getOrDefault(iso)
        // «INMERSIÓN 290 · 17 OCT 2026»: cada día desde el primer registro es una inmersión más.
        TemaId.ABISMO -> runCatching {
            val d = Fechas.parse(iso)
            val base = "%d %s %d".format(d.dayOfMonth, MESES_ES[d.monthValue - 1], d.year)
            diasDesdeInicio(iso)?.takeIf { it > 0 }?.let { "INMERSIÓN $it · $base" } ?: base
        }.getOrDefault(iso)
        TemaId.ANDALUS -> runCatching { val d = Fechas.parse(iso); Temas.fechaHegira(d) + " · ${d.dayOfMonth} ${MESES_ANDALUSIES[d.monthValue - 1].lowercase()}" }.getOrDefault(iso)
        // El tzolk'in, el haab y la cuenta larga: «8 Lamat 1 Sak' · 13.0.14.0.8».
        TemaId.MESO -> Maya.fecha(iso)
        TemaId.MONGOL -> runCatching { val d = Fechas.parse(iso); Temas.anioMongol(d) + " · " + Temas.fechaMongol(d) }.getOrDefault(iso)
        TemaId.RENACIMIENTO -> runCatching { Temas.fechaItaliana(Fechas.parse(iso)) }.getOrDefault(iso)
        // «Singladura 290 · 17 de 8bre de 2026», contada desde el primer registro (o, sin registros, desde el 1 de enero);
        // hoy, además, la hora en campanadas de guardia.
        TemaId.PIRATA -> runCatching {
            val d = Fechas.parse(iso)
            Temas.fechaPirata(d, diasDesdeInicio(iso)?.takeIf { it > 0 } ?: d.dayOfYear.toLong()) +
                if (iso == Fechas.diaLogico()) java.time.LocalTime.now().let { " · " + Temas.horaPirata(it.hour, it.minute) } else ""
        }.getOrDefault(iso)
        TemaId.NAVIDAD -> runCatching { val d = Fechas.parse(iso); "${d.dayOfMonth} de ${MESES_LARGOS[d.monthValue - 1]} · " + Temas.cuentaAtras(d, 12, 25, "Navidad", "Navidad") }.getOrDefault(iso)
        TemaId.SEDA -> runCatching { val d = Fechas.parse(iso); Temas.fechaChina(d.year, d.monthValue, d.dayOfMonth) }.getOrDefault(iso)
        // El mes tradicional, el día en kanji y la microestación (kō) en que cae.
        TemaId.EDO -> runCatching { Temas.fechaEdo(Fechas.parse(iso)) }.getOrDefault(iso)
        TemaId.URSS -> runCatching {
            val d = Fechas.parse(iso)
            "%d.%s.%d".format(d.dayOfMonth, Romano.de(d.monthValue), d.year) + (diasDesdeInicio(iso)?.takeIf { it > 0 }?.let { " · PLAN QUINQUENAL, AÑO ${((it - 1) / 365) % 5 + 1}" } ?: "")
        }.getOrDefault(iso)
    }

    fun mes(n: Int, anio: Int? = null): String {
        val i = (n - 1).coerceIn(0, 11)
        return when (tema) {
            TemaId.ROMANO -> Romano.mes(n)
            TemaId.URBE -> Urbe.mes(n, anio)
            TemaId.CIBER -> MESES_ES[i].lowercase() + (anio?.let { ".$it" } ?: "")
            TemaId.NEON -> "${i + 1}月 " + MESES_ES[i].uppercase() + (anio?.let { " $it" } ?: "")
            TemaId.HELENO -> Griego.MESES[i]
            // El mes del año civil que ocupa la mayor parte del mes gregoriano, con su estación: «Paofi (II Ajet)».
            TemaId.EGIPTO -> Egipcio.mes(n, anio)
            TemaId.MEDIEVAL -> Temas.MESES_MEDIEVALES[i]
            TemaId.TEMPLARIO -> MESES_LARGOS[i] + " juliano" + (anio?.let { " · " + Temas.puntos(it) } ?: "")
            TemaId.DISTOPIA -> "MES %02d".format(n) + (anio?.let { " · $it" } ?: "")
            TemaId.PSICODELIA -> Psicodelia.mes(n, anio)
            TemaId.NOUVEAU -> Nouveau.mes(n, anio)
            // El mes de Coligny con su marca (recurso: Samonios es noviembre; ver [Galia]).
            TemaId.GALIA -> Galia.mes(n).let { "${it.nombre} ${it.marca}" } + (anio?.let { " · $it" } ?: "")
            // Los meses por su número, como en la Biblia hebrea («el mes séptimo»). Recurso: aquí se cuentan desde enero.
            TemaId.ARCONTES -> "Mes " + ORDINALES_MES[(n - 1).coerceIn(0, 11)] + (anio?.let { " · $it" } ?: "")
            // El mes es un ciclo de la red: «CICLO 10 · 2026».
            TemaId.FRENTE -> "CICLO %02d".format(n) + (anio?.let { " · $it" } ?: "")
            TemaId.REFUGIO -> MESES_LARGOS[i].uppercase() + (anio?.let { " $it" } ?: "")
            // Mes y número, como en los partes: «OCT-10».
            TemaId.ORDEN -> MESES_ES[i] + "-%02d".format(n) + (anio?.let { " · $it" } ?: "")
            // La guía mensual de ferrocarriles: «Guía de octubre de 2026».
            TemaId.VAPOR -> Vapor.mes(n, anio)
            // Número y abreviatura del cuaderno de laboratorio: «10 · oct», «2026-10 · oct».
            TemaId.LABORATORIO -> (anio?.let { "$it-" } ?: "") + "%02d".format(n) + " · " + MESES_ES[i].lowercase()
            TemaId.COLONOS -> MESES_LARGOS[i].replaceFirstChar { it.uppercase() } + (anio?.let { " de $it" } ?: "")
            TemaId.NAPOLEON -> Temas.MESES_FRANCESES[i].uppercase() + (anio?.let { " $it" } ?: "")
            // El mes entre comillas sencillas, como en los programas de temporada: «‹ OCTUBRE › 2026».
            TemaId.DECO -> "‹ " + MESES_LARGOS[i].uppercase() + " ›" + (anio?.let { " $it" } ?: "")
            // Las etiquetas de herbario escriben el mes en romanos: «X-2026».
            TemaId.BOTANICO -> Romano.de(n) + (anio?.let { "-$it" } ?: "")
            // Los meses por lo que hace el bosque en la ciudad: la escarcha, la savia, los brotes… y la hojarasca de octubre.
            TemaId.RUINAS -> listOf("Escarcha", "Savia", "Brotes", "Lluvias", "Flores", "Enjambres", "Moras", "Cigarras", "Semillas", "Hojarasca", "Setas", "Raíces")[i] + (anio?.let { " · $it" } ?: "")
            TemaId.NAVIDAD -> (if (n == 12) "Mes de la Navidad" else "Mes de " + MESES_LARGOS[i]) + (anio?.let { " de $it" } ?: "")
            TemaId.SEDA -> (anio?.let { Temas.anioChino(it) + " " } ?: "") + Temas.chino(n) + "月"
            // El nombre tradicional del mes y el año de la era: «神無月 · 令和八年».
            TemaId.EDO -> Temas.MESES_JAPONESES[i] + (anio?.let { " · " + Temas.nengo(java.time.LocalDate.of(it, i + 1, 1)) } ?: "")
            TemaId.URSS -> Temas.MESES_RUSOS[i] + (anio?.let { " $it" } ?: "")
            // En genitivo, como en las rúbricas del calendario litúrgico: «Octobris».
            TemaId.GOTICO -> Temas.MESES_LATINOS_GEN[i].replaceFirstChar { it.uppercase() } + (anio?.let { " " + Romano.de(it).lowercase() } ?: "")
            // Cada mes es un legajo del archivo.
            TemaId.ARCANO -> "Legajo de " + MESES_LARGOS[i] + (anio?.let { ", $it" } ?: "")
            TemaId.ESPACIO -> MESES_ES[i] + (anio?.let { " · $it" } ?: "")
            // El mes con la flecha de bajada: «▾ OCTUBRE · 2026».
            TemaId.ABISMO -> "▾ " + MESES_LARGOS[i].uppercase() + (anio?.let { " · $it" } ?: "")
            // Los andalusíes nombraban los meses del sol con palabras salidas del latín: yannayr, fibrayr, mars…
            TemaId.ANDALUS -> MESES_ANDALUSIES[i] + (anio?.let { " $it" } ?: "")
            // Los meses de veinte días del haab que caen en este mes: «Yax–Sak' (oct.)».
            TemaId.MESO -> Maya.mes(n, anio)
            // Los meses de la estepa se nombran por la estación: primero, medio y último mes del otoño…
            TemaId.MONGOL -> Temas.MESES_MONGOLES[i] + (anio?.let { " · $it" } ?: "")
            TemaId.RENACIMIENTO -> Temas.MESES_ITALIANOS[i].replaceFirstChar { it.uppercase() } + (anio?.let { " $it" } ?: "")
            // Como en los cuadernos de bitácora del XVIII: de septiembre a diciembre, «7bre», «8bre», «9bre», «Xbre».
            TemaId.PIRATA -> Temas.MESES_PIRATAS[i] + (anio?.let { " del año $it" } ?: "")
            // El mes republicano que ocupa la mayor parte del mes gregoriano (octubre ≈ vendémiaire).
            TemaId.REVOLUCION -> Temas.mesRepublicano(n).uppercase() + (anio?.let { " " + Temas.anRepublicano(it, n) } ?: "")
            TemaId.ANTIGUAS -> Temas.LUNAS[i] + (anio?.let { " · $it" } ?: "")
            TemaId.CUEVA -> Temas.MESES_CUEVA[i] + (anio?.let { " · $it" } ?: "")
            TemaId.BASICO -> MESES_LARGOS[i].replaceFirstChar { it.uppercase() } + (anio?.let { " de $it" } ?: "")
        }
    }

    /**
     * «Mes del tema · mes común» (hallazgo 11), para rotular un mes del calendario común: el nombre que le da el tema y, al
     * lado, «octubre de 2026», salvo que el nombre del tema ya diga el mes (entero o abreviado) y el año con cifras. Así un
     * mes republicano, egipcio o «juliano» nunca queda como la única fecha de lo que se cuenta por meses del calendario común.
     * Si el nombre del tema es el mismo mes común sin el año (Scriptorium llama «noviembre» a noviembre), el mes va una sola
     * vez: «noviembre de 2026», no «noviembre · noviembre de 2026» (19 nov 2026).
     */
    fun mesConComun(n: Int, anio: Int): String {
        val i = (n - 1).coerceIn(0, 11)
        val delTema = mes(n, anio)
        val llano = slug(delTema)
        return if (llano.contains(MESES_LARGOS[i].take(3)) && delTema.contains(anio.toString()) && !llano.contains("juliano")) delTema
        else if (delTema.trim().equals(MESES_LARGOS[i], ignoreCase = true)) delTema.trim() + " de " + anio
        else delTema + " · " + MESES_LARGOS[i] + " de " + anio
    }

    /** Los días de la semana, de lunes a domingo (cortos: van en columnas de calendario). */
    val semana: List<String> get() = when (tema) {
        TemaId.ROMANO -> Romano.SEMANA
        TemaId.URBE -> Urbe.SEMANA
        TemaId.CIBER -> listOf("lun", "mar", "mié", "jue", "vie", "sáb", "dom")
        TemaId.NEON -> listOf("LUN·月", "MAR·火", "MIÉ·水", "JUE·木", "VIE·金", "SÁB·土", "DOM·日")   // letreros en dos alfabetos
        TemaId.HELENO -> Griego.SEMANA
        TemaId.EGIPTO -> Egipcio.SEMANA
        // Los monjes contaban «ferias»: el lunes es la segunda, el martes la tercera…
        TemaId.MEDIEVAL -> listOf("ij", "iij", "iiij", "v", "vj", "Sab", "Dom")
        // Los días en el francés antiguo de la Regla: lunsdi, marsdi, mecresdi, juesdi, venresdi, samedi, diemenche.
        TemaId.TEMPLARIO -> listOf("Luns", "Mars", "Mecr", "Jues", "Venr", "Same", "Diem")
        // Las letras de los formularios oficiales (con la X del miércoles).
        TemaId.DISTOPIA -> listOf("L", "M", "X", "J", "V", "S", "D")
        // En el inglés de la calle, como en los carteles.
        TemaId.PSICODELIA -> listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        TemaId.NOUVEAU -> listOf("Lun.", "Mar.", "Mer.", "Jeu.", "Ven.", "Sam.", "Dim.")
        TemaId.GALIA -> listOf("Lun.", "Mar.", "Mié.", "Jue.", "Vie.", "Sáb.", "Dom.")
        // Los días de la semana judía, que se cuentan desde el domingo (א׳) hasta el sábado (ש׳, el sábado).
        TemaId.ARCONTES -> listOf("ב׳", "ג׳", "ד׳", "ה׳", "ו׳", "ש׳", "א׳")
        // Los rótulos de la consola, de dos letras.
        TemaId.FRENTE -> listOf("LU", "MA", "MI", "JU", "VI", "SÁ", "DO")
        TemaId.REFUGIO -> listOf("LU", "MA", "MI", "JU", "VI", "SA", "DO")
        // Abreviatura de parte militar, solo consonantes.
        TemaId.ORDEN -> listOf("LNS", "MRT", "MCL", "JVS", "VRN", "SBD", "DMG")
        // Como en las columnas de los horarios: «LU.», «MA.», «MI.»…
        TemaId.VAPOR -> Vapor.SEMANA
        TemaId.LABORATORIO -> listOf("Lu", "Ma", "Mi", "Ju", "Vi", "Sá", "Do")
        // Con punto, como en la gaceta del pueblo.
        TemaId.COLONOS -> listOf("Lu.", "Ma.", "Mi.", "Ju.", "Vi.", "Sá.", "Do.")
        TemaId.NAPOLEON -> listOf("LUN", "MAR", "MER", "JEU", "VEN", "SAM", "DIM")
        // Letras sueltas y espaciadas, como en los rótulos de las marquesinas.
        TemaId.DECO -> listOf("L·U", "M·A", "M·I", "J·U", "V·I", "S·Á", "D·O")
        // Los signos de los planetas que Linneo usaba en sus cuadernos: ☽ lunes, ♂ martes, ☿ miércoles…
        TemaId.BOTANICO -> listOf("☽ lu", "♂ ma", "☿ mi", "♃ ju", "♀ vi", "♄ sá", "☉ do")
        // Abreviados a máquina, con su punto, como en las etiquetas del cuaderno.
        TemaId.RUINAS -> listOf("lun.", "mar.", "miér.", "jue.", "vier.", "sáb.", "dom.")
        TemaId.NAVIDAD -> listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom")
        TemaId.SEDA -> listOf("一", "二", "三", "四", "五", "六", "日")
        TemaId.EDO -> Temas.SEMANA_JAPONESA
        TemaId.URSS -> listOf("ПН", "ВТ", "СР", "ЧТ", "ПТ", "СБ", "ВС")
        // Las ferias de la liturgia, en romanos: feria II es el lunes.
        TemaId.GOTICO -> listOf("F.II", "F.III", "F.IV", "F.V", "F.VI", "Sab.", "Dom.")
        // Los días por sus astros, como en los almanaques de los ocultistas.
        TemaId.ARCANO -> listOf("Luna", "Marte", "Merc.", "Júp.", "Venus", "Sat.", "Sol")
        TemaId.ESPACIO -> listOf("LUN", "MAR", "MIÉ", "JUE", "VIE", "SÁB", "DOM")
        // Abreviados con punto, como en las casillas de la bitácora de inmersiones.
        TemaId.ABISMO -> listOf("LUN.", "MAR.", "MIÉ.", "JUE.", "VIE.", "SÁB.", "DOM.")
        TemaId.ANDALUS -> listOf("اثن", "ثلا", "أرب", "خمي", "جمع", "سبت", "أحد")
        TemaId.MESO -> Maya.SEMANA
        TemaId.MONGOL -> listOf("ДА", "МЯ", "ЛХ", "ПҮ", "БА", "БЯ", "НЯ")
        TemaId.RENACIMIENTO -> listOf("Lun", "Mar", "Mer", "Gio", "Ven", "Sab", "Dom")
        // Abreviados como en las bitácoras de entonces.
        TemaId.PIRATA -> listOf("Lun.", "Mart.", "Miérc.", "Juev.", "Vier.", "Sáb.", "Dom.")
        TemaId.REVOLUCION -> listOf("lun.", "mar.", "mer.", "jeu.", "ven.", "sam.", "dim.")
        // Los días del camino, de invención propia: de la Luna, de la Forja, del Viento, del Roble, del Hogar, de la Piedra y del Sol.
        TemaId.ANTIGUAS -> listOf("Luna", "Forja", "Viento", "Roble", "Hogar", "Piedra", "Sol")
        // Los días por lo que hay en la cueva: ocre, carbón, sílex, hueso, fuego, piel y musgo.
        TemaId.CUEVA -> listOf("Ocre", "Carbón", "Sílex", "Hueso", "Fuego", "Piel", "Musgo")
        TemaId.BASICO -> listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom")
    }

    /** Dos o tres letras por día, para el widget del mes. */
    val semanaCorta: List<String> get() = when (tema) {
        TemaId.ROMANO -> semana.map { it.take(2) }
        TemaId.URBE -> listOf("L", "M", "M", "G", "V", "S", "D")
        TemaId.CIBER -> listOf("lu", "ma", "mi", "ju", "vi", "sá", "do")
        TemaId.NEON -> listOf("월", "화", "수", "목", "금", "토", "일")   // los letreros coreanos del barrio
        TemaId.HELENO -> semana.map { it.take(2) }
        TemaId.EGIPTO -> listOf("Ia", "De", "Se", "We", "Du", "Ka", "Ra")
        TemaId.MEDIEVAL -> listOf("ij", "iij", "iv", "v", "vj", "Sb", "Dm")
        TemaId.TEMPLARIO -> listOf("Lu", "Ma", "Me", "Ju", "Ve", "Sa", "Di")
        TemaId.DISTOPIA -> semana
        TemaId.PSICODELIA -> semana
        TemaId.NOUVEAU -> semana
        TemaId.GALIA -> semana
        TemaId.ARCONTES -> semana
        // Una letra entre corchetes, como la tecla de la consola que pone el día.
        TemaId.FRENTE -> listOf("[L]", "[M]", "[X]", "[J]", "[V]", "[S]", "[D]")
        TemaId.REFUGIO -> semana
        TemaId.ORDEN -> semana.map { it.take(2) }
        TemaId.VAPOR -> listOf("L", "M", "Mi", "J", "V", "S", "D")
        TemaId.LABORATORIO -> semana
        TemaId.COLONOS -> semana
        TemaId.NAPOLEON -> semana.map { it.take(2) }
        TemaId.DECO -> semana.map { it.replace("·", "") }
        TemaId.BOTANICO -> semana.map { it.take(1) }
        TemaId.RUINAS -> listOf("l", "m", "x", "j", "v", "s", "d")
        TemaId.NAVIDAD -> listOf("L", "M", "M", "J", "V", "S", "D")
        TemaId.SEDA -> semana
        TemaId.EDO -> Temas.SEMANA_JAPONESA.map { it + "曜" }
        TemaId.URSS -> semana
        TemaId.GOTICO -> listOf("II", "III", "IV", "V", "VI", "SB", "DM")
        TemaId.ARCANO -> listOf("Ln", "Mt", "Mc", "Jp", "Vn", "St", "Sl")
        TemaId.ESPACIO -> semana
        TemaId.ABISMO -> listOf("L.", "M.", "X.", "J.", "V.", "S.", "D.")
        TemaId.ANDALUS -> semana.map { it.take(2) }
        TemaId.MESO -> listOf("Ju", "Ka", "Óo", "Kn", "Jo", "Wa", "Wu")
        TemaId.MONGOL -> semana
        TemaId.RENACIMIENTO -> semana.map { it.take(2) }
        TemaId.PIRATA -> listOf("Lu", "Mt", "Mc", "Ju", "Vi", "Sb", "Do")
        TemaId.REVOLUCION -> semana.map { it.take(2) }
        TemaId.ANTIGUAS -> semana.map { it.take(2) }
        TemaId.CUEVA -> listOf("Oc", "Ca", "Sí", "Hu", "Fu", "Pi", "Mu")
        TemaId.BASICO -> listOf("L", "M", "X", "J", "V", "S", "D")
    }

    /** Marcas del calendario: calendas, nonas e idus (romano); las fiestas que dividían el año (medieval). */
    fun marca(fecha: String): String? = Temas.marca(tema, fecha)

    /** Los días seguidos sellados, bajo el sello del día (n ≥ 2). */
    fun racha(n: Int): String = when (tema) {
        TemaId.ROMANO -> "DIES CONTINVI · ${Romano.de(n)}"
        TemaId.URBE -> "$n GIORNI DI SEGUITO"
        TemaId.CIBER -> "> streak --días $n"
        TemaId.NEON -> "$n NOCHES SEGUIDAS EN LA CALLE"
        TemaId.HELENO -> "ΣΥΝΕΧΕΙΣ ΗΜΕΡΑΙ · $n"
        TemaId.EGIPTO -> "${porNumero(n, "1 día seguido", "$n días seguidos")} ante el cálamo"
        TemaId.MEDIEVAL -> "${porNumero(n, "1 día seguido", "$n días seguidos")} en el libro"
        TemaId.TEMPLARIO -> "$n jornadas de guardia en la muralla"
        TemaId.DISTOPIA -> "CONTINUIDAD ACREDITADA: $n DÍAS"
        TemaId.PSICODELIA -> "${porNumero(n, "Un día", "$n días")} sin que pare el disco"
        TemaId.NOUVEAU -> "${porNumero(n, "Un día", "$n días")} de flor en flor"
        TemaId.GALIA -> "${porNumero(n, "Una noche", "$n noches")} sin que se apague la hoguera"
        TemaId.ARCONTES -> "${porNumero(n, "Un día", "$n días")} sin que se apague la lámpara"
        TemaId.FRENTE -> "ENLACE SIN CORTES: $n DÍAS"
        TemaId.REFUGIO -> "DÍAS SIN INCIDENTES: $n"
        TemaId.ORDEN -> "$n VIGILIAS SIN FALTA"
        TemaId.VAPOR -> "${porNumero(n, "1 día", "$n días")} con la caldera encendida"
        TemaId.LABORATORIO -> "serie de ${porNumero(n, "1 sesión", "$n sesiones")}"
        TemaId.COLONOS -> "$n jornadas seguidas"
        TemaId.NAPOLEON -> "$n JOURS DE CAMPAGNE"
        TemaId.DECO -> "$n NOCHES DE GALA SEGUIDAS"
        TemaId.BOTANICO -> "${porNumero(n, "1 día", "$n días")} de herbario"
        TemaId.RUINAS -> "$n amaneceres seguidos entre la hiedra"
        TemaId.NAVIDAD -> "${porNumero(n, "1 noche", "$n noches")} junto al fuego"
        TemaId.SEDA -> "$n jornadas de caravana"
        TemaId.EDO -> "$n postas seguidas por el camino real"
        TemaId.GOTICO -> "${porNumero(n, "1 día", "$n días")} de oficio sin falta"
        TemaId.ARCANO -> "${porNumero(n, "1 noche", "$n noches")} sin perder el hilo"
        TemaId.ESPACIO -> "T+$n DÍAS EN ÓRBITA"
        // Cada día seguido baja diez metros: la presión sube un bar por cada diez metros, más el de la superficie.
        TemaId.ABISMO -> String.format(java.util.Locale.US, "COTA −%,d m · %d bar", n * 10, n + 1)
        TemaId.ANDALUS -> "${porNumero(n, "1 día seguido", "$n días seguidos")} · متتالية"
        TemaId.MESO -> "$n soles seguidos pintados en el códice"
        TemaId.MONGOL -> "$n ӨДӨР ДАРААЛАН"
        TemaId.RENACIMIENTO -> "$n giorni di fila"
        TemaId.PIRATA -> "$n singladuras sin tocar puerto"
        TemaId.URSS -> "ПЛАН: $n ДНЕЙ ПОДРЯД"
        TemaId.REVOLUCION -> "$n JOURS DE VERTU"
        TemaId.ANTIGUAS -> "$n JORNADAS DE CAMINO"
        TemaId.CUEVA -> "$n soles seguidos tras la manada"
        TemaId.BASICO -> "$n días seguidos"
    }

    val atras: String get() = when (tema) {
        TemaId.ROMANO -> "← cd .."
        TemaId.URBE -> "← si torna"
        TemaId.CIBER -> "<< cd .."
        TemaId.NEON -> "◂ al callejón"
        TemaId.HELENO -> "← ὀπίσω"
        TemaId.EGIPTO -> "← río abajo"
        TemaId.MEDIEVAL -> "← tornar"
        TemaId.TEMPLARIO -> "← volver grupas"
        TemaId.DISTOPIA -> "◄ RETROCEDER"
        // De día se vuelve a la calle; de noche, a la sala del baile.
        TemaId.PSICODELIA -> if (EstadoTema.cara == Cara.INTENSA) "← de vuelta a la sala" else "← de vuelta a la calle"
        TemaId.NOUVEAU -> "‹ à l'atelier"
        TemaId.GALIA -> "‹ de vuelta al oppidum"
        TemaId.ARCONTES -> "← de regreso"
        TemaId.FRENTE -> "‹ REPLEGARSE"
        TemaId.REFUGIO -> "< SALIR"
        TemaId.ORDEN -> "« REPLEGARSE"
        TemaId.VAPOR -> "← marcha atrás"
        TemaId.LABORATORIO -> "← anterior"
        TemaId.COLONOS -> "← pa' atrás"
        TemaId.NAPOLEON -> "← retirada"
        TemaId.DECO -> "← al vestíbulo"
        TemaId.BOTANICO -> "← regresar"
        TemaId.RUINAS -> "← por donde vine"
        TemaId.NAVIDAD -> "← volver a casa"
        TemaId.SEDA -> "← desandar"
        TemaId.EDO -> "← a la posta anterior"
        TemaId.URSS -> "◄ НАЗАД"
        TemaId.GOTICO -> "← redire"
        TemaId.ARCANO -> "← cerrar el legajo"
        TemaId.ESPACIO -> "◄ RETORNO"
        TemaId.ABISMO -> "▲ EMERGER"
        TemaId.ANDALUS -> "← رجوع"
        TemaId.MESO -> "← de vuelta por el sacbé"
        TemaId.MONGOL -> "◄ БУЦАХ"
        TemaId.RENACIMIENTO -> "← indietro"
        TemaId.PIRATA -> "← virar de bordo"
        TemaId.REVOLUCION -> "← retour"
        TemaId.ANTIGUAS -> "← volver al camino"
        TemaId.CUEVA -> "← de vuelta al abrigo"
        TemaId.BASICO -> "← volver"
    }
    val prefijo: String get() = when (tema) {
        TemaId.ROMANO -> "› "
        TemaId.URBE -> "– "
        TemaId.CIBER -> "$ "
        TemaId.NEON -> "⏵ "
        TemaId.HELENO -> "· "
        TemaId.EGIPTO -> "△ "
        TemaId.MEDIEVAL -> "¶ "
        TemaId.TEMPLARIO -> "✚ "
        TemaId.DISTOPIA -> "▪ "
        TemaId.PSICODELIA -> "‣ "          // la viñeta de imprenta de los programas de mano
        TemaId.NOUVEAU -> "~ "          // la línea de látigo
        TemaId.GALIA -> "— "
        TemaId.ARCONTES -> "⁘ "
        TemaId.FRENTE -> "× "          // la marca de lo ya cifrado
        TemaId.REFUGIO -> "> "
        TemaId.ORDEN -> "▸ "
        TemaId.VAPOR -> "⊙ "
        TemaId.LABORATORIO -> "○ "
        TemaId.COLONOS -> "☞ "
        TemaId.NAPOLEON -> "» "
        TemaId.DECO -> "◊ "
        TemaId.BOTANICO -> "⁂ "
        TemaId.RUINAS -> "↳ "
        TemaId.NAVIDAD -> "✦ "
        TemaId.SEDA -> "◇ "
        TemaId.EDO -> "・ "
        TemaId.URSS -> "▶ "
        TemaId.GOTICO -> "✠ "
        TemaId.ARCANO -> "⁜ "
        TemaId.ESPACIO -> "◦ "
        TemaId.ABISMO -> "↓ "
        TemaId.ANDALUS -> "◈ "
        TemaId.MESO -> "⁙ "
        TemaId.MONGOL -> "▹ "
        TemaId.RENACIMIENTO -> "✎ "
        TemaId.PIRATA -> "➳ "
        TemaId.REVOLUCION -> "• "
        TemaId.ANTIGUAS -> "◆ "
        TemaId.CUEVA -> "⁖ "
        TemaId.BASICO -> ""
    }

    /**
     * Lo que remata el título de Día y de Hoy, pegado al nombre de la pantalla. Casi todos los temas no llevan nada;
     * la terminal deja su cursor.
     */
    val sufijoTitulo: String get() = when (tema) {
        TemaId.ROMANO -> ""
        TemaId.URBE -> ""
        TemaId.CIBER -> "_"
        TemaId.NEON -> ""
        TemaId.HELENO -> ""
        TemaId.EGIPTO -> ""
        TemaId.MEDIEVAL -> ""
        TemaId.TEMPLARIO -> ""
        TemaId.DISTOPIA -> ""
        TemaId.PSICODELIA -> ""
        TemaId.NOUVEAU -> ""
        TemaId.GALIA -> ""
        TemaId.ARCONTES -> ""
        TemaId.FRENTE -> ""
        TemaId.REFUGIO -> ""
        TemaId.ORDEN -> ""
        TemaId.VAPOR -> ""
        TemaId.LABORATORIO -> ""
        TemaId.COLONOS -> ""
        TemaId.NAPOLEON -> ""
        TemaId.DECO -> ""
        TemaId.BOTANICO -> ""
        TemaId.RUINAS -> ""
        TemaId.NAVIDAD -> ""
        TemaId.SEDA -> ""
        TemaId.EDO -> ""
        TemaId.GOTICO -> ""
        TemaId.ARCANO -> ""
        TemaId.ESPACIO -> ""
        TemaId.ABISMO -> " ▾"                 // la flecha de bajada
        TemaId.ANDALUS -> ""
        TemaId.MESO -> ""
        TemaId.MONGOL -> ""
        TemaId.RENACIMIENTO -> ""
        TemaId.PIRATA -> ""
        TemaId.URSS -> ""
        TemaId.REVOLUCION -> ""
        TemaId.ANTIGUAS -> ""
        TemaId.CUEVA -> ""
        TemaId.BASICO -> ""
    }

    /**
     * Cómo se ve la fecha grande de Día (la que abre el calendario): la inscripción romana grande y espaciada, la terminal
     * sin adornos, la cursiva de la gaceta, el cartel en negrita… Ver [EstiloFecha].
     */
    val fechaGrande: EstiloFecha get() = when (tema) {
        TemaId.ROMANO -> EstiloFecha(1.27f, 1.8f, peso = 400)
        TemaId.URBE -> EstiloFecha(1.06f, 1.5f, peso = 600, abre = "⌄")
        TemaId.CIBER -> EstiloFecha(1.0f, 0.4f, abre = "↓")
        TemaId.NEON -> EstiloFecha(1.12f, 2.2f, peso = 600, abre = "▼")
        TemaId.HELENO -> EstiloFecha(1.12f, 3.0f, peso = 500, abre = "▿")
        TemaId.EGIPTO -> EstiloFecha(1.1f, 0.8f, peso = 700, abre = "▽")
        TemaId.MEDIEVAL -> EstiloFecha(1.1f, 0.3f)
        TemaId.TEMPLARIO -> EstiloFecha(1.08f, 1.0f, abre = "☩")
        TemaId.DISTOPIA -> EstiloFecha(1.12f, 1.6f, peso = 700, abre = "▼")
        TemaId.PSICODELIA -> EstiloFecha(0.98f, 0.3f, abre = "◉")
        TemaId.NOUVEAU -> EstiloFecha(1.04f, 0.5f, abre = "~")
        TemaId.GALIA -> EstiloFecha(1.06f, 0.5f, peso = 800, abre = "›")
        TemaId.ARCONTES -> EstiloFecha(1.06f, 0.4f, peso = 700, abre = "⁘")
        // Michroma es ancha y de un solo peso: más chica y poco abierta.
        TemaId.FRENTE -> EstiloFecha(0.86f, 0.8f, abre = "+")
        TemaId.REFUGIO -> EstiloFecha(1.15f, 0.8f, abre = "▼")
        TemaId.ORDEN -> EstiloFecha(1.08f, 2.4f)
        TemaId.VAPOR -> EstiloFecha(1.16f, 0.4f, abre = "⇓")
        TemaId.LABORATORIO -> EstiloFecha(0.96f, 2.6f, peso = 400, abre = "▿")
        TemaId.COLONOS -> EstiloFecha(1.06f, 0.5f, cursiva = true)
        TemaId.NAPOLEON -> EstiloFecha(1.04f, 2.2f, peso = 600)
        TemaId.DECO -> EstiloFecha(1.14f, 3.4f, peso = 400, abre = "◊")
        TemaId.BOTANICO -> EstiloFecha(1.0f, 0.2f, cursiva = true, abre = "▿")
        TemaId.RUINAS -> EstiloFecha(1.08f, 0.9f, abre = "⌄")
        TemaId.NAVIDAD -> EstiloFecha(1.1f, 1.4f)
        TemaId.SEDA -> EstiloFecha(1.08f, 0.6f, abre = "▿")
        TemaId.EDO -> EstiloFecha(0.98f, 0.2f, peso = 600, abre = "◎")   // el nijūmaru, el doble círculo de «muy bien»
        TemaId.GOTICO -> EstiloFecha(1.16f, 0.6f)
        TemaId.ARCANO -> EstiloFecha(1.08f, 0.4f, cursiva = true, abre = "†")
        TemaId.ESPACIO -> EstiloFecha(0.92f, 2.8f, peso = 500, abre = "▼")
        TemaId.ABISMO -> EstiloFecha(1.12f, 1.2f, peso = 600, abre = "⤓")
        TemaId.ANDALUS -> EstiloFecha(1.06f, 1.0f, peso = 500)
        TemaId.MESO -> EstiloFecha(1.08f, 1.4f, peso = 700, abre = "⁘")
        TemaId.MONGOL -> EstiloFecha(1.1f, 1.8f, peso = 700, abre = "▼")
        TemaId.RENACIMIENTO -> EstiloFecha(1.14f, 0f)
        TemaId.PIRATA -> EstiloFecha(1.06f, 0.9f, abre = "⇣")
        TemaId.URSS -> EstiloFecha(1.18f, 1.2f, abre = "▼")
        TemaId.REVOLUCION -> EstiloFecha(1.08f, 2.0f, cursiva = true)
        TemaId.ANTIGUAS -> EstiloFecha(1.1f, 2.6f, peso = 600)
        TemaId.CUEVA -> EstiloFecha(1.24f, 1.1f, peso = 700, abre = "⁝")
        TemaId.BASICO -> EstiloFecha(1.0f, 0f)
    }

    /** Un texto corto del tema (ver [Textos]); si faltara, la clave misma. */
    fun texto(clave: String): String = Textos.de(tema, clave) ?: clave

    /** Rótulos de los widgets. */
    fun widget(clave: String): String = Temas.widget(tema, clave)

    /**
     * Claves en latín de las líneas «clave = valor» (Día, widget «hoy»), en la lengua o la jerga del tema: latín en el
     * romano, latín litúrgico en el gótico, castellano antiguo en el scriptorium, francés en el Imperio y la Revolución,
     * chino, árabe, ruso y mongol en sus temas, y el español de cada oficio en los demás. Ver [Claves].
     */
    fun clave(c: String): String {
        val sangria = c.takeWhile { it == ' ' }
        val k = c.trim()
        fun es(jerga: Map<String, String>) = jerga[k] ?: CLAVES_ES[k]
        val v = when (tema) {
            TemaId.ROMANO -> k
            TemaId.URBE -> CLAVES_URBE[k]
            TemaId.CIBER -> CLAVES_CIBER[k]
            TemaId.NEON -> es(CLAVES_NEON)
            TemaId.HELENO -> CLAVES_GRIEGO[k]
            TemaId.EGIPTO -> es(CLAVES_EGIPTO)
            TemaId.MEDIEVAL -> Claves.CASTELLANO_ANTIGUO[k]
            TemaId.TEMPLARIO -> Claves.ANCIEN_FRANCES[k]
            TemaId.DISTOPIA -> es(Claves.DISTOPIA)?.uppercase()
            TemaId.PSICODELIA -> es(Claves.PSICODELIA)
            TemaId.NOUVEAU -> es(Claves.NOUVEAU)
            TemaId.GALIA -> es(Claves.GALIA)
            TemaId.ARCONTES -> es(Claves.ARCONTES)
            TemaId.FRENTE -> es(Claves.FRENTE)?.uppercase()
            TemaId.REFUGIO -> es(Claves.REFUGIO)
            TemaId.ORDEN -> es(Claves.ORDEN)?.uppercase()
            TemaId.VAPOR -> es(Claves.VAPOR)
            TemaId.LABORATORIO -> es(Claves.LABORATORIO)
            TemaId.COLONOS -> es(Claves.COLONOS)
            TemaId.NAPOLEON -> Claves.NAPOLEON[k] ?: Claves.FRANCES[k]
            TemaId.DECO -> es(Claves.DECO)
            TemaId.BOTANICO -> es(Claves.BOTANICO)
            TemaId.RUINAS -> es(Claves.RUINAS)
            TemaId.NAVIDAD -> es(Claves.NAVIDAD)
            TemaId.SEDA -> Claves.CHINO[k]
            TemaId.EDO -> Claves.JAPONES[k]
            TemaId.URSS -> Claves.RUSO[k]
            TemaId.GOTICO -> Claves.GOTICO[k] ?: k
            TemaId.ARCANO -> es(Claves.ARCANO)
            TemaId.ESPACIO -> es(Claves.ESPACIO)?.uppercase()
            TemaId.ABISMO -> es(Claves.ABISMO)?.uppercase()
            TemaId.ANDALUS -> Claves.ARABE[k]
            TemaId.MESO -> es(CLAVES_MESO)
            TemaId.MONGOL -> Claves.MONGOL[k]
            TemaId.RENACIMIENTO -> CLAVES_IT[k]
            TemaId.PIRATA -> es(Claves.PIRATA)
            TemaId.REVOLUCION -> (Claves.REVOLUCION[k] ?: Claves.FRANCES[k])?.uppercase()
            TemaId.ANTIGUAS -> es(Claves.ANTIGUAS)?.uppercase()
            TemaId.CUEVA -> es(Claves.CUEVA)
            TemaId.BASICO -> CLAVES_ES[k]
        }
        // Las claves nuevas que un tema todavía no traduce (esquema 21: «casus», los episodios) van en español, no en latín.
        // (El romano ya devolvió la clave latina: v no es null.)
        return sangria + (v ?: (if (k in NUEVAS_ES) CLAVES_ES[k] else null) ?: k)
    }

    private val NUEVAS_ES = setOf("casus")

    /** Letras que no se leen sin saber la lengua: griego, cirílico, árabe, mongol, chino, japonés y coreano. */
    private val AJENAS = Regex("[\\u0370-\\u03FF\\u1F00-\\u1FFF\\u0400-\\u052F\\u0600-\\u06FF\\u1800-\\u18AF\\u3000-\\u303F\\u3040-\\u30FF\\u4E00-\\u9FFF\\uAC00-\\uD7AF]")

    /** Si [t] lleva letras de un alfabeto que no se lee sin saber la lengua (griego, cirílico, árabe, mongol, chino). */
    fun ajeno(t: String): Boolean = AJENAS.containsMatchIn(t)

    /**
     * Para el reporte del día: el español de la clave cuando la del tema va en otro alfabeto («ὕπνος» → «sueño»). Si la
     * del tema ya se lee (latín, italiano, francés, jerga en español), nada: la palabra del tema se queda y solo se
     * complementa donde haría falta saber la lengua.
     */
    fun claveEspanol(c: String): String? {
        val k = c.trim()
        return if (ajeno(clave(k))) (CLAVES_ES[k] ?: k).replace('_', ' ') else null
    }

    /** [t] y, si va en otro alfabeto, su español al lado: «Ἡμέρα · Llenar el día». */
    fun conEspanol(t: String, espanol: String): String = if (ajeno(t)) "$t · $espanol" else t

    private val CLAVES_CIBER = mapOf(
        "horologium" to "watch", "somnus" to "sleep", "stadia" to "stages", "cor" to "heart", "passus" to "steps", "motus" to "motion",
        "iter" to "route", "exercitatio" to "workout", "loca" to "places", "telephonum" to "screen", "telephon" to "screen", "usus" to "usage",
        "monita" to "notifs", "musica" to "music", "imagines" to "photos", "fasti" to "agenda", "caelum" to "sky", "lux" to "daylight",
        "aer" to "air", "corpus" to "body", "nutritio" to "food", "cibus" to "meals", "robur" to "gym", "musculi" to "muscles",
        "voces" to "calls", "soni" to "audio", "retia" to "wifi", "lumen" to "light", "vis" to "charge", "lectio" to "kindle",
        "strepitus" to "noise", "luna" to "moon", "dias" to "days", "animus" to "mood", "optimus" to "best", "momenta" to "events",
        "svmptvs" to "spent", "memorabilia" to "milestones", "ascensvs" to "climbing", "casus" to "episodes",
        "dies" to "days", "quaestiones" to "tests", "celeritas" to "reaction", "bibliotheca" to "library", "synchronia" to "sync", "opera" to "works", "iudicium" to "review", "citatio" to "quote", "sententia" to "phrase", "orbis" to "world", "nova" to "new", "mirabilia" to "sites", "somnium" to "dream", "epistulae" to "letters", "aperta" to "opened", "initium" to "start", "finis" to "end", "pessimus" to "worst", "personae" to "people", "themata" to "topics", "praeclarum" to "top", "dies felix" to "best_day", "apps" to "apps",
        "consuetudo" to "habits", "series" to "streak", "palmae" to "achievements", "reditus" to "income",
    )

    /** La jerga de la calle de Ciudad neón: lo que no renombra queda en español. */
    private val CLAVES_NEON = mapOf(
        "somnus" to "catre", "animus" to "vibra", "svmptvs" to "créditos", "personae" to "banda", "palmae" to "fichas",
        "epistulae" to "recados", "consuetudo" to "rutina", "caelum" to "smog", "lux" to "luz_de_arriba", "loca" to "esquinas",
        "cibus" to "puestos", "momenta" to "chismes", "imagines" to "capturas", "musica" to "beats", "orbis" to "otras_ciudades",
        "passus" to "cuadras", "cor" to "pulso", "iter" to "bajada", "telephonum" to "pantallita", "telephon" to "pantallita",
        "aer" to "vapor", "strepitus" to "barullo", "lumen" to "neón", "series" to "noches_seguidas", "reditus" to "lana",
        "dies" to "noches", "dias" to "noches", "horologium" to "reloj_de_pulso", "robur" to "dojo", "voces" to "llamadas",
        "nutritio" to "lo_que_comí", "optimus" to "la_mejor", "memorabilia" to "lo_memorable", "ascensvs" to "escaleras",
    )
    private val CLAVES_GRIEGO = mapOf(
        "horologium" to "ὡρολόγιον", "somnus" to "ὕπνος", "stadia" to "στάδια", "cor" to "καρδία", "passus" to "βήματα", "motus" to "κίνησις",
        "iter" to "ὁδός", "exercitatio" to "ἄσκησις", "loca" to "τόποι", "telephonum" to "ὀθόνη", "telephon" to "ὀθόνη", "usus" to "χρῆσις",
        "monita" to "σήματα", "musica" to "μουσική", "imagines" to "εἰκόνες", "fasti" to "ἔργα", "caelum" to "οὐρανός", "lux" to "φῶς",
        "aer" to "ἀήρ", "corpus" to "σῶμα", "nutritio" to "τροφή", "cibus" to "σιτία", "robur" to "ῥώμη", "musculi" to "μύες",
        "voces" to "φωναί", "soni" to "ἦχοι", "retia" to "δίκτυα", "lumen" to "φέγγος", "vis" to "δύναμις", "lectio" to "ἀνάγνωσις",
        "strepitus" to "θόρυβος", "luna" to "σελήνη", "dias" to "ἡμέραι", "animus" to "θυμός", "optimus" to "ἄριστος", "momenta" to "καιροί",
        "svmptvs" to "δαπάνη", "memorabilia" to "μνημεῖα", "ascensvs" to "ἀνάβασις",
        "dies" to "ἡμέραι", "quaestiones" to "ἐρωτήσεις", "celeritas" to "ταχύτης", "bibliotheca" to "βιβλιοθήκη", "synchronia" to "συγχρονία", "opera" to "ἔργα", "iudicium" to "κρίσις", "citatio" to "χωρίον", "sententia" to "γνώμη", "orbis" to "οἰκουμένη", "nova" to "νέα", "mirabilia" to "θαύματα", "somnium" to "ὄνειρος", "epistulae" to "ἐπιστολαί", "aperta" to "ἀνοιχθεῖσα", "initium" to "ἀρχή", "finis" to "τέλος", "pessimus" to "κάκιστος", "personae" to "πρόσωπα", "themata" to "θέματα", "praeclarum" to "ἄριστον", "dies felix" to "εὐτυχὴς ἡμέρα",
        "consuetudo" to "ἔθη", "series" to "σειρά", "palmae" to "νῖκαι", "reditus" to "πρόσοδος",
    )
    /** Las claves del día en la jerga de la oficina del escriba: el corazón, la estera, la paleta, el pan y la cerveza. */
    private val CLAVES_EGIPTO = mapOf(
        "horologium" to "clepsidra", "somnus" to "sueño_en_la_estera", "stadia" to "horas_de_la_noche", "cor" to "latido", "passus" to "pasos", "motus" to "andar",
        "iter" to "camino", "exercitatio" to "trabajo_del_cuerpo", "loca" to "orillas", "telephonum" to "paleta", "telephon" to "paleta", "usus" to "uso_de_la_paleta",
        "monita" to "heraldos", "musica" to "arpa", "imagines" to "relieves", "fasti" to "rollo_de_los_días", "caelum" to "cielo_de_Nut", "lux" to "luz_de_Ra",
        "aer" to "aire", "corpus" to "cuerpo", "nutritio" to "pan_y_cerveza", "cibus" to "comidas", "robur" to "fuerza", "musculi" to "miembros",
        "voces" to "mensajeros", "soni" to "sonidos", "retia" to "canales", "lumen" to "lámpara", "vis" to "carga", "lectio" to "lectura",
        "strepitus" to "ruido", "luna" to "luna_de_Jonsu", "dias" to "días", "animus" to "corazón", "optimus" to "lo_mejor", "momenta" to "sucesos",
        "svmptvs" to "raciones", "memorabilia" to "estelas", "ascensvs" to "subida",
        "dies" to "días", "quaestiones" to "preguntas", "celeritas" to "reflejo", "bibliotheca" to "casa_de_los_libros", "synchronia" to "copias", "opera" to "obras", "iudicium" to "juicio", "citatio" to "enseñanza", "sententia" to "máxima", "orbis" to "mundo", "nova" to "nuevo", "mirabilia" to "maravillas", "somnium" to "lo_soñado", "epistulae" to "papiros_sellados", "aperta" to "abierto", "initium" to "comienzo", "finis" to "fin", "pessimus" to "lo_peor", "personae" to "rostros", "themata" to "asuntos", "praeclarum" to "lo_más_justo", "dies felix" to "día_feliz",
        "consuetudo" to "costumbres", "series" to "racha", "palmae" to "ofrendas", "reditus" to "ingresos",
    )
    /** Las claves del día en la voz del escriba del códice: el petate, el sacbé, el espejo de obsidiana, el maíz y el cacao. */
    private val CLAVES_MESO = mapOf(
        "horologium" to "cuenta_del_sol", "somnus" to "sueño_en_el_petate", "stadia" to "tramos_de_la_noche", "cor" to "pulso", "passus" to "pasos_en_el_sacbé", "motus" to "andanza",
        "iter" to "camino_blanco", "exercitatio" to "esfuerzo", "loca" to "parajes", "telephonum" to "espejo_de_obsidiana", "telephon" to "espejo_de_obsidiana", "usus" to "uso_del_espejo",
        "monita" to "caracolas", "musica" to "tambor_y_flauta", "imagines" to "pinturas", "fasti" to "cuenta_de_los_días", "caelum" to "cielo", "lux" to "luz_del_sol",
        "aer" to "viento", "corpus" to "cuerpo", "nutritio" to "maíz_y_cacao", "cibus" to "comidas", "robur" to "fuerza", "musculi" to "brazos",
        "voces" to "voces", "soni" to "sonidos", "retia" to "redes", "lumen" to "tea", "vis" to "carga", "lectio" to "lectura_de_glifos",
        "strepitus" to "ruido", "luna" to "luna", "dias" to "días", "animus" to "ánimo", "optimus" to "lo_mejor", "momenta" to "sucesos",
        "svmptvs" to "cacao_gastado", "memorabilia" to "monumentos", "ascensvs" to "gradas_subidas",
        "dies" to "días", "quaestiones" to "preguntas", "celeritas" to "reflejos", "bibliotheca" to "casa_de_los_códices", "synchronia" to "copias", "opera" to "obras", "iudicium" to "juicio", "citatio" to "palabra_antigua", "sententia" to "dicho", "orbis" to "mundo", "nova" to "nuevo", "mirabilia" to "maravillas", "somnium" to "lo_soñado", "epistulae" to "mensajes_pintados", "aperta" to "abierto", "initium" to "comienzo", "finis" to "fin", "pessimus" to "lo_peor", "personae" to "gente", "themata" to "asuntos", "praeclarum" to "lo_más_alto", "dies felix" to "día_propicio",
        "consuetudo" to "costumbres", "series" to "cuenta_seguida", "palmae" to "plumas_de_quetzal", "reditus" to "tributo",
    )
    private val CLAVES_ES = mapOf(
        "horologium" to "reloj", "somnus" to "sueño", "stadia" to "fases", "cor" to "corazón", "passus" to "pasos", "motus" to "movimiento",
        "iter" to "ruta", "exercitatio" to "ejercicio", "loca" to "lugares", "telephonum" to "pantalla", "telephon" to "pantalla", "usus" to "uso",
        "monita" to "avisos", "musica" to "música", "imagines" to "fotos", "fasti" to "agenda", "caelum" to "clima", "lux" to "luz_día",
        "aer" to "aire", "corpus" to "cuerpo", "nutritio" to "nutrición", "cibus" to "comidas", "robur" to "gimnasio", "musculi" to "músculos",
        "voces" to "llamadas", "soni" to "audio", "retia" to "wifi", "lumen" to "luz", "vis" to "carga", "lectio" to "lectura",
        "strepitus" to "ruido", "luna" to "luna", "dias" to "días", "animus" to "ánimo", "optimus" to "mejor", "momenta" to "momentos",
        "svmptvs" to "gasto", "memorabilia" to "fechas_señaladas", "ascensvs" to "escalada", "casus" to "episodios",
        "dies" to "días", "quaestiones" to "cuestionarios", "celeritas" to "reacción", "bibliotheca" to "biblioteca", "synchronia" to "sincronía", "opera" to "obras", "iudicium" to "opinión", "citatio" to "cita", "sententia" to "frase", "orbis" to "mundo", "nova" to "nuevo", "mirabilia" to "maravillas", "somnium" to "soñé", "epistulae" to "cartas", "aperta" to "abierta", "initium" to "inicio", "finis" to "fin", "pessimus" to "peor", "personae" to "personas", "themata" to "temas", "praeclarum" to "la_mejor", "dies felix" to "día_feliz",
        "consuetudo" to "hábitos", "series" to "racha", "palmae" to "logros", "reditus" to "ingresos",
    )

    private val CLAVES_IT = mapOf(
        "horologium" to "orologio", "somnus" to "sonno", "stadia" to "fasi", "cor" to "cuore", "passus" to "passi", "motus" to "moto",
        "iter" to "cammino", "exercitatio" to "esercizio", "loca" to "luoghi", "telephonum" to "schermo", "telephon" to "schermo", "usus" to "uso",
        "monita" to "avvisi", "musica" to "musica", "imagines" to "immagini", "fasti" to "agenda", "caelum" to "cielo", "lux" to "luce_del_dì",
        "aer" to "aria", "corpus" to "corpo", "nutritio" to "nutrimento", "cibus" to "pasti", "robur" to "palestra", "musculi" to "muscoli",
        "voces" to "chiamate", "soni" to "suoni", "retia" to "reti", "lumen" to "lume", "vis" to "carica", "lectio" to "lettura",
        "strepitus" to "rumore", "luna" to "luna", "dias" to "giorni", "animus" to "animo", "optimus" to "migliore", "momenta" to "momenti",
        "svmptvs" to "spesa", "memorabilia" to "memorie", "ascensvs" to "scalata",
        "dies" to "giorni", "quaestiones" to "questionari", "celeritas" to "riflessi", "bibliotheca" to "biblioteca", "synchronia" to "sincronia", "opera" to "opere", "iudicium" to "giudizio", "citatio" to "citazione", "sententia" to "sentenza", "orbis" to "mondo", "nova" to "nuovo", "mirabilia" to "meraviglie", "somnium" to "sogno", "epistulae" to "lettere", "aperta" to "aperta", "initium" to "inizio", "finis" to "fine", "pessimus" to "peggiore", "personae" to "persone", "themata" to "temi", "praeclarum" to "il_migliore", "dies felix" to "giorno_felice",
        "consuetudo" to "abitudini", "series" to "serie", "palmae" to "traguardi", "reditus" to "entrate",
    )
    /** El italiano de la calle de hoy (no el de los cuadernos del Renacimiento): «dormita», «battito», «cellulare». */
    private val CLAVES_URBE = mapOf(
        "horologium" to "smartwatch", "somnus" to "dormita", "stadia" to "fasi del sonno", "cor" to "battito", "passus" to "passi", "motus" to "movimento",
        "iter" to "percorso", "exercitatio" to "allenamento", "loca" to "posti", "telephonum" to "cellulare", "telephon" to "cellulare", "usus" to "utilizzo",
        "monita" to "notifiche", "musica" to "musica", "imagines" to "foto", "fasti" to "impegni", "caelum" to "meteo", "lux" to "luce",
        "aer" to "aria", "corpus" to "fisico", "nutritio" to "alimentazione", "cibus" to "pasti", "robur" to "palestra", "musculi" to "muscoli",
        "voces" to "telefonate", "soni" to "audio", "retia" to "wi-fi", "lumen" to "luminosità", "vis" to "batteria", "lectio" to "letture",
        "strepitus" to "rumore", "luna" to "luna", "dias" to "giornate", "animus" to "umore", "optimus" to "il top", "momenta" to "momenti",
        "svmptvs" to "spese", "memorabilia" to "ricordi", "ascensvs" to "arrampicata",
        "dies" to "giornate", "quaestiones" to "test", "celeritas" to "prontezza", "bibliotheca" to "libreria", "synchronia" to "sincronizzazione", "opera" to "opere", "iudicium" to "voto", "citatio" to "citazione", "sententia" to "frase", "orbis" to "mondo", "nova" to "novità", "mirabilia" to "monumenti", "somnium" to "sogno", "epistulae" to "lettere", "aperta" to "aperta", "initium" to "inizio", "finis" to "fine", "pessimus" to "il peggio", "personae" to "gente", "themata" to "argomenti", "praeclarum" to "il meglio", "dies felix" to "giornata top",
        "consuetudo" to "abitudini", "series" to "di fila", "palmae" to "medaglie", "reditus" to "entrate",
    )
    private val MESES_ANDALUSIES = listOf("Yanáyir", "Fibráyir", "Maris", "Abril", "Mayu", "Yunyu", "Yulyu", "Gusht", "Shutanbir", "Uktubar", "Nunbir", "Duyanbir")

    private val SEMANA_ES = listOf("LUN", "MAR", "MIÉ", "JUE", "VIE", "SÁB", "DOM")
    private val SEMANA_LARGA = listOf("lunes", "martes", "miércoles", "jueves", "viernes", "sábado", "domingo")
    private val MESES_ES = listOf("ENE", "FEB", "MAR", "ABR", "MAY", "JUN", "JUL", "AGO", "SEP", "OCT", "NOV", "DIC")
    private val MESES_LARGOS = listOf("enero", "febrero", "marzo", "abril", "mayo", "junio", "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre")
    /** Arcontes: los meses por su número ordinal, como los cuenta la Biblia hebrea. */
    private val ORDINALES_MES = listOf("primero", "segundo", "tercero", "cuarto", "quinto", "sexto", "séptimo", "octavo", "noveno", "décimo", "undécimo", "duodécimo")
}

/**
 * La fecha grande de Día. [escala] multiplica el tamaño de `titleLarge` del tema; [espaciado] (en sp) separa las letras;
 * [peso] (100–900) cambia el grueso o, si es null, deja el del tema; [cursiva] la inclina; [abre] es el signo que invita a
 * abrir el calendario.
 */
data class EstiloFecha(val escala: Float, val espaciado: Float, val peso: Int? = null, val cursiva: Boolean = false, val abre: String = "▾")

/** Griego antiguo: nombres de secciones, numerales jónicos y el calendario macedonio de Alejandro. */
object Griego {
    /** Numerales jónicos (alfabéticos). El 6 se escribe ΣΤ, como en la tradición griega posterior. */
    fun numeral(n: Int): String {
        if (n <= 0 || n >= 10000) return n.toString()
        val u = listOf("", "Α", "Β", "Γ", "Δ", "Ε", "ΣΤ", "Ζ", "Η", "Θ")
        val d = listOf("", "Ι", "Κ", "Λ", "Μ", "Ν", "Ξ", "Ο", "Π", "Ϟ")
        val c = listOf("", "Ρ", "Σ", "Τ", "Υ", "Φ", "Χ", "Ψ", "Ω", "Ϡ")
        val m = n / 1000; val r = n % 1000
        return (if (m > 0) "͵" + u[m] else "") + c[r / 100] + d[(r / 10) % 10] + u[r % 10] + "ʹ"
    }

    /**
     * Meses del calendario macedonio, el que usaba la corte de Alejandro, en la correspondencia
     * que fijaron después las ciudades helenísticas (Dios ≈ noviembre … Hiperbereteo ≈ octubre).
     */
    val MESES = listOf("ΑΥΔΝΑΙΟΣ", "ΠΕΡΙΤΙΟΣ", "ΔΥΣΤΡΟΣ", "ΞΑΝΔΙΚΟΣ", "ΑΡΤΕΜΙΣΙΟΣ", "ΔΑΙΣΙΟΣ", "ΠΑΝΗΜΟΣ", "ΛΩΟΣ", "ΓΟΡΠΙΑΙΟΣ", "ΥΠΕΡΒΕΡΕΤΑΙΟΣ", "ΔΙΟΣ", "ΑΠΕΛΛΑΙΟΣ")
    private val MESES_GEN = listOf("ΑΥΔΝΑΙΟΥ", "ΠΕΡΙΤΙΟΥ", "ΔΥΣΤΡΟΥ", "ΞΑΝΔΙΚΟΥ", "ΑΡΤΕΜΙΣΙΟΥ", "ΔΑΙΣΙΟΥ", "ΠΑΝΗΜΟΥ", "ΛΩΟΥ", "ΓΟΡΠΙΑΙΟΥ", "ΥΠΕΡΒΕΡΕΤΑΙΟΥ", "ΔΙΟΥ", "ΑΠΕΛΛΑΙΟΥ")
    /** Días con sus dioses, como los romanos: Selene, Ares, Hermes, Zeus, Afrodita, Cronos, Helios. */
    val SEMANA = listOf("ΣΕΛ", "ΑΡΕ", "ΕΡΜ", "ΔΙΟ", "ΑΦΡ", "ΚΡΟ", "ΗΛΙ")

    fun fecha(iso: String): String = runCatching {
        val d = Fechas.parse(iso)
        "${numeral(d.dayOfMonth)} ${MESES_GEN[d.monthValue - 1]} · ${numeral(d.year)}"
    }.getOrDefault(iso)

    private val NOMBRES = mapOf(
        "Mundo" to "ΟΙΚΟΥΜΕΝΗ", "Patrimonio Mundial" to "ΘΑΥΜΑΤΑ", "Mapa para rascar" to "ΠΙΝΑΞ ΤΗΣ ΓΗΣ", "Ciudades visitadas" to "ΠΟΛΕΙΣ",
        "Biblioteca de sueños" to "ΟΝΕΙΡΟΙ", "Cartas" to "ΕΠΙΣΤΟΛΑΙ", "Escribir una carta" to "ΓΡΑΦΕ ΕΠΙΣΤΟΛΗΝ", "Carta" to "ΕΠΙΣΤΟΛΗ", "Conocerte" to "ΓΝΩΘΙ ΣΑΥΤΟΝ", "Brújula política" to "ΠΟΛΙΤΕΙΑ", "Mapas" to "ΧΑΡΤΑΙ", "Salud" to "ΥΓΕΙΑ", "Tus apps" to "ΟΡΓΑΝΑ", "Otras vidas" to "ΑΛΛΟΙ ΒΙΟΙ", "Logros" to "ΝΙΚΑΙ", "Tu año en historias" to "ΤΟ ΕΤΟΣ ΣΟΥ", "Anoche" to "ΧΘΕΣ ΝΥΚΤΟΣ", "Selladas" to "ΣΕΣΗΜΑΣΜΕΝΑΙ", "Listas para abrir" to "ΠΡΟΣ ΑΝΟΙΞΙΝ", "A otras personas" to "ΠΡΟΣ ΑΛΛΟΥΣ", "Del pasado" to "ΕΚ ΤΟΥ ΠΑΡΕΛΘΟΝΤΟΣ", "Tus mapas" to "ΧΑΡΤΑΙ", "Tus calles" to "ΟΔΟΙ", "Tú" to "ΣΥ", "Con quién vives" to "ΟΙΚΟΣ", "A quién ves más" to "ΦΙΛΟΙ", "Pareja" to "ΣΥΖΥΓΟΣ", "A qué te dedicas" to "ΕΡΓΟΝ", "Tus costumbres" to "ΤΡΟΠΟΙ", "Lo que está pasando en tu vida" to "ΝΥΝ", "Cómo ha cambiado" to "ΜΕΤΑΒΟΛΑΙ", "Tu brújula" to "ΠΥΞΙΣ", "Los cinco ejes" to "ΠΕΝΤΕ ΑΞΟΝΕΣ", "Qué cambió" to "ΤΙ ΜΕΤΕΒΛΗΘΗ", "Lo que viviste cada año" to "ΧΡΟΝΙΚΑ", "¿Para quién?" to "ΤΙΝΙ;", "La carta" to "Η ΕΠΙΣΤΟΛΗ", "Donde más has estado" to "ΟΠΟΥ ΜΑΛΙΣΤΑ",
        "Día" to "ΗΜΕΡΑ", "Momentos" to "ΚΑΙΡΟΙ", "Gastos" to "ΔΑΠΑΝΑΙ", "Explorar" to "ΙΣΤΟΡΙΑ", "Más" to "ΤΑ ΛΟΙΠΑ",
        "Hábitos" to "ΕΘΗ", "Cartas al futuro" to "ΕΠΙΣΤΟΛΑΙ", "Experimentos personales" to "ΠΕΙΡΑΙ", "Cómo leer tus datos" to "ΕΠΙΣΤΗΜΗ", "Guía científica" to "ΕΠΙΣΤΗΜΗ",
        "Cuestionarios" to "ΕΡΩΤΗΣΕΙΣ", "Prueba de reacción" to "ΤΑΧΟΣ", "Lugares" to "ΤΟΠΟΙ", "Datos" to "ΑΡΧΕΙΟΝ",
        "Permisos y sensores" to "ΑΙΣΘΗΣΕΙΣ", "Ajustes" to "ΤΑΞΙΣ", "Reportes" to "ΥΠΟΜΝΗΜΑΤΑ", "Bienvenido" to "ΧΑΙΡΕ",
        "Calendario" to "ΗΜΕΡΟΛΟΓΙΟΝ", "Escalada" to "ΑΝΑΒΑΣΙΣ", "Obras" to "ΕΡΓΑ", "Tu año" to "ΕΝΙΑΥΤΟΣ",
        "Privacidad" to "ΑΠΟΡΡΗΤΑ", "Gimnasio" to "ΓΥΜΝΑΣΙΟΝ", "Análisis" to "ΑΝΑΛΥΣΙΣ", "Totales" to "ΣΥΝΟΛΑ", "Mapa" to "ΧΑΡΤΗΣ",
        "Sueño" to "ΥΠΝΟΣ", "Contexto" to "ΠΕΡΙΣΤΑΣΙΣ", "Hitos" to "ΜΝΗΜΕΙΑ", "Episodios" to "ΠΑΘΗ", "Ánimo y cuerpo" to "ΨΥΧΗ ΚΑΙ ΣΩΜΑ",
        "Lectura del día" to "ΘΕΩΡΙΑ", "Lo mejor y lo peor" to "ΑΡΙΣΤΟΝ ΚΑΙ ΚΑΚΙΣΤΟΝ", "Medicamentos" to "ΦΑΡΜΑΚΑ",
        "Seguimiento privado" to "ΑΠΟΡΡΗΤΟΝ", "Diario" to "ΕΦΗΜΕΡΙΔΕΣ", "Predicción" to "ΜΑΝΤΕΙΑ", "Momentos de este día" to "ΚΑΙΡΟΙ ΤΗΣ ΗΜΕΡΑΣ",
        "Este día hace un año" to "ΠΕΡΥΣΙ", "Lo que registró el teléfono" to "ΙΧΝΗ", "Registrar" to "ΓΡΑΦΕΙΝ", "Ahora mismo estoy…" to "ΝΥΝ",
        "Últimos 30 días" to "ΤΡΙΑΚΟΝΤΑ ΗΜΕΡΑΙ", "Cobertura" to "ΣΥΝΕΧΕΙΑ", "Cruzar dos variables" to "ΣΥΓΚΡΙΣΙΣ",
        "Las relaciones más marcadas" to "ΣΧΕΣΕΙΣ", "¿Qué tan bien te conoces?" to "ΓΝΩΘΙ ΣΕΑΥΤΟΝ", "A qué hora aparecen tus emociones" to "ΩΡΑΙ",
        "Personas, temas e hitos" to "ΠΡΟΣΩΠΑ", "Lugares y ánimo" to "ΤΟΠΟΙ ΚΑΙ ΘΥΜΟΣ", "Medir" to "ΜΕΤΡΕΙΝ", "Entenderte" to "ΓΙΓΝΩΣΚΕΙΝ",
        "Sistema" to "ΜΗΧΑΝΗ", "Mapa emocional" to "ΧΑΡΤΗΣ", "Tus lugares" to "ΟΙ ΣΟΙ ΤΟΠΟΙ", "Resultado" to "ΑΠΟΤΕΛΕΣΜΑ",
        "Historial" to "ΧΡΟΝΙΚΑ", "Exportar" to "ΕΞΑΓΩΓΗ", "Importar" to "ΕΙΣΑΓΩΓΗ", "Respaldo automático" to "ΦΥΛΑΚΗ",
        "Google Drive" to "ΘΗΣΑΥΡΟΣ", "Resumen" to "ΚΕΦΑΛΑΙΑ", "Avisos" to "ΣΗΜΕΙΑ", "Ubicación" to "ΤΟΠΟΣ", "Cuerpo" to "ΣΩΜΑ",
        "Teléfono" to "ΤΗΛΕΦΩΝΟΝ", "Entorno" to "ΠΕΡΙΒΑΛΛΟΝ", "Clima" to "ΟΥΡΑΝΟΣ", "Movimiento" to "ΚΙΝΗΣΙΣ", "Música" to "ΜΟΥΣΙΚΗ",
        "Agenda" to "ΗΜΕΡΟΛΟΓΙΟΝ", "Comida" to "ΤΡΟΦΗ", "Dinero" to "ΧΡΗΜΑΤΑ", "Social" to "ΦΙΛΙΑ", "Cultura" to "ΠΑΙΔΕΙΑ",
        "Diario y mente" to "ΨΥΧΗ", "Índices" to "ΚΑΤΑΛΟΓΟΙ", "Herramientas" to "ΟΡΓΑΝΑ", "Spotify en vivo" to "ΜΟΥΣΙΚΗ",
        "Otros servicios" to "ΑΛΛΟΤΡΙΑ", "Etiquetas equivalentes" to "ΣΥΝΩΝΥΜΑ", "Categorías de gasto" to "ΓΕΝΗ",
        "Sesiones" to "ΑΓΩΝΕΣ", "Progreso" to "ΠΡΟΚΟΠΗ", "Bloques" to "ΛΙΘΟΙ", "Libros" to "ΒΙΒΛΙΑ", "Mes por mes" to "ΜΗΝΕΣ",
        "El año en píxeles" to "Ο ΕΝΙΑΥΤΟΣ", "Lo más frecuente" to "ΤΑ ΣΥΝΗΘΗ", "Este mes" to "ΟΔΕ Ο ΜΗΝ", "Ir a una fecha" to "ΑΛΜΑ",
        "Sincronizar" to "ΣΥΓΧΡΟΝΙΣΜΟΣ", "Notificaciones y música" to "ΗΧΟΙ", "Galería y agenda" to "ΕΙΚΟΝΕΣ", "Escuchado hoy" to "ΑΚΟΥΣΜΑΤΑ",
        "Capas" to "ΣΤΡΩΜΑΤΑ", "Rutas del día" to "ΟΔΟΙ", "Widgets" to "ΠΙΝΑΚΙΔΙΑ", "Tema" to "ΚΟΣΜΟΣ", "Fotos del día" to "ΕΙΚΟΝΕΣ",
        "Corregir gasto" to "ΕΠΑΝΟΡΘΩΣΙΣ", "Recordatorios" to "ΥΠΟΜΝΗΣΕΙΣ", "Te falta hoy" to "ΤΑ ΛΕΙΠΟΝΤΑ", "Datos que faltan" to "ΚΕΝΑ",
        "Tablero" to "ΠΙΝΑΞ", "Buscar" to "ΖΗΤΗΣΙΣ", "Cifras" to "ΑΡΙΘΜΟΙ", "Momentos de la semana" to "ΚΑΙΡΟΙ ΤΗΣ ΕΒΔΟΜΑΔΟΣ", "Tu día en 24 horas" to "ΤΟ ΗΜΕΡΟΝΥΚΤΙΟΝ", "Resumen semanal" to "ΕΒΔΟΜΑΣ",
        "Llenar el día" to "Η ΗΜΕΡΑ", "La noche pasada" to "Η ΝΥΞ", "Entender" to "ΓΙΓΝΩΣΚΕΙΝ", "Registros especiales" to "ΑΝΑΓΡΑΦΑΙ", "Apariencia" to "ΚΟΣΜΟΣ", "Avisos y recordatorios" to "ΣΗΜΕΙΑ", "Biblioteca del diario" to "ΒΙΒΛΟΣ ΗΜΕΡΩΝ", "Entrada" to "ΣΕΛΙΣ", "Hoy" to "ΣΗΜΕΡΟΝ", "Línea de tiempo" to "ΧΡΟΝΟΣ", "Ahora mismo estoy…" to "ΝΥΝ",
    )
    fun nombre(titulo: String): String? = io.github.ruddy2003.vestigium.ui.nombres.NombresCompletos.de(TemaId.HELENO, titulo) ?: NOMBRES[titulo] ?: NombresNuevos.de(TemaId.HELENO, titulo)
}

/**
 * Egipto: numerales jeroglíficos y el año civil de tres estaciones (Ajet, la inundación; Peret, la siembra; Shemu, la
 * cosecha), cada una de cuatro meses de 30 días, más 5 días añadidos (epagómenos). Es una aproximación: el año faraónico
 * no tenía bisiesto y se corría un día cada cuatro años respecto de las estaciones; aquí se usa la forma fija que le dio
 * Augusto en Alejandría, la misma que sigue hoy el calendario copto (1 de Tot = 11 de septiembre, o 12 antes de un año
 * bisiesto gregoriano). Los nombres de los meses son los de época tardía, que son los que conserva el copto.
 */
object Egipcio {
    /** Día juliano del 1 de Tot del año 1 de la era alejandrina-copta (29 de agosto del 284, juliano). */
    private const val EPOCA = 1825030L

    val MESES = listOf("Tot", "Paofi", "Hatir", "Koiak", "Tobi", "Meshir", "Paremhat", "Parmuti", "Pashons", "Paoni", "Epep", "Mesori")
    val ESTACIONES = listOf("Ajet", "Peret", "Shemu")
    private val ROMANOS = listOf("I", "II", "III", "IV")
    /** Los cinco días añadidos son los nacimientos de Osiris, Horus, Seth, Isis y Neftis; el sexto solo existe en los años bisiestos. */
    private val DIOSES = listOf("Osiris", "Horus", "Seth", "Isis", "Neftis", "el sexto")

    /**
     * Los días de la semana, de lunes a domingo. Egipto no tenía semana de siete días (contaba décadas de diez), así que
     * se toman los nombres egipcios de los astros que dan nombre a los días: Iah (la Luna), «Horus rojo» (Desher, Marte),
     * Sebeg (Mercurio), «Horus que abre las Dos Tierras» (Wepsha, Júpiter), «el de la mañana» (Duai, Venus), «Horus toro
     * del cielo» (Kapet, Saturno) y Ra (el Sol). Las formas cortas son propias.
     */
    val SEMANA = listOf("Iah", "Desher", "Sebeg", "Wepsha", "Duai", "Kapet", "Ra")

    /** Año, mes (1 a 12, o 13 para los días añadidos) y día del año civil fijo. */
    fun civil(d: java.time.LocalDate): Triple<Int, Int, Int> {
        val j = d.toEpochDay() + 2440588L
        val y = Math.floorDiv(4 * (j - EPOCA) + 1463, 1461L)
        val ini = EPOCA + 365 * (y - 1) + Math.floorDiv(y, 4L)
        val m = (j - ini) / 30 + 1
        return Triple(y.toInt(), m.toInt(), (j - ini - 30 * (m - 1) + 1).toInt())
    }

    /** «II Ajet 7» (el segundo mes de la inundación, día 7), o «día añadido 3 (Seth)». */
    fun dia(d: java.time.LocalDate): String {
        val (_, m, dd) = civil(d)
        return if (m == 13) "día añadido $dd (${DIOSES[(dd - 1).coerceIn(0, 5)]})" else "${ROMANOS[(m - 1) % 4]} ${ESTACIONES[(m - 1) / 4]} $dd"
    }

    fun fecha(iso: String): String = runCatching {
        val d = Fechas.parse(iso)
        val m = civil(d).second
        dia(d) + (if (m <= 12) " · " + MESES[m - 1] else "") + " · ${d.year}"
    }.getOrDefault(iso)

    /** El mes civil que cubre la mayor parte del mes gregoriano [n]: Tot ≈ septiembre, Paofi ≈ octubre… */
    fun mes(n: Int, anio: Int? = null): String {
        val i = (n.coerceIn(1, 12) + 3) % 12
        return "${MESES[i]} (${ROMANOS[i % 4]} ${ESTACIONES[i / 4]})" + (anio?.let { " · $it" } ?: "")
    }

    /**
     * Numerales jeroglíficos, de mayor a menor: dedos (10 000), flores de loto (1000), rollos de cuerda (100), asas (10) y
     * trazos (1). Cada cifra usa el signo agrupado de Unicode («7 trazos» es un solo signo). La letra del tema no los trae:
     * los dibuja la letra de jeroglíficos del sistema (Noto Sans Egyptian Hieroglyphs). De 100 000 en adelante, cifras.
     */
    fun numeral(n: Int): String {
        if (n <= 0 || n >= 100000) return n.toString()
        val bases = intArrayOf(0x130AD, 0x131BC, 0x13362, 0x13386, 0x133FA)
        val sb = StringBuilder(); var x = n; var div = 10000
        for (b in bases) {
            val c = x / div
            if (c > 0) sb.appendCodePoint(b + c - 1)
            x %= div; div /= 10
        }
        return sb.toString()
    }
}
