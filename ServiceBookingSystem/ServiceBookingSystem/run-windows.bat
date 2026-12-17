@echo off
setlocal
cd /d "%~dp0"

if "%JAVAFX_HOME%"=="" (
    echo Set JAVAFX_HOME to the JavaFX 25 SDK directory.
    exit /b 1
)
if not exist "%JAVAFX_HOME%\lib" (
    echo JavaFX SDK lib directory not found under JAVAFX_HOME: %JAVAFX_HOME%
    exit /b 1
)
if "%SQLITE_JDBC_JAR%"=="" set "SQLITE_JDBC_JAR=lib\sqlite-jdbc-3.55.0.0.jar"
if not exist "%SQLITE_JDBC_JAR%" (
    echo SQLite JDBC JAR not found: %SQLITE_JDBC_JAR%
    echo See README.md for setup instructions.
    exit /b 1
)

if not exist build\classes mkdir build\classes
if not exist data mkdir data
del /q build\sources.txt 2>nul
for /R src\main\java %%f in (*.java) do echo "%%f">>build\sources.txt

javac --release 25 --module-path "%JAVAFX_HOME%\lib" --add-modules javafx.controls -cp "%SQLITE_JDBC_JAR%" -d build\classes @build\sources.txt
if errorlevel 1 exit /b 1
java --module-path "%JAVAFX_HOME%\lib" --add-modules javafx.controls -cp "build\classes;%SQLITE_JDBC_JAR%" com.example.servicebooking.BookingApp
