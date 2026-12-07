# Conexiones y cómo explicarlas

## Ktor REST y Room

La búsqueda remota solo se ejecuta al pulsar Buscar en línea con al menos dos caracteres.

```text
MusicEvent.SearchOnline
 → MusicViewModel
 → SearchMusicUseCase
 → MusicRepositoryImpl
 → MusicApiService
 → GET https://itunes.apple.com/search?term=...&entity=song&limit=20
 → SearchResponse / TrackDto
 → Track del dominio
 → TrackEntity
 → TrackDao.insertAll (Room)
 → Flow<List<TrackEntity>>
 → StateFlow<MusicState>
 → UI Compose
```

Se usa HTTPS, GET y parámetros codificados por Ktor. No se necesita clave para este endpoint público. `expectSuccess` transforma respuestas HTTP fallidas en errores. La UI muestra un aviso si falla la red y conserva el catálogo local. Los favoritos no se sobrescriben al recibir la misma canción: Room inserta con IGNORE para IDs ya existentes.

No se guardan los archivos de audio de iTunes en Room: solo metadatos, URL del preview y favorito. Las portadas de resultados remotos se cargan con Coil. El audio remoto necesita conexión; los 11 MP3 proporcionados para el álbum de Bad Bunny están incluidos en `shared/src/androidMain/assets` para reproducción local sin conexión. No se cargaron a Firebase Storage.

`RestIntegrationTest` recorre caso de uso → petición MockEngine → deserialización → mapeo → repositorio → almacén de prueba → observación. `LocalRoomTest` y `RoomIntegrationTest` prueban además la persistencia Room real al reabrir el archivo.

## Firebase Remote Config: app conectada

El usuario creó `pablostify-8d47b` y proporcionó su archivo `google-services.json` para `org.ucb.pablostify`. Se incorporó a `androidApp`, se procesó con Google Services y se compiló. Las cinco pruebas instrumentadas pasaron con esa configuración. En el emulador, Ajustes mostró `Firebase Remote Config connected`, tras completar `fetchAndActivate()` sin excepción. Evidencia: `demo/emulador/firebase.png`.

En Firebase Console se publicó `show_recommendations` (Booleano): versión 1 `true`, versión 2 `false` y versión 3 `true` (estado final). La prueba `FirebaseRemoteConfigTest` obtuvo desde el emulador los valores `false` y `true` tras cada publicación. Al recibir `false`, Inicio ocultó «Discover something new»; al restaurar `true`, volvió a mostrarla. Evidencia en `demo/emulador/remote-config-false.png`, `remote-config-true.png` y los logs `firebase-live-false.txt` y `firebase-live-true.txt`.

Firestore `(default)` se creó en modo Standard, región `nam5`. El documento `/catalog/local-moscow-mule` contiene `title`, `artist`, `album`, `genre`, `durationSeconds` y `releaseDate`. La regla publicada permite `get` solo de ese documento; prohíbe listas, escrituras y lecturas de otros documentos. `FirestoreCatalogSource` usa `get(Source.SERVER)` y el repositorio actualiza metadatos en Room sin reemplazar el audio local, la portada ni los favoritos. Si falla la red, conserva el catálogo local. La prueba instrumentada `FirestoreCatalogTest` leyó el documento publicado. Storage no tiene bucket: Firebase Console exige vincular una cuenta de facturación y activar Blaze para usarlo. No se activó facturación ni se subieron canciones.

El 6 de diciembre se habilitó **Correo electrónico/contraseña** en Firebase Authentication. Las reglas de Firestore publicadas permiten leer y escribir `/users/{uid}/library/backup` exclusivamente cuando `request.auth.uid == uid`; todo lo demás sigue denegado salvo la lectura puntual del documento de catálogo. La copia de las reglas está en `firebase/firestore.rules`. `FirebaseAccountIntegrationTest` registró un usuario temporal en el proyecto real, guardó una playlist y una pista importada, comprobó que la copia no contiene rutas de audio ni portada privada, verificó que una lectura sin sesión se deniega y recuperó la copia tras volver a acceder. Eliminó el documento y la cuenta de prueba al finalizar. La copia conserva metadatos, favoritos, playlists e historial, pero **no transporta archivos de audio**: en otro dispositivo se deben volver a importar las canciones locales.

