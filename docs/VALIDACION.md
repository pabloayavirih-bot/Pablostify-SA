# Validación de PabloStify

## Auditoría integral — 7 de diciembre de 2026

Se ejecutaron juntos `:shared:testAndroidHostTest :androidApp:testDebugUnitTest :androidApp:connectedDebugAndroidTest :androidApp:assembleDebug`: **11 pruebas shared, 6 JVM Android y 13 instrumentadas; 0 fallos**. Las instrumentadas cubrieron UI, Room, importación, historial, audio de las 11 pistas, cola, playlists, Firebase Authentication y Firestore, catálogo Firestore y Remote Config. `scripts/verify-resources.ps1` confirmó 110 recursos completos en `values-en` y `values-es`. Tras las pruebas se reinstaló `androidApp-debug.apk` y se abrió `org.ucb.pablostify/.MainActivity` en `emulator-5554`.


## Función 4: cola de reproducción — 6 de diciembre de 2026

`QueuePlaybackTest.queueEditsReachTheRealPlayer` pasó en PabloStify_Demo (Android 15 API 35). Verificó insertar a continuación, avanzar a esa canción, añadir al final, reordenar sin cambiar la canción activa, quitar una entrada, abrir la pantalla de cola y seleccionar otra canción con reproducción activa. Se ejecutó contra Media3 y el servicio real. Esta prueba utiliza orden normal; no valida la interacción con aleatorio ni la restauración después de terminar el proceso.

**Actualización 6 de diciembre de 2026:** se adaptaron las pruebas al catálogo MP3 y se ejecutaron las pruebas locales y 7 pruebas instrumentadas con Firebase configurado: compilación y ejecución satisfactorias. Firebase actualiza datos descriptivos de Moscow Mule sin sobrescribir la duración del archivo local. Los resultados y observaciones anteriores documentan ejecuciones previas y pueden referirse al catálogo y audio anteriores.

Fecha: 5 de diciembre de 2026, hora de Bolivia.

## Compilación Android

`:androidApp:assembleDebug` completado correctamente usando Gradle 9.1.0 y el JDK de Android Studio. También se compiló `:androidApp:assembleDebugAndroidTest`. SDK de compilación 37, target 36, mínimo 24; applicationId `org.ucb.pablostify`.

Los avisos del toolchain incluyen APIs expect/actual beta, una sobrecarga antigua de Notification.Builder para Android anterior a 26 y el aviso de AGP 9.0.1 sobre SDK 37. No se ocultaron errores. El catálogo y los plugins principales siguen las versiones del docente; Room 3 es una versión alpha del ejemplo, no una elección de estabilidad para producción.

## Pruebas de unidad

`MusicUnitTest`: **7 pruebas, 0 fallos**. Filtrado sin distinguir mayúsculas, espacios, artista, favoritos, búsqueda sin resultados, validación de consulta y delegación al repositorio.

## Integración REST

`RestIntegrationTest`: **2 pruebas, 0 fallos**. Petición HTTPS, ruta y query, DTO con campos desconocidos, mapeo, inserción, observación y conservación de favoritos al repetir búsquedas. Un error HTTP no borra los datos locales. El transporte se sustituye por Ktor MockEngine y el almacén por un DAO en memoria; no son peticiones live en esta suite.

Se realizó además una consulta HTTP real a iTunes Search para `Dean Lewis`: devolvió un resultado (`How Do I Say Goodbye`) con URL de preview. Esto verifica disponibilidad del endpoint desde este equipo, no reproducción en un dispositivo Android.

## Integración Room

`LocalRoomTest`: **1 prueba, 0 fallos**, ejecutada con Robolectric y AndroidSQLiteDriver. Inserta el catálogo, cambia un favorito, cierra y reabre el archivo Room, vuelve a sembrar sin sobrescribirlo y comprueba el valor persistido.

La prueba equivalente `androidTest/RoomIntegrationTest` también pasó en el emulador Android 15 API 35.

## Pruebas de UI

`LocalUiTest`: **3 pruebas, 0 fallos**, sobre MainActivity y la app con Koin, ViewModel y Room, mediante Robolectric API 35 y gráficos nativos. Prueba Inicio → reproductor, Buscar → filtrado y Biblioteca → favoritos. Se generaron capturas reales de esa ejecución con recursos en español en `demo/`.

