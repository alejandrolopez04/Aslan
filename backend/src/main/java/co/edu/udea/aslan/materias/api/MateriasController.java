package co.edu.udea.aslan.materias.api;

import co.edu.udea.aslan.materias.aplicacion.ServicioMaterias;
import co.edu.udea.aslan.shared.api.EstudianteActual;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/materias")
public class MateriasController {

    private final ServicioMaterias servicio;
    private final Clock reloj;

    public MateriasController(ServicioMaterias servicio, Clock reloj) {
        this.servicio = servicio;
        this.reloj = reloj;
    }

    @GetMapping
    public List<RespuestaMateriaDto> listar(@EstudianteActual UUID estudianteId) {
        LocalDate hoy = LocalDate.now(reloj);
        return servicio.listarMaterias(estudianteId).stream()
                .map(materia -> RespuestaMateriaDto.desde(materia, hoy))
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RespuestaMateriaDto crear(@EstudianteActual UUID estudianteId,
                                     @Valid @RequestBody SolicitudMateriaDto solicitud) {
        return RespuestaMateriaDto.desde(servicio.crearMateria(estudianteId, solicitud.nombre(), solicitud.color(),
                solicitud.icono(), solicitud.confirmarDuplicado()), LocalDate.now(reloj));
    }

    @PutMapping("/{materiaId}")
    public RespuestaMateriaDto editar(@EstudianteActual UUID estudianteId, @PathVariable UUID materiaId,
                                      @Valid @RequestBody SolicitudMateriaDto solicitud) {
        return RespuestaMateriaDto.desde(servicio.editarMateria(estudianteId, materiaId, solicitud.nombre(),
                solicitud.color(), solicitud.icono()), LocalDate.now(reloj));
    }

    @PatchMapping("/{materiaId}/archivar")
    public RespuestaMateriaDto archivar(@EstudianteActual UUID estudianteId, @PathVariable UUID materiaId) {
        return RespuestaMateriaDto.desde(servicio.archivarMateria(estudianteId, materiaId), LocalDate.now(reloj));
    }

    @PatchMapping("/{materiaId}/reactivar")
    public RespuestaMateriaDto reactivar(@EstudianteActual UUID estudianteId, @PathVariable UUID materiaId) {
        return RespuestaMateriaDto.desde(servicio.reactivarMateria(estudianteId, materiaId), LocalDate.now(reloj));
    }

    @DeleteMapping("/{materiaId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@EstudianteActual UUID estudianteId, @PathVariable UUID materiaId,
                         @RequestParam(defaultValue = "false") boolean confirmado) {
        servicio.eliminarMateria(estudianteId, materiaId, confirmado);
    }
}
