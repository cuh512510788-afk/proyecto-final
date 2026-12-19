# Patrones de Diseño, Acoplamiento, Cohesión y Refactorización

## 1. Patrones aplicados
| Patrón | Dónde | Beneficio |
|---|---|---|
| Inyección de dependencias por constructor | `GestorCobrosService(RepositorioCobros)` | El servicio no conoce el archivo; en las pruebas se inyecta un repositorio sobre un archivo temporal |
| Repositorio | Interfaz `RepositorioCobros` e implementación `RepositorioCobrosArchivo` | Cambiar el medio de almacenamiento (base de datos, por ejemplo) sin tocar reglas de negocio ni interfaz |
| Capa de servicio (fachada de casos de uso) | `GestorCobrosService` | Un único punto de entrada para los casos de uso; la consola no coordina reglas |
| Entidades con invariantes | `Deudor`, `Deuda`, `Abono` | Cada objeto se valida al construirse y `Deuda` protege su lista de abonos (`unmodifiableList`) |

## 2. Acoplamiento y cohesión en tres componentes
El acoplamiento se contó a partir de las dependencias entre clases del proyecto (`import` y uso directo) en `src/main/java`.

| Componente | Acoplamiento eferente (de qué depende) | Acoplamiento aferente (quién lo usa) | Cohesión | Valoración |
|---|---|---|---|---|
| `ConsolaCobros` | 3: `GestorCobrosService`, `Deuda`, `Deudor` | 1: `Main` | Comunicacional: todas las operaciones giran en torno a la interacción por consola (menú, lectura, formato de salida) | Acoplamiento bajo; depende del servicio y no del repositorio |
| `GestorCobrosService` | 4: `RepositorioCobros` (interfaz), `Deudor`, `Deuda`, `Abono` | 2: `ConsolaCobros`, `Main` | Funcional: coordina un único tipo de responsabilidad (casos de uso y reglas entre entidades) | Depende de una abstracción, no de la implementación concreta |
| `RepositorioCobrosArchivo` | 5: `RepositorioCobros`, `Deudor`, `Deuda`, `Abono`, `EstadoDeuda` | 1: `Main` (a través de la interfaz en el servicio) | Funcional: solo serializa y deserializa | Cambia únicamente si cambia el formato del archivo |

Conclusión: el flujo de dependencias es unidireccional (`ui` → `servicio` → `persistencia`/`dominio`), sin ciclos entre paquetes, y la única dependencia hacia un detalle de implementación se resuelve en `Main`.

## 3. Refactorización realizada
- Separación de la lectura de datos y la interfaz (`ConsolaCobros`), las reglas de negocio (`Deuda`, `GestorCobrosService`) y la persistencia (`RepositorioCobrosArchivo`).
- Lectura uniforme de la entrada con `scanner.nextLine()` en todas las opciones del menú, que evita residuos en el búfer de entrada.
- Corrección del saldo total sin deudas: `calcularSaldoTotalPendiente()` parte de `BigDecimal.ZERO.setScale(2)` para devolver siempre `0.00` (antes devolvía `0`). Cubierto por `GestorCobrosServiceTest.saldoTotalSinDeudasDebeSerCeroConDosDecimales`.

## 4. Oportunidades de mejora identificadas
- `Main` queda sin pruebas automatizadas (0 de 6 líneas en la medición de cobertura); es el punto de ensamblaje y se verifica con la ejecución manual del manual de usuario.
- `ConsolaCobros` crea su propio `Scanner(System.in)`; inyectar el flujo de entrada simplificaría las pruebas.
- El archivo guarda todos los datos en cada cambio; es suficiente para el volumen del proyecto, pero una base de datos sería el siguiente paso si crece (el patrón Repositorio ya lo permite).
