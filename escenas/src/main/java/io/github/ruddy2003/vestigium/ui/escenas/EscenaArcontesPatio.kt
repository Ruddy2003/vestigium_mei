package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import io.github.ruddy2003.vestigium.ui.escenas.EscenaArcontes.Nivel
import io.github.ruddy2003.vestigium.ui.escenas.SitioArcontes.ORILLA
import io.github.ruddy2003.vestigium.ui.escenas.SitioArcontes.porMetro
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.a
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.cerrado
import io.github.ruddy2003.vestigium.ui.escenas.TrazoArcontes.suave
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ALTO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.ANCHO
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.Pincel
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.entre
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.mancha
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.real
import io.github.ruddy2003.vestigium.ui.escenas.paisaje.sombraArrojada
import io.github.ruddy2003.vestigium.vidas.Azar
import io.github.ruddy2003.vestigium.vidas.Estacion
import kotlin.math.sin

/**
 * La tierra: los campos al pie del Arbel (por la estación), el torrente, la playa de arena gris con guijarros y cantos
 * negros, y el suelo del secadero, de tierra oscura de basalto pisada, con la sal que se pega, los charcos de salmuera
 * que copian el cielo, las escamas, las huellas de pies descalzos y una cuerda; y a la derecha, el comienzo del muelle:
 * losas negras y mojadas con su noray, su argolla, la maroma y un rollo de cuerda cortado por abajo. La crecida y la
 * sequía cambian la orilla. Lo de delante que está de pie va en [DelanteArcontes].
 */
internal object PatioArcontes {
    /** El suelo del secadero: tierra de basalto, oscura, para que la sal y el pescado sean lo claro. */
    private val SUELO = Color(0xFF655D55)

    // ---------------------------------------------------------------- La tierra

    fun DrawScope.tierra(v: VistaArcontes) {
        val tierra = cerrado(listOf(Offset(-2f, 116f), Offset(150f, 117f), Offset(186f, 118.4f), Offset(238f, 120.6f)) + ORILLA.filter { it.y >= 128f }.reversed() + listOf(Offset(-2f, 288f)))
        val p = v.p
        drawPath(tierra, Brush.verticalGradient(0f to p.arriba(campo(v), 0.3f), 0.1f to p.arriba(lerp(campo(v), SUELO, 0.45f), 0.2f),
            0.2f to p.arriba(lerp(ColorArcontes.TIERRA, SUELO, 0.7f), 0.1f), 1f to p.arriba(lerp(SUELO, ColorArcontes.BREA, 0.14f)), startY = 116f, endY = ALTO))
        clipPath(tierra) {
            campos(v)
            playa(v)
        }
        if (v.noche > 0.05f) drawPath(tierra, ColorArcontes.CIELO_ANTIGUO.a(0.4f * v.noche))           // de noche la tierra se hunde; la sal y lo claro, no
        clipPath(tierra) { suelo(v) }
        when (EscenaArcontes.nivel(v.m)) {
            Nivel.CRECIDA -> crecida(v)
            Nivel.SEQUIA -> sequia(v)
            Nivel.NORMAL -> Unit
        }
    }

    /** El color de los campos por la estación: cebada verde en invierno, amarilla en primavera, rastrojo en verano. */
    private fun campo(v: VistaArcontes): Color = when (v.m.ficha.estacion) {
        Estacion.INVIERNO -> ColorArcontes.CEBADA
        Estacion.PRIMAVERA -> lerp(ColorArcontes.CEBADA_MADURA, ColorArcontes.CEBADA, 0.3f)
        Estacion.VERANO -> ColorArcontes.RASTROJO
        else -> lerp(ColorArcontes.TIERRA, ColorArcontes.RASTROJO, 0.5f)
    }

