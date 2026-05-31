package com.esteban.controldegastos.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "grupos_categorias")
data class GrupoCategoria(
    @PrimaryKey val id: String,
    val nombre: String,
    val fechaModificacion: String,
    val eliminado: Boolean = false,
    val sincronizado: Boolean = false
)
