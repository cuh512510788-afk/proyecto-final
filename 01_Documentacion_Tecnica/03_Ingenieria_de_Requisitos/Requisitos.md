# Ingeniería de Requisitos — GestorCobrosCUH

Los requisitos se derivan del comportamiento implementado y descrito en el manual de usuario y se verifican con la suite de `03_Software/src/test/`. La trazabilidad completa requisito → prueba está en `05_Pruebas_y_Calidad/Registro_de_Calidad.xlsx` y el backlog en `Backlog.xlsx` (esta misma carpeta).

## 1. Requisitos funcionales

| ID | Requisito | Prioridad | Componentes |
|---|---|---|---|
| RF-01 | El sistema debe permitir registrar un deudor con ID y nombre | Alta | `Deudor`, `GestorCobrosService.registrarDeudor`, `ConsolaCobros` |
| RF-02 | El sistema debe permitir registrar una deuda asociada a un deudor existente, con concepto y monto | Alta | `Deuda`, `GestorCobrosService.registrarDeuda`, `ConsolaCobros` |
| RF-03 | El sistema debe permitir registrar abonos que reduzcan el saldo pendiente y actualicen el estado de la deuda | Alta | `Abono`, `Deuda.aplicarAbono`, `GestorCobrosService.registrarAbono` |
| RF-04 | El sistema debe permitir consultar las deudas con su saldo y estado, y el saldo total pendiente | Alta | `GestorCobrosService.calcularSaldoTotalPendiente`, `ConsolaCobros.consultarSaldos` |
| RF-05 | El sistema debe guardar los datos en archivo y recargarlos al iniciar | Alta | `RepositorioCobros`, `RepositorioCobrosArchivo` |

### Criterios de aceptación
| ID | Criterio (dado / cuando / entonces) |
|---|---|
| RF-01 | Dado un ID y un nombre válidos, cuando se registra el deudor, entonces queda disponible para consulta y asociación de deudas; si el ID ya existe o un dato está vacío, se rechaza con mensaje claro |
| RF-02 | Dado un deudor existente y un monto mayor que cero, cuando se registra la deuda, entonces nace en estado `PENDIENTE` con saldo igual al monto; si el deudor no existe, el ID se repite, el concepto está vacío o el monto no es positivo, se rechaza |
| RF-03 | Dada una deuda con saldo, cuando se aplica un abono válido, entonces el saldo disminuye y el estado pasa a `PARCIAL` o `LIQUIDADA`; se rechaza el abono duplicado, el que supera el saldo, el de monto no positivo y cualquiera sobre una deuda liquidada |
| RF-04 | Dadas varias deudas, cuando se consulta, entonces se muestran ID, deudor, concepto, saldo y estado, y el saldo total pendiente con dos decimales (`0.00` si no hay deudas) |
| RF-05 | Dados deudores, deudas y abonos registrados, cuando se reinicia la aplicación, entonces se recuperan íntegros con sus saldos y abonos asociados; un archivo inexistente equivale a datos vacíos |

## 2. Requisitos no funcionales medibles

| ID | Requisito | Métrica y umbral | Verificación |
|---|---|---|---|
| RNF-01 | Reproducibilidad: el proyecto compila y pasa sus pruebas con Java 17 y Maven sin pasos manuales | `mvn -B clean verify` termina en `BUILD SUCCESS` en GitHub Actions | Workflow `.github/workflows/ci-cd.yml` en verde |
| RNF-02 | Exactitud monetaria: los montos usan `BigDecimal` con 2 decimales y redondeo `HALF_UP` | 0 usos de `double`/`float` en `src/main`; saldo total sin deudas igual a `0.00` | Búsqueda en el código y pruebas `DominioTest`, `GestorCobrosServiceTest` |
| RNF-03 | Calidad verificable: suite automatizada con cobertura mínima | Cobertura JaCoCo de líneas ≥ 90 % y de ramas ≥ 80 % (el build falla si no se cumple) | Regla `jacoco:check` en `pom.xml` y resumen en el CI |

