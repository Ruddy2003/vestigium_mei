package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.MuroColonos.Tramo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.resplandor
import io.github.ruddy2003.vestigium.vidas.Azar
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * El incendio del 2 de agosto de 2029 [Diseño propio] (`revision_3_colonos.md`, punto 1): un muro de tablas que arde.
 * **Lenguas separadas**, de alturas y anchos muy distintos, tumbadas todas con el viento, que nacen de entre las tablas
 * (por las juntas, por encima del canto, por un hueco quemado) y se deshilachan arriba en jirones sueltos; entre ellas,
 * **las tablas negras a contraluz**, de alturas desiguales y alguna torcida. Corazón casi blanco abajo y dentro, naranja
 * en el cuerpo y rojo oscuro en las puntas. **El humo es la mitad del cuadro**: una columna ancha que se tuerce con el
 * viento, alumbrada por debajo y negra arriba. El fuego alumbra el pueblo (las caras que lo miran, con [Foco.alumbra];
 * el suelo de la plaza, con sombras largas que huyen de él) y el resto queda más oscuro que una noche cualquiera. De día,
 * poca llama, mucho humo y brasas.
 */
internal object IncendioColonos {
    /** Hacia dónde sopla el viento en el lienzo: a la izquierda, sobre el pueblo. Las lenguas y el humo se tumban con él. */
    private const val VIENTO = -1f
    private val CARBON = Color(0xFF16100D)

    /** Los tramos que arden hoy. */
    fun ardiendo(m: Momento): List<Tramo> = MuroColonos.TRAMOS.filter { MuroColonos.hecho(m, it) == MuroColonos.Hecho.ARDIENDO }

    /**
     * El fuego como luz: dónde está ([e], [n] en el mundo; [pie] y [arriba] en el lienzo) y hacia dónde queda desde la
     * plaza ([hacia], con algo de altura). [fuerza], de día poca y de noche toda.
     */
    class Foco(val e: Float, val n: Float, val pie: Offset, val arriba: Offset, val hacia: V3, val fuerza: Float) {
        private fun cae(punto: Offset): Float { val d = (punto - pie).getDistance() / 190f; return 1f / (1f + d * d) }

        /** Cuánto le llega a lo que está en [punto], sin mirar hacia dónde da su cara. */
        fun cerca(punto: Offset): Float = (0.32f * fuerza * cae(punto)).coerceIn(0f, 0.6f)

        /** Cuánto alumbra una cara con la normal [w] (en el mundo) que está en [punto]: más si mira al fuego. */
        fun alumbra(w: V3, punto: Offset): Float {
            val mira = (w.x * hacia.x + w.y * hacia.y + w.z * hacia.z).coerceAtLeast(0f)
            return (fuerza * (0.3f + 0.7f * mira) * cae(punto)).coerceIn(0f, 0.85f)
        }
    }

    /** El foco de hoy, o nada si no arde el muro. */
    fun foco(m: Momento, noche: Float): Foco? {
        val ts = ardiendo(m); if (ts.isEmpty()) return null
        val puntos = ts.map { MuroColonos.punto((it.s0 + it.s1) / 2f) }
        val e = puntos.map { it.first }.average().toFloat(); val n = puntos.map { it.second }.average().toFloat()
        val g = SitioColonos.suelo(e, n)
        val f = SitioColonos.FOGATA
        val dx = e - f.x; val dz = n - f.z; val largo = sqrt(dx * dx + dz * dz).coerceAtLeast(0.1f)
        val l = sqrt(1f + 0.35f * 0.35f)
        val hacia = V3(dx / largo / l, 0.35f / l, dz / largo / l)
        return Foco(e, n, SitioColonos.p(e, g, n), SitioColonos.p(e, g + 2.6f, n), hacia, 0.2f + 0.8f * noche.coerceIn(0f, 1f))
    }

    // ---------------------------------------------------------------- El tramo que arde

