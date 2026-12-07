package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.Estacion
import java.time.LocalDate

/**
 * El segundo cuadro de Arcontes (tanda S20): **el cuarto del círculo**, el cuarto de atrás de la casa de Ismael, «el que da
 * al huerto de la higuera, con la puerta atrancada y un trapo en la ventana» (`PiezasIniciado.kt`, «circulo»), donde
 * «siete u ocho personas» se sientan en el suelo «alrededor de una lámpara de barro». Se pinta de 19:00 a 21:00, la hora de
 * la reunión, en las noches de Magdala hasta el 3 nov 2030 (desde `cueva_31` el círculo se reúne en la cueva del Arbel).
 *
 * Sin personas: el círculo se cuenta por lo que deja (el ruedo de esteras con lo de cada sitio, las sandalias junto a la
 * puerta). La luz es una lámpara chica y baja, con forma, y la segunda luz es la fría de fuera, que entra por el trapo y por
 * la rendija que deja (cobre, azul y plata con luna). Aquí van el estado (qué se ve hoy y a qué hora) y el despacho a las
 * partes: la cámara y la luz por punto ([CamCirculo], [VistaCirculo]), el cuarto ([CuartoCirculo]), la ventana y lo de fuera
 * ([VentanaCirculo]), el ruedo y la puerta ([RuedoCirculo]), las cosas de la casa ([CosasCirculo]) y la luz con sus sombras
 * ([LuzCirculo]).
 */
internal object CirculoArcontes {

    // ---------------------------------------------------------------- Cuándo toca

    /** La reunión: de 19:00 a 21:00 (`PiezasIniciado.kt`, el tramo de la gente). A las 21:00 en punto ya se ve la orilla. */
    const val DESDE = 19f
    const val HASTA = 21f

    /**
     * Las noches en que el cuento dice que no fue a la reunión o que no la hubo **[Diseño propio, sale del cuento]**: se ve la
     * orilla. La tormenta de 2027 y la de 2030 (se queda en la orilla y en el secadero), la noche que Natán sale a pescar por
     * primera vez (las dos), la vuelta de la Pascua de 2029 («no habrá reunión») y los días de luto por Shifra.
     */
    val SIN_REUNION = setOf("tormenta_28", "natan_29", "vuelve_pesaj_30", "tormenta_31", "natan_pesca_31")

    /** Si hoy hay reunión (sea o no su hora): en Magdala, antes de la cueva y no en las noches sin reunión. */
    fun hayReunion(m: Momento): Boolean =
        EscenaArcontes.lugar(m) == EscenaArcontes.Lugar.MAGDALA && !EscenaArcontes.paso(m, 4, "11-04") &&
            SIN_REUNION.none { EscenaArcontes.hoyEs(m, it) } && !m.con("luto")

    /** Si a esta hora se pinta el cuarto del círculo. */
    fun toca(m: Momento): Boolean { val h = m.hora.toFloat(); return h >= DESDE && h < HASTA && hayReunion(m) }

    // ---------------------------------------------------------------- Los del círculo

    /** Los sitios del ruedo: ocho esteras («siete u ocho personas», y Eleazar es una de ellas). */
    const val SITIOS = 8

    /** El sitio de Eleazar (el de quien mira, bajo el borde de abajo) y el de Ismael (de espaldas a la pared de la ventana). */
    const val NUESTRO = 0
    const val DE_ISMAEL = 5

    private fun diaDelAnio(m: Momento): Long = LocalDate.parse(m.ficha.dia).toEpochDay()

    /**
     * Cuántos han venido esta noche: ocho, y una noche de cada tres siete **[Diseño propio]** («siete u ocho»). Las noches
     * que el cuento dice que están todos (`sello_28`, `circulo_30`), ocho. Nadie del círculo muere ni se va antes de la cueva.
     */
    fun gente(m: Momento): Int = when {
        TODOS.any { EscenaArcontes.hoyEs(m, it) } -> SITIOS
        Math.floorMod(diaDelAnio(m) * 5L + 1L, 3L) == 0L -> SITIOS - 1
        else -> SITIOS
    }

    private val TODOS = setOf("sello_28", "circulo_30")

