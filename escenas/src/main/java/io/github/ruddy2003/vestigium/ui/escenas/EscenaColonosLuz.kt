package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.PiezasColonos.lerpO
import io.github.ruddy2003.vestigium.ui.escenas.SitioColonos.H
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ALTO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Luces
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Rayo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.luna
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.sol
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Clima
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * La luz de El Remanso (`docs/diseno/ESCENAS.md`, 2 bis), en un sitio sin montes ni árboles: la forma de la luz la dan
 * **tres sombras que caminan**.
 *
 * - **Por la mañana, la sombra del muro** ([sombraDelMuro]): el sol sale por el este, detrás del muro; su sombra larga se
 *   tiende hacia quien mira sobre la plaza y la milpa, con las franjas de sol de sus huecos, y los rayos que entran por el
 *   hueco (o entre las tablas) se ven en el humo y el polvo ([luzEnElAire]).
 * - **A mediodía, las sombras de las nubes** ([nubes]): «cruzan el llano como rebaños», y pasan por el muro, los techos y
 *   la milpa; el sol alto deja sombras cortas y duras.
 * - **Por la tarde, la sombra de lo alto del pueblo** ([tarde]), que queda a la espalda de quien mira: sube por la plaza y
 *   por el muro hasta dejar encendidos solo el tanque de la torre y la punta de la antena ([alumbrados]); luego, tampoco.
 * - **De noche, a dos luces**: las bombillas, la fogata en brasas y los faroles, cálidos, contra la luna sobre el llano.
 *
 * El sol se mueve de verdad alrededor de quien mira **[Aproximación]**: sale por el este-nordeste (delante, a contraluz),
 * pasa por el sur (a la derecha y a la espalda) y se pone por el oeste-noroeste (a la espalda); su disco en el cielo es
 * el de todos los cuadros (`Luces`).
 */
internal object LuzColonos {
    private val C = ColorColonos

    // ---------------------------------------------------------------- El sol y la luna

    /**
     * La luz que tumba las sombras: [dir], hacia ella, en los ejes de quien mira (derecha, arriba, adelante); [mundo], lo
     * mismo en el mundo (este, arriba, norte); [rayo], para las piezas del paisaje (ojo: su `ay` es positivo cuando la luz
     * viene de delante, y entonces las sombras bajan hacia quien mira).
     */
    class Sol(val dir: V3, val mundo: V3, val rayo: Rayo, val luna: Boolean) {
        /** De −1 (de espaldas a la luz) a 1 (de cara), para una cara con la normal [w] en los ejes de quien mira. */
        fun t(w: V3): Float = (((w.x * dir.x + w.y * dir.y + w.z * dir.z) - 0.08f) / 0.8f).coerceIn(-1f, 1f)

        /** Cuánto se corre en el suelo (este, norte) la sombra de un metro de alto. */
        val corre: Offset get() { val y = mundo.y.coerceAtLeast(0.11f); return Offset(-mundo.x / y, -mundo.z / y) }
    }

    /** La hora del sol (de 5.6 a 20.4) por dónde va en el cielo. */
    fun horaDelSol(l: Luces): Float = 5.6f + 14.8f * ((0.86f - l.solX) / 0.52f)

    /** Cuánto alumbra la luna, de 0 (de día, sin luna o cubierto) a 1. */
    fun luna(l: Luces): Float = if (l.lunaAltura <= 0.05f) 0f else ((l.noche - 0.45f) / 0.3f).coerceIn(0f, 1f) * ((0.62f - l.nublado) / 0.3f).coerceIn(0f, 1f)

    /**
     * Por dónde va el sol en el mundo a la hora [h]: el rumbo (en los ejes del pueblo, de 62° al salir a 298° al ponerse;
     * en los del mundo, [SitioColonos.GIRO] más) y la altura (baja por la mañana y por la tarde).
     */
    fun rumbo(h: Float): Float = 180f + SitioColonos.GIRO + 16f * (h - 13f)
    fun altura(h: Float): Float = maxOf(1.5f, 62f * sin(PI.toFloat() * ((h - 5.6f) / 14.8f).coerceIn(0f, 1f)).pow(1.6f))

    /**
     * Dónde se ve el disco del sol en el lienzo, con esta cámara (por su rumbo y su altura), o null si no se ve: sale casi
     * enfrente, se va a la derecha del cuadro hacia las ocho, y por la tarde está a la espalda (de la tarde se ve lo que
     * alumbra, no el sol).
     */
    fun solEnElCielo(l: Luces): Offset? {
        if (l.solAltura < -0.2f) return null
        val h = horaDelSol(l); val az = rumbo(h) - 62f
        if (az < -60f || az > 58f) return null
        val ra = Math.toRadians(az.toDouble()); val el = Math.toRadians(altura(h).toDouble())
        return Offset(SitioColonos.CX + SitioColonos.F * kotlin.math.tan(ra).toFloat(), H - SitioColonos.F * (kotlin.math.tan(el) / cos(ra)).toFloat())
    }

