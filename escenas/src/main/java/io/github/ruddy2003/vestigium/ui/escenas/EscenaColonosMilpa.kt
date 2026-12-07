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
import io.github.ruddy2003.vestigium.ui.escenas.EscenaColonos.Maiz
import io.github.ruddy2003.vestigium.ui.escenas.EscenaColonos.Senal
import io.github.ruddy2003.vestigium.ui.escenas.PiezasColonos.lerpO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ALTO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.cubicTo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.moveTo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.vidas.Azar

/**
 * La milpa, «entre las casas y el muro del sur, una tierra negra», a la derecha: empieza casi a los pies y baja hacia el
 * muro en surcos que corren paralelos a la cerca y se van en fuga. Lo cercano son **las calabazas**, que «se arrastran por
 * el suelo con hojas grandes como sombreros»; detrás, **el maíz según el arco `maiz`** ([EscenaColonos.maiz]): surcos
 * recién abiertos, brotes, cañas altas con su espiga, secas y dobladas, a medio cortar en la cosecha, rastrojo, y tumbadas
 * por el granizo de 2028. Las matas cercanas del borde derecho, hoja por hoja, hacen de marco en verano (y no suben por
 * la zona de los astros: ahí van las calabazas); lo lejano es masa con algunas hojas encima. **[Diseño propio]**: que el
 * maíz no se parezca al de Mesoamérica (aquí es poco, apretado contra un muro, con la tierra negra entre los surcos).
 *
 * **La milpa queda baja, en la esquina de abajo a la derecha, al pie del muro**: calabazas, surcos y el maíz, que no pasa
 * de la mitad del muro que tiene detrás ([hastaMedioMuro]); nada delante del tramo cercano lo tapa. **La troje**, «dos
 * cuartos de adobe sobre patas de piedra» con su puerta alta, va a la izquierda de la plaza, junto a las casas (la otra
 * queda detrás de la casa de Ruth); junto a ella, el carro (desde `muro_este`); el pozo de Joaquín (desde `jabon`), en la
 * plaza junto al muro; y la cerca de palos con su puerta (y sus dos vueltas de alambre desde `elias_camina`).
 */
internal object MilpaColonos {
    private val C = ColorColonos

    /** La cerca: empieza en [CERCA0] y corre en la dirección [DIR]; la milpa queda hacia [HACIA] (el sur), en su bajo. */
    private val CERCA0 = SitioColonos.CERCA0
    private val DIR = SitioColonos.CERCA_DIR
    private val HACIA = SitioColonos.CERCA_HACIA
    /** Hasta el pie del tramo en diagonal del muro del este (hacia x = 356 del lienzo). */
    const val LARGO = 5.3f
    /** Desde dónde hay palos: lo de más cerca es la entrada de la milpa, abierta (así ningún palo grande tapa el muro). */
    const val DESDE = 1.2f

    // Las trojes, con los ejes del pueblo: a la izquierda de la plaza, delante de la casa de Gabino y con la puerta a la
    // plaza; la segunda, detrás de la esquina de la casa de Ruth (no se ve: no se pinta).
    val TROJE1 = Caja.enElPueblo(3.6f, 7.4f, 1.6f, 1.8f, 1.35f, 8f, 0f, 0.4f)
    val TROJE2 = Caja.enElPueblo(1.6f, 7.0f, 1.6f, 1.8f, 1.35f, 4f, 0f, 0.4f)
    /** Lo que sube la cumbre del techo de dos aguas de las trojes sobre sus paredes. */
    private const val CUMBRE = 0.5f
    val CARRO: Offset = SitioColonos.mundo(6.0f, 7.9f)
    val POZO: Offset = SitioColonos.mundo(9.2f, 5.0f)

    /** Un punto de la milpa: [a] metros a lo largo de la cerca y [d] hacia dentro. */
    fun w(a: Float, d: Float): Offset = CERCA0 + DIR * a + HACIA * d

    private fun s(q: Offset, alto: Float = 0f) = SitioColonos.s(q.x, q.y, alto)

    /** Una mata de maíz: dónde, su fila, su azar. */
    private class Mata(val en: Offset, val base: Offset, val k: Float, val hondo: Float, val semilla: Int)

    /** Las matas de maíz que se ven (fuera del claro de las trojes y del lado de las calabazas), de la lejana a la cercana. */
    private val MATAS: List<Mata> by lazy {
        val lista = ArrayList<Mata>()
        for (fila in 0 until 12) {
            val d = 0.4f + 0.45f * fila
            var a = 0.5f
            while (a < LARGO) {
                val q = w(a, d)
                if (SitioColonos.dentro(q.x, q.y, 0.5f) && SitioColonos.enElBajo(q.x, q.y) > 0.6f) {
                    val base = s(q); val z = SitioColonos.hondo(q.x, q.y)
                    // Lo cercano es de calabazas: ninguna caña suelta gigante en el primer plano.
                    if (base.x > 300f && z > 5.5f) lista += Mata(q, base, SitioColonos.k(q.x, q.y), z, fila * 100 + (a * 10).toInt())
                }
                a += if (SitioColonos.hondo(q.x, q.y) < 9f) 0.55f else 0.7f
            }
        }
        lista.sortedByDescending { it.hondo }
    }

    /** Una tira de la masa del maíz de atrás: sus pies en el mundo, a lo largo de una fila, y lo hondo que está. */
    private class Tira(val pies: List<Offset>, val hondo: Float, val semilla: Int)

    /** La masa de las filas de atrás, partida donde están las trojes y su claro (para que nada las tape). */
    private val MASA: List<Tira> by lazy {
        val lista = ArrayList<Tira>()
        for (fila in 3 until 12) {
            val d = 1.0f + 0.9f * fila; var tira = ArrayList<Offset>(); var a = 0.3f
            fun cierra() { if (tira.size >= 3) lista += Tira(tira, tira.map { SitioColonos.hondo(it.x, it.y) }.average().toFloat() + 0.3f, fila * 100 + lista.size); tira = ArrayList() }
            while (a < LARGO) {
                val q = w(a, d)
                val sirve = SitioColonos.dentro(q.x, q.y, 0.5f) && SitioColonos.enElBajo(q.x, q.y) > 0.95f && s(q).x > 300f && SitioColonos.hondo(q.x, q.y) > 6f
                if (sirve) tira += q else cierra()
                a += 0.3f
            }
            cierra()
        }
        lista
    }

