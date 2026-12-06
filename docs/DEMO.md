# Guion de demostración (5–7 minutos)

1. Abrir PabloStify en Android. Mostrar Inicio y explicar la adaptación del Figma: navegación inferior, tarjetas, minirreproductor, tema oscuro y acento rojo.
2. Biblioteca → Tus me gusta. Quitar un favorito, volver, cerrar y reabrir la app. Mostrar que Room conserva el cambio. Volver a guardar la canción con el corazón.
3. Buscar `Silence` para demostrar filtrado local. Después buscar un artista y pulsar Buscar en línea. Mostrar petición Ktor y nuevas canciones en Room. Esta parte necesita Internet.
4. Elegir **Moscow Mule** en Inicio o Biblioteca y abrir el minirreproductor. Mostrar portada, duración 4:12, reproducción, pausa y seek sin conexión. Es el M4A completo proporcionado por el usuario. Las otras pistas del mockup usan un instrumental original de 30 s; los resultados online reproducen previews del proveedor.
5. Ajustes → Permitir notificaciones → Probar notificación. Desplegar el panel de Android y tocar la notificación para regresar a la app.
6. Ajustes → English → Español. Mostrar `composeResources/values*` y la tarea Localise. Si la cuenta no está configurada, indicar expresamente que la sincronización sigue pendiente.
7. Mostrar `shared/music/domain`, `data`, `presentation` y módulos Koin. Explicar que domain no importa Android, Ktor ni Room.
8. Ejecutar pruebas locales y abrir los reportes HTML. Si hay dispositivo, ejecutar también connectedDebugAndroidTest.
9. Firebase: mostrar `show_recommendations=true` publicado en Remote Config y la sección «Discover something new» visible. Explicar la prueba grabada: se publicó `false`, el emulador ocultó la sección y la prueba instrumentada lo leyó; al restaurar `true` reapareció. Usar las capturas y logs de `demo/emulador/`.

## Material de apoyo

- `docs/ANALISIS_DOCENTE.md`: comparación con los ejemplos del profesor.
- `docs/CONEXIONES.md`: recorrido REST, Firebase y Localise.
- `docs/REQUISITOS.md`: evidencia para cada criterio.
- `demo/`: capturas generadas desde pruebas UI locales si la ejecución está disponible. Son capturas de la implementación, no el PDF.
- `androidApp/build/reports/tests/testDebugUnitTest/index.html`: UI local y Room.
- `shared/build/reports/tests/testAndroidHostTest/index.html`: lógica y REST.

En este equipo el usuario instaló Android Emulator Hypervisor Driver 2.2 y se verificó que está operativo. El AVD `PabloStify_Demo` ejecuta Android 15 API 35 en una ventana visible. Las seis pruebas instrumentadas pasaron, incluida la reproducción real del M4A local. Ver `docs/reports/emulator/index.html` y `demo/emulador/moscow-mule-reproduciendo.png`. No se cambiaron opciones de seguridad de Windows.
