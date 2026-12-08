<!-- Archivo añadido por rogies.dev para aida, 2026-12-07. Licencia GPL-2.0. -->
# Identidad visible del fork: inventario y estado

## Estado (fase 2 aplicada, 2026-12-07)
Valores: `<NOMBRE>` = **AIDA**, nombre corto = **aida**, `<DESCRIPCION>` = **Tu SmarTV con todo el contenido de TV**. `<APP_ID>` = **dev.rogies.aida** (debug: `dev.rogies.aida.debug`); `namespace` sigue siendo `org.jellyfin.androidtv`.

| Hecho | Dónde |
|---|---|
| Overlay de recursos registrado en los source sets debug y release | `app/build.gradle.kts` (bloque `sourceSets`) |
| Nombre del launcher: AIDA / AIDA Debug | `app/src/fork/res/values/strings.xml` |
| Icono (adaptativo + PNG), banner de TV, logotipo (splash, barra de inicio, salvapantallas), icono de "Acerca de", QR de ayuda (PNG en 4 densidades) | `app/src/fork/res/{drawable,drawable-v24,drawable-*dpi,mipmap-*}/` (mismos nombres que en upstream) |
| Constantes de identidad | `P/fork/ForkIdentity.kt` |
| "Acerca de": versión de AIDA + atribución "Basado en Jellyfin for Android TV · GPL-2.0" (C10): discreta (blanco al 6 % de opacidad), no enfocable ni pulsable. El alfa se ajusta en `ForkAboutItem.kt` | `SettingsAboutScreen.kt` → `P/fork/ForkAboutItem.kt` |
| Versión en la selección de servidor, `ClientInfo`, cabecera de ACRA, informes de fallos y de capacidades | `SelectServerFragment.kt`, `AppModule.kt`, `TelemetryService.kt`, `deviceProfileReport.kt` |
| APK `aida-v<versión>-<tipo>.apk` (C7) | `app/build.gradle.kts` (`archivesName`) |
| applicationId `dev.rogies.aida`; resValues de las autoridades a partir de `applicationId` | `app/build.gradle.kts` |
| Reglas de backup con el nuevo nombre de preferencias | `app/src/fork/res/xml/backup_rules.xml`, `backup_content.xml` (copias del overlay) |
| Colores del logo (`logo.xml`) también en debug: el source set debug usa **solo** `src/fork/res` (sustituye a `src/debug/res`) | `app/build.gradle.kts`, `app/src/fork/res/values/logo.xml` |
| Solo español en el APK (`localeFilters`); el inglés de `values/` queda como idioma por defecto | `app/build.gradle.kts` |
| Capturas de fastlane eliminadas | `fastlane/metadata/android/en-US/images/{tv,phone}Screenshots/` |
| Tienda: título y descripción corta (en-US y es); icon, featureGraphic y tvBanner (en-US) | `fastlane/metadata/android/` |
| README propio (C8-a) | `README-FORK.md` |

No se cambiaron, por decisión: etiquetas y textos que mencionan Jellyfin (se simplificarán o eliminarán con la UI y las traducciones), colores del tema (C6).
El QR apunta a https://rogies.dev/aq0. `login_help_description` → "Escanea el código QR para más información." (overlay en `values`, en inglés, y `values-es`, `-es-rAR`, `-es-rMX`, `-b+es+419`).
Verificación del APK: `aapt2 dump badging|resources|xmltree` (regla local en `.claude/settings.local.json`).
**Atención al rebasar:** si upstream añade recursos en `app/src/debug/res`, la build debug los ignorará (el source set debug usa solo `src/fork/res`).
Si upstream cambia `res/xml/backup_*.xml`, actualiza también las copias del overlay.

---

Inventario original (fase 1). Valores que estaban pendientes: `<NOMBRE>`, `<APP_ID>` (p. ej. `ar.tudominio.tv`), `<DESCRIPCION>`.
`P/` = `app/src/main/java/org/jellyfin/androidtv/` · `res/` = `app/src/main/res/` · base upstream v0.20.1.

