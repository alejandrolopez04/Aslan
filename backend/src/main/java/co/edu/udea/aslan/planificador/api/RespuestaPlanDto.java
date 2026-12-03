package co.edu.udea.aslan.planificador.api;

import co.edu.udea.aslan.planificador.aplicacion.PlanConsultado;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public record RespuestaPlanDto(UUID id, LocalDate inicioSemana, Instant generadoEn,
                               List<RespuestaSesionPlanDto> sesiones) {

    static RespuestaPlanDto desde(PlanConsultado consultado) {
        return new RespuestaPlanDto(consultado.plan().getId(), consultado.plan().getInicioSemana(),
                consultado.plan().getGeneradoEn(), consultado.plan().getSesiones().stream()
                .map(sesion -> RespuestaSesionPlanDto.desde(sesion, consultado.nombres()))
                .sorted(Comparator.comparing(RespuestaSesionPlanDto::fecha).thenComparing(RespuestaSesionPlanDto::hora))
                .toList());
    }
}
