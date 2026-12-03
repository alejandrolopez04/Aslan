package co.edu.udea.aslan.planificador.aplicacion;

import co.edu.udea.aslan.materias.aplicacion.IConsultaCatalogo;
import co.edu.udea.aslan.planificador.dominio.IAlgoritmoRepaso;
import co.edu.udea.aslan.planificador.dominio.IRepasoRepositorio;
import co.edu.udea.aslan.planificador.dominio.Repaso;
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
}
