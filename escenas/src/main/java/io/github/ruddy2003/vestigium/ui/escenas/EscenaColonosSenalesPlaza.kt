package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraColonos.p
import io.github.ruddy2003.vestigium.ui.escenas.CamaraColonos.plaza
import io.github.ruddy2003.vestigium.ui.escenas.EscenaColonos.Senal
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.resplandor
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Semilla
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Lo que dejan los días del cuento en la plaza y en la puerta de Ruth (ronda de exteriores) **[Diseño propio]**: las sillas en corro de
 * las canciones, las canastas de elotes, la olla del jabón, el montón con su sillón de la noche larga, la radio en su
 * barril, el tendedero de mantas de colores de las fiestas, las cubetas de la siembra, los costales de los filtros, el
 * granizo; lo que queda desde su día (el pozo, el carro apartado junto a las trojes, la puerta de la milpa con su
 * alambre); y, en la puerta, su estado (entornada, cerrada o atrancada), el trapo negro del luto, las dos tazas, la
 * revista de Nora y el saco de sal o la caja del cereal. Todo a la escala de la plaza: pocas piezas, grandes y sencillas.
 */
internal object SenalesPlazaColonos {
    private val C = ColorColonos
    private fun lejos(z: Float) = CamaraColonos.lejos(z)

    /** El color de [c] con la normal [n] en el punto (x, y, z) de la plaza: con su sol, la sombra de la casa y la lumbre. */
    private fun tono(v: MiradaColonos, c: Color, n: V3, x: Float, y: Float, z: Float): Color {
        val lumbre = v.lumbreEn(x, z) * 0.7f
        val tapada = v.tarde && y < CamaraColonos.sombraDeLaCasa(x, z, v.sol)
        return if (tapada) v.caraEnSombra(c, n, lejos(z), lumbre) else v.cara(c, n, lejos(z), lumbre)
    }

    /** La sombra de contacto de algo que pisa en (x, z), de [ancho] metros. */
    private fun DrawScope.pisa(x: Float, z: Float, ancho: Float, fondo: Float = 0.4f) {
        val c = p(x, plaza(z), z); val k = CamaraColonos.k(z)
        drawOval(lerp(CamaraColonos.SOMBRA, C.NEGRA, 0.55f).copy(alpha = 0.42f), Offset(c.x - ancho / 2f * k, c.y - fondo * 0.2f * k), Size(ancho * k, fondo * 0.4f * k))
    }

    // ---------------------------------------------------------------- En la plaza (antes de la milpa)

    fun DrawScope.enLaPlaza(v: MiradaColonos) {
        if (v.encierro) return
        val s = v.senales; val m = v.m
        if (Senal.GRANIZO_EN_EL_SUELO in s) granizo(v)
        if (Senal.COSTALES_EN_LA_ORILLA in s) costalesDeLosFiltros(v)
        if (EscenaColonos.pozo(m)) pozo(v)
        if (EscenaColonos.carro(m)) carroApartado(v)
        if (Senal.MANTAS_DE_COLORES in s || Senal.MANTA_EN_LA_CASA_AZUL in s) mantas(v)
        if (Senal.RADIO_EN_LA_PLAZA in s && ObjetosColonos.elCuadroPinta(m, "radio")) radioEnLaPlaza(v)
        if (Senal.OLLA_DE_JABON in s) olla(v)
        if (Senal.CANASTAS_DE_ELOTES in s) canastas(v)
        if (Senal.MONTON_CON_SILLON in s) monton(v)
        if (Senal.SILLAS_EN_CORRO in s) sillas(v)
        if (Senal.CUBETAS_EN_FILA in s) cubetas(v)
    }

    /** El granizo de la tormenta: bolitas blancas en la tierra roja de la plaza. */
    private fun DrawScope.granizo(v: MiradaColonos) {
        val az = Azar(Semilla.de("colonos", "granizo"))
        val blanco = v.cara(C.NIEVE, V3(0f, 1f, 0f), 0.02f)
        repeat(320) {
            val z = az.entre(6.9f, 10.6f); val x = az.entre(-8f, 7f); val c = p(x, plaza(z), z); val r = 0.035f * CamaraColonos.k(z)
            drawCircle(blanco.copy(alpha = 0.85f), r.coerceAtLeast(0.6f), c)
        }
    }

    /** Los filtros (10 feb): al pie de la torre, la pila de costales de arena lavada y de carbón, y la arena vieja, negra. */
    private fun DrawScope.costalesDeLosFiltros(v: MiradaColonos) {
        val arena = lerp(C.GACETA, C.ESPIGA, 0.3f); val carbon = lerp(C.NEGRA, C.LAMINA_OSC, 0.3f)
        val x0 = -1.85f; val z0 = 9.55f
        val vieja = p(x0 + 0.9f, plaza(z0 + 0.2f), z0 + 0.2f); val k = CamaraColonos.k(z0)
        drawOval(tono(v, lerp(C.NEGRA, C.TIERRA, 0.2f), V3(0f, 1f, -0.4f), x0 + 0.9f, 0f, z0), Offset(vieja.x - 0.5f * k, vieja.y - 0.28f * k), Size(1.0f * k, 0.34f * k))
        for ((i, c) in listOf(arena, carbon, arena, carbon, arena).withIndex()) {
            val x = x0 + 0.42f * (i % 3) + (if (i >= 3) 0.21f else 0f); val y = if (i >= 3) 0.3f else 0f; val z = z0 - 0.05f * i
            costal(v, x, y, z, c)
        }
    }

