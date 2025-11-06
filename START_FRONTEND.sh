#!/bin/bash
# Quick script to start the frontend dev server

cd "$(dirname "$0")/frontend"

echo "🚀 Starting ARClass Frontend..."
echo "📁 Directory: $(pwd)"

if [ ! -d "node_modules" ]; then
    echo "📦 Installing dependencies..."
    npm install
fi

echo "✨ Starting Vite dev server..."
echo "🌐 Frontend will be available at: http://localhost:5173"
echo ""
echo "Press Ctrl+C to stop the server"
echo ""

npm run dev

