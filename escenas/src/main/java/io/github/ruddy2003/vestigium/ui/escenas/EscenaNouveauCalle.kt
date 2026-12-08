package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.ACERA
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.BORDILLO
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.CRUCE_Z0
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.CRUCE_Z1
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.ENFRENTE
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.FACHADA
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.FONDO_Z
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.H
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.LINDE
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.N_ARRIBA
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.N_ENFRENTE
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.N_FRENTE
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.N_TALLER
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.VALLA_Z
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.p
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.trazo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ALTO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Foco
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.capaSombra
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.charcoDeLuz
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.haloDeBruma
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.reflejoMojado
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.sombra
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.Semilla
import kotlin.math.cos
import kotlin.math.sin

/**
 * El suelo de la calle: el empedrado (toda la mitad de abajo) con sus hiladas que fugan, las aceras de losas con su
 * bordillo, la cerca baja del solar y **el charco de la esquina**, el claro del cuadro (hasta el 19 jul 2029); encima, la
 * capa de las sombras que tumba la hora, las luces de la noche en el suelo y el tiempo.
 */
internal object CalleNouveau {
    private val C = ColorNouveau

    /** El charco: centro (x, z) en el mundo y sus dos radios, en metros. */
    val CHARCO = Offset(3.45f, 7.7f)
    private const val CHARCO_RX = 1.55f
    private const val CHARCO_RZ = 1.25f

    // ---------------------------------------------------------------- El suelo

    fun DrawScope.suelo(v: MiradaNouveau) {
        val l = v.l; val w = v.mojado
        // El empedrado: claro y frío al fondo, lo más claro en el cruce, hondo y cálido delante; mojado, negro y con el
        // cielo encima.
        val seco = v.cara(C.ADOQUIN, N_ARRIBA, 0f)
        val lejano = v.cara(C.ADOQUIN, N_ARRIBA, 0.6f)
        val claro = lerp(seco, l.tono(C.LOSA), 0.35f)
        val delante = lerp(seco, l.tono(lerp(C.INTERIOR, C.ADOQUIN, 0.4f)), 0.55f)
        fun moja(c: Color, cielo: Color, k: Float) = lerp(lerp(c, l.tono(C.MOJADO), 0.7f * w), cielo, 0.3f * w * k)
        drawRect(Brush.verticalGradient(0f to moja(lejano, l.bajo, 1f), 0.1f to moja(lerp(lejano, claro, 0.6f), l.bajo, 0.8f), 0.32f to moja(claro, l.medio, 0.5f),
            0.62f to moja(lerp(seco, delante, 0.45f), l.medio, 0.3f), 1f to moja(delante, l.alto, 0.1f), startY = H, endY = ALTO), Offset(0f, H - 0.5f), Size(ANCHO, ALTO - H + 0.5f))
        // El empedrado no es parejo: manchas grandes de desgaste y de humedad, sin borde.
        val az = Azar(Semilla.de("nouveau", "desgaste"))
        repeat(7) {
            val q = p(az.entre(1.5f, 9f), 0f, az.entre(5f, 14f)); val kk = CamaraNouveau.k(4f, 9f)
            val c = if (az.real() < 0.5f) lerp(seco, C.NOCHE, 0.25f) else lerp(seco, l.tono(C.LOSA), 0.5f)
            mancha(q, az.entre(1.5f, 3f) * kk, az.entre(0.3f, 0.6f) * kk, c, 0.35f)
        }
        hiladas(v)
        adoquines(v)
        aceras(v)
        cerca(v)
        if (v.metro == EscenaNouveau.Metro.NADA || v.metro == EscenaNouveau.Metro.OBRAS_LEJOS) charco(v)
        caminoDeOro(v)
    }

