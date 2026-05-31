using Microsoft.AspNetCore.Mvc;
using ControlDeGastos.API.DTOs;
using ControlDeGastos.API.Services;

namespace ControlDeGastos.API.Controllers;

[ApiController]
[Route("api/[controller]")]
public class SyncController : ControllerBase
{
    private readonly SyncService _syncService;

    public SyncController(SyncService syncService)
    {
        _syncService = syncService;
    }

    // POST /api/sync
    [HttpPost]
    public async Task<ActionResult<SyncResponseDto>> Sincronizar([FromBody] SyncRequestDto request)
    {
        var resultado = await _syncService.SincronizarAsync(request);
        return Ok(resultado);
    }

    // GET /api/sync/inicial
    [HttpGet("inicial")]
    public async Task<ActionResult<SyncResponseDto>> SyncInicial()
    {
        var resultado = await _syncService.SyncInicialAsync();
        return Ok(resultado);
    }
}
