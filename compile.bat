@echo off
echo Compiling Instant Messaging Application...
if not exist build\classes mkdir build\classes

echo Compiling server and common classes...
javac -d build\classes -cp "src\main\java" src\main\java\com\messagerie\util\*.java src\main\java\com\messagerie\model\*.java src\main\java\com\messagerie\dao\*.java src\main\java\com\messagerie\dao\impl\*.java src\main\java\com\messagerie\server\*.java

if %ERRORLEVEL% NEQ 0 (
    echo Compilation failed for server!
    pause
    exit /b %ERRORLEVEL%
)

echo Compiling client classes...
javac -d build\classes -cp "build\classes;src\main\java" src\main\java\com\messagerie\client\model\*.java src\main\java\com\messagerie\client\network\*.java src\main\java\com\messagerie\client\view\*.java src\main\java\com\messagerie\client\controller\*.java

if %ERRORLEVEL% EQU 0 (
    echo.
    echo Compilation successful!
    echo.
    echo Next steps:
    echo 1. Run init_database.bat to initialize test users
    echo 2. Run run_server.bat to start the server
    echo 3. Run run_client.bat to start a client
    echo.
    timeout /t 2 /nobreak >nul
) else (
    echo Compilation failed for client!
    echo.
    pause
)
