@echo off
echo Starting Instant Messaging Client...
echo.

REM Find MySQL driver automatically in WEB-INF/lib
set MYSQL_DRIVER=
for %%f in (src\main\webapp\WEB-INF\lib\mysql-connector*.jar) do (
    if not "%%~nxf"=="mysql-connector-j-8.0.33-javadoc.jar" (
        set MYSQL_DRIVER=%%f
        goto :found
    )
)

:found
if "%MYSQL_DRIVER%"=="" (
    echo ERROR: MySQL driver not found in src\main\webapp\WEB-INF\lib\
    echo Please ensure mysql-connector-j-8.0.33.jar is in that folder
    pause
    exit /b 1
)

REM Check if classes are compiled
if not exist "build\classes" (
    echo ERROR: Classes not compiled!
    echo Please run: compile.bat
    pause
    exit /b 1
)

echo Running client...
echo Using driver: %MYSQL_DRIVER%
java -cp "build\classes;%MYSQL_DRIVER%;src\main\resources" com.messagerie.client.controller.AuthController
pause
