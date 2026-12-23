# Guía de arte de las escenas de «Otras vidas»

_Creada el 11 nov 2026, al cerrar la tanda P4a. Recoge lo que el autor decidió ese día sobre el aspecto del cuadro, después de ver el primer paisaje de Helénico y pedir que se rehiciera. **Toda sesión que dibuje o cambie una escena lee esta guía entera antes de empezar** (P4b, las tandas S y las S chicas de cada año)._

## 0. Cómo se usa

- **La vara de calidad es el cuadro de Helénico** (`ui/escenas/EscenaHeleno.kt`), tal como está en el código, **como piso, no como techo** (el autor, 15 nov 2026): una escena nueva no puede verse más pobre que Helénico en ningún punto, pero Helénico «se queda corto en algunas cosas que los otros temas hacen muy bien». **El nivel a alcanzar en cada aspecto es el del cuadro aprobado que mejor lo hace** (sección 2 bis).
  - Su imagen de referencia: `docs/diseno/escenas/referencia_heleno.jpg` (5 de mayo de 2027 a las 7:00, las 13:00 y las 21:00, dibujado con el arnés).
  - **Aprobadas también por el autor** (12 nov 2026), y por eso ejemplos válidos de su tipo: Gótico, otro exterior con sol (`referencia_gotico.jpg`, 10 de mayo de 2027), y Ciudad neón, la escena siempre de noche (`referencia_neon.jpg`: arriba Amaru el 5 de mayo de 2027 a las 7:00, 13:00 y 21:00; abajo Kei el 6 de mayo a las 7:00, 17:00 y 21:00). La vara sigue siendo Helénico.
  - Una escena nueva está terminada cuando, puesta al lado de esa imagen, **no se ve más pobre en ningún punto**: ni más vacía, ni más lisa, ni más plana, ni con las cosas más chicas.
- **La escena llana (`EscenaPlana.kt`) no es la vara.** Sirve para copiar el orden de las capas y ver cómo se lee el momento. Su dibujo es mucho más simple que el que se pide.
- **Las reglas de la sección 2 son obligatorias.** Lo que cambia de un tema a otro es cómo se cumplen (sección 5), no si se cumplen.
- **Si un tema no puede cumplir una regla al pie de la letra** (no tiene cielo, o sol, o agua), se cumple su propósito con lo que el tema sí tiene. Nunca se quita la regla sin poner algo en su lugar. Qué se cambió y por qué va en el informe de la tanda.
- **Si la guía y el código de Helénico no coinciden,** manda el código y se corrige la guía en el mismo PR.
- Esta guía es de **aspecto**. Es la decisión 20 del plan (`docs/plan_historia_y_escenas.md`). Qué cuenta cada escena lo dice ese plan (sección 3.3 y decisiones 8 y 18) y el comentario del calendario de cada personaje.
- **Dónde está el código (desde el 30 nov 2026, cuando la app se partió en módulos).** Las rutas cortas de esta guía (`ui/escenas/…`, `vidas/…`) son dentro del paquete:
  - el dibujo es el módulo `:escenas`: `escenas/src/main/java/io/github/ruddy2003/vestigium/ui/escenas/` (con `paisaje/`), y `TemaId` y `Epoca` en `base/src/main/java/io/github/ruddy2003/vestigium/ui/TemaId.kt` (estaban en `:escenas` hasta la fase 2 de los módulos, dic 2026; `:escenas` depende de `:base`); sus pruebas de JUnit, en `escenas/src/test/java/io/github/ruddy2003/vestigium/`;
  - las vidas (calendarios, cuentos y `data/OtrasVidas.kt`) son el módulo `:vidas`: `vidas/src/main/java/io/github/ruddy2003/vestigium/`;
  - en `app/src/main/java/io/github/ruddy2003/vestigium/ui/escenas/` se quedaron, en el mismo paquete, lo de pantalla y el gato que se porta: `CuadroDelDia.kt`, `CuadroCompleto.kt`, `AmbienteCuadro.kt`, `CuentoReglas.kt`, `GatoCuadro.kt` y `VistaEscena.kt` (usan el gato de la app, la configuración o Android);
  - una escena nueva va en `:escenas` y solo puede usar lo de su módulo, `:vidas` y Compose: nada de la app. Si algo de la app le hace falta, se avisa antes de cortar.

## 1. El estilo

**Gouache.** **[Diseño propio]**: el autor lo escogió entre tres variantes (gouache, acuarela y estampa).

- Formas de color opaco, con el borde limpio, como pintadas con pincel plano.
- La luz viene de un lado y todo arroja sombra.
- Pocos colores, que se llevan entre sí.
- Un grano fino de papel encima.

**Lo que no es:**
- **No es acuarela:** nada de manchas aguadas ni bordes que se corren.
- **No es estampa:** nada de contornos de tinta ni de planos de un solo color sin matiz.
- **No es ilustración de catálogo:** nada iluminado igual por todos lados, ni cosas sueltas puestas en fila.
- Sin contornos negros. Sin personas. Sin texto.

## 2. Las diez reglas

Cada una nació de un defecto que el autor señaló en el primer cuadro. La columna «Se comprueba» dice qué mirar en la hoja del arnés.

| # | Regla | El defecto que corrige (palabras del autor) | Se comprueba |
|---|---|---|---|
| 1 | La luz tiene dirección | «Nada proyecta sombra y todo está iluminado igual» | A las 7:00 y a las 13:00 las sombras tienen distinto largo y caen hacia el lado contrario al sol. Cada cuerpo tiene un lado claro y otro en sombra |
| 2 | El cielo tiene vida | «Es un degradado liso con la misma nube en el mismo sitio» | Dos días despejados seguidos no traen las mismas nubes. Algo enmarca el cuadro por arriba |
| 3 | La paleta es corta y va junta | «Colores de fábrica: el cielo y el mar son casi el mismo azul primario» | No hay azul puro ni colores saturados que no se repitan en otra parte del cuadro. La luz es blanca y cálida; las sombras, azul violeta |
| 4 | La superficie grande tiene profundidad | «El agua es plana: un solo color con rayitas, casi sin reflejos» | El agua cambia de color de lejos a cerca, refleja lo que tiene encima y se aclara en la orilla |
| 5 | El primer plano es un sitio, no una repisa | «Objetos pequeños, alineados y separados»; «que no se vean puestos para la foto, sino como elementos del entorno» | Las cosas son grandes, se tapan unas a otras, están a distintas profundidades y tienen señales de uso |
| 6 | Algo cruza las franjas | «Tres franjas horizontales sin nada que las cruce ni enmarque» | Al menos dos cosas verticales o diagonales atraviesan el cielo, el plano medio y el primer plano |
| 7 | Nada es liso | «No hay grano ni textura» | Las superficies grandes tienen desgaste, vetas o manchas, y el grano cubre toda la parte quieta |
| 8 | La noche está al nivel del día | «También mejora la noche» | A las 21:00 se distinguen las formas y los volúmenes, no solo siluetas. Lo encendido alumbra lo que tiene cerca |
| 9 | Los bordes son naturales | «El borde de la costa es muy lineal»; «es pasto que pasa directo a agua» | Ninguna orilla, loma o camino es una curva lisa. Entre dos materiales hay una franja de paso |
| 10 | Lo lejano tiene profundidad | «El pueblo se ve muy plano, muy pegado al suelo» | Lo que está lejos tiene poco detalle, pero varias filas, lado de luz y de sombra, y algo delante y detrás |

### Regla 1. La luz tiene dirección

- **De dónde viene:** `Rayo(luces)`, en `paisaje/Sombras.kt`. Se crea una vez al empezar la parte quieta y se pasa a todo lo que tenga volumen.
  - **[Aproximación]**: el sol se dibuja dentro del cuadro, pero la luz entra de lado y un poco desde delante. Con el sol de frente todo quedaría a contraluz.
- **Sombras arrojadas:** dentro de `capaSombra(rayo) { c -> … }`. Oscurecen lo que tienen debajo una sola vez, aunque se encimen.
  - De algo que está de pie: `sombraArrojada(rayo, silueta, pie, c, suelo, paredArriba)`. Se tumba en el suelo y sube por la pared de detrás.
  - De un follaje, una parra o un toldo calado: `sombraDeFollaje`. Es una masa con claros por donde pasa el sol.
  - De lo lejano o lo muy pequeño: un óvalo corto basta (ver `sombraCorta` en Helénico).
- **Lado de luz y de sombra:**
  - cuerpos redondos (vasijas, troncos, cestos, columnas): `volumen`;
  - cuerpos de caras planas (casas, muros, cajas): la cara que mira a la luz, más clara y cálida; la otra, con `mult(color, rayo.color, …)`;
  - montes e islas: `monte` ya lo hace.
- **Lo que falla si se olvida:**
  - Un árbol no recibe la sombra de su propia copa en el tronco: queda una mancha oscura. En Helénico el tronco va con `bajoElFollaje = false`.
  - Una sombra de follaje hecha con manchas sueltas parece piel de vaca. Tiene que ser una masa con huecos.
  - De noche, con el cielo cubierto o en un eclipse no hay sombras arrojadas. Ese día la forma la dan `volumen` y el contraste entre claros y oscuros: hay que mirar también una hoja con lluvia.

### Regla 2. El cielo tiene vida

- `cielo(luces, horizonte, semilla)` con la semilla del día: trae pinceladas y calima.
- `nubes(…)` escoge con la semilla del día una de cuatro formaciones del cielo despejado (borregos, torres, velos, calima), además de las del mal tiempo.
- **El marco de arriba** es de la escena, no de la biblioteca: algo cercano que entra por un lado y cubre parte del cielo. En Helénico es la copa del olivo.
  - No debe tapar el sol de las 7:00 ni la luna de las 21:00. **Pendiente en Helénico:** una rama tapa media luna a las 21:00.
  - Tampoco debe tapar la banderita (arriba a la izquierda, 26 × 40 unidades, a 14 del borde).
