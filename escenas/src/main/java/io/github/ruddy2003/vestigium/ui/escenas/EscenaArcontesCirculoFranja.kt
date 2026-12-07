package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CuartoCirculo.MURO
import io.github.ruddy2003.vestigium.ui.escenas.PiezasCirculo.manchaEnPlano
import io.github.ruddy2003.vestigium.ui.escenas.VentanaCirculo.en
import io.github.ruddy2003.vestigium.ui.escenas.VentanaCirculo.hoja
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.vidas.Azar

/**
 * La franja fría **[Diseño propio]**: la rendija proyectada por la luz de fuera ([CirculoArcontes.direccionFria]) sobre la
 * pared de la puerta y el suelo, cada trozo recortado a su plano; en el aire, el haz tenue con su polvo. Con luna, la
 * sombra de la rama la corta. La noche del sello, blanca con borde violeta.
 *
 * En el suelo es luz y no una tabla: capas de borde blando y desigual, más ancha y más tenue hacia el ruedo (ahí cae lo de
 * abajo de la rendija, que es lo más ancho) y rota por lo que pisa: sobre la estera y el pellejo cae corrida hacia la
 * ventana tanto como alzan, así que en su canto sube y baja.
 */
internal object FranjaCirculo {

    fun DrawScope.franjaFria(v: VistaCirculo) {
        val f = franja(v) ?: return
        val suelo = PiezasCirculo.Plano.SUELO
        clipPath(CuartoCirculo.formaDe(PiezasCirculo.Plano.PUERTA)) { franjaEn(f, PiezasCirculo.Plano.PUERTA) }
        // En el suelo, menos lo que tapan la tranca y las sandalias sueltas; y encima de cada suelta, la franja a su alto.
        clipPath(CuartoCirculo.formaDe(suelo)) {
            clipPath(loQueTapa(v, f.d), ClipOp.Difference) { franjaEn(f, suelo) }
            for (s in SandaliasCirculo.suelas(v.m)) if (s.suelta) clipPath(SandaliasCirculo.forma(s)) { franjaEn(f, suelo, SandaliasCirculo.ALTO) }
        }
        haz(v, f)
    }

    /** Lo que tapa la franja en el suelo: la sombra de la tranca (de su pie hacia donde la tumba la luz) y la de las sandalias sueltas. */
    private fun loQueTapa(v: VistaCirculo, d: V3): Path {
        val t0 = CuartoCirculo.TRANCA_PIE; val t1 = CuartoCirculo.TRANCA_ARRIBA
        val arriba = t1 + d * (-t1.y / d.y)
        val lado = V3(-(t1.z - t0.z), 0f, t1.x - t0.x).unidad() * 0.03f
        val camino = Path()
        camino.addPath(poligono(listOf(t0 + lado, t0 - lado, arriba - lado, arriba + lado).map { CamCirculo.p(it) }))
        SandaliasCirculo.sombras(v.m, d, camino)
        return camino
    }

    /**
     * La franja sobre lo que está tendido en el suelo (las esteras, los pellejos), que se pintan después que ella: quien llama
     * ya recortó a su forma. Cae a la altura [alto] de lo que pisa y, con luna, con [cuanto] de su fuerza: la lana clara no
     * puede mandar más que la mancha de plata del suelo.
     */
    fun DrawScope.franjaSobreLoTendido(v: VistaCirculo, alto: Float, cuanto: Float = 1f) {
        val f = franja(v) ?: return
        if (f.cae == CirculoArcontes.Cae.SUELO) franjaEn(f, PiezasCirculo.Plano.SUELO, alto, if (f.plata) cuanto else 1f)
    }

    /** Lo que hace falta para pintar la franja de esta noche (o null si no hay). */
    private class Franja(val d: V3, val color: Color, val k: Float, val rendija: List<V3>, val grieta: Boolean, val plata: Boolean,
        val cae: CirculoArcontes.Cae, val dondeCae: V3, val nitida: Boolean)

