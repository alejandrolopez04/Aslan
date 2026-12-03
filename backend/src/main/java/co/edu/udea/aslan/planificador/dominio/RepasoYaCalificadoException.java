package co.edu.udea.aslan.planificador.dominio;

import co.edu.udea.aslan.shared.dominio.ExcepcionNegocio;
import co.edu.udea.aslan.shared.dominio.TipoError;

public class RepasoYaCalificadoException extends ExcepcionNegocio {

    public RepasoYaCalificadoException() {
        super("REPASO_YA_CALIFICADO", TipoError.CONFLICTO, "Este repaso ya fue calificado.");
    }
}
