package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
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
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mult
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.resplandor
import io.github.ruddy2003.vestigium.vidas.Azar
import kotlin.math.sin

/**
 * Magdala: seis casas de tamaños distintos, escalonadas en la cuesta de la falda del Arbel al agua, en tres grupos con aire
 * entre ellos. Cada una, un volumen: el zócalo de hiladas de basalto y el enlucido de barro claro encima (crema, ocre o rosa
 * pálido), con la cara del sol, la de la sombra y la sombra que arroja; el techo plano con su pretil y el canto de las
 * cañas; las puertas y las ventanas, huecos en sombra con su jamba. La torre, junto al agua, es el hito: más alta y de otra
 * forma y otro color (caliza gris, con su zarpa y su cornisa), clara contra las lomas, sin luz arriba (no es faro ni
 * atalaya); de noche, una silueta con una lámpara en su puerta, abajo. Una higuera, dos tamariscos, un hilo de humo. De
 * noche la cal toma la luna y el pueblo se lee como de día. Las lámparas se encienden una a una ([EscenaArcontes.lamparas]).
 */
internal object PuebloArcontes {
    /** Lo que tiene una casa además de sus huecos. */
    enum class Cosa { NADA, ESCALERA, TOLDO, ESTERA }

    /**
     * Una casa: el pie de la esquina de delante a la izquierda, el ancho de la cara de delante, el alto (en unidades del
     * lienzo, a escala de pintor), el fondo de la cara del lado (en fuga, hacia el nordeste), su enlucido y su cosa.
     */
    class Casa(val x: Float, val y: Float, val ancho: Float, val alto: Float, val fondo: Float, val enlucido: Color, val cosa: Cosa)

    private const val SUBE = 0.36f                                                // la fuga de las caras del lado
    private const val CAE = 0.05f                                                 // la cara de delante sube un poco hacia la derecha

    /** Arriba, al pie del monte; en medio, más abajo y más cerca; y las dos de la orilla del norte, pasada la torre. */
    val CASAS = listOf(
        Casa(163f, 113f, 16f, 13f, 8f, ColorArcontes.ENLUCIDO_CREMA, Cosa.ESCALERA),
        Casa(184f, 118f, 12f, 10f, 6f, ColorArcontes.ENLUCIDO_OCRE, Cosa.TOLDO),
        Casa(172f, 131.5f, 20f, 12f, 9f, ColorArcontes.ENLUCIDO_ROSA, Cosa.ESTERA),
        Casa(206f, 129f, 12f, 10f, 6f, ColorArcontes.ENLUCIDO_CREMA, Cosa.NADA),
        Casa(252f, 126.6f, 12f, 8.5f, 6f, ColorArcontes.ENLUCIDO_OCRE, Cosa.NADA),
        Casa(267f, 124.3f, 9f, 6.5f, 5f, ColorArcontes.ENLUCIDO_CREMA, Cosa.NADA),
    )

    /** La torre: pie de su esquina de delante, ancho, alto y fondo (más del doble de alta que cualquier casa). */
    val TORRE = Casa(226.5f, 132f, 12f, 30f, 7f, ColorArcontes.PIEDRA_TORRE, Cosa.NADA)

    /** Lo que está a la orilla del agua y se copia en ella. */
    private val EN_EL_AGUA = listOf(TORRE, CASAS[4], CASAS[5])

    /** Los árboles: (pie, alto, si es higuera). */
    private val ARBOLES = listOf(Triple(Offset(205f, 120f), 14f, false), Triple(Offset(248.5f, 127.8f), 16f, false), Triple(Offset(203f, 132.2f), 10f, true))

    private fun esquinas(c: Casa): List<Offset> {
        val a = Offset(c.x, c.y); val b = Offset(c.x + c.ancho, c.y - c.ancho * CAE); val d = Offset(b.x + c.fondo, b.y - c.fondo * SUBE)
        return listOf(a, b, d)
    }

    /** El punto de la cara de delante a [s] de su ancho y [z] de alto; y el de la cara del lado, a [t] de su fondo. */
    private fun enFrente(c: Casa, s: Float, z: Float): Offset { val (a, b, _) = esquinas(c); return Offset(a.x + (b.x - a.x) * s, a.y + (b.y - a.y) * s - z) }
    private fun enLado(c: Casa, t: Float, z: Float): Offset { val (_, b, d) = esquinas(c); return Offset(b.x + (d.x - b.x) * t, b.y + (d.y - b.y) * t - z) }

    private fun anchoPuerta(c: Casa) = if (c === TORRE) 3f else 2.6f
    private fun altoPuerta(c: Casa) = minOf(c.alto * 0.46f, 5.4f)
    private fun sPuerta(c: Casa) = if (c === TORRE) 0.36f else 0.22f

    /** Dónde arde la lámpara de la puerta, la de la ventana de delante y la de la ventana del lado. */
    private fun puerta(c: Casa): Offset = enFrente(c, sPuerta(c) + anchoPuerta(c) / c.ancho / 2f, altoPuerta(c) * 0.5f)
    private fun ventana(c: Casa): Offset = enFrente(c, 0.72f, c.alto * 0.64f)
    private fun ventanaLado(c: Casa): Offset = enLado(c, 0.5f, c.alto * 0.64f)

