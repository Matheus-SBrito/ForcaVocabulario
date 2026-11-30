@echo off
REM Compila o projeto e gera o executavel Forca.jar (Windows).
REM Requisitos: JDK 11 ou superior e o arquivo lib\xstream-1.4.19.jar.
cd /d "%~dp0"

if not exist "lib\xstream-1.4.19.jar" (
  echo ERRO: coloque o arquivo xstream-1.4.19.jar dentro da pasta lib ^(veja lib\LEIA-ME.txt^).
  pause
  exit /b 1
)

if exist build rmdir /s /q build
if exist Forca.jar del Forca.jar
mkdir build\classes

javac -encoding UTF-8 -sourcepath . -cp "lib\xstream-1.4.19.jar" -d build\classes Main.java
if errorlevel 1 (
  echo ERRO na compilacao. Confira se o JDK esta instalado ^(javac -version^).
  pause
  exit /b 1
)
xcopy /e /i /q images build\classes\images >nul

(
echo Main-Class: Main
echo Class-Path: lib/xstream-1.4.19.jar
echo Add-Opens: java.base/java.util java.base/java.time java.base/java.lang java.base/java.text java.base/java.util.concurrent java.desktop/java.awt
) > build\manifest.txt

jar cfm Forca.jar build\manifest.txt -C build\classes .
echo.
echo OK! Gerado Forca.jar. Para executar:  java -jar Forca.jar
pause
