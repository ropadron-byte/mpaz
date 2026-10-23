# MPAZ PsicoEvalúa — Funcionalidades de la aplicación móvil

**Asignatura:** DSY1105 · Desarrollo de Aplicaciones Móviles
**Organización:** Escuela Escritora Marcela Paz (San Bernardo)
**Plataforma:** Android (Kotlin + Jetpack Compose)
**Tipo de entrega:** MVP académico con datos 100 % ficticios

---

## 1. ¿Qué es la aplicación?

MPAZ PsicoEvalúa es una herramienta de apoyo para que el **psicólogo PIE** aplique cuestionarios y pruebas **de forma supervisada dentro de la escuela**, y organice las respuestas en un solo lugar.

La aplicación **no diagnostica, no emite conclusiones clínicas ni recomendaciones automáticas**. Todo puntaje que muestra es un *puntaje de prueba* y la interpretación es responsabilidad exclusiva del psicólogo.

### Qué problema resuelve

| Problema del caso | Cómo lo aborda la app |
|---|---|
| Aplicar, ordenar y revisar instrumentos a mano toma mucho tiempo | El psicólogo crea la aplicación, entrega un código y las respuestas quedan registradas solas |
| Información dispersa en documentos separados | Instrumentos, aplicaciones, estados, respuestas y puntajes en un solo lugar |
| Riesgo de que personas no autorizadas vean datos sensibles | Solo el perfil psicólogo accede a respuestas y resultados |
| Falta de trazabilidad | Registro de auditoría con fecha, hora, usuario y acción |
| Cálculo manual de puntajes | Cálculo automático cuando el instrumento lo permite |

---

## 2. Perfiles de usuario

La app tiene **dos perfiles**, que se eligen en la pantalla de bienvenida.

### 2.1 Psicólogo PIE

Es el único perfil con cuenta (usuario y contraseña). Puede:

1. Consultar el catálogo de instrumentos.
2. Crear una aplicación para un estudiante ficticio.
3. Generar y renovar un código temporal de acceso.
4. Supervisar el avance de cada aplicación.
5. Revisar las respuestas y el puntaje de prueba cuando el estudiante termina.
6. Registrar observaciones profesionales ficticias.
7. Marcar una aplicación como revisada.
8. Consultar el historial y buscar en él.
9. Consultar el registro de auditoría.

### 2.2 Estudiante

No tiene cuenta ni sesión guardada. Entra con un código temporal que le entrega el psicólogo. Solo puede:

1. Escribir el código.
2. Leer las instrucciones del instrumento asignado.
3. Responder las preguntas.
4. Finalizar y recibir una confirmación de envío.

El estudiante **nunca ve** puntajes, resultados, aplicaciones anteriores ni otros instrumentos.

---

## 3. Mapa de pantallas

La app tiene **17 pantallas** (más una de verificación al arrancar).

| N.º | Pantalla | Perfil |
|---|---|---|
| 01b | Verificación de sesión | Común (arranque) |
| 01 | Bienvenida | Común |
| 02 | Acceso profesional (login) | Psicólogo |
| 03 | Inicio | Psicólogo |
| 04 | Catálogo de instrumentos | Psicólogo |
| 05 | Detalle de instrumento | Psicólogo |
| 06 | Nueva aplicación | Psicólogo |
| 07 | Código de acceso | Psicólogo |
| 08 | Monitor de aplicaciones | Psicólogo |
| 09 | Revisión (respuestas y puntaje) | Psicólogo |
| 10 | Observación | Psicólogo |
| 11 | Historial | Psicólogo |
| 12 | Auditoría | Psicólogo |
| 13 | Ingreso con código | Estudiante |
| 14 | Código inválido, vencido o usado (estado de error de la 13) | Estudiante |
| 15 | Instrucciones | Estudiante |
| 16 | Preguntas | Estudiante |
| 17 | Finalización | Estudiante |

### Flujo general

