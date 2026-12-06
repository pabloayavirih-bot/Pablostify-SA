# Validación de PabloStify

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

`androidTest/MusicUiTest`: **3 pruebas instrumentadas pasadas, 0 fallos**, en el AVD `PabloStify_Demo`, Android 15 API 35, x86_64. Junto a Room, Remote Config y reproducción local son **6 pruebas en el emulador, 0 fallos y 0 omitidas**. Reporte copiado a `docs/reports/emulator/index.html`; capturas directas en `demo/emulador/`. Las capturas originales de `demo/` siguen siendo de Robolectric.

## Notificaciones internas

`NotificationTest`: **2 pruebas, 0 fallos**, mediante Robolectric. Comprueba canal, notificación, título y acción para abrir la app con permiso concedido; y que no se publica si el permiso es denegado. La percepción visual y sonora de la notificación en un teléfono sigue pendiente.

## Recursos

57 claves equivalentes en español e inglés. `scripts/verify-resources.ps1` verifica igualdad de IDs y ausencia de duplicados. Se incluye CSV de traducciones en `localise/translations.csv`. La sincronización Loco no se ejecutó sin la clave del usuario.

## Total local

**15 pruebas locales pasadas, 0 fallos**: 7 de lógica, 2 de REST, 1 de Room, 3 de UI y 2 de notificaciones. Además, **6 pruebas instrumentadas pasadas en el emulador**, para un total de **21 pruebas distintas satisfactorias** entre ambos entornos. La prueba de Remote Config se ejecutó también dos veces por separado contra los valores publicados `false` y `true`.

## Instalación y emulador

Se instaló el paquete oficial Android Emulator Hypervisor Driver 2.2. El catálogo de firma es válido, emitido por Microsoft Windows Hardware Compatibility Publisher. La instalación fue aprobada y ejecutada por el usuario como administrador. El servicio `aehd` está Running y `emulator -accel-check` devuelve código 0: `AEHD (version 2.2) is installed and usable.` No se desactivaron opciones de seguridad de Windows.

El emulador se inició con el SDK instalado de Android Studio, aceleración AEHD y renderer software. Inicialmente se usó sin ventana para pruebas automatizadas; después se abrió el AVD `PabloStify_Demo` en una ventana visible para el usuario. ADB identificó el dispositivo como Android SDK built for x86_64. Se instaló el APK y se abrió MainActivity. Las pruebas se ejecutaron mediante `:androidApp:connectedDebugAndroidTest`.

La inspección de la captura detectó contraste incorrecto de las barras de estado/navegación. Se aplicó SystemBarStyle oscuro en MainActivity y se repitió la suite instrumentada sobre ese cambio.

## Pendientes explícitos

- Firebase: incorporado el archivo propio del usuario para `pablostify-8d47b`, paquete `org.ucb.pablostify`. Google Services procesó el archivo. `FirebaseRemoteConfigTest` recibió `false` y luego `true` desde las versiones publicadas en consola; la UI ocultó y volvió a mostrar recomendaciones. Evidencia en `demo/emulador/remote-config-false.png`, `remote-config-true.png` y los logs correspondientes. Firestore `(default)` está creado con reglas privadas, pero sin datos ni integración de app. Storage exige Blaze y no se activó facturación.
- Audio local: `LocalAudioPlaybackTest` abrió `moscow_mule.m4a` desde los assets, verificó que la posición de reproducción avanza y que Android detecta 252 segundos, no los 30 segundos del instrumental demo. Captura del reproductor real en `demo/emulador/moscow-mule-reproduciendo.png`, con la portada proporcionada y 4:12 en pantalla.
- Localise: falta la cuenta/clave; recursos y script listos, sincronización no ejecutada.
- Teléfono físico: aún no probado. El bloqueo anterior del emulador quedó resuelto al instalar AEHD; las seis pruebas instrumentadas ya se ejecutaron correctamente en el AVD.
- Android Studio: se solicitó abrir la carpeta del proyecto con el ejecutable instalado; el conector de control visual respondió que no estaba autorizado para esa ventana. No se afirma haber validado visualmente la sincronización del IDE. La compilación y las pruebas se ejecutaron localmente por Gradle.
- Audio: la prueba instrumentada confirmó decodificación y avance del M4A local completo, y la UI mostró 4:12 en el emulador. La salida sonora en un teléfono físico, el ciclo de vida en segundo plano y la reproducción de previews remotos siguen sin validación. No se implementa un servicio de reproducción en segundo plano.