    /** Las hiladas de adoquines: arcos de lado a lado de la calzada, con su comba, juntos delante y nada lejos. */
    private fun DrawScope.hiladas(v: MiradaNouveau) {
        val junta = lerp(v.cara(C.ADOQUIN, N_ARRIBA), C.NOCHE, 0.35f)
        var z = 2.6f
        while (z < 26f) {
            val alfa = (0.32f * (1f - (z - 2.6f) / 23f)) * (1f - 0.5f * v.mojado)
            val trazo = Path()
            for (i in 0..8) {
                val x = BORDILLO + (ENFRENTE + 6f - BORDILLO) * i / 8f
                val u = ((x - 3.95f) / 3.05f).coerceIn(-1.2f, 1.2f)
                val q = p(x, 0.09f * (1f - u * u).coerceAtLeast(0f), z + 0.25f * u * u)
                if (i == 0) trazo.moveTo(q.x, q.y) else trazo.lineTo(q.x, q.y)
            }
            drawPath(trazo, junta.nv(alfa), style = Stroke(0.7f))
            z += 0.55f + 0.06f * z
        }
    }

    /**
     * Los adoquines de cerca, como toques de pincel: cada uno un abombado algo más claro o más oscuro que el de al lado,
     * con la luz del cielo en el lomo (mucha si está mojado). Se deshacen con la distancia en las hiladas.
     */
    private fun DrawScope.adoquines(v: MiradaNouveau) {
        val az = Azar(Semilla.de("nouveau", "adoquines"))
        val base = v.cara(C.ADOQUIN, N_ARRIBA)
        val claro = lerp(base, v.l.tono(lerp(C.LOSA, Color.White, 0.25f)), 0.5f)
        val oscuro = lerp(base, C.NOCHE, 0.35f)
        val lomo = lerp(v.l.bajo, Color.White, 0.3f)
        val brillo = (0.18f + 0.5f * v.mojado) * (1f - 0.6f * v.noche)
        var z = 2.2f; var fila = 0
        while (z < 12f) {
            val dz = 0.16f
            val zc = CamaraNouveau.hondo(3f, z); val alto = CamaraNouveau.F * CamaraNouveau.OJO * dz / (zc * zc)
            if (alto < 1.1f) break
            val cruce = z > CRUCE_Z0 - 0.3f && z < CRUCE_Z1 + 0.2f
            var x = BORDILLO + 0.04f + if (fila % 2 == 0) 0f else 0.11f
            val tope = if (cruce) 26f else ENFRENTE - 0.04f
            val fuerza = ((alto - 1.1f) / 4f).coerceIn(0f, 1f)
            while (x < tope) {
                val q = p(x + 0.1f, 0f, z + dz / 2f)
                if (q.x > ANCHO + 6f) break
                val kk = CamaraNouveau.k(x, z); val ancho = 0.2f * kk
                val j = az.entre(-1f, 1f)
                val c = if (j > 0f) claro.nv(0.42f * j * fuerza) else oscuro.nv(0.45f * -j * fuerza)
                drawRoundRect(c, Offset(q.x - ancho * 0.45f, q.y - alto * 0.42f), Size(ancho * 0.9f, alto * 0.84f), androidx.compose.ui.geometry.CornerRadius(alto * 0.35f))
                if (az.real() < 0.5f) drawLine(lomo.nv(brillo * fuerza), Offset(q.x - ancho * 0.28f, q.y - alto * 0.3f), Offset(q.x + ancho * 0.2f, q.y - alto * 0.3f), (alto * 0.18f).coerceAtLeast(0.5f), StrokeCap.Round)
                x += 0.22f
            }
            z += dz + 0.012f * z; fila++
        }
    }