```
Arranque → Verificación de sesión
              ├─ sesión válida ──────────► Inicio (psicólogo)
              └─ sin sesión ─────────────► Bienvenida
                                              ├─ Soy psicólogo ──► Login ──► Inicio
                                              └─ Soy estudiante ─► Ingreso con código
                                                                     ► Instrucciones
                                                                     ► Preguntas
                                                                     ► Finalización ──► Bienvenida
```

---

## 4. Funcionalidades comunes

### 4.1 Verificación de sesión (pantalla 01b)
Al abrir la app se muestra "Verificando sesión…" mientras se revisa si hay una sesión guardada.

- La sesión es válida si **existe, es de un psicólogo, no pasaron más de 8 horas** y el usuario sigue registrado en la base local.
- Si es válida, se restaura y se va directo a **Inicio** (sin volver a escribir la contraseña).
- Si no, se limpia cualquier sesión caducada o inconsistente y se va a **Bienvenida**.

### 4.2 Bienvenida (pantalla 01)
Muestra el nombre de la app, el aviso "Herramienta de apoyo supervisada. No emite diagnósticos." y dos botones: **Soy psicólogo PIE** y **Soy estudiante (tengo código)**. Incluye la nota "Demo con datos ficticios".

---

## 5. Funcionalidades del perfil psicólogo

### 5.1 Acceso profesional (pantalla 02)

- Campos de **usuario** y **contraseña** (la contraseña se oculta).
- Casilla **"Mantener sesión iniciada"**: si se marca, la sesión se guarda por 8 horas; si no, no queda guardada.
- Validaciones: avisa si falta usuario o contraseña, y muestra cuántos **intentos restantes** quedan tras una falla.
- **Bloqueo temporal:** tras **3 intentos fallidos** el acceso se bloquea **30 segundos**, con cuenta regresiva en pantalla. El bloqueo no se reinicia al salir y volver a entrar a la pantalla.
- La contraseña **nunca se guarda en texto plano**: se almacena un hash BCrypt.
- Cuenta de prueba: `psic.demo` / `demo1234`.
- Cada inicio de sesión manual queda en la auditoría.

### 5.2 Inicio (pantalla 03)

- Saludo con el nombre del psicólogo.
- Tres contadores que se actualizan en vivo: **Pendientes**, **En desarrollo** y **Finalizadas**. Al tocarlos se abre el monitor.
- Accesos a: Nueva aplicación, Catálogo de instrumentos, Monitor de aplicaciones, Historial y Auditoría.
- **Cerrar sesión:** borra la sesión guardada y vuelve a Bienvenida, dejando la pila de navegación vacía. Los datos de la sesión de uso se conservan mientras la app siga abierta. Queda registrado en la auditoría.

### 5.3 Catálogo de instrumentos (pantalla 04)

Lista todos los instrumentos con su **nombre, tipo, nivel de edad** y una etiqueta de **estado**:

| Estado | Significado |
|---|---|
| Disponible | Se puede aplicar |
| Pendiente de autorización | Falta autorización institucional o licencia |
| No disponible | No se puede usar por ahora |

Al tocar un instrumento se abre su detalle.

### 5.4 Detalle de instrumento (pantalla 05)

Muestra:

- Estado, tipo, nivel, tiempo estimado, cantidad de ítems y escala de respuesta.
- La **regla de puntuación** (si existe) o el aviso de que no se puede calcular puntaje por falta de autorización o licencia.
- Las **instrucciones** y la lista completa de **ítems**.
- El botón **"Aplicar este instrumento"**, habilitado **solo si el instrumento está Disponible**; si no, explica por qué.

Cada consulta de detalle queda en la auditoría.

### 5.5 Nueva aplicación (pantalla 06)

- Dos selectores desplegables: **Instrumento** y **Estudiante (ficticio)**.
- Solo ofrece instrumentos **disponibles**. Si se llega desde el detalle, el instrumento viene preseleccionado.
- Los estudiantes se identifican únicamente con un **ID ficticio y su curso** (ej. `EST-001 · 5.º B`). Nunca hay nombres ni RUT.
- **"Crear y generar código"** crea la aplicación en estado *Pendiente* y abre la pantalla del código. Queda registrada la creación y la generación del código.

