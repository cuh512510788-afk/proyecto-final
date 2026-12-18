package mx.com.cuh.cobros.dominio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public class Abono {
    private final String id;
    private final String deudaId;
    private final BigDecimal monto;
    private final String nota;
    private final LocalDate fecha;

    public Abono(String id, String deudaId, BigDecimal monto, String nota, LocalDate fecha) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("El identificador del abono es obligatorio.");
        }
        if (deudaId == null || deudaId.isBlank()) {
            throw new IllegalArgumentException("El identificador de la deuda es obligatorio.");
        }
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El monto del abono debe ser mayor que cero.");
        }
        this.id = id.trim();
        this.deudaId = deudaId.trim();
        this.monto = monto.setScale(2, RoundingMode.HALF_UP);
        this.nota = (nota == null || nota.isBlank()) ? "Abono registrado" : nota.trim();
        this.fecha = (fecha == null) ? LocalDate.now() : fecha;
    }

    public String getId() { return id; }
    public String getDeudaId() { return deudaId; }
    public BigDecimal getMonto() { return monto; }
    public String getNota() { return nota; }
    public LocalDate getFecha() { return fecha; }
}
