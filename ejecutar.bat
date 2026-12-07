@echo off
cd /d "%~dp0"
if not exist Buscaminas.jar call compilar.bat
java -Dfile.encoding=UTF-8 -jar Buscaminas.jar
