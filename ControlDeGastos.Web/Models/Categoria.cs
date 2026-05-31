namespace ControlDeGastos.Web.Models;

public class Categoria
{
    public Guid Id { get; set; }
    public string Nombre { get; set; } = string.Empty;
    public Guid GrupoCategoriaId { get; set; }
    public DateTime FechaModificacion { get; set; }
    public bool Eliminado { get; set; } = false;

    public GrupoCategoria? GrupoCategoria { get; set; }
    public ICollection<Gasto> Gastos { get; set; } = new List<Gasto>();
}
