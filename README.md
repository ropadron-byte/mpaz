# MPAZ PsicoEvalúa · App Android

Aplicación Android del MVP académico **MPAZ PsicoEvalúa** para la Escuela Escritora
Marcela Paz. Tiene dos perfiles: el **psicólogo PIE**, que crea materiales, asigna
evaluaciones con un código temporal y revisa resultados; y el **estudiante**, que ingresa
con ese código, responde la actividad y la finaliza.

> **Aviso académico:** los datos son 100 % ficticios. La app no emite diagnósticos,
> interpretaciones clínicas ni recomendaciones automáticas. Todo puntaje es un
> *puntaje de prueba*.

---

## Demo en línea

La app consume el backend desplegado en Railway:

| Recurso | URL |
|---|---|
| API | <https://mpazbackend-production.up.railway.app> |
| Swagger UI | <https://mpazbackend-production.up.railway.app/swagger-ui/index.html> |
| OpenAPI JSON | <https://mpazbackend-production.up.railway.app/v3/api-docs> |
| Salud | <https://mpazbackend-production.up.railway.app/actuator/health> |

Credenciales del psicólogo: `psic.demo` / `demo1234`.

El código del estudiante se genera desde **Nueva aplicación** en el panel del psicólogo.
Vence a los 30 minutos y es de un solo uso; por seguridad, el código completo solo se
muestra al crearlo o renovarlo.

Documentación del backend y contrato REST: <https://github.com/ropadron-byte/mpaz_backend>.

---

## Stack

| Pieza | Decisión |
|---|---|
| Lenguaje | Kotlin 2.2 |
| UI | Jetpack Compose + Material 3 |
| Arquitectura | MVVM, `StateFlow`, repositorio único observable |
| Red | Retrofit 2.11 + OkHttp 4.12 + kotlinx.serialization |
| Sesión | DataStore Preferences (token JWT del psicólogo y token temporal del alumno) |
| Navegación | Navigation Compose con rutas separadas por rol |
| Min / target / compile SDK | 24 / 36 / 37.1 |

`BASE_URL` se inyecta con `buildConfigField` en `app/build.gradle.kts` y apunta por
defecto al backend de Railway.

---

## Compilar

Requisitos: **JDK 21** y **Android SDK Platform 37.1** + **Build-Tools 37.0.0**.

1. Indica la ruta del SDK en `local.properties` (archivo local, no se versiona):

   ```properties
   sdk.dir=/ruta/a/Android/Sdk
   ```

   También puedes exportar `ANDROID_HOME`.

2. Compila el APK de depuración:

   ```bash
   ./gradlew assembleDebug
   ```

   El APK queda en `app/build/outputs/apk/debug/app-debug.apk`.

3. Pruebas unitarias:

   ```bash
   ./gradlew testDebugUnitTest
   ```

### Probar contra un backend local

Cambia `BASE_URL` en `app/build.gradle.kts` por la dirección del backend:

```kotlin
buildConfigField("String", "BASE_URL", "\"http://10.0.2.2:8080/\"") // emulador
```

Para un dispositivo físico usa la IP de tu equipo y habilita tráfico HTTP en
`AndroidManifest.xml` solo mientras desarrollas.

---

## Estructura

```
app/src/main/java/com/psicoevalua/mpaz/
├── core/            Utilidades de fecha y normalización de códigos
├── data/
│   ├── RepositorioPsicologo.kt   Interfaz del panel del psicólogo
│   ├── RepositorioEstudiante.kt  Interfaz de la actividad del alumno
│   ├── remote/                   Retrofit, DTOs, mapeo y repositorio remoto
│   └── session/                  Tokens y sesión persistida
├── di/              AppContainer (Retrofit/OkHttp/Json)
├── domain/model/    Modelos de dominio
├── navigation/      Grafos de navegación por rol
└── ui/              Pantallas y ViewModels (psicólogo, estudiante, común)
```

Las lecturas se cachean en `StateFlow` dentro del repositorio y se refrescan tras cada
escritura; las escrituras son `suspend` y llaman directamente a la API.

---

## Flujo de demostración

1. Abre la app y entra como **Psicólogo** con `psic.demo` / `demo1234`.
2. En **Nueva aplicación** elige un instrumento disponible y un estudiante ficticio.
3. La pantalla de **Código** muestra el código (`XXXX-XXXX`) y su vencimiento.
4. Cierra sesión, entra como **Estudiante** e ingresa el código.
5. Lee las instrucciones, responde todas las preguntas y finaliza.
6. Vuelve como psicólogo: en **Monitor** abre la aplicación finalizada para ver
   respuestas y puntaje de prueba, registra una observación y márcala como revisada.

El estudiante nunca recibe puntajes, observaciones, historial ni auditoría. Durante las
instrucciones y las preguntas se bloquean las capturas de pantalla.

Más detalle funcional en [`docs/Funcionalidades_MPAZ_PsicoEvalua.md`](docs/Funcionalidades_MPAZ_PsicoEvalua.md).
