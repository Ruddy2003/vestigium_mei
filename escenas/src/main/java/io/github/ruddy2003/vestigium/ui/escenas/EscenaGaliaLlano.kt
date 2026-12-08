package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.humo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.resplandor
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Semilla
import kotlin.math.abs

/**
 * Lo que el cuento pone en la llanura, lejos y en chico: **los campamentos de César** (arco `romanos`: dos recintos de
 * empalizada, con su foso oscuro, la tierra pisada clara, las dos calles en cruz, las tiendas en filas y la tienda roja
 * del jefe; una zanja doble con su terraplén los une; su humo todo el día y, de noche, sus hogueras en hilera; el rojo de
 * Roma es solo suyo), **las granjas quemadas** (arco `danos`: negras y sin techo sobre su mancha de tierra quemada, y
 * humeando los seis días después de arder; al bajar el arco, con el techo nuevo, más claro) y el día que arden (`humo`),
 * **las antorchas** que corren de noche por los caminos
 * (`grito`), **el roble viejo** que arde en el bosque de la otra ladera (`tormenta`), **los fuegos sembrados** de
 * Samonios en los altos y **la siega** (gavillas en filas en las parcelas).
 */
internal object LlanoGalia {
    private val C = ColorGalia
    private val ROMA = Color(0xFFA33A2A)

    /** Los dos campamentos: centro, ancho y hondo en el lienzo (del lado derecho, bajo el horizonte: no tapan el hito). */
    private val CAMPAMENTOS = listOf(Triple(Offset(270f, 138.5f), 30f, 9f), Triple(Offset(335f, 129.5f), 26f, 8f))
    /** Donde arde el roble del rayo: en la línea del bosque de la otra ladera. */
    private val ROBLE_DEL_RAYO = Offset(240f, CamaraGalia.H - 2.2f)

    fun DrawScope.senales(v: VistaGalia) {
        val m = v.m
        if (EscenaGalia.campamentos(m)) campamentos(v)
        if (EscenaGalia.siega(m)) siega(v)
        if (EscenaGalia.siembra(m)) arado(v)
        if (EscenaGalia.rayoEnElRobledal(m)) {
            resplandor(ROBLE_DEL_RAYO, 10f + 6f * v.noche, 0.85f, C.LUMBRE)
            drawPath(poligono(ROBLE_DEL_RAYO + Offset(-1.6f, 0.8f), ROBLE_DEL_RAYO + Offset(1.6f, 0.8f), ROBLE_DEL_RAYO + Offset(0.2f, -3.6f)), lerp(C.LUMBRE, Color.White, 0.35f))
        }
        if (EscenaGalia.fuegosSembrados(m) && v.lumbres > 0.05f) {
            val az = Azar(Semilla.de("galia", "samonios"))
            repeat(14) {
                val q = Offset(az.entre(150f, 398f), az.entre(CamaraGalia.H - 14f, CamaraGalia.H + 22f))
                if (q.x in 262f..338f && q.y < 114f) return@repeat
                resplandor(q, 5f, 0.7f * v.lumbres, C.LUMBRE); drawCircle(lerp(C.LUMBRE, Color.White, 0.4f), 0.6f, q)
            }
        }
        if (EscenaGalia.antorchas(m) && v.lumbres > 0.05f) {
            // Una fila de antorchas por el camino de la llanura, y otra que viene del río.
            val filas = listOf(listOf(LejosGalia.llano(60f, 260f), LejosGalia.llano(110f, 340f), LejosGalia.llano(90f, 460f), LejosGalia.llano(170f, 650f)),
                listOf(LejosGalia.llano(420f, 300f), LejosGalia.llano(360f, 420f), LejosGalia.llano(300f, 600f)))
            for (fila in filas) for (i in 0 until fila.size - 1) for (k in 0..3) {
                val q = fila[i] + (fila[i + 1] - fila[i]) * (k / 4f)
                resplandor(q, 3.5f, 0.8f * v.lumbres, C.LUMBRE); drawCircle(lerp(C.LUMBRE, Color.White, 0.5f), 0.55f, q)
            }
        }
    }

