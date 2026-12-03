package co.edu.udea.aslan.planificador.api;

import jakarta.validation.constraints.NotNull;

public record SolicitudCalificacionDto(
        @NotNull(message = "Selecciona una calificación entre 1 y 5.") Integer calificacion) {
}
