# Los muebles de la pestaña Diario: la luz de los cuadros

Cómo se llevan los muebles de la pestaña Diario hacia los cuadros de «Otras vidas» sin cambiarlos. Es la receta que el autor aprobó el 14 de noviembre de 2026 con el piloto de Helénico, en su **versión sutil**: el mueble debe seguir viéndose como el de antes, un poco más vivo. Remite a [`ESCENAS.md`](ESCENAS.md) (las diez reglas) sin cambiarlo.

## Qué entra y qué no

- **Entran** los dibujos que se ven en la pestaña Diario:
  - el estante, los volúmenes, la tapa, la libreta y el sobre (`ui/biblioteca/`);
  - el mueble y los compartimentos del Ideario (`ui/ideario/`);
  - el tablero y las notas (`ui/vida/`, `tableroNotas` y `notaTablero`).
- Los mismos dibujos salen dentro de la Biblioteca, la Libreta, los Sueños, el Ideario y las Cartas, y ahí cambian igual.
- **No entran:** las piezas que solo salen dentro (página, pestañas, buzón, fichas, campo, repisa de Obras), los muebles de la pestaña Vida, la pared de `Escena` ni el cielo de los sueños.
- **Nunca cambian:** la silueta, las medidas, las cajas de texto (`cajaTapa`, `rotulo`, `placa`, el nicho de las notas), las animaciones ni las auras.

## Dónde está el código

Desde diciembre de 2026 (fase 2 de los módulos) los muebles están fuera de `app/`, con los mismos paquetes: las rutas cortas de esta guía (`ui/biblioteca/…`) son dentro del paquete `io/github/ruddy2003/vestigium/`.

- `ui/biblioteca/`, `ui/ideario/`, `ui/vida/`, `ui/comun/` y `ui/logros/`: en `muebles/<carpeta>/src/main/java/…` (los módulos `:muebles:biblioteca`, `:muebles:ideario`, `:muebles:vida`, `:muebles:comun` y `:muebles:logros`).
- `ui/muebles/Luz.kt`, los temas (`TemaId`, `Temas`, sus nombres de `ui/nombres/`, `TemaBase.kt` con `Letra` y `PaletaBasica`, `DiseniosBase.kt` con `LetraExtra` y `juegoTonos`, `PaginaTema.kt` con `Pagina`), los trazos de Arcontes, Frente exterior, Galia y Art nouveau (los de Psicodelia siguen en `app/`) y las letras (`res/font`): en `base/` (`:base`).
- Se quedan en `app/`, en su paquete: el reparto de cada mueble (`disenoBiblioteca`, `disenoIdeas`, `disenoVida`, `disenoComun` y `disenoLogros`, en `Reparto<Mueble>.kt`), los seis diseños de Psicodelia (leen la cara y la intensidad del tema), `BibliotecaFrente.kt` (usa el sello de las cartas), `IdeasHeleno.kt` (usa el símbolo de calificación) y las entradas que leen la app (`CampoTema`, `EstanteBiblioteca`, `MuebleIdeas`, `MuebleNotas`, `CampoTexto` y `Piezas`). Tonos, Estilo y `CaraTema.kt` también siguen en `app/`.
- Un archivo nuevo de un mueble va en su módulo y no puede usar nada de `app/` (el tema elegido, la base de datos, los sonidos, las pantallas). Un tema nuevo se agrega también a su reparto, en `app/`.

## La receta (versión sutil)

Las piezas están en `ui/muebles/Luz.kt`, que no usa el motor de los cuadros (los muebles dibujan en píxeles, no en el lienzo de 380 × 285).

1. **Sombra con color.** `Color.Black.copy(alpha = a)` pasa a `sombraMueble(a)` y `Color.White.copy(alpha = a)` a `luzMueble(a)`. La sombra es un violeta muy apagado (`SOMBRA_MUEBLE`) y la luz, crema.
2. **Luz con dirección.** Viene de arriba a la izquierda, igual en todos los muebles:
   - lo que tiene cuerpo lleva su lado de sombra a la derecha (columnas por planos, ánforas con el claro a la izquierda);
   - deja su sombra en lo que tiene detrás o debajo (`sombraContacto`, la sombra de las columnas en el muro).
3. **Nada es liso, sin exagerar.** Pinceladas tenues en las superficies grandes (`pinceladas`, alfa de 0,04 a 0,1). Grano fino al final solo en los muebles grandes (`granoMueble`: estante, libreta, mueble del Ideario y tablero). En los objetos chicos con aura no va grano, porque cuadraría el aura.
4. **La noche, como antes y apenas fría.** El modo oscuro conserva la profundidad que ya tenía cada mueble; solo cambia el color hacia el que oscurece, un negro un poco frío (por ejemplo `0xFF100E16` en lugar de `0xFF0F0C0A`). En la versión fuerte del piloto, la noche era una multiplicación por un aire azul violeta (`deNoche`); al autor le pareció demasiado y se dejó de usar. `deNoche` queda en `Luz.kt` por si se quiere más adelante.
5. **Un tono nuevo por mueble, no el de siempre.** Cada objeto de tema tiene funciones de tono (`t`, `lc`, `cc`, `n`) que también usan la página, el buzón o los muebles de Vida. No se cambian: se agrega una versión para los muebles del Diario (`tm`, `lcm`, `ccm`, `nm`) y se usa solo en ellos.
6. **Menos degradados.** Si un dibujo los tenía de sobra (las 50 manchas del muro del Ideario), pasan a pinceladas opacas. Paparazzi pinta de negro los últimos degradados de una imagen cuando son muchos.

## Cómo se revisa

- **Arnés de escritorio** (fuera del repositorio, en el scratchpad):
  - Compose de escritorio 1.5.12 desde Maven Central. Compila los archivos del tema enlazados más `ui/muebles/Luz.kt`, las interfaces sin su despachador, y un sustituto con `TemaId`, `Pagina`, `Letra`, `LetraExtra` y `simboloCalificacion`.
  - En Compose 1.5, `quadraticTo` se llama `quadraticBezierTo`; el arnés agrega una extensión `Path.quadraticTo` por paquete.
  - Dibuja cada mueble en claro y en oscuro con `CanvasDrawScope` y lo guarda en PNG.
- **Captura** `temaDiarioVara` (superficie `diarioVara`): el cuadro de Helénico a la hora del modo (13 h en claro, 21 h en oscuro) y la pestaña Diario del tema. Se pide con `superficies=diarioVara` y `temas=<los de la tanda>`.
- El autor ve cada tema junto al cuadro de Helénico antes de darlo por bueno.

## Los demás temas

Van después de las escenas S1 a S19 (lo decidió el autor), de 2 a 3 temas por tanda: primero Gótico y Ciudad neón, luego por archivo de época.

---

# Versión 2 (16 nov 2026): muebles rehechos

El autor comparó los 39 temas en capturas (los 34 de antes junto a Frente exterior, Arcontes, Galia, Art nouveau y Psicodelia) y decidió ir más lejos que la versión sutil. Lo de arriba sigue valiendo para lo que no se rehace; esta sección manda en lo que sí.

## Lo que decidió el autor

- **Los 34 Idearios se rehacen.** Estaban muy por debajo de los nuevos: un mueble de frente, el mismo recipiente repetido y adorno solo arriba.
- **Las bibliotecas no se rehacen, se completan** con tres cosas: noche de verdad, tres tipos de entrada y objetos del tema en los huecos. **Cambió el 17 nov 2026:** vistos los tres pilotos, el autor decidió rehacerlas todas (`PLAN_MEJORAS.md`, «Las bibliotecas»).
- **El mueble y la pared de detrás.** Es un interior: nada de paisajes ni exteriores. Sí objetos y sí iluminación. Los Idearios, sin ventanas. **Las bibliotecas pueden tener una ventana** (decisión del autor del 19 nov 2026: le gustan, pero con lógica y no en todos los temas); ver «Las ventanas de las bibliotecas», abajo.
- **El nivel de detalle y de calidad es el de los cuadros** de «Otras vidas» (`ESCENAS.md`).
- **La noche, como la de Galia y Art nouveau:** todos los temas llegan a ese nivel.
- **La noche se enciende con el modo oscuro.** El modo puede ser claro, oscuro, como el teléfono o por hora (claro de día, oscuro de noche).

## Las reglas de un mueble rehecho

Son las diez de `ESCENAS.md` llevadas a un interior (sin ventana en los Idearios; en las bibliotecas, con una si el tema la pide). Si una no se puede cumplir al pie de la letra, se cumple su propósito y se anota.

1. **El encuadre.** El mueble de frente contra su pared. La pared se ve arriba (la corona) y asoma a los lados y entre los objetos. No hay puerta abierta, cielo ni paisaje, ni reflejo de ellos. En los Idearios tampoco hay ventana; en las bibliotecas puede haber una, con las condiciones de «Las ventanas de las bibliotecas».
2. **La luz tiene dirección.** De día viene de arriba a la izquierda, de algo que queda fuera del cuadro (en una biblioteca con ventana, de la ventana):
   - una mancha de luz en la pared, más clara arriba a la izquierda;
   - cada volumen con su lado de luz y su lado de sombra;
   - el mueble deja su sombra en la pared, a su derecha y debajo de cada saliente;
   - cada objeto deja su sombra en lo que pisa y en lo que tiene detrás;
   - dentro de cada compartimento, la sombra de la tabla de arriba.
3. **La noche está al nivel del día.** No es el dibujo de día con un velo.
   - Todo se hunde hacia el color de noche del tema.
   - Alumbran una o dos luces **del tema**, dibujadas en el cuadro (la lámpara, la vela, la pantalla, las brasas), puestas donde su luz caiga sobre la pared.
   - Lo cercano a la luz se enciende: halo en la pared, filo cálido en los cantos que la miran, brillo en los compartimentos vecinos. Lo lejano casi se pierde.
   - Los rótulos se siguen leyendo (contraste de 4.5 a 1 o más sobre su placa).
4. **La paleta es corta y va junta.** De 12 a 18 colores con nombre al principio del archivo. La sombra tiene color (`sombraMueble`), nunca negro ni gris; la luz es crema (`luzMueble`). Los colores se repiten de un objeto a otro. Si el tema tiene cuadro, la paleta sale de la suya.
5. **Nada es liso.** Vetas, pinceladas, desgaste, manchas de uso y grano fino al final (`pinceladas`, `granoMueble`).
6. **Objetos con uso, no adornos en fila.** De 5 a 9 objetos del tema, sobre el mueble, a su pie, colgados de la pared y en los compartimentos vacíos:
   - de alturas distintas, encimados, descentrados, alguno cortado por el borde;
   - puestos donde los dejaría alguien: apoyados, colgados, ladeados;
   - en los temas históricos, cada objeto es de su época y de su lugar. Lo dudoso no se pone.
7. **Los compartimentos varían.** Al menos tres variantes según la `semilla` (otro recipiente, otro desgaste, otra forma de asomar las fichas). Se ve cuántas fichas hay (`n`): más lleno con más. El de «sin tema» se distingue. Se conserva la animación de abrir (`abierto` de 0 a 1).
8. **La composición.** Un punto donde el ojo cae primero, asimetría, y las siluetas de los objetos rompen la línea de arriba del mueble. La caja del rótulo queda limpia.
9. **Lo que no cambia.**
   - El contrato de `DisenoIdeas`: `rotulo`, `placa`, `salida`, las zonas de toque y la animación.
   - El interior, las fichas y sus marcas (`interior`, `forma`, `adornoFicha`, `marcaPostura`, `marcaFijada`), salvo pedido.
   - Sí pueden cambiar `cols`, `proporcion`, `corona`, `base`, `lado` y `hueco`, revisando la vista corta de la pestaña Diario y la pantalla entera del Ideario.
