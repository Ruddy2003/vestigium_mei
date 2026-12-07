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
import io.github.ruddy2003.vestigium.ui.escenas.EscenaArcontes.Nivel
import io.github.ruddy2003.vestigium.ui.escenas.SitioArcontes.porMetro
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.a
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.cerrado
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.suave
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Pincel
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.sombraArrojada
import io.github.ruddy2003.vestigium.vidas.Azar
import kotlin.math.sin

/**
 * El muelle, «un muelle de piedras», en metros como lo de delante: un espigón bajo de bloques de basalto puestos a hueso,
 * desiguales, con sus juntas y sus alturas, que sale de abajo a la derecha (de tierra, fuera del cuadro) hacia el lago,
 * de [MX0] a [MX1] de ancho y hasta [MD1] de largo. Entre él y la playa queda un canal de agua clara, con un bloque caído
 * medio hundido; a su derecha, el lago con su fondo. Mojado: las caras de arriba copian el cielo hacia lo hondo y brillan
 * en el canto donde les da la luz; en la línea del agua, el verdín y la espuma rota. El noray con su argolla y la maroma
 * que baja al canal, y un rollo de cuerda. De noche, la luna en las caras mojadas y en los cantos. En la sequía, seco y
 * claro, con la marca de sal donde llegaba el agua.
 */
internal object MuelleArcontes {
    private const val MX0 = 1.15f; private const val MX1 = 1.75f; private const val MD0 = 2.45f; private const val MD1 = 4.9f
    private const val AGUA_Z = -0.17f
    private const val NX = 1.31f; private const val ND = 3.72f                      // el noray

    private fun sitio(x: Float, d: Float, z: Float = 0f) = SitioArcontes.en(x, d, z)

    /** Un bloque: de [x0] a [x1] y de [d0] (delante) a [d1], con la cara de arriba a [z], un poco ladeada ([dz] a lo ancho, [ez] a lo largo). */
    private class Bloque(val x0: Float, val x1: Float, val d0: Float, val d1: Float, val z: Float, val dz: Float = 0f, val ez: Float = 0f) {
        fun alto(x: Float, d: Float): Float = z + dz * ((x - x0) / (x1 - x0) - 0.5f) + ez * ((d - d0) / (d1 - d0) - 0.5f)
    }

    /**
     * Los bloques, de lejos a cerca y, en cada hilada, de derecha a izquierda (así se tapan bien). El tercero es el caído,
     * en el canal. El del mirador del gato (x 1,56, d 3,44: el ancla en 326, 258) está a ras (z 0).
     */
    private val BLOQUES = listOf(
        Bloque(1.47f, 1.77f, 4.46f, 4.9f, -0.02f, 0.02f, -0.02f),
        Bloque(1.13f, 1.45f, 4.47f, 4.86f, -0.06f, -0.015f, 0.01f),               // el del rollo
        Bloque(0.8f, 1.08f, 4.5f, 4.82f, -0.11f, 0.1f, -0.07f),                    // el caído, ladeado y medio hundido
        Bloque(1.17f, 1.76f, 3.98f, 4.43f, 0f, 0.01f, 0.015f),
        Bloque(1.12f, 1.74f, 3.52f, 3.95f, -0.035f, -0.02f, 0.01f),                // el del noray
        Bloque(1.39f, 1.78f, 3.04f, 3.49f, 0f, 0.005f, -0.01f),                    // el del mirador
        Bloque(1.16f, 1.36f, 3.06f, 3.48f, -0.06f, 0.02f, 0f),
        Bloque(1.52f, 1.77f, 2.45f, 3.01f, -0.07f, -0.02f, 0.02f),
        Bloque(1.14f, 1.49f, 2.45f, 3.02f, -0.02f, 0.015f, -0.015f),
    )

    private fun seca(v: VistaArcontes) = EscenaArcontes.nivel(v.m) == Nivel.SEQUIA

    fun DrawScope.muelle(v: VistaArcontes) {
        val seca = seca(v)
        val base = if (seca) lerp(ColorArcontes.BASALTO, ColorArcontes.CALIZA, 0.15f) else ColorArcontes.BASALTO_MOJADO
        val piedra = lerp(base, ColorArcontes.PLOMO, 0.3f * v.noche)              // de noche no es una mancha negra
        val agua = if (seca) AGUA_Z - 0.5f else AGUA_Z
        val az = Azar(6201L)
        if (!seca) for (b in BLOQUES) reflejo(v, b, agua, piedra)
        nucleo(v, agua, piedra)
        for (b in BLOQUES) bloque(v, b, agua, lerp(piedra, if (az.real() > 0.5f) ColorArcontes.PLOMO else ColorArcontes.BASALTO, az.entre(0.05f, 0.35f)), seca, az)
        val pie = sitio(NX, ND); val p = v.pincel(pie.x, pie.y)
        rollo(v, v.pincel(270f, 222f), BLOQUES[1], 1.29f, 4.66f, agua)
        noray(v, p, BLOQUES[4], agua)
    }