- **Lo que falla si se olvida:**
  - Nubes hechas de círculos sueltos parecen palomitas. Van en pisos, con el relleno macizo y la base plana.
  - Hojas claras y grandes repartidas al azar parecen confeti. Van chicas, siguiendo cada ramilla, sobre una masa oscura; las claras, solo en el fleco.
  - Un árbol hecho con una bola sobre un palo parece una paleta. Las hojas grandes se dibujan una por una (ver `hojaDeHiguera`).

### Regla 3. La paleta es corta y va junta

- **El cielo es de todos:** sale de los 12 instantes de `HITOS`, en `paisaje/Luces.kt`. De día es un azul verdoso apagado que baja a crema en el horizonte.
- **Cada escena escribe su paleta al principio del archivo:** de 12 a 18 colores con nombre (en Helénico, `MARMOL`, `TERRACOTA`, `EGEO`…). Los colores sueltos dentro del dibujo son variaciones de esos.
- **Luz cálida, sombra fría.** El lado de la luz tira a crema; el de la sombra, a azul violeta (`rayo.color`). Nunca se oscurece con negro ni con gris.
- **Los colores se repiten.** El de un tejado vuelve en una vasija; el del agua, en una sombra. Un color que aparece una sola vez se nota como un pegote.
- **El agua no usa el azul del cielo:** `MAR`, `MAR_HONDO` y `MAR_ORILLA` son turquesas, y cada escena puede pasar los suyos a `agua`.
- **Todo color pasa por `luces.tono`,** menos lo que da luz propia.

### Regla 4. La superficie grande tiene profundidad

Con agua:
- `agua`: honda y oscura lejos, clara cerca, con rachas de viento, calmas y rizos curvos.
- `bajio` y espuma en cada orilla.
- `reflejoRoto` debajo de **todo** lo que toca el agua o está en su borde: naves, muelles, casas, peñas, la costa.
- `estela`: la calle de luz del sol bajo o de la luna.
- En la parte viva, `destellos` y el `reflejo` de cada luz encendida.

Sin agua, ver la sección 5: la regla pasa a la superficie más grande que tenga el cuadro.

### Regla 5. El primer plano es un sitio, no una repisa

- **Tamaño.** En Helénico el primer plano empieza a los tres cuartos del alto (y = 218 de 285). La tinaja mide unas 60 unidades de alto, una quinta parte del cuadro; las ánforas, de 40 a 46; el banco, 90 de ancho.
- **Se enciman.** Cada cosa tapa un poco a otra. Se ordenan por dónde pisan (`sortedBy { pie.y }`) y se pintan de atrás adelante.
- **Están donde las dejaría alguien:** arrimadas al muro, apoyadas, colgadas, ladeadas. No en fila, no centradas, no a la misma distancia.
- **A distintas profundidades:** unas contra el muro, otras en medio del suelo, alguna cortada por el borde del cuadro.
- **Con uso:** desconchones, chorreras, zócalo comido, marcas de torno, salitre, hojas caídas.
- **El patrón de Helénico** (`patio`, `Cosa`): cada cosa es una silueta, un pie y una función que la pinta. Con eso salen, en este orden:
  1. el muro y el suelo;
  2. una capa de sombras: la de cada cosa y la del follaje sobre el muro y el suelo;
  3. las cosas;
  4. otra capa, más tenue, con la sombra del follaje recortada sobre cada cosa.
- **El objeto del día** va en un sitio fijo y bien a la vista, pero no aislado. En Helénico, nueve van sobre el banco; el remo, apoyado; la red y el manto, colgados.
- **Queda suelo libre para el gato:** un tramo de suelo sin estorbos, de al menos 110 unidades de largo, y un sitio alto (las anclas `SUELO` y `MIRADOR`). El gato mide unas 43 unidades de largo y otras tantas de alto, camina por delante de todo y tapa lo que tiene detrás: conviene que el objeto del día no quede justo en su camino.
- **Las anclas del gato** (`EscenaVida.anclas`): `SUELO`; `MIRADOR`, un sitio alto donde quepa sentado sin que nada de delante lo tape; `OBJETO`, donde está el objeto del día; `ABRIGO`, donde se guarece; `FUEGO`, solo si está encendido, con `x` donde se echa el gato y `hasta` donde está la lumbre; `ADORNO`, solo en fiesta. Hay que mirar al gato en cada una dentro de la escena.
- **Lo que hay plantado en el suelo del gato** (`EscenaVida.estorbos`): la `x` de cada cosa que está en su tramo de suelo y no es un ancla (un brasero, un hogar, un poste), **también cuando el fuego está apagado.** Cuando el gato no se anima (animaciones apagadas, ahorro de energía, capturas) se sienta en el sitio más despejado, lejos de eso, del fuego y del objeto del día. Sin esto queda sentado encima: pasó con el brasero de Helénico.
- **El gato recibe la luz de la escena.** Con sol no hay que hacer nada. Si la luz es propia (focos, un interior), la escena cambia `luzDelGato`, como hace `EscenaNeon`.

### Regla 6. Algo cruza las franjas

- En Helénico: el tronco del olivo (de abajo arriba), el pilar del vano, el remo en diagonal y la tinaja, que sube por encima del murete.
- La vista es la de **alguien de pie** (decisión 8 del plan), que ve el suelo delante de sí: ni a ras de suelo ni a vista de pájaro. Así el suelo del primer plano se ve y las sombras tienen dónde caer.
- El horizonte no va a la mitad: en Helénico está al 45 % del alto.

### Regla 7. Nada es liso

- `grano(azar, fuerza)` es **lo último** de la parte quieta, con una semilla fija de la escena (no la del día), para que no baile de una hora a otra. Fuerza: `0.6f + 0.4f * rayo.dia`.
- Cada superficie grande lleva lo suyo: vetas, losas, juntas, manchas de humedad, hierbas en las grietas.
- Los degradados largos se rompen con pinceladas (`mancha`).

### Regla 8. La noche está al nivel del día

- Todo lo de las reglas 4 a 7 vale igual de noche. La noche no es excusa para dejar siluetas.
- **Lo encendido alumbra lo que tiene cerca:** el muro detrás de una lámpara, el suelo bajo un brasero, el agua bajo una antorcha (`resplandor`, `reflejo`).
- **Lo muy oscuro se pierde de noche.** Un objeto negro o de barniz oscuro necesita un filo de luz cálida que crezca con `luces.noche`.
- **Una lámpara dentro de un cobertizo parece un incendio.** Se pone donde su luz caiga sobre una pared.
- A las 21:00 todavía queda resplandor en el horizonte: sirve para recortar la lejanía.

### Regla 9. Los bordes son naturales

- Las orillas, lomas y caminos se dibujan con **puntos puestos a mano**, con entrantes, salientes y tramos rectos (ver `COSTA`, de 21 puntos), no con una curva de cuatro puntos.
- **Entre dos materiales hay una franja de paso.** Entre la hierba y el agua de Helénico, de abajo arriba: agua clara y espuma, arena en las calas y roca en las puntas, un talud de tierra en sombra y, por fin, la hierba.
  - Lo mismo entre un muro y el suelo (zócalo gastado, hierbas), entre un camino y el campo, entre la nieve y la roca.
- Unas peñas o matas sueltas delante del borde lo rompen.

### Regla 10. Lo lejano tiene profundidad

- **Poco detalle, pero en capas.** El caserío de Helénico sube por una loma en tres hileras: cada una más grande, más nítida y un poco más abajo que la anterior (ver `ciudad`, `hilera`, `casita`).
- Cada casa lejana tiene su lado de luz y su lado de sombra, y una sombra corta en el suelo.
- **Algo delante y algo detrás:** una muralla o unos árboles por delante; un cerro y una calima por detrás, que lo despegan de los montes.
- El terreno no es plano: lomas suaves, bancales, un olivar.
- `luces.tono(color, lejos)` hace el resto: cuanto más lejos, más bruma.

## 2 bis. Lo mejor de cada escena y la lógica de la luz

Decisión del autor del 15 nov 2026: **Helénico es el piso, no el techo.** En varias cosas otros cuadros aprobados lo superan, y esos son el nivel a alcanzar en cada aspecto. Antes de dibujar un aspecto se abren el código y la imagen del cuadro que mejor lo hace y se mira **cómo** lo consigue (qué capas, en qué orden, qué piezas de `paisaje/`, qué colores), no solo que existe. Las imágenes están en `docs/diseno/escenas/referencia_<tema>.jpg`; el código, en `ui/escenas/`.

