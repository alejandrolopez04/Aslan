package co.edu.udea.aslan.planificador.api;

import co.edu.udea.aslan.planificador.aplicacion.NombresCatalogo;
import co.edu.udea.aslan.planificador.dominio.EstadoSesionPlan;
import co.edu.udea.aslan.planificador.dominio.SesionPlanificada;
import co.edu.udea.aslan.planificador.dominio.TipoSesionPlan;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public record RespuestaSesionPlanDto(UUID id, UUID materiaId, String materia, UUID temaId, String tema,
                                     LocalDate fecha, String hora, int duracionMin, TipoSesionPlan tipo,
                                     EstadoSesionPlan estado) {

    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    static RespuestaSesionPlanDto desde(SesionPlanificada sesion, NombresCatalogo nombres) {
        return new RespuestaSesionPlanDto(sesion.getId(), sesion.getMateriaId(), nombres.materia(sesion.getMateriaId()),
                sesion.getTemaId(), nombres.tema(sesion.getTemaId()), sesion.getFecha(),
                sesion.getHora().format(HORA), sesion.getDuracionMin(), sesion.getTipo(), sesion.getEstado());
    }
}
