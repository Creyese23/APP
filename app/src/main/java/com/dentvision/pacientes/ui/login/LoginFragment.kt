package com.dentvision.pacientes.ui.login

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.dentvision.pacientes.R
import com.dentvision.pacientes.databinding.FragmentLoginBinding
import com.dentvision.pacientes.util.SessionManager

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())

        if (sessionManager.isLoggedIn()) {
            irAListado()
            return
        }

        binding.buttonLogin.setOnClickListener { intentarLogin() }
    }

    private fun intentarLogin() {
        val usuario = binding.editUsername.text?.toString()?.trim().orEmpty()
        val clave = binding.editPassword.text?.toString()?.trim().orEmpty()

        if (usuario.isEmpty() || clave.isEmpty()) {
            binding.layoutUsername.error = getString(R.string.login_error_empty)
            return
        }
        binding.layoutUsername.error = null

        if (sessionManager.login(usuario, clave)) {
            irAListado()
        } else {
            binding.layoutPassword.error = getString(R.string.login_error_invalid)
        }
    }

    private fun irAListado() {
        findNavController().navigate(R.id.action_loginFragment_to_pacienteListFragment)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