    /** Un costal tumbado de 0.5 m, con su lado de luz y su atadura. */
    private fun DrawScope.costal(v: MiradaColonos, x: Float, y: Float, z: Float, c: Color) {
        val g = plaza(z) + y; val k = CamaraColonos.k(z); val a = p(x, g, z)
        if (y == 0f) pisa(x, z, 0.55f)
        val luz = tono(v, c, V3(-0.4f, 0.6f, -0.7f), x, g, z); val sombra = tono(v, c, V3(0.7f, -0.2f, -0.6f), x, g, z)
        drawRoundRect(Brush.verticalGradient(listOf(lerp(luz, Color.White, 0.06f), sombra), a.y - 0.32f * k, a.y), Offset(a.x - 0.26f * k, a.y - 0.32f * k), Size(0.52f * k, 0.32f * k), CornerRadius(0.12f * k))
        drawLine(lerp(sombra, C.NEGRA, 0.3f), a + Offset(0.16f * k, -0.3f * k), a + Offset(0.18f * k, -0.02f * k), 0.6f)
    }

    /**
     * El pozo de Joaquín, junto a la milpa: el brocal de piedra del arroyo, redondo, con su boca oscura; los dos palos y el
     * travesaño con la polea, y la cubeta colgada de su cuerda.
     */
    private fun DrawScope.pozo(v: MiradaColonos) {
        val x = 2.95f; val z = 8.55f; val g = plaza(z); val k = CamaraColonos.k(z); val r = 0.48f; val alto = 0.62f
        pisa(x, z, 1.2f, 0.7f)
        val piedra = tono(v, C.PIEDRA, V3(-0.3f, 0.1f, -1f), x, g, z); val lado = tono(v, C.PIEDRA, V3(0.8f, 0f, -0.5f), x, g, z)
        val base = p(x, g, z); val arriba = p(x, g + alto, z)
        // El brocal: el cilindro de piedra (con su lado de sombra) y sus hiladas.
        drawPath(Path().apply {
            moveTo(base.x - r * k, arriba.y); lineTo(base.x - r * k, base.y)
            cubicTo(base.x - r * k, base.y + 0.18f * k, base.x + r * k, base.y + 0.18f * k, base.x + r * k, base.y)
            lineTo(base.x + r * k, arriba.y); close()
        }, Brush.horizontalGradient(listOf(lerp(piedra, Color.White, 0.08f), piedra, lado), base.x - r * k, base.x + r * k))
        val az = Azar(Semilla.de("colonos", "pozo"))
        for (fila in 1..3) {
            val y = arriba.y + (base.y - arriba.y) * fila / 4f
            drawPath(Path().apply { moveTo(base.x - r * k, y); cubicTo(base.x - r * k, y + 0.16f * k, base.x + r * k, y + 0.16f * k, base.x + r * k, y) }, lerp(lado, C.NEGRA, 0.3f).copy(alpha = 0.6f), style = Stroke(0.6f))
            repeat(3) { val px = base.x + az.entre(-0.8f, 0.8f) * r * k; drawLine(lerp(lado, C.NEGRA, 0.25f).copy(alpha = 0.5f), Offset(px, y - (base.y - arriba.y) / 4f + 1f), Offset(px, y + 0.1f * k), 0.5f) }
        }
        // La boca: el canto con luz y el agua honda.
        drawOval(v.cara(lerp(C.PIEDRA, C.CAL, 0.2f), V3(0f, 1f, 0f), lejos(z), v.lumbreEn(x, z) * 0.7f), Offset(base.x - r * k, arriba.y - 0.16f * k), Size(2f * r * k, 0.32f * k))
        drawOval(lerp(C.NEGRA, Color(0xFF141418), 0.5f), Offset(base.x - (r - 0.1f) * k, arriba.y - 0.1f * k), Size(2f * (r - 0.1f) * k, 0.2f * k))
        // Los palos, el travesaño y la cubeta.
        val madera = tono(v, C.TABLA_OSC, V3(-0.5f, 0f, -1f), x, g, z)
        for (dx in listOf(-r - 0.04f, r + 0.04f)) drawLine(madera, p(x + dx, g, z), p(x + dx, g + 1.55f, z), 0.08f * k)
        drawLine(lerp(madera, Color.White, 0.1f), p(x - r - 0.15f, g + 1.5f, z), p(x + r + 0.15f, g + 1.5f, z), 0.08f * k, StrokeCap.Round)
        val cuerda = lerp(C.ESPIGA, C.TABLA, 0.4f)
        drawLine(tono(v, cuerda, V3(0f, 0f, -1f), x, g, z), p(x + 0.05f, g + 1.5f, z), p(x + 0.05f, g + alto + 0.38f, z), 0.6f)
        val cubeta = p(x + 0.05f, g + alto + 0.2f, z)
        drawPath(poligono(cubeta + Offset(-0.12f * k, -0.17f * k), cubeta + Offset(0.12f * k, -0.17f * k), cubeta + Offset(0.09f * k, 0.05f * k), cubeta + Offset(-0.09f * k, 0.05f * k)), tono(v, C.LAMINA, V3(-0.4f, 0f, -1f), x, g, z))
    }

