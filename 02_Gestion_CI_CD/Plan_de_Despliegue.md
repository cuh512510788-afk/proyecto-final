# Plan de Instalación y Despliegue (Versión v1.0.0)
1. Obtener la versión `v1.0.0` del repositorio.
2. Verificar Java 17+ y Maven 3.8+.
3. Ejecutar `mvn -B clean package` en `03_Software/`.
4. Ejecutar `java -Dcobros.data=database/datos_iniciales.csv -jar target/gestor-cobros-1.0.0.jar`.
