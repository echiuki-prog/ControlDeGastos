package com.esteban.controldegastos.data.local.dao

import androidx.room.*
import com.esteban.controldegastos.data.local.entities.GrupoCategoria
import kotlinx.coroutines.flow.Flow

@Dao
interface GrupoCategoriaDao {
    @Query("SELECT * FROM grupos_categorias WHERE eliminado = 0 ORDER BY nombre ASC")
    fun getAll(): Flow<List<GrupoCategoria>>

    @Query("SELECT * FROM grupos_categorias WHERE sincronizado = 0")
    suspend fun getPendientesSync(): List<GrupoCategoria>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(grupos: List<GrupoCategoria>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(grupo: GrupoCategoria)

    @Query("UPDATE grupos_categorias SET sincronizado = 1 WHERE id = :id")
    suspend fun marcarSincronizado(id: String)
}
