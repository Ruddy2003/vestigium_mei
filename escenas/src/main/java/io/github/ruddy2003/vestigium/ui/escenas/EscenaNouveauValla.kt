package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.ACERA
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.N_ARRIBA
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.N_DER
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.N_FRENTE
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.VALLA_ALTO
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.VALLA_X0
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.VALLA_X1
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.VALLA_Z
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.p
import io.github.ruddy2003.vestigium.ui.escenas.CamaraNouveau.trazo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Foco
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.charcoDeLuz
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.haloDeBruma
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.reflejoMojado
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Clima
import io.github.ruddy2003.vestigium.vidas.Semilla
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * La valla de carteles del solar, al otro lado de la esquina, **de cara**: tablones con **los carteles pegados**, cuatro
 * grandes y dos chicos, cada uno un bloque de dos o tres tintas planas con su motivo (a la manera del cartel de 1900, sin
 * copiar ninguno y sin figuras: un velero en su marco de tallos, una bicicleta, una taza humeante, un iris; una botella,
 * un teatro), y entre ellos tabla y papel viejo roto. **Por fechas** (arco `carteles`): con los años se pegan más, en los
 * huecos y encima de los de antes; en la Exposición, **llena y a capas**, con el cartel de la Exposición (un globo de oro)
 * y, desde `su_cartel`, el del pabellón. Los días de cartel nuevo (`medee`, `hamlet`), uno **alto y estrecho «como una
 * puerta»**, de dibujo propio, con el cubo de engrudo y la escalera de mano al pie. A su izquierda, en la esquina de su
 * acera, **el farol de gas**, que de noche los alumbra. Es el bloque de color del cuadro.
 */
internal object VallaNouveau {
    private val C = ColorNouveau

    /** El farol de gas: (x, z) de su pie, en la esquina de la acera de la valla. */
    val FAROL = Offset(2.55f, 9.3f)
    const val FAROL_ALTO = 3.85f

    /** Un cartel: de [x0] a [x1] a lo largo de la valla, de [y0] a [y1] de alto, con su [motivo]. */
    private class Cartel(val x0: Float, val x1: Float, val y0: Float, val y1: Float, val motivo: Motivo)
    private enum class Motivo { VELERO, BICICLETA, TAZA, IRIS, BOTELLA, TEATRO, LAMPARA, PARAGUAS, GLOBO, LIRIOS, PABELLON }

    /**
     * Los cuatro grandes (1,18 m: treinta puntos en el lienzo), pegados uno junto a otro y montados un poco por los cantos,
     * a alturas distintas (entre ellos y por arriba y por abajo asoma la tabla y el papel viejo); encima, los dos chicos.
     */
    private val GRANDES = listOf(
        Cartel(3.02f, 4.2f, 0.5f, 2.6f, Motivo.VELERO), Cartel(4.04f, 5.22f, 0.74f, 2.34f, Motivo.BICICLETA),
        Cartel(5.16f, 6.34f, 0.44f, 2.5f, Motivo.TAZA), Cartel(6.24f, 7.42f, 0.68f, 2.62f, Motivo.IRIS),
    )
    private val CHICOS = listOf(Cartel(4.86f, 5.6f, 2.02f, 2.7f, Motivo.TEATRO), Cartel(3.86f, 4.42f, 0.2f, 0.98f, Motivo.BOTELLA))

    /**
     * Los que se van pegando con los años (arco `carteles`), cada uno desde su valor: en los huecos de abajo y de arriba, y
     * en la Exposición, encima de los de antes (la valla llena y a capas).
     */
    private val CON_LOS_ANIOS = listOf(
        0.42f to Cartel(6.3f, 7.38f, 0.16f, 0.64f, Motivo.LAMPARA), 0.5f to Cartel(4.08f, 4.84f, 2.28f, 2.74f, Motivo.PARAGUAS),
        0.9f to Cartel(3.62f, 4.66f, 0.3f, 2.24f, Motivo.GLOBO), 0.9f to Cartel(5.96f, 6.86f, 1.36f, 2.72f, Motivo.PARAGUAS),
        0.9f to Cartel(3.0f, 3.58f, 0.16f, 0.92f, Motivo.TEATRO), 0.9f to Cartel(5.2f, 5.98f, 0.18f, 0.62f, Motivo.LAMPARA),
    )
    /** Cuántos carteles hay pegados en la valla con el arco `carteles` en [carteles] (los de siempre y los de los años). */
    fun cuantos(carteles: Float): Int = GRANDES.size + (if (carteles < 0.3f) 1 else 2) + CON_LOS_ANIOS.count { carteles >= it.first }

    /** El cartel nuevo de `medee` y `hamlet`: alto y estrecho «como una puerta». */
    private val COMO_UNA_PUERTA = Cartel(4.55f, 5.12f, 0.22f, 2.72f, Motivo.LIRIOS)
    /** El del pabellón que ella pasó por la prensa (`su_cartel`, y lo que queda de la Exposición). */
    private val DEL_PABELLON = Cartel(4.5f, 5.95f, 0.3f, 2.62f, Motivo.PABELLON)

