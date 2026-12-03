package co.edu.udea.aslan.materias.aplicacion;

import co.edu.udea.aslan.materias.dominio.IMateriaRepositorio;
import co.edu.udea.aslan.materias.dominio.Materia;
import co.edu.udea.aslan.materias.dominio.MateriaDuplicadaException;
import co.edu.udea.aslan.materias.dominio.MateriaNoEncontradaException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ServicioMaterias {

    private final IMateriaRepositorio materias;

    public ServicioMaterias(IMateriaRepositorio materias) {
        this.materias = materias;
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

    private Materia buscarMateria(UUID estudianteId, UUID materiaId) {
        return materias.buscarPorId(materiaId)
                .filter(materia -> materia.perteneceA(estudianteId))
                .orElseThrow(MateriaNoEncontradaException::new);
    }
}
