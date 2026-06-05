package com.esteban.controldegastos.ui.gastos

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.google.android.material.snackbar.Snackbar
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.widget.CheckBox
import android.widget.ProgressBar
import com.esteban.controldegastos.R
import com.esteban.controldegastos.viewmodel.GastosViewModel
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.text.NumberFormat
import java.util.Locale

class ListaGastosFragment : Fragment() {

    private val viewModel: GastosViewModel by activityViewModels()
    private lateinit var adapter: GastoAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_lista_gastos, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tvEncabezado = view.findViewById<TextView>(R.id.tvEncabezado)
        val tvTotal = view.findViewById<TextView>(R.id.tvTotal)
        tvEncabezado.text = viewModel.getEncabezado()

        adapter = GastoAdapter { gasto ->
            AlertDialog.Builder(requireContext())
                .setTitle("¿Qué querés hacer?")
                .setItems(arrayOf("Editar", "Eliminar")) { _, which ->
                    when (which) {
                        0 -> {
                            val bundle = android.os.Bundle().apply { putString("gastoId", gasto.id) }
                            findNavController().navigate(R.id.action_lista_to_agregar, bundle)
                        }
                        1 -> AlertDialog.Builder(requireContext())
                            .setTitle("Eliminar gasto")
                            .setMessage("¿Querés eliminar este gasto?")
                            .setPositiveButton("Eliminar") { _, _ -> viewModel.eliminarGasto(gasto.id) }
                            .setNegativeButton("Cancelar", null)
                            .show()
                    }
                }
                .show()
        }

        view.findViewById<RecyclerView>(R.id.rvGastos).apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@ListaGastosFragment.adapter
        }

        val fmt = NumberFormat.getNumberInstance(Locale("es", "AR")).apply {
            minimumFractionDigits = 0
            maximumFractionDigits = 0
        }

        viewModel.gastos.observe(viewLifecycleOwner) { gastos ->
            adapter.submitList(gastos)
            view.findViewById<TextView>(R.id.tvVacio).visibility =
                if (gastos.isEmpty()) View.VISIBLE else View.GONE
            val total = gastos.sumOf { it.monto }
            tvTotal.text = "$ ${fmt.format(total)}"
        }

        viewModel.categorias.observe(viewLifecycleOwner) { categorias ->
            adapter.categorias = categorias
            adapter.notifyDataSetChanged()
        }

        viewModel.usuarios.observe(viewLifecycleOwner) { usuarios ->
            adapter.usuarios = usuarios
            adapter.notifyDataSetChanged()
        }

        view.findViewById<FloatingActionButton>(R.id.fabAgregar).setOnClickListener {
            findNavController().navigate(R.id.action_lista_to_agregar)
        }

        view.findViewById<CheckBox>(R.id.checkSoloMios).setOnCheckedChangeListener { _, checked ->
            viewModel.filtrarMisGastos.value = checked
        }

        view.findViewById<Button>(R.id.btnResumenCategoria).setOnClickListener {
            findNavController().navigate(R.id.action_lista_to_resumen_categoria)
        }

        view.findViewById<MaterialToolbar>(R.id.toolbar).setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_sincronizar -> {
                    viewModel.sincronizar(mostrarFeedback = true)
                    Toast.makeText(requireContext(), "Sincronizando...", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.action_cambiar_usuario -> {
                    requireContext()
                        .getSharedPreferences("sync_prefs", Context.MODE_PRIVATE)
                        .edit()
                        .remove("usuario_id")
                        .remove("usuario_nombre")
                        .apply()
                    findNavController().navigate(R.id.action_lista_to_seleccion)
                    true
                }
                R.id.action_cerrar_app -> {
                    requireActivity().finishAffinity()
                    true
                }
                else -> false
            }
        }

        val progressSync = view.findViewById<ProgressBar>(R.id.progressSync)
        viewModel.sincronizando.observe(viewLifecycleOwner) { syncing ->
            progressSync.visibility = if (syncing) View.VISIBLE else View.GONE
        }

        viewModel.syncResultado.observe(viewLifecycleOwner) { exito ->
            exito ?: return@observe
            val msg = if (exito) "Sincronización completada" else "Sin conexión, los cambios se enviarán cuando haya red"
            Snackbar.make(view, msg, Snackbar.LENGTH_LONG).show()
            viewModel.consumirSyncResultado()
        }

        // Sincronizar al abrir la pantalla (silencioso)
        viewModel.sincronizar()
    }
}