    /** Las lámparas, en el orden en que se encienden: la primera, la de la puerta de la torre. */
    val LAMPARAS: List<Offset> = listOf(
        puerta(TORRE), puerta(CASAS[2]), ventana(CASAS[2]), puerta(CASAS[3]), ventana(CASAS[3]),
        puerta(CASAS[0]), ventana(CASAS[0]), ventanaLado(CASAS[0]), ventana(CASAS[1]), ventanaLado(CASAS[1]), ventanaLado(CASAS[2]),
        puerta(CASAS[4]), ventana(CASAS[4]), puerta(CASAS[5]), ventanaLado(CASAS[4]),
    )

    /** Lo que se ve de la torre (la cara de delante y la del lado), para que lo alto siga al sol. */
    fun caraDeLaTorre(): List<Offset> {
        val (a, b, d) = esquinas(TORRE); val up = Offset(0f, -TORRE.alto)
        return listOf(a, b, d, d + up, b + up, a + up)
    }

    fun DrawScope.pueblo(v: VistaArcontes) {
        playaNorte(v)
        with(BarcasArcontes) { velaLejana(v); deFuera(v) }
        // De atrás adelante: las casas, la torre y los árboles, cada uno con su sombra en el suelo antes que él.
        val cosas = ArrayList<Pair<Float, DrawScope.() -> Unit>>()
        for (c in CASAS) cosas += c.y to dibujo { sombraEnElSuelo(v, c); casa(v, c) }
        cosas += TORRE.y to dibujo { sombraEnElSuelo(v, TORRE); torre(v) }
        for ((pie, alto, higuera) in ARBOLES) cosas += pie.y to dibujo { arbol(v, pie, alto, higuera) }
        for ((_, d) in cosas.sortedBy { it.first }) d()
        humos(v)
    }

    private fun dibujo(f: DrawScope.() -> Unit): DrawScope.() -> Unit = f

    /** La playa del norte, una franja de arena gris de la torre hacia la otra orilla, con su borde mojado. */
    private fun DrawScope.playaNorte(v: VistaArcontes) {
        val o = SitioArcontes.ORILLA.filter { it.x >= 238f && it.y < 135f }
        val forma = cerrado(o + listOf(Offset(330f, 119.8f), Offset(300f, 119.4f), Offset(240f, 120.5f)))
        drawPath(forma, v.p.arriba(ColorArcontes.ARENA, 0.7f))
        drawPath(suave(o), v.p.sombra(ColorArcontes.ARENA, 0.6f).a(0.7f), style = Stroke(0.6f))
    }

    /** Los colores de las caras de un volumen de color [c]: la de delante, la del lado (la que mira al nordeste) y la de arriba. */
    private class Caras(val delante: Color, val lado: Color, val techo: Color)

    private fun caras(v: VistaArcontes, p: Pincel, c: Color, lejos: Float): Caras {
        // A mediodía el sol va a la espalda de quien mira: la cara de delante, al sol; la del lado, de refilón.
        val detras = (v.mediodia * 1.6f).coerceIn(0f, 1f)
        var delante = lerp(p.frente(c, lejos), p.luz(c, lejos), 0.85f * detras)
        var lado = lerp(p.lado(c, lejos), p.sombra(c, lejos), 0.5f * detras)
        var techo = p.arriba(lerp(c, ColorArcontes.SAL, 0.2f), lejos)
        // De noche, la cal toma la luz de la luna (o la de las estrellas): las casas se leen claras contra el monte oscuro.
        val luna = v.noche * (0.32f + 0.45f * v.frio)
        if (luna > 0.01f) {
            val claro = lerp(Color(0xFFA2A8C6), mult(c, Color(0xFFB4BAD8)), 0.35f); val oscuro = lerp(Color(0xFF5E6180), mult(c, Color(0xFF6A6E90)), 0.35f)
            val derecha = p.solALaDerecha
            delante = lerp(delante, if (derecha) lerp(claro, oscuro, 0.45f) else claro, luna)
            lado = lerp(lado, if (derecha) claro else oscuro, luna)
            techo = lerp(techo, lerp(claro, Color(0xFFC4CAE4), 0.3f), luna)
        }
        return Caras(delante, lado, techo)
    }

