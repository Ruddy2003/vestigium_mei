package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Cosa
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Los doce objetos del día de Marguerite (`PiezasMarguerite.kt`; tanda S22), en la esquina del taller. El día que tocan van
 * **bien a la vista**, cada uno donde lo dejaría alguien del taller al salir un momento a la acera:
 *
 * - **Los chicos** (el rodillo, la moleta, el lápiz con su navaja, el cuaderno, el peine, el lazo en su papel de seda, la
 *   postal, el libro de las flores, el abanico y el periódico) van **encima del cajón de resmas** que el taller deja en la
 *   acera junto a la puerta ([CajonNouveau]; está todos los días), de pie contra el rollo de estraza o tendidos en el pliego.
 *   Van agrandados lo justo para leerse a 380 px: cada uno mide al menos 30 px por su lado mayor (cada uno dice cuánto se
 *   agranda, en [ENCIMA_DE]) **[Diseño propio]**. Con lluvia o nieve, lo de papel y el lazo, bajo el paraguas del taller,
 *   abierto encima. Los dibujan [ChicosNouveau] y [PapelesNouveau].
 * - **La piedra litográfica**, el único grande ([GRANDES]), «que pesa como un niño», está de canto en la acera, recostada en
 *   el canto del alféizar junto a la jamba ([SitioNouveau.APOYO_GRANDE]); se entrega como [Cosa] ([PiedraNouveau]).
 * - **El delantal**, doblado sobre la baranda del carro de mano, colgando por fuera; el día de la prensa (sin el carro de
 *   mano), echado sobre el canto del cajón ([DelantalNouveau]). Nunca con forma de cuerpo.
 *
 * Salen todos los días del calendario que traen objeto, también en la calle de la Exposición (no es un estado provisional).
 *
 * **La luz** es la del cuadro ([MiradaNouveau]: el sol de [CamaraNouveau] o la luna), con la sombra de la casa cuando el sol
 * pasa detrás de ella; de noche, el gas del farol de la valla por la derecha, la lámpara del taller mientras está encendida
 * y el azul de la luna por el otro lado ([LuzObjNouveau]). Sin personas, letras ni números; el rojo, solo dentro de un
 * impreso (la postal y el abanico).
 */
internal object ObjetosNouveau {
    /** Los doce objetos del calendario de Marguerite. */
    val TODOS = listOf("piedra", "rodillo", "moleta", "lapiz", "cuaderno", "delantal", "peine", "lazo", "postal", "libro_flores", "abanico", "periodico")

    /** El grande (el de la escena): la piedra litográfica. */
    val GRANDES: Set<String> get() = EscenaNouveau.GRANDES

    /** Lo que es de papel (lo dibuja [PapelesNouveau]). */
    val DE_PAPEL = setOf("cuaderno", "postal", "libro_flores", "abanico", "periodico")

    /** Lo que no se deja a la lluvia ni a la nieve: lo de papel y el lazo en su papel de seda, bajo el paraguas. */
    val A_CUBIERTO = DE_PAPEL + "lazo"

    /** Dónde va un objeto. */
    enum class Sitio { CAJON, JAMBA, CARRO }

    /** Dónde va el objeto [id]; el delantal, el día de la prensa ([prensa]: no está el carro de mano), en el cajón. */
    fun sitio(id: String, prensa: Boolean): Sitio = when {
        id in GRANDES -> Sitio.JAMBA
        id == "delantal" -> if (prensa) Sitio.CAJON else Sitio.CARRO
        else -> Sitio.CAJON
    }

    /** Si hoy es el día de la prensa (el carro de mano no está). */
    fun prensa(m: Momento): Boolean = EscenaNouveau.hoyEs(m, "prensa_vapor")

    /** Si hoy sale un objeto: lo hay y es de Marguerite. No hay estados provisionales: la calle de la Exposición los lleva igual. */
    fun sale(m: Momento): Boolean = m.ficha.objeto in TODOS

    /** Si hoy sale el objeto [id]. */
    fun hoyEs(m: Momento, id: String): Boolean = m.ficha.objeto == id && sale(m)

