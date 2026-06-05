package com.esteban.controldegastos.ui.gastos

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.esteban.controldegastos.R
import com.esteban.controldegastos.data.local.entities.Categoria
import com.esteban.controldegastos.data.local.entities.Gasto
import com.esteban.controldegastos.data.local.entities.Usuario
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class GastoAdapter(
    private val onItemClick: (Gasto) -> Unit
) : ListAdapter<Gasto, GastoAdapter.ViewHolder>(DiffCallback()) {

    var categorias: List<Categoria> = emptyList()
    var usuarios: List<Usuario> = emptyList()

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvCategoria: TextView = view.findViewById(R.id.tvCategoria)
        val tvMonto: TextView = view.findViewById(R.id.tvMonto)
        val tvDescripcion: TextView = view.findViewById(R.id.tvDescripcion)
        val tvFecha: TextView = view.findViewById(R.id.tvFecha)
        val tvUsuario: TextView = view.findViewById(R.id.tvUsuario)
        val ivPendingSync: ImageView = view.findViewById(R.id.ivPendingSync)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_gasto, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val gasto = getItem(position)
        val categoria = categorias.firstOrNull { it.id == gasto.categoriaId }
        val usuario = usuarios.firstOrNull { it.id == gasto.usuarioId }

        holder.tvCategoria.text = categoria?.nombre ?: "Sin categoría"
        holder.tvMonto.text = formatearMonto(gasto.monto)
        holder.tvDescripcion.text = gasto.descripcion ?: ""
        holder.tvDescripcion.visibility = if (gasto.descripcion.isNullOrEmpty()) View.GONE else View.VISIBLE
        holder.tvFecha.text = formatearFecha(gasto.fecha)
        holder.tvUsuario.text = usuario?.nombre ?: ""

        holder.ivPendingSync.visibility = if (gasto.sincronizado) View.GONE else View.VISIBLE

        holder.itemView.setOnClickListener { onItemClick(gasto) }
    }

    private fun formatearFecha(fecha: String): String {
        return try {
            val date = LocalDate.parse(fecha.take(10))
            date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        } catch (e: Exception) {
            fecha.take(10)
        }
    }

    private fun formatearMonto(monto: Double): String {
        val format = NumberFormat.getNumberInstance(Locale("es", "AR"))
        format.minimumFractionDigits = 0
        format.maximumFractionDigits = 0
        return "$ ${format.format(monto)}"
    }

    class DiffCallback : DiffUtil.ItemCallback<Gasto>() {
        override fun areItemsTheSame(a: Gasto, b: Gasto) = a.id == b.id
        override fun areContentsTheSame(a: Gasto, b: Gasto) = a == b
    }
}
