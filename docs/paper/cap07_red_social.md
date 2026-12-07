# Capítulo 7. Personas y red social

> **Para qué sirve este capítulo.** Explica **cómo la app registra a la gente de tu vida** y qué hace con eso: cómo reconoce a una persona cuando la nombras con @, cómo guarda qué es para ti (y cómo eso cambia con los años), cómo mide qué tan cerca la sientes, cómo dibuja la **Constelación** y la **Red**, qué calcula R con `vm_red()` y cómo entran las personas en las correlaciones. Se escribió sobre la v81 (commit `fa527df`) y está al día con el código de la v92 (la v91 más la entrega 10f; `SCHEMA_V = 15`), la versión que describe todo el paper; lo que cambió en el módulo 10 se marca «desde 10a…10e» y está en el Apéndice D. La entrega 10f (D.109 a D.118) no cambió nada de lo que trata este capítulo. **Las personas, fechas y números de los ejemplos son inventados.**
>
> **Cómo leerlo.** Igual que los capítulos anteriores: lenguaje sencillo, pero las cifras, umbrales y condiciones del código van tal cual, con el nombre de la función de donde salen. Cada decisión se marca como **[Validado]** (respaldada por literatura o un estándar), **[Aproximación]** (razonable, con supuestos que conviene conocer) o **[Diseño propio]** (decisión de la app, sin estándar detrás). Los problemas encontrados se numeran H-6-n (el número es el del módulo 6, que escribió este capítulo) y se detallan en `hallazgos.md`.
>
> **Privacidad.** El capítulo describe la mecánica; no hay nombres reales. Los momentos del seguimiento privado se mencionan solo para decir dónde entran y dónde no (sección 7.13).

---

## 7.1 Mini-glosario

| Término | Qué significa aquí |
|---|---|
| **Mención** | Escribir `@nombre` en un texto (diario, momento, sueño, nota, carta). La app solo «ve» a una persona si está escrita así. |
| **Nombre canónico** | El nombre con el que la app cuenta a una persona después de aplicar las **equivalencias** (si dijiste que `@anita` es `@ana`, el canónico de `anita` es `ana`). |
| **Relación** | Qué es esa persona para ti (familia, pareja, amistad…). Se guarda con **historial**: la relación que tenía cada día. |
| **Grupo de relación** | La relación simplificada que usan los análisis: `familia`, `pareja`, `amistad`, `trabajo`, `casa` y, aparte, `expareja` y las demás (sección 7.4). |
| **Cercanía (IOS)** | Qué tan cerca sientes a alguien, de 1 a 7, eligiendo entre siete pares de círculos cada vez más encimados (Aron et al., 1992). |
| **Presencia** | Si ese día **estuviste con** la persona, solo **pensaste en** ella o hablaron sin verse, por **mensaje** o, desde el esquema 28, por **llamada** (capítulo 3, sección 3.13). |
| **Co-mención** | Que dos personas aparezcan mencionadas **el mismo día lógico**, aunque sea en textos distintos. Es la base de las líneas de la Constelación y de la Red. |
| **Red (grafo)** | Un dibujo de **nodos** (personas) unidos por **aristas** o **vínculos** (líneas). En matemáticas se llama *grafo*. |
| **Red egocéntrica** | La red vista desde una persona central, el **ego** (tú), con sus contactos (los **alteri**) y las relaciones entre ellos (Perry et al., 2018). Es el tipo de red de esta app. |
| **Grado** | Cuántas líneas tiene un nodo: con cuántas personas está unida. |
| **Densidad** | Qué fracción de todas las líneas posibles existe. Con *n* personas hay *n(n−1)/2* pares posibles. |
| **Componente** | Un grupo de nodos conectados entre sí por algún camino; dos componentes no tienen ninguna línea entre ellas. |
| **Restricción de Burt** | Una medida de qué tanto tus contactos **se conocen entre sí** (son redundantes). Baja = tus contactos están en mundos separados y tú eres el puente entre ellos (Burt, 2004; sección 7.11). |
| **Día lógico** | El día de la app: empieza a las 05:00 (capítulo 2). |

---

## 7.2 Mapa: de una @mención a cada salida

La misma persona puede «aparecer» de forma distinta según la función, porque **cada función lee textos distintos**. Esta tabla resume qué lee cada una (la diferencia importa: ver H-6-9).

| Función (archivo) | Diario (`nota`) | Momentos | Momentos privados (recaída, libido) | Sueño (texto y temas) | Mejor/peor momento | Notas del cronómetro | Cartas | Equivalencias |
|---|---|---|---|---|---|---|---|---|
| `Personas.menciones` (`data/Personas.kt`): lista de «Tu gente», «¿Quién es @x?», duplicados | sí | sí | no (desde 10a) | sí | no | sí | destinatario | sí |
| Variable `personas` del panel (`Estadistica.panel`) | sí | sí (desde 10e) | no | no | no | no | no | sí |
| `Presencias.delDia` → `personas_vistas`, `vi_*`, `penso_en_*`, `cercania_media`, `pen_*` | sí | sí | no | no | no | no | no | sí |
| Familia `per_` (`Dinamicas.construir`) | sí | sí | no (desde 10a) | sí (en los temas del sueño, solo los que llevan @, desde 10c) | sí | no | destinatario y texto | sí |
| Constelación (`Constelacion.calcular`) | sí | sí | no | no | no | no | no | sí |
| Red y exportación `vm_red_*` (`RedPersonas.calcular`) | sí | sí | no | no | no | no | no | sí |
| Tarjeta «personas en tu cielo este año» (`Vida.kt`) | sí | no | no | no | no | no | no | sí (desde 10c) |
| Reportes y «Tu año» (`Periodo.calcular`, con `Personas.diasCon` acotado al periodo; desde el 10 nov 2026, D.171) | sí | sí | no | sí | no | sí | destinatario | sí |

«Momentos privados» son los de tipo `impulso`, `recaida` o `libido` y, desde el esquema 21, `masturbacion` o `intimidad` (la propiedad `Momento.privado` en `data/Modelo.kt`, que desde el módulo 10a incluye el impulso). Ninguna fila de esta tabla los usa (sección 7.13). Hay dos novedades en el esquema 21:
- La ficha de una persona, con el seguimiento privado encendido, dice cuántas veces hubo intimidad con ella y cuándo fue la última (`Personas.intimidadCon`, decisión del autor). Eso no entra en menciones, red ni variables.
- La persona de un episodio de pelea (`Momento.personas`), que no es privado, sí cuenta como mención. Hasta v84 el impulso no contaba como privado y entraba en todas las filas que dicen «Momentos».

---

## 7.3 Menciones con @ y equivalencias

### 7.3.1 Qué hace

La app no intenta adivinar nombres en el texto libre: **solo cuenta a una persona si la escribes con @**. Así evita confundir «Rosa» (persona) con «rosa» (color) y no necesita reconocer nombres propios.

### 7.3.2 Cómo lo hace exactamente

- **Reconocer la mención** (`Texto.personas`): busca la expresión regular `@([\p{L}\p{N}_]+)`, es decir, una arroba seguida de letras (de cualquier alfabeto, con acentos), números o guion bajo. El nombre se pasa a **minúsculas**. `@Ana`, `@ana` y `@ANA` son lo mismo; `@ana.` termina en el punto; `@ana_m` es distinta de `@ana`.
- **Nombre canónico** (`Texto.canon`): si el nombre está en la tabla de equivalencias, se cambia por su equivalente, y se sigue la cadena. Hasta la entrega 10c era **un solo paso**: si dijiste `anita → ana` y luego `ana → ana_g`, `anita` se contaba como `ana`, no como `ana_g`, y un ciclo `a → b`, `b → a` nunca unía a las dos (H-6-11). Desde 10c (D.73) `canon` sigue las uniones hasta **8 pasos**: `anita → ana → ana_g` da `ana_g`. Si la cadena vuelve a un nombre ya visitado (un ciclo), todos los nombres del ciclo cuentan como **el primero en orden alfabético** (`a → b` y `b → a`: los dos cuentan como `a`). Lo comprueba `CalculosPrueba.nombresEncadenados`. **[Diseño propio]**.
- **Detectar posibles duplicados** (`Personas.duplicados`): compara cada par de nombres mencionados y propone «¿son la misma persona?» si se cumple cualquiera de estas condiciones (`Texto.parecidos` y la regla de prefijo):
  1. son iguales al quitar los guiones bajos (`luis_m` y `luism`);
  2. ambos tienen 4 letras o más y su **distancia de Levenshtein** es ≤ 2 (cuántas letras hay que cambiar, agregar o quitar para pasar de uno a otro: `daniel` → `danie` es 1);
  3. ambos tienen 3 letras o más, uno empieza con el otro y la diferencia de largo es ≤ 3 (`ana` y `anita`).

  Muestra hasta 20 pares (la pantalla enseña 6). Puedes responder «misma: @a», «misma: @b» (`Personas.unir` agrega la equivalencia) o «son distintas» (`Personas.distintas`, que guarda el par para no volver a preguntar).