    /** Una casa: el enlucido, el zócalo de basalto, el techo con su pretil, los huecos y su cosa. */
    private fun DrawScope.casa(v: VistaArcontes, c: Casa) {
        val (a, b, d) = esquinas(c); val e = a + (d - b)
        val up = Offset(0f, -c.alto)
        val p = v.pincel(c.x + c.ancho / 2f, c.y); val lejos = 0.14f
        val cal = caras(v, p, c.enlucido, lejos); val piedra = caras(v, p, ColorArcontes.BASALTO, lejos)
        drawPath(cerrado(listOf(a, b, b + up, a + up)), cal.delante)
        drawPath(cerrado(listOf(b, d, d + up, b + up)), cal.lado)
        // El zócalo: tres hiladas de basalto, con su junta clara.
        val z = Offset(0f, -minOf(c.alto * 0.3f, 3.6f))
        drawPath(cerrado(listOf(a, b, b + z, a + z)), piedra.delante)
        drawPath(cerrado(listOf(b, d, d + z, b + z)), piedra.lado)
        for (k in 1..2) { val h = z * (k / 3f); drawLine(lerp(piedra.delante, cal.delante, 0.25f), a + h, b + h, 0.35f); drawLine(lerp(piedra.lado, cal.lado, 0.25f), b + h, d + h, 0.35f) }
        // El techo plano, hundido tras su pretil; el canto de las cañas asoma bajo el borde.
        val pretil = Offset(0f, -1.1f)
        drawPath(cerrado(listOf(a + up, b + up, d + up, e + up)), cal.techo)
        drawPath(cerrado(listOf(a + up, b + up, b + up + pretil, a + up + pretil)), cal.delante)
        drawPath(cerrado(listOf(b + up, d + up, d + up + pretil, b + up + pretil)), cal.lado)
        drawLine(lerp(cal.techo, Color.White, 0.15f), a + up + pretil, b + up + pretil, 0.5f)
        drawLine(cal.techo, b + up + pretil, d + up + pretil, 0.5f)
        val canas = p.sombra(lerp(ColorArcontes.CEDRO, ColorArcontes.BREA, 0.35f), lejos)
        drawLine(canas.a(0.85f), a + up + Offset(0f, 0.9f), b + up + Offset(0f, 0.9f), 0.7f)
        drawLine(canas.a(0.7f), b + up + Offset(0f, 0.9f), d + up + Offset(0f, 0.9f), 0.6f)
        sombraDeOtras(v, c)
        // Los huecos: la puerta y una ventana delante, otra en el lado; en sombra, con su jamba al sol.
        val sp = sPuerta(c); val wp = anchoPuerta(c) / c.ancho
        hueco(v, p, c, cal, enFrente(c, sp, 0f), enFrente(c, sp + wp, 0f), altoPuerta(c), delante = true)
        hueco(v, p, c, cal, enFrente(c, 0.72f - 0.9f / c.ancho, c.alto * 0.56f), enFrente(c, 0.72f + 0.9f / c.ancho, c.alto * 0.56f), 1.9f, delante = true)
        hueco(v, p, c, cal, enLado(c, 0.5f - 0.7f / c.fondo, c.alto * 0.56f), enLado(c, 0.5f + 0.7f / c.fondo, c.alto * 0.56f), 1.9f, delante = false)
        cosa(v, c, p, cal, lejos)
        if (EscenaArcontes.sucot(v.m) && c.cosa != Cosa.ESCALERA) cabanaDeAzotea(v, c, p, a + up, b - a, c.alto)
        if (v.noche > 0.4f) drawLine(ColorArcontes.LUNA.a(0.3f * v.frio), a + up + pretil, b + up + pretil, 0.5f)
    }

    /**
     * La sombra que le echan a una casa las de delante (y la torre): el volumen de cada una corrido en la dirección del sol,
     * recortado a las caras de esta; la de delante, que se pinta después, tapa lo suyo y deja ver solo la sombra.
     */
    private fun DrawScope.sombraDeOtras(v: VistaArcontes, c: Casa) {
        val r = v.r; if (r.dia < 0.3f) return
        val f = r.fuerza * (1f - v.sombra.en(c.x + c.ancho / 2f, c.y)); if (f < 0.04f) return
        val (a, b, d) = esquinas(c); val up = Offset(0f, -c.alto)
        val color = lerp(r.color, ColorArcontes.BREA, 0.35f).a(0.45f * f)
        // A mediodía el rayo casi no se tumba: la sombra entre casas, al menos de media altura, para que se lea.
        val largo = kotlin.math.sqrt(r.ax * r.ax + r.ay * r.ay); val estira = if (largo < 0.5f && largo > 0.01f) 0.5f / largo else 1f
        for (o in CASAS + listOf(TORRE)) {
            if (o === c || o.y <= c.y || o.y - c.y > 22f) continue
            val (oa, ob, od) = esquinas(o); val oe = oa + (od - ob); val arriba = Offset(0f, -o.alto); val tumba = Offset(r.ax * o.alto * estira, r.ay * o.alto * estira)
            val base = listOf(oa, ob, od, oe, oa + arriba, ob + arriba, od + arriba, oe + arriba)
            val forma = cerrado(envolvente(base + base.map { it + tumba }))
            for (cara in listOf(cerrado(listOf(a, b, b + up, a + up)), cerrado(listOf(b, d, d + up, b + up)))) clipPath(cara) { drawPath(forma, color) }
        }
    }

    /** Un hueco (puerta o ventana) de [de] a [a] en el pie y [alto] de alto: hondo en sombra, la jamba del lado del sol y el dintel. */
    private fun DrawScope.hueco(v: VistaArcontes, p: Pincel, c: Casa, cal: Caras, de: Offset, a: Offset, alto: Float, delante: Boolean) {
        val up = Offset(0f, -alto)
        val hondo = lerp(p.sombra(lerp(c.enlucido, ColorArcontes.BREA, 0.72f), 0.1f), ColorArcontes.BREA, 0.25f)
        drawPath(cerrado(listOf(de, a, a + up, de + up)), hondo)
        // La jamba: el canto del muro que mira al sol, una tira clara en el borde del hueco.
        val jamba = lerp(if (delante) cal.lado else cal.delante, Color.White, 0.1f)
        val (q0, q1) = if (p.solALaDerecha) a to a + up else de to de + up
        drawLine(jamba, q0, q1, 0.55f)
        drawLine(lerp(hondo, cal.delante, 0.3f), de + up + Offset(-0.3f, -0.35f), a + up + Offset(0.3f, -0.35f), 0.6f)            // el dintel
        if (v.noche > 0.4f) drawLine(ColorArcontes.LUNA.a(0.15f * v.frio), de + Offset(0f, -0.2f), a + Offset(0f, -0.2f), 0.4f)
    }