## Estrategia recomendada para minimizar conflictos al rebasar: overlay de recursos
Android da prioridad a los recursos de un source set de tipo de build (`src/debug`, `src/release`) sobre los de `src/main`.
Con un solo bloque en `app/build.gradle.kts`:
```kotlin
sourceSets {
	getByName("debug").res.srcDir("src/fork/res")
	getByName("release").res.srcDir("src/fork/res")
}
```
todos los strings, iconos, banners y logos del fork pueden ir en `app/src/fork/res/` **sin editar ningún archivo de `res/` de upstream**,
traducciones incluidas. Ojo: `src/debug/res/values/logo.xml` ya existe. Si el fork redefine colores de `logo.xml`, debe hacerlo solo en
`src/fork/res`, porque definir el mismo recurso en dos carpetas del mismo source set (`debug`) daría un error de duplicado.
→ Las propuestas de las tablas suponen este overlay ("overlay" = mismo nombre de recurso en `app/src/fork/res/…`).

---

## A) CAMBIAR — identidad visible

### A1. Identificadores (`app/build.gradle.kts`)
| Ruta:línea | Actual | Propuesta |
|---|---|---|
| `app/build.gradle.kts:17` | `applicationId = namespace` | `applicationId = "<APP_ID>"`. **Mantener** `namespace = "org.jellyfin.androidtv"` (:9), que define el paquete de `R` y de `BuildConfig` |
| `app/build.gradle.kts:75` | `applicationIdSuffix = ".debug"` | Sin cambios → `<APP_ID>.debug` |
| `app/build.gradle.kts:61-63`, `:78-80` | resValues `app_id`, `app_search_suggest_authority`, `app_search_suggest_intent_data` construidos con `namespace` | Construirlos con `applicationId`. Si siguen usando `namespace`, la autoridad del buscador no coincidiría con la del manifest (`${applicationId}.content`) y fallaría la instalación o la búsqueda global |
| `res/xml/backup_rules.xml:12,15,34,37`, `res/xml/backup_content.xml:11,14` | `org.jellyfin.androidtv_preferences` y `org.jellyfin.androidtv.debug_preferences` escritos a mano | `<APP_ID>_preferences` y `<APP_ID>.debug_preferences`. Si no, las preferencias quedan fuera de las reglas de backup |
| `app/build.gradle.kts:100` | APK `jellyfin-androidtv-v<versión>` | Opcional: `<nombre-corto>-v<versión>`. No lo ve el usuario de la TV (ver C) |

Lo que ya se deriva solo y no hay que tocar: autoridades del manifest (`${applicationId}.…`, AndroidManifest.xml:74, 91, 97),
`MediaContentProvider.kt:36` e `ImageProvider.kt:101` (usan `BuildConfig.APPLICATION_ID`).
**Efecto:** se instala como una app distinta, que convive con Jellyfin oficial. Desde la app oficial no se migran datos (servidores, sesión, ajustes).

### A2. Nombre de la app y textos que presentan la app como "Jellyfin"
`app_name_release` y `app_name_debug` tienen `translatable="false"` y **ninguna** carpeta `values-*` los redefine: basta con cambiarlos en un solo sitio.

