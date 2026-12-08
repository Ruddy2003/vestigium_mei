package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.a
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.brillo
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.contacto
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.cruz
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.lerp3
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.mas
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.nevado
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.nieveAlPie
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.normalDe
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.ovalo
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.torno
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.trazo
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.tubo
import io.github.ruddy2003.vestigium.ui.escenas.TrazoColonosObj.unidad
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Cosa
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Los objetos grandes de Ruth, en la tierra pisada junto a la lámina: la azada (con la hoja en la tierra) y la escopeta,
 * recostadas en ella, y el filtro de agua. Cada uno se entrega como [Cosa] (su silueta, su pie y cómo se pinta) y pinta
 * él mismo su sombra: en la tierra y, si el sol le da a la lámina, en ella. El origen es el pie
 * ([ObjetosColonos.T_GRANDE]); la lámina está en x = [PARED]. Desde la ronda de exteriores (dic 2026), «la lámina» de
 * estos ejes es la cara del poste del alero en la que se recuestan, y «la tierra», el tablón del escalón ([ObjetosColonos]).
 */
internal object GrandesColonos {
    private val C = ColorColonos
    private val O = ColorObjColonos

    /** Dónde está la lámina, en los ejes del objeto (metros hacia fuera desde el pie). */
    const val PARED = -0.2f

    /** El grande [id], o null si no es de los grandes. [apoyo] es la marca del cuadro; la herramienta la toca a su altura o más arriba. */
    fun grande(id: String, v: VistaObjColonos, apoyo: Offset, encierro: Boolean): Cosa? {
        if (id == "azada") return HerramientasColonos.azada(v, encierro)
        if (id == "escopeta") return HerramientasColonos.escopeta(v, recargada(1.1f, encierro, LOMO_ESCOPETA))
        if (id == "filtro") return filtro(v)
        return null
    }

    /**
     * Dónde pisa y dónde toca la lámina la escopeta, de [largo] metros (la azada se asienta en su hoja: lo dice
     * `HerramientasColonos.azada`): el pie, a un palmo de la pared; la punta, en la lámina. En el encierro el pie va
     * delante del montón de nieve (que llega a medio metro de la pared) y la punta toca la lámina por encima del montón
     * **[Diseño propio]**. La punta toca la lámina un poco hacia la puerta, para que se vea apoyada en ella y no en el
     * aire de la esquina; [metida] corre ese punto hacia dentro lo que la pieza sobresale de su eje (la escopeta se dibuja
     * con el lomo a [LOMO_ESCOPETA] del eje que va del pie a la punta).
     */
    private fun recargada(largo: Float, encierro: Boolean, metida: Float = 0f): Pair<V3, V3> {
        val pie = if (encierro) V3(0.36f, 0f, 0.02f) else V3(0.03f, 0f, 0.01f)
        val x = PARED + 0.025f - metida
        val dx = pie.x - x; val dz = -0.03f
        return pie to V3(x, sqrt((largo * largo - dx * dx - dz * dz).coerceAtLeast(0.1f)), pie.z + dz)
    }

    /** Cuánto se aparta el lomo de la escopeta del eje del pie a la punta (`HerramientasColonos.arma`). */
    private const val LOMO_ESCOPETA = 0.08f

    /** La sombra de un palo: muestras de su [eje] llevadas a la tierra o a la lámina, unidas. */
    internal fun DrawScope.sombraDePalo(v: VistaObjColonos, eje: List<V3>, r: Float) {
        val f = v.fuerza
        if (f < 0.03f) return
        val muestras = (0 until eje.size - 1).flatMap { i -> (0 until 6).map { j -> lerp3(eje[i], eje[i + 1], j / 6f) } } + eje.last()
        val q = muestras.map { v.q(v.sombraDe(it, PARED)) }
        drawPath(Path().apply { moveTo(q[0].x, q[0].y); for (p in q.drop(1)) lineTo(p.x, p.y) }, v.p.r.color.a(0.55f * f / 0.72f), style = Stroke((2.2f * r * v.k).coerceAtLeast(0.8f), cap = StrokeCap.Round), blendMode = BlendMode.Multiply)
    }

