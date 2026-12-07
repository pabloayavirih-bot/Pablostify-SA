# Auditoría de PabloStify — 7 de diciembre de 2026

Alcance: revisión estática de persistencia, cuentas, recuperación, importación, reproducción, reglas, arquitectura, pruebas y evidencia de rúbrica. Se utilizan los resultados de la última suite integral de este checkout: 30 pruebas sin fallos. No se volvieron a ejecutar pruebas en esta auditoría. No constituye una auditoría de producción ni una revisión visual exhaustiva de cada estado.

## Hallazgos

### Alta: biblioteca local compartida entre cuentas
AndroidLibraryStore.kt usa siempre SharedPreferences("library"); Room mantiene favoritos comunes y PlaybackService.kt usa SharedPreferences("playback"). MusicViewModel.kt solo cambia email al recibir cambios de Authentication. Cerrar sesión no limpia ni cambia el almacén. Reproducir: crear favoritos/playlists con A, cerrar sesión y acceder con B en el mismo dispositivo. B puede ver datos de A y guardarlos en su propia copia. Corrección: separar todos los datos personales por UID y definir el tratamiento de invitado, migración y sesión de reproducción. Bloquea publicación con promesa de cuentas independientes.

### Media: recuperación parcial y sin transacción
MusicRepositoryImpl.restore inserta con IGNORE y cambia favoritos solo de las pistas recibidas; no desmarca favoritos de pistas ausentes ni elimina pistas anteriores. MusicViewModel.Download actualiza Room y luego LibraryStore por separado. Si falla la segunda operación queda un estado mixto. El diálogo anuncia reemplazo de playlists, pero no explica la combinación del catálogo. Corrección: definir semántica, restauración atómica o mecanismo de recuperación y pruebas con datos locales preexistentes y errores de escritura.

### Media: sin sincronización automática ni resolución de conflictos
Upload y Download son eventos manuales; el documento Firestore se sobrescribe con set(payload, version). No existen versión de cambios, comparación de fechas, cola pendiente ni control de escrituras concurrentes. Dos dispositivos pueden sobrescribir cambios entre sí. Es una copia manual válida para la demo, no sincronización de cuentas.

### Media: pruebas de aislamiento incompletas
FirebaseAccountIntegrationTest prueba rechazo sin sesión, pero no intenta leer/escribir la copia de A autenticado como B. Tampoco comprueba cambio de cuenta en UI, persistencia de sesión tras terminar el proceso o recuperación tras fallo parcial. Las reglas por UID parecen correctas, pero falta evidencia automatizada de esos casos.

### Media: reglas sin validación de estructura
firebase/firestore.rules restringe el propietario, pero permite cualquier contenido en su documento backup. El límite de 800000 bytes y version=1 solo se verifica en el cliente. Corrección: validar claves, tipos y versión en reglas y probar peticiones inválidas. No se identificó permiso global de lectura de bibliotecas.

### Media: arquitectura con lógica de negocio en presentación
MusicViewModel coordina directamente LibraryStore, AccountGateway, reproducción y construcción/restauración de LibraryBackup. Los casos de uso cubren catálogo/favoritos/búsqueda, pero no todas las operaciones de cuenta y biblioteca. Las capas existen; para defender Clean Architecture, extraer flujos de copia/restauración y futuras reglas de sincronización a dominio. No requiere migrar la plataforma.

### Baja: errores poco específicos y recuperación silenciosa
MusicViewModel.operation convierte cualquier excepción en operation_error. FirebaseAccountGateway.init ignora errores al registrar listener. AndroidLibraryStore convierte un JSON inválido en biblioteca vacía sin informar al usuario. Dificulta distinguir contraseña incorrecta, correo existente, falta de red o datos locales dañados. Agregar errores de dominio traducidos y recuperación explícita.

### Baja: importación puede dejar archivos huérfanos
LocalMusicImporter mueve el audio definitivo y escribe portada antes de insertar en Room. Si falla la base de datos, el finally elimina solo el temporal y pueden quedar audio/portada sin referencia. Añadir limpieza compensatoria respetando archivos existentes e importaciones duplicadas.

## Rúbrica y límites de evidencia

- DS: existe DesignSystem y componentes reutilizados. La sigla no está definida por el docente en la imagen; no puede certificarse esa interpretación.
- Figma: PDF de 56 páginas disponible; referencia incluye componentes y pantallas. Hay adaptación local, no un archivo Figma propio editable entregado. No existe evidencia de comparación visual completa de seis pantallas y sus estados. No afirmar fidelidad exacta.
- Clean Architecture / MVVM-MVI / Koin: implementados en shared; ver observación sobre responsabilidades del ViewModel.
- Pruebas: última suite integral 11 shared + 6 JVM + 13 instrumentadas, sin fallos. Cubren flujos reales importantes; no equivalen a cobertura completa ni publicación segura.
- Remote Config: prueba real y evidencia histórica true/false; no equivale a comprobar hoy cada parámetro de consola.
- Ktor/Room: implementados; persistencia Room probada. REST de integración usa MockEngine; consulta live histórica no demuestra reproducción de previews Android.
- Notificaciones: internas y Media3, alternativa permitida por rúbrica. No hay FCM externo implementado ni requerido si se acepta la variante interna.
- Localise: 110 textos ES/EN, descarga real registrada y recursos verificados. Queda pendiente verificar que no haya textos visibles sin recursos y cambios de idioma en todas las pantallas.
- Demo: APK y guion disponibles; conviene ensayar manualmente selector de archivos, cuenta, idioma y sonido audible. Pruebas no sustituyen la exposición completa.

## Orden recomendado

1. Para entrega docente: confirmar DS, ensayar demo y documentar límites de Figma; corregir problemas que se reproduzcan.
2. Antes de publicación multiusuario: aislamiento por UID, migración de datos invitados y pruebas A/B.
3. Después: restauración consistente, validación de reglas, sincronización y errores claros.

No se cambiaron reglas, cuentas ni código como parte de esta auditoría. Las claves locales no se incluyeron en el informe.