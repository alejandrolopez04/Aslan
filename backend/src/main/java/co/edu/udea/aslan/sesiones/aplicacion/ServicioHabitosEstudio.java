package co.edu.udea.aslan.sesiones.aplicacion;

import co.edu.udea.aslan.sesiones.dominio.IRegistroSesionRepositorio;
import co.edu.udea.aslan.sesiones.dominio.RegistroSesion;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ServicioHabitosEstudio implements IConsultaHabitosEstudio {

    static final int SESIONES_MINIMAS_PARA_HORA_PRODUCTIVA = 2;

    private final IRegistroSesionRepositorio registros;
    private final ServicioConfiguracionPomodoro configuraciones;
    private final Clock reloj;

    public ServicioHabitosEstudio(IRegistroSesionRepositorio registros, ServicioConfiguracionPomodoro configuraciones,
                                  Clock reloj) {
        this.registros = registros;
        this.configuraciones = configuraciones;
        this.reloj = reloj;
    }

    @Override
    @Transactional(readOnly = true)
    public int duracionPomodoroMin(UUID estudianteId) {
        return configuraciones.obtener(estudianteId).getDuracionTrabajoMin();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<LocalTime> horaProductiva(UUID estudianteId) {
        List<Integer> horas = registros.listarPorEstudiante(estudianteId).stream()
                .filter(RegistroSesion::completada)
                .map(registro -> inicioDe(registro).getHour())
                .toList();
        if (horas.size() < SESIONES_MINIMAS_PARA_HORA_PRODUCTIVA) {
            return Optional.empty();
        }
        Map<Integer, Long> frecuencia = horas.stream()
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
        return frecuencia.entrySet().stream()
                .max(Map.Entry.<Integer, Long>comparingByValue().thenComparing(Map.Entry.comparingByKey()))
                .map(entrada -> LocalTime.of(entrada.getKey(), 0));
    }

    private ZonedDateTime inicioDe(RegistroSesion registro) {
        return registro.fecha().atZone(reloj.getZone()).minusMinutes(registro.duracionEfectivaMin());
    }
}
