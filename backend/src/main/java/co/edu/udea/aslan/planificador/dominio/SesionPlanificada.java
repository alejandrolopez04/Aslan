package co.edu.udea.aslan.planificador.dominio;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;
import java.util.UUID;

public class SesionPlanificada {

    private final UUID id;
    private final UUID materiaId;
    private final UUID temaId;
    private LocalDate fecha;
    private LocalTime hora;
    private final int duracionMin;
    private final TipoSesionPlan tipo;
    private EstadoSesionPlan estado;

    public SesionPlanificada(UUID id, UUID materiaId, UUID temaId, LocalDate fecha, LocalTime hora, int duracionMin,
                             TipoSesionPlan tipo, EstadoSesionPlan estado) {
        this.id = Objects.requireNonNull(id);
        this.materiaId = Objects.requireNonNull(materiaId);
        this.temaId = Objects.requireNonNull(temaId);
        this.fecha = Objects.requireNonNull(fecha);
        this.hora = Objects.requireNonNull(hora);
        this.duracionMin = duracionMin;
        this.tipo = Objects.requireNonNull(tipo);
        this.estado = Objects.requireNonNull(estado);
    }

    static SesionPlanificada proponer(UUID materiaId, UUID temaId, LocalDate fecha, LocalTime hora, int duracionMin,
                                      TipoSesionPlan tipo) {
        return new SesionPlanificada(UUID.randomUUID(), materiaId, temaId, fecha, hora, duracionMin, tipo,
                EstadoSesionPlan.PROPUESTA);
    }

    void cambiarEstado(EstadoSesionPlan nuevoEstado) {
        if (nuevoEstado == EstadoSesionPlan.PROPUESTA) {
            throw new EstadoSesionNoPermitidoException();
        }
        estado = nuevoEstado;
    }

    void reprogramar(LocalDate nuevaFecha, LocalTime nuevaHora) {
        fecha = Objects.requireNonNull(nuevaFecha);
        hora = Objects.requireNonNull(nuevaHora);
    }

    boolean seCruzaCon(LocalDate otraFecha, LocalTime otraHora, int otraDuracionMin) {
        int inicio = minutoDelDia(hora);
        int otroInicio = minutoDelDia(otraHora);
        return fecha.equals(otraFecha) && inicio < otroInicio + otraDuracionMin
                && otroInicio < inicio + duracionMin;
    }

    int minutoDeFin() {
        return minutoDelDia(hora) + duracionMin;
    }

    boolean esDelTema(UUID tema) {
        return temaId.equals(tema);
    }

    public boolean estaRealizada() {
        return estado == EstadoSesionPlan.REALIZADA;
    }

    static int minutoDelDia(LocalTime hora) {
        return hora.getHour() * 60 + hora.getMinute();
    }

    public UUID getId() {
        return id;
    }

    public UUID getMateriaId() {
        return materiaId;
    }

    public UUID getTemaId() {
        return temaId;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public LocalTime getHora() {
        return hora;
    }

    public int getDuracionMin() {
        return duracionMin;
    }

    public TipoSesionPlan getTipo() {
        return tipo;
    }

    public EstadoSesionPlan getEstado() {
        return estado;
    }
}