    /** Los campos al pie del Arbel en parcelas que no son franjas, los olivos sueltos y el torrente. */
    private fun DrawScope.campos(v: VistaArcontes) {
        val az = Azar(661L); val p = v.p; val c = campo(v)
        repeat(14) {
            val x = az.entre(-20f, 175f); val y = az.entre(118f, 146f); val w = az.entre(18f, 46f) * (0.6f + (y - 116f) / 50f); val h = az.entre(2.5f, 6f)
            val tono = if (az.real() > 0.5f) lerp(c, ColorArcontes.OLIVO, 0.3f) else lerp(c, ColorArcontes.CEBADA_MADURA, 0.25f)
            drawPath(cerrado(listOf(Offset(x, y), Offset(x + w, y - h * 0.4f), Offset(x + w * 1.08f, y + h), Offset(x + w * 0.05f, y + h * 1.2f))), p.arriba(tono, v.lejos(y)).a(0.55f))
        }
        val torrente = listOf(Offset(92f, 119f), Offset(104f, 124f), Offset(98f, 131f), Offset(112f, 138f), Offset(108f, 147f))
        val invierno = v.m.ficha.estacion == Estacion.INVIERNO
        drawPath(suave(torrente), if (invierno) p.medio(lerp(ColorArcontes.BARRO, ColorArcontes.TIERRA, 0.5f), 0.3f) else p.luz(ColorArcontes.CALIZA, 0.3f).a(0.6f),
            style = Stroke(if (invierno) 1.8f else 0.9f, cap = StrokeCap.Round))
        for (i in 0 until 9) {
            val pie = Offset(8f + i * 19.5f + az.entre(-5f, 5f), 121f + az.entre(0f, 20f))
            val r = 1.6f + (pie.y - 116f) * 0.09f
            mancha(pie + Offset(0f, -r), r * 1.2f, r, p.medio(ColorArcontes.OLIVO, v.lejos(pie.y)), 0.95f)
            val plata = if (v.viento > 0.4f) lerp(ColorArcontes.OLIVO, ColorArcontes.SAL, 0.5f) else ColorArcontes.OLIVO
            drawCircle(p.luz(plata, v.lejos(pie.y)).a(0.65f), r * 0.55f, pie + Offset(if (p.solALaDerecha) r * 0.4f else -r * 0.4f, -r * 1.3f))
            drawLine(p.sombra(ColorArcontes.TIERRA, 0.3f), pie, pie + Offset(0f, -r * 0.6f), 0.7f)
        }
    }

    /**
     * La playa: arena gris a lo largo de la orilla, la banda mojada (más oscura, con algo de cielo), guijarros grises y
     * cantos negros de basalto (más grandes cuanto más cerca, aplastados por la distancia), y la orilla rota por las piedras.
     */
    private fun DrawScope.playa(v: VistaArcontes) {
        val p = v.p; val l = v.l
        val borde = ORILLA.filter { it.y in 128f..252f }
        val arena = lerp(ColorArcontes.ARENA, ColorArcontes.PLOMO, 0.22f)
        val ancho = { y: Float -> 10f + (y - 128f) * 0.34f }
        drawPath(cerrado(borde + borde.reversed().map { Offset(it.x - ancho(it.y), it.y + 2f) }), p.arriba(arena, 0.2f))
        drawPath(cerrado(borde + borde.reversed().map { Offset(it.x - 1.6f - (it.y - 128f) * 0.045f, it.y + 0.3f) }), lerp(p.sombra(arena, 0.2f), l.medio, 0.22f))
        val az = Azar(662L)
        repeat(220) {
            val y = az.entre(129f, 250f); val k = (y - SitioArcontes.HORIZONTE) / SitioArcontes.OJO; val aplasta = (y - SitioArcontes.HORIZONTE) / SitioArcontes.FOCO
            val x = SitioArcontes.orillaEn(y) - az.entre(0.3f, ancho(y)) * az.real().let { 0.3f + 0.7f * it }
            val canto = az.real() < 0.22f
            val r = k * (if (canto) az.entre(0.06f, 0.13f) else az.entre(0.015f, 0.045f))
            val c = if (canto) ColorArcontes.BASALTO else lerp(ColorArcontes.PLOMO, ColorArcontes.BASALTO, az.entre(0f, 0.7f))
            val lejos = v.lejos(y)
            drawOval(p.medio(c, lejos), Offset(x - r, y - r * aplasta * 1.6f), Size(2f * r, 2f * r * aplasta * 1.6f))
            if (canto) drawArc(p.luz(lerp(c, ColorArcontes.CALIZA, 0.3f), lejos).a(0.7f), 200f, 120f, false, Offset(x - r * 0.9f, y - r * aplasta * 1.5f), Size(1.8f * r, 2f * r * aplasta * 1.4f), style = Stroke(0.5f))
        }
    }

