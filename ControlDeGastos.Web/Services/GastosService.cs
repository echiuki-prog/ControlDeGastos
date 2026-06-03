using Microsoft.EntityFrameworkCore;
using ControlDeGastos.Web.Data;
using ControlDeGastos.Web.Models;

namespace ControlDeGastos.Web.Services;

public class FiltroGastos
{
    public DateTime? FechaDesde { get; set; }
    public DateTime? FechaHasta { get; set; }
    public Guid? GrupoCategoriaId { get; set; }
    public Guid? CategoriaId { get; set; }
    public string? Descripcion { get; set; }
}

public class ResumenCategoria
{
    public string Categoria { get; set; } = string.Empty;
    public string Grupo { get; set; } = string.Empty;
    public decimal Total { get; set; }
}

public class ResumenMes
{
    public int Anio { get; set; }
    public int Mes { get; set; }
    public decimal Total { get; set; }
    public string Etiqueta => $"{new DateTime(Anio, Mes, 1):MMM yyyy}";
}

public class GastosService
{
    private readonly IDbContextFactory<AppDbContext> _dbFactory;

    public GastosService(IDbContextFactory<AppDbContext> dbFactory)
    {
        _dbFactory = dbFactory;
    }

    public async Task<List<Gasto>> GetGastosAsync(FiltroGastos filtro)
    {
        await using var db = await _dbFactory.CreateDbContextAsync();

        var query = db.Gastos
            .Include(g => g.Categoria)
                .ThenInclude(c => c!.GrupoCategoria)
            .Where(g => !g.Eliminado);

        if (filtro.FechaDesde.HasValue)
            query = query.Where(g => g.Fecha >= filtro.FechaDesde.Value);

        if (filtro.FechaHasta.HasValue)
            query = query.Where(g => g.Fecha <= filtro.FechaHasta.Value.AddDays(1).AddTicks(-1));

        if (filtro.CategoriaId.HasValue)
            query = query.Where(g => g.CategoriaId == filtro.CategoriaId.Value);
        else if (filtro.GrupoCategoriaId.HasValue)
        {
            var grupId = filtro.GrupoCategoriaId.Value;
            var catIds = db.Categorias.Where(c => c.GrupoCategoriaId == grupId).Select(c => c.Id);
            query = query.Where(g => catIds.Contains(g.CategoriaId));
        }

        if (!string.IsNullOrWhiteSpace(filtro.Descripcion))
            query = query.Where(g => g.Descripcion != null && g.Descripcion.Contains(filtro.Descripcion));

        return await query
            .OrderByDescending(g => g.Fecha)
            .ToListAsync();
    }

    public async Task<List<ResumenCategoria>> GetResumenPorCategoriaAsync(DateTime desde, DateTime hasta)
    {
        await using var db = await _dbFactory.CreateDbContextAsync();

        var hastaFin = hasta.Date.AddDays(1).AddTicks(-1);

        return await (
            from g in db.Gastos
            join c in db.Categorias on g.CategoriaId equals c.Id
            join gc in db.GruposCategorias on c.GrupoCategoriaId equals gc.Id
            where !g.Eliminado && g.Fecha >= desde && g.Fecha <= hastaFin
            group g.Monto by new { CategoriaNombre = c.Nombre, GrupoNombre = gc.Nombre } into grp
            select new ResumenCategoria
            {
                Categoria = grp.Key.CategoriaNombre,
                Grupo = grp.Key.GrupoNombre,
                Total = grp.Sum()
            }
        ).OrderByDescending(r => r.Total).ToListAsync();
    }

    public async Task<List<ResumenMes>> GetResumenPorMesAsync(int anio)
    {
        await using var db = await _dbFactory.CreateDbContextAsync();

        return await db.Gastos
            .Where(g => !g.Eliminado && g.Fecha.Year == anio)
            .GroupBy(g => new { g.Fecha.Year, g.Fecha.Month })
            .Select(gr => new ResumenMes
            {
                Anio = gr.Key.Year,
                Mes = gr.Key.Month,
                Total = gr.Sum(g => g.Monto)
            })
            .OrderBy(r => r.Anio).ThenBy(r => r.Mes)
            .ToListAsync();
    }

    public async Task<List<GrupoCategoria>> GetGruposAsync()
    {
        await using var db = await _dbFactory.CreateDbContextAsync();
        return await db.GruposCategorias
            .Where(g => !g.Eliminado)
            .Include(g => g.Categorias.Where(c => !c.Eliminado))
            .OrderBy(g => g.Nombre)
            .ToListAsync();
    }