    private fun franja(v: VistaCirculo): Franja? {
        if (!CirculoArcontes.hayFranja(v.m) && !CirculoArcontes.grieta(v.m)) return null
        val (color0, k) = VentanaCirculo.colorDeLaRendija(v)
        val fuera = CirculoArcontes.fuera(v.m)
        // A las 19:00 la franja es rosada (el cobre del ocaso, aclarado); en la hora azul, de un azul hondo.
        val color = when {
            CirculoArcontes.grieta(v.m) -> color0
            fuera == CirculoArcontes.Fuera.COBRE -> lerp(color0, Color(0xFFFF7A86), 0.65f)
            fuera == CirculoArcontes.Fuera.AZUL -> lerp(color0, Color(0xFF4A64D0), 0.35f)
            else -> color0
        }
        val (cae, dondeCae) = CirculoArcontes.franja(v.m)
        return Franja(CirculoArcontes.direccionFria(v.m), color, k, VentanaCirculo.huecosAbiertos(false)[0].map { it.copy(z = -0.01f) },
            CirculoArcontes.grieta(v.m), fuera == CirculoArcontes.Fuera.PLATA, cae, dondeCae, directa(v) >= 0.6f)
    }

    /**
     * La franja en un [plano] (sin recortar), a la altura [alto] si es el suelo: la mancha blanda donde cae, la raya y, con
     * luna, en el suelo, **la mancha de plata** (la luna atraviesa el trapo entero: la ventana tendida en el suelo, blanda,
     * que cruza el ruedo) con la sombra de la rama de la higuera dentro.
     */
    private fun DrawScope.franjaEn(f: Franja, plano: PiezasCirculo.Plano, alto: Float = 0f, cuanto: Float = 1f) {
        val d = f.d; val k = f.k * cuanto; val color = f.color
        val enLaPuerta = plano == PiezasCirculo.Plano.PUERTA
        val alPlano = { q: V3 -> q + d * (if (enLaPuerta) -q.x / d.x else (alto - q.y) / d.y) }
        val aqui = enLaPuerta == (f.cae == CirculoArcontes.Cae.PARED)
        if (f.plata && !f.grieta && !enLaPuerta && d.y < -0.05f) lunaEnElSuelo(f, k, listOf(en(0f, 0f), en(1f, 0f), en(1f, 1f), en(0f, 1f)).map(alPlano),
            VentanaCirculo.ramaDeHiguera(-MURO - 0.2f).map(alPlano))
        // La mancha blanda alrededor (la luz del cielo entra ancha). Sin luz directa (el cielo azul después de ponerse el sol),
        // más ancha.
        val ancha = if (f.nitida) 1f else 1.5f
        if (aqui) {
            val (e1, e2) = if (enLaPuerta) V3(0f, 0f, 0.42f) to V3(0f, 0.95f, 0f) else V3(d.x, 0f, d.z).unidad() * 0.8f to V3(-d.z, 0f, d.x).unidad() * 0.38f
            val fuerte = if (f.plata) 0.3f else if (f.nitida) 0.62f else 0.55f
            manchaEnPlano(alPlano(f.dondeCae), e1 * ancha, e2 * ancha, color, (fuerte * k).coerceIn(0f, 1f), 0.5f)
        }
        if (!enLaPuerta && !f.grieta) { rayaEnElSuelo(f, alPlano, k); return }
        val caida = f.rendija.map(alPlano)
        val forma = poligono(caida.map { CamCirculo.p(it) })
        if (f.nitida) {
            val viva = if (f.plata) 0.36f else if (f.grieta) 0.72f else 0.5f
            // El ocaso en la pared: la raya es ancha y rosada (la rendija más la tela de su orilla, que también deja pasar),
            // pintada encima y no sumada (sumada se quemaba a blanco); dentro, lo más vivo.
            if (!f.plata && !f.grieta && enLaPuerta) {
                val cz = caida.map { it.z }.average().toFloat()
                for ((abre, a) in listOf(0.1f to 0.22f, 0.05f to 0.32f)) {
                    val anchaRosa = poligono(caida.map { q -> CamCirculo.p(q + V3(0f, 0f, if (q.z > cz) abre else -abre)) })
                    drawPath(anchaRosa, lerp(color, Color(0xFFFF8890), 0.4f).copy(alpha = (a * k).coerceIn(0f, 1f)))
                }
            }
            drawPath(forma, color.copy(alpha = (0.2f * k).coerceIn(0f, 1f)), style = Stroke(7f), blendMode = BlendMode.Plus)
            drawPath(forma, color.copy(alpha = (viva * k).coerceIn(0f, 1f)), blendMode = BlendMode.Plus)
        } else {
            drawPath(forma, color.copy(alpha = (0.14f * k).coerceIn(0f, 1f)), style = Stroke(6f), blendMode = BlendMode.Plus)
            drawPath(forma, color.copy(alpha = (0.32f * k).coerceIn(0f, 1f)), blendMode = BlendMode.Plus)
        }
        if (f.grieta) drawPath(forma, ColorArcontes.FIGURA_BORDE.copy(alpha = 0.7f), style = Stroke(1.2f))
    }