    /** La escalera de fuera, el toldo de añil en el techo o la estera colgada del pretil. */
    private fun DrawScope.cosa(v: VistaArcontes, c: Casa, p: Pincel, cal: Caras, lejos: Float) {
        when (c.cosa) {
            Cosa.NADA -> Unit
            Cosa.ESCALERA -> {
                // Un tramo de obra pegado a la fachada, del suelo al pretil: la masa de abajo, los peldaños al sol y su sombra en el muro.
                val pie = enFrente(c, 0.5f, 0f); val fin = enFrente(c, 0.97f, 0f); val cima = enFrente(c, 0.97f, c.alto - 0.2f)
                drawPath(cerrado(listOf(pie + Offset(-1.2f, 0.2f), pie, cima + Offset(-1.6f, 1.3f), cima)), lerp(cal.delante, Color.Black, 0.28f))   // su sombra
                drawPath(cerrado(listOf(pie, fin, cima)), lerp(cal.delante, cal.techo, 0.25f))
                drawLine(cal.techo, pie, cima, 0.8f)
                for (k in 1..5) { val q = Offset(pie.x + (cima.x - pie.x) * k / 6f, pie.y + (cima.y - pie.y) * k / 6f); drawLine(lerp(cal.delante, Color.Black, 0.2f), q, q + Offset(0.9f, 0f), 0.35f) }
            }
            Cosa.TOLDO -> {
                val (a, b, d) = esquinas(c); val sobre = Offset(0f, -c.alto - 3.4f); val f = Offset(c.fondo * 0.25f, -c.fondo * 0.25f * SUBE)
                val t0 = a + (b - a) * 0.12f + f + sobre; val t1 = a + (b - a) * 0.7f + f + sobre; val fondo = (d - b) * 0.6f
                for (q in listOf(t0, t1)) drawLine(p.sombra(ColorArcontes.CEDRO, lejos), q, q + Offset(0f, 3.4f), 0.5f)
                drawPath(cerrado(listOf(t0 + Offset(0f, 3.4f), t1 + Offset(0f, 3.4f), t1 + fondo + Offset(0f, 3.4f), t0 + fondo + Offset(0f, 3.4f))), p.sombra(c.enlucido, lejos).a(0.6f))
                drawPath(cerrado(listOf(t0, t1, t1 + fondo, t0 + fondo)), p.arriba(ColorArcontes.ANIL, lejos))
                drawPath(cerrado(listOf(t0, t1, t1 + Offset(0f, 1.1f), t0 + Offset(0f, 1.1f))), p.frente(ColorArcontes.ANIL, lejos))
            }
            Cosa.ESTERA -> {
                val top = enFrente(c, 0.58f, c.alto + 1.1f); val w = c.ancho * 0.26f; val h = 4.2f
                val q = listOf(top, top + Offset(w, -w * CAE), top + Offset(w, h - w * CAE), top + Offset(0f, h))
                drawPath(cerrado(q.map { it + Offset(-0.8f, 0.8f) }), lerp(cal.delante, Color.Black, 0.25f))
                drawPath(cerrado(q), p.frente(ColorArcontes.CANA, lejos))
                for (k in 1..4) { val x = top.x + w * k / 5f; drawLine(p.sombra(ColorArcontes.CANA, lejos).a(0.5f), Offset(x, top.y - w * CAE * k / 5f), Offset(x, top.y + h - w * CAE * k / 5f), 0.3f) }
            }
        }
    }