    /**
     * La masa oscura de las filas de atrás (lo que se ve entre las cañas): una pared de hojas, más oscura abajo, con el
     * borde de arriba roto en puntas y hojas sueltas, y las espigas cuando ya echó.
     */
    private fun DrawScope.masa(v: VistaColonos, t: Tira, maiz: Maiz, alto: Float) {
        val az = SitioColonos.fijo("masa", t.semilla); val seca = maiz == Maiz.SECO
        val verde = if (seca) lerp(C.ESPIGA, C.TABLA, 0.5f) else lerp(C.MAIZ, Color(0xFF2E4A26), 0.45f)
        val pies = t.pies.map { s(it) }
        val topes = t.pies.map { val q = s(it, alto * az.entre(0.72f, 0.98f)); Offset(q.x, maxOf(q.y, SitioColonos.medioDelMuro(q.x))) }
        val p = v.pincelEn(pies[pies.size / 2] + Offset(0f, -4f)); val lejos = (t.hondo / 60f).coerceIn(0f, 0.4f)
        val borde = ArrayList<Offset>()
        for (i in topes.indices) {
            borde += topes[i]
            if (i < topes.size - 1) borde += lerpO(topes[i], topes[i + 1], 0.5f) + Offset(0f, (pies[i].y - topes[i].y) * az.entre(0.08f, 0.2f))
        }
        drawPath(poligono(borde + pies.reversed()), Brush.verticalGradient(listOf(p.por(verde, -0.15f, lejos), p.por(lerp(verde, C.NEGRA, 0.4f), -0.7f, lejos)), startY = topes.minOf { it.y }, endY = pies.maxOf { it.y }))
        val espigas = v.m.arco("maiz") > 0.75f || seca
        for (i in topes.indices) {
            val q = topes[i]; val h = pies[i].y - q.y; val lado = if (az.real() < 0.5f) -1f else 1f
            drawLine(p.por(verde, 0.45f, lejos), q + Offset(0f, h * 0.1f), q + Offset(lado * h * 0.28f, h * 0.16f), (h * 0.035f).coerceIn(0.4f, 1.4f), StrokeCap.Round)
            if (espigas) drawLine(p.por(if (seca) lerp(C.ESPIGA, C.TABLA, 0.4f) else C.ESPIGA, 0.5f, lejos), q, q + Offset(az.entre(-0.05f, 0.05f) * h, -h * 0.13f), (h * 0.02f).coerceIn(0.35f, 0.9f))
        }
    }

    /** Lo más que sube una mata sin pasar de la mitad del muro que tiene detrás, en metros. */
    private fun hastaMedioMuro(m: Mata): Float = ((m.base.y - SitioColonos.medioDelMuro(m.base.x)) / (m.k * 1.1f)).coerceAtLeast(0.3f)

    /** Lo que va con las casas, antes de la plaza: la troje, el carro y el pozo, de lo lejano a lo cercano. */
    fun DrawScope.trojeCarroYPozo(v: VistaColonos) {
        val cosas = ArrayList<Pair<Float, () -> Unit>>()
        cosas += TROJE1.hondo to { troje(v, TROJE1) }
        if (EscenaColonos.carro(v.m)) cosas += SitioColonos.hondo(CARRO.x, CARRO.y) to { carro(v) }
        if (EscenaColonos.pozo(v.m)) cosas += SitioColonos.hondo(POZO.x, POZO.y) to { pozo(v) }
        for ((_, pinta) in cosas.sortedByDescending { it.first }) pinta()
    }

    // ---------------------------------------------------------------- El dibujo

    fun DrawScope.milpa(v: VistaColonos) {
        val forma = tierra(v)
        clipPath(forma) { surcos(v) }
        talud(v)
        val maiz = v.maiz; val alto = EscenaColonos.alturaDelMaiz(v.m)
        val cosas = ArrayList<Pair<Float, () -> Unit>>()
        if (!v.encierro && alto > 0.01f) {
            val ralo = EscenaColonos.ralo(v.m)
            for (m in MATAS) {
                if (ralo && (m.semilla * 7919) % 5 < 2) continue
                val cortada = maiz == Maiz.COSECHA && m.hondo < 13f + 4f * (v.m.ficha.especiales.firstOrNull { it.dia.id == "cosecha" }?.numero ?: 0)
                cosas += m.hondo to { mata(v, m, if (cortada) Maiz.RASTROJO else maiz, minOf(if (cortada) 0.35f else alto, hastaMedioMuro(m))) }
            }
        }
        if (!v.encierro && alto > 1f && (maiz == Maiz.ALTO || maiz == Maiz.SECO)) for (tira in MASA) cosas += tira.hondo to { masa(v, tira, maiz, alto) }
        for (i in 0 until 4) { val a0 = DESDE + i * (LARGO - DESDE) / 4f; val a1 = DESDE + (i + 1) * (LARGO - DESDE) / 4f; val q = w((a0 + a1) / 2f, 0f); cosas += SitioColonos.hondo(q.x, q.y) to { cerca(v, a0, a1) } }
        w(DESDE, 0f).let { q -> cosas += SitioColonos.hondo(q.x, q.y) - 0.01f to { entrada(v) } }
        if (Senal.CUBETAS_EN_FILA in v.senales) cosas += 7.5f to { cubetas(v) }
        for ((_, pinta) in cosas.sortedByDescending { it.first }) pinta()
        if (!v.encierro) calabazas(v)
    }

    /** La tierra negra de la milpa (con nieve, blanca), recortada entre la cerca, el pie del muro y los bordes de abajo y derecho. */
    private fun DrawScope.tierra(v: VistaColonos): Path {
        val cerca = (0..10).map { i -> s(w(LARGO * i / 10f, 0.05f)) }
        val fin = SitioColonos.pueblo(w(LARGO, 0f).x, w(LARGO, 0f).y).y
        val lejos = (0..6).map { i -> val n = fin - (fin + 0.8f) * i / 6f; SitioColonos.sp(SitioColonos.esteEn(n) - 0.1f, n) }
        // La cerca sigue, fuera del cuadro, hacia abajo: su raya alargada hasta pasar el borde.
        val d = cerca[0] - cerca[1]; val baja = cerca[0] + d * ((ALTO + 12f - cerca[0].y) / d.y.coerceAtLeast(0.5f))
        val forma = poligono(listOf(baja) + cerca + lejos + listOf(Offset(400f, ALTO + 12f)))
        // La tierra de riego, más oscura que la de la plaza aun a mediodía (húmeda y negra), y más abajo, más.
        val arriba = v.luzDe(V3(0f, 1f, 0f))
        val negra = lerp(C.NEGRA, C.TIERRA, 0.3f)
        drawPath(forma, Brush.verticalGradient(listOf(v.pincelEn(Offset(330f, 200f)).por(negra, arriba * 0.15f, 0.05f), v.pincelEn(Offset(330f, 270f)).por(lerp(negra, C.NEGRA, 0.3f), -0.15f, 0f)), startY = 200f, endY = ALTO))
        if (v.nieve > 0.03f) drawPath(forma, Brush.verticalGradient(listOf(v.pincelEn(Offset(300f, 160f)).por(C.NIEVE, arriba, 0.08f), v.pincelEn(Offset(330f, 260f)).por(C.NIEVE, arriba, 0f)), startY = 150f, endY = ALTO), alpha = (0.4f + 0.6f * v.nieve).coerceIn(0f, 1f))
        return forma
    }

