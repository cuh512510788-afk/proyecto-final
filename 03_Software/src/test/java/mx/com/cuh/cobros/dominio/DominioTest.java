package mx.com.cuh.cobros.dominio;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DominioTest {

    // ---------------------------------------------------------------- Deudor

    @Test
    void deudorDebeRechazarIdVacio() {
        assertThrows(IllegalArgumentException.class, () -> new Deudor("  ", "Ana Perez"));
        assertThrows(IllegalArgumentException.class, () -> new Deudor(null, "Ana Perez"));
    }

    @Test
    void deudorDebeRechazarNombreVacio() {
        assertThrows(IllegalArgumentException.class, () -> new Deudor("D-01", ""));
        assertThrows(IllegalArgumentException.class, () -> new Deudor("D-01", null));
    }

    @Test
    void deudorDebeRecortarEspaciosYCompararPorId() {
        Deudor deudor = new Deudor("  D-01 ", " Ana Perez ");

        assertEquals("D-01", deudor.getId());
        assertEquals("Ana Perez", deudor.getNombre());
        assertEquals(new Deudor("D-01", "Otro nombre"), deudor);
    }

    @Test
    void deudorDebeRechazarCambiarAUnNombreVacio() {
        Deudor deudor = new Deudor("D-01", "Ana Perez");

        assertThrows(IllegalArgumentException.class, () -> deudor.setNombre(" "));
        assertEquals("Ana Perez", deudor.getNombre());
    }

    // ----------------------------------------------------------------- Deuda

    @Test
    void deudaDebeRechazarMontoCeroONegativo() {
        assertThrows(IllegalArgumentException.class, () -> new Deuda("C-01", "D-01", "Servicio", BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () -> new Deuda("C-01", "D-01", "Servicio", new BigDecimal("-5")));
        assertThrows(IllegalArgumentException.class, () -> new Deuda("C-01", "D-01", "Servicio", null));
    }

    @Test
    void deudaDebeRechazarIdDeudorYConceptoVacios() {
        assertThrows(IllegalArgumentException.class, () -> new Deuda(" ", "D-01", "Servicio", BigDecimal.TEN));
        assertThrows(IllegalArgumentException.class, () -> new Deuda("C-01", "", "Servicio", BigDecimal.TEN));
        assertThrows(IllegalArgumentException.class, () -> new Deuda("C-01", "D-01", "  ", BigDecimal.TEN));
    }

    @Test
    void deudaNuevaDebeIniciarPendienteConMontoRedondeadoADosDecimales() {
        Deuda deuda = new Deuda("C-01", "D-01", "Servicio", new BigDecimal("10.005"));

        assertEquals(new BigDecimal("10.01"), deuda.getMontoTotal());
        assertEquals(new BigDecimal("10.01"), deuda.getSaldoPendiente());
        assertEquals(EstadoDeuda.PENDIENTE, deuda.getEstado());
    }

    @Test
    void deudaDebeLiquidarseCuandoElSaldoLlegaACero() {
        Deuda deuda = new Deuda("C-01", "D-01", "Servicio", new BigDecimal("100"));
        deuda.aplicarAbono(new Abono("A-01", "C-01", new BigDecimal("40"), "Parcial", LocalDate.of(2026, 12, 18)));
        assertEquals(EstadoDeuda.PARCIAL, deuda.getEstado());

        deuda.aplicarAbono(new Abono("A-02", "C-01", new BigDecimal("60"), "Final", LocalDate.of(2026, 12, 18)));

        assertEquals(new BigDecimal("0.00"), deuda.getSaldoPendiente());
        assertEquals(EstadoDeuda.LIQUIDADA, deuda.getEstado());
        assertEquals(2, deuda.getAbonos().size());
    }

    @Test
    void deudaDebeRechazarAbonoDeOtraDeuda() {
        Deuda deuda = new Deuda("C-01", "D-01", "Servicio", new BigDecimal("100"));
        Abono ajeno = new Abono("A-01", "C-99", new BigDecimal("10"), "Otra deuda", null);

        assertThrows(IllegalArgumentException.class, () -> deuda.aplicarAbono(ajeno));
        assertEquals(new BigDecimal("100.00"), deuda.getSaldoPendiente());
    }

    @Test
    void deudaDebeRechazarAbonoNulo() {
        Deuda deuda = new Deuda("C-01", "D-01", "Servicio", new BigDecimal("100"));

        assertThrows(IllegalArgumentException.class, () -> deuda.aplicarAbono(null));
    }

    @Test
    void deudaDebeRechazarRestaurarUnSaldoFueraDeRango() {
        Deuda deuda = new Deuda("C-01", "D-01", "Servicio", new BigDecimal("100"));

        assertThrows(IllegalArgumentException.class, () ->
                deuda.restaurarEstado(new BigDecimal("150"), EstadoDeuda.PARCIAL));
        assertThrows(IllegalArgumentException.class, () ->
                deuda.restaurarEstado(new BigDecimal("-1"), EstadoDeuda.PARCIAL));
        assertThrows(IllegalArgumentException.class, () -> deuda.restaurarEstado(new BigDecimal("50"), null));
    }

    @Test
    void deudaNoDebeAceptarModificarLaListaDeAbonosDesdeAfuera() {
        Deuda deuda = new Deuda("C-01", "D-01", "Servicio", new BigDecimal("100"));
        Abono abono = new Abono("A-01", "C-01", new BigDecimal("10"), "x", null);

        assertThrows(UnsupportedOperationException.class, () -> deuda.getAbonos().add(abono));
    }

    // ----------------------------------------------------------------- Abono

    @Test
    void abonoDebeRechazarMontoCeroONegativo() {
        assertThrows(IllegalArgumentException.class, () -> new Abono("A-01", "C-01", BigDecimal.ZERO, "x", null));
        assertThrows(IllegalArgumentException.class, () -> new Abono("A-01", "C-01", new BigDecimal("-1"), "x", null));
        assertThrows(IllegalArgumentException.class, () -> new Abono("A-01", "C-01", null, "x", null));
    }

    @Test
    void abonoDebeRechazarIdsVacios() {
        assertThrows(IllegalArgumentException.class, () -> new Abono("", "C-01", BigDecimal.ONE, "x", null));
        assertThrows(IllegalArgumentException.class, () -> new Abono("A-01", " ", BigDecimal.ONE, "x", null));
    }

    @Test
    void abonoDebeUsarNotaYFechaPorDefecto() {
        Abono abono = new Abono("A-01", "C-01", new BigDecimal("5.555"), "   ", null);

        assertEquals("Abono registrado", abono.getNota());
        assertNotNull(abono.getFecha());
        assertEquals(new BigDecimal("5.56"), abono.getMonto());
        assertFalse(abono.getId().isBlank());
        assertTrue(abono.getDeudaId().equals("C-01"));
    }
}
