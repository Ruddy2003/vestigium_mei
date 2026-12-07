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
import io.github.ruddy2003.vestigium.data.OtrasVidas.Hacer
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Pincel
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.cubicTo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.lineTo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.moveTo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.vidas.Clima

/**
 * Los animales del pueblo, cada uno distinto y con su sitio por la hora: **el gallo y las cinco gallinas de Eusebio**
 * (picotean por la plaza de día; con lluvia, nieve o de noche, en su gallinero; en el asedio, juntas y quietas al pie de
 * la casa azul, «calladas como si supieran»), **el perro del pueblo** (echado junto a la fogata, al sol o junto a las
 * brasas; de noche, en el portón) y, desde `forasteros`, **la mula de Joaquín y Lidia**, atada a su estaca junto al camino
 * del portón (en el auxilio se va con la cuadrilla; en el encierro, en el cobertizo). Sin personas: los animales son lo
 * único vivo que se ve **[Diseño propio]**.
 *
 * Están lejos (un metro mide de 13 a 18 unidades), así que cada uno se dibuja con pocas formas bien puestas: la silueta
 * con su gesto (la gallina que picotea, la que escarba, la que mira; el gallo con su cola en hoz; el perro echado con la
 * cabeza alta; la mula con sus orejas), su luz de arriba y su lado del sol, su sombra de contacto y, de noche, el filo de
 * la luna o el de la lumbre.
 */
internal object AnimalesColonos {
    private val C = ColorColonos

    private val GALLINAS = listOf(Color(0xFF8E5A34), Color(0xFF2E2826), Color(0xFFE6DFD0), Color(0xFFB8743E), Color(0xFF6E6A62))
    private val PERRO = lerp(C.ESPIGA, C.OXIDO, 0.45f)

    /** Si las gallinas están fuera: de día, sin lluvia ni nieve, y no en el encierro. */
    internal fun gallinasFuera(m: Momento): Boolean {
        val h = m.hora; val clima = m.ficha.clima
        return h >= 6.5 && h < 19.5 && EscenaColonos.lugar(m) != EscenaColonos.Lugar.ENCIERRO &&
            clima != Clima.LLUVIA && clima != Clima.TORMENTA && clima != Clima.NIEVE
    }

    fun DrawScope.animales(v: VistaColonos) {
        if (v.encierro) return
        val lista = ArrayList<Triple<Float, Float, () -> Unit>>()
        if (EscenaColonos.mula(v.m)) { val (e, n) = 9.5f to 4.0f; lista += Triple(e, n) { mula(v, e, n) } }
        perro(v)?.let { (e, n, echado) -> lista += Triple(e, n) { perro(v, e, n, echado) } }
        if (gallinasFuera(v.m)) {
            val az = v.m.azar("gallinas", (v.m.hora * 3).toInt())
            val juntas = v.asedio
            for (i in 0..5) {
                // Sueltas por la plaza, a distancias distintas (alguna cerca del escalón), nunca en la milpa.
                // La segunda, siempre a unos pasos del escalón: la más grande del cuadro, sin taparle la plaza.
                val e = if (juntas) 12.2f + i * 0.35f else if (i == 1) az.entre(5.0f, 5.8f) else az.entre(5.4f, 11.0f)
                val n0 = if (juntas) 11.4f - (i % 2) * 0.3f else if (i == 1) az.entre(0.7f, 1.2f) else az.entre(0.9f, 5.6f)
                val n = if (!juntas && SitioColonos.alaCerca(e, n0) > -0.4f) n0 + 1.6f else n0
                val gesto = if (juntas) 2 else az.entero(3)
                val mira = if (az.real() < 0.5f) -1f else 1f
                lista += Triple(e, n) { if (i == 0) gallo(v, e, n, mira) else gallina(v, e, n, mira, GALLINAS[i - 1], gesto) }
            }
        }
        for ((_, _, pinta) in lista.sortedByDescending { SitioColonos.hondo(it.first, it.second) }) pinta()
    }

