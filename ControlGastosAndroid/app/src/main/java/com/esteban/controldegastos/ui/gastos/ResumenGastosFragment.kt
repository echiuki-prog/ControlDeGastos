package com.esteban.controldegastos.ui.gastos

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.esteban.controldegastos.R
import com.esteban.controldegastos.viewmodel.GastosViewModel
import java.text.NumberFormat
import java.util.Locale

class ResumenGastosFragment : Fragment() {

    private val viewModel: GastosViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_resumen_gastos, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<TextView>(R.id.tvResumenEncabezado).text = "Resumen - ${viewModel.getMesAnioFormateado()}"

        val adapter = ResumenGrupoAdapter()
        view.findViewById<RecyclerView>(R.id.rvResumen).apply {
            layoutManager = LinearLayoutManager(requireContext())
            this.adapter = adapter
        }

        val fmt = NumberFormat.getNumberInstance(Locale("es", "AR")).apply {
            minimumFractionDigits = 0
            maximumFractionDigits = 0
        }

        viewModel.resumenPorGrupo.observe(viewLifecycleOwner) { items ->
            adapter.submitList(items)
            val total = items.sumOf { it.total }
            view.findViewById<TextView>(R.id.tvResumenTotal).text = "$ ${fmt.format(total)}"
        }
    }
}
