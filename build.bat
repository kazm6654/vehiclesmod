@echo off
echo Building Vehicles Mod for NeoForge 1.21.1
echo.

REM Check if Java 21 is available
java -version 2>&1 | findstr /r "21\." >nul
if errorlevel 1 (
    echo ERROR: Java 21 is required but not found in PATH
    echo Please install Java 21 (e.g., Eclipse Temurin, Oracle JDK, or Microsoft Build of OpenJDK)
    pause
    exit /b 1
)

echo Java 21 found. Checking for Gradle wrapper...

if not exist gradlew (
    echo Gradle wrapper not found. Please run the following command first:
    echo   gradle wrapper --gradle-version 8.10
    echo.
    echo Or download Gradle from https://gradle.org/install/
    pause
    exit /b 1
)

echo Running build...
./gradlew build --no-daemon

if errorlevel 1 (
    echo.
    echo BUILD FAILED
    pause
    exit /b 1
)

echo.
echo BUILD SUCCESSFUL!
echo JAR location: build/libs/vehiclesmod-1.0.0.jar
pause