    /**
     * La cabaña de Sucot en la azotea, hecha para leerse pequeña: cuatro palos (los de atrás más cortos y en sombra), dentro
     * la sombra, y encima el techo de ramas, una tabla verde con su canto oscuro, que vuela un poco y deja asomar ramitas;
     * de noche, la lámpara dentro alumbra el techo por debajo.
     */
    private fun DrawScope.cabanaDeAzotea(v: VistaArcontes, c: Casa, p: Pincel, esquina: Offset, ab: Offset, altoCasa: Float) {
        val lejos = 0.32f; val fondo = Offset(c.fondo, -c.fondo * SUBE)
        fun q(s: Float, t: Float) = esquina + ab * s + fondo * t
        val h = (altoCasa * 0.5f).coerceIn(3.4f, 6f); val up = Offset(0f, -h)
        val palo = lerp(ColorArcontes.CEDRO, ColorArcontes.BREA, 0.35f); val rama = lerp(ColorArcontes.OLIVO, ColorArcontes.CEBADA, 0.35f)
        val noche = maxOf(v.noche, EscenaArcontes.oscuridad(v.m)); val encendida = noche >= 0.4f
        val fi = q(0.12f, 0.2f); val fd = q(0.62f, 0.2f); val ai = q(0.12f, 0.85f); val ad = q(0.62f, 0.85f)
        val dentro = cerrado(listOf(fi, fd, fd + up, ai + up, ai))
        drawPath(dentro, if (encendida) lerp(p.sombra(rama, lejos), ColorArcontes.LLAMA, 0.5f * noche) else p.sombra(lerp(rama, ColorArcontes.BREA, 0.3f), lejos).a(0.75f))
        for (q0 in listOf(ai, ad)) drawLine(p.sombra(palo, lejos), q0, q0 + up, 0.5f)
        if (encendida) { resplandor(Offset((fi.x + fd.x) / 2f, fi.y - h * 0.45f), 5f, 0.7f * noche, ColorArcontes.LLAMA); drawCircle(lerp(ColorArcontes.LLAMA, Color.White, 0.5f).a(noche), 0.4f, Offset((fi.x + fd.x) / 2f, fi.y - h * 0.4f)) }
        for (q0 in listOf(fi, fd)) drawLine(p.lado(palo, lejos, alReves = true), q0, q0 + up + Offset(0f, -0.4f), 0.6f)
        val vuela = 0.9f
        val t0 = fi + up + Offset(-vuela, 0.3f); val t1 = fd + up + Offset(vuela, 0.3f); val t2 = ad + up + Offset(vuela, 0f); val t3 = ai + up + Offset(-vuela, 0f)
        drawPath(cerrado(listOf(t0, t1, t1 + Offset(0f, 0.9f), t0 + Offset(0f, 0.9f))), if (encendida) lerp(p.sombra(rama, lejos), ColorArcontes.LLAMA, 0.55f * noche) else p.sombra(rama, lejos))
        drawPath(cerrado(listOf(t0, t1, t2, t3)), p.arriba(rama, lejos))
        val az = Azar((c.x * 10f).toLong())
        repeat(9) {
            val s = az.entre(0f, 1f); val base = Offset(t0.x + (t1.x - t0.x) * s, t0.y + (t1.y - t0.y) * s) + Offset(0f, az.entre(-1f, 0.6f))
            drawLine(p.medio(rama, lejos), base, base + Offset(az.entre(-1f, 1f), az.entre(-1.4f, -0.5f)), 0.45f, StrokeCap.Round)
        }
        for (k in 0..2) { val g = Offset(t0.x + (t1.x - t0.x) * (0.2f + 0.3f * k), t0.y + (t1.y - t0.y) * (0.2f + 0.3f * k) + 1.4f); drawCircle(lerp(ColorArcontes.VELA_ROJA, ColorArcontes.LLAMA, 0.2f).a(0.9f), 0.45f, g) }   // las granadas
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
        val fondo = Offset(w * 0.18f, -h * 0.12f)
        val dentro = cerrado(listOf(pie + Offset(-0.48f * w, 0f), pie + Offset(-0.48f * w, -h * 0.82f), pie + Offset(0.48f * w, -h * 0.82f), pie + Offset(0.48f * w, 0f)))
        drawPath(dentro, (if (encendida) lerp(p.sombra(ColorArcontes.CEBADA, lejos), ColorArcontes.LLAMA, 0.35f * noche) else p.sombra(rama, lejos)).a(0.85f))
        clipPath(dentro) {
            var x = -0.48f * w
            while (x < 0.48f * w) { drawLine(p.medio(ColorArcontes.CEBADA, lejos).a(0.35f), pie + fondo + Offset(x, 0f), pie + fondo + Offset(x, -h), 0.25f * escala); x += 0.55f * escala }
            if (!encendida) for (k in 0..6) {
                val x0 = -0.55f * w + k * w * 0.18f
                drawLine(p.luz(ColorArcontes.CEBADA, lejos).a(0.42f), pie + Offset(x0, 0f), pie + Offset(x0 + w * 0.2f, -h * 0.82f), 0.5f * escala)
            }
        }
        if (encendida) {
            resplandor(pie + Offset(0f, -h * 0.4f), 5.5f * escala, 0.8f * noche, ColorArcontes.LLAMA)
            mancha(pie + Offset(0f, 0.6f), w * 0.8f, h * 0.14f, ColorArcontes.LLAMA, 0.45f * noche)
            drawCircle(lerp(ColorArcontes.LLAMA, Color.White, 0.5f).a(noche), 0.32f * escala, pie + Offset(0.1f * w, -h * 0.35f))
        } else {
            val suelo = cerrado(listOf(pie + Offset(-0.5f * w, 0.1f), pie + Offset(0.5f * w, 0.1f), pie + Offset(0.62f * w, h * 0.22f), pie + Offset(-0.38f * w, h * 0.22f)))
            clipPath(suelo) { for (k in 0..8) drawLine(p.sombra(ColorArcontes.BARRO, lejos).a(0.45f * v.r.fuerza + 0.1f), pie + Offset(-0.6f * w + k * w * 0.16f, 0f), pie + Offset(-0.5f * w + k * w * 0.16f, h * 0.25f), 0.45f * escala) }
        }
        for (dx in listOf(-0.46f, 0.46f)) drawLine(p.lado(ColorArcontes.CEDRO, lejos), pie + Offset(dx * w, 0.1f), pie + Offset(dx * w, -h * 0.84f), 0.4f * escala)
        val techo = pie + Offset(0f, -h * 0.86f)
        val bajo = if (encendida) lerp(p.sombra(rama, lejos), ColorArcontes.LLAMA, 0.6f * noche) else p.sombra(rama, lejos)
        val medio = if (encendida) lerp(p.medio(rama, lejos), ColorArcontes.LLAMA, 0.3f * noche) else p.medio(rama, lejos)
        for (k in -3..3) mancha(techo + fondo * 0.6f + Offset(k * w * 0.15f, -h * 0.06f), w * 0.13f, h * 0.14f, p.arriba(rama, lejos), 0.95f)
        for (k in -4..4) mancha(techo + Offset(k * w * 0.13f, sin(k * 1.3f) * 0.25f * escala), w * 0.11f, h * 0.13f, medio, 0.97f)
        for (k in -3..3) mancha(techo + Offset(k * w * 0.15f + 0.2f * escala, h * 0.08f), w * 0.09f, h * 0.06f, bajo, 0.8f)
        for (k in -3..3) {
            val q = techo + Offset(k * w * 0.16f + 0.4f * sin(k * 2.1f) * escala, h * 0.06f)
            drawLine(medio, q, q + Offset(0.1f * escala, h * (0.12f + 0.08f * (k and 1))), 0.3f * escala, StrokeCap.Round)
            if (k % 2 != 0) drawCircle(lerp(ColorArcontes.VELA_ROJA, ColorArcontes.LLAMA, 0.3f).a(0.9f), 0.32f * escala, q + Offset(0.1f * escala, h * 0.2f))
        }
        for (k in -3..3) drawCircle(if (encendida) ColorArcontes.LLAMA.a(0.5f * noche) else p.luz(rama, lejos).a(0.7f), 0.3f * escala, techo + Offset(k * w * 0.14f + 0.3f, -h * 0.12f + 0.2f * sin(k * 1.7f)))
    }