    /**
     * El carro de dos ruedas, apartado junto a la troje de la derecha, **de pie sobre su culata** (como se guarda un carro
     * de varas): la caja vertical, la rueda que se ve y las dos varas al aire. Enmarca el cuadro por la derecha.
     */
    private fun DrawScope.carroApartado(v: MiradaColonos) {
        val x = 6.95f; val z = 9.55f; val g = plaza(z); val k = CamaraColonos.k(z)
        val madera = lerp(C.TABLA, C.OXIDO, 0.25f)
        pisa(x + 0.2f, z, 1.6f)
        val frente = tono(v, madera, V3(-0.6f, 0.1f, -0.8f), x, g, z); val canto = tono(v, madera, V3(-1f, 0f, -0.2f), x, g, z)
        // Las varas, al aire, hacia arriba y un poco a la derecha.
        for (dx in listOf(-0.32f, 0.3f)) drawLine(lerp(canto, C.NEGRA, 0.2f), p(x + dx, g + 1.1f, z + 0.1f), p(x + dx * 0.6f + 0.25f, g + 3.1f, z + 0.35f), 0.075f * k, StrokeCap.Round)
        // La caja, de pie: el fondo de tablas visto de frente y su canto.
        val a = p(x - 0.55f, g, z); val b = p(x + 0.55f, g + 1.25f, z)
        drawRect(frente, Offset(a.x, b.y), Size(b.x - a.x, a.y - b.y))
        drawRect(canto, Offset(a.x - 0.12f * k, b.y + 0.04f * k), Size(0.12f * k, a.y - b.y - 0.04f * k))
        for (i in 1..3) { val y = b.y + (a.y - b.y) * i / 4f; drawLine(lerp(frente, C.NEGRA, 0.3f), Offset(a.x, y), Offset(b.x, y), 0.6f) }
        drawLine(lerp(frente, Color.White, 0.15f), Offset(a.x, b.y), Offset(b.x, b.y), 0.8f)
        // La rueda de rayos que se ve, de lado (un óvalo), en el eje a media caja.
        val rueda = lerp(tono(v, C.TABLA_OSC, V3(-1f, 0f, -0.3f), x, g, z), C.NEGRA, 0.15f)
        val e = p(x - 0.72f, g + 0.55f, z - 0.1f); val rx = 0.2f * k; val ry = 0.55f * k
        drawOval(rueda, Offset(e.x - rx, e.y - ry), Size(2f * rx, 2f * ry), style = Stroke(0.07f * k))
        for (a2 in 0 until 4) { val ang = a2 * 0.785f; drawLine(rueda, e + Offset(cos(ang) * rx, sin(ang) * ry), e - Offset(cos(ang) * rx, sin(ang) * ry), 0.035f * k) }
        drawCircle(lerp(rueda, C.NEGRA, 0.3f), 0.06f * k, e)
    }

    /**
     * El tendedero de las fiestas: una cuerda del poste de la campana a la casa de la radio, a dos metros, con las mantas
     * de todos los colores (tejidas con los abrigos viejos) colgadas, cada una de retazos.
     */
    private fun DrawScope.mantas(v: MiradaColonos) {
        val a = V3(EdificiosColonos.POSTE.x + 0.05f, plaza(EdificiosColonos.POSTE.y) + 2.25f, EdificiosColonos.POSTE.y)
        val b = V3(EdificiosColonos.RADIO.x0, plaza(EdificiosColonos.RADIO.z0) + 2.15f, EdificiosColonos.RADIO.z0)
        val cuerda = tono(v, lerp(C.ESPIGA, C.TABLA, 0.5f), V3(0f, 0f, -1f), 0f, a.y, a.z)
        val pa = p(a); val pb = p(b)
        fun en(f: Float): Offset = pa + (pb - pa) * f + Offset(0f, 7f * 4f * f * (1f - f))
        drawPath(Path().apply { moveTo(pa.x, pa.y); for (i in 1..12) { val q = en(i / 12f); lineTo(q.x, q.y) } }, cuerda, style = Stroke(0.7f))
        val colores = listOf(C.LADRILLO, lerp(C.AZUL, C.LAMINA, 0.2f), C.ESPIGA, lerp(C.MAIZ, C.HIERBA, 0.3f), lerp(C.OXIDO, C.LADRILLO, 0.4f), C.GACETA, C.AZUL)
        val az = Azar(Semilla.de("colonos", "mantas"))
        val k = CamaraColonos.k(a.z)
        var f = 0.07f; var i = 0
        while (f < 0.9f) {
            val w = az.entre(0.11f, 0.15f); val q0 = en(f); val q1 = en(f + w)
            val alto = az.entre(0.75f, 1.0f) * k
            val x = a.x + (b.x - a.x) * (f + w / 2f); val z = a.z + (b.z - a.z) * (f + w / 2f)
            val propio = colores[(i * 3 + 1) % colores.size]; val otro = colores[(i * 5 + 4) % colores.size]
            val luz = tono(v, propio, V3(0f, 0f, -1f), x, a.y - 0.5f, z); val luz2 = tono(v, otro, V3(0f, 0f, -1f), x, a.y - 0.5f, z)
            val manta = poligono(q0, q1, q1 + Offset(0f, alto), q0 + Offset(0f, alto * 0.97f))
            drawPath(manta, Brush.verticalGradient(listOf(luz, lerp(luz, C.NEGRA, 0.12f)), q0.y, q0.y + alto))
            // Los retazos: una franja y un cuadro de otro color; el doblez sobre la cuerda.
            drawPath(poligono(q0 + Offset(0f, alto * 0.45f), q1 + Offset(0f, alto * 0.45f), q1 + Offset(0f, alto * 0.62f), q0 + Offset(0f, alto * 0.6f)), luz2)
            val mid = (q0 + q1) / 2f
            drawRect(lerp(luz2, luz, 0.4f), Offset(mid.x - (q1.x - q0.x) * 0.2f, q0.y + alto * 0.15f), Size((q1.x - q0.x) * 0.35f, alto * 0.2f))
            drawLine(lerp(luz, Color.White, 0.18f), q0 + Offset(0f, 1f), q1 + Offset(0f, 1f), 1.2f)
            f += w + az.entre(0.03f, 0.07f); i++
        }
    }

