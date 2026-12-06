# PabloStify

Aplicación Android local inspirada en el PDF de Spotify del proyecto. Tema oscuro, acento rojo, Inicio, Buscar, Biblioteca, favoritos persistentes y reproductor completo. Basada en la organización Kotlin Multiplatform del docente: `androidApp` + `shared`.

## Abrir y ejecutar

1. Android Studio → Open → seleccionar esta carpeta, la que contiene `settings.gradle.kts`.
2. Usar el JDK incorporado de Android Studio (Java 21 es válido) y sincronizar Gradle.
3. Seleccionar la configuración `androidApp`, conectar un teléfono con depuración USB o un emulador y pulsar Run.

En este equipo `local.properties` ya apunta al SDK instalado. En otro equipo, Android Studio debe regenerarlo. No debe subirse a Git.

```powershell
$env:JAVA_HOME='C:/Program Files/Android/Android Studio/jbr'
.\gradlew.bat :androidApp:assembleDebug
.\gradlew.bat :shared:testAndroidHostTest :androidApp:testDebugUnitTest
.\gradlew.bat :androidApp:connectedDebugAndroidTest
.\scripts\verify-resources.ps1
.\scripts\demo-android.ps1
```

El último comando de Gradle requiere un dispositivo Android. Las pruebas locales de UI con Robolectric se ejecutan en la JVM, sin emulador; no equivalen a una prueba en un teléfono real.

## Organización

```text
androidApp/                     Application, Activity, permisos y pruebas Android
shared/src/commonMain/
  composeResources/             portadas y textos español/inglés
  kotlin/org/ucb/pablostify/
    config/                     esquema Room
    di/                         módulos data/domain/presentation de Koin
    music/
      domain/model/             Track, MusicConfig
      domain/repository/        contratos, sin SDK Android
      domain/usecase/           observar, filtrar, buscar y favoritos
      data/dao,entity/          persistencia Room
      data/datasource/          catálogo para demo sin red
      data/service/             cliente Ktor y DTO REST
      data/repository/          implementación del repositorio
      presentation/viewmodel/   StateFlow + eventos MVI en ViewModel
      presentation/screen/      pantallas y sistema visual
shared/src/androidMain/         audio, notificaciones, Firebase y construcción Room
shared/src/commonTest/          pruebas de unidad y REST con MockEngine
```

La UI, lógica de negocio, contratos, DTO, repositorio y recursos están en `shared`. El proyecto configura el destino Android; no se afirma soporte iOS probado. La skill Expo no aplica a esta base Kotlin/Compose. Vibecode no se usa porque este trabajo fue solicitado localmente.

## Funciones para la demo

El logo de PabloStify utiliza la imagen proporcionada por el usuario. El icono de Android y la marca circular de Inicio usan una adaptación cuadrada del símbolo; el original se conserva en `demo/pablostify-logo-original.jpeg`.

- Inicio: accesos rápidos, novedades y recomendaciones.
- Buscar: filtra canción/artista/álbum/género y consulta iTunes Search al pulsar Buscar en línea.
- Biblioteca: lista/cuadrícula, filtro de favoritos y playlist Tus me gusta.
- Room conserva favoritos y metadatos al cerrar y volver a abrir la app.
- Reproductor: play/pausa, siguiente/anterior, seek, aleatorio y repetición.
- Ajustes: idioma, estado de conexión, permiso y notificación interna.

**Moscow Mule** (Bad Bunny, *Un Verano Sin Ti*) usa el M4A completo proporcionado por el usuario, incluido en los assets de Android, y la portada suministrada. Dura 4:12 y se reproduce sin conexión. Las demás canciones del catálogo inicial usan metadatos y portadas del mockup con un instrumental original de 30 segundos, no el audio comercial de esas canciones. La app lo indica. Las búsquedas en línea ofrecen previews reales cuando el proveedor las devuelve. No es una integración con cuentas Spotify ni un servicio de streaming completo. Las portadas del PDF se conservan para la demo académica; no se atribuye propiedad sobre ellas.

## Conexiones y pendientes

Firebase Remote Config está conectado al proyecto propio `pablostify-8d47b` con el archivo del usuario en `androidApp/google-services.json`. Se publicó y probó en el emulador el cambio de `show_recommendations` de `true` a `false` y de vuelta a `true`. Firestore contiene `/catalog/local-moscow-mule`; la app lee sus metadatos desde el servidor y actualiza Room sin modificar el audio local, la portada ni los favoritos. Solo ese documento permite lectura; las escrituras de clientes y el resto de documentos están bloqueados. La lectura real pasó en el emulador. Storage requiere activar Blaze con una cuenta de facturación para subir canciones, y sigue sin bucket. El archivo `google-services.json` se excluye del ZIP y de Git: quien copie el proyecto debe añadir su configuración. Localise requiere la clave Loco del usuario. Ver [CONEXIONES.md](docs/CONEXIONES.md).

El análisis del repositorio, la correspondencia con la rúbrica y el guion de exposición están en [ANALISIS_DOCENTE.md](docs/ANALISIS_DOCENTE.md), [REQUISITOS.md](docs/REQUISITOS.md) y [DEMO.md](docs/DEMO.md).
