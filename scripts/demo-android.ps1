param([string]$Adb = "$env:LOCALAPPDATA/Android/Sdk/platform-tools/adb.exe")
$ErrorActionPreference='Stop'
$root=Split-Path $PSScriptRoot -Parent
$apk=Join-Path $root 'androidApp/build/outputs/apk/debug/androidApp-debug.apk'
if(-not (Test-Path $apk)) { throw 'Compila primero con .\gradlew.bat :androidApp:assembleDebug' }
& $Adb get-state
if($LASTEXITCODE -ne 0) { throw 'Conecta un Android con depuración USB o inicia un emulador en Android Studio.' }
& $Adb install -r $apk
if($LASTEXITCODE -ne 0) { throw 'Falló la instalación del APK' }
& $Adb shell am start -n org.ucb.pablostify/.MainActivity
