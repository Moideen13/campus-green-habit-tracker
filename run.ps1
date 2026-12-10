# Campus Green Habit Tracker - PowerShell Runner
Write-Host "===================================================================" -ForegroundColor Green
Write-Host "     🌱 CAMPUS GREEN HABIT TRACKER - WEB TECHNOLOGY PROJECT" -ForegroundColor Green
Write-Host "===================================================================" -ForegroundColor Green

Write-Host "`n[1/2] Compiling Java classes and Database components..." -ForegroundColor Cyan
if (!(Test-Path "WebContent/WEB-INF/classes")) {
    New-Item -ItemType Directory -Force -Path "WebContent/WEB-INF/classes" | Out-Null
}
if (!(Test-Path "WebContent/WEB-INF/lib")) {
    New-Item -ItemType Directory -Force -Path "WebContent/WEB-INF/lib" | Out-Null
}
if ((Test-Path "lib/h2.jar") -and !(Test-Path "WebContent/WEB-INF/lib/h2.jar")) {
    Copy-Item "lib/h2.jar" "WebContent/WEB-INF/lib/h2.jar" -Force
}

$sources = Get-ChildItem -Recurse -Filter *.java src | Select-Object -ExpandProperty FullName
javac -cp "lib/servlet-api.jar;lib/h2.jar" -d "WebContent/WEB-INF/classes" $sources

if ($LASTEXITCODE -ne 0) {
    Write-Host "`n[ERROR] Java compilation failed!" -ForegroundColor Red
    exit 1
}

Write-Host "[SUCCESS] Compilation succeeded!" -ForegroundColor Green
Write-Host "`n[2/2] Starting Web Server with Persistent Database on http://localhost:8080/index.html ..." -ForegroundColor Cyan
Write-Host "Database: Embedded H2 SQL Database (Storage: data/campus_green.mv.db)" -ForegroundColor Yellow
Write-Host "Press Ctrl+C to stop the server at any time.`n" -ForegroundColor Yellow

Start-Process "http://localhost:8080/index.html"
java -cp "lib/winstone.jar;lib/h2.jar" winstone.Launcher --webroot=WebContent --httpPort=8080 --commonLibFolder=lib