    /** El sitio que queda vacío las noches de siete (ni el nuestro ni el de Ismael): la estera sin nada. */
    fun sitioVacio(m: Momento): Int? = if (gente(m) == SITIOS) null else listOf(2, 3, 4, 6, 7)[Math.floorMod(diaDelAnio(m), 5L).toInt()]

    /** Los pares de sandalias junto a la puerta: uno por cada uno de dentro (también los de Eleazar). */
    fun sandalias(m: Momento): Int = gente(m)

    /**
     * Las lamparillas de camino junto a las sandalias (las de los que vienen de lejos; Eleazar enciende la suya al salir,
     * `PiezasIniciado.kt`): tres, apagadas. Desde el recado de María (`maria_31`, 20 ago 2030: «que no lleven luz por los
     * caminos»), ninguna **[Diseño propio]**.
     */
    fun lamparillasDeCamino(m: Momento): Int = if (EscenaArcontes.paso(m, 4, "08-20")) 0 else 3

    // ---------------------------------------------------------------- Las hojas

    /** Las hojas de papiro: desde `hojas_29` (28 nov 2028), y cada vez más con el arco `codice`. */
    enum class Hojas { NINGUNA, EXTENDIDAS, POCAS, VARIAS, FAJO }

    fun hojas(m: Momento): Hojas {
        if (EscenaArcontes.hoyEs(m, "hojas_29")) return Hojas.EXTENDIDAS
        if (!EscenaArcontes.paso(m, 2, "11-28")) return Hojas.NINGUNA
        val c = m.arco("codice")
        return when { c < 0.52f -> Hojas.POCAS; c < 0.63f -> Hojas.VARIAS; else -> Hojas.FAJO }
    }

    /** Cuántas hojas sueltas se ven (las del fajo, aparte): las seis extendidas, dos, cinco; con el fajo, tres encima. */
    fun hojasSueltas(h: Hojas): Int = when (h) {
        Hojas.NINGUNA -> 0
        Hojas.EXTENDIDAS -> 6
        Hojas.POCAS -> 2
        Hojas.VARIAS -> 5
        Hojas.FAJO -> 3
    }

    /** Si hay fajo (desde que el arco `codice` pasa de 0,63, hacia marzo de 2030). */
    fun hayFajo(m: Momento): Boolean = hojas(m) == Hojas.FAJO

    /**
     * Quién lee: Ismael hasta que se le nublan los ojos (`ojos_30`, 25 ene 2029); desde entonces lee Eleazar, «porque Ismael
     * ya no puede», y la tabla con las hojas está delante de nuestro sitio **[Diseño propio, sale del cuento]**.
     */
    fun leeEleazar(m: Momento): Boolean = EscenaArcontes.paso(m, 3, "01-25") || EscenaArcontes.hoyEs(m, "guardianes_31")

    // ---------------------------------------------------------------- La lámpara

    enum class Lampara { ENCENDIDA, TAPADA, APAGADA }

    /** La lámpara tapada con el cuenco («cuando alguien llama a la puerta»): una noche de cada siete, de 20:20 a 20:40 **[Diseño propio]**. */
    fun nocheDeTapar(m: Momento): Boolean = Math.floorMod(diaDelAnio(m), 7L) == 3L

    fun lampara(m: Momento): Lampara {
        val h = m.hora.toFloat()
        if (EscenaArcontes.hoyEs(m, "dos_ensenanzas_28") && h >= 20.6f) return Lampara.APAGADA    // «Ismael apaga la lámpara con dos dedos»
        if (nocheDeTapar(m) && h >= 20.3f && h < 20.6f) return Lampara.TAPADA
        return Lampara.ENCENDIDA
    }

    /**
     * Dónde está la lámpara (en el suelo, en metros del cuarto): en medio del ruedo; el día del sello, «delante de él»; la
     * noche de las hojas, demasiado cerca de ellas; y las dos noches en que lee él con los ojos de Ismael ya nublados (la
     * primera, `ojos_30`, y la de los guardianes, `guardianes_31`), arrimada a nuestra tabla para que vea **[Diseño propio]**.
     */
    fun dondeLaLampara(m: Momento): V3 = when {
        EscenaArcontes.hoyEs(m, "sello_28") -> LAMPARA_DELANTE
        EscenaArcontes.hoyEs(m, "hojas_29") -> LAMPARA_SOBRE_LAS_HOJAS
        EscenaArcontes.hoyEs(m, "ojos_30") || EscenaArcontes.hoyEs(m, "guardianes_31") -> LAMPARA_A_LA_TABLA
        else -> LAMPARA
    }

