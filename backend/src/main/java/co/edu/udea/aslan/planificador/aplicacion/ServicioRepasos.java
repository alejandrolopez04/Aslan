package co.edu.udea.aslan.planificador.aplicacion;

import co.edu.udea.aslan.materias.aplicacion.IConsultaCatalogo;
import co.edu.udea.aslan.planificador.dominio.IAlgoritmoRepaso;
import co.edu.udea.aslan.planificador.dominio.IRepasoRepositorio;
import co.edu.udea.aslan.planificador.dominio.Repaso;
import co.edu.udea.aslan.planificador.dominio.RepasoNoEncontradoException;
import co.edu.udea.aslan.shared.dominio.EventoTemaCompletado;
import co.edu.udea.aslan.shared.dominio.EventoTemaEliminado;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class ServicioRepasos {

    private final IRepasoRepositorio repasos;
    private final IAlgoritmoRepaso algoritmo;
    private final IConsultaCatalogo catalogo;
    private final Clock reloj;

    public ServicioRepasos(IRepasoRepositorio repasos, IAlgoritmoRepaso algoritmo, IConsultaCatalogo catalogo,
                           Clock reloj) {
        this.repasos = repasos;
        this.algoritmo = algoritmo;
        this.catalogo = catalogo;
        this.reloj = reloj;
    }

    @Transactional(readOnly = true)
    public List<RepasoConsultado> listar(UUID estudianteId) {
        NombresCatalogo nombres = NombresCatalogo.de(catalogo, estudianteId);
        return repasos.listarPorEstudiante(estudianteId).stream()
                .sorted(Comparator.comparing(Repaso::getFechaProgramada))
                .map(repaso -> RepasoConsultado.de(repaso, nombres))
                .toList();
    }

    @Transactional
    public ResultadoCalificacion calificar(UUID estudianteId, UUID repasoId, int calificacion) {
        Repaso repaso = buscar(estudianteId, repasoId);
        Repaso siguiente = repaso.calificar(calificacion, LocalDate.now(reloj), algoritmo);
        repasos.guardar(repaso);
        repasos.guardar(siguiente);
        NombresCatalogo nombres = NombresCatalogo.de(catalogo, estudianteId);
        return new ResultadoCalificacion(RepasoConsultado.de(repaso, nombres), RepasoConsultado.de(siguiente, nombres));
    }

    @Transactional
    public RepasoConsultado dejarSinCalificar(UUID estudianteId, UUID repasoId) {
        Repaso repaso = buscar(estudianteId, repasoId);
        repaso.dejarSinCalificar();
        repasos.guardar(repaso);
        return RepasoConsultado.de(repaso, NombresCatalogo.de(catalogo, estudianteId));
    }

    @EventListener
    @Transactional
    public void alCompletarTema(EventoTemaCompletado evento) {
        if (!repasos.existeParaTema(evento.temaId())) {
            repasos.guardar(Repaso.programarPrimero(evento.estudianteId(), evento.materiaId(), evento.temaId(),
                    LocalDate.now(reloj), algoritmo));
        }
    }

    @EventListener
    @Transactional
    public void alEliminarTema(EventoTemaEliminado evento) {
        repasos.listarPorTema(evento.temaId()).stream()
                .filter(Repaso::estaPendiente)
                .forEach(repaso -> repasos.eliminar(repaso.getId()));
    }

    private Repaso buscar(UUID estudianteId, UUID repasoId) {
        return repasos.buscarPorId(repasoId)
                .filter(repaso -> repaso.perteneceA(estudianteId))
                .orElseThrow(RepasoNoEncontradoException::new);
    }
}