### 5.6 Código de acceso (pantalla 07)

- Muestra el instrumento, el estudiante y el **código temporal en formato `XXXX-XXXX`**.
- El código se genera con un generador aleatorio seguro y **no usa caracteres ambiguos** (sin 0/O ni 1/I), para evitar errores al escribirlo.
- Indica el **estado** de la aplicación y hasta qué hora vence: **30 minutos de vigencia y un solo uso**.
- Detecta por sí sola cuando el código vence mientras la pantalla está abierta (se revisa cada 5 segundos).
- Botones:
  - **Copiar código** (muestra "Código copiado").
  - **Generar nuevo código**, que reemplaza a "Copiar" cuando el código venció. Solo funciona si la aplicación sigue pendiente y sin usar.
  - **Ir al monitor.**
- En la auditoría solo se guardan los **primeros 4 caracteres** del código, no el código completo.

### 5.7 Monitor de aplicaciones (pantalla 08)

- Una tarjeta por aplicación con estudiante, instrumento y estado.
- **Filtros:** Todas · Pendientes · En desarrollo · Finalizadas · Revisadas.
- Comportamiento según el estado:

| Estado | Qué muestra | Al tocar |
|---|---|---|
| Pendiente | "Esperando al estudiante" | Abre el código |
| En desarrollo | Barra de progreso y "X de N respuestas" | No hace nada (aún no hay qué revisar) |
| Finalizada / Revisada | "Toca para revisar las respuestas" | Abre la revisión |

La lista se actualiza en tiempo real mientras el estudiante responde.

### 5.8 Revisión (pantalla 09)

Es la pantalla con la información sensible, y por eso tiene protecciones especiales:

- **Bloquea las capturas de pantalla** mientras está abierta.
- Al abrirla se registra en la auditoría que se **consultaron las respuestas**.

Contenido:

- Instrumento, **estado** y hora de **inicio y fin** de la aplicación.
- Cada pregunta con la **respuesta elegida** (o "Sin respuesta").
- **Puntaje de prueba** (ej. `31 / 48`) acompañado siempre del aviso obligatorio: *"Puntaje de prueba, no es interpretación profesional. Esta aplicación no emite diagnósticos ni recomendaciones clínicas."*
- Si el instrumento no permite calcular puntaje, lo indica en lugar de mostrar un número.
- Las **observaciones** ya registradas, con fecha, hora y usuario.
- **"Marcar como revisada":** disponible solo cuando la aplicación está *Finalizada*. Pasa a *Revisada* y queda en la auditoría.
- **"Registrar observación".**

Si la aplicación aún está pendiente o en desarrollo, avisa que todavía no hay respuestas para revisar.

### 5.9 Observación (pantalla 10)

- Campo de texto de hasta **500 caracteres** con contador.
- El botón **Guardar** se habilita solo si hay texto.
- Cada observación se guarda con **fecha, hora y usuario responsable**.
- Solo se puede registrar en aplicaciones *Finalizadas* o *Revisadas*.
- Recuerda que debe usarse **solo información ficticia**.

### 5.10 Historial (pantalla 11)

- Lista las aplicaciones de la sesión de uso actual, **de la más reciente a la más antigua**.
- **Buscador** por ID de estudiante, curso, nombre del instrumento o fecha (ej. `EST-001` o `23-10-2026`).
- Cada fila muestra estudiante, instrumento, fecha y estado. Las finalizadas y revisadas se pueden abrir para revisarlas.
- Mensajes claros cuando no hay aplicaciones o la búsqueda no encuentra resultados.

### 5.11 Auditoría (pantalla 12)

Registro de **fecha y hora · usuario · acción**, con lo más reciente primero. Registra:

- Inicio y cierre de sesión.
- Consulta del detalle de un instrumento.
- Creación de una aplicación y generación o renovación de código.
- Consulta de respuestas.
- Marcar una aplicación como revisada.
- Guardar una observación.

Este registro vive en memoria y **se reinicia al cerrar la app**.

---

## 6. Funcionalidades del perfil estudiante

