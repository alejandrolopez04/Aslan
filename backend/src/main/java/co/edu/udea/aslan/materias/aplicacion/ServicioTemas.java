package co.edu.udea.aslan.materias.aplicacion;

import co.edu.udea.aslan.materias.dominio.EstadoTema;
import co.edu.udea.aslan.materias.dominio.IMateriaRepositorio;
import co.edu.udea.aslan.materias.dominio.Materia;
import co.edu.udea.aslan.materias.dominio.MateriaNoEncontradaException;
import co.edu.udea.aslan.materias.dominio.Tema;
import co.edu.udea.aslan.materias.dominio.TemaNoEncontradoException;
import co.edu.udea.aslan.shared.aplicacion.IPublicadorEventos;
import co.edu.udea.aslan.shared.dominio.EventoTemaCompletado;
import co.edu.udea.aslan.shared.dominio.EventoTemaEliminado;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;

@Service
public class ServicioTemas implements IConsultaTemas, IConsultaCatalogo {

    private final IMateriaRepositorio materias;
    private final IPublicadorEventos publicador;

    public ServicioTemas(IMateriaRepositorio materias, IPublicadorEventos publicador) {
        this.materias = materias;
        this.publicador = publicador;
    }

    @Transactional
    public Tema crearTema(UUID estudianteId, UUID materiaId, DatosTema datos) {
        Materia materia = materias.buscarPorId(materiaId)
                .filter(candidata -> candidata.perteneceA(estudianteId))
                .orElseThrow(MateriaNoEncontradaException::new);
        Tema tema = Tema.nuevo(datos.nombre(), datos.estado(), datos.prioridad(), datos.fechaLimite(), datos.notas());
        materia.agregarTema(tema);
        materias.guardar(materia);
        return tema;
    }

    @Transactional
    public Tema editarTema(UUID estudianteId, UUID temaId, DatosTema datos) {
        return modificarTema(estudianteId, temaId, tema -> tema.actualizar(datos.nombre(), datos.estado(),
                datos.prioridad(), datos.fechaLimite(), datos.notas()));
    }

    @Transactional
    public Tema cambiarEstadoTema(UUID estudianteId, UUID temaId, EstadoTema estado) {
        return modificarTema(estudianteId, temaId, tema -> tema.cambiarEstado(estado));
    }

    @Transactional
    public void eliminarTema(UUID estudianteId, UUID temaId) {
        Materia materia = buscarMateriaDelTema(estudianteId, temaId);
        materia.eliminarTema(temaId);
        materias.guardar(materia);
        publicador.publicar(new EventoTemaEliminado(estudianteId, temaId));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TemaConsultado> buscarTema(UUID estudianteId, UUID materiaId, UUID temaId) {
        return materias.buscarPorId(materiaId)
                .filter(materia -> materia.perteneceA(estudianteId))
                .flatMap(materia -> materia.buscarTema(temaId).map(tema -> new TemaConsultado(
                        materia.getId(), materia.getNombre(), tema.getId(), tema.getNombre(),
                        tema.getPrioridad().name())));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TemaResumen> listarTemas(UUID estudianteId) {
        return materias.listarPorEstudiante(estudianteId).stream()
                .flatMap(materia -> materia.getTemas().stream().map(tema -> new TemaResumen(materia.getId(),
                        materia.getNombre(), materia.isArchivada(), tema.getId(), tema.getNombre(),
                        tema.getEstado().name(), tema.getPrioridad().name(), tema.getFechaLimite().orElse(null))))
                .toList();
    }

    private Tema modificarTema(UUID estudianteId, UUID temaId, Consumer<Tema> cambio) {
        Materia materia = buscarMateriaDelTema(estudianteId, temaId);
        Tema tema = materia.tema(temaId);
        boolean estabaCompletado = tema.estaCompletado();
        cambio.accept(tema);
        materias.guardar(materia);
        if (!estabaCompletado && tema.estaCompletado()) {
            publicador.publicar(new EventoTemaCompletado(estudianteId, materia.getId(), temaId));
        }
        return tema;
    }

    private Materia buscarMateriaDelTema(UUID estudianteId, UUID temaId) {
        return materias.buscarPorTema(temaId)
                .filter(materia -> materia.perteneceA(estudianteId))
                .orElseThrow(TemaNoEncontradoException::new);
    }
}