`androidTest/MusicUiTest`: **3 pruebas instrumentadas pasadas, 0 fallos**, en el AVD `PabloStify_Demo`, Android 15 API 35, x86_64. También pasaron las pruebas instrumentadas de Room, Remote Config, Firestore, audio local (11 pistas), cola y playlists. Los reportes están en `androidApp/build/reports/androidTests/connected/`; capturas de la ejecución en `demo/emulador/`. Las capturas originales de `demo/` siguen siendo de Robolectric.

## Notificaciones internas

`NotificationTest`: **2 pruebas, 0 fallos**, mediante Robolectric. Comprueba canal, notificación, título y acción para abrir la app con permiso concedido; y que no se publica si el permiso es denegado. `QueuePlaybackTest` comprobó en el AVD la notificación de sesión multimedia durante reproducción y avance de posición con la actividad en segundo plano. No se probó en teléfono físico.

## Recursos

110 claves equivalentes en español e inglés. `scripts/verify-resources.ps1` verifica igualdad de IDs y ausencia de duplicados. El CSV `localise/translations.csv` contiene las 110 claves. `scripts/sync-localise.ps1` se probó sin red con un ZIP válido y otro incompleto; rechazó el segundo sin cambiar recursos. Posteriormente se importaron las 110 traducciones `en` y `es` al proyecto Loco real `jonathan-luizaga/pablostify`. La API de lectura confirmó dos idiomas y 110 assets. `:shared:downloadLocaliseTranslations` descargó los recursos reales, la verificación volvió a pasar y `:androidApp:assembleDebug` compiló el APK.

## Inspección de canciones locales

El 6 de diciembre de 2026 se inspeccionaron los 11 MP3 proporcionados para `Un Verano Sin Ti`: todos incluyen etiquetas ID3v2.3 para título, artistas, número de pista, álbum, año (2022), género, texto adicional y portada JPEG incrustada. Windows reporta 320 kbps en los 11 y duraciones entre 2:57 y 4:18. La etiqueta de número de pista de “El Apagón” marca 1, en conflicto con su posición 16 en el álbum; la app usa el orden del álbum. El mismo día se compiló e instaló la app en `PabloStify_Demo` (Android 15 API 35). La reproducción manual de `Moscow Mule` confirmó progreso y duración de 4:06 en el emulador. No se reprodujeron individualmente las otras diez canciones. AGP 9.0.1 mostró un aviso de que se probó hasta el SDK 36.1; no impidió compilar contra API 37.0.

## Total local

Resultados históricos: **15 pruebas locales pasadas, 0 fallos** en la ejecución inicial. La suite instrumentada se amplió después con Firebase, 11 pistas, playlists, cola, notificación multimedia y ejecución en segundo plano; no se da un total agregado fijo porque las suites se ejecutaron en momentos y configuraciones distintos. Consultar los informes conectados para los resultados más recientes. La prueba de Remote Config también se ejecutó por separado contra los valores publicados `false` y `true`.

## Instalación y emulador

Se instaló el paquete oficial Android Emulator Hypervisor Driver 2.2. El catálogo de firma es válido, emitido por Microsoft Windows Hardware Compatibility Publisher. La instalación fue aprobada y ejecutada por el usuario como administrador. El servicio `aehd` está Running y `emulator -accel-check` devuelve código 0: `AEHD (version 2.2) is installed and usable.` No se desactivaron opciones de seguridad de Windows.

El emulador se inició con el SDK instalado de Android Studio, aceleración AEHD y renderer software. Inicialmente se usó sin ventana para pruebas automatizadas; después se abrió el AVD `PabloStify_Demo` en una ventana visible para el usuario. ADB identificó el dispositivo como Android SDK built for x86_64. Se instaló el APK y se abrió MainActivity. Las pruebas se ejecutaron mediante `:androidApp:connectedDebugAndroidTest`.

La inspección de la captura detectó contraste incorrecto de las barras de estado/navegación. Se aplicó SystemBarStyle oscuro en MainActivity y se repitió la suite instrumentada sobre ese cambio.

