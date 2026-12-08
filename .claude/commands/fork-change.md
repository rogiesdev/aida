---
description: Cierra un cambio del fork con avisos GPL-2.0 §2a, entrada en CHANGES-FORK.md, commit, merge y tag opcionales
argument-hint: "<descripción breve del cambio>"
allowed-tools: Bash(./gradlew:*), Bash(git status:*), Bash(git diff:*), Bash(git log:*), Bash(git describe:*), Bash(git config user.name), Bash(git branch --show-current), Bash(git tag -l:*), Bash(date:*)
---
<!-- Archivo añadido por rogies.dev para aida, 2026-12-02. Licencia GPL-2.0. -->

Descripción del cambio: **$ARGUMENTS**. Si está vacía, pídela y detente.

Constantes:
- FORK = `aida`
- ALIAS = salida de `git config user.name`. **Nunca** uses el nombre real ni el email del usuario: ni en los avisos, ni en CHANGES-FORK.md, ni en commits o tags.
- HOY = `date +%F`
- BASE = `git describe --tags upstream/release-0.20.z` (si falla, ejecuta antes `git fetch upstream --tags`)

## 1. Comprobaciones previas (si algo falla, detente)
- RAMA = `git branch --show-current`. Si es `main-fork`, `master` o `release-*`, detente y pide crear una rama de trabajo
  (`git switch -c <nombre>`).
- `./gradlew assembleDebug --console=plain -q 2>&1 | tail -n 80`. Si falla, resume los errores (`ruta:línea — mensaje`, máximo 15) y detente.
- `./gradlew detekt --console=plain 2>&1`. detekt tiene `ignoreFailures=true`, así que filtra su salida por los archivos del paso 2.
  Si alguno tiene incidencias, muéstralas resumidas y detente.

## 2. Archivos afectados
- Con `git diff --name-status main-fork...HEAD`, `git diff --name-status HEAD` y `git status --short` (incluye los no rastreados),
  clasifica cada archivo como **Añadido** (A/??), **Modificado** (M; un renombrado R cuenta como modificado: anota `origen → destino`)
  o **Eliminado** (D).
- Excluye `CHANGES-FORK.md` y cualquier ruta bajo `build/`. Si hay archivos sospechosos de ser secretos (`*.jks`, `.env`, `*.keystore`), avisa y detente.

## 3. Avisos en los archivos (GPL-2.0 §2a)
Plantillas, con una sola línea por archivo:
- Modificado: `Modificado por ALIAS para FORK; última modificación: HOY. Ver CHANGES-FORK.md.`
- Añadido: `Archivo añadido por ALIAS para FORK, HOY. Licencia GPL-2.0.`

Sintaxis del comentario según el tipo de archivo:
- `.kt`, `.kts`, `.java`, `.gradle`, `.aidl`: `// …`
- `.xml`: `<!-- … -->`
- `.pro`, `.properties`, `.yaml`/`.yml`, `.toml`, `.sh`: `# …`
- `.md`: `<!-- … -->`

Dónde va la línea:
- **Kotlin/Java**: justo después de la línea `package …` (con una línea en blanco antes). Si hay una cabecera de licencia o copyright,
  colócala debajo de esa cabecera. Si no hay `package`, en la línea 1.
- **XML**: justo después de la declaración `<?xml …?>`; si no la hay, en la línea 1.
- **Shell**: después del shebang. **Resto**: en la línea 1.
- **`.md` con bloque YAML inicial** (`---` … `---`, p. ej. `.claude/commands/*.md`): justo después del `---` de cierre. En la línea 1 rompería el bloque.
- **`.gitignore`**: dentro del bloque `# ==== Fork ====`, justo debajo del encabezado. No toques la zona de upstream.
- **Sin aviso** (solo se registran en CHANGES-FORK.md): `.txt` (p. ej. `fastlane/**`, cuyo texto se publica en la tienda tal cual).

