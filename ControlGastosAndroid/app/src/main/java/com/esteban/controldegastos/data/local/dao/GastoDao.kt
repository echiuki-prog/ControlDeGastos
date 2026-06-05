package com.esteban.controldegastos.data.local.dao

import androidx.room.*
import com.esteban.controldegastos.data.local.entities.Gasto
import com.esteban.controldegastos.data.local.entities.ResumenCategoria
import com.esteban.controldegastos.data.local.entities.ResumenGrupo
import kotlinx.coroutines.flow.Flow

@Dao
interface GastoDao {
    @Query("SELECT * FROM gastos WHERE eliminado = 0 ORDER BY fecha DESC")
    fun getAll(): Flow<List<Gasto>>

    @Query("SELECT * FROM gastos WHERE eliminado = 0 AND fecha LIKE :mesPrefix ORDER BY fecha DESC")
    fun getByMes(mesPrefix: String): Flow<List<Gasto>>

    @Query("SELECT * FROM gastos WHERE eliminado = 0 AND fecha LIKE :mesPrefix AND usuarioId = :usuarioId ORDER BY fecha DESC")
    fun getByMesYUsuario(mesPrefix: String, usuarioId: String): Flow<List<Gasto>>

    @Query("""
        SELECT gc.nombre AS nombre, SUM(g.monto) AS total
        FROM gastos g
        INNER JOIN categorias c ON g.categoriaId = c.id
        INNER JOIN grupos_categorias gc ON c.grupoCategoriaId = gc.id
        WHERE g.eliminado = 0 AND g.fecha LIKE :mesPrefix
        GROUP BY gc.id
        ORDER BY total DESC
    """)
    fun getResumenPorGrupo(mesPrefix: String): Flow<List<ResumenGrupo>>

    @Query("""
        SELECT gc.nombre AS nombre, SUM(g.monto) AS total
        FROM gastos g
        INNER JOIN categorias c ON g.categoriaId = c.id
        INNER JOIN grupos_categorias gc ON c.grupoCategoriaId = gc.id
        WHERE g.eliminado = 0 AND g.fecha LIKE :mesPrefix AND g.usuarioId = :usuarioId
        GROUP BY gc.id
        ORDER BY total DESC
    """)
    fun getResumenPorGrupoYUsuario(mesPrefix: String, usuarioId: String): Flow<List<ResumenGrupo>>

    @Query("SELECT * FROM gastos WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): Gasto?

    @Query("SELECT * FROM gastos WHERE sincronizado = 0")
    suspend fun getPendientesSync(): List<Gasto>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(gastos: List<Gasto>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(gasto: Gasto)

    @Query("UPDATE gastos SET sincronizado = 1 WHERE id = :id")
    suspend fun marcarSincronizado(id: String)

    @Query("UPDATE gastos SET eliminado = 1, sincronizado = 0, fechaModificacion = :fechaModificacion WHERE id = :id")
    suspend fun eliminar(id: String, fechaModificacion: String)

    @Query("""
        SELECT c.nombre AS nombre, SUM(g.monto) AS total
        FROM gastos g
        INNER JOIN categorias c ON g.categoriaId = c.id
        WHERE g.eliminado = 0 AND g.fecha LIKE :mesPrefix
        GROUP BY c.id
        ORDER BY total DESC
    """)
    fun getResumenPorCategoria(mesPrefix: String): Flow<List<ResumenCategoria>>

    @Query("""
        SELECT c.nombre AS nombre, SUM(g.monto) AS total
        FROM gastos g
        INNER JOIN categorias c ON g.categoriaId = c.id
        WHERE g.eliminado = 0 AND g.fecha LIKE :mesPrefix AND c.grupoCategoriaId = :grupoId
        GROUP BY c.id
        ORDER BY total DESC
    """)
    fun getResumenPorCategoriaYGrupo(mesPrefix: String, grupoId: String): Flow<List<ResumenCategoria>>
}