    /** Una granja según el arco `danos`: entera, quemada (negra y sin techo) o con el techo nuevo. */
    fun DrawScope.granja(v: VistaGalia, pie: Offset, k: Float, estado: EscenaGalia.Granja) {
        val lejos = 0.45f
        val izquierda = v.sol.dir.x < 0f
        val quemada = when (estado) { EscenaGalia.Granja.QUEMADA, EscenaGalia.Granja.ARDE -> true; EscenaGalia.Granja.SANA, EscenaGalia.Granja.NUEVA -> false }
        val paja = when (estado) { EscenaGalia.Granja.NUEVA -> lerp(C.PAJA, Color.White, 0.22f); EscenaGalia.Granja.SANA, EscenaGalia.Granja.QUEMADA, EscenaGalia.Granja.ARDE -> C.PAJA }
        // Lo quemado se lee contra el verde: la tierra negra alrededor (casi sin calima) y las paredes negras de verdad.
        val negro = v.l.tono(Color(0xFF1A1614), 0.1f)
        if (quemada) {
            drawOval(v.l.tono(lerp(C.TIERRA_OSC, Color(0xFF1A1614), 0.55f), 0.2f).copy(alpha = 0.85f), pie + Offset(-15f * k, -2.8f * k), Size(38f * k, 6.4f * k))
            drawOval(negro.copy(alpha = 0.7f), pie + Offset(-9f * k, -2f * k), Size(26f * k, 4f * k))
        }
        fun casa(c: Offset, ancho: Float, muro: Float, techo: Float) {
            val w = ancho * k; val hm = muro * k; val ht = techo * k
            if (quemada) {
                // Sin techo: las paredes mochas y desiguales, y las vigas quemadas que asoman, torcidas.
                drawPath(poligono(listOf(Offset(c.x - w / 2f, c.y), Offset(c.x - w / 2f, c.y - hm * 1.15f), Offset(c.x - w * 0.18f, c.y - hm * 0.7f), Offset(c.x + w * 0.06f, c.y - hm * 1.3f),
                    Offset(c.x + w * 0.3f, c.y - hm * 0.75f), Offset(c.x + w / 2f, c.y - hm), Offset(c.x + w / 2f, c.y))), negro)
                drawLine(negro, Offset(c.x - w * 0.3f, c.y - hm), Offset(c.x - w * 0.12f, c.y - hm - ht * 0.75f), maxOf(0.5f, 0.6f * k))
                drawLine(negro, Offset(c.x + w * 0.28f, c.y - hm), Offset(c.x + w * 0.14f, c.y - hm - ht * 0.5f), maxOf(0.5f, 0.6f * k))
                return
            }
            drawRect(v.cara(C.ZARZO, V3(0f, 0f, -1f), lejos), Offset(c.x - w / 2f, c.y - hm), Size(w, hm))
            val tejado = poligono(listOf(Offset(c.x - w * 0.62f, c.y - hm + 0.3f), Offset(c.x - w * 0.18f, c.y - hm - ht), Offset(c.x + w * 0.18f, c.y - hm - ht), Offset(c.x + w * 0.62f, c.y - hm + 0.3f)))
            drawPath(tejado, Brush.horizontalGradient(listOf(v.cara(paja, V3(if (izquierda) -1f else 1f, 0.8f, -0.4f), lejos), v.cara(paja, V3(if (izquierda) 1f else -1f, 0.8f, -0.4f), lejos)), c.x - w * 0.6f, c.x + w * 0.6f))
        }
        casa(pie, 11f, 1.8f, 4.5f)
        casa(pie + Offset(9.5f * k, -0.6f * k * 0.4f), 8f, 1.5f, 3.5f)
        drawLine(v.l.tono(C.MADERA, lejos), pie + Offset(-8f * k, 1.2f), pie + Offset(14f * k, 1.2f), 0.5f)
        if (estado == EscenaGalia.Granja.ARDE) {
            resplandor(pie + Offset(2f * k, -3f * k), 9f, 0.9f, C.LUMBRE)
            drawPath(poligono(pie + Offset(-1.5f, -1f), pie + Offset(3f, -1f), pie + Offset(0.6f, -6f)), lerp(C.LUMBRE, Color.White, 0.3f))
        }
    }

