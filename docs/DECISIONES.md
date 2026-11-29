# Decisiones de la app móvil

## M1. App nativa en Kotlin con Jetpack Compose
Es el lenguaje oficial de Android y la forma actual de hacer pantallas. Lo presentamos así en la arquitectura del
proyecto. La app no tiene base de datos propia: todo lo lee y guarda en el backend, igual que la web.

## M2. El mismo backend, sin cambios
Todo lo que necesita la app ya existe en la API: inicio de sesión (`/api/auth/login`), búsqueda de productos y por
código de barras, stock por ubicación (`/api/inventario/resumen`) y ajustes de inventario. Los permisos por rol los
sigue validando el backend.

## M3. La dirección del servidor se configura en la app
En la tienda el backend corre en una laptop de la red local, cuya IP cambia según el router. La primera pantalla
pide la dirección, la prueba y la guarda. Si se escribe solo la IP, se asume `http` y el puerto 8080.
Para reconocer que es nuestro servidor se llama a `/api/auth/me` sin token: el backend responde 401 con su formato de
error (`codigo`, `mensaje`).

## M4. HTTP permitido en la red local
Android bloquea HTTP sin cifrar por defecto. Se permite porque en la red local la laptop no tiene certificado; en la
nube el servidor usará HTTPS con Cloudflare.

## M5. Sin librerías de inyección de dependencias
La app es chica: las piezas compartidas se crean una vez en `IveraApp` y los ViewModel las reciben por constructor
(así también se prueban fácil).

## M6. Versiones estables probadas
Se usan versiones estables con algunos meses en el mercado (AGP 8.13, Kotlin 2.2, Compose BOM 2025.12) en lugar de
las recién publicadas, para evitar sorpresas al abrir el proyecto en Android Studio.

## M7. Capturas de pantalla automáticas
Las pruebas con Robolectric dibujan cada pantalla sin emulador y, con `-Pcapturas`, la guardan en `docs/capturas`.
Sirven para revisar el diseño y para la presentación.

## M8. Los datos del celular no se respaldan
La dirección del servidor y la sesión no se copian a la nube ni a otro celular (`allowBackup=false` y reglas de
extracción de datos).

## M9. Sesión de un turno y navegación según lo guardado
El token del backend dura 8 horas (un turno). Se guarda en el celular con su hora de vencimiento; al vencer, o si el
servidor lo rechaza (401), se borra y la app vuelve sola al inicio de sesión. La pantalla que se muestra sale de lo
guardado: sin servidor → configurarlo; sin sesión → iniciar sesión; con sesión → inicio. Cambiar de servidor cierra la
sesión, porque el token de un servidor no sirve en otro.

## M10. El inicio muestra solo lo que permite el rol
El vendedor no ve "Ajustar inventario" (la API tampoco se lo permite). Las acciones que todavía no están construidas
aparecen como "Próximamente".
