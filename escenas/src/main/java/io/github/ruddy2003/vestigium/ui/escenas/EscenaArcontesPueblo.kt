package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.LuzArcontes.columna
import io.github.ruddy2003.vestigium.ui.escenas.LuzArcontes.punto
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.a
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.cerrado
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.suave
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Pincel
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.llama
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.resplandor
import io.github.ruddy2003.vestigium.vidas.Azar
import kotlin.math.sin

/**
 * Magdala: casas de piedra negra y de adobe en tres cuartos y en fuga (cada una con su cara de luz y su cara de sombra),
 * azoteas con ropa y redes, una escalera de fuera, higueras, el humo de las cocinas y la torre: un cubo ancho de sillares
 * negros junto al agua, algo más alto que las casas, con las hiladas de arriba más claras, sin luz arriba (no es faro ni atalaya); de noche, una
 * silueta con una lámpara en su puerta, abajo. Las lámparas se encienden una a una ([EscenaArcontes.lamparas]).
 */
internal object PuebloArcontes {
    /** Una casa: el pie de la esquina de delante a la izquierda, el ancho de la cara de delante, el alto, el fondo de la cara del lado. */
    class Casa(val x: Float, val y: Float, val ancho: Float, val alto: Float, val fondo: Float, val piedra: Boolean, val cosa: Int)

    private const val SUBE = 0.36f                                                // la fuga de las caras del lado, hacia el nordeste
    private const val ALZA = 1.7f                                                 // el alto de las casas, a escala de pintor (se leen a tamaño de teléfono)

    /** De atrás adelante. [Casa.cosa]: 0 nada, 1 ropa tendida, 2 redes, 3 higuera, 4 escalera de fuera. */
    val CASAS = listOf(
        Casa(164f, 120.6f, 9f, 4.6f, 5f, true, 0), Casa(176f, 119.9f, 8f, 5.8f, 5f, false, 1), Casa(188f, 119.6f, 10f, 4.2f, 6f, true, 2),
        Casa(202f, 119.3f, 8f, 6.2f, 5f, false, 0), Casa(213f, 119.7f, 9f, 4.4f, 5f, true, 3), Casa(225f, 120.2f, 7f, 5.2f, 4f, false, 0),
        Casa(158f, 125.2f, 12f, 6f, 6f, false, 3), Casa(173f, 124.3f, 11f, 8.2f, 6f, true, 1), Casa(188f, 123.8f, 10f, 5f, 6f, false, 4),
        Casa(201f, 124.1f, 12f, 7f, 7f, true, 2), Casa(216f, 125.1f, 9f, 5.4f, 5f, false, 1),
        Casa(163f, 131.2f, 13f, 7.6f, 7f, true, 4), Casa(179f, 130.3f, 12f, 6.2f, 7f, false, 2), Casa(194f, 129.8f, 12f, 8.4f, 6f, true, 1),
        Casa(208f, 130.8f, 10f, 6f, 5f, true, 0),
    )

    /** Las casas de la orilla del norte, al borde del agua, cada una con su doble en ella. */
    val ORILLERAS = listOf(Casa(252f, 125.5f, 8f, 4.6f, 4f, false, 2), Casa(262.5f, 124f, 9f, 5.4f, 5f, true, 1), Casa(274.5f, 122.9f, 7f, 4.2f, 4f, false, 3))

    /** La torre: pie de su esquina de delante, ancho, alto y fondo (más ancha y más alta que cualquier casa). */
    val TORRE = Casa(226.5f, 132f, 15f, 21f, 8f, true, 0)

    /** Las lámparas, en el orden en que se encienden: la primera, la de la puerta de la torre. */
    val LAMPARAS = listOf(
        Offset(231.6f, 130.4f), Offset(172f, 128.6f), Offset(186f, 127.6f), Offset(200f, 127.4f), Offset(213.5f, 128.6f), Offset(164f, 122.8f),
        Offset(180.5f, 122.2f), Offset(195f, 121.8f), Offset(207f, 121.9f), Offset(169f, 118.6f), Offset(194f, 117.6f), Offset(219f, 118.6f),
        Offset(255.4f, 123.6f), Offset(266.2f, 121.6f), Offset(276.6f, 121.2f),
    )

