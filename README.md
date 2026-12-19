# Gestor de Cuentas, Deudas y Abonos (`GestorCobrosCUH`)

Proyecto integrador de Ingeniería de Software desarrollado en Java 17 (`mx.com.cuh.cobros`). Permite registrar deudores y obligaciones, aplicar abonos validados, calcular saldos y estados de cuenta, y mantener trazabilidad de operaciones con persistencia reproducible.

> **Nota de seguridad:** Este repositorio no almacena credenciales, contraseñas ni claves reales.

## Instalación y ejecución rápida
```bash
cd 03_Software
mvn -B clean verify
./scripts/ejecutar.sh
```

## Índice de entregables
1. **Documentación técnica:** [`01_Documentacion_Tecnica/`](01_Documentacion_Tecnica/)
   - Documento integrador: [PDF](01_Documentacion_Tecnica/01_Documento_Integrador.pdf) · [fuente Markdown](01_Documentacion_Tecnica/01_Documento_Integrador.md)
   - Visión y planeación: [`Vision_y_Planeacion.md`](01_Documentacion_Tecnica/02_Vision_y_Planeacion/Vision_y_Planeacion.md)
   - Requisitos (RF, RNF y reglas de negocio): [`Requisitos.md`](01_Documentacion_Tecnica/03_Ingenieria_de_Requisitos/Requisitos.md) y [`Backlog.xlsx`](01_Documentacion_Tecnica/03_Ingenieria_de_Requisitos/Backlog.xlsx)
   - Diagramas UML: [`Diagramas_UML/`](01_Documentacion_Tecnica/04_Diseno_de_Software/Diagramas_UML/) (casos de uso, clases, estados y secuencia)
   - Patrones, acoplamiento y refactorización: [`Patrones_Acoplamiento_Refactorizacion.md`](01_Documentacion_Tecnica/05_Patrones_y_Calidad_Interna/Patrones_Acoplamiento_Refactorizacion.md)
2. **Control de versiones y CI/CD:** [`.github/workflows/ci-cd.yml`](.github/workflows/ci-cd.yml) y [`02_Gestion_CI_CD/`](02_Gestion_CI_CD/) (plan de despliegue, plan de rollback y diagrama del pipeline)
3. **Producto de software funcional:** [`03_Software/`](03_Software/) (aplicación Java 17 con Maven)
4. **Manual de usuario:** [`04_Manual_de_Usuario/Manual_de_Usuario.pdf`](04_Manual_de_Usuario/Manual_de_Usuario.pdf) (fuente editable: [`Manual_de_Usuario.md`](04_Manual_de_Usuario/Manual_de_Usuario.md))
5. **Registro de pruebas, trazabilidad y calidad:** [`05_Pruebas_y_Calidad/Registro_de_Calidad.xlsx`](05_Pruebas_y_Calidad/Registro_de_Calidad.xlsx) y evidencias en [`05_Pruebas_y_Calidad/Evidencias/`](05_Pruebas_y_Calidad/Evidencias/)
6. **Video demostrativo:** [`06_Video_Demostrativo/Demostracion_Gestor_de_Cobros.mp4`](06_Video_Demostrativo/Demostracion_Gestor_de_Cobros.mp4)
7. **Informe individual de colaboración técnica:** [`07_Colaboracion_Tecnica/Informe_de_Colaboracion.pdf`](07_Colaboracion_Tecnica/Informe_de_Colaboracion.pdf) y evidencias en [`07_Colaboracion_Tecnica/Evidencias/`](07_Colaboracion_Tecnica/Evidencias/)

## Pruebas unitarias y calidad
Las 38 pruebas (JUnit 5) están en [`03_Software/src/test/java/mx/com/cuh/cobros/`](03_Software/src/test/java/mx/com/cuh/cobros/) y se ejecutan con `mvn -B clean verify` desde `03_Software/`. Cada pull request las ejecuta en GitHub Actions, que además mide la cobertura con JaCoCo y falla si las líneas bajan de 90 % o las ramas de 80 %.

| Clase de prueba | Pruebas | Qué verifica |
|---|---|---|
| [`GestorCobrosServiceTest`](03_Software/src/test/java/mx/com/cuh/cobros/GestorCobrosServiceTest.java) | 12 | Casos de uso: deudores, deudas, abonos, saldo total y persistencia |
| [`DominioTest`](03_Software/src/test/java/mx/com/cuh/cobros/dominio/DominioTest.java) | 15 | Validaciones y estados de `Deudor`, `Deuda` y `Abono` |
| [`RepositorioCobrosArchivoTest`](03_Software/src/test/java/mx/com/cuh/cobros/persistencia/RepositorioCobrosArchivoTest.java) | 5 | Guardado, recarga y archivos incompletos o inexistentes |
| [`ConsolaCobrosTest`](03_Software/src/test/java/mx/com/cuh/cobros/ui/ConsolaCobrosTest.java) | 5 | Menú, coma decimal, montos inválidos y mensajes de error |
| [`MainTest`](03_Software/src/test/java/mx/com/cuh/cobros/MainTest.java) | 1 | Arranque de la aplicación con un archivo de datos temporal |

Resultado en GitHub Actions (ejecución [50470387583](https://github.com/cuh512510788-afk/proyecto-final/actions/runs/50470387583)): 38 pruebas, 0 fallos; cobertura de líneas 95,7 % y de ramas 84,6 %. La trazabilidad requisito → prueba (5 RF, 3 RNF y 16 reglas de negocio) está en [`Registro_de_Calidad.xlsx`](05_Pruebas_y_Calidad/Registro_de_Calidad.xlsx).
