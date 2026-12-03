<!-- Archivo añadido por rogies.dev para aida, 2026-12-02. Licencia GPL-2.0. -->
# Auth, servidor y SDK de Jellyfin

`P/` = `app/src/main/java/org/jellyfin/androidtv/`.

## Arranque
`androidx.startup` (InitializationProvider en el manifest) ejecuta `LogInitializer` → `P/di/KoinInitializer.kt` (`startKoin`) →
`P/SessionInitializer.kt` (restaura la sesión). Luego `ui/startup/StartupActivity.kt` + `StartupViewModel.kt` observan
`sessionRepository.state`: con sesión abren `MainActivity`; sin sesión muestran la selección de servidor o de usuario.

## Cliente del SDK
- `P/di/AppModule.kt`: `createJellyfin { clientInfo, deviceInfo, OkHttpFactory compartido }` y **un único `ApiClient`** (`createApi()`).
  `SessionRepository` le asigna después el `baseUrl` y el `accessToken`, así que no crees otros ApiClient.
- Versión del SDK: `jellyfin-sdk` en `gradle/libs.versions.toml`. `sdk.version` en `gradle.properties` cambia a local/snapshot.
- Websocket (eventos y control remoto): `SocketHandler` (AppModule); en el stack nuevo también `PlaySessionSocketService`.

## Repositorios (`P/auth/repository/`, registrados en `P/di/AuthModule.kt`)
- `ServerRepository.kt`: servidores guardados y descubiertos (`loadDiscoveryServers`), `addServer(address)` → `Flow<ServerAdditionState>`,
  `currentServer`, `minimumServerVersion`.
- `AuthenticationRepository.kt`: `authenticate(server, AuthenticateMethod)` admite token automático, usuario/contraseña y Quick Connect.
  Después `authenticateFinish` guarda el token y activa la sesión. También expone `logout`.
- `SessionRepository.kt`: `restoreSession`, `switchCurrentSession(serverId, userId)` (cambio de usuario), `destroyCurrentSession`.
- `ServerUserRepository.kt` (usuarios por servidor), `UserRepository.kt` (usuario actual).
- Modelos: `P/auth/model/` (`Server`, `User`, `AuthenticateMethod`, `LoginState`, `QuickConnectState`…).

## Almacenamiento
- Tokens, servidores y usuarios: `P/auth/store/AuthenticationStore.kt` → `filesDir/authentication_store.json` (AtomicFile, JSON).
- Auto-login y orden: `P/auth/store/AuthenticationPreferences.kt`.

## UI de login (`P/ui/startup/fragment/`)
`SelectServerFragment`, `ServerAddFragment` (+`ServerAddViewModel`), `ServerFragment` (lista de usuarios), `UserLoginFragment`,
`UserLoginCredentialsFragment`, `UserLoginQuickConnectFragment` (+`UserLoginViewModel`).
Ajustes de cuenta: `P/ui/settings/screen/authentication/`.

## Preferencias (relacionado)
- Módulo `preference/src/main/kotlin/`: `Preference.kt` (clave tipada + valor por defecto), `store/` (`PreferenceStore`, `SharedPreferenceStore`,
  `AsyncPreferenceStore`) y `migration/`.
- En la app (`P/preference/`): `UserPreferences` (locales), `UserSettingPreferences` (se sincronizan con el servidor mediante
  `store/DisplayPreferencesStore.kt` / DisplayPreferencesDto), `SystemPreferences`, `LiveTvPreferences`, `LibraryPreferences`, `TelemetryPreferences`.
  Todas se registran en `P/di/PreferenceModule.kt`. Los enums de las prefs están en `P/preference/constant/`.
- **Preferencia nueva**: un `Preference` en el companion de la store → `rememberPreference(store, Pref)` (`ui/settings/compat/rememberPreference.kt`)
  en la pantalla de ajustes correspondiente. Si cambia el formato de una pref existente, añade una migración en la store.

## Trampas
- Las pantallas de login deben funcionar sin teclado físico (Quick Connect, teclado en pantalla).
- Comprueba `minimumServerVersion` / `ServerVersion` (factory en AuthModule) antes de usar APIs nuevas del servidor.
