package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Rayo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.cubicTo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.lineTo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.moveTo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.rayoFijo
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt

// =====================================================================
//  Psicodelia: atigrado naranja, como en una foto de los setenta, con las patas manchadas de tinta
// =====================================================================
//
// Sale del gato de pixel de la cara de ciudad del tema (`assets/gato/psicodelia_*`, `herramientas/gato/gato21.py`): el naranja
// (#CB7630) con las rayas de ladrillo (#7E3E1A), el claro de crema tostada (#E2C59E), los ojos de un verde de oliva (#A9A55C) y la
// nariz rosada (#C98478). **Sin gafas, sin cinta y sin nada puesto:** lo único que lleva son las patas manchadas de tinta, como las
// manos de David («en los nudillos le quedan las manchas de tinta de ayer: azul, negro, un poco de rojo»).
//
// - **Las rayas**: encima de las blandas del motor, cuñas que bajan del lomo y se afinan hacia el vientre; barras en las patas; y,
//   sentado, dos arcos en el muslo.
// - **Las patas**: un borrón de tinta azul negra en cada una, de orilla irregular, que sube por los dedos, con su gota de magenta o de
//   ultramar, las tintas de los carteles.
// - **La foto**: el filo de sol velado por el canto del lomo y la sombra de color café, no gris.
//
// **Las noches de tinta** (`noche_tinta`, de 20 a 4 h) el cuadro entero se imprime como un cartel, y el gato con él
// (`PelajePsicodeliaTinta.kt`). El pelaje es uno para todo el día, pero la escena le da su luz en cada dibujo: esas horas, el color de
// la luz es [TintaDelGatoPsicodelia], que lo deja en una silueta negra, y lo puesto, al reconocerla, imprime encima el gato entero. No lee nada del tema: solo lo que dice la escena.
//
// **De dónde sale la postura.** El motor le da a lo puesto unos pocos puntos del gato ([PuntosGato]): no dónde pisan las cuatro patas,
// ni hacia dónde va la cola. Pero las posturas del gato son una lista cerrada (las animaciones de `GatoEsqueleto.kt` y sus dos
// acciones), así que con esos puntos se reconoce cuál es ([PosturasPsicodelia]). **[Aproximación]**: el primero de los dos cuadros de «mira a
// quien lo toca» da los mismos puntos que el de estar quieto. Solo se nota en las noches de tinta: al tocarlo, en vez de quedarse mirando,
// mira, vuelve la cara y mira otra vez.
//
// Sus dos acciones están en `PelajePsicodeliaAcciones.kt`.

internal val NARANJA_PSICODELIA = Color(0xFFCB7630)
private val CLARO_PSICODELIA = Color(0xFFE2C59E)
private val RAYA_PSICODELIA = Color(0xFF7E3E1A)
private val OJOS_PSICODELIA = Color(0xFFA9A55C)
private val NARIZ_PSICODELIA = Color(0xFFC98478)
/** La sombra de la foto, el sol velado y la tinta de las patas (`TrazosCiudad`, copiados: el cuadro no lee nada de la app). */
private val CAFE_PSICODELIA = Color(0xFF4A3528)
private val SOL_PSICODELIA = Color(0xFFF6DDB4)
internal val TINTA_DE_PATAS_PSICODELIA = Color(0xFF262A3E)

internal fun unidadPsicodelia(v: Offset, siNo: Offset = Offset(1f, 0f)) = sqrt(v.x * v.x + v.y * v.y).let { if (it < 0.001f) siNo else v / it }

// ---------------------------------------------------------------- La luz

/**
 * La luz que le llega al gato en el rellano, donde pisa ([en]).
 *
 * - **De día** el rellano está a la sombra de esta casa: luz pareja del cielo y de la calle, que entra por la derecha, con su sombra
 *   blanda en las tablas. Solo a última hora entra el sol de calle abajo, y entonces le da de lado, con su sombra larga.
 * - **De noche** le da **la lámpara del porche**, cálida, desde arriba a la derecha, más cuanto más cerca; del otro lado queda el relleno
 *   frío del farol de la calle. Igual con niebla y con lluvia: la lámpara está a dos metros.
 * - **Las noches de tinta**, [TintaDelGatoPsicodelia]: sin luces ni sombras de gouache.
 */
