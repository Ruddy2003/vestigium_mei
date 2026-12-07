package io.github.ruddy2003.vestigium.ui.biblioteca

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import io.github.ruddy2003.vestigium.ui.LetraExtra
import io.github.ruddy2003.vestigium.ui.biblioteca.PaletaRefugio as P
import io.github.ruddy2003.vestigium.ui.ideario.azar
import io.github.ruddy2003.vestigium.ui.ideario.mezcla
import io.github.ruddy2003.vestigium.ui.muebles.pinceladas
import kotlin.math.cos
import kotlin.math.sin

/**
 * Las formas de la carpeta que dependen de su tamaño y de cuántos informes lleva, armadas una vez: el casco del montón, la banda
 * de cada hoja (por su color: el original crema y las copias de calco canario, rosa y verde agua), las copias que asoman
 * desparejas, lo impreso en el formulario y la gráfica del informe de debajo; la pinza.
 */
private class FormasCarpetaRefugio(val w: Float, val h: Float, val U: Float, val hojas: Int, val semilla: Int, s: SitioLibretaRefugio) {
    val casco: Path
    val bandas = Array(4) { Path() }
    val asoman = Array(4) { Path() }
    val rayas = Path()
    /** La hoja de arriba (el formulario) y la de debajo (el informe con la gráfica). */
    val arriba: Rect = s.arriba
    val debajo: Rect
    val cabecera: Rect
    val cajaNombre: Rect
    val renglonesCuenta: List<Rect>
    val impreso = Path()
    /** La ceja de la cabecera: cuatro avisos del formulario, en tiras claras sin letra. */
    val ceja = Path()
    val casillas = Path()
    val marcas = Path()
    val cuadricula = Path()
    val ejes = Path()
    val curva = Path()
    val lecturas = Path()
    val renglonesInforme = Path()
    /** La pinza: la placa remachada, el rodillo de la bisagra, la mordaza (que descansa en el montón) y la palanca. */
    val placa: Rect
    val rodillo: Rect
    val mordaza: Path
    val labio: Rect
    val palanca = Path()
    val giro: Float

