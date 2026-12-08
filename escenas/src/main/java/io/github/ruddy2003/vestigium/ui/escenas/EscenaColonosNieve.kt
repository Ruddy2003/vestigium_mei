package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.CamaraColonos.p
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Semilla
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * La nieve del encierro (ronda de exteriores), con la plaza enterrada a 1.7 m: **los pasillos** abiertos a pala, que salen del escalón de
 * Ruth y se abren en dos, a la puerta de la casa común y al pozo; **los ventisqueros** que el viento apoya en las paredes;
 * y **la loma** de la fogata enterrada. Todo en la cámara del cuadro ([CamaraColonos]) y con la luz de cada cara.
 */
internal object NieveColonos {
    private val C = ColorColonos
    private val ARRIBA = V3(0f, 1f, 0f)

    /** El azul de la sombra en la nieve y el blanco de sus filos, con la luz de la hora (de noche, apagados). */
    private fun azul(v: MiradaColonos): Color = v.l.tono(lerp(C.NIEVE_SOMBRA, CamaraColonos.SOMBRA, 0.4f))
    private fun blanco(v: MiradaColonos): Color = v.l.tono(Color.White)

    /** Lo hondo de los pasillos: hasta la nieve pisada, a 0.6 m de la de encima; y lo que se cierra cada pared al bajar. */
    private const val HONDO = 0.6f
    private const val TALUD = 0.08f

    /** Un punto del eje de un pasillo: dónde pasa (x, z) y su medio ancho [w], en metros. */
    private class Nodo(val x: Float, val z: Float, val w: Float)

    /** El tronco: del borde del patio de Ruth (bajo el altillo, donde no se ve) a donde se abre en dos. */
    private val TRONCO = listOf(Nodo(-0.15f, 3.85f, 0.5f), Nodo(-0.25f, 4.9f, 0.45f), Nodo(-0.35f, 5.9f, 0.4f))
    /** Los dos brazos, cada uno más angosto hacia su fin: a la puerta de la casa común y al pozo, delante de la radio. */
    private val A_LA_CASA_COMUN = listOf(Nodo(-1.25f, 6.7f, 0.36f), Nodo(-2.35f, 7.95f, 0.32f), Nodo(-3.62f, 8.85f, 0.28f))
    private val AL_POZO = listOf(Nodo(0.55f, 6.7f, 0.36f), Nodo(1.7f, 7.7f, 0.32f), Nodo(2.65f, 8.45f, 0.28f))

    /** Hasta dónde llega el hueco del pozo y de la puerta de la radio: el ventisquero de la radio empieza ahí. */
    const val RADIO_SIN_NIEVE = 3.3f

    /** Dónde sale el pasillo por el borde del patio, en el lienzo (de x a x): ahí se corta el lomo del canto del altillo. */
    val BOCA: Pair<Float, Float> = run {
        val z = 4.05f; val a = TRONCO[0]; val b = TRONCO[1]; val f = (z - a.z) / (b.z - a.z)
        val x = a.x + (b.x - a.x) * f; val w = a.w + (b.w - a.w) * f + 0.12f
        p(x - w, 0f, z).x to p(x + w, 0f, z).x
    }

    // ---------------------------------------------------------------- Los pasillos

    /**
     * Un lado del pasillo: los puntos (x, z) de su orilla, de un cabo al otro, y de qué mano queda el pasillo al
     * recorrerlos ([derecha]).
     */
    private class Orilla(val puntos: List<Offset>, val derecha: Boolean)

    /** La orilla izquierda (o derecha) de un eje: cada punto, apartado su medio ancho del eje. */
    private fun orilla(nodos: List<Nodo>, izquierda: Boolean): List<Offset> = nodos.indices.map { i ->
        val a = nodos[maxOf(i - 1, 0)]; val b = nodos[minOf(i + 1, nodos.size - 1)]
        val dx = b.x - a.x; val dz = b.z - a.z; val n = sqrt(dx * dx + dz * dz).coerceAtLeast(1e-4f)
        val s = if (izquierda) 1f else -1f
        Offset(nodos[i].x - dz / n * nodos[i].w * s, nodos[i].z + dx / n * nodos[i].w * s)
    }

    /** Hacia dónde queda el pasillo desde el tramo de [a] a [b] (unitario, en x y z). */
    private fun adentro(a: Offset, b: Offset, derecha: Boolean): Offset {
        val dx = b.x - a.x; val dz = b.y - a.y; val n = sqrt(dx * dx + dz * dz).coerceAtLeast(1e-4f)
        return if (derecha) Offset(dz / n, -dx / n) else Offset(-dz / n, dx / n)
    }

