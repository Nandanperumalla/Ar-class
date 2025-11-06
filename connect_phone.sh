#!/bin/bash

echo "🔌 Connecting Phone to Android Studio"
echo ""
echo "Step 1: Enable Developer Options on phone:"
echo "   Settings → About Phone → Tap Build Number 7 times"
echo ""
echo "Step 2: Enable USB Debugging:"
echo "   Settings → Developer Options → USB Debugging ON"
echo ""
echo "Step 3: Connect phone via USB"
echo ""
echo "Step 4: Set USB mode to 'File Transfer' on phone"
echo ""
echo "Step 5: Check connection..."
echo ""

export PATH="$PATH:$HOME/Library/Android/sdk/platform-tools"

if command -v adb &> /dev/null || [ -f "$HOME/Library/Android/sdk/platform-tools/adb" ]; then
    if [ -f "$HOME/Library/Android/sdk/platform-tools/adb" ]; then
        ADB_CMD="$HOME/Library/Android/sdk/platform-tools/adb"
    else
        ADB_CMD="adb"
    fi
    
    $ADB_CMD kill-server 2>/dev/null
    sleep 2
    $ADB_CMD start-server 2>/dev/null
    
    echo "Checking for connected devices..."
    DEVICES=$($ADB_CMD devices 2>/dev/null | grep -v "List of devices" | grep -v "^$" | grep "device$")
    
    if [ -n "$DEVICES" ]; then
        echo "✅ Device connected!"
        echo ""
        echo "$DEVICES"
        echo ""
        echo "Your phone is ready for Android Studio!"
    else
        echo "❌ No device found"
        echo ""
        echo "Troubleshooting:"
        echo "1. Make sure USB Debugging is enabled"
        echo "2. Check USB mode is 'File Transfer'"
        echo "3. Authorize computer on phone (check for popup)"
        echo "4. Try different USB cable/port"
    fi
else
    echo "❌ ADB not found"
    echo ""
    echo "Android Studio will handle connection automatically"
    echo "Just connect phone and open Android Studio"
fi

echo ""
echo "📱 Next: Open Android Studio and click Run (▶️)"