    /** El reflejo de la cara del canal de un bloque en el agua: oscuro, roto y corto. */
    private fun DrawScope.reflejo(v: VistaArcontes, b: Bloque, agua: Float, piedra: Color) {
        val p = v.p; val k = 1f - 0.5f * v.viento
        for (j in 0 until 4) {
            val z = agua - 0.04f * (j + 1); val corre = sin(j * 1.7f + b.d0) * 0.02f
            drawLine(lerp(p.sombra(piedra), v.l.tono(ColorArcontes.LAGO_HONDO), 0.3f + 0.12f * j).a((0.5f - 0.1f * j) * k),
                sitio(b.x0 + corre, b.d1 - 0.04f, z), sitio(b.x0 + corre, b.d0 + 0.04f, z), 0.7f + 0.3f * j, StrokeCap.Round)
        }
    }

    /** Lo de debajo de los bloques (la hilada de abajo, en sombra): asoma en las juntas. */
    private fun DrawScope.nucleo(v: VistaArcontes, agua: Float, piedra: Color) {
        val p = v.p; val z = -0.11f
        drawPath(cerrado(listOf(sitio(MX0 + 0.02f, MD1 - 0.04f, z), sitio(MX0 + 0.02f, MD0, z), sitio(MX0 + 0.02f, MD0, agua), sitio(MX0 + 0.02f, MD1 - 0.04f, agua))), p.sombra(lerp(piedra, ColorArcontes.BREA, 0.4f)))
        drawPath(cerrado(listOf(sitio(MX0 + 0.02f, MD1 - 0.04f, z), sitio(MX1 - 0.02f, MD1 - 0.04f, z), sitio(MX1 - 0.02f, MD0, z), sitio(MX0 + 0.02f, MD0, z))), lerp(p.sombra(piedra), ColorArcontes.BREA, 0.5f))
    }