internal fun luzDelGatoPsicodelia(m: Momento, en: Offset): LuzGato {
    val v = VistaPsicodelia(m); val l = v.l; val n = v.noche; val c = ColorPsicodelia
    if (v.tinta) return LuzGato(rayoFijo(0.35f, 60f, 0f, c.NEGRO, 0f), 1f, c.BERMELLON, TintaDelGatoPsicodelia)
    // Dónde está el gato, en metros: a media altura de su cuerpo, sobre las tablas del rellano.
    val z = (CamaraPsicodelia.F * (CamaraPsicodelia.OJO - CamaraPsicodelia.RELLANO) / (en.y - CamaraPsicodelia.H).coerceAtLeast(60f)).coerceIn(2f, 3.4f)
    val aqui = V3((en.x - CamaraPsicodelia.CX) * z / CamaraPsicodelia.F, CamaraPsicodelia.RELLANO + 0.25f, z); val d = VistaPsicodelia.PORCHE - aqui
    val lejos = sqrt(CamaraPsicodelia.porPunto(d, d)) / 2.3f; val lampara = n * 2f / (1f + lejos * lejos)
    val sol = if (v.sol.luna || v.sol.d < -0.45f) 0f else v.sol.fuerza
    val lat = if (n > 0.3f) (0.3f + 0.4f * d.x).coerceIn(0.35f, 1f) else 0.42f
    val sombra = lerp(c.SOMBRA, Color(0xFF6A5A78), n)
    val rayo = if (sol > 0.05f) v.r.let { r -> Rayo(r.dia, r.lat, r.cot, r.tan, r.ax, r.ay, r.fuerza, r.color, r.contraste * 0.9f) } else rayoFijo(lat, 58f, 0.42f + 0.14f * n, sombra, 0.62f)
    val brillo = lerp(lerp(SOL_PSICODELIA, l.solColor, 0.4f * sol), lerp(c.AMBAR, Color.White, 0.35f), (n * 1.3f).coerceAtMost(1f))
    // La sombra de día recoge el rebote cálido de la calle; de noche, a lo que da la luna se le suma la lámpara y un poco del farol.
    val rebote = 0.16f * (1f - n)
    return LuzGato(rayo, n, brillo) { q ->
        val base = l.tono(if (n > 0.05f) lerp(q, VistaPsicodelia.gris(q), 0.15f * n) else q); val a = lampara * 0.95f; val f = 0.1f * n
        fun suma(x: Float, propio: Float, tibio: Float, calido: Float, frio: Float) = topePsicodelia(x + (propio * tibio - x) * rebote + propio * (calido * a + frio * f))
        Color(suma(base.red, q.red, 1f, c.AMBAR.red, c.FAROL.red), suma(base.green, q.green, 0.95f, c.AMBAR.green, c.FAROL.green), suma(base.blue, q.blue, 0.84f, c.AMBAR.blue, c.FAROL.blue), q.alpha)
    }
}

/** La luz de la sala de baile ([SalaPsicodelia.luzDelGato]), que además dice de qué color son las manchas de la pared: la que él persigue por las tablas es una de ellas. */
internal class TonoDeSalaPsicodelia(val orilla: Color, val centro: Color, private val tono: (Color) -> Color) : (Color) -> Color { override fun invoke(c: Color): Color = tono(c) }

/** Lo que pasa de 0,72 se dobla, sin llegar a 1: así lo cálido no se quema. */
private fun topePsicodelia(x: Float): Float = if (x <= 0.72f) x.coerceAtLeast(0f) else 0.72f + 0.26f * (1f - exp(-(x - 0.72f) / 0.26f))

// ---------------------------------------------------------------- La postura y el cuerpo

