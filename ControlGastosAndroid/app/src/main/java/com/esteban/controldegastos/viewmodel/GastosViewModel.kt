package com.esteban.controldegastos.viewmodel

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.esteban.controldegastos.data.local.AppDatabase
import com.esteban.controldegastos.data.local.entities.Categoria
import com.esteban.controldegastos.data.local.entities.Gasto
import com.esteban.controldegastos.data.local.entities.GrupoCategoria
import com.esteban.controldegastos.data.local.entities.ResumenCategoria
import com.esteban.controldegastos.data.local.entities.ResumenGrupo
import com.esteban.controldegastos.data.local.entities.Usuario
import com.esteban.controldegastos.repository.GastosRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

data class FiltroCategoria(val mes: String, val grupoId: String?)

class GastosViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GastosRepository(application)

    private val mesActualPrefix = YearMonth.now().toString() // "2026-05"
    private val _sincronizando = MutableLiveData(false)
    val sincronizando: LiveData<Boolean> = _sincronizando

    private val _syncResultado = MutableLiveData<Boolean?>()
    val syncResultado: LiveData<Boolean?> = _syncResultado

    val filtrarMisGastos = MutableLiveData(false)
    private val usuarioActualId: String get() = repository.getUsuarioId()

    val gastos: LiveData<List<Gasto>> = filtrarMisGastos.switchMap { filtrar ->
        if (filtrar) repository.getGastosPorMesYUsuario(mesActualPrefix, usuarioActualId).asLiveData()
        else repository.getGastosPorMes(mesActualPrefix).asLiveData()
    }
    val resumenPorGrupo: LiveData<List<ResumenGrupo>> = filtrarMisGastos.switchMap { filtrar ->
        if (filtrar) repository.getResumenPorGrupoYUsuario(mesActualPrefix, usuarioActualId).asLiveData()
        else repository.getResumenPorGrupo(mesActualPrefix).asLiveData()
    }
    val filtroCategoria = MutableLiveData(FiltroCategoria(YearMonth.now().toString(), null))
    val resumenPorCategoria: LiveData<List<ResumenCategoria>> = filtroCategoria.switchMap { f ->
        if (f.grupoId == null)
            repository.getResumenPorCategoria(f.mes).asLiveData()
        else
            repository.getResumenPorCategoriaYGrupo(f.mes, f.grupoId).asLiveData()
    }
    val resumenPorGrupoFiltrado: LiveData<List<ResumenGrupo>> = filtroCategoria.switchMap { f ->
        repository.getResumenPorGrupo(f.mes).asLiveData()
    }

    val categorias: LiveData<List<Categoria>> = repository.getCategorias().asLiveData()
    val gruposCategorias: LiveData<List<GrupoCategoria>> = repository.getGruposCategorias().asLiveData()
    val usuarios: LiveData<List<Usuario>> = repository.getUsuarios().asLiveData()

    fun getCategoriasPorGrupo(grupoId: String): LiveData<List<Categoria>> =
        repository.getCategoriasPorGrupo(grupoId).asLiveData()

    fun getUsuarioActualNombre(): String {
        val prefs = getApplication<Application>()
            .getSharedPreferences("sync_prefs", Context.MODE_PRIVATE)
        return prefs.getString("usuario_nombre", "") ?: ""
    }

    fun getMesAnioFormateado(): String {
        val formatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale("es"))
        return LocalDate.now().format(formatter).replaceFirstChar { it.uppercase() }
    }

    fun getEncabezado(): String {
        return "${getUsuarioActualNombre()} - ${getMesAnioFormateado()}"
    }

    fun agregarGasto(categoriaId: String, monto: Double, descripcion: String?, fecha: String, onGuardado: () -> Unit) {
        viewModelScope.launch {
            val ahoraInstant = Instant.now()
            val ahora = DateTimeFormatter.ISO_INSTANT.format(ahoraInstant)
            val timePart = DateTimeFormatter.ofPattern("HH:mm:ss").withZone(ZoneOffset.UTC).format(ahoraInstant)
            val usuarioId = resolverUsuarioId()
            val gasto = Gasto(
                id = UUID.randomUUID().toString(),
                usuarioId = usuarioId,
                categoriaId = categoriaId,
                monto = monto,
                descripcion = descripcion,
                fecha = "${fecha}T${timePart}Z",
                fechaModificacion = ahora,
                eliminado = false,
                sincronizado = false
            )
            repository.insertarGasto(gasto)
            withContext(Dispatchers.Main) { onGuardado() }
        }
    }

    fun eliminarGasto(id: String) {
        viewModelScope.launch {
            repository.eliminarGasto(id)
        }
    }

    fun cargarGasto(id: String, onCargado: (com.esteban.controldegastos.data.local.entities.Gasto?) -> Unit) {
        viewModelScope.launch {
            val gasto = repository.getGastoById(id)
            withContext(Dispatchers.Main) { onCargado(gasto) }
        }
    }

    fun editarGasto(gastoId: String, categoriaId: String, monto: Double, descripcion: String?, fecha: String, onGuardado: () -> Unit) {
        viewModelScope.launch {
            val original = repository.getGastoById(gastoId) ?: return@launch
            val ahora = DateTimeFormatter.ISO_INSTANT.format(Instant.now())
            val updated = original.copy(
                categoriaId = categoriaId,
                monto = monto,
                descripcion = descripcion,
                fecha = "${fecha}${original.fecha.substring(10)}",
                fechaModificacion = ahora,
                sincronizado = false
            )
            repository.editarGasto(updated)
            withContext(Dispatchers.Main) { onGuardado() }
        }
    }

    fun sincronizar(mostrarFeedback: Boolean = false) {
        viewModelScope.launch {
            _sincronizando.value = true
            val exito = try {
                repository.sincronizar()
                true
            } catch (e: retrofit2.HttpException) {
                val body = e.response()?.errorBody()?.string() ?: "(sin body)"
                Log.e("SYNC", "Error HTTP ${e.code()}: $body")
                false
            } catch (e: Exception) {
                Log.e("SYNC", "Error al sincronizar: ${e.javaClass.simpleName} - ${e.message}")
                false
            }
            _sincronizando.value = false
            if (mostrarFeedback) _syncResultado.value = exito
        }
    }

    fun consumirSyncResultado() {
        _syncResultado.value = null
    }

    private suspend fun resolverUsuarioId(): String {
        val prefs = getApplication<Application>()
            .getSharedPreferences("sync_prefs", Context.MODE_PRIVATE)
        val nombre = prefs.getString("usuario_nombre", "") ?: ""
        val db = AppDatabase.getInstance(getApplication())
        val usuarios = db.usuarioDao().getAll().first()
        return usuarios.firstOrNull { it.nombre == nombre }?.id ?: ""
    }
}
