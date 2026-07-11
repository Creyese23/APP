package com.dentvision.pacientes.ui.form

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.dentvision.pacientes.R
import com.dentvision.pacientes.data.Paciente
import com.dentvision.pacientes.databinding.FragmentPacienteFormBinding
import com.dentvision.pacientes.util.ErrorReason
import com.dentvision.pacientes.util.ValidationResult
import com.dentvision.pacientes.util.Validators
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class PacienteFormFragment : Fragment() {

    private var _binding: FragmentPacienteFormBinding? = null
    private val binding get() = _binding!!
    private val viewModel: PacienteFormViewModel by viewModels()
    private val args: PacienteFormFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPacienteFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val esEdicion = args.pacienteId > 0
        binding.toolbar.title = getString(
            if (esEdicion) R.string.form_title_edit else R.string.form_title_new
        )
        binding.toolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }

        if (esEdicion) {
            viewModel.cargarPaciente(args.pacienteId)
        }

        viewModel.paciente.observe(viewLifecycleOwner) { paciente ->
            paciente?.let { precargarFormulario(it) }
        }

        viewModel.guardadoEvent.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let {
                Snackbar.make(binding.root, R.string.paciente_saved, Snackbar.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }
        }

        binding.buttonGuardar.setOnClickListener { validarYGuardar() }
    }

    private fun precargarFormulario(paciente: Paciente) {
        binding.editNombre.setText(paciente.nombreCompleto)
        binding.editCedula.setText(paciente.cedula)
        binding.editFechaNacimiento.setText(paciente.fechaNacimiento)
        binding.editTelefono.setText(paciente.telefono)
        binding.editEmail.setText(paciente.email)
        binding.editDireccion.setText(paciente.direccion)
        binding.editNotas.setText(paciente.notas)
    }

    private fun validarYGuardar() {
        val nombre = binding.editNombre.text?.toString().orEmpty()
        val cedula = binding.editCedula.text?.toString().orEmpty()
        val fecha = binding.editFechaNacimiento.text?.toString().orEmpty()
        val telefono = binding.editTelefono.text?.toString().orEmpty()
        val email = binding.editEmail.text?.toString().orEmpty()

        var esValido = true

        esValido = aplicarResultado(binding.layoutNombre, Validators.validarNombre(nombre)) && esValido
        esValido = aplicarResultado(binding.layoutCedula, Validators.validarCedula(cedula)) && esValido
        esValido = aplicarResultado(
            binding.layoutFechaNacimiento, Validators.validarFechaNacimiento(fecha)
        ) && esValido
        esValido = aplicarResultado(binding.layoutTelefono, Validators.validarTelefono(telefono)) && esValido
        esValido = aplicarResultado(binding.layoutEmail, Validators.validarEmail(email)) && esValido

        if (!esValido) return

        viewLifecycleOwner.lifecycleScope.launch {
            val duplicada = viewModel.existeCedulaDuplicada(cedula.trim(), args.pacienteId)
            if (duplicada) {
                binding.layoutCedula.error = "Ya existe un paciente con esta cédula"
                return@launch
            }

            val paciente = Paciente(
                id = if (args.pacienteId > 0) args.pacienteId else 0,
                nombreCompleto = nombre.trim(),
                cedula = cedula.trim(),
                fechaNacimiento = fecha.trim(),
                telefono = telefono.trim(),
                email = email.trim().ifEmpty { null },
                direccion = binding.editDireccion.text?.toString()?.trim()?.ifEmpty { null },
                notas = binding.editNotas.text?.toString()?.trim()?.ifEmpty { null }
            )
            viewModel.guardar(paciente)
        }
    }

    private fun aplicarResultado(
        layout: com.google.android.material.textfield.TextInputLayout,
        resultado: ValidationResult
    ): Boolean {
        return when (resultado) {
            is ValidationResult.Ok -> {
                layout.error = null
                true
            }
            is ValidationResult.Error -> {
                layout.error = getString(mensajeParaError(resultado.reason))
                false
            }
        }
    }

    private fun mensajeParaError(reason: ErrorReason): Int = when (reason) {
        ErrorReason.REQUIRED -> R.string.error_required
        ErrorReason.NOMBRE_LENGTH -> R.string.error_nombre_length
        ErrorReason.CEDULA_LENGTH -> R.string.error_cedula_length
        ErrorReason.CEDULA_NUMERIC -> R.string.error_cedula_numeric
        ErrorReason.TELEFONO_LENGTH -> R.string.error_telefono_length
        ErrorReason.TELEFONO_NUMERIC -> R.string.error_telefono_numeric
        ErrorReason.FECHA_FORMATO -> R.string.error_fecha_formato
        ErrorReason.FECHA_FUTURA -> R.string.error_fecha_futura
        ErrorReason.EMAIL_FORMATO -> R.string.error_email_formato
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