| Aspecto | Quién lo hace mejor | Qué mirar |
|---|---|---|
| **La luz que entra y se posa** (el autor: «la iluminación de los frescos … es impresionante») | La capilla de Roma (`EscenaUrbeCapilla.kt`, `EscenaUrbeFresco.kt`, `EscenaUrbeObra.kt`; `referencia_urbe_capilla.jpg`); Scriptorium y Renacimiento (`EscenaMedieval*.kt`, `EscenaRenacimiento*.kt`, con `paisaje/Estancia.kt`: `solQueEntra`, `manchaDeSol`, `hazDeSol`) | La mancha de sol que cruza el suelo y sube por la pared según la hora; el haz en el aire con su polvo; cómo la luz enciende lo pintado (los frescos suben donde les da) y deja lo demás en penumbra de color, nunca gris |
| **La noche con luces propias** | Renacimiento (la lámpara con su halo en la pared y el brasero), la capilla (las velas del altar), el club de Art déco (las lámparas, el neón de la calle y la farola, falta que el autor lo vea), la sala de bombas de Refugio (los pilotos ámbar contra el violeta de los tanques que entra por el portón, falta que el autor la vea), Revolución francesa (las ventanas reflejadas en el río), Ciudad neón, Prehistoria (la hoguera), Vapor victoriano; el cuarto del círculo de Arcontes, un interior con una sola llama (`EscenaArcontesCirculo*.kt`, `referencia_arcontes_circulo.jpg`; el autor, 7 dic 2026: «el interior, muy bien»); la sala de baile de Psicodelia, un interior que alumbra la platina de un proyector (`EscenaPsicodeliaSala*.kt`, `referencia_psicodelia_sala.jpg`, falta que el autor la vea) | Cada lumbre tiñe lo cercano con su color, tumba sombras y deja el otro lado en azul violeta; reflejos en lo mojado. En el cuarto del círculo, una lámpara baja alumbra el cuarto entero: su charco en la tierra, las sombras de las cosas en abanico que trepan por las paredes y una penumbra de color calculada por punto (`VistaCirculo`), ocre cerca y violeta en los rincones. En la sala de baile, tres luces de color distinto y cada una con su sitio: la platina, blanca y tibia, da el lado claro y la sombra de todo lo cercano; la pared proyectada, lejos, le pone un filo de color a contraluz; y los dos focos del escenario, abajo, solo alumbran su charco (`VistaSala`) |
| **La luz cálida de dentro contra la luz fría de la luna** (el autor: «la luz cálida del interior con la luz fría de la luna queda bellísimo») | Renacimiento de noche (`referencia_renacimiento.jpg`, tercera hora) | Dos luces a la vez, de colores opuestos: la lámpara y el brasero, naranja, con su halo en la pared y su charco en el suelo; la luna, azul plata, que entra por la ventana y deja su mancha fría en el piso. Cada cosa recibe una por un lado y otra por el otro. Fuera, azul hondo con ventanas encendidas |
| **Un sitio de trabajo lleno y creíble** | Renacimiento, Scriptorium, Espacio, Egipto, Mesoamérica | Muchas cosas del oficio, grandes, a profundidades distintas, tapándose; cada una reconocible; nada genérico |
| **Imágenes dentro de la imagen** | La capilla (los frescos), Renacimiento (el retablo, los dibujos clavados en la pared), Scriptorium (los libros abiertos) | Superficies que llevan dibujo propio y lo enseñan con la luz |
| **Perspectiva y fuga** | Distopía, Vapor victoriano, Espacio, la capilla (el damero del suelo) | Un punto de fuga claro; el suelo con dibujo que lo marca; cuerpos en tres cuartos |
| **Vegetación** | Ciudad verde (`EscenaRuinas*.kt`), Al-Ándalus (el naranjo), la azotea de Roma (el pino, el limonero, el arco de rosas), Mesoamérica | Masa oscura detrás, hojas una por una, fruta, flores, sombra rota |
| **Agua** | Helénico, Pirata, Revolución francesa; el agua transparente del barco de Abismo y el río espejo de su muelle (falta que el autor los vea) | Honda lejos y clara cerca, reflejos rotos de todo lo que la toca, estela, luces de noche; en Abismo, el fondo a la vista desde la borda (`EscenaAbismoAgua.kt`) |
| **Bruma y mal tiempo por capas** | Horror cósmico (`EscenaArcano*.kt`) | La niebla va entre los planos, no encima |
| **Animales** | Ruta de la Seda (los camellos), Mongol (los caballos) | Anatomía, capa, postura, sombra |
| **Lejanía construida** | La azotea de Roma, Revolución francesa, Helénico, Gótico | Varias filas, luz y sombra, algo delante y algo detrás, ventanas que se encienden |

**La lógica de la luz** (por qué funciona en la capilla, Scriptorium y Renacimiento). Son interiores: en un exterior no se copia la escena, se copia la lógica.

1. **La luz tiene forma y cae sobre penumbra.** No está todo alumbrado: hay una zona en sombra de color (azul violeta, nunca gris) y dentro de ella una mancha de luz con borde reconocible (la del hueco por donde entra). Lo que se ve es el contraste entre las dos.
2. **La mancha camina con la hora.** A las 7:00, a las 13:00 y al atardecer está en sitios distintos, con otra forma y otro color.
3. **La luz se ve en el aire:** un haz con polvo o humo entre el hueco y la mancha.
4. **La luz enciende lo pintado.** Donde cae, los colores de las cosas (un fresco, un libro, un paño) suben; fuera, quedan apagados. Lo más bonito del cuadro está donde da la luz. Se hace con el `Pincel`, no con un velo encima.
5. **De noche hay dos luces de color opuesto a la vez:** la lumbre, naranja, con su halo en la pared y su charco en el suelo, y la luna, azul plata, con su propia mancha fría. Cada cosa recibe una por un lado y otra por el otro, y cada luz tumba su sombra.

**Cómo se lleva a un exterior.** Hay tres ejemplos hechos el 15 nov 2026, en Mongol y Botánico (aprobados por el autor ese día), dos más en Napoleónico (S14) y dos en Abismo (S16); falta que el autor vea estos cuatro:
- **La sombra grande con su mancha de sol.** Un cerro, un alero o las copas dejan una zona en penumbra, y el sol entra en una franja o en manchas que caminan con la hora: la sombra del cerro con su franja de sol sobre la nieve en el valle de Mongol (`EscenaMongolValleLuz.kt`); las sombras de las nubes del día sobre la estepa en su verano (`EscenaMongolVeranoLuz.kt`); la sombra de las velas, de la amurada y de la jarcia sobre la cubierta del bergantín de Botánico (`EscenaBotanicoBarcoCubierta.kt`); el moteado de sol entre las hojas, con sus claros redondos, y los haces entre las copas en su selva (`EscenaBotanicoSelvaLuz.kt`); las franjas de sombra de los pinos que cruzan el camino de la retirada, de un lado por la mañana y del otro por la tarde (`EscenaNapoleonRetiradaLuz.kt`), y las sombras largas de la fila de pabellones sobre la hierba del vivac (`EscenaNapoleonVivacLuz.kt`); la sombra calada de la jarcia y de las ristras sobre la cubierta del barco de Abismo, y en su muelle la franja de sol que entra por un callejón y cruza las tablas (`EscenaAbismoBarcoAparejo.kt`, `EscenaAbismoMuelle.kt`). En S18: la sombra de la Garza, una gran mancha que cruza el patio de Peñaseca y camina con el sol, y al ocaso la sombra que sube por la torre y la Garza hasta dejar solo la punta encendida (`EscenaOrdenLuz.kt`); y en Tierras Antiguas, la sombra de la montaña que sube por la ladera del paso por la tarde, con la franja de sol que entra por la muesca del collado (`EscenaAntiguasLuz.kt`); falta que el autor las vea. Si no es la sombra real, se marca **[Aproximación]**.
- **Un hueco que hace de ventana.** El aro de la tienda de Mongol es la ventana de una estancia redonda: por la puerta se ve la mancha de sol del aro, que camina con la hora (`PiezasMongol.luzDelAro`, con `solQueEntra`). En el bergantín, la claraboya de la cabina es una luz que sube desde abajo. La tienda de oficial del vivac de Napoleónico se enciende a contraluz con el sol bajo y, de noche, con el farol de dentro, como una linterna de papel.
- **La luz en el aire:** el humo de los aros a contraluz, el vaho de la helada, la bruma del río al alba, el polvo de las manadas, los haces entre las copas.
- **Lo pintado al sol:** las puertas, los cofres, las cintas, las láminas y las hojas de herbario suben donde les da y bajan en la sombra.
- **La noche a dos luces:** la puerta, el aro, el farol o la lámpara de la mesa, naranja, contra la luna, que platea los techos, las velas, la nieve o el agua y tumba sombras frías y suaves; cada cosa del primer plano, un lado de cada color. En la hora azul, el resplandor del horizonte recorta las crestas.

## 3. El orden de las capas

Es el de `EscenaHeleno.quieta`. Una escena nueva lo sigue, cambiando lo que no tenga.

1. `cielo`, `astros`, `nubes`.
2. Montes lejanos; la superficie grande (`agua`); islas; sus reflejos.
3. La lejanía con su pueblo y sus campos.
4. El plano medio, sus sombras y sus reflejos; la `estela`.
5. Lo que el cuento mueve (la nave, la obra, el carro), en el sitio que diga una función que una prueba pueda leer.
6. El primer plano, con el patrón de la regla 5.
7. El marco de arriba.
8. `tiempoQuieto` (el velo de la lluvia o de la niebla) y `grano`.

En la parte viva solo va lo que se mueve: gotas, copos, humo, llamas, destellos y reflejos de luces. **Nada de sombras ni de grano ahí:** se traza unas 15 veces por segundo.

## 4. Errores que ya se cometieron

Antes de dar una hoja por buena, revisa que no esté ninguno.

| Se veía como… | Qué era | Cómo se arregló |
|---|---|---|
| Palomitas o burbujas | Nubes de círculos sueltos | Pisos, relleno macizo, base plana |
| Una barra clara bajo las nubes cercanas | La base de la nube se fundía igual lejos que cerca | El fundido de la base depende de `lejos` |
| Confeti | Hojas claras y grandes al azar | Hojas chicas alineadas con la ramilla; claras solo en el fleco |
| Piel de vaca | Sombra de follaje hecha de manchas | Una masa con claros (`BlendMode.Clear`) |
| Una mancha azul detrás del muro | Un óvalo de sombra que nadie arrojaba | Cada sombra sale de la silueta de algo que existe |
| Manchas de suciedad en las vasijas | La sombra del follaje, igual de fuerte sobre las cosas que sobre el suelo | La segunda capa de sombra va más tenue (0.8) |
| Una paleta | Árbol de bola y palo | Hojas una por una y su sombra en el suelo |
| Un incendio en el cobertizo | Una lámpara encendida en un hueco oscuro | La lámpara, junto a una pared que alumbre |
| Un hueco negro | Copa y jarra de barniz negro, de noche | Un filo cálido que crece con la noche |
| El sol tapado | Una rama delante del sol de las 7:00 | Se movió la rama: el marco deja ver los astros |
| Una raya | Costa de curva lisa | Puntos a mano: calas, puntas, peñas |
| Césped hasta el agua | Sin franja de paso | Arena, roca y talud entre la hierba y el agua |
| Una pegatina | Pueblo en una sola fila | Tres hileras en una loma, con muralla delante y cerro detrás |