    /** Las aceras: la del taller (de losas, con su bordillo de granito) y las de enfrente, al pie de la valla y del solar. */
    private fun DrawScope.aceras(v: MiradaNouveau) {
        val a = ACERA
        val losa = v.cara(C.LOSA, N_ARRIBA)
        val nuestra = trazo(V3(FACHADA, a, 1.5f), V3(BORDILLO, a, 1.5f), V3(BORDILLO, a, FONDO_Z), V3(FACHADA, a, FONDO_Z))
        drawPath(nuestra, Brush.verticalGradient(0f to v.cara(C.LOSA, N_ARRIBA, 0.6f), 0.2f to losa, 1f to lerp(losa, l(v, C.INTERIOR), 0.3f), startY = H, endY = ALTO))
        // Las juntas de las losas, pocas: tres hilos a lo largo y las de través, cerca.
        val junta = lerp(losa, C.NOCHE, 0.3f).nv(0.4f)
        var z = 2f
        while (z < 14f) { drawLine(junta, p(FACHADA, a, z), p(BORDILLO, a, z), 0.6f); z += 1.1f + 0.08f * z }
        // El bordillo (su cara no se ve desde esta acera): el filo de arriba, claro, y al pie el arroyo, más oscuro y con agua
        // si ha llovido.
        val arroyo = lerp(lerp(v.cara(C.ADOQUIN, N_ARRIBA), C.NOCHE, 0.3f), v.l.tono(C.MOJADO), 0.4f + 0.4f * v.mojado)
        drawPath(trazo(V3(BORDILLO, 0f, 1.5f), V3(BORDILLO + 0.3f, 0f, 1.5f), V3(BORDILLO + 0.3f, 0f, FONDO_Z), V3(BORDILLO, 0f, FONDO_Z)), arroyo.nv(0.55f))
        if (v.mojado > 0.2f) drawLine(lerp(v.l.bajo, Color.White, 0.2f).nv(0.35f * v.mojado * (1f - 0.5f * v.noche)), p(BORDILLO + 0.12f, 0f, 1.5f), p(BORDILLO + 0.12f, 0f, FONDO_Z), 0.7f)
        drawLine(v.cara(lerp(C.PIEDRA, Color.White, 0.2f), N_ARRIBA).nv(0.4f), p(BORDILLO, a, 1.5f), p(BORDILLO, a, FONDO_Z), 0.8f)
        // Enfrente: la acera de la calle que cruza, al pie de la valla, y la de la calle, al pie del solar.
        val x1 = 26f
        val enfrente = poligono(listOf(p(ENFRENTE, a, CRUCE_Z1), p(x1, a, CRUCE_Z1), p(x1, a, VALLA_Z), p(LINDE, a, VALLA_Z), p(LINDE, a, FONDO_Z), p(ENFRENTE, a, FONDO_Z)))
        drawPath(enfrente, v.cara(C.LOSA, N_ARRIBA, 0.3f))
        drawPath(trazo(V3(ENFRENTE, 0f, CRUCE_Z1), V3(x1, 0f, CRUCE_Z1), V3(x1, a, CRUCE_Z1), V3(ENFRENTE, a, CRUCE_Z1)), v.cara(C.PIEDRA, N_FRENTE, 0.3f))
        drawPath(trazo(V3(ENFRENTE, 0f, CRUCE_Z1), V3(ENFRENTE, 0f, FONDO_Z), V3(ENFRENTE, a, FONDO_Z), V3(ENFRENTE, a, CRUCE_Z1)), v.cara(C.PIEDRA, N_ENFRENTE, 0.4f))
    }

    private fun l(v: MiradaNouveau, c: Color) = v.l.tono(c)

    /** La cerca vieja del solar, a lo largo de la calle: tablones grises, bajos, que dejan ver el fondo por encima. */
    private fun DrawScope.cerca(v: MiradaNouveau) {
        val alto = 2.1f
        val forma = trazo(V3(LINDE, 0f, VALLA_Z), V3(LINDE, 0f, FONDO_Z - 4f), V3(LINDE, alto, FONDO_Z - 4f), V3(LINDE, alto, VALLA_Z))
        drawPath(forma, Brush.horizontalGradient(0f to v.cara(C.TABLA_VIEJA, N_ENFRENTE, 0.55f), 1f to v.cara(C.TABLA_VIEJA, N_ENFRENTE, 0.2f), startX = 150f, endX = 268f))
        drawLine(v.cara(lerp(C.TABLA_VIEJA, Color.White, 0.25f), N_ARRIBA, 0.3f), p(LINDE, alto, VALLA_Z), p(LINDE, alto, FONDO_Z - 4f), 0.8f)
    }

