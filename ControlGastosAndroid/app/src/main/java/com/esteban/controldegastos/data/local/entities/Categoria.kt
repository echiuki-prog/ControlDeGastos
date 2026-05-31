package com.esteban.controldegastos.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "categorias",
    foreignKeys = [
        ForeignKey(
            entity = GrupoCategoria::class,
            parentColumns = ["id"],
            childColumns = ["grupoCategoriaId"]
        )
    ]
)
data class Categoria(
    @PrimaryKey val id: String,
    val nombre: String,
    val grupoCategoriaId: String,
    val fechaModificacion: String,
    val eliminado: Boolean = false,
    val sincronizado: Boolean = false
)