## 5. Cómo se adapta a cada tema

**El principio.** Cada regla tiene un propósito. Cuando el tema no tiene la cosa de la que habla la regla, se busca en ese tema qué cumple el mismo propósito.

| Regla | Su propósito | Si el tema no tiene eso |
|---|---|---|
| 1. Luz con dirección | Que las cosas tengan volumen y el cuadro cambie con la hora | La luz sale de lo que alumbre ahí: una lámpara, un letrero, una hoguera, una ventana |
| 2. Cielo con vida | Que la mitad de arriba no esté vacía ni sea igual cada día | Lo que ocupe la parte de arriba (un techo, una bóveda, una pared de roca, un casco de nave) lleva detalle, y algo en él cambia con el día |
| 3. Paleta corta | Que todo parezca del mismo cuadro | Vale siempre. Cambian los colores, no la regla |
| 4. Superficie con profundidad | Que el plano más grande no sea una mancha de un color | La regla pasa a la arena, la nieve, el empedrado, la hierba o el piso |
| 9. Bordes naturales | Que nada parezca trazado con regla sin serlo | En lo construido los bordes sí son rectos, pero están gastados, rotos o sucios |

**Por tipo de escena:**

- **Exterior con sol** (casi todos los temas). Se aplica todo tal cual. Un ejemplo de selva y ciudad de piedra es Mesoamérica (S9): `EscenaMeso.kt` y sus archivos; su imagen, `referencia_meso.jpg`. De patio de castillo con el paisaje lejos, por encima del muro, Templario (S11): `EscenaTemplario.kt` y sus archivos; su imagen, `referencia_templario.jpg`. Visto desde debajo de un alero, con el alero y dos postes de marco, Japón Edo (S11): `EscenaEdo.kt` y sus archivos; su imagen, `referencia_edo.jpg`. **Falta que el autor apruebe los dos.** La selva de Botánico (S13), **un invernadero sin vidrio**: la galería de una casa, mirada a lo largo, con las plantas en el centro (la colección viva en macetas, cestos colgados y una caja de vidrio), la selva detrás y la bahía al fondo; `EscenaBotanicoSelva*.kt` y su imagen, `referencia_botanico_selva.jpg`; aprobada por el autor el 15 nov 2026. De ciudadela vista desde su muralla, Orden (S18): `EscenaOrden*.kt`, con el cubo de la esquina a la altura de los ojos como primer plano y el patio de oficio abajo; su imagen, `referencia_orden.jpg`. No hay río ni mar: la regla 4 la cumple el agua de la cisterna, vista por su boca, con su nivel según el arco del cuento. De montaña, Tierras Antiguas (S18): `EscenaAntiguas*.kt`, la posada del Cuerno desde la plaza, en tres cuartos y con su propia cámara, con la ladera del paso, la de las vetas y la aldea por planos, y en invierno la nieve; sus imágenes, `referencia_antiguas.jpg` y `referencia_antiguas_invierno.jpg`. **Falta que el autor vea los dos.** De orilla de lago con pueblo y cantil, Arcontes (S20; la orilla, rehecha en la ronda de exteriores del 7–8 dic 2026 con el método de la sección 7 bis): `EscenaArcontes*.kt`, la orilla de Magdala desde el arranque del muelle del secadero, al nivel del agua, mirando al norte: los cañizos con el pescado y una red tendida de marco arriba a la izquierda, la playa curva con las barcas varadas, **el pueblo** (seis casas de tamaños distintos en tres grupos, cada una con su zócalo de basalto y su enlucido de barro claro de un color propio, y **la torre** de piedra junto al agua como hito, más alta y de otro color, con una higuera y dos tamariscos), **el Arbel** detrás, cortado a pico en dos planos de caliza (uno al sol y otro en sombra), con tres fisuras y sus cuevas en dos corros, **la ladera** en dos lomos con bancales, **la lejanía en tres capas** (la otra orilla con su escarpe, una sierra azul y el Hermón nevado los días claros), cúmulos en el cielo, uno o dos burros y las gaviotas del cobertizo con volumen, y el lago como espejo, que es a la vez la regla 4 y la idea del tema (el cielo está dos veces). La forma de luz la dan el espejo, la sombra a rayas de los cañizos y la sombra del Arbel, que por la tarde avanza sobre el pueblo, el secadero y el agua; de noche, la cal del pueblo con la luna y sus lámparas con su reflejo largo. Su imagen, `referencia_arcontes.jpg`. **Aprobada por el autor el 8 dic 2026.** De pueblo cercado en un alto, con plaza y fuego, Colonos (S19; recompuesto entero en la ronda de exteriores del 7–8 dic 2026, sección 7 bis): `EscenaColonos*.kt`, El Remanso **de frente**, desde el escalón de la casa de Ruth, en lo alto del pueblo, mirando un poco hacia abajo al muro del este, con su propia cámara de agujero (`EscenaColonosCamara.kt`). Cinco masas: **el primer plano**, oscuro y cálido (el alero y su poste, que enmarcan por la izquierda, el escalón con el objeto del día, el bidón del agua y la leña); **la plaza** de tierra roja, el claro más luminoso del cuadro, con la fogata en el centro y cuatro edificios de silueta y color propios, cada uno con su cara de luz, su cara de sombra y su sombra en la plaza (**la casa común**, **la torre del agua** en un tercio, que cruza la raya, **la casa de la radio** con su antena fina a un lado y **las trojes** junto a un trozo de milpa), la mula en el abrevadero, dos gallinas y el perro; **el muro**, que cruza el cuadro de lado a lado casi de frente, **en tramos distintos**, cada uno de una sola cosa (la caja de un camión, puertas de coche, tablas de todas las edades, el portón, la puerta azul, lámina con óxido), con el andador por dentro; **el llano** por encima, en tres capas, con **la carretera vieja** y sus restos, **la gasolinera sin techo** y **la loma**; y el cielo grande, con cúmulos. El agua (el arroyo) queda lejos, fuera del muro: la regla 4 la cumplen la tierra de la plaza y el llano por planos. El muro cambia por fechas (el hueco de 2027, las tablas nuevas, el incendio de 2029, lo quemado y la piedra que lo rehace) y en el encierro la nieve entierra el pueblo, con los pasillos abiertos a pala desde el escalón. De noche manda el fuego: la fogata, que alumbra la plaza, la cara de las casas, la mula y, según lo cerca que esté, al gato, y las bombillas, contra la luna sobre el llano. Su imagen, `referencia_colonos.jpg`. **Aprobado por el autor el 8 dic 2026.** De ciudad fortificada en un alto vista desde abajo, con el primer plano en el bosque, Galia (S21, hecha con el método de la sección 7 bis): `EscenaGalia*.kt`, Gergovia desde el claro del manantial, en el borde del robledal, al pie de la meseta por el sur, mirando al norte, con su propia cámara (`EscenaGaliaCamara.kt`, con el sol en el cielo, como Colonos). Cinco masas: **el cielo**, con cúmulos; **la meseta**, la masa que manda, una mesa de borde recto con su talud y la roca en lo alto (no una loma), con **la muralla** de piedra y troncos, que de lejos se lee por el ritmo de las testas de las vigas, **la puerta**, tres o cuatro techos grandes de paja con sus humos y el camino que sube por el flanco en una sola rampa larga; **la lejanía y la llanura**, en tres capas: la fila de los montes redondos, con **el más alto asomando por detrás del flanco de la meseta como hito** (blancos en invierno), la línea oscura del bosque y la llanura de parcelas de trigo con sus granjas y la cinta clara del río; **el robledal**, una banda oscura al pie de la meseta, con el prado de la yegua y las vacas; y **el primer plano**, oscuro y cálido, en el bosque: el roble del marco a la izquierda, con la rama que cruza por arriba y su mata de muérdago, la poza del manantial con sus ofrendas de madera y la losa del objeto del día, y la cabaña de la escuela a la derecha. No hay agua grande: la regla 4 la cumplen en chico la poza, que deja ver su fondo y copia el cielo, y en grande **la niebla de la mañana**, que llena la llanura por capas y deja la meseta como una isla (`EscenaGaliaNiebla.kt`). Por fechas cambian el trigo, las granjas quemadas, los campamentos de César en la llanura (solo del 5 al 22 may 2029), la muralla que se refuerza en la primavera de 2029 y los carros de los mercaderes; los estados en que él no está (la campaña, Alesia y el cautiverio) son, de forma provisional, Gergovia sin él y sin objeto. De noche, «una isla de fuegos»: la hoguera de la guardia en la puerta, los fuegos de las granjas, que se encienden uno a uno, y, cerca, la lumbre de la escuela por la puerta de la cabaña, que alumbra el claro, los objetos y, según lo cerca que esté, al gato, contra la luna. Su imagen, `referencia_galia.jpg`. **Falta que el autor lo apruebe.**
  - Cambian la paleta local, la flora, las casas y **el marco**, que tiene que ser de ese lugar: una parra, un alero, un toldo, un arco, una palmera, una vela con su jarcia, el borde de una tienda, una viga, una rama.
  - El cielo de `HITOS` es de todos y **no se retoca para un tema:** cambiaría Helénico. Si el lugar pide otro cielo (polvo del desierto, gris del norte, un cielo que no es de la Tierra), la escena tiñe las `Luces` que le da el momento en una función propia, como hace Helénico con su eclipse (`luces(m)`).