    fun esGrande(id: String?): Boolean = id in GRANDES

    /** Dónde va hoy el objeto, o null si no sale. */
    fun sitio(m: Momento): Sitio? = if (!sale(m)) null else sitio(m.ficha.objeto!!, prensa(m))

    /** Si el objeto [id] va hoy bajo el paraguas: es de los que no se mojan y llueve o nieva. */
    fun bajoElParaguas(v: MiradaNouveau, id: String?): Boolean = id in A_CUBIERTO && CajonNouveau.llueve(v)

    /** Dónde está hoy el objeto en el lienzo: encima del cajón, en la jamba o en el carro. Sin objeto, el cajón. */
    fun donde(m: Momento): Offset = when (sitio(m)) {
        null, Sitio.CAJON -> CajonNouveau.ENCIMA
        Sitio.JAMBA -> SitioNouveau.APOYO_GRANDE
        Sitio.CARRO -> DelantalNouveau.EN_EL_CARRO
    }

    /**
     * La x del ancla OBJETO del gato, dentro de su tramo del suelo (de [EscenaNouveau.GATO_DESDE] a
     * [EscenaNouveau.GATO_HASTA]): la piedra, la de la jamba; lo del cajón y el delantal, la de siempre de los chicos
     * ([SitioNouveau.SOPORTE_CHICO], x ≈ 86), la del tramo junto al cajón que fija la prueba del cuadro. El gato se pone a
     * un lado del ancla, donde cabe: a la derecha del cajón.
     */
    fun ancla(m: Momento): Float = if (sitio(m) == Sitio.JAMBA) SitioNouveau.APOYO_GRANDE.x else SitioNouveau.SOPORTE_CHICO.x

    // ---------------------------------------------------------------- El enganche con el cuadro

    /** El cajón (todos los días) y el objeto de hoy: después de la casa del taller, del carro (o la prensa) y de lo de la puerta. */
    fun DrawScope.objetos(v: MiradaNouveau) {
        val id = if (sale(v.m)) v.m.ficha.objeto else null
        with(CajonNouveau) { cajon(luz(v), bajoElParaguas(v, id)) }
        if (id == null) return
        if (id in GRANDES) grande(id, v)?.pintar?.invoke(this) else chico(id, v)
    }

    /** El grande de hoy, o null si no sale o es de los chicos. */
    fun grande(m: Momento, v: MiradaNouveau): Cosa? = if (sitio(m) == Sitio.JAMBA) grande(m.ficha.objeto, v) else null

    /** El grande [id] (sin mirar si hoy sale: para las pruebas y las hojas); null si no es de los grandes. */
    fun grande(id: String?, v: MiradaNouveau): Cosa? = when (id) {
        "piedra" -> PiedraNouveau.piedra(luzEn(v, Sitio.JAMBA))
        else -> null
    }

    /** El chico [id] en su sitio, sin el cajón (sin mirar si hoy sale: para las pruebas y las hojas). */
    fun DrawScope.chico(id: String?, v: MiradaNouveau) {
        if (id == null || id !in TODOS || id in GRANDES) return
        if (id == "delantal") {
            val s = sitio(id, prensa(v.m))
            with(DelantalNouveau) { delantal(luzEn(v, s), s == Sitio.CAJON) }
            return
        }
        val L = CajonNouveau.luz(v, bajoElParaguas(v, id))
        if (id in DE_PAPEL) with(PapelesNouveau) { papel(id, L) } else with(ChicosNouveau) { chico(id, L) }
    }

    // ---------------------------------------------------------------- Encima del cajón