    /** La luz para pintar los astros: la misma, con el sol en su sitio de esta cámara (o sin sol, si no se ve). */
    fun lucesDelCielo(l: Luces): Luces {
        val p = solEnElCielo(l)
        return Luces(alto = l.alto, medio = l.medio, bajo = l.bajo, ambiente = l.ambiente, bruma = l.bruma, brumaFuerza = l.brumaFuerza,
            solX = (p?.x ?: 0f) / ANCHO, solAltura = if (p == null) l.solAltura else 1f - p.y / H, solColor = l.solColor,
            solFuerza = if (p == null) 0f else l.solFuerza, lunaX = l.lunaX, lunaAltura = l.lunaAltura, estrellas = l.estrellas,
            noche = l.noche, nublado = l.nublado, eclipse = l.eclipse)
    }

    fun sol(m: Momento, l: Luces): Sol {
        val base = Rayo(l)
        if (base.fuerza > 0.05f || l.noche < 0.55f) {
            val h = horaDelSol(l); val az = Math.toRadians(rumbo(h).toDouble()); val el = Math.toRadians(altura(h).toDouble())
            val mundo = V3((sin(az) * cos(el)).toFloat(), sin(el).toFloat(), (cos(az) * cos(el)).toFloat())
            return Sol(SitioColonos.normal(mundo), mundo, rayoDe(SitioColonos.normal(mundo), base.fuerza, base.color, base.contraste, base.dia), false)
        }
        // La luna: desde su sitio en el cielo (sobre el llano, delante), corta y azul.
        val k = luna(l); val q = l.luna(H)
        val crudo = V3((q.x - SitioColonos.CX) / SitioColonos.F, (H - q.y) / SitioColonos.F + 0.25f, 1f)
        val n = sqrt(crudo.x * crudo.x + crudo.y * crudo.y + 1f); val dir = V3(crudo.x / n, crudo.y / n, crudo.z / n)
        val mundo = V3(dir.x * SitioColonos.CS + dir.z * SitioColonos.SN, dir.y, -dir.x * SitioColonos.SN + dir.z * SitioColonos.CS)
        return Sol(dir, mundo, rayoDe(dir, 0.4f * k, Color(0xFF5E66AC), 0.3f + 0.4f * k, 0f), true)
    }

    private fun rayoDe(dir: V3, fuerza: Float, color: Color, contraste: Float, dia: Float): Rayo {
        val y = dir.y.coerceAtLeast(0.1f); val horiz = sqrt(dir.x * dir.x + dir.z * dir.z)
        val cruda = (dir.x * 1.8f).coerceIn(-1f, 1f); val lat = if (abs(cruda) < 0.35f) (if (cruda < 0f) -0.35f else 0.35f) else cruda
        val cot = (horiz / y).coerceIn(0.2f, 6f)
        return Rayo(dia = dia, lat = lat, cot = cot, tan = 1f / cot, ax = (-dir.x / y).coerceIn(-3f, 3f), ay = (0.3f * dir.z / y).coerceIn(-1.6f, 1.6f),
            fuerza = fuerza, color = color, contraste = contraste)
    }

    // ---------------------------------------------------------------- La sombra de la tarde

    /**
     * La sombra de lo alto del pueblo a una hora: cuánta hay ([cuanta], de 0 a 1, con el sol y el cielo) y hasta dónde ha
     * subido ([sube], de 0, nada, a 1, todo).
     */
    class Sombra(val cuanta: Float, val sube: Float) {
        /** La altura de la línea en la columna [x]: algo más alta a la izquierda (lo cercano se apaga antes), con el borde de los techos. */
        fun y(x: Float): Float = (300f - 250f * sube) + 0.25f * (x - 190f) + borde(x)

        /** El borde: la sombra de los techos de lámina de la fila de arriba, a escalones. */
        private fun borde(x: Float): Float {
            val tramo = ((x + 400f) / 23f).toInt(); val dentro = ((x + 400f) % 23f) / 23f
            val alto = (((tramo * 7919) % 13) / 13f - 0.5f) * 5f
            return alto + if (dentro > 0.82f) 1.6f else 0f
        }
    }

    /** Hasta dónde ha subido la sombra a la hora del sol [h]: nada antes de las 15:36; deja el pueblo hacia las 19:00, lo alto a las 19:40, todo a las 19:54 **[Aproximación]**. */
    fun sube(h: Float): Float = ((h - 15.6f) / 4.3f).coerceIn(0f, 1f)

    fun tarde(m: Momento, l: Luces): Sombra {
        if (l.solAltura < -0.05f) return Sombra(0f, 1f)
        val h = horaDelSol(l); if (h < 13f) return Sombra(0f, 0f)
        return Sombra(cuantaDeSol(l), sube(h))
    }

    /** Cuánta sombra de sol puede haber: nada de noche ni con el cielo cubierto. */
    fun cuantaDeSol(l: Luces): Float = (Rayo(l).fuerza / 0.72f).coerceIn(0f, 1f) * ((0.55f - l.nublado) / 0.25f).coerceIn(0f, 1f)

