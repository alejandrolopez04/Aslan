package co.edu.udea.aslan.sesiones.aplicacion;

import java.time.LocalTime;
import java.util.Optional;
import java.util.UUID;

public interface IConsultaHabitosEstudio {

    int duracionPomodoroMin(UUID estudianteId);

    Optional<LocalTime> horaProductiva(UUID estudianteId);
}
