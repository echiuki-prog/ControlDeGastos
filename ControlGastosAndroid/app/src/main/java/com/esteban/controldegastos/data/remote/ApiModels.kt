package com.esteban.controldegastos.data.remote

data class SyncRequest(
    val usuarioId: String,
    val ultimaSincronizacion: String,
    val gastos: List<GastoSyncDto> = emptyList(),
    val categorias: List<CategoriaSyncDto> = emptyList(),
    val gruposCategorias: List<GrupoCategoriaSyncDto> = emptyList()
)

data class SyncResponse(
    val gastos: List<GastoSyncDto>,
    val categorias: List<CategoriaSyncDto>,
    val gruposCategorias: List<GrupoCategoriaSyncDto>,
    val fechaSincronizacion: String
)

data class GastoSyncDto(
    val id: String,
    val usuarioId: String,
    val categoriaId: String,
    val monto: Double,
    val descripcion: String?,
    val fecha: String,
    val fechaModificacion: String,
    val eliminado: Boolean
)

data class CategoriaSyncDto(
    val id: String,
    val nombre: String,
    val grupoCategoriaId: String,
    val fechaModificacion: String,
    val eliminado: Boolean
)

data class GrupoCategoriaSyncDto(
    val id: String,
    val nombre: String,
    val fechaModificacion: String,
    val eliminado: Boolean
)

data class UsuarioDto(
    val id: String,
    val nombre: String
)

