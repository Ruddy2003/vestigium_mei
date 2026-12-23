package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.vidas.anios.NochesDeSala
import io.github.ruddy2003.vestigium.vidas.anios.SalaDeDavid

/**
 * El segundo cuadro de Psicodelia (tanda S25): **la sala de baile de la calle Sutter**, de [DESDE] a [HASTA], las noches que dice la
 * historia ([NochesDeSala]). Se ve desde la galería, detrás de la mesa de las luces, que es el sitio de David: «al fondo, cerca de la
 * mesa de las luces, como siempre» (`PiezasDavid.kt`). Cuando la sala cierra, la mesa es la misma y la sala de alrededor es otra, más
 * grande y más pelada ([RecintoSala]).
 *
 * **Sin personas**: es siempre el rato entre una pieza y la siguiente. La gente se cuenta por los abrigos de la barandilla, el
 * resplandor que sube de la pista y los instrumentos puestos. Las partes: la cámara y la luz por punto ([CamaraSala], [VistaSala]), las
 * luces líquidas ([LiquidosSala]), la pared y los haces ([ParedSala]), lo de la sala y la galería ([PiezasSalaPsicodelia]), la mesa ([MesaSala]) y la
 * noche de tinta ([TintaSala]).
 */
internal object SalaPsicodelia {
    /** El baile: de las ocho a las dos. A las 2:00 en punto ya se ve la calle. */
    const val DESDE = 20f
    const val HASTA = 2f

    /** La sala en que está David esta noche, sea o no la hora; null si no está en ninguna. */
    fun sala(m: Momento): SalaDeDavid? = NochesDeSala.de(m.ficha)

    /** Si a esta hora se pinta la sala. */
    fun toca(m: Momento): Boolean { val h = m.hora.toFloat(); return (h >= DESDE || h < HASTA) && sala(m) != null }

    fun DrawScope.quieta(m: Momento) {
        val v = VistaSala(m)
        with(ParedSala) { caja(v); proyeccion(v); salida(v) }
        with(PiezasSalaPsicodelia) { resplandor(v); escenario(v); aire(v) }
        with(ParedSala) { bola(v); haces(v) }
        with(PiezasSalaPsicodelia) { tablas(v); barandilla(v); ropa(v); pilar(v); bolso(v); silla(v); cajaDeMadera(v) }
        with(MesaSala) { mesa(v) }
    }

    /** Lo que se mueve: el corazón de cada masa de aceite, en la pared y, el de esta mesa, también en su vidrio. */
    fun DrawScope.viva(m: Momento, reloj: Float) {
        val v = VistaSala(m)
        if (v.tinta) { with(TintaSala) { vivo(v, reloj) }; return }
        with(LiquidosSala) {
            clipPath(ParedSala.delante(v), ClipOp.Difference) { for (d in ParedSala.discos(v)) vivo(d.vidrio, d.tintas, ParedSala.mapa(v.r, d), ParedSala.radio(v.r, d), d.k, ParedSala.NOCHE, reloj) { with(ParedSala) { relieve(v) } } }
            clipPath(v.rueda(MesaSala.VIDRIO, MesaSala.RADIO)) { vivo(v.liquido.mesa, MesaSala.EN_LA_MESA, MesaSala.mapa, MesaSala.radio, 1f, Color(0xFF7A2A5C), reloj, 30, lejos = false) }
        }
    }

    fun luzDelGato(m: Momento, en: Offset): LuzGato {
        val v = VistaSala(m); if (v.tinta) return luzDelGatoPsicodelia(m, en)
        val w = CamaraSala.suelo(en) + V3(0f, 0.25f, 0f); val aqui = v.c(w, Color.White, V3(0.5f, 0.5f, -0.6f))
        return CuadroLab.luzPareja(lerp(aqui, ColorSala.PLATINA, 0.45f), 0.35f, ColorSala.PLATINA, 0.8f, 0.7f, Color(0xFF5A4A86))
    }

    fun anclas(@Suppress("UNUSED_PARAMETER") m: Momento): List<Ancla> { val o = CamaraSala.p(MesaSala.OBJETO); val caja = CamaraSala.p(PiezasSalaPsicodelia.CAJA + V3(0f, PiezasSalaPsicodelia.ALTO_CAJA, 0f))
        return listOf(Ancla(TipoAncla.SUELO, 96f, 272f, hasta = 212f), Ancla(TipoAncla.OBJETO, o.x, o.y), Ancla(TipoAncla.MIRADOR, caja.x, caja.y), Ancla(TipoAncla.ABRIGO, 196f, 270f)) }
}
