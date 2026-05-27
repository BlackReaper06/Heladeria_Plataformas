@echo off
setlocal EnableExtensions EnableDelayedExpansion

title Besitos de Nuez - Spring Boot
cd /d "%~dp0"

echo ============================================
echo   Besitos de Nuez - Iniciando proyecto
echo ============================================
echo.

set "JAVA_EXE="
if defined JAVA_HOME (
    if exist "%JAVA_HOME%\bin\java.exe" set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
)

if not defined JAVA_EXE (
    for /f "delims=" %%J in ('where java 2^>nul') do (
        if not defined JAVA_EXE set "JAVA_EXE=%%J"
    )
)

if not defined JAVA_EXE (
    echo ERROR: No encontre Java. Instala JDK 17 o configura JAVA_HOME.
    pause
    exit /b 1
)

set "MAVEN_CMD="
if exist "%~dp0mvnw.cmd" set "MAVEN_CMD=%~dp0mvnw.cmd"
if not defined MAVEN_CMD (
    for /f "delims=" %%M in ('where mvn.cmd 2^>nul') do (
        if not defined MAVEN_CMD set "MAVEN_CMD=%%M"
    )
)
if not defined MAVEN_CMD (
    if exist "%USERPROFILE%\.m2\wrapper\dists\apache-maven-3.6.3-bin\1iopthnavndlasol9gbrbg6bf2\apache-maven-3.6.3\bin\mvn.cmd" (
        set "MAVEN_CMD=%USERPROFILE%\.m2\wrapper\dists\apache-maven-3.6.3-bin\1iopthnavndlasol9gbrbg6bf2\apache-maven-3.6.3\bin\mvn.cmd"
    )
)

if not defined MAVEN_CMD (
    echo ERROR: No encontre Maven ni mvnw.cmd.
    pause
    exit /b 1
)

echo Java:
echo   %JAVA_EXE%
echo Maven:
echo   %MAVEN_CMD%
echo.

echo Compilando proyecto...
call "%MAVEN_CMD%" -DskipTests package
if errorlevel 1 (
    echo.
    echo ERROR: La compilacion fallo.
    pause
    exit /b 1
)

set "APP_JAR=%~dp0target\heladeria-spring-0.0.1-SNAPSHOT.jar"
if not exist "%APP_JAR%" (
    echo ERROR: No encontre el jar compilado:
    echo   %APP_JAR%
    pause
    exit /b 1
)

set "PORT="
for /L %%P in (8080,1,8090) do (
    netstat -ano | findstr /R /C:":%%P .*LISTENING" >nul
    if errorlevel 1 (
        if not defined PORT set "PORT=%%P"
    )
)

if not defined PORT (
    echo ERROR: No encontre puertos libres entre 8080 y 8090.
    pause
    exit /b 1
)

set "LOG_DIR=%~dp0target"
set "OUT_LOG=%LOG_DIR%\bat-app.out.log"
set "ERR_LOG=%LOG_DIR%\bat-app.err.log"

echo.
echo Arrancando Spring Boot en puerto %PORT%...
echo Logs:
echo   %OUT_LOG%
echo   %ERR_LOG%
echo.

start "Heladeria Spring Boot" /min cmd /c ""%JAVA_EXE%" -jar "%APP_JAR%" --server.port=%PORT% --camel.springboot.auto-startup=false > "%OUT_LOG%" 2> "%ERR_LOG%""

echo Esperando a que el frontend este listo...
set "READY="
for /L %%S in (1,1,90) do (
    powershell -NoProfile -ExecutionPolicy Bypass -Command "try { $r = Invoke-WebRequest -UseBasicParsing -Uri 'http://localhost:%PORT%/' -TimeoutSec 2; if ($r.StatusCode -eq 200) { exit 0 } else { exit 1 } } catch { exit 1 }" >nul 2>nul
    if not errorlevel 1 (
        set "READY=1"
        goto ready
    )
    timeout /t 2 /nobreak >nul
)

:ready
echo.
if defined READY (
    echo ============================================
    echo   TODO LISTO
    echo   Frontend: http://localhost:%PORT%/
    echo ============================================
    echo.
    echo Puedes abrir esa URL en el navegador.
) else (
    echo ERROR: La aplicacion no respondio a tiempo.
    echo Revisa los logs:
    echo   %OUT_LOG%
    echo   %ERR_LOG%
)

echo.
pause