    /** Las capas de la raya en el suelo: (cuánto se abre cada borde, en metros; alfa). La de dentro, viva; las de fuera, tenues. */
    private val CAPAS = listOf(0.12f to 0.05f, 0.07f to 0.08f, 0.035f to 0.14f, 0.01f to 0.32f)

    /**
     * La raya de la rendija en el suelo, como luz: tramo a tramo (de lo de abajo de la rendija a lo de arriba), los dos bordes
     * en el suelo; cada capa los abre un poco distinto en cada tramo (el borde desigual) y más hacia el ruedo, donde además es
     * más tenue; hacia la puerta, más viva.
     */
    private fun DrawScope.rayaEnElSuelo(f: Franja, alPlano: (V3) -> V3, k: Float) {
        val tramos = 12
        val abajo = f.rendija.minOf { it.y }; val arriba = f.rendija.maxOf { it.y }
        val izq = f.rendija.minOf { it.x }; val z = f.rendija[0].z
        val bordes = (0..tramos).map { i ->
            val y = abajo + (arriba - abajo) * i / tramos
            alPlano(V3(izq, y, z)) to alPlano(V3(derechaDeLaRendija(f.rendija, y), y, z))
        }
        val ruedo = CamCirculo.p((bordes.first().first + bordes.first().second) * 0.5f)
        val puerta = CamCirculo.p((bordes.last().first + bordes.last().second) * 0.5f)
        // Con luna, la raya es solo lo más vivo de la mancha de plata (no un blanco que deslumbra).
        val fuerza = (if (f.plata) 0.45f else 0.9f) * k
        val az = Azar(6161L)
        for ((abre, alfa) in CAPAS) {
            val lado1 = ArrayList<V3>(); val lado2 = ArrayList<V3>()
            for ((i, b) in bordes.withIndex()) {
                val (l, r) = b
                val n = (l - r).let { V3(it.x, 0f, it.z) }.unidad()
                val mas = abre * (1f + 1.3f * (1f - i / tramos.toFloat()))
                lado1.add(l + n * (mas * az.entre(0.35f, 1.65f))); lado2.add(r - n * (mas * az.entre(0.35f, 1.65f)))
            }
            val forma = TrazoArcontes.suave((lado1 + lado2.reversed()).map { CamCirculo.p(it) }, cerrar = true, tension = 0.4f)
            drawPath(forma, Brush.linearGradient(0f to f.color.copy(alpha = (alfa * fuerza * 0.7f).coerceIn(0f, 1f)), 0.5f to f.color.copy(alpha = (alfa * fuerza).coerceIn(0f, 1f)),
                1f to f.color.copy(alpha = (alfa * fuerza * 0.85f).coerceIn(0f, 1f)), start = ruedo, end = puerta), blendMode = BlendMode.Plus)
        }
    }

    /** El borde derecho de la rendija (el del trapo) a la altura [y]: la rendija es de un dedo arriba y de un palmo abajo. */
    private fun derechaDeLaRendija(rendija: List<V3>, y: Float): Float {
        val borde = rendija.subList(1, rendija.size - 1)
        for (i in 1 until borde.size) {
            val a = borde[i - 1]; val b = borde[i]
            if (y >= b.y) return a.x + (b.x - a.x) * ((a.y - y) / (a.y - b.y).coerceAtLeast(0.001f)).coerceIn(0f, 1f)
        }
        return borde.last().x
    }

