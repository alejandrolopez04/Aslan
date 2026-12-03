package co.edu.udea.aslan.usuarios.dominio;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class Estudiante {

    private final UUID id;
    private String nombre;
    private final Instant fechaRegistro;

    public Estudiante(UUID id, String nombre, Instant fechaRegistro) {
        this.id = Objects.requireNonNull(id);
        this.nombre = Objects.requireNonNull(nombre);
        this.fechaRegistro = Objects.requireNonNull(fechaRegistro);
    }

    public static Estudiante registrar(String nombre, Instant ahora) {
        return new Estudiante(UUID.randomUUID(), validarNombre(nombre), ahora);
    }

    public void cambiarNombre(String nuevoNombre) {
        nombre = validarNombre(nuevoNombre);
    }

    private static String validarNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        return nombre.trim();
    }

    public UUID getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public Instant getFechaRegistro() {
        return fechaRegistro;
    }
}
