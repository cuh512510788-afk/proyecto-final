package mx.com.cuh.cobros;

import mx.com.cuh.cobros.dominio.Deuda;
import mx.com.cuh.cobros.dominio.EstadoDeuda;
import mx.com.cuh.cobros.persistencia.RepositorioCobrosArchivo;
import mx.com.cuh.cobros.servicio.GestorCobrosService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GestorCobrosServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void debeRegistrarDeudaAplicarAbonoParcialYLiquidarPersistiendoEnArchivo() {
        Path archivoPrueba = tempDir.resolve("cobros_test.csv");
        GestorCobrosService servicio = new GestorCobrosService(new RepositorioCobrosArchivo(archivoPrueba));

        servicio.registrarDeudor("D-01", "Ana Perez");
        servicio.registrarDeuda("C-01", "D-01", "Laptop", new BigDecimal("1000.00"));
        servicio.registrarAbono("A-01", "C-01", new BigDecimal("400.00"), "Abono 1");

        Deuda parcial = servicio.buscarDeudaPorId("C-01").orElseThrow();
        assertEquals(new BigDecimal("600.00"), parcial.getSaldoPendiente());
        assertEquals(EstadoDeuda.PARCIAL, parcial.getEstado());

        servicio.registrarAbono("A-02", "C-01", new BigDecimal("600.00"), "Liquidacion");
        assertEquals(EstadoDeuda.LIQUIDADA, parcial.getEstado());

        GestorCobrosService recargado = new GestorCobrosService(new RepositorioCobrosArchivo(archivoPrueba));
        assertEquals(new BigDecimal("0.00"), recargado.calcularSaldoTotalPendiente());
    }

    @Test
    void debeRechazarAbonoMayorAlSaldoPendiente() {
        Path archivoPrueba = tempDir.resolve("cobros_error.csv");
        GestorCobrosService servicio = new GestorCobrosService(new RepositorioCobrosArchivo(archivoPrueba));
        servicio.registrarDeudor("D-01", "Luis Soto");
        servicio.registrarDeuda("C-01", "D-01", "Servicio", new BigDecimal("500.00"));

        assertThrows(IllegalArgumentException.class, () ->
                servicio.registrarAbono("A-01", "C-01", new BigDecimal("700.00"), "Excedente"));
    }

    @Test
    void debeRechazarAbonoDuplicado() {
        Path archivoPrueba = tempDir.resolve("cobros_duplicado.csv");
        GestorCobrosService servicio = new GestorCobrosService(new RepositorioCobrosArchivo(archivoPrueba));
        servicio.registrarDeudor("D-01", "Luis Soto");
        servicio.registrarDeuda("C-01", "D-01", "Servicio", new BigDecimal("500.00"));
        servicio.registrarAbono("A-01", "C-01", new BigDecimal("100.00"), "Primer pago");

        assertThrows(IllegalArgumentException.class, () ->
                servicio.registrarAbono("A-01", "C-01", new BigDecimal("50.00"), "Pago duplicado"));
    }

    @Test
    void debeCargarLosAbonosAsociadosAUnaDeuda() {
        Path archivoPrueba = tempDir.resolve("cobros_cargados.csv");
        GestorCobrosService servicio = new GestorCobrosService(new RepositorioCobrosArchivo(archivoPrueba));
        servicio.registrarDeudor("D-01", "Maria Lopez");
        servicio.registrarDeuda("C-01", "D-01", "Curso", new BigDecimal("300.00"));
        servicio.registrarAbono("A-01", "C-01", new BigDecimal("120.00"), "Primer pago");

        GestorCobrosService recargado = new GestorCobrosService(new RepositorioCobrosArchivo(archivoPrueba));
        Deuda deuda = recargado.buscarDeudaPorId("C-01").orElseThrow();
        assertEquals(new BigDecimal("180.00"), deuda.getSaldoPendiente());
        assertEquals(1, deuda.getAbonos().size());
    }
}