    /** Cuánta sombra de la tarde hay en [p], de 0 a 1 (con el borde blando). */
    fun sombraEn(s: Sombra, p: Offset): Float = if (s.cuanta <= 0.01f) 0f else s.cuanta * ((p.y - s.y(p.x) + 5f) / 10f).coerceIn(0f, 1f)

    /** Toda la sombra grande en [p] (la de la tarde, la larga del muro por la mañana y la de las nubes): para el gato. */
    fun sombraEn(m: Momento, l: Luces, p: Offset): Float {
        val sol = sol(m, l)
        return maxOf(sombraEn(tarde(m, l), p), sombraDelMuro(m, sol)?.en(p) ?: 0f, enNube(nubes(m, l), p) * 0.8f)
    }

    /** Lo alto que la sombra de la tarde deja para el final. */
    internal enum class Alto { PLAZA, MURO, POSTE, TANQUE, ANTENA }

    /** Dónde está cada cosa alta en el lienzo (el tanque, solo si hay torre). */
    fun dondeEsta(m: Momento): Map<Alto, Offset> = buildMap {
        put(Alto.PLAZA, SitioColonos.FOGATA_EN); put(Alto.MURO, SitioColonos.CUMBRE_MURO); put(Alto.POSTE, SitioColonos.PUNTA_POSTE)
        put(Alto.ANTENA, SitioColonos.PUNTA_ANTENA)
        when (EscenaColonos.torre(m)) {
            EscenaColonos.Torre.TERMINADA -> put(Alto.TANQUE, SitioColonos.TECHO_TANQUE)
            EscenaColonos.Torre.A_MEDIO, EscenaColonos.Torre.NADA -> Unit
        }
    }

    /**
     * Lo que todavía tiene sol: con la sombra de la tarde, lo que queda por encima de su línea; por la mañana y a mediodía,
     * todo; sin sol, nada. Al final de la tarde, solo el tanque y la punta de la antena («la última luz del día se queda un
     * rato en la antena de la casa de la radio, arriba del todo, cuando el pueblo ya está en sombra»).
     */
    fun alumbrados(m: Momento): Set<Alto> {
        val l = EscenaColonos.luces(m); val s = tarde(m, l); val donde = dondeEsta(m)
        if (l.solAltura < -0.05f || cuantaDeSol(l) <= 0.05f) return emptySet()                // de noche, la luna no cuenta
        if (s.cuanta <= 0.05f) return donde.keys
        return donde.filter { (_, q) -> q.y < s.y(q.x) }.keys
    }

    /** Lo que la sombra de la tarde puede cubrir: la tierra, debajo del horizonte, y lo alto que lo cruza (el poste, la antena, la torre). */
    fun tierra(v: VistaColonos): Path {
        val tierra = Path().apply { addRect(Rect(-10f, H - 1.5f, ANCHO + 10f, ALTO + 10f)) }
        val altos = buildList {
            add(LlanoColonos.loma())
            add(PuebloColonos.siluetaDelPoste()); add(PuebloColonos.siluetaDeLaAntena())
            if (v.torre != EscenaColonos.Torre.NADA) add(LlanoColonos.siluetaDeLaTorre(v))
        }
        return union(listOf(tierra) + altos)
    }

    // ---------------------------------------------------------------- La sombra larga del muro

    /** La sombra del muro en el suelo, en el lienzo: los trozos (cada uno, un polígono) y cuánta hay. */
    class SombraDelMuro(val cuanta: Float, val formas: List<List<Offset>>) {
        val caminos: List<Path> by lazy { formas.map { poligono(it) } }
        fun en(p: Offset): Float = if (formas.any { dentro(it, p) }) cuanta else 0f
    }

    /**
     * La sombra del muro sobre el suelo del pueblo, donde el sol le da por fuera: el tramo recto, con el sol del este (por
     * la mañana); el tramo en diagonal, también hasta pasado mediodía (le da por fuera mientras el sol no pase de su
     * línea). Cada metro del borde de arriba del muro, empujado por el sol hasta dar con el suelo (que sube hacia quien
     * mira, así que la sombra se acorta). Donde el muro tiene huecos (el hueco del este, lo quemado), no hay sombra:
     * entran las franjas de sol.
     */
    fun sombraDelMuro(m: Momento, sol: Sol): SombraDelMuro? {
        if (sol.luna) return null
        val ps = SitioColonos.pueblo(sol.mundo)
        // Lo que le da el sol por fuera al tramo en diagonal: el sol contra la normal de fuera (la de dentro, al revés).
        val dx = SitioColonos.MURO_E - SitioColonos.MURO_E_SUR; val dn = SitioColonos.QUIEBRE_N - SitioColonos.MURO_SUR
        val porFuera = (ps.x * dn - ps.z * dx) / kotlin.math.hypot(dx, dn)
        if (ps.x <= 0.05f && porFuera <= 0.05f) return null
        val cuanta = cuantaDeSol(EscenaColonos.luces(m)); if (cuanta <= 0.05f) return null
        val tramos = MuroColonos.perfil(m)
        val formas = ArrayList<List<Offset>>()
        var pie = ArrayList<Offset>(); var lejos = ArrayList<Offset>()
        fun cierra() { if (pie.size >= 2) formas += pie + lejos.reversed(); pie = ArrayList(); lejos = ArrayList() }
        for ((e, n, alto) in tramos) {
            val tapa = if (SitioColonos.pueblo(e, n).y <= SitioColonos.QUIEBRE_N) porFuera > 0.05f else ps.x > 0.05f
            if (alto <= 0.05f || !tapa) { cierra(); continue }
            val g = SitioColonos.suelo(e, n)
            pie += SitioColonos.p(e, g, n); lejos += alSuelo(e, g + alto, n, sol)
        }
        cierra()
        return SombraDelMuro(cuanta, formas)
    }

