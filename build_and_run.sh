#!/bin/bash
# ─────────────────────────────────────────────────────
#  Checkers Game – Build & Run Script
#  Works on macOS, Linux, and Git Bash / WSL on Windows
# ─────────────────────────────────────────────────────

set -e

SRC_DIR="src"
OUT_DIR="out"
JAR_NAME="CheckersGame.jar"
MAIN_CLASS="game.Main"

echo "==> Cleaning old build..."
rm -rf "$OUT_DIR"
mkdir -p "$OUT_DIR"

echo "==> Compiling Java sources..."
find "$SRC_DIR" -name "*.java" > sources.txt
javac -d "$OUT_DIR" @sources.txt
rm sources.txt

echo "==> Packaging into JAR..."
# Create a manifest
echo "Main-Class: $MAIN_CLASS" > manifest.txt
jar cfm "$JAR_NAME" manifest.txt -C "$OUT_DIR" .
rm manifest.txt

echo ""
echo "✅  Build successful!  Run with:"
echo "    java -jar $JAR_NAME"
echo ""

echo "==> Launching game..."
java -jar "$JAR_NAME"
