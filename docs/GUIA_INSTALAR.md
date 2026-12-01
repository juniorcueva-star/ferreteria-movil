# Guía para instalar y probar Ivera Móvil (Windows)

Esta guía explica, paso a paso, cómo abrir la app en Android Studio, probarla en el emulador o en un celular real
y generar el APK. Todo se hace en una laptop con **Windows 10 u 11**.

> **Idea general:** el backend (Spring Boot) corre en tu laptop. El celular se conecta a la laptop por la red Wi-Fi,
> usando la IP de la laptop y el puerto **8080**.

---

## 1. Instalar Android Studio

1. Entra a <https://developer.android.com/studio> y descarga **Android Studio** (versión estable).
2. Abre el instalador y deja todo marcado (incluye **Android Virtual Device**). Presiona *Next* hasta terminar.
3. La primera vez que lo abras, elige **Standard** en el asistente. Descargará el Android SDK (unos 3 GB). Espera a que
   termine.

No necesitas instalar Java aparte: Android Studio ya trae el suyo.

## 2. Descargar y abrir el proyecto

1. Descarga el código de la rama `catalogo-busqueda`:
   - Con Git: `git clone -b catalogo-busqueda https://github.com/juniorcueva-star/ferreteria-movil.git`
   - O en GitHub: botón **Code → Download ZIP** (estando en la rama `catalogo-busqueda`) y descomprime.
2. En Android Studio: **File → Open** y elige la carpeta `ferreteria-movil`.
3. Espera a que termine **Gradle Sync** (barra de abajo). La primera vez descarga las librerías y puede tardar
   unos minutos. Si pregunta *Trust project*, elige **Trust**.

## 3. Arrancar el backend en la laptop

1. Abre la carpeta del backend (`ferreteria-backend`) y sigue su README para la base de datos (PostgreSQL).
2. Arráncalo desde una terminal (*PowerShell*) dentro de esa carpeta:
   - Si la carpeta tiene `mvnw.cmd`: `.\mvnw.cmd spring-boot:run`
   - Si la carpeta tiene `gradlew.bat`: `.\gradlew.bat bootRun`
3. Comprueba que responde: abre en el navegador `http://localhost:8080/api/auth/me`.
   Debe salir un error **401** en formato JSON. Eso está bien: significa que el servidor está encendido.

## 4. Saber la IP de la laptop

1. Abre **PowerShell** o **Símbolo del sistema**.
2. Escribe `ipconfig` y presiona Enter.
3. Busca el adaptador **Wi-Fi** (no el de VirtualBox, WSL ni *vEthernet*) y anota la **Dirección IPv4**.
   Ejemplo: `192.168.1.10`.

La IP puede cambiar si te conectas a otra red o reinicias el router. Si la app deja de conectar, revísala otra vez.

## 5. Permitir el puerto 8080 en el Firewall de Windows

Sin este paso, el celular **no** podrá entrar a la laptop (en el navegador de la laptop sí funcionará, y eso confunde).

**Opción rápida:** abre **PowerShell como administrador** (clic derecho → *Ejecutar como administrador*) y escribe:

```powershell
New-NetFirewallRule -DisplayName "Ivera backend 8080" -Direction Inbound -Protocol TCP -LocalPort 8080 -Action Allow -Profile Private
```

**Opción con ventanas:**

1. Menú Inicio → busca **Firewall de Windows Defender con seguridad avanzada**.
2. **Reglas de entrada → Nueva regla…**
3. Tipo **Puerto** → **TCP**, puertos locales específicos: `8080`.
4. **Permitir la conexión** → marca **Privado** → nombre: `Ivera backend 8080` → Finalizar.

Además, tu red Wi-Fi debe estar como **red privada**: *Configuración → Red e Internet → Wi-Fi → (tu red) → Tipo de perfil
de red: Privado*.

## 6. Probar en el emulador

1. En Android Studio: **Tools → Device Manager → Create Virtual Device** → elige un teléfono (por ejemplo *Pixel 8*) →
   una imagen de sistema con **API 34 o 35** → Finish.
