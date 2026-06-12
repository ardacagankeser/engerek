# Engerek Test Script
# Bu script JUnit testlerini derler ve calistirir.
# JavaFX'e ihtiyac duymaz; yalnizca dil cekirdegini (lexer/parser/interpreter) test eder.

$ErrorActionPreference = "Stop"

Write-Host "Engerek testleri calistiriliyor..." -ForegroundColor Cyan

$root      = Join-Path $PSScriptRoot ".."
$srcPath   = Join-Path $root "src"
$testPath  = Join-Path $root "test"
$libPath   = Join-Path $root "lib"
$buildPath = Join-Path $root "build\test"
$junitJar  = Join-Path $libPath "junit-platform-console-standalone.jar"
$junitVer  = "1.10.2"
$junitUrl  = "https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/$junitVer/junit-platform-console-standalone-$junitVer.jar"

# JUnit jar yoksa indir
if (-not (Test-Path $junitJar)) {
    if (-not (Test-Path $libPath)) {
        New-Item -Path $libPath -ItemType Directory -Force | Out-Null
    }
    Write-Host "JUnit indiriliyor ($junitVer)..." -ForegroundColor Yellow
    Invoke-WebRequest -Uri $junitUrl -OutFile $junitJar
    Write-Host "[OK] JUnit indirildi" -ForegroundColor Green
}

# Temiz build dizini
if (Test-Path $buildPath) {
    Remove-Item -Recurse -Force $buildPath
}
New-Item -Path $buildPath -ItemType Directory -Force | Out-Null

# Dil cekirdegini + web UI'yi derle (saf JDK - harici bagimlilik yok)
Write-Host "Dil cekirdegi derleniyor..." -ForegroundColor Yellow
$coreSources = @(
    "$srcPath\engerek\LexicalAnalyzer.java",
    "$srcPath\engerek\SyntaxAnalyzer.java",
    "$srcPath\engerek\ast\*.java",
    "$srcPath\engerek\ast\expressions\*.java",
    "$srcPath\engerek\ast\statements\*.java",
    "$srcPath\engerek\interpreter\*.java",
    "$srcPath\engerek\ui\*.java"
)
javac -encoding UTF-8 -d $buildPath @coreSources
if ($LASTEXITCODE -ne 0) { Write-Host "[HATA] Cekirdek derlenemedi" -ForegroundColor Red; exit 1 }

# Testleri derle
Write-Host "Testler derleniyor..." -ForegroundColor Yellow
javac -encoding UTF-8 -cp "$buildPath;$junitJar" -d $buildPath "$testPath\engerek\*.java"
if ($LASTEXITCODE -ne 0) { Write-Host "[HATA] Testler derlenemedi" -ForegroundColor Red; exit 1 }

# Testleri calistir
Write-Host ""
java -jar $junitJar execute -cp $buildPath --scan-class-path --details=tree
exit $LASTEXITCODE