    /**
     * La torre: un prisma alto de caliza gris (otra piedra y otra forma que las casas), con su zarpa abajo, que sale un poco,
     * y la cornisa arriba; las saeteras y la puerta, abajo, en sombra.
     */
    private fun DrawScope.torre(v: VistaArcontes) {
        val c = TORRE; val (a, b, d) = esquinas(c)
        val up = Offset(0f, -c.alto)
        val p = v.pincel(c.x + 4f, c.y); val lejos = 0.12f
        val piedra = caras(v, p, c.enlucido, lejos)
        drawPath(cerrado(listOf(a, b, b + up, a + up)), piedra.delante)
        drawPath(cerrado(listOf(b, d, d + up, b + up)), piedra.lado)
        // La zarpa: las hiladas de abajo salen un poco y tienen su arista de luz.
        val zarpa = Offset(0f, -4.2f); val sale = Offset(-0.8f, 0.2f); val saleLado = Offset(0.8f, -0.3f)
        drawPath(cerrado(listOf(a + sale, b + Offset(0.3f, 0.2f), b + Offset(0.3f, 0.2f) + zarpa, a + sale + zarpa)), lerp(piedra.delante, Color.Black, 0.08f))
        drawPath(cerrado(listOf(b + Offset(0.3f, 0.2f), d + saleLado, d + saleLado + zarpa, b + Offset(0.3f, 0.2f) + zarpa)), lerp(piedra.lado, Color.Black, 0.08f))
        drawLine(piedra.techo, a + sale + zarpa, b + Offset(0.3f, 0.2f) + zarpa, 0.6f)
        // Unas hiladas, apenas (la piedra se lee como piedra, no como rayado).
        for (k in 1..5) { val h = Offset(0f, -4.2f - k * (c.alto - 7f) / 6f); drawLine(lerp(piedra.delante, Color.Black, 0.1f).a(0.5f), a + h, b + h, 0.3f); drawLine(lerp(piedra.lado, Color.Black, 0.1f).a(0.5f), b + h, d + h, 0.3f) }
        // La cornisa: una banda que vuela, clara por arriba, con su sombra debajo.
        val cor = Offset(0f, -1.6f); val vuela = Offset(-0.9f, 0f); val vuelaLado = Offset(0.9f, -0.3f)
        drawPath(cerrado(listOf(a + up + Offset(0f, 1.2f), b + up + Offset(0f, 1.2f), d + up + Offset(0f, 1.2f), d + up + Offset(0f, 2.2f), a + up + Offset(0f, 2.2f))), lerp(piedra.lado, Color.Black, 0.3f))
        drawPath(cerrado(listOf(a + up + vuela, b + up + Offset(0.4f, 0f), b + up + Offset(0.4f, 0f) + cor, a + up + vuela + cor)), piedra.delante)
        drawPath(cerrado(listOf(b + up + Offset(0.4f, 0f), d + up + vuelaLado, d + up + vuelaLado + cor, b + up + Offset(0.4f, 0f) + cor)), piedra.lado)
        drawPath(cerrado(listOf(a + up + vuela + cor, b + up + Offset(0.4f, 0f) + cor, d + up + vuelaLado + cor, a + up + vuela + cor + (d - b))), piedra.techo)
        // Las saeteras y la puerta.
        val hondo = lerp(p.sombra(lerp(c.enlucido, ColorArcontes.BREA, 0.75f), 0.1f), ColorArcontes.BREA, 0.3f)
        drawPath(cerrado(listOf(enFrente(c, 0.5f, 19f), enFrente(c, 0.58f, 19f), enFrente(c, 0.58f, 23.5f), enFrente(c, 0.5f, 23.5f))), hondo)
        drawPath(cerrado(listOf(enLado(c, 0.45f, 15f), enLado(c, 0.58f, 15f), enLado(c, 0.58f, 19f), enLado(c, 0.45f, 19f))), hondo)
        val sp = sPuerta(c); val wp = anchoPuerta(c) / c.ancho
        hueco(v, p, c, piedra, enFrente(c, sp, 0f), enFrente(c, sp + wp, 0f), altoPuerta(c), delante = true)
        if (v.noche > 0.4f) drawLine(ColorArcontes.LUNA.a(0.3f * v.frio), a + up + vuela + cor, b + up + Offset(0.4f, 0f) + cor, 0.6f)
    }

