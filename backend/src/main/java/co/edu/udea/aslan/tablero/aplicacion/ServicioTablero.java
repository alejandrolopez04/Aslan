package co.edu.udea.aslan.tablero.aplicacion;

import co.edu.udea.aslan.materias.aplicacion.IConsultaProgreso;
import co.edu.udea.aslan.planificador.aplicacion.IConsultaPlan;
import co.edu.udea.aslan.sesiones.aplicacion.IConsultaActividad;
import co.edu.udea.aslan.tablero.dominio.HistorialActividad;
import co.edu.udea.aslan.tablero.dominio.RegistroActividad;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.UUID;

@Service
public class ServicioTablero {

    static final int DIAS_DE_ACTIVIDAD = 14;

    private final IConsultaActividad actividad;
    private final IConsultaProgreso progreso;
    private final IConsultaPlan plan;
    private final Clock reloj;

    public ServicioTablero(IConsultaActividad actividad, IConsultaProgreso progreso, IConsultaPlan plan, Clock reloj) {
        this.actividad = actividad;
        this.progreso = progreso;
        this.plan = plan;
        this.reloj = reloj;
    }

    @Transactional(readOnly = true)
    public Tablero consultar(UUID estudianteId) {
        LocalDate hoy = LocalDate.now(reloj);
        HistorialActividad historial = new HistorialActividad(actividad.listarActividad(estudianteId).stream()
                .map(sesion -> new RegistroActividad(sesion.dia(), sesion.minutos(), sesion.pausas(),
                        sesion.concentracion()))
                .toList(), hoy);
        return new Tablero(historial.hayActividad(), historial.tendenciaSemanal(), historial.tendenciaMensual(),
                progreso.consultarProgreso(estudianteId), plan.resumirSemanaActual(estudianteId),
                actividad.consultarRacha(estudianteId, hoy),
                historial.minutosDesde(hoy.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))),
                historial.actividadDeLosUltimosDias(DIAS_DE_ACTIVIDAD));
    }
}
