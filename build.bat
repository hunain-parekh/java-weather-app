@echo off
echo Weather Information App - Build Script
echo =====================================

REM Check if Java is installed
java -version >nul 2>&1
if errorlevel 1 (
    echo Error: Java is not installed or not in PATH
    echo Please install Java 11 or higher
    pause
    exit /b 1
)

echo Java found. Checking version...
java -version

REM Set JavaFX path (modify this path to match your JavaFX installation)
set JAVAFX_PATH=%JAVAFX_HOME%
if not exist "%JAVAFX_PATH%" (
    echo Trying default JavaFX paths...
    if exist "C:\Program Files\Java\javafx-sdk-17.0.16\lib" (
        set JAVAFX_PATH=C:\Program Files\Java\javafx-sdk-17.0.16
    ) else if exist "C:\Program Files\Java\javafx-sdk-17\lib" (
        set JAVAFX_PATH=C:\Program Files\Java\javafx-sdk-17
    ) else if exist "C:\javafx-sdk-17\lib" (
        set JAVAFX_PATH=C:\javafx-sdk-17
    ) else (
        echo Error: JavaFX SDK not found
        echo Please install JavaFX SDK and set JAVAFX_HOME environment variable
        echo Or place JavaFX SDK in C:\Program Files\Java\javafx-sdk-17.0.16
        pause
        exit /b 1
    )
)

echo Using JavaFX path: %JAVAFX_PATH%

REM Clean previous compiled files
echo Cleaning previous compiled files...
del /q *.class 2>nul

REM Compile the application
echo Compiling Weather Information App...
javac --module-path "%JAVAFX_PATH%\lib" --add-modules javafx.controls,javafx.fxml WeatherApp.java WeatherData.java WeatherAPI.java JSONObject.java JSONArray.java

if errorlevel 1 (
    echo Compilation failed!
    pause
    exit /b 1
)

echo Compilation successful!

REM Run the application
echo Starting Weather Information App...
java --module-path "%JAVAFX_PATH%\lib" --add-modules javafx.controls,javafx.fxml WeatherApp

echo Application closed.
pause
