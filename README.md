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
1. Documentación técnica: [`01_Documentacion_Tecnica/`](01_Documentacion_Tecnica/) (documento integrador, diagramas UML, patrones y calidad interna)
2. Control de versiones y CI/CD: [`.github/workflows/ci-cd.yml`](.github/workflows/ci-cd.yml) y [`02_Gestion_CI_CD/`](02_Gestion_CI_CD/) (plan de despliegue, plan de rollback y diagrama del pipeline)
3. Producto de software funcional: [`03_Software/`](03_Software/) (aplicación Java 17 con Maven)
4. Manual de usuario: [`04_Manual_de_Usuario/Manual_de_Usuario.pdf`](04_Manual_de_Usuario/Manual_de_Usuario.pdf) (fuente editable: [`Manual_de_Usuario.md`](04_Manual_de_Usuario/Manual_de_Usuario.md))
5. Registro de pruebas, trazabilidad y calidad: [`05_Pruebas_y_Calidad/Registro_de_Calidad.xlsx`](05_Pruebas_y_Calidad/Registro_de_Calidad.xlsx) y evidencias en [`05_Pruebas_y_Calidad/Evidencias/`](05_Pruebas_y_Calidad/Evidencias/)
6. Video demostrativo: [`06_Video_Demostrativo/Demostracion_Gestor_de_Cobros.mp4`](06_Video_Demostrativo/Demostracion_Gestor_de_Cobros.mp4)
7. Informe individual de colaboración técnica: [`07_Colaboracion_Tecnica/Informe_de_Colaboracion.pdf`](07_Colaboracion_Tecnica/Informe_de_Colaboracion.pdf) y evidencias en [`07_Colaboracion_Tecnica/Evidencias/`](07_Colaboracion_Tecnica/Evidencias/)

## Pruebas unitarias
Las pruebas (JUnit 5) están en [`03_Software/src/test/java/mx/com/cuh/cobros/GestorCobrosServiceTest.java`](03_Software/src/test/java/mx/com/cuh/cobros/GestorCobrosServiceTest.java) y se ejecutan con `mvn -B clean verify` desde `03_Software/`.

| Prueba | Qué verifica |
|---|---|
| `debeRegistrarDeudaAplicarAbonoParcialYLiquidarPersistiendoEnArchivo` | Alta de deudor y deuda, abono parcial (`PARCIAL`), liquidación (`LIQUIDADA`) y persistencia al recargar |
| `debeRechazarAbonoMayorAlSaldoPendiente` | Un abono mayor al saldo pendiente es rechazado |
| `debeRechazarAbonoDuplicado` | No se permite reutilizar el ID de un abono |
| `debeCargarLosAbonosAsociadosAUnaDeuda` | Al recargar el archivo, los abonos quedan asociados a su deuda y el saldo es correcto |

La trazabilidad entre funcionalidades, pruebas y evidencias está en [`05_Pruebas_y_Calidad/Registro_de_Calidad.xlsx`](05_Pruebas_y_Calidad/Registro_de_Calidad.xlsx).
