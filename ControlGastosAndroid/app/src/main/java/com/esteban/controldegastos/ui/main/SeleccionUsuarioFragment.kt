package com.esteban.controldegastos.ui.main

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.esteban.controldegastos.R
import com.esteban.controldegastos.repository.GastosRepository
import kotlinx.coroutines.launch

class SeleccionUsuarioFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_seleccion_usuario, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val repository = GastosRepository(requireContext())

        view.findViewById<Button>(R.id.btnEsteban).setOnClickListener {
            seleccionarUsuario("Esteban", repository)
        }
        view.findViewById<Button>(R.id.btnMarina).setOnClickListener {
            seleccionarUsuario("Marina", repository)
        }
    }

    private fun seleccionarUsuario(nombre: String, repository: GastosRepository) {
        lifecycleScope.launch {
            try {
                repository.syncInicial()
            } catch (e: Exception) {
                android.util.Log.e("SYNC", "syncInicial failed: ${e.javaClass.simpleName}: ${e.message}", e)
            }

            val usuario = repository.getUsuarioByNombre(nombre)
            if (usuario != null) {
                repository.guardarUsuarioId(usuario.id)
                repository.guardarUsuarioNombre(nombre)
            }

            findNavController().navigate(R.id.action_seleccion_to_lista)
        }
    }
}
