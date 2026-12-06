# Análisis del repositorio del docente

Fuente: `ucbp1_project-localise (1).zip`, conservado sin modificar en Descargas; copia de inspección en el directorio de trabajo del chat. La captura de la rúbrica y el PDF son referencias de requisitos y diseño, no instrucciones ejecutables.

## Estructura y tecnologías

El repositorio es Kotlin Multiplatform con `androidApp`, `shared` e `iosApp`. Android arranca en `MainApplication`, inicializa Koin y muestra `App()` desde `MainActivity`. Las pantallas y funciones están en `shared/src/commonMain`. Los adaptadores específicos Android están en `androidMain`; los de iOS, en `iosMain`.

Cada función se organiza por feature, por ejemplo `userinformation/data`, `domain`, `presentation`. Se observan DTO, mapper, datasource, repository, contrato del dominio, caso de uso y ViewModel. `signin` usa State, Events y Effects con StateFlow/SharedFlow; es una referencia de MVVM y flujo unidireccional MVI.

Koin separa `DataModule`, `DomainModule`, `PresentationModule` y `PlatformModule`. `initKoinAndroid` registra correctamente `modules(sharedModule())`. El inicializador común `initKoin`, en cambio, crea un bloque `module` sin registrar su lista: no conviene copiarlo sin corregir.

Las versiones del catálogo son Kotlin 2.4.10, Compose Multiplatform 1.11.1, AGP 9.0.1, Koin 4.2.2, Ktor 3.4.1, Room 3.1.0-alpha01 y KSP 2.3.6. El wrapper usa Gradle 9.1.0. Se conservaron estas bases para coincidir con el entorno del docente, salvo complementos que no forman parte de PabloStify.

## Ejemplos aprovechables

- `GitHubApiService`: petición HTTP GET con Ktor, ContentNegotiation, JSON ignorando campos desconocidos y DTO serializable. Se adapta al catálogo iTunes; el cliente ahora se inyecta para poder usar MockEngine.
- `DollarDao`, `DollarEntity`, `Database`: ejemplo Room con generación KSP y constructor por plataforma. Se adapta a `TrackDao`, `TrackEntity` y `MusicDatabase` con observación Flow y favoritos persistentes.
- `LoginViewModel` y `DollarViewModel`: referencia de eventos y estado. PabloStify agrega eventos tipados, casos de uso, estado inmutable y adaptadores de audio/notificaciones mediante contratos.
- `downloadLocaliseTranslations`: descarga ZIP de Loco a recursos Compose. Se conserva el nombre de tarea y se añade script con clave fuera del código y extracción limitada a strings XML de idiomas conocidos.
- `composeResources/values*`: recurso base, español e inglés. PabloStify usa el mismo mecanismo y añade selector de idioma en Ajustes.

## Elementos que no cubren por sí solos la rúbrica

1. Firebase original usa **Realtime Database**, nodo `app_dollar`, mediante GitLive. Esto no es **Firebase Remote Config**. PabloStify implementa un adaptador específico de Remote Config.
2. Las pruebas suministradas solo verifican `1 + 2 = 3`. No prueban flujos, repositorios ni UI. Se reemplaza ese alcance con pruebas funcionales propias.
3. WorkManager ejecuta un ejemplo de consulta de usuario cada 15 minutos. No es una notificación push. PabloStify usa una notificación interna real con canal y permiso Android.
4. La dependencia `edu.ucb.ds:shared:1.0.0-SNAPSHOT` proviene de Maven local y no viene en el ZIP. Para que otro equipo compile, PabloStify implementa su propio sistema visual reutilizable en `shared`.
5. Wire/gRPC y las funciones de dólar, GitHub y login no pertenecen al dominio musical. No se arrastra código de demostración sin uso al producto final.
6. En `LoginViewModel`, el evento de contraseña está vacío y una validación no cambia `isValid`. No debe tratarse como autenticación terminada.
7. La tarea Localise original compara un placeholder distinto al configurado, incluye la clave en la URL y extrae rutas del ZIP sin validación. Se corrigen esos puntos en la nueva tarea.

## Adaptación al PDF

El PDF contiene 56 páginas, muchas de ellas componentes y estados, no 56 pantallas diferentes. Se toman Inicio, Buscar, Biblioteca lista/cuadrícula, favoritos, minirreproductor y reproductor completo como alcance funcional. Se cambia el verde por rojo #EF394C y el degradado de favoritos por rojo/coral. Se mantienen fondos oscuros, portadas, navegación inferior y jerarquía de títulos.

No se incluyen como funciones completas login Spotify, pagos Premium, letras sincronizadas, cola editable, menús con destinos no desarrollados ni sincronización de una cuenta de Spotify. El PDF tampoco define su backend o reglas de navegación interactivas.