    /** La radio del pueblo en la plaza, sobre su barril, de cara a la gente (año nuevo, la vuelta de Los Silos). */
    private fun DrawScope.radioEnLaPlaza(v: MiradaColonos) {
        val x = 0.55f; val z = 9.95f; val g = plaza(z); val k = CamaraColonos.k(z)
        pisa(x, z, 0.75f)
        barril(v, x, z, 0.3f, 0.85f, lerp(C.LAMINA, C.AZUL, 0.25f))
        val c = p(x, g + 0.85f, z)
        val caja = tono(v, lerp(C.TABLA, C.NEGRA, 0.35f), V3(0f, 0f, -1f), x, g + 1f, z)
        drawRect(caja, Offset(c.x - 0.24f * k, c.y - 0.3f * k), Size(0.48f * k, 0.3f * k))
        drawRect(lerp(caja, Color.White, 0.12f), Offset(c.x - 0.24f * k, c.y - 0.32f * k), Size(0.48f * k, 0.03f * k))
        drawCircle(lerp(caja, C.NEGRA, 0.4f), 0.08f * k, c + Offset(-0.1f * k, -0.15f * k))
        drawRect(lerp(C.BOMBILLA, caja, 0.4f), Offset(c.x + 0.04f * k, c.y - 0.22f * k), Size(0.14f * k, 0.06f * k))
        drawLine(tono(v, C.LAMINA, V3(0f, 0f, -1f), x, g + 1.2f, z), c + Offset(0.18f * k, -0.3f * k), c + Offset(0.3f * k, -0.9f * k), 0.6f)
    }

    /** Un barril de lámina de pie en (x, z), de radio [r] y [alto] metros. */
    private fun DrawScope.barril(v: MiradaColonos, x: Float, z: Float, r: Float, alto: Float, c: Color) {
        val g = plaza(z); val k = CamaraColonos.k(z); val base = p(x, g, z); val arriba = p(x, g + alto, z)
        val luz = tono(v, c, V3(-0.6f, 0.1f, -0.8f), x, g, z); val sombra = tono(v, c, V3(0.8f, 0f, -0.5f), x, g, z)
        drawPath(Path().apply {
            moveTo(base.x - r * k, arriba.y); lineTo(base.x - r * k, base.y)
            cubicTo(base.x - r * k, base.y + 0.12f * k, base.x + r * k, base.y + 0.12f * k, base.x + r * k, base.y)
            lineTo(base.x + r * k, arriba.y); close()
        }, Brush.horizontalGradient(listOf(lerp(luz, Color.White, 0.08f), luz, sombra), base.x - r * k, base.x + r * k))
        for (f in listOf(0.3f, 0.7f)) { val y = base.y + (arriba.y - base.y) * f; drawLine(lerp(sombra, C.NEGRA, 0.3f), Offset(base.x - r * k, y), Offset(base.x + r * k, y), 0.6f) }
        drawOval(v.cara(c, V3(0f, 1f, 0f), lejos(z), v.lumbreEn(x, z) * 0.7f), Offset(base.x - r * k, arriba.y - 0.08f * k), Size(2f * r * k, 0.16f * k))
    }

    /** La olla grande del jabón, de hierro, sobre tres piedras junto a la fogata, con su vapor. */
    private fun DrawScope.olla(v: MiradaColonos) {
        val x = -1.75f; val z = 9.55f; val g = plaza(z); val k = CamaraColonos.k(z)
        pisa(x, z, 0.95f)
        val piedra = tono(v, C.PIEDRA, V3(0f, 0.5f, -1f), x, g, z)
        for (dx in listOf(-0.3f, 0.3f)) { val q = p(x + dx, g, z); drawOval(piedra, Offset(q.x - 0.13f * k, q.y - 0.2f * k), Size(0.26f * k, 0.22f * k)) }
        val hierro = lerp(C.NEGRA, C.LAMINA_OSC, 0.3f)
        val luz = tono(v, hierro, V3(-0.6f, 0.2f, -0.8f), x, g, z); val sombra = lerp(tono(v, hierro, V3(0.8f, 0f, -0.5f), x, g, z), C.NEGRA, 0.2f)
        val c = p(x, g + 0.42f, z)
        drawPath(Path().apply {
            moveTo(c.x - 0.36f * k, c.y - 0.14f * k)
            cubicTo(c.x - 0.38f * k, c.y + 0.2f * k, c.x - 0.2f * k, c.y + 0.3f * k, c.x, c.y + 0.3f * k)
            cubicTo(c.x + 0.2f * k, c.y + 0.3f * k, c.x + 0.38f * k, c.y + 0.2f * k, c.x + 0.36f * k, c.y - 0.14f * k); close()
        }, Brush.horizontalGradient(listOf(lerp(luz, Color.White, 0.12f), luz, sombra), c.x - 0.36f * k, c.x + 0.36f * k))
        drawOval(lerp(luz, Color.White, 0.15f), Offset(c.x - 0.38f * k, c.y - 0.2f * k), Size(0.76f * k, 0.13f * k))
        drawOval(tono(v, lerp(C.GACETA, C.TIERRA, 0.4f), V3(0f, 1f, 0f), x, g + 0.5f, z), Offset(c.x - 0.32f * k, c.y - 0.18f * k), Size(0.64f * k, 0.09f * k))
        // El vapor: dos bocanadas pálidas que suben y se tuercen.
        val vapor = v.l.tono(Color(0xFFE8E4DC)).copy(alpha = 0.35f)
        for (i in 0 until 3) { val q = c + Offset((0.08f + 0.1f * i) * k, -(0.4f + 0.35f * i) * k); val r = (0.14f + 0.08f * i) * k; drawOval(vapor.copy(alpha = 0.35f - 0.09f * i), Offset(q.x - r, q.y - r * 0.7f), Size(2f * r, 1.4f * r)) }
    }

