# Configuration
$APP_NAME = "company"
# Si vous utilisez gradle, le chemin est souvent "build\libs\company-0.0.1-SNAPSHOT.jar"
$JAR_PATH = "target\company-0.0.1-SNAPSHOT.jar"
$PID_FILE = "app.pid"
$LOG_FILE = "app.log"

Write-Host "=========================================="
Write-Host "Starting $APP_NAME Deployment"
Write-Host "=========================================="

# 1. Load Environment Variables from .env
if (Test-Path .env) {
    Write-Host "Loading environment variables from .env..."
    Get-Content .env | Where-Object { $_ -match "^[^#]" -and $_ -match "=" } | ForEach-Object {
        $name, $value = $_.Split('=', 2)
        [Environment]::SetEnvironmentVariable($name.Trim(), $value.Trim(), [EnvironmentVariableTarget]::Process)
    }
} else {
    Write-Host "Warning: .env file not found. Proceeding with existing environment." -ForegroundColor Yellow
}

# 2. Build the Application
Write-Host "Building the application..."
# Vous avez mentionné l'utilisation de gradle. 
# Décommentez la ligne ci-dessous et commentez la commande Maven si vous souhaitez utiliser Gradle :
# .\gradlew.bat build -x test
# Sinon, on utilise Maven comme dans le script d'origine :
.\mvnw.cmd clean package -DskipTests

if ($LASTEXITCODE -ne 0) {
    Write-Host "Build failed! Aborting." -ForegroundColor Red
    exit 1
}

Write-Host "Build successful." -ForegroundColor Green

# 3. Stop existing instance if running (Check PID file)
if (Test-Path $PID_FILE) {
    $PID_STR = Get-Content $PID_FILE -ErrorAction SilentlyContinue
    if ([string]::IsNullOrWhiteSpace($PID_STR) -eq $false) {
        $ExistingProc = Get-Process -Id $PID_STR -ErrorAction SilentlyContinue
        if ($null -ne $ExistingProc) {
            Write-Host "Stopping currently running instance (PID: $PID_STR)..."
            Stop-Process -Id $PID_STR -Force
            Start-Sleep -Seconds 5
        } else {
            Write-Host "Found PID file but process is not running. Cleaning up." -ForegroundColor Yellow
        }
    }
    Remove-Item $PID_FILE -ErrorAction SilentlyContinue
}

# Double check via WMI to be safe (pgrep equivalent)
$ExistingProcs = Get-CimInstance Win32_Process | Where-Object { $_.CommandLine -match "company-0.0.1-SNAPSHOT.jar" -and $_.Name -eq "java.exe" }
if ($null -ne $ExistingProcs) {
    foreach ($proc in $ExistingProcs) {
        Write-Host "Found running process via WMI (PID: $($proc.ProcessId)). Killing it..."
        Stop-Process -Id $proc.ProcessId -Force
        Start-Sleep -Seconds 5
    }
}

# 4. Start the Application
Write-Host "Starting application..."
$proc = Start-Process -FilePath "java" -ArgumentList "-jar $JAR_PATH" -RedirectStandardOutput $LOG_FILE -RedirectStandardError "app_error.log" -PassThru -WindowStyle Hidden

$NEW_PID = $proc.Id
$NEW_PID | Out-File -FilePath $PID_FILE -Encoding ASCII

Write-Host "Application started! (PID: $NEW_PID)" -ForegroundColor Green
Write-Host "Logs are being written to $LOG_FILE"
Write-Host "=========================================="