    /** Lo mismo en cada punto: el promedio de sus dos tramos. */
    private fun adentros(o: Orilla): List<Offset> = o.puntos.indices.map { i ->
        val a = o.puntos[maxOf(i - 1, 0)]; val b = o.puntos[i]; val c = o.puntos[minOf(i + 1, o.puntos.size - 1)]
        val n1 = if (i > 0) adentro(a, b, o.derecha) else adentro(b, c, o.derecha)
        val n2 = if (i < o.puntos.size - 1) adentro(b, c, o.derecha) else n1
        val m = n1 + n2; val l = m.getDistance().coerceAtLeast(1e-4f); Offset(m.x / l, m.y / l)
    }

    /**
     * Las tres orillas del pasillo en «Y»: la de fuera del brazo de la casa común, la de dentro de los dos brazos (de un
     * fin al otro, por la horqueta) y la de fuera del brazo del pozo.
     */
    private val ORILLAS: List<Orilla> = run {
        val izquierda = orilla(TRONCO + A_LA_CASA_COMUN, izquierda = true)
        val derecha = orilla(TRONCO + AL_POZO, izquierda = false)
        val horqueta = TRONCO.last()
        // La horqueta: en la bisectriz de los dos brazos, donde se cruzan sus orillas de dentro.
        fun dir(a: Nodo, b: Nodo): Offset { val d = Offset(b.x - a.x, b.z - a.z); return d / d.getDistance() }
        val dI = dir(horqueta, A_LA_CASA_COMUN[0]); val dD = dir(horqueta, AL_POZO[0])
        val bis = dI + dD; val seno = (dI - dD).getDistance() / 2f
        val punta = Offset(horqueta.x, horqueta.z) + bis / bis.getDistance() * (horqueta.w / seno.coerceAtLeast(0.2f))
        val dentroIzq = orilla(listOf(horqueta) + A_LA_CASA_COMUN, izquierda = false).drop(1).reversed()
        val dentroDer = orilla(listOf(horqueta) + AL_POZO, izquierda = true).drop(1)
        listOf(Orilla(dentroIzq + punta + dentroDer, derecha = true), Orilla(izquierda, derecha = true), Orilla(derecha, derecha = false))
    }

    /** Las paredes del fin de cada brazo (miran hacia la horqueta) y, después, las tres orillas: el orden en que se pintan. */
    private val PAREDES: List<Orilla> = run {
        val (dentro, izq, der) = ORILLAS
        listOf(Orilla(listOf(izq.puntos.last(), dentro.puntos.first()), derecha = true), Orilla(listOf(dentro.puntos.last(), der.puntos.last()), derecha = true)) + ORILLAS
    }

    /** El hueco del pasillo en la nieve, en el lienzo: la orilla de fuera de un brazo, la de dentro y la del otro, al revés. */
    private fun boca(v: MiradaColonos): Path {
        val (dentro, izq, der) = ORILLAS
        return poligono((izq.puntos + dentro.puntos + der.puntos.reversed()).map { p(it.x, v.piso(it.y), it.y) })
    }

