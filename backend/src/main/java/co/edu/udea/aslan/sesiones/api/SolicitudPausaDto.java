package co.edu.udea.aslan.sesiones.api;

import co.edu.udea.aslan.sesiones.dominio.MotivoPausa;
import jakarta.validation.constraints.Size;

public record SolicitudPausaDto(
        MotivoPausa motivo,
        @Size(max = 120, message = "El motivo no puede superar 120 caracteres.") String descripcion) {
}