/** Todas las posturas que el gato puede tener, para reconocer la suya por los puntos que da el motor. */
internal object PosturasPsicodelia {
    /** Las zancadas de `SimulacionGato`: el ánimo (normal, triste, alegre) por el cansancio. */
    private val MARCHAS = listOf(1f, 0.6f, 1.15f, 0.7f, 0.6f * 0.7f, 1.15f * 0.7f)
    val TODAS: List<Pose> by lazy {
        buildList {
            for (a in AnimGato.entries) for (k in 0 until a.cuadros) for (marcha in if (a == AnimGato.CAMINAR || a == AnimGato.CAMINAR_TRISTE) MARCHAS else listOf(1f)) add(Gatuno.poseDe(a, k, marcha))
            for (k in 0..7) { add(poseManchaPsicodelia(k)); add(poseCartelPsicodelia(k)) }
        }
    }

    private fun lejos(a: Offset, b: Offset) = abs(a.x - b.x) + abs(a.y - b.y)

    /** La postura de esos puntos, o null si no es ninguna de las suyas. */
    fun de(q: PuntosGato): Pose? {
        var mejor: Pose? = null; var nota = Float.MAX_VALUE
        for (p in TODAS) {
            if (lejos(p.cadera, q.cadera) > 0.02f || lejos(p.hombro, q.hombro) > 0.02f || lejos(p.cabeza, q.cabeza) > 0.02f || abs(p.giro - q.giro) > 0.01f) continue
            val k = CuerpoPsicodelia(p); val n = lejos(k.manoC.pie, q.manoC) + lejos(k.puntoCola(1f), q.puntaCola) + lejos(k.medio + Offset(0f, -k.rMedio), q.lomo)
            if (n < nota - 0.01f) { nota = n; mejor = p }
        }
        return mejor
    }
}

/**
 * El cuerpo del gato en la postura [p], con **las mismas cuentas del motor** (`GatoDibujo.kt`, que las guarda para sí): dónde nace, dobla y
 * pisa cada pata, por dónde va la cola y dónde cae cada cosa de la cabeza. Si el dibujo del motor cambia, cambia también aquí: lo vigila
 * `EscenaBanderitaYGatoPsicodeliaPrueba`, que compara las dos siluetas.
 */
internal class CuerpoPsicodelia(val p: Pose) {
    /** Una pata: de dónde nace, dónde dobla y dónde pisa. */
    class Pata(val raiz: Offset, val doblez: Offset, val pie: Offset, val trasera: Boolean)

    val giro = p.giro.coerceIn(-1f, 1f)
    private val angulo = (PI / 2 * (1f - giro)).toFloat()
    val s = sin(angulo).coerceIn(0f, 1f); val co = cos(angulo).coerceIn(-1f, 1f)
    val deFrente = giro > 0.75f; val deEspaldas = giro < -0.25f
    val medio = (p.cadera + p.hombro) / 2f + Offset(0f, -p.lomo - 0.2f)
    val rMedio = 3.9f + 0.3f * p.erizo
    val manoC = pata(p.hombro + Offset(1.2f * s - 2.1f * co, 0.6f), p.manoC, false); val manoL = pata(p.hombro + Offset(2.2f * s + 2.1f * co, 0.6f), p.manoL, false)
    val pieC = pata(p.cadera + Offset(-2.3f * co, 0f), p.pieC, true); val pieL = pata(p.cadera + Offset(1.2f * s + 2.3f * co, 0f), p.pieL, true)
    private val baseCola = p.cadera + Offset(-4f * s, -1.4f - 2.2f * abs(co))
    val cuelloA = p.hombro + Offset(0.8f * s, -1f); val cuelloB = p.cabeza + Offset(-1.8f * s, 2f)
    /** Tendido: de perfil o de tres cuartos y con el cuerpo más echado que de pie (no sentado). */
    val dir = unidadPsicodelia(p.hombro - p.cadera); val arriba = Offset(dir.y, -dir.x)
    val tendido = !deEspaldas && !deFrente && s > 0.3f && abs(dir.y) < 0.6f