    /** Un tramo que arde: las tablas negras, el resplandor detrás de ellas, las grietas, las brasas y las lenguas. */
    fun DrawScope.fuego(v: VistaColonos, t: Tramo, alto: Float) {
        val az = SitioColonos.fijo("fuego", t.semilla)
        val mitad = (t.s0 + t.s1) / 2f
        val (e0, n0) = MuroColonos.punto(mitad); val k = SitioColonos.k(e0, n0)
        val noche = v.noche.coerceIn(0f, 1f); val viva = 0.6f + 0.4f * noche
        carbon(t, alto)
        val tablas = t.tipo == MuroColonos.Tipo.TABLAS
        if (tablas) contraluz(t, alto, viva)
        grietasYBrasas(t, alto, k, viva, az)
        resplandor(MuroColonos.p(mitad, alto + 0.5f), 2.2f * k, 0.38f * viva, Color(0xFFFF8A2A))
        // Las lenguas nacen detrás: de las tablas (que se pintan después y les tapan el pie) o del canto de la lámina.
        val escala = 0.3f + 0.7f * noche
        val lista = lenguas(t, alto, az).sortedByDescending { it.alto }
        clipPath(encima(t, if (tablas) alto - 0.45f else alto)) {
            for (l in lista) lengua(MuroColonos.p(l.s, l.raiz), l.ancho * k * (0.6f + 0.4f * noche), (l.alto * k * escala).coerceAtMost(72f), l.tumba, viva, az)
        }
        if (tablas) tablasNegras(t, alto, k, viva, az)
        val hueco = if (tablas && t.s1 - t.s0 > 1.2f) huecoQuemado(t, alto, k, viva, az) else null
        hueco?.let { lengua(it, 0.26f * k, 0.6f * k * escala, 0.4f, viva, az) }
    }

    /** Lo que queda por encima de la línea del tramo a [y] metros, en todo el ancho del lienzo. */
    private fun encima(t: Tramo, y: Float): Path {
        val a = MuroColonos.p(t.s0, y); val b = MuroColonos.p(t.s1, y)
        val m = (b.y - a.y) / (b.x - a.x).let { if (kotlin.math.abs(it) < 0.01f) 0.01f else it }
        fun en(x: Float) = Offset(x, a.y + m * (x - a.x))
        return poligono(en(-60f), en(440f), Offset(440f, -60f), Offset(-60f, -60f))
    }

    /** Las tablas que arden se ennegrecen: carbón arriba, donde nace el fuego, que se aclara hacia el pie. */
    private fun DrawScope.carbon(t: Tramo, alto: Float) {
        val mitad = (t.s0 + t.s1) / 2f
        val cara = poligono(MuroColonos.p(t.s0, 0f), MuroColonos.p(t.s1, 0f), MuroColonos.p(t.s1, alto), MuroColonos.p(t.s0, alto))
        val c = Color(0xFF231812)
        drawPath(cara, Brush.verticalGradient(0f to c.copy(alpha = 0.85f), 0.55f to c.copy(alpha = 0.6f), 1f to c.copy(alpha = 0.3f), startY = MuroColonos.p(mitad, alto).y, endY = MuroColonos.p(mitad, 0f).y))
    }

    /** Lo alto del tramo encendido por detrás: el fuego que se ve entre las puntas de las tablas quemadas. */
    private fun DrawScope.contraluz(t: Tramo, alto: Float, viva: Float) {
        val mitad = (t.s0 + t.s1) / 2f
        val banda = poligono(MuroColonos.p(t.s0, alto - 0.6f), MuroColonos.p(t.s1, alto - 0.6f), MuroColonos.p(t.s1, alto + 0.06f), MuroColonos.p(t.s0, alto + 0.06f))
        drawPath(banda, Brush.verticalGradient(0f to Color(0xFFFFD27A).copy(alpha = 0.95f * viva), 0.5f to Color(0xFFF07A26).copy(alpha = 0.85f * viva), 1f to Color(0xFF8A2A14).copy(alpha = 0f),
            startY = MuroColonos.p(mitad, alto + 0.06f).y, endY = MuroColonos.p(mitad, alto - 0.6f).y))
    }