    // ---------------------------------------------------------------- El charco

    /**
     * La forma del charco en el lienzo: un óvalo torcido con un lóbulo hacia la esquina, siempre el mismo; [escala] lo
     * agranda (para la orilla mojada).
     */
    fun formaDelCharco(escala: Float = 1f): Path {
        val az = Azar(Semilla.de("nouveau", "charco"))
        val radios = List(14) { az.entre(0.72f, 1.1f) }
        return poligono(List(48) { i ->
            val a = i / 48f * 2f * Math.PI.toFloat()
            val f = i / 48f * 14f; val i0 = f.toInt() % 14; val t = f - f.toInt()
            val lobulo = 0.42f * kotlin.math.exp(-((a - 3.6f) * (a - 3.6f)) / 0.2f) - 0.22f * kotlin.math.exp(-((a - 1.9f) * (a - 1.9f)) / 0.12f)
            val r = (radios[i0] * (1f - t) + radios[(i0 + 1) % 14] * t + lobulo + 0.07f * sin(7f * a + 1f) + 0.035f * sin(17f * a)) * escala
            p(CHARCO.x + CHARCO_RX * r * cos(a) + 0.3f * sin(2f * a), 0f, CHARCO.y + CHARCO_RZ * r * sin(a))
        })
    }

    /**
     * El charco de la esquina, «donde siempre hay un charco»: el agua con profundidad. Copia, de lejos a cerca, las casas
     * del fondo (oscuras), el cielo bajo y el alto (más hondo que el de arriba), y por la derecha el papel de la valla; el
     * borde mojado, más oscuro. A la tarde, el oro del sol bajo; de noche, los faroles.
     */
    private fun DrawScope.charco(v: MiradaNouveau) {
        val l = v.l; val forma = formaDelCharco()
        val y0 = p(CHARCO.x, 0f, CHARCO.y + CHARCO_RZ * 1.15f).y; val y1 = p(CHARCO.x, 0f, CHARCO.y - CHARCO_RZ * 1.15f).y
        // La orilla: el adoquín mojado alrededor, más oscuro, sin raya.
        val humedo = lerp(v.cara(C.ADOQUIN, N_ARRIBA), C.MOJADO, 0.6f)
        drawPath(formaDelCharco(1.32f), humedo.nv(0.28f))
        drawPath(formaDelCharco(1.14f), humedo.nv(0.4f))
        val casas = lerp(lerp(v.cara(C.PIEDRA, N_FRENTE, 0.5f), C.PIZARRA, 0.45f), C.NOCHE, 0.15f)
        val hondo = lerp(l.alto, C.NOCHE, 0.3f + 0.2f * v.noche)
        if (v.nieve > 0.5f) {
            // Helado: un hielo mate, gris azulado, con la nieve en la orilla.
            drawPath(forma, lerp(l.tono(C.NIEVE), l.medio, 0.45f).nv(0.9f))
            drawPath(forma, l.tono(C.NIEVE).nv(0.7f), style = Stroke(1.6f))
            return
        }
        clipPath(forma) {
            drawRect(Brush.verticalGradient(0f to casas, 0.22f to lerp(casas, l.bajo, 0.6f), 0.4f to lerp(l.bajo, Color.White, 0.12f), 0.7f to l.medio, 1f to hondo, startY = y0, endY = y1), Offset(150f, y0 - 2f), Size(170f, y1 - y0 + 4f))
            // El papel de la valla, roto en el agua.
            val az = Azar(Semilla.de("nouveau", "reflejo valla"))
            val tintas = listOf(C.ROJO, C.ORO, C.PRUSIA, C.SALVIA, C.IRIS, C.PAPEL)
            var x = 262f
            while (x < 300f) { val wx = az.entre(3f, 7f); drawRect(l.tono(tintas[az.entero(tintas.size)]).nv(0.45f), Offset(x, y0), Size(wx, (y1 - y0) * az.entre(0.4f, 0.9f))); x += wx + 1f }
            // Las fachadas del fondo, del revés: el borde de allá, oscuro, roto por las ventanas y las chimeneas.
            val rev = Azar(Semilla.de("nouveau", "reves"))
            var xr = 170f
            while (xr < 300f) { val wr = rev.entre(1.2f, 2.6f); drawRect(lerp(casas, C.NOCHE, 0.25f).nv(0.55f), Offset(xr, y0), Size(wr, (y1 - y0) * rev.entre(0.12f, 0.3f))); xr += wr + rev.entre(2f, 6f) }
            // Los lomos de algunos adoquines que asoman del agua.
            val isla = Azar(Semilla.de("nouveau", "islas"))
            val piedra = lerp(v.cara(C.ADOQUIN, N_ARRIBA), C.MOJADO, 0.35f)
            repeat(7) {
                val q = p(CHARCO.x + isla.entre(-1.3f, 1.3f) * CHARCO_RX * 0.8f, 0f, CHARCO.y + isla.entre(-0.8f, 0.8f) * CHARCO_RZ)
                val kk = CamaraNouveau.k(CHARCO.x, CHARCO.y); val w = isla.entre(0.12f, 0.22f) * kk
                drawOval(piedra.nv(0.8f), Offset(q.x - w / 2f, q.y - w * 0.12f), Size(w, w * 0.28f))
            }
            // El brillo del cielo en el borde de allá.
            drawRect(Brush.verticalGradient(0f to lerp(l.bajo, Color.White, 0.35f).nv(0.55f * v.dia), 1f to Color.Transparent, startY = y0, endY = y0 + 5f), Offset(150f, y0), Size(170f, 5f))
            if (v.clima == Clima.LLUVIA || v.clima == Clima.TORMENTA) {
                val r = Azar(v.m.semilla("anillos"))
                repeat(14) { val c = Offset(r.entre(172f, 290f), r.entre(y0 + 2f, y1 - 2f)); val rr = r.entre(1.5f, 4f); drawOval(lerp(l.bajo, Color.White, 0.3f).nv(0.4f), Offset(c.x - rr, c.y - rr * 0.3f), Size(2f * rr, 0.6f * rr), style = Stroke(0.5f)) }
            }
        }
    }

