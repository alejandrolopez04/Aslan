package co.edu.udea.aslan.usuarios.dominio;

import co.edu.udea.aslan.shared.dominio.ExcepcionNegocio;
import co.edu.udea.aslan.shared.dominio.TipoError;

public class ContrasenaActualIncorrectaException extends ExcepcionNegocio {

    public ContrasenaActualIncorrectaException() {
        super("CONTRASENA_ACTUAL_INCORRECTA", TipoError.DATOS_INVALIDOS,
                "La contraseña actual es incorrecta. No se guardaron los cambios.");
    }
}
