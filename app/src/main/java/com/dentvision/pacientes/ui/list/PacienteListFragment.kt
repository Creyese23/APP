package com.dentvision.pacientes.ui.list

import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.core.view.MenuHost
import androidx.core.view.MenuProvider
import androidx.lifecycle.Lifecycle
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import androidx.appcompat.app.AlertDialog
import com.dentvision.pacientes.R
import com.dentvision.pacientes.data.Paciente
import com.dentvision.pacientes.databinding.FragmentPacienteListBinding
import com.dentvision.pacientes.util.SessionManager

class PacienteListFragment : Fragment() {

    private var _binding: FragmentPacienteListBinding? = null
    private val binding get() = _binding!!
    private val viewModel: PacienteListViewModel by viewModels()
    private lateinit var adapter: PacienteAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPacienteListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = PacienteAdapter(
            onClick = { paciente -> irAFormulario(paciente.id) },
            onLongClick = { paciente -> confirmarEliminar(paciente) }
        )
        binding.recyclerPacientes.adapter = adapter

        viewModel.pacientes.observe(viewLifecycleOwner) { lista ->
            adapter.submitList(lista)
            binding.textEmpty.visibility = if (lista.isEmpty()) View.VISIBLE else View.GONE
        }

        binding.fabAddPaciente.setOnClickListener { irAFormulario(-1L) }

        setupMenu()
    }

    private fun setupMenu() {
        val menuHost: MenuHost = requireActivity()
        menuHost.addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.menu_paciente_list, menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                if (menuItem.itemId == R.id.action_logout) {
                    SessionManager(requireContext()).logout()
                    findNavController().navigate(R.id.action_pacienteListFragment_to_loginFragment)
                    return true
                }
                return false
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)
    }

    private fun irAFormulario(pacienteId: Long) {
        val action = PacienteListFragmentDirections
            .actionPacienteListFragmentToPacienteFormFragment(pacienteId)
        findNavController().navigate(action)
    }

    private fun confirmarEliminar(paciente: Paciente) {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.delete_confirm_title)
            .setMessage(getString(R.string.delete_confirm_message, paciente.nombreCompleto))
            .setPositiveButton(R.string.delete_confirm_yes) { _, _ ->
                viewModel.eliminar(paciente)
                Snackbar.make(binding.root, R.string.paciente_deleted, Snackbar.LENGTH_SHORT).show()
            }
            .setNegativeButton(R.string.delete_confirm_no, null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
