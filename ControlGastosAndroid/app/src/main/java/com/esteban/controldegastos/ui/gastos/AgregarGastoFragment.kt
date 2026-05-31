package com.esteban.controldegastos.ui.gastos

import android.app.DatePickerDialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.esteban.controldegastos.R
import com.esteban.controldegastos.data.local.entities.Categoria
import com.esteban.controldegastos.data.local.entities.Gasto
import com.esteban.controldegastos.data.local.entities.GrupoCategoria
import com.esteban.controldegastos.viewmodel.GastosViewModel
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Calendar

class AgregarGastoFragment : Fragment() {

    private val viewModel: GastosViewModel by viewModels()
    private var grupoSeleccionado: GrupoCategoria? = null
    private var categoriaSeleccionada: Categoria? = null
    private var listaGrupos: List<GrupoCategoria> = emptyList()
    private var listaCategorias: List<Categoria> = emptyList()
    private var fechaSeleccionada: LocalDate = LocalDate.now()
    private var gastoId: String? = null
    private var gastoParaPrefill: Gasto? = null
    private var prefillHecho = false

    private lateinit var actvGrupo: MaterialAutoCompleteTextView
    private lateinit var actvCategoria: MaterialAutoCompleteTextView
    private lateinit var etMonto: TextInputEditText
    private lateinit var etDescripcion: TextInputEditText
    private lateinit var etFecha: TextInputEditText
    private lateinit var btnGuardar: Button
    private lateinit var displayFormatter: DateTimeFormatter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_agregar_gasto, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        actvGrupo = view.findViewById(R.id.actvGrupo)
        actvCategoria = view.findViewById(R.id.actvCategoria)
        etMonto = view.findViewById(R.id.etMonto)
        etDescripcion = view.findViewById(R.id.etDescripcion)
        etFecha = view.findViewById(R.id.etFecha)
        btnGuardar = view.findViewById(R.id.btnGuardar)
        displayFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

        val tilGrupo = view.findViewById<TextInputLayout>(R.id.tilGrupo)
        val tilCategoria = view.findViewById<TextInputLayout>(R.id.tilCategoria)
        val tilFecha = view.findViewById<TextInputLayout>(R.id.tilFecha)

        actvGrupo.setOnClickListener { hideKeyboard() }
        actvCategoria.setOnClickListener { hideKeyboard() }
        tilGrupo.setEndIconOnClickListener { hideKeyboard(); actvGrupo.post { actvGrupo.showDropDown() } }
        tilCategoria.setEndIconOnClickListener { hideKeyboard(); actvCategoria.post { actvCategoria.showDropDown() } }

        etFecha.setText(fechaSeleccionada.format(displayFormatter))

        val mostrarDatePicker = {
            hideKeyboard()
            val cal = Calendar.getInstance().apply {
                set(fechaSeleccionada.year, fechaSeleccionada.monthValue - 1, fechaSeleccionada.dayOfMonth)
            }
            DatePickerDialog(requireContext(), { _, year, month, day ->
                fechaSeleccionada = LocalDate.of(year, month + 1, day)
                etFecha.setText(fechaSeleccionada.format(displayFormatter))
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        etFecha.setOnClickListener { mostrarDatePicker() }
        tilFecha.setOnClickListener { mostrarDatePicker() }

        gastoId = arguments?.getString("gastoId")
        if (gastoId != null) {
            btnGuardar.text = "Guardar cambios"
            viewModel.cargarGasto(gastoId!!) { gasto ->
                gasto ?: return@cargarGasto
                gastoParaPrefill = gasto
                val montoStr = if (gasto.monto == gasto.monto.toLong().toDouble())
                    gasto.monto.toLong().toString() else gasto.monto.toString()
                etMonto.setText(montoStr)
                etDescripcion.setText(gasto.descripcion ?: "")
                fechaSeleccionada = LocalDate.parse(gasto.fecha.take(10))
                etFecha.setText(fechaSeleccionada.format(displayFormatter))
                intentarPrefill()
            }
        }

        viewModel.gruposCategorias.observe(viewLifecycleOwner) { grupos ->
            listaGrupos = grupos
            val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, grupos.map { it.nombre })
            actvGrupo.setAdapter(adapter)
            intentarPrefill()
        }

        viewModel.categorias.observe(viewLifecycleOwner) { intentarPrefill() }

        actvGrupo.setOnItemClickListener { _, _, position, _ ->
            grupoSeleccionado = listaGrupos[position]
            categoriaSeleccionada = null
            actvCategoria.setText("")
            grupoSeleccionado?.let { grupo ->
                viewModel.getCategoriasPorGrupo(grupo.id).observe(viewLifecycleOwner) { categorias ->
                    listaCategorias = categorias
                    val catAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, categorias.map { it.nombre })
                    actvCategoria.setAdapter(catAdapter)
                }
            }
        }

        actvCategoria.setOnItemClickListener { _, _, position, _ ->
            categoriaSeleccionada = listaCategorias[position]
        }

        btnGuardar.setOnClickListener {
            hideKeyboard()
            val montoStr = etMonto.text.toString()
            val descripcion = etDescripcion.text.toString().ifBlank { null }
            when {
                montoStr.isBlank() -> Toast.makeText(requireContext(), "Ingresá el monto", Toast.LENGTH_SHORT).show()
                categoriaSeleccionada == null -> Toast.makeText(requireContext(), "Elegí una categoría", Toast.LENGTH_SHORT).show()
                else -> {
                    val monto = montoStr.toDoubleOrNull()
                    if (monto == null || monto <= 0) {
                        Toast.makeText(requireContext(), "Monto inválido", Toast.LENGTH_SHORT).show()
                        return@setOnClickListener
                    }
                    val fechaStr = fechaSeleccionada.toString()
                    if (gastoId != null) {
                        viewModel.editarGasto(gastoId!!, categoriaSeleccionada!!.id, monto, descripcion, fechaStr) {
                            findNavController().popBackStack()
                        }
                    } else {
                        viewModel.agregarGasto(categoriaSeleccionada!!.id, monto, descripcion, fechaStr) {
                            findNavController().popBackStack()
                        }
                    }
                }
            }
        }
    }

    private fun intentarPrefill() {
        if (prefillHecho || gastoId == null) return
        val gasto = gastoParaPrefill ?: return
        if (listaGrupos.isEmpty()) return
        val todasCategorias = viewModel.categorias.value
        if (todasCategorias.isNullOrEmpty()) return

        val cat = todasCategorias.firstOrNull { it.id == gasto.categoriaId } ?: return
        val grupo = listaGrupos.firstOrNull { it.id == cat.grupoCategoriaId } ?: return

        grupoSeleccionado = grupo
        actvGrupo.setText(grupo.nombre, false)

        viewModel.getCategoriasPorGrupo(grupo.id).observe(viewLifecycleOwner) { cats ->
            listaCategorias = cats
            val catAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, cats.map { it.nombre })
            actvCategoria.setAdapter(catAdapter)
            if (!prefillHecho) {
                val selectedCat = cats.firstOrNull { it.id == gasto.categoriaId }
                if (selectedCat != null) {
                    categoriaSeleccionada = selectedCat
                    actvCategoria.setText(selectedCat.nombre, false)
                    prefillHecho = true
                }
            }
        }
    }

    private fun hideKeyboard() {
        val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(requireView().windowToken, 0)
    }
}
