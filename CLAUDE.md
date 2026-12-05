# Vestigium Mei — guía para Claude

App personal de Android (Kotlin + Jetpack Compose) para registrar, a lo largo de los años, el rastro de cada día. Todo se guarda en el teléfono (SQLite de documentos JSON) y se exporta a CSV + un script de R. Hay un solo usuario: el autor del repositorio. Todo se escribe en **español**: código, comentarios, textos de la app, commits y documentos.

## Dónde está cada cosa

- El código está repartido en **nueve módulos de Gradle** (desde el 1 dic 2026), todos con los mismos paquetes (`io.github.ruddy2003.vestigium…`), para que el compilador no tenga que tragarse la app entera:
  - `app/src/main/java/…` (`:app`): las pantallas, los datos, los sensores, la ciencia, los avisos y lo que lee el tema elegido (`Estilo`, `CaraTema.kt`, `Tonos`, los seis diseños de Psicodelia, `BibliotecaFrente.kt`, `IdeasHeleno.kt` y el reparto de cada mueble, `Reparto<Mueble>.kt`). Todas las pruebas de los muebles están aquí.
  - `base/` (`:base`): lo que comparten todos: `TemaId`, `Epoca`, `Temas`, `ui/nombres/` (los nombres de cada tema), `data/Fechas.kt`, `data/Texto.kt`, `ui/muebles/Luz.kt` y las letras (`res/font`).
  - `vidas/` (`:vidas`): «Otras vidas» (el paquete `vidas` y `data/OtrasVidas.kt`).
  - `escenas/` (`:escenas`): el dibujo de los cuadros (`ui/escenas/` con `paisaje/`).
  - `muebles/ideario/`, `muebles/biblioteca/`, `muebles/vida/`, `muebles/comun/` y `muebles/logros/` (`:muebles:…`): los muebles de cada tema, un módulo por paquete (`ui/ideario/`, `ui/biblioteca/`, `ui/vida/`, `ui/comun/`, `ui/logros/`).
  - **Quién puede usar a quién:** `:app` usa a todos; nadie usa a `:app`. `:base` y `:vidas` no usan a nadie; `:escenas` usa `:vidas` y `:base`; los muebles usan `:base` y, la biblioteca, las piezas comunes y los logros, además las utilidades de dibujo del Ideario (las piezas comunes, también la biblioteca). Lo que usa otro módulo tiene que ser público; y un `val` de otro módulo no se da por no nulo tras un `!= null` (cópialo antes a una variable local).
- Dentro de `:app` (`app/src/main/java/io/github/ruddy2003/vestigium/`):
  - `data/`: modelo (`Modelo.kt`, con `SCHEMA_V`), almacenamiento (`Repo.kt`, `Db.kt`), fechas y «día lógico» (`Fechas.kt`), exportación (`Exportar.kt`, `Diccionario.kt`), importaciones.
  - `sensores/`: datos pasivos (Health Connect, pantalla, ubicación, percepción…).
  - `ciencia/`: panel diario y estadística (`Estadistica.kt`, `Dinamicas.kt`, `Analisis.kt`), cuestionarios (`Escalas.kt`).
  - `avisos/`: notificaciones y la tarea periódica de 15 minutos (`Trabajo.kt`).
  - `ui/`: pantallas y componentes.
    - `ui/escenas/`: el cuadro de «Otras vidas», un paisaje por tema dibujado con código (`Escena<Tema>.kt`), y su biblioteca compartida (`paisaje/`). El dibujo está en el módulo `escenas/`; `CuadroDelDia`, `CuadroCompleto`, `AmbienteCuadro`, `CuentoReglas`, `GatoCuadro` y `VistaEscena` siguen en `app/…/ui/escenas/`.
    - `ui/biblioteca/`, `ui/ideario/`, `ui/vida/`, `ui/comun/`, `ui/logros/`: los muebles. Casi todo el dibujo está en `muebles/`; en `app/` quedan las entradas que leen la app (`EstanteBiblioteca`, `MuebleIdeas`, `MuebleNotas`…) y **Psicodelia entera** (lee la intensidad). En la biblioteca, cada tema tiene `MuebleEstante<Tema>*.kt` (el estante), `MuebleTapa<Tema>*.kt` (el libro del día) y `MuebleLibreta<Tema>*.kt` (la libreta de momentos); el objeto `Estante<Tema>` vive en `Biblioteca<Época>.kt`.
