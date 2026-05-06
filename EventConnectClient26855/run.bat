@echo off
setlocal EnableExtensions EnableDelayedExpansion

cd /d "%~dp0"

set "PROJECT_DIR="
set "POM_FILE="

if exist "pom.xml" (
    set "PROJECT_DIR=%CD%"
    set "POM_FILE=%CD%\pom.xml"
) else (
    for /f "delims=" %%P in ('dir /s /b /a:-d "pom.xml" 2^>nul') do (
        set "POM_FILE=%%~fP"
        set "PROJECT_DIR=%%~dpP"
        goto :found_pom
    )
)

:found_pom
if not defined POM_FILE (
    echo No pom.xml was found in this folder or subfolders.
    echo You are currently in: %CD%
    echo.
    echo If this is not a Maven project, use its build tool instead.
    echo If it is Maven, run this to locate it manually:
    echo   dir /s /b pom.xml
    pause
    exit /b 1
)

if "%PROJECT_DIR:~-1%"=="\" set "PROJECT_DIR=%PROJECT_DIR:~0,-1%"
echo Maven project found at:
echo   %PROJECT_DIR%
echo.

echo [1/3] Building project...
if exist "%PROJECT_DIR%\mvnw.cmd" (
    pushd "%PROJECT_DIR%"
    call mvnw.cmd -DskipTests package
    set "BUILD_EXIT=%ERRORLEVEL%"
    popd
) else (
    where mvn >nul 2>&1
    if errorlevel 1 (
        echo Maven was not found. Install Maven or add it to PATH.
        pause
        exit /b 1
    )
    call mvn -f "%POM_FILE%" -DskipTests package
    set "BUILD_EXIT=%ERRORLEVEL%"
)

if not "%BUILD_EXIT%"=="0" (
    echo Build failed.
    pause
    exit /b 1
)

echo [2/3] Looking for built JAR in target...
set "JAR="
for /f "delims=" %%F in ('dir /b /a:-d /o:-d "%PROJECT_DIR%\target\*.jar" 2^>nul') do (
    echo %%F | findstr /i "sources javadoc original" >nul
    if errorlevel 1 (
        set "JAR=%PROJECT_DIR%\target\%%F"
        goto :found_jar
    )
)

:found_jar
if not defined JAR (
    echo No runnable JAR found in target.
    echo Try running with Maven directly:
    echo   mvn -f "%POM_FILE%" exec:java
    echo or:
    echo   mvn -f "%POM_FILE%" javafx:run
    pause
    exit /b 1
)

echo [3/3] Running !JAR!
java -jar "!JAR!"

if errorlevel 1 (
    echo.
    echo App did not start from JAR.
    echo If this is JavaFX or missing Main-Class manifest, try:
    echo   mvn exec:java
    echo or:
    echo   mvn javafx:run
)

pause
exit /b %errorlevel%
