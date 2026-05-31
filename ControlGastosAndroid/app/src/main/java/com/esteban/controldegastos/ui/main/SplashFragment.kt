package com.esteban.controldegastos.ui.main

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.esteban.controldegastos.R
import com.esteban.controldegastos.repository.GastosRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_splash, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        lifecycleScope.launch {
            delay(1000)
            val prefs = requireContext().getSharedPreferences("sync_prefs", Context.MODE_PRIVATE)
            val usuarioId = prefs.getString("usuario_id", null)

            if (usuarioId == null) {
                findNavController().navigate(R.id.action_splash_to_seleccion)
            } else {
                val nombreGuardado = prefs.getString("usuario_nombre", null)
                if (nombreGuardado.isNullOrEmpty()) {
                    val repository = GastosRepository(requireContext())
                    val usuario = repository.getUsuarioById(usuarioId)
                    if (usuario != null) repository.guardarUsuarioNombre(usuario.nombre)
                }
                findNavController().navigate(R.id.action_splash_to_lista)
            }
        }
    }
}