### 6.1 Ingreso con código (pantallas 13 y 14)

- Un solo campo grande para el código. Mientras escribe, la app **pasa a mayúsculas, acepta solo letras y números, limita a 8 caracteres y agrega el guion** automáticamente.
- Si el campo está vacío, pide escribir el código.
- Si el código no sirve, muestra un mensaje claro y el botón **"Intentar de nuevo"**:

| Situación | Mensaje |
|---|---|
| Código que no existe | "Este código no es válido. Pide uno nuevo a tu psicólogo." |
| Pasaron más de 30 minutos | "Este código ya venció. Pide uno nuevo a tu psicólogo." |
| Ya se usó | "Este código ya se usó. Pide uno nuevo a tu psicólogo." |

El ingreso solo entrega el identificador de la aplicación: nunca datos de resultados.

### 6.2 Instrucciones (pantalla 15)

Muestra el nombre del instrumento, sus instrucciones, el **tiempo aproximado** y la **cantidad de preguntas**. Al tocar **"Comenzar"**:

- La aplicación pasa a *En desarrollo* y se registra la hora de inicio.
- El código queda **usado** (no sirve para volver a entrar).
- La pantalla de instrucciones se quita de la pila, para no poder "comenzar" dos veces.

### 6.3 Preguntas (pantalla 16)

- **Una pregunta por pantalla**, con título "Pregunta n de N" y una **barra de progreso**.
- Alternativas de respuesta grandes y fáciles de tocar (en los instrumentos actuales: *Nunca, A veces, Casi siempre, Siempre*).
- **Cada respuesta se guarda en el momento** en que se elige.
- **Siguiente** solo se habilita cuando la pregunta actual tiene respuesta.
- **Anterior** permite volver y cambiar una respuesta. El botón "Atrás" del sistema también retrocede una pregunta, así el estudiante no sale a medias por accidente.
- En la última pregunta aparece **Finalizar**, habilitado solo cuando **todas** están respondidas.
- Nunca se muestran puntajes ni resultados.

### 6.4 Finalización (pantalla 17)

- Confirma: *"Tus respuestas fueron enviadas. Tu psicólogo las revisará. Aquí no se muestran resultados."*
- La aplicación pasa a *Finalizada* y se registra la hora de fin.
- **Salir** vuelve a Bienvenida con la pila de navegación vacía, de modo que el estudiante **no puede regresar** a sus respuestas.

---

## 7. Cálculo de puntajes

El cálculo es una función independiente de la interfaz (`PuntajeCalculator`):

1. Cada opción de respuesta suma puntos según su posición. En los instrumentos de demostración: `[1, 2, 3, 4]` (Nunca = 1 … Siempre = 4).
2. El **puntaje obtenido** es la suma de los puntos de todas las respuestas. Una pregunta sin responder suma 0.
3. El **puntaje máximo** es el mayor valor posible por ítem multiplicado por la cantidad de preguntas.
4. Si el instrumento **no permite puntaje** (falta autorización o licencia, o no tiene regla), el resultado es "sin puntaje" y la app lo indica.

Ejemplo: *Hábitos de estudio (ficticio)* tiene 12 ítems, así que su máximo es 12 × 4 = **48**.

---

## 8. Estados

### Estado de una aplicación

```
Pendiente ──(estudiante toca "Comenzar")──► En desarrollo
En desarrollo ──(estudiante toca "Finalizar")──► Finalizada
Finalizada ──(psicólogo marca revisada)──► Revisada
```

### Estado de un instrumento
**Disponible** · **Pendiente de autorización** · **No disponible**. Solo los disponibles se pueden aplicar.

---

## 9. Seguridad y confidencialidad