    /** Dónde da en el suelo la sombra del punto (e, y, n), con el sol [sol] (tres pasadas, porque el suelo no es plano). */
    fun alSuelo(e: Float, y: Float, n: Float, sol: Sol): Offset {
        val c = sol.corre; var alto = y - SitioColonos.suelo(e, n); var qe = e; var qn = n
        repeat(3) { qe = e + c.x * alto; qn = n + c.y * alto; alto = (y - SitioColonos.suelo(qe, qn)).coerceAtLeast(0f) }
        return SitioColonos.p(qe, SitioColonos.suelo(qe, qn), qn)
    }

    /** Si [p] está dentro del polígono [q] (la cuenta de los cruces). */
    fun dentro(q: List<Offset>, p: Offset): Boolean {
        var dentro = false; var j = q.size - 1
        for (i in q.indices) {
            val a = q[i]; val b = q[j]
            if ((a.y > p.y) != (b.y > p.y) && p.x < (b.x - a.x) * (p.y - a.y) / (b.y - a.y) + a.x) dentro = !dentro
            j = i
        }
        return dentro
    }

    // ---------------------------------------------------------------- Las sombras de las nubes

    /** La sombra de una nube en el lienzo: una mancha tendida, más chica y aplastada cuanto más lejos. */
    class Mancha(val c: Offset, val rx: Float, val ry: Float, val semilla: Int)

    /**
     * Las sombras de las nubes de hoy a esta hora, que corren hacia el este (hacia la derecha y al fondo) **[Aproximación]**:
     * los días despejados, de tres a seis «como rebaños», chicas en el llano y grandes sobre el pueblo; con viento, más y más
     * deprisa; de 8:30 a 17:30 y con sol. Con el cielo cubierto o de noche, ninguna.
     */
    fun nubes(m: Momento, l: Luces): List<Mancha> {
        val h = m.hora.toFloat(); if (h < 8.5f || h > 17.5f || cuantaDeSol(l) < 0.3f) return emptyList()
        val cuantas = when (m.ficha.clima) { Clima.DESPEJADO -> 3; Clima.VIENTO -> 5; else -> return emptyList() }
        val az = m.azar("sombras de nubes"); if (az.entero(5) == 0) return emptyList()
        val corre = (h - 8.5f) * (if (m.ficha.clima == Clima.VIENTO) 30f else 17f)
        return (0 until cuantas + az.entero(3)).map { i ->
            val t = az.real()                                                    // de 0 (en el llano, lejos) a 1 (sobre la milpa)
            val y = H + 6f + 110f * t * t
            val x = ((az.entre(-60f, ANCHO) + corre * (0.35f + 0.65f * t)) % (ANCHO + 120f)) - 60f
            val rx = az.entre(26f, 44f) * (0.45f + 1.3f * t)
            Mancha(Offset(x, y), rx, rx * (0.12f + 0.3f * t), i)
        }
    }

    /** Cuánto está [q] en la sombra de una nube, de 0 a 1. */
    fun enNube(nubes: List<Mancha>, q: Offset): Float {
        var k = 0f
        for (s in nubes) { val dx = (q.x - s.c.x) / s.rx; val dy = (q.y - s.c.y) / s.ry; k = maxOf(k, (1.3f - 1.3f * (dx * dx + dy * dy)).coerceIn(0f, 1f)) }
        return k
    }

    // ---------------------------------------------------------------- Los dibujos