    /**
     * El bordo: el escalón de un palmo de la plaza al bajo de la milpa, bajo la cerca, con su cara en sombra y una hilada
     * de piedra de arroyo, chica y medio enterrada, a lo largo del filo.
     */
    private fun DrawScope.talud(v: VistaColonos) {
        val arriba = (0..12).map { i -> s(w(LARGO * i / 12f, 0.02f)) }
        val abajo = (0..12).map { i -> s(w(LARGO * i / 12f, 0.36f)) }
        val pinta = v.pintaCerca(V3(HACIA.x, 0.7f, HACIA.y), Offset(310f, 230f))
        drawPath(poligono(arriba + abajo.reversed()), pinta(lerp(C.TIERRA, C.NEGRA, 0.45f)))
        // Al pie del bordo, del lado de la milpa: una franja de sombra blanda.
        val pie = (0..12).map { i -> s(w(LARGO * i / 12f, 0.55f)) }
        drawPath(poligono(abajo + pie.reversed()), pinta(if (v.nieve > 0.15f) C.NIEVE_SOMBRA else lerp(C.NEGRA, C.TIERRA, 0.2f)).copy(alpha = 0.4f))
        // Con nieve, el bordo blanco: su cara en sombra azul y el filo claro; las piedras, con su gorro.
        val nieve = (0.35f + 0.65f * v.nieve).coerceAtMost(1f)
        if (v.nieve > 0.15f) {
            drawPath(poligono(arriba + abajo.reversed()), pinta(C.NIEVE_SOMBRA).copy(alpha = nieve))
            drawPath(poligono(arriba + (12 downTo 0).map { i -> s(w(LARGO * i / 12f, 0.12f)) }), pinta(C.NIEVE).copy(alpha = nieve))
        }
        val az = SitioColonos.fijo("bancal")
        // Piedra de arroyo a hueso, apretada y desigual: grandes y chicas, unas metidas en la tierra, sin hilera de cuentas.
        for (hilada in 0 until 1) {
            var a = az.entre(0f, 0.3f)
            while (a < LARGO) {
                val q = w(a, 0.1f + az.entre(-0.04f, 0.04f)); val c = s(q, 0f); val kk = SitioColonos.k(q.x, q.y)
                val r = az.entre(0.05f, 0.11f) * kk; val ancho = az.entre(0.85f, 1.35f); val alto = az.entre(0.4f, 0.6f)
                if (c.y < ALTO + r && az.real() < 0.85f) {
                    val tono = lerp(lerp(C.PIEDRA, C.TIERRA, az.entre(0.3f, 0.65f)), C.NEGRA, az.entre(0.05f, 0.25f))
                    drawOval(pinta(lerp(tono, C.NEGRA, 0.35f)), c + Offset(-r * ancho, -r * alto * 0.85f), Size(r * ancho * 2f, r * alto * 2f))
                    drawOval(pinta(tono), c + Offset(-r * ancho * 0.85f, -r * alto), Size(r * ancho * 1.6f, r * alto * 1.5f))
                    if (v.nieve > 0.15f) drawOval(pinta(C.NIEVE).copy(alpha = nieve), c + Offset(-r * ancho * 0.75f, -r * alto * 1.15f), Size(r * ancho * 1.5f, r * alto * 0.85f))
                }
                a += az.entre(0.18f, 0.36f)
            }
        }
    }

    /** Los surcos: el lomo de cada fila con su lado de luz y el fondo oscuro; recién abiertos, más marcados y húmedos. */
    private fun DrawScope.surcos(v: VistaColonos) {
        val frescos = v.maiz == Maiz.SURCOS; val nieve = v.nieve
        val luz = v.caraCerca(if (nieve > 0.4f) C.NIEVE else lerp(C.NEGRA, C.TIERRA, if (frescos) 0.55f else 0.45f), V3(-0.3f, 0.8f, -0.5f), Offset(320f, 200f))
        val hondo = v.caraCerca(if (nieve > 0.4f) C.NIEVE_SOMBRA else lerp(C.NEGRA, Color.Black, 0.25f), V3(0.3f, 0.8f, 0.5f), Offset(320f, 200f))
        for (fila in 0 until 9) {
            val d = 0.3f + 0.45f * fila
            val lomo = (0..12).map { i -> w(LARGO * i / 12f, d) }.filter { SitioColonos.dentro(it.x, it.y, 0.2f) && SitioColonos.enElBajo(it.x, it.y) > 0.3f }.map { s(it) }
            if (lomo.size < 2) continue
            val ancho = (0.12f * SitioColonos.k(w(3f, d).x, w(3f, d).y)).coerceIn(0.6f, 5f)
            drawPath(PiezasColonos.linea(lomo.map { it + Offset(0f, ancho * 0.4f) }), hondo.copy(alpha = if (frescos) 0.8f else 0.6f), style = Stroke(ancho))
            drawPath(PiezasColonos.linea(lomo), luz.copy(alpha = if (frescos) 0.8f else 0.55f), style = Stroke(ancho * 0.55f))
        }
        if (v.maiz == Maiz.TIERRA || v.maiz == Maiz.SURCOS || v.maiz == Maiz.RASTROJO) terrones(v)
    }

    /**
     * La tierra de invierno y de antes de sembrar: los terrones del arado sobre cada lomo, irregulares, con su cara de luz;
     * con algo de nieve, la nieve se queda en lo hondo de los surcos, a tramos, y no en los lomos.
     */
    private fun DrawScope.terrones(v: VistaColonos) {
        if (v.nieve > 0.6f) return
        val az = SitioColonos.fijo("terrones")
        val claro = v.caraCerca(lerp(C.NEGRA, C.TIERRA, 0.6f), V3(-0.3f, 0.8f, -0.5f), Offset(320f, 200f))
        val oscuro = v.caraCerca(lerp(C.NEGRA, Color.Black, 0.2f), V3(0.3f, 0.6f, 0.5f), Offset(320f, 200f))
        val nieve = v.nieve in 0.08f..0.75f
        for (fila in 0 until 13) {
            var a = az.entre(0f, 0.3f)
            while (a < LARGO) {
                // Sueltos, no en fila: cada terrón a su lado del lomo, y algunos huecos.
                val d = 0.1f + 0.9f * fila + az.entre(-0.4f, 0.4f); val q = w(a, d)
                if (SitioColonos.dentro(q.x, q.y, 0.2f) && az.real() < 0.75f) {
                    val c = s(q); val kk = SitioColonos.k(q.x, q.y); val r = az.entre(0.05f, 0.11f) * kk
                    if (r > 0.5f && c.y < ALTO + r) {
                        drawOval(oscuro.copy(alpha = 0.7f), Offset(c.x - r, c.y - r * 0.35f), Size(r * 2f, r * 0.8f))
                        drawOval(claro.copy(alpha = 0.8f), Offset(c.x - r * az.entre(0.6f, 0.9f), c.y - r * 0.6f), Size(r * az.entre(1.1f, 1.5f), r * 0.6f))
                    }
                    if (nieve && az.real() < 0.6f) {
                        // La nieve que se queda en lo hondo: manchones desiguales, no rayas.
                        val m = s(w(a, 0.55f + 0.9f * fila)); val rx = az.entre(0.12f, 0.4f) * kk; val ry = rx * az.entre(0.12f, 0.25f)
                        drawOval(v.caraCerca(C.NIEVE, V3(0f, 1f, 0f), m).copy(alpha = az.entre(0.5f, 0.85f)), Offset(m.x - rx, m.y - ry), Size(rx * 2f, ry * 2f))
                    }
                }
                a += az.entre(0.12f, 0.42f) * (if (SitioColonos.hondo(q.x, q.y) > 9f) 1.6f else 1f)
            }
        }
    }