    /** La luna por el trapo, en el suelo: la ventana tendida, plata blanda de borde ancho, y dentro la sombra de la rama con sus hojas. */
    private fun DrawScope.lunaEnElSuelo(f: Franja, k: Float, ventana: List<V3>, rama: List<V3>) {
        val forma = poligono(ventana.map { CamCirculo.p(it) })
        val plata = lerp(f.color, Color(0xFF9CB0F0), 0.5f)
        // El borde, muy ancho y blando (la luna atraviesa la tela: no hay filo); dentro, un velo de plata, no un blanco.
        for ((ancho, alfa) in listOf(22f to 0.05f, 14f to 0.06f, 7f to 0.08f)) drawPath(forma, plata.copy(alpha = (alfa * k).coerceIn(0f, 1f)), style = Stroke(ancho, join = StrokeJoin.Round), blendMode = BlendMode.Plus)
        drawPath(forma, plata.copy(alpha = (0.4f * k).coerceIn(0f, 1f)), blendMode = BlendMode.Plus)
        clipPath(forma) {
            val sombra = Color(0xFF242036).copy(alpha = 0.58f)
            val trazo = rama.map { CamCirculo.p(it) }
            val kk = CamCirculo.k(rama[1])
            drawPath(TrazoArcontes.suave(trazo), sombra, style = Stroke(0.035f * kk, cap = StrokeCap.Round))
            val az = Azar(8282L)
            for (i in 0 until 6) {
                val q = trazo[0] + (trazo[3] - trazo[0]) * ((i + 0.5f) / 6f) + Offset(az.entre(-3f, 3f), az.entre(-3f, 3f))
                hoja(q, 0.08f * kk, az.entre(-0.8f, 0.8f), sombra)
            }
        }
    }

    /** Cuánto de directa es la luz de fuera: el sol bajo, la luna, la grieta; el cielo azul, apenas. */
    private fun directa(v: VistaCirculo): Float = when (CirculoArcontes.fuera(v.m)) {
        CirculoArcontes.Fuera.COBRE -> 1f
        CirculoArcontes.Fuera.PLATA -> 0.6f
        else -> if (CirculoArcontes.grieta(v.m)) 0.8f else 0.25f
    }

    /** El haz en el aire: de la rendija a donde cae, muy tenue, con motas de polvo que brillan. */
    private fun DrawScope.haz(v: VistaCirculo, f: Franja) {
        val a = CamCirculo.p(CuartoCirculo.RENDIJA_CENTRO); val b = CamCirculo.p(f.dondeCae)
        val directa = directa(v); val color = f.color; val k = f.k
        val ancho = 3f; val dir = b - a; val l = dir.getDistance().coerceAtLeast(1f); val n = Offset(-dir.y / l, dir.x / l)
        val forma = poligono(listOf(a + n * ancho * 0.5f, b + n * ancho * 2.6f, b - n * ancho * 2.6f, a - n * ancho * 0.5f))
        drawPath(forma, Brush.linearGradient(0f to color.copy(alpha = (0.14f * k * directa).coerceIn(0f, 1f)), 1f to color.copy(alpha = (0.02f * k * directa).coerceIn(0f, 1f)), start = a, end = b), blendMode = BlendMode.Plus)
        val az = Azar(9191L)
        repeat(16) {
            val t = az.real(); val q = a + dir * t + n * az.entre(-2f, 2f) * (1f + t)
            drawCircle(color.copy(alpha = (0.45f * k * directa * (1f - 0.6f * t)).coerceIn(0f, 1f)), az.entre(0.3f, 0.6f), q, blendMode = BlendMode.Plus)
        }
        if (f.cae == CirculoArcontes.Cae.SUELO) mancha(b, 10f, 3f, color, (0.08f * k).coerceIn(0f, 1f))
    }
}