    /**
     * Un bloque: la cara del canal y la de delante (lo que asoma por encima del de delante), mojadas, más oscuras abajo, con
     * el verdín y la espuma en la línea del agua; la cara de arriba, que copia el cielo hacia lo hondo, con sus poros, algo
     * de sal y un charco; los cantos gastados, con brillo donde les da la luz; de noche, la luna en lo mojado.
     */
    private fun DrawScope.bloque(v: VistaArcontes, b: Bloque, agua: Float, piedra: Color, seca: Boolean, az: Azar) {
        val pie = sitio(b.x0, b.d0); val p = v.pincel(pie.x, pie.y); val l = v.l
        fun z(x: Float, d: Float) = maxOf(b.alto(x, d), agua + 0.012f)
        val a = sitio(b.x0, b.d1, z(b.x0, b.d1)); val bb = sitio(b.x1, b.d1, z(b.x1, b.d1)); val c = sitio(b.x1, b.d0, z(b.x1, b.d0)); val d = sitio(b.x0, b.d0, z(b.x0, b.d0))
        val a0 = sitio(b.x0, b.d1, agua); val c0 = sitio(b.x1, b.d0, agua); val d0 = sitio(b.x0, b.d0, agua)
        val luna = v.frio * v.noche
        val izq = cerrado(listOf(a, d, d0, a0)); val frente = cerrado(listOf(d, c, c0, d0))
        val tez = lerp(piedra, ColorArcontes.PLOMO, 0.2f)
        drawPath(izq, Brush.verticalGradient(listOf(p.lado(tez, alReves = true), p.sombra(lerp(tez, ColorArcontes.BREA, 0.3f))), minOf(a.y, d.y), d0.y))
        drawPath(frente, Brush.verticalGradient(listOf(p.frente(tez), p.sombra(lerp(tez, ColorArcontes.BREA, 0.2f))), minOf(d.y, c.y), d0.y))
        for (cara in listOf(izq, frente)) clipPath(cara) {
            // La línea del agua: el verdín (o, seco, la marca blanca de la sal donde llegaba); de noche, la luna en lo mojado.
            if (!seca) {
                val n = 8; val alga = ArrayList<Offset>()
                for (i in 0..n) alga += sitio(b.x0, b.d1 + (b.d0 - b.d1) * i / n, agua + 0.03f + 0.015f * sin(i * 2.3f + b.d0 * 5f))
                for (i in 1..n) alga += sitio(b.x0 + (b.x1 - b.x0) * i / n, b.d0, agua + 0.03f + 0.015f * sin(i * 1.9f + b.x0 * 7f))
                drawPath(cerrado(alga + listOf(c0, d0, a0)), p.medio(lerp(ColorArcontes.CANA_VERDE, ColorArcontes.BREA, 0.4f)).a(0.85f))
                drawPath(suave(alga), p.luz(ColorArcontes.CANA_VERDE).a(0.35f * v.r.dia), style = Stroke(0.4f))
            }
            else for ((de, a2) in listOf(sitio(b.x0, b.d1, AGUA_Z) to sitio(b.x0, b.d0, AGUA_Z), sitio(b.x0, b.d0, AGUA_Z) to sitio(b.x1, b.d0, AGUA_Z))) drawLine(p.luz(ColorArcontes.SAL).a(0.6f), de, a2, 1f)
            if (luna > 0.1f) drawPath(cerrado(listOf(a, d, c, sitio(b.x1, b.d0, b.z - 0.08f), sitio(b.x0, b.d0, b.z - 0.08f), sitio(b.x0, b.d1, b.z - 0.08f))), ColorArcontes.LUNA.a(0.16f * luna))
        }
        // La cara de arriba, con las esquinas gastadas: mojada, copia el cielo hacia lo hondo; un charco alargado, los poros y la sal.
        fun medio(u: Offset, w: Offset, f: Float) = Offset(u.x + (w.x - u.x) * f, u.y + (w.y - u.y) * f)
        val arriba = suave(listOf(medio(a, bb, 0.08f), medio(a, bb, 0.5f) + Offset(0f, -0.3f), medio(a, bb, 0.92f), medio(bb, c, 0.1f), medio(bb, c, 0.9f), medio(c, d, 0.06f),
            medio(c, d, 0.5f) + Offset(0f, 0.4f), medio(c, d, 0.94f), medio(d, a, 0.1f), medio(d, a, 0.9f)), cerrar = true, tension = 0.3f)
        val cielo = if (v.noche > 0.3f) lerp(l.alto, ColorArcontes.LUNA, 0.35f * luna) else lerp(l.bajo, Color.White, 0.15f)
        val moja = if (seca) 0.08f else 0.42f * (1f - 0.4f * v.noche) + 0.25f * luna
        drawPath(arriba, Brush.verticalGradient(0f to lerp(p.arriba(piedra), cielo, moja), 0.6f to lerp(p.arriba(piedra), cielo, moja * 0.3f), 1f to p.arriba(lerp(piedra, ColorArcontes.PLOMO, 0.12f)),
            startY = minOf(a.y, bb.y), endY = maxOf(c.y, d.y)))
        val kk = porMetro((b.d0 + b.d1) / 2f)
        clipPath(arriba) {
            if (!seca) {
                val q = sitio(b.x0 + (b.x1 - b.x0) * az.entre(0.3f, 0.7f), b.d0 + (b.d1 - b.d0) * az.entre(0.35f, 0.65f), b.z)
                val w = kk * az.entre(0.06f, 0.11f)
                drawOval(lerp(cielo, Color.White, 0.2f).a(0.4f * (1f - 0.3f * v.noche) + 0.2f * luna), Offset(q.x - w, q.y - w * 0.09f), Size(2f * w, w * 0.18f))
            }
            repeat(10) { drawCircle(ColorArcontes.BREA.a(0.45f), az.entre(0.3f, 0.6f), sitio(az.entre(b.x0, b.x1), az.entre(b.d0, b.d1), b.z)) }
            repeat(5) { val q = sitio(az.entre(b.x0, b.x1), az.entre(b.d0, b.d1), b.z); drawOval(p.luz(ColorArcontes.SAL).a(0.45f), Offset(q.x - 0.7f, q.y - 0.22f), Size(1.4f, 0.45f)) }
        }
        // Los cantos: el de delante y el del canal, gastados; brillan donde les da la luz (y la luna).
        val brillo = if (seca) 0.25f else 0.5f + 0.4f * LuzArcontes.sol(l) * (1f - v.sombra.en(d.x, d.y))
        drawLine(lerp(p.luz(piedra), Color.White, 0.25f).a(brillo), d + Offset(0.6f, 0.2f), c + Offset(-0.6f, 0.2f), 0.7f, StrokeCap.Round)
        drawLine(p.luz(piedra).a(brillo * 0.8f), a + Offset(0.2f, 0.3f), d + Offset(0.2f, -0.2f), 0.6f, StrokeCap.Round)
        if (!seca) drawLine(lerp(cielo, Color.White, 0.5f).a(0.35f * (1f - 0.5f * v.noche)), a + Offset(0.5f, 0.3f), bb + Offset(-0.5f, 0.3f), 0.5f)
        if (luna > 0.1f) {
            drawLine(ColorArcontes.LUNA.a(0.6f * luna), d, c, 0.7f)
            drawLine(ColorArcontes.LUNA.a(0.45f * luna), a, d, 0.6f)
        }
        // La espuma rota al pie de la cara del canal.
        if (!seca) {
            var dd = b.d0 + 0.02f
            while (dd < b.d1 - 0.03f) {
                val paso = az.entre(0.06f, 0.16f)
                if (az.real() > 0.3f) drawLine(l.tono(Color.White).a(0.5f * (1f - 0.6f * v.noche) + 0.15f * luna), sitio(b.x0 - 0.012f, dd, agua), sitio(b.x0 - 0.012f, minOf(dd + paso, b.d1), agua), 0.4f + 0.25f * kk / 80f, StrokeCap.Round)
                dd += paso + az.entre(0.03f, 0.1f)
            }
        }
    }