    // ---------------------------------------------------------------- El maíz

    /** Una mata: según cómo está la milpa, su caña, sus hojas (una por una si está cerca), la espiga y el elote. */
    private fun DrawScope.mata(v: VistaColonos, m: Mata, maiz: Maiz, alto: Float) {
        val az = SitioColonos.fijo("mata", m.semilla)
        val h = alto * m.k * az.entre(0.85f, 1.1f); if (h < 0.8f) return
        val p = v.pincelEn(m.base + Offset(0f, -h * 0.5f))
        val luz = v.luzDe(V3(-0.4f, 0.5f, -0.6f))
        val lejos = (m.hondo / 60f).coerceIn(0f, 0.4f)
        val verde = when (maiz) {
            Maiz.SECO, Maiz.RASTROJO, Maiz.COSECHA -> lerp(C.ESPIGA, C.TABLA, 0.35f)
            Maiz.TUMBADO -> lerp(C.MAIZ, C.ESPIGA, 0.35f)
            Maiz.TIERRA, Maiz.SURCOS, Maiz.BROTES, Maiz.ALTO -> lerp(C.MAIZ, C.SAUCE, az.entre(0f, 0.3f))
        }
        val claro = p.por(verde, 0.6f + 0.3f * luz, lejos); val oscuro = p.por(verde, -0.6f, lejos); val medio = p.por(verde, luz * 0.5f, lejos)
        val grueso = (0.035f * m.k).coerceIn(0.4f, 3f)
        when (maiz) {
            Maiz.RASTROJO, Maiz.COSECHA -> rastrojo(m, h, grueso, claro, oscuro, az)
            Maiz.TUMBADO -> tumbada(m, h, grueso, medio, oscuro, az)
            Maiz.BROTES -> hojas(m.base, h, grueso, medio, claro, oscuro, az, if (m.k > 20f) 6 else 3, 0.9f)
            Maiz.TIERRA, Maiz.SURCOS -> Unit
            Maiz.ALTO, Maiz.SECO -> {
                val seca = maiz == Maiz.SECO
                val inclina = az.entre(-0.06f, 0.1f) * h
                val tope = m.base + Offset(inclina, -h)
                drawLine(oscuro, m.base, tope, grueso, StrokeCap.Round)
                drawLine(claro, m.base + Offset(-grueso * 0.3f, 0f), tope + Offset(-grueso * 0.3f, 0f), grueso * 0.4f)
                val cuantas = when { m.k > 26f -> 11; m.k > 12f -> 7; else -> 4 }
                hojas(m.base, h, grueso, medio, claro, oscuro, az, cuantas, if (seca) 1.4f else 1f, inclina)
                if (v.m.arco("maiz") > 0.75f || seca) espiga(tope, h, grueso, p.por(if (seca) lerp(C.ESPIGA, C.TABLA, 0.4f) else C.ESPIGA, 0.5f, lejos), az)
                if (v.m.arco("maiz") > 0.82f && m.k > 9f) elote(m.base + Offset(inclina * 0.55f, -h * 0.55f), h, p.por(if (seca) C.ESPIGA else lerp(C.MAIZ, C.ESPIGA, 0.3f), 0.3f, lejos), p.por(lerp(C.OXIDO, C.ESPIGA, 0.4f), 0.3f, lejos), az)
            }
        }
    }

    /** Las hojas de una mata, alternadas: largas, arqueadas y caídas en la punta; [caida] más de 1 si están secas. */
    private fun DrawScope.hojas(base: Offset, h: Float, grueso: Float, medio: Color, claro: Color, oscuro: Color, az: Azar, cuantas: Int, caida: Float, inclina: Float = 0f) {
        for (i in 0 until cuantas) {
            val t = 0.18f + 0.72f * i / cuantas.coerceAtLeast(1)
            val nudo = base + Offset(inclina * t, -h * t)
            val lado = if (i % 2 == 0) 1f else -1f
            val largo = h * (0.42f - 0.18f * t) * az.entre(0.8f, 1.15f)
            val punta = nudo + Offset(lado * largo * 0.95f, largo * (0.05f + 0.3f * caida * az.real()))
            val arco = nudo + Offset(lado * largo * 0.45f, -largo * (0.32f - 0.12f * caida))
            val ancho = (grueso * 1.6f).coerceAtLeast(0.8f)
            val hoja = Path().apply {
                moveTo(nudo); cubicTo(arco + Offset(0f, -ancho), arco + Offset(lado * largo * 0.3f, -ancho * 0.3f), punta)
                cubicTo(arco + Offset(lado * largo * 0.3f, ancho * 0.8f), arco + Offset(0f, ancho), nudo + Offset(0f, ancho * 0.6f)); close()
            }
            drawPath(hoja, if ((lado > 0f) == (i % 3 == 0)) claro else if (i % 3 == 1) medio else oscuro)
            if (ancho > 2f) drawPath(Path().apply { moveTo(nudo); cubicTo(arco, arco + Offset(lado * largo * 0.3f, 0f), punta) }, oscuro.copy(alpha = 0.5f), style = Stroke(0.4f))
        }
    }

    /** La espiga: unas varillas finas y doradas arriba de la caña. */
    private fun DrawScope.espiga(tope: Offset, h: Float, grueso: Float, c: Color, az: Azar) {
        val l = h * 0.12f
        for (i in -2..2) drawLine(c, tope, tope + Offset(i * l * 0.22f + az.entre(-0.1f, 0.1f) * l, -l * (0.6f + 0.1f * (2 - kotlin.math.abs(i)))), (grueso * 0.5f).coerceAtLeast(0.35f), StrokeCap.Round)
    }

    /** El elote, envuelto en su hoja, con los pelos. */
    private fun DrawScope.elote(en: Offset, h: Float, c: Color, pelos: Color, az: Azar) {
        val l = h * 0.1f; val lado = if (az.real() < 0.5f) 1f else -1f
        drawLine(c, en, en + Offset(lado * l * 0.5f, -l), (l * 0.3f).coerceAtLeast(0.6f), StrokeCap.Round)
        drawLine(pelos, en + Offset(lado * l * 0.5f, -l), en + Offset(lado * l * 0.75f, -l * 1.3f), (l * 0.1f).coerceAtLeast(0.3f))
    }

