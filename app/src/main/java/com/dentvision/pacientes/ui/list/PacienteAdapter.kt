package com.dentvision.pacientes.ui.list

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.dentvision.pacientes.data.Paciente
import com.dentvision.pacientes.databinding.ItemPacienteBinding

class PacienteAdapter(
    private val onClick: (Paciente) -> Unit,
    private val onLongClick: (Paciente) -> Unit
) : ListAdapter<Paciente, PacienteAdapter.PacienteViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PacienteViewHolder {
        val binding = ItemPacienteBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return PacienteViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PacienteViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class PacienteViewHolder(private val binding: ItemPacienteBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(paciente: Paciente) {
            binding.textNombre.text = paciente.nombreCompleto
            binding.textCedula.text = "Cédula: ${paciente.cedula}"
            binding.textTelefono.text = "Tel: ${paciente.telefono}"
            binding.root.setOnClickListener { onClick(paciente) }
            binding.root.setOnLongClickListener {
                onLongClick(paciente)
                true
            }
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<Paciente>() {
            override fun areItemsTheSame(oldItem: Paciente, newItem: Paciente) =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: Paciente, newItem: Paciente) =
                oldItem == newItem
        }
    }
}