    /** La sombra de una cara (sus [puntos]) en la tierra o en la lámina (nada si la cara se hundió entera en la nieve). */
    internal fun DrawScope.sombraDeCara(v: VistaObjColonos, puntos: List<V3>, alfa: Float = 0.8f) {
        val f = v.fuerza
        if (f < 0.03f || puntos.size < 3) return
        drawPath(poligono(envolvente(puntos.map { v.q(v.sombraDe(it, PARED)) })), v.p.r.color.a(alfa * f / 0.72f), blendMode = BlendMode.Multiply)
    }

    // ---------------------------------------------------------------- El filtro

    /** Dónde está el filtro: junto al pie, entre el poste y el bidón del agua ([CasaColonos]). */
    private val SITIO_FILTRO = V3(0.12f, 0f, 0.05f)

    /**
     * El filtro: un barril de plástico de antes, sobre dos piedras, con la grava, la arena y el carbón de leña que se
     * adivinan por el plástico, un trapo atado arriba (por donde se echa el agua), el grifo abajo, el jarro de lata debajo y
     * la gota que cae.
     */
    private fun filtro(v: VistaObjColonos): Cosa {
        val c = SITIO_FILTRO; val r = 0.2f; val alto = 0.7f
        val ang = ChicosColonos.haciaElOjo(v, c.x, c.z)
        val frente = V3(cos(ang), 0f, sin(ang))
        val jarro = c.mas(frente, r + 0.07f)
        val bordes = (0 until 12).flatMap { j -> val t = 6.2832f * j / 12f; listOf(V3(c.x + r * cos(t), 0f, c.z + r * sin(t)), V3(c.x + r * cos(t), alto, c.z + r * sin(t))) }
        val forma = poligono(envolvente((bordes + jarro + jarro.mas(V3(0f, 0.12f, 0f))).map { v.q(it) }))
        return Cosa(forma, v.q(c.mas(frente, r))) {
            sombraDeCara(v, bordes, 0.7f)
            contacto(v, c.x, c.z, r * 1.1f, r * 1.1f, 0.5f)
            nieveAlPie(v, c.x, c.z, r * 1.1f, r * 1.1f)
            with(FiltroColonos) {
                piedras(v, c, ang)
                barril(v, c, r, alto, ang)
                capas(v, c, r, ang)
                trapo(v, c, r, alto)
                grifo(v, c, r, ang)
                jarro(v, jarro, ang)
            }
            nevado(v, V3(c.x, alto + 0.01f, c.z), r * 0.9f, r * 0.9f)
        }
    }
}

/** Las piezas del filtro de agua (las llama [GrandesColonos]). */
internal object FiltroColonos {
    private val C = ColorColonos
    private val O = ColorObjColonos
    private val ARRIBA = V3(0f, 1f, 0f)
    private const val SOBRE = 0.12f

    /** Las dos piedras planas que lo levantan del suelo (para que quepa el jarro bajo el grifo). */
    fun DrawScope.piedras(v: VistaObjColonos, c: V3, ang: Float) {
        val lado = V3(-sin(ang), 0f, cos(ang))
        for ((k, s) in listOf(-1f to 0.95f, 1f to 1.05f)) {
            val p = c.mas(lado, 0.12f * k)
            torno(v, p.x, p.z, listOf(0f to 0.11f * s, 0.05f to 0.12f * s, SOBRE to 0.09f * s), C.PIEDRA, lerp(C.PIEDRA, C.CAL, 0.1f), n = 12)
        }
    }