    /**
     * Dónde va cada chico encima del cajón ([CajonNouveau.Encima]: a lo largo, hacia atrás, el giro, cuánto se agranda y
     * cuánto se recuesta en el rollo). Van un poco a la derecha del medio, para tapar lo menos posible la puerta y la maceta.
     */
    val ENCIMA_DE = mapOf(
        "rodillo" to CajonNouveau.Encima(0.03f, -0.07f, 0.1f, 1.35f),
        "moleta" to CajonNouveau.Encima(0.03f, -0.04f, -0.15f, 2.6f),
        "lapiz" to CajonNouveau.Encima(-0.02f, -0.1f, -0.15f, 3.2f),
        "peine" to CajonNouveau.Encima(0.06f, 0.07f, -0.15f, 4.4f, -0.32f),
        "lazo" to CajonNouveau.Encima(0.05f, 0.05f, -0.15f, 3.3f, -0.25f),
        "cuaderno" to CajonNouveau.Encima(0.05f, 0.04f, -0.15f, 1.7f, -0.2f),
        "postal" to CajonNouveau.Encima(0.07f, 0.07f, -0.05f, 3.3f, -0.28f),
        "libro_flores" to CajonNouveau.Encima(0.07f, 0.04f, -0.45f, 2.6f, -0.12f),
        "abanico" to CajonNouveau.Encima(0.04f, 0.05f, -0.15f, 1.7f, -0.2f),
        "periodico" to CajonNouveau.Encima(0.02f, 0.04f, -0.15f, 1.8f, -0.2f),
    )

    /** El marco de un chico encima del cajón. */
    fun marcoDe(id: String): MarcoObjNouveau? = ENCIMA_DE[id]?.let { CajonNouveau.marco(it) }

    // ---------------------------------------------------------------- La luz de cada sitio

    /** Hacia el farol de gas de la valla (el que alumbra la esquina de noche). */
    private val FAROL = V3(VallaNouveau.FAROL.x, VallaNouveau.FAROL_ALTO, VallaNouveau.FAROL.y)

    /** Desde la jamba: el punto que mira cada luz. */
    private val EN_JAMBA = CamaraNouveau.ESCAPARATE.en(0.4f, 0.4f, 0.46f)

    /**
     * La luz de un sitio: la del cajón ([CajonNouveau.luz]); en la jamba, la del cuadro con la sombra de la casa cuando el
     * sol (o la luna) pasa detrás de la fachada del escaparate; de noche, el gas del farol de la valla (lejos: a unos 7 m de
     * la jamba, a 6 del carro), la lámpara del taller por detrás del vidrio (en la jamba, mientras está encendida) y el azul
     * de la noche por el otro lado, de arriba a la izquierda **[Aproximación]**.
     */
    fun luzEn(v: MiradaNouveau, s: Sitio): LuzObjNouveau {
        val azul = v.noche * (0.4f + 0.35f * v.luna)
        val lam = HorasNouveau.lampara(v.m) * (0.15f + 0.85f * v.noche)
        val delVidrio = V3(-CamaraNouveau.N_TALLER.x, 0.25f, -CamaraNouveau.N_TALLER.z)
        return when (s) {
            Sitio.CAJON -> CajonNouveau.luz(v)
            Sitio.JAMBA -> LuzObjNouveau(v, sombraDeLaFachada(v), 0.22f * v.gas, FAROL - EN_JAMBA, 0.2f * lam, delVidrio, azul, EN_JAMBA)
            Sitio.CARRO -> LuzObjNouveau(v, 0f, 0.4f * v.gas, FAROL - DelantalNouveau.CARRO_MUNDO, 0f, delVidrio, azul, DelantalNouveau.CARRO_MUNDO)
        }
    }

    /**
     * Cuánto está en la sombra de la casa lo que hay delante de la fachada del escaparate, de 0 a 1: nada mientras el sol
     * le da (por la mañana, rasante desde la derecha), toda en cuanto pasa detrás de la fachada **[Aproximación]**.
     */
    fun sombraDeLaFachada(v: MiradaNouveau): Float {
        val n = CamaraNouveau.N_TALLER; val d = v.sol.dir
        val cara = d.x * n.x + d.y * n.y + d.z * n.z
        return ((0.16f - cara) / 0.18f).coerceIn(0f, 1f)
    }
}

