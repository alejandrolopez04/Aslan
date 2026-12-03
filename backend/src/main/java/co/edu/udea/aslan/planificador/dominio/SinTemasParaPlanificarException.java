package co.edu.udea.aslan.planificador.dominio;

import co.edu.udea.aslan.shared.dominio.ExcepcionNegocio;
import co.edu.udea.aslan.shared.dominio.TipoError;

public class SinTemasParaPlanificarException extends ExcepcionNegocio {

    public SinTemasParaPlanificarException() {
        super("SIN_TEMAS_PARA_PLANIFICAR", TipoError.CONFLICTO, "Primero registra materias y temas pendientes para generar tu plan semanal.");
    }
}