    /** El pincel de un animal en (e, n): la luz lejana y, de noche, la lumbre de la fogata si está cerca. */
    private fun pincel(v: VistaColonos, e: Float, n: Float): Pincel {
        val f = HorasColonos.fogata(v.m)
        val cerca = (1f - kotlin.math.hypot(e - SitioColonos.FOGATA.x, n - SitioColonos.FOGATA.z) / 4f).coerceIn(0f, 1f)
        val lumbre = when (f) { HorasColonos.Fogata.GRANDE, HorasColonos.Fogata.LLAMAS -> 0.8f; HorasColonos.Fogata.BRASAS -> 0.4f; HorasColonos.Fogata.HUMEA, HorasColonos.Fogata.APAGADA -> 0f } * cerca * v.noche
        return v.pincelLejos(SitioColonos.s(e, n), lumbre)
    }

    /** La sombra de contacto, y la corta del sol, que se tiende según la luz. */
    private fun DrawScope.suelo(v: VistaColonos, pie: Offset, largo: Float, alto: Float) {
        drawOval(Color.Black.copy(alpha = 0.32f), pie + Offset(-largo * 0.55f, -alto * 0.06f), Size(largo * 1.1f, alto * 0.14f))
        if (v.r.fuerza > 0.1f) {
            val corre = (-v.sol.dir.x * 1.2f).coerceIn(-1.5f, 1.5f) * alto
            drawOval(lerp(v.r.color, C.SOMBRA, 0.3f + 0.35f * v.mediodia).copy(alpha = ((0.35f + 0.3f * v.mediodia) * v.r.fuerza).coerceAtMost(0.8f)), pie + Offset(-largo * 0.5f + minOf(0f, corre), -alto * 0.05f), Size(largo + kotlin.math.abs(corre), alto * 0.16f))
        }
    }

    // ---------------------------------------------------------------- Las gallinas y el gallo

    /**
     * Una gallina de lado, de [col]: el cuerpo de huevo, la cola alzada, la cabeza con su cresta y el pico. [gesto]: 0 mira,
     * 1 picotea (la cabeza abajo), 2 echada (en el asedio, quietas). [mira] −1 a la izquierda, 1 a la derecha.
     */
    private fun DrawScope.gallina(v: VistaColonos, e: Float, n: Float, mira: Float, col: Color, gesto: Int) {
        val pie = SitioColonos.s(e, n); val u = SitioColonos.k(e, n) / 100f * 1.25f
        fun q(x: Float, y: Float) = Offset(pie.x + x * u * mira, pie.y + y * u)
        val p = pincel(v, e, n); val luz = p.luz(col, 0.08f); val medio = p.medio(col, 0.08f); val sombra = p.sombra(col, 0.08f)
        val baja = if (gesto == 2) 10f else 0f
        suelo(v, pie, 40f * u, 36f * u)
        if (gesto != 2) for (x in listOf(-3f, 5f)) drawLine(p.medio(C.ESPIGA, 0.08f), q(x, -12f), q(x + 1f, 0f), 1.6f * u, StrokeCap.Round)
        val cuerpo = Path().apply {
            moveTo(q(-18f, -26f + baja)); cubicTo(q(-12f, -36f + baja), q(8f, -34f + baja), q(14f, -26f + baja))
            cubicTo(q(18f, -18f + baja), q(10f, -10f + baja), q(-2f, -10f + baja)); cubicTo(q(-14f, -10f + baja), q(-20f, -18f + baja), q(-18f, -26f + baja)); close()
        }
        // La cola, alzada atrás.
        drawPath(Path().apply { moveTo(q(-14f, -26f + baja)); lineTo(q(-24f, -40f + baja)); lineTo(q(-20f, -24f + baja)); close() }, sombra)
        drawPath(cuerpo, medio)
        clipPath(cuerpo) { drawRect(Brush.verticalGradient(listOf(luz, medio, sombra), q(0f, -36f + baja).y, q(0f, -10f + baja).y), q(-30f, -40f + baja), Size(60f * u, 32f * u)) }
        // El ala, una raya más oscura.
        drawLine(sombra, q(-10f, -22f + baja), q(6f, -20f + baja), 2f * u, StrokeCap.Round)
        // La cabeza: alta, o abajo picoteando.
        val cabeza = when (gesto) { 1 -> q(18f, -10f); 2 -> q(14f, -30f + baja); else -> q(14f, -40f) }
        drawLine(medio, q(10f, -28f + baja), cabeza, 5f * u, StrokeCap.Round)
        drawCircle(medio, 4.4f * u, cabeza)
        drawCircle(p.medio(C.LADRILLO, 0.08f), 2.2f * u, cabeza + Offset(0f, -4f * u))
        drawLine(p.medio(C.ESPIGA, 0.08f), cabeza + Offset(3f * u * mira, 0f), cabeza + Offset(7f * u * mira, 1f * u), 1.6f * u)
        if (v.noche > 0.3f) drawPath(cuerpo, C.LUNA.copy(alpha = 0.3f * v.noche), style = Stroke(1.2f * u))
    }