    init {
        val t = s.tabla.top; val bx = s.bx
        val papel = s.papel; val v = s.v
        val n = if (hojas <= 0) 1 else (s.g / (1.1f * U)).toInt().coerceIn(1, 14)
        fun r(j: Int): Rect { val f = j / n.toFloat(); return papel.translate(v.x * f, v.y * f) }
        val tope = r(n)
        casco = poligonoRefugio(listOf(Offset(tope.left, tope.top), Offset(tope.right, tope.top), Offset(papel.right, papel.top), Offset(papel.right, papel.bottom), Offset(papel.left, papel.bottom), Offset(tope.left, tope.bottom)))
        for (j in 0 until n) {
            val a = r(j); val b = r(j + 1)
            val z = azar(semilla + 77, j)
            val ci = if (j == n - 1 || z < 0.45f) 0 else 1 + ((z - 0.45f) * 5.5f).toInt().coerceIn(0, 2)
            bandas[ci].addRect(Rect(a.left, b.bottom, a.right, a.bottom))
            bandas[ci].addRect(Rect(b.right, a.top, a.right, a.bottom))
            rayas.addRect(Rect(a.left, a.bottom - 0.32f * U, a.right, a.bottom))
            rayas.addRect(Rect(a.right - 0.32f * U, a.top, a.right, a.bottom))
        }
        // Las copias que asoman desparejas por abajo y por la derecha: más cuantos más informes.
        val m = if (hojas <= 0) 0 else (1 + hojas / 28).coerceAtMost(6)
        for (k in 0 until m) {
            val j = (azar(semilla + 80, k) * n).toInt().coerceIn(0, n - 1)
            val base = r(j)
            val abajo = azar(semilla + 81, k) < 0.55f
            val dx = if (abajo) (azar(semilla + 82, k) - 0.5f) * 5f * U else (1.6f + 3.4f * azar(semilla + 83, k)) * U
            val dy = if (abajo) (1.6f + 3.6f * azar(semilla + 84, k)) * U else (azar(semilla + 85, k) - 0.5f) * 5f * U
            val an = (azar(semilla + 86, k) - 0.5f) * 0.035f
            val c = base.center + Offset(dx, dy)
            val hw = base.width / 2; val hh = base.height / 2
            fun q(x: Float, y: Float) = Offset(c.x + x * cos(an) - y * sin(an), c.y + x * sin(an) + y * cos(an))
            asoman[1 + k % 3].addPath(poligonoRefugio(q(-hw, -hh), q(hw, -hh), q(hw, hh), q(-hw, hh)))
        }
        debajo = r(n - 1)

        // El formulario: la cabecera impresa (el nombre), los dos renglones de la cuenta y el cuerpo de casillas y renglones.
        val A = tope
        cabecera = Rect(A.left + 5f * U, A.top + 13f * U, A.right - 5f * U, A.top + 40f * U)
        cajaNombre = Rect(cabecera.left + 5f * U, cabecera.top + 9.5f * U, cabecera.right - 5f * U, cabecera.bottom - 1.5f * U)
        renglonesCuenta = listOf(Rect(A.left + 9f * U, A.top + 44f * U, A.right - 9f * U, A.top + 56f * U), Rect(A.left + 9f * U, A.top + 57f * U, A.right - 9f * U, A.top + 69f * U))
        // Lo impreso: la ceja de la cabecera (donde van los cuatro avisos del formulario, sin letra), la raya doble, los renglones de
        // la cuenta, el marco del cuerpo con su columna y sus renglones.
        impreso.addRect(Rect(cabecera.left, cabecera.top + 2f * U, cabecera.right, cabecera.top + 2.5f * U))
        impreso.addRect(Rect(cabecera.left, cabecera.bottom + 1.4f * U, cabecera.right, cabecera.bottom + 1.9f * U))
        impreso.addRect(Rect(cabecera.left, cabecera.bottom + 2.8f * U, cabecera.right, cabecera.bottom + 3.1f * U))
        for (k in 0 until 4) { val x0 = cabecera.left + 5f * U + k * (cabecera.width - 10f * U) / 4f; ceja.addRect(Rect(x0, cabecera.top + 4.2f * U, x0 + (cabecera.width - 10f * U) / 4f - 6f * U, cabecera.top + 6f * U)) }
        renglonesCuenta.forEach { impreso.addRect(Rect(it.left - 2f * U, it.bottom - 0.2f * U, it.right + 2f * U, it.bottom + 0.25f * U)) }
        val cuerpo = Rect(A.left + 5f * U, A.top + 75f * U, A.right - 5f * U, A.bottom - 7f * U)
        fun marco(r: Rect, g: Float) {
            impreso.addRect(Rect(r.left, r.top, r.right, r.top + g)); impreso.addRect(Rect(r.left, r.bottom - g, r.right, r.bottom))
            impreso.addRect(Rect(r.left, r.top, r.left + g, r.bottom)); impreso.addRect(Rect(r.right - g, r.top, r.right, r.bottom))
        }
        marco(cuerpo, 0.5f * U)
        val col = cuerpo.right - 22f * U
        impreso.addRect(Rect(col, cuerpo.top, col + 0.45f * U, cuerpo.bottom))
        var y = cuerpo.top + 5f * U; var fila = 0
        while (y + 6f * U < cuerpo.bottom && fila < 8) {
            val caja = Rect(cuerpo.left + 4f * U, y, cuerpo.left + 9f * U, y + 5f * U)
            casillas.addRect(caja)
            casillas.addRect(Rect(col + 8.5f * U, y, col + 13.5f * U, y + 5f * U))
            impreso.addRect(Rect(cuerpo.left + 12f * U, y + 5f * U, col - 3f * U, y + 5.4f * U))
            if (y + 10.5f * U < cuerpo.bottom - 2f * U) impreso.addRect(Rect(cuerpo.left + 0.5f * U, y + 8.5f * U, cuerpo.right - 0.5f * U, y + 8.8f * U))
            // La marca de lápiz del supervisor en unas casillas (y un trazo de lápiz en el renglón).
            if (azar(semilla + 90, fila) < 0.6f) {
                marcas.moveTo(caja.left + 0.6f * U, caja.top + 2.4f * U); marcas.lineTo(caja.left + 2.2f * U, caja.bottom - 0.6f * U)
                marcas.lineTo(caja.right + 1.2f * U, caja.top - 1.4f * U)
            }
            if (azar(semilla + 91, fila) < 0.35f) { val cx = col + 11f * U; marcas.moveTo(cx - 2.4f * U, y + 0.2f * U); marcas.lineTo(cx + 2.4f * U, y + 4.8f * U); marcas.moveTo(cx + 2.4f * U, y + 0.2f * U); marcas.lineTo(cx - 2.4f * U, y + 4.8f * U) }
            y += 9f * U; fila++
        }

        // El informe de debajo: la gráfica de las lecturas (la cuadrícula, los ejes y la curva con sus puntos) y sus renglones.
        val D = debajo
        val g = Rect(D.left + 14f * U, D.top + 24f * U, D.right - 10f * U, D.top + 96f * U)
        var gx = g.left + 9f * U
        while (gx < g.right) { cuadricula.addRect(Rect(gx, g.top, gx + 0.35f * U, g.bottom)); gx += 9f * U }
        var gy = g.bottom - 9f * U
        while (gy > g.top) { cuadricula.addRect(Rect(g.left, gy, g.right, gy + 0.35f * U)); gy -= 9f * U }
        ejes.addRect(Rect(g.left - 0.4f * U, g.top, g.left + 0.4f * U, g.bottom)); ejes.addRect(Rect(g.left, g.bottom - 0.4f * U, g.right, g.bottom + 0.4f * U))
        for (k in 0..6) ejes.addRect(Rect(g.left - 2.5f * U, g.bottom - k * 9f * U - 0.3f * U, g.left, g.bottom - k * 9f * U + 0.3f * U))
        val puntos = 11
        for (i in 0 until puntos) {
            val x = g.left + 4f * U + (g.width - 8f * U) * i / (puntos - 1f)
            val nivel = 0.5f + 0.28f * sin(i * 0.9f + semilla % 7) + 0.18f * (azar(semilla + 92, i) - 0.5f)
            val py = g.bottom - g.height * nivel.coerceIn(0.08f, 0.94f)
            if (i == 0) curva.moveTo(x, py) else curva.lineTo(x, py)
            lecturas.addOval(Rect(x - 1.1f * U, py - 1.1f * U, x + 1.1f * U, py + 1.1f * U))
        }
        var ry = g.bottom + 10f * U
        while (ry < D.bottom - 8f * U) { renglonesInforme.addRect(Rect(D.left + 10f * U, ry, D.right - 10f * U - 22f * U * azar(semilla + 93, ry.toInt()), ry + 0.4f * U)); ry += 8f * U }
        marco(Rect(D.left + 5f * U, D.top + 12f * U, D.right - 5f * U, D.top + 15f * U), 0.4f * U)

        // La pinza: la mordaza descansa en el montón (corrida con él) y se abre algo más cuanto más grueso.
        placa = Rect(bx - 24f * U, t + 1f * U, bx + 24f * U, t + 14f * U)
        rodillo = Rect(bx - 27f * U, t + 11.5f * U, bx + 27f * U, t + 15.5f * U)
        val dv = Offset(v.x * 0.5f, v.y * 0.35f)
        val m0 = t + 15f * U + dv.y; val m1 = t + 29f * U + dv.y
        mordaza = Path().apply {
            moveTo(bx - 26f * U + dv.x, m0)
            lineTo(bx + 26f * U + dv.x, m0)
            lineTo(bx + 30f * U + dv.x, m1 - 3f * U)
            quadraticTo(bx + 30.5f * U + dv.x, m1, bx + 27f * U + dv.x, m1)
            lineTo(bx - 27f * U + dv.x, m1)
            quadraticTo(bx - 30.5f * U + dv.x, m1, bx - 30f * U + dv.x, m1 - 3f * U)
            close()
        }
        labio = Rect(bx - 28f * U + dv.x, m1 - 3.2f * U, bx + 28f * U + dv.x, m1)
        palanca.apply {
            moveTo(bx - 19f * U, t + 8f * U)
            lineTo(bx - 16f * U, t - 6.5f * U)
            quadraticTo(bx - 15f * U, t - 10f * U, bx - 11.5f * U, t - 10f * U)
            lineTo(bx + 11.5f * U, t - 10f * U)
            quadraticTo(bx + 15f * U, t - 10f * U, bx + 16f * U, t - 6.5f * U)
            lineTo(bx + 19f * U, t + 8f * U)
        }
        giro = m1
    }
}