    /** Las tablas negras a contraluz: de alturas desiguales (lo quemado las acorta), una torcida, con el filo encendido. */
    private fun DrawScope.tablasNegras(t: Tramo, alto: Float, k: Float, viva: Float, az: Azar) {
        val cuantas = ((t.s1 - t.s0) / 0.24f).toInt().coerceAtLeast(2)
        val torcida = az.entero(cuantas)
        val filo = Color(0xFFFFA040).copy(alpha = 0.6f * viva); val grueso = (0.022f * k).coerceIn(0.35f, 1.1f)
        for (i in 0 until cuantas) {
            val a = t.s0 + (t.s1 - t.s0) * i / cuantas; val b = t.s0 + (t.s1 - t.s0) * (i + 1) / cuantas - 0.03f
            val ladeo = if (i == torcida) 0.32f else 0f
            val izq = alto + az.entre(-0.55f, 0.12f); val der = izq + az.entre(-0.14f, 0.06f) - ladeo * 0.4f
            val q = listOf(MuroColonos.p(a, alto * 0.5f), MuroColonos.p(b, alto * 0.5f), MuroColonos.p(b + ladeo, der), MuroColonos.p(a + ladeo, izq))
            drawPath(poligono(q), Brush.verticalGradient(0f to CARBON, 0.6f to CARBON.copy(alpha = 0.9f), 1f to CARBON.copy(alpha = 0f), startY = minOf(q[2].y, q[3].y), endY = q[0].y))
            drawLine(filo, q[3], q[2], grueso, blendMode = BlendMode.Plus)
        }
    }

    /** Un hueco quemado en las tablas, encendido por dentro; de él sale una lengua chica. Devuelve su boca de arriba. */
    private fun DrawScope.huecoQuemado(t: Tramo, alto: Float, k: Float, viva: Float, az: Azar): Offset {
        val s = t.s0 + (t.s1 - t.s0) * az.entre(0.3f, 0.7f); val y = alto * az.entre(0.5f, 0.62f)
        val borde = (0 until 9).map { i ->
            val a = i / 9f * 2f * Math.PI.toFloat(); val r = az.entre(0.75f, 1.15f)
            MuroColonos.p(s + kotlin.math.cos(a) * 0.2f * r, y + sin(a) * 0.17f * r)
        }
        val c = MuroColonos.p(s, y)
        drawPath(poligono(borde), Brush.radialGradient(0f to Color(0xFFFFF0B8).copy(alpha = viva), 0.55f to Color(0xFFFF9A30).copy(alpha = viva), 1f to Color(0xFF9A2C14).copy(alpha = 0.9f * viva), center = c, radius = (0.22f * k).coerceAtLeast(1f)))
        return MuroColonos.p(s, y + 0.1f)
    }

    /** Las grietas encendidas en las tablas que arden, y las brasas caídas al pie (de día, lo que más se ve abajo). */
    private fun DrawScope.grietasYBrasas(t: Tramo, alto: Float, k: Float, viva: Float, az: Azar) {
        val cuantas = ((t.s1 - t.s0) / 0.3f).toInt().coerceAtLeast(2)
        for (i in 0 until cuantas) {
            val s = t.s0 + (t.s1 - t.s0) * (i + 0.5f) / cuantas
            drawLine(Color(0xFFFF7A2A).copy(alpha = az.entre(0.35f, 0.8f) * viva), MuroColonos.p(s, alto * az.entre(0.05f, 0.3f)), MuroColonos.p(s + az.entre(-0.06f, 0.06f), alto * az.entre(0.4f, 0.55f)), (0.03f * k).coerceIn(0.4f, 1.3f))
            val b = MuroColonos.p(s + az.entre(-0.1f, 0.1f), 0f, az.entre(0.1f, 0.7f)); val r = az.entre(0.03f, 0.09f) * k
            drawOval(CARBON.copy(alpha = 0.8f), Offset(b.x - r * 1.3f, b.y - r * 0.5f), Size(r * 2.6f, r))
            drawOval(Color(0xFFFF8A3A).copy(alpha = 0.9f), Offset(b.x - r, b.y - r * 0.4f), Size(r * 2f, r * 0.8f))
        }
    }

    // ---------------------------------------------------------------- Las lenguas

    /** Una lengua: dónde nace ([s], [raiz] en metros), lo ancha y alta que es y cuánto la tumba el viento. */
    private class Lengua(val s: Float, val raiz: Float, val ancho: Float, val alto: Float, val tumba: Float)