    /** Cuánta luz de gas le llega al punto (x, y) de la valla, de 0 a 1. */
    fun gasEn(v: MiradaNouveau, x: Float, y: Float): Float {
        if (v.gas <= 0.02f) return 0f
        val d = hypot(x - FAROL.x, (y - FAROL_ALTO) * 1.1f)
        return v.gas * (1f - ((d - 0.6f) / 3.6f).coerceIn(0f, 1f))
    }

    fun DrawScope.valla(v: MiradaNouveau) {
        val z = VALLA_Z; val lejos = CamaraNouveau.lejos(z)
        val forma = trazo(V3(VALLA_X0, ACERA, z), V3(VALLA_X1, ACERA, z), V3(VALLA_X1, VALLA_ALTO, z), V3(VALLA_X0, VALLA_ALTO, z))
        // Los tablones: madera gris parda, con la luz de la hora (y el gas de noche, de cerca).
        val tabla = v.cara(C.TABLA, N_FRENTE, lejos, gasEn(v, 4f, 2f) * 0.6f)
        drawPath(forma, tabla)
        clipPath(forma) {
            val junta = lerp(tabla, C.NOCHE, 0.35f).nv(0.55f)
            var x = VALLA_X0 + 0.3f
            while (x < VALLA_X1) { drawLine(junta, p(x, ACERA, z), p(x, VALLA_ALTO, z), 0.7f); x += 0.3f }
            papelViejo(v, z, lejos)
            for (c in GRANDES) cartel(v, c, z, lejos)
            val chicos = if (v.carteles < 0.3f) 1 else 2
            for (c in CHICOS.take(chicos)) cartel(v, c, z, lejos)
            jirones(v, z, lejos)
            for ((desde, c) in CON_LOS_ANIOS) if (v.carteles >= desde) cartel(v, c, z, lejos)
            if (v.hay(EscenaNouveau.Senal.CARTEL_DEL_PABELLON)) cartel(v, DEL_PABELLON, z, lejos)
            if (v.hay(EscenaNouveau.Senal.CARTEL_COMO_UNA_PUERTA)) cartel(v, COMO_UNA_PUERTA, z, lejos)
            // Lo de abajo de la valla, salpicado del barro del arroyo y en sombra.
            val y0 = p(4f, 0.75f, z).y; val y1 = p(4f, ACERA, z).y
            drawRect(Brush.verticalGradient(0f to Color.Transparent, 1f to lerp(tabla, C.NOCHE, 0.45f).nv(0.65f), startY = y0, endY = y1), Offset(250f, y0), Size(140f, y1 - y0 + 1f))
        }
        // El canto de arriba: un listón con su filo de luz; el canto de la izquierda, que mira a la calle.
        drawLine(v.cara(lerp(C.TABLA, Color.White, 0.22f), N_ARRIBA, lejos), p(VALLA_X0 - 0.04f, VALLA_ALTO, z), p(VALLA_X1, VALLA_ALTO, z), 1.6f)
        drawPath(trazo(V3(VALLA_X0, ACERA, z), V3(VALLA_X0, ACERA, z + 0.3f), V3(VALLA_X0, VALLA_ALTO, z + 0.3f), V3(VALLA_X0, VALLA_ALTO, z)), v.cara(C.TABLA, N_DER, lejos))
        if (v.nieve > 0.5f) drawLine(v.l.tono(C.NIEVE), p(VALLA_X0, VALLA_ALTO + 0.06f, z), p(VALLA_X1, VALLA_ALTO + 0.06f, z), 2.2f, StrokeCap.Round)
    }

    /** Con el suelo mojado, el reflejo largo de cada cartel grande en la tinta de su fondo, roto por el adoquín. */
    fun DrawScope.reflejoDeCarteles(v: MiradaNouveau, fuerza: Float) {
        if (fuerza <= 0.02f) return
        val az = Azar(Semilla.de("nouveau", "reflejo carteles")); val k = CamaraNouveau.k(VALLA_Z)
        for (c in GRANDES) {
            val col = v.cara(fondo(c.motivo), N_FRENTE, CamaraNouveau.lejos(VALLA_Z))
            val x = (c.x0 + c.x1) / 2f
            val a = CalleNouveau.espejo(V3(x, c.y0, VALLA_Z), ACERA); val b = CalleNouveau.espejo(V3(x, c.y1, VALLA_Z), ACERA)
            with(CalleNouveau) { estela(a, (c.x1 - c.x0) * 0.8f * k, (b.y - a.y) * 1.2f, col, 0.42f * fuerza, az) }
        }
    }