| Ruta:línea | Clave / literal | Actual | Propuesta | Traducciones con "Jellyfin" |
|---|---|---|---|---|
| `res/values/strings.xml:3` | `app_name_release` | Jellyfin | `<NOMBRE>` (overlay) | 0 |
| `res/values/strings.xml:4` | `app_name_debug` | Jellyfin Debug | `<NOMBRE> Debug` (overlay) | 0 |
| `strings.xml:378` | `no_network_permissions` | Jellyfin requires network permissions… | `<NOMBRE> requires…` | 49 |
| `strings.xml:381` | `welcome_title` | Welcome to Jellyfin! | Welcome to `<NOMBRE>`! | 51 |
| `strings.xml:415` | `licenses_link_description` | …used by the Jellyfin app | …used by the `<NOMBRE>` app | 49 |
| `strings.xml:438` | `tv_provider_enabled_description` | Show Jellyfin channels and recommendations… | Show `<NOMBRE>` channels… | 26 |
| `strings.xml:439` | `searchable_hint` | Search Jellyfin | Search `<NOMBRE>` (pista de la búsqueda del sistema) | 49 |
| `strings.xml:509` | `app_notification_beta` | …the Jellyfin beta program | Adaptar o dejar (ver C) | 12 |
| `strings.xml:518` | `pref_screensaver_inapp_enabled_description` | Show the Jellyfin screensaver… | Show the `<NOMBRE>` screensaver… | 46 |
| `P/ui/settings/screen/about/SettingsAboutScreen.kt:39` | literal | "Jellyfin app version" | "`<NOMBRE>` app version" (o un string nuevo `fork_about_version` en el overlay) | — |
| `SettingsAboutScreen.kt:40` | literal | "jellyfin-androidtv ${VERSION_NAME} ${BUILD_TYPE}" | "`<nombre-corto>` ${VERSION_NAME}…" | — |
| `P/ui/startup/fragment/SelectServerFragment.kt:203` | literal | "jellyfin-androidtv ${VERSION_NAME} ${BUILD_TYPE}" | Igual que la anterior | — |

Las traducciones de estas claves (unas 50 carpetas cada una) también dicen "Jellyfin": **ver la decisión en C1**.

### A3. Gráficos
Propuesta: reemplazarlos con el **mismo nombre** en `app/src/fork/res/<misma carpeta>/` (overlay). No hace falta tocar el manifest ni el código.

