package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.cubicTo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.lineTo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.moveTo
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Frente exterior: **un gallardete de señales del puerto**, de los que cuelgan olvidados en el desguace. No es una bandera
 * de la red: la red es clandestina y no ondea ninguna. Es de lona gastada en óxido y hueso, izado en su driza como se izan
 * las señales (la vaina con sus ojetes de latón, amarrada a la cuerda por arriba y por abajo) y caído de lado por la calma
 * del astillero: por eso no cuelga de una barra, como las demás banderitas, sino de una cuerda. Alguien le ha pintado
 * encima, con plantilla, la marca de la red.
 *
 * **Al mantener el dedo, la lona recobra su color desde la punta, y la marca se va haciendo en cinco etapas**, las de la
 * historia de Tadeo (`AnioG9.kt`), una por cada quinto de [Banderita.dibujar]:
 * 1. **el reclutamiento** (24 de febrero, primera temporada): el punto, la célula;
 * 2. **las misiones** (segunda temporada: la cresta en julio, el tren en septiembre): el aro alrededor, entero, la red;
 * 3. **la caída** (24 de junio y 2 de octubre, tercera): el aro se quema arriba a la derecha y se rompe;
 * 4. **la fuga** (9 de julio, cuarta): por la rotura se escapa el primer trazo;
 * 5. **el golpe** (29 de junio, quinta): salen los otros dos y los tres se encienden.
 *
 * Vacío es la lona desteñida, con la marca apenas insinuada; lleno, que es como sale en Hoy los días especiales, la marca
 * completa: el emblema de todo el tema (`TrazosFrente.emblemaRed`), el aro roto con la célula y la chispa que se escapa.
 *
 * **[Diseño propio]**: el tema de pixel no tiene banderita. Sin letras ni cifras, sin insignia de nadie, sin ave, sin
 * engrane y sin rayo. Los colores son los del cuadro ([ColorFrente]).
 */
internal object BanderitaFrente : Banderita {
    private val OXIDO = Color(0xFFB9541C)
    private val OXIDO_HONDO = Color(0xFF743A22)
    private val HUESO = Color(0xFFEFE6D2)
    private val HUESO_SOMBRA = Color(0xFFB9A88A)
    private val VAINA = Color(0xFFD8CBB0)
    private val LATON = Color(0xFFC79A4B)
    private val LATON_LUZ = Color(0xFFF1D89A)
    private val CUERDA = Color(0xFF9B7B52)
    private val CUERDA_LUZ = Color(0xFFD9BE8E)
    private val CUERDA_OSC = Color(0xFF4E3A2A)
    private val BORDE = Color(0xFF2E1B16)
    private val QUEMADO = Color(0xFF26150F)
    private val AMBAR = Color(0xFFFFC04A)
    private val AMBAR_CLARO = Color(0xFFFFF0B8)

    /** La driza baja por la izquierda; el gallardete, amarrado a ella de [ALTO_VAINA] a [BAJO_VAINA], cae hacia la derecha. */
    private const val DRIZA = 2.7f
    private const val ALTO_VAINA = 3.4f
    private const val BAJO_VAINA = 23.6f

    /** El camino del gallardete, de la vaina a la punta: sale de lado, se vence hacia abajo y el aire le levanta la punta. */
    private val EJE = listOf(Offset(3.4f, 13.5f), Offset(13.5f, 10f), Offset(14.2f, 26f), Offset(23.4f, 35.2f))
    private const val PASOS = 26

    /** El centro de la marca y el radio de su aro. */
    private val MARCA = Offset(11.4f, 14.2f)
    private const val ARO = 4.35f

    override fun DrawScope.dibujar(lleno: Float) {
        val k = size.width / Banderita.ANCHO
        scale(k, k, Offset.Zero) { gallardete(lleno.coerceIn(0f, 1f)) }
    }

    private fun eje(u: Float): Offset {
        val v = 1f - u
        return EJE[0] * (v * v * v) + EJE[1] * (3f * v * v * u) + EJE[2] * (3f * v * u * u) + EJE[3] * (u * u * u)
    }

