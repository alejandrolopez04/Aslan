package co.edu.udea.aslan.planificador.api;

import co.edu.udea.aslan.planificador.aplicacion.RepasoConsultado;
import co.edu.udea.aslan.planificador.dominio.EstadoRepaso;
import co.edu.udea.aslan.planificador.dominio.Repaso;

import java.time.LocalDate;
import java.util.UUID;

public record RespuestaRepasoDto(UUID id, UUID materiaId, String materia, UUID temaId, String tema,
                                 LocalDate fechaProgramada, LocalDate fechaRealizacion, Integer calificacion,
                                 int intervaloDias, double factorFacilidad, int repeticion, EstadoRepaso estado) {

    static RespuestaRepasoDto desde(RepasoConsultado consultado) {
        Repaso repaso = consultado.repaso();
        return new RespuestaRepasoDto(repaso.getId(), repaso.getMateriaId(), consultado.materia(),
                repaso.getTemaId(), consultado.tema(), repaso.getFechaProgramada(),
                repaso.getFechaRealizacion().orElse(null), repaso.getCalificacion().orElse(null),
                repaso.getIntervalo().dias(), repaso.getIntervalo().factorFacilidad(),
                repaso.getIntervalo().repeticion(), repaso.getEstado());
    }
}
