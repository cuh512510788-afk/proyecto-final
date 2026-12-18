# Procedimiento de Reversión (Rollback)
1. Seleccionar etiqueta o commit estable previo (ej. `v0.9.0`).
2. Ejecutar `workflow_dispatch` con `rollback_ref` o revertir `03_Software` hacia esa referencia y recompilar con `mvn -B clean package`.
3. Restaurar respaldo de `database/datos_iniciales.csv` si aplica y verificar arranque y consulta de saldos.
