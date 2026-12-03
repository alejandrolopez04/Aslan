package co.edu.udea.aslan.planificador.aplicacion;

import co.edu.udea.aslan.materias.aplicacion.IConsultaCatalogo;
import co.edu.udea.aslan.materias.aplicacion.TemaResumen;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class NombresCatalogo {

    static final String MATERIA_ELIMINADA = "Materia eliminada";
    static final String TEMA_ELIMINADO = "Tema eliminado";

    private final Map<UUID, String> materias = new HashMap<>();
    private final Map<UUID, String> temas = new HashMap<>();

    private NombresCatalogo(List<TemaResumen> resumen) {
        resumen.forEach(tema -> {
            materias.put(tema.materiaId(), tema.materia());
            temas.put(tema.temaId(), tema.tema());
        });
    }

    static NombresCatalogo de(IConsultaCatalogo catalogo, UUID estudianteId) {
        return new NombresCatalogo(catalogo.listarTemas(estudianteId));
    }

    public String materia(UUID materiaId) {
        return materias.getOrDefault(materiaId, MATERIA_ELIMINADA);
    }

    public String tema(UUID temaId) {
        return temas.getOrDefault(temaId, TEMA_ELIMINADO);
    }
}
