package co.edu.udea.aslan.materias.api;

import co.edu.udea.aslan.materias.dominio.EstadoTema;
import jakarta.validation.constraints.NotNull;

public record SolicitudEstadoTemaDto(
        @NotNull(message = "Selecciona el estado del tema: pendiente, en progreso o completado.") EstadoTema estado) {
}
