package com.esteban.controldegastos.data.local.dao

import androidx.room.*
import com.esteban.controldegastos.data.local.entities.Categoria
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoriaDao {
    @Query("SELECT * FROM categorias WHERE eliminado = 0 ORDER BY nombre ASC")
    fun getAll(): Flow<List<Categoria>>

    @Query("SELECT * FROM categorias WHERE grupoCategoriaId = :grupoId AND eliminado = 0 ORDER BY nombre ASC")
    fun getByGrupo(grupoId: String): Flow<List<Categoria>>

    @Query("SELECT * FROM categorias WHERE sincronizado = 0")
    suspend fun getPendientesSync(): List<Categoria>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(categorias: List<Categoria>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(categoria: Categoria)

    @Query("UPDATE categorias SET sincronizado = 1 WHERE id = :id")
    suspend fun marcarSincronizado(id: String)
}
