<!-- Archivo añadido por rogies.dev para aida, 2026-12-02. Licencia GPL-2.0. -->
# Playback

Rutas relativas a la raíz. `app/…/` = `app/src/main/java/org/jellyfin/androidtv/`.
Los módulos `playback/*` tienen el código en `src/main/kotlin/` (carpetas planas, sin ruta de paquete) con paquete `org.jellyfin.playback.*` (CODEOWNERS: mantenedor upstream → cambios aquí = alto riesgo de conflicto).

## Hay dos stacks
| | Legacy (vídeo por defecto) | Nuevo ("rewrite") |
|---|---|---|
| Motor | `app/…/ui/playback/PlaybackController.java` + `VideoManager.java` (ExoPlayer propio) | `playback/core` `PlaybackManager` + plugins |
| UI | `CustomPlaybackOverlayFragment.java`, Leanback en `ui/playback/overlay/` | Compose en `ui/player/video/`, `ui/player/base/` |
| Reporte al servidor | `util/apiclient/ReportingHelper.kt` | `playback/jellyfin/.../playsession/PlaySessionService.kt` |

- El vídeo usa el stack nuevo solo si `UserPreferences.playbackRewriteVideoEnabled` (clave `"playback_new"`, por defecto false).
  El selector está en `ui/settings/screen/playback/SettingsPlaybackPlayerScreen.kt` (la opción "nuevo" solo se ve si ya está activa o en build DEVELOPMENT).
- **El audio siempre usa el stack nuevo**: `ui/playback/MediaManager.kt` → `ui/playback/rewrite/RewriteMediaManager.kt`.

## Enrutado: `app/…/ui/playback/PlaybackLauncher.kt`
1. Audio → `MediaManager.playNow` + `Destinations.nowPlaying` (`AudioNowPlayingFragment.java`).
2. `useExternalPlayer` → `ActivityDestinations.externalPlayer` (`ExternalPlayerActivity.kt`).
3. `playbackRewriteVideoEnabled` → `Destinations.videoPlayerNew`.
4. Si no, `Destinations.videoPlayer` (legacy). Ojo: `nextup/NextUpFragment` siempre va a la legacy.

## Módulos `playback/*`
- **core**: el motor; no conoce Jellyfin ni ExoPlayer. `PlaybackManager.kt` (se crea con `playbackManager(context){ install(...) }`), `PlayerState.kt`.
  - `plugin/PlaybackPlugin.kt`: un plugin aporta un `PlayerBackend`, varios `PlayerService` o un `MediaStreamResolver`.
  - `backend/` (interfaz del reproductor), `queue/` (`QueueService`, suppliers, orden/shuffle), `mediastream/` (`MediaStreamService`, resolver),
    `element/` (metadatos tipados de cada entrada de la cola), `model/`, `timedevent/`, `ui/PlayerSurfaceView.kt`.
- **jellyfin**: `JellyfinPlugin.kt`.
  - `mediastream/JellyfinMediaStreamResolver.kt`: llama a PlaybackInfo con el device profile y decide entre direct play, remux o transcode.
  - `playsession/PlaySessionService.kt` (start/progress/stop) y `PlaySessionSocketService.kt` (control remoto por websocket).
  - `mediasegment/MediaSegmentService.kt` (saltar intro), `lyrics/`, suppliers de cola en `queue/` (álbum, instant mix, episodio).
- **media3/exoplayer**: `ExoPlayerPlugin.kt` → `ExoPlayerBackend.kt` (también libass), opciones en `ExoPlayerOptions.kt`, mapeos de códecs en `mapping/`,
  comprobación de capacidades en `support/`.
- **media3/session**: `MediaSessionService.kt`, `AndroidMediaService.kt` (servicio + notificación), `MediaSessionPlayer.kt`.

Flujo: `QueueService` → `MediaStreamService` → `JellyfinMediaStreamResolver` → `ExoPlayerBackend`. Los demás `PlayerService` observan `PlayerState`.

## DI
`app/…/di/PlaybackModule.kt`:
- `createPlaybackManager()` instala los plugins exoPlayer, media3Session y jellyfin.
- También registra el `PlaybackManager` legacy (alias `LegacyPlaybackManager`), `VideoQueueManager`, `MediaManager` y `PlaybackLauncher`.

## Para cambiar X, mira Y
- Códecs y direct play / transcode: `app/…/util/profile/deviceProfile.kt` (`createDeviceProfile`), `util/profile/codec/`, `constant/Codec.kt`, `constant/QualityProfiles.kt`.
- Passthrough de AC3/EAC3/DTS/TrueHD: prefs `bitstream*`, `audioBehaviour`; la lógica está en `deviceProfile.kt`.
- Subtítulos ASS: pref `assDirectPlay` (clave `"libass_enabled"`). Se usa en `VideoManager.java`, `PlaybackControllerHelper.kt`, `deviceProfile.kt` y `ExoPlayerOptions.enableLibass`.
- Reproductores externos (Vimu, MX, VLC, mpv): `app/…/ui/playback/external/*ExternalPlayerApi.kt`, `data/repository/ExternalAppRepository.kt`.
- Controles del player legacy: `ui/playback/overlay/` (las acciones están en `overlay/action/`). Next up / "¿sigues viendo?": `ui/playback/nextup/`, `stillwatching/`.
- Velocidad y calidad: `ui/playback/VideoSpeedController.kt` (tiene test), `VideoQualityController.kt`.
- Pantallas de ajustes de reproducción: `app/…/ui/settings/screen/playback/`.

## Trampas
- Un cambio de comportamiento de vídeo suele necesitarse **en ambos stacks**. Pregunta o indica a cuál afecta.
- El reporte al servidor está duplicado (ReportingHelper / PlaySessionService). Revisa los dos.
- Para extender el stack nuevo, prefiere un `PlayerService` o un plugin nuevo antes que editar `playback/core` (menos conflictos al rebasar).
