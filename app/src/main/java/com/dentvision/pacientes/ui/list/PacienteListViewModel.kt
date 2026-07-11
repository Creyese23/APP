package com.dentvision.pacientes.ui.list

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.dentvision.pacientes.data.AppDatabase
import com.dentvision.pacientes.data.Paciente
import com.dentvision.pacientes.data.PacienteRepository
import kotlinx.coroutines.launch

class PacienteListViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: PacienteRepository

    val pacientes: LiveData<List<Paciente>>

    init {
        val dao = AppDatabase.getInstance(application).pacienteDao()
        repository = PacienteRepository(dao)
        pacientes = repository.pacientes
    }

    fun eliminar(paciente: Paciente) = viewModelScope.launch {
        repository.eliminar(paciente)
    }
}
