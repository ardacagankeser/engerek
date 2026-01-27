# Engerek Run Script
# Bu script Engerek uygulamasini baslatir

Write-Host "Engerek baslatiliyor..." -ForegroundColor Cyan

# JavaFX yolunu oku
$configPath = Join-Path $PSScriptRoot "javafx_path.txt"

if (Test-Path $configPath) {
    $javafxPath = Get-Content $configPath -Raw
    $javafxPath = $javafxPath.Trim()
} else {
    # Varsayilan yollari dene
    $javafxPaths = @(
        "C:\javafx-sdk-17\lib",
        "C:\javafx-sdk-17.0.18\lib",
        "C:\javafx-sdk-17.0.17\lib"
    )
    
    $javafxPath = $null
    foreach ($path in $javafxPaths) {
        if (Test-Path $path) {
            $javafxPath = $path
            break
        }
    }
    
    if (-not $javafxPath) {
        Write-Host "[HATA] JavaFX bulunamadi!" -ForegroundColor Red
        Write-Host "Lutfen once .\scripts\setup.ps1 scripti calistirin." -ForegroundColor Yellow
        exit 1
    }
}

# Uygulama yolu
$outPath = Join-Path $PSScriptRoot "..\out"

if (-not (Test-Path $outPath)) {
    Write-Host "[HATA] Derlenmis dosyalar bulunamadi!" -ForegroundColor Red
    Write-Host "Lutfen once .\scripts\setup.ps1 scripti calistirin." -ForegroundColor Yellow
    exit 1
}

# Uygulamayi baslat
$runCmd = "java --module-path `"$javafxPath`" --add-modules javafx.controls -cp `"$outPath`" engerek.ui.MainWindow"

try {
    Invoke-Expression $runCmd
} catch {
    Write-Host "[HATA] Uygulama baslatilamadi: $_" -ForegroundColor Red
    exit 1
}