/**
 * La carpeta de pinza del supervisor de turno ([MuebleLibretaRefugio]): el tablero de fibra prensada pardo, de pie en la cubierta
 * de la consola y apoyado en su canal, con su canto de arriba y el de la derecha; la pinza de palanca de cromo, remachada, con el
 * rodillo de la bisagra; el montón de informes, que engorda con ellos (el canto de las hojas, con las copias de calco de colores,
 * y las que asoman desparejas por abajo y a la derecha); arriba, el formulario de turno con la cabecera impresa en verde azulado
 * (el nombre, en letra de plantilla) y la cuenta escrita a máquina en sus dos renglones, las casillas con las marcas de lápiz; y
 * el cordel del lápiz, que sale de la pinza y baja por el canto. Al abrirse, el formulario se levanta sobre la pinza y deja ver
 * el informe con la gráfica de las lecturas. El tablero va en la imagen guardada (no cambia); lo demás, en cada dibujo.
 */
internal object CarpetaLibretaRefugio {
    /** La fibra prensada del tablero, su canto y su hondo. */
    val TABLA = Color(0xFF8D5F3B)
    val TABLA_CANTO = Color(0xFFB98D63)
    val TABLA_OSC = Color(0xFF5A3A22)
    /** El papel del formulario, el verde azulado de lo impreso y las copias: el canto crema del original, canario, rosa y verde agua. */
    val PAPEL = Color(0xFFF1E8CF)
    /** El papel de día: un paso más claro y más frío que el muro crema, para que el formulario se despegue de él. */
    val PAPEL_DIA = Color(0xFFF8F6EC)
    val CABECERA = Color(0xFF2C5C58)
    val COPIAS = listOf(Color(0xFFE5DABD), Color(0xFFF2D46C), Color(0xFFF0AFA4), Color(0xFFAEDCC8))
    val GRAFITO = Color(0xFF45484A)
    val CORDEL = Color(0xFFD8C8A0)

