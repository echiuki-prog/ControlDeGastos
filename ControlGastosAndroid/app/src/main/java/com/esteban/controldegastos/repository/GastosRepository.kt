package com.esteban.controldegastos.repository

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.esteban.controldegastos.data.local.AppDatabase
import com.esteban.controldegastos.data.local.entities.*
import com.esteban.controldegastos.data.remote.ApiService
import com.esteban.controldegastos.data.remote.*
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.time.format.DateTimeFormatter
import java.util.UUID

class GastosRepository(context: Context) {

    private val db = AppDatabase.getInstance(context)
    private val api = ApiService.create()
    private val prefs: SharedPreferences =
        context.getSharedPreferences("sync_prefs", Context.MODE_PRIVATE)

    // ── Usuario ──────────────────────────────────────────────────────────────

    fun getUsuarioId(): String = prefs.getString("usuario_id", "") ?: ""

    fun guardarUsuarioId(id: String) {
        prefs.edit().putString("usuario_id", id).apply()
    }

    fun guardarUsuarioNombre(nombre: String) {
        prefs.edit().putString("usuario_nombre", nombre).apply()
    }

    private fun getUltimaSincronizacion(): String {
        return prefs.getString("ultima_sincronizacion", "2000-01-01T00:00:00Z")!!
    }

    private fun guardarUltimaSincronizacion(fecha: String) {
        prefs.edit().putString("ultima_sincronizacion", fecha).apply()
    }

    // ── Consultas locales ────────────────────────────────────────────────────

    fun getGastos(): Flow<List<Gasto>> = db.gastoDao().getAll()
    fun getGastosPorMes(mesPrefix: String): Flow<List<Gasto>> = db.gastoDao().getByMes("$mesPrefix%")
    fun getGastosPorMesYUsuario(mesPrefix: String, usuarioId: String): Flow<List<Gasto>> = db.gastoDao().getByMesYUsuario("$mesPrefix%", usuarioId)
    fun getResumenPorGrupo(mesPrefix: String): Flow<List<ResumenGrupo>> = db.gastoDao().getResumenPorGrupo("$mesPrefix%")
    fun getResumenPorGrupoYUsuario(mesPrefix: String, usuarioId: String): Flow<List<ResumenGrupo>> = db.gastoDao().getResumenPorGrupoYUsuario("$mesPrefix%", usuarioId)
    fun getResumenPorCategoria(mesPrefix: String): Flow<List<com.esteban.controldegastos.data.local.entities.ResumenCategoria>> = db.gastoDao().getResumenPorCategoria("$mesPrefix%")
    fun getResumenPorCategoriaYGrupo(mesPrefix: String, grupoId: String): Flow<List<com.esteban.controldegastos.data.local.entities.ResumenCategoria>> = db.gastoDao().getResumenPorCategoriaYGrupo("$mesPrefix%", grupoId)
    fun getCategorias(): Flow<List<Categoria>> = db.categoriaDao().getAll()
    fun getCategoriasPorGrupo(grupoId: String): Flow<List<Categoria>> =
        db.categoriaDao().getByGrupo(grupoId)
    fun getGruposCategorias(): Flow<List<GrupoCategoria>> = db.grupoCategoriaDao().getAll()
    fun getUsuarios(): Flow<List<Usuario>> = db.usuarioDao().getAll()
    suspend fun getUsuarioById(id: String): Usuario? = db.usuarioDao().getById(id)
    suspend fun getUsuarioByNombre(nombre: String): Usuario? = db.usuarioDao().getByNombre(nombre)
    suspend fun getGastoById(id: String): Gasto? = db.gastoDao().getById(id)

    // ── Alta / edición / baja de gastos ─────────────────────────────────────

    suspend fun insertarGasto(gasto: Gasto) {
        db.gastoDao().insert(gasto.copy(sincronizado = false))
    }

    suspend fun eliminarGasto(id: String) {
        val ahora = ahora()
        db.gastoDao().eliminar(id, ahora)
    }

    suspend fun editarGasto(gasto: Gasto) {
        db.gastoDao().insert(gasto)
    }

    // ── Sincronización ───────────────────────────────────────────────────────