/**
 * La luz con que se pinta un objeto en su sitio: la del cuadro ([v]), apagada por [sombra] (la de la casa: sin sol
 * directo); la del cielo, que aclara lo que mira arriba y a la plaza y oscurece lo que mira a la pared; de noche, el [gas]
 * (de 0 a 1) que llega de [haciaGas], la [lampara] del taller desde [haciaLampara] y el [azul] de la noche desde arriba a
 * la izquierda **[Aproximación]**. Las normales van en los ejes de la cámara: x a la derecha, y arriba, z al fondo.
 * [donde] es el punto del mundo que alumbra (para los brillos, que dependen de desde dónde se mira). [cubierto]: está a
 * cubierto (bajo el paraguas): no se moja ni le cae nieve.
 */
internal class LuzObjNouveau(val v: MiradaNouveau, val sombra: Float, val gas: Float, haciaGas: V3, val lampara: Float, haciaLampara: V3, val azul: Float, donde: V3,
                             val cubierto: Boolean = false) {
    val hg: V3 = PiezasObjNouveau.norma(haciaGas)
    val hl: V3 = PiezasObjNouveau.norma(haciaLampara)
    val ha: V3 = PiezasObjNouveau.norma(V3(-0.7f, 0.6f, -0.4f))
    val noche: Float get() = v.noche

    /** Hacia quien mira, desde el sitio. */
    val ojo: V3 = PiezasObjNouveau.norma(V3(-donde.x, CamaraNouveau.OJO - donde.y, -donde.z))

    /** Lo que marca aquí el sol (o la luna), de 0 a 1: nada en la sombra de la casa. */
    val sol: Float = v.sol.fuerza * (1f - sombra)

    /** Hacia dónde está la luz que manda: el gas de noche, si llega; si no, el sol, el azul o el cielo. */
    val principal: V3 = when {
        gas > 0.2f -> hg
        sol > 0.08f -> v.sol.dir
        azul > 0.15f -> ha
        else -> CIELO
    }

    /** El color [color] de una cara con la normal [n] (no hace falta que sea unitaria). */
    fun c(color: Color, n: V3): Color {
        val u = PiezasObjNouveau.norma(n)
        val base = if (sombra < 0.01f) v.cara(color, u) else lerp(v.cara(color, u), v.caraEnSombra(color, u), sombra.coerceIn(0f, 1f))
        // El cielo: lo que mira arriba y a la plaza recibe más; lo que mira a la pared o al suelo, menos.
        val cielo = PiezasObjNouveau.punto(u, CIELO)
        var r = if (cielo >= 0f) lerp(base, v.l.tono(lerp(color, Color.White, 0.3f)), (0.14f * cielo * (0.35f + 0.65f * sombra) * v.dia).coerceIn(0f, 1f))
        else lerp(base, lerp(base, ColorNouveau.NOCHE, 0.55f), (0.3f * -cielo).coerceIn(0f, 1f))
        if (gas > 0.01f) {
            val k = gas * (0.12f + 0.88f * PiezasObjNouveau.punto(u, hg).coerceAtLeast(0f))
            r = lerp(r, aLaLuz(color, ColorNouveau.GAS), (0.85f * k).coerceIn(0f, 0.8f))
        }
        if (lampara > 0.01f) {
            val k = lampara * PiezasObjNouveau.punto(u, hl).coerceAtLeast(0f)
            if (k > 0.01f) r = lerp(r, aLaLuz(color, ColorNouveau.LAMPARA), (0.8f * k).coerceIn(0f, 0.7f))
        }
        if (azul > 0.01f) {
            val k = azul * PiezasObjNouveau.punto(u, ha).coerceAtLeast(0f)
            if (k > 0.01f) r = lerp(r, frio(color), (0.5f * k).coerceIn(0f, 1f))
        }
        return r
    }

    /** El color [c] alumbrado por una luz tibia [luz]: más claro y más cálido, sin pasarse de 1. */
    private fun aLaLuz(c: Color, luz: Color): Color =
        Color((c.red * 1.3f * luz.red + 0.05f).coerceIn(0f, 1f), (c.green * 1.15f * luz.green + 0.03f).coerceIn(0f, 1f), (c.blue * 0.85f * luz.blue).coerceIn(0f, 1f), c.alpha)

    /** El color de la luna sobre algo de color [c]: frío y apagado. */
    private fun frio(c: Color): Color {
        val l = ColorNouveau.LUNA
        val f = lerp(Color(c.red * l.red, c.green * l.green, c.blue * l.blue), l, 0.12f)
        return Color(f.red * 0.58f, f.green * 0.62f, f.blue * 0.78f, c.alpha)
    }

    /** Cuánto brilla una cara lisa con la normal [n] (de 0 a 1): donde refleja la luz que manda hacia quien mira; [dureza], lo estrecho del brillo. */
    fun brilla(n: V3, dureza: Float = 26f): Float {
        val u = PiezasObjNouveau.norma(n); val p = principal
        val mitad = PiezasObjNouveau.norma(p + ojo)
        val fuerza = maxOf((0.35f + 0.65f * sol) * (1f - noche), gas * 1.6f, lampara * 1.2f, 0.5f * azul)
        return PiezasObjNouveau.punto(u, mitad).coerceAtLeast(0f).pow(dureza) * 0.75f * fuerza.coerceIn(0f, 1f)
    }

    /** El color del brillo: blanco cálido de día; de noche, el del gas o el de la luna. */
    val colorBrillo: Color get() = when {
        gas > 0.2f -> lerp(ColorNouveau.GAS, Color.White, 0.4f)
        noche > 0.5f -> lerp(ColorNouveau.LUNA, Color.White, 0.3f)
        else -> Color(0xFFFFF8E8)
    }

    /** Una cara lisa (metal, tinta, seda, carey): su color con su brillo encima. */
    fun liso(color: Color, n: V3, brillo: Float = 1f, dureza: Float = 26f): Color = lerp(c(color, n), colorBrillo, (brilla(n, dureza) * brillo).coerceIn(0f, 1f))

    private companion object {
        /** De dónde viene la luz del cielo: de arriba y de la plaza. */
        val CIELO = PiezasObjNouveau.norma(V3(0.35f, 0.85f, -0.45f))
    }
}

