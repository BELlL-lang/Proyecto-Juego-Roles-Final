# Bitácora de Vibe Coding - Proyecto PAO 2026 I EV

**Nombre del Estudiante:** Daniel Gavilanes, Livinton Peralta, Braddyck Tubay
**Fecha de Inicio:** 2026-08-28
**Herramientas de IA Utilizadas:** Gemini, GitHub Copilot, Claude Sonnet 4.6
**Repositorio GitHub:** https://github.com/BELIL-lang/Proyecto-Juego-Roles-Final

---

## 1. Estrategia General
Mi enfoque para desarrollar el proyecto consistió en construir primero el modelo de objetos puro en Java para validar la cohesión y el polimorfismo de las habilidades de combate, y posteriormente diseñar la interfaz en Android Studio desacoplando la lógica de la vista. Planifiqué utilizar la IA como consultor técnico para orientarme sobre buenas prácticas de arquitectura móvil, optimización de algoritmos de turno cíclico y resolución de excepciones en tiempo de ejecución.

---

## 2. Registro de Interacciones (Iteraciones)

### Iteración 1: Estructuración de la jerarquía POO y polimorfismo
* **Objetivo:** Confirmar el diseño de herencia para la clase abstracta `Personaje` y la implementación de las estrategias individuales en las subclases `Guerrero`, `Mago` y `Mistico`, además de la gestión en `Equipo`.
* **Herramienta:** Gemini

**Prompt Utilizado:**
> "Estoy diseñando una jerarquía en Java donde tengo la clase abstracta Personaje y las derivadas Guerrero, Mago y Mistico. En mi diseño, el Guerrero duplica ataque, el Mago cura a un compañero el 25% de su vida actual y el Místico debe pedir un número entre 1 y 6 para activar daño adicional. ¿Cómo me sugieres estructurar el método abstracto usarEstrategia() para que no dependa de la consola y pueda conectarse limpiamente a una interfaz gráfica en Android?"

**Resultado y Análisis Crítico:**
* **¿El código funcionó a la primera?** Parcialmente.
* **Errores o Alucinaciones detectadas:** La propuesta inicial incluía el paso directo de un objeto `Scanner` y salidas por consola con `System.out.println()`, lo cual acoplaría la lógica impidiendo su uso en Android.
* **Modificaciones manuales realizadas:** Rediseñé la firma del método para retornar mensajes de estado y delegué la captura de datos del Místico mediante un cuadro de diálogo gráfico (`AlertDialog`) en la Activity sin romper el encapsulamiento de la clase de dominio.

---

### Iteración 2: Validación de datos en MainActivity con Spinners
* **Objetivo:** Implementar la captura de configuración de equipos y asegurar la regla de negocio de composición exacta (2 Guerreros, 1 Mago, 1 Místico).
* **Herramienta:** Gemini

**Prompt Utilizado:**
> "Tengo una pantalla de configuración con 4 Spinners y 4 EditTexts por equipo. Ya tengo la interfaz lista, pero quiero optimizar el método de validación para asegurar que el usuario haya seleccionado exactamente 2 Guerreros, 1 Mago y 1 Místico antes de instanciar el objeto Equipo y pasar a la siguiente pantalla. ¿Cuál es la forma más limpia de hacer esta verificación por tipos de instancia?"

**Resultado y Análisis Crítico:**
* **¿El código funcionó a la primera?** Sí.
* **Errores o Alucinaciones detectadas:** La lógica sugerida asumía que los campos de texto siempre tendrían contenido y arrojaba cadenas vacías como nombres de personajes si el usuario no ingresaba texto.
* **Modificaciones manuales realizadas:** Agregué una comprobación con operador ternario para que, en caso de que el `EditText` quede vacío, se asigne automáticamente un nombre descriptivo por defecto (por ejemplo: `Guerrero 1`).

---

### Iteración 3: Manejo del Scroll dinámico en el registro de combate
* **Objetivo:** Lograr que el `ScrollView` que contiene el log de eventos se desplace automáticamente hacia abajo en cada ataque o acción realizada.
* **Herramienta:** Gemini

**Prompt Utilizado:**
> "En mi CombateActivity tengo un ScrollView con un TextView donde voy concatenando las acciones de cada turno. Cuando el texto supera la pantalla, no se ve el último movimiento a menos que haga scroll manual. ¿Cómo fuerzo al ScrollView a posicionarse automáticamente al final cada vez que agrego una línea?"