    /** La tinta de fondo de cada cartel (la que se ve de lejos y en su reflejo). */
    private fun fondo(m: Motivo): Color = when (m) {
        Motivo.VELERO -> C.PRUSIA
        Motivo.BICICLETA -> C.AMARILLO
        Motivo.TAZA -> C.ROJO
        Motivo.IRIS -> C.PAPEL
        Motivo.BOTELLA -> C.SALVIA
        Motivo.TEATRO -> C.PRUSIA
        Motivo.LAMPARA -> C.PRUSIA
        Motivo.PARAGUAS -> C.PAPEL
        Motivo.GLOBO -> C.PRUSIA
        Motivo.LIRIOS -> C.ORO_CLARO
        Motivo.PABELLON -> C.ORO_CLARO
    }

    /** Lo que queda de los carteles de antes: capas de papel desvaído que asoman entre los de ahora. */
    private fun DrawScope.papelViejo(v: MiradaNouveau, z: Float, lejos: Float) {
        val az = Azar(Semilla.de("nouveau", "papel viejo"))
        val tintas = listOf(lerp(C.PAPEL, C.TABLA, 0.3f), lerp(C.ROJO, C.PAPEL, 0.55f), lerp(C.PRUSIA, C.PAPEL, 0.6f), lerp(C.ORO, C.PAPEL, 0.4f))
        var x = VALLA_X0 + 0.05f
        while (x < 8.8f) {
            val w = az.entre(0.7f, 1.4f); val y0 = az.entre(0.25f, 0.9f); val y1 = az.entre(1.9f, 2.65f)
            val col = v.cara(tintas[az.entero(tintas.size)], N_FRENTE, lejos, gasEn(v, x, 1.5f))
            drawPath(roto(x, x + w, y0, y1, z, az), col.nv(0.85f))
            x += w * az.entre(0.55f, 0.9f)
        }
    }

    /** Un trozo de papel de [x0] a [x1] con los bordes rotos (dientes de sierra irregulares arriba y abajo). */
    private fun roto(x0: Float, x1: Float, y0: Float, y1: Float, z: Float, az: Azar): Path {
        val arriba = ArrayList<Offset>(); val abajo = ArrayList<Offset>()
        val n = 7
        for (i in 0..n) {
            val x = x0 + (x1 - x0) * i / n
            arriba += p(x, y1 - az.entre(0f, 0.25f), z)
            abajo += p(x, y0 + az.entre(0f, 0.2f), z)
        }
        return poligono(abajo + arriba.reversed())
    }

    /** Los jirones: esquinas levantadas y tiras colgando, claras por el revés del papel. */
    private fun DrawScope.jirones(v: MiradaNouveau, z: Float, lejos: Float) {
        val reves = v.cara(lerp(C.PAPEL, Color.White, 0.2f), N_FRENTE, lejos, gasEn(v, 5f, 1.5f))
        val sombra = lerp(v.cara(C.TABLA, N_FRENTE, lejos), C.NOCHE, 0.4f).nv(0.5f)
        fun esquina(x: Float, y: Float, dx: Float, dy: Float) {
            val a = p(x, y, z); val b = p(x + dx, y, z); val c = p(x, y + dy, z)
            drawPath(poligono(a, Offset(b.x + 1f, b.y + 1f), Offset(c.x + 1f, c.y + 1f)), sombra)
            drawPath(poligono(a, b, c), reves)
        }
        // Con viento, estas dos aletean en la parte viva ([aleteo]).
        if (v.clima != Clima.VIENTO) {
            esquina(4.2f, 2.6f, -0.3f, -0.34f)
            esquina(5.16f, 0.44f, 0.28f, 0.3f)
        }
        esquina(7.42f, 2.62f, -0.3f, -0.3f)
        // Una tira que cuelga del cartel de la bicicleta.
        drawPath(trazo(V3(4.8f, 0.74f, z), V3(4.98f, 0.74f, z), V3(4.94f, 0.42f, z), V3(4.84f, 0.46f, z)), v.cara(lerp(C.AMARILLO, C.PAPEL, 0.3f), N_FRENTE, lejos, gasEn(v, 5f, 0.6f)))
    }

