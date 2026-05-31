using Microsoft.EntityFrameworkCore;
using ControlDeGastos.API.Data;
using ControlDeGastos.API.DTOs;
using ControlDeGastos.API.Models;

namespace ControlDeGastos.API.Services;

public class SyncService
{
    private readonly AppDbContext _db;

    public SyncService(AppDbContext db)
    {
        _db = db;
    }

    public async Task<SyncResponseDto> SincronizarAsync(SyncRequestDto request)
    {
        // 1. Procesar grupos de categorias
        foreach (var dto in request.GruposCategorias)
        {
            var existente = await _db.GruposCategorias.FindAsync(dto.Id);
            if (existente == null)
            {
                _db.GruposCategorias.Add(new GrupoCategoria
                {
                    Id = dto.Id,
                    Nombre = dto.Nombre,
                    FechaModificacion = dto.FechaModificacion,
                    Eliminado = dto.Eliminado
                });
            }
            else if (dto.FechaModificacion > existente.FechaModificacion)
            {
                existente.Nombre = dto.Nombre;
                existente.FechaModificacion = dto.FechaModificacion;
                existente.Eliminado = dto.Eliminado;
            }
        }

        // 2. Procesar categorias
        foreach (var dto in request.Categorias)
        {
            var existente = await _db.Categorias.FindAsync(dto.Id);
            if (existente == null)
            {
                _db.Categorias.Add(new Categoria
                {
                    Id = dto.Id,
                    Nombre = dto.Nombre,
                    GrupoCategoriaId = dto.GrupoCategoriaId,
                    FechaModificacion = dto.FechaModificacion,
                    Eliminado = dto.Eliminado
                });
            }
            else if (dto.FechaModificacion > existente.FechaModificacion)
            {
                existente.Nombre = dto.Nombre;
                existente.GrupoCategoriaId = dto.GrupoCategoriaId;
                existente.FechaModificacion = dto.FechaModificacion;
                existente.Eliminado = dto.Eliminado;
            }
        }

        // 3. Procesar gastos
        foreach (var dto in request.Gastos)
        {
            var existente = await _db.Gastos.FindAsync(dto.Id);
            if (existente == null)
            {
                _db.Gastos.Add(new Gasto
                {
                    Id = dto.Id,
                    UsuarioId = dto.UsuarioId,
                    CategoriaId = dto.CategoriaId,
                    Monto = dto.Monto,
                    Descripcion = dto.Descripcion,
                    Fecha = dto.Fecha,
                    FechaModificacion = dto.FechaModificacion,
                    Eliminado = dto.Eliminado
                });
            }
            else if (dto.FechaModificacion > existente.FechaModificacion)
            {
                existente.CategoriaId = dto.CategoriaId;
                existente.Monto = dto.Monto;
                existente.Descripcion = dto.Descripcion;
                existente.Fecha = dto.Fecha;
                existente.FechaModificacion = dto.FechaModificacion;
                existente.Eliminado = dto.Eliminado;
            }
        }

        await _db.SaveChangesAsync();

        // 4. Devolver todo lo que cambio desde la ultima sincronizacion
        var gastosActualizados = await _db.Gastos
            .Where(g => g.FechaModificacion > request.UltimaSincronizacion)
            .Select(g => new GastoSyncDto
            {
                Id = g.Id,
                UsuarioId = g.UsuarioId,
                CategoriaId = g.CategoriaId,
                Monto = g.Monto,
                Descripcion = g.Descripcion,
                Fecha = g.Fecha,
                FechaModificacion = g.FechaModificacion,
                Eliminado = g.Eliminado
            }).ToListAsync();

        var categoriasActualizadas = await _db.Categorias
            .Where(c => c.FechaModificacion > request.UltimaSincronizacion)
            .Select(c => new CategoriaSyncDto
            {
                Id = c.Id,
                Nombre = c.Nombre,
                GrupoCategoriaId = c.GrupoCategoriaId,
                FechaModificacion = c.FechaModificacion,
                Eliminado = c.Eliminado
            }).ToListAsync();

        var gruposActualizados = await _db.GruposCategorias
            .Where(g => g.FechaModificacion > request.UltimaSincronizacion)
            .Select(g => new GrupoCategoriaSyncDto
            {
                Id = g.Id,
                Nombre = g.Nombre,
                FechaModificacion = g.FechaModificacion,
                Eliminado = g.Eliminado
            }).ToListAsync();

        return new SyncResponseDto
        {
            Gastos = gastosActualizados,
            Categorias = categoriasActualizadas,
            GruposCategorias = gruposActualizados,
            FechaSincronizacion = DateTime.UtcNow
        };
    }

    public async Task<SyncResponseDto> SyncInicialAsync()
    {
        var gastos = await _db.Gastos
            .Where(g => !g.Eliminado)
            .Select(g => new GastoSyncDto
            {
                Id = g.Id,
                UsuarioId = g.UsuarioId,
                CategoriaId = g.CategoriaId,
                Monto = g.Monto,
                Descripcion = g.Descripcion,
                Fecha = g.Fecha,
                FechaModificacion = g.FechaModificacion,
                Eliminado = g.Eliminado
            }).ToListAsync();

        var categorias = await _db.Categorias
            .Where(c => !c.Eliminado)
            .Select(c => new CategoriaSyncDto
            {
                Id = c.Id,
                Nombre = c.Nombre,
                GrupoCategoriaId = c.GrupoCategoriaId,
                FechaModificacion = c.FechaModificacion,
                Eliminado = c.Eliminado
            }).ToListAsync();

        var grupos = await _db.GruposCategorias
            .Where(g => !g.Eliminado)
            .Select(g => new GrupoCategoriaSyncDto
            {
                Id = g.Id,
                Nombre = g.Nombre,
                FechaModificacion = g.FechaModificacion,
                Eliminado = g.Eliminado
            }).ToListAsync();

        return new SyncResponseDto
        {
            Gastos = gastos,
            Categorias = categorias,
            GruposCategorias = grupos,
            FechaSincronizacion = DateTime.UtcNow
        };
    }
}