Pasos de referencia para reproducir la configuración:

1. Crear un proyecto en Firebase Console.
2. Registrar Android con package **org.ucb.pablostify**.
3. Descargar `google-services.json` y colocarlo en `androidApp/google-services.json`. Está excluido de Git. No usar el del docente.
4. Sincronizar y compilar. El plugin Google Services se aplica solo si existe ese archivo.
5. En Remote Config, crear el parámetro booleano `show_recommendations` con valor `true`. La plantilla equivalente está en `firebase/remote-config-template.json`.
6. Publicar el cambio. Al abrir la app, `FirebaseConfigRepository` aplica defaults y ejecuta `fetchAndActivate()`. El intervalo mínimo es 0 segundos en debug para la demo y 3600 segundos en release.
7. Ajustes debe mostrar que Firebase está conectado. Cambiar `show_recommendations` a `false` oculta la sección de recomendaciones tras una nueva obtención válida; restaurarlo a `true` la vuelve a mostrar.

Sin archivo Firebase, la aplicación informa demo local; si falla una consulta configurada informa respaldo/cache. No se necesitan credenciales de administrador ni una service account dentro de la app.

Referencia: https://firebase.google.com/docs/remote-config/android/get-started

## Notificación interna

En Ajustes, pulsar Permitir notificaciones y aceptar desde Android. Después pulsar Probar notificación. `AndroidNotificationGateway` crea el canal `pablostify_music`, verifica el permiso y usa NotificationManager. La notificación abre la app al tocarla. Si el usuario deniega el permiso se muestra una explicación.

Es una notificación interna, la alternativa permitida por la rúbrica. No requiere Firebase Cloud Messaging ni un servidor. No se afirma recepción de push externos.

## Localise / Loco: conectado y sincronizado

El repositorio del profesor usa **Loco en localise.biz**, que es distinto de Lokalise.com. El 6 de diciembre se creó el proyecto `jonathan-luizaga/pablostify`, con inglés (`en`) como origen y español (`es`) como segundo idioma. Se importaron 110 assets y 110 traducciones por idioma desde los XML de `shared`. La API de solo lectura confirmó ambos idiomas y 110 assets. La tarea `:shared:downloadLocaliseTranslations` descargó el ZIP real, actualizó `values`, `values-es` y `values-en`, y `scripts/verify-resources.ps1` verificó 110 claves completas por idioma. El APK se recompiló con esos recursos.

1. Solicitar acceso al proyecto Loco `jonathan-luizaga/pablostify`, o crear uno propio e importar los XML `values-en` y `values-es` como Android XML, con códigos `en` y `es`.
2. Obtener una clave de exportación de solo lectura para ese proyecto.
3. Configurar `LOCO_API_KEY` en el entorno local o guardar la clave en `localise/.loco-key`, archivo excluido de Git. No compartirla por chat ni guardarla en código.
4. Ejecutar `./gradlew.bat :shared:downloadLocaliseTranslations`.
5. La tarea consulta `https://localise.biz/api/export/archive/xml.zip` con Authorization Bearer y copia exclusivamente strings.xml de idiomas reconocidos tras comprobar los 110 IDs.
6. Ejecutar `./scripts/verify-resources.ps1`, recompilar y mostrar el selector Español/English en Ajustes. Android 13+ usa LocaleManager para persistir el idioma de la app.

La clave de exportación de solo lectura solo existe en este equipo. A petición del propietario, también se conservó la clave de escritura en `localise/.loco-write-key.dpapi`, cifrada para su usuario de Windows e ignorada por Git. Cada compañero debe obtener su propia clave o recibir acceso al proyecto Loco. No se necesita una clave Loco para ejecutar la app con las traducciones ya incluidas en el repositorio.

Referencias: https://localise.biz/api/docs y https://kotlinlang.org/docs/multiplatform/compose-localize-strings.html