    /** Un cartel: el papel con su tinta de fondo, el motivo en dos o tres tintas y el renglón (manchas que no se leen). */
    private fun DrawScope.cartel(v: MiradaNouveau, c: Cartel, z: Float, lejos: Float) {
        val g = gasEn(v, (c.x0 + c.x1) / 2f, (c.y0 + c.y1) / 2f)
        val k = CamaraNouveau.k(z)
        val w = c.x1 - c.x0; val h = c.y1 - c.y0
        fun t(col: Color) = v.cara(col, N_FRENTE, lejos, g)
        fun en(fx: Float, fy: Float) = p(c.x0 + w * fx, c.y0 + h * fy, z)
        fun dentro(fx0: Float, fx1: Float, fy0: Float, fy1: Float, col: Color) =
            drawPath(trazo(V3(c.x0 + w * fx0, c.y0 + h * fy0, z), V3(c.x0 + w * fx1, c.y0 + h * fy0, z), V3(c.x0 + w * fx1, c.y0 + h * fy1, z), V3(c.x0 + w * fx0, c.y0 + h * fy1, z)), t(col))
        fun bola(fx: Float, fy: Float, r: Float, col: Color) = drawCircle(t(col), r * k, en(fx, fy))
        fun aro(fx: Float, fy: Float, r: Float, g0: Float, col: Color) = drawCircle(t(col), r * k, en(fx, fy), style = Stroke(g0 * k))
        fun raya(fx0: Float, fy0: Float, fx1: Float, fy1: Float, g0: Float, col: Color) = drawLine(t(col), en(fx0, fy0), en(fx1, fy1), g0 * k, StrokeCap.Round)
        fun renglon(fy: Float, col: Color) = dentro(0.14f, 0.86f, fy, fy + 0.035f, col)
        fun forma(pts: List<Pair<Float, Float>>, col: Color) = drawPath(poligono(pts.map { (fx, fy) -> en(fx, fy) }), t(col))
        fun curva(pts: List<Pair<Float, Float>>, g0: Float, col: Color) =
            drawPath(Path().apply { pts.forEachIndexed { i, (fx, fy) -> val q = en(fx, fy); if (i == 0) moveTo(q.x, q.y) else lineTo(q.x, q.y) } }, t(col), style = Stroke(g0 * k, cap = StrokeCap.Round))
        // La sombra del papel en la tabla: abajo y a la derecha, un filo.
        drawPath(trazo(V3(c.x0 + 0.04f, c.y0 - 0.04f, z), V3(c.x1 + 0.04f, c.y0 - 0.04f, z), V3(c.x1 + 0.04f, c.y1 - 0.04f, z), V3(c.x0 + 0.04f, c.y1 - 0.04f, z)), lerp(t(C.TABLA), C.NOCHE, 0.45f).nv(0.5f))
        when (c.motivo) {
            Motivo.VELERO -> {
                // Un velero de la costa (el cartel de un ferrocarril a la playa): el cielo de la tarde en dos fajas, el
                // mar de Prusia con sus olas de línea de látigo, el casco rojo y las dos velas crema; dos tallos que suben
                // por los lados y se enroscan arriba le hacen marco; la franja del título, arriba.
                dentro(0f, 1f, 0f, 1f, C.ORO_CLARO)
                dentro(0f, 1f, 0f, 0.6f, lerp(C.ORO, C.ROJO, 0.25f))
                dentro(0f, 1f, 0f, 0.4f, C.PRUSIA)
                for (j in 0..2) curva(List(9) { i -> val fx = i / 8f; fx to (0.1f + 0.1f * j + 0.035f * sin(fx * 9f + j * 1.7f)) }, 0.03f, lerp(C.PRUSIA, C.PAPEL, 0.4f + 0.12f * j))
                forma(listOf(0.3f to 0.42f, 0.7f to 0.42f, 0.63f to 0.35f, 0.37f to 0.35f), C.ROJO)
                raya(0.5f, 0.42f, 0.5f, 0.84f, 0.025f, C.HIERRO_OSC)
                forma(listOf(0.53f to 0.45f, 0.53f to 0.83f, 0.75f to 0.46f), C.PAPEL)
                forma(listOf(0.47f to 0.47f, 0.47f to 0.76f, 0.31f to 0.48f), lerp(C.PAPEL, C.ORO_CLARO, 0.5f))
                curva(listOf(0.07f to 0f, 0.06f to 0.4f, 0.08f to 0.72f, 0.14f to 0.84f, 0.22f to 0.84f, 0.2f to 0.77f), 0.04f, C.SALVIA_OSC)
                curva(listOf(0.93f to 0f, 0.94f to 0.4f, 0.92f to 0.72f, 0.86f to 0.84f, 0.78f to 0.84f, 0.8f to 0.77f), 0.04f, C.SALVIA_OSC)
                dentro(0f, 1f, 0.88f, 1f, C.PRUSIA); renglon(0.92f, C.ORO_CLARO)
            }
            Motivo.BICICLETA -> {
                // Una bicicleta grande sobre amarillo: dos ruedas de Prusia, el cuadro rojo; la franja de arriba.
                dentro(0f, 1f, 0f, 1f, C.AMARILLO)
                aro(0.27f, 0.4f, 0.27f, 0.07f, C.PRUSIA); aro(0.75f, 0.4f, 0.27f, 0.07f, C.PRUSIA)
                raya(0.27f, 0.4f, 0.47f, 0.42f, 0.06f, C.ROJO); raya(0.47f, 0.42f, 0.75f, 0.4f, 0.06f, C.ROJO)
                raya(0.47f, 0.42f, 0.64f, 0.66f, 0.06f, C.ROJO); raya(0.36f, 0.66f, 0.66f, 0.66f, 0.06f, C.ROJO); raya(0.27f, 0.4f, 0.36f, 0.66f, 0.06f, C.ROJO)
                dentro(0f, 1f, 0.8f, 1f, C.PRUSIA); renglon(0.87f, C.AMARILLO); renglon(0.1f, C.ROJO)
            }
            Motivo.TAZA -> {
                // Una taza humeante, crema sobre rojo, con el vapor en tres eses de oro.
                dentro(0f, 1f, 0f, 1f, C.ROJO)
                dentro(0.24f, 0.7f, 0.2f, 0.5f, C.PAPEL); bola(0.47f, 0.2f, 0.29f, C.PAPEL); aro(0.74f, 0.38f, 0.1f, 0.06f, C.PAPEL)
                dentro(0.12f, 0.86f, 0.12f, 0.17f, C.ORO)
                for (i in 0..2) { val fx = 0.36f + i * 0.11f; raya(fx, 0.56f, fx + 0.05f, 0.66f, 0.04f, C.ORO); raya(fx + 0.05f, 0.66f, fx, 0.76f, 0.04f, C.ORO) }
                dentro(0f, 1f, 0.86f, 1f, C.ORO); renglon(0.91f, C.ROJO)
            }
            Motivo.IRIS -> {
                // Un iris en su tallo, sobre papel con la orla de oro.
                dentro(0f, 1f, 0f, 1f, C.PAPEL); dentro(0.06f, 0.94f, 0.05f, 0.95f, lerp(C.PAPEL, C.ORO, 0.4f))
                raya(0.5f, 0.1f, 0.5f, 0.6f, 0.05f, C.SALVIA_OSC); raya(0.5f, 0.3f, 0.32f, 0.5f, 0.05f, C.SALVIA_OSC); raya(0.5f, 0.24f, 0.66f, 0.46f, 0.05f, C.SALVIA_OSC)
                bola(0.5f, 0.7f, 0.17f, C.IRIS); bola(0.37f, 0.62f, 0.12f, C.MALVA); bola(0.63f, 0.62f, 0.12f, C.MALVA); bola(0.5f, 0.78f, 0.08f, C.AMARILLO)
                renglon(0.88f, C.IRIS)
            }
            Motivo.BOTELLA -> {
                dentro(0f, 1f, 0f, 1f, C.SALVIA); dentro(0.3f, 0.7f, 0.1f, 0.6f, C.HIERRO_OSC); dentro(0.42f, 0.58f, 0.6f, 0.82f, C.HIERRO_OSC)
                dentro(0.3f, 0.7f, 0.28f, 0.42f, C.ROJO)
            }
            Motivo.TEATRO -> {
                dentro(0f, 1f, 0f, 1f, C.PRUSIA); dentro(0.12f, 0.88f, 0.15f, 0.62f, C.ORO); bola(0.5f, 0.62f, 0.25f, C.ORO); renglon(0.78f, C.PAPEL)
            }
            Motivo.LAMPARA -> {
                // Una lámpara de petróleo de oro con su resplandor, sobre Prusia, y el renglón a un lado.
                dentro(0f, 1f, 0f, 1f, C.PRUSIA); bola(0.26f, 0.5f, 0.2f, lerp(C.ORO, C.PRUSIA, 0.4f)); bola(0.26f, 0.5f, 0.11f, C.AMARILLO)
                dentro(0.21f, 0.31f, 0.12f, 0.34f, C.ORO); renglon(0.62f, C.ORO_CLARO); renglon(0.4f, C.MALVA)
            }
            Motivo.PARAGUAS -> {
                // Un paraguas abierto, malva, con su mango, sobre papel con la orla salvia.
                dentro(0f, 1f, 0f, 1f, C.PAPEL); dentro(0f, 1f, 0f, 0.14f, C.SALVIA_OSC)
                forma(listOf(0.16f to 0.62f, 0.3f to 0.8f, 0.5f to 0.88f, 0.7f to 0.8f, 0.84f to 0.62f, 0.67f to 0.66f, 0.5f to 0.62f, 0.33f to 0.66f), C.MALVA)
                raya(0.5f, 0.62f, 0.5f, 0.26f, 0.035f, C.HIERRO_OSC); raya(0.5f, 0.26f, 0.43f, 0.22f, 0.035f, C.HIERRO_OSC)
                renglon(0.4f, C.IRIS)
            }
            Motivo.GLOBO -> {
                // El de la Exposición: un globo de oro con sus rayos sobre Prusia, en su orla crema, y la franja del título.
                dentro(0f, 1f, 0f, 1f, C.PAPEL); dentro(0.06f, 0.94f, 0.04f, 0.96f, C.PRUSIA)
                for (i in 0 until 9) { val a = i / 9f * 6.2832f; raya(0.5f, 0.56f, 0.5f + 0.38f * cos(a), 0.56f + 0.26f * sin(a), 0.03f, lerp(C.ORO, C.PRUSIA, 0.35f)) }
                bola(0.5f, 0.56f, 0.24f, C.ORO); aro(0.5f, 0.56f, 0.16f, 0.03f, lerp(C.ORO, C.ROJO, 0.3f)); raya(0.3f, 0.56f, 0.7f, 0.56f, 0.03f, lerp(C.ORO, C.ROJO, 0.3f))
                dentro(0.06f, 0.94f, 0.04f, 0.2f, C.ROJO); renglon(0.1f, C.PAPEL); renglon(0.88f, C.ORO_CLARO)
            }
            Motivo.LIRIOS -> {
                // El nuevo, alto y estrecho «como una puerta», de colores frescos: un tallo largo de lirios blancos que sube
                // por un fondo de oro claro entre dos fajas de malva, con un arco de tallos arriba (sin disco ni figura).
                dentro(0f, 1f, 0f, 1f, C.ORO_CLARO); dentro(0f, 1f, 0f, 0.12f, C.MALVA); dentro(0f, 1f, 0.86f, 1f, C.MALVA)
                curva(listOf(0.5f to 0.12f, 0.46f to 0.35f, 0.54f to 0.55f, 0.48f to 0.74f, 0.5f to 0.8f), 0.04f, C.SALVIA_OSC)
                for ((fy, lado) in listOf(0.34f to -1f, 0.5f to 1f, 0.64f to -1f, 0.76f to 1f)) {
                    raya(0.5f, fy - 0.03f, 0.5f + lado * 0.24f, fy + 0.02f, 0.035f, C.SALVIA)
                    bola(0.5f + lado * 0.27f, fy + 0.03f, 0.1f, C.PAPEL); bola(0.5f + lado * 0.27f, fy + 0.03f, 0.04f, C.AMARILLO)
                }
                curva(listOf(0.06f to 0.12f, 0.06f to 0.8f, 0.2f to 0.86f, 0.5f to 0.84f, 0.8f to 0.86f, 0.94f to 0.8f, 0.94f to 0.12f), 0.035f, C.IRIS)
                renglon(0.05f, C.PAPEL); renglon(0.92f, C.ORO_CLARO)
            }
            Motivo.PABELLON -> {
                // El pabellón de la Exposición que ella pasó por la prensa (ocho piedras, ocho tintas): el cielo de oro claro,
                // el edificio crema con su cúpula de oro y sus dos torrecillas, las banderas rojas arriba y el río de Prusia
                // abajo con su reflejo, en un marco de tallos; la franja del título, roja.
                dentro(0f, 1f, 0f, 1f, C.ORO_CLARO); dentro(0f, 1f, 0f, 0.22f, C.PRUSIA)
                for (j in 0..1) dentro(0.12f + 0.38f * j, 0.5f + 0.38f * j, 0.08f + 0.04f * j, 0.11f + 0.04f * j, lerp(C.PRUSIA, C.PAPEL, 0.45f))
                dentro(0.16f, 0.84f, 0.22f, 0.5f, C.PAPEL); dentro(0.16f, 0.84f, 0.22f, 0.27f, lerp(C.PAPEL, C.TABLA, 0.3f))
                for (i in 0..3) dentro(0.24f + 0.16f * i, 0.3f + 0.16f * i, 0.3f, 0.44f, C.IRIS)
                bola(0.5f, 0.56f, 0.17f, C.ORO); dentro(0.33f, 0.67f, 0.5f, 0.56f, C.ORO)
                dentro(0.12f, 0.22f, 0.22f, 0.64f, C.PAPEL); dentro(0.78f, 0.88f, 0.22f, 0.64f, C.PAPEL)
                forma(listOf(0.12f to 0.64f, 0.22f to 0.64f, 0.17f to 0.72f), C.ORO); forma(listOf(0.78f to 0.64f, 0.88f to 0.64f, 0.83f to 0.72f), C.ORO)
                for (fx in listOf(0.17f, 0.5f, 0.83f)) {
                    val fy = if (fx == 0.5f) 0.73f else 0.72f
                    raya(fx, fy, fx, fy + 0.1f, 0.015f, C.HIERRO_OSC); forma(listOf(fx to fy + 0.1f, fx + 0.09f to fy + 0.085f, fx to fy + 0.07f), C.ROJO)
                }
                curva(listOf(0.04f to 0.02f, 0.04f to 0.8f, 0.1f to 0.88f), 0.03f, C.SALVIA_OSC); curva(listOf(0.96f to 0.02f, 0.96f to 0.8f, 0.9f to 0.88f), 0.03f, C.SALVIA_OSC)
                dentro(0f, 1f, 0.88f, 1f, C.ROJO); renglon(0.92f, C.PAPEL)
            }
        }
    }

