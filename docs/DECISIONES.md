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

## M11. Buscar mientras se escribe, con paginación
La búsqueda espera 350 ms sin teclear antes de llamar al servidor, para no hacer una petición por cada letra. El
botón de buscar del teclado busca al instante. Se piden 20 productos por página y la siguiente se carga sola al llegar
al final de la lista. Sin texto se listan todos los productos.

## M12. Precio de hoy calculado en el celular
La oferta se muestra solo si tiene precio y la fecha de hoy está entre `ofertaDesde` y `ofertaHasta` (una fecha vacía
no limita). En ese caso se ve el precio de oferta y el normal tachado. Los precios por mayor (escalas) se listan
debajo de cada presentación. Los montos se muestran en soles con dos decimales (S/ 1,250.50).

## M13. "Stock por ubicación" reutiliza la búsqueda
El mosaico de stock abre la misma búsqueda, pero en cada producto muestra el total y en cuántos lugares está bajo
(pidiendo `/api/inventario/resumen` con los productos de la página). Al abrir un producto desde ahí, el stock aparece
primero. El stock va en unidad base (und, kg o m), igual que en el backend. Si el stock no carga, el producto y sus
precios se siguen mostrando con un aviso.

## M14. Pantallas probadas con un catálogo de ejemplo
Las pantallas reciben una interfaz (`FuenteCatalogo`) en lugar de llamar directo a la red. En las pruebas se usa un
catálogo de ejemplo con pernos, tuercas, arandelas y alambre, y con eso se generan las capturas sin servidor. La lectura
real de la API se prueba aparte con MockWebServer. La respuesta del resumen de stock se acepta como lista o como
página, para no depender de un detalle del backend.

## M15. Pruebas que esperan de verdad lo que se guarda en otro hilo
DataStore guarda en su propio hilo. La prueba de "si el servidor rechaza el token se cierra la sesión" a veces miraba
antes de que terminara el guardado y fallaba al azar. Ahora espera hasta 5 segundos reales a que la sesión quede vacía.

## M16. Escáner con CameraX y ML Kit, sin internet
Se usa CameraX 1.5.3 para la cámara y ML Kit `barcode-scanning` 17.3.0 para leer los códigos. Es la versión de ML Kit
que trae el modelo dentro de la app: funciona sin Google Play y sin internet, aunque el APK pesa unos MB más. Lee
EAN-13/8, UPC, Code 128/39 y QR. Al leer un código la cámara se pausa, se busca en
`/api/productos/codigo-barras/{codigo}` y se abre el detalle. Si no existe, se avisa y se ofrece "Escanear otra vez".
Hay linterna para lugares oscuros.

## M17. Permiso de cámara y código escrito a mano
El permiso se pide al abrir el escáner y se explica para qué es. Si se niega, la pantalla lo dice y ofrece ir a
Ajustes. Siempre se puede escribir el código a mano (sirve para etiquetas dañadas y para probar en el emulador). La cámara
no es obligatoria en el celular (`required=false`). En las pruebas se reemplaza por una cámara falsa.

## M18. Ajuste de inventario en 4 pasos y con confirmación
La pantalla pide, en orden: tipo (Entrada en verde / Salida en rojo, sin valor por defecto para no equivocarse),
ubicación, productos y motivo (5 a 300 letras, igual que el backend). Antes de enviar revisa todo y explica el primer
problema con palabras simples: cantidad mayor que cero, entera si el producto va por unidades, y en una salida, que no
supere el stock conocido. Luego muestra un resumen para confirmar, porque el movimiento queda en el kardex. Al terminar
se ve el stock nuevo de cada producto. El backend sigue validando todo y sus mensajes se muestran tal cual.

## M19. Ubicación según el rol y productos por búsqueda o escáner
El almacenero ajusta solo su almacén: la app lo muestra fijo y no manda `ubicacionId` (el backend usa el suyo). El
dueño elige la tienda o el almacén; como la app no tiene una ruta de ubicaciones, se sacan del resumen de stock. Los
productos se agregan con la misma búsqueda (modo "Elegir producto") o con el escáner, que devuelven el producto al
ajuste. Si se elige una presentación (Ej: Caja x100), la cantidad va en esa presentación y la app muestra su
equivalente en unidad base.

## M20. Pulido final y versión 1.0.0
Todas las pantallas tienen estados de carga, vacío y error con un botón para reintentar. El modo oscuro se revisó con
capturas: la tarjeta de bienvenida y los bordes de los mosaicos ahora se distinguen sobre el fondo negro. La guía
`docs/GUIA_INSTALAR.md` explica cómo probar en Windows (emulador con `10.0.2.2:8080`, celular por USB, firewall del
puerto 8080) y cómo generar el APK de depuración. La versión pasa a 1.0.0 (versionCode 2).