- **Sin agua** (desierto, estepa, montaña, ciudad). No se inventa un río para cumplir la regla 4. El primer cuadro de desierto es el camino de la Ruta de la Seda (S7, aprobado por el autor el 14 nov 2026): `EscenaSedaPaisajes.kt` y `EscenaSedaCampamento.kt`; sus imágenes, `referencia_seda.jpg` y `referencia_seda_changan.jpg`. De ciudad con humo, Vapor victoriano (S8, aprobado ese día): `EscenaVapor.kt` y sus archivos, y `referencia_vapor.jpg`. De aldea en el desierto con el río lejos, Egipto (S9): `EscenaEgipto.kt` y sus archivos, y `referencia_egipto.jpg`; ahí la regla 4 la cumplen el Nilo lejano, que cambia con la crecida, y el piso de barro de la azotea. De estepa con río y en dos lugares, Mongol (S12): `EscenaMongol.kt` y sus archivos (el valle de invierno, `EscenaMongolValle*.kt`, y el campamento de verano, `EscenaMongolVerano*.kt`); sus imágenes, `referencia_mongol.jpg` y `referencia_mongol_verano.jpg`. La tabla de abajo lo ponía «sin agua», pero el cuento pone el río delante de los dos sitios, así que **el río sí se dibuja**: helado la mitad del año en el valle, ancho y lento en el verano; la otra superficie grande es la nieve del valle o la hierba del llano. Aprobado por el autor el 15 nov 2026.
  - Arena: dunas con su cara de luz y su cara de sombra, rizos del viento, piedras con su sombra.
  - Nieve: ventisqueros, huellas, sombras azules largas. El primer exterior con la nieve de protagonista es la retirada de Napoleónico (S14): `EscenaNapoleonRetirada*.kt`; sus imágenes, `referencia_napoleon.jpg` y `referencia_napoleon_tramos.jpg`. La nieve es la superficie grande: de la lejanía azulada a lo cercano cálido, ventisqueros con la cresta al sol y el lado de sombra azul, estrías del viento, cristales que brillan, y una regla propia para cuánta hay cada día (`EscenaNapoleon.nieve`), porque el calendario no tiene arco de nieve. **Falta que el autor la vea.**
- **Un paisaje que cambia con una base que no se mueve** (lo pidió el autor el 15 nov 2026 para Napoleónico: «como el de Ruta de la Seda, que cambia el paisaje pero hay una base que no se mueve»). Si el personaje viaja, el cuadro tiene dos partes: **la base**, el sitio de quien mira, igual todos los días (el suelo del gato, el sitio del objeto, el marco, el fuego), y **el paisaje del tramo del viaje**, que cambia con la fecha (la lejanía, el campo, lo que hay en el camino, a veces el marco). Lo decide una función con su prueba, que comprueba que cada tramo tiene lo suyo y que la base no se mueve. Ejemplos: el camino de la Ruta de la Seda (S7); la retirada de Napoleónico, en seis tramos (`TramosRetirada`), y su vivac, con la tienda, la fila de pabellones y el rancho fijos y trece tramos de la campaña (`VivacNapoleon.tramo`); sus imágenes, `referencia_napoleon_tramos.jpg` y `referencia_napoleon_vivac.jpg`. **Falta que el autor los vea.** En un interior, la cocina de Soviético (S15): la cocina es la base que no cambia y lo de fuera cambia con la mudanza (la casa vieja hasta junio de 2029, los bloques nuevos desde entonces) y con las estaciones (`PatioUrss.vista`). **Falta que el autor la vea.**
  - Hierba: rachas que la peinan, senderos, matas, cambio de color de lejos a cerca.
  - Empedrado o asfalto: losas, juntas, charcos después de la lluvia con su `reflejoRoto`.
- **A bordo de un barco** (Pirata, hecho en S2 y aprobado por el autor el 13 nov 2026: `EscenaPirata.kt` y sus archivos son el ejemplo; sus imágenes, `referencia_pirata.jpg`, `referencia_pirata_cayo.jpg` y `referencia_pirata_nassau.jpg`; Revolución francesa con su barco-lavadero, hecho en S8 y aprobado por el autor el 14 nov 2026: `EscenaRevolucion.kt` y sus archivos, y `referencia_revolucion.jpg`; Botánico, hecho en S13 y aprobado por el autor el 15 nov 2026: `EscenaBotanicoBarco*.kt`; sus imágenes, `referencia_botanico.jpg`, navegando, y `referencia_botanico_puerto.jpg`, fondeado; Abismo, hecho en S16: `EscenaAbismoBarco*.kt` y `EscenaAbismoAgua.kt`; su imagen, `referencia_abismo.jpg`; **falta que el autor lo vea**). El agua lo rodea todo: es la protagonista. El primer plano es la cubierta y el marco es la jarcia, una vela o un toldo.
  - **Visto a lo largo** (Botánico): de pie en la popa, junto al timón, mirando hacia proa por una banda. La cubierta se aleja en fuga hacia un lado y el mar queda al otro, y la mesa de trabajo, los cajones y los aparejos son el sitio del primer plano.
  - **Mirando el agua desde arriba, con el fondo a la vista** (Abismo, S16): de pie en la popa de un barco fondeado, mirando por la borda un poco hacia abajo. **El recurso nuevo es el agua transparente** (`AguaClara`, en `EscenaAbismoAgua.kt`): dos planos, la superficie y el fondo, vistos con la misma cámara, y lo que nada entre los dos. Cerca de la borda deja ver el fondo (la arena con sus rizos, la hierba, las piedras, las esponjas vivas, los peces con su sombra en la arena, la sombra del barco y del bote, que caminan con la hora, y la red de luz en la parte viva); hacia lejos se enfría hacia el verde botella y devuelve el cielo. Con viento o tormenta el fondo deja de verse; de noche, la calle de la luna y el verde vivo donde algo mueve el agua. No es un corte bajo el agua: es la superficie vista desde la borda **[Aproximación]**. Con el agua transparente, el fallo que no se puede cometer es un plano turquesa con peces pegados: el fondo pierde contraste y se enfría con la hondura, y la superficie tiene su brillo y su reflejo encima.
  - **El puerto como cuadro aparte** (el muelle de Abismo, S16): `EscenaAbismoMuelle*.kt`; su imagen, `referencia_abismo_muelle.jpg`. De pie en el muelle, junto a la popa del barco amarrado, mirando río arriba: la fila de barcos amarrados en diagonal, el río como espejo de todo, el pueblo en la otra orilla y una franja de sol que entra por un callejón y cruza las tablas. **Falta que el autor lo vea.**
  - **Con costas por tramos:** si el barco viaja, lo que se ve en el horizonte va por tramos del viaje (mar abierto, costa tropical, islas volcánicas, la Patagonia, los Andes…), iguales todos los días del tramo; fondeado, el puerto de cerca, con sus luces de noche.
- **Siempre de noche** (Ciudad neón, hecha en P4b: `EscenaNeon.kt` es el ejemplo). `Rayo(luces)` no da sombras de noche, así que la regla 1 se cumple con las luces del lugar, con las piezas de `paisaje/Focos.kt`:
  - la escena arma la lista de focos encendidos en ese momento y con ella un `Alumbrado`; cada cosa le pide su color (`Alumbrado.en`) en vez de pedírselo a `luces.tono`;
  - la sombra de cada cosa la tumba el foco que más la alumbra (`rayoDeFoco`, dentro de una `capaSombra`); para una sola luz que manda, `rayoFijo`;
  - cada letrero o farol tiñe lo que tiene cerca y deja en sombra el otro lado;
  - el suelo mojado refleja las luces (`reflejoRoto`, `reflejo`);
  - la paleta corta son dos o tres colores de luz sobre un fondo azul violeta oscuro;
  - el «cielo» es la franja entre los edificios: bruma, cables, ventanas que se encienden y se apagan según la hora;
  - lo que el día le da a los demás temas (que el cuadro cambie con la hora) aquí lo dan los letreros, las ventanas y la lluvia. Hay que decidirlo y probarlo: tres horas distintas tienen que dar tres cuadros distintos.