10. **Lo técnico.**
    - Cada Ideario rehecho va en su archivo, `ui/ideario/Ideas<Tema>.kt`, como los temas nuevos.
    - Todo el dibujo es código, determinista (azar con semilla fija) y en fracciones del ancho.
    - **Ningún bucle cuyo paso pueda valer cero.** Si el paso sale del ancho o del alto del lienzo, se protege (`maxOf(1f, h * 0.05f)`). Un lienzo puede llegar con alto cero cuando el mueble no cabe, y un bucle así cuelga la app. `MuebleIdeas` y `EstanteTema` ya no dibujan sin sitio (`sinSitio()`), pero la regla sigue valiendo. Todo mueble nuevo se dibuja en el arnés también con 0, 1 y 5 temas (`ARNES_TEMAS`) y cortado con su placa (`ARNES_MAX`).
    - Pocos degradados (Paparazzi pinta de negro los últimos cuando son muchos) y un dibujo que no pese: el compartimento se vuelve a pintar en cada cuadro de la animación.

## Las bibliotecas: lo que se les agrega

- **Tres tipos de entrada** por tema, elegidos con la `semilla` (como `clase(v.semilla)` en `BibliotecaGalia.kt`). Los tres son objetos del tema, no el mismo con otro color. Se conserva lo que cada entrada dice: el día, el color del ánimo, el grosor según las palabras y la marca de la noche.
- **Objetos del tema** donde las repisas quedan vacías, y los de arriba con uso (regla 6).
- **Noche de verdad** (regla 3).
- No cambia la silueta del estante, sus medidas ni las cajas de texto.

## Las ventanas de las bibliotecas (19 nov 2026)

El autor cambió la regla: **las bibliotecas no pierden las ventanas.** Le gustan, pero con lógica y no en todos los temas. Donde la haya:

- **Es la fuente de luz de día.** La mancha de luz en la pared, el lado de luz de los volúmenes y las sombras salen de ella (el derrame alumbrado, el rayo, la trama en el suelo), no de un foco cualquiera.
- **Cambia de noche.** Deja ver la noche de fuera (la luna, las estrellas) y deja de mandar: alumbra la luz del tema dibujada en el cuadro (el candil, la lámpara), como pide la regla 3.
- **No se come el mueble.** El mueble sigue mandando: la ventana no tapa volúmenes ni el objeto protagonista (en las tres de esta tanda va arriba y a un costado).
- **Solo donde tiene lógica.** Un interior que no la tendría (un sótano, una cueva) se queda sin ella, con la luz de algo que queda fuera del cuadro.

Así lo hicieron las tres de la tanda del 19 nov 2026: Scriptorium (la ventana abocinada arriba a la izquierda, con su rayo de sol; la luna, en los Sueños), Al-Ándalus (la ventana de herradura con su celosía, que dibuja la trama en el derrame y en el suelo; de noche alumbra el candil) y Espacio (el ojo de buey a un costado: de día, la luz fría de los focos del anillo; de noche, el anillo y la Vía Láctea, y manda la lámpara de trabajo). Después, Roma contemporánea (la ventana honda con su persiana verde arriba a la izquierda: de día, el sol rayado por las lamas en la cornisa y en la primera repisa; de noche, la lámpara de pantalla plisada) y Ruta de la Seda, donde la ventana queda fuera del cuadro: solo se ve el dibujo de su reja de palos en la cal, de sol de día y de luna de noche, junto a la lámpara de barro. Las ventanas que ya tenían las bibliotecas de antes (Pirata, Revolución, Ruinas, Navidad y Abismo) no desaparecen al rehacerlas: se quedan si cumplen esto.

## El peso del dibujo

- **Lo fijo no se recalcula por volumen ni por dibujo.** Los caminos, colores y medidas que no dependen del volumen se arman una vez y se comparten; cada volumen solo calcula lo suyo.
- **El peso, por debajo de 1.5 veces el del piloto de Helénico,** en claro y en oscuro: `herramientas/arnes_muebles/medir.sh biblioteca heleno,<tema>` (lo que tarda en grabarse y en pintarse el estante con sus 35 entradas).
- **Vigilar las operaciones** (`ops` y `KB` en la misma tabla), que fue lo que más pesó en Psicodelia: miles de puntos o trazos sueltos que el teléfono vuelve a pintar en cada cuadro mientras se mueve el fondo vivo. Las piezas iguales van en un solo camino con un solo trazo, y el grano en una imagen en caché. Si las operaciones pasan de unas dos veces las de Helénico, se dice qué pieza las gasta.
- Las cinco de la tanda del 19 nov 2026, frente a Helénico (operaciones, claro y oscuro): Espacio 1.29 y 1.36, Al-Ándalus 0.95 y 0.99, Scriptorium 1.19 y 1.26, Ruta de la Seda 0.97 y 1.01, Roma contemporánea 0.85 y 0.83. En tiempo (grabar y pintar), todas entre 1.0 y 1.35.
- Las cinco de la tanda del 22 nov 2026 (operaciones, claro y oscuro): Art déco 0.66 y 0.81, Japón Edo 1.19 y 1.21, Renacimiento 0.56 y 0.53, Egipto 0.57 y 0.52, Romano 0.76 y 0.72. En tiempo, todas entre 0.73 y 1.33 (lo más alto, Art déco en oscuro).
- Las cinco de la tanda del 23 nov 2026 (operaciones, claro y oscuro): Vapor victoriano 0.57 y 0.53, Pirata 0.52 y 0.49, Mongol 0.89 y 0.84, Mesoamérica 0.78 y 0.74, Colonos 0.66 y 0.68. Grabar, entre 0.35 y 0.84 en mediana; pintar, entre 0.58 y 1.33 (lo más alto, Mesoamérica en oscuro y Colonos en claro; en la peor corrida suelta, 1.45, Vapor victoriano en claro). Como la máquina mete ruido, lo justo se mide con varias corridas y se da la mediana y la peor.

## Lo que más se devolvió en las bibliotecas (tanda del 19 nov 2026)

- **Volúmenes chicos y pálidos.** Tienen que llenar unos cuatro quintos del alto de la repisa, con el color del ánimo en todo el cuerpo, no en una franja.
- **Las tres clases que se confunden.** Cada clase de entrada, con su silueta propia (alta y delgada, baja y ancha, blanda), no la misma forma con otro adorno.
- **Una sola temperatura en la paleta.** Hace falta lo cálido y lo frío juntos.
- **El fondo de los casilleros que no deja resaltar los volúmenes.** El fondo, quieto y en otro valor que lo que tiene delante.
- **El estante de los Sueños como un filtro parejo.** Necesita su propia luz (un anochecer con color, el charco de una luz del tema), no el dibujo de día con un velo.
- **Muros de piedras hinchadas o de bloques de regla.** Piedras de caras planas, desiguales, con juntas abiertas y desgaste.
- **Pintura decorativa que grita más que los volúmenes.** Cenefas y pinturas, apagadas y gastadas: lo que manda son las entradas.
- **Falta de un objeto protagonista arriba.** Sobre el mueble, uno que mande (la prensa, el ventilador a medio arreglar), con uso.

## Cómo se revisa

- **Arnés de escritorio** en `herramientas/arnes_muebles/` (ver su `LEEME.md`): dibuja el Ideario y la biblioteca de cualquier tema, en claro y en oscuro, con los archivos reales de la app.
- **Capturas en Actions** de una biblioteca: superficie `bibliotecas` (la del diario) y, desde el 19 nov 2026, `suenos` (el estante de los Sueños con 14 sueños de ejemplo, que en el arnés sale con volúmenes delgados), con `temas=<los de la tanda>`. El libro del día: superficie `tapa`; la libreta de momentos con su índice: superficie `libreta` (la pestaña Momentos de la biblioteca, con dos días).
- **La vara son los Idearios rehechos** (noviembre de 2026), no Galia y Art nouveau: un mueble nuevo no puede verse más pobre que ellos. **En una biblioteca, la vara es el Ideario rehecho de su mismo tema**, puesto al lado a la misma escala (ver «La segunda tanda de bibliotecas», abajo).
- Cada mueble se dibuja, se mira y se corrige al menos tres veces antes de entregarlo, en claro y en oscuro.
- Se compara al lado del Ideario de su tema y con el cuadro del tema si lo tiene.
- El autor ve cada tanda antes de darla por buena. El piloto es Laboratorio, Helénico y Gótico.

---

# La segunda tanda de bibliotecas (22 nov 2026)

Art déco, Japón Edo, Renacimiento, Egipto y Romano. El autor devolvió una primera entrega de cuatro de ellas: «el nivel está muy por debajo del Ideario». Se habían comparado con la biblioteca de Helénico; fue un error. Lo que salió de rehacerlas vale para las que faltan.

## La vara de una biblioteca

**Es el Ideario rehecho de su mismo tema** (no el piloto de Helénico), puesto al lado a la misma escala en cada hoja: Ideario, biblioteca y Sueños, en claro arriba y en oscuro abajo, y recortes a tamaño real de una repisa junto a un casillero del Ideario. La biblioteca es otro mueble del mismo taller y de la misma casa. Se le copia el oficio al Ideario, no los objetos. Se compara en siete puntos:

1. **El mueble, una pieza con oficio y con cuerpo,** no tablas finas entre dos postes: cornisa o remate con sus molduras, friso, costados con grueso, divisiones con moldura, zócalo o patas, herrajes. Se ve su hondura: el canto de dentro de costados y repisas, y la sombra de la tabla de arriba en cada hueco.
2. **Color decidido** en la pared (con su decoración) y en el interior de los huecos, que contrasta con lo guardado. Paleta corta pero saturada, con claros y oscuros de verdad; nada de grises y pardos con el ánimo en pastel lavado.
3. **Lo guardado, grande y modelado:** cada entrada llena del 80 al 90 % del alto de su hueco, con tono base, plano de luz, plano de sombra, un brillo, sus detalles finos (costuras, cordeles, clavos, vetas) y su sombra en la repisa y en la vecina. Las tres clases son tres objetos que se entienden de un vistazo, no tres prismas con una etiqueta.
4. **La corona, un bodegón solapado:** una pieza grande que manda, objetos unos delante de otros, cada uno con su sombra en la pared, algo colgado y la pared decorada alrededor. No cosas chicas en fila sobre un paño vacío.
5. **El pie:** suelo con dibujo (alfombra, tatami, mosaico) y objetos modelados cortados por el borde.
6. **La noche con drama:** una llama dibujada que arde y tiñe la pared de su color, lo cercano encendido con su filo de luz y lo lejano hundido en un oscuro con color, nunca en un gris azulado parejo.
7. **El acabado:** bordes nítidos, filete de luz en cada canto que mira a la luz, línea de sombra bajo cada cosa, grano fino encima. Nada de planos lisos grandes.

Se hacen muchas vueltas (al menos ocho), y no se entrega mientras el Ideario se vea claramente mejor en alguno de los siete puntos.

### La cohesión con el Ideario (decisión del autor, 24 nov 2026)

Tras ver las cinco tandas, el autor pidió más cohesión entre la biblioteca y el Ideario de cada tema: «no deben verse iguales, pero sí que tengan más cohesión». Lo hecho hasta la quinta tanda se queda como está; rige para las bibliotecas y las libretas que faltan. Los dos casos que señaló: el Ideario de Galia está afuera (bajo el techo de paja, con el campo al pie) y su biblioteca quedó dentro de la casa; y hay temas con la pared gris en el Ideario y azul o verde en la biblioteca (Tierras Antiguas, Ciudad verde, Horror cósmico).