    /**
     * Los pasillos del encierro, abiertos a pala (ronda de exteriores): **zanjas en la cámara del cuadro**, anchas cerca y angostas lejos.
     * Salen del escalón de Ruth (por el borde del altillo, abajo a la izquierda) y se abren en dos: a la puerta de la casa
     * común y al pozo. De cada pared se ve la cara que mira a quien mira, con su luz (la del lado del sol, clara; la otra,
     * en sombra azul) y más oscura al pie; el suelo pisado, gris y sucio, con la sombra de la pared de delante; el labio
     * claro de cada orilla y, a los lados, **el cordón irregular de la nieve echada**.
     */
    fun DrawScope.pasillos(v: MiradaColonos) {
        if (!v.encierro) return
        val luz = ClaroColonos.luzDelSuelo(v)
        val azul = azul(v)
        val pisada = lerp(C.NIEVE, lerp(C.TIERRA, C.NEGRA, 0.35f), 0.3f)
        val suelo = lerp(lerp(v.cara(pisada, ARRIBA, 0.03f), v.caraEnSombra(pisada, ARRIBA, 0.03f), 0.6f), azul, 0.12f)
        val hueco = boca(v)
        drawPath(hueco, suelo)
        clipPath(hueco) {
            // Las pisadas y lo sucio del suelo, por el eje.
            val az = Azar(Semilla.de("colonos", "pasillos"))
            for (eje in listOf(TRONCO + A_LA_CASA_COMUN, TRONCO + AL_POZO)) for ((a, b) in eje.zipWithNext()) repeat(5) {
                val f = az.real(); val x = a.x + (b.x - a.x) * f + az.entre(-0.25f, 0.25f) * a.w; val z = a.z + (b.z - a.z) * f
                val k = CamaraColonos.k(z)
                mancha(p(x, v.piso(z) - HONDO, z), az.entre(0.12f, 0.24f) * k, az.entre(0.04f, 0.07f) * k, lerp(suelo, C.NEGRA, 0.28f), 0.45f)
            }
            for (o in PAREDES) {
                val dentro = adentros(o)
                for (i in 0 until o.puntos.size - 1) pared(v, o, dentro, i, azul, suelo)
            }
        }
        // Los labios: el de cada pared que se ve, fino; el de delante (la orilla que tapa), claro y más grueso.
        for (o in PAREDES) for (i in 0 until o.puntos.size - 1) {
            val a = o.puntos[i]; val b = o.puntos[i + 1]; val n = adentro(a, b, o.derecha)
            val ta = p(a.x, v.piso(a.y), a.y); val tb = p(b.x, v.piso(b.y), b.y); val k = CamaraColonos.k((a.y + b.y) / 2f)
            if (seVePared(v, a, b, n)) drawLine(lerp(luz, blanco(v), 0.2f).copy(alpha = 0.6f), ta, tb, (0.02f * k).coerceIn(0.5f, 1.1f))
            else drawLine(lerp(luz, blanco(v), 0.3f), ta, tb, (0.035f * k).coerceIn(0.8f, 2f))
        }
        // El cordón de la nieve echada a los lados: primero el de los lados de atrás (la horqueta), luego los de fuera.
        val az = Azar(Semilla.de("colonos", "cordon"))
        for (o in PAREDES) cordon(v, o, az, luz, azul)
    }

    /** Si se ve la cara de la pared del tramo [a]–[b] (la que mira al pasillo, hacia [n]). */
    private fun seVePared(v: MiradaColonos, a: Offset, b: Offset, n: Offset): Boolean {
        val m = (a + b) / 2f
        return seVeColonos(V3(m.x, v.piso(m.y) - HONDO / 2f, m.y), V3(n.x, 0f, n.y))
    }

    /**
     * Un tramo de una pared: si se ve su cara, con la luz de hacia donde mira, clara arriba y más honda al pie; si no (la
     * pared de delante, que tapa su propia cara), la sombra que echa en el suelo pisado, junto a su pie.
     */
    private fun DrawScope.pared(v: MiradaColonos, o: Orilla, dentro: List<Offset>, i: Int, azul: Color, suelo: Color) {
        val a0 = o.puntos[i]; val b0 = o.puntos[i + 1]; val n = adentro(a0, b0, o.derecha)
        // Un poco más largo por cada cabo, para que no quede raya entre tramo y tramo.
        val d = (b0 - a0) / (b0 - a0).getDistance().coerceAtLeast(1e-4f) * 0.04f
        val a = a0 - d; val b = b0 + d
        val ga = v.piso(a.y); val gb = v.piso(b.y)
        val pa = a + dentro[i] * TALUD; val pb = b + dentro[i + 1] * TALUD
        val arribaA = p(a.x, ga, a.y); val arribaB = p(b.x, gb, b.y)
        val pieA = p(pa.x, ga - HONDO, pa.y); val pieB = p(pb.x, gb - HONDO, pb.y)
        if (seVePared(v, a0, b0, n)) {
            val lejos = CamaraColonos.lejos(a.y)
            // La cara, con su luz; la del lado de la sombra, azul; las dos, más hondas al pie (ven menos cielo).
            val cara = v.cara(C.NIEVE, V3(n.x * 0.97f, 0.24f, n.y * 0.97f), lejos)
            val sombra = v.sol.t(V3(n.x, 0f, n.y)) < 0f
            val nublado = (1f - v.sol.fuerza).coerceIn(0f, 1f)
            val alto = lerp(cara, azul, if (sombra) 0.5f else 0.04f + 0.24f * nublado); val honda = lerp(cara, azul, if (sombra) 0.74f else 0.24f + 0.22f * nublado)
            drawPath(poligono(arribaA, arribaB, pieB, pieA), Brush.verticalGradient(0f to alto, 1f to honda, startY = minOf(arribaA.y, arribaB.y), endY = maxOf(pieA.y, pieB.y)))
        } else {
            val ca = pa + dentro[i] * 0.45f; val cb = pb + dentro[i + 1] * 0.45f
            drawPath(poligono(pieA, pieB, p(cb.x, gb - HONDO, cb.y), p(ca.x, ga - HONDO, ca.y)), lerp(suelo, azul, 0.5f).copy(alpha = 0.7f))
        }
    }