    private fun pata(raiz: Offset, pie: Offset, trasera: Boolean): Pata {
        val a = if (trasera) Gatuno.MUSLO else Gatuno.BRAZO; val b = if (trasera) Gatuno.PIERNA else Gatuno.ANTEBRAZO
        val v = pie - raiz; val d = v.getDistance(); val tope = (a + b) * 1.25f; val f = if (d <= tope) pie else raiz + v / d * tope
        if ((f - raiz).getDistance() >= a + b - 0.05f) return Pata(raiz, raiz + (f - raiz) * (a / (a + b)), f, trasera)
        val atras = Gatuno.articulacion(raiz, f, a, b, false); val doblada = if (!trasera || atras.y <= -1.4f) atras else Gatuno.articulacion(raiz, f, a, b, true)
        val recta = (raiz + f) / 2f; val j = recta + (doblada - recta) * s
        return Pata(raiz, Offset(j.x, minOf(j.y, -1f)), f, trasera)
    }

    /** El punto a [t] (de 0, donde nace, a 1, donde pisa) de una pata, y su medio grueso ahí. */
    fun enPata(q: Pata, t: Float): Offset = if (q.trasera) (if (t < 0.6f) q.raiz + (q.doblez - q.raiz) * (t / 0.6f) else q.doblez + (q.pie - q.doblez) * ((t - 0.6f) / 0.4f))
        else { val c = q.doblez + (q.doblez - (q.raiz + q.pie) / 2f) * 0.45f; val u = 1f - t; q.raiz * (u * u) + c * (2f * u * t) + q.pie * (t * t) }
    fun gruesoPata(q: Pata, t: Float, cerca: Boolean): Float = if (q.trasera) { val arriba = Gatuno.R_GRUPA * (if (cerca) 0.98f else 0.94f) * (0.52f + 0.48f * s); if (t < 0.6f) arriba + (1.45f - arriba) * (t / 0.6f) else 1.45f - 0.4f * ((t - 0.6f) / 0.4f) }
        else { val a = if (cerca) 3.4f else 3.2f; val b = if (cerca) 2f else 1.9f; (a + (b - a) * sqrt(t)) / 2f }
    /** La zarpa: su óvalo. */
    fun zarpa(f: Offset, mas: Float = 0f) = Rect(f.x - 1.2f * s - 1.6f * abs(co) - mas, f.y - 2.1f - mas, f.x + 2.8f * s + 1.6f * abs(co) + mas, f.y + 0.2f + mas)

    fun radioCola(t: Float) = (1.55f - 0.5f * t) * (1f + 0.6f * p.erizo)
    fun puntoCola(t: Float) = Gatuno.cola(p, baseCola, Gatuno.COLA, t, maxOf(s, if (deEspaldas) 0.5f else 0.16f)).let { Offset(it.x, minOf(it.y, -radioCola(t))) }
    fun espinazo(t: Float): Offset = if (t < 0.5f) p.cadera + (medio - p.cadera) * (t * 2f) else medio + (p.hombro - medio) * ((t - 0.5f) * 2f)
    fun radioEn(t: Float) = if (t < 0.5f) Gatuno.R_GRUPA + (rMedio - Gatuno.R_GRUPA) * t * 2f else rMedio + (Gatuno.R_PECHO - rMedio) * (t - 0.5f) * 2f
    /** El punto a [t] del camino de la cadera (0) al hombro (1) y a [h] del lomo: 1 el lomo, 0 el medio, −1 el vientre. */
    fun en(t: Float, h: Float): Offset = espinazo(t) + arriba * (h * radioEn(t))
    /** El tronco por dentro, [menos] más chico: donde se puede pintar sin salirse del gato. */
    fun tronco(menos: Float = 0.3f): Path = Path().apply { for (i in 0..12) { val t = i / 12f; addOval(Rect(espinazo(t), radioEn(t) - menos)) } }

