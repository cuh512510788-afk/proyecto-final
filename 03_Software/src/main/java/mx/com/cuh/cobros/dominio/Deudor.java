package mx.com.cuh.cobros.dominio;

import java.util.Objects;

public class Deudor {
    private final String id;
    private String nombre;

    public Deudor(String id, String nombre) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("El identificador del deudor es obligatorio.");
        }
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del deudor es obligatorio.");
        }
        this.id = id.trim();
        this.nombre = nombre.trim();
    }

    public String getId() { return id; }
    public String getNombre() { return nombre; }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del deudor no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Deudor deudor)) return false;
        return id.equals(deudor.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }
}