    /**
     * La tarde: el sol bajo al final de la calle vuelve el empedrado **un camino de luz**, un abanico de brillos bajo el
     * sol que se abre hacia quien mira; más si está mojado.
     */
    private fun DrawScope.caminoDeOro(v: MiradaNouveau) {
        val k = v.contraluz * (0.75f + 0.25f * v.mojado) * (1f - v.l.nublado)
        if (k <= 0.02f) return
        val x = v.l.solX * ANCHO
        val oro = lerp(v.l.solColor, Color(0xFFFFE2A0), 0.4f)
        // El resplandor en el suelo bajo el sol, sin bordes: ancho al pie de las casas, que se abre y se apaga hacia acá.
        mancha(Offset(x, H + 6f), 110f, 16f, oro, 0.5f * k)
        mancha(Offset(x - 8f, H + 40f), 70f, 36f, oro, 0.22f * k)
        // Los brillos en el lomo de los adoquines: más juntos bajo el sol, más sueltos a los lados.
        val az = Azar(Semilla.de("nouveau", "brillos"))
        repeat(260) {
            val f = az.real() * az.real(); val y = H + 3f + (ALTO - H - 3f) * f
            val abre = 4f + 70f * f
            val dx = (az.real() + az.real() + az.real() - 1.5f) * abre
            val cerca = 1f - kotlin.math.abs(dx) / (abre * 1.6f)
            val ancho = 0.8f + 6f * f
            drawLine(oro.nv(0.55f * k * cerca * (1f - 0.7f * f)), Offset(x + dx - ancho / 2f, y), Offset(x + dx + ancho / 2f, y), 0.6f + 0.8f * f, StrokeCap.Round, blendMode = BlendMode.Screen)
        }
    }

    // ---------------------------------------------------------------- Las sombras de la hora

