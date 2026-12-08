<!-- Archivo añadido por rogies.dev para aida, 2026-12-02. Licencia GPL-2.0. -->
# AGENTS.md — aida (fork de jellyfin-androidtv)

## Propósito
- Fork personal de **jellyfin/jellyfin-androidtv** (upstream): cliente de Jellyfin para Android TV, en Kotlin con partes legacy en Java.
- Rama de trabajo: `main-fork`, basada en `release-0.20.z` de upstream. Remotos: `origin` = rogiesdev/aida, `upstream` = jellyfin/jellyfin-androidtv.
- Objetivo: añadir cambios propios **sin dificultar el rebase** sobre las nuevas versiones de upstream.

## Entorno
- JDK 21 (`.tools-versions`). AGP 9.5.3 y Kotlin 2.4.21; todas las versiones están en `gradle/libs.versions.toml`.
- compileSdk 37, targetSdk 36, minSdk 23. Gradle wrapper (`./gradlew`), toolchain Java 21.
- SDK de Jellyfin `org.jellyfin.sdk:jellyfin-core` (versión en el catálogo). `sdk.version` en `gradle.properties` cambia a `local`/`snapshot`/`unstable-snapshot`.

## Comandos
```bash
./gradlew assembleDebug                      # APK debug → app/build/outputs/apk/debug/
./gradlew test                               # todos los tests unitarios (lo mismo que CI)
./gradlew :app:testDebugUnitTest --tests "org.jellyfin.androidtv.ui.playback.VideoSpeedControllerTests"   # un test
./gradlew :preference:testDebugUnitTest
./gradlew detekt lint                        # lo mismo que CI
# Instalar en la TV (ADB por red activado en la TV):
adb connect <IP_TV>:5555
./gradlew installDebug                       # o: adb install -r app/build/outputs/apk/debug/*.apk
adb shell monkey -p dev.rogies.aida.debug -c android.intent.category.LEANBACK_LAUNCHER 1
adb logcat --pid=$(adb shell pidof dev.rogies.aida.debug)
# Verificar el APK sin instalar (id, etiqueta, idiomas, recursos); permitido en .claude/settings.local.json:
$ANDROID_HOME/build-tools/37.0.0/aapt2 dump badging app/build/outputs/apk/debug/aida-v*-debug.apk
$ANDROID_HOME/build-tools/37.0.0/aapt2 dump resources <apk> | grep -A6 "string/app_name"
```
- El APK debug usa el id `dev.rogies.aida.debug`, así que convive con la versión release.
- **detekt tiene `ignoreFailures=true`** (se aplica en la raíz y analiza todo el repo): un BUILD SUCCESSFUL no basta.
  Filtra la salida de consola por los archivos que tocaste, p. ej. `./gradlew detekt 2>&1 | grep -F -f <(git diff --name-only)`,
  y comprueba que no añades incidencias nuevas. No leas los informes de `build/`.
- lint tiene `abortOnError=false`. Las reglas están en `android-lint.xml`; `LogNotTimber` es error (usa Timber, nunca `android.util.Log`).
- Firma release: solo si están definidos `keystore.file`, `keystore.password`, `signing.key.alias` y `signing.key.password`
  (propiedades Gradle o variables `KEYSTORE_FILE`…). Versión: propiedad `jellyfin.version` / variable `JELLYFIN_VERSION` (ver `buildSrc/`).
  Las claves van en `~/.gradle/gradle.properties` (fuera del repo); el keystore no se versiona (`*.jks` está en .gitignore).
  Release: `./gradlew assembleRelease -Pjellyfin.version=X.Y.Z` → `aida-vX.Y.Z-release.apk`.

## Módulos
| Módulo | Contenido |
|---|---|
| `app/` | La aplicación. Código en `app/src/main/java/org/jellyfin/androidtv/` (en adelante `P/`) |
| `playback/core` | Motor de reproducción nuevo (cola, backend, plugins), sin dependencias de Jellyfin ni de ExoPlayer |
| `playback/jellyfin` | Plugin de Jellyfin: resolución de streams, reporte de sesión, segmentos, letras |
| `playback/media3/exoplayer`, `playback/media3/session` | Backend ExoPlayer y MediaSession/notificación |
| `preference/` | Abstracción de preferencias (`Preference`, `PreferenceStore`, migraciones) |
| `design/` | Solo tokens de diseño (colores, tipografía, espaciado) |
| `buildSrc/` | Helpers de versión y propiedades |

