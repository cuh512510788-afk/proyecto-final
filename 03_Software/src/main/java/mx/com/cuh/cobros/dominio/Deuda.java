package mx.com.cuh.cobros.dominio;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Deuda {
    private final String id;
    private final String deudorId;
    private final String concepto;
    private final BigDecimal montoTotal;
    private BigDecimal saldoPendiente;
    private EstadoDeuda estado;
    private final List<Abono> abonos = new ArrayList<>();

    public Deuda(String id, String deudorId, String concepto, BigDecimal montoTotal) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("El identificador de la deuda es obligatorio.");
        }
        if (deudorId == null || deudorId.isBlank()) {
            throw new IllegalArgumentException("El deudor asignado es obligatorio.");
        }
        if (concepto == null || concepto.isBlank()) {
            throw new IllegalArgumentException("El concepto de la deuda es obligatorio.");
        }
        if (montoTotal == null || montoTotal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El monto total de la deuda debe ser mayor que cero.");
        }
        this.id = id.trim();
        this.deudorId = deudorId.trim();
        this.concepto = concepto.trim();
        this.montoTotal = montoTotal;
        this.saldoPendiente = montoTotal;
        this.estado = EstadoDeuda.PENDIENTE;
    }

    public void restaurarEstado(BigDecimal saldoPendiente, EstadoDeuda estado) {
        if (saldoPendiente == null || saldoPendiente.compareTo(BigDecimal.ZERO) < 0
                || saldoPendiente.compareTo(montoTotal) > 0) {
            throw new IllegalArgumentException("Saldo pendiente fuera de rango válido.");
        }
        this.saldoPendiente = saldoPendiente;
        this.estado = estado;
    }

    public void aplicarAbono(Abono abono) {
        if (abono == null) {
            throw new IllegalArgumentException("El abono no puede ser nulo.");
        }
        if (saldoPendiente.compareTo(BigDecimal.ZERO) <= 0 || estado == EstadoDeuda.LIQUIDADA) {
            throw new IllegalStateException("La deuda ya se encuentra liquidada.");
        }
        if (abono.getMonto().compareTo(saldoPendiente) > 0) {
            throw new IllegalArgumentException("El abono supera el saldo pendiente actual.");
        }
        abonos.add(abono);
        this.saldoPendiente = this.saldoPendiente.subtract(abono.getMonto());
        if (this.saldoPendiente.compareTo(BigDecimal.ZERO) == 0) {
            this.estado = EstadoDeuda.LIQUIDADA;
        } else {
            this.estado = EstadoDeuda.PARCIAL;
        }
    }

    public String getId() { return id; }
    public String getDeudorId() { return deudorId; }
    public String getConcepto() { return concepto; }
    public BigDecimal getMontoTotal() { return montoTotal; }
    public BigDecimal getSaldoPendiente() { return saldoPendiente; }
    public EstadoDeuda getEstado() { return estado; }
    public List<Abono> getAbonos() { return Collections.unmodifiableList(abonos); }
}
