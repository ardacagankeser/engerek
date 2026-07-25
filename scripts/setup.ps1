# Engerek Setup Script
# Projeyi derler ve web kaynaklarini kopyalar. JavaFX / harici bagimlilik GEREKMEZ.

$ErrorActionPreference = "Stop"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Engerek - Kurulum Scripti" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$root    = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
$srcPath = Join-Path $root "src"
$outPath = Join-Path $root "out"

# Java var mi kontrol et
$javaCmd = Get-Command java -ErrorAction SilentlyContinue
if (-not $javaCmd) {
    Write-Host "[HATA] Java bulunamadi! Java 11+ kurun: https://adoptium.net/" -ForegroundColor Red
    exit 1
}
Write-Host "[OK] Java bulundu" -ForegroundColor Green

# Temiz cikti dizini
if (Test-Path $outPath) {
    Remove-Item -Recurse -Force $outPath
}
New-Item -Path $outPath -ItemType Directory -Force | Out-Null

# Derle (saf JDK)
Write-Host "Proje derleniyor..." -ForegroundColor Yellow
$sources = @(
    "$srcPath\engerek\*.java",
    "$srcPath\engerek\ast\*.java",
    "$srcPath\engerek\ast\expressions\*.java",
    "$srcPath\engerek\ast\statements\*.java",
    "$srcPath\engerek\interpreter\*.java",
    "$srcPath\engerek\ui\*.java"
)
javac -encoding UTF-8 -d $outPath @sources
if ($LASTEXITCODE -ne 0) {
    Write-Host "[HATA] Derleme hatasi" -ForegroundColor Red
    exit 1
}
Write-Host "[OK] Derleme basarili!" -ForegroundColor Green

# Web kaynaklarini (HTML, logo) cikti agacina kopyala (classpath uzerinden bulunur)
$uiResSrc  = Join-Path $srcPath "engerek\ui"
$uiResDest = Join-Path $outPath "engerek\ui"
if (-not (Test-Path $uiResDest)) {
    New-Item -Path $uiResDest -ItemType Directory -Force | Out-Null
}
foreach ($res in @("index.html", "logo.png")) {
    $resSource = Join-Path $uiResSrc $res
    if (Test-Path $resSource) {
        Copy-Item $resSource (Join-Path $uiResDest $res) -Force
        Write-Host "[OK] Kaynak kopyalandi: $res" -ForegroundColor Green
    }
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Kurulum Tamamlandi!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Uygulamayi baslatmak icin: .\scripts\run.ps1" -ForegroundColor Yellow
Write-Host ""