**Resultado y Análisis Crítico:**
* **¿El código funcionó a la primera?** Parcialmente.
* **Errores o Alucinaciones detectadas:** Sugirió llamar a `fullScroll(View.FOCUS_DOWN)` de forma directa e inmediata, lo cual no funcionaba porque el layout aún no había recalculado las nuevas dimensiones en el hilo principal.
* **Modificaciones manuales realizadas:** Envolví la llamada dentro del método `post()` del ScrollView (`svLog.post(() -> svLog.fullScroll(ScrollView.FOCUS_DOWN))`) para asegurar que el desplazamiento ocurra justo después de procesar el renderizado.

---

### Iteración 4: Validación estricta en tiempo de ejecución para el Místico
* **Objetivo:** Restringir el diálogo del Místico para que no permita enviar datos vacíos ni números fuera del rango del dado (1 al 6), impidiendo el cierre accidental de la ventana.
* **Herramienta:** Gemini

**Prompt Utilizado:**
> "Modifiqué el diálogo del Místico en Android para pedir un número del 1 al 6, pero cuando presiono el botón 'Aceptar' con el campo vacío o con un número mayor a 6, el AlertDialog se cierra de todas formas. ¿Cómo intercepto el evento del botón positivo para validar el rango y evitar que se cierre la ventana si el valor es incorrecto?"

**Resultado y Análisis Crítico:**
* **¿El código funcionó a la primera?** Sí.
* **Errores o Alucinaciones detectadas:** La primera sugerencia planteaba crear una Activity emergente completa, lo cual resultaba innecesario para un cuadro de diálogo simple.
* **Modificaciones manuales realizadas:** Implementé la captura del botón del diálogo pasando `null` en el `setPositiveButton` y asignando un `OnClickListener` manual posterior al `.show()`, logrando que la ventana permanezca abierta hasta que se ingrese un entero válido entre 1 y 6.

---

### Iteración 5: Refactor de la estrategia del Místico para desacoplar lógica de la Activity
* **Objetivo:** Revisar si la lógica del dado y el bono de daño del Místico estaba bien ubicada, ya que todo el cálculo vivía dentro de `CombateActivity` y la clase `Mistico` casi no hacía nada por sí sola.
* **Herramienta:** Claude Sonnet 4.6

**Prompt Utilizado:**
> "Te paso mi clase Mistico y mi CombateActivity. Noto que toda la lógica del dado (1-6), la comparación con lo que ingresa el usuario y el cálculo del bono de daño están en la Activity, y la clase Mistico casi no hace nada. ¿Esto está mal en términos de arquitectura POO? ¿Cómo lo reestructuro para que la clase de dominio resuelva su propia estrategia, use alguna interfaz y de paso incorpore algo de concurrencia como pide la rúbrica?"

**Resultado y Análisis Crítico:**
* **¿El código funcionó a la primera?** Parcialmente.
* **Errores o Alucinaciones detectadas:** La primera propuesta de la IA seguía dejando el cálculo del dado mezclado con el manejo del `AlertDialog`. Además detecté un bug propio que la IA señaló al revisar el código: el método `resetearDanoAcumulado()` de la clase `Equipo` estaba definido pero nunca se llamaba, por lo que el daño acumulado del equipo crecía sin control durante todo el combate en lugar de reiniciarse tras cada uso del Místico.
* **Modificaciones manuales realizadas:** Creé la interfaz `EstrategiaInteractiva` con el método `procesarPrediccion(int numeroElegido, int danoAcumuladoEquipo)`, moví ahí toda la lógica del dado y el bono de daño (ahora vive dentro de `Mistico.java`), dejé que `CombateActivity` solo capture el dato del diálogo y delegue el cálculo a la clase de dominio, agregué un `ExecutorService` con `Handler` para procesar la predicción fuera del hilo principal, y agregué la llamada faltante a `resetearDanoAcumulado()` después de cada uso del Místico para corregir el bug del acumulador.

---

### Iteración 6: Visualización de estadísticas de ataque y defensa en el panel de combate
* **Objetivo:** Verificar si el panel de personajes en `CombateActivity` cumplía con todo lo pedido en el diseño de interfaz, ya que solo mostraba nombre y vida, pero no las estadísticas de ataque y defensa.
* **Herramienta:** Claude Sonnet 4.6

