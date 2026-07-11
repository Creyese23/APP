package com.dentvision.pacientes.ui.form

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.dentvision.pacientes.data.AppDatabase
import com.dentvision.pacientes.data.Paciente
import com.dentvision.pacientes.data.PacienteRepository
import com.dentvision.pacientes.util.Event
import kotlinx.coroutines.launch

class PacienteFormViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: PacienteRepository

    private val _paciente = MutableLiveData<Paciente?>()
    val paciente: LiveData<Paciente?> = _paciente

    private val _guardadoEvent = MutableLiveData<Event<Boolean>>()
    val guardadoEvent: LiveData<Event<Boolean>> = _guardadoEvent

    init {
        val dao = AppDatabase.getInstance(application).pacienteDao()
        repository = PacienteRepository(dao)
    }

    fun cargarPaciente(id: Long) {
        if (id <= 0) {
            _paciente.value = null
            return
        }
        viewModelScope.launch {
            _paciente.value = repository.obtenerPorId(id)
        }
    }

    fun guardar(paciente: Paciente) {
        viewModelScope.launch {
            repository.guardar(paciente)
            _guardadoEvent.value = Event(true)
        }
    }

    suspend fun existeCedulaDuplicada(cedula: String, excludeId: Long): Boolean =
        repository.existeCedula(cedula, excludeId)
}
