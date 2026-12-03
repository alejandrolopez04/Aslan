package co.edu.udea.aslan.materias.aplicacion;

import co.edu.udea.aslan.materias.dominio.IMateriaRepositorio;
import co.edu.udea.aslan.materias.dominio.Materia;
import co.edu.udea.aslan.materias.dominio.MateriaDuplicadaException;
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
}