    /**
     * El suelo del secadero, puesto en metros para que todo se aplaste con la distancia: lo pisado, más claro, a manchas
     * (sin raya de camino); la sal pegada en costras; los charcos de salmuera con el cielo dentro; las escamas; las huellas
     * de pies descalzos y una cuerda tirada. De noche, la luna en la sal y en los charcos.
     */
    private fun DrawScope.suelo(v: VistaArcontes) {
        val p = v.p; val az = Azar(663L); val l = v.l
        fun plano(x: Float, d: Float, w: Float, color: Color, alfa: Float) {
            val q = SitioArcontes.en(x, d); val k = SitioArcontes.porMetro(d); mancha(q, w * k, w * k * SitioArcontes.OJO / d, color, alfa)
        }
        fun dentro(x: Float, d: Float) = SitioArcontes.en(x, d).let { it.x < SitioArcontes.orillaEn(it.y) - 3f }
        repeat(30) { val d = az.entre(2.8f, 10f); val x = -0.8f + az.entre(-0.6f, 0.6f) + (d - 3f) * 0.06f; if (dentro(x, d)) plano(x, d, az.entre(0.3f, 0.8f), p.arriba(lerp(SUELO, ColorArcontes.ARENA, 0.55f)), 0.3f) }
        val sal = lerp(p.luz(ColorArcontes.SAL), ColorArcontes.LUNA, 0.6f * v.noche * v.frio)
        repeat(70) { val d = az.entre(2.8f, 16f); val x = az.entre(-6.5f, 0.7f); if (dentro(x, d)) plano(x, d, az.entre(0.04f, 0.32f), sal, (0.2f + 0.32f * az.real()) * (1f + 0.5f * v.noche * v.frio)) }
        // Los charcos, de bordes rotos: lo de lejos copia el cielo bajo (claro); lo de cerca, el alto; el borde, mojado.
        val noche = v.noche > 0.4f
        val lejano = if (noche) lerp(l.alto, ColorArcontes.LUNA, 0.35f * v.frio) else l.bajo
        val cercano = if (noche) l.alto else lerp(l.medio, l.alto, 0.5f)
        for ((x, d, w) in listOf(Triple(-1.1f, 3.02f, 0.12f), Triple(-2.9f, 4.9f, 0.3f), Triple(0.24f, 3.5f, 0.1f), Triple(-0.6f, 6.4f, 0.38f), Triple(-1.7f, 8.2f, 0.28f))) {
            val q = SitioArcontes.en(x, d); val k = SitioArcontes.porMetro(d); val ry = SitioArcontes.OJO / d
            val forma = suave((0 until 8).map { i -> val a = i * 0.785f + az.entre(-0.2f, 0.2f); val e = az.entre(0.68f, 1.15f); Offset(q.x + kotlin.math.cos(a) * w * k * e, q.y + kotlin.math.sin(a) * w * k * ry * e) }, cerrar = true)
            drawPath(forma, p.sombra(SUELO).a(0.45f), style = Stroke(w * k * ry * 0.5f))
            drawPath(forma, Brush.verticalGradient(0f to lerp(lejano, p.sombra(SUELO), 0.3f), 1f to lerp(cercano, p.sombra(SUELO), 0.5f), startY = q.y - w * k * ry, endY = q.y + w * k * ry))
            drawLine(lerp(lejano, Color.White, 0.35f).a(0.55f), Offset(q.x - w * k * 0.55f, q.y - w * k * ry * 0.5f), Offset(q.x + w * k * 0.15f, q.y - w * k * ry * 0.62f), 0.5f, StrokeCap.Round)
            plano(x + w * 1.1f, d, w * 0.22f, p.luz(ColorArcontes.SAL), 0.6f)
        }
        val escama = lerp(p.luz(ColorArcontes.PEZ), ColorArcontes.LUNA, 0.6f * v.noche * v.frio)
        repeat(90) {
            val d = az.entre(3f, 4.6f); val x = az.entre(-1.6f, 0.35f)
            if (dentro(x, d)) { val q = SitioArcontes.en(x, d); drawOval(escama.a(0.45f + 0.4f * az.real()), Offset(q.x - 0.6f, q.y - 0.25f), Size(1.2f, 0.5f)) }
        }
        // Las huellas de pies descalzos: de abajo a la piedra y de la piedra a la orilla.
        for ((de, a) in listOf(Offset(-0.15f, 3.3f) to Offset(0.35f, 4.6f))) {
            var i = 0
            while (i < 6) {
                val t = i / 5f; val x = de.x + (a.x - de.x) * t + if (i % 2 == 0) -0.07f else 0.07f; val d = de.y + (a.y - de.y) * t
                val q = SitioArcontes.en(x, d); val k = SitioArcontes.porMetro(d)
                drawOval(p.sombra(SUELO).a(0.13f), Offset(q.x - 0.03f * k, q.y - 0.07f * k * SitioArcontes.OJO / d), Size(0.06f * k, 0.14f * k * SitioArcontes.OJO / d))
                i++
            }
        }
        val cuerda = suave(listOf(SitioArcontes.en(-0.35f, 3.05f), SitioArcontes.en(-0.05f, 2.98f), SitioArcontes.en(0.2f, 3.12f), SitioArcontes.en(0.3f, 3.4f), SitioArcontes.en(0.16f, 3.72f)))
        drawPath(cuerda, p.sombra(SUELO).a(0.5f), style = Stroke(2.4f, cap = StrokeCap.Round))
        drawPath(cuerda, p.medio(lerp(ColorArcontes.CANA, ColorArcontes.TIERRA, 0.6f)), style = Stroke(1.5f, cap = StrokeCap.Round))
        drawPath(cuerda, p.luz(ColorArcontes.CANA).a(0.4f), style = Stroke(0.5f, cap = StrokeCap.Round))
        if (v.noche > 0.4f) drawRect(Brush.verticalGradient(0f to Color.Transparent, 1f to ColorArcontes.LUNA.a(0.1f * v.frio), startY = 180f, endY = ALTO), Offset(0f, 180f), Size(240f, 107f), blendMode = BlendMode.Screen)
    }

