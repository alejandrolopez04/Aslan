package co.edu.udea.aslan.tablero.api;

import co.edu.udea.aslan.shared.api.EstudianteActual;
import co.edu.udea.aslan.tablero.aplicacion.ServicioTablero;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/tablero")
public class TableroController {

    private final ServicioTablero servicio;

    public TableroController(ServicioTablero servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public RespuestaTableroDto consultar(@EstudianteActual UUID estudianteId) {
        return RespuestaTableroDto.desde(servicio.consultar(estudianteId));
    }
}
