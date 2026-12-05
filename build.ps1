# Build script for Vehicles Mod
Write-Host "Building Vehicles Mod for NeoForge 1.21.1" -ForegroundColor Cyan

# Check Java version
$javaVersion = java -version 2>&1 | Select-String "version"
if ($javaVersion -notmatch '21\.') {
    Write-Error "ERROR: Java 21 is required but not found in PATH"
    Write-Host "Please install Java 21 (Eclipse Temurin, Oracle JDK, or Microsoft Build of OpenJDK)"
    exit 1
}
Write-Host "Java 21 found: $javaVersion" -ForegroundColor Green

# Check for Gradle wrapper
if (-not (Test-Path "gradlew")) {
    Write-Host "Gradle wrapper not found. Creating..." -ForegroundColor Yellow
    # We'll need to use the system gradle or download wrapper
    Write-Host "Please run: gradle wrapper --gradle-version 8.10" -ForegroundColor Yellow
    exit 1
}

Write-Host "Running build..." -ForegroundColor Cyan
./gradlew build --no-daemon

if ($LASTEXITCODE -ne 0) {
    Write-Error "BUILD FAILED"
    exit 1
}

Write-Host "BUILD SUCCESSFUL!" -ForegroundColor Green
Write-Host "JAR location: build/libs/vehiclesmod-1.0.0.jar" -ForegroundColor Green