package co.edu.udea.aslan.planificador.dominio;

import co.edu.udea.aslan.shared.dominio.ExcepcionNegocio;
import co.edu.udea.aslan.shared.dominio.TipoError;

public class SesionPlanNoEncontradaException extends ExcepcionNegocio {

    public SesionPlanNoEncontradaException() {
        super("SESION_PLAN_NO_ENCONTRADA", TipoError.NO_ENCONTRADO, "No encontramos la sesión en tu plan semanal.");
    }
}