- **Interiores con dos luces** (Espacio, hecho en S3 y aprobado por el autor el 13 nov 2026: `EscenaEspacio.kt` y sus archivos son el ejemplo; su imagen, `referencia_espacio.jpg`; Refugio y Laboratorio, hechos en S17: `EscenaRefugio*.kt` y `EscenaLaboratorio*.kt`, con sus imágenes `referencia_refugio.jpg`, `referencia_laboratorio.jpg` y `referencia_laboratorio_centro.jpg`; **falta que el autor los vea**). No hay cielo ni tiempo.
  - Con la luz encendida, `Rayo(luces)` da una sombra fija, como de mediodía. No sirve: la luz tiene que venir de las lámparas que se ven en el cuadro, con `Foco`, `Alumbrado` y `rayoDeFoco` (`paisaje/Focos.kt`), como en Ciudad neón.
  - Con la luz tenue no da ninguna: la forma la dan las luces de guardia, las pantallas y lo que brille.
  - La parte de arriba es el techo o la pared del fondo: tuberías, paneles, cables, estantes. En Espacio, además, el ventanal del costado con la galaxia (el autor lo pidió grande, casi del tamaño de la pared).
  - Lo que cambia con el día: qué está encendido, qué hay sobre la mesa, cómo va el cultivo.
  - **Una luz por punto en metros** (S17): Refugio y Laboratorio arman la sala en metros con una cámara de agujero propia y cada cara pide su color a una cuenta de luces (`VistaRefugio.c`, `VistaLab.c`): la penumbra de color más lo que le llega de cada luz, por su distancia, su ángulo y, en las lámparas con pantalla, su cono. Así cada cosa tiene el lado de cada lámpara sin pintarlo a mano. (Laboratorio arma además un `Alumbrado` con esas mismas luces para lo que pinta con piezas de `paisaje/`.)
  - **La lámpara que camina con el trabajo** cumple la regla 1 donde el cuento dice que la luz es «blanca y sin sombra» **[Diseño propio]**. En Refugio, la lámpara de trabajo de jaula, colgada de su cable, va a donde ella trabaja (los manómetros por la mañana, la bomba, la bancada a la hora de comer, el filtro por la tarde) y deja su charco con la reja de sombra de la jaula y su cono en el aire con el polvo. En Laboratorio, las lámparas de cultivo se encienden con el horario del riego (las del fondo a las 7:00, todas a las 13:00, las cercanas a las 17:30).
  - **La pantalla que hace de cielo** (regla 2): en Laboratorio, la pantalla de la Vigía enseña las ruinas de arriba a su hora (alba, día, tarde, noche) y tiñe media sala con ese color; en Refugio, el cielo de verdad solo se ve por la Puerta cuando está abierta, y el resto del año la parte de arriba es el techo de tubos y el pasillo, que cambian con la hora (los tubos de luz, el azul de noche, el violeta de los tanques).
  - **Un segundo cuadro que entra por horas** (Laboratorio, S17, por indicación del autor): el centro del Claustro se pinta a las horas en que el horario la pone en el comedor grande y en los días que el cuento pasa en lo común; el resto, el laboratorio. Lo decide una función con su prueba (`EscenaLaboratorio.cuadro`, `CentroLab.toca`), como la mañana de zarpar de Abismo. Ahí la luz que camina es un haz que baja por el pozo de aire, del anillo de lámparas «que imitan el día»: sesgado y cálido en el desayuno, a plomo a mediodía, dorado en la cena, con su mancha en el suelo del comedor.
  - Para que tres horas den tres cuadros, en Espacio las lámparas del techo se turnan (`programa`): por la mañana manda la de un lado, cálida; a mediodía, la del centro, blanca; por la tarde, la del otro lado, que acaba naranja; de noche quedan las de guardia. **[Diseño propio]**: las sombras de esas lámparas se tumban de lado y hacia el fondo, como las del sol de Helénico, para que se vean; no es la sombra real de una lámpara de techo.
- **Interiores con ventana o puerta** (la capilla de Roma, hecha en S5 y aprobada por el autor el 14 nov 2026, es el primero: `EscenaUrbeCapilla.kt`, `EscenaUrbeFresco.kt` y `EscenaUrbeObra.kt` son el ejemplo; su imagen, `referencia_urbe_capilla.jpg` (la de la azotea de agosto, `referencia_urbe_azotea.jpg`); Scriptorium y Renacimiento, hechos en S6 con la pieza `Estancia` y aprobados por el autor el 14 nov 2026: `EscenaMedieval.kt`, `EscenaRenacimiento.kt` y sus archivos, y sus imágenes, `referencia_medieval.jpg` y `referencia_renacimiento.jpg`; una oficina, un club). La luz del sol entra por el hueco y cae en el suelo y en la pared como una mancha que se mueve con la hora: es la sombra arrojada al revés. Por el hueco se ve el cielo de `cielo` y `nubes`.
  - **La pieza es `paisaje/Estancia.kt`** (S6): `Estancia`, la caja en perspectiva con un punto de fuga; `solQueEntra(luces)`, el sol o la luna que entra a esa hora; `manchaDeSol` y `hazDeSol`, la mancha en el suelo y las paredes y el haz en el aire con su polvo. Sale de la capilla de Roma y da sus mismos puntos (`EstanciaPrueba.kt` lo comprueba). **La capilla lleva todavía su versión por dentro:** se pasa a la pieza cuando haya que tocarla, comparando su imagen punto por punto.
  - **[Aproximación]** aprobada con la capilla: el hueco da al mismo cielo que pinta `Luces`; por la mañana la mancha cruza la estancia y sube por la pared de enfrente, a mediodía cae junto al hueco y por la tarde se tiende hacia quien mira. No es el recorrido real del sol por una ventana con una orientación dada.
  - **De noche, a tres luces:** el club de Art déco (S15): `EscenaDeco*.kt`; su imagen, `referencia_deco.jpg`. Es una caja propia en metros (no la `Estancia`): de día entra el sol por dos ventanas altas a ras de acera, con la reja, y sin sol la luz fría de la acera; de noche, las lámparas cálidas de dentro (cada una con su charco y sus sombras en abanico), el neón rojo y jade de la calle con su mancha en la pista, y la luz fría de la farola por las ventanas, como la luna de Renacimiento. **Falta que el autor lo vea.**
  - **Con ventana y nieve:** la cocina de Soviético (S15), con la `Estancia` sin cambiarla: `EscenaUrss*.kt`; sus imágenes, `referencia_urss.jpg` (invierno) y `referencia_urss_verano.jpg`. La mancha de sol con la cruz de los dos marcos camina por la mesa y el linóleo; de noche, la lámpara de pantalla contra la claridad fría de la nieve y la luna, y la tele azul por la puerta del cuarto. Por la ventana, el patio y la ciudad, que cambian con las estaciones y con la mudanza. **Falta que el autor lo vea.**
- **Luz de fuego** (Prehistoria, hecha en S10, es el primero: `EscenaCueva.kt` y sus archivos son el ejemplo; sus imágenes, `referencia_cueva.jpg` y `referencia_cueva_meseta.jpg`; **falta que el autor lo apruebe**; un campamento, una posada de noche). De noche la hoguera es el sol de la escena: lo cercano a ella, cálido por ese lado y oscuro por el otro. Al aire libre y a dos luces, la retirada y el vivac de Napoleónico (S14): el fuego del alto deja un círculo cálido en la nieve o la hierba y las sombras de lo cercano se abren en abanico desde él, mientras la luna platea lo demás y tumba sus propias sombras; cada cara recibe la luz por un `Alumbre` (el sol o la luna por un lado, la lumbre por el suyo). Cuando arde una ciudad (Moscú, Smolensk) hay una tercera luz, roja, desde el horizonte.
  - En Prehistoria lo decide `LuzCueva` (privada todavía de `EscenaCueva.kt`): a cada hora dice cuánto manda el fuego sobre el sol (`mandaElFuego`) y hacia dónde tumba la sombra de cada cosa (`rayoDelFuego`), lejos de la lumbre. De día el sol entra por la boca del abrigo y deja en el suelo una mancha con la forma de la boca; al caer la tarde y de noche manda la hoguera, y los rincones se oscurecen con un degradado desde ella.
  - El fuego no se apaga nunca del todo (de día es rescoldo), así que la parte viva está siempre encendida: hay que vigilar su peso.
  - La noche cerrada, con el fuego bajo, no puede quedar gris: un charco corto y cálido del rescoldo, una lámpara con su halo, y fuera la luna y su reflejo.
  - **Un interior de llama que entra por horas** (Arcontes, S20): el cuarto del círculo, `EscenaArcontesCirculo*.kt`, se pinta de 19:00 a 21:00 en las noches de reunión, y el resto del día la orilla (`CirculoArcontes.toca`, con su prueba, como el centro del Claustro de Laboratorio). Lo alumbra una lámpara de barro baja: su charco en la tierra, las sombras de las cosas en abanico, que trepan por las paredes, y una penumbra de color calculada por punto en metros (`VistaCirculo`), ocre cerca y violeta en los rincones. La segunda luz es la de fuera, que entra por el trapo de la ventana y por su rendija y camina con la hora: cobre a las 19:00, azul a las 20:00, plata con luna a las 20:40. Sin personas: el círculo se cuenta por las esteras, lo que hay en cada sitio y las sandalias junto a la puerta. Su imagen, `referencia_arcontes_circulo.jpg`. **Aprobado por el autor el 7 dic 2026** («el interior, muy bien»).
  - **Un interior de luz proyectada que entra por horas** (Psicodelia, S25): la sala de baile de la calle Sutter, `EscenaPsicodeliaSala*.kt`, se pinta **de 20:00 a 2:00 las noches en que David está allí** (`SalaPsicodelia.toca`; qué noches, en `NochesDeSala`, junto a su calendario, con sus pruebas) y el resto del tiempo la calle Page. Es el segundo cuadro del tema, como el centro del Claustro y el cuarto del círculo. Se mira desde la tarima de las luces, en la galería del fondo, un piso por encima de la pista: a la derecha y cerca, la mesa con el retroproyector; en medio, la barandilla con los abrigos; detrás, **el vacío de la sala**; a la izquierda y abajo, el escenario puesto y sin nadie; enfrente, el redondel de las luces líquidas en una pared con pilastras y cornisa, que lo doblan. **No tiene cielo, sol ni agua, y las reglas se cumplen con lo que hay:** el cielo con vida es la pared; el sol, la platina; el agua con profundidad, el aceite y la tinta, que se funden por líneas de nivel y dan una vuelta cada 48 segundos (`EscenaPsicodeliaSalaLiquidos.kt`); y lo que cruza el cuadro, el haz que va del espejo del aparato a la pared. Lo que enseñó: **una pared de luces de color solo se lee como luz si la sala tiene su color propio, oscuro y cálido**, y la luz de color cae solo donde le toca; y un sitio grande se entiende **desde lo alto**, viéndole el piso al escenario. Las noches de tinta se imprime entero, con las reglas de la calle (`TintaSala`). La gente se cuenta por lo que dejó en la barandilla y por el resplandor que sube de la pista. Después del 25 ene 2031, cuando cierra, la mesa es la misma y la sala, otra. Su imagen, `referencia_psicodelia_sala.jpg`. **Falta que el autor lo apruebe.**
