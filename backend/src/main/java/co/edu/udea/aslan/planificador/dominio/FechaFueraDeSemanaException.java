package co.edu.udea.aslan.planificador.dominio;

import co.edu.udea.aslan.shared.dominio.ExcepcionNegocio;
import co.edu.udea.aslan.shared.dominio.TipoError;

public class FechaFueraDeSemanaException extends ExcepcionNegocio {

    public FechaFueraDeSemanaException() {
        super("FECHA_FUERA_DE_SEMANA", TipoError.DATOS_INVALIDOS, "Elige una fecha dentro de la semana del plan.");
    }
}
