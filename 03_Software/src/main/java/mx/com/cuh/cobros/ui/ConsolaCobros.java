package mx.com.cuh.cobros.ui;

import mx.com.cuh.cobros.dominio.Deuda;
import mx.com.cuh.cobros.dominio.Deudor;
import mx.com.cuh.cobros.servicio.GestorCobrosService;

import java.math.BigDecimal;
import java.util.Scanner;

public class ConsolaCobros {
    private final GestorCobrosService servicio;
    private final Scanner scanner;

    public ConsolaCobros(GestorCobrosService servicio) {
        this.servicio = servicio;
        this.scanner = new Scanner(System.in);
    }

    public void iniciar() {
        boolean salir = false;
        while (!salir) {
            System.out.println("\n=== GESTOR DE DEUDAS Y ABONOS ===");
            System.out.println("1. Registrar deudor");
            System.out.println("2. Registrar deuda");
            System.out.println("3. Registrar abono");
            System.out.println("4. Consultar deudas y saldos");
            System.out.println("0. Salir");
            System.out.print("Elige una opción: ");

            String opcion = scanner.nextLine().trim();
            try {
                switch (opcion) {
                    case "1" -> altaDeudor();
                    case "2" -> altaDeuda();
                    case "3" -> altaAbono();
                    case "4" -> consultarSaldos();
                    case "0" -> salir = true;
                    default -> System.out.println("Opción inválida. Intenta nuevamente.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error de validación: " + e.getMessage());
            }
        }
    }

    private void altaDeudor() {
        System.out.print("ID del deudor (ej. D-003): ");
        String id = scanner.nextLine();
        System.out.print("Nombre completo: ");
        String nombre = scanner.nextLine();
        Deudor creado = servicio.registrarDeudor(id, nombre);
        System.out.println("Deudor registrado: " + creado.getId() + " - " + creado.getNombre());
    }

    private void altaDeuda() {
        System.out.print("ID de la deuda (ej. C-103): ");
        String id = scanner.nextLine();
        System.out.print("ID del deudor: ");
        String deudorId = scanner.nextLine();
        System.out.print("Concepto: ");
        String concepto = scanner.nextLine();
        BigDecimal monto = leerMonto("Monto total: ");
        Deuda creada = servicio.registrarDeuda(id, deudorId, concepto, monto);
        System.out.println("Deuda registrada con saldo pendiente: $" + creada.getSaldoPendiente());
    }

    private void altaAbono() {
        System.out.print("ID del abono (ej. A-202): ");
        String abonoId = scanner.nextLine();
        System.out.print("ID de la deuda: ");
        String deudaId = scanner.nextLine();
        BigDecimal monto = leerMonto("Monto del abono: ");
        System.out.print("Nota (opcional): ");
        String nota = scanner.nextLine();
        servicio.registrarAbono(abonoId, deudaId, monto, nota);
        System.out.println("Abono aplicado correctamente.");
    }

    private void consultarSaldos() {
        System.out.println("\n--- Deudas registradas ---");
        for (Deuda d : servicio.listarDeudas()) {
            System.out.printf("%s | Deudor: %s | Concepto: %s | Saldo: $%s | Estado: %s%n",
                    d.getId(), d.getDeudorId(), d.getConcepto(), d.getSaldoPendiente(), d.getEstado());
        }
        System.out.println("Saldo total pendiente general: $" + servicio.calcularSaldoTotalPendiente());
    }

    private BigDecimal leerMonto(String mensaje) {
        System.out.print(mensaje);
        String entrada = scanner.nextLine().trim().replace(",", ".");
        try {
            return new BigDecimal(entrada);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El monto ingresado no es un número válido.");
        }
    }
}
