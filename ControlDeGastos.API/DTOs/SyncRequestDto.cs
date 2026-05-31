namespace ControlDeGastos.API.DTOs;

public class SyncRequestDto
{
    public Guid UsuarioId { get; set; }
    public DateTime UltimaSincronizacion { get; set; }
    public List<GastoSyncDto> Gastos { get; set; } = new();
    public List<CategoriaSyncDto> Categorias { get; set; } = new();
    public List<GrupoCategoriaSyncDto> GruposCategorias { get; set; } = new();
}

public class GastoSyncDto
{
    public Guid Id { get; set; }
    public Guid UsuarioId { get; set; }
    public Guid CategoriaId { get; set; }
    public decimal Monto { get; set; }
    public string? Descripcion { get; set; }
    public DateTime Fecha { get; set; }
    public DateTime FechaModificacion { get; set; }
    public bool Eliminado { get; set; }
}

public class CategoriaSyncDto
{
    public Guid Id { get; set; }
    public string Nombre { get; set; } = string.Empty;
    public Guid GrupoCategoriaId { get; set; }
    public DateTime FechaModificacion { get; set; }
    public bool Eliminado { get; set; }
}

public class GrupoCategoriaSyncDto
{
    public Guid Id { get; set; }
    public string Nombre { get; set; } = string.Empty;
    public DateTime FechaModificacion { get; set; }
    public bool Eliminado { get; set; }
}
