#!/usr/bin/env bash
# Compila el proyecto y genera Buscaminas.jar
set -e
cd "$(dirname "$0")"
rm -rf bin
mkdir -p bin
javac -encoding UTF-8 -d bin $(find src -name "*.java")
jar cfe Buscaminas.jar buscaminas.Main -C bin .
echo "Compilado. Para jugar: java -jar Buscaminas.jar"