- **Pedir que clasifiques** (`Personas.pendientes`): la tarjeta «¿Quién es @x?» propone, de la más mencionada a la menos, a quien aparece **2 días o más**, no está clasificada en «Tu gente» ni en «Conocerte» y no marcaste «no preguntar».

**Razonamiento.** Marcar a mano es más fiable que reconocer nombres automáticamente, y las equivalencias resuelven apodos y errores de dedo sin reescribir el diario (lo escrito se conserva; solo cambia cómo se cuenta). **[Diseño propio]**, razonable.

### 7.3.3 Ejemplo

Durante un mes escribes `@Dani` 6 días y `@daniel` 3 días. Sin equivalencias, son dos personas: 6 y 3 días. Como `dani` y `daniel` cumplen las reglas 2 (distancia 2) y 3 (prefijo, diferencia de 2 letras), la app pregunta. Si eliges «misma: @dani», se guarda `daniel → dani` y desde ese momento todas las funciones cuentan **9 días** (o menos si algún día aparecen ambas: un día cuenta una vez).

### 7.3.4 Cuándo falla

- **Personas sin @**: si escribes «comí con mi mamá» sin `@`, la app no la ve. Todas las variables sociales cuentan **menciones marcadas**, no contactos reales.
- **Homónimos**: dos personas distintas con el mismo `@nombre` se cuentan como una. La solución es escribirlas distinto (`@ana_t`, `@ana_u`).
- **Equivalencias compartidas con los temas**: la misma tabla `Config.equivalencias` se usa para `@personas` y `#temas` (el código llama a `Texto.canon` con el mismo mapa en ambos casos). Una equivalencia `ana → ana_g` creada para personas también cambiaría un tema `#ana` (H-6-11, parte que sigue vigente). Es poco probable, pero posible.

---

## 7.4 Quién es cada persona: relaciones con historial

### 7.4.1 Qué hace

En «Tu gente» dices qué es cada @persona para ti. Una persona nace cuando la mencionas con @, cuando la pones en «Conocerte» o, desde la entrega N6 de la revisión de navegación, cuando la agregas a mano con «+ persona» (sin días hasta que la menciones). Si eso cambia (pareja → expareja), la app **guarda lo de antes** con su fecha, y los análisis usan **la relación que había cada día**.

### 7.4.2 Las opciones

`Personas.RELACIONES` ofrece 14 desde el esquema 17: familia, pareja, expareja, amistad, colega o compañero de trabajo, compañero de escuela, profesor/jefe/mentor, roomie, vecino, profesional de salud, conocido, «solo en línea o de lejos» (antes «no la conozco en persona», mismo id), mascota y otra. Hasta el esquema 16 eran 12 e incluían «amistad cercana». Esa opción ya no se ofrece porque la cercanía la dan los círculos 1 a 7; quien la tenía conserva su id y se ve como «amistad» (`Personas.relacionVisible`). Los análisis ya la juntaban con amistad (`Personas.grupo`), así que no cambian. Las relaciones nuevas forman su propio grupo: roomie no cuenta como familia aunque vivan juntos.

Para los análisis se **agrupan** (`Personas.grupo`):

| Relación guardada | Grupo |
|---|---|
| familia, casa | `familia` |
| pareja | `pareja` |
| amistad, amistad cercana | `amistad` |
| colega, compañero de escuela, mentor, trabajo | `trabajo` |
| expareja, conocido, lejana, mascota, otra | se quedan como están (`expareja`, `conocido`…) |

Además existe la sección «Conocerte» (capítulo 3), con **«a quién ves más»** (`perfil.cercanas`, cada una con relación pareja/familia/amistad/trabajo/otra) y **«quiénes viven contigo»** (`perfil.convivientes`).

**Qué relación se usa** (`Perfiles.relacion(persona, perfil, fecha)`), en este orden:

1. Si la persona está en «Tu gente», el **grupo** de la relación que tenía en esa fecha.
2. Si no, si está en «a quién ves más» de Conocerte, esa relación (o `otra` si no la dijiste).
3. Si no, si está en «quiénes viven contigo», `casa`.
4. Si no, ninguna (`null`): la persona cuenta en los totales, pero no en `vi_familia`, `vi_pareja`, etc.

Desde la entrega 10c (D.73), los pasos 2 y 3 comparan **nombres canónicos**: si en Conocerte escribiste `anita` y en el diario `@ana`, y las uniste, se reconocen (antes se comparaba el texto tal cual).

### 7.4.3 Cómo se guarda el historial (exacto)

Cada persona (`Persona` en `data/Modelo.kt`) tiene `relacion`, `cercania`, `detalle`, `desde` (el día en que la clasificaste por primera vez) e `historial`, una lista de `CambioRelacion(hasta, relacion, cercania)`.

**Al guardar** (`Personas.guardar`), hay «cambio» si:

- la relación es distinta de la anterior, **o**
- la cercanía es distinta de la anterior, **incluido** pasar de «sin cercanía» a un valor o de un valor a «sin cercanía» (desde la entrega 10c; antes solo contaba si las dos existían).

Si hay cambio, se agrega al historial `CambioRelacion(hasta = hoy, relación anterior, cercanía anterior)`. Por omisión, «hoy» es el **día lógico en que guardas**. Desde la entrega 10e (D.102), cuando el formulario (`FormularioPersona`, en `ui/pantallas/Gente.kt`) detecta un cambio de relación o de cercanía en alguien ya clasificado, ofrece «cambió antes de hoy…»: eliges en un calendario el día en que cambió de verdad, y ese día se pasa como `hoy` a `Personas.guardar`. La fecha no puede ser posterior a hoy ni anterior o igual al `hasta` del cambio anterior (si eliges una así, se mueve al día siguiente de ese `hasta`), para que el historial siga en orden. A la primera clasificación no se le puede poner fecha: su `desde` es siempre el día en que la guardas. **[Diseño propio]**. Desde 10c, la cercanía que se guarda es la que dejas en el formulario: si desmarcas los círculos, la cercanía **se borra** (antes, una cercanía vacía conservaba la anterior y no había forma de quitarla).

**Al consultar** (`Personas.relacionEn(nombre, fecha)`): ordena el historial por `hasta` y toma la **primera** entrada con `fecha < hasta`; si ninguna cumple, usa la relación actual. `cercaniaEn` hace lo mismo con la cercanía. Desde 10c, si esa entrada no tenía cercanía, el resultado es **«sin cercanía»** en ese tramo (antes usaba la actual, y una cercanía puesta hoy se aplicaba a todos los días pasados). En palabras: **cada entrada del historial vale para los días anteriores a su `hasta`** (y posteriores al `hasta` de la entrada anterior); el propio día del cambio ya tiene la relación nueva.

### 7.4.4 Ejemplo trabajado (Figura 7.1)

Clasificas a una persona inventada así:

1. 1 feb 2025: amistad, cercanía 4.
2. 15 sep 2025: la cambias a pareja, cercanía 6 → historial: `(hasta 2025-09-15, amistad, 4)`.
3. 20 abr 2026: la cambias a expareja, cercanía 3 → historial: `(hasta 2026-04-20, pareja, 6)`.

| Día que se analiza | Primera entrada con fecha < hasta | `relacionEn` | `cercaniaEn` |
|---|---|---|---|
| 2024-12-24 | 2025-09-15 | amistad | 4 |
| 2025-09-14 | 2025-09-15 | amistad | 4 |
| 2025-09-15 | 2026-04-20 | pareja | 6 |
| 2026-04-02 | 2026-04-20 | pareja | 6 |
| 2026-04-20 | ninguna | expareja | 3 |

Si estuviste con ella el 2 abr 2026, ese día se enciende `vi_pareja` (no `vi_expareja`).

![Figura 7.1](figuras/fig19_relacion_fecha.png)

*Figura 7.1. Historial de una persona inventada. Rayado: días anteriores a la primera clasificación, a los que se les proyecta la relación más antigua. Cuadriculado: días entre la ruptura real y el día en que la anotaste, que cuentan con la relación vieja si al guardar no dices cuándo fue (desde 10e se puede decir). Script: `figuras/fig19_relacion_fecha.py`.*

**Razonamiento.** En un registro de años, las relaciones cambian. Si los análisis usaran la relación de hoy, todos los días con quien hoy es expareja contarían como «estuve con una expareja», incluidos los días en que era tu pareja: eso mezclaría dos situaciones opuestas. Guardar la relación por fecha es la forma correcta de tratar una **covariable que cambia con el tiempo** (*time-varying covariate*: un dato de contexto que no es fijo, sino que tiene un valor por periodo). **[Diseño propio]**, bien planteado.

### 7.4.5 Cuándo falla