    // La cabeza: la misma bola del motor.
    private val r = Gatuno.R_CABEZA
    private val vuelta = (PI / 2 * (1f - p.caraVista.coerceIn(-1f, 1f))).toFloat()
    val cs = sin(vuelta).coerceIn(0f, 1f); val cc = cos(vuelta).coerceIn(-1f, 1f)
    private val ca = cos(p.morro * cs); private val sa = sin(p.morro * cs)
    /** Dónde se ve un punto de la cabeza: [x] hacia el lado, [y] hacia abajo y [z] hacia el hocico, en radios. */
    fun cara(x: Float, y: Float, z: Float): Offset { val px = (x * cc + z * cs) * r; val py = (y + p.morro * 0.3f * cc * z) * r; return Offset(p.cabeza.x + px * ca - py * sa, p.cabeza.y + px * sa + py * ca) }
    /** Qué tan de cara a quien mira queda: positivo, de este lado. */
    fun hondo(x: Float, z: Float) = z * cc - x * cs
    val seVeLaCara = cc > -0.25f

    /** La hoja de una oreja, y la de su rosa de dentro. [lado]: −1 la de este lado, 1 la del otro; [mas], lo que se agranda. */
    fun oreja(lado: Float, mas: Float = 0f): Pair<Path, Path> {
        val asoma = if (hondo(0.56f * lado, -0.08f) < -0.2f) Offset(0.52f * r * cs, 0.04f * r) else Offset.Zero
        val base = cara(0.5f * lado, -0.55f, -0.08f) + asoma; val d0 = cara(0.84f * lado, -1.7f, -0.12f) + asoma - base
        val a = -0.33f * (1f - p.orejas) * (cs - lado * cc); val d1 = Offset(d0.x * cos(a) - d0.y * sin(a), d0.x * sin(a) + d0.y * cos(a)); val u = unidadPsicodelia(d1)
        val d = d1 + u * (1.6f * mas); val n = unidadPsicodelia(Offset(-d.y, d.x)) * (r * 0.5f * (0.8f + 0.2f * abs(cc)) + mas)
        // Se traza en el sentido de los óvalos: así, en la silueta, se suma a la bola en vez de hacerle un hueco.
        fun hoja(b: Offset, d: Offset, n: Offset) = Path().apply { moveTo(b + n); cubicTo(b + n + d * 0.6f, b + d + n * 0.3f, b + d); cubicTo(b + d - n * 0.3f, b - n + d * 0.6f, b - n); close() }
        return hoja(base, d, n) to hoja(base + d * 0.14f, d * 0.68f, n * 0.58f)
    }
    val orejasCerca = listOf(-1f, 1f).filter { hondo(0.56f * it, -0.08f) > 0.25f }

    /** La cola, sola; y lo que queda por delante de las patas del otro lado: las de este, de la mitad para abajo, y la cola si pasa por delante. */
    fun cola(): Path = Path().apply { for (i in 0..22) addOval(Rect(puntoCola(i / 22f), radioCola(i / 22f))) }
    fun delante(): Path = (if (p.colaDelante) cola() else Path()).apply { for (q in if (deEspaldas) listOf(pieC) else listOf(manoC, pieC)) { for (i in 7..14) addOval(Rect(enPata(q, i / 14f), gruesoPata(q, i / 14f, true))); addOval(zarpa(q.pie)) } }

    /** El gato entero, en una sola forma: para que lo que queda en el suelo debajo de él no lo tape. */
    fun silueta(mas: Float = 0f): Path = Path().apply {
        for ((q, cerca) in listOf(manoC to true, manoL to false, pieC to true, pieL to false)) { for (i in 0..14) { val t = i / 14f; addOval(Rect(enPata(q, t), gruesoPata(q, t, cerca) + mas)) }; addOval(zarpa(q.pie, mas)) }
        for (i in 0..12) { val t = i / 12f; addOval(Rect(espinazo(t), radioEn(t) + mas)); addOval(Rect(cuelloA + (cuelloB - cuelloA) * t, 3.2f + mas)) }
        for (i in 0..22) addOval(Rect(puntoCola(i / 22f), radioCola(i / 22f) + mas))
        addOval(Rect(p.cabeza, r + mas)); for (lado in listOf(-1f, 1f)) { addOval(Rect(cara(0.62f * lado, 0.38f, 0.28f), 0.4f * r + mas)); addPath(oreja(lado, mas).first) }
        if (seVeLaCara) addOval(Rect(cara(0f, 0.38f, 0.66f), 0.36f * r + mas))
    }
}