    private var formas: FormasCarpetaRefugio? = null
    private fun formas(s: SitioLibretaRefugio, hojas: Int, semilla: Int): FormasCarpetaRefugio =
        formas?.takeIf { it.w == s.w && it.h == s.h && it.U == s.U && it.hojas == hojas && it.semilla == semilla }
            ?: FormasCarpetaRefugio(s.w, s.h, s.U, hojas, semilla, s).also { formas = it }

    /** El tablero con forma de tablero: las esquinas redondas y lo de arriba apenas más estrecho (se recuesta hacia atrás). */
    private fun tableroPath(s: SitioLibretaRefugio): Path {
        val r = s.tabla; val U = s.U; val k = 6f * U; val e = 1.4f * U
        return Path().apply {
            moveTo(r.left + e + k, r.top)
            lineTo(r.right - e - k, r.top); quadraticTo(r.right - e, r.top, r.right - e * 0.85f, r.top + k)
            lineTo(r.right, r.bottom - k); quadraticTo(r.right, r.bottom, r.right - k, r.bottom)
            lineTo(r.left + k, r.bottom); quadraticTo(r.left, r.bottom, r.left, r.bottom - k)
            lineTo(r.left + e * 0.85f, r.top + k); quadraticTo(r.left + e, r.top, r.left + e + k, r.top)
            close()
        }
    }

    /**
     * El tablero, para la imagen guardada: su sombra en el tablero de mando y en el muro (de día a la derecha, de noche a la
     * izquierda, lejos de la lámpara), la sombra de contacto en la formica, la cara de fibra con su luz, sus cantos y sus roces.
     */
    fun DrawScope.tablero(s: SitioLibretaRefugio, a: AireRefugio) {
        val U = s.U; val u = density
        val r = s.tabla
        val p = tableroPath(s)
        val so = if (a.oscuro) Offset(-9f * U, 3f * U) else Offset(11f * U, 4f * U)
        // De día, la penumbra ancha del lado opuesto a las luminarias: el muro baja un paso detrás de la carpeta.
        if (!a.oscuro) translate(so.x * 1.7f, so.y * 1.6f) { drawPath(p, a.sombra(0.09f)) }
        translate(so.x, so.y) { drawPath(p, a.sombra(if (a.oscuro) 0.5f else 0.3f)) }
        translate(so.x * 0.4f, so.y * 0.5f) { drawPath(p, a.sombra(if (a.oscuro) 0.25f else 0.16f)) }
        drawOval(a.sombra(if (a.oscuro) 0.7f else 0.45f), Offset(r.left - 3f * U, r.bottom - 3f * U), Size(r.width + 7f * U, 6.5f * U))
        // El canto de la derecha (se ve un poco: el tablero está a la izquierda del centro) y el de arriba, que mira al techo.
        val ld = s.luz(a, Offset(r.right, r.center.y))
        drawPath(p, ld.c(TABLA_OSC).let { mezcla(it, a.hondo, 0.2f) }, style = Stroke(2.2f * U))
        translate(1.8f * U, 0f) { drawPath(p, ld.c(TABLA_OSC)) }
        val la = s.luz(a, Offset(r.center.x - 30f * U, r.top))
        drawRoundRect(if (a.oscuro) la.c(TABLA_CANTO) else la.c(mezcla(TABLA_CANTO, P.LUZ_TECHO, 0.25f)), Offset(r.left + 4f * U, r.top - 2.2f * U), Size(r.width - 6f * U, 3f * U), CornerRadius(1.5f * U))
        // La cara: la fibra con la luz de cada sitio, las manchas calmadas de la fibra y los roces.
        clipPath(p) {
            with(s) { campo(a, r, TABLA, paso = 4f) }
            pinceladas(r, if (a.oscuro) a.hondo else TABLA_OSC, 8501, 14, u, 0.07f)
            val roces = listOf(Offset(r.left + 8f * U, r.bottom - 10f * U), Offset(r.right - 12f * U, r.bottom - 6f * U), Offset(r.left + 14f * U, r.top + 50f * U))
            roces.forEach { c -> val l = s.luz(a, c); drawOval(l.c(TABLA_CANTO).copy(alpha = 0.35f), Offset(c.x - 6f * U, c.y - 2f * U), Size(12f * U, 4f * U)) }
            // El bisel claro de la cara, arriba y a la izquierda; de noche, el filo frío del fósforo a la izquierda y el ámbar a la derecha.
            val li = s.luz(a, Offset(r.left, r.center.y + 30f * U))
            drawRect(if (a.oscuro) li.filo(0.9f) else li.b(0.35f), Offset(r.left, r.top), Size(1.6f * U, r.height))
            drawRect(if (a.oscuro) la.filo(0.6f) else la.b(0.4f), Offset(r.left, r.top), Size(r.width, 1.2f * U))
            if (a.oscuro) { val lr = s.luz(a, Offset(r.right, r.top + 70f * U)); drawRect(lr.filo(0.9f), Offset(r.right - 1.8f * U, r.top), Size(1.8f * U, r.height * 0.7f)) }
        }
    }