- **La fecha del cambio es la que tú digas (resuelto en parte en 10e, D.102).** Hasta 10e era siempre el día en que lo anotabas, sin forma de decir «terminamos hace tres semanas»: en la Figura 7.1, los 23 días entre la ruptura real (28 mar) y la anotación (20 abr) cuentan como pareja (H-6-3). Desde 10e puedes poner el 28 mar con «cambió antes de hoy…», y esos 23 días pasan a «expareja». Si no lo dices, sigue valiendo el día en que guardas, así que el error de la figura sigue ocurriendo cuando se te olvida.
- **Antes de la primera clasificación se proyecta la relación más antigua conocida.** Si clasificaste a alguien como amistad en 2025, los días de 2024 (cuando quizá era un conocido) también cuentan como amistad. Es el mismo problema que el perfil proyectado hacia atrás (H-2-5).
- **Conocerte no tiene historial por persona.** «A quién ves más» y «quiénes viven contigo» se leen con su valor **actual** para todas las fechas (H-6-4, parte que sigue vigente). Si alguien deja de vivir contigo y lo quitas de la lista, `vi_convivientes` deja de contarlo también en los días en que sí vivía contigo; si no lo quitas, lo sigue contando en los días posteriores.
- **Comparaciones sin canon (resuelto en 10c, D.73).** `Perfiles.relacion` buscaba en `perfil.cercanas` y en `perfil.convivientes` con el texto tal cual; ahora compara los nombres canónicos, igual que `vi_convivientes` (H-6-4).
- **Cercanía (resuelto en 10c, D.73).** Antes no se podía borrar, y ponerle cercanía a quien no tenía no contaba como cambio, así que se aplicaba a todos los días pasados (H-6-12). Ahora se borra al desmarcarla, y el paso de «sin cercanía» a un valor queda en el historial. Lo que sigue: una cercanía puesta antes de 10c, sin historial, sigue valiendo hacia atrás; desde 10e, la fecha de un cambio de cercanía también se puede elegir (D.102).
- **Varios cambios el mismo día**: si cambias dos veces en un día, la relación intermedia se pierde (las dos entradas tienen el mismo `hasta`). Es irrelevante en la práctica.

---

## 7.5 Cercanía: los círculos de Aron (escala IOS)

### 7.5.1 Qué es la escala original

La **escala de Inclusión del Otro en el Yo** (*Inclusion of Other in the Self*, IOS) de Aron, Aron y Smollan (1992) es una pregunta de **un solo reactivo** con dibujos: siete pares de círculos, uno rotulado «yo» y otro «otro», que van de separados a casi completamente encimados. Eliges el par que mejor describe tu relación. La idea es que en una relación cercana el otro pasa a «formar parte» de cómo te ves a ti mismo. Los autores la validaron en dos estudios: buena confiabilidad (da lo mismo si se repite), relación con otras medidas de cercanía y capacidad de predecir si una relación de pareja seguía meses después (Aron et al., 1992). Gächter, Starmer y Tufano (2015) la compararon con seis medidas de cercanía en 772 adultos y concluyeron que es una medida fiable de la cercanía **subjetiva**; un índice combinado de las otras escalas correlacionó ρ = .85 con la IOS. **[Validado]** como instrumento.

### 7.5.2 La versión de la app

`CirculosCercania` (en `ui/pantallas/Gente.kt`) dibuja siete pares de círculos de radio *r*; la distancia entre los centros del par *i* es

$$d_i = r\,(2.1 - 0.31\,(i-1)), \quad i = 1,\dots,7$$

es decir, de 2.1 *r* (los círculos no se tocan) a 0.24 *r* (casi uno encima del otro). Debajo de cada par va su número; al elegir uno, una línea bajo la fila dice la palabra de ese nivel (`CERCANIA`): 1 «Casi nada en común», 2 «Poco», 3 «Algo», 4 «Bastante», 5 «Mucho», 6 «Muy cercana», 7 «Casi parte de mí». Es opcional; tocar de nuevo el par elegido lo desmarca.

Como la distancia entre centros baja en línea recta, la **fracción encimada** de cada círculo no sube en línea recta. Calculada con la fórmula del área de intersección de dos círculos iguales:

