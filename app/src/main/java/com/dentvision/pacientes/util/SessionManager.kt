package com.dentvision.pacientes.util

import android.content.Context

/**
 * Sesión local simple respaldada por SharedPreferences.
 * Las credenciales están fijas para efectos de la demo académica del módulo.
 */
class SessionManager(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun login(usuario: String, clave: String): Boolean {
        val valido = usuario == DEMO_USER && clave == DEMO_PASS
        if (valido) {
            prefs.edit().putBoolean(KEY_LOGGED_IN, true).putString(KEY_USER, usuario).apply()
        }
        return valido
    }

    fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_LOGGED_IN, false)

    fun logout() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREFS_NAME = "dentvision_session"
        private const val KEY_LOGGED_IN = "logged_in"
        private const val KEY_USER = "user"
        const val DEMO_USER = "admin"
        const val DEMO_PASS = "admin123"
    }
}
