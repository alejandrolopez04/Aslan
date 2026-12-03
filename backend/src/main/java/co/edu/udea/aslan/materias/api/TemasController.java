package co.edu.udea.aslan.materias.api;

import co.edu.udea.aslan.materias.aplicacion.ServicioTemas;
import co.edu.udea.aslan.shared.api.EstudianteActual;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;

@RestController
public class TemasController {

    private final ServicioTemas servicio;
    private final Clock reloj;

    public TemasController(ServicioTemas servicio, Clock reloj) {
        this.servicio = servicio;
        this.reloj = reloj;
    }

    @PostMapping("/api/materias/{materiaId}/temas")
    @ResponseStatus(HttpStatus.CREATED)
    public RespuestaTemaDto crear(@EstudianteActual UUID estudianteId, @PathVariable UUID materiaId,
                                  @RequestBody SolicitudTemaDto solicitud) {
        return RespuestaTemaDto.desde(servicio.crearTema(estudianteId, materiaId, solicitud.aDatos()),
                LocalDate.now(reloj));
    }

    @PutMapping("/api/temas/{temaId}")
    public RespuestaTemaDto editar(@EstudianteActual UUID estudianteId, @PathVariable UUID temaId,
                                   @RequestBody SolicitudTemaDto solicitud) {
        return RespuestaTemaDto.desde(servicio.editarTema(estudianteId, temaId, solicitud.aDatos()),
                LocalDate.now(reloj));
    }

    @PatchMapping("/api/temas/{temaId}/estado")
    public RespuestaTemaDto cambiarEstado(@EstudianteActual UUID estudianteId, @PathVariable UUID temaId,
                                          @Valid @RequestBody SolicitudEstadoTemaDto solicitud) {
        return RespuestaTemaDto.desde(servicio.cambiarEstadoTema(estudianteId, temaId, solicitud.estado()),
                LocalDate.now(reloj));
    }

    @DeleteMapping("/api/temas/{temaId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@EstudianteActual UUID estudianteId, @PathVariable UUID temaId) {
        servicio.eliminarTema(estudianteId, temaId);
    }
}
