# Arranca la API y la Web en ventanas separadas
$root = $PSScriptRoot

Write-Host "Iniciando ControlDeGastos.API  en http://0.0.0.0:5000 ..."
Start-Process powershell -ArgumentList "-NoExit", "-Command", "`$env:ASPNETCORE_ENVIRONMENT='Development'; cd '$root\ControlDeGastos.API'; dotnet run" -WindowStyle Normal

Write-Host "Iniciando ControlDeGastos.Web  en http://0.0.0.0:5001 ..."
Start-Process powershell -ArgumentList "-NoExit", "-Command", "`$env:ASPNETCORE_ENVIRONMENT='Development'; cd '$root\ControlDeGastos.Web'; dotnet run" -WindowStyle Normal

Write-Host ""
Write-Host "Servicios arrancando:"
Write-Host "  API  ->  http://192.168.68.107:5000"
Write-Host "  Web  ->  http://192.168.68.107:5001  (acceder desde cualquier PC de la red)"
Write-Host ""
Write-Host "Para el telefono: asegurate de estar en el WiFi de casa."
Write-Host "Si la IP de la notebook cambio, actualizar BASE_URL en ApiService.kt"
