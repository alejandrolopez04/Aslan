package co.edu.udea.aslan.materias.dominio;

import co.edu.udea.aslan.shared.dominio.ExcepcionNegocio;
import co.edu.udea.aslan.shared.dominio.TipoError;

public class TemaNoEncontradoException extends ExcepcionNegocio {

    public TemaNoEncontradoException() {
        super("TEMA_NO_ENCONTRADO", TipoError.NO_ENCONTRADO, "No encontramos el tema.");
    }
}