    /** El gallo: más alto, con la cola en hoz verde negra, la gola dorada y la cresta grande. */
    private fun DrawScope.gallo(v: VistaColonos, e: Float, n: Float, mira: Float) {
        val pie = SitioColonos.s(e, n); val u = SitioColonos.k(e, n) / 100f * 1.25f
        fun q(x: Float, y: Float) = Offset(pie.x + x * u * mira, pie.y + y * u)
        val p = pincel(v, e, n)
        val pluma = Color(0xFF7A3A20); val cola = Color(0xFF1F2A26); val gola = lerp(C.ESPIGA, C.OXIDO, 0.3f)
        suelo(v, pie, 44f * u, 44f * u)
        for (x in listOf(-3f, 6f)) drawLine(p.medio(C.ESPIGA, 0.08f), q(x, -16f), q(x + 1f, 0f), 1.8f * u, StrokeCap.Round)
        // La cola en hoz: tres plumas largas que caen.
        for ((i, alto) in listOf(-54f, -48f, -42f).withIndex()) drawPath(Path().apply {
            moveTo(q(-14f, -30f)); cubicTo(q(-24f, alto), q(-38f, alto + 2f), q(-36f - i * 3f, -24f + i * 3f))
        }, p.medio(lerp(cola, Color(0xFF2E5A44), 0.3f * i), 0.08f), style = Stroke(3.2f * u, cap = StrokeCap.Round))
        val cuerpo = Path().apply {
            moveTo(q(-18f, -30f)); cubicTo(q(-10f, -42f), q(10f, -40f), q(14f, -32f))
            cubicTo(q(18f, -22f), q(10f, -14f), q(-2f, -14f)); cubicTo(q(-14f, -14f), q(-20f, -22f), q(-18f, -30f)); close()
        }
        drawPath(cuerpo, Brush.verticalGradient(listOf(p.luz(pluma, 0.08f), p.medio(pluma, 0.08f), p.sombra(cola, 0.08f)), q(0f, -42f).y, q(0f, -14f).y))
        // El cuello con la gola dorada y la cabeza alta.
        val cabeza = q(14f, -50f)
        drawLine(p.luz(gola, 0.08f), q(8f, -34f), cabeza, 7f * u, StrokeCap.Round)
        drawCircle(p.medio(pluma, 0.08f), 4.6f * u, cabeza)
        for (i in 0..2) drawCircle(p.medio(C.LADRILLO, 0.08f), 2.2f * u, cabeza + Offset((-3f + 3f * i) * u * mira, -5f * u))
        drawCircle(p.medio(C.LADRILLO, 0.08f), 1.8f * u, cabeza + Offset(3f * u * mira, 5f * u))
        drawLine(p.medio(C.ESPIGA, 0.08f), cabeza + Offset(3f * u * mira, 0f), cabeza + Offset(8f * u * mira, 1f * u), 1.8f * u)
    }

