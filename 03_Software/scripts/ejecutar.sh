#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
mvn -B clean package
java -Dcobros.data=database/datos_iniciales.csv -jar target/gestor-cobros-1.0.0.jar