    val LAMPARA = V3(2.45f, 0f, 1.9f)
    val LAMPARA_DELANTE = V3(2.72f, 0f, 2.18f)
    val LAMPARA_SOBRE_LAS_HOJAS = V3(2.3f, 0f, 2.05f)
    val LAMPARA_A_LA_TABLA = V3(2.66f, 0f, 2.16f)

    /** La llama se tuerce y se vuelve a enderezar (`circulo_30`, 5 may 2029), de 20:00 a 20:20 **[Diseño propio]**. */
    fun llamaTorcida(m: Momento): Boolean { val h = m.hora.toFloat(); return EscenaArcontes.hoyEs(m, "circulo_30") && h >= 20f && h < 20.3f }

    /** Cuánto se acuesta la llama, de −1 (a la izquierda) a 1: con viento, por la rendija; el día del círculo, de golpe. */
    fun acuesta(m: Momento): Float = when {
        llamaTorcida(m) -> -0.9f
        m.ficha.clima == Clima.TORMENTA -> -0.45f
        m.ficha.clima == Clima.VIENTO -> -0.32f
        else -> 0f
    }

    // ---------------------------------------------------------------- La luz de fuera

    enum class Fuera { COBRE, AZUL, PLATA, ESTRELLAS, GRIS }

    /**
     * Qué luz hay fuera **[Diseño propio]**: a las 19:00 el cielo del ocaso (cobre); desde las 19:40, la hora azul; desde las
     * 20:20, la noche: con luna, plata; sin luna, el azul de las estrellas. Con el cielo cubierto o lloviendo, gris.
     */
    fun fuera(m: Momento): Fuera {
        val h = m.hora.toFloat()
        val l = EscenaArcontes.luces(m)
        return when {
            l.nublado > 0.55f || llueve(m) -> Fuera.GRIS
            h < 19.6f -> Fuera.COBRE
            h < 20.3f -> Fuera.AZUL
            luna(m) > 0.18f -> Fuera.PLATA
            else -> Fuera.ESTRELLAS
        }
    }

    /** Cuánta luna hay a esta hora (0 a 1), la misma de la orilla. */
    fun luna(m: Momento): Float { val l = EscenaArcontes.luces(m); return LuzArcontes.luna(l, EscenaArcontes.faseLunar(m)) }

    /** El color y la fuerza de la luz de fuera (lo que enciende el trapo y entra por la rendija). */
    fun luzDeFuera(m: Momento): Pair<Color, Float> {
        val l = EscenaArcontes.luces(m)
        return when (fuera(m)) {
            Fuera.COBRE -> lerp(Color(0xFFE8915A), l.bajo, 0.35f) to 0.95f
            Fuera.AZUL -> lerp(Color(0xFF6C78C0), l.medio, 0.3f) to 0.62f
            Fuera.PLATA -> lerp(Color(0xFFC6D2F2), ColorArcontes.LUNA, 0.5f) to (0.4f + 0.5f * luna(m))
            Fuera.ESTRELLAS -> Color(0xFF4A5794) to 0.26f
            Fuera.GRIS -> lerp(Color(0xFF7C8494), l.medio, 0.25f) to (if (m.hora < 19.6) 0.5f else 0.24f)
        }
    }

    /**
     * La franja fría: la luz que entra por la rendija baja cada vez más empinada **[Diseño propio]** (de 6° a las 19:00 a 42° a
     * las 20:40), así que su mancha camina: alta en la pared de la puerta, luego al pie de la pared y, desde las 20:00, por el
     * suelo hacia la ventana. Devuelve el ángulo (grados sobre el suelo).
     */
    fun elevacion(m: Momento): Float = 6f + 36f * ((m.hora.toFloat() - DESDE) / 1.67f).coerceIn(0f, 1.2f)

