# Documento Técnico Integrador — GestorCobrosCUH

## 1. Visión y planeación
GestorCobrosCUH es un sistema en Java 17 para gestionar deudores, deudas y abonos desde la consola, con persistencia local reproducible (`datos_iniciales.csv`) y trazabilidad completa en Git y GitHub Actions. El detalle está en `02_Vision_y_Planeacion/Vision_y_Planeacion.md`.

| ID | Objetivo | Meta |
|---|---|---|
| O-1 | Registrar deudores, deudas y abonos con validación | 16 de 16 reglas de negocio con prueba automatizada |
| O-2 | Saldos siempre exactos | `BigDecimal` a 2 decimales; 0 usos de `double`/`float` |
| O-3 | Datos conservados entre sesiones | Prueba de guardado y recarga en verde |
| O-4 | Calidad verificable | CI en verde; cobertura de líneas ≥ 90 % y de ramas ≥ 80 % |

El único actor es el encargado de cobranza. Quedan fuera de la versión 1.0.0 la interfaz gráfica, la autenticación, los intereses y la edición o baja de registros.

## 2. Ingeniería de requisitos
Los requisitos funcionales (`RF-01` a `RF-05`), los no funcionales medibles (`RNF-01` a `RNF-03`) y las reglas de negocio (`RN-01` a `RN-16`) están en `03_Ingenieria_de_Requisitos/Requisitos.md`; el backlog con prioridades MoSCoW está en `03_Ingenieria_de_Requisitos/Backlog.xlsx`.

| ID | Requisito funcional |
|---|---|
| RF-01 | Registrar un deudor con ID y nombre |
| RF-02 | Registrar una deuda asociada a un deudor existente |
| RF-03 | Registrar abonos que reduzcan el saldo y actualicen el estado |
| RF-04 | Consultar deudas, saldos, estados y el saldo total pendiente |
| RF-05 | Guardar los datos en archivo y recargarlos al iniciar |

| ID | Requisito no funcional | Métrica |
|---|---|---|
| RNF-01 | Reproducibilidad del build | `mvn -B clean verify` en `BUILD SUCCESS` en GitHub Actions |
| RNF-02 | Exactitud monetaria | `BigDecimal` con 2 decimales; saldo total sin deudas igual a `0.00` |
| RNF-03 | Calidad verificable | Líneas ≥ 90 % y ramas ≥ 80 % (regla `jacoco:check` en el build) |

Cada requisito y cada regla de negocio se enlaza con pruebas concretas en `05_Pruebas_y_Calidad/Registro_de_Calidad.xlsx` (hoja Trazabilidad).

## 3. Diseño de software
Arquitectura monolítica modular con cuatro paquetes bajo `mx.com.cuh.cobros`: `dominio` (entidades y reglas propias), `servicio` (casos de uso), `persistencia` (repositorio en archivo) y `ui` (consola). Las dependencias van en un solo sentido: `ui` → `servicio` → `persistencia` y `dominio`. Los diagramas editables están en `04_Diseno_de_Software/Diagramas_UML/`.

![Figura 1. Casos de uso: el encargado de cobranza opera cuatro casos de uso](04_Diseno_de_Software/Diagramas_UML/casos_de_uso.svg)

![Figura 2. Diagrama de clases del sistema](04_Diseno_de_Software/Diagramas_UML/clases.svg)

![Figura 3. Máquina de estados de una deuda](04_Diseno_de_Software/Diagramas_UML/maquina_estados_deuda.svg)

![Figura 4. Secuencia al registrar un abono (equivalente en Mermaid de secuencia_abono.puml)](04_Diseno_de_Software/Diagramas_UML/secuencia_abono.svg)

## 4. Patrones, calidad interna y operación
Se aplican inyección de dependencias por constructor, el patrón Repositorio (interfaz `RepositorioCobros`), una capa de servicio y entidades que validan sus invariantes. El análisis de acoplamiento y cohesión de `ConsolaCobros`, `GestorCobrosService` y `RepositorioCobrosArchivo`, la refactorización documentada y las oportunidades de mejora están en `05_Patrones_y_Calidad_Interna/Patrones_Acoplamiento_Refactorizacion.md`.