    /** Las lenguas de un tramo: una grande y varias chicas, de alturas muy distintas, que nacen en las juntas. */
    private fun lenguas(t: Tramo, alto: Float, az: Azar): List<Lengua> {
        val largo = t.s1 - t.s0; val cuantas = (2 + (largo / 0.9f).toInt()).coerceAtMost(6)
        val grande = az.entero(cuantas)
        return (0 until cuantas).map { i ->
            val s = t.s0 + largo * (i + az.entre(0.15f, 0.85f)) / cuantas
            val es = i == grande
            val h = if (es) az.entre(1.7f, 2.7f) else az.entre(0.3f, 1.25f) * (if (az.real() < 0.3f) 0.55f else 1f)
            val w = if (es) az.entre(0.55f, 0.85f) else az.entre(0.2f, 0.5f)
            Lengua(s, alto - az.entre(0.04f, 0.3f), w, h, az.entre(0.22f, 0.5f))
        }
    }

    /**
     * La forma de una llama: ancha abajo, con un talle, y la punta larga y tumbada. El lado de donde viene el viento,
     * cóncavo; el de atrás, con un bulto y otra lengüita a media altura (no un triángulo ni una vela).
     */
    private fun forma(raiz: Offset, ancho: Float, punta: Offset, az: Azar? = null): Path {
        val h = (raiz.y - punta.y).coerceAtLeast(1f); val dx = punta.x - raiz.x; val w = ancho / 2f
        // Cada lengua, distinta: los puntos corridos un poco y, a veces, la punta partida en dos (una horquilla).
        fun j(f: Float) = if (az == null) 0f else az.entre(-f, f)
        val horquilla = az != null && az.real() < 0.4f
        val puntos = buildList {
            add(raiz + Offset(w, 0f))                                                               // el pie, del lado de atrás
            add(raiz + Offset(w * (1.15f + j(0.25f)) + dx * 0.2f, -h * (0.25f + j(0.06f))))         // el bulto de atrás
            add(raiz + Offset(w * (0.55f + j(0.2f)) + dx * 0.42f, -h * (0.46f + j(0.05f))))         // el talle
            add(raiz + Offset(w * (0.8f + j(0.3f)) + dx * 0.55f, -h * (0.62f + j(0.05f))))          // la lengüita de atrás
            add(raiz + Offset(w * 0.2f + dx * 0.8f, -h * 0.82f))
            if (horquilla) {
                add(raiz + Offset(w * 0.45f + dx * 0.86f, -h * (0.97f + j(0.06f))))                   // la otra punta, más corta
                add(raiz + Offset(w * 0.05f + dx * 0.78f, -h * 0.8f))
            }
            add(punta)
            add(raiz + Offset(-w * (0.15f + j(0.15f)) + dx * 0.72f, -h * 0.72f))                     // el lado del viento, cóncavo
            add(raiz + Offset(-w * (0.62f + j(0.2f)) + dx * 0.3f, -h * (0.4f + j(0.05f))))
            add(raiz + Offset(-w * 0.95f, -h * 0.12f))
            add(raiz + Offset(-w, 0f))
        }
        return lisa(puntos)
    }

    /** Un camino cerrado y liso que pasa por todos los [puntos] (Catmull-Rom con cúbicas). */
    private fun lisa(puntos: List<Offset>): Path = Path().apply {
        val n = puntos.size
        moveTo(puntos[0].x, puntos[0].y)
        for (i in 0 until n) {
            val a = puntos[i]; val b = puntos[(i + 1) % n]; val antes = puntos[(i - 1 + n) % n]; val luego = puntos[(i + 2) % n]
            cubicTo(a.x + (b.x - antes.x) / 6f, a.y + (b.y - antes.y) / 6f, b.x - (luego.x - a.x) / 6f, b.y - (luego.y - a.y) / 6f, b.x, b.y)
        }
        close()
    }

