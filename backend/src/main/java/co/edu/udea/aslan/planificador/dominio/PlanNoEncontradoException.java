package co.edu.udea.aslan.planificador.dominio;

import co.edu.udea.aslan.shared.dominio.ExcepcionNegocio;
import co.edu.udea.aslan.shared.dominio.TipoError;

public class PlanNoEncontradoException extends ExcepcionNegocio {

    public PlanNoEncontradoException() {
        super("PLAN_NO_ENCONTRADO", TipoError.NO_ENCONTRADO, "Aún no tienes un plan para esta semana.");
    }
}
