package co.edu.udea.aslan.sesiones.infraestructura;

import co.edu.udea.aslan.sesiones.dominio.MotivoPausa;
import co.edu.udea.aslan.sesiones.dominio.Pausa;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.time.Instant;

@Embeddable
class PausaEmbebida {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private MotivoPausa motivo;

    @Column(nullable = false, length = 120)
    private String descripcion;

    @Column(nullable = false)
    private Instant fecha;

    protected PausaEmbebida() {
    }

    static PausaEmbebida desde(Pausa pausa) {
        PausaEmbebida embebida = new PausaEmbebida();
        embebida.motivo = pausa.motivo();
        embebida.descripcion = pausa.descripcion();
        embebida.fecha = pausa.fecha();
        return embebida;
    }

    Pausa aDominio() {
        return new Pausa(motivo, descripcion, fecha);
    }
}
