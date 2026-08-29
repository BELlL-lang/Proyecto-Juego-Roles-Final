# Bitácora de Vibe Coding - Proyecto PAO 2026 I EV

**Nombre del Estudiante:** Daniel gavilanes, Livinton Peralta, Braddyck Tubay
**Fecha de Inicio:** 2026-08-28
**Herramientas de IA Utilizadas:** Gemini, GitHub Copilot

---

## 1. Estrategia General
Mi enfoque para desarrollar el proyecto consistió en construir primero el modelo de objetos puro en Java para validar la cohesión y el polimorfismo de las habilidades de combate, y posteriormente diseñar la interfaz en Android Studio desacoplando la lógica de la vista. Planifiqué utilizar la IA como consultor técnico para orientarme sobre buenas prácticas de arquitectura móvil, optimización de algoritmos de turno cíclico y resolución de excepciones en tiempo de ejecución.

---

## 2. Registro de Interacciones (Iteraciones)

### Iteración 1: Estructuración de la jerarquía POO y polimorfismo
* **Objetivo:** Confirmar el diseño de herencia para la clase abstracta `Personaje` y la implementación de las estrategias individuales en las subclases `Guerrero`, `Mago` y `Mistico`.
* **Herramienta:** Gemini

**Prompt Utilizado:**
> "Estoy diseñando una jerarquía en Java donde tengo la clase abstracta Personaje y las derivadas Guerrero, Mago y Mistico. En mi diseño, el Guerrero duplica ataque, el Mago cura a un compañero el 25% de su vida actual y el Místico debe pedir un número entre 1 y 6 para activar daño adicional. ¿Cómo me sugieres estructurar el método abstracto usarEstrategia() para que no dependa de la consola y pueda conectarse limpiamente a una interfaz gráfica más adelante?"

**Resultado y Análisis Crítico:**
* **¿El código funcionó a la primera?** Parcialmente.
* **Errores o Alucinaciones detectadas:** La propuesta inicial incluía el paso directo de un objeto `Scanner` dentro del método del Místico, lo cual acoplaría la lógica a la consola impidiendo su uso en Android.
* **Modificaciones manuales realizadas:** Rediseñé la firma del método para recibir un callback/listener, permitiendo que la interacción gráfica (`AlertDialog`) se delegue por completo a la Activity sin romper el encapsulamiento de la clase de dominio.

---

### Iteración 2: Validación de datos en MainActivity con Spinners
* **Objetivo:** Implementar la captura de configuración de equipos y asegurar la regla de negocio de composición (2 Guerreros, 1 Mago, 1 Místico).
* **Herramienta:** Gemini

**Prompt Utilizado:**
> "Tengo una pantalla de configuración con 4 Spinners y 4 EditTexts por equipo. Ya tengo la interfaz lista, pero quiero optimizar el método de validación para asegurar que el usuario haya seleccionado exactamente 2 Guerreros, 1 Mago y 1 Místico antes de instanciar el objeto Equipo y pasar a la siguiente pantalla. ¿Cuál es la forma más limpia de hacer esta verificación por tipos de instancia?"

**Resultado y Análisis Crítico:**
* **¿El código funcionó a la primera?** Sí.
* **Errores o Alucinaciones detectadas:** La lógica sugerida asumía que los campos de texto siempre tendrían contenido y arrojaba strings vacíos como nombres de personajes.
* **Modificaciones manuales realizadas:** Agregué una comprobación con operador ternario para que, en caso de que el `EditText` quede vacío, se asigne automáticamente un nombre descriptivo por defecto (por ejemplo: `Guerrero 1`).

---

### Iteración 3: Manejo del Scroll dinámico en el registro de combate
* **Objetivo:** Lograr que el `ScrollView` que contiene el log de eventos se desplace automáticamente hacia abajo en cada ataque realizado.
* **Herramienta:** Gemini

**Prompt Utilizado:**
> "En mi CombateActivity tengo un ScrollView con un TextView donde voy concatenando las acciones de cada turno. Cuando el texto supera la pantalla, no se ve el último movimiento a menos que haga scroll manual. ¿Cómo fuerzo al ScrollView a posicionarse automáticamente al final cada vez que agrego una línea?"

**Resultado y Análisis Crítico:**
* **¿El código funcionó a la primera?** Parcialmente.
* **Errores o Alucinaciones detectadas:** Sugirió llamar a `fullScroll(View.FOCUS_DOWN)` de forma directa e inmediata, lo cual no funcionaba porque el layout aún no había recalculado las nuevas dimensiones en el hilo principal.
* **Modificaciones manuales realizadas:** Envolví la llamada dentro del método `post()` del ScrollView (`svLog.post(() -> svLog.fullScroll(ScrollView.FOCUS_DOWN))`) para asegurar que el desplazamiento ocurra justo después de procesar el renderizado.

---

## 3. Resolución de Errores (Debugging)

* **Error obtenido (Logcat/Consola):**
  ```text
  java.lang.RuntimeException: Parcelable encountered ClassNotFoundException reading a Serializable object