    /** Las canastas de la fiesta de los elotes, junto a la fogata: el tejido y los elotes verdes que asoman. */
    private fun DrawScope.canastas(v: MiradaColonos) {
        for ((i, q) in listOf(Offset(-2.15f, 9.5f), Offset(-1.35f, 9.75f), Offset(-1.75f, 9.1f)).withIndex()) {
            val x = q.x; val z = q.y; val g = plaza(z); val k = CamaraColonos.k(z)
            pisa(x, z, 0.6f)
            val mimbre = lerp(C.ESPIGA, C.TABLA, 0.35f)
            val luz = tono(v, mimbre, V3(-0.5f, 0.1f, -0.9f), x, g, z); val sombra = tono(v, mimbre, V3(0.8f, 0f, -0.5f), x, g, z)
            val c = p(x, g, z); val w = 0.3f * k; val h = 0.36f * k
            // Los elotes: verdes, con su punta amarilla, asomando.
            val verde = tono(v, lerp(C.MAIZ, C.HIERBA, 0.2f), V3(0f, 0.6f, -0.8f), x, g + 0.4f, z); val amarillo = tono(v, C.ESPIGA, V3(0f, 0.6f, -0.8f), x, g + 0.4f, z)
            for (j in 0 until 4) {
                val e = c + Offset((-0.18f + 0.12f * j) * k, -h - 0.04f * k)
                drawOval(verde, Offset(e.x - 0.06f * k, e.y - 0.1f * k), Size(0.12f * k, 0.24f * k))
                drawCircle(amarillo, 0.035f * k, e + Offset(0f, -0.09f * k))
            }
            drawPath(poligono(c + Offset(-w, -h), c + Offset(w, -h), c + Offset(w * 0.78f, 0f), c + Offset(-w * 0.78f, 0f)), Brush.horizontalGradient(listOf(luz, sombra), c.x - w, c.x + w))
            for (j in 1..3) { val y = c.y - h * j / 4f; drawLine(lerp(sombra, C.NEGRA, 0.25f), Offset(c.x - w * (0.78f + 0.22f * j / 4f), y), Offset(c.x + w * (0.78f + 0.22f * j / 4f), y), 0.6f) }
            drawLine(lerp(luz, Color.White, 0.15f), c + Offset(-w, -h), c + Offset(w, -h), 0.9f)
            if (i == 1) drawLine(verde, c + Offset(w, -0.05f * k), c + Offset(w + 0.3f * k, 0f), 0.06f * k)
        }
    }

    /**
     * El montón de la noche larga, en el centro de la plaza: tablas, ramas y muebles viejos en cono, y **un sillón sin
     * patas que lo corona**. De noche arde (las llamas, en lo vivo).
     */
    private fun DrawScope.monton(v: MiradaColonos) {
        val x = ClaroColonos.FOGATA.x; val z = ClaroColonos.FOGATA.y; val g = plaza(z); val k = CamaraColonos.k(z)
        val az = Azar(Semilla.de("colonos", "monton"))
        val tonos = listOf(C.TABLA, C.TABLA_OSC, lerp(C.TABLA, C.PINO, 0.4f), lerp(C.TABLA, C.OXIDO, 0.3f))
        val cima = p(x, g + 1.5f, z)
        for (i in 0 until 26) {
            val a = az.entre(-1f, 1f); val pie = p(x + a * 0.95f, g, z + az.entre(-0.2f, 0.2f)); val arriba = cima + Offset(az.entre(-0.25f, 0.25f) * k, az.entre(0f, 0.2f) * k)
            val c = tono(v, tonos[i % tonos.size], V3(-a, 0.3f, -0.8f), x, g + 0.5f, z)
            drawLine(if (i % 3 == 0) lerp(c, C.NEGRA, 0.2f) else c, pie, arriba, az.entre(0.05f, 0.1f) * k, StrokeCap.Round)
        }
        // El sillón: el asiento, el respaldo y los brazos, de tela roja gastada.
        val tela = lerp(C.LADRILLO, C.GACETA, 0.25f)
        val luz = tono(v, tela, V3(-0.4f, 0.4f, -0.8f), x, g + 1.6f, z); val sombra = tono(v, tela, V3(0.6f, -0.2f, -0.7f), x, g + 1.6f, z)
        val s = cima + Offset(0.05f * k, 0.05f * k)
        drawRoundRect(sombra, Offset(s.x - 0.42f * k, s.y - 0.75f * k), Size(0.84f * k, 0.6f * k), CornerRadius(0.12f * k))
        drawRoundRect(luz, Offset(s.x - 0.4f * k, s.y - 0.22f * k), Size(0.8f * k, 0.24f * k), CornerRadius(0.08f * k))
        for (dx in listOf(-0.46f, 0.32f)) drawRoundRect(lerp(luz, sombra, 0.4f), Offset(s.x + dx * k, s.y - 0.45f * k), Size(0.14f * k, 0.45f * k), CornerRadius(0.06f * k))
    }

    /**
     * La noche de las canciones: **las sillas de todas las casas, en corro** alrededor de la fogata, cada una de su madera o
     * de su pintura, de cara al fuego.
     */
    private fun DrawScope.sillas(v: MiradaColonos) {
        val f = ClaroColonos.FOGATA
        val pinturas = listOf(C.TABLA, lerp(C.AZUL, C.LAMINA, 0.3f), lerp(C.TABLA, C.PINO, 0.5f), C.LADRILLO, C.TABLA_OSC, lerp(C.CAL, C.TABLA, 0.3f), lerp(C.MAIZ, C.TABLA, 0.5f))
        val sitios = (0 until 9).map { i -> val a = 0.35f + i * 6.283f / 9f; Offset(f.x + 1.75f * cos(a), f.y + 1.05f * sin(a)) }.sortedByDescending { it.y }
        for ((i, c) in sitios.withIndex()) silla(v, c, f, pinturas[i % pinturas.size])
    }

