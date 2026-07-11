package com.dentvision.pacientes.data

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface PacienteDao {

    @Query("SELECT * FROM pacientes ORDER BY nombreCompleto ASC")
    fun observarTodos(): LiveData<List<Paciente>>

    @Query("SELECT * FROM pacientes WHERE id = :id")
    suspend fun obtenerPorId(id: Long): Paciente?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(paciente: Paciente): Long

    @Update
    suspend fun actualizar(paciente: Paciente)

    @Delete
    suspend fun eliminar(paciente: Paciente)

    @Query("SELECT COUNT(*) FROM pacientes WHERE cedula = :cedula AND id != :excludeId")
    suspend fun contarPorCedula(cedula: String, excludeId: Long = 0): Int
}
