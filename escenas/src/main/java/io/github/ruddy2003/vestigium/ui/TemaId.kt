package io.github.ruddy2003.vestigium.ui

// Las épocas y los temas, tal cual estaban en `ui/Tema.kt` (que sigue en :app). Viven en el módulo :escenas desde que la
// app se partió en módulos (30 nov 2026), porque el dibujo de los cuadros elige su escena, su banderita y el pelaje del
// gato por tema. Mismo paquete y mismos nombres: lo que se guarda (el id de cada tema) no cambia.

/**
 * Las épocas en que se agrupan los temas en el selector y en las fichas de la rotación (plan de diseño, lote 8e).
 * Solo ordenan la lista: no se guardan.
 */
enum class Epoca(val nombre: String) {
    /** Básico: el tema sin diseño, a propósito (va primero en el selector). */
    SIN_EPOCA("Sin diseño"),
    ANTIGUEDAD("Prehistoria y Antigüedad"),
    EDAD_MEDIA("Edad Media"),
    EDAD_MODERNA("Edad Moderna"),
    CONTEMPORANEA("Siglos XIX a XXI"),
    FUTURO("Futuro"),
    FANTASIA("Fantasía"),
}

/**
 * Los temas. Terminal (id «ciber») solo existe en oscuro. El orden de la lista es el del selector dentro de cada [Epoca].
 * [conCaras]: el tema tiene dos caras ([Cara]) que decide la hora, aparte del claro y el oscuro (ver `CaraTema.kt`).
 * [conIntensidad]: el tema lee la intensidad de los consumos en curso ([Intensidad]). Hoy, las dos solo en Psicodelia.
 */