    /** El noray de piedra en su bloque, con su sombra, la cintura gastada, la argolla y la maroma que baja al canal. */
    private fun DrawScope.noray(v: VistaArcontes, p: Pincel, b: Bloque, agua: Float) {
        val z0 = b.alto(NX, ND)
        val pie = sitio(NX, ND, z0); val k = porMetro(ND); val r = 0.08f * k; val h = 0.3f * k
        val ry0 = r * (SitioArcontes.OJO - z0) / ND; val ry = r * (SitioArcontes.OJO - z0 - 0.3f) / ND
        val forma = cerrado(listOf(pie + Offset(-r, 0f), pie + Offset(-r * 0.86f, -h), pie + Offset(r * 0.86f, -h), pie + Offset(r, 0f)))
        val sombra = (1f - v.sombra.en(pie.x, pie.y)) * v.r.fuerza
        if (sombra > 0.03f) clipPath(cerrado(listOf(sitio(b.x0, b.d1, b.alto(b.x0, b.d1)), sitio(b.x1, b.d1, b.alto(b.x1, b.d1)), sitio(b.x1, b.d0, b.alto(b.x1, b.d0)), sitio(b.x0, b.d0, b.alto(b.x0, b.d0))))) {
            sombraArrojada(v.r, forma, pie, lerp(ColorArcontes.BREA, ColorArcontes.LAGO_HONDO, 0.3f).a(0.45f * sombra), sitio(0f, b.d1).y, sitio(0f, b.d1).y)
        }
        drawOval(ColorArcontes.BREA.a(0.45f), Offset(pie.x - r * 1.25f, pie.y - ry0 * 1.1f), Size(2.5f * r, 2.2f * ry0))
        val luz = if (p.solALaDerecha) listOf(p.sombra(ColorArcontes.BASALTO), p.frente(ColorArcontes.BASALTO), p.luz(ColorArcontes.BASALTO)) else listOf(p.luz(ColorArcontes.BASALTO), p.frente(ColorArcontes.BASALTO), p.sombra(ColorArcontes.BASALTO))
        drawOval(Brush.horizontalGradient(luz, pie.x - r, pie.x + r), Offset(pie.x - r, pie.y - ry0), Size(2f * r, 2f * ry0))
        drawPath(forma, Brush.horizontalGradient(luz, pie.x - r, pie.x + r))
        drawOval(p.arriba(lerp(ColorArcontes.BASALTO, ColorArcontes.CALIZA, 0.3f)), Offset(pie.x - r * 0.86f, pie.y - h - ry), Size(1.72f * r, 2f * ry))
        drawLine(p.luz(ColorArcontes.BASALTO).a(0.45f), pie + Offset(-r * 0.88f, -h * 0.58f), pie + Offset(r * 0.88f, -h * 0.58f), 0.6f)
        drawOval(p.medio(ColorArcontes.PLOMO), Offset(pie.x - r * 0.75f, pie.y - h * 0.5f), Size(r * 0.7f, r * 1f), style = Stroke(0.9f))
        if (v.noche > 0.3f) drawLine(ColorArcontes.LUNA.a(0.45f * v.frio * v.noche), pie + Offset(-r * 0.86f, -h), pie + Offset(-r, 0f), 0.7f)
        val de = pie + Offset(-r * 0.85f, -h * 0.6f); val fin = sitio(MX0 - 0.28f, ND - 0.05f, agua)
        val maroma = Path().apply { moveTo(de.x, de.y); cubicTo(de.x - 12f, de.y + 2f, fin.x + 10f, fin.y - 14f, fin.x, fin.y) }
        drawPath(maroma, p.medio(lerp(ColorArcontes.CANA, ColorArcontes.TIERRA, 0.5f)), style = Stroke(1.6f, cap = StrokeCap.Round))
        drawPath(maroma, p.luz(ColorArcontes.CANA).a(0.5f), style = Stroke(0.5f, cap = StrokeCap.Round))
        if (!seca(v)) drawOval(v.l.tono(Color.White).a(0.4f * (1f - 0.6f * v.noche)), Offset(fin.x - 3f, fin.y - 0.6f), Size(6f, 1.2f), style = Stroke(0.5f))
    }