    /** El rastrojo: la caña cortada en pico, con las hojas secas caídas al pie. */
    private fun DrawScope.rastrojo(m: Mata, h: Float, grueso: Float, claro: Color, oscuro: Color, az: Azar) {
        val tope = m.base + Offset(az.entre(-0.05f, 0.05f) * h, -h)
        drawLine(oscuro, m.base, tope, grueso, StrokeCap.Butt)
        drawLine(claro, tope, tope + Offset(grueso * 0.8f, grueso * 0.6f), grueso * 0.6f)
        if (m.k > 10f) for (i in 0..1) drawLine(claro.copy(alpha = 0.8f), m.base + Offset(-h * 0.3f, -0.3f), m.base + Offset(h * (0.5f + i * 0.4f) * (if (i == 0) 1f else -1f), 0.2f), grueso * 0.8f)
    }

    /** La mata tumbada por el granizo: la caña doblada a media altura y las hojas rotas en el suelo. */
    private fun DrawScope.tumbada(m: Mata, h: Float, grueso: Float, medio: Color, oscuro: Color, az: Azar) {
        val codo = m.base + Offset(0f, -h * 0.3f); val lado = if (az.real() < 0.5f) 1f else -1f
        drawLine(oscuro, m.base, codo, grueso)
        drawLine(medio, codo, codo + Offset(lado * h * 0.6f, h * 0.22f), grueso)
        for (i in 0..2) drawLine(medio.copy(alpha = 0.8f), m.base + Offset(lado * h * 0.1f * i, 0f), m.base + Offset(lado * h * (0.25f + 0.15f * i), -h * 0.05f * i), grueso * 0.9f)
    }

    // ---------------------------------------------------------------- Las calabazas

    /**
     * Las calabazas, en lo cercano de la milpa: las guías que se arrastran hacia el primer plano y **las hojas grandes como
     * sombreros**, cada una con su cara de luz y sus nervios; las calabazas, de agosto a octubre. De mayo a octubre.
     */
    private fun DrawScope.calabazas(v: VistaColonos) {
        val mes = v.m.ficha.dia.substring(5, 7).toInt(); if (mes !in 5..10 || v.nieve > 0.3f) return
        val crece = when (mes) { 5 -> 0.35f; 6 -> 0.7f; else -> 1f }
        val az = SitioColonos.fijo("calabazas")
        val seca = mes == 10 || v.maiz == Maiz.SECO || v.maiz == Maiz.RASTROJO
        val verde = if (seca) lerp(C.MAIZ, C.ESPIGA, 0.55f) else lerp(C.MAIZ, Color(0xFF3E6A34), 0.35f)
        val hojas = (0 until 40).map { val a = az.entre(0.1f, LARGO - 0.4f); val d = az.entre(0.25f, 1.6f); w(a, d) }
            .filter { val c = s(it); c.x in 250f..392f && c.y < ALTO + 8f && SitioColonos.enElBajo(it.x, it.y) > 0.4f && SitioColonos.dentro(it.x, it.y, 0.3f) }
            .sortedByDescending { SitioColonos.hondo(it.x, it.y) }
        // La mata, pegada a la tierra: una sombra baja debajo de todas las hojas, que las asienta.
        for (q in hojas) { val pie = s(q); val r = 0.36f * SitioColonos.k(q.x, q.y); drawOval(v.pincelEn(pie).por(lerp(verde, C.NEGRA, 0.6f), -0.6f, 0f).copy(alpha = 0.45f * crece), pie + Offset(-r, -r * 0.3f), Size(r * 2f, r * 0.55f)) }
        for ((i, q) in hojas.withIndex()) {
            if (az.real() > crece) continue
            val pie = s(q); val k = SitioColonos.k(q.x, q.y); val r = (0.13f + 0.07f * az.real()) * k
            val p = v.pincelEn(pie); val lejos = 0f
            // La guía hacia la siguiente hoja, si está cerca: tendida en la tierra, combada.
            hojas.getOrNull(i + 1)?.let { sig ->
                val b = s(sig); if ((b - pie).getDistance() < 4f * r) {
                    val guia = Path().apply { moveTo(pie.x, pie.y); cubicTo(pie.x + (b.x - pie.x) * 0.3f, pie.y + r * 0.2f, pie.x + (b.x - pie.x) * 0.7f, b.y + r * 0.2f, b.x, b.y) }
                    drawPath(guia, p.por(verde, -0.2f, lejos), style = Stroke((0.022f * k).coerceIn(0.4f, 1.6f)))
                }
            }
            hojaDeCalabaza(p, pie + Offset(0f, -r * 0.3f), r, az.entre(-0.4f, 0.4f), verde, k)
            if (mes >= 7 && i % 3 == 1) calabaza(p, pie + Offset(r * 0.6f, r * 0.1f), k * (if (mes == 7) 0.5f else 0.72f), seca || mes >= 8)
        }
    }

    /**
     * Una hoja de calabaza vista desde arriba y algo de lado: cinco lóbulos redondos (como un sombrero ancho), la cara de
     * luz arriba y la de sombra en el borde de abajo, con sus nervios desde el pecíolo.
     */
    private fun DrawScope.hojaDeCalabaza(p: io.github.ruddy2003.vestigium.ui.escenas.paisaje.Pincel, c: Offset, r: Float, giro: Float, verde: Color, k: Float) {
        val aplasta = 0.58f
        val hoja = Path().apply {
            val paso = 6.2832f / 5f
            fun en(a: Float, rr: Float) = c + Offset(kotlin.math.cos(a) * rr, kotlin.math.sin(a) * rr * aplasta)
            val inicio = en(giro, r * 0.55f); moveTo(inicio.x, inicio.y)
            for (j in 1..5) {
                val a0 = giro + (j - 1) * paso; val a1 = giro + j * paso
                val l1 = en(a0 + 0.2f * paso, r * 1.3f); val l2 = en(a1 - 0.2f * paso, r * 1.3f); val muesca = en(a1, r * 0.55f)
                cubicTo(l1.x, l1.y, l2.x, l2.y, muesca.x, muesca.y)
            }
            close()
        }
        drawPath(hoja, p.por(verde, -0.55f, 0f))
        drawPath(hoja, Brush.verticalGradient(listOf(p.por(lerp(verde, C.ESPIGA, 0.12f), 0.85f, 0f), p.por(verde, 0.2f, 0f), p.por(verde, -0.3f, 0f)), c.y - r * aplasta, c.y + r * aplasta))
        for (j in 0 until 5) {
            val a = giro + j / 5f * 6.2832f
            drawLine(p.por(lerp(verde, C.CAL, 0.35f), 0.5f, 0f).copy(alpha = 0.55f), c, c + Offset(kotlin.math.cos(a) * r * 0.8f, kotlin.math.sin(a) * r * 0.8f * aplasta), (0.01f * k).coerceIn(0.3f, 0.9f))
        }
    }