    /** Lo que se ve de la torre (la cara de delante y la del lado), para que lo alto siga al sol. */
    fun caraDeLaTorre(): List<Offset> {
        val (a, b, d) = esquinas(TORRE); val up = Offset(0f, -TORRE.alto)
        return listOf(a, b, d, d + up, b + up, a + up)
    }

    private fun esquinas(c: Casa): List<Offset> {
        val a = Offset(c.x, c.y); val b = Offset(c.x + c.ancho, c.y - c.ancho * 0.05f); val d = Offset(b.x + c.fondo, b.y - c.fondo * SUBE)
        return listOf(a, b, d)
    }

    fun DrawScope.pueblo(v: VistaArcontes) {
        playaNorte(v)
        with(BarcasArcontes) { deFuera(v) }
        for (c in CASAS) casa(v, c)
        for (c in ORILLERAS) casa(v, c)
        torre(v)
        humos(v)
    }

    /** La playa del norte, una franja de arena gris de la torre hacia la otra orilla, con su borde mojado. */
    private fun DrawScope.playaNorte(v: VistaArcontes) {
        val o = SitioArcontes.ORILLA.filter { it.x >= 238f && it.y < 135f }
        val forma = cerrado(o + listOf(Offset(330f, 119.8f), Offset(300f, 119.4f), Offset(240f, 120.5f)))
        drawPath(forma, v.p.arriba(ColorArcontes.ARENA, 0.7f))
        drawPath(suave(o), v.p.sombra(ColorArcontes.ARENA, 0.6f).a(0.7f), style = Stroke(0.6f))
    }

    /** Una casa en tres cuartos: la cara de delante, la del lado, la azotea con su pretil, un hueco o dos y su cosa. */
    private fun DrawScope.casa(v: VistaArcontes, c: Casa) {
        val (a, b, d) = esquinas(c)
        val alto = c.alto * ALZA
        val up = Offset(0f, -alto)
        val p = v.pincel(c.x + c.ancho / 2f, c.y)
        val lejos = 0.34f
        val propio = if (c.piedra) ColorArcontes.BASALTO else ColorArcontes.ADOBE
        drawPath(cerrado(listOf(a, b, b + up, a + up)), p.frente(propio, lejos))
        drawPath(cerrado(listOf(b, d, d + up, b + up)), p.lado(propio, lejos))
        // Piedra negra y adobe: las de adobe, sobre un zócalo de basalto; las de piedra, negras enteras con las juntas claras.
        if (c.piedra) {
            val junta = lerp(ColorArcontes.BASALTO, ColorArcontes.CALIZA, 0.4f)
            for (i in 1..3) { val z = Offset(0f, -alto * i / 4f); drawLine(p.frente(junta, lejos).a(0.5f), a + z, b + z, 0.35f); drawLine(p.lado(junta, lejos).a(0.5f), b + z, d + z, 0.35f) }
        } else {
            val zocalo = Offset(0f, -alto * 0.38f)
            drawPath(cerrado(listOf(a, b, b + zocalo, a + zocalo)), p.frente(ColorArcontes.BASALTO, lejos))
            drawPath(cerrado(listOf(b, d, d + zocalo, b + zocalo)), p.lado(ColorArcontes.BASALTO, lejos))
        }
        val pretil = if (c.piedra) lerp(ColorArcontes.BASALTO, ColorArcontes.CALIZA, 0.35f) else lerp(ColorArcontes.ADOBE, ColorArcontes.SAL, 0.3f)
        drawPath(cerrado(listOf(a + up, b + up, d + up, Offset(a.x + c.fondo, a.y - c.fondo * SUBE) + up)), p.arriba(pretil, lejos))
        // Los huecos: una puerta baja, un ventanuco.
        val hueco = lerp(ColorArcontes.BREA, v.l.tono(ColorArcontes.BREA), 0.5f)
        drawRect(hueco, Offset(a.x + c.ancho * 0.3f, a.y - alto * 0.4f), Size(1.6f, alto * 0.4f))
        drawRect(hueco, Offset(b.x + c.fondo * 0.45f, b.y - c.fondo * 0.45f * SUBE - alto * 0.7f), Size(1.1f, 1.3f))
        if (c.ancho > 9f) drawRect(hueco, Offset(a.x + c.ancho * 0.7f, a.y - alto * 0.75f), Size(1.1f, 1.3f))
        if (c.ancho >= 11f || c.alto >= 8f) cuarto(c, p, lejos, a + up, b - a, alto * 0.42f)
        cosa(v, c, p, a + up, b + up)
        if (EscenaArcontes.sucot(v.m) && c.cosa != 4) cabanaDeAzotea(v, c, p, a + up, b - a, alto)
    }