    /** Hacia el canto de arriba (el de fuera de la curva), a lo ancho de la lona en [u]. En la vaina, a plomo: va cosida a la driza. */
    private fun ancho(u: Float): Offset {
        val a = eje((u - 0.01f).coerceAtLeast(0f)); val b = eje((u + 0.01f).coerceAtMost(1f)); val d = b - a
        val l = sqrt(d.x * d.x + d.y * d.y).coerceAtLeast(0.0001f); val t = (u / 0.5f).coerceIn(0f, 1f).let { it * it * (3f - 2f * it) }
        val n = lerp(Offset(0f, -1f), Offset(d.y / l, -d.x / l), t); val m = sqrt(n.x * n.x + n.y * n.y).coerceAtLeast(0.0001f)
        return n / m
    }

    /** La mitad del ancho: diez en la vaina y dos en la punta, con la ondulación de la lona. */
    private fun mitad(u: Float) = 10f + (2.1f - 10f) * (u * 0.6f + 0.4f * u * u) + 0.3f * sin(u * 11f) * u

    /** El punto de la lona a [u] del camino y a [h] de lo ancho: 1 el canto de arriba, −1 el de abajo. */
    private fun en(u: Float, h: Float): Offset = eje(u) + ancho(u) * (mitad(u) * h)

    /** La lona de [u0] a [u1]. */
    private fun tramo(u0: Float, u1: Float, holgura: Float = 1f): Path = Path().apply {
        for (i in 0..PASOS) { val q = en(u0 + (u1 - u0) * i / PASOS, holgura); if (i == 0) moveTo(q) else lineTo(q) }
        for (i in PASOS downTo 0) lineTo(en(u0 + (u1 - u0) * i / PASOS, -holgura))
        close()
    }

    /** La lona entera, con la punta deshilachada: sus jirones. */
    private fun lona(): Path = Path().apply {
        for (i in 0..PASOS) { val q = en(0.97f * i / PASOS, 1f); if (i == 0) moveTo(q) else lineTo(q) }
        for ((h, u) in listOf(0.7f to 1f, 0.3f to 0.92f, 0.1f to 0.98f, -0.2f to 0.93f, -0.6f to 1f)) lineTo(en(u, h))
        for (i in PASOS downTo 0) {
            lineTo(en(0.95f * i / PASOS, -1f))
            // Un rasgón chico en el canto de abajo, donde se engancha.
            if (i == 14) lineTo(en(0.95f * 13.6f / PASOS, -0.78f))
        }
        close()
    }

    private fun DrawScope.gallardete(lleno: Float) {
        val lona = lona()
        driza(detras = true)
        // La sombra que lo despega del cielo, y el canto oscuro de la lona (sobre la nieve, el hueso se perdería sin él).
        drawPath(Path().apply { addPath(lona, Offset(0.9f, 1.1f)) }, Color.Black.copy(alpha = 0.2f))
        drawPath(lona, BORDE.copy(alpha = 0.55f), style = Stroke(0.9f))
        val color = (lleno * 1.12f - 0.06f)
        drawPath(lona, tenida(HUESO, HUESO_SOMBRA, color, 1f))
        clipPath(lona) {
            // Las franjas: el paño ancho de óxido con la marca, la franja de hueso y la punta de óxido.
            franja(0f, 0.57f, color); franja(0.76f, 1f, color)
            pliegues()
            marca(lleno)
            desgaste()
        }
        vaina()
        driza(detras = false)
    }

    /** El color de la lona: desteñido por el sol y la sal, o el suyo cuando ya le ha llegado ([cuanto], de 0 a 1). */
    private fun tenida(color: Color, gastado: Color, cuanto: Float, tope: Float) = lerp(gastado, color, cuanto.coerceIn(0f, 1f) * tope)