    /**
     * Una sola capa de sombras en el suelo: la de la casa del taller y las de su acera (a mediodía, corta, sobre la acera;
     * por la tarde, a lo largo de la calle), la de la valla y la del farol (por la mañana, largas hacia la izquierda), la de
     * los árboles y la de la entrada del metro.
     */
    fun DrawScope.sombras(v: MiradaNouveau) {
        val s = v.sol
        if (s.fuerza <= 0.02f || s.dir.y <= 0.03f) return
        capaSombra(v.r, 0.85f * (1f - 0.4f * v.mojado)) { c ->
            // La casa del taller y las de su acera: si el sol está de su otro lado.
            if (s.dir.x * CamaraNouveau.N_TALLER.x + s.dir.z * CamaraNouveau.N_TALLER.z < 0f) {
                val tope = 3.5f + 30f * (1f - s.dir.y).coerceIn(0f, 1f) * (1f - s.dir.y)
                val pies = ArrayList<Offset>(); val puntas = ArrayList<Offset>()
                var z = 1.5f
                while (z <= FONDO_Z) {
                    val alto = if (z < 24f) 20f else 18.5f
                    pies += p(FACHADA, 0f, z)
                    puntas += CamaraNouveau.pOjo(s.cae(CamaraNouveau.ojo(FACHADA, alto, z), 0f, tope))
                    z += if (z < 20f) 1.5f else 6f
                }
                sombra(poligono(pies + puntas.reversed()), c)
            }
            // Lo de enfrente, recortado a su suelo: lo que cae detrás de la cerca o de la valla no se ve.
            val delante = poligono(listOf(Offset(-50f, H - 1f), p(LINDE, ACERA, FONDO_Z - 4f), p(LINDE, ACERA, VALLA_Z), p(CamaraNouveau.VALLA_X1 + 6f, ACERA, VALLA_Z),
                Offset(ANCHO + 50f, p(CamaraNouveau.VALLA_X1 + 6f, ACERA, VALLA_Z).y), Offset(ANCHO + 50f, ALTO + 50f), Offset(-50f, ALTO + 50f)))
            clipPath(delante) { enfrente(v, c) }
        }
    }

    /** Las sombras de lo de enfrente: la valla, el farol, los árboles y la entrada del metro. */
    private fun DrawScope.enfrente(v: MiradaNouveau, c: Color) {
        val s = v.sol
        // La valla: su canto de arriba, tumbado.
        val tv = 6f + 24f * (1f - s.dir.y)
        val va = CamaraNouveau.ojo(LINDE, CamaraNouveau.VALLA_ALTO, VALLA_Z); val vb = CamaraNouveau.ojo(CamaraNouveau.VALLA_X1, CamaraNouveau.VALLA_ALTO, VALLA_Z)
        sombra(poligono(listOf(p(LINDE, ACERA, VALLA_Z), p(CamaraNouveau.VALLA_X1, ACERA, VALLA_Z), CamaraNouveau.pOjo(s.cae(vb, ACERA, tv)), CamaraNouveau.pOjo(s.cae(va, ACERA, tv)))), c)
        // El farol, los árboles: un palo y una copa.
        palo(v, VallaNouveau.FAROL.x, VallaNouveau.FAROL.y, 3.9f, 0.16f, c)
        for (a in FondoNouveau.ARBOLES) {
            palo(v, a.x, a.y, 3.3f, 0.26f, c)
            if (v.hojas > 0.05f && !s.luna) {
                // La copa: un óvalo tendido en el suelo, de lo que tumba su pie a lo que tumba su cima, con su escorzo.
                val q0 = s.cae(CamaraNouveau.ojo(a.x, 3.7f, a.y), ACERA, 16f); val q1 = s.cae(CamaraNouveau.ojo(a.x, 7.2f, a.y), ACERA, 22f)
                val ux = (q1.x - q0.x) / 2f; val uz = (q1.z - q0.z) / 2f; val lu = kotlin.math.hypot(ux, uz)
                val radio = 1.6f * (0.7f + 0.3f * v.hojas)
                val dx = if (lu > 1e-3f) ux / lu else 1f; val dz = if (lu > 1e-3f) uz / lu else 0f
                val largo = maxOf(lu + radio * 0.4f, radio)
                val mx = (q0.x + q1.x) / 2f; val mz = (q0.z + q1.z) / 2f
                sombra(poligono(List(20) { j ->
                    val th = j / 20f * 6.2832f; val a1 = cos(th) * largo; val b1 = sin(th) * radio
                    CamaraNouveau.pOjo(V3(mx + dx * a1 - dz * b1, ACERA, mz + dz * a1 + dx * b1))
                }), c.nv(0.4f + 0.4f * v.hojas))
            }
        }
        with(MetroNouveau) { sombraDelMetro(v, c) }
    }