    /**
     * La cabaña de Sucot en la azotea, hecha para leerse pequeña: cuatro palos (los de atrás más cortos y en sombra), dentro
     * la sombra, y encima el techo de ramas, una tabla verde con su canto oscuro, que vuela un poco y deja asomar ramitas;
     * de noche, la lámpara dentro alumbra el techo por debajo.
     */
    private fun DrawScope.cabanaDeAzotea(v: VistaArcontes, c: Casa, p: Pincel, esquina: Offset, ab: Offset, altoCasa: Float) {
        val lejos = 0.32f; val fondo = Offset(c.fondo, -c.fondo * SUBE)
        fun q(s: Float, t: Float) = esquina + ab * s + fondo * t
        val h = (altoCasa * 0.55f).coerceIn(3.4f, 6f); val up = Offset(0f, -h)
        val palo = lerp(ColorArcontes.CEDRO, ColorArcontes.BREA, 0.35f); val rama = lerp(ColorArcontes.OLIVO, ColorArcontes.CEBADA, 0.35f)
        val noche = maxOf(v.noche, EscenaArcontes.oscuridad(v.m)); val encendida = noche >= 0.4f
        val fi = q(0.12f, 0.2f); val fd = q(0.62f, 0.2f); val ai = q(0.12f, 0.85f); val ad = q(0.62f, 0.85f)
        // Dentro: la sombra (o la lámpara), y los palos de atrás.
        val dentro = cerrado(listOf(fi, fd, fd + up, ai + up, ai))
        drawPath(dentro, if (encendida) lerp(p.sombra(rama, lejos), ColorArcontes.LLAMA, 0.5f * noche) else p.sombra(lerp(rama, ColorArcontes.BREA, 0.3f), lejos).a(0.75f))
        for (q0 in listOf(ai, ad)) drawLine(p.sombra(palo, lejos), q0, q0 + up, 0.5f)
        if (encendida) { resplandor(Offset((fi.x + fd.x) / 2f, fi.y - h * 0.45f), 5f, 0.7f * noche, ColorArcontes.LLAMA); drawCircle(lerp(ColorArcontes.LLAMA, Color.White, 0.5f).a(noche), 0.4f, Offset((fi.x + fd.x) / 2f, fi.y - h * 0.4f)) }
        // Los palos de delante.
        for (q0 in listOf(fi, fd)) { drawLine(p.lado(palo, lejos, alReves = true), q0, q0 + up + Offset(0f, -0.4f), 0.6f); drawLine(p.luz(palo, lejos).a(0.5f), q0 + Offset(-0.15f, 0f), q0 + up + Offset(-0.15f, 0f), 0.2f) }
        // El techo: la tabla de ramas, que vuela un poco por delante y por los lados; el canto oscuro y las ramitas que asoman.
        val vuela = 0.9f
        val t0 = fi + up + Offset(-vuela, 0.3f); val t1 = fd + up + Offset(vuela, 0.3f); val t2 = ad + up + Offset(vuela, 0f); val t3 = ai + up + Offset(-vuela, 0f)
        drawPath(cerrado(listOf(t0, t1, t1 + Offset(0f, 0.9f), t0 + Offset(0f, 0.9f))), if (encendida) lerp(p.sombra(rama, lejos), ColorArcontes.LLAMA, 0.55f * noche) else p.sombra(rama, lejos))
        drawPath(cerrado(listOf(t0, t1, t2, t3)), p.arriba(rama, lejos))
        val az = Azar((c.x * 10f).toLong())
        repeat(9) {
            val s = az.entre(0f, 1f); val base = Offset(t0.x + (t1.x - t0.x) * s, t0.y + (t1.y - t0.y) * s) + Offset(0f, az.entre(-1f, 0.6f))
            drawLine(p.medio(rama, lejos), base, base + Offset(az.entre(-1f, 1f), az.entre(-1.4f, -0.5f)), 0.45f, StrokeCap.Round)
            drawCircle(p.luz(rama, lejos).a(0.8f), az.entre(0.35f, 0.6f), base + Offset(az.entre(-0.8f, 0.8f), az.entre(-0.8f, 0f)))
        }
        for (k in 0..2) { val g = Offset(t0.x + (t1.x - t0.x) * (0.2f + 0.3f * k), t0.y + (t1.y - t0.y) * (0.2f + 0.3f * k) + 1.4f); drawCircle(lerp(ColorArcontes.VELA_ROJA, ColorArcontes.LLAMA, 0.2f).a(0.9f), 0.45f, g) }   // las granadas
    }