Puestos uno al lado del otro, los dos muebles se leen como del **mismo sitio**:

- **El mismo lugar.** Si el Ideario está al aire libre, la biblioteca también, o es el mismo espacio visto desde otro lado (el mismo alero, el mismo paisaje al fondo). Si es un interior, el mismo cuarto o su continuación.
- **La misma pared o fondo:** el mismo material y la misma familia de color. Puede cambiar el matiz, la decoración o lo que cuelga; no el material y el color a la vez.
- **La misma luz:** entra del mismo lado de día y de noche arde la misma clase de llama o lámpara, con la misma temperatura.
- **Las mismas maderas, metales y telas,** y el suelo del mismo material.
- **Algo del Ideario, citado y no copiado:** uno o dos objetos suyos reaparecen en otra postura o en otro uso.

Sigue valiendo lo de antes: es otro mueble, con otros objetos y otro encuadre. Se comprueba en la hoja de entrega, entrecerrando los ojos: las dos columnas tienen que parecer la misma casa a la misma hora. La dirección de cada tema empieza por una lista de lo que comparte con su Ideario (lugar, pared, luz, materiales, objeto citado) y otra de lo que cambia.

## Lo que salió

- **El día se lee igual de grande en las tres clases de entrada** (unos 16 sp): la etiqueta crece lo justo. En las entradas angostas, cuidar que no tape el objeto (quedó flojo en Japón Edo y Romano).
- **De noche el ánimo usa su color de día.** En modo oscuro, `Tonos.valencia` da el color de la escala de noche del tema (`juegoTonos(tema, true)`), pensada para la interfaz: el ánimo de en medio pasa de claro a casi negro y los volúmenes claros salen negros. Aquí la entrada es un objeto del cuarto: `tonoDeDia<Tema>` ubica el color en la escala de noche (el tramo y la fracción que más se le acercan) y toma el mismo punto en la de día; si no está en la escala, lo deja igual. Después, la luz dibujada lo apaga según la distancia. Las bibliotecas rehechas antes no lo hacen (decisión pendiente en `docs/PENDIENTES.md`).
- **Las texturas, como baldosa pintada una vez** (el grano del galuchat, el ladrillo, las escamas de la palmera, el papel) y repetida, no punto por punto.
- **Lo fijo, pintado una sola vez:** la corona y el pie se pintan en una imagen guardada por tamaño y modo, y en cada dibujo solo se pega. Ojo con la memoria (Egipto guarda hasta ~12 MB; Renacimiento, ~2.8 MB por modo) y con que no se vea costura entre lo guardado y lo demás: si el borde no cae en un píxel entero, lo guardado y lo que sigue se solapan un píxel, o asoma el fondo en una línea a todo el ancho (pasó en Japón Edo y en Egipto: la imagen llega ahora al píxel entero de abajo y, debajo de esa fila, lleva la corona corrida un píxel; ver `CapaEdo.pegar`). Lo mismo vale para lo que se pinta en cada dibujo: dos piezas que se tocan en un borde a medio píxel dejan asomar el fondo (cada una cubre solo su parte de esa fila). Se solapan: antes de pintarlas, va debajo esa fila entera, de píxel entero y del color de una de las dos, solo a lo ancho de las dos (si se pasa de ellas, sale un punto oscuro en el extremo). Cambiar el recorte o el tamaño de una pieza para redondear el borde no sirve: Skia pinta distinto todo lo de dentro. Se revisa a tamaño real y con varios anchos y densidades de pantalla, porque depende de dónde cae el borde (el arnés dibuja la biblioteca siempre a 1080 px y 2.625; para otros tamaños hace falta un dibujo aparte con otra `ImageComposeScene`). La prueba más segura: dibujar el mueble sobre un fondo de otro color (magenta) y compararlo con el normal; lo que cambia dentro del mueble es fondo que asoma.
- **Las ventanas, según el lugar:** Art déco, sótano sin ventana (de día, el haz de la calle por la escalera; de noche, el aplique); Japón Edo, el ranma (celosía alta); Renacimiento, la impannata (ventana de tela encerada); Egipto, sin ventana (el sol de la puerta y, de noche, dos lámparas); Romano, un ventanuco de espejuelo y la linterna.
- **Las marcas inventadas se revisan contra símbolos reales:** se quitaron un orbe con cruz y una cifra suelta. Ninguna marca puede leerse como letra, cifra, cruz u otro signo conocido.

## Cómo se itera

- **Gradle entero, solo al final.** Para cada vuelta, se compilan solo los archivos del tema con el compilador de Kotlin suelto (el `kotlin-compiler-embeddable` 2.1.0 que ya está en la caché de Gradle) contra el jar del arnés ya compilado (`herramientas/arnes_muebles/build/instantaneas/classpath.txt`, con `-Xfriend-paths=<el jar>` y `-module-name main`), y se dibuja con `arnes.DibujarKt` poniendo esas clases delante en el classpath. Si el objeto del tema cambia o el archivo del tema usa un `const val` de `Biblioteca<Época>.kt`, ese archivo entra también en la compilación (las constantes se copian en quien las usa). Una vuelta tarda uno o dos minutos.
- **Con varios agentes a la vez, Gradle se queda sin memoria.** La compilación entera del arnés pide unos 4.5 GB, en proceso (`-Dorg.gradle.jvmargs=-Xmx4608m` y `-Pkotlin.compiler.execution.strategy=in-process`); con 3 GB se ahoga. Nunca `gradlew --stop`, que detiene también los demonios de los demás agentes: el propio se cierra por su número de proceso.
- **`ARNES_TEMAS` y `ARNES_MAX` no cambian la biblioteca** (son del Ideario). Los casos raros de la biblioteca se prueban moviendo `ARNES_HOY` (por ejemplo, el 1 de un mes y el 2 de diciembre).

---

# La tercera tanda de bibliotecas (23 nov 2026)

Vapor victoriano, Pirata, Mongol, Mesoamérica y Colonos, con la misma vara que la segunda tanda (el Ideario de su tema, al lado y a la misma escala) y tres rondas cada una. Lo que se aprendió en las revisiones vale para las que faltan.

## La luz

- **La luz pinta lo que toca; no es una franja encima.** El sol de la ventana, el ocaso de los Sueños en claro y la luna de los Sueños en oscuro no se dibujan como una banda translúcida puesta sobre el dibujo terminado: esa banda se lee como un velo o como un vidrio. Se pinta cada superficie que la luz alcanza (la pared, la cornisa, el canto de una tabla, el frente de un volumen, el suelo) con el color que tendría bajo esa luz, y la mancha se quiebra en cada plano: se corre donde la pared queda más atrás que el mueble, se corta en el canto de cada tabla y no entra en la sombra franca de lo que tiene delante. Fuera de la mancha, lo de siempre; dentro, la misma cosa más encendida y con la temperatura de esa luz. En el aire, a lo sumo, un rastro muy tenue.
- **La noche: dos o tres charcos cálidos unidos por un degradado, y entre ellos oscuridad con color.** Cada luz del tema (la lámpara, el fogón, una vela en un hueco, la estufa al pie) abre su charco: lo cercano se enciende y echa su filo de luz. De un charco al otro se pasa por un degradado, no por escalones ni por tramos. Lo de en medio se hunde en el oscuro propio del tema (un añil, un verde botella, un rojo de sangre de toro), nunca en gris ni en lila.
- **Lo claro lejos de la lumbre se hunde como lo demás.** El papel, el crema y las etiquetas que de día son claros no se quedan claros de noche lejos de la luz, ni se vuelven lilas o grises: se apagan hacia el oscuro del tema y se siguen leyendo. Y el mueble no se va a negro: conserva su color, apagado, para que se lea su madera.

## Lo guardado y lo que acompaña

- **Lo que acompaña en los huecos con pocas entradas es grande y va agrupado:** ocupa del 70 al 90 % del alto del hueco, con dos o tres cosas solapadas (una alta detrás y algo bajo delante), no piezas chicas sueltas en fila. En un hueco muy ancho, dos grupos distintos.
- **Cada volumen dice su día y su mes, legibles, en su etiqueta, y nada más.** Ni textos bordados, pintados o estampados en el cuerpo, ni números o letras inventados en los objetos (en Mongol se quitó un texto bordado; los relojes y manómetros van sin cifras).
- **Los volúmenes varían dentro de su clase:** el alto, el ancho, un ladeo contra el vecino, la etiqueta o la tablilla a otra altura, el largo del lazo, el desgaste. Si no, la repisa se lee como una valla.
- **Cuidado con las siluetas que se leen como otra cosa.** Se miran a tamaño de teléfono, preguntándose qué más podrían ser: una luna llena que parece un ojo (va mejor una media luna recortada), un paquete de tejadillo que parece un cartón de leche, dos postes con un brazo que forman una letra, dos agujeros de una hebilla que parecen ojos, los cabos de un nudo que dibujan una letra.

## Lo técnico

- **Gradle del arnés necesita más memoria:** la compilación entera se quedó sin memoria con 3 GB. Se pasa en la orden `-Dorg.gradle.jvmargs=-Xmx5g` (o 6 GB) con `-Pkotlin.compiler.execution.strategy=in-process`, sin cambiar `gradle.properties`, y nunca dos a la vez en la misma máquina.
- **Lo fijo, en una o dos imágenes guardadas por modo, sin pasar de unos 3 MB por pantalla a 1080 px** (en esta tanda, de 2.1 a 3.0 MB; con 1440 px, casi el doble): lo que crece con el número de repisas (el cuerpo, los cajones del pie) se pinta en cada dibujo. Si el diario y los Sueños guardan cada uno su imagen, al visitar las dos pantallas se suman.

---

# La cuarta tanda de bibliotecas (23 nov 2026)

Art nouveau, Tierras Antiguas, Templario, Ciudad neón y Prehistoria, con la misma vara que las dos tandas anteriores (el Ideario de su tema, al lado y a la misma escala) y dos rondas de revisión cada una, después de las vueltas propias de cada agente. En las cinco, el mismo agente hizo después la libreta de momentos nueva y las mejoras simples de la tapa (abajo, «Decisión del 23 nov 2026 y segunda vuelta»).

## Qué es cada mueble

- **Art nouveau:** la biblioteca abierta de caoba del despacho de la tienda del taller, con papel-cuero dorado en los casilleros, el ramo en el jarrón arriba y, de noche, el aplique, el quinqué y la palmatoria; las entradas son el tomo de la revista, el rollo de carteles y el legajo de cartas.
- **Tierras Antiguas:** el armario de la crónica, de roble ahumado, en la sala de arriba de la posada del paso, contra el enlucido de lapislázuli sembrado de oro y con la ventana de vidrios en rombo en escorzo; arriba manda la drusa de amatista; las entradas son el tomo de la crónica, el rollo de varillas y el envoltorio de cartas en paño de lana.
- **Templario:** el armario-estante de cedro de la cámara alta, contra la cal con despiece fingido a la almagra y con el ajimez en el costado; las entradas son el libro de la casa, el estuche de cuero hervido y la escarcela de las cartas.
- **Ciudad neón** (solo oscuro): la alacena de laca roja del cuarto de arriba del puesto, contra el azulejo jade, con la ventana al callejón y el acuario encima; las entradas son el cartucho de datos, la lata de té y el saco de cordón de repartidor.
- **Prehistoria:** el andamio de varas de la boca de la cueva (postes de pino con su horqueta y zarzos atados con cuero crudo), con la piel tensada en su bastidor arriba y el hogar de lajas al pie; las entradas son el hueso de cuenta con sus muescas, la bolsa de piel y la piel enrollada.

## Lo que salió de las revisiones

