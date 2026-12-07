#!/usr/bin/env bash
cd "$(dirname "$0")"
[ -f Buscaminas.jar ] || ./compilar.sh
java -Dfile.encoding=UTF-8 -jar Buscaminas.jar
