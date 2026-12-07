# RickOS 0.1.1

Prototipo de launcher Android para Retroid Pocket 6. Diseño original inspirado en la navegación horizontal de PS5, negro OLED, interfaz en español. No es una modificación de PS5 ni está afiliado a Sony, Nintendo o Retroid.

## Qué incluye
- Aplicación Kotlin/Jetpack Compose, horizontal e inmersiva.
- Inicio, Juegos, Aplicaciones y Ajustes; tarjetas con selección visible, reloj y acentos dinámicos.
- Juegos individuales de demostración claramente identificados (no son juegos instalados ni incluyen ROMs, BIOS, arte comercial o ejecutables).
- Detección y apertura de actividades Android visibles que declaran LAUNCHER o LEANBACK_LAUNCHER, iconos locales, historial de hasta seis aplicaciones abiertas desde RickOS.
- Navegación por D-pad, A, B, L1/R1, joystick mediante cambio de dirección, y pantalla táctil. La correspondencia física A/B depende de la configuración del dispositivo; falta probarla.
- Candidato a aplicación de inicio (HOME). No cambia el launcher automáticamente. Ajustes permite abrir configuración de Android y elegir o restaurar el launcher.
- Sin permisos generales de almacenamiento, Internet, accesibilidad, root ni administrador. La importación de portadas usa el selector de archivos de Android y guarda una copia JPEG privada.
- Cajas físicas diferenciadas: Switch (plástico translúcido, distintivo rojo), PS2 (DVD azul, cabecera negra), PSP (UMD estrecho), DS (lomo claro), 3DS (estuche blanco y franja derecha).
- Pulsa Y o toca «Y · Portada» en una tarjeta de demostración para importar una imagen frontal JPG/PNG. La imagen sustituye al arte provisional; las proporciones y el marco se conservan. Si la imagen ya tiene el distintivo de plataforma no se duplica.

## Compilar en Windows con Android Studio
1. Descomprime el ZIP en una carpeta normal, por ejemplo `C:\Proyectos\RickOS-0.1.1`.
2. Instala Android Studio desde https://developer.android.com/studio . En SDK Manager instala Android SDK Platform 35 y Android SDK Build-Tools 35.0.0. Acepta las licencias.
3. Abre la carpeta raíz (contiene `settings.gradle.kts`) con File > Open. El JDK de Gradle debe ser 17 o un JDK compatible con Gradle 8.9. La configuración fija AGP 8.7.3, Kotlin 2.0.21 y Compose BOM 2024.12.01; no hace falta aceptar una actualización automática de estos componentes.
4. Esta entrega no contiene el binario `gradle-wrapper.jar` ni una instalación local de Gradle. Si Android Studio no puede sincronizar directamente, descarga Gradle 8.9 desde https://gradle.org/releases/ y extrae la distribución binaria. En Settings > Build, Execution, Deployment > Build Tools > Gradle elige la distribución local si aparece esa opción. Alternativamente, con JDK 17 y el SDK configurados, ejecuta desde la raíz en PowerShell, sustituyendo la ruta por la real:
   ```powershell
   & 'C:\gradle-8.9\bin\gradle.bat' wrapper --gradle-version 8.9
   .\gradlew.bat testDebugUnitTest assembleDebug
   ```
   Android Studio normalmente crea `local.properties` con `sdk.dir`; fuera del IDE, define `ANDROID_HOME` con la ruta de tu SDK si es necesario. Se requiere Internet para la primera descarga de dependencias.
5. Tras sincronizar, puedes usar Build > Generate App Bundles or APKs > Generate APKs (el nombre del menú varía por versión), o ejecutar `assembleDebug` como arriba.
6. Si la compilación termina correctamente, el archivo estará en `app/build/outputs/apk/debug/app-debug.apk`.