- **Mal tiempo frecuente** (niebla, lluvia, nieve; Horror cósmico, hecho en S4 y aprobado por el autor el 14 nov 2026, es el primero con niebla: `EscenaArcano.kt` y sus archivos son el ejemplo; su imagen, `referencia_arcano.jpg`). Con el cielo cubierto no hay sombras arrojadas. Para que no quede plano: suelo mojado más oscuro y con reflejos, luces encendidas antes, capas de bruma entre los planos (`estrato`, `tiempoQuieto`). En Horror cósmico la niebla no es un velo encima del cuadro: va **por capas entre los planos** (el horizonte, la punta, el muelle, el pueblo), con cuatro niveles, y con ella se encienden antes el faro, las farolas y las lámparas. Con nieve que cae, la retirada de Napoleónico (S14): la bruma por capas entre la lejanía, el llano, el bosque y lo de delante, lo cercano algo más oscuro que lo lejano, la ventisca, y el fuego que se enciende antes y manda. De esquina de ciudad con mal tiempo frecuente, con imágenes dentro de la imagen y una obra que crece con los años, Art nouveau (S22, hecha con el método de la sección 7 bis): `EscenaNouveau*.kt`, la esquina del taller de litografía de Marguerite, en París (1898–1902), desde el adoquín de una plaza pequeña, mirando al oeste, con su propia cámara (`EscenaNouveauCamara.kt`). Cinco masas: **la casa del taller**, en tres cuartos a la izquierda, oscura y cálida, con el chaflán de la puerta y su escalón, **el escaparate** grande con el cartel que se seca colgado de un cordel y el brazo de hierro de la banderita; **el cañón de la calle**, que se cierra hacia el oeste con sus fachadas de piedra crema y, por encima, las mansardas, el cinc y las chimeneas (el hito), con dos plátanos; **la valla de carteles** del solar, de cara a la derecha, con su farol de gas, que es el bloque de color del cuadro; **la esquina** de adoquines con su charco, el claro del cuadro; y **el primer plano**, con la acera del taller, el carro de mano y el cajón de resmas donde va el objeto. El color fuerte es solo el del papel: los carteles de la valla y del escaparate son **imágenes dentro de la imagen**, a la manera del cartel de 1900, de dibujo propio, sin letras ni figuras copiadas. La regla 4 la cumplen el empedrado y el charco: seco y mate, regado las mañanas de verano, húmedo con niebla, negro y con reflejos largos con lluvia (`EscenaNouveau.mojado`). **La obra del metro crece con los años** en el sitio del charco (`EscenaNouveau.metro`): las vallas al fondo, la cerca de obra en la esquina, la barandilla verde de fundición que «se curva como un tallo» y los dos candelabros con sus faroles. La Exposición de 1900 es un estado de la misma calle (banderolas, la valla llena, la torre lejos y chica y, de noche, el resplandor del oeste). De noche, el gas del farol, que alumbra los carteles y el adoquín y, según lo cerca que esté, al gato, los faroles de la calle uno a uno, el verde del café y la luna; con niebla, cada farol es una flor de luz borrosa. Su imagen, `referencia_nouveau.jpg`. **Falta que el autor lo apruebe.** Calle con niebla casi siempre, Psicodelia (S24, hecha con el método de la sección 7 bis): `EscenaPsicodelia*.kt`, la calle Page de San Francisco (1965–1969), cuesta abajo, desde el rellano de la escalera de una casa de la acera de enfrente, con su propia cámara (`EscenaPsicodeliaCamara.kt`). Es la segunda calle de ciudad y **no se confunde con la de Art nouveau ni en gris**: casas de madera sueltas y estrechas, cada una un escalón más abajo que la anterior (la línea de los tejados es una diagonal quebrada), la calle que se abre a la izquierda y mucho cielo con cables. Cinco masas: **la casa de la señora Petrakis**, a la derecha, la más clara y trabajada aun de gris, con la ventana de David; **la fila que baja** (la casa ocre, la de la torrecilla y la esquina, con la lavandería y la tienda); **la lejanía**, con los árboles del Panhandle, la ladera y la loma, y el hito, **la niebla que se derrama por la hendidura**; **el cielo**; y **el primer plano**, oscuro y cálido, con el poste de los carteles y sus cables, la baranda, el alero que enmarca, la lámpara del porche y el cajón de discos de madera clara donde va el objeto. **No hay agua:** la regla 4 la cumplen la niebla en capas (`EscenaPsicodelia.niebla`: más de mañana y al atardecer, más en verano) y el asfalto mojado con lluvia o rocío. **El día de niebla va por capas entre casa y casa, no con un velo encima.** La luz es de foto vieja: el azul con menos croma y tibio hacia el horizonte. De noche, el ámbar de la ventana de David y de la lámpara del porche contra el blanco verdoso de los faroles. **Un cuadro que cambia de manera de pintarse:** las noches de `noche_tinta` (de 20 a 4 h) todo se imprime en tres tintas planas con el crema del papel, el negro y el violeta de encimar dos (`TintaPsicodelia`): cada cara elige su plancha según su color y su luz, el registro va corrido, no hay grano ni degradados, y el gato y el objeto se imprimen también; pesa la octava parte que la noche normal. Su imagen, `referencia_psicodelia.jpg`. **Falta que el autor lo apruebe.**
- **Ficción con colores propios** (Distopía, hecho en S3 y aprobado por el autor el 13 nov 2026: `EscenaDistopia.kt` y sus archivos son el ejemplo; sus imágenes, `referencia_distopia.jpg` y `referencia_distopia_pueblo.jpg`; Horror cósmico, Orden, Tierras Antiguas). La paleta puede alejarse mucho de la de Helénico, pero conserva su forma: un color que domina, otro que lo acompaña, la luz de un matiz y la sombra del contrario. Exterior de ficción, con algo que mengua a lo largo del año y mal tiempo frecuente, Frente exterior (S23, hecha con el método de la sección 7 bis): `EscenaFrente*.kt`, el puerto de Halde desde el patio del desguace, de pie, mirando al norte, con su propia cámara (`EscenaFrenteCamara.kt`). Sus masas: **el casco del año** en su grada, a la izquierda, un bloque largo de planchas color hueso ceñido por su anillo, que se corta plancha a plancha hasta que solo quedan la quilla y las costillas (el arco `casco`, en `EscenaFrenteCasco.kt`), con la grúa pórtico encima; **el barrio de ladrillo** que sube en terrazas, donde se cuentan cuatro edificios, cada uno con su silueta y su color; **la Cresta**, la sierra dentada del norte, con el radar en su cima; **la dársena**, el agua del cuadro, con el reflejo del barrio y el remolcador; **el patio**, el claro, de losas y tierra negra de aceite, con su charco y la vía; y **el primer plano**, oscuro y cálido, con el trozo de casco, la chapa cortada, las bombonas y el banco de trabajo con su lámpara, donde va el objeto. La paleta: ladrillo y óxido que dominan, el hueso del Directorio, el petróleo casi negro del hierro y, como acento, el ámbar de ventanas y pilotos, con el turquesa del radar de contrario. **El sol de la tarde queda a la espalda**: el patio se va a la sombra, el alto del barrio recibe la última luz y el disco no se pinta **[Aproximación]**. Los días del calendario se cuentan **sin personas, con cosas** (estandartes, crespón, una sábana en la ventana). De noche, dos fuentes: el ámbar y el reflector frío del pórtico; con toque de queda se apaga el barrio. Su imagen, `referencia_frente.jpg`. **Falta que el autor lo apruebe.**

**Si la biblioteca no alcanza** (una luz fija para interiores, un suelo mojado, una bóveda), la tanda que lo necesita lo agrega a `paisaje/`, con estas condiciones:
- **Agregar piezas, sí. Cambiar cómo se ve una que ya existe, no,** salvo que mejore todas las escenas hechas. En ese caso se vuelven a dibujar las hojas de las escenas ya aprobadas, se comparan con su referencia y se le enseñan al autor.
- **Lo que una segunda escena necesite de otra se sube a la biblioteca en vez de copiarlo:** `desconchon`, `hilera` y `casita` siguen siendo privados de `EscenaHeleno.kt` (`Cosa` ya se subió en P4b, a `paisaje/Cosas.kt`; `hojaDeHiguera`, en S11, a `paisaje/Hojas.kt`, con Helénico idéntico punto por punto). Al subir algo, el cuadro del que sale tiene que quedar idéntico: se comparan las dos imágenes punto por punto.
  - **Piezas nuevas de S11:** `Pincel` (`paisaje/Pincel.kt`), el color de las caras de una cosa con el sol y, de noche, con una lumbre cercana, que ya repetían a mano Distopía, Revolución francesa, Vapor victoriano y Egipto (esas escenas no se tocaron); y `sombraCorta` (`paisaje/SombraCorta.kt`), la sombra corta de algo lejano, la misma idea que la privada de Helénico, que sigue como estaba.
- Las tandas S **no tocan el motor** (`EscenaVida.kt`, `VistaEscena.kt`, `vidas/`).

**Los temas que faltan** (Ciudad verde se hizo en S4 y el autor la aprobó el 14 nov 2026: `EscenaRuinas.kt` y sus archivos, y su imagen, `referencia_ruinas.jpg`; Gótico y Ciudad neón se hicieron en P4b; Romano y Al-Ándalus, en S1: `EscenaRomano.kt` y `EscenaAndalus.kt` son otros dos exteriores con sol, aprobados por el autor el 13 nov 2026; sus imágenes, `referencia_romano.jpg` y `referencia_andalus.jpg`). Dónde vive cada personaje y por dónde empezar. Son sugerencias: la tanda decide después de leer el calendario y el cuento.

**Varios personajes se mudan durante el año** y su tema pide más de un lugar. Cuáles, cuántos días y qué se pinta entero o como variante del cuadro de siempre está en `docs/plan_historia_y_escenas.md`, sección 8.

Ya no falta ninguno de los 34 temas de las tandas S: Colonos, el último que quedaba en esta tabla, se hizo en S19 (arriba, en «Exterior con sol»).

## 6. Lo que no cambia con el tema

