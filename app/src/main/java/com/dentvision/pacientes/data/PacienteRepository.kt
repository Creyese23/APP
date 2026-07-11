package com.dentvision.pacientes.data

import androidx.lifecycle.LiveData

class PacienteRepository(private val dao: PacienteDao) {

    val pacientes: LiveData<List<Paciente>> = dao.observarTodos()

    suspend fun obtenerPorId(id: Long): Paciente? = dao.obtenerPorId(id)

    suspend fun guardar(paciente: Paciente): Long =
        if (paciente.id == 0L) dao.insertar(paciente) else {
            dao.actualizar(paciente)
            paciente.id
        }

    suspend fun eliminar(paciente: Paciente) = dao.eliminar(paciente)

    suspend fun existeCedula(cedula: String, excludeId: Long = 0): Boolean =
        dao.contarPorCedula(cedula, excludeId) > 0
}