    /** La sombra de un palo de pie en (x, z), de [alto] m y [grueso] m. */
    fun DrawScope.palo(v: MiradaNouveau, x: Float, z: Float, alto: Float, grueso: Float, c: Color) {
        val pie = p(x, ACERA, z); val punta = CamaraNouveau.pOjo(v.sol.cae(CamaraNouveau.ojo(x, alto, z), ACERA, 14f))
        drawLine(c, pie, punta, (grueso * CamaraNouveau.k(x, z)).coerceAtLeast(0.8f), StrokeCap.Round)
    }

    // ---------------------------------------------------------------- La noche y el tiempo

    /** Los faroles de la calle, hacia el fondo: (x, z). Se encienden «uno a uno» al oscurecer. */
    private val FAROLES = listOf(Offset(0.55f, 24f), Offset(7.4f, 33f), Offset(0.55f, 46f), Offset(7.4f, 58f), Offset(0.55f, 72f))
    /** El café de la acera del taller, calle abajo: su escaparate verde. */
    private val CAFE = Offset(FACHADA, 38f)

    /**
     * De noche: los charcos de luz del farol de la valla, de los faroles de la calle y del café (el único verde de luz), y,
     * con el suelo mojado, sus reflejos largos. Con niebla, cada farol es una flor de luz borrosa.
     */
    fun DrawScope.luces(v: MiradaNouveau) {
        val g = v.gas; if (g <= 0.02f) return
        val az = Azar(Semilla.de("nouveau", "reflejos"))
        val niebla = v.niebla
        for ((i, f) in FAROLES.withIndex()) {
            val enciende = (g * 5f - i * 0.6f).coerceIn(0f, 1f)
            if (enciende <= 0f) continue
            val cabeza = p(f.x, 3.6f, f.y); val pie = p(f.x, 0f, f.y); val k = CamaraNouveau.k(f.x, f.y)
            val foco = Foco(cabeza, C.GAS, 0.9f * enciende, 6f * k)
            charcoDeLuz(foco, pie, 3.2f * k, 1.1f * k, l(v, C.ADOQUIN), 0.8f)
            drawCircle(C.GAS.nv(enciende), (0.22f * k).coerceAtLeast(0.7f), cabeza)
            haloDeBruma(cabeza, (0.9f + 2.5f * niebla) * k, (0.9f + 2.5f * niebla) * k, C.GAS, enciende * (0.6f + 0.8f * niebla))
            if (v.mojado > 0.1f) reflejoMojado(pie, (H + 40f - pie.y).coerceAtLeast(6f), 1.4f * k, C.GAS, 0.5f * v.mojado * enciende, az)
        }
        val cafe = p(CAFE.x + 0.4f, 1.2f, CAFE.y); val kc = CamaraNouveau.k(CAFE.x, CAFE.y)
        mancha(cafe, 2.4f * kc, 1.4f * kc, C.CAFE, 0.6f * g)
        mancha(p(CAFE.x + 2.5f, 0f, CAFE.y), 3.4f * kc, 0.9f * kc, C.CAFE, 0.35f * g * (0.6f + 0.6f * v.mojado))
        if (v.mojado > 0.1f) reflejoMojado(p(CAFE.x + 1.5f, 0f, CAFE.y), 12f, 2f * kc, C.CAFE, 0.45f * v.mojado * g, az)
        with(VallaNouveau) { luzDelFarol(v) }
        with(MetroNouveau) { lucesDelMetro(v) }
    }

