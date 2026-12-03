package co.edu.udea.aslan.sesiones.dominio;

import co.edu.udea.aslan.shared.dominio.ExcepcionNegocio;
import co.edu.udea.aslan.shared.dominio.TipoError;

public class PomodoroInactivoException extends ExcepcionNegocio {

    public PomodoroInactivoException() {
        super("POMODORO_INACTIVO", TipoError.CONFLICTO, "Solo puedes registrar una pausa mientras un Pomodoro está activo.");
    }
}
