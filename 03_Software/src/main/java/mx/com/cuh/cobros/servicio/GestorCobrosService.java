package mx.com.cuh.cobros.servicio;

import mx.com.cuh.cobros.dominio.Abono;
import mx.com.cuh.cobros.dominio.Deuda;
import mx.com.cuh.cobros.dominio.Deudor;
import mx.com.cuh.cobros.persistencia.RepositorioCobros;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class GestorCobrosService {
    private final RepositorioCobros repositorio;
    private final List<Deudor> deudores = new ArrayList<>();
    private final List<Deuda> deudas = new ArrayList<>();
    private final List<Abono> abonos = new ArrayList<>();

    public GestorCobrosService(RepositorioCobros repositorio) {
        if (repositorio == null) {
            throw new IllegalArgumentException("El repositorio es obligatorio.");
        }
        this.repositorio = repositorio;
        RepositorioCobros.DatosCargados datos = repositorio.cargarTodo();
        this.deudores.addAll(datos.deudores());
        this.deudas.addAll(datos.deudas());
        this.abonos.addAll(datos.abonos());
    }

    public Deudor registrarDeudor(String id, String nombre) {
        if (buscarDeudorPorId(id).isPresent()) {
            throw new IllegalArgumentException("Ya existe un deudor con el ID: " + id);
        }
        Deudor nuevo = new Deudor(id, nombre);
        deudores.add(nuevo);
        persistir();
        return nuevo;
    }

    public Deuda registrarDeuda(String id, String deudorId, String concepto, BigDecimal montoTotal) {
        buscarDeudorPorId(deudorId)
                .orElseThrow(() -> new IllegalArgumentException("No existe el deudor con ID: " + deudorId));
        if (buscarDeudaPorId(id).isPresent()) {
            throw new IllegalArgumentException("Ya existe una deuda con el ID: " + id);
        }
        Deuda deuda = new Deuda(id, deudorId, concepto, montoTotal);
        deudas.add(deuda);
        persistir();
        return deuda;
    }

    public Abono registrarAbono(String abonoId, String deudaId, BigDecimal monto, String nota) {
        Deuda deuda = buscarDeudaPorId(deudaId)
                .orElseThrow(() -> new IllegalArgumentException("No existe la deuda con ID: " + deudaId));
        if (abonos.stream().anyMatch(a -> a.getId().equals(abonoId == null ? "" : abonoId.trim()))) {
            throw new IllegalArgumentException("Ya existe un abono con el ID: " + abonoId);
        }
        Abono abono = new Abono(abonoId, deudaId, monto, nota, LocalDate.now());
        deuda.aplicarAbono(abono);
        abonos.add(abono);
        persistir();
        return abono;
    }

    public BigDecimal calcularSaldoTotalPendiente() {
        BigDecimal total = BigDecimal.ZERO.setScale(2);
        for (Deuda deuda : deudas) {
            total = total.add(deuda.getSaldoPendiente());
        }
        return total;
    }

    public Optional<Deudor> buscarDeudorPorId(String id) {
        if (id == null) return Optional.empty();
        return deudores.stream().filter(d -> d.getId().equals(id.trim())).findFirst();
    }

    public Optional<Deuda> buscarDeudaPorId(String id) {
        if (id == null) return Optional.empty();
        return deudas.stream().filter(c -> c.getId().equals(id.trim())).findFirst();
    }

    public List<Deudor> listarDeudores() { return Collections.unmodifiableList(deudores); }
    public List<Deuda> listarDeudas() { return Collections.unmodifiableList(deudas); }

    private void persistir() {
        repositorio.guardarTodo(deudores, deudas, abonos);
    }
}