    fun DrawScope.carpeta(e: EstadoLibreta, s: SitioLibretaRefugio, a: AireRefugio, medidor: TextMeasurer) {
        val f = formas(s, e.hojas, e.semilla)
        val U = s.U
        val ab = e.abierto.coerceIn(0f, 1f)
        // El montón: las copias que asoman, el casco, el canto de cada hoja con su color y las rayas entre hojas.
        val lc = s.luz(a, Offset(s.papel.right - 20f * U, s.papel.bottom - 30f * U))
        for (ci in 1..3) drawPath(f.asoman[ci], lc.c(COPIAS[ci]))
        for (ci in 1..3) drawPath(f.asoman[ci], lc.s(0.12f), style = Stroke(0.5f * U))
        drawPath(f.casco, lc.c(mezcla(COPIAS[0], P.CREMA_OSC, 0.5f)))
        for (ci in 0..3) drawPath(f.bandas[ci], lc.c(COPIAS[ci]))
        drawPath(f.rayas, lc.s(0.24f))
        // La sombra del formulario en el canto del montón.
        val A = f.arriba
        drawRect(lc.s(0.2f), Offset(A.left + 2f * U, A.bottom), Size(A.width, 1.1f * U))
        drawRect(lc.s(0.2f), Offset(A.right, A.top + 2f * U), Size(1.1f * U, A.height - 1f * U))

        // Al abrirse, el formulario gira sobre la mordaza: primero se acorta hacia ella (se levanta hacia quien mira) y, pasada la
        // vertical, queda de pie detrás de la pinza, recostado en el muro, enseñando el revés.
        val giro = cos(ab * 0.8f * Math.PI.toFloat())
        if (ab > 0.001f) informe(f, s, a)
        val pivote = Offset(A.center.x, f.giro)
        if (giro >= 0f) {
            if (ab > 0.001f) withTransform({ scale(1f, giro, pivote) }) { formulario(e, f, s, a, medidor) }
            else formulario(e, f, s, a, medidor)
        } else {
            withTransform({ scale(1f, -minOf(0.32f, -giro), pivote) }) { dorso(f, s, a) }
        }
        pinza(f, s, a)
        cordel(s, a)
    }