| Componente | Acoplamiento eferente | Acoplamiento aferente | Cohesión |
|---|---|---|---|
| `ConsolaCobros` | 3 | 1 | Comunicacional |
| `GestorCobrosService` | 4 | 2 | Funcional |
| `RepositorioCobrosArchivo` | 5 | 1 | Funcional |

## 5. Pruebas y calidad
La suite JUnit 5 tiene **38 pruebas** en cinco clases y todas pasan en GitHub Actions (ejecución 50470387583 del pull request 2: 38 ejecutadas, 0 fallos, 0 errores, 0 omitidas, y regla de cobertura cumplida). La cobertura medida con JaCoCo en esa ejecución fue de **95,7 % de líneas** (267 de 279) y **84,6 % de ramas** (110 de 130).

| Paquete | Líneas cubiertas | Ramas cubiertas |
|---|---|---|
| `dominio` | 92,7 % (89/96) | 79,5 % (62/78) |
| `persistencia` | 93,8 % (60/64) | 96,2 % (25/26) |
| `servicio` | 100 % (48/48) | 81,2 % (13/16) |
| `ui` | 100 % (65/65) | 100 % (10/10) |
| Raíz (`Main`) | 83,3 % (5/6) | sin ramas |
| **Total** | **95,7 %** (267/279) | **84,6 %** (110/130) |

Las 16 reglas de negocio y los 5 requisitos funcionales tienen al menos una prueba automatizada. Durante la revisión se corrigieron dos defectos: una prueba que comparaba `BigDecimal.ZERO` con `0.00` (el método `equals` distingue la escala) y un saldo total sin deudas que devolvía `0` en lugar de `0.00`. El registro completo de casos, trazabilidad, defectos y observaciones está en `05_Pruebas_y_Calidad/Registro_de_Calidad.xlsx`.

## 6. CI/CD y operación
El workflow `.github/workflows/ci-cd.yml` ejecuta en cada pull request `mvn -B clean verify` con Java 17, publica los reportes de pruebas y cobertura y el JAR, y resume pruebas y cobertura en el job. Al crear una etiqueta `v*` se publica un *release* con el JAR; la versión actual es `v1.0.0`. El plan de despliegue, el plan de rollback (reejecución desde una referencia estable con `workflow_dispatch`) y el diagrama del pipeline están en `02_Gestion_CI_CD/`.

## 7. Colaboración técnica
El informe individual de colaboración (`07_Colaboracion_Tecnica/Informe_de_Colaboracion.pdf`) documenta el trabajo sobre el repositorio compartido mediante *fork*, la revisión técnica del repositorio propio y sus evidencias.

## 8. Conclusiones individuales
Integrar requisitos, diseño, código probado, CI/CD, métricas y colaboración técnica en un único repositorio asegura reproducibilidad, reduce errores por desincronización documental y permite verificar cada decisión con evidencias objetivas.

## 9. Índice de entregables
| N.º | Entregable | Ubicación |
|---|---|---|
| 1 | Documentación técnica (este documento, visión, requisitos, UML, patrones) | `01_Documentacion_Tecnica/` |
| 2 | Control de versiones y CI/CD | `.github/workflows/ci-cd.yml`, `02_Gestion_CI_CD/` |
| 3 | Producto de software | `03_Software/` |
| 4 | Manual de usuario | `04_Manual_de_Usuario/Manual_de_Usuario.pdf` |
| 5 | Pruebas, trazabilidad y calidad | `05_Pruebas_y_Calidad/` |
| 6 | Video demostrativo | `06_Video_Demostrativo/` |
| 7 | Informe de colaboración técnica | `07_Colaboracion_Tecnica/` |

## 10. Referencias (APA 7)
- Freeman, E., & Robson, E. (2020). *Head First design patterns* (2.ª ed.). O'Reilly Media.
- Gamma, E., Helm, R., Johnson, R., & Vlissides, J. (1994). *Design patterns: Elements of reusable object-oriented software*. Addison-Wesley.
- Martin, R. C. (2017). *Clean architecture: A craftsman's guide to software structure and design*. Prentice Hall.
- Object Management Group. (2017). *OMG Unified Modeling Language (OMG UML)* (Versión 2.5.1). https://www.omg.org/spec/UML/2.5.1
