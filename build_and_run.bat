@echo off
REM ─────────────────────────────────────────────────────
REM  Checkers Game – Build & Run Script (Windows)
REM ─────────────────────────────────────────────────────

set SRC_DIR=src
set OUT_DIR=out
set JAR_NAME=CheckersGame.jar
set MAIN_CLASS=game.Main

echo =^> Cleaning old build...
if exist %OUT_DIR% rmdir /s /q %OUT_DIR%
mkdir %OUT_DIR%

echo =^> Compiling Java sources...
dir /s /b %SRC_DIR%\*.java > sources.txt
javac -d %OUT_DIR% @sources.txt
del sources.txt

echo =^> Packaging into JAR...
echo Main-Class: %MAIN_CLASS% > manifest.txt
jar cfm %JAR_NAME% manifest.txt -C %OUT_DIR% .
del manifest.txt

echo.
echo Build successful! Launching game...
echo.

java -jar %JAR_NAME%
