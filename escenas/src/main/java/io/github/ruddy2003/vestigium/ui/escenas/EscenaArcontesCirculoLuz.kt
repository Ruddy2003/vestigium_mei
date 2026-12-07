package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.PiezasCirculo.manchaEnPlano
import io.github.ruddy2003.vestigium.ui.escenas.PiezasCirculo.sombraEnElCuarto
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.capaSombra
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.grano
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.humo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.llama
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.rayoFijo
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.resplandor
import kotlin.math.sin

/**
 * La luz de la lámpara en el cuarto **[Diseño propio]**: una llama chica a once centímetros del suelo. Las caras ya traen su
 * luz por punto ([VistaCirculo.c]); aquí va lo que es de la lámpara misma: el charco en el suelo con su corazón, el aro del
 * cuenco cuando la tapan, el rojo del brasero, **todas las sombras en una sola capa** (abanico desde la llama: las cosas del
 * suelo suben por las paredes, lo colgado sube al techo, las vigas se doblan entre sí), el aire (el halo de la llama, el
 * oscuro de las orillas del lienzo, el grano) y lo vivo (la llama que tiembla, el hilo de humo, las ascuas, la gotera).
 */
internal object LuzCirculo {

    /** Por si algo no lo cubre el cuarto: la penumbra de en medio. */
    fun DrawScope.fondo(v: VistaCirculo) {
        drawRect(v.penumbra(V3(2f, 1f, 2f)))
    }

    private fun mult(a: Color, b: Color) = Color(a.red * b.red, a.green * b.green, a.blue * b.blue)

    /** El charco de luz en el suelo, el aro de la lámpara tapada y el rojo del brasero. */
    fun DrawScope.luzEnElCuarto(v: VistaCirculo) {
        val suelo = CuartoCirculo.formaDe(PiezasCirculo.Plano.SUELO)
        val tierra = mult(ColorCirculo.TIERRA_GASTADA, ColorCirculo.LUZ)
        clipPath(suelo) {
            charco(v, ColorCirculo.TIERRA_GASTADA)
            if (v.lampara == CirculoArcontes.Lampara.TAPADA) {
                // Por debajo del cuenco sale un aro de luz a ras de suelo, y nada más.
                manchaEnPlano(v.base, V3(0.26f, 0f, 0f), V3(0f, 0f, 0.26f), tierra, 0.55f, 0.5f)
            }
            if (v.brasero) {
                val b = CosasCirculo.BRASERO
                manchaEnPlano(b, V3(0.75f, 0f, 0f), V3(0f, 0f, 0.75f), Color(0xFFB0401C), 0.3f, 0.3f)
            }
        }
        if (v.brasero) {
            // Las ascuas alumbran por debajo lo que tienen cerca: la pared de la puerta, apenas.
            clipPath(CuartoCirculo.formaDe(PiezasCirculo.Plano.PUERTA)) {
                val b = CosasCirculo.BRASERO
                manchaEnPlano(V3(0f, 0.3f, b.z), V3(0f, 0f, 1.1f), V3(0f, 0.7f, 0f), Color(0xFF9A3A1E), 0.2f, 0.3f)
            }
        }
    }

    /**
     * El charco de luz de la lámpara sobre lo que esté tendido en el suelo, del [propio] color de eso (la tierra, el junco,
     * la lana): lo mismo en el suelo que encima de las esteras, para que el ruedo reciba la luz y no quede un aro oscuro.
     * Quien llama ya recortó a su forma.
     */
    fun DrawScope.charco(v: VistaCirculo, propio: Color, cuanto: Float = 1f) {
        if (v.fuerza <= 0.5f) return
        val pie = V3(v.llama.x, 0f, v.llama.z)
        // Del color de la cosa, no naranja: la llama aclara la tierra más de lo que la tiñe.
        val luz = lerp(mult(propio, ColorCirculo.LUZ), propio, 0.35f)
        manchaEnPlano(pie, V3(1.7f, 0f, 0f), V3(0f, 0f, 1.7f), luz, 0.32f * v.fuerza * cuanto, 0.4f)
        manchaEnPlano(pie, V3(0.75f, 0f, 0f), V3(0f, 0f, 0.75f), lerp(luz, Color(0xFFFFE6B8), 0.3f), 0.28f * v.fuerza * cuanto, 0.4f)
        manchaEnPlano(pie, V3(0.22f, 0f, 0f), V3(0f, 0f, 0.22f), Color(0xFFFFE6B4), 0.4f * v.fuerza * cuanto, 0.5f)
        // La mitad de acá, que la perspectiva estira: otra mancha corrida hacia quien mira, para que la luz llegue al borde.
        val hacia = CamCirculo.HACIA_QUIEN
        manchaEnPlano(pie + hacia * 0.45f, hacia * 0.5f, V3(-hacia.z, 0f, hacia.x) * 0.75f, luz, 0.15f * v.fuerza * cuanto, 0.45f)
    }

    // ---------------------------------------------------------------- Las sombras

