package mx.com.cuh.cobros.persistencia;

import mx.com.cuh.cobros.dominio.Abono;
import mx.com.cuh.cobros.dominio.Deuda;
import mx.com.cuh.cobros.dominio.Deudor;
import mx.com.cuh.cobros.dominio.EstadoDeuda;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RepositorioCobrosArchivo implements RepositorioCobros {
    private final Path rutaArchivo;

    public RepositorioCobrosArchivo(Path rutaArchivo) {
        if (rutaArchivo == null) {
            throw new IllegalArgumentException("La ruta del archivo de datos es obligatoria.");
        }
        this.rutaArchivo = rutaArchivo;
    }

    @Override
    public void guardarTodo(List<Deudor> deudores, List<Deuda> deudas, List<Abono> abonos) {
        try {
            if (rutaArchivo.getParent() != null) {
                Files.createDirectories(rutaArchivo.getParent());
            }
            try (BufferedWriter writer = Files.newBufferedWriter(rutaArchivo, StandardCharsets.UTF_8)) {
                writer.write("# TIPO|ID|DEUDOR_ID|NOMBRE_O_CONCEPTO|MONTO|SALDO_O_FECHA|ESTADO");
                writer.newLine();
                for (Deudor d : deudores) {
                    writer.write(String.join("|",
                            "DEUDOR", d.getId(), "", d.getNombre(), "0.00", LocalDate.now().toString(), "ACTIVO"));
                    writer.newLine();
                }
                for (Deuda c : deudas) {
                    writer.write(String.join("|",
                            "DEUDA", c.getId(), c.getDeudorId(), c.getConcepto(),
                            c.getMontoTotal().toPlainString(), c.getSaldoPendiente().toPlainString(), c.getEstado().name()));
                    writer.newLine();
                }
                for (Abono a : abonos) {
                    writer.write(String.join("|",
                            "ABONO", a.getId(), a.getDeudaId(), a.getNota(),
                            a.getMonto().toPlainString(), a.getFecha().toString(), "APLICADO"));
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Error al guardar datos en archivo: " + rutaArchivo, e);
        }
    }

    @Override
    public DatosCargados cargarTodo() {
        List<Deudor> deudores = new ArrayList<>();
        List<Deuda> deudas = new ArrayList<>();
        List<Abono> abonos = new ArrayList<>();

        if (!Files.exists(rutaArchivo)) {
            return new DatosCargados(deudores, deudas, abonos);
        }

        try (BufferedReader reader = Files.newBufferedReader(rutaArchivo, StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty() || linea.startsWith("#")) {
                    continue;
                }
                String[] partes = linea.split("\\|", -1);
                if (partes.length < 7) {
                    continue;
                }
                switch (partes[0]) {
                    case "DEUDOR" -> deudores.add(new Deudor(partes[1], partes[3]));
                    case "DEUDA" -> {
                        Deuda deuda = new Deuda(partes[1], partes[2], partes[3], new BigDecimal(partes[4]));
                        deuda.restaurarEstado(new BigDecimal(partes[5]), EstadoDeuda.valueOf(partes[6]));
                        deudas.add(deuda);
                    }
                    case "ABONO" -> abonos.add(new Abono(
                            partes[1], partes[2], new BigDecimal(partes[4]), partes[3], LocalDate.parse(partes[5])));
                    default -> { }
                }
            }
            for (Abono abono : abonos) {
                deudas.stream()
                        .filter(deuda -> deuda.getId().equals(abono.getDeudaId()))
                        .findFirst()
                        .ifPresent(deuda -> deuda.restaurarAbono(abono));
            }
        } catch (IOException e) {
            throw new IllegalStateException("Error al leer archivo de datos: " + rutaArchivo, e);
        }
        return new DatosCargados(deudores, deudas, abonos);
    }
}