- **Siluetas que se leían como otra cosa** (se miran a tamaño de teléfono): el hueso de cuenta, como un muslo de pollo (quedó de marfil viejo y mate, hincado en un pie de barro, con una sola cabeza); unos rollos, como botes; el saco de cordón, como una bolsa de regalo (ahora es de repartidor, con la boca caída a un lado y el cordón en un solo cabo con nudo, sin lazo); el globo de una lámpara, como una cara (ahora lleva una cenefa grabada continua).
- **Los signos se leen como letras:** un zigzag en el cuero se leía como letra; quedó una banda de dientes chicos.
- **Ni objetos de otra época:** un sobre se leía como de correo de hoy.
- **Lo que llena una superficie, sin rayarla:** un legajo rayado no se leía como papel; quedó como un fajo de sobres de un solo tinte.
- **El fondo de las repisas sale del lugar:** un fondo de un color ajeno al tema (azul marino en una cueva) se cambió por la pared de la cueva en sombra, parda, con su relieve y su humedad.
- **La luz de una ventana no puede parecer gente:** las dos luces de un ajimez, como dos manchas pálidas de pie, se leían como dos figuras. Se tienden y alargan con el ángulo del sol, unidas por la sombra del parteluz, y pintan lo que tocan (la regla de la tercera tanda).

---

# La quinta tanda de bibliotecas (24 nov 2026)

Napoleónico, Horror cósmico, Galia, Revolución francesa y Ciudad verde, con la misma vara (el Ideario de su tema, al lado y a la misma escala) y dos rondas de revisión cada una, después de las vueltas propias de cada agente. En las cinco, el mismo agente hizo después la libreta de momentos nueva y las mejoras simples de la tapa (abajo, «Decisión del 23 nov 2026 y segunda vuelta»).

## Qué es cada mueble

- **Napoleónico:** la librería de campaña del oficial de estado mayor (cajas de caoba con cantoneras de latón, forradas de paño verde por dentro, apiladas para hacer el estante) en el cuarto de una casa requisada, contra el enlucido amarillo Imperio, con el globo, la lámpara bouillotte y la trompa arriba; las entradas son el tomo de tafilete, la caja de archivo jaspeada y el ridículo de seda.
- **Horror cósmico:** la librería que un carpintero de ribera hizo con la teca de un barco, en la sala de lectura de arriba del archivo del pueblo de pescadores, contra el papel pintado de escamas verde mar, con la ventana de guillotina empañada y la lente del faro arriba; las entradas son el libro de registro hinchado por la humedad, la botella lacrada y el fardo en un trozo de vela.
- **Galia:** el estante de las cuentas de la casa grande, un bastidor de roble labrado a azuela contra el barro bañado de almagra, bajo el alero por dentro, con la tinaja, el ánfora, el cuerno y las mantas a cuadros arriba y el hogar al pie; sin ventana (la luz es la de la puerta); las entradas son la funda de lana a cuadros con tablillas, el cofre de mimbre y el zurrón de cuero.
- **Revolución francesa:** la librería pintada de sangre de toro, con los casilleros verde cardenillo, de la trastienda de la imprenta del barrio, contra el yeso con los pliegos tendidos a secar, con la caja de tipos arriba, la ventana del cajista y la estufa al pie; las entradas son el tomo en cartoné, el fajo de folletos atado con cinta y el rollo de carteles.
- **Ciudad verde:** la librería de roble de la biblioteca municipal, subida al cuarto de lectura bajo el lucernario roto, contra el yeso verde agua desconchado con el herbario tendido, con la máquina de escribir y la damajuana con un helecho arriba y el anafre al pie; las entradas son el libro salvado, la botella de las hojas enrolladas y el fardo de tela encerada.

## Lo que salió de las revisiones

- **La luz de ventana no es una franja encima:** en tres de las cinco, el sol entraba como franjas diagonales translúcidas puestas sobre el dibujo. Se rehízo como parches que pintan cada plano con su quiebre (la regla de la tercera tanda), y la luz de la puerta de Galia, que caía como una banda sobre la tinaja, pinta ahora el material de cada objeto.
- **Las tres clases de entrada se distinguen por la silueta:** unas se leían «libros, libros, libros»; la segunda y la tercera clase tienen que ser otra cosa a la primera (una botella con hombros y cuello, un fardo blando con su cordel).
- **La noche no es pareja:** un bastidor que de noche quedaba de un solo tono se partió en el oscuro con color del tema y la luz cálida junto a la lumbre.
- **Los Sueños, sin velo:** un velo rosa (el ocaso) o azul pizarra (la luna) sobre todo el estante se devolvió; el ocaso, bajo y melocotón, no naranja saturado, con el violeta solo en las sombras, y la luna en un parche chico de azul hondo con su filo.
- **Siluetas que se leían como otra cosa:** un salvavidas con cuatro ligadas iguales hacía una cruz en un círculo (quedaron tres ligadas desiguales); un cuerno colgado parecía un arco (ahora cuelga de un clavo por la boca); un fardo de tela parecía un pan (quedó como paquete, con sus esquinas y su cordel); un farolillo de lata agujereada parecía un rallador (lleva su puertecilla).
- **La tarjeta no tapa la entrada:** la tarjeta del día tapaba casi entera la bolsa de seda; quedó chica, colgada del cordón.

---

# La sexta tanda de bibliotecas (27 nov 2026)

Terminal, Botánico, Navidad, Distopía y Frente exterior, con la misma vara (el Ideario de su tema, al lado y a la misma escala) y, por primera vez desde el principio, con la cohesión con el Ideario («La cohesión con el Ideario», arriba). Dos o tres rondas de revisión cada una, después de las vueltas propias de cada agente. En las cinco, el mismo agente hizo después la libreta de momentos nueva y las mejoras simples de la tapa (abajo, «Decisión del 23 nov 2026 y segunda vuelta»).

## Qué es cada mueble

- **Terminal** (solo oscuro): la estantería de chapa de oficina pintada de beis gastado, en el mismo cuarto que el bastidor del Ideario, contra la misma pintura azul pizarra, con el tablero perforado de fondo en cada casillero y el armario bajo con cerradura; arriba, la computadora transportable (su pantalla es la luz del cuadro), la impresora de agujas con el papel continuo en zigzag y un banderín impreso de puntos; al pie, el monitor ámbar en el suelo, la caja del papel continuo y la papelera de rejilla. Las entradas son la funda del disquete de 5¼, el carrete de cinta magnética y el revistero de listados, con el día en cinta de rotular. Alumbran la pantalla cian arriba, el interruptor rojo de la regleta a media altura y el monitor ámbar al pie; en los Sueños, el salvapantallas con su luna.
- **Botánico:** la librería empotrada de roble claro en la otra pared del gabinete del naturalista, contra el mismo enlucido verde salvia: pilastras acanaladas, cornisa con su gola y repisas con el fleco de cuero claveteado, sin fondo propio (entre las tablas se ve la pared). Arriba manda la caja de Ward, con los folios de la flora y el salacot, el microscopio, el quinqué de pared y la caja de insectos colgada; al pie, la caja de embarque de los especímenes, el farol de campo y la palmera en su maceta. Las entradas son el cuaderno de campo, el frasco de semillas y la talega. De noche, el quinqué, una palmatoria en un hueco y el farol del pie, con lo demás hundido en el verde petróleo del Ideario; en los Sueños, el último sol y la luna en parches con borde.
- **Navidad:** la alacena de las cartas, de pino pintado de rojo de almagre con los filetes verdes del aparador del Ideario, en el otro lienzo de la misma cocina (la pintura verdosa, la cenefa y el azulejo crema), con la ventana nevada arriba a la izquierda; arriba manda el abeto en maceta con sus esferas y la tira de bombillas; al pie, la esquina de la cocina de hierro, el cesto de leña y el taburete con la labor. Las entradas son el álbum de las tarjetas, el regalo y el calcetín de lana colgado de su gancho. De noche, la vela de la cornisa, la de un hueco y la lumbre de la cocina, con las manchitas de color de las bombillas, y lo lejano en el verde azulado de la cocina a oscuras.
- **Distopía:** la estantería abierta de chapa del archivo del ministerio, en la pared de enfrente del mismo sótano que el archivero del Ideario (crema sucio arriba, verde gris abajo, la tubería del techo, el linóleo); arriba manda la multicopista de tambor, con el papel, la lata de tinta, la taza con lápices y el flexo del Ideario, y en la pared la boca del correo neumático con su cesta; al pie, las cajas de archivo, la estufa eléctrica y el saco de la incineradora. Las entradas son el archivador de palanca, la cápsula del correo neumático (con su ventanilla y el expediente enrollado dentro) y el legajo atado con balduque y su precinto. De día, el tubo fluorescente; de noche, el flexo, la lámpara de inspección enjaulada a media altura y la estufa; en los Sueños, el tragaluz de la acera.
- **Frente exterior:** el estante abierto del archivo de la célula, de chapa esmaltada color hueso con su capota curva y el friso de consola oscura con pilotos, en otro tramo de la sala de radar del Ideario, contra el mismo muro de sillares verdosos con sus raíces y el tubo de cobre; arriba, la radio de maleta abierta con su manipulador y el auricular, el panel de vidrio grabado, las latas de microfilm y la carta estelar clavada; al pie, el cargador de baterías de válvulas, las cajas de equipo y el rollo de cable. Las entradas son el cartucho de datos, el tubo de la carta estelar y la valija de correo. De día, la lámpara de cúpula colgada; de noche, la cúpula, el aplique rojo de cuarto oscuro de un hueco y las válvulas del cargador, con el vidrio grabado en turquesa; en los Sueños en oscuro manda el vidrio.

## Las libretas y las tapas

- **Terminal:** la consola de registro: la teleimpresora en su pie de chapa, con el papel continuo que sube del carro con el nombre y la cuenta, y lo impreso que cae doblado en el cesto de alambre; la alumbran el flexo del Ideario y el fósforo cian de fuera del cuadro. El índice: trozos del papel continuo con el día impreso y la marca de rotulador del ánimo (sin ánimo, la línea de corte). La tapa: el disquete descansa en la chapa de la estantería, con el fósforo frío en un canto y el ámbar en el otro.
- **Botánico:** el herbario de momentos: la carpeta de tela verde con el lomo y las puntas de piel, sus cintas y el grueso de los pliegos, en el caballete de mesa del gabinete, con un pliego de herbario de pie delante, el quinqué y la lavanda a secar. El índice: pliegos en miniatura con una hoja prensada del color del ánimo (sin ánimo, el sobrecito). La tapa: el tablero de roble y, de noche, la vela chica en su palmatoria y el frío en el lomo.
- **Navidad:** la cajonera de adviento en la mesa de la cocina, bajo la ventana: 24 cajoncitos en orden revuelto que se abren uno por casilla escrita y el cajón largo donde se guardan los fajos pasadas las 24; de noche, la vela y la luz fría de la nieve. El índice: frentes de cajoncito con el panel del color del ánimo (sin ánimo, el pino sin pintar y el tirador desnudo). La tapa: el tablero de pino, la vela y las bombillas de noche y el filo frío de la nieve.
- **Distopía:** el expediente de momentos, la carpeta manila gruesa de folios atada con balduque, de pie en el atril de chapa de la mesa del registro, con el sello, el tampón y el pincho de las papeletas; de noche, la lámpara colgante de tulipa y la luz fría de la calle por el tragaluz. El índice: camisas de cartón del color del ánimo (sin ánimo, el folio suelto con su clip). La tapa: el linóleo de la misma mesa, la lámpara de la libreta de noche y la luna en el sueño en lugar del haz del reflector, que era un velo.
- **Frente exterior:** el cartucho de datos de pie en la ranura de la grabadora, en el pupitre de grabación, entre el flexo atornillado al muro y el osciloscopio. El índice: cartuchos chicos con la cabecera del color del ánimo (sin ánimo, el aluminio desnudo y sin pestaña). La tapa: la mesa de la consola, el piloto ámbar como llama de noche y el verde del radar en el sueño.

