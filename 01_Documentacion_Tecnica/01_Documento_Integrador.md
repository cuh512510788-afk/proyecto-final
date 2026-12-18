# Documento Técnico Integrador — GestorCobrosCUH

## 1. Visión y planeación
Sistema en Java 17 para gestionar deudores, deudas y abonos con persistencia local reproducible (`datos_iniciales.csv`) y trazabilidad completa en Git y GitHub Actions.

## 2. Ingeniería de requisitos y diseño
- Requisitos funcionales (`RF-01` a `RF-05`) y no funcionales medibles (`RNF-01` a `RNF-03`) en `03_Ingenieria_de_Requisitos/` y `Backlog.xlsx`.
- Arquitectura monolítica modular (`dominio`, `servicio`, `persistencia`, `ui`) y diagramas editables en `04_Diseno_de_Software/Diagramas_UML/`.

## 3. Patrones, calidad interna y operación
- Inyección de dependencias por constructor, análisis de acoplamiento y cohesión en tres componentes, refactorización documentada y planes de despliegue/rollback en `05_Patrones_y_Calidad_Interna/` y `02_Gestion_CI_CD/`.

## 4. Conclusiones individuales
Integrar requisitos, diseño, código probado, CI/CD, métricas y colaboración técnica en un único repositorio asegura reproducibilidad, reduce errores por desincronización documental y permite verificar cada decisión con evidencias objetivas.

## 5. Referencias (APA 7)
- Freeman, E., & Robson, E. (2020). *Head First design patterns* (2.ª ed.). O'Reilly Media.
- Gamma, E., Helm, R., Johnson, R., & Vlissides, J. (1994). *Design patterns: Elements of reusable object-oriented software*. Addison-Wesley.
- Martin, R. C. (2017). *Clean architecture: A craftsman's guide to software structure and design*. Prentice Hall.
- Object Management Group. (2017). *OMG Unified Modeling Language (OMG UML)* (Versión 2.5.1). https://www.omg.org/spec/UML/2.5.1
