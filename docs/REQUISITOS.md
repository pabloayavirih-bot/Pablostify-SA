# Correspondencia con la rúbrica

Los estados de conexión y ejecución deben comprobarse con `VALIDACION.md`; la presencia de código no equivale a una prueba contra un servicio real.

| Requisito | Puntos | Evidencia y alcance |
|---|---:|---|
| DS | 5 | `DesignSystem.kt`: paleta roja/oscura, tema Material, iconos, portadas, HeartTile, controles reutilizados. Interpretado como Design System; confirmar el significado de DS con el docente. |
| Mockups Figma | 2 | Referencia PDF aportada; pantallas adaptadas con nombre PabloStify y verde sustituido por rojo. No se ha editado el archivo Figma original. |
| Clean Architecture | 20 | Feature `music/data`, `music/domain`, `music/presentation` en `shared`; contratos de repositorio y servicios en domain; Ktor/Room/Android en implementaciones. |
| MVVM - MVI | 20 | `MusicViewModel`, `MusicState`, `MusicEvent`: UI emite eventos y observa StateFlow; negocio mediante casos de uso. |
| Koin | 5 | Módulos data/domain/presentation en commonMain y adaptadores Android en PlatformModule. |
| Pruebas de unidad y UI | 18 | Unitarias de filtrado/casos de uso, integración Ktor con MockEngine, UI local Robolectric e instrumentadas Android; resultados en VALIDACION. |
| FirebaseRemoteConfig | 5 | FirebaseConfigRepository conectado a pablostify-8d47b; `show_recommendations` publicado y cambio `true → false → true` verificado mediante prueba instrumentada y UI del emulador. |
| Ktor REST y/o Room | 5 | iTunes Search API con DTO y mapeo; Room con Flow y favoritos persistentes. |
| Notificaciones internas o externas Firebase | 5 | NotificationManager, canal y permiso POST_NOTIFICATIONS; demo manual en Ajustes. Se eligió la variante interna. |
| Recursos con Localise | 5 | Proyecto Loco PabloStify con 110 recursos en `en` y `es`; importación y descarga real por API, clave de lectura local, tarea `downloadLocaliseTranslations` y verificación de recursos. |
| Demo | 10 | APK debug instalado y abierto en `emulator-5554`, guion `docs/DEMO.md` y capturas en `demo/` y `demo/emulador/`. |

No se garantiza una nota. Remote Config y la sincronización con Localise se verificaron contra los servicios reales.

Auditoría del 7 de diciembre de 2026: `:shared:testAndroidHostTest`, `:androidApp:testDebugUnitTest`, `:androidApp:connectedDebugAndroidTest` y `:androidApp:assembleDebug` pasaron juntos: 11 + 6 + 13 pruebas, 0 fallos. `scripts/verify-resources.ps1` confirmó 110 claves completas en español e inglés. El APK se reinstaló y abrió en el emulador tras la suite. La sigla «DS» se interpreta como Design System porque la rúbrica no la desarrolla; conviene confirmar esa interpretación con el docente.