    /** El cuarto de arriba en la azotea (de [esquina], la de la azotea; [ab], la cara de delante entera), atrás a la derecha. */
    private fun DrawScope.cuarto(c: Casa, p: Pincel, lejos: Float, esquina: Offset, ab: Offset, alto: Float) {
        val fondo = Offset(c.fondo, -c.fondo * SUBE)
        fun q(s: Float, t: Float) = esquina + ab * s + fondo * t
        val up = Offset(0f, -alto)
        val propio = if (c.piedra) ColorArcontes.BASALTO else ColorArcontes.ADOBE
        drawPath(cerrado(listOf(q(0.5f, 0.35f), q(0.95f, 0.35f), q(0.95f, 0.35f) + up, q(0.5f, 0.35f) + up)), p.frente(propio, lejos))
        drawPath(cerrado(listOf(q(0.95f, 0.35f), q(0.95f, 0.9f), q(0.95f, 0.9f) + up, q(0.95f, 0.35f) + up)), p.lado(propio, lejos))
        drawPath(cerrado(listOf(q(0.5f, 0.35f) + up, q(0.95f, 0.35f) + up, q(0.95f, 0.9f) + up, q(0.5f, 0.9f) + up)), p.arriba(lerp(propio, ColorArcontes.SAL, 0.25f), lejos))
        drawRect(lerp(ColorArcontes.BREA, Color.Black, 0.2f), q(0.62f, 0.35f) + Offset(0f, -alto * 0.75f), Size(1f, alto * 0.75f))
    }

    /** Lo de cada azotea o pared: la ropa tendida, las redes, la higuera, la escalera de fuera. */
    private fun DrawScope.cosa(v: VistaArcontes, c: Casa, p: Pincel, arriba: Offset, arribaDer: Offset) {
        when (c.cosa) {
            1 -> for (i in 0..2) drawLine(p.medio(listOf(ColorArcontes.LINO, ColorArcontes.VELA_ROJA, ColorArcontes.CEDRO)[i], 0.4f), Offset(arriba.x + 1.5f + 2.6f * i, arriba.y - 2.2f), Offset(arriba.x + 1.5f + 2.6f * i, arriba.y - 0.6f), 1.6f)
            2 -> drawPath(Path().apply { moveTo(arriba.x + 1f, arriba.y - 0.5f); cubicTo(arriba.x + 3f, arriba.y - 2.6f, arribaDer.x - 3f, arribaDer.y - 2.6f, arribaDer.x - 1f, arribaDer.y - 0.5f) },
                p.medio(ColorArcontes.LINO, 0.45f).a(0.6f), style = Stroke(1.2f))
            3 -> { val q = Offset(arriba.x - 2.4f, arriba.y + 1.5f); mancha(q, 3.6f, 3f, p.medio(ColorArcontes.OLIVO, 0.4f), 0.95f); drawCircle(p.luz(ColorArcontes.OLIVO, 0.4f).a(0.6f), 1.4f, q + Offset(0.8f, -1f)) }
            4 -> drawLine(p.sombra(lerp(ColorArcontes.BASALTO, ColorArcontes.CALIZA, 0.3f), 0.4f), Offset(arriba.x + 1f, arriba.y + c.alto * ALZA - 0.5f), Offset(arriba.x + c.ancho * 0.55f, arriba.y + 0.4f), 1.4f)
            else -> Unit
        }
    }