/**
 * Un objeto puesto en el mundo: su pie en [o] (en metros, en los ejes de la cámara), girado [rumbo] (el ángulo de su x en
 * la planta), agrandado [tam] y volcado [vuelco] hacia quien mira (gira alrededor de su x: la cabeza hacia delante, para
 * que se vea un poco más de lo de arriba). Sus ejes: x a su derecha, y arriba, z hacia su espalda; el frente mira a −z.
 * Se proyecta con la cámara de verdad ([CamaraNouveau.p]).
 */
internal class MarcoObjNouveau(val o: V3, rumbo: Float, val tam: Float, vuelco: Float = 0f) {
    private val cr = cos(rumbo); private val sr = sin(rumbo)
    private val cv = cos(vuelco); private val sv = sin(vuelco)

    /** Un vector del marco en el mundo, sin agrandar. */
    fun vec(x: Float, y: Float, z: Float): V3 {
        val yy = y * cv + z * sv; val zz = -y * sv + z * cv
        return V3(x * cr - zz * sr, yy, x * sr + zz * cr)
    }

    fun en(x: Float, y: Float, z: Float): V3 = o + vec(x, y, z) * tam
    fun en(p: V3): V3 = en(p.x, p.y, p.z)
    fun q(x: Float, y: Float, z: Float): Offset = CamaraNouveau.p(en(x, y, z))
    fun q(p: V3): Offset = q(p.x, p.y, p.z)

    /** Una normal del marco en el mundo (unitaria). */
    fun n(x: Float, y: Float, z: Float): V3 = PiezasObjNouveau.norma(vec(x, y, z))
    fun n(p: V3): V3 = n(p.x, p.y, p.z)

    /** Cuántas unidades del lienzo mide aquí un metro del objeto (ya agrandado). */
    val k: Float get() = CamaraNouveau.k(o.z) * tam