## Lo que salió de las revisiones

- **La cohesión salió a la primera en las cinco,** porque cada dirección empezó por las dos listas: lo que comparte con el Ideario (el lugar, la pared, la luz, los materiales y un objeto citado) y lo que cambia (el mueble, los objetos y el encuadre). El resultado es el mismo cuarto visto en otra pared: junto al bastidor, en el otro muro del gabinete, en el otro lienzo de la cocina, enfrente en el sótano, otro tramo de la sala de radar.
- **La cohesión también es de noche:** lo lejano se hunde en el oscuro del Ideario. Se devolvió Navidad, que se hundía en granate cuando su Ideario se hunde en verde azulado (ahora la madera roja va a un vino hondo con las sombras y los cantos fríos de ese verde), y Distopía, que de noche salía amarillenta (ahora los charcos son más cortos y lo demás vuelve al gris verdoso azulado del sótano).
- **Un mueble de otro color que la pieza del Ideario vale si lo atan la pared, la luz y un detalle citado:** la alacena roja de Navidad va contra la misma pared que el aparador crema, con la misma luz, sus filetes verdes y la puntilla de papel calado del aparador colgada del canto de cada tabla.
- **Dos temas de la misma tanda no llevan el mismo objeto en el mismo sitio:** Distopía y Frente exterior pusieron los dos una estufa eléctrica al pie; Frente exterior la cambió por el cargador de baterías de válvulas.
- **Las etiquetas del día, del material del Ideario:** en Terminal, la cinta de rotular oscura con la letra clara (la de los rótulos de su Ideario) quitó la reja de cuadros claros que hacían las etiquetas blancas sobre la estantería oscura.
- **Lo lejano se hunde en valor pero conserva el matiz del ánimo:** lejos de la luz, un volumen se oscurece sin volverse gris, y su color se sigue distinguiendo del de su vecino.
- **En el índice de la libreta, el color del ánimo ocupa al menos un tercio de la pestaña,** para que la reja de un mes se lea por colores a tamaño de teléfono. Se devolvieron Navidad (un lazo chico; ahora, el panel entero del frente del cajoncito), Frente exterior (la pestaña de escritura sola; ahora, toda la cabecera del cartucho) y Botánico (ahora, la hoja prensada llena la mitad de abajo del pliego). El día sin ánimo se sigue distinguiendo por la forma, no por el color.
- **El objeto de la libreta se lee a la primera:** la carpeta del herbario de Botánico parecía una pizarra hasta que llevó delante, de pie, un pliego de herbario con su planta prensada, y la carpeta, su grueso, el lomo con nervios y las cuatro puntas.
- **Lo que se devolvió por parecer otra cosa** (a tamaño de teléfono): la cápsula del correo neumático, como una lata o una pastilla (ahora con los topes de fieltro más anchos que el cuerpo y la ventanilla con el expediente enrollado); una bombilla roja suelta, como una cereza; una lata de pie, como la tapa de un inodoro; los escarabajos de la caja de insectos, como arañas (ahora de cuerpo ovalado y patas cortas y dobladas); un regalo blanco con la cinta roja en cruz (en Navidad no hay cruces de cinta sobre papel claro); y el mes en números romanos en los volúmenes («x»), como una marca (va en letra: «nov.»).

---

# La séptima tanda de bibliotecas (28 nov 2026)

Abismo, Soviético, Refugio, Orden y Arcontes, las cinco que faltaban, con la misma vara (el Ideario de su tema, al lado y a la misma escala) y, como la sexta, con la cohesión con el Ideario desde el principio. Dos o tres entregas cada una, después de las vueltas propias de cada agente; aprobadas por quien dirige. Esta vez cada rama trajo solo la biblioteca: la libreta de momentos nueva y las mejoras de la tapa de estos cinco temas las dejó el autor para después. Las comprobaciones de la mezcla, el peso y las juntas: `docs/PENDIENTES.md`, «Séptima tanda».

## Qué es cada mueble

- **Abismo:** el armario de las bitácoras del patrón, empotrado en el costado del mismo pañol de buceo del barco esponjero del Ideario (el Ideario mira el mamparo de proa; esta es la otra pared). De teca, con la cornisa de cordón tallado, los costados gruesos con su bisel, cantoneras de latón y una barandilla de mar de latón en el canto de cada tabla; sin fondo propio: entre las tablas se ve el mismo forro de tablas blanco roto del Ideario, con su salitre y sus clavos con óxido. Arriba manda la bomba de aire de dos volantes, unida por la manguera a la tubería de cobre que en el Ideario entra por arriba, con el cabo de vida adujado tumbado en la balda (el chicote y su guardacabo cuelgan por el canto), la caracola y la aceitera; en la pared, el ojo de buey y el cabillero con la sondaleza; al pie, sobre la cubierta calafateada del Ideario, el cofre de marinero, el anafe de barro con sus brasas y la garrafa forrada de mimbre. Las entradas son el cuaderno de bitácora, el petate de lona y los rollos de cartas náuticas en su funda de hule. De día, la luz de la escotilla, de arriba a la izquierda como en el Ideario, y el mar claro en el ojo de buey; de noche, el mismo farol de latón del Ideario, colgado del bao, el farolillo de cardán de un hueco y las brasas del anafe, con lo demás en el azul verdoso hondo del Ideario y la luz viva del mar en el ojo de buey. Del Ideario vuelven también la teca, el latón y las esponjas, aquí en la red colgada.
- **Soviético:** la estantería abierta de roble barnizado de la biblioteca del club de la fábrica, en la otra pared del mismo cuarto que el fichero del Ideario, sin ventana como él: cornisa escalonada en tres pasos, friso con un filete negro y su chapita de inventario, costados con grueso y zócalo pintado de negro con los golpes de las escobas. Sin fondo: entre las tablas se ve la misma pared a dos tonos del Ideario (la cal amarillenta arriba y el óleo azul apagado abajo, con su raya a la misma altura), y al pie, el mismo parquet en espiga. Arriba manda el proyector de cine de 16 mm con sus dos bobinas, con las latas de película, el vaso de té en su podstakánnik del Ideario y la regla en T en diagonal; en la pared, el altavoz de la radio por cable y un pliego de prueba de imprenta; al pie, la pila de periódicos atada con bramante, las valenki del guarda y el receptor de válvulas sobre un taburete. Las entradas son el libro de tela de la biblioteca (con la ficha de préstamo de raya roja, la de las fichas del Ideario), el cartel enrollado y el bote de pintura de carteles. De día, la luz fría y alta de arriba a la izquierda; de noche, la lámpara colgada de vidrio verde (el vidrio y la bombilla cálida de la lámpara de mesa del Ideario), la lámpara de pinza del costado izquierdo y el dial del receptor, con lo demás en el azul verdoso hondo del Ideario; en los Sueños, el último sol y la luna por una ventana fuera del cuadro. El ábaco del Ideario vuelve de pie en un hueco.
- **Refugio:** la librería de pared de la sala de lectura, de chapa esmaltada verde agua de los años cincuenta (las esquinas de arriba redondeadas, la cornisa de canto redondo con la rejilla del altavoz en el friso, junquillos y botones cromados, tablas con canto de aluminio acanalado y su portarrótulos, patas cónicas abiertas), contra el mismo muro de bloques crema del cuarto de registros del Ideario, con su zócalo verde azulado y la canaleta de cables; el fondo de cada hueco es melamina del acero oliva del armario del Ideario. Bajo tierra y sin ventana, como el Ideario. Arriba manda el monitor de las bombas, con su pantalla redonda de fósforo, junto a la garrafa de agua purificada bajo el grifo de la tubería, las fundas de discos y el casco del Ideario boca arriba, de frutero, con los tomates; en la pared, el reloj de rayos y el esquema de la depuradora; al pie, sobre la rejilla del Ideario, la bandeja hidropónica bajo la lámpara de cultivo del Ideario, el cajón del economato con la regadera y el bidón del agua. Las entradas son la carpeta de vinilo, el tarro de conserva del huerto hidropónico y la bolsa de papel del economato. De día, las luminarias del techo, fuera del cuadro arriba a la izquierda; de noche, las mismas luces del Ideario (el fósforo verde de la pantalla arriba, la luz de guardia ámbar del costado derecho y el tubo rosa de la lámpara de cultivo al pie), con lo demás en el mismo verde negro azulado; en los Sueños en claro, el anochecer del refugio, con las luminarias bajas.
- **Orden:** la librería encadenada de la sala capitular, en el arco de al lado de la cajonera de planos del Ideario: pilares de viga de acero remachada con capitel y basa de latón, cornisa honda con el friso de esmalte carmesí y sus pináculos, repisas de perfil en U con la barra de latón de la que cuelga la cadena de cada manual y, bajo cada tabla, un guardapolvo de chapa calada en arquitos apuntados. Sin fondo propio: entre las tablas, el mismo muro de placas de acero del Ideario, con sus remaches y su arquería ciega. Arriba manda la reliquia (una válvula de vacío de antes de la guerra) bajo su fanal de vidrio, sobre un cojín carmesí, con los manuales tumbados y el candelero, el rollo de planos apoyado en diagonal, el plano enmarcado y el manojo de llaves; al pie, sobre la chapa estriada del Ideario, el farol de ronda, la aceitera del Ideario y un bidón carmesí. Las entradas son el manual encadenado, el carcaj de planos y el relicario técnico. De día, la misma luminaria enrejada del Ideario, fuera del cuadro arriba a la izquierda; de noche, la misma llama de vela (el candelero de la corona, otro en un hueco de media altura y el farol del pie), el piloto rojo del Ideario atornillado al pilar y unos apliques en el pilar derecho donde quedarían repisas sin luz, con lo demás en el azul hondo del acero; en los Sueños, la vigilia (la luminaria en ámbar rosado) y la luz de guardia azul.
- **Arcontes:** el armario de libros de olivo de la comunidad, metido en un entrante de la misma cueva de caliza del Ideario, más adentro que sus nichos: cornisa de gola con el friso de muescas a cuchillo y las esquinas de bronce de las arquetas del Ideario, costados de tablón y zócalo de sillares de caliza labrados. Sin fondo: en los huecos, la misma caliza crema, hundida solo por la sombra del armario. Arriba manda la capsa de los rollos, con las tablillas de cera, el tintero de bronce con los cálamos, el cuenco de sal, la lámpara y la alcuza; en la pared, el hisopo a secar, la bolsa de escriba y la grieta con su luz fría; al pie, sobre la tierra apisonada y una estera, el ánfora del salador, el brasero de bronce y la red de pesca con sus plomos. Las entradas son el códice de cuero con su solapa y su correa, el rollo de papiro de pie con su camisa de tela y el envoltorio de lana con las dos franjas del manto del Ideario. De día, el sol de la boca, fuera del cuadro arriba a la izquierda, con el velo de lino; de noche, la lámpara de aceite de barro del Ideario arriba y en los huecos de en medio (y en una ménsula del costado si quedan repisas sin luz) y el brasero, en charcos cortos y dorados, con lo demás en el azul violáceo del Ideario, teñido de violeta junto a la grieta.

## Lo que salió de las revisiones