    // ---------------------------------------------------------------- Lo de los días de cartel nuevo y del viento

    /** El cubo de engrudo y la escalera de mano: (x, z) del pie de la escalera y del cubo, al pie del cartel nuevo. */
    private val ESCALERA = Offset(4.22f, 9.12f)
    private val CUBO = Offset(5.3f, 9.42f)

    /**
     * Los días de cartel nuevo, lo que dejan los pegadores: la escalera de mano recostada en la valla, a la izquierda del
     * cartel, y el cubo de engrudo de cinc con la brocha, a su pie.
     */
    fun DrawScope.cuboYEscalera(v: MiradaNouveau) {
        if (!v.hay(EscenaNouveau.Senal.CUBO_Y_ESCALERA)) return
        val madera = v.cara(lerp(C.TABLA, C.PIEDRA_CALIDA, 0.3f), N_FRENTE, 0.06f, gasEn(v, 4.2f, 1.2f))
        val oscura = lerp(madera, C.NOCHE, 0.3f)
        // La escalera: dos largueros que se juntan un poco arriba y sus peldaños.
        fun larguero(d: Float) = V3(ESCALERA.x + d, ACERA, ESCALERA.y) to V3(ESCALERA.x + 0.22f + d * 0.8f, VALLA_ALTO - 0.05f, VALLA_Z - 0.06f)
        val (a0, a1) = larguero(-0.22f); val (b0, b1) = larguero(0.22f)
        for (i in 1..8) {
            val t = i / 9f
            fun en(a: V3, b: V3) = V3(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t, a.z + (b.z - a.z) * t)
            drawLine(oscura, p(en(a0, a1)), p(en(b0, b1)), 0.9f)
        }
        val k = CamaraNouveau.k(ESCALERA.y)
        drawLine(madera, p(a0), p(a1), 0.05f * k, StrokeCap.Round); drawLine(madera, p(b0), p(b1), 0.05f * k, StrokeCap.Round)
        drawLine(lerp(madera, Color.White, 0.25f).nv(0.6f), p(b0), p(b1), 0.015f * k)
        // El cubo de engrudo: zinc gris, con la boca clara del engrudo y la brocha asomando.
        val kc = CamaraNouveau.k(CUBO.y); val pie = p(CUBO.x, ACERA, CUBO.y); val boca = p(CUBO.x, ACERA + 0.32f, CUBO.y)
        val zinc = v.cara(C.CINC, N_FRENTE, 0.06f, gasEn(v, CUBO.x, 0.3f))
        drawPath(poligono(Offset(pie.x - 0.13f * kc, pie.y), Offset(pie.x + 0.13f * kc, pie.y), Offset(boca.x + 0.16f * kc, boca.y), Offset(boca.x - 0.16f * kc, boca.y)), zinc)
        drawLine(lerp(zinc, Color.White, 0.3f), Offset(boca.x - 0.16f * kc, boca.y), Offset(boca.x + 0.16f * kc, boca.y), 1f)
        drawOval(v.cara(C.PAPEL, CamaraNouveau.N_ARRIBA, 0.06f), Offset(boca.x - 0.14f * kc, boca.y - 0.03f * kc), Size(0.28f * kc, 0.06f * kc))
        drawLine(v.cara(C.TRONCO, N_FRENTE, 0.06f), Offset(boca.x + 0.04f * kc, boca.y), Offset(boca.x + 0.16f * kc, boca.y - 0.42f * kc), 0.04f * kc, StrokeCap.Round)
        drawPath(poligono(Offset(pie.x - 0.13f * kc, pie.y), Offset(pie.x + 0.13f * kc, pie.y), Offset(pie.x + 0.2f * kc, pie.y + 0.03f * kc), Offset(pie.x - 0.06f * kc, pie.y + 0.04f * kc)), lerp(zinc, C.NOCHE, 0.5f).nv(0.5f))
    }