    /**
     * Una cabaña de ramas de Sucot: tres palos, la pared de atrás de cañas, el techo espeso de ramas que sobresale por
     * delante y por los lados, con frutas colgadas. De día, verde, y la sombra a rayas que dejan las ramas dentro y en el
     * suelo de delante; de noche, la lámpara dentro y el techo encendido por debajo («un bosque pequeño encendido»).
     */
    fun DrawScope.cabana(v: VistaArcontes, pie: Offset, escala: Float) {
        val p = v.pincel(pie.x, pie.y); val w = 5.6f * escala; val h = 4.4f * escala; val lejos = 0.3f
        val rama = lerp(ColorArcontes.OLIVO, ColorArcontes.CEBADA, 0.3f)
        val noche = maxOf(v.noche, EscenaArcontes.oscuridad(v.m)); val encendida = noche >= 0.4f
        val fondo = Offset(w * 0.18f, -h * 0.12f)                                      // la cabaña tiene fondo: la pared de atrás, más arriba
        val dentro = cerrado(listOf(pie + Offset(-0.48f * w, 0f), pie + Offset(-0.48f * w, -h * 0.82f), pie + Offset(0.48f * w, -h * 0.82f), pie + Offset(0.48f * w, 0f)))
        // La pared de atrás: cañas en pie, apretadas.
        drawPath(dentro, (if (encendida) lerp(p.sombra(ColorArcontes.CEBADA, lejos), ColorArcontes.LLAMA, 0.35f * noche) else p.sombra(rama, lejos)).a(0.85f))
        clipPath(dentro) {
            var x = -0.48f * w
            while (x < 0.48f * w) { drawLine(p.medio(ColorArcontes.CEBADA, lejos).a(0.35f), pie + fondo + Offset(x, 0f), pie + fondo + Offset(x, -h), 0.25f * escala); x += 0.55f * escala }
            if (!encendida) for (k in 0..6) {                                                // la sombra a rayas de las ramas, dentro
                val x0 = -0.55f * w + k * w * 0.18f
                drawLine(p.luz(ColorArcontes.CEBADA, lejos).a(0.42f), pie + Offset(x0, 0f), pie + Offset(x0 + w * 0.2f, -h * 0.82f), 0.5f * escala)
            }
        }
        if (encendida) {
            resplandor(pie + Offset(0f, -h * 0.4f), 5.5f * escala, 0.8f * noche, ColorArcontes.LLAMA)
            mancha(pie + Offset(0f, 0.6f), w * 0.8f, h * 0.14f, ColorArcontes.LLAMA, 0.45f * noche)
            drawCircle(lerp(ColorArcontes.LLAMA, Color.White, 0.5f).a(noche), 0.32f * escala, pie + Offset(0.1f * w, -h * 0.35f))
        } else {
            // En el suelo de delante, la sombra a rayas del techo.
            val suelo = cerrado(listOf(pie + Offset(-0.5f * w, 0.1f), pie + Offset(0.5f * w, 0.1f), pie + Offset(0.62f * w, h * 0.22f), pie + Offset(-0.38f * w, h * 0.22f)))
            clipPath(suelo) { for (k in 0..8) drawLine(p.sombra(ColorArcontes.BARRO, lejos).a(0.45f * v.r.fuerza + 0.1f), pie + Offset(-0.6f * w + k * w * 0.16f, 0f), pie + Offset(-0.5f * w + k * w * 0.16f, h * 0.25f), 0.45f * escala) }
        }
        for (dx in listOf(-0.46f, 0.46f)) drawLine(p.lado(ColorArcontes.CEDRO, lejos), pie + Offset(dx * w, 0.1f), pie + Offset(dx * w, -h * 0.84f), 0.4f * escala)
        // El techo de ramas: dos filas de manchas, la de delante más baja y más ancha, y unas ramitas que cuelgan.
        val techo = pie + Offset(0f, -h * 0.86f)
        val bajo = if (encendida) lerp(p.sombra(rama, lejos), ColorArcontes.LLAMA, 0.6f * noche) else p.sombra(rama, lejos)
        val medio = if (encendida) lerp(p.medio(rama, lejos), ColorArcontes.LLAMA, 0.3f * noche) else p.medio(rama, lejos)
        for (k in -3..3) mancha(techo + fondo * 0.6f + Offset(k * w * 0.15f, -h * 0.06f), w * 0.13f, h * 0.14f, p.arriba(rama, lejos), 0.95f)
        for (k in -4..4) mancha(techo + Offset(k * w * 0.13f, sin(k * 1.3f) * 0.25f * escala), w * 0.11f, h * 0.13f, medio, 0.97f)
        for (k in -3..3) mancha(techo + Offset(k * w * 0.15f + 0.2f * escala, h * 0.08f), w * 0.09f, h * 0.06f, bajo, 0.8f)
        for (k in -3..3) {
            val q = techo + Offset(k * w * 0.16f + 0.4f * sin(k * 2.1f) * escala, h * 0.06f)
            drawLine(medio, q, q + Offset(0.1f * escala, h * (0.12f + 0.08f * (k and 1))), 0.3f * escala, StrokeCap.Round)
            if (k % 2 != 0) drawCircle(lerp(ColorArcontes.VELA_ROJA, ColorArcontes.LLAMA, 0.3f).a(0.9f), 0.32f * escala, q + Offset(0.1f * escala, h * 0.2f))   // una granada, un racimo
        }
        for (k in -3..3) drawCircle(if (encendida) ColorArcontes.LLAMA.a(0.5f * noche) else p.luz(rama, lejos).a(0.7f), 0.3f * escala, techo + Offset(k * w * 0.14f + 0.3f, -h * 0.12f + 0.2f * sin(k * 1.7f)))
    }