    /** Una franja de óxido de [u0] a [u1]. Recobra el color desde la punta: lo que queda por encima de lo lleno sigue desteñido. */
    private fun DrawScope.franja(u0: Float, u1: Float, color: Float) {
        val gastado = lerp(OXIDO, Color(0xFFC4BCA8), 0.78f)
        val n = 22
        for (i in 0 until n) {
            val a = u0 + (u1 - u0) * i / n; val b = u0 + (u1 - u0) * (i + 1) / n
            val llega = ((color - (1f - b)) / 0.16f).coerceIn(0f, 1f)
            drawPath(tramo(a, (b + 0.006f).coerceAtMost(1f), 1.08f), lerp(gastado, OXIDO, llega))
        }
    }

    /**
     * Los pliegues: la lona cuelga de la esquina de arriba, y de ahí salen los dobleces, que se abren y bajan hacia la
     * punta. La luz da arriba, en lo de fuera de la curva; lo de dentro queda en sombra, y más donde se vence.
     */
    private fun DrawScope.pliegues() {
        drawRect(Brush.linearGradient(listOf(Color(0xFFFFF2D6).copy(alpha = 0.34f), Color.Transparent, QUEMADO.copy(alpha = 0.42f)), Offset(15f, 2f), Offset(8f, 27f)), Offset(-2f, -2f), Size(32f, 46f))
        for ((h0, h1, fuerza) in listOf(Triple(0.72f, 0.36f, 0.5f), Triple(0.34f, -0.24f, 0.62f), Triple(-0.5f, -0.6f, 0.45f))) {
            for ((corre, grueso, tinte) in listOf(Triple(0f, 1.9f, QUEMADO.copy(alpha = 0.16f * fuerza)), Triple(0f, 0.9f, QUEMADO.copy(alpha = 0.34f * fuerza)), Triple(0.16f, 0.8f, Color(0xFFFFF2D6).copy(alpha = 0.4f * fuerza)))) {
                val p = Path()
                for (i in 0..16) { val t = i / 16f; val u = 0.3f + 0.7f * t; val q = en(u, h0 + (h1 - h0) * t + corre); if (i == 0) p.moveTo(q) else p.lineTo(q) }
                drawPath(p, tinte, style = Stroke(grueso, cap = StrokeCap.Round))
            }
        }
        // Donde se vence, el doblez grande.
        drawCircle(Brush.radialGradient(listOf(QUEMADO.copy(alpha = 0.3f), Color.Transparent), en(0.62f, -0.7f), 6.5f), 6.5f, en(0.62f, -0.7f))
    }

    /** Lo gastado: el chorreo de óxido de los ojetes, la costura entre franjas, un remiendo y la sal. */
    private fun DrawScope.desgaste() {
        for ((y, largo) in listOf(6.2f to 4.2f, 14.6f to 3f)) drawLine(Brush.linearGradient(listOf(OXIDO_HONDO.copy(alpha = 0.6f), Color.Transparent), Offset(5.4f, y), Offset(5.9f, y + largo)), Offset(5.4f, y), Offset(5.9f, y + largo), 0.8f, StrokeCap.Round)
        for (u in listOf(0.57f, 0.76f)) drawLine(OXIDO_HONDO.copy(alpha = 0.55f), en(u, 1.1f), en(u, -1.1f), 0.35f)
        // El remiendo de hueso, cosido a la punta.
        val r = Path().apply { moveTo(en(0.81f, 0.55f)); lineTo(en(0.815f, -0.35f)); lineTo(en(0.885f, -0.25f)); lineTo(en(0.88f, 0.65f)); close() }
        drawPath(r, VAINA.copy(alpha = 0.85f)); drawPath(r, OXIDO_HONDO.copy(alpha = 0.5f), style = Stroke(0.25f))
        for ((x, y, d) in listOf(Triple(8f, 21.6f, 0.4f), Triple(15.4f, 24.2f, 0.35f), Triple(9f, 5.4f, 0.3f), Triple(17f, 12.6f, 0.35f))) drawCircle(HUESO.copy(alpha = 0.3f), d, Offset(x, y))
    }

    // ---------------------------------------------------------------- La marca, por etapas