    /** Una calabaza, gajo por gajo. */
    private fun DrawScope.calabaza(p: io.github.ruddy2003.vestigium.ui.escenas.paisaje.Pincel, pie: Offset, k: Float, madura: Boolean) {
        val r = 0.2f * k; val col = if (madura) lerp(C.ESPIGA, C.OXIDO, 0.45f) else lerp(C.MAIZ, C.ESPIGA, 0.3f)
        drawOval(Color.Black.copy(alpha = 0.3f), pie + Offset(-r * 1.1f, -r * 0.25f), Size(r * 2.2f, r * 0.5f))
        for (j in -1..1) drawOval(p.por(col, 0.3f - 0.4f * kotlin.math.abs(j), 0f), pie + Offset(-r * 0.55f + j * r * 0.5f, -r * 1.35f), Size(r * 1.1f, r * 1.35f))
        drawLine(p.por(C.TABLA, 0f, 0f), pie + Offset(0f, -r * 1.3f), pie + Offset(r * 0.15f, -r * 1.6f), (0.03f * k).coerceAtLeast(0.6f))
    }

    // ---------------------------------------------------------------- La cerca, las trojes, el carro, el pozo

    /** Un tramo de la cerca, de palos de sauce (de un metro) con dos alambres. */
    fun DrawScope.cerca(v: VistaColonos, a0: Float, a1: Float) {
        val n = V3(-HACIA.x, 0f, -HACIA.y)
        for (a in listOf(a0, a1)) {
            val q = w(a, 0f); val pie = s(q); val k = SitioColonos.k(q.x, q.y); val top = s(q, altoDelPalo(a))
            val pinta = v.pintaCerca(n, pie)
            // Sauce seco, gris claro: un palo que no pesa delante del muro.
            drawLine(pinta(lerp(C.TABLA, C.CAL, 0.2f)), pie, top, (0.06f * k).coerceIn(0.6f, 2.6f), StrokeCap.Butt)
            drawLine(pinta(lerp(C.TABLA, C.CAL, 0.5f)), pie + Offset((-0.015f * k).coerceAtLeast(-0.8f), 0f), top + Offset((-0.015f * k).coerceAtLeast(-0.8f), 0f), (0.025f * k).coerceIn(0.3f, 1f))
            // El primero, quebrado: la punta astillada, al sesgo.
            if (a < PRIMERO) drawPath(poligono(top + Offset(-0.035f * k, 0f), top + Offset(0.035f * k, -0.05f * k), top + Offset(0.035f * k, 0.02f * k)), pinta(lerp(C.TABLA, C.CAL, 0.45f)))
            if (v.nieve > 0.2f) drawLine(pinta(C.NIEVE), top, top + Offset(0f, (0.04f * k).coerceAtLeast(0.6f)), (0.09f * k).coerceIn(0.6f, 5f))
        }
        val pinta = v.pintaCerca(n, s(w((a0 + a1) / 2f, 0f)))
        // Del palo quebrado, el alambre de arriba sale de su punta (y cuelga más).
        for (alto in listOf(0.45f, 0.85f)) drawPath(PiezasColonos.alambre(s(w(a0, 0f), minOf(alto, altoDelPalo(a0) - 0.05f)), s(w(a1, 0f), minOf(alto, altoDelPalo(a1) - 0.05f)), 0.8f), pinta(C.NEGRA).copy(alpha = 0.6f), style = Stroke(0.4f))
    }

    /** Hasta aquí (a lo largo de la cerca), el primer palo: el de la entrada, quebrado a 0.52 m, con la punta en el pie del muro. */
    private const val PRIMERO = DESDE + 0.05f
    private fun altoDelPalo(a: Float): Float = if (a < PRIMERO) 0.52f else 1.0f        // `revision_3_colonos.md`, punto 4

    /**
     * La entrada de la milpa, abajo a la derecha, por donde entra el carro: abierta, sin más que el primer palo de la cerca;
     * desde que Elías camina, con dos vueltas de alambre en lo alto del palo (la tranca que se pone de noche).
     */
    private fun DrawScope.entrada(v: VistaColonos) {
        if (Senal.ALAMBRE_EN_LA_PUERTA !in v.senales) return
        val q = w(DESDE, 0f); val k = SitioColonos.k(q.x, q.y); val pinta = v.pintaCerca(V3(-HACIA.x, 0f, -HACIA.y), s(q))
        val g = (0.05f * k).coerceIn(0.6f, 2.6f)
        for (i in 0..1) { val c = s(q, 0.36f + 0.09f * i); drawOval(pinta(lerp(C.LAMINA, Color.White, 0.3f)), c + Offset(-g * 1.1f, -g * 0.35f), Size(g * 2.2f, g * 0.7f), style = Stroke(0.6f)) }
        // La punta suelta del alambre, que cuelga.
        val c = s(q, 0.4f); drawLine(pinta(lerp(C.LAMINA, Color.White, 0.2f)), c + Offset(g * 1.1f, 0f), c + Offset(g * 1.6f, g * 2.4f), 0.5f)
    }

    /**
     * Una troje: el cuarto de adobe sobre sus patas de piedra (para que no suban los ratones), con las hiladas de adobe y
     * el revoque caído a manchas, el techo de lámina oxidada, la puerta alta de tablas (abierta el día de las trojes, con
     * las mazorcas dentro) y las ristras de mazorcas colgadas del alero.
     */
    fun DrawScope.troje(v: VistaColonos, c: Caja) {
        val k = c.k; val az = SitioColonos.fijo("troje", c.e)
        val w = c.ancho / 2f; val f = c.fondo / 2f
        // Lo oscuro de debajo, entre las patas, y las patas: tres piedras redondas apiladas en cada esquina y en medio.
        drawPath(poligono(c.p(-w, -c.pie, -f), c.p(w, -c.pie, -f), c.p(w, -c.pie, f), c.p(-w, -c.pie, f)), Color.Black.copy(alpha = 0.4f))
        drawPath(poligono(c.p(-w, 0f, -f), c.p(w, 0f, -f), c.p(w, 0f, f), c.p(-w, 0f, f)), Color.Black.copy(alpha = 0.3f))
        for ((x, z) in listOf(-1f to 1f, 1f to 1f, -1f to -1f, 0f to -1f, 1f to -1f, -1f to 0f)) {
            val pinta = v.pintaCerca(V3(-0.7f, 0.3f, -0.7f), c.p(x * (w - 0.15f), 0f, z * (f - 0.15f)))
            for (i in 0 until 3) {
                val q = c.p(x * (w - 0.15f), -c.pie + (i + 0.5f) * c.pie / 3f, z * (f - 0.15f)); val r = (0.13f - 0.015f * i) * k
                drawOval(pinta(lerp(C.PIEDRA, C.NEGRA, 0.35f)), q + Offset(-r, -r * 0.55f), Size(r * 2f, r * 1.15f))
                drawOval(pinta(lerp(C.PIEDRA, C.CAL, az.entre(0f, 0.25f))), q + Offset(-r * 0.85f, -r * 0.62f), Size(r * 1.5f, r * 0.8f))
            }
        }
        for ((n, q) in c.paredes()) pared(v, q, n, k, az)
        // El hastial de adobe sobre la cara de delante, bajo la cumbre.
        if (c.seVe(0f, -1f)) {
            val q = listOf(c.p(-w, c.alto, -f), c.p(0f, c.alto + CUMBRE, -f), c.p(w, c.alto, -f))
            drawPath(poligono(q), v.pintaCerca(c.normal(0f, 0f, -1f), q[1])(lerp(C.ADOBE, C.CAL, 0.12f)))
            puertaDeLaTroje(v, c, k)
        }
        techo(v, c, k)
        if (!v.encierro && v.nieve < 0.3f) ristras(v, c, k)
    }