**Prompt Utilizado:**
> "Te paso mi CombateActivity. Actualmente el panel de cada personaje solo muestra nombre y vida en el TextView, pero según el enunciado del proyecto también debería mostrarse el ataque y la defensa de cada personaje en pantalla. ¿Cómo agrego esa información sin tener que rediseñar todo el layout XML?"

**Resultado y Análisis Crítico:**
* **¿El código funcionó a la primera?** Sí.
* **Errores o Alucinaciones detectadas:** Ninguna; la sugerencia reutilizó directamente los `TextView` ya existentes (`tvNomA1`...`tvNomB4`) en lugar de proponer nuevos elementos de layout, lo cual evitó cambios innecesarios en el XML.
* **Modificaciones manuales realizadas:** Amplié la construcción del texto en `actualizarInterfaz()` para concatenar `getAtaqueTemporal()` y `getDefensa()` de cada personaje junto al nombre y la vida, verificando en el emulador que los valores se actualizaran correctamente en cada turno.

---

### Iteración 7: Corrección de reglas de negocio en el flujo de combate
* **Objetivo:** Auditar la lógica de turnos y estrategias contra el enunciado original, luego de comparar el comportamiento actual de la app con lo especificado en el documento del proyecto.
* **Herramienta:** Claude Sonnet 4.6

**Prompt Utilizado:**
> "Revisando mi CombateActivity contra el enunciado, encontré 3 posibles fallas de lógica: (1) se puede pulsar 'Atacar' sin haber usado antes 'Estrategia', cuando el enunciado dice que la estrategia se activa antes de cada ataque; (2) el daño que el propio Místico inflige se está sumando a su propio acumulado de bono, cuando debería sumar solo el daño de sus compañeros; (3) el Mago puede seleccionarse a sí mismo como objetivo de curación, cuando el requisito dice que debe curar a 'un compañero de equipo'. ¿Confirmas si son errores reales y cómo los corrijo sin romper el resto del flujo?"

**Resultado y Análisis Crítico:**
* **¿El código funcionó a la primera?** Parcialmente.
* **Errores o Alucinaciones detectadas:** Confirmé que los 3 puntos eran errores reales de lógica de negocio, no alucinaciones de la IA. La primera propuesta para bloquear el botón "Atacar" solo deshabilitaba el botón visualmente pero no impedía la ejecución del método si se forzaba el evento, por lo que pedí reforzar también la validación dentro del propio método `ejecutarAtaque()`.
* **Modificaciones manuales realizadas:** Agregué `if (!estrategiaUsada) return;` al inicio de `ejecutarAtaque()` como validación de respaldo; envolví la acumulación de daño con `if (!(atacante instanceof Mistico)) { atacanteEq.acumularDano(dano); }` para excluir el daño propio del Místico; y en `Mago.java` agregué la condición `p != this` al filtrar la lista de aliados vivos, para que nunca pueda seleccionarse a sí mismo como objetivo de curación.

---

### Iteración 8: Migración del panel de personajes a GridView con adaptador
* **Objetivo:** El enunciado del proyecto especifica que el panel de equipos debe mostrarse mediante un control `GridView`, pero mi implementación usaba `LinearLayout` con vistas individuales fijas (`pbA1`...`pbB4`). Quería alinear la interfaz al control gráfico solicitado.
* **Herramienta:** Claude Sonnet 4.6

**Prompt Utilizado:**
> "Mi activity_combate.xml usa LinearLayout con 4 TextView y 4 ProgressBar fijos por equipo, pero el enunciado pide explícitamente un GridView para el panel de personajes. ¿Cómo migro esto a un GridView real con su adaptador, mostrando nombre, vida, ataque y defensa de cada personaje, sin romper la lógica que ya tengo en CombateActivity?"

**Resultado y Análisis Crítico:**
* **¿El código funcionó a la primera?** Sí, con ajustes menores de nombres de variables para que coincidieran con mis IDs existentes en el XML.
* **Errores o Alucinaciones detectadas:** Ninguna alucinación grave; sí tuve que revisar que el `ViewHolder` dentro del adaptador reutilizara correctamente las vistas recicladas del `GridView` para no perder rendimiento ni duplicar información al hacer scroll.
* **Modificaciones manuales realizadas:** Creé el layout `item_personaje_combate.xml` para representar una celda del grid, creé la clase `PersonajeAdapter` (extiende `BaseAdapter`) que conecta la lista de `Personaje` de cada `Equipo` con el `GridView`, reemplacé los 8 `TextView`/`ProgressBar` individuales del XML por dos elementos `GridView` (`gvEquipoA`, `gvEquipoB`), y simplifiqué `actualizarInterfaz()` para que solo llame a `adapterA.notifyDataSetChanged()` y `adapterB.notifyDataSetChanged()` en lugar de actualizar cada vista manualmente.