    /**
     * Las sombras arrojadas sobre el suelo del pueblo, en una sola capa: la del muro (larga por la mañana, hacia quien
     * mira), las de las casas, las trojes, el poste y la antena. Con la luna, cortas y azules.
     */
    fun DrawScope.sombrasLargas(v: VistaColonos) {
        if (v.r.fuerza <= 0.03f || v.encierro) return
        val c = lerp(v.r.color, Color(0xFF5C5AA6), 0.3f)
        val formas = buildList {
            v.manana?.let { addAll(it.caminos) }
            for (caja in PuebloColonos.cajas(v)) add(sombraDeCaja(caja, v.sol))
            add(sombraDePalo(SitioColonos.POSTE.x, SitioColonos.POSTE.z, SitioColonos.POSTE_ALTO, 0.12f, v.sol))
            add(sombraDePalo(SitioColonos.ANTENA.x, SitioColonos.ANTENA.z, SitioColonos.ANTENA_ALTO, 0.08f, v.sol))
        }
        drawIntoCanvas { tela ->
            tela.saveLayer(Rect(0f, 0f, ANCHO, ALTO), Paint().apply { blendMode = BlendMode.Multiply; alpha = (0.62f * v.r.fuerza / 0.72f + 0.1f).coerceIn(0f, 0.85f) })
            clipPath(PuebloColonos.sueloDentro()) { for (f in formas) { drawPath(f, c.copy(alpha = 0.45f), style = Stroke(1.4f)); drawPath(f, c) } }
            tela.restore()
        }
    }

    /** La sombra de una caja en el suelo: la envolvente de su pie y de sus esquinas de arriba empujadas por el sol; [margen], lo que vuela el alero. */
    fun sombraDeCaja(caja: Caja, sol: Sol, margen: Float = 0.2f): Path {
        val c = sol.corre; val w = caja.ancho / 2f + margen; val f = caja.fondo / 2f + margen
        val puntos = ArrayList<Offset>()
        for ((x, z) in listOf(-w to -f, w to -f, w to f, -w to f)) {
            val (e, n) = caja.en(x, z); val alto = caja.techo(z) + caja.pie
            puntos += Offset(e, n); puntos += Offset(e + c.x * alto, n + c.y * alto)
        }
        val g = caja.base - caja.pie
        return poligono(envolvente(puntos).map { SitioColonos.p(it.x, g, it.y) })
    }

    /** La sombra de un palo de [alto] metros en (e, n), de [grueso] metros. */
    fun sombraDePalo(e: Float, n: Float, alto: Float, grueso: Float, sol: Sol): Path {
        val c = sol.corre; val g = SitioColonos.suelo(e, n)
        val fin = Offset(e + c.x * alto, n + c.y * alto)
        val lado = Offset(-c.y, c.x).let { val d = it.getDistance().coerceAtLeast(0.01f); it / d * grueso }
        return poligono(listOf(Offset(e, n) + lado, fin + lado, fin - lado, Offset(e, n) - lado).map { SitioColonos.p(it.x, g, it.y) })
    }

    /**
     * La sombra de la tarde sobre todo lo pintado hasta ahora (el llano, el muro, las casas y la plaza): una capa que
     * multiplica, azul violeta y honda, con el borde blando. Lo cercano (la milpa, la esquina, las cosas de la puerta) la
     * recibe con su pincel ([VistaColonos.pincelEn]). Lo que queda al sol, con el sol bajo, se dora.
     */
    fun DrawScope.sombraQueSube(v: VistaColonos) {
        val s = v.tarde; if (s.cuanta <= 0.02f || s.sube <= 0f) return
        val c = lerp(v.r.color, Color(0xFF5A58A6), 0.35f)
        val zona = poligono((-10..390 step 6).map { x -> Offset(x.toFloat(), s.y(x.toFloat())) } + listOf(Offset(390f, ALTO + 10f), Offset(-10f, ALTO + 10f)))
        val tierra = tierra(v)
        drawIntoCanvas { tela ->
            tela.saveLayer(Rect(0f, 0f, ANCHO, ALTO), Paint().apply { blendMode = BlendMode.Multiply; alpha = (0.85f * s.cuanta).coerceIn(0f, 1f) })
            clipPath(tierra) {
                drawPath(zona, c)
                val linea = Path().apply { moveTo(-10f, s.y(-10f)); for (x in -4..390 step 6) lineTo(x.toFloat(), s.y(x.toFloat())) }
                for ((w, a) in listOf(8f to 0.18f, 4f to 0.3f)) drawPath(linea, c.copy(alpha = a), style = Stroke(w))
            }
            tela.restore()
        }
        // Lo que queda al sol se dora: la luz baja enciende lo pintado.
        val bajo = ((1.1f - v.l.solAltura) / 0.8f).coerceIn(0f, 1f)
        if (bajo > 0.05f) clipPath(tierra) { clipPath(zona, androidx.compose.ui.graphics.ClipOp.Difference) {
            drawRect(lerp(v.l.solColor, Color(0xFFFFB070), 0.5f).copy(alpha = 0.2f * bajo * s.cuanta), Offset(0f, 0f), Size(ANCHO, ALTO), blendMode = BlendMode.Plus)
        } }
    }