    // ---------------------------------------------------------------- El perro

    /** Dónde está el perro y si está echado: junto a la fogata de día y con el fuego; si no, en el portón; con lluvia, bajo un alero. */
    private fun perro(v: VistaColonos): Triple<Float, Float, Boolean>? {
        if (v.asedio && v.noche > 0.5f) return null
        val f = HorasColonos.fogata(v.m)
        val lluvia = v.clima == Clima.LLUVIA || v.clima == Clima.TORMENTA
        return when {
            lluvia -> Triple(11.9f, 4.8f, true)
            f == HorasColonos.Fogata.BRASAS || f == HorasColonos.Fogata.LLAMAS || f == HorasColonos.Fogata.GRANDE -> Triple(6.1f, 1.3f, true)
            v.noche > 0.5f -> Triple(16.4f, 6.6f, true)
            v.m.hacer == Hacer.TRABAJO -> Triple(6.2f, 4.0f, false)
            else -> Triple(11.0f, 3.1f, true)
        }
    }

    /** El perro del pueblo, pardo con el lomo oscuro: de pie o echado con la cabeza alta y las orejas medio caídas. */
    private fun DrawScope.perro(v: VistaColonos, e: Float, n: Float, echado: Boolean) {
        val pie = SitioColonos.s(e, n); val u = SitioColonos.k(e, n) / 100f * 1.15f
        val mira = if (echado) 1f else -1f
        fun q(x: Float, y: Float) = Offset(pie.x + x * u * mira, pie.y + y * u)
        val p = pincel(v, e, n); val luz = p.luz(PERRO, 0.08f); val medio = p.medio(PERRO, 0.08f); val sombra = p.sombra(lerp(PERRO, C.NEGRA, 0.35f), 0.08f)
        suelo(v, pie, 90f * u, if (echado) 30f * u else 60f * u)
        val baja = if (echado) 32f else 0f
        if (!echado) for ((x, lejos) in listOf(-28f to true, 26f to true, -34f to false, 32f to false))
            drawLine(if (lejos) sombra else medio, q(x, -36f), q(x + 2f, 0f), 6f * u, StrokeCap.Round)
        else drawLine(medio, q(30f, -6f), q(52f, -3f), 6f * u, StrokeCap.Round)
        val cuerpo = Path().apply {
            moveTo(q(-40f, -50f + baja)); cubicTo(q(-20f, -58f + baja), q(20f, -58f + baja), q(36f, -52f + baja))
            cubicTo(q(44f, -44f + baja), q(40f, -32f + baja), q(30f, -30f + baja)); cubicTo(q(10f, -28f + baja), q(-26f, -28f + baja), q(-38f, -32f + baja))
            cubicTo(q(-46f, -36f + baja), q(-46f, -46f + baja), q(-40f, -50f + baja)); close()
        }
        // La cola, baja y curvada.
        drawPath(Path().apply { moveTo(q(-40f, -46f + baja)); cubicTo(q(-54f, -44f + baja), q(-60f, -30f + baja), q(-56f, -20f + baja * 0.8f)) }, sombra, style = Stroke(5f * u, cap = StrokeCap.Round))
        drawPath(cuerpo, medio)
        clipPath(cuerpo) { drawRect(Brush.verticalGradient(listOf(sombra, luz.copy(alpha = 0.4f), medio, sombra), q(0f, -58f + baja).y, q(0f, -28f + baja).y), q(-60f, -60f + baja), Size(120f * u, 34f * u)) }
        if (echado) {
            // El anca recogida, con la pata de atrás doblada debajo, y la mano de atrás asomando: así se lee perro echado.
            drawOval(medio, q(-34f, -26f), Size(34f * u, 24f * u))
            drawPath(Path().apply { moveTo(q(-30f, -20f)); cubicTo(q(-22f, -28f), q(-10f, -24f), q(-8f, -12f)) }, sombra, style = Stroke(2f * u, cap = StrokeCap.Round))
            drawLine(medio, q(-14f, -6f), q(4f, -3f), 6f * u, StrokeCap.Round)
        }
        // El cuello y la cabeza alta, el hocico y la oreja.
        val c = q(44f, -70f + baja * 0.8f)
        drawLine(medio, q(32f, -48f + baja), c, 13f * u, StrokeCap.Round)
        drawCircle(medio, 9f * u, c)
        drawPath(Path().apply { moveTo(c + Offset(4f * u * mira, -2f * u)); lineTo(c + Offset(20f * u * mira, 3f * u)); lineTo(c + Offset(18f * u * mira, 8f * u)); lineTo(c + Offset(3f * u * mira, 7f * u)); close() }, luz)
        drawCircle(p.medio(C.NEGRA, 0.08f), 2f * u, c + Offset(19f * u * mira, 4f * u))
        drawPath(Path().apply { moveTo(c + Offset(-4f * u * mira, -6f * u)); lineTo(c + Offset(-8f * u * mira, -16f * u)); lineTo(c + Offset(2f * u * mira, -9f * u)); close() }, sombra)
        // De noche, la luna solo en el lomo (un filo arriba, no un contorno).
        if (v.noche > 0.3f) drawPath(Path().apply { moveTo(q(-38f, -50f + baja)); cubicTo(q(-20f, -58f + baja), q(20f, -58f + baja), q(36f, -52f + baja)) }, C.LUNA.copy(alpha = 0.35f * v.noche), style = Stroke(2f * u, cap = StrokeCap.Round))
    }