/** Pinta [bloque] sin tapar la cabeza (salvo de espaldas, que la cabeza queda detrás del cuerpo). */
internal inline fun DrawScope.sinTaparCabezaPsicodelia(q: PuntosGato, crossinline bloque: DrawScope.() -> Unit) {
    if (q.giro < -0.25f) { bloque(); return }
    clipPath(Path().apply { addOval(Rect(q.cabeza, Gatuno.R_CABEZA + 0.2f)) }, ClipOp.Difference) { bloque() }
}

// ---------------------------------------------------------------- Lo puesto

/** Lo puesto: las noches de tinta, el gato impreso; las demás, las rayas, las patas manchadas y el filo de la foto. */
private val puestoPsicodelia: DrawScope.(PuntosGato, LuzGato) -> Unit = { q, luz ->
    PosturasPsicodelia.de(q)?.let { p ->
        val k = CuerpoPsicodelia(p)
        if (luz.tono === TintaDelGatoPsicodelia) with(GatoImpresoPsicodelia) { imprime(k) } else clipRect(-60f, -80f, 60f, 1.2f) {
            sinTaparCabezaPsicodelia(q) {
                rayasPsicodelia(k, luz); filoDeFotoPsicodelia(k, luz)
                // Las patas del otro lado quedan detrás de las de este; de espaldas, las manos no se ven; enroscado, la cola pasa por delante.
                clipPath(k.delante(), ClipOp.Difference) { if (!k.deEspaldas) pataManchadaPsicodelia(k, k.manoL, 3, luz); pataManchadaPsicodelia(k, k.pieL, if (k.deEspaldas) 1 else 2, luz) }
                clipPath(if (k.p.colaDelante) k.cola() else Path(), ClipOp.Difference) { pataManchadaPsicodelia(k, k.pieC, 0, luz); if (!k.deEspaldas) pataManchadaPsicodelia(k, k.manoC, 1, luz) }
            }
        }
    }
    Unit
}

/** Las cuñas del lomo, los arcos del muslo y las barras de las patas de este lado; y la pechera de crema. */
private fun DrawScope.rayasPsicodelia(k: CuerpoPsicodelia, luz: LuzGato) {
    val raya = luz.tono(RAYA_PSICODELIA).copy(alpha = 0.72f)
    clipPath(k.tronco()) {
        if (k.tendido) {
            for ((i, t) in listOf(0.14f, 0.38f, 0.62f, 0.86f).withIndex()) cunaPsicodelia(k, t, if (i % 2 == 0) -0.2f else -0.45f, 1.9f, raya)
            for (t in listOf(0.26f, 0.5f, 0.74f)) cunaPsicodelia(k, t, 0.36f, 1.1f, raya)
        } else if (k.deEspaldas) for (t in listOf(0.28f, 0.48f, 0.68f, 0.86f)) {
            val c = k.espinazo(t); val w = k.radioEn(t) * 0.9f
            drawPath(Path().apply { moveTo(c + Offset(-w, 1f)); cubicTo(c + Offset(-w * 0.5f, 0.1f), c + Offset(-0.3f, -0.4f), c + Offset(0f, -0.4f)); cubicTo(c + Offset(0.3f, -0.4f), c + Offset(w * 0.5f, 0.1f), c + Offset(w, 1f)) }, raya, style = Stroke(1f, cap = StrokeCap.Round))
        } else if (!k.deFrente) {
            // Sentado o echado: tres del lomo, cortas, y un arco en el muslo.
            for (t in listOf(0.42f, 0.64f, 0.86f)) cunaPsicodelia(k, t, 0.05f, 1.8f, raya)
            val c = k.p.cadera + Offset(0.8f, 0.8f); val arco = Path()
            for (i in 0..8) { val a = ((-168f + 13f * i) * PI / 180f).toFloat(); val o = c + Offset(cos(a), sin(a)) * 3.3f; if (i == 0) arco.moveTo(o) else arco.lineTo(o) }
            drawPath(arco, raya, style = Stroke(1.2f, cap = StrokeCap.Round))
        }
    }
    val pecho = pecheraPsicodelia(k); if (pecho != null) clipPath(k.tronco(0.1f)) { drawPath(pecho, lerp(luz.tono(CLARO_PSICODELIA), luz.brillo, 0.12f).copy(alpha = 0.92f)) }
    if (!k.deEspaldas) for ((pata, ts) in listOf(k.manoC to listOf(0.5f, 0.66f), k.pieC to listOf(0.5f, 0.68f))) for (t in ts) {
        val c = k.enPata(pata, t); val n = unidadPsicodelia(k.enPata(pata, t + 0.05f) - k.enPata(pata, t - 0.05f)).let { Offset(-it.y, it.x) }; val g = k.gruesoPata(pata, t, true) * 0.9f
        drawLine(raya, c - n * g, c + n * (g * 0.7f), 0.8f, StrokeCap.Round)
    }
}