    /** Una silla en (c) mirando hacia [hacia]: patas, asiento y respaldo. */
    private fun DrawScope.silla(v: MiradaColonos, c: Offset, hacia: Offset, propio: Color) {
        val dx = hacia.x - c.x; val dz = hacia.y - c.y; val n = hypot(dx, dz); val ux = dx / n; val uz = dz / n
        val wx = -uz; val wz = ux
        val g = plaza(c.y); val k = CamaraColonos.k(c.y); val h = 0.45f; val a = 0.21f
        fun q(u: Float, w: Float, y: Float) = p(c.x + ux * u + wx * w, g + y, c.y + uz * u + wz * w)
        val luz = tono(v, propio, V3(0f, 1f, 0f), c.x, g + h, c.y); val frente = tono(v, propio, V3(-ux, 0f, -uz), c.x, g + h, c.y)
        val pata = lerp(frente, C.NEGRA, 0.25f)
        pisa(c.x, c.y, 0.5f)
        for (u in listOf(-a, a)) for (w in listOf(-a, a)) drawLine(pata, q(u, w, 0f), q(u, w, h), 0.045f * k)
        val respaldo = listOf(q(-a, -a, h), q(-a, a, h), q(-a, a, h + 0.5f), q(-a, -a, h + 0.5f))
        val asiento = listOf(q(-a, -a, h), q(-a, a, h), q(a, a, h), q(a, -a, h))
        // Si el respaldo queda delante (la silla de espaldas a quien mira), se pinta después del asiento.
        val deEspaldas = uz > 0f
        if (!deEspaldas) drawPath(poligono(respaldo), lerp(frente, C.NEGRA, 0.12f))
        drawPath(poligono(asiento), luz)
        if (deEspaldas) {
            drawPath(poligono(respaldo), tono(v, propio, V3(ux, 0f, uz), c.x, g + h, c.y))
            drawLine(lerp(frente, C.NEGRA, 0.3f), respaldo[0], respaldo[3], 0.05f * k); drawLine(lerp(frente, C.NEGRA, 0.3f), respaldo[1], respaldo[2], 0.05f * k)
        }
        drawLine(lerp(luz, Color.White, 0.15f), respaldo[3], respaldo[2], 0.04f * k)
    }

    /** La siembra: las cubetas en fila, de los barriles de la radio hasta la tierra de la milpa. */
    private fun DrawScope.cubetas(v: MiradaColonos) {
        barril(v, 1.75f, 9.15f, 0.3f, 0.85f, lerp(C.CAL, C.LAMINA, 0.3f))
        for (i in 0 until 6) {
            val f = i / 5f; val x = 2.0f + 1.7f * f; val z = 8.85f - 1.05f * f; val g = plaza(z); val k = CamaraColonos.k(z)
            pisa(x, z, 0.32f)
            val c = p(x, g, z); val lata = lerp(C.LAMINA, C.AZUL, 0.15f * (i % 2))
            val luz = tono(v, lata, V3(-0.6f, 0.1f, -0.8f), x, g, z); val sombra = tono(v, lata, V3(0.8f, 0f, -0.5f), x, g, z)
            drawPath(poligono(c + Offset(-0.15f * k, -0.3f * k), c + Offset(0.15f * k, -0.3f * k), c + Offset(0.12f * k, 0f), c + Offset(-0.12f * k, 0f)), Brush.horizontalGradient(listOf(luz, sombra), c.x - 0.15f * k, c.x + 0.15f * k))
            drawOval(lerp(v.l.tono(Color(0xFF2A343A)), v.l.alto, 0.3f), Offset(c.x - 0.14f * k, c.y - 0.33f * k), Size(0.28f * k, 0.07f * k))
            drawPath(Path().apply { val a = c + Offset(-0.14f * k, -0.3f * k); val b = c + Offset(0.14f * k, -0.3f * k); moveTo(a.x, a.y); cubicTo(a.x, a.y - 0.2f * k, b.x, b.y - 0.2f * k, b.x, b.y) }, lerp(sombra, C.NEGRA, 0.3f), style = Stroke(0.5f))
        }
    }

    // ---------------------------------------------------------------- La puerta de la milpa (después de la milpa)

    /** Dónde está la puerta de la milpa, en su lado de la plaza, y sus dos postes. */
    private const val PUERTA_X = 3.7f
    private const val PUERTA_Z0 = 7.2f
    private const val PUERTA_Z1 = 7.9f

    /** La puerta de la milpa (dos postes y un bastidor de varas) y, desde que Elías camina, sus dos vueltas de alambre. */
    fun DrawScope.puertaDeLaMilpa(v: MiradaColonos) {
        if (v.encierro) return
        val madera = lerp(C.TABLA, C.NEGRA, 0.15f)
        val x = PUERTA_X; val k = CamaraColonos.k(PUERTA_Z0)
        val cara = tono(v, madera, V3(-1f, 0f, -0.2f), x, 0.5f, PUERTA_Z0); val luz = lerp(cara, Color.White, 0.12f)
        for (z in listOf(PUERTA_Z0, PUERTA_Z1)) drawLine(cara, p(x, plaza(z), z), p(x, plaza(z) + 1.25f, z), 0.08f * k)
        val z0 = PUERTA_Z0 + 0.06f; val z1 = PUERTA_Z1 - 0.06f
        for (h in listOf(0.25f, 0.6f, 0.95f)) drawLine(luz, p(x, plaza(z0) + h, z0), p(x, plaza(z1) + h, z1), 0.05f * k)
        drawLine(cara, p(x, plaza(z0) + 0.25f, z0), p(x, plaza(z1) + 0.95f, z1), 0.04f * k)
        if (!EscenaColonos.alambreEnLaMilpa(v.m)) return
        val alambre = lerp(tono(v, C.LAMINA, V3(-1f, 0.3f, -0.3f), x, 0.8f, PUERTA_Z0), Color.White, 0.25f)
        for (h in listOf(0.72f, 0.8f, 0.88f)) {
            val c = (p(x, plaza(PUERTA_Z0) + h, PUERTA_Z0) + p(x, plaza(z0) + h, z0)) / 2f
            drawOval(alambre, Offset(c.x - 0.13f * k, c.y - 0.04f * k), Size(0.26f * k, 0.08f * k), style = Stroke(1f))
        }
    }