- **Sin personas.** Se ve su mundo y lo que dejan.
- **La escena solo lee el `Momento`** y cuenta lo mismo que el cuento (decisión 18). Lo que el cuento mueve se decide en una función que una prueba pueda leer (como `EscenaHeleno.nave`).
- **Determinista:** el mismo día y la misma hora dan el mismo cuadro. Lo fijo del lugar usa un azar con semilla fija; lo del día, `m.azar(…)`.
- **Igual en claro y en oscuro.**
- **Lienzo de 380 × 285 unidades.**
- **Peso.** El grano va una sola vez. En Helénico hay cuatro capas de sombra en la parte quieta; una escena nueva no debería pasar de seis. Ninguna capa (`saveLayer`) en la parte viva.
- **Lo que cierra la app o no compila:**
  - un `Color` hecho con cuentas que pasen de 1 (para mezclar, `lerp`);
  - `Offset` en un `vararg`;
  - `Path.quadraticTo` (en el arnés no existe: las curvas van con `cubicTo`).
- **Despachos en cero:** la rama del tema en `escenaDe` y en `banderitaHistoria`, sin `else`.

## 7. Cómo se trabaja y cuándo está terminada

1. **Leer** el comentario del calendario del personaje y su cuento. Hacer la lista de lo que tiene que verse y cuándo.
2. **Componer.** Decidir desde dónde se mira, qué va en cada plano, qué enmarca y qué cruza. Escribir la paleta.
3. **Dibujar en el arnés** (la receta está en `docs/historia/informes/P4a.md`) el día normal a las 7:00, las 13:00 y las 21:00. Desde que hay módulos, el arnés compila `vidas/src/main/java`, `escenas/src/main/java` y, de `app/…/ui/escenas/`, solo `GatoCuadro.kt` y `VistaEscena.kt` (con un `object Gato` mínimo); `TemaId` ya no se copia de `ui/Tema.kt`: desde la fase 2 de los módulos (dic 2026) se enlaza `base/…/ui/TemaId.kt`, el único archivo de `:base` que usa el dibujo.
4. **Ponerla al lado de Helénico.** En la misma hoja, arriba Helénico vuelto a dibujar ese día y abajo la escena nueva. Mirarla también ampliada (densidad 2 o 3): el primer plano y la lejanía.
5. **Pasar la lista de la sección 8.** Lo que no pase se arregla antes de seguir. Lo normal son varias vueltas.
6. **Enseñársela al autor.**
   - La primera escena de un **tipo nuevo** (el primer interior, la primera siempre de noche, la primera a bordo, la primera sin agua) se le enseña a tres horas, junto a Helénico, **antes** de seguir con los demás temas de la tanda, y se espera su visto bueno.
   - Las demás se le enseñan al terminar la tanda, cada una junto a Helénico. El PR no se da por bueno hasta que las haya visto.
7. **Las demás hojas:** cada día especial, todos los objetos del día, todos los tiempos y estaciones, y los anchos de 300, 380 y 420.
8. **El barrido:** todos los días de 2026 a 2032 a varias horas, sin ninguna falla.
9. **Capturas en Actions** (`superficies = cuadro`, `temas = <los suyos>`, `solo = true`) y comparar una con el arnés.
10. **El informe de la tanda** lleva, por cada escena, la tabla de las diez reglas con cómo se cumple cada una y qué se adaptó.

## 7 bis. El método para los exteriores

_Ronda de exteriores, 7–8 dic 2026._ El autor vio Colonos (S19) y la orilla de Arcontes (S20) junto a Helénico. El interior (el cuarto del círculo) le pareció muy bien; los exteriores, flojos: «los animales se ven muy planos, los pueblos se ven muy messy, no se ve claramente qué son las cosas, y el fondo más lejano está flojo». No había jerarquía (todo de tamaño y valor parecidos, ninguna masa mandaba), el cielo era de rayas planas, la lejanía tenía una sola capa y la escala de los animales estaba rota. Los dos exteriores se rehicieron con este método y **el autor los aprobó el 8 dic 2026**. Vale para todo exterior nuevo y para rehacer uno.

**Por qué el interior funcionaba y el exterior no:** una sola luz que le da a cada cosa su lado claro y su sombra, pocas cosas y grandes, y un centro. Eso es lo que hay que llevar afuera.

**La lección:** corregir un cuadro añadiendo detalle sobre detalle lo ensucia. Se trabaja al revés: **primero las masas, luego quitar, y solo al final el detalle.**

1. **La hoja de manchas, antes que nada.** El cuadro se tiene que leer en cuatro o cinco masas **a tamaño de teléfono (380 px de ancho) y en gris**: si entrecerrando los ojos no se distinguen el primer plano, el plano medio, la lejanía y el cielo, y no se sabe qué manda, no está. Esa hoja (a las 13:00 y a las 21:00, en color y en gris, junto a Helénico a esas horas) se revisa antes de empezar con el detalle.
2. **Planos por valor.** El primer plano, oscuro y cálido; el plano medio, intermedio, con el claro más luminoso del cuadro donde está su centro; la lejanía, clara y fría, en **tres capas** que se aclaran y se azulean con la distancia; el cielo, con **cúmulos con volumen** (como los de Helénico, con las nubes de `paisaje/`).
3. **Cada cosa, un volumen.** Cara de luz, cara de sombra y sombra arrojada, coherentes con el sol del cuadro. Cada edificio, con **su silueta y su color local**, recortado contra algo de otro valor (nunca gris sobre gris). Las puertas y las ventanas son huecos en sombra con su jamba, no agujeros negros.
4. **Quitar antes de añadir.** De tres a cinco edificios que se lean, no doce. **Nada cruza el centro** por delante de lo importante (ni postes, ni antenas, ni cables). **Nada translúcido** que deje ver lo de atrás. Lo que se quita se apunta y va en el informe.
5. **Un hito en la lejanía** que diga dónde estamos, sacado del cuento: en Colonos, la carretera vieja con sus restos, la gasolinera sin techo y la loma; en Arcontes, el Hermón nevado detrás de la otra orilla y de una sierra.
6. **Animales con volumen, a escala, pocos y bien hechos.** El cuerpo en tres o cuatro volúmenes (el tronco con el anca, el cuello y la cabeza, las patas), cada uno con su color local, su lado en sombra según la luz del cuadro y el vientre en sombra; las patas del lado de allá, un tono más oscuras; un filo de luz en el lomo al amanecer y al atardecer; y su **sombra de contacto** en el suelo, en la pasada de sombras del cuadro (sin capa nueva). Su alto en metros por la escala del cuadro donde pisa: una gallina no mide lo que una puerta. Una postura con carácter, sin contorno. Dos o tres, no más.
7. **A tamaño de teléfono.** Cada hoja se mira a 380 px de ancho, no solo ampliada: lo que ahí no se lee, sobra o está mal.

Lo demás de la guía sigue igual (las diez reglas, la sección 6, el peso). Un cuadro más limpio pesa menos: el tope sigue siendo 1,5 veces Helénico a la misma hora, también de noche. Los ejemplos son los dos cuadros de la ronda: `EscenaColonos*.kt` (con su cámara, `EscenaColonosCamara.kt`, y sus animales, `EscenaColonosBestias.kt`) y la orilla de `EscenaArcontes*.kt` (el pueblo, `EscenaArcontesPueblo.kt`; la lejanía y el cantil, `EscenaArcontesLejos.kt`; los animales, `EscenaArcontesAnimales.kt`); sus imágenes, `referencia_colonos.jpg` y `referencia_arcontes.jpg`. Cómo se hizo y qué se quitó, en `docs/historia/informes/S19.md` y `S20.md`, «Ronda de exteriores».

## 8. Lista de comprobación

Se copia al informe de la tanda, una por escena. Todas tienen que quedar en «sí», o en «no aplica» con su reemplazo.

- [ ] A las 7:00 y a las 13:00 las sombras arrojadas tienen distinto largo y dirección.
- [ ] Cada cuerpo del primer plano tiene lado de luz y lado de sombra.
- [ ] Lo que enmarca da sombra sobre el muro, el suelo y las cosas.
- [ ] La mitad de arriba no está vacía, y cambia de un día a otro.
- [ ] Algo enmarca por arriba sin tapar el sol, la luna ni la banderita.
- [ ] La paleta está escrita al principio del archivo; no hay azul puro ni un color que salga una sola vez.
- [ ] Las sombras son azul violeta, no grises ni negras.
- [ ] La superficie grande cambia de lejos a cerca, y refleja o recibe lo que tiene encima.
- [ ] Las cosas del primer plano son grandes, se enciman y están a distintas profundidades.
- [ ] Ninguna cosa parece puesta para la foto: todas están donde las dejaría alguien, y tienen uso.
- [ ] Al menos dos cosas cruzan las franjas.
- [ ] Las superficies grandes tienen textura y el grano va al final de la parte quieta.
- [ ] A las 21:00 se leen las formas, y cada luz encendida alumbra algo.
- [ ] Ninguna orilla ni loma es una curva lisa, y entre dos materiales hay una franja de paso.
- [ ] Lo lejano tiene varias filas, luz y sombra, algo delante y algo detrás.
- [ ] En un exterior, la hoja de manchas a 380 px y en gris se lee en cuatro o cinco masas, y a ese tamaño se sabe qué es cada cosa (sección 7 bis).
- [ ] No aparece ninguno de los errores de la sección 4.
- [ ] Con lluvia o niebla el cuadro no queda plano.
- [ ] Puesta al lado de la referencia de Helénico, no se ve más pobre en ningún punto.
- [ ] Comparada con el cuadro que mejor hace cada aspecto (sección 2 bis), no se queda corta.
- [ ] De noche hay dos luces de color opuesto y cada una tumba su sombra.
- [ ] El objeto del día se ve a las tres horas, en todos sus dibujos.
- [ ] Lo que el cuento cambia ese día se ve, y una prueba lo vigila.
- [ ] El autor la vio junto a Helénico.
