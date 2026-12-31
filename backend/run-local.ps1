
$ErrorActionPreference = "Stop"

# Load .env from the project root (one folder above backend)
$envFile = Join-Path (Split-Path $PSScriptRoot -Parent) ".env"

if (-not (Test-Path $envFile)) {
    Write-Host "ERROR: Root .env file not found." -ForegroundColor Red
    exit 1
}

# Read .env without displaying secret values
Get-Content $envFile | ForEach-Object {
    $line = $_.Trim()

    if ($line -and -not $line.StartsWith("#") -and $line.Contains("=")) {
        $parts = $line -split "=", 2
        $key = $parts[0].Trim()
        $value = $parts[1].Trim()

        if (($value.StartsWith('"') -and $value.EndsWith('"')) -or
            ($value.StartsWith("'") -and $value.EndsWith("'"))) {
            $value = $value.Substring(1, $value.Length - 2)
        }

        [Environment]::SetEnvironmentVariable(
            $key, $value, "Process"
        )
    }
}

# Validate required settings
$required = @("DB_URL", "DB_USERNAME", "DB_PASSWORD")

foreach ($key in $required) {
    if ([string]::IsNullOrWhiteSpace(
        [Environment]::GetEnvironmentVariable($key, "Process")
    )) {
        Write-Host "ERROR: Missing $key in root .env file." -ForegroundColor Red
        exit 1
    }
}

# Prevent credentials from being embedded in the JDBC URL
if ($env:DB_URL -match '[?&](user|password)=') {
    Write-Host "ERROR: Remove user/password query parameters from DB_URL." -ForegroundColor Red
    exit 1
}

try {
    Set-Location $PSScriptRoot

    Write-Host "Starting VERIPATH backend..." -ForegroundColor Cyan
    mvn spring-boot:run

    if ($LASTEXITCODE -ne 0) {
        Write-Host "Backend stopped with an error." -ForegroundColor Red
        exit $LASTEXITCODE
    }
}
finally {
    # Clear credentials from this PowerShell process
    Remove-Item Env:DB_PASSWORD -ErrorAction SilentlyContinue
    Remove-Item Env:DB_USERNAME -ErrorAction SilentlyContinue
    Remove-Item Env:DB_URL -ErrorAction SilentlyContinue
}
