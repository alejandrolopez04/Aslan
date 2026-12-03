package co.edu.udea.aslan.planificador.dominio;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class Repaso {

    private final UUID id;
    private final UUID estudianteId;
    private final UUID materiaId;
    private final UUID temaId;
    private final LocalDate fechaProgramada;
    private final IntervaloRepaso intervalo;
    private final EstadoRepaso estado;
    private final Integer calificacion;
    private final LocalDate fechaRealizacion;

    public Repaso(UUID id, UUID estudianteId, UUID materiaId, UUID temaId, LocalDate fechaProgramada,
                  IntervaloRepaso intervalo, EstadoRepaso estado, Integer calificacion, LocalDate fechaRealizacion) {
        this.id = Objects.requireNonNull(id);
        this.estudianteId = Objects.requireNonNull(estudianteId);
        this.materiaId = Objects.requireNonNull(materiaId);
        this.temaId = Objects.requireNonNull(temaId);
        this.fechaProgramada = Objects.requireNonNull(fechaProgramada);
        this.intervalo = Objects.requireNonNull(intervalo);
        this.estado = Objects.requireNonNull(estado);
        this.calificacion = calificacion;
        this.fechaRealizacion = fechaRealizacion;
    }

    public static Repaso programarPrimero(UUID estudianteId, UUID materiaId, UUID temaId, LocalDate hoy,
                                          IAlgoritmoRepaso algoritmo) {
        return programar(estudianteId, materiaId, temaId, hoy, algoritmo.inicial());
    }

    public boolean estaPendiente() {
        return estado != EstadoRepaso.COMPLETADO;
    }

    public boolean perteneceA(UUID estudiante) {
        return estudianteId.equals(estudiante);
    }

    private static Repaso programar(UUID estudianteId, UUID materiaId, UUID temaId, LocalDate hoy,
                                    IntervaloRepaso intervalo) {
        return new Repaso(UUID.randomUUID(), estudianteId, materiaId, temaId, hoy.plusDays(intervalo.dias()),
                intervalo, EstadoRepaso.PROGRAMADO, null, null);
    }

    public UUID getId() {
        return id;
    }

    public UUID getEstudianteId() {
        return estudianteId;
    }

    public UUID getMateriaId() {
        return materiaId;
    }

    public UUID getTemaId() {
        return temaId;
    }

    public LocalDate getFechaProgramada() {
        return fechaProgramada;
    }

    public IntervaloRepaso getIntervalo() {
        return intervalo;
    }

    public EstadoRepaso getEstado() {
        return estado;
    }

    public Optional<Integer> getCalificacion() {
        return Optional.ofNullable(calificacion);
    }

    public Optional<LocalDate> getFechaRealizacion() {
        return Optional.ofNullable(fechaRealizacion);
    }
}
