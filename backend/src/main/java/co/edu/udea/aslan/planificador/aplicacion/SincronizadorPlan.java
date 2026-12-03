package co.edu.udea.aslan.planificador.aplicacion;

import co.edu.udea.aslan.planificador.dominio.IPlanRepositorio;
import co.edu.udea.aslan.planificador.dominio.PlanSemanal;
import co.edu.udea.aslan.shared.dominio.EventoSesionFinalizada;
import co.edu.udea.aslan.shared.dominio.EventoTemaEliminado;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;

/**
 * Mantiene el plan al día con lo que pasa en otros módulos: temas eliminados y sesiones de estudio realizadas.
 */
@Component
class SincronizadorPlan {

    private final IPlanRepositorio planes;
    private final Clock reloj;

    SincronizadorPlan(IPlanRepositorio planes, Clock reloj) {
        this.planes = planes;
        this.reloj = reloj;
    }

    @EventListener
    @Transactional
    public void alEliminarTema(EventoTemaEliminado evento) {
        planes.listarPorEstudiante(evento.estudianteId()).stream()
                .filter(plan -> plan.quitarSesionesDelTema(evento.temaId()))
                .forEach(planes::guardar);
    }

    @EventListener
    @Transactional
    public void alFinalizarSesion(EventoSesionFinalizada evento) {
        LocalDate dia = LocalDate.ofInstant(evento.fecha(), reloj.getZone());
        planes.buscarPorSemana(evento.estudianteId(), PlanSemanal.inicioDeSemana(dia))
                .filter(plan -> plan.registrarEstudioRealizado(evento.temaId(), dia))
                .ifPresent(planes::guardar);
    }
}
