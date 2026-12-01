#!/bin/sh
# Compila la etapa 4 y genera cemestre.jar en esta misma carpeta.
# Uso: sh compilar.sh   (desde cualquier carpeta)
# Despues: java -jar cemestre.jar
set -e
cd "$(dirname "$0")"

rm -rf build
mkdir build

find src -name '*.java' > fuentes.txt
javac -encoding UTF-8 -cp lib/gson-2.15.0.jar -d build @fuentes.txt
rm fuentes.txt

# Archivos que no son codigo (iconos) se copian para que entren al jar
if [ -d src/resources ]; then
    cp -r src/resources build/
fi

jar cfm cemestre.jar MANIFEST.MF -C build .
echo "Listo. Ejecute: java -jar cemestre.jar"