enum class TemaId(val id: String, val nombre: String, val descripcion: String, val epoca: Epoca, val soloOscuro: Boolean = false,
                  val conCaras: Boolean = false, val conIntensidad: Boolean = false) {
    ROMANO("romano", "Romano", "Mármol, pórfido y oro. Títulos en latín, fechas romanas, corona de laurel.", Epoca.ANTIGUEDAD),
    URBE("urbe", "Roma", "La Roma de hoy, en capas: placas de mármol en las esquinas, ocre y travertino, cúpulas, fuentes y motonetas entre las ruinas. Fecha en italiano con el año de la fundación, y los rioni.", Epoca.CONTEMPORANEA),
    CIBER("ciber", "Terminal", "Pura consola: cian sobre negro, cursor parpadeante, ASCII y volcados de memoria. Todo en código. Solo oscuro.", Epoca.CONTEMPORANEA, soloOscuro = true),
    NEON("neon", "Ciudad neón", "Los niveles bajos de una megaciudad: letreros de neón entre el vapor, puestos de comida y callejones. Magenta, ámbar y verde de sodio. Solo oscuro.", Epoca.FUTURO, soloOscuro = true),
    HELENO("heleno", "Helénico", "Púrpura macedonio, oro y azul del Egeo. Títulos en griego, el sol de Vergina.", Epoca.ANTIGUEDAD),
    /** Egipto faraónico. Su id «egipto» coincide con el de una vida de `OtrasVidas.BASE` (Ipy): son espacios de nombres distintos (`TemaId` frente a `porId`) y no chocan. */
    EGIPTO("egipto", "Egipto", "Papiro, lapislázuli, oro y cornalina. El ojo protector, cartuchos, numerales jeroglíficos y el año civil de tres estaciones.", Epoca.ANTIGUEDAD),
    MEDIEVAL("medieval", "Scriptorium", "Pergamino, tinta y pan de oro. Letra gótica, capitulares en rojo, numerales de copista.", Epoca.EDAD_MEDIA),
    TEMPLARIO("templario", "Templario", "Cota de malla, sobreveste blanca con la cruz roja y un castillo de frontera entre la arena. Calendario juliano y vigilias de la noche.", Epoca.EDAD_MEDIA),
    DISTOPIA("distopia", "Distopía", "Gris de ministerio y rojo de cartel. Cada día es un expediente y un ojo lo mira todo.", Epoca.FUTURO),
    REFUGIO("refugio", "Refugio", "Optimismo atómico de día, fósforo verde de noche. La vida bajo tierra, en orden.", Epoca.FUTURO),
    ORDEN("orden", "Orden", "Acero, carmesí y latón. Caballeros que custodian el saber técnico. Letra de estarcido.", Epoca.FUTURO),
    VAPOR("vapor", "Vapor victoriano", "Latón, engranes y planos de patente; ladrillo, hollín y la luz del gas de alumbrado. Cada día es un tren del horario, con la hora del ferrocarril, y los números se leen en el manómetro.", Epoca.CONTEMPORANEA),
    LABORATORIO("laboratorio", "Laboratorio", "Blanco clínico, cian y violeta. Un laboratorio silencioso donde todo se mide.", Epoca.FUTURO),
    COLONOS("colonos", "Colonos", "Papel de gaceta, azul marino y ladrillo. Vecinos que reconstruyen su pueblo.", Epoca.FUTURO),
    NAPOLEON("napoleon", "Napoleónico", "El Imperio (1804–1815): azul imperial, oro y carmesí, letra Didot. Boletines de la Grande Armée y fechas en francés.", Epoca.CONTEMPORANEA),
    DECO("deco", "Art déco", "Los años veinte: laca negra, oro y marfil, abanicos de rayos, rascacielos y trasatlánticos. Cada día es un pasaje de barco y los números suben en escalones.", Epoca.CONTEMPORANEA),
    BOTANICO("botanico", "Botánico", "El cuaderno de un naturalista viajero: escarabajos clavados con alfiler, hileras de hormigas y helechos a tinta sepia, verde musgo y óxido. Fecha según la estación.", Epoca.CONTEMPORANEA),
    RUINAS("ruinas", "Ciudad verde", "Una ciudad que el bosque recuperó: hormigón agrietado, hiedra, musgo y óxido. Los días se cuentan desde el silencio, con la letra de una máquina de escribir rescatada.", Epoca.FUTURO),
    NAVIDAD("navidad", "Navidad", "Rojo, verde pino y oro, con nieve. Cartas junto al fuego y la cuenta hacia el 25 de diciembre.", Epoca.CONTEMPORANEA),
    SEDA("seda", "Ruta de la Seda", "Seda, lapislázuli, cinabrio y oro. Monedas con agujero, caravanas y números chinos.", Epoca.EDAD_MEDIA),
    /** Japón Edo. Ojo: el id «edo» coincide con el de una vida de `OtrasVidas.BASE` (Kichizō); son espacios de nombres distintos (`TemaId.id` frente a `porId`), no chocan. */
    EDO("edo", "Japón Edo", "Washi, tinta sumi, índigo y el bermellón del sello. Las 72 microestaciones, meses de la luna y un camino real de posta en posta.", Epoca.EDAD_MODERNA),
    GOTICO("gotico", "Gótico", "Una capilla de vitrales: azul de bóveda con estrellas de oro, cristal rubí y zafiro, letra textura. Horas canónicas.", Epoca.EDAD_MEDIA),
    ARCANO("arcano", "Horror cósmico", "Un archivo de pueblo costero: papel manchado, tinta verde-negra, sellos y un faro en la niebla. Fecha por la fase de la luna; los números, tachados y corregidos.", Epoca.FANTASIA),
    ESPACIO("espacio", "Espacio", "Estrellas, nebulosas y la sala de control. Fecha en día juliano, como en los observatorios.", Epoca.FUTURO),
    ABISMO("abismo", "Abismo", "La bajada de un batiscafo: de día, el azul de la zona iluminada; de noche, la zona abisal y su luz viva. Sonar, medusas y la racha en metros de profundidad.", Epoca.CONTEMPORANEA),
    ANDALUS("andalus", "Al-Ándalus", "Yeserías, azulejos de lazo y oro de la Alhambra. Títulos en árabe y fecha del calendario hégira.", Epoca.EDAD_MEDIA),
    MESO("meso", "Mesoamérica", "Un códice pintado en papel amate: jade, cinabrio y azul maya. El glifo del día, la cuenta larga, el tzolk'in y el haab, y números de puntos y barras.", Epoca.ANTIGUEDAD),
    MONGOL("mongol", "Mongol", "El Cielo Azul Eterno, fieltro y oro de la estepa. Títulos en mongol y el año del animal.", Epoca.EDAD_MEDIA),
    RENACIMIENTO("renacimiento", "Renacimiento", "Los cuadernos de Leonardo: tinta sepia, sanguina y trazos de construcción. Títulos en italiano.", Epoca.EDAD_MODERNA),
    PIRATA("pirata", "Pirata", "Carta náutica, brea, lona y latón, en sepia sobre pergamino húmedo. Cada día es una singladura de la bitácora y las horas se cuentan por campanadas.", Epoca.EDAD_MODERNA),
    URSS("urss", "Soviético", "Rojo, negro y papel de cartel, en estilo constructivista. Planes quinquenales y meses en ruso.", Epoca.CONTEMPORANEA),
    REVOLUCION("revolucion", "Revolución francesa", "Papel de cartel, tinta y la escarapela azul, blanca y roja. Cuadernos de quejas, el árbol de la libertad y el calendario republicano.", Epoca.EDAD_MODERNA),
    ANTIGUAS("antiguas", "Tierras Antiguas", "Salones de piedra, runas inventadas, mapas y gemas. Una compañía que cruza aldeas, bosques, montañas y minas, contando el tiempo por lunas.", Epoca.FANTASIA),
    CUEVA("cueva", "Prehistoria", "Ocre, carbón y caliza: manos en negativo y bisontes en la pared de una cueva. Las lunas se cuentan desde el primer registro y los números son muescas en un hueso.", Epoca.ANTIGUEDAD),
    FRENTE("frente", "Frente exterior", "Una red clandestina contra el Directorio, entre mundos ocupados: consolas color hueso, pantallas de radar y pilotos ámbar de los años setenta. Cada día es una operación con su nombre en clave y su ventana de transmisión.", Epoca.FUTURO),
    ARCONTES("arcontes", "Arcontes", "Galilea en el siglo I, vivida por un iniciado que cree el mito gnóstico: el mundo visible es una cárcel dorada, siete arcontes guardan las esferas y la luz verdadera se asoma por las grietas. Cada día es uno de los 365 cielos de Basílides.", Epoca.FANTASIA),
    GALIA("galia", "Galia", "La Galia del 52 a. C., el año del levantamiento de Vercingétorix: el oppidum en su colina, el robledal sagrado, el oro de los torques y el humo; de noche, las hogueras y, al fondo, las del campamento romano. Los días se cuentan por noches.", Epoca.ANTIGUEDAD),
    NOUVEAU("nouveau", "Art nouveau", "París hacia 1900, cuando el hierro, el vidrio y la luz eléctrica aprendieron a parecer plantas: papel crema, verde salvia, iris violeta y oro pálido; de noche, los escaparates, las lámparas de vidrio y el verde de los cafés. Cada día trae su flor y lo que significa.", Epoca.CONTEMPORANEA),
    PSICODELIA("psicodelia", "Psicodelia", "San Francisco a fines de los sesenta, con dos caras. De día, la ciudad como en una foto vieja: casas victorianas grises, cables del trolebús, niebla, naranja quemado y café. De noche, el cartel de concierto: tres tintas planas sobre papel crema o sobre negro, rayos que ondulan y letras de bloque. Con un consumo anotado en curso, el cartel sale también de día y sube de color. Cada día es un disco, con su lado A y su lado B.", Epoca.CONTEMPORANEA,
        conCaras = true, conIntensidad = true),
    /**
     * Básico: sin diseño, a propósito, para probar la app de forma más fluida. Material 3 limpio: grises con un acento azul
     * ([PaletaBasica]), la letra del sistema, esquinas estándar, nombres y fechas en español normal, sin emblema, sin fondo
     * vivo, sin partículas y sin sonidos propios. Queda fuera de la rotación diaria ([sinDiseno]).
     */
    BASICO("basico", "Básico", "Sin diseño: grises neutros con un acento azul, la letra del sistema y los nombres de siempre. Para probar la app sin adornos.", Epoca.SIN_EPOCA, false);

    /**
     * El tema sin diseño (Básico): no entra en la rotación diaria, no muestra presentación ni lluvia de celebración y su
     * emblema no se anima. Se lee de la época, no de una comparación con el tema.
     */
    val sinDiseno: Boolean get() = epoca == Epoca.SIN_EPOCA
}