    // ---------------------------------------------------------------- La puerta de Ruth (antes del objeto)

    /**
     * La puerta de Ruth, en la tira de pared de la izquierda ([HorasColonos.puerta]): entornada (de noche, con la raya
     * caliente de la luz de dentro), cerrada, o **atrancada** por fuera con la tranca, el auxilio (no está ella).
     */
    fun DrawScope.puerta(v: MiradaColonos) {
        val estado = HorasColonos.puerta(v.m)
        val madera = lerp(C.TABLA, C.NEGRA, 0.5f)
        val hoja = v.caraEnSombra(madera, V3(1f, 0f, -0.3f))
        drawRect(Brush.verticalGradient(listOf(lerp(hoja, C.NEGRA, 0.2f), hoja), 120f, 243f), Offset(-2f, 120f), Size(17f, 123f))
        drawLine(lerp(hoja, C.NEGRA, 0.4f), Offset(15f, 120f), Offset(15f, 243f), 1.4f)
        drawLine(lerp(hoja, C.NEGRA, 0.4f), Offset(-2f, 120f), Offset(15f, 119f), 1.4f)
        for (y in listOf(150f, 205f)) drawLine(lerp(hoja, Color.White, 0.06f), Offset(-2f, y), Offset(15f, y - 0.5f), 2.2f)
        val dentro = HorasColonos.luzDeDentro(v.m) * v.noche
        if (estado == HorasColonos.Puerta.ENTORNADA && dentro > 0.05f) {
            drawRect(lerp(C.LUMBRE, C.BOMBILLA, 0.5f).copy(alpha = (0.85f * dentro).coerceIn(0f, 1f)), Offset(13.2f, 124f), Size(2.2f, 118f))
            resplandor(Offset(16f, 236f), 26f, 0.45f * dentro, C.LUMBRE)
        }
        if (estado == HorasColonos.Puerta.TRANCADA) {
            val tranca = v.cara(lerp(C.TABLA, C.PINO, 0.45f), V3(0f, 0.3f, -1f))
            drawLine(lerp(tranca, C.NEGRA, 0.5f), Offset(-2f, 184f), Offset(38f, 188f), 7.5f, StrokeCap.Round)
            drawLine(tranca, Offset(-2f, 182.5f), Offset(38f, 186.5f), 6f, StrokeCap.Round)
            drawLine(lerp(tranca, Color.White, 0.25f), Offset(-2f, 180.5f), Offset(38f, 184.5f), 1f)
            val hierro = v.cara(C.LAMINA_OSC, V3(0f, 0f, -1f))
            for (x in listOf(3f, 25f)) drawRect(hierro, Offset(x, 180f + x * 0.1f), Size(3.5f, 10f))
        }
    }

    /** Lo que dejan los días junto a la puerta: el trapo negro en el poste, las dos tazas, la revista, el saco o la caja. */
    fun DrawScope.enLaPuerta(v: MiradaColonos) {
        val s = v.senales
        if (Senal.TRAPO_NEGRO in s) {
            val negro = lerp(Color(0xFF1E1B1E), v.l.tono(Color(0xFF2A2630)), 0.3f)
            drawRect(negro, Offset(17f, 104f), Size(17.5f, 7f))
            drawLine(lerp(negro, Color.White, 0.15f), Offset(17f, 104f), Offset(34.5f, 104f), 0.8f)
            drawPath(poligono(Offset(31f, 110f), Offset(35f, 110f), Offset(38f, 138f), Offset(34f, 141f)), negro)
            drawPath(poligono(Offset(33f, 110f), Offset(36f, 110f), Offset(43f, 131f), Offset(40f, 133f)), lerp(negro, C.NEGRA, 0.2f))
        }
        if (Senal.DOS_TAZAS in s) for ((i, x) in listOf(139f, 149f).withIndex()) taza(v, Offset(x, 251.5f + 0.3f * i))
        if (Senal.REVISTA_EN_EL_ESCALON in s && v.m.ficha.objeto != "revista") revista(v)
        if (Senal.SACO_DE_SAL in s) saco(v) else if (Senal.CAJA_EN_EL_ESCALON in s) caja(v)
    }

    private fun DrawScope.taza(v: MiradaColonos, pie: Offset) {
        val p0 = DelanteColonos.pincelDelTablon(v, pie)
        val luz = p0.por(C.CAL, 0.7f, 0f); val sombra = p0.por(C.CAL, -0.3f, 0f)
        drawOval(lerp(CamaraColonos.SOMBRA, C.NEGRA, 0.5f).copy(alpha = 0.4f), Offset(pie.x - 3.5f, pie.y - 1f), Size(8f, 2.4f))
        drawRect(Brush.horizontalGradient(listOf(luz, sombra), pie.x - 3f, pie.x + 3f), Offset(pie.x - 3f, pie.y - 6f), Size(6f, 6f))
        drawOval(lerp(C.NEGRA, C.OXIDO, 0.3f), Offset(pie.x - 3f, pie.y - 7f), Size(6f, 2f))
        drawOval(sombra, Offset(pie.x + 2.2f, pie.y - 5f), Size(3f, 3.4f), style = Stroke(0.9f))
        drawLine(lerp(luz, Color.White, 0.3f), Offset(pie.x - 3f, pie.y - 6f), Offset(pie.x + 3f, pie.y - 6f), 0.6f)
    }