    /**
     * Los campamentos, legibles en chico: el foso oscuro por fuera, la tierra pisada clara por dentro con las dos calles en
     * cruz, las tiendas en filas (cada una con su lado de luz), la empalizada, la tienda roja del jefe en el cruce y, en el
     * grande, el estandarte rojo; la zanja doble con su terraplén que los une. De noche, sus hogueras en hilera.
     */
    private fun DrawScope.campamentos(v: VistaGalia) {
        val lejos = 0.4f
        val izq = v.sol.dir.x < 0f
        val suelo = v.cara(lerp(C.BARRO, C.PAJA, 0.7f), V3(0f, 1f, -0.3f), lejos)
        val calle = v.cara(lerp(C.PAJA, C.PIEDRA, 0.6f), V3(0f, 1f, -0.3f), lejos)
        val foso = v.l.tono(lerp(C.TIERRA_OSC, Color(0xFF1E1A16), 0.35f), lejos)
        val valla = v.cara(C.MADERA, V3(0f, 0.2f, -1f), lejos)
        val lona = lerp(C.ZARZO, C.MADERA, 0.3f)                              // las tiendas de cuero, más oscuras que el suelo
        val luz = v.cara(lona, V3(if (izq) -0.7f else 0.7f, 0.55f, -0.45f), lejos)
        val sombra = v.caraEnSombra(lona, V3(if (izq) 0.7f else -0.7f, 0.55f, -0.45f), lejos)
        val rojo = v.cara(ROMA, V3(0f, 0.6f, -0.8f), lejos)
        fun caja(c: Offset, w: Float, h: Float, mas: Float) = poligono(c + Offset(-w / 2f - mas, -h / 2f - mas * 0.6f), c + Offset(w / 2f + mas, -h / 2f - mas * 0.6f),
            c + Offset(w / 2f + 2f + mas, h / 2f + mas * 0.6f), c + Offset(-w / 2f - 2f - mas, h / 2f + mas * 0.6f))
        // La zanja doble que los une, con su terraplén claro en medio.
        val (a, wa, _) = CAMPAMENTOS[0]; val (b, wb, _) = CAMPAMENTOS[1]
        val desde = a + Offset(wa / 2f + 2.5f, 0f); val hasta = b + Offset(-wb / 2f - 2.5f, 0f)
        drawLine(calle, desde, hasta, 2f)
        drawLine(foso, desde + Offset(0f, -1.2f), hasta + Offset(0f, -1.2f), 0.7f)
        drawLine(foso, desde + Offset(0f, 1.2f), hasta + Offset(0f, 1.2f), 0.7f)
        for ((i, t) in CAMPAMENTOS.withIndex()) {
            val (c, w, h) = t
            val via = c.y + 0.6f                                                // la calle de través
            drawPath(caja(c, w, h, 1.4f), foso)
            drawPath(caja(c, w, h, 0f), suelo)
            // Las tiendas en filas, sin pisar las calles.
            var y = c.y - h / 2f + 0.5f
            while (y + 1.6f < c.y + h / 2f - 0.2f) {
                if (abs(y + 0.8f - via) > 1.4f) {
                    val mitad = w / 2f + 2f * (y - (c.y - h / 2f)) / h - 1.5f
                    var x = c.x - mitad
                    while (x + 2.4f < c.x + mitad) {
                        if (abs(x + 1.2f - c.x) > 1.7f) {
                            drawPath(poligono(Offset(x, y + 1.6f), Offset(x + 1.2f, y), Offset(x + 1.2f, y + 1.6f)), if (izq) luz else sombra)
                            drawPath(poligono(Offset(x + 1.2f, y + 1.6f), Offset(x + 1.2f, y), Offset(x + 2.4f, y + 1.6f)), if (izq) sombra else luz)
                        }
                        x += 3.1f
                    }
                }
                y += 2.3f
            }
            // La empalizada, más gruesa por delante, y las calles que la cruzan por sus cuatro puertas.
            drawPath(caja(c, w, h, 0.2f), valla, style = androidx.compose.ui.graphics.drawscope.Stroke(0.8f))
            drawLine(valla, c + Offset(-w / 2f - 2.2f, h / 2f + 0.2f), c + Offset(w / 2f + 2.2f, h / 2f + 0.2f), 1.2f)
            drawLine(calle, Offset(c.x - w / 2f - 2f, via), Offset(c.x + w / 2f + 2f, via), 1.1f)
            drawLine(calle, Offset(c.x, c.y - h / 2f - 0.6f), Offset(c.x, c.y + h / 2f + 0.8f), 1f)
            // La tienda del jefe, roja, junto al cruce; en el grande, el estandarte.
            drawRect(rojo, Offset(c.x - 1.9f, via - 2.9f), Size(3.8f, 1.7f))
            drawPath(poligono(Offset(c.x - 2.2f, via - 2.9f), Offset(c.x + 2.2f, via - 2.9f), Offset(c.x, via - 4.1f)), lerp(rojo, Color.Black, 0.22f))
            if (i == 0) {
                val asta = Offset(c.x + 4.2f, via - 0.6f)
                drawLine(valla, asta, asta + Offset(0f, -6.5f), 0.45f)
                drawRect(rojo, asta + Offset(0.2f, -6.3f), Size(2.1f, 1.5f))
            }
            if (v.lumbres > 0.05f) for (j in 0..5) {
                val q = Offset(c.x - w / 2f + w * j / 5f, c.y + h / 2f + 0.6f)
                resplandor(q, 3.5f, 0.75f * v.lumbres, C.LUMBRE); drawCircle(lerp(C.LUMBRE, Color.White, 0.4f), 0.5f, q)
            }
        }
    }