    /** La torre: ancha y algo más alta que las casas, de sillares negros, con las tres hiladas de arriba claras; la puerta abajo. */
    private fun DrawScope.torre(v: VistaArcontes) {
        val c = TORRE; val (a, b, d) = esquinas(c)
        val up = Offset(0f, -c.alto)
        val p = v.pincel(c.x + 4f, c.y); val lejos = 0.24f
        val frente = cerrado(listOf(a, b, b + up, a + up)); val lado = cerrado(listOf(b, d, d + up, b + up))
        drawPath(frente, p.frente(ColorArcontes.BASALTO, lejos))
        drawPath(lado, p.lado(ColorArcontes.BASALTO, lejos))
        drawPath(cerrado(listOf(a + up, b + up, d + up, Offset(a.x + c.fondo, a.y - c.fondo * SUBE) + up)), p.arriba(lerp(ColorArcontes.BASALTO, ColorArcontes.CALIZA, 0.5f), lejos))
        // Los sillares: hiladas con las juntas a tresbolillo; las tres de arriba, de caliza clara.
        val clara = lerp(ColorArcontes.BASALTO, ColorArcontes.CALIZA, 0.62f)
        val hilada = 1.75f; val n = (c.alto / hilada).toInt()
        for (i in 0 until n) {
            val y0 = -i * hilada; val arriba = i >= n - 3
            if (arriba) {
                drawPath(cerrado(listOf(a + Offset(0f, y0), b + Offset(0f, y0), b + Offset(0f, y0 - hilada), a + Offset(0f, y0 - hilada))), p.frente(clara, lejos))
                drawPath(cerrado(listOf(b + Offset(0f, y0), d + Offset(0f, y0), d + Offset(0f, y0 - hilada), b + Offset(0f, y0 - hilada))), p.lado(clara, lejos))
            }
            val junta = if (arriba) p.sombra(clara, lejos).a(0.6f) else p.luz(ColorArcontes.BASALTO, lejos).a(0.32f)
            drawLine(junta, a + Offset(0f, y0 - hilada), b + Offset(0f, y0 - hilada), 0.3f)
            drawLine(junta, b + Offset(0f, y0 - hilada), d + Offset(0f, y0 - hilada), 0.3f)
            var s = if (i % 2 == 0) 0.18f else 0.36f
            while (s < 1f) { val q = Offset(a.x + (b.x - a.x) * s, a.y + (b.y - a.y) * s + y0); drawLine(junta, q, q + Offset(0f, -hilada), 0.3f); s += 0.36f }
        }
        drawRect(lerp(ColorArcontes.BREA, Color.Black, 0.3f), Offset(a.x + c.ancho * 0.3f, a.y - 5.2f), Size(2.4f, 5f))
        drawRect(lerp(ColorArcontes.BREA, Color.Black, 0.3f), Offset(b.x + c.fondo * 0.5f, b.y - c.fondo * 0.5f * SUBE - c.alto * 0.6f), Size(1f, 1.6f))
    }

