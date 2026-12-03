package co.edu.udea.aslan.planificador.dominio;

import co.edu.udea.aslan.shared.dominio.ExcepcionNegocio;
import co.edu.udea.aslan.shared.dominio.TipoError;

public class RepasoNoEncontradoException extends ExcepcionNegocio {

    public RepasoNoEncontradoException() {
        super("REPASO_NO_ENCONTRADO", TipoError.NO_ENCONTRADO, "No encontramos el repaso.");
    }
}
