<!-- Archivo añadido por rogies.dev para aida, 2026-12-02. Licencia GPL-2.0. -->
# Navegación y UI

`P/` = `app/src/main/java/org/jellyfin/androidtv/`.

## Activities (`app/src/main/AndroidManifest.xml`)
- `ui/startup/StartupActivity.kt` es el launcher (`LEANBACK_LAUNCHER`, también SEARCH/VIEW). Cuando hay sesión pasa a `ui/browsing/MainActivity`.
- `ui/playback/ExternalPlayerActivity.kt`: se usa para los reproductores externos.

## Navegación entre fragments (casi toda la app)
- `P/ui/navigation/Destination.kt`: `Destination.Fragment(KClass, Bundle)` y el helper `fragmentDestination<T>{ args }`.
- `P/ui/navigation/Destinations.kt`: object con los destinos (home, search, libraryBrowser, itemDetails, liveTvGuide, videoPlayer, nextUp…).
  Los destinos de tipo activity están en `ActivityDestinations.kt`.
- `P/ui/navigation/NavigationRepository.kt`: `navigate` / `goBack` / `reset`, que emiten un `NavigationAction`.
  `MainActivity` los recoge y los aplica a `P/ui/browsing/DestinationFragmentView.kt` (contenedor propio con historial parcelable).
- **Pantalla nueva tipo fragment**: añade `fragmentDestination<MiFragment>{...}` a `Destinations` y llama a `navigationRepository.navigate(...)`.

## Navegación Compose (navigation3)
- `P/ui/navigation/router.kt` (`Router`, `ProvideRouter`, `RouterContent`, sobre `NavDisplay`).
  La restauración de foco está en `ui/navigation/focus/FocusRestorationNavEntryDecorator.kt`.
- Ajustes: `MainActivity` los muestra como overlay (`SettingsViewModel.show()`). Las rutas son strings en `P/ui/settings/routes.kt`
  (`object Routes` y el mapa `routes`). Las pantallas están en `P/ui/settings/screen/<área>/`.
- **Pantalla nueva de ajustes**: constante en `Routes` + entrada en `routes` + composable en `ui/settings/screen/...`.

## Leanback vs Compose
- **Leanback/View** (mucho Java): navegación de bibliotecas en `ui/browsing/` (`BrowseGridFragment.java`, `EnhancedBrowseFragment.java`…),
  filas de inicio en `ui/home/HomeRowsFragment.kt` + `HomeFragment*Row.kt`, detalle en `ui/itemdetail/FullDetailsFragment.java`,
  guía de TV en `ui/livetv/LiveTvGuideFragment.java`, presenters de tarjetas en `ui/presentation/`, layouts XML en `app/src/main/res/layout/`.
- **Compose**: todos los ajustes, búsqueda (`ui/search/`), el player nuevo (`ui/player/`), la selección de servidor, el salvapantallas
  (`ui/screensaver/`, `integration/dream/`) y la cabecera de `HomeFragment`. Varios fragments Java incrustan un `ComposeView`.
- Componentes Compose propios: `P/ui/base/` (`JellyfinTheme.kt`, `colorScheme.kt`, `typography.kt`, `button/`, `dialog/`, `form/`, `list/`, `popover/`).
  Componentes compartidos: `P/ui/composable/`.
- Módulo `design/`: solo tokens (`design/src/main/kotlin/Tokens.kt`, `token/ColorTokens.kt`, `SpaceTokens.kt`…). No tiene componentes.

## Para cambiar X, mira Y
- Tarjetas/pósters: `ui/presentation/CardPresenter.kt`, `ui/card/`.
- Filas de inicio: `ui/home/` (su configuración está en `ui/settings/screen/home/`).
- Acciones de teclas del mando sobre ítems: `util/KeyProcessor.java` (+`KeyProcessorHelper.kt`, registrado en `di/AppModule.kt`).
- Búsqueda: `ui/search/` (`SearchViewModel`, `SearchRepository`).
- Canales de Android TV / "seguir viendo": `integration/LeanbackChannelWorker.kt`, `integration/MediaContentProvider.kt`.
- Colores y tipografía: `design/src/main/kotlin/token/` y `ui/base/colorScheme.kt`.

## Trampas
- TV = navegación con D-pad: un cambio de UI debe probarse con el mando (foco inicial, restauración de foco al volver).
- Las animaciones y el foco de Leanback son frágiles. Toca lo mínimo en los fragments Java.
