package co.edu.udea.aslan.planificador.api;

import co.edu.udea.aslan.planificador.aplicacion.ServicioRepasos;
import co.edu.udea.aslan.shared.api.EstudianteActual;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/repasos")
public class RepasosController {

    private final ServicioRepasos servicio;

    public RepasosController(ServicioRepasos servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<RespuestaRepasoDto> listar(@EstudianteActual UUID estudianteId) {
        return servicio.listar(estudianteId).stream().map(RespuestaRepasoDto::desde).toList();
    }

    @PostMapping("/{repasoId}/calificacion")
    public RespuestaCalificacionDto calificar(@EstudianteActual UUID estudianteId, @PathVariable UUID repasoId,
                                              @Valid @RequestBody SolicitudCalificacionDto solicitud) {
        return RespuestaCalificacionDto.desde(servicio.calificar(estudianteId, repasoId, solicitud.calificacion()));
    }

    @PatchMapping("/{repasoId}/sin-calificar")
    public RespuestaRepasoDto dejarSinCalificar(@EstudianteActual UUID estudianteId, @PathVariable UUID repasoId) {
        return RespuestaRepasoDto.desde(servicio.dejarSinCalificar(estudianteId, repasoId));
    }
}