    /** El reflejo de la torre en el agua de su pie, vuelto y roto por el viento ([k], la calma). */
    fun DrawScope.reflejo(v: VistaArcontes, k: Float) {
        val c = TORRE; val (a, b, d) = esquinas(c)
        val up = Offset(0f, -c.alto)
        val forma = cerrado(listOf(a, b, d, d + up, b + up, a + up))
        val color = lerp(v.pincel(c.x, c.y).frente(ColorArcontes.BASALTO, 0.38f), v.l.tono(ColorArcontes.LAGO_HONDO), 0.3f)
        scale(1f, -0.95f, Offset(0f, c.y)) { drawPath(forma, color.a(0.7f * k)) }
        for (o in ORILLERAS) {
            val (oa, ob, od) = esquinas(o); val alto = Offset(0f, -o.alto * ALZA)
            val propio = if (o.piedra) ColorArcontes.BASALTO else ColorArcontes.ADOBE
            val cara = cerrado(listOf(oa, ob, ob + alto, oa + alto)); val lado = cerrado(listOf(ob, od, od + alto, ob + alto))
            val p = v.pincel(o.x, o.y)
            scale(1f, -0.95f, Offset(0f, o.y + 0.4f)) {
                drawPath(cara, lerp(p.frente(propio, 0.36f), v.l.tono(ColorArcontes.LAGO_HONDO), 0.35f).a(0.65f * k))
                drawPath(lado, lerp(p.lado(propio, 0.36f), v.l.tono(ColorArcontes.LAGO_HONDO), 0.35f).a(0.65f * k))
            }
        }
    }

    /** El humo de las cocinas: hilos que suben y se tuercen con el viento; más por la mañana temprano y al caer la tarde. */
    private fun DrawScope.humos(v: VistaArcontes) {
        val h = v.hora
        val fuerza = when { h >= 5.5f && h < 8f -> 0.9f; h >= 17.5f && h < 20.5f -> 1f; h >= 11f && h < 13f -> 0.5f; else -> 0.25f } * (1f - 0.7f * v.l.nublado)
        if (fuerza < 0.05f) return
        val c = lerp(v.l.tono(Color(0xFFD8D4CC), 0.4f), v.l.bajo, 0.3f)
        for ((i, pie) in listOf(Offset(183f, 119.6f), Offset(206f, 118.6f), Offset(170f, 124f)).withIndex()) {
            val az = Azar(320L + i)
            for (j in 0 until 9) {
                val k = j / 8f
                val q = Offset(pie.x + (6f + 26f * v.viento) * k * k + sin(j * 1.3f + i) * 1.2f, pie.y - 2f - 26f * k)
                mancha(q, 1.4f + 4.5f * k, 1.2f + 2.6f * k, c, (0.28f - 0.2f * k) * fuerza * az.entre(0.7f, 1f))
            }
        }
    }