    /** La revista de la abuela, abierta en el escalón (Nora lee sola por primera vez). */
    private fun DrawScope.revista(v: MiradaColonos) {
        val c = Offset(146f, 250.5f); val p0 = DelanteColonos.pincelDelTablon(v, c)
        val papel = p0.por(lerp(C.CAL, C.ESPIGA, 0.2f), 0.6f, 0f); val tapa = p0.por(lerp(C.LADRILLO, C.AZUL, 0.3f), 0.4f, 0f)
        val a = c + Offset(-11f, -1.5f); val b = c + Offset(11f, -2.5f); val d = c + Offset(-9f, 2.5f); val e = c + Offset(13f, 1.5f)
        drawPath(poligono(a + Offset(-1f, 1f), b + Offset(1f, 1f), e + Offset(1f, 1.2f), d + Offset(-1f, 1.2f)), tapa)
        val lomo0 = (a + b) / 2f; val lomo1 = (d + e) / 2f
        drawPath(poligono(a, lomo0 + Offset(0f, -0.8f), lomo1 + Offset(0f, -0.8f), d), papel)
        drawPath(poligono(lomo0 + Offset(0f, -0.8f), b, e, lomo1 + Offset(0f, -0.8f)), lerp(papel, C.NEGRA, 0.06f))
        for (i in 0 until 3) { val f = 0.3f + 0.2f * i; drawLine(lerp(papel, C.NEGRA, 0.35f).copy(alpha = 0.6f), a + (d - a) * f + Offset(2f, 0f), lomo0 + (lomo1 - lomo0) * f + Offset(-2f, -0.8f), 0.5f) }
        drawRect(lerp(tapa, papel, 0.3f), Offset(lomo0.x + 2f, lomo0.y + 0.2f), Size(6f, 2.2f))
    }

    /** El saco de sal que trae de Piedra Blanca, en el patio, donde lo dejó (el gato lo husmea). */
    private fun DrawScope.saco(v: MiradaColonos) {
        val c = CasaColonos.BULTO_DEL_DIA; val k = CamaraColonos.k(CamaraColonos.enElPatio(c).z) * 0.9f
        val p0 = DelanteColonos.pincelDelTablon(v, c)
        drawOval(lerp(CamaraColonos.SOMBRA, C.NEGRA, 0.55f).copy(alpha = 0.45f), Offset(c.x - 0.26f * k, c.y - 0.05f * k), Size(0.52f * k, 0.1f * k))
        val forma = Path().apply {
            moveTo(c.x - 0.2f * k, c.y); cubicTo(c.x - 0.27f * k, c.y - 0.2f * k, c.x - 0.2f * k, c.y - 0.36f * k, c.x - 0.07f * k, c.y - 0.4f * k)
            lineTo(c.x + 0.07f * k, c.y - 0.42f * k); cubicTo(c.x + 0.2f * k, c.y - 0.36f * k, c.x + 0.27f * k, c.y - 0.2f * k, c.x + 0.2f * k, c.y); close()
        }
        drawPath(forma, Brush.horizontalGradient(listOf(p0.por(C.GACETA, 0.7f, 0f), p0.por(C.GACETA, -0.4f, 0f)), c.x - 0.25f * k, c.x + 0.25f * k))
        drawLine(p0.por(lerp(C.ESPIGA, C.TABLA, 0.4f), 0f, 0f), c + Offset(-0.08f * k, -0.38f * k), c + Offset(0.08f * k, -0.4f * k), 1.4f)
        drawPath(poligono(c + Offset(-0.05f * k, -0.4f * k), c + Offset(0.05f * k, -0.41f * k), c + Offset(0.08f * k, -0.5f * k), c + Offset(-0.06f * k, -0.48f * k)), p0.por(C.GACETA, 0.3f, 0f))
        // La sal que se sale por una costura: unos granos blancos en la tierra.
        for (i in 0 until 5) drawCircle(p0.por(C.CAL, 0.8f, 0f), 0.9f, c + Offset((0.22f + 0.03f * i) * k, -0.01f * k * i))
    }

    /** La caja del cereal de la gasolinera: cartón desteñido, sin letras, con la tapa abierta. */
    private fun DrawScope.caja(v: MiradaColonos) {
        val c = CasaColonos.BULTO_DEL_DIA; val k = CamaraColonos.k(CamaraColonos.enElPatio(c).z) * 0.9f
        val p0 = DelanteColonos.pincelDelTablon(v, c)
        val carton = lerp(C.LADRILLO, C.GACETA, 0.45f)
        drawOval(lerp(CamaraColonos.SOMBRA, C.NEGRA, 0.55f).copy(alpha = 0.45f), Offset(c.x - 0.22f * k, c.y - 0.04f * k), Size(0.5f * k, 0.09f * k))
        drawRect(p0.por(carton, 0.5f, 0f), Offset(c.x - 0.18f * k, c.y - 0.44f * k), Size(0.3f * k, 0.44f * k))
        drawPath(poligono(c + Offset(0.12f * k, -0.44f * k), c + Offset(0.2f * k, -0.48f * k), c + Offset(0.2f * k, -0.05f * k), c + Offset(0.12f * k, 0f)), p0.por(carton, -0.4f, 0f))
        drawRect(p0.por(lerp(C.CAL, C.ESPIGA, 0.3f), 0.5f, 0f), Offset(c.x - 0.12f * k, c.y - 0.32f * k), Size(0.18f * k, 0.14f * k))
        drawPath(poligono(c + Offset(-0.18f * k, -0.44f * k), c + Offset(0.12f * k, -0.44f * k), c + Offset(0.02f * k, -0.58f * k), c + Offset(-0.26f * k, -0.56f * k)), p0.por(carton, 0.9f, 0f))
    }
}
