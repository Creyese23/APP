package com.dentvision.pacientes.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Pruebas unitarias de las reglas de negocio del formulario de Pacientes.
 * Cubren los 3 tipos de caso requeridos por el módulo: válido, inválido y límite.
 */
class ValidatorsTest {

    // ---------- Caso válido ----------

    @Test
    fun `nombre valido dentro de rango es aceptado`() {
        assertEquals(ValidationResult.Ok, Validators.validarNombre("Juana Pérez Gómez"))
    }

    @Test
    fun `cedula valida numerica es aceptada`() {
        assertEquals(ValidationResult.Ok, Validators.validarCedula("1093456789"))
    }

    @Test
    fun `telefono valido es aceptado`() {
        assertEquals(ValidationResult.Ok, Validators.validarTelefono("3001234567"))
    }

    @Test
    fun `fecha de nacimiento pasada con formato correcto es aceptada`() {
        assertEquals(ValidationResult.Ok, Validators.validarFechaNacimiento("15/05/1990"))
    }

    @Test
    fun `email vacio es valido por ser opcional`() {
        assertEquals(ValidationResult.Ok, Validators.validarEmail(""))
    }

    @Test
    fun `email con formato correcto es aceptado`() {
        assertEquals(ValidationResult.Ok, Validators.validarEmail("paciente@correo.com"))
    }

    // ---------- Caso inválido ----------

    @Test
    fun `nombre vacio es rechazado como requerido`() {
        val resultado = Validators.validarNombre("   ")
        assertTrue(resultado is ValidationResult.Error)
        assertEquals(ErrorReason.REQUIRED, (resultado as ValidationResult.Error).reason)
    }

    @Test
    fun `cedula con letras es rechazada`() {
        val resultado = Validators.validarCedula("10A34567")
        assertTrue(resultado is ValidationResult.Error)
        assertEquals(ErrorReason.CEDULA_NUMERIC, (resultado as ValidationResult.Error).reason)
    }

    @Test
    fun `telefono con letras es rechazado`() {
        val resultado = Validators.validarTelefono("300ABC4567")
        assertTrue(resultado is ValidationResult.Error)
        assertEquals(ErrorReason.TELEFONO_NUMERIC, (resultado as ValidationResult.Error).reason)
    }

    @Test
    fun `fecha con formato incorrecto es rechazada`() {
        val resultado = Validators.validarFechaNacimiento("1990-05-15")
        assertTrue(resultado is ValidationResult.Error)
        assertEquals(ErrorReason.FECHA_FORMATO, (resultado as ValidationResult.Error).reason)
    }

    @Test
    fun `fecha de nacimiento futura es rechazada`() {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.YEAR, 1)
        val fechaFutura = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(calendar.time)

        val resultado = Validators.validarFechaNacimiento(fechaFutura)
        assertTrue(resultado is ValidationResult.Error)
        assertEquals(ErrorReason.FECHA_FUTURA, (resultado as ValidationResult.Error).reason)
    }

    @Test
    fun `email con formato invalido es rechazado`() {
        val resultado = Validators.validarEmail("paciente-arroba-correo.com")
        assertTrue(resultado is ValidationResult.Error)
        assertEquals(ErrorReason.EMAIL_FORMATO, (resultado as ValidationResult.Error).reason)
    }

    // ---------- Caso con datos límite ----------

    @Test
    fun `nombre en el limite minimo de 3 caracteres es aceptado`() {
        assertEquals(ValidationResult.Ok, Validators.validarNombre("Ana"))
    }

    @Test
    fun `nombre justo debajo del limite minimo es rechazado`() {
        val resultado = Validators.validarNombre("An")
        assertTrue(resultado is ValidationResult.Error)
        assertEquals(ErrorReason.NOMBRE_LENGTH, (resultado as ValidationResult.Error).reason)
    }

    @Test
    fun `nombre en el limite maximo de 80 caracteres es aceptado`() {
        val nombre80 = "A".repeat(80)
        assertEquals(ValidationResult.Ok, Validators.validarNombre(nombre80))
    }

    @Test
    fun `nombre justo encima del limite maximo es rechazado`() {
        val nombre81 = "A".repeat(81)
        val resultado = Validators.validarNombre(nombre81)
        assertTrue(resultado is ValidationResult.Error)
        assertEquals(ErrorReason.NOMBRE_LENGTH, (resultado as ValidationResult.Error).reason)
    }

    @Test
    fun `cedula en el limite minimo de 6 digitos es aceptada`() {
        assertEquals(ValidationResult.Ok, Validators.validarCedula("123456"))
    }

    @Test
    fun `cedula justo debajo del limite minimo es rechazada`() {
        val resultado = Validators.validarCedula("12345")
        assertTrue(resultado is ValidationResult.Error)
        assertEquals(ErrorReason.CEDULA_LENGTH, (resultado as ValidationResult.Error).reason)
    }

    @Test
    fun `telefono en el limite maximo de 15 digitos es aceptado`() {
        assertEquals(ValidationResult.Ok, Validators.validarTelefono("123456789012345"))
    }

    @Test
    fun `telefono justo encima del limite maximo es rechazado`() {
        val resultado = Validators.validarTelefono("1234567890123456")
        assertTrue(resultado is ValidationResult.Error)
        assertEquals(ErrorReason.TELEFONO_LENGTH, (resultado as ValidationResult.Error).reason)
    }

    @Test
    fun `fecha de nacimiento igual a hoy es aceptada como limite`() {
        val hoy = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Calendar.getInstance().time)
        assertEquals(ValidationResult.Ok, Validators.validarFechaNacimiento(hoy))
    }
}