    /** Con viento, en la parte viva: las dos esquinas mal pegadas que se levantan y caen, «como pájaros». */
    fun DrawScope.aleteo(v: MiradaNouveau, reloj: Float) {
        val z = VALLA_Z; val lejos = CamaraNouveau.lejos(z)
        val reves = v.cara(lerp(C.PAPEL, Color.White, 0.2f), N_FRENTE, lejos, gasEn(v, 5f, 1.5f))
        // Las mismas dos esquinas de [jirones]: (x, y) de la punta pegada y cuánto salen (dx, dy) por la tabla.
        for ((i, e) in listOf(floatArrayOf(4.2f, 2.6f, -0.3f, -0.34f), floatArrayOf(5.16f, 0.44f, 0.28f, 0.3f)).withIndex()) {
            val alza = 0.5f + 0.5f * sin(reloj * (5.1f + 1.7f * i) + i * 2f) * sin(reloj * 1.3f + i)
            val a = p(e[0], e[1], z); val b = p(e[0] + e[2], e[1], z - 0.25f * alza); val c = p(e[0], e[1] + e[3] * (1f - 0.3f * alza), z - 0.4f * alza)
            drawPath(poligono(a, b, c), reves)
        }
    }

    // ---------------------------------------------------------------- El farol de gas

