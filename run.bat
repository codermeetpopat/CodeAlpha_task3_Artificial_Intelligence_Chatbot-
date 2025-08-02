@echo off
echo ========================================
echo    AI Chatbot - Professional Assistant
echo ========================================
echo.

REM Check if Java is installed
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: Java is not installed or not in PATH
    echo Please install Java 17 or higher
    pause
    exit /b 1
)

REM Set JAVA_HOME if not set
if not defined JAVA_HOME (
    set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-21.0.8.9-hotspot"
)

REM Add Java to PATH if needed
set "PATH=%JAVA_HOME%\bin;%PATH%"

REM Add Maven to PATH if needed
set "PATH=%USERPROFILE%\maven\apache-maven-3.9.11\bin;%PATH%"

REM Check Java version
for /f "tokens=3" %%g in ('java -version 2^>^&1 ^| findstr /i "version"') do (
    set JAVA_VERSION=%%g
    set JAVA_VERSION=!JAVA_VERSION:"=!
    goto :check_version
)

:check_version
echo Current Java version: %JAVA_VERSION%
echo.

REM Check if Maven is installed
mvn -version >nul 2>&1
if %errorlevel% neq 0 (
    echo WARNING: Maven is not installed or not in PATH
    echo.
    echo To run this application, you need:
    echo 1. Java 17 or higher
    echo 2. Maven 3.6 or higher
    echo.
    echo Installation instructions:
    echo 1. Download Java 17 from: https://adoptium.net/
    echo 2. Download Maven from: https://maven.apache.org/download.cgi
    echo 3. Add both to your system PATH
    echo.
    echo After installation, run: mvn javafx:run
    pause
    exit /b 1
)

echo Building and running the application...
echo.

REM Clean and compile
echo Step 1: Cleaning previous builds...
mvn clean

echo Step 2: Compiling the project...
mvn compile

echo Step 3: Running the application...
mvn javafx:run

pause 