    /** Si una cara con la normal [nn] (del marco) que pasa por [p] mira hacia quien mira. */
    fun seVe(p: V3, nn: V3): Boolean {
        val w = en(p); val u = vec(nn.x, nn.y, nn.z)
        return u.x * -w.x + u.y * (CamaraNouveau.OJO - w.y) + u.z * -w.z > 0f
    }
}

/** Los colores de los objetos: mezclas de la paleta del cuadro ([ColorNouveau]) **[Diseño propio]**. */
internal object ColorObjNouveau {
    private val C = ColorNouveau
    /** La piedra de Baviera: gris claro, un poco amarillento. */
    val PIEDRA_LITO = lerp(lerp(C.PIEDRA, C.PIZARRA, 0.3f), C.PIEDRA_CALIDA, 0.14f)
    val CANTO_LITO = lerp(PIEDRA_LITO, C.TRONCO, 0.38f)
    /** La tinta litográfica: negra, un poco violeta, grasa. */
    val TINTA = Color(0xFF1E1B26)
    /** El lápiz graso en la piedra y en el papel. */
    val GRASO = lerp(C.INTERIOR, C.NOCHE, 0.35f)
    val GRAFITO = lerp(C.PIZARRA, C.NOCHE, 0.25f)
    val CUERO = lerp(C.INTERIOR, C.PIEDRA_CALIDA, 0.38f)
    val MADERA = lerp(C.TABLA, C.PIEDRA_CALIDA, 0.4f)
    val MADERA_OSC = lerp(C.TABLA, C.INTERIOR, 0.55f)
    val LATON = lerp(C.ORO, C.TRONCO, 0.32f)
    val ACERO = lerp(C.CINC, Color.White, 0.25f)
    val MARMOL = lerp(C.PIEDRA, C.CINC, 0.2f)
    val PAPEL_BARATO = lerp(C.PAPEL, C.TABLA, 0.16f)
    val DIARIO = lerp(C.PAPEL, C.PIEDRA, 0.5f)
    val CARTON = lerp(lerp(C.CINC, C.TABLA, 0.5f), C.PIEDRA, 0.2f)
    val SEDA = lerp(C.IRIS, C.MALVA, 0.12f)
    val PAPEL_SEDA = lerp(C.PAPEL, Color.White, 0.55f)
    /** El carey: color de miel, con manchas oscuras. */
    val CAREY = lerp(Color(0xFFD69C48), C.TRONCO, 0.08f)
    val CAREY_OSC = lerp(lerp(C.TRONCO, C.INTERIOR, 0.5f), Color(0xFF5A2A14), 0.3f)
    /** La tela del libro de la abuela: un malva pardo, desvaído. */
    val TELA_LIBRO = lerp(C.MALVA, C.TRONCO, 0.48f)
    /** El dril azul del delantal: el azul hondo de la ropa de trabajo, apenas gastado (no el azul lavado de un pantalón). */
    val DRIL = lerp(Color(0xFF2A4277), C.CINC, 0.16f)
    val CHOCOLATE = Color(0xFF5C3A28)
}

/** Las piezas de dibujo que comparten los objetos. */
internal object PiezasObjNouveau {
    fun norma(a: V3): V3 { val l = sqrt(a.x * a.x + a.y * a.y + a.z * a.z).coerceAtLeast(1e-5f); return V3(a.x / l, a.y / l, a.z / l) }
    fun punto(a: V3, b: V3): Float = a.x * b.x + a.y * b.y + a.z * b.z
    fun cruz(a: V3, b: V3): V3 = V3(a.y * b.z - a.z * b.y, a.z * b.x - a.x * b.z, a.x * b.y - a.y * b.x)
    fun largo(a: V3): Float = sqrt(a.x * a.x + a.y * a.y + a.z * a.z)
    fun Color.a(alfa: Float): Color = copy(alpha = alfa.coerceIn(0f, 1f))
    fun mitad(a: Offset, b: Offset, t: Float = 0.5f): Offset = Offset(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t)
    fun distancia(a: Offset, b: Offset): Float = hypot(b.x - a.x, b.y - a.y)
}
