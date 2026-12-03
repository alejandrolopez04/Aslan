package co.edu.udea.aslan.sesiones.dominio;

public enum MotivoPausa {
    NOTIFICACION("Notificación", true),
    LLAMADA_O_MENSAJE("Llamada o mensaje", true),
    RUIDO_EXTERNO("Ruido externo", true),
    NECESIDAD_PERSONAL("Necesidad personal", true),
    PERSONALIZADO("Motivo personalizado", false),
    SIN_MOTIVO("Sin motivo especificado", false);

    private final String etiqueta;
    private final boolean predefinido;

    MotivoPausa(String etiqueta, boolean predefinido) {
        this.etiqueta = etiqueta;
        this.predefinido = predefinido;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    boolean esPredefinido() {
        return predefinido;
    }
}
