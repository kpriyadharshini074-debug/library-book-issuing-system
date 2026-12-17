@echo off
setlocal
cd /d "%~dp0"

if exist "%~dp0tools\jdk\bin\java.exe" set "PATH=%~dp0tools\jdk\bin;%PATH%"

where java >nul 2>&1
if errorlevel 1 (
    echo Java was not found. Install a JDK and run compile.bat first.
    exit /b 1
)

if not exist "out\library\Main.class" (
    echo The project is not compiled. Run compile.bat first.
    exit /b 1
)

java -cp "out;lib\mysql-connector-j-8.0.33.jar" library.Main
