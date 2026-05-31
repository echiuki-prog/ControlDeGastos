using Microsoft.EntityFrameworkCore;
using ControlDeGastos.Web.Models;

namespace ControlDeGastos.Web.Data;

public class AppDbContext : DbContext
{
    public AppDbContext(DbContextOptions<AppDbContext> options) : base(options) { }

    public DbSet<Usuario> Usuarios => Set<Usuario>();
    public DbSet<GrupoCategoria> GruposCategorias => Set<GrupoCategoria>();
    public DbSet<Categoria> Categorias => Set<Categoria>();
    public DbSet<Gasto> Gastos => Set<Gasto>();

    protected override void OnModelCreating(ModelBuilder modelBuilder)
    {
        modelBuilder.Entity<GrupoCategoria>(e => e.HasKey(g => g.Id));

        modelBuilder.Entity<Categoria>(e =>
        {
            e.HasKey(c => c.Id);
            e.HasOne(c => c.GrupoCategoria)
             .WithMany(g => g.Categorias)
             .HasForeignKey(c => c.GrupoCategoriaId);
        });

        modelBuilder.Entity<Gasto>(e =>
        {
            e.HasKey(g => g.Id);
            e.Property(g => g.Monto).HasColumnType("decimal(18,2)");
            e.HasOne(g => g.Usuario).WithMany(u => u.Gastos).HasForeignKey(g => g.UsuarioId);
            e.HasOne(g => g.Categoria).WithMany(c => c.Gastos).HasForeignKey(g => g.CategoriaId);
        });

        modelBuilder.Entity<Usuario>(e => e.HasKey(u => u.Id));
    }
}