## 3. Reglas de negocio

| ID | Regla | Dónde se aplica | Pruebas |
|---|---|---|---|
| RN-01 | El ID del deudor no puede estar vacío | `Deudor` | `DominioTest.deudorDebeRechazarIdVacio` |
| RN-02 | El nombre del deudor no puede estar vacío | `Deudor` | `DominioTest.deudorDebeRechazarNombreVacio`, `deudorDebeRechazarCambiarAUnNombreVacio` |
| RN-03 | No se repite el ID de un deudor | `GestorCobrosService.registrarDeudor` | `GestorCobrosServiceTest.debeRechazarDeudorConIdDuplicado` |
| RN-04 | El deudor debe existir para registrar una deuda | `GestorCobrosService.registrarDeuda` | `GestorCobrosServiceTest.debeRechazarDeudaParaDeudorInexistente` |
| RN-05 | No se repite el ID de una deuda | `GestorCobrosService.registrarDeuda` | `GestorCobrosServiceTest.debeRechazarDeudaConIdDuplicado` |
| RN-06 | El concepto de la deuda no puede estar vacío | `Deuda` | `DominioTest.deudaDebeRechazarIdDeudorYConceptoVacios` |
| RN-07 | El monto de la deuda debe ser mayor que cero | `Deuda` | `DominioTest.deudaDebeRechazarMontoCeroONegativo` |
| RN-08 | La deuda debe existir para registrar un abono | `GestorCobrosService.registrarAbono` | `GestorCobrosServiceTest.debeRechazarAbonoParaDeudaInexistente` |
| RN-09 | No se repite el ID de un abono | `GestorCobrosService`, `Deuda.aplicarAbono` | `GestorCobrosServiceTest.debeRechazarAbonoDuplicado` |
| RN-10 | El monto del abono debe ser mayor que cero | `Abono` | `DominioTest.abonoDebeRechazarMontoCeroONegativo` |
| RN-11 | El abono no puede superar el saldo pendiente | `Deuda.aplicarAbono` | `GestorCobrosServiceTest.debeRechazarAbonoMayorAlSaldoPendiente`, `ConsolaCobrosTest.debeMostrarElErrorDeValidacionCuandoElAbonoSuperaElSaldo` |
| RN-12 | Una deuda liquidada no admite abonos adicionales | `Deuda.aplicarAbono` | `GestorCobrosServiceTest.debeRechazarAbonoSobreDeudaYaLiquidada` |
| RN-13 | El estado evoluciona `PENDIENTE` → `PARCIAL` → `LIQUIDADA` | `Deuda.aplicarAbono` | `GestorCobrosServiceTest.debeRegistrarDeudaAplicarAbonoParcialYLiquidar...`, `DominioTest.deudaDebeLiquidarseCuandoElSaldoLlegaACero` |
| RN-14 | Los datos se guardan y recargan desde archivo | `RepositorioCobrosArchivo` | `RepositorioCobrosArchivoTest.debeGuardarYRecargarDeudoresDeudasYAbonos`, `GestorCobrosServiceTest.debeCargarLosAbonosAsociadosAUnaDeuda` |
| RN-15 | Los montos admiten coma o punto decimal | `ConsolaCobros.leerMonto` | `ConsolaCobrosTest.debeAceptarComaComoSeparadorDecimalEnElMonto` |
| RN-16 | Un monto no numérico se rechaza con mensaje claro | `ConsolaCobros.leerMonto` | `ConsolaCobrosTest.debeRechazarUnMontoQueNoEsNumerico` |

## 4. Fuera del alcance
Edición o baja de deudores y deudas, intereses y mora, multimoneda, autenticación, interfaz gráfica y acceso concurrente (véase `Backlog.xlsx` para las propuestas).

> **Nota de elaboración:** requisitos redactados con asistencia de Claude (Anthropic) a partir del código, las pruebas y el manual de usuario; el autor debe revisarlos y validarlos.
