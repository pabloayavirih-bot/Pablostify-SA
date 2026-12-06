# PabloStify

El usuario pidió desarrollo local en Android Studio sobre la estructura Kotlin Multiplatform del docente. Mantener `androidApp` como entrada y la UI, recursos, lógica y capas `data`, `domain`, `presentation` en `shared`.

No migrar a Expo ni crear proyectos cloud, enviar código a agentes externos o desplegar por aplicar una skill genérica. El usuario proporcionó google-services.json de su proyecto Firebase pablostify-8d47b; se guarda en androidApp y se excluye de Git/ZIP. La configuración de servicios en consola y Localise deben verificarse antes de afirmar que están conectados. No usar el google-services.json del profesor ni inventar credenciales.

Tema oscuro con acento rojo #EF394C. Español e inglés con recursos Compose. Ver `docs/REQUISITOS.md`, `docs/CONEXIONES.md` y `docs/VALIDACION.md` antes de afirmar que una integración fue verificada.

Validación local: `gradlew.bat :shared:testAndroidHostTest :androidApp:testDebugUnitTest :androidApp:assembleDebug`. Las pruebas instrumentadas requieren un dispositivo. No cambiar seguridad ni virtualización de Windows para iniciar un emulador.
