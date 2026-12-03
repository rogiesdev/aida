---
description: Trae upstream (jellyfin/jellyfin-androidtv), muestra commits nuevos y propone el rebase de la rama actual
argument-hint: "[rama upstream, por defecto release-0.20.z]"
allowed-tools: Bash(git status:*), Bash(git remote -v), Bash(git merge-base:*), Bash(git fetch:*), Bash(git log:*), Bash(git diff:*)
---
<!-- Archivo añadido por rogies.dev para aida, 2026-12-02. Licencia GPL-2.0. -->

Rama base upstream: `$ARGUMENTS` (si está vacío, usa `release-0.20.z`). La llamamos BASE.

1. `git status --short` — si hay cambios sin commitear, avísalo (el rebase los requeriría stash/commit).
2. Verifica que existe el remoto `upstream` (`git remote -v`); si no, indica cómo añadirlo
   (`git remote add upstream https://github.com/jellyfin/jellyfin-androidtv.git`) y para.
3. `git fetch upstream BASE` (y `git fetch origin`).
4. Muestra:
   - Commits nuevos de upstream que aún no están en la rama actual:
     `git log --oneline --no-merges HEAD..upstream/BASE`
   - Commits propios del fork que se van a reaplicar: `git log --oneline --no-merges upstream/BASE..HEAD`
   - Posibles conflictos: archivos tocados en ambos lados, intersectando
     `git diff --name-only $(git merge-base HEAD upstream/BASE) upstream/BASE` con
     `git diff --name-only $(git merge-base HEAD upstream/BASE) HEAD`.
5. Resume en una tabla corta (commits upstream relevantes: playback, navegación, auth, build/versiones) y
   señala si alguno afecta a archivos listados en "Cambios del fork" de AGENTS.md.
6. Propón (NO ejecutes) los comandos:
   ```
   git rebase upstream/BASE
   ./gradlew assembleDebug detekt
   git push --force-with-lease origin <rama-actual>
   ```
   Ejecuta el rebase solo si el usuario lo confirma explícitamente. Si hay conflictos, resuélvelos uno a uno
   priorizando la versión de upstream y reaplicando el cambio mínimo del fork.
