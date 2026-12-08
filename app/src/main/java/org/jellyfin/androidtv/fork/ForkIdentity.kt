package org.jellyfin.androidtv.fork

// Archivo añadido por rogies.dev para aida, 2026-12-07. Licencia GPL-2.0.

import org.jellyfin.androidtv.BuildConfig

/**
 * Identidad visible del fork AIDA, centralizada para tocar lo mínimo los archivos de upstream.
 * El nombre del launcher sale de los recursos (app/src/fork/res/values/strings.xml); mantener ambos en sync.
 */
object ForkIdentity {
	const val APP_NAME = "AIDA"
	const val SHORT_NAME = "aida"
	const val REPOSITORY_URL = "https://github.com/rogiesdev/aida"

	const val UPSTREAM_NAME = "Jellyfin for Android TV"
	const val UPSTREAM_URL = "https://github.com/jellyfin/jellyfin-androidtv"
	const val LICENSE = "GPL-2.0"

	/** Etiqueta de versión mostrada en "Acerca de" y en la selección de servidor. */
	val versionLabel: String
		get() = "$SHORT_NAME ${BuildConfig.VERSION_NAME} ${BuildConfig.BUILD_TYPE}"
}
