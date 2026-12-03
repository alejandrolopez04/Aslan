package co.edu.udea.aslan.sesiones.api;

import co.edu.udea.aslan.sesiones.dominio.MotivoPausa;
import co.edu.udea.aslan.sesiones.dominio.Pausa;

import java.time.Instant;

public record RespuestaPausaDto(MotivoPausa motivo, String descripcion, Instant fecha) {

    static RespuestaPausaDto desde(Pausa pausa) {
        return new RespuestaPausaDto(pausa.motivo(), pausa.descripcion(), pausa.fecha());
    }
}