    public async Task<decimal> GetTotalMesActualAsync()
    {
        await using var db = await _dbFactory.CreateDbContextAsync();
        var hoy = DateTime.Today;
        var inicio = new DateTime(hoy.Year, hoy.Month, 1);
        var fin = inicio.AddMonths(1);
        return await db.Gastos
            .Where(g => !g.Eliminado && g.Fecha >= inicio && g.Fecha < fin)
            .SumAsync(g => g.Monto);
    }

    public async Task<decimal> GetTotalMesAnteriorAsync()
    {
        await using var db = await _dbFactory.CreateDbContextAsync();
        var hoy = DateTime.Today;
        var inicio = new DateTime(hoy.Year, hoy.Month, 1).AddMonths(-1);
        var fin = inicio.AddMonths(1);
        return await db.Gastos
            .Where(g => !g.Eliminado && g.Fecha >= inicio && g.Fecha < fin)
            .SumAsync(g => g.Monto);
    }

    public async Task<int> GetCantidadGastosMesActualAsync()
    {
        await using var db = await _dbFactory.CreateDbContextAsync();
        var hoy = DateTime.Today;
        var inicio = new DateTime(hoy.Year, hoy.Month, 1);
        var fin = inicio.AddMonths(1);
        return await db.Gastos
            .Where(g => !g.Eliminado && g.Fecha >= inicio && g.Fecha < fin)
            .CountAsync();
    }

    // ── Grupos CRUD ───────────────────────────────────────────────────────────

    public async Task SaveGrupoAsync(GrupoCategoria grupo)
    {
        await using var db = await _dbFactory.CreateDbContextAsync();
        grupo.FechaModificacion = DateTime.UtcNow;
        if (grupo.Id == Guid.Empty)
        {
            grupo.Id = Guid.NewGuid();
            db.GruposCategorias.Add(grupo);
        }
        else
        {
            db.GruposCategorias.Update(grupo);
        }
        await db.SaveChangesAsync();
    }

    public async Task<bool> EliminarGrupoAsync(Guid id)
    {
        await using var db = await _dbFactory.CreateDbContextAsync();
        var grupo = await db.GruposCategorias
            .Include(g => g.Categorias.Where(c => !c.Eliminado))
            .FirstOrDefaultAsync(g => g.Id == id);
        if (grupo == null) return false;
        if (grupo.Categorias.Any()) return false;
        grupo.Eliminado = true;
        grupo.FechaModificacion = DateTime.UtcNow;
        await db.SaveChangesAsync();
        return true;
    }

    // ── Categorías CRUD ───────────────────────────────────────────────────────

    public async Task<List<Categoria>> GetCategoriasAsync()
    {
        await using var db = await _dbFactory.CreateDbContextAsync();
        return await db.Categorias
            .Where(c => !c.Eliminado)
            .Include(c => c.GrupoCategoria)
            .OrderBy(c => c.GrupoCategoria!.Nombre)
            .ThenBy(c => c.Nombre)
            .ToListAsync();
    }

    public async Task SaveCategoriaAsync(Categoria categoria)
    {
        await using var db = await _dbFactory.CreateDbContextAsync();
        categoria.FechaModificacion = DateTime.UtcNow;
        if (categoria.Id == Guid.Empty)
        {
            categoria.Id = Guid.NewGuid();
            db.Categorias.Add(categoria);
        }
        else
        {
            db.Categorias.Update(categoria);
        }
        await db.SaveChangesAsync();
    }

    public async Task EliminarCategoriaAsync(Guid id)
    {
        await using var db = await _dbFactory.CreateDbContextAsync();
        var cat = await db.Categorias.FindAsync(id);
        if (cat == null) return;
        cat.Eliminado = true;
        cat.FechaModificacion = DateTime.UtcNow;
        await db.SaveChangesAsync();
    }

    // ── Gastos CRUD ───────────────────────────────────────────────────────────

    public async Task SaveGastoAsync(Gasto gasto)
    {
        await using var db = await _dbFactory.CreateDbContextAsync();
        gasto.FechaModificacion = DateTime.UtcNow;
        if (gasto.Id == Guid.Empty)
        {
            gasto.Id = Guid.NewGuid();
            db.Gastos.Add(gasto);
        }
        else
        {
            db.Gastos.Update(gasto);
        }
        await db.SaveChangesAsync();
    }

    public async Task EliminarGastoAsync(Guid id)
    {
        await using var db = await _dbFactory.CreateDbContextAsync();
        var gasto = await db.Gastos.FindAsync(id);
        if (gasto == null) return;
        gasto.Eliminado = true;
        gasto.FechaModificacion = DateTime.UtcNow;
        await db.SaveChangesAsync();
    }

    public async Task<List<Usuario>> GetUsuariosAsync()
    {
        await using var db = await _dbFactory.CreateDbContextAsync();
        return await db.Usuarios.OrderBy(u => u.Nombre).ToListAsync();
    }
}
