package com.esteban.controldegastos.ui.gastos

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.esteban.controldegastos.R
import com.esteban.controldegastos.viewmodel.FiltroCategoria
import com.esteban.controldegastos.viewmodel.GastosViewModel
import java.text.NumberFormat
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

class ResumenCategoriaFragment : Fragment() {

    private val viewModel: GastosViewModel by activityViewModels()
    private var mesActual = YearMonth.now()
    private var grupoSeleccionadoId: String? = null
    private var spinnerInited = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_resumen_categoria, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tvMes = view.findViewById<TextView>(R.id.tvMesActual)
        val btnAnterior = view.findViewById<Button>(R.id.btnMesAnterior)
        val btnSiguiente = view.findViewById<Button>(R.id.btnMesSiguiente)
        val spinner = view.findViewById<Spinner>(R.id.spinnerGrupo)
        val llGrupos = view.findViewById<LinearLayout>(R.id.llGrupos)
        val llCategorias = view.findViewById<LinearLayout>(R.id.llCategorias)
        val tvTotalGrupos = view.findViewById<TextView>(R.id.tvTotalGrupos)
        val tvTotalCategorias = view.findViewById<TextView>(R.id.tvTotalCategorias)

        tvMes.text = formatearMes(mesActual)

        btnAnterior.setOnClickListener {
            mesActual = mesActual.minusMonths(1)
            tvMes.text = formatearMes(mesActual)
            actualizarFiltro()
        }

        btnSiguiente.setOnClickListener {
            mesActual = mesActual.plusMonths(1)
            tvMes.text = formatearMes(mesActual)
            actualizarFiltro()
        }

        viewModel.gruposCategorias.observe(viewLifecycleOwner) { grupos ->
            val items = mutableListOf(GrupoItem(null, "Todos los grupos"))
            grupos.filter { !it.eliminado }.forEach { items.add(GrupoItem(it.id, it.nombre)) }
            val spinnerAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, items)
            spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerInited = false
            spinner.adapter = spinnerAdapter
            val posActual = items.indexOfFirst { it.id == grupoSeleccionadoId }
            if (posActual >= 0) spinner.setSelection(posActual)
        }

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, v: View?, position: Int, id: Long) {
                if (!spinnerInited) { spinnerInited = true; return }
                grupoSeleccionadoId = (parent.getItemAtPosition(position) as GrupoItem).id
                actualizarFiltro()
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        viewModel.resumenPorGrupoFiltrado.observe(viewLifecycleOwner) { items ->
            llGrupos.removeAllViews()
            items.forEach { item ->
                val row = LayoutInflater.from(requireContext())
                    .inflate(R.layout.item_resumen_grupo, llGrupos, false)
                row.findViewById<TextView>(R.id.tvGrupoNombre).text = item.nombre
                row.findViewById<TextView>(R.id.tvGrupoTotal).text = formatear(item.total)
                llGrupos.addView(row)
            }
            tvTotalGrupos.text = formatear(items.sumOf { it.total })
        }

        viewModel.resumenPorCategoria.observe(viewLifecycleOwner) { items ->
            llCategorias.removeAllViews()
            items.forEach { item ->
                val row = LayoutInflater.from(requireContext())
                    .inflate(R.layout.item_resumen_categoria, llCategorias, false)
                row.findViewById<TextView>(R.id.tvCategoriaNombre).text = item.nombre
                row.findViewById<TextView>(R.id.tvCategoriaTotal).text = formatear(item.total)
                llCategorias.addView(row)
            }
            tvTotalCategorias.text = formatear(items.sumOf { it.total })
        }
    }

    private fun actualizarFiltro() {
        viewModel.filtroCategoria.value = FiltroCategoria(mesActual.toString(), grupoSeleccionadoId)
    }

    private fun formatearMes(ym: YearMonth): String {
        val formatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale("es"))
        return ym.format(formatter).replaceFirstChar { it.uppercase() }
    }

    private fun formatear(monto: Double): String {
        val fmt = NumberFormat.getNumberInstance(Locale("es", "AR")).apply {
            minimumFractionDigits = 0
            maximumFractionDigits = 0
        }
        return "$ ${fmt.format(monto)}"
    }

    private data class GrupoItem(val id: String?, val nombre: String) {
        override fun toString() = nombre
    }
}
