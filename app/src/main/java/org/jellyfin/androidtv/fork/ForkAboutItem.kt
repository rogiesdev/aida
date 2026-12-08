package org.jellyfin.androidtv.fork

// Archivo añadido por rogies.dev para aida, 2026-12-07. Licencia GPL-2.0.

import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.ui.graphics.Color
import org.jellyfin.androidtv.ui.base.Text
import org.jellyfin.androidtv.ui.base.list.ListSection

/** Color casi igual al fondo: la atribución queda presente pero discreta. Subir el alfa para hacerla más visible. */
private val attributionColor = Color.White.copy(alpha = 0.06f)

/** Atribución al proyecto original en la pantalla "Acerca de" (no enfocable ni pulsable). */
fun LazyListScope.forkAboutItem() = item {
	ListSection(
		headingContent = { Text("Basado en ${ForkIdentity.UPSTREAM_NAME}", color = attributionColor) },
		captionContent = { Text("Licencia ${ForkIdentity.LICENSE} · ${ForkIdentity.UPSTREAM_URL}", color = attributionColor) },
	)
}