    /** El formulario de arriba: el papel con su luz, la cabecera con el nombre, la cuenta a máquina, lo impreso y el lápiz. */
    private fun DrawScope.formulario(e: EstadoLibreta, f: FormasCarpetaRefugio, s: SitioLibretaRefugio, a: AireRefugio, medidor: TextMeasurer) {
        val U = s.U; val u = density
        val A = f.arriba
        val y = A.center.y
        val papel = if (a.oscuro) PAPEL else PAPEL_DIA
        val cols = List(5) { j -> s.luz(a, Offset(A.left + A.width * j / 4f, y)).c(papel) }
        drawRect(Brush.horizontalGradient(cols, A.left, A.right), A.topLeft, A.size)
        drawRect(Brush.verticalGradient(listOf(a.sombra(0f), a.sombra(if (a.oscuro) 0.22f else 0.07f)), A.top + A.height * 0.4f, A.bottom), A.topLeft, A.size)
        val H = f.cabecera
        val cab = List(3) { j -> s.luz(a, Offset(H.left + H.width * j / 2f, H.center.y)).c(CABECERA) }
        drawRect(Brush.horizontalGradient(cab, H.left, H.right), H.topLeft, H.size)
        val l0 = s.luz(a, A.center)
        drawPath(f.impreso, l0.c(CABECERA).copy(alpha = 0.6f))
        drawPath(f.casillas, l0.c(CABECERA).copy(alpha = 0.75f), style = Stroke(0.55f * u))
        drawPath(f.marcas, l0.c(GRAFITO).copy(alpha = 0.8f), style = Stroke(0.85f * u, cap = StrokeCap.Round, join = StrokeJoin.Round))
        // La ceja de la cabecera: cuatro avisos del formulario, en tiras claras sin letra.
        drawPath(f.ceja, cab[1].let { mezcla(it, papel, 0.45f) }.copy(alpha = 0.55f))
        // El nombre y la cuenta.
        val t = textos(e, f, s, a, medidor, cab[1], cols[2])
        t.forEachIndexed { i, capa ->
            if (capa == null) return@forEachIndexed
            val caja = when (i) {
                0 -> if (t[1] == null) f.cajaNombre else Rect(f.cajaNombre.left, f.cajaNombre.top - 4f * U, f.cajaNombre.right, f.cajaNombre.center.y - 2f * U)
                1 -> Rect(f.cajaNombre.left, f.cajaNombre.center.y - 2f * U, f.cajaNombre.right, f.cajaNombre.bottom)
                else -> f.renglonesCuenta[i - 2]
            }
            drawText(capa, topLeft = Offset(caja.center.x - capa.size.width / 2f, caja.center.y - capa.size.height / 2f))
        }
        // El canto del papel: de día un hilo de luz arriba y a la izquierda; de noche, el filo de cada luz.
        val li = s.luz(a, Offset(A.left, A.center.y + 30f * U)); val ld = s.luz(a, Offset(A.right, A.top + 50f * U))
        if (a.oscuro) { drawRect(li.filo(0.8f), Offset(A.left, A.top), Size(1.2f * U, A.height)); drawRect(ld.filo(0.7f), Offset(A.right - 1.2f * U, A.top), Size(1.2f * U, A.height)) }
        else drawRect(l0.b(0.5f), Offset(A.left, A.top), Size(0.9f * U, A.height))
    }

    /** El informe que queda a la vista al levantar el formulario: el papel, su ceja, la gráfica de las lecturas y sus renglones. */
    private fun DrawScope.informe(f: FormasCarpetaRefugio, s: SitioLibretaRefugio, a: AireRefugio) {
        val u = density
        val D = f.debajo
        val cols = List(4) { j -> s.luz(a, Offset(D.left + D.width * j / 3f, D.center.y)).c(mezcla(PAPEL, COPIAS[1], 0.18f)) }
        drawRect(Brush.horizontalGradient(cols, D.left, D.right), D.topLeft, D.size)
        val l = s.luz(a, D.center)
        drawPath(f.cuadricula, l.c(CABECERA).copy(alpha = 0.28f))
        drawPath(f.renglonesInforme, l.c(CABECERA).copy(alpha = 0.45f))
        drawPath(f.ejes, l.c(P.TINTA).copy(alpha = 0.8f))
        drawPath(f.curva, l.c(P.TOMATE), style = Stroke(1.1f * u, join = StrokeJoin.Round))
        drawPath(f.lecturas, l.c(P.TOMATE))
    }

    /** El revés del formulario, levantado sobre la pinza: el papel algo más hondo, con la cabecera que se transparenta. */
    private fun DrawScope.dorso(f: FormasCarpetaRefugio, s: SitioLibretaRefugio, a: AireRefugio) {
        val A = f.arriba
        val l = s.luz(a, A.center)
        drawRect(l.c(mezcla(PAPEL, P.CREMA_OSC, 0.3f)), A.topLeft, A.size)
        drawRect(l.c(CABECERA).copy(alpha = 0.12f), f.cabecera.topLeft, f.cabecera.size)
        // El doblez junto a la mordaza, en sombra, y la luz que coge más arriba.
        drawRect(Brush.verticalGradient(listOf(l.s(0.35f), l.s(0f)), f.giro, f.giro + 70f * s.U), A.topLeft, A.size)
    }