| Recurso | Formato actual | Dónde se ve | Qué tendrás que proveer |
|---|---|---|---|
| `res/mipmap-anydpi-v26/app_icon.xml` | adaptive-icon (bg + fg + monochrome) | launcher, ajustes del sistema (API 26+) | Nada si reemplazas las 3 capas de abajo |
| `res/drawable/app_icon_background.xml` | vector 108×108dp (#000B25) | capa de fondo del icono adaptativo | Vector o PNG de **108×108dp** (sin texto). En PNG: 108/162/216/324/432 px en `drawable-mdpi…xxxhdpi` |
| `res/drawable/app_icon_foreground.xml` | vector 108×108dp | capa frontal del icono adaptativo; **también** el icono pequeño de la notificación de reproducción (`PlaybackModule.kt:90`) y `placeholder_icon.xml` (errores de imagen en canales y búsqueda) | Vector de **108×108dp** con el logo dentro de la zona segura central de 66dp. Debe verse bien como silueta, porque la notificación lo pinta monocromo |
| `res/drawable/app_icon_foreground_monochrome.xml` | vector 108×108dp blanco | icono temático (Android 13+) | Vector de 108×108dp de un solo color (blanco) |
| `res/mipmap-{m,h,xh,xxh,xxxh}dpi/app_icon.png` | PNG 80/120/160/240/320 px | launcher en API <26; canal Leanback (80dp), icono del buscador (`searchable.xml:4`), icono de respaldo en ajustes de reproducción | PNG cuadrados de **80, 120, 160, 240 y 320 px** |
| `res/mipmap-{m,h,xh,xxh,xxxh}dpi/app_banner.png` | PNG 160×90 … 640×360 | **banner de Android TV** (`android:banner`, AndroidManifest.xml:49) | PNG **160×90, 240×135, 320×180 (obligatorio, xhdpi), 480×270 y 640×360**, con el nombre de la app legible |
| `res/drawable/app_banner.xml` (+`app_banner_background.xml`, `app_banner_foreground.xml`, vectores de 320×180dp) | layer-list | solo vista previa del IDE (`tools:srcCompat` en view_row_details.xml:215) | Opcional |
| `res/drawable-v24/app_logo.xml` (colores de `@color/logo_gradient_*`) y `res/drawable/app_logo.xml` | vector 252×72dp (logotipo horizontal) | **splash** (`SplashFragment.kt:48`, 400dp de ancho), **barra de inicio de sesión y selección de servidor** (`Toolbar.kt:29`), **salvapantallas** (`DreamContentLogo.kt:25`, sobre fondo negro) | Vector de **252×72dp** (proporción 3,5:1), legible sobre fondo oscuro. Hay que reemplazar **ambos** archivos (o solo `drawable-v24`, ya que minSdk es 23 y la variante v24 se usa en casi todos los dispositivos) |
| `res/drawable/ic_jellyfin.xml` | vector 24×24dp blanco | icono de "Acerca de" en ajustes (`SettingsMainScreen.kt:79`, `SettingsAuthenticationScreen.kt:131`, `SettingsAboutScreen.kt:42`) | Vector de **24×24dp** de un solo color (blanco) |

### A4. Identidad enviada al servidor
| Ruta:línea | Actual | Propuesta |
|---|---|---|
| `P/di/AppModule.kt:89-93` | `ClientInfo("Jellyfin for Android TV"[+" (debug)"], VERSION_NAME)` | `"<NOMBRE>"` (+" (debug)"). Aparece en el Dashboard del servidor (Dispositivos, Actividad). El código no compara este nombre en ningún sitio |
| `P/telemetry/TelemetryService.kt:72` | igual (cabecera Authorization de ACRA) | El mismo valor. Conviene una constante compartida para no repetirlo |
| `TelemetryService.kt:100,102` y `P/util/profile/deviceProfileReport.kt:68,70` | `client: Jellyfin for Android TV`, `client_repository: https://github.com/jellyfin/jellyfin-androidtv` | `client: <NOMBRE>`, `client_repository: https://github.com/rogiesdev/aida`. Los informes de fallos llegarían a quien mantiene el fork, no a upstream |

User-Agent: no hay ninguno propio. ExoPlayer, Coil y el SDK usan el `OkHttpFactory` del SDK, que lo construye a partir de `ClientInfo`, así que cambia solo con A4.

### A5. Metadata de tienda (`fastlane/metadata/android/`)
| Ruta | Actual | Propuesta |
|---|---|---|
| `*/title.txt` (54 idiomas) | "Jellyfin for Android TV", "Jellyfin para Android TV"… | `<NOMBRE>`. Basta con `en-US` y `es`, y borrar o ignorar el resto (ver C) |
| `*/short_description.txt` (54) | "Television client for Jellyfin, the free software media system" | `<DESCRIPCION>` (puede seguir mencionando el servidor Jellyfin de forma descriptiva) |
| `*/full_description.txt` (53), `*/changelogs/default.txt` (53) | textos de upstream | Textos propios |
| `en-US/images/icon.png` | 512×512 | PNG de **512×512** |
| `en-US/images/featureGraphic.png` | 1024×500 | PNG de **1024×500** |
| `en-US/images/tvBanner.png` | 1280×720 | PNG de **1280×720** |
| `en-US/images/tvScreenshots/1-3.png`, `phoneScreenshots/1-3.png` | 1920×1080 | Capturas propias de **1920×1080** |

---

## B) NO TOCAR
| Qué | Dónde | Motivo |
|---|---|---|
| Paquetes `org.jellyfin.*`, `namespace` de cada módulo, nombres de clase (`JellyfinApplication`, initializers del manifest, FQN en layouts) | ~3.900 líneas `package`/`import` en ~600 archivos; `app/build.gradle.kts:9`; `*/build.gradle.kts` | No son visibles. Renombrarlos haría imposible el rebase con upstream |
| Nombres de recursos con "jellyfin" (`Theme.Jellyfin`, `JellyfinTheme`, `jellyfin_button*.xml`, `jellyfin_blue`/`jellyfin_purple` como nombres) | `res/values/*.xml`, `res/drawable/` | Son identificadores internos y no se ven |
| SDK y API de Jellyfin | `gradle/libs.versions.toml` (`org.jellyfin.sdk`), `settings.gradle.kts:32-38`, llamadas `*Api` | Es la funcionalidad de la app |
| Clave de preferencias en el servidor `app = "jellyfin-androidtv"` | `P/preference/store/DisplayPreferencesStore.kt:20` | No es visible. Cambiarla hace que se pierdan las preferencias de visualización ya guardadas en el servidor |
| Nombre del device profile `"AndroidTV-Default"` | `P/util/profile/deviceProfile.kt:179` | No lleva marca. Es un identificador técnico para el servidor |
| `LICENSE`, avisos de copyright y atribución, pantalla de licencias (AboutLibraries) | `LICENSE`, `SettingsLicense*Screen.kt` | Lo exige la GPL-2.0. Conservar la atribución a Jellyfin |
| Textos sobre el **servidor** o el ecosistema Jellyfin | `strings.xml:488` (`login_quickconnect_step_1`), `:497` (`server_unsupported_notification`), `:506` (`crash_report_toast`), `:507` (`server_setup_incomplete`), `:578` (`pref_report_device_profile_summary`), `:580` (`pref_report_device_profile_failure`) | Uso descriptivo legítimo: el servidor es Jellyfin |
| Nombres de respaldo del servidor `"Jellyfin"` / `"Jellyfin Server"` | `P/ui/startup/fragment/UserLoginFragment.kt:78`, `P/auth/repository/ServerRepository.kt:149,157` | Se refieren al servidor |
| URLs técnicas y comentarios | APIs de reproductores externos, `TrailerUtils.kt:11`, `jellyfin.local/query.mp4` (`ExternalAppRepository.kt:19`, nunca se muestra), enlaces en comentarios | No se muestran como soporte de la app |
| `buildSrc` (`jellyfin.version`), workflows, `CODEOWNERS`, `renovate.json` | — | Infraestructura de build. No es identidad visible |

---

## C) DUDOSOS
| # | Caso | Opciones |
|---|---|---|
| C1 | **Traducciones de las claves de A2** (unas 50 carpetas `values-*` por clave). Contradice la regla de AGENTS.md "no tocar traducciones" | **a) Recomendada:** overlay `app/src/fork/res/values-*/strings.xml` solo con esas claves, para los idiomas que te importen (p. ej. `values/` + `values-es` + `values-b+es+419`). En los demás idiomas seguiría saliendo "Jellyfin" en esos textos, aunque el nombre de la app cambia en todos. **b)** Overlay para los ~50 idiomas, sustituyendo "Jellyfin" por `<NOMBRE>` con un script: sin conflictos de Weblate, pero hay que regenerarlo cuando upstream cambie esos textos. **c)** Editar `res/values-*` directamente: conflictos seguros en cada rebase. No recomendada |
| C2 | `login_help_description` (`strings.xml:365`) + `qr_jellyfin_docs.xml` (QR vectorial de 200×200dp en `ConnectHelpAlertFragment.kt:95`) | Explica que hace falta un servidor y enlaza a docs.jellyfin.org. **a)** Mantener: es documentación del servidor, uso descriptivo. **b)** Cambiar a "`<NOMBRE>` requires a Jellyfin server…" y dejar el QR. **c)** Una URL de ayuda propia, con un QR nuevo (vector o PNG de 200×200dp) |
| C3 | `playback_video_player_external_empty` (`strings.xml:619`) "…that can open Jellyfin videos" | El contenido viene del servidor Jellyfin (B), pero la frase suena a marca de la app. Lo más probable es mantenerlo |
| C4 | `app_notification_beta` (`strings.xml:509`) "Jellyfin beta program" | Solo aparece en builds beta de upstream. **a)** Mantener (el fork no tiene programa beta). **b)** Adaptar si distribuyes betas |
| C5 | Traducciones que añaden "Jellyfin" donde el inglés no lo tiene: `values-ja/strings.xml:496` (`pref_about_title`), `values-ko/strings.xml:299` (`who_is_watching`) | Solo afecta a japonés y coreano. Incluirlas en el overlay si haces C1-b |
| C6 | Colores de marca: `res/values/logo.xml` (degradado #AA5CC3→#00A4DC, fondo #000B25), `src/debug/res/values/logo.xml`, `colors.xml:3-4` (`jellyfin_blue` como `colorAccent` en `theme_jellyfin.xml`). Los vectores del icono y del banner llevan los colores escritos a mano | **a)** Mantener (la funcionalidad no cambia y el acento azul es parte del tema). **b)** Cambiar solo los colores del logo con overlay de `logo.xml`. **c)** Cambiar también `jellyfin_blue`, lo que cambia el color de acento de toda la UI. Es un rediseño y va más allá de la identidad |
| C7 | Nombre del APK (`app/build.gradle.kts:100`) | Solo es el nombre del archivo generado. Cambiarlo toca una línea más de upstream. Opcional |
| C8 | `README.md` (logo, badges y enlaces a Jellyfin, Play Store y F-Droid con `org.jellyfin.androidtv`) | Lo ve quien visita el repositorio, no el usuario de la TV. **a)** Mantenerlo y añadir `README-FORK.md`. **b)** Añadir arriba un aviso de 2 líneas ("Fork de… no oficial"): cambio mínimo y honesto. **c)** Reescribirlo: conflictos al rebasar |
| C9 | Idiomas de fastlane que no se van a mantener (52 de 54) | **a)** Borrarlos (conflictos si upstream los cambia; resolver siempre con "borrado"). **b)** Mantenerlos tal cual: seguirían diciendo "Jellyfin" si se publica en F-Droid |
| C10 | La pantalla "Acerca de" no muestra que la app es un fork de Jellyfin ni la licencia GPL de la app | Sugerencia, no obligatoria: añadir una línea "Basado en Jellyfin for Android TV (GPL-2.0)", lo que refuerza el uso legítimo de la marca. Es funcionalidad nueva, no un simple cambio de identidad |

