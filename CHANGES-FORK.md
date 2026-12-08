# CHANGES-FORK — aida

Este proyecto es un trabajo derivado de **jellyfin-androidtv** (https://github.com/jellyfin/jellyfin-androidtv),
distribuido bajo la **GNU General Public License v2.0** (GPL-2.0). Se conserva el archivo [LICENSE](LICENSE) original,
y este fork se distribuye bajo la misma licencia.

Según la sección 2a de la GPL-2.0, cada archivo modificado lleva un aviso visible con quién lo cambió y la fecha.
Este registro detalla cada cambio y cada versión distribuida.

- **Fork:** aida
- **Mantenido por:** rogies.dev
- **Base upstream:** v0.20.1 (`release-0.20.z`)

## Registro de cambios

<!--
Entradas generadas por /fork-change, la más reciente arriba. Formato:

### AAAA-MM-DD — <descripción>  [tag: fork-vX.Y.Z]
- **Rama:** <rama>
- **Base upstream:** <git describe --tags upstream/release-0.20.z>
- **Añadidos:** `ruta`, …
- **Modificados:** `ruta`, …
- **Eliminados:** `ruta`, …
-->

### 2026-12-07 — Identidad visible AIDA: nombre, iconos, banner, logo, QR, applicationId e idioma español
- **Rama:** start-fork/aida
- **Base upstream:** v0.20.1
- **Añadidos:** `README-FORK.md`, `docs/ai/identidad.md`,
  `app/src/main/java/org/jellyfin/androidtv/fork/ForkIdentity.kt`, `app/src/main/java/org/jellyfin/androidtv/fork/ForkAboutItem.kt`,
  overlay `app/src/fork/res/`: `values/strings.xml`, `values/logo.xml`, `values-es/strings.xml`, `values-es-rAR/strings.xml`,
  `values-es-rMX/strings.xml`, `values-b+es+419/strings.xml`, `xml/backup_rules.xml`, `xml/backup_content.xml`,
  `drawable/{app_logo,app_icon_background,app_icon_foreground,app_icon_foreground_monochrome,app_banner_background,app_banner_foreground,ic_jellyfin}.xml`,
  `drawable-v24/app_logo.xml`, `drawable{,-xhdpi,-xxhdpi,-xxxhdpi}/qr_jellyfin_docs.png`,
  `mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/app_icon.png`, `mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/app_banner.png`
- **Modificados:** `app/build.gradle.kts` (applicationId `dev.rogies.aida`, overlay en sourceSets, `localeFilters` solo español, APK `aida-v*`),
  `app/src/main/java/org/jellyfin/androidtv/di/AppModule.kt`, `.../telemetry/TelemetryService.kt`, `.../util/profile/deviceProfileReport.kt`,
  `.../ui/settings/screen/about/SettingsAboutScreen.kt`, `.../ui/startup/fragment/SelectServerFragment.kt`,
  `AGENTS.md`, `.claude/commands/build-install.md`, `.claude/commands/fork-change.md`,
  `fastlane/metadata/android/{en-US,es}/{title,short_description}.txt`, `fastlane/metadata/android/en-US/images/{icon,featureGraphic,tvBanner}.png`
- **Eliminados:** `fastlane/metadata/android/en-US/images/tvScreenshots/{1,2,3}.png`, `fastlane/metadata/android/en-US/images/phoneScreenshots/{1,2,3}.png`

### 2026-12-02 — Configuración inicial para agentes de IA, registro GPL y .gitignore del fork
- **Rama:** start-fork/aida
- **Base upstream:** v0.20.1
- **Añadidos:** `AGENTS.md`, `CLAUDE.md`, `CHANGES-FORK.md`, `docs/ai/playback.md`, `docs/ai/navigation-ui.md`, `docs/ai/auth-server.md`,
  `.claude/settings.json`, `.claude/commands/build-install.md`, `.claude/commands/sync-upstream.md`, `.claude/commands/fork-change.md`
- **Modificados:** `.gitignore`
