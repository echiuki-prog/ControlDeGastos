namespace ControlDeGastos.API.Models;

public class Gasto
{
    public Guid Id { get; set; }
    public Guid UsuarioId { get; set; }
    public Guid CategoriaId { get; set; }
    public decimal Monto { get; set; }
    public string? Descripcion { get; set; }
    public DateTime Fecha { get; set; }
    public DateTime FechaModificacion { get; set; }
    public bool Eliminado { get; set; } = false;

    public Usuario? Usuario { get; set; }
    public Categoria? Categoria { get; set; }
}
