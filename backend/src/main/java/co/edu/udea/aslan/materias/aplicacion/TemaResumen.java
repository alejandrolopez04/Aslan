package co.edu.udea.aslan.materias.aplicacion;

import java.time.LocalDate;
import java.util.UUID;

public record TemaResumen(UUID materiaId, String materia, boolean materiaArchivada, UUID temaId, String tema,
                          String estado, String prioridad, LocalDate fechaLimite) {

    public boolean estaCompletado() {
        return "COMPLETADO".equals(estado);
    }
}