    suspend fun sincronizar() {
        val usuarioId = getUsuarioId()
        if (usuarioId.isEmpty()) {
            syncInicial()
            return
        }
        val ultimaSync = getUltimaSincronizacion()

        // Recopilar pendientes locales
        val gastosPendientes = db.gastoDao().getPendientesSync().map {
            GastoSyncDto(it.id, it.usuarioId, it.categoriaId, it.monto,
                it.descripcion, it.fecha, it.fechaModificacion, it.eliminado)
        }
        val categoriasPendientes = db.categoriaDao().getPendientesSync().map {
            CategoriaSyncDto(it.id, it.nombre, it.grupoCategoriaId,
                it.fechaModificacion, it.eliminado)
        }
        val gruposPendientes = db.grupoCategoriaDao().getPendientesSync().map {
            GrupoCategoriaSyncDto(it.id, it.nombre, it.fechaModificacion, it.eliminado)
        }

        val request = com.esteban.controldegastos.data.remote.SyncRequest(
            usuarioId = usuarioId,
            ultimaSincronizacion = ultimaSync,
            gastos = gastosPendientes,
            categorias = categoriasPendientes,
            gruposCategorias = gruposPendientes
        )

        Log.d("SYNC", "Calling api.sincronizar...")
        val response = api.sincronizar(request)
        Log.d("SYNC", "Got response: grupos=${response.gruposCategorias.size} cats=${response.categorias.size} gastos=${response.gastos.size}")

        // Guardar en orden correcto respetando FK: grupos → categorias → gastos
        db.grupoCategoriaDao().insertAll(response.gruposCategorias.map {
            GrupoCategoria(it.id, it.nombre, it.fechaModificacion, it.eliminado, sincronizado = true)
        })
        db.categoriaDao().insertAll(response.categorias.map {
            Categoria(it.id, it.nombre, it.grupoCategoriaId,
                it.fechaModificacion, it.eliminado, sincronizado = true)
        })
        db.gastoDao().insertAll(response.gastos.map {
            Gasto(it.id, it.usuarioId, it.categoriaId, it.monto,
                it.descripcion, it.fecha, it.fechaModificacion, it.eliminado, sincronizado = true)
        })
        Log.d("SYNC", "Inserted grupos=${response.gruposCategorias.size} cats=${response.categorias.size} gastos=${response.gastos.size}")

        // Marcar locales como sincronizados
        gastosPendientes.forEach { db.gastoDao().marcarSincronizado(it.id) }
        categoriasPendientes.forEach { db.categoriaDao().marcarSincronizado(it.id) }
        gruposPendientes.forEach { db.grupoCategoriaDao().marcarSincronizado(it.id) }

        guardarUltimaSincronizacion(response.fechaSincronizacion)
    }

    suspend fun syncInicial() {
        Log.d("SYNC", "syncInicial: calling api.syncInicial...")
        val response = api.syncInicial()
        Log.d("SYNC", "syncInicial: got response grupos=${response.gruposCategorias.size}")

        // Orden correcto respetando FK: grupos → categorias → usuarios → gastos
        db.grupoCategoriaDao().insertAll(response.gruposCategorias.map {
            GrupoCategoria(it.id, it.nombre, it.fechaModificacion, it.eliminado, sincronizado = true)
        })
        db.categoriaDao().insertAll(response.categorias.map {
            Categoria(it.id, it.nombre, it.grupoCategoriaId,
                it.fechaModificacion, it.eliminado, sincronizado = true)
        })
        val usuarios = api.getUsuarios()
        db.usuarioDao().insertAll(usuarios.map {
            Usuario(it.id, it.nombre)
        })
        db.gastoDao().insertAll(response.gastos.map {
            Gasto(it.id, it.usuarioId, it.categoriaId, it.monto,
                it.descripcion, it.fecha, it.fechaModificacion, it.eliminado, sincronizado = true)
        })

        guardarUltimaSincronizacion(response.fechaSincronizacion)
    }

    // ── Utilidades ───────────────────────────────────────────────────────────

    private fun ahora(): String =
        DateTimeFormatter.ISO_INSTANT.format(Instant.now())

    fun nuevoId(): String = UUID.randomUUID().toString()
}