| Nivel | 1 | 2 | 3 | 4 | 5 | 6 | 7 |
|---|---|---|---|---|---|---|---|
| *d*/*r* | 2.10 | 1.79 | 1.48 | 1.17 | 0.86 | 0.55 | 0.24 |
| Fracción encimada | 0 % | 4 % | 15 % | 30 % | 47 % | 65 % | 85 % |

No pude comprobar en esta sesión cómo están espaciados los círculos en la publicación original **[sin verificar]**, así que no puedo decir si esta progresión se parece a la suya.

**Diferencias con el original y qué implican.** **[Aproximación]**:

- **Etiquetas con palabras.** La IOS original es solo dibujo. Las palabras de la app (que aparecen al elegir un par) ayudan a que un «5» signifique lo mismo con el tiempo (como las anclas del capítulo 3), pero cambian el instrumento: alguien puede ajustar su elección por la palabra y no por el dibujo.
- **Se responde una vez por persona, no por día.** En los estudios, la IOS se aplica en un momento dado. En la app, la cercanía es un rasgo de la persona que **solo cambia cuando la editas**. Por eso `cercania_media` (sección 7.7) mide **a quién nombras** (personas que sientes más o menos cercanas), no **cómo te sentiste con ellas ese día**.
- **No se pregunta con regularidad.** Si no la actualizas, la cercanía de hace años sigue valiendo. No hay recordatorio para revisarla.

---

## 7.6 Presencias: estuve, pensé, mensaje, llamada (resumen)

El capítulo 3 (sección 3.13) explica las reglas de `data/Presencias.kt`. Lo que importa aquí:

- Cada persona de un día tiene uno de cuatro estados: `estuve`, `pense`, `mensajes` («mensaje») y, desde el esquema 28 (D.200), `llamada`. Hasta el esquema 27 eran tres, y una llamada se marcaba como `mensajes`; por eso todo lo que ya existía cuenta una llamada igual que un mensaje (`Presencias.aDistancia`), y lo que separa las llamadas va en una variable nueva, `personas_llamadas` (sección 7.7.1).
- **En el diario, el estado por omisión es «estuve»** si no tocas el nombre (H-1-6).
- Si alguien aparece **solo en momentos**, cuenta como «pensé» cuando el momento era «pensando en…» o «recuerdo» y no marcaste a nadie en persona (nada, «solo», «por mensaje o llamada» o esos dos); en cualquier otro caso, «estuve». Basta un momento con «estuve» para que el día cuente «estuve». Un momento nunca da «mensaje» ni «llamada»: esos dos solo salen del diario.
- **El diario manda**: si la persona está en el diario, se ignoran los momentos.
- `Presencias.delDia` **excluye los momentos privados** (`impulso`, `recaida`, `libido`; el impulso, desde 10a: hasta v84 sus @menciones contaban aquí).
- La pantalla «¿Estuviste o pensaste?» (`PantallaPresencias`) lista los días con personas sin revisar; «dejar todos como están» los da por revisados sin cambiar nada. Desde el 17 nov 2026, cualquier día pasado se puede marcar también desde la Biblioteca del diario («Personas de este día», `PersonasDelDia`), y queda revisado.

---

## 7.7 Las variables de personas en el panel

### 7.7.1 Variables fijas (`Estadistica.panel`)

Se calculan solo para los días en que **se pudo nombrar a alguien** (`Dinamicas.diasSociales`, desde la entrega 10c): los días con texto en el diario o con un momento no privado que nombra a alguien con @. Los demás días quedan **vacíos**, no en 0 (D.63; antes se calculaban para cada día con documento de diario o algún momento). Primero `Presencias.delDia` da el estado de cada persona; luego se busca el grupo de relación **de ese día** (sección 7.4).

| Variable | Definición exacta | Aparece en la lista de análisis si… |
|---|---|---|
| `personas` | Número de @personas **distintas** (canónicas) en el **texto del diario** y en los **momentos no privados** de ese día, sin importar su estado (vacío los días sin texto ni momento con @). Desde 10e (D.93); antes solo contaba el diario, y un día en que solo un momento nombró a alguien valía 0 (H-14-2) | siempre |
| `cercanos` | Número de personas con estado «estuve» y grupo `familia`, `pareja`, `amistad` o `casa` | hay alguien en Conocerte o en Tu gente |
| `vi_familia`, `vi_pareja`, `vi_amistades` | 1 si estuviste con al menos una persona de ese grupo; 0 si no | igual |
| `vi_convivientes` | 1 si estuviste con alguien cuyo nombre canónico está en la lista **actual** de convivientes (también pasada por `canon` desde 10c) **y** tiene algún grupo de relación | igual |
| `vi_expareja` | 1 si estuviste con alguien que **ese día** era expareja | alguien es o fue expareja |
| `vi_trabajo` | 1 si estuviste con alguien del grupo `trabajo` | alguien de Tu gente es del grupo trabajo |
| `personas_vistas`, `personas_pensadas`, `personas_mensajes` | Cuántas personas tuvieron cada estado (incluye personas sin clasificar). `personas_mensajes` cuenta «mensaje» **y** «llamada» (`Presencias.aDistancia`): es «mensaje o llamada», como hasta el esquema 27, cuando las llamadas se marcaban así | algún día tiene un estado distinto de «estuve» marcado, o algún momento «pensando en» nombra a alguien |
| `personas_llamadas` | Desde el esquema 28 (D.200): de las personas de `personas_mensajes`, cuántas fueron «llamada». Vacía antes del **primer día, por fecha, que tiene una llamada marcada** en el diario (`primeraLlamada`), porque antes las llamadas iban dentro de «mensajes» y no se sabe cuáles fueron; desde ese día, con la misma base que las demás (0 los días sociales sin llamadas) | algún día tiene una llamada marcada en el diario |
| `penso_en_pareja`, `penso_en_expareja`, `penso_en_familia`, `penso_en_amistades` | 1 si pensaste sin ver a alguien de ese grupo | lo anterior (y, para pareja y expareja, que existan) |
| `cercania_media` | Promedio de `cercaniaEn` (cercanía de ese día) de **todas** las personas del día (cualquier estado) que tengan cercanía; vacío si ninguna | alguien tiene cercanía |
| `cartas_otros` | Cartas escritas a otra persona ese día (0 desde la primera carta) | hay cartas a otros |
| `presencias_revisado` | 1 si ese día revisaste quién estuvo y en quién solo pensaste; 0 si hay personas en el diario sin revisar; vacío los días sin personas ni revisión (desde 10c) | siempre (es obvia con las sociales, sección 7.12) |

Hay además variables de **compañía en los registros de ánimo** (`acompanado_pct`, `con_pareja`, `con_amigos`…), que **no** salen de las @menciones sino de la pregunta «¿con quién estás?» de cada registro de ánimo. Desde el esquema 29 (D.201) cuentan todos los registros, no solo los de aviso, y «acompañado» es con alguien en persona. Se explican en el capítulo 3; son una segunda fuente, independiente, sobre lo mismo.

### 7.7.2 Variables dinámicas: una por persona (`Dinamicas.construir`)

- **`per_<nombre>`**: «Aparece @x (diario, mejor y peor momento, momentos, sueños o cartas) (0/1)» (la etiqueta menciona el mejor y el peor momento desde 10c). Vale 1 si la persona se menciona ese día en cualquiera de: texto del diario, texto del sueño, temas del sueño que empiezan con `@` (desde 10c; antes contaba cualquier etiqueta sin `#`, también las de lugares o cosas), «mejor momento» o «peor momento», el texto de un momento **no privado**, o una carta (como destinataria o dentro del texto). Vale 0 en los días en que se pudo nombrar a alguien (diario escrito o momento con @; `Dinamicas.diasSociales`) y en los días donde aparece otra persona; en los demás, vacío (D.63). `pen_` usa la misma base; `tema_`, los días con diario escrito o con un momento que lleva algún #tema.
  - En los análisis entran las **15** personas con más días, siempre que tengan **al menos 5 días**. En la exportación extendida, todas las que tengan al menos 2 días (hasta 400).
- **`pen_<nombre>`**: «Pensé en @x sin verla (0/1)». Vale 1 si `Presencias.delDia` le da estado «pensé» ese día. Entran las **10** con más días, con **al menos 3 días** (en la exportación extendida, desde 2).
- El nombre de la variable es el `slug` del nombre canónico (minúsculas sin acentos, con `_`), hasta 40 caracteres; si dos coinciden, se agrega `_2`, `_3`…

**No existe una variable por persona de «estuve con @x».** `per_` mezcla haber estado con ella, pensar en ella, soñarla o escribirle una carta (H-6-2).

### 7.7.3 Ejemplo trabajado

Un día inventado. Diario: «Desayuné con @ana y @beto. Me acordé de @caro.» Tocas `@caro` y queda en «pensé». Un momento de las 18:00, tipo «pensando en…», sin compañía marcada: «@dani me hace falta». Esa noche sueñas con `@eli`.

Relaciones de ese día: ana = familia (cercanía 6), beto = pareja (7), caro = amistad cercana (5), dani = amistad (4), eli = colega (sin cercanía).

1. `Presencias.delDia`: ana → estuve, beto → estuve, caro → pensé (lo marcaste en el diario), dani → pensé (solo en un momento «pensando en», sin compañía). eli no aparece (los sueños no cuentan aquí).
2. `personas` = 4 (ana, beto y caro del diario, dani del momento; eli no, porque los sueños no cuentan). Antes de 10e valía 3: solo contaba el diario.
3. `personas_vistas` = 2, `personas_pensadas` = 2, `personas_mensajes` = 0. `personas_llamadas` = 0 si ese día es igual o posterior al primer día con una llamada marcada; vacía si es anterior. Si hubieras marcado a `@beto` como «llamada» en vez de dejarlo en «estuve», serían `personas_vistas` = 1, `personas_mensajes` = 1 y `personas_llamadas` = 1 (y `vi_pareja` = 0, `cercanos` = 1).
4. `cercanos` = 2 (ana familia, beto pareja). `vi_familia` = 1, `vi_pareja` = 1, `vi_amistades` = 0 (caro y dani fueron «pensé»).
5. `penso_en_amistades` = 1 (caro y dani son del grupo amistad). `penso_en_familia` = 0.
6. `cercania_media` = (6 + 7 + 5 + 4) / 4 = **5.5** (incluye a las pensadas).
7. `per_ana` = `per_beto` = `per_caro` = `per_dani` = `per_eli` = 1 (eli por el sueño, si la escribiste `@eli` en su texto o en sus temas; en los temas, una etiqueta `eli` sin @ ya no cuenta desde 10c). `pen_caro` = `pen_dani` = 1.
8. Al día siguiente solo respondes un aviso de ánimo, sin escribir el diario ni nombrar a nadie: desde 10c, todas estas variables quedan **vacías** ese día (antes, `vi_familia = 0`, `personas_vistas = 0`…).

### 7.7.4 Cuándo falla

- **Un 0 no siempre quería decir «no la vi» (resuelto en parte en 10c, D.63).** El panel ponía `vi_familia = 0`, `personas_vistas = 0`, etc. en **cualquier día con documento de diario o con algún momento**, aunque ese día no hubieras escrito el diario (H-6-13). Ahora el 0 solo aparece los días con diario escrito o con un momento que nombra a alguien. Sigue siendo «no la nombré»: un diario escrito sin @ cuenta como «no vi a nadie», y quien no escribe nombres en el diario sale sin compañía.
- **Lo que no se nombra no existe** (sección 7.3.4).
- **«Estuve» por omisión** infla las presencias (H-1-6).
- **`personas_llamadas` empieza en la fecha del primer día marcado, no en la versión que trajo la llamada** (H-28-1). Si marcas una llamada en un día viejo, la variable empieza ese día, y los días sociales entre ese y la v292 valen 0 aunque hayas llamado, porque entonces las llamadas se marcaban como «mensajes». Para comparar años, usa `personas_mensajes`, que mide lo mismo antes y después.
- **Relaciones proyectadas** hacia atrás o con fecha de cambio tardía (sección 7.4.5).

---

## 7.8 Co-mención como aproximación de co-presencia

### 7.8.1 Qué se hace

La Constelación y la Red trazan una línea entre dos personas cuando **aparecen el mismo día lógico**. La idea implícita: si nombras a dos personas el mismo día, es probable que se relacionen (estaban juntas, o las viste en el mismo contexto).

### 7.8.2 Qué tan buena es esa aproximación

**[Aproximación]** débil, por varias razones:

- **El mismo día no es el mismo momento.** Si ves a tu hermana en la mañana y a un compañero en la noche, aparecen juntos aunque nunca se hayan visto. La co-mención mide **co-ocurrencia en tu día**, no que esas personas compartan algo.
- **No distingue el estado.** La Constelación y la Red cuentan la mención sin mirar si fue «estuve», «pensé», «mensaje» o «llamada»: pensar en alguien mientras estás con otra persona crea una línea.
- **Depende de cuánto escribes.** Los días con diarios largos generan muchas líneas; los días con una línea, ninguna.
- **La memoria de con quién interactuamos es imperfecta.** En estudios clásicos, lo que la gente reporta de sus interacciones coincide solo en parte con lo observado (Bernard et al., 1984). Y al comparar registros del teléfono con lo que las personas reportan, los dos tipos de datos se parecen pero no son lo mismo: lo reportado se desvía según qué tan reciente y qué tan llamativa fue la interacción (Eagle et al., 2009). El diario tiene este sesgo: anotas a quien recuerdas o te importó, no a todos.

Por eso la app exige **al menos 2 días juntas** para dibujar una línea derivada (`minJuntos = 2`; sección 7.10), lo que filtra coincidencias de un solo día. Y la Red permite **declarar** quién conoce a quién (sección 7.10.2), que es más fiable que la co-mención.

---

## 7.9 La Constelación

> **Desde el 9 nov 2026 (D.169)**, la Constelación y la Red son las dos vistas («cielo» y «red») de un solo grafo, en la pantalla **Social** de Vida, junto con Tu gente (plegada). El cálculo no cambió: `GrafoSocial.cielo` usa `Constelacion.calcular` con las mismas reglas de distancia, tamaño y ángulo, y `GrafoSocial.red` usa `RedPersonas` (`ui/pantallas/Social.kt`). Lo nuevo es cómo se mira: el grafo se abre en pantalla completa y se acerca con los dedos, de 1× a 16×. Los puntos y las letras no crecen al acercar, se separan, y con más zoom aparecen más nombres: se ven los de quienes tienen al menos `máximo de días / (4 × zoom²)`. Lo de esta sección y la siguiente que menciona `PantallaConstelacion` o `PantallaRed` describe lo que hoy hace `PantallaSocial`.

### 7.9.1 Qué muestra

Tu gente como un cielo: tú en el centro, cada persona una estrella. **Más grande** si la mencionaste más días; **más cerca del centro** si la mencionaste hace poco. Las personas que aparecen juntas quedan unidas por líneas. El color indica la relación. Está en `ui/pantallas/Constelacion.kt`.

### 7.9.2 Cómo lo hace exactamente (`Constelacion.calcular` y `PantallaConstelacion`)

1. **Periodo**: «3 meses» (90 días), «un año» (365, por omisión) o «siempre». Se toman los días con fecha ≥ hoy − periodo.
2. **Quién aparece**: menciones del **diario** y de los **momentos no privados** dentro del periodo, con nombre canónico. Para cada persona: `dias` = días distintos con mención; `ultima` = el día más reciente.
3. **Quiénes salen**: las **80** con más días.
4. **Líneas**: pares que aparecen el mismo día en **2 días o más** del periodo.
5. **Distancia al centro** (fracción del radio del dibujo):

$$d = \left(0.30 + 0.64\cdot \min\!\left(1, \frac{\text{días desde la última mención}}{P}\right)^{0.6}\right)\cdot 0.94$$

   donde *P* es el periodo en días (para «siempre», los días desde el primer diario, con mínimo 30). Así, alguien mencionado hoy queda a 0.28 del radio, y alguien no mencionado en todo el periodo, a 0.88. El exponente 0.6 abre más espacio entre los recientes.

6. **Ángulo**: el «ángulo de girasol» (2.399963 radianes ≈ 137.5° entre una estrella y la siguiente, por orden de días) más un pequeño ajuste fijo por nombre (hasta 0.35 radianes, según el `hashCode` del nombre). Sirve **solo para que no se encimen**: el ángulo **no significa nada**, y cambia si cambia el orden de las personas. El comentario del código decía «ángulo fijo por su nombre»; desde 10c dice esto (H-6-14).
7. **Tamaño**: radio = 2.5 + 7·√(días / días de la más mencionada), en dp (unidades de pantalla), con un halo de 2.2 veces ese radio.
8. **Líneas**: opacidad = min(0.12 + 0.06·*n*, 0.5) y grosor = min(0.6 + 0.15·*n*, 2) dp, con *n* = días juntas.
9. **Color**: grupo de relación **actual** (`Perfiles.relacion(p)` sin fecha): casa, familia, pareja, amistad, trabajo y expareja (tenue); las demás, del color del texto.
10. **Nombres**: solo las 14 primeras (o la que tocas). Al tocar una estrella: días, última vez, relación y «suele aparecer con» las 4 personas con más días juntas.
11. Tres anillos de guía a 1/3, 2/3 y el total del radio útil; son decorativos, no umbrales.

![Figura 7.2](figuras/fig17_constelacion.png)

*Figura 7.2. Una constelación de un año con 16 personas inventadas, calculada con las fórmulas de la app. Derecha: la curva que convierte «hace cuántos días» en distancia. Script: `figuras/fig17_constelacion.py`.*

### 7.9.3 Ejemplo

Con el periodo de un año: `@fer` fue mencionada 44 días, la última hace 20. La más mencionada tiene 210 días. Distancia: (20/365)^0.6 = 0.175; 0.30 + 0.64·0.175 = 0.412; ×0.94 = **0.387** del radio. Tamaño: 2.5 + 7·√(44/210) = 2.5 + 7·0.458 = **5.7 dp**.

### 7.9.4 Razonamiento y cuándo falla

Es una **visualización**, no un análisis: no produce variables ni entra en las correlaciones. **[Diseño propio]**. Combina dos ideas útiles: *frecuencia* (tamaño) y *recencia* (distancia). Hasta donde sé, la literatura sobre el tamaño de las redes sociales describe «círculos» de cercanía cada vez más amplios (no lo verifiqué en esta sesión **[sin verificar]**), pero aquí la distancia mide **recencia de la mención**, no cercanía emocional; para esa está la escala IOS.

Límites:

- **Color con la relación de hoy** (pista 6 del plan, confirmada). Una expareja aparece en rosa tenue aunque en el periodo mostrado haya sido tu pareja casi todo el tiempo. Para un dibujo de «cómo está hoy tu cielo» es razonable; solo hay que saberlo (H-6-14).
- **La distancia premia la última mención.** Una persona que viste a diario durante 11 meses y no mencionas desde hace 30 días queda más lejos que alguien que nombraste una vez ayer.
- **Las líneas son co-menciones** (sección 7.8).
- **Momentos de impulso**: hasta v84 no eran «privados» para el código y sus @menciones contaban; desde 10a no (sección 7.13).

---

## 7.10 La pantalla Red

### 7.10.1 Qué muestra

Quién conoce a quién, como un grafo. Las **líneas firmes** son lo que **dijiste** en Tu gente; las **finas**, personas que aparecen juntas en tu diario o tus momentos **al menos 2 días**. Arriba, tres cifras: personas, densidad y número de grupos. Está en `PantallaRed` (`ui/pantallas/Lote3.kt`) y `RedPersonas` (`data/Lote3.kt`).

### 7.10.2 Vínculos declarados

En la ficha de una persona, «¿A quién conoce?» muestra a **todas** las personas (primero las ya vinculadas; con buscador si pasan de 12; hasta el 10 nov 2026 solo 24, D.173). La pantalla pide: «Marca un vínculo solo si tendrían trato entre sí aunque tú no estuvieras». Cada toque avanza: sin decir → se conocen → amigos → familia entre sí → pareja → colegas → se conocen, sin trato → no se conocen → sin decir (`RedPersonas.siguiente`). Se guarda un `Vinculo(a, b, tipo)` con el par ordenado alfabéticamente, así que es **simétrico** (si A conoce a B, B conoce a A).

**Qué tipos unen (`RedPersonas.une`).** Todos menos dos. «No se conocen» y, desde el esquema 23 (D.180), «se conocen, sin trato» (se conocen de vista, pero no se hablan) son información explícita: se guardan y se exportan, pero ese par **no** se dibuja ni cuenta como unido, aunque aparezcan juntas. «Amigos» también llega en el esquema 23. Los valores de antes no cambian.

**Qué tan fuerte es cada tipo (`RedPersonas.peso`, D.180).** Pareja y familia 1.0; amigos 0.8; colegas 0.6; se conocen (o un par sin tipo, que solo aparece junto) 0.3; sin trato y no se conocen 0. **[Diseño propio]**: los números son una escala ordinal razonable, no una medida validada. Por eso se usan solo en dos sitios: el **dibujo** (los vínculos fuertes tiran más y su línea es más gruesa) y, en R, una **restricción de Burt ponderada** que se da aparte. El grado, los componentes, la densidad y la restricción de siempre siguen contando «hay línea o no», para poder compararse con lo calculado antes y con la literatura. Los pesos no se guardan: salen del tipo, así que cambiarlos no toca los datos. *Ejemplo (inventado):* marcas a Ana y Luis como pareja y a Ana y Marta como «sin trato»: Ana y Luis quedan pegados y con línea gruesa; entre Ana y Marta no hay línea, y Marta no suma al grado de Ana.

Desde la entrega 10c (D.73, H-9-22), los vínculos pasan por los nombres canónicos: `RedPersonas.dichos()` traduce cada par con `canon`, descarta los que quedan como la misma persona y, si dos vínculos dichos con nombres distintos caen en el mismo par, se queda con el último. Al guardar (`poner`), se quita también lo dicho antes con otro nombre de las mismas dos personas. Antes, si uniste `@anita` con `@ana`, lo dicho de `@anita` no aparecía en la Red.

### 7.10.3 Cómo se calcula (`RedPersonas.calcular(minJuntos = 2, max = 45)`)

1. Para **todo el historial** (sin periodo), junta por día las personas del **diario** y de los **momentos no privados**.
2. `dias[p]` = días con mención; `juntos[a, b]` = días en que aparecen las dos.
3. **Nodos**: las **45** personas con más días, **más** todas las que tengan algún vínculo declarado (aunque tengan 0 días).
4. **Aristas**: pares con `juntos ≥ 2` **o** con vínculo declarado (de cualquier tipo), siempre que ambos estén entre los nodos.
5. **Líneas que cuentan** («conectadas», `RedPersonas.une`): todas menos las declaradas «no se conocen» o, desde el esquema 23, «se conocen, sin trato».
6. **Grado** de cada nodo: número de líneas que cuentan.

### 7.10.4 Las tres cifras

- **Personas**: número de nodos *n*.
- **Densidad**: líneas que cuentan / (*n*(*n*−1)/2), en porcentaje. Incluye en *n* a las personas sin ninguna línea.
- **Grupos** (`componentes`): número de componentes conectadas **sin contar a quienes no tienen ninguna línea** de las que se muestran. Usa la técnica de *unión-búsqueda* (cada nodo apunta a un «representante» de su grupo; al encontrar una línea se juntan los dos grupos). Desde 10c, la función decide quién «tiene líneas» con las aristas que recibe, no con el grado guardado.

**Ejemplo.** 10 personas; líneas: un triángulo (A-B, B-C, A-C), una pareja de líneas (D-E, E-F), una línea G-H; I y J sin líneas. Densidad = 6 / 45 = **13 %**. Grupos = **3** ({A,B,C}, {D,E,F}, {G,H}); I y J no cuentan como grupo.

### 7.10.5 El dibujo: un modelo de fuerzas

`RedPersonas.acomodar` coloca los nodos con un **modelo de fuerzas** del tipo de Fruchterman y Reingold (1991): imagina que todos los nodos se repelen como imanes del mismo polo y que cada línea es un resorte que acerca a los unidos. Tras muchas vueltas, los grupos que se conocen quedan juntos y los grupos separados se alejan. **[Validado]** como técnica de dibujo (es estándar); no es una medida.

Parámetros exactos: posiciones iniciales al azar con semilla fija 7 (el dibujo es siempre igual con los mismos datos); distancia ideal *k* = 0.5/√*n*; repulsión *k*²/*d* entre todos los pares; atracción *d*²/*k*·peso en cada línea que cuenta, con peso **1.4** si es declarada y min(0.5 + 0.05·juntos, 1.2) si es derivada; una leve atracción al centro (0.12 × la distancia al centro) para que los sueltos no se vayan a las orillas; **300** vueltas con un paso máximo («temperatura») que empieza en 0.1 y se multiplica por 0.985 cada vuelta (mínimo 0.002); al final se estira todo al cuadro de 0.1 a 0.9.

Estilo: líneas declaradas más opacas (punteadas si son «colegas») y de grosor 1 + 2 × peso dp (pareja y familia 3, amigos 2.6, colegas 2.2, se conocen 1.6; hasta el esquema 22, todas de 2 dp); derivadas de 1 dp y tenues. En el acomodo, una línea declarada tira con fuerza 0.8 + peso (antes, 1.4 todas). Radio del nodo = 4 + 8·√(días / máximo) dp. Nombres visibles si la persona tiene al menos 1/4 de los días de la más mencionada, si hay 15 personas o menos, o si la tocas. El botón «solo lo que dije» quita las líneas derivadas. Desde el 17 de noviembre de 2026 hay un tercer botón, «solo lo que escribí» (`GrafoSocial.red(ESCRITOS)` en `ui/pantallas/Social.kt`), que hace lo contrario: deja solo las líneas de co-mención (pares que aparecen juntos en al menos 2 días, también los que dijiste en Tu gente, pero sin su tipo) y solo a las personas mencionadas alguna vez; ahí el grosor va de 1 a 4 dp según √(días juntas / días juntas del par que más), y el grado, la densidad y los grupos de arriba se recalculan con esas líneas, igual que con «solo lo que dije». Es solo una vista: no cambia lo que se exporta ni `vm_red()`. **[Diseño propio]**.

### 7.10.6 Constelación frente a Red

| | Constelación | Red |
|---|---|---|
| Pregunta que responde | ¿Quién está presente en mi vida y desde cuándo? | ¿Cómo se conectan entre sí las personas de mi vida? |
| Periodo | 3 meses, un año o siempre | todo el historial |
| Personas | 80 más mencionadas | 45 más mencionadas + las que tienen vínculos dichos |
| Posición | ángulo decorativo; distancia = recencia | modelo de fuerzas: cerca = conectadas |
| Tamaño | días mencionada | días mencionada |
| Líneas | solo co-mención (≥ 2 días) | co-mención (≥ 2 días) + vínculos declarados |
| Color | grupo de relación actual (agrupado) | grupo de relación actual (agrupado, desde 10c) |
| Cifras | ninguna | personas, densidad, grupos |

### 7.10.7 Cuándo falla

- **Colores incompletos (resuelto en 10c, D.73).** Hasta 10c, el color salía de la relación **tal cual** (`amistad_cercana`, `colega`, `companero`, `mentor`), que no estaba en la tabla de colores, y una amistad cercana o un colega salían sin color (H-6-5). Ahora cada nodo tiene `grupo = Personas.grupo(relacion)` y el color sale de ahí, como en la Constelación.
- **«Solo lo que dije» contaba grupos de más (resuelto en 10c, D.73).** Al activar ese filtro, el grado seguía siendo el de todas las líneas, y alguien que solo tenía líneas derivadas (ya ocultas) contaba como un grupo de una sola persona (H-6-6). Ahora `RedPersonas.grados(nodos, aristas)` recalcula el grado con las líneas que se ven, y `componentes` solo cuenta a quien tiene alguna de esas líneas. Ejemplo (prueba `CalculosPrueba.redConLineasFiltradas`): A-B dicha y C-D solo por co-mención; con todo, 2 grupos; con «solo lo que dije», 1 grupo, y C queda con grado 0.
- **La densidad depende de cuántas personas sueltas haya.** Con 45 nodos hay 990 pares posibles; muchas personas mencionadas pocas veces y sin líneas bajan la densidad sin que tu red sea «menos unida».

---

## 7.11 Métricas en R: `vm_red()`

### 7.11.1 Qué se exporta

`Exportar.filasRed` llama a `RedPersonas.calcular(minJuntos = 1, max = 400)`:

- `vm_red_nodos.csv`: `persona`, `relacion` (actual, sin agrupar para Tu gente; agrupada para Conocerte), `grupo` (desde 10c: el grupo de relación, el mismo que da el color en la app), `cercania` (actual), `dias_mencion`, `grado` (calculado con **cualquier** co-mención, `minJuntos = 1`).
- `vm_red_vinculos.csv`: `a`, `b`, `tipo_declarado` (vacío si no lo dijiste), `dias_juntos`.

Exportar con `minJuntos = 1` permite elegir el umbral en R. Pero ojo: el `grado` del archivo **no** es el que muestra la app (que usa 2 días). Desde la entrega 10d el diccionario lo dice en esa columna: «líneas que dijiste (salvo "no se conocen") o con 1 día o más juntas. La Red de la app pide 2 días y muestra 45 personas; aquí van hasta 400» (P-32, incisos c y d de H-6-7, que se documentan en vez de cambiarse).

### 7.11.2 Qué hace `vm_red(declaradas = FALSE, min_juntos = 2, min_dias = 3)`

1. Quita **siempre** los pares declarados «no se conocen» o «sin trato» (este, desde el esquema 23), aunque aparezcan juntos muchos días (como la app; desde la entrega 10d). De los demás, se queda con los declarados **o**, si `declaradas = FALSE`, con los pares con `dias_juntos ≥ min_juntos`. Si no hay ningún par (`vm_red_vinculos.csv` vacío o ausente), sigue con una red sin líneas en vez de fallar (H-9-23).
2. **Elige a las personas** (desde 10e, D.106): deja fuera a quien se mencionó menos de `min_dias` días (por omisión, 3), salvo que tenga alguna línea dicha en Tu gente que no sea «no se conocen». Avisa cuántas quedan de cuántas, y se detiene si no queda nadie. Las líneas de las personas que salen también se quitan. Con `min_dias = 0` usa **todos** los nodos del archivo (hasta 400), como antes de 10e. El 3 es **[Diseño propio]**: quita a quien apareció una o dos veces sin exigir tanto que la red se vacíe.
3. Arma el grafo no dirigido con esas personas, tengan o no líneas.
4. Calcula:
   - **`densidad`** = `igraph::edge_density(g)`: líneas / (*n*(*n*−1)/2), sin el ego.
   - **`componentes`** = `sum(igraph::components(g)$csize > 1)`: número de grupos con al menos una línea, **sin contar a las personas sin líneas**, como la app (desde la entrega 10d; antes, `components(g)$no` contaba a cada persona aislada como un grupo).
   - **`aisladas`** = `sum(igraph::components(g)$csize == 1)`: las personas sin ninguna línea, aparte.
   - **`restriccion_burt`**: agrega un nodo «yo» unido a todas las personas y calcula `igraph::constraint` para «yo».
   - **`grado`**: grado de cada persona, de mayor a menor.
   - **`composicion`**: cuántas personas hay de cada relación (`table(relacion)`).
5. Dibuja el grafo con tamaño 4 + 2·√(días mencionada) y color por relación.

Requiere el paquete `igraph`.

### 7.11.3 Las métricas explicadas

**Densidad.** Si de 10 personas hay 9 pares que se conocen, la densidad es 9/45 = 0.20: uno de cada cinco pares posibles está unido. Una red personal densa es un grupo donde todos se conocen (un pueblo, una familia grande); una poco densa, varios mundos separados (trabajo, escuela, familia). Ninguna es «mejor» en sí: Burt (2004) muestra ventajas de ser el puente entre grupos que no se conocen (acceso a ideas y opciones distintas); de las redes densas se dice en general que dan más apoyo y confianza mutua, afirmación que no verifiqué con una fuente en esta sesión **[sin verificar]**.

**Componentes.** Cuántos «mundos» sin ninguna conexión entre sí tiene tu red.

**Restricción de Burt.** Burt llamó **huecos estructurales** (*structural holes*) a la ausencia de conexión entre dos de tus contactos: si conoces a dos personas que no se conocen entre sí, tú eres el puente. Su **restricción** (*constraint*) mide lo contrario: qué tanto tu tiempo y atención están «encerrados» en contactos redundantes, que se conocen entre sí. La fórmula (la que documenta `igraph::constraint`) es

$$C_i = \sum_{j \ne i} \Big(p_{ij} + \sum_{q \ne i,j} p_{iq}\,p_{qj}\Big)^2, \qquad p_{ij} = \frac{a_{ij}+a_{ji}}{\sum_{k \ne i}(a_{ik}+a_{ki})}$$

donde *a*<sub>ij</sub> = 1 si *i* y *j* están unidos. Sin pesos, *p*<sub>ij</sub> es simplemente 1/(grado de *i*): la parte de tu atención que «invierte» *i* en *j*. El término de adentro suma la inversión **indirecta**: lo que inviertes en *q* que a su vez invierte en *j*. Si tus contactos se conocen, cada uno te «llega» también por los demás y la restricción sube.

**Ejemplo trabajado (Figura 7.3).** Tú y 6 personas; `vm_red()` te une a las 6.

- **Nadie se conoce.** Cada *p* = 1/6 y no hay caminos indirectos: *C* = 6 × (1/6)² = **0.167** (en general, 1/*n*).
- **Dos grupos de 3** (cada grupo se conoce entero, sin conexión entre grupos). Cada persona tiene grado 3 (dos de su grupo + tú). Para un contacto *j*: directo 1/6; indirecto por sus dos compañeros de grupo, 2 × (1/6)(1/3) = 1/9. Término: (1/6 + 1/9)² = (5/18)² = 0.0772; × 6 = **0.463**.
- **Todos se conocen.** Cada persona tiene grado 6. Para un contacto *j*: directo 1/6; indirecto por los otros 5, 5 × (1/6)(1/6) = 5/36. Término: (11/36)² = 0.0934; × 6 = **0.560** (en general, (2*n*−1)²/*n*³).
- **Dos grupos con un puente** (a3 conoce a b1): **0.483**. Para ti, el puente *sube* la restricción, porque tus dos mundos ya no dependen solo de ti. Para a3, en cambio, es una ventaja: en la red sin ti, su restricción es 0.611 frente a 1.007 de sus compañeros de grupo; es la persona que une los dos grupos.

Estos números los calcula el script de la figura con la fórmula escrita a mano y los compara con `networkx.constraint` (coinciden). Para el ego unido a todas, `igraph` y `networkx` suman sobre las mismas personas, así que deberían coincidir también con R; **no pude ejecutar R en esta sesión** para confirmarlo **[sin verificar]**.

![Figura 7.3](figuras/fig18_burt_puente.png)

*Figura 7.3. Restricción de Burt del ego y densidad en cuatro redes de 6 personas (datos sintéticos). Script: `figuras/fig18_burt_puente.py`.*

**Composición.** Qué proporción de tu red es familia, amistad, trabajo… Es la descripción más sencilla de una red personal y una de las más usadas en el análisis de redes egocéntricas (Perry et al., 2018).

### 7.11.4 Razonamiento y validez

Las métricas son estándar **[Validado]** como definiciones (Burt, 2004; Perry et al., 2018). Lo que **no** está validado es la red sobre la que se calculan **[Aproximación]**:

- Las líneas derivadas son co-menciones (sección 7.8), no relaciones confirmadas. Con `declaradas = TRUE` solo cuentan las que dijiste, que son más fiables pero quizá incompletas.
- Los nodos son personas **mencionadas**, no tu red real.
- **La restricción y la densidad dependen mucho del número de personas.** Con el ego unido a todas, la restricción mínima es 1/*n*: con 400 personas puede bajar hasta 0.0025 solo por haber mencionado a mucha gente una vez. El archivo exportado no pone un mínimo de días para los nodos, y hasta 10e `vm_red()` tampoco: cada persona mencionada un solo día bajaba la densidad y la restricción sin cambiar nada de tu red de verdad (H-6-8). Desde 10e (D.106), `vm_red()` pide por omisión 3 días (`min_dias = 3`). La app no filtra así (toma las 45 más mencionadas); queda dicho aquí. Para comparar en el tiempo, conviene usar el mismo `min_dias` en todos los periodos.

### 7.11.5 Diferencias entre la app y R (H-6-7)

| Aspecto | App (pantalla Red) | R (`vm_red`) |
|---|---|---|
| Personas | 45 más mencionadas + declaradas | hasta 400, con al menos `min_dias` días (3 por omisión, desde 10e) + las que tienen una línea dicha |
| Pares «no se conocen» que aparecen juntos ≥ umbral | **no** cuentan como línea | **no** cuentan (igual desde 10d; antes sí contaban) |
| Grupos / componentes | sin contar a las personas sin líneas | sin contar a las personas sin líneas (desde 10d), y aparte `aisladas` |
| Grado | con co-mención ≥ 2 días | en el CSV, con ≥ 1 día; en R, recalculado con `min_juntos` |
| Relación | grupo actual (desde 10c) | `composicion` y color por la columna `grupo` desde 10c (las exportaciones viejas, sin esa columna, usan `relacion`) |

Desde la entrega 10d (P-32) solo quedan dos diferencias, las de personas y de grado, y el diccionario las dice. Con los mismos datos, la app y R pueden dar todavía **densidades y número de grupos distintos** por esas dos razones, no por error de cálculo; con `min_juntos = 2` y filtrando a las mismas 45 personas, deberían coincidir; desde 10e, ese filtro no es el que hace `min_dias`, que corta por días y no por puesto (no lo comprobé con datos reales: R no corre en la compilación automática; sí corrí `vm_red()` con un archivo inventado de 3 personas, un par con 3 días juntas y otro declarado «no se conocen»: 1 grupo, 1 aislada).

---

## 7.12 Cómo entran las personas en las correlaciones

Las variables de las secciones 7.7.1 y 7.7.2 entran en la lista de relaciones de Explorar con el mismo método que todas las demás (capítulo 6, secciones 6.5 a 6.10): mínimo de días con dato, quitar la tendencia, intervalo y corrección por comparaciones múltiples. Lo específico de las personas:

- **Cuántas entran**: 15 `per_` (≥ 5 días) y 10 `pen_` (≥ 3 días). Es un filtro razonable para no llenar la lista de casos raros, pero significa que las relaciones con personas poco frecuentes **no se buscan** en la app. En R sí se pueden buscar: desde 10d el panel de R es `vm_panel_extendido.csv`, que trae a todas las personas con 2 días o más (hasta 400), aunque `vm_relaciones()` cruza por omisión solo las variables de la app (`vm_variables.csv`); las demás se piden con `variables = c(...)`.
- **Pares «obvios» que se excluyen** (`Estadistica.obvia`), porque se mueven juntos por construcción:
  - cada `per_` con `personas`, `cercanos`, `vi_familia`, `vi_pareja`, `vi_amistades`, `vi_convivientes`, `palabras`, `cartas_otros` y, desde 10c, también `personas_vistas`, `personas_pensadas`, `personas_mensajes`, `vi_expareja`, `vi_trabajo`, `cercania_media`, `presencias_revisado` y los `penso_en_*`, y, desde el esquema 28, `personas_llamadas` (`Dinamicas.AGREGADOS["per_"]`);
  - cada `pen_` con `personas`, `personas_pensadas` y los `penso_en_*`;
  - `per_x` con `pen_x` de la misma persona;
  - y las familias fijas de `Estadistica.FAMILIAS`: {`palabras`, `personas`, `hitos_n`}, {`cercanos`, `vi_familia`, `vi_pareja`, `vi_amistades`, `vi_convivientes`, `personas`, `palabras`}, {`cercanos`, `vi_familia`, `vi_pareja`, `vi_amistades`, `vi_expareja`, `vi_trabajo`, `cercania_media`, `personas`}, {`personas`, `personas_vistas`, `personas_pensadas`, `personas_mensajes`, `cercanos`}, {`personas_pensadas`, `penso_en_*`} y, desde 10c, {`presencias_revisado`, `personas`, `personas_vistas`, `personas_pensadas`, `personas_mensajes`, `cercanos`, `palabras`}. Desde el esquema 28, `personas_llamadas` entra en los dos conjuntos que tienen `personas_mensajes` (no se agrega ningún conjunto): es una parte de ella y se mueve con ella por construcción.
- **R usa la misma lista (desde 10d).** Hasta 10d, la lista de pares obvios de R era mucho más corta que la de la app y no tenía ninguna de estas familias de personas, así que en `vm_relaciones()` varios de estos pares sí aparecían (H-5-2). Desde 10d (P-31), la exportación trae `vm_familias.csv`, generado con `Estadistica.familias` a partir de las mismas reglas de `obvia()` (incluidas las de `per_` y `pen_`, también para las personas que solo están en el panel extendido), y `vm_obvia`/`vm_relaciones()` lo leen. Solo con una exportación vieja, sin ese archivo, R vuelve a su lista corta.
- **Lo que no se excluía y debía (resuelto en 10c, D.73)**: `per_x` con `personas_vistas`, `personas_mensajes`, `vi_expareja`, `vi_trabajo` y `cercania_media` no estaban en `AGREGADOS["per_"]`, y salían como relación aunque fueran por construcción (H-6-10). Ahora sí están.
- **Dos personas entre sí** (`per_ana` con `per_beto`) **no** se excluyen: una relación positiva entre ellas es su co-mención, que es la misma información de la Red. No es un error, pero no es un hallazgo nuevo.
- **La relación de cada día sí se usa** en `vi_*`, `penso_en_*` y `cercania_media` (sección 7.4), salvo la lista de convivientes de `vi_convivientes`, que es la actual. Las variables `per_`/`pen_` son por persona, sin relación.

---

## 7.13 Privacidad: dónde entran los momentos privados

Desde el módulo 10a, un momento es privado si su tipo es `impulso`, `recaida` o `libido` (`Momento.privado`, regla única en `data/Privado.kt`). Sus @menciones y #temas **no entran en nada de este capítulo**:
- no entran en presencias, `vi_*`, `personas_vistas`, `pen_`, Constelación ni Red (ni en `vm_red_*`);
- no entran en `per_` ni `tema_`, porque `Dinamicas.construir` filtra los privados, y sus días ya no cuentan como «días con diario» para los ceros;
- no entran en `Personas.menciones` (Tu gente, la tarjeta «¿Quién es @x?», los duplicados, «¿A quién conoce?»), ni en las sugerencias de @ y # al escribir.

Esto vale con o sin el seguimiento privado activado. Los momentos privados solo se ven en la pantalla Privado y van completos a la exportación para R (`vm_momentos.csv`), donde sus menciones se pueden analizar si se quiere.

**Hasta v84** (H-6-1):
- las recaídas y la libido entraban en `per_`, `tema_` y `Personas.menciones`, sin importar el interruptor;
- los impulsos no eran privados para el código y entraban **en todo**.

La pista 4 del plan («la constelación toma los momentos excepto el tipo `recaida`; la red excluye todos los privados») **no se confirmó en esa forma**: ya entonces la Constelación y la Red usaban el mismo criterio.

---

## 7.14 Resumen de decisiones

| Decisión | Clasificación | Respaldo |
|---|---|---|
| Solo cuentan las personas escritas con @ | Diseño propio | — |
| Equivalencias y detección de duplicados (Levenshtein ≤ 2, prefijo) | Diseño propio | — |
| Relación con historial por fecha | Diseño propio (bien fundado) | Tratamiento estándar de covariables que cambian en el tiempo |
| Grupos de relación (12 → 5 + otros) | Diseño propio | — |
| Cercanía con círculos de Aron (IOS) con etiquetas | Aproximación | Aron et al. (1992); Gächter et al. (2015) |
| Presencias (estuve / pensé / mensaje / llamada; la llamada, aparte desde el esquema 28 y contada como mensaje en lo que ya existía) | Diseño propio | capítulo 3 |
| Co-mención el mismo día como vínculo (≥ 2 días) | Aproximación (débil) | Bernard et al. (1984); Eagle et al. (2009), sobre los límites del autorreporte |
| Constelación (tamaño = frecuencia, distancia = recencia) | Diseño propio (visualización) | — |
| Dibujo por modelo de fuerzas | Validado (técnica de dibujo) | Fruchterman y Reingold (1991) |
| Densidad, componentes, restricción de Burt, composición | Validado (definiciones) | Burt (2004); Perry et al. (2018) |
| Ego unido a todas para la restricción | Validado (en una red egocéntrica el ego está unido, por definición, a cada contacto) | Perry et al. (2018) |
| Topes de 15 `per_` y 10 `pen_` en los análisis | Diseño propio | — |

---

## 7.15 Resumen del capítulo

1. La app reconoce a las personas **solo por `@nombre`**, en minúsculas, con equivalencias que desde la entrega 10c se siguen en cadena (hasta 8 pasos, con los ciclos unidos). Cada función lee textos distintos (sección 7.2), así que «aparecer» no significa lo mismo en todas partes.
2. La **relación con historial** es una buena decisión: los análisis usan la relación de cada día. Sus límites: lo anterior a la primera clasificación se proyecta, y Conocerte no tiene historial (H-6-4); desde 10c, al menos, sus nombres se comparan con las equivalencias, y la cercanía se puede borrar y queda en el historial. Desde 10e se puede decir en qué día cambió de verdad la relación (H-6-3, en parte); si no se dice, vale el día de la anotación.
3. La **cercanía** usa la escala IOS, validada, con etiquetas añadidas y respondida una vez por persona; `cercania_media` describe a quién nombras, no cómo te fue con ellos ese día.
4. Las variables sociales del panel ponían **0 en días sin diario** pero con algún momento o documento (H-6-13); desde 10c quedan vacías los días sin diario escrito ni momento con @. **No hay variable por persona de «estuve con @x»**: `per_` mezcla presencia, pensamiento, sueños y cartas, y su etiqueta lo dice (H-6-2).
5. La **Constelación** es una visualización de frecuencia y recencia, coloreada con la relación actual. La **Red** combina co-menciones (≥ 2 días) y vínculos declarados (con nombres unidos desde 10c), con un dibujo de fuerzas estándar; sus dos fallos de presentación (color y «solo lo que dije») se corrigieron en 10c (H-6-5, H-6-6).
6. `vm_red()` calcula densidad, componentes, **restricción de Burt** (y, desde el esquema 23, la misma **ponderada** por el tipo de vínculo, `restriccion_burt_ponderada`, con la columna `peso` de `vm_red_vinculos.csv`; tus propios lazos con cada persona valen 1) y composición. Las definiciones son estándar, pero los resultados dependen mucho del número de personas incluidas (H-6-8; desde 10e, `vm_red()` deja fuera por omisión a quien se mencionó menos de 3 días) y **diferían de la app** en cuatro puntos concretos (H-6-7). Desde la entrega 10d, `vm_red()` ya no cuenta como línea los pares «no se conocen» ni cuenta como grupo a quien no tiene líneas, y no falla sin pares; la diferencia de personas (45 frente a 400) y de grado (2 días frente a 1) se documenta en el diccionario.
7. Desde 10a, los momentos privados (impulso, recaída, libido) no entran en nada de este capítulo; hasta v84, recaídas y libido entraban en `per_` y en «Tu gente», y los impulsos en todo (H-6-1).
8. En el módulo 6 se identificaron **15 hallazgos** (H-6-1 a H-6-15) y no se cambió código. Después, el módulo 10 resolvió H-6-1 (10a), H-6-2 (documentándolo), H-6-5, H-6-6, H-6-10, H-6-12 y H-6-14 (10c) y H-6-7 (10d), y resolvió en parte H-6-4, H-6-9, H-6-11 y H-6-13 (10c). En la entrega 10e se resolvió H-6-8 (`vm_red(min_dias = 3)`) y en parte H-6-3 (la fecha del cambio se puede elegir; lo anterior a la primera clasificación sigue proyectado), y H-6-15 (diferencias con la IOS original) se da por resuelto con su descripción en la sección 7.5. Ninguno de los 15 queda pendiente: 10 resueltos y 5 en parte (H-6-3, H-6-4, H-6-9, H-6-11 y H-6-13).

---

### Referencias citadas en este capítulo

Ver `referencias.md`. Citas: Aron, Aron y Smollan (1992); Bernard, Killworth, Kronenfeld y Sailer (1984); Burt (2004); Eagle, Pentland y Lazer (2009); Fruchterman y Reingold (1991); Gächter, Starmer y Tufano (2015); Perry, Pescosolido y Borgatti (2018).