    /** La crecida (desde 2031): «el lago se ha comido la orilla hasta los palos de los cañizos». */
    private fun DrawScope.crecida(v: VistaArcontes) {
        val borde = ORILLA.filter { it.y >= 128f }
        val nuevo = borde.map { Offset(it.x - (16f + (it.y - 128f) * 0.34f).coerceAtMost(62f), it.y) }
        val agua = cerrado(borde + nuevo.reversed())
        val l = v.l
        drawPath(agua, Brush.verticalGradient(0f to lerp(l.medio, l.tono(ColorArcontes.LAGO), 0.6f), 1f to lerp(l.alto, l.tono(ColorArcontes.LAGO_ORILLA), 0.5f), startY = 128f, endY = ALTO))
        drawPath(suave(nuevo), l.tono(Color.White).a(0.5f), style = Stroke(0.8f))
    }

    /** La sequía (cada verano desde 2031): el barro agrietado al aire junto a la orilla y el casco negro de una barca vieja. */
    private fun DrawScope.sequia(v: VistaArcontes) {
        val borde = ORILLA.filter { it.y >= 136f }
        val seco = borde.map { Offset(it.x + 14f + (it.y - 136f) * 0.3f, it.y) }
        val barro = cerrado(borde + seco.reversed())
        val p = v.p; val c = lerp(ColorArcontes.TIERRA, ColorArcontes.BARRO, 0.3f)
        drawPath(barro, p.arriba(c))
        clipPath(barro) {
            val az = Azar(664L)
            repeat(40) { val q = Offset(az.entre(186f, 290f), az.entre(140f, 287f)); drawLine(p.sombra(c).a(0.7f), q, q + Offset(az.entre(-7f, 7f), az.entre(-2f, 3f)), 0.5f) }
        }
        // El casco viejo, medio enterrado: el lomo negro y unas cuadernas.
        val c0 = Offset(262f, 226f)
        drawPath(cerrado(listOf(c0 + Offset(-18f, 0f), c0 + Offset(-10f, -5f), c0 + Offset(12f, -6f), c0 + Offset(20f, -1f), c0 + Offset(18f, 2f), c0 + Offset(-16f, 3f))), p.frente(ColorArcontes.BREA))
        for (i in 0 until 5) drawLine(p.medio(ColorArcontes.BREA), c0 + Offset(-10f + 6f * i, -4.5f), c0 + Offset(-11f + 6f * i, -10f + (i % 2)), 1f, StrokeCap.Round)
    }