    /** La sombra de una casa (o de la torre) en el suelo, del lado contrario al sol; va antes que ella, que la tapa donde la pisa. */
    private fun DrawScope.sombraEnElSuelo(v: VistaArcontes, c: Casa) {
        val r = v.r; val (a, b, d) = esquinas(c); val e = a + (d - b)
        val s = 1f - v.sombra.en(c.x + c.ancho / 2f, c.y)
        val f = r.fuerza * s; if (f < 0.04f || r.dia < 0.3f) return
        val tumba = Offset(r.ax * c.alto, r.ay * c.alto)
        val forma = envolvente(listOf(a, b, d, e, a + tumba, b + tumba, d + tumba, e + tumba))
        drawPath(cerrado(forma), lerp(r.color, ColorArcontes.BREA, 0.35f).a(0.5f * f))
    }

    /** El contorno convexo de unos puntos. */
    private fun envolvente(ps: List<Offset>): List<Offset> {
        val q = ps.sortedWith(compareBy({ it.x }, { it.y }))
        fun giro(o: Offset, a: Offset, b: Offset) = (a.x - o.x) * (b.y - o.y) - (a.y - o.y) * (b.x - o.x)
        val abajo = ArrayList<Offset>(); val arriba = ArrayList<Offset>()
        for (p in q) { while (abajo.size >= 2 && giro(abajo[abajo.size - 2], abajo.last(), p) <= 0f) abajo.removeAt(abajo.size - 1); abajo += p }
        for (p in q.reversed()) { while (arriba.size >= 2 && giro(arriba[arriba.size - 2], arriba.last(), p) <= 0f) arriba.removeAt(arriba.size - 1); arriba += p }
        return abajo.dropLast(1) + arriba.dropLast(1)
    }

    /**
     * Un árbol: la higuera, ancha y baja, de hoja grande y verde oscuro; o el tamarisco, alto y plumoso, verde gris. Su copa
     * es una masa con su lado de luz y su lado de sombra; el tronco, claro en la higuera.
     */
    private fun DrawScope.arbol(v: VistaArcontes, pie: Offset, alto: Float, higuera: Boolean) {
        val p = v.pincel(pie.x, pie.y); val lejos = 0.16f
        val propio = if (higuera) ColorArcontes.HIGUERA else ColorArcontes.TAMARISCO
        val lado = if (p.solALaDerecha) 1f else -1f
        val luna = v.noche * 0.3f * v.frio
        val sombra = p.sombra(propio, lejos); val medio = lerp(p.medio(propio, lejos), Color(0xFF55607A), luna); val luz = lerp(p.luz(propio, lejos), Color(0xFF7C86A2), luna)
        val tronco = if (higuera) lerp(ColorArcontes.PLOMO, ColorArcontes.SAL, 0.35f) else ColorArcontes.CEDRO
        val copa = if (higuera) listOf(Offset(-4.5f, -0.62f) to 4.4f, Offset(1.2f, -0.78f) to 5f, Offset(5.4f, -0.6f) to 4f, Offset(0f, -0.5f) to 4.6f)
            else listOf(Offset(0f, -0.62f) to 4.4f, Offset(-1.6f, -0.82f) to 3.4f, Offset(1.4f, -0.4f) to 3.6f, Offset(0.4f, -0.95f) to 2.4f)
        // La higuera, baja y ancha, echa en el suelo una sombra corta y redonda, del lado contrario al sol.
        if (higuera && v.r.dia > 0.2f) drawOval(lerp(sombra, ColorArcontes.BREA, 0.45f).a(0.4f * v.r.dia), Offset(pie.x - 8.5f - lado * 2f, pie.y - 1.6f), androidx.compose.ui.geometry.Size(17f, 3.4f))
        drawLine(p.lado(tronco, lejos, alReves = true), pie, pie + Offset(if (higuera) -0.6f else 0.4f, -alto * 0.5f), if (higuera) 1.3f else 0.9f, StrokeCap.Round)
        val alarga = if (higuera) 0.8f else 1.5f
        for ((o, rad) in copa) { val q = pie + Offset(o.x, o.y * alto); drawOval(sombra, Offset(q.x - rad, q.y - rad * alarga), androidx.compose.ui.geometry.Size(rad * 2f, rad * 2f * alarga)) }
        for ((o, rad) in copa) { val q = pie + Offset(o.x + lado * rad * 0.25f, o.y * alto - rad * 0.3f); drawOval(medio, Offset(q.x - rad * 0.75f, q.y - rad * 0.7f * alarga), androidx.compose.ui.geometry.Size(rad * 1.5f, rad * 1.4f * alarga)) }
        // Debajo de la copa de la higuera, la sombra honda donde entra el tronco.
        if (higuera) drawOval(lerp(sombra, ColorArcontes.BREA, 0.35f).a(0.7f), Offset(pie.x - 6.5f, pie.y - alto * 0.38f), androidx.compose.ui.geometry.Size(12f, alto * 0.22f))
        for ((o, rad) in copa.take(3)) { val q = pie + Offset(o.x + lado * rad * 0.45f, o.y * alto - rad * 0.55f * alarga); mancha(q, rad * 0.55f, rad * 0.45f * alarga, luz, 0.9f) }
    }

