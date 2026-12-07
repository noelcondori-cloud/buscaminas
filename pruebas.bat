@echo off
rem Compila el codigo junto con las pruebas y las ejecuta
cd /d "%~dp0"
chcp 65001 > nul
if exist bin-test rmdir /s /q bin-test
mkdir bin-test
dir /s /b src\*.java test\*.java > fuentes.txt
javac -encoding UTF-8 -d bin-test @fuentes.txt || exit /b 1
del fuentes.txt
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp bin-test buscaminas.pruebas.PruebasBuscaminas
