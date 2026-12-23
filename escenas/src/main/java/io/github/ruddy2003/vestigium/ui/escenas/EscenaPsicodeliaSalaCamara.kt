package io.github.ruddy2003.vestigium.ui.escenas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * La paleta de la sala de baile, corta y escrita aquí entera. La sala tiene **su color propio, oscuro y cálido**: madera, rojo de
 * ladrillo en sombra y algún dorado que pesca la luz. El color lo ponen las luces, y solo donde caen: en la pared, el **magenta** con el
 * corazón **bermellón** y la otra célula **ultramar**, con el **amarillo verdoso del aceite** en lo más chico; en el escenario, un foco
 * **azul** y otro **ámbar**; en la mesa, el **blanco tibio** de la platina, que es lo más claro del cuadro.
 */
internal object ColorSala {
    // Lo que da luz
    val PLATINA = Color(0xFFFFE7BD)
    val DE_LA_PARED = Color(0xFFE0559A)
    /** Lo que sube de la pista: la luz de la pared en el suelo encerado y en el aire tibio de tanta gente. */
    val DE_LA_PISTA = Color(0xFFE85C72)
    val FOCO_FRIO = Color(0xFF6C9CFF)
    val FOCO_CALIDO = Color(0xFFFFAE58)
    val DE_SALA = Color(0xFFFFB469)
    val PILOTO = Color(0xFFFF4A3A)
    val LUZ_NEGRA = Color(0xFFA06CFF)
    // La sala
    val PENUMBRA = Color(0xFF6A5148)
    val PARED = Color(0xFF6E3A32)
    val TECHO = Color(0xFF4A302A)
    val ZOCALO = Color(0xFF55321F)
    val DORADO = Color(0xFFCB9850)
    val BARNIZ = Color(0xFF9A6238)
    val TABLAS = Color(0xFF6B564C)
    val TARIMA = Color(0xFF8C6A4C)
    val NAVE = Color(0xFF5E5A58)
    // El escenario y la mesa
    val APARATO = Color(0xFF3A3638)
    val TELA = Color(0xFF7E746C)
    val METAL = Color(0xFFB4BAC0)
    val PLATILLO = Color(0xFFD8B25A)
    val PARCHE = Color(0xFFE6DDCC)
    /** El hule que cubre la mesa: verde oscuro, gastado y con manchas. */
    val HULE = Color(0xFF50564A)
    val PROYECTOR = Color(0xFF7F8A84)
    val MADERA = Color(0xFFA47E58)
    val VIDRIO = Color(0xFFBFD2D0)
    // La ropa
    val ANTE = Color(0xFFC08A4C)
    val MARINO = Color(0xFF3F5078)
    val GRANATE = Color(0xFF9A3E4E)
    val OLIVA = Color(0xFF7E8A52)
    val BUFANDA = Color(0xFFE9C65C)
    val FIELTRO = Color(0xFF5A463C)
    /** Para la noche de tinta, lo que ha de ir en la plancha magenta y en la ultramar ([TintaSala.plancha]). */
    val EN_MAGENTA = Color(0xFFC890B0)
    val EN_ULTRAMAR = Color(0xFF8090C8)
    // Los tintes de la mesa, en el orden de los frascos
    val ROJO = Color(0xFFE2408E)
    val VERDE = Color(0xFF5DB08A)
    val AZUL = Color(0xFF5E6CF0)
    val NARANJA = Color(0xFFF26B3C)
    /** El amarillo verdoso del aceite: lo único que se acerca al limón de la luz negra, y siempre en poca superficie. */
    val ACEITE = Color(0xFFD6E27A)
}

