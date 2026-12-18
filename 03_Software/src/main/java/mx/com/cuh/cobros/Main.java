package mx.com.cuh.cobros;

import mx.com.cuh.cobros.persistencia.RepositorioCobros;
import mx.com.cuh.cobros.persistencia.RepositorioCobrosArchivo;
import mx.com.cuh.cobros.servicio.GestorCobrosService;
import mx.com.cuh.cobros.ui.ConsolaCobros;

import java.nio.file.Path;

public class Main {
    public static void main(String[] args) {
        Path archivoDatos = Path.of(System.getProperty("cobros.data", "database/datos_iniciales.csv"));
        RepositorioCobros repositorio = new RepositorioCobrosArchivo(archivoDatos);
        GestorCobrosService servicio = new GestorCobrosService(repositorio);
        new ConsolaCobros(servicio).iniciar();
    }
}