---

### Iteración 9: Confirmación de equipos por separado y rotación cíclica del objetivo de ataque
* **Objetivo:** Auditar la pantalla de selección de equipos y el sistema de targeting contra el enunciado original. El diseño de interfaz especifica un botón "Confirmar Equipo" independiente por cada equipo (A y B), pero mi implementación usaba un único botón "Comenzar Combate" que validaba ambos equipos a la vez. Además, el defensor de cada ataque siempre se elegía como "el primer personaje vivo desde el índice 0" del equipo rival, en vez de rotar entre los objetivos disponibles.
* **Herramienta:** Claude Sonnet 4.6

**Prompt Utilizado:**
> "Revisa mi MainActivity.java y Equipo.java contra el enunciado del proyecto. El diseño de la pantalla de selección pide un botón 'Confirmar Equipo' por cada equipo, pero yo tengo un solo botón que arma ambos equipos a la vez. También noto que mis ataques siempre le pegan al primer personaje vivo del equipo rival en vez de rotar el objetivo. ¿Qué estrategia me recomiendas para separar la confirmación por equipo sin romper la validación de composición, y cómo llevo un índice de rotación de objetivos en la clase Equipo sin acoplarlo a la Activity?"

**Resultado y Análisis Crítico:**
* **¿El código funcionó a la primera?** Sí, siguiendo las pautas sugeridas.
* **Errores o Alucinaciones detectadas:** Ninguna alucinación; ambos puntos eran desviaciones reales respecto al enunciado que detecté por revisión manual antes de consultar a la IA.
* **Modificaciones manuales realizadas:** Siguiendo la orientación recibida, agregué los botones `btnConfirmarA` y `btnConfirmarB` en `activity_main.xml`, y reestructuré `MainActivity.java` para que cada equipo se valide y confirme por separado (deshabilitando sus Spinners/EditTexts tras confirmarse), dejando `btnComenzar` deshabilitado hasta que ambos equipos estén confirmados. En `Equipo.java` agregué el método `siguienteDefensor()`, manteniendo un índice interno (`indiceDefensorActual`) que recorre cíclicamente a los personajes vivos del equipo; actualicé `ejecutarAtaque()` en `CombateActivity.java` para usar `siguienteDefensor()` en lugar de `obtenerSiguienteVivo(0)`.

---

## 3. Resolución de Errores (Debugging)

### Incidencia 1: Error de serialización en el traspaso de datos entre Activities
* **Error obtenido (Logcat/Consola):**
  java.lang.RuntimeException: Parcelable encountered ClassNotFoundException reading a Serializable object
* **Causa raíz:** Las subclases Guerrero, Mago, Mistico y los atributos internos de Equipo no implementaban formalmente la interfaz java.io.Serializable, lo que causaba un fallo de deserialización al intentar recuperar los extras del Intent en CombateActivity.
* **Solución aplicada:** Implementé implements Serializable en la clase base Personaje, extendiéndose automáticamente a todas sus clases derivadas y a la clase contenedora Equipo.

---

### Incidencia 2: Discrepancias de identificadores en activity_combate.xml
* **Error obtenido (Android Studio Build):**
  Cannot resolve symbol 'R.id.pbA1' / 'R.id.tvLogCombate'
* **Causa raíz:** Inconsistencia entre los identificadores declarados en el código Java y las etiquetas asignadas en los archivos de layout XML tras la reestructuración visual.
* **Solución aplicada:** Estandaricé los IDs del archivo activity_combate.xml (pbA1 a pbA4, pbB1 a pbB4, svLog, tvLogCombate, btnEstrategia, btnAtacar), ejecuté una limpieza de proyecto con ./gradlew clean y recompilé con éxito (BUILD SUCCESSFUL). *(Nota: estos ProgressBar individuales correspondían al panel de personajes previo a la migración a GridView descrita en la Iteración 8; tras esa migración, la vida de cada personaje se representa con `pbItemVida` dentro de `item_personaje_combate.xml`, reutilizado por el adaptador para ambos equipos.)*