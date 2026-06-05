$root = $PSScriptRoot

Write-Host "Iniciando ControlDeGastos.Web en http://0.0.0.0:5001 ..."
Start-Process powershell -ArgumentList "-NoExit", "-Command", "`$env:ASPNETCORE_ENVIRONMENT='Development'; cd '$root\ControlDeGastos.Web'; dotnet run" -WindowStyle Normal

Write-Host ""
Write-Host "  Web  ->  http://192.168.68.107:5001  (acceder desde cualquier PC de la red)"