- **Las 39 bibliotecas están rehechas** con esta tanda (Básico no cuenta: es sin diseño).
- **La cohesión salió a la primera en cuatro de las cinco.** Se devolvió Arcontes: la roca era otra (un caqui pardo donde el Ideario es caliza crema) y la noche, otra (un pardo negruzco donde el Ideario se hunde en azul violáceo). La regla que dejó: la pared que se ve detrás de las tablas se hunde por la sombra del mueble, no por ser de otro color; y si el mueble se lava contra la pared (se confunde con ella), se oscurece el mueble, no la pared.
- **Un mueble sin fondo, con la pared del Ideario vista entre las tablas, es la forma más directa de atar los dos:** Soviético, Abismo y Arcontes (y Orden, con su muro de placas), como antes Botánico.
- **Otra vez, dos temas de la misma tanda con el mismo objeto al pie:** un hornillo de barro con brasas en Abismo y en Arcontes; el de Arcontes se cambió por un brasero de bronce de tres patas. Antes de entregar, hay que mirar qué ponen al pie las demás de la tanda.
- **Las repisas se leen por colores, no por etiquetas:** en Soviético, las entradas grises pasaron a gris topo y a carbón, con cuerpo, y el bote de pintura, a una lata esmaltada entera del color del ánimo (la hojalata, solo en los rebordes).
- **La escala del ánimo de cada tema se respeta tal cual:** en Soviético va del rojo (lo malo) al crudo y al negro (lo bueno). Quien dirige la escribió al revés en una revisión, y el dibujante la mantuvo como es en el tema; hizo bien.
- **Tres clases, tres siluetas:** en Orden, el manual, el carcaj y la carpeta se leían «libros, libros, libros» hasta que el carcaj fue un cilindro con su abanico de planos y la carpeta, un relicario de vidrio de remate apuntado.
- **La pieza que manda en la corona** no puede ser de línea fina (el fanal de Orden, de puro contorno, se perdía; ahora es grande y tiene cuerpo) ni parecer otra cosa (la bomba de aire de Abismo, con los volantes tocando la tabla, parecía un carro; ahora los volantes van en el aire, sobre sus soportes).
- **La luz no baja por el aire:** la de la escotilla de Abismo era un cono pálido sobre la bomba; ahora pinta solo la pared y lo que toca (la regla de la tercera tanda).
- **De noche, las etiquetas del día se hunden lejos de las llamas,** con el número en claro si hace falta para leerlo (Orden, Abismo y Arcontes), para que lo más claro del cuadro quede junto a las luces y no en una reja de etiquetas.
- **El peso se baja midiendo pieza por pieza:** en Refugio, pintar pasó de 1.30 a 1.19 veces Helénico sin que se note (los costados y los fondos, de un solo degradado; el grano, solo donde se ve), y en Arcontes, grabar pasó de 1.45 a 0.32 al pintar cada textura como una brocha que se repite dentro de un solo rectángulo.
- **Lo que parecía otra cosa,** a tamaño de teléfono: un rollo de cabo de pie visto de frente, una diana (Abismo); un aritmómetro, un router (Soviético); un haz de rollos atados, cartuchos de dinamita (Soviético); un fardo con el cuello anudado, una figura con capucha (Arcontes); y una estrella de mar, una estrella de cinco puntas (Abismo).

---

# El libro del día y la libreta de momentos (20 nov 2026)

La prueba en tres temas (Helénico, Scriptorium y Espacio) quedó aprobada por el autor el 20 nov 2026: «funciona, se ven bien; no es impresionante». Se hace igual en los demás. **La vara siguen siendo los Idearios rehechos**, y los dos muebles se ven de la misma casa que el Ideario y la biblioteca del tema sin repetir sus objetos ni su luz. Lo que queda y en qué van: `docs/PENDIENTES.md`.

## Qué se rehace y dónde

- **Se rehacen** cuatro funciones del objeto `Estante<Tema>` (`ui/biblioteca/Biblioteca<Época>.kt`): `tapa()` (el diario de hoy, cerrado; `EstadoTapa`), `libreta()` (la libreta cerrada en su rincón; `EstadoLibreta`), `pestana()` (cada día del índice; `EstadoPestana`) y `rotuloMes()`. Con la tapa pueden cambiar `tintaTapa()` y `palabrasTapa()` y, si hace falta, `letraTapa` y `tamTapa`.
- **No se rehace** la página abierta (`encabezado`, `pagina`, `barra`, `botonGuardar`), ni el estante, los volúmenes, el sobre o el buzón, ni las pantallas que los montan (`Libros.kt`, `pantallas/Diarios.kt`, `pantallas/LibretaMomentos.kt`), ni lo que se guarda.
- **El código** va en `ui/biblioteca/MuebleTapa<Tema>*.kt` y `MuebleLibreta<Tema>*.kt` (partidos cuando pasan de unas 600 líneas: el rincón, el índice, las piezas), con los nombres de primer nivel con el tema; el objeto solo delega (como `EstanteHeleno`). Lo compartido entre los dos muebles del tema va en un archivo con el tema (`MuebleEspacioLuz.kt`).
- **El arnés:** `dibujar.sh tapa <tema> hoja` (vacío, escrito, larguísimo y el sueño, en claro y oscuro) y `dibujar.sh libreta <tema> hoja` (pocos y muchos días). Los extremos: `ARNES_TAPA=noche_vacio,abierto`, `ARNES_MOMENTOS=0,1,muchos`, `ARNES_ANCHO=320` y `420`, y `ARNES_LUGAR=diario ARNES_ABIERTO=0.55`. El peso: `medir.sh tapa,libreta,indice <tema>`, frente al de antes.
- **En Actions:** `capturas.yml` con las superficies `tapa` y `libreta` y `temas=<los de la tanda>` (con `solo=true`, la corrida es corta y la rama `capturas` queda solo con esas). Ahí se ve lo que el arnés no trae: la textura de la pared de la escena del Diario y su lámpara de los modos oscuros.

## El contrato (lo que no se mueve)

- **Alto fijo, ancho variable.** `altoTapa` (184 a 188 dp) y `altoLibreta` (252 a 266 dp) no cambian; el ancho sí (unos 355 dp en la escena de Diario, unos 380 suelta, menos en un teléfono chico). El entorno se estira a lo ancho; el objeto no se deforma.
- **Nada sale del lienzo** (`clipRect`): sombras y luces, dentro.
- **La caja del extracto (`cajaTapa`) no se achica:** el extracto de la entrada es el dato principal del libro del día. Cae sobre algo claro y quieto (el papiro, una cédula, una tarjeta) que de noche se apaga poco: su tinta se lee con un contraste de 4.5 a 1 o más, en claro y en oscuro.
- **Las pistas nombran el objeto** («toca para desplegar el rollo», «…abrir el códice», «…abrir la bitácora de vuelo»; viven en `Libros.kt`, compartido): el objeto nuevo es lo que la pista dice o se propone el texto nuevo aparte, sin tocar `Libros.kt` en la rama del tema.
- **Las pestañas del índice** miden 44×56 dp, van 7 por fila (5 a 320 dp) y salen por decenas: baratas (de 30 a 35 operaciones cada una, no más de unas 45), sin textos nuevos (el día y la letra de la semana) y del mismo material que la libreta.
- **Con 0 momentos** la app no dibuja la libreta, pero el arnés sí (0 hojas): no se rompe ni se cuelga.

## Lo que salió de las revisiones

- **El color de la tapa no sale del día:** se leería como un ánimo, y `EstadoTapa` no lo lleva. Un color fijo del tema (en Scriptorium, badana carmesí; en el sueño, índigo).
- **El libro del día es una franja (casi 2:1) donde manda el extracto.** Su entorno es poco y bien puesto: la superficie donde descansa, con su canto y la sombra con color; una franja de pared con la luz de un lado; dos o tres objetos chicos a los lados, que no le quitan sitio a la caja.
- **La libreta sí lleva un rincón entero** (mueble o soporte, pared con algo que cruce o enmarque, luz con dirección, objetos del tema con uso) y **dice qué objeto es a la primera.** Se devolvieron las tablillas que se leían como caja o pizarra, el códice que era una tabla grande y la carpeta en perspectiva que parecía un cajón. Engorda con las hojas, y el nombre y la cuenta se leen sobre ella sin taparla.
- **En el índice, el día sin ánimo se distingue de un ánimo neutro por la forma**, no solo por el color: un neutro claro se confunde con el material. Scriptorium quita la lengüeta; Helénico pone un cordón delgado de lana cruda en lugar de la vuelta de lana teñida; Espacio, plástico transparente en lugar de un color lleno.
- **La noche, con charco y dos temperaturas, no con velo:** una luz del tema dibujada (la lucerna, el brasero, la vela, la lámpara) cuyo charco enciende lo cercano y deja hundirse lo lejano, y una fría opuesta (la luna, el piloto de guardia).
- **El sueño es el mismo rincón más tarde, no un filtro:** otra luz (la luna manda, la lucerna arde baja, la lámpara se apaga y queda el piloto) y algún detalle del tema (las adormideras de Hipnos, el creciente de oro), no el dibujo de día recoloreado.

## El peso

Lo de siempre (lo fijo se arma una vez por tamaño; ningún `Brush` ni `Path` nuevo por pestaña; ni desenfoques, ni capas, ni animaciones continuas) y cuatro técnicas que salieron en esta prueba:

- **Los números de los días se miden una vez.** El medidor de texto de la pantalla guarda 8 medidas, el índice tiene 31 números y, si el número no cabe en su caja, `textoEn` lo achica midiéndolo hasta cinco veces en cada dibujo. Se guarda la medida ya hecha por número y por modo (`capaEn`, en `DisenoBiblioteca.kt`; `numeroDia` en `MuebleLibretaMedievalIndice.kt` y `MuebleLibretaHelenoIndice.kt`). Grabar el índice queda en 1.4 a 2.9 ms en los dos temas (midiendo en cada dibujo, de 15 a 47 ms), igual al píxel. Ojo: `medir.sh` usa un medidor de 64 medidas, no de 8 como la pantalla, así que no ve las medidas que en la app se pierden por falta de sitio.
- **El mapa de luz** (Espacio, `MapaLuzEspacio`): las piezas se pintan con la luz entera y encima va una imagen chica (unas decenas de píxeles por lado) con lo que la luz se apaga con la distancia a la lámpara, pintada una vez por tamaño y por modo y estirada en un solo dibujo, en lugar de un degradado por pieza.
- **Degradados grandes de dos colores, solo donde llega la luz:** la luz de Helénico pasó de capas sobre todo el lienzo a franjas opacas en diagonal (pintar la tapa, de 24–33 a 12–13 ms); Scriptorium dejó los degradados en dos colores y sin grano (de 26–36 a 16–17 ms).
- **Quitar lo que queda tapado:** sombras solo donde asoman, nada debajo de lo opaco.

## Decisión del 23 nov 2026 y segunda vuelta

Tras una prueba de editar sin redibujar (en Pirata y Vapor victoriano), el autor decidió el 23 nov 2026: **la libreta de momentos se hace de nuevo en todos los temas; la portada del libro del día se queda como está, con mejoras simples** (editar, no redibujar). La segunda vuelta la hicieron los agentes de Art nouveau, Tierras Antiguas, Templario, Ciudad neón y Prehistoria y, después, los de Napoleónico, Horror cósmico, Galia, Revolución francesa y Ciudad verde, cada uno encima de su biblioteca aprobada y sin tocarla.

### La libreta, nueva