    /** La siega: la llanura de un amarillo sucio, con las gavillas en filas en las parcelas cercanas. */
    private fun DrawScope.siega(v: VistaGalia) {
        val sucio = v.l.tono(lerp(C.PAJA, C.BARRO, 0.35f), 0.35f)
        drawRect(sucio.copy(alpha = 0.35f), Offset(200f, CamaraGalia.H + 4f), Size(ANCHO - 200f, 50f))
        val gavilla = v.cara(lerp(C.PAJA, Color.White, 0.15f), V3(0.3f, 0.6f, -0.7f), 0.3f)
        val az = Azar(Semilla.de("galia", "gavillas"))
        for (z in listOf(260f, 300f, 350f, 420f)) {
            var x = -60f + az.entre(0f, 20f)
            while (x < 600f) {
                val q = LejosGalia.llano(x, z); val k = 300f / z
                if (q.x > 236f && q.x < ANCHO) drawLine(gavilla, q, q + Offset(0f, -2.4f * k), maxOf(0.5f, 0.8f * k), StrokeCap.Round)
                x += 14f
            }
        }
    }

    /** La siembra: unas parcelas cercanas recién aradas, oscuras, con los surcos que se van hacia el fondo. */
    private fun DrawScope.arado(v: VistaGalia) {
        val tierra = v.cara(lerp(C.TIERRA_OSC, C.BARRO, 0.3f), V3(0f, 0.9f, -0.4f), 0.3f)
        val surco = v.cara(C.TIERRA_OSC, V3(0f, 0.3f, -0.9f), 0.3f)
        for ((x, z0, w) in listOf(Triple(60f, 250f, 120f), Triple(260f, 290f, 160f), Triple(-120f, 350f, 140f), Triple(420f, 430f, 200f))) {
            val z1 = z0 * 1.22f
            drawPath(poligono(LejosGalia.llano(x, z0), LejosGalia.llano(x + w, z0), LejosGalia.llano(x + w, z1), LejosGalia.llano(x, z1)), tierra)
            for (k in 1..4) { val xx = x + w * k / 5f; drawLine(surco, LejosGalia.llano(xx, z0), LejosGalia.llano(xx, z1), 0.5f) }
        }
    }

    /** La parte viva: el humo de los campamentos todo el día, el de las granjas que arden y el del roble del rayo. */
    fun DrawScope.humos(v: VistaGalia, reloj: Float) {
        val m = v.m
        if (EscenaGalia.campamentos(m)) for ((i, t) in CAMPAMENTOS.withIndex()) humo(v.l, t.first + Offset(-4f, -2f), 14f, 4f, reloj, v.viento, 0.2f, 0.5f, semilla = 51 + i, bocanadas = 6, fuerza = 0.7f)
        if (EscenaGalia.rayoEnElRobledal(m)) humo(v.l, ROBLE_DEL_RAYO, 26f, 6f, reloj, v.viento, 0.55f, 0.45f, semilla = 61, bocanadas = 8, fuerza = 0.9f)
        for ((i, g) in LejosGalia.GRANJAS.withIndex()) {
            val q = LejosGalia.llano(g.first, g.second)
            when (EscenaGalia.granja(m, i)) {
                EscenaGalia.Granja.ARDE -> humo(v.l, q + Offset(0f, -3f), 34f, 7f, reloj, v.viento, 0.7f, 0.4f, semilla = 71 + i, bocanadas = 9, fuerza = 1f)
                EscenaGalia.Granja.QUEMADA -> if (humea(m, i)) humo(v.l, q + Offset(1f, -2f), 26f, 5.5f, reloj, v.viento, 0.65f, 0.3f, semilla = 81 + i, bocanadas = 7, fuerza = 0.9f)
                EscenaGalia.Granja.SANA, EscenaGalia.Granja.NUEVA -> Unit
            }
        }
    }

    /** Si la granja [i], ya quemada, todavía humea: los seis días después de arder (las dos cercanas, 25 feb a 2 mar 2029; la lejana, 6 a 11 may 2029). */
    private fun humea(m: Momento, i: Int): Boolean {
        if (m.ficha.temporada != 3 || m.ficha.vuelta > 0) return false
        val d = EscenaGalia.mesDia(m)
        return if (i < 2) d in "02-25".."03-02" else d in "05-06".."05-11"
    }
}
