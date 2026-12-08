<!-- Archivo añadido por rogies.dev para aida, 2026-12-07. Licencia GPL-2.0. -->
# AIDA

**Tu SmarTV con todo el contenido de TV.**

AIDA es un fork **no oficial** de [Jellyfin for Android TV](https://github.com/jellyfin/jellyfin-androidtv),
el cliente de Android TV del proyecto [Jellyfin](https://jellyfin.org). Necesita un servidor Jellyfin para funcionar.
No está afiliado al proyecto Jellyfin ni cuenta con su respaldo.

- **Licencia:** GPL-2.0, la misma que el proyecto original (ver [LICENSE](LICENSE)).
- **Cambios respecto a upstream:** [CHANGES-FORK.md](CHANGES-FORK.md).
- **Base upstream:** rama `release-0.20.z` de jellyfin/jellyfin-androidtv.
- **Código fuente:** https://github.com/rogiesdev/aida

## Compilar
```bash
./gradlew assembleDebug        # → app/build/outputs/apk/debug/aida-v<versión>-debug.apk
```
Más detalles para desarrollar (comandos, estructura y reglas del fork) en [AGENTS.md](AGENTS.md).
El [README.md](README.md) original de upstream se conserva sin cambios.
