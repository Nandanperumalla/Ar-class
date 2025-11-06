#!/bin/bash

# Quick run script from project root
# This script runs gradlew from the correct directory

echo "🚀 ARClass - Quick Run Script"
echo "==============================="
echo ""

# Navigate to AndroidApp directory
cd "$(dirname "$0")/AndroidApp" || exit 1

echo "📁 Changed to: $(pwd)"
echo ""

# Check if gradlew exists
if [ ! -f "./gradlew" ]; then
    echo "❌ Error: gradlew not found in AndroidApp directory"
    echo "   Make sure you're running this from the project root"
    echo "   Current directory: $(pwd)"
    exit 1
fi

# Make gradlew executable
chmod +x gradlew

echo "🔨 Building Android APK..."
echo ""

# Set Android SDK path if needed
if [ -z "$ANDROID_HOME" ]; then
    if [ -d "$HOME/Library/Android/sdk" ]; then
        export ANDROID_HOME="$HOME/Library/Android/sdk"
        echo "✓ Using Android SDK at: $ANDROID_HOME"
    fi
fi

# Use Java 21 for Android development (better compatibility)
if [ -d "/Library/Java/JavaVirtualMachines/jdk-21.jdk" ]; then
    export JAVA_HOME=$(/usr/libexec/java_home -v 21)
    echo "✓ Using Java 21 for build"
fi

# Build the APK
./gradlew assembleDebug

if [ $? -eq 0 ]; then
    echo ""
    echo "✅ Build successful!"
    echo ""
    echo "📦 APK location: app/build/outputs/apk/debug/app-debug.apk"
    echo ""
    
    # Check for connected devices
    if command -v adb &> /dev/null; then
        DEVICES=$(adb devices 2>/dev/null | grep -v "List" | grep "device" | wc -l | tr -d ' ')
        if [ "$DEVICES" -gt "0" ]; then
            echo "📲 Installing on connected device..."
            adb install -r app/build/outputs/apk/debug/app-debug.apk
            if [ $? -eq 0 ]; then
                echo "✅ App installed!"
                echo ""
                read -p "Launch app? (y/n) " -n 1 -r
                echo
                if [[ $REPLY =~ ^[Yy]$ ]]; then
                    adb shell am start -n com.arclass.app/.MainActivity
                    echo "🚀 App launched!"
                fi
            fi
        else
            echo "⚠️  No Android device connected"
            echo "   To install manually: adb install app/build/outputs/apk/debug/app-debug.apk"
        fi
    else
        echo "⚠️  adb not found. Install Android SDK Platform Tools to auto-install"
        echo "   Or manually install: adb install app/build/outputs/apk/debug/app-debug.apk"
    fi
else
    echo ""
    echo "❌ Build failed!"
    echo ""
    echo "Common fixes:"
    echo "  1. Open in Android Studio first to sync Gradle"
    echo "  2. Setup Firebase and add google-services.json"
    echo "  3. Check internet connection"
    exit 1
fi

