#!/usr/bin/env bash
# Compila el código junto con las pruebas y las ejecuta
set -e
cd "$(dirname "$0")"
rm -rf bin-test
mkdir -p bin-test
javac -encoding UTF-8 -d bin-test $(find src test -name "*.java")
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp bin-test buscaminas.pruebas.PruebasBuscaminas