    /** Cuánto arde la lámpara [i] del pueblo (de 0 a 1), con todas encendidas en Janucá al anochecer. */
    private fun encendida(v: VistaArcontes, i: Int): Float {
        if (EscenaArcontes.lucesDeJanuca(v.m) > 0) return 1f
        return if (i < EscenaArcontes.lamparas(v.m)) 1f else 0f
    }

    /** Las lámparas del pueblo con su halo y, las que dan al agua, con su reflejo largo; en Janucá, las lucecitas de las puertas. */
    fun DrawScope.lumbres(v: VistaArcontes) {
        val n = maxOf(v.noche, EscenaArcontes.oscuridad(v.m))
        for ((i, q) in LAMPARAS.withIndex()) {
            val f = encendida(v, i) * n; if (f < 0.02f) continue
            mancha(q + Offset(0f, 0.6f), 3.2f, 2.2f, ColorArcontes.LLAMA, 0.3f * f)                                   // la luz en su pared
            punto(q, 0.6f, f)
            val agua = if (i == 0) TORRE.y + 0.5f else aguaBajo(q.x)
            if (agua != null) columna(Offset(q.x, agua + 0.8f), 32f, (if (i == 0) 0.7f else 0.55f) * f)
        }
        val j = EscenaArcontes.lucesDeJanuca(v.m)
        if (j > 0) januca(v, j, n)
    }

    /**
     * Janucá: en cada casa, hileras de lucecitas en la puerta y en las ventanas (tantas como la noche de la fiesta); el
     * pueblo entero encendido «como una barca grande» y su doble en el agua de la bahía.
     */
    private fun DrawScope.januca(v: VistaArcontes, j: Int, n: Float) {
        val halo = ColorArcontes.HALO.a(0.9f * n)
        mancha(Offset(196f, 122f), 46f, 12f, ColorArcontes.LLAMA, 0.16f * n)
        for (c in CASAS + ORILLERAS + listOf(TORRE)) {
            val (a, b, _) = esquinas(c); val alto = if (c === TORRE) c.alto else c.alto * ALZA
            val huecos = listOf(Offset(a.x + c.ancho * 0.3f + 0.8f, a.y - 0.6f), Offset(b.x + c.fondo * 0.45f + 0.5f, b.y - c.fondo * 0.45f * SUBE - alto * 0.7f + 1.4f)) +
                (if (c.ancho > 9f) listOf(Offset(a.x + c.ancho * 0.7f + 0.5f, a.y - alto * 0.75f + 1.4f)) else emptyList())
            for (h in huecos) {
                resplandor(h, 2.6f, 0.35f * n, ColorArcontes.LLAMA)
                for (k in 0 until j) drawCircle(halo, 0.3f, Offset(h.x - 0.21f * (j - 1) + 0.42f * k, h.y))
            }
        }
        // El doble del pueblo encendido en el agua: muchas columnas cortas, juntas, en la bahía y bajo las casas de la orilla.
        for (x in listOf(198f, 204f, 209f, 214f, 219f, 224f, 229f, 234f, 239f, 254f, 258f, 265f, 270f, 277f)) {
            val agua = aguaBajo(x) ?: continue
            columna(Offset(x, agua + 0.6f), 18f + (x % 7f) * 2f, 0.45f * n)
        }
    }

    /** La y del agua delante del pueblo en [x] (la orilla de la playa), o null si en esa x no hay agua delante. */
    private fun aguaBajo(x: Float): Float? {
        val o = SitioArcontes.ORILLA
        for (i in 13 until o.size - 1) { val a = o[i]; val b = o[i + 1]; if ((x - a.x) * (x - b.x) <= 0f && a.x != b.x) return a.y + (b.y - a.y) * (x - a.x) / (b.x - a.x) }
        return null
    }

    /** Las llamas de las lámparas que dan al agua y su reflejo, temblando. */
    fun DrawScope.vivo(v: VistaArcontes, reloj: Float) {
        val n = maxOf(v.noche, EscenaArcontes.oscuridad(v.m))
        if (encendida(v, 0) * n > 0.05f) llama(LAMPARAS[0] + Offset(0f, 0.6f), 1.6f, reloj, 3)
    }
}