    // ---------------------------------------------------------------- El muelle

    // El muelle, en metros como lo de delante: un espigón de basalto que sale de abajo a la derecha (de tierra, fuera del
    // cuadro) hacia el lago, de MX0 a MX1 de ancho y de MD0 a MD1 de largo; arriba a ras de la playa (z 0), el agua a AGUA_Z.
    // Entre él y la playa queda un canal de agua clara.
    private const val MX0 = 0.95f; private const val MX1 = 1.95f; private const val MD0 = 2.4f; private const val MD1 = 6.2f
    private const val AGUA_Z = -0.3f
    private const val NX = 1.15f; private const val ND = 3.3f                      // el noray

    private fun sitio(x: Float, d: Float, z: Float = 0f) = SitioArcontes.en(x, d, z)

    /** El espigón en el lienzo (la cara de arriba y la del canal): lo que no es agua aunque esté dentro del agua. */
    fun espigon(): List<Offset> = listOf(sitio(MX0, MD1, AGUA_Z), sitio(MX0, MD1), sitio(MX1, MD1), sitio(MX1, MD0), sitio(MX0, MD0, AGUA_Z))

    /**
     * El espigón: la cara de arriba, de losas con sus juntas a tresbolillo (que huyen), negra y mojada, que copia el cielo
     * hacia lo hondo; la cara del canal, de sillares, con la franja mojada y el verdín, la espuma rota al pie y su reflejo en
     * el agua; el noray con la argolla y la maroma que baja al agua, y el rollo de cuerda con el cabo que cuelga. En la
     * sequía, seco y claro, con la marca de sal donde llegaba el agua.
     */
    fun DrawScope.muelle(v: VistaArcontes) {
        val seca = EscenaArcontes.nivel(v.m) == Nivel.SEQUIA
        val piedra = if (seca) lerp(ColorArcontes.BASALTO, ColorArcontes.CALIZA, 0.15f) else ColorArcontes.BASALTO_MOJADO
        val pie = sitio(MX0, 3.5f); val p = v.pincel(pie.x, pie.y); val l = v.l; val az = Azar(6201L)
        val agua = if (seca) AGUA_Z - 0.5f else AGUA_Z
        // El agua del canal: el reflejo de la cara, oscuro y roto (de lejos a cerca, como la cara).
        if (!seca) for (j in 0 until 6) {
            val z = agua - 0.045f * (j + 1)
            drawLine(lerp(p.lado(piedra, alReves = true), l.tono(ColorArcontes.LAGO_HONDO), 0.35f + 0.1f * j).a(0.55f - 0.08f * j),
                sitio(MX0 + sin(j * 1.7f) * 0.03f, MD1, z), sitio(MX0 + sin(j * 1.7f + 1f) * 0.03f, MD0, z), 0.8f + 0.25f * j, StrokeCap.Round)
        }
        // La cara del canal, en dos hiladas de sillares.
        val cara = cerrado(listOf(sitio(MX0, MD1), sitio(MX0, MD0), sitio(MX0, MD0, agua), sitio(MX0, MD1, agua)))
        drawPath(cara, p.lado(piedra, alReves = true))
        clipPath(cara) {
            drawPath(cerrado(listOf(sitio(MX0, MD1, agua * 0.5f), sitio(MX0, MD0, agua * 0.5f), sitio(MX0, MD0, agua), sitio(MX0, MD1, agua))), p.sombra(piedra).a(0.35f))
            for (h in 0 until 2) {
                val z0 = agua * h / 2f; val z1 = agua * (h + 1) / 2f
                drawLine(p.luz(piedra).a(0.3f), sitio(MX0, MD1, z0 - 0.01f), sitio(MX0, MD0, z0 - 0.01f), 0.6f)
                drawLine(p.sombra(ColorArcontes.BREA).a(0.6f), sitio(MX0, MD1, z1), sitio(MX0, MD0, z1), 0.7f)
                var d = MD0 + 0.25f * h + az.entre(0f, 0.2f)
                while (d < MD1) { drawLine(p.sombra(ColorArcontes.BREA).a(0.55f), sitio(MX0, d, z0), sitio(MX0, d, z1), 0.6f); d += az.entre(0.45f, 0.7f) }
            }
            if (!seca) drawPath(cerrado(listOf(sitio(MX0, MD1, agua + 0.08f), sitio(MX0, MD0, agua + 0.08f), sitio(MX0, MD0, agua), sitio(MX0, MD1, agua))),
                lerp(ColorArcontes.OLIVO, ColorArcontes.BREA, 0.55f).a(0.6f))
            else drawLine(p.luz(ColorArcontes.SAL).a(0.55f), sitio(MX0, MD1, AGUA_Z), sitio(MX0, MD0, AGUA_Z), 1.2f)
        }
        if (!seca) {
            var d = MD0
            while (d < MD1) {
                val paso = az.entre(0.15f, 0.4f)
                if (az.real() > 0.3f) drawLine(l.tono(Color.White).a(0.5f * (1f - 0.6f * v.noche)), sitio(MX0 - 0.01f, d, agua), sitio(MX0 - 0.01f, d + paso, agua), 0.5f + 0.6f * (6.2f - d) / 3.8f, StrokeCap.Round)
                d += paso + az.entre(0.05f, 0.2f)
            }
        }
        // La cara de arriba: las losas, negras y mojadas, que lejos copian el cielo bajo; las juntas; los charcos; la sal.
        val arriba = cerrado(listOf(sitio(MX0, MD1), sitio(MX1, MD1), sitio(MX1, MD0), sitio(MX0, MD0)))
        val brillo = if (seca) 0.08f else 0.45f * (1f - 0.6f * v.noche)
        drawPath(arriba, Brush.verticalGradient(0f to lerp(p.arriba(piedra), if (v.noche > 0.3f) l.alto else l.bajo, brillo), 0.45f to p.arriba(piedra), 1f to p.arriba(lerp(piedra, ColorArcontes.PLOMO, 0.15f)), startY = sitio(0f, MD1).y, endY = ALTO))
        clipPath(arriba) {
            val filas = listOf(MD0, 2.95f, 3.5f, 4.1f, 4.75f, 5.45f, MD1)
            for (i in 0 until filas.size - 1) {
                drawLine(p.sombra(ColorArcontes.BREA).a(0.5f), sitio(MX0, filas[i + 1]), sitio(MX1, filas[i + 1]), 0.6f)
                var x = MX0 + if (i % 2 == 0) 0.45f else 0.75f
                while (x < MX1) { drawLine(p.sombra(ColorArcontes.BREA).a(0.5f), sitio(x, filas[i]), sitio(x, filas[i + 1]), 0.6f); x += 0.6f }
            }
            if (!seca) repeat(6) { mancha(sitio(az.entre(1.1f, 1.85f), az.entre(3.2f, 5.8f)), az.entre(3f, 7f), 0.9f, lerp(l.bajo, Color.White, 0.25f), 0.3f * (1f - 0.6f * v.noche)) }
            repeat(26) { val c = sitio(az.entre(1f, 1.9f), az.entre(2.8f, 6f)); drawOval(p.luz(ColorArcontes.SAL).a(0.5f), Offset(c.x - 0.7f, c.y - 0.25f), Size(1.4f, 0.5f)) }
            // De noche, la piedra mojada copia la luna: un brillo largo hacia lo hondo y el canto de las losas.
            if (!seca && v.noche > 0.3f) {
                val luna = v.frio * v.noche
                mancha(sitio(1.5f, 5f), 22f, 9f, lerp(ColorArcontes.LUNA, l.alto, 0.3f), 0.22f * luna)
                for (i in 1 until filas.size - 1) drawLine(ColorArcontes.LUNA.a(0.16f * luna), sitio(MX0, filas[i]) + Offset(0f, -0.5f), sitio(MX1, filas[i]) + Offset(0f, -0.5f), 0.4f)
            }
        }
        drawLine(p.luz(piedra).a(0.7f), sitio(MX0, MD1), sitio(MX0, MD0), 0.9f, StrokeCap.Round)                 // la arista del canal, gastada
        drawLine(p.luz(piedra).a(0.5f), sitio(MX0, MD1), sitio(MX1, MD1), 0.6f)                                     // el cabo del espigón
        if (v.noche > 0.3f) drawLine(ColorArcontes.LUNA.a(0.5f * v.frio * v.noche), sitio(MX0, MD1), sitio(MX0, MD0), 0.8f)
        rollo(v, p, sitio(1.32f, 4.6f), agua)
        noray(v, p, agua)
    }