    /** El techo de dos aguas, de lámina oxidada con sus ondas: la cumbre corre de delante atrás; un agua al sol y la otra no. */
    private fun DrawScope.techo(v: VistaColonos, c: Caja, k: Float) {
        val w = c.ancho / 2f + 0.2f; val f = c.fondo / 2f + 0.22f
        val aguas = listOf(-1f, 1f).map { lado ->
            val q = listOf(c.p(0f, c.alto + CUMBRE, -f), c.p(lado * w, c.alto - 0.06f, -f), c.p(lado * w, c.alto - 0.06f, f), c.p(0f, c.alto + CUMBRE, f))
            Triple(q, c.normal(lado * 0.7f, 0.71f, 0f), c.hondoDe(lado * w * 0.5f, 0f))
        }
        for ((q, n, _) in aguas.sortedByDescending { it.third }) {
            val forma = poligono(q); val color = v.caraCerca(lerp(C.LAMINA, C.OXIDO, 0.5f), n, q[0], 0.1f)
            drawPath(forma, color)
            clipPath(forma) { for (i in 1 until 10) { val u = i / 10f; drawLine(lerp(color, C.NEGRA, 0.35f).copy(alpha = 0.5f), lerpO(q[0], q[3], u), lerpO(q[1], q[2], u), (0.03f * k).coerceIn(0.3f, 1f)) } }
            drawLine(lerp(color, C.NEGRA, 0.5f), q[1], q[2], (0.04f * k).coerceIn(0.5f, 1.4f))       // el canto del alero
            if (v.nieve > 0.15f) drawPath(forma, v.caraCerca(C.NIEVE, n, q[0], 0.1f).copy(alpha = (0.4f + 0.6f * v.nieve).coerceAtMost(1f)))
        }
        drawLine(v.caraCerca(lerp(C.OXIDO, C.LAMINA, 0.3f), V3(0f, 1f, 0f), aguas[0].first[0], 0.1f), aguas[0].first[0], aguas[0].first[3], (0.05f * k).coerceIn(0.5f, 1.5f))
    }

    /** Una pared de adobe: el barro, las hiladas con sus juntas trabadas, el revoque caído a manchas y lo mojado de abajo. */
    private fun DrawScope.pared(v: VistaColonos, q: List<Offset>, n: V3, k: Float, az: Azar) {
        val pinta = v.pintaCerca(n, lerpO(q[3], q[2], 0.5f))
        val forma = poligono(q)
        drawPath(forma, pinta(C.ADOBE))
        clipPath(forma) {
            val junta = pinta(lerp(C.ADOBE, C.NEGRA, 0.3f)).copy(alpha = 0.5f); val g = (0.02f * k).coerceIn(0.3f, 0.9f)
            val hiladas = 7
            for (h in 1 until hiladas) {
                val y = h / hiladas.toFloat()
                drawLine(junta, lerpO(q[3], q[0], y), lerpO(q[2], q[1], y), g)
                for (j in 0 until 5) {
                    val x = (j + if (h % 2 == 0) 0.5f else 0f) / 5f
                    drawLine(junta, lerpO(lerpO(q[3], q[2], x), lerpO(q[0], q[1], x), y), lerpO(lerpO(q[3], q[2], x), lerpO(q[0], q[1], x), y - 1f / hiladas), g)
                }
            }
            // El revoque de cal que queda, a manchas, más claro; y lo de abajo, oscuro de las salpicaduras.
            repeat(4) {
                val pt = lerpO(lerpO(q[3], q[2], az.entre(0.1f, 0.9f)), lerpO(q[0], q[1], az.entre(0.1f, 0.9f)), az.entre(0.3f, 0.9f))
                drawOval(pinta(lerp(C.ADOBE, C.CAL, 0.45f)), pt, Size(az.entre(0.3f, 0.6f) * k, az.entre(0.2f, 0.35f) * k))
            }
            val arriba = minOf(q[0].y, q[1].y); val abajo = maxOf(q[2].y, q[3].y)
            drawRect(Brush.verticalGradient(listOf(Color.Transparent, pinta(lerp(C.ADOBE, C.NEGRA, 0.5f)).copy(alpha = 0.5f)), arriba + (abajo - arriba) * 0.6f, abajo), Offset(minOf(q[0].x, q[3].x) - 2f, arriba), Size(kotlin.math.abs(q[1].x - q[0].x) + 4f, abajo - arriba + 2f))
        }
    }

    /** La puerta alta, en la cara del oeste: de tablas, cerrada con un palo; abierta, lo oscuro con las mazorcas. */
    private fun DrawScope.puertaDeLaTroje(v: VistaColonos, c: Caja, k: Float) {
        val z = -c.fondo / 2f - 0.02f; val y1 = c.alto + 0.2f
        val hoja = listOf(c.p(-0.3f, y1, z), c.p(0.3f, y1, z), c.p(0.3f, 0.12f, z), c.p(-0.3f, 0.12f, z))
        val pinta = v.pintaCerca(c.normal(0f, 0f, -1f), hoja[3])
        val abierta = Senal.TROJES_ABIERTAS in v.senales || Senal.COSTALES_DE_MAIZ in v.senales
        drawPath(poligono(hoja), pinta(if (abierta) Color(0xFF1E1714) else lerp(C.TABLA, C.PINO, 0.15f)))
        if (abierta) {
            // Las mazorcas amontonadas dentro, hasta media puerta.
            val az = SitioColonos.fijo("mazorcas", c.e)
            repeat(9) {
                val q = lerpO(lerpO(hoja[3], hoja[2], az.entre(0.1f, 0.9f)), lerpO(hoja[0], hoja[1], az.entre(0.1f, 0.9f)), az.entre(0f, 0.45f))
                drawOval(pinta(lerp(C.ESPIGA, C.OXIDO, az.entre(0f, 0.4f))), q + Offset(-0.09f * k, -0.04f * k), Size(0.18f * k, 0.08f * k))
            }
        } else {
            for (i in 1..2) drawLine(pinta(C.TABLA_OSC), lerpO(hoja[0], hoja[1], i / 3f), lerpO(hoja[3], hoja[2], i / 3f), (0.02f * k).coerceIn(0.3f, 0.8f))
            drawLine(pinta(C.TABLA_OSC), lerpO(hoja[3], hoja[0], 0.45f) + Offset(-0.05f * k, 0f), lerpO(hoja[2], hoja[1], 0.45f) + Offset(0.05f * k, 0f), (0.05f * k).coerceIn(0.5f, 1.6f))
        }
        // El marco: dos palos y el dintel.
        for (x in listOf(-0.34f, 0.34f)) drawLine(pinta(C.TABLA_OSC), c.p(x, y1 + 0.06f, z), c.p(x, 0.1f, z), (0.05f * k).coerceIn(0.5f, 1.5f))
        drawLine(pinta(C.TABLA_OSC), c.p(-0.4f, y1 + 0.06f, z), c.p(0.4f, y1 + 0.06f, z), (0.06f * k).coerceIn(0.5f, 1.6f))
    }

