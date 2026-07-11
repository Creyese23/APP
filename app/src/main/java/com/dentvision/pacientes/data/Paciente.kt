package com.dentvision.pacientes.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pacientes")
data class Paciente(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nombreCompleto: String,
    val cedula: String,
    val fechaNacimiento: String,
    val telefono: String,
    val email: String?,
    val direccion: String?,
    val notas: String?
)