    /** El noray de piedra en el espigón, con su sombra, la cintura gastada, la argolla y la maroma que baja al canal. */
    private fun DrawScope.noray(v: VistaArcontes, p: Pincel, agua: Float) {
        val pie = sitio(NX, ND); val k = porMetro(ND); val r = 0.11f * k; val h = 0.4f * k
        val ry0 = r * SitioArcontes.OJO / ND; val ry = r * (SitioArcontes.OJO - 0.4f) / ND
        val forma = cerrado(listOf(pie + Offset(-r, 0f), pie + Offset(-r * 0.86f, -h), pie + Offset(r * 0.86f, -h), pie + Offset(r, 0f)))
        val sombra = (1f - v.sombra.en(pie.x, pie.y)) * v.r.fuerza
        if (sombra > 0.03f) clipPath(cerrado(listOf(sitio(MX0, MD1), sitio(MX1, MD1), sitio(MX1, MD0), sitio(MX0, MD0)))) {
            sombraArrojada(v.r, forma, pie, lerp(ColorArcontes.BREA, ColorArcontes.LAGO_HONDO, 0.3f).a(0.45f * sombra), sitio(0f, MD1).y, sitio(0f, MD1).y)
        }
        drawOval(ColorArcontes.BREA.a(0.45f), Offset(pie.x - r * 1.25f, pie.y - ry0 * 1.1f), Size(2.5f * r, 2.2f * ry0))
        val luz = if (p.solALaDerecha) listOf(p.sombra(ColorArcontes.BASALTO), p.frente(ColorArcontes.BASALTO), p.luz(ColorArcontes.BASALTO)) else listOf(p.luz(ColorArcontes.BASALTO), p.frente(ColorArcontes.BASALTO), p.sombra(ColorArcontes.BASALTO))
        drawOval(Brush.horizontalGradient(luz, pie.x - r, pie.x + r), Offset(pie.x - r, pie.y - ry0), Size(2f * r, 2f * ry0))
        drawPath(forma, Brush.horizontalGradient(luz, pie.x - r, pie.x + r))
        drawOval(p.arriba(lerp(ColorArcontes.BASALTO, ColorArcontes.CALIZA, 0.3f)), Offset(pie.x - r * 0.86f, pie.y - h - ry), Size(1.72f * r, 2f * ry))
        drawLine(p.luz(ColorArcontes.BASALTO).a(0.45f), pie + Offset(-r * 0.88f, -h * 0.58f), pie + Offset(r * 0.88f, -h * 0.58f), 0.6f)
        drawOval(p.medio(ColorArcontes.PLOMO), Offset(pie.x - r * 0.75f, pie.y - h * 0.5f), Size(r * 0.7f, r * 1f), style = Stroke(0.9f))
        if (v.noche > 0.3f) drawLine(ColorArcontes.LUNA.a(0.45f * v.frio * v.noche), pie + Offset(-r * 0.86f, -h), pie + Offset(-r, 0f), 0.7f)
        val de = pie + Offset(-r * 0.85f, -h * 0.6f); val fin = sitio(MX0 - 0.3f, 3.7f, agua)
        val maroma = Path().apply { moveTo(de.x, de.y); cubicTo(de.x - 12f, de.y + 2f, fin.x + 10f, fin.y - 14f, fin.x, fin.y) }
        drawPath(maroma, p.medio(lerp(ColorArcontes.CANA, ColorArcontes.TIERRA, 0.5f)), style = Stroke(1.6f, cap = StrokeCap.Round))
        drawPath(maroma, p.luz(ColorArcontes.CANA).a(0.5f), style = Stroke(0.5f, cap = StrokeCap.Round))
        if (!seca(v)) drawOval(v.l.tono(Color.White).a(0.4f * (1f - 0.6f * v.noche)), Offset(fin.x - 3f, fin.y - 0.6f), Size(6f, 1.2f), style = Stroke(0.5f))
    }

