package co.edu.udea.aslan.planificador.dominio;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.UUID;

public record TemaPlanificable(UUID materiaId, UUID temaId, String prioridad, boolean enProgreso,
                               LocalDate fechaLimite) {

    static final int DIAS_DE_URGENCIA = 7;
    private static final Map<String, Integer> PESO_POR_PRIORIDAD = Map.of("ALTA", 4, "MEDIA", 2, "BAJA", 1);
    private static final int PESO_EN_PROGRESO = 2;
    private static final int PESO_URGENTE = 3;

    int peso(LocalDate hoy) {
        int peso = PESO_POR_PRIORIDAD.getOrDefault(prioridad, PESO_POR_PRIORIDAD.get("MEDIA"));
        if (enProgreso) {
            peso += PESO_EN_PROGRESO;
        }
        if (fechaLimite != null && ChronoUnit.DAYS.between(hoy, fechaLimite) <= DIAS_DE_URGENCIA) {
            peso += PESO_URGENTE;
        }
        return peso;
    }
}