    /** La pinza de palanca: la sombra de la palanca en el muro, la placa remachada, el rodillo, la mordaza con su labio, la palanca. */
    private fun DrawScope.pinza(f: FormasCarpetaRefugio, s: SitioLibretaRefugio, a: AireRefugio) {
        val U = s.U; val u = density
        val t = s.tabla.top; val bx = s.bx
        val l = s.luz(a, Offset(bx, t + 10f * U))
        val so = if (a.oscuro) Offset(-4f * U, 3.5f * U) else Offset(4.5f * U, 4f * U)
        translate(so.x, so.y) { drawPath(f.palanca, l.s(0.3f), style = Stroke(3.2f * U, cap = StrokeCap.Round, join = StrokeJoin.Round)) }
        // La sombra de la mordaza en el formulario.
        translate(so.x * 0.5f, so.y * 0.6f) { drawPath(f.mordaza, l.s(if (a.oscuro) 0.5f else 0.3f)) }
        val pl = f.placa
        drawRoundRect(l.s(0.3f), pl.topLeft + Offset(1.2f * U, 1.5f * U), pl.size, CornerRadius(3f * U))
        drawRoundRect(l.c(P.CROMO_OSC), pl.topLeft, pl.size, CornerRadius(3f * U))
        cromoRefugio(pl.deflate(0.9f * U), l, brillo = 0.6f)
        listOf(bx - 18f * U, bx + 18f * U).forEach { x ->
            val c = Offset(x, t + 6.5f * U)
            drawCircle(l.c(P.CROMO_OSC), 2.3f * U, c)
            drawCircle(l.c(P.CROMO), 1.6f * U, c)
            drawCircle(l.b(0.8f), 0.7f * U, c - Offset(0.5f * U, 0.5f * U))
        }
        // La rendija entre la bisagra y la mordaza: más abierta cuanto más grueso el montón.
        drawRect(l.c(P.TINTA), Offset(f.rodillo.left + 1f * U, f.rodillo.bottom - 0.5f * U), Size(f.rodillo.width - 2f * U, 0.8f * U + 0.18f * s.g))
        cromoRefugio(f.rodillo, l, brillo = 0.8f)
        // La mordaza, con la nervadura estampada y el labio enrollado abajo.
        val lm = s.luz(a, Offset(bx, f.giro - 6f * U))
        clipPath(f.mordaza) {
            val b = f.mordaza.getBounds()
            cromoRefugio(b, lm, brillo = 0.7f)
            drawRoundRect(lm.s(0.22f), Offset(b.left + 9f * U, b.top + 3f * U), Size(b.width - 18f * U, 5f * U), CornerRadius(2.5f * U))
            drawRoundRect(lm.b(0.55f), Offset(b.left + 9f * U, b.top + 7.4f * U), Size(b.width - 18f * U, 0.8f * U), CornerRadius(0.4f * U))
            val lb = f.labio
            drawRect(Brush.verticalGradient(listOf(lm.c(P.CROMO_LUZ), lm.c(P.CROMO), lm.c(P.CROMO_OSC)), lb.top, lb.bottom), lb.topLeft, lb.size)
            drawRect(lm.b(0.9f), Offset(lb.left, lb.top + 0.6f * U), Size(lb.width, 0.7f * u))
            if (a.oscuro) drawRect(lm.filo(0.8f), Offset(b.right - 6f * U, b.top), Size(6f * U, b.height))
        }
        // La palanca, de alambre plano de cromo.
        drawPath(f.palanca, l.c(P.CROMO_OSC), style = Stroke(3.4f * U, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawPath(f.palanca, l.c(P.CROMO), style = Stroke(2f * U, cap = StrokeCap.Round, join = StrokeJoin.Round))
        translate(-0.5f * U, -0.6f * U) { drawPath(f.palanca, l.b(0.75f), style = Stroke(0.7f * u, cap = StrokeCap.Round)) }
        if (a.oscuro) translate(0.6f * U, 0f) { drawPath(f.palanca, l.filo(0.6f), style = Stroke(0.8f * u, cap = StrokeCap.Round)) }
    }

    /** El cordel del lápiz: sale de la pinza, cruza el formulario por arriba a la derecha y baja por el canto del tablero hasta la goma. */
    private fun DrawScope.cordel(s: SitioLibretaRefugio, a: AireRefugio) {
        val U = s.U; val u = density
        val t = s.tabla.top; val r = s.tabla
        val fin = Offset(r.right + 18f * U, s.canto - 8.5f * U)
        val p = Path().apply {
            moveTo(s.bx + 25f * U, t + 9f * U)
            cubicTo(s.bx + 40f * U, t + 9f * U, r.right - 6f * U, t + 14f * U, r.right - 4.5f * U, t + 34f * U)
            cubicTo(r.right - 3f * U, t + 80f * U, r.right - 5.5f * U, r.bottom - 50f * U, r.right - 3.5f * U, r.bottom - 12f * U)
            quadraticTo(r.right - 1f * U, r.bottom + 1f * U, fin.x, fin.y)
        }
        val l = s.luz(a, Offset(r.right, t + 80f * U))
        val so = if (a.oscuro) Offset(-2f * U, 2f * U) else Offset(2.5f * U, 2.2f * U)
        translate(so.x, so.y) { drawPath(p, l.s(0.25f), style = Stroke(1.1f * U)) }
        drawPath(p, l.c(CORDEL), style = Stroke(1.1f * U, cap = StrokeCap.Round))
        drawPath(p, l.b(0.4f), style = Stroke(0.4f * u))
        // El nudo en el ojal de la placa.
        drawCircle(l.c(mezcla(CORDEL, P.OCRE, 0.3f)), 1.5f * U, Offset(s.bx + 25f * U, t + 9f * U))
    }

    // ---------------------------------------------------------------- el nombre y la cuenta, medidos una vez

    private var claveTextos = ""
    private var textos: Array<TextLayoutResult?> = arrayOfNulls(4)

    private fun contraste(a: Color, b: Color): Float {
        val la = luminanciaRefugio(a) + 0.05f; val lb = luminanciaRefugio(b) + 0.05f
        return maxOf(la, lb) / minOf(la, lb)
    }

    /** La tinta que se lee sobre [fondo] (4.5:1 o más): se parte de [base] y se lleva hacia el claro o el oscuro que haga falta. */
    private fun legible(base: Color, fondo: Color): Color {
        if (contraste(base, fondo) >= 4.6f) return base
        val hacia = if (luminanciaRefugio(fondo) < 0.18f) Color(0xFFFFFBF0) else Color(0xFF0B0F0C)
        var k = 0.15f
        while (k < 1f) { val c = mezcla(base, hacia, k); if (contraste(c, fondo) >= 4.6f) return c; k += 0.15f }
        return hacia
    }

    /** [texto] en dos renglones, partido en el espacio más cerca de la mitad. */
    private fun partir(texto: String): List<String> {
        val medio = texto.length / 2
        val c = texto.indices.filter { texto[it] == ' ' }.minByOrNull { kotlin.math.abs(it - medio) } ?: return listOf(texto)
        return listOf(texto.substring(0, c), texto.substring(c + 1))
    }

    /**
     * El nombre (en uno o dos renglones: [0] y [1]) y los dos renglones de la cuenta ([2] y [3]), medidos una vez por texto, tamaño,
     * modo y escala. El nombre va en letra de plantilla, en claro sobre la cabecera; la cuenta, a máquina, en la tinta del papel.
     */
    private fun DrawScope.textos(e: EstadoLibreta, f: FormasCarpetaRefugio, s: SitioLibretaRefugio, a: AireRefugio, medidor: TextMeasurer, cabecera: Color, papel: Color): Array<TextLayoutResult?> {
        val clave = "${e.nombre}|${e.cuenta}|${f.w}|${f.h}|${f.hojas}|${a.oscuro}|$density|$fontScale"
        if (clave == claveTextos) return textos
        val U = s.U
        val nombre = e.nombre.uppercase()
        val caja = f.cajaNombre
        val claro = legible(s.luz(a, caja.center).c(P.VINILO), cabecera)
        val tinta = legible(s.luz(a, f.renglonesCuenta[0].center).tinta(papel), papel)
        val letra: FontFamily = LetraExtra.estarcido
        val ancho = medidor.measure(nombre, TextStyle(fontFamily = letra, fontSize = 13.5f.sp, letterSpacing = 0.6f.sp), maxLines = 1, softWrap = false).size.width
        val renglones = if (ancho <= caja.width) listOf(nombre) else partir(nombre)
        val alto = if (renglones.size == 1) caja.height else caja.height / 2f + 3f * U
        val n0 = capaEn(medidor, renglones[0], Rect(0f, 0f, caja.width, alto), letra, claro, if (renglones.size == 1) 13.5f else 11.5f, espaciado = 0.6f, minimo = 7f)
        val n1 = if (renglones.size > 1) capaEn(medidor, renglones[1], Rect(0f, 0f, caja.width, alto), letra, claro, 11.5f, espaciado = 0.6f, minimo = 7f) else null
        val i = e.cuenta.indexOf(" · ")
        val uno = if (i > 0) e.cuenta.substring(0, i).trim() else e.cuenta
        val dos = if (i > 0) e.cuenta.substring(i + 3).trim() else ""
        val r = f.renglonesCuenta[0]
        val c0 = capaEn(medidor, uno, Rect(0f, 0f, r.width, r.height), P.LETRA, tinta, 13f, minimo = 8f)
        val c1 = capaEn(medidor, dos, Rect(0f, 0f, r.width, r.height), P.LETRA, tinta, 13f, minimo = 8f)
        textos = arrayOf(n0, n1, c0, c1)
        claveTextos = clave
        return textos
    }
}