Los módulos fuera de `app/` usan `src/main/kotlin/` con carpetas planas: el paquete se declara en el archivo y no se refleja en la ruta.

## Para cambiar X, mira Y
- **DI (Koin)**: `P/di/`, con `AppModule`, `AuthModule`, `PlaybackModule`, `PreferenceModule`, `UtilsModule` y `AndroidModule`; arranca en `KoinInitializer.kt`.
- **Reproducción** (legacy y nueva, reproductores externos, códecs, subtítulos): `P/ui/playback/`, `P/ui/player/`, `playback/*`,
  `P/util/profile/deviceProfile.kt`. → Lee **`docs/ai/playback.md`** antes de tocar nada.
- **Navegación y pantallas** (Leanback/Compose, destinos, ajustes): `P/ui/navigation/`, `P/ui/settings/routes.kt`. → **`docs/ai/navigation-ui.md`**.
- **Login, servidores, sesión, cliente del SDK, preferencias**: `P/auth/`, `P/ui/startup/`, `P/preference/`. → **`docs/ai/auth-server.md`**.
- **Inicio (filas)**: `P/ui/home/` · **Detalle de ítem**: `P/ui/itemdetail/` · **Navegación de bibliotecas**: `P/ui/browsing/`.
- **Búsqueda**: `P/ui/search/` · **TV en directo**: `P/ui/livetv/` · **Salvapantallas**: `P/ui/screensaver/`, `P/integration/dream/`.
- **Canales de Android TV / watch next**: `P/integration/` · **Telemetría (ACRA)**: `P/telemetry/`.
- **Componentes y tema Compose**: `P/ui/base/`, `P/ui/composable/`, `design/`.
- **Textos de la UI**: `app/src/main/res/values/strings.xml` (solo el idioma base).
- **Identidad visible (nombre, iconos, logos, QR)**: overlay `app/src/fork/res/` (prioridad sobre `src/main/res`) y `P/fork/ForkIdentity.kt`.
  Para cambiar un gráfico o un texto de marca, añade un recurso con el **mismo nombre** en el overlay, sin editar `src/main/res`. → `docs/ai/identidad.md`.
- **Dependencias y versiones**: `gradle/libs.versions.toml`. **CI**: `.github/workflows/` (app-build, app-lint, app-test).

## Convenciones observadas
- Kotlin con **tabulaciones** (ancho 4), líneas de 140 caracteres como máximo, sin imports con comodín, con salto de línea final (`.editorconfig`).
- El código nuevo se escribe en Kotlin. Quedan unos 36 `.java` legacy (fragments Leanback, `PlaybackController`, `VideoManager`): no los reescribas sin motivo.
- Estado con ViewModel + `StateFlow`, corrutinas y Flow. No se usa LiveData ni RxJava.
- Inyección con Koin: `koinInject()` en Compose, `by inject()` / `by viewModel()` en clases Android. Las definiciones usan `single { }` / `viewModel { }`.
- UI nueva en Compose usando los componentes de `P/ui/base/` y el tema `JellyfinTheme`. Leanback se mantiene donde ya existe.
- Logs con Timber. Sin cabeceras de licencia en los archivos.
- Tests con Kotest (`FunSpec`) y MockK, en `app/src/test/kotlin/` y `preference/src/test/kotlin/` (carpetas planas). Nombres `*Tests.kt`. No hay androidTest.
- Commits con título corto en imperativo y sin prefijos: "Fix …", "Add …", "Update … to vX".
- detekt: `TODO`/`FIXME` permitidos y `STOPSHIP:` prohibido. Las funciones `@Composable` están exentas de FunctionNaming.

