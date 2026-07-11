package com.dentvision.pacientes.util

/**
 * Envoltorio para valores de LiveData que deben consumirse una sola vez
 * (por ejemplo, navegar tras guardar exitosamente).
 */
class Event<out T>(private val content: T) {

    private var handled = false

    fun getContentIfNotHandled(): T? {
        if (handled) return null
        handled = true
        return content
    }
}