    /** Una lengua con su corazón casi blanco abajo y dentro, y los jirones sueltos de arriba. */
    private fun DrawScope.lengua(raiz: Offset, ancho: Float, alto: Float, tumba: Float, viva: Float, az: Azar) {
        if (alto < 0.8f) return
        val punta = raiz + Offset(VIENTO * tumba * alto, -alto)
        drawPath(forma(raiz, ancho, punta, az), Brush.linearGradient(0f to Color(0xFFFFB84A).copy(alpha = 0.95f * viva), 0.35f to Color(0xFFF57A22).copy(alpha = 0.93f * viva),
            0.7f to Color(0xFFC8401A).copy(alpha = 0.88f * viva), 0.9f to Color(0xFF8A2214).copy(alpha = 0.75f * viva), 1f to Color(0xFF5A160E).copy(alpha = 0.4f * viva), start = raiz, end = punta))
        // El cuerpo amarillo, más bajo y corrido contra el viento; y el corazón casi blanco, abajo y dentro. Cada uno con su
        // propia forma y su inclinación: no son franjas iguales unas dentro de otras.
        val m = raiz + Offset(-VIENTO * ancho * 0.06f, 0f); val pm = m + Offset(VIENTO * tumba * alto * az.entre(0.45f, 0.65f), -alto * az.entre(0.55f, 0.72f))
        drawPath(forma(m, ancho * 0.66f, pm, az), Brush.linearGradient(0f to Color(0xFFFFE27A).copy(alpha = 0.9f * viva), 0.55f to Color(0xFFFFB038).copy(alpha = 0.6f * viva), 1f to Color(0xFFFF9A2A).copy(alpha = 0f), start = m, end = pm))
        val c = raiz + Offset(-VIENTO * ancho * 0.12f, 0f); val pc = c + Offset(VIENTO * tumba * alto * 0.3f, -alto * az.entre(0.3f, 0.42f))
        drawPath(forma(c, ancho * 0.42f, pc), Brush.linearGradient(0f to Color(0xFFFFFCEE).copy(alpha = 0.95f * viva), 0.6f to Color(0xFFFFEAA6).copy(alpha = 0.6f * viva), 1f to Color(0xFFFFD070).copy(alpha = 0f), start = c, end = pc))
        // Los jirones: llamitas sueltas sobre la punta, más tumbadas, que se apagan.
        val jirones = if (alto > 30f) 2 else if (alto > 9f) 1 else 0
        for (j in 1..jirones) {
            val sube = alto * az.entre(0.06f, 0.13f) * j
            val base = punta + Offset(VIENTO * tumba * sube * 1.4f, -sube)
            val hh = alto * az.entre(0.12f, 0.2f); val tip = base + Offset(VIENTO * tumba * hh * 1.2f, -hh)
            drawPath(forma(base, ancho * az.entre(0.14f, 0.24f), tip), Brush.linearGradient(0f to Color(0xFFF07A26).copy(alpha = 0.8f * viva), 1f to Color(0xFF8A2414).copy(alpha = 0f), start = base, end = tip))
        }
    }

    // ---------------------------------------------------------------- El humo, la luz en el pueblo y lo vivo

    /**
     * La columna de humo, una para todo el fuego: ancha, se tuerce con el viento sobre el pueblo y sale por arriba del
     * cuadro; alumbrada por debajo (naranja sucio) y negra arriba, tapa las estrellas. Se pinta con el muro, antes que el
     * pueblo: las casas quedan delante.
     */
    fun DrawScope.columnaDeHumo(v: VistaColonos) {
        val ts = ardiendo(v.m); if (ts.isEmpty()) return
        val noche = v.noche.coerceIn(0f, 1f)
        // Sale de todo lo que arde (de punta a punta de los tramos), no de un tubo: así no tiene tallo ni copa.
        val bordes = ts.flatMap { val a = MuroColonos.alto(v.m, it) + 1.2f; listOf(MuroColonos.p(it.s0, a), MuroColonos.p(it.s1, a)) }
        val izq = bordes.minBy { it.x }; val der = bordes.maxBy { it.x }
        val oscuro = lerp(lerp(Color(0xFF4A423C), v.l.alto, 0.1f), Color(0xFF120E0C), noche)
        val claro = lerp(lerp(Color(0xFF8A827A), v.l.alto, 0.3f), Color(0xFF2E2622), noche)
        val alumbrado = lerp(Color(0xFF6A5444), Color(0xFFA05A30), noche)
        val az = SitioColonos.fijo("columna de humo")
        val pasos = 16
        for (j in 0 until pasos) {
            val u = j / (pasos - 1f)
            val luz = (1f - u / (0.4f + 0.12f * noche)).coerceIn(0f, 1f)
            val a = (0.32f + 0.22f * noche) * minOf(1f, 0.35f + u * 4f)
            val r = 14f + 64f * u.pow(0.85f)
            // Bocanadas parejas a lo ancho (que se pisen: humo seguido, no bolas sueltas).
            val porPaso = (((der.x - izq.x) / (r * 0.8f)).toInt() + 2).coerceIn(2, 9)
            for (i in 0 until porPaso) {
                // Cada bocanada sale de un punto de la línea que arde y se va con el viento (más cuanto más sube).
                val b = PiezasColonos.lerpO(izq, der, ((i + az.entre(0.2f, 0.8f)) / porPaso))
                val y = b.y - (b.y + 70f) * u
                val x = b.x + VIENTO * 175f * u.pow(1.25f) + sin(u * 4.2f + b.x * 0.04f) * 18f * u
                bocanada(Offset(x + az.entre(-0.3f, 0.3f) * r, y + az.entre(-0.25f, 0.25f) * r), r * az.entre(0.55f, 0.85f), lerp(oscuro, alumbrado, luz * 0.85f), claro, a, luz, noche)
            }
        }
    }

