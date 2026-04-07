$PID_FILE = "app.pid"
# Si vous avez utilisé gradle, le nom du jar pourrait être différent, par ex : "company-0.0.1-SNAPSHOT.jar"
$JAR_PATH = "company-0.0.1-SNAPSHOT.jar"

Write-Host "=========================================="
Write-Host "Stopping Application"
Write-Host "=========================================="

if (Test-Path $PID_FILE) {
    $PID_STR = Get-Content $PID_FILE
    $ExistingProc = Get-Process -Id $PID_STR -ErrorAction SilentlyContinue
    if ($null -ne $ExistingProc) {
        Write-Host "Stopping process (PID: $PID_STR)..."
        Stop-Process -Id $PID_STR -Force
        Remove-Item $PID_FILE
        Write-Host "Application stopped." -ForegroundColor Green
    } else {
        Write-Host "Process (PID: $PID_STR) not found. Removing stale PID file." -ForegroundColor Yellow
        Remove-Item $PID_FILE
    }
} else {
    # Fallback to searching by jar name (pgrep equivalent)
    $ExistingProcs = Get-CimInstance Win32_Process | Where-Object { $_.CommandLine -match $JAR_PATH -and $_.Name -eq "java.exe" }
    
    # Pour s'assurer que c'est bien une liste même s'il n'y a qu'un résultat
    $procsList = @($ExistingProcs)
    
    if ($procsList.Count -gt 0) {
        foreach ($proc in $procsList) {
            Write-Host "PID file not found, but process found (PID: $($proc.ProcessId)). Stopping..."
            Stop-Process -Id $proc.ProcessId -Force
            Write-Host "Application stopped." -ForegroundColor Green
        }
    } else {
        Write-Host "No running application found." -ForegroundColor Yellow
    }
}
Write-Host "=========================================="
