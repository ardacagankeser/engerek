# Engerek Setup Script
# Bu script JavaFX kurulumunu otomatik yapar

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Engerek - Kurulum Scripti" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# JavaFX SDK yolunu kontrol et
$javafxPaths = @(
    "C:\javafx-sdk-17\lib",
    "C:\javafx-sdk-17.0.18\lib",
    "C:\javafx-sdk-17.0.17\lib",
    "$env:USERPROFILE\javafx-sdk-17\lib"
)

$javafxPath = $null
foreach ($path in $javafxPaths) {
    if (Test-Path $path) {
        $javafxPath = $path
        break
    }
}

if (-not $javafxPath) {
    Write-Host "[HATA] JavaFX SDK bulunamadi!" -ForegroundColor Red
    Write-Host ""
    Write-Host "Lutfen su adimlari izleyin:" -ForegroundColor Yellow
    Write-Host "1. https://gluonhq.com/products/javafx/ adresine gidin"
    Write-Host "2. JavaFX 17 LTS (Windows SDK) indirin"
    Write-Host "3. Zip dosyasini C:\javafx-sdk-17 klasorune cikarin"
    Write-Host ""
    Write-Host "Kurulum tamamlandiktan sonra bu scripti tekrar calistirin."
    exit 1
}

Write-Host "[OK] JavaFX SDK bulundu: $javafxPath" -ForegroundColor Green

# lib klasoru olustur
$libPath = Join-Path $PSScriptRoot "..\lib"
if (-not (Test-Path $libPath)) {
    New-Item -Path $libPath -ItemType Directory -Force | Out-Null
    Write-Host "[OK] lib klasoru olusturuldu" -ForegroundColor Green
}

# JavaFX JAR dosyalarini kopyala
$jars = @("javafx.base.jar", "javafx.controls.jar", "javafx.graphics.jar")
$sdkLibPath = $javafxPath

foreach ($jar in $jars) {
    $source = Join-Path $sdkLibPath $jar
    $dest = Join-Path $libPath $jar
    if (Test-Path $source) {
        Copy-Item $source $dest -Force
        Write-Host "[OK] $jar kopyalandi" -ForegroundColor Green
    } else {
        Write-Host "[HATA] $jar bulunamadi!" -ForegroundColor Red
    }
}

# DLL dosyalarini kopyala
$sdkBinPath = $javafxPath -replace "\\lib$", "\bin"
if (Test-Path $sdkBinPath) {
    $dlls = Get-ChildItem -Path $sdkBinPath -Filter "*.dll"
    foreach ($dll in $dlls) {
        Copy-Item $dll.FullName (Join-Path $libPath $dll.Name) -Force
    }
    Write-Host "[OK] Native DLL dosyalari kopyalandi ($($dlls.Count) adet)" -ForegroundColor Green
}

# Projeyi derle
Write-Host ""
Write-Host "Proje derleniyor..." -ForegroundColor Yellow

$srcPath = Join-Path $PSScriptRoot "..\src"
$outPath = Join-Path $PSScriptRoot "..\out"

$compileCmd = "javac -encoding UTF-8 -d `"$outPath`" -cp `"$srcPath;$libPath\javafx.base.jar;$libPath\javafx.controls.jar;$libPath\javafx.graphics.jar`" " +
    "`"$srcPath\engerek\*.java`" " +
    "`"$srcPath\engerek\ast\*.java`" " +
    "`"$srcPath\engerek\ast\expressions\*.java`" " +
    "`"$srcPath\engerek\ast\statements\*.java`" " +
    "`"$srcPath\engerek\interpreter\*.java`" " +
    "`"$srcPath\engerek\ui\*.java`""

try {
    Invoke-Expression $compileCmd
    Write-Host "[OK] Derleme basarili!" -ForegroundColor Green
} catch {
    Write-Host "[HATA] Derleme hatasi: $_" -ForegroundColor Red
    exit 1
}

# JavaFX yolunu kaydet
$configPath = Join-Path $PSScriptRoot "javafx_path.txt"
$javafxPath | Out-File -FilePath $configPath -Encoding UTF8
Write-Host "[OK] JavaFX yolu kaydedildi" -ForegroundColor Green

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Kurulum Tamamlandi!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Uygulamayi baslatmak icin: .\scripts\run.ps1" -ForegroundColor Yellow
Write-Host ""
