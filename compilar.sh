#!/bin/bash
# Compila el proyecto con javac puro, sin Maven.
set -e

mkdir -p bin

echo "Buscando archivos .java..."
find src/main/java -name "*.java" > sources.txt

echo "Compilando..."
javac -d bin -encoding UTF-8 @sources.txt
rm sources.txt

echo "Copiando archivos de configuracion (.properties)..."
cp src/main/resources/*.properties bin/

echo ""
echo "Compilacion exitosa. Los .class quedaron en la carpeta bin/"
echo "Ahora ejecuta: ./ejecutar.sh"