    /** El farol de gas: el pie de fundición verde, el poste fino y la linterna de vidrio; de noche, encendido. */
    fun DrawScope.farol(v: MiradaNouveau) {
        val x = FAROL.x; val z = FAROL.y; val k = CamaraNouveau.k(z); val lejos = CamaraNouveau.lejos(z)
        val hierro = v.cara(C.HIERRO_OSC, N_FRENTE, lejos, 0.7f * v.gas)
        val filo = v.cara(lerp(C.HIERRO, Color.White, 0.2f), if (v.sol.dir.x < 0f) CamaraNouveau.N_IZQ else N_DER, lejos, 0.6f * v.gas)
        val pie = p(x, ACERA, z); val arriba = p(x, FAROL_ALTO - 0.6f, z)
        // La basa acampanada y el fuste con su anillo.
        drawPath(poligono(Offset(pie.x - 0.2f * k, pie.y), Offset(pie.x + 0.2f * k, pie.y), Offset(pie.x + 0.1f * k, pie.y - 0.75f * k), Offset(pie.x - 0.1f * k, pie.y - 0.75f * k)), hierro)
        drawLine(hierro, Offset(pie.x, pie.y - 0.7f * k), arriba, 0.11f * k)
        drawLine(hierro, Offset(pie.x - 0.11f * k, pie.y - 0.8f * k), Offset(pie.x + 0.11f * k, pie.y - 0.8f * k), 0.07f * k)
        val lado = if (v.sol.dir.x < 0f) -1f else 1f
        drawLine(filo.nv(0.75f), Offset(pie.x + 0.035f * k * lado, pie.y - 0.7f * k), Offset(arriba.x + 0.035f * k * lado, arriba.y), 0.035f * k)
        // La cruceta (para la escalera del farolero) y la linterna: vidrio que de día copia el cielo y de noche da luz.
        drawLine(hierro, Offset(arriba.x - 0.26f * k, arriba.y + 0.06f * k), Offset(arriba.x + 0.26f * k, arriba.y + 0.06f * k), 0.05f * k)
        val l0 = p(x, FAROL_ALTO - 0.6f, z); val l1 = p(x, FAROL_ALTO - 0.08f, z)
        val vidrio = lerp(lerp(v.l.medio, v.l.bajo, 0.45f), C.GAS, v.gas)
        drawPath(poligono(Offset(l0.x - 0.12f * k, l0.y), Offset(l0.x + 0.12f * k, l0.y), Offset(l1.x + 0.2f * k, l1.y), Offset(l1.x - 0.2f * k, l1.y)), vidrio)
        drawLine(hierro.nv(0.8f), l0, l1, 0.025f * k)
        drawPath(poligono(Offset(l1.x - 0.25f * k, l1.y), Offset(l1.x + 0.25f * k, l1.y), Offset(l1.x, l1.y - 0.2f * k)), hierro)
        drawLine(hierro, Offset(l1.x, l1.y - 0.2f * k), Offset(l1.x, l1.y - 0.3f * k), 0.04f * k)
        if (v.nieve > 0.5f) drawLine(v.l.tono(C.NIEVE), Offset(l1.x - 0.22f * k, l1.y - 0.04f * k), Offset(l1.x + 0.22f * k, l1.y - 0.04f * k), 1.4f, StrokeCap.Round)
    }

