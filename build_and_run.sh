#!/bin/bash

# ARClass - Build and Run Script
# This script helps build and run the Android app

echo "🚀 ARClass - Build and Run Script"
echo "=================================="
echo ""

# Check if Android SDK is available
if [ -z "$ANDROID_HOME" ]; then
    echo "⚠️  ANDROID_HOME not set. Checking common locations..."
    if [ -d "$HOME/Library/Android/sdk" ]; then
        export ANDROID_HOME="$HOME/Library/Android/sdk"
        echo "✓ Found Android SDK at $ANDROID_HOME"
    else
        echo "❌ Android SDK not found. Please set ANDROID_HOME"
        exit 1
    fi
fi

# Navigate to Android project
cd "$(dirname "$0")/AndroidApp" || exit 1

echo ""
echo "📱 Building Android APK..."
echo ""

# Check if gradlew exists, if not create it
if [ ! -f "./gradlew" ]; then
    echo "Creating gradlew wrapper..."
    # This would normally be done by Android Studio, but we'll try to build with system gradle
    echo "⚠️  gradlew not found. Make sure to open project in Android Studio first."
    echo "   Or install Gradle and run: gradle build"
    exit 1
fi

# Check for google-services.json
if [ ! -f "./app/google-services.json" ] || grep -q "REPLACE_WITH_YOUR" "./app/google-services.json" 2>/dev/null; then
    echo ""
    echo "⚠️  WARNING: google-services.json is missing or incomplete!"
    echo "   Please:"
    echo "   1. Go to Firebase Console"
    echo "   2. Project Settings -> Your Apps -> Add Android App"
    echo "   3. Package: com.arclass.app"
    echo "   4. Download google-services.json -> Place in app/ folder"
    echo ""
    read -p "Continue anyway? (y/n) " -n 1 -r
    echo
    if [[ ! $REPLY =~ ^[Yy]$ ]]; then
        exit 1
    fi
fi

# Build APK
echo "🔨 Building debug APK..."
./gradlew assembleDebug

if [ $? -eq 0 ]; then
    echo ""
    echo "✅ Build successful!"
    echo ""
    echo "📦 APK location: app/build/outputs/apk/debug/app-debug.apk"
    echo ""
    
    # Check if device is connected
    if command -v adb &> /dev/null; then
        DEVICES=$(adb devices | grep -v "List" | grep "device" | wc -l)
        if [ "$DEVICES" -gt 0 ]; then
            echo "📲 Installing on connected device..."
            adb install -r app/build/outputs/apk/debug/app-debug.apk
            if [ $? -eq 0 ]; then
                echo "✅ App installed successfully!"
                echo ""
                read -p "Launch app? (y/n) " -n 1 -r
                echo
                if [[ $REPLY =~ ^[Yy]$ ]]; then
                    adb shell am start -n com.arclass.app/.MainActivity
                fi
            fi
        else
            echo "⚠️  No Android device connected"
            echo "   Connect device via USB and enable USB debugging"
            echo "   Or use: adb install app/build/outputs/apk/debug/app-debug.apk"
        fi
    else
        echo "⚠️  adb not found. Install Android SDK Platform Tools"
    fi
else
    echo ""
    echo "❌ Build failed! Check errors above."
    exit 1
fi

