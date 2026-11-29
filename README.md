# Ivera Móvil

App Android de **Ivera**, el sistema de gestión de **Bonifaz & Cia – Pernos y afines** (tiendas ROMEL y
TODOPERNOS y el almacén central).

Usa el **mismo backend** que la web ([ferreteria-backend](https://github.com/juniorcueva-star/ferreteria-backend)):
el mismo inicio de sesión, los mismos roles y la misma base de datos.

```
App móvil (Kotlin) ──HTTPS + JSON──► API REST (Spring Boot) ──SQL──► PostgreSQL
```

## Tecnologías

| Parte | Tecnología |
|---|---|
| Lenguaje | Kotlin |
| Pantallas | Jetpack Compose + Material 3 (colores de la marca) |
| Navegación | Navigation Compose |
| Conexión con la API | Retrofit + OkHttp + kotlinx.serialization |
| Datos en el celular | DataStore (dirección del servidor y sesión) |
| Pruebas | JUnit, MockWebServer y Robolectric (con capturas de pantalla) |

Android 8.0 o superior (minSdk 26).

## Cómo abrirla

1. Instala **Android Studio** (versión actual).
2. *File → Open* y elige esta carpeta. Android Studio descarga lo que falte.
3. Conecta tu celular Android por USB (con *Depuración USB* activada) y presiona **Run ▶**.
4. Enciende el backend en tu laptop y, en la app, escribe la dirección de la laptop (por ejemplo `192.168.1.10:8080`).
   El celular y la laptop deben estar en la **misma red Wi-Fi**.

## Pruebas

```bash
./gradlew testDebugUnitTest            # pruebas
./gradlew testDebugUnitTest -Pcapturas # además guarda las capturas de pantalla en docs/capturas
./gradlew lintDebug                    # análisis de Android
./gradlew assembleDebug                # genera el APK en app/build/outputs/apk/debug
```

## Estructura

```
app/src/main/java/com/ferreteria/movil/
├── datos/        conexión con la API, errores y preferencias guardadas
├── ui/tema/      colores y letras de la marca
├── ui/comun/     botones, avisos y logo reutilizables
└── ui/<pantalla> cada pantalla con su ViewModel
```

Las decisiones de diseño están en [docs/DECISIONES.md](docs/DECISIONES.md).