    /**
     * El tiempo en grande: la lluvia pone un velo sobre el fondo; la niebla «se traga los faroles a veinte pasos» y deja
     * la calle sin final, por capas (lo lejano, casi borrado; lo del cruce, a medias; lo de delante, apenas); la nieve se
     * queda en las aceras y en los bordillos y se vuelve barro en la calle.
     */
    fun DrawScope.tiempo(v: MiradaNouveau) {
        val l = v.l
        when (v.clima) {
            Clima.LLUVIA, Clima.TORMENTA -> {
                val velo = lerp(l.bruma, l.medio, 0.4f)
                drawRect(Brush.verticalGradient(0f to velo.nv(0.08f), 0.55f to velo.nv(0.4f), 0.75f to velo.nv(0.2f), 1f to Color.Transparent, startY = 0f, endY = H + 50f), Offset(100f, 0f), Size(ANCHO - 100f, H + 50f))
            }
            Clima.NIEBLA -> {
                val b = l.bruma
                drawRect(Brush.verticalGradient(0f to b.nv(0.35f), 0.55f to b.nv(0.75f), 0.8f to b.nv(0.5f), 1f to b.nv(0.12f), startY = 20f, endY = 230f), Offset(0f, 20f), Size(ANCHO, 210f))
                drawRect(Brush.horizontalGradient(0f to Color.Transparent, 0.3f to b.nv(0.25f), 1f to b.nv(0.15f), startX = 60f, endX = ANCHO), Offset(60f, 100f), Size(ANCHO - 60f, 110f))
                val az = Azar(v.m.semilla("bancos"))
                repeat(6) { mancha(Offset(az.entre(80f, ANCHO), az.entre(H - 20f, H + 50f)), az.entre(70f, 150f), az.entre(8f, 16f), lerp(b, Color.White, 0.2f), 0.4f) }
            }
            Clima.NIEVE -> {
                drawRect(Brush.verticalGradient(0f to Color.Transparent, 0.7f to l.tono(C.NIEVE).nv(0.22f), 1f to Color.Transparent, startY = 0f, endY = H + 40f), Offset(96f, 0f), Size(ANCHO - 96f, H + 40f))
                val nieve = l.tono(C.NIEVE)
                // Las aceras blancas y los bordillos; la calle, barro con dos huellas de rueda.
                drawPath(trazo(V3(FACHADA, ACERA, 1.5f), V3(BORDILLO, ACERA, 1.5f), V3(BORDILLO, ACERA, FONDO_Z), V3(FACHADA, ACERA, FONDO_Z)), nieve.nv(0.75f))
                drawPath(poligono(listOf(p(ENFRENTE, ACERA, CRUCE_Z1), p(26f, ACERA, CRUCE_Z1), p(26f, ACERA, VALLA_Z), p(LINDE, ACERA, VALLA_Z), p(LINDE, ACERA, FONDO_Z), p(ENFRENTE, ACERA, FONDO_Z))), nieve.nv(0.8f))
                drawLine(nieve.nv(0.6f), p(BORDILLO + 0.3f, 0f, 1.5f), p(BORDILLO + 0.3f, 0f, FONDO_Z), 2.2f)
                drawLine(nieve.nv(0.6f), p(ENFRENTE - 0.3f, 0f, CRUCE_Z1 + 0.3f), p(ENFRENTE - 0.3f, 0f, FONDO_Z), 2.2f)
                for (x in listOf(2.6f, 4.4f)) drawLine(l.tono(C.BARRO).nv(0.4f), p(x, 0f, 2f), p(x, 0f, FONDO_Z), 2.6f)
            }
            Clima.DESPEJADO, Clima.NUBES, Clima.VIENTO, Clima.POLVO, Clima.SIN_CLIMA -> Unit
        }
    }
}