    /**
     * Todas las sombras de la lámpara, en una capa: lo que pisa el suelo y lo que cuelga, cada cosa con su contorno visto
     * desde la llama y llevado por los rayos hasta el suelo, las dos paredes y el techo. Como la llama está casi en el
     * suelo, las sombras de lo del suelo son largas y suben por las paredes, y lo colgado tira la suya al techo, más grande.
     * Con la lámpara tapada o apagada no hay sombras de ella (la penumbra no las tiene).
     */
    fun DrawScope.sombras(v: VistaCirculo) {
        if (v.lampara != CirculoArcontes.Lampara.ENCENDIDA) return
        val contornos = vigas() + CosasCirculo.contornos(v) + RuedoCirculo.contornos(v) + deLaLampara(v) + ObjetosCirculo.contornos(v)
        val l = v.luzDeLasSombras
        val centro = CamCirculo.p(v.llama)
        capaSombra(rayoFijo(0.5f, 30f, 0.85f, ColorCirculo.SOMBRA)) { c ->
            val brocha = Brush.radialGradient(0f to c, 0.35f to c, 0.7f to c.copy(alpha = 0.7f), 1f to c.copy(alpha = 0.4f), center = centro, radius = 300f)
            for (k in contornos) {
                // En el suelo y en el techo, la sombra se va aclarando lejos de lo que la tumba (la llena la luz rebotada).
                val pie = k.minBy { it.y }; val cima = k.maxBy { it.y }
                val suelo = Brush.radialGradient(0f to c, 0.25f to c, 1f to c.copy(alpha = 0.15f), center = CamCirculo.p(V3(pie.x, 0f, pie.z)), radius = CamCirculo.k(pie) * 0.6f)
                val techo = Brush.radialGradient(0f to c, 0.3f to c, 1f to c.copy(alpha = 0.1f), center = CamCirculo.p(V3(cima.x, CuartoCirculo.ALTO, cima.z)), radius = CamCirculo.k(cima) * 0.9f)
                sombraEnElCuarto(l, k, estira = v.estira) { pl ->
                    when (pl) {
                        PiezasCirculo.Plano.SUELO -> suelo
                        PiezasCirculo.Plano.TECHO -> techo
                        else -> brocha
                    }
                }
            }
        }
    }

    /** Las vigas: un contorno vertical por el eje de cada una (la sombra se tiende en el techo, del lado de fuera de la luz). */
    private fun vigas(): List<List<V3>> = CuartoCirculo.VIGAS.map { u ->
        val abajo = CuartoCirculo.ALTO - CuartoCirculo.GRUESO_VIGA
        listOf(V3(u, abajo, 0f), V3(u, abajo, CuartoCirculo.FONDO), V3(u, CuartoCirculo.ALTO, CuartoCirculo.FONDO), V3(u, CuartoCirculo.ALTO, 0f))
    }

    /** La lámpara misma y su piedra: el redondel oscuro de debajo, del lado contrario al pico. */
    private fun deLaLampara(v: VistaCirculo): List<List<V3>> = listOf(
        PiezasCirculo.perfil(v.llama, v.base, listOf(0f to 0.11f, 0.03f to 0.105f, 0.05f to 0.048f, 0.072f to 0.02f)),
    )

    // ---------------------------------------------------------------- El aire

    /**
     * El aire del cuarto: el halo de la llama (lo que el ojo ve alrededor de una luz en lo oscuro), lo oscuro de las orillas
     * del lienzo (sin capa: un degradado que multiplica) y el grano del gouache.
     */
    fun DrawScope.aire(v: VistaCirculo) {
        val f = CamCirculo.p(v.llama)
        val niebla = v.m.ficha.clima == io.github.ruddy2003.vestigium.vidas.Clima.NIEBLA
        if (v.fuerza > 0.5f) {
            // Con niebla el aire del cuarto está húmedo: el halo se abre y todo se vela un poco.
            resplandor(f, if (niebla) 120f else 70f, (if (niebla) 0.5f else 0.42f) * v.fuerza, ColorCirculo.LUZ)
            resplandor(f, 16f, 0.7f * v.fuerza, Color(0xFFFFE0A0))
        }
        if (niebla) drawRect(lerp(v.penumbra(V3(2f, 1.2f, 1.5f)), Color.White, 0.25f).copy(alpha = 0.12f))
        val centro = if (v.fuerza > 0.5f) Offset((f.x + 200f) / 2f, (f.y + 150f) / 2f) else Offset(200f, 140f)
        // Las orillas, más hondas cuanto menos luz entra de fuera (sin luna, la lámpara sola: lo de lejos se pierde).
        val noche = (1f - v.fuerzaFuera * v.pesoFuera / 0.9f).coerceIn(0f, 1f)
        val orilla = lerp(Color(0xFF8E8298), Color(0xFF4A4060), 0.85f * noche)
        drawRect(Brush.radialGradient(0f to Color.White, 0.45f to lerp(Color(0xFFF0E8EC), Color(0xFFD8CCD8), noche), 1f to orilla, center = centro, radius = 300f), blendMode = BlendMode.Multiply)
        grano(v.azar("grano"), 0.4f)
    }