    /**
     * El cordón de nieve echada a lo largo de una orilla, por fuera: un lomo bajo y quebrado (cada palada, a su alto),
     * con la cara de afuera que se funde con la plaza, la de adentro que baja al labio y el filo de luz arriba.
     */
    private fun DrawScope.cordon(v: MiradaColonos, o: Orilla, az: Azar, luz: Color, azul: Color) {
        val labio = ArrayList<Offset>(); val cresta = ArrayList<Offset>(); val pie = ArrayList<Offset>()
        // Las paladas: terrones redondos de distinto alto, uno tras otro (una ola lenta y otra corta, y algo de azar).
        val fase = az.entre(0f, 6.28f); var s = 0f
        for (i in 0 until o.puntos.size - 1) {
            val a = o.puntos[i]; val b = o.puntos[i + 1]; val fuera = adentro(a, b, o.derecha) * -1f
            val largo = (b - a).getDistance(); val pasos = (largo / 0.14f).toInt().coerceAtLeast(1)
            for (j in 0 until pasos) {
                val q = a + (b - a) * (j / pasos.toFloat()); val g = v.piso(q.y); val u = s + largo * j / pasos
                val ola = 0.5f + 0.32f * sin(u * 6.1f + fase) + 0.18f * sin(u * 14.3f + 2f * fase)
                val c = q + fuera * (0.08f + 0.08f * ola); val f = q + fuera * (0.28f + 0.1f * ola + az.entre(0f, 0.03f))
                labio += p(q.x, g, q.y); cresta += p(c.x, g + 0.03f + 0.12f * ola + az.entre(0f, 0.015f), c.y); pie += p(f.x, v.piso(f.y), f.y)
            }
            s += largo
        }
        val fin = o.puntos.last(); labio += p(fin.x, v.piso(fin.y), fin.y)
        cresta += labio.last(); pie += labio.last()
        val ys = cresta.map { it.y }
        val alto = lerp(luz, blanco(v), 0.14f)
        // La cara de afuera, del filo a la plaza, y la de adentro, del filo al labio (en sombra si da la espalda).
        drawPath(poligono(cresta + pie.reversed()), Brush.verticalGradient(0f to alto, 1f to luz, startY = ys.min(), endY = pie.maxOf { it.y }))
        drawPath(poligono(labio + cresta.reversed()), Brush.verticalGradient(0f to alto, 1f to lerp(luz, azul, 0.3f), startY = ys.min(), endY = labio.maxOf { it.y }))
        drawPath(Path().apply { moveTo(cresta[0].x, cresta[0].y); cresta.forEach { lineTo(it.x, it.y) } }, lerp(alto, blanco(v), 0.25f).copy(alpha = 0.6f), style = Stroke(0.7f))
    }

    // ---------------------------------------------------------------- Los ventisqueros y la loma

