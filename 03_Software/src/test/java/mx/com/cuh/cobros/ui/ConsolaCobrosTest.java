package mx.com.cuh.cobros.ui;

import mx.com.cuh.cobros.persistencia.RepositorioCobrosArchivo;
import mx.com.cuh.cobros.servicio.GestorCobrosService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConsolaCobrosTest {

    @TempDir
    Path tempDir;

    private GestorCobrosService nuevoServicio() {
        return new GestorCobrosService(new RepositorioCobrosArchivo(tempDir.resolve("consola.csv")));
    }

    /** Ejecuta la consola con las lineas indicadas como entrada estandar y devuelve todo lo que imprime. */
    private String ejecutar(GestorCobrosService servicio, String... lineas) {
        InputStream entradaOriginal = System.in;
        PrintStream salidaOriginal = System.out;
        ByteArrayOutputStream capturada = new ByteArrayOutputStream();
        try {
            System.setIn(new ByteArrayInputStream((String.join("\n", lineas) + "\n").getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(capturada, true, StandardCharsets.UTF_8));
            new ConsolaCobros(servicio).iniciar();
        } finally {
            System.setIn(entradaOriginal);
            System.setOut(salidaOriginal);
        }
        return capturada.toString(StandardCharsets.UTF_8);
    }

    @Test
    void debeAceptarComaComoSeparadorDecimalEnElMonto() {
        GestorCobrosService servicio = nuevoServicio();

        String salida = ejecutar(servicio,
                "1", "D-01", "Ana Perez",
                "2", "C-01", "D-01", "Curso", "100,50",
                "0");

        assertTrue(salida.contains("Deuda registrada con saldo pendiente: $100.50"));
        assertEquals(new BigDecimal("100.50"), servicio.calcularSaldoTotalPendiente());
    }

    @Test
    void debeRechazarUnMontoQueNoEsNumerico() {
        GestorCobrosService servicio = nuevoServicio();

        String salida = ejecutar(servicio,
                "1", "D-01", "Ana Perez",
                "2", "C-01", "D-01", "Curso", "abc",
                "0");

        assertTrue(salida.contains("Error de validaci"));
        assertTrue(salida.contains("no es un n"));
        assertTrue(servicio.listarDeudas().isEmpty());
    }

    @Test
    void debeInformarCuandoLaOpcionDelMenuEsInvalida() {
        String salida = ejecutar(nuevoServicio(), "9", "0");

        assertTrue(salida.contains("Opci"));
        assertTrue(salida.contains("inv"));
    }

    @Test
    void debeRegistrarUnAbonoYMostrarElSaldoTotalPendiente() {
        GestorCobrosService servicio = nuevoServicio();

        String salida = ejecutar(servicio,
                "1", "D-01", "Ana Perez",
                "2", "C-01", "D-01", "Laptop", "1000",
                "3", "A-01", "C-01", "400", "Primer pago",
                "4",
                "0");

        assertTrue(salida.contains("Abono aplicado correctamente."));
        assertTrue(salida.contains("Estado: PARCIAL"));
        assertTrue(salida.contains("Saldo total pendiente general: $600.00"));
    }

    @Test
    void debeMostrarElErrorDeValidacionCuandoElAbonoSuperaElSaldo() {
        GestorCobrosService servicio = nuevoServicio();

        String salida = ejecutar(servicio,
                "1", "D-01", "Ana Perez",
                "2", "C-01", "D-01", "Servicio", "500",
                "3", "A-01", "C-01", "700", "Excedente",
                "0");

        assertTrue(salida.contains("El abono supera el saldo pendiente actual."));
        assertEquals(new BigDecimal("500.00"), servicio.calcularSaldoTotalPendiente());
    }
}
