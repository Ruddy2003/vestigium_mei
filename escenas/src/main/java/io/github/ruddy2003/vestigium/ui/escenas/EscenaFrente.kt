package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.data.OtrasVidas
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Rayo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.grano
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.tiempoQuieto
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.FichaDelDia
import io.github.ruddy2003.vestigium.vidas.Semilla
import java.time.LocalDate

/**
 * **Frente exterior: el puerto de Halde**, visto desde el patio del desguace de Brun (tanda S23), donde trabaja Tadeo, del
 * Frente. Cinco masas: el **primer plano** oscuro (el trozo de casco, la chapa cortada, el banco y la grúa que enmarca); **el
 * casco del año** en su grada, claro, que es lo que manda y lo que el calendario se va comiendo; **el barrio de ladrillo** al
 * otro lado de la dársena, con el mercado, la relojería, el taller y la Prefectura; **la Cresta** con el radar, y las lomas
 * de escoria; y **el cielo**, con las patrulleras y, un año, el crucero de anillo.
 *
 * Aquí se decide **lo que cuenta el calendario** (arcos, claves y estados), en funciones que leen las pruebas; el dibujo está
 * en [LejosFrente], [NavesFrente], [PuebloFrente], [PatioFrente], [GradaFrente], [CascoFrente], [CercaFrente], [DiasFrente] y
 * [VivoFrente].
 */
object EscenaFrente : EscenaVida {
    override val vidas = listOf("agente_red")

    /**
     * La franja del fondo del teléfono ([franjaFondo]), casi en el centro (en un teléfono de 1080 × 2400, de x 115 a 243): el
     * anillo y el corte del casco, el pórtico, la punta del muelle con el mercado detrás y, abajo, las bombonas y la manguera,
     * con cielo limpio arriba para el reloj. Comprobada con los objetos y el gato: el gato quieto cae entero dentro; el banco
     * y el objeto del día quedan fuera (desde 0.56 el objeto entraría cortado).
     */
    override val franjaFondo: Float get() = 0.47f

    // ---------------------------------------------------------------- Los arcos

    /** La estación de radar de la Cresta, según el arco `radar`. */
    enum class Radar { NADA, ENCENDIDA, CIEGA }

    /** La tienda de Odila, según el arco `relojeria`: la relojería, el hueco quemado y el taller de radios de Lis. */
    enum class Relojeria { ABIERTA, QUEMADA, RADIOS }

    fun radar(m: Momento): Radar = m.arco("radar").let { when { it <= 0f -> Radar.NADA; it < 0.75f -> Radar.CIEGA; else -> Radar.ENCENDIDA } }
    fun relojeria(m: Momento): Relojeria = m.arco("relojeria").let { when { it <= 0f -> Relojeria.ABIERTA; it > 0.6f -> Relojeria.QUEMADA; else -> Relojeria.RADIOS } }
    fun crucero(m: Momento): Boolean = m.arco("crucero") > 0.5f

    /** Cuántas patrulleras rondan, según la `ocupacion`: una de siempre, y hasta tres; con el crucero encima, dos a sus lados. */
    fun patrulleras(m: Momento): Int = if (crucero(m)) 2 else m.arco("ocupacion").let { when { it < 0.4f -> 1; it < 0.6f -> 2; else -> 3 } }

    /** Cuántas chispas de la red se ven pintadas por el puerto, de 0 a 5, según el arco `chispa`; el día que amanece pintada, al menos una. */
    fun pintadas(m: Momento): Int {
        val n = m.arco("chispa").let { when { it <= 0.02f -> 0; it < 0.3f -> 1; it < 0.55f -> 2; it < 0.8f -> 3; else -> 5 } }
        return if (m.con("pintadas")) maxOf(1, n) else n
    }

    // ---------------------------------------------------------------- Los días