## Alternativa: compilar con GitHub Actions
El proyecto incluye `.github/workflows/build.yml`. Crea un repositorio propio, preferiblemente privado, y sube todo el contenido de esta carpeta raíz, incluida la carpeta oculta `.github`. En la pestaña Actions, ejecuta **Compilar RickOS debug** (Run workflow; el archivo debe estar en la rama por defecto). El flujo instala Java 17, SDK 35 y Gradle 8.9, ejecuta pruebas y compila. Si termina correctamente, descarga el artefacto `RickOS-0.1.1-debug` y extrae el APK. Puede requerir habilitar Actions. Este flujo no se ha ejecutado en esta entrega. No se incluyen claves de firma privadas; el APK es de depuración. El runner crea una clave temporal; sucesivos builds podrían requerir desinstalar la versión anterior. Para futuras actualizaciones conserva la misma clave de firma o desinstala la versión anterior (se perderán sus datos locales).

## Instalar y probar
- Copia el APK a la Retroid, ábrelo con el explorador de archivos y permite temporalmente la instalación de esa fuente si Android lo solicita. Revoca el permiso al terminar. No necesitas root.
- Abre RickOS como una aplicación normal primero. Prueba las cuatro pestañas, selecciona una tarjeta y abre una aplicación instalada. Comprueba que el botón Home y el regreso a Ajustes funcionan.
- Si todo funciona, en RickOS ve a Ajustes > Launcher principal, o desde Ajustes de Android > Aplicaciones > Aplicaciones predeterminadas > Aplicación de inicio. Elige RickOS. Las rutas pueden variar por firmware.
- Para regresar a Retroid Launcher u otro, usa la misma opción y elige el anterior. También puedes abrir los ajustes desde la cortina de Android (desliza desde arriba; en modo inmersivo puede requerir dos gestos). No desinstales el launcher original.
- Si la aplicación no aparece como candidato HOME o el firmware intercepta un botón, anótalo para la siguiente versión.

## Controles
| Control | Acción |
|---|---|
| D-pad / stick izquierdo | Mover selección, pestañas o zona de acción |
| A / Enter / D-pad central | Confirmar / abrir |
| Y | Importar portada del juego de demostración seleccionado |
| B / Atrás / Escape | Regresar a Inicio o selección |
| L1 / R1 | Cambiar sección |
| Toque | Elegir tarjeta, segundo toque para abrir; botón de acción también abre |
| Home del sistema | Volver al launcher seleccionado por Android |

## Estructura
- `MainActivity.kt`: ciclo de vida, teclas, joystick, ejecución de actividades e historial.
- `RickOSScreen.kt`: interfaz Compose y sistema visual.
- `GameCaseCard.kt`: composición de caja, selección, perspectiva y brillo.
- `PlatformCaseStyle.kt`: proporciones, colores y distintivos por plataforma.
- `Library.kt`: modelo de entradas, detección de apps y datos de demostración.
- `Navigation.kt`: máquina de estados sin dependencias Android.
- `NavigationTest.kt`: pruebas unitarias de navegación.
- `AndroidManifest.xml`: visibilidad de aplicaciones y categoría HOME.
- `.github/workflows/build.yml`: compilación opcional en CI.
- `Vista-previa-RickOS.html`: simulación visual local, no ejecuta apps reales.

## Estado de verificación
Se ejecutaron 19 comprobaciones de navegación y tabla de estilos con Kotlin/JVM. El JavaScript de la vista previa pasó la comprobación sintáctica de Node. Esto no equivale a compilar Android. Se validaron los XML y la integridad del ZIP. No se ha ejecutado la compilación Android/Compose, el flujo GitHub Actions, ni una prueba física en Retroid; en el entorno de preparación no había SDK, Gradle ni acceso a repositorios. Por lo tanto es código fuente de prototipo, no un APK certificado ni una versión de producción.

## Siguiente versión 0.2
Integrar una carpeta seleccionada por el usuario (Storage Access Framework), descubrir las entradas exportadas por Peanuts Native, revisar el contrato de lanzamiento de la versión instalada y comprobar que cada juego se abre y retorna al launcher. Mantener separado el modelo de juegos compilados del de aplicaciones Android. Hasta entonces las tarjetas de juegos son ejemplos, y Peanuts Native se puede abrir como app desde Aplicaciones si está instalado y visible.
