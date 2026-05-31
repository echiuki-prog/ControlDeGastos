namespace ControlDeGastos.API.Models;

public class Usuario
{
    public Guid Id { get; set; }
    public string Nombre { get; set; } = string.Empty;

    public ICollection<Gasto> Gastos { get; set; } = new List<Gasto>();
}