    /** Un punto de la marca, en radios del aro y a [g] grados (90 es arriba), sobre la lona: sigue la caída del paño. */
    private fun q(g: Float, r: Float): Offset {
        val a = (g * PI / 180f).toFloat(); val x = r * cos(a) * ARO; val y = -r * sin(a) * ARO
        return MARCA + Offset(x * 0.98f, y + 0.012f * (x + 4f) * (x + 4f) * (if (x > -4f) 1f else 0f))
    }

    /** Cuánto va de la etapa [i] (de 0 a 4): cada una se hace en su quinto de lo lleno. */
    private fun etapa(lleno: Float, i: Int) = (lleno * 5f - i).coerceIn(0f, 1f)

    private fun arco(desde: Float, hasta: Float): Path = Path().apply { val n = 30; for (i in 0..n) { val p = q(desde + (hasta - desde) * i / n, 1f); if (i == 0) moveTo(p) else lineTo(p) } }

    private fun DrawScope.marca(lleno: Float) {
        val recluta = etapa(lleno, 0); val misiones = etapa(lleno, 1); val caida = etapa(lleno, 2); val fuga = etapa(lleno, 3); val golpe = etapa(lleno, 4)
        // Vacío: la marca lavada, apenas una sombra en la lona.
        val lavada = OXIDO_HONDO.copy(alpha = 0.16f)
        drawPath(arco(90f, 370f), lavada, style = Stroke(1.5f, cap = StrokeCap.Round)); drawCircle(lavada, 1.5f, MARCA)
        val pintura = HUESO; val sombra = QUEMADO.copy(alpha = 0.35f)
        // 3. La quemadura, arriba a la derecha: un ruedo negro que se come el aro.
        if (caida > 0f) {
            val c = q(50f, 1.08f)
            drawCircle(Brush.radialGradient(0f to QUEMADO.copy(alpha = 0.95f * caida), 0.55f to QUEMADO.copy(alpha = 0.72f * caida), 1f to Color.Transparent, center = c, radius = 4.6f), 4.6f, c)
        }
        // 2. El aro: se pinta entero, desde arriba y hacia la izquierda; con la caída se le abre el hueco.
        if (misiones > 0f) {
            val hueco = 40f * caida
            val desde = 50f + hueco; val hasta = 410f - hueco
            val aro = arco(desde, desde + (hasta - desde) * misiones)
            drawPath(Path().apply { addPath(aro, Offset(0.25f, 0.45f)) }, sombra, style = Stroke(1.7f, cap = StrokeCap.Round))
            drawPath(aro, pintura, style = Stroke(1.55f, cap = StrokeCap.Round))
        }
        // 1. El punto: la célula.
        if (recluta > 0f) { drawCircle(sombra, 1.75f * recluta, MARCA + Offset(0.25f, 0.4f)); drawCircle(pintura, 1.65f * recluta, MARCA) }
        // 4 y 5. La chispa: un trazo se escapa por la rotura; después, los otros dos, y los tres se encienden.
        if (fuga > 0f) {
            if (golpe > 0f) { val c = q(50f, 1.1f); drawCircle(Brush.radialGradient(listOf(AMBAR.copy(alpha = 0.42f * golpe), AMBAR.copy(alpha = 0.16f * golpe), Color.Transparent), c, 6.6f), 6.6f, c) }
            rayo(50f, 0.56f, 1.74f, fuga, golpe)
            if (golpe > 0f) { rayo(80f, 0.72f, 1.46f, golpe, golpe); rayo(20f, 0.72f, 1.46f, golpe, golpe) }
        }
    }

    /** Un trazo de la chispa, recto, del centro hacia fuera. [sale]: cuánto ha salido; [luz]: cuánto se ha encendido. */
    private fun DrawScope.rayo(g: Float, r0: Float, r1: Float, sale: Float, luz: Float) {
        val a = q(g, r0); val b = q(g, r0 + (r1 - r0) * sale)
        drawLine(QUEMADO.copy(alpha = 0.4f), a + Offset(0.2f, 0.4f), b + Offset(0.2f, 0.4f), 1.4f, StrokeCap.Round)
        drawLine(lerp(HUESO, AMBAR, luz), a, b, 1.3f, StrokeCap.Round)
        if (luz > 0f) drawLine(AMBAR_CLARO.copy(alpha = 0.9f * luz), a, b, 0.5f, StrokeCap.Round)
    }

