#!/bin/bash

echo "📱 ARClass - Quick Install Script"
echo "=================================="
echo ""

# Add ADB to path
export PATH="$HOME/Library/Android/sdk/platform-tools:$PATH"

# Check if ADB exists
if ! command -v adb &> /dev/null; then
    echo "❌ ADB not found!"
    echo "   Location: $HOME/Library/Android/sdk/platform-tools/adb"
    echo "   Make sure Android SDK is installed"
    exit 1
fi

echo "🔍 Checking for connected devices..."
echo ""

DEVICES=$(adb devices | grep -v "List" | grep "device" | wc -l | tr -d ' ')

if [ "$DEVICES" -eq "0" ]; then
    echo "⚠️  No devices connected!"
    echo ""
    echo "Please:"
    echo "  1. Connect your Android phone via USB"
    echo "  2. Enable USB debugging:"
    echo "     Settings → Developer Options → USB Debugging"
    echo "  3. Allow USB debugging on your phone"
    echo ""
    echo "Then run this script again!"
    exit 1
fi

echo "✅ Device found!"
echo ""
echo "📦 Installing APK..."
echo ""

APK_PATH="app/build/outputs/apk/debug/app-debug.apk"

if [ ! -f "$APK_PATH" ]; then
    echo "❌ APK not found at: $APK_PATH"
    echo "   Run './gradlew assembleDebug' first"
    exit 1
fi

adb install -r "$APK_PATH"

if [ $? -eq 0 ]; then
    echo ""
    echo "✅ Installation successful!"
    echo ""
    read -p "🚀 Launch app now? (y/n) " -n 1 -r
    echo
    if [[ $REPLY =~ ^[Yy]$ ]]; then
        adb shell am start -n com.arclass.app/.MainActivity
        echo "✅ App launched!"
    fi
else
    echo ""
    echo "❌ Installation failed!"
    echo "   Try: adb uninstall com.arclass.app (to remove old version)"
    exit 1
fi