    /** El rollo de cuerda en su bloque ([x], [d]), con el cabo que cuelga por la cara del canal hasta el agua. */
    private fun DrawScope.rollo(v: VistaArcontes, p: Pincel, b: Bloque, x: Float, d: Float, agua: Float) {
        val z0 = b.alto(x, d); val c = sitio(x, d, z0)
        val k = porMetro(d); val aplasta = (SitioArcontes.OJO - z0) / d
        val soga = lerp(ColorArcontes.CANA, ColorArcontes.TIERRA, 0.45f)
        drawOval(ColorArcontes.BREA.a(0.45f), Offset(c.x - 0.21f * k, c.y - 0.2f * k * aplasta), Size(0.42f * k, 0.4f * k * aplasta))
        val cabo = suave(listOf(c + Offset(-0.16f * k, 0.02f * k), sitio(b.x0 + 0.02f, d - 0.12f, b.alto(b.x0, d)), sitio(b.x0 - 0.01f, d - 0.16f, b.alto(b.x0, d) - 0.1f), sitio(b.x0 - 0.03f, d - 0.2f, agua)))
        drawPath(cabo, p.medio(soga), style = Stroke(0.035f * k, cap = StrokeCap.Round))
        // Tres vueltas de pared (de canto, con su raya oscura entre una y otra) y encima la espiral, con el hueco en medio.
        val r0 = 0.18f; val alto = 0.08f
        fun elipse(r: Float, z: Float): androidx.compose.ui.geometry.Rect { val q = sitio(x, d, z0 + z); val rx = r * k; val ry = rx * (SitioArcontes.OJO - z0 - z) / d; return androidx.compose.ui.geometry.Rect(q.x - rx, q.y - ry, q.x + rx, q.y + ry) }
        val bajo = elipse(r0, 0f); val tapa = elipse(r0, alto)
        val pared = Path().apply { moveTo(bajo.left, bajo.center.y); arcTo(bajo, 180f, -180f, false); lineTo(tapa.right, tapa.center.y); arcTo(tapa, 0f, 180f, false); close() }
        drawPath(pared, Brush.horizontalGradient(if (p.solALaDerecha) listOf(p.sombra(soga), p.medio(soga), p.luz(soga)) else listOf(p.luz(soga), p.medio(soga), p.sombra(soga)), bajo.left, bajo.right))
        for (z in listOf(alto / 3f, alto * 2f / 3f)) { val e = elipse(r0, z); drawArc(p.sombra(lerp(soga, ColorArcontes.BREA, 0.4f)).a(0.8f), 10f, 160f, false, e.topLeft, e.size, style = Stroke(0.5f)) }
        drawOval(p.arriba(soga), tapa.topLeft, tapa.size)
        for (r in listOf(0.145f, 0.11f, 0.075f)) {
            val e = elipse(r, alto)
            drawOval(p.sombra(lerp(soga, ColorArcontes.BREA, 0.35f)).a(0.75f), e.topLeft, e.size, style = Stroke(0.45f))
            drawArc(p.luz(soga).a(0.6f), 190f, 120f, false, Offset(e.left, e.top + 0.5f), e.size, style = Stroke(0.4f))
        }
        val hueco = elipse(0.045f, alto); drawOval(p.sombra(ColorArcontes.BREA), hueco.topLeft, hueco.size)
        if (v.noche > 0.3f) drawArc(ColorArcontes.LUNA.a(0.4f * v.frio * v.noche), 200f, 110f, false, tapa.topLeft, tapa.size, style = Stroke(0.6f))
    }
}