## Reglas para agentes
1. **Cambios mínimos y aislados.** Cada línea modificada en un archivo de upstream es un posible conflicto en el próximo rebase.
   - Si puedes, pon la lógica nueva en **archivos nuevos** (p. ej. un paquete `org.jellyfin.androidtv.fork.*` o un `PlayerService`/plugin nuevo)
     y deja en el código de upstream solo el punto de enganche (una línea en un módulo Koin, una entrada en `Destinations`/`routes`).
   - No reformatees, no reordenes imports y no renombres nada en archivos que no necesitas cambiar.
   - Evita tocar `playback/*`, `buildSrc/`, `gradle/` y los workflows: son del mantenedor upstream (CODEOWNERS) y cambian a menudo.
2. **Traducciones**: se gestionan con Weblate. No edites `app/src/main/res/values-*/`. Los strings nuevos van **solo** en `values/strings.xml`.
   Para los strings exclusivos del fork, prefiere un archivo aparte, `values/strings_fork.xml`, para no generar conflictos.
3. **Antes de dar algo por terminado**: `./gradlew assembleDebug detekt` sin errores y sin incidencias nuevas de detekt en tus archivos.
   Si tocaste lógica con tests, ejecuta también `./gradlew test`. Si no pudiste compilar o probar, dilo explícitamente.
4. Cambios de comportamiento en el vídeo: indica si afectan al player legacy, al nuevo o a ambos (ver `docs/ai/playback.md`).
5. No hagas commit, push ni rebase sin que el usuario lo pida.
6. **Todo cambio se hace en una rama propia y se cierra con `/fork-change`.** Ese comando añade los avisos GPL-2.0 §2a a los archivos y la entrada en
   `CHANGES-FORK.md`. No escribas esos avisos a mano. Además, anota en "Cambios del fork" (abajo) una línea breve con lo que un agente
   necesite saber: qué hace el cambio y qué puntos de enganche tocó en upstream.
7. No leas `build/`, `.gradle/` ni APKs. Para explorar, usa `docs/ai/` y los mapas de este archivo antes de hacer búsquedas amplias.

## Documentación por subsistema (léela solo cuando la necesites)
- `docs/ai/playback.md` — los dos stacks de reproducción, enrutado, plugins, device profile, reporte al servidor.
- `docs/ai/navigation-ui.md` — activities, Destinations/NavigationRepository, navigation3, ajustes, Leanback vs Compose.
- `docs/ai/auth-server.md` — arranque, ApiClient, servidores, login, sesión, almacenamiento de tokens, preferencias.
- `docs/ai/identidad.md` — inventario de la marca (qué se cambió, qué no y por qué), tamaños de imagen y cómo cambiar el applicationId.

## Cambios del fork
<!-- Formato: - **Nombre** — descripción breve. Archivos de upstream tocados: `ruta` (motivo). Archivos propios: `ruta`. -->
- **Configuración para agentes** — AGENTS.md, CLAUDE.md, `docs/ai/`, `.claude/` (settings y comandos), CHANGES-FORK.md y bloque Fork en `.gitignore`.
- **Identidad AIDA** — nombre AIDA, icono, banner, logo y QR mediante el overlay `app/src/fork/res`; `ClientInfo` e informes con `ForkIdentity`;
  atribución a upstream en "Acerca de"; APK `aida-v*`. Archivos de upstream tocados: `app/build.gradle.kts` (sourceSets y archivesName),
  `AppModule.kt`, `TelemetryService.kt`, `deviceProfileReport.kt`, `SelectServerFragment.kt`, `SettingsAboutScreen.kt` (literales → `ForkIdentity`),
  `fastlane/metadata/android/{en-US,es}`. Archivos propios: `app/src/fork/res/**`, `P/fork/*.kt`, `README-FORK.md`.
  applicationId `dev.rogies.aida` (el `namespace` no cambia). El source set debug usa **solo** `src/fork/res`. `localeFilters` deja solo español en el APK.
  QR → https://rogies.dev/aq0, con el texto `login_help_description` sobrescrito en el overlay (`values` + 4 variantes `es`).
  La atribución "Basado en…" de "Acerca de" es intencionadamente discreta (alfa 0.06) y no se puede enfocar: no la "arregles".
  Los textos que mencionan Jellyfin se dejan a propósito: la UI se simplificará más adelante.
