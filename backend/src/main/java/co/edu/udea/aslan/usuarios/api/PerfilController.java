package co.edu.udea.aslan.usuarios.api;

import co.edu.udea.aslan.shared.api.EstudianteActual;
import co.edu.udea.aslan.usuarios.aplicacion.ServicioPerfil;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/perfil")
public class PerfilController {

    private final ServicioPerfil servicio;

    public PerfilController(ServicioPerfil servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public RespuestaPerfilDto consultar(@EstudianteActual UUID estudianteId) {
        return RespuestaPerfilDto.desde(servicio.consultar(estudianteId));
    }

    @PutMapping
    public RespuestaPerfilDto actualizar(@EstudianteActual UUID estudianteId,
                                         @Valid @RequestBody SolicitudPerfilDto solicitud) {
        return RespuestaPerfilDto.desde(servicio.actualizar(estudianteId, solicitud.aCambios()));
    }
}