    // ---------------------------------------------------------------- Lo vivo

    /**
     * La llama, que tiembla y se acuesta con el aire de la rendija; con ella late, apenas, su charco y su óvalo del techo.
     * El hilo de humo que sube de la mecha. Las ascuas del brasero. La gota de la gotera.
     */
    fun DrawScope.viva(v: VistaCirculo, reloj: Float) {
        if (v.fuerza > 0.5f) llamaViva(v, reloj)
        if (v.lampara == CirculoArcontes.Lampara.TAPADA) {
            val late = 0.5f + 0.5f * sin(reloj * 7.3f)
            clipPath(CuartoCirculo.formaDe(PiezasCirculo.Plano.SUELO)) {
                manchaEnPlano(v.base, V3(0.22f, 0f, 0f), V3(0f, 0f, 0.22f), ColorCirculo.LUZ, 0.1f * late, 0.5f)
            }
        }
        if (v.brasero) ascuas(v, reloj)
        if (CirculoArcontes.gotera(v.m)) gota(v, reloj)
    }

    private fun DrawScope.llamaViva(v: VistaCirculo, reloj: Float) {
        val pie = CamCirculo.p(v.llama + V3(0f, -0.012f, 0f))
        val k = CamCirculo.k(v.llama)
        val temblor = 0.5f + 0.5f * sin(reloj * 11.7f) * sin(reloj * 3.1f + 1.3f)
        // El latido de la luz: el charco y el techo, un poco más o un poco menos (sin capas: se suma).
        clipPath(CuartoCirculo.formaDe(PiezasCirculo.Plano.SUELO)) {
            manchaEnPlano(V3(v.llama.x, 0f, v.llama.z), V3(0.9f, 0f, 0f), V3(0f, 0f, 0.9f), ColorCirculo.LUZ, 0.06f * temblor, 0.35f)
        }
        clipPath(CuartoCirculo.formaDe(PiezasCirculo.Plano.TECHO)) {
            manchaEnPlano(V3(v.llama.x, CuartoCirculo.ALTO, v.llama.z), V3(0.7f, 0f, 0f), V3(0f, 0f, 0.7f), ColorCirculo.LUZ, 0.05f * temblor, 0.35f)
        }
        // El hilo de humo de la mecha (negro de aceite), que sube y se lo lleva el aire.
        humo(v.luces(v.llama + V3(0f, 0.3f, 0f)), pie + Offset(0f, -0.05f * k), 0.7f * k, 0.06f * k, reloj, viento = v.acuesta * 0.5f, oscuro = 0.75f,
            semilla = 3, bocanadas = 5, fuerza = 0.45f)
        // La llama, acostada si hay aire.
        val alto = 0.055f * k * (0.92f + 0.08f * temblor)
        rotate(v.acuesta * 38f, pie) { llama(pie, alto, reloj, semilla = 7) }
        resplandor(pie + Offset(0f, -alto * 0.5f), 9f + 2f * temblor, 0.55f, Color(0xFFFFD890))
    }

    private fun DrawScope.ascuas(v: VistaCirculo, reloj: Float) {
        val b = CosasCirculo.BRASERO
        val p = CamCirculo.p(b + V3(0f, 0.18f, 0f)); val k = CamCirculo.k(b)
        for (i in 0 until 5) {
            val a = (0.35f + 0.35f * sin(reloj * 1.4f + i * 2.3f)).coerceIn(0f, 1f)
            val q = p + Offset((i - 2) * 0.05f * k, (i % 2) * 0.012f * k)
            drawCircle(Color(0xFFFF6A28).copy(alpha = a), 0.016f * k, q, blendMode = BlendMode.Plus)
        }
        resplandor(p, 0.35f * k, 0.25f + 0.08f * sin(reloj * 1.1f), Color(0xFFFF6A28))
    }

    /** La gota que cae del manchón del techo al cuenco, una cada poco. */
    private fun DrawScope.gota(v: VistaCirculo, reloj: Float) {
        val g = CosasCirculo.GOTERA
        val t = ((reloj * 0.55f) % 1f + 1f) % 1f
        val y = CuartoCirculo.ALTO - 0.03f - (CuartoCirculo.ALTO - 0.1f) * t * t
        val p = CamCirculo.p(g.x, y, g.z); val k = CamCirculo.k(g)
        val color = lerp(v.colorFuera, Color.White, 0.4f).copy(alpha = 0.75f)
        drawLine(color, p, p + Offset(0f, 0.025f * k * (0.4f + t)), 0.9f, StrokeCap.Round)
        if (t > 0.92f) drawCircle(color.copy(alpha = 0.5f), 0.04f * k * (t - 0.9f) * 10f, CamCirculo.p(g.x, 0.08f, g.z))
    }
}
