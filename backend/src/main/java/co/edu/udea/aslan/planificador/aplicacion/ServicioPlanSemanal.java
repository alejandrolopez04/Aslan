package co.edu.udea.aslan.planificador.aplicacion;

import co.edu.udea.aslan.materias.aplicacion.IConsultaCatalogo;
import co.edu.udea.aslan.materias.aplicacion.TemaResumen;
import co.edu.udea.aslan.planificador.dominio.ContextoPlan;
import co.edu.udea.aslan.planificador.dominio.GeneradorPlan;
import co.edu.udea.aslan.planificador.dominio.IPlanRepositorio;
import co.edu.udea.aslan.planificador.dominio.IRepasoRepositorio;
import co.edu.udea.aslan.planificador.dominio.PlanSemanal;
import co.edu.udea.aslan.planificador.dominio.SinTemasParaPlanificarException;
import co.edu.udea.aslan.planificador.dominio.TemaPlanificable;
import co.edu.udea.aslan.sesiones.aplicacion.IConsultaHabitosEstudio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ServicioPlanSemanal {

    private final IPlanRepositorio planes;
    private final IRepasoRepositorio repasos;
    private final IConsultaCatalogo catalogo;
    private final IConsultaHabitosEstudio habitos;
    private final GeneradorPlan generador;
    private final Clock reloj;

    public ServicioPlanSemanal(IPlanRepositorio planes, IRepasoRepositorio repasos, IConsultaCatalogo catalogo,
                               IConsultaHabitosEstudio habitos, GeneradorPlan generador, Clock reloj) {
        this.planes = planes;
        this.repasos = repasos;
        this.catalogo = catalogo;
        this.habitos = habitos;
        this.generador = generador;
        this.reloj = reloj;
    }

    @Transactional
    public Optional<PlanConsultado> consultarSemanaActual(UUID estudianteId) {
        LocalDate hoy = LocalDate.now(reloj);
        Optional<PlanSemanal> plan = planes.buscarPorSemana(estudianteId, PlanSemanal.inicioDeSemana(hoy));
        if (plan.isEmpty() && PlanSemanal.esDiaDeGeneracionAutomatica(hoy)) {
            plan = generar(estudianteId, hoy);
            plan.ifPresent(planes::guardar);
        }
        return plan.filter(encontrado -> !encontrado.estaVacio()).map(this::consultado);
    }

    @Transactional
    public PlanConsultado generarSemanaActual(UUID estudianteId) {
        LocalDate hoy = LocalDate.now(reloj);
        PlanSemanal generado = generar(estudianteId, hoy).orElseThrow(SinTemasParaPlanificarException::new);
        PlanSemanal nuevo = planes.buscarPorSemana(estudianteId, generado.getInicioSemana())
                .map(generado::reemplazando)
                .orElse(generado);
        planes.guardar(nuevo);
        return consultado(nuevo);
    }

    private Optional<PlanSemanal> generar(UUID estudianteId, LocalDate hoy) {
        List<TemaPlanificable> temas = catalogo.listarTemas(estudianteId).stream()
                .filter(tema -> !tema.materiaArchivada() && !tema.estaCompletado())
                .map(ServicioPlanSemanal::planificable)
                .toList();
        ContextoPlan contexto = new ContextoPlan(estudianteId, hoy, Instant.now(reloj),
                habitos.duracionPomodoroMin(estudianteId), habitos.horaProductiva(estudianteId).orElse(null));
        return generador.generar(contexto, temas, repasos.listarPorEstudiante(estudianteId));
    }

    private static TemaPlanificable planificable(TemaResumen tema) {
        return new TemaPlanificable(tema.materiaId(), tema.temaId(), tema.prioridad(),
                "EN_PROGRESO".equals(tema.estado()), tema.fechaLimite());
    }

    private PlanConsultado consultado(PlanSemanal plan) {
        return new PlanConsultado(plan, NombresCatalogo.de(catalogo, plan.getEstudianteId()));
    }
}