    /** Lo que un día del calendario pone en el cuadro. */
    enum class Senal {
        FAROLILLOS, PUESTOS, LAMPARAS, FILA_DE_LAMPARAS, FORMACION, ESTANDARTES, CONVOY, CRESPONES, HOGUERAS, REMOLQUE, PATRULLERA,
        PINTADA_NUEVA, HUMO_EN_LA_CRESTA, HUMO_EN_LA_MINA, INCENDIO, VALLAS, REFLECTORES, CAMIONES, CARTELES, SABANA, DESPEDIDA,
    }

    private fun hoyEs(m: Momento, id: String) = m.ficha.especiales.any { it.dia.id == id }

    /** Las señales de hoy, según las claves de escena; y, donde una clave sirve para dos cosas (el humo, el luto, la fiesta), según el día. */
    fun senales(m: Momento): Set<Senal> = buildSet {
        if (m.con("fiesta")) add(Senal.FAROLILLOS)
        if (hoyEs(m, "feria")) add(Senal.PUESTOS)
        if (hoyEs(m, "se_va_crucero")) add(Senal.DESPEDIDA)
        if (m.con("lamparas")) { add(Senal.LAMPARAS); add(Senal.FILA_DE_LAMPARAS) }
        if (m.con("desfile")) { add(Senal.ESTANDARTES); add(Senal.FORMACION) }
        if (m.con("convoy")) add(Senal.CONVOY)
        if (m.con("luto")) { add(Senal.CRESPONES); add(Senal.FILA_DE_LAMPARAS) }
        if (hoyEs(m, "explosion")) add(Senal.HUMO_EN_LA_MINA)
        if (m.con("hogueras")) add(Senal.HOGUERAS)
        if (m.con("casco")) add(Senal.REMOLQUE)
        if (m.con("patrulla")) add(Senal.PATRULLERA)
        if (m.con("pintadas")) add(Senal.PINTADA_NUEVA)
        if (m.con("humo")) add(if (relojeria(m) == Relojeria.QUEMADA) Senal.INCENDIO else Senal.HUMO_EN_LA_CRESTA)
        if (Senal.INCENDIO in this) add(Senal.CAMIONES)
        if (m.con("toque")) { add(Senal.VALLAS); add(Senal.REFLECTORES) }
        if (m.con("redada")) { add(Senal.CAMIONES); add(Senal.VALLAS) }
        if (m.con("carteles")) add(Senal.CARTELES)
        if (m.con("golpe")) add(Senal.SABANA)
    }

    // ---------------------------------------------------------------- Las luces de cada hora

    /**
     * La ventana del cuarto de Tadeo: encendida en la ventana de transmisión, de 23 a 2; a oscuras mientras anda escondido o en
     * la Cresta, y la noche del golpe, que se para el puerto.
     */
    fun ventanaDeTadeo(m: Momento): Boolean = m.estado.isEmpty() && !m.con("golpe") && (m.hora >= 23.0 || m.hora < 2.0)

    /** La lámpara de su banco, en el desguace: apagada mientras él no está. */
    fun lampara(m: Momento): Boolean = m.estado.isEmpty()

    /** Qué parte de las ventanas del barrio está encendida a esta hora de la noche: pocas de madrugada, ninguna con toque de queda o con el puerto parado. */
    fun ventanasDelBarrio(m: Momento): Float = when {
        m.con("golpe") || m.con("toque") && (m.hora >= 22.0 || m.hora < 5.0) -> 0f
        m.con("fiesta") || m.con("lamparas") || m.con("hogueras") -> 0.85f
        m.hora >= 23.0 || m.hora < 5.0 -> 0.16f
        else -> 0.62f
    }

    /** El taller de Abel, con luz dentro mientras el barrio está despierto; cerrado y a oscuras los días escondido y los de la Cresta. */
    fun tallerEncendido(m: Momento): Boolean = m.estado.isEmpty() && ventanasDelBarrio(m) > 0.3f

    /** Si están cortando ahora en la grada: a las horas del turno, con él en el desguace. El día que llega el casco, el de los caídos y el del golpe, no. */
    fun cortando(m: Momento): Boolean = m.hacer == OtrasVidas.Hacer.TRABAJO && m.estado.isEmpty() && !m.con("golpe") && !m.con("casco") && !hoyEs(m, "caidos")

