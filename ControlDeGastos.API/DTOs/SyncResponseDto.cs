namespace ControlDeGastos.API.DTOs;

public class SyncResponseDto
{
    public List<GastoSyncDto> Gastos { get; set; } = new();
    public List<CategoriaSyncDto> Categorias { get; set; } = new();
    public List<GrupoCategoriaSyncDto> GruposCategorias { get; set; } = new();
    public DateTime FechaSincronizacion { get; set; }
}