Reglas:
- Busca primero una línea existente que contenga `para FORK` ("Modificado por" o "Archivo añadido por").
  - En archivos modificados, si ya está, **solo actualiza la fecha**. No dupliques.
  - Un archivo que ya lleva "Archivo añadido por" sigue siendo del fork: no lo conviertas en "Modificado".
- No toques archivos binarios (png, webp, jpg, ttf, jar, etc.), JSON ni archivos que no admitan comentarios.
  Quedan registrados solo en CHANGES-FORK.md.
- No toques `LICENSE`, `gradle/wrapper/*` ni las traducciones de `app/src/main/res/values-*/`: estas se registran solo en CHANGES-FORK.md.
- **Nunca** borres ni alteres avisos de copyright o licencia existentes. No cambies nada más del archivo: ni formato, ni imports, ni finales de línea.
- Usa tabulaciones o el estilo del archivo. Respeta el límite de 140 columnas.

## 4. Entrada en CHANGES-FORK.md
Inserta la entrada **encima** de las anteriores, justo después del comentario de plantilla de "## Registro de cambios":
```
### HOY — $ARGUMENTS
- **Rama:** RAMA
- **Base upstream:** BASE
- **Añadidos:** `ruta`, …        (omite la línea si está vacía)
- **Modificados:** `ruta`, …
- **Eliminados:** `ruta`, …
```
Si "Base upstream:" en la cabecera de CHANGES-FORK.md no coincide con BASE, actualízala.

## 5. Revisión (obligatoria)
Muestra `git diff` de los avisos añadidos o actualizados, más el diff de CHANGES-FORK.md, y un resumen de cuántos archivos llevan aviso
y cuáles quedaron documentados solo en CHANGES-FORK.md. **Espera la confirmación explícita del usuario.** Si pide cambios, aplícalos y vuelve a mostrar el diff.

## 6. Commit (solo con confirmación)
`git add` solo de los archivos listados en el paso 2 más CHANGES-FORK.md (nunca `git add -A` a ciegas). Después:
`git commit -m "fork: $ARGUMENTS"`. Muestra `git log --oneline -1`.

## 7. Merge y versión (cada paso con su propia pregunta)
1. Pregunta: "¿Hago merge a main-fork?". Si la respuesta es no, termina.
   Si es sí: `git switch main-fork && git merge --no-ff RAMA -m "Merge branch 'RAMA' into main-fork"`.
   Si hay conflictos, detente y muéstralos.
2. Pregunta: "¿Esta versión se va a DISTRIBUIR?". Si la respuesta es no, termina.
   Si es sí:
   - Última etiqueta: `git tag -l 'fork-v*' --sort=-v:refname | head -1`. Si no hay ninguna, parte de `fork-v0.0.0`.
     Propón la siguiente según los cambios: PARCHE para correcciones, MENOR para funcionalidades, MAYOR para cambios incompatibles.
     El usuario puede elegir otra.
   - versionName/versionCode: en este repo **no están en ningún archivo**. Salen de la propiedad `jellyfin.version` o de la variable
     `JELLYFIN_VERSION` (ver `buildSrc/`), y el versionCode se calcula a partir de ellos.
     No edites `gradle.properties` ni `app/build.gradle.kts` salvo que el usuario lo pida. En su lugar, propón el comando de build release, p. ej.
     `JELLYFIN_VERSION=<versión> ./gradlew assembleRelease`, y anótalo en la entrada.
   - Añade ` [tag: fork-vX.Y.Z]` al título de la entrada en CHANGES-FORK.md y haz un commit
     `fork: CHANGES-FORK para fork-vX.Y.Z` en main-fork (con confirmación).
   - `git tag -a fork-vX.Y.Z -m "$ARGUMENTS"` sobre ese commit. Muestra `git show --stat fork-vX.Y.Z | head -20`.

## 8. Final
No hagas push. Termina indicando los comandos pendientes para que el usuario los ejecute si quiere:
`git push origin main-fork RAMA` y, si hubo tag, `git push origin fork-vX.Y.Z`.
