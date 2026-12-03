package co.edu.udea.aslan.planificador.dominio;

import co.edu.udea.aslan.shared.dominio.ExcepcionNegocio;
import co.edu.udea.aslan.shared.dominio.TipoError;

public class CalificacionInvalidaException extends ExcepcionNegocio {

    public CalificacionInvalidaException() {
        super("CALIFICACION_INVALIDA", TipoError.DATOS_INVALIDOS, "Selecciona una calificación entre 1 y 5.");
    }
}