- **Qué se rehace:** `libreta()` y `pestana()` del objeto (y `rotuloMes()` solo si desentona con lo nuevo), en `ui/biblioteca/MuebleLibreta<Tema>*.kt`; el objeto solo delega. El contrato de arriba no cambia.
- **La vara:** la biblioteca recién aprobada del tema y su Ideario. La libreta es un mueble de la misma casa (mismos materiales, misma luz, misma mano) que no repite sus objetos ni su encuadre, y tiene que quedar por encima de las tres de la prueba del 20 nov.
- **Qué es:** un rincón entero con un solo objeto que se entiende a la primera como el sitio donde se apuntan los momentos del día en ese mundo, y que es lo que dice la pista de `Libros.kt`. Grande (ocupa lo más del alto), modelado, con su soporte, una pared con algo que cruce o enmarque, luz con dirección y dos o tres objetos del tema con uso. Engorda con las hojas; el nombre y la cuenta se leen sobre él sin taparlo.
- **El índice:** del mismo material que la libreta; el día sin ánimo se distingue por la forma; de 30 a 45 operaciones por pestaña, sin `Brush` ni `Path` nuevos por pestaña y con los números medidos una vez (`capaEn`).
- **La noche:** una llama o lámpara del tema dibujada, con su charco, y una luz fría opuesta; lo lejano se hunde en un oscuro con color.
- **Peso y extremos:** por debajo de 1.5 veces Helénico (`medir.sh tapa,libreta,indice`); lo fijo, en una imagen guardada de no más de unos 3 MB por modo; `ARNES_MOMENTOS=0,1,muchos`, `ARNES_ANCHO=320` y `420`, `ARNES_LUGAR=diario ARNES_ABIERTO=0.55`.

### La tapa, con mejoras simples

- **Se edita `tapa()` donde está.** Mismo objeto, misma silueta, misma composición, mismos textos y la misma `cajaTapa`. Tres cosas, que fueron las que funcionaron en la prueba:
  1. **Donde descansa:** el canto de la superficie donde se apoya y la sombra arrojada con color, debajo y al lado contrario a la luz.
  2. **La noche con lado:** cálida del lado de una llama del tema (si no hay ninguna dibujada, una chica, como la vela en su palmatoria), fría del otro, y lo lejano hundido en un oscuro con color.
  3. **El sueño:** la misma pieza con la luna mandando, no un filtro.
- **De día, poco:** filete de luz en los cantos que miran a la luz y sombra propia teñida. No se rehacen texturas.
- **Nunca se cambian degradados por bandas planas** para ahorrar peso: en la prueba quedaron escalones a la vista. Si un degradado pesa, se queda como estaba.
- **Se conservan todos los textos, marcas y dibujos que la tapa ya tiene** (son del autor), aunque sean escritura real o un emblema: la regla de «sin escritura ni marcas» vale solo para lo que se dibuja nuevo. Una tapa que los había quitado los tuvo que devolver tal cual.
- **De noche nada se lee peor que antes** (la fecha, el título): se mide. Sin velos de color sobre la pieza: el lado frío va en los cantos y en la sombra.
- **Límite:** dos vueltas, menos de unas 200 líneas cambiadas, peso no mayor de 1.3 veces el de antes y la tinta del extracto a 4.5 a 1 o más. Si la tapa pide rehacerse para verse bien, no se rehace: se dice.

### Lo que devolvieron las revisiones de las libretas

- **El objeto se lee a la primera y ocupa lo más del alto.** Se devolvieron: un códice frontal y plano que parecía la tapa de un arcón (le faltaban el grueso de las hojas, el lomo con volumen y el atril donde descansa); un ticket ancho colgado alto que parecía un cartel en un palo (tenía que verse ensartado en el pincho, ladeado y combado); un objeto chico con una franja lisa debajo.
- **Las superficies grandes, calmadas.** Un jaspeado menudo y saturado se comía el rótulo y parecía un cojín estampado: formas grandes, pocos valores, la paleta apagada del tema; mandan el rótulo y la silueta.
- **La luz de ventana o de luna pinta el material:** su mismo color, virado y un paso más claro, con un borde que se quiebra en cada plano. Se devolvieron un paño de luz como dos arcos pálidos gemelos (parecían dos figuras), un paño de luna translúcido (parecía un cristal apoyado en la pared) y un parche de luna gris blanquecino sobre cuero (parecía una chapa pegada). Si no se lee como luz, se quita y queda el filo frío en los cantos.
- **Objetos que parecen otra cosa:** una vara de tramos rojos y blancos parecía un bastón de caramelo (quedó de fresno a la vista con bandas gastadas).
- **El charco de la lámpara tiñe sin matar el color local:** el azulejo verde bajo la luz cálida va a coral con la junta todavía verde, no a pardo.
- **De la quinta tanda** (Napoleónico, Horror cósmico, Galia, Revolución francesa y Ciudad verde):
  - **El objeto no es un letrero:** un haz de tablillas de frente, con el nombre grande en la de arriba, se leía como un letrero, y su rincón era pobre. Quedó un haz de tablillas gruesas, desiguales y algo giradas, atado por encima con su nudo, y el rincón con lo de la casa (la cenefa, el poste, las hierbas, la manta, el cuenco de cera, el vaso, el ovillo). Un legajo frontal y plano también se leía como un cartel: ahora es una carpeta de vitela alabeada, con el grueso de los pliegos a la vista también con pocos despachos.
  - **La noche alumbra el objeto:** un registro quedaba apagado de noche porque la vela estaba lejos; la vela bajó al listón, junto a él, y su charco enciende media tapa sin quitarle su color. El pupitre que se leía como un cajón se dibujó en escorzo, con el tablero más ancho abajo, sus cantos, el listón de apoyo y las patas torneadas.
  - **Siluetas que hacen cara:** un tazón con dos saltaduras a la misma altura y el asa de lado hacía una cara; quedó una saltadura en el borde y el asa girada hacia atrás.
  - **Un roto no es un parche:** el roto de un papel pintado, dibujado como un parche plano, quedó con el borde irregular, el filo blanco de la fibra, dos lenguas de papel abarquilladas con su revés y su sombra, y dentro el yeso y el ladrillo; la luz pasa por encima del papel y del yeso con el mismo borde.
  - **Ni objetos de otra época:** un despacho se leía como un sobre de hoy; quedó una carta doblada en tres con el lacre en el borde del doblez.
  - **El día del índice se lee:** el número de cada pestaña va en un peso que se lea a tamaño de teléfono (una letra de trazo fino perdía el 1 y el 4), con un contraste de 4.5 a 1 o más sobre su pestaña, en claro y en oscuro.
  - **Las tapas conservan todos sus textos y emblemas:** las cinco tapas de mejoras simples guardan lo que ya tenían (títulos, divisas, escarapelas, monogramas, ojos, sellos), aunque sean escritura real o un emblema.

---

# Las libretas de diciembre de 2026

Las libretas de momentos que faltaban (21; Básico no cuenta) se hacen por tandas, una cada vez, como pidió el autor el 4 dic 2026 («sepáralo en tandas, y haz de una tanda por una tanda»). Un agente por tema, en su rama, hace la libreta nueva y las mejoras simples de la tapa con la receta de «Decisión del 23 nov 2026 y segunda vuelta» (arriba), con la biblioteca y el Ideario de su tema como vara; dos vueltas cada uno, aprobadas por quien dirige. El código va en el módulo `muebles/biblioteca/` (`MuebleLibreta<Tema>*.kt`) y el objeto `Estante<Tema>` solo delega. Lo que queda por probar y por decidir: `docs/PENDIENTES.md`, «El libro del día y las libretas de momentos».

## Tanda 1 (4 dic 2026): Abismo, Soviético, Refugio, Orden y Arcontes

Los cinco de la séptima tanda de bibliotecas, cuya libreta y tapa el autor había dejado para después. Abismo se hizo directo en la rama (`26c6fe18` la libreta, `8166667f` la tapa y `53979ea5` la segunda vuelta de la libreta); los otros cuatro, en su rama `lib-<tema>`, mezclados con `ba3065bf` (Soviético), `ca406ca3` (Refugio), `ba5482f1` (Orden) y `1b5be829` (Arcontes). Ningún tema cambió su `altoTapa` ni su `altoLibreta`; siguen fuera del contrato, como antes, la tapa de Abismo (190 dp), las de Refugio y Arcontes (196 dp) y la libreta de Arcontes (268 dp). Nada compartido se tocó (`DisenoBiblioteca.kt`, `EstanteBiblioteca.kt`, `Libros.kt`, `LibretaMomentos.kt`, el arnés), ni el estante, los volúmenes ni el Ideario de ninguno de los cinco.

### Abismo

- **La libreta:** la bitácora de inmersiones del pañol de buceo de 1910 (el mismo del Ideario y la biblioteca), recostada en ligero escorzo en un atril de latón (montantes, travesaño, repisa con pestañas, brazos y patas de voluta), sobre un pupitre de caoba con cajones, contra el forro de tablas blancas bajo el bao, con la tubería de cobre, el reloj de bolsillo colgado, el tintero de barco con su pluma y el farol colgado. El libro, en media pasta: tela azul petróleo, lomo y puntas de cuero con cantoneras de latón, la correa con su hebilla y un gofrado fino; la etiqueta dice cuántas inmersiones hay y desde cuándo, y la cinta de registro cuelga del atril. Engorda con las hojas de inmersión, que asoman. Al abrirse, la hoja de dentro va escrita a mano.
- **Las luces:** de día, la de la escotilla, fuera del cuadro arriba a la izquierda (la del Ideario y la biblioteca), con una mancha ovalada suave. De noche, el farol a la derecha (su charco enciende media tapa, la etiqueta y los cajones de ese lado) y la luna por el ojo de buey, una mancha ovalada con la penumbra en tres pasos que pinta cada plano (la pared, el tablero, los cajones) con su propio color, virado al frío y un paso más claro.
- **El índice:** cada día, un librito con la tapa del color del ánimo; sin ánimo, una hoja suelta.
- **La tapa:** el mismo objeto con todos sus textos y dibujos, ahora en el tablero de teca del pupitre, con su canto y su chapa de latón, la sombra con color al lado contrario de la luz y la de contacto. De día, el filete de la escotilla arriba a la izquierda y la sombra propia teñida a la derecha; de noche, un farolillo de latón de pie en el tablero da el filo cálido y su charco, y la luna, por la izquierda, el filo frío; en el sueño manda la luna. El extracto se lee igual que antes (11.8 a 1 de día y 6.6 de noche).
- **Peso** (cinco corridas, mediana): la libreta con su índice, frente a Helénico, 0.92 en operaciones, 0.75 al grabar y 0.54 al pintar en claro (0.92, 0.74 y 0.51 en oscuro). La tapa, frente a la de antes: 1.01 en operaciones, 1.09 al grabar y 1.06 al pintar en claro; 1.02, 1.18 y **1.29 al pintar en oscuro**, justo bajo el tope de 1.3: si se le agrega algo, hay que quitarle otra cosa.
- **Lo flojo:** la mancha de la luna puede leerse como un foco de teatro (le falta la sombra del aro y de la cruceta del ojo de buey); el escorzo del libro, en pequeño, puede leerse como un libro torcido de lado; la escritura de la hoja abierta es una ondulación que solo se lee de lejos; el pupitre es genérico. La tapa conserva el mundo del batiscafo de antes (la tablilla de goma, la pizarra de plástico, la bandera de buceo), que no es de 1910 como la libreta y la biblioteca: casar del todo pide rehacer el objeto. El nombre «Bitácora del batiscafo» (`Contenedores.kt`) y su pista son anacrónicos; se propone «Bitácora de inmersiones».

### Soviético