- `app/src/main/assets/vestigium.R`: funciones de R que viajan con cada exportación.
- `herramientas/`: scripts de Python para generar recursos (íconos, sonidos, arte).
- `herramientas/arnes_muebles/`: el arnés que dibuja los muebles en esta máquina sin Android (`dibujar.sh`, `medir.sh`; ver su `LEEME.md`). Compila todo como un solo módulo: **no ve los errores entre módulos**, que solo salen en Actions.
- `docs/paper/`: el paper metodológico (ver abajo).
- `docs/diseno/ESCENAS.md`: la guía de arte de las escenas (ver abajo). `docs/plan_historia_y_escenas.md`: el plan de sus tandas.
- `docs/diseno/MUEBLES.md`: la receta y el contrato de los muebles (Ideario, biblioteca, libro del día, libreta de momentos).
- `docs/PENDIENTES.md`: lo que queda pendiente, cómo se trabaja y la vara. `docs/diseno/PLAN_MEJORAS.md`: el plan de mejoras de noviembre de 2026 (muebles, modo claro y oscuro, Psicodelia, fondos de pantalla, cuadros); la guía de cada tema nuevo, en `docs/diseno/temas/<tema>.md`, y sus fichas, en `docs/diseno/PLAN_TEMAS.md`.
- `.github/workflows/`: `apk.yml` compila y publica la APK; `capturas.yml` genera capturas de diseño (Paparazzi) en la rama `capturas`.

## Compilar y publicar

- No hay SDK de Android en el entorno de Claude: **la compilación se verifica en GitHub Actions**. Cada push a `main` compila la APK y publica un Release (`versionCode` = número de ejecución). Los errores de compilación quedan en la rama `ci-log`; las capturas, en la rama `capturas`.
- La app tiene nueve módulos de Gradle (arriba); `capturas.yml` corre las pruebas de los tres que las tienen (`:app`, `:vidas`, `:escenas`). **`capturas.yml` puede marcar «success» aunque Gradle falle:** comprueba siempre que las imágenes están en la rama `capturas` y que `fallas.txt` y `errores.txt` están vacíos.
- Los cambios de código van en una **rama aparte**, se compila con `workflow_dispatch` o al mezclar, se revisan las capturas y solo después se pasa a `main`.
- Si un cambio altera lo que se guarda, **sube `SCHEMA_V`** en `data/Modelo.kt` y, si afecta la exportación, actualiza `Diccionario.kt` y `vestigium.R`.
- **No toques la firma** (`app/vestigium.jks` y `signingConfigs` en `app/build.gradle.kts`): con otra llave las versiones nuevas ya no se instalan encima y se perderían datos. Nunca la menciones en documentos.
- No mandes la APK por el chat; di qué versión salió.

## Congelación desde el 1 de enero de 2027

2026 fue el año de prueba. Desde el 1 de enero de 2027, lo que se guarda queda fijo para que los años se puedan comparar entre sí.
- **No cambies qué se registra ni cómo se calcula lo que se guarda** (campos, escalas, umbrales, horarios de los cuestionarios), salvo para corregir un error.
- Toda corrección que cambie lo que se guarda:
  - sube `SCHEMA_V`;
  - pone en `Diccionario.kt` (`DESDE`) la versión desde la que rige cada columna afectada, con qué cambió y su fila del Apéndice D;
  - se anota en `docs/paper/apendiceD_cambios.md`.
- **Lo que sí puede cambiar con libertad:** el diseño, los temas, los textos de la interfaz, el acomodo de las pantallas, los análisis y las funciones de R, porque todo eso se puede rehacer a partir de los datos.
- Si alguien pide algo que rompe la congelación, dilo antes de hacerlo y propón cómo hacerlo sin romper la comparación: un campo nuevo opcional en vez de cambiar uno que ya existe.

## Las escenas de «Otras vidas» (`ui/escenas/`)

- **Antes de dibujar o cambiar una escena, lee entera `docs/diseno/ESCENAS.md`.** Son las decisiones de aspecto que tomó el autor: estilo gouache y diez reglas (luz con dirección y sombras, cielo con vida, paleta corta, agua con profundidad, primer plano grande y con uso, algo que cruce y enmarque, grano, la noche al nivel del día, bordes naturales, lejanía con profundidad).
- **El cuadro de Helénico es el piso, no el techo** (`EscenaHeleno.kt`; su imagen, en `docs/diseno/escenas/referencia_heleno.jpg`): en cada aspecto, el nivel es el del cuadro aprobado que mejor lo hace (`ESCENAS.md`, sección 2 bis). Toda escena nueva se dibuja en el arnés al lado de esos cuadros y no puede verse más pobre en ningún punto. Si no alcanza el tiempo, se entregan menos escenas bien hechas, no más escenas peores.
- Un agente no se queda esperando un trabajo en segundo plano; y una mezcla se compila entera antes de subirla.
- **Las reglas se adaptan al tema, no se quitan:** si el tema no tiene cielo, sol o agua, se cumple el propósito de la regla con lo que sí tiene (la guía dice cómo) y se anota en el informe.
- **No cambies cómo se ve una pieza de `paisaje/` que ya usa una escena aprobada** sin volver a dibujar esas escenas y enseñárselas al autor. Agregar piezas nuevas sí se puede.
- El autor ve cada escena nueva junto a la de Helénico antes de darla por buena.
- **Los muebles de la pestaña Diario** están rehechos en los 39 temas con diseño (5 dic 2026): el Ideario (34 rehechos; los de los cinco temas nuevos nacieron con esa vara), la biblioteca con sus Sueños y la libreta de momentos, de nuevo; el libro del día, con mejoras simples. La receta, el contrato y la vara (el Ideario del mismo tema, puesto al lado) están en `docs/diseno/MUEBLES.md`. Un cambio en un mueble se dibuja en el arnés en claro y en oscuro, se coteja al píxel que los demás temas no cambian y se le enseña al autor; los textos, marcas y emblemas que ya tiene una tapa son del autor y se conservan.

