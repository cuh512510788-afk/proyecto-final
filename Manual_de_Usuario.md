# Manual de Usuario

## Gestor de Deudas y Abonos

**Versión:** 1.0.0  
**Sistema:** Aplicación de consola para registrar deudores, deudas y abonos.

## 1. Requisitos

- Java 17 o una versión posterior.
- Maven, si se desea compilar o ejecutar las pruebas.
- Tener disponibles los archivos del proyecto `03_Software`.

Para comprobar Java desde una terminal:

```text
java -version
```

## 2. Inicio de la aplicación

Abra una terminal dentro de la carpeta `03_Software` y ejecute:

```bash
./scripts/ejecutar.sh
```

En Windows, también puede compilar el proyecto con Maven y ejecutar el archivo JAR generado:

```text
mvn -B clean package
java -Dcobros.data=database/datos_iniciales.csv -jar target/gestor-cobros-1.0.0.jar
```

Si Maven no está instalado o no está configurado en el `PATH`, use una instalación de Maven disponible o añada Maven al `PATH` antes de ejecutar los comandos anteriores.

Al iniciar, se carga la información de `database/datos_iniciales.csv` y aparece el siguiente menú:

```text
=== GESTOR DE DEUDAS Y ABONOS ===
1. Registrar deudor
2. Registrar deuda
3. Registrar abono
4. Consultar deudas y saldos
0. Salir
Elige una opción:
```

## 3. Registrar un deudor

Seleccione la opción `1`.

Ingrese:

1. **ID del deudor**, por ejemplo `D-003`.
2. **Nombre completo**, por ejemplo `María López`.

Ejemplo:

```text
ID del deudor (ej. D-003): D-003
Nombre completo: María López
Deudor registrado: D-003 - María López
```

### Reglas

- El ID no puede estar vacío.
- El nombre no puede estar vacío.
- No se permite registrar dos veces el mismo ID.

## 4. Registrar una deuda

Seleccione la opción `2`.

Ingrese:

1. **ID de la deuda**, por ejemplo `C-103`.
2. **ID del deudor** que ya haya sido registrado.
3. **Concepto** de la deuda.
4. **Monto total**.

Ejemplo:

```text
ID de la deuda (ej. C-103): C-103
ID del deudor: D-003
Concepto: Curso de capacitación
Monto total: 3000
Deuda registrada con saldo pendiente: $3000.00
```

### Reglas

- El deudor debe existir previamente.
- El ID de la deuda no puede estar repetido.
- El concepto no puede estar vacío.
- El monto debe ser mayor que cero.
- Los números pueden escribirse con punto o coma decimal.

## 5. Registrar un abono

Seleccione la opción `3`.

Ingrese:

1. **ID del abono**, por ejemplo `A-202`.
2. **ID de la deuda** donde se aplicará el abono.
3. **Monto del abono**.
4. **Nota**, que puede dejarse en blanco.

Ejemplo:

```text
ID del abono (ej. A-202): A-202
ID de la deuda: C-103
Monto del abono: 1200
Nota (opcional): Primer pago
Abono aplicado correctamente.
```

### Estados de la deuda

- **PENDIENTE:** aún no se ha aplicado ningún abono.
- **PARCIAL:** el saldo pendiente es menor que el monto original, pero todavía no llega a cero.
- **LIQUIDADA:** el saldo pendiente es cero.

### Reglas

- La deuda debe existir.
- El ID del abono no puede estar repetido.
- El monto debe ser mayor que cero.
- El abono no puede superar el saldo pendiente.
- Una deuda liquidada no admite abonos adicionales.

## 6. Consultar deudas y saldos

Seleccione la opción `4`.

La aplicación muestra cada deuda con:

- ID de la deuda.
- ID del deudor.
- Concepto.
- Saldo pendiente.
- Estado.
- Saldo total pendiente general.

Ejemplo:

```text
--- Deudas registradas ---
C-101 | Deudor: D-001 | Concepto: Equipo de computo | Saldo: $4500.00 | Estado: PENDIENTE
C-102 | Deudor: D-002 | Concepto: Servicio de mantenimiento | Saldo: $1200.00 | Estado: PARCIAL
Saldo total pendiente general: $5700.00
```

## 7. Guardado de la información

Los cambios realizados se guardan automáticamente en el archivo configurado por el sistema.

Por defecto se utiliza:

```text
database/datos_iniciales.csv
```

El formato guarda deudores, deudas y abonos en el mismo archivo. Al volver a iniciar la aplicación, los datos se cargan automáticamente.

## 8. Mensajes de error

Los errores aparecen con el prefijo:

```text
Error de validación:
```

Ejemplos frecuentes:

- **Ya existe un deudor con el ID:** use otro ID.
- **Ya existe una deuda con el ID:** use otro ID.
- **Ya existe un abono con el ID:** use otro ID.
- **No existe el deudor con ID:** registre primero al deudor.
- **No existe la deuda con ID:** revise el ID de la deuda.
- **El abono supera el saldo pendiente actual:** ingrese un monto menor o igual al saldo.
- **La deuda ya se encuentra liquidada:** no se pueden aplicar más abonos.
- **El monto ingresado no es un número válido:** escriba únicamente un número.
- **El monto debe ser mayor que cero:** use un monto positivo.

## 9. Salir del programa

Seleccione la opción `0` en el menú principal.
