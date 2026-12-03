package co.edu.udea.aslan.planificador.dominio;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;
import java.util.UUID;

public record ContextoPlan(UUID estudianteId, LocalDate hoy, Instant ahora, int duracionMin,
                           LocalTime horaProductiva) {

    Optional<LocalTime> getHoraProductiva() {
        return Optional.ofNullable(horaProductiva);
    }
}
