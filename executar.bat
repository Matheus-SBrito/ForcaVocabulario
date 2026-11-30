@echo off
cd /d "%~dp0"
java -jar Forca.jar
if errorlevel 1 pause