    /**
     * Las nubes del día sobre el llano, el muro y los techos: sus sombras (manchas blandas que corren con la hora), en una
     * capa; con nubes, rotos de sol que caminan por el llano.
     */
    fun DrawScope.nubesQuePasan(v: VistaColonos) {
        val lista = nubes(v.m, v.l)
        if (lista.isNotEmpty()) {
            val c = lerp(v.r.color, Color(0xFF6668AE), 0.18f)
            drawIntoCanvas { tela ->
                tela.saveLayer(Rect(0f, 0f, ANCHO, ALTO), Paint().apply { blendMode = BlendMode.Multiply; alpha = (0.6f * v.r.fuerza / 0.72f).coerceIn(0f, 1f) })
                clipPath(tierra(v)) { for (s in lista) manchaDeNube(s, v.m.azar("nube", s.semilla), c) }
                tela.restore()
            }
        }
        if (v.clima == Clima.NUBES && v.l.noche < 0.4f && v.m.hora in 9.0..17.0) {
            val az = v.m.azar("rotos de sol"); val corre = (v.m.hora.toFloat() - 9f) * 16f
            val calido = lerp(v.l.solColor, Color(0xFFFFF0D0), 0.4f)
            clipPath(Path().apply { addRect(Rect(0f, H, ANCHO, SitioColonos.pieDelMuro(ANCHO) + 4f)) }) {
                repeat(2 + az.entero(2)) {
                    val q = Offset(((az.entre(-40f, 380f) + corre) % 440f) - 30f, az.entre(H + 4f, H + 22f)); val w = az.entre(30f, 60f)
                    mancha(q, w, w * 0.12f, calido, 0.16f)
                }
            }
        }
    }

    private fun DrawScope.manchaDeNube(s: Mancha, az: Azar, c: Color) {
        // Blanda de verdad: sin filo (un filo duro en el suelo se lee como un charco o un hoyo).
        // Irregular: el cuerpo y tres lóbulos de distinto tamaño a los lados, como la nube que la echa.
        val lobulos = listOf(Triple(s.c, s.rx, s.ry), Triple(s.c + Offset(s.rx * az.entre(0.3f, 0.6f), -s.ry * az.entre(0.1f, 0.4f)), s.rx * az.entre(0.45f, 0.65f), s.ry * 0.75f),
            Triple(s.c + Offset(-s.rx * az.entre(0.35f, 0.6f), s.ry * az.entre(0f, 0.3f)), s.rx * az.entre(0.35f, 0.55f), s.ry * 0.7f),
            Triple(s.c + Offset(s.rx * az.entre(-0.2f, 0.3f), s.ry * az.entre(0.3f, 0.55f)), s.rx * az.entre(0.3f, 0.45f), s.ry * 0.6f))
        for ((centro, rx, ry) in lobulos) {
            withTransform({ scale(1f, ry / rx, centro) }) {
                drawCircle(Brush.radialGradient(0f to c, 0.3f to c, 0.7f to c.copy(alpha = 0.45f), 1f to c.copy(alpha = 0f), center = centro, radius = rx), rx, centro)
            }
        }
    }

    /** Una mancha blanda con su color (para la luz que se suma). */
    fun DrawScope.mancha(c: Offset, rx: Float, ry: Float, color: Color, alfa: Float, modo: BlendMode = BlendMode.Plus) {
        if (alfa <= 0.005f || rx <= 0.1f || ry <= 0.1f) return
        withTransform({ scale(1f, ry / rx, c) }) {
            drawCircle(Brush.radialGradient(listOf(color.copy(alpha = alfa.coerceIn(0f, 1f)), color.copy(alpha = (alfa * 0.35f).coerceIn(0f, 1f)), Color.Transparent), c, rx), rx, c, blendMode = modo)
        }
    }

    /**
     * La última luz: el sol rasante en el tanque y en la punta de la antena, que se quedan encendidos sobre el pueblo en
     * sombra (lo que [alumbrados] dice), y después el resplandor de la hora azul en la raya.
     */
    fun DrawScope.ultimaLuz(v: VistaColonos) {
        val s = v.tarde
        if (s.cuanta > 0.05f && s.sube > 0.55f) {
            val calido = lerp(v.l.solColor, Color(0xFFFFA060), 0.45f)
            val k = s.cuanta * ((s.sube - 0.55f) / 0.25f).coerceIn(0f, 1f)
            for ((alto, q) in dondeEsta(v.m)) if (q.y < s.y(q.x) && (alto == Alto.ANTENA || alto == Alto.TANQUE || alto == Alto.POSTE)) {
                mancha(q + Offset(0f, 3f), 7f, 5f, calido, 0.5f * k)
            }
        }
        val h = v.m.hora.toFloat()
        val azul = when { h < 20.2f || h > 22.4f -> 0f; h < 20.8f -> (h - 20.2f) / 0.6f; else -> (22.4f - h) / 1.6f } * ((0.7f - v.l.nublado) / 0.4f).coerceIn(0f, 1f)
        if (azul > 0.02f) {
            val c = lerp(v.l.bajo, Color(0xFFFF9E78), 0.35f)
            drawRect(Brush.verticalGradient(0f to Color.Transparent, 0.75f to c.copy(alpha = 0.12f * azul), 1f to c.copy(alpha = 0.2f * azul), startY = H - 40f, endY = H + 2f), Offset(0f, H - 40f), Size(ANCHO, 42f), blendMode = BlendMode.Plus)
        }
    }