## Pendientes explícitos

### Importación y cuenta — 6 de diciembre de 2026

`LocalImportFlowTest` pasó en `PabloStify_Demo`: importó un MP3 etiquetado, comprobó título, álbum, duración, audio y portada privados, cerró Room y reabrió el archivo para verificar persistencia. Además creó de nuevo el almacén de biblioteca y confirmó el historial guardado con preferencias aisladas. La selección visual del archivo mediante el selector de Android todavía no tiene una prueba instrumentada específica.

Se habilitó Correo electrónico/contraseña en Firebase Authentication y se publicaron reglas de Firestore por UID. `FirebaseAccountIntegrationTest` pasó contra el proyecto real: registro temporal, copia, rechazo de lectura sin sesión, nuevo acceso, recuperación y eliminación de la cuenta y del documento de prueba. Verificó que las pistas importadas no llevan URL de audio ni ruta de portada en la copia. Las reglas reproducibles están en `firebase/firestore.rules`.

La ejecución final de `:shared:testAndroidHostTest :androidApp:testDebugUnitTest :androidApp:connectedDebugAndroidTest :androidApp:assembleDebug` terminó correctamente: **11 pruebas shared, 6 pruebas JVM Android y 12 pruebas instrumentadas, 0 fallos**. Se reinstaló el APK debug y se abrió `org.ucb.pablostify/.MainActivity` en `emulator-5554`. Los resultados XML están en los directorios `build/test-results` y `androidApp/build/outputs/androidTest-results/connected`.

- Firebase: incorporado el archivo propio del usuario para `pablostify-8d47b`, paquete `org.ucb.pablostify`. Google Services procesó el archivo. `FirebaseRemoteConfigTest` recibió `false` y luego `true` desde las versiones publicadas en consola; la UI ocultó y volvió a mostrar recomendaciones. Evidencia en `demo/emulador/remote-config-false.png`, `remote-config-true.png` y los logs correspondientes. Firestore lee el documento de catálogo descrito en `CONEXIONES.md`. Storage exige Blaze y no se activó facturación.
- Audio local: `AllLocalTracksPlaybackTest` verificó decodificación, avance, seek y continuidad tras el seek para las 11 pistas del catálogo en el AVD. `QueuePlaybackTest` verificó que la sesión multimedia publica la notificación con el título de la pista y que la posición avanza con la app en segundo plano.
- Localise: conexión real verificada. La clave de exportación de solo lectura permanece únicamente en `localise/.loco-key`, ignorada por Git; los compañeros necesitarán acceso propio para volver a sincronizar.
- Teléfono físico: aún no probado. El AVD `PabloStify_Demo` está acelerado con AEHD y las pruebas instrumentadas se ejecutan correctamente.
- Android Studio: se solicitó abrir la carpeta del proyecto con el ejecutable instalado; el conector de control visual respondió que no estaba autorizado para esa ventana. No se afirma haber validado visualmente la sincronización del IDE. La compilación y las pruebas se ejecutaron localmente por Gradle.
- Audio: `AllLocalTracksPlaybackTest` validó decodificación, seek y avance de las 11 pistas locales en el emulador. `QueuePlaybackTest` confirmó también que la sesión multimedia publica la notificación con el título de la canción y que la posición continúa avanzando tras enviar la actividad al fondo; la actividad pudo volver a primer plano y la prueba de cola concluyó sin errores. Se usó `PlaybackService` de Media3 como servicio de reproducción. La salida audible física y la reproducción de previews remotos siguen sin validación.

## Apariencia — tema y tamaño de letra
Se añadieron tema oscuro, claro y del sistema y escala de texto del 100 al 150 %, persistidos con AppearanceStore. AppearanceTest verifica lectura al recrear el almacén. Compilación y pruebas locales pasaron; APK instalado en el emulador. Los recursos ES/EN contienen ahora 117 claves. Las siete claves nuevas están en XML y CSV; su importación a Loco queda pendiente antes de volver a descargar traducciones remotas (el validador rechazará exportaciones incompletas). No se ha completado una revisión visual de todas las pantallas con cada combinación de tema y escala.
