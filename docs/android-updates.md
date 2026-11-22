# Actualizaciones de FinFlow Android

La app consulta en segundo plano el manifiesto de la última versión estable de
[GitHub Releases](https://github.com/LuisJose713/finflow_android/releases).
Al abrirla o volver a ella, busca novedades con un intervalo mínimo de 15 minutos;
también comprueba cada 15 minutos mientras permanece abierta.
Android también comprueba novedades en segundo plano mediante WorkManager cada
6 horas (la hora exacta depende de batería, conectividad y restricciones de Android).
Con permiso de notificaciones, envía un solo aviso por versión. En Android 13 o
posterior solicita ese permiso al primer inicio. Se puede activar desde los ajustes
de notificaciones de Android si se rechazó. El aviso abre FinFlow; la descarga y
la instalación siempre se inician con la acción del usuario.
También se puede consultar en **Menú → Actualizaciones → Buscar actualizaciones**.
Una versión mayor muestra sus cambios y **Descargar actualización** descarga la APK dentro de FinFlow y muestra el progreso.
Se comprueban el tamaño, SHA-256 (si está publicado), aplicación, versión y firma
antes de ofrecer **Instalar actualización**. Android solicita el permiso para
instalar desde FinFlow la primera vez y confirma cada instalación. No se modifica
la sesión. La descarga continúa al cambiar de pantalla mientras el proceso de la
app siga abierto; si Android lo cierra, se puede reintentar desde Actualizaciones.

## Primera instalación del APK (sin FinFlow instalado)

La primera instalación la controla Android, no FinFlow. Ninguna aplicación
puede pedir permisos antes de estar instalada.

1. Descarga únicamente la APK oficial desde el enlace de una release de
   [FinFlow Android](https://github.com/LuisJose713/finflow_android/releases).
2. Ábrela en el teléfono desde el navegador o la aplicación Archivos.
3. Si Android muestra un bloqueo por origen desconocido, pulsa **Ajustes** y
   activa **Permitir desde esta fuente** para **ese navegador o Archivos**
   (no para FinFlow, que todavía no está instalado). Regresa y pulsa **Instalar**.
4. Si Play Protect detecta una amenaza o el dispositivo está administrado,
   no desactives sus protecciones para forzar la instalación. Comprueba antes
   la procedencia, firma y legitimidad de la APK.

En Android 8 y posterior el permiso es individual para cada fuente; en
Android 7 / 7.1 la opción puede aparecer como **Orígenes desconocidos**.
No hace falta desinstalar una versión anterior para actualizarla. La nueva APK
debe conservar el mismo identificador de paquete y la misma firma.

## Publicar una versión compilada en Android Studio

1. Incrementar `versionCode` y actualizar `versionName` en `app/build.gradle.kts`.
2. Generar la APK con la misma clave de firma y el mismo tipo de compilación que
   la versión instalada. Conservar esa clave entre versiones; una firma diferente
   no permite actualizar una instalación existente.
3. Crear un borrador de release desde `main`, con etiqueta `v` + `versionName`
   (por ejemplo `v1.2.3-finflow`). Escribir las novedades en su descripción.
4. Adjuntar **una sola APK firmada**, con el nombre `app-release.apk`, y publicar
   la release como estable y la más reciente. Ese nombre permite que funcione
   el [enlace de descarga compartido](https://finflow-opal-five.vercel.app/descargar-android).
5. El workflow **Publish Android update notice (existing APK)** comprueba la
   firma y el identificador, lee la versión real de la APK y publica
   `finflow-update.json` con tamaño y SHA-256. No compila ni genera APKs.
6. Esperar a que termine en verde y comprobar desde una instalación anterior
   con **Buscar actualizaciones**. Si se adjuntó la APK después de publicar,
   ejecutar ese workflow manualmente indicando la etiqueta de la release.

Subir código a `main` no produce una actualización descargable. El aviso se
activa al publicar una APK válida y su manifiesto. No se ofrecen versiones iguales
o anteriores, releases de prueba, descargas externas ni enlaces sin APK.
Sin conexión la app sigue funcionando; la consulta manual permite reintentar.

La instalación que todavía no incluye este mecanismo debe actualizarse
manualmente una primera vez. A partir de ella podrá avisar de versiones futuras.

