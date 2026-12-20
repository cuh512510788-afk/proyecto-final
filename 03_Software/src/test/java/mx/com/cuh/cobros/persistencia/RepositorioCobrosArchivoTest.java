package mx.com.cuh.cobros.persistencia;

import mx.com.cuh.cobros.dominio.Abono;
import mx.com.cuh.cobros.dominio.Deuda;
import mx.com.cuh.cobros.dominio.Deudor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RepositorioCobrosArchivoTest {

    @TempDir
    Path tempDir;

    @Test
    void debeDevolverListasVaciasSiElArchivoNoExiste() {
        RepositorioCobros repositorio = new RepositorioCobrosArchivo(tempDir.resolve("no_existe.csv"));

        RepositorioCobros.DatosCargados datos = repositorio.cargarTodo();

        assertTrue(datos.deudores().isEmpty());
        assertTrue(datos.deudas().isEmpty());
        assertTrue(datos.abonos().isEmpty());
    }

    @Test
    void debeRechazarUnaRutaNula() {
        assertThrows(IllegalArgumentException.class, () -> new RepositorioCobrosArchivo(null));
    }

    @Test
    void debeGuardarYRecargarDeudoresDeudasYAbonos() {
        Path archivo = tempDir.resolve("subcarpeta").resolve("datos.csv");
        RepositorioCobros repositorio = new RepositorioCobrosArchivo(archivo);

        Deudor deudor = new Deudor("D-01", "Ana Perez");
        Deuda deuda = new Deuda("C-01", "D-01", "Laptop", new BigDecimal("1000.00"));
        Abono abono = new Abono("A-01", "C-01", new BigDecimal("250.00"), "Primer pago", LocalDate.of(2026, 12, 18));
        deuda.aplicarAbono(abono);
        repositorio.guardarTodo(List.of(deudor), List.of(deuda), List.of(abono));

        RepositorioCobros.DatosCargados datos = new RepositorioCobrosArchivo(archivo).cargarTodo();

        assertEquals(1, datos.deudores().size());
        assertEquals("Ana Perez", datos.deudores().get(0).getNombre());
        Deuda cargada = datos.deudas().get(0);
        assertEquals(new BigDecimal("750.00"), cargada.getSaldoPendiente());
        assertEquals(deuda.getEstado(), cargada.getEstado());
        assertEquals(1, cargada.getAbonos().size());
        assertEquals(LocalDate.of(2026, 12, 18), cargada.getAbonos().get(0).getFecha());
    }

    @Test
    void debeIgnorarComentariosLineasVaciasYRegistrosIncompletos() throws IOException {
        Path archivo = tempDir.resolve("mixto.csv");
        Files.write(archivo, List.of(
                "# TIPO|ID|DEUDOR_ID|NOMBRE_O_CONCEPTO|MONTO|SALDO_O_FECHA|ESTADO",
                "",
                "DEUDOR|X",
                "DEUDOR|D-01||Ana Perez|0.00|2026-12-18|ACTIVO",
                "OTRO|Z-01||Ignorado|0.00|2026-12-18|ACTIVO"), StandardCharsets.UTF_8);

        RepositorioCobros.DatosCargados datos = new RepositorioCobrosArchivo(archivo).cargarTodo();

        assertEquals(1, datos.deudores().size());
        assertEquals("D-01", datos.deudores().get(0).getId());
        assertTrue(datos.deudas().isEmpty());
    }

    @Test
    void debeEscribirUnaCabeceraYUnaLineaPorRegistro() throws IOException {
        Path archivo = tempDir.resolve("formato.csv");
        RepositorioCobros repositorio = new RepositorioCobrosArchivo(archivo);
        Deuda deuda = new Deuda("C-01", "D-01", "Curso", new BigDecimal("300"));

        repositorio.guardarTodo(List.of(new Deudor("D-01", "Ana Perez")), List.of(deuda), List.of());

        List<String> lineas = Files.readAllLines(archivo, StandardCharsets.UTF_8);
        assertEquals(3, lineas.size());
        assertTrue(lineas.get(0).startsWith("# TIPO|"));
        assertTrue(lineas.get(2).startsWith("DEUDA|C-01|D-01|Curso|300.00|300.00|PENDIENTE"));
    }
}