2. Arriba, elige el emulador y presiona **Run ▶** (o `Shift + F10`).
3. En la app, en la pantalla **Conectar con el servidor**, escribe: `10.0.2.2:8080`.
   (`10.0.2.2` es la forma en que el emulador llama a la laptop donde corre.)
4. Inicia sesión con un usuario del sistema web.

El emulador no tiene cámara real. Para probar el escáner usa **"¿No se lee? Escríbelo"** y escribe un código de barras
que exista en el sistema.

## 7. Probar en un celular real (por cable USB)

1. En el celular: **Ajustes → Acerca del teléfono** → toca **7 veces** *Número de compilación* hasta que diga
   "Ya eres desarrollador". (En Xiaomi es *Versión de MIUI/HyperOS*; en Samsung está en *Información de software*.)
2. Vuelve a **Ajustes → Sistema → Opciones de desarrollador** y activa **Depuración USB**.
3. Conecta el celular a la laptop con un cable de datos. En el celular acepta **¿Permitir depuración USB?** (marca
   "Permitir siempre desde esta computadora").
4. En Android Studio, arriba, elige tu celular y presiona **Run ▶**.
5. El celular y la laptop deben estar en la **misma red Wi-Fi**. En la app escribe la IP de la laptop del paso 4,
   por ejemplo `192.168.1.10:8080`.

Si el celular no aparece en Android Studio: prueba otro cable (algunos solo cargan) y, en Windows, instala el driver
USB del fabricante (Samsung, Xiaomi, Motorola…).

## 8. Generar el APK para instalarlo sin cable

**Desde Android Studio:** **Build → Build App Bundle(s) / APK(s) → Build APK(s)**. Al terminar aparece un aviso con
**locate**: abre la carpeta del APK.

**Desde PowerShell** (en la carpeta del proyecto):

```powershell
.\gradlew.bat assembleDebug
```

El archivo queda en `app\build\outputs\apk\debug\app-debug.apk`.

Para instalarlo:

1. Pásalo al celular (WhatsApp *a ti mismo*, Google Drive o cable).
2. Ábrelo en el celular. Android pedirá permitir **Instalar apps desconocidas** para esa aplicación (Archivos,
   WhatsApp o Drive): actívalo y vuelve.
3. Toca **Instalar**. Si Play Protect avisa, elige **Instalar de todas formas** (es normal en apps de prueba que no
   vienen de la Play Store).

Es un APK **de depuración**, ideal para probar y presentar. Para publicarlo en la Play Store haría falta firmarlo con una
llave propia (*Build → Generate Signed App Bundle / APK*).

## 9. Si algo falla

| Mensaje en la app | Qué revisar |
|---|---|
| "No se pudo conectar con el servidor…" | Backend encendido, misma Wi-Fi, IP correcta (paso 4), firewall (paso 5). |
| "El servidor tardó demasiado en responder" | La Wi-Fi está lenta o la laptop está suspendida. |
| "Usuario o contraseña incorrectos" | Usa el mismo usuario de la web. |
| "Tu sesión terminó" | La sesión dura un turno (8 horas): vuelve a entrar. |
| "Se necesita la cámara" | Ajustes → Apps → Ivera → Permisos → Cámara → Permitir. |
| No aparece "Ajustar inventario" | Solo lo ven el Dueño y el Almacenero. |

Para revisar que el celular llega a la laptop: abre en el **navegador del celular** `http://IP-DE-LA-LAPTOP:8080/api/auth/me`.
Si sale el error 401 en JSON, la red está bien y el problema está en la app. Si no carga, revisa los pasos 4 y 5.

## 10. Pruebas automáticas

En PowerShell, dentro del proyecto:

```powershell
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug
```

Corre las pruebas (no necesitan emulador), el análisis de Android y arma el APK. Con
`.\gradlew.bat testDebugUnitTest -Pcapturas` también se regeneran las capturas de `docs/capturas`.
