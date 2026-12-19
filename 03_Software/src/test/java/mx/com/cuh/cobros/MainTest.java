package mx.com.cuh.cobros;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

class MainTest {

    @TempDir
    Path tempDir;

    @Test
    void debeIniciarConElArchivoIndicadoPorLaPropiedadYSalirConLaOpcionCero() {
        Path archivo = tempDir.resolve("main.csv");
        String propiedadOriginal = System.getProperty("cobros.data");
        InputStream entradaOriginal = System.in;
        PrintStream salidaOriginal = System.out;
        ByteArrayOutputStream capturada = new ByteArrayOutputStream();
        try {
            System.setProperty("cobros.data", archivo.toString());
            System.setIn(new ByteArrayInputStream("1\nD-01\nAna Perez\n0\n".getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(capturada, true, StandardCharsets.UTF_8));
            Main.main(new String[0]);
        } finally {
            System.setIn(entradaOriginal);
            System.setOut(salidaOriginal);
            if (propiedadOriginal == null) {
                System.clearProperty("cobros.data");
            } else {
                System.setProperty("cobros.data", propiedadOriginal);
            }
        }

        assertTrue(capturada.toString(StandardCharsets.UTF_8).contains("GESTOR DE DEUDAS Y ABONOS"));
        assertTrue(Files.exists(archivo));
    }
}
