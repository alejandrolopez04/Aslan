package co.edu.udea.aslan.usuarios.dominio;

import co.edu.udea.aslan.shared.dominio.ExcepcionNegocio;
import co.edu.udea.aslan.shared.dominio.TipoError;

public class CorreoNoDisponibleException extends ExcepcionNegocio {

    public CorreoNoDisponibleException() {
        super("CORREO_NO_DISPONIBLE", TipoError.CONFLICTO,
                "Este correo no está disponible: ya está en uso por otra cuenta.");
    }
}
