# Engerek Run Script
# Tarayici tabanli Engerek IDE'yi baslatir. JavaFX GEREKMEZ - saf JDK.

$root    = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
$outPath = Join-Path $root "out"

if (-not (Test-Path (Join-Path $outPath "engerek\Engerek.class"))) {
    Write-Host "[HATA] Derlenmis dosyalar bulunamadi!" -ForegroundColor Red
    Write-Host "Lutfen once .\scripts\setup.ps1 scriptini calistirin." -ForegroundColor Yellow
    exit 1
}

Write-Host "Engerek IDE baslatiliyor..." -ForegroundColor Cyan
Write-Host "Tarayici otomatik acilacak. Durdurmak icin Ctrl + C." -ForegroundColor Yellow

# Birinci arguman opsiyonel port (varsayilan 8080)
java -cp $outPath engerek.Engerek $args
