#!/bin/bash

echo "Weather Information App - Build Script"
echo "====================================="

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo "Error: Java is not installed or not in PATH"
    echo "Please install Java 11 or higher"
    exit 1
fi

echo "Java found. Checking version..."
java -version

# Set JavaFX path (modify this path to match your JavaFX installation)
JAVAFX_PATH=${JAVAFX_HOME}
if [ ! -d "$JAVAFX_PATH" ]; then
    echo "Trying default JavaFX paths..."
    if [ -d "/usr/share/openjfx/lib" ]; then
        JAVAFX_PATH="/usr/share/openjfx"
    elif [ -d "/opt/javafx-sdk-17/lib" ]; then
        JAVAFX_PATH="/opt/javafx-sdk-17"
    elif [ -d "$HOME/javafx-sdk-17/lib" ]; then
        JAVAFX_PATH="$HOME/javafx-sdk-17"
    else
        echo "Error: JavaFX SDK not found"
        echo "Please install JavaFX SDK and set JAVAFX_HOME environment variable"
        echo "Or place JavaFX SDK in /opt/javafx-sdk-17"
        exit 1
    fi
fi

echo "Using JavaFX path: $JAVAFX_PATH"

# Clean previous compiled files
echo "Cleaning previous compiled files..."
rm -f *.class

# Compile the application
echo "Compiling Weather Information App..."
javac --module-path "$JAVAFX_PATH/lib" --add-modules javafx.controls,javafx.fxml WeatherApp.java WeatherData.java WeatherAPI.java JSONObject.java JSONArray.java

if [ $? -ne 0 ]; then
    echo "Compilation failed!"
    exit 1
fi

echo "Compilation successful!"

# Run the application
echo "Starting Weather Information App..."
java --module-path "$JAVAFX_PATH/lib" --add-modules javafx.controls,javafx.fxml WeatherApp

echo "Application closed."
