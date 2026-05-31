using Microsoft.EntityFrameworkCore;
using ControlDeGastos.API.Data;

var builder = WebApplication.CreateBuilder(args);
builder.WebHost.UseUrls("http://0.0.0.0:5000");

builder.Services.AddControllers();
builder.Services.AddDbContext<AppDbContext>(options =>
    options.UseSqlServer(builder.Configuration.GetConnectionString("DefaultConnection")));

builder.Services.AddScoped<ControlDeGastos.API.Services.SyncService>();

var app = builder.Build();

app.MapControllers();
app.Run();
