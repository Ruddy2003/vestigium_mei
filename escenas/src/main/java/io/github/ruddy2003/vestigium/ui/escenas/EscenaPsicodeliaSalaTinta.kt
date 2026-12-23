package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate

/**
 * La noche de tinta en la sala: el cuadro impreso como un cartel, con las tintas planas de [TintaPsicodelia] (magenta, bermellón y
 * ultramar, su violeta, el negro y el crema del papel). Aquí las bandas **fluyen desde las luces de la pared**: cada una es otra línea de
 * nivel de la misma masa de aceite, así que siguen su forma, y el registro está corrido.
 */
internal object TintaSala {
    private val C = ColorPsicodelia

    /** La plancha de una cara: según lo que alumbra ([luz], su color ya con luz) y su color propio. */
    fun plancha(luz: Color, propio: Color): Color {
        val k = 0.3f * luz.red + 0.59f * luz.green + 0.11f * luz.blue; val claro = 0.3f * propio.red + 0.59f * propio.green + 0.11f * propio.blue
        return when {
            k < 0.13f || propio == ColorSala.PARED || propio == ColorSala.TECHO || propio == ColorSala.NAVE -> C.NEGRO
            k < 0.2f -> TintaPsicodelia.VIOLETA
            claro > 0.68f && k > 0.42f -> C.PAPEL
            propio.blue > propio.red -> C.ULTRAMAR
            propio.red - propio.blue > 0.2f -> C.BERMELLON
            else -> C.MAGENTA
        }
    }

    /** De lejos a cerca: las bandas sueltas, cada vez más juntas, y la orilla de la masa. */
    private val NIVELES = listOf(0.165f to TintaPsicodelia.VIOLETA, 0.177f to C.NEGRO, 0.205f to C.ULTRAMAR, 0.225f to C.NEGRO, 0.275f to C.MAGENTA, 0.31f to C.NEGRO, 0.42f to C.ULTRAMAR, 0.47f to C.NEGRO, 0.6f to C.BERMELLON, 0.7f to C.NEGRO, 0.92f to C.MAGENTA)

    /** Las bandas de la pared, del agua a la orilla de la masa, y dentro el corazón en papel y bermellón. */
    fun DrawScope.bandas(v: VistaSala) {
        for (d in v.discos) {
            val m = LiquidosSala.removido(d.vidrio, ParedSala.mapa(v.r, d)); val calido = d.vidrio === v.liquido.mesa; val orden = if (calido) NIVELES else listOf(0.5f to C.ULTRAMAR, 0.62f to C.NEGRO, 0.95f to C.ULTRAMAR)
            for ((nivel, tinta) in orden) { val f = LiquidosSala.trazo(LiquidosSala.contornos(d.vidrio.cuerpo, nivel), m); if (tinta != C.NEGRO && nivel > 0.4f) translate(TintaPsicodelia.REGISTRO.x, TintaPsicodelia.REGISTRO.y) { drawPath(f, if (nivel > 0.9f) C.PAPEL else TintaPsicodelia.VIOLETA) }; drawPath(f, tinta) }
            if (d.vidrio.ascua.isNotEmpty() && calido) drawPath(LiquidosSala.trazo(LiquidosSala.contornos(d.vidrio.ascua, 1.15f), m), C.BERMELLON)
            for (g in d.vidrio.sueltas) { val f = LiquidosSala.trazo(LiquidosSala.contornos(listOf(g), 1f, 60), m); drawPath(f, if (calido) C.ULTRAMAR else C.MAGENTA) }
            for (g in d.vidrio.burbujas) drawCircle(C.NEGRO, g.r * ParedSala.radio(v.r, d), m(g.x, g.y))
        }
    }

    /** El corazón, que se mueve, en planchas. */
    fun DrawScope.vivo(v: VistaSala, reloj: Float) = clipPath(v.delante, ClipOp.Difference) {
        for (d in v.discos) { val m = LiquidosSala.removido(d.vidrio, ParedSala.mapa(v.r, d)); val calido = d.vidrio === v.liquido.mesa
            val c = d.vidrio.corazon(reloj); fun capa(nivel: Float, tinta: Color, cuales: (List<Offset>) -> Boolean = { true }) = drawPath(LiquidosSala.trazo(LiquidosSala.contornos(c, nivel, 40).filter(cuales), m), tinta)
            if (!calido) { capa(0.85f, C.NEGRO); capa(1.05f, C.MAGENTA); continue }
            // La cuenta gorda, con su borde de papel; las chicas, solo bermellón: en papel parecían dientes.
            capa(0.8f, C.NEGRO); capa(1f, C.BERMELLON); capa(1f, C.PAPEL) { q -> q.maxOf { it.x } - q.minOf { it.x } > 0.16f }; capa(1.35f, C.BERMELLON)
            drawPath(LiquidosSala.trazo(listOf(d.vidrio.hilo(reloj, 1.25f)), m), C.PAPEL)
        }
    }

    fun DrawScope.vidrio(v: VistaSala, redondo: Path) = clipPath(redondo) {
        drawPath(redondo, C.ULTRAMAR); drawPath(LiquidosSala.trazo(LiquidosSala.contornos(v.liquido.mesa.cuerpo), AparatoSala.mapa), C.MAGENTA); drawPath(redondo, C.NEGRO, style = Stroke(1.6f))
    }
}
