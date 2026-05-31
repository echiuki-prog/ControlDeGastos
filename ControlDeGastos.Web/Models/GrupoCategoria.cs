namespace ControlDeGastos.Web.Models;

public class GrupoCategoria
{
    public Guid Id { get; set; }
    public string Nombre { get; set; } = string.Empty;
    public DateTime FechaModificacion { get; set; }
    public bool Eliminado { get; set; } = false;

    public ICollection<Categoria> Categorias { get; set; } = new List<Categoria>();
}