    // ---------------------------------------------------------------- La nieve

    /**
     * La nieve en el suelo, de 0 a 1 **[Aproximación]**, que no tiene arco: la de hoy o la de los cuatro días de antes, que en
     * pleno invierno aguanta y en marzo y noviembre se va pronto. La lluvia la funde.
     */
    fun nieveEnElSuelo(m: Momento): Float {
        val hoy = LocalDate.parse(m.ficha.dia); val dura = when (hoy.monthValue) { 12, 1, 2 -> 1f; 3, 11 -> 0.45f; else -> 0f }
        var n = if (m.ficha.clima == Clima.NIEVE) 0.85f else 0f
        if (dura > 0f) for (k in 1..4) if (FichaDelDia.de(hoy.minusDays(k.toLong()).toString(), m.ficha.vida)?.clima == Clima.NIEVE) n = maxOf(n, dura * (0.95f - 0.18f * k))
        return (if (m.ficha.clima == Clima.LLUVIA || m.ficha.clima == Clima.TORMENTA) n * 0.4f else n).coerceIn(0f, 1f)
    }

    // ---------------------------------------------------------------- El cuadro

    override fun DrawScope.quieta(m: Momento) {
        val v = VistaFrente(m)
        with(LejosFrente) { cielo(v) }
        with(NavesFrente) { if (v.crucero) crucero(v); patrulleras(v) }
        with(DiasFrente) { enElCielo(v) }
        with(LejosFrente) { if (v.crucero) nubesDelCrucero(v); cresta(v); lomas(v); mar(v); muelle(v) }
        with(DiasFrente) { enLaLoma(v) }
        with(PuebloFrente) { pueblo(v) }
        with(DiasFrente) { enElBarrio(v) }
        tiempoQuieto(v.l, v.clima, CamaraFrente.H, m.semilla("tiempo"))
        with(PatioFrente) { suelo(v); darsena(v) }
        with(DiasFrente) { enElMuro(v) }
        with(GradaFrente) { grada(v) }
        with(PatioFrente) { via(v); mojado(v); sombras(v); charco(v) }
        with(GradaFrente) { detras(v) }
        with(CascoFrente) { casco(v) }
        with(GradaFrente) { delante(v) }
        with(DiasFrente) { enElPortico(v); enLaGrada(v); enLaDarsena(v) }
        with(PatioFrente) { niebla(v) }
        with(CercaFrente) { penumbra(v); cosas(v) }
        with(ObjetosFrente) { objeto(v) }
        with(DiasFrente) { deCerca(v) }
        with(CercaFrente) { grua(v) }
        grano(Azar(Semilla.de("frente", "grano")), 0.6f + 0.4f * v.r.dia)
    }

    /** El humo de la mina, el agua y la luz del radar no paran. */
    override fun seMueve(m: Momento): Boolean = true

    override fun DrawScope.viva(m: Momento, reloj: Float) { with(VivoFrente) { todo(VistaFrente(m), reloj) } }

    // ---------------------------------------------------------------- El gato

    /** El suelo del gato: la tierra del patio, delante de la manguera, de la chapa apilada al banco. */
    const val PISO_GATO = 264f
    const val GATO_DESDE = 120f
    const val GATO_HASTA = 234f
    /** Dónde está el rollo de la manguera ([CercaFrente]), en el suelo del gato. */
    private const val ROLLO_X = 222f

    /** Dónde se guarece el gato cuando llueve: debajo del banco, a la derecha de la chaqueta que algunos días cuelga de la esquina (de 236 a 282). */
    private const val ABRIGO_X = 304f

