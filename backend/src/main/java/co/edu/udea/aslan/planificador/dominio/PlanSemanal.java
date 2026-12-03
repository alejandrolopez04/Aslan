package co.edu.udea.aslan.planificador.dominio;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class PlanSemanal {

    static final int DIAS_POR_SEMANA = 7;

    private final UUID id;
    private final UUID estudianteId;
    private final LocalDate inicioSemana;
    private final Instant generadoEn;
    private final List<SesionPlanificada> sesiones;

    public PlanSemanal(UUID id, UUID estudianteId, LocalDate inicioSemana, Instant generadoEn,
                       List<SesionPlanificada> sesiones) {
        this.id = Objects.requireNonNull(id);
        this.estudianteId = Objects.requireNonNull(estudianteId);
        this.inicioSemana = Objects.requireNonNull(inicioSemana);
        this.generadoEn = Objects.requireNonNull(generadoEn);
        this.sesiones = new ArrayList<>(sesiones);
    }

    public static LocalDate inicioDeSemana(LocalDate dia) {
        return dia.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    public static boolean esDiaDeGeneracionAutomatica(LocalDate dia) {
        return dia.getDayOfWeek() == DayOfWeek.MONDAY;
    }

    public PlanSemanal reemplazando(PlanSemanal anterior) {
        return new PlanSemanal(anterior.id, estudianteId, inicioSemana, generadoEn, sesiones);
    }

    public void cambiarEstadoSesion(UUID sesionId, EstadoSesionPlan estado) {
        sesion(sesionId).cambiarEstado(estado);
    }

    public void reprogramarSesion(UUID sesionId, LocalDate fecha, LocalTime hora) {
        SesionPlanificada sesion = sesion(sesionId);
        if (fecha.isBefore(inicioSemana) || fecha.isAfter(finDeSemana())) {
            throw new FechaFueraDeSemanaException();
        }
        sesiones.stream()
                .filter(otra -> otra != sesion && otra.seCruzaCon(fecha, hora, sesion.getDuracionMin()))
                .findFirst()
                .ifPresent(otra -> {
                    throw new ConflictoHorarioException(otra);
                });
        sesion.reprogramar(fecha, hora);
    }

    public void eliminarSesion(UUID sesionId) {
        sesiones.remove(sesion(sesionId));
    }

    public void vaciar() {
        sesiones.clear();
    }

    public boolean quitarSesionesDelTema(UUID temaId) {
        return sesiones.removeIf(sesion -> sesion.esDelTema(temaId) && !sesion.estaRealizada());
    }

    public boolean registrarEstudioRealizado(UUID temaId, LocalDate dia) {
        Optional<SesionPlanificada> sesion = sesiones.stream()
                .filter(candidata -> candidata.esDelTema(temaId) && candidata.getFecha().equals(dia)
                        && !candidata.estaRealizada())
                .findFirst();
        sesion.ifPresent(encontrada -> encontrada.cambiarEstado(EstadoSesionPlan.REALIZADA));
        return sesion.isPresent();
    }

    public boolean estaVacio() {
        return sesiones.isEmpty();
    }

    public long contarRealizadas() {
        return sesiones.stream().filter(SesionPlanificada::estaRealizada).count();
    }

    LocalDate finDeSemana() {
        return inicioSemana.plusDays(DIAS_POR_SEMANA - 1L);
    }

    private SesionPlanificada sesion(UUID sesionId) {
        return sesiones.stream().filter(sesion -> sesion.getId().equals(sesionId)).findFirst()
                .orElseThrow(SesionPlanNoEncontradaException::new);
    }

    public UUID getId() {
        return id;
    }

    public UUID getEstudianteId() {
        return estudianteId;
    }

    public LocalDate getInicioSemana() {
        return inicioSemana;
    }

    public Instant getGeneradoEn() {
        return generadoEn;
    }

    public List<SesionPlanificada> getSesiones() {
        return List.copyOf(sesiones);
    }
}
