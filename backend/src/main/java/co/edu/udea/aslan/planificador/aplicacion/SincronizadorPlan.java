package co.edu.udea.aslan.planificador.aplicacion;

import co.edu.udea.aslan.planificador.dominio.IPlanRepositorio;
import co.edu.udea.aslan.shared.dominio.EventoTemaEliminado;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;


/**
 * Mantiene el plan al día cuando se elimina un tema en el módulo de materias.
 */
@Component
class SincronizadorPlan {

    private final IPlanRepositorio planes;

    SincronizadorPlan(IPlanRepositorio planes) {
        this.planes = planes;
    }

    @EventListener
    @Transactional
    public void alEliminarTema(EventoTemaEliminado evento) {
        planes.listarPorEstudiante(evento.estudianteId()).stream()
                .filter(plan -> plan.quitarSesionesDelTema(evento.temaId()))
                .forEach(planes::guardar);
    }
}