    /**
     * Los sitios del gato: el patio; encima del bidón, que es alto y está libre; el objeto del día, en el banco (él se queda al
     * pie); a cubierto, bajo el tablero; y, la Noche Larga, al lado del bidón que arde.
     */
    override fun anclas(m: Momento): List<Ancla> = buildList {
        add(Ancla(TipoAncla.SUELO, GATO_DESDE, PISO_GATO, hasta = GATO_HASTA))
        add(Ancla(TipoAncla.MIRADOR, CercaFrente.ALTO_DEL_BIDON.x, CercaFrente.ALTO_DEL_BIDON.y))
        add(Ancla(TipoAncla.OBJETO, CercaFrente.TABLERO.x, PISO_GATO))
        add(Ancla(TipoAncla.ABRIGO, ABRIGO_X, 270f))
        if (m.con("hogueras")) add(Ancla(TipoAncla.FUEGO, 206f, PISO_GATO, hasta = DiasFrente.FUEGO.x))
        if (m.con("fiesta")) add(Ancla(TipoAncla.ADORNO, 304f, PISO_GATO))
    }

    /** El rollo de la manguera, que así el gato quieto se sienta a su lado y deja ver el charco; y la Noche Larga, el bidón que arde. */
    override fun estorbos(m: Momento): List<Float> = listOf(ROLLO_X) + if (m.con("hogueras")) listOf(DiasFrente.FUEGO.x) else emptyList()

    /**
     * La luz del gato: pareja, en la sombra del cobertizo que cubre el primer plano; de día le da de lado el cielo por donde
     * esté el sol; de noche, la lámpara del banco, a su derecha, más cuanto más cerca; y la Noche Larga, el bidón que arde.
     */
    override fun luzDelGato(m: Momento, en: Offset): LuzGato {
        val l = m.luces(); val sol = CamaraFrente.sol(l); val r = sol.rayo; val blanco = l.tono(Color.White); val frio = lerp(r.color, Color.White, 0.3f)
        val aqui = lerp(blanco, Color(blanco.red * frio.red, blanco.green * frio.green, blanco.blue * frio.blue), 0.7f * sol.fuerza * (1f - l.noche))
        val banco = if (lampara(m)) l.noche * (1f - (kotlin.math.abs(en.x - 312f) / 230f)).coerceIn(0f, 1f) else 0f
        val fuego = if (m.con("hogueras")) (0.3f + 0.7f * l.noche) * (1f - (kotlin.math.abs(en.x - DiasFrente.FUEGO.x) / 120f)).coerceIn(0f, 1f) else 0f
        val calida = maxOf(banco * 0.7f, fuego); val astro = 0.45f * sol.fuerza
        val filo = lerp(lerp(Color(0xFFFFF0D8), ColorFrente.VIDRIO, 0.5f * l.noche), ColorFrente.VENTANA, (calida * 1.6f).coerceIn(0f, 1f))
        val lat = if (fuego > maxOf(banco * 0.7f, astro)) (if (en.x < DiasFrente.FUEGO.x) 1f else -1f) else if (banco > 0.1f) 1f else r.lat
        val luz = CuadroLab.luzPareja(aqui, l.noche, filo, lat, maxOf(calida, astro), lerp(r.color, ColorFrente.TINTA, 0.25f))
        if (l.noche < 0.02f) return luz
        // De noche el suelo del patio es casi negro y el gato, gris: el reflector le sube el pelo un punto (S23, el gato del
        // tema), y la lámpara del banco le da su ámbar, más cuanto más cerca.
        // La grupa y la cola, que dan la espalda a la lámpara, se quedan con el relleno frío del reflector: menos contraste de lado a lado.
        val cerca = maxOf(banco, fuego); val alza = 1f + l.noche * (0.28f + 0.3f * cerca); val q = luz.rayo
        val rayo = Rayo(q.dia, q.lat, q.cot, q.tan, q.ax, q.ay, q.fuerza, q.color, q.contraste * (1f - 0.75f * l.noche))
        return LuzGato(rayo, luz.noche, lerp(luz.brillo, lerp(ColorFrente.VENTANA, Color.White, 0.15f), 0.9f * cerca)) { c ->
            val t = luz.tono(c); val w = 0.55f * cerca * l.noche
            Color((t.red * alza * (1f + 0.55f * w)).coerceAtMost(1f), (t.green * alza * (1f + 0.1f * w)).coerceAtMost(1f), (t.blue * alza * (1f - 0.5f * w)).coerceAtMost(1f), t.alpha)
        }
    }
}
