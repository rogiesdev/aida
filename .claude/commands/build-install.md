---
description: Compila el APK debug, lo instala por adb en la TV y resume los errores
argument-hint: "[serial-adb opcional, p.ej. 192.168.1.50:5555]"
allowed-tools: Bash(./gradlew:*), Bash(adb:*)
---
<!-- Archivo añadido por rogies.dev para aida, 2026-12-02. Licencia GPL-2.0. -->

Compila e instala la build debug en el dispositivo Android TV.

1. Si se pasó `$ARGUMENTS`, úsalo como serial: exporta `ANDROID_SERIAL=$ARGUMENTS` en cada comando
   (si parece `IP:puerto` y no aparece en `adb devices`, ejecuta antes `adb connect $ARGUMENTS`).
   Sin argumento, ejecuta `adb devices` y, si hay más de un dispositivo, pregunta cuál usar.
2. Ejecuta `./gradlew assembleDebug --console=plain -q 2>&1 | tail -n 80`.
   - Si falla, NO sigas. Resume los errores agrupados por archivo: `ruta:línea — mensaje` (solo líneas `e:` / `error:`
     y el `What went wrong` de Gradle), máximo ~15 entradas, y propón la causa probable. No leas nada bajo `build/`.
3. Si compila, ejecuta `./gradlew installDebug --console=plain -q 2>&1 | tail -n 30`.
   - Errores típicos: `INSTALL_FAILED_UPDATE_INCOMPATIBLE` (firma distinta → sugerir
     `adb uninstall org.jellyfin.androidtv.debug`, pedir confirmación antes), dispositivo `unauthorized`/`offline`.
4. Si se instaló, lánzala: `adb shell monkey -p org.jellyfin.androidtv.debug -c android.intent.category.LEANBACK_LAUNCHER 1`.
5. Resultado final en ≤5 líneas: compilación OK/KO, instalación OK/KO, dispositivo, y siguiente paso si algo falló.
