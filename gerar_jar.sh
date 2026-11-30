#!/bin/bash
# Compila o projeto e gera o executavel Forca.jar (Linux / macOS).
# Requisitos: JDK 11 ou superior e o arquivo lib/xstream-1.4.19.jar.
cd "$(dirname "$0")" || exit 1

XSTREAM="lib/xstream-1.4.19.jar"
if [ ! -f "$XSTREAM" ]; then
  echo "ERRO: coloque o arquivo xstream-1.4.19.jar dentro da pasta lib (veja lib/LEIA-ME.txt)."
  exit 1
fi

rm -rf build Forca.jar
mkdir -p build/classes

javac -encoding UTF-8 -sourcepath . -cp "$XSTREAM" -d build/classes Main.java || exit 1
cp -r images build/classes/

cat > build/manifest.txt <<'EOM'
Main-Class: Main
Class-Path: lib/xstream-1.4.19.jar
Add-Opens: java.base/java.util java.base/java.time java.base/java.lang java.base/java.text java.base/java.util.concurrent java.desktop/java.awt
EOM

jar cfm Forca.jar build/manifest.txt -C build/classes . || exit 1
echo "OK! Gerado Forca.jar. Para executar:  java -jar Forca.jar"
