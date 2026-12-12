# Cancha 72 para Android · 1.0

Proyecto Android nativo en Java 17. Abre la carpeta Cancha72 que contiene settings.gradle en Android Studio compatible con AGP 8.13.2. Configura JDK 17, Android SDK 36 y acceso a internet para la primera sincronización. Gradle Wrapper 8.13 incluido. Ejecuta Run en Android 8.0 o posterior.

## Compilar desde Windows

En PowerShell dentro de la carpeta del proyecto, con JAVA_HOME y ANDROID_HOME configurados, ejecuta

    .\gradlew.bat testDebugUnitTest assembleDebug bundleRelease

En macOS o Linux usa ./gradlew en lugar de .\gradlew.bat. Los resultados se guardan en app/build/outputs/apk/debug y app/build/outputs/bundle/release. El bundle de release queda sin firma por defecto.

## Distribución

1. Antes del primer lanzamiento confirma que pe.cancha72.futbol esté disponible y sea el identificador que quieres mantener. Si lo cambias en app/build.gradle, regenera el AAB. Incrementa versionCode en cada actualización.
2. En Android Studio usa Build > Generate Signed Bundle / APK > Android App Bundle. Selecciona app y una clave de carga propia. Para crearla usa Create new. Conserva el almacén y las contraseñas bajo respaldo privado. Elige release. No uses la firma del APK de prueba para producción.
3. Si prefieres firmar el AAB adjunto sin modificarlo, usa el JDK con tu almacén de carga existente y reemplaza los nombres de ejemplo. Se solicitará la contraseña de forma interactiva.

       jarsigner -keystore carga.jks -signedjar Cancha72-release.aab Cancha72-sin-firma.aab mi_alias
       jarsigner -verify -verbose -certs Cancha72-release.aab

4. Prueba el AAB firmado en una pista de pruebas de Play Console. Si el teléfono tiene el APK de prueba, desinstálalo antes de instalar una versión con otra firma. Se borrarán los datos locales.
5. Antes del lanzamiento confirma el acceso permitido para distribución y uso comercial de la fuente deportiva. El servicio de ESPN puede cambiar o restringirse. Revisa las políticas vigentes, los requisitos de pruebas y el nivel de API de tu cuenta. Completa la ficha con capturas reales, recursos de tienda, contacto de soporte, clasificación, seguridad de datos y política de privacidad publicada. Esta entrega no contiene pagos, anuncios, cuentas ni suscripciones.

## Código y funcionamiento

En app/src/main/java/pe/cancha72/futbol están MainActivity.java (pantallas y simulación), Data.java (HTTPS, calendario por fecha, historial y caché), Model.java (Poisson) y Daily.java (tarea periódica). El manifiesto y el icono están en app/src/main. Las pruebas JUnit están en app/src/test.

Consulta directa a site.api.espn.com sin claves ni dependencia del sitio web privado. La agenda utiliza cuatro fechas de la fuente para cubrir tres días completos en Lima. El calendario por equipo se deduplica por evento. Se usan como máximo ocho resultados disponibles dentro de 90 días y al menos tres por equipo. La temporada disponible y errores parciales pueden reducir la muestra. Las probabilidades son experimentales, sin validación de precisión.

Android intenta renovar la última liga seleccionada cada 24 horas con conexión, sujeto a batería y restricciones del sistema. No hay una hora exacta. Al abrir o cambiar de liga se consulta de nuevo. El botón Actualizar permite solicitar datos manualmente. Si hay un error, revisa la fecha del último dato guardado. Los datos locales por liga se reemplazan al actualizar. ESPN recibe la IP de conexión y las rutas consultadas. Revisa el tratamiento de datos del proveedor antes de publicar.

## Verificación

Compilación directa con SDK 36, AAPT2, D8 y Java. APK verificado con apksigner y AAB validado con bundletool. Cuatro pruebas JUnit superadas. Se probó el cálculo con respuestas de ESPN para Arsenal y AFC Bournemouth. La descarga de Gradle desde la JVM del entorno no se completó. Falta probar la sincronización de Android Studio y la ejecución en dispositivo. Comprueba todas las ligas, respuesta sin conexión, permisos de red, rotación, tamaños de letra, cambio de fecha y tareas en segundo plano.

Documentación oficial
- https://developer.android.com/build/releases/agp-8-13-0-release-notes
- https://developer.android.com/studio/publish/app-signing
- https://play.google.com/console/