- **La libreta:** el cuaderno escolar grueso (una общая тетрадь: tapas de hule verde, lomo de percalina, marco gofrado y la etiqueta con «ТЕТРАДЬ» y la estrella roja, que ya tenía), de pie en un atril de contrachapado sobre la mesa de lectura de roble, en el mismo cuarto que el fichero del Ideario y la estantería: la pared a dos tonos (cal arriba, óleo azul abajo), el cable trenzado sobre aisladores, el interruptor de baquelita y el aplique de vidrio verde. Engorda con las hojas (asoman el secante, una ficha y un recorte); el nombre y la cuenta van en tinta violeta en la etiqueta. En la mesa, el garrafón con su vaso facetado, el frasco de tinta y la estilográfica.
- **Las luces:** de día, la luz fría de arriba, con el brillo apagado del hule. De noche, el charco cálido del aplique a la derecha y, a la izquierda, la luna de una ventana fuera del cuadro, que pinta la pared, el atril, el lomo y el tablero con su propio color más claro y frío, con la sombra de la cruceta.
- **El índice:** cada día, una libretita con la tapa del color del ánimo, su etiqueta y sus grapas; sin ánimo, la hoja de cuadritos arrancada. El rótulo del mes, una tarjeta en su portaetiquetas de latón sobre un listón de roble.
- **La tapa:** descansa en la mesa de roble de la libreta (tablero, arista con su filo de luz y canto), con la sombra arrojada del color del cuarto y la de contacto. De día, el filete de luz arriba y en el lomo y las sombras propias teñidas. De noche, una vela chica en su platillo de esmalte blanco con filo azul, junto a la esquina de abajo a la derecha (sin tapar texto ni la ficha), enciende ese lado; del otro quedan el filo frío del lomo y el tablero hundido en el azul verdoso del cuarto. En el sueño manda la luna, por la izquierda, y los colores se hunden en el azul de la noche de los Sueños; se quitó el resplandor de la lámpara de arriba, que se cortaba en el borde. La tinta se lee igual que antes.
- **Peso** (cinco corridas, mediana): la libreta con su índice, frente a Helénico, 0.59 en operaciones, 0.54 al grabar y 0.63 al pintar en claro (0.58, 0.55 y 0.59 en oscuro). La tapa escrita, frente a la de antes: 1.06, 1.17 y 1.06 en claro; 1.09, 1.19 y 1.17 en oscuro (la vela); la del sueño, de 0.93 a 1.08. El primer dibujo de la libreta (cuando se arma la imagen guardada del rincón) tarda 132 ms en claro y 99 en oscuro en el arnés, frente a 280 y 31 de Helénico: de noche la luna se pinta dentro de esa imagen.
- **Lo flojo:** la luna de la libreta es geométrica (bordes rectos, penumbra en dos pasos) y la sombra de la cruceta queda fina a tamaño de teléfono; la vela de la tapa es chica (unos 10 dp), y el esmalte y el asa solo se ven de cerca. El rótulo del mes del índice lleva el año dos veces («СЕНТЯБРЬ 2026 · septiembre de 2026»): cabe en los doce meses a 320, 411 y 420 dp, también con la letra a 1.3, y por eso no se le quitó; dejarlo como el del estante es una línea en `MuebleLibretaUrssIndice.kt`.

### Refugio

- **La libreta:** la carpeta del supervisor de turno, de pie en la consola de la depuradora, en el mismo cuarto de registros que el Ideario y la biblioteca (el muro de bloques crema con la canaleta, el altavoz del refugio y la tubería con su llave). La consola es de esmalte verde agua y cromo, con la pantalla de fósforo, manómetros sin cifras, palancas, la cubierta de formica con bumeranes y, en el frente, el cajón de los partes, la portezuela del filtro, golpes en el esmalte y el zócalo rozado; encima, la gradilla con los tubos de muestra, la lámpara de bala coral y el termo del Ideario con su taza. La carpeta es un tablero de fibra con pinza de palanca de cromo; el montón de informes engorda y asoman las copias de calco de colores; arriba va el formulario, con el nombre en la cabecera impresa y la cuenta a máquina. Al abrirse, el formulario se levanta y deja ver el informe con su gráfica.
- **Las luces:** de día, las luminarias desde arriba a la izquierda. De noche, la lámpara ámbar a la derecha y el fósforo frío a la izquierda, y cada charco baja por el frente de su lado.
- **El índice:** cada día, un informe chico con la cabecera del color del ánimo (más de un tercio de la pestaña) y la pinza chica; sin ánimo, una papeleta pálida, suelta y rasgada, sin pinza.
- **La tapa:** editada, no redibujada. Se apoya en la formica de la misma consola, con su canto de cromo y el esmalte del frente debajo, y la sombra con color (verde negro de noche, gris pizarra de día y en el sueño claro, la noche de los Sueños en el sueño oscuro), solo la media luna que asoma, y la de contacto. De noche, la lámpara ámbar alumbra el plano derecho del estuche (el cartón, el canto, el arco del vidrio y un charco en la formica) y el fósforo, el izquierdo. En el sueño, el filtro rojo de antes se cambió por la luz de reposo, pálida y fría, desde la izquierda. De día cambia poco. La tinta mejora: el sueño en oscuro, de 6.5 a 6.9 a 1; en claro, de 9.0 a 11.4; «FECHA >», de 3.1 a 4.8 o más (la tinta al 80 %, antes al 60 %).
- **Peso** (cinco corridas, mediana): la libreta con su índice, frente a Helénico, 0.75 en operaciones, 0.69 al grabar y 0.48 al pintar en claro (0.75, 0.73 y 0.44 en oscuro). La tapa, frente a la de antes: 1.02, 0.95 y 0.77 en claro; 1.06, 1.14 y 0.98 en oscuro. El rincón fijo se pinta una vez por tamaño y modo en una imagen guardada de unos 3 MB a 1080 px; ese primer dibujo tarda de 100 a 260 ms en claro en el arnés (Helénico, de 78 a 182).
- **Lo flojo:** la lámpara de bala está poco modelada (el cono coral sale plano); la carpeta se ve bastante de frente, sin perspectiva en el tablero; el rebose ámbar sobre el esmalte verde agua sale oliva (es como se ve esa luz sobre ese color; se lee como luz por el cromo y las rejillas). En la tapa, la formica donde descansa es fina (unos 8 dp), el estuche sigue siendo un rectángulo de frente sin grueso (dárselo ya sería redibujarlo) y, abierta, el carrete y la hoja de registro siguen con la luz de antes.

### Orden

- **La libreta:** el «Códice técnico», recostado en el atril de los partes, en otro arco de la sala capitular del Ideario y de la librería encadenada. Grueso, de tapas de chapa pavonada, con media piel carmesí, el campo rehundido con la cartela de latón (el nombre y la cuenta) y dos broches que abrazan el canto; va encadenado al atril. Engorda con las hojas: el bloque de láminas de la cabeza y el canto crece de 7 a 26 dp, y entre las hojas asoma una lámina azul de plano doblada. Lo acompañan el escabel, los códices viejos, la ampolleta de la guardia, el aplique con su vela y la lámpara de guardia.
- **Las luces:** de día, la luminaria enrejada del Ideario, fuera del cuadro arriba a la izquierda. De noche, la vela del aplique alumbra el lado izquierdo y la lámpara de guardia deja su plano frío en el canto.
- **El índice:** cada día, una placa de acero remachada; con ánimo, acaba en una ojiva de esmalte del color del ánimo; sin ánimo, en remate recto.
- **La tapa:** el mismo tomo, con su silueta, sus textos y sus marcas (escudo, pilares, cadenas, luces de alerta, sello) y la misma `cajaTapa`, ahora en un tablero de acero con su listón de latón, con sombra con color al lado contrario de la luz y la de contacto bajo las hojas. De día, un filete de la luminaria arriba a la izquierda y la sombra propia teñida en el canto derecho. De noche, una vela chica en el listón, a la izquierda del lomo, deja filos cálidos en el lomo y el pie; el frío de la guardia va solo en los filos de la derecha, y lo de fondo se hunde en el azul hondo del acero, sin velos. En el sueño, la luna entra por la derecha (antes había un velo granate): el pavonado se vuelve azul hondo con filos de plata y la cara tiene lado, todo por debajo de la placa, así que el extracto se lee igual o mejor. El atril y los cantos van en funciones aparte (`atrilTapa`, `cantosTapa`): con todo dentro, `tapa` pasaba de 8000 bytes de bytecode y la JVM del arnés no la compilaba.
- **Peso** (mediana): la libreta con su índice, frente a Helénico, 1.04 en operaciones, 0.84 al grabar y **1.32 al pintar** en claro (1.04, 0.82 y 1.03 en oscuro), bajo el tope de 1.5. La tapa, frente a la de antes: 1.02, 1.14 y 1.05 en claro; 1.06, 1.19 y 1.03 en oscuro (al grabar, con mucho ruido de una corrida a otra). Lo fijo de la libreta va en una imagen guardada; el códice se dibuja en cada cuadro.
- **Lo flojo:** el códice sigue siendo de chapa: se lee libro por el bloque de láminas, la media piel y los broches, no por el material. Al abrirse, los broches desaparecen en vez de soltarse. A 320 dp el borde corta la ampolleta de la izquierda (la lámpara de la derecha se arrima y queda entera). En la pestaña Diario, abriéndose, la tapa se estrecha al girar y el bloque queda a la vista: es el momento menos cuidado.

### Arcontes

- **La libreta:** la jarra de los destellos, en otro rincón de la misma cueva del Ideario y la biblioteca: la jarra alta de guardar escritos, abierta, con el letrero de engobe pintado a pincel (el nombre y la cuenta a tinta) y los rollos de papiro que asoman de la boca, más cuantas más hojas. A la izquierda, el velo de la boca de la cueva y el nicho con la lámpara; a la derecha, el poyo con la tablilla de cera, el punzón y el tintero, bajo la grieta.
- **Las luces:** de día, el sol de la boca deja su mancha y se quiebra al pasar de la pared al poyo. De noche, la lámpara de barro calienta un lado y la grieta enfría el otro.
- **El índice:** cada día, un rollo de pie con la camisa de lino del color del ánimo; sin ánimo, el rollo desnudo. De noche, el papiro va apagado y la camisa lleva su tinte alumbrado por la lámpara, con un filo claro.
- **La tapa:** el códice descansa en el poyo de caliza de la cueva, con su canto y sus juntas, y la sombra con color (violeta de día, lejos de la lámpara de noche, azul en el sueño). La lámpara de barro de la libreta está en el poyo, a la derecha: apagada de día, encendida de noche y baja en el sueño. De noche alumbra planos y no solo un filo (la solapa con el cuero encendido, la tapa cálida abajo a la derecha y honda hacia el lomo, el canto del poyo bajo la llama), en el degradado de cada pieza y sin velos encima. En el sueño manda la luna, y el velo del cielo del sueño claro baja de 0.4 a 0.28. El extracto, la fecha y el pie se leen igual o mejor.
- **Peso** (mediana de cinco medidas): la libreta con su índice, frente a Helénico, 0.95 al pintar en claro y 0.87 en oscuro; en operaciones, la libreta 0.78 y el índice 0.97 (33 operaciones por pestaña vestida, 29 desnuda). La tapa, frente a la de antes (diez pares): 1.02 en operaciones y 1.11 al pintar en claro (ruido: su código no cambió en la segunda vuelta) y 1.05 en oscuro. El informe no da grabar. El rincón fijo se pinta una vez por tamaño, modo y cuenta; en cada cuadro, solo el rollo de delante y el brillo.
- **Lo flojo:** el sol en el poyo es chico (una cuña sutil arriba y una esquina de unos 20 dp en el frente; a 320 dp casi no llega al poyo). La tablilla de cera, oscura y en su marco, podría recordar a una pizarra chica, y de noche queda tenue. Los cabos del pincel del letrero son algo regulares, y las estrías que se ven a través del engobe podrían leerse como pauta de cerca. De noche, a tamaño de teléfono, el añil y el azul quedan cerca, igual que el beige y el ocre.
