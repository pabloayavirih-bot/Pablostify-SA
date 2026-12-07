# Guion de demostración (5–7 minutos)

## Preparación

1. Abrir el proyecto en Android Studio y ejecutar `androidApp` en el AVD `PabloStify_Demo` (Android 15/API 35) o en un teléfono.
2. Si es un checkout nuevo, agregar `androidApp/google-services.json` del proyecto Firebase configurado. La demo local de música funciona sin Firebase; Remote Config y Firestore necesitan conexión.
3. Las capturas de `demo/emulador/` sirven como respaldo visual de pantallas y Remote Config; mostrar la app en vivo cuando el AVD esté disponible.

## Recorrido

1. **Inicio y Figma (30 s).** Mostrar degradado morado, mosaico de accesos rápidos, lanzamiento del catálogo, álbum y minirreproductor. Explicar el acento rojo propio de PabloStify.
2. **Buscar (30 s).** Mostrar géneros construidos desde el catálogo, buscar “Moscow Mule” y abrir una canción. La consulta en línea por artista necesita Internet y devuelve las vistas previas disponibles del proveedor.
3. **Biblioteca (45 s).** Cambiar Todo/Álbumes/Artistas/Playlists, abrir *Un Verano Sin Ti* y entrar a un artista. Favoritos y biblioteca se conservan localmente.
4. **Playlist y cola (60 s).** Crear una playlist; desde ella añadir dos pistas, cambiar el orden y quitar una. Abrir las opciones de una canción para agregarla a la cola y mostrar su pantalla.
5. **Reproductor (60 s).** Reproducir “Moscow Mule”, mostrar portada, progreso, seek, aleatorio, repetir, minirreproductor y cola. El catálogo contiene 11 MP3 locales y se reproduce sin conexión; la prueba instrumentada confirmó decodificación, seek y avance para las once pistas.
6. **Segundo plano y notificación (45 s).** Iniciar reproducción y enviar la app al fondo. La prueba instrumentada confirmó que avanza la posición y que la sesión multimedia muestra la notificación de la pista. El teléfono físico no se ha validado.
7. **Firebase Remote Config (45 s).** Mostrar la sección de recomendaciones con `show_recommendations=true`; consultar `docs/VALIDACION.md` y las capturas `remote-config-false.png`/`remote-config-true.png` para explicar el cambio probado desde consola.
8. **Importación y cuenta (60 s).** Desde Biblioteca importar un MP3 del teléfono, comprobar etiquetas y portada y reiniciar la app. En Cuenta, registrarse con un correo de demostración propio, subir la copia, salir, volver a entrar y recuperar playlists, favoritos e historial. Las canciones importadas se deben volver a importar en cada dispositivo; no se suben a Firebase. `LocalImportFlowTest` y `FirebaseAccountIntegrationTest` documentan las verificaciones automatizadas.
9. **Arquitectura y pruebas (45 s).** Mostrar `shared/.../music/domain`, `data`, `presentation`, Koin y `MusicState`/`MusicEvent`. Ejecutar pruebas locales e instrumentadas con los comandos de abajo.
10. **Localise (15 s).** Mostrar el proyecto `jonathan-luizaga/pablostify` con 110 recursos en `en` y `es`, ejecutar `:shared:downloadLocaliseTranslations` y `scripts/verify-resources.ps1`, y cambiar el idioma en Ajustes.

## Comandos de validación

```powershell
$env:JAVA_HOME='C:/Program Files/Android/Android Studio/jbr'
.\gradlew.bat :shared:testAndroidHostTest :androidApp:testDebugUnitTest
.\gradlew.bat :androidApp:connectedDebugAndroidTest
.\scripts\verify-resources.ps1
```

El segundo comando requiere un AVD o teléfono conectado. Los informes quedan en `shared/build/reports/tests/` y `androidApp/build/reports/`.

## Evidencias

- `demo/emulador/inicio.png`: inicio y catálogo.
- `demo/emulador/moscow-mule-inicio.png`, `moscow-mule-lista.png`, `moscow-mule-reproductor.png`, `moscow-mule-reproduciendo.png`: navegación y reproductor.
- `demo/emulador/remote-config-false.png`, `remote-config-true.png`, `firebase-live-false.txt`, `firebase-live-true.txt`: Remote Config publicado y comprobado.
- `docs/VALIDACION.md`: resultados y límites de las pruebas.
- `docs/REQUISITOS.md`: relación con la rúbrica.