/**
 * Desde dónde se mira la sala **[Diseño propio]**: de pie en la tarima de las luces, en la galería del fondo, detrás y a la izquierda de
 * la mesa, con los ojos a [OJO] metros de las tablas de la galería (la tarima levanta [TARIMA]). Se mira **desde lo alto**: la barandilla
 * queda por debajo de los ojos y, más allá, la sala baja hasta la pista.
 *
 * Los ejes son los de la sala, en metros: x hacia la derecha a lo largo de la pared de enfrente, y hacia arriba desde las tablas de la
 * galería, z hacia esa pared. Se mira girado [RUMBO] grados a la izquierda, hacia el rincón del escenario: la pared de la proyección queda
 * en tres cuartos y se aleja hacia la izquierda.
 *
 * Que la galería fuera una L por dos de los lados y que el escenario estuviera en alto, en un rincón, consta (ver el informe de la
 * tanda); las distancias son las de un salón de ese tamaño. **[Aproximación]**
 */
internal object CamaraSala {
    const val H = 82f
    const val F = 300f
    const val CX = 190f
    const val OJO = 2.05f
    private const val RUMBO = 20.0
    private val SEN = sin(Math.toRadians(RUMBO)).toFloat()
    private val COS = cos(Math.toRadians(RUMBO)).toFloat()

    fun hondo(w: V3): Float = (w.z * COS - w.x * SEN)
    fun p(w: V3): Offset { val z = hondo(w).coerceAtLeast(0.3f); return Offset(CX + F * (w.x * COS + w.z * SEN) / z, H + F * (OJO - w.y) / z) }
    fun p(x: Float, y: Float, z: Float): Offset = p(V3(x, y, z))
    /** Cuántas unidades del lienzo mide un metro en [w]. */
    fun k(w: V3): Float = F / hondo(w).coerceAtLeast(0.3f)
    /** El punto de altura [y] que cae en [q]. */
    fun suelo(q: Offset, y: Float = 0f): V3 {
        val z = F * (OJO - y) / (q.y - H).coerceAtLeast(20f); val x = (q.x - CX) * z / F
        return V3(x * COS - z * SEN, y, x * SEN + z * COS)
    }
    fun seVe(a: V3, n: V3): Boolean = n.x * -a.x + n.y * (OJO - a.y) + n.z * -a.z > 0f

    fun porPunto(a: V3, b: V3) = a.x * b.x + a.y * b.y + a.z * b.z
    fun largo(a: V3) = sqrt(porPunto(a, a))
    fun unidad(a: V3): V3 = a * (1f / largo(a).coerceAtLeast(1e-5f))

    /** Lo que levanta la tarima de las luces sobre las tablas de la galería: el cuento la pone «al fondo, en una tarima». */
    const val TARIMA = 0.28f

    val ATRAS = V3(0f, 0f, -1f)
    val DERECHA = V3(1f, 0f, 0f)
    val IZQUIERDA = V3(-1f, 0f, 0f)
    val ARRIBA = V3(0f, 1f, 0f)
    val ABAJO = V3(0f, -1f, 0f)
}

/** Las medidas de la sala de alrededor, en metros: la de la calle Sutter o, desde que cierra, una de las que quedan, más grande y más pelada. */
internal class RecintoSala(val otra: Boolean) {
    /** La pared de la proyección, la del fondo del escenario, el techo y la pista, un piso más abajo que la galería. */
    val pared = if (otra) 24f else 16f
    val fondo = if (otra) -15f else -11f
    val techo = if (otra) 8f else 5.6f
    val pista = if (otra) -4f else -3f
    /** El escenario: el rincón que ocupa y su altura. */
    val tablado = if (otra) -2.6f else -1.75f
    val escX = if (otra) -7.5f else -5.4f
    val escZ = if (otra) 17.5f else 11.6f
    /** La puerta de la salida, en la pared larga, bajo el haz, entre los dos redondeles. */
    val puerta = if (otra) -1.2f else -0.65f
    /** La barandilla, al borde de la galería. */
    val borde = 3.55f
    val pasamanos = 0.9f
    /** Lo que se acorta el escenario visto desde aquí: para el grueso de los palos. */
    val medio: V3 get() = V3((fondo + escX) / 2f, tablado, (escZ + pared) / 2f)
}
