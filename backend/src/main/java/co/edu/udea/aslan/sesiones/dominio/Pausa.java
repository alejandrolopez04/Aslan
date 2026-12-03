package co.edu.udea.aslan.sesiones.dominio;

import java.time.Instant;
import java.util.Objects;

public record Pausa(MotivoPausa motivo, String descripcion, Instant fecha) {

    public Pausa {
        Objects.requireNonNull(motivo);
        Objects.requireNonNull(descripcion);
        Objects.requireNonNull(fecha);
    }

    static Pausa registrar(MotivoPausa motivo, String textoLibre, Instant fecha) {
        if (motivo != null && motivo.esPredefinido()) {
            return new Pausa(motivo, motivo.getEtiqueta(), fecha);
        }
        String texto = textoLibre == null ? "" : textoLibre.trim();
        return texto.isEmpty()
                ? new Pausa(MotivoPausa.SIN_MOTIVO, MotivoPausa.SIN_MOTIVO.getEtiqueta(), fecha)
                : new Pausa(MotivoPausa.PERSONALIZADO, texto, fecha);
    }
}
