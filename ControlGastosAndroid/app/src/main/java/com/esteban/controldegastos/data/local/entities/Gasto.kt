package com.esteban.controldegastos.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "gastos",
    foreignKeys = [
        ForeignKey(
            entity = Usuario::class,
            parentColumns = ["id"],
            childColumns = ["usuarioId"]
        ),
        ForeignKey(
            entity = Categoria::class,
            parentColumns = ["id"],
            childColumns = ["categoriaId"]
        )
    ]
)
data class Gasto(
    @PrimaryKey val id: String,
    val usuarioId: String,
    val categoriaId: String,
    val monto: Double,
    val descripcion: String?,
    val fecha: String,
    val fechaModificacion: String,
    val eliminado: Boolean = false,
    val sincronizado: Boolean = false
)