    // ---------------------------------------------------------------- La driza y la vaina

    /** La driza: baja recta desde fuera del cuadro. Detrás de la lona, la cuerda; delante, los dos cabos que la amarran y el rabo suelto. */
    private fun DrawScope.driza(detras: Boolean) {
        fun x(y: Float) = DRIZA + 0.35f * sin(y * 0.09f)
        if (detras) {
            val p = Path().apply { for (i in 0..20) { val y = 35f * i / 20f; if (i == 0) moveTo(x(y), y) else lineTo(x(y), y) } }
            drawPath(p, CUERDA_OSC, style = Stroke(1.35f, cap = StrokeCap.Round)); drawPath(p, CUERDA, style = Stroke(0.85f, cap = StrokeCap.Round))
            // El trenzado.
            for (i in 0..22) { val y = 0.4f + i * 1.55f; if (y < 34.6f) drawLine(CUERDA_LUZ.copy(alpha = 0.8f), Offset(x(y) - 0.35f, y + 0.35f), Offset(x(y) + 0.35f, y - 0.35f), 0.32f, StrokeCap.Round) }
            // El nudo del rabo y sus hebras.
            val fin = Offset(x(35f), 35f)
            for (d in listOf(-0.9f, 0f, 0.9f)) drawLine(CUERDA, fin, fin + Offset(d, 2.9f - abs(d) * 0.5f), 0.4f, StrokeCap.Round)
            drawCircle(CUERDA_OSC, 1.25f, fin); drawCircle(CUERDA, 0.95f, fin); drawCircle(CUERDA_LUZ, 0.35f, fin + Offset(-0.25f, -0.3f))
        } else for (y in listOf(ALTO_VAINA + 0.9f, BAJO_VAINA - 0.9f)) {
            // El cabo que pasa por el ojete y da la vuelta a la driza.
            for (d in listOf(-0.5f, 0.5f)) { drawLine(CUERDA_OSC, Offset(x(y) - 0.9f, y + d - 0.3f), Offset(5.2f, y + d * 0.4f), 1.05f, StrokeCap.Round); drawLine(CUERDA_LUZ, Offset(x(y) - 0.9f, y + d - 0.3f), Offset(5.2f, y + d * 0.4f), 0.6f, StrokeCap.Round) }
        }
    }

    /** La vaina: la tira de lona doble del canto de la driza, con su pespunte y sus ojetes de latón. */
    private fun DrawScope.vaina() {
        val v = Path().apply { moveTo(3.5f, ALTO_VAINA - 0.1f); lineTo(6.2f, ALTO_VAINA + 0.1f); cubicTo(5.9f, 10f, 6.5f, 17f, 6.1f, BAJO_VAINA + 0.2f); lineTo(3.4f, BAJO_VAINA + 0.1f); close() }
        drawPath(v, BORDE.copy(alpha = 0.5f), style = Stroke(0.7f)); drawPath(v, VAINA)
        clipPath(v) { drawRect(Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.3f), Color.Transparent, QUEMADO.copy(alpha = 0.3f)), 3.4f, 6.3f), Offset(3f, 0f), Size(4f, 30f)) }
        for (i in 0..11) { val y = 4.6f + i * 1.6f; drawLine(CUERDA_OSC.copy(alpha = 0.5f), Offset(5.75f, y), Offset(5.75f, y + 0.8f), 0.22f) }
        for (y in listOf(ALTO_VAINA + 1.3f, (ALTO_VAINA + BAJO_VAINA) / 2f, BAJO_VAINA - 1.1f)) { drawCircle(BORDE, 1.0f, Offset(4.75f, y)); drawCircle(LATON, 0.82f, Offset(4.75f, y)); drawCircle(LATON_LUZ, 0.34f, Offset(4.5f, y - 0.3f)); drawCircle(BORDE, 0.36f, Offset(4.8f, y + 0.05f)) }
    }
}
