using System;
using Microsoft.EntityFrameworkCore.Migrations;

#nullable disable

namespace ControlDeGastos.API.Migrations
{
    /// <inheritdoc />
    public partial class AddGrupoCategoria : Migration
    {
        /// <inheritdoc />
        protected override void Up(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.AddColumn<Guid>(
                name: "GrupoCategoriaId",
                table: "Categorias",
                type: "uniqueidentifier",
                nullable: false,
                defaultValue: new Guid("00000000-0000-0000-0000-000000000000"));

            migrationBuilder.CreateTable(
                name: "GruposCategorias",
                columns: table => new
                {
                    Id = table.Column<Guid>(type: "uniqueidentifier", nullable: false),
                    Nombre = table.Column<string>(type: "nvarchar(max)", nullable: false),
                    FechaModificacion = table.Column<DateTime>(type: "datetime2", nullable: false),
                    Eliminado = table.Column<bool>(type: "bit", nullable: false)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK_GruposCategorias", x => x.Id);
                });

            migrationBuilder.CreateIndex(
                name: "IX_Categorias_GrupoCategoriaId",
                table: "Categorias",
                column: "GrupoCategoriaId");

            migrationBuilder.AddForeignKey(
                name: "FK_Categorias_GruposCategorias_GrupoCategoriaId",
                table: "Categorias",
                column: "GrupoCategoriaId",
                principalTable: "GruposCategorias",
                principalColumn: "Id",
                onDelete: ReferentialAction.Cascade);
        }

        /// <inheritdoc />
        protected override void Down(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.DropForeignKey(
                name: "FK_Categorias_GruposCategorias_GrupoCategoriaId",
                table: "Categorias");

            migrationBuilder.DropTable(
                name: "GruposCategorias");

            migrationBuilder.DropIndex(
                name: "IX_Categorias_GrupoCategoriaId",
                table: "Categorias");

            migrationBuilder.DropColumn(
                name: "GrupoCategoriaId",
                table: "Categorias");
        }
    }
}
