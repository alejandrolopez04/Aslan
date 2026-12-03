package co.edu.udea.aslan.materias.aplicacion;

import co.edu.udea.aslan.materias.dominio.IMateriaRepositorio;
import co.edu.udea.aslan.materias.dominio.Materia;
import co.edu.udea.aslan.materias.dominio.MateriaDuplicadaException;
import co.edu.udea.aslan.materias.dominio.MateriaNoEncontradaException;
import co.edu.udea.aslan.shared.aplicacion.IPublicadorEventos;
import co.edu.udea.aslan.shared.dominio.EventoTemaEliminado;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class ServicioMaterias implements IConsultaProgreso {

    private final IMateriaRepositorio materias;
    private final IPublicadorEventos publicador;
    private final Clock reloj;

    public ServicioMaterias(IMateriaRepositorio materias, IPublicadorEventos publicador, Clock reloj) {
        this.materias = materias;
        this.publicador = publicador;
        this.reloj = reloj;
    }

    @Transactional
    public Materia crearMateria(UUID estudianteId, String nombre, String color, String icono,
                                boolean confirmarDuplicado) {
        Materia materia = Materia.crear(estudianteId, nombre, color, icono);
        if (!confirmarDuplicado && materias.existeNombre(estudianteId, materia.getNombre())) {
            throw new MateriaDuplicadaException();
        }
        materias.guardar(materia);
        return materia;
    }

    @Transactional(readOnly = true)
    public List<Materia> listarMaterias(UUID estudianteId) {
        return materias.listarPorEstudiante(estudianteId);
    }

    @Transactional
    public Materia editarMateria(UUID estudianteId, UUID materiaId, String nombre, String color, String icono) {
        Materia materia = buscarMateria(estudianteId, materiaId);
        materia.editar(nombre, color, icono);
        materias.guardar(materia);
        return materia;
    }

    @Transactional
    public Materia archivarMateria(UUID estudianteId, UUID materiaId) {
        Materia materia = buscarMateria(estudianteId, materiaId);
        materia.archivar();
        materias.guardar(materia);
        return materia;
    }

    @Transactional
    public Materia reactivarMateria(UUID estudianteId, UUID materiaId) {
        Materia materia = buscarMateria(estudianteId, materiaId);
        materia.reactivar();
        materias.guardar(materia);
        return materia;
    }

    @Transactional
    public void eliminarMateria(UUID estudianteId, UUID materiaId, boolean confirmado) {
        Materia materia = buscarMateria(estudianteId, materiaId);
        materia.verificarEliminacion(confirmado);
        materias.eliminar(materia.getId());
        materia.getTemas().forEach(tema -> publicador.publicar(new EventoTemaEliminado(estudianteId, tema.getId())));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProgresoMateria> consultarProgreso(UUID estudianteId) {
        LocalDate hoy = LocalDate.now(reloj);
        return materias.listarPorEstudiante(estudianteId).stream()
                .filter(materia -> !materia.isArchivada())
                .map(materia -> new ProgresoMateria(materia.getId(), materia.getNombre(), materia.calcularProgreso(),
                        materia.getTemas().size(), materia.contarVencidos(hoy), materia.estaEnEstadoCritico()))
                .toList();
    }

    private Materia buscarMateria(UUID estudianteId, UUID materiaId) {
        return materias.buscarPorId(materiaId)
                .filter(materia -> materia.perteneceA(estudianteId))
                .orElseThrow(MateriaNoEncontradaException::new);
    }
}