    /** Cada bombilla: dónde cuelga (en el mundo) y dónde cae su charco. */
    fun dondeCuelga(b: HorasColonos.Bombilla): V3 = when (b) {
        HorasColonos.Bombilla.PLAZA -> V3(SitioColonos.POSTE.x + 0.9f, 3.5f, SitioColonos.POSTE.z - 0.5f)
        HorasColonos.Bombilla.PORTON -> SitioColonos.mundo(SitioColonos.MURO_E - 0.3f, SitioColonos.PORTON_N + SitioColonos.PORTON_ANCHO / 2f + 0.4f).let { V3(it.x, 2.7f, it.y) }
        HorasColonos.Bombilla.RADIO -> V3(PuebloColonos.RADIO.e - 1.6f, 2.3f, PuebloColonos.RADIO.n - 0.6f)
        HorasColonos.Bombilla.COMUN -> V3(PuebloColonos.COMUN.e - 1.2f, 2.6f, PuebloColonos.COMUN.n - 2.9f)
    }

    /**
     * Las bombillas, de noche: cada una con su halo en la lámina, su charco amarillo en la tierra y lo que alumbra; la
     * luz «que no llega lejos». Lo cercano (la esquina, las cosas de la puerta) no las recibe: están lejos.
     */
    fun DrawScope.bombillas(v: VistaColonos) {
        val n = v.noche; if (n < 0.15f) return
        for (b in v.bombillas) {
            val q = dondeCuelga(b); val g = SitioColonos.suelo(q.x, q.z); val k = SitioColonos.k(q.x, q.z)
            val foco = SitioColonos.p(q.x, g + q.y, q.z); val pie = SitioColonos.p(q.x, g, q.z)
            val charco = if (v.encierro) 0.5f else 1f
            // El charco y el halo, una mancha cada uno y no muy anchos: la luz que no llega lejos (y no pesa de noche).
            mancha(pie, 2.7f * k, 0.95f * k * (SitioColonos.OJO - g) / 3.5f, lerp(C.BOMBILLA, Color(0xFFFFE6B0), 0.3f), 0.5f * n * charco)
            mancha(foco, 2.0f * k, 2.0f * k, C.BOMBILLA, 0.42f * n)
            drawCircle(Color(0xFFFFF4D6), (0.09f * k).coerceIn(0.7f, 2.2f), foco)
            drawCircle(C.BOMBILLA.copy(alpha = 0.5f), (0.22f * k).coerceIn(1.4f, 4f), foco, blendMode = BlendMode.Plus)
        }
    }

    /**
     * La luz en el aire. Por la mañana, con el sol detrás del muro: los rayos que entran por el hueco del este (o entre
     * las tablas, por los huecos de lo quemado) y se ven en el humo de las cocinas y en el polvo, con sus motas, y el filo
     * encendido de lo que está a contraluz. Al caer la tarde, el aire dorado del llano.
     */
    fun DrawScope.luzEnElAire(v: VistaColonos) {
        val k = contraluz(v); if (k <= 0f) return
        val calido = lerp(v.l.solColor, Color(0xFFFFD49A), 0.4f)
        val sol = solEnElCielo(v.l) ?: Offset(ANCHO + 120f, H - 60f)
        val polvo = if (v.clima == Clima.POLVO || v.clima == Clima.VIENTO) 1.5f else 1f
        // Las casas del pueblo están delante del muro: tapan los rayos que salen de detrás de ellas.
        clipPath(casasDelPueblo(v), androidx.compose.ui.graphics.ClipOp.Difference) {
            for (rendija in MuroColonos.rendijas(v.m)) {
                val (arriba, abajo, ancho) = rendija
                val dir = (abajo - sol).let { it / it.getDistance().coerceAtLeast(1f) }
                val fin = abajo + dir * (60f + 40f * ancho)
                // El haz es la rendija entera barrida por el sol: una hoja de luz en el aire, ancha, que se abre y se apaga
                // lejos (la parte de abajo da antes en el suelo); no una raya, que se leía como un palo.
                val lado = Offset(-dir.y, dir.x) * ancho
                val lejosArriba = arriba + dir * (70f + 30f * ancho); val lejosAbajo = abajo + dir * (25f + 10f * ancho)
                val haz = poligono(arriba - lado * 0.5f, lejosArriba - lado * 1.6f, lejosAbajo + lado * 1.6f, abajo + lado * 0.5f)
                val fino = (14f / (14f + ancho)).coerceIn(0.6f, 1f)
                val inicio = lerpO(arriba, abajo, 0.5f); val final = lerpO(lejosArriba, lejosAbajo, 0.5f)
                drawPath(haz, Brush.linearGradient(listOf(calido.copy(alpha = (0.36f * k * polvo * fino).coerceAtMost(1f)), calido.copy(alpha = (0.14f * k * polvo * fino).coerceAtMost(1f)), calido.copy(alpha = 0f)), inicio, final), blendMode = BlendMode.Plus)
                val az = SitioColonos.fijo("motas", arriba.x.toInt())
                repeat(14) {
                    val t = az.real(); val q = arriba + (fin - arriba) * t + Offset(az.entre(-1f, 1f) * ancho * (0.5f + 2f * t), 0f)
                    drawCircle(calido.copy(alpha = (0.6f * k * az.real()).coerceIn(0f, 1f)), az.entre(0.25f, 0.55f), q, blendMode = BlendMode.Plus)
                }
            }
        }
        // El humo de las cocinas, encendido donde lo cruza el sol.
        for (q in PuebloColonos.chimeneas(v)) mancha(q + Offset(2f, -10f), 9f, 7f, calido, 0.16f * k * HorasColonos.humoDeCocinas(v.m))
    }