    /**
     * La luz del farol de gas, de noche: el charco de luz en los carteles (que de noche solo se ven a su luz), en la acera
     * y en el adoquín; el halo (en la niebla, una flor borrosa); con el suelo mojado, su reflejo largo.
     */
    fun DrawScope.luzDelFarol(v: MiradaNouveau) {
        val g = v.gas; if (g <= 0.02f) return
        val x = FAROL.x; val z = FAROL.y; val k = CamaraNouveau.k(z)
        val cabeza = p(x, FAROL_ALTO - 0.32f, z)
        val foco = Foco(cabeza, C.GAS, g, 3.4f * k)
        charcoDeLuz(foco, p(x + 1.2f, 1.6f, VALLA_Z), 2.6f * k, 1.5f * k, v.l.tono(C.PAPEL), 0.5f)
        charcoDeLuz(foco, p(x + 0.2f, ACERA, z - 0.3f), 2.4f * k, 0.8f * k, v.l.tono(C.LOSA), 1.1f)
        charcoDeLuz(foco, p(x - 0.4f, 0f, z - 2.6f), 3.2f * k, 1.1f * k, v.l.tono(C.ADOQUIN), 0.7f)
        haloDeBruma(cabeza, (0.7f + 1.1f * v.niebla) * k, (0.7f + 1.1f * v.niebla) * k, C.GAS, g * (0.8f + 0.3f * v.niebla))
        drawCircle(lerp(C.GAS, Color.White, 0.55f).nv(g), 0.1f * k, cabeza)
        if (v.mojado > 0.1f) reflejoMojado(p(x, 0f, z - 1.2f), 70f, 0.45f * k, C.GAS, 0.6f * v.mojado * g, Azar(Semilla.de("nouveau", "reflejo farol")))
    }

    /** El brillo del farol en un vidrio: la llama chica con su aura, en el punto [en] del lienzo. */
    fun DrawScope.brilloDelFarol(v: MiradaNouveau, en: Offset, radio: Float) {
        val g = v.gas; if (g <= 0.02f) return
        val az = Azar(Semilla.de("nouveau", "brillo"))
        repeat(3) { val a = az.entre(0f, 6.28f); drawCircle(C.GAS.nv(0.12f * g), radio * az.entre(1.2f, 2.2f), Offset(en.x + cos(a) * radio * 0.3f, en.y + sin(a) * radio * 0.3f)) }
        drawCircle(lerp(C.GAS, Color.White, 0.5f).nv(0.85f * g), radio * 0.35f, en)
    }
}