    // ---------------------------------------------------------------- La mula

    /**
     * La mula, de lado, atada a su estaca: el cuerpo de caballo con la cabeza larga, **las orejas largas**, la crin corta y
     * tiesa, la cola de vaca con su borla, el morro y la barriga claros, los cascos chicos. Con la cabeza algo baja,
     * dormitando de pie. Pelo pardo oscuro, con el lomo tocado por el sol o por la luna.
     */
    private fun DrawScope.mula(v: VistaColonos, e: Float, n: Float) {
        val pie = SitioColonos.s(e, n); val u = SitioColonos.k(e, n) / 100f * 1.1f; val mira = -1f
        fun q(x: Float, y: Float) = Offset(pie.x + x * u * mira, pie.y + y * u)
        val p = pincel(v, e, n); val pelo = C.MULA
        val luz = p.luz(lerp(pelo, C.ESPIGA, 0.25f), 0.08f); val medio = p.medio(pelo, 0.08f); val sombra = p.sombra(pelo, 0.08f)
        val claro = p.medio(lerp(pelo, C.GACETA, 0.55f), 0.08f)
        suelo(v, pie, 200f * u, 140f * u)
        // La estaca y la soga.
        val estaca = q(-120f, 0f)
        drawLine(p.medio(C.TABLA_OSC, 0.08f), estaca, estaca + Offset(0f, -60f * u), 5f * u)
        drawPath(Path().apply { moveTo(estaca + Offset(0f, -50f * u)); cubicTo(q(-110f, -20f), q(-100f, -40f), q(-92f, -96f)) }, p.medio(C.GACETA, 0.08f), style = Stroke(1.5f * u))
        // Las patas: las del otro lado, más oscuras; cascos negros.
        for ((x, lejos) in listOf(-55f to true, 50f to true, -62f to false, 58f to false)) {
            val col = if (lejos) sombra else medio
            drawLine(col, q(x, -80f), q(x + 2f, -28f), 11f * u, StrokeCap.Round)
            drawLine(col, q(x + 2f, -28f), q(x + 1f, -5f), 7f * u, StrokeCap.Round)
            drawLine(p.medio(C.NEGRA, 0.08f), q(x - 3f, -3f), q(x + 6f, -3f), 6f * u)
        }
        // La cola de vaca, con su borla.
        drawPath(Path().apply { moveTo(q(70f, -128f)); cubicTo(q(82f, -118f), q(84f, -90f), q(80f, -62f)) }, sombra, style = Stroke(4f * u, cap = StrokeCap.Round))
        drawOval(sombra, q(86f, -66f) + Offset(-5f * u, -10f * u), Size(10f * u, 22f * u))
        // El cuerpo.
        val cuerpo = Path().apply {
            moveTo(q(-62f, -128f)); cubicTo(q(-30f, -136f), q(40f, -138f), q(68f, -130f))
            cubicTo(q(82f, -124f), q(80f, -94f), q(66f, -84f)); cubicTo(q(30f, -74f), q(-30f, -74f), q(-60f, -82f))
            cubicTo(q(-76f, -90f), q(-76f, -120f), q(-62f, -128f)); close()
        }
        drawPath(cuerpo, medio)
        clipPath(cuerpo) {
            drawRect(Brush.verticalGradient(0f to luz, 0.4f to luz.copy(alpha = 0f), 0.7f to claro.copy(alpha = 0f), 1f to claro, startY = q(0f, -138f).y, endY = q(0f, -74f).y), q(-90f, -140f), Size(180f * u, 70f * u))
            drawRect(Brush.horizontalGradient(listOf(sombra.copy(alpha = 0.5f), Color.Transparent), q(80f, 0f).x, q(40f, 0f).x), q(-90f, -140f), Size(180f * u, 70f * u))
        }
        // El cuello que baja y la cabeza larga, con el morro claro y las orejas largas.
        val nuca = q(-92f, -132f); val morro = q(-126f, -92f)
        val cuello = Path().apply { moveTo(q(-56f, -128f)); cubicTo(q(-70f, -140f), q(-86f, -142f), nuca); lineTo(q(-102f, -110f)); cubicTo(q(-90f, -100f), q(-70f, -94f), q(-58f, -96f)); close() }
        drawPath(cuello, medio)
        drawPath(Path().apply { moveTo(q(-58f, -128f)); cubicTo(q(-70f, -138f), q(-84f, -140f), nuca) }, sombra, style = Stroke(6f * u, cap = StrokeCap.Round))
        val cabeza = Path().apply { moveTo(nuca + Offset(0f, -4f * u)); cubicTo(q(-104f, -126f), q(-122f, -104f), morro + Offset(0f, -6f * u)); cubicTo(morro + Offset(-4f * u * mira, 4f * u), morro + Offset(6f * u * mira, 10f * u), q(-112f, -88f)); cubicTo(q(-104f, -100f), q(-96f, -112f), nuca + Offset(6f * u * mira, 8f * u)); close() }
        drawPath(cabeza, medio)
        drawOval(claro, morro + Offset(-8f * u, -6f * u), Size(14f * u, 12f * u))
        drawCircle(p.medio(C.NEGRA, 0.08f), 2.4f * u, q(-104f, -118f))
        for ((dx, col) in listOf(4f to sombra, -4f to medio)) drawPath(Path().apply { moveTo(nuca + Offset(dx * u, 0f)); cubicTo(nuca + Offset((dx - 4f) * u * mira, -14f * u), nuca + Offset((dx + 6f) * u * mira, -28f * u), nuca + Offset((dx + 10f) * u * mira, -34f * u)); cubicTo(nuca + Offset((dx + 12f) * u * mira, -24f * u), nuca + Offset((dx + 8f) * u * mira, -10f * u), nuca + Offset((dx + 8f) * u * mira, 2f * u)); close() }, col)
        // La crin corta y tiesa.
        for (i in 0 until 7) { val a = q(-60f - i * 4.6f, -130f - i * 1.4f); drawLine(sombra, a, a + Offset(1.5f * u * mira, -6f * u), 2.2f * u) }
        if (v.noche > 0.3f) drawPath(Path().apply { moveTo(q(-62f, -128f)); cubicTo(q(-30f, -136f), q(40f, -138f), q(68f, -130f)) }, C.LUNA.copy(alpha = 0.45f * v.noche), style = Stroke(2.5f * u, cap = StrokeCap.Round))
    }
}