    /**
     * Hacia dónde va la luz de la rendija (unitaria): hacia la pared de la puerta y hacia dentro, bajando. Gira con la hora
     * **[Diseño propio]**: el ocaso entra de lado ([ACIMUT_OCASO]) y cae en la pared de la puerta; la luna, más de frente
     * ([ACIMUT_LUNA]), tiende la ventana en el suelo del ruedo.
     */
    fun direccionFria(m: Momento): V3 {
        val e = Math.toRadians(elevacion(m).toDouble()); val a = Math.toRadians(acimut(m).toDouble())
        return V3((-Math.sin(a) * Math.cos(e)).toFloat(), (-Math.sin(e)).toFloat(), (Math.cos(a) * Math.cos(e)).toFloat())
    }

    fun acimut(m: Momento): Float = ACIMUT_OCASO + (ACIMUT_LUNA - ACIMUT_OCASO) * ((m.hora.toFloat() - DESDE) / 1.67f).coerceIn(0f, 1f)

    const val ACIMUT_OCASO = 58f
    const val ACIMUT_LUNA = 20f

    enum class Cae { PARED, SUELO }

    /** Dónde cae el centro de la franja (en metros del cuarto) y en qué. */
    fun franja(m: Momento): Pair<Cae, V3> {
        val d = direccionFria(m); val o = CuartoCirculo.RENDIJA_CENTRO
        val aPared = -o.x / d.x; val aSuelo = -o.y / d.y
        return if (aPared <= aSuelo) Cae.PARED to (o + d * aPared) else Cae.SUELO to (o + d * aSuelo)
    }

    /** Si la franja se ve: no con la lámpara apagada del todo por fuera (nunca), ni con el cielo cubierto de noche. */
    fun hayFranja(m: Momento): Boolean = luzDeFuera(m).second > 0.2f

    // ---------------------------------------------------------------- El tiempo, dentro

    /** Llueve: con lluvia o tormenta, y la noche de la vuelta de 2030 («fuera llueve sobre la higuera del huerto»). */
    fun llueve(m: Momento): Boolean = m.ficha.clima == Clima.LLUVIA || m.ficha.clima == Clima.TORMENTA || EscenaArcontes.hoyEs(m, "vuelve_sucot_31")

    /** La gotera que cae en un cuenco puesto en el suelo, cuando llueve. */
    fun gotera(m: Momento): Boolean = llueve(m)

    /** Los mantos de las clavijas, mojados (más oscuros, con su charco debajo) y barro en las sandalias. */
    fun mantosMojados(m: Momento): Boolean = llueve(m)

    /** El brasero de barro con ascuas junto al ruedo, en invierno; y entonces los mantos, puestos en los sitios. */
    fun brasero(m: Momento): Boolean = m.ficha.estacion == Estacion.INVIERNO || m.ficha.clima == Clima.NIEVE

    /** En verano el trapo queda más corto y se ve más higuera. */
    fun trapoCorto(m: Momento): Boolean = m.ficha.estacion == Estacion.VERANO

    // ---------------------------------------------------------------- Lo que se ve por la rendija

    enum class Higuera { PELADA, BROTES, HOJAS, HIGOS, AMARILLA }

    /** La higuera del huerto por el mes **[Aproximación]**: pelada en invierno, brotes y brevas en primavera, higos en verano. */
    fun higuera(m: Momento): Higuera = when (EscenaArcontes.mesDia(m).substring(0, 2).toInt()) {
        12, 1, 2 -> Higuera.PELADA
        3, 4 -> Higuera.BROTES
        5, 6, 7 -> Higuera.HOJAS
        8, 9 -> Higuera.HIGOS
        else -> Higuera.AMARILLA
    }

    /** Las lucecitas de Janucá en las puertas de enfrente (por la rendija), tantas como noches. */
    fun januca(m: Momento): Int = EscenaArcontes.lucesDeJanuca(m)

    /** La cabaña de ramas del huerto, con su luz, en Sucot. */
    fun cabana(m: Momento): Boolean = EscenaArcontes.sucot(m)

    /**
     * La grieta (guía del tema: «una raja fina… por donde sale el blanco violeta»): solo la noche del sello (`sello_28`, 14 abr
     * de 2026 y 2027). La rendija, que las demás noches deja pasar el azul de fuera, es un hilo de luz blanca con borde violeta.
     */
    fun grieta(m: Momento): Boolean = EscenaArcontes.hoyEs(m, "sello_28")