    /**
     * El filo de sol a contraluz en lo alto del muro: más fuerte cerca del sol y débil lejos de él. Se pinta con el muro
     * (antes que las casas), para que las casas que tiene delante lo tapen.
     */
    fun DrawScope.filoDelMuro(v: VistaColonos) {
        val k = contraluz(v); val filo = MuroColonos.cumbre(v.m); if (k <= 0f || filo.size < 2) return
        val calido = lerp(v.l.solColor, Color(0xFFFFD49A), 0.4f)
        val sol = solEnElCielo(v.l) ?: Offset(ANCHO + 120f, H - 60f)
        // A contraluz, la cara de dentro del muro se va a la sombra: una masa oscura y fría contra el cielo encendido.
        drawPath(MuroColonos.caras(v.m), lerp(Color.White, Color(0xFF4A4868), 0.62f * k), blendMode = BlendMode.Multiply)
        // Solo el canto de cada tramo (no los saltos de uno a otro: no es un contorno), más fino y dorado de lejos.
        for (i in 0 until filo.size - 1 step 2) {
            val a = filo[i]; val b = filo[i + 1]
            val cerca = (1f - abs((a.x + b.x) / 2f - sol.x) / 240f).coerceIn(0.2f, 1f)
            drawLine(calido.copy(alpha = (0.6f * k * cerca).coerceIn(0f, 1f)), a, b, 1.1f, blendMode = BlendMode.Plus)
            drawLine(calido.copy(alpha = (0.22f * k * cerca).coerceIn(0f, 1f)), a, b, 3.2f, blendMode = BlendMode.Plus)
        }
    }

    /** El cielo encendido detrás del muro por la mañana: el resplandor del sol bajo (aunque el disco quede fuera del cuadro). */
    fun DrawScope.alba(v: VistaColonos) {
        val k = contraluz(v); if (k <= 0f) return
        val sol = solEnElCielo(v.l) ?: Offset(ANCHO + 60f, H - 50f)
        val calido = lerp(v.l.solColor, Color(0xFFFFE2B0), 0.35f)
        mancha(sol, 210f, 110f, calido, 0.32f * k)
        mancha(sol, 90f, 60f, Color(0xFFFFF0D0), 0.3f * k)
        mancha(Offset(sol.x - 40f, H - 2f), 260f, 22f, calido, 0.22f * k)
    }

    /** Cuánto se ve el sol de la mañana a contraluz, detrás del muro (de 0 a 1): de 5:54 a 9:36, solo con sol. */
    private fun contraluz(v: VistaColonos): Float {
        val h = horaDelSol(v.l)
        val fuerza = v.r.fuerza / 0.72f * ((0.55f - v.l.nublado) / 0.25f).coerceIn(0f, 1f)
        if (v.sol.luna || v.encierro || fuerza < 0.1f || h < 5.9f || h > 9.6f) return 0f
        return fuerza * (if (h < 6.4f) (h - 5.9f) / 0.5f else if (h > 8.6f) (9.6f - h) else 1f).coerceIn(0f, 1f)
    }

    /** Las casas del pueblo en el lienzo (cada caja, con su alero), para que tapen lo que pasa detrás de ellas. */
    private fun casasDelPueblo(v: VistaColonos): Path = union(PuebloColonos.cajas(v).map { caja ->
        val w = caja.ancho / 2f + 0.25f; val f = caja.fondo / 2f + 0.25f
        poligono(envolvente(listOf(-w to -f, w to -f, w to f, -w to f).flatMap { (x, z) -> listOf(caja.p(x, -caja.pie, z), caja.p(x, caja.techo(z) + 0.15f, z)) }))
    })

    /** Lo que se mueve de la luz: el titilar de los faroles y la lumbre de la fogata (la fogata la pinta la plaza). */
    fun DrawScope.vivo(v: VistaColonos, reloj: Float) {
        if (v.noche < 0.3f) return
        for (b in v.bombillas) {
            val q = dondeCuelga(b); val g = SitioColonos.suelo(q.x, q.z); val foco = SitioColonos.p(q.x, g + q.y, q.z)
            val tiembla = 0.04f * sin(reloj * 9f + q.x)                         // el generador no es parejo
            mancha(foco, 6f, 6f, C.BOMBILLA, (0.12f + tiembla) * v.noche)
        }
    }
}