## Privacidad (siempre)

- Nunca subas al repositorio datos reales: exportaciones (`vm_*.csv`, `.sqlite`, `.zip`), respaldos, capturas con datos, nombres de personas, texto del diario, lugares ni cifras personales.
- El seguimiento privado (impulsos, recaídas, libido, medicamentos) se describe solo en su mecánica, nunca con ejemplos personales.
- Archivos temporales de trabajo: fuera del repositorio o en carpetas ignoradas.

## El paper metodológico (`docs/paper/`)

Un documento largo, solo para el autor, que explica qué hace la app, cómo y por qué, con su base científica. Se hace por **módulos**; el plan completo, el reparto de modelos y la tabla de estado están en `docs/paper/PLAN_PAPER_METODOLOGIA.md`. Cuando se pida «haz el módulo N», lee primero ese plan y haz **solo** ese módulo.

Archivos:
- `capNN_<tema>.md`: un capítulo por archivo. `apendiceX_<tema>.md`: apéndices.
- `figuras/figNN_<nombre>.py` + su `.png`: un script por figura, con **datos sintéticos**; ejecútalo, revisa la imagen y guarda el PNG.
- `hallazgos.md`: problemas metodológicos encontrados, en formato H-<módulo>-<n> (Dónde / Qué pasa / Por qué importa / Gravedad / Propuesta). Cada módulo agrega los suyos al final.
- `referencias.md`: APA 7, cada una con DOI o enlace **comprobado en la sesión**; lo no comprobado se marca «[sin verificar]».

Reglas de escritura:
- **Lenguaje muy accesible para alguien no experto, pero sin perder exactitud.** Cada término técnico se explica la primera vez con palabras simples y un ejemplo. Las cifras, umbrales, fórmulas y condiciones del código se dan tal cual, con el nombre de la función de origen. Si simplificar obligaría a decir algo inexacto, se deja el término exacto y se explica al lado. Es mejor algo difícil pero correcto que algo fácil pero equivocado.
- Para cada función: qué hace, cómo exactamente (según el código), razonamiento científico, ejemplo trabajado con números inventados, cuándo falla.
- Marca cada decisión como **[Validado]**, **[Aproximación]** o **[Diseño propio]**. No presentes heurísticas como modelos validados.
- Lo que no puedas comprobar, dilo explícitamente.
- **Los módulos de contenido (1 a 8, 11 a 14) no cambian código**: solo anotan hallazgos. El código se cambia únicamente en el módulo 10, con lo aprobado en `revision_propuestas.md`.
- Al terminar un módulo: marca su fila como «hecho <fecha>» en el plan, haz commit en una rama `paper-modulo-N` y abre un pull request hacia `main`.

### Mantener el paper al día cuando cambia la app

- Si un cambio de código altera algo que `docs/paper/` describe (qué se mide, cómo se calcula, umbrales, ventanas, horarios de avisos, variables del panel o de la exportación, funciones de R), **actualiza esa sección en el mismo PR** y dilo en la descripción del PR. Si el cambio resuelve un hallazgo, márcalo en `hallazgos.md` como «Resuelto en <versión/commit>».
- Si cambia lo que se calcula y la figura lo ilustra, actualiza también su script y su PNG.
- **No hace falta tocar el paper** en cambios que no afectan la metodología: colores, temas, íconos, sonidos, textos de la interfaz, acomodo de pantallas, animaciones, widgets solo visuales, correcciones de errores que no cambian ningún cálculo.
- Si el capítulo que tocaría aún no existe (su módulo está pendiente), no lo escribas: basta con que el módulo correspondiente lea el código vigente cuando se haga.