    private fun seca(v: VistaArcontes) = EscenaArcontes.nivel(v.m) == Nivel.SEQUIA

    /** El rollo de cuerda en el espigón, con el cabo que cuelga por la cara del canal hasta el agua. */
    private fun DrawScope.rollo(v: VistaArcontes, p: Pincel, c: Offset, agua: Float) {
        val d = 4.6f; val k = porMetro(d); val aplasta = SitioArcontes.OJO / d
        val soga = lerp(ColorArcontes.CANA, ColorArcontes.TIERRA, 0.45f)
        drawOval(ColorArcontes.BREA.a(0.45f), Offset(c.x - 0.27f * k, c.y - 0.27f * k * aplasta), Size(0.54f * k, 0.54f * k * aplasta))
        val cabo = suave(listOf(c + Offset(-0.22f * k, 0.02f * k), sitio(MX0 + 0.02f, d - 0.12f), sitio(MX0 - 0.01f, d - 0.16f, -0.12f), sitio(MX0 - 0.03f, d - 0.2f, agua)))
        drawPath(cabo, p.medio(soga), style = Stroke(0.035f * k, cap = StrokeCap.Round))
        for (i in 0 until 5) {
            val rx = (0.25f - i * 0.035f) * k; val ry = rx * aplasta; val y = c.y - (0.02f + i * 0.025f) * k
            drawOval(p.medio(soga), Offset(c.x - rx, y - ry), Size(2f * rx, 2f * ry), style = Stroke(0.04f * k))
            drawArc(p.luz(soga).a(0.75f), 200f, 110f, false, Offset(c.x - rx, y - ry), Size(2f * rx, 2f * ry), style = Stroke(0.012f * k))
        }
        if (v.noche > 0.3f) drawArc(ColorArcontes.LUNA.a(0.4f * v.frio * v.noche), 200f, 110f, false, Offset(c.x - 0.25f * k, c.y - 0.02f * k - 0.25f * k * aplasta), Size(0.5f * k, 0.5f * k * aplasta), style = Stroke(0.6f))
    }
}