    /**
     * Una bocanada del humo: el cuerpo blando, su lomo más claro arriba (lo que le da el cielo: separa una bocanada de la
     * otra) y, abajo, la panza alumbrada por el fuego.
     */
    private fun DrawScope.bocanada(c: Offset, r: Float, col: Color, claro: Color, a: Float, luz: Float, noche: Float) {
        drawCircle(Brush.radialGradient(0f to col.copy(alpha = a), 0.45f to col.copy(alpha = a * 0.7f), 0.75f to col.copy(alpha = a * 0.3f), 1f to col.copy(alpha = 0f), center = c, radius = r), r, c)
        val lomo = c + Offset(-VIENTO * r * 0.12f, -r * 0.3f); val rl = r * 0.55f
        drawCircle(Brush.radialGradient(0f to claro.copy(alpha = a * 0.3f), 1f to claro.copy(alpha = 0f), center = lomo, radius = rl), rl, lomo)
        if (luz > 0.05f) {
            val panza = c + Offset(0f, r * 0.4f); val rp = r * 0.7f
            drawCircle(Brush.radialGradient(0f to Color(0xFFE07A38).copy(alpha = 0.22f * luz * (0.25f + 0.75f * noche)), 0.5f to Color(0xFFE07A38).copy(alpha = 0.1f * luz * (0.25f + 0.75f * noche)), 1f to Color.Transparent, center = panza, radius = rp), rp, panza, blendMode = BlendMode.Plus)
        }
    }

    /**
     * El suelo de la plaza alumbrado por el fuego y las sombras largas que huyen de él (el poste, la antena, la mula y las
     * casas), con la luz a unos 2.8 m. Va con el suelo, antes que las casas.
     */
    fun DrawScope.sueloAlumbrado(v: VistaColonos) {
        val f = v.incendio ?: return
        clipPath(PuebloColonos.sueloDentro()) {
            with(LuzColonos) { mancha(f.pie + Offset(-30f, 6f), 200f, 64f, Color(0xFFFF8438), 0.45f * f.fuerza) }
            val formas = sombrasDelFuego(v, f); if (formas.isEmpty()) return@clipPath
            drawPath(union(formas), Color(0xFF3A2A3E), alpha = 0.6f * f.fuerza, blendMode = BlendMode.Multiply)
        }
    }

    /** Las sombras que echa el fuego en el suelo: lo que está entre él y quien mira, alargado lejos del fuego. */
    private fun sombrasDelFuego(v: VistaColonos, f: Foco): List<Path> = buildList {
        val poste = SitioColonos.POSTE; val antena = SitioColonos.ANTENA
        add(sombraDePalo(f, poste.x, poste.z, SitioColonos.POSTE_ALTO, 0.12f))
        add(sombraDePalo(f, antena.x, antena.z, SitioColonos.ANTENA_ALTO, 0.08f))
        if (EscenaColonos.mula(v.m)) add(sombraDeCuerpo(f, 9.5f, 4.0f, 1.0f, 0.3f, 1.4f))
        for (c in PuebloColonos.cajas(v)) {
            val w = c.ancho / 2f; val d = c.fondo / 2f
            val esquinas = listOf(-w to -d, w to -d, w to d, -w to d).map { (x, z) -> c.en(x, z) }
            val puntos = esquinas.flatMap { (e, n) -> listOf(Offset(e, n), alSuelo(f, e, n, c.alto + c.pie)) }
            add(poligono(envolvente(puntos).map { SitioColonos.s(it.x, it.y) }))
        }
    }

