package co.edu.udea.aslan.planificador.dominio;

import co.edu.udea.aslan.shared.dominio.ExcepcionNegocio;
import co.edu.udea.aslan.shared.dominio.TipoError;

public class EstadoSesionNoPermitidoException extends ExcepcionNegocio {

    public EstadoSesionNoPermitidoException() {
        super("ESTADO_SESION_NO_PERMITIDO", TipoError.DATOS_INVALIDOS, "Una sesión solo puede quedar programada o realizada.");
    }
}