    /**
     * Un ventisquero **apoyado en la pared** que está en z = [zPared], de [x0] a [x1]: sube hasta [alto] m contra el muro y
     * cae hacia la plaza en rampa cóncava, más lejos cuanto más alto; se adelgaza en las puntas. La rampa toma la luz de su
     * cara; la punta que da la espalda al sol (o a la luna), en **sombra azulada**; el canto de arriba, con su filo de luz.
     */
    fun DrawScope.ventisquero(v: MiradaColonos, x0: Float, x1: Float, zPared: Float, alto: Float) {
        if (!v.encierro || x1 - x0 < 0.2f) return
        val n = ((x1 - x0) / 0.2f).toInt().coerceAtLeast(4)
        val lejos = CamaraColonos.lejos(zPared); val luz = ClaroColonos.luzDelSuelo(v)
        val g = v.piso(zPared)
        fun hombro(u: Float): Float { val s = (u / 0.32f).coerceIn(0f, 1f); return s * s * (3f - 2f * s) }
        val altos = (0..n).map { i -> val f = i / n.toFloat(); val x = x0 + (x1 - x0) * f; alto * hombro(f) * hombro(1f - f) * (0.8f + 0.2f * sin(x * 2.7f + zPared)) }
        val canto = (0..n).map { i -> p(x0 + (x1 - x0) * i / n, g + altos[i], zPared) }
        val pie = (0..n).map { i -> val z = zPared - 0.15f - 1.6f * altos[i]; p(x0 + (x1 - x0) * i / n, v.piso(z), z) }
        val forma = poligono(canto + pie.reversed())
        // La misma nieve de la plaza: el canto, apenas más claro; la rampa se funde con el piso.
        val cima = lerp(luz, v.cara(C.NIEVE, V3(0f, 0.97f, -0.25f), lejos), 0.35f)
        val rampa = lerp(luz, v.cara(C.NIEVE, V3(0f, 0.55f, -0.83f), lejos), 0.25f)
        val y0 = canto.minOf { it.y }; val y1 = pie.maxOf { it.y }
        drawPath(forma, Brush.verticalGradient(0f to lerp(cima, blanco(v), 0.06f), 0.3f to cima, 0.65f to rampa, 1f to luz, startY = y0, endY = y1))
        // La punta que da la espalda a la luz, en sombra azul; se apaga hacia el medio.
        val d = v.sol.dir.x
        if (kotlin.math.abs(d) > 0.05f) {
            val azul = lerp(luz, lerp(v.caraEnSombra(C.NIEVE, V3(-d, 0.3f, -0.3f), lejos), azul(v), 0.45f), 0.7f)
            val izq = d > 0f; val m = (n * 0.45f).toInt().coerceAtLeast(2)
            val trozo = if (izq) (canto.take(m + 1) + pie.take(m + 1).reversed()) else (canto.takeLast(m + 1) + pie.takeLast(m + 1).reversed())
            val xa = if (izq) canto.first().x else canto.last().x; val xb = if (izq) canto[m].x else canto[n - m].x
            clipPath(forma) { drawPath(poligono(trozo), Brush.horizontalGradient(0f to azul.copy(alpha = 0.8f), 1f to azul.copy(alpha = 0f), startX = xa, endX = xb)) }
        }
        drawPath(Path().apply { moveTo(canto[0].x, canto[0].y); canto.forEach { lineTo(it.x, it.y) } }, lerp(cima, blanco(v), 0.3f).copy(alpha = 0.45f), style = Stroke(0.8f))
    }

    /**
     * La loma de la fogata enterrada, en el centro de la plaza: un domo de nieve que sale del piso (sin borde de abajo),
     * con su cima a la luz y su lado de sombra azul, del lado contrario a la luz.
     */
    fun DrawScope.loma(v: MiradaColonos) {
        if (!v.encierro) return
        val x = ClaroColonos.FOGATA.x - 0.1f; val z = ClaroColonos.FOGATA.y + 0.1f; val r = 0.65f
        val luz = ClaroColonos.luzDelSuelo(v); val k = CamaraColonos.k(z)
        val c = p(x, v.piso(z), z); val w = r * k; val h = 0.55f * r * k; val fondo = 0.12f * r * k
        val forma = Path().apply {
            moveTo(c.x - w, c.y); cubicTo(c.x - w * 0.75f, c.y - h * 0.95f, c.x - w * 0.25f, c.y - h, c.x, c.y - h)
            cubicTo(c.x + w * 0.25f, c.y - h, c.x + w * 0.75f, c.y - h * 0.95f, c.x + w, c.y)
            cubicTo(c.x + w * 0.6f, c.y + fondo, c.x - w * 0.6f, c.y + fondo, c.x - w, c.y); close()
        }
        val cima = lerp(luz, v.cara(C.NIEVE, V3(0f, 0.9f, -0.4f), CamaraColonos.lejos(z)), 0.4f)
        drawPath(forma, Brush.verticalGradient(0f to lerp(cima, blanco(v), 0.1f), 0.55f to cima, 1f to luz, startY = c.y - h, endY = c.y + fondo))
        val d = v.sol.dir.x
        if (kotlin.math.abs(d) > 0.05f) {
            val azul = lerp(luz, lerp(v.caraEnSombra(C.NIEVE, V3(-d, 0.3f, -0.3f)), azul(v), 0.45f), 0.7f)
            val lado = if (d > 0f) -1f else 1f
            clipPath(forma) { drawPath(forma, Brush.horizontalGradient(0f to azul.copy(alpha = 0.75f), 1f to azul.copy(alpha = 0f), startX = c.x + lado * w, endX = c.x - lado * w * 0.1f)) }
        }
    }
}