    /** Dónde cae en el suelo la sombra del punto (e, n) a [alto] metros, con la luz del fuego a 2.8 m (lejos, hasta 14 m). */
    private fun alSuelo(f: Foco, e: Float, n: Float, alto: Float): Offset {
        val dx = e - f.e; val dz = n - f.n; val d = sqrt(dx * dx + dz * dz).coerceAtLeast(0.1f)
        val largo = if (alto < 2.4f) (d * 2.8f / (2.8f - alto)).coerceAtMost(d + 14f) else d + 14f
        return Offset(f.e + dx / d * largo, f.n + dz / d * largo)
    }

    private fun sombraDePalo(f: Foco, e: Float, n: Float, alto: Float, grueso: Float): Path {
        val fin = alSuelo(f, e, n, alto); val dir = fin - Offset(e, n); val l = dir.getDistance().coerceAtLeast(0.01f)
        val lado = Offset(-dir.y, dir.x) / l * grueso
        return poligono(listOf(Offset(e, n) + lado, fin + lado * 3f, fin - lado * 3f, Offset(e, n) - lado).map { SitioColonos.s(it.x, it.y) })
    }

    private fun sombraDeCuerpo(f: Foco, e: Float, n: Float, largo: Float, ancho: Float, alto: Float): Path {
        val pie = listOf(Offset(e - largo, n - ancho), Offset(e + largo, n - ancho), Offset(e + largo, n + ancho), Offset(e - largo, n + ancho))
        val puntos = pie + pie.map { alSuelo(f, it.x, it.y, alto) }
        return poligono(envolvente(puntos).map { SitioColonos.s(it.x, it.y) })
    }

    /** El resto, más oscuro que una noche cualquiera: todo lo que queda lejos del fuego se hunde en un violeta hondo. */
    fun DrawScope.nocheDelIncendio(v: VistaColonos) {
        val f = v.incendio ?: return; val n = v.noche.coerceIn(0f, 1f); if (n < 0.15f) return
        val hondo = lerp(Color.White, Color(0xFF34304E), 0.55f * n)
        drawRect(Brush.radialGradient(0f to Color.White, 0.32f to Color.White, 1f to hondo, center = f.arriba, radius = 330f), blendMode = BlendMode.Multiply)
    }

    /** Las pavesas: pocas, de tamaños distintos, que suben con el humo y se apagan (lo vivo). */
    fun DrawScope.chispas(v: VistaColonos, reloj: Float) {
        for (t in ardiendo(v.m)) {
            val (e0, n0) = MuroColonos.punto((t.s0 + t.s1) / 2f); val k = SitioColonos.k(e0, n0)
            for (i in 0 until 3) {
                val f = ((reloj * (0.16f + 0.05f * (i % 3)) + i * 0.618f + t.semilla * 0.13f) % 1f + 1f) % 1f
                val s = t.s0 + (t.s1 - t.s0) * ((i * 0.37f + t.semilla * 0.11f) % 1f)
                val tam = 0.025f + 0.07f * ((i * 0.53f + t.semilla * 0.29f) % 1f)
                val q = MuroColonos.p(s, MuroColonos.alto(v.m, t) + 0.8f + 4.5f * f) + Offset(VIENTO * f.pow(1.3f) * 2.8f * k + sin(i * 2.1f + f * 6f) * 0.15f * k, 0f)
                drawCircle(Color(0xFFFFC870).copy(alpha = ((1f - f) * (0.25f + 0.65f * v.noche)).coerceIn(0f, 1f)), (tam * k).coerceIn(0.3f, 1.3f), q, blendMode = BlendMode.Plus)
            }
        }
    }
}