| Medida | Qué hace |
|---|---|
| Separación de perfiles | El estudiante usa una interfaz de datos mínima: **no existe ninguna función** que le permita leer respuestas, puntajes, observaciones o auditoría |
| Rutas protegidas | Las pantallas del psicólogo exigen una sesión abierta; sin ella, la app vuelve al login |
| Contraseñas | Se guardan solo como hash BCrypt, nunca en texto plano |
| Sesión mínima | Solo se guarda el ID de usuario, el rol y la fecha de inicio; caduca a las 8 horas |
| Bloqueo por intentos | 3 intentos fallidos bloquean el login por 30 segundos |
| Códigos temporales | 30 minutos de vigencia, un solo uso, sin caracteres ambiguos |
| Sin capturas | La pantalla de Revisión bloquea las capturas de pantalla |
| Trazabilidad | Cada consulta o modificación del psicólogo queda con fecha, hora y usuario |
| Sin sensores | No usa cámara, GPS, micrófono ni datos biométricos |
| Sin diagnósticos | Todo puntaje lleva el aviso de que no es una interpretación profesional |

---

## 10. Datos de demostración

Todo es **ficticio**; no hay datos reales de estudiantes ni instrumentos protegidos.

**Instrumentos**

| Instrumento | Tipo | Estado | Ítems |
|---|---|---|---|
| Hábitos de estudio (ficticio) | Cuestionario educativo, 5.º a 8.º básico, 10 min | Disponible | 12 |
| Escala simulada A | Escala psicométrica simulada, 3.º a 6.º básico, 6 min | Disponible | 8 |
| Prueba estandarizada X | Estructura simulada, sin contenido protegido | Pendiente de autorización | — |
| Escala simulada B | Escala simulada | No disponible | — |

**Estudiantes:** EST-001 (5.º B), EST-002 (7.º A), EST-003 (6.º A), EST-004 (8.º B).

**Aplicaciones de ejemplo** que se cargan al abrir la app, una en cada estado: EST-001 *en desarrollo* (8 respuestas), EST-002 *finalizada*, EST-003 *revisada* (con una observación) y EST-004 *pendiente*.

---

## 11. Dónde se guarda la información

| Dato | Dónde | ¿Se conserva al cerrar la app? |
|---|---|---|
| Cuenta del psicólogo (usuario y hash de contraseña) | Base de datos local (Room) | Sí |
| Sesión guardada ("mantener sesión") | DataStore | Sí, hasta 8 horas |
| Instrumentos, aplicaciones, respuestas, puntajes, observaciones y auditoría | Memoria | **No**: se reinician con los datos de demostración |

---

## 12. Alcance y límites del MVP

- Se usa **solo con datos ficticios**; no se aplican pruebas a estudiantes reales.
- No hay conexión con bases de datos reales, registros PIE ni plataformas institucionales.
- No se incluyen pruebas psicométricas protegidas: se demuestran con estructuras e ítems simulados.
- Cualquier uso real futuro requeriría revisión institucional previa que defina autorización, finalidad, acceso, seguridad, retención y eliminación de datos.

### Límites de la versión actual

- Los datos de aplicaciones no persisten entre ejecuciones (por diseño del MVP).
- Si un estudiante sale a medias, su código ya quedó usado y no sirve para reingresar; el psicólogo tendría que crear una nueva aplicación.
- Hay una sola cuenta de psicólogo (la de demostración) y no existe registro de nuevos usuarios.
- Los instrumentos disponibles usan una misma escala de cuatro niveles.

---

## 13. Apariencia

La interfaz sigue un sistema visual propio, pensado para uso escolar con distintos rangos de edad:

- **Colores:** azul tinta como color de marca, con modo claro y oscuro. El amarillo "marcador" resalta solo lo que no se debe pasar por alto (estados pendientes y el aviso de puntaje).
- **Sin colores de "correcto o incorrecto":** la respuesta elegida se marca con el color de marca, nunca en verde o rojo.
- **Tipografías:** Bricolage Grotesque para títulos y Figtree para el texto.
- **Botones grandes** (56 dp de alto) y tarjetas con bordes redondeados, para facilitar el uso en teléfonos y tabletas.
- **En tabletas** el contenido se centra y se limita en ancho para mantener la lectura cómoda.

---

## 14. Tecnologías

Kotlin · Jetpack Compose con Material 3 · Navigation Compose · ViewModel con StateFlow · Room (cuenta del psicólogo) · DataStore (sesión) · BCrypt (contraseñas).
