package co.edu.udea.aslan.materias.aplicacion;

import java.util.UUID;

public record ProgresoMateria(UUID materiaId, String nombre, double progreso, int temas, long vencidos,
                              boolean critica) {
}