/** La pechera: un óvalo en el pecho, por delante de la mano. De espaldas o echado no se ve. */
internal fun pecheraPsicodelia(k: CuerpoPsicodelia): Path? {
    if (k.deEspaldas || k.p.hombro.y > -6.5f) return null
    val c = k.p.hombro + (if (k.tendido) Offset(3.4f * k.s, 0.9f) else Offset(2.9f * k.s, 1.9f)); val rx = 1.7f + 1.2f * k.co.coerceAtLeast(0f); val ry = if (k.tendido) 3f else 4.4f
    return Path().apply { addOval(Rect(c.x - rx, c.y - ry, c.x + rx, c.y + ry)) }
}

/** Una raya: nace en el lomo con [ancho] y acaba en punta a la altura [hasta] (de 1 el lomo a −1 el vientre). */
internal fun formaDeCunaPsicodelia(k: CuerpoPsicodelia, t: Float, hasta: Float, ancho: Float): Path {
    val v = k.dir * (ancho / 2f); val a = k.en(t, 1.1f); val b = k.en(t - 0.05f, hasta); val m = k.en(t - 0.015f, (1.1f + hasta) / 2f)
    return Path().apply { moveTo(a + v); cubicTo(a + v * 0.9f - k.arriba, m + v * 0.6f, b); cubicTo(m - v * 0.5f, a - v * 0.9f - k.arriba, a - v); close() }
}
private fun DrawScope.cunaPsicodelia(k: CuerpoPsicodelia, t: Float, hasta: Float, ancho: Float, c: Color) = drawPath(formaDeCunaPsicodelia(k, t, hasta, ancho), c)

/** El canto del lomo: de día, el sol velado de la foto; de noche, el ámbar de la lámpara. Y la sombra de color café, abajo. */
private fun DrawScope.filoDeFotoPsicodelia(k: CuerpoPsicodelia, luz: LuzGato) {
    if (k.deEspaldas || k.deFrente) return
    /** Una luna que sigue el tronco, de la altura [h0] a la [h1], más gorda en medio. */
    fun luna(h0: Float, h1: Float) = Path().apply {
        for (i in 0..12) { val o = k.en(0.02f + 0.08f * i, h0); if (i == 0) moveTo(o) else lineTo(o) }
        for (i in 12 downTo 0) lineTo(k.en(0.02f + 0.08f * i, h0 + (h1 - h0) * sin(PI.toFloat() * (i + 0.5f) / 13f))); close()
    }
    clipPath(k.tronco(0f)) {
        val cafe = luz.tono(CAFE_PSICODELIA); drawPath(luna(-1.3f, -0.1f), cafe.copy(alpha = 0.16f * k.s)); if (k.tendido) drawPath(luna(-1.3f, -0.45f), cafe.copy(alpha = 0.18f * k.s))
        drawPath(luna(1.12f, if (k.tendido) 0.74f else 0.84f), lerp(SOL_PSICODELIA, luz.brillo, 0.6f).copy(alpha = (0.5f + 0.25f * luz.noche) * k.s))
    }
}