    // ---------------------------------------------------------------- Los días del cuento

    /**
     * Lo que deja a la vista cada día del cuento que pasa en el cuarto (lo comprueba la prueba). El cuento, en
     * `PiezasIniciado.kt` y `EspecialesIniciadoT2.kt` a `T4.kt`.
     */
    enum class Senal {
        GRIETA, SUELO_ALISADO, ZURRON, LAMPARA_APAGADA, HOJAS_EXTENDIDAS, LEE_EL, LLAMA_TORCIDA, LAMPARAS_DE_JANUCA,
        CABANA_DE_SUCOT, LLUEVE_FUERA, SIN_LUZ_DE_CAMINO,
    }

    val SENAL_DE: Map<String, Senal> = mapOf(
        "sello_28" to Senal.GRIETA,
        "esferas_28" to Senal.SUELO_ALISADO, "leviatan_29" to Senal.SUELO_ALISADO,
        "vuelve_sucot_28" to Senal.ZURRON, "vuelve_sucot_29" to Senal.ZURRON, "vuelve_pesaj_31" to Senal.ZURRON,
        "vuelve_sucot_31" to Senal.LLUEVE_FUERA,
        "dos_ensenanzas_28" to Senal.LAMPARA_APAGADA,
        "hojas_29" to Senal.HOJAS_EXTENDIDAS,
        "ojos_30" to Senal.LEE_EL, "guardianes_31" to Senal.LEE_EL,
        "circulo_30" to Senal.LLAMA_TORCIDA,
        // (`januca_31`, el 30 nov 2030, ya es en la cueva: no está aquí.)
        "januca_28" to Senal.LAMPARAS_DE_JANUCA, "januca_29" to Senal.LAMPARAS_DE_JANUCA, "januca_30" to Senal.LAMPARAS_DE_JANUCA,
        "sucot_30" to Senal.CABANA_DE_SUCOT,
        "maria_31" to Senal.SIN_LUZ_DE_CAMINO,
    )

    /** La hora a la que se mira cada señal (dentro de la reunión). */
    fun horaDe(s: Senal): Double = when (s) {
        Senal.LAMPARA_APAGADA -> 20.67
        else -> 20.0
    }

    /** El suelo alisado con la palma y el palo al lado: lo que queda del dibujo de las esferas, ya borrado «de dentro afuera». */
    fun sueloAlisado(m: Momento): Boolean = EscenaArcontes.hoyEs(m, "esferas_28") || EscenaArcontes.hoyEs(m, "leviatan_29")

    /** El zurrón del viaje en nuestra estera: la noche que vuelve de Jerusalén y se sienta «en su sitio de siempre». */
    fun zurron(m: Momento): Boolean = VUELTAS.any { EscenaArcontes.hoyEs(m, it) }

    private val VUELTAS = setOf("vuelve_sucot_28", "vuelve_sucot_29", "vuelve_pesaj_31", "vuelve_sucot_31")

    /** El cuenco de lavarse de la entrada, con agua, junto a la puerta (`sello_28`: «el cuenco de la entrada»). */
    fun cuencoDeLaEntrada(m: Momento): Boolean = EscenaArcontes.hoyEs(m, "sello_28")

    /** Las madejas deshechas de Judit (`hojas_29`), con las hojas extendidas en el suelo. */
    fun madejasDeshechas(m: Momento): Boolean = EscenaArcontes.hoyEs(m, "hojas_29")

    fun senales(m: Momento): Set<Senal> = buildSet {
        if (grieta(m)) add(Senal.GRIETA)
        if (sueloAlisado(m)) add(Senal.SUELO_ALISADO)
        if (zurron(m)) add(Senal.ZURRON)
        if (lampara(m) == Lampara.APAGADA) add(Senal.LAMPARA_APAGADA)
        if (hojas(m) == Hojas.EXTENDIDAS) add(Senal.HOJAS_EXTENDIDAS)
        if (EscenaArcontes.hoyEs(m, "ojos_30") || EscenaArcontes.hoyEs(m, "guardianes_31")) add(Senal.LEE_EL)
        if (llamaTorcida(m)) add(Senal.LLAMA_TORCIDA)
        if (januca(m) > 0) add(Senal.LAMPARAS_DE_JANUCA)
        if (cabana(m)) add(Senal.CABANA_DE_SUCOT)
        if (EscenaArcontes.hoyEs(m, "vuelve_sucot_31")) add(Senal.LLUEVE_FUERA)
        if (EscenaArcontes.hoyEs(m, "maria_31")) add(Senal.SIN_LUZ_DE_CAMINO)
    }

