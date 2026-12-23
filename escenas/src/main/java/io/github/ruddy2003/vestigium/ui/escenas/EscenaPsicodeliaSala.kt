package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.grano
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Semilla
import io.github.ruddy2003.vestigium.vidas.anios.NochesDeSala
import io.github.ruddy2003.vestigium.vidas.anios.SalaDeDavid

/**
 * El segundo cuadro de Psicodelia (tanda S25): **la sala de baile de la calle Sutter**, de 20 a 2 h, las noches en que David está allí
 * ([NochesDeSala]); el resto del tiempo, la calle Page.
 *
 * Se ve desde su sitio: la tarima de las luces, en la galería del fondo, detrás y a la izquierda de la mesa. Entre la barandilla y la
 * pared de enfrente está el vacío de la sala, un piso más abajo: a la izquierda, en su rincón, el escenario visto desde arriba, con sus dos
 * focos; al fondo, el redondel de las luces líquidas, que llega por el aire desde el espejo del retroproyector. **La pared es el cielo de
 * este cuadro**; el aceite y la tinta, su agua; y la platina de la mesa, su sol: da a todo lo cercano su lado claro y su sombra, y la
 * pared le pone detrás un filo de color. Es siempre «entre una pieza y la siguiente»: los instrumentos puestos y nadie. La gente se cuenta
 * por lo que dejó en la barandilla y por el resplandor que sube de la pista. Sin personas, sin alcohol ni tabaco, sin letras ni nombres.
 *
 * **La noche:** a las ocho la sala abre (la lámpara a medias, un solo proyector, una chaqueta); de 22 a 24 está llena; hacia las dos las luces
 * ralean. **Desde que cierra la de la calle Sutter** (25 ene 1969) la mesa es la misma y la sala de alrededor, otra: más grande, más
 * lejana y más pelada. `humo`: las luces, más lentas y más espesas, y una bruma baja. `noche_tinta`: el cuadro en tintas planas ([TintaSala]).
 *
 * Lo que consta de la sala real (la galería en L, el escenario en un rincón) y lo que es recurso, en el informe de la tanda.
 */
object SalaPsicodelia {
    /** De qué hora a qué hora entra: a las 2 en punto ya se ve la calle. */
    const val DESDE = 20f
    const val HASTA = 2f

    /** La sala en que está David esta noche, sea o no la hora; null si no está en ninguna. */
    fun sala(m: Momento): SalaDeDavid? = NochesDeSala.de(m.ficha)

    /** Si a esta hora se pinta la sala. */
    fun toca(m: Momento): Boolean { val h = m.hora.toFloat(); return (h >= DESDE || h < HASTA) && sala(m) != null }

    /** Lo último que se calculó: la parte viva pide lo mismo quince veces por segundo, y así no se rehace. */
    @Volatile private var ultima: Pair<Momento, VistaSala>? = null
    private fun vista(m: Momento): VistaSala { ultima?.let { if (it.first == m) return it.second }; return VistaSala(m).also { ultima = m to it } }

    fun DrawScope.quieta(m: Momento) {
        val v = vista(m)
        with(RecintoSalaDibujo) { caja(v) }; with(ParedSala) { proyeccion(v) }
        with(EscenarioSala) { pista(v); escenario(v); aire(v) }
        with(HacesSala) { haces(v); humareda(v) }
        with(GaleriaSala) { tablas(v); barandilla(v) }; with(HacesSala) { lenguas(v) }
        with(RopaSala) { ropa(v) }
        with(GaleriaSala) { columna(v); silla(v); cojines(v); cajaDeMadera(v) }
        with(MesaSala) { mesa(v) }
        if (!v.tinta) grano(Azar(Semilla.de("psicodelia", "grano")), 0.62f)
    }

    /** Lo que se mueve: el corazón de cada masa de aceite, en la pared y, el de esta mesa, también en su vidrio. */
    fun DrawScope.viva(m: Momento, reloj: Float) {
        val v = vista(m)
        if (v.tinta) { with(TintaSala) { vivo(v, reloj) }; return }
        with(LiquidosSala) {
            clipPath(v.delante, ClipOp.Difference) { for (d in v.discos) vivo(d.vidrio, d.tintas, ParedSala.mapa(v.r, d), ParedSala.radio(v.r, d), d.k, ParedSala.NOCHE, reloj) { with(ParedSala) { relieve(v) } } }
            clipPath(v.rueda(AparatoSala.VIDRIO, AparatoSala.RADIO)) { vivo(v.liquido.mesa, AparatoSala.EN_LA_MESA, AparatoSala.mapa, AparatoSala.radio, 1f, Color(0xFF7A2A5C), reloj, 30, lejos = false) }
        }
    }

    /** La del primer plano: la platina, tibia, por la derecha, con la sombra hacia la izquierda; en las noches de tinta, la misma de la calle. */
    fun luzDelGato(m: Momento, en: Offset): LuzGato {
        val v = vista(m); if (v.tinta) return luzDelGatoPsicodelia(m, en)
        val w = CamaraSala.suelo(en) + V3(0f, 0.25f, 0f); val aqui = v.c(w, Color.White, V3(0.6f, 0.4f, -0.68f))
        val luz = CuadroLab.luzPareja(lerp(aqui, ColorSala.PLATINA, 0.45f), 0.35f - 0.15f * v.abriendo, ColorSala.PLATINA, 0.8f, 0.7f, Color(0xFF5A3A40))
        return LuzGato(luz.rayo, luz.noche, luz.brillo, TonoDeSalaPsicodelia(v.discos.last().tintas.cuerpo[1], v.discos.last().tintas.ascua[0], luz.tono))
    }

    /** Lo que esa noche hay en medio de las tablas: la última, las sillas plegadas y la caja con el cable. */
    fun estorbos(m: Momento): List<Float> = if (vista(m).dia == "cierra_sutter") listOf(60f, 104f) else emptyList()

    /** Sus sitios: las tablas de la galería, sin pisar la tarima ni meterse bajo la mesa; el objeto; la caja de madera, a la que se sube, y, si llueve, el rincón al lado de la tarima. */
    fun anclas(@Suppress("UNUSED_PARAMETER") m: Momento): List<Ancla> { val o = CamaraSala.p(MesaSala.OBJETO); val caja = CamaraSala.p(GaleriaSala.CAJA + V3(0f, GaleriaSala.ALTO_CAJA, 0f))
        return listOf(Ancla(TipoAncla.SUELO, 47f, 273f, hasta = 157f), Ancla(TipoAncla.OBJETO, o.x, o.y), Ancla(TipoAncla.MIRADOR, caja.x, caja.y), Ancla(TipoAncla.ABRIGO, 112f, 262f)) }
}
