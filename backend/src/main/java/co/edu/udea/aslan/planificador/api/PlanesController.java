package co.edu.udea.aslan.planificador.api;

import co.edu.udea.aslan.planificador.aplicacion.PlanConsultado;
import co.edu.udea.aslan.planificador.aplicacion.ServicioPlanSemanal;
import co.edu.udea.aslan.shared.api.EstudianteActual;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/planes/semana-actual")
public class PlanesController {

    private final ServicioPlanSemanal servicio;

    public PlanesController(ServicioPlanSemanal servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public ResponseEntity<RespuestaPlanDto> consultar(@EstudianteActual UUID estudianteId) {
        return responder(servicio.consultarSemanaActual(estudianteId));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RespuestaPlanDto generar(@EstudianteActual UUID estudianteId) {
        return RespuestaPlanDto.desde(servicio.generarSemanaActual(estudianteId));
    }

    @PatchMapping("/sesiones/{sesionId}")
    public RespuestaPlanDto actualizarSesion(@EstudianteActual UUID estudianteId, @PathVariable UUID sesionId,
                                             @RequestBody SolicitudSesionPlanDto solicitud) {
        return RespuestaPlanDto.desde(servicio.actualizarSesion(estudianteId, sesionId, solicitud.aCambio()));
    }

    @DeleteMapping("/sesiones/{sesionId}")
    public ResponseEntity<RespuestaPlanDto> eliminarSesion(@EstudianteActual UUID estudianteId,
                                                           @PathVariable UUID sesionId) {
        return responder(servicio.eliminarSesion(estudianteId, sesionId));
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarPlan(@EstudianteActual UUID estudianteId) {
        servicio.eliminarPlan(estudianteId);
    }

    private static ResponseEntity<RespuestaPlanDto> responder(Optional<PlanConsultado> plan) {
        return plan.map(RespuestaPlanDto::desde)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }
}
