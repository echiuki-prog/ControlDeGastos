package com.esteban.controldegastos.ui.gastos

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.esteban.controldegastos.R
import com.esteban.controldegastos.data.local.entities.ResumenCategoria
import java.text.NumberFormat
import java.util.Locale

class ResumenCategoriaAdapter : ListAdapter<ResumenCategoria, ResumenCategoriaAdapter.ViewHolder>(DiffCallback()) {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNombre: TextView = view.findViewById(R.id.tvCategoriaNombre)
        val tvTotal: TextView = view.findViewById(R.id.tvCategoriaTotal)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_resumen_categoria, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        holder.tvNombre.text = item.nombre
        holder.tvTotal.text = formatear(item.total)
    }

    private fun formatear(monto: Double): String {
        val fmt = NumberFormat.getNumberInstance(Locale("es", "AR")).apply {
            minimumFractionDigits = 0
            maximumFractionDigits = 0
        }
        return "$ ${fmt.format(monto)}"
    }

    class DiffCallback : DiffUtil.ItemCallback<ResumenCategoria>() {
        override fun areItemsTheSame(a: ResumenCategoria, b: ResumenCategoria) = a.nombre == b.nombre
        override fun areContentsTheSame(a: ResumenCategoria, b: ResumenCategoria) = a == b
    }
}
