# Visión y Planeación — GestorCobrosCUH

## 1. Problema y oportunidad
El seguimiento de cuentas por cobrar con registros dispersos facilita errores de saldo, abonos repetidos y la pérdida del historial de pagos. GestorCobrosCUH ofrece un registro único, validado y persistente de deudores, deudas y abonos que se opera desde la consola.

## 2. Visión del producto
Una aplicación Java 17 sencilla y confiable con la que el encargado de cobranza registra deudores y deudas, aplica abonos con reglas de negocio estrictas y consulta en cualquier momento el saldo pendiente de cada deuda y el saldo total, con datos que se conservan entre sesiones y con calidad verificable de forma automática.

## 3. Usuarios e interesados
| Rol | Necesidad | Cómo la atiende el sistema |
|---|---|---|
| Encargado de cobranza (único actor del sistema) | Registrar y consultar deudas y abonos sin errores de cálculo | Casos de uso CU-01 a CU-04 (menú de consola) |
| Docente y revisores del proyecto | Verificar requisitos, diseño, pruebas y CI/CD de forma objetiva | Repositorio con trazabilidad, registro de calidad y pipeline en GitHub Actions |
| Mantenedor del código | Cambiar el sistema sin romperlo | Arquitectura por capas y suite de pruebas automatizada |

## 4. Objetivos medibles
| ID | Objetivo | Indicador | Meta |
|---|---|---|---|
| O-1 | Registrar deudores, deudas y abonos con validación | Reglas de negocio con al menos una prueba automatizada | 16 de 16 (RN-01 a RN-16) |
| O-2 | Saldos siempre exactos | Montos con `BigDecimal` a 2 decimales; ningún `double` ni `float` en el código | 0 usos |
| O-3 | Datos conservados entre sesiones | Recarga de archivo con deudores, deudas y abonos íntegros | Prueba de ida y vuelta en verde |
| O-4 | Calidad verificable | Build y pruebas con `mvn -B clean verify` en CI; cobertura JaCoCo | CI en verde; líneas ≥ 90 % y ramas ≥ 80 % |

## 5. Alcance
**Dentro del alcance (v1.0.0):**
- Alta de deudores, deudas y abonos; consulta de deudas, estados y saldo total.
- Persistencia en archivo de texto delimitado (`database/datos_iniciales.csv`).
- Pruebas unitarias, integración continua, plan de despliegue y plan de rollback.

**Fuera del alcance:**
- Interfaz gráfica o web, y acceso concurrente de varios usuarios.
- Autenticación y roles.
- Intereses, mora, multimoneda y facturación.
- Edición o baja de deudores y deudas (queda como propuesta en el backlog).

## 6. Restricciones y supuestos
- Java 17 o superior y Maven 3.8 o superior.
- Un solo usuario por ejecución; los datos viven en un archivo local.
- Una sola moneda; los montos se manejan con dos decimales y redondeo `HALF_UP`.
- El repositorio no almacena credenciales ni claves reales.

## 7. Riesgos y mitigaciones
| ID | Riesgo | Mitigación |
|---|---|---|
| R-1 | Errores de redondeo en saldos | `BigDecimal` con escala 2 y pruebas de redondeo y de saldo total (RNF-02) |
| R-2 | Datos inconsistentes al recargar el archivo | Pruebas de guardado y recarga, de líneas incompletas y de archivo inexistente |
| R-3 | Regresiones al cambiar el código | Suite automatizada en cada pull request y umbral de cobertura que hace fallar el build |
| R-4 | Documentación desincronizada con el código | Registro de calidad con trazabilidad requisito → prueba y revisión en cada entrega |
| R-5 | Entorno distinto en cada equipo | Build reproducible con Maven y Java 17, ejecutado en GitHub Actions |

## 8. Estrategia de entrega y control de versiones
1. Trabajo en ramas y cambios mediante *pull request* hacia `main`.
2. Cada pull request ejecuta `mvn -B clean verify` (pruebas y umbral de cobertura) y publica reportes y JAR.
3. Las versiones se publican con etiquetas `v*` (por ejemplo `v1.0.0`), que generan el *release* con el JAR.
4. Si una versión falla, se aplica el plan de rollback (`02_Gestion_CI_CD/Plan_de_Rollback.md`).

## 9. Entregables
Documentación técnica (`01_Documentacion_Tecnica/`), gestión CI/CD (`02_Gestion_CI_CD/`), software (`03_Software/`), manual de usuario (`04_Manual_de_Usuario/`), pruebas y calidad (`05_Pruebas_y_Calidad/`), video demostrativo (`06_Video_Demostrativo/`) e informe de colaboración (`07_Colaboracion_Tecnica/`).

> **Nota de elaboración:** este documento se redactó con asistencia de Claude (Anthropic) a partir del código, las pruebas y la documentación existentes del repositorio. El autor debe revisarlo y validarlo antes de su entrega. No incluye fechas de calendario ni responsables porque el repositorio no los registra.