    /** Las ristras de mazorcas, colgadas del alero junto a la puerta: cada una, una fila de mazorcas con su hoja. */
    private fun DrawScope.ristras(v: VistaColonos, c: Caja, k: Float) {
        if (!c.seVe(0f, -1f)) return
        val z = -c.fondo / 2f - 0.1f
        val az = SitioColonos.fijo("ristras", c.e)
        for (x in listOf(-0.62f, 0.6f)) {
            val arriba = c.p(x, c.alto + 0.1f, z); val pinta = v.pintaCerca(c.normal(0f, 0f, -1f), arriba)
            val largo = az.entre(0.55f, 0.8f)
            drawLine(pinta(C.GACETA), arriba, c.p(x, c.alto - largo, z), 0.5f)
            for (i in 0 until 5) {
                val q = c.p(x, c.alto - 0.02f - i * largo / 5f, z) + Offset(if (i % 2 == 0) -0.04f * k else 0.04f * k, 0f)
                drawOval(pinta(if (i % 3 == 1) lerp(C.OXIDO, C.ESPIGA, 0.4f) else C.ESPIGA), q + Offset(-0.06f * k, -0.07f * k), Size(0.12f * k, 0.15f * k))
            }
        }
    }

    /** El carro de dos ruedas, apartado junto a las trojes con las varas en el suelo. */
    private fun DrawScope.carro(v: VistaColonos) {
        val e = CARRO.x; val n = CARRO.y; val k = SitioColonos.k(e, n); val pinta = v.pintaCerca(V3(-0.6f, 0.3f, -0.7f), s(CARRO))
        fun q(x: Float, y: Float, z: Float) = SitioColonos.s(e + x * 0.971f - z * 0.2365f, n + x * 0.2365f + z * 0.971f, y)
        drawPath(poligono(q(-1f, 0.9f, -0.6f), q(1f, 0.9f, -0.6f), q(1f, 0.5f, -0.6f), q(-1f, 0.5f, -0.6f)), pinta(C.TABLA))
        drawPath(poligono(q(-1f, 0.9f, -0.6f), q(-1f, 0.9f, 0.6f), q(-1f, 0.5f, 0.6f), q(-1f, 0.5f, -0.6f)), pinta(C.TABLA_OSC))
        for (z in listOf(-0.6f, 0.6f)) drawLine(pinta(C.TABLA_OSC), q(-1f, 0.5f, z), q(-2.6f, 0f, z * 0.5f), 0.08f * k)
        val rueda = q(0f, 0.45f, -0.65f); drawOval(pinta(C.NEGRA), rueda + Offset(-0.42f * k, -0.45f * k), Size(0.5f * k, 0.9f * k), style = Stroke(0.08f * k))
        drawLine(pinta(C.TABLA_OSC), rueda + Offset(-0.17f * k, -0.4f * k), rueda + Offset(-0.17f * k, 0.4f * k), 0.05f * k)
    }

    /** El pozo de Joaquín: el brocal de piedra, los dos palos, el travesaño con su polea, la cuerda y la cubeta. */
    private fun DrawScope.pozo(v: VistaColonos) {
        val pie = s(POZO); val k = SitioColonos.k(POZO.x, POZO.y); val pinta = v.pintaCerca(V3(-0.6f, 0.2f, -0.8f), pie)
        val w = 0.95f * k; val h = 0.6f * k
        drawRect(Brush.horizontalGradient(listOf(pinta(lerp(C.PIEDRA, C.NEGRA, 0.25f)), pinta(C.PIEDRA), pinta(lerp(C.PIEDRA, C.NEGRA, 0.3f))), pie.x - w / 2f, pie.x + w / 2f), Offset(pie.x - w / 2f, pie.y - h), Size(w, h))
        drawOval(pinta(lerp(C.PIEDRA, Color.White, 0.15f)), Offset(pie.x - w / 2f, pie.y - h - 0.18f * k), Size(w, 0.36f * k))
        drawOval(Color(0xFF15110F), Offset(pie.x - w * 0.38f, pie.y - h - 0.1f * k), Size(w * 0.76f, 0.22f * k))
        for (x in listOf(-0.45f, 0.45f)) drawLine(pinta(C.TABLA_OSC), pie + Offset(x * k, -h), pie + Offset(x * k, -1.75f * k), 0.09f * k)
        drawLine(pinta(C.TABLA), pie + Offset(-0.55f * k, -1.7f * k), pie + Offset(0.55f * k, -1.7f * k), 0.08f * k)
        drawCircle(pinta(C.LAMINA_OSC), 0.09f * k, pie + Offset(0f, -1.62f * k))
        drawLine(pinta(C.GACETA), pie + Offset(0f, -1.6f * k), pie + Offset(0.25f * k, -1.0f * k), 0.3f)
        drawRect(pinta(C.LAMINA), pie + Offset(0.12f * k, -1.0f * k), Size(0.26f * k, 0.24f * k))
    }

    /** El día de la siembra: las cubetas con la semilla, en fila junto al primer surco. */
    private fun DrawScope.cubetas(v: VistaColonos) {
        for (i in 0 until 6) {
            val q = w(1.0f + i * 1.0f, 0.45f); val pie = s(q); val k = SitioColonos.k(q.x, q.y); val pinta = v.pintaCerca(V3(-0.5f, 0.3f, -0.8f), pie)
            val w = 0.3f * k; val h = 0.32f * k
            drawPath(poligono(pie + Offset(-w / 2f, -h), pie + Offset(w / 2f, -h), pie + Offset(w * 0.4f, 0f), pie + Offset(-w * 0.4f, 0f)), pinta(if (i % 2 == 0) C.LAMINA else lerp(C.AZUL, C.LAMINA, 0.4f)))
            drawOval(pinta(C.ESPIGA), Offset(pie.x - w / 2f, pie.y - h - 0.05f * k), Size(w, 0.1f * k))
        }
    }
}