    /** El reflejo de la torre y de las casas de la orilla en el agua de su pie: vuelto y roto en tiras por la onda ([k], la calma). */
    fun DrawScope.reflejo(v: VistaArcontes, k: Float) {
        if (k < 0.03f) return
        for (c in EN_EL_AGUA) {
            val (a, b, d) = esquinas(c); val up = Offset(0f, -c.alto)
            val p = v.pincel(c.x, c.y); val cs = caras(v, p, c.enlucido, 0.3f)
            val hondo = v.l.tono(ColorArcontes.LAGO_HONDO)
            val frente = cerrado(listOf(a, b, b + up, a + up)); val lado = cerrado(listOf(b, d, d + up, b + up))
            val base = c.y + 0.4f
            var y = base; var j = 0
            while (y < base + c.alto * 0.95f) {
                val corre = sin(j * 1.9f + c.x * 0.1f) * (0.4f + 2.4f * v.viento + 0.8f * (1f - k))
                val grueso = 0.8f + 0.5f * (0.5f + 0.5f * sin(j * 1.3f + 0.6f))
                val apaga = 1f - (y - base) / (c.alto * 1.1f)
                clipRect(c.x - 8f, y, c.x + c.ancho + c.fondo + 8f, y + grueso) {
                    translate(corre, 0f) {
                        scale(1f, -0.95f, Offset(0f, base)) {
                            drawPath(frente, lerp(cs.delante, hondo, 0.42f).a(0.75f * k * apaga))
                            drawPath(lado, lerp(cs.lado, hondo, 0.42f).a(0.75f * k * apaga))
                        }
                    }
                }
                y += grueso + 0.35f + 0.9f * (1f - k) + 0.6f * v.viento; j++
            }
        }
    }

    /** El humo de las cocinas: dos hilos que suben y se tuercen con el viento; más por la mañana temprano y al caer la tarde. */
    private fun DrawScope.humos(v: VistaArcontes) {
        val h = v.hora
        val fuerza = when { h >= 5.5f && h < 8f -> 0.9f; h >= 17.5f && h < 20.5f -> 1f; h >= 11f && h < 13f -> 0.5f; else -> 0.25f } * (1f - 0.7f * v.l.nublado)
        if (fuerza < 0.05f) return
        val c = lerp(v.l.tono(Color(0xFFD8D4CC), 0.4f), v.l.bajo, 0.3f)
        for ((i, pie) in listOf(enFrente(CASAS[0], 0.25f, CASAS[0].alto + 1.5f) + Offset(3f, -1.5f), enFrente(CASAS[4], 0.4f, CASAS[4].alto + 1.5f) + Offset(2f, -1f)).withIndex()) {
            val az = Azar(320L + i)
            for (j in 0 until 9) {
                val k = j / 8f
                val q = Offset(pie.x + (6f + 26f * v.viento) * k * k + sin(j * 1.3f + i) * 1.2f, pie.y - 2f - 24f * k)
                mancha(q, 1.2f + 4f * k, 1f + 2.4f * k, c, (0.3f - 0.22f * k) * fuerza * az.entre(0.7f, 1f))
            }
        }
    }

    /** Cuánto arde la lámpara [i] del pueblo (de 0 a 1), con todas encendidas en Janucá al anochecer. */
    private fun encendida(v: VistaArcontes, i: Int): Float {
        if (EscenaArcontes.lucesDeJanuca(v.m) > 0) return 1f
        return if (i < EscenaArcontes.lamparas(v.m)) 1f else 0f
    }

    /** Las lámparas del pueblo con su halo en la pared y, las que dan al agua, con su reflejo largo; en Janucá, las lucecitas. */
    fun DrawScope.lumbres(v: VistaArcontes) {
        val n = maxOf(v.noche, EscenaArcontes.oscuridad(v.m))
        for ((i, q) in LAMPARAS.withIndex()) {
            val f = encendida(v, i) * n; if (f < 0.02f) continue
            mancha(q + Offset(0f, 0.4f), 3.4f, 2.4f, ColorArcontes.LLAMA, 0.32f * f)                                   // la luz en su pared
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
        mancha(Offset(206f, 120f), 50f, 13f, ColorArcontes.LLAMA, 0.16f * n)
        for (c in CASAS + listOf(TORRE)) {
            val huecos = if (c === TORRE) listOf(puerta(c)) else listOf(puerta(c), ventana(c), ventanaLado(c))
            for (h in huecos) {
                resplandor(h, 2.6f, 0.35f * n, ColorArcontes.LLAMA)
                for (k in 0 until j) drawCircle(halo, 0.3f, Offset(h.x - 0.21f * (j - 1) + 0.42f * k, h.y + 1f))
            }
        }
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
