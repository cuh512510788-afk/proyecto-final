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
import static org.junit.jupiter.api.Assertions.assertTrue;

class GestorCobrosServiceTest {

    @TempDir
    Path tempDir;

    private GestorCobrosService nuevoServicio(String archivo) {
        return new GestorCobrosService(new RepositorioCobrosArchivo(tempDir.resolve(archivo)));
    }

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

    @Test
    void debeRechazarDeudorConIdDuplicado() {
        GestorCobrosService servicio = nuevoServicio("deudor_duplicado.csv");
        servicio.registrarDeudor("D-01", "Ana Perez");

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () ->
                servicio.registrarDeudor("D-01", "Otra Persona"));
        assertTrue(error.getMessage().contains("D-01"));
        assertEquals(1, servicio.listarDeudores().size());
    }

    @Test
    void debeRechazarDeudaParaDeudorInexistente() {
        GestorCobrosService servicio = nuevoServicio("deudor_inexistente.csv");

        assertThrows(IllegalArgumentException.class, () ->
                servicio.registrarDeuda("C-01", "D-99", "Servicio", new BigDecimal("100.00")));
        assertTrue(servicio.listarDeudas().isEmpty());
    }

    @Test
    void debeRechazarDeudaConIdDuplicado() {
        GestorCobrosService servicio = nuevoServicio("deuda_duplicada.csv");
        servicio.registrarDeudor("D-01", "Ana Perez");
        servicio.registrarDeuda("C-01", "D-01", "Laptop", new BigDecimal("1000.00"));

        assertThrows(IllegalArgumentException.class, () ->
                servicio.registrarDeuda("C-01", "D-01", "Otra cosa", new BigDecimal("50.00")));
        assertEquals(1, servicio.listarDeudas().size());
    }

    @Test
    void debeRechazarAbonoParaDeudaInexistente() {
        GestorCobrosService servicio = nuevoServicio("abono_sin_deuda.csv");

        assertThrows(IllegalArgumentException.class, () ->
                servicio.registrarAbono("A-01", "C-99", new BigDecimal("10.00"), "Sin deuda"));
    }

    @Test
    void debeRechazarAbonoSobreDeudaYaLiquidada() {
        GestorCobrosService servicio = nuevoServicio("deuda_liquidada.csv");
        servicio.registrarDeudor("D-01", "Ana Perez");
        servicio.registrarDeuda("C-01", "D-01", "Servicio", new BigDecimal("200.00"));
        servicio.registrarAbono("A-01", "C-01", new BigDecimal("200.00"), "Liquidacion");

        assertThrows(IllegalStateException.class, () ->
                servicio.registrarAbono("A-02", "C-01", new BigDecimal("1.00"), "Extra"));
    }

    @Test
    void saldoTotalSinDeudasDebeSerCeroConDosDecimales() {
        GestorCobrosService servicio = nuevoServicio("sin_deudas.csv");

        assertEquals(new BigDecimal("0.00"), servicio.calcularSaldoTotalPendiente());
    }

    @Test
    void debeSumarElSaldoPendienteDeVariasDeudas() {
        GestorCobrosService servicio = nuevoServicio("varias_deudas.csv");
        servicio.registrarDeudor("D-01", "Ana Perez");
        servicio.registrarDeudor("D-02", "Luis Soto");
        servicio.registrarDeuda("C-01", "D-01", "Laptop", new BigDecimal("1000.00"));
        servicio.registrarDeuda("C-02", "D-02", "Curso", new BigDecimal("250.50"));
        servicio.registrarAbono("A-01", "C-01", new BigDecimal("400.00"), "Abono");

        assertEquals(new BigDecimal("850.50"), servicio.calcularSaldoTotalPendiente());
    }

    @Test
    void debeRechazarUnRepositorioNulo() {
        assertThrows(IllegalArgumentException.class, () -> new GestorCobrosService(null));
    }
}
