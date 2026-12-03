package co.edu.udea.aslan.materias.dominio;

import co.edu.udea.aslan.shared.dominio.ExcepcionNegocio;
import co.edu.udea.aslan.shared.dominio.TipoError;

import java.util.Map;

public class EliminacionRequiereConfirmacionException extends ExcepcionNegocio {

    private final long temasPendientes;

    public EliminacionRequiereConfirmacionException(long temasPendientes) {
        super("ELIMINACION_REQUIERE_CONFIRMACION", TipoError.CONFLICTO,
                "Esta materia tiene " + temasPendientes + (temasPendientes == 1 ? " tema pendiente" : " temas pendientes")
                        + ". Si la eliminas, también se eliminarán sus temas. Confirma para continuar.");
        this.temasPendientes = temasPendientes;
    }

    @Override
    public Map<String, Object> getDetalles() {
        return Map.of("temasPendientes", temasPendientes);
    }
}