---

## Resumen por categoría
| Categoría | Archivos |
|---|---|
| **A – cambiar** | **38**: `app/build.gradle.kts`, `backup_rules.xml`, `backup_content.xml`, `res/values/strings.xml` (vía overlay), `SettingsAboutScreen.kt`, `SelectServerFragment.kt`, `AppModule.kt`, `TelemetryService.kt`, `deviceProfileReport.kt`; gráficos: 1 adaptive-icon + 3 capas + 5 `app_icon.png` + 5 `app_banner.png` + 2 `app_logo.xml` + `ic_jellyfin.xml` (17); fastlane: 2 textos (`title`, `short_description`) en los idiomas que mantengas + 7 imágenes `en-US` (9 como mínimo) |
| **B – no tocar** | ~600 archivos fuente (paquetes e imports) + unos 15 archivos con nombres o recursos técnicos, SDK, LICENSE y textos sobre el servidor |
| **C – dudosos** | 10 casos: ~50 carpetas `values-*` (C1, C5), `strings.xml` (3 claves: C2-C4), `qr_jellyfin_docs.xml`, `logo.xml` ×2 + `colors.xml`, `app/build.gradle.kts:100`, `README.md`, 52 idiomas de fastlane, pantalla Acerca de |

### Antes de la fase 2 tienes que decidir
1. Valores de `<NOMBRE>`, `<APP_ID>` y `<DESCRIPCION>` (también un nombre corto en minúsculas para la versión y el APK).
2. ¿Usar el overlay `app/src/fork/res`? (recomendado)
3. Una opción para cada caso C1–C10 (si no dices nada, en la fase 2 se usan los valores por defecto: C1-a con `es`, C2-b, C3-a, C4-a, C6-a, C7 sin cambio, C8-b, C9-b, C10 no).
