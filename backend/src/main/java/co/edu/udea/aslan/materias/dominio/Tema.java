package co.edu.udea.aslan.materias.dominio;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class Tema {

    static final int DIAS_DE_RIESGO = 7;

    private final UUID id;
    private String nombre;
    private EstadoTema estado;
    private Prioridad prioridad;
    private LocalDate fechaLimite;
    private String notas;

    public Tema(UUID id, String nombre, EstadoTema estado, Prioridad prioridad, LocalDate fechaLimite, String notas) {
        this.id = Objects.requireNonNull(id);
        this.nombre = NombreObligatorio.validar(nombre, "Ingresa un nombre para el tema.");
        this.estado = Objects.requireNonNullElse(estado, EstadoTema.PENDIENTE);
        this.prioridad = Objects.requireNonNullElse(prioridad, Prioridad.MEDIA);
        this.fechaLimite = fechaLimite;
        this.notas = Objects.requireNonNullElse(notas, "");
    }

    public static Tema nuevo(String nombre, EstadoTema estado, Prioridad prioridad, LocalDate fechaLimite,
                             String notas) {
        return new Tema(UUID.randomUUID(), nombre, estado, prioridad, fechaLimite, notas);
    }

    public void actualizar(String nombre, EstadoTema estado, Prioridad prioridad, LocalDate fechaLimite,
                           String notas) {
        this.nombre = NombreObligatorio.validar(nombre, "Ingresa un nombre para el tema.");
        this.estado = Objects.requireNonNullElse(estado, this.estado);
        this.prioridad = Objects.requireNonNullElse(prioridad, this.prioridad);
        this.fechaLimite = fechaLimite;
        this.notas = Objects.requireNonNullElse(notas, "");
    }

    public void cambiarEstado(EstadoTema nuevoEstado) {
        estado = Objects.requireNonNull(nuevoEstado);
    }

    public boolean estaVencido(LocalDate hoy) {
        return fechaLimite != null && hoy.isAfter(fechaLimite) && !estaCompletado();
    }

    public boolean estaEnRiesgo(LocalDate hoy) {
        return fechaLimite != null && !estaCompletado() && !hoy.isAfter(fechaLimite)
                && ChronoUnit.DAYS.between(hoy, fechaLimite) <= DIAS_DE_RIESGO;
    }

    public boolean estaCompletado() {
        return estado == EstadoTema.COMPLETADO;
    }

    public UUID getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public EstadoTema getEstado() {
        return estado;
    }

    public Prioridad getPrioridad() {
        return prioridad;
    }

    public Optional<LocalDate> getFechaLimite() {
        return Optional.ofNullable(fechaLimite);
    }

    public String getNotas() {
        return notas;
    }
}