    /** El barril: plástico blanco de antes, con sus dos aros, un poco transparente. */
    fun DrawScope.barril(v: VistaObjColonos, c: V3, r: Float, alto: Float, ang: Float) {
        val perfil = listOf(SOBRE to r * 0.93f, SOBRE + 0.016f to r, 0.27f to r, 0.282f to r * 1.035f, 0.296f to r, 0.53f to r, 0.542f to r * 1.035f, 0.556f to r, alto - 0.014f to r, alto to r * 0.95f)
        torno(v, c.x, c.z, perfil, O.PLASTICO, lerp(O.PLASTICO, C.CAL, 0.2f), n = 24)
        val t = ang + 0.55f
        trazo(v, listOf(V3(c.x + r * 1.01f * cos(t), SOBRE + 0.04f, c.z + r * 1.01f * sin(t)), V3(c.x + r * 1.01f * cos(t), alto - 0.03f, c.z + r * 1.01f * sin(t))), Color.White.a(0.4f * (1f - 0.6f * v.noche)), 0.022f * v.k)
    }

    /** Lo de dentro que se adivina por el plástico: la grava abajo, el carbón, la arena y el agua arriba. */
    fun DrawScope.capas(v: VistaObjColonos, c: V3, r: Float, ang: Float) {
        val capas = listOf(Triple(SOBRE + 0.02f, 0.27f, lerp(C.PIEDRA, C.NEGRA, 0.25f)), Triple(0.27f, 0.37f, lerp(C.QUEMADO, C.NEGRA, 0.4f)), Triple(0.37f, 0.5f, lerp(C.ESPIGA, C.TIERRA, 0.4f)), Triple(0.5f, 0.62f, O.AGUA_DENTRO))
        for ((y0, y1, color) in capas) {
            val arco0 = (0..12).map { j -> val t = ang - 1.45f + 2.9f * j / 12f; V3(c.x + r * 1.004f * cos(t), y0, c.z + r * 1.004f * sin(t)) }
            val arco1 = arco0.map { V3(it.x, y1, it.z) }
            drawPath(poligono((arco0 + arco1.reversed()).map { v.q(it) }), v.c(color, cos(ang), 0f, sin(ang)).a(0.32f))
        }
        for (i in 0 until 26) {
            val t = ang - 1.2f + 2.4f * ((i * 37) % 26) / 26f; val y = SOBRE + 0.03f + 0.12f * ((i * 11) % 13) / 13f
            drawCircle(v.c(lerp(C.PIEDRA, C.NEGRA, 0.4f), cos(t), 0f, sin(t)).a(0.35f), (0.007f * v.k).coerceAtLeast(0.4f), v.q(V3(c.x + r * cos(t), y, c.z + r * sin(t))))
        }
    }

    /** El trapo atado sobre la boca, por donde se echa el agua, con su cuerda y los picos que cuelgan. */
    fun DrawScope.trapo(v: VistaObjColonos, c: V3, r: Float, alto: Float) {
        val tela = lerp(O.TRAPO, C.CAL, 0.3f)
        torno(v, c.x, c.z, listOf(alto - 0.05f to r * 1.03f, alto - 0.01f to r * 1.03f, alto + 0.012f to r * 0.9f, alto + 0.02f to r * 0.5f), tela, lerp(tela, C.CAL, 0.1f), n = 20)
        val ang = ChicosColonos.haciaElOjo(v, c.x, c.z)
        val cuerda = (0..12).map { j -> val t = ang - 1.6f + 3.2f * j / 12f; V3(c.x + r * 1.045f * cos(t), alto - 0.032f, c.z + r * 1.045f * sin(t)) }
        trazo(v, cuerda, v.c(C.TABLA_OSC, cos(ang), 0f, sin(ang)), (0.008f * v.k).coerceAtLeast(0.6f))
        for (k in listOf(-0.9f, 0.5f)) {
            val t = ang + k; val p = V3(c.x + r * 1.04f * cos(t), alto - 0.05f, c.z + r * 1.04f * sin(t))
            drawPath(poligono(listOf(p.mas(V3(-sin(t), 0f, cos(t)), -0.03f), p.mas(V3(-sin(t), 0f, cos(t)), 0.03f), p.mas(ARRIBA, -0.07f).mas(V3(-sin(t), 0f, cos(t)), 0.006f)).map { v.q(it) }), v.c(tela, cos(t), -0.2f, sin(t)))
        }
    }

