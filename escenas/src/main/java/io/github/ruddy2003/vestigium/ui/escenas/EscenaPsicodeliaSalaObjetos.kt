package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.poligono

/**
 * El objeto del día en la sala: los mismos doce dibujos de la calle ([OficioPsicodelia] y [CuartoPsicodelia], sin cambiar uno), puestos
 * en la mesa de las luces, a la izquierda del retroproyector.
 *
 * Cada pieza se traza con la cámara del rellano y se lleva a su sitio con una sola transformación (moverla y agrandarla): se puede
 * porque las dos mesas se miran casi con la misma inclinación (26° allí, 25° aquí). Lo que cambia es **la luz** ([LuzObjSala]): la de la
 * platina, por la derecha, con la sombra hacia la izquierda, y el filo de color de la pared por detrás.
 */
internal object ObjetosSala {
    /** Dónde se apoya cada uno en el lienzo y cuánto se agranda respecto a la calle. */
    private class Sitio(val x: Float, val y: Float, val k: Float)
    private val SITIOS = mapOf(
        "regla" to Sitio(256f, 221f, 1.08f), "carpeta" to Sitio(254f, 223f, 1.05f), "disco" to Sitio(252f, 223f, 1.05f), "tocadiscos" to Sitio(252f, 226f, 1.04f), "radio" to Sitio(251f, 224f, 1.1f),
        "cuaderno" to Sitio(250f, 226f, 1.15f),
        // Los que en la realidad son chicos, a la talla de los frascos y los vidrios de la mesa: tan bajos como se dejan leer a 380 px.
        "pincel" to Sitio(255f, 224f, 0.8f), "tinta" to Sitio(257f, 224f, 0.68f), "gafas" to Sitio(256f, 226f, 0.76f), "boton" to Sitio(258f, 225f, 0.62f), "cinta" to Sitio(255f, 225f, 0.78f), "flor" to Sitio(256f, 224f, 0.8f),
    )
    /** Los que van recostados: aquí no hay columna, así que se apoyan en la caja de los vidrios. Dónde va, a lo largo de la mesa, con cada uno. */
    private val RECOSTADOS = mapOf("regla" to -0.24f, "carpeta" to -0.33f, "disco" to -0.3f)

    fun DrawScope.objeto(v: VistaSala) { if (ObjetosPsicodelia.sale(v.m)) uno(v.m.ficha.objeto!!, v) }

    /** El objeto [id], sin mirar si hoy sale (para las pruebas). */
    fun DrawScope.uno(id: String, v: VistaSala) {
        val s = SITIOS.getValue(id); val m = ObjetosPsicodelia.marco(id); val de = CamaraPsicodelia.p(m.o); val a = Offset(s.x, s.y)
        RECOSTADOS[id]?.let { apoyo(v, it) }
        val luz = LuzObjSala(v, m.o) { q -> (q - a) / s.k + de }
        translate(a.x - de.x, a.y - de.y) { scale(s.k, s.k, de) {
            val lamina = LaminaPsicodelia(luz)
            if (id in ObjetosPsicodelia.DEL_OFICIO) with(OficioPsicodelia) { lamina.pieza(id, m) } else with(CuartoPsicodelia) { lamina.pieza(id, m) }
            with(lamina) { imprime() }
        } }
    }

    /** La caja de los vidrios de reloj, de pie al fondo de la mesa: en ella se recuesta lo que en la calle se recuesta en la columna. */
    private fun DrawScope.apoyo(v: VistaSala, x: Float) = with(v) { caja(V3(x, VistaSala.MESA, 2.58f), 0.3f, 0.2f, 0.13f, lerp(ColorSala.ZOCALO, ColorSala.MADERA, 0.25f), -6f) }
}

/**
 * La luz de la mesa para un objeto que en su dibujo está en [en] (los ejes son los del rellano: x a la derecha, z hacia el fondo). La
 * platina queda a su derecha y un poco por encima; la pared, detrás. [alDibujo] lleva un punto del cuadro al lienzo en que se traza la pieza.
 */
internal class LuzObjSala(private val sala: VistaSala, en: V3, private val alDibujo: (Offset) -> Offset) : LuzObjPsicodelia(VistaPsicodelia(sala.m), en) {
    override val noche: Float get() = 1f
    override val brillo: Color = if (tinta) ColorPsicodelia.PAPEL else lerp(ColorSala.PLATINA, Color.White, 0.5f)

    override fun c(p: PigmentoPsicodelia, n: V3): Color {
        val lam = CamaraPsicodelia.porPunto(n, PLATINA)
        if (tinta) return if (lam > 0.1f) p.claro else p.oscuro
        val directa = (0.1f + 0.9f * lam).coerceAtLeast(0f) * 0.98f * sala.fPlatina; val pared = CamaraPsicodelia.porPunto(n, PARED).coerceAtLeast(0f) * 0.34f * sala.fPared; val c = p.c
        fun suma(x: Float, amb: Float, a: Float, b: Float): Float { val y = x * (amb + a * directa + b * pared); return if (y <= 0.7f) y else 0.7f + 0.28f * (1f - kotlin.math.exp(-(y - 0.7f) / 0.28f)) }
        return Color(suma(c.red, 0.36f, 1.04f, ColorSala.DE_LA_PARED.red), suma(c.green, 0.3f, 0.9f, ColorSala.DE_LA_PARED.green), suma(c.blue, 0.29f, 0.74f, ColorSala.DE_LA_PARED.blue), c.alpha)
    }

    override val sombraColor: Color get() = VistaSala.SOMBRA
    override val sombraFuerza: Float get() = 0.5f
    override fun tapa(): Path = poligono(listOf(V3(MesaSala.X0, VistaSala.MESA, 1.3f), V3(0.6f, VistaSala.MESA, 1.3f), V3(0.6f, VistaSala.MESA, MesaSala.Z1), V3(MesaSala.X0, VistaSala.MESA, MesaSala.Z1)).map { alDibujo(CamaraSala.p(it)) })
    override fun cae(q: V3): V3 {
        val alto = ObjetosPsicodelia.ALTO; val h = (q.y - alto).coerceAtLeast(0f); val f = V3(en.x + LEJOS, alto, en.z - 0.1f); val t = (ALTURA / (ALTURA - h).coerceAtLeast(0.2f)).coerceAtMost(1.75f)
        return V3(f.x + (q.x - f.x) * t, alto, f.z + (q.z - f.z) * t)
    }

    private companion object {
        val PLATINA = CamaraPsicodelia.unidad(V3(0.8f, 0.5f, -0.34f))
        val PARED = CamaraPsicodelia.unidad(V3(-0.45f, 0.5f, 0.75f))
        /** A cuánto queda la luz, en los metros del dibujo: a la derecha y por encima de la mesa. */
        const val LEJOS = 0.72f
        const val ALTURA = 0.6f
    }
}
