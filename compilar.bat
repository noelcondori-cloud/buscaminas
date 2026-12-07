@echo off
rem Compila el proyecto y genera Buscaminas.jar
cd /d "%~dp0"
if exist bin rmdir /s /q bin
mkdir bin
dir /s /b src\*.java > fuentes.txt
javac -encoding UTF-8 -d bin @fuentes.txt || goto error
del fuentes.txt
jar cfe Buscaminas.jar buscaminas.Main -C bin .
echo Compilado. Para jugar: java -jar Buscaminas.jar
goto :eof
:error
echo Error de compilacion
exit /b 1
