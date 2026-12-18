#!/usr/bin/env bash
set -euo pipefail

mkdir -p \
  01_Documentacion_Tecnica/02_Vision_y_Planeacion \
  01_Documentacion_Tecnica/03_Ingenieria_de_Requisitos \
  01_Documentacion_Tecnica/04_Diseno_de_Software/Arquitectura \
  01_Documentacion_Tecnica/04_Diseno_de_Software/Diagramas_UML \
  01_Documentacion_Tecnica/04_Diseno_de_Software/Modelos_de_Datos \
  01_Documentacion_Tecnica/04_Diseno_de_Software/Prototipos \
  01_Documentacion_Tecnica/05_Patrones_y_Calidad_Interna \
  01_Documentacion_Tecnica/06_Mantenimiento \
  02_Gestion_CI_CD/Evidencias_de_Ejecucion \
  02_Gestion_CI_CD/Registro_de_Cambios \
  03_Software/src/main/java/mx/com/cuh/cobros/dominio \
  03_Software/src/main/java/mx/com/cuh/cobros/servicio \
  03_Software/src/main/java/mx/com/cuh/cobros/persistencia \
  03_Software/src/main/java/mx/com/cuh/cobros/ui \
  03_Software/src/main/resources \
  03_Software/src/test/java/mx/com/cuh/cobros \
  03_Software/tests \
  03_Software/config \
  03_Software/database \
  03_Software/scripts \
  04_Manual_de_Usuario \
  05_Pruebas_y_Calidad/Evidencias \
  06_Video_Demostrativo \
  07_Colaboracion_Tecnica/Evidencias \
  .github/workflows

echo "Estructura de carpetas creada."