    /** Todo lo que el cuarto lee del día, junto (para comprobar que cada día del cuento cambia algo). */
    fun huella(m: Momento): String = listOf(
        toca(m), gente(m), sitioVacio(m), lamparillasDeCamino(m), hojas(m), leeEleazar(m), lampara(m), dondeLaLampara(m), acuesta(m),
        fuera(m), franja(m).first, llueve(m), brasero(m), trapoCorto(m), higuera(m), januca(m), cabana(m), grieta(m), sueloAlisado(m),
        zurron(m), cuencoDeLaEntrada(m), madejasDeshechas(m), senales(m).sorted(),
    ).joinToString("|")

    // ---------------------------------------------------------------- El dibujo

    fun DrawScope.cuarto(m: Momento) {
        val v = VistaCirculo(m)
        with(LuzCirculo) { fondo(v) }
        with(CuartoCirculo) { techo(v); paredes(v) }
        with(VentanaCirculo) { ventana(v) }
        with(CuartoCirculo) { puerta(v); suelo(v) }
        with(LuzCirculo) { luzEnElCuarto(v); sombras(v) }
        with(CosasCirculo) { colgadas(v); dePared(v); delSuelo(v) }
        with(SandaliasCirculo) { sandalias(v) }
        with(FranjaCirculo) { franjaFria(v) }
        with(RuedoCirculo) { ruedo(v) }
        with(LuzCirculo) { aire(v) }
    }

    fun DrawScope.cuartoVivo(m: Momento, reloj: Float) {
        val v = VistaCirculo(m, ligera = true)
        with(LuzCirculo) { viva(v, reloj) }
        with(VentanaCirculo) { viva(v, reloj) }
    }

    // ---------------------------------------------------------------- El gato

    /**
     * El suelo del gato: el de delante, entre nuestro sitio y la lámpara, del zurrón al canto del pellejo del sitio 7 (lo
     * plano no estorba; lo de pie de ahí queda más lejos que él).
     */
    const val PISO_GATO = 268f
    const val GATO_DESDE = 214f
    const val GATO_HASTA = 345f

    fun luzDelGato(m: Momento, en: Offset): LuzGato {
        val v = VistaCirculo(m, ligera = true)
        // Arriba del suelo del gato, en el poyo (el mirador): la luz de ahí, no la del suelo que se vería detrás, fuera del cuarto.
        val w = if (en.y < PISO_GATO - 40f) CamCirculo.enAltura(en, CosasCirculo.POYO_ALTO) else CamCirculo.enElSuelo(en)
        val aqui = v.c(w + V3(0f, 0.25f, 0f), Color.White, V3(0f, 0.5f, 1f))
        val lumbre = v.cuanto(w + V3(0f, 0.25f, 0f), V3(0f, 0.4f, 1f))
        val filo = lerp(v.colorFuera, ColorArcontes.LLAMA, (lumbre * 3f).coerceIn(0f, 1f))
        val lat = if (v.llama.x >= w.x) 1f else -1f
        return CuadroLab.luzPareja(aqui, 0.85f, filo, lat, (lumbre * 2.4f).coerceIn(0f, 1f), Color(0xFF6A5A8E))
    }

    fun anclas(m: Momento): List<Ancla> = buildList {
        add(Ancla(TipoAncla.SUELO, GATO_DESDE, PISO_GATO, hasta = GATO_HASTA))
        add(Ancla(TipoAncla.MIRADOR, CosasCirculo.MIRADOR.x, CosasCirculo.MIRADOR.y))       // en el poyo de adobe de la pared de la ventana
        add(Ancla(TipoAncla.OBJETO, if (ObjetosCirculo.esGrande(m)) 322f else ObjetosCirculo.xChico(m), PISO_GATO))
        add(Ancla(TipoAncla.ABRIGO, 300f, PISO_GATO))                                    // al pie del sitio 7
    }
}