/** La orilla del borrón de cada pata: cuánto sube la tinta, de atrás adelante. */
private val BORRON_PSICODELIA = listOf(listOf(0.2f, 1.3f, 0.7f, 2f, 0.9f, 0.4f), listOf(0.5f, 0.1f, 1.7f, 0.8f, 1.5f, 0.2f))

/**
 * Una pata manchada: el borrón de tinta que cubre los dedos y sube, desigual, por la pata, con unas salpicaduras encima. [i]: cuál es
 * (0 y 2, las de atrás; 1 y 3, las manos). La de atrás de este lado va en magenta y la mano, en ultramar, las tintas de los carteles, ya secas y
 * oscuras; las del otro lado, en la azul negra. Siempre las mismas.
 */
private fun DrawScope.pataManchadaPsicodelia(k: CuerpoPsicodelia, q: CuerpoPsicodelia.Pata, i: Int, luz: LuzGato) {
    val z = k.zarpa(q.pie); val cerca = i < 2; val b = BORRON_PSICODELIA[i % 2]; val w = z.width
    val tinta = luz.tono(if (!cerca) TINTA_DE_PATAS_PSICODELIA else lerp(if (i == 0) ColorPsicodelia.MAGENTA else ColorPsicodelia.ULTRAMAR, TINTA_DE_PATAS_PSICODELIA, if (i == 0) 0.34f else 0.36f))
    val honda = luz.tono(TINTA_DE_PATAS_PSICODELIA)
    clipPath(Path().apply { addOval(z); for (t in listOf(0.66f, 0.72f, 0.79f, 0.86f, 0.93f, 1f)) { val c = k.enPata(q, t); addOval(Rect(c, k.gruesoPata(q, t, cerca).coerceAtMost((z.bottom - c.y).coerceAtLeast(0.1f)))) } }) {
        fun x(j: Float) = z.left + w * j / (b.size - 1)
        fun y(j: Int) = z.bottom - 1.5f - 1.15f * b[j]
        drawPath(Path().apply {
            moveTo(z.left - 0.5f, z.bottom + 1f); lineTo(z.left - 0.5f, y(0)); lineTo(x(0f), y(0))
            for (j in 1 until b.size) cubicTo(x(j - 0.55f), y(j - 1), x(j - 0.45f), y(j), x(j.toFloat()), y(j))
            lineTo(z.right + 0.5f, y(b.size - 1)); lineTo(z.right + 0.5f, z.bottom + 1f); close()
        }, tinta)
        // Donde la tinta es más gruesa, junto al suelo; y los dedos, que la rompen.
        if (cerca) { drawRect(honda.copy(alpha = 0.55f), Offset(z.left - 0.5f, z.bottom - 0.6f), Size(w + 1f, 1.7f)); for (d in listOf(0.5f, 0.74f)) drawLine(honda.copy(alpha = 0.6f), Offset(z.left + w * d, z.bottom - 1.1f), Offset(z.left + w * d + 0.12f, z.bottom), 0.3f, StrokeCap.Round) }
    }
    if (cerca) for ((t, dx, r) in listOf(Triple(0.6f, 0.35f, 0.42f), Triple(0.52f, -0.4f, 0.3f), Triple(0.42f, 0.2f, 0.24f))) drawCircle(tinta, r, k.enPata(q, t) + Offset(dx, 0f))
}

/** El gato de Psicodelia. Sus dos acciones están en `PelajePsicodeliaAcciones.kt`. */
internal val PELAJE_PSICODELIA = Pelaje(
    manto = NARANJA_PSICODELIA, claro = CLARO_PSICODELIA, marca = RAYA_PSICODELIA, dibujo = DibujoPelaje.ATIGRADO, ojos = OJOS_PSICODELIA, nariz = NARIZ_PSICODELIA, accesorio = puestoPsicodelia,
    especiales = listOf(
        EspecialGato("persigue una mancha de luz líquida por las tablas", false, 8, ::poseManchaPsicodelia, manchaDeLuzPsicodelia),
        EspecialGato("se sienta sobre el cartel recién impreso y deja sus huellas de tinta", true, 8, ::poseCartelPsicodelia, cartelConHuellasPsicodelia),
    ),
)
