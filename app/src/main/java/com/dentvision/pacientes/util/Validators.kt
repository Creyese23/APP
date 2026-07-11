package com.dentvision.pacientes.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

enum class ErrorReason {
    REQUIRED,
    NOMBRE_LENGTH,
    CEDULA_LENGTH,
    CEDULA_NUMERIC,
    TELEFONO_LENGTH,
    TELEFONO_NUMERIC,
    FECHA_FORMATO,
    FECHA_FUTURA,
    EMAIL_FORMATO
}

sealed class ValidationResult {
    object Ok : ValidationResult()
    data class Error(val reason: ErrorReason) : ValidationResult()
}

/**
 * Reglas de validación del formulario de Pacientes.
 * Sin dependencias de Android para poder probarse como unit test JVM puro.
 */
object Validators {

    private const val NOMBRE_MIN = 3
    private const val NOMBRE_MAX = 80
    private const val CEDULA_MIN = 6
    private const val CEDULA_MAX = 15
    private const val TELEFONO_MIN = 7
    private const val TELEFONO_MAX = 15

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun validarNombre(nombre: String): ValidationResult {
        val valor = nombre.trim()
        if (valor.isEmpty()) return ValidationResult.Error(ErrorReason.REQUIRED)
        if (valor.length < NOMBRE_MIN || valor.length > NOMBRE_MAX) {
            return ValidationResult.Error(ErrorReason.NOMBRE_LENGTH)
        }
        return ValidationResult.Ok
    }

    fun validarCedula(cedula: String): ValidationResult {
        val valor = cedula.trim()
        if (valor.isEmpty()) return ValidationResult.Error(ErrorReason.REQUIRED)
        if (!valor.all { it.isDigit() }) return ValidationResult.Error(ErrorReason.CEDULA_NUMERIC)
        if (valor.length < CEDULA_MIN || valor.length > CEDULA_MAX) {
            return ValidationResult.Error(ErrorReason.CEDULA_LENGTH)
        }
        return ValidationResult.Ok
    }

    fun validarTelefono(telefono: String): ValidationResult {
        val valor = telefono.trim()
        if (valor.isEmpty()) return ValidationResult.Error(ErrorReason.REQUIRED)
        if (!valor.all { it.isDigit() }) return ValidationResult.Error(ErrorReason.TELEFONO_NUMERIC)
        if (valor.length < TELEFONO_MIN || valor.length > TELEFONO_MAX) {
            return ValidationResult.Error(ErrorReason.TELEFONO_LENGTH)
        }
        return ValidationResult.Ok
    }

    fun validarFechaNacimiento(fecha: String): ValidationResult {
        val valor = fecha.trim()
        if (valor.isEmpty()) return ValidationResult.Error(ErrorReason.REQUIRED)

        val formato = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        formato.isLenient = false
        val fechaParseada = try {
            formato.parse(valor)
        } catch (e: Exception) {
            null
        } ?: return ValidationResult.Error(ErrorReason.FECHA_FORMATO)

        val hoy = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
        }.time

        if (fechaParseada.after(hoy)) return ValidationResult.Error(ErrorReason.FECHA_FUTURA)

        return ValidationResult.Ok
    }

    fun validarEmail(email: String): ValidationResult {
        val valor = email.trim()
        if (valor.isEmpty()) return ValidationResult.Ok // opcional
        if (!EMAIL_REGEX.matches(valor)) return ValidationResult.Error(ErrorReason.EMAIL_FORMATO)
        return ValidationResult.Ok
    }
}
