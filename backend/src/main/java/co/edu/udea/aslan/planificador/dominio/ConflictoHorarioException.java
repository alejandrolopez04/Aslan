package co.edu.udea.aslan.planificador.dominio;

import co.edu.udea.aslan.shared.dominio.ExcepcionNegocio;
import co.edu.udea.aslan.shared.dominio.TipoError;

import java.util.Map;

public class ConflictoHorarioException extends ExcepcionNegocio {

    private final SesionPlanificada otra;

    public ConflictoHorarioException(SesionPlanificada otra) {
        super("CONFLICTO_HORARIO", TipoError.CONFLICTO, "Este horario se cruza con otra sesión de tu plan ("
                + otra.getHora() + ", " + otra.getDuracionMin() + " min). Elige otro horario.");
        this.otra = otra;
    }

    @Override
    public Map<String, Object> getDetalles() {
        return Map.of("sesionId", otra.getId().toString(), "temaId", otra.getTemaId().toString(),
                "fecha", otra.getFecha().toString(), "hora", otra.getHora().toString(),
                "duracionMin", otra.getDuracionMin());
    }
}