    /** El grifo de abajo, de frente: el tubo, la llave y la boca hacia abajo. */
    fun DrawScope.grifo(v: VistaObjColonos, c: V3, r: Float, ang: Float) {
        val f = V3(cos(ang), 0f, sin(ang)); val lado = V3(-sin(ang), 0f, cos(ang))
        val metal = lerp(C.ESPIGA, C.OXIDO, 0.45f)
        val sale = V3(c.x, SOBRE + 0.07f, c.z).mas(f, r - 0.005f)
        val codo = sale.mas(f, 0.06f)
        tubo(v, listOf(sale, codo), 0.012f, metal, brillo = 0.6f)
        tubo(v, listOf(codo, codo.mas(ARRIBA, -0.035f)), 0.01f, metal, brillo = 0.5f)
        tubo(v, listOf(codo.mas(f, -0.025f).mas(ARRIBA, 0.012f), codo.mas(f, -0.025f).mas(ARRIBA, 0.035f)), 0.005f, metal)
        tubo(v, listOf(codo.mas(f, -0.025f).mas(ARRIBA, 0.035f).mas(lado, -0.022f), codo.mas(f, -0.025f).mas(ARRIBA, 0.035f).mas(lado, 0.022f)), 0.0065f, lerp(C.LADRILLO, C.NEGRA, 0.25f))
    }

    /** El jarro de lata bajo el grifo, con su asa y el agua, y la gota que cae. */
    fun DrawScope.jarro(v: VistaObjColonos, c: V3, ang: Float) {
        val lado = V3(-sin(ang), 0f, cos(ang)); val f = V3(cos(ang), 0f, sin(ang))
        val r = 0.05f; val h = 0.1f
        contacto(v, c.x, c.z, r, r, 0.5f)
        drawPath(ovalo(v, c.mas(V3(0f, 0.002f, 0f)), V3(0.1f, 0f, 0f), V3(0f, 0f, 0.07f)), v.c(lerp(C.BARRO, C.NEGRA, 0.3f), 0f, 1f, 0f).a(0.45f))
        tubo(v, listOf(c.mas(lado, r * 0.9f).mas(ARRIBA, h * 0.85f), c.mas(lado, r * 1.6f).mas(ARRIBA, h * 0.7f), c.mas(lado, r * 1.5f).mas(ARRIBA, h * 0.3f), c.mas(lado, r * 0.9f).mas(ARRIBA, h * 0.2f)), 0.006f, O.ALUMINIO, brillo = 0.4f)
        torno(v, c.x, c.z, listOf(0f to r * 0.92f, 0.008f to r, h to r * 1.04f), O.ALUMINIO, null, n = 16)
        drawPath(ovalo(v, V3(c.x, h, c.z), V3(r * 1.04f, 0f, 0f), V3(0f, 0f, r * 1.04f)), v.c(lerp(O.AGUA_DENTRO, C.NEGRA, 0.2f), 0f, 1f, 0f))
        trazo(v, (0..8).map { j -> val t = ang - 1.5f + 3f * j / 8f; V3(c.x + r * 1.04f * cos(t), h, c.z + r * 1.04f * sin(t)) }, v.c(O.FILO, 0f, 1f, -0.5f), (0.005f * v.k).coerceAtLeast(0.5f))
        val boca = c.mas(f, -0.015f).mas(ARRIBA, SOBRE + 0.035f)
        val gota = v.q(lerp3(boca, V3(boca.x, h, boca.z), 0.55f))
        val alto = 0.016f * v.k; val ancho = 0.006f * v.k
        drawPath(Path().apply { moveTo(gota.x, gota.y - alto); cubicTo(gota.x + ancho, gota.y - alto * 0.2f, gota.x + ancho, gota.y + alto * 0.4f, gota.x, gota.y + alto * 0.45f); cubicTo(gota.x - ancho, gota.y + alto * 0.4f, gota.x - ancho, gota.y - alto * 0.2f, gota.x, gota.y - alto); close() }, lerp(v.p.l.medio, Color.White, 0.35f).a(0.9f))
        brillo(v, gota + Offset(-ancho * 0.3f, -alto * 0.1f), ancho * 0.3f, alto * 0.2f, 0.8f)
    }
}
