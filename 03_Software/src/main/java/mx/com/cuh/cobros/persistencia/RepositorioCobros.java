package mx.com.cuh.cobros.persistencia;

import mx.com.cuh.cobros.dominio.Abono;
import mx.com.cuh.cobros.dominio.Deuda;
import mx.com.cuh.cobros.dominio.Deudor;

import java.util.List;

public interface RepositorioCobros {
    void guardarTodo(List<Deudor> deudores, List<Deuda> deudas, List<Abono> abonos);
    DatosCargados cargarTodo();

    record DatosCargados(List<Deudor> deudores, List<Deuda> deudas, List<Abono> abonos) {}
}
